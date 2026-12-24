/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.note;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;

public final class Notes {
    private final Map<String, Boolean> flags = new HashMap<String, Boolean>();
    private final Map<String, Long> marks = new HashMap<String, Long>();
    private final Map<String, Integer> counters = new HashMap<String, Integer>();

    public boolean flag(String name) {
        return Boolean.TRUE.equals(this.flags.get(name));
    }

    public void flag(String name, boolean on) {
        if (on) {
            this.flags.put(name, true);
        } else {
            this.flags.remove(name);
        }
    }

    public boolean mark(String name, long now) {
        Long until = this.marks.get(name);
        if (until == null) {
            return false;
        }
        if (now > until) {
            this.marks.remove(name);
            return false;
        }
        return true;
    }

    public void mark(String name, double seconds, long now) {
        if (seconds <= 0.0) {
            this.marks.remove(name);
            return;
        }
        this.marks.put(name, now + Math.round(seconds * 20.0));
    }

    public int count(String name) {
        return this.counters.getOrDefault(name, 0);
    }

    public void bump(String name) {
        this.counters.merge(name, 1, Integer::sum);
    }

    public void reset(String name) {
        this.counters.remove(name);
    }

    public void resetAll() {
        this.counters.clear();
    }

    public void tidy(long now) {
        Iterator<Map.Entry<String, Long>> walk = this.marks.entrySet().iterator();
        while (walk.hasNext()) {
            if (now <= walk.next().getValue()) continue;
            walk.remove();
        }
    }

    public String say() {
        return String.format("флагов %d, меток %d, счётчиков %d", this.flags.size(), this.marks.size(), this.counters.size());
    }

    public void save(NbtCompound tag) {
        NbtCompound mine = new NbtCompound();
        for (Map.Entry<String, Boolean> one : this.flags.entrySet()) {
            if (!Boolean.TRUE.equals(one.getValue())) continue;
            mine.putBoolean(one.getKey(), true);
        }
        tag.put("Заметки", (NbtElement)mine);
    }

    public void load(NbtCompound tag) {
        this.flags.clear();
        this.marks.clear();
        this.counters.clear();
        if (!tag.contains("Заметки")) {
            return;
        }
        NbtCompound mine = tag.getCompound("Заметки");
        for (String name : mine.getKeys()) {
            if (!mine.getBoolean(name)) continue;
            this.flags.put(name, true);
        }
    }
}

