package net.donila.friend.task;

import java.util.UUID;
import net.donila.friend.McFriend;
import net.donila.friend.drop.Drops;
import net.donila.friend.entity.BoryaEntity;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Container;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

final class DeliverCarcass implements Task {
    private static final int RANGE = 8;
    private static final int WAIT = 200;
    private ItemEntity target;
    private UUID recipient;
    private UUID companion;
    private int retryAt;
    private int endAt;
    private boolean finished;

    @Override
    public String name() {
        return "несёт тушу";
    }

    @Override
    public int rank() {
        return 11;
    }

    @Override
    public boolean claims(BoryaEntity who) {
        if (!Butchercraft.option("carcasses") || who.tickCount < retryAt
            || !HouseholdChests.mayWork(who) || !who.tasks().behindByYou()
            || !(who.level() instanceof ServerLevel level)) return false;
        retryAt = who.tickCount + 20;
        Player player = who.tasks().boatCompanion();
        if (!available(who, player)) return false;
        companion = player.getUUID();
        if (recipient != null) {
            if (firstCarcass(who) < 0) recipient = null;
            else return recipient.equals(companion) && who.distanceToSqr(player) <= 9 && who.hasLineOfSight(player);
        }
        if (who.hasBagOverflow() || firstCarcass(who) >= 0) return false;
        double nearest = RANGE * RANGE;
        target = null;
        for (ItemEntity drop : level.getEntitiesOfClass(ItemEntity.class, who.getBoundingBox().inflate(RANGE),
            item -> eligible(who, player, item) && Pickup.lying(item))) {
            double distance = drop.distanceToSqr(who);
            if (distance < nearest) {
                nearest = distance;
                target = drop;
            }
        }
        return target != null;
    }

    @Override
    public void begin(BoryaEntity who) {
        finished = false;
        endAt = who.tickCount + WAIT;
    }

    @Override
    public void tick(BoryaEntity who) {
        Player player = who.level().getPlayerByUUID(companion);
        if (!available(who, player)) {
            finished = true;
            return;
        }
        if (target != null) {
            if (!eligible(who, player, target) || who.hasBagOverflow()) {
                finished = true;
                return;
            }
            if (!Pickup.tookOut2(who, target)) {
                if (who.goalsMove() == null || who.tickCount % 20 == 0) who.sendTo(target.blockPosition());
                return;
            }
            if (firstCarcass(who) >= 0 || !who.pull(target)) {
                finished = true;
                return;
            }
            recipient = companion;
            who.answer2(McFriend.id("butchercraft_carcass"), player);
            target = null;
            who.stop();
        }
        if (who.distanceToSqr(player) > 9 || !who.hasLineOfSight(player)) {
            finished = true;
            return;
        }
        give(who, player);
        finished = true;
    }

    private void give(BoryaEntity who, Player player) {
        int slot = firstCarcass(who);
        if (slot < 0) return;
        Container bag = who.bag();
        ItemStack stored = bag.getItem(slot);
        int before = stored.getCount();
        ItemStack offered = stored.copy();
        var inventory = player.getInventory();
        int slotInInventory = inventory.getSlotWithRemainingSpace(offered);
        if (slotInInventory < 0) slotInInventory = inventory.getFreeSlot();
        if (slotInInventory < 0) return;
        ItemStack existing = inventory.getItem(slotInInventory);
        int room = Math.min(offered.getMaxStackSize(), inventory.getMaxStackSize()) - existing.getCount();
        int moved = Math.min(room, before);
        if (moved <= 0) return;
        inventory.setItem(slotInInventory, offered.copyWithCount(existing.getCount() + moved));
        inventory.setChanged();
        offered.shrink(moved);
        if (offered.getCount() == before) return;
        bag.setItem(slot, offered);
        bag.setChanged();
        if (firstCarcass(who) < 0) recipient = null;
        if (Butchercraft.option("diary")) {
            who.diary().write(who.level().getGameTime(), "принесли целую тушу", player.getScoreboardName(),
                stored.getHoverName().getString(), before - offered.getCount(), name());
        }
    }

    private static boolean eligible(BoryaEntity who, Player player, ItemEntity item) {
        return item.isAlive() && item.distanceToSqr(who) <= RANGE * RANGE && Drops.AGED.test(item)
            && (item.getOwner() == null || item.getOwner() == player)
            && Butchercraft.carcass(item.getItem()) && who.hasLineOfSight(item);
    }

    private static boolean available(BoryaEntity who, Player player) {
        return player != null && player.isAlive() && !player.isSpectator() && player.level() == who.level()
            && who.distanceToSqr(player) <= 144 && !knife(player.getMainHandItem()) && !knife(player.getOffhandItem());
    }

    private static boolean knife(ItemStack stack) {
        return Butchercraft.knife(stack);
    }

    private static int firstCarcass(BoryaEntity who) {
        for (int slot = 0; slot < HouseholdChests.SLOT_SACK; slot++) {
            if (Butchercraft.carcass(who.bag().getItem(slot))) return slot;
        }
        return -1;
    }

    @Override
    public boolean done(BoryaEntity who) {
        return finished || !Butchercraft.option("carcasses") || who.tickCount >= endAt;
    }

    @Override
    public void end(BoryaEntity who) {
        who.stop();
        target = null;
        companion = null;
        retryAt = who.tickCount + 40;
    }

    boolean reserves(ItemStack stack) {
        return (recipient != null || Butchercraft.option("carcasses")) && Butchercraft.carcass(stack);
    }

    void save(CompoundTag tag) {
        if (recipient != null) tag.putUUID("ButchercraftRecipient", recipient);
    }

    void load(CompoundTag tag) {
        recipient = tag.hasUUID("ButchercraftRecipient") ? tag.getUUID("ButchercraftRecipient") : null;
    }
}
