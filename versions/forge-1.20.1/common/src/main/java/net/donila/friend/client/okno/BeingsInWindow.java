package net.donila.friend.client.okno;

import net.donila.friend.platform.ClientOnly;

import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.ints.IntOpenHashSet;
import java.util.ArrayDeque;
import java.util.ArrayList;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import java.util.List;
import java.util.Objects;
import net.donila.friend.mixin.FallingBlockAccess;
import net.donila.friend.mixin.HangingAccess;
import net.donila.friend.mixin.ItemAgeAccess;
import net.donila.friend.mixin.OrbAccess;
import net.donila.friend.mixin.SynchedEntityDataAccess;
import net.donila.friend.okno.BoryaWindowBeings;
import net.donila.friend.okno.BoryaWindowFigure;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.RemotePlayer;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.syncher.SynchedEntityData.DataItem;
import net.minecraft.network.syncher.SynchedEntityData.DataValue;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.decoration.HangingEntity;
import net.minecraft.world.entity.item.FallingBlockEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;

@ClientOnly
public final class BeingsInWindow {
    private static final Int2ObjectOpenHashMap<Entity> COPIES = new Int2ObjectOpenHashMap();
    private static List<BoryaWindowBeings.Being> last = List.of();
    private static final ArrayDeque<BoryaWindowBeings> WAIT = new ArrayDeque<>();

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
            appliedPacket(packet);
        } else {
            for (Entity copies : COPIES.values()) {
                copies.xo = copies.getX();
                copies.yo = copies.getY();
                copies.zo = copies.getZ();
                copies.yRotO = copies.getYRot();
                copies.xRotO = copies.getXRot();
                if (copies instanceof LivingEntity alive) {
                    alive.yBodyRotO = alive.yBodyRot;
                    alive.yHeadRotO = alive.yHeadRot;
                    alive.oAttackAnim = alive.attackAnim;
                    alive.calculateEntityAnimation(false);
                }
            }
        }
    }

    private static void appliedPacket(BoryaWindowBeings packet) {
        Minecraft game = Minecraft.getInstance();
        if (game.level != null && game.screen instanceof BoryaWindowScreen) {
            IntOpenHashSet exists = new IntOpenHashSet();

            for (BoryaWindowBeings.Being with : packet.who2()) {
                exists.add(with.number());
                Entity copies = (Entity)COPIES.get(with.number());
                boolean newName = copies == null || copies.level() != game.level || !BuiltInRegistries.ENTITY_TYPE.getKey(copies.getType()).equals(with.kind());
                if (newName) {
                    copies = withDoes(with, game.level);
                    if (copies == null) {
                        COPIES.remove(with.number());
                        continue;
                    }

                    COPIES.put(with.number(), copies);
                }

                applied(copies, with, newName);
            }

            COPIES.keySet().retainAll(exists);
            last = packet.who2();
        }
    }

    private static Entity withDoes(BoryaWindowBeings.Being with, ClientLevel world3) {
        if (with.profile() != null) {
            return new RemotePlayer(world3, with.profile());
        }

        EntityType<?> kind = (EntityType<?>)BuiltInRegistries.ENTITY_TYPE.get(with.kind());

        try {
            Entity copies = kind.create(world3);
            if (copies instanceof FallingBlockEntity) {
                ((FallingBlockAccess)copies).mcfriend$block(Block.stateById(with.special()));
            } else if (copies instanceof HangingEntity) {
                ((HangingAccess)copies).mcfriend$sides(Direction.from3DDataValue(with.special()));
            } else if (copies instanceof ExperienceOrb) {
                ((OrbAccess)copies).mcfriend$experience(with.special());
            }

            return copies;
        } catch (RuntimeException e) {
            return null;
        }
    }

    private static void applied(Entity copies, BoryaWindowBeings.Being with, boolean newName) {
        if (copies instanceof LivingEntity alive) {
            for (int i = 0; i < BoryaWindowFigure.PLACE.size() && i < with.thing().size(); i++) {
                EquipmentSlot place3 = BoryaWindowFigure.PLACE.get(i);
                ItemStack came = with.thing().get(i);
                if (!ItemStack.matches(alive.getItemBySlot(place3), came)) {
                    alive.setItemSlot(place3, came.copy());
                }
            }
        }

        Int2ObjectMap<DataItem<?>> my = ((SynchedEntityDataAccess)copies.getEntityData()).mcfriend$all();
        List<DataValue<?>> newOnes = new ArrayList<>();

        for (DataValue<?> ch : with.numbers()) {
            DataItem<?> my2 = my.get(ch.id());
            if (my2 != null && my2.getAccessor().getSerializer() == ch.serializer() && !equal(my2.getValue(), ch.value())) {
                newOnes.add(ch);
            }
        }

        if (!newOnes.isEmpty()) {
            copies.getEntityData().assignValues(newOnes);
        }

        copies.xo = newName ? with.x() : copies.getX();
        copies.yo = newName ? with.y() : copies.getY();
        copies.zo = newName ? with.z() : copies.getZ();
        copies.yRotO = newName ? with.turns() : copies.getYRot();
        copies.xRotO = newName ? with.tilt() : copies.getXRot();
        copies.setPos(with.x(), with.y(), with.z());
        copies.setYRot(with.turns());
        copies.setXRot(with.tilt());
        copies.tickCount = with.tick();
        if (copies instanceof ItemEntity object) {
            ((ItemAgeAccess)object).mcfriend$age(with.tick());
        }

        if (copies instanceof LivingEntity alive) {
            alive.yBodyRotO = newName ? with.body() : alive.yBodyRot;
            alive.yHeadRotO = newName ? with.head() : alive.yHeadRot;
            alive.yBodyRot = with.body();
            alive.yHeadRot = with.head();
            alive.calculateEntityAnimation(false);
            alive.oAttackAnim = newName ? with.windup() : alive.attackAnim;
            alive.attackAnim = with.windup();
            alive.swingingArm = with.rightSide() ? InteractionHand.MAIN_HAND : InteractionHand.OFF_HAND;
            alive.hurtTime = with.pain();
            alive.deathTime = with.deaths();
        }
    }

    private static boolean equal(Object was, Object arrived) {
        return was instanceof ItemStack a && arrived instanceof ItemStack b ? ItemStack.matches(a, b) : Objects.equals(was, arrived);
    }

    static List<Entity> whomGen() {
        Minecraft game = Minecraft.getInstance();
        List<Entity> whomGen = new ArrayList<>();
        if (game.level == null) {
            return whomGen;
        }

        for (BoryaWindowBeings.Being with : last) {
            Entity itself = game.level.getEntity(with.number());
            if (itself != null && BuiltInRegistries.ENTITY_TYPE.getKey(itself.getType()).equals(with.kind())) {
                whomGen.add(itself);
            } else if (COPIES.get(with.number()) != null) {
                whomGen.add((Entity)COPIES.get(with.number()));
            }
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
