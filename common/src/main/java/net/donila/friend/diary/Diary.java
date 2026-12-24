package net.donila.friend.diary;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Deque;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Predicate;
import java.util.function.Supplier;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;

public final class Diary {
    private final java.util.Set<String> wildlife = new java.util.HashSet<>();

    public boolean remembersWildlife(String key) {
        return wildlife.contains(key);
    }

    public boolean rememberWildlife(String key) {
        return wildlife.add(key);
    }
    public static final long DAY_LENGTH = 24000L;
    private static final Map<String, Diary.Category> CATEGORY = new ConcurrentHashMap<>();
    private Supplier<Diary.Situation> situation = () -> Diary.Situation.NOT_KNOW;
    private final Deque<Diary.Entry> entries = new ArrayDeque<>();
    private long nextId = 1L;
    private final Trifles trifles = new Trifles();
    private Diary.Situation situationTrifles = Diary.Situation.NOT_KNOW;

    public static void category2(String what, Diary.Category category2) {
        CATEGORY.put(what, category2);
    }

    public static Diary.Category categoryEvent(String what) {
        return CATEGORY.getOrDefault(what, Diary.Category.OTHER_STUFF);
    }

    public static long life(String what) {
        return categoryEvent(what).term;
    }

    public void situation(Supplier<Diary.Situation> fromWhere) {
        this.situation = fromWhere;
    }

    private Diary.Situation now2() {
        try {
            Diary.Situation o = this.situation.get();
            return o == null ? Diary.Situation.NOT_KNOW : o;
        } catch (RuntimeException trouble) {
            return Diary.Situation.NOT_KNOW;
        }
    }

    public void write(long now, String what, String detail, String thing, int count, String chapter) {
        this.write(now, what, detail, thing, count, chapter, "");
    }

    public void write(long now, String what, String detail, String thing, int count, String chapter, String why) {
        this.write(now, what, detail, thing, count, chapter, why, "");
    }

    public void write(long now, String what, String detail, String thing, int count, String chapter, String why, String whom) {
        this.summary();
        Diary.Situation o = this.now2();
        this.entries
            .addLast(
                new Diary.Entry(
                    this.nextId++,
                    now,
                    what,
                    detail == null ? "" : detail,
                    thing == null ? "" : thing,
                    Math.max(1, count),
                    chapter == null ? "" : chapter,
                    why == null ? "" : why,
                    whom == null ? "" : whom,
                    o.where(),
                    o.whenName()
                )
            );
        this.forget(now);
    }

    public void write(long now, String what, String detail, String thing, String chapter) {
        this.write(now, what, detail, thing, 1, chapter);
    }

    public void trifles2(long now, String what, String aboutIt, String chapter) {
        if (this.trifles.began() >= 0L && now - this.trifles.began() >= 6000L) {
            this.summary();
        }

        if (this.trifles.began() < 0L) {
            this.situationTrifles = this.now2();
        }

        this.trifles.tick(now, what, aboutIt, chapter);
    }

    public void summary() {
        long began = this.trifles.began();
        String chapter = this.trifles.chapter();
        String lines = this.trifles.squeeze();
        if (lines != null) {
            this.entries
                .addLast(
                    new Diary.Entry(this.nextId++, began, "мелочи", lines, "", 1, chapter, "", "", this.situationTrifles.where(), this.situationTrifles.whenName())
                );
        }
    }

    public boolean drop(long id) {
        return this.entries.removeIf(entry -> entry.id() == id);
    }

    public boolean happened(long now, String what, long within) {
        return this.times(now, what, within) > 0;
    }

    public boolean happened(long now, String what, long within, Predicate<Diary.Entry> fits) {
        return this.times(now, what, within, fits) > 0;
    }

    public int times(long now, String what, long within) {
        return this.times(now, what, within, entry -> true);
    }

    public int times(long now, String what, long within, Predicate<Diary.Entry> fits) {
        if (within > life(what)) {
            throw new IllegalArgumentException(
                "спросили про «" + what + "» за " + within + " тиков, а журнал помнит его " + life(what) + ". Ответ был бы враньём — удлини память события"
            );
        }

        long since = now - within;
        int count = 0;

        for (Diary.Entry entry : this.entries) {
            if (entry.when() >= since && entry.what().equals(what) && fits.test(entry)) {
                count++;
            }
        }

        return count;
    }

    public int amount(long now, String what, long within) {
        long since = now - within;
        int sum = 0;

        for (Diary.Entry entry : this.entries) {
            if (entry.when() >= since && entry.what().equals(what)) {
                sum += entry.count();
            }
        }

        return sum;
    }

    public Diary.Entry last(String what) {
        Diary.Entry found = null;

        for (Diary.Entry entry : this.entries) {
            if (entry.what().equals(what)) {
                found = entry;
            }
        }

        return found;
    }

    public List<Diary.Entry> all(long now) {
        this.forget(now);
        List<Diary.Entry> out = new ArrayList<>(this.entries);
        Collections.reverse(out);
        return out;
    }

    public void forget(long now) {
        this.entries.removeIf(entry -> now - entry.when() > life(entry.what()));
    }

    public boolean isEmpty() {
        return this.entries.isEmpty();
    }

    public void save(CompoundTag tag) {
        if (!wildlife.isEmpty()) tag.putString("mcfriendWildlife", String.join(",", wildlife));
        if (!this.entries.isEmpty()) {
            ListTag list = new ListTag();

            for (Diary.Entry entry : this.entries) {
                CompoundTag one = new CompoundTag();
                one.putLong("номер", entry.id());
                one.putLong("когда", entry.when());
                one.putString("что", entry.what());
                if (!entry.detail().isEmpty()) {
                    one.putString("с", entry.detail());
                }

                if (!entry.thing().isEmpty()) {
                    one.putString("вещь", entry.thing());
                }

                if (entry.count() > 1) {
                    one.putInt("сколько", entry.count());
                }

                if (!entry.chapter().isEmpty()) {
                    one.putString("дело", entry.chapter());
                }

                if (!entry.why().isEmpty()) {
                    one.putString("почему", entry.why());
                }

                if (!entry.whom().isEmpty()) {
                    one.putString("кому", entry.whom());
                }

                if (!entry.place().isEmpty()) {
                    one.putString("где", entry.place());
                }

                if (!entry.daytime().isEmpty()) {
                    one.putString("когда", entry.daytime());
                }

                list.add(one);
            }

            tag.put("Журнал", list);
        }
    }

    public void load(CompoundTag tag) {
        wildlife.clear();
        String observations = tag.getString("mcfriendWildlife");
        if (!observations.isEmpty()) java.util.Collections.addAll(wildlife, observations.split(","));
        this.entries.clear();
        if (tag.contains("Журнал")) {
            ListTag list = tag.getList("Журнал", 10);

            for (int i = 0; i < list.size(); i++) {
                CompoundTag one = list.getCompound(i);
                long id = one.getLong("номер");
                this.entries
                    .addLast(
                        new Diary.Entry(
                            id,
                            one.getLong("когда"),
                            one.getString("что"),
                            one.getString("с"),
                            one.getString("вещь"),
                            Math.max(1, one.getInt("сколько")),
                            one.getString("дело"),
                            one.getString("почему"),
                            one.getString("кому"),
                            one.getString("где"),
                            one.getString("когда")
                        )
                    );
                if (id >= this.nextId) {
                    this.nextId = id + 1L;
                }
            }
        }
    }

    static {
        CATEGORY.put("мелочи", Diary.Category.IMPRESSIONS);
    }

    public record Entry(
        long id, long when, String what, String detail, String thing, int count, String chapter, String why, String whom, String place, String daytime
    ) {
    }

    public enum Category {
        OTHER_STUFF("прочее", 24000L),
        YOU_AND_HE("ты и он", 24000L),
        IMPRESSIONS("впечатления", 24000L),
        DANGER("опасность", 24000L);

        public final String name;
        public final long term;

        Category(String name, long term) {
            if (term > 24000L) {
                throw new IllegalArgumentException("«" + name + "» помнит дольше суток, а можно не больше одного дня");
            }

            this.name = name;
            this.term = term;
        }
    }

    public record Situation(String where, String whenName) {
        public static final Diary.Situation NOT_KNOW = new Diary.Situation("", "");
    }
}
