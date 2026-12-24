package net.donila.friend.debug;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.home.Placed;
import net.donila.friend.skills.OpenSkills;
import net.donila.friend.task.Wood;
import net.donila.friend.wheel.Wheel;
import net.donila.friend.wheel.WheelPick;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.Container;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.level.levelgen.Heightmap.Types;
import net.minecraft.world.level.storage.LevelResource;
import net.minecraft.world.phys.AABB;

final class TreeCheck {
    static final BlockPos HOME = new BlockPos(4505, 0, -3052);
    static final int R = 3;
    static final int[][] GROVE = new int[][]{
        {4478, -3058}, {4484, -3058}, {4490, -3058}, {4478, -3052}, {4484, -3052}, {4490, -3052}, {4478, -3046}, {4484, -3046}, {4490, -3046}
    };
    static final int BY_GROVE_X = 4497;
    static final int BY_GROVE_Z = -3052;
    static final int FLOOR_X = 4498;
    static final int FLOOR_Z = -3041;
    static final int AXE_X = 4491;
    static final int AXE_Z = -3010;
    private static final String[][] SKILL = new String[][]{{"borya", "добыча"}, {"borya", "и1"}, {"fight", "м1"}, {"mine", "к1"}};
    private static final String[][] HIGHER = new String[][]{
        {"borya", "и2"},
        {"borya", "и3"},
        {"borya", "и4"},
        {"borya", "и5"},
        {"fight", "м2"},
        {"fight", "м3"},
        {"fight", "м4"},
        {"fight", "м5"},
        {"mine", "к2"},
        {"mine", "к3"},
        {"mine", "к4"},
        {"mine", "к5"}
    };
    static final List<Check.Entry> ITEM = List.of(
        new Check.Entry(
            "Добыча: дома из сундука",
            "Ты в домике у входа. Боря спросит, где поставить верстак: нажми R и наведи на «Иди за мной». Потом «Ставь где хочешь» и снова R.",
            "На вопросе «Иди за мной» и просьбы в «Попросить…» серые: «Сначала ответь Боре». «Сейчас покажу» и «Ставь где хочешь» обычные. Ответил: кнопки сразу снова обычные, хоть он ещё глядит на тебя.",
            with -> home2(basis(with, true, 0), 8, true)
        ),
        new Check.Entry(
            "Добыча: верстак, «Сейчас покажу»",
            "Ты в домике у входа. Боря спросит, где поставить верстак: R, «Сейчас покажу», снова R. Потом щёлкни правой по полу у стены напротив входа и снова R.",
            "Сразу после «Сейчас покажу» «Иди за мной» и просьбы в «Попросить…» серые: «Сначала покажи место». Щёлкнул: верстак встаёт там, кнопки снова обычные.",
            with -> home2(basis(with, true, 0), 8, true)
        ),
        new Check.Entry(
            "Добыча: топор в лесу",
            "Сцена сама попросила «Добудь дерева». У Бори нет топора. Стой и смотри.",
            "Топор не просит. Рубит руками 3 бревна, ставит рядом верстак, говорит про топор, стучит, топор в лапе, верстак забирает. Дальше рубит топором и несёт тебе 16 брёвен.",
            with -> byGrove(basis(with, true, 2), withoutAxe())
        ),
        new Check.Entry(
            "Добыча: «Руби руками»",
            "Сцена сама попросила «Добудь дерева». Боря попросит топор: R, «Руби руками».",
            "Отвечает по-новому, что сделает топор сам. Рубит руками 3 бревна, делает топор у верстака, верстак забирает, рубит топором.",
            with -> byGrove(basis(with, true, 1), withoutAxe())
        ),
        new Check.Entry(
            "Добыча: без навыка просит топор",
            "Навыка «Добыча» нет. Сцена сама попросила «Добудь дерева». Боря попросит топор: R, «Руби руками».",
            "Как раньше: старая фраза «руками так руками», рубит руками, верстак не ставит, топор не делает.",
            with -> byGrove(basis(with, false, 0), withoutAxe())
        ),
        new Check.Entry(
            "Добыча: поход за деревом себе",
            "Ты у домика, у западного окна. Открой H. Когда вернётся и спросит про верстак: R, «Ставь где хочешь».",
            "Через секунду-две бежит к роще и уже на бегу говорит, что сходит за деревом: не встаёт, к тебе не оборачивается. В H «Рубит себе дерево». В роще делает топор, рубит, несёт домой и там делает остальное.",
            with -> home2(basis(with, true, 0), 0, false)
        ),
        new Check.Entry(
            "Добыча: ты кинул дерево",
            "Ты в домике у входа, в руке 20 брёвен. Как только Боря скажет, что идёт за деревом, кинь ему все брёвна (Ctrl+Q).",
            "Поднимает, говорит спасибо и в рощу не идёт: делает вещи дома из твоих брёвен. «Сделал …» говорит про ту вещь, что держит в лапе, и держит её, пока не договорит.",
            with -> home2(basis(with, true, 0), 0, true)
                .acrossPrep(1, b -> with.you.getInventory().setItem(with.you.getInventory().selected, new ItemStack(Items.OAK_LOG, 20)))
        ),
        new Check.Entry(
            "Добыча: после твоих рубит себе",
            "У Бори деревянный топор, других вещей нет, дом рядом. Сцена сама попросила «Добудь дерева». Открой H.",
            "Рубит тебе 16 брёвен. Потом в H «Рубит себе дерево»: рубит ещё себе. Несёт тебе только твои, свои оставляет.",
            with -> {
                home2(basis(with, true, 0), 0, false);
                with.onPrepPlace(new BlockPos(4497, ground(with.world3, 4497, -3052), -3052), 90.0F);
                BlockPos bed = new BlockPos(HOME.getX() - 2, terrain(with.world3, HOME.getX(), HOME.getZ()), HOME.getZ() - 2);
                with.then(b -> {
                    sack(b, thing2(Items.WOODEN_AXE));
                    setDown2(b, 4495, -3051);
                    b.bed().assigned2(b, bed);
                    asked(with);
                });
            }
        ),
        new Check.Entry(
            "Добыча: без дома, при тебе",
            "Дома нет. У Бори в инвентаре 8 брёвен, вещей нет. Стой рядом.",
            "Ставит верстак рядом с собой, делает вещи, верстак забирает с собой.",
            with -> {
                basis(with, true, 0);
                int y = ground(with.world3, 4498, -3041);
                with.onPrepPlace(new BlockPos(4498, y, -3041), 90.0F);
                with.then(b -> {
                    sack(b, new ItemStack(Items.OAK_LOG, 8));
                    setDown2(b, 4495, -3041);
                });
            }
        ),
        new Check.Entry(
            "Добыча: рубил себе, ты «Добудь дерева»",
            "Открой H. Когда в H «Рубит себе дерево» и он срубит пару брёвен: R, «Попросить…», «Добудь дерева».",
            "Не говорит «я и так рублю». В H «Рубит дерево для тебя». Несёт тебе 16 брёвен, свои оставляет.",
            with -> home2(basis(with, true, 0), 0, false)
        ),
        new Check.Entry(
            "Добыча: рубил себе, «Иди за мной»",
            "Открой H. Когда в H «Рубит себе дерево»: R, «Иди за мной», и отойди от рощи.",
            "Сразу бросает рубить и идёт за тобой. Брёвна, что успел, остаются у него.",
            with -> home2(basis(with, true, 0), 0, false)
        ),
        new Check.Entry(
            "Добыча: без навыка дома",
            "Навыка «Добыча» нет. Ты в домике у входа, в сундуке 8 брёвен. Открой H и постой 20 секунд.",
            "В H в «Ему нужно» пять значков: меч, кирка, топор, лопата, мотыга. Сам ничего не делает: брёвна не берёт, верстак не ставит.",
            with -> home2(basis(with, false, 0), 8, true)
        ),
        new Check.Entry(
            "Добыча: топор в поле, потом к роще",
            "Ты в поле, Боря перед тобой, за ним вдали роща. У него 3 бревна и нет инструментов. Стой и смотри.",
            "Ставит верстак, делает топор, показывает его в лапе. Потом бежит от тебя к роще: ты видишь его спину, он смотрит на дорогу. Лицом к тебе не бежит, голову назад не держит, на прыжках его не разворачивает.",
            with -> {
                home2(basis(with, true, 0), 0, false);
                with.onPrepPlace(new BlockPos(4491, ground(with.world3, 4491, -3006), -3006), 180.0F);
                BlockPos bed = new BlockPos(HOME.getX() - 2, terrain(with.world3, HOME.getX(), HOME.getZ()), HOME.getZ() - 2);
                with.then(b -> {
                    sack(b, new ItemStack(Items.OAK_LOG, 3));
                    setDown2(b, 4491, -3010);
                    b.bed().assigned2(b, bed);
                });
            }
        ),
        new Check.Entry(
            "Без кнопки: на бегу Борю к тебе не переносит",
            "Ровное поле, «Иди за мной» выключена, Боря у тебя за спиной и живёт сам. Беги прямо вперёд с прыжками 5 секунд и не оглядывайся. Потом остановись и оглянись.",
            "Боря далеко позади: там, где был, или бежит к тебе сам. За спиной у тебя он не появился. Раньше за эти секунды его уже перенесло бы к тебе, в 10–15 блоков за спину.",
            with -> {
                int x = 4712;
                int z = -3169;
                with.world3.getChunk(x >> 4, z >> 4);
                PickaxeCheck.withoutTrackOnPrepStripe(with.world3);
                skill(with.world3, false);
                with.onPrepPlace(new BlockPos(x, ground(with.world3, x, z), z), -90.0F).then(b -> {
                    sack(b);
                    b.teleportTo(x - 2.5, ground(with.world3, x - 3, z), z + 0.5);
                });
            }
        )
    );

    private TreeCheck() {
    }

    static void withoutTrack(ServerLevel world3) {
        Path file = fileSkill(world3);
        if (Files.exists(file)) {
            try {
                for (String lines : Files.readAllLines(file)) {
                    String[] enabledFlag = lines.strip().split(" ");
                    if (enabledFlag.length == 3 && "+".equals(enabledFlag[0])) {
                        if (!OpenSkills.opens(enabledFlag[1], enabledFlag[2])) {
                            OpenSkills.againKey(enabledFlag[1], enabledFlag[2]);
                        }
                    } else if (enabledFlag.length == 2 && OpenSkills.opens(enabledFlag[0], enabledFlag[1])) {
                        OpenSkills.againKey(enabledFlag[0], enabledFlag[1]);
                    }
                }

                Files.delete(file);
            } catch (IOException e) {
                McFriend.LOGGER.warn("ПРОВЕРКА | дерево: навыки не вернул", e);
            }
        }

        Wood.cubeWall = 0;

        for (int kx = 279; kx <= 282; kx++) {
            for (int towardZ = -192; towardZ <= -188; towardZ++) {
                world3.getChunk(kx, towardZ);
            }
        }

        int y = terrain(world3, HOME.getX(), HOME.getZ());

        for (int dx = -4; dx <= 4; dx++) {
            for (int dz = -4; dz <= 5; dz++) {
                BlockPos floor2 = new BlockPos(HOME.getX() + dx, y - 1, HOME.getZ() + dz);
                if (world3.getBlockState(floor2).is(Blocks.COBBLESTONE)) {
                    world3.setBlock(floor2, Blocks.GRASS_BLOCK.defaultBlockState(), 2);
                }

                for (int h = 0; h <= 5; h++) {
                    BlockPos where = floor2.above(h + 1);
                    BlockState b = world3.getBlockState(where);
                    if (b.is(Blocks.OAK_PLANKS)
                        || b.is(Blocks.GLASS)
                        || b.is(Blocks.OAK_DOOR)
                        || b.is(Blocks.CHEST)
                        || b.is(Blocks.CRAFTING_TABLE)
                        || b.is(BlockTags.BEDS)) {
                        world3.setBlock(where, Blocks.AIR.defaultBlockState(), 18);
                    }
                }
            }
        }

        for (BlockPos p : BlockPos.betweenClosed(4470, y - 4, -3064, 4512, y + 10, -3036)) {
            if (world3.getBlockState(p).is(Blocks.CRAFTING_TABLE)) {
                world3.setBlock(p, Blocks.AIR.defaultBlockState(), 2);
            }
        }

        for (ItemEntity e : world3.getEntitiesOfClass(ItemEntity.class, new AABB(4466.0, y - 8, -3068.0, 4516.0, y + 20, -3032.0))) {
            e.discard();
        }

        int fieldY = terrain(world3, 4491, -3010);

        for (BlockPos p : BlockPos.betweenClosed(4483, fieldY - 4, -3018, 4499, fieldY + 10, -3002)) {
            if (world3.getBlockState(p).is(Blocks.CRAFTING_TABLE)) {
                world3.setBlock(p, Blocks.AIR.defaultBlockState(), 2);
            }
        }

        for (ItemEntity e : world3.getEntitiesOfClass(ItemEntity.class, new AABB(4481.0, fieldY - 8, -3020.0, 4501.0, fieldY + 20, -3000.0))) {
            e.discard();
        }
    }

    private static Path fileSkill(ServerLevel world3) {
        return world3.getServer().getWorldPath(LevelResource.ROOT).resolve("дерево-навыки.txt");
    }

    private static void skill(ServerLevel world3, boolean mines2) {
        List<String> opened = new ArrayList<>();

        for (String[] enabledFlag : SKILL) {
            boolean need = mines2 || !"добыча".equals(enabledFlag[1]);
            if (need && !OpenSkills.opens(enabledFlag[0], enabledFlag[1])) {
                OpenSkills.opens2(enabledFlag[0], enabledFlag[1]);
                opened.add(enabledFlag[0] + " " + enabledFlag[1]);
            } else if (!need && OpenSkills.opens(enabledFlag[0], enabledFlag[1])) {
                OpenSkills.againKey(enabledFlag[0], enabledFlag[1]);
            }
        }

        for (String[] enabledFlag : HIGHER) {
            if (OpenSkills.opens(enabledFlag[0], enabledFlag[1])) {
                OpenSkills.againKey(enabledFlag[0], enabledFlag[1]);
                opened.add("+ " + enabledFlag[0] + " " + enabledFlag[1]);
            }
        }

        try {
            Files.write(fileSkill(world3), opened);
        } catch (IOException e) {
            McFriend.LOGGER.warn("ПРОВЕРКА | дерево: список навыков не записал", e);
        }
    }

    static int terrain(ServerLevel world3, int x, int z) {
        return world3.getChunkSource().getGenerator().getBaseHeight(x, z, Types.OCEAN_FLOOR_WG, world3, world3.getChunkSource().randomState());
    }

    private static int ground(ServerLevel world3, int x, int z) {
        world3.getChunk(x >> 4, z >> 4);
        return world3.getHeight(Types.MOTION_BLOCKING_NO_LEAVES, x, z);
    }

    private static Check.Scene basis(Check.Scene with, boolean mines2, int cube) {
        skill(with.world3, mines2);
        Wood.cubeWall = cube;

        for (int[] d3 : GROVE) {
            with.treeOnPrepGround(d3[0], d3[1]);
        }

        return with;
    }

    private static void sack(BoryaEntity b, ItemStack... thing) {
        b.bag().clearContent();
        b.bag().setItem(35, new ItemStack(Items.DIRT, 64));
        b.bag().setItem(36, new ItemStack(Items.DIRT, 64));

        for (int i = 0; i < thing.length; i++) {
            b.bag().setItem(i, thing[i]);
        }

        b.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
        b.setItemSlot(EquipmentSlot.OFFHAND, ItemStack.EMPTY);
        b.flip("ходить за мной", false);
    }

    private static void setDown2(BoryaEntity b, int x, int z) {
        ServerLevel world3 = (ServerLevel)b.level();
        b.teleportTo(x + 0.5, ground(world3, x, z), z + 0.5);
    }

    private static Check.Scene home2(Check.Scene with, int log, boolean inside, ItemStack... thing) {
        ServerLevel world3 = with.world3;
        int x = HOME.getX();
        int z = HOME.getZ();
        int y = terrain(world3, x, z);
        BlockPos chest = new BlockPos(x + 2, y, z - 2);
        Placed.placesBegan();

        try {
            with.home(HOME, 3, true);
            world3.setBlock(new BlockPos(x, y + 1, z + 3), Blocks.GLASS.defaultBlockState(), 2);
            world3.setBlock(new BlockPos(x, y, z + 3), Blocks.OAK_PLANKS.defaultBlockState(), 2);
            world3.setBlock(new BlockPos(x - 3, y + 1, z), Blocks.AIR.defaultBlockState(), 2);
            world3.setBlock(new BlockPos(x - 3, y, z), Blocks.AIR.defaultBlockState(), 2);
            BlockState bed = (BlockState)Blocks.RED_BED.defaultBlockState().setValue(BedBlock.FACING, Direction.NORTH);
            world3.setBlock(new BlockPos(x - 2, y, z - 1), (BlockState)bed.setValue(BedBlock.PART, BedPart.FOOT), 2);
            world3.setBlock(new BlockPos(x - 2, y, z - 2), (BlockState)bed.setValue(BedBlock.PART, BedPart.HEAD), 2);
            world3.setBlock(chest, Blocks.CHEST.defaultBlockState(), 2);
        } finally {
            Placed.placesEnded();
        }

        Container boxN = net.donila.friend.box.Box.at(world3, chest);
        if (boxN != null && log > 0) {
            boxN.setItem(0, new ItemStack(Items.OAK_LOG, log));
        }

        if (inside) {
            with.onPrepPlace(new BlockPos(x - 1, y, z + 1), -135.0F);
        } else {
            with.onPrepPlace(new BlockPos(x - 3 - 5, ground(world3, x - 3 - 5, z), z), -90.0F);
        }

        BlockPos bedBorya = new BlockPos(x - 2, y, z - 2);
        return with.then(b -> {
            sack(b, thing);
            b.teleportTo(x + 0.5, y, z + 0.5);
            b.bed().assigned2(b, bedBorya);
        });
    }

    private static Check.Scene byGrove(Check.Scene with, ItemStack... thing) {
        int y = ground(with.world3, 4497, -3052);
        with.onPrepPlace(new BlockPos(4497, y, -3052), 90.0F);
        return with.then(b -> {
            sack(b, thing);
            setDown2(b, 4495, -3051);
            asked(with);
        });
    }

    private static void asked(Check.Scene with) {
        Wheel.choice(with.you, new WheelPick("дерево", Long.MIN_VALUE));
    }

    private static ItemStack thing2(Item what) {
        return new ItemStack(what);
    }

    private static ItemStack[] withoutAxe() {
        return new ItemStack[]{thing2(Items.WOODEN_PICKAXE), thing2(Items.WOODEN_SHOVEL), thing2(Items.WOODEN_HOE), thing2(Items.WOODEN_SWORD)};
    }
}
