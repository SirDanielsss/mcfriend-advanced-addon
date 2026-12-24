package net.donila.friend.skills;

import net.donila.friend.module.recovery.RecoveryModule;
import net.minecraft.server.level.ServerLevel;

public final class BoryaProgress {
    static final long STEP2 = 6000L;
    private static final boolean WALL = System.getProperty("fabric-api.gametest") != null;
    private static final String[] BEHIND_POINTS = new String[]{
        "и1", "и2", "и3", "и4", "и5", "бой", "шахта", "добыча", BoryaSkills.BED, BoryaSkills.BEAST, BoryaSkills.BAG_II, BoryaSkills.BAG_III, BoryaSkills.BUILD_UNLOCK,
        BoryaSkills.FIRST_AID, BoryaSkills.RETURN_ITEMS, BoryaSkills.TACZ_SINGLE, BoryaSkills.TACZ_RELOAD, BoryaSkills.TACZ_SEQUENCE
    };

    private BoryaProgress() {
    }

    static long need(int points) {
        return 6000L * points * (points + 1) / 2L;
    }

    public static void boryaExists(ServerLevel world3) {
        WorldSkills p = WorldSkills.get();
        if (!WALL && p.livedThrough < 0L) {
            p.livedThrough = 0L;
            p.clockWas = world3.getDayTime();
            p.changed();
        }
    }

    static void tick(ServerLevel world3) {
        WorldSkills p = WorldSkills.get();
        if (p.livedThrough >= 0L) {
            long clock = world3.getDayTime();
            long pastTense = clock - p.clockWas;
            p.clockWas = clock;
            if (pastTense > 0L) {
                p.livedThrough += pastTense;
                p.changed();
            }
        }
    }

    public static void clockShift(ServerLevel world3) {
        WorldSkills p = WorldSkills.get();
        if (p.livedThrough >= 0L) {
            p.clockWas = world3.getDayTime();
            p.changed();
        }
    }

    public static int earned() {
        long livedThrough = WorldSkills.get().livedThrough;
        int points = 0;

        while (livedThrough >= need(points + 1)) {
            points++;
        }

        return points;
    }

    public static float share2() {
        long livedThrough = WorldSkills.get().livedThrough;
        if (livedThrough <= 0L) {
            return 0.0F;
        }

        long was = need(earned());
        return (float)(livedThrough - was) / (float)(need(earned() + 1) - was);
    }

    public static int points() {
        return Math.max(0, earned() - WorldSkills.get().pointsBoryaTake);
    }

    public static boolean existsWhatTake() {
        for (String id : BEHIND_POINTS) {
            if (reachable(id)) {
                return true;
            }
        }

        return false;
    }

    public static boolean existsOnPrepWhatSpend() {
        return points() > 0 && existsWhatTake();
    }

    /** Узел основной ветки, который вообще можно купить за очки Бори. */
    static boolean known(String id) {
        for (String with : BEHIND_POINTS) {
            if (with.equals(id)) {
                return true;
            }
        }

        return false;
    }

    public static boolean reachable(String id) {
        if (BoryaSkills.BAG_III.equals(id) && !BoryaSkills.learned(BoryaSkills.BAG_II)) return false;
        if (BuildingProgress.upgrade(id)) return false;
        if (BoryaSkills.bit(id) != 0 && !RecoveryModule.available(id)) return false;
        if (BoryaSkills.TACZ_SINGLE.equals(id)
            && (!net.donila.friend.task.TaczCombat.available() || FightProgress.levelN() < 1)) return false;
        if (BoryaSkills.TACZ_RELOAD.equals(id)
            && (!net.donila.friend.task.TaczCombat.available() || !BoryaSkills.learned(BoryaSkills.TACZ_SINGLE))) return false;
        if (BoryaSkills.TACZ_SEQUENCE.equals(id)
            && (!net.donila.friend.task.TaczCombat.available() || !BoryaSkills.learned(BoryaSkills.TACZ_RELOAD))) return false;
        if (OpenSkills.opens("borya", id)) {
            return false;
        } else if (id.length() == 2 && id.charAt(0) == 1080 && Character.isDigit(id.charAt(1))) {
            int st = id.charAt(1) - '0';
            return st == 1 || OpenSkills.opens("borya", "и" + (st - 1));
        } else {
            return true;
        }
    }

    public static synchronized boolean take2(String id) {
        if (points() > 0 && reachable(id)) {
            WorldSkills p = WorldSkills.get();
            p.pointsBoryaTake++;
            OpenSkills.opens2("borya", id);
            p.changed();
            return true;
        } else {
            return false;
        }
    }

    public static synchronized int newPoints() {
        WorldSkills p = WorldSkills.get();
        int earned = earned();
        if (earned <= p.pointsBoryaShow) {
            return 0;
        }

        p.pointsBoryaShow = earned;
        p.changed();
        return earned;
    }
}
