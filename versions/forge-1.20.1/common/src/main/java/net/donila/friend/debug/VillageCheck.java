package net.donila.friend.debug;

import com.mojang.datafixers.util.Pair;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import net.donila.friend.McFriend;
import net.donila.friend.box.Box;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.home.Placed;
import net.donila.friend.home.Structures;
import net.donila.friend.task.Eat;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet.Named;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.StructureTags;
import net.minecraft.world.Container;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.levelgen.Heightmap.Types;
import net.minecraft.world.level.levelgen.structure.Structure;

public final class VillageCheck {
    private static final int X = 4650;
    private static final int Z = -3100;
    private static final int OFF_FROM_CHEST = 13;
    private static final int FAR = 72;
    private static final int CLEAN = 72;
    private static final Map<ResourceKey<Level>, VillageCheck.Village> FOUND = new HashMap<>();
    private static final List<BlockPos> GLASS = new ArrayList<>();
    private static BlockPos pit;
    private static BlockPos yourChest;
    public static final List<Check.Entry> ITEM = List.of(
        new Check.Entry(
            "Деревня: с кнопкой ворует",
            "Ты в настоящей деревне, перед тобой дом жителя. «Иди за мной» нажата, Боря голоден, своей еды и зверей рядом нет. В сундуке этого дома хлеб. Стой и смотри.",
            "«Схожу поесть, догоню», идёт в дом к сундуку. У сундука говорит, что от голода ворует еду у жителей, например «прости, житель. я очень голодный, возьму немного еды.». Берёт хлеб, ест, возвращается к тебе: «всё, поел».",
            with -> inVillage(with, true, 4.0, 4, false, b -> {})
        ),
        new Check.Entry(
            "Деревня: с кнопкой, злой у дома",
            "Ты в деревне, перед тобой дом жителя, в его сундуке хлеб. «Иди за мной» нажата, Боря голоден. У дома в яме сидит кадавр: злой, днём не горит, вылезти не может. Стой и смотри.",
            "В дом за едой не идёт: у дома злой. Просит еду у тебя.",
            with -> inVillage(with, true, 4.0, 4, false, b -> cadaverInPit((ServerLevel)b.level(), village((ServerLevel)b.level())))
        ),
        new Check.Entry(
            "Деревня: с кнопкой, дождь",
            "Ты в деревне, перед тобой дом жителя, в его сундуке хлеб. «Иди за мной» нажата, Боря голоден. Идёт дождь. Стой и смотри.",
            "В дом за едой не идёт: в дождь злые бродят и днём. В дом жителя за едой не заходит.",
            with -> inVillage(with, true, 4.0, 4, false, b -> {
                b.getServer().overworld().setWeatherParameters(0, 24000, true, false);
                ((ServerLevel)b.level()).setRainLevel(1.0F);
                Check.weatherYouDat(b.getServer(), true);
            })
        ),
        new Check.Entry(
            "Деревня: с кнопкой, до сундука не дойти",
            "Ты в деревне, перед тобой дом жителя, в его сундуке хлеб, но сундук заставлен стеклом. «Иди за мной» нажата, Боря голоден. Стой и смотри.",
            "Идёт к сундуку, дойти не может. Через 15 секунд бросает, возвращается к тебе и просит еду у тебя. К этому сундуку 5 минут больше не идёт.",
            with -> inVillage(with, true, 4.0, 4, false, b -> force((ServerLevel)b.level(), village((ServerLevel)b.level()).chest()))
        ),
        new Check.Entry(
            "Деревня: с кнопкой, злой пришёл в поход",
            "Ты в деревне, перед тобой дом жителя, в его сундуке хлеб. «Иди за мной» нажата, Боря голоден. Когда он пойдёт к дому, рядом с ним появится кадавр. Стой и смотри.",
            "Как только рядом злой, бросает поход за едой и сразу возвращается к тебе: не домой и не в нору. Злого не стало (ушёл или убили), а он всё ещё голоден: снова идёт к сундуку.",
            with -> inVillage(with, true, 4.0, 4, false, b -> Check.wait2(who2 -> who2.tasks().now().contains("ворует"), who2 -> {
                ServerLevel world3 = (ServerLevel)who2.level();
                BlockPos where = dry(world3, who2.blockPosition(), 8, who2.getBlockY(), 3);
                EntityType.HUSK.spawn(world3, where == null ? who2.blockPosition().offset(8, 0, 0) : where, MobSpawnType.COMMAND);
            }))
        ),
        new Check.Entry(
            "Деревня: без кнопки ворует",
            "Ты в деревне, перед тобой дом жителя, в его сундуке хлеб. Кнопка не нажата, Боря голоден, своей еды и зверей рядом нет. Стой и смотри.",
            "Идёт в дом к сундуку и у сундука говорит, что от голода ворует еду у жителей. Берёт хлеб, ест. «Схожу поесть» и «всё, поел» не говорит: кнопки нет.",
            with -> inVillage(with, false, 4.0, 4, false, b -> {})
        ),
        new Check.Entry(
            "Деревня: совсем голоден, дом далеко",
            "Боря в деревне у дома жителя, совсем голоден, кнопка не нажата. Его дом в 120 блоках, ты в 70 блоках от Бори. Через 5 секунд можешь подойти посмотреть.",
            "Не идёт домой, а сперва ворует еду в доме жителя рядом: у сундука фраза, ест.",
            with -> {
                VillageCheck.Village d3 = village(with.world3);
                BlockPos home = d3 == null ? null : homeFar(with.world3, d3);
                if (home != null) {
                    with.home(home);
                }

                inVillage(with, false, 2.5, 4, true, b -> {});
            }
        ),
        new Check.Entry(
            "Деревня: твой сундук",
            "Ты в деревне, «Иди за мной» нажата, Боря голоден. В доме жителя рядом с его сундуком стоит сундук, который поставил ты, в нём хлеб. В сундуке жителя еды нет. Стой и смотри.",
            "Идёт к твоему сундуку, берёт хлеб, ест. Фразы о том, что ворует у жителей, нет: сундук твой.",
            with -> inVillage(with, true, 4.0, 0, false, b -> yourChest((ServerLevel)b.level(), village((ServerLevel)b.level())))
        ),
        new Check.Entry(
            "Голод: с кнопкой, ждёт ответа на ходу",
            "«Иди за мной» нажата, он голоден, еды нигде нет. Он спросит еду. Не отвечай, а иди от него блоков на 30, потом ещё.",
            "Ждёт ответа и идёт за тобой, а не стоит на месте. Всё время, пока ждёт, над полоской «Боря ждёт ответа: нажми R». Через 10 секунд без ответа: «ну ладно...».",
            with -> HungerCheck.hunger(with, 4.0, b -> b.addTag("голод_без_обхода")).behindByYou()
        )
    );

    private VillageCheck() {
    }

    public static VillageCheck.Village village(ServerLevel world3) {
        VillageCheck.Village was = FOUND.get(world3.dimension());
        if (was != null) {
            return was;
        }

        Named<Structure> which = (Named<Structure>)world3.registryAccess().registryOrThrow(Registries.STRUCTURE).getTag(StructureTags.VILLAGE).orElse(null);
        if (which == null) {
            return null;
        }

        Pair<BlockPos, Holder<Structure>> foundMatch = world3.getChunkSource()
            .getGenerator()
            .findNearestMapStructure(world3, which, new BlockPos(4650, 64, -3100), 100, false);
        if (foundMatch == null) {
            McFriend.LOGGER.info("ПРОВЕРКА | деревни у поля голода не нашлось");
            return null;
        }

        BlockPos ts = (BlockPos)foundMatch.getFirst();
        BlockPos best2 = null;
        double nearest = Double.MAX_VALUE;

        for (int cx = (ts.getX() >> 4) - 5; cx <= (ts.getX() >> 4) + 5; cx++) {
            for (int cz = (ts.getZ() >> 4) - 5; cz <= (ts.getZ() >> 4) + 5; cz++) {
                for (BlockEntity boxN : world3.getChunk(cx, cz).getBlockEntities().values()) {
                    BlockPos p = boxN.getBlockPos();
                    if (boxN instanceof ChestBlockEntity && !Box.trapped(world3, p) && !world3.canSeeSky(p.above()) && inVillage(world3, p)) {
                        double d = p.distSqr(ts);
                        if (d < nearest) {
                            best2 = p.immutable();
                            nearest = d;
                        }
                    }
                }
            }
        }

        if (best2 == null) {
            McFriend.LOGGER.info("ПРОВЕРКА | в деревне у {} нет сундука в доме", ts.toShortString());
            return null;
        } else {
            BlockPos you = dry(world3, best2, 13, best2.getY(), 2);
            if (you == null) {
                McFriend.LOGGER.info("ПРОВЕРКА | у сундука деревни {} нет места тебе", best2.toShortString());
                return null;
            } else {
                BlockPos borya = dry(world3, you, 2, you.getY(), 1);
                BlockPos far = dry(world3, borya == null ? you : borya, 72, you.getY(), 12);
                VillageCheck.Village d3 = new VillageCheck.Village(best2, you, look2(you, best2), borya == null ? you : borya, far);
                FOUND.put(world3.dimension(), d3);
                McFriend.LOGGER
                    .info(
                        "ПРОВЕРКА | деревня у поля голода: начало {}, сундук {}, ты {}, Боря {}, далеко {}",
                        new Object[]{
                            ts.toShortString(),
                            best2.toShortString(),
                            you.toShortString(),
                            d3.borya().toShortString(),
                            far == null ? "нет" : far.toShortString()
                        }
                    );
                return d3;
            }
        }
    }

    private static boolean inVillage(ServerLevel world3, BlockPos p) {
        Structures.Building whose = Structures.existsParts(world3, p) ? Structures.which(world3, p) : null;
        return whose != null && "деревня".equals(whose.group());
    }

    private static BlockPos dry(ServerLevel world3, BlockPos offFrom, int radius, int y, int elevationChange) {
        for (int i = 0; i < 36; i++) {
            double corner2 = i * Math.PI / 18.0;
            int x = offFrom.getX() + (int)Math.round(Math.cos(corner2) * radius);
            int z = offFrom.getZ() + (int)Math.round(Math.sin(corner2) * radius);
            world3.getChunk(x >> 4, z >> 4);
            int h = world3.getHeight(Types.MOTION_BLOCKING_NO_LEAVES, x, z);
            BlockPos feet = new BlockPos(x, h, z);
            BlockPos under = feet.below();
            if (Math.abs(h - y) <= elevationChange
                && world3.getFluidState(under).isEmpty()
                && world3.getFluidState(feet).isEmpty()
                && world3.getBlockState(under).isFaceSturdy(world3, under, Direction.UP)
                && world3.canSeeSky(feet)) {
                return feet;
            }
        }

        return null;
    }

    private static float look2(BlockPos offFrom, BlockPos onPrep) {
        return (float)Math.toDegrees(Math.atan2(-(onPrep.getX() - offFrom.getX()), onPrep.getZ() - offFrom.getZ()));
    }

    private static void byTake(ServerLevel world3) {
        for (BlockPos where : GLASS) {
            if (world3.getBlockState(where).is(Blocks.GLASS)) {
                world3.setBlock(where, Blocks.AIR.defaultBlockState(), 3);
            }
        }

        GLASS.clear();
        if (pit != null) {
            world3.setBlock(pit, Blocks.DIRT.defaultBlockState(), 3);
            world3.setBlock(pit.above(), Blocks.GRASS_BLOCK.defaultBlockState(), 3);
            pit = null;
        }

        if (yourChest != null) {
            if (world3.getBlockEntity(yourChest) instanceof Container boxN) {
                boxN.clearContent();
            }

            world3.setBlock(yourChest, Blocks.AIR.defaultBlockState(), 3);
            yourChest = null;
        }
    }

    private static void food(ServerLevel world3, VillageCheck.Village d3, int breadCount) {
        BlockPos with = d3.chest();

        for (int cx = with.getX() - 72 >> 4; cx <= with.getX() + 72 >> 4; cx++) {
            for (int cz = with.getZ() - 72 >> 4; cz <= with.getZ() + 72 >> 4; cz++) {
                LevelChunk piece3 = world3.getChunk(cx, cz);

                for (BlockEntity boxNInWorld : List.copyOf(piece3.getBlockEntities().values())) {
                    if (boxNInWorld instanceof ChestBlockEntity) {
                        if (boxNInWorld instanceof RandomizableContainerBlockEntity mines2) {
                            mines2.unpackLootTable(null);
                        }

                        Container boxN = Box.at(world3, boxNInWorld.getBlockPos());
                        if (boxN != null) {
                            for (int i = 0; i < boxN.getContainerSize(); i++) {
                                if (Eat.maySelf(boxN.getItem(i))) {
                                    boxN.setItem(i, ItemStack.EMPTY);
                                }
                            }
                        }
                    }
                }
            }
        }

        Container boxN = Box.at(world3, with);
        if (boxN != null && breadCount > 0) {
            for (int i = 0; i < boxN.getContainerSize(); i++) {
                if (boxN.getItem(i).isEmpty()) {
                    boxN.setItem(i, new ItemStack(Items.BREAD, breadCount));
                    break;
                }
            }
        }
    }

    private static Check.Scene inVillage(Check.Scene with, boolean button, double sated, int breadCount, boolean youFar, Consumer<BoryaEntity> more) {
        VillageCheck.Village d3 = village(with.world3);
        if (d3 != null && (!youFar || d3.far() != null)) {
            byTake(with.world3);
            food(with.world3, d3, breadCount);
            BlockPos you = youFar ? d3.far() : d3.you();
            with.onPrepPlace(you, youFar ? look2(you, d3.chest()) : d3.look2());
            if (button) {
                with.behindByYou();
            }

            BlockPos borya = youFar ? d3.you() : d3.borya();
            return with.then(b -> b.teleportTo(borya.getX() + 0.5, borya.getY(), borya.getZ() + 0.5)).acrossPrep(1, b -> {
                b.addTag("голод_без_жребия");
                b.addTag("голод_без_обхода");
                HungerCheck.withoutBeast(b);
                HungerCheck.satiety(b, sated);
                more.accept(b);
            });
        } else {
            with.you.displayClientMessage(Component.literal("Деревни у поля проверки не нашлось, сцену не поставить."), false);
            return with;
        }
    }

    private static void cadaverInPit(ServerLevel world3, VillageCheck.Village d3) {
        int dx = Integer.signum(d3.chest().getX() - d3.you().getX());
        int dz = Integer.signum(d3.chest().getZ() - d3.you().getZ());
        BlockPos where = dry(world3, d3.chest().offset(dx * 6, 0, dz * 6), 0, d3.chest().getY(), 3);
        if (where == null) {
            where = dry(world3, d3.chest(), 6, d3.chest().getY(), 3);
        }

        if (where != null) {
            BlockPos lower = where.below(2);
            world3.setBlock(where.below(), Blocks.AIR.defaultBlockState(), 3);
            world3.setBlock(lower, Blocks.AIR.defaultBlockState(), 3);
            pit = lower;
            EntityType.HUSK.spawn(world3, lower, MobSpawnType.COMMAND);
        }
    }

    private static void force(ServerLevel world3, BlockPos chest) {
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                for (int dy = 0; dy <= 1; dy++) {
                    BlockPos where = chest.offset(dx, dy, dz);
                    if ((dx != 0 || dz != 0 || dy != 0) && world3.getBlockState(where).isAir()) {
                        world3.setBlock(where, Blocks.GLASS.defaultBlockState(), 3);
                        GLASS.add(where.immutable());
                    }
                }
            }
        }
    }

    private static void yourChest(ServerLevel world3, VillageCheck.Village d3) {
        for (Direction sides : net.minecraft.core.Direction.Plane.HORIZONTAL) {
            BlockPos where = d3.chest().relative(sides, 2);
            if (world3.getBlockState(where).isAir()
                && world3.getBlockState(where.below()).isFaceSturdy(world3, where.below(), Direction.UP)
                && !world3.canSeeSky(where.above())) {
                Placed.placesBegan();

                try {
                    world3.setBlock(where, Blocks.CHEST.defaultBlockState(), 3);
                } finally {
                    Placed.placesEnded();
                }

                yourChest = where.immutable();
                Container boxN = Box.at(world3, where);
                if (boxN != null) {
                    boxN.setItem(0, new ItemStack(Items.BREAD, 4));
                }

                return;
            }
        }

        McFriend.LOGGER.info("ПРОВЕРКА | у сундука деревни {} негде поставить твой сундук", d3.chest().toShortString());
    }

    private static BlockPos homeFar(ServerLevel world3, VillageCheck.Village d3) {
        BlockPos where = dry(world3, d3.chest(), 120, d3.chest().getY(), 16);
        return where == null ? null : where;
    }

    public record Village(BlockPos chest, BlockPos you, float look2, BlockPos borya, BlockPos far) {
    }
}
