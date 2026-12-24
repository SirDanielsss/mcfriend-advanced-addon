package net.donila.friend.home;

import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.longs.LongArrayList;
import it.unimi.dsi.fastutil.longs.LongIterator;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.LongArrayTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.saveddata.SavedData;

public final class Placed extends SavedData {
    private static final String NAME = "mcfriend_placed";
    public static final Factory<Placed> FACTORY = new Factory<>(Placed::new, Placed::load, null);
    private static final int BOUND = 16384;
    private final Long2ObjectOpenHashMap<LongOpenHashSet> piece2 = new Long2ObjectOpenHashMap();
    private static int places;
    private final LongOpenHashSet grow = new LongOpenHashSet();
    private long saplingCleared = Long.MIN_VALUE;
    private long saplingWhen = -1L;
    private final LongArrayList freshWhere = new LongArrayList();
    private final LongArrayList freshWhen = new LongArrayList();
    public static final long REMEMBERS_FRESH = 6000L;

    public static void placesBegan() {
        places++;
    }

    public static void placesEnded() {
        if (places > 0) {
            places--;
        }
    }

    public static void reset() {
        places = 0;
    }

    public static Placed of(ServerLevel level) {
        return (Placed)level.getDataStorage().computeIfAbsent(FACTORY, "mcfriend_placed");
    }

    public static void shiftN(ServerLevel level, BlockPos pos, BlockState was, BlockState became) {
        if (was.getBlock() != became.getBlock()) {
            Placed mark = of(level);
            if (places > 0 && !became.isAir() && !(became.getBlock() instanceof LiquidBlock)) {
                mark.noteDown(pos);
                mark.remember(pos, level.getGameTime());
            } else {
                if (became.is(BlockTags.LOGS)
                    && mark.saplingCleared == pos.asLong()
                    && mark.saplingWhen == level.getGameTime()
                    && mark.grow.add(pos.asLong())) {
                    mark.setDirty();
                }

                if (!mark.grow.isEmpty() && !became.is(BlockTags.LOGS) && mark.grow.remove(pos.asLong())) {
                    mark.setDirty();
                }

                if (mark.exists(pos)) {
                    if (was.is(BlockTags.SAPLINGS) && became.isAir()) {
                        mark.saplingCleared = pos.asLong();
                        mark.saplingWhen = level.getGameTime();
                    }

                    if (was.is(BlockTags.SAPLINGS) && became.is(BlockTags.LOGS) && mark.grow.add(pos.asLong())) {
                        mark.setDirty();
                    }

                    if (became.isAir()
                        || became.getBlock() instanceof LiquidBlock
                        || was.getCollisionShape(level, pos).isEmpty()
                        || became.getCollisionShape(level, pos).isEmpty()) {
                        mark.tookOff(pos);
                    }
                }
            }
        }
    }

    public boolean exists(BlockPos pos) {
        LongOpenHashSet cell2 = (LongOpenHashSet)this.piece2.get(ChunkPos.asLong(pos.getX() >> 4, pos.getZ() >> 4));
        return cell2 != null && cell2.contains(pos.asLong());
    }

    public boolean grow(BlockPos pos) {
        return this.grow.contains(pos.asLong());
    }

    void remember(BlockPos pos, long whenName) {
        this.freshWhere.add(pos.asLong());
        this.freshWhen.add(whenName);
        int old = 0;

        while (old < this.freshWhen.size() && whenName - this.freshWhen.getLong(old) > 6000L) {
            old++;
        }

        if (old > 0) {
            this.freshWhere.removeElements(0, old);
            this.freshWhen.removeElements(0, old);
        }
    }

    public List<BlockPos> fresh(BlockPos center, int radius, long withOfWhat) {
        List<BlockPos> found = new ArrayList<>();

        for (int i = 0; i < this.freshWhere.size(); i++) {
            if (this.freshWhen.getLong(i) >= withOfWhat) {
                BlockPos p = BlockPos.of(this.freshWhere.getLong(i));
                if (Math.abs(p.getX() - center.getX()) <= radius && Math.abs(p.getY() - center.getY()) <= radius && Math.abs(p.getZ() - center.getZ()) <= radius) {
                    found.add(p);
                }
            }
        }

        return found;
    }

    public boolean existsNearby(BlockPos center, int radius) {
        for (int dx = -radius; dx <= radius; dx++) {
            for (int dz = -radius; dz <= radius; dz++) {
                int x = center.getX() + dx;
                int z = center.getZ() + dz;
                LongOpenHashSet cell2 = (LongOpenHashSet)this.piece2.get(ChunkPos.asLong(x >> 4, z >> 4));
                if (cell2 != null) {
                    for (int dy = -radius; dy <= radius; dy++) {
                        if (cell2.contains(BlockPos.asLong(x, center.getY() + dy, z))) {
                            return true;
                        }
                    }
                }
            }
        }

        return false;
    }

    public void noteDown(BlockPos pos) {
        long piece3 = ChunkPos.asLong(pos.getX() >> 4, pos.getZ() >> 4);
        if (((LongOpenHashSet)this.piece2.computeIfAbsent(piece3, toward -> new LongOpenHashSet())).add(pos.asLong())) {
            this.setDirty();
        }
    }

    public void tookOff(BlockPos pos) {
        long piece3 = ChunkPos.asLong(pos.getX() >> 4, pos.getZ() >> 4);
        LongOpenHashSet cell2 = (LongOpenHashSet)this.piece2.get(piece3);
        if (cell2 != null && cell2.remove(pos.asLong())) {
            if (cell2.isEmpty()) {
                this.piece2.remove(piece3);
            }

            this.setDirty();
        }
    }

    public long[] nearby(BlockPos center, int radius) {
        LongArrayList found = new LongArrayList();
        int towardX0 = center.getX() - radius >> 4;
        int towardX1 = center.getX() + radius >> 4;
        int towardZ0 = center.getZ() - radius >> 4;
        int towardZ1 = center.getZ() + radius >> 4;

        for (int kx = towardX0; kx <= towardX1; kx++) {
            for (int towardZ = towardZ0; towardZ <= towardZ1; towardZ++) {
                LongOpenHashSet cell2 = (LongOpenHashSet)this.piece2.get(ChunkPos.asLong(kx, towardZ));
                if (cell2 != null) {
                    LongIterator var11 = cell2.iterator();

                    while (var11.hasNext()) {
                        long toward = (Long)var11.next();
                        if (Math.abs(BlockPos.getX(toward) - center.getX()) <= radius
                            && Math.abs(BlockPos.getY(toward) - center.getY()) <= radius
                            && Math.abs(BlockPos.getZ(toward) - center.getZ()) <= radius) {
                            found.add(toward);
                            if (found.size() >= 16384) {
                                return found.toLongArray();
                            }
                        }
                    }
                }
            }
        }

        return found.toLongArray();
    }

    public CompoundTag save(CompoundTag nbt, Provider registryLookup) {
        ListTag list2 = new ListTag();
        ObjectIterator var4 = this.piece2.values().iterator();

        while (var4.hasNext()) {
            LongOpenHashSet cell2 = (LongOpenHashSet)var4.next();
            list2.add(new LongArrayTag(cell2.toLongArray()));
        }

        nbt.put("cells", list2);
        nbt.put("grown", new LongArrayTag(this.grow.toLongArray()));
        return nbt;
    }

    public static Placed load(CompoundTag tag, Provider registries) {
        Placed mark = new Placed();
        ListTag list2 = tag.getList("cells", 12);

        for (int i = 0; i < list2.size(); i++) {
            for (long toward : ((LongArrayTag)list2.get(i)).getAsLongArray()) {
                mark.noteDown(BlockPos.of(toward));
            }
        }

        for (long toward : tag.getLongArray("grown")) {
            mark.grow.add(toward);
        }

        return mark;
    }
}
