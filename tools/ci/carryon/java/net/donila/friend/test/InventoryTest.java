package net.donila.friend.test;

import com.mojang.authlib.GameProfile;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import java.util.List;
import java.util.UUID;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.entity.BoryaSack;
import net.donila.friend.entity.ModEntities;
import net.donila.friend.skills.BoryaSkills;
import net.donila.friend.skills.OpenSkills;
import net.donila.friend.task.Excess;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraftforge.common.util.FakePlayerFactory;
import net.minecraftforge.event.RegisterCommandsEvent;

final class InventoryTest {
    private InventoryTest() {}

    static void register(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("mcfriend_inventory_test")
            .requires(source -> source.hasPermission(4))
            .then(Commands.literal("gift").executes(context -> {
                ServerLevel world = context.getSource().getLevel();
                fullBagGift(subject(world), world);
                context.getSource().sendSuccess(() -> Component.literal("CI_INVENTORY_GIFT_KEEPS_STACKS"), false);
                return 1;
            }))
            .then(Commands.literal("prepare").executes(context -> {
                BoryaEntity who = subject(context.getSource().getLevel());
                require(BoryaSkills.bagSlots() == 9 && !BoryaSack.availableSlot(9), "initial capacity");
                who.bag().setItem(22, new ItemStack(Items.DIAMOND, 7));
                require(who.hasBagOverflow(), "legacy slot is still occupied");
                OpenSkills.opens2("borya", BoryaSkills.BAG_II);
                require(BoryaSkills.bagSlots() == 18 && who.hasBagOverflow(), "second level preserves overflow");
                context.getSource().sendSuccess(() -> Component.literal("CI_INVENTORY_PREPARED"), false);
                return 1;
            }))
            .then(Commands.literal("verify").executes(context -> {
                BoryaEntity who = subject(context.getSource().getLevel());
                ItemStack stored = who.bag().getItem(22);
                require(stored.is(Items.DIAMOND) && stored.getCount() == 7, "legacy items survived restart");
                require(BoryaSkills.bagSlots() == 18 && who.hasBagOverflow(), "level and overflow survived restart");
                SimpleContainer chest = new SimpleContainer(new ItemStack(Items.DIAMOND, 63));
                require(Excess.placed2(who, chest) == 1 && chest.getItem(0).getCount() == 64
                        && who.bag().getItem(22).getCount() == 6 && who.hasBagOverflow(),
                    "a nearly full chest receives only the items that fit");
                OpenSkills.opens2("borya", BoryaSkills.BAG_III);
                require(BoryaSkills.bagSlots() == 27 && !who.hasBagOverflow() && who.bag().getItem(22).getCount() == 6,
                    "third level unlocks the occupied slot");
                context.getSource().sendSuccess(() -> Component.literal("CI_INVENTORY_RELOADED"), false);
                return 1;
            })));
    }

    private static void fullBagGift(BoryaEntity who, ServerLevel world) throws CommandSyntaxException {
        Entity worker = who;
        Player giver = FakePlayerFactory.get(world, new GameProfile(UUID.randomUUID(), "ToolGiftProbe"));
        int slots = BoryaSkills.bagSlots();
        require(Excess.chest(who, world, 64.0) == null, "no storage nearby");
        for (int slot = 0; slot < slots; slot++) {
            require(who.bag().getItem(slot).isEmpty(), "empty test bag before setup");
        }

        for (int slot = 0; slot < slots; slot++) {
            who.bag().setItem(slot, new ItemStack(Items.STONE, 64));
        }
        who.bag().setItem(BoryaSack.AXE, new ItemStack(Items.STONE_AXE));
        who.bag().setItem(BoryaSack.STOCK_AXE, new ItemStack(Items.WOODEN_AXE));
        try {
            for (var item : List.of(Items.IRON_AXE, Items.WOODEN_AXE)) {
                ItemStack stack = new ItemStack(item);
                stack.setDamageValue(3);
                ItemEntity gift = new ItemEntity(world, worker.getX(), worker.getY(), worker.getZ(), stack) {
                    @Override
                    public Entity getOwner() {
                        return giver;
                    }
                };
                require(world.addFreshEntity(gift), "gift placed beside Borya");
                try {
                    require(Excess.packed(who) && who.bag() instanceof SimpleContainer bag && !bag.canAddItem(stack),
                        "full bag cannot fit a tool");
                    who.inventory().picksUp(who, worker.getBoundingBox().inflate(1.0), itemEntity -> itemEntity == gift);
                    for (int slot = 0; slot < slots; slot++) {
                        ItemStack stored = who.bag().getItem(slot);
                        require(stored.is(Items.STONE) && stored.getCount() == 64, "gift did not cost a stack");
                    }
                    require(gift.isAlive() && gift.getItem().getDamageValue() == 3, "gift is available for normal tool handling");
                } finally {
                    gift.discard();
                }
            }
        } finally {
            for (int slot = 0; slot < slots; slot++) {
                who.bag().setItem(slot, ItemStack.EMPTY);
            }
            who.bag().setItem(BoryaSack.AXE, ItemStack.EMPTY);
            who.bag().setItem(BoryaSack.STOCK_AXE, ItemStack.EMPTY);
        }
    }

    private static BoryaEntity subject(ServerLevel world) throws CommandSyntaxException {
        // The probe jar is reobfuscated separately. Inherited vanilla methods need a vanilla owner.
        List<? extends BoryaEntity> loaded = world.getEntities(ModEntities.BORYA, who -> ((Entity) who).getTags().contains("ci_inventory"));
        require(!loaded.isEmpty(), "Borya was loaded");
        return loaded.get(0);
    }

    private static void require(boolean condition, String detail) throws CommandSyntaxException {
        if (!condition) throw new SimpleCommandExceptionType(Component.literal("Inventory: " + detail)).create();
    }
}
