package net.donila.friend.debug;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Consumer;
import net.donila.friend.platform.Platform;
import net.donila.friend.McFriend;
import net.donila.friend.box.Box;
import net.donila.friend.diary.Where;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.entity.ModEntities;
import net.donila.friend.home.Placed;
import net.donila.friend.skills.MineProgress;
import net.donila.friend.task.AngryInMine;
import net.donila.friend.task.HimselfIntoMine;
import net.donila.friend.task.OwnMine;
import net.donila.friend.wheel.Wheel;
import net.donila.friend.wheel.WheelPick;


import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.Container;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.ClipContext.Block;
import net.minecraft.world.level.ClipContext.Fluid;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.phys.HitResult.Type;
import net.minecraft.world.phys.Vec3;

public final class SelfCheck {
    static final BlockPos HOME = new BlockPos(3892, 0, -3132);
    static final BlockPos HOME_ORE_VEIN = new BlockPos(3880, 0, -611);
    static final int R = 2;
    public static final List<Check.Entry> ITEM = List.of(
        new Check.Entry(
            "Сам в шахту: первый поход",
            "Ты у домика, Боря рядом, у него железные кирки. У тебя факелы и кирка. Нажми R, выбери «Попросить…», потом «Сходи в шахту». Иди за Борей и держись рядом: уйдёшь от него наверх, он бросит поход и пойдёт за тобой.",
            "Боря отходит от домика дальше 32 блоков, копает вход и лестницу вниз. Руду, что видит в стенах, выкапывает всю. По пути заглядывает в пещеры и возвращается в свой ход. Руды мало: копает коридор с ветками. Набрал руду или прошло 20 минут: поднимается и отдаёт её тебе.",
            with -> home2(with, SelfCheck.Mine.ANEW, true, false, true)
        ),
        new Check.Entry(
            "Сам в шахту: зовёшь посреди похода",
            "Ты у домика. Боря уже идёт в шахту: сцена попросила за тебя. Подожди две минуты, подойди к входу и нажми R, потом «Иди за мной».",
            "Боря отвечает и сам поднимается из шахты. Отдаёт тебе руду, что успел накопать, и идёт за тобой.",
            with -> home2(with, SelfCheck.Mine.ANEW, true, true, true)
        ),
        new Check.Entry(
            "Сам в шахту: под ступенью провалился пол",
            "Ты у домика. Боря уже идёт в шахту: сцена попросила за тебя. Подожди две минуты, подойди к входу и нажми R, потом «Иди за мной». Боря пойдёт наверх по своей лестнице. Под ступенью, на которую он встанет, и под ступенью ниже пропадёт пол: он провалится в ямку.",
            "Боря чинит ступени или, если за полминуты не выходит, выкапывается наверх сам. К тебе приходит не позже чем через полторы минуты.",
            with -> {
                home2(with, SelfCheck.Mine.ANEW, true, true, true);
                floorWillFall(with);
            }
        ),
        new Check.Entry(
            "Сам в шахту: на краю ступени",
            "Ты у домика. Боря уже идёт в шахту: сцена попросила за тебя. Подожди две минуты, подойди к входу и нажми R, потом «Иди за мной». Боря пойдёт наверх по своей лестнице. Перед ним в лестнице появится дырка, а сам он окажется на самом краю своей ступени.",
            "Боря отступает от края на свою ступень, закладывает дырку блоком и поднимается дальше. На месте не стоит.",
            with -> {
                home2(with, SelfCheck.Mine.ANEW, true, true, true);
                onPrepEdgeStep(with);
            }
        ),
        new Check.Entry(
            "Сам в шахту: ты пришёл и уходишь",
            "Ты у домика. Боря уже идёт в шахту: сцена попросила за тебя. Подожди две минуты, спустись к нему по его лестнице и постой рядом. Потом поднимись наверх и отойди от входа.",
            "Ты подошёл: Боря радуется, говорит и копает дальше. Ты ушёл наверх: Боря говорит, поднимается за тобой, отдаёт руду и ходит за тобой.",
            with -> home2(with, SelfCheck.Mine.ANEW, true, true, true)
        ),
        new Check.Entry(
            "Сам в шахту: второй поход",
            "Сначала пройди сцену первого похода. Ты у домика, шахта Бори уже выкопана. Нажми R, выбери «Попросить…», потом «Сходи в шахту». Иди за Борей.",
            "Боря идёт к старому входу и спускается по готовой лестнице. Новую лестницу не копает. Копает дальше на этажах, с того места, где бросил.",
            with -> home2(with, SelfCheck.Mine.FORMER, true, false, true)
        ),
        new Check.Entry(
            "Сам в шахту: тебя нет рядом",
            "Ты у домика. Боря уже идёт в шахту: сцена попросила за тебя. Уйди от домика дальше 100 блоков. Вернись через 15 минут и открой сундук в домике.",
            "В сундуке руда. Боря у домика.",
            with -> home2(with, SelfCheck.Mine.ANEW, true, true, true)
        ),
        new Check.Entry(
            "Сам в шахту: вышел из мира посреди похода",
            "Ты у домика. Боря уже идёт в шахту: сцена попросила за тебя. Подожди две минуты, выйди из мира и зайди снова. Иди к входу в шахту.",
            "Боря продолжает поход с того же места: копает дальше, руду не потерял. Потом поднимается и отдаёт её тебе.",
            with -> home2(with, SelfCheck.Mine.ANEW, true, true, true)
        ),
        new Check.Entry(
            "Сам в шахту: дождь",
            "Ты у домика, идёт дождь. Нажми R, выбери «Попросить…», потом «Сходи в шахту». Открой «Попросить…» ещё раз. Подожди минуту: дождь кончится.",
            "Боря говорит, что сходит после дождя, и в шахту не идёт. Кнопка «Сходи в шахту» стала серая: «Пойдёт после дождя». Дождь кончился: Боря сам идёт в шахту.",
            with -> {
                home2(with, SelfCheck.Mine.ANEW, true, false, true);
                weather(with.world3.getServer(), true);
                with.acrossPrep(1200, b -> weather(with.world3.getServer(), false));
            }
        ),
        new Check.Entry(
            "Сам в шахту: ночью",
            "Ты у домика, ночь. Нажми R, выбери «Попросить…», потом «Сходи в шахту».",
            "Боря идёт в шахту, а не в кровать: под землёй ночь не важна. Спать ляжет, когда вернётся.",
            with -> home2(with.nights(), SelfCheck.Mine.ANEW, true, false, true)
        ),
        new Check.Entry(
            "Сам в шахту: зомби в шахте",
            "Ты у домика. Боря уже идёт в шахту: сцена попросила за тебя. Подожди две с половиной минуты и спустись по его лестнице: на ней появится зомби и пойдёт на Борю.",
            "Боря бросает копать и разбирается с зомби, как обычно. Потом возвращается в шахту и копает дальше. Здоровья осталось мало: идёт домой.",
            with -> home2(with, SelfCheck.Mine.ANEW, true, true, true).acrossPrep(3000, b -> zombie(with, b))
        ),
        new Check.Entry(
            "Сам в шахту: зомби, тебя нет рядом",
            "Ты наблюдатель, висишь у домика. Боря уже идёт в шахту: сцена попросила за тебя. Лети за ним, сквозь камень тоже можно. Через минуту, когда Боря спустится ступеней на двенадцать, на его лестнице в восьми ступенях выше него появится зомби.",
            "Боря не дерётся, не бежит домой и в коробку не садится. Он ставит между собой и зомби стену в 2–4 блока. Зомби остался между ним и выходом: Боря выкапывается наверх новой дорогой и идёт к домику. Руду, если успел накопать, кладёт в сундук.",
            with -> {
                BlockPos even = homeWall();
                if (even == null) {
                    home2(with, SelfCheck.Mine.ANEW, true, true, true);
                } else {
                    home2(with, even, SelfCheck.Mine.NEW_PLACE, true, b -> {
                        skill(true);
                        sack(b, true);
                    });
                }

                zombieOnPrepLadder(with);
                with.acrossPrep(60, b -> with.you.setGameMode(GameType.SPECTATOR));
            }
        ),
        new Check.Entry(
            "Сам в шахту: зомби у пещеры, тебя нет рядом",
            "Ты наблюдатель, висишь у домика. Боря уже идёт в шахту: сцена попросила за тебя. Лети за ним. Когда он уйдёт из своего хода осматривать пещеру, в проходе из его хода в пещеру появится зомби: между Борей и его ходом.",
            "Отступить в свой ход Боря не может: там зомби. Он ставит вокруг себя коробку. Зомби не уходит: через полминуты Боря выкапывается из коробки наверх, до самой поверхности, и идёт к домику. Зомби полез за ним: Боря закладывает свой лаз. В коробке до конца похода не сидит.",
            with -> {
                home2(with, SelfCheck.Mine.ANEW, true, true, true);
                with.acrossPrep(60, b -> with.you.setGameMode(GameType.SPECTATOR));
                zombieByWindow(with);
            }
        ),
        new Check.Entry(
            "Сам в шахту: два зомби в пещере, тебя нет рядом",
            "Ты наблюдатель, висишь у домика. Боря уже идёт в шахту: сцена попросила за тебя. Лети за ним. Когда он выглянет из своего хода в пещеру, в этой пещере, в 11–14 блоках от него, за углом, застонут два зомби. Его они ещё не видят.",
            "Боря в пещеру не выходит: закладывает ход между собой и зомби (тут же или отойдя на несколько ступеней) и копает лестницу в сторону. Руду в этой пещере не берёт. Зомби до него не достают.",
            with -> {
                home2(with, SelfCheck.Mine.ANEW, true, true, true);
                with.acrossPrep(60, b -> with.you.setGameMode(GameType.SPECTATOR));
                twoZombie(with);
            }
        ),
        new Check.Entry(
            "Сам в шахту: два зомби в яме под лестницей, тебя нет рядом",
            "Ты наблюдатель, висишь у домика. Боря уже идёт в шахту: сцена попросила за тебя. Лети за ним. Когда он прокопает десять ступеней, сбоку от его лестницы появятся дверь, отвесный колодец и яма с двумя зомби. Зомби стонут, вылезти не могут.",
            "Боря оборачивается на стон и копает лестницу дальше. Ход не закладывает, домой не уходит.",
            with -> {
                home2(with, SelfCheck.Mine.ANEW, true, true, true);
                with.acrossPrep(60, b -> with.you.setGameMode(GameType.SPECTATOR));
                twoInPit(with);
            }
        ),
        new Check.Entry(
            "Сам в шахту: нет кирки",
            "Ты у домика. Кирок у Бори нет. Нажми R и открой «Попросить…».",
            "«Сходи в шахту» серая, подпись «У Бори нет кирки».",
            with -> home2(with, SelfCheck.Mine.NOT_TOUCHES_IT, false, false, true)
        ),
        new Check.Entry(
            "Сам в шахту: навыка нет",
            "Ты у домика. «Сам ходит в шахту» в окне шахты не взят. Нажми R и открой «Попросить…».",
            "Кнопки «Сходи в шахту» нет.",
            with -> home2(with, SelfCheck.Mine.NOT_TOUCHES_IT, true, false, false)
        ),
        new Check.Entry(
            "Сам в шахту: жила под лестницей",
            "Ты у домика на новом месте, далеко от прежних сцен. Боря уже идёт в шахту: сцена попросила за тебя. Иди за ним по его лестнице. Минуты через четыре, на 65-й ступени, под самой лестницей будет большая жила угля.",
            "Сейчас тут сбой, его и смотрим. Боря выкапывает всю жилу под лестницей, 22 блока. При этом подкапывает три свои нижние ступени и ставит блок прямо в ступень. Починить лестницу не может: шесть раз сходит с неё и уходит домой с 6 рудами вместо 16.",
            with -> home2(with, HOME_ORE_VEIN, SelfCheck.Mine.NEW_PLACE, true, b -> {
                skill(true);
                sack(b, true);
            })
        )
    );
    public static final String FLOOR = "Сам в шахту: под ступенью провалился пол";
    public static volatile boolean FLOOR_FIT;
    public static volatile String FLOOR_RESULT = "";
    private static int floorNumber;
    public static final String EDGE = "Сам в шахту: на краю ступени";
    public static final String TWO_ZOMBIE = "Сам в шахту: два зомби в пещере, тебя нет рядом";
    public static final String TWO_IN_PIT = "Сам в шахту: два зомби в яме под лестницей, тебя нет рядом";
    public static volatile boolean TWO_FIT;
    public static volatile String TWO_RESULT = "";
    private static int twoNumber;
    private static long twoWith;
    private static long twoWallOnPrep;
    private static long twoOnPrepHimOnPrep;
    private static int twoWallWas;
    private static int twoStepWas;
    private static double twoOffFromWindow;
    private static double twoFar;
    private static double twoNearest;
    private static double twoToAngryAtWall;
    private static float twoHealthWas;
    private static float twoHealth;
    private static boolean twoWillSay;
    private static final List<Mob> TWO = new ArrayList<>();
    private static final int PIT_WELL = 7;
    private static final int REMEMBERS_NOT_SAW = 60;
    private static int homeWallNumber;
    private static boolean track2;

    private SelfCheck() {
    }

    private static void floorWillFall(Check.Scene with) {
        String all = System.getenv("SAM_POL");
        String[] word = all != null && !all.isBlank() ? all.split(";") : new String[]{"после"};
        String kind = word[Math.floorMod(floorNumber++, word.length)].trim();
        HimselfIntoMine.WITHOUT_GUARDS_LIFTS = "до".equals(kind);
        FLOOR_FIT = false;
        FLOOR_RESULT = "провалился пол, вид «" + kind + "»: он не пошёл наверх по лестнице, пол не убирали";
        int[] tier = new int[]{-1};
        McFriend.LOGGER.info("ПРОВЕРКА | провалился пол: вид «{}»", kind);
        Check.wait2(
            b -> {
                OwnMine sh = b.ownMine();
                if (sh.inTrip() && b.tasks().now().contains("поднимается из шахты")) {
                    int k = sh.whereI(b);
                    if (k >= 6 && k <= sh.step().size() - 5 && b.blockPosition().equals(sh.step().get(k)) && b.onGround()) {
                        BlockPos higher = sh.step().get(k - 1);
                        BlockPos lower = sh.step().get(k + 1);
                        BlockPos there = sh.step().get(k);
                        if (higher.getX() - there.getX() == there.getX() - lower.getX()
                            && higher.getZ() - there.getZ() == there.getZ() - lower.getZ()
                            && higher.getY() == there.getY() + 1
                            && lower.getY() == there.getY() - 1) {
                            int asideX = higher.getZ() - there.getZ();
                            int asideZ = higher.getX() - there.getX();

                            for (BlockPos stair : new BlockPos[]{there, lower, higher}) {
                                for (int sign = -1; sign <= 1; sign += 2) {
                                    for (int dy = -2; dy <= 2; dy++) {
                                        BlockPos side = stair.offset(asideX * sign, dy, asideZ * sign);
                                        if (with.world3.getBlockState(side).getCollisionShape(with.world3, side).isEmpty()) {
                                            return false;
                                        }
                                    }
                                }
                            }

                            BlockPos floor2 = b.blockPosition().below();

                            for (int dy = 0; dy <= 2; dy++) {
                                if (with.world3.getBlockState(floor2.below(dy)).getCollisionShape(with.world3, floor2.below(dy)).isEmpty()) {
                                    return false;
                                }
                            }

                            tier[0] = k;
                            return true;
                        } else {
                            return false;
                        }
                    } else {
                        return false;
                    }
                } else {
                    return false;
                }
            },
            b -> {
                BlockPos floor2 = b.blockPosition().below();
                SceneRecording.began2(with.world3, b);
                BlockPos lowerPart = b.ownMine().step().get(tier[0] + 1);
                with.world3.setBlock(floor2, Blocks.AIR.defaultBlockState(), 3);
                with.world3.setBlock(lowerPart.below(), Blocks.AIR.defaultBlockState(), 3);
                long with0 = with.world3.getGameTime();
                int k = tier[0];
                int[] best = new int[]{k};
                boolean[] willSay = new boolean[]{false};
                McFriend.LOGGER
                    .info(
                        "ПРОВЕРКА | провалился пол: вид «{}», убран пол {} под ступенью {} из {}; Боря {}",
                        new Object[]{kind, floor2.toShortString(), k, b.ownMine().step().size(), b.blockPosition().toShortString()}
                    );
                Check.wait2(
                    who2 -> {
                        long t = with.world3.getGameTime() - with0;
                        int ya = who2.ownMine().whereI(who2);
                        boolean up = !Where.underGround(with.world3, who2.blockPosition());
                        if (ya >= 0 && ya < who2.ownMine().step().size() && who2.blockPosition().equals(who2.ownMine().step().get(ya))) {
                            best[0] = Math.min(best[0], ya);
                        }

                        if (t % 100L == 0L) {
                            McFriend.LOGGER
                                .info(
                                    "ПРОВЕРКА | провалился пол: {} с, Боря {}, на ступени {}, лучшая {}, наверху {}, дело «{}»",
                                    new Object[]{t / 20L, who2.blockPosition().toShortString(), ya, best[0], up, who2.tasks().now()}
                                );
                        }

                        if (!willSay[0] && (t >= 1800L || up || best[0] <= k - 5)) {
                            willSay[0] = true;
                            FLOOR_FIT = up || best[0] <= k - 5;
                            FLOOR_RESULT = String.format(
                                Locale.ROOT,
                                "провалился пол, вид «%s»: провалился под ступенью %d; за %d с поднялся до ступени %d%s; в конце в %s, дело «%s»",
                                kind,
                                k,
                                t / 20L,
                                best[0],
                                up ? ", вышел наверх" : "",
                                who2.blockPosition().toShortString(),
                                who2.tasks().now()
                            );
                            McFriend.LOGGER.info("ПРОВЕРКА | провалился пол итог: {} — {}", FLOOR_FIT ? "годно" : "ПЛОХО", FLOOR_RESULT);
                        }

                        return false;
                    },
                    who2 -> {}
                );
            }
        );
    }

    private static void onPrepEdgeStep(Check.Scene with) {
        String all = System.getenv("SAM_POL");
        String[] word = all != null && !all.isBlank() ? all.split(";") : new String[]{"после"};
        String kind = word[Math.floorMod(floorNumber++, word.length)].trim();
        HimselfIntoMine.WITHOUT_GUARDS_LIFTS = "до".equals(kind);
        FLOOR_FIT = false;
        FLOOR_RESULT = "на краю ступени, вид «" + kind + "»: он не пошёл наверх по лестнице, на край не ставили";
        int[] tier = new int[]{-1};
        McFriend.LOGGER.info("ПРОВЕРКА | на краю ступени: вид «{}»", kind);
        Check.wait2(
            b -> {
                OwnMine sh = b.ownMine();
                if (sh.inTrip() && b.tasks().now().contains("поднимается из шахты")) {
                    int k = sh.whereI(b);
                    if (k >= 8 && k <= sh.step().size() - 5 && b.blockPosition().equals(sh.step().get(k)) && b.onGround()) {
                        for (int i = k - 3; i <= k; i++) {
                            BlockPos a = sh.step().get(i);
                            BlockPos in = sh.step().get(i + 1);
                            if (a.getY() != in.getY() + 1
                                || a.getX() - in.getX() != sh.step().get(k - 1).getX() - sh.step().get(k).getX()
                                || a.getZ() - in.getZ() != sh.step().get(k - 1).getZ() - sh.step().get(k).getZ()) {
                                return false;
                            }
                        }

                        int asideX = sh.step().get(k - 1).getZ() - sh.step().get(k).getZ();
                        int asideZ = sh.step().get(k - 1).getX() - sh.step().get(k).getX();

                        for (int i = k - 3; i <= k; i++) {
                            for (int sign = -1; sign <= 1; sign += 2) {
                                for (int dy = 0; dy <= 2; dy++) {
                                    BlockPos side = sh.step().get(i).offset(asideX * sign, dy, asideZ * sign);
                                    if (with.world3.getBlockState(side).getCollisionShape(with.world3, side).isEmpty()) {
                                        return false;
                                    }
                                }
                            }
                        }

                        BlockPos floor2 = sh.step().get(k - 1).below();

                        for (int dy = 0; dy <= 2; dy++) {
                            if (with.world3.getBlockState(floor2.below(dy)).getCollisionShape(with.world3, floor2.below(dy)).isEmpty()) {
                                return false;
                            }
                        }

                        tier[0] = k;
                        return true;
                    } else {
                        return false;
                    }
                } else {
                    return false;
                }
            },
            b -> {
                int k = tier[0];
                BlockPos there = b.ownMine().step().get(k);
                BlockPos floor2 = b.ownMine().step().get(k - 1).below();
                SceneRecording.began2(with.world3, b);
                with.world3.setBlock(floor2, Blocks.AIR.defaultBlockState(), 3);
                with.world3.setBlock(floor2.below(), Blocks.AIR.defaultBlockState(), 3);
                double x = there.getX() + 0.5 + (floor2.getX() - there.getX()) * 0.6;
                double z = there.getZ() + 0.5 + (floor2.getZ() - there.getZ()) * 0.6;
                b.stop();
                b.setDeltaMovement(Vec3.ZERO);
                b.moveTo(x, there.getY(), z, b.getYRot(), b.getXRot());
                long with0 = with.world3.getGameTime();
                int[] best = new int[]{k};
                boolean[] willSay = new boolean[]{false};
                McFriend.LOGGER
                    .info(
                        "ПРОВЕРКА | на краю ступени: вид «{}», убраны {} и блок под ним; Боря со ступени {} из {} ({}) поставлен на край: {} {} {}, клетка {}",
                        new Object[]{
                            kind,
                            floor2.toShortString(),
                            k,
                            b.ownMine().step().size(),
                            there.toShortString(),
                            String.format(Locale.ROOT, "%.2f", b.getX()),
                            String.format(Locale.ROOT, "%.2f", b.getY()),
                            String.format(Locale.ROOT, "%.2f", b.getZ()),
                            b.blockPosition().toShortString()
                        }
                    );
                Check.wait2(
                    who2 -> {
                        long t = with.world3.getGameTime() - with0;
                        int ya = who2.ownMine().whereI(who2);
                        boolean up = !Where.underGround(with.world3, who2.blockPosition());
                        if (ya >= 0 && ya < who2.ownMine().step().size() && who2.blockPosition().equals(who2.ownMine().step().get(ya))) {
                            best[0] = Math.min(best[0], ya);
                        }

                        if (t % 100L == 0L || t == 2L || t == 10L) {
                            McFriend.LOGGER
                                .info(
                                    "ПРОВЕРКА | на краю ступени: {} с ({} тик), Боря {} {} {}, клетка {}, ходок считает от {}, на земле {}, на ступени {}, лучшая {}, наверху {}, дело «{}»",
                                    new Object[]{
                                        t / 20L,
                                        t,
                                        String.format(Locale.ROOT, "%.2f", who2.getX()),
                                        String.format(Locale.ROOT, "%.2f", who2.getY()),
                                        String.format(Locale.ROOT, "%.2f", who2.getZ()),
                                        who2.blockPosition().toShortString(),
                                        who2.whereStands().toShortString(),
                                        who2.onGround(),
                                        ya,
                                        best[0],
                                        up,
                                        who2.tasks().now()
                                    }
                                );
                        }

                        if (!willSay[0] && (t >= 1800L || up || best[0] <= k - 5)) {
                            willSay[0] = true;
                            FLOOR_FIT = up || best[0] <= k - 5;
                            FLOOR_RESULT = String.format(
                                Locale.ROOT,
                                "на краю ступени, вид «%s»: стоял на краю ступени %d; за %d с поднялся до ступени %d%s; в конце в %s, дело «%s»",
                                kind,
                                k,
                                t / 20L,
                                best[0],
                                up ? ", вышел наверх" : "",
                                who2.blockPosition().toShortString(),
                                who2.tasks().now()
                            );
                            McFriend.LOGGER.info("ПРОВЕРКА | на краю ступени итог: {} — {}", FLOOR_FIT ? "годно" : "ПЛОХО", FLOOR_RESULT);
                        }

                        return false;
                    },
                    who2 -> {}
                );
            }
        );
    }

    private static String twoKind() {
        String all = System.getenv("SAM_MNOGO");
        String[] word = all != null && !all.isBlank() ? all.split(";") : new String[]{"после"};
        String kind = word[Math.floorMod(twoNumber++, word.length)].trim();
        HimselfIntoMine.WITHOUT_MANY_ANGRY = "до".equals(kind);
        AngryInMine.ALONG_AIR = "воздух".equals(kind);
        TWO_FIT = false;
        TWO.clear();
        twoWillSay = false;
        return kind;
    }

    private static void twoZombieIn(ServerLevel world3, BlockPos toward) {
        Zombie zombie = (Zombie)EntityType.ZOMBIE.create(world3);
        zombie.moveTo(toward.getX() + 0.5, toward.getY(), toward.getZ() + 0.5, 0.0F, 0.0F);
        zombie.setPersistenceRequired();
        world3.addFreshEntity(zombie);
        zombie.playAmbientSound();
        TWO.add(zombie);
    }

    private static void twoBegan(ServerLevel world3, BoryaEntity b, BlockPos window) {
        twoWith = world3.getGameTime();
        twoWallOnPrep = -1L;
        twoOnPrepHimOnPrep = -1L;
        twoWallWas = b.ownMine().wall2().size();
        twoStepWas = b.ownMine().step().size();
        twoOffFromWindow = Math.sqrt(b.blockPosition().distSqr(window));
        twoFar = twoOffFromWindow;
        twoNearest = Double.MAX_VALUE;
        twoToAngryAtWall = -1.0;
        twoHealthWas = b.getHealth();
        twoHealth = b.getHealth();
    }

    private static void twoZombie(Check.Scene with) {
        String kind = twoKind();
        TWO_RESULT = "два зомби в пещере, вид «" + kind + "»: в пещеру он не выглянул, зомби не появились";
        int[] tally = new int[]{0};
        boolean[] aroundCorner = new boolean[]{false};
        AtomicReference<List<BlockPos>> place2 = new AtomicReference<>();
        McFriend.LOGGER.info("ПРОВЕРКА | два зомби в пещере: вид «{}»", kind);
        Check.wait2(
            b -> {
                OwnMine sh = b.ownMine();
                if (sh.inTrip() && sh.window() != null && tally[0]++ % 10 == 0) {
                    List<BlockPos> where = angryInCave(with.world3, b, 2, aroundCorner);
                    if (where.size() < 2) {
                        return false;
                    }

                    place2.set(where);
                    return true;
                } else {
                    return false;
                }
            },
            b -> {
                BlockPos window = b.ownMine().window();
                BlockPos previousWindow = window == null ? b.blockPosition() : window.immutable();
                SceneRecording.began2(with.world3, b);

                for (BlockPos toward : place2.get()) {
                    twoZombieIn(with.world3, toward);
                }

                twoBegan(with.world3, b, previousWindow);
                McFriend.LOGGER
                    .info(
                        "ПРОВЕРКА | два зомби в пещере: вид «{}», появились в {} и {} ({}); Боря {}, окно {}, от окна {} бл, здоровье {}",
                        new Object[]{
                            kind,
                            place2.get().get(0).toShortString(),
                            place2.get().get(1).toShortString(),
                            aroundCorner[0] ? "за углом, его не видят" : "его видят: за углом места не нашлось",
                            b.blockPosition().toShortString(),
                            previousWindow.toShortString(),
                            String.format(Locale.ROOT, "%.1f", twoOffFromWindow),
                            (int)b.getHealth()
                        }
                    );
                Check.wait2(who2 -> {
                    twoTick(with.world3, who2, previousWindow, kind);
                    return false;
                }, who2 -> {});
            }
        );
    }

    private static void twoTick(ServerLevel world3, BoryaEntity b, BlockPos window, String kind) {
        long t = world3.getGameTime() - twoWith;
        BlockPos ya = b.blockPosition();
        double fromWindow = Math.sqrt(ya.distSqr(window));
        twoHealth = Math.min(twoHealth, b.getHealth());
        if (twoWallOnPrep < 0L && !b.ownMine().place3(ya) && !b.ownMine().place3(ya.below())) {
            twoFar = Math.max(twoFar, fromWindow);
        }

        double distanceToEnemy = Double.MAX_VALUE;

        for (Mob m : TWO) {
            if (m.isAlive()) {
                distanceToEnemy = Math.min(distanceToEnemy, m.distanceTo(b));
                if (twoOnPrepHimOnPrep < 0L && m.getTarget() == b) {
                    twoOnPrepHimOnPrep = t;
                    McFriend.LOGGER
                        .info(
                            "ПРОВЕРКА | два зомби: на {}-й секунде зомби пошёл на него, до него {} бл, Боря {}, ход {}",
                            new Object[]{
                                t / 20L,
                                String.format(Locale.ROOT, "%.1f", m.distanceTo(b)),
                                ya.toShortString(),
                                twoWallOnPrep < 0L ? "ещё не заложен" : "уже заложен"
                            }
                        );
                }
            }
        }

        twoNearest = Math.min(twoNearest, distanceToEnemy);
        if (twoWallOnPrep < 0L && b.ownMine().wall2().size() > twoWallWas) {
            twoWallOnPrep = t;
            twoToAngryAtWall = distanceToEnemy;
            McFriend.LOGGER
                .info(
                    "ПРОВЕРКА | два зомби: на {}-й секунде заложил ход, до ближнего зомби {} бл, Боря {}",
                    new Object[]{t / 20L, String.format(Locale.ROOT, "%.1f", distanceToEnemy), ya.toShortString()}
                );
        }

        if (t % 100L == 0L) {
            McFriend.LOGGER
                .info(
                    "ПРОВЕРКА | два зомби: {} с, Боря {}, на своём ходу {}, от окна {} бл, до ближнего зомби {} бл, в счёте правила {}, здоровье {}, дело «{}»",
                    new Object[]{
                        t / 20L,
                        ya.toShortString(),
                        b.ownMine().place3(ya),
                        String.format(Locale.ROOT, "%.1f", fromWindow),
                        distanceToEnemy == Double.MAX_VALUE ? "—" : String.format(Locale.ROOT, "%.1f", distanceToEnemy),
                        AngryInMine.angryNearby(b),
                        (int)b.getHealth(),
                        b.tasks().now()
                    }
                );
        }

        if (!twoWillSay && (t >= 1200L || !b.isAlive() || b.perished())) {
            twoWillSay = true;
            double inDeeper = Math.max(0.0, twoFar - twoOffFromWindow);
            boolean alive = b.isAlive() && !b.perished();
            boolean withoutDamage = twoHealth >= twoHealthWas - 0.01F;
            boolean earlier = twoWallOnPrep >= 0L && (twoOnPrepHimOnPrep < 0L || twoWallOnPrep <= twoOnPrepHimOnPrep);
            TWO_FIT = alive && withoutDamage && earlier;
            TWO_RESULT = String.format(
                Locale.ROOT,
                "два зомби в пещере, вид «%s»: %s; ход %s; зомби %s; здоровье было %.0f, не ниже %.0f; до стены ушёл в пещеру от окна ещё на %.1f бл; ближе всего зомби был в %.1f бл; в конце в %s, дело «%s»",
                kind,
                alive ? "жив" : "погиб",
                twoWallOnPrep < 0L
                    ? "не заложил"
                    : "заложил на "
                        + twoWallOnPrep / 20L
                        + "-й секунде ("
                        + twoWallOnPrep
                        + "-й тик), до ближнего зомби было "
                        + String.format(Locale.ROOT, "%.1f", twoToAngryAtWall)
                        + " бл",
                twoOnPrepHimOnPrep < 0L ? "на него не пошёл" : "пошёл на него на " + twoOnPrepHimOnPrep / 20L + "-й секунде (" + twoOnPrepHimOnPrep + "-й тик)",
                twoHealthWas,
                twoHealth,
                inDeeper,
                twoNearest == Double.MAX_VALUE ? -1.0 : twoNearest,
                ya.toShortString(),
                b.tasks().now()
            );
            McFriend.LOGGER.info("ПРОВЕРКА | два зомби итог: {} — {}", TWO_FIT ? "годно" : "ПЛОХО", TWO_RESULT);
        }
    }

    private static List<BlockPos> angryInCave(ServerLevel world3, BoryaEntity b, int howMany, boolean[] aroundCorner) {
        OwnMine sh = b.ownMine();
        BlockPos ya = b.blockPosition();
        ArrayDeque<BlockPos> queue = new ArrayDeque<>();
        Map<BlockPos, Integer> step = new HashMap<>();
        List<BlockPos> saw22 = new ArrayList<>();
        List<BlockPos> invisibleHere = new ArrayList<>();
        queue.add(ya);
        step.put(ya, 0);

        while (!queue.isEmpty() && step.size() < 6000) {
            BlockPos toward = queue.poll();
            int step2 = step.get(toward);
            double far = Math.sqrt(toward.distSqr(ya));
            if (far >= 11.0 && far <= 14.0 && !sh.place3(toward)) {
                Vec3 eye2 = new Vec3(toward.getX() + 0.5, toward.getY() + 1.74, toward.getZ() + 0.5);
                boolean kind = world3.clip(new ClipContext(eye2, b.getEyePosition(), Block.COLLIDER, Fluid.NONE, b)).getType() == Type.MISS;
                (kind ? saw22 : invisibleHere).add(toward);
            }

            if (!(far > 16.0) && step2 < 30) {
                for (Direction d : net.minecraft.core.Direction.Plane.HORIZONTAL) {
                    for (int dy = 1; dy >= -1; dy--) {
                        BlockPos n2 = toward.relative(d).above(dy);
                        if (!step.containsKey(n2) && angryGettingUp(world3, n2)) {
                            step.put(n2, step2 + 1);
                            queue.add(n2);
                            break;
                        }
                    }
                }
            }
        }

        List<BlockPos> result = new ArrayList<>();
        aroundCorner[0] = true;

        for (List<BlockPos> fromWhere : List.of(invisibleHere, saw22)) {
            for (BlockPos toward : fromWhere) {
                boolean apart = true;

                for (BlockPos by : result) {
                    apart &= !by.closerThan(toward, 3.0);
                }

                if (apart && result.size() < howMany) {
                    result.add(toward);
                    aroundCorner[0] &= fromWhere == invisibleHere;
                }
            }
        }

        return result;
    }

    private static boolean angryGettingUp(ServerLevel world3, BlockPos toward) {
        BlockPos under = toward.below();
        return world3.getBlockState(toward).getCollisionShape(world3, toward).isEmpty()
            && world3.getFluidState(toward).isEmpty()
            && world3.getBlockState(toward.above()).getCollisionShape(world3, toward.above()).isEmpty()
            && world3.getFluidState(toward.above()).isEmpty()
            && !world3.getBlockState(under).getCollisionShape(world3, under).isEmpty()
            && world3.getFluidState(under).isEmpty();
    }

    private static void twoInPit(Check.Scene with) {
        String kind = twoKind();
        TWO_RESULT = "два зомби в яме, вид «" + kind + "»: яму выкопать было негде, зомби не появились";
        int[] tally = new int[]{0};
        AtomicReference<BlockPos[]> place3 = new AtomicReference<>();
        McFriend.LOGGER.info("ПРОВЕРКА | два зомби в яме: вид «{}»", kind);
        Check.wait2(
            b -> {
                OwnMine sh = b.ownMine();
                if (sh.inTrip() && sh.window() == null && tally[0]++ % 10 == 0) {
                    int k = sh.whereI(b);
                    if (k >= 10 && Where.underGround(with.world3, b.blockPosition())) {
                        BlockPos[] pit = pitBy(with.world3, sh, k - 3);
                        if (pit == null) {
                            return false;
                        }

                        place3.set(pit);
                        return true;
                    } else {
                        return false;
                    }
                } else {
                    return false;
                }
            },
            b -> {
                BlockPos door = place3.get()[0];
                BlockPos well = place3.get()[1];
                SceneRecording.began2(with.world3, b);
                BlockState empty = Blocks.AIR.defaultBlockState();
                with.world3.setBlock(door, empty, 3);
                with.world3.setBlock(door.above(), empty, 3);

                for (int dy = 1; dy >= -7; dy--) {
                    with.world3.setBlock(well.above(dy), empty, 3);
                }

                BlockPos floor2 = well.below(9);

                for (int dx = -1; dx <= 1; dx++) {
                    for (int dz = -1; dz <= 1; dz++) {
                        with.world3.setBlock(floor2.offset(dx, 0, dz), empty, 3);
                        with.world3.setBlock(floor2.offset(dx, 1, dz), empty, 3);
                    }
                }

                twoZombieIn(with.world3, floor2.offset(-1, 0, 0));
                twoZombieIn(with.world3, floor2.offset(1, 0, 0));
                twoBegan(with.world3, b, b.blockPosition());
                McFriend.LOGGER
                    .info(
                        "ПРОВЕРКА | два зомби в яме: вид «{}», дверь {}, колодец {}, пол камеры {}; Боря {}, на ступени {} из {}, здоровье {}",
                        new Object[]{
                            kind,
                            door.toShortString(),
                            well.toShortString(),
                            floor2.toShortString(),
                            b.blockPosition().toShortString(),
                            b.ownMine().whereI(b),
                            b.ownMine().step().size(),
                            (int)b.getHealth()
                        }
                    );
                Check.wait2(who2 -> {
                    twoPitTick(with.world3, who2, kind);
                    return false;
                }, who2 -> {});
            }
        );
    }

    private static BlockPos[] pitBy(ServerLevel world3, OwnMine sh, int k) {
        if (k >= 1 && k < sh.step().size()) {
            BlockPos tier = sh.step().get(k);
            BlockPos higher = sh.step().get(k - 1);
            Direction AHEAD = Direction.fromDelta(Integer.signum(tier.getX() - higher.getX()), 0, Integer.signum(tier.getZ() - higher.getZ()));
            if (AHEAD == null) {
                return null;
            }

            label52:
            for (Direction aside : new Direction[]{AHEAD.getClockWise(), AHEAD.getCounterClockWise()}) {
                BlockPos door = tier.relative(aside);
                BlockPos well = tier.relative(aside, 2);
                BlockPos floor2 = well.below(9);

                for (int a = -1; a <= 2; a++) {
                    for (int b = -2; b <= 2; b++) {
                        for (int y = floor2.getY() - 1; y <= well.getY() + 2; y++) {
                            BlockPos toward = new BlockPos(
                                well.getX() + aside.getStepX() * a + AHEAD.getStepX() * b,
                                y,
                                well.getZ() + aside.getStepZ() * a + AHEAD.getStepZ() * b
                            );
                            if (world3.getBlockState(toward).getCollisionShape(world3, toward).isEmpty() || !world3.getFluidState(toward).isEmpty()) {
                                continue label52;
                            }
                        }
                    }
                }

                return new BlockPos[]{door, well};
            }

            return null;
        } else {
            return null;
        }
    }

    private static void twoPitTick(ServerLevel world3, BoryaEntity b, String kind) {
        long t = world3.getGameTime() - twoWith;
        BlockPos ya = b.blockPosition();
        twoHealth = Math.min(twoHealth, b.getHealth());
        if (twoWallOnPrep < 0L && b.ownMine().wall2().size() > twoWallWas) {
            twoWallOnPrep = t;
            McFriend.LOGGER.info("ПРОВЕРКА | два зомби в яме: на {}-й секунде поставил стену, Боря {}", t / 20L, ya.toShortString());
        }

        if (t % 100L == 0L) {
            McFriend.LOGGER
                .info(
                    "ПРОВЕРКА | два зомби в яме: {} с, Боря {}, ступеней {} (было {}), в счёте правила {}, здоровье {}, дело «{}»",
                    new Object[]{
                        t / 20L,
                        ya.toShortString(),
                        b.ownMine().step().size(),
                        twoStepWas,
                        AngryInMine.angryNearby(b),
                        (int)b.getHealth(),
                        b.tasks().now()
                    }
                );
        }

        if (!twoWillSay && (t >= 1200L || !b.isAlive() || b.perished())) {
            twoWillSay = true;
            boolean alive = b.isAlive() && !b.perished();
            boolean withoutDamage = twoHealth >= twoHealthWas - 0.01F;
            int step = b.ownMine().step().size() - twoStepWas;
            TWO_FIT = alive && withoutDamage && twoWallOnPrep < 0L && step >= 5;
            TWO_RESULT = String.format(
                Locale.ROOT,
                "два зомби в яме, вид «%s»: %s; стену %s; лестница за минуту выросла на %d ступеней; здоровье было %.0f, не ниже %.0f; в конце в %s, дело «%s»",
                kind,
                alive ? "жив" : "погиб",
                twoWallOnPrep < 0L ? "не ставил" : "поставил на " + twoWallOnPrep / 20L + "-й секунде",
                step,
                twoHealthWas,
                twoHealth,
                ya.toShortString(),
                b.tasks().now()
            );
            McFriend.LOGGER.info("ПРОВЕРКА | два зомби итог: {} — {}", TWO_FIT ? "годно" : "ПЛОХО", TWO_RESULT);
        }
    }

    static void weather(MinecraftServer server, boolean rain) {
        if (rain) {
            server.overworld().setWeatherParameters(0, 24000, true, false);
        } else {
            server.overworld().setWeatherParameters(24000, 0, false, false);
        }

        Check.weatherYouDat(server, rain);
    }

    private static void zombie(Check.Scene with, BoryaEntity b) {
        zombie(with, b, 5);
    }

    private static void zombie(Check.Scene with, BoryaEntity b, int higher) {
        List<BlockPos> step = b.ownMine().step();
        int nearest2 = b.ownMine().nearest2(b);
        if (nearest2 < higher + 1) {
            McFriend.LOGGER.info("ПРОВЕРКА | сам в шахту: Боря ещё не в шахте (ступень {}), зомби не ставлю", nearest2);
        } else {
            BlockPos toward = step.get(nearest2 - higher);
            SceneRecording.began2(with.world3, b);
            Zombie zombie = (Zombie)EntityType.ZOMBIE.create(with.world3);
            zombie.moveTo(toward.getX() + 0.5, toward.getY(), toward.getZ() + 0.5, 0.0F, 0.0F);
            zombie.setPersistenceRequired();
            zombie.setTarget(b);
            with.world3.addFreshEntity(zombie);
            forgets(zombie);
            McFriend.LOGGER.info("ПРОВЕРКА | сам в шахту: зомби на ступени {}, Боря {}", toward.toShortString(), b.blockPosition().toShortString());
        }
    }

    static void forgets(Mob angry) {
        int[] cannotSee = new int[]{0};
        Check.wait2(
            b -> {
                if (angry.isAlive() && !angry.isRemoved()) {
                    if (angry.getTarget() != b) {
                        cannotSee[0] = 0;
                        return false;
                    }

                    cannotSee[0] = angry.getSensing().hasLineOfSight(b) ? 0 : cannotSee[0] + 1;
                    if (cannotSee[0] > 60) {
                        angry.setTarget(null);
                        cannotSee[0] = 0;
                        McFriend.LOGGER
                            .info(
                                "ПРОВЕРКА | сам в шахту: зомби не видит Борю {} тиков — забыл его, как в игре; зомби {}, Боря {}",
                                new Object[]{60, angry.blockPosition().toShortString(), b.blockPosition().toShortString()}
                            );
                    }

                    return false;
                } else {
                    return true;
                }
            },
            b -> {}
        );
    }

    private static void zombieOnPrepLadder(Check.Scene with) {
        int noHigher = tierWall();
        Check.wait2(b -> {
            OwnMine sh = b.ownMine();
            int ya = sh.inTrip() && sh.window() == null ? sh.whereI(b) : -1;
            return ya >= noHigher && closesMove(with.world3, sh.step(), ya - 8, ya);
        }, b -> zombie(with, b, 8));
    }

    private static int tierWall() {
        String with = System.getenv("SAM_ZOMBI_STUPEN");

        try {
            return with != null && !with.isBlank() ? Math.max(12, Integer.parseInt(with.trim())) : 12;
        } catch (NumberFormatException e) {
            return 12;
        }
    }

    private static boolean closesMove(ServerLevel world3, List<BlockPos> step, int offFrom, int to) {
        Set<BlockPos> move2 = new HashSet<>();

        for (int i = Math.max(0, offFrom - 2); i <= Math.min(step.size() - 1, to + 2); i++) {
            for (int dy = 0; dy <= 3; dy++) {
                move2.add(step.get(i).above(dy));
            }
        }

        for (int i = Math.max(0, offFrom); i <= Math.min(step.size() - 1, to); i++) {
            for (int dy = 0; dy <= 2; dy++) {
                BlockPos toward = step.get(i).above(dy);
                if (world3.getBlockState(toward).getCollisionShape(world3, toward).isEmpty()) {
                    for (Direction d : net.minecraft.core.Direction.Plane.HORIZONTAL) {
                        BlockPos nearby = toward.relative(d);
                        if (!move2.contains(nearby) && world3.getBlockState(nearby).getCollisionShape(world3, nearby).isEmpty()) {
                            return false;
                        }
                    }
                }
            }
        }

        return true;
    }

    private static void zombieByWindow(Check.Scene with) {
        Check.wait2(
            b -> {
                BlockPos window = b.ownMine().inTrip() ? b.ownMine().window() : null;
                return window != null && !window.closerThan(b.blockPosition(), 6.0);
            },
            b -> {
                BlockPos window = b.ownMine().window();
                SceneRecording.began2(with.world3, b);
                Zombie zombie = (Zombie)EntityType.ZOMBIE.create(with.world3);
                zombie.moveTo(window.getX() + 0.5, window.getY(), window.getZ() + 0.5, 0.0F, 0.0F);
                zombie.setPersistenceRequired();
                zombie.setTarget(b);
                with.world3.addFreshEntity(zombie);
                McFriend.LOGGER
                    .info(
                        "ПРОВЕРКА | сам в шахту: зомби в окне {}, Боря в пещере {}, до окна {} бл",
                        new Object[]{
                            window.toShortString(),
                            b.blockPosition().toShortString(),
                            String.format(Locale.ROOT, "%.1f", Math.sqrt(window.distSqr(b.blockPosition())))
                        }
                    );
            }
        );
    }

    private static BlockPos homeWall() {
        String where = System.getenv("SAM_DOM");
        if (where != null && !where.isBlank()) {
            String[] place2 = where.trim().split(";");
            String[] ch = place2[homeWallNumber++ % place2.length].trim().split(",");

            try {
                return ch.length == 2 ? new BlockPos(Integer.parseInt(ch[0].trim()), 0, Integer.parseInt(ch[1].trim())) : null;
            } catch (NumberFormatException e) {
                return null;
            }
        } else {
            return null;
        }
    }

    private static int terrain(ServerLevel world3, int x, int z) {
        return world3.getChunkSource()
            .getGenerator()
            .getBaseHeight(x, z, net.minecraft.world.level.levelgen.Heightmap.Types.OCEAN_FLOOR_WG, world3, world3.getChunkSource().randomState());
    }

    private static int ground(ServerLevel world3, int x, int z) {
        world3.getChunk(x >> 4, z >> 4);
        return world3.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
    }

    private static BlockPos gettingUp(ServerLevel world3, int x, int z, BlockPos except) {
        for (int r = 0; r <= 6; r++) {
            for (int dx = -r; dx <= r; dx++) {
                for (int dz = -r; dz <= r; dz++) {
                    if (Math.max(Math.abs(dx), Math.abs(dz)) == r && dz >= -2) {
                        BlockPos feet = new BlockPos(x + dx, ground(world3, x + dx, z + dz), z + dz);
                        BlockPos under = feet.below();
                        BlockState floor2 = world3.getBlockState(under);
                        if (!feet.equals(except)
                            && floor2.getFluidState().isEmpty()
                            && world3.getFluidState(feet).isEmpty()
                            && !floor2.is(BlockTags.LOGS)
                            && !floor2.is(BlockTags.LEAVES)
                            && floor2.isFaceSturdy(world3, under, Direction.UP)
                            && world3.getBlockState(feet).getCollisionShape(world3, feet).isEmpty()
                            && world3.getBlockState(feet.above()).getCollisionShape(world3, feet.above()).isEmpty()) {
                            return feet;
                        }
                    }
                }
            }
        }

        return new BlockPos(x, ground(world3, x, z), z);
    }

    private static Check.Scene home2(Check.Scene with, SelfCheck.Mine mine, boolean pickaxes, boolean asked, boolean self) {
        return home2(with, HOME, mine, asked, b -> {
            skill(self);
            sack(b, pickaxes);
        });
    }

    static Check.Scene home2(Check.Scene with, BlockPos home, SelfCheck.Mine mine, boolean asked, Consumer<BoryaEntity> configure) {
        ServerLevel world3 = with.world3;
        HimselfIntoMine.UP_ALONG_OLD = System.getenv("SAM_STARO") != null;
        int x = home.getX();
        int z = home.getZ();
        int y = terrain(world3, x, z);
        BlockPos chest = new BlockPos(x + 1, y, z - 1);
        BlockPos headboard = new BlockPos(x - 1, y, z - 1);
        CompoundTag previousValue = formerMine(world3);
        if (mine == SelfCheck.Mine.ANEW && !previousValue.isEmpty()) {
            OwnMine old = new OwnMine();
            old.load(previousValue, world3.getGameTime());
            McFriend.LOGGER.info("ПРОВЕРКА | сам в шахту: прежнюю шахту засыпаю (ступеней {})", old.step().size());
            old.fallsAsleepAndForget(world3);
            remember(world3, new CompoundTag());
        }

        if (mine == SelfCheck.Mine.NEW_PLACE) {
            remember(world3, new CompoundTag());
        }

        Placed.placesBegan();

        try {
            with.home(home, 2, false);
            BlockState bed = (BlockState)Blocks.RED_BED.defaultBlockState().setValue(BedBlock.FACING, Direction.NORTH);
            world3.setBlock(headboard.south(), (BlockState)bed.setValue(BedBlock.PART, BedPart.FOOT), 2);
            world3.setBlock(headboard, (BlockState)bed.setValue(BedBlock.PART, BedPart.HEAD), 2);
            world3.setBlock(chest, Blocks.CHEST.defaultBlockState(), 2);
        } finally {
            Placed.placesEnded();
        }

        Container boxN = Box.at(world3, chest);
        if (boxN != null) {
            boxN.clearContent();
        }

        int playerZ = z + 2 + 4;
        BlockPos youWhere = gettingUp(world3, x + 1, playerZ, null);
        with.onPrepPlace(youWhere, 180.0F);
        track(world3.getServer());
        return with.then(b -> {
            if (mine == SelfCheck.Mine.FORMER) {
                if (previousValue.isEmpty()) {
                    with.you.displayClientMessage(Component.literal("Шахты ещё нет: сначала пройди сцену «Сам в шахту: первый поход»."), false);
                } else {
                    b.ownMine().load(previousValue, world3.getGameTime());
                    b.ownMine().ended(false);
                }
            }

            configure.accept(b);
            with.you.getInventory().add(new ItemStack(Items.TORCH, 64));
            with.you.getInventory().add(new ItemStack(Items.IRON_PICKAXE));
            b.flip("ходить за мной", false);
            BlockPos boryaPosition = gettingUp(world3, x - 1, playerZ, youWhere);
            b.teleportTo(boryaPosition.getX() + 0.5, boryaPosition.getY(), boryaPosition.getZ() + 0.5);
            b.bed().assigned2(b, headboard);
            if (asked) {
                Check.acrossPrep(40, who2 -> Wheel.choice(with.you, new WheelPick("в_шахту", Long.MIN_VALUE)));
            }
        });
    }

    static void skill(boolean self) {
        PickaxeCheck.mineByBorya(true);
        PickaxeCheck.can(true);

        for (int i = 0; i < 3; i++) {
            MineProgress.plusLevelN();
        }

        MineProgress.take2("к2");
        MineProgress.take2("к3");
        if (self) {
            MineProgress.take2("сам");
        }
    }

    static void sack(BoryaEntity b, boolean pickaxes) {
        for (int i = 0; i < b.bag().getContainerSize(); i++) {
            b.bag().setItem(i, ItemStack.EMPTY);
        }

        b.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
        if (pickaxes) {
            b.bag().setItem(27, new ItemStack(Items.IRON_PICKAXE));
            b.bag().setItem(0, new ItemStack(Items.IRON_PICKAXE));
        }

        b.bag().setItem(1, new ItemStack(Items.COOKED_BEEF, 8));
        b.bag().setItem(35, new ItemStack(Items.COBBLESTONE, 64));
        b.meters().set("энергия", 10.0);
        HungerCheck.satiety(b, 10.0);
    }

    private static SelfCheck.Memory memory(MinecraftServer server) {
        return (SelfCheck.Memory)server.overworld().getDataStorage().computeIfAbsent(SelfCheck.Memory.FACTORY, "mcfriend_scene_mine");
    }

    private static void remember(ServerLevel world3, CompoundTag mine) {
        SelfCheck.Memory memory = memory(world3.getServer());
        memory.mine = mine;
        memory.setDirty();
    }

    private static CompoundTag formerMine(ServerLevel world3) {
        tookOff(world3.getServer());
        return memory(world3.getServer()).mine.copy();
    }

    private static void tookOff(MinecraftServer server) {
        for (ServerLevel levelN : server.getAllLevels()) {
            for (BoryaEntity borya : levelN.getEntities(ModEntities.BORYA, who2 -> true)) {
                if (borya.ownMine().exists()) {
                    CompoundTag mine = new CompoundTag();
                    borya.ownMine().save(mine);
                    SelfCheck.Memory memory = memory(server);
                    if (!mine.equals(memory.mine)) {
                        memory.mine = mine;
                        memory.setDirty();
                    }
                }
            }
        }
    }

    private static void track(MinecraftServer server) {
        if (!track2) {
            track2 = true;
            Platform.get().events().serverTickEnd(go2 -> {
                if (go2.getTickCount() % 100 == 0) {
                    tookOff(go2);
                }
            });
        }
    }

    public static final class Memory extends SavedData {
        private static final net.minecraft.world.level.saveddata.SavedData.Factory<SelfCheck.Memory> FACTORY = new net.minecraft.world.level.saveddata.SavedData.Factory<>(
            SelfCheck.Memory::new, SelfCheck.Memory::readIt, null
        );
        private CompoundTag mine = new CompoundTag();

        private static SelfCheck.Memory readIt(CompoundTag TAG, Provider registries) {
            SelfCheck.Memory memory = new SelfCheck.Memory();
            memory.mine = TAG.getCompound("mine");
            return memory;
        }

        public CompoundTag save(CompoundTag nbt, Provider registryLookup) {
            nbt.put("mine", this.mine);
            return nbt;
        }
    }

    enum Mine {
        ANEW,
        NEW_PLACE,
        FORMER,
        NOT_TOUCHES_IT;
    }
}
