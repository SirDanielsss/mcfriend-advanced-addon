/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.client.skills;

import net.donila.friend.talk.Language;
import net.donila.friend.platform.ClientOnly;
import net.donila.friend.skills.BoryaSkills;
import net.donila.friend.skills.BuildingProgress;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import net.donila.friend.McFriend;
import net.minecraft.item.Item;
import net.minecraft.item.ItemConvertible;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.Identifier;

@ClientOnly
final class Branches {
    static final Set<String> BUGGED2;
    static final String BUGGED = "Пока очень забаговано";
    static final int BUGGED_COLOR = 0xFF5555;
    private static final String[] MATERIAL;
    private static final String[] THAN;
    private static final Item[][] TOOL;
    static final Branch BORYA;
    static final Branch BUILDING;

    private Branches() {
    }

    static {
        int[][] empty;
        BUGGED2 = Set.of("шахта", "добыча");
        MATERIAL = new String[]{"Деревянные", "Каменные и золотые", "Железные", "Алмазные", "Незеритовые"};
        THAN = new String[]{"деревянными", "каменными и золотыми", "железными", "алмазными", "незеритовыми"};
        TOOL = new Item[][]{{Items.WOODEN_AXE, Items.WOODEN_SHOVEL, Items.WOODEN_HOE}, {Items.STONE_AXE, Items.STONE_SHOVEL, Items.STONE_HOE}, {Items.IRON_AXE, Items.IRON_SHOVEL, Items.IRON_HOE}, {Items.DIAMOND_AXE, Items.DIAMOND_SHOVEL, Items.DIAMOND_HOE}, {Items.NETHERITE_AXE, Items.NETHERITE_SHOVEL, Items.NETHERITE_HOE}};
        ArrayList<Node> node = new ArrayList<Node>();
        for (int i = 0; i < 5; ++i) {
            Item[] i2 = TOOL[i];
            node.add(new Node("и" + (i + 1), 0, i + 1, Kind.MAY, new ItemStack((ItemConvertible)i2[0]), -1.0f, -2.0f, -11.0f, 13.0f, List.of(new Fan(new ItemStack((ItemConvertible)i2[1]), -38.0f), new Fan(new ItemStack((ItemConvertible)i2[2]), 38.0f)), true, Sign.NOTHING, MATERIAL[i] + " инструменты", "Работает " + THAN[i] + " инструментами."));
        }
        node.add(new Node("бой", 1, 1, Kind.MAY, new ItemStack((ItemConvertible)Items.IRON_SWORD), -1.0f, -2.0f, -11.0f, 13.0f, List.of(), true, Sign.NOTHING, "Бой", "Учится драться. Открывает ветку боя."));
        node.add(new Node("шахта", 1, 2, Kind.MAY, new ItemStack((ItemConvertible)Items.LANTERN), -1.0f, -2.0f, -11.0f, 13.0f, List.of(), true, Sign.NOTHING, "Шахта", "Ходит с тобой в шахту."));
        node.add(new Node("добыча", 1, 4, Kind.MAY, new ItemStack((ItemConvertible)Items.CRAFTING_TABLE), -1.0f, -2.0f, -11.0f, 13.0f, List.of(), true, Sign.NOTHING, "Добыча", "Сам делает себе вещи."));
        node.add(new Node(BoryaSkills.BED, 2, 1, Kind.MAY, new ItemStack((ItemConvertible)Items.WOODEN_HOE), -1.0f, -2.0f, -11.0f, 13.0f, List.of(), true, Sign.NOTHING, "Грядки", "Боря помогает на грядках. Открывает ветку садовничества."));
        node.add(new Node(BoryaSkills.BEAST, 2, 3, Kind.MAY, new ItemStack((ItemConvertible)Items.WHEAT), -1.0f, -2.0f, -11.0f, 13.0f, List.of(), true, Sign.NOTHING, "Звери", "Боря разводит и стрижёт зверей. Открывает ветку животноводства."));
        node.add(new Node(BoryaSkills.BAG_II, 3, 1, Kind.MAY, new ItemStack(Items.CHEST), -1.0F, -2.0F, -11.0F, 13.0F, List.of(), true, Sign.NOTHING, "Мешок II", "Уровень II — 18 обычных ячеек вместо 9."));
        node.add(new Node(BoryaSkills.BAG_III, 3, 4, Kind.MAY, new ItemStack(Items.BARREL), -1.0F, -2.0F, -11.0F, 13.0F, List.of(), true, Sign.NOTHING, "Мешок III", "Уровень III — 27 обычных ячеек вместо 18."));
        node.add(new Node(BoryaSkills.BUILD_UNLOCK, 1, 5, Kind.MAY, new ItemStack(Items.BRICK),
            -1.0F, -2.0F, -11.0F, 13.0F, List.of(), true, Sign.NOTHING,
            "Строительство", "Открывает ветку строительства. Боря чинит разрывы в заборах дома до 2 блоков."));
        for (int[] p : empty = new int[][]{{3, 2}, {3, 3}, {3, 5}}) {
            node.add(new Node("?" + p[0] + p[1], p[0], p[1], Kind.EMPTY, ItemStack.EMPTY, 0.0f, 0.0f, 0.0f, 0.0f, List.of(), true, Sign.NOTHING, "", ""));
        }
        BORYA = new Branch("borya", "Боря", McFriend.id("textures/gui/skills/branch_borya.png"), List.copyOf(node), List.of("Инструменты", "Ловкость", "Выносливость", "Мешок"), Set.of());
        BUILDING = new Branch(BuildingProgress.BRANCH, "Строительство",
            McFriend.id("textures/gui/skills/branch_borya.png"),
            List.of(new Node(BoryaSkills.BUILD_I, 1, 2, Kind.MAY, new ItemStack(Items.OAK_FENCE), -1.0F, -2.0F, -11.0F, 13.0F, List.of(), true, Sign.NOTHING, "Строительство I", "Предлагает заполнить разрывы в заборах дома, до 4 блоков."),
                new Node(BoryaSkills.BUILD_II, 1, 3, Kind.MAY, new ItemStack(Items.BRICKS), -1.0F, -2.0F, -11.0F, 13.0F, List.of(), true, Sign.NOTHING, "Строительство II", "Чинит разрывы до 8 блоков и предлагает продолжение стены на 3 блока.")),
            List.of("", "Строительство", "", ""), Set.of());
    }

    @ClientOnly
    record Node(String id, int row, int st, Kind kind, ItemStack icon, float sx, float sy, float handX, float handY, List<Fan> fan, boolean place3, Sign sign, String name, String what) {
        public String name() {
            return Language.tr(this.name);
        }

        public String what() {
            return Language.tr(this.what);
        }
    }

    @ClientOnly
    static enum Kind {
        EXISTS,
        MAY,
        EMPTY;

    }

    @ClientOnly
    record Fan(ItemStack what, float corner2) {
    }

    @ClientOnly
    static enum Sign {
        NOTHING,
        CRIT,
        SWING;

    }

    @ClientOnly
    record Branch(String id, String name, Identifier window, List<Node> node, List<String> row, Set<Integer> withoutLinkN) {
        public String name() {
            return Language.tr(this.name);
        }
    }
}

