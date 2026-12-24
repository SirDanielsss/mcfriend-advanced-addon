package net.donila.friend.skills;

import java.util.List;

/** Перки и порядок узлов веток «Садовничество» и «Животноводство». */
public final class BranchPerks {
    public static final String HOE_TREE = "wooden_hoe";
    public static final String HOE_STONE = "stone_hoe";
    public static final String HOE_IRON = "iron_hoe";
    public static final String HOE_DIAMOND = "diamond_hoe";
    public static final String HOE_MASTER = "diamond_hoe_glint";

    public static final String SEEDS = "wheat_seeds";
    public static final String WHEAT = "wheat";
    public static final String CARROT = "carrot";
    public static final String GOLD_CARROT = "golden_carrot";
    public static final String APPLE = "enchanted_golden_apple";

    public static final List<String> NODE_GARDEN = List.of(
        HOE_TREE, HOE_STONE, HOE_IRON, HOE_DIAMOND, HOE_MASTER
    );
    public static final List<String> NODE_HERD = List.of(
        SEEDS, WHEAT, CARROT, GOLD_CARROT, APPLE
    );

    private BranchPerks() {
    }

    public static boolean exists(String branch, String id) {
        return OpenSkills.opens(branch, id);
    }

    public static List<String> orderly(String branch) {
        if (OpenSkills.GARDEN.equals(branch)) {
            return NODE_GARDEN;
        }
        if (OpenSkills.HERD.equals(branch)) {
            return NODE_HERD;
        }
        return List.of();
    }
}
