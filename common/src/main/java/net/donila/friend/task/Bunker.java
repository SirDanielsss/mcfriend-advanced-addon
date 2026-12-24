package net.donila.friend.task;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.move.Breaking;
import net.donila.friend.move.Terrain;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Plane;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

final class Bunker {
    static final int PLACES = 4;
    static final int PLACES_CLOSE = 2;
    static final double CLOSE = 3.0;
    static final int WAIT_CELL = 20;
    static final int PUSH_OFF_TIME_N = 2;
    static final int PUSH_OFF_EVERY = 12;
    static final double ON_PREP_PLACE = 0.8;
    final BlockPos lower;
    private final List<BlockPos> must = new ArrayList<>();
    final List<BlockPos> setDown = new ArrayList<>();
    private final List<Direction> sides = new ArrayList<>();
    private int top;
    private long placesIn;
    private int wait;
    private int notOnPrepGround;
    int pushed;
    private long pushedIn;

    private Bunker(BlockPos lower) {
        this.lower = lower.immutable();
    }

    static Bunker around(BoryaEntity who, ServerLevel world3, Mob offFrom) {
        if (!who.isInWater() && !who.isInLava()) {
            BlockPos lower = who.blockPosition();

            for (int i = 0; i < 3 && empty(world3, lower.below()); i++) {
                lower = lower.below();
            }

            if (!empty(world3, lower.below()) && (lower.equals(who.blockPosition()) || world3.getFluidState(lower).isEmpty())) {
                Bunker box = new Bunker(lower);
                return box.calculation(who, world3, offFrom) && !box.must.isEmpty() && Burrow.block(who) >= box.must.size() ? box : null;
            } else {
                return null;
            }
        } else {
            return null;
        }
    }

    private static boolean empty(ServerLevel world3, BlockPos where) {
        return world3.getBlockState(where).getCollisionShape(world3, where).isEmpty();
    }

    private boolean calculation(BoryaEntity who, ServerLevel world3, Mob offFrom) {
        this.must.clear();
        this.sides.clear();
        double feet = who.onGround() && this.lower.equals(who.blockPosition()) ? who.getY() : Terrain.footHeight(world3, this.lower);
        this.top = Mth.floor(feet + who.getBbHeight() - 0.001);
        this.sides.addAll(Plane.HORIZONTAL.stream().toList());
        if (offFrom != null) {
            double dx = offFrom.getX() - (this.lower.getX() + 0.5);
            double dz = offFrom.getZ() - (this.lower.getZ() + 0.5);
            this.sides.sort(Comparator.comparingDouble(toward -> -(toward.getStepX() * dx + toward.getStepZ() * dz)));
        }

        for (Direction sides : this.sides) {
            BlockPos nearby = this.lower.relative(sides);

            for (int y = this.lower.getY(); y <= this.top; y++) {
                if (!this.accountFor(world3, new BlockPos(nearby.getX(), y, nearby.getZ()))) {
                    return false;
                }
            }
        }

        return this.accountFor(world3, new BlockPos(this.lower.getX(), this.top + 1, this.lower.getZ()));
    }

    private boolean accountFor(ServerLevel world3, BlockPos where) {
        BlockState s = world3.getBlockState(where);
        if (s.isCollisionShapeFullBlock(world3, where)) {
            return true;
        }

        if (!s.isAir() && !s.canBeReplaced()) {
            return false;
        }

        this.must.add(where);
        return true;
    }

    boolean wait2() {
        return this.wait > 0;
    }

    boolean ready() {
        return this.must.isEmpty();
    }

    boolean onPrepPlace(BoryaEntity who) {
        double dx = who.getX() - (this.lower.getX() + 0.5);
        double dz = who.getZ() - (this.lower.getZ() + 0.5);
        double dy = who.getY() - this.lower.getY();
        return dx * dx + dz * dz <= 0.6400000000000001 && dy >= -1.5 && dy <= 3.5;
    }

    void hold(BoryaEntity who) {
        Vec3 v = who.getDeltaMovement();
        who.setDeltaMovement(0.0, v.y, 0.0);
        who.moveTo(this.lower.getX() + 0.5, who.getY(), this.lower.getZ() + 0.5, who.getYRot(), who.getXRot());
    }

    boolean building3(BoryaEntity who, ServerLevel world3) {
        long now2 = world3.getGameTime();
        this.hold(who);
        if (now2 < this.placesIn) {
            return true;
        }

        this.must.removeIf(whereX -> world3.getBlockState(whereX).isCollisionShapeFullBlock(world3, whereX));
        if (this.must.isEmpty()) {
            return true;
        }

        Mob angry = who.enemy().aim(who);
        BlockPos whereTo = null;
        double nearest = Double.MAX_VALUE;

        for (BlockPos where : this.must) {
            if (!occupied(who, world3, where)) {
                boolean roof = where.getX() == this.lower.getX() && where.getZ() == this.lower.getZ();
                double far = angry != null && !roof ? angry.distanceToSqr(Vec3.atCenterOf(where)) : 8.988465674311579E307;
                if (whereTo == null || far < nearest) {
                    whereTo = where;
                    nearest = far;
                }
            }
        }

        if (whereTo == null) {
            this.pushOff(who, world3, now2);
            return ++this.wait < 20;
        }

        if (!who.onGround() && whereTo.getX() == this.lower.getX() && whereTo.getZ() == this.lower.getZ() && this.notOnPrepGround++ < 20) {
            return true;
        }

        this.wait = 0;
        if (!Burrow.setDown2(who, world3, whereTo)) {
            return false;
        }

        this.must.remove(whereTo);
        this.setDown.add(whereTo);
        this.placesIn = now2 + (who.enemy().nearby(who, 3.0) ? 2 : 4);
        return true;
    }

    private void pushOff(BoryaEntity who, ServerLevel world3, long now2) {
        if (this.pushed < 2 && now2 >= this.pushedIn) {
            for (BlockPos where : this.must) {
                Iterator var7 = world3.getEntitiesOfClass(Mob.class, new AABB(where), who2 -> who2.isAlive() && Enemies.angry(who2)).iterator();
                if (var7.hasNext()) {
                    Mob angry = (Mob)var7.next();
                    this.pushed++;
                    this.pushedIn = now2 + 12L;
                    pushOff(who, angry);
                    return;
                }
            }
        }
    }

    static void pushOff(BoryaEntity who, Mob angry) {
        who.swing(InteractionHand.MAIN_HAND);
        who.playSound(SoundEvents.PLAYER_ATTACK_WEAK, 1.0F, 1.0F);
        Gaze.eye3(who, angry);
        angry.hurt(who.damageSources().mobAttack(who), 2.0F);
        McFriend.LOGGER.info("Боря: {} мешает спрятаться — ударил, чтобы отлетел", angry.getType().getDescription().getString());
    }

    private static boolean occupied(BoryaEntity who, ServerLevel world3, BlockPos where) {
        return !world3.getEntitiesOfClass(LivingEntity.class, new AABB(where), who2 -> who2.isAlive() && !who2.isSpectator()).isEmpty();
    }

    List<BlockPos> whatBreaks(BoryaEntity who, ServerLevel world3) {
        List<BlockPos> exit = new ArrayList<>();

        for (int i = this.sides.size() - 1; i >= 0 && exit.isEmpty(); i--) {
            BlockPos nearby = this.lower.relative(this.sides.get(i));
            List<BlockPos> sides = new ArrayList<>();

            for (int y = this.top; y >= this.lower.getY(); y--) {
                sides.add(new BlockPos(nearby.getX(), y, nearby.getZ()));
            }

            if (this.setDown.containsAll(sides)) {
                exit.addAll(sides);
            }
        }

        List<BlockPos> what = new ArrayList<>(exit);

        for (BlockPos where : this.setDown) {
            BlockState s = world3.getBlockState(where);
            if (!what.contains(where) && Breaking.ticks(world3, where, s, Burrow.bestFor(who, s)) <= 60.0) {
                what.add(where);
            }
        }

        return what.isEmpty() ? new ArrayList<>(this.setDown) : what;
    }
}
