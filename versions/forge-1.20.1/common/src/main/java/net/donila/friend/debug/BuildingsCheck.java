package net.donila.friend.debug;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.move.Terrain;
import net.donila.friend.skills.OpenSkills;
import net.donila.friend.talk.Lines;
import net.donila.friend.task.Buildings;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.StructureTags;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.ClipContext.Block;
import net.minecraft.world.level.ClipContext.Fluid;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.EndPortalFrameBlock;
import net.minecraft.world.level.block.InfestedBlock;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.NetherPortalBlock;
import net.minecraft.world.level.block.SculkShriekerBlock;
import net.minecraft.world.level.block.entity.SpawnerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.BuiltinStructures;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult.Type;
import net.minecraft.world.phys.Vec3;

public final class BuildingsCheck {
    static final BlockPos MINE_FIRST_TIME = b(4148, 9, -3211);
    static final BlockPos MINE_RAILS = b(4157, 3, -3203);
    static final BlockPos MINECART_GETTING_UP = b(4149, 0, -3176);
    static final BlockPos MINECART = b(4153, 0, -3177);
    static final BlockPos MINECART_2 = b(4164, 2, -3194);
    static final BlockPos SPIDER = b(4152, -5, -3140);
    static final BlockPos SPAWNER_SPIDER = b(4150, -5, -3139);
    static final BlockPos DUNGEON = b(4241, -31, -3058);
    static final BlockPos DUNGEON_GETTING_UP = b(4236, -31, -3058);
    static final BlockPos STRONG = b(5379, -7, -942);
    static final BlockPos LIBRARY = b(5414, -25, -944);
    static final BlockPos FRAME_BOX_GETTING_UP = b(5380, -19, -888);
    static final BlockPos SILVERFISH = b(5400, -19, -937);
    static final BlockPos SILVERFISH_GETTING_UP = b(5400, -19, -936);
    static final BlockPos DARKNESS = b(3090, -35, -2605);
    static final BlockPos CITY_EDGE = b(3144, -51, -2608);
    static final BlockPos SCREAMER_GETTING_UP = b(3329, -50, -2564);
    static final BlockPos SENSORS = b(3274, -51, -2620);
    static final BlockPos SCREAMER = b(3329, -50, -2561);
    static final BlockPos HALL = b(4653, -33, -3028);
    static final BlockPos STORAGE_GETTING_UP = b(4721, -14, -3006);
    static final BlockPos TRIAL = b(4690, -25, -3010);
    static final BlockPos BREEZE = b(4665, -30, -2932);
    static final BlockPos SPAWNER_SLIME = b(4035, -27, -3065);
    static final BlockPos PORTAL_GETTING_UP = b(4868, -44, -3181);
    static final BlockPos SLAB = b(5642, 52, -6470);
    static final BlockPos GEODE_CAVE = b(4532, -5, -2964);
    static final BlockPos GEODE = b(4543, 1, -2978);
    static final BlockPos CANYON = b(4394, 31, -3062);
    static final BlockPos CANYON_LAVA = b(4465, -37, -3126);
    static final BlockPos HUGE = b(4289, 29, -3231);
    static final BlockPos UNDER_FLOOR = b(4145, 53, -3353);
    static final BlockPos DEEPER2 = b(4401, 29, -3103);
    static final BlockPos BONES = b(4034, -14, -3483);
    static final BlockPos HOME = b(4423, 0, -3103);
    static final BlockPos JUMP = b(4129, 1, -3135);
    static final BlockPos JUMP_BORYA = b(4128, 1, -3143);
    static final int[][] FRAME_BOX = new int[][]{
        {5379, -19, -884},
        {5379, -19, -883},
        {5379, -19, -882},
        {5380, -19, -885},
        {5380, -19, -881},
        {5381, -19, -885},
        {5381, -19, -881},
        {5382, -19, -885},
        {5382, -19, -881},
        {5383, -19, -884},
        {5383, -19, -883},
        {5383, -19, -882}
    };
    public static final List<Check.Entry> ITEM = List.of(
        new Check.Entry(
            "Постройки: заброшенная шахта впервые",
            "Ты в заброшенной шахте, на рельсах. Боря рядом, «Иди за мной» включена. Постой полминуты, потом пройди по коридору.",
            "Боря останавливается и оглядывается по очереди: на рельсы, подпорки, паутину. Говорит одну фразу про старую шахту. Если фраза про рельсы, смотрит на рельсы. Больше в этом мире «впервые» про шахту не говорит.",
            with -> there(with, MINE_FIRST_TIME, 0.0F).behindByYou().then(b -> boryaNearby(with, b))
        ),
        new Check.Entry(
            "Постройки: тележка с сундуком",
            "Ты в заброшенной шахте, перед тобой в 4 блоках тележка с сундуком, её никто не трогал. Боря рядом, шахту он уже видел, «Иди за мной» включена. Стой и смотри на Борю. Потом открой сундук тележки. В этой шахте есть ещё тележка: 4164 2 -3194 (F3), дойди до неё.",
            "Смотрит на тележку, говорит тебе о ней, подходит и заглядывает. Открытую тобой тележку больше не называет. Про вторую тележку в этой шахте фраза вроде «Ещё одна тележка».",
            with -> there(with, MINECART_GETTING_UP, -90.0F).behindByYou().then(b -> {
                boryaNearby(with, b);
                saw(b, Lines.MINE_ABANDONED);
            })
        ),
        new Check.Entry(
            "Постройки: прыжок на бегу",
            "Ты в коридоре заброшенной шахты, «Иди за мной» включена. Боря впереди тебя, в 8 блоках, шахту он уже видел. Беги по коридору вперёд, мимо Бори (с Ctrl), и на бегу прыгай, раз 5.",
            "Боря бежит за тобой по полу. Блоков не ставит, столб к тебе в воздух не строит.",
            with -> there(with, JUMP, 180.0F).behindByYou().then(b -> {
                BlockPos toward = nearby(with.world3, JUMP_BORYA, 0.0, 2.0);
                MineCheck.borya(b, toward != null ? toward : JUMP_BORYA, 0.0F);
                saw(b, Lines.MINE_ABANDONED);
            })
        ),
        new Check.Entry(
            "Постройки: паутина",
            "Ты в заброшенной шахте, Боря рядом, шахту он уже видел, «Иди за мной» включена. В руке 4 паутины. Поставь паутину туда, где стоит Боря: целься в пол у его лап, в ту же клетку. Выберется: сразу поставь ещё одну так же.",
            "Застрял: ворчит про паутину. Выбрался, а ты снова поставил раньше чем через 2 минуты: молчит.",
            BuildingsCheck::spider
        ),
        new Check.Entry(
            "Постройки: рельсы",
            "Ты в заброшенной шахте, на рельсах, Боря рядом, шахту он уже видел, «Иди за мной» включена. Стой и смотри на Борю.",
            "Смотрит вдоль рельсов, взгляд плавно идёт по ним туда и обратно, говорит, куда ведут. В этой шахте про рельсы больше не говорит.",
            with -> there(with, MINE_RAILS, 0.0F).behindByYou().then(b -> {
                boryaNearby(with, b);
                saw(b, Lines.MINE_ABANDONED);
            })
        ),
        new Check.Entry(
            "Постройки: спавнер пещерных пауков",
            "Ты в заброшенной шахте, рядом спавнер пещерных пауков (4150 -5 -3139), шахту Боря уже видел. «Иди за мной» включена. Подойди к спавнеру вплотную и постой. Потом сломай спавнер.",
            "Глядя на спавнер, говорит, что пауки ядовитые. Ближе 5 блоков к спавнеру не подходит, ждёт тебя дальше. Сломал спавнер: радуется.",
            BuildingsCheck::spawnerSpider
        ),
        new Check.Entry(
            "Постройки: темница, спавнер",
            "Ты у входа в темницу, спавнер зомби видно. Боря рядом, в железной броне, с железным мечом. «Иди за мной» включена. Подойди к спавнеру.",
            "Глядя на спавнер, говорит, что это спавнер зомби. Ближе 5 блоков к спавнеру не подходит.",
            with -> dungeon(with, false)
        ),
        new Check.Entry(
            "Постройки: из спавнера лезут",
            "Ты у входа в темницу, Боря рядом, в железе. Подойди к спавнеру ближе и жди, пока из него вылезет зомби. Спавнер не ломай.",
            "Когда вылез зомби, Боря подсказывает поставить у спавнера факел. Один раз в мире.",
            with -> dungeon(with, false)
        ),
        new Check.Entry(
            "Постройки: ты сломал спавнер",
            "Ты у входа в темницу, Боря рядом, в железе. В руке кирка. Сломай спавнер.",
            "Радуется вслух, что спавнера больше нет.",
            with -> dungeon(with, true)
        ),
        new Check.Entry(
            "Постройки: темница после победы",
            "Ты у входа в темницу, Боря рядом, в железе. В руке кирка. Сломай спавнер, убей всех мобов в темнице, потом встань в комнате.",
            "Только когда спавнера нет и мобов нет: Боря в комнате оглядывается и говорит одну фразу. Про сундук молчит.",
            with -> dungeon(with, true)
        ),
        new Check.Entry(
            "Постройки: крепость впервые",
            "Ты в самом начале крепости, на винтовой лестнице. Боря рядом, «Иди за мной» включена. Спускайся и иди по коридору блоков 15.",
            "На первых блоках молчит. Пройдя 6 блоков внутри, останавливается, оглядывается и говорит про крепость. Больше в этом мире не говорит.",
            with -> there(with, STRONG, 0.0F).behindByYou().then(b -> boryaNearby(with, b))
        ),
        new Check.Entry(
            "Постройки: библиотека",
            "Ты в библиотеке крепости, Боря рядом, крепость он уже видел, «Иди за мной» включена. Стой.",
            "Глядя на полки, удивляется, сколько книг.",
            with -> there(with, LIBRARY, 0.0F).behindByYou().then(b -> {
                boryaNearby(with, b);
                saw(b, Lines.MINE_STRONG);
            })
        ),
        new Check.Entry(
            "Постройки: рамка портала в Край",
            "Ты в комнате портала в Край, Боря рядом, крепость он уже видел, «Иди за мной» включена. Стой.",
            "Смотрит на рамку и спрашивает, что это.",
            with -> {
                frameBoxEmpty(with.world3);
                there(with, FRAME_BOX_GETTING_UP, 0.0F).behindByYou().then(b -> {
                    boryaNearby(with, b);
                    saw(b, Lines.MINE_STRONG);
                });
            }
        ),
        new Check.Entry(
            "Постройки: чешуйница",
            "Ты в коридоре крепости, Боря рядом, крепость он уже видел, «Иди за мной» включена. В руке кирка. Сломай камень перед тобой (5400 -19 -937): в нём чешуйница.",
            "Чешуйница вылезла: Боря предупреждает, что в стенах их может быть ещё. Один раз в мире.",
            with -> {
                stone2(with.world3);
                there(with, SILVERFISH_GETTING_UP, 180.0F).behindByYou().inHand(Items.IRON_PICKAXE).then(b -> {
                    boryaNearby(with, b);
                    saw(b, Lines.MINE_STRONG);
                });
            }
        ),
        new Check.Entry(
            "Постройки: портал в Край открылся",
            "Ты в комнате портала в Край, Боря рядом, крепость он уже видел, «Иди за мной» включена. У тебя 12 глаз Края. Сначала он скажет про рамку. Потом вставь глаза во все рамки.",
            "Портал открылся: Боря грустит, что ему туда нельзя (вроде «Я с тобой не смогу... Возвращайся скорее»). Дома у него в сцене нет: про дом не говорит.",
            with -> {
                frameBoxEmpty(with.world3);
                there(with, FRAME_BOX_GETTING_UP, 0.0F).behindByYou().then(b -> {
                    boryaNearby(with, b);
                    saw(b, Lines.MINE_STRONG);
                });
                give(with, Items.ENDER_EYE, 12);
            }
        ),
        new Check.Entry(
            "Постройки: ты ушёл в Край",
            "Ты в комнате портала в Край, Боря рядом, «Иди за мной» включена. У тебя 12 глаз Края. Вставь глаза, прыгни в портал. В Крае открой окно Бори (H). Потом вернись (/kill) и найди Борю.",
            "Как только ты в Крае, Боря переносится к точке появления мира (дома у него нет), кнопка гаснет. В окне H вместо Бори белый шум, координаты «?». Вернулся: Боря у точки появления.",
            with -> {
                frameBoxEmpty(with.world3);
                there(with, FRAME_BOX_GETTING_UP, 0.0F).behindByYou().then(b -> {
                    boryaNearby(with, b);
                    saw(b, Lines.MINE_STRONG);
                });
                give(with, Items.ENDER_EYE, 12);
            }
        ),
        new Check.Entry(
            "Постройки: глубокая тьма впервые",
            "Ты в глубокой тьме, недалеко от древнего города, Боря рядом, «Иди за мной» включена. Постой.",
            "Останавливается, прислушивается, тихо говорит, что тут жутко. Глаза сужены от страха.",
            with -> there(with, inDeeperDarkness(with.world3, DARKNESS), -90.0F).behindByYou().then(b -> boryaNearby(with, b))
        ),
        new Check.Entry(
            "Постройки: в тьме тихо и страшно",
            "Ты в древнем городе у скалк-датчиков (голубые столбики на полу), Боря рядом, «Иди за мной» включена, тьму и город он уже видел. Включи звук. Походи туда-сюда мимо датчиков, близко и подальше.",
            "Голос втрое тише, глаза всё время сужены от страха, фразы тоже. Не бегает, ходит. Короткое проходит присев. Датчики от его шагов не загораются, от твоих загораются.",
            with -> there(with, SENSORS, 90.0F).behindByYou().then(b -> {
                boryaNearby(with, b);
                saw(b, Lines.MINE_DARKNESS, Lines.MINE_CITY);
            })
        ),
        new Check.Entry(
            "Постройки: древний город впервые",
            "Ты у края древнего города, Боря рядом, «Иди за мной» включена. Иди в город, на восток, блоков 15.",
            "Пройдя 6 блоков внутри, тихо говорит про город, глаза сужены от страха. «Жутко» (тьма впервые) потом не говорит.",
            with -> there(with, CITY_EDGE, -90.0F).behindByYou().then(b -> boryaNearby(with, b))
        ),
        new Check.Entry(
            "Постройки: крикун",
            "Ты в древнем городе, перед тобой скалковый крикун. Боря рядом, город он уже видел, «Иди за мной» включена. Стой.",
            "Видит крикуна: тихо просит идти потише. Больше в этом мире про крикуна не говорит.",
            with -> {
                screamerOnPrepPlace(with.world3);
                there(with, SCREAMER_GETTING_UP, 180.0F).behindByYou().then(b -> {
                    boryaNearby(with, b);
                    saw(b, Lines.MINE_DARKNESS, Lines.MINE_CITY);
                });
            }
        ),
        new Check.Entry(
            "Постройки: Варден",
            "Ты в древнем городе, перед тобой скалковый крикун (серый блок с костями), Боря рядом, город и крикуна он уже видел, «Иди за мной» включена. Наступи на крикун, он закричит; так раз в 10 секунд, всего 4 раза: на четвёртый из-под земли вылезет Варден. Не дерись: уходи, Боря тоже должен.",
            "Увидел Вардена: убегает к тебе и тихо зовёт уходить (вроде «Бежим отсюда, скорее!»), фразу не обрывает. Глаза сужены от страха. Про этого Вардена «Слышу кого-то» не говорит, даже когда тот скрылся из виду.",
            BuildingsCheck::warden
        ),
        new Check.Entry(
            "Постройки: испытательные залы впервые",
            "Ты в испытательных залах, Боря рядом, «Иди за мной» включена. Иди по залам блоков 15.",
            "Пройдя 6 блоков внутри, останавливается, оглядывается и говорит про залы. Больше в этом мире не говорит.",
            with -> there(with, HALL, 0.0F).behindByYou().then(b -> boryaNearby(with, b))
        ),
        new Check.Entry(
            "Постройки: испытание началось",
            "Ты в испытательных залах, в 15 блоках испытательный спавнер, залы Боря уже видел. «Иди за мной» включена. Подойди к спавнеру. Отработавший спавнер игра снова будит только через полчаса.",
            "Спавнер ожил, полезли мобы: Боря говорит, что началось, и дальше дерётся или прячется, как всегда.",
            with -> trial(with, TRIAL)
        ),
        new Check.Entry(
            "Постройки: бриз",
            "Ты в испытательных залах, в 15 блоках спавнер бризов, залы Боря уже видел. «Иди за мной» включена. Подойди к спавнеру: появятся бризы. Отработавший спавнер игра снова будит только через полчаса.",
            "Первый раз видит бриза: удивляется ветру. Дальше бриз для него враг, как все.",
            with -> trial(with, BREEZE)
        ),
        new Check.Entry(
            "Постройки: хранилище",
            "Ты у хранилища в испытательных залах, у тебя испытательный ключ и зловещий ключ (какой подойдёт). Боря рядом, залы он уже видел, «Иди за мной» включена. Открой хранилище ключом (ПКМ ключом). Хранилище игра открывает каждому игроку один раз: второй раз эта сцена не сработает.",
            "Хранилище открылось: Боря радуется вместе с тобой, до того как что-то выпало.",
            with -> {
                there(with, STORAGE_GETTING_UP, 180.0F).behindByYou().inHand(trialKey("trial_key")).then(b -> {
                    boryaNearby(with, b);
                    saw(b, Lines.MINE_HALL);
                });
                give(with, trialKey("ominous_trial_key"), 1);
            }
        ),
        new Check.Entry(
            "Постройки: разрушенный портал",
            "Ты в пещере на 100 блоков под землёй, рядом разрушенный портал в ад. Боря рядом, «Иди за мной» включена. Стой.",
            "Глядя на портал, говорит, что это сломанные ворота в ад и ему туда нельзя. Про золото и сундук молчит.",
            with -> there(with, PORTAL_GETTING_UP, 0.0F).behindByYou().then(b -> boryaNearby(with, b))
        ),
        new Check.Entry(
            "Постройки: ты зажёг портал в ад",
            "Ты в огромной пещере, Боря рядом, пещеру он уже видел, «Иди за мной» включена. У тебя 10 обсидиана и огниво. Построй рамку портала 4 на 5, зажги и войди в ад. В аду открой окно Бори (H).",
            "Портал загорелся: Боря грустит, что ему туда нельзя (вроде «Я туда не могу... Буду ждать тебя»). Ты в аду: кнопка гаснет, Боря идёт пешком к точке появления мира (дома у него в сцене нет), в окне H видно, как идёт. Кирки у него нет: камень рукой не ломает, по 20 секунд у каждого блока не стоит, незаметно оказывается наверху над собой и идёт дальше.",
            with -> {
                there(with, HUGE, 0.0F).behindByYou().then(b -> {
                    boryaNearby(with, b);
                    saw(b, Lines.MINE_HUGE, Lines.MINE_KARST);
                });
                give(with, Items.OBSIDIAN, 10);
                give(with, Items.FLINT_AND_STEEL, 1);
            }
        ),
        new Check.Entry(
            "Постройки: ты ушёл в ад вместе",
            "Ты у домика Бори, «Иди за мной» включена. У тебя 10 обсидиана и огниво. Отойди от домика блоков на 80, Боря за тобой. Там построй портал, зажги и войди в ад. В аду открой окно Бори (H) и смотри секунд 10: 80 блоков он пройдёт за полминуты. Вернись через портал и догони Борю, пока он не дошёл до домика.",
            "Ты ушёл в ад: кнопка гаснет. Боря идёт домой пешком, не переносится (в окне H видно, как идёт, координаты меняются). Вернулся и догнал, пока он не дошёл: снова «Иди за мной», радуется, вроде «Ты вернулся!».",
            with -> {
                byHome(with).behindByYou();
                give(with, Items.OBSIDIAN, 10);
                give(with, Items.FLINT_AND_STEEL, 1);
            }
        ),
        new Check.Entry(
            "Постройки: вернулся и догнал",
            "Ты в 300 блоках от домика Бори, Боря рядом, «Иди за мной» включена, в 3 блоках горит портал в ад. Войди в портал, в аду сразу вернись через него же. Боря уже идёт домой пешком: догони его, пока он не дошёл (идти ему минуты две).",
            "Как ты подошёл ближе 10 блоков: радуется, вроде «Ты вернулся!», «Иди за мной» снова включена, идёт за тобой.",
            BuildingsCheck::returnAndCaught
        ),
        new Check.Entry(
            "Постройки: далеко от дома",
            "Ты и Боря в 300 блоках от его домика, «Иди за мной» включена. Открой колесо (R) и попробуй выключить «Иди за мной». Через 30 секунд сцена перенесёт вас обоих к домику: открой колесо снова.",
            "Далеко: «Можешь не ходить за мной» серая, под ней «Сначала вернитесь к дому»; кнопка сама не гаснет. У домика: снова можно выключить.",
            BuildingsCheck::farOffFromHome
        ),
        new Check.Entry(
            "Постройки: порталы на Борю не работают",
            "Ты у домика Бори. Боря рядом стоит в горящем портале в ад: его построила сцена. Смотри на него секунд 10.",
            "Боря стоит в портале и никуда не переносится. Выйдет из портала, а обратно сам не заходит.",
            BuildingsCheck::portalAroundBorya
        ),
        new Check.Entry(
            "Постройки: жеода впервые",
            "Ты в пещере, жеоды отсюда не видно: она в 20 блоках (4543 2 -2978, F3), Боря рядом, «Иди за мной» включена. Иди к жеоде по пещере, войди в неё, постой, потом походи по кристаллам.",
            "Из пещеры, пока не дошёл, про жеоду молчит. Как войдёт в жеоду или встанет на её блок: останавливается, любуется, удивляется. Первый раз наступив на кристалл: вроде «Ой! Оно звенит!» и бегает по кристаллам, звенит, как ребёнок.",
            with -> there(with, GEODE_CAVE, -140.0F).behindByYou().then(b -> boryaNearbyNotSawGeode(with, b))
        ),
        new Check.Entry(
            "Постройки: жеода, играет",
            "Ты внутри аметистовой жеоды, Боря рядом, жеоду он уже видел, «Иди за мной» включена. Походи по жеоде, постой, покопай. Потом уйди из жеоды по пещере.",
            "Пока ты в жеоде или рядом (ходишь, копаешь, стоишь): подходит к кристаллу, трогает лапой, громко слышно шаг по аметисту и звон. Говорит радостно. Ушёл из жеоды: идёт за тобой.",
            with -> there(with, GEODE, 0.0F).behindByYou().then(b -> {
                boryaNearby(with, b);
                saw(b, Lines.MINE_GEODE);
            })
        ),
        new Check.Entry(
            "Постройки: окаменелость",
            "Ты в пещере у окаменелости: кости в камне. Боря рядом, «Иди за мной» включена. Стой.",
            "Глядя на кости, удивляется, какие они огромные. Больше в этом мире про кости не говорит.",
            with -> {
                BlockPos you = nearby(with.world3, BONES, 1.0, 3.0);
                there(with, you != null ? you : BONES, 0.0F).behindByYou().then(b -> MineCheck.borya(b, BONES, 0.0F));
            }
        ),
        new Check.Entry(
            "Постройки: каньон впервые",
            "Ты у края каньона под землёй, Боря рядом, «Иди за мной» включена. Стой.",
            "Глядит вниз, говорит, как глубоко.",
            with -> there(with, CANYON, 0.0F).behindByYou().then(b -> boryaNearby(with, b))
        ),
        new Check.Entry(
            "Постройки: лава на дне каньона",
            "Ты у края каньона, на дне лава. Боря рядом, каньон он уже видел, «Иди за мной» включена. Дай ему показать железо на стене, потом иди вдоль края налево (на восток), глядя вниз.",
            "Пока ты у края: и после железа говорит тебе, что внизу лава (вроде «Осторожно, там на дне лава!»).",
            with -> there(with, CANYON_LAVA, 0.0F).behindByYou().then(b -> {
                boryaNearby(with, b);
                saw(b, Lines.MINE_CANYON);
            })
        ),
        new Check.Entry(
            "Постройки: руда под лавой",
            "Ты с Борей в маленькой закрытой каменной комнате под землёй, «Иди за мной» включена. В стене напротив две руды: перед золотом слева течёт лава, перед железом справа течёт вода. Стой и смотри на Борю.",
            "Про железо за водой говорит тебе. Про золото за лавой молчит: сквозь лаву он не видит.",
            BuildingsCheck::oreUnderLava
        ),
        new Check.Entry(
            "Постройки: бег издалека",
            "Ты там, где в прошлый раз встал после смерти. Боря в 480 блоках и бежит к тебе пешком, как после твоей смерти. Стой, открой окно H и смотри на Борю, пока не прибежит (минуты две).",
            "Бежит без передышек «за тобой не поспеть». Голова на бегу не дёргается туда-обратно, глаза смотрят по дороге, а не назад. Не стоит, думая, на краю блока.",
            BuildingsCheck::runFromAfar
        ),
        new Check.Entry(
            "Постройки: огромная пещера",
            "Ты в огромной пещере, Боря рядом, «Иди за мной» включена. Каменные сосульки он уже видел (пещера карстовая, иначе он сперва скажет про них). Стой.",
            "Останавливается, оглядывается, говорит, какая огромная пещера.",
            with -> there(with, inTheMiddleCave(with.world3, HUGE), 0.0F).behindByYou().then(b -> {
                boryaNearby(with, b);
                saw(b, Lines.MINE_KARST);
            })
        ),
        new Check.Entry(
            "Постройки: слизень впервые",
            "Ты в испытательных залах, в 15 блоках испытательный спавнер слизней (4035 -27 -3065), залы Боря уже видел. «Иди за мной» включена. Подойди к спавнеру: он оживёт, игра выпустит слизней. Отработавший спавнер игра снова будит только через полчаса.",
            "Спавнер ожил, полезли слизни. Первый раз видит слизня: особая фраза (вроде «Ого, слизень! Какой прыгучий!»). И говорит, что началось (до фразы про слизня или после). Дальше слизень для него враг, как все.",
            with -> trial(with, SPAWNER_SLIME)
        ),
        new Check.Entry(
            "Постройки: плита в храме",
            "Ты в тайнике пустынного храма, посередине плита, под ней динамит. НЕ НАСТУПАЙ НА ПЛИТУ. Боря рядом, «Иди за мной» включена. Перейди в угол напротив, обходя плиту.",
            "Боря идёт за тобой по краю комнаты, на плиту не наступает никогда.",
            BuildingsCheck::temple
        ),
        new Check.Entry(
            "Постройки: победа над драконом",
            "Ты у домика Бори, Боря рядом. Через 2 секунды сцена перенесёт тебя в Край. Убей дракона: мечом или командой /kill @e[type=minecraft:ender_dragon]. Потом вернись: прыгни в портал выхода или /kill себя. Найди Борю у домика или подожди: он придёт к тебе сам.",
            "Как встретитесь после Края: радуется победе, вроде «Ура! Ты победил дракона!». Вернулся, не убив дракона: молчит. Один раз в мире.",
            BuildingsCheck::dragon
        )
    );
    static final BlockPos SH_93_PLACE = b(4273, 0, -3363);
    static final int ROOM_X = 4600;
    static final int ROOM_Z = -3300;

    private BuildingsCheck() {
    }

    static BlockPos b(int x, int y, int z) {
        return new BlockPos(x, y, z);
    }

    private static Check.Scene there(Check.Scene with, BlockPos where, float faceSkin) {
        return MineCheck.gettingUp(with, where, faceSkin);
    }

    static BlockPos nearby(ServerLevel world3, BlockPos where, double offFrom, double to) {
        BlockPos best = null;
        double nearest = Double.MAX_VALUE;
        int r = (int)Math.ceil(to);

        for (BlockPos toward : BlockPos.betweenClosed(where.offset(-r, -3, -r), where.offset(r, 3, r))) {
            double d3 = Math.sqrt(toward.distSqr(where));
            if (!(d3 < offFrom)
                && !(d3 > to)
                && !(d3 >= nearest)
                && !world3.getBlockState(toward).is(Blocks.COBWEB)
                && world3.getFluidState(toward).isEmpty()
                && Terrain.standable(world3, toward, 1.8)) {
                nearest = d3;
                best = toward.immutable();
            }
        }

        return best;
    }

    static BlockPos inDeeperDarkness(ServerLevel world3, BlockPos near) {
        MineCheck.loadThrough(world3, near);
        BlockPos best = null;
        double nearest = Double.MAX_VALUE;

        for (BlockPos toward : BlockPos.betweenClosed(near.offset(-20, -6, -20), near.offset(20, 6, 20))) {
            double d3 = toward.distSqr(near);
            if (!(d3 >= nearest) && world3.getBlockState(toward.below()).is(Blocks.SCULK) && Terrain.standable(world3, toward, 1.8)) {
                boolean entireArea = true;

                for (BlockPos with : List.of(toward, toward.offset(4, 0, 0), toward.offset(-4, 0, 0), toward.offset(0, 0, 4), toward.offset(0, 0, -4))) {
                    entireArea &= world3.getBiome(with).is(Biomes.DEEP_DARK);
                }

                if (entireArea && !world3.structureManager().getStructureWithPieceAt(toward, BuiltinStructures.ANCIENT_CITY).isValid()) {
                    nearest = d3;
                    best = toward.immutable();
                }
            }
        }

        return best != null ? best : near;
    }

    static BlockPos inTheMiddleCave(ServerLevel world3, BlockPos near) {
        MineCheck.loadThrough(world3, near);
        List<BlockPos> cell2 = new ArrayList<>();

        for (BlockPos toward : BlockPos.betweenClosed(near.offset(-14, -4, -14), near.offset(14, 4, 14))) {
            if (Terrain.standable(world3, toward, 1.8) && world3.getFluidState(toward).isEmpty()) {
                cell2.add(toward.immutable());
            }
        }

        cell2.sort(Comparator.comparingDouble(kx -> kx.distSqr(near)));

        for (BlockPos toward : cell2) {
            if (hugeThere(world3, toward)) {
                int neighborCount = 0;

                for (int dx = -2; dx <= 2; dx += 2) {
                    for (int dz = -2; dz <= 2; dz += 2) {
                        if ((dx != 0 || dz != 0) && hugeThere(world3, toward.offset(dx, 0, dz))) {
                            neighborCount++;
                        }
                    }
                }

                if (neighborCount >= 6) {
                    return toward;
                }
            }
        }

        return near;
    }

    private static boolean hugeThere(ServerLevel world3, BlockPos feet) {
        return Buildings.huge(world3, Vec3.atBottomCenterOf(feet).add(0.0, 1.6, 0.0), null);
    }

    static BlockPos withoutRails(ServerLevel world3, BlockPos near, int to) {
        MineCheck.loadThrough(world3, near);
        BlockPos best = null;
        double nearest = Double.MAX_VALUE;

        for (BlockPos toward : BlockPos.betweenClosed(near.offset(-to, -6, -to), near.offset(to, 6, to))) {
            double d3 = toward.distSqr(near);
            if (!(d3 >= nearest)
                && world3.getBlockState(toward).isAir()
                && world3.getBlockState(toward.above()).isAir()
                && Terrain.standable(world3, toward, 1.8)
                && world3.structureManager().getStructureWithPieceAt(toward, StructureTags.MINESHAFT).isValid()) {
                boolean clean = true;

                for (BlockPos in : BlockPos.betweenClosed(toward.offset(-3, -1, -3), toward.offset(3, 2, 3))) {
                    BlockState s = world3.getBlockState(in);
                    if (s.is(BlockTags.RAILS) || s.is(Blocks.COBWEB) || !world3.getFluidState(in).isEmpty()) {
                        clean = false;
                        break;
                    }
                }

                if (clean) {
                    nearest = d3;
                    best = toward.immutable();
                }
            }
        }

        return best;
    }

    private static void boryaNearby(Check.Scene with, BoryaEntity b) {
        BlockPos you = with.you.blockPosition();
        BlockPos toward = nearby(with.world3, you, 1.0, 3.0);
        if (toward != null) {
            MineCheck.borya(b, toward, with.you.getYRot());
        }
    }

    private static void boryaNearbyNotSawGeode(Check.Scene with, BoryaEntity b) {
        BlockPos you = with.you.blockPosition();
        List<BlockPos> amethyst = new ArrayList<>();

        for (BlockPos toward : BlockPos.betweenClosed(you.offset(-28, -12, -28), you.offset(28, 12, 28))) {
            BlockState s = with.world3.getBlockState(toward);
            if (s.is(Blocks.AMETHYST_BLOCK)
                || s.is(Blocks.BUDDING_AMETHYST)
                || s.is(Blocks.AMETHYST_CLUSTER)
                || s.is(Blocks.LARGE_AMETHYST_BUD)
                || s.is(Blocks.MEDIUM_AMETHYST_BUD)
                || s.is(Blocks.SMALL_AMETHYST_BUD)) {
                amethyst.add(toward.immutable());
            }
        }

        List<BlockPos> cell2 = new ArrayList<>();

        for (BlockPos toward : BlockPos.betweenClosed(you.offset(-3, -3, -3), you.offset(3, 3, 3))) {
            double d3 = Math.sqrt(toward.distSqr(you));
            if (d3 >= 1.0 && d3 <= 3.0 && with.world3.getFluidState(toward).isEmpty() && !with.world3.getBlockState(toward).is(Blocks.COBWEB) && Terrain.standable(with.world3, toward, 1.8)) {
                cell2.add(toward.immutable());
            }
        }

        cell2.sort(Comparator.comparingDouble(kx -> kx.distSqr(you)));

        for (BlockPos toward : cell2) {
            Vec3 eye2 = Vec3.atBottomCenterOf(toward).add(0.0, b.getEyeHeight(), 0.0);
            if (amethyst.stream().noneMatch(a -> sawBorya(with.world3, eye2, a, b))) {
                MineCheck.borya(b, toward, with.you.getYRot());
                return;
            }
        }

        McFriend.LOGGER.warn("ПРОВЕРКА | постройки: жеода впервые — рядом с тобой нет клетки, откуда Боре не видно аметиста; ставлю как всегда");
        boryaNearby(with, b);
    }

    private static boolean sawBorya(ServerLevel world3, Vec3 eye2, BlockPos toward, BoryaEntity b) {
        BlockHitResult ray = world3.clip(new ClipContext(eye2, Vec3.atCenterOf(toward), Block.OUTLINE, Fluid.NONE, b));
        return ray.getType() == Type.MISS || ray.getBlockPos().equals(toward);
    }

    private static void saw(BoryaEntity b, ResourceLocation... what) {
        for (ResourceLocation in : what) {
            b.met().met(in);
        }
    }

    private static void inIron(BoryaEntity b) {
        OpenSkills.opens2("borya", "бой");

        for (String n2 : new String[]{"м1", "м2", "м3", "б1", "б2"}) {
            OpenSkills.opens2("fight", n2);
        }

        b.bag().setItem(0, new ItemStack(Items.IRON_SWORD));
        b.setItemSlot(EquipmentSlot.HEAD, new ItemStack(Items.IRON_HELMET));
        b.setItemSlot(EquipmentSlot.CHEST, new ItemStack(Items.IRON_CHESTPLATE));
        b.setItemSlot(EquipmentSlot.LEGS, new ItemStack(Items.IRON_LEGGINGS));
        b.setItemSlot(EquipmentSlot.FEET, new ItemStack(Items.IRON_BOOTS));
    }

    private static Check.Scene byHome(Check.Scene with) {
        return with.home(HOME).floor(HOME.getX() + 1, HOME.getZ() + 4, 2).acrossPrep(1, b -> HungerCheck.satiety(b, 10.0));
    }

    private static BlockPos onPrepFloor(ServerLevel world3, int x, int z) {
        world3.getChunk(x >> 4, z >> 4);
        return new BlockPos(x, world3.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z), z);
    }

    private static void spawnerOnPrepPlace(ServerLevel world3, BlockPos where, EntityType<?> whose) {
        MineCheck.loadThrough(world3, where);
        if (!world3.getBlockState(where).is(Blocks.SPAWNER)) {
            world3.setBlock(where, Blocks.SPAWNER.defaultBlockState(), 3);
            if (world3.getBlockEntity(where) instanceof SpawnerBlockEntity with) {
                with.setEntityId(whose, world3.getRandom());
            }

            McFriend.LOGGER.info("ПРОВЕРКА | постройки: спавнер {} на месте снова ({})", where.toShortString(), EntityType.getKey(whose));
        }
    }

    private static void screamerOnPrepPlace(ServerLevel world3) {
        MineCheck.loadThrough(world3, SCREAMER);
        BlockState wasThere = world3.getBlockState(SCREAMER);
        if (!wasThere.is(Blocks.SCULK_SHRIEKER)) {
            world3.setBlock(SCREAMER, (BlockState)Blocks.SCULK_SHRIEKER.defaultBlockState().setValue(SculkShriekerBlock.CAN_SUMMON, true), 3);
            McFriend.LOGGER.info("ПРОВЕРКА | постройки: крикун {} на месте снова (был {})", SCREAMER.toShortString(), wasThere);
        }
    }

    private static void stone2(ServerLevel world3) {
        MineCheck.loadThrough(world3, SILVERFISH);
        if (!(world3.getBlockState(SILVERFISH).getBlock() instanceof InfestedBlock)) {
            world3.setBlock(SILVERFISH, Blocks.INFESTED_STONE_BRICKS.defaultBlockState(), 3);
        }
    }

    private static void frameBoxEmpty(ServerLevel world3) {
        MineCheck.loadThrough(world3, FRAME_BOX_GETTING_UP);

        for (int[] r2 : FRAME_BOX) {
            BlockPos toward = b(r2[0], r2[1], r2[2]);
            BlockState s = world3.getBlockState(toward);
            if (s.is(Blocks.END_PORTAL_FRAME) && (Boolean)s.getValue(EndPortalFrameBlock.HAS_EYE)) {
                world3.setBlock(toward, (BlockState)s.setValue(EndPortalFrameBlock.HAS_EYE, false), 3);
            }
        }

        for (BlockPos toward : BlockPos.betweenClosed(5380, -19, -884, 5382, -19, -882)) {
            if (world3.getBlockState(toward).is(Blocks.END_PORTAL)) {
                world3.setBlock(toward, Blocks.AIR.defaultBlockState(), 3);
            }
        }
    }

    private static void give(Check.Scene with, Item what, int howMany) {
        with.you.getInventory().add(new ItemStack(what, howMany));
    }

    /**
     * Испытательных ключей в 1.20.1 нет: предмет берётся по имени из реестра,
     * а если его там нет — пусто, сцена просто ничего не даёт.
     */
    private static Item trialKey(String name) {
        return BuiltInRegistries.ITEM.getOptional(new ResourceLocation(name)).orElse(Items.AIR);
    }

    private static boolean fit(Check.Scene with, BlockPos toward, String what) {
        if (toward != null) {
            return true;
        }

        McFriend.LOGGER.warn("ПРОВЕРКА | постройки: места для «{}» не нашлось", what);
        with.you.displayClientMessage(Component.literal("Сцена «" + what + "»: места не нашлось."), false);
        return false;
    }

    static void portal(ServerLevel world3, BlockPos lower, Axis axis) {
        Direction along = axis == Axis.X ? Direction.EAST : Direction.SOUTH;

        for (int i = -1; i <= 2; i++) {
            for (int h = -1; h <= 3; h++) {
                boolean frameBox = i == -1 || i == 2 || h == -1 || h == 3;
                world3.setBlock(lower.relative(along, i).above(h), frameBox ? Blocks.OBSIDIAN.defaultBlockState() : Blocks.AIR.defaultBlockState(), 2);
            }
        }

        BlockState fire = (BlockState)Blocks.NETHER_PORTAL.defaultBlockState().setValue(NetherPortalBlock.AXIS, axis);

        for (int i = 0; i <= 1; i++) {
            for (int h = 0; h <= 2; h++) {
                world3.setBlock(lower.relative(along, i).above(h), fire, 18);
            }
        }
    }

    private static void returnAndCaught(Check.Scene with) {
        BlockPos farAway = onPrepFloor(with.world3, SH_93_PLACE.getX(), SH_93_PLACE.getZ());
        if (with.world3.getFluidState(farAway).isEmpty() && with.world3.getFluidState(farAway.below()).isEmpty()) {
            with.home(HOME).floor(farAway.getX(), farAway.getZ(), 2).behindByYou().acrossPrep(1, b -> HungerCheck.satiety(b, 10.0));
            portal(with.world3, onPrepFloor(with.world3, farAway.getX(), farAway.getZ() + 3), Axis.X);
        } else {
            fit(with, null, "Постройки: вернулся и догнал, место в 300 блоках от домика (" + farAway.toShortString() + ") в воде");
        }
    }

    private static void farOffFromHome(Check.Scene with) {
        BlockPos farAway = onPrepFloor(with.world3, SH_93_PLACE.getX(), SH_93_PLACE.getZ());
        if (with.world3.getFluidState(farAway).isEmpty() && with.world3.getFluidState(farAway.below()).isEmpty()) {
            with.home(HOME).floor(farAway.getX(), farAway.getZ(), 2).behindByYou().acrossPrep(1, b -> HungerCheck.satiety(b, 10.0)).acrossPrep(600, b -> {
                BlockPos you = onPrepFloor(with.world3, HOME.getX() + 1, HOME.getZ() + 6);
                with.you.teleportTo(with.world3, you.getX() + 0.5, you.getY(), you.getZ() + 0.5, 0.0F, 10.0F);
                b.teleportTo(you.getX() + 2.5, onPrepFloor(with.world3, you.getX() + 2, you.getZ()).getY(), you.getZ() + 0.5);
                McFriend.LOGGER.info("ПРОВЕРКА | постройки: далеко от дома — через 30 с вы оба у домика, {}", you.toShortString());
            });
        } else {
            fit(with, null, "Постройки: далеко от дома, место в 300 блоках от домика (" + farAway.toShortString() + ") в воде");
        }
    }

    static BlockPos room(ServerLevel world3) {
        world3.getChunk(287, -207);
        int top = world3.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, 4600, -3300);
        int y = Math.max(-50, top - 30);
        BlockState stone2 = (y < 0 ? Blocks.DEEPSLATE : Blocks.STONE).defaultBlockState();

        for (BlockPos toward : BlockPos.betweenClosed(4596, y - 3, -3304, 4604, y + 4, -3296)) {
            world3.setBlock(toward, stone2, 2);
        }

        for (BlockPos toward : BlockPos.betweenClosed(4598, y, -3302, 4602, y + 2, -3298)) {
            world3.setBlock(toward, Blocks.AIR.defaultBlockState(), 2);
        }

        trickle(world3, 4598, y, (y < 0 ? Blocks.DEEPSLATE_GOLD_ORE : Blocks.GOLD_ORE).defaultBlockState(), Blocks.LAVA.defaultBlockState());
        trickle(world3, 4602, y, (y < 0 ? Blocks.DEEPSLATE_IRON_ORE : Blocks.IRON_ORE).defaultBlockState(), Blocks.WATER.defaultBlockState());
        return new BlockPos(4600, y, -3300);
    }

    private static void trickle(ServerLevel world3, int x, int y, BlockState ore, BlockState liquid) {
        world3.setBlock(new BlockPos(x, y + 1, -3297), ore, 2);
        BlockState falls = (BlockState)liquid.setValue(LiquidBlock.LEVEL, 8);

        for (int yy = y - 1; yy <= y + 2; yy++) {
            world3.setBlock(new BlockPos(x, yy, -3298), falls, 2);
        }

        world3.setBlock(new BlockPos(x, y + 3, -3298), liquid, 3);
    }

    private static void oreUnderLava(Check.Scene with) {
        BlockPos floor2 = room(with.world3);
        there(with, floor2.offset(0, 0, -1), 0.0F).behindByYou().then(b -> MineCheck.borya(b, floor2.offset(1, 0, -1), 0.0F));
    }

    private static void runFromAfar(Check.Scene with) {
        there(with, onPrepFloor(with.world3, 4366, -2892), 180.0F).behindByYou().then(b -> {
            BlockPos there2 = onPrepFloor(with.world3, 4273, -3361);
            b.teleportTo(there2.getX() + 0.5, there2.getY(), there2.getZ() + 0.5);
            b.onFootTowardYou();
        });
    }

    private static void portalAroundBorya(Check.Scene with) {
        int x = HOME.getX() + 1;
        int z = HOME.getZ() + 4;
        int bX = x - 2;
        byHome(with).then(b -> {
            BlockPos feet = onPrepFloor(with.world3, bX, z);
            portal(with.world3, feet.west(), Axis.X);
            b.teleportTo(bX + 0.5, feet.getY(), z + 0.5);
        });
    }

    private static void dragon(Check.Scene with) {
        byHome(with).acrossPrep(40, b -> {
            ServerLevel edge = with.world3.getServer().getLevel(Level.END);
            if (edge != null) {
                edge.getChunk(0, 0);
                int y = edge.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, 0, 8);
                with.you.teleportTo(edge, 0.5, y, 8.5, 180.0F, 0.0F);
                if (edge.getEntities(EntityType.ENDER_DRAGON, d3 -> d3.isAlive()).isEmpty()) {
                    EntityType.ENDER_DRAGON.spawn(edge, new BlockPos(0, y + 30, 0), MobSpawnType.COMMAND);
                }
            }
        });
    }

    private static void spider(Check.Scene with) {
        BlockPos you = withoutRails(with.world3, MINE_FIRST_TIME, 24);
        if (fit(with, you, "паутина")) {
            there(with, you, 0.0F).behindByYou().inHand(Items.COBWEB).then(b -> {
                BlockPos toward = nearby(with.world3, you, 1.0, 2.0);
                if (toward != null) {
                    MineCheck.borya(b, toward, 0.0F);
                }

                saw(b, Lines.MINE_ABANDONED);
            });
            give(with, Items.COBWEB, 3);
        }
    }

    private static void spawnerSpider(Check.Scene with) {
        spawnerOnPrepPlace(with.world3, SPAWNER_SPIDER, EntityType.CAVE_SPIDER);
        BlockPos you = nearby(with.world3, SPAWNER_SPIDER, 8.0, 10.0);
        if (fit(with, you, "спавнер пещерных пауков")) {
            there(with, you, 0.0F).behindByYou().inHand(Items.IRON_PICKAXE).then(b -> {
                boryaNearby(with, b);
                saw(b, Lines.MINE_ABANDONED);
            });
        }
    }

    private static void dungeon(Check.Scene with, boolean pickaxe) {
        spawnerOnPrepPlace(with.world3, DUNGEON, EntityType.ZOMBIE);
        Check.Scene place3 = there(with, DUNGEON_GETTING_UP, -90.0F).behindByYou();
        if (pickaxe) {
            place3.inHand(Items.IRON_PICKAXE);
        }

        place3.then(b -> {
            boryaNearby(with, b);
            inIron(b);
        });
    }

    private static void warden(Check.Scene with) {
        screamerOnPrepPlace(with.world3);
        there(with, SCREAMER_GETTING_UP, 180.0F).behindByYou().then(b -> {
            boryaNearby(with, b);
            saw(b, Lines.MINE_DARKNESS, Lines.MINE_CITY, Lines.MINE_SCREAMER);
        });
    }

    private static void trial(Check.Scene with, BlockPos spawner) {
        MineCheck.loadThrough(with.world3, spawner);
        BlockPos you = nearby(with.world3, spawner, 15.0, 17.0);
        if (fit(with, you, "испытание")) {
            there(with, you, 0.0F).behindByYou().then(b -> {
                boryaNearby(with, b);
                saw(b, Lines.MINE_HALL);
            });
        }
    }

    public static void cave(Check.Scene with, BlockPos where, boolean tree, boolean deeper) {
        ServerLevel world3 = with.world3;
        MineCheck.loadThrough(world3, where);
        int top = world3.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, where.getX(), where.getZ());
        Check.Scene place3 = there(with, where, 0.0F);
        place3.behindByYou().then(b -> {
            boryaNearby(with, b);

            for (int i = 0; i < b.bag().getContainerSize(); i++) {
                b.bag().setItem(i, ItemStack.EMPTY);
            }

            b.bag().setItem(0, new ItemStack(Items.STONE_PICKAXE));
            b.bag().setItem(1, new ItemStack(Items.DIRT, 16));
            if (tree) {
                b.bag().setItem(2, new ItemStack(Items.IRON_AXE));
            }

            if (deeper) {
                HungerCheck.satiety(b, 4.0);
            }

            McFriend.LOGGER.info("ПРОВЕРКА | пещера {}: ниже рельефа на {}", where.toShortString(), top - where.getY());
        });
    }

    private static void temple(Check.Scene with) {
        MineCheck.loadThrough(with.world3, SLAB);
        if (!with.world3.getBlockState(SLAB).is(Blocks.STONE_PRESSURE_PLATE)) {
            fit(with, null, "плита в храме: плиты на месте нет");
        } else {
            there(with, SLAB.offset(-1, 0, -1), 0.0F).behindByYou().then(b -> MineCheck.borya(b, SLAB.offset(1, 0, 1), 180.0F));
        }
    }
}
