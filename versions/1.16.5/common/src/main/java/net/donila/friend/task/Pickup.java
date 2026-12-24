/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.task;

import java.util.Locale;
import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.mind.Settings;
import net.donila.friend.task.Gaze;
import net.donila.friend.task.Task;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3i;

public final class Pickup
implements Task {
    static final int RANK = 3;
    static final double FAR = 8.0;
    static final int LONG = 200;
    static final int RESEND = 20;
    private ItemEntity what;
    private int with;
    private int sentOffIn;
    private boolean willReachFor;
    private BlockPos whereTo;

    @Override
    public String name() {
        return "поднимает, что ты бросил";
    }

    @Override
    public int rank() {
        return 3;
    }

    @Override
    public boolean claims(BoryaEntity who) {
        if (who.hasBagOverflow()) return false;
        ItemEntity e = who.throwMe();
        return e != null && Pickup.lying(e) && !Pickup.tookOut2(who, e) && (double)e.distanceTo((Entity)who) <= 8.0 && !who.isSleeping() && !who.flowerTrash(e);
    }

    @Override
    public void begin(BoryaEntity who) {
        this.what = who.throwMe();
        this.with = who.age;
        this.sentOffIn = -1073741824;
        this.willReachFor = false;
        this.whereTo = null;
    }

    @Override
    public void tick(BoryaEntity who) {
        if (this.what == null || !this.what.isAlive()) {
            return;
        }
        Gaze.eye3(who, (Entity)this.what);
        if (Pickup.tookOut2(who, this.what)) {
            if (!this.willReachFor) {
                this.willReachFor = true;
                McFriend.LOGGER.info("Боря: дотянулся до {} — жду, когда можно поднять", this.what.getStack().getName().getString());
            }
            who.stop();
            return;
        }
        if (who.age - this.sentOffIn >= 20 && (who.goalsMove() == null || this.whereTo == null || this.what.getBlockPos().getSquaredDistance((Vec3i)this.whereTo) > 2.25)) {
            this.whereTo = this.what.getBlockPos();
            boolean iWillGo = who.WalkTo(this.whereTo);
            this.sentOffIn = who.age;
            McFriend.LOGGER.info("Боря: иду за {}, до неё {} бл{}", new Object[]{this.what.getStack().getName().getString(), String.format(Locale.ROOT, "%.1f", Float.valueOf(this.what.distanceTo((Entity)who))), iWillGo ? "" : " — ноги не пошли"});
        }
    }

    @Override
    public void end(BoryaEntity who) {
        who.stop();
        Gaze.release2(who, this.what);
        if (this.what != null && this.what.isAlive() && who.age - this.with > 200) {
            McFriend.LOGGER.info("Боря: за {} не дошёл за 10 с (до неё {} бл{}), бросаю", new Object[]{this.what.getStack().getName().getString(), String.format(Locale.ROOT, "%.1f", Float.valueOf(this.what.distanceTo((Entity)who))), this.willReachFor ? ", дотягивался" : ""});
            who.throwName2().cannotReach(this.what);
        }
        this.what = null;
    }

    @Override
    public boolean done(BoryaEntity who) {
        return this.what == null || !this.what.isAlive() || who.age - this.with > 200 || (double)this.what.distanceTo((Entity)who) > 12.0;
    }

    @Override
    public String doing() {
        return "идёт за вещью";
    }

    static boolean lying(ItemEntity e) {
        return e.isOnGround() || e.getVelocity().lengthSquared() < 0.01;
    }

    static boolean tookOut2(BoryaEntity who, ItemEntity e) {
        double hand = Settings.get().pickupReach();
        return who.getBoundingBox().expand(hand, 0.5, hand).intersects(e.getBoundingBox());
    }
}

