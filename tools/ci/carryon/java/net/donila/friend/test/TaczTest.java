package net.donila.friend.test;

import java.lang.reflect.Method;
import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.entity.ModEntities;
import net.donila.friend.skills.BoryaSkills;
import net.donila.friend.skills.OpenSkills;
import net.donila.friend.task.TaczCombat;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraftforge.event.RegisterCommandsEvent;

final class TaczTest {
    private static final String BORYA = "ci_tacz_borya";
    private static final String THREAT = "ci_tacz_husk";

    private TaczTest() {}

    static void register(RegisterCommandsEvent event) {
        var root = Commands.literal("mcfriend_tacz_test").requires(source -> source.hasPermission(4));
        for (String phase : new String[]{"prepare", "shoot", "empty"}) {
            root.then(Commands.literal(phase).executes(context -> {
                var source = context.getSource();
                try {
                    check(source.getLevel(), phase);
                } catch (ReflectiveOperationException | RuntimeException error) {
                    McFriend.LOGGER.error("TaCZ gameplay acceptance failed in {}", phase, error);
                    throw new IllegalStateException("TaCZ gameplay acceptance failed in " + phase, error);
                }
                source.sendSuccess(() -> Component.literal("CI_TACZ_OK_" + phase), false);
                return 1;
            }));
        }
        event.getDispatcher().register(root);
    }

    private static void check(ServerLevel world, String phase) throws ReflectiveOperationException {
        var attack = TaczCombat.class.getDeclaredMethod("attack", BoryaEntity.class, Mob.class, long.class);
        attack.setAccessible(true);
        var gun = Class.forName("com.tacz.guns.api.item.IGun");
        var rounds = gun.getMethod("getCurrentAmmoCount", ItemStack.class);
        var roundsSet = gun.getMethod("setCurrentAmmoCount", ItemStack.class, int.class);
        var chamber = gun.getMethod("setBulletInBarrel", ItemStack.class, boolean.class);
        switch (phase) {
            case "prepare" -> {
                for (int x = 1; x <= 14; x++) {
                    for (int z = 2; z <= 6; z++) world.setBlockAndUpdate(new BlockPos(x, 99, z), Blocks.STONE.defaultBlockState());
                }
                BoryaEntity borya = ModEntities.BORYA.create(world);
                Mob enemy = EntityType.HUSK.create(world);
                Mob pig = EntityType.PIG.create(world);
                require(borya != null && enemy != null && pig != null, "creates entities");
                position(world, borya, BORYA, 3.5);
                position(world, enemy, THREAT, 11.5);
                position(world, pig, "ci_tacz_passive", 7.5);
                var item = BuiltInRegistries.ITEM.get(new ResourceLocation("tacz", "modern_kinetic_gun"));
                require(gun.isInstance(item), "registered TaCZ item");
                ItemStack stack = new ItemStack(item);
                gun.getMethod("setGunId", ItemStack.class, ResourceLocation.class)
                    .invoke(item, stack, new ResourceLocation("tacz", "glock_17"));
                Class<?> fireMode = Class.forName("com.tacz.guns.api.item.gun.FireMode");
                gun.getMethod("setFireMode", ItemStack.class, fireMode).invoke(item, stack, fireMode.getField("SEMI").get(null));
                roundsSet.invoke(item, stack, 7);
                chamber.invoke(item, stack, true);
                ((Mob) borya).setItemInHand(InteractionHand.MAIN_HAND, stack);
                OpenSkills.opens2("borya", BoryaSkills.TACZ_SINGLE);
                require(Boolean.FALSE.equals(attack.invoke(null, borya, enemy, world.getGameTime())), "refuses a shot through a passive mob");
                ((Entity) pig).discard();
                require(Boolean.TRUE.equals(attack.invoke(null, borya, enemy, world.getGameTime())), "draws a loaded weapon against a hostile mob");
            }
            case "shoot", "empty" -> {
                var boryas = world.getEntities(ModEntities.BORYA, who -> ((Entity) who).getTags().contains(BORYA));
                var enemies = world.getEntities(EntityType.HUSK, who -> ((Entity) who).getTags().contains(THREAT));
                require(!boryas.isEmpty() && !enemies.isEmpty(), "scene retained");
                BoryaEntity borya = boryas.get(0);
                Mob enemy = enemies.get(0);
                ((Entity) borya).setOnGround(true);
                ItemStack stack = ((Mob) borya).getMainHandItem();
                if (phase.equals("shoot")) {
                    require(Boolean.TRUE.equals(attack.invoke(null, borya, enemy, world.getGameTime())), "uses the TaCZ combat path");
                } else {
                    require((int) rounds.invoke(stack.getItem(), stack) < 7, "the native shot consumes ammunition");
                    roundsSet.invoke(stack.getItem(), stack, 0);
                    chamber.invoke(stack.getItem(), stack, false);
                    require(Boolean.FALSE.equals(attack.invoke(null, borya, enemy, world.getGameTime())), "refuses an empty magazine");
                }
            }
            default -> throw new IllegalArgumentException(phase);
        }
    }

    private static void position(ServerLevel world, Mob mob, String tag, double x) {
        Entity entity = mob;
        entity.setPos(x, 100, 4.5);
        entity.setOnGround(true);
        entity.setNoGravity(true);
        entity.addTag(tag);
        mob.setNoAi(true);
        world.addFreshEntity(entity);
    }

    private static void require(boolean condition, String reason) {
        if (!condition) throw new IllegalStateException("TaCZ: " + reason);
    }
}
