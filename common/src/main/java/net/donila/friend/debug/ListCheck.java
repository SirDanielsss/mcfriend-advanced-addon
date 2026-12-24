package net.donila.friend.debug;

import java.util.List;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.home.HomeGuess;
import net.donila.friend.home.HomeMemory;
import net.donila.friend.home.Placed;
import net.donila.friend.task.Foe;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.levelgen.Heightmap.Types;

public final class ListCheck {
    public static final String HOME_ALONG_ROAD = "Проводы: дом появился по дороге";
    public static final String HOME_BROKE = "Проводы: дом сломали по дороге";
    public static final String YOU_LAY_DOWN = "Проводы: дома нет, ты лёг";
    public static final String BED_FAR = "Проводы: своя кровать далеко";
    public static final String BURROW_HOME_NEAREST = "Нора: дом близко, бежит сам";
    public static final String CONDUCT_ANGRY = "Проводы: злой рядом";
    public static final String LIVELIER_STANDS = "Живее: стоит и осматривается";
    public static final String LIVELIER_WALL = "Живее: лицом к стене";
    private static final String OWN_ANGRY = "mcfriend_сцена_злой";
    private static final int X = 4700;
    private static final int Z = -3600;
    private static final int HOME_1_X = 4696;
    private static final int HOME_1_Z = -3609;
    private static final int HOME_2_X = 4672;
    private static final int HOME_2_Z = -3604;
    private static final double HOME_SELF_GAME = Foe.homeSelf;
    private static final double HOME_SELF_CONDUCT_GAME = Foe.homeSelfConduct;
    private static final String BURROW = "Он в норе, в каменной глыбе перед тобой. Подойди к глыбе: вылезет и ";
    public static final List<Check.Entry> ITEM = List.of(
        new Check.Entry(
            "Проводы: дом появился по дороге",
            "Ночь, дома у Бори нет. Он в норе, в каменной глыбе перед тобой. Подойди к глыбе: вылезет и попросится с тобой. Пока он ждёт ответа, открой колесо R и посмотри на «Иди за мной» и просьбы. Потом выбери «Пошли», ещё раз открой колесо и стой на месте, крути головой. Через 10 секунд справа появится домик с кроватью Бори.",
            "Пока он просит, «Иди за мной» и просьбы серые: «Сначала ответь Боре». Когда пошли, «Иди за мной» серая: «Боря и так рядом», просьбы серые: «Сначала проводи Борю». Ты стоишь и крутишь головой, а он стоит рядом и не ходит вокруг тебя. Домом домик Боря признаёт сам, на это уходит 10–20 секунд. До домика меньше 30 блоков, поэтому Боря говорит фразу «дальше я сам», например «Спасибо, что проводил! Дальше я сам.», бежит в домик и ложится. Завёл его в домик раньше: «спасибо, что проводил».",
            ListCheck::homeAlongRoad
        ),
        new Check.Entry(
            "Проводы: дом сломали по дороге",
            "Ночь, у Бори есть дом: домик впереди, за глыбой. Он в норе, в каменной глыбе перед тобой. Подойди к глыбе: вылезет и попросит проводить. В игре он просит так, только если дом дальше 100 блоков, а ближе бежит сам; тут для проверки дом близко. Нажми R, «Провожу» и иди к домику. По дороге домик исчезнет, будто его сломали. Дойди до места, где он стоял, и постой там.",
            "Боря идёт с тобой дальше. У развалин не говорит «спасибо, что проводил» и не уходит: дома больше нет, и он держится рядом с тобой до утра. Проводы кончатся, если ляжешь или уйдёшь дальше 24 блоков.",
            ListCheck::homeBroke
        ),
        new Check.Entry(
            "Проводы: дома нет, ты лёг",
            "Ночь, дома у Бори нет. Он в норе, в каменной глыбе перед тобой. Подойди к глыбе: вылезет и попросится с тобой. Нажми R, «Пошли». Слева от тебя две кровати: подойди к ним с Борей и ляг в любую.",
            "Ты лёг, и проводы кончаются. Через несколько секунд Боря ложится во вторую кровать, рядом с тобой, и говорит тебе фразу на ночь: кровати стоят вплотную, как двойная, поэтому фраза про соседа. Потом ночь проходит.",
            with -> youLayDown(with, false)
        ),
        new Check.Entry(
            "Проводы: своя кровать далеко",
            "Ночь, дома у Бори нет, а своя кровать есть, но далеко: в 60 блоках, высоко над тобой. Он в норе, в каменной глыбе перед тобой. Подойди к глыбе: вылезет и попросится с тобой. Нажми R, «Пошли». Слева от тебя две кровати: подойди к ним с Борей и ляг в любую.",
            "К своей далёкой кровати Боря не идёт. Ты лёг, и через несколько секунд он ложится во вторую кровать, рядом с тобой, и говорит тебе фразу на ночь.",
            with -> youLayDown(with, true)
        ),
        new Check.Entry(
            "Нора: дом близко, бежит сам",
            "Ночь, у Бори есть дом: домик впереди, за глыбой, ближе 100 блоков. Он в норе, в каменной глыбе перед тобой. Подойди к глыбе и смотри на Борю.",
            "Проводить не просит: дом близко. Выкапывается, говорит тебе, что сам добежит, например «Спасибо, что пришёл! Я домой, тут недалеко.», и бежит в домик. Не «спасибо, что проводил»: ты его не провожал.",
            ListCheck::homeNearestSelf
        ),
        new Check.Entry(
            "Проводы: злой рядом",
            "Ночь, дома у Бори нет. Он в норе, в каменной глыбе перед тобой. Подойди к глыбе: вылезет и попросится с тобой. Нажми R, «Пошли» и иди. Через 10 секунд сзади на тебя пойдёт зомби. Можешь его убить или ждать.",
            "Зомби рядом, и Боря ведёт себя, как в драке без проводов: есть навык «Бой» и он осилит, дерётся; нет, прячется у тебя за спиной или пятится. Зомби не стало: Боря снова идёт рядом с тобой, проводы не кончились. Не стоит столбом и не убегает зарываться.",
            ListCheck::conductAngry
        ),
        new Check.Entry(
            "Живее: стоит и осматривается",
            "День, ровное поле. Боря в 5 блоках перед тобой, ему нечем заняться. Стой и смотри на него минуту. Смотри чуть мимо, ему на плечо: если смотреть прямо в глаза, он глядит в ответ.",
            "Пока стоит, голова держит сторону от 2 до 5 секунд: то вправо, то влево от тела, иногда чуть выше или ниже. Поворачивается плавно: трогается мягко и у цели замедляется. Глаза в это время бегают. Тело стоит на месте.",
            ListCheck::livelierStands
        ),
        new Check.Entry(
            "Живее: лицом к стене",
            "Ты в каменной комнате у стены. Боря у дальней стены, стоит к ней лицом вплотную. Смотри на него. Потом постой минуты две: он будет гулять по комнате и вставать где придётся.",
            "Сперва отворачивается от стены туда, где открыто: голова первой, тело за ней. Потом стоит и осматривается. Так и дальше: встал лицом к стене вплотную, через пару секунд отвернулся. Головой в стену вплотную не смотрит.",
            ListCheck::livelierWall
        )
    );

    private ListCheck() {
    }

    static void returnName() {
        Foe.homeSelf = HOME_SELF_GAME;
        Foe.homeSelfConduct = HOME_SELF_CONDUCT_GAME;
    }

    private static void homeAlongRoad(Check.Scene with) {
        int[] y = new int[]{0};
        with.nights().floor(4700, -3600, 6).then(borya -> y[0] = inBurrow2(with, borya));
        withoutAngry(with);
        int[] wireCount = new int[]{0};
        with.whenName(borya -> borya.conduct() == BoryaEntity.SeeOff.CONDUCT && ++wireCount[0] > 200, borya -> {
            home(with, 4696, y[0], -3609, Direction.SOUTH);
            borya.bed().assigned2(borya, bed(with, 4697, y[0], -3610));
        });
    }

    private static void homeBroke(Check.Scene with) {
        int[] y = new int[]{0};
        with.nights()
            .floor(4700, -3600, 6)
            .then(
                borya -> {
                    y[0] = inBurrow2(with, borya);
                    Foe.homeSelf = 15.0;
                    Foe.homeSelfConduct = 10.0;
                    home(with, 4672, y[0], -3604, Direction.EAST);
                    borya.home()
                        .setDown2(
                            new HomeMemory.Home(
                                4672.5,
                                -3603.5,
                                y[0],
                                y[0] + 3,
                                new float[]{4670.0F, 4675.0F, 4675.0F, 4670.0F},
                                new float[]{-3606.0F, -3606.0F, -3601.0F, -3601.0F},
                                HomeGuess.Tier.HOME,
                                0.9,
                                false,
                                0L,
                                with.you.getUUID()
                            )
                        );
                }
            );
        withoutAngry(with);
        with.whenName(borya -> borya.conduct() == BoryaEntity.SeeOff.CONDUCT, borya -> Foe.homeSelf = HOME_SELF_GAME);
        with.whenName(
            borya -> borya.conduct() == BoryaEntity.SeeOff.CONDUCT && Math.hypot(borya.getX() - 4672.5, borya.getZ() - -3603.5) < 15.0,
            borya -> withBreaks(with, 4672, y[0], -3604)
        );
    }

    private static void youLayDown(Check.Scene with, boolean own2) {
        with.nights().floor(4700, -3600, 6).then(borya -> {
            int y = inBurrow2(with, borya);
            bed(with, 4698, y, -3596);
            bed(with, 4699, y, -3596);
            if (own2) {
                for (int x = 4697; x <= 4700; x++) {
                    for (int z = -3601; z <= -3599; z++) {
                        with.world3.setBlock(new BlockPos(x, y + 59, z), Blocks.STONE.defaultBlockState(), 2);
                    }
                }

                borya.bed().assigned2(borya, bed(with, 4699, y + 60, -3600));
            }
        });
        withoutAngry(with);
    }

    private static int platform(Check.Scene with) {
        int y = with.you.getBlockY();

        for (int x = 4666; x <= 4704; x++) {
            for (int z = -3614; z <= -3593; z++) {
                for (int h = y - 4; h <= y - 2; h++) {
                    with.world3.setBlock(new BlockPos(x, h, z), Blocks.DIRT.defaultBlockState(), 2);
                }

                with.world3.setBlock(new BlockPos(x, y - 1, z), Blocks.GRASS_BLOCK.defaultBlockState(), 2);

                for (int h = y; h <= y + 16; h++) {
                    with.world3.setBlock(new BlockPos(x, h, z), Blocks.AIR.defaultBlockState(), 2);
                }
            }
        }

        for (int x = 4696; x <= 4701; x++) {
            for (int z = -3602; z <= -3598; z++) {
                for (int h = y + 59; h <= y + 61; h++) {
                    with.world3.setBlock(new BlockPos(x, h, z), Blocks.AIR.defaultBlockState(), 2);
                }
            }
        }

        return y;
    }

    private static int inBurrow2(Check.Scene with, BoryaEntity borya) {
        int y = platform(with);

        for (int x = 4691; x <= 4694; x++) {
            for (int h = 0; h <= 2; h++) {
                for (int z = -3601; z <= -3599; z++) {
                    with.world3.setBlock(new BlockPos(x, y + h, z), Blocks.STONE.defaultBlockState(), 2);
                }
            }
        }

        for (int x = 4692; x <= 4693; x++) {
            for (int h = 0; h <= 1; h++) {
                with.world3.setBlock(new BlockPos(x, y + h, -3600), Blocks.AIR.defaultBlockState(), 2);
            }
        }

        BlockPos passage = new BlockPos(4694, y, -3600);
        with.world3.setBlock(passage, Blocks.DIRT.defaultBlockState(), 2);
        with.world3.setBlock(passage.above(), Blocks.DIRT.defaultBlockState(), 2);
        borya.teleportTo(4693.5, y, -3599.5);
        borya.setPose(Pose.SLEEPING);
        borya.burrowOpens(List.of(passage, passage.above()));
        borya.tasks().interrupted(borya, "проверка: в нору");
        return y;
    }

    private static void home(Check.Scene with, int cx, int y, int cz, Direction whereTo) {
        Placed.placesBegan();

        try {
            buildingHome(with, cx, y, cz, whereTo);
        } finally {
            Placed.placesEnded();
        }
    }

    private static void buildingHome(Check.Scene with, int cx, int y, int cz, Direction whereTo) {
        BlockState plank = Blocks.OAK_PLANKS.defaultBlockState();

        for (int dx = -3; dx <= 3; dx++) {
            for (int dz = -3; dz <= 3; dz++) {
                boolean wall = Math.abs(dx) == 3 || Math.abs(dz) == 3;

                for (int h = 0; h <= 2; h++) {
                    with.world3.setBlock(new BlockPos(cx + dx, y + h, cz + dz), wall ? plank : Blocks.AIR.defaultBlockState(), 2);
                }

                with.world3.setBlock(new BlockPos(cx + dx, y + 3, cz + dz), plank, 2);
            }
        }

        BlockPos OPENING = new BlockPos(cx + 3 * whereTo.getStepX(), y, cz + 3 * whereTo.getStepZ());
        BlockState door = (BlockState)Blocks.OAK_DOOR.defaultBlockState().setValue(DoorBlock.FACING, whereTo);
        with.world3.setBlock(OPENING, (BlockState)door.setValue(DoorBlock.HALF, DoubleBlockHalf.LOWER), 2);
        with.world3.setBlock(OPENING.above(), (BlockState)door.setValue(DoorBlock.HALF, DoubleBlockHalf.UPPER), 2);
        with.world3.setBlock(OPENING.relative(whereTo).relative(whereTo.getClockWise()), Blocks.TORCH.defaultBlockState(), 2);
        with.world3.setBlock(new BlockPos(cx - 2, y, cz - 2), Blocks.FURNACE.defaultBlockState(), 2);
        with.world3.setBlock(new BlockPos(cx + 2, y, cz - 2), Blocks.CHEST.defaultBlockState(), 2);
        with.world3.setBlock(new BlockPos(cx + 2, y, cz + 2), Blocks.CRAFTING_TABLE.defaultBlockState(), 2);
        with.world3.setBlock(new BlockPos(cx - 2, y, cz + 2), Blocks.TORCH.defaultBlockState(), 2);
    }

    private static void withBreaks(Check.Scene with, int cx, int y, int cz) {
        for (int dx = -3; dx <= 3; dx++) {
            for (int dz = -3; dz <= 3; dz++) {
                for (int h = 0; h <= 3; h++) {
                    with.world3.setBlock(new BlockPos(cx + dx, y + h, cz + dz), Blocks.AIR.defaultBlockState(), 2);
                }
            }
        }
    }

    private static BlockPos bed(Check.Scene with, int x, int y, int z) {
        BlockState bed = (BlockState)Blocks.RED_BED.defaultBlockState().setValue(BedBlock.FACING, Direction.NORTH);
        BlockPos head = new BlockPos(x, y, z);
        Placed.placesBegan();

        try {
            with.world3.setBlock(head.south(), (BlockState)bed.setValue(BedBlock.PART, BedPart.FOOT), 2);
            with.world3.setBlock(head, (BlockState)bed.setValue(BedBlock.PART, BedPart.HEAD), 2);
        } finally {
            Placed.placesEnded();
        }

        return head;
    }

    private static void homeNearestSelf(Check.Scene with) {
        int[] y = new int[]{0};
        with.nights()
            .floor(4700, -3600, 6)
            .then(
                borya -> {
                    y[0] = inBurrow2(with, borya);
                    home(with, 4672, y[0], -3604, Direction.EAST);
                    borya.home()
                        .setDown2(
                            new HomeMemory.Home(
                                4672.5,
                                -3603.5,
                                y[0],
                                y[0] + 3,
                                new float[]{4670.0F, 4675.0F, 4675.0F, 4670.0F},
                                new float[]{-3606.0F, -3606.0F, -3601.0F, -3601.0F},
                                HomeGuess.Tier.HOME,
                                0.9,
                                false,
                                0L,
                                with.you.getUUID()
                            )
                        );
                }
            );
        withoutAngry(with);
    }

    private static void conductAngry(Check.Scene with) {
        with.nights().floor(4700, -3600, 6).then(borya -> inBurrow2(with, borya));
        withoutAngry(with);
        int[] wireCount = new int[]{0};
        with.whenName(borya -> borya.conduct() == BoryaEntity.SeeOff.CONDUCT && ++wireCount[0] > 200, borya -> {
            Zombie zombie = (Zombie)EntityType.ZOMBIE.create(with.world3);
            if (zombie != null) {
                double x = with.you.getX() - with.you.getLookAngle().x * 14.0;
                double z = with.you.getZ() - with.you.getLookAngle().z * 14.0;
                int top = with.world3.getHeight(Types.MOTION_BLOCKING_NO_LEAVES, Mth.floor(x), Mth.floor(z));
                zombie.moveTo(x, top, z, 0.0F, 0.0F);
                zombie.addTag("mcfriend_сцена_злой");
                zombie.setPersistenceRequired();
                with.world3.addFreshEntity(zombie);
                zombie.setTarget(with.you);
            }
        });
    }

    private static void livelierStands(Check.Scene with) {
        with.floor(4700, -3600, 5).then(borya -> {
            int y = platform(with);
            borya.teleportTo(4695.5, y, -3599.5);
        });
        withoutAngry(with);
    }

    private static void livelierWall(Check.Scene with) {
        with.floor(4700, -3600, 8).then(borya -> {
            int y = platform(with);

            for (int x = 4691; x <= 4701; x++) {
                for (int z = -3605; z <= -3595; z++) {
                    if (x == 4691 || x == 4701 || z == -3605 || z == -3595) {
                        for (int h = 0; h <= 3; h++) {
                            with.world3.setBlock(new BlockPos(x, y + h, z), Blocks.STONE.defaultBlockState(), 2);
                        }
                    }
                }
            }

            borya.moveTo(4692.5, y, -3599.5, 90.0F, 0.0F);
            borya.setYHeadRot(90.0F);
            borya.yHeadRotO = 90.0F;
            borya.yBodyRot = 90.0F;
            borya.yBodyRotO = 90.0F;
        });
        withoutAngry(with);
    }

    private static void withoutAngry(Check.Scene with) {
        with.whenName(
            borya -> {
                if (borya.level().getGameTime() % 20L == 0L) {
                    for (Mob angry : with.world3
                        .getEntitiesOfClass(
                            Mob.class,
                            with.you.getBoundingBox().inflate(48.0),
                            m -> m instanceof Enemy && !m.getTags().contains("mcfriend_сцена_злой")
                        )) {
                        angry.discard();
                    }
                }

                return false;
            },
            borya -> {}
        );
    }
}
