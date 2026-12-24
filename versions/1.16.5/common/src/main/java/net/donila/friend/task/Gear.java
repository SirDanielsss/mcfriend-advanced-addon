/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.task;
import net.minecraft.entity.EntityGroup;
import net.minecraft.item.ArmorMaterial;
import net.minecraft.item.ShovelItem;
import net.minecraft.item.AxeItem;
import net.minecraft.text.TranslatableText;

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
import net.donila.friend.task.Fight;
import net.donila.friend.task.Follow;
import net.donila.friend.task.NothingToDo;
import net.donila.friend.task.BringBack;
import net.donila.friend.task.WoodenThings;
import net.donila.friend.task.IronThings;
import net.donila.friend.task.Tools;
import net.donila.friend.task.Received;
import net.donila.friend.task.Flowers;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.inventory.Inventory;
import net.minecraft.item.ArmorItem;
import net.minecraft.item.ArmorMaterials;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.item.SwordItem;
import net.minecraft.item.ToolItem;
import net.minecraft.item.ToolMaterials;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.registry.RegistryKey;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.tag.EntityTypeTags;
import net.minecraft.tag.ItemTags;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Hand;
import net.minecraft.util.Identifier;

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
    private ReceivedStack received;
    private Back back;

    boolean bowOnlyTake(BoryaEntity who) {
        return who.getEntityWorld().getTime() == this.bowTakeIn;
    }

    public boolean shieldOnlyTake(BoryaEntity who) {
        return who.getEntityWorld().getTime() == this.shieldTakeIn;
    }

    private boolean may() {
        return canOnPrepWall > 0 || OpenSkills.fight();
    }

    public static int tierSword(ItemStack than) {
        Item item;
        if (than.isEmpty() || !(than.getItem() instanceof SwordItem) || !((item = than.getItem()) instanceof ToolItem)) {
            return 0;
        }
        ToolItem t = (ToolItem)item;
        if (t.getMaterial() == ToolMaterials.WOOD) {
            return 1;
        }
        if (t.getMaterial() == ToolMaterials.STONE) {
            return 2;
        }
        if (t.getMaterial() == ToolMaterials.IRON || t.getMaterial() == ToolMaterials.GOLD) {
            return 3;
        }
        return t.getMaterial() == ToolMaterials.DIAMOND ? 4 : 5;
    }

    public static int tierArmor(ItemStack than) {
        Item item;
        if (than.isEmpty() || !((item = than.getItem()) instanceof ArmorItem)) {
            return 0;
        }
        ArmorItem armor = (ArmorItem)item;
        ArmorMaterial material = armor.getMaterial();
        if (material.equals(ArmorMaterials.LEATHER) || material.equals(ArmorMaterials.CHAIN) || material.equals(ArmorMaterials.TURTLE)) {
            return 1;
        }
        if (material.equals(ArmorMaterials.IRON) || material.equals(ArmorMaterials.GOLD)) {
            return 2;
        }
        return material.equals(ArmorMaterials.DIAMOND) ? 3 : 4;
    }

    private static boolean canSword(int tier) {
        return tier > 0 && (canOnPrepWall >= tier || OpenSkills.opens("fight", "м" + tier));
    }

    static boolean canSword2(ItemStack sword) {
        return Gear.canSword(Gear.tierSword(sword));
    }

    static boolean canSpan(BoryaEntity who) {
        return (spanOnPrepWall || OpenSkills.opens("fight", "размах")) && !Gear.bestSword(who).isEmpty();
    }

    static boolean canJump(BoryaEntity who) {
        return jumpOnPrepWall || OpenSkills.opens("fight", "прыжок");
    }

    private static boolean skillBow() {
        return bowOnPrepWall || OpenSkills.opens("fight", "лук");
    }

    static boolean canBow(BoryaEntity who) {
        return Gear.skillBow() && !Gear.found(who, Items.BOW, true).isEmpty() && !Gear.found(who, Items.ARROW, false).isEmpty();
    }

    private static boolean skillShield() {
        return shieldOnPrepWall || OpenSkills.opens("fight", "щит");
    }

    static boolean canShield() {
        return Gear.skillShield();
    }

    static boolean skillCreeper() {
        return creeperOnPrepWall || OpenSkills.opens("fight", "крипер");
    }

    static boolean skillSkeleton() {
        return skeletonOnPrepWall || OpenSkills.opens("fight", "скелеты");
    }

    static boolean canShield(BoryaEntity who) {
        return Gear.skillShield() && (who.getOffHandStack().getItem() == Items.SHIELD || !Gear.found(who, Items.SHIELD, false).isEmpty()) && who.shieldMay();
    }

    boolean tookOutShield(BoryaEntity who) {
        this.brawlIn = who.getEntityWorld().getTime();
        if (who.getOffHandStack().getItem() == Items.SHIELD) {
            return true;
        }
        ItemStack shield = Gear.found(who, Items.SHIELD, false);
        Inventory sack = who.bag();
        for (int i = 0; i < sack.size() && !shield.isEmpty(); ++i) {
            if (sack.getStack(i) != shield) continue;
            sack.setStack(i, who.getOffHandStack());
            who.setStackInHand(Hand.OFF_HAND, shield);
            this.shieldTakeIn = who.getEntityWorld().getTime();
            return true;
        }
        return false;
    }

    private static ItemStack found(BoryaEntity who, Item what, boolean hand) {
        if (hand && who.getMainHandStack().getItem() == what) {
            return who.getMainHandStack();
        }
        for (int i = 0; i < who.bag().size(); ++i) {
            if (!(who.bag().getStack(i).getItem() == what)) continue;
            return who.bag().getStack(i);
        }
        return ItemStack.EMPTY;
    }

    static boolean existsArrow(BoryaEntity who) {
        return !Gear.found(who, Items.ARROW, false).isEmpty();
    }

    static void minusArrow(BoryaEntity who, ItemStack BOW) {
        if (!Gear.endless(BOW)) {
            Gear.found(who, Items.ARROW, false).decrement(1);
        }
    }

    static boolean endless(ItemStack BOW) {
        return Enchantments.levelN(BOW, net.minecraft.enchantment.Enchantments.INFINITY) > 0;
    }

    static ItemStack bestBow(BoryaEntity who) {
        ItemStack best2 = who.getMainHandStack().getItem() == Items.BOW ? who.getMainHandStack() : ItemStack.EMPTY;
        for (int i = 0; i < who.bag().size(); ++i) {
            ItemStack s = who.bag().getStack(i);
            if (!((s.getItem() == Items.BOW)) || !best2.isEmpty() && Enchantments.levelN(s, net.minecraft.enchantment.Enchantments.POWER) <= Enchantments.levelN(best2, net.minecraft.enchantment.Enchantments.POWER)) continue;
            best2 = s;
        }
        return best2;
    }

    void tookOutBow(BoryaEntity who) {
        this.brawlIn = who.getEntityWorld().getTime();
        ItemStack BOW = Gear.bestBow(who);
        if (BOW.isEmpty() || BOW == who.getMainHandStack()) {
            return;
        }
        Inventory sack = who.bag();
        for (int i = 0; i < sack.size(); ++i) {
            if (sack.getStack(i) != BOW) continue;
            sack.setStack(i, who.getMainHandStack());
            who.setStackInHand(Hand.MAIN_HAND, BOW);
            this.bowTakeIn = who.getEntityWorld().getTime();
            return;
        }
    }

    void byTakeBow(BoryaEntity who, Entity goals2) {
        ItemStack inHand = who.getMainHandStack();
        if (!((inHand.getItem() == Items.BOW))) {
            return;
        }
        this.returnSword(who, goals2);
        if (who.getMainHandStack() != inHand) {
            return;
        }
        if (Gear.intoSack(who, inHand)) {
            who.setStackInHand(Hand.MAIN_HAND, ItemStack.EMPTY);
        }
    }

    // Меч, лук или щит из руки - обратно в мешок по его раскладке: в своё место (или в запас), иначе в открытые
    // ячейки. Раньше клал в первую пустую ячейку подряд, и при забитых открытых ячейках вещь ложилась в закрытую
    // (сверх навыка мешка), и мешок считался переполненным.
    private static boolean intoSack(BoryaEntity who, ItemStack thing2) {
        return who.stow(thing2).isEmpty();
    }

    private static boolean canArmor(int tier) {
        return tier > 0 && (canOnPrepWall >= tier || OpenSkills.opens("fight", "б" + tier));
    }

    static boolean canIronArmor() {
        return Gear.canArmor(2);
    }

    public void alreadyAsked() {
        this.askedSword = Gear.canSwordTo();
        this.askedArmor = Gear.canArmorTo();
    }

    private static int canSwordTo() {
        for (int with = 5; with >= 1; --with) {
            if (!Gear.canSword(with)) continue;
            return with;
        }
        return 0;
    }

    private static int canArmorTo() {
        for (int with = 4; with >= 1; --with) {
            if (!Gear.canArmor(with)) continue;
            return with;
        }
        return 0;
    }

    static float damageWithoutEnchant(ItemStack sword) {
        float f;
        Item item = sword.getItem();
        if (item instanceof ToolItem) {
            ToolItem t = (ToolItem)item;
            f = t.getMaterial().getAttackDamage() + 4.0f;
        } else {
            f = 2.0f;
        }
        return f;
    }

    public static float damage(ItemStack sword, Entity goals2) {
        float damage = Gear.damageWithoutEnchant(sword);
        int sharpness = Enchantments.levelN(sword, net.minecraft.enchantment.Enchantments.SHARPNESS);
        if (sharpness > 0) {
            damage += 0.5f * (float)sharpness + 0.5f;
        }
        if (goals2 instanceof LivingEntity && ((LivingEntity)goals2).getGroup() == EntityGroup.UNDEAD) {
            damage += 2.5f * (float)Enchantments.levelN(sword, net.minecraft.enchantment.Enchantments.SMITE);
        }
        if (goals2 instanceof LivingEntity && ((LivingEntity)goals2).getGroup() == EntityGroup.ARTHROPOD) {
            damage += 2.5f * (float)Enchantments.levelN(sword, net.minecraft.enchantment.Enchantments.BANE_OF_ARTHROPODS);
        }
        return damage;
    }

    public static float strengthSword(ItemStack sword) {
        return Gear.damage(sword, null);
    }

    static double pointsSword(ItemStack sword, Entity goals2) {
        return Gear.tierSword(sword) > 0 ? 3.0 * (double)(Gear.damage(sword, goals2) - 3.0f) : 0.0;
    }

    static ItemStack bestSword(BoryaEntity who, Entity goals2) {
        ItemStack inHand = who.getMainHandStack();
        ItemStack best2 = Gear.canSword(Gear.tierSword(inHand)) ? inHand : ItemStack.EMPTY;
        float STRENGTH = best2.isEmpty() ? 0.0f : Gear.damage(best2, goals2);
        for (int i = 0; i < who.bag().size(); ++i) {
            ItemStack s = who.bag().getStack(i);
            if (!Gear.canSword(Gear.tierSword(s))) continue;
            float with = Gear.damage(s, goals2);
            if (!best2.isEmpty() && !(with > STRENGTH)) continue;
            best2 = s;
            STRENGTH = with;
        }
        return best2;
    }

    static ItemStack bestSword(BoryaEntity who) {
        return Gear.bestSword(who, null);
    }

    static boolean netheriteAll(BoryaEntity who) {
        if (!Gear.existsSword(who, 5)) {
            return false;
        }
        for (EquipmentSlot place3 : EquipmentSlot.values()) {
            if (place3.getType() != EquipmentSlot.Type.ARMOR || Gear.tierArmor(who.getEquippedStack(place3)) >= 4) continue;
            return false;
        }
        return true;
    }

    private static boolean existsSword(BoryaEntity who, int tier) {
        if (!Gear.canSword(tier)) {
            return false;
        }
        if (Gear.tierSword(who.getMainHandStack()) == tier) {
            return true;
        }
        for (int i = 0; i < who.bag().size(); ++i) {
            if (Gear.tierSword(who.bag().getStack(i)) != tier) continue;
            return true;
        }
        return false;
    }

    static double pointsArmor(ItemStack parts2) {
        Item item = parts2.getItem();
        if (!(item instanceof ArmorItem)) {
            return 0.0;
        }
        ArmorItem armor = (ArmorItem)item;
        return (double)armor.getProtection() / 2.0 + (double)armor.getMaterial().getToughness() / 2.0 + 0.5 * (double)Enchantments.levelN(parts2, net.minecraft.enchantment.Enchantments.PROTECTION);
    }

    static double bonus(BoryaEntity who, boolean arrows, Entity goals2) {
        double bonus = Gear.pointsSword(who.gear().swordForBrawl(who, goals2), goals2);
        if (Gear.canBow(who)) {
            bonus += arrows ? 1.0 : 3.0;
        }
        if (Gear.canShield(who)) {
            bonus += arrows ? 8.0 : 6.0;
        }
        for (EquipmentSlot place3 : EquipmentSlot.values()) {
            if (place3.getType() != EquipmentSlot.Type.ARMOR) continue;
            bonus += Gear.pointsArmor(who.getEquippedStack(place3));
        }
        return bonus;
    }

    void tookOutSword(BoryaEntity who, Entity goals2) {
        this.brawlIn = who.getEntityWorld().getTime();
        this.swordBrawl = Gear.bestSword(who, goals2);
        this.inHand(who, this.swordBrawl);
    }

    void returnSword(BoryaEntity who, Entity goals2) {
        if (!Gear.exists(who, this.swordBrawl)) {
            this.tookOutSword(who, goals2);
            return;
        }
        this.brawlIn = who.getEntityWorld().getTime();
        this.inHand(who, this.swordBrawl);
    }

    ItemStack swordForBrawl(BoryaEntity who, Entity goals2) {
        return who.tasks().current() instanceof Fight && Gear.exists(who, this.swordBrawl) ? this.swordBrawl : Gear.bestSword(who, goals2);
    }

    private static boolean exists(BoryaEntity who, ItemStack thing2) {
        if (thing2.isEmpty()) {
            return false;
        }
        if (who.getMainHandStack() == thing2) {
            return true;
        }
        for (int i = 0; i < who.bag().size(); ++i) {
            if (who.bag().getStack(i) != thing2) continue;
            return true;
        }
        return false;
    }

    private void inHand(BoryaEntity who, ItemStack thing2) {
        if (thing2.isEmpty() || thing2 == who.getMainHandStack()) {
            return;
        }
        Inventory sack = who.bag();
        for (int i = 0; i < sack.size(); ++i) {
            if (sack.getStack(i) != thing2) continue;
            sack.setStack(i, who.getMainHandStack());
            who.setStackInHand(Hand.MAIN_HAND, thing2);
            return;
        }
    }

    void fightHim(BoryaEntity who) {
        this.brawlIn = who.getEntityWorld().getTime();
    }

    public boolean wait2() {
        return this.waitWith >= 0L;
    }

    public boolean waitArmor() {
        return this.waitArmor;
    }

    public void forNowSo(BoryaEntity who, PlayerEntity you) {
        this.waitWith = -1L;
        who.answer2(Lines.FIGHT_FIST, you, Set.of(this.waitArmor ? "броня" : "меч"));
    }

    public Tools tool() {
        return this.tool;
    }

    public void tick(BoryaEntity who) {
        BoryaEntity.PickedUp p;
        ItemStack inLeftSide;
        this.tool.tick(who);
        if (!this.may()) {
            return;
        }
        long now2 = who.getEntityWorld().getTime();
        ItemStack inHand = who.getMainHandStack();
        if ((Gear.tierSword(inHand) > 0 || inHand.getItem() == Items.BOW) && now2 - this.brawlIn > 40L && !(who.tasks().current() instanceof Fight)) {
            this.swordBrawl = ItemStack.EMPTY;
            if (Gear.intoSack(who, inHand)) {
                who.setStackInHand(Hand.MAIN_HAND, ItemStack.EMPTY);
            }
        }
        if ((inLeftSide = who.getOffHandStack()).getItem() == Items.SHIELD && now2 - this.brawlIn > 40L && !(who.tasks().current() instanceof Fight) && !(who.tasks().current() instanceof BringBack) && !who.shieldLifts() && Gear.intoSack(who, inLeftSide)) {
            who.setStackInHand(Hand.OFF_HAND, ItemStack.EMPTY);
        }
        if ((p = who.pickedUp()) != null && p != this.sawGift) {
            this.sawGift = p;
            if (p.offFrom() != null) {
                this.gift2(who, p.what(), p.offFrom());
            }
        }
        this.asked2(who, now2);
    }

    ReceivedStack received() {
        return this.received;
    }

    void forgetsReceived() {
        this.received = null;
    }

    public boolean show2(BoryaEntity who, ItemStack what, PlayerEntity offFrom, Identifier kind, Set<String> mark2) {
        if (!Received.may(who)) {
            return false;
        }
        this.received = new ReceivedStack(what, offFrom, kind, mark2, who.getEntityWorld().getTime());
        return true;
    }

    static Identifier notCan(ItemStack what) {
        return what.getItem() instanceof ShovelItem ? Lines.SHOVEL_NOT_CAN : (what.getItem() instanceof AxeItem ? Lines.FIREWOOD_NOT_CAN : Lines.FIGHT_NOT_CAN);
    }

    public void gift2(BoryaEntity who, ItemStack what, PlayerEntity offFrom) {
        boolean can;
        if (BoryaSack.shovelNotAlongStrength(what)) {
            return;
        }
        if (what.getItem() == Items.BOW || what.getItem() == Items.ARROW || what.getItem() == Items.SHIELD) {
            this.giftBow(who, what, offFrom);
            return;
        }
        int sword = Gear.tierSword(what);
        int armor = Gear.tierArmor(what);
        if (sword == 0 && armor == 0) {
            if (this.waitWith >= 0L) {
                this.waitWith = who.getEntityWorld().getTime();
                if (Flowers.kind(what) == null && !BoryaSack.block(what) && Tools.genus(what) == null) {
                    who.answer2(Lines.FIGHT_OTHER, offFrom, Set.of(this.waitArmor ? "броня" : "меч"));
                }
            }
            return;
        }
        HashSet<String> mark2 = new HashSet<String>();
        mark2.add(sword > 0 ? "меч" : "броня");
        mark2.add(sword > 0 ? Gear.kindSword(what) : Gear.kindArmor(what));
        if (Gear.canSword(4)) {
            mark2.add("умеет алмазный");
        }
        boolean bl = can = sword > 0 ? Gear.canSword(sword) : Gear.canArmor(armor);
        if (!can) {
            this.fromGiveBack(who, what, offFrom, mark2);
            offFrom.sendMessage((Text)new TranslatableText((String)(sword > 0 ? "mcfriend.gear.no_sword" : "mcfriend.gear.no_armor")).formatted(Formatting.GRAY), false);
            McFriend.LOGGER.info("Боря: снаряжение — {}, таким не умею, вернул", what.getItem());
            return;
        }
        boolean asked2 = this.waitWith >= 0L && !this.waitArmor;
        this.waitWith = -1L;
        if (armor > 0) {
            Gear.wearIt(who);
        }
        if (!asked2 || sword == 0 || !this.show2(who, what, offFrom, Lines.FIGHT_TAKE, mark2)) {
            who.answer2(Lines.FIGHT_TAKE, offFrom, mark2);
        }
        McFriend.LOGGER.info("Боря: снаряжение — ты дал {}", what.getItem());
    }

    private void giftBow(BoryaEntity who, ItemStack what, PlayerEntity offFrom) {
        boolean can;
        boolean shield = what.getItem() == Items.SHIELD;
        boolean ARROW = what.getItem() == Items.ARROW;
        boolean bl = can = shield ? Gear.skillShield() : Gear.skillBow();
        Set<String> mark2 = Set.of(shield ? "щит" : (ARROW ? "стрелы" : "лук"));
        if (!ARROW && !can) {
            this.fromGiveBack(who, what, offFrom, mark2);
            offFrom.sendMessage((Text)new TranslatableText((String)(shield ? "mcfriend.gear.no_shield" : "mcfriend.gear.no_bow")).formatted(Formatting.GRAY), false);
            McFriend.LOGGER.info("Боря: снаряжение — {}, таким не умею, вернул", what.getItem());
            return;
        }
        if (!(!can || ARROW && Gear.found(who, Items.BOW, true).isEmpty())) {
            who.answer2(Lines.FIGHT_TAKE, offFrom, mark2);
        }
        McFriend.LOGGER.info("Боря: снаряжение — ты дал {}", what.getItem());
    }

    private static String kindSword(ItemStack than) {
        Item item = than.getItem();
        if (!(item instanceof ToolItem)) {
            return "";
        }
        ToolItem t = (ToolItem)item;
        return t.getMaterial() == ToolMaterials.WOOD ? "деревянный" : (t.getMaterial() == ToolMaterials.STONE ? "каменный" : (t.getMaterial() == ToolMaterials.IRON ? "железный" : (t.getMaterial() == ToolMaterials.GOLD ? "золотой" : (t.getMaterial() == ToolMaterials.DIAMOND ? "алмазный" : "незеритовый"))));
    }

    private static String kindArmor(ItemStack than) {
        Item item = than.getItem();
        if (!(item instanceof ArmorItem)) {
            return "";
        }
        ArmorItem armor = (ArmorItem)item;
        ArmorMaterial material = armor.getMaterial();
        return material.equals(ArmorMaterials.LEATHER) ? "кожаная" : (material.equals(ArmorMaterials.CHAIN) ? "кольчужная" : (material.equals(ArmorMaterials.IRON) ? "железная" : (material.equals(ArmorMaterials.GOLD) ? "золотая" : (material.equals(ArmorMaterials.DIAMOND) ? "алмазная" : (material.equals(ArmorMaterials.NETHERITE) ? "незеритовая" : "")))));
    }

    Back back() {
        return this.back;
    }

    private void fromGiveBack(BoryaEntity who, ItemStack what, PlayerEntity offFrom, Set<String> mark2) {
        if (this.back != null) {
            this.returnNow(who);
        }
        if (BringBack.may(who)) {
            this.back = new Back(what.copy(), offFrom, mark2, who.getEntityWorld().getTime());
            return;
        }
        this.returnName(who, what, offFrom);
        who.answer2(Gear.notCan(what), offFrom, mark2);
    }

    boolean alongHoldAndReturn(BoryaEntity who, ItemStack what, PlayerEntity offFrom) {
        if (!BringBack.may(who)) {
            return false;
        }
        if (this.back != null) {
            this.returnNow(who);
        }
        this.back = new Back(what.copy(), offFrom, Set.of(), who.getEntityWorld().getTime());
        return true;
    }

    void returnNow(BoryaEntity who) {
        if (this.back != null) {
            this.returnName(who, this.back.what(), this.back.offFrom());
            this.back = null;
        }
    }

    void returnAlongOld(BoryaEntity who) {
        Back o = this.back;
        if (o != null) {
            this.returnNow(who);
            who.answer2(Gear.notCan(o.what()), o.offFrom(), o.mark2());
        }
    }

    private void returnName(BoryaEntity who, ItemStack what, PlayerEntity offFrom) {
        Inventory sack = who.bag();
        for (int i = 0; i < sack.size(); ++i) {
            ItemStack s = sack.getStack(i);
            if (!ItemStack.areItemsEqual((ItemStack)s, (ItemStack)what)) continue;
            sack.setStack(i, ItemStack.EMPTY);
            Toss.underFeet((LivingEntity)who, s, offFrom.getPos());
            return;
        }
        ItemStack inHand = who.getMainHandStack();
        if (ItemStack.areItemsEqual((ItemStack)inHand, (ItemStack)what)) {
            who.setStackInHand(Hand.MAIN_HAND, ItemStack.EMPTY);
            Toss.underFeet((LivingEntity)who, inHand, offFrom.getPos());
        }
    }

    public static void wearIt(BoryaEntity who) {
        Inventory sack = who.bag();
        for (int i = 0; i < sack.size(); ++i) {
            Item item;
            ItemStack s = sack.getStack(i);
            int with = Gear.tierArmor(s);
            if (with == 0 || !Gear.canArmor(with) || !((item = s.getItem()) instanceof ArmorItem)) continue;
            ArmorItem armor = (ArmorItem)item;
            EquipmentSlot place3 = armor.getSlotType();
            ItemStack worn = who.getEquippedStack(place3);
            if (!(Gear.pointsArmor(s) > Gear.pointsArmor(worn))) continue;
            sack.setStack(i, worn);
            who.equipStack(place3, s);
            who.setEquipmentDropChance(place3, 2.0f);
        }
    }

    private void asked2(BoryaEntity who, long now2) {
        if (this.waitWith >= 0L) {
            if (now2 - this.waitWith >= 600L) {
                this.waitWith = -1L;
                PlayerEntity you = who.getEntityWorld().getClosestPlayer((Entity)who, -1.0);
                if (!this.waitArmor && you != null && who.canSee((Entity)you)) {
                    Remark.say2(who, Lines.FIGHT_FIST, null, Set.of("меч"));
                }
            }
            return;
        }
        if (who.age % 40 != 0 || !(who.tasks().current() instanceof NothingToDo) && !(who.tasks().current() instanceof Follow)) {
            return;
        }
        PlayerEntity you = who.getEntityWorld().getClosestPlayer((Entity)who, 8.0);
        if (!(you instanceof ServerPlayerEntity) || you.isSpectator() || !who.canSee((Entity)you)) {
            return;
        }
        int sword = Gear.canSwordTo();
        if (sword > this.askedSword && Gear.bestSword(who).isEmpty() && !WoodenThings.mines2()) {
            this.askedSword = sword;
            this.waitWith = now2;
            this.waitArmor = false;
            who.answer2(Lines.FIGHT_GIVE, you, Set.of("меч"));
            return;
        }
        int armor = Gear.canArmorTo();
        if (armor >= 2 && armor > this.askedArmor && !Gear.existsArmor(who) && !IronThings.makes()) {
            this.askedArmor = armor;
            this.waitWith = now2;
            this.waitArmor = true;
            who.answer2(Lines.FIGHT_GIVE, you, Set.of("броня"));
        }
    }

    private static boolean existsArmor(BoryaEntity who) {
        for (EquipmentSlot place3 : EquipmentSlot.values()) {
            if (place3.getType() != EquipmentSlot.Type.ARMOR || who.getEquippedStack(place3).isEmpty()) continue;
            return true;
        }
        return false;
    }

    public void saved(NbtCompound TAG) {
        TAG.putInt("ПросилМеч", this.askedSword);
        TAG.putInt("ПросилБроню", this.askedArmor);
        this.tool.saved(TAG);
    }

    public void readIt(NbtCompound TAG) {
        this.askedSword = TAG.getInt("ПросилМеч");
        this.askedArmor = TAG.getInt("ПросилБроню");
        this.tool.readIt(TAG);
    }

    record ReceivedStack(ItemStack what, PlayerEntity offFrom, Identifier kind, Set<String> mark2, long whenName) {
    }

    record Back(ItemStack what, PlayerEntity offFrom, Set<String> mark2, long whenName) {
    }
}

