package net.donila.friend.diary;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.Map.Entry;

public final class Trifles {
    public static final String EVENT = "мелочи";
    public static final long CEILING = 6000L;
    public static final long NOT_SHORT = 600L;
    static final int NOT_FEW = 20;
    private final Map<String, Trifles.Piece> piece2 = new LinkedHashMap<>();
    private long began = -1L;
    private long tick2;
    private String chapter = "";

    public long began() {
        return this.began;
    }

    public String chapter() {
        return this.chapter;
    }

    void tick(long now2, String what, String aboutIt, String chapter) {
        if (this.began < 0L) {
            this.began = now2;
        }

        Trifles.Piece piece3 = this.piece2.computeIfAbsent(what, newName -> new Trifles.Piece());
        piece3.tick2++;
        if (aboutIt != null && !aboutIt.isEmpty()) {
            piece3.aboutIt.add(aboutIt);
        }

        this.tick2++;
        this.chapter = chapter == null ? "" : chapter;
    }

    String squeeze() {
        List<String> parts = new ArrayList<>();

        for (Entry<String, Trifles.Piece> one : this.piece2.entrySet()) {
            if (one.getValue().tick2 >= 20) {
                Set<String> aboutIt = one.getValue().aboutIt;
                parts.add(aboutIt.isEmpty() ? one.getKey() : one.getKey() + ": " + String.join(", ", aboutIt));
            }
        }

        long was = this.tick2;
        this.piece2.clear();
        this.began = -1L;
        this.tick2 = 0L;
        return was >= 600L && !parts.isEmpty() ? howMany(was) + " — " + String.join("; ", parts) : null;
    }

    private static String howMany(long tick2) {
        long minutes = Math.round(tick2 / 1200.0);
        return minutes < 1L ? tick2 / 20L + " с" : minutes + " мин";
    }

    private static final class Piece {
        int tick2;
        final Set<String> aboutIt = new LinkedHashSet<>();
    }
}
