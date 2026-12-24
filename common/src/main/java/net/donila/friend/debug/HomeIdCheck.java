package net.donila.friend.debug;

import java.util.List;
import java.util.function.Consumer;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.home.HomeMemory;
import net.donila.friend.home.Placed;
import net.donila.friend.home.Presence;
import net.donila.friend.skills.MineProgress;
import net.donila.friend.skills.OpenSkills;
import net.donila.friend.task.Teleport;
import net.minecraft.commands.arguments.EntityAnchorArgument.Anchor;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.projectile.Arrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.level.levelgen.Heightmap.Types;
import net.minecraft.world.phys.Vec3;

final class HomeIdCheck {
    static final BlockPos HOME = new BlockPos(4423, 0, -3103);
    static final int X = 4650;
    static final int Z = -3100;
    static final BlockPos NEW = new BlockPos(4658, 0, -3086);
    static final BlockPos NEW_WAS = new BlockPos(4658, 0, -3114);
    static final BlockPos CAVE = new BlockPos(4643, 30, -3103);
    static final BlockPos STREAM_LOWER = new BlockPos(4686, 2, -3025);
    static final BlockPos STREAM_TOP = new BlockPos(4674, 17, -3040);
    static final int[][] PEN = new int[][]{{4642, -3100}, {4575, -3100}};
    static final int[][] BED = new int[][]{{4648, -3098}, {4646, -3098}, {4625, -3097}};
    private static BlockPos pond;
    static final List<Check.Entry> ITEM = List.of(
        new Check.Entry("Иди домой: кнопка", "Нажми R.", "В колесе есть «Иди домой», кнопка не серая.", with -> far(with, 5)),
        new Check.Entry(
            "Иди домой: ты стоишь рядом",
            "Нажми R, потом «Иди домой». Стой на месте.",
            "Боря говорит фразу и уходит домой, хоть ты и рядом.",
            with -> far(with, 5)
        ),
        new Check.Entry(
            "Иди домой: пешком, без переноса",
            "Нажми R, потом «Иди домой». Убеги на восток дальше 150 блоков и открой H.",
            "В окне H Боря идёт домой сам, не переносится.",
            with -> far(with, 5)
        ),
        new Check.Entry(
            "Иди домой: снова с тобой",
            "Нажми R, потом «Иди домой». Жди. Сцена сама поставит тебя у него на дороге.",
            "Боря добегает до тебя на 20 блоков и дальше домой не идёт. Он снова с тобой.",
            with -> far(with, 5).acrossPrep(20, HomeIdCheck::whenLeave)
        ),
        new Check.Entry(
            "Иди домой: ночь, зомби",
            "Ночь. Нажми R, потом «Иди домой». Смотри издали.",
            "На дороге два зомби. Боря обходит их стороной и бежит домой.",
            with -> far(with, 5).nights().acrossPrep(20, afterButton(40, b -> {
                beast(b, EntityType.ZOMBIE, -20, 0);
                beast(b, EntityType.ZOMBIE, -24, 2);
            }))
        ),
        new Check.Entry(
            "Иди домой: дождь",
            "Идёт дождь. Постой 10 секунд. Потом отойди на 20 блоков.",
            "Ты стоишь: Боря прячется под крышу рядом. Ты пошёл: он идёт за тобой.",
            with -> far(with, 5).acrossPrep(1, HomeIdCheck::rain)
        ),
        new Check.Entry(
            "Иди домой: устал, кровать по пути",
            "Нажми R, потом «Иди домой».",
            "Боря устал: ложится в кровать по дороге, отдыхает и идёт домой.",
            with -> far(with, 5).acrossPrep(1, b -> {
                b.meters().set("энергия", 2.0);
                ServerLevel world3 = (ServerLevel)b.level();
                bed(world3, BED[2][0], terrain(world3, BED[2][0], BED[2][1]), BED[2][1]);
            })
        ),
        new Check.Entry(
            "Иди домой: голоден",
            "Боря попросит еды: ответь «Нет». Потом нажми R и «Иди домой».",
            "Идёт домой. Зверь ближе 16 блоков: поохотится. Кругами не ходит.",
            with -> far(with, 5).acrossPrep(1, b -> HungerCheck.satiety(b, 2.5))
        ),
        new Check.Entry(
            "Иди домой: застрял в загоне",
            "Отойди на восток дальше 60 блоков. На загон не смотри.",
            "Через 15–30 секунд Боря не в загоне: он ближе к дому и идёт сам.",
            with -> far(with, 8).acrossPrep(1, b -> {
                pen2(b);
                b.flip("ходить за мной", false);
                b.home2();
            })
        ),
        new Check.Entry(
            "Иди домой: застрял под землёй",
            "Открой H: Боря в пещере под землёй. Закрой H. Смотри на землю перед собой 10 секунд. Потом отвернись на 5 секунд и повернись обратно.",
            "Пока смотришь, Боря не появляется. Повернулся обратно: он наверху и бежит на запад, к дому.",
            with -> far(with, 8).acrossPrep(1, b -> {
                inCave(b);
                b.flip("ходить за мной", false);
                b.home2();
            }).acrossPrep(3, HomeIdCheck::afterWindow)
        ),
        new Check.Entry(
            "Окно H: перенос к тебе",
            "В начале Боря стоит рядом с тобой, на земле. Открой H и держи 20 секунд. Потом закрой.",
            "Через 2 секунды после открытия Боря в окне оказывается в загоне далеко от тебя и стоит там. Закрыл окно: через пару секунд он рядом с тобой.",
            with -> clean(with).home(HOME).floor(4650, -3100, 5).acrossPrep(1, HomeIdCheck::waitWindow)
        ),
        new Check.Entry(
            "Дома без тебя: жизнь",
            "Открой H и смотри минуту.",
            "Боря у своего дома: бродит, смотрит на коров и на солнце. Столбом не стоит.",
            with -> far(with, 5).acrossPrep(1, b -> {
                byHome(b);
                beast(b, EntityType.COW, 6, 6);
                beast(b, EntityType.COW, 8, 4);
            })
        ),
        new Check.Entry(
            "Дома без тебя: ночь",
            "Ночь. Ляг в кровать рядом с тобой.",
            "Ночь пропускается. Утром открой H: Боря у своего дома.",
            with -> clean(with).home(HOME).bed().floor(4650, -3100, 5).nights().acrossPrep(1, b -> {
                byHome(b);
                ServerLevel world3 = (ServerLevel)b.level();
                bed(world3, BED[0][0], terrain(world3, BED[0][0], BED[0][1]), BED[0][1]);
            })
        ),
        new Check.Entry(
            "Дома без тебя: пчела",
            "Открой H и смотри 30 секунд.",
            "Боря у своего дома. Через 2 секунды рядом с ним появляется пчела. Он пугается и убегает от неё. Потом возвращается к дому. Пока пчела там, пугается снова.",
            with -> far(with, 5).acrossPrep(1, b -> {
                byHome(b);
                beeAfterWindow(b);
            })
        ),
        new Check.Entry(
            "Дома без тебя: дождь", "Идёт дождь. Открой H.", "Боря сидит в доме или под крышей. По двору не бегает.", with -> far(with, 5).acrossPrep(1, b -> {
                byHome(b);
                rain(b);
            })
        ),
        new Check.Entry(
            "Дом: кровать в поле на одну ночь",
            "Ночь. Ляг в кровать и проспи до утра. Утром нажми F9.",
            "F9 показывает дом Бори на прежнем месте, а не у этих кроватей.",
            with -> far(with, 5).nights().acrossPrep(1, b -> {
                ServerLevel world3 = (ServerLevel)b.level();
                bed(world3, BED[0][0], terrain(world3, BED[0][0], BED[0][1]), BED[0][1]);
                bed(world3, BED[1][0], terrain(world3, BED[1][0], BED[1][1]), BED[1][1]);
            })
        ),
        new Check.Entry(
            "Дом: переезд за две ночи",
            "Новый домик стоит на суше в 16 блоках слева позади тебя. Проспи в нём две ночи подряд. После каждой нажми F9. Вторую ночь можно ускорить: /time add 12000.",
            "После первой ночи дом Бори старый. После второй: этот новый.",
            with -> {
                with.home(NEW);
                clean(with).home(HOME).floor(4650, -3100, 5).nights().acrossPrep(1, b -> {
                    ServerLevel world3 = (ServerLevel)b.level();
                    int y = terrain(world3, NEW.getX(), NEW.getZ());
                    bed(world3, NEW.getX() - 1, y, NEW.getZ());
                    bed(world3, NEW.getX() + 1, y, NEW.getZ());
                    livedIn(world3, NEW);
                    Presence.of(world3).stayABit(with.you.getUUID(), HOME.atY(y), 600.0, world3.getGameTime() - 80000L);
                });
            }
        ),
        new Check.Entry(
            "Иди домой: злится",
            "Нажми R, потом «Иди домой».",
            "Боря зол: говорит злую фразу и всё равно идёт домой.",
            with -> far(with, 5).acrossPrep(1, b -> b.hurtTo(b.level().getGameTime() + 2400L))
        ),
        new Check.Entry(
            "Иди домой: без сил",
            "Нажми R, потом «Иди домой».",
            "Боря без сил: говорит усталую фразу и идёт домой шагом.",
            with -> far(with, 5).acrossPrep(1, b -> b.meters().set("энергия", 1.0))
        ),
        new Check.Entry(
            "Злые вокруг Бори без тебя",
            "Ночь. Открой H и смотри 2 минуты.",
            "Вокруг его дома появляются зомби, скелеты, пауки.",
            with -> far(with, 5).nights().acrossPrep(1, HomeIdCheck::byHome)
        ),
        new Check.Entry(
            "Иди домой: зомби бьёт, есть меч", "Ночь. Нажми R, потом «Иди домой».", "Зомби бьёт Борю. У Бори меч: он отбивается и идёт домой.", with -> {
                Check.Scene sceneRef = far(with, 5);
                OpenSkills.opens2("borya", "бой");

                for (String n2 : List.of("м1", "м2", "м3", "м4", "б1", "б2", "б3")) {
                    OpenSkills.opens2("fight", n2);
                }

                sceneRef.nights().acrossPrep(1, HomeIdCheck::arm).acrossPrep(20, afterButton(40, HomeIdCheck::beat2));
            }
        ),
        new Check.Entry(
            "Иди домой: зомби сбил в воду",
            "Нажми R, потом «Иди домой».",
            "Зомби сбивает Борю в пруд. Он вылезает на берег подальше от зомби.",
            with -> far(with, 5).acrossPrep(20, afterButton(40, HomeIdCheck::inPond))
        ),
        new Check.Entry(
            "Дом: свой блок в яме",
            "Стой на месте и смотри на яму перед собой. Жди минуту.",
            "Боря в яме на своём блоке. Он вылезает, ломает блок с края ямы и остаётся наверху. В яме не сидит.",
            with -> clean(with).home(HOME).floor(HomeIdCheck.PIT_BLOCK.getX() + 7, HomeIdCheck.PIT_BLOCK.getZ(), 7).acrossPrep(1, HomeIdCheck::inPit)
        ),
        new Check.Entry(
            "Иди домой: скелет стреляет",
            "Нажми R, потом «Иди домой». Смотри Боре вслед.",
            "Справа стоит скелет. В Борю дважды попадает стрела. Он не останавливается и бежит дальше домой.",
            with -> far(with, 5).acrossPrep(20, afterButton(10, HomeIdCheck::whenRun))
        ),
        new Check.Entry(
            "Течение: пещерный ручей",
            "Стой на месте и смотри вниз по ручью.",
            "Ты в пещере у истока ручья, Боря внизу. Примерно за 20 секунд он поднимается к тебе по ручью, против течения.",
            with -> {
                Check.Scene sceneRef = clean(with).home(HOME).floor(4650, -3100, 5).behindByYou();
                sceneRef.acrossPrep(1, b -> inStream(sceneRef, b));
            }
        ),
        new Check.Entry(
            "Иди домой: под землёй, ты не смотришь",
            "Ты стоишь спиной к Боре, он в пещере под землёй. Подожди 5 секунд и повернись назад.",
            "Боря уже наверху и бежит на запад, к дому. На месте не стоит.",
            with -> {
                Check.Scene sceneRef = far(with, 8);
                sceneRef.acrossPrep(1, b -> {
                    sceneRef.you.teleportTo((ServerLevel)b.level(), sceneRef.you.getX(), sceneRef.you.getY(), sceneRef.you.getZ(), -90.0F, 0.0F);
                    sceneRef.you.setYHeadRot(-90.0F);
                    inCave(b);
                    b.flip("ходить за мной", false);
                    b.home2();
                });
            }
        )
    );
    static final BlockPos PIT_BLOCK = new BlockPos(4422, 65, -3109);

    private HomeIdCheck() {
    }

    private static int terrain(ServerLevel world3, int x, int z) {
        return world3.getChunkSource().getGenerator().getBaseHeight(x, z, Types.OCEAN_FLOOR_WG, world3, world3.getChunkSource().randomState());
    }

    static void withoutTrack(ServerLevel world3) {
        if (pond != null) {
            for (int dx = -4; dx <= 4; dx++) {
                for (int dz = -4; dz <= 4; dz++) {
                    for (int dy = -2; dy <= -1; dy++) {
                        BlockPos where = pond.offset(dx, dy, dz);
                        if (!world3.getFluidState(where).isEmpty()) {
                            world3.setBlock(where, Blocks.DIRT.defaultBlockState(), 2);
                        }
                    }
                }
            }

            pond = null;
        }

        for (int[] z2 : PEN) {
            int y = terrain(world3, z2[0], z2[1]);

            for (int dx = -2; dx <= 2; dx++) {
                for (int dz = -2; dz <= 2; dz++) {
                    for (int h = -1; h <= 4; h++) {
                        BlockPos where = new BlockPos(z2[0] + dx, y + h, z2[1] + dz);
                        if (world3.getBlockState(where).is(Blocks.BEDROCK)) {
                            world3.setBlock(where, h < 0 ? Blocks.STONE.defaultBlockState() : Blocks.AIR.defaultBlockState(), 2);
                        }
                    }
                }
            }

            for (int dx = -2; dx <= 2; dx++) {
                for (int dz = -2; dz <= 2; dz++) {
                    for (int h = 0; h <= 4; h++) {
                        BlockPos where = new BlockPos(z2[0] + dx, y + h, z2[1] + dz);
                        if (world3.getBlockState(where).is(Blocks.STONE)) {
                            world3.setBlock(where, Blocks.AIR.defaultBlockState(), 2);
                        }
                    }
                }
            }
        }

        for (int[] toward : BED) {
            int y = terrain(world3, toward[0], toward[1]);

            for (int h = -1; h <= 3; h++) {
                for (int dz = -1; dz <= 0; dz++) {
                    BlockPos where = new BlockPos(toward[0], y + h, toward[1] + dz);
                    if (world3.getBlockState(where).getBlock() instanceof BedBlock) {
                        world3.setBlock(where, Blocks.AIR.defaultBlockState(), 2);
                    }
                }
            }
        }

        int[] toward = PEN[0];
        int top = terrain(world3, toward[0], toward[1]);

        for (int dx = -2; dx <= 2; dx++) {
            for (int dz = -2; dz <= 2; dz++) {
                for (int inY = world3.getMinBuildHeight() + 5; inY < top; inY++) {
                    BlockPos where = new BlockPos(toward[0] + dx, inY, toward[1] + dz);
                    if (world3.getBlockState(where).is(Blocks.BEDROCK)) {
                        world3.setBlock(where, Blocks.STONE.defaultBlockState(), 2);
                    }
                }
            }
        }

        for (BlockPos home : List.of(NEW, NEW_WAS)) {
            int y = terrain(world3, home.getX(), home.getZ());

            for (int dx = -3; dx <= 3; dx++) {
                for (int dz = -3; dz <= 4; dz++) {
                    for (int h = 0; h <= 6; h++) {
                        BlockPos where = new BlockPos(home.getX() + dx, y + h, home.getZ() + dz);
                        BlockState what = world3.getBlockState(where);
                        if (what.is(Blocks.OAK_PLANKS)
                            || what.is(Blocks.OAK_DOOR)
                            || what.getBlock() instanceof BedBlock
                            || what.is(Blocks.CHEST)
                            || what.is(Blocks.CRAFTING_TABLE)
                            || what.is(Blocks.FURNACE)
                            || what.is(Blocks.TORCH)) {
                            world3.setBlock(where, Blocks.AIR.defaultBlockState(), home == NEW_WAS ? 3 : 2);
                        }
                    }
                }
            }
        }
    }

    private static Check.Scene far(Check.Scene with, int far) {
        return clean(with).home(HOME).floor(4650, -3100, far).behindByYou().acrossPrep(1, BoryaEntity::behindMeFarAtOnceNow);
    }

    private static Check.Scene clean(Check.Scene with) {
        if (OpenSkills.opens("borya", "бой")) {
            OpenSkills.againKey("borya", "бой");
        }

        OpenSkills.closesBranch("fight");
        MineProgress.reset();
        with.you.removeEffect(MobEffects.NIGHT_VISION);
        return with;
    }

    private static int ground(ServerLevel world3, int x, int z) {
        return world3.getHeight(Types.MOTION_BLOCKING_NO_LEAVES, x, z);
    }

    private static void byHome(BoryaEntity b) {
        HomeMemory.Home home = b.home().home();
        b.flip("ходить за мной", false);
        b.teleportTo(home.x(), home.lower(), home.z());
        b.home2();
    }

    private static void bed(ServerLevel world3, int x, int y, int z) {
        BlockState toward = (BlockState)Blocks.RED_BED.defaultBlockState().setValue(BedBlock.FACING, Direction.NORTH);
        world3.setBlock(new BlockPos(x, y, z), (BlockState)toward.setValue(BedBlock.PART, BedPart.FOOT), 2);
        world3.setBlock(new BlockPos(x, y, z - 1), (BlockState)toward.setValue(BedBlock.PART, BedPart.HEAD), 2);
        Placed.of(world3).noteDown(new BlockPos(x, y, z));
        Placed.of(world3).noteDown(new BlockPos(x, y, z - 1));
    }

    private static void setDown2(ServerLevel world3, BlockPos where, BlockState what) {
        world3.setBlock(where, what, 2);
        Placed.of(world3).noteDown(where);
    }

    private static void livedIn(ServerLevel world3, BlockPos center) {
        int x = center.getX();
        int z = center.getZ();
        int y = terrain(world3, x, z);

        for (int dx = -2; dx <= 2; dx++) {
            for (int dz = -2; dz <= 2; dz++) {
                for (int h = 0; h <= 4; h++) {
                    BlockPos where = new BlockPos(x + dx, y + h, z + dz);
                    BlockState what = world3.getBlockState(where);
                    if (what.is(Blocks.OAK_PLANKS) || what.is(Blocks.OAK_DOOR)) {
                        Placed.of(world3).noteDown(where);
                    }
                }
            }
        }

        setDown2(world3, new BlockPos(x - 1, y, z + 1), Blocks.CHEST.defaultBlockState());
        setDown2(world3, new BlockPos(x + 1, y, z + 1), Blocks.CRAFTING_TABLE.defaultBlockState());
        setDown2(world3, new BlockPos(x, y, z - 1), Blocks.FURNACE.defaultBlockState());
        setDown2(world3, new BlockPos(x, y + 1, z - 1), Blocks.TORCH.defaultBlockState());
    }

    private static void pen2(BoryaEntity b) {
        ServerLevel world3 = (ServerLevel)b.level();
        BlockPos by = new BlockPos(b.getBlockX(), terrain(world3, b.getBlockX(), b.getBlockZ()), b.getBlockZ());
        b.teleportTo(by.getX() + 0.5, by.getY(), by.getZ() + 0.5);

        for (int dx = -2; dx <= 2; dx++) {
            for (int dz = -2; dz <= 2; dz++) {
                world3.setBlock(by.offset(dx, -1, dz), Blocks.BEDROCK.defaultBlockState(), 2);
                boolean wall = Math.abs(dx) == 2 || Math.abs(dz) == 2;

                for (int h = 0; h <= 2; h++) {
                    world3.setBlock(by.offset(dx, h, dz), wall ? Blocks.BEDROCK.defaultBlockState() : Blocks.AIR.defaultBlockState(), 2);
                }
            }
        }
    }

    private static void inCave(BoryaEntity b) {
        ServerLevel world3 = (ServerLevel)b.level();
        BlockPos better = null;
        double nearest = Double.MAX_VALUE;

        for (BlockPos toward : BlockPos.betweenClosed(CAVE.offset(-4, -3, -4), CAVE.offset(4, 3, 4))) {
            boolean floor2 = !world3.getBlockState(toward.below()).getCollisionShape(world3, toward.below()).isEmpty() && world3.getFluidState(toward.below()).isEmpty();
            boolean empty = world3.getBlockState(toward).isAir() && world3.getBlockState(toward.above()).isAir();
            if (floor2 && empty && toward.distSqr(CAVE) < nearest) {
                nearest = toward.distSqr(CAVE);
                better = toward.immutable();
            }
        }

        BlockPos there = better == null ? CAVE : better;
        b.teleportTo(there.getX() + 0.5, there.getY(), there.getZ() + 0.5);
        b.setDeltaMovement(Vec3.ZERO);
    }

    private static void afterWindow(BoryaEntity b) {
        Check.wait2(who2 -> !who2.isAlive() || Teleport.windowOpens(who2), who2 -> Check.wait2(toward -> !toward.isAlive() || !Teleport.windowOpens(toward), toward -> {
            if (toward.isAlive() && toward.getY() < toward.level().getHeight(Types.MOTION_BLOCKING_NO_LEAVES, toward.getBlockX(), toward.getBlockZ()) - 5) {
                toward.tasks().interrupted(toward, "окно H закрыто");
            }
        }));
    }

    private static void skeleton(BoryaEntity b) {
        ServerLevel world3 = (ServerLevel)b.level();
        Mob m = (Mob)EntityType.SKELETON.create(world3);
        int x = b.getBlockX() + 4;
        int z = b.getBlockZ() - 12;
        m.moveTo(x + 0.5, ground(world3, x, z), z + 0.5, 0.0F, 0.0F);
        m.setItemSlot(EquipmentSlot.HEAD, new ItemStack(Items.LEATHER_HELMET));
        m.setNoAi(true);
        m.setPersistenceRequired();
        world3.addFreshEntity(m);
        m.lookAt(Anchor.EYES, b.position());
        arrow(b, m);
        Check.acrossPrep(50, who2 -> {
            if (who2.isAlive() && m.isAlive()) {
                arrow(who2, m);
            }
        });
    }

    private static void whenRun(BoryaEntity b) {
        double x = b.getX();
        double z = b.getZ();
        Check.wait2(who2 -> !who2.isAlive() || Math.hypot(who2.getX() - x, who2.getZ() - z) >= 10.0, who2 -> {
            if (who2.isAlive()) {
                skeleton(who2);
            }
        });
    }

    private static void arrow(BoryaEntity b, Mob arrow2) {
        ServerLevel world3 = (ServerLevel)b.level();
        Arrow a = (Arrow)EntityType.ARROW.create(world3);
        Vec3 offFrom = arrow2.position().subtract(b.position()).multiply(1.0, 0.0, 1.0).normalize();
        Vec3 goals2 = b.position().add(b.getDeltaMovement()).add(0.0, b.getBbHeight() * 0.6, 0.0);
        Vec3 startN = goals2.add(offFrom.scale(2.0));
        a.setOwner(arrow2);
        a.setPos(startN.x, startN.y, startN.z);
        a.setBaseDamage(1.0);
        a.shoot(-offFrom.x, 0.0, -offFrom.z, 2.2F, 0.0F);
        world3.addFreshEntity(a);
    }

    private static void bee(BoryaEntity b) {
        ServerLevel world3 = (ServerLevel)b.level();
        Mob m = (Mob)EntityType.BEE.create(world3);
        m.moveTo(b.getX() + 1.5, b.getY() + 1.0, b.getZ(), 0.0F, 0.0F);
        m.setPersistenceRequired();
        world3.addFreshEntity(m);
    }

    private static void beeAfterWindow(BoryaEntity b) {
        if (b.isAlive()) {
            if (!Teleport.windowOpens(b)) {
                Check.acrossPrep(5, HomeIdCheck::beeAfterWindow);
            } else {
                Check.acrossPrep(40, who2 -> {
                    if (who2.isAlive()) {
                        bee(who2);
                    }
                });
            }
        }
    }

    private static void inStream(Check.Scene with, BoryaEntity b) {
        ServerLevel world3 = (ServerLevel)b.level();
        world3.getChunk(STREAM_LOWER.getX() >> 4, STREAM_LOWER.getZ() >> 4);
        world3.getChunk(STREAM_TOP.getX() >> 4, STREAM_TOP.getZ() >> 4);
        float turns = (float)Math.toDegrees(Math.atan2(-(STREAM_LOWER.getX() - STREAM_TOP.getX()), STREAM_LOWER.getZ() - STREAM_TOP.getZ()));
        with.you.teleportTo(world3, STREAM_TOP.getX() + 0.5, STREAM_TOP.getY(), STREAM_TOP.getZ() + 0.5, turns, 25.0F);
        with.you.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 2400, 0, false, false));
        b.teleportTo(STREAM_LOWER.getX() + 0.5, STREAM_LOWER.getY(), STREAM_LOWER.getZ() + 0.5);
        b.setDeltaMovement(Vec3.ZERO);
        b.flip("ходить за мной", true);
    }

    private static void beast(BoryaEntity b, EntityType<? extends Mob> kind, int dx, int dz) {
        ServerLevel world3 = (ServerLevel)b.level();
        Mob m = (Mob)kind.create(world3);
        int x = b.getBlockX() + dx;
        int z = b.getBlockZ() + dz;
        m.moveTo(x + 0.5, ground(world3, x, z), z + 0.5, 0.0F, 0.0F);
        m.setPersistenceRequired();
        world3.addFreshEntity(m);
    }

    private static Consumer<BoryaEntity> afterButton(int tick2, Consumer<BoryaEntity> what) {
        return new Consumer<BoryaEntity>() {
            public void accept(BoryaEntity b) {
                if (b.isAlive()) {
                    if (b.homeAlongButton()) {
                        Check.acrossPrep(tick2, what);
                    } else {
                        Check.acrossPrep(5, this);
                    }
                }
            }
        };
    }

    private static void youAhead(BoryaEntity b) {
        ServerLevel world3 = (ServerLevel)b.level();
        HomeMemory.Home home = b.home().home();
        ServerPlayer you = (ServerPlayer)world3.getServer().getPlayerList().getPlayers().stream().findFirst().orElse(null);
        if (home != null && you != null && b.homeAlongButton()) {
            double dx = home.x() - b.getX();
            double dz = home.z() - b.getZ();
            double to = Math.hypot(dx, dz);
            if (!(to < 40.0)) {
                int x = (int)Math.floor(b.getX() + dx / to * 30.0);
                int z = (int)Math.floor(b.getZ() + dz / to * 30.0);

                label41:
                for (int r = 0; r <= 6; r++) {
                    for (int ax = -r; ax <= r; ax++) {
                        for (int az = -r; az <= r; az++) {
                            world3.getChunk(x + ax >> 4, z + az >> 4);
                            BlockPos toward = new BlockPos(x + ax, ground(world3, x + ax, z + az), z + az);
                            if (world3.getFluidState(toward).isEmpty() && world3.getFluidState(toward.below()).isEmpty()) {
                                x += ax;
                                z += az;
                                break label41;
                            }
                        }
                    }
                }

                float turns = (float)Math.toDegrees(Math.atan2(-(b.getX() - (x + 0.5)), b.getZ() - (z + 0.5)));
                you.teleportTo(world3, x + 0.5, ground(world3, x, z), z + 0.5, turns, 0.0F);
            }
        }
    }

    private static void whenLeave(BoryaEntity b) {
        if (b.isAlive()) {
            ServerPlayer you = (ServerPlayer)((ServerLevel)b.level())
                .getServer()
                .getPlayerList()
                .getPlayers()
                .stream()
                .findFirst()
                .orElse(null);
            if (b.homeAlongButton() && you != null && b.distanceTo(you) > 65.0) {
                youAhead(b);
            } else {
                Check.acrossPrep(10, HomeIdCheck::whenLeave);
            }
        }
    }

    private static void waitWindow(BoryaEntity b) {
        if (b.isAlive()) {
            if (!Teleport.windowOpens(b)) {
                Check.acrossPrep(5, HomeIdCheck::waitWindow);
            } else {
                Check.acrossPrep(40, who2 -> {
                    ServerLevel world3 = (ServerLevel)who2.level();
                    int x = 4575;
                    who2.teleportTo(x + 0.5, ground(world3, x, -3100), -3099.5);
                    pen2(who2);
                    who2.flip("ходить за мной", true);
                });
            }
        }
    }

    private static void beat2(BoryaEntity b) {
        ServerLevel world3 = (ServerLevel)b.level();
        Mob z2 = (Mob)EntityType.ZOMBIE.create(world3);
        int x = b.getBlockX() - 2;
        int z = b.getBlockZ();
        z2.moveTo(x + 0.5, ground(world3, x, z), z + 0.5, 0.0F, 0.0F);
        z2.setPersistenceRequired();
        world3.addFreshEntity(z2);
        b.hurt(b.damageSources().mobAttack(z2), 2.0F);
    }

    private static void arm(BoryaEntity b) {
        b.bag().setItem(0, new ItemStack(Items.DIAMOND_SWORD));
        b.setItemSlot(EquipmentSlot.HEAD, new ItemStack(Items.DIAMOND_HELMET));
        b.setItemSlot(EquipmentSlot.CHEST, new ItemStack(Items.DIAMOND_CHESTPLATE));
        b.setItemSlot(EquipmentSlot.LEGS, new ItemStack(Items.DIAMOND_LEGGINGS));
        b.setItemSlot(EquipmentSlot.FEET, new ItemStack(Items.DIAMOND_BOOTS));
    }

    private static void inPond(BoryaEntity b) {
        ServerLevel world3 = (ServerLevel)b.level();
        int bx = b.getBlockX();
        int bz = b.getBlockZ();
        int y = ground(world3, bx, bz + 5);
        BlockPos ts = new BlockPos(bx, y, bz + 5);
        pond = ts;

        for (int dx = -4; dx <= 4; dx++) {
            for (int dz = -4; dz <= 4; dz++) {
                for (int dy = -2; dy <= 3; dy++) {
                    world3.setBlock(ts.offset(dx, dy, dz), dy < 0 ? Blocks.WATER.defaultBlockState() : Blocks.AIR.defaultBlockState(), 2);
                }
            }
        }

        Mob first = null;

        for (int dx : new int[]{-1, 1}) {
            Mob m = (Mob)EntityType.ZOMBIE.create(world3);
            int x = bx + dx;
            int z = bz - 2;
            m.moveTo(x + 0.5, ground(world3, x, z), z + 0.5, 0.0F, 0.0F);
            m.setPersistenceRequired();
            world3.addFreshEntity(m);
            first = first == null ? m : first;
        }

        b.teleportTo(bx + 0.5, y - 1, bz + 2.5);
        b.hurt(b.damageSources().mobAttack(first), 3.0F);
    }

    private static void rain(BoryaEntity b) {
        MinecraftServer server = b.level().getServer();
        server.overworld().setWeatherParameters(0, 24000, true, false);
        Check.weatherYouDat(server, true);
    }

    private static void inPit(BoryaEntity b) {
        ServerLevel world3 = (ServerLevel)b.level();
        world3.setBlock(PIT_BLOCK, Blocks.COBBLESTONE.defaultBlockState(), 3);
        b.building2().placed(PIT_BLOCK);
        b.flip("ходить за мной", false);
        b.teleportTo(PIT_BLOCK.getX() + 0.5, PIT_BLOCK.getY() + 1.0, PIT_BLOCK.getZ() + 0.5);
        b.home2();
    }
}
