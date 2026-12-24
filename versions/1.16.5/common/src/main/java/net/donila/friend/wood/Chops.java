/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.wood;
import net.donila.friend.platform.Platform;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.donila.friend.wood.Axes;
import net.donila.friend.wood.Trees;
import net.minecraft.block.Block;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtList;
import net.minecraft.nbt.NbtString;
import net.minecraft.util.registry.Registry;
import net.minecraft.tag.ItemTags;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.PersistentState;
import net.minecraft.world.World;

public final class Chops {
    static final int REMEMBERS = 5;
    public static final long BREAK_TIME = 600L;
    private static volatile Recall now2 = new Recall();

    private Chops() {
    }

    public static void register() {
        Platform.get().events().worldLoad((server, world3) -> {
            if (world3.getRegistryKey() == World.OVERWORLD) {
                now2 = Recall.of(world3);
            }
        });
        Platform.get().events().serverStopped(server -> {
            now2 = new Recall();
        });
        Platform.get().events().blockBroken((world3, player, where, what, block) -> {
            ServerWorld server;
            ServerPlayerEntity who2;
            block5: {
                block4: {
                    if (!(player instanceof ServerPlayerEntity)) break block4;
                    who2 = (ServerPlayerEntity)player;
                    if (!(world3 instanceof ServerWorld)) break block4;
                    server = (ServerWorld)world3;
                    if (Trees.log(what)) break block5;
                }
                return;
            }
            if (!Chops.leafNearby(server, where)) {
                return;
            }
            Recall.of(server).chop(who2.getUuid(), new Chop(server.getTime(), where.toImmutable(), what.getBlock(), Axes.tier(who2.getMainHandStack())));
        });
    }

    static boolean leafNearby(ServerWorld world3, BlockPos where) {
        for (BlockPos p : BlockPos.iterate((BlockPos)where.add(-2, -1, -2), (BlockPos)where.add(2, 3, 2))) {
            if (!Trees.aliveLeaf(world3.getBlockState(p))) continue;
            return true;
        }
        return false;
    }

    public static Set<Block> species(ServerWorld world3, UUID who2) {
        Object object;
        LinkedHashSet<Block> species = new LinkedHashSet<Block>(Recall.of(world3).species(who2));
        if (who2 != null && (object = world3.getPlayerByUuid(who2)) instanceof ServerPlayerEntity) {
            ServerPlayerEntity player = (ServerPlayerEntity)object;
            for (ItemStack s : player.inventory.main) {
                Item item;
                if (!s.getItem().isIn(ItemTags.LOGS) || !((item = s.getItem()) instanceof BlockItem)) continue;
                BlockItem b = (BlockItem)item;
                species.add(b.getBlock());
            }
        }
        return species;
    }

    public static long series2(UUID who2) {
        return now2.series2(who2);
    }

    public static void forgets(UUID who2) {
        now2.forgets(who2);
    }

    public static void choppedWood(ServerPlayerEntity who2, BlockPos where, Block species, int axe) {
        Recall.of(who2.getServerWorld()).chop(who2.getUuid(), new Chop(who2.getServerWorld().getTime(), where.toImmutable(), species, axe));
    }

    public static Chop last2(UUID who2) {
        return now2.last2(who2);
    }

    public static final class Recall
    extends PersistentState {
        public Recall() { super(NAME); }
        static final String NAME = "mcfriend_chops";
        private final Map<UUID, Deque<Identifier>> species = new HashMap<UUID, Deque<Identifier>>();
        private final Map<UUID, Deque<Chop>> choppedWood = new HashMap<UUID, Deque<Chop>>();
        private final Map<UUID, Long> series = new HashMap<UUID, Long>();
        static final String CHOPPED_WOOD = "рубки";
        static final String SERIES = "серии";

        public static Recall of(ServerWorld world3) {
            return (Recall)world3.getServer().getOverworld().getPersistentStateManager().getOrCreate(Recall::new, NAME);
        }

        void chop(UUID who2, Chop r2) {
            Deque my = this.choppedWood.computeIfAbsent(who2, toward -> new ArrayDeque());
            if (my.isEmpty() || r2.whenName() - ((Chop)my.peekFirst()).whenName() > 600L) {
                this.series.put(who2, r2.whenName());
            }
            my.addFirst(r2);
            while (my.size() > 40) {
                my.removeLast();
            }
            this.logHouse(who2, r2.species());
            this.markDirty();
        }

        Chop last2(UUID who2) {
            Deque<Chop> my = this.choppedWood.get(who2);
            return my == null || my.isEmpty() ? null : my.peekFirst();
        }

        long series2(UUID who2) {
            return this.series.getOrDefault(who2, -1L);
        }

        void forgets(UUID who2) {
            boolean was = this.choppedWood.remove(who2) != null;
            if (was |= this.series.remove(who2) != null) {
                this.markDirty();
            }
        }

        void logHouse(UUID who2, Block species) {
            Deque my;
            Identifier name = Registry.BLOCK.getId(species);
            if (name.equals((my = this.species.computeIfAbsent(who2, toward -> new ArrayDeque())).peekFirst())) {
                return;
            }
            my.remove(name);
            my.addFirst(name);
            while (my.size() > 5) {
                my.removeLast();
            }
            this.markDirty();
        }

        public List<Block> species(UUID who2) {
            ArrayList<Block> all = new ArrayList<Block>();
            for (Identifier name : (Deque<Identifier>)this.species.getOrDefault(who2, new ArrayDeque<Identifier>())) {
                Registry.BLOCK.getOrEmpty(name).ifPresent(all::add);
            }
            return all;
        }

        public NbtCompound writeNbt(NbtCompound nbt) {
            for (Map.Entry<UUID, Deque<Identifier>> entry : this.species.entrySet()) {
                NbtList nbtList = new NbtList();
                for (Identifier name : entry.getValue()) {
                    nbtList.add(NbtString.of((String)name.toString()));
                }
                nbt.put(entry.getKey().toString(), (NbtElement)nbtList);
            }
            NbtCompound choppedWood = new NbtCompound();
            for (Map.Entry<UUID, Deque<Chop>> entry : this.choppedWood.entrySet()) {
                NbtList list2 = new NbtList();
                for (Chop r2 : entry.getValue()) {
                    NbtCompound one = new NbtCompound();
                    one.putLong("когда", r2.whenName());
                    one.putLong("где", r2.where().asLong());
                    one.putString("порода", Registry.BLOCK.getId(r2.species()).toString());
                    one.putInt("топор", r2.axe());
                    list2.add(one);
                }
                choppedWood.put(entry.getKey().toString(), (NbtElement)list2);
            }
            nbt.put(CHOPPED_WOOD, (NbtElement)choppedWood);
            NbtCompound nbtCompound = new NbtCompound();
            this.series.forEach((who2, with) -> nbtCompound.putLong(who2.toString(), with.longValue()));
            nbt.put(SERIES, (NbtElement)nbtCompound);
            return nbt;
        }

        public void fromTag(NbtCompound tag) {
            Identifier name;
            NbtCompound choppedWood = tag.getCompound(CHOPPED_WOOD);
            for (String who2 : choppedWood.getKeys()) {
                try {
                    ArrayDeque<Chop> my = new ArrayDeque<Chop>();
                    for (NbtElement tr : choppedWood.getList(who2, 10)) {
                        NbtCompound one = (NbtCompound)tr;
                        name = Identifier.tryParse((String)one.getString("порода"));
                        Block species = name == null ? null : (Block)Registry.BLOCK.getOrEmpty(name).orElse(null);
                        if (species == null) continue;
                        my.addLast(new Chop(one.getLong("когда"), BlockPos.fromLong((long)one.getLong("где")), species, one.getInt("топор")));
                    }
                    this.choppedWood.put(UUID.fromString(who2), my);
                }
                catch (IllegalArgumentException my) {}
            }
            NbtCompound series = tag.getCompound(SERIES);
            for (String who2 : series.getKeys()) {
                try {
                    this.series.put(UUID.fromString(who2), series.getLong(who2));
                }
                catch (IllegalArgumentException illegalArgumentException) {}
            }
            for (String who2 : tag.getKeys()) {
                try {
                    ArrayDeque<Identifier> my = new ArrayDeque<Identifier>();
                    for (NbtElement tr : tag.getList(who2, 8)) {
                        name = Identifier.tryParse((String)tr.asString());
                        if (name == null) continue;
                        my.addLast(name);
                    }
                    this.species.put(UUID.fromString(who2), my);
                }
                catch (IllegalArgumentException illegalArgumentException) {}
            }
        }
    }

    public record Chop(long whenName, BlockPos where, Block species, int axe) {
    }
}

