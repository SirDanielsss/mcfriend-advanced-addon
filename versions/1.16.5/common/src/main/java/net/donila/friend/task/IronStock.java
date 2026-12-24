/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.task;
import net.minecraft.text.TranslatableText;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.home.HomeMemory;
import net.donila.friend.talk.Lines;
import net.donila.friend.task.MakesThings;
import net.donila.friend.task.WoodenThings;
import net.donila.friend.task.IronThings;
import net.donila.friend.task.WoodStock;
import net.donila.friend.task.Furnace;
import net.minecraft.block.entity.AbstractFurnaceBlockEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemConvertible;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.registry.Registry;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.world.World;

public final class IronStock {
    static final int COUNTS = 20;
    static final int RETURN_WAIT = 200;
    static final long POUTS = 1200L;
    private IronThings.Spread spread = new IronThings.Spread();
    private long spreadIn = -4611686018427387904L;
    private int inWindow;
    private boolean asked2;
    private int askedNeed;
    private boolean askedStone2;
    private BlockPos furnace;
    private boolean street;
    boolean placesFurnace;
    private BlockPos smelter2;
    private int placed;
    private int tookAway;
    private int foreign;
    private Item fuel = Items.AIR;
    private int wasOre = -1;
    private int wasIngot;
    private int wasFuel;
    private Item wasFuel2 = Items.AIR;
    private boolean willSayFurnace;
    private int debt;
    private What debtWhat = What.INGOT;
    private UUID debtWho;
    private Item debtThing = Items.AIR;
    private int fuelTookAway;
    private UUID fuelWho;
    private BlockPos broke;
    private boolean brokeOwn;
    private UUID brokeWho;
    private int withGround;
    private int withGroundFuel;
    private int withGroundWas;
    private long sawTo = Long.MIN_VALUE;

    public IronThings.Spread spread(BoryaEntity who, ServerWorld world3) {
        long now2 = world3.getTime();
        if (now2 - this.spreadIn >= 20L || now2 < this.spreadIn) {
            this.spreadIn = now2;
            this.spread = IronThings.countUp(who, world3);
        }
        return this.spread;
    }

    public void recount() {
        this.spreadIn = -4611686018427387904L;
    }

    public boolean needIron() {
        return this.spread.need > 0;
    }

    public int inWindow() {
        return this.inWindow;
    }

    boolean asked2() {
        return this.asked2 && this.spread.need <= this.askedNeed;
    }

    void asked() {
        this.asked2 = true;
        this.askedNeed = this.spread.need;
    }

    boolean askedStone2() {
        return this.askedStone2;
    }

    void askedStone() {
        this.askedStone2 = true;
    }

    boolean stoneOnPrepFurnace(BoryaEntity who, ServerWorld world3, BoryaEntity.PickedUp p) {
        if (!this.askedStone2 || p == null || p.offFrom() == null || !WoodenThings.stone2(p.what()) || Furnace.inSack(who)) {
            return false;
        }
        if (WoodStock.stoneNotGrip(who, p, who.stockTree().need2())) {
            return false;
        }
        int atOnce = 0;
        for (BoryaEntity.PickedUp d3 : who.picksUp()) {
            if (d3.whenName() != p.whenName() || d3.offFrom() == null || !WoodenThings.stone2(d3.what())) continue;
            atOnce += d3.what().getCount();
        }
        return Math.max(0, WoodenThings.stoneByHim(who) - atOnce) < 8 && this.furnaceDoes(who, world3);
    }

    private boolean furnaceDoes(BoryaEntity who, ServerWorld world3) {
        HomeMemory.Home home = who.home().home();
        if (home == null) {
            return false;
        }
        return MakesThings.smelter3(IronThings.countUp(who, world3)) > 0 && Furnace.choice(who, world3, new BlockPos((double)home.x(), (double)home.lower(), (double)home.z())) == null;
    }

    public BlockPos furnace() {
        return this.furnace;
    }

    void furnace(BlockPos where, boolean onPrepStreet) {
        this.furnace = where == null ? null : where.toImmutable();
        this.street = where != null && onPrepStreet;
    }

    boolean street() {
        return this.furnace != null && this.street;
    }

    public BlockPos smelter2() {
        return this.smelter2;
    }

    public int myInFurnace() {
        return this.smelter2 == null ? 0 : Math.max(0, this.placed - this.tookAway);
    }

    boolean willSayFurnace() {
        return this.willSayFurnace;
    }

    void willSayFurnace(boolean yes) {
        this.willSayFurnace = yes;
    }

    void began2(ServerWorld world3, BlockPos where) {
        this.smelter2 = where.toImmutable();
        this.placed = 0;
        this.tookAway = 0;
        this.foreign = 0;
        this.willSayFurnace = false;
        this.fuelTookAway = 0;
        this.tookOff(world3);
        McFriend.LOGGER.info("Боря: железо — плавлю в печке {}", where.toShortString());
    }

    void placedOre(ServerWorld world3, int howMany) {
        this.placed += howMany;
        this.tookOff(world3);
        this.recount();
    }

    void placedFuel(ServerWorld world3, Item what) {
        this.fuel = what;
        this.tookOff(world3);
    }

    void tookAwayIngot(ServerWorld world3, int howMany) {
        this.tookAway += howMany;
        this.tookOff(world3);
        this.recount();
        if (this.myInFurnace() <= 0 && this.debt <= 0) {
            this.ended();
        }
    }

    void ended() {
        if (this.smelter2 != null) {
            McFriend.LOGGER.info("Боря: железо — плавка в {} кончена (положил {}, забрал {})", new Object[]{this.smelter2.toShortString(), this.placed, this.tookAway});
        }
        this.smelter2 = null;
        this.placed = 0;
        this.tookAway = 0;
        this.foreign = 0;
        this.wasOre = -1;
        this.willSayFurnace = false;
        this.fuelTookAway = 0;
        this.recount();
    }

    private void tookOff(ServerWorld world3) {
        AbstractFurnaceBlockEntity furnace2;
        AbstractFurnaceBlockEntity abstractFurnaceBlockEntity = furnace2 = this.smelter2 == null ? null : Furnace.there(world3, this.smelter2);
        if (furnace2 == null) {
            this.wasOre = -1;
            return;
        }
        this.wasOre = Furnace.ore(furnace2);
        this.wasIngot = Furnace.ingot(furnace2);
        this.wasFuel = furnace2.getStack(1).getCount();
        this.wasFuel2 = furnace2.getStack(1).getItem();
    }

    public int debt() {
        return this.debt;
    }

    What debtWhat() {
        return this.debtWhat;
    }

    PlayerEntity debt2(ServerWorld world3) {
        return this.debtWho == null ? null : world3.getPlayerByUuid(this.debtWho);
    }

    Identifier phraseReturn() {
        return switch (this.debtWhat.ordinal()) {
            default -> throw new IllegalStateException(null, null);
            case 0 -> Lines.FURNACE_RETURN_INGOT;
            case 1 -> Lines.FURNACE_RETURN_ORE;
            case 2 -> Lines.FURNACE_RETURN_FUEL;
        };
    }

    private boolean approachDebt(ItemStack s) {
        if (this.debtWhat == What.FUEL) {
            return s.getItem() == this.debtThing || AbstractFurnaceBlockEntity.canUseAsFuel((ItemStack)s);
        }
        return IronThings.iron(s);
    }

    int fuelTookAway() {
        return this.fuelTookAway;
    }

    void fuelSlippedUnder() {
        this.fuelTookAway = 0;
    }

    void debtBehindFuel() {
        if (this.fuelTookAway <= 0 || this.fuelWho == null) {
            return;
        }
        this.debt = this.fuelTookAway;
        this.debtWhat = What.FUEL;
        this.debtWho = this.fuelWho;
        this.debtThing = this.wasFuel2 != Items.AIR ? this.wasFuel2 : this.fuel;
        this.fuelTookAway = 0;
        McFriend.LOGGER.info("Боря: железо — топить нечем, прошу вернуть топливо: {} шт.", this.debt);
    }

    BlockPos broke() {
        return this.broke;
    }

    PlayerEntity brokeWho(ServerWorld world3) {
        return this.brokeWho == null ? null : world3.getPlayerByUuid(this.brokeWho);
    }

    void brokeForgets() {
        this.broke = null;
        this.withGround = 0;
        this.withGroundFuel = 0;
        this.brokeWho = null;
    }

    private void furnaceBroke(BoryaEntity who, ServerWorld world3) {
        this.broke = this.smelter2;
        this.withGroundWas = IronThings.ingotByHim(who) + IronThings.rawByHim(who);
        this.brokeOwn = this.smelter2.equals(this.furnace);
        this.withGround = this.myInFurnace();
        this.withGroundFuel = Math.max(0, this.wasFuel);
        this.brokeWho = Furnace.whoBroke(world3, this.smelter2);
        if (this.brokeOwn) {
            this.furnace = null;
        }
        McFriend.LOGGER.info("Боря: железо — печки {} больше нет ({}), моего было: железа {}, топлива {}; сломал {}", new Object[]{this.smelter2.toShortString(), this.brokeOwn ? "моя" : "не моя", this.withGround, this.withGroundFuel, this.brokeWho == null ? "не игрок" : "игрок"});
        Item than = this.wasFuel2;
        this.ended();
        this.wasFuel2 = than;
    }

    void underBackWithGround(BoryaEntity who, ServerWorld world3) {
        if (this.broke == null) {
            return;
        }
        List<ItemEntity> lying = world3.getEntitiesByClass(ItemEntity.class, new Box(this.broke).expand(5.0), Entity::isAlive);
        int self = Math.max(0, IronThings.ingotByHim(who) + IronThings.rawByHim(who) - this.withGroundWas);
        int iron = Math.max(0, this.withGround - self);
        int fuel = this.withGroundFuel;
        boolean furnace = false;
        for (ItemEntity e : lying) {
            ItemStack s = e.getStack();
            int take2 = 0;
            if (iron > 0 && IronThings.iron(s)) {
                take2 = Math.min(iron, s.getCount());
            } else if (fuel > 0 && this.wasFuel2 != Items.AIR && s.getItem() == this.wasFuel2) {
                take2 = Math.min(fuel, s.getCount());
            } else if (this.brokeOwn && !furnace && s.getItem() == Items.FURNACE) {
                take2 = 1;
            }
            if (take2 <= 0) continue;
            ItemStack take = s.split(take2);
            ItemStack remainder = who.stow(take.copy());
            int lay = take2 - remainder.getCount();
            if (!remainder.isEmpty()) {
                s.increment(remainder.getCount());
            }
            if (IronThings.iron(take)) {
                iron -= lay;
            } else if (take.getItem() == Items.FURNACE) {
                furnace = lay > 0;
            } else {
                fuel -= lay;
            }
            if (s.isEmpty()) {
                e.remove();
                continue;
            }
            e.setStack(s);
        }
        McFriend.LOGGER.info("Боря: железо — подобрал у сломанной печки: железа {} из {} (сам по дороге {}), топлива {} из {}, печку {}", new Object[]{this.withGround - iron, this.withGround, self, this.withGroundFuel - fuel, this.withGroundFuel, furnace});
        PlayerEntity who2 = this.brokeWho(world3);
        if (iron > 0 && who2 != null && who2.isAlive()) {
            this.debt = iron;
            this.debtWhat = What.ORE;
            this.debtWho = who2.getUuid();
            this.debtThing = Items.IRON_ORE;
            McFriend.LOGGER.info("Боря: железо — {} моего железа с земли подобрал ты: прошу вернуть", iron);
        }
        if (this.brokeOwn && Furnace.inSack(who)) {
            BlockPos whereTo;
            BlockPos blockPos = whereTo = WoodenThings.maySetDown(world3, who, this.broke) ? this.broke : WoodenThings.whereSetDown(world3, who, this.broke);
            if (whereTo != null && Furnace.setDown2(who, world3, whereTo)) {
                this.furnace = whereTo.toImmutable();
                McFriend.LOGGER.info("Боря: железо — поставил свою печку снова {}", whereTo.toShortString());
            }
        }
        this.brokeForgets();
        this.recount();
    }

    void punish(BoryaEntity who, ServerWorld world3, ServerPlayerEntity who2) {
        int n;
        int tookAway = who2 == null ? 0 : Furnace.tookFrom(who2, this.debtWhat, this.debtThing, this.debt);
        int my2 = this.myInFurnace();
        int ingot = my2 + (this.debtWhat == What.FUEL ? 0 : this.debt);
        if (this.smelter2 != null && my2 > 0) {
            Furnace.byTakeMy(world3, this.smelter2, my2);
        }
        McFriend.LOGGER.info("Боря: железо — не вернул: долг {} {}, отнял у тебя {}, беру всё сплавленное: {} слитков", new Object[]{this.debt, this.debtWhat, tookAway, ingot});
        for (int remained = ingot; remained > 0; remained -= n) {
            n = Math.min(remained, 64);
            ItemStack remainder = who.stow(new ItemStack((ItemConvertible)Items.IRON_INGOT, n));
            if (remainder.isEmpty()) continue;
            who.dropStack(remainder);
        }
        this.debt = 0;
        this.debtWho = null;
        this.ended();
        if (who2 != null) {
            who2.sendMessage((Text)new TranslatableText((String)"mcfriend.furnace.jerk"), false);
            long to = world3.getTime() + 1200L;
            who.pouts((PlayerEntity)who2, to);
            who.hurtBehindFurnace(to);
        }
    }

    public boolean asked3(BoryaEntity who, ItemStack s) {
        if (this.debt > 0 && this.approachDebt(s)) {
            return true;
        }
        return IronThings.makes() && IronThings.iron(s) && this.spread.need > this.spread.ingot + this.spread.raw + this.spread.inFurnace;
    }

    private void pickedUp(BoryaEntity who, ServerWorld world3, List<BoryaEntity.PickedUp> newOne) {
        int far2 = 0;
        PlayerEntity who2 = null;
        BoryaEntity.PickedUp stone2 = null;
        for (BoryaEntity.PickedUp p : newOne) {
            ItemStack what = p.what();
            if (p.offFrom() == null) continue;
            if (this.debt > 0 && this.debtWho != null && this.debtWho.equals(p.offFrom().getUuid()) && this.approachDebt(what)) {
                int n = Math.min(this.debt, what.getCount());
                this.debt -= n;
                this.recount();
                McFriend.LOGGER.info("Боря: железо — ты вернул броском {} {}, долг теперь {}", new Object[]{n, what.getItem(), this.debt});
                continue;
            }
            if (IronThings.makes() && IronThings.iron(what)) {
                far2 += what.getCount();
                who2 = p.offFrom();
                continue;
            }
            if (!WoodenThings.stone2(what)) continue;
            stone2 = p;
        }
        if (stone2 != null && this.stoneOnPrepFurnace(who, world3, stone2)) {
            boolean FEW = WoodenThings.stoneByHim(who) < 8;
            who.answer2(FEW ? Lines.FURNACE_STONE_FEW : Lines.FURNACE_STONE_THANKS, stone2.offFrom());
            McFriend.LOGGER.info("Боря: железо — ты дал булыжника на печку, у него теперь {} из {}, он просил: {}", new Object[]{WoodenThings.stoneByHim(who), 8, FEW ? "спасибо, но мало" : "спасибо"});
        }
        if (far2 <= 0) {
            return;
        }
        IronThings.Spread r2 = IronThings.countUp(who, world3);
        int was = Math.max(0, r2.all2() - far2);
        if (was < r2.need) {
            who.answer2(this.asked2 ? Lines.IRON_THANKS : Lines.IRON_WITHOUT_REQUEST_WORD, who2);
        }
        this.recount();
        McFriend.LOGGER.info("Боря: железо — ты дал железа {}, было {}, нужно {}, {}", new Object[]{far2, was, r2.need, this.asked2 ? "он просил" : "он не просил"});
    }

    public void tick(BoryaEntity who) {
        World world = who.getEntityWorld();
        if (!(world instanceof ServerWorld)) {
            return;
        }
        ServerWorld world3 = (ServerWorld)world;
        BoryaEntity.PickedUp last = who.pickedUp();
        if (last != null && last.whenName() > this.sawTo) {
            ArrayList<BoryaEntity.PickedUp> newOne = new ArrayList<BoryaEntity.PickedUp>();
            for (BoryaEntity.PickedUp p : who.picksUp()) {
                if (p.whenName() <= this.sawTo) continue;
                newOne.add(p);
            }
            this.sawTo = last.whenName();
            this.pickedUp(who, world3, newOne);
        }
        if (who.age % 20 == 0) {
            IronThings.Spread r2 = this.spread(who, world3);
            this.inWindow = IronThings.mask(r2);
            if (r2.notGrip() <= 0) {
                this.asked2 = false;
            }
            if (WoodenThings.stoneByHim(who) >= 8 || Furnace.inSack(who)) {
                this.askedStone2 = false;
            }
        }
        this.track(who, world3);
    }

    void check(BoryaEntity who, ServerWorld world3) {
        this.track(who, world3);
    }

    private void track(BoryaEntity who, ServerWorld world3) {
        int went;
        if (this.smelter2 == null || !world3.canSetBlock(this.smelter2)) {
            return;
        }
        AbstractFurnaceBlockEntity furnace2 = Furnace.there(world3, this.smelter2);
        if (furnace2 == null) {
            this.furnaceBroke(who, world3);
            return;
        }
        if (this.wasOre < 0) {
            this.tookOff(world3);
            return;
        }
        int ore = Furnace.ore(furnace2);
        int ingot = Furnace.ingot(furnace2);
        ItemStack inFirebox = furnace2.getStack(1);
        int delta = ore + ingot - this.wasOre - this.wasIngot;
        if (delta > 0) {
            int returned = this.debt > 0 && this.debtWhat != What.FUEL ? Math.min(this.debt, delta) : 0;
            this.debt -= returned;
            this.placed += returned;
            this.foreign += delta - returned;
            this.recount();
            McFriend.LOGGER.info("Боря: железо — в мою печку подложили {}: вернул долг {}, твоего теперь {}", new Object[]{delta, returned, this.foreign});
        } else if (delta < 0) {
            went = -delta;
            int your = Math.min(this.foreign, went);
            this.foreign -= your;
            if ((went -= your) > 0) {
                ServerPlayerEntity who2 = Furnace.whoFurnace(world3, this.smelter2);
                went = Math.min(went, this.myInFurnace());
                this.placed -= went;
                if (who2 != null && went > 0) {
                    boolean INGOT = ingot < this.wasIngot;
                    this.debt = (this.debtWhat == What.FUEL ? 0 : this.debt) + went;
                    this.debtWhat = INGOT ? What.INGOT : What.ORE;
                    this.debtWho = who2.getUuid();
                    this.debtThing = INGOT ? Items.IRON_INGOT : Items.IRON_ORE;
                    McFriend.LOGGER.info("Боря: железо — ты забрал из моей печки {} {}, долг {}", new Object[]{went, this.debtWhat, this.debt});
                } else {
                    McFriend.LOGGER.info("Боря: железо — из моей печки пропало {} железа, рядом никого", went);
                }
                this.recount();
            }
        }
        if (inFirebox.getCount() < this.wasFuel) {
            ServerPlayerEntity who2;
            went = this.wasFuel - inFirebox.getCount();
            int full = AbstractFurnaceBlockEntity.createFuelTimeMap().getOrDefault(this.wasFuel2, 0);
            int burns = Furnace.burns(world3, furnace2);
            if (full > 0 && burns >= full - 2) {
                --went;
            }
            ServerPlayerEntity serverPlayerEntity = who2 = went > 0 ? Furnace.whoFurnace(world3, this.smelter2) : null;
            if (who2 != null) {
                this.fuelTookAway += went;
                this.fuelWho = who2.getUuid();
                McFriend.LOGGER.info("Боря: железо — ты забрал из моей печки топливо: {} шт.", went);
            }
        } else if (inFirebox.getCount() > this.wasFuel && this.debt > 0 && this.debtWhat == What.FUEL) {
            this.debt = Math.max(0, this.debt - (inFirebox.getCount() - this.wasFuel));
            McFriend.LOGGER.info("Боря: железо — топливо вернули в печку, долг {}", this.debt);
        }
        this.wasOre = ore;
        this.wasIngot = ingot;
        this.wasFuel = inFirebox.getCount();
        if (!inFirebox.isEmpty()) {
            this.wasFuel2 = inFirebox.getItem();
        }
    }

    public void reset() {
        this.ended();
        this.furnace = null;
        this.street = false;
        this.asked2 = false;
        this.askedNeed = 0;
        this.askedStone2 = false;
        this.debt = 0;
        this.debtWho = null;
        this.fuelTookAway = 0;
        this.fuelWho = null;
        this.brokeForgets();
        this.placesFurnace = false;
        this.recount();
    }

    public void assignedFurnace(BlockPos where) {
        this.furnace(where, false);
    }

    public void saved(NbtCompound t) {
        t.putBoolean("ЖелезоПросил", this.asked2);
        t.putInt("ЖелезоПросилНужно", this.askedNeed);
        t.putBoolean("ЖелезоПросилКамень", this.askedStone2);
        if (this.furnace != null) {
            t.putLong("ЖелезоПечка", this.furnace.asLong());
            t.putBoolean("ЖелезоПечкаНаУлице", this.street);
        }
        if (this.smelter2 != null) {
            t.putLong("ЖелезоПлавит", this.smelter2.asLong());
            t.putInt("ЖелезоПоложил", this.placed);
            t.putInt("ЖелезоЗабрал", this.tookAway);
            t.putInt("ЖелезоЧужого", this.foreign);
            t.putBoolean("ЖелезоСказалУПечки", this.willSayFurnace);
        }
        if (this.debt > 0 && this.debtWho != null) {
            t.putInt("ЖелезоДолг", this.debt);
            t.putInt("ЖелезоДолгЧто", this.debtWhat.ordinal());
            t.putUuid("ЖелезоДолгКто", this.debtWho);
            t.putString("ЖелезоДолгВещь", Registry.ITEM.getId(this.debtThing).toString());
        }
        if (this.broke != null) {
            t.putLong("ЖелезоСломана", this.broke.asLong());
            t.putBoolean("ЖелезоСломанаСвоя", this.brokeOwn);
            t.putInt("ЖелезоСЗемли", this.withGround);
            t.putInt("ЖелезоСЗемлиТоплива", this.withGroundFuel);
            t.putString("ЖелезоТопливо", Registry.ITEM.getId(this.wasFuel2).toString());
            if (this.brokeWho != null) {
                t.putUuid("ЖелезоСломалКто", this.brokeWho);
            }
        }
    }

    public void readIt(NbtCompound t) {
        this.asked2 = t.getBoolean("ЖелезоПросил");
        this.askedNeed = t.getInt("ЖелезоПросилНужно");
        this.askedStone2 = t.getBoolean("ЖелезоПросилКамень");
        this.furnace = t.contains("ЖелезоПечка") ? BlockPos.fromLong((long)t.getLong("ЖелезоПечка")) : null;
        this.street = t.getBoolean("ЖелезоПечкаНаУлице");
        this.smelter2 = t.contains("ЖелезоПлавит") ? BlockPos.fromLong((long)t.getLong("ЖелезоПлавит")) : null;
        this.placed = t.getInt("ЖелезоПоложил");
        this.tookAway = t.getInt("ЖелезоЗабрал");
        this.foreign = t.getInt("ЖелезоЧужого");
        this.willSayFurnace = t.getBoolean("ЖелезоСказалУПечки");
        this.wasOre = -1;
        this.debt = t.containsUuid("ЖелезоДолгКто") ? t.getInt("ЖелезоДолг") : 0;
        this.debtWhat = What.values()[Math.floorMod(t.getInt("ЖелезоДолгЧто"), What.values().length)];
        this.debtWho = t.containsUuid("ЖелезоДолгКто") ? t.getUuid("ЖелезоДолгКто") : null;
        this.debtThing = IronStock.thing2(t.getString("ЖелезоДолгВещь"));
        this.broke = t.contains("ЖелезоСломана") ? BlockPos.fromLong((long)t.getLong("ЖелезоСломана")) : null;
        this.brokeOwn = t.getBoolean("ЖелезоСломанаСвоя");
        this.withGround = t.getInt("ЖелезоСЗемли");
        this.withGroundFuel = t.getInt("ЖелезоСЗемлиТоплива");
        this.wasFuel2 = IronStock.thing2(t.getString("ЖелезоТопливо"));
        this.brokeWho = t.containsUuid("ЖелезоСломалКто") ? t.getUuid("ЖелезоСломалКто") : null;
        this.recount();
    }

    private static Item thing2(String name) {
        Identifier id = name.isEmpty() ? null : Identifier.tryParse((String)name);
        return id == null ? Items.AIR : (Item)Registry.ITEM.get(id);
    }

    public static enum What {
        INGOT,
        ORE,
        FUEL;

    }
}

