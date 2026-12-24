package net.donila.friend.task;

import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.entity.ModEntities;
import net.donila.friend.module.dynamictrees.DynamicTreesModule;
import net.donila.friend.wood.Trees;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

public final class DynamicTreesAcceptance implements ModInitializer {
    private static final BlockPos TRUNK = new BlockPos(25, 100, 8);

    @Override
    public void onInitialize() {
        CommandRegistrationCallback.EVENT.register((dispatcher, registry, environment) ->
            dispatcher.register(Commands.literal("mcfriend_test_dynamic_trees")
                .requires(source -> source.hasPermission(2))
                .executes(context -> {
                    verifyFelling(context.getSource().getLevel());
                    context.getSource().sendSuccess(() -> Component.literal("CI_FABRIC_DYNAMIC_TREES_OK"), false);
                    return 1;
                }))
        );
    }

    private static void verifyFelling(ServerLevel level) {
        var companions = level.getEntities(ModEntities.BORYA, entity -> entity.getTags().contains("ci_dynamic_trees"));
        require(companions.size() == 1, "expected one test companion");
        BoryaEntity borya = companions.get(0);
        borya.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.IRON_AXE));

        require(DynamicTreesModule.active(), "Dynamic Trees integration must be active");
        Trees.Tree tree = Trees.lookOver(level, TRUNK, null);
        require(tree != null && tree.lower().equals(TRUNK), "fixture must be a rooted Dynamic Trees trunk");
        BlockState branch = level.getBlockState(TRUNK);

        BlockPos first = Wood.whereStands(level, tree, borya, new LongOpenHashSet());
        require(first != null, "wood task must find an initial position");
        moveTo(borya, first);
        require(DynamicTreesModule.canStartFelling(borya, level, TRUNK), "initial position must allow felling");

        Vec3 aim = new Vec3(TRUNK.getX() + 0.5, TRUNK.getY() + 0.7, TRUNK.getZ() + 0.5);
        Direction side = level.clip(new ClipContext(borya.getEyePosition(), aim,
            ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, borya)).getDirection();
        level.setBlockAndUpdate(first.relative(side.getClockWise()), Blocks.STONE.defaultBlockState());
        level.setBlockAndUpdate(first.relative(side.getCounterClockWise()), Blocks.STONE.defaultBlockState());
        require(!DynamicTreesModule.canStartFelling(borya, level, TRUNK), "blocked sideways escape must prevent the first swing");

        BlockPos alternate = Wood.whereStands(level, tree, borya, new LongOpenHashSet());
        require(alternate != null && !alternate.equals(first), "wood task must choose another position for the same tree");
        moveTo(borya, alternate);
        require(DynamicTreesModule.canStartFelling(borya, level, TRUNK), "alternate position must allow felling with both barriers still in place");
        require(DynamicTreesModule.fell(borya, level, TRUNK, branch), "felling must finish from the alternate position");
        require(!DynamicTreesModule.branch(level.getBlockState(TRUNK)), "lower trunk must be gone after felling");
    }

    private static void moveTo(BoryaEntity borya, BlockPos feet) {
        Vec3 position = Vec3.atBottomCenterOf(feet);
        borya.setPos(position.x, position.y, position.z);
    }

    private static void require(boolean passed, String message) {
        if (!passed) {
            throw new IllegalStateException(message);
        }
    }
}
