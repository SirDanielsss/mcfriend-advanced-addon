package net.donila.friend.talk;

import java.util.function.Supplier;

/**
 * Временная тишина для Бори: когда команда из чата/голоса запускает готовый алгоритм из колеса,
 * сам алгоритм не должен произносить старую реплику — её скажет ответ модели после выполнения.
 */
public final class SpeechMute {
    private static final ThreadLocal<Boolean> MUTED = ThreadLocal.withInitial(() -> Boolean.FALSE);

    private SpeechMute() {
    }

    public static boolean muted() {
        return Boolean.TRUE.equals(MUTED.get());
    }

    public static <T> T quiet(Supplier<T> action) {
        boolean previous = muted();
        MUTED.set(Boolean.TRUE);
        try {
            return action.get();
        } finally {
            MUTED.set(previous);
        }
    }

    public static void quiet(Runnable action) {
        quiet(() -> {
            action.run();
            return null;
        });
    }
}
