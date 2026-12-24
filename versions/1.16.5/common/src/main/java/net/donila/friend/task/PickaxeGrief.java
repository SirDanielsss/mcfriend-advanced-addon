/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.task;

import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.task.Gaze;
import net.donila.friend.task.Task;
import net.donila.friend.task.LearnsToDig;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

public final class PickaxeGrief
implements Task {
    static final int RANK = 12;
    static final long NOT_FEW = 60L;
    static final long NOT_LONG = 120L;
    private long with;
    private boolean ended;
    private Vec3d hand;

    @Override
    public String name() {
        return "грустит о кирке хозяйки";
    }

    @Override
    public int rank() {
        return 12;
    }

    @Override
    public boolean claims(BoryaEntity who) {
        ServerWorld world3;
        if (who.tasks().current() == this) {
            return !this.ended;
        }
        World world = who.getEntityWorld();
        return world instanceof ServerWorld && who.pickaxe().griefTo > (world3 = (ServerWorld)world).getTime() && !who.isTouchingWater();
    }

    @Override
    public void begin(BoryaEntity who) {
        this.with = who.getEntityWorld().getTime();
        this.ended = false;
        who.stop();
        this.hand = LearnsToDig.whereHand(who);
        who.eyes().look2(this.hand, false);
        McFriend.LOGGER.info("Боря: кирка хозяйки сломалась — стою, грущу");
    }

    @Override
    public void tick(BoryaEntity who) {
        long now2 = who.getEntityWorld().getTime();
        who.stop();
        who.eyes().look2(this.hand, false);
        if (!(now2 < who.pickaxe().griefTo || who.bubble().say() && now2 - this.with < 120L)) {
            this.ended = true;
        }
    }

    @Override
    public boolean done(BoryaEntity who) {
        return this.ended;
    }

    @Override
    public void end(BoryaEntity who) {
        who.pickaxe().griefTo = -1L;
        if (this.hand != null) {
            Gaze.release2(who, this.hand);
        }
        this.hand = null;
        McFriend.LOGGER.info("Боря: погрустил о кирке хозяйки {} с", ((who.getEntityWorld().getTime() - this.with) / 20L));
    }
}

