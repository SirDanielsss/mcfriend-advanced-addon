package net.donila.friend.move;

import net.donila.friend.item.Enchantments;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.Attributes;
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

    public static double mining(LivingEntity holder) {
        return value(holder, Attributes.MINING_EFFICIENCY, 0.0);
    }

    public static double haste(LivingEntity holder) {
        return value(holder, Attributes.BLOCK_BREAK_SPEED, 1.0);
    }

    private static double value(LivingEntity holder, Holder<Attribute> what, double fallback) {
        AttributeInstance instance = holder.getAttribute(what);
        return instance == null ? fallback : instance.getValue();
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
