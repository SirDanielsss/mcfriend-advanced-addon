/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.task;
import net.donila.friend.shim.Stacks;

import java.util.LinkedHashMap;
import java.util.Map;
import net.donila.friend.McFriend;
import net.donila.friend.box.Box;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.home.BoryaBed;
import net.donila.friend.home.HomeMemory;
import net.donila.friend.task.Gaze;
import net.donila.friend.task.HomeIdle;
import net.donila.friend.task.NothingToDo;
import net.donila.friend.task.Task;
import net.donila.friend.task.IronThings;
import net.donila.friend.task.Pickaxe;
import net.donila.friend.task.Underground;
import net.minecraft.block.ChestBlock;
import net.minecraft.block.entity.HopperBlockEntity;
import net.minecraft.inventory.Inventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.Vec3i;
import net.minecraft.world.World;

public final class OreIntoChest
implements Task {
    static final int RANK = 1;
    static final int LOOK_EVERY = 40;
    static final int NO_CHEST = 200;
    static final double FAR = 64.0;
    static final int WILL_REACH = 1200;
    static final int BY_CHEST = 10;
    static final int CHEST = 4;
    private BlockPos decision;
    private long lookIn = -4611686018427387904L;
    private boolean ended;
    private BlockPos chest;
    private BlockPos opens;
    private int step2;
    private long pauseTo;
    private long with;
    private int trip = -1;
    private int sentOffIn = -1073741824;
    private int chest2;
    private int placed;

    @Override
    public String name() {
        return "кладёт руду в сундук";
    }

    @Override
    public String doing() {
        return this.chest == null ? "" : "сундук " + this.chest.toShortString();
    }

    @Override
    public int rank() {
        return 1;
    }

    @Override
    public boolean claims(BoryaEntity who) {
        World world;
        if (who.tasks().current() == this) {
            return !this.ended;
        }
        if (!Pickaxe.can() || who.ordered() || who.isSleeping() || who.isTouchingWater() || who.inFaint() || !((world = who.getEntityWorld()) instanceof ServerWorld)) {
            return false;
        }
        ServerWorld world3 = (ServerWorld)world;
        Task now2 = who.tasks().current();
        if (now2 != null && !(now2 instanceof NothingToDo) && !(now2 instanceof HomeIdle)) {
            return false;
        }
        long t = world3.getTime();
        if (t - this.lookIn < 40L) {
            return this.decision != null;
        }
        this.lookIn = t;
        this.decision = null;
        if (who.home().home() == null || !who.stockBlock().byOwnHome(who) || OreIntoChest.carry(who).isEmpty()) {
            return false;
        }
        this.decision = OreIntoChest.chest(who, world3);
        if (this.decision == null) {
            this.lookIn = t + 200L;
        }
        return this.decision != null;
    }

    static Map<Item, Integer> carry(BoryaEntity who) {
        LinkedHashMap<Item, Integer> exists = new LinkedHashMap<Item, Integer>();
        Inventory sack = who.bag();
        for (int i = 0; i < sack.size(); ++i) {
            ItemStack s = sack.getStack(i);
            if (!Underground.ore2(s)) continue;
            exists.merge(s.getItem(), s.getCount(), Integer::sum);
        }
        exists.replaceAll((what, n) -> n - who.underGround().your((Item)what));
        exists.values().removeIf(n -> n <= 0);
        IronThings.leftBehindOneself(who, exists);
        return exists;
    }

    static BlockPos chest(BoryaEntity who, ServerWorld world3) {
        HomeMemory.Home home = who.home().home();
        if (home == null || Math.hypot(who.getX() - home.x(), who.getZ() - home.z()) > 88.0) {
            return null;
        }
        Map<Item, Integer> ore = OreIntoChest.carry(who);
        if (ore.isEmpty()) {
            return null;
        }
        int cx = MathHelper.floor((double)home.x());
        int cz = MathHelper.floor((double)home.z());
        BlockPos best2 = null;
        int bestGenus = Integer.MAX_VALUE;
        double nearest = 4096.0;
        for (BlockPos p : BlockPos.iterate((int)(cx - 24), (int)(home.lower() - 1), (int)(cz - 24), (int)(cx + 24), (int)(home.top() + 1), (int)(cz + 24))) {
            int genus;
            Inventory boxN;
            double d;
            if (!world3.canSetBlock(p) || !(world3.getBlockState(p).getBlock() instanceof ChestBlock) || Box.trapped((World)world3, p) || !BoryaBed.inHome(home, p) || (d = who.squaredDistanceTo(Vec3d.ofCenter((Vec3i)p))) > 4096.0 || (boxN = Box.at((World)world3, p)) == null || !OreIntoChest.placeExists(boxN, ore) || (genus = OreIntoChest.genus(boxN, ore)) >= bestGenus && (genus != bestGenus || !(d < nearest))) continue;
            best2 = p.toImmutable();
            bestGenus = genus;
            nearest = d;
        }
        return best2;
    }

    static int genus(Inventory boxN, Map<Item, Integer> ore) {
        int genus = 2;
        for (int i = 0; i < boxN.size(); ++i) {
            ItemStack s = boxN.getStack(i);
            if (s.isEmpty()) continue;
            if (ore.containsKey(s.getItem())) {
                return 0;
            }
            if (!Underground.ore2(s)) continue;
            genus = 1;
        }
        return genus;
    }

    static boolean placeExists(Inventory boxN, Map<Item, Integer> ore) {
        for (int i = 0; i < boxN.size(); ++i) {
            ItemStack s = boxN.getStack(i);
            if (!s.isEmpty() && (!ore.containsKey(s.getItem()) || s.getCount() >= s.getMaxCount())) continue;
            return true;
        }
        return false;
    }

    @Override
    public void begin(BoryaEntity who) {
        this.ended = this.decision == null;
        this.chest = this.decision;
        this.decision = null;
        this.step2 = 0;
        this.with = who.getEntityWorld().getTime();
        this.trip = -1;
        this.sentOffIn = -1073741824;
        this.chest2 = 1;
        this.placed = 0;
        if (!this.ended) {
            McFriend.LOGGER.info("Боря: дома — несу руду в сундук {}: {}", this.chest.toShortString(), OreIntoChest.carry(who));
        }
    }

    @Override
    public void tick(BoryaEntity who) {
        World world;
        if (this.ended || !((world = who.getEntityWorld()) instanceof ServerWorld)) {
            return;
        }
        ServerWorld world3 = (ServerWorld)world;
        long now2 = world3.getTime();
        if (this.chest == null || !(world3.getBlockState(this.chest).getBlock() instanceof ChestBlock)) {
            this.far2(who, world3);
            return;
        }
        if (this.step2 == 0) {
            double dz;
            double dx = who.getX() - ((double)this.chest.getX() + 0.5);
            if (Math.hypot(dx, dz = who.getZ() - ((double)this.chest.getZ() + 0.5)) <= 1.8 && Math.abs(who.getY() - (double)this.chest.getY()) < 2.5) {
                this.stop(who);
                Box.open((World)world3, this.chest);
                this.opens = this.chest;
                Gaze.eye3(who, Vec3d.ofCenter((Vec3i)this.chest));
                this.step2 = 1;
                this.pauseTo = now2 + 10L;
                return;
            }
            if (now2 - this.with > 1200L) {
                McFriend.LOGGER.info("Боря: дома — до сундука {} с рудой не дошёл", this.chest.toShortString());
                this.ended = true;
                return;
            }
            if (who.age - this.sentOffIn >= 20) {
                this.sentOffIn = who.age;
                if (who.WalkTo(this.chest)) {
                    this.trip = who.trip();
                }
            }
            return;
        }
        Gaze.eye3(who, Vec3d.ofCenter((Vec3i)this.chest));
        if (now2 < this.pauseTo) {
            return;
        }
        if (this.step2 == 1) {
            Inventory boxN = Box.at((World)world3, this.chest);
            int n = boxN == null ? 0 : OreIntoChest.placed2(who, boxN);
            this.placed += n;
            McFriend.LOGGER.info("Боря: дома — положил руду в сундук {}: {} шт.", this.chest.toShortString(), n);
            who.swingHand(Hand.MAIN_HAND);
            this.step2 = 2;
            this.pauseTo = now2 + 10L;
            return;
        }
        this.closes2(world3);
        this.far2(who, world3);
    }

    private void far2(BoryaEntity who, ServerWorld world3) {
        this.closes2(world3);
        if (this.chest2 >= 4 || OreIntoChest.carry(who).isEmpty()) {
            this.ended = true;
            return;
        }
        BlockPos other = OreIntoChest.chest(who, world3);
        if (other == null || other.equals(this.chest)) {
            this.ended = true;
            return;
        }
        this.chest = other;
        ++this.chest2;
        this.step2 = 0;
        this.with = world3.getTime();
        this.sentOffIn = -1073741824;
    }

    static int placed2(BoryaEntity who, Inventory boxN) {
        Map<Item, Integer> carry = OreIntoChest.carry(who);
        Inventory sack = who.bag();
        int placed = 0;
        for (int i = 0; i < sack.size(); ++i) {
            ItemStack put;
            ItemStack NOT;
            int howMany;
            int lay;
            Integer may;
            ItemStack s = sack.getStack(i);
            Integer n = may = s.isEmpty() ? null : carry.get(s.getItem());
            if (may == null || may <= 0 || (lay = (howMany = Math.min(may, s.getCount())) - (NOT = HopperBlockEntity.transfer((Inventory)sack, (Inventory)boxN, (ItemStack)(put = Stacks.copyWithCount(s, howMany)), (Direction)Direction.UP)).getCount()) <= 0) continue;
            s.decrement(lay);
            sack.setStack(i, s.isEmpty() ? ItemStack.EMPTY : s);
            carry.put(put.getItem(), may - lay);
            who.pickaxe().fromGave(put.getItem(), lay);
            placed += lay;
        }
        boxN.markDirty();
        sack.markDirty();
        return placed;
    }

    private void stop(BoryaEntity who) {
        if (this.trip >= 0 && who.trip() == this.trip) {
            who.stop();
        }
        this.trip = -1;
    }

    private void closes2(ServerWorld world3) {
        if (this.opens != null) {
            Box.close((World)world3, this.opens);
            this.opens = null;
        }
    }

    @Override
    public boolean done(BoryaEntity who) {
        return this.ended;
    }

    @Override
    public void end(BoryaEntity who) {
        this.stop(who);
        World world = who.getEntityWorld();
        if (world instanceof ServerWorld) {
            ServerWorld world3 = (ServerWorld)world;
            this.closes2(world3);
        }
        this.chest = null;
        this.lookIn = who.getEntityWorld().getTime();
    }
}

