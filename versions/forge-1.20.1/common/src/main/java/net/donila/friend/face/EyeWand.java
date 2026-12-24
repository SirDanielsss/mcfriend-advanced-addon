package net.donila.friend.face;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public class EyeWand extends Item {
    private static volatile Vec3 target;
    private static volatile ResourceKey<Level> where;
    private static volatile Entity alive;

    public EyeWand(Properties properties) {
        super(properties);
    }

    public static Vec3 target(Level level) {
        ResourceKey<Level> world3 = where;
        if (world3 != null && world3.equals(level.dimension())) {
            Entity who2 = alive;
            if (who2 != null) {
                if (!who2.isRemoved() && who2.level() == level) {
                    return who2.getEyePosition();
                }

                alive = null;
            }

            return target;
        } else {
            return null;
        }
    }

    public static boolean alive() {
        Entity who2 = alive;
        return who2 != null && !who2.isRemoved();
    }

    public static void forget() {
        target = null;
        where = null;
        alive = null;
    }

    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        if (level.isClientSide) {
            return InteractionResult.SUCCESS;
        }

        target = context.getClickLocation();
        where = level.dimension();
        alive = null;
        say2(context.getPlayer(), String.format("[глаза] смотрит сюда: %.1f %.1f %.1f", target.x, target.y, target.z));
        return InteractionResult.CONSUME;
    }

    public InteractionResult interactLivingEntity(ItemStack stack, Player user, LivingEntity entity, InteractionHand hand) {
        Level level = user.level();
        if (level.isClientSide) {
            return InteractionResult.SUCCESS;
        }

        alive = entity;
        target = entity.getEyePosition();
        where = level.dimension();
        say2(user, "[глаза] смотрит на " + entity.getName().getString() + " — цель живая, плавание слабее");
        return InteractionResult.CONSUME;
    }

    public InteractionResultHolder<ItemStack> use(Level world, Player user, InteractionHand hand) {
        if (!world.isClientSide) {
            forget();
            say2(user, "[глаза] отпустил, взгляд снова по ползункам");
        }

        return InteractionResultHolder.sidedSuccess(user.getItemInHand(hand), world.isClientSide);
    }

    private static void say2(Player whomDat, String what) {
        if (whomDat != null) {
            whomDat.displayClientMessage(Component.literal(what).withStyle(ChatFormatting.GRAY), true);
        }
    }

    public static float[] aim(Vec3 eye, Vec3 at, float headYaw, float headPitch, float sweep) {
        return Aim.pupil(eye.x, eye.y, eye.z, at.x, at.y, at.z, headYaw, headPitch, sweep);
    }
}
