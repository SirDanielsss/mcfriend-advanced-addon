package net.donila.friend.task;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import net.donila.friend.box.Box;
import net.donila.friend.entity.BoryaEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.Container;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ShieldItem;
import net.minecraft.world.level.ItemLike;

public final class IronThings {
    public static final int BIT_ARMOR_PIECE = 15;
    private static final Object[] ORDERLY = new Object[]{
        WoodenThings.Thing.SWORD,
        WoodenThings.Thing.PICKAXE,
        WoodenThings.Thing.AXE,
        IronThings.ArmorPiece.CHESTPLATE,
        IronThings.ArmorPiece.LEGGINGS,
        IronThings.ArmorPiece.BOOTS,
        IronThings.ArmorPiece.HELMET,
        IronThings.ArmorPiece.SHIELD,
        WoodenThings.Thing.SHOVEL,
        WoodenThings.Thing.HOE
    };
    private static final Object[] PICKAXE_ORDER = new Object[]{
        WoodenThings.Thing.PICKAXE,
        WoodenThings.Thing.SWORD,
        WoodenThings.Thing.AXE,
        IronThings.ArmorPiece.CHESTPLATE,
        IronThings.ArmorPiece.LEGGINGS,
        IronThings.ArmorPiece.BOOTS,
        IronThings.ArmorPiece.HELMET,
        IronThings.ArmorPiece.SHIELD,
        WoodenThings.Thing.SHOVEL,
        WoodenThings.Thing.HOE
    };
    public static final int TICK_ON_PREP_ITEM_PIECE = 200;

    private IronThings() {
    }

    public static boolean ingot(ItemStack s) {
        return s.is(Items.IRON_INGOT);
    }

    public static boolean raw(ItemStack s) {
        return s.is(Items.RAW_IRON) || s.is(ItemTags.IRON_ORES);
    }

    public static boolean iron(ItemStack s) {
        return ingot(s) || raw(s);
    }

    public static boolean coal(ItemStack s) {
        return s.is(Items.COAL) || s.is(Items.CHARCOAL);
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

    public static int inChest(BoryaEntity who, ServerLevel world3) {
        int all2 = 0;

        for (BlockPos p : WoodenThings.chestHome(who, world3)) {
            Container boxN = Box.at(world3, p);
            if (boxN != null) {
                all2 += Box.count(boxN, IronThings::iron);
            }
        }

        return all2;
    }

    public static boolean own(BoryaEntity who, ItemStack s) {
        return s.is(Items.FURNACE) ? true : (iron(s) || coal(s)) && (who.stockIron().needIron() || who.stockIron().smelter2() != null);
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

    public static boolean need(BoryaEntity who, IronThings.ArmorPiece d3) {
        if (!WoodenThings.ironHowWiggle()) {
            return false;
        }

        Container sack = who.bag();
        if (d3 == IronThings.ArmorPiece.SHIELD) {
            return Gear.canShield() && !(who.getOffhandItem().getItem() instanceof ShieldItem)
                ? !Box.has(sack, sx -> sx.getItem() instanceof ShieldItem)
                : false;
        }

        if (Gear.canIronArmor() && Gear.tierArmor(who.getItemBySlot(d3.place3)) < 2) {
            for (int i = 0; i < sack.getContainerSize(); i++) {
                ItemStack s = sack.getItem(i);
                if (s.getItem() instanceof ArmorItem armor && armor.getEquipmentSlot() == d3.place3 && Gear.tierArmor(s) >= 2) {
                    return false;
                }
            }

            return true;
        } else {
            return false;
        }
    }

    static IronThings.Spread countUp(BoryaEntity who, ServerLevel world3) {
        IronThings.Spread r2 = new IronThings.Spread();
        if (!WoodenThings.ironHowWiggle()) {
            return r2;
        }

        r2.ingot = ingotByHim(who);
        r2.raw = rawByHim(who);
        r2.inFurnace = who.stockIron().myInFurnace();
        r2.inChest = who.home().home() == null ? 0 : inChest(who, world3);
        int exists = r2.all2();
        int ingot = r2.ingot;
        boolean grip = true;

        for (Object o : who.ownMine().awaitingPickaxe() ? PICKAXE_ORDER : ORDERLY) {
            int must;
            if (o instanceof WoodenThings.Thing in) {
                if (!needIron(who, in)) {
                    continue;
                }

                must = in.plank2;
                r2.needAll.add(in);
            } else {
                IronThings.ArmorPiece d3 = (IronThings.ArmorPiece)o;
                if (!need(who, d3)) {
                    continue;
                }

                must = d3.iron;
                r2.armorPieceAll.add(d3);
            }

            r2.need += must;
            if (grip && exists >= must) {
                exists -= must;
                r2.onPrepGoals += must;
                boolean now2 = ingot >= must;
                if (!now2 && r2.firstWait == 0) {
                    r2.firstWait = must;
                    r2.ingotUnderHerAcc = ingot;
                }

                ingot = now2 ? ingot - must : 0;
                if (o instanceof WoodenThings.Thing in) {
                    r2.goals2.add(in);
                    if (now2) {
                        r2.now2.add(in);
                    }
                } else {
                    r2.armorPiece.add((IronThings.ArmorPiece)o);
                    if (now2) {
                        r2.armorPieceNow.add((IronThings.ArmorPiece)o);
                    }
                }
            } else {
                grip = false;
            }
        }

        return r2;
    }

    public static boolean goals2(BoryaEntity who, WoodenThings.Thing in) {
        return WoodenThings.ironHowWiggle() && who.level() instanceof ServerLevel world3 ? who.stockIron().spread(who, world3).goals2.contains(in) : false;
    }

    public static boolean now2(BoryaEntity who, ServerLevel world3, WoodenThings.Thing in) {
        return who.stockIron().spread(who, world3).now2.contains(in);
    }

    public static int mask(IronThings.Spread r2) {
        int mask = 0;

        for (WoodenThings.Thing in : r2.needAll) {
            mask |= new WoodenThings.Order(in, WoodenThings.Tier.IRON).bit();
        }

        for (IronThings.ArmorPiece d3 : r2.armorPieceAll) {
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
        if (makes() && who.level() instanceof ServerLevel world3 && !GIVES.isEmpty()) {
            IronThings.Spread r2 = who.stockIron().spread(who, world3);
            int mustRaw = Math.max(0, r2.need - r2.ingot - r2.inFurnace);
            int leftBehind = 0;
            int rawLeftBehind = 0;

            for (Entry<Item, Integer> e : GIVES.entrySet()) {
                if (mustRaw <= 0) {
                    break;
                }

                if (raw(new ItemStack((ItemLike)e.getKey()))) {
                    int n = Math.min(e.getValue(), mustRaw);
                    e.setValue(e.getValue() - n);
                    mustRaw -= n;
                    rawLeftBehind += n;
                    leftBehind += n;
                }
            }

            int rawAll = Math.min(Math.max(0, r2.need - r2.ingot - r2.inFurnace), r2.raw);
            int coalMust = rawLeftBehind <= 0 && rawAll <= 0 ? 0 : cornerOnPrep(Math.max(rawLeftBehind, rawAll));

            for (Entry<Item, Integer> e : GIVES.entrySet()) {
                if (coalMust <= 0) {
                    break;
                }

                if (coal(new ItemStack((ItemLike)e.getKey()))) {
                    int n = Math.min(e.getValue(), coalMust);
                    e.setValue(e.getValue() - n);
                    coalMust -= n;
                    leftBehind += n;
                }
            }

            GIVES.values().removeIf(nx -> nx <= 0);
            return leftBehind;
        } else {
            return 0;
        }
    }

    static boolean takeOutIngot(BoryaEntity who, int howMany) {
        return WoodenThings.takeOut(who, IronThings::ingot, howMany);
    }

    public static ItemStack withDoes(BoryaEntity who, ServerLevel world3, IronThings.ArmorPiece d3) {
        if (ingotByHim(who) < d3.iron) {
            return ItemStack.EMPTY;
        }

        if (d3.plank2 > 0) {
            WoodenThings.inPlank(who, world3, d3.plank2);
            if (!WoodenThings.takeOut(who, WoodenThings::plank, d3.plank2)) {
                return ItemStack.EMPTY;
            }
        }

        return !takeOutIngot(who, d3.iron) ? ItemStack.EMPTY : new ItemStack(d3.thing2);
    }

    public enum ArmorPiece implements WoodenThings.Product {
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

        ArmorPiece(Item thing2, EquipmentSlot place3, int iron, int plank2, String name, String task2) {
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
        public final List<IronThings.ArmorPiece> armorPiece = new ArrayList<>();
        public final List<IronThings.ArmorPiece> armorPieceNow = new ArrayList<>();
        public final EnumSet<WoodenThings.Thing> needAll = EnumSet.noneOf(WoodenThings.Thing.class);
        public final List<IronThings.ArmorPiece> armorPieceAll = new ArrayList<>();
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

        @Override
        public String toString() {
            return "нужно "
                + this.need
                + " ("
                + this.needAll
                + this.armorPieceAll
                + "), слитков "
                + this.ingot
                + ", сырья "
                + this.raw
                + ", в печке "
                + this.inFurnace
                + ", в сундуках "
                + this.inChest
                + "; цель "
                + this.goals2
                + this.armorPiece
                + ", сейчас "
                + this.now2
                + this.armorPieceNow;
        }
    }
}
