/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.nodes.built;

import java.util.List;
import net.donila.friend.nodes.built.Poest;
import net.donila.friend.task.Task;

public final class Built {
    private Built() {
    }

    public static List<Task> all() {
        return List.of(Poest.make());
    }
}

