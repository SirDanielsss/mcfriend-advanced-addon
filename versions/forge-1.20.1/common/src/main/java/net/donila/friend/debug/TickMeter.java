package net.donila.friend.debug;

import net.donila.friend.McFriend;
import net.minecraft.server.MinecraftServer;

public final class TickMeter {
    private static final double BUDGET_MS = 50.0;
    private static final double LOUD_MS = 25.0;
    private static final double CEILING_MS = 25.0;
    private static double afterMs = 5.0;
    private static final double EASE = 0.1;
    private static long searchEnded;
    private static long began;
    private static double searchMs;
    private static int searches;
    // Не чаще одной строки в REPORT_EVERY_NS: на сервере с десятками модов растянутых
    // тиков бывают сотни в минуту. Пропущенные считаются и попадают в следующую строку.
    private static final long REPORT_EVERY_NS = 10000000000L;
    private static long lastReport;
    private static int heldStalls;
    private static int heldOurs;
    private static double heldWorstMs;

    private TickMeter() {
    }

    public static void searched(double ms) {
        searchMs += ms;
        searches++;
        searchEnded = System.nanoTime();
    }

    public static double spent() {
        return (System.nanoTime() - began) / 1000000.0;
    }

    public static double spare() {
        return 25.0 - spent() - afterMs;
    }

    public static void begin(MinecraftServer server) {
        began = System.nanoTime();
    }

    public static void end(MinecraftServer server) {
        long now = System.nanoTime();
        double ms = (now - began) / 1000000.0;
        if (searches > 0 && searchEnded > began) {
            double after = (now - searchEnded) / 1000000.0;
            afterMs = afterMs + (after - afterMs) * 0.1;
        }

        double theirs = ms - searchMs;
        boolean reportDue = lastReport == 0L || now - lastReport >= REPORT_EVERY_NS;
        // Тик растянулся, только если он длиннее нормы. Правило LOUD_MS не повод для строки,
        // а ответ на вопрос «кто виноват»: если без поиска пути тик занял LOUD_MS и больше,
        // время съела игра и другие моды, иначе — наш поиск пути.
        if (ms >= BUDGET_MS) {
            boolean gameToBlame = theirs >= LOUD_MS;
            if (reportDue) {
                McFriend.LOGGER
                    .warn(
                        "ТИК РАСТЯНУЛСЯ: {} мс (норма {}) | поиск пути {} мс за {} раз | виноват {}{}",
                        new Object[]{
                            String.format("%.1f", ms),
                            String.format("%.0f", BUDGET_MS),
                            String.format("%.1f", searchMs),
                            searches,
                            gameToBlame ? "НЕ МЫ — игра" : "мы, и это перебор",
                            heldStalls > 0 ? " | " + heldSummary(now) : ""
                        }
                    );
                markReported(now);
            } else {
                heldStalls++;
                if (!gameToBlame) {
                    heldOurs++;
                }
                heldWorstMs = Math.max(heldWorstMs, ms);
            }
        } else if (heldStalls > 0 && reportDue) {
            McFriend.LOGGER.warn("ТИК РАСТЯНУЛСЯ, итог: {}", heldSummary(now));
            markReported(now);
        }

        searchMs = 0.0;
        searches = 0;
    }

    private static String heldSummary(long now) {
        return String.format(
            "ещё %d таких без отдельной строки за %.0f с, худший %.1f мс, из них по нашей вине %d",
            heldStalls,
            (now - lastReport) / 1000000000.0,
            heldWorstMs,
            heldOurs
        );
    }

    private static void markReported(long now) {
        lastReport = now;
        heldStalls = 0;
        heldOurs = 0;
        heldWorstMs = 0.0;
    }
}
