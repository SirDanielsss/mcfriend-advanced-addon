/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.task;
import net.donila.friend.shim.Stacks;

import java.util.HashSet;
import java.util.Set;
import net.donila.friend.McFriend;
import net.donila.friend.box.Box;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.entity.BoryaSack;
import net.donila.friend.home.BoryaBed;
import net.donila.friend.home.HomeMemory;
import net.donila.friend.move.Terrain;
import net.donila.friend.talk.Lines;
import net.donila.friend.task.Burrow;
import net.donila.friend.task.Follow;
import net.donila.friend.task.Gaze;
import net.donila.friend.task.HomeIdle;
import net.donila.friend.task.NothingToDo;
import net.donila.friend.task.Sleep;
import net.donila.friend.task.Task;
import net.donila.friend.task.BlockStock;
import net.donila.friend.task.AtEntrance;
import net.minecraft.block.ChestBlock;
import net.minecraft.block.ShapeContext;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.inventory.Inventory;
import net.minecraft.item.ItemConvertible;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.Vec3i;
import net.minecraft.world.BlockView;
import net.minecraft.world.RaycastContext;
import net.minecraft.world.World;

public final class Blocks
implements Task {
    static final int RANK = 1;
    static final int LOOK_EVERY = 20;
    static final int GO_LONG = 400;
    static final int WILL_REACH_LONG = 1200;
    static final int PLACE = 3;
    static final double HAND = 4.5;
    static final double YOU_LEAVE = 8.0;
    static final double YOU_WILL_VANISH = 24.0;
    static final int BY_CHEST = 10;
    private Step step2;
    private Step decision;
    private long lookIn = -20L;
    private boolean ended;
    private PlayerEntity you;
    private BlockStock.Pit pit;
    private BlockPos goals2;
    private BlockPos became;
    private int place;
    private final Set<BlockPos> notBecame = new HashSet<BlockPos>();
    private int trip = -1;
    private BlockPos sentOff;
    private long goTo;
    private long stepWith;
    private boolean arrivedHe;
    private BlockPos chest;
    private BlockPos opens;
    private boolean byChest;
    private boolean movedOver;
    private long pauseTo;
    private int diggingOut;
    private long diggingOutIn;
    static final int WITHOUT_SENSE = 600;
    private int willReach = 1200;
    private int notLeftPlace;
    private double farSentOff = Double.MAX_VALUE;
    private long goNotEarly;

    @Override
    public String name() {
        if (this.step2 == Step.TAKE) {
            return "берёт блоки из сундука";
        }
        return this.step2 == Step.PLACED ? "кладёт лишние блоки в сундук" : "копает себе землю";
    }

    @Override
    public int rank() {
        return 1;
    }

    @Override
    public String doing() {
        if (this.step2 == Step.DIG && !this.arrivedHe) {
            return "идёт на своё место";
        }
        if (this.step2 == Step.ENTRANCE && !this.arrivedHe) {
            return "идёт к месту у входа";
        }
        return this.goals2 == null ? "" : "копает " + this.goals2.toShortString() + ", выкопал " + this.diggingOut;
    }

    /*
     * Enabled force condition propagation
     * Lifted jumps to return sites
     */
    static boolean digNearbyWithYou(BoryaEntity who) {
        Task task = who.tasks().current();
        if (!(task instanceof Blocks)) return false;
        Blocks b = (Blocks)task;
        if (b.step2 != Step.NEARBY) return false;
        if (b.you == null) return false;
        return true;
    }

    /*
     * Enabled force condition propagation
     * Lifted jumps to return sites
     */
    static boolean digThere(BoryaEntity who) {
        Task task = who.tasks().current();
        if (!(task instanceof Blocks)) return false;
        Blocks b = (Blocks)task;
        if (b.step2 != Step.NEARBY) return false;
        if (b.you != null) return false;
        return true;
    }

    /*
     * Enabled force condition propagation
     * Lifted jumps to return sites
     */
    static boolean youLeave(BoryaEntity who) {
        Task task = who.tasks().current();
        if (!(task instanceof Blocks)) return false;
        Blocks b = (Blocks)task;
        if (b.you == null) return false;
        if (who.stockBlock().release2()) return false;
        if (!((double)who.distanceTo((Entity)b.you) > 8.0)) return false;
        return true;
    }

    @Override
    public boolean claims(BoryaEntity who) {
        World world;
        if (BlockStock.off() || who.ordered() || who.isSleeping() || who.isTouchingWater() || who.inFaint() || !((world = who.getEntityWorld()) instanceof ServerWorld)) {
            return false;
        }
        ServerWorld world3 = (ServerWorld)world;
        Task now2 = who.tasks().current();
        if (!(now2 == null || now2 instanceof NothingToDo || now2 instanceof HomeIdle || now2 instanceof AtEntrance)) {
            return false;
        }
        BlockStock stock = who.stockBlock();
        if (now2 instanceof AtEntrance) {
            this.decision = stock.mayEntrance() ? Step.ENTRANCE : null;
            this.you = null;
            return this.decision != null;
        }
        if (stock.mayNearby()) {
            this.decision = Step.NEARBY;
            this.you = stock.youNearest();
            return this.you != null;
        }
        if (stock.mayThere()) {
            this.decision = Step.NEARBY;
            this.you = null;
            return true;
        }
        long t = world3.getTime();
        if (t - this.lookIn < 20L) {
            return this.decision != null && this.decision != Step.NEARBY;
        }
        this.lookIn = t;
        this.decision = this.whatHome(who, world3, stock);
        this.you = null;
        return this.decision != null;
    }

    private Step whatHome(BoryaEntity who, ServerWorld world3, BlockStock stock) {
        Inventory inventory;
        HomeMemory.Home home = who.home().home();
        if (home == null || !stock.byOwnHome(who) || !((inventory = who.bag()) instanceof BoryaSack)) {
            return null;
        }
        BoryaSack sack = (BoryaSack)inventory;
        int all2 = BlockStock.all2(who);
        if (sack.blockInSack() >= 64 && Blocks.chestHome(who, world3, home, true) != null) {
            return Step.PLACED;
        }
        if (all2 < 128 && sack.canInsert(new ItemStack((ItemConvertible)Items.DIRT)) && Blocks.chestHome(who, world3, home, false) != null) {
            return Step.TAKE;
        }
        if (!stock.need() || !BlockStock.day(world3) || Sleep.youLayDown(world3, who) || who.meters().value("энергия") < 5.0) {
            return null;
        }
        BlockStock.Pit place3 = stock.place3(who, world3, home);
        if (place3 == null || world3.isRaining() && world3.hasRain(place3.center.up(2))) {
            return null;
        }
        return Step.DIG;
    }

    @Override
    public void begin(BoryaEntity who) {
        BlockPos whereTo;
        this.step2 = this.decision == null ? Step.DIG : this.decision;
        this.decision = null;
        this.lookIn = -20L;
        this.ended = false;
        this.newName();
        this.trip = -1;
        this.sentOff = null;
        this.arrivedHe = false;
        this.chest = null;
        this.opens = null;
        this.byChest = false;
        this.movedOver = false;
        this.diggingOut = 0;
        this.diggingOutIn = who.getEntityWorld().getTime();
        this.pit = null;
        this.notLeftPlace = 0;
        this.goNotEarly = 0L;
        this.willReach = 1200;
        this.farSentOff = Double.MAX_VALUE;
        World world = who.getEntityWorld();
        if (!(world instanceof ServerWorld)) {
            this.ended = true;
            return;
        }
        ServerWorld world3 = (ServerWorld)world;
        who.building3(who.existsThanBuilding());
        who.digBehindBlock(true);
        this.stepWith = world3.getTime();
        BlockStock stock = who.stockBlock();
        HomeMemory.Home home = who.home().home();
        switch (this.step2.ordinal()) {
            case 0: 
            case 1: {
                this.chest = home == null ? null : Blocks.chestHome(who, world3, home, this.step2 == Step.PLACED);
                this.ended = this.chest == null;
                McFriend.LOGGER.info("Боря: блоки — {} {}", (this.step2 == Step.TAKE ? "иду взять из сундука" : "несу лишнее в сундук"), (this.chest == null ? "—" : this.chest.toShortString()));
                break;
            }
            case 2: {
                this.pit = home == null ? null : stock.place3(who, world3, home);
                boolean bl = this.ended = this.pit == null;
                if (this.pit != null && !stock.willSayDeparture()) {
                    PlayerEntity you = world3.getClosestPlayer((Entity)who, 16.0);
                    if (you != null && !you.isSpectator() && who.canSee((Entity)you)) {
                        who.answer2(stock.moveHouse() ? Lines.BLOCK_MOVE_HOUSE : Lines.BLOCK_GO, you);
                    }
                    stock.willSayDeparture(true);
                }
                McFriend.LOGGER.info("Боря: блоки — иду копать землю на своё место {}, блоков {}", (this.pit == null ? "—" : this.pit.center.toShortString()), BlockStock.all2(who));
                break;
            }
            case 3: {
                BlockPos where = this.you != null ? this.you.getBlockPos() : (stock.thereWhere() != null ? stock.thereWhere() : who.getBlockPos());
                this.pit = BlockStock.Pit.nearby(world3, where);
                if (this.you != null && stock.nearbySay(world3.getTime())) {
                    who.answer2(Lines.BLOCK_NEARBY, this.you);
                }
                McFriend.LOGGER.info("Боря: блоки — копаю рядом {}, блоков {}", (this.you != null ? "с тобой" : "с собой: ты отпустил"), BlockStock.all2(who));
                break;
            }
            case 4: {
                this.pit = stock.pitEntrance(world3, who);
                this.ended = this.pit == null;
                McFriend.LOGGER.info("Боря: блоки — иду копать у входа в шахту {}, блоков {}", (this.pit == null ? "—" : this.pit.center.toShortString()), BlockStock.all2(who));
            }
        }
        whereTo = this.chest != null ? this.chest : (this.pit != null ? this.pit.center : null);
        if (whereTo != null) {
            this.willReach = Math.max(1200, (int)(Math.sqrt(who.squaredDistanceTo(Vec3d.ofCenter((Vec3i)whereTo))) * 10.0));
        }
    }

    @Override
    public void tick(BoryaEntity who) {
        ServerWorld world3;
        block10: {
            block9: {
                World world = who.getEntityWorld();
                if (!(world instanceof ServerWorld)) break block9;
                world3 = (ServerWorld)world;
                if (!this.ended) break block10;
            }
            return;
        }
        long now2 = world3.getTime();
        switch (this.step2.ordinal()) {
            case 0: 
            case 1: {
                this.byChest(who, world3, now2);
                break;
            }
            case 2: 
            case 4: {
                this.digOnPrepPlace(who, world3, now2);
                break;
            }
            case 3: {
                this.dig2(who, world3, now2, who.home().home());
                if (this.ended && this.you != null) {
                    who.stockBlock().nearbyEmpty();
                    break;
                }
                if (!this.ended) break;
                who.stockBlock().thereEmpty(who);
            }
        }
    }

    @Override
    public boolean done(BoryaEntity who) {
        World world;
        if (this.ended || !((world = who.getEntityWorld()) instanceof ServerWorld)) {
            return true;
        }
        ServerWorld world3 = (ServerWorld)world;
        if (this.step2 == Step.TAKE || this.step2 == Step.PLACED) {
            return false;
        }
        if (BlockStock.all2(who) >= 128 || BlockStock.sunset(world3) || Sleep.youLayDown(world3, who) || who.meters().value("энергия") < 3.0) {
            return true;
        }
        if (this.step2 == Step.DIG) {
            return this.pit != null && world3.isRaining() && world3.hasRain(this.pit.center.up(2));
        }
        if (this.step2 == Step.ENTRANCE) {
            return !who.mine().waitEntrance(who) || this.pit != null && world3.isRaining() && world3.hasRain(this.pit.center.up(2));
        }
        if (this.you != null && who.stockBlock().release2()) {
            if (who.stockBlock().byOwnHome(who)) {
                return true;
            }
            this.you = null;
            McFriend.LOGGER.info("Боря: блоки — ты отпустил, пока копал рядом с тобой: копаю тут же, молча");
        }
        if (this.you == null) {
            return !who.stockBlock().release2() || world3.isRaining() && world3.hasRain(who.getBlockPos().up());
        }
        return !this.you.isAlive() || this.you.isSpectator() || (double)who.distanceTo((Entity)this.you) > 24.0 || world3.isRaining() && world3.hasRain(this.you.getBlockPos().up());
    }

    @Override
    public void end(BoryaEntity who) {
        if (this.trip >= 0 && who.trip() == this.trip) {
            who.stop();
        }
        if (this.goals2 != null) {
            who.getEntityWorld().setBlockBreakingInfo(who.getEntityId(), this.goals2, -1);
        }
        if (this.opens != null) {
            Box.close(who.getEntityWorld(), this.opens);
            this.opens = null;
        }
        if (this.step2 == Step.NEARBY && this.you != null && who.tasks().pushesOut() instanceof Follow) {
            who.answer2(Lines.BLOCK_BY_RUN, this.you);
        }
        if (this.diggingOut > 0) {
            McFriend.LOGGER.info("Боря: блоки — выкопал {}, блоков {}", this.diggingOut, BlockStock.all2(who));
        }
        who.hurry(false);
        who.building3(false);
        who.digBehindBlock(false);
        this.newName();
        this.trip = -1;
        this.you = null;
        this.pit = null;
    }

    static BlockPos chestHome(BoryaEntity who, ServerWorld world3, HomeMemory.Home home, boolean placed2) {
        int cx = MathHelper.floor((double)home.x());
        int cz = MathHelper.floor((double)home.z());
        BlockPos best2 = null;
        double nearest = Double.MAX_VALUE;
        for (BlockPos p : BlockPos.iterate((int)(cx - 24), (int)(home.lower() - 1), (int)(cz - 24), (int)(cx + 24), (int)(home.top() + 1), (int)(cz + 24))) {
            Inventory boxN;
            double d;
            if (!world3.canSetBlock(p) || !(world3.getBlockState(p).getBlock() instanceof ChestBlock) || Box.trapped((World)world3, p) || !BoryaBed.inHome(home, p) || (d = who.squaredDistanceTo(Vec3d.ofCenter((Vec3i)p))) >= nearest || (boxN = Box.at((World)world3, p)) == null || (placed2 ? !Blocks.placeExists(boxN) : !Box.has(boxN, BoryaSack::block))) continue;
            best2 = p.toImmutable();
            nearest = d;
        }
        return best2;
    }

    private static boolean placeExists(Inventory boxN) {
        for (int i = 0; i < boxN.size(); ++i) {
            ItemStack s = boxN.getStack(i);
            if (!s.isEmpty() && (!BoryaSack.block(s) || s.getCount() >= s.getMaxCount())) continue;
            return true;
        }
        return false;
    }

    private void byChest(BoryaEntity who, ServerWorld world3, long now2) {
        if (this.chest == null || !(world3.getBlockState(this.chest).getBlock() instanceof ChestBlock)) {
            this.ended = true;
            return;
        }
        if (!this.byChest) {
            if (!this.alongWillReach(who, this.chest, 1.8)) {
                if (now2 - this.stepWith > (long)this.willReach || this.notLeftPlace >= 3) {
                    McFriend.LOGGER.info("Боря: блоки — до сундука {} не дошёл", this.chest.toShortString());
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
            Inventory inventory;
            Inventory boxN = Box.at((World)world3, this.chest);
            if (boxN != null && (inventory = who.bag()) instanceof BoryaSack) {
                BoryaSack sack = (BoryaSack)inventory;
                int howMany = this.step2 == Step.TAKE ? Blocks.take2(boxN, sack, 128 - BlockStock.all2(who)) : Blocks.placed2(sack, boxN, BlockStock.all2(who) - 128);
                McFriend.LOGGER.info("Боря: блоки — {} {} шт., блоков {}", new Object[]{this.step2 == Step.TAKE ? "взял из сундука" : "положил в сундук", howMany, BlockStock.all2(who)});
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

    private static int take2(Inventory boxN, BoryaSack sack, int must) {
        int take = 0;
        for (int i = 0; i < boxN.size() && take < must; ++i) {
            ItemStack s = boxN.getStack(i);
            if (!BoryaSack.block(s)) continue;
            int n = Math.min(s.getCount(), must - take);
            ItemStack parts2 = Stacks.copyWithCount(s, n);
            ItemStack rem = sack.addStack(parts2);
            int lay = n - rem.getCount();
            s.decrement(lay);
            take += lay;
            if (s.isEmpty()) {
                boxN.setStack(i, ItemStack.EMPTY);
            }
            if (lay < n) break;
        }
        boxN.markDirty();
        sack.collectMoreBlock();
        return take;
    }

    private static int placed2(BoryaSack sack, Inventory boxN, int excess) {
        int placed = 0;
        for (int i = 0; i < 27 && placed < excess; ++i) {
            ItemStack s = sack.getStack(i);
            if (!BoryaSack.block(s)) continue;
            int n = Math.min(s.getCount(), excess - placed);
            ItemStack parts2 = Stacks.copyWithCount(s, n);
            int lay = n - Blocks.inBoxN(boxN, parts2).getCount();
            s.decrement(lay);
            placed += lay;
            if (s.isEmpty()) {
                sack.setStack(i, ItemStack.EMPTY);
            }
            if (lay < n) break;
        }
        sack.markDirty();
        boxN.markDirty();
        return placed;
    }

    private static ItemStack inBoxN(Inventory boxN, ItemStack s) {
        int i;
        for (i = 0; i < boxN.size() && !s.isEmpty(); ++i) {
            ItemStack there2 = boxN.getStack(i);
            if (there2.isEmpty() || !ItemStack.areEqual((ItemStack)there2, (ItemStack)s) || there2.getCount() >= there2.getMaxCount() || !boxN.isValid(i, s)) continue;
            int n = Math.min(there2.getMaxCount() - there2.getCount(), s.getCount());
            there2.increment(n);
            s.decrement(n);
        }
        for (i = 0; i < boxN.size() && !s.isEmpty(); ++i) {
            if (!boxN.getStack(i).isEmpty() || !boxN.isValid(i, s)) continue;
            boxN.setStack(i, s.copy());
            s.setCount(0);
        }
        return s;
    }

    private void digOnPrepPlace(BoryaEntity who, ServerWorld world3, long now2) {
        if (this.pit == null) {
            this.ended = true;
            return;
        }
        if (!this.arrivedHe) {
            double to = Math.hypot(who.getX() - ((double)this.pit.center.getX() + 0.5), who.getZ() - ((double)this.pit.center.getZ() + 0.5));
            if (to > (double)this.pit.radius + 3.0) {
                if (!(this.alongWillReach(who, this.pit.center.up(), (double)this.pit.radius + 2.0) || now2 - this.stepWith <= (long)this.willReach && this.notLeftPlace < 3)) {
                    this.bad(who);
                    this.ended = true;
                }
                return;
            }
            if (this.trip >= 0 && who.trip() == this.trip) {
                who.stop();
            }
            this.trip = -1;
            this.arrivedHe = true;
            who.hurry(false);
            this.diggingOutIn = now2;
        }
        this.dig2(who, world3, now2, who.home().home());
    }

    private void dig2(BoryaEntity who, ServerWorld world3, long now2, HomeMemory.Home home) {
        if (this.pit == null) {
            this.ended = true;
            return;
        }
        if (this.goals2 != null && !BlockStock.Pit.mayDig(world3, this.goals2, home, this.you)) {
            world3.setBlockBreakingInfo(who.getEntityId(), this.goals2, -1);
            this.newName();
        }
        if (this.goals2 == null) {
            if (!who.isOnGround()) {
                return;
            }
            if (now2 - this.diggingOutIn > 600L) {
                McFriend.LOGGER.info("Боря: блоки — {} с ни одного блока, тут не выходит", 30);
                this.bad(who);
                this.ended = true;
                return;
            }
            this.goals2 = this.pit.next(world3, who, home, this.you);
            if (this.goals2 == null) {
                McFriend.LOGGER.info("Боря: блоки — тут копать больше нечего, {}", this.pit.center.toShortString());
                this.ended = true;
                return;
            }
        }
        BlockPos b = this.goals2;
        if (who.isOnGround() && Blocks.tookOut(world3, who.getPos(), new Vec3d(who.getX(), who.getEyeY(), who.getZ()), b)) {
            if (this.trip >= 0 && who.trip() == this.trip) {
                who.stop();
            }
            this.trip = -1;
            who.digDoes();
            if (Burrow.diggingOut(who, world3, b, this)) {
                ++this.diggingOut;
                this.diggingOutIn = now2;
                this.newName();
            }
            return;
        }
        if (this.trip >= 0 && who.trip() == this.trip && now2 < this.goTo) {
            return;
        }
        if (this.became != null) {
            if (this.trip >= 0 && who.trip() == this.trip) {
                who.stop();
            }
            this.notBecame.add(this.became);
            ++this.place;
        }
        this.trip = -1;
        BlockPos blockPos = this.became = this.place < 3 ? this.place3(world3, who, b) : null;
        if (this.became == null) {
            this.pit.skipped.add(b.asLong());
            this.newName();
            return;
        }
        who.building3(false);
        who.swimming(false);
        who.hurry(false);
        if (who.WalkTo(this.became)) {
            this.trip = who.trip();
        }
        this.goTo = now2 + 400L;
    }

    private void bad(BoryaEntity who) {
        if (this.step2 == Step.DIG) {
            who.stockBlock().badPlace2();
        } else if (this.step2 == Step.ENTRANCE) {
            who.stockBlock().badEntrance();
        }
    }

    private void newName() {
        this.goals2 = null;
        this.became = null;
        this.place = 0;
        this.notBecame.clear();
    }

    private boolean alongWillReach(BoryaEntity who, BlockPos whereTo, double nearest) {
        double dz;
        double dx = who.getX() - ((double)whereTo.getX() + 0.5);
        if (Math.hypot(dx, dz = who.getZ() - ((double)whereTo.getZ() + 0.5)) <= nearest && Math.abs(who.getY() - (double)whereTo.getY()) < 2.5) {
            return true;
        }
        boolean go2 = this.trip >= 0 && who.trip() == this.trip;
        boolean went = this.sentOff == null || this.sentOff.getSquaredDistance((Vec3i)whereTo) > 9.0;
        long now2 = who.getEntityWorld().getTime();
        if ((!go2 || went) && now2 >= this.goNotEarly) {
            double far = Math.hypot(dx, dz);
            if (!go2 && !went && this.trip >= 0 && far > this.farSentOff - 1.0) {
                ++this.notLeftPlace;
            }
            who.swimming(true);
            who.building3(who.existsThanBuilding());
            who.digBehindBlock(true);
            who.hurry(far > 16.0);
            if (who.WalkTo(whereTo)) {
                this.trip = who.trip();
                this.sentOff = whereTo.toImmutable();
            } else {
                ++this.notLeftPlace;
            }
            this.farSentOff = far;
            this.goNotEarly = now2 + 20L;
        }
        return false;
    }

    private BlockPos place3(ServerWorld world3, BoryaEntity who, BlockPos b) {
        double growth = who.getHeight();
        double eye2 = who.getStandingEyeHeight();
        BlockPos best = null;
        double nearest = Double.MAX_VALUE;
        for (int dx = -4; dx <= 4; ++dx) {
            for (int dz = -4; dz <= 4; ++dz) {
                for (int dy = -3; dy <= 2; ++dy) {
                    double d3;
                    Vec3d feet;
                    BlockPos m = b.add(dx, dy, dz);
                    if (this.notBecame.contains(m) || !world3.isChunkLoaded(m) || Terrain.wet((BlockView)world3, m) || !Terrain.standable((BlockView)world3, m, growth) || !Blocks.tookOut(world3, feet = Vec3d.ofBottomCenter((Vec3i)m), feet.add(0.0, eye2, 0.0), b) || !((d3 = who.getPos().squaredDistanceTo(feet)) < nearest)) continue;
                    nearest = d3;
                    best = m;
                }
            }
        }
        return best;
    }

    static boolean tookOut(ServerWorld world3, Vec3d feet, Vec3d eye2, BlockPos b) {
        if (eye2.distanceTo(Vec3d.ofCenter((Vec3i)b)) > 4.5) {
            return false;
        }
        if (new BlockPos((double)feet.x, (double)(feet.y - 0.01), (double)feet.z).equals(b)) {
            return true;
        }
        return Blocks.saw22(world3, eye2, b);
    }

    private static boolean saw22(ServerWorld world3, Vec3d eye2, BlockPos b) {
        double[] toward;
        for (double x : toward = new double[]{0.05, 0.5, 0.95}) {
            for (double y : toward) {
                for (double z : toward) {
                    Vec3d point;
                    BlockHitResult ray;
                    if ((x == 0.5 ? 0 : 1) + (y == 0.5 ? 0 : 1) + (z == 0.5 ? 0 : 1) == 2 || (ray = world3.raycast(new RaycastContext(eye2, point = new Vec3d((double)b.getX() + x, (double)b.getY() + y, (double)b.getZ() + z), RaycastContext.ShapeType.COLLIDER, RaycastContext.FluidHandling.NONE, (net.minecraft.entity.Entity)null))).getType() != HitResult.Type.MISS && !ray.getBlockPos().equals(b)) continue;
                    return true;
                }
            }
        }
        return false;
    }

    private static enum Step {
        TAKE,
        PLACED,
        DIG,
        NEARBY,
        ENTRANCE;

    }
}

