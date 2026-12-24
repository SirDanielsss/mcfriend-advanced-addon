package net.donila.friend.perception;

import java.util.HashMap;
import java.util.Map;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

public final class Descriptions {
    private static final Map<Block, String> BY_BLOCK = new HashMap<>();
    private static final String UNKNOWN = "какой-то незнакомый камень, внутри что-то есть";

    private Descriptions() {
    }

    private static void describe(String text, Block... blocks) {
        for (Block block : blocks) {
            BY_BLOCK.put(block, text);
        }
    }

    public static String of(Block block) {
        return BY_BLOCK.getOrDefault(block, "какой-то незнакомый камень, внутри что-то есть");
    }

    static {
        describe("чёрные матовые пятна в сером камне", Blocks.COAL_ORE);
        describe("угольно-чёрные пятна в почти чёрном камне", Blocks.DEEPSLATE_COAL_ORE);
        describe("бледно-рыжие продолговатые потёки в сером камне", Blocks.IRON_ORE);
        describe("бледно-рыжие потёки в тёмно-сером камне", Blocks.DEEPSLATE_IRON_ORE);
        describe("оранжевые и зеленоватые пятна вперемешку в сером камне", Blocks.COPPER_ORE);
        describe("оранжевые и зеленоватые пятна в тёмно-сером камне", Blocks.DEEPSLATE_COPPER_ORE);
        describe("крупные жёлтые блестящие капли в сером камне", Blocks.GOLD_ORE);
        describe("жёлтые блестящие капли в тёмно-сером камне", Blocks.DEEPSLATE_GOLD_ORE);
        describe("ярко-красные округлые пятна в сером камне", Blocks.REDSTONE_ORE);
        describe("ярко-красные пятна в тёмно-сером камне", Blocks.DEEPSLATE_REDSTONE_ORE);
        describe("ярко-синие угловатые крапины в сером камне", Blocks.LAPIS_ORE);
        describe("ярко-синие крапины в тёмно-сером камне", Blocks.DEEPSLATE_LAPIS_ORE);
        describe("ярко-зелёные кристаллики в сером камне", Blocks.EMERALD_ORE);
        describe("ярко-зелёные кристаллики в тёмно-сером камне", Blocks.DEEPSLATE_EMERALD_ORE);
        describe("бирюзовые угловатые кристаллы, светлые на изломе, в сером камне", Blocks.DIAMOND_ORE);
        describe("бирюзовые кристаллы в тёмно-сером камне", Blocks.DEEPSLATE_DIAMOND_ORE);
        describe("мелкие жёлтые крапинки в тёмно-красной ноздреватой породе", Blocks.NETHER_GOLD_ORE);
        describe("белые изогнутые полосы в тёмно-красной ноздреватой породе", Blocks.NETHER_QUARTZ_ORE);
        describe("бурый металлический блок с тёмными разводами, без блеска", Blocks.ANCIENT_DEBRIS);
    }
}
