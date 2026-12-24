package net.donila.friend.test;

import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.entity.ModEntities;
import net.donila.friend.module.SecurityCraftProtection;
import net.donila.friend.move.Terrain;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.event.RegisterCommandsEvent;

final class SecurityCraftTest {
    private SecurityCraftTest() {}

    static void register(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("mcfriend_securitycraft_test")
            .requires(source -> source.hasPermission(4))
            .executes(context -> {
                var source = context.getSource();
                check(source.getLevel(), BlockPos.containing(source.getPosition()));
                source.sendSuccess(() -> Component.literal("CI_SECURITYCRAFT_PROTECTION_OK"), false);
                return 1;
            }));
    }

    private static void check(ServerLevel world, BlockPos cell) throws CommandSyntaxException {
        BoryaEntity borya = ModEntities.BORYA.create(world);
        require(borya != null && SecurityCraftProtection.active(), "integration is active");
        BlockState reinforced = block("reinforced_stone");
        world.setBlockAndUpdate(cell, reinforced);
        require(!world.destroyBlock(cell, true, borya) && world.getBlockState(cell).is(reinforced.getBlock()),
            "Borya cannot destroy reinforced stone");

        BlockPos trap = cell.east();
        BlockState mine = block("stone_mine");
        world.setBlockAndUpdate(trap, mine);
        require(Terrain.wounded(world, trap) && !Terrain.standable(world, trap, 1.8),
            "route rejects a mine");
        require(!world.destroyBlock(trap, true, borya) && world.getBlockState(trap).is(mine.getBlock()),
            "Borya cannot destroy a mine");
        require(!Terrain.openableDoor(block("keypad_door")), "route cannot open the keypad door");

        BlockPos plain = cell.west();
        world.setBlockAndUpdate(plain, Blocks.STONE.defaultBlockState());
        require(world.destroyBlock(plain, true, borya) && world.isEmptyBlock(plain), "vanilla mining still works");
    }

    private static BlockState block(String name) throws CommandSyntaxException {
        BlockState state = BuiltInRegistries.BLOCK.get(new ResourceLocation("securitycraft", name)).defaultBlockState();
        require(!state.isAir(), "missing fixture " + name);
        return state;
    }

    private static void require(boolean condition, String reason) throws CommandSyntaxException {
        if (!condition) throw new SimpleCommandExceptionType(Component.literal("SecurityCraft: " + reason)).create();
    }
}
