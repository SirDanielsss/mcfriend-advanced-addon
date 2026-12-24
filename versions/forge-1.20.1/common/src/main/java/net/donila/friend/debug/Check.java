package net.donila.friend.debug;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Set;
import java.util.function.Consumer;
import java.util.function.Predicate;
import java.util.stream.Stream;
import net.donila.friend.platform.Platform;
import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.entity.ModEntities;
import net.donila.friend.entity.Appearance;
import net.donila.friend.home.HomeGuess;
import net.donila.friend.home.HomeMemory;
import net.donila.friend.home.Placed;
import net.donila.friend.skills.BoryaProgress;
import net.donila.friend.task.WalledIn;
import net.donila.friend.task.Departure;
import net.donila.friend.wood.Chops;
import net.donila.friend.wood.Trees;



import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.features.TreeFeatures;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundGameEventPacket;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.players.PlayerList;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Husk;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.levelgen.Heightmap.Types;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.storage.LevelResource;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public final class Check {
    public static final long GRAIN = 20261031L;
    public static final String WORLD = "Проверка";
    public static final String WORLD_LEAVE = "borya-uhod-proverka";
    public static final String WORLD_LEAVE_NAME = "Боря: проверка ухода";
    private static final BlockPos ONE = new BlockPos(4590, 66, -3095);
    static final BlockPos NEARBY = new BlockPos(4678, 67, -3021);
    static final BlockPos NEARBY_NEIGHBOR = new BlockPos(4665, 64, -3019);
    private static final BlockPos IN_FAR = new BlockPos(4655, 66, -3060);
    public static final List<Check.Entry> TREE = List.of(
        new Check.Entry(
            "Одно дерево на всю округу",
            "Руби это дерево руками, не торопись.",
            "Боря один раз говорит, что деревьев нет, и стоит рядом. Брёвен не обещает. Дорубишь: молчит.",
            with -> with.tree(ONE).gettingUp(ONE)
        ),
        new Check.Entry(
            "Рядом есть другое дерево",
            "Руби это дерево руками. Потом 30 секунд не руби.",
            "Боря говорит одну фразу и рубит соседнее. Перестанешь рубить: отдаст брёвна.",
            with -> with.tree(NEARBY).tree(NEARBY_NEIGHBOR).gettingUp(NEARBY)
        ),
        new Check.Entry(
            "Другое дерево вдали",
            "Руби это дерево руками. Потом 30 секунд не руби.",
            "Боря говорит «вон там деревья», уходит туда, рубит и приносит брёвна.",
            with -> with.tree(IN_FAR).tree(NEARBY_NEIGHBOR).gettingUp(IN_FAR)
        ),
        new Check.Entry(
            "Ты убежал",
            "Сруби одно бревно. Когда Боря скажет про деревья, беги прочь дальше 100 блоков и не оглядывайся.",
            "Он всё равно срубит дерево. Потом незаметно окажется поближе, скажет, что ты убежал, и отдаст брёвна.",
            with -> with.tree(IN_FAR).tree(NEARBY_NEIGHBOR).gettingUp(IN_FAR)
        ),
        new Check.Entry(
            "Кнопка нажата, ты рубишь",
            "«Иди за мной» уже нажата. Руби это дерево руками. Потом 30 секунд не руби.",
            "Боря помогает и рубит соседнее. Перестанешь рубить: отдаст брёвна и снова пойдёт за тобой.",
            with -> with.tree(NEARBY).tree(NEARBY_NEIGHBOR).gettingUp(NEARBY).behindByYou()
        ),
        new Check.Entry(
            "Кнопка нажата, ты ушёл, он успел",
            "«Иди за мной» уже нажата. Руби это дерево. Когда Боря срубит пару брёвен, уйди дальше 40 блоков.",
            "Он сразу бросает рубить, догоняет, отдаёт, что успел, со своей фразой и идёт за тобой.",
            with -> with.tree(NEARBY).tree(NEARBY_NEIGHBOR).gettingUp(NEARBY).behindByYou()
        ),
        new Check.Entry(
            "Кнопка нажата, ты ушёл, он не успел",
            "«Иди за мной» уже нажата. Сруби одно бревно. Когда Боря скажет про деревья, сразу уйди дальше 40 блоков.",
            "Он разворачивается, догоняет, говорит, что ничего не успел, и идёт за тобой.",
            with -> with.tree(IN_FAR).tree(NEARBY_NEIGHBOR).gettingUp(IN_FAR).behindByYou()
        )
    );
    private static final BlockPos FLOOR = new BlockPos(4605, 65, -3095);
    private static final BlockPos PIT = new BlockPos(4597, 66, -3104);
    private static final BlockPos CAVE = new BlockPos(4373, 58, -3113);
    public static final List<Check.Entry> WALLED = List.of(
        new Check.Entry(
            "Ты замуровал Борю",
            "Боря в земляной коробке и ждёт. Кликни правой кнопкой: земля встанет в дырку. Потом обойди коробку и встань с другой стороны.",
            "Он возмущается и 10 секунд смотрит на тебя, хоть сквозь стену. За эти 10 секунд открой колесо: просьбы серые, «Боря замурован». Не откроешь: скажет обидное, повернётся к блоку, сломает его, выйдет и отойдёт на 5 блоков. Минуту злится.",
            with -> with.box(FLOOR)
        ),
        new Check.Entry(
            "Замуровал и открыл",
            "Кликни правой кнопкой: земля встанет в дырку. Через пару секунд сломай этот блок.",
            "Он возмущается. Ты открыл: ломать не стал, вышел и отошёл на 5 блоков. Не злится.",
            with -> with.box(FLOOR)
        ),
        new Check.Entry(
            "Закрыл яму сверху",
            "Боря на дне ямы и ждёт. Кликни правой кнопкой: земля закроет яму сверху. Стой рядом.",
            "Он возмущается и 10 секунд смотрит на тебя, сквозь землю. Просьбы серые. Не откроешь: скажет обидное, сломает крышу, выкопается лопатой и отойдёт на 5 блоков. Минуту злится.",
            with -> with.pit(PIT)
        ),
        new Check.Entry(
            "Закрыл яму и снял крышу",
            "Кликни правой кнопкой: земля закроет яму сверху. Через пару секунд сломай этот блок.",
            "Он возмущается. Ты снял крышу: обидного не говорит, сам выкапывается лопатой и отходит на 5 блоков. Не злится.",
            with -> with.pit(PIT)
        )
    );
    private static final BlockPos HOME = new BlockPos(4625, 0, -3095);
    private static final BlockPos FLOOR_ZOMBIE = new BlockPos(4650, 0, -3100);
    public static final List<Check.Entry> AXE_AND_DREAM = List.of(
        new Check.Entry(
            "Просишь дерево, топора нет",
            "У Бори топора нет, у тебя в руке есть. Попроси в колесе дерево. Когда попросит топор, брось ему (Q).",
            "«Уже бегу» не говорит, сразу просит топор. Бросил: «Поймал! Иду рубить.» и пошёл.",
            with -> with.tree(NEARBY).tree(NEARBY_NEIGHBOR).gettingUp(NEARBY).inHand(Items.STONE_AXE)
        ),
        new Check.Entry(
            "Ты лёг первым",
            "Ночь, домик, две кровати. Боря ждёт. Кликни правой кнопкой: ляжешь в кровать перед тобой.",
            "Он ложится и говорит одну фразу, «Пойду спать» не говорит. Ночь пролетит. Встал: через 5–10 секунд одна утренняя фраза.",
            with -> with.home(HOME).bed().nights().waitABitMe()
        ),
        new Check.Entry(
            "Он лёг первым",
            "Ночь, домик, две кровати. Подожди, пока Боря ляжет. Потом кликни правой кнопкой: ляжешь в кровать перед тобой.",
            "Он говорит «Пойду спать» и ложится. Ты лёг: больше ничего не говорит. Встал: через 5–10 секунд одна утренняя фраза.",
            with -> with.home(HOME).bed().nights()
        ),
        new Check.Entry(
            "Брёвна, а ты в шахте",
            "Дома нет, дерево рядом, пещера перед тобой, на запад. Попроси в колесе дерево. Когда он пойдёт рубить, спустись в пещеру шагов на 32, до высоты 43 или ниже, и подожди внизу, пока не срубит: минуту или две. Потом вернись наверх.",
            "В чат: «Брёвна отдаст, когда вылезешь». Он рубит, а с брёвнами вниз не идёт. Вернулся наверх: подходит, одна фраза про брёвна, отдаёт. Про шахту молчит.",
            with -> with.treeOnPrepGround(4382, -3106).onPrepPlace(CAVE, 90.0F)
        ),
        new Check.Entry(
            "Бьёшь кадавра у Бори за спиной",
            "В руке меч. Перед тобой кадавр, он стоит и молчит. Дальше Боря, стоит к вам спиной. Ударь кадавра.",
            "Пока не ударишь, Боря стоит спиной. Ударил: сразу оборачивается на крик.",
            with -> with.zombieBehindBackN(FLOOR_ZOMBIE.getX(), FLOOR_ZOMBIE.getZ())
        ),
        new Check.Entry(
            "Строишь рядом с Борей",
            "В руке земля, Боря стоит перед тобой. Поставь блок рядом с ним, потом ещё и ещё. Потом прицелься в клетку, где он стоит, и кликни правой.",
            "Блок рядом с ним: глядит на него и молча пятится лицом к нему, в присяде. Пятился 3–5 раз: уходит на 8 блоков. Целишься в него: блок не встаёт, он пятится от тебя, и можно ставить. Старых блоков не боится.",
            with -> with.buildingNearby(FLOOR_ZOMBIE.getX(), FLOOR_ZOMBIE.getZ())
        ),
        new Check.Entry(
            "Бегай и строй рядом с Борей",
            "В руке земля, Боря стоит в 5 блоках. Побегай вокруг него, ближе 10 блоков, потом постой. Потом поставь 3 блока подряд, не вплотную к нему, и подожди.",
            "Бегаешь: смотрит на тебя, 8–15 секунд, потом надоедает. Встал: через 2 секунды отводит глаза. Блок: глядит на него. 3 блока: садится в присяд и смотрит. 4 секунды без блоков: встаёт.",
            with -> with.runNearby(FLOOR_ZOMBIE.getX(), FLOOR_ZOMBIE.getZ())
        )
    );
    private static final BlockPos ISLAND = new BlockPos(4700, 0, -3150);
    private static final BlockPos FENCE = new BlockPos(4630, 0, -3070);
    private static final BlockPos MOVE = new BlockPos(4620, 0, -3080);
    private static final BlockPos CANOPY = new BlockPos(4640, 0, -3090);
    private static final BlockPos LAKE = new BlockPos(4600, 0, -3150);
    public static final List<Check.Entry> WATER_AND_LOG = List.of(
        new Check.Entry(
            "Ты плывёшь, он за тобой",
            "Ты и Боря на берегу большой воды, «Иди за мной» уже нажата. Плыви на середину и плавай на месте минуту. Потом нырни на дно и всплыви. Потом вылези на другом берегу.",
            "Помнётся у края, скажет про воду и поплывёт к тебе. Подплыл: стоит на воде рядом и глядит на тебя. Кнопка выключится сама через 30 секунд, а он тебя не бросит. Не тонет. Нырнул: он наверху, не ныряет. Вылез: вылезает и подходит.",
            with -> with.byLake(LAKE.getX(), LAKE.getZ()).behindByYou()
        ),
        new Check.Entry(
            "Брёвна: ты на острове за водой",
            "Ты на острове, вокруг вода. Боря на том берегу, дерево за ним. Попроси в колесе дерево. Жди на острове. Когда он вылезет и встанет договорить про воду, шагни от него на 1–2 блока.",
            "Несёт брёвна вплавь. Вылез, договорил, подошёл к тебе и отдал с обычной фразой. Про высоту и «не подойти» ни слова.",
            with -> with.onPrepIsland(ISLAND.getX(), ISLAND.getZ()).withAxe()
        ),
        new Check.Entry(
            "Брёвна: ты за забором",
            "Вокруг тебя забор, Боря снаружи. Попроси в колесе дерево и стой.",
            "Приносит, встаёт у забора и через секунду бросает. Фраза без слов про высоту: «Держи, бросаю отсюда!», «Кидаю! Не урони.», «Отсюда докину. Держи!» или «Ловишь? Бросаю!». Посмотри, долетают ли брёвна: бросок низкий, на стенде упирался в забор.",
            with -> with.behindFence(FENCE.getX(), FENCE.getZ()).withAxe()
        ),
        new Check.Entry(
            "Брёвна: ты ходишь",
            "Попроси в колесе дерево. Когда он понесёт брёвна и будет в 5 блоках от тебя, иди от него шагом 3 секунды и встань.",
            "Идёт за тобой и не бросает издали. Встал: подходит и отдаёт с обычной фразой. Про высоту и «не подойти» ни слова.",
            with -> with.grove(MOVE.getX() - 14, MOVE.getZ()).runNearby(MOVE.getX(), MOVE.getZ()).withAxe()
        ),
        new Check.Entry(
            "Строишь над ним",
            "Идёт дождь, Боря под навесом, в руке земля. 1. Подойди и поставь блоки в пустые клетки навеса вокруг него, над его головой. 2. Потом поставь блок рядом с ним на землю, на уровне его ног.",
            "На 1: стоит под навесом, не пятится и под дождь не выходит. На 2: глядит на блок и пятится.",
            with -> with.underCanopy(CANOPY.getX(), CANOPY.getZ())
        )
    );
    public static final List<Check.Entry> BRAWL = FightCheck.ITEM;
    static final List<Check.Entry> OWN = BRAWL;
    private static final List<Check.InCircle> NOW_FIRST = Stream.of(
            inCircle("ИД", HomeIdCheck.ITEM, Set.of(1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12, 13, 14, 15, 16, 17, 18, 19, 20, 21, 22, 23, 24, 25, 26)),
            inCircle("ДВ", TreeCheck.ITEM, Set.of(1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12, 13, 14)),
            inCircle("КВ", StoneCheck.ITEM, Set.of(3, 6)),
            inCircle("МВ", ThoughtCheck.ITEM, Set.of()),
            inCircle("ЛЖ", LyingCheck.ITEM, Set.of()),
            inCircle("ЖВ", IronCheck.ITEM, Set.of())
        )
        .flatMap(Collection::stream)
        .toList();
    private static final List<Check.InCircle> NOW_DEPARTURE = inCircle("7", BetaCheck.DEPARTURE, Set.of(1, 2, 3, 4, 5, 6, 7));
    private static final List<Check.InCircle> NOW = Stream.of(
            insert(SecondCheck.NOW, NOW_FIRST, "П9").stream(),
            inCircle("РЩ", GroveCheck.ITEM, Set.of(1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12, 13, 14, 15, 16, 17, 18, 19, 20)).stream(),
            Stream.of(inCircle("ЗМ", BetaCheck21.ZM, Set.of()), inCircle("МЧ", BetaCheck21.MCH, Set.of()), inCircle("НЕ", BetaCheck21.NOT, Set.of()))
                .flatMap(Collection::stream)
        )
        .flatMap(s -> (Stream<Check.InCircle>)s)
        .toList();
    private static final List<Check.Awaits> WAIT = new ArrayList<>();
    private static BoryaEntity boryaScene;
    private static boolean waitConnected;
    public static final List<Check.Entry> ITEM = Stream.of(
            OWN,
            WalkCheck.ITEM,
            HungerCheck.ITEM,
            BuildCheck.ITEM,
            FightCheck.AFTER,
            FightCheck.LINE_SPOKEN,
            HungerCheck.AFTER,
            HungerCheck.LINE_SPOKEN,
            ListCheck.ITEM,
            FightCheck.BEHIND_BACK_N,
            FightCheck.HELP,
            SecondCheck.ITEM,
            HungerCheck.ENTRY_49_50,
            VillageCheck.ITEM,
            HungerCheck.ENTRY_52,
            HungerCheck.ENTRY_22,
            HungerCheck.ENTRY_23,
            FightCheck.FIRE,
            FightCheck.STRENGTH,
            FightCheck.CROWD,
            GiftsCheck.ITEM,
            FoodCheck.ITEM,
            TrashGiftCheck.ITEM,
            FightCheck.BETA_16,
            BetaCheck.ITEM,
            InventoryCheck.ITEM,
            FightCheck.BETA_2,
            FightCheck.BETA_2_TROUBLE,
            HomeIdCheck.ITEM,
            TreeCheck.ITEM,
            GroveCheck.ITEM,
            StoneCheck.ITEM,
            ThoughtCheck.ITEM,
            LyingCheck.ITEM,
            BetaCheck21.ZM,
            BetaCheck21.MCH,
            BetaCheck21.NOT,
            IronCheck.ITEM
        )
        .flatMap(Collection::stream)
        .toList();
    static final Set<String> REQUEST_WORD = Set.of("Драка: просит меч", "Драка: меч", "Не просит через стену", "Шахта: тоннель, просит меч");
    private static final List<String> CIRCLE_TO = oldCircle();

    private Check() {
    }

    private static List<Check.InCircle> inCircle(String entry, List<Check.Entry> scenes, Set<Integer> checked) {
        List<Check.InCircle> all = new ArrayList<>();

        for (int i = 0; i < scenes.size(); i++) {
            if (!checked.contains(i + 1)) {
                all.add(new Check.InCircle(entry + "." + (i + 1), scenes.get(i).name()));
            }
        }

        return List.copyOf(all);
    }

    public static List<Check.InCircle> circle() {
        return NOW.stream().filter(in -> ITEM.stream().anyMatch(x -> x.name().equals(in.scene()))).toList();
    }

    private static List<Check.InCircle> insert(List<Check.InCircle> second, List<Check.InCircle> first, String after) {
        for (int i = 0; i < second.size(); i++) {
            if (second.get(i).entry().equals(after)) {
                List<Check.InCircle> all = new ArrayList<>(second.subList(0, i + 1));
                all.addAll(first);
                all.addAll(second.subList(i + 1, second.size()));
                return List.copyOf(all);
            }
        }

        return Stream.concat(first.stream(), second.stream()).toList();
    }

    static void wait2(Predicate<BoryaEntity> whenName, Consumer<BoryaEntity> what) {
        WAIT.add(new Check.Awaits(whenName, what));
    }

    static void acrossPrep(int tick2, Consumer<BoryaEntity> what) {
        long[] in = new long[]{-1L};
        wait2(who2 -> {
            long now2 = who2.level().getGameTime();
            if (in[0] < 0L) {
                in[0] = now2 + tick2;
            }

            return now2 >= in[0];
        }, what);
    }

    private static void tickWait(MinecraftServer server) {
        if (!WAIT.isEmpty() && boryaScene != null && !boryaScene.isRemoved()) {
            for (Check.Awaits wait2 : List.copyOf(WAIT)) {
                if (wait2.whenName().test(boryaScene)) {
                    WAIT.remove(wait2);
                    wait2.what().accept(boryaScene);
                }
            }
        }
    }

    public static BoryaEntity setDown2(ServerLevel world3, ServerPlayer you, Check.Entry entry) {
        Check.Scene scene = new Check.Scene(world3, you);
        MinecraftServer server = world3.getServer();
        WAIT.clear();
        boryaScene = null;
        ListCheck.returnName();
        if (!waitConnected) {
            waitConnected = true;
            Platform.get().events().serverTickEnd(Check::tickWait);
            Platform.get().events().serverStopping(leftPlace -> ListCheck.returnName());
        }

        server.overworld().setDayTime(97000L);
        BoryaProgress.clockShift(server.overworld());
        server.overworld().setWeatherParameters(24000, 0, false, false);
        server.overworld().setRainLevel(0.0F);
        server.overworld().setThunderLevel(0.0F);
        world3.setRainLevel(0.0F);
        world3.setThunderLevel(0.0F);
        weatherYouDat(server, false);
        you.setGameMode(GameType.SURVIVAL);
        you.getInventory().clearContent();
        you.setHealth(you.getMaxHealth());
        you.getFoodData().setFoodLevel(20);
        Chops.forgets(you.getUUID());
        HungerCheck.withoutPond(world3);
        HomeIdCheck.withoutTrack(world3);
        TreeCheck.withoutTrack(world3);
        GroveCheck.withoutTrack(world3);
        StoneCheck.withoutTrack(world3);
        IronCheck.withoutTrack(world3);
        entry.places().accept(scene);
        AABB around = you.getBoundingBox().inflate(128.0);

        for (Monster angry : world3.getEntitiesOfClass(Monster.class, around)) {
            angry.discard();
        }

        for (ItemEntity thing2 : world3.getEntitiesOfClass(ItemEntity.class, around)) {
            thing2.discard();
        }

        BoryaEntity borya = scene.newBorya();
        boryaScene = borya;
        if (borya != null && !REQUEST_WORD.contains(entry.name())) {
            borya.gear().alreadyAsked();
        }

        if (borya != null) {
            borya.mine().self().lot(borya, false);
            borya.mine().self().lotNights(borya, false);
        }

        McFriend.LOGGER
            .info(
                "ПРОВЕРКА | поставил «{}», ты {}, Боря {}",
                new Object[]{entry.name(), you.blockPosition().toShortString(), borya == null ? "не появился" : borya.blockPosition().toShortString()}
            );
        return borya;
    }

    public static void weatherYouDat(MinecraftServer server, boolean rain) {
        PlayerList all = server.getPlayerList();
        all.broadcastAll(new ClientboundGameEventPacket(rain ? ClientboundGameEventPacket.START_RAINING : ClientboundGameEventPacket.STOP_RAINING, 0.0F));
        all.broadcastAll(new ClientboundGameEventPacket(ClientboundGameEventPacket.RAIN_LEVEL_CHANGE, rain ? 1.0F : 0.0F));
        all.broadcastAll(new ClientboundGameEventPacket(ClientboundGameEventPacket.THUNDER_LEVEL_CHANGE, 0.0F));
    }

    public static void key(MinecraftServer server, boolean far2) {
        ServerPlayer you = (ServerPlayer)server.getPlayerList().getPlayers().stream().findFirst().orElse(null);
        if (you != null) {
            ServerLevel world3 = server.overworld();
            if (world3.getSeed() != 20261031L) {
                you.displayClientMessage(Component.literal("Это не мир проверки. Выйди в главное меню и нажми клавишу там.").withStyle(ChatFormatting.YELLOW), false);
            } else {
                boolean trash = trash(server);
                if (trash) {
                }

                if (!trash && Departure.leave2(world3)) {
                    you.displayClientMessage(Component.literal("Боря ушёл из этого мира навсегда: сцены его тут больше не ставят.").withStyle(ChatFormatting.YELLOW), false);
                } else {
                    List<Check.Entry> scenes = trash ? BetaCheck.DEPARTURE : ITEM;
                    List<Check.InCircle> circle = (trash ? NOW_DEPARTURE : NOW)
                        .stream()
                        .filter(inX -> scenes.stream().anyMatch(x -> x.name().equals(inX.scene())))
                        .toList();
                    if (circle.isEmpty()) {
                        you.displayClientMessage(Component.literal("Проверять клавишей пока нечего: в тест-листе нет сцен для неё.").withStyle(ChatFormatting.YELLOW), false);
                    } else {
                        Path file = server.getWorldPath(LevelResource.ROOT).resolve("проверка.txt");
                        int number = place3(circle, readIt(file));
                        if (far2) {
                            number = (number + 1) % circle.size();
                        }

                        written2(file, circle, number);
                        Check.InCircle in = circle.get(number);
                        Check.Entry entry = scenes.stream().filter(x -> x.name().equals(in.scene())).findFirst().orElseThrow();
                        if (trash) {
                            Departure.forgetsForCheck(world3);
                        }

                        setDown2(world3, you, entry);
                        you.displayClientMessage(
                            Component.literal("Пункт " + in.entry() + ": " + entry.name() + " (" + (number + 1) + " из " + circle.size() + ")")
                                .withStyle(ChatFormatting.GOLD),
                            false
                        );
                        you.displayClientMessage(Component.literal("Сделай: " + entry.withDoes()), false);
                        you.displayClientMessage(Component.literal("Должно быть: " + entry.must()), false);
                        you.displayClientMessage(Component.literal("Клавиша: ещё раз. Shift и клавиша: следующая.").withStyle(ChatFormatting.GRAY), false);
                    }
                }
            }
        }
    }

    public static boolean trash(MinecraftServer server) {
        Path folder = server.getWorldPath(LevelResource.ROOT).toAbsolutePath().normalize().getFileName();
        return folder != null && "borya-uhod-proverka".equals(folder.toString());
    }

    private static List<String> oldCircle() {
        List<String> toward = new ArrayList<>();

        for (int i = 35; i <= 39; i++) {
            toward.add("Ш" + i);
        }

        for (int i = 1; i <= 9; i++) {
            toward.add("П" + i);
        }

        for (String p : "3.1 3.2 4.1 5.1 5.2 6.1 8.1 8.2 8.3 8.4 8.5 9.1 9.2 9.3 9.4 10.1 10.2 10.3 10.4 11.1 11.2 11.3 11.4 14.1 16.1".split(" ")) {
            toward.add(p);
        }

        for (int i = 1; i <= 34; i++) {
            toward.add("Ш" + i);
        }

        return List.copyOf(toward);
    }

    public static int place3(List<Check.InCircle> circle, List<String> file) {
        String scene = null;
        String entry = null;
        List<String> orderly = List.of();
        if (file.size() == 1 && file.get(0).trim().matches("\\d+")) {
            int n = Integer.parseInt(file.get(0).trim());
            String was = n >= 0 && n < CIRCLE_TO.size() ? CIRCLE_TO.get(n) : "?";

            for (int i = 0; !NOW_FIRST.isEmpty() && i < circle.size(); i++) {
                if (circle.get(i).scene().equals(NOW_FIRST.get(0).scene())) {
                    McFriend.LOGGER.info("ПРОВЕРКА | старое место {} (было {}) — с первой сцены первого чата: {}", new Object[]{n, was, circle.get(i).entry()});
                    return i;
                }
            }

            return 0;
        } else {
            for (String with : file) {
                if (with.startsWith("сцена: ")) {
                    scene = with.substring(7).trim();
                } else if (with.startsWith("пункт: ")) {
                    entry = with.substring(7).trim();
                } else if (with.startsWith("круг: ")) {
                    orderly = List.of(with.substring(6).trim().split(";"));
                }
            }

            for (int i = 0; scene != null && i < circle.size(); i++) {
                if (circle.get(i).scene().equals(scene)) {
                    return i;
                }
            }

            int fromWhere = entry == null ? -1 : orderly.indexOf(entry);

            for (int step2 = 0; fromWhere >= 0 && step2 < orderly.size(); step2++) {
                String p = orderly.get((fromWhere + step2) % orderly.size());

                for (int i = 0; i < circle.size(); i++) {
                    if (circle.get(i).entry().equals(p)) {
                        return i;
                    }
                }
            }

            return 0;
        }
    }

    private static List<String> readIt(Path file) {
        try {
            return Files.exists(file) ? Files.readAllLines(file, StandardCharsets.UTF_8) : List.of();
        } catch (IOException trouble) {
            return List.of();
        }
    }

    private static void written2(Path file, List<Check.InCircle> circle, int number) {
        StringBuilder orderly = new StringBuilder();

        for (Check.InCircle in : circle) {
            orderly.append(orderly.length() == 0 ? "" : ";").append(in.entry());
        }

        try {
            Files.writeString(
                file, "сцена: " + circle.get(number).scene() + "\nпункт: " + circle.get(number).entry() + "\nкруг: " + orderly + "\n", StandardCharsets.UTF_8
            );
        } catch (IOException trouble) {
            McFriend.LOGGER.warn("ПРОВЕРКА | не записал место в круге: {}", trouble.toString());
        }
    }

    public record InCircle(String entry, String scene) {
    }

    private record Awaits(Predicate<BoryaEntity> whenName, Consumer<BoryaEntity> what) {
    }

    public record Entry(String name, String withDoes, String must, Consumer<Check.Scene> places) {
    }

    public static final class Scene {
        public final ServerLevel world3;
        public final ServerPlayer you;
        private BoryaEntity borya;
        private boolean behindByYou;
        private BlockPos boryaIn;
        private boolean hold;
        private BlockPos bedBorya;
        private BlockPos homeIn;
        private HomeMemory.Home homeBorya;
        private Consumer<BoryaEntity> then;
        private boolean withAxe;

        Scene(ServerLevel world3, ServerPlayer you) {
            this.world3 = world3;
            this.you = you;
        }

        public Check.Scene tree(BlockPos lower) {
            this.piece2(lower, 1);
            if (!this.whole(lower)) {
                for (BlockPos p : BlockPos.betweenClosed(lower.offset(-5, 0, -5), lower.offset(5, 14, 5))) {
                    BlockState block = this.world3.getBlockState(p);
                    if (Trees.log(block) || block.is(BlockTags.LEAVES) || block.is(BlockTags.SAPLINGS)) {
                        this.world3.setBlock(p, Blocks.AIR.defaultBlockState(), 2);
                    }
                }

                ((ConfiguredFeature)this.world3.registryAccess().registryOrThrow(Registries.CONFIGURED_FEATURE).getOrThrow(TreeFeatures.OAK))
                    .place(this.world3, this.world3.getChunkSource().getGenerator(), RandomSource.create(lower.asLong()), lower);
                McFriend.LOGGER.info("ПРОВЕРКА | дерево {} выросло заново", lower.toShortString());
            }

            return this;
        }

        public Check.Scene treeOnPrepGround(int x, int z) {
            this.piece2(new BlockPos(x, 0, z), 1);
            int y = this.world3.getChunkSource().getGenerator().getBaseHeight(x, z, Types.OCEAN_FLOOR_WG, this.world3, this.world3.getChunkSource().randomState());
            return this.tree(new BlockPos(x, y, z));
        }

        public Check.Scene gettingUp(BlockPos lower) {
            this.piece2(lower, 2);
            int x = lower.getX() + 3;
            int z = lower.getZ();
            double y = this.world3.getHeight(Types.MOTION_BLOCKING_NO_LEAVES, x, z);
            this.you.teleportTo(this.world3, x + 0.5, y, z + 0.5, 90.0F, 10.0F);
            this.you.setDeltaMovement(Vec3.ZERO);
            this.you.resetFallDistance();
            return this;
        }

        public Check.Scene box(BlockPos center) {
            this.piece2(center, 2);
            this.withoutBeast(center);
            int x = center.getX();
            int z = center.getZ();
            int y = center.getY();
            Placed mark = Placed.of(this.world3);

            for (int dx = -2; dx <= 2; dx++) {
                for (int dz = -2; dz <= 2; dz++) {
                    for (int h = y - 1; h <= y + 3; h++) {
                        boolean wall = Math.abs(dx) == 2 || Math.abs(dz) == 2;
                        boolean hole = dx == 2 && dz == 0 && (h == y || h == y + 1);
                        boolean empty = hole || !wall && h >= y && h < y + 3;
                        BlockPos where = new BlockPos(x + dx, h, z + dz);
                        this.world3.setBlock(where, empty ? Blocks.AIR.defaultBlockState() : Blocks.DIRT.defaultBlockState(), 3);
                        if (!empty) {
                            mark.noteDown(where);
                        }
                    }
                }
            }

            for (int dx = 3; dx <= 4; dx++) {
                this.world3.setBlock(new BlockPos(x + dx, y - 1, z), Blocks.DIRT.defaultBlockState(), 3);

                for (int h = y; h <= y + 1; h++) {
                    this.world3.setBlock(new BlockPos(x + dx, h, z), Blocks.AIR.defaultBlockState(), 3);
                }
            }

            this.you.teleportTo(this.world3, x + 4.5, y, z + 0.5, 90.0F, 39.0F);
            this.you.setDeltaMovement(Vec3.ZERO);
            this.you.resetFallDistance();
            this.you.getInventory().setItem(this.you.getInventory().selected, new ItemStack(Items.DIRT, 16));
            this.boryaIn = new BlockPos(x, y, z);
            this.hold = true;
            return this;
        }

        public Check.Scene pit(BlockPos center) {
            this.piece2(center, 2);
            this.withoutBeast(center);
            int x = center.getX();
            int z = center.getZ();
            int y = center.getY();

            for (int dx = -3; dx <= 3; dx++) {
                for (int dz = -3; dz <= 3; dz++) {
                    for (int h = y - 4; h <= y + 4; h++) {
                        boolean pit = dx == 0 && dz == 0 && (h == y - 1 || h == y - 2);
                        Block what = h < y && !pit ? (h == y - 1 ? Blocks.GRASS_BLOCK : Blocks.DIRT) : Blocks.AIR;
                        this.world3.setBlock(new BlockPos(x + dx, h, z + dz), what.defaultBlockState(), 3);
                    }
                }
            }

            BlockPos edge = new BlockPos(x - 1, y, z);
            this.world3.setBlock(edge, Blocks.DIRT.defaultBlockState(), 3);
            Placed.of(this.world3).noteDown(edge);
            this.you.teleportTo(this.world3, x + 2.5, y, z + 0.5, 90.0F, 24.0F);
            this.you.setDeltaMovement(Vec3.ZERO);
            this.you.resetFallDistance();
            this.you.getInventory().setItem(this.you.getInventory().selected, new ItemStack(Items.DIRT, 16));
            this.boryaIn = new BlockPos(x, y - 2, z);
            this.hold = true;
            return this;
        }

        public Check.Scene inHand(Item what) {
            this.you.getInventory().setItem(this.you.getInventory().selected, new ItemStack(what));
            return this;
        }

        public Check.Scene nights() {
            this.world3.getServer().overworld().setDayTime(110000L);
            BoryaProgress.clockShift(this.world3.getServer().overworld());
            return this;
        }

        public Check.Scene waitABitMe() {
            this.hold = true;
            return this;
        }

        public Check.Scene bed() {
            int x = this.homeIn.getX();
            int y = this.homeIn.getY();
            int z = this.homeIn.getZ();
            this.setDownBed(x - 1, y, z);
            this.setDownBed(x + 1, y, z);
            this.bedBorya = new BlockPos(x + 1, y, z - 1);
            this.boryaIn = new BlockPos(x, y, z);
            this.you.teleportTo(this.world3, x + 0.5, y, z + 1.5, 135.0F, 43.0F);
            this.you.setDeltaMovement(Vec3.ZERO);
            this.you.resetFallDistance();
            return this;
        }

        private void setDownBed(int x, int y, int z) {
            BlockState bed = (BlockState)Blocks.RED_BED.defaultBlockState().setValue(BedBlock.FACING, Direction.NORTH);
            this.world3.setBlock(new BlockPos(x, y, z), (BlockState)bed.setValue(BedBlock.PART, BedPart.FOOT), 2);
            this.world3.setBlock(new BlockPos(x, y, z - 1), (BlockState)bed.setValue(BedBlock.PART, BedPart.HEAD), 2);
        }

        public Check.Scene behindByYou() {
            this.behindByYou = true;
            return this;
        }

        private void withoutBeast(BlockPos center) {
            for (Animal beast : this.world3.getEntitiesOfClass(Animal.class, new AABB(center).inflate(10.0))) {
                beast.discard();
            }
        }

        private void piece2(BlockPos where, int radius) {
            for (int dx = -radius; dx <= radius; dx++) {
                for (int dz = -radius; dz <= radius; dz++) {
                    this.world3.getChunk((where.getX() >> 4) + dx, (where.getZ() >> 4) + dz);
                }
            }
        }

        private boolean whole(BlockPos lower) {
            for (int y = 0; y < 4; y++) {
                if (!Trees.log(this.world3.getBlockState(lower.above(y)))) {
                    return false;
                }
            }

            int leafCount = 0;

            for (BlockPos p : BlockPos.betweenClosed(lower.offset(-3, 2, -3), lower.offset(3, 9, 3))) {
                if (Trees.aliveLeaf(this.world3.getBlockState(p))) {
                    leafCount++;
                }
            }

            return leafCount >= 10;
        }

        public Check.Scene onPrepPlace(BlockPos where, float turns) {
            this.piece2(where, 3);
            this.you.teleportTo(this.world3, where.getX() + 0.5, where.getY(), where.getZ() + 0.5, turns, 10.0F);
            this.you.setDeltaMovement(Vec3.ZERO);
            this.you.resetFallDistance();
            return this;
        }

        public Check.Scene zombieBehindBackN(int x, int z) {
            this.piece2(new BlockPos(x, 0, z), 3);
            int y = this.world3.getHeight(Types.MOTION_BLOCKING_NO_LEAVES, x, z);
            this.withoutBeast(new BlockPos(x - 6, y, z));
            this.onPrepPlace(new BlockPos(x, y, z), 90.0F);
            this.inHand(Items.IRON_SWORD);
            this.hold = true;
            return this.then(borya -> {
                borya.teleportTo(x - 12 + 0.5, this.world3.getHeight(Types.MOTION_BLOCKING_NO_LEAVES, x - 12, z), z + 0.5);
                borya.setYRot(90.0F);
                borya.setYBodyRot(90.0F);
                borya.setYHeadRot(90.0F);
                Husk cadaver = (Husk)EntityType.HUSK.create(this.world3);
                cadaver.moveTo(x - 2 + 0.5, this.world3.getHeight(Types.MOTION_BLOCKING_NO_LEAVES, x - 2, z), z + 0.5, -90.0F, 0.0F);
                cadaver.setNoAi(true);
                cadaver.setPersistenceRequired();
                cadaver.ambientSoundTime = -2400;
                borya.addTag("mcfriend.без_драки");
                this.world3.addFreshEntity(cadaver);
            });
        }

        public Check.Scene runNearby(int x, int z) {
            this.piece2(new BlockPos(x, 0, z), 3);
            int y = this.world3.getHeight(Types.MOTION_BLOCKING_NO_LEAVES, x, z);
            this.withoutBeast(new BlockPos(x - 5, y, z));
            this.onPrepPlace(new BlockPos(x, y, z), 90.0F);
            this.you.getInventory().setItem(this.you.getInventory().selected, new ItemStack(Items.DIRT, 64));
            return this.then(borya -> borya.teleportTo(x - 5 + 0.5, this.world3.getHeight(Types.MOTION_BLOCKING_NO_LEAVES, x - 5, z), z + 0.5));
        }

        public Check.Scene onPrepIsland(int x, int z) {
            this.piece2(new BlockPos(x, 0, z), 3);
            int y = this.terrain(x, z);

            for (int dx = -11; dx <= 11; dx++) {
                for (int dz = -11; dz <= 11; dz++) {
                    int far = Math.max(Math.abs(dx), Math.abs(dz));

                    for (int h = y - 3; h <= y + 10; h++) {
                        boolean water = h >= y - 2 && h < y && far >= 4 && far <= 8;
                        this.world3
                            .setBlock(
                                new BlockPos(x + dx, h, z + dz),
                                water ? Blocks.WATER.defaultBlockState() : (h < y ? Blocks.STONE.defaultBlockState() : Blocks.AIR.defaultBlockState()),
                                2
                            );
                    }
                }
            }

            this.treeOnPrepGround(x, z - 15);
            this.treeOnPrepGround(x - 7, z - 15);
            this.treeOnPrepGround(x + 7, z - 15);
            this.treeOnPrepGround(x, z - 21);
            this.withoutBeast(new BlockPos(x, y, z));
            this.onPrepPlace(new BlockPos(x, y, z), 180.0F);
            return this.then(borya -> borya.teleportTo(x + 0.5, y, z - 10 + 0.5));
        }

        public Check.Scene byLake(int x, int z) {
            this.piece2(new BlockPos(x, 0, z), 3);
            int y = this.terrain(x, z);

            for (int dx = -22; dx <= 22; dx++) {
                for (int dz = -22; dz <= 22; dz++) {
                    boolean lake = Math.max(Math.abs(dx), Math.abs(dz)) <= 18;

                    for (int h = y - 6; h <= y + 10; h++) {
                        boolean water = lake && h >= y - 5 && h < y;
                        this.world3
                            .setBlock(
                                new BlockPos(x + dx, h, z + dz),
                                water ? Blocks.WATER.defaultBlockState() : (h < y ? Blocks.STONE.defaultBlockState() : Blocks.AIR.defaultBlockState()),
                                2
                            );
                    }
                }
            }

            this.withoutBeast(new BlockPos(x, y, z));
            this.onPrepPlace(new BlockPos(x, y, z - 20), 0.0F);
            return this.then(borya -> borya.teleportTo(x + 3 + 0.5, y, z - 20 + 0.5));
        }

        public Check.Scene whenName(Predicate<BoryaEntity> whenName, Consumer<BoryaEntity> what) {
            Check.wait2(whenName, what);
            return this;
        }

        public Check.Scene acrossPrep(int tick2, Consumer<BoryaEntity> what) {
            Check.acrossPrep(tick2, what);
            return this;
        }

        public Check.Scene floor(int x, int z, int far) {
            this.piece2(new BlockPos(x, 0, z), 3);
            int y = this.world3.getHeight(Types.MOTION_BLOCKING_NO_LEAVES, x, z);
            this.withoutBeast(new BlockPos(x - far, y, z));
            this.onPrepPlace(new BlockPos(x, y, z), 90.0F);
            return this.then(borya -> borya.teleportTo(x - far + 0.5, this.world3.getHeight(Types.MOTION_BLOCKING_NO_LEAVES, x - far, z), z + 0.5));
        }

        public Check.Scene underCanopy(int x, int z) {
            this.piece2(new BlockPos(x, 0, z), 3);
            int y = this.terrain(x, z);

            for (int dx = -6; dx <= 6; dx++) {
                for (int dz = -6; dz <= 6; dz++) {
                    this.world3.setBlock(new BlockPos(x + dx, y - 1, z + dz), Blocks.STONE.defaultBlockState(), 2);

                    for (int h = y; h <= y + 6; h++) {
                        this.world3.setBlock(new BlockPos(x + dx, h, z + dz), Blocks.AIR.defaultBlockState(), 2);
                    }
                }
            }

            for (int dx = -3; dx <= 3; dx++) {
                for (int dz = -3; dz <= 3; dz++) {
                    int far = Math.max(Math.abs(dx), Math.abs(dz));
                    if (far <= 1 || far == 3) {
                        this.world3.setBlock(new BlockPos(x + dx, y + 2, z + dz), Blocks.OAK_PLANKS.defaultBlockState(), 2);
                    }

                    if (Math.abs(dx) == 3 && Math.abs(dz) == 3) {
                        this.world3.setBlock(new BlockPos(x + dx, y, z + dz), Blocks.OAK_LOG.defaultBlockState(), 2);
                        this.world3.setBlock(new BlockPos(x + dx, y + 1, z + dz), Blocks.OAK_LOG.defaultBlockState(), 2);
                    }
                }
            }

            this.withoutBeast(new BlockPos(x, y, z));
            this.onPrepPlace(new BlockPos(x + 5, y, z), 90.0F);
            this.you.getInventory().setItem(this.you.getInventory().selected, new ItemStack(Items.DIRT, 64));
            this.world3.getServer().overworld().setWeatherParameters(0, 24000, true, false);
            return this.then(borya -> borya.teleportTo(x + 0.5, y, z + 0.5));
        }

        public Check.Scene behindFence(int x, int z) {
            this.piece2(new BlockPos(x, 0, z), 3);
            int y = this.terrain(x, z);

            for (int dx = -6; dx <= 6; dx++) {
                for (int dz = -6; dz <= 6; dz++) {
                    this.world3.setBlock(new BlockPos(x + dx, y - 1, z + dz), Blocks.STONE.defaultBlockState(), 2);

                    for (int h = y; h <= y + 6; h++) {
                        this.world3.setBlock(new BlockPos(x + dx, h, z + dz), Blocks.AIR.defaultBlockState(), 2);
                    }
                }
            }

            for (int dx = -3; dx <= 3; dx++) {
                for (int dz = -3; dz <= 3; dz++) {
                    if (Math.max(Math.abs(dx), Math.abs(dz)) == 3) {
                        this.world3.setBlock(new BlockPos(x + dx, y, z + dz), Blocks.OAK_FENCE.defaultBlockState(), 3);
                    }
                }
            }

            this.grove(x - 14, z);
            this.withoutBeast(new BlockPos(x, y, z));
            this.onPrepPlace(new BlockPos(x, y, z), 90.0F);
            return this.then(borya -> borya.teleportTo(x - 6 + 0.5, y, z + 0.5));
        }

        public Check.Scene grove(int x, int z) {
            this.treeOnPrepGround(x, z);
            this.treeOnPrepGround(x, z + 7);
            this.treeOnPrepGround(x, z - 7);
            return this.treeOnPrepGround(x - 6, z);
        }

        private int terrain(int x, int z) {
            return this.world3.getChunkSource().getGenerator().getBaseHeight(x, z, Types.OCEAN_FLOOR_WG, this.world3, this.world3.getChunkSource().randomState());
        }

        public Check.Scene buildingNearby(int x, int z) {
            this.piece2(new BlockPos(x, 0, z), 3);
            int y = this.world3.getHeight(Types.MOTION_BLOCKING_NO_LEAVES, x, z);
            this.withoutBeast(new BlockPos(x - 3, y, z));
            this.onPrepPlace(new BlockPos(x, y, z), 90.0F);
            this.you.getInventory().setItem(this.you.getInventory().selected, new ItemStack(Items.DIRT, 64));
            return this.then(borya -> borya.teleportTo(x - 3 + 0.5, this.world3.getHeight(Types.MOTION_BLOCKING_NO_LEAVES, x - 3, z), z + 0.5));
        }

        public Check.Scene home(BlockPos where) {
            return this.home(where, 2, false);
        }

        public Check.Scene home(BlockPos where, int r, boolean window) {
            this.piece2(where, 3);
            int x = where.getX();
            int z = where.getZ();
            int y = this.world3.getChunkSource().getGenerator().getBaseHeight(x, z, Types.OCEAN_FLOOR_WG, this.world3, this.world3.getChunkSource().randomState());
            BlockState plank = Blocks.OAK_PLANKS.defaultBlockState();

            for (int dx = -r - 1; dx <= r + 1; dx++) {
                for (int dz = -r - 1; dz <= r + 2; dz++) {
                    for (int h = 0; h <= 10; h++) {
                        this.world3.setBlock(new BlockPos(x + dx, y + h, z + dz), Blocks.AIR.defaultBlockState(), 2);
                    }

                    this.world3.setBlock(new BlockPos(x + dx, y - 1, z + dz), Blocks.COBBLESTONE.defaultBlockState(), 2);
                }
            }

            for (int dx = -r; dx <= r; dx++) {
                for (int dz = -r; dz <= r; dz++) {
                    this.world3.setBlock(new BlockPos(x + dx, y + 4, z + dz), plank, 2);

                    for (int h = 0; h < 4 && (Math.abs(dx) == r || Math.abs(dz) == r); h++) {
                        boolean glass = window && (h == 1 || h == 2) && (Math.abs(dx) != r || Math.abs(dz) != r);
                        this.world3.setBlock(new BlockPos(x + dx, y + h, z + dz), glass ? Blocks.GLASS.defaultBlockState() : plank, 2);
                    }
                }
            }

            BlockState door = (BlockState)Blocks.OAK_DOOR.defaultBlockState().setValue(DoorBlock.FACING, Direction.SOUTH);
            this.world3.setBlock(new BlockPos(x, y, z + r), (BlockState)door.setValue(DoorBlock.HALF, DoubleBlockHalf.LOWER), 2);
            this.world3.setBlock(new BlockPos(x, y + 1, z + r), (BlockState)door.setValue(DoorBlock.HALF, DoubleBlockHalf.UPPER), 2);
            this.homeBorya = new HomeMemory.Home(
                x + 0.5,
                z + 0.5,
                y,
                y + 4,
                new float[]{x - r, x + r + 1, x + r + 1, x - r},
                new float[]{z - r, z - r, z + r + 1, z + r + 1},
                HomeGuess.Tier.HOME,
                0.9,
                false,
                0L,
                this.you.getUUID()
            );
            this.homeIn = new BlockPos(x, y, z);
            return this;
        }

        public Check.Scene then(Consumer<BoryaEntity> what) {
            this.then = what;
            return this;
        }

        public Check.Scene withAxe() {
            this.withAxe = true;
            return this;
        }

        private BoryaEntity newBorya() {
            for (ServerLevel levelN : this.world3.getServer().getAllLevels()) {
                for (BoryaEntity OLD : levelN.getEntities(ModEntities.BORYA, who2 -> true)) {
                    OLD.discard();
                }
            }

            this.borya = Appearance.appeared(this.you);
            // После появления убираем всех прочих Борь: заход в мир тоже мог поставить своего,
            // и тогда в сцене оказывались две штуки, которые обе тикали.
            for (ServerLevel levelN : this.world3.getServer().getAllLevels()) {
                for (BoryaEntity excessItem : levelN.getEntities(ModEntities.BORYA, who2 -> who2 != this.borya)) {
                    excessItem.discard();
                }
            }

            if (this.borya != null && this.homeBorya != null) {
                this.borya.home().setDown2(this.homeBorya);
            }

            if (this.borya != null && this.then != null) {
                this.then.accept(this.borya);
            }

            if (this.borya != null && this.withAxe) {
                this.borya.bag().setItem(0, new ItemStack(Items.WOODEN_AXE));
            }

            if (this.borya != null && this.bedBorya != null) {
                this.borya.bed().assigned2(this.borya, this.bedBorya);
            }

            if (this.borya != null && this.behindByYou) {
                this.borya.flip("ходить за мной", true);
            }

            if (this.borya != null && this.boryaIn != null) {
                this.borya.teleportTo(this.boryaIn.getX() + 0.5, this.boryaIn.getY(), this.boryaIn.getZ() + 0.5);
            }

            if (this.borya != null && this.hold) {
                WalledIn.hold(this.borya);
            }

            return this.borya;
        }
    }
}
