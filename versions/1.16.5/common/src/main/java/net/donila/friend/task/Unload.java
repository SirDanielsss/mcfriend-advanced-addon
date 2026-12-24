/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.task;

import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.talk.Lines;
import net.donila.friend.task.Follow;
import net.donila.friend.task.Gaze;
import net.donila.friend.task.HomeIdle;
import net.donila.friend.task.NothingToDo;
import net.donila.friend.task.Pickup;
import net.donila.friend.task.Task;
import net.donila.friend.task.Wood;
import net.donila.friend.task.Inventory;
import net.donila.friend.task.TowardTheChest;
import net.donila.friend.task.Excess;
import net.donila.friend.task.PicksUpOre;
import net.donila.friend.task.Eat;
import net.donila.friend.task.AtEntrance;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public final class Unload
implements Task {
    static final int RANK = 12;
    static final int LOOK_EVERY = 20;
    static final double BACK_FAR_NO = 64.0;
    static final long BREAK_TIME_BEHIND_ME = 600L;
    private TowardTheChest trip = new TowardTheChest(64.0);
    private Step step2;
    private BlockPos decision;
    private Inventory.Request decisionRequest;
    private boolean button;
    private boolean behindMe;
    private ItemEntity thing2;
    private long lookIn = -4611686018427387904L;
    private long finishedBehindMeIn = -4611686018427387904L;
    private boolean ended;

    @Override
    public String name() {
        return "идёт разгрузиться";
    }

    @Override
    public String doing() {
        return this.step2 == Step.BACK ? "назад за вещью" : (this.trip.chest() == null ? "" : "к сундуку " + this.trip.chest().toShortString());
    }

    @Override
    public int rank() {
        return 12;
    }

    @Override
    public boolean claims(BoryaEntity who) {
        BlockPos chest;
        World world;
        if (who.tasks().current() == this) {
            return !this.ended;
        }
        if (who.ordered() || who.isSleeping() || who.isTouchingWater() || who.inFaint() || !((world = who.getEntityWorld()) instanceof ServerWorld)) {
            return false;
        }
        ServerWorld world3 = (ServerWorld)world;
        Task now2 = who.tasks().current();
        long t = world3.getTime();
        if (who.hasBagOverflow()) {
            if (t - this.lookIn < 100L) return false;
            this.lookIn = t;
            this.decision = who.inventory().chest(who, world3, 64.0);
            this.decisionRequest = null;
            return this.decision != null;
        }
        Inventory.Request z2 = who.inventory().request();
        if (z2 != null && t - z2.whenName() <= 40L && Unload.interrupted(now2) && (chest = who.inventory().chest(who, world3, z2.far())) != null) {
            this.decision = chest;
            this.decisionRequest = z2;
            return true;
        }
        if (!who.switched("ходить за мной") || !(now2 instanceof Follow) || t - this.finishedBehindMeIn < 600L) {
            return false;
        }
        if (t - this.lookIn < 20L) {
            return false;
        }
        this.lookIn = t;
        if (!Excess.packed(who) || Excess.place(who) == 0) {
            return false;
        }
        chest = who.inventory().chest(who, world3, 32.0);
        if (chest == null) {
            this.lookIn = t + 80L;
            return false;
        }
        this.decision = chest;
        this.decisionRequest = null;
        return true;
    }

    private static boolean interrupted(Task now2) {
        return now2 == null || now2 instanceof Wood || now2 instanceof Eat || now2 instanceof PicksUpOre || now2 instanceof Follow || now2 instanceof NothingToDo || now2 instanceof HomeIdle || now2 instanceof AtEntrance;
    }

    @Override
    public void begin(BoryaEntity who) {
        this.ended = false;
        this.step2 = Step.TOWARD_CHEST;
        long now2 = who.getEntityWorld().getTime();
        if (this.decision == null) {
            this.ended = true;
            return;
        }
        Inventory.Request z2 = this.decisionRequest;
        this.behindMe = z2 == null;
        this.button = z2 == null || z2.button();
        this.thing2 = z2 == null ? null : z2.thing2();
        this.trip = new TowardTheChest(who.hasBagOverflow() ? 64.0 : z2 == null ? 32.0 : z2.far());
        this.trip.began2(who, this.decision, now2);
        who.inventory().tookOffRequest();
        who.hurry(this.button);
        PlayerEntity you = Inventory.you(who);
        if (you != null && !who.angry()) {
            who.answer2(this.button ? Lines.INV_CAUGHT_UP : Lines.INV_HOME, you);
        }
        McFriend.LOGGER.info("Боря: инвентарь — иду разгрузиться в сундук {}{}{}", new Object[]{this.decision.toShortString(), this.button ? ", с «Иди за мной» — потом догоню" : "", this.thing2 == null ? "" : ", потом назад за " + this.thing2.getStack().getName().getString()});
        this.decision = null;
        this.decisionRequest = null;
    }

    @Override
    public void tick(BoryaEntity who) {
        World world;
        if (this.ended || !((world = who.getEntityWorld()) instanceof ServerWorld)) {
            return;
        }
        ServerWorld world3 = (ServerWorld)world;
        long now2 = world3.getTime();
        if (this.step2 == Step.TOWARD_CHEST) {
            switch (this.trip.tick(who, world3, now2)) {
                case GO: {
                    break;
                }
                case READY: {
                    this.back(who, now2);
                    break;
                }
                case NOT_STEPPED_TO: {
                    who.inventory().chestUnreachable(who, this.trip.chest(), now2);
                    this.ended = true;
                }
            }
            return;
        }
        if (this.thing2 == null || !this.thing2.isAlive()) {
            this.ended = true;
            return;
        }
        Gaze.eye3(who, (Entity)this.thing2);
        if (Pickup.tookOut2(who, this.thing2)) {
            this.trip.stop(who);
            who.pull(this.thing2);
            this.ended = true;
            return;
        }
        if (!this.trip.alongWillReach(who, this.thing2.getBlockPos(), 1.2) && this.trip.notLeftPlace(now2)) {
            McFriend.LOGGER.info("Боря: инвентарь — назад к {} не дошёл, дело найдёт само", this.thing2.getStack().getName().getString());
            this.ended = true;
        }
    }

    private void back(BoryaEntity who, long now2) {
        if (this.thing2 == null || !this.thing2.isAlive() || (double)this.thing2.distanceTo((Entity)who) > 64.0) {
            this.ended = true;
            return;
        }
        this.step2 = Step.BACK;
        this.trip.anew(now2);
    }

    @Override
    public boolean done(BoryaEntity who) {
        return this.ended;
    }

    @Override
    public void end(BoryaEntity who) {
        this.trip.stop(who);
        World world = who.getEntityWorld();
        if (world instanceof ServerWorld) {
            ServerWorld world3 = (ServerWorld)world;
            this.trip.closes2(world3);
        }
        if (this.thing2 != null) {
            Gaze.release2(who, this.thing2);
        }
        if (this.trip.placed > 0) {
            who.inventory().unloaded();
        }
        if (this.behindMe) {
            this.finishedBehindMeIn = who.getEntityWorld().getTime();
        }
        who.hurry(false);
        this.trip.placed = 0;
        this.thing2 = null;
        this.step2 = null;
    }

    private static enum Step {
        TOWARD_CHEST,
        BACK;

    }
}

