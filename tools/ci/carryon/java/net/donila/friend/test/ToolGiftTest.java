package net.donila.friend.test;

import com.mojang.authlib.GameProfile;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.UUID;
import net.donila.friend.drop.Drops;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.entity.BoryaSack;
import net.donila.friend.entity.ModEntities;
import net.donila.friend.skills.BoryaSkills;
import net.donila.friend.skills.OpenSkills;
import net.donila.friend.task.Tools;
import net.minecraft.commands.Commands;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.common.util.FakePlayerFactory;
import net.minecraftforge.event.RegisterCommandsEvent;

final class ToolGiftTest {
    private ToolGiftTest() {}

    static void register(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("mcfriend_tool_gift_test")
            .requires(source -> source.hasPermission(4))
            .executes(context -> {
                try {
                    exercise(context.getSource().getLevel());
                } catch (ReflectiveOperationException e) {
                    throw new SimpleCommandExceptionType(Component.literal("Tool gift fixture: " + e)).create();
                }
                context.getSource().sendSuccess(() -> Component.literal("CI_TOOL_GIFT_RETURNS_TO_DONOR"), false);
                return 1;
            }));
    }

    private static void exercise(ServerLevel world) throws CommandSyntaxException, ReflectiveOperationException {
        BoryaEntity who = ModEntities.BORYA.create(world);
        require(who != null, "created test companion");
        Entity worker = who;
        worker.setPos(8.5, 100, 8.5);
        for (int i = 0; i < BoryaSkills.bagSlots(); i++) {
            who.bag().setItem(i, new ItemStack(Items.STONE, 64));
        }
        who.bag().setItem(BoryaSack.AXE, new ItemStack(Items.STONE_AXE));
        who.bag().setItem(BoryaSack.STOCK_AXE, new ItemStack(Items.WOODEN_AXE));

        FakePlayer first = player(world, "FirstToolDonor");
        FakePlayer second = player(world, "SecondToolDonor");
        ItemStack firstStack = tool("First gift", 11);
        ItemStack secondStack = tool("Second gift", 37);
        ItemEntity firstGift = gift(world, worker, first, firstStack);
        ItemEntity secondGift = gift(world, worker, second, secondStack);
        require(world.addFreshEntity(firstGift) && world.addFreshEntity(secondGift), "placed both gifts");
        world.players().add(first);

        try {
            Tools tools = new Tools();
            worker.tickCount = 5;
            tools.tick(who);
            require(!firstGift.isAlive() && !secondGift.isAlive(), "both gifts were temporarily picked up");
            decideWithoutHand(tools, who);
            expect(first, firstStack, 1);
            expect(first, secondStack, 0);
            expect(second, secondStack, 0);

            CompoundTag saved = new CompoundTag();
            tools.saved(saved);
            require(pending(saved) == 1, "offline donor's gift survived the decision");
            Tools reloaded = new Tools();
            reloaded.readIt(saved);
            worker.tickCount = 20;
            reloaded.tick(who);
            expect(first, secondStack, 0);

            for (int i = 0; i < second.getInventory().items.size(); i++) {
                second.getInventory().setItem(i, new ItemStack(Items.STONE, 64));
            }
            world.players().add(second);
            reloaded.tick(who);
            expect(second, secondStack, 0);
            second.getInventory().setItem(0, ItemStack.EMPTY);
            reloaded.tick(who);
            reloaded.tick(who);
            expect(first, firstStack, 1);
            expect(second, secondStack, 1);
            CompoundTag delivered = new CompoundTag();
            reloaded.saved(delivered);
            require(pending(delivered) == 0, "delivered stack removed from persistence");

            // The server starts with zero tool skill. Give the fixture the wooden-tool skill.
            boolean addedSkill = !OpenSkills.opens(OpenSkills.BORYA, "и1");
            if (addedSkill) OpenSkills.opens2(OpenSkills.BORYA, "и1");
            try {
                ItemStack usable = new ItemStack(Items.WOODEN_AXE);
                require(BoryaSack.alongStrength(usable), "ordinary gift is usable");
                who.bag().setItem(0, ItemStack.EMPTY);
                who.bag().setItem(BoryaSack.AXE, usable);
                who.bag().setItem(BoryaSack.STOCK_AXE, ItemStack.EMPTY);
                Tools ordinary = new Tools();
                ordinary.pickedUp(who, new Drops.Taken(usable, first, 0));
                decideWithoutHand(ordinary, who);
                require(who.bag().getItem(BoryaSack.AXE).is(Items.WOODEN_AXE), "ordinary usable gift stayed in the bag");
            } finally {
                if (addedSkill) OpenSkills.againKey(OpenSkills.BORYA, "и1");
            }
        } finally {
            world.players().remove(first);
            world.players().remove(second);
            firstGift.discard();
            secondGift.discard();
            worker.discard();
        }
    }

    private static int pending(CompoundTag data) {
        return data.getCompound("Инструменты").getList("Некуда", 10).size();
    }

    private static FakePlayer player(ServerLevel world, String name) {
        FakePlayer player = FakePlayerFactory.get(world, new GameProfile(UUID.randomUUID(), name));
        player.setPos(9.5, 100, 8.5);
        return player;
    }

    private static ItemStack tool(String name, int damage) {
        ItemStack stack = new ItemStack(Items.IRON_AXE);
        stack.setDamageValue(damage);
        stack.setHoverName(Component.literal(name));
        stack.enchant(Enchantments.UNBREAKING, 1);
        return stack;
    }

    private static ItemEntity gift(ServerLevel world, Entity worker, Player giver, ItemStack stack) {
        return new ItemEntity(world, worker.getX(), worker.getY(), worker.getZ(), stack.copy()) {
            @Override
            public Entity getOwner() {
                return giver;
            }
        };
    }

    private static void decideWithoutHand(Tools tools, BoryaEntity who) throws ReflectiveOperationException {
        Class<?> mode = Class.forName("net.donila.friend.task.Tools$Mode");
        Object withoutHand = Arrays.stream(mode.getEnumConstants())
            .filter(value -> ((Enum<?>)value).name().equals("WITHOUT_HAND")).findFirst().orElseThrow();
        Method decide = Tools.class.getDeclaredMethod("withoutHand", BoryaEntity.class, mode);
        decide.setAccessible(true);
        decide.invoke(tools, who, withoutHand);
    }

    private static void expect(Player player, ItemStack wanted, int count) throws CommandSyntaxException {
        int found = player.getInventory().items.stream()
            .filter(stack -> ItemStack.isSameItemSameTags(stack, wanted))
            .mapToInt(ItemStack::getCount).sum();
        require(found == count, "expected " + count + " matching tools for " + player.getScoreboardName() + ", got " + found);
    }

    private static void require(boolean condition, String detail) throws CommandSyntaxException {
        if (!condition) throw new SimpleCommandExceptionType(Component.literal("Tool gift: " + detail)).create();
    }
}
