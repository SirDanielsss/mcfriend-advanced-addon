/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.task;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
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
import net.donila.friend.task.Follow;
import net.donila.friend.task.NothingToDo;
import net.donila.friend.task.Sights;
import net.donila.friend.task.Sleep;
import net.donila.friend.task.Spots;
import net.donila.friend.task.Task;
import net.donila.friend.task.Road;
import net.donila.friend.task.Cramped;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.predicate.entity.EntityPredicates;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.Vec3i;
import java.util.Random;
import net.minecraft.world.BlockView;
import net.minecraft.world.Heightmap;
import net.minecraft.world.World;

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
    private static final Map<UUID, String> REFUSAL = new ConcurrentHashMap<UUID, String>();
    private static final Map<UUID, Long> REFUSAL_IN = new ConcurrentHashMap<UUID, Long>();
    static final long REFUSAL_TIME_N_IN = 200L;
    private static final Map<UUID, ArrayDeque<WasThere>> YOU_WAS = new ConcurrentHashMap<UUID, ArrayDeque<WasThere>>();
    private static final Map<UUID, Long> ON_PREP_RUN_IN = new ConcurrentHashMap<UUID, Long>();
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
        return !ON_PREP_RUN_ONLY_NEARBY || who.switched("ходить за мной") || Appearance.firstBottom(who.getEntityWorld()) || who.mine().self().trainingNights(who);
    }

    private Teleport() {
    }

    public static void tick(BoryaEntity who) {
        BlockPos whereTo;
        boolean onPrepRun;
        Follow track;
        ServerWorld world3;
        block21: {
            block20: {
                World world;
                if (who.age % 20 != 0 || !((world = who.getEntityWorld()) instanceof ServerWorld)) break block20;
                world3 = (ServerWorld)world;
                if (!who.ordered() && !who.isSleeping() && !who.bed().carry2() && !Teleport.windowOpens(who)) break block21;
            }
            return;
        }
        if (Sleep.nights(world3)) {
            who.bed().check(who);
        }
        if (Sleep.timeToSleep(who)) {
            return;
        }
        Task task2 = who.tasks().current();
        PlayerEntity you = world3.getClosestPlayer(who.getX(), who.getY(), who.getZ(), -1.0, who2 -> EntityPredicates.EXCEPT_SPECTATOR.test(who2) && who2.isAlive());
        boolean notWillReach = task2 instanceof Follow && (track = (Follow)task2).notWillReach(who);
        boolean run2 = you != null && Teleport.youRun(who, world3, you);
        boolean bl = onPrepRun = run2 && !notWillReach && Teleport.holdNearby(who) && (double)who.distanceTo((Entity)you) > 20.0 && (double)who.distanceTo((Entity)you) <= 60.0 && Teleport.onPrepRunMay(who, world3, you, task2 instanceof Follow);
        if (you == null || (double)who.distanceTo((Entity)you) <= 60.0 && !notWillReach && !onPrepRun) {
            return;
        }
        if (task2 != null && !(task2 instanceof NothingToDo) && !(task2 instanceof Follow)) {
            Teleport.refusal(who, world3, "занят делом «" + task2.name() + "»");
            return;
        }
        if (who.byHome()) {
            Teleport.refusal(who, world3, "живёт у дома без тебя");
            return;
        }
        if (who.ownMine().inTrip()) {
            Teleport.refusal(who, world3, "в походе в свою шахту");
            return;
        }
        if (who.mine().cannotBehindByYou()) {
            Teleport.refusal(who, world3, "ты в шахте, ему туда нельзя — ждёт, пока выйдешь");
            return;
        }
        if (who.onFootAfterDeaths()) {
            if (notWillReach && !who.existsPickaxe() && Where.underGround(world3, who.getBlockPos())) {
                int x = who.getBlockPos().getX();
                int z = who.getBlockPos().getZ();
                world3.getChunk(x >> 4, z >> 4);
                BlockPos above = new BlockPos(x, world3.getTopY(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, x, z), z);
                if (Teleport.up(who, above)) {
                    who.tasks().interrupted(who, "наверх после твоей смерти");
                    McFriend.LOGGER.info("Боря: после твоей смерти под землёй дороги нет, кирки нет — наверх над собой, дальше пешком");
                    return;
                }
                Teleport.refusal(who, world3, "после смерти под землёй без кирки — наверху над ним места не нашлось");
                return;
            }
            Teleport.refusal(who, world3, "после твоей смерти — пешком, пока не ближе 60");
            return;
        }
        if (who.weather().inSheltered()) {
            Teleport.refusal(who, world3, "в укрытии от дождя");
            return;
        }
        if (!who.wasNearby() && !who.mine().mayJump(who)) {
            Teleport.refusal(who, world3, "рядом с тобой не был — сперва дойдёт сам");
            return;
        }
        if (Teleport.saw(you, who.getPos(), who.getHeight())) {
            Teleport.refusal(who, world3, "ты смотришь в его сторону");
            return;
        }
        boolean youUnderGround = Cramped.underGround((World)world3, you.getBlockPos());
        if (youUnderGround && !OpenSkills.mine()) {
            Teleport.refusal(who, world3, "ты под землёй, а навыка «Шахта» нет");
            return;
        }
        BlockPos blockPos = whereTo = notWillReach ? Teleport.towardYouDat(world3, who, you) : Teleport.whereTo(world3, who, you);
        if (whereTo == null && !notWillReach && youUnderGround) {
            whereTo = Teleport.towardYouDat(world3, who, you);
        }
        if (whereTo == null) {
            Teleport.refusal(who, world3, "места рядом с тобой, где ты не видишь, не нашлось");
            return;
        }
        double was = who.distanceTo((Entity)you);
        who.tasks().interrupted(who, "телепорт к тебе");
        who.stop();
        who.requestTeleport((double)whereTo.getX() + 0.5, Terrain.footHeight((BlockView)world3, whereTo), (double)whereTo.getZ() + 0.5);
        who.setVelocity(Vec3d.ZERO);
        who.fallDistance = 0.0f;
        if (onPrepRun) {
            ON_PREP_RUN_IN.put(who.getUuid(), world3.getTime());
        }
        McFriend.LOGGER.info("Боря: {} — был в {} бл, стал в {} бл, {}", new Object[]{notWillReach ? "дороги нет, телепорт к тебе" : (onPrepRun ? "ты бежишь, телепорт к тебе" : "телепорт к тебе"), String.format("%.0f", was), String.format("%.1f", Float.valueOf(who.distanceTo((Entity)you))), whereTo.toShortString()});
    }

    public static boolean alongNearest(BoryaEntity who, PlayerEntity you) {
        ServerWorld world3;
        block7: {
            block6: {
                World world = who.getEntityWorld();
                if (!(world instanceof ServerWorld)) break block6;
                world3 = (ServerWorld)world;
                if (you != null && you.getEntityWorld() == world3 && !Teleport.saw(you, who.getPos(), who.getHeight()) && !who.mine().cannotBehindByYou() && !who.onFootAfterDeaths() && !Teleport.windowOpens(who)) break block7;
            }
            return false;
        }
        BlockPos whereTo = Teleport.whereTo(world3, who, you);
        if (whereTo == null && Cramped.underGround((World)world3, you.getBlockPos())) {
            if (!OpenSkills.mine()) {
                Teleport.refusal(who, world3, "поближе: ты под землёй, а навыка «Шахта» нет");
                return false;
            }
            whereTo = Teleport.towardYouDat(world3, who, you);
        }
        if (whereTo == null) {
            Teleport.refusal(who, world3, "поближе: места рядом с тобой, где ты не видишь, не нашлось");
            return false;
        }
        double was = who.distanceTo((Entity)you);
        who.stop();
        who.requestTeleport((double)whereTo.getX() + 0.5, Terrain.footHeight((BlockView)world3, whereTo), (double)whereTo.getZ() + 0.5);
        who.setVelocity(Vec3d.ZERO);
        who.fallDistance = 0.0f;
        McFriend.LOGGER.info("Боря: поближе к тебе по делу — был в {} бл, стал в {} бл, {}", new Object[]{String.format("%.0f", was), String.format("%.1f", Float.valueOf(who.distanceTo((Entity)you))), whereTo.toShortString()});
        return true;
    }

    public static boolean behindBackN(BoryaEntity who, PlayerEntity you, double radius) {
        ServerWorld world3;
        block6: {
            block5: {
                World world = who.getEntityWorld();
                if (!(world instanceof ServerWorld)) break block5;
                world3 = (ServerWorld)world;
                if (you != null && !Teleport.saw(you, who.getPos(), who.getHeight()) && !who.onFootAfterDeaths() && !Teleport.windowOpens(who)) break block6;
            }
            return false;
        }
        double growth = who.getHeight();
        BlockPos offFrom = Terrain.footing((BlockView)world3, you.getBlockPos(), growth);
        if (!Terrain.standable((BlockView)world3, offFrom, growth)) {
            return false;
        }
        Vec3d gaze = you.getRotationVec(1.0f);
        double aheadX = gaze.x;
        double aheadZ = gaze.z;
        double length = Math.hypot(aheadX, aheadZ);
        Random lot = who.getEntityWorld().random;
        ArrayList<Place> place2 = new ArrayList<Place>();
        Heat heat = Heat.of((BlockView)world3);
        Road.goAround((World)world3, offFrom, growth, THERE_TO_AND_BACK, 300, false, cell -> Math.hypot((double)cell.getX() + 0.5 - you.getX(), (double)cell.getZ() + 0.5 - you.getZ()) <= radius, thereTo -> {
            double dz;
            double dx = (double)thereTo.getX() + 0.5 - you.getX();
            double far = Math.hypot(dx, dz = (double)thereTo.getZ() + 0.5 - you.getZ());
            if (far >= 1.5 && !Terrain.climbable((BlockView)world3, thereTo) && !Terrain.door((BlockView)world3, thereTo) && Teleport.withoutDangerous(world3, thereTo, heat)) {
                double behindUs = length < 0.01 ? 0.0 : -(aheadX * dx + aheadZ * dz) / (length * far);
                place2.add(new Place((BlockPos)thereTo, behindUs + lot.nextDouble() * 0.1));
            }
            return false;
        });
        place2.sort(Comparator.comparingDouble(Place::price).reversed());
        for (Place place3 : place2) {
            BlockPos where = place3.where();
            if (Teleport.saw(you, new Vec3d((double)where.getX() + 0.5, Terrain.footHeight((BlockView)world3, where), (double)where.getZ() + 0.5), growth)) continue;
            double was = who.distanceTo((Entity)you);
            who.stop();
            who.requestTeleport((double)where.getX() + 0.5, Terrain.footHeight((BlockView)world3, where), (double)where.getZ() + 0.5);
            who.setVelocity(Vec3d.ZERO);
            who.fallDistance = 0.0f;
            McFriend.LOGGER.info("Боря: к тебе за спину — был в {} бл, стал в {} бл, {}", new Object[]{String.format("%.0f", was), String.format("%.1f", Float.valueOf(who.distanceTo((Entity)you))), where.toShortString()});
            return true;
        }
        return false;
    }

    public static boolean towardYouDatNoRoad(BoryaEntity who, PlayerEntity you, String whySo) {
        ServerWorld world3;
        block8: {
            block7: {
                World world = who.getEntityWorld();
                if (!(world instanceof ServerWorld)) break block7;
                world3 = (ServerWorld)world;
                if (you != null && you.getEntityWorld() == world3 && !Teleport.windowOpens(who)) break block8;
            }
            return false;
        }
        if (who.onFootAfterDeaths()) {
            Teleport.refusal(who, world3, whySo + ": после твоей смерти — пешком");
            return false;
        }
        if (Teleport.saw(you, who.getPos(), who.getHeight())) {
            Teleport.refusal(who, world3, whySo + ": ты смотришь в его сторону");
            return false;
        }
        if (Cramped.underGround((World)world3, you.getBlockPos()) && !OpenSkills.mine()) {
            Teleport.refusal(who, world3, whySo + ": ты под землёй, а навыка «Шахта» нет");
            return false;
        }
        BlockPos whereTo = Teleport.towardYouDat(world3, who, you);
        if (whereTo == null) {
            Teleport.refusal(who, world3, whySo + ": места рядом с тобой, где ты не видишь, не нашлось");
            return false;
        }
        double was = who.distanceTo((Entity)you);
        who.stop();
        who.requestTeleport((double)whereTo.getX() + 0.5, Terrain.footHeight((BlockView)world3, whereTo), (double)whereTo.getZ() + 0.5);
        who.setVelocity(Vec3d.ZERO);
        who.fallDistance = 0.0f;
        McFriend.LOGGER.info("Боря: {} — дороги нет, перенёсся к тебе: был в {} бл, стал в {} бл, {}", new Object[]{whySo, String.format("%.0f", was), String.format("%.1f", Float.valueOf(who.distanceTo((Entity)you))), whereTo.toShortString()});
        return true;
    }

    private static boolean youRun(BoryaEntity who, ServerWorld world3, PlayerEntity you) {
        long now2 = world3.getTime();
        ArrayDeque<WasThere> was = YOU_WAS.computeIfAbsent(who.getUuid(), who2 -> new ArrayDeque<WasThere>());
        if (!(was.isEmpty() || ((WasThere)was.peekLast()).who2().equals(you.getUuid()) && now2 - ((WasThere)was.peekLast()).whenName() <= 25L)) {
            was.clear();
        }
        was.addLast(new WasThere(now2, you.getUuid(), you.getPos()));
        while (was.size() > 4) {
            was.removeFirst();
        }
        if (was.size() < 4) {
            return false;
        }
        Vec3d pastTense = null;
        for (WasThere point : was) {
            double step2;
            if (pastTense != null && ((step2 = Math.hypot(point.where().x - pastTense.x, point.where().z - pastTense.z)) < 4.0 || step2 > 12.0)) {
                return false;
            }
            pastTense = point.where();
        }
        Vec3d first = ((WasThere)was.peekFirst()).where();
        Vec3d last2 = ((WasThere)was.peekLast()).where();
        return Math.hypot(last2.x - first.x, last2.z - first.z) >= 15.0;
    }

    private static boolean onPrepRunMay(BoryaEntity who, ServerWorld world3, PlayerEntity you, boolean run2Self) {
        Long wasThere = ON_PREP_RUN_IN.get(who.getUuid());
        if (run2Self && wasThere != null && world3.getTime() - wasThere < 60L) {
            return false;
        }
        return !Where.underGround(world3, you.getBlockPos()) && !Where.underGround(world3, who.getBlockPos());
    }

    static void refusal(BoryaEntity who, ServerWorld world3, String whySo) {
        long now2 = world3.getTime();
        String was = REFUSAL.get(who.getUuid());
        Long whenName = REFUSAL_IN.get(who.getUuid());
        if (whySo.equals(was) && whenName != null && now2 - whenName < 200L) {
            return;
        }
        REFUSAL.put(who.getUuid(), whySo);
        REFUSAL_IN.put(who.getUuid(), now2);
        McFriend.LOGGER.info("Боря: перенос к тебе не вышел — {}", whySo);
    }

    public static boolean home2(BoryaEntity who, HomeMemory.Home home) {
        ServerWorld world3;
        block5: {
            block4: {
                World world = who.getEntityWorld();
                if (!(world instanceof ServerWorld)) break block4;
                world3 = (ServerWorld)world;
                if (!who.onFootAfterDeaths()) break block5;
            }
            return false;
        }
        PlayerEntity you = Teleport.nearest2(world3, who);
        if (you == null || (double)who.distanceTo((Entity)you) <= 120.0) {
            return false;
        }
        return Teleport.againCarry(world3, who, you, new BlockPos((double)home.x(), (double)home.lower(), (double)home.z()), "ты далеко, сразу домой");
    }

    public static boolean inWorld(BoryaEntity who, BlockPos near, String whySo) {
        World world = who.getEntityWorld();
        if (!(world instanceof ServerWorld)) {
            return false;
        }
        ServerWorld world3 = (ServerWorld)world;
        if (Teleport.againCarry(world3, who, null, near, whySo)) {
            return true;
        }
        Heat heat = Heat.of((BlockView)world3);
        for (int r = 8; r <= 48; r += 8) {
            for (int step2 = 0; step2 < 16; ++step2) {
                double corner2 = (double)step2 * Math.PI / 8.0;
                int x = near.getX() + (int)Math.round(Math.cos(corner2) * (double)r);
                int z = near.getZ() + (int)Math.round(Math.sin(corner2) * (double)r);
                world3.getChunk(x >> 4, z >> 4);
                BlockPos feet = new BlockPos(x, world3.getTopY(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, x, z), z);
                if (!Terrain.standable((BlockView)world3, feet, who.getHeight()) || !world3.getFluidState(feet).isEmpty() || !world3.getFluidState(feet.down()).isEmpty() || !Teleport.withoutDangerous(world3, feet, heat)) continue;
                who.stop();
                who.requestTeleport((double)feet.getX() + 0.5, Terrain.footHeight((BlockView)world3, feet), (double)feet.getZ() + 0.5);
                who.setVelocity(Vec3d.ZERO);
                who.fallDistance = 0.0f;
                McFriend.LOGGER.info("Боря: {}, {} (в {} бл от места: ближе встать негде)", new Object[]{whySo, feet.toShortString(), r});
                return true;
            }
        }
        return false;
    }

    public static boolean up(BoryaEntity who, BlockPos whereTo) {
        ServerWorld world3;
        block3: {
            block2: {
                World world = who.getEntityWorld();
                if (!(world instanceof ServerWorld)) break block2;
                world3 = (ServerWorld)world;
                if (!Teleport.windowOpens(who)) break block3;
            }
            return false;
        }
        return Teleport.againCarry(world3, who, Teleport.nearest2(world3, who), whereTo, "застрял внизу, сам наверх");
    }

    public static boolean windowOpens(BoryaEntity who) {
        if (who.getServer() == null) {
            return false;
        }
        for (ServerPlayerEntity p : who.getServer().getPlayerManager().getPlayerList()) {
            BoryaWindow window;
            ScreenHandler screenHandler = p.currentScreenHandler;
            if (!(screenHandler instanceof BoryaWindow) || (window = (BoryaWindow)screenHandler).whose() != who) continue;
            return true;
        }
        return false;
    }

    public static boolean choice2(BoryaEntity who, HomeMemory.Home home) {
        ServerWorld world3;
        block9: {
            block8: {
                World world = who.getEntityWorld();
                if (!(world instanceof ServerWorld)) break block8;
                world3 = (ServerWorld)world;
                if (home != null && !Teleport.windowOpens(who)) break block9;
            }
            return false;
        }
        PlayerEntity you = Teleport.nearest2(world3, who);
        if (you != null && Teleport.saw(you, who.getPos(), who.getHeight())) {
            return false;
        }
        int x = who.getBlockPos().getX();
        int z = who.getBlockPos().getZ();
        if (Where.underGround(world3, who.getBlockPos())) {
            world3.getChunk(x >> 4, z >> 4);
            return Teleport.againCarry(world3, who, you, new BlockPos(x, world3.getTopY(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, x, z), z), "застрял под землёй по дороге домой, сам наверх");
        }
        double dx = home.x() - who.getX();
        double dz = home.z() - who.getZ();
        double to = Math.hypot(dx, dz);
        Heat heat = Heat.of((BlockView)world3);
        if (to < 1.0) {
            return false;
        }
        int r = 16;
        while ((double)r <= Math.min(64.0, to)) {
            for (double corner2 : new double[]{0.0, 0.35, -0.35, 0.7, -0.7}) {
                double c = Math.cos(corner2);
                double s = Math.sin(corner2);
                int tx = MathHelper.floor((double)(who.getX() + (dx * c - dz * s) / to * (double)r));
                int tz = MathHelper.floor((double)(who.getZ() + (dx * s + dz * c) / to * (double)r));
                world3.getChunk(tx >> 4, tz >> 4);
                BlockPos feet = new BlockPos(tx, world3.getTopY(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, tx, tz), tz);
                if (!Terrain.standable((BlockView)world3, feet, who.getHeight()) || !world3.getFluidState(feet).isEmpty() || !world3.getFluidState(feet.down()).isEmpty() || !Teleport.withoutDangerous(world3, feet, heat) || you != null && Teleport.saw(you, Vec3d.ofBottomCenter((Vec3i)feet), who.getHeight())) continue;
                who.stop();
                who.requestTeleport((double)feet.getX() + 0.5, Terrain.footHeight((BlockView)world3, feet), (double)feet.getZ() + 0.5);
                who.setVelocity(Vec3d.ZERO);
                who.fallDistance = 0.0f;
                McFriend.LOGGER.info("Боря: застрял по дороге домой — выбрался в сторону дома на {} бл, {}", r, feet.toShortString());
                return true;
            }
            r += 8;
        }
        return false;
    }

    public static boolean onPrepScreenN(PlayerEntity you, BoryaEntity who) {
        Vec3d feet = who.getPos();
        double growth = who.getHeight();
        return Teleport.inCone(you, feet.add(0.0, 0.2, 0.0)) || Teleport.inCone(you, feet.add(0.0, growth / 2.0, 0.0)) || Teleport.inCone(you, feet.add(0.0, growth - 0.1, 0.0));
    }

    private static boolean inCone(PlayerEntity you, Vec3d point) {
        Vec3d eye2 = new Vec3d(you.getX(), you.getEyeY(), you.getZ());
        Vec3d to = point.subtract(eye2);
        double length = to.length();
        if (length < 0.01) {
            return true;
        }
        if (you.getRotationVec(1.0f).dotProduct(to) / length < Math.cos(Math.toRadians(40.0))) {
            return false;
        }
        return Sights.sawPoint2((Entity)you, eye2, point);
    }

    private static PlayerEntity nearest2(ServerWorld world3, BoryaEntity who) {
        return world3.getClosestPlayer(who.getX(), who.getY(), who.getZ(), -1.0, who2 -> EntityPredicates.EXCEPT_SPECTATOR.test(who2) && who2.isAlive());
    }

    private static boolean againCarry(ServerWorld world3, BoryaEntity who, PlayerEntity you, BlockPos near, String whySo) {
        if (you != null && Teleport.saw(you, who.getPos(), who.getHeight())) {
            return false;
        }
        for (int dx = -6; dx <= 6; dx += 6) {
            for (int dz = -6; dz <= 6; dz += 6) {
                world3.getChunk(near.add(dx, 0, dz));
            }
        }
        Heat heat = Heat.of((BlockView)world3);
        double growth = who.getHeight();
        BlockPos whereTo = Spots.near((BlockView)world3, Spots.of((World)world3), near, 0, 6, 3, 3, near, growth, place3 -> Teleport.withoutDangerous(world3, place3, heat) && (you == null || !NOT_ON_PREP_EYE || !Teleport.saw(you, new Vec3d((double)place3.getX() + 0.5, Terrain.footHeight((BlockView)world3, place3), (double)place3.getZ() + 0.5), growth)));
        if (whereTo == null) {
            return false;
        }
        who.stop();
        who.requestTeleport((double)whereTo.getX() + 0.5, Terrain.footHeight((BlockView)world3, whereTo), (double)whereTo.getZ() + 0.5);
        who.setVelocity(Vec3d.ZERO);
        who.fallDistance = 0.0f;
        McFriend.LOGGER.info("Боря: {}, {}", whySo, whereTo.toShortString());
        return true;
    }

    private static BlockPos whereTo(ServerWorld world3, BoryaEntity who, PlayerEntity you) {
        Random lot = who.getEntityWorld().random;
        Heat heat = Heat.of((BlockView)world3);
        double towardBorya = Math.atan2(who.getZ() - you.getZ(), who.getX() - you.getX());
        for (int attempt = 0; attempt < 32; ++attempt) {
            BlockPos feet;
            int alongTop;
            double corner2 = towardBorya + (lot.nextDouble() - 0.5) * Math.PI;
            double far = 10.0 + lot.nextDouble() * 6.0;
            int x = MathHelper.floor((double)(you.getX() + Math.cos(corner2) * far));
            int z = MathHelper.floor((double)(you.getZ() + Math.sin(corner2) * far));
            if (!world3.isChunkLoaded(new BlockPos(x, you.getBlockPos().getY(), z)) || Math.abs((alongTop = world3.getTopY(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, x, z)) - you.getBlockPos().getY()) > 4 || (feet = Spots.ground((BlockView)world3, x, z, alongTop, 0, 0, who.getHeight())) == null || !Teleport.withoutDangerous(world3, feet, heat) || Teleport.saw(you, new Vec3d((double)x + 0.5, Terrain.footHeight((BlockView)world3, feet), (double)z + 0.5), who.getHeight())) continue;
            return feet;
        }
        return null;
    }

    private static BlockPos towardYouDat(ServerWorld world3, BoryaEntity who, PlayerEntity you) {
        double growth = who.getHeight();
        boolean lower = Cramped.underGround((World)world3, you.getBlockPos());
        BlockPos offFrom = Terrain.footing((BlockView)world3, you.getBlockPos(), growth);
        if (!Terrain.standable((BlockView)world3, offFrom, growth)) {
            return null;
        }
        Random lot = who.getEntityWorld().random;
        ArrayList<Place> place2 = new ArrayList<Place>();
        Heat heat = Heat.of((BlockView)world3);
        Road.goAround((World)world3, offFrom, growth, THERE_TO_AND_BACK, 2000, false, cell -> Math.hypot((double)cell.getX() + 0.5 - you.getX(), (double)cell.getZ() + 0.5 - you.getZ()) <= 16.0, thereTo -> {
            if (!Terrain.climbable((BlockView)world3, thereTo) && !Terrain.door((BlockView)world3, thereTo) && Teleport.withoutDangerous(world3, thereTo, heat)) {
                place2.add(new Place((BlockPos)thereTo, lower ? Teleport.priceDown(who, you, thereTo, lot) : Teleport.price(who, you, thereTo, lot)));
            }
            return false;
        });
        place2.sort(Comparator.comparingDouble(Place::price).reversed());
        for (Place place3 : place2) {
            BlockPos where = place3.where();
            if (Teleport.saw(you, new Vec3d((double)where.getX() + 0.5, Terrain.footHeight((BlockView)world3, where), (double)where.getZ() + 0.5), growth)) continue;
            return where;
        }
        return null;
    }

    private static double price(BoryaEntity who, PlayerEntity you, BlockPos where, Random lot) {
        double dz;
        double dx = (double)where.getX() + 0.5 - you.getX();
        double far = Math.hypot(dx, dz = (double)where.getZ() + 0.5 - you.getZ());
        if (far < 10.0) {
            return far;
        }
        boolean own2 = dx * (who.getX() - you.getX()) + dz * (who.getZ() - you.getZ()) > 0.0;
        return (own2 ? 200.0 : 100.0) + lot.nextDouble();
    }

    private static double priceDown(BoryaEntity who, PlayerEntity you, BlockPos where, Random lot) {
        double dz;
        double dx = (double)where.getX() + 0.5 - you.getX();
        double far = Math.hypot(dx, dz = (double)where.getZ() + 0.5 - you.getZ());
        if (far < 3.0) {
            return far;
        }
        if (far > 7.5) {
            return 50.0 - far;
        }
        boolean own2 = dx * (who.getX() - you.getX()) + dz * (who.getZ() - you.getZ()) > 0.0;
        return (own2 ? 200.0 : 100.0) + lot.nextDouble();
    }

    private static boolean withoutDangerous(ServerWorld world3, BlockPos feet, Heat heat) {
        BlockState there = world3.getBlockState(feet);
        return !Terrain.painStands((BlockView)world3, feet) && !Terrain.byThorns((BlockView)world3, feet) && !there.isOf(Blocks.COBWEB) && heat.body(feet) >= 3;
    }

    private static boolean saw(PlayerEntity you, Vec3d feet, double growth) {
        return Teleport.saw(you, feet.add(0.0, 0.2, 0.0)) || Teleport.saw(you, feet.add(0.0, growth / 2.0, 0.0)) || Teleport.saw(you, feet.add(0.0, growth - 0.1, 0.0));
    }

    private static boolean saw(PlayerEntity you, Vec3d point) {
        Vec3d eye2 = new Vec3d(you.getX(), you.getEyeY(), you.getZ());
        Vec3d to = point.subtract(eye2);
        double length = to.length();
        if (length < 0.01) {
            return true;
        }
        if (you.getRotationVec(1.0f).dotProduct(to) / length < Math.cos(Math.toRadians(80.0))) {
            return false;
        }
        return Sights.sawPoint2((Entity)you, eye2, point);
    }

    private record Place(BlockPos where, double price) {
    }

    private record WasThere(long whenName, UUID who2, Vec3d where) {
    }
}

