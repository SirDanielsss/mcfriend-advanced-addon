package net.donila.friend.task;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.donila.friend.McFriend;
import net.donila.friend.diary.Where;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.entity.Appearance;
import net.donila.friend.home.HomeMemory;
import net.donila.friend.move.Heat;
import net.donila.friend.move.Terrain;
import net.donila.friend.okno.BoryaWindow;
import net.donila.friend.skills.OpenSkills;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap.Types;
import net.minecraft.world.phys.Vec3;

public final class Teleport {
    public static final double FAR = 60.0;
    public static final double FAR_ON_PREP_RUN = 20.0;
    public static volatile boolean ON_PREP_RUN_ONLY_NEARBY = true;
    static final double RUN_OFF_FROM = 4.0;
    static final double RUN_TO = 12.0;
    static final double RUN_BEHIND_3_WITH = 15.0;
    static final long ON_PREP_RUN_NOT_OFTEN = 60L;
    public static final double HOME_FAR = 120.0;
    private static final int HOME_AROUND = 6;
    static final double NEAREST = 10.0;
    static final double FAR2 = 16.0;
    static final int DROP_OFF = 4;
    static final double OVERVIEW = 80.0;
    static final int CHECK = 20;
    private static final int ATTEMPTS = 32;
    private static final Map<UUID, String> REFUSAL = new ConcurrentHashMap<>();
    private static final Map<UUID, Long> REFUSAL_IN = new ConcurrentHashMap<>();
    static final long REFUSAL_TIME_N_IN = 200L;
    private static final Map<UUID, ArrayDeque<Teleport.WasThere>> YOU_WAS = new ConcurrentHashMap<>();
    private static final Map<UUID, Long> ON_PREP_RUN_IN = new ConcurrentHashMap<>();
    static final double BEHIND_BACK_N_NOT_NEAREST = 1.5;
    private static final int BEHIND_BACK_N_GO_AROUND = 300;
    static final int CHOICE_OFF_FROM = 16;
    static final int CHOICE_TO = 64;
    static final double SCREEN_N = 40.0;
    public static volatile boolean NOT_ON_PREP_EYE = true;
    private static final int GO_AROUND = 2000;
    private static final int[] THERE_TO_AND_BACK = new int[]{0, 1, -1};
    static final double DOWN_NEAREST = 3.0;
    static final double DOWN_FAR = 7.5;

    static boolean holdNearby(BoryaEntity who) {
        return !ON_PREP_RUN_ONLY_NEARBY || who.switched("ходить за мной") || Appearance.firstBottom(who.level()) || who.mine().self().trainingNights(who);
    }

    private Teleport() {
    }

    public static void tick(BoryaEntity who) {
        if (who.tickCount % 20 == 0
            && who.level() instanceof ServerLevel world3
            && !who.ordered()
            && !who.isSleeping()
            && !who.bed().carry2()
            && !windowOpens(who)) {
            if (Sleep.nights(world3)) {
                who.bed().check(who);
            }

            if (!Sleep.timeToSleep(who)) {
                Task task2 = who.tasks().current();
                Player you = world3.getNearestPlayer(
                    who.getX(), who.getY(), who.getZ(), -1.0, who2 -> EntitySelector.NO_SPECTATORS.test(who2) && who2.isAlive()
                );
                boolean notWillReach = task2 instanceof Follow track && track.notWillReach(who);
                boolean run2 = you != null && youRun(who, world3, you);
                boolean onPrepRun = run2
                    && !notWillReach
                    && holdNearby(who)
                    && who.distanceTo(you) > 20.0
                    && who.distanceTo(you) <= 60.0
                    && onPrepRunMay(who, world3, you, task2 instanceof Follow);
                if (you != null && (!(who.distanceTo(you) <= 60.0) || notWillReach || onPrepRun)) {
                    if (task2 != null && !(task2 instanceof NothingToDo) && !(task2 instanceof Follow)) {
                        refusal(who, world3, "занят делом «" + task2.name() + "»");
                    } else if (who.byHome()) {
                        refusal(who, world3, "живёт у дома без тебя");
                    } else if (who.ownMine().inTrip()) {
                        refusal(who, world3, "в походе в свою шахту");
                    } else if (who.mine().cannotBehindByYou()) {
                        refusal(who, world3, "ты в шахте, ему туда нельзя — ждёт, пока выйдешь");
                    } else if (who.onFootAfterDeaths()) {
                        if (notWillReach && !who.existsPickaxe() && Where.underGround(world3, who.blockPosition())) {
                            int x = who.getBlockX();
                            int z = who.getBlockZ();
                            world3.getChunk(x >> 4, z >> 4);
                            BlockPos above = new BlockPos(x, world3.getHeight(Types.MOTION_BLOCKING_NO_LEAVES, x, z), z);
                            if (up(who, above)) {
                                who.tasks().interrupted(who, "наверх после твоей смерти");
                                McFriend.LOGGER.info("Боря: после твоей смерти под землёй дороги нет, кирки нет — наверх над собой, дальше пешком");
                            } else {
                                refusal(who, world3, "после смерти под землёй без кирки — наверху над ним места не нашлось");
                            }
                        } else {
                            refusal(who, world3, "после твоей смерти — пешком, пока не ближе 60");
                        }
                    } else if (who.weather().inSheltered()) {
                        refusal(who, world3, "в укрытии от дождя");
                    } else if (!who.wasNearby() && !who.mine().mayJump(who)) {
                        refusal(who, world3, "рядом с тобой не был — сперва дойдёт сам");
                    } else if (saw(you, who.position(), who.getBbHeight())) {
                        refusal(who, world3, "ты смотришь в его сторону");
                    } else {
                        boolean youUnderGround = Cramped.underGround(world3, you.blockPosition());
                        if (youUnderGround && !OpenSkills.mine()) {
                            refusal(who, world3, "ты под землёй, а навыка «Шахта» нет");
                        } else {
                            BlockPos whereTo = notWillReach ? towardYouDat(world3, who, you) : whereTo(world3, who, you);
                            if (whereTo == null && !notWillReach && youUnderGround) {
                                whereTo = towardYouDat(world3, who, you);
                            }

                            if (whereTo == null) {
                                refusal(who, world3, "места рядом с тобой, где ты не видишь, не нашлось");
                            } else {
                                double was = who.distanceTo(you);
                                who.tasks().interrupted(who, "телепорт к тебе");
                                who.stop();
                                who.teleportTo(whereTo.getX() + 0.5, Terrain.footHeight(world3, whereTo), whereTo.getZ() + 0.5);
                                who.setDeltaMovement(Vec3.ZERO);
                                who.resetFallDistance();
                                if (onPrepRun) {
                                    ON_PREP_RUN_IN.put(who.getUUID(), world3.getGameTime());
                                }

                                McFriend.LOGGER
                                    .info(
                                        "Боря: {} — был в {} бл, стал в {} бл, {}",
                                        new Object[]{
                                            notWillReach ? "дороги нет, телепорт к тебе" : (onPrepRun ? "ты бежишь, телепорт к тебе" : "телепорт к тебе"),
                                            String.format("%.0f", was),
                                            String.format("%.1f", who.distanceTo(you)),
                                            whereTo.toShortString()
                                        }
                                    );
                            }
                        }
                    }
                }
            }
        }
    }

    public static boolean alongNearest(BoryaEntity who, Player you) {
        if (who.level() instanceof ServerLevel world3
            && you != null
            && you.level() == world3
            && !saw(you, who.position(), who.getBbHeight())
            && !who.mine().cannotBehindByYou()
            && !who.onFootAfterDeaths()
            && !windowOpens(who)) {
            BlockPos whereTo = whereTo(world3, who, you);
            if (whereTo == null && Cramped.underGround(world3, you.blockPosition())) {
                if (!OpenSkills.mine()) {
                    refusal(who, world3, "поближе: ты под землёй, а навыка «Шахта» нет");
                    return false;
                }

                whereTo = towardYouDat(world3, who, you);
            }

            if (whereTo == null) {
                refusal(who, world3, "поближе: места рядом с тобой, где ты не видишь, не нашлось");
                return false;
            } else {
                double was = who.distanceTo(you);
                who.stop();
                who.teleportTo(whereTo.getX() + 0.5, Terrain.footHeight(world3, whereTo), whereTo.getZ() + 0.5);
                who.setDeltaMovement(Vec3.ZERO);
                who.resetFallDistance();
                McFriend.LOGGER
                    .info(
                        "Боря: поближе к тебе по делу — был в {} бл, стал в {} бл, {}",
                        new Object[]{String.format("%.0f", was), String.format("%.1f", who.distanceTo(you)), whereTo.toShortString()}
                    );
                return true;
            }
        } else {
            return false;
        }
    }

    public static boolean behindBackN(BoryaEntity who, Player you, double radius) {
        if (who.level() instanceof ServerLevel world3
            && you != null
            && !saw(you, who.position(), who.getBbHeight())
            && !who.onFootAfterDeaths()
            && !windowOpens(who)) {
            double growth = who.getBbHeight();
            BlockPos offFrom = Terrain.footing(world3, you.blockPosition(), growth);
            if (!Terrain.standable(world3, offFrom, growth)) {
                return false;
            }

            Vec3 gaze = you.getViewVector(1.0F);
            double aheadX = gaze.x;
            double aheadZ = gaze.z;
            double length = Math.hypot(aheadX, aheadZ);
            RandomSource lot = who.getRandom();
            List<Teleport.Place> place2 = new ArrayList<>();
            Heat heat = Heat.of(world3);
            Road.goAround(
                world3,
                offFrom,
                growth,
                THERE_TO_AND_BACK,
                300,
                false,
                cell -> Math.hypot(cell.getX() + 0.5 - you.getX(), cell.getZ() + 0.5 - you.getZ()) <= radius,
                thereTo -> {
                    double dx = thereTo.getX() + 0.5 - you.getX();
                    double dz = thereTo.getZ() + 0.5 - you.getZ();
                    double far = Math.hypot(dx, dz);
                    if (far >= 1.5 && !Terrain.climbable(world3, thereTo) && !Terrain.door(world3, thereTo) && withoutDangerous(world3, thereTo, heat)) {
                        double behindUs = length < 0.01 ? 0.0 : -(aheadX * dx + aheadZ * dz) / (length * far);
                        place2.add(new Teleport.Place(thereTo, behindUs + lot.nextDouble() * 0.1));
                    }

                    return false;
                }
            );
            place2.sort(Comparator.comparingDouble(Teleport.Place::price).reversed());

            for (Teleport.Place place3 : place2) {
                BlockPos where = place3.where();
                if (!saw(you, new Vec3(where.getX() + 0.5, Terrain.footHeight(world3, where), where.getZ() + 0.5), growth)) {
                    double was = who.distanceTo(you);
                    who.stop();
                    who.teleportTo(where.getX() + 0.5, Terrain.footHeight(world3, where), where.getZ() + 0.5);
                    who.setDeltaMovement(Vec3.ZERO);
                    who.resetFallDistance();
                    McFriend.LOGGER
                        .info(
                            "Боря: к тебе за спину — был в {} бл, стал в {} бл, {}",
                            new Object[]{String.format("%.0f", was), String.format("%.1f", who.distanceTo(you)), where.toShortString()}
                        );
                    return true;
                }
            }

            return false;
        } else {
            return false;
        }
    }

    public static boolean towardYouDatNoRoad(BoryaEntity who, Player you, String whySo) {
        if (!(who.level() instanceof ServerLevel world3 && you != null && you.level() == world3 && !windowOpens(who))) {
            return false;
        } else if (who.onFootAfterDeaths()) {
            refusal(who, world3, whySo + ": после твоей смерти — пешком");
            return false;
        } else if (saw(you, who.position(), who.getBbHeight())) {
            refusal(who, world3, whySo + ": ты смотришь в его сторону");
            return false;
        } else if (Cramped.underGround(world3, you.blockPosition()) && !OpenSkills.mine()) {
            refusal(who, world3, whySo + ": ты под землёй, а навыка «Шахта» нет");
            return false;
        } else {
            BlockPos whereTo = towardYouDat(world3, who, you);
            if (whereTo == null) {
                refusal(who, world3, whySo + ": места рядом с тобой, где ты не видишь, не нашлось");
                return false;
            } else {
                double was = who.distanceTo(you);
                who.stop();
                who.teleportTo(whereTo.getX() + 0.5, Terrain.footHeight(world3, whereTo), whereTo.getZ() + 0.5);
                who.setDeltaMovement(Vec3.ZERO);
                who.resetFallDistance();
                McFriend.LOGGER
                    .info(
                        "Боря: {} — дороги нет, перенёсся к тебе: был в {} бл, стал в {} бл, {}",
                        new Object[]{whySo, String.format("%.0f", was), String.format("%.1f", who.distanceTo(you)), whereTo.toShortString()}
                    );
                return true;
            }
        }
    }

    private static boolean youRun(BoryaEntity who, ServerLevel world3, Player you) {
        long now2 = world3.getGameTime();
        ArrayDeque<Teleport.WasThere> was = YOU_WAS.computeIfAbsent(who.getUUID(), who2 -> new ArrayDeque<>());
        if (!was.isEmpty() && (!was.peekLast().who2().equals(you.getUUID()) || now2 - was.peekLast().whenName() > 25L)) {
            was.clear();
        }

        was.addLast(new Teleport.WasThere(now2, you.getUUID(), you.position()));

        while (was.size() > 4) {
            was.removeFirst();
        }

        if (was.size() < 4) {
            return false;
        }

        Vec3 pastTense = null;

        for (Teleport.WasThere point : was) {
            if (pastTense != null) {
                double step2 = Math.hypot(point.where().x - pastTense.x, point.where().z - pastTense.z);
                if (step2 < 4.0 || step2 > 12.0) {
                    return false;
                }
            }

            pastTense = point.where();
        }

        Vec3 first = was.peekFirst().where();
        Vec3 last2 = was.peekLast().where();
        return Math.hypot(last2.x - first.x, last2.z - first.z) >= 15.0;
    }

    private static boolean onPrepRunMay(BoryaEntity who, ServerLevel world3, Player you, boolean run2Self) {
        Long wasThere = ON_PREP_RUN_IN.get(who.getUUID());
        return run2Self && wasThere != null && world3.getGameTime() - wasThere < 60L
            ? false
            : !Where.underGround(world3, you.blockPosition()) && !Where.underGround(world3, who.blockPosition());
    }

    static void refusal(BoryaEntity who, ServerLevel world3, String whySo) {
        long now2 = world3.getGameTime();
        String was = REFUSAL.get(who.getUUID());
        Long whenName = REFUSAL_IN.get(who.getUUID());
        if (!whySo.equals(was) || whenName == null || now2 - whenName >= 200L) {
            REFUSAL.put(who.getUUID(), whySo);
            REFUSAL_IN.put(who.getUUID(), now2);
            McFriend.LOGGER.info("Боря: перенос к тебе не вышел — {}", whySo);
        }
    }

    public static boolean home2(BoryaEntity who, HomeMemory.Home home) {
        if (who.level() instanceof ServerLevel world3 && !who.onFootAfterDeaths()) {
            Player you = nearest2(world3, who);
            return you != null && !(who.distanceTo(you) <= 120.0)
                ? againCarry(world3, who, you, BlockPos.containing(home.x(), home.lower(), home.z()), "ты далеко, сразу домой")
                : false;
        } else {
            return false;
        }
    }

    public static boolean inWorld(BoryaEntity who, BlockPos near, String whySo) {
        if (!(who.level() instanceof ServerLevel world3)) {
            return false;
        } else {
            if (againCarry(world3, who, null, near, whySo)) {
                return true;
            }

            Heat heat = Heat.of(world3);

            for (int r = 8; r <= 48; r += 8) {
                for (int step2 = 0; step2 < 16; step2++) {
                    double corner2 = step2 * Math.PI / 8.0;
                    int x = near.getX() + (int)Math.round(Math.cos(corner2) * r);
                    int z = near.getZ() + (int)Math.round(Math.sin(corner2) * r);
                    world3.getChunk(x >> 4, z >> 4);
                    BlockPos feet = new BlockPos(x, world3.getHeight(Types.MOTION_BLOCKING_NO_LEAVES, x, z), z);
                    if (Terrain.standable(world3, feet, who.getBbHeight())
                        && world3.getFluidState(feet).isEmpty()
                        && world3.getFluidState(feet.below()).isEmpty()
                        && withoutDangerous(world3, feet, heat)) {
                        who.stop();
                        who.teleportTo(feet.getX() + 0.5, Terrain.footHeight(world3, feet), feet.getZ() + 0.5);
                        who.setDeltaMovement(Vec3.ZERO);
                        who.resetFallDistance();
                        McFriend.LOGGER.info("Боря: {}, {} (в {} бл от места: ближе встать негде)", new Object[]{whySo, feet.toShortString(), r});
                        return true;
                    }
                }
            }

            return false;
        }
    }

    public static boolean up(BoryaEntity who, BlockPos whereTo) {
        return who.level() instanceof ServerLevel world3 && !windowOpens(who)
            ? againCarry(world3, who, nearest2(world3, who), whereTo, "застрял внизу, сам наверх")
            : false;
    }

    public static boolean windowOpens(BoryaEntity who) {
        if (who.getServer() == null) {
            return false;
        }

        for (ServerPlayer p : who.getServer().getPlayerList().getPlayers()) {
            if (p.containerMenu instanceof BoryaWindow window && window.whose() == who) {
                return true;
            }
        }

        return false;
    }

    public static boolean choice2(BoryaEntity who, HomeMemory.Home home) {
        if (who.level() instanceof ServerLevel world3 && home != null && !windowOpens(who)) {
            Player you = nearest2(world3, who);
            if (you != null && saw(you, who.position(), who.getBbHeight())) {
                return false;
            }

            int x = who.getBlockX();
            int z = who.getBlockZ();
            if (Where.underGround(world3, who.blockPosition())) {
                world3.getChunk(x >> 4, z >> 4);
                return againCarry(
                    world3, who, you, new BlockPos(x, world3.getHeight(Types.MOTION_BLOCKING_NO_LEAVES, x, z), z), "застрял под землёй по дороге домой, сам наверх"
                );
            }

            double dx = home.x() - who.getX();
            double dz = home.z() - who.getZ();
            double to = Math.hypot(dx, dz);
            Heat heat = Heat.of(world3);
            if (to < 1.0) {
                return false;
            }

            int maxR = (int) Math.min(64.0, to);
            for (int r = 16; r <= maxR; r += 8) {
                for (double corner2 : new double[]{0.0, 0.35, -0.35, 0.7, -0.7}) {
                    double c = Math.cos(corner2);
                    double s = Math.sin(corner2);
                    int tx = Mth.floor(who.getX() + (dx * c - dz * s) / to * r);
                    int tz = Mth.floor(who.getZ() + (dx * s + dz * c) / to * r);
                    world3.getChunk(tx >> 4, tz >> 4);
                    BlockPos feet = new BlockPos(tx, world3.getHeight(Types.MOTION_BLOCKING_NO_LEAVES, tx, tz), tz);
                    if (Terrain.standable(world3, feet, who.getBbHeight())
                        && world3.getFluidState(feet).isEmpty()
                        && world3.getFluidState(feet.below()).isEmpty()
                        && withoutDangerous(world3, feet, heat)
                        && (you == null || !saw(you, Vec3.atBottomCenterOf(feet), who.getBbHeight()))) {
                        who.stop();
                        who.teleportTo(feet.getX() + 0.5, Terrain.footHeight(world3, feet), feet.getZ() + 0.5);
                        who.setDeltaMovement(Vec3.ZERO);
                        who.resetFallDistance();
                        McFriend.LOGGER.info("Боря: застрял по дороге домой — выбрался в сторону дома на {} бл, {}", r, feet.toShortString());
                        return true;
                    }
                }
            }

            return false;
        } else {
            return false;
        }
    }

    public static boolean onPrepScreenN(Player you, BoryaEntity who) {
        Vec3 feet = who.position();
        double growth = who.getBbHeight();
        return inCone(you, feet.add(0.0, 0.2, 0.0)) || inCone(you, feet.add(0.0, growth / 2.0, 0.0)) || inCone(you, feet.add(0.0, growth - 0.1, 0.0));
    }

    private static boolean inCone(Player you, Vec3 point) {
        Vec3 eye2 = you.getEyePosition();
        Vec3 to = point.subtract(eye2);
        double length = to.length();
        if (length < 0.01) {
            return true;
        } else {
            return you.getViewVector(1.0F).dot(to) / length < Math.cos(Math.toRadians(40.0)) ? false : Sights.sawPoint2(you, eye2, point);
        }
    }

    private static Player nearest2(ServerLevel world3, BoryaEntity who) {
        return world3.getNearestPlayer(who.getX(), who.getY(), who.getZ(), -1.0, who2 -> EntitySelector.NO_SPECTATORS.test(who2) && who2.isAlive());
    }

    private static boolean againCarry(ServerLevel world3, BoryaEntity who, Player you, BlockPos near, String whySo) {
        if (you != null && saw(you, who.position(), who.getBbHeight())) {
            return false;
        }

        for (int dx = -6; dx <= 6; dx += 6) {
            for (int dz = -6; dz <= 6; dz += 6) {
                world3.getChunk(near.offset(dx, 0, dz));
            }
        }

        Heat heat = Heat.of(world3);
        double growth = who.getBbHeight();
        BlockPos whereTo = Spots.near(
            world3,
            Spots.of(world3),
            near,
            0,
            6,
            3,
            3,
            near,
            growth,
            place3 -> withoutDangerous(world3, place3, heat)
                && (you == null || !NOT_ON_PREP_EYE || !saw(you, new Vec3(place3.getX() + 0.5, Terrain.footHeight(world3, place3), place3.getZ() + 0.5), growth))
        );
        if (whereTo == null) {
            return false;
        }

        who.stop();
        who.teleportTo(whereTo.getX() + 0.5, Terrain.footHeight(world3, whereTo), whereTo.getZ() + 0.5);
        who.setDeltaMovement(Vec3.ZERO);
        who.resetFallDistance();
        McFriend.LOGGER.info("Боря: {}, {}", whySo, whereTo.toShortString());
        return true;
    }

    private static BlockPos whereTo(ServerLevel world3, BoryaEntity who, Player you) {
        RandomSource lot = who.getRandom();
        Heat heat = Heat.of(world3);
        double towardBorya = Math.atan2(who.getZ() - you.getZ(), who.getX() - you.getX());

        for (int attempt = 0; attempt < 32; attempt++) {
            double corner2 = towardBorya + (lot.nextDouble() - 0.5) * Math.PI;
            double far = 10.0 + lot.nextDouble() * 6.0;
            int x = Mth.floor(you.getX() + Math.cos(corner2) * far);
            int z = Mth.floor(you.getZ() + Math.sin(corner2) * far);
            if (world3.hasChunkAt(new BlockPos(x, you.getBlockY(), z))) {
                int alongTop = world3.getHeight(Types.MOTION_BLOCKING_NO_LEAVES, x, z);
                if (Math.abs(alongTop - you.getBlockY()) <= 4) {
                    BlockPos feet = Spots.ground(world3, x, z, alongTop, 0, 0, who.getBbHeight());
                    if (feet != null && withoutDangerous(world3, feet, heat) && !saw(you, new Vec3(x + 0.5, Terrain.footHeight(world3, feet), z + 0.5), who.getBbHeight())) {
                        return feet;
                    }
                }
            }
        }

        return null;
    }

    private static BlockPos towardYouDat(ServerLevel world3, BoryaEntity who, Player you) {
        double growth = who.getBbHeight();
        boolean lower = Cramped.underGround(world3, you.blockPosition());
        BlockPos offFrom = Terrain.footing(world3, you.blockPosition(), growth);
        if (!Terrain.standable(world3, offFrom, growth)) {
            return null;
        }

        RandomSource lot = who.getRandom();
        List<Teleport.Place> place2 = new ArrayList<>();
        Heat heat = Heat.of(world3);
        Road.goAround(
            world3,
            offFrom,
            growth,
            THERE_TO_AND_BACK,
            2000,
            false,
            cell -> Math.hypot(cell.getX() + 0.5 - you.getX(), cell.getZ() + 0.5 - you.getZ()) <= 16.0,
            thereTo -> {
                if (!Terrain.climbable(world3, thereTo) && !Terrain.door(world3, thereTo) && withoutDangerous(world3, thereTo, heat)) {
                    place2.add(new Teleport.Place(thereTo, lower ? priceDown(who, you, thereTo, lot) : price(who, you, thereTo, lot)));
                }

                return false;
            }
        );
        place2.sort(Comparator.comparingDouble(Teleport.Place::price).reversed());

        for (Teleport.Place place3 : place2) {
            BlockPos where = place3.where();
            if (!saw(you, new Vec3(where.getX() + 0.5, Terrain.footHeight(world3, where), where.getZ() + 0.5), growth)) {
                return where;
            }
        }

        return null;
    }

    private static double price(BoryaEntity who, Player you, BlockPos where, RandomSource lot) {
        double dx = where.getX() + 0.5 - you.getX();
        double dz = where.getZ() + 0.5 - you.getZ();
        double far = Math.hypot(dx, dz);
        if (far < 10.0) {
            return far;
        }

        boolean own2 = dx * (who.getX() - you.getX()) + dz * (who.getZ() - you.getZ()) > 0.0;
        return (own2 ? 200.0 : 100.0) + lot.nextDouble();
    }

    private static double priceDown(BoryaEntity who, Player you, BlockPos where, RandomSource lot) {
        double dx = where.getX() + 0.5 - you.getX();
        double dz = where.getZ() + 0.5 - you.getZ();
        double far = Math.hypot(dx, dz);
        if (far < 3.0) {
            return far;
        }

        if (far > 7.5) {
            return 50.0 - far;
        }

        boolean own2 = dx * (who.getX() - you.getX()) + dz * (who.getZ() - you.getZ()) > 0.0;
        return (own2 ? 200.0 : 100.0) + lot.nextDouble();
    }

    private static boolean withoutDangerous(ServerLevel world3, BlockPos feet, Heat heat) {
        BlockState there = world3.getBlockState(feet);
        return !Terrain.painStands(world3, feet)
            && !Terrain.byThorns(world3, feet)
            && !there.is(Blocks.COBWEB)
            && heat.body(feet) >= 3;
    }

    private static boolean saw(Player you, Vec3 feet, double growth) {
        return saw(you, feet.add(0.0, 0.2, 0.0)) || saw(you, feet.add(0.0, growth / 2.0, 0.0)) || saw(you, feet.add(0.0, growth - 0.1, 0.0));
    }

    private static boolean saw(Player you, Vec3 point) {
        Vec3 eye2 = you.getEyePosition();
        Vec3 to = point.subtract(eye2);
        double length = to.length();
        if (length < 0.01) {
            return true;
        } else {
            return you.getViewVector(1.0F).dot(to) / length < Math.cos(Math.toRadians(80.0)) ? false : Sights.sawPoint2(you, eye2, point);
        }
    }

    private record WasThere(long whenName, UUID who2, Vec3 where) {
    }

    private record Place(BlockPos where, double price) {
    }
}
