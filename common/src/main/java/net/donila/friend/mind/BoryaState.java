package net.donila.friend.mind;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.donila.friend.diary.Diary;
import net.donila.friend.diary.Where;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.home.HomeMemory;
import net.donila.friend.meter.Meters;
import net.donila.friend.meter.Tiredness;
import net.donila.friend.module.FriendModules;
import net.donila.friend.module.SeasonAccess;
import net.donila.friend.perception.Weather;
import net.donila.friend.task.Eat;
import net.donila.friend.task.Foe;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/**
 * Снимок того, что Боря сейчас чувствует и видит вокруг, — чтобы модель в чате и в репликах
 * на события знала больше, чем просто текст события.
 */
public final class BoryaState {
    private static final int MEMORY_ENTRIES = 5;

    private BoryaState() {
    }

    /** Текстовый блок о состоянии Бори и игрока для системного промпта. */
    public static String describe(BoryaEntity who, Player player, boolean english) {
        if (who == null) {
            return "";
        }
        List<String> lines = new ArrayList<>();
        try {
            health(who, lines, english);
            meters(who, lines, english);
            mood(who, player, lines, english);
            doing(who, lines, english);
            world(who, player, lines, english);
            inventory(who, lines, english);
            player(who, player, lines, english);
        } catch (RuntimeException trouble) {
            // Состояние — подсказка, а не обязательная часть запроса: не роняем реплику из-за ошибки.
        }
        if (lines.isEmpty()) {
            return "";
        }
        StringBuilder out = new StringBuilder();
        for (String line : lines) {
            if (line != null && !line.isBlank()) {
                out.append("- ").append(line).append('\n');
            }
        }
        return out.toString().strip();
    }

    /** Последние записи дневника Бори (что запомнилось). */
    public static String memory(BoryaEntity who, boolean english) {
        if (who == null) {
            return "";
        }
        try {
            List<Diary.Entry> entries = who.diary().all(who.level().getGameTime());
            if (entries.isEmpty()) {
                return "";
            }
            StringBuilder out = new StringBuilder();
            int count = 0;
            for (Diary.Entry entry : entries) {
                if (count >= MEMORY_ENTRIES) {
                    break;
                }
                String detail = entry.detail() == null ? "" : entry.detail().strip();
                String what = entry.what() == null ? "" : entry.what().strip();
                String line = detail.isEmpty() ? what : (what.isEmpty() ? detail : what + ": " + detail);
                if (line.isEmpty()) {
                    continue;
                }
                out.append("- ").append(line).append('\n');
                count++;
            }
            return out.toString().strip();
        } catch (RuntimeException trouble) {
            return "";
        }
    }

    private static void health(BoryaEntity who, List<String> lines, boolean english) {
        float hp = who.getHealth();
        float max = Math.max(1.0F, who.getMaxHealth());
        String shape = hp <= max * 0.25F
            ? (english ? "barely standing" : "еле держится")
            : hp <= max * 0.5F
                ? (english ? "hurt" : "ранен")
                : hp < max
                    ? (english ? "a bit scratched" : "поцарапан")
                    : (english ? "healthy" : "здоров");
        lines.add((english ? "health: " : "здоровье: ") + number(hp) + "/" + number(max) + " (" + shape + ")");
    }

    private static void meters(BoryaEntity who, List<String> lines, boolean english) {
        Meters meters = who.meters();
        double satiety = meters == null ? 0.0 : meters.value(Meters.SATIETY);
        double energy = meters == null ? 0.0 : meters.value(Meters.ENERGY);
        double relations = meters == null ? 0.0 : meters.value(Meters.RELATIONS);
        double attention = meters == null ? 0.0 : meters.value(Meters.ATTENTION);

        String satietyShape = satiety < 2.0
            ? (english ? "very hungry" : "очень голоден")
            : satiety < 5.0
                ? (english ? "hungry" : "голоден")
                : satiety < 7.0
                    ? (english ? "could eat" : "не прочь поесть")
                    : (english ? "full" : "сыт");
        lines.add((english ? "satiety: " : "сытость: ") + number(satiety) + "/10 (" + satietyShape + ")");

        String energyShape;
        if (Tiredness.withoutStrength(who)) {
            energyShape = english ? "out of strength" : "без сил";
        } else if (Tiredness.tired(who)) {
            energyShape = english ? "tired" : "устал";
        } else if (Tiredness.rested(who) || energy < 5.0) {
            energyShape = english ? "not fully rested" : "не отдохнул";
        } else {
            energyShape = english ? "energetic" : "бодр";
        }
        lines.add((english ? "energy: " : "энергия: ") + number(energy) + "/10 (" + energyShape + ")");

        double food = 0.0;
        try {
            food = Eat.stock(who);
        } catch (RuntimeException ignored) {
        }
        if (food > 0.0) {
            lines.add(english
                ? "food in your bag: enough for about " + number(food) + " satiety"
                : "еды с собой: примерно на " + number(food) + " сытости");
        } else {
            lines.add(english ? "food in your bag: none" : "еды с собой нет");
        }

        String relationsShape = relations >= 8.0
            ? (english ? "very attached" : "очень привязан")
            : relations >= 6.0
                ? (english ? "friendly" : "дружелюбен")
                : relations >= 4.0
                    ? (english ? "calm" : "ровно")
                    : relations >= 2.0
                        ? (english ? "wary" : "насторожен")
                        : (english ? "cold" : "холоден");
        lines.add((english ? "attitude to the player: " : "отношение к игроку: ")
            + number(relations) + "/10 (" + relationsShape + ")");

        String attentionShape = attention >= 7.0
            ? (english ? "craves attention" : "очень хочет внимания")
            : attention >= 4.0
                ? (english ? "would like some attention" : "хочет внимания")
                : (english ? "fine on your own" : "сам по себе");
        lines.add((english ? "wish for attention: " : "желание внимания: ")
            + number(attention) + "/10 (" + attentionShape + ")");
    }

    private static void mood(BoryaEntity who, Player player, List<String> lines, boolean english) {
        List<String> mood = new ArrayList<>();
        if (who.isSleeping()) {
            mood.add(english ? "sleeping" : "спит");
        }
        if (who.inFaint()) {
            mood.add(english ? "passed out" : "в обмороке");
        }
        if (who.isOnFire()) {
            mood.add(english ? "on fire!" : "горит!");
        }
        if (who.isInWater() || (who.water() != null && who.water().wet3())) {
            mood.add(who.isInWater() ? (english ? "in the water" : "в воде") : (english ? "wet" : "мокрый"));
        }
        if (who.angry()) {
            mood.add(english ? "angry at you" : "злится на тебя");
        }
        if (who.poutsOnPrep(player)) {
            mood.add(english ? "sulking at you" : "дуется на тебя");
        }
        if (who.fightHimNow()) {
            mood.add(english ? "fighting you" : "дерётся с тобой");
        } else if (who.getTarget() != null) {
            mood.add(english ? "in a fight" : "в бою");
        }
        if (who.runsAwayNow()) {
            mood.add(english ? "running away" : "убегает");
        }
        try {
            if (Foe.nearbyDangerous(who)) {
                mood.add(english ? "danger nearby" : "рядом опасность");
            }
        } catch (RuntimeException ignored) {
        }
        if (mood.isEmpty()) {
            mood.add(english ? "calm" : "спокоен");
        }
        lines.add((english ? "mood: " : "настроение: ") + String.join(", ", mood));
    }

    private static void doing(BoryaEntity who, List<String> lines, boolean english) {
        String what = "";
        try {
            if (who.tasks() != null) {
                what = who.tasks().now();
            }
        } catch (RuntimeException ignored) {
        }
        if (what == null || what.isBlank() || "—".equals(what)) {
            what = english ? "nothing in particular" : "ничем особенным";
        }
        lines.add((english ? "busy with: " : "занят: ") + what);
    }

    private static void world(BoryaEntity who, Player player, List<String> lines, boolean english) {
        long dayTime = Math.floorMod(who.level().getDayTime(), 24000L);
        lines.add((english ? "time of day: " : "время суток: ") + timeOfDay(dayTime, english));

        String season = season(who);
        if (season != null && !season.isBlank()) {
            lines.add((english ? "season: " : "сезон: ") + seasonLabel(season, english));
        }

        lines.add((english ? "weather: " : "погода: ") + weather(who, english));

        String dimension = dimension(who, english);
        BlockPos feet = who.blockPosition();
        boolean underground = false;
        try {
            if (who.level() instanceof ServerLevel server) {
                underground = Where.underGround(server, feet);
            }
        } catch (RuntimeException ignored) {
        }
        String place = dimension + ", " + (underground
            ? (english ? "underground" : "под землёй")
            : (english ? "on the surface" : "на поверхности"));
        lines.add((english ? "place: " : "место: ") + place);

        try {
            HomeMemory.Home home = who.home() == null ? null : who.home().home();
            if (home == null) {
                lines.add(english ? "home: none yet" : "дом: пока нет");
            } else {
                double distance = Math.hypot(who.getX() - home.x(), who.getZ() - home.z());
                String tier = tier(home, english);
                String near = distance <= 16.0
                    ? (english ? ", you are at home" : ", ты дома")
                    : "";
                lines.add((english ? "home: " : "дом: ") + tier + ", about "
                    + Math.round(distance) + (english ? " blocks away" : " бл.") + near);
            }
        } catch (RuntimeException ignored) {
        }

        ItemStack hand = who.getMainHandItem();
        String held = hand == null || hand.isEmpty()
            ? (english ? "empty" : "пусто")
            : hand.getHoverName().getString();
        lines.add((english ? "holding in paw: " : "в лапе: ") + held);
    }

    private static void inventory(BoryaEntity who, List<String> lines, boolean english) {
        java.util.Map<String, Integer> counts = new java.util.LinkedHashMap<>();
        try {
            net.minecraft.world.Container bag = who.bag();
            if (bag != null) {
                for (int i = 0; i < bag.getContainerSize(); i++) {
                    ItemStack stack = bag.getItem(i);
                    if (stack != null && !stack.isEmpty()) {
                        counts.merge(stack.getHoverName().getString(), stack.getCount(), Integer::sum);
                    }
                }
            }
        } catch (RuntimeException ignored) {
        }
        if (counts.isEmpty()) {
            lines.add(english ? "in your bag: nothing" : "в сумке: пусто");
        } else {
            List<String> parts = new ArrayList<>();
            int shown = 0;
            for (java.util.Map.Entry<String, Integer> entry : counts.entrySet()) {
                if (shown >= 24) {
                    break;
                }
                parts.add(entry.getKey() + " ×" + entry.getValue());
                shown++;
            }
            String tail = counts.size() > shown
                ? (english ? ", and " + (counts.size() - shown) + " more kinds" : ", и ещё " + (counts.size() - shown) + " вида")
                : "";
            lines.add((english ? "in your bag: " : "в сумке: ") + String.join(", ", parts) + tail);
        }

        List<String> worn = new ArrayList<>();
        try {
            for (net.minecraft.world.entity.EquipmentSlot slot : new net.minecraft.world.entity.EquipmentSlot[]{
                net.minecraft.world.entity.EquipmentSlot.HEAD,
                net.minecraft.world.entity.EquipmentSlot.CHEST,
                net.minecraft.world.entity.EquipmentSlot.LEGS,
                net.minecraft.world.entity.EquipmentSlot.FEET
            }) {
                ItemStack stack = who.getItemBySlot(slot);
                if (stack != null && !stack.isEmpty()) {
                    worn.add(stack.getHoverName().getString());
                }
            }
        } catch (RuntimeException ignored) {
        }
        if (!worn.isEmpty()) {
            lines.add((english ? "wearing: " : "надето: ") + String.join(", ", worn));
        }
    }

    private static void player(BoryaEntity who, Player player, List<String> lines, boolean english) {
        if (player == null) {
            return;
        }
        List<String> parts = new ArrayList<>();
        parts.add(healthText(player.getHealth(), player.getMaxHealth(), english));
        parts.add((english ? "food " : "сытость ") + player.getFoodData().getFoodLevel() + "/20");
        if (player.level().dimension() != who.level().dimension()) {
            parts.add(english ? "in another dimension" : "в другом измерении");
        } else {
            long distance = Math.round(player.distanceTo(who));
            parts.add(english ? distance + " blocks away" : "в " + distance + " бл. от тебя");
        }
        if (player.isSleeping()) {
            parts.add(english ? "sleeping" : "спит");
        }
        if (player.isSpectator()) {
            parts.add(english ? "spectator" : "наблюдатель");
        }
        lines.add((english ? "player " : "игрок ") + player.getName().getString() + ": " + String.join(", ", parts));
    }

    private static String healthText(float hp, float max, boolean english) {
        float top = Math.max(1.0F, max);
        String word = hp <= top * 0.25F
            ? (english ? "barely alive" : "еле живой")
            : hp <= top * 0.5F
                ? (english ? "hurt" : "ранен")
                : (english ? "healthy" : "здоров");
        return (english ? "health " : "здоровье ") + number(hp) + "/" + number(top) + " (" + word + ")";
    }

    private static String timeOfDay(long dayTime, boolean english) {
        if (dayTime < 1000L) {
            return english ? "dawn" : "рассвет";
        }
        if (dayTime < 6000L) {
            return english ? "morning" : "утро";
        }
        if (dayTime < 11000L) {
            return english ? "day" : "день";
        }
        if (dayTime < 13000L) {
            return english ? "sunset" : "закат";
        }
        if (dayTime < 23000L) {
            return english ? "night" : "ночь";
        }
        return english ? "before dawn" : "предрассветный час";
    }

    private static String season(BoryaEntity who) {
        try {
            if (!FriendModules.enabled("sereneseasons")) {
                return null;
            }
            SeasonAccess.Calendar calendar = SeasonAccess.calendar(
                who.level(), who.level().dimension(), who.level().getGameTime(), false
            );
            return calendar == null ? null : calendar.season;
        } catch (RuntimeException | LinkageError ignored) {
            return null;
        }
    }

    private static String seasonLabel(String season, boolean english) {
        return switch (season) {
            case "SPRING" -> english ? "spring" : "весна";
            case "SUMMER" -> english ? "summer" : "лето";
            case "AUTUMN" -> english ? "autumn" : "осень";
            case "WINTER" -> english ? "winter" : "зима";
            case "DRY" -> english ? "dry season" : "сухой сезон";
            case "WET" -> english ? "wet season" : "сезон дождей";
            default -> season;
        };
    }

    private static String weather(BoryaEntity who, boolean english) {
        try {
            Weather.Summary summary = who.weather() == null ? null : who.weather().now2();
            if (summary == null) {
                return english ? "unknown" : "непонятно";
            }
            String what = switch (summary.what()) {
                case CLEARLY -> english ? "clear" : "ясно";
                case RAIN -> english ? "rain" : "дождь";
                case STORM -> english ? "thunderstorm" : "гроза";
                case SNOW -> english ? "snow" : "снег";
            };
            return switch (summary.where()) {
                case NO -> what;
                case ON_PREP_HIM_LOC -> what + (english ? ", raining right on you" : ", льёт прямо на тебя");
                case SHELTERED -> what + (english ? ", you are in shelter under " : ", ты в укрытии под ")
                    + roof(summary.than(), english);
                case NEARBY -> what + (english
                    ? ", nearby ~" + Math.round(summary.far()) + " blocks away"
                    : ", рядом, ~" + Math.round(summary.far()) + " бл.");
            };
        } catch (RuntimeException trouble) {
            return english ? "unknown" : "непонятно";
        }
    }

    private static String roof(Weather.Roof roof, boolean english) {
        return switch (roof) {
            case ROOF -> english ? "a roof" : "крышей";
            case LEAF -> english ? "leaves" : "листвой";
            case WATER -> english ? "water" : "водой";
            case NO -> english ? "something" : "чем-то";
        };
    }

    private static String dimension(BoryaEntity who, boolean english) {
        String path = who.level().dimension().location().getPath();
        return switch (path) {
            case "overworld" -> english ? "Overworld" : "обычный мир";
            case "the_nether" -> english ? "Nether" : "Нижний мир";
            case "the_end" -> english ? "The End" : "Край";
            default -> path;
        };
    }

    private static String tier(HomeMemory.Home home, boolean english) {
        if (home.tier() == null) {
            return english ? "home" : "дом";
        }
        return switch (home.tier()) {
            case BUILDING -> english ? "just a building" : "просто постройка";
            case SHACK -> english ? "a shack" : "времянка";
            case ALMOST_HOME -> english ? "almost a home" : "почти дом";
            case HOME -> english ? "a home" : "дом";
        };
    }

    private static String number(double value) {
        return String.format(Locale.ROOT, "%.1f", value);
    }
}
