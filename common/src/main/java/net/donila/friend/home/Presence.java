package net.donila.friend.home;

import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectMap.Entry;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.IntArrayTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.LongArrayTag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.saveddata.SavedData;

public final class Presence extends SavedData {
    private static final String NAME = "mcfriend_presence";
    public static final Factory<Presence> FACTORY = new Factory<>(Presence::new, Presence::load, null);
    public static final long SEMI = 120000L;
    private static final int NEARBY = 6;
    private static final int CELL = 2;
    private static final double FORGETS = 1.0;
    private final Map<UUID, Long2ObjectOpenHashMap<Presence.PiggyBank>> player2 = new HashMap<>();

    public static Presence of(ServerLevel level) {
        return (Presence)level.getDataStorage().computeIfAbsent(FACTORY, "mcfriend_presence");
    }

    public static void tick(MinecraftServer server) {
        if (server.getTickCount() % 20 == 0) {
            for (ServerPlayer player : server.getPlayerList().getPlayers()) {
                if (!player.isSpectator()) {
                    ServerLevel level = player.serverLevel();
                    BlockPos where = player.blockPosition();
                    if (Placed.of(level).existsNearby(where, 6)) {
                        of(level).stayABit(player.getUUID(), where, level.isNight() ? 2.0 : 1.0, level.getGameTime());
                    }
                }
            }

            if (server.getTickCount() % 1200 == 0) {
                for (ServerLevel level : server.getAllLevels()) {
                    of(level).underPlace(level.getGameTime());
                }
            }
        }
    }

    private static long cell(BlockPos where) {
        return BlockPos.asLong(where.getX() >> 2, where.getY() >> 2, where.getZ() >> 2);
    }

    private static double melts(double seconds, long was, long now2) {
        return seconds * Math.pow(0.5, Math.max(0L, now2 - was) / 120000.0);
    }

    public void stayABit(UUID who2, BlockPos where, double seconds, long now2) {
        Presence.PiggyBank toward = (Presence.PiggyBank)this.player2
            .computeIfAbsent(who2, u -> new Long2ObjectOpenHashMap())
            .computeIfAbsent(cell(where), key -> new Presence.PiggyBank());
        toward.seconds = melts(toward.seconds, toward.tick, now2) + seconds;
        toward.tick = now2;
        this.setDirty();
    }

    public double howMany(UUID who2, Zones.Zone zones, int stock, long now2) {
        double sum = 0.0;

        for (java.util.Map.Entry<UUID, Long2ObjectOpenHashMap<Presence.PiggyBank>> player : this.player2.entrySet()) {
            if (who2 == null || who2.equals(player.getKey())) {
                ObjectIterator var10 = player.getValue().long2ObjectEntrySet().iterator();

                while (var10.hasNext()) {
                    Entry<Presence.PiggyBank> e = (Entry<Presence.PiggyBank>)var10.next();
                    long key = e.getLongKey();
                    double cx = (BlockPos.getX(key) << 2) + 2.0;
                    double cy = (BlockPos.getY(key) << 2) + 2.0;
                    double cz = (BlockPos.getZ(key) << 2) + 2.0;
                    if (!(cy < zones.lower() - stock) && !(cy > zones.top() + stock) && HomeGuess.nearby(zones, cx, cz, stock)) {
                        sum += melts(((Presence.PiggyBank)e.getValue()).seconds, ((Presence.PiggyBank)e.getValue()).tick, now2);
                    }
                }
            }
        }

        return sum;
    }

    public long last(UUID who2, double x, double z, int lower, int top, double radius) {
        Long2ObjectOpenHashMap<Presence.PiggyBank> cell2 = this.player2.get(who2);
        long whenName = Long.MIN_VALUE;
        if (cell2 == null) {
            return whenName;
        }

        ObjectIterator var13 = cell2.long2ObjectEntrySet().iterator();

        while (var13.hasNext()) {
            Entry<Presence.PiggyBank> e = (Entry<Presence.PiggyBank>)var13.next();
            long key = e.getLongKey();
            double cx = (BlockPos.getX(key) << 2) + 2.0;
            double cy = (BlockPos.getY(key) << 2) + 2.0;
            double cz = (BlockPos.getZ(key) << 2) + 2.0;
            if (cy >= lower - radius && cy <= top + radius && Math.hypot(cx - x, cz - z) <= radius) {
                whenName = Math.max(whenName, ((Presence.PiggyBank)e.getValue()).tick);
            }
        }

        return whenName;
    }

    public void underPlace(long now2) {
        boolean was = false;

        for (Long2ObjectOpenHashMap<Presence.PiggyBank> cell2 : this.player2.values()) {
            was |= cell2.values().removeIf(toward -> melts(toward.seconds, toward.tick, now2) < 1.0);
        }

        this.player2.values().removeIf(Map::isEmpty);
        if (was) {
            this.setDirty();
        }
    }

    public CompoundTag save(CompoundTag nbt, Provider registryLookup) {
        ListTag list2 = new ListTag();

        for (java.util.Map.Entry<UUID, Long2ObjectOpenHashMap<Presence.PiggyBank>> player : this.player2.entrySet()) {
            int n = player.getValue().size();
            long[] key = new long[n];
            int[] seconds = new int[n];
            long[] tick2 = new long[n];
            int i = 0;

            for (ObjectIterator one = player.getValue().long2ObjectEntrySet().iterator(); one.hasNext(); i++) {
                Entry<Presence.PiggyBank> e = (Entry<Presence.PiggyBank>)one.next();
                key[i] = e.getLongKey();
                seconds[i] = Float.floatToIntBits((float)((Presence.PiggyBank)e.getValue()).seconds);
                tick2[i] = ((Presence.PiggyBank)e.getValue()).tick;
            }

            CompoundTag one = new CompoundTag();
            one.putUUID("player", player.getKey());
            one.put("cells", new LongArrayTag(key));
            one.put("seconds", new IntArrayTag(seconds));
            one.put("ticks", new LongArrayTag(tick2));
            list2.add(one);
        }

        nbt.put("players", list2);
        return nbt;
    }

    public static Presence load(CompoundTag tag, Provider registries) {
        Presence p = new Presence();
        ListTag list2 = tag.getList("players", 10);

        for (int i = 0; i < list2.size(); i++) {
            CompoundTag one = list2.getCompound(i);
            long[] key = one.getLongArray("cells");
            int[] seconds = one.getIntArray("seconds");
            long[] tick2 = one.getLongArray("ticks");
            Long2ObjectOpenHashMap<Presence.PiggyBank> cell2 = new Long2ObjectOpenHashMap();

            for (int j = 0; j < Math.min(key.length, Math.min(seconds.length, tick2.length)); j++) {
                Presence.PiggyBank toward = new Presence.PiggyBank();
                toward.seconds = Float.intBitsToFloat(seconds[j]);
                toward.tick = tick2[j];
                cell2.put(key[j], toward);
            }

            if (!cell2.isEmpty()) {
                p.player2.put(one.getUUID("player"), cell2);
            }
        }

        return p;
    }

    private static final class PiggyBank {
        double seconds;
        long tick;
    }
}
