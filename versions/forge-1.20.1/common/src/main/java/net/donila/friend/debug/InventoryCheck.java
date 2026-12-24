package net.donila.friend.debug;

import java.util.ArrayList;
import java.util.List;
import net.donila.friend.box.Box;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.home.HomeMemory;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;

public final class InventoryCheck {
    private static final BlockPos HOME = new BlockPos(4423, 0, -3103);
    public static final List<Check.Entry> ITEM = List.of(
        new Check.Entry(
            "Инвентарь: запасные ячейки",
            "У Бори три алмазные кирки и три железных меча. Включи креатив, присядь и щёлкни по Боре левой кнопкой: откроется его инвентарь.",
            "В нижнем ряду, после двух ячеек земли, стоят запасные: кирка и меч. В ячейках кирки и меча над ними тоже по одной. Третья кирка и третий меч лежат в обычном инвентаре сверху.",
            with -> HungerCheck.hunger(with, 10.0, b -> {
                GiftsCheck.skill(5);
                GiftsCheck.sack(b, thing(Items.DIAMOND_PICKAXE, 3, Items.IRON_SWORD, 3));
            })
        ),
        new Check.Entry(
            "Инвентарь: цветок-подарок исчезает",
            "В руке у тебя мак. Брось его Боре (Q), глядя на него. Когда он договорит, включи креатив, присядь и щёлкни по Боре левой кнопкой.",
            "Держит мак и говорит фразу про цветок. Договорил: рука пустая, и в его инвентаре мака нет.",
            with -> HungerCheck.hunger(with, 10.0, b -> {
                GiftsCheck.sack(b);
                Inventory inventoryRef = with.you.getInventory();
                inventoryRef.setItem(inventoryRef.selected, new ItemStack(Items.POPPY));
            })
        ),
        new Check.Entry(
            "Инвентарь: дома лишнее в сундук",
            "Домик за ним, в домике пустой сундук. У Бори в инвентаре 10 стаков гравия, 20 хлеба и алмаз. Смотри.",
            "Молча идёт в дом к сундуку, открывает его, кладёт гравий, алмаз и почти весь хлеб, закрывает. Себе оставляет 4 хлеба (посмотреть: креатив, присядь, левый щелчок по Боре).",
            with -> with.home(HOME).floor(HOME.getX() + 14, HOME.getZ(), 5).acrossPrep(1, b -> {
                HungerCheck.satiety(b, 10.0);
                HungerCheck.withoutBeast(b);
                ItemStack[] thing = new ItemStack[12];

                for (int i = 0; i < 10; i++) {
                    thing[i] = new ItemStack(Items.GRAVEL, 64);
                }

                thing[10] = new ItemStack(Items.BREAD, 20);
                thing[11] = new ItemStack(Items.DIAMOND);
                GiftsCheck.sack(b, thing);
                chest(b);
            })
        ),
        new Check.Entry(
            "Инвентарь: забит посреди рубки",
            "Домик с пустым сундуком в 45 блоках. Рядом два дерева. Инвентарь Бори забит гравием, топор у него есть. Встань рядом с ним, нажми R и выбери «Добудь дерева». Стой рядом, ближе 10 блоков.",
            "Рубит. Брёвна не влезают: говорит, что инвентарь забит и он сбегает домой. Идёт к сундуку, кладёт гравий, возвращается, подбирает брёвна и рубит дальше.",
            with -> with.home(HOME)
                .treeOnPrepGround(HOME.getX() + 40, HOME.getZ() + 5)
                .treeOnPrepGround(HOME.getX() + 43, HOME.getZ() - 4)
                .floor(HOME.getX() + 46, HOME.getZ(), 4)
                .acrossPrep(1, b -> {
                    HungerCheck.satiety(b, 10.0);
                    HungerCheck.withoutBeast(b);
                    GiftsCheck.skill(5);
                    List<ItemStack> thing = new ArrayList<>(List.of(new ItemStack(Items.IRON_AXE)));
                    thing.addAll(List.of(stack(Items.GRAVEL, 27)));
                    GiftsCheck.sack(b, thing.toArray(ItemStack[]::new));
                    chest(b);
                })
        ),
        new Check.Entry(
            "Инвентарь: выкидывает лишнее",
            "Дома у Бори нет. Инвентарь забит: гравий и кожа. В руке у тебя 2 железных слитка. Брось их Боре (Q), глядя на него.",
            "Выкидывает сбоку стак гравия, кожу не трогает. Говорит, что выкидывает лишнее, и подбирает слитки.",
            with -> HungerCheck.hunger(with, 10.0, b -> {
                List<ItemStack> thing = new ArrayList<>(List.of(stack(Items.GRAVEL, 26)));
                thing.add(new ItemStack(Items.LEATHER, 10));
                GiftsCheck.sack(b, thing.toArray(ItemStack[]::new));
                Inventory inventoryRef = with.you.getInventory();
                inventoryRef.setItem(inventoryRef.selected, new ItemStack(Items.IRON_INGOT, 2));
            })
        ),
        new Check.Entry(
            "Инвентарь: «Иди за мной», дом рядом",
            "«Иди за мной» нажата. Домик с пустым сундуком в 14 блоках. Инвентарь Бори забит гравием. Походи рядом с ним, не уходя далеко.",
            "Говорит, что забит, сбегает домой и догонит. Бежит к сундуку, кладёт гравий и возвращается к тебе.",
            with -> with.home(HOME).floor(HOME.getX() + 14, HOME.getZ(), 3).behindByYou().acrossPrep(1, b -> {
                HungerCheck.satiety(b, 10.0);
                HungerCheck.withoutBeast(b);
                GiftsCheck.sack(b, stack(Items.GRAVEL, 27));
                chest(b);
            })
        ),
        new Check.Entry(
            "Инвентарь: «Иди за мной», дом далеко",
            "«Иди за мной» нажата. Дома у Бори нет. Инвентарь забит гравием и кожей. Постой рядом с ним полминуты.",
            "Один раз говорит, что инвентарь забит и неплохо бы вернуться домой разгрузиться. Больше не повторяет.",
            with -> HungerCheck.hunger(with, 10.0, b -> {
                List<ItemStack> thing = new ArrayList<>(List.of(stack(Items.GRAVEL, 26)));
                thing.add(new ItemStack(Items.LEATHER, 10));
                GiftsCheck.sack(b, thing.toArray(ItemStack[]::new));
            }).behindByYou()
        )
    );

    private InventoryCheck() {
    }

    private static ItemStack[] stack(Item what, int howMany) {
        ItemStack[] thing = new ItemStack[howMany];

        for (int i = 0; i < howMany; i++) {
            thing[i] = new ItemStack(what, 64);
        }

        return thing;
    }

    private static ItemStack[] thing(Item a, int amountA, Item b, int amountB) {
        ItemStack[] thing = new ItemStack[amountA + amountB];

        for (int i = 0; i < amountA; i++) {
            thing[i] = new ItemStack(a);
        }

        for (int i = 0; i < amountB; i++) {
            thing[amountA + i] = new ItemStack(b);
        }

        return thing;
    }

    private static void chest(BoryaEntity b) {
        ServerLevel world3 = (ServerLevel)b.level();
        HomeMemory.Home home = b.home().home();
        if (home != null) {
            BlockPos where = new BlockPos(HOME.getX() + 1, home.lower(), HOME.getZ() - 1);
            world3.setBlock(where, Blocks.CHEST.defaultBlockState(), 3);
            Container boxN = Box.at(world3, where);
            if (boxN != null) {
                boxN.clearContent();
            }
        }
    }
}
