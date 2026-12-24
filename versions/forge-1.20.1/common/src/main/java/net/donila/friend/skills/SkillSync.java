package net.donila.friend.skills;

import io.netty.handler.codec.DecoderException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.BooleanSupplier;
import net.donila.friend.McFriend;
import net.donila.friend.platform.ClientOnly;
import net.donila.friend.platform.Network;
import net.donila.friend.platform.Platform;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;

/**
 * Навыки мира на выделенном сервере.
 *
 * <p>Навыки живут в {@link WorldSkills} сервера, а окна навыков читают {@link WorldSkills} своего процесса.
 * В одиночной игре это один объект. Клиенту выделенного сервера сервер шлёт снимок целиком: при входе,
 * раз в секунду, если что-то поменялось, и сразу после каждого запроса.
 *
 * <p>Обратно клиент снимок не шлёт. Окно, как и раньше, меняет свою копию (чтобы анимации шли сразу), а
 * серверу отправляет именованный запрос: купить узел, ступень показана, стенки и узлы показаны, отметка.
 * Сервер проверяет его своими правилами ({@link SkillRules}) и отвечает снимком, который заменяет копию.
 * Пока на запросы нет ответа, снимки старее них клиент не применяет, иначе окно на миг откатывалось бы.
 */
public final class SkillSync {
    private static final int MAX_NAME = 32;
    private static final int MAX_WALLS = 8;
    private static final int MAX_NODES = 32;
    /** Если ответа на запрос нет так долго, клиент снова принимает любые снимки. */
    private static final long ANSWER_WAIT_MS = 3000L;

    public static final int FIGHT_LOCK_BROKE = 0;
    public static final int FIGHT_LOCK_CLOSED = 1;
    public static final int MINE_PICKAXE_SHOWN = 2;
    public static final int MINE_WINDOW_OPENED = 3;
    public static final int MINE_BACK_IN_GAME = 4;

    private static int ticks;
    private static CompoundTag sent;
    /** Сервер: сколько запросов каждого игрока уже обработано. */
    private static final Map<UUID, Integer> handled = new HashMap<>();
    /** Клиент: сколько запросов отправлено с входа на сервер и когда последний. */
    private static volatile int requested;
    private static volatile long requestedAtMs;

    private SkillSync() {
    }

    public static void register() {
        var network = Platform.get().network();
        network.s2c(Snapshot.TYPE);
        network.c2s(Buy.TYPE);
        network.c2s(ShowTier.TYPE);
        network.c2s(ShowTree.TYPE);
        network.c2s(Notice.TYPE);
        network.onServer(Buy.class, (buy, context) ->
            answer(context, () -> context.player().isAlive() && !context.player().isSpectator() && SkillRules.buy(buy.branch, buy.node)));
        network.onServer(ShowTier.class, (show, context) -> answer(context, () -> SkillRules.showTier(show.branch, show.tier)));
        network.onServer(ShowTree.class, (show, context) -> answer(context, () -> SkillRules.showTree(show.branch, show.walls, show.nodes)));
        network.onServer(Notice.class, (notice, context) -> answer(context, () -> applyNotice(notice.kind)));
        Platform.get().events().playerJoin((player, server) -> send(player, snapshot()));
        Platform.get().events().playerDisconnect((player, server) -> handled.remove(player.getUUID()));
        Platform.get().events().serverTickEnd(server -> {
            if (++ticks % 20 == 0) {
                broadcast(server, false);
            }
        });
        Platform.get().events().serverStopped(server -> {
            sent = null;
            handled.clear();
        });
    }

    @ClientOnly
    public static void registerClient() {
        Platform.get().network().onClient(Snapshot.class, (snapshot, context) -> context.execute(() -> accepted(snapshot)));
        Platform.get().client().playDisconnect((handler, minecraft) -> forget());
    }

    private static boolean applyNotice(int kind) {
        return switch (kind) {
            case FIGHT_LOCK_BROKE -> OpenSkills.fight() && FightProgress.lockBroke(true);
            case FIGHT_LOCK_CLOSED -> !OpenSkills.fight() && FightProgress.lockBroke(false);
            case MINE_PICKAXE_SHOWN -> MineProgress.take(MineProgress.PICKAXE) && MineProgress.showPickaxe();
            case MINE_WINDOW_OPENED -> {
                MineProgress.windowMineOpens();
                yield false;
            }
            case MINE_BACK_IN_GAME -> MineProgress.inGame();
            default -> false;
        };
    }

    /** Сервер: выполнить запрос и в любом случае ответить снимком, чтобы клиент не ждал зря. */
    private static void answer(Network.Context context, BooleanSupplier request) {
        context.execute(() -> {
            ServerPlayer player = context.player();
            MinecraftServer server = context.server();
            if (player == null || server == null) {
                return;
            }

            boolean changed = false;
            try {
                changed = request.getAsBoolean();
            } finally {
                handled.merge(player.getUUID(), 1, Integer::sum);
                if (changed) {
                    broadcast(server, true);
                } else {
                    send(player, snapshot());
                }
            }
        });
    }

    private static CompoundTag snapshot() {
        return WorldSkills.get().save(new CompoundTag());
    }

    private static void send(ServerPlayer player, CompoundTag data) {
        if (Platform.get().canSend(player, Snapshot.ID)) {
            Platform.get().sendToPlayer(player, new Snapshot(handled.getOrDefault(player.getUUID(), 0), data));
        }
    }

    private static void broadcast(MinecraftServer server, boolean always) {
        CompoundTag data = snapshot();
        if (!always && data.equals(sent)) {
            return;
        }

        sent = data;
        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            send(player, data);
        }
    }

    /** Сервер перед окном шахты: окно должно открыться уже с новыми навыками, а не со снимком секундной давности. */
    public static void sendNow(ServerPlayer player) {
        send(player, snapshot());
    }

    /** Клиент: снимок с сервера. В одиночной игре окно и так видит навыки сервера. */
    @ClientOnly
    private static void accepted(Snapshot snapshot) {
        if (!WorldSkills.remoteClient()) {
            return;
        }

        if (snapshot.answered < requested && System.currentTimeMillis() - requestedAtMs < ANSWER_WAIT_MS) {
            return;
        }

        WorldSkills old = WorldSkills.get();
        WorldSkills skills = WorldSkills.load(snapshot.data);
        // Часы первого копания клиент ведёт сам, в сохранение и в снимок они не попадают.
        skills.windowMineOpensMs = old.windowMineOpensMs;
        skills.returnWiggle = old.returnWiggle;
        skills.firstDigWaitSms = old.firstDigWaitSms;
        WorldSkills.substitute(skills);
    }

    @ClientOnly
    private static void forget() {
        if (WorldSkills.remoteClient()) {
            WorldSkills.resetClient();
        }

        requested = 0;
        requestedAtMs = 0L;
    }

    /** Клиент: окно купило узел в своей копии, теперь покупку проверяет и делает сервер. */
    @ClientOnly
    public static void buy(String branch, String node) {
        request(new Buy(branch, node));
    }

    @ClientOnly
    public static void showTier(String branch, int tier) {
        request(new ShowTier(branch, tier));
    }

    @ClientOnly
    public static void showTree(String branch, List<Integer> walls, List<String> nodes) {
        if (walls != null && nodes != null) {
            request(new ShowTree(branch, List.copyOf(walls), List.copyOf(nodes)));
        }
    }

    @ClientOnly
    public static void notice(int kind) {
        request(new Notice(kind));
    }

    @ClientOnly
    private static void request(Network.Payload payload) {
        if (WorldSkills.remoteClient() && Platform.get().canSendToServer(payload.id())) {
            requested++;
            requestedAtMs = System.currentTimeMillis();
            Platform.get().sendToServer(payload);
        }
    }

    private static int readCount(FriendlyByteBuf buf, int max) {
        int count = buf.readVarInt();
        if (count < 0 || count > max) {
            throw new DecoderException("mcfriend: list of " + count + " entries, at most " + max + " allowed");
        }

        return count;
    }

    /** Сервер → клиент: навыки мира в том же виде, что в mcfriend_skills, и сколько запросов игрока учтено. */
    private record Snapshot(int answered, CompoundTag data) implements Network.Payload {
        static final ResourceLocation ID = McFriend.id("skills_snapshot");
        static final Network.Type<Snapshot> TYPE = new Network.Type<>(Snapshot.class, ID, buf -> {
            int answered = buf.readVarInt();
            CompoundTag data = buf.readNbt();
            return new Snapshot(answered, data == null ? new CompoundTag() : data);
        });

        @Override
        public ResourceLocation id() {
            return ID;
        }

        @Override
        public void write(FriendlyByteBuf buf) {
            buf.writeVarInt(this.answered);
            buf.writeNbt(this.data);
        }
    }

    /** Клиент → сервер: купить узел ветки. */
    private record Buy(String branch, String node) implements Network.Payload {
        static final ResourceLocation ID = McFriend.id("skill_buy");
        static final Network.Type<Buy> TYPE = new Network.Type<>(Buy.class, ID, buf -> new Buy(buf.readUtf(MAX_NAME), buf.readUtf(MAX_NAME)));

        @Override
        public ResourceLocation id() {
            return ID;
        }

        @Override
        public void write(FriendlyByteBuf buf) {
            buf.writeUtf(this.branch, MAX_NAME);
            buf.writeUtf(this.node, MAX_NAME);
        }
    }

    /** Клиент → сервер: окно доиграло повышение ступени ветки. */
    private record ShowTier(String branch, int tier) implements Network.Payload {
        static final ResourceLocation ID = McFriend.id("skill_show_tier");
        static final Network.Type<ShowTier> TYPE = new Network.Type<>(ShowTier.class, ID, buf -> new ShowTier(buf.readUtf(MAX_NAME), buf.readVarInt()));

        @Override
        public ResourceLocation id() {
            return ID;
        }

        @Override
        public void write(FriendlyByteBuf buf) {
            buf.writeUtf(this.branch, MAX_NAME);
            buf.writeVarInt(this.tier);
        }
    }

    /** Клиент → сервер: окно боя или шахты показало эти стенки и узлы. */
    private record ShowTree(String branch, List<Integer> walls, List<String> nodes) implements Network.Payload {
        static final ResourceLocation ID = McFriend.id("skill_show_tree");
        static final Network.Type<ShowTree> TYPE = new Network.Type<>(ShowTree.class, ID, buf -> {
            String branch = buf.readUtf(MAX_NAME);
            int wallCount = readCount(buf, MAX_WALLS);
            List<Integer> walls = new ArrayList<>(wallCount);
            for (int i = 0; i < wallCount; i++) {
                walls.add(buf.readVarInt());
            }

            int nodeCount = readCount(buf, MAX_NODES);
            List<String> nodes = new ArrayList<>(nodeCount);
            for (int i = 0; i < nodeCount; i++) {
                nodes.add(buf.readUtf(MAX_NAME));
            }

            return new ShowTree(branch, walls, nodes);
        });

        @Override
        public ResourceLocation id() {
            return ID;
        }

        @Override
        public void write(FriendlyByteBuf buf) {
            buf.writeUtf(this.branch, MAX_NAME);
            buf.writeVarInt(this.walls.size());
            this.walls.forEach(buf::writeVarInt);
            buf.writeVarInt(this.nodes.size());
            this.nodes.forEach(node -> buf.writeUtf(node, MAX_NAME));
        }
    }

    /** Клиент → сервер: отметка окна (замок боя, кирка шахты, окно шахты открыто, игрок вернулся в игру). */
    private record Notice(int kind) implements Network.Payload {
        static final ResourceLocation ID = McFriend.id("skill_notice");
        static final Network.Type<Notice> TYPE = new Network.Type<>(Notice.class, ID, buf -> new Notice(buf.readUnsignedByte()));

        @Override
        public ResourceLocation id() {
            return ID;
        }

        @Override
        public void write(FriendlyByteBuf buf) {
            buf.writeByte(this.kind);
        }
    }
}
