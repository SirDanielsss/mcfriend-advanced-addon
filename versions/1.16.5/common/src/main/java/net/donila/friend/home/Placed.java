/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.home;

import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.longs.LongArrayList;
import it.unimi.dsi.fastutil.longs.LongIterator;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.block.BlockState;
import net.minecraft.block.FluidBlock;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtList;
import net.minecraft.nbt.NbtLongArray;
import net.minecraft.tag.BlockTags;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.BlockView;
import net.minecraft.world.PersistentState;

public final class Placed
extends PersistentState {
    public Placed() { super(NAME); }
    private static final String NAME = "mcfriend_placed";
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
        ++places;
    }

    public static void placesEnded() {
        if (places > 0) {
            --places;
        }
    }

    public static void reset() {
        places = 0;
    }

    public static Placed of(ServerWorld level) {
        return (Placed)level.getPersistentStateManager().getOrCreate(Placed::new, NAME);
    }

    public static void shiftN(ServerWorld level, BlockPos pos, BlockState was, BlockState became) {
        if (was.getBlock() == became.getBlock()) {
            return;
        }
        Placed mark = Placed.of(level);
        if (places > 0 && !became.isAir() && !(became.getBlock() instanceof FluidBlock)) {
            mark.noteDown(pos);
            mark.remember(pos, level.getTime());
            return;
        }
        if (became.getBlock().isIn(BlockTags.LOGS) && mark.saplingCleared == pos.asLong() && mark.saplingWhen == level.getTime() && mark.grow.add(pos.asLong())) {
            mark.markDirty();
        }
        if (!mark.grow.isEmpty() && !became.getBlock().isIn(BlockTags.LOGS) && mark.grow.remove(pos.asLong())) {
            mark.markDirty();
        }
        if (!mark.exists(pos)) {
            return;
        }
        if (was.getBlock().isIn(BlockTags.SAPLINGS) && became.isAir()) {
            mark.saplingCleared = pos.asLong();
            mark.saplingWhen = level.getTime();
        }
        if (was.getBlock().isIn(BlockTags.SAPLINGS) && became.getBlock().isIn(BlockTags.LOGS) && mark.grow.add(pos.asLong())) {
            mark.markDirty();
        }
        if (!(became.isAir() || became.getBlock() instanceof FluidBlock || was.getCollisionShape((BlockView)level, pos).isEmpty() || became.getCollisionShape((BlockView)level, pos).isEmpty())) {
            return;
        }
        mark.tookOff(pos);
    }

    public boolean exists(BlockPos pos) {
        LongOpenHashSet cell2 = (LongOpenHashSet)this.piece2.get(ChunkPos.toLong((int)(pos.getX() >> 4), (int)(pos.getZ() >> 4)));
        return cell2 != null && cell2.contains(pos.asLong());
    }

    public boolean grow(BlockPos pos) {
        return this.grow.contains(pos.asLong());
    }

    void remember(BlockPos pos, long whenName) {
        int old;
        this.freshWhere.add(pos.asLong());
        this.freshWhen.add(whenName);
        for (old = 0; old < this.freshWhen.size() && whenName - this.freshWhen.getLong(old) > 6000L; ++old) {
        }
        if (old > 0) {
            this.freshWhere.removeElements(0, old);
            this.freshWhen.removeElements(0, old);
        }
    }

    public List<BlockPos> fresh(BlockPos center, int radius, long withOfWhat) {
        ArrayList<BlockPos> found = new ArrayList<BlockPos>();
        for (int i = 0; i < this.freshWhere.size(); ++i) {
            BlockPos p;
            if (this.freshWhen.getLong(i) < withOfWhat || Math.abs((p = BlockPos.fromLong((long)this.freshWhere.getLong(i))).getX() - center.getX()) > radius || Math.abs(p.getY() - center.getY()) > radius || Math.abs(p.getZ() - center.getZ()) > radius) continue;
            found.add(p);
        }
        return found;
    }

    public boolean existsNearby(BlockPos center, int radius) {
        for (int dx = -radius; dx <= radius; ++dx) {
            for (int dz = -radius; dz <= radius; ++dz) {
                int z;
                int x = center.getX() + dx;
                LongOpenHashSet cell2 = (LongOpenHashSet)this.piece2.get(ChunkPos.toLong((int)(x >> 4), (int)((z = center.getZ() + dz) >> 4)));
                if (cell2 == null) continue;
                for (int dy = -radius; dy <= radius; ++dy) {
                    if (!cell2.contains(BlockPos.asLong((int)x, (int)(center.getY() + dy), (int)z))) continue;
                    return true;
                }
            }
        }
        return false;
    }

    public void noteDown(BlockPos pos) {
        long piece3 = ChunkPos.toLong((int)(pos.getX() >> 4), (int)(pos.getZ() >> 4));
        if (((LongOpenHashSet)this.piece2.computeIfAbsent(piece3, toward -> new LongOpenHashSet())).add(pos.asLong())) {
            this.markDirty();
        }
    }

    public void tookOff(BlockPos pos) {
        long piece3 = ChunkPos.toLong((int)(pos.getX() >> 4), (int)(pos.getZ() >> 4));
        LongOpenHashSet cell2 = (LongOpenHashSet)this.piece2.get(piece3);
        if (cell2 != null && cell2.remove(pos.asLong())) {
            if (cell2.isEmpty()) {
                this.piece2.remove(piece3);
            }
            this.markDirty();
        }
    }

    public long[] nearby(BlockPos center, int radius) {
        LongArrayList found = new LongArrayList();
        int towardX0 = center.getX() - radius >> 4;
        int towardX1 = center.getX() + radius >> 4;
        int towardZ0 = center.getZ() - radius >> 4;
        int towardZ1 = center.getZ() + radius >> 4;
        for (int kx = towardX0; kx <= towardX1; ++kx) {
            for (int towardZ = towardZ0; towardZ <= towardZ1; ++towardZ) {
                LongOpenHashSet cell2 = (LongOpenHashSet)this.piece2.get(ChunkPos.toLong((int)kx, (int)towardZ));
                if (cell2 == null) continue;
                LongIterator longIterator = cell2.iterator();
                while (longIterator.hasNext()) {
                    long toward = (Long)longIterator.next();
                    if (Math.abs(BlockPos.unpackLongX((long)toward) - center.getX()) > radius || Math.abs(BlockPos.unpackLongY((long)toward) - center.getY()) > radius || Math.abs(BlockPos.unpackLongZ((long)toward) - center.getZ()) > radius) continue;
                    found.add(toward);
                    if (found.size() < 16384) continue;
                    return found.toLongArray();
                }
            }
        }
        return found.toLongArray();
    }

    public NbtCompound writeNbt(NbtCompound nbt) {
        NbtList list2 = new NbtList();
        for (LongOpenHashSet cell2 : this.piece2.values()) {
            list2.add(new NbtLongArray(cell2.toLongArray()));
        }
        nbt.put("cells", (NbtElement)list2);
        nbt.put("grown", (NbtElement)new NbtLongArray(this.grow.toLongArray()));
        return nbt;
    }

    public void fromTag(NbtCompound tag) {
                NbtList list2 = tag.getList("cells", 12);
        for (int i = 0; i < list2.size(); ++i) {
            long[] lArray = ((NbtLongArray)list2.get(i)).getLongArray();
            int n = lArray.length;
            for (int j = 0; j < n; ++j) {
                long toward = lArray[j];
                this.noteDown(BlockPos.fromLong((long)toward));
            }
        }
        for (long toward : tag.getLongArray("grown")) {
            this.grow.add(toward);
        }
        }
}

