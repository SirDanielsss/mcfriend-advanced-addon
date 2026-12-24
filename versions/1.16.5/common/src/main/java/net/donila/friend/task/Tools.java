/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.task;
import net.donila.friend.shim.ItemOwner;
import net.minecraft.item.HoeItem;
import net.minecraft.item.ShovelItem;
import net.minecraft.item.AxeItem;
import net.minecraft.item.PickaxeItem;
import net.donila.friend.shim.Stacks;
import net.minecraft.text.TranslatableText;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.IdentityHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.donila.friend.McFriend;
import net.donila.friend.drop.Drops;
import net.donila.friend.drop.Toss;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.entity.BoryaSack;
import net.donila.friend.item.FormerOwnerPickaxe;
import net.donila.friend.mind.Settings;
import net.donila.friend.skills.OpenSkills;
import net.donila.friend.talk.Lines;
import net.donila.friend.task.Follow;
import net.donila.friend.task.Grumble;
import net.donila.friend.task.Pickup;
import net.donila.friend.task.Task;
import net.donila.friend.task.Blocks;
import net.donila.friend.task.BringBack;
import net.donila.friend.task.HoldsFish;
import net.donila.friend.task.Tool;
import net.donila.friend.task.Pickaxe;
import net.donila.friend.task.Received;
import net.donila.friend.task.GivesWay;
import net.donila.friend.task.Flowers;
import net.donila.friend.wood.Request;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.inventory.Inventory;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.item.ToolItem;
import net.minecraft.item.ToolMaterials;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtList;
import net.minecraft.tag.ItemTags;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Hand;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Vec3d;

public final class Tools {
    public static final long BREAK_TIME = 1200L;
    private static final double RETURN_DISTANCE_SQUARED = 32.0 * 32.0;
    static final int IN_PLACE = 30;
    static final int WITH_TAKE = 12;
    static final int WAIT_HAND = 60;
    static final double ALMOST = 0.1;
    static final double ANGRY_NEAREST = 16.0;
    private final List<Gift> wait = new ArrayList<Gift>();
    private final Map<ItemStack, UUID> temporaryGifts = new IdentityHashMap<>();
    private NbtList raw;
    private final Map<Genus, Long> phraseIn = new EnumMap<Genus, Long>(Genus.class);
    static final int OCCUPIED_RECENTLY = 200;
    private long occupiedIn = -4611686018427387904L;
    public static volatile String lastHintText;

    public static Genus genus(ItemStack s) {
        if (s.isEmpty()) {
            return null;
        }
        if (s.getItem() instanceof PickaxeItem) {
            return Genus.PICKAXE;
        }
        if (s.getItem() instanceof AxeItem) {
            return Genus.AXE;
        }
        if (s.getItem() instanceof ShovelItem) {
            return Genus.SHOVEL;
        }
        if (s.getItem() instanceof HoeItem) {
            return Genus.HOE;
        }
        return s.getItem() == Items.FISHING_ROD ? Genus.ROD_N : null;
    }

    public static boolean judgment2(BoryaEntity who, ItemStack s) {
        Genus r2 = Tools.genus(s);
        return r2 != null && (r2 != Genus.AXE || !Tools.waitAxe(who));
    }

    static boolean waitAxe(BoryaEntity who) {
        Request r2 = who.firewood();
        return r2 != null && r2.step2 == Request.Step.AXE && "топор".equals(r2.question);
    }

    static boolean silent(BoryaEntity who) {
        return Flowers.trouble(who) || who.enemy().nearby(who, 16.0);
    }

    boolean free(BoryaEntity who) {
        return !(!Flowers.free(who) && !Follow.selfStands(who) || who.tasks().current() instanceof Blocks || who.tasks().current() instanceof Pickup && who.getEntityWorld().getTime() - this.occupiedIn <= 200L);
    }

    private void taskRemember(BoryaEntity who) {
        Task task2 = who.tasks().current();
        if (task2 == null || Flowers.free(who) && !(task2 instanceof Blocks) || task2 instanceof Pickup || task2 instanceof Tool || task2 instanceof Received || task2 instanceof BringBack || task2 instanceof HoldsFish || task2 instanceof Follow || Tools.againWait(who) || Tools.silent(who)) {
            return;
        }
        this.occupiedIn = who.getEntityWorld().getTime();
    }

    private static boolean onPrepMove(BoryaEntity who) {
        return who.tasks().current() instanceof Follow && !Follow.standsWithYou(who);
    }

    private static boolean againWait(BoryaEntity who) {
        Task task2 = who.tasks().current();
        return task2 instanceof Grumble || task2 instanceof GivesWay;
    }

    private boolean onPrepBreakTime(Genus genus, long now2) {
        Long was = this.phraseIn.get(genus);
        return was != null && now2 - was < 1200L;
    }

    public void withoutBreakTime() {
        this.phraseIn.clear();
    }

    public void pickedUp(BoryaEntity who, Drops.Taken take) {
        Genus genus = Tools.genus(take.what());
        if (genus == null || take.from() == null || Tools.waitAxe(who)) {
            return;
        }
        long now2 = who.getEntityWorld().getTime();
        this.wait.add(new Gift(Stacks.copyWithCount(take.what(), 1), genus, take.from(), now2 - (long)take.age(), now2, false));
        McFriend.LOGGER.info("Боря: инструмент {} от тебя — поднял", take.what().getItem());
    }

    public void tick(BoryaEntity who) {
        if (this.raw != null) {
            for (int i = 0; i < this.raw.size(); i++) {
                NbtCompound entry = this.raw.getCompound(i);
                NbtCompound stored = entry.contains("Предмет", 10) ? entry.getCompound("Предмет") : entry;
                ItemStack stack = ItemStack.fromNbt(stored);
                if (!stack.isEmpty()) {
                    UUID giver = entry.containsUuid("Даритель") ? entry.getUuid("Даритель") : null;
                    this.temporaryGifts.put(stack, giver);
                }
            }
            this.raw = null;
        }
        if (!this.temporaryGifts.isEmpty() && who.age % 20 == 0 && !(who.tasks().current() instanceof Tool)) {
            this.temporaryGifts.entrySet().removeIf(entry ->
                this.wait.stream().noneMatch(gift -> gift.nowhere() && gift.what() == entry.getKey())
                    && this.returnTemporary(who, entry.getKey(), entry.getValue()));
        }
        this.taskRemember(who);
        if (who.age % 10 == 5) {
            this.nowhereSearch(who);
        }
        if (this.wait.isEmpty() || who.tasks().current() instanceof Tool) {
            return;
        }
        long now2 = who.getEntityWorld().getTime();
        Gift first = this.wait.get(0);
        if (Tools.silent(who)) {
            this.withoutHand(who, Mode.SILENT);
            return;
        }
        if (this.allOnPrepBreakTime(now2)) {
            this.withoutHand(who, Mode.WITHOUT_HAND);
            return;
        }
        if (this.free(who) || Tools.againWait(who)) {
            if (now2 - first.take() > 60L) {
                this.withoutHand(who, Mode.WITHOUT_HAND);
            }
            return;
        }
        if (now2 - first.take() >= 12L) {
            this.withoutHand(who, Tools.onPrepMove(who) ? Mode.ON_PREP_MOVE : Mode.OCCUPIED);
        }
    }

    boolean waitHand(BoryaEntity who) {
        if (this.wait.isEmpty() || Tools.silent(who) || Tools.waitAxe(who)) {
            return false;
        }
        long now2 = who.getEntityWorld().getTime();
        return now2 - this.wait.get(0).take() <= 60L && !this.allOnPrepBreakTime(now2);
    }

    private boolean allOnPrepBreakTime(long now2) {
        for (Gift p : this.batch()) {
            if (this.onPrepBreakTime(p.genus(), now2)) continue;
            return false;
        }
        return true;
    }

    private List<Gift> batch() {
        Gift first = this.wait.get(0);
        ArrayList<Gift> batch = new ArrayList<Gift>();
        for (Gift p : this.wait) {
            if (Math.abs(p.throwName() - first.throwName()) > 30L) continue;
            batch.add(p);
        }
        return batch;
    }

    void withoutHand(BoryaEntity who, Mode mode2) {
        Choice choice = this.choice(who, mode2);
        if (choice == null) {
            this.wait.clear();
            return;
        }
        this.accepted2(who, choice, mode2);
        this.threw2(who, choice);
        if (choice.kind() != null) {
            who.answer2(choice.kind(), choice.offFrom(), choice.mark2());
        }
    }

    private void nowhereSearch(BoryaEntity who) {
        if (Tools.waitAxe(who) || Tools.silent(who)) {
            return;
        }
        long now2 = who.getEntityWorld().getTime();
        double hand = Settings.get().pickupReach();
        for (ItemEntity e : who.getEntityWorld().getEntitiesByClass(ItemEntity.class, who.getBoundingBox().expand(hand, 0.5, hand), in -> in.isAlive() && Drops.AGED.test((ItemEntity)in) && Drops.notFrom((Entity)who).test((ItemEntity)in) && ItemOwner.of(in) instanceof PlayerEntity && Tools.genus(in.getStack()) != null && !who.flowerTrash((ItemEntity)in))) {
            SimpleInventory sack;
            ItemStack lying = e.getStack();
            Genus genus = Tools.genus(lying);
            Inventory inventory = who.bag();
            boolean fits = !(inventory instanceof SimpleInventory) || (sack = (SimpleInventory)inventory).canInsert(lying);
            Entity owner = ItemOwner.of(e);
            if (fits || this.onPrepBreakTime(genus, now2) || !(owner instanceof PlayerEntity)) continue;
            PlayerEntity offFrom = (PlayerEntity)owner;
            ItemStack take = lying.copy();
            who.sendPickup((Entity)e, take.getCount());
            e.remove();
            this.temporaryGifts.put(take, offFrom.getUuid());
            this.wait.add(new Gift(take, genus, offFrom, now2 - (long)e.getItemAge(), now2, true));
            McFriend.LOGGER.info("Боря: инструмент {} от тебя — класть некуда, мешок полон: подержу и верну", take.getItem());
        }
    }

    private static List<ItemStack> exists(BoryaEntity who, Genus genus) {
        ArrayList<ItemStack> all = new ArrayList<ItemStack>();
        if (Tools.genus(who.getMainHandStack()) == genus) {
            all.add(who.getMainHandStack());
        }
        for (int i = 0; i < who.bag().size(); ++i) {
            ItemStack s = who.bag().getStack(i);
            if (Tools.genus(s) != genus) continue;
            all.add(s);
        }
        return all;
    }

    private static int weight(ItemStack s) {
        return BoryaSack.weightTool(s);
    }

    static boolean almost(ItemStack s) {
        return s.isDamageable() && s.getMaxDamage() > 0 && (double)(s.getMaxDamage() - s.getDamage()) < 0.1 * (double)s.getMaxDamage();
    }

    Choice choice(BoryaEntity who, Mode mode2) {
        if (this.wait.isEmpty()) {
            return null;
        }
        long now2 = who.getEntityWorld().getTime();
        List<Gift> batch = this.batch();
        EnumMap<Genus, List<ItemStack>> was = new EnumMap<Genus, List<ItemStack>>(Genus.class);
        IdentityHashMap<Gift, ItemStack> whose = new IdentityHashMap<Gift, ItemStack>();
        Set lifted = Collections.newSetFromMap(new IdentityHashMap());
        block0: for (Gift p : batch) {
            if (p.nowhere()) {
                if (this.temporaryGifts.containsKey(p.what())) {
                    whose.put(p, p.what());
                }
                continue;
            }
            for (ItemStack s : was.computeIfAbsent(p.genus(), r2 -> Tools.exists(who, r2))) {
                if (lifted.contains(s) || !ItemStack.areEqual((ItemStack)s, (ItemStack)p.what())) continue;
                lifted.add(s);
                whose.put(p, s);
                continue block0;
            }
        }
        for (List all : was.values()) {
            all.removeIf(lifted::contains);
        }
        IdentityHashMap<Gift, Result> result2 = new IdentityHashMap<Gift, Result>();
        ArrayList<GiveBack> back = new ArrayList<GiveBack>();
        ArrayList<ItemStack> notAlongStrength = new ArrayList<ItemStack>();
        StringBuilder word = new StringBuilder();
        for (Gift p : batch) {
            Result result;
            ItemStack s = (ItemStack)whose.get(p);
            if (s == null) continue;
            if (p.genus() == Genus.ROD_N) {
                result = Result.ROD_N;
            } else if (!BoryaSack.alongStrength(s)) {
                result = Result.NOT_ALONG_STRENGTH;
                notAlongStrength.add(s);
            } else if (p.nowhere()) {
                result = Result.NOWHERE;
            } else {
                List own = (List)was.get(p.genus());
                own.sort(Comparator.comparingInt(Tools::weight).reversed());
                int n = own.size();
                int in2 = Tools.weight(s);
                result = n == 0 ? Result.THANKS : (in2 > Tools.weight((ItemStack)own.get(0)) ? Result.BEST_IN_DOES : (n == 1 ? Result.STOCK : (in2 > Tools.weight((ItemStack)own.get(1)) ? Result.BEST_STOCK : Result.THIRD)));
                if (result == Result.THIRD) {
                    back.add(new GiveBack(s, false));
                } else {
                    if (n >= 2) {
                        int worst;
                        for (worst = n - 1; worst >= 0 && FormerOwnerPickaxe.she((ItemStack)own.get(worst)); --worst) {
                        }
                        if (worst >= 0) {
                            back.add(new GiveBack((ItemStack)own.remove(worst), false));
                        }
                    }
                    own.add(s);
                }
            }
            if (result == Result.ROD_N || result == Result.NOT_ALONG_STRENGTH || result == Result.NOWHERE) {
                back.add(new GiveBack(s, p.nowhere()));
            }
            result2.put(p, result);
            word.append(s.getItem()).append(' ').append(result).append(this.onPrepBreakTime(p.genus(), now2) ? " (перерыв)" : "").append("; ");
        }
        PlayerEntity offFrom = batch.get(0).offFrom();
        if (mode2 == Mode.SILENT) {
            back.removeIf(in -> !in.nowhere());
            notAlongStrength.clear();
            return new Choice(null, Set.of(), ItemStack.EMPTY, false, false, back, batch, Set.of(), offFrom, notAlongStrength, word.toString());
        }
        ArrayList<Gift> loud = new ArrayList<Gift>();
        for (Gift p : batch) {
            if (!result2.containsKey(p) || this.onPrepBreakTime(p.genus(), now2)) continue;
            loud.add(p);
        }
        if (loud.isEmpty()) {
            return new Choice(null, Set.of(), ItemStack.EMPTY, false, false, back, batch, Set.of(), offFrom, notAlongStrength, word.toString());
        }
        LinkedHashSet<Genus> sort = new LinkedHashSet<Genus>();
        boolean leftBehind = false;
        for (Gift p : loud) {
            sort.add(p.genus());
            leftBehind |= ((Result)(result2.get(p))).leftBehind();
        }
        Gift b = (Gift)loud.get(0);
        ItemStack HIS = (ItemStack)whose.get(b);
        Result result = (Result)(result2.get(b));
        if (loud.size() >= 2 && leftBehind) {
            return new Choice(mode2 == Mode.OCCUPIED ? Lines.GIFT_OCCUPIED : Lines.GIFT_MANY, Set.of(), HIS, false, false, back, batch, sort, offFrom, notAlongStrength, word.toString());
        }
        if (mode2 == Mode.OCCUPIED && result.leftBehind()) {
            return new Choice(Lines.GIFT_OCCUPIED, Set.of(), HIS, false, false, back, batch, sort, offFrom, notAlongStrength, word.toString());
        }
        if (result.leftBehind() && Tools.almost(HIS)) {
            return new Choice(Lines.GIFT_ALMOST, Set.of(), HIS, false, false, back, batch, sort, offFrom, notAlongStrength, word.toString());
        }
        boolean onPrepThing = result.hold() && result != Result.BEST_STOCK;
        return new Choice(Tools.kind(b.genus(), result), Tools.mark2(b.genus(), result, HIS), HIS, onPrepThing, result.hold(), back, batch, sort, offFrom, notAlongStrength, word.toString());
    }

    private static Identifier kind(Genus genus, Result result) {
        return switch (result.ordinal()) {
            default -> throw new IllegalStateException(null, null);
            case 6 -> Lines.GIFT_ROD_N;
            case 7 -> Lines.GIFT_NOWHERE;
            case 5 -> {
                if (genus == Genus.SHOVEL) {
                    yield Lines.SHOVEL_NOT_CAN;
                }
                yield Lines.gift2(genus.name, "too_good");
            }
            case 0 -> Lines.gift2(genus.name, "thanks");
            case 1 -> Lines.gift2(genus.name, "spare");
            case 2 -> Lines.gift2(genus.name, "third");
            case 3 -> Lines.gift2(genus.name, "better_spare");
            case 4 -> Lines.gift2(genus.name, "better_main");
        };
    }

    private static Set<String> mark2(Genus genus, Result result, ItemStack what) {
        boolean he;
        Item item;
        if (result != Result.NOT_ALONG_STRENGTH || !((item = what.getItem()) instanceof ToolItem)) {
            return Set.of();
        }
        ToolItem t = (ToolItem)item;
        boolean bl = he = genus == Genus.AXE;
        String material = t.getMaterial() == ToolMaterials.WOOD ? (he ? "деревянный" : "деревянная") : (t.getMaterial() == ToolMaterials.STONE ? (he ? "каменный" : "каменная") : (t.getMaterial() == ToolMaterials.IRON ? (he ? "железный" : "железная") : (t.getMaterial() == ToolMaterials.GOLD ? (he ? "золотой" : "золотая") : (t.getMaterial() == ToolMaterials.DIAMOND ? (he ? "алмазный" : "алмазная") : (he ? "незеритовый" : "незеритовая")))));
        return genus == Genus.SHOVEL ? Set.of("лопата", material) : Set.of(material);
    }

    void accepted2(BoryaEntity who, Choice choice, Mode mode2) {
        long now2 = who.getEntityWorld().getTime();
        this.wait.removeAll(choice.batch());
        for (Genus r2 : choice.sort()) {
            this.phraseIn.put(r2, now2);
        }
        if (choice.kind() == null && mode2 != Mode.SILENT) {
            who.eyes().antic(9, 1.5f);
        }
        for (ItemStack s : choice.notAlongStrength()) {
            String key;
            Genus r2 = Tools.genus(s);
            lastHintText = key = r2 == Genus.SHOVEL ? "mcfriend.gear.no_shovel" : (r2 == Genus.HOE ? "mcfriend.gear.no_hoe" : (r2 == Genus.PICKAXE ? (!OpenSkills.mine() ? "mcfriend.gear.no_pickaxe_branch" : (!Pickaxe.can() ? "mcfriend.gear.no_pickaxe_learn" : "mcfriend.gear.no_pickaxe")) : "mcfriend.gear.no_axe"));
            choice.offFrom().sendMessage((Text)new TranslatableText((String)key).formatted(Formatting.GRAY), false);
        }
        McFriend.LOGGER.info("Боря: инструменты, {} — {}фраза {}, обратно {} шт.", new Object[]{mode2, choice.word(), choice.kind() == null ? "молча" : choice.kind().getPath(), choice.back().size()});
    }

    void threw2(BoryaEntity who, Choice choice) {
        for (GiveBack in : choice.back()) {
            this.threw2(who, in, choice.offFrom());
        }
    }

    private void threw2(BoryaEntity who, GiveBack in, PlayerEntity offFrom) {
        Vec3d whereTo;
        ItemStack s = in.what();
        Vec3d vec3d = whereTo = offFrom != null ? offFrom.getPos() : who.getPos();
        if (in.nowhere()) {
            this.returnTemporary(who, s);
            return;
        }
        ItemStack take = this.takeOut(who, s, true);
        if (take.isEmpty()) {
            take = this.takeOut(who, s, false);
        }
        if (!take.isEmpty()) {
            Toss.underFeet((LivingEntity)who, take, whereTo);
        }
    }

    private void returnTemporary(BoryaEntity who, ItemStack stack) {
        if (this.temporaryGifts.containsKey(stack)
            && this.returnTemporary(who, stack, this.temporaryGifts.get(stack))) {
            this.temporaryGifts.remove(stack);
        }
    }

    private boolean returnTemporary(BoryaEntity who, ItemStack stack, UUID giver) {
        if (giver == null) {
            // Старые сохранения содержат только стек, без UUID дарителя.
            ItemEntity returned = new ItemEntity(who.getEntityWorld(), who.getX(), who.getY(), who.getZ(), stack.copy());
            returned.setThrower(who.getUuid());
            returned.setPickupDelay(10);
            return who.getEntityWorld().spawnEntity(returned);
        }

        PlayerEntity player = who.getEntityWorld().getPlayerByUuid(giver);
        if (player == null || !player.isAlive() || player.isSpectator() || who.squaredDistanceTo(player) > RETURN_DISTANCE_SQUARED) {
            return false;
        }
        int slot = player.inventory.getEmptySlot();
        if (slot < 0) {
            return false;
        }

        player.inventory.setStack(slot, stack);
        player.inventory.markDirty();
        return true;
    }

    private ItemStack takeOut(BoryaEntity who, ItemStack s, boolean that) {
        ItemStack inHand = who.getMainHandStack();
        if (that ? inHand == s : ItemStack.areEqual((ItemStack)inHand, (ItemStack)s)) {
            who.setStackInHand(Hand.MAIN_HAND, ItemStack.EMPTY);
            return inHand;
        }
        for (int i = 0; i < who.bag().size(); ++i) {
            ItemStack there2 = who.bag().getStack(i);
            if (there2.isEmpty() || !(that ? there2 == s : ItemStack.areEqual((ItemStack)there2, (ItemStack)s))) continue;
            who.bag().setStack(i, ItemStack.EMPTY);
            return there2;
        }
        return ItemStack.EMPTY;
    }

    public void saved(NbtCompound TAG) {
        NbtCompound i2 = new NbtCompound();
        NbtCompound whenName = new NbtCompound();
        for (Map.Entry<Genus, Long> one : this.phraseIn.entrySet()) {
            whenName.putLong(one.getKey().name, one.getValue().longValue());
        }
        i2.put("Фраза", (NbtElement)whenName);
        NbtList thing = this.raw != null ? this.raw.copy() : new NbtList();
        for (Map.Entry<ItemStack, UUID> entry : this.temporaryGifts.entrySet()) {
            NbtCompound stored = new NbtCompound();
            if (entry.getValue() != null) {
                stored.putUuid("Даритель", entry.getValue());
            }
            stored.put("Предмет", entry.getKey().writeNbt(new NbtCompound()));
            thing.add(stored);
        }
        if (!thing.isEmpty()) {
            i2.put("Некуда", (NbtElement)thing);
        }
        TAG.put("Инструменты", (NbtElement)i2);
    }

    public void readIt(NbtCompound TAG) {
        NbtCompound i2 = TAG.getCompound("Инструменты");
        NbtCompound whenName = i2.getCompound("Фраза");
        this.phraseIn.clear();
        for (Genus r2 : Genus.values()) {
            if (!whenName.contains(r2.name)) continue;
            this.phraseIn.put(r2, whenName.getLong(r2.name));
        }
        this.wait.clear();
        this.temporaryGifts.clear();
        this.raw = i2.contains("Некуда") ? i2.getList("Некуда", 10).copy() : null;
    }

    public static enum Genus {
        PICKAXE("pickaxe"),
        AXE("axe"),
        SHOVEL("shovel"),
        HOE("hoe"),
        ROD_N("rod");

        final String name;

        private Genus(String name) {
            this.name = name;
        }
    }

    record Gift(ItemStack what, Genus genus, PlayerEntity offFrom, long throwName, long take, boolean nowhere) {
    }

    static enum Mode {
        HAND,
        OCCUPIED,
        ON_PREP_MOVE,
        WITHOUT_HAND,
        SILENT;

    }

    record Choice(Identifier kind, Set<String> mark2, ItemStack inHand, boolean lookOnPrepThing, boolean hold, List<GiveBack> back, List<Gift> batch, Set<Genus> sort, PlayerEntity offFrom, List<ItemStack> notAlongStrength, String word) {
    }

    static enum Result {
        THANKS,
        STOCK,
        THIRD,
        BEST_STOCK,
        BEST_IN_DOES,
        NOT_ALONG_STRENGTH,
        ROD_N,
        NOWHERE;


        boolean leftBehind() {
            return this == THANKS || this == STOCK || this == BEST_STOCK || this == BEST_IN_DOES;
        }

        boolean hold() {
            return this == THIRD || this == BEST_STOCK || this == NOT_ALONG_STRENGTH || this == ROD_N || this == NOWHERE;
        }
    }

    record GiveBack(ItemStack what, boolean nowhere) {
    }
}

