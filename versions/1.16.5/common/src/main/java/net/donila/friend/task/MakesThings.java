/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.task;
import net.donila.friend.platform.Platform;
import net.minecraft.text.TranslatableText;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import net.donila.friend.McFriend;
import net.donila.friend.box.Box;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.entity.BoryaSack;
import net.donila.friend.home.BoryaBed;
import net.donila.friend.home.HomeMemory;
import net.donila.friend.talk.Lines;
import net.donila.friend.talk.Remark;
import net.donila.friend.task.Gaze;
import net.donila.friend.task.HomeIdle;
import net.donila.friend.task.NothingToDo;
import net.donila.friend.task.Sleep;
import net.donila.friend.task.Task;
import net.donila.friend.task.Wood;
import net.donila.friend.task.CraftingTableShow;
import net.donila.friend.task.WoodenThings;
import net.donila.friend.task.IronThings;
import net.donila.friend.task.BlockStock;
import net.donila.friend.task.WoodStock;
import net.donila.friend.task.IronStock;
import net.donila.friend.task.Pickaxe;
import net.donila.friend.task.Crafts;
import net.donila.friend.task.Workshop;
import net.donila.friend.task.Furnace;
import net.donila.friend.task.Smeltery;
import net.donila.friend.task.AtEntrance;
import net.donila.friend.wood.Request;
import net.minecraft.block.Blocks;
import net.minecraft.block.ChestBlock;
import net.minecraft.block.entity.AbstractFurnaceBlockEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.inventory.Inventory;
import net.minecraft.item.ItemConvertible;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.donila.friend.net.CustomPayload;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.Identifier;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.Vec3i;
import net.minecraft.world.World;

public final class MakesThings
implements Task,
Crafts {
    static final int RANK = 1;
    static final int LOOK_EVERY = 40;
    static final int BY_CHEST = 10;
    static final int WILL_REACH = 1200;
    static final int WAIT_ANSWER = 1200;
    static final double TOWARD_YOU_DAT = 3.5;
    private Step decision;
    private Step step2;
    private boolean ended;
    private BlockPos chest;
    private WoodenThings.Thing thing2;
    private WoodenThings.Tier tier;
    private BlockPos craftingTable;
    private boolean temporary;
    private final List<WoodenThings.Order> does = new ArrayList<WoodenThings.Order>();
    private int stoneMust;
    private Workshop workshop;
    private final List<IronThings.ArmorPiece> armorPiece = new ArrayList<IronThings.ArmorPiece>();
    private Smeltery smelter;
    private BlockPos furnace;
    private int ironMust;
    private boolean placesFurnace;
    private boolean askedReturn;
    private boolean willSayBroke;
    private Places places;
    private BlockPos whereTo;
    private boolean byYouDat;
    private long waitTo;
    private PlayerEntity you;
    private int trip = -1;
    private BlockPos sentOff;
    private long goNotEarly;
    private int notLeftPlace;
    private long stepWith;
    private boolean byChest;
    private BlockPos opens;
    private long pauseTo;
    private boolean movedOver;
    private Vec3d youStands;
    static final double YOU_SHIFT = 3.0;

    @Override
    public String name() {
        if (this.step2 == null) {
            return "делает себе вещи";
        }
        return switch (this.step2.ordinal()) {
            default -> throw new IllegalStateException(null, null);
            case 0 -> "берёт инструмент из сундука";
            case 1 -> "берёт дерево из сундука";
            case 2 -> "ставит верстак";
            case 3 -> {
                if (this.workshop != null && this.workshop.now2() != null) {
                    yield this.workshop.now2().task2();
                }
                yield "делает себе вещи";
            }
            case 4 -> "кладёт дерево в сундук";
            case 5 -> "идёт за деревом";
            case 6 -> "просит дерево";
            case 7 -> "забирает свой верстак";
            case 8 -> "берёт булыжник из сундука";
            case 9 -> "просит булыжник";
            case 10 -> "делает себе вещи";
            case 11 -> "идёт за камнем";
            case 12 -> "берёт железо из сундука";
            case 13 -> "берёт топливо из сундука";
            case 14 -> "просит железо";
            case 15 -> "ставит печку";
            case 16 -> "плавит железо";
            case 17 -> "просит вернуть";
            case 18 -> "подбирает своё у печки";
            case 19 -> "забирает свою печку";
            case 20 -> "просит булыжник";
        };
    }

    @Override
    public ItemStack master() {
        return this.step2 == Step.MAKES && this.workshop != null ? this.workshop.master() : ItemStack.EMPTY;
    }

    /*
     * Enabled force condition propagation
     * Lifted jumps to return sites
     */
    static boolean makesNearbyWithYou(BoryaEntity who) {
        Task task = who.tasks().current();
        if (!(task instanceof MakesThings)) return false;
        MakesThings d3 = (MakesThings)task;
        if (d3.youStands == null) return false;
        return true;
    }

    static boolean youLeave(BoryaEntity who) {
        MakesThings d3;
        block3: {
            block2: {
                Task task = who.tasks().current();
                if (!(task instanceof MakesThings)) break block2;
                d3 = (MakesThings)task;
                if (d3.youStands != null) break block3;
            }
            return false;
        }
        PlayerEntity you = WoodenThings.youNearby(who);
        return you == null || you.getPos().distanceTo(d3.youStands) > 3.0;
    }

    @Override
    public String doing() {
        return (this.step2 == null ? "" : this.step2.name().toLowerCase()) + (String)(this.does.isEmpty() ? "" : " " + String.valueOf(this.does)) + (String)(this.armorPiece.isEmpty() ? "" : " " + String.valueOf(this.armorPiece)) + (String)(this.places == null ? "" : ", верстак: " + this.places.name().toLowerCase());
    }

    @Override
    public int rank() {
        return 1;
    }

    @Override
    public boolean claims(BoryaEntity who) {
        ServerWorld world3;
        block6: {
            block5: {
                World world = who.getEntityWorld();
                if (!(world instanceof ServerWorld)) break block5;
                world3 = (ServerWorld)world;
                if (WoodenThings.mines2() && !who.ordered() && !who.isSleeping() && !who.isTouchingWater() && !who.inFaint() && (!who.angry() || who.angryBehindFurnace()) && who.firewood() == null) break block6;
            }
            return false;
        }
        Task now2 = who.tasks().current();
        if (!(now2 == null || now2 instanceof NothingToDo || now2 instanceof HomeIdle || now2 instanceof AtEntrance)) {
            return false;
        }
        if (who.age % 40 != 0) {
            return false;
        }
        this.decision = this.decision2(who, world3);
        return this.decision != null;
    }

    private Step decision2(BoryaEntity who, ServerWorld world3) {
        BoryaSack sack;
        BlockPos withStone;
        BlockPos p2;
        Iterator<WoodenThings.Order> iron2;
        BlockPos street;
        WoodStock z2 = who.stockTree();
        HomeMemory.Home home = who.home().home();
        List<WoodenThings.Order> need2 = WoodenThings.need2(who);
        this.does.clear();
        this.chest = null;
        this.thing2 = null;
        this.tier = null;
        this.craftingTable = null;
        this.stoneMust = 0;
        this.armorPiece.clear();
        this.furnace = null;
        this.ironMust = 0;
        IronThings.Spread jr = null;
        if (IronThings.makes()) {
            who.stockIron().recount();
            jr = who.stockIron().spread(who, world3);
            Step urgent = this.ironUrgent(who, world3);
            if (urgent != null) {
                return urgent;
            }
        }
        if ((street = z2.streetCraftingTable()) != null) {
            if (!world3.canSetBlock(street) || !world3.getBlockState(street).isOf(Blocks.CRAFTING_TABLE)) {
                z2.streetCraftingTable(null);
            } else if ((home == null || MakesThings.craftingTableHome(who, world3, home, street)) && street.getSquaredDistance((Vec3i)who.getBlockPos()) <= 1024.0) {
                this.craftingTable = street;
                return Step.STREET2;
            }
        }
        if (home == null && WoodenThings.youNearby(who) == null) {
            return null;
        }
        WoodenThings.Tree inSack = WoodenThings.inSack(who);
        if (need2.isEmpty()) {
            Step step2 = jr == null ? null : this.iron(who, world3, jr, home);
            if (step2 != null) {
                return step2;
            }
            if (jr != null && !jr.armorPieceNow.isEmpty()) {
                this.armorPiece.addAll(jr.armorPieceNow);
                return this.tree(who, world3, z2, home, inSack);
            }
            if (!WoodenThings.setFull(who)) {
                return inSack.inPlank() >= WoodenThings.plankOnPrepSet(who) ? Step.SET : this.tree(who, world3, z2, home, inSack);
            }
            if (home != null && who.stockBlock().byOwnHome(who) && MakesThings.excessTree(who) > 0) {
                this.chest = WoodenThings.chestWhereTo(who, world3, WoodenThings::tree);
                return this.chest != null ? Step.EXCESS : null;
            }
            return jr == null ? null : this.ironThen(who, world3, jr, home);
        }
        if (home != null) {
            Iterator<WoodenThings.Order> iterator = need2.iterator();
            while (iterator.hasNext()) {
                WoodenThings.Order z1 = iterator.next();
                WoodenThings.Thing in = z1.thing2();
                List<ItemStack> my = WoodenThings.my(who, in);
                for (BlockPos boxNPos : WoodenThings.chestHome(who, world3)) {
                    Inventory boxN = Box.at((World)world3, boxNPos);
                    if (boxN == null || WoodenThings.readyIn(boxN, in, my, z1.tier()).isEmpty()) continue;
                    this.chest = boxNPos;
                    this.thing2 = in;
                    this.tier = z1.tier();
                    return Step.READY;
                }
            }
        }
        Step step22 = jr == null ? null : this.iron(who, world3, jr, home);
        if (step22 != null) {
            return step22;
        }
        int stoneByHim = WoodenThings.stoneByHim(who);
        int stone2OnPrepAll = WoodenThings.stoneOnPrep(WoodenThings.stone(need2));
        if (home != null && stone2OnPrepAll > stoneByHim && (withStone = WoodenThings.chestWith(who, world3, WoodenThings::stone2)) != null && (who.bag()) instanceof BoryaSack && (sack = (BoryaSack)who.bag()).canInsert(new ItemStack((ItemConvertible)Items.COBBLESTONE))) {
            this.chest = withStone;
            this.stoneMust = stone2OnPrepAll - stoneByHim;
            return Step.STONE;
        }
        List<WoodenThings.Order> waitMore = WoodenThings.waitStone(need2, stoneByHim);
        if (!waitMore.isEmpty() && home != null && z2.ladder() != null && who.getBlockPos().getSquaredDistance((Vec3i)z2.ladder()) < 256.0 && Pickaxe.tierPickaxe() >= 1 && who.existsPickaxe() && BlockStock.day(world3) && !Sleep.youLayDown(world3, who) && who.meters().value("энергия") >= 5.0) {
            this.stoneMust = WoodenThings.stoneOnPrep(waitMore);
            return Step.DIG_STONE;
        }
        this.does.addAll(WoodenThings.madeFrom(who, world3, need2, stoneByHim));
        if (jr != null) {
            this.armorPiece.addAll(jr.armorPieceNow);
        }
        if (!this.empty()) {
            return this.tree(who, world3, z2, home, inSack);
        }
        List<WoodenThings.Order> wait = WoodenThings.waitStone(need2, stoneByHim);
        if (!wait.isEmpty()) {
            boolean self = WoodenThings.willGetSelf(who, world3, WoodenThings.Tier.STONE);
            if (!self && !z2.stoneAsked() && WoodenThings.youNearby(who) != null) {
                return Step.STONE_GIVE;
            }
            if (home != null && self && who.existsPickaxe() && BlockStock.day(world3) && !Wood.rain(world3, who) && !Sleep.youLayDown(world3, who) && who.meters().value("энергия") >= 5.0) {
                this.stoneMust = WoodenThings.stoneOnPrep(wait);
                return Step.DIG_STONE;
            }
            if (!WoodenThings.setFull(who)) {
                return inSack.inPlank() >= WoodenThings.plankOnPrepSet(who) ? Step.SET : this.tree(who, world3, z2, home, inSack);
            }
            return jr == null ? null : this.ironThen(who, world3, jr, home);
        }
        return jr == null ? null : this.ironThen(who, world3, jr, home);
    }

    private Step tree(BoryaEntity who, ServerWorld world3, WoodStock z2, HomeMemory.Home home, WoodenThings.Tree inSack) {
        BlockPos nearby = MakesThings.craftingTableHome(who, world3, home);
        boolean craftingTableExists = nearby != null || WoodenThings.craftingTableInSack(who);
        WoodenThings.Tree all2 = home == null ? inSack : inSack.plus(WoodenThings.inChest(who, world3));
        int SET = this.empty() ? WoodenThings.plankOnPrepSet(who) : 0;
        int must = WoodenThings.plankOnPrep(this.does, !craftingTableExists && !this.empty(), all2.stick()) + SET + this.plankWithTop();
        if (all2.inPlank() >= must) {
            if (inSack.inPlank() < WoodenThings.plankOnPrep(this.does, !craftingTableExists && !this.empty(), inSack.stick()) + SET + this.plankWithTop()) {
                this.chest = WoodenThings.chestWith(who, world3, WoodenThings::tree);
                return this.chest != null ? Step.TREE : null;
            }
            if (this.empty()) {
                return Step.SET;
            }
            if (nearby != null) {
                this.craftingTable = nearby;
                return Step.MAKES;
            }
            return Step.CRAFTING_TABLE;
        }
        if (z2.treeNo(world3)) {
            return !z2.askedTree2() && WoodenThings.youNearby(who) != null ? Step.ASKED : null;
        }
        if (!BlockStock.day(world3) || Wood.rain(world3, who) || Sleep.youLayDown(world3, who) || who.meters().value("энергия") < 5.0) {
            return null;
        }
        if (home == null && WoodenThings.youNearby(who) == null) {
            return null;
        }
        return Step.TRIP;
    }

    private static BlockPos craftingTableHome(BoryaEntity who, ServerWorld world3, HomeMemory.Home home) {
        return WoodenThings.craftingTableNearby(world3, home == null ? who.getBlockPos() : new BlockPos((double)home.x(), (double)home.lower(), (double)home.z()));
    }

    private static int excessTree(BoryaEntity who) {
        WoodenThings.Tree d3 = WoodenThings.inSack(who);
        int hold2 = WoodenThings.setWithPlanks() ? Math.min(d3.plank2(), 3) : 0;
        return Math.max(0, d3.inPlank() - hold2);
    }

    private static boolean craftingTableHome(BoryaEntity who, ServerWorld world3, HomeMemory.Home home, BlockPos except) {
        BlockPos center = new BlockPos((double)home.x(), (double)home.lower(), (double)home.z());
        BlockPos in = WoodenThings.craftingTableNearby(world3, center);
        return in != null && !in.equals(except) && BoryaBed.inHome(home, in);
    }

    @Override
    public void begin(BoryaEntity who) {
        this.step2 = this.decision;
        this.decision = null;
        this.ended = false;
        this.workshop = null;
        this.temporary = false;
        this.places = this.step2 == Step.CRAFTING_TABLE || this.step2 == Step.FURNACE ? Places.WITH_DOES : null;
        who.stockIron().placesFurnace = this.placesFurnace = this.step2 == Step.FURNACE;
        this.smelter = this.step2 == Step.SMELTER && this.furnace != null ? new Smeltery(this.furnace) : null;
        this.askedReturn = false;
        this.willSayBroke = false;
        this.whereTo = null;
        this.byYouDat = false;
        this.you = null;
        this.trip = -1;
        this.sentOff = null;
        this.notLeftPlace = 0;
        this.stepWith = who.getEntityWorld().getTime();
        this.byChest = false;
        this.opens = null;
        this.movedOver = false;
        this.pauseTo = 0L;
        PlayerEntity youThere = who.home().home() == null ? WoodenThings.youNearby(who) : null;
        this.youStands = youThere == null ? null : youThere.getPos();
        McFriend.LOGGER.info("Боря: добыча — {} {}{}{}", new Object[]{this.step2, this.does, this.armorPiece.isEmpty() ? "" : " " + String.valueOf(this.armorPiece), this.step2 == Step.STONE ? " (камня взять " + this.stoneMust + ")" : ""});
        if (this.step2 == Step.MAKES && this.craftingTable != null) {
            this.workshop = new Workshop(this.craftingTable, this.queue());
        }
    }

    @Override
    public boolean done(BoryaEntity who) {
        return this.ended;
    }

    @Override
    public void end(BoryaEntity who) {
        ServerWorld world3;
        World world;
        World world2;
        if (this.workshop != null) {
            this.workshop.throwName2(who);
        }
        if (this.smelter != null) {
            this.smelter.throwName2(who);
            this.smelter = null;
        }
        who.stockIron().placesFurnace = false;
        if (this.opens != null && (world2 = who.getEntityWorld()) instanceof ServerWorld) {
            ServerWorld world22 = (ServerWorld)world2;
            Box.close((World)world22, this.opens);
            this.opens = null;
        }
        if (this.trip >= 0 && who.trip() == this.trip) {
            who.stop();
        }
        this.trip = -1;
        who.swimming(false);
        WoodStock z2 = who.stockTree();
        if (z2.waitAnswer() || this.places == Places.WAIT_SHOW) {
            z2.question = "";
            z2.answer = "";
            z2.showEnded();
            if (this.places == Places.WAIT_SHOW) {
                this.show(this.you, false);
            }
        }
        if (this.temporary && this.craftingTable != null && (world = who.getEntityWorld()) instanceof ServerWorld && (world3 = (ServerWorld)world).getBlockState(this.craftingTable).isOf(Blocks.CRAFTING_TABLE)) {
            if (this.craftingTable.getSquaredDistance(who.getBlockPos()) <= 25.0) {
                WoodenThings.tookAwayCraftingTable(who, world3, this.craftingTable);
            } else {
                z2.streetCraftingTable(this.craftingTable);
            }
        }
        this.temporary = false;
        this.workshop = null;
        this.step2 = null;
        this.youStands = null;
    }

    @Override
    public void tick(BoryaEntity who) {
        ServerWorld world3;
        block22: {
            block21: {
                World world = who.getEntityWorld();
                if (!(world instanceof ServerWorld)) break block21;
                world3 = (ServerWorld)world;
                if (this.step2 != null) break block22;
            }
            this.ended = true;
            return;
        }
        long now2 = world3.getTime();
        if (who.answer3()) {
            return;
        }
        switch (this.step2.ordinal()) {
            case 0: 
            case 1: 
            case 4: 
            case 8: 
            case 12: 
            case 13: {
                this.byChest(who, world3, now2);
                break;
            }
            case 2: 
            case 15: {
                this.craftingTable(who, world3, now2);
                break;
            }
            case 16: {
                this.smelter2(who, world3);
                break;
            }
            case 14: {
                this.asked(who, world3, now2, Lines.IRON_GIVE, who.stockIron()::asked, "железо");
                break;
            }
            case 20: {
                this.asked(who, world3, now2, Lines.FURNACE_STONE_GIVE, who.stockIron()::askedStone, "булыжник на печку");
                break;
            }
            case 17: {
                this.returnName(who, world3, now2);
                break;
            }
            case 18: {
                this.underBack(who, world3, now2);
                break;
            }
            case 19: {
                this.streetFurnace(who, world3, now2);
                break;
            }
            case 3: {
                this.makes(who, world3);
                break;
            }
            case 5: {
                this.trip(who, world3);
                break;
            }
            case 6: {
                this.asked3(who, world3, now2);
                break;
            }
            case 7: {
                this.street(who, world3, now2);
                break;
            }
            case 9: {
                this.askedStone(who, world3, now2);
                break;
            }
            case 11: {
                who.stockTree().digStone(this.stoneMust);
                McFriend.LOGGER.info("Боря: добыча — камня не хватает на {}: иду копать себе {} камня", WoodenThings.waitStone(WoodenThings.need2(who), WoodenThings.stoneByHim(who)), this.stoneMust);
                this.ended = true;
                break;
            }
            case 10: {
                boolean full = WoodenThings.withTakeSet(who, world3);
                McFriend.LOGGER.info("Боря: добыча — набор с собой {}: верстак {}, палок {}, досок {}", new Object[]{full ? "собран" : "собран не весь", WoodenThings.craftingTableInSack(who), Box.count(who.bag(), WoodenThings::stick), Box.count(who.bag(), WoodenThings::plank)});
                this.ended = true;
            }
        }
    }

    private void byChest(BoryaEntity who, ServerWorld world3, long now2) {
        if (this.chest == null || !(world3.getBlockState(this.chest).getBlock() instanceof ChestBlock)) {
            this.ended = true;
            return;
        }
        if (!this.byChest) {
            if (!this.alongWillReach(who, world3, this.chest, 1.8)) {
                if (now2 - this.stepWith > 1200L || this.notLeftPlace >= 3) {
                    McFriend.LOGGER.info("Боря: добыча — до сундука {} не дошёл", this.chest.toShortString());
                    this.ended = true;
                }
                return;
            }
            who.stop();
            this.trip = -1;
            Box.open((World)world3, this.chest);
            this.opens = this.chest;
            Gaze.eye3(who, Vec3d.ofCenter((Vec3i)this.chest));
            this.byChest = true;
            this.pauseTo = now2 + 10L;
            return;
        }
        Gaze.eye3(who, Vec3d.ofCenter((Vec3i)this.chest));
        if (now2 < this.pauseTo) {
            return;
        }
        if (!this.movedOver) {
            Inventory boxN = Box.at((World)world3, this.chest);
            if (boxN != null) {
                switch (this.step2.ordinal()) {
                    case 0: {
                        this.takeReady(who, boxN);
                        break;
                    }
                    case 1: {
                        this.takeTree(who, boxN);
                        break;
                    }
                    case 4: {
                        this.placedTree(who, boxN);
                        break;
                    }
                    case 8: {
                        this.takeStone(who, boxN);
                        break;
                    }
                    case 12: {
                        this.takeIron(who, boxN);
                        break;
                    }
                    case 13: {
                        this.takeFuel(who, boxN);
                        break;
                    }
                }
                boxN.markDirty();
            }
            who.swingHand(Hand.MAIN_HAND);
            this.movedOver = true;
            this.pauseTo = now2 + 10L;
            return;
        }
        Box.close((World)world3, this.chest);
        this.opens = null;
        this.ended = true;
    }

    private void takeReady(BoryaEntity who, Inventory boxN) {
        ItemStack ready = WoodenThings.readyIn(boxN, this.thing2, WoodenThings.my(who, this.thing2), this.tier);
        if (ready.isEmpty()) {
            return;
        }
        ItemStack take = ready.split(1);
        ItemStack remainder = who.stow(take);
        if (!remainder.isEmpty()) {
            ready.increment(remainder.getCount());
            return;
        }
        McFriend.LOGGER.info("Боря: добыча — взял из сундука {}", take.getItem());
    }

    private void takeTree(BoryaEntity who, Inventory boxN) {
        boolean craftingTableExists = MakesThings.craftingTableHome(who, (ServerWorld)who.getEntityWorld(), who.home().home()) != null || WoodenThings.craftingTableInSack(who);
        int take = 0;
        while (WoodenThings.inSack(who).inPlank() < WoodenThings.plankOnPrep(this.does, !craftingTableExists && !this.empty(), WoodenThings.inSack(who).stick()) + (this.empty() ? WoodenThings.plankOnPrepSet(who) : 0) + this.plankWithTop()) {
            int was = take;
            for (int i = 0; i < boxN.size(); ++i) {
                ItemStack s = boxN.getStack(i);
                if (!WoodenThings.tree(s)) continue;
                ItemStack one = s.split(1);
                ItemStack remainder = who.stow(one);
                if (!remainder.isEmpty()) {
                    s.increment(remainder.getCount());
                    continue;
                }
                ++take;
                break;
            }
            if (take != was) continue;
            break;
        }
        McFriend.LOGGER.info("Боря: добыча — взял из сундука дерева {} шт., в мешке {}", take, WoodenThings.inSack(who));
    }

    private void placedTree(BoryaEntity who, Inventory boxN) {
        int stickLeftBehind = WoodenThings.setNeed() ? 2 : 0;
        int plankLeftBehind = WoodenThings.setWithPlanks() ? 3 : 0;
        int howMany = Box.move(who.bag(), boxN, WoodenThings::log, Integer.MAX_VALUE);
        howMany += Box.move(who.bag(), boxN, WoodenThings::plank, Math.max(0, Box.count(who.bag(), WoodenThings::plank) - plankLeftBehind));
        McFriend.LOGGER.info("Боря: добыча — положил в сундук дерева {} шт.", (howMany += Box.move(who.bag(), boxN, WoodenThings::stick, Math.max(0, Box.count(who.bag(), WoodenThings::stick) - stickLeftBehind))));
    }

    private void takeStone(BoryaEntity who, Inventory boxN) {
        int take = 0;
        for (int i = 0; i < boxN.size() && take < this.stoneMust; ++i) {
            ItemStack s = boxN.getStack(i);
            if (!WoodenThings.stone2(s)) continue;
            int n = Math.min(s.getCount(), this.stoneMust - take);
            ItemStack remainder = who.stow(s.split(n));
            take += n - remainder.getCount();
            if (remainder.isEmpty()) continue;
            s.increment(remainder.getCount());
            break;
        }
        McFriend.LOGGER.info("Боря: добыча — взял из сундука камня {} (нужно было {}), у меня {}", new Object[]{take, this.stoneMust, WoodenThings.stoneByHim(who)});
    }

    private void craftingTable(BoryaEntity who, ServerWorld world3, long now2) {
        WoodStock z2 = who.stockTree();
        HomeMemory.Home home = who.home().home();
        switch (this.places.ordinal()) {
            case 0: {
                if (this.placesFurnace ? !Furnace.inSack(who) && !Furnace.withDoes(who, world3) : !WoodenThings.craftingTableInSack(who) && !WoodenThings.withDoesCraftingTable(who, world3)) {
                    McFriend.LOGGER.info("Боря: добыча — {}", (this.placesFurnace ? "на печку не хватило булыжника" : "на верстак не хватило досок"));
                    this.ended = true;
                    return;
                }
                this.places = Places.DECISION;
                break;
            }
            case 1: {
                if (home == null) {
                    this.whereTo = WoodenThings.whereSetDown(world3, who, who.getBlockPos());
                    this.temporary = true;
                    this.places = Places.SET_DOWN;
                } else {
                    this.you = WoodenThings.youNearby(who);
                    if (this.you != null) {
                        this.places = Places.TOWARD_YOU_DAT;
                        this.stepWith = now2;
                    } else {
                        this.whereTo = this.onPrepStreet(who, world3, home);
                        this.places = Places.GO;
                        this.stepWith = now2;
                    }
                }
                if (this.places == Places.TOWARD_YOU_DAT || this.whereTo != null) break;
                McFriend.LOGGER.info("Боря: добыча — некуда поставить верстак");
                this.ended = true;
                break;
            }
            case 2: {
                if (this.you == null || !this.you.isAlive() || (double)this.you.distanceTo((Entity)who) > 32.0) {
                    this.places = Places.DECISION;
                    this.you = null;
                    this.whereTo = this.onPrepStreet(who, world3, home);
                    Places places = this.places = this.whereTo != null ? Places.GO : Places.DECISION;
                    if (this.whereTo == null) {
                        this.ended = true;
                    }
                    return;
                }
                if (!this.alongWillReach(who, world3, this.you.getBlockPos(), 3.5)) {
                    if (now2 - this.stepWith > 1200L) {
                        this.ended = true;
                    }
                    return;
                }
                who.stop();
                this.trip = -1;
                z2.question = "верстак";
                z2.answer = "";
                this.waitTo = now2 + 1200L;
                Remark.say2(who, this.placesFurnace ? Lines.FURNACE_WHERE : Lines.CRAFTING_TABLE_WHERE, this);
                McFriend.LOGGER.info("Боря: добыча — спрашиваю, где поставить {}", (this.placesFurnace ? "печку" : "верстак"));
                this.places = Places.WAIT_ANSWER;
                break;
            }
            case 3: {
                if (this.you != null) {
                    Gaze.eye3(who, new Vec3d(this.you.getX(), this.you.getEyeY(), this.you.getZ()));
                }
                if ("покажу".equals(z2.answer) && this.you != null) {
                    z2.question = "";
                    z2.answer = "";
                    z2.waitShow(this.you.getUuid());
                    this.show(this.you, true);
                    this.waitTo = now2 + 1200L;
                    who.answer2(this.placesFurnace ? Lines.FURNACE_SHOW : Lines.CRAFTING_TABLE_SHOW, this.you);
                    this.you.sendMessage((Text)new TranslatableText((String)(this.placesFurnace ? "mcfriend.furnace.show" : "mcfriend.table.show")), true);
                    this.places = Places.WAIT_SHOW;
                    McFriend.LOGGER.info("Боря: добыча — «Сейчас покажу»: жду твой щелчок по блоку");
                    return;
                }
                boolean where = "где хочешь".equals(z2.answer);
                if (!where && now2 <= this.waitTo) break;
                z2.question = "";
                z2.answer = "";
                if (where && this.you != null) {
                    who.answer2(this.placesFurnace ? Lines.FURNACE_WHERE_WANTED : Lines.CRAFTING_TABLE_WHERE_WANTED, this.you);
                }
                this.whereTo = this.byOneself(who, world3, home);
                this.byYouDat = this.you != null;
                this.places = this.whereTo != null ? Places.GO : Places.DECISION;
                this.stepWith = now2;
                McFriend.LOGGER.info("Боря: добыча — {}: ставлю у себя {}", (where ? "«Ставь где хочешь»" : "ответа нет"), this.whereTo);
                if (this.whereTo != null) break;
                this.ended = true;
                break;
            }
            case 4: {
                BlockPos show2 = z2.show2();
                if (this.you != null) {
                    Gaze.eye3(who, new Vec3d(this.you.getX(), this.you.getEyeY(), this.you.getZ()));
                }
                if (show2 != null) {
                    z2.showEnded();
                    this.show(this.you, false);
                    this.whereTo = show2;
                    this.byYouDat = true;
                    this.places = Places.GO;
                    this.stepWith = now2;
                    McFriend.LOGGER.info("Боря: добыча — ты показал место верстаку {}", show2.toShortString());
                    break;
                }
                if (now2 <= this.waitTo) break;
                z2.showEnded();
                this.show(this.you, false);
                this.whereTo = this.byOneself(who, world3, home);
                this.byYouDat = this.you != null;
                this.places = this.whereTo != null ? Places.GO : Places.DECISION;
                this.stepWith = now2;
                if (this.whereTo != null) break;
                this.ended = true;
                break;
            }
            case 5: {
                if (this.alongWillReach(who, world3, this.whereTo, 2.5)) {
                    who.stop();
                    this.trip = -1;
                    this.places = Places.SET_DOWN;
                    break;
                }
                if (now2 - this.stepWith <= 1200L && this.notLeftPlace < 3) break;
                McFriend.LOGGER.info("Боря: добыча — до места верстака {} не дошёл", this.whereTo.toShortString());
                this.ended = true;
                break;
            }
            case 6: {
                if (this.whereTo == null || !WoodenThings.maySetDown(world3, who, this.whereTo)) {
                    this.whereTo = WoodenThings.whereSetDown(world3, who, this.whereTo != null ? this.whereTo : who.getBlockPos());
                }
                Gaze.eye3(who, this.whereTo == null ? new Vec3d(who.getX(), who.getEyeY(), who.getZ()) : Vec3d.ofCenter((Vec3i)this.whereTo));
                if (this.placesFurnace) {
                    if (this.whereTo == null || !Furnace.setDown2(who, world3, this.whereTo)) {
                        McFriend.LOGGER.info("Боря: добыча — печку поставить не вышло");
                        this.ended = true;
                        return;
                    }
                    who.stockIron().furnace(this.whereTo, home != null && !BoryaBed.inHome(home, this.whereTo));
                    McFriend.LOGGER.info("Боря: добыча — поставил печку {}{}", this.whereTo.toShortString(), (who.stockIron().street() ? " на улице" : ""));
                    if (this.byYouDat && this.you != null && (double)this.you.distanceTo((Entity)who) <= 16.0) {
                        who.answer2(Lines.FURNACE_SET_DOWN, this.you);
                    }
                    this.ended = true;
                    return;
                }
                if (this.whereTo == null || !WoodenThings.setDownCraftingTable(who, world3, this.whereTo)) {
                    McFriend.LOGGER.info("Боря: добыча — верстак поставить не вышло");
                    this.ended = true;
                    return;
                }
                this.craftingTable = this.whereTo;
                McFriend.LOGGER.info("Боря: добыча — поставил верстак {}{}", this.whereTo.toShortString(), (this.temporary ? " на время" : ""));
                if (home != null && !BoryaBed.inHome(home, this.whereTo)) {
                    z2.streetCraftingTable(this.whereTo);
                }
                if (!this.temporary && this.byYouDat && this.you != null && (double)this.you.distanceTo((Entity)who) <= 16.0) {
                    who.answer2(Lines.CRAFTING_TABLE_SET_DOWN, this.you);
                }
                this.step2 = Step.MAKES;
                this.workshop = new Workshop(this.craftingTable, this.queue());
            }
        }
    }

    private void show(PlayerEntity you, boolean on) {
        ServerPlayerEntity player;
        if (you instanceof ServerPlayerEntity && Platform.get().canSend((ServerPlayerEntity)(player = (ServerPlayerEntity)you), CraftingTableShow.TYPE)) {
            Platform.get().sendToPlayer((ServerPlayerEntity)player, (CustomPayload)new CraftingTableShow(on, this.placesFurnace));
        }
    }

    private BlockPos byOneself(BoryaEntity who, ServerWorld world3, HomeMemory.Home home) {
        BlockPos by;
        BlockPos bed = who.bed().where();
        if (bed != null && (by = WoodenThings.whereSetDown(world3, who, bed)) != null && (home == null || BoryaBed.inHome(home, by))) {
            return by;
        }
        return WoodenThings.whereSetDown(world3, who, who.getBlockPos());
    }

    private BlockPos onPrepStreet(BoryaEntity who, ServerWorld world3, HomeMemory.Home home) {
        if (home == null) {
            return WoodenThings.whereSetDown(world3, who, who.getBlockPos());
        }
        BlockPos best = null;
        double better = Double.MAX_VALUE;
        int cx = (int)Math.floor(home.x());
        int cz = (int)Math.floor(home.z());
        for (int dx = -16; dx <= 16; ++dx) {
            for (int dz = -16; dz <= 16; ++dz) {
                double offFromEdge = BlockStock.offFromEdgeHome(home, (double)(cx + dx) + 0.5, (double)(cz + dz) + 0.5);
                if (offFromEdge < 2.0 || offFromEdge > 6.0) continue;
                for (int y = home.lower() - 2; y <= home.lower() + 2; ++y) {
                    BlockPos p = new BlockPos(cx + dx, y, cz + dz);
                    double d3 = p.getSquaredDistance(who.getBlockPos());
                    if (!(d3 < better) || BoryaBed.inHome(home, p) || !WoodenThings.maySetDown(world3, who, p) || !world3.isSkyVisible(p)) continue;
                    better = d3;
                    best = p.toImmutable();
                }
            }
        }
        return best;
    }

    public static ActionResult click(PlayerEntity player, World level, Hand hand, BlockHitResult whereTo) {
        ServerWorld world3;
        block6: {
            block5: {
                if (level.isClient() || !(level instanceof ServerWorld)) break block5;
                world3 = (ServerWorld)level;
                if (hand == Hand.MAIN_HAND) break block6;
            }
            return ActionResult.PASS;
        }
        for (BoryaEntity b : world3.getNonSpectatingEntities(BoryaEntity.class, player.getBoundingBox().expand(64.0))) {
            BlockPos cell;
            if (!b.stockTree().waitShow2(player.getUuid())) continue;
            BlockPos blockPos = cell = world3.getBlockState(whereTo.getBlockPos()).getMaterial().isReplaceable() ? whereTo.getBlockPos() : whereTo.getBlockPos().offset(whereTo.getSide());
            if (!WoodenThings.maySetDown(world3, b, cell)) {
                player.sendMessage((Text)new TranslatableText((String)(b.stockIron().placesFurnace ? "mcfriend.furnace.cant" : "mcfriend.table.cant")), true);
                return ActionResult.SUCCESS;
            }
            b.stockTree().show(cell);
            player.sendMessage((Text)new TranslatableText((String)(b.stockIron().placesFurnace ? "mcfriend.furnace.shown" : "mcfriend.table.shown")), true);
            return ActionResult.SUCCESS;
        }
        return ActionResult.PASS;
    }

    private boolean empty() {
        return this.does.isEmpty() && this.armorPiece.isEmpty();
    }

    private int plankWithTop() {
        return this.armorPiece.stream().mapToInt(IronThings.ArmorPiece::plankWithTop).sum();
    }

    private List<WoodenThings.Product> queue() {
        ArrayList<WoodenThings.Product> all = new ArrayList<WoodenThings.Product>();
        for (WoodenThings.Order z2 : this.does) {
            if (z2.thing2() == WoodenThings.Thing.SHOVEL || z2.thing2() == WoodenThings.Thing.HOE) continue;
            all.add(z2);
        }
        all.addAll(this.armorPiece);
        for (WoodenThings.Order z2 : this.does) {
            if (z2.thing2() != WoodenThings.Thing.SHOVEL && z2.thing2() != WoodenThings.Thing.HOE) continue;
            all.add(z2);
        }
        return all;
    }

    private Step ironUrgent(BoryaEntity who, ServerWorld world3) {
        PlayerEntity who2;
        IronStock emph = who.stockIron();
        if (emph.debt() > 0 && (who2 = emph.debt2(world3)) != null && who2.isAlive() && (double)who2.distanceTo((Entity)who) <= 16.0 && who.canSee((Entity)who2)) {
            return Step.RETURN;
        }
        BlockPos broke = emph.broke();
        return broke != null && world3.canSetBlock(broke) && broke.getSquaredDistance((Vec3i)who.getBlockPos()) <= 2304.0 ? Step.UNDER_BACK : null;
    }

    private static boolean fuel(ItemStack s) {
        return IronThings.coal(s) || WoodenThings.log(s) || WoodenThings.plank(s);
    }

    private static boolean underRain(BoryaEntity who, ServerWorld world3, HomeMemory.Home home, BlockPos furnace) {
        return Wood.rain(world3, who) && !BoryaBed.inHome(home, furnace) && world3.isSkyVisible(furnace.up());
    }

    static int smelter3(IronThings.Spread r2) {
        return Math.min(Math.max(0, r2.onPrepGoals - r2.ingot - r2.inFurnace), r2.raw);
    }

    private Step iron(BoryaEntity who, ServerWorld world3, IronThings.Spread r2, HomeMemory.Home home) {
        BlockPos with;
        if (home == null) {
            return null;
        }
        int atHim = r2.ingot + r2.raw + r2.inFurnace;
        if (r2.inChest > 0 && atHim < r2.onPrepGoals && (with = WoodenThings.chestWith(who, world3, IronThings::iron)) != null) {
            this.chest = with;
            this.ironMust = r2.onPrepGoals - atHim;
            return Step.IRON;
        }
        int smelter3 = MakesThings.smelter3(r2);
        if (smelter3 <= 0) {
            return null;
        }
        BlockPos furnace = Furnace.choice(who, world3, new BlockPos((double)home.x(), (double)home.lower(), (double)home.z()));
        if (furnace == null) {
            return this.furnacePlaces(who, world3);
        }
        if (MakesThings.underRain(who, world3, home, furnace)) {
            return null;
        }
        AbstractFurnaceBlockEntity furnace2 = Furnace.there(world3, furnace);
        if (furnace2 != null && Furnace.fire(world3, furnace2) < (Furnace.ore(furnace2) + smelter3) * 200 && !Furnace.existsThanHeatIt(who)) {
            BlockPos with2 = WoodenThings.chestWith(who, world3, MakesThings::fuel);
            if (with2 == null) {
                return null;
            }
            this.chest = with2;
            this.ironMust = smelter3;
            return Step.FUEL;
        }
        this.furnace = furnace;
        return Step.SMELTER;
    }

    private Step furnacePlaces(BoryaEntity who, ServerWorld world3) {
        if (Furnace.inSack(who) || WoodenThings.stoneByHim(who) >= 8) {
            return Step.FURNACE;
        }
        BlockPos withStone = WoodenThings.chestWith(who, world3, WoodenThings::stone2);
        if (withStone != null) {
            this.chest = withStone;
            this.stoneMust = 8 - WoodenThings.stoneByHim(who);
            return Step.STONE;
        }
        PlayerEntity you = WoodenThings.youNearby(who);
        return !who.stockIron().askedStone2() && you != null && who.canSee((Entity)you) ? Step.FURNACE_STONE : null;
    }

    private Step ironThen(BoryaEntity who, ServerWorld world3, IronThings.Spread r2, HomeMemory.Home home) {
        PlayerEntity you;
        BlockPos other;
        BlockPos own2;
        AbstractFurnaceBlockEntity furnace2;
        IronStock emph = who.stockIron();
        if (emph.smelter2() != null && home != null && world3.canSetBlock(emph.smelter2()) && (furnace2 = Furnace.there(world3, emph.smelter2())) != null && !MakesThings.underRain(who, world3, home, emph.smelter2())) {
            boolean READY;
            boolean bl = READY = Math.min(Furnace.ingot(furnace2), emph.myInFurnace()) > 0;
            if (READY || Furnace.fire(world3, furnace2) > 0 || Furnace.existsThanHeatIt(who) || emph.fuelTookAway() > 0) {
                this.furnace = emph.smelter2();
                return Step.SMELTER;
            }
            BlockPos with = WoodenThings.chestWith(who, world3, MakesThings::fuel);
            if (with != null) {
                this.chest = with;
                this.ironMust = Math.max(1, Furnace.ore(furnace2));
                return Step.FUEL;
            }
        }
        if (emph.street() && emph.smelter2() == null && home != null && world3.canSetBlock(own2 = emph.furnace()) && Furnace.there(world3, own2) != null && own2.getSquaredDistance((Vec3i)who.getBlockPos()) <= 1024.0 && (other = Furnace.freeNearby(world3, new BlockPos((double)home.x(), (double)home.lower(), (double)home.z()), own2)) != null && BoryaBed.inHome(home, other)) {
            this.furnace = own2;
            return Step.STREET;
        }
        if (r2.notGrip() > 0 && !emph.asked2() && (you = WoodenThings.youNearby(who)) != null && who.canSee((Entity)you)) {
            return Step.IRON_GIVE;
        }
        return null;
    }

    private void smelter2(BoryaEntity who, ServerWorld world3) {
        if (this.smelter == null || this.smelter.tick(who, world3, this)) {
            this.smelter = null;
            who.stockIron().check(who, world3);
            Step urgent = this.ironUrgent(who, world3);
            if (urgent != null) {
                this.step2 = urgent;
                this.askedReturn = false;
                this.willSayBroke = false;
                this.stepWith = world3.getTime();
                this.trip = -1;
                this.sentOff = null;
                this.notLeftPlace = 0;
                McFriend.LOGGER.info("Боря: добыча — {} сразу, от печки", urgent);
                return;
            }
            this.ended = true;
        }
    }

    private void asked(BoryaEntity who, ServerWorld world3, long now2, Identifier kind, Runnable noteDown, String what) {
        PlayerEntity you = WoodenThings.youNearby(who);
        if (you == null || !who.canSee((Entity)you)) {
            this.ended = true;
            return;
        }
        if (!this.alongWillReach(who, world3, you.getBlockPos(), 3.5)) {
            if (now2 - this.stepWith > 1200L) {
                this.ended = true;
            }
            return;
        }
        who.stop();
        this.trip = -1;
        IronThings.Spread r2 = kind.equals(Lines.IRON_GIVE) ? IronThings.countUp(who, world3) : null;
        who.answer2(kind, you, r2 != null && r2.all2() <= 0 ? Set.of("железа нет") : Set.of());
        noteDown.run();
        McFriend.LOGGER.info("Боря: железо — попросил у тебя {}{}", what, r2 == null ? "" : ", своего железа " + r2.all2() + ", нужно " + r2.need);
        this.ended = true;
    }

    private void returnName(BoryaEntity who, ServerWorld world3, long now2) {
        IronStock emph = who.stockIron();
        if (emph.debt() <= 0) {
            if (this.askedReturn && this.you != null) {
                who.answer2(Lines.FURNACE_RETURN, this.you);
                McFriend.LOGGER.info("Боря: железо — ты вернул, спасибо");
            }
            this.ended = true;
            return;
        }
        PlayerEntity who2 = emph.debt2(world3);
        if (who2 == null || !who2.isAlive()) {
            this.ended = true;
            return;
        }
        if (!this.askedReturn) {
            boolean nearby;
            boolean bl = nearby = (double)who2.distanceTo((Entity)who) <= 6.0 && who.canSee((Entity)who2);
            if (!nearby && !this.alongWillReach(who, world3, who2.getBlockPos(), 3.5)) {
                if (now2 - this.stepWith > 1200L || (double)who2.distanceTo((Entity)who) > 32.0) {
                    this.ended = true;
                }
                return;
            }
            who.stop();
            this.trip = -1;
            this.you = who2;
            this.askedReturn = true;
            this.waitTo = now2 + 200L;
            who.answer2(emph.phraseReturn(), who2);
            McFriend.LOGGER.info("Боря: железо — прошу вернуть: {} {}, жду {} с", new Object[]{emph.debt(), emph.debtWhat(), 10});
            return;
        }
        Gaze.eye3(who, new Vec3d(who2.getX(), who2.getEyeY(), who2.getZ()));
        if (now2 > this.waitTo) {
            ServerPlayerEntity player;
            emph.punish(who, world3, who2 instanceof ServerPlayerEntity ? (player = (ServerPlayerEntity)who2) : null);
            this.ended = true;
        }
    }

    private void underBack(BoryaEntity who, ServerWorld world3, long now2) {
        IronStock emph = who.stockIron();
        BlockPos where = emph.broke();
        if (where == null) {
            this.ended = true;
            return;
        }
        if (!this.alongWillReach(who, world3, WoodenThings.whereGettingUp(world3, who, where), 1.6)) {
            if (now2 - this.stepWith > 1200L || this.notLeftPlace >= 3) {
                McFriend.LOGGER.info("Боря: железо — до сломанной печки {} не дошёл", where.toShortString());
                emph.brokeForgets();
                this.ended = true;
            }
            return;
        }
        who.stop();
        this.trip = -1;
        if (!this.willSayBroke) {
            this.willSayBroke = true;
            PlayerEntity who2 = emph.brokeWho(world3);
            if (who2 != null && who2.isAlive() && (double)who2.distanceTo((Entity)who) <= 16.0 && who.canSee((Entity)who2)) {
                who.answer2(Lines.FURNACE_BROKE, who2);
                return;
            }
        }
        Gaze.eye3(who, Vec3d.ofCenter((Vec3i)where));
        who.swingHand(Hand.MAIN_HAND);
        emph.underBackWithGround(who, world3);
        this.ended = true;
    }

    private void streetFurnace(BoryaEntity who, ServerWorld world3, long now2) {
        IronStock emph = who.stockIron();
        if (this.furnace == null || Furnace.there(world3, this.furnace) == null) {
            emph.furnace(null, false);
            this.ended = true;
            return;
        }
        if (!this.alongWillReach(who, world3, this.furnace, 2.5)) {
            if (now2 - this.stepWith > 1200L || this.notLeftPlace >= 3) {
                this.ended = true;
            }
            return;
        }
        who.stop();
        this.trip = -1;
        Gaze.eye3(who, Vec3d.ofCenter((Vec3i)this.furnace));
        if (Furnace.tookAway(who, world3, this.furnace)) {
            McFriend.LOGGER.info("Боря: железо — забрал свою печку с улицы {}", this.furnace.toShortString());
        }
        emph.furnace(null, false);
        this.ended = true;
    }

    private void takeIron(BoryaEntity who, Inventory boxN) {
        int take = 0;
        block0: for (int circle = 0; circle < 2 && take < this.ironMust; ++circle) {
            for (int i = 0; i < boxN.size() && take < this.ironMust; ++i) {
                ItemStack s = boxN.getStack(i);
                if (circle == 0 ? !IronThings.ingot(s) : !IronThings.raw(s)) continue;
                int n = Math.min(s.getCount(), this.ironMust - take);
                ItemStack remainder = who.stow(s.split(n));
                take += n - remainder.getCount();
                if (remainder.isEmpty()) continue;
                s.increment(remainder.getCount());
                circle = 2;
                continue block0;
            }
        }
        int coal = this.takeCoal(who, boxN, IronThings.cornerOnPrep(IronThings.rawByHim(who)) - IronThings.cornerByHim(who));
        who.stockIron().recount();
        McFriend.LOGGER.info("Боря: железо — взял из сундука железа {} (нужно было {}), угля {}; у меня слитков {}, сырья {}", new Object[]{take, this.ironMust, coal, IronThings.ingotByHim(who), IronThings.rawByHim(who)});
    }

    private int takeCoal(BoryaEntity who, Inventory boxN, int must) {
        int take = 0;
        for (int i = 0; i < boxN.size() && take < must; ++i) {
            ItemStack s = boxN.getStack(i);
            if (!IronThings.coal(s)) continue;
            int n = Math.min(s.getCount(), must - take);
            ItemStack remainder = who.stow(s.split(n));
            take += n - remainder.getCount();
            if (remainder.isEmpty()) continue;
            s.increment(remainder.getCount());
            break;
        }
        return take;
    }

    private void takeFuel(BoryaEntity who, Inventory boxN) {
        int coal = this.takeCoal(who, boxN, IronThings.cornerOnPrep(this.ironMust) - IronThings.cornerByHim(who));
        int tree = 0;
        if (IronThings.cornerByHim(who) <= 0) {
            int plank2 = IronThings.plankOnPrepSmelter(this.ironMust);
            block0: for (int i = 0; i < boxN.size() && WoodenThings.inSack(who).inPlank() < plank2; ++i) {
                ItemStack s = boxN.getStack(i);
                while (!s.isEmpty() && (WoodenThings.log(s) || WoodenThings.plank(s)) && WoodenThings.inSack(who).inPlank() < plank2) {
                    ItemStack remainder = who.stow(s.split(1));
                    if (!remainder.isEmpty()) {
                        s.increment(remainder.getCount());
                        i = boxN.size();
                        continue block0;
                    }
                    ++tree;
                }
            }
        }
        McFriend.LOGGER.info("Боря: железо — взял из сундука топливо: угля {}, дерева {} (на {} руды)", new Object[]{coal, tree, this.ironMust});
    }

    private void makes(BoryaEntity who, ServerWorld world3) {
        if (this.workshop == null) {
            this.ended = true;
            return;
        }
        if (!this.workshop.tick(who, world3, this)) {
            return;
        }
        McFriend.LOGGER.info("Боря: добыча — за верстаком {}: сделал {}{}", new Object[]{this.workshop.step2(), this.workshop.made, this.workshop.whySo.isEmpty() ? "" : ", " + this.workshop.whySo});
        if (this.temporary && this.craftingTable != null) {
            WoodenThings.tookAwayCraftingTable(who, world3, this.craftingTable);
            this.temporary = false;
        }
        this.workshop = null;
        this.ended = true;
    }

    private void trip(BoryaEntity who, ServerWorld world3) {
        HomeMemory.Home home = who.home().home();
        List<WoodenThings.Order> need2 = WoodenThings.onPrepTree(who, world3);
        WoodenThings.Tree exists = WoodenThings.own(who, world3, 0);
        int log = Math.max(1, WoodenThings.logOneself(who, world3, need2, 0));
        BlockPos fromWhere = home == null ? who.getBlockPos() : new BlockPos((double)home.x(), (double)home.lower(), (double)home.z());
        Request r2 = new Request(who.getUuid(), fromWhere);
        r2.oneself = true;
        r2.howMany = log;
        r2.changesWas = who.stockTree().changes();
        who.firewood(r2);
        r2.goFromWhere = who.getPos();
        McFriend.LOGGER.info("Боря: добыча — иду за деревом себе: {} брёвен (нужно {}, есть досок {})", new Object[]{log, need2, exists.inPlank()});
        this.ended = true;
    }

    private void asked3(BoryaEntity who, ServerWorld world3, long now2) {
        PlayerEntity you = WoodenThings.youNearby(who);
        if (you == null) {
            this.ended = true;
            return;
        }
        if (!this.alongWillReach(who, world3, you.getBlockPos(), 3.5)) {
            if (now2 - this.stepWith > 1200L) {
                this.ended = true;
            }
            return;
        }
        who.stop();
        this.trip = -1;
        who.answer2(Lines.TOOL_SHORT_TREE_NO, you);
        who.stockTree().askedTree();
        McFriend.LOGGER.info("Боря: добыча — деревьев нет, попросил у тебя дерево");
        this.ended = true;
    }

    private void askedStone(BoryaEntity who, ServerWorld world3, long now2) {
        PlayerEntity you = WoodenThings.youNearby(who);
        if (you == null || !who.canSee((Entity)you)) {
            this.ended = true;
            return;
        }
        if (!this.alongWillReach(who, world3, you.getBlockPos(), 3.5)) {
            if (now2 - this.stepWith > 1200L) {
                this.ended = true;
            }
            return;
        }
        who.stop();
        this.trip = -1;
        who.answer2(Lines.STONE_GIVE, you);
        who.stockTree().askedStone();
        McFriend.LOGGER.info("Боря: добыча — {}: попросил у тебя булыжник", (Pickaxe.tierPickaxe() < 1 ? "навыка кирки нет" : "камня рядом нет"));
        this.ended = true;
    }

    private void street(BoryaEntity who, ServerWorld world3, long now2) {
        if (this.craftingTable == null || !world3.getBlockState(this.craftingTable).isOf(Blocks.CRAFTING_TABLE)) {
            who.stockTree().streetCraftingTable(null);
            this.ended = true;
            return;
        }
        if (!this.alongWillReach(who, world3, this.craftingTable, 2.5)) {
            if (now2 - this.stepWith > 1200L || this.notLeftPlace >= 3) {
                this.ended = true;
            }
            return;
        }
        who.stop();
        this.trip = -1;
        Gaze.eye3(who, Vec3d.ofCenter((Vec3i)this.craftingTable));
        WoodenThings.tookAwayCraftingTable(who, world3, this.craftingTable);
        who.stockTree().streetCraftingTable(null);
        McFriend.LOGGER.info("Боря: добыча — забрал свой верстак с улицы {}", this.craftingTable.toShortString());
        this.ended = true;
    }

    private boolean alongWillReach(BoryaEntity who, ServerWorld world3, BlockPos whereTo, double nearest) {
        boolean went;
        double dz;
        double dx = who.getX() - ((double)whereTo.getX() + 0.5);
        if (Math.hypot(dx, dz = who.getZ() - ((double)whereTo.getZ() + 0.5)) <= nearest && Math.abs(who.getY() - (double)whereTo.getY()) < 2.5) {
            return true;
        }
        long now2 = world3.getTime();
        boolean go2 = this.trip >= 0 && who.trip() == this.trip;
        boolean bl = went = this.sentOff == null || this.sentOff.getSquaredDistance((Vec3i)whereTo) > 9.0;
        if ((!go2 || went) && now2 >= this.goNotEarly) {
            who.swimming(true);
            if (who.WalkTo(whereTo)) {
                this.trip = who.trip();
                this.sentOff = whereTo;
            } else {
                ++this.notLeftPlace;
            }
            this.goNotEarly = now2 + 20L;
        }
        return false;
    }

    static enum Step {
        READY,
        TREE,
        CRAFTING_TABLE,
        MAKES,
        EXCESS,
        TRIP,
        ASKED,
        STREET2,
        STONE,
        STONE_GIVE,
        SET,
        DIG_STONE,
        IRON,
        FUEL,
        IRON_GIVE,
        FURNACE,
        SMELTER,
        RETURN,
        UNDER_BACK,
        STREET,
        FURNACE_STONE;

    }

    private static enum Places {
        WITH_DOES,
        DECISION,
        TOWARD_YOU_DAT,
        WAIT_ANSWER,
        WAIT_SHOW,
        GO,
        SET_DOWN;

    }
}

