package net.donila.friend.task;

import java.util.HashSet;
import java.util.Set;
import net.donila.friend.McFriend;
import net.donila.friend.drop.Toss;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.entity.BoryaSack;
import net.donila.friend.item.Enchantments;
import net.donila.friend.skills.OpenSkills;
import net.donila.friend.talk.Lines;
import net.donila.friend.talk.Remark;
import net.minecraft.ChatFormatting;
import net.minecraft.core.Holder;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.Container;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.EquipmentSlot.Type;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.ArmorMaterials;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.TieredItem;
import net.minecraft.world.item.Tiers;

public final class Gear {
    public static int canOnPrepWall;
    static final int WAIT = 600;
    static final double ASKED_NEAREST = 8.0;
    static final int BY_TAKE_AFTER = 40;
    private BoryaEntity.PickedUp sawGift;
    private long brawlIn = -4611686018427387904L;
    private long bowTakeIn = -4611686018427387904L;
    private long shieldTakeIn = -4611686018427387904L;
    private int askedSword;
    private int askedArmor;
    private long waitWith = -1L;
    private boolean waitArmor;
    public static boolean spanOnPrepWall;
    public static boolean jumpOnPrepWall;
    public static boolean bowOnPrepWall;
    public static boolean shieldOnPrepWall;
    public static boolean skeletonOnPrepWall;
    public static boolean creeperOnPrepWall;
    private ItemStack swordBrawl = ItemStack.EMPTY;
    private final Tools tool = new Tools();
    private Gear.ReceivedStack received;
    private Gear.Back back;

    boolean bowOnlyTake(BoryaEntity who) {
        return who.level().getGameTime() == this.bowTakeIn;
    }

    public boolean shieldOnlyTake(BoryaEntity who) {
        return who.level().getGameTime() == this.shieldTakeIn;
    }

    private boolean may() {
        return canOnPrepWall > 0 || OpenSkills.fight();
    }

    public static int tierSword(ItemStack than) {
        if (!(!than.isEmpty() && than.getItem() instanceof SwordItem && than.getItem() instanceof TieredItem t)) {
            return 0;
        } else if (t.getTier() == Tiers.WOOD) {
            return 1;
        } else if (t.getTier() == Tiers.STONE) {
            return 2;
        } else if (t.getTier() != Tiers.IRON && t.getTier() != Tiers.GOLD) {
            return t.getTier() == Tiers.DIAMOND ? 4 : 5;
        } else {
            return 3;
        }
    }

    public static int tierArmor(ItemStack than) {
        if (!than.isEmpty() && than.getItem() instanceof ArmorItem armor) {
            ArmorMaterial material = armor.getMaterial();
            if (material.equals(ArmorMaterials.LEATHER) || material.equals(ArmorMaterials.CHAIN) || material.equals(ArmorMaterials.TURTLE)) {
                return 1;
            } else if (!material.equals(ArmorMaterials.IRON) && !material.equals(ArmorMaterials.GOLD)) {
                return material.equals(ArmorMaterials.DIAMOND) ? 3 : 4;
            } else {
                return 2;
            }
        } else {
            return 0;
        }
    }

    private static boolean canSword(int tier) {
        return tier > 0 && (canOnPrepWall >= tier || OpenSkills.opens("fight", "м" + tier));
    }

    static boolean canSword2(ItemStack sword) {
        return canSword(tierSword(sword));
    }

    static boolean canSpan(BoryaEntity who) {
        return (spanOnPrepWall || OpenSkills.opens("fight", "размах")) && !bestSword(who).isEmpty();
    }

    static boolean canJump(BoryaEntity who) {
        return jumpOnPrepWall || OpenSkills.opens("fight", "прыжок");
    }

    private static boolean skillBow() {
        return bowOnPrepWall || OpenSkills.opens("fight", "лук");
    }

    static boolean canBow(BoryaEntity who) {
        return skillBow() && !found(who, Items.BOW, true).isEmpty() && !found(who, Items.ARROW, false).isEmpty();
    }

    private static boolean skillShield() {
        return shieldOnPrepWall || OpenSkills.opens("fight", "щит");
    }

    static boolean canShield() {
        return skillShield();
    }

    static boolean skillCreeper() {
        return creeperOnPrepWall || OpenSkills.opens("fight", "крипер");
    }

    static boolean skillSkeleton() {
        return skeletonOnPrepWall || OpenSkills.opens("fight", "скелеты");
    }

    static boolean canShield(BoryaEntity who) {
        return skillShield() && (who.getOffhandItem().is(Items.SHIELD) || !found(who, Items.SHIELD, false).isEmpty()) && who.shieldMay();
    }

    boolean tookOutShield(BoryaEntity who) {
        this.brawlIn = who.level().getGameTime();
        if (who.getOffhandItem().is(Items.SHIELD)) {
            return true;
        }

        ItemStack shield = found(who, Items.SHIELD, false);
        Container sack = who.bag();

        for (int i = 0; i < sack.getContainerSize() && !shield.isEmpty(); i++) {
            if (sack.getItem(i) == shield) {
                sack.setItem(i, who.getOffhandItem());
                who.setItemInHand(InteractionHand.OFF_HAND, shield);
                this.shieldTakeIn = who.level().getGameTime();
                return true;
            }
        }

        return false;
    }

    private static ItemStack found(BoryaEntity who, Item what, boolean hand) {
        if (hand && who.getMainHandItem().is(what)) {
            return who.getMainHandItem();
        }

        for (int i = 0; i < who.bag().getContainerSize(); i++) {
            if (who.bag().getItem(i).is(what)) {
                return who.bag().getItem(i);
            }
        }

        return ItemStack.EMPTY;
    }

    static boolean existsArrow(BoryaEntity who) {
        return !found(who, Items.ARROW, false).isEmpty();
    }

    static void minusArrow(BoryaEntity who, ItemStack BOW) {
        if (!endless(BOW)) {
            found(who, Items.ARROW, false).shrink(1);
        }
    }

    static boolean endless(ItemStack BOW) {
        return Enchantments.levelN(BOW, net.minecraft.world.item.enchantment.Enchantments.INFINITY_ARROWS) > 0;
    }

    static ItemStack bestBow(BoryaEntity who) {
        ItemStack best2 = who.getMainHandItem().is(Items.BOW) ? who.getMainHandItem() : ItemStack.EMPTY;

        for (int i = 0; i < who.bag().getContainerSize(); i++) {
            ItemStack s = who.bag().getItem(i);
            if (s.is(Items.BOW) && (best2.isEmpty() || Enchantments.levelN(s, net.minecraft.world.item.enchantment.Enchantments.POWER_ARROWS) > Enchantments.levelN(best2, net.minecraft.world.item.enchantment.Enchantments.POWER_ARROWS))) {
                best2 = s;
            }
        }

        return best2;
    }

    void tookOutBow(BoryaEntity who) {
        this.brawlIn = who.level().getGameTime();
        ItemStack BOW = bestBow(who);
        if (!BOW.isEmpty() && BOW != who.getMainHandItem()) {
            Container sack = who.bag();

            for (int i = 0; i < sack.getContainerSize(); i++) {
                if (sack.getItem(i) == BOW) {
                    sack.setItem(i, who.getMainHandItem());
                    who.setItemInHand(InteractionHand.MAIN_HAND, BOW);
                    this.bowTakeIn = who.level().getGameTime();
                    return;
                }
            }
        }
    }

    void byTakeBow(BoryaEntity who, Entity goals2) {
        ItemStack inHand = who.getMainHandItem();
        if (inHand.is(Items.BOW)) {
            this.returnSword(who, goals2);
            if (who.getMainHandItem() == inHand && intoSack(who, inHand)) {
                who.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
            }
        }
    }

    // Меч, лук или щит из руки - обратно в мешок по его раскладке: в своё место (или в запас), иначе в открытые
    // ячейки. Раньше клал в первую пустую ячейку подряд, и при забитых открытых ячейках вещь ложилась в закрытую
    // (сверх навыка мешка): мешок считался переполненным, а с переполненным Боря не разгружается в бочку.
    private static boolean intoSack(BoryaEntity who, ItemStack thing2) {
        return who.stow(thing2).isEmpty();
    }

    private static boolean canArmor(int tier) {
        return tier > 0 && (canOnPrepWall >= tier || OpenSkills.opens("fight", "б" + tier));
    }

    static boolean canIronArmor() {
        return canArmor(2);
    }

    public void alreadyAsked() {
        this.askedSword = canSwordTo();
        this.askedArmor = canArmorTo();
    }

    private static int canSwordTo() {
        for (int with = 5; with >= 1; with--) {
            if (canSword(with)) {
                return with;
            }
        }

        return 0;
    }

    private static int canArmorTo() {
        for (int with = 4; with >= 1; with--) {
            if (canArmor(with)) {
                return with;
            }
        }

        return 0;
    }

    static float damageWithoutEnchant(ItemStack sword) {
        return sword.getItem() instanceof TieredItem t ? t.getTier().getAttackDamageBonus() + 4.0F : 2.0F;
    }

    public static float damage(ItemStack sword, Entity goals2) {
        float damage = damageWithoutEnchant(sword);
        int sharpness = Enchantments.levelN(sword, net.minecraft.world.item.enchantment.Enchantments.SHARPNESS);
        if (sharpness > 0) {
            damage += 0.5F * sharpness + 0.5F;
        }

        if (goals2 instanceof LivingEntity alive && alive.getMobType() == MobType.UNDEAD) {
            damage += 2.5F * Enchantments.levelN(sword, net.minecraft.world.item.enchantment.Enchantments.SMITE);
        }

        if (goals2 instanceof LivingEntity alive && alive.getMobType() == MobType.ARTHROPOD) {
            damage += 2.5F * Enchantments.levelN(sword, net.minecraft.world.item.enchantment.Enchantments.BANE_OF_ARTHROPODS);
        }

        return damage;
    }

    public static float strengthSword(ItemStack sword) {
        return damage(sword, null);
    }

    static double pointsSword(ItemStack sword, Entity goals2) {
        return tierSword(sword) > 0 ? 3.0 * (damage(sword, goals2) - 3.0F) : 0.0;
    }

    static ItemStack bestSword(BoryaEntity who, Entity goals2) {
        ItemStack inHand = who.getMainHandItem();
        ItemStack best2 = canSword(tierSword(inHand)) ? inHand : ItemStack.EMPTY;
        float STRENGTH = best2.isEmpty() ? 0.0F : damage(best2, goals2);

        for (int i = 0; i < who.bag().getContainerSize(); i++) {
            ItemStack s = who.bag().getItem(i);
            if (canSword(tierSword(s))) {
                float with = damage(s, goals2);
                if (best2.isEmpty() || with > STRENGTH) {
                    best2 = s;
                    STRENGTH = with;
                }
            }
        }

        return best2;
    }

    static ItemStack bestSword(BoryaEntity who) {
        return bestSword(who, null);
    }

    static boolean netheriteAll(BoryaEntity who) {
        if (!existsSword(who, 5)) {
            return false;
        }

        for (EquipmentSlot place3 : EquipmentSlot.values()) {
            if (place3.getType() == Type.ARMOR && tierArmor(who.getItemBySlot(place3)) < 4) {
                return false;
            }
        }

        return true;
    }

    private static boolean existsSword(BoryaEntity who, int tier) {
        if (!canSword(tier)) {
            return false;
        }

        if (tierSword(who.getMainHandItem()) == tier) {
            return true;
        }

        for (int i = 0; i < who.bag().getContainerSize(); i++) {
            if (tierSword(who.bag().getItem(i)) == tier) {
                return true;
            }
        }

        return false;
    }

    static double pointsArmor(ItemStack parts2) {
        return parts2.getItem() instanceof ArmorItem armor
            ? armor.getDefense() / 2.0 + armor.getToughness() / 2.0 + 0.5 * Enchantments.levelN(parts2, net.minecraft.world.item.enchantment.Enchantments.ALL_DAMAGE_PROTECTION)
            : 0.0;
    }

    static double bonus(BoryaEntity who, boolean arrows, Entity goals2) {
        double bonus = pointsSword(who.gear().swordForBrawl(who, goals2), goals2);
        if (canBow(who)) {
            bonus += arrows ? 1.0 : 3.0;
        }

        if (canShield(who)) {
            bonus += arrows ? 8.0 : 6.0;
        }

        for (EquipmentSlot place3 : EquipmentSlot.values()) {
            if (place3.getType() == Type.ARMOR) {
                bonus += pointsArmor(who.getItemBySlot(place3));
            }
        }

        return bonus;
    }

    void tookOutSword(BoryaEntity who, Entity goals2) {
        this.brawlIn = who.level().getGameTime();
        this.swordBrawl = bestSword(who, goals2);
        this.inHand(who, this.swordBrawl);
    }

    void returnSword(BoryaEntity who, Entity goals2) {
        if (!exists(who, this.swordBrawl)) {
            this.tookOutSword(who, goals2);
        } else {
            this.brawlIn = who.level().getGameTime();
            this.inHand(who, this.swordBrawl);
        }
    }

    ItemStack swordForBrawl(BoryaEntity who, Entity goals2) {
        return who.tasks().current() instanceof Fight && exists(who, this.swordBrawl) ? this.swordBrawl : bestSword(who, goals2);
    }

    private static boolean exists(BoryaEntity who, ItemStack thing2) {
        if (thing2.isEmpty()) {
            return false;
        }

        if (who.getMainHandItem() == thing2) {
            return true;
        }

        for (int i = 0; i < who.bag().getContainerSize(); i++) {
            if (who.bag().getItem(i) == thing2) {
                return true;
            }
        }

        return false;
    }

    private void inHand(BoryaEntity who, ItemStack thing2) {
        if (!thing2.isEmpty() && thing2 != who.getMainHandItem()) {
            Container sack = who.bag();

            for (int i = 0; i < sack.getContainerSize(); i++) {
                if (sack.getItem(i) == thing2) {
                    sack.setItem(i, who.getMainHandItem());
                    who.setItemInHand(InteractionHand.MAIN_HAND, thing2);
                    return;
                }
            }
        }
    }

    void fightHim(BoryaEntity who) {
        this.brawlIn = who.level().getGameTime();
    }

    public boolean wait2() {
        return this.waitWith >= 0L;
    }

    public boolean waitArmor() {
        return this.waitArmor;
    }

    public void forNowSo(BoryaEntity who, Player you) {
        this.waitWith = -1L;
        who.answer2(Lines.FIGHT_FIST, you, Set.of(this.waitArmor ? "броня" : "меч"));
    }

    public Tools tool() {
        return this.tool;
    }

    public void tick(BoryaEntity who) {
        this.tool.tick(who);
        if (this.may()) {
            long now2 = who.level().getGameTime();
            ItemStack inHand = who.getMainHandItem();
            if ((tierSword(inHand) > 0 || inHand.is(Items.BOW)) && now2 - this.brawlIn > 40L && !(who.tasks().current() instanceof Fight)) {
                this.swordBrawl = ItemStack.EMPTY;
                if (intoSack(who, inHand)) {
                    who.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
                }
            }

            ItemStack inLeftSide = who.getOffhandItem();
            if (inLeftSide.is(Items.SHIELD)
                && now2 - this.brawlIn > 40L
                && !(who.tasks().current() instanceof Fight)
                && !(who.tasks().current() instanceof BringBack)
                && !who.shieldLifts()
                && intoSack(who, inLeftSide)) {
                who.setItemInHand(InteractionHand.OFF_HAND, ItemStack.EMPTY);
            }

            BoryaEntity.PickedUp p = who.pickedUp();
            if (p != null && p != this.sawGift) {
                this.sawGift = p;
                if (p.offFrom() != null) {
                    this.gift2(who, p.what(), p.offFrom());
                }
            }

            this.asked2(who, now2);
        }
    }

    Gear.ReceivedStack received() {
        return this.received;
    }

    void forgetsReceived() {
        this.received = null;
    }

    public boolean show2(BoryaEntity who, ItemStack what, Player offFrom, ResourceLocation kind, Set<String> mark2) {
        if (!Received.may(who)) {
            return false;
        }

        this.received = new Gear.ReceivedStack(what, offFrom, kind, mark2, who.level().getGameTime());
        return true;
    }

    static ResourceLocation notCan(ItemStack what) {
        return what.is(ItemTags.SHOVELS) ? Lines.SHOVEL_NOT_CAN : (what.is(ItemTags.AXES) ? Lines.FIREWOOD_NOT_CAN : Lines.FIGHT_NOT_CAN);
    }

    public void gift2(BoryaEntity who, ItemStack what, Player offFrom) {
        if (!BoryaSack.shovelNotAlongStrength(what)) {
            if (!what.is(Items.BOW) && !what.is(Items.ARROW) && !what.is(Items.SHIELD)) {
                int sword = tierSword(what);
                int armor = tierArmor(what);
                if (sword == 0 && armor == 0) {
                    if (this.waitWith >= 0L) {
                        this.waitWith = who.level().getGameTime();
                        if (Flowers.kind(what) == null && !BoryaSack.block(what) && Tools.genus(what) == null) {
                            who.answer2(Lines.FIGHT_OTHER, offFrom, Set.of(this.waitArmor ? "броня" : "меч"));
                        }
                    }
                } else {
                    Set<String> mark2 = new HashSet<>();
                    mark2.add(sword > 0 ? "меч" : "броня");
                    mark2.add(sword > 0 ? kindSword(what) : kindArmor(what));
                    if (canSword(4)) {
                        mark2.add("умеет алмазный");
                    }

                    boolean can = sword > 0 ? canSword(sword) : canArmor(armor);
                    if (!can) {
                        this.fromGiveBack(who, what, offFrom, mark2);
                        offFrom.displayClientMessage(Component.translatable(sword > 0 ? "mcfriend.gear.no_sword" : "mcfriend.gear.no_armor").withStyle(ChatFormatting.GRAY), false);
                        McFriend.LOGGER.info("Боря: снаряжение — {}, таким не умею, вернул", what.getItem());
                    } else {
                        boolean asked2 = this.waitWith >= 0L && !this.waitArmor;
                        this.waitWith = -1L;
                        if (armor > 0) {
                            wearIt(who);
                        }

                        if (!asked2 || sword == 0 || !this.show2(who, what, offFrom, Lines.FIGHT_TAKE, mark2)) {
                            who.answer2(Lines.FIGHT_TAKE, offFrom, mark2);
                        }

                        McFriend.LOGGER.info("Боря: снаряжение — ты дал {}", what.getItem());
                    }
                }
            } else {
                this.giftBow(who, what, offFrom);
            }
        }
    }

    private void giftBow(BoryaEntity who, ItemStack what, Player offFrom) {
        boolean shield = what.is(Items.SHIELD);
        boolean ARROW = what.is(Items.ARROW);
        boolean can = shield ? skillShield() : skillBow();
        Set<String> mark2 = Set.of(shield ? "щит" : (ARROW ? "стрелы" : "лук"));
        if (!ARROW && !can) {
            this.fromGiveBack(who, what, offFrom, mark2);
            offFrom.displayClientMessage(Component.translatable(shield ? "mcfriend.gear.no_shield" : "mcfriend.gear.no_bow").withStyle(ChatFormatting.GRAY), false);
            McFriend.LOGGER.info("Боря: снаряжение — {}, таким не умею, вернул", what.getItem());
        } else {
            if (can && (!ARROW || !found(who, Items.BOW, true).isEmpty())) {
                who.answer2(Lines.FIGHT_TAKE, offFrom, mark2);
            }

            McFriend.LOGGER.info("Боря: снаряжение — ты дал {}", what.getItem());
        }
    }

    private static String kindSword(ItemStack than) {
        if (than.getItem() instanceof TieredItem t) {
            return t.getTier() == Tiers.WOOD
                ? "деревянный"
                : (
                    t.getTier() == Tiers.STONE
                        ? "каменный"
                        : (
                            t.getTier() == Tiers.IRON
                                ? "железный"
                                : (t.getTier() == Tiers.GOLD ? "золотой" : (t.getTier() == Tiers.DIAMOND ? "алмазный" : "незеритовый"))
                        )
                );
        } else {
            return "";
        }
    }

    private static String kindArmor(ItemStack than) {
        if (than.getItem() instanceof ArmorItem armor) {
            ArmorMaterial material = armor.getMaterial();
            return material.equals(ArmorMaterials.LEATHER)
                ? "кожаная"
                : (
                    material.equals(ArmorMaterials.CHAIN)
                        ? "кольчужная"
                        : (
                            material.equals(ArmorMaterials.IRON)
                                ? "железная"
                                : (
                                    material.equals(ArmorMaterials.GOLD)
                                        ? "золотая"
                                        : (
                                            material.equals(ArmorMaterials.DIAMOND)
                                                ? "алмазная"
                                                : (material.equals(ArmorMaterials.NETHERITE) ? "незеритовая" : "")
                                        )
                                )
                        )
                );
        } else {
            return "";
        }
    }

    Gear.Back back() {
        return this.back;
    }

    private void fromGiveBack(BoryaEntity who, ItemStack what, Player offFrom, Set<String> mark2) {
        if (this.back != null) {
            this.returnNow(who);
        }

        if (BringBack.may(who)) {
            this.back = new Gear.Back(what.copy(), offFrom, mark2, who.level().getGameTime());
        } else {
            this.returnName(who, what, offFrom);
            who.answer2(notCan(what), offFrom, mark2);
        }
    }

    boolean alongHoldAndReturn(BoryaEntity who, ItemStack what, Player offFrom) {
        if (!BringBack.may(who)) {
            return false;
        }

        if (this.back != null) {
            this.returnNow(who);
        }

        this.back = new Gear.Back(what.copy(), offFrom, Set.of(), who.level().getGameTime());
        return true;
    }

    void returnNow(BoryaEntity who) {
        if (this.back != null) {
            this.returnName(who, this.back.what(), this.back.offFrom());
            this.back = null;
        }
    }

    void returnAlongOld(BoryaEntity who) {
        Gear.Back o = this.back;
        if (o != null) {
            this.returnNow(who);
            who.answer2(notCan(o.what()), o.offFrom(), o.mark2());
        }
    }

    private void returnName(BoryaEntity who, ItemStack what, Player offFrom) {
        Container sack = who.bag();

        for (int i = 0; i < sack.getContainerSize(); i++) {
            ItemStack s = sack.getItem(i);
            if (ItemStack.isSameItem(s, what)) {
                sack.setItem(i, ItemStack.EMPTY);
                Toss.underFeet(who, s, offFrom.position());
                return;
            }
        }

        ItemStack inHand = who.getMainHandItem();
        if (ItemStack.isSameItem(inHand, what)) {
            who.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
            Toss.underFeet(who, inHand, offFrom.position());
        }
    }

    public static void wearIt(BoryaEntity who) {
        Container sack = who.bag();

        for (int i = 0; i < sack.getContainerSize(); i++) {
            ItemStack s = sack.getItem(i);
            int with = tierArmor(s);
            if (with != 0 && canArmor(with) && s.getItem() instanceof ArmorItem armor) {
                EquipmentSlot place3 = armor.getEquipmentSlot();
                ItemStack worn = who.getItemBySlot(place3);
                if (pointsArmor(s) > pointsArmor(worn)) {
                    sack.setItem(i, worn);
                    who.setItemSlot(place3, s);
                    who.setDropChance(place3, 2.0F);
                }
            }
        }
    }

    private void asked2(BoryaEntity who, long now2) {
        if (this.waitWith >= 0L) {
            if (now2 - this.waitWith >= 600L) {
                this.waitWith = -1L;
                Player you = who.level().getNearestPlayer(who, -1.0);
                if (!this.waitArmor && you != null && who.hasLineOfSight(you)) {
                    Remark.say2(who, Lines.FIGHT_FIST, null, Set.of("меч"));
                }
            }
        } else if (who.tickCount % 40 == 0 && (who.tasks().current() instanceof NothingToDo || who.tasks().current() instanceof Follow)) {
            Player you = who.level().getNearestPlayer(who, 8.0);
            if (you instanceof ServerPlayer && !you.isSpectator() && who.hasLineOfSight(you)) {
                int sword = canSwordTo();
                if (sword > this.askedSword && bestSword(who).isEmpty() && !WoodenThings.mines2()) {
                    this.askedSword = sword;
                    this.waitWith = now2;
                    this.waitArmor = false;
                    who.answer2(Lines.FIGHT_GIVE, you, Set.of("меч"));
                } else {
                    int armor = canArmorTo();
                    if (armor >= 2 && armor > this.askedArmor && !existsArmor(who) && !IronThings.makes()) {
                        this.askedArmor = armor;
                        this.waitWith = now2;
                        this.waitArmor = true;
                        who.answer2(Lines.FIGHT_GIVE, you, Set.of("броня"));
                    }
                }
            }
        }
    }

    private static boolean existsArmor(BoryaEntity who) {
        for (EquipmentSlot place3 : EquipmentSlot.values()) {
            if (place3.getType() == Type.ARMOR && !who.getItemBySlot(place3).isEmpty()) {
                return true;
            }
        }

        return false;
    }

    public void saved(CompoundTag TAG) {
        TAG.putInt("ПросилМеч", this.askedSword);
        TAG.putInt("ПросилБроню", this.askedArmor);
        this.tool.saved(TAG);
    }

    public void readIt(CompoundTag TAG) {
        this.askedSword = TAG.getInt("ПросилМеч");
        this.askedArmor = TAG.getInt("ПросилБроню");
        this.tool.readIt(TAG);
    }

    record Back(ItemStack what, Player offFrom, Set<String> mark2, long whenName) {
    }

    record ReceivedStack(ItemStack what, Player offFrom, ResourceLocation kind, Set<String> mark2, long whenName) {
    }
}
