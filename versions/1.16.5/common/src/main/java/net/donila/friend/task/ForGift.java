/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.task;

import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.task.Follow;
import net.donila.friend.task.Pickup;
import net.donila.friend.task.Task;

public final class ForGift
implements Task {
    static final int RANK = 11;
    private final Pickup feet = new Pickup();

    @Override
    public String name() {
        return "за подарком на ходу";
    }

    @Override
    public int rank() {
        return 11;
    }

    @Override
    public boolean claims(BoryaEntity who) {
        return who.tasks().current() instanceof Follow && this.feet.claims(who);
    }

    @Override
    public void begin(BoryaEntity who) {
        this.feet.begin(who);
    }

    @Override
    public void tick(BoryaEntity who) {
        this.feet.tick(who);
    }

    @Override
    public void end(BoryaEntity who) {
        this.feet.end(who);
    }

    @Override
    public boolean done(BoryaEntity who) {
        return this.feet.done(who);
    }

    @Override
    public String doing() {
        return this.feet.doing();
    }
}

