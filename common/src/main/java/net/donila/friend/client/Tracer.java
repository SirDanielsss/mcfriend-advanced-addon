package net.donila.friend.client;

import net.donila.friend.platform.ClientOnly;

import java.util.ArrayList;
import java.util.List;
import net.donila.friend.McFriend;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.phys.Vec3;

@ClientOnly
public final class Tracer {
    private static final int MAX_TICKS = 1200;
    private static final int STEADY = 6;
    private static boolean on;
    private static int tick;
    private static Vec3 was;
    private static Vec3 left;
    private static int leftAt;
    private static boolean leftJumping;
    private static double apex;
    private static final List<String> flights = new ArrayList<>();
    private static final List<Tracer.Leg> legs = new ArrayList<>();
    private static boolean pending;
    private static int held;

    private Tracer() {
    }

    public static boolean isOn() {
        return on;
    }

    public static void set(Minecraft client, boolean want) {
        if (want != on) {
            on = want;
            if (on) {
                start(client);
            } else {
                stop();
            }
        }
    }

    private static void start(Minecraft client) {
        tick = 0;
        was = client.player == null ? Vec3.ZERO : client.player.position();
        left = null;
        flights.clear();
        legs.clear();
        held = 0;
        McFriend.LOGGER.info("=== СЛЕЖКА ВКЛЮЧЕНА ===");
        McFriend.LOGGER.info(" тик        x       y       z   вперёд    вверх  клавиши   состояние            погр  воздух");
    }

    private static void stop() {
        McFriend.LOGGER.info("=== СЛЕЖКА ВЫКЛЮЧЕНА, тиков {} ===", tick);
        legs();
        McFriend.LOGGER.info("");
        if (flights.isEmpty()) {
            McFriend.LOGGER.info("полётов не было — с земли не сходил");
        }

        for (String line : flights) {
            McFriend.LOGGER.info(line);
        }
    }

    private static void legs() {
        if (!legs.isEmpty()) {
            McFriend.LOGGER.info("");
            McFriend.LOGGER.info("=== РАЗБОР ПО КУСКАМ ===");
            McFriend.LOGGER.info("");
            McFriend.LOGGER
                .info(String.format("%-10s %-7s %-8s %-9s %-8s %-9s %-12s %s", "что", "тики", "вбок", "тик/блок", "вверх", "тик/блок", "глубина", "прочее"));

            for (Tracer.Leg leg : legs) {
                int ticks = leg.ended - leg.began;
                double flat = Math.sqrt((leg.to.x - leg.from.x) * (leg.to.x - leg.from.x) + (leg.to.z - leg.from.z) * (leg.to.z - leg.from.z));
                double lift = leg.to.y - leg.from.y;
                if (ticks >= 3 && (!(flat < 0.5) || !(Math.abs(lift) < 0.5))) {
                    String extra = leg.wet
                        ? String.format("%s, воздуха ушло %d", leg.swam ? "режим плаванья ВКЛЮЧАЛСЯ" : "плыл поверху", leg.airFrom - leg.airTo)
                        : "";
                    McFriend.LOGGER
                        .info(
                            String.format(
                                "%-10s %-7d %-8s %-9s %-8s %-9s %-12s %s",
                                leg.wet ? "ВПЛАВЬ" : "по суше",
                                ticks,
                                String.format("%.2f", flat),
                                flat >= 0.5 ? String.format("%.2f", ticks / flat) : "—",
                                String.format("%+.2f", lift),
                                Math.abs(lift) >= 0.5 ? String.format("%.2f", ticks / Math.abs(lift)) : "—",
                                leg.wet ? String.format("до %.2f", leg.deepest) : "",
                                extra
                            )
                        );
                }
            }
        }
    }

    public static void tick(Minecraft client) {
        if (on) {
            LocalPlayer player = client.player;
            if (player != null) {
                if (tick >= 1200) {
                    McFriend.LOGGER.info("(предел {} тиков — выключаю сама)", 1200);
                    on = false;
                    stop();
                } else {
                    Vec3 now = player.position();
                    double dx = now.x - was.x;
                    double dy = now.y - was.y;
                    double dz = now.z - was.z;
                    double flat = Math.sqrt(dx * dx + dz * dz);
                    boolean ground = player.onGround();
                    boolean wet = player.isInWater();
                    boolean under = player.isUnderWater();
                    boolean swims = player.isSwimming();
                    boolean sprint = player.isSprinting();
                    boolean jumpKey = client.options.keyJump.isDown();
                    double deep = player.getFluidHeight(FluidTags.WATER);
                    int air = player.getAirSupply();
                    McFriend.LOGGER
                        .info(
                            "{}  {} {} {}  {} {}  {}  {}  {} {}",
                            new Object[]{
                                String.format("%4d", tick),
                                String.format("%7.2f", now.x),
                                String.format("%7.2f", now.y),
                                String.format("%7.2f", now.z),
                                String.format("%7.4f", flat),
                                String.format("%8.4f", dy),
                                keys(client, sprint),
                                String.format("%-20s", state(ground, wet, under, swims)),
                                String.format("%5.2f", deep),
                                String.format("%4d", air)
                            }
                        );
                    track(now, wet, deep, swims, under, air);
                    if (left == null && !ground) {
                        left = was;
                        leftAt = tick;
                        leftJumping = jumpKey;
                        apex = was.y;
                    }

                    if (left != null) {
                        apex = Math.max(apex, now.y);
                    }

                    if (left != null && ground) {
                        double step = left.y - now.y;
                        double fell = apex - now.y;
                        double went = Math.sqrt((now.x - left.x) * (now.x - left.x) + (now.z - left.z) * (now.z - left.z));
                        flights.add(
                            String.format(
                                "ПОЛЁТ %d: %d тиков, вперёд %.2f, спустился на %.2f, падал %.2f (урон %d), отрыв %s",
                                flights.size() + 1,
                                tick - leftAt,
                                went,
                                step,
                                fell,
                                fell > 3.0 ? (int)Math.ceil(fell - 3.0) : 0,
                                leftJumping ? "С ПРЫЖКОМ" : "без прыжка"
                            )
                        );
                        left = null;
                    }

                    was = now;
                    tick++;
                }
            }
        }
    }

    private static void track(Vec3 now, boolean wet, double deep, boolean swims, boolean under, int air) {
        Tracer.Leg last = legs.isEmpty() ? null : legs.get(legs.size() - 1);
        if (last == null) {
            last = new Tracer.Leg(wet, tick, now, air);
            legs.add(last);
            pending = wet;
            held = 0;
        } else if (wet != last.wet) {
            if (wet == pending) {
                held++;
            } else {
                pending = wet;
                held = 1;
            }

            if (held >= 6) {
                last = new Tracer.Leg(wet, tick - 6, now, air);
                legs.add(last);
                held = 0;
            }
        } else {
            pending = wet;
            held = 0;
        }

        last.ended = tick;
        last.to = now;
        last.airTo = air;
        last.deepest = Math.min(last.deepest, now.y);
        last.swam |= swims;
        last.dived |= under;
    }

    private static String keys(Minecraft client, boolean sprint) {
        return (client.options.keyUp.isDown() ? "W" : "-")
            + (client.options.keyLeft.isDown() ? "A" : "-")
            + (client.options.keyDown.isDown() ? "S" : "-")
            + (client.options.keyRight.isDown() ? "D" : "-")
            + (client.options.keyJump.isDown() ? " ^" : "  ")
            + (client.options.keyShift.isDown() ? "v" : " ")
            + (sprint ? "»" : " ");
    }

    private static String state(boolean ground, boolean wet, boolean under, boolean swims) {
        StringBuilder out = new StringBuilder();
        out.append(ground ? "земля" : "     ");
        out.append(wet ? " вода" : "     ");
        out.append(under ? " С ГОЛОВОЙ" : "          ");
        out.append(swims ? " ПЛЫВЁТ" : "");
        return out.toString();
    }

    @ClientOnly
    private static final class Leg {
        private final boolean wet;
        private final int began;
        private final Vec3 from;
        private int ended;
        private Vec3 to;
        private double deepest;
        private boolean swam;
        private boolean dived;
        private int airFrom;
        private int airTo;

        private Leg(boolean wet, int began, Vec3 from, int air) {
            this.wet = wet;
            this.began = began;
            this.from = from;
            this.to = from;
            this.ended = began;
            this.airFrom = air;
            this.airTo = air;
            this.deepest = from.y;
        }
    }
}
