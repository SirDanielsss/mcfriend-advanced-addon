/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.task;
import net.minecraft.nbt.NbtCompound;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.function.Predicate;
import net.donila.friend.McFriend;
import net.donila.friend.box.Box;
import net.donila.friend.drop.Toss;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.task.WoodenThings;
import net.donila.friend.task.IronThings;
import net.donila.friend.task.IronStock;
import net.minecraft.block.AbstractFurnaceBlock;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.entity.AbstractFurnaceBlockEntity;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.inventory.Inventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemConvertible;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.screen.AbstractFurnaceScreenHandler;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.state.property.Property;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkSectionPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.Vec3i;
import net.minecraft.world.World;
import net.minecraft.world.chunk.ChunkSection;
import net.minecraft.world.chunk.WorldChunk;

public final class Furnace {
    public static final int FAR = 32;
    public static final int COBBLE = 8;
    static final int ENTRANCE = 0;
    static final int FUEL = 1;
    static final int EXIT = 2;
    static final int COAL_BURNS = 1600;
    static final int PLANK_BURNS = 300;
    private static final Map<BlockPos, Broke> BROKE = new HashMap<BlockPos, Broke>();

    private Furnace() {
    }

    static AbstractFurnaceBlockEntity there(ServerWorld world3, BlockPos p) {
        AbstractFurnaceBlockEntity furnace2;
        if (p == null || !world3.getBlockState(p).isOf(Blocks.FURNACE)) {
            return null;
        }
        BlockEntity be = world3.getBlockEntity(p);
        return be instanceof AbstractFurnaceBlockEntity ? (furnace2 = (AbstractFurnaceBlockEntity)be) : null;
    }

    static int ore(AbstractFurnaceBlockEntity furnace2) {
        ItemStack s = furnace2.getStack(0);
        return IronThings.raw(s) ? s.getCount() : 0;
    }

    static int ingot(AbstractFurnaceBlockEntity furnace2) {
        ItemStack s = furnace2.getStack(2);
        return IronThings.ingot(s) ? s.getCount() : 0;
    }

    static int burns(ServerWorld world3, AbstractFurnaceBlockEntity furnace2) {
        return furnace2.writeNbt(new NbtCompound()).getShort("BurnTime");
    }

    static int fire(ServerWorld world3, AbstractFurnaceBlockEntity furnace2) {
        ItemStack s = furnace2.getStack(1);
        return Furnace.burns(world3, furnace2) + s.getCount() * AbstractFurnaceBlockEntity.createFuelTimeMap().getOrDefault(s.getItem(), 0);
    }

    static boolean free(ServerWorld world3, BlockPos p) {
        AbstractFurnaceBlockEntity furnace2 = Furnace.there(world3, p);
        if (furnace2 == null || !furnace2.getStack(0).isEmpty() || !furnace2.getStack(2).isEmpty()) {
            return false;
        }
        for (Direction d : Direction.values()) {
            if (!world3.getBlockState(p.offset(d)).isOf(Blocks.HOPPER)) continue;
            return false;
        }
        return true;
    }

    static BlockPos freeNearby(ServerWorld world3, BlockPos where, BlockPos except) {
        BlockPos best = null;
        double nearest = 1024.0;
        for (int kx = ChunkSectionPos.getSectionCoord((int)(where.getX() - 32)); kx <= ChunkSectionPos.getSectionCoord((int)(where.getX() + 32)); ++kx) {
            for (int towardZ = ChunkSectionPos.getSectionCoord((int)(where.getZ() - 32)); towardZ <= ChunkSectionPos.getSectionCoord((int)(where.getZ() + 32)); ++towardZ) {
                WorldChunk piece3 = world3.getChunkManager().getWorldChunk(kx, towardZ);
                if (piece3 == null) continue;
                ChunkSection[] parts = piece3.getSectionArray();
                for (int ch = 0; ch < parts.length; ++ch) {
                    ChunkSection parts2 = parts[ch];
                    int lowerParts = ChunkSectionPos.getBlockCoord((int)(0 + ch));
                    if (parts2 == null || parts2.isEmpty() || Math.abs(lowerParts + 8 - where.getY()) > 24 || !parts2.hasAny(s -> s.isOf(Blocks.FURNACE))) continue;
                    for (int x = 0; x < 16; ++x) {
                        for (int y = 0; y < 16; ++y) {
                            for (int z = 0; z < 16; ++z) {
                                BlockPos p;
                                double d3;
                                if (!parts2.getBlockState(x, y, z).isOf(Blocks.FURNACE) || !((d3 = (p = new BlockPos(ChunkSectionPos.getBlockCoord((int)kx) + x, lowerParts + y, ChunkSectionPos.getBlockCoord((int)towardZ) + z)).getSquaredDistance((Vec3i)where)) <= nearest) || p.equals(except) || !Furnace.free(world3, p)) continue;
                                nearest = d3;
                                best = p;
                            }
                        }
                    }
                }
            }
        }
        return best;
    }

    static BlockPos choice(BoryaEntity who, ServerWorld world3, BlockPos byHome) {
        IronStock emph = who.stockIron();
        if (emph.smelter2() != null) {
            return Furnace.there(world3, emph.smelter2()) != null ? emph.smelter2() : null;
        }
        BlockPos own2 = emph.furnace();
        if (own2 != null && world3.canSetBlock(own2)) {
            if (Furnace.there(world3, own2) == null) {
                emph.furnace(null, false);
            } else if (Furnace.free(world3, own2)) {
                return own2;
            }
        }
        return Furnace.freeNearby(world3, byHome, null);
    }

    static boolean inSack(BoryaEntity who) {
        return Box.has(who.bag(), s -> s.getItem() == Items.FURNACE);
    }

    static boolean withDoes(BoryaEntity who, ServerWorld world3) {
        if (!WoodenThings.takeOutStone(who, 8)) {
            return false;
        }
        ItemStack remainder = who.stow(new ItemStack((ItemConvertible)Items.FURNACE));
        if (!remainder.isEmpty()) {
            who.dropStack(remainder);
        }
        McFriend.LOGGER.info("Боря: железо — сделал печку из {} булыжника", 8);
        return true;
    }

    static boolean setDown2(BoryaEntity who, ServerWorld world3, BlockPos where) {
        if (!WoodenThings.maySetDown(world3, who, where) || Toss.take(who.bag(), new ItemStack((ItemConvertible)Items.FURNACE), 1).isEmpty()) {
            return false;
        }
        if (!world3.getBlockState(where).isAir()) {
            world3.breakBlock(where, false, (Entity)who);
        }
        Direction toward = Direction.getFacing((double)(who.getX() - ((double)where.getX() + 0.5)), (double)0.0, (double)(who.getZ() - ((double)where.getZ() + 0.5)));
        BlockState s = (BlockState)Blocks.FURNACE.getDefaultState().with((Property)AbstractFurnaceBlock.FACING, (Comparable)(toward.getAxis().isHorizontal() ? toward : Direction.NORTH));
        world3.setBlockState(where, s, 3);
        world3.playSound(null, where, s.getSoundGroup().getPlaceSound(), SoundCategory.BLOCKS, 1.0f, 0.8f);
        /* 1.16.5: emitGameEvent вырезан (game events нет) */;
        who.swingHand(Hand.MAIN_HAND);
        return true;
    }

    static boolean tookAway(BoryaEntity who, ServerWorld world3, BlockPos where) {
        AbstractFurnaceBlockEntity furnace2 = Furnace.there(world3, where);
        if (furnace2 == null || !furnace2.isEmpty()) {
            return false;
        }
        who.swingHand(Hand.MAIN_HAND);
        world3.breakBlock(where, false, (Entity)who);
        ItemStack remainder = who.stow(new ItemStack((ItemConvertible)Items.FURNACE));
        if (!remainder.isEmpty()) {
            who.dropStack(remainder);
        }
        return true;
    }

    static int placedOre(BoryaEntity who, AbstractFurnaceBlockEntity furnace2, int howMany) {
        Item kind;
        ItemStack entrance = furnace2.getStack(0);
        if (!entrance.isEmpty() && !IronThings.raw(entrance)) {
            return 0;
        }
        Inventory sack = who.bag();
        Item item = kind = entrance.isEmpty() ? Furnace.ofWhatMore(sack, IronThings::raw) : entrance.getItem();
        if (kind == null) {
            return 0;
        }
        int place3 = entrance.isEmpty() ? new ItemStack((ItemConvertible)kind).getMaxCount() : entrance.getMaxCount() - entrance.getCount();
        ItemStack take = Toss.take(sack, new ItemStack((ItemConvertible)kind), Math.min(howMany, place3));
        if (take.isEmpty()) {
            return 0;
        }
        if (entrance.isEmpty()) {
            furnace2.setStack(0, take);
        } else {
            entrance.increment(take.getCount());
            furnace2.markDirty();
        }
        return take.getCount();
    }

    private static Item ofWhatMore(Inventory sack, Predicate<ItemStack> what) {
        HashMap<Item, Integer> tally = new HashMap<Item, Integer>();
        for (int i = 0; i < sack.size(); ++i) {
            ItemStack s = sack.getStack(i);
            if (s.isEmpty() || !what.test(s)) continue;
            tally.merge(s.getItem(), s.getCount(), Integer::sum);
        }
        return tally.entrySet().stream().max(Map.Entry.comparingByValue()).map(Map.Entry::getKey).orElse(null);
    }

    static boolean heatIt(BoryaEntity who, ServerWorld world3, AbstractFurnaceBlockEntity furnace2, int ore) {
        Item coal;
        int must = ore * 200 - Furnace.fire(world3, furnace2);
        if (must <= 0) {
            return true;
        }
        Inventory sack = who.bag();
        ItemStack firebox = furnace2.getStack(1);
        coal = firebox.isEmpty() ? Furnace.ofWhatMore(sack, IronThings::coal) : (IronThings.coal(firebox) ? firebox.getItem() : null);
        if (coal != null) {
            must -= Furnace.report(who, world3, furnace2, coal, (must + 1600 - 1) / 1600) * 1600;
            firebox = furnace2.getStack(1);
        }
        if (must <= 0) {
            return true;
        }
        if (firebox.isEmpty() || WoodenThings.plank(firebox)) {
            Item plank;
            int plank2 = (must + 300 - 1) / 300;
            WoodenThings.inPlank(who, world3, plank2);
            Item item = plank = firebox.isEmpty() ? Furnace.ofWhatMore(sack, WoodenThings::plank) : firebox.getItem();
            if (plank != null) {
                must -= Furnace.report(who, world3, furnace2, plank, plank2) * 300;
            }
        }
        return must <= 0;
    }

    private static int report(BoryaEntity who, ServerWorld world3, AbstractFurnaceBlockEntity furnace2, Item what, int howMany) {
        ItemStack firebox = furnace2.getStack(1);
        if (!firebox.isEmpty() && !((firebox.getItem() == what))) {
            return 0;
        }
        int place3 = firebox.isEmpty() ? new ItemStack((ItemConvertible)what).getMaxCount() : firebox.getMaxCount() - firebox.getCount();
        ItemStack take = Toss.take(who.bag(), new ItemStack((ItemConvertible)what), Math.min(howMany, place3));
        if (take.isEmpty()) {
            return 0;
        }
        if (firebox.isEmpty()) {
            furnace2.setStack(1, take);
        } else {
            firebox.increment(take.getCount());
            furnace2.markDirty();
        }
        who.stockIron().placedFuel(world3, what);
        McFriend.LOGGER.info("Боря: железо — положил в печку топливо: {} × {}", take.getCount(), what);
        return take.getCount();
    }

    static boolean existsThanHeatIt(BoryaEntity who) {
        return IronThings.cornerByHim(who) > 0 || WoodenThings.inSack(who).inPlank() > 0;
    }

    static int takeIngot(BoryaEntity who, AbstractFurnaceBlockEntity furnace2, int howMany) {
        ItemStack exit = furnace2.getStack(2);
        if (!IronThings.ingot(exit) || howMany <= 0) {
            return 0;
        }
        int n = Math.min(howMany, exit.getCount());
        ItemStack remainder = who.stow(exit.split(n));
        if (!remainder.isEmpty()) {
            exit.increment(remainder.getCount());
        }
        furnace2.markDirty();
        return n - remainder.getCount();
    }

    static void byTakeMy(ServerWorld world3, BlockPos where, int howMany) {
        AbstractFurnaceBlockEntity furnace2 = Furnace.there(world3, where);
        if (furnace2 == null) {
            return;
        }
        int remained = howMany;
        ItemStack exit = furnace2.getStack(2);
        if (IronThings.ingot(exit)) {
            int n = Math.min(remained, exit.getCount());
            exit.decrement(n);
            remained -= n;
        }
        ItemStack entrance = furnace2.getStack(0);
        if (remained > 0 && IronThings.raw(entrance)) {
            entrance.decrement(Math.min(remained, entrance.getCount()));
        }
        furnace2.markDirty();
    }

    static ServerPlayerEntity whoFurnace(ServerWorld world3, BlockPos p) {
        Vec3d center = Vec3d.ofCenter((Vec3i)p);
        ServerPlayerEntity withMenu = null;
        ServerPlayerEntity nearest2 = null;
        double nearestMenu = 64.0;
        double nearest = 36.0;
        for (ServerPlayerEntity player : world3.getPlayers()) {
            if (player.isSpectator() || !player.isAlive()) continue;
            double d3 = player.squaredDistanceTo(center);
            if (player.currentScreenHandler instanceof AbstractFurnaceScreenHandler && d3 <= nearestMenu) {
                nearestMenu = d3;
                withMenu = player;
            }
            if (!(d3 <= nearest)) continue;
            nearest = d3;
            nearest2 = player;
        }
        return withMenu != null ? withMenu : nearest2;
    }

    static int tookFrom(ServerPlayerEntity player, IronStock.What what, Item thing2, int howMany) {
        int remained = howMany;
        ItemStack inHand = player.inventory.getCursorStack();
        if (Furnace.approach2(inHand, what, thing2)) {
            int n = Math.min(remained, inHand.getCount());
            inHand.decrement(n);
            remained -= n;
        }
        PlayerInventory inventory = player.inventory;
        for (int circle = 0; circle < 2 && remained > 0; ++circle) {
            for (int i = 0; i < inventory.size() && remained > 0; ++i) {
                boolean fit;
                ItemStack s = inventory.getStack(i);
                fit = circle == 0 ? Furnace.approach2(s, what, thing2) : (what != IronStock.What.FUEL && IronThings.iron(s));
                if (s.isEmpty() || !fit) continue;
                int n = Math.min(remained, s.getCount());
                s.decrement(n);
                remained -= n;
            }
        }
        inventory.markDirty();
        player.currentScreenHandler.sendContentUpdates();
        player.playerScreenHandler.sendContentUpdates();
        return howMany - remained;
    }

    private static boolean approach2(ItemStack s, IronStock.What what, Item thing2) {
        if (s.isEmpty()) {
            return false;
        }
        return switch (what) {
            default -> throw new IllegalStateException(null, null);
            case INGOT -> IronThings.ingot(s);
            case ORE -> IronThings.raw(s);
            case FUEL -> s.getItem() == thing2;
        };
    }

    public static void broke2(World level, PlayerEntity player, BlockPos where, BlockState what) {
        ServerWorld world3;
        block3: {
            block2: {
                if (!(level instanceof ServerWorld)) break block2;
                world3 = (ServerWorld)level;
                if (what.isOf(Blocks.FURNACE)) break block3;
            }
            return;
        }
        long now2 = world3.getTime();
        BROKE.values().removeIf(with -> now2 - with.whenName() > 200L || now2 < with.whenName());
        BROKE.put(where.toImmutable(), new Broke(player.getUuid(), now2));
    }

    static UUID whoBroke(ServerWorld world3, BlockPos where) {
        Broke with = BROKE.remove(where);
        return with != null && world3.getTime() - with.whenName() <= 200L && world3.getTime() >= with.whenName() ? with.who2() : null;
    }

    private record Broke(UUID who2, long whenName) {
    }
}

