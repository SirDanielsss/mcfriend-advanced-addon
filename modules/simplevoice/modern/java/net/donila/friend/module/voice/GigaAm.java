package net.donila.friend.module.voice;

import ai.onnxruntime.OnnxTensor;
import ai.onnxruntime.OnnxValue;
import ai.onnxruntime.OrtEnvironment;
import ai.onnxruntime.OrtException;
import ai.onnxruntime.OrtSession;
import java.io.IOException;
import java.nio.FloatBuffer;
import java.nio.LongBuffer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Локальное распознавание русской речи моделью GigaAM v3 (CTC, ONNX Runtime, офлайн).
 * Принимает PCM 16 кГц mono, считает log-mel признаки (64 мел-фильтра, окно 20 мс, шаг 10 мс),
 * прогоняет модель и жадно декодирует CTC. Никаких сетевых вызовов во время распознавания.
 */
public final class GigaAm {
    private static final int SAMPLE_RATE = 16_000;
    private static final int N_FFT = 320;
    private static final int HOP = 160;
    private static final int N_MELS = 64;
    private static final int N_FREQS = N_FFT / 2 + 1;
    private static final double CLAMP_MIN = 1e-9;
    private static final double CLAMP_MAX = 1e9;
    private static final double MEL_F_MIN = 0.0;
    private static final double MEL_F_MAX = 8_000.0;

    private final OrtEnvironment env;
    private final OrtSession session;
    private final String[] vocab;
    private final int blank;
    private final float[] melFilters;
    private final double[] window;
    private final double[] cosTable;
    private final double[] sinTable;

    public GigaAm(Path modelFile, Path vocabFile) throws OrtException, IOException {
        Vocab loaded = loadVocab(vocabFile);
        this.vocab = loaded.tokens();
        this.blank = loaded.blank();
        this.env = OrtEnvironment.getEnvironment();
        OrtSession.SessionOptions options = new OrtSession.SessionOptions();
        options.setIntraOpNumThreads(Math.max(1, Math.min(4, Runtime.getRuntime().availableProcessors())));
        options.setOptimizationLevel(OrtSession.SessionOptions.OptLevel.ALL_OPT);
        this.session = this.env.createSession(modelFile.toString(), options);
        this.melFilters = melFilters();
        this.window = new double[N_FFT];
        for (int n = 0; n < N_FFT; n++) {
            this.window[n] = 0.5 - 0.5 * Math.cos(2.0 * Math.PI * n / N_FFT);
        }
        this.cosTable = new double[N_FREQS * N_FFT];
        this.sinTable = new double[N_FREQS * N_FFT];
        for (int k = 0; k < N_FREQS; k++) {
            for (int n = 0; n < N_FFT; n++) {
                double angle = 2.0 * Math.PI * k * n / N_FFT;
                this.cosTable[k * N_FFT + n] = Math.cos(angle);
                this.sinTable[k * N_FFT + n] = Math.sin(angle);
            }
        }
    }

    public void close() {
        try {
            this.session.close();
        } catch (OrtException ignored) {
        }
    }

    /** Распознать PCM 16 кГц mono (short, little-endian не важен — это уже сэмплы). */
    public String transcribe(short[] pcm16k) throws OrtException {
        if (pcm16k == null || pcm16k.length < N_FFT) {
            return "";
        }
        int frames = (pcm16k.length - N_FFT) / HOP + 1;
        if (frames <= 0) {
            return "";
        }
        float[] features = logMel(pcm16k, frames);
        OnnxTensor input = OnnxTensor.createTensor(this.env, FloatBuffer.wrap(features),
            new long[]{1, N_MELS, frames});
        OnnxTensor lengths = OnnxTensor.createTensor(this.env, LongBuffer.wrap(new long[]{frames}),
            new long[]{1});
        try (input; lengths; OrtSession.Result result = this.session.run(
            Map.of("features", input, "feature_lengths", lengths))) {
            OnnxValue value = result.get("log_probs").orElseGet(() -> result.get(0));
            float[][][] logProbs = (float[][][]) ((OnnxTensor) value).getValue();
            return decode(logProbs[0]);
        }
    }

    private float[] logMel(short[] pcm, int frames) {
        float[] features = new float[N_MELS * frames];
        double[] samples = new double[N_FFT];
        double[] power = new double[N_FREQS];
        for (int frame = 0; frame < frames; frame++) {
            int start = frame * HOP;
            for (int n = 0; n < N_FFT; n++) {
                samples[n] = (pcm[start + n] / 32768.0) * this.window[n];
            }
            for (int k = 0; k < N_FREQS; k++) {
                double re = 0.0;
                double im = 0.0;
                int offset = k * N_FFT;
                for (int n = 0; n < N_FFT; n++) {
                    double sample = samples[n];
                    re += sample * this.cosTable[offset + n];
                    im -= sample * this.sinTable[offset + n];
                }
                power[k] = re * re + im * im;
            }
            for (int m = 0; m < N_MELS; m++) {
                double sum = 0.0;
                for (int k = 0; k < N_FREQS; k++) {
                    sum += power[k] * this.melFilters[k * N_MELS + m];
                }
                if (sum < CLAMP_MIN) sum = CLAMP_MIN;
                if (sum > CLAMP_MAX) sum = CLAMP_MAX;
                features[m * frames + frame] = (float) Math.log(sum);
            }
        }
        return features;
    }

    private String decode(float[][] frames) {
        StringBuilder out = new StringBuilder();
        int previous = -1;
        for (float[] row : frames) {
            int best = 0;
            float bestValue = row[0];
            for (int i = 1; i < row.length; i++) {
                if (row[i] > bestValue) {
                    bestValue = row[i];
                    best = i;
                }
            }
            if (best != previous && best != this.blank && best < this.vocab.length) {
                String token = this.vocab[best];
                if (token != null && !"<unk>".equals(token)) {
                    out.append(token);
                }
            }
            previous = best;
        }
        return out.toString().replace('\u2581', ' ').replaceAll("\\s+", " ").strip();
    }

    private static Vocab loadVocab(Path file) throws IOException {
        Map<Integer, String> map = new HashMap<>();
        int max = -1;
        List<String> lines = Files.readAllLines(file, StandardCharsets.UTF_8);
        for (String line : lines) {
            if (line.isBlank()) {
                continue;
            }
            int split = line.lastIndexOf(' ');
            if (split <= 0) {
                continue;
            }
            String token = line.substring(0, split);
            int id;
            try {
                id = Integer.parseInt(line.substring(split + 1).trim());
            } catch (NumberFormatException ignored) {
                continue;
            }
            map.put(id, token);
            if (id > max) {
                max = id;
            }
        }
        String[] vocab = new String[max + 1];
        int blank = max;
        for (Map.Entry<Integer, String> entry : map.entrySet()) {
            vocab[entry.getKey()] = entry.getValue();
            if ("<blk>".equals(entry.getValue())) {
                blank = entry.getKey();
            }
        }
        return new Vocab(vocab, blank);
    }

    /** 64 треугольных HTK-мел-фильтра (fmin=0, fmax=8000), как в GigaAM v3. */
    private static float[] melFilters() {
        double[] frequencies = new double[N_FREQS];
        for (int k = 0; k < N_FREQS; k++) {
            frequencies[k] = (SAMPLE_RATE / 2.0) * k / (N_FREQS - 1);
        }
        double melMin = hzToMel(MEL_F_MIN);
        double melMax = hzToMel(MEL_F_MAX);
        double[] points = new double[N_MELS + 2];
        for (int i = 0; i < points.length; i++) {
            double mel = melMin + (melMax - melMin) * i / (N_MELS + 1);
            points[i] = melToHz(mel);
        }
        float[] filters = new float[N_FREQS * N_MELS];
        for (int k = 0; k < N_FREQS; k++) {
            double freq = frequencies[k];
            for (int m = 0; m < N_MELS; m++) {
                double up = (freq - points[m]) / (points[m + 1] - points[m]);
                double down = (points[m + 2] - freq) / (points[m + 2] - points[m + 1]);
                double value = Math.max(0.0, Math.min(up, down));
                filters[k * N_MELS + m] = (float) value;
            }
        }
        return filters;
    }

    private static double hzToMel(double frequency) {
        return 2595.0 * Math.log10(1.0 + frequency / 700.0);
    }

    private static double melToHz(double mel) {
        return 700.0 * (Math.pow(10.0, mel / 2595.0) - 1.0);
    }

    /**
     * 48 кГц -> 16 кГц: FIR-фильтр нижних частот (31 отсчёт, Хэмминг, срез 7 кГц) и прореживание в 3 раза.
     * Заметно чище простого усреднения по трём отсчётам, меньше «каши» на шипящих.
     */
    public static short[] downsample48to16(short[] input) {
        if (input == null || input.length < 3) {
            return new short[0];
        }
        int taps = 31;
        int half = taps / 2;
        double[] coefficients = new double[taps];
        double cutoff = 7_000.0 / 48_000.0;
        double sum = 0.0;
        for (int i = 0; i < taps; i++) {
            int n = i - half;
            double sinc = n == 0 ? 2.0 * cutoff : Math.sin(2.0 * Math.PI * cutoff * n) / (Math.PI * n);
            double hamming = 0.54 - 0.46 * Math.cos(2.0 * Math.PI * i / (taps - 1));
            coefficients[i] = sinc * hamming;
            sum += coefficients[i];
        }
        for (int i = 0; i < taps; i++) {
            coefficients[i] /= sum;
        }
        int count = input.length / 3;
        short[] output = new short[count];
        for (int i = 0; i < count; i++) {
            int center = i * 3;
            double value = 0.0;
            for (int k = 0; k < taps; k++) {
                int index = center + k - half;
                if (index >= 0 && index < input.length) {
                    value += input[index] * coefficients[k];
                }
            }
            long rounded = Math.round(value);
            if (rounded > Short.MAX_VALUE) rounded = Short.MAX_VALUE;
            if (rounded < Short.MIN_VALUE) rounded = Short.MIN_VALUE;
            output[i] = (short) rounded;
        }
        return output;
    }

    private record Vocab(String[] tokens, int blank) {
    }
}
