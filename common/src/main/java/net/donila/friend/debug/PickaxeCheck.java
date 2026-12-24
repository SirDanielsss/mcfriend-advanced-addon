package net.donila.friend.debug;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Consumer;
import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.home.HomeMemory;
import net.donila.friend.home.Placed;
import net.donila.friend.item.FormerOwnerPickaxe;
import net.donila.friend.move.Terrain;
import net.donila.friend.skills.BoryaProgress;
import net.donila.friend.skills.FightProgress;
import net.donila.friend.skills.MineProgress;
import net.donila.friend.skills.OpenSkills;
import net.donila.friend.talk.Lines;
import net.donila.friend.task.Foe;
import net.donila.friend.task.Underground;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.Container;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Skeleton;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.entity.projectile.Arrow;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.Unbreakable;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.level.levelgen.Heightmap.Types;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public final class PickaxeCheck {
    static final List<BlockPos> WALL = List.of(
        b(4414, 44, -3097),
        b(4415, 44, -3097),
        b(4416, 44, -3097),
        b(4417, 44, -3097),
        b(4418, 44, -3097),
        b(4416, 44, -3098),
        b(4417, 44, -3098),
        b(4418, 44, -3098),
        b(4414, 45, -3097),
        b(4415, 45, -3097),
        b(4416, 45, -3097),
        b(4415, 43, -3097),
        b(4416, 43, -3097),
        b(4417, 43, -3097),
        b(4418, 43, -3097),
        b(4415, 43, -3098),
        b(4416, 43, -3098),
        b(4417, 43, -3098),
        b(4418, 43, -3098)
    );
    static final List<BlockPos> HEIGHT = List.of(
        b(4390, 34, -3117),
        b(4388, 34, -3116),
        b(4390, 34, -3116),
        b(4389, 35, -3118),
        b(4388, 35, -3117),
        b(4389, 35, -3117),
        b(4390, 35, -3117),
        b(4389, 35, -3116),
        b(4390, 35, -3116)
    );
    static final BlockPos LAVA_COAL = b(4275, 16, -3167);
    static final BlockPos BEHIND_STONE_COAL = b(4392, 25, -3064);
    static final BlockPos WATER_COAL = b(4172, 29, -3150);
    static final BlockPos DEEPER2 = b(4401, 29, -3103);
    static final List<BlockPos> IRON = List.of(b(4397, 26, -3097), b(4397, 26, -3096), b(4397, 27, -3097), b(4397, 27, -3096));
    static final List<BlockPos> LAPIS = List.of(b(4364, 28, -3137), b(4365, 28, -3137));
    static final BlockPos LAPIS_YOU = b(4366, 24, -3135);
    static final BlockPos LAPIS_BORYA = b(4365, 26, -3141);
    static final List<BlockPos> GOLD = List.of(b(4404, 8, -3092), b(4403, 8, -3092), b(4403, 8, -3091), b(4404, 8, -3091), b(4404, 9, -3091));
    static final BlockPos RED_DEEPER = b(4401, 7, -3093);
    static final BlockPos RED = b(4402, 7, -3093);
    static final BlockPos GOLD_YOU = b(4404, 7, -3097);
    static final BlockPos GOLD_BORYA = b(4405, 8, -3094);
    static final BlockPos RED_BORYA = b(4400, 7, -3095);
    static final List<BlockPos> DIAMOND = List.of(b(4440, -14, -3079), b(4440, -14, -3078), b(4439, -14, -3078));
    static final BlockPos DIAMOND_YOU = b(4442, -12, -3082);
    static final BlockPos DIAMOND_BORYA = b(4439, -12, -3080);
    static final BlockPos EMERALD = b(4249, 0, -3089);
    static final BlockPos EMERALD_YOU = b(4249, -2, -3084);
    static final BlockPos EMERALD_BORYA = b(4249, -3, -3086);
    static final BlockPos HEIGHT_YOU = b(4386, 27, -3117);
    static final BlockPos LAVA_YOU = b(4280, 16, -3167);
    static final BlockPos HOME = b(4423, 0, -3103);
    static final List<BlockPos> CORNER_NICHE = List.of(b(4418, 44, -3097), b(4418, 43, -3097));
    static final BlockPos NICHE_YOU = b(4412, 43, -3101);
    static final BlockPos NICHE_BORYA = b(4414, 43, -3099);
    private static final String[] NICHE = new String[]{
        "#######",
        "#######",
        "##.####",
        "#######",
        "#######",
        "..#####",
        "...##.#",
        "##.##C.",
        "#######",
        "#######",
        "....###",
        "......#",
        "...##C#",
        "#..####",
        "#######",
        "....###",
        "...####",
        ".....##",
        "#.#####",
        "#######",
        "....###",
        "..###?#",
        "#######",
        "#######",
        "#######"
    };
    static final BlockPos ROOM = b(4401, 40, -3145);
    static final BlockPos ROOM_YOU = ROOM.offset(21, 1, 2);
    static final BlockPos ROOM_BORYA = ROOM.offset(7, 1, 2);
    static final BlockPos ROOM_WALL = ROOM.offset(10, 2, 2);
    private static final String[] ROOM_PLAN = new String[]{
        "########################",
        "#.........W............#",
        "#.........W............#",
        "#.........W............#",
        "#.###########.##########",
        "#.###########.##########",
        "#.###########.##########",
        "#.###########.##########",
        "#.###########.##########",
        "#.###########.##########",
        "#.###########.##########",
        "#.............##########",
        "########################"
    };
    static final BlockPos ROOM_ORE = ROOM.offset(13, 2, 0);
    static final BlockPos ROOM_YOU_BY_ORE = ROOM.offset(19, 1, 2);
    static final BlockPos ROOM_BORYA_BY_ORE = ROOM.offset(13, 1, 2);
    static final List<BlockPos> ABOVE_WALL_COAL = List.of(b(4415, 52, -3100), b(4414, 51, -3101), b(4415, 51, -3100));
    static final BlockPos ABOVE_WALL_YOU = b(4424, 45, -3109);
    static final BlockPos ABOVE_WALL_BORYA = b(4421, 44, -3109);
    private static final String[] ABOVE_WALL = new String[]{
        ".........",
        ".........",
        ".........",
        ".........",
        ".........",
        "........#",
        ".......##",
        "...######",
        "....CC.##",
        ".........",
        ".........",
        ".........",
        ".........",
        ".........",
        ".........",
        "........#",
        ".....####",
        ".......##",
        ".........",
        ".........",
        ".........",
        ".........",
        ".........",
        ".........",
        "........#",
        ".....####",
        "....#####",
        ".........",
        ".........",
        ".........",
        ".........",
        ".........",
        ".........",
        "........#",
        ".....####",
        "...###M##",
        ".........",
        ".........",
        ".........",
        ".........",
        ".........",
        ".........",
        "#.......#",
        ".########",
        "ii###MMM#",
        ".........",
        ".........",
        ".........",
        ".........",
        ".........",
        "........#",
        "ii.....##",
        "ii#######",
        "iii###MM#",
        "........#",
        ".........",
        ".........",
        ".........",
        "........d",
        ".......#d",
        "iii#####d",
        "iii######",
        "iii######",
        ".......#a",
        ".......#a",
        ".......##",
        ".......##",
        "......##d",
        "..i#####d",
        "iii#####d",
        "iii######",
        "iii######",
        "......aaa",
        "......aaa",
        "......aaa",
        ".....aa##",
        "..#..####",
        "iiC..####",
        "ii#C#####",
        "iii###aaa",
        "iii###aaa",
        "...aaaaaa",
        "...aaaaaa",
        "...aaaaaa",
        "..aa.aaaa",
        "##a..aaa#",
        "i##..####",
        "i##C#aaaa",
        "ii###aaaa",
        "ii###aaaa",
        ".ddaaaaaa",
        ".ddaaaaaa",
        "dd.aaaaaa",
        "ddaaaaaaa",
        "daaaaaaa#",
        "d#aaaaaaa",
        "#####aaaa",
        "d###aaaaa",
        "i###aaaaa"
    };
    static final BlockPos RAIN_TREE = new BlockPos(4590, 66, -3095);
    static final int ARROW_X = 4650;
    static final int ARROW_Z = -3082;
    private static Skeleton arrow2;
    static final int RUN_X = 4712;
    static final int RUN_Z = -3169;
    static final BlockPos RUN_HOME = b(4718, 0, -3162);
    static final BlockPos RUN_BED = b(4712, 0, -3166);
    static final BlockPos SUMMARY_ORE = b(4414, 51, -3101);
    static final BlockPos SUMMARY_POCKET = b(4415, 51, -3101);
    static final int LEDGE_STEP_X = 4653;
    static final int LEDGE_STEP_Z = -3094;
    static final List<BlockPos> LAVA_ORE_VEIN = List.of(
        b(4275, 16, -3167),
        b(4274, 17, -3166),
        b(4275, 17, -3166),
        b(4275, 17, -3165),
        b(4275, 18, -3167),
        b(4274, 18, -3166),
        b(4275, 18, -3166),
        b(4274, 18, -3165),
        b(4275, 18, -3165),
        b(4275, 18, -3164)
    );
    static final BlockPos LAVA_PIT = b(4276, 16, -3167);
    static final BlockPos DRIPPED_LAVA = b(4402, 34, -3103);
    public static final List<Check.Entry> ITEM = List.of(
        new Check.Entry(
            "Кирки: кирка хозяйки в мешке",
            "Ты у домика, Боря рядом, у него мешок, как у нового Бори. Нажми Shift и правую кнопку по Боре: откроется его мешок. Наведи на кирку в ячейке кирки.",
            "Там деревянная кирка «Кирка прежней хозяйки», под названием серым: «Досталась Боре от прежней хозяйки. Совсем старая.». Полоска прочности на двух третях.",
            with -> with.floor(HOME.getX() + 1, HOME.getZ() + 4, 2).acrossPrep(1, b -> {
                notCan();
                sack(b, 40, 10.0);
            })
        ),
        new Check.Entry(
            "Кирки: учёба, миг",
            "Ты и Боря в глубокой пещере, «Иди за мной» включена. Боря ещё не умеет копать, но почти научился: осталось 10 секунд вместе. Стой рядом и смотри на него.",
            "Боря останавливается, рукой перед собой держит старую кирку и глядит на неё, говорит про кирку (например «Кажется, я понял, как это делается!»). Вокруг него зелёные искры и звук, как при новом уровне, над панелью «Боря: уровень шахты 1», в чате зелёным «У Бори открылся навык владения киркой». Договорил: у тебя само открывается окно шахты, «Деревянная кирка» вспыхивает и берётся сама, за ней на глазах открывается цепь. Пока окно открыто, Боря не копает. Закрой окно: тогда он идёт к углю на стене, встаёт к нему близко и копает.",
            with -> byOre(with, WALL.get(0), 5.0, 8.0, b -> {
                coal(with.world3, WALL);
                notCan();
                MineProgress.inPlaceBecame(11800L);
                MineProgress.plusOre("уголь");
                MineProgress.plusOre("железо");
                sack(b, 40, 10.0);
            })
        ),
        new Check.Entry(
            "Кирки: учёба, руда, что он показал",
            "Ты и Боря в глубокой пещере у стены с железом. Боря ещё не умеет копать; вместе в шахте вы уже 11 минут, одну руду (уголь) он тебе уже показывал, а ты добыл. У тебя каменная кирка. Стой и смотри: он покажет железо на стене перед тобой. Тогда сам добудь это железо.",
            "Боря говорит про железо на стене. Ты добыл железо, и тут же Боря учится: стоп, кирка хозяйки перед собой, фраза, в чате надпись, окно шахты само.",
            with -> byOre(with, IRON.get(0), 3.0, 6.0, b -> {
                iron(with.world3);
                notCan();
                MineProgress.inPlaceBecame(13200L);
                MineProgress.plusOre("уголь");
                sack(b, 40, 10.0);
                with.you.getInventory().add(new ItemStack(Items.STONE_PICKAXE));
            })
        ),
        new Check.Entry(
            "Кирки: учёба, 30 минут",
            "Ты и Боря в глубокой пещере. Боря не умеет копать, руды ты при нём не добывал, но вместе в шахте вы уже почти 30 минут. Стой рядом 10 секунд.",
            "Боря учится сам, без руды: стоп, кирка хозяйки перед собой, фраза, в чате надпись, окно шахты.",
            with -> byOre(with, WALL.get(0), 5.0, 8.0, b -> {
                coal(with.world3, WALL);
                notCan();
                MineProgress.inPlaceBecame(35800L);
                sack(b, 40, 10.0);
            })
        ),
        new Check.Entry(
            "Кирки: окно шахты, «Скоро»",
            "Ты у домика. Боря умеет копать, у него второй уровень шахты и одно очко. Нажми K и открой «Шахту». Наведи на «Находки», потом нажми на них.",
            "В подсказке внизу серым: «Скоро». Нажал: глухой звук, навык не берётся, очко осталось. «Деревянная кирка» взята.",
            with -> with.floor(HOME.getX() + 1, HOME.getZ() + 4, 2).acrossPrep(1, b -> {
                can(true);
                MineProgress.plusLevelN();
                sack(b, 40, 10.0);
            })
        ),
        new Check.Entry(
            "Кирки: первый уголь",
            "Ты и Боря в глубокой пещере, на стене перед вами уголь. Боря умеет копать, но угля сам ещё ни разу не добывал. Стой и смотри.",
            "Боря идёт к углю и бьёт его киркой хозяйки, как бил бы ты деревянной: замах, стук, крошка, трещины. Уголь пропал и сразу у Бори. После первого блока берёт уголь рукой перед собой, глядит на него и радуется («У меня получилось!» или похоже). Договорил: копает дальше. У угля встаёт близко, как встал бы ты.",
            with -> byOre(with, WALL.get(0), 5.0, 8.0, b -> {
                coal(with.world3, WALL);
                can(false);
                sack(b, 40, 10.0);
            })
        ),
        new Check.Entry(
            "Кирки: жила до конца, ты ушёл",
            "Ты и Боря в глубокой пещере, на стене большая жила угля. Боря умеет копать. Когда он начнёт бить уголь, уйди от Бори дальше 25 блоков (по пещере или наверх) и жди там.",
            "Боря копает жилу, хотя ты ушёл; на тебя не оглядывается, молчит. С мига, как ты ушёл дальше 24 блоков, у него ещё 30 секунд. Жила кончилась или 30 секунд прошли: бросает её, что жила кончилась, не говорит. Дальше идёт к тебе; есть рядом с тобой другой уголь, может взять и его.",
            with -> byOre(with, WALL.get(0), 5.0, 8.0, b -> {
                coal(with.world3, WALL);
                can(true);
                sack(b, 40, 10.0);
            })
        ),
        new Check.Entry(
            "Кирки: уголь высоко",
            "Ты и Боря в глубокой пещере, уголь в потолке, высоко над полом. Боря умеет копать, у него земля. Стой и смотри.",
            "Боря сам строит к углю: ставит блоки мостиком и столбиком, как когда идёт за тобой, и бьёт уголь, как только достал. Берёт все девять блоков. Потом спускается к тебе. Отдельного столбика под углём он больше не ставит и не разбирает.",
            with -> there(with, HEIGHT_YOU, HEIGHT.get(0), b -> {
                coal(with.world3, HEIGHT);
                can(true);
                sack(b, 40, 10.0);
            })
        ),
        new Check.Entry(
            "Кирки: уголь у лавы",
            "Ты и Боря в глубокой пещере. В полу уголь, а вплотную к нему ямка с лавой, её видно. Боря умеет копать. Стой и смотри, в ямку не наступай.",
            "Уголь Боря не трогает. Поворачивается к нему и говорит, что там лава и он не станет рисковать. «Над лавой» не говорит: лава сбоку.",
            with -> inDeeper(with, b -> {
                coalAtPit(with.world3);
                can(true);
                sack(b, 40, 10.0);
            })
        ),
        new Check.Entry(
            "Кирки: большая жила, ты рядом",
            "Ты и Боря в глубокой пещере у стены с большой жилой угля. Боря умеет копать. Стой рядом и смотри минуту.",
            "Боря выкапывает жилу целиком: пока ты рядом, через 30 секунд её не бросает.",
            with -> byOre(with, WALL.get(0), 5.0, 8.0, b -> {
                coal(with.world3, WALL);
                can(true);
                sack(b, 40, 10.0);
            })
        ),
        new Check.Entry(
            "Кирки: уголь за нишей",
            "Ты и Боря в глубокой пещере у стены. В углу стены два угля, а вплотную к ним только узкая ниша: вход в неё высотой в 1 блок. Боря умеет копать. Стой рядом и смотри.",
            "Верхний уголь Боря сразу выкапывает с того места, откуда достаёт, в нишу за ним не лезет. Нижний достать можно только из ниши: к нему Боря прокапывает ход и выкапывает. По 12 секунд на месте не стоит.",
            with -> {
                MineCheck.loadThrough(with.world3, CORNER_NICHE.get(0));
                aboveWallWithoutCorner(with.world3);
                niche(with.world3);
                byOreThere(with, CORNER_NICHE.get(0), NICHE_YOU, NICHE_BORYA, b -> {
                    can(true);
                    sack(b, 40, 10.0);
                });
            }
        ),
        new Check.Entry(
            "Кирки: кирка хозяйки ломается посреди жилы",
            "Ты и Боря в глубокой пещере у стены с большой жилой угля. Боря умеет копать, в кирке хозяйки осталось 15 блоков, есть запасная деревянная. Стой рядом и смотри минуту.",
            "Посреди жилы кирка хозяйки ломается. Боря стоит не меньше 3 секунд и грустит, потом копает запасной и выкапывает жилу до конца. Новую кирку у тебя не просит.",
            with -> byOre(with, WALL.get(0), 5.0, 8.0, b -> {
                coal(with.world3, WALL);
                can(true);
                sack(b, 15, 10.0);
                b.bag().setItem(37, new ItemStack(Items.WOODEN_PICKAXE));
            })
        ),
        new Check.Entry(
            "Кирки: за тобой сквозь стенку",
            "Ты и Боря в каменной комнате под землёй, между вами каменная стенка в 1 блок. Обход есть, но длинный: коридор вокруг, 34 шага. У Бори кирка хозяйки, «Иди за мной» включена. Стой и смотри на стенку.",
            "Боря подходит к стенке, пробивает в ней проход киркой, проходит к тебе и встаёт блоках в шести. На всё секунд 5. В обход не бежит.",
            with -> inRoom(with, PickaxeCheck.Wall.STONE, b -> {
                can(true);
                sack(b, 40, 10.0);
            })
        ),
        new Check.Entry(
            "Кирки: стенка с проходом",
            "Та же комната, но в стенке сбоку есть проход. У Бори кирка хозяйки, «Иди за мной» включена. Стой и смотри.",
            "Боря идёт к тебе через проход и встаёт блоках в шести. Стенку не ломает: пешком тут быстрее.",
            with -> inRoom(with, PickaxeCheck.Wall.PASSAGE_WAY, b -> {
                can(true);
                sack(b, 40, 10.0);
            })
        ),
        new Check.Entry(
            "Кирки: стенка из твоих блоков",
            "Та же комната, но стенка из булыжника, который поставил ты. У Бори кирка хозяйки, «Иди за мной» включена. Стой и смотри: Боря появится из коридора слева впереди.",
            "Твою стенку Боря не трогает и камень рядом не роет. Бежит в обход по коридору и выходит из него слева впереди, секунд через 7.",
            with -> inRoom(with, PickaxeCheck.Wall.YOUR, b -> {
                can(true);
                sack(b, 40, 10.0);
            })
        ),
        new Check.Entry(
            "Кирки: без кирки, стенка из камня",
            "Та же комната, стенка каменная, а кирки у Бори нет. «Иди за мной» включена. Стой и смотри: Боря появится из коридора слева впереди.",
            "Камень рукой Боря не ломает. Бежит в обход по коридору и выходит из него слева впереди, секунд через 7.",
            with -> inRoom(with, PickaxeCheck.Wall.STONE, b -> {
                can(true);
                sack(b, 0, 10.0);
            })
        ),
        new Check.Entry(
            "Кирки: без кирки, стенка из земли",
            "Та же комната, стенка из земли, а кирки у Бори нет. «Иди за мной» включена. Стой и смотри на стенку.",
            "Землю Боря прокапывает рукой, проходит сквозь стенку к тебе и встаёт блоках в шести. На всё секунд 5. В обход не бежит.",
            with -> inRoom(with, PickaxeCheck.Wall.GROUND, b -> {
                can(true);
                sack(b, 0, 10.0);
            })
        ),
        new Check.Entry(
            "Кирки: каменная кирка в окне",
            "Ты у домика. Боря умеет копать, у него второй уровень шахты и одно очко. Нажми K и открой «Шахту». Нажми на «Каменная и золотая кирка».",
            "Навык берётся: загорается, очко потрачено.",
            with -> with.floor(HOME.getX() + 1, HOME.getZ() + 4, 2).acrossPrep(1, b -> {
                can(true);
                MineProgress.plusLevelN();
                sack(b, 40, 10.0);
            })
        ),
        new Check.Entry(
            "Кирки: уголь старой киркой, железо каменной",
            "Ты и Боря в каменной комнате. В стене перед Борей два угля и два железа. Навык «Каменная и золотая кирка» взят, у Бори кирка хозяйки и каменная кирка. Стой и смотри, какая кирка у него в руке.",
            "Уголь Боря бьёт старой киркой хозяйки, железо каменной: кирка в руке меняется. Выкапывает всё, 2 угля и 2 железа.",
            with -> inRoomOre(
                with,
                Map.of(
                    ROOM.offset(11, 2, 0),
                    Blocks.COAL_ORE,
                    ROOM.offset(12, 2, 0),
                    Blocks.COAL_ORE,
                    ROOM.offset(14, 2, 0),
                    Blocks.IRON_ORE,
                    ROOM.offset(15, 2, 0),
                    Blocks.IRON_ORE
                ),
                b -> {
                    canStone(true, true);
                    sack(b, 40, 10.0);
                    b.bag().setItem(37, new ItemStack(Items.STONE_PICKAXE));
                }
            )
        ),
        new Check.Entry(
            "Кирки: первое железо",
            "Ты и Боря в глубокой пещере, на стене перед вами железо: настоящая жила. Боря умеет каменной киркой, она у него есть, но железа он сам ещё ни разу не добывал. Стой и смотри.",
            "Боря выкапывает первый блок железа, берёт кусок в левую руку, смотрит на него и говорит одну фразу, например «Железо! Настоящее!». Договорил: кусок из левой руки пропал, в правой снова кирка, и он докапывает жилу. В конце левая рука пустая, в правой кирка.",
            with -> byOre(with, IRON.get(0), 3.0, 6.0, b -> {
                oreVein(with.world3, IRON, Blocks.IRON_ORE);
                canStone(false, true);
                sack(b, 0, 10.0);
                b.bag().setItem(27, new ItemStack(Items.STONE_PICKAXE));
            })
        ),
        new Check.Entry(
            "Кирки: первый лазурит",
            "Ты и Боря в настоящей пещере: ты внизу, Боря выше, на уступе перед тобой. Лазурит наверху, в своде между вами: два блока, подними взгляд. Боря умеет каменной киркой, она у него есть, но лазурита он сам ещё ни разу не добывал. Стой и смотри.",
            "Боря подходит под лазурит, выкапывает первый блок, берёт лазурит в левую руку, смотрит на него и говорит одну фразу, например «Синий! Смотри, какой синий!». Договорил: лазурит из левой руки пропал, в правой снова кирка, и он докапывает второй блок. Левая рука пустая. Потом Боря может взять железо и уголь рядом: это уже не проверка.",
            with -> byOreThere(with, LAPIS.get(0), LAPIS_YOU, LAPIS_BORYA, b -> {
                oreVein(with.world3, LAPIS, Blocks.LAPIS_ORE);
                canStone(true, false);
                sack(b, 0, 10.0);
                b.bag().setItem(27, new ItemStack(Items.STONE_PICKAXE));
            })
        ),
        new Check.Entry(
            "Кирки: золото каменной не взять",
            "Ты и Боря в каменной комнате, в стене перед Борей золото. Боря умеет каменной киркой, она у него есть. Стой и смотри полминуты.",
            "Золото Боря не копает: каменная кирка его не берёт. Смотрит на него и говорит тебе про золото.",
            with -> inRoomOre(with, Map.of(ROOM_ORE, Blocks.GOLD_ORE), b -> {
                canStone(true, true);
                sack(b, 0, 10.0);
                b.bag().setItem(27, new ItemStack(Items.STONE_PICKAXE));
            })
        ),
        new Check.Entry(
            "Кирки: навык есть, каменной кирки нет",
            "Ты и Боря в глубокой пещере, на стене перед вами железо. Навык «Каменная и золотая кирка» взят, но у Бори только кирка хозяйки. Стой и смотри полминуты.",
            "Железо Боря не копает. Смотрит на него и говорит: «Ну вот, железо на стене. И где каменная кирка, когда она нужна?» В сцене звучит именно эта фраза, исправленная; в игре она одна из пятнадцати.",
            with -> byOre(with, IRON.get(0), 3.0, 6.0, b -> {
                oreVein(with.world3, IRON, Blocks.IRON_ORE);
                canStone(true, true);
                Underground.hintNow = true;
                sack(b, 40, 10.0);
                onlyWellThenHere(b);
            })
        ),
        new Check.Entry(
            "Кирки: железная кирка и удача в окне",
            "Ты у домика. Боря умеет копать, «Каменная и золотая кирка» взята, у тебя 4 очка шахты. Нажми K и открой «Шахту». Возьми «Железную кирку», потом «Удачу I», потом «Алмазную кирку» и «Удачу II».",
            "«Железная кирка» и «Удача I» берутся. После них ломается замок стенки, и берутся «Алмазная кирка» и «Удача II». «Незеритовая кирка» и «Удача III» за следующей стенкой: «Откроется позже». На «Находках»: «Скоро».",
            with -> with.floor(HOME.getX() + 1, HOME.getZ() + 4, 2).acrossPrep(1, b -> {
                can(true);
                stone(true);

                for (int i = 0; i < 4; i++) {
                    MineProgress.plusLevelN();
                }

                sack(b, 40, 10.0);
            })
        ),
        new Check.Entry(
            "Кирки: первое золото",
            "Ты и Боря в глубокой пещере, в стене перед вами золото: настоящая жила. Боря умеет железной киркой, она у него есть, но золота он сам ещё ни разу не добывал. Стой и смотри.",
            "Боря выкапывает первый блок золота, берёт кусок в левую руку, смотрит на него и говорит одну фразу, например «Золото! Настоящее золото!». Договорил: кусок из левой руки пропал, и он докапывает жилу. Потом может взять и красную руду рядом: это уже не проверка.",
            with -> byOreThere(with, GOLD.get(0), GOLD_YOU, GOLD_BORYA, b -> {
                oreVein(with.world3, GOLD, Blocks.GOLD_ORE);
                red(with.world3);
                canIron("красная", "алмаз", "изумруд");
                sack(b, 0, 10.0);
                b.bag().setItem(27, new ItemStack(Items.IRON_PICKAXE));
            })
        ),
        new Check.Entry(
            "Кирки: первая красная пыль",
            "Ты и Боря в глубокой пещере, у пола перед Борей красная руда (редстоун): настоящая жила. Боря умеет железной киркой, она у него есть, но красную руду он сам ещё ни разу не добывал. Стой и смотри.",
            "Боря бьёт красную руду, и она загорается и сыплет красные искры, как под твоей киркой. Выкопал первый блок: берёт красную пыль в левую руку, смотрит на неё и говорит одну фразу, например «Руда светилась, пока я копал!». Договорил: пыль из руки пропала, и он докапывает второй блок. Потом может взять и золото рядом: это уже не проверка.",
            with -> byOreThere(with, RED, GOLD_YOU, RED_BORYA, b -> {
                oreVein(with.world3, GOLD, Blocks.GOLD_ORE);
                red(with.world3);
                canIron("золото", "алмаз", "изумруд");
                sack(b, 0, 10.0);
                b.bag().setItem(27, new ItemStack(Items.IRON_PICKAXE));
            })
        ),
        new Check.Entry(
            "Кирки: первый алмаз",
            "Ты и Боря в глубокой пещере. Алмазы в полу перед Борей: настоящая жила, сверху виден один блок. Боря умеет железной киркой, она у него есть, но алмазов он сам ещё ни разу не добывал. Стой и смотри.",
            "Боря выкапывает первый блок алмазной руды, берёт алмаз в левую руку, смотрит на него и говорит одну фразу, например «Алмаз! Настоящий алмаз!». Договорил: алмаз из руки пропал, и он докапывает жилу: ещё два блока. Потом может уйти к другой руде неподалёку: это уже не проверка.",
            with -> byOreThere(with, DIAMOND.get(0), DIAMOND_YOU, DIAMOND_BORYA, b -> {
                oreVein(with.world3, DIAMOND, Blocks.DEEPSLATE_DIAMOND_ORE);
                canIron("золото", "красная", "изумруд");
                sack(b, 0, 10.0);
                b.bag().setItem(27, new ItemStack(Items.IRON_PICKAXE));
            })
        ),
        new Check.Entry(
            "Кирки: первый изумруд",
            "Ты и Боря в глубокой пещере. В стене перед Борей, чуть выше головы, изумрудная руда: настоящая, один блок. Боря умеет железной киркой, она у него есть, но изумрудов он сам ещё ни разу не добывал. Стой и смотри.",
            "Боря выкапывает изумрудную руду, берёт изумруд в левую руку, смотрит на него и говорит одну фразу, например «Изумруд! Настоящий!». Договорил: изумруд из руки пропал. Потом может уйти к другой руде неподалёку: это уже не проверка.",
            with -> byOreThere(with, EMERALD, EMERALD_YOU, EMERALD_BORYA, b -> {
                oreVein(with.world3, List.of(EMERALD), Blocks.DEEPSLATE_EMERALD_ORE);
                canIron("золото", "красная", "алмаз");
                sack(b, 0, 10.0);
                b.bag().setItem(27, new ItemStack(Items.IRON_PICKAXE));
            })
        ),
        new Check.Entry(
            "Кирки: алмазная кирка, навык взят",
            "Ты и Боря в глубокой пещере у стены с углём. Навык «Алмазная кирка» взят. У Бори в инвентаре железная и алмазная кирки. Стой и смотри.",
            "Боря копает уголь алмазной киркой: она быстрее железной. Алмазная у него в правой руке; у железной полоска прочности полная.",
            with -> byOre(with, WALL.get(0), 5.0, 8.0, b -> byWallWithPickaxes(with.world3, b, new String[]{"к4"}, Items.IRON_PICKAXE, Items.DIAMOND_PICKAXE))
        ),
        new Check.Entry(
            "Кирки: алмазная кирка, навыка нет",
            "Ты и Боря в глубокой пещере у стены с углём. Взята только «Железная кирка», «Алмазной» нет. У Бори в инвентаре железная и алмазная кирки. Стой и смотри.",
            "Боря копает уголь железной киркой. Алмазной не копает: навыка нет, у неё полоска прочности полная.",
            with -> byOre(with, WALL.get(0), 5.0, 8.0, b -> byWallWithPickaxes(with.world3, b, new String[0], Items.IRON_PICKAXE, Items.DIAMOND_PICKAXE))
        ),
        new Check.Entry(
            "Кирки: незеритовая кирка, навык взят",
            "Ты и Боря в глубокой пещере у стены с углём. Навыки «Алмазная кирка» и «Незеритовая кирка» взяты. У Бори в инвентаре железная, алмазная и незеритовая кирки. Стой и смотри.",
            "Боря копает уголь незеритовой киркой: она самая быстрая. Незеритовая у него в правой руке; у железной и алмазной полоски прочности полные.",
            with -> byOre(
                with,
                WALL.get(0),
                5.0,
                8.0,
                b -> byWallWithPickaxes(with.world3, b, new String[]{"к4", "к5"}, Items.IRON_PICKAXE, Items.DIAMOND_PICKAXE, Items.NETHERITE_PICKAXE)
            )
        ),
        new Check.Entry(
            "Кирки: удача I",
            "Ты и Боря в глубокой пещере у стены с большой жилой угля: 19 блоков. Боря умеет железной киркой, взята «Удача I». Стой рядом и смотри, пока он не выкопает жилу.",
            "Иногда над выбитым блоком вспыхивают зелёные искры: с этого блока выпала двойная добыча. При «Удаче I» так примерно с каждым четвёртым блоком. Звука нет. В конце открой его инвентарь: угля больше 19.",
            with -> byOre(with, WALL.get(0), 5.0, 8.0, b -> byWallWithPickaxes(with.world3, b, new String[]{"удача1"}, Items.IRON_PICKAXE))
        ),
        new Check.Entry(
            "Кирки: удача II",
            "Ты и Боря в глубокой пещере у стены с большой жилой угля: 19 блоков. Боря умеет железной киркой, взята «Удача II». Стой рядом и смотри, пока он не выкопает жилу.",
            "Зелёные искры над выбитым блоком чаще: при «Удаче II» двойная добыча примерно с каждого третьего блока. Звука нет. В конце открой его инвентарь: угля больше 19.",
            with -> byOre(with, WALL.get(0), 5.0, 8.0, b -> byWallWithPickaxes(with.world3, b, new String[]{"удача1", "удача2"}, Items.IRON_PICKAXE))
        ),
        new Check.Entry(
            "Кирки: удача III",
            "Ты и Боря в глубокой пещере у стены с большой жилой угля: 19 блоков. Боря умеет железной киркой, взята «Удача III». Стой рядом и смотри, пока он не выкопает жилу.",
            "Зелёные искры ещё чаще: при «Удаче III» двойная добыча примерно с каждого второго блока. Звука нет. В конце открой его инвентарь: угля намного больше 19.",
            with -> byOre(with, WALL.get(0), 5.0, 8.0, b -> byWallWithPickaxes(with.world3, b, new String[]{"удача1", "удача2", "удача3"}, Items.IRON_PICKAXE))
        ),
        new Check.Entry(
            "Кирки: уголь над головой, столб",
            "Ты в большой пещере, Боря рядом с тобой, в трёх блоках. Впереди в своде, в 12 блоках от тебя и в 8 блоках над полом, три блока угля: достать можно только со столбика. У Бори алмазная кирка и навык к ней. Стой и смотри.",
            "Боря идёт под свод. Ставит под собой столбик из земли, блок за блоком, без остановок: шесть-семь блоков. Поднявшись, выкапывает все три блока угля. На месте не прыгает. Первый уголь выбит секунд через десять от начала сцены, все три секунд через двенадцать. Потом спускается и подходит к тебе. Столбик остаётся стоять.",
            with -> byOreThere(with, ABOVE_WALL_COAL.get(0), ABOVE_WALL_YOU, ABOVE_WALL_BORYA, b -> {
                aboveWall(with.world3);
                canIron("золото", "красная", "алмаз", "изумруд");
                take("к4");
                sack(b, 0, 10.0);
                b.bag().setItem(27, new ItemStack(Items.DIAMOND_PICKAXE));
            })
        ),
        new Check.Entry(
            "Дождь: ты в пещере, крадёшься прочь",
            "Ты в пещере, Боря рядом, «Иди за мной» включена. Наверху идёт дождь. Постой 6 секунд. Потом зажми Shift и уйди от Бори крадучись на 15 блоков вглубь пещеры.",
            "Боря идёт за тобой и не отстаёт дальше 8 блоков. На месте ждать дождь не остаётся.",
            with -> MineCheck.gettingUp(with, ABOVE_WALL_YOU, 60.0F).behindByYou().then(b -> {
                MineCheck.borya(b, ABOVE_WALL_BORYA, with.you.getYRot());
                b.flip("ходить за мной", true);
                b.mine().calledOver(b);
                aboveWallWithoutCorner(with.world3);
                MineProgress.reset();
                sack(b, 0, 10.0);
                rain(with);
            })
        ),
        new Check.Entry(
            "Дождь: Боря спрятался в пещере, ты идёшь вглубь",
            "Идёт дождь, «Иди за мной» включена. Ты у входа в пещеру снаружи, под дождём, Боря рядом. Постой 10 секунд: Боря уйдёт прятаться в пещеру. Потом зайди в пещеру мимо него и иди вглубь не спеша, блоков на 15.",
            "Пока ты стоишь под дождём, Боря ждёт в пещере у входа. Ты ушёл вглубь: он идёт за тобой и не отстаёт дальше 8 блоков. У входа ждать дождь не остаётся.",
            with -> MineCheck.gettingUp(with, MineCheck.ENTRANCE, 90.0F).behindByYou().then(b -> {
                int x = MineCheck.ENTRANCE.getX() + 2;
                int z = MineCheck.ENTRANCE.getZ();
                MineCheck.borya(b, new BlockPos(x, ground(with.world3, x, z), z), 90.0F);
                b.flip("ходить за мной", true);
                b.mine().calledOver(b);
                MineProgress.reset();
                sack(b, 0, 10.0);
                rain(with);
            })
        ),
        new Check.Entry(
            "Дождь: ты уходишь от укрытия крадучись",
            "Идёт дождь, «Иди за мной» включена. Ты и Боря в поле у одинокого дерева, дом далеко. Постой 10 секунд: Боря уйдёт под дерево. Потом повернись к дереву спиной, зажми Shift и уйди крадучись на 30 блоков прямо.",
            "Пока ты ближе 24 блоков к Боре, он стоит под листвой. Ты отошёл дальше 24 блоков: он выходит под дождь и идёт к тебе.",
            with -> {
                int x = RAIN_TREE.getX();
                int z = RAIN_TREE.getZ() + 6;
                with.home(HomeIdCheck.HOME).tree(RAIN_TREE);
                with.onPrepPlace(new BlockPos(x, ground(with.world3, x, z), z), 180.0F).behindByYou().then(b -> {
                    b.teleportTo(x - 2.5, ground(with.world3, x - 3, z), z + 0.5);
                    MineProgress.reset();
                    sack(b, 0, 10.0);
                }).acrossPrep(1, b -> rain(with));
            }
        ),
        new Check.Entry(
            "Дождь: ты под деревом, Боря приходит под листву",
            "Идёт дождь, «Иди за мной» включена. Ты стоишь под одиноким деревом у ствола, Боря в 5 блоках от тебя под дождём. Стой.",
            "Секунд через 6–10 Боря уходит под листву рядом с тобой и стоит там. Под дождём в двух шагах от тебя не мокнет.",
            with -> {
                int x = RAIN_TREE.getX() + 1;
                int z = RAIN_TREE.getZ();
                with.home(HomeIdCheck.HOME).tree(RAIN_TREE);
                with.onPrepPlace(new BlockPos(x, ground(with.world3, x, z), z), -90.0F).behindByYou().then(b -> {
                    b.teleportTo(x + 5.5, ground(with.world3, x + 5, z), z + 0.5);
                    MineProgress.reset();
                    sack(b, 0, 10.0);
                }).acrossPrep(1, b -> rain(with));
            }
        ),
        new Check.Entry(
            "Стрела: ты далеко, Боря окапывается",
            "Поле. Боря в 26 блоках перед тобой, у него земля. За ним скелет с луком, целится в него. Боря побежит к тебе, и на бегу в него попадёт стрела. Стой и смотри.",
            "После стрелы Боря дальше к тебе не бежит. Он окапывается там, где его ранило: ставит вокруг себя блоки земли и сидит внутри.",
            with -> with.floor(4650, -3082, 26).acrossPrep(1, b -> {
                MineProgress.reset();
                withoutFear();
                sack(b, 0, 10.0);
                withoutBox(with.world3);
                underArrow(b);
            }).whenName(b -> Foe.runTowardYou(b) && b.distanceTo(with.you) < 21.0 && b.distanceTo(with.you) > 12.0, PickaxeCheck::arrow)
        ),
        new Check.Entry(
            "Бег: ты убегаешь, Боря держится позади",
            "Ровное поле, «Иди за мной» включена, Боря у тебя за спиной. Беги прямо вперёд с прыжками и не оглядывайся, секунд 20, до воды. Потом оглянись.",
            "Боря позади тебя, не дальше 30 блоков. Как он переносится, ты не видишь. Раньше за 20 секунд он отставал почти на 60 блоков.",
            with -> {
                int x = 4712;
                int z = -3169;
                with.world3.getChunk(x >> 4, z >> 4);
                withoutTrackOnPrepStripe(with.world3);
                with.home(HomeIdCheck.HOME);
                with.onPrepPlace(new BlockPos(x, ground(with.world3, x, z), z), -90.0F).behindByYou().then(b -> {
                    b.teleportTo(x - 2.5, ground(with.world3, x - 3, z), z + 0.5);
                    MineProgress.reset();
                    sack(b, 0, 10.0);
                });
            }
        ),
        new Check.Entry(
            "Бег без кнопки: Боря держится позади",
            "Ровное поле, «Иди за мной» выключена, Боря у тебя за спиной и живёт сам. Беги прямо вперёд с прыжками и не оглядывайся, секунд 20, до воды. Потом оглянись.",
            "Боря позади тебя, не дальше 30 блоков. Как он переносится, ты не видишь. Раньше он отставал на 60 блоков.",
            with -> {
                int x = 4712;
                int z = -3169;
                with.world3.getChunk(x >> 4, z >> 4);
                withoutTrackOnPrepStripe(with.world3);
                with.onPrepPlace(new BlockPos(x, ground(with.world3, x, z), z), -90.0F).then(b -> {
                    b.teleportTo(x - 2.5, ground(with.world3, x - 3, z), z + 0.5);
                    b.flip("ходить за мной", false);
                    MineProgress.reset();
                    sack(b, 0, 10.0);
                });
            }
        ),
        new Check.Entry(
            "Долгий бег: две минуты бега вместе",
            "Ровное поле, «Иди за мной» включена, Боря у тебя за спиной, счёт с нуля. Бегай по полю туда и обратно 2,5 минуты.",
            "Около 2-й минуты бега Боря один раз спрашивает, куда вы так долго бежите. В этот миг он не дальше 10 блоков от тебя.",
            with -> longRun(with, 0, 3.0, 0, 0, false, false)
        ),
        new Check.Entry(
            "Долгий бег: спросит через 20 секунд бега",
            "Ровное поле, «Иди за мной» включена, Боря у тебя за спиной. Вы уже набежали 1 минуту 50 секунд. Беги прямо вперёд, на восток, и не оглядывайся, секунд 25.",
            "Секунд через 20 Боря спрашивает, куда вы так долго бежите. Голос слышно близко, сзади. Оглянись: он не дальше 10 блоков от тебя.",
            with -> longRun(with, 0, 3.0, 110, 0, false, false)
        ),
        new Check.Entry(
            "Долгий бег: бег на месте не в счёт",
            "Ровное поле, «Иди за мной» включена. Вы уже набежали 1 минуту 50 секунд. Побегай кругами рядом, шагов на 6 от места, секунд 30. Потом беги прямо на восток секунд 25.",
            "Пока бегаешь кругами, Боря молчит. Побежал прямо: секунд через 15 спрашивает, куда вы так долго бежите.",
            with -> longRun(with, 0, 3.0, 110, 0, false, false)
        ),
        new Check.Entry(
            "Долгий бег: шагом не в счёт",
            "Ровное поле, «Иди за мной» включена. Вы уже набежали 1 минуту 55 секунд. Иди прямо на восток шагом, без бега, секунд 20. Потом побеги дальше.",
            "Пока идёшь шагом, Боря молчит. Побежал: секунд через 5–10 спрашивает, куда вы так долго бежите.",
            with -> longRun(with, 0, 3.0, 115, 0, false, false)
        ),
        new Check.Entry(
            "Долгий бег: Боря отстал на 15 блоков",
            "Ровное поле, «Иди за мной» включена, Боря в 15 блоках позади. Вы уже набежали 1 минуту 58 секунд. Беги прямо на восток и не оглядывайся, секунд 20.",
            "Секунд через 12 Боря спрашивает, куда вы бежите, и голос слышно близко: перед фразой он незаметно перенёсся ближе 10 блоков. Оглянись: он рядом.",
            with -> longRun(with, 16, 15.0, 118, 0, false, false)
        ),
        new Check.Entry(
            "Долгий бег: снова через 3 минуты",
            "Ровное поле, «Иди за мной» включена. Боря уже спрашивал, и после этого вы набежали 2 минуты 45 секунд. Беги прямо на восток секунд 30.",
            "Боря спрашивает не сразу, а секунд через 25: второй раз он ждёт 3 минуты бега, а не 2.",
            with -> longRun(with, 0, 3.0, 165, 0, true, false)
        ),
        new Check.Entry(
            "Долгий бег: 3 минуты не бежали, счёт с нуля",
            "Ровное поле, «Иди за мной» включена. Вы набежали 1 минуту 50 секунд, но уже 2 минуты 50 секунд не бежите. Постой на месте секунд 15. Потом беги прямо на восток секунд 25.",
            "Боря не спрашивает: пока ты стоял, набралось 3 минуты без бега, и счёт начался заново.",
            with -> longRun(with, 0, 3.0, 110, 170, false, false)
        ),
        new Check.Entry(
            "Долгий бег: у дома счёт с нуля",
            "Ровное поле, рядом ваш с Борей домик. «Иди за мной» включена, вы уже набежали 1 минуту 50 секунд. Постой тут секунды 3, потом беги прямо на восток секунд 25.",
            "Боря не спрашивает: у дома счёт начался заново.",
            with -> longRun(with, 0, 3.0, 110, 0, false, true)
        ),
        new Check.Entry(
            "Долгий бег: ты лёг, счёт с нуля",
            "Вечер, ровное поле, рядом кровать. «Иди за мной» включена, вы уже набежали 1 минуту 50 секунд. Ляг в кровать и проспи ночь. Утром встань и беги прямо на восток секунд 25.",
            "Боря не спрашивает: ты поспал, и счёт начался заново.",
            with -> {
                longRun(with, 0, 3.0, 110, 0, false, false);
                with.world3.getServer().overworld().setDayTime(108600L);
                BoryaProgress.clockShift(with.world3.getServer().overworld());
                runBed(with.world3);
            }
        ),
        new Check.Entry(
            "Пересыл: «Отдай мне руду», ты у свода",
            "Ты наверху у свода, в кармане над пещерой, Боря внизу. У него пять угля, что он добыл сам. Открой колесо (R) и нажми «Отдай мне руду». Стой наверху.",
            "Боря ставит под сводом столбик, блок за блоком, без остановок, поднимается к тебе и отдаёт уголь секунд за десять.",
            with -> bySummary(with, false, b -> {
                b.bag().setItem(0, new ItemStack(Items.COAL, 5));
                b.pickaxe().mines(Items.COAL, 5);
            })
        ),
        new Check.Entry(
            "Блоки: ступенька, 40 земли",
            "Утро, равнина, «Иди за мной» включена. Ты наверху уступа в 2 блока, Боря внизу, у него 40 земли. Стой на месте.",
            "Боря ставит ступеньку, поднимается к тебе и стоит рядом. Землю не копает: блоков у него хватает.",
            with -> stair(with, 40)
        ),
        new Check.Entry(
            "Блоки: ступенька, 10 земли",
            "То же, но у Бори 10 земли.",
            "Боря ставит ступеньку, поднимается к тебе и копает землю рядом с тобой: блоков у него мало.",
            with -> stair(with, 10)
        ),
        new Check.Entry(
            "Просьба в шахту: подходит и просит",
            "День, ровное поле, вы наверху. У Бори навык «Шахта», сам ходить в шахту он ещё не умеет. Боря в 6 блоках перед тобой, без дела, «Иди за мной» выключена. Стой и смотри.",
            "Боря подходит к тебе на 4 блока и просится в шахту. Над предметами «нажми R», в колесе «Пошли» и «Нет».",
            with -> askedDay(with, 6, b -> {})
        ),
        new Check.Entry(
            "Просьба в шахту: «Пошли»",
            "День, ровное поле, вы наверху. У Бори навык «Шахта», сам ходить в шахту он ещё не умеет. Боря в 6 блоках перед тобой. Когда он попросится, открой колесо (R) и нажми «Пошли».",
            "Боря радуется вслух. «Иди за мной» включилась: он идёт за тобой.",
            with -> askedDay(with, 6, b -> {})
        ),
        new Check.Entry(
            "Просьба в шахту: «Нет»",
            "День, ровное поле, вы наверху. У Бори навык «Шахта», сам ходить в шахту он ещё не умеет. Боря в 6 блоках перед тобой. Когда он попросится, открой колесо (R) и нажми «Нет». Потом постой 20 секунд.",
            "Боря грустит вслух. «Пошли» и «Нет» из колеса пропали. Больше он сегодня не подходит и не просится.",
            with -> askedDay(with, 6, b -> {})
        ),
        new Check.Entry(
            "Просьба в шахту: ты молчишь",
            "День, ровное поле, вы наверху. У Бори навык «Шахта», сам ходить в шахту он ещё не умеет. Боря в 6 блоках перед тобой. Когда он попросится, не отвечай и стой рядом 20 секунд.",
            "Пока ждёт, стоит и смотрит на тебя. Через 20 секунд говорит грустную фразу, как на «Нет», и «Пошли» и «Нет» из колеса пропадают.",
            with -> askedDay(with, 6, b -> {})
        ),
        new Check.Entry(
            "Просьба в шахту: ты ушёл",
            "День, ровное поле, вы наверху. У Бори навык «Шахта», сам ходить в шахту он ещё не умеет. Боря в 6 блоках перед тобой. Когда он попросится, не отвечай и уйди от него на 25 блоков.",
            "Пока ждёт, стоит на месте. Ты ушёл дальше 24 блоков: «Пошли» и «Нет» из колеса пропали, Боря молчит.",
            with -> askedDay(with, 6, b -> {})
        ),
        new Check.Entry(
            "Просьба в шахту: с кнопкой тоже",
            "День, ровное поле, вы наверху. У Бори навык «Шахта», сам ходить в шахту он ещё не умеет. «Иди за мной» включена, Боря стоит рядом с тобой. Стой и смотри.",
            "Через пару секунд Боря просится в шахту, как и без кнопки: над предметами «нажми R», в колесе «Пошли» и «Нет».",
            with -> askedDay(with, 3, b -> {}).behindByYou()
        ),
        new Check.Entry(
            "Просьба в шахту: в дождь не просится",
            "День, ровное поле, вы наверху. У Бори навык «Шахта», сам ходить в шахту он ещё не умеет. Идёт дождь. Боря в 6 блоках перед тобой. Стой 15 секунд.",
            "Боря в шахту не просится: над предметами нет «нажми R».",
            with -> askedDay(with, 6, b -> rain(with))
        ),
        new Check.Entry(
            "Просьба в шахту: голодный не просится",
            "День, ровное поле, вы наверху. У Бори навык «Шахта», сам ходить в шахту он ещё не умеет. Боря голоден. Он в 6 блоках перед тобой. Стой 15 секунд.",
            "Боря в шахту не просится: над предметами нет «нажми R» про шахту, в колесе нет «Пошли».",
            with -> askedDay(with, 6, b -> {
                b.addTag("голод_без_жребия");
                HungerCheck.satiety(b, 4.0);
            })
        ),
        new Check.Entry(
            "Просьба в шахту: уставший не просится",
            "День, ровное поле, вы наверху. У Бори навык «Шахта», сам ходить в шахту он ещё не умеет. Боря устал: сил 2 из 10. Он в 6 блоках перед тобой. Стой 15 секунд.",
            "Боря в шахту не просится: в колесе нет «Пошли».",
            with -> askedDay(with, 6, b -> b.meters().set("энергия", 2.0))
        ),
        new Check.Entry(
            "Просьба в шахту: вчера ходили, не просится",
            "День, ровное поле, вы наверху. У Бори навык «Шахта», сам ходить в шахту он ещё не умеет. Вчера вы вместе были в шахте. Боря в 6 блоках перед тобой. Стой 15 секунд.",
            "Боря в шахту не просится: над предметами нет «нажми R».",
            with -> askedDay(with, 6, b -> b.mine().self().yesterdayInMine(b))
        ),
        new Check.Entry(
            "Просьба в шахту: жребий не выпал",
            "День, ровное поле, вы наверху. У Бори навык «Шахта», сам ходить в шахту он ещё не умеет. Сегодня жребий не выпал (шанс 1 из 2). Боря в 6 блоках перед тобой. Стой 15 секунд.",
            "Боря в шахту не просится: над предметами нет «нажми R».",
            with -> askedDay(with, 6, b -> b.mine().self().lot(b, false))
        ),
        new Check.Entry(
            "Просьба в шахту: без навыка не просится",
            "День, ровное поле, вы наверху. Навыка «Шахта» у Бори нет. Он в 6 блоках перед тобой. Стой 15 секунд.",
            "Боря в шахту не просится: над предметами нет «нажми R».",
            with -> askedDay(with, 6, b -> mineByBorya(false))
        ),
        new Check.Entry(
            "Ночная просьба: зовёт драться",
            "Вечер, домик, две кровати: твоя слева, Борина справа. У Бори открыт навык боя, железным мечом он ещё не умеет. Через 7 секунд стемнеет. Стой и смотри 20 секунд.",
            "Стемнело: Боря подходит и зовёт тренироваться драться. Над предметами нет «нажми R», ответа он не ждёт. К кровати сам не идёт, стоит рядом.",
            with -> askedNights(with, b -> {}, "м1")
        ),
        new Check.Entry(
            "Ночная просьба: ты вышел, Боря рядом",
            "Вечер, домик, две кровати: твоя слева, Борина справа. У Бори открыт навык боя, железным мечом он ещё не умеет. Через 7 секунд стемнеет. Когда Боря позовёт драться, выйди из домика и отойди шагом на 20 блоков. «Иди за мной» не нажимай.",
            "Боря выходит за тобой сам, без кнопки, и держится не дальше 10 блоков. Спать не уходит.",
            with -> askedNights(with, b -> {}, "м1")
        ),
        new Check.Entry(
            "Ночная просьба: ты лёг, Боря у кровати",
            "Вечер, домик, две кровати: твоя слева, Борина справа. У Бори открыт навык боя, железным мечом он ещё не умеет. Через 7 секунд стемнеет. Когда Боря позовёт драться, ляг в свою кровать (левая).",
            "Боря подходит к своей кровати и говорит, что очень хотел научиться драться. Потом ложится.",
            with -> askedNights(with, b -> {}, "м1")
        ),
        new Check.Entry(
            "Ночная просьба: подрались, спокойной ночи",
            "Вечер, вы у двери домика снаружи, внутри две кровати: твоя слева. У Бори навык боя и деревянный меч. Через 7 секунд стемнеет, и Боря позовёт драться. Ещё через 3 секунды в 6 блоках перед тобой появится слабый зомби. Дай Боре побить его. Потом зайди в домик и ляг в свою кровать.",
            "Боря бьёт зомби. Ты лёг: у своей кровати он желает спокойной ночи, а про драку не вздыхает.",
            with -> askedNights(with, b -> {
                b.bag().setItem(0, new ItemStack(Items.WOODEN_SWORD));
                int x = HomeIdCheck.HOME.getX();
                int z = HomeIdCheck.HOME.getZ();
                double y = with.you.getY();
                with.you.teleportTo(with.world3, x + 0.5, y, z + 4.5, 0.0F, 0.0F);
                b.teleportTo(x + 1.5, y, z + 3.5);
            }, "м1").whenName(b -> b.mine().self().trainingNights(b), b -> Check.acrossPrep(60, b2 -> zombieByDoor(with)))
        ),
        new Check.Entry(
            "Ночная просьба: сильно устал, ложится сам",
            "Вечер, домик, две кровати: твоя слева, Борина справа. У Бори открыт навык боя, железным мечом он ещё не умеет. Через 7 секунд стемнеет. Через 10 секунд после просьбы у Бори кончатся силы: останется 2 из 10. Стой и смотри, сам не ложись.",
            "Боря зовёт драться и стоит рядом. Силы упали: сам идёт к своей кровати и ложится.",
            with -> askedNights(with, b -> {}, "м1")
                .whenName(b -> b.mine().self().trainingNights(b), b -> Check.acrossPrep(200, b2 -> b2.meters().set("энергия", 2.0)))
        ),
        new Check.Entry(
            "Ночная просьба: жребий не выпал",
            "Вечер, домик, две кровати: твоя слева, Борина справа. У Бори открыт навык боя, железным мечом он ещё не умеет. Через 7 секунд стемнеет. Этой ночью жребий не выпал (шанс 1 из 2). Стой и смотри 20 секунд.",
            "Стемнело: Боря драться не зовёт. Идёт к своей кровати и ложится, как обычно.",
            with -> askedNights(with, b -> b.mine().self().lotNights(b, false), "м1")
        ),
        new Check.Entry(
            "Ночная просьба: железный меч умеет, не просится",
            "Вечер, домик, две кровати. У Бори открыт навык боя, железным мечом он уже умеет. Через 7 секунд стемнеет. Стой и смотри 20 секунд.",
            "Стемнело: Боря драться не зовёт. Идёт к своей кровати и ложится, как обычно.",
            with -> askedNights(with, b -> {}, "м1", "м2", "м3")
        ),
        new Check.Entry(
            "Ночная просьба: без навыка боя не просится",
            "Вечер, домик, две кровати. Навыка боя у Бори нет. Через 7 секунд стемнеет. Стой и смотри 20 секунд.",
            "Стемнело: Боря драться не зовёт. Идёт к своей кровати и ложится, как обычно.",
            with -> askedNights(with, b -> withoutFear())
        ),
        new Check.Entry(
            "Ночная просьба: прошлой ночью дрались, не просится",
            "Вечер, домик, две кровати: твоя слева, Борина справа. У Бори открыт навык боя, железным мечом он ещё не умеет. Через 7 секунд стемнеет. Прошлой ночью вы дрались вместе. Стой и смотри 20 секунд.",
            "Стемнело: Боря драться не зовёт. Идёт к своей кровати и ложится, как обычно.",
            with -> askedNights(with, b -> b.mine().self().pastTenseNightsBrawl(b), "м1")
        ),
        new Check.Entry(
            "Ночная просьба: голодный не просится",
            "Вечер, домик, две кровати: твоя слева, Борина справа. У Бори открыт навык боя, железным мечом он ещё не умеет. Через 7 секунд стемнеет. Боря голоден. Стой и смотри 20 секунд.",
            "Стемнело: Боря драться не зовёт.",
            with -> askedNights(with, b -> {
                b.addTag("голод_без_жребия");
                HungerCheck.satiety(b, 4.0);
            }, "м1")
        ),
        new Check.Entry(
            "Ночная просьба: сильно устал, не просится",
            "Вечер, домик, две кровати: твоя слева, Борина справа. У Бори открыт навык боя, железным мечом он ещё не умеет. Через 7 секунд стемнеет. Боря сильно устал: сил 2 из 10. Стой и смотри 20 секунд.",
            "Боря драться не зовёт. Идёт к своей кровати и ложится.",
            with -> askedNights(with, b -> b.meters().set("энергия", 2.0), "м1")
        ),
        new Check.Entry(
            "Крыша: голодный в домике",
            "Утро, домик из досок с крышей, ты у двери внутри, Боря посередине. Боря голоден, еды у него нет. Стой и смотри 20 секунд.",
            "Боря выходит в дверь и идёт искать еду по земле. На крышу не лезет, столбик у двери не ставит.",
            with -> underRoof(with, false, PickaxeCheck::hunger)
        ),
        new Check.Entry(
            "Крыша: Добудь дерева в домике",
            "Утро, домик из досок с крышей, ты у двери внутри, Боря посередине. У Бори топор. За дверью, в 12 блоках на холме, дуб. Нажми R, «Попросить…», «Добудь дерева».",
            "Боря выходит в дверь и идёт к дубу. На крышу не лезет, столбик у двери не ставит.",
            with -> underRoof(with, false, PickaxeCheck::withAxe)
        ),
        new Check.Entry(
            "Крыша: голодный в землянке",
            "Утро, землянка: домик со стенами и крышей из земли, ты у двери внутри, Боря посередине. Боря голоден, еды у него нет. Стой и смотри 20 секунд.",
            "Боря выходит в дверь и идёт искать еду по земле. На крышу не лезет, стены и крышу не копает.",
            with -> underRoof(with, true, PickaxeCheck::hunger)
        ),
        new Check.Entry(
            "Крыша: Добудь дерева в землянке",
            "Утро, землянка: домик со стенами и крышей из земли, ты у двери внутри, Боря посередине. У Бори топор. За дверью, в 12 блоках на холме, дуб. Нажми R, «Попросить…», «Добудь дерева».",
            "Боря выходит в дверь и идёт к дубу. На крышу не лезет, стены и крышу не копает.",
            with -> underRoof(with, true, PickaxeCheck::withAxe)
        ),
        new Check.Entry(
            "Крыша: дыра в крыше над головой",
            "Утро, домик из досок с крышей, ты у двери внутри, Боря посередине. Над Борей в крыше дыра в один блок. Боря голоден, еды у него нет. Стой и смотри 20 секунд.",
            "Боря выходит в дверь и идёт искать еду по земле. На крышу не лезет.",
            with -> underRoof(with, false, PickaxeCheck::hunger).acrossPrep(1, b -> {
                BlockPos above = b.blockPosition().above(4);
                with.world3.setBlock(above, Blocks.AIR.defaultBlockState(), 3);
                McFriend.LOGGER.info("ПРОВЕРКА | крыша: дыра над головой в {}", above.toShortString());
            })
        ),
        new Check.Entry(
            "Колодец: голодный на дне",
            "Утро, поле. Боря в 6 блоках перед тобой на дне своего колодца в 4 блока глубиной, над ним небо. Он голоден, еды нет, в мешке земля. Стой и смотри.",
            "Боря сперва вылезает из колодца: ставит под себя блоки. Потом идёт искать еду.",
            with -> inWell(with, PickaxeCheck::hunger)
        ),
        new Check.Entry(
            "Колодец: Добудь дерева на дне",
            "Утро, поле. Боря в 6 блоках перед тобой на дне своего колодца в 4 блока глубиной, над ним небо. У него топор и земля. Рядом дуб. Нажми R, «Попросить…», «Добудь дерева».",
            "Боря сперва вылезает из колодца: ставит под себя блоки. Потом идёт к дубу.",
            with -> inWell(with, PickaxeCheck::withAxe).treeOnPrepGround(4634, -3076)
        ),
        new Check.Entry(
            "Пещера: дыра в небо над головой",
            "Ты и Боря в настоящей пещере в 12 блоках под землёй. Над головой Бори дыра в один блок до самого неба. Боря голоден, еды нет. Стой и смотри.",
            "Боря сперва выбирается наверх. В глубь пещеры за едой не уходит.",
            with -> {
                BuildingsCheck.cave(with, BuildingsCheck.UNDER_FLOOR, false, false);
                with.acrossPrep(1, b -> {
                    b.flip("ходить за мной", false);
                    BlockPos feet = b.blockPosition();
                    int top = ground(with.world3, feet.getX(), feet.getZ());

                    for (int y = feet.getY() + 2; y < top; y++) {
                        with.world3.setBlock(new BlockPos(feet.getX(), y, feet.getZ()), Blocks.AIR.defaultBlockState(), 3);
                    }

                    McFriend.LOGGER.info("ПРОВЕРКА | пещера: дыра в небо над {} до {}", feet.toShortString(), top);
                    hunger(b);
                });
            }
        ),
        new Check.Entry(
            "Взгляд: чего смотришь, когда идёт за тобой",
            "Ты и Боря в каменной комнате, «Иди за мной» включена. Боря подойдёт и встанет блоках в шести. Стой на месте и смотри ему в лицо, не отводя взгляд, секунд 10.",
            "Боря смотрит в ответ, а секунд через 6 говорит «Че?», «чего смотришь?» или похожее. Смотришь дальше: ближайшую минуту про взгляд молчит.",
            with -> inRoom(with, PickaxeCheck.Wall.NO, b -> {
                can(true);
                sack(b, 40, 10.0);
            })
        ),
        new Check.Entry(
            "Кирки: уголь недалеко от лавы",
            "Ты и Боря в пещере у лавового озерца. Уголь в двух блоках от лавы наискосок, лава его не касается. Боря умеет копать. Стой и смотри.",
            "Боря копает этот уголь и про лаву молчит: лава угля не касается.",
            with -> there(with, LAVA_YOU, LAVA_COAL, b -> {
                coalHow(with.world3, LAVA_ORE_VEIN);
                can(true);
                sack(b, 40, 10.0);
            })
        ),
        new Check.Entry(
            "Кирки: уголь, лава за камнем",
            "Ты и Боря в глубокой пещере, на стене уголь, а вплотную за ним в камне спрятана лава, тебе её не видно. Боря умеет копать. Стой и смотри.",
            "Уголь Боря не трогает. Говорит, что за камнем лава, он её чует. Хочешь убедиться: сломай издали уголь, на который он глядел, и отойди, лава прямо за ним и потечёт.",
            with -> byOre(with, WALL.get(0), 5.0, 8.0, b -> {
                coal(with.world3, WALL);
                lavaClose(with.world3, WALL.get(4), with.you.blockPosition());
                can(true);
                sack(b, 40, 10.0);
            })
        ),
        new Check.Entry(
            "Кирки: уголь у воды",
            "Ты и Боря в пещере, в полу уголь, прямо у него вода. Боря умеет копать. Стой и смотри полминуты.",
            "Этот уголь Боря не трогает и про него молчит.",
            with -> byOre(with, WATER_COAL, 3.0, 7.0, b -> {
                can(true);
                sack(b, 40, 10.0);
            })
        ),
        new Check.Entry(
            "Кирки: ты копаешь уголь",
            "Ты и Боря в глубокой пещере, на стене уголь. Боря умеет копать. У тебя каменная кирка: сразу подойди к углю и копай его.",
            "К этой жиле Боря не подходит и копать её не начинает, пока ты её копаешь.",
            with -> byOre(with, WALL.get(0), 5.0, 8.0, b -> {
                coal(with.world3, WALL);
                can(true);
                sack(b, 40, 10.0);
                with.you.getInventory().add(new ItemStack(Items.STONE_PICKAXE));
            })
        ),
        new Check.Entry(
            "Кирки: кирка хозяйки трещит",
            "Ты и Боря в глубокой пещере, на стене уголь. Боря умеет копать, в кирке хозяйки осталось 6 блоков. Стой и смотри.",
            "Выкопал первый блок: в кирке осталось 5. Боря берёт кирку рукой перед собой, глядит на неё и говорит тебе, что кирка хозяйки вот-вот сломается. Кирка у него одна, в левой руке. Договорил: кирка снова в правой, копает дальше.",
            with -> byOre(with, WALL.get(0), 5.0, 8.0, b -> {
                coal(with.world3, WALL);
                can(true);
                sack(b, 6, 10.0);
            })
        ),
        new Check.Entry(
            "Кирки: кирка хозяйки сломалась",
            "Ты и Боря в глубокой пещере, на стене уголь. Боря умеет копать, в кирке хозяйки остался 1 блок. Смотри, потом постой рядом ещё минуту.",
            "Выкопал блок: кирка ломается (звук). Боря грустит, что сломалась кирка хозяйки. Копать дальше нечем: идёт к тебе. Через минуту один раз просит новую («Подойдёт деревянная кирка...» или похоже).",
            with -> byOre(with, WALL.get(0), 5.0, 8.0, b -> {
                coal(with.world3, WALL);
                can(true);
                sack(b, 1, 10.0);
            })
        ),
        new Check.Entry(
            "Кирки: другая кирка сломалась",
            "Ты и Боря в глубокой пещере, на стене уголь. Боря умеет копать, но кирки хозяйки у него нет: обычная деревянная, в ней 1 блок. Смотри.",
            "Выкопал блок: кирка ломается. Боря с досадой говорит, что кирка сломалась (не про хозяйку).",
            with -> byOre(with, WALL.get(0), 5.0, 8.0, b -> {
                coal(with.world3, WALL);
                can(true);
                sack(b, 0, 10.0);
                ItemStack pickaxe = new ItemStack(Items.WOODEN_PICKAXE);
                pickaxe.setDamageValue(pickaxe.getMaxDamage() - 1);
                b.bag().setItem(27, pickaxe);
            })
        ),
        new Check.Entry(
            "Кирки: устал посреди жилы",
            "Ты и Боря в глубокой пещере, на стене большая жила угля. Боря умеет копать, но сил у него чуть больше 3. Смотри.",
            "Копает, силы падают ниже 3: Боря бросает жилу и говорит тебе, что устал. Новый уголь больше не берёт.",
            with -> byOre(with, WALL.get(0), 5.0, 8.0, b -> {
                coal(with.world3, WALL);
                can(true);
                sack(b, 40, 3.04);
            })
        ),
        new Check.Entry(
            "Кирки: отдай мне руду",
            "Ты и Боря в глубокой пещере. Боря умеет копать, у него 5 угля, который он добыл сам. Нажми R. Сразу за первой кнопкой будет «Отдай мне руду»: нажми её.",
            "Боря подходит и кидает тебе под ноги 5 угля, говорит одно слово («Держи!» или похоже).",
            with -> inDeeper(with, b -> {
                can(true);
                sack(b, 40, 10.0);
                b.bag().setItem(0, new ItemStack(Items.COAL, 5));
                b.pickaxe().mines(Items.COAL, 5);
            })
        ),
        new Check.Entry(
            "Кирки: отдай мне руду, руды нет",
            "Ты и Боря в глубокой пещере. Боря умеет копать, своей руды у него нет. Нажми R.",
            "Сразу за первой кнопкой «Отдай мне руду», она серая, подпись «У Бори нет руды».",
            with -> inDeeper(with, b -> {
                can(true);
                sack(b, 40, 10.0);
            })
        ),
        new Check.Entry(
            "Кирки: руда дома в сундук",
            "Ты и Боря у домика. Боря умеет копать, у него 5 своего угля. В домике два сундука: у двери пустой, у дальней стены с углём. Стой и смотри.",
            "Боря идёт в домик и кладёт свой уголь в сундук у дальней стены, где уже лежит уголь, а не в пустой у двери.",
            with -> with.home(HOME).floor(HOME.getX() + 1, HOME.getZ() + 4, 2).acrossPrep(1, b -> {
                can(true);
                sack(b, 40, 10.0);
                b.bag().setItem(0, new ItemStack(Items.COAL, 5));
                b.pickaxe().mines(Items.COAL, 5);
                chestHome(b);
            })
        ),
        new Check.Entry(
            "Кирки: без сил, кровать рядом",
            "Ты и Боря в глубокой пещере, день. Боря без сил (1). В нескольких блоках стоит свободная кровать. Стой рядом.",
            "Боря идёт к кровати и ложится сам, хоть и день. Через 20 секунд сцена добавит ему сил почти до 7: просыпается; ты рядом, поэтому кровать оставляет и говорит, что выспался.",
            with -> inDeeper(with, b -> {
                day(with);
                can(true);
                sack(b, 40, 1.0);
                BlockPos toward = underBed(with.world3, with.you.blockPosition(), Direction.NORTH);
                if (toward != null) {
                    bed(with.world3, toward, Direction.NORTH);
                }

                toStrength(with, b, 6.95);
            })
        ),
        new Check.Entry(
            "Кирки: устал, ты поставил кровать",
            "Ты и Боря в глубокой пещере, день. Боря устал (сил 2,5). У тебя кровать: поставь её рядом с Борей.",
            "Боря сразу идёт и ложится, хоть и день, говорит «спасибо» (например «Ой, кровать! Спасибо!»). Через 20 секунд сцена добавит сил: просыпается; ты рядом, поэтому кровать оставляет и говорит, что выспался.",
            with -> inDeeper(with, b -> {
                day(with);
                can(true);
                sack(b, 40, 2.5);
                with.you.getInventory().add(new ItemStack(Items.RED_BED));
                toStrength(with, b, 6.95);
            })
        ),
        new Check.Entry(
            "Кирки: проснулся, ты недалеко",
            "Ты и Боря в глубокой пещере, день. Боря устал. У тебя кровать: поставь её рядом с Борей. Когда он ляжет, отойди блоков на 10 по пещере и жди.",
            "Через 20 секунд после того, как он лёг, Боря просыпается: ломает кровать, идёт к тебе с ней, кидает её тебе под ноги и говорит, что выспался.",
            with -> inDeeper(with, b -> {
                day(with);
                can(true);
                sack(b, 40, 2.5);
                with.you.getInventory().add(new ItemStack(Items.RED_BED));
                toStrength(with, b, 6.95);
            })
        ),
        new Check.Entry(
            "Кирки: проснулся, ты далеко",
            "Ты и Боря в глубокой пещере, день. Боря устал. У тебя кровать: поставь её рядом с Борей. Когда он ляжет, через 10 секунд сцена перенесёт тебя на 80 блоков, наверх.",
            "Боря просыпается: кровать пропала. Он незаметно появляется рядом с тобой, говорит «выспался, но меня одного в пещере не бросай» (лицо сперва довольное, потом недовольное) и кидает тебе кровать.",
            with -> inDeeper(with, b -> {
                day(with);
                can(true);
                sack(b, 40, 2.5);
                with.you.getInventory().add(new ItemStack(Items.RED_BED));
                toStrength(with, b, 6.95);
                byCarry(with, b);
            })
        ),
        new Check.Entry(
            "Кирки: ты лёг, второй кровати нет",
            "Ты и Боря в глубокой пещере, ночь. У тебя одна кровать: поставь её и ляг.",
            "Боря говорит, что второй кровати нет, в чате предупреждение, что Боря не может найти кровать.",
            with -> inDeeper(with, b -> {
                nights(with);
                can(true);
                sack(b, 40, 6.0);
                with.you.getInventory().add(new ItemStack(Items.RED_BED));
            })
        ),
        new Check.Entry(
            "Кирки: без сил, кровати нет",
            "Ты и Боря в глубокой пещере, день. Боря без сил (1), кроватей рядом нет. Стой рядом.",
            "Боря идёт за тобой шагом и просит выйти наверх, домой спать («Пойдём наверх, а? Мне бы поспать...» или похоже).",
            with -> inDeeper(with, b -> {
                day(with);
                can(true);
                sack(b, 40, 1.0);
            })
        ),
        new Check.Entry(
            "Кирки: подарок, «Шахта» закрыта",
            "Ты у домика, Боря рядом. Он ещё не учился копать, навыка «Шахта» у него нет. У тебя деревянная кирка: в первую минуту кинь её Боре (Q, глядя на него).",
            "Боря поднимает кирку, держит её рукой перед собой и говорит, что пока не умеет (например «Даже деревянной пока не умею, представляешь? Держи.»). На «Держи» кидает её тебе. В чате серым: «Боря пока не умеет копать киркой. Нужен навык «Шахта» в окне Бори (K).» Через минуту сцена вернёт Боре «Шахту».",
            with -> giftPickaxe(with, Items.WOODEN_PICKAXE, b -> {
                notCan();
                mineByBorya(false);
                Check.acrossPrep(1200, b2 -> mineByBorya(true));
            })
        ),
        new Check.Entry(
            "Кирки: подарок, ещё не учился",
            "Ты у домика, Боря рядом. Навык «Шахта» у него есть, но копать он ещё не учился. У тебя деревянная кирка: кинь её Боре.",
            "Боря держит кирку рукой перед собой, говорит, что пока не умеет, и на «Держи» кидает её тебе. В чате серым: «Боря пока не умеет копать киркой. Возьми его с собой в шахту.»",
            with -> giftPickaxe(with, Items.WOODEN_PICKAXE, b -> {
                notCan();
                mineByBorya(true);
            })
        ),
        new Check.Entry(
            "Кирки: подарок, каменная",
            "Ты у домика, Боря рядом. Он умеет копать только деревянной киркой. У тебя каменная кирка: кинь её Боре.",
            "Боря держит кирку рукой перед собой, говорит про каменную (например «Каменная? Я до неё ещё не дорос. Держи.») и на «Держи» кидает её тебе. В чате серым: «Боря пока не умеет этой киркой. Нужен навык в окне шахты (K).»",
            with -> giftPickaxe(with, Items.STONE_PICKAXE, b -> {
                mineByBorya(true);
                can(true);
            })
        ),
        new Check.Entry(
            "Кирки: кирку хозяйки не отдаёт",
            "Ты у домика, Боря рядом, навык «Каменная и золотая кирка» взят. У Бори кирка хозяйки и запасная простая деревянная. У тебя каменная кирка: кинь её Боре. Потом открой его инвентарь (Shift и правая кнопка по Боре).",
            "Каменную Боря оставляет себе, а тебе кидает простую деревянную. Кирка хозяйки осталась у него, хотя она слабее всех.",
            with -> giftPickaxe(with, Items.STONE_PICKAXE, b -> {
                mineByBorya(true);
                canStone(true, true);
                b.bag().setItem(37, new ItemStack(Items.WOODEN_PICKAXE));
            })
        ),
        new Check.Entry(
            "Кирки: копает киркой хозяйки",
            "Ты и Боря в глубокой пещере у стены с углём. Боря умеет копать, у него кирка хозяйки, а в руке простая деревянная. Подожди, пока он выкопает пару блоков угля, потом открой его инвентарь.",
            "Копает Боря киркой хозяйки: у неё полоска прочности стала короче, а у простой деревянной полная.",
            with -> byOre(with, WALL.get(0), 5.0, 8.0, b -> {
                coal(with.world3, WALL);
                can(true);
                sack(b, 40, 10.0);
                b.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.WOODEN_PICKAXE));
            })
        ),
        new Check.Entry(
            "Кирки: кирка хозяйки сломалась, есть запасная",
            "Ты и Боря в глубокой пещере у стены с углём. Боря умеет копать, в кирке хозяйки остался 1 блок, есть запасная деревянная. Смотри, потом постой рядом ещё минуту.",
            "Выкопал блок: кирка хозяйки ломается. Боря останавливается, стоит не меньше 3 секунд, глядит на пустую руку и грустно говорит про кирку хозяйки. Потом копает дальше запасной деревянной. Новую кирку у тебя не просит.",
            with -> byOre(with, WALL.get(0), 5.0, 8.0, b -> {
                coal(with.world3, WALL);
                can(true);
                sack(b, 1, 10.0);
                b.bag().setItem(37, new ItemStack(Items.WOODEN_PICKAXE));
            })
        ),
        new Check.Entry(
            "Кирки: капли лавы, лаву видно",
            "Ты и Боря в глубокой пещере. Рядом с потолка капает лава, а в полу ямка с лавой, её видно. В ямку не наступай. Стой минуту рядом с Борей.",
            "Про капли Боря молчит: «Видишь капли? Там лава.» не звучит.",
            with -> inDeeper(with, b -> {
                can(true);
                sack(b, 40, 10.0);
                with.world3.setBlock(DRIPPED_LAVA, Blocks.LAVA.defaultBlockState(), 2);
                pitByDeeper(with.world3);
            })
        ),
        new Check.Entry(
            "Кирки: своя жила",
            "Ты и Боря в глубокой пещере у стены с углём. Боря умеет копать: он начнёт копать жилу и через полминуты бросит. Когда бросит, сломай камень вплотную к углю, который он не докопал.",
            "Про этот уголь Боря молчит: «Уголь!» не говорит, это его жила.",
            with -> byOre(with, WALL.get(0), 5.0, 8.0, b -> {
                coal(with.world3, WALL);
                can(true);
                sack(b, 40, 10.0);
            })
        )
    );

    private PickaxeCheck() {
    }

    static BlockPos b(int x, int y, int z) {
        return new BlockPos(x, y, z);
    }

    static void coal(ServerLevel world3, List<BlockPos> oreVein) {
        int setDown = 0;

        for (BlockPos toward : oreVein) {
            for (BlockPos l : BlockPos.betweenClosed(toward.offset(-2, -2, -2), toward.offset(2, 2, 2))) {
                if (world3.getFluidState(l).is(FluidTags.LAVA)) {
                    world3.setBlock(l, Blocks.STONE.defaultBlockState(), 2);
                }
            }
        }

        for (BlockPos toward : oreVein) {
            if (!world3.getBlockState(toward).is(Blocks.COAL_ORE)) {
                world3.setBlock(toward, Blocks.COAL_ORE.defaultBlockState(), 2);
                setDown++;
            }
        }

        int removedItem = notYour(world3, oreVein);
        McFriend.LOGGER.info("ПРОВЕРКА | кирки: жила {} блоков, вернул углём {}, снял «твоё» {}", new Object[]{oreVein.size(), setDown, removedItem});
    }

    static int notYour(ServerLevel world3, List<BlockPos> fromWhere) {
        Placed mark = Placed.of(world3);
        ArrayDeque<BlockPos> queue = new ArrayDeque<>();
        Set<BlockPos> were = new HashSet<>();
        int removedItem = 0;

        for (BlockPos toward : fromWhere) {
            if (were.add(toward.immutable())) {
                queue.add(toward.immutable());
            }
        }

        while (!queue.isEmpty()) {
            BlockPos toward = queue.poll();
            if (mark.exists(toward)) {
                mark.tookOff(toward);
                removedItem++;
            }

            for (Direction d : Direction.values()) {
                BlockPos n2 = toward.relative(d);
                if (were.size() < 64 && world3.getBlockState(n2).is(BlockTags.COAL_ORES) && were.add(n2)) {
                    queue.add(n2);
                }
            }
        }

        return removedItem;
    }

    static Check.Scene byOreThere(Check.Scene with, BlockPos ore, BlockPos youThere, BlockPos boryaHere, Consumer<BoryaEntity> more) {
        MineCheck.loadThrough(with.world3, ore);
        withoutBed(with.world3, ore);
        float faceSkin = (float)(Math.atan2(ore.getZ() - youThere.getZ(), ore.getX() - youThere.getX()) * 180.0 / Math.PI) - 90.0F;
        return MineCheck.gettingUp(with, youThere, faceSkin).behindByYou().then(b -> {
            MineCheck.borya(b, boryaHere, with.you.getYRot());
            b.flip("ходить за мной", true);
            b.mine().calledOver(b);
            more.accept(b);
        });
    }

    static void niche(ServerLevel world3) {
        Placed mark = Placed.of(world3);
        int i = 0;

        for (int y = 42; y <= 46; y++) {
            for (int z = -3099; z <= -3095; z++) {
                String row = NICHE[i++];

                for (int dx = 0; dx < row.length(); dx++) {
                    BlockPos toward = new BlockPos(4413 + dx, y, z);

                    BlockState what = switch (row.charAt(dx)) {
                        case '#' -> Blocks.STONE.defaultBlockState();
                        case '.' -> Blocks.AIR.defaultBlockState();
                        case 'C' -> Blocks.COAL_ORE.defaultBlockState();
                        default -> null;
                    };
                    if (what != null && !world3.getBlockState(toward).equals(what)) {
                        world3.setBlock(toward, what, 2);
                    }

                    mark.tookOff(toward);
                }
            }
        }

        McFriend.LOGGER.info("ПРОВЕРКА | кирки: стена у ниши");
    }

    static void room(ServerLevel world3, PickaxeCheck.Wall wall) {
        Placed mark = Placed.of(world3);
        int x0 = ROOM.getX();
        int floor2 = ROOM.getY();
        int z0 = ROOM.getZ();

        for (int row = 0; row < ROOM_PLAN.length; row++) {
            for (int dx = 0; dx < ROOM_PLAN[row].length(); dx++) {
                char what = ROOM_PLAN[row].charAt(dx);

                for (int dy = 0; dy <= 4; dy++) {
                    BlockPos toward = new BlockPos(x0 + dx, floor2 + dy, z0 + row);
                    BlockState s = Blocks.STONE.defaultBlockState();
                    if (dy >= 1 && dy <= 3 && what == '.') {
                        s = Blocks.AIR.defaultBlockState();
                    } else if (dy >= 1 && dy <= 3 && what == 'W') {
                        s = switch (wall) {
                            case STONE -> Blocks.STONE.defaultBlockState();
                            case PASSAGE_WAY -> row == 1 ? Blocks.AIR.defaultBlockState() : Blocks.STONE.defaultBlockState();
                            case YOUR -> Blocks.COBBLESTONE.defaultBlockState();
                            case GROUND -> Blocks.DIRT.defaultBlockState();
                            case NO -> Blocks.AIR.defaultBlockState();
                        };
                    } else if (dy == 4 && what == '.' && (dx + row) % 4 == 0) {
                        s = Blocks.GLOWSTONE.defaultBlockState();
                    }

                    if (!world3.getBlockState(toward).equals(s)) {
                        world3.setBlock(toward, s, 2);
                    }

                    mark.tookOff(toward);
                }
            }
        }

        if (wall == PickaxeCheck.Wall.YOUR) {
            for (int row = 0; row <= 6; row++) {
                for (int dy = 0; dy <= 4; dy++) {
                    BlockPos toward = new BlockPos(x0 + 10, floor2 + dy, z0 + row);
                    world3.setBlock(toward, Blocks.COBBLESTONE.defaultBlockState(), 2);
                    mark.noteDown(toward);
                }
            }
        }

        for (ItemEntity in : world3.getEntitiesOfClass(ItemEntity.class, new AABB(x0, floor2, z0, x0 + 24, floor2 + 5, z0 + 13))) {
            in.discard();
        }

        McFriend.LOGGER.info("ПРОВЕРКА | кирки: комната для копания, стенка {}", wall);
    }

    static Check.Scene inRoom(Check.Scene with, PickaxeCheck.Wall wall, Consumer<BoryaEntity> more) {
        MineCheck.loadThrough(with.world3, ROOM_WALL);
        room(with.world3, wall);
        return byOreThere(with, ROOM_WALL, ROOM_YOU, ROOM_BORYA, more);
    }

    static Check.Scene inRoomOre(Check.Scene with, Map<BlockPos, Block> ore, Consumer<BoryaEntity> more) {
        MineCheck.loadThrough(with.world3, ROOM_ORE);
        room(with.world3, PickaxeCheck.Wall.NO);
        ore.forEach((where, what) -> with.world3.setBlock(where, what.defaultBlockState(), 2));
        return byOreThere(with, ROOM_ORE, ROOM_YOU_BY_ORE, ROOM_BORYA_BY_ORE, more);
    }

    static void stone(boolean taken) {
        if (MineProgress.take("к2") != taken) {
            OpenSkills.againKey("mine", "к2");
        }
    }

    static void canStone(boolean hadFirstIron, boolean hadFirstLapis) {
        can(true);
        stone(true);
        MineProgress.firstOre(hadFirstIron, hadFirstLapis);
    }

    static void take(String... skill) {
        for (String id : skill) {
            if (!MineProgress.take(id)) {
                OpenSkills.againKey("mine", id);
            }
        }
    }

    static void canIron(String... firstWas2) {
        canStone(true, true);
        take("к3");
        MineProgress.firstWas2(List.of(firstWas2));
    }

    static void red(ServerLevel world3) {
        oreVein(world3, List.of(RED_DEEPER), Blocks.DEEPSLATE_REDSTONE_ORE);
        oreVein(world3, List.of(RED), Blocks.REDSTONE_ORE);
    }

    static void aboveWall(ServerLevel world3) {
        Placed mark = Placed.of(world3);
        int i = 0;
        int switched = 0;

        for (int y = 43; y <= 53; y++) {
            for (int z = -3106; z <= -3098; z++) {
                String row = ABOVE_WALL[i++];

                for (int dx = 0; dx < row.length(); dx++) {
                    BlockPos toward = new BlockPos(4412 + dx, y, z);

                    Block what = switch (row.charAt(dx)) {
                        case '#' -> Blocks.STONE;
                        case 'C' -> Blocks.COAL_ORE;
                        case 'M' -> Blocks.COPPER_ORE;
                        case 'a' -> Blocks.ANDESITE;
                        case 'd' -> Blocks.DIRT;
                        case 'i' -> Blocks.DIORITE;
                        default -> Blocks.AIR;
                    };
                    if (!world3.getBlockState(toward).is(what)) {
                        world3.setBlock(toward, what.defaultBlockState(), 2);
                        switched++;
                    }

                    mark.tookOff(toward);
                }
            }
        }

        for (BlockPos toward : WALL) {
            if (world3.getBlockState(toward).is(Blocks.COAL_ORE)) {
                world3.setBlock(toward, Blocks.AIR.defaultBlockState(), 2);
            }
        }

        for (ItemEntity in : world3.getEntitiesOfClass(ItemEntity.class, new AABB(4410.0, 41.0, -3108.0, 4422.0, 55.0, -3096.0))) {
            in.discard();
        }

        McFriend.LOGGER.info("ПРОВЕРКА | кирки: место над стеной с углём, сменил блоков {}", switched);
    }

    static void aboveWallWithoutCorner(ServerLevel world3) {
        aboveWall(world3);

        for (BlockPos toward : ABOVE_WALL_COAL) {
            world3.setBlock(toward, Blocks.STONE.defaultBlockState(), 2);
        }
    }

    static void rain(Check.Scene with) {
        with.world3.getServer().overworld().setWeatherParameters(0, 6000, true, false);
        Check.weatherYouDat(with.world3.getServer(), true);
    }

    static int ground(ServerLevel world3, int x, int z) {
        return world3.getHeight(Types.MOTION_BLOCKING_NO_LEAVES, x, z);
    }

    static void withoutBox(ServerLevel world3) {
        for (int x = 4610; x <= 4652; x++) {
            for (int z = -3085; z <= -3079; z++) {
                int y = world3.getChunkSource().getGenerator().getBaseHeight(x, z, Types.OCEAN_FLOOR_WG, world3, world3.getChunkSource().randomState());

                for (int higher = 0; higher <= 4; higher++) {
                    BlockPos where = new BlockPos(x, y + higher, z);
                    if (world3.getBlockState(where).is(Blocks.DIRT)) {
                        world3.setBlock(where, Blocks.AIR.defaultBlockState(), 3);
                    }
                }

                for (int lower = 1; lower <= 5; lower++) {
                    BlockPos where = new BlockPos(x, y - lower, z);
                    if (world3.getBlockState(where).isAir()) {
                        world3.setBlock(where, (lower == 1 ? Blocks.GRASS_BLOCK : Blocks.DIRT).defaultBlockState(), 3);
                    }
                }
            }
        }
    }

    static void withoutFear() {
        if (OpenSkills.opens("borya", "бой")) {
            OpenSkills.againKey("borya", "бой");
        }

        OpenSkills.closesBranch("fight");
    }

    static void underArrow(BoryaEntity b) {
        if (arrow2 != null) {
            arrow2.discard();
        }

        ServerLevel world3 = (ServerLevel)b.level();
        int x = b.getBlockX() - 12;
        int z = b.getBlockZ();
        Skeleton skeleton = (Skeleton)EntityType.SKELETON.create(world3);
        skeleton.moveTo(x + 0.5, ground(world3, x, z), z + 0.5, -90.0F, 0.0F);
        skeleton.finalizeSpawn(world3, world3.getCurrentDifficultyAt(skeleton.blockPosition()), MobSpawnType.COMMAND, null);
        skeleton.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.BOW));
        ItemStack helmetItem = new ItemStack(Items.LEATHER_HELMET);
        helmetItem.set(DataComponents.UNBREAKABLE, new Unbreakable(false));
        skeleton.setItemSlot(EquipmentSlot.HEAD, helmetItem);
        skeleton.setDropChance(EquipmentSlot.HEAD, 0.0F);
        skeleton.setPersistenceRequired();
        skeleton.setNoAi(true);
        skeleton.setTarget(b);
        world3.addFreshEntity(skeleton);
        arrow2 = skeleton;
        McFriend.LOGGER.info("ПРОВЕРКА | стрела: Боря в {}, скелет в {}", b.blockPosition().toShortString(), skeleton.blockPosition().toShortString());
    }

    static void arrow(BoryaEntity b) {
        if (arrow2 != null && arrow2.isAlive() && b.level() instanceof ServerLevel world3) {
            Vec3 var4 = b.position().subtract(arrow2.position()).multiply(1.0, 0.0, 1.0).normalize();
            Arrow arrow = new Arrow(world3, arrow2, new ItemStack(Items.ARROW), new ItemStack(Items.BOW));
            arrow.setPos(b.getX() - var4.x * 2.0, b.getY() + b.getBbHeight() * 0.6, b.getZ() - var4.z * 2.0);
            arrow.shoot(var4.x, 0.0, var4.z, 2.0F, 0.0F);
            world3.addFreshEntity(arrow);
            McFriend.LOGGER.info("ПРОВЕРКА | стрела: пущена в Борю на бегу, он в {}", b.blockPosition().toShortString());
        }
    }

    static void runTally(BoryaEntity b, int runningSeconds, int excludedSeconds, boolean second) {
        b.longRun().setDown2(runningSeconds * 20L, excludedSeconds * 20L, second);
        McFriend.LOGGER
            .info(
                "ПРОВЕРКА | долгий бег: в счёт {} с бега, подряд не в счёт {} с, {}",
                new Object[]{runningSeconds, excludedSeconds, second ? "первая фраза уже была" : "первой фразы ещё не было"}
            );
    }

    static void withoutTrackOnPrepStripe(ServerLevel world3) {
        world3.getChunk(RUN_BED.getX() >> 4, RUN_BED.getZ() >> 4);

        for (int y = 55; y <= 75; y++) {
            for (int dz = 0; dz >= -1; dz--) {
                BlockPos p = new BlockPos(RUN_BED.getX(), y, RUN_BED.getZ() + dz);
                if (world3.getBlockState(p).getBlock() instanceof BedBlock) {
                    world3.setBlock(p, Blocks.AIR.defaultBlockState(), 18);
                }
            }
        }

        int x = RUN_HOME.getX();
        int z = RUN_HOME.getZ();
        world3.getChunk(x >> 4, z >> 4);
        int y = world3.getChunkSource().getGenerator().getBaseHeight(x, z, Types.OCEAN_FLOOR_WG, world3, world3.getChunkSource().randomState());
        if (world3.getBlockState(new BlockPos(x - 2, y, z - 2)).is(Blocks.OAK_PLANKS)) {
            for (int dx = -3; dx <= 3; dx++) {
                for (int dz = -3; dz <= 4; dz++) {
                    for (int h = 0; h <= 10; h++) {
                        world3.setBlock(new BlockPos(x + dx, y + h, z + dz), Blocks.AIR.defaultBlockState(), 2);
                    }

                    world3.setBlock(new BlockPos(x + dx, y - 1, z + dz), Blocks.GRASS_BLOCK.defaultBlockState(), 2);
                }
            }

            McFriend.LOGGER.info("ПРОВЕРКА | домик сцены «Долгий бег: у дома» у полосы убран");
        }
    }

    static void runBed(ServerLevel world3) {
        int x = RUN_BED.getX();
        int z = RUN_BED.getZ();
        int y = ground(world3, x, z);
        BlockState bed = (BlockState)Blocks.RED_BED.defaultBlockState().setValue(BedBlock.FACING, Direction.NORTH);
        world3.setBlock(new BlockPos(x, y, z), (BlockState)bed.setValue(BedBlock.PART, BedPart.FOOT), 2);
        world3.setBlock(new BlockPos(x, y, z - 1), (BlockState)bed.setValue(BedBlock.PART, BedPart.HEAD), 2);
    }

    static void longRun(Check.Scene with, int AHEAD, double behindUs, int runningSeconds, int excludedSeconds, boolean second, boolean byHome) {
        int x = 4712 + AHEAD;
        int z = -3169;
        with.world3.getChunk(x >> 4, z >> 4);
        withoutTrackOnPrepStripe(with.world3);
        with.home(byHome ? RUN_HOME : HomeIdCheck.HOME);
        with.onPrepPlace(new BlockPos(x, ground(with.world3, x, z), z), -90.0F).behindByYou().then(b -> {
            int bX = (int)Math.floor(x + 0.5 - behindUs);
            b.teleportTo(x + 0.5 - behindUs, ground(with.world3, bX, z), z + 0.5);
            MineProgress.reset();
            sack(b, 0, 10.0);
            runTally(b, runningSeconds, excludedSeconds, second);
        });
    }

    static Check.Scene bySummary(Check.Scene with, boolean behindByYou, Consumer<BoryaEntity> more) {
        MineCheck.loadThrough(with.world3, SUMMARY_ORE);
        withoutBed(with.world3, SUMMARY_ORE);
        aboveWallWithoutCorner(with.world3);
        Check.Scene sceneRef = MineCheck.gettingUp(with, SUMMARY_POCKET, 90.0F);
        return (behindByYou ? sceneRef.behindByYou() : sceneRef).then(b -> {
            aboveWallWithoutCorner(with.world3);
            MineCheck.borya(b, ABOVE_WALL_BORYA, 90.0F);
            b.flip("ходить за мной", behindByYou);
            if (behindByYou) {
                b.mine().calledOver(b);
            }

            canIron("золото", "красная", "алмаз", "изумруд");
            sack(b, 0, 10.0);
            b.bag().setItem(27, new ItemStack(Items.IRON_PICKAXE));
            more.accept(b);
        });
    }

    static void ledgeStep(ServerLevel world3) {
        Placed mark = Placed.of(world3);
        int switched = 0;

        for (int z = -3104; z <= -3084; z++) {
            for (int x = 4646; x <= 4661; x++) {
                int top = x <= 4653 ? 61 : 63;

                for (int y = 57; y <= 70; y++) {
                    BlockPos toward = new BlockPos(x, y, z);
                    BlockState what = (y < top ? Blocks.DIRT : (y == top ? Blocks.GRASS_BLOCK : Blocks.AIR)).defaultBlockState();
                    if (!world3.getBlockState(toward).equals(what)) {
                        world3.setBlock(toward, what, 2);
                        switched++;
                    }

                    mark.tookOff(toward);
                }
            }
        }

        for (ItemEntity in : world3.getEntitiesOfClass(ItemEntity.class, new AABB(4643.0, 55.0, -3106.0, 4663.0, 72.0, -3082.0))) {
            in.discard();
        }

        McFriend.LOGGER.info("ПРОВЕРКА | уступ в 2 блока у {}, {}: сменил блоков {}", new Object[]{4653, -3094, switched});
    }

    static void stair(Check.Scene with, int soilCount) {
        with.world3.getChunk(290, -194);
        ledgeStep(with.world3);
        with.world3.getServer().overworld().setDayTime(121500L);
        BoryaProgress.clockShift(with.world3.getServer().overworld());
        with.home(HomeIdCheck.HOME);
        with.onPrepPlace(new BlockPos(4658, 64, -3094), 90.0F).behindByYou().then(b -> {
            b.teleportTo(4650.5, 62.0, -3093.5);
            MineProgress.reset();
            sack(b, 0, 10.0);
            b.bag().setItem(35, new ItemStack(Items.DIRT, soilCount));
        });
    }

    static Check.Scene askedDay(Check.Scene with, int far, Consumer<BoryaEntity> more) {
        return with.floor(4650, -3082, far).acrossPrep(1, b -> {
            MineProgress.reset();
            withoutFear();
            mineByBorya(true);
            sack(b, 0, 10.0);
            withoutBox(with.world3);
            b.mine().self().lot(b, true);
            more.accept(b);
        });
    }

    static Check.Scene askedNights(Check.Scene with, Consumer<BoryaEntity> more, String... skill) {
        FightProgress.reset();
        OpenSkills.opens2("borya", "бой");

        for (String skillName : skill) {
            OpenSkills.opens2("fight", skillName);
        }

        ServerLevel top = with.world3.getServer().overworld();
        long now2 = top.getDayTime();
        top.setDayTime(now2 - Math.floorMod(now2, 24000L) + 12400L);
        BoryaProgress.clockShift(top);
        return with.home(HomeIdCheck.HOME).bed().acrossPrep(1, b -> {
            MineProgress.reset();
            sack(b, 0, 10.0);
            b.mine().self().lotNights(b, true);
            more.accept(b);
        }).acrossPrep(142, b -> {
            long hour = top.getDayTime();
            top.setDayTime(hour - Math.floorMod(hour, 24000L) + 12600L);
            BoryaProgress.clockShift(top);
        });
    }

    static void zombieByDoor(Check.Scene with) {
        int x = HomeIdCheck.HOME.getX();
        int z = HomeIdCheck.HOME.getZ() + 11;
        Zombie zombie = (Zombie)EntityType.ZOMBIE.create(with.world3);
        zombie.moveTo(x + 0.5, ground(with.world3, x, z), z + 0.5, 180.0F, 0.0F);
        zombie.setPersistenceRequired();
        zombie.setHealth(6.0F);
        zombie.setTarget(with.you);
        with.world3.addFreshEntity(zombie);
        McFriend.LOGGER.info("ПРОВЕРКА | ночная просьба: зомби у двери, {}", zombie.blockPosition().toShortString());
    }

    static void hunger(BoryaEntity b) {
        b.addTag("голод_без_жребия");
        HungerCheck.satiety(b, 4.0);
    }

    static void withAxe(BoryaEntity b) {
        b.bag().setItem(0, new ItemStack(Items.WOODEN_AXE));
    }

    static Check.Scene underRoof(Check.Scene with, boolean dirtBased, Consumer<BoryaEntity> more) {
        BlockPos where = HomeIdCheck.HOME;
        int x = where.getX();
        int z = where.getZ();
        with.home(where).bed().treeOnPrepGround(x, z + 14);
        if (dirtBased) {
            int y = with.world3.getChunkSource().getGenerator().getBaseHeight(x, z, Types.OCEAN_FLOOR_WG, with.world3, with.world3.getChunkSource().randomState());

            for (int dx = -2; dx <= 2; dx++) {
                for (int dz = -2; dz <= 2; dz++) {
                    with.world3.setBlock(new BlockPos(x + dx, y + 4, z + dz), Blocks.DIRT.defaultBlockState(), 2);

                    for (int h = 0; h < 4 && (Math.abs(dx) == 2 || Math.abs(dz) == 2); h++) {
                        BlockPos wall = new BlockPos(x + dx, y + h, z + dz);
                        if (!(with.world3.getBlockState(wall).getBlock() instanceof DoorBlock)) {
                            with.world3.setBlock(wall, Blocks.DIRT.defaultBlockState(), 2);
                        }
                    }
                }
            }
        }

        return with.acrossPrep(1, b -> {
            MineProgress.reset();
            sack(b, 0, 10.0);
            more.accept(b);
        });
    }

    static Check.Scene inWell(Check.Scene with, Consumer<BoryaEntity> more) {
        return with.floor(4650, -3082, 6).acrossPrep(1, b -> {
            MineProgress.reset();
            withoutBox(with.world3);
            sack(b, 0, 10.0);
            int x = 4644;
            int z = -3082;
            int top = ground(with.world3, x, z);

            for (int y = top - 4; y < top + 3; y++) {
                with.world3.setBlock(new BlockPos(x, y, z), Blocks.AIR.defaultBlockState(), 3);
            }

            b.teleportTo(x + 0.5, top - 4, z + 0.5);
            McFriend.LOGGER.info("ПРОВЕРКА | колодец: дно {} {} {}, земля наверху на {}", new Object[]{x, top - 4, z, top});
            more.accept(b);
        });
    }

    static void byWallWithPickaxes(ServerLevel world3, BoryaEntity b, String[] stillTaken, Item... pickaxes) {
        coal(world3, WALL);
        canIron("золото", "красная", "алмаз", "изумруд");
        take(stillTaken);
        sack(b, 0, 10.0);

        for (Item pickaxe : pickaxes) {
            ((SimpleContainer)b.bag()).addItem(new ItemStack(pickaxe));
        }
    }

    static void coalHow(ServerLevel world3, List<BlockPos> oreVein) {
        for (BlockPos toward : oreVein) {
            if (!world3.getBlockState(toward).is(Blocks.COAL_ORE)) {
                world3.setBlock(toward, Blocks.COAL_ORE.defaultBlockState(), 2);
            }
        }
    }

    static void pitLava(ServerLevel world3, BlockPos toward) {
        for (Direction d : new Direction[]{Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST}) {
            BlockPos r2 = toward.relative(d);
            if (!world3.getBlockState(r2).isCollisionShapeFullBlock(world3, r2)) {
                world3.setBlock(r2, Blocks.STONE.defaultBlockState(), 2);
            }
        }

        world3.setBlock(toward, Blocks.LAVA.defaultBlockState(), 2);
        McFriend.LOGGER.info("ПРОВЕРКА | кирки: ямка лавы в {}", toward.toShortString());
    }

    static BlockPos lavaClose(ServerLevel world3, BlockPos ore, BlockPos you) {
        List<Direction> sides = new ArrayList<>(List.of(Direction.values()));
        double dX = ore.getX() - you.getX();
        double dZ = ore.getZ() - you.getZ();
        sides.sort(Comparator.comparingDouble(dx -> dx.getAxis().isVertical() ? 10.0 : -(dx.getStepX() * dX + dx.getStepZ() * dZ)));

        for (Direction d : sides) {
            BlockPos toward = ore.relative(d);
            if (world3.getBlockState(toward).is(BlockTags.BASE_STONE_OVERWORLD)) {
                boolean closes = true;

                for (Direction e : Direction.values()) {
                    BlockPos r2 = toward.relative(e);
                    if (!r2.equals(ore) && !world3.getBlockState(r2).isCollisionShapeFullBlock(world3, r2)) {
                        closes = false;
                        break;
                    }
                }

                if (closes) {
                    world3.setBlock(toward, Blocks.LAVA.defaultBlockState(), 2);
                    McFriend.LOGGER.info("ПРОВЕРКА | кирки: лава вплотную за углём {} — в {}", ore.toShortString(), toward.toShortString());
                    return toward.immutable();
                }
            }
        }

        McFriend.LOGGER.info("ПРОВЕРКА | кирки: за углём {} места для лавы нет", ore.toShortString());
        return null;
    }

    static BlockPos pitByDeeper(ServerLevel world3) {
        for (int r = 3; r <= 4; r++) {
            for (int dx = -r; dx <= r; dx++) {
                for (int dz = -r; dz <= r; dz++) {
                    if (Math.max(Math.abs(dx), Math.abs(dz)) == r) {
                        BlockPos floor2 = DEEPER2.offset(dx, -1, dz);
                        if (world3.getBlockState(floor2).isCollisionShapeFullBlock(world3, floor2) && world3.getBlockState(floor2.above()).isAir() && world3.getBlockState(floor2.above(2)).isAir()) {
                            pitLava(world3, floor2);
                            return floor2;
                        }
                    }
                }
            }
        }

        return null;
    }

    static BlockPos coalAtPit(ServerLevel world3) {
        for (int r = 3; r <= 4; r++) {
            for (int dx = -r; dx <= r; dx++) {
                for (int dz = -r; dz <= r; dz++) {
                    if (Math.max(Math.abs(dx), Math.abs(dz)) == r) {
                        BlockPos floor2 = DEEPER2.offset(dx, -1, dz);
                        if (opensFloor(world3, floor2)) {
                            for (Direction d : net.minecraft.core.Direction.Plane.HORIZONTAL) {
                                BlockPos pitCount = floor2.relative(d);
                                if (opensFloor(world3, pitCount) && Math.max(Math.abs(pitCount.getX() - DEEPER2.getX()), Math.abs(pitCount.getZ() - DEEPER2.getZ())) >= 3) {
                                    world3.setBlock(floor2, Blocks.COAL_ORE.defaultBlockState(), 2);
                                    pitLava(world3, pitCount);
                                    McFriend.LOGGER.info("ПРОВЕРКА | кирки: уголь в полу {}, ямка лавы вплотную {}", floor2.toShortString(), pitCount.toShortString());
                                    return floor2;
                                }
                            }
                        }
                    }
                }
            }
        }

        return null;
    }

    static boolean opensFloor(ServerLevel world3, BlockPos floor2) {
        return world3.getBlockState(floor2).isCollisionShapeFullBlock(world3, floor2) && world3.getBlockState(floor2.above()).isAir() && world3.getBlockState(floor2.above(2)).isAir();
    }

    static void withoutLavaByDeeper(ServerLevel world3) {
        if (world3.getFluidState(DRIPPED_LAVA).is(FluidTags.LAVA)) {
            world3.setBlock(DRIPPED_LAVA, Blocks.STONE.defaultBlockState(), 2);
        }

        for (BlockPos toward : BlockPos.betweenClosed(DEEPER2.offset(-5, -1, -5), DEEPER2.offset(5, -1, 5))) {
            if (world3.getFluidState(toward).is(FluidTags.LAVA) || world3.getBlockState(toward).is(Blocks.COAL_ORE)) {
                world3.setBlock(toward, Blocks.STONE.defaultBlockState(), 2);
            }
        }
    }

    static void mineByBorya(boolean opens) {
        if (OpenSkills.mine() != opens) {
            OpenSkills.againKey("borya", "шахта");
        }
    }

    static Check.Scene giftPickaxe(Check.Scene with, Item what, Consumer<BoryaEntity> more) {
        return with.floor(HOME.getX() + 1, HOME.getZ() + 4, 2).acrossPrep(1, b -> {
            sack(b, 40, 10.0);
            more.accept(b);
            with.you.getInventory().add(new ItemStack(what));
        });
    }

    static Check.Scene byOre(Check.Scene with, BlockPos ore, double offFrom, double to, Consumer<BoryaEntity> more) {
        MineCheck.loadThrough(with.world3, ore);
        withoutBed(with.world3, ore);
        BlockPos you = BuildingsCheck.nearby(with.world3, ore, offFrom, to);
        if (you == null) {
            McFriend.LOGGER.warn("ПРОВЕРКА | кирки: у руды {} негде встать", ore.toShortString());
            return with;
        } else {
            float faceSkin = (float)(Math.atan2(ore.getZ() - you.getZ(), ore.getX() - you.getX()) * 180.0 / Math.PI) - 90.0F;
            return MineCheck.gettingUp(with, you, faceSkin).behindByYou().then(b -> {
                BlockPos toward = BuildingsCheck.nearby(with.world3, with.you.blockPosition(), 1.0, 3.0);
                if (toward != null) {
                    MineCheck.borya(b, toward, with.you.getYRot());
                }

                b.flip("ходить за мной", true);
                b.mine().calledOver(b);
                more.accept(b);
            });
        }
    }

    static void withoutBed(ServerLevel world3, BlockPos center) {
        int removedValue = 0;

        for (BlockPos toward : BlockPos.betweenClosed(center.offset(-16, -6, -16), center.offset(16, 6, 16))) {
            if (world3.getBlockState(toward).getBlock() instanceof BedBlock) {
                world3.setBlock(toward, Blocks.AIR.defaultBlockState(), 18);
                removedValue++;
            }
        }

        if (removedValue > 0) {
            McFriend.LOGGER.info("ПРОВЕРКА | кирки: убрал кроватей прошлых проб {}", removedValue / 2);
        }
    }

    static Check.Scene there(Check.Scene with, BlockPos you, BlockPos ore, Consumer<BoryaEntity> more) {
        MineCheck.loadThrough(with.world3, you);
        mineByBorya(true);
        withoutBed(with.world3, you);
        float faceSkin = (float)(Math.atan2(ore.getZ() - you.getZ(), ore.getX() - you.getX()) * 180.0 / Math.PI) - 90.0F;
        return MineCheck.gettingUp(with, you, faceSkin).behindByYou().then(b -> {
            BlockPos toward = BuildingsCheck.nearby(with.world3, with.you.blockPosition(), 1.0, 3.0);
            if (toward != null) {
                MineCheck.borya(b, toward, with.you.getYRot());
            }

            b.flip("ходить за мной", true);
            b.mine().calledOver(b);
            more.accept(b);
        });
    }

    static Check.Scene inDeeper(Check.Scene with, Consumer<BoryaEntity> more) {
        withoutLavaByDeeper(with.world3);
        return there(with, DEEPER2, IRON.get(0), more);
    }

    static void oreVein(ServerLevel world3, List<BlockPos> where, Block ore) {
        Placed mark = Placed.of(world3);
        int setDown = 0;

        for (BlockPos toward : where) {
            if (!world3.getBlockState(toward).is(ore)) {
                world3.setBlock(toward, ore.defaultBlockState(), 2);
                setDown++;
            }

            mark.tookOff(toward);
        }

        McFriend.LOGGER.info("ПРОВЕРКА | кирки: жила {} блоков ({}), вернул {}", new Object[]{where.size(), ore.getName().getString(), setDown});
    }

    static void onlyWellThenHere(BoryaEntity b) {
        Set<String> deck = b.met().deck(Lines.MINE_NOT_TAKE2);

        for (Lines.Phrase phrase : Lines.all(Lines.MINE_NOT_TAKE2)) {
            if (!phrase.text().startsWith("Ну вот,")) {
                deck.add(phrase.text());
            }
        }
    }

    static void iron(ServerLevel world3) {
        for (BlockPos toward : IRON) {
            if (!world3.getBlockState(toward).is(Blocks.IRON_ORE)) {
                world3.setBlock(toward, Blocks.IRON_ORE.defaultBlockState(), 2);
            }
        }
    }

    static void notCan() {
        MineProgress.reset();
    }

    static void can(boolean hadFirstCoal) {
        MineProgress.reset();
        stone(false);
        Underground.hintNow = false;
        MineProgress.plusLevelN();
        MineProgress.showPickaxe();
        if (hadFirstCoal) {
            MineProgress.firstCoalWillSay();
        }
    }

    static void sack(BoryaEntity b, int blocksPerPickaxe, double strength) {
        for (int i = 0; i < b.bag().getContainerSize(); i++) {
            b.bag().setItem(i, ItemStack.EMPTY);
        }

        b.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
        if (blocksPerPickaxe > 0) {
            ItemStack pickaxe = FormerOwnerPickaxe.newName();
            pickaxe.setDamageValue(Math.max(0, pickaxe.getMaxDamage() - blocksPerPickaxe));
            b.bag().setItem(27, pickaxe);
        }

        b.bag().setItem(35, new ItemStack(Items.DIRT, 64));
        b.meters().set("энергия", strength);
        HungerCheck.satiety(b, 10.0);
    }

    static void bed(ServerLevel world3, BlockPos feet, Direction whereTo) {
        BlockState toward = (BlockState)Blocks.RED_BED.defaultBlockState().setValue(BedBlock.FACING, whereTo);
        world3.setBlock(feet, (BlockState)toward.setValue(BedBlock.PART, BedPart.FOOT), 3);
        world3.setBlock(feet.relative(whereTo), (BlockState)toward.setValue(BedBlock.PART, BedPart.HEAD), 3);
    }

    static BlockPos underBed(ServerLevel world3, BlockPos you, Direction whereTo) {
        for (int r = 3; r <= 7; r++) {
            for (BlockPos toward : BlockPos.betweenClosed(you.offset(-r, -2, -r), you.offset(r, 2, r))) {
                if (toward.distManhattan(you) >= 3
                    && Terrain.standable(world3, toward, 2.0)
                    && Terrain.standable(world3, toward.relative(whereTo), 2.0)
                    && toward.relative(whereTo).getY() == toward.getY()) {
                    return toward.immutable();
                }
            }
        }

        return null;
    }

    static BlockPos lavaBehindStone(ServerLevel world3, BlockPos ore) {
        for (BlockPos toward : BlockPos.betweenClosed(ore.offset(-2, -2, -2), ore.offset(2, 2, 2))) {
            if (!toward.equals(ore) && (world3.getBlockState(toward).is(BlockTags.BASE_STONE_OVERWORLD) || world3.getFluidState(toward).is(FluidTags.LAVA))) {
                boolean closes = true;

                for (Direction d : Direction.values()) {
                    BlockState nearby = world3.getBlockState(toward.relative(d));
                    if (!nearby.is(BlockTags.BASE_STONE_OVERWORLD) || toward.relative(d).equals(ore)) {
                        closes = false;
                        break;
                    }
                }

                if (closes) {
                    world3.setBlock(toward, Blocks.LAVA.defaultBlockState(), 2);
                    McFriend.LOGGER.info("ПРОВЕРКА | кирки: лава за камнем у угля {} — в {}", ore.toShortString(), toward.toShortString());
                    return toward.immutable();
                }
            }
        }

        McFriend.LOGGER.warn("ПРОВЕРКА | кирки: за углём {} не нашлось камня под лаву", ore.toShortString());
        return null;
    }

    static void day(Check.Scene with) {
        ServerLevel top = with.world3.getServer().overworld();
        long now2 = top.getDayTime();
        top.setDayTime(now2 - Math.floorMod(now2, 24000L) + 1000L);
    }

    static void nights(Check.Scene with) {
        ServerLevel top = with.world3.getServer().overworld();
        long now2 = top.getDayTime();
        top.setDayTime(now2 - Math.floorMod(now2, 24000L) + 14000L);
    }

    static void toStrength(Check.Scene with, BoryaEntity b, double strength) {
        Check.wait2(who2 -> who2.isSleeping(), who2 -> Check.acrossPrep(400, b2 -> {
            if (b2.isSleeping()) {
                b2.meters().set("энергия", strength);
                McFriend.LOGGER.info("ПРОВЕРКА | кирки: спит 20 с — сил {}", strength);
            }
        }));
    }

    static void byCarry(Check.Scene with, BoryaEntity b) {
        Check.wait2(who2 -> who2.isSleeping(), who2 -> Check.acrossPrep(200, b2 -> {
            int x = with.you.getBlockX() - 80;
            int z = with.you.getBlockZ();
            MineCheck.loadThrough(with.world3, new BlockPos(x, 0, z));
            int y = with.world3.getHeight(Types.MOTION_BLOCKING_NO_LEAVES, x, z);
            with.you.teleportTo(with.world3, x + 0.5, y, z + 0.5, 0.0F, 0.0F);
            McFriend.LOGGER.info("ПРОВЕРКА | кирки: ты унесён наверх, {} {} {}", new Object[]{x, y, z});
        }));
    }

    static void chestHome(BoryaEntity b) {
        ServerLevel world3 = (ServerLevel)b.level();
        HomeMemory.Home home = b.home().home();
        if (home != null) {
            BlockPos far = new BlockPos(HOME.getX() + 1, home.lower(), HOME.getZ() - 1);
            BlockPos byDoor = new BlockPos(HOME.getX() - 1, home.lower(), HOME.getZ() + 1);
            world3.setBlock(far, Blocks.CHEST.defaultBlockState(), 3);
            world3.setBlock(byDoor, Blocks.CHEST.defaultBlockState(), 3);
            Container a = net.donila.friend.box.Box.at(world3, far);
            Container in = net.donila.friend.box.Box.at(world3, byDoor);
            if (a != null) {
                a.clearContent();
                a.setItem(0, new ItemStack(Items.COAL, 3));
            }

            if (in != null) {
                in.clearContent();
            }
        }
    }

    enum Wall {
        STONE,
        PASSAGE_WAY,
        YOUR,
        GROUND,
        NO;
    }
}
