/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.talk;

import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtList;
import net.minecraft.nbt.NbtString;
import net.minecraft.util.Identifier;

public final class Met {
    private final Map<Identifier, Integer> howMany = new LinkedHashMap<Identifier, Integer>();
    private final Set<String> saidTimeN = new HashSet<String>();
    private final Map<Identifier, Set<String>> deck = new LinkedHashMap<Identifier, Set<String>>();
    private final Map<Identifier, String> pastTense = new LinkedHashMap<Identifier, String>();
    private boolean silent;

    public Set<String> deck(Identifier kind) {
        return this.deck.computeIfAbsent(kind, any -> new HashSet());
    }

    public String pastTense(Identifier kind) {
        return this.pastTense.get(kind);
    }

    public void silent(boolean yes) {
        this.silent = yes;
    }

    public void pastTense(Identifier kind, String text) {
        if (this.silent) {
            return;
        }
        this.pastTense.put(kind, text);
    }

    public int met2(Identifier kind) {
        return this.howMany.getOrDefault(kind, 0);
    }

    public void met(Identifier kind) {
        if (this.silent) {
            return;
        }
        this.howMany.merge(kind, 1, Integer::sum);
    }

    public boolean willSayTimeN2(Identifier kind, String text) {
        return this.saidTimeN.contains(Met.key(kind, text));
    }

    public void willSayTimeN(Identifier kind, String text) {
        if (this.silent) {
            return;
        }
        this.saidTimeN.add(Met.key(kind, text));
    }

    public void forgets(Identifier kind) {
        this.howMany.remove(kind);
        this.saidTimeN.removeIf(toward -> toward.startsWith(String.valueOf(kind) + "|"));
        this.deck.remove(kind);
        this.pastTense.remove(kind);
    }

    public Map<Identifier, Integer> snapshot() {
        return new LinkedHashMap<Identifier, Integer>(this.howMany);
    }

    private static String key(Identifier kind, String text) {
        return String.valueOf(kind) + "|" + text;
    }

    public void save(NbtCompound tag) {
        NbtCompound MET = new NbtCompound();
        for (Map.Entry<Identifier, Integer> entry : this.howMany.entrySet()) {
            MET.putInt(entry.getKey().toString(), entry.getValue().intValue());
        }
        NbtList timeN = new NbtList();
        for (String string : this.saidTimeN) {
            timeN.add(NbtString.of((String)string));
        }
        NbtCompound nbtCompound = new NbtCompound();
        for (Map.Entry<Identifier, Set<String>> entry : this.deck.entrySet()) {
            NbtList nbtList = new NbtList();
            for (String text : entry.getValue()) {
                nbtList.add(NbtString.of((String)text));
            }
            nbtCompound.put(entry.getKey().toString(), (NbtElement)nbtList);
        }
        NbtCompound nbtCompound2 = new NbtCompound();
        for (Map.Entry<Identifier, String> entry : this.pastTense.entrySet()) {
            nbtCompound2.putString(entry.getKey().toString(), entry.getValue());
        }
        NbtCompound nbtCompound3 = new NbtCompound();
        nbtCompound3.put("сколько", (NbtElement)MET);
        nbtCompound3.put("один раз", (NbtElement)timeN);
        nbtCompound3.put("колода", (NbtElement)nbtCompound);
        nbtCompound3.put("прошлая", (NbtElement)nbtCompound2);
        tag.put("Встречи", (NbtElement)nbtCompound3);
    }

    public void load(NbtCompound tag) {
        this.howMany.clear();
        this.saidTimeN.clear();
        this.deck.clear();
        this.pastTense.clear();
        if (!tag.contains("Встречи")) {
            return;
        }
        NbtCompound all = tag.getCompound("Встречи");
        NbtCompound MET = all.getCompound("сколько");
        for (String kind : MET.getKeys()) {
            Identifier who2 = Identifier.tryParse((String)kind);
            if (who2 == null) continue;
            this.howMany.put(who2, MET.getInt(kind));
        }
        NbtList timeN = all.getList("один раз", 8);
        for (int i = 0; i < timeN.size(); ++i) {
            this.saidTimeN.add(timeN.getString(i));
        }
        NbtCompound decks = all.getCompound("колода");
        for (String kind : decks.getKeys()) {
            Identifier who2 = Identifier.tryParse((String)kind);
            if (who2 == null) continue;
            NbtList said = decks.getList(kind, 8);
            for (int i = 0; i < said.size(); ++i) {
                this.deck(who2).add(said.getString(i));
            }
        }
        NbtCompound last = all.getCompound("прошлая");
        for (String kind : last.getKeys()) {
            Identifier who2 = Identifier.tryParse((String)kind);
            if (who2 == null) continue;
            this.pastTense.put(who2, last.getString(kind));
        }
    }
}

