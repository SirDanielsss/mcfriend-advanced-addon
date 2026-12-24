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
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Clearable;
import net.minecraft.world.Container;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.AbstractFurnaceBlock;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.level.storage.LevelResource;
import net.minecraft.world.phys.AABB;

final class IronCheck {
    static final BlockPos HOME = TreeCheck.HOME;
    static final int R = 3;
    private static final String[][] ALL = new String[][]{
        {"borya", "добыча"},
        {"borya", "и1"},
        {"borya", "и2"},
        {"borya", "и3"},
        {"borya", "и4"},
        {"borya", "и5"},
        {"fight", "м1"},
        {"fight", "м2"},
        {"fight", "м3"},
        {"fight", "м4"},
        {"fight", "м5"},
        {"fight", "б1"},
        {"fight", "б2"},
        {"fight", "б3"},
        {"fight", "б4"},
        {"fight", "щит"},
        {"mine", "к1"},
        {"mine", "к2"},
        {"mine", "к3"},
        {"mine", "к4"},
        {"mine", "к5"}
    };
    private static final String[] TOOL = new String[]{"добыча", "и1", "и2", "и3", "м1", "м2", "м3", "к1", "к2", "к3"};
    private static final String[] SWORD_AND_PICKAXE = new String[]{"добыча", "м1", "м2", "м3", "к1", "к2", "к3"};
    static final List<Check.Entry> ITEM = List.of(
        new Check.Entry(
            "Железо: из сундука",
            "Ты в домике у входа. Открой H. Открыты «Добыча» и железные инструменты, меч и кирка. У Бори пять каменных вещей и 8 булыжников. В сундуке 11 сырого железа и 2 угля. Печки в доме нет. Когда Боря спросит, где поставить печку, выбери в колесе «Сейчас покажу» и щёлкни правой кнопкой по блоку пола.",
            "В H «Берёт железо из сундука». Делает печку и спрашивает, где поставить: кнопки «Сейчас покажу» и «Ставь где хочешь». На «Сейчас покажу» отвечает своей фразой и ждёт, видно прозрачную печку. Ставит печку, где показал, и говорит про неё. Кладёт уголь и руду, в H «Плавит железо». Стоит у печки и роняет одну фразу. Готовое забирает по ходу: через 20 секунд идёт к верстаку и делает железный меч, возвращается к печке, потом кирку, топор, лопату, мотыгу. Каменные вещи остаются у него в запасных ячейках.",
            with -> home2(
                skill(with, TOOL),
                IronCheck.Oven.NO,
                List.of(thing2(Items.OAK_LOG, 8), thing2(Items.RAW_IRON, 11), thing2(Items.COAL, 2)),
                thing2(Items.STONE_SWORD),
                thing2(Items.STONE_PICKAXE),
                thing2(Items.STONE_AXE),
                thing2(Items.STONE_SHOVEL),
                thing2(Items.STONE_HOE),
                thing2(Items.COBBLESTONE, 8)
            )
        ),
        new Check.Entry(
            "Железо: просит у тебя",
            "Ты в домике у входа, в руке 5 железных слитков. Открой H. Открыты «Добыча», железный меч и железная кирка. У Бори каменные меч и кирка, железа нет нигде. Когда Боря попросит железо, кинь ему все слитки (Ctrl+Q).",
            "В H в «Ему нужно» значки железного меча и железной кирки. Подходит и просит железо один раз, числа не называет. Ты кинул: говорит спасибо и у верстака делает железный меч и железную кирку. Меч и броню отдельно не просит.",
            with -> youDatIntoHand(
                home2(skill(with, SWORD_AND_PICKAXE), IronCheck.Oven.HIS, List.of(thing2(Items.OAK_LOG, 8)), thing2(Items.STONE_SWORD), thing2(Items.STONE_PICKAXE)),
                thing2(Items.IRON_INGOT, 5)
            )
        ),
        new Check.Entry(
            "Печка: ты забрал железо и вернул",
            "Ты в домике у входа. У Бори 5 сырого железа и уголь, в доме стоит его печка. Дождись, когда в печке появятся два слитка. Открой печку и забери слитки, руду не трогай. Когда Боря попросит вернуть, верни: положи назад в печку или кинь ему.",
            "Забрал слитки: Боря сразу, от печки, возмущается и просит вернуть слитки. Вернул: радуется, без «спасибо», и плавит дальше, потом делает железные меч и кирку. Не обижается. Руда вместо слитков: сцена «Печка: ты забрал руду и вернул».",
            with -> home2(
                skill(with, SWORD_AND_PICKAXE),
                IronCheck.Oven.HIS,
                List.of(thing2(Items.OAK_LOG, 8)),
                thing2(Items.STONE_SWORD),
                thing2(Items.STONE_PICKAXE),
                thing2(Items.RAW_IRON, 5),
                thing2(Items.COAL, 1)
            )
        ),
        new Check.Entry(
            "Печка: ты забрал железо и не вернул",
            "Ты в домике у входа. У Бори 5 сырого железа и уголь, в доме стоит его печка. Дождись, когда он встанет у печки. Открой печку, забери слитки или руду и не возвращай. Когда в чате появится сообщение, нажми в колесе «Иди за мной».",
            "Боря просит вернуть и ждёт 10 секунд. Потом забранное пропадает у тебя из инвентаря, у Бори сразу все слитки, в чате «Не надо вести себя как мудак.». Боря идёт к верстаку и делает меч и кирку. Минуту на тебя не смотрит. На «Иди за мной» отказывает фразой про печку, над головой значок злости. После отказа все три кнопки серые, «Боря злится», пока он дуется. Две другие кнопки: сцены «Печка: не вернул, «Добудь дерева»» и «Печка: не вернул, «Найди еды»».",
            with -> home2(
                skill(with, SWORD_AND_PICKAXE),
                IronCheck.Oven.HIS,
                List.of(thing2(Items.OAK_LOG, 8)),
                thing2(Items.STONE_SWORD),
                thing2(Items.STONE_PICKAXE),
                thing2(Items.RAW_IRON, 5),
                thing2(Items.COAL, 1)
            )
        ),
        new Check.Entry(
            "Печка: ты забрал топливо",
            "Ты в домике у входа. У Бори 5 сырого железа и 4 бревна, угля нет: топить он будет досками. Дождись, когда он встанет у печки. Открой печку и забери доски из нижней ячейки.",
            "Боря бурчит, не тебе, и подкладывает свои доски. Вернуть не просит и не обижается. Плавка идёт дальше, он делает железные меч и кирку.",
            with -> home2(
                skill(with, SWORD_AND_PICKAXE),
                IronCheck.Oven.HIS,
                List.of(),
                thing2(Items.STONE_SWORD),
                thing2(Items.STONE_PICKAXE),
                thing2(Items.RAW_IRON, 5),
                thing2(Items.OAK_LOG, 4)
            )
        ),
        new Check.Entry(
            "Печка: ты сломал печку",
            "Ты в домике у входа, в руке железная кирка. У Бори 5 сырого железа и уголь, в доме стоит его печка. Дождись, когда он встанет у печки, и сломай её киркой. Его железо с земли не подбирай.",
            "Руда, слитки и уголь высыпаются. Боря возмущается своей фразой, подбирает своё и печку, ставит печку на то же место, молча, и плавит заново. Потом делает железные меч и кирку. Если подобрать его железо раньше него, он просит вернуть, как в сцене «ты забрал железо и вернул».",
            with -> youDatIntoHand(
                home2(
                    skill(with, SWORD_AND_PICKAXE),
                    IronCheck.Oven.HIS,
                    List.of(thing2(Items.OAK_LOG, 8)),
                    thing2(Items.STONE_SWORD),
                    thing2(Items.STONE_PICKAXE),
                    thing2(Items.RAW_IRON, 5),
                    thing2(Items.COAL, 2)
                ),
                thing2(Items.IRON_PICKAXE)
            )
        ),
        new Check.Entry(
            "Железо: броня по частям",
            "Ты в домике у входа. Открой H. Открыты «Добыча», железная броня и «Щит». У Бори 25 сырого железа, 4 угля и 8 брёвен, в доме стоит его печка. Стой и смотри, это 4 минуты.",
            "В H в «Ему нужно» значки четырёх частей брони и щита. Кладёт всю руду в печку и стоит. Набралось 8 слитков: идёт к верстаку, делает нагрудник и сразу надевает, возвращается к печке. Потом так же поножи, ботинки, шлем и щит. Пока он у верстака, печка плавит дальше.",
            with -> home2(
                skill(with, "добыча", "б1", "б2", "щит"),
                IronCheck.Oven.HIS,
                List.of(),
                thing2(Items.RAW_IRON, 25),
                thing2(Items.COAL, 4),
                thing2(Items.OAK_LOG, 8)
            )
        ),
        new Check.Entry(
            "Печка: твоя занята",
            "Ты в домике у входа. В доме стоит твоя печка, в ней жарится твоё мясо. У Бори 5 сырого железа, уголь и 8 булыжников. Когда Боря спросит, где поставить печку, ответь в колесе.",
            "Твою печку Боря не трогает: мясо и уголь в ней остаются. Делает свою печку и спрашивает, где поставить. Плавит в своей и делает железные меч и кирку.",
            with -> home2(
                skill(with, SWORD_AND_PICKAXE),
                IronCheck.Oven.YOUR_OCCUPIED,
                List.of(thing2(Items.OAK_LOG, 8)),
                thing2(Items.STONE_SWORD),
                thing2(Items.STONE_PICKAXE),
                thing2(Items.RAW_IRON, 5),
                thing2(Items.COAL, 1),
                thing2(Items.COBBLESTONE, 8)
            )
        ),
        new Check.Entry(
            "Железо: кинул без просьбы",
            "Ты в домике у входа, в руке 3 железных слитка. У Бори 2 сырого железа и уголь: на меч хватит, на кирку нет. Он кладёт руду в печку и стоит у неё. Пока он стоит у печки, кинь ему слитки (Ctrl+Q). Железо он ещё не просил.",
            "Подбирает слитки и благодарит с удивлением, своей фразой: он не просил. Железо после этого не просит. Доплавляет своё и делает железные меч и кирку. Наоборот: поставь сцену заново и не кидай. После меча он подойдёт и попросит железо сам; кинешь тогда: спасибо обычное, без удивления.",
            with -> youDatIntoHand(
                home2(
                    skill(with, SWORD_AND_PICKAXE),
                    IronCheck.Oven.HIS,
                    List.of(thing2(Items.OAK_LOG, 8)),
                    thing2(Items.STONE_SWORD),
                    thing2(Items.STONE_PICKAXE),
                    thing2(Items.RAW_IRON, 2),
                    thing2(Items.COAL, 1)
                ),
                thing2(Items.IRON_INGOT, 3)
            )
        ),
        new Check.Entry(
            "Печка: булыжник на печку, по частям",
            "Ты в домике у входа. В руке 3 булыжника, в соседней ячейке ещё 5. У Бори 5 сырого железа и уголь. Печки в доме нет, булыжника нет ни у Бори, ни в сундуке. Когда Боря попросит булыжник, смотри на него и кинь 3 штуки (Ctrl+Q). Дождись его фразы, возьми соседние 5 и кинь их.",
            "Подходит и просит булыжник на печку, один раз. Кинул 3: благодарит и говорит, что на печку ещё не хватает. Докинул 5: обычное спасибо, без «блоков» и без удивления. Делает печку, спрашивает, где поставить, плавит и делает железные меч и кирку.",
            with -> youDatIntoNext(
                youDatIntoHand(
                    home2(
                        skill(with, SWORD_AND_PICKAXE),
                        IronCheck.Oven.NO,
                        List.of(thing2(Items.OAK_LOG, 8)),
                        thing2(Items.STONE_SWORD),
                        thing2(Items.STONE_PICKAXE),
                        thing2(Items.RAW_IRON, 5),
                        thing2(Items.COAL, 1)
                    ),
                    thing2(Items.COBBLESTONE, 3)
                ),
                thing2(Items.COBBLESTONE, 5)
            )
        ),
        new Check.Entry(
            "Печка: ты забрал топливо, своего нет",
            "Ты в домике у входа. У Бори 5 сырого железа и одно бревно: это 4 доски, все уйдут в печку, своего топлива у него не останется. Дождись, когда он встанет у печки. Открой печку и забери доски из нижней ячейки. Подожди секунд 15, пока догорит. Когда Боря попросит вернуть, положи доски назад в печку или кинь ему.",
            "Забрал: Боря молчит, про запас не бурчит. Огонь погас: возмущается и просит вернуть топливо, ждёт 10 секунд. Вернул: радуется, без «спасибо», и плавит дальше. Потом уходит за деревом на палки. Наоборот: сцена «Печка: ты забрал топливо», там своё топливо у него есть, он бурчит и подкладывает.",
            with -> home2(
                skill(with, SWORD_AND_PICKAXE),
                IronCheck.Oven.HIS,
                List.of(),
                thing2(Items.STONE_SWORD),
                thing2(Items.STONE_PICKAXE),
                thing2(Items.RAW_IRON, 5),
                thing2(Items.OAK_LOG, 1)
            )
        ),
        new Check.Entry(
            "Железо: мало, но есть",
            "Ты в домике у входа, в руке 3 железных слитка. У Бори каменные меч и кирка и 3 слитка: на меч хватит, на кирку нет. Он делает железный меч и идёт к тебе просить. Послушай, что скажет, и кинь слитки (Ctrl+Q).",
            "Просит железо, хотя один слиток у него остался. Фраз «У меня железа ни куска» и «Железа у меня нет совсем» не говорит: железо у него есть. Кинул: спасибо без удивления и железная кирка. Наоборот: сцена «Железо: просит у тебя», там железа у него нет совсем, и эти две фразы звучать могут.",
            with -> youDatIntoHand(
                home2(
                    skill(with, SWORD_AND_PICKAXE),
                    IronCheck.Oven.HIS,
                    List.of(thing2(Items.OAK_LOG, 8)),
                    thing2(Items.STONE_SWORD),
                    thing2(Items.STONE_PICKAXE),
                    thing2(Items.IRON_INGOT, 3)
                ),
                thing2(Items.IRON_INGOT, 3)
            )
        ),
        new Check.Entry(
            "Руда: оставил себе",
            "Ты и Боря в глубокой пещере. Открыты «Добыча», железный меч и железная кирка. Боря умеет копать, у него каменные меч и кирка, 8 сырого железа и 3 угля, которые он добыл сам. Нажми R. Сразу за первой кнопкой будет «Отдай мне руду»: нажми её.",
            "Боря подходит и кидает тебе под ноги 3 сырого железа и 2 угля. Себе оставляет 5 железа и 1 уголь: на железные меч и кирку. Говорит одно слово («Держи!» или похоже) и следом фразу, что железо оставил себе.",
            with -> PickaxeCheck.inDeeper(with, b -> {
                PickaxeCheck.can(true);
                skill(with, SWORD_AND_PICKAXE);
                PickaxeCheck.sack(b, 0, 10.0);
                b.stockIron().reset();
                b.stow(thing2(Items.STONE_SWORD));
                b.stow(thing2(Items.STONE_PICKAXE));
                b.stow(thing2(Items.RAW_IRON, 8));
                b.stow(thing2(Items.COAL, 3));
                b.pickaxe().mines(Items.RAW_IRON, 8);
                b.pickaxe().mines(Items.COAL, 3);
            })
        ),
        new Check.Entry(
            "Печка: ставь где хочешь",
            "Ты в домике у входа. У Бори 5 сырого железа, уголь и 8 булыжников. Печки в доме нет. Когда Боря спросит, где поставить печку, выбери в колесе «Ставь где хочешь».",
            "Делает печку и спрашивает, где поставить. На «Ставь где хочешь» отвечает своей фразой и ставит печку у своей кровати. Поставил: говорит фразу про печку, глядя на тебя. Потом плавит. Наоборот: в сцене «Железо: из сундука» выбери «Сейчас покажу» и щёлкни правой кнопкой по блоку: ответ другой, печка встаёт там, где показал.",
            with -> home2(
                skill(with, SWORD_AND_PICKAXE),
                IronCheck.Oven.NO,
                List.of(thing2(Items.OAK_LOG, 8)),
                thing2(Items.STONE_SWORD),
                thing2(Items.STONE_PICKAXE),
                thing2(Items.RAW_IRON, 5),
                thing2(Items.COAL, 1),
                thing2(Items.COBBLESTONE, 8)
            )
        ),
        new Check.Entry(
            "Печка: ты забрал руду и вернул",
            "Ты в домике у входа. У Бори 5 сырого железа и уголь, в доме стоит его печка. Дождись, когда в печке появится первый слиток. Открой печку и забери из верхней ячейки сырое железо, слитки не трогай. Когда Боря попросит вернуть, положи руду назад в печку или кинь ему.",
            "Забрал руду: Боря возмущается и просит вернуть руду, фраза не та, что про слитки. Вернул: радуется, без «спасибо», кладёт руду в печку и плавит дальше. Не обижается.",
            with -> home2(
                skill(with, SWORD_AND_PICKAXE),
                IronCheck.Oven.HIS,
                List.of(thing2(Items.OAK_LOG, 8)),
                thing2(Items.STONE_SWORD),
                thing2(Items.STONE_PICKAXE),
                thing2(Items.RAW_IRON, 5),
                thing2(Items.COAL, 1)
            )
        ),
        new Check.Entry(
            "Печка: не вернул, «Добудь дерева»",
            "Ты в домике у входа. У Бори 5 сырого железа и уголь, в доме стоит его печка. Дождись, когда он встанет у печки. Открой печку, забери слитки или руду и не возвращай. Когда в чате появится сообщение, нажми в колесе «Добудь дерева».",
            "Боря просит вернуть и ждёт 10 секунд. Потом забранное пропадает у тебя, в чате «Не надо вести себя как мудак.», Боря дуется. На «Добудь дерева» отказывает своей фразой про дерево. После отказа кнопки серые, «Боря злится».",
            with -> home2(
                skill(with, SWORD_AND_PICKAXE),
                IronCheck.Oven.HIS,
                List.of(thing2(Items.OAK_LOG, 8)),
                thing2(Items.STONE_SWORD),
                thing2(Items.STONE_PICKAXE),
                thing2(Items.RAW_IRON, 5),
                thing2(Items.COAL, 1)
            )
        ),
        new Check.Entry(
            "Печка: не вернул, «Найди еды»",
            "Ты в домике у входа. У Бори 5 сырого железа и уголь, в доме стоит его печка. Дождись, когда он встанет у печки. Открой печку, забери слитки или руду и не возвращай. Когда в чате появится сообщение, нажми в колесе «Найди еды».",
            "Боря просит вернуть и ждёт 10 секунд. Потом забранное пропадает у тебя, в чате «Не надо вести себя как мудак.», Боря дуется. На «Найди еды» отказывает своей фразой про еду. После отказа кнопки серые, «Боря злится».",
            with -> home2(
                skill(with, SWORD_AND_PICKAXE),
                IronCheck.Oven.HIS,
                List.of(thing2(Items.OAK_LOG, 8)),
                thing2(Items.STONE_SWORD),
                thing2(Items.STONE_PICKAXE),
                thing2(Items.RAW_IRON, 5),
                thing2(Items.COAL, 1)
            )
        )
    );

    private IronCheck() {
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
                McFriend.LOGGER.warn("ПРОВЕРКА | железо: навыки не вернул", e);
            }

            int x = HOME.getX();
            int z = HOME.getZ();
            int y = TreeCheck.terrain(world3, x, z);

            for (BlockPos p : BlockPos.betweenClosed(x - 3 - 10, y - 3, z - 3 - 10, x + 3 + 10, y + 6, z + 3 + 10)) {
                if (world3.getBlockState(p).is(Blocks.FURNACE)) {
                    Clearable.tryClear(world3.getBlockEntity(p));
                    world3.setBlock(p, Blocks.AIR.defaultBlockState(), 2);
                }
            }

            for (ItemEntity e : world3.getEntitiesOfClass(ItemEntity.class, new AABB(x - 3 - 12, y - 6, z - 3 - 12, x + 3 + 12, y + 12, z + 3 + 12))) {
                e.discard();
            }
        }
    }

    private static Path fileSkill(ServerLevel world3) {
        return world3.getServer().getWorldPath(LevelResource.ROOT).resolve("железо-навыки.txt");
    }

    private static Check.Scene skill(Check.Scene with, String... id) {
        List<String> opened = new ArrayList<>();
        List<String> need2 = List.of(id);

        for (String[] enabledFlag : ALL) {
            boolean need = need2.contains(enabledFlag[1]);
            if (need && !OpenSkills.opens(enabledFlag[0], enabledFlag[1])) {
                OpenSkills.againKey(enabledFlag[0], enabledFlag[1]);
                opened.add(enabledFlag[0] + " " + enabledFlag[1]);
            } else if (!need && OpenSkills.opens(enabledFlag[0], enabledFlag[1])) {
                OpenSkills.againKey(enabledFlag[0], enabledFlag[1]);
            }
        }

        try {
            Files.write(fileSkill(with.world3), opened);
        } catch (IOException e) {
            McFriend.LOGGER.warn("ПРОВЕРКА | железо: список навыков не записал", e);
        }

        return with;
    }

    static BlockPos furnace(ServerLevel world3) {
        return new BlockPos(HOME.getX() + 2, TreeCheck.terrain(world3, HOME.getX(), HOME.getZ()), HOME.getZ());
    }

    private static void inventory(BoryaEntity b, ItemStack... thing) {
        b.bag().clearContent();
        b.bag().setItem(35, new ItemStack(Items.DIRT, 64));
        b.bag().setItem(36, new ItemStack(Items.DIRT, 64));

        for (ItemStack s : thing) {
            ItemStack remainder = b.stow(s);
            if (!remainder.isEmpty()) {
                McFriend.LOGGER.warn("ПРОВЕРКА | железо: в инвентарь не влезло {}", remainder);
            }
        }

        b.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);

        for (EquipmentSlot place3 : new EquipmentSlot[]{EquipmentSlot.OFFHAND, EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET}) {
            b.setItemSlot(place3, ItemStack.EMPTY);
        }

        b.flip("ходить за мной", false);
    }

    private static Check.Scene home2(Check.Scene with, IronCheck.Oven furnace2, List<ItemStack> inChest, ItemStack... thing) {
        ServerLevel world3 = with.world3;
        int x = HOME.getX();
        int z = HOME.getZ();
        int y = TreeCheck.terrain(world3, x, z);
        BlockPos chest = new BlockPos(x + 2, y, z - 2);
        BlockPos furnacePosition = furnace(world3);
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
            if (furnace2 != IronCheck.Oven.NO) {
                world3.setBlock(furnacePosition, (BlockState)Blocks.FURNACE.defaultBlockState().setValue(AbstractFurnaceBlock.FACING, Direction.WEST), 2);
            }
        } finally {
            Placed.placesEnded();
        }

        if (furnace2 == IronCheck.Oven.YOUR_OCCUPIED && world3.getBlockEntity(furnacePosition) instanceof AbstractFurnaceBlockEntity your2) {
            your2.setItem(0, new ItemStack(Items.BEEF, 16));
            your2.setItem(1, new ItemStack(Items.COAL, 4));
        }

        Container boxN = net.donila.friend.box.Box.at(world3, chest);
        if (boxN != null) {
            for (int i = 0; i < inChest.size(); i++) {
                boxN.setItem(i, inChest.get(i).copy());
            }
        }

        with.onPrepPlace(new BlockPos(x - 1, y, z + 1), -135.0F);
        BlockPos bedBorya = new BlockPos(x - 2, y, z - 2);
        return with.then(b -> {
            inventory(b, thing);
            b.teleportTo(x + 0.5, y, z + 0.5);
            b.bed().assigned2(b, bedBorya);
            b.stockIron().reset();
            if (furnace2 == IronCheck.Oven.HIS) {
                b.stockIron().assignedFurnace(furnacePosition);
            }
        });
    }

    private static ItemStack thing2(Item what) {
        return new ItemStack(what);
    }

    private static ItemStack thing2(Item what, int howMany) {
        return new ItemStack(what, howMany);
    }

    private static Check.Scene youDatIntoHand(Check.Scene with, ItemStack what) {
        return with.acrossPrep(1, b -> with.you.getInventory().setItem(with.you.getInventory().selected, what.copy()));
    }

    private static Check.Scene youDatIntoNext(Check.Scene with, ItemStack what) {
        return with.acrossPrep(1, b -> with.you.getInventory().setItem((with.you.getInventory().selected + 1) % 9, what.copy()));
    }

    private enum Oven {
        NO,
        HIS,
        YOUR_OCCUPIED;
    }
}
