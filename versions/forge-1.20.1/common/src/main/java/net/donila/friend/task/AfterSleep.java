package net.donila.friend.task;

import java.util.Locale;
import net.donila.friend.McFriend;
import net.donila.friend.drop.Toss;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.talk.Lines;
import net.donila.friend.talk.Remark;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BedItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BedPart;

public final class AfterSleep implements Task {
    static final int RANK = 12;
    static final double NEAREST = 3.0;
    static final int ON_FOOT = 300;
    static final long ALIVE = 2400L;
    static final double BEHIND_BACK_N = 6.0;
    private Player you;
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
        if (who.tasks().current() == this) {
            return !this.ended;
        }

        if (!who.isSleeping() && !who.inFaint() && who.level() instanceof ServerLevel world3) {
            Pickaxe toward = who.pickaxe();
            boolean woke = toward.wokeIn >= 0L && world3.getGameTime() - toward.wokeIn <= 2400L;
            if (!woke && toward.wokeIn >= 0L) {
                toward.wokeIn = -1L;
            }

            return (toward.carryBed && existsBed(who) || woke) && Pickaxe.you(world3, who, 512.0) != null;
        } else {
            return false;
        }
    }

    @Override
    public void begin(BoryaEntity who) {
        this.ended = false;
        this.with = who.tickCount;
        this.parcel.reset();
        this.trip = -1;
        this.inHand = false;
        if (!(who.level() instanceof ServerLevel world3)) {
            this.ended = true;
        } else {
            Pickaxe var4 = who.pickaxe();
            this.you = Pickaxe.you(world3, who, 512.0);
            if (!var4.carryBed) {
                var4.wokeIn = -1L;
                if (var4.youWasThere || this.you == null) {
                    if (this.you != null) {
                        Remark.say2(who, Lines.DREAM_YOU_THERE, null);
                    }

                    McFriend.LOGGER.info("Боря: сон в шахте — проснулся, ты рядом: кровать оставил");
                    this.ended = true;
                    return;
                }

                if (!this.tookOff(who, world3, var4.bedAfterSleep)) {
                    McFriend.LOGGER.info("Боря: сон в шахте — проснулся, тебя нет, а кровати уже нет: иду к тебе");
                    this.ended = true;
                    return;
                }

                var4.carryBed = true;
            }

            this.show2(who);
            McFriend.LOGGER.info("Боря: сон в шахте — несу тебе кровать, ты в {} бл", String.format(Locale.ROOT, "%.0f", who.distanceTo(this.you)));
            if (who.distanceTo(this.you) > 60.0) {
                this.transfer(who);
            }
        }
    }

    static boolean existsBed(BoryaEntity who) {
        for (int i = 0; i < who.bag().getContainerSize(); i++) {
            if (who.bag().getItem(i).getItem() instanceof BedItem) {
                return true;
            }
        }

        return false;
    }

    static BlockPos headboard(BlockPos where, BlockState s) {
        return s.getValue(BedBlock.PART) == BedPart.HEAD ? where.immutable() : where.relative((Direction)s.getValue(BedBlock.FACING)).immutable();
    }

    private boolean tookOff(BoryaEntity who, ServerLevel world3, BlockPos where) {
        if (where != null && world3.getBlockState(where).getBlock() instanceof BedBlock) {
            BlockState s = world3.getBlockState(where);
            BlockPos head = headboard(where, s);
            BlockState b = world3.getBlockState(head);
            if (b.getBlock() instanceof BedBlock && !head.equals(who.bed().where())) {
                ItemStack bed = new ItemStack(b.getBlock());
                if (who.bag() instanceof SimpleContainer sack && sack.canAddItem(bed)) {
                    BlockPos feet = head.relative(((Direction)b.getValue(BedBlock.FACING)).getOpposite());
                    BlockState n2 = world3.getBlockState(feet);
                    who.swing(InteractionHand.MAIN_HAND);
                    world3.destroyBlock(head, false, who);
                    if (n2.getBlock() instanceof BedBlock) {
                        world3.levelEvent(2001, feet, Block.getId(n2));
                        if (world3.getBlockState(feet).getBlock() instanceof BedBlock) {
                            world3.removeBlock(feet, false);
                        }
                    }

                    sack.addItem(bed);
                    McFriend.LOGGER.info("Боря: сон в шахте — снял кровать {}, несу тебе", head.toShortString());
                    return true;
                } else {
                    return false;
                }
            } else {
                return false;
            }
        } else {
            return false;
        }
    }

    private void show2(BoryaEntity who) {
        for (int i = 0; i < who.bag().getContainerSize(); i++) {
            ItemStack s = who.bag().getItem(i);
            if (s.getItem() instanceof BedItem) {
                who.setItemSlot(EquipmentSlot.OFFHAND, s.copyWithCount(1));
                who.setDropChance(EquipmentSlot.OFFHAND, 0.0F);
                this.inHand = true;
                return;
            }
        }
    }

    private void byTake(BoryaEntity who) {
        if (this.inHand && who.getOffhandItem().getItem() instanceof BedItem) {
            who.setItemSlot(EquipmentSlot.OFFHAND, ItemStack.EMPTY);
            who.setDropChance(EquipmentSlot.OFFHAND, 0.085F);
        }

        this.inHand = false;
    }

    @Override
    public void tick(BoryaEntity who) {
        if (!this.ended && this.you != null) {
            if (!this.you.isAlive()) {
                this.ended = true;
            } else if (who.distanceTo(this.you) <= 3.0) {
                who.stop();
                Gaze.at(who, this.you.getEyePosition());
                Remark.say2(who, Lines.DREAM_YOU_NOT_FAR, null);
                this.threw2(who);
            } else if (who.tickCount - this.with <= 300 && !(who.distanceTo(this.you) > 60.0) || !this.transfer(who)) {
                if (this.parcel.timeTo(who, this.you.position(), 2.0)) {
                    BlockPos toward = Spots.near(who.level(), Spots.of(who.level()), this.you.blockPosition(), 1, 2, 2, 2, who.blockPosition(), who.getBbHeight());
                    this.parcel.towardYouDat(who, toward != null ? toward : this.you.blockPosition(), this.you.position(), 2.0);
                    this.trip = who.trip();
                }
            }
        }
    }

    private boolean transfer(BoryaEntity who) {
        if (!Teleport.behindBackN(who, this.you, 6.0) && !Teleport.alongNearest(who, this.you)) {
            return false;
        }

        Gaze.at(who, this.you.getEyePosition());
        Remark.say2(who, Lines.DREAM_ONE_FAR, null);
        this.threw2(who);
        McFriend.LOGGER.info("Боря: сон в шахте — проснулся один, ты далеко: перенёсся к тебе с кроватью");
        return true;
    }

    private void threw2(BoryaEntity who) {
        this.byTake(who);

        for (int i = 0; i < who.bag().getContainerSize(); i++) {
            ItemStack s = who.bag().getItem(i);
            if (s.getItem() instanceof BedItem) {
                ItemStack one = s.split(1);
                who.bag().setItem(i, s.isEmpty() ? ItemStack.EMPTY : s);
                ItemEntity lying = Toss.underFeet(who, one, this.you.position());
                McFriend.LOGGER.info("Боря: сон в шахте — кинул тебе кровать {}", lying == null ? "(не вышло)" : lying.blockPosition().toShortString());
                break;
            }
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
        Gaze.release2(who, this.you != null ? this.you.getEyePosition() : null);
        this.you = null;
        this.trip = -1;
    }
}
