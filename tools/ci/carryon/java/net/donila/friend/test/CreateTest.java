package net.donila.friend.test;

import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import net.donila.friend.module.CreateTerrain;
import net.donila.friend.move.Terrain;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraftforge.event.RegisterCommandsEvent;

final class CreateTest {
    private CreateTest() {}

    static void register(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("mcfriend_create_test")
            .requires(source -> source.hasPermission(4))
            .executes(context -> {
                var source = context.getSource();
                check(source.getLevel(), BlockPos.containing(source.getPosition()));
                source.sendSuccess(() -> Component.literal("CI_CREATE_TERRAIN_OK"), false);
                return 1;
            }));
    }

    private static void check(ServerLevel world, BlockPos center) throws CommandSyntaxException {
        for (BlockPos pos : BlockPos.betweenClosed(center.offset(-1, -1, -1), center.offset(1, -1, 1))) {
            world.setBlockAndUpdate(pos, Blocks.STONE.defaultBlockState());
        }

        BlockState panel = createBlock("copycat_panel").setValue(BlockStateProperties.FACING, Direction.EAST);
        world.setBlockAndUpdate(center, panel);
        require(Terrain.standable(world, center, 1.8), "open half of a vertical panel is standable");
        double floor = Terrain.footHeight(world, center);
        require(floor == center.getY(), "vertical panel is not a raised floor");
        require(CreateTerrain.clearStep(world, center.north(), center.south(), floor, 1.8, 0.6),
            "parallel lane follows the open side of the panel");
        require(!CreateTerrain.clearStep(world, center.west(), center.east(), floor, 1.8, 0.6),
            "crossing the vertical panel intersects its collision shape");

        BlockState shaft = createBlock("shaft").setValue(BlockStateProperties.AXIS, Direction.Axis.X);
        world.setBlockAndUpdate(center, shaft);
        double shaftTop = Terrain.footHeight(world, center);
        require(shaftTop > floor && shaftTop < floor + 1, "horizontal shaft uses its actual surface");
        require(CreateTerrain.clearStep(world, center.west(), center, shaftTop, 1.8, 0.6),
            "the top of the shaft is clear");
        require(!CreateTerrain.clearStep(world, center.north(), center.south(), floor, 1.8, 0.6),
            "route at ground level intersects the shaft");

        BlockState saw = createBlock("mechanical_saw");
        world.setBlockAndUpdate(center, saw);
        require(!Terrain.wounded(world, center), "idle saw is not an active hazard");
        BlockEntity mechanism = world.getBlockEntity(center);
        require(mechanism != null, "saw block entity is loaded");
        try {
            mechanism.getClass().getMethod("setSpeed", float.class).invoke(mechanism, 32.0F);
            require(Terrain.wounded(world, center) && !Terrain.standable(world, center, 1.8),
                "rotating saw is excluded from the route");
        } catch (ReflectiveOperationException error) {
            throw new IllegalStateException("Create kinetic test could not set saw speed", error);
        }
    }

    private static BlockState createBlock(String name) throws CommandSyntaxException {
        BlockState state = BuiltInRegistries.BLOCK.get(new ResourceLocation("create", name)).defaultBlockState();
        require(!state.isAir(), "missing Create block " + name);
        return state;
    }

    private static void require(boolean condition, String reason) throws CommandSyntaxException {
        if (!condition) throw new SimpleCommandExceptionType(Component.literal("Create terrain: " + reason)).create();
    }
}
