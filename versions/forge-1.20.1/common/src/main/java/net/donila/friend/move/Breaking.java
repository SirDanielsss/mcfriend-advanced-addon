package net.donila.friend.move;

import net.donila.friend.item.Enchantments;
import net.minecraft.core.BlockPos;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockState;

public final class Breaking {
    private static final double WITH_TOOL = 30.0;
    private static final double WITHOUT_TOOL = 100.0;

    private Breaking() {
    }

    public static double ticks(BlockGetter level, BlockPos pos, BlockState state, ItemStack tool) {
        return ticks(level, pos, state, tool, 0.0, 1.0, true);
    }

    public static double ticks(BlockGetter level, BlockPos pos, BlockState state, LivingEntity holder) {
        return ticks(level, pos, state, holder.getMainHandItem(), mining(holder), haste(holder), holder.onGround());
    }

    public static double ticksHowOnPrepGround(BlockGetter level, BlockPos pos, BlockState state, LivingEntity holder) {
        return ticks(level, pos, state, holder.getMainHandItem(), mining(holder), haste(holder), true);
    }

    /** 1.20.1 has no mining attribute, so the bonus is what the tool's efficiency enchantment gives. */
    public static double mining(LivingEntity holder) {
        return Enchantments.efficiency(holder.getMainHandItem());
    }

    /** 1.20.1 keeps haste on the effect rather than on a block-break attribute. */
    public static double haste(LivingEntity holder) {
        double speed = 1.0;
        MobEffectInstance dig = holder.getEffect(MobEffects.DIG_SPEED);
        if (dig != null) {
            speed *= 1.0 + (dig.getAmplifier() + 1) * 0.2;
        }

        MobEffectInstance conduit = holder.getEffect(MobEffects.CONDUIT_POWER);
        if (conduit != null) {
            speed *= 1.0 + (conduit.getAmplifier() + 1) * 0.2;
        }

        return speed;
    }

    public static double ticks(BlockGetter level, BlockPos pos, BlockState state, ItemStack tool, double efficiency, double haste, boolean onGround) {
        if (state.isAir()) {
            return 0.0;
        }

        if (net.donila.friend.module.delight.DelightModule.protectedFood(state) || state.getBlock() instanceof LiquidBlock) {
            return 1000000.0;
        }

        double hardness = state.getDestroySpeed(level, pos);
        if (hardness < 0.0) {
            return 1000000.0;
        }

        if (hardness == 0.0) {
            return 0.0;
        }

        double per = perHardness(state, tool, efficiency, haste, onGround);
        return per >= 1000000.0 ? 1000000.0 : hardness * per;
    }

    public static double perHardness(BlockState state, ItemStack tool, double efficiency, double haste, boolean onGround) {
        double speed = tool.isEmpty() ? 1.0 : tool.getDestroySpeed(state);
        if (speed > 1.0) {
            speed += Enchantments.efficiency(tool);
        }

        speed *= haste;
        if (!onGround) {
            speed /= 5.0;
        }

        return speed <= 0.0 ? 1000000.0 : divisor(state, tool) / speed;
    }

    private static double divisor(BlockState state, ItemStack tool) {
        if (!state.requiresCorrectToolForDrops()) {
            return 30.0;
        } else {
            return !tool.isEmpty() && tool.isCorrectToolForDrops(state) ? 30.0 : 100.0;
        }
    }

    public static boolean withMines(BlockState state, ItemStack tool) {
        return !state.requiresCorrectToolForDrops() || !tool.isEmpty() && tool.isCorrectToolForDrops(state);
    }

    public static boolean bestForMines(boolean withMiningNew, double priceNew, boolean withMiningChosen, double price) {
        return withMiningNew != withMiningChosen ? withMiningNew : priceNew < price;
    }

    public static boolean breakable(BlockGetter level, BlockPos pos, BlockState state) {
        return !state.isAir() && !(state.getBlock() instanceof LiquidBlock) && state.getDestroySpeed(level, pos) >= 0.0;
    }
}
