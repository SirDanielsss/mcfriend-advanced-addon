package net.donila.friend.test;

import com.mojang.authlib.GameProfile;
import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.util.UUID;
import net.donila.friend.McFriend;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraftforge.common.util.FakePlayerFactory;
import net.minecraftforge.event.RegisterCommandsEvent;

final class Ae2Test {
    private static final BlockPos CHEST = new BlockPos(4, 100, 4);
    private static final GameProfile ACTOR = new GameProfile(
        UUID.fromString("6d73a72b-72ea-4da5-8e99-c38a50f47037"), "Ae2Probe");

    private Ae2Test() {}

    static void register(RegisterCommandsEvent event) {
        var command = Commands.literal("mcfriend_ae2_test").requires(source -> source.hasPermission(4));
        for (String phase : new String[]{"prepare", "transfer", "restart", "recover"}) {
            command.then(Commands.literal(phase).executes(context -> {
                var source = context.getSource();
                try {
                    check(source.getLevel(), phase);
                } catch (ReflectiveOperationException | RuntimeException error) {
                    McFriend.LOGGER.error("AE2 storage acceptance failed in {}", phase, error);
                    throw new IllegalStateException("AE2 storage acceptance failed in " + phase, error);
                }
                source.sendSuccess(() -> Component.literal("CI_AE2_OK_" + phase), false);
                return 1;
            }));
        }
        event.getDispatcher().register(command);
    }

    private static void check(ServerLevel world, String phase) throws ReflectiveOperationException {
        switch (phase) {
            case "prepare" -> {
                var chestBlock = BuiltInRegistries.BLOCK.get(new ResourceLocation("ae2", "chest"));
                var power = BuiltInRegistries.BLOCK.get(new ResourceLocation("ae2", "creative_energy_cell"));
                world.setBlockAndUpdate(CHEST, chestBlock.defaultBlockState());
                world.setBlockAndUpdate(CHEST.east(), power.defaultBlockState());
                BlockEntity chest = world.getBlockEntity(CHEST);
                require(chest != null, "ME Chest block entity");
                var disk = BuiltInRegistries.ITEM.get(new ResourceLocation("ae2", "item_storage_cell_1k"));
                require(disk != Items.AIR, "1k storage cell item");
                chest.getClass().getMethod("setCell", ItemStack.class).invoke(chest, new ItemStack(disk));
                chest.setChanged();
            }
            case "transfer" -> {
                Bridge bridge = new Bridge(world);
                require(bridge.move(Items.COBBLESTONE.getDefaultInstance(), 4, true) == 4, "online insert");
                require(bridge.move(Items.COBBLESTONE.getDefaultInstance(), 1, false) == 1, "online extract");
                ItemStack gravel = Items.GRAVEL.getDefaultInstance();
                int stored = bridge.move(gravel, 100_000, true);
                require(stored > 0 && stored < 100_000, "partial insert");
                require(bridge.move(gravel, 1, true) == 0, "full cell");
                world.removeBlock(CHEST.east(), false);
            }
            case "restart" -> {
                Bridge offline = new Bridge(world);
                require(offline.port == null, "unpowered chest denies transfers");
                var power = BuiltInRegistries.BLOCK.get(new ResourceLocation("ae2", "creative_energy_cell"));
                world.setBlockAndUpdate(CHEST.east(), power.defaultBlockState());
            }
            case "recover" -> require(new Bridge(world).move(Items.COBBLESTONE.getDefaultInstance(), 64, false) == 3,
                "three cobblestone survived network storage and restart");
            default -> throw new IllegalArgumentException(phase);
        }
    }

    private static void require(boolean condition, String detail) {
        if (!condition) throw new IllegalStateException("AE2: " + detail);
    }

    private static final class Bridge {
        private final Object adapter;
        private final Object port;
        private final Method transfer;

        private Bridge(ServerLevel world) throws ReflectiveOperationException {
            Class<?> type = Class.forName("net.donila.friend.task.Ae2Storage");
            Constructor<?> constructor = type.getDeclaredConstructor();
            constructor.setAccessible(true);
            adapter = constructor.newInstance();
            Method lookup = type.getDeclaredMethod("port", BlockEntity.class, Player.class);
            lookup.setAccessible(true);
            port = lookup.invoke(adapter, world.getBlockEntity(CHEST), FakePlayerFactory.get(world, ACTOR));
            transfer = type.getDeclaredMethod("transfer", lookup.getReturnType(), ItemStack.class, int.class, boolean.class);
            transfer.setAccessible(true);
        }

        private int move(ItemStack stack, int amount, boolean deposit) throws ReflectiveOperationException {
            require(port != null, "powered network port");
            return (int) transfer.invoke(adapter, port, stack, amount, deposit);
        }
    }
}
