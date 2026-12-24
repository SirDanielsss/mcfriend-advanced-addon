package net.donila.friend.nodes;

public interface Action {
    Step start(Run var1);

    Step tick(Run var1);

    default void stop(Run run) {
    }

    default String doing() {
        return "";
    }

    default boolean gazes() {
        return false;
    }
}
