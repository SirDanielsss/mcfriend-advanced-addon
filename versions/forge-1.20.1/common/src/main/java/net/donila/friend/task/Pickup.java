package net.donila.friend.task;

import java.util.Locale;
import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.mind.Settings;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.item.ItemEntity;

public final class Pickup implements Task {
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
        return e != null && !who.tasks().reservesCarcass(e.getItem()) && lying(e) && !tookOut2(who, e) && e.distanceTo(who) <= 8.0 && !who.isSleeping() && !who.flowerTrash(e);
    }

    @Override
    public void begin(BoryaEntity who) {
        this.what = who.throwMe();
        this.with = who.tickCount;
        this.sentOffIn = -1073741824;
        this.willReachFor = false;
        this.whereTo = null;
    }

    @Override
    public void tick(BoryaEntity who) {
        if (this.what != null && this.what.isAlive()) {
            Gaze.eye3(who, this.what);
            if (tookOut2(who, this.what)) {
                if (!this.willReachFor) {
                    this.willReachFor = true;
                    McFriend.LOGGER.info("Боря: дотянулся до {} — жду, когда можно поднять", this.what.getItem().getHoverName().getString());
                }

                who.stop();
            } else {
                if (who.tickCount - this.sentOffIn >= 20
                    && (who.goalsMove() == null || this.whereTo == null || this.what.blockPosition().distSqr(this.whereTo) > 2.25)) {
                    this.whereTo = this.what.blockPosition();
                    boolean iWillGo = who.sendTo(this.whereTo);
                    this.sentOffIn = who.tickCount;
                    McFriend.LOGGER
                        .info(
                            "Боря: иду за {}, до неё {} бл{}",
                            new Object[]{
                                this.what.getItem().getHoverName().getString(),
                                String.format(Locale.ROOT, "%.1f", this.what.distanceTo(who)),
                                iWillGo ? "" : " — ноги не пошли"
                            }
                        );
                }
            }
        }
    }

    @Override
    public void end(BoryaEntity who) {
        who.stop();
        Gaze.release2(who, this.what);
        if (this.what != null && this.what.isAlive() && who.tickCount - this.with > 200) {
            McFriend.LOGGER
                .info(
                    "Боря: за {} не дошёл за 10 с (до неё {} бл{}), бросаю",
                    new Object[]{
                        this.what.getItem().getHoverName().getString(),
                        String.format(Locale.ROOT, "%.1f", this.what.distanceTo(who)),
                        this.willReachFor ? ", дотягивался" : ""
                    }
                );
            who.throwName2().cannotReach(this.what);
        }

        this.what = null;
    }

    @Override
    public boolean done(BoryaEntity who) {
        return this.what == null || !this.what.isAlive() || who.tickCount - this.with > 200 || this.what.distanceTo(who) > 12.0;
    }

    @Override
    public String doing() {
        return "идёт за вещью";
    }

    static boolean lying(ItemEntity e) {
        return e.onGround() || e.getDeltaMovement().lengthSqr() < 0.01;
    }

    static boolean tookOut2(BoryaEntity who, ItemEntity e) {
        double hand = Settings.get().pickupReach();
        return who.getBoundingBox().inflate(hand, 0.5, hand).intersects(e.getBoundingBox());
    }
}
