package net.donila.friend.debug;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.home.Placed;
import net.donila.friend.skills.OpenSkills;
import net.donila.friend.task.Grove;
import net.donila.friend.wheel.Wheel;
import net.donila.friend.wheel.WheelPick;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.features.TreeFeatures;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Container;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.level.levelgen.Heightmap.Types;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.storage.LevelResource;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

final class GroveCheck {
    static final BlockPos HOME = new BlockPos(4464, 0, -2824);
    static final int R = 3;
    static final int LOG_HOUSE_X = 4478;
    static final int LOG_HOUSE_Z = -2818;
    static final int[][] FOREST = new int[][]{{4476, -2836}, {4482, -2829}, {4488, -2838}, {4484, -2846}};
    static final BlockPos GROVE = new BlockPos(4426, 0, -2866);
    static final int IN_FAR_X = 4414;
    static final int IN_FAR_Z = -2880;
    static final int[] OAK_IN_FAR = new int[]{4407, -2886};
    static final int X0 = 4392;
    static final int X1 = 4536;
    static final int Z0 = -2900;
    static final int Z1 = -2748;
    static final BlockPos HILL = new BlockPos(5568, 0, -1024);
    static final int HILL_TO = 90;
    static final int[][] OWN = new int[][]{{4462, -2792, 4474, -2780}, {4513, -2832, 4525, -2820}, {4517, -2811, 4529, -2799}, {4526, -2783, 4536, -2767}};
    static final ResourceKey<ConfiguredFeature<?, ?>> OAK = TreeFeatures.OAK;
    static final ResourceKey<ConfiguredFeature<?, ?>> DARKER = TreeFeatures.DARK_OAK;
    static final List<Check.Entry> ITEM = List.of(
        new Check.Entry(
            "Роща: срубил дубы, через минуту за саженцами",
            "Стой в домике. Сцена сама попросит у Бори дерево. Жди 6–7 минут.",
            "Боря рубит дубы у домика и отдаёт тебе брёвна. Через минуту после последнего дерева говорит «Схожу за саженцами. Будет у меня своя роща.» и за один заход собирает саженцы со всех срубленных дубов. Потом один раз несёт их в сундук. Когда с дубов опадёт листва, идёт ещё раз за тем, что нападало после, и снова в сундук.",
            with -> {
                home2(with, true, true, null);
                forest(with);
                with.acrossPrep(40, b -> asked(with));
            }
        ),
        new Check.Entry(
            "Роща: за саженцами, рощи нет",
            "Стой в домике рядом с Борей и смотри на восток, в окно.",
            "Боря сразу говорит «Схожу за саженцами. Будет у меня своя роща.» и идёт к месту в 14 блоках на восток. Подбирает 3 саженца, яблоко и 2 палки. Возвращается и кладёт саженцы в сундук. В окне H: «Собирает саженцы», потом «Кладёт саженцы в сундук».",
            with -> home2(with, true, true, b -> felled(b, 4478, -2818, 3))
        ),
        new Check.Entry(
            "Роща: за саженцами, сундука нет",
            "Стой в домике рядом с Борей. В домике нет сундука. Жди 30 секунд.",
            "Боря никуда не идёт: саженцы так и лежат в 14 блоках на восток. Наоборот к сцене «за саженцами, рощи нет».",
            with -> home2(with, false, true, b -> felled(b, 4478, -2818, 3))
        ),
        new Check.Entry(
            "Роща: за саженцами, роща уже есть",
            "Стой в домике рядом с Борей.",
            "Боря говорит про саженцы любую фразу, кроме «Будет у меня своя роща», и идёт за ними: роща у него уже есть.",
            with -> home2(with, true, true, b -> {
                grove(b);
                felled(b, 4478, -2818, 3);
            })
        ),
        new Check.Entry(
            "Роща: за саженцами без тебя",
            "Ты стоишь в 30 блоках к западу от домика. Смотри на домик.",
            "Боря выходит и идёт за саженцами молча: облака с фразой нет. Собирает их и несёт в сундук. К тебе по пути не бежит: в окне H нет «Идёт за тобой».",
            with -> home2(with, true, false, b -> felled(b, 4478, -2818, 3))
        ),
        new Check.Entry(
            "Роща: первая посадка, 10 саженцев",
            "Стой в домике. В сундуке 10 саженцев дуба. Потом иди за Борей.",
            "Боря берёт саженцы из сундука и говорит фразу. Уходит на 40–60 блоков от домика и сажает 10 дубков. Между ними не меньше 2 пустых блоков, и стоят они не ровными рядами. В окне H: «Берёт саженцы из сундука», потом «Сажает рощу». Посадил все: идёт домой, к тебе не бежит.",
            with -> home2(with, true, true, null, sapling(Items.OAK_SAPLING, 10))
        ),
        new Check.Entry(
            "Роща: 9 саженцев, не идёт",
            "Стой в домике. В сундуке 9 саженцев. Жди 30 секунд.",
            "Боря сундук не трогает и сажать не идёт: ему нужно 10. Наоборот к сцене «первая посадка».",
            with -> home2(with, true, true, null, sapling(Items.OAK_SAPLING, 9))
        ),
        new Check.Entry(
            "Роща: ночью не идёт",
            "Ночь. Стой в домике. В сундуке 10 саженцев.",
            "Боря ложится спать. Саженцы не берёт и из домика не уходит.",
            with -> home2(with, true, true, null, sapling(Items.OAK_SAPLING, 10)).nights()
        ),
        new Check.Entry(
            "Роща: дождь посреди посадки",
            "В сундуке 10 саженцев. Иди за Борей. Когда он посадит 3, сцена включит дождь на 30 секунд.",
            "Пошёл дождь: Боря бросает сажать и сразу прячется (окно H: «Прячется от дождя»), к тебе не бежит. Дождь кончился: он возвращается и досаживает остальные. В сундук между этим не ходит.",
            with -> home2(with, true, true, null, sapling(Items.OAK_SAPLING, 10)).whenName(b -> planted(b) >= 3, b -> {
                rain(b, true);
                Check.acrossPrep(600, b2 -> rain(b2, false));
            })
        ),
        new Check.Entry(
            "Роща: тёмный дуб квадратом",
            "Стой в домике. В сундуке 8 саженцев тёмного дуба и 6 берёзы. Иди за Борей.",
            "Среди посаженных два квадрата 2 на 2 из тёмного дуба, и стоят они не рядом, а через клетку: иначе ветки срастутся. Остальные берёзки по одной.",
            with -> home2(with, true, true, null, new ItemStack(Items.DARK_OAK_SAPLING, 8), new ItemStack(Items.BIRCH_SAPLING, 6))
        ),
        new Check.Entry(
            "Роща: у дома рубит рощу",
            "Стой в домике. Сцена сама попросит у Бори дерево. У домика на восток дубы, роща в 40 блоках на северо-запад.",
            "Боря идёт не к дубам у домика, а в рощу, и рубит там. Через минуту после последнего дерева собирает саженцы со всех срубленных и сажает их на пустые места рощи. К тебе между этим не бежит: в окне H нет «Идёт за тобой».",
            with -> {
                home2(with, true, true, b -> grove(b, 0, 4, OAK, 2, 4, OAK, 4, 4, OAK, 2, 2, OAK));
                forest(with);
                with.acrossPrep(40, b -> asked(with));
            }
        ),
        new Check.Entry(
            "Роща: вдали от дома рубит ближнее",
            "Ты и Боря в 70 блоках от домика, за рощей. Рядом дуб. Сцена сама попросит у Бори дерево.",
            "Боря рубит дуб рядом с тобой, в рощу не идёт: он дальше 64 блоков от дома. Наоборот к сцене «у дома рубит рощу».",
            with -> {
                home2(with, true, true, b -> {
                    grove(b, 0, 4, OAK, 2, 4, OAK, 4, 4, OAK, 2, 2, OAK);
                    b.teleportTo(4416.5, ground((ServerLevel)b.level(), 4416, -2880), -2879.5);
                });
                with.treeOnPrepGround(OAK_IN_FAR[0], OAK_IN_FAR[1]);
                with.onPrepPlace(new BlockPos(4414, ground(with.world3, 4414, -2880), -2880), 135.0F);
                with.acrossPrep(40, b -> asked(with));
            }
        ),
        new Check.Entry(
            "Роща: тёмный дуб рощи рубит до конца",
            "Стой в домике. Сцена положила тебе в инвентарь дубовые брёвна и сама попросит у Бори дерево. В роще только тёмный дуб.",
            "Боря идёт в рощу, хотя дуба там нет, и рубит тёмный дуб весь, до последнего бревна, хотя ему нужно 16. Висящих брёвен не остаётся. В лес за дубом не идёт.",
            with -> {
                home2(with, true, true, b -> grove(b, 4, 4, DARKER));
                youDatLog(with);
                with.acrossPrep(40, b -> asked(with));
            }
        ),
        new Check.Entry(
            "Роща: тёмный дуб среди дубов",
            "Стой в домике. Сцена положила тебе в инвентарь дубовые брёвна и сама попросит у Бори дерево. В роще тёмный дуб ближе к домику и три дуба.",
            "Боря сперва рубит дубы рощи: твоя порода там есть. Не хватило дубов на 16 брёвен: рубит и тёмный дуб, весь, до последнего бревна. В лес не идёт.",
            with -> {
                home2(with, true, true, b -> grove(b, 4, 4, DARKER, 2, 4, OAK, 4, 2, OAK, 0, 0, OAK));
                youDatLog(with);
                with.acrossPrep(40, b -> asked(with));
            }
        ),
        new Check.Entry(
            "Роща: два тёмных дуба через клетку",
            "Стой в домике. Сцена положила тебе в инвентарь дубовые брёвна и сама попросит у Бори дерево. В роще два тёмных дуба через клетку.",
            "Боря рубит ближний тёмный дуб весь, хотя дуба в роще нет. Брёвен больше 16: второй не трогает, он стоит целый. В лес не идёт.",
            with -> {
                home2(with, true, true, b -> grove(b, 4, 4, DARKER, 2, 4, DARKER));
                youDatLog(with);
                with.acrossPrep(40, b -> asked(with));
            }
        ),
        new Check.Entry(
            "Роща: срубил в роще, посадил упавшие",
            "Стой в домике рядом с Борей. Потом иди за ним в рощу.",
            "Боря идёт в рощу к месту срубленного дерева, подбирает 3 саженца и тут же сажает их на пустые места рощи. В окне H: «Собирает саженцы», потом «Сажает рощу».",
            with -> home2(with, true, true, b -> {
                grove(b, 0, 0, OAK, 4, 0, OAK, 0, 4, OAK);
                BlockPos logCabin = b.grove().cellForCheck(2, 2);
                felled(b, logCabin.getX(), logCabin.getZ(), 3);
            })
        ),
        new Check.Entry(
            "Роща: кинул саженцы, ему мало",
            "Стой в домике рядом с Борей. Кинь ему саженцы (Q), глядя на него. Сундук пустой.",
            "Боря подбирает саженцы и говорит «спасибо»-фразу про саженцы. Потом кладёт их в сундук.",
            with -> {
                home2(with, true, true, null);
                youDatSapling(with);
            }
        ),
        new Check.Entry(
            "Роща: кинул саженцы, а их и так много",
            "Стой в домике рядом с Борей. Кинь ему саженцы (Q), глядя на него. В сундуке 100 саженцев.",
            "Боря подбирает их и говорит, что саженцев у него и так много. «Спасибо» не говорит. Потом идёт сажать рощу: саженцев больше 10.",
            with -> {
                home2(with, true, true, null, sapling(Items.OAK_SAPLING, 100));
                youDatSapling(with);
            }
        ),
        new Check.Entry(
            "Роща: кинул саженцы, хватает",
            "В сундуке 40 саженцев, у тебя в руке 3. Иди за Борей в рощу. Когда он посадит 2–3 саженца, кинь ему свои (Q), глядя на него.",
            "Боря подбирает твои саженцы молча: их хватает на рощу, но и не слишком много. И сажает дальше: в сундук их не несёт.",
            with -> {
                home2(with, true, true, null, sapling(Items.OAK_SAPLING, 40));
                youDatSapling(with);
            }
        ),
        new Check.Entry(
            "Роща: вышел из мира, роща та же",
            "В роще уже 5 саженцев, в сундуке 10. Выйди в меню и зайди в мир снова. Потом иди за Борей.",
            "Боря берёт саженцы и сажает их в ту же рощу, рядом с теми пятью. Новое место не ищет.",
            with -> home2(
                with,
                true,
                true,
                b -> grove(b, 0, 0, Items.OAK_SAPLING, 2, 0, Items.OAK_SAPLING, 4, 0, Items.OAK_SAPLING, 0, 2, Items.OAK_SAPLING, 4, 2, Items.OAK_SAPLING),
                sapling(Items.OAK_SAPLING, 10)
            )
        ),
        new Check.Entry(
            "Роща: холмы, лес у дома, первая посадка",
            "Домик в лесу на холмах. Стой в домике. В сундуке 10 саженцев дуба. Потом иди за Борей.",
            "Боря берёт саженцы из сундука и говорит фразу. Уходит на 40–60 блоков от домика, на склон, и сажает все 10. Было: саженцы так и лежали в сундуке, Боря сажать не шёл (на холмах ровного места 20 на 20 нет).",
            with -> {
                hill(with.world3);
                home2(with, HILL, true, true, null, sapling(Items.OAK_SAPLING, 10));
            }
        )
    );

    private GroveCheck() {
    }

    private static Path inWorld(ServerLevel world3, String name) {
        return world3.getServer().getWorldPath(LevelResource.ROOT).resolve(name);
    }

    static void withoutTrack(ServerLevel world3) {
        Path file = inWorld(world3, "роща-навыки.txt");
        if (Files.exists(file)) {
            try {
                for (String lines : Files.readAllLines(file)) {
                    String[] enabledFlag = lines.strip().split(" ");
                    if (enabledFlag.length == 3 && OpenSkills.opens(enabledFlag[1], enabledFlag[2]) == "+".equals(enabledFlag[0])) {
                        OpenSkills.againKey(enabledFlag[1], enabledFlag[2]);
                    }
                }

                Files.delete(file);
            } catch (IOException e) {
                McFriend.LOGGER.warn("ПРОВЕРКА | роща: навыки не вернул", e);
            }
        }

        Grove.onPrepWall = Boolean.getBoolean("mcfriend.grove.stand");
        withoutTrackHill(world3);
        if (Files.exists(inWorld(world3, "роща-была.txt"))) {
            for (int kx = 274; kx <= 283; kx++) {
                for (int towardZ = -182; towardZ <= -172; towardZ++) {
                    world3.getChunk(kx, towardZ);
                }
            }

            int y = terrain(world3, HOME.getX(), HOME.getZ());
            int removedValue = 0;

            for (int dx = -4; dx <= 4; dx++) {
                for (int dz = -4; dz <= 5; dz++) {
                    BlockPos floor2 = new BlockPos(HOME.getX() + dx, y - 1, HOME.getZ() + dz);
                    if (world3.getBlockState(floor2).is(Blocks.COBBLESTONE)) {
                        world3.setBlock(floor2, Blocks.GRASS_BLOCK.defaultBlockState(), 2);
                    }

                    for (int h = 0; h <= 5; h++) {
                        BlockPos where = floor2.above(h + 1);
                        BlockState b = world3.getBlockState(where);
                        if (b.is(Blocks.OAK_PLANKS) || b.is(Blocks.GLASS) || b.is(Blocks.OAK_DOOR) || b.is(Blocks.CHEST) || b.is(BlockTags.BEDS)) {
                            world3.setBlock(where, Blocks.AIR.defaultBlockState(), 18);
                        }
                    }
                }
            }

            for (int x = 4392; x <= 4536; x++) {
                for (int z = -2900; z <= -2748; z++) {
                    if (!own(x, z)) {
                        int top = world3.getHeight(Types.WORLD_SURFACE, x, z);

                        for (int h = top - 1; h >= top - 32; h--) {
                            BlockPos p = new BlockPos(x, h, z);
                            BlockState b = world3.getBlockState(p);
                            if (!b.is(BlockTags.SAPLINGS) && !b.is(BlockTags.LOGS) && !b.is(BlockTags.LEAVES)) {
                                if (!b.isAir() && !b.canBeReplaced()) {
                                    break;
                                }
                            } else {
                                world3.setBlock(p, Blocks.AIR.defaultBlockState(), 18);
                                removedValue++;
                            }
                        }
                    }
                }
            }

            for (ItemEntity e : world3.getEntitiesOfClass(ItemEntity.class, new AABB(4392.0, y - 10, -2900.0, 4537.0, y + 30, -2747.0))) {
                e.discard();
            }

            McFriend.LOGGER.info("ПРОВЕРКА | роща: уборка, снял {} блоков саженцев, брёвен и листвы", removedValue);
        }
    }

    private static void withoutTrackHill(ServerLevel world3) {
        Path file = inWorld(world3, "роща-холмы.txt");
        if (Files.exists(file)) {
            int x0 = HILL.getX() - 90;
            int x1 = HILL.getX() + 90;
            int z0 = HILL.getZ() - 90;
            int z1 = HILL.getZ() + 90;

            for (int kx = x0 >> 4; kx <= x1 >> 4; kx++) {
                for (int towardZ = z0 >> 4; towardZ <= z1 >> 4; towardZ++) {
                    world3.getChunk(kx, towardZ);
                }
            }

            int y = terrain(world3, HILL.getX(), HILL.getZ());

            for (int dx = -4; dx <= 4; dx++) {
                for (int dz = -4; dz <= 5; dz++) {
                    BlockPos floor2 = new BlockPos(HILL.getX() + dx, y - 1, HILL.getZ() + dz);
                    if (world3.getBlockState(floor2).is(Blocks.COBBLESTONE)) {
                        world3.setBlock(floor2, Blocks.GRASS_BLOCK.defaultBlockState(), 2);
                    }

                    for (int h = 0; h <= 5; h++) {
                        BlockPos where = floor2.above(h + 1);
                        BlockState b = world3.getBlockState(where);
                        if (b.is(Blocks.OAK_PLANKS) || b.is(Blocks.GLASS) || b.is(Blocks.OAK_DOOR) || b.is(Blocks.CHEST) || b.is(BlockTags.BEDS)) {
                            world3.setBlock(where, Blocks.AIR.defaultBlockState(), 18);
                        }
                    }
                }
            }

            int removedItem = 0;

            for (int x = x0; x <= x1; x++) {
                for (int z = z0; z <= z1; z++) {
                    BlockPos p = new BlockPos(x, world3.getHeight(Types.WORLD_SURFACE, x, z) - 1, z);
                    if (world3.getBlockState(p).is(BlockTags.SAPLINGS)) {
                        world3.setBlock(p, Blocks.AIR.defaultBlockState(), 18);
                        removedItem++;
                    }
                }
            }

            for (ItemEntity e : world3.getEntitiesOfClass(ItemEntity.class, new AABB(x0, y - 48, z0, x1 + 1, y + 48, z1 + 1))) {
                e.discard();
            }

            try {
                Files.delete(file);
            } catch (IOException e) {
                McFriend.LOGGER.warn("ПРОВЕРКА | роща: роща-холмы.txt не стёр", e);
            }

            McFriend.LOGGER.info("ПРОВЕРКА | роща: холмы, уборка, снял {} саженцев", removedItem);
        }
    }

    private static boolean own(int x, int z) {
        for (int[] toward : OWN) {
            if (x >= toward[0] && x <= toward[2] && z >= toward[1] && z <= toward[3]) {
                return true;
            }
        }

        return false;
    }

    private static void skill(ServerLevel world3) {
        List<String> changedValue = new ArrayList<>();
        if (!OpenSkills.opens("borya", "и1")) {
            OpenSkills.opens2("borya", "и1");
            changedValue.add("+ borya и1");
        }

        if (OpenSkills.opens("borya", "добыча")) {
            OpenSkills.againKey("borya", "добыча");
            changedValue.add("- borya добыча");
        }

        try {
            Files.write(inWorld(world3, "роща-навыки.txt"), changedValue);
            Files.writeString(inWorld(world3, "роща-была.txt"), "да");
        } catch (IOException e) {
            McFriend.LOGGER.warn("ПРОВЕРКА | роща: список навыков не записал", e);
        }
    }

    static int terrain(ServerLevel world3, int x, int z) {
        return world3.getChunkSource().getGenerator().getBaseHeight(x, z, Types.OCEAN_FLOOR_WG, world3, world3.getChunkSource().randomState());
    }

    private static int ground(ServerLevel world3, int x, int z) {
        world3.getChunk(x >> 4, z >> 4);
        return world3.getHeight(Types.MOTION_BLOCKING_NO_LEAVES, x, z);
    }

    private static void sack(BoryaEntity b) {
        b.bag().clearContent();
        b.bag().setItem(35, new ItemStack(Items.DIRT, 64));
        b.bag().setItem(36, new ItemStack(Items.DIRT, 64));
        b.bag().setItem(0, new ItemStack(Items.WOODEN_AXE));
        b.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
        b.setItemSlot(EquipmentSlot.OFFHAND, ItemStack.EMPTY);
        b.flip("ходить за мной", false);
    }

    private static Check.Scene home2(Check.Scene with, boolean chest, boolean inside, Consumer<BoryaEntity> more, ItemStack... inChest) {
        return home2(with, HOME, chest, inside, more, inChest);
    }

    private static Check.Scene home2(Check.Scene with, BlockPos home, boolean chest, boolean inside, Consumer<BoryaEntity> more, ItemStack... inChest) {
        ServerLevel world3 = with.world3;
        skill(world3);
        int x = home.getX();
        int z = home.getZ();
        int y = terrain(world3, x, z);
        BlockPos boxN = new BlockPos(x + 2, y, z - 2);
        Placed.placesBegan();

        try {
            with.home(home, 3, true);
            world3.setBlock(new BlockPos(x, y + 1, z + 3), Blocks.GLASS.defaultBlockState(), 2);
            world3.setBlock(new BlockPos(x, y, z + 3), Blocks.OAK_PLANKS.defaultBlockState(), 2);
            world3.setBlock(new BlockPos(x + 3, y + 1, z), Blocks.AIR.defaultBlockState(), 2);
            world3.setBlock(new BlockPos(x + 3, y, z), Blocks.AIR.defaultBlockState(), 2);
            BlockState bed = (BlockState)Blocks.RED_BED.defaultBlockState().setValue(BedBlock.FACING, Direction.NORTH);
            world3.setBlock(new BlockPos(x - 2, y, z - 1), (BlockState)bed.setValue(BedBlock.PART, BedPart.FOOT), 2);
            world3.setBlock(new BlockPos(x - 2, y, z - 2), (BlockState)bed.setValue(BedBlock.PART, BedPart.HEAD), 2);
            if (chest) {
                world3.setBlock(boxN, Blocks.CHEST.defaultBlockState(), 2);
            }
        } finally {
            Placed.placesEnded();
        }

        if (chest) {
            Container ya = net.donila.friend.box.Box.at(world3, boxN);

            for (int i = 0; ya != null && i < inChest.length; i++) {
                ya.setItem(i, inChest[i]);
            }
        }

        if (inside) {
            with.onPrepPlace(new BlockPos(x - 1, y, z + 1), -135.0F);
        } else {
            with.onPrepPlace(new BlockPos(x - 30, ground(world3, x - 30, z), z), -90.0F);
        }

        BlockPos bedBorya = new BlockPos(x - 2, y, z - 2);
        return with.then(b -> {
            sack(b);
            b.teleportTo(x + 0.5, y, z + 0.5);
            b.bed().assigned2(b, bedBorya);
            if (more != null) {
                more.accept(b);
            }
        });
    }

    private static void felled(BoryaEntity b, int x, int z, int saplingCount) {
        ServerLevel world3 = (ServerLevel)b.level();
        int y = ground(world3, x, z);
        throwName2(world3, x + 1, z, new ItemStack(Items.OAK_SAPLING, 1));
        throwName2(world3, x - 1, z + 1, new ItemStack(Items.OAK_SAPLING, 1));
        throwName2(world3, x + 2, z - 2, new ItemStack(Items.OAK_SAPLING, Math.max(1, saplingCount - 2)));
        throwName2(world3, x, z - 1, new ItemStack(Items.APPLE));
        throwName2(world3, x - 2, z - 1, new ItemStack(Items.STICK, 2));
        b.grove().logHouseForCheck(world3, new BlockPos(x, y, z));
    }

    private static void throwName2(ServerLevel world3, int x, int z, ItemStack what) {
        ItemEntity e = new ItemEntity(world3, x + 0.5, ground(world3, x, z) + 0.1, z + 0.5, what);
        e.setDeltaMovement(Vec3.ZERO);
        e.setDefaultPickUpDelay();
        world3.addFreshEntity(e);
    }

    private static void grow(ServerLevel world3, ResourceKey<ConfiguredFeature<?, ?>> what, BlockPos lower) {
        world3.setBlock(lower, Blocks.AIR.defaultBlockState(), 2);
        boolean cameOut = ((ConfiguredFeature)world3.registryAccess().registryOrThrow(Registries.CONFIGURED_FEATURE).getOrThrow(what))
            .place(world3, world3.getChunkSource().getGenerator(), RandomSource.create(lower.asLong()), lower);
        McFriend.LOGGER.info("ПРОВЕРКА | роща: {} у {} {}", new Object[]{what.location().getPath(), lower.toShortString(), cameOut ? "выросло" : "НЕ выросло"});
    }

    private static void grove(BoryaEntity b, Object... cellsAndTrees) {
        ServerLevel world3 = (ServerLevel)b.level();
        b.grove().setDownForCheck(world3, GROVE, true);

        for (int k = 0; k + 2 < cellsAndTrees.length; k += 3) {
            BlockPos lower = b.grove().cellForCheck((Integer)cellsAndTrees[k], (Integer)cellsAndTrees[k + 1]);
            Object what = cellsAndTrees[k + 2];
            if (what instanceof Item sapling) {
                world3.setBlock(lower, ((BlockItem)sapling).getBlock().defaultBlockState(), 2);
            } else {
                ResourceKey<ConfiguredFeature<?, ?>> kind = (ResourceKey<ConfiguredFeature<?, ?>>)what;
                grow(world3, kind, lower);
            }
        }
    }

    private static void forest(Check.Scene with) {
        for (int[] d3 : FOREST) {
            with.treeOnPrepGround(d3[0], d3[1]);
        }
    }

    private static void asked(Check.Scene with) {
        Wheel.choice(with.you, new WheelPick("дерево", Long.MIN_VALUE));
    }

    private static ItemStack[] sapling(Item what, int howMany) {
        List<ItemStack> cameOut = new ArrayList<>();

        while (howMany > 0) {
            int n = Math.min(64, howMany);
            cameOut.add(new ItemStack(what, n));
            howMany -= n;
        }

        return cameOut.toArray(ItemStack[]::new);
    }

    private static void rain(BoryaEntity b, boolean pours) {
        MinecraftServer server = b.level().getServer();
        if (pours) {
            server.overworld().setWeatherParameters(0, 24000, true, false);
        } else {
            server.overworld().setWeatherParameters(24000, 0, false, false);
            server.overworld().setRainLevel(0.0F);
        }

        Check.weatherYouDat(server, pours);
        McFriend.LOGGER.info("ПРОВЕРКА | роща: дождь {}", pours ? "пошёл" : "кончился");
    }

    private static void youDatSapling(Check.Scene with) {
        with.you.getInventory().setItem(with.you.getInventory().selected, new ItemStack(Items.OAK_SAPLING, 3));
    }

    private static void youDatLog(Check.Scene with) {
        with.you.getInventory().add(new ItemStack(Items.OAK_LOG, 16));
    }

    private static void hill(ServerLevel world3) {
        try {
            Files.writeString(inWorld(world3, "роща-холмы.txt"), "да");
        } catch (IOException e) {
            McFriend.LOGGER.warn("ПРОВЕРКА | роща: роща-холмы.txt не записал", e);
        }
    }

    static int planted(BoryaEntity b) {
        ServerLevel world3 = (ServerLevel)b.level();
        BlockPos corner2 = b.grove().corner2();
        if (corner2 == null) {
            return 0;
        }

        int n = 0;
        int with = Grove.sides();

        for (BlockPos p : BlockPos.betweenClosed(corner2.getX(), corner2.getY() - 4, corner2.getZ(), corner2.getX() + with - 1, corner2.getY() + 6, corner2.getZ() + with - 1)) {
            if (world3.getBlockState(p).is(BlockTags.SAPLINGS)) {
                n++;
            }
        }

        return n;
    }
}
