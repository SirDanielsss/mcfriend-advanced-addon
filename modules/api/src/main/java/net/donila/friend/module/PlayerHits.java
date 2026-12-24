package net.donila.friend.module;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/** Tracks independent bursts of damage from each player. */
public final class PlayerHits {
    private static final long WINDOW = 20 * 15L;
    private static final long BREAK = 20 * 60L;
    private final Map<UUID, Entry> players = new HashMap<>();

    public int hit(UUID player, long now) {
        players.values().removeIf(entry -> now - entry.hitAt > WINDOW && entry.refusesUntil <= now);
        Entry entry = players.computeIfAbsent(player, ignored -> new Entry());
        entry.count = entry.refusesUntil > now ? 4 : now - entry.hitAt <= WINDOW ? entry.count + 1 : 1;
        entry.hitAt = now;
        if (entry.count >= 3) entry.refusesUntil = now + BREAK;
        return entry.count;
    }

    public boolean refuses(UUID player, long now) {
        Entry entry = players.get(player);
        return entry != null && now < entry.refusesUntil;
    }

    public Map<UUID, Long> activeRefusals(long now) {
        Map<UUID, Long> active = new HashMap<>();
        players.forEach((player, entry) -> {
            if (entry.refusesUntil > now) active.put(player, entry.refusesUntil);
        });
        return active;
    }

    public void restore(Map<UUID, Long> active, long now) {
        players.clear();
        active.forEach((player, until) -> {
            if (until <= now) return;
            Entry entry = new Entry();
            entry.refusesUntil = Math.min(until, now + BREAK);
            players.put(player, entry);
        });
    }

    private static final class Entry {
        long hitAt;
        long refusesUntil;
        int count;
    }
}
