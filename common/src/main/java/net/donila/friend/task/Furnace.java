package net.donila.friend.task;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.Map.Entry;
import java.util.function.Predicate;
import net.donila.friend.McFriend;
import net.donila.friend.box.Box;
import net.donila.friend.drop.Toss;
import net.donila.friend.entity.BoryaEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.SectionPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Container;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractFurnaceMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.AbstractFurnaceBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.gameevent.GameEvent.Context;
import net.minecraft.world.phys.Vec3;

public final class Furnace {
    public static final int FAR = 32;
    public static final int COBBLE = 8;
    static final int ENTRANCE = 0;
    static final int FUEL = 1;
    static final int EXIT = 2;
    static final int COAL_BURNS = 1600;
    static final int PLANK_BURNS = 300;
    private static final Map<BlockPos, Furnace.Broke> BROKE = new HashMap<>();

    private Furnace() {
    }

    static AbstractFurnaceBlockEntity there(ServerLevel world3, BlockPos p) {
        if (p != null && world3.getBlockState(p).is(Blocks.FURNACE)) {
            return world3.getBlockEntity(p) instanceof AbstractFurnaceBlockEntity furnace2 ? furnace2 : null;
        } else {
            return null;
        }
    }

    static int ore(AbstractFurnaceBlockEntity furnace2) {
        ItemStack s = furnace2.getItem(0);
        return IronThings.raw(s) ? s.getCount() : 0;
    }

    static int ingot(AbstractFurnaceBlockEntity furnace2) {
        ItemStack s = furnace2.getItem(2);
        return IronThings.ingot(s) ? s.getCount() : 0;
    }

    static int burns(ServerLevel world3, AbstractFurnaceBlockEntity furnace2) {
        return furnace2.saveWithoutMetadata(world3.registryAccess()).getShort("BurnTime");
    }

    static int fire(ServerLevel world3, AbstractFurnaceBlockEntity furnace2) {
        ItemStack s = furnace2.getItem(1);
        return burns(world3, furnace2) + s.getCount() * AbstractFurnaceBlockEntity.getFuel().getOrDefault(s.getItem(), 0);
    }

    static boolean free(ServerLevel world3, BlockPos p) {
        AbstractFurnaceBlockEntity furnace2 = there(world3, p);
        if (furnace2 != null && furnace2.getItem(0).isEmpty() && furnace2.getItem(2).isEmpty()) {
            for (Direction d : Direction.values()) {
                if (world3.getBlockState(p.relative(d)).is(Blocks.HOPPER)) {
                    return false;
                }
            }

            return true;
        } else {
            return false;
        }
    }

    static BlockPos freeNearby(ServerLevel world3, BlockPos where, BlockPos except) {
        BlockPos best = null;
        double nearest = 1024.0;

        for (int kx = SectionPos.blockToSectionCoord(where.getX() - 32); kx <= SectionPos.blockToSectionCoord(where.getX() + 32); kx++) {
            for (int towardZ = SectionPos.blockToSectionCoord(where.getZ() - 32); towardZ <= SectionPos.blockToSectionCoord(where.getZ() + 32); towardZ++) {
                LevelChunk piece3 = world3.getChunkSource().getChunkNow(kx, towardZ);
                if (piece3 != null) {
                    LevelChunkSection[] parts = piece3.getSections();

                    for (int ch = 0; ch < parts.length; ch++) {
                        LevelChunkSection parts2 = parts[ch];
                        int lowerParts = SectionPos.sectionToBlockCoord(piece3.getMinSection() + ch);
                        if (parts2 != null && !parts2.hasOnlyAir() && Math.abs(lowerParts + 8 - where.getY()) <= 24 && parts2.maybeHas(s -> s.is(Blocks.FURNACE))) {
                            for (int x = 0; x < 16; x++) {
                                for (int y = 0; y < 16; y++) {
                                    for (int z = 0; z < 16; z++) {
                                        if (parts2.getBlockState(x, y, z).is(Blocks.FURNACE)) {
                                            BlockPos p = new BlockPos(
                                                SectionPos.sectionToBlockCoord(kx) + x, lowerParts + y, SectionPos.sectionToBlockCoord(towardZ) + z
                                            );
                                            double d3 = p.distSqr(where);
                                            if (d3 <= nearest && !p.equals(except) && free(world3, p)) {
                                                nearest = d3;
                                                best = p;
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        return best;
    }

    static BlockPos choice(BoryaEntity who, ServerLevel world3, BlockPos byHome) {
        IronStock emph = who.stockIron();
        if (emph.smelter2() != null) {
            return there(world3, emph.smelter2()) != null ? emph.smelter2() : null;
        }

        BlockPos own2 = emph.furnace();
        if (own2 != null && world3.isLoaded(own2)) {
            if (there(world3, own2) == null) {
                emph.furnace(null, false);
            } else if (free(world3, own2)) {
                return own2;
            }
        }

        return freeNearby(world3, byHome, null);
    }

    static boolean inSack(BoryaEntity who) {
        return Box.has(who.bag(), s -> s.is(Items.FURNACE));
    }

    static boolean withDoes(BoryaEntity who, ServerLevel world3) {
        if (!WoodenThings.takeOutStone(who, 8)) {
            return false;
        }

        ItemStack remainder = who.stow(new ItemStack(Items.FURNACE));
        if (!remainder.isEmpty()) {
            who.spawnAtLocation(remainder);
        }

        McFriend.LOGGER.info("Боря: железо — сделал печку из {} булыжника", 8);
        return true;
    }

    static boolean setDown2(BoryaEntity who, ServerLevel world3, BlockPos where) {
        if (WoodenThings.maySetDown(world3, who, where) && !Toss.take(who.bag(), new ItemStack(Items.FURNACE), 1).isEmpty()) {
            if (!world3.getBlockState(where).isAir()) {
                world3.destroyBlock(where, false, who);
            }

            Direction toward = Direction.getNearest(who.getX() - (where.getX() + 0.5), 0.0, who.getZ() - (where.getZ() + 0.5));
            BlockState s = (BlockState)Blocks.FURNACE.defaultBlockState().setValue(AbstractFurnaceBlock.FACING, toward.getAxis().isHorizontal() ? toward : Direction.NORTH);
            world3.setBlock(where, s, 3);
            world3.playSound(null, where, s.getSoundType().getPlaceSound(), SoundSource.BLOCKS, 1.0F, 0.8F);
            world3.gameEvent(GameEvent.BLOCK_PLACE, where, Context.of(who, s));
            who.swing(InteractionHand.MAIN_HAND);
            return true;
        } else {
            return false;
        }
    }

    static boolean tookAway(BoryaEntity who, ServerLevel world3, BlockPos where) {
        AbstractFurnaceBlockEntity furnace2 = there(world3, where);
        if (furnace2 != null && furnace2.isEmpty()) {
            who.swing(InteractionHand.MAIN_HAND);
            world3.destroyBlock(where, false, who);
            ItemStack remainder = who.stow(new ItemStack(Items.FURNACE));
            if (!remainder.isEmpty()) {
                who.spawnAtLocation(remainder);
            }

            return true;
        } else {
            return false;
        }
    }

    static int placedOre(BoryaEntity who, AbstractFurnaceBlockEntity furnace2, int howMany) {
        ItemStack entrance = furnace2.getItem(0);
        if (!entrance.isEmpty() && !IronThings.raw(entrance)) {
            return 0;
        }

        Container sack = who.bag();
        Item kind = entrance.isEmpty() ? ofWhatMore(sack, IronThings::raw) : entrance.getItem();
        if (kind == null) {
            return 0;
        }

        int place3 = entrance.isEmpty() ? new ItemStack(kind).getMaxStackSize() : entrance.getMaxStackSize() - entrance.getCount();
        ItemStack take = Toss.take(sack, new ItemStack(kind), Math.min(howMany, place3));
        if (take.isEmpty()) {
            return 0;
        }

        if (entrance.isEmpty()) {
            furnace2.setItem(0, take);
        } else {
            entrance.grow(take.getCount());
            furnace2.setChanged();
        }

        return take.getCount();
    }

    private static Item ofWhatMore(Container sack, Predicate<ItemStack> what) {
        Map<Item, Integer> tally = new HashMap<>();

        for (int i = 0; i < sack.getContainerSize(); i++) {
            ItemStack s = sack.getItem(i);
            if (!s.isEmpty() && what.test(s)) {
                tally.merge(s.getItem(), s.getCount(), Integer::sum);
            }
        }

        return tally.entrySet().stream().max(Entry.comparingByValue()).map(Entry::getKey).orElse(null);
    }

    static boolean heatIt(BoryaEntity who, ServerLevel world3, AbstractFurnaceBlockEntity furnace2, int ore) {
        int must = ore * 200 - fire(world3, furnace2);
        if (must <= 0) {
            return true;
        }

        Container sack = who.bag();
        ItemStack firebox = furnace2.getItem(1);
        Item coal = firebox.isEmpty() ? ofWhatMore(sack, IronThings::coal) : (IronThings.coal(firebox) ? firebox.getItem() : null);
        if (coal != null) {
            must -= report(who, world3, furnace2, coal, (must + 1600 - 1) / 1600) * 1600;
            firebox = furnace2.getItem(1);
        }

        if (must <= 0) {
            return true;
        }

        if (firebox.isEmpty() || WoodenThings.plank(firebox)) {
            int plank2 = (must + 300 - 1) / 300;
            WoodenThings.inPlank(who, world3, plank2);
            Item plank = firebox.isEmpty() ? ofWhatMore(sack, WoodenThings::plank) : firebox.getItem();
            if (plank != null) {
                must -= report(who, world3, furnace2, plank, plank2) * 300;
            }
        }

        return must <= 0;
    }

    private static int report(BoryaEntity who, ServerLevel world3, AbstractFurnaceBlockEntity furnace2, Item what, int howMany) {
        ItemStack firebox = furnace2.getItem(1);
        if (!firebox.isEmpty() && !firebox.is(what)) {
            return 0;
        }

        int place3 = firebox.isEmpty() ? new ItemStack(what).getMaxStackSize() : firebox.getMaxStackSize() - firebox.getCount();
        ItemStack take = Toss.take(who.bag(), new ItemStack(what), Math.min(howMany, place3));
        if (take.isEmpty()) {
            return 0;
        }

        if (firebox.isEmpty()) {
            furnace2.setItem(1, take);
        } else {
            firebox.grow(take.getCount());
            furnace2.setChanged();
        }

        who.stockIron().placedFuel(world3, what);
        McFriend.LOGGER.info("Боря: железо — положил в печку топливо: {} × {}", take.getCount(), what);
        return take.getCount();
    }

    static boolean existsThanHeatIt(BoryaEntity who) {
        return IronThings.cornerByHim(who) > 0 || WoodenThings.inSack(who).inPlank() > 0;
    }

    static int takeIngot(BoryaEntity who, AbstractFurnaceBlockEntity furnace2, int howMany) {
        ItemStack exit = furnace2.getItem(2);
        if (IronThings.ingot(exit) && howMany > 0) {
            int n = Math.min(howMany, exit.getCount());
            ItemStack remainder = who.stow(exit.split(n));
            if (!remainder.isEmpty()) {
                exit.grow(remainder.getCount());
            }

            furnace2.setChanged();
            return n - remainder.getCount();
        } else {
            return 0;
        }
    }

    static void byTakeMy(ServerLevel world3, BlockPos where, int howMany) {
        AbstractFurnaceBlockEntity furnace2 = there(world3, where);
        if (furnace2 != null) {
            int remained = howMany;
            ItemStack exit = furnace2.getItem(2);
            if (IronThings.ingot(exit)) {
                int n = Math.min(remained, exit.getCount());
                exit.shrink(n);
                remained -= n;
            }

            ItemStack entrance = furnace2.getItem(0);
            if (remained > 0 && IronThings.raw(entrance)) {
                entrance.shrink(Math.min(remained, entrance.getCount()));
            }

            furnace2.setChanged();
        }
    }

    static ServerPlayer whoFurnace(ServerLevel world3, BlockPos p) {
        Vec3 center = Vec3.atCenterOf(p);
        ServerPlayer withMenu = null;
        ServerPlayer nearest2 = null;
        double nearestMenu = 64.0;
        double nearest = 36.0;

        for (ServerPlayer player : world3.players()) {
            if (!player.isSpectator() && player.isAlive()) {
                double d3 = player.distanceToSqr(center);
                if (player.containerMenu instanceof AbstractFurnaceMenu && d3 <= nearestMenu) {
                    nearestMenu = d3;
                    withMenu = player;
                }

                if (d3 <= nearest) {
                    nearest = d3;
                    nearest2 = player;
                }
            }
        }

        return withMenu != null ? withMenu : nearest2;
    }

    static int tookFrom(ServerPlayer player, IronStock.What what, Item thing2, int howMany) {
        int remained = howMany;
        ItemStack inHand = player.containerMenu.getCarried();
        if (approach2(inHand, what, thing2)) {
            int n = Math.min(remained, inHand.getCount());
            inHand.shrink(n);
            remained -= n;
        }

        Container inventory = player.getInventory();

        for (int circle = 0; circle < 2 && remained > 0; circle++) {
            for (int i = 0; i < inventory.getContainerSize() && remained > 0; i++) {
                ItemStack s = inventory.getItem(i);
                boolean fit = circle == 0 ? approach2(s, what, thing2) : what != IronStock.What.FUEL && IronThings.iron(s);
                if (!s.isEmpty() && fit) {
                    int n = Math.min(remained, s.getCount());
                    s.shrink(n);
                    remained -= n;
                }
            }
        }

        inventory.setChanged();
        player.containerMenu.broadcastChanges();
        player.inventoryMenu.broadcastChanges();
        return howMany - remained;
    }

    private static boolean approach2(ItemStack s, IronStock.What what, Item thing2) {
        if (s.isEmpty()) {
            return false;
        }

        return switch (what) {
            case INGOT -> IronThings.ingot(s);
            case ORE -> IronThings.raw(s);
            case FUEL -> s.is(thing2);
        };
    }

    public static void broke2(Level level, Player player, BlockPos where, BlockState what) {
        if (level instanceof ServerLevel world3 && what.is(Blocks.FURNACE)) {
            long now2 = world3.getGameTime();
            BROKE.values().removeIf(with -> now2 - with.whenName() > 200L || now2 < with.whenName());
            BROKE.put(where.immutable(), new Furnace.Broke(player.getUUID(), now2));
        }
    }

    static UUID whoBroke(ServerLevel world3, BlockPos where) {
        Furnace.Broke with = BROKE.remove(where);
        return with != null && world3.getGameTime() - with.whenName() <= 200L && world3.getGameTime() >= with.whenName() ? with.who2() : null;
    }

    private record Broke(UUID who2, long whenName) {
    }
}
