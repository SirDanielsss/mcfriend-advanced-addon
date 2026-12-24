/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.move;

import net.donila.friend.item.Enchantments;
import net.minecraft.block.BlockState;
import net.minecraft.block.FluidBlock;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.attribute.EntityAttribute;
import net.minecraft.entity.attribute.EntityAttributeInstance;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.BlockView;

public final class Breaking {
    private static final double WITH_TOOL = 30.0;
    private static final double WITHOUT_TOOL = 100.0;

    private Breaking() {
    }

    public static double ticks(BlockView level, BlockPos pos, BlockState state, ItemStack tool) {
        return Breaking.ticks(level, pos, state, tool, 0.0, 1.0, true);
    }

    public static double ticks(BlockView level, BlockPos pos, BlockState state, LivingEntity holder) {
        return Breaking.ticks(level, pos, state, holder.getMainHandStack(), Breaking.mining(holder), Breaking.haste(holder), holder.isOnGround());
    }

    public static double ticksHowOnPrepGround(BlockView level, BlockPos pos, BlockState state, LivingEntity holder) {
        return Breaking.ticks(level, pos, state, holder.getMainHandStack(), Breaking.mining(holder), Breaking.haste(holder), true);
    }

    public static double mining(LivingEntity holder) {
        return 0.0; // 1.16.5: PLAYER_MINING_EFFICIENCY (1.21+) нет
    }

    public static double haste(LivingEntity holder) {
        return 1.0; // 1.16.5: PLAYER_BLOCK_BREAK_SPEED (1.21+) нет
    }


    public static double ticks(BlockView level, BlockPos pos, BlockState state, ItemStack tool, double efficiency, double haste, boolean onGround) {
        if (state.isAir()) {
            return 0.0;
        }
        if (state.getBlock() instanceof FluidBlock) {
            return 1000000.0;
        }
        double hardness = state.getHardness(level, pos);
        if (hardness < 0.0) {
            return 1000000.0;
        }
        if (hardness == 0.0) {
            return 0.0;
        }
        double per = Breaking.perHardness(state, tool, efficiency, haste, onGround);
        return per >= 1000000.0 ? 1000000.0 : hardness * per;
    }

    public static double perHardness(BlockState state, ItemStack tool, double efficiency, double haste, boolean onGround) {
        double speed;
        double d = speed = tool.isEmpty() ? 1.0 : (double)tool.getMiningSpeedMultiplier(state);
        if (speed > 1.0) {
            speed += Enchantments.efficiency(tool);
        }
        speed *= haste;
        if (!onGround) {
            speed /= 5.0;
        }
        if (speed <= 0.0) {
            return 1000000.0;
        }
        return Breaking.divisor(state, tool) / speed;
    }

    private static double divisor(BlockState state, ItemStack tool) {
        if (!state.isToolRequired()) {
            return 30.0;
        }
        return !tool.isEmpty() && tool.isSuitableFor(state) ? 30.0 : 100.0;
    }

    public static boolean withMines(BlockState state, ItemStack tool) {
        return !state.isToolRequired() || !tool.isEmpty() && tool.isSuitableFor(state);
    }

    public static boolean bestForMines(boolean withMiningNew, double priceNew, boolean withMiningChosen, double price) {
        return withMiningNew != withMiningChosen ? withMiningNew : priceNew < price;
    }

    public static boolean breakable(BlockView level, BlockPos pos, BlockState state) {
        return !state.isAir() && !(state.getBlock() instanceof FluidBlock) && (double)state.getHardness(level, pos) >= 0.0;
    }
}

