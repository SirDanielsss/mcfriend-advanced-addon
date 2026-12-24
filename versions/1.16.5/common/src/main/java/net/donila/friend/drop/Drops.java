/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.drop;
import net.donila.friend.shim.ItemOwner;
import net.donila.friend.shim.Stacks;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;
import java.util.function.UnaryOperator;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.Box;

public final class Drops {
    public static final Predicate<ItemEntity> ANY = dropped -> true;
    public static final Predicate<ItemEntity> AGED = dropped -> !dropped.cannotPickup();

    private Drops() {
    }

    public static List<Taken> gather(LivingEntity who, Box where, UnaryOperator<ItemStack> into, Predicate<ItemEntity> wanted) {
        ArrayList<Taken> took = new ArrayList<Taken>();
        for (ItemEntity dropped : who.getEntityWorld().getNonSpectatingEntities(ItemEntity.class, where)) {
            PlayerEntity thrower;
            ItemStack left;
            ItemStack lying;
            int had;
            int taken;
            if (!dropped.isAlive() || !wanted.test(dropped) || (taken = (had = (lying = dropped.getStack()).getCount()) - (left = (ItemStack)into.apply(lying)).getCount()) <= 0) continue;
            who.sendPickup((Entity)dropped, taken);
            if (left.isEmpty()) {
                dropped.remove();
            } else {
                dropped.setStack(left);
            }
            Drops.pop(who);
            Entity entity = ItemOwner.of(dropped);
            took.add(new Taken(Stacks.copyWithCount(lying, taken), entity instanceof PlayerEntity ? (thrower = (PlayerEntity)entity) : null, dropped.getItemAge()));
        }
        return took;
    }

    private static void pop(LivingEntity who) {
        float pitch = ((who.getEntityWorld().random.nextFloat() - who.getEntityWorld().random.nextFloat()) * 0.7f + 1.0f) * 2.0f;
        who.getEntityWorld().playSound(null, who.getX(), who.getY(), who.getZ(), SoundEvents.ENTITY_ITEM_PICKUP, SoundCategory.NEUTRAL, 0.2f, pitch);
    }

    public static Predicate<ItemEntity> notFrom(Entity who) {
        return dropped -> ItemOwner.of(dropped) != who;
    }

    public record Taken(ItemStack what, PlayerEntity from, int age) {
    }
}

