/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.task;

import java.util.Set;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.meter.Tiredness;
import net.donila.friend.talk.Lines;
import net.donila.friend.talk.Remark;
import net.donila.friend.task.Ashore;
import net.donila.friend.task.Boom;
import net.donila.friend.task.Faint;
import net.donila.friend.task.Fallen;
import net.donila.friend.task.Fear;
import net.donila.friend.task.Fight;
import net.donila.friend.task.Foe;
import net.donila.friend.task.Sleep;
import net.donila.friend.task.Task;
import net.donila.friend.task.Tell;
import net.minecraft.entity.Entity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.Identifier;
import net.minecraft.world.World;

public final class TiredTalk {
    public static final double YAWNS = 5.0;
    static final double NEARBY = 16.0;
    static final int MORNING_ACROSS_PREP = 100;
    static final int MORNING_SCATTER = 100;
    private Identifier morningKind;
    private long morningIn;

    public void morning(BoryaEntity who, Identifier kind) {
        long now2 = who.getEntityWorld().getTime();
        this.morningKind = kind;
        this.morningIn = now2 + 100L + (long)who.getEntityWorld().random.nextInt(101);
        if (Lines.NOT_SLEPT_WELL.equals(kind)) {
            who.said().willSay(Lines.TIRED2, now2);
        }
    }

    private void morningSay(BoryaEntity who) {
        Identifier kind = this.morningKind;
        this.morningKind = null;
        Task task2 = who.tasks().current();
        if (!(who.isSleeping() || who.inFaint() || task2 instanceof Boom || task2 instanceof Fear || task2 instanceof Foe || task2 instanceof Fight || task2 instanceof Fallen)) {
            Remark.say2(who, kind, null);
        }
    }

    public void tick(BoryaEntity who) {
        ServerWorld world22;
        ServerWorld world3;
        ServerWorld worldSh;
        ServerWorld world0;
        World world;
        if (this.morningKind != null && who.getEntityWorld().getTime() >= this.morningIn) {
            this.morningSay(who);
        }
        if (who.age % 20 != 0 || who.isSleeping() || who.inFaint() || who.meters().value("энергия") >= 5.0 || who.bubble().say()) {
            return;
        }
        Task task2 = who.tasks().current();
        if (task2 instanceof Boom || task2 instanceof Fear || task2 instanceof Tell || task2 instanceof Ashore || task2 instanceof Faint || task2 instanceof Foe || task2 instanceof Fallen) {
            return;
        }
        double strength = who.meters().value("энергия");
        if (who.isTouchingWater() && strength <= 1.0 && this.inPlace(who, Lines.IN_WATER_WITHOUT_STRENGTH)) {
            return;
        }
        if (task2 instanceof Sleep) {
            return;
        }
        if (!who.switched("ходить за мной") && (world = who.getEntityWorld()) instanceof ServerWorld && Sleep.nights(world0 = (ServerWorld)world) && Sleep.whereToLieDown(world0, who) != null) {
            return;
        }
        if (Tiredness.withoutStrength(who) && who.mine().locked() && (world = who.getEntityWorld()) instanceof ServerWorld && (worldSh = (ServerWorld)world).getClosestPlayer((Entity)who, 16.0) != null && Sleep.bedInMine(worldSh, who) == null && this.inPlace(who, Lines.MINE_WITHOUT_STRENGTH)) {
            return;
        }
        if (Tiredness.tired(who) && !who.mine().locked() && (world = who.getEntityWorld()) instanceof ServerWorld && (world3 = (ServerWorld)world).getClosestPlayer((Entity)who, 16.0) != null && Sleep.whereToLieDown(world3, who) == null && this.inPlace(who, who.home().home() == null ? Lines.NO_HOME : Lines.NO_BED, Sleep.homeVeryFar(who) ? Set.of("дом далеко") : Set.of("кровати нет"))) {
            return;
        }
        if (Tiredness.tired(who) && who.switched("ходить за мной")) {
            ServerWorld world32;
            world = who.getEntityWorld();
            if (world instanceof ServerWorld && (world32 = (ServerWorld)world).getClosestPlayer((Entity)who, 16.0) != null) {
                this.inPlace(who, Lines.TIRED_BEHIND_BY_YOU);
            }
            return;
        }
        if (who.waitNightsBy() != null && (world = who.getEntityWorld()) instanceof ServerWorld && (world22 = (ServerWorld)world).getClosestPlayer((Entity)who, 16.0) != null && this.inPlace(who, Lines.WAIT_NIGHTS)) {
            return;
        }
        Remark.say2(who, Lines.TIRED2, this);
    }

    private boolean inPlace(BoryaEntity who, Identifier kind) {
        return this.inPlace(who, kind, Set.of());
    }

    private boolean inPlace(BoryaEntity who, Identifier kind, Set<String> exists) {
        if (!Remark.say2(who, kind, this, exists)) {
            return false;
        }
        who.said().willSay(Lines.TIRED2, who.getEntityWorld().getTime());
        return true;
    }
}

