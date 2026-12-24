package net.donila.friend.entity;

import java.util.EnumSet;
import net.donila.friend.perception.Eyes;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

public class MineGoal extends Goal {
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
        this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }

    public boolean canUse() {
        if (!this.friend.hasPickaxe()) {
            return false;
        } else {
            BlockPos wanted = this.friend.getMiningTarget();
            if (wanted == null) {
                return false;
            } else if (!this.friend.canWalkTo(wanted)) {
                this.friend.forgetMiningTarget(wanted);
                return false;
            } else {
                return true;
            }
        }
    }

    public boolean canContinueToUse() {
        if (this.target != null && this.friend.hasPickaxe()) {
            return !Eyes.isOre(this.friend.level().getBlockState(this.target)) ? false : this.walkedTicks < 100;
        } else {
            return false;
        }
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

    public boolean requiresUpdateEveryTick() {
        return true;
    }

    public void tick() {
        if (this.target != null) {
            Vec3 centre = Vec3.atCenterOf(this.target);
            this.friend.getLookControl().setLookAt(centre.x, centre.y, centre.z);
            double distance = this.friend.getEyePosition().distanceTo(centre);
            if (distance > 3.2) {
                BlockPos current = this.friend.getMiningTarget();
                if (current != null && !current.equals(this.target)) {
                    double toCurrent = this.friend.getEyePosition().distanceTo(Vec3.atCenterOf(current));
                    if (toCurrent < distance) {
                        this.clearCracks();
                        this.target = current;
                        this.progress = 0.0;
                        this.walkedTicks = 0;
                        this.friend.getNavigation().stop();
                        return;
                    }
                }

                this.walkedTicks++;
                this.progress = 0.0;
                this.clearCracks();
                if (this.friend.getNavigation().isStuck()) {
                    this.friend.forgetMiningTarget(this.target);
                    this.target = null;
                } else {
                    if (this.friend.getNavigation().isDone()) {
                        this.friend.getNavigation().moveTo(centre.x, centre.y, centre.z, 1.0);
                    }
                }
            } else {
                this.friend.getNavigation().stop();
                BlockState state = this.friend.level().getBlockState(this.target);
                if (++this.sinceSwing >= 6) {
                    this.sinceSwing = 0;
                    this.friend.swing(InteractionHand.MAIN_HAND);
                    SoundType sound = state.getSoundType();
                    this.friend
                        .level()
                        .playSound(null, this.target, sound.getHitSound(), SoundSource.BLOCKS, (sound.getVolume() + 1.0F) / 8.0F, sound.getPitch() * 0.5F);
                    this.spitChips(state);
                }

                this.progress = this.progress + this.stepFor(state);
                this.friend.level().destroyBlockProgress(this.friend.getId(), this.target, Math.min(9, (int)(this.progress * 10.0)));
                if (this.progress >= 1.0) {
                    this.friend.level().destroyBlock(this.target, true, this.friend);
                    this.friend.onMined(this.target);
                    this.clearCracks();
                    this.target = null;
                }
            }
        }
    }

    private double stepFor(BlockState state) {
        float hardness = state.getDestroySpeed(this.friend.level(), this.target);
        if (hardness < 0.0F) {
            return 0.0;
        }

        if (hardness == 0.0F) {
            return 1.0;
        }

        ItemStack tool = this.friend.getItemBySlot(EquipmentSlot.MAINHAND);
        float speed = tool.getDestroySpeed(state);
        boolean right = tool.isCorrectToolForDrops(state);
        return speed / hardness / (right ? 30.0 : 100.0);
    }

    private void spitChips(BlockState state) {
        if (this.friend.level() instanceof ServerLevel level) {
            Vec3 var7 = Vec3.atCenterOf(this.target);
            Vec3 toFriend = this.friend.getEyePosition().subtract(var7);
            Direction face = Direction.getNearest(toFriend.x, toFriend.y, toFriend.z);
            Vec3 spot = var7.add(face.getStepX() * 0.55, face.getStepY() * 0.55, face.getStepZ() * 0.55);
            level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, state), spot.x, spot.y, spot.z, 6, 0.12, 0.12, 0.12, 0.02);
        }
    }

    private void clearCracks() {
        if (this.target != null) {
            this.friend.level().destroyBlockProgress(this.friend.getId(), this.target, -1);
        }
    }

    public static boolean isPickaxe(ItemStack stack) {
        return stack.is(ItemTags.PICKAXES);
    }
}
