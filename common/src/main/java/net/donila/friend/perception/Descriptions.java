package net.donila.friend.perception;

import java.util.HashMap;
import java.util.Map;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

public final class Descriptions {
    private static final Map<Block, String> BY_BLOCK = new HashMap<>();
    private static final Map<Block, String> BY_BLOCK_EN = new HashMap<>();
    private static final String UNKNOWN = "какой-то незнакомый камень, внутри что-то есть";
    private static final String UNKNOWN_EN = "some unfamiliar stone with something inside";

    private Descriptions() {
    }

    private static void describe(String text, String english, Block... blocks) {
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
        describe("чёрные матовые пятна в сером камне", "dull black spots in gray stone", Blocks.COAL_ORE);
        describe("угольно-чёрные пятна в почти чёрном камне", "pitch-black spots in almost black stone", Blocks.DEEPSLATE_COAL_ORE);
        describe("бледно-рыжие продолговатые потёки в сером камне", "pale rusty-orange streaks in gray stone", Blocks.IRON_ORE);
        describe("бледно-рыжие потёки в тёмно-сером камне", "pale rusty-orange streaks in dark gray stone", Blocks.DEEPSLATE_IRON_ORE);
        describe("оранжевые и зеленоватые пятна вперемешку в сером камне", "mixed orange and greenish spots in gray stone", Blocks.COPPER_ORE);
        describe("оранжевые и зеленоватые пятна в тёмно-сером камне", "orange and greenish spots in dark gray stone", Blocks.DEEPSLATE_COPPER_ORE);
        describe("крупные жёлтые блестящие капли в сером камне", "large shiny yellow drops in gray stone", Blocks.GOLD_ORE);
        describe("жёлтые блестящие капли в тёмно-сером камне", "shiny yellow drops in dark gray stone", Blocks.DEEPSLATE_GOLD_ORE);
        describe("ярко-красные округлые пятна в сером камне", "bright red rounded spots in gray stone", Blocks.REDSTONE_ORE);
        describe("ярко-красные пятна в тёмно-сером камне", "bright red spots in dark gray stone", Blocks.DEEPSLATE_REDSTONE_ORE);
        describe("ярко-синие угловатые крапины в сером камне", "bright blue angular flecks in gray stone", Blocks.LAPIS_ORE);
        describe("ярко-синие крапины в тёмно-сером камне", "bright blue flecks in dark gray stone", Blocks.DEEPSLATE_LAPIS_ORE);
        describe("ярко-зелёные кристаллики в сером камне", "tiny bright green crystals in gray stone", Blocks.EMERALD_ORE);
        describe("ярко-зелёные кристаллики в тёмно-сером камне", "tiny bright green crystals in dark gray stone", Blocks.DEEPSLATE_EMERALD_ORE);
        describe(
            "бирюзовые угловатые кристаллы, светлые на изломе, в сером камне",
            "turquoise angular crystals, pale at the edges, in gray stone",
            Blocks.DIAMOND_ORE
        );
        describe("бирюзовые кристаллы в тёмно-сером камне", "turquoise crystals in dark gray stone", Blocks.DEEPSLATE_DIAMOND_ORE);
        describe("мелкие жёлтые крапинки в тёмно-красной ноздреватой породе", "tiny yellow specks in dark red porous rock", Blocks.NETHER_GOLD_ORE);
        describe("белые изогнутые полосы в тёмно-красной ноздреватой породе", "curved white stripes in dark red porous rock", Blocks.NETHER_QUARTZ_ORE);
        describe(
            "бурый металлический блок с тёмными разводами, без блеска",
            "a dull brown metallic block with dark swirls, no shine",
            Blocks.ANCIENT_DEBRIS
        );
    }
}
