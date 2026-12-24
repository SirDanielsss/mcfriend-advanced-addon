package net.donila.friend.skills;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public final class SkillTiers {
    public static final String[] BRANCH = new String[]{"borya", "mine", "herd", "garden", "fight", "friend"};
    private static final Map<String, Integer> TIER = new ConcurrentHashMap<>();
    private static final Map<String, Integer> SHOW = new ConcurrentHashMap<>();

    private SkillTiers() {
    }

    public static int tier(String branch) {
        if ("fight".equals(branch)) {
            return FightProgress.tier();
        } else if ("mine".equals(branch)) {
            return MineProgress.tier();
        } else if ("borya".equals(branch)) {
            return Math.max(1, OpenSkills.tool());
        } else if (BranchPoints.own2(branch)) {
            return Math.max(1, Math.min(5, OpenSkills.opensInBranch(branch)));
        } else {
            return TIER.getOrDefault(branch, 1);
        }
    }

    public static int show2(String branch) {
        if ("fight".equals(branch)) {
            return Math.min(tier(branch), FightProgress.shownTier());
        } else if ("mine".equals(branch)) {
            return Math.min(tier(branch), MineProgress.shownTier());
        } else if ("borya".equals(branch)) {
            Integer p = WorldSkills.get().tierBoryaShow;
            return Math.min(tier(branch), p == null ? 1 : p);
        } else if (OpenSkills.GARDEN.equals(branch)) {
            Integer p = WorldSkills.get().tierGardenShow;
            return Math.max(1, Math.min(tier(branch), p == null ? 1 : p));
        } else if (OpenSkills.HERD.equals(branch)) {
            Integer p = WorldSkills.get().tierHerdShow;
            return Math.max(1, Math.min(tier(branch), p == null ? 1 : p));
        } else {
            return Math.min(tier(branch), SHOW.getOrDefault(branch, tier(branch)));
        }
    }

    private static boolean own2(String branch) {
        return "fight".equals(branch) || "borya".equals(branch) || "mine".equals(branch) || BranchPoints.own2(branch);
    }

    public static void setDown2(String branch, int n) {
        if (BranchPoints.own2(branch)) {
            BranchPoints.setDownTier(branch, n);
        } else if (!own2(branch)) {
            int st = Math.max(1, Math.min(5, n));
            TIER.put(branch, st);
            SHOW.put(branch, st);
        }
    }

    public static synchronized boolean raise(String branch) {
        if (own2(branch)) {
            return false;
        }

        int st = tier(branch);
        if (st >= 5) {
            return false;
        }

        SHOW.putIfAbsent(branch, st);
        TIER.put(branch, st + 1);
        return true;
    }

    public static void show2(String branch, int n) {
        int st = Math.max(1, Math.min(tier(branch), n));
        if ("fight".equals(branch)) {
            FightProgress.showTier(st);
        } else if ("mine".equals(branch)) {
            MineProgress.showTier(st);
        } else if ("borya".equals(branch)) {
            WorldSkills p = WorldSkills.get();
            p.tierBoryaShow = st;
            p.changed();
        } else if (OpenSkills.GARDEN.equals(branch)) {
            WorldSkills p = WorldSkills.get();
            p.tierGardenShow = st;
            p.changed();
        } else if (OpenSkills.HERD.equals(branch)) {
            WorldSkills p = WorldSkills.get();
            p.tierHerdShow = st;
            p.changed();
        } else {
            SHOW.put(branch, st);
        }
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
