package net.donila.friend.debug;

import java.util.Collections;
import java.util.List;

/**
 * 1.16.5 port stub: the debug HTTP panel is not ported yet.  All calls are
 * inert so entity/gameplay code keeps working unchanged.
 */
public final class Panel {
    private Panel() {
    }

    public static List<Flip> flips(int id) {
        return Collections.emptyList();
    }

    public static List<Edit> take(int id) {
        return Collections.emptyList();
    }

    public static List<Forget> forgets(int id) {
        return Collections.emptyList();
    }

    public static boolean running() {
        return false;
    }

    public static void publish(int id, String snapshot) {
    }

    public static void forget(int id) {
    }

    public static void start(boolean open) {
    }

    public static String quote(String text) {
        return "\"\"";
    }

    public record Flip(String name, boolean on) {
    }

    public record Edit(String meter, double value) {
    }

    public record Forget(long entry) {
    }
}
