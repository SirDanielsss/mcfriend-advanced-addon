package net.donila.friend.mind;

import java.util.Queue;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.atomic.AtomicBoolean;
import net.donila.friend.McFriend;
import net.donila.friend.settings.Secrets;

public class Mind {
    private final Queue<String> ready = new ConcurrentLinkedQueue<>();
    private final AtomicBoolean thinking = new AtomicBoolean(false);

    public boolean isThinking() {
        return this.thinking.get();
    }

    public boolean ask(String playerName, String memory, String situation) {
        return this.ask(playerName, memory, situation, false);
    }

    public boolean ask(String playerName, String memory, String situation, boolean english) {
        Settings settings = Settings.get();
        if (!settings.enabled) {
            return false;
        }

        if (!this.thinking.compareAndSet(false, true)) {
            return false;
        }

        String system = Prompt.system(playerName, memory, english);
        Transcript.rememberSystem(system);
        long started = System.currentTimeMillis();
        CompletableFuture<String> request;
        try {
            request = Llm.ask(settings.forRequest(), system, situation);
        } catch (RejectedExecutionException e) {
            this.thinking.set(false);
            return false;
        }

        request.whenComplete((answer, error) -> {
            try {
                long millis = System.currentTimeMillis() - started;
                if (error != null) {
                    String why = rootMessage(error);
                    McFriend.LOGGER.warn("Мозг молчит: {}", why);
                    Transcript.add(situation, why, millis, true);
                } else if (answer != null && !answer.isBlank()) {
                    this.ready.add(answer);
                    Transcript.add(situation, answer, millis, false);
                }
            } finally {
                this.thinking.set(false);
            }
        });
        return true;
    }

    public String take() {
        return this.ready.poll();
    }

    private static String rootMessage(Throwable e) {
        Throwable t = e;

        while (t.getCause() != null) {
            t = t.getCause();
        }

        return Secrets.redact(t.getMessage() == null ? t.getClass().getSimpleName() : t.getMessage());
    }
}
