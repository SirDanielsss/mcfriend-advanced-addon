package net.donila.friend.test;

import com.mojang.brigadier.arguments.BoolArgumentType;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.entity.ModEntities;
import net.donila.friend.module.FriendModules;
import net.donila.friend.task.Butchercraft;
import net.donila.friend.task.Excess;
import net.minecraft.commands.Commands;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraftforge.event.RegisterCommandsEvent;

final class ButchercraftTest {
    private ButchercraftTest() {}

    static void register(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("mcfriend_butchercraft_test")
            .requires(source -> source.hasPermission(4))
            .then(Commands.argument("expected", BoolArgumentType.bool()).executes(context -> {
                var source = context.getSource();
                boolean expected = BoolArgumentType.getBool(context, "expected");
                try {
                    require(FriendModules.enabled("butchercraft") == expected, "activation");
                    if (expected) checkStorage(source.getLevel());
                } catch (RuntimeException | LinkageError error) {
                    net.donila.friend.McFriend.LOGGER.error("Butchercraft acceptance failed", error);
                    throw error;
                }
                source.sendSuccess(() -> Component.literal("CI_BUTCHERCRAFT_OK"), false);
                return 1;
            })));
    }

    private static void checkStorage(ServerLevel world) {
        var item = BuiltInRegistries.ITEM.get(new ResourceLocation("butchercraft", "chicken_carcass"));
        ItemStack carcass = new ItemStack(item);
        require(Butchercraft.carcass(carcass), "recognises the real chicken carcass");
        BoryaEntity borya = ModEntities.BORYA.create(world);
        require(borya != null, "creates a Borya");
        require(borya.tasks().reservesCarcass(carcass), "reserves carcasses for delivery");

        try {
            var meatFilter = Butchercraft.class.getDeclaredMethod("meat", ItemStack.class);
            meatFilter.setAccessible(true);
            ItemStack meat = ItemStack.EMPTY;
            for (var candidate : BuiltInRegistries.ITEM) {
                if (!BuiltInRegistries.ITEM.getKey(candidate).getNamespace().equals("butchercraft")) continue;
                ItemStack stack = new ItemStack(candidate);
                if (Boolean.TRUE.equals(meatFilter.invoke(null, stack)) && stack.getMaxStackSize() >= 16) {
                    meat = stack;
                    break;
                }
            }
            require(!meat.isEmpty(), "recognises actual raw meat");
            require(!Boolean.TRUE.equals(meatFilter.invoke(null, carcass)), "meat stock excludes whole carcasses");
            meat.setCount(meat.getMaxStackSize());
            borya.bag().setItem(0, meat.copy());
            borya.bag().setItem(1, new ItemStack(Items.COBBLESTONE, 8));
            var chest = new SimpleContainer(meat.copyWithCount(meat.getCount() - 1));
            var ordinary = new SimpleContainer(1);
            require(Excess.placed2(borya, ordinary) == 8 && ordinary.getItem(0).is(Items.COBBLESTONE),
                "ordinary unload accepts cobblestone and leaves the meat");
            var deposit = Excess.class.getDeclaredMethod("placed2", BoryaEntity.class, Container.class, boolean.class);
            deposit.setAccessible(true);
            require(deposit.invoke(null, borya, chest, true).equals(1)
                    && borya.bag().getItem(0).getCount() == meat.getCount() - 1,
                "a meat stock accepts only what fits");
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Butchercraft test bridge failed", e);
        }
    }

    private static void require(boolean condition, String reason) {
        if (!condition) throw new IllegalStateException("Butchercraft: " + reason);
    }
}
