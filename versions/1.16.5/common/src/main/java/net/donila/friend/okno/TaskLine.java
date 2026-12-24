/*
 * Порт 1.21.1 -> 1.16.5 (yarn), сверено javap по Items:
 * - Items.GOAT_HORN (1.19+) и Items.SPYGLASS (1.17+) в 1.16.5 НЕТ:
 *   «ворчит на тебя» -> BELL (звучащий предмет, ближайший к рогу), «издали» -> ENDER_EYE (смотрящий предмет).
 *   Остальные иконки существуют в 1.16.5 без замен.
 * - ItemStack.copyWithCount(1) -> copy() + setCount(1) (хелпер один); ItemEntity.getItem -> getStack;
 *   getOffhandItem/getMainHandItem -> getOffHandStack/getMainHandStack.
 */
package net.donila.friend.okno;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Function;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.task.Crafts;
import net.minecraft.entity.ItemEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;

public final class TaskLine {
    public static final int WITHOUT = 0;
    public static final int HEART = 1;
    public static final int LIGHTNING = 2;
    private static final Map<String, TaskLine.Manner> DOES = taskLabels();

    private static Map<String, TaskLine.Manner> taskLabels() {
        Map<String, TaskLine.Manner> tasks = new LinkedHashMap<>();
        tasks.put("nothing to do", thing2("Ничего не делает", Items.CLOCK));
        tasks.put("дома", thing2("Дома", Items.OAK_DOOR));
        tasks.put("ходить за мной", thing2("Идёт за тобой", Items.COMPASS));
        tasks.put("добыть дерево", thing2("Рубит дерево для тебя", Items.OAK_LOG));
        tasks.put("Поесть", thing2("Ищет, что поесть", Items.COOKED_BEEF));
        tasks.put("спать", thing2("Спит", Items.RED_BED));
        tasks.put("нести кровать", thing2("Несёт кровать", Items.RED_BED));
        tasks.put("дерётся", thing2("Дерётся", Items.IRON_SWORD));
        tasks.put("враг атакует", thing2("Прячется от врага", Items.SHIELD));
        tasks.put("страх", thing2("Боится", Items.RABBIT_FOOT));
        tasks.put("грохот", thing2("Испугался грохота", Items.GUNPOWDER));
        tasks.put("укрыться", thing2("Прячется от дождя", Items.WATER_BUCKET));
        tasks.put("вылез из воды", thing2("Вылез из воды", Items.LILY_PAD));
        tasks.put("цветок", inLeftSide("Рассматривает цветок"));
        tasks.put("получил", inLeftSide("Рассматривает подарок"));
        tasks.put("рыба", inLeftSide("Рассматривает рыбу"));
        tasks.put("отдаёт обратно", inLeftSide("Отдаёт тебе вещь"));
        tasks.put("поднимает, что ты бросил", new TaskLine.Manner("Подбирает, что ты бросил", TaskLine::throwName3, 0));
        tasks.put("замурован", thing2("Выбирается из ловушки", Items.IRON_PICKAXE));
        tasks.put("уступает", thing2("Уступает тебе место", Items.OAK_PLANKS));
        // GOAT_HORN в 1.16.5 нет — звучащий предмет BELL
        tasks.put("ворчит на тебя", thing2("Ворчит на тебя", Items.BELL));
        tasks.put("сказать тебе", thing2("Хочет тебе что-то сказать", Items.WRITABLE_BOOK));
        // SPYGLASS в 1.16.5 нет — смотрящий предмет ENDER_EYE
        tasks.put("издали", thing2("Смотрит издали", Items.ENDER_EYE));
        tasks.put("разобрать стройку", thing2("Разбирает свою стройку", Items.COBBLESTONE));
        tasks.put("копает себе землю", thing2("Копает себе землю", Items.DIRT));
        tasks.put("рубит себе дерево", thing2("Рубит себе дерево", Items.OAK_LOG));
        tasks.put("делает топор", makes("Делает топор", Items.WOODEN_AXE));
        tasks.put("делает кирку", makes("Делает кирку", Items.WOODEN_PICKAXE));
        tasks.put("делает лопату", makes("Делает лопату", Items.WOODEN_SHOVEL));
        tasks.put("делает мотыгу", makes("Делает мотыгу", Items.WOODEN_HOE));
        tasks.put("делает меч", makes("Делает меч", Items.WOODEN_SWORD));
        tasks.put("идёт за камнем", thing2("Идёт за камнем", Items.COBBLESTONE));
        tasks.put("копает себе камень", thing2("Копает себе камень", Items.COBBLESTONE));
        tasks.put("просит булыжник", thing2("Просит булыжник", Items.COBBLESTONE));
        tasks.put("берёт булыжник из сундука", thing2("Берёт булыжник из сундука", Items.CHEST));
        tasks.put("берёт дерево из сундука", thing2("Берёт дерево из сундука", Items.CHEST));
        tasks.put("кладёт дерево в сундук", thing2("Кладёт дерево в сундук", Items.CHEST));
        tasks.put("берёт инструмент из сундука", thing2("Берёт инструмент из сундука", Items.CHEST));
        tasks.put("ставит верстак", thing2("Ставит верстак", Items.CRAFTING_TABLE));
        tasks.put("забирает свой верстак", thing2("Забирает свой верстак", Items.CRAFTING_TABLE));
        tasks.put("делает себе вещи", thing2("Делает себе вещи", Items.CRAFTING_TABLE));
        tasks.put("идёт за деревом", thing2("Идёт за деревом", Items.OAK_LOG));
        tasks.put("просит дерево", thing2("Просит дерево", Items.OAK_LOG));
        tasks.put("берёт железо из сундука", thing2("Берёт железо из сундука", Items.CHEST));
        tasks.put("берёт топливо из сундука", thing2("Берёт топливо из сундука", Items.CHEST));
        tasks.put("просит железо", thing2("Просит железо", Items.IRON_INGOT));
        tasks.put("ставит печку", thing2("Ставит печку", Items.FURNACE));
        tasks.put("плавит железо", thing2("Плавит железо", Items.FURNACE));
        tasks.put("просит вернуть", thing2("Просит вернуть своё", Items.FURNACE));
        tasks.put("подбирает своё у печки", thing2("Подбирает своё у печки", Items.FURNACE));
        tasks.put("забирает свою печку", thing2("Забирает свою печку", Items.FURNACE));
        tasks.put("делает нагрудник", makes("Делает нагрудник", Items.IRON_CHESTPLATE));
        tasks.put("делает поножи", makes("Делает поножи", Items.IRON_LEGGINGS));
        tasks.put("делает ботинки", makes("Делает ботинки", Items.IRON_BOOTS));
        tasks.put("делает шлем", makes("Делает шлем", Items.IRON_HELMET));
        tasks.put("делает щит", makes("Делает щит", Items.SHIELD));
        tasks.put("берёт блоки из сундука", thing2("Берёт блоки из сундука", Items.CHEST));
        tasks.put("кладёт лишние блоки в сундук", thing2("Кладёт лишние блоки в сундук", Items.CHEST));
        tasks.put("собирает саженцы", thing2("Собирает саженцы", Items.OAK_SAPLING));
        tasks.put("кладёт саженцы в сундук", thing2("Кладёт саженцы в сундук", Items.CHEST));
        tasks.put("берёт саженцы из сундука", thing2("Берёт саженцы из сундука", Items.CHEST));
        tasks.put("сажает рощу", thing2("Сажает рощу", Items.OAK_SAPLING));
        tasks.put("идёт домой", thing2("Идёт домой", Items.OAK_DOOR));
        tasks.put("ждёт у входа", thing2("Ждёт тебя у входа", Items.TORCH));
        tasks.put("в своей шахте", thing2("В своей шахте", Items.IRON_PICKAXE));
        tasks.put("обморок", new TaskLine.Manner("В обмороке", b -> ItemStack.EMPTY, 2));
        tasks.put("без сознания", new TaskLine.Manner("Без сознания", b -> ItemStack.EMPTY, 1));
        tasks.put("грустит о кирке хозяйки", withoutIcon("Грустит о кирке хозяйки"));
        tasks.put("ценное", withoutIcon("Ценное"));
        tasks.put("за подарком на ходу", withoutIcon("За подарком на ходу"));
        tasks.put("играет с кристаллами", withoutIcon("Играет с кристаллами"));
        tasks.put("инструмент", withoutIcon("Инструмент"));
        tasks.put("после сна в шахте", withoutIcon("После сна в шахте"));
        tasks.put("прислушивается", withoutIcon("Прислушивается"));
        tasks.put("просит кусочек", withoutIcon("Просит кусочек"));
        tasks.put("просится с тобой в шахту", withoutIcon("Просится с тобой в шахту"));
        tasks.put("просится в шахту", withoutIcon("Просится в шахту"));
        tasks.put("просится тренироваться", withoutIcon("Просится тренироваться"));
        tasks.put("разглядывает", withoutIcon("Разглядывает"));
        tasks.put("идёт разгрузиться", withoutIcon("Идёт разгрузиться"));
        tasks.put("кладёт лишнее в сундук", withoutIcon("Кладёт лишнее в сундук"));
        tasks.put("тушится", withoutIcon("Тушится"));
        tasks.put("учится копать", withoutIcon("Учится копать"));
        tasks.put("рвёт ягоды", withoutIcon("Рвёт ягоды"));
        tasks.put("помогает на грядках", thing2("Помогает на грядках", Items.IRON_HOE));
        tasks.put("помогает разводить зверей", thing2("Помогает разводить зверей", Items.WHEAT));
        return Collections.unmodifiableMap(tasks);
    }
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
        return new TaskLine.Manner(lines, b -> one(b.getOffHandStack()), 0);
    }

    private static TaskLine.Manner makes(String lines, Item usually) {
        return new TaskLine.Manner(lines, b -> {
            ItemStack what = b.tasks().current() instanceof Crafts m ? m.master() : ItemStack.EMPTY;
            return what.isEmpty() ? new ItemStack(usually) : one(what);
        }, 0);
    }

    /* ItemStack.copyWithCount(1) в 1.16.5 нет: копия + setCount. */
    private static ItemStack one(ItemStack thing2) {
        ItemStack copies = thing2.copy();
        copies.setCount(1);
        return copies;
    }

    private static ItemStack throwName3(BoryaEntity b) {
        ItemEntity e = b.throwMe();
        return e != null && e.isAlive() ? one(e.getStack()) : one(b.getMainHandStack());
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