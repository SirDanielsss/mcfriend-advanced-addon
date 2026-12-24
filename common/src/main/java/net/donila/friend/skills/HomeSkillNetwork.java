package net.donila.friend.skills;

import net.donila.friend.McFriend;
import net.donila.friend.platform.ClientOnly;
import net.donila.friend.platform.Platform;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;

public final class HomeSkillNetwork {
    private static final int TACZ_AVAILABLE = 1 << 8;
    private static volatile State client;
    private static State sent;
    private static int ticks;

    private HomeSkillNetwork() {}

    public static void register() {
        var network = Platform.get().network();
        network.c2s(Buy.TYPE, Buy.CODEC);
        network.s2c(State.TYPE, State.CODEC);
        network.onServer(Buy.TYPE, (buy, context) -> context.execute(() -> {
            String id = BoryaSkills.homeSkill(buy.index);
            if (id != null && (BuildingProgress.upgrade(id) ? BuildingProgress.buy(id) : BoryaProgress.take2(id))) broadcast(context.server());
            else send(context.player(), snapshot());
        }));
        Platform.get().events().playerJoin((player, server) -> send(player, snapshot()));
        Platform.get().events().serverTickEnd(server -> {
            if (++ticks % 20 == 0) broadcast(server);
        });
        Platform.get().events().serverStopped(server -> sent = null);
    }

    @ClientOnly
    public static void registerClient() {
        Platform.get().network().onClient(State.TYPE, (state, context) -> context.execute(() -> client = state));
        Platform.get().client().playDisconnect((handler, minecraft) -> client = null);
    }

    private static State snapshot() {
        int learned = 0;
        int reachable = 0;
        for (int i = 0; i < BoryaSkills.homeSkillCount(); i++) {
            String id = BoryaSkills.homeSkill(i);
            if (serverLearned(id)) learned |= 1 << i;
            if (serverReachable(id)) reachable |= 1 << i;
        }
        if (net.donila.friend.task.TaczCombat.available()) reachable |= TACZ_AVAILABLE;
        return new State(learned, reachable, BoryaProgress.points(), BuildingProgress.earned());
    }

    public static boolean taczAvailable() {
        State state = client;
        return state == null ? net.donila.friend.task.TaczCombat.available() : (state.reachable & TACZ_AVAILABLE) != 0;
    }

    private static void broadcast(MinecraftServer server) {
        State state = snapshot();
        if (state.equals(sent)) return;
        sent = state;
        for (ServerPlayer player : server.getPlayerList().getPlayers()) send(player, state);
    }

    private static void send(ServerPlayer player, State state) {
        if (Platform.get().canSend(player, State.TYPE)) Platform.get().sendToPlayer(player, state);
    }

    private static boolean serverLearned(String id) {
        return BuildingProgress.upgrade(id) ? BuildingProgress.learned(id) : BoryaSkills.learned(id);
    }

    private static boolean serverReachable(String id) {
        return BuildingProgress.upgrade(id) ? BuildingProgress.reachable(id) : BoryaProgress.reachable(id);
    }

    public static int buildingEarned() {
        State state = client;
        return state == null ? BuildingProgress.earned() : state.buildingEarned;
    }

    public static int buildingPoints() {
        State state = client;
        if (state == null) {
            return BuildingProgress.points();
        }
        int spent = (has(state.learned, BoryaSkills.BUILD_I) ? 1 : 0)
            + (has(state.learned, BoryaSkills.BUILD_II) ? 1 : 0);
        return Math.max(0, state.buildingEarned - spent);
    }

    public static boolean learned(String id) {
        State state = client;
        return state == null ? serverLearned(id) : has(state.learned, id);
    }

    public static boolean reachable(String id) {
        State state = client;
        return state == null ? serverReachable(id) : has(state.reachable, id);
    }

    public static int points(int fallback) {
        State state = client;
        return state == null ? fallback : state.points;
    }

    public static int slots() {
        if (learned(BoryaSkills.BAG_III)) return 27;
        return learned(BoryaSkills.BAG_II) ? 18 : 9;
    }

    @ClientOnly
    public static boolean buy(String id) {
        int index = BoryaSkills.homeSkillIndex(id);
        int available = BuildingProgress.upgrade(id) ? buildingPoints() : points(BoryaProgress.points());
        if (index < 0 || !reachable(id) || available <= 0
                || !Platform.get().canSendToServer(Buy.TYPE)) return false;
        Platform.get().sendToServer(new Buy(index));
        return true;
    }

    private static boolean has(int mask, String id) {
        int index = BoryaSkills.homeSkillIndex(id);
        return index >= 0 && (mask & (1 << index)) != 0;
    }

    private record Buy(int index) implements CustomPacketPayload {
        static final Type<Buy> TYPE = new Type<>(McFriend.id("home_skill_buy"));
        static final StreamCodec<RegistryFriendlyByteBuf, Buy> CODEC = StreamCodec.of(
            (buf, buy) -> buf.writeByte(buy.index), buf -> new Buy(buf.readUnsignedByte()));
        @Override public Type<Buy> type() { return TYPE; }
    }

    private record State(int learned, int reachable, int points, int buildingEarned) implements CustomPacketPayload {
        static final Type<State> TYPE = new Type<>(McFriend.id("home_skill_state_v2"));
        static final StreamCodec<RegistryFriendlyByteBuf, State> CODEC = StreamCodec.of(
            (buf, state) -> {
                buf.writeByte(state.learned);
                buf.writeShort(state.reachable);
                buf.writeVarInt(state.points);
                buf.writeByte(state.buildingEarned);
            },
            buf -> new State(buf.readUnsignedByte(), buf.readUnsignedShort(), buf.readVarInt(), buf.readUnsignedByte()));
        @Override public Type<State> type() { return TYPE; }
    }
}
