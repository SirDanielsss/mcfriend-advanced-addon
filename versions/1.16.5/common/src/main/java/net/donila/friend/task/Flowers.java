/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.task;
import net.donila.friend.shim.ItemOwner;
import net.donila.friend.shim.Stacks;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.donila.friend.McFriend;
import net.donila.friend.drop.Drops;
import net.donila.friend.drop.Toss;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.talk.Lines;
import net.donila.friend.task.Afar;
import net.donila.friend.task.Boom;
import net.donila.friend.task.Faint;
import net.donila.friend.task.Fallen;
import net.donila.friend.task.Fear;
import net.donila.friend.task.Fight;
import net.donila.friend.task.Foe;
import net.donila.friend.task.Follow;
import net.donila.friend.task.Grumble;
import net.donila.friend.task.HomeIdle;
import net.donila.friend.task.NothingToDo;
import net.donila.friend.task.Pickup;
import net.donila.friend.task.Sleep;
import net.donila.friend.task.Task;
import net.donila.friend.task.Tell;
import net.donila.friend.task.Blocks;
import net.donila.friend.task.WalledIn;
import net.donila.friend.task.AtEntrance;
import net.donila.friend.task.GivesWay;
import net.donila.friend.task.Flower;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemConvertible;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.util.registry.Registry;
import net.minecraft.util.Identifier;

public final class Flowers {
    public static final int USUALLY2 = 10;
    public static final int SPECIAL = 3;
    public static final long PAUSE = 1200L;
    public static final int IN_PLACE = 30;
    static final long WAIT = 300L;
    public static final float FACE_SKIN_SECONDS = 1.5f;
    private static final double NEARBY = 10.0;
    static final long ON_PREP_MOVE_WAIT = 200L;
    private final List<Gift> wait = new ArrayList<Gift>();
    private int said;
    private final Map<Identifier, Integer> special = new HashMap<Identifier, Integer>();
    private long phraseIn = -4611686018427387904L;

    public int said() {
        return this.said;
    }

    public void said(int howMany) {
        this.said = howMany;
    }

    public int special3(String name) {
        return this.special.getOrDefault(Lines.flower(name), 0);
    }

    public void special3(String name, int howMany) {
        this.special.put(Lines.flower(name), howMany);
    }

    public void withoutPause() {
        this.phraseIn = -4611686018427387904L;
    }

    public static Identifier kind(ItemStack what) {
        Identifier name = Registry.ITEM.getId(what.getItem());
        if (!"minecraft".equals(name.getNamespace())) {
            return null;
        }
        String path = name.getPath();
        return Lines.FLOWERS_USUALLY.contains(path) || Lines.FLOWERS_SPECIAL.contains(path) ? Lines.flower(path) : null;
    }

    private static String name(Identifier kind) {
        return kind.getPath().substring("flower_".length());
    }

    private static boolean special2(Identifier kind) {
        return Lines.FLOWERS_SPECIAL.contains(Flowers.name(kind));
    }

    private boolean ended(Identifier kind) {
        return Flowers.special2(kind) ? this.special.getOrDefault(kind, 0) >= 3 : this.said >= 10;
    }

    public static int faceSkin(Identifier kind) {
        return switch (Flowers.name(kind)) {
            case "wither_rose" -> 16;
            case "torchflower" -> 6;
            default -> 9;
        };
    }

    static boolean free(BoryaEntity who) {
        Task task2 = who.tasks().current();
        return !who.isTouchingWater() && (task2 == null || task2 instanceof NothingToDo || task2 instanceof HomeIdle || task2 instanceof AtEntrance || task2 instanceof Pickup || task2 instanceof Tell || task2 instanceof Afar || task2 instanceof Flower || task2 instanceof Blocks || Follow.standsWithYou(who));
    }

    static boolean trouble(BoryaEntity who) {
        Task task2 = who.tasks().current();
        return who.isSleeping() || who.angry() || task2 instanceof Foe || task2 instanceof Fight || task2 instanceof Boom || task2 instanceof Faint || task2 instanceof Fallen || task2 instanceof Fear || task2 instanceof WalledIn || task2 instanceof Sleep;
    }

    public void pickedUp(BoryaEntity who, Drops.Taken take) {
        Identifier kind = Flowers.kind(take.what());
        if (kind == null || take.from() == null) {
            return;
        }
        Toss.take(who.bag(), take.what(), take.what().getCount());
        long now2 = who.getEntityWorld().getTime();
        Task task2 = who.tasks().current();
        if (Flowers.trouble(who)) {
            who.met().met(kind);
            McFriend.LOGGER.info("Боря: цветок {} молча, беда: {}", Flowers.name(kind), (task2 == null ? "-" : task2.name()));
            return;
        }
        if (task2 instanceof Follow && !Flowers.free(who) && now2 - this.phraseIn >= 1200L && !this.ended(kind)) {
            who.eyes().antic(Flowers.faceSkin(kind), 1.5f);
            this.wait.add(new Gift(Stacks.copyWithCount(take.what(), 1), kind, now2 - (long)take.age(), now2, take.from(), now2 + 200L));
            McFriend.LOGGER.info("Боря: цветок {} на ходу: улыбка, встанете за 10 с — фраза", Flowers.name(kind));
            return;
        }
        if (now2 - this.phraseIn < 1200L || this.ended(kind) || !Flowers.free(who) && !(task2 instanceof Grumble) && !(task2 instanceof GivesWay)) {
            who.met().met(kind);
            who.eyes().antic(Flowers.faceSkin(kind), 1.5f);
            McFriend.LOGGER.info("Боря: цветок {} молча, лицом: {}", Flowers.name(kind), (task2 == null ? "-" : task2.name()));
            return;
        }
        this.wait.add(new Gift(Stacks.copyWithCount(take.what(), 1), kind, now2 - (long)take.age(), now2, take.from(), now2 + 300L));
        McFriend.LOGGER.info("Боря: цветок {} ждёт фразы", Flowers.name(kind));
    }

    boolean wait2(long now2) {
        this.wait.removeIf(p -> now2 > p.to());
        return !this.wait.isEmpty();
    }

    Gift first() {
        return this.wait.get(0);
    }

    void forgets() {
        this.wait.clear();
    }

    Choice choice(BoryaEntity who) {
        long now2 = who.getEntityWorld().getTime();
        Gift first = this.first();
        LinkedHashSet<Identifier> kind2 = new LinkedHashSet<Identifier>();
        for (Gift p : this.wait) {
            if (Math.abs(p.throwName() - first.throwName()) > 30L) continue;
            kind2.add(p.kind());
        }
        for (ItemEntity lying : who.getEntityWorld().getEntitiesByClass(ItemEntity.class, who.getBoundingBox().expand(10.0), e -> e.isAlive() && ItemOwner.of(e) instanceof PlayerEntity)) {
            Identifier kind = Flowers.kind(lying.getStack());
            if (kind == null || Math.abs(now2 - (long)lying.getItemAge() - first.throwName()) > 30L) continue;
            kind2.add(kind);
        }
        for (Identifier kind : kind2) {
            if (!Flowers.special2(kind) || this.ended(kind)) continue;
            return new Choice(kind, Set.of("раз " + (this.special.getOrDefault(kind, 0) + 1)), new ItemStack((ItemConvertible)Registry.ITEM.get(new Identifier((String)Flowers.name(kind)))));
        }
        if (this.said >= 10) {
            return null;
        }
        if (kind2.size() > 1) {
            return new Choice(Lines.FLOWERS_VARIOUS, Set.of(), first.what());
        }
        Identifier kind = first.kind();
        if (Flowers.special2(kind)) {
            return null;
        }
        return new Choice(kind, who.met().met2(kind) == 0 ? Set.of("первый такой") : Set.of(), first.what());
    }

    void willSay(BoryaEntity who, Choice choice) {
        this.phraseIn = who.getEntityWorld().getTime();
        if (Flowers.special2(choice.kind())) {
            this.special.merge(choice.kind(), 1, Integer::sum);
        } else {
            ++this.said;
        }
        for (Gift p : this.wait) {
            who.met().met(p.kind());
        }
        McFriend.LOGGER.info("Боря: цветок, фраза из {}: обычных {} из {}, особые {}", new Object[]{choice.kind().getPath(), this.said, 10, this.special});
        this.wait.clear();
    }

    public void save(NbtCompound tag) {
        NbtCompound ts = new NbtCompound();
        NbtCompound o = new NbtCompound();
        ts.putInt("Сказано", this.said);
        ts.putLong("ФразаВ", this.phraseIn);
        for (Map.Entry<Identifier, Integer> one : this.special.entrySet()) {
            o.putInt(one.getKey().toString(), one.getValue().intValue());
        }
        ts.put("Особые", (NbtElement)o);
        tag.put("Цветы", (NbtElement)ts);
    }

    public void load(NbtCompound tag) {
        NbtCompound ts = tag.getCompound("Цветы");
        NbtCompound o = ts.getCompound("Особые");
        this.said = ts.getInt("Сказано");
        this.phraseIn = ts.contains("ФразаВ") ? ts.getLong("ФразаВ") : -4611686018427387904L;
        this.special.clear();
        for (String key : o.getKeys()) {
            Identifier kind = Identifier.tryParse((String)key);
            if (kind == null) continue;
            this.special.put(kind, o.getInt(key));
        }
    }

    record Gift(ItemStack what, Identifier kind, long throwName, long take, PlayerEntity offFrom, long to) {
    }

    record Choice(Identifier kind, Set<String> exists, ItemStack inHand) {
    }
}

