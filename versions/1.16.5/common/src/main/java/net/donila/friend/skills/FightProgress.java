/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.skills;

import java.util.List;
import net.donila.friend.skills.OpenSkills;
import net.donila.friend.skills.WorldSkills;

public final class FightProgress {
    public static final int[] NEED = new int[]{2, 5, 9, 12};
    private static final int[] ZOMBIE_ON_PREP_LEVEL_N = new int[]{2, 3, 4, 5, 6, 8, 11, 15, 20, 27, 36, 47, 63, 84, 112};
    public static final int LAST = ZOMBIE_ON_PREP_LEVEL_N.length;

    private FightProgress() {
    }

    public static int points() {
        return Math.max(0, WorldSkills.get().pointsFear);
    }

    public static int levelN() {
        return Math.max(0, WorldSkills.get().levelNFear);
    }

    public static boolean existsOnPrepWhatSpend() {
        return FightProgress.points() > 0 && OpenSkills.fight();
    }

    public static boolean take(String id) {
        return OpenSkills.opens("fight", id);
    }

    public static synchronized boolean take2(String id) {
        WorldSkills n2 = WorldSkills.get();
        if (n2.pointsFear <= 0 || FightProgress.take(id)) {
            return false;
        }
        --n2.pointsFear;
        OpenSkills.opens2("fight", id);
        n2.changed();
        return true;
    }

    public static int experience() {
        return Math.max(0, WorldSkills.get().experienceFear);
    }

    public static int needExperience() {
        return FightProgress.levelN() >= LAST ? 0 : ZOMBIE_ON_PREP_LEVEL_N[FightProgress.levelN()] * 6;
    }

    public static float share2() {
        int need = FightProgress.needExperience();
        return need <= 0 ? 1.0f : Math.min(1.0f, (float)FightProgress.experience() / (float)need);
    }

    public static synchronized int addExperience(int howMany) {
        WorldSkills n2 = WorldSkills.get();
        if (n2.levelNFear >= LAST) {
            return 0;
        }
        n2.experienceFear += howMany;
        int wasThere = n2.levelNFear;
        while (n2.levelNFear < LAST && n2.experienceFear >= ZOMBIE_ON_PREP_LEVEL_N[n2.levelNFear] * 6) {
            n2.experienceFear -= ZOMBIE_ON_PREP_LEVEL_N[n2.levelNFear] * 6;
            ++n2.levelNFear;
            ++n2.pointsFear;
        }
        if (n2.levelNFear >= LAST) {
            n2.experienceFear = 0;
        }
        n2.changed();
        return n2.levelNFear > wasThere ? n2.levelNFear : 0;
    }

    public static synchronized void plusLevelN() {
        WorldSkills n2 = WorldSkills.get();
        ++n2.levelNFear;
        ++n2.pointsFear;
        n2.changed();
    }

    public static synchronized void reset() {
        WorldSkills n2 = WorldSkills.get();
        OpenSkills.closesBranch("fight");
        n2.pointsFear = 0;
        n2.levelNFear = 0;
        n2.experienceFear = 0;
        n2.wallShow = null;
        n2.nodeShow = null;
        n2.tierFearShow = null;
        n2.changed();
    }

    public static int tier() {
        List<Integer> with = FightProgress.showWall();
        int higher = 0;
        if (with != null) {
            for (int after : with) {
                higher = Math.max(higher, after);
            }
        }
        return Math.min(5, 1 + higher);
    }

    public static int shownTier() {
        Integer p = WorldSkills.get().tierFearShow;
        return p == null ? 1 : p;
    }

    public static synchronized void showTier(int n) {
        WorldSkills n2 = WorldSkills.get();
        n2.tierFearShow = n;
        n2.changed();
    }

    public static List<Integer> showWall() {
        return WorldSkills.get().wallShow;
    }

    public static List<String> showNode() {
        return WorldSkills.get().nodeShow;
    }

    public static synchronized void show2(List<Integer> wall2, List<String> node) {
        WorldSkills n2 = WorldSkills.get();
        n2.wallShow = List.copyOf(wall2);
        n2.nodeShow = List.copyOf(node);
        n2.changed();
    }

    public static boolean lockBroke() {
        return WorldSkills.get().lockFearBroke;
    }

    public static synchronized void lockBroke(boolean broke) {
        WorldSkills n2 = WorldSkills.get();
        if (n2.lockFearBroke != broke) {
            n2.lockFearBroke = broke;
            n2.changed();
        }
    }
}

