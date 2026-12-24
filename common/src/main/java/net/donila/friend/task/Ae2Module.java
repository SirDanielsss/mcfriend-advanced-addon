package net.donila.friend.task;

import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.home.BoryaBed;
import net.donila.friend.home.HomeMemory;
import net.donila.friend.module.FriendModule;
import net.donila.friend.module.FriendModules;
import net.donila.friend.platform.Platform;
import net.donila.friend.skills.BoryaSkills;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.item.ItemArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.HoeItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.PickaxeItem;
import net.minecraft.world.item.ShearsItem;
import net.minecraft.world.item.ShovelItem;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

public final class Ae2Module implements FriendModule {
    private static final String ID = "ae2";
    private Ae2Storage storage;

    public static void register() {
        FriendModules.define(ID + ".deposit", "true");
        FriendModules.define(ID + ".requests", "true");
        FriendModules.define(ID + ".diary", "true");
        FriendModules.register(ID, ID, Ae2Module::new);
    }

    @Override
    public String id() {
        return ID;
    }

    @Override
    public void init() {
        try {
            storage = new Ae2Storage();
            McFriend.LOGGER.info("AE2 storage API ready");
        } catch (ReflectiveOperationException | LinkageError error) {
            McFriend.LOGGER.warn("AE2 storage API unavailable", error);
            return;
        }
        Platform.get().events().registerCommands((dispatcher, buildContext, selection) ->
            dispatcher.register(Commands.literal("mcfriend_ae2").then(Commands.literal("take")
                .then(Commands.argument("item", ItemArgument.item(buildContext)).executes(context -> {
                    var source = context.getSource();
                    ServerPlayer player = source.getPlayerOrException();
                    ItemStack stack = ItemArgument.getItem(context, "item").getItem().getDefaultInstance();
                    if (take(source.getLevel(), player, stack)) {
                        source.sendSuccess(() -> Component.translatable("mcfriend.ae2.received", stack.getHoverName()), false);
                        return 1;
                    }
                    source.sendFailure(Component.translatable("mcfriend.ae2.unavailable"));
                    return 0;
                })))));
    }

    @Override
    public void tick(BoryaEntity who) {
        if (!enabled("deposit") || who.tickCount % 100 != 0 || !HouseholdChests.mayWork(who)
            || !(who.level() instanceof ServerLevel level)) return;
        HomeMemory.Home home = who.home().home();
        if (home == null || !who.byHome() || !(who.tasks().boatCompanion() instanceof ServerPlayer player)) return;
        if (Excess.place(who) == 0) return;

        BlockPos pos = who.blockPosition();
        for (BlockPos candidate : BlockPos.betweenClosed(pos.offset(-3, -2, -3), pos.offset(3, 2, 3))) {
            if (!accessible(who, player, level, home, candidate)) continue;
            try {
                var port = storage.port(level.getBlockEntity(candidate), player);
                if (port != null && deposit(who, player, port)) return;
            } catch (ReflectiveOperationException | LinkageError error) {
                fault(error);
                return;
            }
        }
    }

    private boolean deposit(BoryaEntity who, ServerPlayer player, Ae2Storage.Port port) throws ReflectiveOperationException {
        Container bag = who.bag();
        boolean overflow = who.hasBagOverflow();
        int slots = BoryaSkills.bagSlots();
        int[] reserved = Excess.own(who);
        for (int slot = overflow ? slots : 0; slot < (overflow ? HouseholdChests.SLOT_SACK : slots); slot++) {
            ItemStack stack = bag.getItem(slot);
            int offer = stack.getCount() - (overflow ? 0 : reserved[slot]);
            if (offer <= 0 || BuiltInRegistries.ITEM.getKey(stack.getItem()).getNamespace().equals("butchercraft")) continue;
            int moved = storage.transfer(port, stack, offer, true);
            if (moved <= 0) continue;
            String name = stack.getHoverName().getString();
            bag.setItem(slot, stack.copyWithCount(stack.getCount() - moved));
            bag.setChanged();
            who.answer2(McFriend.id("ae2_deposit"), player);
            if (FriendModules.option(ID + ".diary", true)) {
                who.diary().write(who.level().getGameTime(), "положил в МЭ-сеть", player.getScoreboardName(),
                    name, moved, "склад AE2");
            }
            return true;
        }
        return false;
    }

    private boolean take(ServerLevel level, ServerPlayer player, ItemStack stack) {
        if (!enabled("requests") || player.isSpectator() || !requestedItem(stack)
            || !(player.pick(4.5, 1, false) instanceof BlockHitResult hit) || hit.getType() != HitResult.Type.BLOCK) return false;
        BlockPos pos = hit.getBlockPos();
        BoryaEntity who = null;
        double nearest = 16;
        for (BoryaEntity nearby : level.getEntitiesOfClass(BoryaEntity.class, player.getBoundingBox().inflate(5))) {
            double distance = nearby.distanceToSqr(Vec3.atCenterOf(pos));
            HomeMemory.Home home = nearby.home().home();
            if (distance < nearest && HouseholdChests.mayWork(nearby)
                && nearby.tasks().boatCompanion() == player && home != null && accessible(nearby, player, level, home, pos)) {
                who = nearby;
                nearest = distance;
            }
        }
        if (who == null) return false;

        var inventory = player.getInventory();
        int slot = inventory.getSlotWithRemainingSpace(stack);
        if (slot < 0) slot = inventory.getFreeSlot();
        if (slot < 0) return false;
        ItemStack existing = inventory.getItem(slot);
        if (existing.getCount() >= Math.min(inventory.getMaxStackSize(), stack.getMaxStackSize())) return false;
        try {
            var port = storage.port(level.getBlockEntity(pos), player);
            if (port == null || storage.transfer(port, stack, 1, false) != 1) return false;
            inventory.setItem(slot, stack.copyWithCount(existing.getCount() + 1));
            inventory.setChanged();
            return true;
        } catch (ReflectiveOperationException | LinkageError error) {
            fault(error);
            return false;
        }
    }

    private static boolean requestedItem(ItemStack stack) {
        return !stack.isEmpty() && (stack.has(net.minecraft.core.component.DataComponents.FOOD)
            || stack.getItem() instanceof PickaxeItem || stack.getItem() instanceof AxeItem
            || stack.getItem() instanceof ShovelItem || stack.getItem() instanceof HoeItem || stack.getItem() instanceof ShearsItem);
    }

    private static boolean accessible(BoryaEntity who, Player player, ServerLevel level, HomeMemory.Home home, BlockPos pos) {
        if (!level.isLoaded(pos) || !BoryaBed.inHome(home, pos)) return false;
        var block = BuiltInRegistries.BLOCK.getKey(level.getBlockState(pos).getBlock());
        if (!block.getNamespace().equals(ID) || !(block.getPath().equals("interface") || block.getPath().equals("chest"))) return false;
        Vec3 center = Vec3.atCenterOf(pos);
        return who.distanceToSqr(center) < 16 && player.distanceToSqr(center) <= 25
            && player.isAlive() && !player.isSpectator() && level.mayInteract(player, pos);
    }

    private boolean enabled(String setting) {
        return storage != null && FriendModules.option(ID, true) && FriendModules.option(ID + "." + setting, true);
    }

    private void fault(Throwable error) {
        storage = null;
        McFriend.LOGGER.warn("AE2 item transfer failed; integration disabled", error);
    }
}
