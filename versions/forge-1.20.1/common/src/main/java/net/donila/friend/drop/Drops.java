package net.donila.friend.drop;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;
import java.util.function.UnaryOperator;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;

public final class Drops {
    public static final Predicate<ItemEntity> ANY = dropped -> true;
    public static final Predicate<ItemEntity> AGED = dropped -> !dropped.hasPickUpDelay();

    private Drops() {
    }

    public static List<Drops.Taken> gather(LivingEntity who, AABB where, UnaryOperator<ItemStack> into, Predicate<ItemEntity> wanted) {
        List<Drops.Taken> took = new ArrayList<>();

        for (ItemEntity dropped : who.level().getEntitiesOfClass(ItemEntity.class, where)) {
            if (dropped.isAlive() && wanted.test(dropped)) {
                ItemStack lying = dropped.getItem();
                int had = lying.getCount();
                ItemStack left = into.apply(lying);
                int taken = had - left.getCount();
                if (taken > 0) {
                    who.take(dropped, taken);
                    if (left.isEmpty()) {
                        dropped.discard();
                    } else {
                        dropped.setItem(left);
                    }

                    pop(who);
                    took.add(
                        new Drops.Taken(lying.copyWithCount(taken), dropped.getOwner() instanceof Player thrower ? thrower : null, dropped.getAge())
                    );
                }
            }
        }

        return took;
    }

    private static void pop(LivingEntity who) {
        float pitch = ((who.getRandom().nextFloat() - who.getRandom().nextFloat()) * 0.7F + 1.0F) * 2.0F;
        who.level().playSound(null, who.getX(), who.getY(), who.getZ(), SoundEvents.ITEM_PICKUP, SoundSource.NEUTRAL, 0.2F, pitch);
    }

    public static Predicate<ItemEntity> notFrom(Entity who) {
        return dropped -> dropped.getOwner() != who;
    }

    public record Taken(ItemStack what, Player from, int age) {
    }
}
