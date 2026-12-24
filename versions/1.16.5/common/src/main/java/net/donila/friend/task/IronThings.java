/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.task;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import net.donila.friend.box.Box;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.task.WoodenThings;
import net.donila.friend.task.Gear;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.inventory.Inventory;
import net.minecraft.item.ArmorItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemConvertible;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.item.ShieldItem;
import net.minecraft.tag.ItemTags;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public final class IronThings {
    public static final int BIT_ARMOR_PIECE = 15;
    private static final Object[] ORDERLY = new Object[]{WoodenThings.Thing.SWORD, WoodenThings.Thing.PICKAXE, WoodenThings.Thing.AXE, ArmorPiece.CHESTPLATE, ArmorPiece.LEGGINGS, ArmorPiece.BOOTS, ArmorPiece.HELMET, ArmorPiece.SHIELD, WoodenThings.Thing.SHOVEL, WoodenThings.Thing.HOE};
    public static final int TICK_ON_PREP_ITEM_PIECE = 200;

    private IronThings() {
    }

    public static boolean ingot(ItemStack s) {
        return s.getItem() == Items.IRON_INGOT;
    }

    public static boolean raw(ItemStack s) {
        return (s.getItem() == Items.IRON_ORE);
    }

    public static boolean iron(ItemStack s) {
        return IronThings.ingot(s) || IronThings.raw(s);
    }

    public static boolean coal(ItemStack s) {
        return s.getItem() == Items.COAL || s.getItem() == Items.CHARCOAL;
    }

    public static int ingotByHim(BoryaEntity who) {
        return Box.count(who.bag(), IronThings::ingot);
    }

    public static int rawByHim(BoryaEntity who) {
        return Box.count(who.bag(), IronThings::raw);
    }

    public static int cornerByHim(BoryaEntity who) {
        return Box.count(who.bag(), IronThings::coal);
    }

    public static int inChest(BoryaEntity who, ServerWorld world3) {
        int all2 = 0;
        for (BlockPos p : WoodenThings.chestHome(who, world3)) {
            Inventory boxN = Box.at((World)world3, p);
            if (boxN == null) continue;
            all2 += Box.count(boxN, IronThings::iron);
        }
        return all2;
    }

    public static boolean own(BoryaEntity who, ItemStack s) {
        if (s.getItem() == Items.FURNACE) {
            return true;
        }
        return !(!IronThings.iron(s) && !IronThings.coal(s) || !who.stockIron().needIron() && who.stockIron().smelter2() == null);
    }

    public static boolean makes() {
        return WoodenThings.mines2() && WoodenThings.ironHowWiggle();
    }

    public static boolean needIron(BoryaEntity who, WoodenThings.Thing in) {
        if (!WoodenThings.can(in, WoodenThings.Tier.IRON)) {
            return false;
        }
        List<ItemStack> my = WoodenThings.my(who, in);
        return my.isEmpty() || WoodenThings.worse(in, my, WoodenThings.Tier.IRON) || my.stream().allMatch(WoodenThings::almostBroke);
    }

    public static boolean need(BoryaEntity who, ArmorPiece d3) {
        if (!WoodenThings.ironHowWiggle()) {
            return false;
        }
        Inventory sack = who.bag();
        if (d3 == ArmorPiece.SHIELD) {
            if (!Gear.canShield() || who.getOffHandStack().getItem() instanceof ShieldItem) {
                return false;
            }
            return !Box.has(sack, s -> s.getItem() instanceof ShieldItem);
        }
        if (!Gear.canIronArmor() || Gear.tierArmor(who.getEquippedStack(d3.place3)) >= 2) {
            return false;
        }
        for (int i = 0; i < sack.size(); ++i) {
            ArmorItem armor;
            ItemStack s2 = sack.getStack(i);
            Item item = s2.getItem();
            if (!(item instanceof ArmorItem) || (armor = (ArmorItem)item).getSlotType() != d3.place3 || Gear.tierArmor(s2) < 2) continue;
            return false;
        }
        return true;
    }

    static Spread countUp(BoryaEntity who, ServerWorld world3) {
        Spread r2 = new Spread();
        if (!WoodenThings.ironHowWiggle()) {
            return r2;
        }
        r2.ingot = IronThings.ingotByHim(who);
        r2.raw = IronThings.rawByHim(who);
        r2.inFurnace = who.stockIron().myInFurnace();
        r2.inChest = who.home().home() == null ? 0 : IronThings.inChest(who, world3);
        int exists = r2.all2();
        int ingot = r2.ingot;
        boolean grip = true;
        for (Object o : ORDERLY) {
            boolean now2;
            int must;
            if (o instanceof WoodenThings.Thing) {
                WoodenThings.Thing in = (WoodenThings.Thing)(o);
                if (!IronThings.needIron(who, in)) continue;
                must = in.plank2;
                r2.needAll.add(in);
            } else {
                ArmorPiece d3 = (ArmorPiece)o;
                if (!IronThings.need(who, d3)) continue;
                must = d3.iron;
                r2.armorPieceAll.add(d3);
            }
            r2.need += must;
            if (!grip || exists < must) {
                grip = false;
                continue;
            }
            exists -= must;
            r2.onPrepGoals += must;
            boolean bl = now2 = ingot >= must;
            if (!now2 && r2.firstWait == 0) {
                r2.firstWait = must;
                r2.ingotUnderHerAcc = ingot;
            }
            int n = ingot = now2 ? ingot - must : 0;
            if (o instanceof WoodenThings.Thing) {
                WoodenThings.Thing in = (WoodenThings.Thing)(o);
                r2.goals2.add(in);
                if (!now2) continue;
                r2.now2.add(in);
                continue;
            }
            r2.armorPiece.add((ArmorPiece)o);
            if (!now2) continue;
            r2.armorPieceNow.add((ArmorPiece)o);
        }
        return r2;
    }

    public static boolean goals2(BoryaEntity who, WoodenThings.Thing in) {
        World world;
        if (!WoodenThings.ironHowWiggle() || !((world = who.getEntityWorld()) instanceof ServerWorld)) {
            return false;
        }
        ServerWorld world3 = (ServerWorld)world;
        return who.stockIron().spread((BoryaEntity)who, (ServerWorld)world3).goals2.contains(in);
    }

    public static boolean now2(BoryaEntity who, ServerWorld world3, WoodenThings.Thing in) {
        return who.stockIron().spread((BoryaEntity)who, (ServerWorld)world3).now2.contains(in);
    }

    public static int mask(Spread r2) {
        int mask = 0;
        for (WoodenThings.Thing in : r2.needAll) {
            mask |= new WoodenThings.Order(in, WoodenThings.Tier.IRON).bit();
        }
        for (ArmorPiece d3 : r2.armorPieceAll) {
            mask |= d3.bit();
        }
        return mask;
    }

    public static int cornerOnPrep(int ore) {
        return (ore + 7) / 8;
    }

    public static int plankOnPrepSmelter(int ore) {
        return (ore * 2 + 2) / 3;
    }

    public static int leftBehindOneself(BoryaEntity who, Map<Item, Integer> GIVES) {
        ServerWorld world3;
        block5: {
            block4: {
                World world;
                if (!IronThings.makes() || !((world = who.getEntityWorld()) instanceof ServerWorld)) break block4;
                world3 = (ServerWorld)world;
                if (!GIVES.isEmpty()) break block5;
            }
            return 0;
        }
        Spread r2 = who.stockIron().spread(who, world3);
        int mustRaw = Math.max(0, r2.need - r2.ingot - r2.inFurnace);
        int leftBehind = 0;
        int rawLeftBehind = 0;
        for (Map.Entry<Item, Integer> e : GIVES.entrySet()) {
            if (mustRaw <= 0) break;
            if (!IronThings.raw(new ItemStack((ItemConvertible)e.getKey()))) continue;
            int n2 = Math.min(e.getValue(), mustRaw);
            e.setValue(e.getValue() - n2);
            mustRaw -= n2;
            rawLeftBehind += n2;
            leftBehind += n2;
        }
        int rawAll = Math.min(Math.max(0, r2.need - r2.ingot - r2.inFurnace), r2.raw);
        int coalMust = rawLeftBehind > 0 || rawAll > 0 ? IronThings.cornerOnPrep(Math.max(rawLeftBehind, rawAll)) : 0;
        for (Map.Entry<Item, Integer> e : GIVES.entrySet()) {
            if (coalMust <= 0) break;
            if (!IronThings.coal(new ItemStack((ItemConvertible)e.getKey()))) continue;
            int n3 = Math.min(e.getValue(), coalMust);
            e.setValue(e.getValue() - n3);
            coalMust -= n3;
            leftBehind += n3;
        }
        GIVES.values().removeIf(n -> n <= 0);
        return leftBehind;
    }

    static boolean takeOutIngot(BoryaEntity who, int howMany) {
        return WoodenThings.takeOut(who, IronThings::ingot, howMany);
    }

    public static ItemStack withDoes(BoryaEntity who, ServerWorld world3, ArmorPiece d3) {
        if (IronThings.ingotByHim(who) < d3.iron) {
            return ItemStack.EMPTY;
        }
        if (d3.plank2 > 0) {
            WoodenThings.inPlank(who, world3, d3.plank2);
            if (!WoodenThings.takeOut(who, WoodenThings::plank, d3.plank2)) {
                return ItemStack.EMPTY;
            }
        }
        if (!IronThings.takeOutIngot(who, d3.iron)) {
            return ItemStack.EMPTY;
        }
        return new ItemStack((ItemConvertible)d3.thing2);
    }

    public static enum ArmorPiece implements WoodenThings.Product
    {
        CHESTPLATE(Items.IRON_CHESTPLATE, EquipmentSlot.CHEST, 8, 0, "железный нагрудник", "делает нагрудник"),
        LEGGINGS(Items.IRON_LEGGINGS, EquipmentSlot.LEGS, 7, 0, "железные поножи", "делает поножи"),
        BOOTS(Items.IRON_BOOTS, EquipmentSlot.FEET, 4, 0, "железные ботинки", "делает ботинки"),
        HELMET(Items.IRON_HELMET, EquipmentSlot.HEAD, 5, 0, "железный шлем", "делает шлем"),
        SHIELD(Items.SHIELD, EquipmentSlot.OFFHAND, 1, 6, "щит", "делает щит");

        public final Item thing2;
        public final EquipmentSlot place3;
        public final int iron;
        public final int plank2;
        public final String name;
        public final String task2;

        private ArmorPiece(Item thing2, EquipmentSlot place3, int iron, int plank2, String name, String task2) {
            this.thing2 = thing2;
            this.place3 = place3;
            this.iron = iron;
            this.plank2 = plank2;
            this.name = name;
            this.task2 = task2;
        }

        @Override
        public Item object() {
            return this.thing2;
        }

        @Override
        public String displayName() {
            return this.name;
        }

        @Override
        public String task2() {
            return this.task2;
        }

        @Override
        public WoodenThings.Tier tier() {
            return WoodenThings.Tier.IRON;
        }

        @Override
        public int iron() {
            return this.iron;
        }

        @Override
        public int plankWithTop() {
            return this.plank2;
        }

        public int bit() {
            return 1 << 15 + this.ordinal();
        }
    }

    public static final class Spread {
        public final EnumSet<WoodenThings.Thing> goals2 = EnumSet.noneOf(WoodenThings.Thing.class);
        public final EnumSet<WoodenThings.Thing> now2 = EnumSet.noneOf(WoodenThings.Thing.class);
        public final List<ArmorPiece> armorPiece = new ArrayList<ArmorPiece>();
        public final List<ArmorPiece> armorPieceNow = new ArrayList<ArmorPiece>();
        public final EnumSet<WoodenThings.Thing> needAll = EnumSet.noneOf(WoodenThings.Thing.class);
        public final List<ArmorPiece> armorPieceAll = new ArrayList<ArmorPiece>();
        public int need;
        public int ingot;
        public int raw;
        public int inFurnace;
        public int inChest;
        public int firstWait;
        public int ingotUnderHerAcc;
        public int onPrepGoals;

        public int all2() {
            return this.ingot + this.raw + this.inFurnace + this.inChest;
        }

        public int notGrip() {
            return Math.max(0, this.need - this.all2());
        }

        public boolean existsNow() {
            return !this.now2.isEmpty() || !this.armorPieceNow.isEmpty();
        }

        public String toString() {
            return "нужно " + this.need + " (" + String.valueOf(this.needAll) + String.valueOf(this.armorPieceAll) + "), слитков " + this.ingot + ", сырья " + this.raw + ", в печке " + this.inFurnace + ", в сундуках " + this.inChest + "; цель " + String.valueOf(this.goals2) + String.valueOf(this.armorPiece) + ", сейчас " + String.valueOf(this.now2) + String.valueOf(this.armorPieceNow);
        }
    }
}

