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
import java.util.Map.Entry;


import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.saveddata.SavedData;

public final class Chops {
    static final int REMEMBERS = 5;
    public static final long BREAK_TIME = 600L;
    private static volatile Chops.Recall now2 = new Chops.Recall();

    private Chops() {
    }

    public static void register() {
        Platform.get().events().worldLoad((server, world3) -> {
            if (world3.dimension() == Level.OVERWORLD) {
                now2 = Chops.Recall.of(world3);
            }
        });
        Platform.get().events().serverStopped(server -> now2 = new Chops.Recall());
        Platform.get().events().blockBroken(
                (world3, player, where, what, block) -> {
                    if (player instanceof ServerPlayer who2 && world3 instanceof ServerLevel server && Trees.log(what)) {
                        if (leafNearby(server, where)) {
                            Chops.Recall.of(server)
                                .chop(
                                    who2.getUUID(), new Chops.Chop(server.getGameTime(), where.immutable(), what.getBlock(), Axes.tier(who2.getMainHandItem()))
                                );
                        }
                    }
                }
            );
    }

    static boolean leafNearby(ServerLevel world3, BlockPos where) {
        for (BlockPos p : BlockPos.betweenClosed(where.offset(-2, -1, -2), where.offset(2, 3, 2))) {
            if (Trees.aliveLeaf(world3.getBlockState(p))) {
                return true;
            }
        }

        return false;
    }

    public static Set<Block> species(ServerLevel world3, UUID who2) {
        Set<Block> species = new LinkedHashSet<>(Chops.Recall.of(world3).species(who2));
        if (who2 != null && world3.getPlayerByUUID(who2) instanceof ServerPlayer player) {
            for (ItemStack s : player.getInventory().items) {
                if (s.is(ItemTags.LOGS) && s.getItem() instanceof BlockItem b) {
                    species.add(b.getBlock());
                }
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

    public static void choppedWood(ServerPlayer who2, BlockPos where, Block species, int axe) {
        Chops.Recall.of(who2.serverLevel()).chop(who2.getUUID(), new Chops.Chop(who2.serverLevel().getGameTime(), where.immutable(), species, axe));
    }

    public static Chops.Chop last2(UUID who2) {
        return now2.last2(who2);
    }

    public static final class Recall extends SavedData {
        static final Factory<Chops.Recall> FACTORY = new Factory<>(Chops.Recall::new, Chops.Recall::load, null);
        static final String NAME = "mcfriend_chops";
        private final Map<UUID, Deque<ResourceLocation>> species = new HashMap<>();
        private final Map<UUID, Deque<Chops.Chop>> choppedWood = new HashMap<>();
        private final Map<UUID, Long> series = new HashMap<>();
        static final String CHOPPED_WOOD = "рубки";
        static final String SERIES = "серии";

        public static Chops.Recall of(ServerLevel world3) {
            return (Chops.Recall)world3.getServer().overworld().getDataStorage().computeIfAbsent(FACTORY, "mcfriend_chops");
        }

        void chop(UUID who2, Chops.Chop r2) {
            Deque<Chops.Chop> my = this.choppedWood.computeIfAbsent(who2, toward -> new ArrayDeque<>());
            if (my.isEmpty() || r2.whenName() - my.peekFirst().whenName() > 600L) {
                this.series.put(who2, r2.whenName());
            }

            my.addFirst(r2);

            while (my.size() > 40) {
                my.removeLast();
            }

            this.logHouse(who2, r2.species());
            this.setDirty();
        }

        Chops.Chop last2(UUID who2) {
            Deque<Chops.Chop> my = this.choppedWood.get(who2);
            return my != null && !my.isEmpty() ? my.peekFirst() : null;
        }

        long series2(UUID who2) {
            return this.series.getOrDefault(who2, -1L);
        }

        void forgets(UUID who2) {
            boolean was = this.choppedWood.remove(who2) != null;
            was |= this.series.remove(who2) != null;
            if (was) {
                this.setDirty();
            }
        }

        void logHouse(UUID who2, Block species) {
            ResourceLocation name = BuiltInRegistries.BLOCK.getKey(species);
            Deque<ResourceLocation> my = this.species.computeIfAbsent(who2, toward -> new ArrayDeque<>());
            if (!name.equals(my.peekFirst())) {
                my.remove(name);
                my.addFirst(name);

                while (my.size() > 5) {
                    my.removeLast();
                }

                this.setDirty();
            }
        }

        public List<Block> species(UUID who2) {
            List<Block> all = new ArrayList<>();

            for (ResourceLocation name : this.species.getOrDefault(who2, new ArrayDeque<>())) {
                BuiltInRegistries.BLOCK.getOptional(name).ifPresent(all::add);
            }

            return all;
        }

        public CompoundTag save(CompoundTag nbt, Provider registryLookup) {
            for (Entry<UUID, Deque<ResourceLocation>> e : this.species.entrySet()) {
                ListTag list2 = new ListTag();

                for (ResourceLocation name : e.getValue()) {
                    list2.add(StringTag.valueOf(name.toString()));
                }

                nbt.put(e.getKey().toString(), list2);
            }

            CompoundTag choppedWood = new CompoundTag();

            for (Entry<UUID, Deque<Chops.Chop>> e : this.choppedWood.entrySet()) {
                ListTag list2 = new ListTag();

                for (Chops.Chop r2 : e.getValue()) {
                    CompoundTag one = new CompoundTag();
                    one.putLong("когда", r2.whenName());
                    one.putLong("где", r2.where().asLong());
                    one.putString("порода", BuiltInRegistries.BLOCK.getKey(r2.species()).toString());
                    one.putInt("топор", r2.axe());
                    list2.add(one);
                }

                choppedWood.put(e.getKey().toString(), list2);
            }

            nbt.put("рубки", choppedWood);
            CompoundTag series = new CompoundTag();
            this.series.forEach((who2, with) -> series.putLong(who2.toString(), with));
            nbt.put("серии", series);
            return nbt;
        }

        public static Chops.Recall load(CompoundTag tag, Provider registries) {
            Chops.Recall p = new Chops.Recall();
            CompoundTag choppedWood = tag.getCompound("рубки");

            for (String who2 : choppedWood.getAllKeys()) {
                try {
                    Deque<Chops.Chop> my = new ArrayDeque<>();

                    for (Tag tr : choppedWood.getList(who2, 10)) {
                        CompoundTag one = (CompoundTag)tr;
                        ResourceLocation name = ResourceLocation.tryParse(one.getString("порода"));
                        Block species = name == null ? null : (Block)BuiltInRegistries.BLOCK.getOptional(name).orElse(null);
                        if (species != null) {
                            my.addLast(new Chops.Chop(one.getLong("когда"), BlockPos.of(one.getLong("где")), species, one.getInt("топор")));
                        }
                    }

                    p.choppedWood.put(UUID.fromString(who2), my);
                } catch (IllegalArgumentException var14) {
                }
            }

            CompoundTag series = tag.getCompound("серии");

            for (String who2 : series.getAllKeys()) {
                try {
                    p.series.put(UUID.fromString(who2), series.getLong(who2));
                } catch (IllegalArgumentException var12) {
                }
            }

            for (String who2 : tag.getAllKeys()) {
                try {
                    Deque<ResourceLocation> my = new ArrayDeque<>();

                    for (Tag tr : tag.getList(who2, 8)) {
                        ResourceLocation name = ResourceLocation.tryParse(tr.getAsString());
                        if (name != null) {
                            my.addLast(name);
                        }
                    }

                    p.species.put(UUID.fromString(who2), my);
                } catch (IllegalArgumentException var13) {
                }
            }

            return p;
        }
    }

    public record Chop(long whenName, BlockPos where, Block species, int axe) {
    }
}
