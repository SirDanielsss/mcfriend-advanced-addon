/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.place;
import net.donila.friend.platform.Platform;

import net.donila.friend.entity.BoryaEntity;
import net.minecraft.item.BlockItem;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.ActionResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;

public final class AimsAtBorya {
    private AimsAtBorya() {
    }

    public static void register() {
        Platform.get().events().useBlock((player, world3, hand, whereTo) -> {
            ServerWorld server;
            block4: {
                block3: {
                    if (world3.isClient || !(world3 instanceof ServerWorld)) break block3;
                    server = (ServerWorld)world3;
                    if (player.getStackInHand(hand).getItem() instanceof BlockItem) break block4;
                }
                return ActionResult.PASS;
            }
            BlockPos cell = server.getBlockState(whereTo.getBlockPos()).getMaterial().isReplaceable() ? whereTo.getBlockPos() : whereTo.getBlockPos().offset(whereTo.getSide());
            for (BoryaEntity borya : server.getNonSpectatingEntities(BoryaEntity.class, new Box(cell))) {
                borya.aimedIn(cell);
            }
            return ActionResult.PASS;
        });
        Platform.get().events().blockBroken((world3, player, where, what, block) -> {
            if (world3 instanceof ServerWorld) {
                ServerWorld server = (ServerWorld)world3;
                for (BoryaEntity borya : server.getNonSpectatingEntities(BoryaEntity.class, new Box(where).expand(2.0))) {
                    borya.brokeNearby(where);
                }
            }
        });
    }
}

