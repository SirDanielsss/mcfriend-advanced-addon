/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.task;
import net.minecraft.entity.damage.DamageSource;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.move.Breaking;
import net.donila.friend.move.Terrain;
import net.donila.friend.task.Burrow;
import net.donila.friend.task.Enemies;
import net.donila.friend.task.Gaze;
import net.minecraft.block.BlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.Vec3i;
import net.minecraft.world.BlockView;

final class Bunker {
    static final int PLACES = 4;
    static final int PLACES_CLOSE = 2;
    static final double CLOSE = 3.0;
    static final int WAIT_CELL = 20;
    static final int PUSH_OFF_TIME_N = 2;
    static final int PUSH_OFF_EVERY = 12;
    static final double ON_PREP_PLACE = 0.8;
    final BlockPos lower;
    private final List<BlockPos> must = new ArrayList<BlockPos>();
    final List<BlockPos> setDown = new ArrayList<BlockPos>();
    private final List<Direction> sides = new ArrayList<Direction>();
    private int top;
    private long placesIn;
    private int wait;
    private int notOnPrepGround;
    int pushed;
    private long pushedIn;

    private Bunker(BlockPos lower) {
        this.lower = lower.toImmutable();
    }

    static Bunker around(BoryaEntity who, ServerWorld world3, MobEntity offFrom) {
        if (who.isTouchingWater() || who.isInLava()) {
            return null;
        }
        BlockPos lower = who.getBlockPos();
        for (int i = 0; i < 3 && Bunker.empty(world3, lower.down()); ++i) {
            lower = lower.down();
        }
        if (Bunker.empty(world3, lower.down()) || !lower.equals(who.getBlockPos()) && !world3.getFluidState(lower).isEmpty()) {
            return null;
        }
        Bunker box = new Bunker(lower);
        if (!box.calculation(who, world3, offFrom) || box.must.isEmpty() || Burrow.block(who) < box.must.size()) {
            return null;
        }
        return box;
    }

    private static boolean empty(ServerWorld world3, BlockPos where) {
        return world3.getBlockState(where).getCollisionShape((BlockView)world3, where).isEmpty();
    }

    private boolean calculation(BoryaEntity who, ServerWorld world3, MobEntity offFrom) {
        this.must.clear();
        this.sides.clear();
        double feet = who.isOnGround() && this.lower.equals(who.getBlockPos()) ? who.getY() : Terrain.footHeight((BlockView)world3, this.lower);
        this.top = MathHelper.floor((double)(feet + (double)who.getHeight() - 0.001));
        this.sides.addAll(Direction.Type.HORIZONTAL.stream().toList());
        if (offFrom != null) {
            double dx = offFrom.getX() - ((double)this.lower.getX() + 0.5);
            double dz = offFrom.getZ() - ((double)this.lower.getZ() + 0.5);
            this.sides.sort(Comparator.comparingDouble(toward -> -((double)toward.getOffsetX() * dx + (double)toward.getOffsetZ() * dz)));
        }
        for (Direction sides : this.sides) {
            BlockPos nearby = this.lower.offset(sides);
            for (int y = this.lower.getY(); y <= this.top; ++y) {
                if (this.accountFor(world3, new BlockPos(nearby.getX(), y, nearby.getZ()))) continue;
                return false;
            }
        }
        return this.accountFor(world3, new BlockPos(this.lower.getX(), this.top + 1, this.lower.getZ()));
    }

    private boolean accountFor(ServerWorld world3, BlockPos where) {
        BlockState s = world3.getBlockState(where);
        if (s.isFullCube((BlockView)world3, where)) {
            return true;
        }
        if (s.isAir() || s.getMaterial().isReplaceable()) {
            this.must.add(where);
            return true;
        }
        return false;
    }

    boolean wait2() {
        return this.wait > 0;
    }

    boolean ready() {
        return this.must.isEmpty();
    }

    boolean onPrepPlace(BoryaEntity who) {
        double dx = who.getX() - ((double)this.lower.getX() + 0.5);
        double dz = who.getZ() - ((double)this.lower.getZ() + 0.5);
        double dy = who.getY() - (double)this.lower.getY();
        return dx * dx + dz * dz <= 0.6400000000000001 && dy >= -1.5 && dy <= 3.5;
    }

    void hold(BoryaEntity who) {
        Vec3d v = who.getVelocity();
        who.setVelocity(0.0, v.y, 0.0);
        who.refreshPositionAndAngles((double)this.lower.getX() + 0.5, who.getY(), (double)this.lower.getZ() + 0.5, who.getYaw(0.0f), who.getPitch(0.0f));
    }

    boolean building3(BoryaEntity who, ServerWorld world3) {
        long now2 = world3.getTime();
        this.hold(who);
        if (now2 < this.placesIn) {
            return true;
        }
        this.must.removeIf(where -> world3.getBlockState(where).isFullCube((BlockView)world3, where));
        if (this.must.isEmpty()) {
            return true;
        }
        MobEntity angry = who.enemy().aim(who);
        BlockPos whereTo = null;
        double nearest = Double.MAX_VALUE;
        for (BlockPos where2 : this.must) {
            double far;
            if (Bunker.occupied(who, world3, where2)) continue;
            boolean roof = where2.getX() == this.lower.getX() && where2.getZ() == this.lower.getZ();
            double d = far = angry == null || roof ? 8.988465674311579E307 : angry.squaredDistanceTo(Vec3d.ofCenter((Vec3i)where2));
            if (whereTo != null && !(far < nearest)) continue;
            whereTo = where2;
            nearest = far;
        }
        if (whereTo == null) {
            this.pushOff(who, world3, now2);
            return ++this.wait < 20;
        }
        if (!who.isOnGround() && whereTo.getX() == this.lower.getX() && whereTo.getZ() == this.lower.getZ() && this.notOnPrepGround++ < 20) {
            return true;
        }
        this.wait = 0;
        if (!Burrow.setDown2(who, world3, whereTo)) {
            return false;
        }
        this.must.remove(whereTo);
        this.setDown.add(whereTo);
        this.placesIn = now2 + (long)(who.enemy().nearby(who, 3.0) ? 2 : 4);
        return true;
    }

    private void pushOff(BoryaEntity who, ServerWorld world3, long now2) {
        if (this.pushed >= 2 || now2 < this.pushedIn) {
            return;
        }
        for (BlockPos where : this.must) {
            Iterator iterator = world3.getEntitiesByClass(MobEntity.class, new Box(where), who2 -> who2.isAlive() && Enemies.angry(who2)).iterator();
            if (!iterator.hasNext()) continue;
            MobEntity angry = (MobEntity)iterator.next();
            ++this.pushed;
            this.pushedIn = now2 + 12L;
            Bunker.pushOff(who, angry);
            return;
        }
    }

    static void pushOff(BoryaEntity who, MobEntity angry) {
        who.swingHand(Hand.MAIN_HAND);
        who.playSound(SoundEvents.ENTITY_PLAYER_ATTACK_WEAK, 1.0f, 1.0f);
        Gaze.eye3(who, (Entity)angry);
        angry.damage(DamageSource.mob((LivingEntity)who), 2.0f);
        McFriend.LOGGER.info("Боря: {} мешает спрятаться — ударил, чтобы отлетел", angry.getType().getName().getString());
    }

    private static boolean occupied(BoryaEntity who, ServerWorld world3, BlockPos where) {
        return !world3.getEntitiesByClass(LivingEntity.class, new Box(where), who2 -> who2.isAlive() && !who2.isSpectator()).isEmpty();
    }

    List<BlockPos> whatBreaks(BoryaEntity who, ServerWorld world3) {
        ArrayList exit = new ArrayList();
        for (int i = this.sides.size() - 1; i >= 0 && exit.isEmpty(); --i) {
            BlockPos nearby = this.lower.offset(this.sides.get(i));
            ArrayList<BlockPos> sides = new ArrayList<BlockPos>();
            for (int y = this.top; y >= this.lower.getY(); --y) {
                sides.add(new BlockPos(nearby.getX(), y, nearby.getZ()));
            }
            if (!this.setDown.containsAll(sides)) continue;
            exit.addAll(sides);
        }
        ArrayList<BlockPos> what = new ArrayList<BlockPos>(exit);
        for (BlockPos where : this.setDown) {
            BlockState s = world3.getBlockState(where);
            if (what.contains(where) || !(Breaking.ticks((BlockView)world3, where, s, Burrow.bestFor(who, s)) <= 60.0)) continue;
            what.add(where);
        }
        return what.isEmpty() ? new ArrayList<BlockPos>(this.setDown) : what;
    }
}

