/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.entity;
import net.minecraft.item.PickaxeItem;

import java.util.EnumSet;
import net.donila.friend.entity.FriendEntity;
import net.donila.friend.perception.Eyes;
import net.minecraft.block.BlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.item.ItemStack;
import net.minecraft.particle.BlockStateParticleEffect;
import net.minecraft.particle.ParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.tag.ItemTags;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.BlockSoundGroup;
import net.minecraft.sound.SoundCategory;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.Vec3i;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;

public class MineGoal
extends Goal {
    static final double REACH = 3.2;
    private static final int SWING_TICKS = 6;
    private static final int GIVE_UP_TICKS = 100;
    private final FriendEntity friend;
    private BlockPos target;
    private double progress;
    private int walkedTicks;
    private int sinceSwing;

    public MineGoal(FriendEntity friend) {
        this.friend = friend;
        this.setControls(EnumSet.of(Goal.Control.MOVE, Goal.Control.LOOK));
    }

    public boolean canStart() {
        if (!this.friend.hasPickaxe()) {
            return false;
        }
        BlockPos wanted = this.friend.getMiningTarget();
        if (wanted == null) {
            return false;
        }
        if (!this.friend.canWalkTo(wanted)) {
            this.friend.forgetMiningTarget(wanted);
            return false;
        }
        return true;
    }

    public boolean shouldContinue() {
        if (this.target == null || !this.friend.hasPickaxe()) {
            return false;
        }
        if (!Eyes.isOre(this.friend.getEntityWorld().getBlockState(this.target))) {
            return false;
        }
        return this.walkedTicks < 100;
    }

    public void start() {
        this.target = this.friend.getMiningTarget();
        this.progress = 0.0;
        this.walkedTicks = 0;
        this.sinceSwing = 0;
    }

    public void stop() {
        this.clearCracks();
        if (this.target != null && this.walkedTicks >= 100) {
            this.friend.forgetMiningTarget(this.target);
        }
        this.target = null;
        this.friend.getNavigation().stop();
    }

    public boolean shouldRunEveryTick() {
        return true;
    }

    public void tick() {
        if (this.target == null) {
            return;
        }
        Vec3d centre = Vec3d.ofCenter((Vec3i)this.target);
        this.friend.getLookControl().lookAt(centre.x, centre.y, centre.z);
        double distance = new Vec3d(this.friend.getX(), this.friend.getEyeY(), this.friend.getZ()).distanceTo(centre);
        if (distance > 3.2) {
            double toCurrent;
            BlockPos current = this.friend.getMiningTarget();
            if (current != null && !current.equals(this.target) && (toCurrent = new Vec3d(this.friend.getX(), this.friend.getEyeY(), this.friend.getZ()).distanceTo(Vec3d.ofCenter((Vec3i)current))) < distance) {
                this.clearCracks();
                this.target = current;
                this.progress = 0.0;
                this.walkedTicks = 0;
                this.friend.getNavigation().stop();
                return;
            }
            ++this.walkedTicks;
            this.progress = 0.0;
            this.clearCracks();
            if (this.friend.getNavigation().isNearPathStartPos()) {
                this.friend.forgetMiningTarget(this.target);
                this.target = null;
                return;
            }
            if (this.friend.getNavigation().isIdle()) {
                this.friend.getNavigation().startMovingTo(centre.x, centre.y, centre.z, 1.0);
            }
            return;
        }
        this.friend.getNavigation().stop();
        BlockState state = this.friend.getEntityWorld().getBlockState(this.target);
        if (++this.sinceSwing >= 6) {
            this.sinceSwing = 0;
            this.friend.swingHand(Hand.MAIN_HAND);
            BlockSoundGroup sound = state.getSoundGroup();
            this.friend.getEntityWorld().playSound(null, this.target, sound.getHitSound(), SoundCategory.BLOCKS, (sound.getVolume() + 1.0f) / 8.0f, sound.getPitch() * 0.5f);
            this.spitChips(state);
        }
        this.progress += this.stepFor(state);
        this.friend.getEntityWorld().setBlockBreakingInfo(this.friend.getEntityId(), this.target, Math.min(9, (int)(this.progress * 10.0)));
        if (this.progress >= 1.0) {
            this.friend.getEntityWorld().breakBlock(this.target, true, (Entity)this.friend);
            this.friend.onMined(this.target);
            this.clearCracks();
            this.target = null;
        }
    }

    private double stepFor(BlockState state) {
        float hardness = state.getHardness((BlockView)this.friend.getEntityWorld(), this.target);
        if (hardness < 0.0f) {
            return 0.0;
        }
        if (hardness == 0.0f) {
            return 1.0;
        }
        ItemStack tool = this.friend.getEquippedStack(EquipmentSlot.MAINHAND);
        float speed = tool.getMiningSpeedMultiplier(state);
        boolean right = tool.isSuitableFor(state);
        return (double)(speed / hardness) / (right ? 30.0 : 100.0);
    }

    private void spitChips(BlockState state) {
        World world = this.friend.getEntityWorld();
        if (!(world instanceof ServerWorld)) {
            return;
        }
        ServerWorld level = (ServerWorld)world;
        Vec3d centre = Vec3d.ofCenter((Vec3i)this.target);
        Vec3d toFriend = new Vec3d(this.friend.getX(), this.friend.getEyeY(), this.friend.getZ()).subtract(centre);
        Direction face = Direction.getFacing((double)toFriend.x, (double)toFriend.y, (double)toFriend.z);
        Vec3d spot = centre.add((double)face.getOffsetX() * 0.55, (double)face.getOffsetY() * 0.55, (double)face.getOffsetZ() * 0.55);
        level.spawnParticles((ParticleEffect)new BlockStateParticleEffect(ParticleTypes.BLOCK, state), spot.x, spot.y, spot.z, 6, 0.12, 0.12, 0.12, 0.02);
    }

    private void clearCracks() {
        if (this.target != null) {
            this.friend.getEntityWorld().setBlockBreakingInfo(this.friend.getEntityId(), this.target, -1);
        }
    }

    public static boolean isPickaxe(ItemStack stack) {
        return stack.getItem() instanceof PickaxeItem;
    }
}

