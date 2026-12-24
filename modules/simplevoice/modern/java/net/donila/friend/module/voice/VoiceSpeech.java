package net.donila.friend.module.voice;

import de.maxhenkel.voicechat.api.VoicechatServerApi;
import de.maxhenkel.voicechat.api.opus.OpusDecoder;
import de.maxhenkel.voicechat.api.packets.MicrophonePacket;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URI;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;
import net.donila.friend.McFriend;
import net.donila.friend.mind.Settings;
import net.donila.friend.platform.CurrentServer;
import net.donila.friend.platform.Platform;
import net.donila.friend.talk.BoryaChat;
import net.donila.friend.talk.PlayerLanguage;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;

/**
 * Локальное распознавание речи из Simple Voice Chat: Opus-пакеты микрофона раскладываются
 * в PCM 48 кГц, накапливаются до паузы в речи, переводятся в 16 кГц и распознаются моделью
 * GigaAM v3 (ONNX Runtime) прямо на этом компьютере, без облака и API.
 * Модель один раз скачивается в config/mcfriend/voice/ и дальше работает офлайн.
 */
public final class VoiceSpeech {
    private static final int SOURCE_RATE = 48_000;
    private static final long SILENCE_NANOS = TimeUnit.MILLISECONDS.toNanos(800);
    private static final long FORGET_SESSION_NANOS = TimeUnit.MINUTES.toNanos(10);
    private static final int MAX_SAMPLES_48 = SOURCE_RATE * 15;
    private static final int MIN_LOUD_SAMPLES_48 = SOURCE_RATE / 5;
    private static final double LOUD_RMS = 110.0;
    private static final int QUEUE_CAPACITY = 4096;
    private static final String DEFAULT_MODEL = "gigaam-v3-e2e-ctc";
    private static final String MODEL_FILE = "model.int8.onnx";
    private static final String VOCAB_FILE = "vocab.txt";
    private static final long MIN_MODEL_BYTES = 100_000_000L;

    private static final Map<UUID, DecoderHolder> DECODERS = new ConcurrentHashMap<>();
    private static volatile Worker worker;
    private static volatile boolean loggedNotReady;

    private VoiceSpeech() {
    }

    public static synchronized void start(VoicechatServerApi api) {
        stopLocked();
        Settings settings = Settings.get();
        if (!settings.voiceInput) {
            McFriend.LOGGER.info("Голос: распознавание речи выключено (voiceInput=false)");
            return;
        }
        Worker next = new Worker(modelName(settings.voiceModel));
        worker = next;
        next.start();
    }

    public static synchronized void stop() {
        stopLocked();
    }

    private static void stopLocked() {
        Worker current = worker;
        worker = null;
        if (current != null) {
            current.shutdown();
        }
        for (DecoderHolder holder : DECODERS.values()) {
            synchronized (holder) {
                try {
                    holder.decoder.close();
                } catch (RuntimeException ignored) {
                }
            }
        }
        DECODERS.clear();
    }

    /** Пришёл пакет микрофона от игрока: декодируем Opus в 48 кГц и отправляем в очередь. */
    public static void heard(VoicechatServerApi api, UUID speaker, MicrophonePacket packet) {
        if (speaker == null || packet == null || api == null) {
            return;
        }
        Worker current = worker;
        if (current == null && Settings.get().voiceInput) {
            synchronized (VoiceSpeech.class) {
                if (worker == null) {
                    start(api);
                }
                current = worker;
            }
        }
        if (current == null || !Settings.get().voiceInput) {
            return;
        }
        if (!current.ready) {
            if (!loggedNotReady) {
                loggedNotReady = true;
                McFriend.LOGGER.info("Голос: первый пакет пришёл, пока модель распознавания ещё готовится");
            }
            return;
        }
        byte[] opus = packet.getOpusEncodedData();
        if (opus == null || opus.length == 0) {
            return;
        }
        DecoderHolder holder = DECODERS.computeIfAbsent(speaker, id -> new DecoderHolder(api.createDecoder()));
        short[] pcm48;
        try {
            synchronized (holder) {
                if (holder.decoder.isClosed()) {
                    return;
                }
                pcm48 = holder.decoder.decode(opus);
            }
        } catch (Throwable trouble) {
            McFriend.LOGGER.warn("Голос: не удалось декодировать Opus: {}", trouble.toString());
            return;
        }
        if (pcm48 == null || pcm48.length == 0) {
            return;
        }
        current.offer(new Chunk(speaker, pcm48.clone(), System.nanoTime()));
    }

    private static String modelName(String configured) {
        String raw = configured == null ? "" : configured.trim();
        if (raw.isEmpty() || raw.startsWith("vosk-")) {
            raw = DEFAULT_MODEL;
        }
        String safe = raw.replaceAll("[^A-Za-z0-9._-]", "_");
        if (safe.isEmpty() || safe.contains("..") || safe.startsWith(".")) {
            return DEFAULT_MODEL;
        }
        return safe;
    }

    private static Path modelDir(String name) {
        return Platform.get().configDir().resolve("mcfriend").resolve("voice").resolve(name);
    }

    private static boolean validModel(Path dir) {
        try {
            Path model = dir.resolve(MODEL_FILE);
            Path vocab = dir.resolve(VOCAB_FILE);
            return Files.isRegularFile(model) && Files.size(model) >= MIN_MODEL_BYTES
                && Files.isRegularFile(vocab) && Files.size(vocab) > 500;
        } catch (IOException ignored) {
            return false;
        }
    }

    private static Path ensureModel(String name) throws Exception {
        Path base = modelDir(name);
        if (validModel(base)) {
            return base;
        }
        Files.createDirectories(base);
        McFriend.LOGGER.info("Голос: скачиваю модель GigaAM v3 (~215 МБ, один раз)…");
        downloadAny(base.resolve(MODEL_FILE), new String[]{
            "https://huggingface.co/istupakov/gigaam-v3-onnx/resolve/main/v3_e2e_ctc.int8.onnx",
            "https://hf-mirror.com/istupakov/gigaam-v3-onnx/resolve/main/v3_e2e_ctc.int8.onnx"
        });
        downloadAny(base.resolve(VOCAB_FILE), new String[]{
            "https://huggingface.co/istupakov/gigaam-v3-onnx/resolve/main/v3_e2e_ctc_vocab.txt",
            "https://hf-mirror.com/istupakov/gigaam-v3-onnx/resolve/main/v3_e2e_ctc_vocab.txt"
        });
        if (!validModel(base)) {
            throw new IOException("модель GigaAM v3 не скачалась в " + base);
        }
        return base;
    }

    private static void downloadAny(Path target, String[] sources) throws Exception {
        Exception last = null;
        for (String source : sources) {
            Path temp = null;
            try {
                temp = Files.createTempFile(target.getParent(), target.getFileName().toString(), ".part");
                download(source, temp);
                Files.move(temp, target, StandardCopyOption.REPLACE_EXISTING);
                temp = null;
                return;
            } catch (Exception trouble) {
                last = trouble;
                McFriend.LOGGER.warn("Голос: не скачал {} из {}: {}", target.getFileName(), source, trouble.toString());
            } finally {
                if (temp != null) {
                    try {
                        Files.deleteIfExists(temp);
                    } catch (IOException ignored) {
                    }
                }
            }
        }
        throw new IOException("не удалось скачать " + target.getFileName(), last);
    }

    private static void download(String url, Path target) throws Exception {
        HttpURLConnection connection = (HttpURLConnection) URI.create(url).toURL().openConnection();
        connection.setConnectTimeout(15_000);
        connection.setReadTimeout(120_000);
        connection.setInstanceFollowRedirects(true);
        connection.setRequestProperty("User-Agent", "mcfriend");
        try {
            int code = connection.getResponseCode();
            if (code != 200) {
                throw new IOException("HTTP " + code);
            }
            long total = connection.getContentLengthLong();
            long nextLog = total > 0 ? total / 10 : 0;
            int logged = 0;
            try (InputStream input = connection.getInputStream(); OutputStream output = Files.newOutputStream(target)) {
                byte[] buffer = new byte[32_768];
                long sum = 0;
                int read;
                while ((read = input.read(buffer)) >= 0) {
                    output.write(buffer, 0, read);
                    sum += read;
                    if (total > 0 && nextLog > 0 && sum >= nextLog && logged < 10) {
                        logged++;
                        McFriend.LOGGER.info("Голос: скачано {}% ({} МБ из {} МБ)", logged * 10,
                            sum / 1_048_576, total / 1_048_576);
                        nextLog += total / 10;
                    }
                }
            }
        } finally {
            connection.disconnect();
        }
    }

    private static void deliver(UUID speaker, String text) {
        MinecraftServer server = CurrentServer.get();
        if (server == null) {
            return;
        }
        server.execute(() -> {
            ServerPlayer player = server.getPlayerList().getPlayer(speaker);
            if (player == null || !player.isAlive() || player.isSpectator()) {
                return;
            }
            boolean english = PlayerLanguage.english2(player);
            McFriend.LOGGER.info("Голос: {} сказал(а): «{}»", player.getName().getString(), text);
            player.sendSystemMessage(Component.literal((english ? "[Voice] " : "[Голос] ") + text).withStyle(ChatFormatting.GRAY));
            BoryaChat.ask(player, text);
        });
    }

    private static double rms(short[] pcm) {
        long sum = 0;
        for (short sample : pcm) {
            sum += (long) sample * sample;
        }
        return Math.sqrt((double) sum / Math.max(1, pcm.length));
    }

    private record Chunk(UUID speaker, short[] pcm48, long atNanos) {
    }

    private static final class DecoderHolder {
        final OpusDecoder decoder;

        DecoderHolder(OpusDecoder decoder) {
            this.decoder = decoder;
        }
    }

    private static final class Utterance {
        short[] samples = new short[SOURCE_RATE * 2];
        int size;
        long lastLoud = System.nanoTime();
        int loudSamples;

        void append(short[] chunk) {
            int room = MAX_SAMPLES_48 - this.size;
            if (room <= 0) {
                return;
            }
            int copy = Math.min(chunk.length, room);
            if (this.size + copy > this.samples.length) {
                int capacity = Math.max(this.samples.length * 2, this.size + copy);
                this.samples = Arrays.copyOf(this.samples, Math.min(capacity, MAX_SAMPLES_48));
            }
            System.arraycopy(chunk, 0, this.samples, this.size, copy);
            this.size += copy;
        }

        void clear(long now) {
            this.size = 0;
            this.loudSamples = 0;
            this.lastLoud = now;
        }
    }

    private static final class Worker extends Thread {
        private final String modelName;
        private final BlockingQueue<Chunk> queue = new ArrayBlockingQueue<>(QUEUE_CAPACITY);
        private final Map<UUID, Utterance> sessions = new HashMap<>();
        private volatile boolean ready;
        private volatile boolean running = true;
        private GigaAm engine;

        Worker(String modelName) {
            super("mcfriend-voice-stt");
            setDaemon(true);
            this.modelName = modelName;
        }

        void offer(Chunk chunk) {
            if (this.running && this.ready) {
                this.queue.offer(chunk);
            }
        }

        void shutdown() {
            this.running = false;
            this.interrupt();
        }

        @Override
        public void run() {
            try {
                Path dir = ensureModel(this.modelName);
                this.engine = new GigaAm(dir.resolve(MODEL_FILE), dir.resolve(VOCAB_FILE));
                this.ready = true;
                McFriend.LOGGER.info("Голос: локальное распознавание речи готово (GigaAM v3, Simple Voice Chat)");
                while (this.running) {
                    Chunk chunk = this.queue.poll(100, TimeUnit.MILLISECONDS);
                    long now = System.nanoTime();
                    if (chunk != null && this.running) {
                        accept(chunk, now);
                    }
                    if (!this.running) {
                        break;
                    }
                    expire(now);
                }
            } catch (InterruptedException ignored) {
            } catch (Throwable trouble) {
                McFriend.LOGGER.warn("Голос: распознавание речи не запустилось: {}", trouble.toString());
            } finally {
                this.ready = false;
                this.sessions.clear();
                if (this.engine != null) {
                    this.engine.close();
                }
            }
        }

        private void accept(Chunk chunk, long now) {
            Utterance utterance = this.sessions.computeIfAbsent(chunk.speaker(), ignored -> new Utterance());
            if (rms(chunk.pcm48()) >= LOUD_RMS) {
                utterance.lastLoud = now;
                utterance.loudSamples += chunk.pcm48().length;
            }
            utterance.append(chunk.pcm48());
            if (utterance.size >= MAX_SAMPLES_48) {
                finish(chunk.speaker(), utterance, now);
            }
        }

        private void expire(long now) {
            if (this.sessions.isEmpty()) {
                return;
            }
            var iterator = this.sessions.entrySet().iterator();
            while (iterator.hasNext()) {
                var entry = iterator.next();
                Utterance utterance = entry.getValue();
                long quiet = now - utterance.lastLoud;
                if (utterance.size > 0 && quiet >= SILENCE_NANOS) {
                    finish(entry.getKey(), utterance, now);
                } else if (utterance.size == 0 && quiet >= FORGET_SESSION_NANOS) {
                    iterator.remove();
                }
            }
        }

        private void finish(UUID speaker, Utterance utterance, long now) {
            int loud = utterance.loudSamples;
            int size = utterance.size;
            short[] raw = Arrays.copyOf(utterance.samples, size);
            utterance.clear(now);
            if (loud < MIN_LOUD_SAMPLES_48 || size < 320) {
                return;
            }
            try {
                short[] pcm16 = GigaAm.downsample48to16(raw);
                String text = this.engine.transcribe(pcm16);
                if (!text.isEmpty() && Settings.get().voiceInput) {
                    deliver(speaker, text);
                }
            } catch (Throwable trouble) {
                McFriend.LOGGER.warn("Голос: ошибка распознавания: {}", trouble.toString());
            }
        }
    }
}
