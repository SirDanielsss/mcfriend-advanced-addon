package net.donila.friend.neoforge;

import com.mojang.authlib.GameProfile;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.module.delight.DelightModule;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.common.util.FakePlayerFactory;

final class DelightInteraction {
    static void register() {
        DelightModule.register(DelightInteraction::perform);
    }

    private static boolean perform(BoryaEntity borya, ServerLevel level, BlockPos pos, ItemStack tool) {
        if (!level.isLoaded(pos) || !level.getWorldBorder().isWithinBounds(pos)) return false;
        FakePlayer actor = FakePlayerFactory.get(level, new GameProfile(borya.getUUID(), "[Borya]"));
        if (!level.mayInteract(actor, pos)) return false;
        actor.setPos(borya.getX(), borya.getY(), borya.getZ());
        if (DelightModule.ripeTomato(level.getBlockState(pos))) {
            actor.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
            return actor.gameMode.useItemOn(actor, level, ItemStack.EMPTY, InteractionHand.MAIN_HAND,
                new BlockHitResult(Vec3.atCenterOf(pos), Direction.UP, pos, false)).consumesAction();
        }
        if (!DelightModule.wild(level.getBlockState(pos))) return false;
        actor.setItemInHand(InteractionHand.MAIN_HAND, tool);
        try {
            return actor.gameMode.destroyBlock(pos);
        } finally {
            actor.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
        }
    }
}
