/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.client.skills;

import net.donila.friend.talk.Language;
import net.donila.friend.platform.ClientOnly;

import java.util.List;
import net.donila.friend.skills.BuildingProgress;
import net.donila.friend.skills.SkillTiers;

@ClientOnly
public final class SkillBranches {
    private static final String[] HARVEST = new String[]{"wheat_seeds", "wheat", "carrot", "potato", "beetroot", "beetroot_seeds", "melon_slice", "melon_seeds", "pumpkin_seeds", "sweet_berries", "glow_berries", "cocoa_beans", "sugar_cane", "bamboo", "apple", "kelp", "torchflower_seeds", "pitcher_pod"};
    public static final List<Branch> ALL = List.of(new Branch("borya", "Боря", 16769357, 0, 2, 0.45f, 2, List.of(SkillBranches.picture2("face_1", false, 0.0f, 1.5f), SkillBranches.picture2("face_2", false, 0.0f, -1.0f), SkillBranches.picture2("face_3", false, 0.0f, -1.0f), SkillBranches.picture2("face_4", false, 0.0f, -1.0f), SkillBranches.picture2("face_5", true, 0.0f, -1.0f))), new Branch("mine", "Шахта", 5430502, -50, 3, 0.6f, 1, List.of(SkillBranches.object("wooden_pickaxe", -1.0f, -2.0f, SkillBranches.share("coal", 40, "flint", 25, "raw_copper", 20, "raw_iron", 10, "iron_nugget", 8)), SkillBranches.object("stone_pickaxe", -1.0f, -2.0f, SkillBranches.share("coal", 30, "raw_iron", 25, "raw_copper", 20, "flint", 10, "redstone", 8, "lapis_lazuli", 5, "raw_gold", 3)), SkillBranches.object("iron_pickaxe", -1.0f, -2.0f, SkillBranches.share("coal", 30, "raw_iron", 22, "raw_copper", 18, "flint", 10, "redstone", 10, "lapis_lazuli", 8, "raw_gold", 7, "amethyst_shard", 5, "emerald", 2, "diamond", 2)), SkillBranches.object("diamond_pickaxe", -1.0f, -2.0f, SkillBranches.share("coal", 12, "raw_iron", 15, "raw_gold", 12, "redstone", 12, "lapis_lazuli", 10, "amethyst_shard", 8, "emerald", 6, "diamond", 8)), SkillBranches.withShine("diamond_pickaxe", "diamond_pickaxe", -1.0f, -2.0f, SkillBranches.share("amethyst_shard", 22, "diamond", 14, "emerald", 10, "lapis_lazuli", 10, "raw_gold", 9, "redstone", 8, "raw_iron", 7, "gold_nugget", 6)))), new Branch("herd", "Животноводство", 15451722, 50, 1, 0.2f, 0, List.of(SkillBranches.object("wheat_seeds", 0.0f, -1.0f, SkillBranches.share("feather", 30, "egg", 30, "chicken", 25, "шерсть", 8, "leather", 7)), SkillBranches.object("wheat", 0.0f, -1.0f, SkillBranches.share("шерсть", 25, "leather", 18, "beef", 15, "mutton", 12, "milk_bucket", 10, "feather", 8, "egg", 8, "chicken", 4)), SkillBranches.object("carrot", 0.0f, -1.0f, SkillBranches.share("шерсть", 16, "leather", 14, "porkchop", 14, "beef", 10, "rabbit_hide", 10, "rabbit", 9, "mutton", 8, "milk_bucket", 7, "feather", 6, "egg", 6)), SkillBranches.object("golden_carrot", 0.0f, -1.0f, SkillBranches.share("leather", 18, "шерсть", 14, "rabbit_hide", 10, "rabbit_foot", 8, "milk_bucket", 8, "beef", 8, "porkchop", 8, "mutton", 7, "egg", 7, "feather", 6, "armadillo_scute", 6)), SkillBranches.withShine("enchanted_golden_apple", "golden_apple", 0.0f, -3.0f, SkillBranches.share("armadillo_scute", 14, "turtle_scute", 12, "rabbit_foot", 12, "шерсть", 12, "leather", 10, "milk_bucket", 8, "beef", 8, "porkchop", 8, "mutton", 6, "egg", 5, "feather", 5)))), new Branch("garden", "Садовничество", 9163349, -100, 0, 0.7f, 0, List.of(SkillBranches.object("wooden_hoe", 0.0f, -3.0f, SkillBranches.share("wheat_seeds", 35, "wheat", 30, "beetroot_seeds", 20, "beetroot", 15)), SkillBranches.object("stone_hoe", 0.0f, -3.0f, SkillBranches.share("wheat_seeds", 20, "wheat", 18, "carrot", 15, "potato", 15, "beetroot", 12, "pumpkin_seeds", 10, "sugar_cane", 10)), SkillBranches.object("iron_hoe", 0.0f, -3.0f, SkillBranches.harvest(10.0, new Object[0])), SkillBranches.object("diamond_hoe", 0.0f, -3.0f, SkillBranches.harvest(6.0, "glow_berries", 8, "apple", 8, "golden_carrot", 6, "glistering_melon_slice", 5)), SkillBranches.withShine("diamond_hoe", "diamond_hoe", 0.0f, -3.0f, SkillBranches.share("golden_carrot", 12, "glistering_melon_slice", 10, "torchflower_seeds", 9, "pitcher_pod", 9, "glow_berries", 8, "sweet_berries", 8, "pink_petals", 8, "apple", 7, "melon_slice", 6, "golden_apple", 4)))), new Branch("fight", "Бой", 15749183, 100, 2, 0.35f, 0, List.of(SkillBranches.sword("wooden_sword", false, "weak", false), SkillBranches.sword("stone_sword", false, "strong", false), SkillBranches.sword("iron_sword", false, "sweep", false), SkillBranches.sword("diamond_sword", false, "sweep", false), SkillBranches.sword("diamond_sword", true, "sweep", true))), 
        new Branch(BuildingProgress.BRANCH, "Строительство", 13074505, 150, 0, 0.0F, 0,
            List.of(object("brick", 0.0F, -1.0F, List.of()))),
        new Branch("friend", "Дружба", 16093882, -150, 2, 0.5f, 0, List.of(SkillBranches.picture2("heart_1", false, 0.5f, 0.5f), SkillBranches.picture2("heart_2", false, 0.5f, 0.5f), SkillBranches.picture2("heart_3", false, 0.5f, 0.5f), SkillBranches.picture2("heart_4", false, 0.5f, 0.5f), SkillBranches.picture2("heart_5", true, 0.5f, 0.5f))));

    private SkillBranches() {
    }

    private static Tier object(String id, float dx, float dy, List<Share> loot) {
        return new Tier(id, false, id, false, false, dx, dy, loot, null, false);
    }

    private static Tier withShine(String id, String texture2, float dx, float dy, List<Share> loot) {
        return new Tier(id, false, texture2, true, false, dx, dy, loot, null, false);
    }

    private static Tier sword(String id, boolean shine, String sound, boolean crit) {
        return new Tier(id, false, id, shine, false, 0.0f, 0.0f, List.of(), sound, crit);
    }

    private static Tier picture2(String name, boolean gold, float dx, float dy) {
        return new Tier(name, true, null, gold, gold, dx, dy, List.of(), null, false);
    }

    private static List<Share> share(Object ... pairs) {
        Share[] d3 = new Share[pairs.length / 2];
        for (int i = 0; i < d3.length; ++i) {
            d3[i] = new Share((String)pairs[2 * i], ((Number)pairs[2 * i + 1]).doubleValue());
        }
        return List.of(d3);
    }

    private static List<Share> harvest(double weight, Object ... more) {
        Object[] pairs = new Object[2 * HARVEST.length + more.length];
        for (int i = 0; i < HARVEST.length; ++i) {
            pairs[2 * i] = HARVEST[i];
            pairs[2 * i + 1] = weight;
        }
        System.arraycopy(more, 0, pairs, 2 * HARVEST.length, more.length);
        return SkillBranches.share(pairs);
    }

    public static int tier(String id) {
        return SkillTiers.tier(id);
    }

    @ClientOnly
    public record Tier(String icon, boolean sprite, String texture2, boolean shine, boolean gold, float dx, float dy, List<Share> loot, String soundSword, boolean crit) {
    }

    @ClientOnly
    public record Share(String what, double weight) {
    }

    @ClientOnly
    public record Branch(String id, String name, int color2, int corner2, int levelN, float experience, int points, List<Tier> step) {
        public String name() {
            return Language.tr(this.name);
        }
    }
}

