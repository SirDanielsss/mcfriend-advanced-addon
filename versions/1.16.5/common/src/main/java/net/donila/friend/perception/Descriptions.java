/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.perception;

import java.util.HashMap;
import java.util.Map;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;

public final class Descriptions {
    private static final Map<Block, String> BY_BLOCK = new HashMap<Block, String>();
    private static final Map<Block, String> BY_BLOCK_EN = new HashMap<Block, String>();
    private static final String UNKNOWN = "какой-то незнакомый камень, внутри что-то есть";
    private static final String UNKNOWN_EN = "some unfamiliar stone with something inside";

    private Descriptions() {
    }

    private static void describe(String text, String english, Block ... blocks) {
        for (Block block : blocks) {
            BY_BLOCK.put(block, text);
            BY_BLOCK_EN.put(block, english);
        }
    }

    public static String of(Block block) {
        return of(block, false);
    }

    public static String of(Block block, boolean english) {
        return english ? BY_BLOCK_EN.getOrDefault(block, UNKNOWN_EN) : BY_BLOCK.getOrDefault(block, UNKNOWN);
    }

    static {
        Descriptions.describe("чёрные матовые пятна в сером камне", "dull black spots in gray stone", Blocks.COAL_ORE);
        Descriptions.describe("бледно-рыжие продолговатые потёки в сером камне", "pale rusty-orange streaks in gray stone", Blocks.IRON_ORE);
        Descriptions.describe("крупные жёлтые блестящие капли в сером камне", "large shiny yellow drops in gray stone", Blocks.GOLD_ORE);
        Descriptions.describe("ярко-красные округлые пятна в сером камне", "bright red rounded spots in gray stone", Blocks.REDSTONE_ORE);
        Descriptions.describe("ярко-синие угловатые крапины в сером камне", "bright blue angular flecks in gray stone", Blocks.LAPIS_ORE);
        Descriptions.describe("ярко-зелёные кристаллики в сером камне", "tiny bright green crystals in gray stone", Blocks.EMERALD_ORE);
        Descriptions.describe("бирюзовые угловатые кристаллы, светлые на изломе, в сером камне", "turquoise angular crystals, pale at the edges, in gray stone", Blocks.DIAMOND_ORE);
        Descriptions.describe("мелкие жёлтые крапинки в тёмно-красной ноздреватой породе", "tiny yellow specks in dark red porous rock", Blocks.NETHER_GOLD_ORE);
        Descriptions.describe("белые изогнутые полосы в тёмно-красной ноздреватой породе", "curved white stripes in dark red porous rock", Blocks.NETHER_QUARTZ_ORE);
        Descriptions.describe("бурый металлический блок с тёмными разводами, без блеска", "a dull brown metallic block with dark swirls, no shine", Blocks.ANCIENT_DEBRIS);
    }
}

