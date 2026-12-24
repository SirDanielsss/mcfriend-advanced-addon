/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.nodes;
import net.donila.friend.shim.Stacks;

import java.util.Arrays;
import java.util.List;
import java.util.Set;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;
import net.donila.friend.McFriend;
import net.donila.friend.box.Box;
import net.donila.friend.diary.Diary;
import net.donila.friend.drop.Toss;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.food.Food;
import net.donila.friend.meter.Meter;
import net.donila.friend.mind.Settings;
import net.donila.friend.nodes.Action;
import net.donila.friend.nodes.ChestWords;
import net.donila.friend.nodes.Question;
import net.donila.friend.nodes.Rules;
import net.donila.friend.nodes.Run;
import net.donila.friend.nodes.Step;
import net.donila.friend.talk.TalkAction;
import net.donila.friend.task.Gaze;
import net.donila.friend.task.Spots;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.inventory.Inventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemConvertible;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.predicate.entity.EntityPredicates;
import net.minecraft.util.registry.Registry;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.Hand;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.BlockView;

public final class Words {
    static final String YES = "да";
    static final String NO = "нет";
    static final int COSTLY_EVERY = 20;
    private static final Set<String> METERS = Set.of("сытость", "отношения", "желание внимания");
    static final double FAR = 64.0;
    static final int LOOK_GIVING = 30;
    private static final Set<String> EVENTS = Set.of("игрок дал");
    private static final int FULL = 20;

    private Words() {
    }

    private static String yes(boolean answer) {
        return answer ? YES : NO;
    }

    public static Question costly(final Question question) {
        return new Question(){
            private int askedAt = Integer.MIN_VALUE;
            private String answer;
            private PlayerEntity player;

            @Override
            public String ask(Run run) {
                int now = run.who.age;
                if (this.answer != null && now >= this.askedAt && now - this.askedAt < 20) {
                    run.player = this.player;
                    return this.answer;
                }
                this.answer = question.ask(run);
                this.askedAt = now;
                this.player = run.player;
                return this.answer;
            }
        };
    }

    private static String meter(String name) {
        if (!METERS.contains(name)) {
            throw new IllegalArgumentException("показателя «" + name + "» у Бори нет");
        }
        return name;
    }

    public static Question meterBelow(String meter, double number) {
        String name = Words.meter(meter);
        return run -> Words.yes(run.who.meters().value(name) < number);
    }

    public static Question meterAbove(String meter, double number) {
        String name = Words.meter(meter);
        return run -> Words.yes(run.who.meters().value(name) > number);
    }

    public static Question belt(String meter, double[] edges, String ... answers) {
        String name = Words.meter(meter);
        if (answers.length != edges.length + 1) {
            throw new IllegalArgumentException("у «" + name + "» поясов " + (edges.length + 1) + ", а ответов " + answers.length);
        }
        return run -> {
            Meter m = run.who.meters().get(name);
            if (!Arrays.equals(m.edges(), edges)) {
                throw new IllegalStateException("границы поясов «" + name + "» у показателя " + Arrays.toString(m.edges()) + ", а у этой ноды " + Arrays.toString(edges) + " — собранное из нод протухло, пересобери мод");
            }
            return answers[m.level()];
        };
    }

    public static Question sumBelow(String first, String second, double number) {
        String a = Words.meter(first);
        String b = Words.meter(second);
        return run -> Words.yes(run.who.meters().value(a) + run.who.meters().value(b) < number);
    }

    public static Action changeMeter(String meter, double delta) {
        String name = Words.meter(meter);
        return Words.instant(run -> run.who.meters().get(name).add(delta));
    }

    public static Question bagHas(String rule) {
        Predicate<ItemStack> fits = Rules.of(rule);
        return run -> Words.yes(Box.has(run.who.bag(), fits));
    }

    public static Question giftMatches(String rule) {
        Predicate<ItemStack> fits = Rules.of(rule);
        return run -> Words.yes(!run.gift().isEmpty() && fits.test(run.gift()));
    }

    public static Question chance(double share) {
        return run -> Words.yes(run.who.getEntityWorld().random.nextDouble() < share);
    }

    public static Question switchOn(String name) {
        if (!"ходить за мной".equals(name) && !"брать из моих сундуков".equals(name)) {
            throw new IllegalArgumentException("галочки «" + name + "» у Бори нет");
        }
        return run -> Words.yes(run.who.switched(name));
    }

    public static Question playerNear(double blocks) {
        return run -> {
            run.player = Words.nearest(run.who, blocks);
            return Words.yes(run.player != null);
        };
    }

    static PlayerEntity nearest(BoryaEntity who, double within) {
        return who.getEntityWorld().getClosestPlayer(who.getX(), who.getY(), who.getZ(), within, entity -> EntityPredicates.EXCEPT_SPECTATOR.test(entity) && entity.isAlive());
    }

    public static Action lookAt(final String what, double seconds, double until) {
        final int from = (int)Math.round(Math.max(0.0, seconds) * 20.0);
        final int to = (int)Math.round(Math.max(0.0, until) * 20.0);
        return new Action(){
            private int left;

            @Override
            public Step start(Run run) {
                this.goals2(run);
                this.left = to > from ? from + run.who.getEntityWorld().random.nextInt(to - from + 1) : from;
                return this.left <= 0 ? Step.DONE : Step.RUNNING;
            }

            @Override
            public Step tick(Run run) {
                if (--this.left > 0) {
                    return Step.RUNNING;
                }
                run.who.eyes().release2();
                run.lookAt = null;
                return Step.DONE;
            }

            @Override
            public void stop(Run run) {
                if (this.left > 0) {
                    run.who.eyes().release2();
                    run.lookAt = null;
                }
            }

            @Override
            public boolean gazes() {
                return true;
            }

            @Override
            public String doing() {
                return "смотрит";
            }

            private void goals2(Run run) {
                if ("вперёд себя".equals(what)) {
                    run.who.eyes().release2();
                    run.lookAt = null;
                    return;
                }
                if (!"игрока".equals(what)) {
                    throw new IllegalArgumentException("смотреть на «" + what + "» мод пока не умеет");
                }
                if (run.player == null) {
                    run.player = Words.nearest(run.who, 64.0);
                }
                if (run.player != null) {
                    run.who.eyes().look2((Entity)run.player);
                }
                run.lookAt = run.player;
            }
        };
    }

    public static Action goTo(String where) {
        return switch (where) {
            case "сундук" -> new ChestWords.Walk();
            case "игрок" -> new PlayerWalk(0);
            default -> throw new IllegalArgumentException("идти к «" + where + "» мод пока не умеет");
        };
    }

    public static Action comeTo(double blocks) {
        return new PlayerWalk(blocks);
    }

    public static Question chestNear(String whose, double blocks) {
        if (!"игрока".equals(whose)) {
            throw new IllegalArgumentException("сундуки «" + whose + "» книжка мест пока не различает");
        }
        return new ChestWords.Near(blocks);
    }

    public static Action putIntoChest(String rule) {
        return new ChestWords.Put(Rules.of(rule));
    }

    public static Action waitFor(double seconds, double until) {
        final int from = (int)Math.round(Math.max(0.0, seconds) * 20.0);
        final int to = (int)Math.round(Math.max(0.0, until) * 20.0);
        return new Action(){
            private int waited;
            private int ticks;

            @Override
            public Step start(Run run) {
                this.waited = 0;
                this.ticks = to > from ? from + run.who.getEntityWorld().random.nextInt(to - from + 1) : from;
                return this.ticks <= 0 ? Step.DONE : Step.RUNNING;
            }

            @Override
            public Step tick(Run run) {
                return ++this.waited >= this.ticks ? Step.DONE : Step.RUNNING;
            }

            @Override
            public String doing() {
                return "ждёт";
            }
        };
    }

    public static Question happened(String what, String rule, double minutes) {
        Words.event(what);
        if (minutes < 0.0) {
            throw new IllegalArgumentException("«" + what + "» за " + minutes + " минут — назад журнал не смотрит");
        }
        long within = Math.round(minutes * 60.0 * 20.0);
        if (within > Diary.life(what)) {
            throw new IllegalArgumentException("нода спрашивает про «" + what + "» за " + minutes + " минут, а журнал помнит его " + (double)Diary.life(what) / 1200.0 + ". Ответ был бы враньём — укороти вопрос или удлини память события");
        }
        Predicate<Diary.Entry> fits = Words.anything(rule) ? entry -> true : Words.byRule(Rules.of(rule));
        return run -> Words.yes(run.who.diary().happened(run.who.getEntityWorld().getTime(), what, within, fits));
    }

    private static String event(String name) {
        if (!EVENTS.contains(name)) {
            throw new IllegalArgumentException("события «" + name + "» мод не записывает. Есть: " + String.join((CharSequence)", ", EVENTS));
        }
        return name;
    }

    private static boolean anything(String rule) {
        return rule == null || rule.isBlank() || "что-нибудь".equals(rule);
    }

    private static Predicate<Diary.Entry> byRule(Predicate<ItemStack> fits) {
        return entry -> {
            ItemStack thing = Words.thing(entry.thing());
            return !thing.isEmpty() && fits.test(thing);
        };
    }

    static ItemStack thing(String name) {
        if (name == null || name.isEmpty()) {
            return ItemStack.EMPTY;
        }
        Identifier id = Identifier.tryParse((String)name);
        if (id == null) {
            return ItemStack.EMPTY;
        }
        Item item = (Item)Registry.ITEM.get(id);
        return item == Items.AIR ? ItemStack.EMPTY : new ItemStack((ItemConvertible)item);
    }

    public static Action talk(String name, String task, String wait, double seconds, String eye, double look, String ... answers) {
        boolean waiting = switch (wait) {
            case YES -> true;
            case NO -> false;
            default -> throw new IllegalArgumentException("ждать ответа — «да» или «нет», а не «" + wait + "»");
        };
        boolean looking = switch (eye == null ? "" : eye.trim()) {
            case YES, "" -> true;
            case NO -> false;
            default -> throw new IllegalArgumentException("зрительный контакт — «да» или «нет», а не «" + eye + "»");
        };
        if (name.isBlank()) {
            throw new IllegalArgumentException("у разговора нет имени — не понять, куда писать промт");
        }
        int held = look > 0.0 ? (int)Math.round(look * 20.0) : 0;
        return new TalkAction(name.trim(), task, List.of(answers), waiting, (int)Math.round(seconds), looking, held);
    }

    public static Question flagSet(String name) {
        return run -> Words.yes(run.who.notes().flag(name));
    }

    public static Action setFlag(String name) {
        return Words.instant(run -> run.who.notes().flag(name, true));
    }

    public static Action clearFlag(String name) {
        return Words.instant(run -> run.who.notes().flag(name, false));
    }

    public static Question markSet(String name) {
        return run -> Words.yes(run.who.notes().mark(name, run.who.getEntityWorld().getTime()));
    }

    public static Action setMark(String name, double seconds) {
        return Words.instant(run -> run.who.notes().mark(name, seconds, run.who.getEntityWorld().getTime()));
    }

    public static Question counterReached(String name, double number) {
        return run -> Words.yes((double)run.who.notes().count(name) >= number);
    }

    public static Action countUp(String name) {
        return Words.instant(run -> run.who.notes().bump(name));
    }

    public static Action resetCounters() {
        return Words.instant(run -> run.who.notes().resetAll());
    }

    public static Question foodThatFits() {
        return run -> {
            Meter satiety = run.who.meters().get("сытость");
            if (satiety == null) {
                return NO;
            }
            return Words.yes(!Food.best(run.who.bag(), satiety.max() - satiety.value()).isEmpty());
        };
    }

    public static Action eat(String how) {
        boolean modest = switch (how) {
            case "скромное" -> true;
            case "сытное" -> false;
            default -> throw new IllegalArgumentException("есть можно «скромное» или «сытное», а не «" + how + "»");
        };
        return Words.eating(run -> {
            Meter satiety = run.who.meters().get("сытость");
            double room = satiety == null ? 10.0 : satiety.max() - satiety.value();
            ItemStack food = modest ? Food.modest(run.who.bag(), room) : Food.best(run.who.bag(), room);
            return food.isEmpty() ? Food.smallest(run.who.bag()) : food;
        });
    }

    public static Action eatGift() {
        return Words.eating(run -> {
            ItemStack same = Words.alike(run.who.bag(), run.gift());
            if (same.isEmpty()) {
                McFriend.LOGGER.info("Боря: «съесть ту вещь» — {}", run.gift().isEmpty() ? "а вещи и не давали; иду дальше" : "«" + run.gift().getName().getString() + "» в мешке нет; иду дальше");
            }
            return same;
        });
    }

    public static Action giveBack() {
        return Words.instant(run -> {
            PlayerEntity to;
            ItemStack gift = run.gift();
            if (gift.isEmpty()) {
                McFriend.LOGGER.info("Боря: «вернуть ту вещь» — а вещи и не давали; иду дальше");
                return;
            }
            ItemStack back = Toss.take(run.who.bag(), gift, gift.getCount());
            if (back.isEmpty()) {
                McFriend.LOGGER.info("Боря: «вернуть ту вещь» — {} в мешке нет; иду дальше", gift.getName().getString());
                return;
            }
            PlayerEntity playerEntity = to = run.giver() != null ? run.giver() : run.player;
            if (to != null) {
                run.who.eyes().lookedAround2(new Vec3d(to.getX(), to.getEyeY(), to.getZ()), 30);
            }
            Toss.toss((LivingEntity)run.who, back, to == null ? null : to.getPos().add(0.0, 0.5, 0.0));
            McFriend.LOGGER.info("Боря: вернул {} {}", Toss.name(back), to == null ? "просто наземь" : "человеку " + to.getName().getString());
        });
    }

    public static Action giveTo(String rule, String how, int count, String which) {
        String mode;
        Predicate<ItemStack> fits = Rules.of(rule);
        String string = mode = how == null ? "" : how.trim();
        if (!("число".equals(mode) || "сколько не хватает".equals(mode) || "половину своего".equals(mode))) {
            throw new IllegalArgumentException("отдавать можно «число», «сколько не хватает» или «половину своего», а не «" + how + "»");
        }
        boolean modest = switch (which == null ? "" : which.trim()) {
            case "скромное", "" -> true;
            case "сытное" -> false;
            default -> throw new IllegalArgumentException("отдавать можно «скромное» или «сытное», а не «" + which + "»");
        };
        return Words.instant(run -> {
            PlayerEntity to;
            PlayerEntity playerEntity = to = run.player != null ? run.player : Words.nearest(run.who, 64.0);
            if (to == null) {
                McFriend.LOGGER.info("Боря: «отдать игроку» — а игрока рядом нет; иду дальше");
                return;
            }
            run.player = to;
            Inventory bag = run.who.bag();
            ItemStack pick = Words.pickOut(bag, fits, modest);
            if (pick.isEmpty()) {
                McFriend.LOGGER.info("Боря: «отдать игроку» — {} в мешке нет; иду дальше", rule);
                return;
            }
            int want = switch (mode) {
                case "сколько не хватает" -> toFill(to, pick);
                case "половину своего" -> Math.max(1, sameCount(bag, pick) / 2);
                default -> count;
            };
            ItemStack out = Toss.take(bag, pick, want);
            if (out.isEmpty()) {
                McFriend.LOGGER.info("Боря: «отдать игроку» — просил себя отдать {} шт., а отдавать нечего; иду дальше", want);
                return;
            }
            run.who.eyes().lookedAround2(new Vec3d(to.getX(), to.getEyeY(), to.getZ()), 30);
            Toss.toss((LivingEntity)run.who, out, to.getPos().add(0.0, 0.5, 0.0));
            McFriend.LOGGER.info("Боря: отдал {} человеку {}", Toss.name(out), to.getName().getString());
        });
    }

    private static ItemStack pickOut(Inventory bag, Predicate<ItemStack> fits, boolean modest) {
        ItemStack best = ItemStack.EMPTY;
        double mark = 0.0;
        if (bag == null) {
            return best;
        }
        for (int slot = 0; slot < bag.size(); ++slot) {
            ItemStack there = bag.getStack(slot);
            if (there.isEmpty() || !fits.test(there)) continue;
            double gives = Food.restores(there);
            if (!best.isEmpty() && !(modest ? gives < mark : gives > mark)) continue;
            best = there;
            mark = gives;
        }
        return best;
    }

    private static int sameCount(Inventory bag, ItemStack like) {
        int found = 0;
        for (int slot = 0; slot < bag.size(); ++slot) {
            ItemStack there = bag.getStack(slot);
            if (there.isEmpty() || !ItemStack.areEqual((ItemStack)there, (ItemStack)like)) continue;
            found += there.getCount();
        }
        return found;
    }

    private static int toFill(PlayerEntity to, ItemStack food) {
        double gives = Food.restores(food) * 2.0;
        if (gives <= 0.0) {
            return 1;
        }
        int missing = Math.max(0, 20 - to.getHungerManager().getFoodLevel());
        return Math.max(1, (int)Math.ceil((double)missing / gives));
    }

    private static ItemStack alike(Inventory bag, ItemStack want) {
        if (bag == null || want == null || want.isEmpty()) {
            return ItemStack.EMPTY;
        }
        for (int slot = 0; slot < bag.size(); ++slot) {
            ItemStack stack = bag.getStack(slot);
            if (stack.isEmpty() || !ItemStack.areEqual((ItemStack)stack, (ItemStack)want)) continue;
            return stack;
        }
        return ItemStack.EMPTY;
    }

    private static Action eating(final Function<Run, ItemStack> choose) {
        return new Action(){
            private ItemStack food = ItemStack.EMPTY;
            private boolean dressed;
            private ItemStack costume = ItemStack.EMPTY;
            private int pause;
            private int waited;
            private int chewed;
            private int chewing;

            @Override
            public Step start(Run run) {
                this.food = (ItemStack)choose.apply(run);
                if (this.food.isEmpty()) {
                    return Step.DONE;
                }
                ItemStack held = run.who.getMainHandStack();
                if (held.isEmpty() || run.who.stow(held).isEmpty()) {
                    this.costume = Stacks.copyWithCount(this.food, 1);
                    run.who.setStackInHand(Hand.MAIN_HAND, this.costume);
                    run.who.setEquipmentDropChance(EquipmentSlot.MAINHAND, 0.0f);
                    this.dressed = true;
                }
                this.pause = Settings.get().eatPause();
                this.waited = 0;
                this.chewed = 0;
                this.chewing = Math.max(1, Food.chewTicks(this.food) - 1);
                return Step.RUNNING;
            }

            @Override
            public Step tick(Run run) {
                if (this.food.isEmpty()) {
                    this.undress(run);
                    return Step.DONE;
                }
                if (this.waited < this.pause) {
                    ++this.waited;
                    if (this.waited == this.pause && this.dressed) {
                        run.who.setCurrentHand(Hand.MAIN_HAND);
                    }
                    return Step.RUNNING;
                }
                if (++this.chewed < this.chewing) {
                    return Step.RUNNING;
                }
                if (this.dressed && !run.who.isUsingItem()) {
                    this.undress(run);
                    return Step.DONE;
                }
                if (this.dressed) {
                    run.who.clearActiveItem();
                }
                String name = this.food.getName().getString();
                double gives = Food.eat(run.who.bag(), this.food);
                Meter satiety = run.who.meters().get("сытость");
                if (satiety != null) {
                    satiety.add(gives);
                }
                run.who.tired().ate(run.who);
                run.who.getEntityWorld().playSound(null, run.who.getX(), run.who.getY(), run.who.getZ(), SoundEvents.ENTITY_PLAYER_BURP, SoundCategory.NEUTRAL, 0.4f, 1.0f);
                McFriend.LOGGER.info("Боря: съел {} — сытости прибыло {}", name, String.format("%.1f", gives));
                this.undress(run);
                return Step.DONE;
            }

            @Override
            public void stop(Run run) {
                run.who.clearActiveItem();
                this.undress(run);
            }

            private void undress(Run run) {
                this.food = ItemStack.EMPTY;
                if (!this.dressed) {
                    return;
                }
                this.dressed = false;
                if (run.who.getMainHandStack() == this.costume) {
                    run.who.setStackInHand(Hand.MAIN_HAND, ItemStack.EMPTY);
                    run.who.setEquipmentDropChance(EquipmentSlot.MAINHAND, 2.0f);
                } else {
                    Words.strip(run.who.bag(), this.costume);
                }
                this.costume = ItemStack.EMPTY;
            }

            @Override
            public String doing() {
                return "ест";
            }
        };
    }

    private static void strip(Inventory bag, ItemStack stack) {
        for (int slot = 0; slot < bag.size(); ++slot) {
            if (bag.getStack(slot) != stack) continue;
            bag.setStack(slot, ItemStack.EMPTY);
            bag.markDirty();
            return;
        }
    }

    private static Action instant(final Consumer<Run> what) {
        return new Action(){

            @Override
            public Step start(Run run) {
                what.accept(run);
                return Step.DONE;
            }

            @Override
            public Step tick(Run run) {
                return Step.DONE;
            }
        };
    }

    static final class PlayerWalk
    implements Action {
        static final double DEFAULT = 4.0;
        static final double NEAREST = 1.0;
        static final double FARTHEST = 16.0;
        static final double REAIM = 3.0;
        static final int CHECK = 10;
        static final int GIVE_UP = 1200;
        private final double close;
        private final int inner;
        private final int outer;
        private final double reaim;
        private PlayerEntity player;
        private Vec3d aimedAt;
        private int trip = -1;
        private int walked;
        private int nextCheck;

        PlayerWalk(double blocks) {
            double want = Math.max(1.0, Math.min(16.0, blocks));
            this.outer = (int)Math.round(want);
            this.inner = Math.max(1, this.outer - 2);
            this.close = Math.max(1.0, want - 1.0);
            this.reaim = Math.max(1.0, Math.min(3.0, this.close));
        }

        @Override
        public Step start(Run run) {
            this.player = run.player != null ? run.player : Words.nearest(run.who, 64.0);
            this.trip = -1;
            this.walked = 0;
            if (this.player == null) {
                return Step.done("не дошёл");
            }
            run.player = this.player;
            return this.close(run) ? Step.done("дошёл") : this.aim(run);
        }

        @Override
        public Step tick(Run run) {
            BoryaEntity who = run.who;
            if (this.player.removed || !this.player.isAlive()) {
                this.stop(run);
                return Step.done("не дошёл");
            }
            Gaze.eye3(who, (Entity)this.player);
            if (this.close(run)) {
                this.stop(run);
                return Step.done("дошёл");
            }
            if (!this.mine(who)) {
                Gaze.release2(who, this.player);
                return Step.done((double)who.distanceTo((Entity)this.player) <= (double)this.outer + 1.0 ? "дошёл" : "не дошёл");
            }
            if (++this.walked > 1200) {
                this.stop(run);
                return Step.done("не дошёл");
            }
            if (who.age >= this.nextCheck) {
                this.nextCheck = who.age + 10;
                if (this.player.getPos().squaredDistanceTo(this.aimedAt) > this.reaim * this.reaim) {
                    return this.aim(run);
                }
            }
            return Step.RUNNING;
        }

        @Override
        public void stop(Run run) {
            if (this.mine(run.who)) {
                run.who.stop();
            }
            Gaze.release2(run.who, this.player);
        }

        @Override
        public String doing() {
            return "идёт к игроку";
        }

        @Override
        public boolean gazes() {
            return true;
        }

        private boolean close(Run run) {
            return (double)run.who.distanceTo((Entity)this.player) <= this.close;
        }

        private boolean mine(BoryaEntity who) {
            return this.trip >= 0 && who.trip() == this.trip;
        }

        private Step aim(Run run) {
            BoryaEntity who = run.who;
            BlockPos spot = Spots.near((BlockView)who.getEntityWorld(), Spots.of(who.getEntityWorld()), this.player.getBlockPos(), this.inner, this.outer, 4, 3, who.getBlockPos(), who.getHeight());
            if (spot == null) {
                this.stop(run);
                return Step.done("не дошёл");
            }
            who.WalkTo(spot);
            this.aimedAt = this.player.getPos();
            this.trip = who.trip();
            this.nextCheck = who.age + 10;
            return Step.RUNNING;
        }
    }
}

