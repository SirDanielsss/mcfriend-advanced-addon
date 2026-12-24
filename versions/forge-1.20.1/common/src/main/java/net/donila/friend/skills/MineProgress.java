package net.donila.friend.skills;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

public final class MineProgress {
    public static final int[] NEED = new int[]{1, 2, 4, 7};
    private static final int[] PRICE = new int[]{30, 40, 54, 72, 96, 128, 170, 226, 300};
    public static final int LAST = PRICE.length + 1;
    public static final String PICKAXE = "к1";
    public static final String STONE = "к2";
    public static final long FIRST_WAIT_MS = 30000L;
    public static final long FIRST_WITHOUT_WINDOW_MS = 120000L;

    private MineProgress() {
    }

    public static int points() {
        return Math.max(0, WorldSkills.get().pointsMine);
    }

    public static int levelN() {
        return Math.max(0, WorldSkills.get().levelNMine);
    }

    public static int experience() {
        return Math.max(0, WorldSkills.get().experienceMine);
    }

    public static int needExperience() {
        int by = levelN();
        return by >= LAST ? 0 : PRICE[Math.max(0, by - 1)];
    }

    public static float share2() {
        int need = needExperience();
        return need <= 0 ? 1.0F : Math.min(1.0F, (float)experience() / need);
    }

    public static boolean take(String id) {
        return OpenSkills.opens("mine", id);
    }

    public static boolean existsOnPrepWhatSpend() {
        return points() > 0 && OpenSkills.mine();
    }

    public static boolean soon(String id) {
        return "находки".equals(id);
    }

    public static synchronized boolean take2(String id) {
        WorldSkills n2 = WorldSkills.get();
        if (!"к1".equals(id) && !soon(id) && n2.pointsMine > 0 && !take(id)) {
            n2.pointsMine--;
            OpenSkills.opens2("mine", id);
            n2.changed();
            return true;
        } else {
            return false;
        }
    }

    public static synchronized int addExperience(int howMany) {
        WorldSkills n2 = WorldSkills.get();
        if (n2.levelNMine < LAST && howMany > 0) {
            int wasThere = n2.levelNMine;
            n2.experienceMine += howMany;
            lifts(n2);
            n2.changed();
            return n2.levelNMine > wasThere ? n2.levelNMine : 0;
        } else {
            return 0;
        }
    }

    private static void lifts(WorldSkills n2) {
        while (n2.levelNMine >= 1 && n2.levelNMine < LAST && n2.experienceMine >= PRICE[n2.levelNMine - 1]) {
            n2.experienceMine = n2.experienceMine - PRICE[n2.levelNMine - 1];
            n2.levelNMine++;
            n2.pointsMine++;
        }

        if (n2.levelNMine >= LAST) {
            n2.experienceMine = 0;
        }
    }

    public static synchronized void plusLevelN() {
        WorldSkills n2 = WorldSkills.get();
        if (n2.levelNMine < LAST) {
            if (n2.levelNMine == 0) {
                n2.levelNMine = 1;
                OpenSkills.opens2("mine", "к1");
            } else {
                n2.levelNMine++;
                n2.pointsMine++;
            }

            lifts(n2);
            n2.changed();
        }
    }

    public static synchronized void reset() {
        WorldSkills n2 = WorldSkills.get();
        OpenSkills.closesBranch("mine");
        n2.pointsMine = 0;
        n2.levelNMine = 0;
        n2.experienceMine = 0;
        n2.wallMineShow = null;
        n2.nodeMineShow = null;
        n2.tierMineShow = null;
        n2.pickaxeMineShow = false;
        n2.inPlaceInMine = 0L;
        n2.oreLearns = List.of();
        n2.firstCoal = false;
        n2.firstIron = false;
        n2.firstLapis = false;
        n2.firstOre = List.of();
        n2.changed();
    }

    public static int tier() {
        List<Integer> with = showWall();
        int higher = 0;
        if (with != null) {
            for (int after : with) {
                higher = Math.max(higher, after);
            }
        }

        return Math.min(5, 1 + higher);
    }

    public static int shownTier() {
        Integer p = WorldSkills.get().tierMineShow;
        return p == null ? 1 : p;
    }

    public static synchronized void showTier(int n) {
        WorldSkills n2 = WorldSkills.get();
        n2.tierMineShow = n;
        n2.changed();
    }

    public static List<Integer> showWall() {
        return WorldSkills.get().wallMineShow;
    }

    public static List<String> showNode() {
        return WorldSkills.get().nodeMineShow;
    }

    public static synchronized void show2(List<Integer> wall2, List<String> node) {
        WorldSkills n2 = WorldSkills.get();
        n2.wallMineShow = List.copyOf(wall2);
        n2.nodeMineShow = List.copyOf(node);
        n2.changed();
    }

    public static boolean pickaxeShow() {
        return WorldSkills.get().pickaxeMineShow;
    }

    public static synchronized void waitFirstDig() {
        WorldSkills n2 = WorldSkills.get();
        n2.firstDigWait = true;
        n2.windowMineOpensMs = 0L;
        n2.returnWiggle = false;
        n2.firstDigWaitSms = System.currentTimeMillis();
        n2.changed();
    }

    public static boolean firstDigMay() {
        WorldSkills n2 = WorldSkills.get();
        if (!n2.firstDigWait) {
            return true;
        }

        long now2 = System.currentTimeMillis();
        if (n2.firstDigWaitSms == 0L) {
            n2.firstDigWaitSms = now2;
        }

        return n2.windowMineOpensMs <= 0L ? now2 - n2.firstDigWaitSms >= 120000L : n2.returnWiggle || now2 - n2.windowMineOpensMs >= 30000L;
    }

    public static synchronized void firstDigWas() {
        WorldSkills n2 = WorldSkills.get();
        if (n2.firstDigWait) {
            n2.firstDigWait = false;
            n2.changed();
        }
    }

    public static void windowMineOpens() {
        WorldSkills n2 = WorldSkills.get();
        if (n2 != null && n2.firstDigWait) {
            n2.windowMineOpensMs = System.currentTimeMillis();
            n2.returnWiggle = false;
        }
    }

    /** @return true, если это первое возвращение в игру после окна шахты. */
    public static boolean inGame() {
        WorldSkills n2 = WorldSkills.get();
        if (n2 != null && n2.firstDigWait && n2.windowMineOpensMs > 0L && !n2.returnWiggle) {
            n2.returnWiggle = true;
            return true;
        }

        return false;
    }

    /** @return true, если флаг поменялся. */
    public static synchronized boolean showPickaxe() {
        WorldSkills n2 = WorldSkills.get();
        if (!n2.pickaxeMineShow) {
            n2.pickaxeMineShow = true;
            n2.changed();
            return true;
        }

        return false;
    }

    public static long inPlaceInMine() {
        return Math.max(0L, WorldSkills.get().inPlaceInMine);
    }

    public static synchronized long plusInPlace(long tick2) {
        WorldSkills n2 = WorldSkills.get();
        n2.inPlaceInMine = Math.max(0L, n2.inPlaceInMine) + tick2;
        n2.changed();
        return n2.inPlaceInMine;
    }

    public static synchronized void inPlaceBecame(long tick2) {
        WorldSkills n2 = WorldSkills.get();
        n2.inPlaceInMine = Math.max(0L, tick2);
        n2.changed();
    }

    public static List<String> oreLearns() {
        List<String> r2 = WorldSkills.get().oreLearns;
        return r2 == null ? List.of() : r2;
    }

    public static synchronized boolean plusOre(String mark) {
        WorldSkills n2 = WorldSkills.get();
        List<String> was = n2.oreLearns == null ? List.of() : n2.oreLearns;
        if (was.contains(mark)) {
            return false;
        }

        List<String> became = new ArrayList<>(was);
        became.add(mark);
        n2.oreLearns = List.copyOf(became);
        n2.changed();
        return true;
    }

    public static boolean firstCoal() {
        return WorldSkills.get().firstCoal;
    }

    public static synchronized void firstCoalWillSay() {
        WorldSkills n2 = WorldSkills.get();
        n2.firstCoal = true;
        n2.changed();
    }

    public static boolean firstIron() {
        return WorldSkills.get().firstIron;
    }

    public static synchronized void firstIronSaid() {
        WorldSkills n2 = WorldSkills.get();
        n2.firstIron = true;
        n2.changed();
    }

    public static boolean firstLapis() {
        return WorldSkills.get().firstLapis;
    }

    public static synchronized void firstLapisWillSay() {
        WorldSkills n2 = WorldSkills.get();
        n2.firstLapis = true;
        n2.changed();
    }

    public static synchronized void firstOre(boolean ironWas, boolean lapisWasThere) {
        WorldSkills n2 = WorldSkills.get();
        n2.firstIron = ironWas;
        n2.firstLapis = lapisWasThere;
        n2.changed();
    }

    public static boolean firstWas(String ore) {
        return WorldSkills.get().firstOre.contains(ore);
    }

    public static synchronized void firstWillSay(String ore) {
        WorldSkills n2 = WorldSkills.get();
        if (!n2.firstOre.contains(ore)) {
            List<String> became = new ArrayList<>(n2.firstOre);
            became.add(ore);
            n2.firstOre = List.copyOf(became);
            n2.changed();
        }
    }

    public static synchronized void firstWas2(Collection<String> were) {
        WorldSkills n2 = WorldSkills.get();
        n2.firstOre = List.copyOf(were);
        n2.changed();
    }

    public static int luck() {
        return take("удача3") ? 3 : (take("удача2") ? 2 : (take("удача1") ? 1 : 0));
    }
}
