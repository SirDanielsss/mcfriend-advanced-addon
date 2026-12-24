package net.donila.friend.okno;

import java.util.Map;
import java.util.function.Function;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.task.Task;
import net.donila.friend.task.Crafts;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public final class TaskLine {
    public static final int WITHOUT = 0;
    public static final int HEART = 1;
    public static final int LIGHTNING = 2;
    private static final Map<String, TaskLine.Manner> DOES = Map.ofEntries(
        Map.entry("nothing to do", thing2("Ничего не делает", Items.CLOCK)),
        Map.entry("дома", thing2("Дома", Items.OAK_DOOR)),
        Map.entry("ходить за мной", thing2("Идёт за тобой", Items.COMPASS)),
        Map.entry("добыть дерево", thing2("Рубит дерево для тебя", Items.OAK_LOG)),
        Map.entry("Поесть", thing2("Ищет, что поесть", Items.COOKED_BEEF)),
        Map.entry("спать", thing2("Спит", Items.RED_BED)),
        Map.entry("нести кровать", thing2("Несёт кровать", Items.RED_BED)),
        Map.entry("дерётся", thing2("Дерётся", Items.IRON_SWORD)),
        Map.entry("враг атакует", thing2("Прячется от врага", Items.SHIELD)),
        Map.entry("страх", thing2("Боится", Items.RABBIT_FOOT)),
        Map.entry("грохот", thing2("Испугался грохота", Items.GUNPOWDER)),
        Map.entry("укрыться", thing2("Прячется от дождя", Items.WATER_BUCKET)),
        Map.entry("вылез из воды", thing2("Вылез из воды", Items.LILY_PAD)),
        Map.entry("цветок", inLeftSide("Рассматривает цветок")),
        Map.entry("получил", inLeftSide("Рассматривает подарок")),
        Map.entry("рыба", inLeftSide("Рассматривает рыбу")),
        Map.entry("отдаёт обратно", inLeftSide("Отдаёт тебе вещь")),
        Map.entry("поднимает, что ты бросил", new TaskLine.Manner("Подбирает, что ты бросил", TaskLine::throwName3, 0)),
        Map.entry("замурован", thing2("Выбирается из ловушки", Items.IRON_PICKAXE)),
        Map.entry("уступает", thing2("Уступает тебе место", Items.OAK_PLANKS)),
        Map.entry("ворчит на тебя", thing2("Ворчит на тебя", Items.GOAT_HORN)),
        Map.entry("сказать тебе", thing2("Хочет тебе что-то сказать", Items.WRITABLE_BOOK)),
        Map.entry("издали", thing2("Смотрит издали", Items.SPYGLASS)),
        Map.entry("разобрать стройку", thing2("Разбирает свою стройку", Items.COBBLESTONE)),
        Map.entry("копает себе землю", thing2("Копает себе землю", Items.DIRT)),
        Map.entry("рубит себе дерево", thing2("Рубит себе дерево", Items.OAK_LOG)),
        Map.entry("делает топор", makes("Делает топор", Items.WOODEN_AXE)),
        Map.entry("делает кирку", makes("Делает кирку", Items.WOODEN_PICKAXE)),
        Map.entry("делает лопату", makes("Делает лопату", Items.WOODEN_SHOVEL)),
        Map.entry("делает мотыгу", makes("Делает мотыгу", Items.WOODEN_HOE)),
        Map.entry("делает меч", makes("Делает меч", Items.WOODEN_SWORD)),
        Map.entry("идёт за камнем", thing2("Идёт за камнем", Items.COBBLESTONE)),
        Map.entry("копает себе камень", thing2("Копает себе камень", Items.COBBLESTONE)),
        Map.entry("просит булыжник", thing2("Просит булыжник", Items.COBBLESTONE)),
        Map.entry("берёт булыжник из сундука", thing2("Берёт булыжник из сундука", Items.CHEST)),
        Map.entry("берёт дерево из сундука", thing2("Берёт дерево из сундука", Items.CHEST)),
        Map.entry("кладёт дерево в сундук", thing2("Кладёт дерево в сундук", Items.CHEST)),
        Map.entry("берёт инструмент из сундука", thing2("Берёт инструмент из сундука", Items.CHEST)),
        Map.entry("ставит верстак", thing2("Ставит верстак", Items.CRAFTING_TABLE)),
        Map.entry("забирает свой верстак", thing2("Забирает свой верстак", Items.CRAFTING_TABLE)),
        Map.entry("делает себе вещи", thing2("Делает себе вещи", Items.CRAFTING_TABLE)),
        Map.entry("идёт за деревом", thing2("Идёт за деревом", Items.OAK_LOG)),
        Map.entry("просит дерево", thing2("Просит дерево", Items.OAK_LOG)),
        Map.entry("берёт железо из сундука", thing2("Берёт железо из сундука", Items.CHEST)),
        Map.entry("берёт топливо из сундука", thing2("Берёт топливо из сундука", Items.CHEST)),
        Map.entry("просит железо", thing2("Просит железо", Items.IRON_INGOT)),
        Map.entry("ставит печку", thing2("Ставит печку", Items.FURNACE)),
        Map.entry("плавит железо", thing2("Плавит железо", Items.FURNACE)),
        Map.entry("просит вернуть", thing2("Просит вернуть своё", Items.FURNACE)),
        Map.entry("подбирает своё у печки", thing2("Подбирает своё у печки", Items.FURNACE)),
        Map.entry("забирает свою печку", thing2("Забирает свою печку", Items.FURNACE)),
        Map.entry("делает нагрудник", makes("Делает нагрудник", Items.IRON_CHESTPLATE)),
        Map.entry("делает поножи", makes("Делает поножи", Items.IRON_LEGGINGS)),
        Map.entry("делает ботинки", makes("Делает ботинки", Items.IRON_BOOTS)),
        Map.entry("делает шлем", makes("Делает шлем", Items.IRON_HELMET)),
        Map.entry("делает щит", makes("Делает щит", Items.SHIELD)),
        Map.entry("берёт блоки из сундука", thing2("Берёт блоки из сундука", Items.CHEST)),
        Map.entry("кладёт лишние блоки в сундук", thing2("Кладёт лишние блоки в сундук", Items.CHEST)),
        Map.entry("собирает саженцы", thing2("Собирает саженцы", Items.OAK_SAPLING)),
        Map.entry("кладёт саженцы в сундук", thing2("Кладёт саженцы в сундук", Items.CHEST)),
        Map.entry("берёт саженцы из сундука", thing2("Берёт саженцы из сундука", Items.CHEST)),
        Map.entry("сажает рощу", thing2("Сажает рощу", Items.OAK_SAPLING)),
        Map.entry("идёт домой", thing2("Идёт домой", Items.OAK_DOOR)),
        Map.entry("домой пешком", thing2("Идёт домой пешком", Items.COMPASS)),
        Map.entry("ведёт домой", thing2("Ведёт тебя домой", Items.COMPASS)),
        Map.entry("добывает руду", thing2("Добывает руду", Items.RAW_IRON)),
        Map.entry("показывает руду", thing2("Показывает руду", Items.RAW_IRON)),
        Map.entry("подбирает твою руду", thing2("Подбирает руду", Items.RAW_IRON)),
        Map.entry("отдаёт твою руду", thing2("Отдаёт руду", Items.RAW_IRON)),
        Map.entry("отдаёт свою руду", thing2("Отдаёт руду", Items.RAW_IRON)),
        Map.entry("кладёт руду в сундук", thing2("Кладёт руду в сундук", Items.CHEST)),
        Map.entry("ждёт у входа", thing2("Ждёт тебя у входа", Items.TORCH)),
        Map.entry("в своей шахте", thing2("В своей шахте", Items.IRON_PICKAXE)),
        Map.entry("подготовка к шахте", thing2("Готовится к шахте", Items.TORCH)),
        Map.entry("обморок", new TaskLine.Manner("В обмороке", b -> ItemStack.EMPTY, 2)),
        Map.entry("без сознания", new TaskLine.Manner("Без сознания", b -> ItemStack.EMPTY, 1)),
        Map.entry("грустит о кирке хозяйки", withoutIcon("Грустит о кирке хозяйки")),
        Map.entry("ценное", withoutIcon("Ценное")),
        Map.entry("за подарком на ходу", withoutIcon("За подарком на ходу")),
        Map.entry("играет с кристаллами", withoutIcon("Играет с кристаллами")),
        Map.entry("инструмент", withoutIcon("Инструмент")),
        Map.entry("после сна в шахте", withoutIcon("После сна в шахте")),
        Map.entry("прислушивается", withoutIcon("Прислушивается")),
        Map.entry("просит кусочек", withoutIcon("Просит кусочек")),
        Map.entry("просится с тобой в шахту", withoutIcon("Просится с тобой в шахту")),
        Map.entry("просится в шахту", withoutIcon("Просится в шахту")),
        Map.entry("просится тренироваться", withoutIcon("Просится тренироваться")),
        Map.entry("разглядывает", withoutIcon("Разглядывает")),
        Map.entry("идёт разгрузиться", withoutIcon("Идёт разгрузиться")),
        Map.entry("кладёт лишнее в сундук", withoutIcon("Кладёт лишнее в сундук")),
        Map.entry("тушится", withoutIcon("Тушится")),
        Map.entry("учится копать", withoutIcon("Учится копать")),
        Map.entry("рвёт ягоды", withoutIcon("Рвёт ягоды")),
        Map.entry("помогает на грядках", thing2("Помогает на грядках", Items.IRON_HOE)),
        Map.entry("помогает разводить зверей", thing2("Помогает разводить зверей", Items.WHEAT))
    );
    private static final TaskLine.Manner COMMAND_ORDER = thing2("Выполняет приказ", Items.MAP);
    private static final TaskLine.Manner NOTHING = DOES.get("nothing to do");

    private TaskLine() {
    }

    private static TaskLine.Manner thing2(String lines, Item what) {
        return new TaskLine.Manner(lines, b -> new ItemStack(what), 0);
    }

    /** Дело без значка: то же, что показывается для незнакомого дела, но с переводимой строкой. */
    private static TaskLine.Manner withoutIcon(String lines) {
        return new TaskLine.Manner(lines, b -> ItemStack.EMPTY, 0);
    }

    private static TaskLine.Manner inLeftSide(String lines) {
        return new TaskLine.Manner(lines, b -> b.getOffhandItem().copyWithCount(1), 0);
    }

    private static TaskLine.Manner makes(String lines, Item usually) {
        return new TaskLine.Manner(lines, b -> {
            ItemStack what = b.tasks().current() instanceof Crafts m ? m.master() : ItemStack.EMPTY;
            return what.isEmpty() ? new ItemStack(usually) : what.copyWithCount(1);
        }, 0);
    }

    private static ItemStack throwName3(BoryaEntity b) {
        ItemEntity e = b.throwMe();
        return e != null && e.isAlive() ? e.getItem().copyWithCount(1) : b.getMainHandItem().copyWithCount(1);
    }

    public static TaskLine.Task from(BoryaEntity b) {
        net.donila.friend.task.Task task2 = b.tasks().current();
        TaskLine.Manner how = b.ordered() ? COMMAND_ORDER : (task2 == null ? NOTHING : DOES.get(task2.name()));
        if (how == null) {
            String name = task2.name();
            return new TaskLine.Task(name.isEmpty() ? NOTHING.lines() : Character.toUpperCase(name.charAt(0)) + name.substring(1), ItemStack.EMPTY, 0);
        } else {
            return new TaskLine.Task(how.lines(), how.icon().apply(b), how.special2());
        }
    }

    public record Task(String lines, ItemStack icon, int special2) {
    }

    private record Manner(String lines, Function<BoryaEntity, ItemStack> icon, int special2) {
    }
}
