/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.nodes;

public record Step(boolean running, String outcome) {
    public static final Step RUNNING = new Step(true, null);
    public static final Step DONE = new Step(false, "");

    public static Step done(String outcome) {
        return new Step(false, outcome);
    }
}

