package net.donila.friend.module.recovery;

import net.donila.friend.McFriend;
import net.donila.friend.platform.ClientOnly;
import net.donila.friend.platform.Platform;
import net.donila.friend.skills.BoryaProgress;
import net.donila.friend.skills.BoryaSkills;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.donila.friend.platform.Network;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;

public final class RecoveryNetwork {
    private static State state = new State(0, 0, 0, null);
    private static ResourceLocation markerDimension;
    private static long markerAt;

    private RecoveryNetwork() {}

    static void register() {
        var network = Platform.get().network();
        network.c2s(Buy.TYPE);
        network.s2c(State.TYPE);
        network.onServer(Buy.class, (buy, context) -> context.execute(() -> {
            String skill = BoryaSkills.fromBit(buy.mask);
            if (skill != null) RecoveryModule.buy(context.player(), skill);
        }));
    }

    @ClientOnly
    public static void registerClient() {
        Platform.get().network().onClient(State.class, (payload, context) -> context.execute(() -> {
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
        if (!Platform.get().canSend(player, State.ID)) return;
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
        if (!available(id) || learned(id) || state.points <= 0 || !Platform.get().canSendToServer(Buy.ID)) return false;
        Platform.get().sendToServer(new Buy(BoryaSkills.bit(id)));
        return true;
    }

    @ClientOnly
    static BlockPos marker() {
        var world = Minecraft.getInstance().level;
        return world != null && world.dimension().location().equals(markerDimension)
            && System.currentTimeMillis() - markerAt < 3000 ? state.marker : null;
    }

    private record Buy(int mask) implements Network.Payload {
        static final ResourceLocation ID = McFriend.id("recovery_buy");
        static final Network.Type<Buy> TYPE = new Network.Type<>(Buy.class, ID, buf -> new Buy(buf.readUnsignedByte()));
        @Override public ResourceLocation id() { return ID; }
        @Override public void write(FriendlyByteBuf buf) { buf.writeByte(mask); }
    }

    private record State(int availability, int learned, int points, BlockPos marker) implements Network.Payload {
        static final ResourceLocation ID = McFriend.id("recovery_state");
        static final Network.Type<State> TYPE = new Network.Type<>(State.class, ID,
            buf -> new State(buf.readUnsignedByte(), buf.readUnsignedByte(), buf.readVarInt(),
                buf.readBoolean() ? buf.readBlockPos() : null));
        @Override public ResourceLocation id() { return ID; }
        @Override public void write(FriendlyByteBuf buf) {
            buf.writeByte(availability);
            buf.writeByte(learned);
            buf.writeVarInt(points);
            buf.writeBoolean(marker != null);
            if (marker != null) buf.writeBlockPos(marker);
        }
    }
}
