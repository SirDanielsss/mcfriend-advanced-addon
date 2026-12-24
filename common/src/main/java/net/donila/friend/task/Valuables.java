package net.donila.friend.task;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import net.donila.friend.McFriend;
import net.donila.friend.drop.Drops;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.talk.Lines;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public final class Valuables {
    public static final long BREAK_TIME = 1200L;
    static final long WAIT_FREE = 600L;
    static final String GOLD = "золотое яблоко";
    private final Deque<Valuables.Gift> wait = new ArrayDeque<>();
    private final Map<String, Long> phraseIn = new HashMap<>();

    public static String mark(ItemStack s) {
        if (s.isEmpty()) {
            return null;
        } else if (s.is(Items.ENCHANTED_GOLDEN_APPLE)) {
            return "зачарованное яблоко";
        } else if (s.is(Items.GOLDEN_APPLE)) {
            return "золотое яблоко";
        } else if (s.is(Items.DIAMOND)) {
            return "алмаз";
        } else if (s.is(Items.EMERALD)) {
            return "изумруд";
        } else if (s.is(Items.NETHERITE_INGOT)) {
            return "незерит";
        } else if (s.is(Items.TOTEM_OF_UNDYING)) {
            return "тотем";
        } else {
            return s.is(Items.ELYTRA) ? "элитры" : null;
        }
    }

    public void pickedUp(BoryaEntity who, Drops.Taken take) {
        String mark = mark(take.what());
        if (mark != null && take.from() != null) {
            boolean APPLE = take.what().is(Items.GOLDEN_APPLE) || take.what().is(Items.ENCHANTED_GOLDEN_APPLE);
            if (!APPLE || !who.hunger().waitAnswer() && !(who.tasks().current() instanceof Eat p && p.asked3())) {
                long now2 = who.level().getGameTime();
                if (Flowers.trouble(who) || Tools.silent(who)) {
                    McFriend.LOGGER.info("Боря: ценное {} от тебя — молча, беда", mark);
                } else if (this.onPrepBreakTime(mark, now2)) {
                    who.eyes().antic(9, 1.5F);
                    McFriend.LOGGER.info("Боря: ценное {} от тебя — перерыв, молча и с улыбкой", mark);
                } else {
                    this.wait.add(new Valuables.Gift(take.what().copyWithCount(1), mark, take.from(), now2));
                    McFriend.LOGGER.info("Боря: ценное {} от тебя — поднял, скажу", mark);
                }
            }
        }
    }

    Valuables.Gift first(BoryaEntity who) {
        long now2 = who.level().getGameTime();

        while (!this.wait.isEmpty()) {
            Valuables.Gift p = this.wait.peek();
            if (now2 - p.whenName() <= 600L && !this.onPrepBreakTime(p.mark(), now2) && p.offFrom() != null && p.offFrom().isAlive()) {
                return p;
            }

            this.wait.poll();
            McFriend.LOGGER.info("Боря: ценное {} — так и не сказал, молча", p.mark());
        }

        return null;
    }

    void willSay(Valuables.Gift p, long now2) {
        this.wait.remove(p);
        this.phraseIn.put(p.mark(), now2);
    }

    void forgets(Valuables.Gift p) {
        this.wait.remove(p);
    }

    static ResourceLocation kind(Valuables.Gift p) {
        return "золотое яблоко".equals(p.mark()) ? Lines.FOOD_GOLD : Lines.VALUABLE;
    }

    static Set<String> mark2(Valuables.Gift p) {
        return "золотое яблоко".equals(p.mark()) ? Set.of() : Set.of(p.mark());
    }

    private boolean onPrepBreakTime(String mark, long now2) {
        Long was = this.phraseIn.get(mark);
        return was != null && now2 - was < 1200L;
    }

    public void withoutBreakTime() {
        this.phraseIn.clear();
        this.wait.clear();
    }

    record Gift(ItemStack thing2, String mark, Player offFrom, long whenName) {
    }
}
