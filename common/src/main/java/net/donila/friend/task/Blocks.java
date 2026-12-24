package net.donila.friend.task;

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
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.Container;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.ClipContext.Block;
import net.minecraft.world.level.ClipContext.Fluid;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult.Type;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;

public final class Blocks implements Task {
    static final int RANK = 1;
    static final int LOOK_EVERY = 20;
    static final int GO_LONG = 400;
    static final int WILL_REACH_LONG = 1200;
    static final int PLACE = 3;
    static final double HAND = 4.5;
    static final double YOU_LEAVE = 8.0;
    static final double YOU_WILL_VANISH = 24.0;
    static final int BY_CHEST = 10;
    private Blocks.Step step2;
    private Blocks.Step decision;
    private long lookIn = -20L;
    private boolean ended;
    private Player you;
    private BlockStock.Pit pit;
    private BlockPos goals2;
    private BlockPos became;
    private int place;
    private final Set<BlockPos> notBecame = new HashSet<>();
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
        if (this.step2 == Blocks.Step.TAKE) {
            return "берёт блоки из сундука";
        } else {
            return this.step2 == Blocks.Step.PLACED ? "кладёт лишние блоки в сундук" : "копает себе землю";
        }
    }

    @Override
    public int rank() {
        return 1;
    }

    @Override
    public String doing() {
        if (this.step2 == Blocks.Step.DIG && !this.arrivedHe) {
            return "идёт на своё место";
        } else if (this.step2 == Blocks.Step.ENTRANCE && !this.arrivedHe) {
            return "идёт к месту у входа";
        } else {
            return this.goals2 == null ? "" : "копает " + this.goals2.toShortString() + ", выкопал " + this.diggingOut;
        }
    }

    static boolean digNearbyWithYou(BoryaEntity who) {
        return who.tasks().current() instanceof Blocks b && b.step2 == Blocks.Step.NEARBY && b.you != null;
    }

    static boolean digThere(BoryaEntity who) {
        return who.tasks().current() instanceof Blocks b && b.step2 == Blocks.Step.NEARBY && b.you == null;
    }

    static boolean youLeave(BoryaEntity who) {
        return who.tasks().current() instanceof Blocks b && b.you != null && !who.stockBlock().release2() && who.distanceTo(b.you) > 8.0;
    }

    @Override
    public boolean claims(BoryaEntity who) {
        if (!BlockStock.off()
            && !who.ordered()
            && !who.isSleeping()
            && !who.isInWater()
            && !who.inFaint()
            && who.level() instanceof ServerLevel world3) {
            Task now2 = who.tasks().current();
            if (now2 != null && !(now2 instanceof NothingToDo) && !(now2 instanceof HomeIdle) && !(now2 instanceof AtEntrance)) {
                return false;
            } else {
                BlockStock stock = who.stockBlock();
                if (now2 instanceof AtEntrance) {
                    this.decision = stock.mayEntrance() ? Blocks.Step.ENTRANCE : null;
                    this.you = null;
                    return this.decision != null;
                } else if (stock.mayNearby()) {
                    this.decision = Blocks.Step.NEARBY;
                    this.you = stock.youNearest();
                    return this.you != null;
                } else if (stock.mayThere()) {
                    this.decision = Blocks.Step.NEARBY;
                    this.you = null;
                    return true;
                } else {
                    long t = world3.getGameTime();
                    if (t - this.lookIn >= 20L) {
                        this.lookIn = t;
                        this.decision = this.whatHome(who, world3, stock);
                        this.you = null;
                        return this.decision != null;
                    } else {
                        return this.decision != null && this.decision != Blocks.Step.NEARBY;
                    }
                }
            }
        } else {
            return false;
        }
    }

    private Blocks.Step whatHome(BoryaEntity who, ServerLevel world3, BlockStock stock) {
        HomeMemory.Home home = who.home().home();
        if (home != null && stock.byOwnHome(who) && who.bag() instanceof BoryaSack sack) {
            int var8 = BlockStock.all2(who);
            if (sack.blockInSack() >= 64 && chestHome(who, world3, home, true) != null) {
                return Blocks.Step.PLACED;
            } else if (var8 < 128 && sack.canAddItem(new ItemStack(Items.DIRT)) && chestHome(who, world3, home, false) != null) {
                return Blocks.Step.TAKE;
            } else if (stock.need() && BlockStock.day(world3) && !Sleep.youLayDown(world3, who) && !(who.meters().value("энергия") < 5.0)) {
                BlockStock.Pit place3 = stock.place3(who, world3, home);
                return place3 != null && (!world3.isRaining() || !world3.isRainingAt(place3.center.above(2))) ? Blocks.Step.DIG : null;
            } else {
                return null;
            }
        } else {
            return null;
        }
    }

    @Override
    public void begin(BoryaEntity who) {
        this.step2 = this.decision == null ? Blocks.Step.DIG : this.decision;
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
        this.diggingOutIn = who.level().getGameTime();
        this.pit = null;
        this.notLeftPlace = 0;
        this.goNotEarly = 0L;
        this.willReach = 1200;
        this.farSentOff = Double.MAX_VALUE;
        if (who.level() instanceof ServerLevel world3) {
            who.building3(who.existsThanBuilding());
            who.digBehindBlock(true);
            this.stepWith = world3.getGameTime();
            BlockStock var6 = who.stockBlock();
            HomeMemory.Home home = who.home().home();
            switch (this.step2) {
                case TAKE:
                case PLACED:
                    this.chest = home == null ? null : chestHome(who, world3, home, this.step2 == Blocks.Step.PLACED);
                    this.ended = this.chest == null;
                    McFriend.LOGGER
                        .info(
                            "Боря: блоки — {} {}",
                            this.step2 == Blocks.Step.TAKE ? "иду взять из сундука" : "несу лишнее в сундук",
                            this.chest == null ? "—" : this.chest.toShortString()
                        );
                    break;
                case DIG:
                    this.pit = home == null ? null : var6.place3(who, world3, home);
                    this.ended = this.pit == null;
                    if (this.pit != null && !var6.willSayDeparture()) {
                        Player you = world3.getNearestPlayer(who, 16.0);
                        if (you != null && !you.isSpectator() && who.hasLineOfSight(you)) {
                            who.answer2(var6.moveHouse() ? Lines.BLOCK_MOVE_HOUSE : Lines.BLOCK_GO, you);
                        }

                        var6.willSayDeparture(true);
                    }

                    McFriend.LOGGER
                        .info(
                            "Боря: блоки — иду копать землю на своё место {}, блоков {}",
                            this.pit == null ? "—" : this.pit.center.toShortString(),
                            BlockStock.all2(who)
                        );
                    break;
                case NEARBY:
                    BlockPos where = this.you != null ? this.you.blockPosition() : (var6.thereWhere() != null ? var6.thereWhere() : who.blockPosition());
                    this.pit = BlockStock.Pit.nearby(world3, where);
                    if (this.you != null && var6.nearbySay(world3.getGameTime())) {
                        who.answer2(Lines.BLOCK_NEARBY, this.you);
                    }

                    McFriend.LOGGER
                        .info("Боря: блоки — копаю рядом {}, блоков {}", this.you != null ? "с тобой" : "с собой: ты отпустил", BlockStock.all2(who));
                    break;
                case ENTRANCE:
                    this.pit = var6.pitEntrance(world3, who);
                    this.ended = this.pit == null;
                    McFriend.LOGGER
                        .info(
                            "Боря: блоки — иду копать у входа в шахту {}, блоков {}",
                            this.pit == null ? "—" : this.pit.center.toShortString(),
                            BlockStock.all2(who)
                        );
            }

            BlockPos whereTo = this.chest != null ? this.chest : (this.pit != null ? this.pit.center : null);
            if (whereTo != null) {
                this.willReach = Math.max(1200, (int)(Math.sqrt(who.distanceToSqr(Vec3.atCenterOf(whereTo))) * 10.0));
            }
        } else {
            this.ended = true;
        }
    }

    @Override
    public void tick(BoryaEntity who) {
        if (who.level() instanceof ServerLevel world3 && !this.ended) {
            long now2 = world3.getGameTime();
            switch (this.step2) {
                case TAKE:
                case PLACED:
                    this.byChest(who, world3, now2);
                    break;
                case DIG:
                case ENTRANCE:
                    this.digOnPrepPlace(who, world3, now2);
                    break;
                case NEARBY:
                    this.dig2(who, world3, now2, who.home().home());
                    if (this.ended && this.you != null) {
                        who.stockBlock().nearbyEmpty();
                    } else if (this.ended) {
                        who.stockBlock().thereEmpty(who);
                    }
            }
        }
    }

    @Override
    public boolean done(BoryaEntity who) {
        if (!(!this.ended && who.level() instanceof ServerLevel world3)) {
            return true;
        }

        if (this.step2 == Blocks.Step.TAKE || this.step2 == Blocks.Step.PLACED) {
            return false;
        }

        if (BlockStock.all2(who) >= 128 || BlockStock.sunset(world3) || Sleep.youLayDown(world3, who) || who.meters().value("энергия") < 3.0) {
            return true;
        }

        if (this.step2 == Blocks.Step.DIG) {
            return this.pit != null && world3.isRaining() && world3.isRainingAt(this.pit.center.above(2));
        }

        if (this.step2 == Blocks.Step.ENTRANCE) {
            return !who.mine().waitEntrance(who) || this.pit != null && world3.isRaining() && world3.isRainingAt(this.pit.center.above(2));
        }

        if (this.you != null && who.stockBlock().release2()) {
            if (who.stockBlock().byOwnHome(who)) {
                return true;
            }

            this.you = null;
            McFriend.LOGGER.info("Боря: блоки — ты отпустил, пока копал рядом с тобой: копаю тут же, молча");
        }

        return this.you == null
            ? !who.stockBlock().release2() || world3.isRaining() && world3.isRainingAt(who.blockPosition().above())
            : !this.you.isAlive() || this.you.isSpectator() || who.distanceTo(this.you) > 24.0 || world3.isRaining() && world3.isRainingAt(this.you.blockPosition().above());
    }

    @Override
    public void end(BoryaEntity who) {
        if (this.trip >= 0 && who.trip() == this.trip) {
            who.stop();
        }

        if (this.goals2 != null) {
            who.level().destroyBlockProgress(who.getId(), this.goals2, -1);
        }

        if (this.opens != null) {
            Box.close(who.level(), this.opens);
            this.opens = null;
        }

        if (this.step2 == Blocks.Step.NEARBY && this.you != null && who.tasks().pushesOut() instanceof Follow) {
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

    static BlockPos chestHome(BoryaEntity who, ServerLevel world3, HomeMemory.Home home, boolean placed2) {
        int cx = Mth.floor(home.x());
        int cz = Mth.floor(home.z());
        BlockPos best2 = null;
        double nearest = Double.MAX_VALUE;

        for (BlockPos p : BlockPos.betweenClosed(cx - 24, home.lower() - 1, cz - 24, cx + 24, home.top() + 1, cz + 24)) {
            if (world3.isLoaded(p) && world3.getBlockState(p).getBlock() instanceof ChestBlock && !Box.trapped(world3, p) && BoryaBed.inHome(home, p)) {
                double d = who.distanceToSqr(Vec3.atCenterOf(p));
                if (!(d >= nearest)) {
                    Container boxN = Box.at(world3, p);
                    if (boxN != null && (placed2 ? placeExists(boxN) : Box.has(boxN, BoryaSack::block))) {
                        best2 = p.immutable();
                        nearest = d;
                    }
                }
            }
        }

        return best2;
    }

    private static boolean placeExists(Container boxN) {
        for (int i = 0; i < boxN.getContainerSize(); i++) {
            ItemStack s = boxN.getItem(i);
            if (s.isEmpty() || BoryaSack.block(s) && s.getCount() < s.getMaxStackSize()) {
                return true;
            }
        }

        return false;
    }

    private void byChest(BoryaEntity who, ServerLevel world3, long now2) {
        if (this.chest == null || !(world3.getBlockState(this.chest).getBlock() instanceof ChestBlock)) {
            this.ended = true;
        } else if (this.byChest) {
            Gaze.eye3(who, Vec3.atCenterOf(this.chest));
            if (now2 >= this.pauseTo) {
                if (!this.movedOver) {
                    Container boxN = Box.at(world3, this.chest);
                    if (boxN != null && who.bag() instanceof BoryaSack sack) {
                        int howMany = this.step2 == Blocks.Step.TAKE
                            ? take2(boxN, sack, 128 - BlockStock.all2(who))
                            : placed2(sack, boxN, BlockStock.all2(who) - 128);
                        McFriend.LOGGER
                            .info(
                                "Боря: блоки — {} {} шт., блоков {}",
                                new Object[]{this.step2 == Blocks.Step.TAKE ? "взял из сундука" : "положил в сундук", howMany, BlockStock.all2(who)}
                            );
                    }

                    who.swing(InteractionHand.MAIN_HAND);
                    this.movedOver = true;
                    this.pauseTo = now2 + 10L;
                } else {
                    Box.close(world3, this.chest);
                    this.opens = null;
                    this.ended = true;
                }
            }
        } else if (this.alongWillReach(who, this.chest, 1.8)) {
            who.stop();
            this.trip = -1;
            Box.open(world3, this.chest);
            this.opens = this.chest;
            Gaze.eye3(who, Vec3.atCenterOf(this.chest));
            this.byChest = true;
            this.pauseTo = now2 + 10L;
        } else {
            if (now2 - this.stepWith > this.willReach || this.notLeftPlace >= 3) {
                McFriend.LOGGER.info("Боря: блоки — до сундука {} не дошёл", this.chest.toShortString());
                this.ended = true;
            }
        }
    }

    private static int take2(Container boxN, BoryaSack sack, int must) {
        int take = 0;

        for (int i = 0; i < boxN.getContainerSize() && take < must; i++) {
            ItemStack s = boxN.getItem(i);
            if (BoryaSack.block(s)) {
                int n = Math.min(s.getCount(), must - take);
                ItemStack parts2 = s.copyWithCount(n);
                ItemStack rem = sack.addItem(parts2);
                int lay = n - rem.getCount();
                s.shrink(lay);
                take += lay;
                if (s.isEmpty()) {
                    boxN.setItem(i, ItemStack.EMPTY);
                }

                if (lay < n) {
                    break;
                }
            }
        }

        boxN.setChanged();
        sack.collectMoreBlock();
        return take;
    }

    private static int placed2(BoryaSack sack, Container boxN, int excess) {
        int placed = 0;

        for (int i = 0; i < 27 && placed < excess; i++) {
            ItemStack s = sack.getItem(i);
            if (BoryaSack.block(s)) {
                int n = Math.min(s.getCount(), excess - placed);
                ItemStack parts2 = s.copyWithCount(n);
                int lay = n - inBoxN(boxN, parts2).getCount();
                s.shrink(lay);
                placed += lay;
                if (s.isEmpty()) {
                    sack.setItem(i, ItemStack.EMPTY);
                }

                if (lay < n) {
                    break;
                }
            }
        }

        sack.setChanged();
        boxN.setChanged();
        return placed;
    }

    private static ItemStack inBoxN(Container boxN, ItemStack s) {
        for (int i = 0; i < boxN.getContainerSize() && !s.isEmpty(); i++) {
            ItemStack there2 = boxN.getItem(i);
            if (!there2.isEmpty() && ItemStack.isSameItemSameComponents(there2, s) && there2.getCount() < there2.getMaxStackSize() && boxN.canPlaceItem(i, s)) {
                int n = Math.min(there2.getMaxStackSize() - there2.getCount(), s.getCount());
                there2.grow(n);
                s.shrink(n);
            }
        }

        for (int i = 0; i < boxN.getContainerSize() && !s.isEmpty(); i++) {
            if (boxN.getItem(i).isEmpty() && boxN.canPlaceItem(i, s)) {
                boxN.setItem(i, s.copy());
                s.setCount(0);
            }
        }

        return s;
    }

    private void digOnPrepPlace(BoryaEntity who, ServerLevel world3, long now2) {
        if (this.pit == null) {
            this.ended = true;
        } else {
            if (!this.arrivedHe) {
                double to = Math.hypot(who.getX() - (this.pit.center.getX() + 0.5), who.getZ() - (this.pit.center.getZ() + 0.5));
                if (to > this.pit.radius + 3.0) {
                    if (!this.alongWillReach(who, this.pit.center.above(), this.pit.radius + 2.0) && (now2 - this.stepWith > this.willReach || this.notLeftPlace >= 3)) {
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
    }

    private void dig2(BoryaEntity who, ServerLevel world3, long now2, HomeMemory.Home home) {
        if (this.pit == null) {
            this.ended = true;
        } else {
            if (this.goals2 != null && !BlockStock.Pit.mayDig(world3, this.goals2, home, this.you)) {
                world3.destroyBlockProgress(who.getId(), this.goals2, -1);
                this.newName();
            }

            if (this.goals2 == null) {
                if (!who.onGround()) {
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
            if (who.onGround() && tookOut(world3, who.position(), who.getEyePosition(), b)) {
                if (this.trip >= 0 && who.trip() == this.trip) {
                    who.stop();
                }

                this.trip = -1;
                who.digDoes();
                if (Burrow.diggingOut(who, world3, b, this)) {
                    this.diggingOut++;
                    this.diggingOutIn = now2;
                    this.newName();
                }
            } else if (this.trip < 0 || who.trip() != this.trip || now2 >= this.goTo) {
                if (this.became != null) {
                    if (this.trip >= 0 && who.trip() == this.trip) {
                        who.stop();
                    }

                    this.notBecame.add(this.became);
                    this.place++;
                }

                this.trip = -1;
                this.became = this.place < 3 ? this.place3(world3, who, b) : null;
                if (this.became == null) {
                    this.pit.skipped.add(b.asLong());
                    this.newName();
                } else {
                    who.building3(false);
                    who.swimming(false);
                    who.hurry(false);
                    if (who.sendTo(this.became)) {
                        this.trip = who.trip();
                    }

                    this.goTo = now2 + 400L;
                }
            }
        }
    }

    private void bad(BoryaEntity who) {
        if (this.step2 == Blocks.Step.DIG) {
            who.stockBlock().badPlace2();
        } else if (this.step2 == Blocks.Step.ENTRANCE) {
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
        double dx = who.getX() - (whereTo.getX() + 0.5);
        double dz = who.getZ() - (whereTo.getZ() + 0.5);
        if (Math.hypot(dx, dz) <= nearest && Math.abs(who.getY() - whereTo.getY()) < 2.5) {
            return true;
        }

        boolean go2 = this.trip >= 0 && who.trip() == this.trip;
        boolean went = this.sentOff == null || this.sentOff.distSqr(whereTo) > 9.0;
        long now2 = who.level().getGameTime();
        if ((!go2 || went) && now2 >= this.goNotEarly) {
            double far = Math.hypot(dx, dz);
            if (!go2 && !went && this.trip >= 0 && far > this.farSentOff - 1.0) {
                this.notLeftPlace++;
            }

            who.swimming(true);
            who.building3(who.existsThanBuilding());
            who.digBehindBlock(true);
            who.hurry(far > 16.0);
            if (who.sendTo(whereTo)) {
                this.trip = who.trip();
                this.sentOff = whereTo.immutable();
            } else {
                this.notLeftPlace++;
            }

            this.farSentOff = far;
            this.goNotEarly = now2 + 20L;
        }

        return false;
    }

    private BlockPos place3(ServerLevel world3, BoryaEntity who, BlockPos b) {
        double growth = who.getBbHeight();
        double eye2 = who.getEyeHeight();
        BlockPos best = null;
        double nearest = Double.MAX_VALUE;

        for (int dx = -4; dx <= 4; dx++) {
            for (int dz = -4; dz <= 4; dz++) {
                for (int dy = -3; dy <= 2; dy++) {
                    BlockPos m = b.offset(dx, dy, dz);
                    if (!this.notBecame.contains(m) && world3.hasChunkAt(m) && !Terrain.wet(world3, m) && Terrain.standable(world3, m, growth)) {
                        Vec3 feet = Vec3.atBottomCenterOf(m);
                        if (tookOut(world3, feet, feet.add(0.0, eye2, 0.0), b)) {
                            double d3 = who.position().distanceToSqr(feet);
                            if (d3 < nearest) {
                                nearest = d3;
                                best = m;
                            }
                        }
                    }
                }
            }
        }

        return best;
    }

    static boolean tookOut(ServerLevel world3, Vec3 feet, Vec3 eye2, BlockPos b) {
        if (eye2.distanceTo(Vec3.atCenterOf(b)) > 4.5) {
            return false;
        } else {
            return BlockPos.containing(feet.x, feet.y - 0.01, feet.z).equals(b) ? true : saw22(world3, eye2, b);
        }
    }

    private static boolean saw22(ServerLevel world3, Vec3 eye2, BlockPos b) {
        double[] toward = new double[]{0.05, 0.5, 0.95};

        for (double x : toward) {
            for (double y : toward) {
                for (double z : toward) {
                    if ((x == 0.5 ? 0 : 1) + (y == 0.5 ? 0 : 1) + (z == 0.5 ? 0 : 1) != 2) {
                        Vec3 point = new Vec3(b.getX() + x, b.getY() + y, b.getZ() + z);
                        BlockHitResult ray = world3.clip(new ClipContext(eye2, point, Block.COLLIDER, Fluid.NONE, CollisionContext.empty()));
                        if (ray.getType() == Type.MISS || ray.getBlockPos().equals(b)) {
                            return true;
                        }
                    }
                }
            }
        }

        return false;
    }

    private enum Step {
        TAKE,
        PLACED,
        DIG,
        NEARBY,
        ENTRANCE;
    }
}
