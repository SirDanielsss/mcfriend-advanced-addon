/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.face;
import net.minecraft.text.LiteralText;

import net.donila.friend.face.Aim;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemUsageContext;
import net.minecraft.util.registry.RegistryKey;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Formatting;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

public class EyeWand
extends Item {
    private static volatile Vec3d target;
    private static volatile RegistryKey<World> where;
    private static volatile Entity alive;

    public EyeWand(Item.Settings properties) {
        super(properties);
    }

    public static Vec3d target(World level) {
        RegistryKey<World> world3 = where;
        if (world3 == null || !world3.equals(level.getRegistryKey())) {
            return null;
        }
        Entity who2 = alive;
        if (who2 != null) {
            if (who2.removed || who2.getEntityWorld() != level) {
                alive = null;
            } else {
                return new Vec3d(who2.getX(), who2.getEyeY(), who2.getZ());
            }
        }
        return target;
    }

    public static boolean alive() {
        Entity who2 = alive;
        return who2 != null && !who2.removed;
    }

    public static void forget() {
        target = null;
        where = null;
        alive = null;
    }

    public ActionResult useOnBlock(ItemUsageContext context) {
        World level = context.getWorld();
        if (level.isClient) {
            return ActionResult.SUCCESS;
        }
        target = context.getHitPos();
        where = level.getRegistryKey();
        alive = null;
        EyeWand.say2(context.getPlayer(), String.format("[глаза] смотрит сюда: %.1f %.1f %.1f", EyeWand.target.x, EyeWand.target.y, EyeWand.target.z));
        return ActionResult.CONSUME;
    }

    public ActionResult useOnEntity(ItemStack stack, PlayerEntity user, LivingEntity entity, Hand hand) {
        World level = user.getEntityWorld();
        if (level.isClient) {
            return ActionResult.SUCCESS;
        }
        alive = entity;
        target = new Vec3d(entity.getX(), entity.getEyeY(), entity.getZ());
        where = level.getRegistryKey();
        EyeWand.say2(user, "[глаза] смотрит на " + entity.getName().getString() + " — цель живая, плавание слабее");
        return ActionResult.CONSUME;
    }

    public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
        if (!world.isClient) {
            EyeWand.forget();
            EyeWand.say2(user, "[глаза] отпустил, взгляд снова по ползункам");
        }
        return TypedActionResult.success(user.getStackInHand(hand), (boolean)world.isClient);
    }

    private static void say2(PlayerEntity whomDat, String what) {
        if (whomDat != null) {
            whomDat.sendMessage((Text)new LiteralText((String)what).formatted(Formatting.GRAY), true);
        }
    }

    public static float[] aim(Vec3d eye, Vec3d at, float headYaw, float headPitch, float sweep) {
        return Aim.pupil(eye.x, eye.y, eye.z, at.x, at.y, at.z, headYaw, headPitch, sweep);
    }
}

