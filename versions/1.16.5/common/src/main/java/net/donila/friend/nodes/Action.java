/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.nodes;

import net.donila.friend.nodes.Run;
import net.donila.friend.nodes.Step;

public interface Action {
    public Step start(Run var1);

    public Step tick(Run var1);

    default public void stop(Run run) {
    }

    default public String doing() {
        return "";
    }

    default public boolean gazes() {
        return false;
    }
}

