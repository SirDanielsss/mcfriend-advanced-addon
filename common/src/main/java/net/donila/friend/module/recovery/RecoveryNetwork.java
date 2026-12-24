package net.donila.friend.module.recovery;

import net.donila.friend.McFriend;
import net.donila.friend.platform.ClientOnly;
import net.donila.friend.platform.Platform;
import net.donila.friend.skills.BoryaProgress;
import net.donila.friend.skills.BoryaSkills;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;

public final class RecoveryNetwork {
    private static State state = new State(0, 0, 0, null);
    private static ResourceLocation markerDimension;
    private static long markerAt;

    private RecoveryNetwork() {}

    static void register() {
        var network = Platform.get().network();
        network.c2s(Buy.TYPE, Buy.CODEC);
        network.s2c(State.TYPE, State.CODEC);
        network.onServer(Buy.TYPE, (buy, context) -> context.execute(() -> {
            String skill = BoryaSkills.fromBit(buy.mask);
            if (skill != null) RecoveryModule.buy(context.player(), skill);
        }));
    }

    @ClientOnly
    public static void registerClient() {
        Platform.get().network().onClient(State.TYPE, (payload, context) -> context.execute(() -> {
            state = payload;
            var world = context.client().level;
            markerDimension = world == null ? null : world.dimension().location();
            markerAt = System.currentTimeMillis();
        }));
        Platform.get().client().playDisconnect((handler, client) -> {
            state = new State(0, 0, 0, null);
            markerDimension = null;
        });
    }

    static void sendState(ServerPlayer player, BlockPos marker) {
        if (!Platform.get().canSend(player, State.TYPE)) return;
        int learned = (BoryaSkills.learned(BoryaSkills.FIRST_AID) ? 1 : 0)
            | (BoryaSkills.learned(BoryaSkills.RETURN_ITEMS) ? 2 : 0);
        Platform.get().sendToPlayer(player, new State(RecoveryModule.availability(), learned, BoryaProgress.points(), marker));
    }

    @ClientOnly
    public static boolean available(String id) {
        return (state.availability & BoryaSkills.bit(id)) != 0;
    }

    /** Есть хотя бы один из Corpse, GraveStone, PlayerRevive — на клиенте или уже сообщённый сервером. */
    @ClientOnly
    public static boolean modsPresent() {
        Platform platform = Platform.get();
        return state.availability != 0
            || platform.isModLoaded("playerrevive")
            || platform.isModLoaded("gravestone")
            || platform.isModLoaded("corpse");
    }

    @ClientOnly
    public static boolean learned(String id) {
        return (state.learned & BoryaSkills.bit(id)) != 0;
    }

    @ClientOnly
    public static int points(int fallback) {
        return state.availability != 0 || state.learned != 0 ? state.points : fallback;
    }

    @ClientOnly
    public static boolean buy(String id) {
        if (!available(id) || learned(id) || state.points <= 0 || !Platform.get().canSendToServer(Buy.TYPE)) return false;
        Platform.get().sendToServer(new Buy(BoryaSkills.bit(id)));
        return true;
    }

    @ClientOnly
    static BlockPos marker() {
        var world = Minecraft.getInstance().level;
        return world != null && world.dimension().location().equals(markerDimension)
            && System.currentTimeMillis() - markerAt < 3000 ? state.marker : null;
    }

    private record Buy(int mask) implements CustomPacketPayload {
        static final Type<Buy> TYPE = new Type<>(McFriend.id("recovery_buy"));
        static final StreamCodec<RegistryFriendlyByteBuf, Buy> CODEC = StreamCodec.of(
            (buf, buy) -> buf.writeByte(buy.mask), buf -> new Buy(buf.readUnsignedByte()));
        @Override public Type<Buy> type() { return TYPE; }
    }

    private record State(int availability, int learned, int points, BlockPos marker) implements CustomPacketPayload {
        static final Type<State> TYPE = new Type<>(McFriend.id("recovery_state"));
        static final StreamCodec<RegistryFriendlyByteBuf, State> CODEC = StreamCodec.of(
            (buf, state) -> {
                buf.writeByte(state.availability);
                buf.writeByte(state.learned);
                buf.writeVarInt(state.points);
                buf.writeBoolean(state.marker != null);
                if (state.marker != null) buf.writeBlockPos(state.marker);
            },
            buf -> new State(buf.readUnsignedByte(), buf.readUnsignedByte(), buf.readVarInt(),
                buf.readBoolean() ? buf.readBlockPos() : null));
        @Override public Type<State> type() { return TYPE; }
    }
}
