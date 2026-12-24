package net.donila.friend.debug;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Random;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LadderBlock;
import net.minecraft.world.level.block.WallTorchBlock;
import net.minecraft.world.level.block.state.BlockState;

public final class CavePlots {
    public static final int ROW = 6;
    private static final int X0 = 4;
    private static final int X1 = 16;
    private static final int Z0 = 1;
    private static final int SLOPE = 11;
    private static final int HEIGHT = 6;
    private static final int ENTRANCE = 10;
    private static final CavePlots.Kind[] ANCHOR = new CavePlots.Kind[]{
        CavePlots.Kind.BURROW_DOOR, CavePlots.Kind.BURROW_OPENING, CavePlots.Kind.OPENS, CavePlots.Kind.MINE, CavePlots.Kind.WALLED, CavePlots.Kind.SEMI_BURIED
    };
    private static final Object[][] OTHERS = new Object[][]{
        {CavePlots.Kind.BURROW_DOOR, 7},
        {CavePlots.Kind.BURROW_OPENING, 5},
        {CavePlots.Kind.BURROW_WALL, 4},
        {CavePlots.Kind.SEMI_BURIED, 3},
        {CavePlots.Kind.OPENS, 3},
        {CavePlots.Kind.MINE, 2},
        {CavePlots.Kind.POCKET, 3},
        {CavePlots.Kind.WALLED, 1},
        {CavePlots.Kind.HATCH, 2}
    };

    private CavePlots() {
    }

    public static CavePlots.Kind kind(long GRAIN, int number) {
        if (number <= ANCHOR.length) {
            return ANCHOR[number - 1];
        }

        List<CavePlots.Kind> all = new ArrayList<>();

        for (Object[] howMany : OTHERS) {
            for (int i = 0; i < (Integer)howMany[1]; i++) {
                all.add((CavePlots.Kind)howMany[0]);
            }
        }

        Collections.shuffle(all, new Random(GRAIN * 7919L + 17L));
        return all.get((number - ANCHOR.length - 1) % all.size());
    }

    public static HomePlots.Plot building(ServerLevel world3, BlockPos corner2, int number, long GRAIN) {
        Random r = new Random(GRAIN * 1000033L + number * 31L);
        CavePlots.Kind kind = kind(GRAIN, number);
        HomePlots.Construction with = new HomePlots.Construction(world3, corner2);
        HomePlots.Project p = situation(r, number);
        boolean ground = r.nextDouble() < 0.25;
        hill(world3, corner2, ground ? Blocks.DIRT : Blocks.STONE);
        String species = ground ? "в земле" : "в камне";

        String what = switch (kind) {
            case BURROW_DOOR, BURROW_OPENING, BURROW_WALL, WALLED, HATCH, POCKET -> burrow(world3, with, p, r, kind, species);
            case OPENS -> opens(world3, with, p, species);
            case MINE -> mine(world3, with, p, species);
            case SEMI_BURIED -> semi(world3, with, p, r, species);
        };
        HomePlots.closeUp(world3, with.own);

        for (BlockPos occupied : with.own) {
            if (world3.getBlockState(occupied).isAir()) {
                with.notGettingUp++;
            }
        }

        String situation = String.join(", ", with.situation);
        return new HomePlots.Plot(number, with.own.size(), with.notGettingUp, what + (situation.isEmpty() ? "" : "; " + situation));
    }

    private static HomePlots.Project situation(Random r, int number) {
        HomePlots.Project p = new HomePlots.Project();
        p.color2 = r.nextInt(6);
        p.lantern = r.nextBoolean();
        switch (number) {
            case 1:
                p.bed = true;
                p.chest = 1;
                p.lightN = true;
                break;
            case 2:
            case 5:
                p.bed = true;
                break;
            case 3:
                p.bed = true;
                p.chest = 1;
                break;
            case 4:
                p.chest = 1;
                break;
            case 6:
                p.bed = true;
                p.chest = 1;
                p.craftingTable = true;
                break;
            default:
                p.bed = r.nextDouble() < 0.6;
                double captureValue = r.nextDouble();
                p.chest = captureValue < 0.35 ? -1 : (captureValue < 0.55 ? 0 : 1);
                p.craftingTable = r.nextDouble() < 0.35;
                p.furnace2 = r.nextDouble() < 0.3;
                p.lightN = r.nextDouble() < 0.65;
                p.carpets = r.nextDouble() < 0.25;
                p.pots = r.nextDouble() < 0.15;
                p.shelf = r.nextDouble() < 0.1;
                p.candles = r.nextDouble() < 0.1;
                p.floor2 = r.nextDouble() < 0.2 ? Blocks.OAK_PLANKS : null;
        }

        return p;
    }

    private static void hill(ServerLevel world3, BlockPos corner2, Block species) {
        for (int x = 4; x <= 16; x++) {
            for (int z = 1; z <= 11; z++) {
                for (int y = 0; y < 6; y++) {
                    nature(world3, corner2, x, y, z, y == 5 ? Blocks.GRASS_BLOCK : species);
                }
            }
        }
    }

    private static String burrow(ServerLevel world3, HomePlots.Construction with, HomePlots.Project p, Random r, CavePlots.Kind kind, String species) {
        int sh = kind == CavePlots.Kind.POCKET ? 2 : (kind != CavePlots.Kind.BURROW_WALL && !r.nextBoolean() ? 3 : 5);
        int b = kind == CavePlots.Kind.POCKET ? 2 : (r.nextBoolean() ? 3 : 2);
        int in = kind == CavePlots.Kind.POCKET ? 2 : (r.nextBoolean() ? 3 : 2);
        int x0 = 10 - sh / 2;
        int x1 = x0 + sh - 1;
        int z1 = 10;
        int z0 = z1 - b + 1;
        digOut(world3, with.corner2, x0, x1, 0, in - 1, z0, z1);
        if (p.floor2 != null) {
            for (int x = x0; x <= x1; x++) {
                for (int z = z0; z <= z1; z++) {
                    with.block(x, -1, z, p.floor2.defaultBlockState());
                }
            }
        }
        String var15 = switch (kind) {
            case BURROW_DOOR -> {
                digOut(world3, with.corner2, 10, 10, 0, 1, 11, 11);
                HomePlots.door(with, 10, 11, Blocks.OAK_DOOR);
                yield "дверь";
            }
            default -> {
                digOut(world3, with.corner2, 10, 10, 0, 1, 11, 11);
                yield "проём";
            }
            case BURROW_WALL -> {
                digOut(world3, with.corner2, 9, 11, 0, 1, 11, 11);

                for (int y = 0; y <= 1; y++) {
                    with.block(9, y, 11, Blocks.OAK_PLANKS.defaultBlockState());
                    with.block(11, y, 11, Blocks.OAK_PLANKS.defaultBlockState());
                }

                HomePlots.door(with, 10, 11, Blocks.OAK_DOOR);
                yield "стена из досок с дверью";
            }
            case WALLED -> {
                digOut(world3, with.corner2, 10, 10, 0, 1, 11, 11);
                with.block(10, 0, 11, Blocks.COBBLESTONE.defaultBlockState());
                with.block(10, 1, 11, Blocks.COBBLESTONE.defaultBlockState());
                yield "заложен булыжником";
            }
            case HATCH -> {
                digOut(world3, with.corner2, x0, x0, in, 4, z0, z0);

                for (int y = 0; y <= 4; y++) {
                    with.block(x0, y, z0, (BlockState)Blocks.LADDER.defaultBlockState().setValue(LadderBlock.FACING, Direction.SOUTH));
                }

                with.block(x0, 5, z0, Blocks.OAK_TRAPDOOR.defaultBlockState());
                with.occupied2(x0, z0);
                yield "люк сверху";
            }
        };
        if (kind != CavePlots.Kind.WALLED && kind != CavePlots.Kind.HATCH) {
            with.passageWay(10, z1);
        }

        HomePlots.furnish(with, p, x0, z0, x1, z1);
        return String.format(
            Locale.ROOT,
            "%s %s %d×%d×%d; вход: %s%s",
            kind == CavePlots.Kind.POCKET ? "карман" : "нора",
            species,
            sh,
            b,
            in,
            var15,
            p.floor2 == null ? "" : "; пол " + HomePlots.name(p.floor2)
        );
    }

    private static String opens(ServerLevel world3, HomePlots.Construction with, HomePlots.Project p, String species) {
        digOut(world3, with.corner2, 5, 15, 0, 2, 4, 10);
        digOut(world3, with.corner2, 5, 15, 0, 2, 11, 11);
        HomePlots.furnish(with, p, 9, 6, 11, 8);
        return "большая пещера " + species + " 11×7×3, открыта на юг во всю ширину";
    }

    private static String mine(ServerLevel world3, HomePlots.Construction with, HomePlots.Project p, String species) {
        digOut(world3, with.corner2, 10, 10, 0, 1, 2, 11);

        for (int z = 3; z <= 9; z += 3) {
            with.block(10, 1, z, (BlockState)Blocks.WALL_TORCH.defaultBlockState().setValue(WallTorchBlock.FACING, Direction.EAST));
        }

        if (p.chest >= 0) {
            HomePlots.chest(with, 10, 2, p.chest > 0);
        }

        return "шахта " + species + ": ход 1×2 длиной 10, факелы на стене";
    }

    private static String semi(ServerLevel world3, HomePlots.Construction with, HomePlots.Project p, Random r, String species) {
        int x0 = 7;
        int x1 = 13;
        digOut(world3, with.corner2, x0, x1, 0, 2, 9, 11);

        for (int y = 0; y <= 2; y++) {
            for (int z = 11; z <= 14; z++) {
                with.block(x0 - 1, y, z, Blocks.OAK_PLANKS.defaultBlockState());
                with.block(x1 + 1, y, z, Blocks.OAK_PLANKS.defaultBlockState());
            }

            for (int x = x0; x <= x1; x++) {
                if (x != 10 || y > 1) {
                    with.block(x, y, 14, Blocks.OAK_PLANKS.defaultBlockState());
                }
            }
        }

        HomePlots.door(with, 10, 14, Blocks.OAK_DOOR);

        for (int x = x0 - 1; x <= x1 + 1; x++) {
            for (int z = 11; z <= 14; z++) {
                with.block(x, 3, z, Blocks.OAK_PLANKS.defaultBlockState());
            }
        }

        with.passageWay(10, 13);
        HomePlots.furnish(with, p, x0, 9, x1, 13);
        return "дом наполовину " + species + ": сзади вырыто, спереди доски, дверь";
    }

    private static void nature(ServerLevel world3, BlockPos corner2, int x, int y, int z, Block b) {
        BlockState state = b.defaultBlockState();
        world3.setBlock(corner2.offset(x, y, z), state, 18);
    }

    private static void digOut(ServerLevel world3, BlockPos corner2, int x0, int x1, int y0, int y1, int z0, int z1) {
        for (int x = x0; x <= x1; x++) {
            for (int y = y0; y <= y1; y++) {
                for (int z = z0; z <= z1; z++) {
                    world3.setBlock(corner2.offset(x, y, z), Blocks.AIR.defaultBlockState(), 18);
                }
            }
        }
    }

    public enum Kind {
        BURROW_DOOR,
        BURROW_OPENING,
        BURROW_WALL,
        WALLED,
        HATCH,
        POCKET,
        OPENS,
        MINE,
        SEMI_BURIED;
    }
}
