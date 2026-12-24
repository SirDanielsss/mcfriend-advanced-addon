/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.diary;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;

public final class Trifles {
    public static final String EVENT = "мелочи";
    public static final long CEILING = 6000L;
    public static final long NOT_SHORT = 600L;
    static final int NOT_FEW = 20;
    private final Map<String, Piece> piece2 = new LinkedHashMap<String, Piece>();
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
        Piece piece3 = this.piece2.computeIfAbsent(what, newName -> new Piece());
        ++piece3.tick2;
        if (aboutIt != null && !aboutIt.isEmpty()) {
            piece3.aboutIt.add(aboutIt);
        }
        ++this.tick2;
        this.chapter = chapter == null ? "" : chapter;
    }

    String squeeze() {
        ArrayList<String> parts = new ArrayList<String>();
        for (Map.Entry<String, Piece> one : this.piece2.entrySet()) {
            if (one.getValue().tick2 < 20) continue;
            Set<String> aboutIt = one.getValue().aboutIt;
            parts.add(aboutIt.isEmpty() ? one.getKey() : one.getKey() + ": " + String.join((CharSequence)", ", aboutIt));
        }
        long was = this.tick2;
        this.piece2.clear();
        this.began = -1L;
        this.tick2 = 0L;
        if (was < 600L || parts.isEmpty()) {
            return null;
        }
        return Trifles.howMany(was) + " — " + String.join((CharSequence)"; ", parts);
    }

    private static String howMany(long tick2) {
        long minutes = Math.round((double)tick2 / 1200.0);
        return minutes < 1L ? tick2 / 20L + " с" : minutes + " мин";
    }

    private static final class Piece {
        int tick2;
        final Set<String> aboutIt = new LinkedHashSet<String>();

        private Piece() {
        }
    }
}

