/*
 * Decompiled with CFR 0.152.
 * Порт 1.21.1 -> 1.16.5 (yarn), сверено javap:
 * - DataTracker.SerializedEntry (1.21) НЕ существует; контракт.payload числа = List<DataTracker.Entry<?>>,
 *   id/handler/value -> getData().getId()/getData().getType()/get(); writeUpdatedEntries(List<Entry<?>>).
 * - SynchedEntityDataAccess.mcfriend$все() в 1.16.5 = Map<Integer, DataTracker.Entry<?>> (не массив).
 * - Entity.setYaw/setPitch (1.21) -> публичные поля yaw/pitch; getLerpedPos тут не используется.
 * - LivingEntity.updateLimbs(boolean) (1.21) в 1.16.5 = method_29242 (не маппится); формула воспроизведена
 *   inline по байткоду (lastLimbDistance/limbDistance/limbAngle, sqrt(dx²+dy²+dz²)*4, clamp 1, lerp 0.4).
 */
package net.donila.friend.client.okno;

import net.donila.friend.platform.ClientOnly;

import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.ints.IntCollection;
import it.unimi.dsi.fastutil.ints.IntOpenHashSet;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import net.donila.friend.mixin.FallingBlockAccess;
import net.donila.friend.mixin.HangingAccess;
import net.donila.friend.mixin.ItemAgeAccess;
import net.donila.friend.mixin.OrbAccess;
import net.donila.friend.mixin.SynchedEntityDataAccess;
import net.donila.friend.okno.BoryaWindowBeings;
import net.donila.friend.okno.BoryaWindowFigure;
import net.minecraft.block.Block;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.OtherClientPlayerEntity;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.ExperienceOrbEntity;
import net.minecraft.entity.FallingBlockEntity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.decoration.AbstractDecorationEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.registry.Registry;
import net.minecraft.util.Hand;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

@ClientOnly
public final class BeingsInWindow {
    private static final Int2ObjectOpenHashMap<Entity> COPIES = new Int2ObjectOpenHashMap();
    private static List<BoryaWindowBeings.Being> last = List.of();
    private static final ArrayDeque<BoryaWindowBeings> WAIT = new ArrayDeque();

    private BeingsInWindow() {
    }

    static void accepted2(BoryaWindowBeings packet) {
        WAIT.add(packet);
        while (WAIT.size() > 3) {
            WAIT.poll();
        }
    }

    static void tick() {
        BoryaWindowBeings packet = WAIT.poll();
        if (packet != null) {
            BeingsInWindow.appliedPacket(packet);
        }
    }

    private static void appliedPacket(BoryaWindowBeings packet) {
        MinecraftClient game = MinecraftClient.getInstance();
        if (game.world == null || !(game.currentScreen instanceof BoryaWindowScreen)) {
            return;
        }
        IntOpenHashSet exists = new IntOpenHashSet();
        for (BoryaWindowBeings.Being with : packet.who2()) {
            boolean newName;
            exists.add(with.number());
            Entity copies = (Entity)COPIES.get(with.number());
            boolean bl = newName = copies == null || copies.getEntityWorld() != game.world || !Registry.ENTITY_TYPE.getId(copies.getType()).equals(with.kind());
            if (newName) {
                copies = BeingsInWindow.withDoes(with, game.world);
                if (copies == null) {
                    COPIES.remove(with.number());
                    continue;
                }
                COPIES.put(with.number(), copies);
            }
            BeingsInWindow.applied(copies, with, newName);
        }
        COPIES.keySet().retainAll((IntCollection)exists);
        last = packet.who2();
    }

    private static Entity withDoes(BoryaWindowBeings.Being with, ClientWorld world3) {
        if (with.profile() != null) {
            return new OtherClientPlayerEntity(world3, with.profile());
        }
        EntityType<?> kind = (EntityType<?>)Registry.ENTITY_TYPE.get(with.kind());
        try {
            Entity copies = kind.create((World)world3);
            if (copies instanceof FallingBlockEntity) {
                ((FallingBlockAccess)copies).mcfriendBlock(Block.getStateFromRawId(with.special()));
            } else if (copies instanceof AbstractDecorationEntity) {
                ((HangingAccess)copies).mcfriendSides(Direction.byId(with.special()));
            } else if (copies instanceof ExperienceOrbEntity) {
                ((OrbAccess)copies).mcfriendExperience(with.special());
            }
            return copies;
        }
        catch (RuntimeException e) {
            return null;
        }
    }

    private static void applied(Entity copies, BoryaWindowBeings.Being with, boolean newName) {
        if (copies instanceof LivingEntity) {
            LivingEntity alive = (LivingEntity)copies;
            for (int i = 0; i < BoryaWindowFigure.PLACE.size() && i < with.thing().size(); ++i) {
                EquipmentSlot place3 = BoryaWindowFigure.PLACE.get(i);
                ItemStack came = with.thing().get(i);
                if (ItemStack.areEqual((ItemStack)alive.getEquippedStack(place3), (ItemStack)came)) continue;
                alive.equipStack(place3, came.copy());
            }
        }
        Map<Integer, DataTracker.Entry<?>> my = ((SynchedEntityDataAccess)copies.getDataTracker()).mcfriendAll();
        ArrayList<DataTracker.Entry<?>> newOnes = new ArrayList<DataTracker.Entry<?>>();
        for (DataTracker.Entry<?> ch : with.numbers()) {
            int id = ch.getData().getId();
            DataTracker.Entry<?> my2 = id >= 0 ? (DataTracker.Entry<?>)my.get(id) : null;
            if (my2 == null || my2.getData().getType() != ch.getData().getType() || BeingsInWindow.equal(my2.get(), ch.get())) continue;
            newOnes.add(ch);
        }
        if (!newOnes.isEmpty()) {
            copies.getDataTracker().writeUpdatedEntries(newOnes);
        }
        copies.prevX = newName ? with.x() : copies.getX();
        copies.prevY = newName ? with.y() : copies.getY();
        copies.prevZ = newName ? with.z() : copies.getZ();
        copies.prevYaw = newName ? with.turns() : copies.yaw;
        copies.prevPitch = newName ? with.tilt() : copies.pitch;
        copies.setPosition(with.x(), with.y(), with.z());
        copies.yaw = with.turns();
        copies.pitch = with.tilt();
        copies.age = with.tick();
        if (copies instanceof ItemEntity) {
            ItemEntity object = (ItemEntity)copies;
            ((ItemAgeAccess)object).mcfriendAge(with.tick());
        }
        if (copies instanceof LivingEntity) {
            LivingEntity alive = (LivingEntity)copies;
            alive.prevBodyYaw = newName ? with.body() : alive.bodyYaw;
            alive.prevHeadYaw = newName ? with.head() : alive.headYaw;
            alive.bodyYaw = with.body();
            alive.headYaw = with.head();
            BeingsInWindow.updateLimbs(alive);
            alive.lastHandSwingProgress = newName ? with.windup() : alive.handSwingProgress;
            alive.handSwingProgress = with.windup();
            alive.preferredHand = with.rightSide() ? Hand.MAIN_HAND : Hand.OFF_HAND;
            alive.hurtTime = with.pain();
            alive.deathTime = with.deaths();
        }
    }

    /* LivingEntity.updateLimbs(false) 1.21 == method_29242(this, false) 1.16.5 (байткод сверен). */
    private static void updateLimbs(LivingEntity alive) {
        alive.lastLimbDistance = alive.limbDistance;
        double dx = alive.getX() - alive.prevX;
        double dz = alive.getZ() - alive.prevZ;
        float g = MathHelper.sqrt(dx * dx + dz * dz) * 4.0f;
        if (g > 1.0f) {
            g = 1.0f;
        }
        alive.limbDistance += (g - alive.limbDistance) * 0.4f;
        alive.limbAngle += alive.limbDistance;
    }

    private static boolean equal(Object was, Object arrived) {
        if (was instanceof ItemStack) {
            ItemStack a = (ItemStack)was;
            if (arrived instanceof ItemStack) {
                ItemStack b = (ItemStack)arrived;
                return ItemStack.areEqual((ItemStack)a, (ItemStack)b);
            }
        }
        return Objects.equals(was, arrived);
    }

    static List<Entity> whomGen() {
        MinecraftClient game = MinecraftClient.getInstance();
        ArrayList<Entity> whomGen = new ArrayList<Entity>();
        if (game.world == null) {
            return whomGen;
        }
        for (BoryaWindowBeings.Being with : last) {
            Entity itself = game.world.getEntityById(with.number());
            if (itself != null && Registry.ENTITY_TYPE.getId(itself.getType()).equals(with.kind())) {
                whomGen.add(itself);
                continue;
            }
            if (COPIES.get(with.number()) == null) continue;
            whomGen.add((Entity)COPIES.get(with.number()));
        }
        return whomGen;
    }

    static void clearAway() {
        WAIT.clear();
        BoryaWindowScreen.forgetsDoll();
        COPIES.clear();
        last = List.of();
    }
}
