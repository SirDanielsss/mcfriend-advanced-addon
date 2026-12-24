package net.donila.friend.client.skills;

import net.donila.friend.talk.Language;
import net.donila.friend.platform.ClientOnly;
import net.donila.friend.skills.BoryaSkills;
import net.donila.friend.skills.BuildingProgress;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import net.donila.friend.McFriend;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

@ClientOnly
final class Branches {
    static final Set<String> BUGGED2 = Set.of("шахта", "добыча");
    static final String BUGGED = "Пока очень забаговано";
    static final int BUGGED_COLOR = 16733525;
    private static final String[] MATERIAL = new String[]{"Деревянные", "Каменные и золотые", "Железные", "Алмазные", "Незеритовые"};
    private static final String[] THAN = new String[]{"деревянными", "каменными и золотыми", "железными", "алмазными", "незеритовыми"};
    private static final Item[][] TOOL = new Item[][]{
        {Items.WOODEN_AXE, Items.WOODEN_SHOVEL, Items.WOODEN_HOE},
        {Items.STONE_AXE, Items.STONE_SHOVEL, Items.STONE_HOE},
        {Items.IRON_AXE, Items.IRON_SHOVEL, Items.IRON_HOE},
        {Items.DIAMOND_AXE, Items.DIAMOND_SHOVEL, Items.DIAMOND_HOE},
        {Items.NETHERITE_AXE, Items.NETHERITE_SHOVEL, Items.NETHERITE_HOE}
    };
    static final Branches.Branch BORYA;
    static final Branches.Branch BUILDING;
    static final Branches.Branch TACZ;

    private Branches() {
    }

    static {
        List<Branches.Node> node = new ArrayList<>();

        for (int i = 0; i < 5; i++) {
            Item[] i2 = TOOL[i];
            node.add(
                new Branches.Node(
                    "и" + (i + 1),
                    0,
                    i + 1,
                    Branches.Kind.MAY,
                    new ItemStack(i2[0]),
                    -1.0F,
                    -2.0F,
                    -11.0F,
                    13.0F,
                    List.of(new Branches.Fan(new ItemStack(i2[1]), -38.0F), new Branches.Fan(new ItemStack(i2[2]), 38.0F)),
                    true,
                    Branches.Sign.NOTHING,
                    MATERIAL[i] + " инструменты",
                    "Работает " + THAN[i] + " инструментами."
                )
            );
        }

        node.add(
            new Branches.Node(
                "бой",
                1,
                1,
                Branches.Kind.MAY,
                new ItemStack(Items.IRON_SWORD),
                -1.0F,
                -2.0F,
                -11.0F,
                13.0F,
                List.of(),
                true,
                Branches.Sign.NOTHING,
                "Бой",
                "Учится драться. Открывает ветку боя."
            )
        );
        node.add(
            new Branches.Node(
                "шахта",
                1,
                2,
                Branches.Kind.MAY,
                new ItemStack(Items.LANTERN),
                -1.0F,
                -2.0F,
                -11.0F,
                13.0F,
                List.of(),
                true,
                Branches.Sign.NOTHING,
                "Шахта",
                "Ходит с тобой в шахту."
            )
        );
        node.add(
            new Branches.Node(
                "добыча",
                1,
                4,
                Branches.Kind.MAY,
                new ItemStack(Items.CRAFTING_TABLE),
                -1.0F,
                -2.0F,
                -11.0F,
                13.0F,
                List.of(),
                true,
                Branches.Sign.NOTHING,
                "Добыча",
                "Сам делает себе вещи."
            )
        );
        node.add(
            new Branches.Node(
                BoryaSkills.BED,
                2,
                1,
                Branches.Kind.MAY,
                new ItemStack(Items.WOODEN_HOE),
                -1.0F,
                -2.0F,
                -11.0F,
                13.0F,
                List.of(),
                true,
                Branches.Sign.NOTHING,
                "Грядки",
                "Боря помогает на грядках. Открывает ветку садовничества."
            )
        );
        node.add(
            new Branches.Node(
                BoryaSkills.BEAST,
                2,
                3,
                Branches.Kind.MAY,
                new ItemStack(Items.WHEAT),
                -1.0F,
                -2.0F,
                -11.0F,
                13.0F,
                List.of(),
                true,
                Branches.Sign.NOTHING,
                "Звери",
                "Боря разводит и стрижёт зверей. Открывает ветку животноводства."
            )
        );
        node.add(recoveryNode(BoryaSkills.FIRST_AID, 2, Items.GHAST_TEAR));
        node.add(recoveryNode(BoryaSkills.RETURN_ITEMS, 3, Items.RECOVERY_COMPASS));
        node.add(new Branches.Node(BoryaSkills.BAG_II, 3, 1, Branches.Kind.MAY, new ItemStack(Items.CHEST), -1.0F, -2.0F, -11.0F, 13.0F, List.of(), true, Branches.Sign.NOTHING, "Мешок II", "Уровень II — 18 обычных ячеек вместо 9."));
        node.add(new Branches.Node(BoryaSkills.BAG_III, 3, 4, Branches.Kind.MAY, new ItemStack(Items.BARREL), -1.0F, -2.0F, -11.0F, 13.0F, List.of(), true, Branches.Sign.NOTHING, "Мешок III", "Уровень III — 27 обычных ячеек вместо 18."));
        node.add(new Branches.Node(BoryaSkills.BUILD_UNLOCK, 1, 5, Branches.Kind.MAY, new ItemStack(Items.BRICK),
            -1.0F, -2.0F, -11.0F, 13.0F, List.of(), true, Branches.Sign.NOTHING,
            "Строительство", "Открывает ветку строительства. Боря чинит разрывы в заборах дома до 2 блоков."));
        int[][] empty = new int[][]{{3, 5}};

        for (int[] p : empty) {
            node.add(
                new Branches.Node(
                    "?" + p[0] + p[1], p[0], p[1], Branches.Kind.EMPTY, ItemStack.EMPTY, 0.0F, 0.0F, 0.0F, 0.0F, List.of(), true, Branches.Sign.NOTHING, "", ""
                )
            );
        }

        BORYA = new Branches.Branch(
            "borya",
            "Боря",
            McFriend.id("textures/gui/skills/branch_borya.png"),
            List.copyOf(node),
            List.of("Инструменты", "Ловкость", "Выносливость", "Мешок"),
            Set.of()
        );
        TACZ = new Branches.Branch("tacz", "TaCZ",
            McFriend.id("textures/gui/skills/branch_borya.png"),
            List.of(taczNode(BoryaSkills.TACZ_SINGLE, 1, Items.CROSSBOW),
                taczNode(BoryaSkills.TACZ_RELOAD, 2, Items.IRON_NUGGET),
                taczNode(BoryaSkills.TACZ_SEQUENCE, 3, Items.REDSTONE)),
            List.of("", "TaCZ", "", ""), Set.of());
        BUILDING = new Branches.Branch(BuildingProgress.BRANCH, "Строительство",
            McFriend.id("textures/gui/skills/branch_borya.png"),
            List.of(new Branches.Node(BoryaSkills.BUILD_I, 1, 2, Branches.Kind.MAY, new ItemStack(Items.OAK_FENCE), -1.0F, -2.0F, -11.0F, 13.0F, List.of(), true, Branches.Sign.NOTHING, "Строительство I", "Предлагает заполнить разрывы в заборах дома, до 4 блоков."),
                new Branches.Node(BoryaSkills.BUILD_II, 1, 3, Branches.Kind.MAY, new ItemStack(Items.BRICKS), -1.0F, -2.0F, -11.0F, 13.0F, List.of(), true, Branches.Sign.NOTHING, "Строительство II", "Чинит разрывы до 8 блоков и предлагает продолжение стены на 3 блока.")),
            List.of("", "Строительство", "", ""), Set.of());
    }

    private static Node taczNode(String id, int column, Item icon) {
        return new Node(id, 1, column, Kind.MAY, new ItemStack(icon), -1.0F, -2.0F, -11.0F,
            13.0F, List.of(), true, Sign.NOTHING, "mcfriend.tacz.skill." + id, "mcfriend.tacz.skill." + id + ".desc");
    }

    private static Node recoveryNode(String id, int column, Item icon) {
        return new Node(id, 3, column, Kind.MAY, new ItemStack(icon), -1.0F, -2.0F, -11.0F,
            13.0F, List.of(), true, Sign.NOTHING, "mcfriend.recovery.skill." + id, "mcfriend.recovery.skill." + id + ".desc");
    }

    @ClientOnly
    record Fan(ItemStack what, float corner2) {
    }

    @ClientOnly
    record Branch(String id, String name, ResourceLocation window, List<Branches.Node> node, List<String> row, Set<Integer> withoutLinkN) {
        public String name() {
            return Language.tr(this.name);
        }
    }

    @ClientOnly
    enum Kind {
        EXISTS,
        MAY,
        EMPTY;
    }

    @ClientOnly
    enum Sign {
        NOTHING,
        CRIT,
        SWING;
    }

    @ClientOnly
    record Node(
        String id,
        int row,
        int st,
        Branches.Kind kind,
        ItemStack icon,
        float sx,
        float sy,
        float handX,
        float handY,
        List<Branches.Fan> fan,
        boolean place3,
        Branches.Sign sign,
        String name,
        String what
    ) {
        public String name() {
            return (BoryaSkills.bit(this.id) != 0 || this.id.startsWith("tacz_")) ? Component.translatable(this.name).getString() : Language.tr(this.name);
        }

        public String what() {
            return (BoryaSkills.bit(this.id) != 0 || this.id.startsWith("tacz_")) ? Component.translatable(this.what).getString() : Language.tr(this.what);
        }
    }
}
