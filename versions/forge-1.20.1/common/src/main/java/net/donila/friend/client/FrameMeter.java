package net.donila.friend.client;

import net.donila.friend.platform.Client;

import net.donila.friend.platform.Platform;

import net.donila.friend.platform.ClientOnly;

import net.donila.friend.McFriend;

@ClientOnly
public final class FrameMeter {
    private static final double LOUD_MS = 40.0;
    private static final double AWFUL_MS = 100.0;
    private static final long WINDOW_NS = 60000000000L;
    private static long previous;
    private static long windowBegan;
    private static int stalls;
    private static double worst;
    private static final long LINE_EVERY_NS = 10000000000L;
    private static long lastLine;
    private static int awful;

    private FrameMeter() {
    }

    public static void frame(Client.WorldRender context) {
        long now = System.nanoTime();
        if (previous != 0L && now - previous <= 1000000000L) {
            double ms = (now - previous) / 1000000.0;
            previous = now;
            // Кадры от LOUD_MS только считаются для итога за минуту. Отдельной строкой — лишь
            // заметные глазу (от AWFUL_MS) и не чаще раза в LINE_EVERY_NS, иначе при слабом
            // ПК или тяжёлой сборке модов лог забивается сотнями строк.
            if (ms >= LOUD_MS) {
                stalls++;
                worst = Math.max(worst, ms);
                if (ms >= AWFUL_MS) {
                    awful++;
                    if (lastLine == 0L || now - lastLine >= LINE_EVERY_NS) {
                        McFriend.LOGGER.warn("КАДР ЗАСТРЯЛ: {} мс — это уже видно невооружённым глазом", String.format("%.0f", ms));
                        lastLine = now;
                    }
                }
            }

            if (now - windowBegan >= WINDOW_NS) {
                if (stalls > 0) {
                    McFriend.LOGGER
                        .warn(
                            "ЗА МИНУТУ: застреваний {} (от {} мс), из них заметных {} (от {} мс), самое долгое {} мс",
                            new Object[]{
                                stalls,
                                String.format("%.0f", LOUD_MS),
                                awful,
                                String.format("%.0f", AWFUL_MS),
                                String.format("%.0f", worst)
                            }
                        );
                }

                windowBegan = now;
                stalls = 0;
                awful = 0;
                worst = 0.0;
            }
        } else {
            previous = now;
            windowBegan = now;
        }
    }
}
