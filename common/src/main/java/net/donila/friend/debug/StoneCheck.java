package net.donila.friend.debug;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.home.Placed;
import net.donila.friend.skills.OpenSkills;
import net.donila.friend.task.DigsStone;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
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

final class StoneCheck {
    static final BlockPos HOME = TreeCheck.HOME;
    static final int R = 3;
    static final int FLOOR_X = 4491;
    static final int FLOOR_Z = -3002;
    private static final Map<BlockPos, BlockState> DIGGING_OUT = new LinkedHashMap<>();
    private static final String[][] ALL = new String[][]{
        {"borya", "добыча"},
        {"borya", "и1"},
        {"borya", "и2"},
        {"fight", "м1"},
        {"fight", "м2"},
        {"mine", "к1"},
        {"mine", "к2"},
        {"mine", "к3"},
        {"mine", "к4"},
        {"mine", "к5"}
    };
    static final List<Check.Entry> ITEM = List.of(
        new Check.Entry(
            "Камень: из сундука",
            "Ты в домике у входа. Открой H. Все навыки на каменные открыты, у Бори все пять деревянных, в сундуке булыжник. Стой и смотри.",
            "В H «Берёт булыжник из сундука», потом у верстака делает каменные меч, кирку, топор, лопату, мотыгу, в H значок каменной вещи. «Сделал» говорит один раз. Деревянные остаются у него в инвентаре, в запасных ячейках.",
            with -> home2(
                basis(with, "добыча", "и1", "и2", "м1", "м2", "к1", "к2"),
                8,
                16,
                thing2(Items.WOODEN_SWORD),
                thing2(Items.WOODEN_PICKAXE),
                thing2(Items.WOODEN_AXE),
                thing2(Items.WOODEN_SHOVEL),
                thing2(Items.WOODEN_HOE)
            )
        ),
        new Check.Entry(
            "Камень: инструменты есть, кирки и боя нет",
            "Ты в домике у входа, в руке 6 булыжников. Открой H. Открыты «Добыча» и каменные инструменты, кирки и боя нет. Когда Боря попросит булыжник, кинь ему все (Ctrl+Q).",
            "Делает деревянные топор, лопату и мотыгу. Кирку и меч не делает, в H их значков нет. Просит булыжник один раз. Ты кинул: говорит спасибо и делает каменные топор, лопату, мотыгу.",
            with -> home2(basis(with, "добыча", "и1", "и2"), 8, 0)
                .acrossPrep(1, b -> with.you.getInventory().setItem(with.you.getInventory().selected, new ItemStack(Items.COBBLESTONE, 6)))
        ),
        new Check.Entry(
            "Камень: копает сам",
            "Ты в домике у входа. Открой H. У Бори деревянные кирка, топор, лопата, мотыга; в сундуке камня нет. Стой, потом выйди и смотри, куда он ушёл.",
            "Уходит, уже на бегу говорит, что идёт за камнем. В H «Идёт за камнем», потом «Копает себе камень»: на своём месте за домом копает лесенку вниз до камня, неглубоко. Возвращается и делает каменные топор, лопату, мотыгу.",
            with -> home2(
                basis(with, "добыча", "и1", "и2", "к1"),
                8,
                0,
                thing2(Items.WOODEN_PICKAXE),
                thing2(Items.WOODEN_AXE),
                thing2(Items.WOODEN_SHOVEL),
                thing2(Items.WOODEN_HOE)
            )
        ),
        new Check.Entry(
            "Камень: без дома, рядом с тобой",
            "Дома нет, «Иди за мной» нажата. У Бори деревянные кирка, топор, лопата, мотыга и 8 брёвен. Стой рядом. Когда он начнёт копать, походи рядом с ямой и подойди к ней посмотреть. Потом отойди на 15 блоков и снова стой.",
            "Постоял ты: говорит, что накопает камня, копает рядом лесенку вниз. Ходишь рядом, подходишь к яме: копает дальше. Ты ушёл на 15: бросает, говорит своё и идёт за тобой, ямка остаётся. Ты встал: копает снова рядом, потом ставит верстак, делает каменные вещи и забирает верстак.",
            with -> {
                basis(with, "добыча", "и1", "и2", "к1");
                int y = ground(with.world3, 4491, -3002);
                with.onPrepPlace(new BlockPos(4491, y, -3002), 0.0F);
                with.behindByYou();
                with.then(
                    b -> {
                        inventory(
                            b,
                            thing2(Items.WOODEN_PICKAXE),
                            thing2(Items.WOODEN_AXE),
                            thing2(Items.WOODEN_SHOVEL),
                            thing2(Items.WOODEN_HOE),
                            new ItemStack(Items.OAK_LOG, 8)
                        );
                        b.teleportTo(4493.5, ground(with.world3, 4493, -3002), -3001.5);
                    }
                );
            }
        ),
        new Check.Entry(
            "Камень: кирка сломалась",
            "У Бори деревянная кирка, ей осталось 5 ударов, верстак и палки с собой, камня нет, навык «Шахта» открыт. Открой H, иди за ним и стой у его лесенки, пока он копает камень.",
            "Пятый камень ломает кирку. Ставит верстак рядом, говорит про кирку, делает новую каменную, верстак забирает и копает дальше. Ты стоишь у лесенки: он копает, к тебе туда-сюда не ходит. Потом дома делает каменные топор, лопату, мотыгу.",
            with -> {
                home2(
                    basis(with, "добыча", "и1", "и2", "к1", "к2"),
                    8,
                    0,
                    pickaxe(Items.WOODEN_PICKAXE, 5),
                    thing2(Items.WOODEN_AXE),
                    thing2(Items.WOODEN_SHOVEL),
                    thing2(Items.WOODEN_HOE),
                    thing2(Items.CRAFTING_TABLE),
                    new ItemStack(Items.STICK, 2)
                );
                opensStill(with.world3, "borya", "шахта");
            }
        ),
        new Check.Entry(
            "Камень: с нуля",
            "Ты в домике у входа. Открой H. Все навыки на каменные открыты, у Бори нет ни одной вещи, сундук пуст. Иди за ним и смотри.",
            "Уходит в рощу и рубит руками, топор там не делает. Дома делает одну деревянную кирку. Уходит за камнем, копает его и дома делает каменные меч, кирку, топор, лопату, мотыгу. Деревянных меча, топора, лопаты и мотыги не делает. Сделал каменную кирку: в H в ячейке кирки сразу она, не деревянная.",
            with -> {
                for (int[] d3 : TreeCheck.GROVE) {
                    with.treeOnPrepGround(d3[0], d3[1]);
                }

                home2(basis(with, "добыча", "и1", "и2", "м1", "м2", "к1", "к2"), 0, 0);
            }
        )
    );

    private StoneCheck() {
    }

    static void withoutTrack(ServerLevel world3) {
        Path file = fileSkill(world3);
        if (Files.exists(file)) {
            try {
                for (String lines : Files.readAllLines(file)) {
                    String[] enabledFlag = lines.strip().split(" ");
                    if (enabledFlag.length == 2 && OpenSkills.opens(enabledFlag[0], enabledFlag[1])) {
                        OpenSkills.againKey(enabledFlag[0], enabledFlag[1]);
                    }
                }

                Files.delete(file);
            } catch (IOException e) {
                McFriend.LOGGER.warn("ПРОВЕРКА | камень: навыки не вернул", e);
            }
        }

        DigsStone.dig = null;
        List<Entry<BlockPos, BlockState>> was = new ArrayList<>(DIGGING_OUT.entrySet());
        Collections.reverse(was);

        for (Entry<BlockPos, BlockState> toward : was) {
            world3.getChunk(toward.getKey());
            world3.setBlock(toward.getKey(), toward.getValue(), 18);
        }

        for (BlockPos p : DIGGING_OUT.keySet()) {
            for (ItemEntity e : world3.getEntitiesOfClass(ItemEntity.class, new AABB(p).inflate(4.0))) {
                e.discard();
            }

            for (BlockPos in : BlockPos.betweenClosed(p.offset(-3, -2, -3), p.offset(3, 3, 3))) {
                if (world3.getBlockState(in).is(Blocks.CRAFTING_TABLE)) {
                    world3.setBlock(in, Blocks.AIR.defaultBlockState(), 2);
                }
            }
        }

        if (!DIGGING_OUT.isEmpty()) {
            McFriend.LOGGER.info("ПРОВЕРКА | камень: засыпал {} клеток лесенки", DIGGING_OUT.size());
        }

        DIGGING_OUT.clear();
        int y = TreeCheck.terrain(world3, 4491, -3002);

        for (BlockPos p : BlockPos.betweenClosed(4467, y - 4, -3026, 4515, y + 10, -2978)) {
            if (world3.getBlockState(p).is(Blocks.CRAFTING_TABLE)) {
                world3.setBlock(p, Blocks.AIR.defaultBlockState(), 2);
            }
        }

        for (ItemEntity e : world3.getEntitiesOfClass(ItemEntity.class, new AABB(4465.0, y - 8, -3028.0, 4517.0, y + 20, -2976.0))) {
            e.discard();
        }
    }

    private static Path fileSkill(ServerLevel world3) {
        return world3.getServer().getWorldPath(LevelResource.ROOT).resolve("камень-навыки.txt");
    }

    private static void opensStill(ServerLevel world3, String branch, String node) {
        if (!OpenSkills.opens(branch, node)) {
            OpenSkills.opens2(branch, node);

            try {
                Files.write(fileSkill(world3), List.of(branch + " " + node), StandardOpenOption.CREATE, StandardOpenOption.APPEND);
            } catch (IOException e) {
                McFriend.LOGGER.warn("ПРОВЕРКА | камень: навык {} не записал", node, e);
            }
        }
    }

    private static void skill(ServerLevel world3, String... id) {
        List<String> opened = new ArrayList<>();
        List<String> need2 = List.of(id);

        for (String[] enabledFlag : ALL) {
            boolean need = need2.contains(enabledFlag[1]);
            if (need && !OpenSkills.opens(enabledFlag[0], enabledFlag[1])) {
                OpenSkills.opens2(enabledFlag[0], enabledFlag[1]);
                opened.add(enabledFlag[0] + " " + enabledFlag[1]);
            } else if (!need && OpenSkills.opens(enabledFlag[0], enabledFlag[1])) {
                OpenSkills.againKey(enabledFlag[0], enabledFlag[1]);
            }
        }

        try {
            Files.write(fileSkill(world3), opened);
        } catch (IOException e) {
            McFriend.LOGGER.warn("ПРОВЕРКА | камень: список навыков не записал", e);
        }
    }

    private static int ground(ServerLevel world3, int x, int z) {
        world3.getChunk(x >> 4, z >> 4);
        return world3.getHeight(Types.MOTION_BLOCKING_NO_LEAVES, x, z);
    }

    private static Check.Scene basis(Check.Scene with, String... skill) {
        skill(with.world3, skill);
        DigsStone.dig = (where, what) -> DIGGING_OUT.putIfAbsent(where, what);
        return with;
    }

    private static void inventory(BoryaEntity b, ItemStack... thing) {
        b.bag().clearContent();
        b.bag().setItem(35, new ItemStack(Items.DIRT, 64));
        b.bag().setItem(36, new ItemStack(Items.DIRT, 64));

        for (ItemStack s : thing) {
            ItemStack remainder = b.stow(s);
            if (!remainder.isEmpty()) {
                McFriend.LOGGER.warn("ПРОВЕРКА | камень: в инвентарь не влезло {}", remainder);
            }
        }

        b.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
        b.setItemSlot(EquipmentSlot.OFFHAND, ItemStack.EMPTY);
        b.flip("ходить за мной", false);
    }

    private static Check.Scene home2(Check.Scene with, int log, int stone2, ItemStack... thing) {
        ServerLevel world3 = with.world3;
        int x = HOME.getX();
        int z = HOME.getZ();
        int y = TreeCheck.terrain(world3, x, z);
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
            world3.setBlock(new BlockPos(x + 2, y, z + 2), Blocks.CRAFTING_TABLE.defaultBlockState(), 2);
        } finally {
            Placed.placesEnded();
        }

        Container boxN = net.donila.friend.box.Box.at(world3, chest);
        if (boxN != null) {
            if (log > 0) {
                boxN.setItem(0, new ItemStack(Items.OAK_LOG, log));
            }

            if (stone2 > 0) {
                boxN.setItem(1, new ItemStack(Items.COBBLESTONE, stone2));
            }
        }

        with.onPrepPlace(new BlockPos(x - 1, y, z + 1), -135.0F);
        BlockPos bedBorya = new BlockPos(x - 2, y, z - 2);
        return with.then(b -> {
            inventory(b, thing);
            b.teleportTo(x + 0.5, y, z + 0.5);
            b.bed().assigned2(b, bedBorya);
        });
    }

    private static ItemStack thing2(Item what) {
        return new ItemStack(what);
    }

    private static ItemStack pickaxe(Item which, int hit2) {
        ItemStack toward = new ItemStack(which);
        toward.setDamageValue(toward.getMaxDamage() - hit2);
        return toward;
    }
}
