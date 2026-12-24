/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.skills;

import net.donila.friend.skills.OpenSkills;
import net.donila.friend.skills.WorldSkills;
import net.minecraft.server.world.ServerWorld;

public final class BoryaProgress {
    static final long STEP2 = 6000L;
    private static final boolean WALL = System.getProperty("fabric-api.gametest") != null;
    private static final String[] BEHIND_POINTS = new String[]{"и1", "и2", "и3", "и4", "и5", "бой", "шахта", "добыча", BoryaSkills.BED, BoryaSkills.BEAST, BoryaSkills.BAG_II, BoryaSkills.BAG_III, BoryaSkills.BUILD_UNLOCK};

    private BoryaProgress() {
    }

    static long need(int points) {
        return 6000L * (long)points * (long)(points + 1) / 2L;
    }

    public static void boryaExists(ServerWorld world3) {
        WorldSkills p = WorldSkills.get();
        if (WALL || p.livedThrough >= 0L) {
            return;
        }
        p.livedThrough = 0L;
        p.clockWas = world3.getTimeOfDay();
        p.changed();
    }

    static void tick(ServerWorld world3) {
        WorldSkills p = WorldSkills.get();
        if (p.livedThrough < 0L) {
            return;
        }
        long clock = world3.getTimeOfDay();
        long pastTense = clock - p.clockWas;
        p.clockWas = clock;
        if (pastTense > 0L) {
            p.livedThrough += pastTense;
            p.changed();
        }
    }

    public static void clockShift(ServerWorld world3) {
        WorldSkills p = WorldSkills.get();
        if (p.livedThrough >= 0L) {
            p.clockWas = world3.getTimeOfDay();
            p.changed();
        }
    }

    public static int earned() {
        long livedThrough = WorldSkills.get().livedThrough;
        int points = 0;
        while (livedThrough >= BoryaProgress.need(points + 1)) {
            ++points;
        }
        return points;
    }

    public static float share2() {
        long livedThrough = WorldSkills.get().livedThrough;
        if (livedThrough <= 0L) {
            return 0.0f;
        }
        long was = BoryaProgress.need(BoryaProgress.earned());
        return (float)(livedThrough - was) / (float)(BoryaProgress.need(BoryaProgress.earned() + 1) - was);
    }

    public static int points() {
        return Math.max(0, BoryaProgress.earned() - WorldSkills.get().pointsBoryaTake);
    }

    public static boolean existsWhatTake() {
        for (String id : BEHIND_POINTS) {
            if (!BoryaProgress.reachable(id)) continue;
            return true;
        }
        return false;
    }

    public static boolean existsOnPrepWhatSpend() {
        return BoryaProgress.points() > 0 && BoryaProgress.existsWhatTake();
    }

    public static boolean reachable(String id) {
        if (BoryaSkills.BAG_III.equals(id) && !BoryaSkills.learned(BoryaSkills.BAG_II)) return false;
        if (BuildingProgress.upgrade(id)) return false;
        if (OpenSkills.opens("borya", id)) {
            return false;
        }
        if (id.length() == 2 && id.charAt(0) == 'и' && Character.isDigit(id.charAt(1))) {
            int st = id.charAt(1) - 48;
            return st == 1 || OpenSkills.opens("borya", "и" + (st - 1));
        }
        return true;
    }

    public static synchronized boolean take2(String id) {
        if (BoryaProgress.points() <= 0 || !BoryaProgress.reachable(id)) {
            return false;
        }
        WorldSkills p = WorldSkills.get();
        ++p.pointsBoryaTake;
        OpenSkills.opens2("borya", id);
        p.changed();
        return true;
    }

    public static synchronized int newPoints() {
        WorldSkills p = WorldSkills.get();
        int earned = BoryaProgress.earned();
        if (earned <= p.pointsBoryaShow) {
            return 0;
        }
        p.pointsBoryaShow = earned;
        p.changed();
        return earned;
    }
}

