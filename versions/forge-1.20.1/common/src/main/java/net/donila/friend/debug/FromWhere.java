package net.donila.friend.debug;

import java.util.Set;
import java.util.stream.Collectors;

public final class FromWhere {
    private static final Set<String> PAST = Set.of(
        "net.donila.friend.debug.Откуда",
        "net.donila.friend.talk.Bubble",
        "net.donila.friend.talk.Remark",
        "net.donila.friend.face.Eyes",
        "net.donila.friend.task.Gaze"
    );
    private static final Set<String> PAST_METHODS = Set.of("наШаг");
    private static final StackWalker MOVE = StackWalker.getInstance();

    private FromWhere() {
    }

    public static String where() {
        return where(FromWhere.class);
    }

    public static String where(Class<?> past) {
        if (!ActionLog.writer3()) {
            return null;
        }

        String more = past.getName();
        return MOVE.walk(
            frame -> frame.filter(toward -> !PAST.contains(toward.getClassName()) && !PAST_METHODS.contains(toward.getMethodName()) && !toward.getClassName().equals(more))
                .limit(2L)
                .map(toward -> file(toward.getClassName()) + ":" + toward.getLineNumber() + " " + toward.getMethodName())
                .collect(Collectors.joining(" ← "))
        );
    }

    private static String file(String category2) {
        String name = category2.substring(category2.lastIndexOf(46) + 1);
        int nested = name.indexOf(36);
        return (nested > 0 ? name.substring(0, nested) : name) + ".java";
    }
}
