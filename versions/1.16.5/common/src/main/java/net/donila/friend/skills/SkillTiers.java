package net.donila.friend.skills;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public final class SkillTiers {
    public static final String[] BRANCH = new String[]{"borya", "mine", "herd", "garden", "fight", "friend"};
    private static final Map<String, Integer> TIER = new ConcurrentHashMap<String, Integer>();
    private static final Map<String, Integer> SHOW = new ConcurrentHashMap<String, Integer>();

    private SkillTiers() {
    }

    public static int tier(String branch) {
        if ("fight".equals(branch)) {
            return FightProgress.tier();
        }
        if ("mine".equals(branch)) {
            return MineProgress.tier();
        }
        if ("borya".equals(branch)) {
            return Math.max(1, OpenSkills.tool());
        }
        if (BranchPoints.own2(branch)) {
            return Math.max(1, Math.min(5, OpenSkills.opensInBranch(branch)));
        }
        return TIER.getOrDefault(branch, 1);
    }

    public static int show2(String branch) {
        if ("fight".equals(branch)) {
            return Math.min(SkillTiers.tier(branch), FightProgress.shownTier());
        }
        if ("mine".equals(branch)) {
            return Math.min(SkillTiers.tier(branch), MineProgress.shownTier());
        }
        if ("borya".equals(branch)) {
            Integer p = WorldSkills.get().tierBoryaShow;
            return Math.min(SkillTiers.tier(branch), p == null ? 1 : p);
        }
        if (OpenSkills.GARDEN.equals(branch)) {
            Integer p = WorldSkills.get().tierGardenShow;
            return Math.max(1, Math.min(SkillTiers.tier(branch), p == null ? 1 : p));
        }
        if (OpenSkills.HERD.equals(branch)) {
            Integer p = WorldSkills.get().tierHerdShow;
            return Math.max(1, Math.min(SkillTiers.tier(branch), p == null ? 1 : p));
        }
        return Math.min(SkillTiers.tier(branch), SHOW.getOrDefault(branch, SkillTiers.tier(branch)));
    }

    private static boolean own2(String branch) {
        return "fight".equals(branch) || "borya".equals(branch) || "mine".equals(branch) || BranchPoints.own2(branch);
    }

    public static void setDown2(String branch, int n) {
        if (BranchPoints.own2(branch)) {
            BranchPoints.setDownTier(branch, n);
            return;
        }
        if (SkillTiers.own2(branch)) {
            return;
        }
        int st = Math.max(1, Math.min(5, n));
        TIER.put(branch, st);
        SHOW.put(branch, st);
    }

    public static synchronized boolean raise(String branch) {
        if (SkillTiers.own2(branch)) {
            return false;
        }
        int st = SkillTiers.tier(branch);
        if (st >= 5) {
            return false;
        }
        SHOW.putIfAbsent(branch, st);
        TIER.put(branch, st + 1);
        return true;
    }

    public static void show2(String branch, int n) {
        int st = Math.max(1, Math.min(SkillTiers.tier(branch), n));
        if ("fight".equals(branch)) {
            FightProgress.showTier(st);
            return;
        }
        if ("mine".equals(branch)) {
            MineProgress.showTier(st);
            return;
        }
        if ("borya".equals(branch)) {
            WorldSkills p = WorldSkills.get();
            p.tierBoryaShow = st;
            p.changed();
            return;
        }
        if (OpenSkills.GARDEN.equals(branch)) {
            WorldSkills p = WorldSkills.get();
            p.tierGardenShow = Integer.valueOf(st);
            p.changed();
            return;
        }
        if (OpenSkills.HERD.equals(branch)) {
            WorldSkills p = WorldSkills.get();
            p.tierHerdShow = Integer.valueOf(st);
            p.changed();
            return;
        }
        SHOW.put(branch, st);
    }

    public static boolean exists(String branch) {
        for (String in : BRANCH) {
            if (in.equals(branch)) {
                return true;
            }
        }
        return false;
    }
}
