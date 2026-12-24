package net.donila.friend.task;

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
import java.util.Map.Entry;
import net.donila.friend.McFriend;
import net.donila.friend.drop.Drops;
import net.donila.friend.drop.Toss;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.entity.BoryaSack;
import net.donila.friend.item.FormerOwnerPickaxe;
import net.donila.friend.mind.Settings;
import net.donila.friend.skills.OpenSkills;
import net.donila.friend.talk.Lines;
import net.donila.friend.wood.Request;
import net.minecraft.ChatFormatting;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.TieredItem;
import net.minecraft.world.item.Tiers;
import net.minecraft.world.phys.Vec3;

public final class Tools {
    public static final long BREAK_TIME = 1200L;
    private static final double RETURN_DISTANCE_SQUARED = 32.0 * 32.0;
    static final int IN_PLACE = 30;
    static final int WITH_TAKE = 12;
    static final int WAIT_HAND = 60;
    static final double ALMOST = 0.1;
    static final double ANGRY_NEAREST = 16.0;
    private final List<Tools.Gift> wait = new ArrayList<>();
    private final Map<ItemStack, UUID> temporaryGifts = new IdentityHashMap<>();
    private ListTag raw;
    private final Map<Tools.Genus, Long> phraseIn = new EnumMap<>(Tools.Genus.class);
    private Provider registries;
    static final int OCCUPIED_RECENTLY = 200;
    private long occupiedIn = -4611686018427387904L;
    public static volatile String lastHintText;

    public static Tools.Genus genus(ItemStack s) {
        if (s.isEmpty()) {
            return null;
        } else if (s.is(ItemTags.PICKAXES)) {
            return Tools.Genus.PICKAXE;
        } else if (s.is(ItemTags.AXES)) {
            return Tools.Genus.AXE;
        } else if (s.is(ItemTags.SHOVELS)) {
            return Tools.Genus.SHOVEL;
        } else if (s.is(ItemTags.HOES)) {
            return Tools.Genus.HOE;
        } else {
            return s.is(Items.FISHING_ROD) ? Tools.Genus.ROD_N : null;
        }
    }

    public static boolean judgment2(BoryaEntity who, ItemStack s) {
        Tools.Genus r2 = genus(s);
        return r2 != null && (r2 != Tools.Genus.AXE || !waitAxe(who));
    }

    static boolean waitAxe(BoryaEntity who) {
        Request r2 = who.firewood();
        return r2 != null && r2.step2 == Request.Step.AXE && "топор".equals(r2.question);
    }

    static boolean silent(BoryaEntity who) {
        return Flowers.trouble(who) || who.enemy().nearby(who, 16.0);
    }

    boolean free(BoryaEntity who) {
        return (Flowers.free(who) || Follow.selfStands(who))
            && !(who.tasks().current() instanceof Blocks)
            && (!(who.tasks().current() instanceof Pickup) || who.level().getGameTime() - this.occupiedIn > 200L);
    }

    private void taskRemember(BoryaEntity who) {
        Task task2 = who.tasks().current();
        if (task2 != null
            && (!Flowers.free(who) || task2 instanceof Blocks)
            && !(task2 instanceof Pickup)
            && !(task2 instanceof Tool)
            && !(task2 instanceof Received)
            && !(task2 instanceof BringBack)
            && !(task2 instanceof HoldsFish)
            && !(task2 instanceof Follow)
            && !againWait(who)
            && !silent(who)) {
            this.occupiedIn = who.level().getGameTime();
        }
    }

    private static boolean onPrepMove(BoryaEntity who) {
        return who.tasks().current() instanceof Follow && !Follow.standsWithYou(who);
    }

    private static boolean againWait(BoryaEntity who) {
        Task task2 = who.tasks().current();
        return task2 instanceof Grumble || task2 instanceof GivesWay;
    }

    private boolean onPrepBreakTime(Tools.Genus genus, long now2) {
        Long was = this.phraseIn.get(genus);
        return was != null && now2 - was < 1200L;
    }

    public void withoutBreakTime() {
        this.phraseIn.clear();
    }

    public void pickedUp(BoryaEntity who, Drops.Taken take) {
        Tools.Genus genus = genus(take.what());
        if (genus != null && take.from() != null && !waitAxe(who)) {
            long now2 = who.level().getGameTime();
            this.wait.add(new Tools.Gift(take.what().copyWithCount(1), genus, take.from(), now2 - take.age(), now2, false));
            McFriend.LOGGER.info("Боря: инструмент {} от тебя — поднял", take.what().getItem());
        }
    }

    public void tick(BoryaEntity who) {
        this.registries = who.registryAccess();
        if (this.raw != null) {
            for (int i = 0; i < this.raw.size(); i++) {
                CompoundTag entry = this.raw.getCompound(i);
                CompoundTag stored = entry.contains("Предмет", 10) ? entry.getCompound("Предмет") : entry;
                ItemStack stack = ItemStack.parse(this.registries, stored).orElse(ItemStack.EMPTY);
                if (!stack.isEmpty()) {
                    UUID giver = entry.hasUUID("Даритель") ? entry.getUUID("Даритель") : null;
                    this.temporaryGifts.put(stack, giver);
                }
            }
            this.raw = null;
        }
        if (!this.temporaryGifts.isEmpty() && who.tickCount % 20 == 0 && !(who.tasks().current() instanceof Tool)) {
            this.temporaryGifts.entrySet().removeIf(entry ->
                this.wait.stream().noneMatch(gift -> gift.nowhere() && gift.what() == entry.getKey())
                    && this.returnTemporary(who, entry.getKey(), entry.getValue()));
        }
        this.taskRemember(who);
        if (who.tickCount % 10 == 5) {
            this.nowhereSearch(who);
        }

        if (!this.wait.isEmpty() && !(who.tasks().current() instanceof Tool)) {
            long now2 = who.level().getGameTime();
            Tools.Gift first = this.wait.get(0);
            if (silent(who)) {
                this.withoutHand(who, Tools.Mode.SILENT);
            } else if (this.allOnPrepBreakTime(now2)) {
                this.withoutHand(who, Tools.Mode.WITHOUT_HAND);
            } else if (!this.free(who) && !againWait(who)) {
                if (now2 - first.take() >= 12L) {
                    this.withoutHand(who, onPrepMove(who) ? Tools.Mode.ON_PREP_MOVE : Tools.Mode.OCCUPIED);
                }
            } else {
                if (now2 - first.take() > 60L) {
                    this.withoutHand(who, Tools.Mode.WITHOUT_HAND);
                }
            }
        }
    }

    boolean waitHand(BoryaEntity who) {
        if (!this.wait.isEmpty() && !silent(who) && !waitAxe(who)) {
            long now2 = who.level().getGameTime();
            return now2 - this.wait.get(0).take() <= 60L && !this.allOnPrepBreakTime(now2);
        } else {
            return false;
        }
    }

    private boolean allOnPrepBreakTime(long now2) {
        for (Tools.Gift p : this.batch()) {
            if (!this.onPrepBreakTime(p.genus(), now2)) {
                return false;
            }
        }

        return true;
    }

    private List<Tools.Gift> batch() {
        Tools.Gift first = this.wait.get(0);
        List<Tools.Gift> batch = new ArrayList<>();

        for (Tools.Gift p : this.wait) {
            if (Math.abs(p.throwName() - first.throwName()) <= 30L) {
                batch.add(p);
            }
        }

        return batch;
    }

    void withoutHand(BoryaEntity who, Tools.Mode mode2) {
        Tools.Choice choice = this.choice(who, mode2);
        if (choice == null) {
            this.wait.clear();
        } else {
            this.accepted2(who, choice, mode2);
            this.threw2(who, choice);
            if (choice.kind() != null) {
                who.answer2(choice.kind(), choice.offFrom(), choice.mark2());
            }
        }
    }

    private void nowhereSearch(BoryaEntity who) {
        if (!waitAxe(who) && !silent(who)) {
            long now2 = who.level().getGameTime();
            double hand = Settings.get().pickupReach();

            for (ItemEntity e : who.level()
                .getEntitiesOfClass(
                    ItemEntity.class,
                    who.getBoundingBox().inflate(hand, 0.5, hand),
                    in -> in.isAlive()
                        && Drops.AGED.test(in)
                        && Drops.notFrom(who).test(in)
                        && in.getOwner() instanceof Player
                        && genus(in.getItem()) != null
                        && !who.flowerTrash(in)
                )) {
                ItemStack lying = e.getItem();
                Tools.Genus genus = genus(lying);
                boolean fits = !(who.bag() instanceof SimpleContainer sack && !sack.canAddItem(lying));
                if (!fits && !this.onPrepBreakTime(genus, now2) && e.getOwner() instanceof Player offFrom) {
                    ItemStack take = lying.copy();
                    who.take(e, take.getCount());
                    e.discard();
                    this.temporaryGifts.put(take, offFrom.getUUID());
                    this.wait.add(new Tools.Gift(take, genus, offFrom, now2 - e.getAge(), now2, true));
                    McFriend.LOGGER.info("Боря: инструмент {} от тебя — класть некуда, мешок полон: подержу и верну", take.getItem());
                }
            }
        }
    }

    private static List<ItemStack> exists(BoryaEntity who, Tools.Genus genus) {
        List<ItemStack> all = new ArrayList<>();
        if (genus(who.getMainHandItem()) == genus) {
            all.add(who.getMainHandItem());
        }

        for (int i = 0; i < who.bag().getContainerSize(); i++) {
            ItemStack s = who.bag().getItem(i);
            if (genus(s) == genus) {
                all.add(s);
            }
        }

        return all;
    }

    private static int weight(ItemStack s) {
        return BoryaSack.weightTool(s);
    }

    static boolean almost(ItemStack s) {
        return s.isDamageableItem() && s.getMaxDamage() > 0 && s.getMaxDamage() - s.getDamageValue() < 0.1 * s.getMaxDamage();
    }

    Tools.Choice choice(BoryaEntity who, Tools.Mode mode2) {
        if (this.wait.isEmpty()) {
            return null;
        }

        long now2 = who.level().getGameTime();
        List<Tools.Gift> batch = this.batch();
        Map<Tools.Genus, List<ItemStack>> was = new EnumMap<>(Tools.Genus.class);
        Map<Tools.Gift, ItemStack> whose = new IdentityHashMap<>();
        Set<ItemStack> lifted = Collections.newSetFromMap(new IdentityHashMap<>());

        for (Tools.Gift p : batch) {
            if (p.nowhere()) {
                if (this.temporaryGifts.containsKey(p.what())) {
                    whose.put(p, p.what());
                }
            } else {
                for (ItemStack s : was.computeIfAbsent(p.genus(), r2 -> exists(who, r2))) {
                    if (!lifted.contains(s) && ItemStack.isSameItemSameComponents(s, p.what())) {
                        lifted.add(s);
                        whose.put(p, s);
                        break;
                    }
                }
            }
        }

        for (List<ItemStack> all : was.values()) {
            all.removeIf(lifted::contains);
        }

        Map<Tools.Gift, Tools.Result> result2 = new IdentityHashMap<>();
        List<Tools.GiveBack> back = new ArrayList<>();
        List<ItemStack> notAlongStrength = new ArrayList<>();
        StringBuilder word = new StringBuilder();

        for (Tools.Gift p : batch) {
            ItemStack s = whose.get(p);
            if (s != null) {
                Tools.Result result;
                if (p.genus() == Tools.Genus.ROD_N) {
                    result = Tools.Result.ROD_N;
                } else if (!BoryaSack.alongStrength(s)) {
                    result = Tools.Result.NOT_ALONG_STRENGTH;
                    notAlongStrength.add(s);
                } else if (p.nowhere()) {
                    result = Tools.Result.NOWHERE;
                } else {
                    List<ItemStack> own = was.get(p.genus());
                    own.sort(Comparator.comparingInt(Tools::weight).reversed());
                    int n = own.size();
                    int in = weight(s);
                    if (n == 0) {
                        result = Tools.Result.THANKS;
                    } else if (in > weight(own.get(0))) {
                        result = Tools.Result.BEST_IN_DOES;
                    } else if (n == 1) {
                        result = Tools.Result.STOCK;
                    } else if (in > weight(own.get(1))) {
                        result = Tools.Result.BEST_STOCK;
                    } else {
                        result = Tools.Result.THIRD;
                    }

                    if (result == Tools.Result.THIRD) {
                        back.add(new Tools.GiveBack(s, false));
                    } else {
                        if (n >= 2) {
                            int worst = n - 1;

                            while (worst >= 0 && FormerOwnerPickaxe.she(own.get(worst))) {
                                worst--;
                            }

                            if (worst >= 0) {
                                back.add(new Tools.GiveBack(own.remove(worst), false));
                            }
                        }

                        own.add(s);
                    }
                }

                if (result == Tools.Result.ROD_N || result == Tools.Result.NOT_ALONG_STRENGTH || result == Tools.Result.NOWHERE) {
                    back.add(new Tools.GiveBack(s, p.nowhere()));
                }

                result2.put(p, result);
                word.append(s.getItem()).append(' ').append(result).append(this.onPrepBreakTime(p.genus(), now2) ? " (перерыв)" : "").append("; ");
            }
        }

        Player offFrom = batch.get(0).offFrom();
        if (mode2 == Tools.Mode.SILENT) {
            back.removeIf(in -> !in.nowhere());
            notAlongStrength.clear();
            return new Tools.Choice(null, Set.of(), ItemStack.EMPTY, false, false, back, batch, Set.of(), offFrom, notAlongStrength, word.toString());
        }

        List<Tools.Gift> loud = new ArrayList<>();

        for (Tools.Gift p : batch) {
            if (result2.containsKey(p) && !this.onPrepBreakTime(p.genus(), now2)) {
                loud.add(p);
            }
        }

        if (loud.isEmpty()) {
            return new Tools.Choice(null, Set.of(), ItemStack.EMPTY, false, false, back, batch, Set.of(), offFrom, notAlongStrength, word.toString());
        }

        Set<Tools.Genus> sort = new LinkedHashSet<>();
        boolean leftBehind = false;

        for (Tools.Gift p : loud) {
            sort.add(p.genus());
            leftBehind |= result2.get(p).leftBehind();
        }

        Tools.Gift b = loud.get(0);
        ItemStack HIS = whose.get(b);
        Tools.Result result = result2.get(b);
        if (loud.size() >= 2 && leftBehind) {
            return new Tools.Choice(
                mode2 == Tools.Mode.OCCUPIED ? Lines.GIFT_OCCUPIED : Lines.GIFT_MANY,
                Set.of(),
                HIS,
                false,
                false,
                back,
                batch,
                sort,
                offFrom,
                notAlongStrength,
                word.toString()
            );
        }

        if (mode2 == Tools.Mode.OCCUPIED && result.leftBehind()) {
            return new Tools.Choice(Lines.GIFT_OCCUPIED, Set.of(), HIS, false, false, back, batch, sort, offFrom, notAlongStrength, word.toString());
        }

        if (result.leftBehind() && almost(HIS)) {
            return new Tools.Choice(Lines.GIFT_ALMOST, Set.of(), HIS, false, false, back, batch, sort, offFrom, notAlongStrength, word.toString());
        }

        boolean onPrepThing = result.hold() && result != Tools.Result.BEST_STOCK;
        return new Tools.Choice(
            kind(b.genus(), result), mark2(b.genus(), result, HIS), HIS, onPrepThing, result.hold(), back, batch, sort, offFrom, notAlongStrength, word.toString()
        );
    }

    private static ResourceLocation kind(Tools.Genus genus, Tools.Result result) {
        return switch (result) {
            case THANKS -> Lines.gift2(genus.name, "thanks");
            case STOCK -> Lines.gift2(genus.name, "spare");
            case THIRD -> Lines.gift2(genus.name, "third");
            case BEST_STOCK -> Lines.gift2(genus.name, "better_spare");
            case BEST_IN_DOES -> Lines.gift2(genus.name, "better_main");
            case NOT_ALONG_STRENGTH -> genus == Tools.Genus.SHOVEL ? Lines.SHOVEL_NOT_CAN : Lines.gift2(genus.name, "too_good");
            case ROD_N -> Lines.GIFT_ROD_N;
            case NOWHERE -> Lines.GIFT_NOWHERE;
        };
    }

    private static Set<String> mark2(Tools.Genus genus, Tools.Result result, ItemStack what) {
        if (result == Tools.Result.NOT_ALONG_STRENGTH && what.getItem() instanceof TieredItem t) {
            boolean he = genus == Tools.Genus.AXE;
            String material = t.getTier() == Tiers.WOOD
                ? (he ? "деревянный" : "деревянная")
                : (
                    t.getTier() == Tiers.STONE
                        ? (he ? "каменный" : "каменная")
                        : (
                            t.getTier() == Tiers.IRON
                                ? (he ? "железный" : "железная")
                                : (
                                    t.getTier() == Tiers.GOLD
                                        ? (he ? "золотой" : "золотая")
                                        : (t.getTier() == Tiers.DIAMOND ? (he ? "алмазный" : "алмазная") : (he ? "незеритовый" : "незеритовая"))
                                )
                        )
                );
            return genus == Tools.Genus.SHOVEL ? Set.of("лопата", material) : Set.of(material);
        } else {
            return Set.of();
        }
    }

    void accepted2(BoryaEntity who, Tools.Choice choice, Tools.Mode mode2) {
        long now2 = who.level().getGameTime();
        this.wait.removeAll(choice.batch());

        for (Tools.Genus r2 : choice.sort()) {
            this.phraseIn.put(r2, now2);
        }

        if (choice.kind() == null && mode2 != Tools.Mode.SILENT) {
            who.eyes().antic(9, 1.5F);
        }

        for (ItemStack s : choice.notAlongStrength()) {
            Tools.Genus r2 = genus(s);
            String key = r2 == Tools.Genus.SHOVEL
                ? "mcfriend.gear.no_shovel"
                : (
                    r2 == Tools.Genus.HOE
                        ? "mcfriend.gear.no_hoe"
                        : (
                            r2 == Tools.Genus.PICKAXE
                                ? (
                                    !OpenSkills.mine()
                                        ? "mcfriend.gear.no_pickaxe_branch"
                                        : (!Pickaxe.can() ? "mcfriend.gear.no_pickaxe_learn" : "mcfriend.gear.no_pickaxe")
                                )
                                : "mcfriend.gear.no_axe"
                        )
                );
            lastHintText = key;
            choice.offFrom().displayClientMessage(Component.translatable(key).withStyle(ChatFormatting.GRAY), false);
        }

        McFriend.LOGGER
            .info(
                "Боря: инструменты, {} — {}фраза {}, обратно {} шт.",
                new Object[]{mode2, choice.word(), choice.kind() == null ? "молча" : choice.kind().getPath(), choice.back().size()}
            );
    }

    void threw2(BoryaEntity who, Tools.Choice choice) {
        for (Tools.GiveBack in : choice.back()) {
            this.threw2(who, in, choice.offFrom());
        }
    }

    private void threw2(BoryaEntity who, Tools.GiveBack in, Player offFrom) {
        ItemStack s = in.what();
        Vec3 whereTo = offFrom != null ? offFrom.position() : who.position();
        if (in.nowhere()) {
            this.returnTemporary(who, s);
        } else {
            ItemStack take = this.takeOut(who, s, true);
            if (take.isEmpty()) {
                take = this.takeOut(who, s, false);
            }

            if (!take.isEmpty()) {
                Toss.underFeet(who, take, whereTo);
            }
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
            ItemEntity returned = new ItemEntity(who.level(), who.getX(), who.getY(), who.getZ(), stack.copy());
            returned.setThrower(who);
            returned.setPickUpDelay(10);
            return who.level().addFreshEntity(returned);
        }

        Player player = who.level().getPlayerByUUID(giver);
        if (player == null || !player.isAlive() || player.isSpectator() || who.distanceToSqr(player) > RETURN_DISTANCE_SQUARED) {
            return false;
        }
        int slot = player.getInventory().getFreeSlot();
        if (slot < 0) {
            return false;
        }

        player.getInventory().setItem(slot, stack);
        player.getInventory().setChanged();
        return true;
    }

    private ItemStack takeOut(BoryaEntity who, ItemStack s, boolean that) {
        ItemStack inHand = who.getMainHandItem();
        if (that ? inHand != s : !ItemStack.isSameItemSameComponents(inHand, s)) {
            for (int i = 0; i < who.bag().getContainerSize(); i++) {
                ItemStack there2 = who.bag().getItem(i);
                if (!there2.isEmpty() && (that ? there2 == s : ItemStack.isSameItemSameComponents(there2, s))) {
                    who.bag().setItem(i, ItemStack.EMPTY);
                    return there2;
                }
            }

            return ItemStack.EMPTY;
        } else {
            who.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
            return inHand;
        }
    }

    public void saved(CompoundTag TAG) {
        CompoundTag i2 = new CompoundTag();
        CompoundTag whenName = new CompoundTag();

        for (Entry<Tools.Genus, Long> one : this.phraseIn.entrySet()) {
            whenName.putLong(one.getKey().name, one.getValue());
        }

        i2.put("Фраза", whenName);
        ListTag thing = this.raw != null ? this.raw.copy() : new ListTag();
        if (this.registries != null) {
            for (Map.Entry<ItemStack, UUID> entry : this.temporaryGifts.entrySet()) {
                CompoundTag stored = new CompoundTag();
                if (entry.getValue() != null) {
                    stored.putUUID("Даритель", entry.getValue());
                }
                stored.put("Предмет", entry.getKey().save(this.registries));
                thing.add(stored);
            }
        }
        if (!thing.isEmpty()) {
            i2.put("Некуда", thing);
        }

        TAG.put("Инструменты", i2);
    }

    public void readIt(CompoundTag TAG) {
        CompoundTag i2 = TAG.getCompound("Инструменты");
        CompoundTag whenName = i2.getCompound("Фраза");
        this.phraseIn.clear();

        for (Tools.Genus r2 : Tools.Genus.values()) {
            if (whenName.contains(r2.name)) {
                this.phraseIn.put(r2, whenName.getLong(r2.name));
            }
        }

        this.wait.clear();
        this.temporaryGifts.clear();
        this.raw = i2.contains("Некуда") ? i2.getList("Некуда", 10).copy() : null;
    }

    record GiveBack(ItemStack what, boolean nowhere) {
    }

    record Choice(
        ResourceLocation kind,
        Set<String> mark2,
        ItemStack inHand,
        boolean lookOnPrepThing,
        boolean hold,
        List<Tools.GiveBack> back,
        List<Tools.Gift> batch,
        Set<Tools.Genus> sort,
        Player offFrom,
        List<ItemStack> notAlongStrength,
        String word
    ) {
    }

    enum Result {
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

    record Gift(ItemStack what, Tools.Genus genus, Player offFrom, long throwName, long take, boolean nowhere) {
    }

    enum Mode {
        HAND,
        OCCUPIED,
        ON_PREP_MOVE,
        WITHOUT_HAND,
        SILENT;
    }

    public enum Genus {
        PICKAXE("pickaxe"),
        AXE("axe"),
        SHOVEL("shovel"),
        HOE("hoe"),
        ROD_N("rod");

        final String name;

        Genus(String name) {
            this.name = name;
        }
    }
}
