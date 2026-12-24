/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.client;

import net.donila.friend.platform.ClientOnly;

import java.util.ArrayList;
import java.util.List;
import net.donila.friend.McFriend;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.tag.FluidTags;
import net.minecraft.util.math.Vec3d;

@ClientOnly
public final class Tracer {
    private static final int MAX_TICKS = 1200;
    private static final int STEADY = 6;
    private static boolean on;
    private static int tick;
    private static Vec3d was;
    private static Vec3d left;
    private static int leftAt;
    private static boolean leftJumping;
    private static double apex;
    private static final List<String> flights;
    private static final List<Leg> legs;
    private static boolean pending;
    private static int held;

    private Tracer() {
    }

    public static boolean isOn() {
        return on;
    }

    public static void set(MinecraftClient client, boolean want) {
        if (want == on) {
            return;
        }
        on = want;
        if (on) {
            Tracer.start(client);
        } else {
            Tracer.stop();
        }
    }

    private static void start(MinecraftClient client) {
        tick = 0;
        was = client.player == null ? Vec3d.ZERO : client.player.getPos();
        left = null;
        flights.clear();
        legs.clear();
        held = 0;
        McFriend.LOGGER.info("=== СЛЕЖКА ВКЛЮЧЕНА ===");
        McFriend.LOGGER.info(" тик        x       y       z   вперёд    вверх  клавиши   состояние            погр  воздух");
    }

    private static void stop() {
        McFriend.LOGGER.info("=== СЛЕЖКА ВЫКЛЮЧЕНА, тиков {} ===", tick);
        Tracer.legs();
        McFriend.LOGGER.info("");
        if (flights.isEmpty()) {
            McFriend.LOGGER.info("полётов не было — с земли не сходил");
        }
        for (String line : flights) {
            McFriend.LOGGER.info(line);
        }
    }

    private static void legs() {
        if (legs.isEmpty()) {
            return;
        }
        McFriend.LOGGER.info("");
        McFriend.LOGGER.info("=== РАЗБОР ПО КУСКАМ ===");
        McFriend.LOGGER.info("");
        McFriend.LOGGER.info(String.format("%-10s %-7s %-8s %-9s %-8s %-9s %-12s %s", "что", "тики", "вбок", "тик/блок", "вверх", "тик/блок", "глубина", "прочее"));
        for (Leg leg : legs) {
            int ticks = leg.ended - leg.began;
            double flat = Math.sqrt((leg.to.x - leg.from.x) * (leg.to.x - leg.from.x) + (leg.to.z - leg.from.z) * (leg.to.z - leg.from.z));
            double lift = leg.to.y - leg.from.y;
            if (ticks < 3 || flat < 0.5 && Math.abs(lift) < 0.5) continue;
            String extra = leg.wet ? String.format("%s, воздуха ушло %d", leg.swam ? "режим плаванья ВКЛЮЧАЛСЯ" : "плыл поверху", leg.airFrom - leg.airTo) : "";
            McFriend.LOGGER.info(String.format("%-10s %-7d %-8s %-9s %-8s %-9s %-12s %s", leg.wet ? "ВПЛАВЬ" : "по суше", ticks, String.format("%.2f", flat), flat >= 0.5 ? String.format("%.2f", (double)ticks / flat) : "—", String.format("%+.2f", lift), Math.abs(lift) >= 0.5 ? String.format("%.2f", (double)ticks / Math.abs(lift)) : "—", leg.wet ? String.format("до %.2f", leg.deepest) : "", extra));
        }
    }

    public static void tick(MinecraftClient client) {
        if (!on) {
            return;
        }
        ClientPlayerEntity player = client.player;
        if (player == null) {
            return;
        }
        if (tick >= 1200) {
            McFriend.LOGGER.info("(предел {} тиков — выключаю сама)", 1200);
            on = false;
            Tracer.stop();
            return;
        }
        Vec3d now = player.getPos();
        double dx = now.x - Tracer.was.x;
        double dy = now.y - Tracer.was.y;
        double dz = now.z - Tracer.was.z;
        double flat = Math.sqrt(dx * dx + dz * dz);
        boolean ground = player.isOnGround();
        boolean wet = player.isTouchingWater();
        boolean under = player.isSubmergedInWater();
        boolean swims = player.isSwimming();
        boolean sprint = player.isSprinting();
        boolean jumpKey = client.options.keyJump.isPressed();
        double deep = player.getFluidHeight(FluidTags.WATER);
        int air = player.getAir();
        McFriend.LOGGER.info("{}  {} {} {}  {} {}  {}  {}  {} {}", new Object[]{String.format("%4d", tick), String.format("%7.2f", now.x), String.format("%7.2f", now.y), String.format("%7.2f", now.z), String.format("%7.4f", flat), String.format("%8.4f", dy), Tracer.keys(client, sprint), String.format("%-20s", Tracer.state(ground, wet, under, swims)), String.format("%5.2f", deep), String.format("%4d", air)});
        Tracer.track(now, wet, deep, swims, under, air);
        if (left == null && !ground) {
            left = was;
            leftAt = tick;
            leftJumping = jumpKey;
            apex = Tracer.was.y;
        }
        if (left != null) {
            apex = Math.max(apex, now.y);
        }
        if (left != null && ground) {
            double step = Tracer.left.y - now.y;
            double fell = apex - now.y;
            double went = Math.sqrt((now.x - Tracer.left.x) * (now.x - Tracer.left.x) + (now.z - Tracer.left.z) * (now.z - Tracer.left.z));
            flights.add(String.format("ПОЛЁТ %d: %d тиков, вперёд %.2f, спустился на %.2f, падал %.2f (урон %d), отрыв %s", flights.size() + 1, tick - leftAt, went, step, fell, fell > 3.0 ? (int)Math.ceil(fell - 3.0) : 0, leftJumping ? "С ПРЫЖКОМ" : "без прыжка"));
            left = null;
        }
        was = now;
        ++tick;
    }

    private static void track(Vec3d now, boolean wet, double deep, boolean swims, boolean under, int air) {
        Leg last;
        Leg leg = last = legs.isEmpty() ? null : legs.get(legs.size() - 1);
        if (last == null) {
            last = new Leg(wet, tick, now, air);
            legs.add(last);
            pending = wet;
            held = 0;
        } else if (wet != last.wet) {
            if (wet == pending) {
                ++held;
            } else {
                pending = wet;
                held = 1;
            }
            if (held >= 6) {
                last = new Leg(wet, tick - 6, now, air);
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

    private static String keys(MinecraftClient client, boolean sprint) {
        return (client.options.keyForward.isPressed() ? "W" : "-") + (client.options.keyLeft.isPressed() ? "A" : "-") + (client.options.keyBack.isPressed() ? "S" : "-") + (client.options.keyRight.isPressed() ? "D" : "-") + (client.options.keyJump.isPressed() ? " ^" : "  ") + (client.options.keySneak.isPressed() ? "v" : " ") + (sprint ? "»" : " ");
    }

    private static String state(boolean ground, boolean wet, boolean under, boolean swims) {
        StringBuilder out = new StringBuilder();
        out.append(ground ? "земля" : "     ");
        out.append(wet ? " вода" : "     ");
        out.append(under ? " С ГОЛОВОЙ" : "          ");
        out.append(swims ? " ПЛЫВЁТ" : "");
        return out.toString();
    }

    static {
        flights = new ArrayList<String>();
        legs = new ArrayList<Leg>();
    }

    @ClientOnly
    private static final class Leg {
        private final boolean wet;
        private final int began;
        private final Vec3d from;
        private int ended;
        private Vec3d to;
        private double deepest;
        private boolean swam;
        private boolean dived;
        private int airFrom;
        private int airTo;

        private Leg(boolean wet, int began, Vec3d from, int air) {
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

