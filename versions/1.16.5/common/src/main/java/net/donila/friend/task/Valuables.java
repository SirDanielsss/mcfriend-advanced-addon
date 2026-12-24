/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.task;
import net.donila.friend.shim.Stacks;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import net.donila.friend.McFriend;
import net.donila.friend.drop.Drops;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.talk.Lines;
import net.donila.friend.task.Task;
import net.donila.friend.task.Tools;
import net.donila.friend.task.Eat;
import net.donila.friend.task.Flowers;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.Identifier;

public final class Valuables {
    public static final long BREAK_TIME = 1200L;
    static final long WAIT_FREE = 600L;
    static final String GOLD = "золотое яблоко";
    private final Deque<Gift> wait = new ArrayDeque<Gift>();
    private final Map<String, Long> phraseIn = new HashMap<String, Long>();

    public static String mark(ItemStack s) {
        if (s.isEmpty()) {
            return null;
        }
        if (s.getItem() == Items.ENCHANTED_GOLDEN_APPLE) {
            return "зачарованное яблоко";
        }
        if (s.getItem() == Items.GOLDEN_APPLE) {
            return GOLD;
        }
        if (s.getItem() == Items.DIAMOND) {
            return "алмаз";
        }
        if (s.getItem() == Items.EMERALD) {
            return "изумруд";
        }
        if (s.getItem() == Items.NETHERITE_INGOT) {
            return "незерит";
        }
        if (s.getItem() == Items.TOTEM_OF_UNDYING) {
            return "тотем";
        }
        return s.getItem() == Items.ELYTRA ? "элитры" : null;
    }

    public void pickedUp(BoryaEntity who, Drops.Taken take) {
        Eat p;
        Task task;
        boolean APPLE;
        String mark = Valuables.mark(take.what());
        if (mark == null || take.from() == null) {
            return;
        }
        boolean bl = APPLE = take.what().getItem() == Items.GOLDEN_APPLE || take.what().getItem() == Items.ENCHANTED_GOLDEN_APPLE;
        if (APPLE && (who.hunger().waitAnswer() || (task = who.tasks().current()) instanceof Eat && (p = (Eat)task).asked3())) {
            return;
        }
        long now2 = who.getEntityWorld().getTime();
        if (Flowers.trouble(who) || Tools.silent(who)) {
            McFriend.LOGGER.info("Боря: ценное {} от тебя — молча, беда", mark);
            return;
        }
        if (this.onPrepBreakTime(mark, now2)) {
            who.eyes().antic(9, 1.5f);
            McFriend.LOGGER.info("Боря: ценное {} от тебя — перерыв, молча и с улыбкой", mark);
            return;
        }
        this.wait.add(new Gift(Stacks.copyWithCount(take.what(), 1), mark, take.from(), now2));
        McFriend.LOGGER.info("Боря: ценное {} от тебя — поднял, скажу", mark);
    }

    Gift first(BoryaEntity who) {
        long now2 = who.getEntityWorld().getTime();
        while (!this.wait.isEmpty()) {
            Gift p = this.wait.peek();
            if (now2 - p.whenName() > 600L || this.onPrepBreakTime(p.mark(), now2) || p.offFrom() == null || !p.offFrom().isAlive()) {
                this.wait.poll();
                McFriend.LOGGER.info("Боря: ценное {} — так и не сказал, молча", p.mark());
                continue;
            }
            return p;
        }
        return null;
    }

    void willSay(Gift p, long now2) {
        this.wait.remove(p);
        this.phraseIn.put(p.mark(), now2);
    }

    void forgets(Gift p) {
        this.wait.remove(p);
    }

    static Identifier kind(Gift p) {
        return GOLD.equals(p.mark()) ? Lines.FOOD_GOLD : Lines.VALUABLE;
    }

    static Set<String> mark2(Gift p) {
        return GOLD.equals(p.mark()) ? Set.of() : Set.of(p.mark());
    }

    private boolean onPrepBreakTime(String mark, long now2) {
        Long was = this.phraseIn.get(mark);
        return was != null && now2 - was < 1200L;
    }

    public void withoutBreakTime() {
        this.phraseIn.clear();
        this.wait.clear();
    }

    record Gift(ItemStack thing2, String mark, PlayerEntity offFrom, long whenName) {
    }
}

