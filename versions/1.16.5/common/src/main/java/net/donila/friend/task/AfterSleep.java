/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.task;
import net.minecraft.util.math.Vec3d;
import net.donila.friend.shim.Stacks;

import java.util.Locale;
import net.donila.friend.McFriend;
import net.donila.friend.drop.Toss;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.talk.Lines;
import net.donila.friend.talk.Remark;
import net.donila.friend.task.Gaze;
import net.donila.friend.task.Spots;
import net.donila.friend.task.Task;
import net.donila.friend.task.Teleport;
import net.donila.friend.task.Pickaxe;
import net.donila.friend.task.Parcel;
import net.minecraft.block.BedBlock;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.enums.BedPart;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.inventory.Inventory;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.item.BedItem;
import net.minecraft.item.ItemConvertible;
import net.minecraft.item.ItemStack;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.state.property.Property;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;

public final class AfterSleep
implements Task {
    static final int RANK = 12;
    static final double NEAREST = 3.0;
    static final int ON_FOOT = 300;
    static final long ALIVE = 2400L;
    static final double BEHIND_BACK_N = 6.0;
    private PlayerEntity you;
    private int with;
    private final Parcel parcel = new Parcel();
    private int trip = -1;
    private boolean ended;
    private boolean inHand;

    @Override
    public String name() {
        return "после сна в шахте";
    }

    @Override
    public String doing() {
        return "несёт тебе кровать";
    }

    @Override
    public int rank() {
        return 12;
    }

    @Override
    public boolean claims(BoryaEntity who) {
        boolean woke;
        World world;
        if (who.tasks().current() == this) {
            return !this.ended;
        }
        if (who.isSleeping() || who.inFaint() || !((world = who.getEntityWorld()) instanceof ServerWorld)) {
            return false;
        }
        ServerWorld world3 = (ServerWorld)world;
        Pickaxe toward = who.pickaxe();
        boolean bl = woke = toward.wokeIn >= 0L && world3.getTime() - toward.wokeIn <= 2400L;
        if (!woke && toward.wokeIn >= 0L) {
            toward.wokeIn = -1L;
        }
        return (toward.carryBed && AfterSleep.existsBed(who) || woke) && Pickaxe.you(world3, who, 512.0) != null;
    }

    @Override
    public void begin(BoryaEntity who) {
        this.ended = false;
        this.with = who.age;
        this.parcel.reset();
        this.trip = -1;
        this.inHand = false;
        World world = who.getEntityWorld();
        if (!(world instanceof ServerWorld)) {
            this.ended = true;
            return;
        }
        ServerWorld world3 = (ServerWorld)world;
        Pickaxe toward = who.pickaxe();
        this.you = Pickaxe.you(world3, who, 512.0);
        if (!toward.carryBed) {
            toward.wokeIn = -1L;
            if (toward.youWasThere || this.you == null) {
                if (this.you != null) {
                    Remark.say2(who, Lines.DREAM_YOU_THERE, null);
                }
                McFriend.LOGGER.info("Боря: сон в шахте — проснулся, ты рядом: кровать оставил");
                this.ended = true;
                return;
            }
            if (!this.tookOff(who, world3, toward.bedAfterSleep)) {
                McFriend.LOGGER.info("Боря: сон в шахте — проснулся, тебя нет, а кровати уже нет: иду к тебе");
                this.ended = true;
                return;
            }
            toward.carryBed = true;
        }
        this.show2(who);
        McFriend.LOGGER.info("Боря: сон в шахте — несу тебе кровать, ты в {} бл", String.format(Locale.ROOT, "%.0f", Float.valueOf(who.distanceTo((Entity)this.you))));
        if ((double)who.distanceTo((Entity)this.you) > 60.0) {
            this.transfer(who);
        }
    }

    static boolean existsBed(BoryaEntity who) {
        for (int i = 0; i < who.bag().size(); ++i) {
            if (!(who.bag().getStack(i).getItem() instanceof BedItem)) continue;
            return true;
        }
        return false;
    }

    static BlockPos headboard(BlockPos where, BlockState s) {
        return s.get((Property)BedBlock.PART) == BedPart.HEAD ? where.toImmutable() : where.offset((Direction)s.get((Property)BedBlock.FACING)).toImmutable();
    }

    private boolean tookOff(BoryaEntity who, ServerWorld world3, BlockPos where) {
        SimpleInventory sack;
        if (where == null || !(world3.getBlockState(where).getBlock() instanceof BedBlock)) {
            return false;
        }
        BlockState s = world3.getBlockState(where);
        BlockPos head = AfterSleep.headboard(where, s);
        BlockState b = world3.getBlockState(head);
        if (!(b.getBlock() instanceof BedBlock) || head.equals(who.bed().where())) {
            return false;
        }
        ItemStack bed = new ItemStack((ItemConvertible)b.getBlock());
        Inventory inventory = who.bag();
        if (!(inventory instanceof SimpleInventory) || !(sack = (SimpleInventory)inventory).canInsert(bed)) {
            return false;
        }
        BlockPos feet = head.offset(((Direction)b.get((Property)BedBlock.FACING)).getOpposite());
        BlockState n2 = world3.getBlockState(feet);
        who.swingHand(Hand.MAIN_HAND);
        world3.breakBlock(head, false, (Entity)who);
        if (n2.getBlock() instanceof BedBlock) {
            world3.syncWorldEvent(2001, feet, Block.getRawIdFromState((BlockState)n2));
            if (world3.getBlockState(feet).getBlock() instanceof BedBlock) {
                world3.removeBlock(feet, false);
            }
        }
        sack.addStack(bed);
        McFriend.LOGGER.info("Боря: сон в шахте — снял кровать {}, несу тебе", head.toShortString());
        return true;
    }

    private void show2(BoryaEntity who) {
        for (int i = 0; i < who.bag().size(); ++i) {
            ItemStack s = who.bag().getStack(i);
            if (!(s.getItem() instanceof BedItem)) continue;
            who.equipStack(EquipmentSlot.OFFHAND, Stacks.copyWithCount(s, 1));
            who.setEquipmentDropChance(EquipmentSlot.OFFHAND, 0.0f);
            this.inHand = true;
            return;
        }
    }

    private void byTake(BoryaEntity who) {
        if (this.inHand && who.getOffHandStack().getItem() instanceof BedItem) {
            who.equipStack(EquipmentSlot.OFFHAND, ItemStack.EMPTY);
            who.setEquipmentDropChance(EquipmentSlot.OFFHAND, 0.085f);
        }
        this.inHand = false;
    }

    @Override
    public void tick(BoryaEntity who) {
        if (this.ended || this.you == null) {
            return;
        }
        if (!this.you.isAlive()) {
            this.ended = true;
            return;
        }
        if ((double)who.distanceTo((Entity)this.you) <= 3.0) {
            who.stop();
            Gaze.at((MobEntity)who, new Vec3d(this.you.getX(), this.you.getEyeY(), this.you.getZ()));
            Remark.say2(who, Lines.DREAM_YOU_NOT_FAR, null);
            this.threw2(who);
            return;
        }
        if ((who.age - this.with > 300 || (double)who.distanceTo((Entity)this.you) > 60.0) && this.transfer(who)) {
            return;
        }
        if (this.parcel.timeTo(who, this.you.getPos(), 2.0)) {
            BlockPos toward = Spots.near((BlockView)who.getEntityWorld(), Spots.of(who.getEntityWorld()), this.you.getBlockPos(), 1, 2, 2, 2, who.getBlockPos(), who.getHeight());
            this.parcel.towardYouDat(who, toward != null ? toward : this.you.getBlockPos(), this.you.getPos(), 2.0);
            this.trip = who.trip();
        }
    }

    private boolean transfer(BoryaEntity who) {
        if (!Teleport.behindBackN(who, this.you, 6.0) && !Teleport.alongNearest(who, this.you)) {
            return false;
        }
        Gaze.at((MobEntity)who, new Vec3d(this.you.getX(), this.you.getEyeY(), this.you.getZ()));
        Remark.say2(who, Lines.DREAM_ONE_FAR, null);
        this.threw2(who);
        McFriend.LOGGER.info("Боря: сон в шахте — проснулся один, ты далеко: перенёсся к тебе с кроватью");
        return true;
    }

    private void threw2(BoryaEntity who) {
        this.byTake(who);
        for (int i = 0; i < who.bag().size(); ++i) {
            ItemStack s = who.bag().getStack(i);
            if (!(s.getItem() instanceof BedItem)) continue;
            ItemStack one = s.split(1);
            who.bag().setStack(i, s.isEmpty() ? ItemStack.EMPTY : s);
            ItemEntity lying = Toss.underFeet((LivingEntity)who, one, this.you.getPos());
            McFriend.LOGGER.info("Боря: сон в шахте — кинул тебе кровать {}", (lying == null ? "(не вышло)" : lying.getBlockPos().toShortString()));
            break;
        }
        who.pickaxe().carryBed = false;
        this.ended = true;
    }

    @Override
    public boolean done(BoryaEntity who) {
        return this.ended;
    }

    @Override
    public void end(BoryaEntity who) {
        if (this.trip >= 0 && who.trip() == this.trip) {
            who.stop();
        }
        this.byTake(who);
        Gaze.release2(who, this.you != null ? new Vec3d(this.you.getX(), this.you.getEyeY(), this.you.getZ()) : null);
        this.you = null;
        this.trip = -1;
    }
}

