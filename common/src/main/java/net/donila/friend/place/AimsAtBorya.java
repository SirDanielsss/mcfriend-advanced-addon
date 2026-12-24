package net.donila.friend.place;

import net.donila.friend.platform.Platform;

import net.donila.friend.entity.BoryaEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.phys.AABB;

public final class AimsAtBorya {
    private AimsAtBorya() {
    }

    public static void register() {
        Platform.get().events().useBlock((player, world3, hand, whereTo) -> {
            if (!world3.isClientSide && world3 instanceof ServerLevel server && player.getItemInHand(hand).getItem() instanceof BlockItem) {
                BlockPos cell = server.getBlockState(whereTo.getBlockPos()).canBeReplaced() ? whereTo.getBlockPos() : whereTo.getBlockPos().relative(whereTo.getDirection());

                for (BoryaEntity borya : server.getEntitiesOfClass(BoryaEntity.class, new AABB(cell))) {
                    borya.aimedIn(cell);
                }

                return InteractionResult.PASS;
            } else {
                return InteractionResult.PASS;
            }
        });
        Platform.get().events().blockBroken((world3, player, where, what, block) -> {
            if (world3 instanceof ServerLevel server) {
                for (BoryaEntity borya : server.getEntitiesOfClass(BoryaEntity.class, new AABB(where).inflate(2.0))) {
                    borya.brokeNearby(where);
                }
            }
        });
    }
}
