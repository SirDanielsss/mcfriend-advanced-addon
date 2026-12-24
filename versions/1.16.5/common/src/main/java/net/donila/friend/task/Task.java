/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.task;

import net.donila.friend.entity.BoryaEntity;

public interface Task {
    public String name();

    public int rank();

    public boolean claims(BoryaEntity var1);

    public void begin(BoryaEntity var1);

    public void tick(BoryaEntity var1);

    public void end(BoryaEntity var1);

    public boolean done(BoryaEntity var1);

    default public String doing() {
        return "";
    }

    default public String fromWhere() {
        return null;
    }

    default public boolean hold2(BoryaEntity who) {
        return false;
    }
}

