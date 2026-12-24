/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.home;

import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.donila.friend.home.HomeGuess;
import net.donila.friend.home.Placed;
import net.donila.friend.home.Zones;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtIntArray;
import net.minecraft.nbt.NbtList;
import net.minecraft.nbt.NbtLongArray;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.PersistentState;

public final class Presence
extends PersistentState {
    public Presence() { super(NAME); }
    private static final String NAME = "mcfriend_presence";
    public static final long SEMI = 120000L;
    private static final int NEARBY = 6;
    private static final int CELL = 2;
    private static final double FORGETS = 1.0;
    private final Map<UUID, Long2ObjectOpenHashMap<PiggyBank>> player2 = new HashMap<UUID, Long2ObjectOpenHashMap<PiggyBank>>();

    public static Presence of(ServerWorld level) {
        return (Presence)level.getPersistentStateManager().getOrCreate(Presence::new, NAME);
    }

    public static void tick(MinecraftServer server) {
        if (server.getTicks() % 20 != 0) {
            return;
        }
        for (ServerPlayerEntity player : server.getPlayerManager().getPlayerList()) {
            if (player.isSpectator()) continue;
            ServerWorld level = player.getServerWorld();
            BlockPos where = player.getBlockPos();
            if (!Placed.of(level).existsNearby(where, 6)) continue;
            Presence.of(level).stayABit(player.getUuid(), where, level.isNight() ? 2.0 : 1.0, level.getTime());
        }
        if (server.getTicks() % 1200 == 0) {
            for (ServerWorld level : server.getWorlds()) {
                Presence.of(level).underPlace(level.getTime());
            }
        }
    }

    private static long cell(BlockPos where) {
        return BlockPos.asLong((int)(where.getX() >> 2), (int)(where.getY() >> 2), (int)(where.getZ() >> 2));
    }

    private static double melts(double seconds, long was, long now2) {
        return seconds * Math.pow(0.5, (double)Math.max(0L, now2 - was) / 120000.0);
    }

    public void stayABit(UUID who2, BlockPos where, double seconds, long now2) {
        PiggyBank toward = (PiggyBank)this.player2.computeIfAbsent(who2, u -> new Long2ObjectOpenHashMap()).computeIfAbsent(Presence.cell(where), key -> new PiggyBank());
        toward.seconds = Presence.melts(toward.seconds, toward.tick, now2) + seconds;
        toward.tick = now2;
        this.markDirty();
    }

    public double howMany(UUID who2, Zones.Zone zones, int stock, long now2) {
        double sum = 0.0;
        for (Map.Entry<UUID, Long2ObjectOpenHashMap<PiggyBank>> player : this.player2.entrySet()) {
            if (who2 != null && !who2.equals(player.getKey())) continue;
            for (Long2ObjectMap.Entry e : player.getValue().long2ObjectEntrySet()) {
                long key = e.getLongKey();
                double cx = (double)(BlockPos.unpackLongX((long)key) << 2) + 2.0;
                double cy = (double)(BlockPos.unpackLongY((long)key) << 2) + 2.0;
                double cz = (double)(BlockPos.unpackLongZ((long)key) << 2) + 2.0;
                if (cy < (double)(zones.lower() - stock) || cy > (double)(zones.top() + stock) || !HomeGuess.nearby(zones, cx, cz, stock)) continue;
                sum += Presence.melts(((PiggyBank)e.getValue()).seconds, ((PiggyBank)e.getValue()).tick, now2);
            }
        }
        return sum;
    }

    public long last(UUID who2, double x, double z, int lower, int top, double radius) {
        Long2ObjectOpenHashMap<PiggyBank> cell2 = this.player2.get(who2);
        long whenName = Long.MIN_VALUE;
        if (cell2 == null) {
            return whenName;
        }
        for (Long2ObjectMap.Entry e : cell2.long2ObjectEntrySet()) {
            long key = e.getLongKey();
            double cx = (double)(BlockPos.unpackLongX((long)key) << 2) + 2.0;
            double cy = (double)(BlockPos.unpackLongY((long)key) << 2) + 2.0;
            double cz = (double)(BlockPos.unpackLongZ((long)key) << 2) + 2.0;
            if (!(cy >= (double)lower - radius) || !(cy <= (double)top + radius) || !(Math.hypot(cx - x, cz - z) <= radius)) continue;
            whenName = Math.max(whenName, ((PiggyBank)e.getValue()).tick);
        }
        return whenName;
    }

    public void underPlace(long now2) {
        boolean was = false;
        for (Long2ObjectOpenHashMap<PiggyBank> cell2 : this.player2.values()) {
            was |= cell2.values().removeIf(toward -> Presence.melts(toward.seconds, toward.tick, now2) < 1.0);
        }
        this.player2.values().removeIf(Map::isEmpty);
        if (was) {
            this.markDirty();
        }
    }

    public NbtCompound writeNbt(NbtCompound nbt) {
        NbtList list2 = new NbtList();
        for (Map.Entry<UUID, Long2ObjectOpenHashMap<PiggyBank>> player : this.player2.entrySet()) {
            int n = player.getValue().size();
            long[] key = new long[n];
            int[] seconds = new int[n];
            long[] tick2 = new long[n];
            int i = 0;
            for (Long2ObjectMap.Entry e : player.getValue().long2ObjectEntrySet()) {
                key[i] = e.getLongKey();
                seconds[i] = Float.floatToIntBits((float)((PiggyBank)e.getValue()).seconds);
                tick2[i] = ((PiggyBank)e.getValue()).tick;
                ++i;
            }
            NbtCompound one = new NbtCompound();
            one.putUuid("player", player.getKey());
            one.put("cells", (NbtElement)new NbtLongArray(key));
            one.put("seconds", (NbtElement)new NbtIntArray(seconds));
            one.put("ticks", (NbtElement)new NbtLongArray(tick2));
            list2.add(one);
        }
        nbt.put("players", (NbtElement)list2);
        return nbt;
    }

    public void fromTag(NbtCompound tag) {
                NbtList list2 = tag.getList("players", 10);
        for (int i = 0; i < list2.size(); ++i) {
            NbtCompound one = list2.getCompound(i);
            long[] key = one.getLongArray("cells");
            int[] seconds = one.getIntArray("seconds");
            long[] tick2 = one.getLongArray("ticks");
            Long2ObjectOpenHashMap cell2 = new Long2ObjectOpenHashMap();
            for (int j = 0; j < Math.min(key.length, Math.min(seconds.length, tick2.length)); ++j) {
                PiggyBank toward = new PiggyBank();
                toward.seconds = Float.intBitsToFloat(seconds[j]);
                toward.tick = tick2[j];
                cell2.put(key[j], toward);
            }
            if (cell2.isEmpty()) continue;
            this.player2.put(one.getUuid("player"), (Long2ObjectOpenHashMap<PiggyBank>)cell2);
        }
        }

    private static final class PiggyBank {
        double seconds;
        long tick;

        private PiggyBank() {
        }
    }
}

