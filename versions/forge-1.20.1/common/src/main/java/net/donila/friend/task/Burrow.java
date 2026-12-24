package net.donila.friend.task;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;
import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.entity.BoryaSack;
import net.donila.friend.home.HomeGuess;
import net.donila.friend.home.HomeMemory;
import net.donila.friend.home.Zones;
import net.donila.friend.move.Breaking;
import net.donila.friend.move.Moves;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Plane;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.gameevent.GameEvent.Context;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public final class Burrow {
    static final double HOME_NEAREST = 16.0;
    static final int WALL_NEAREST = 4;
    static final int DOWN_NEAREST = 2;
    static final double DIG_LONG = 60.0;
    static final int GO_LONG = 400;
    static final int PLACES = 5;
    static final int SWING = 6;
    final Burrow.Kind kind;
    final BlockPos stands2;
    final List<BlockPos> dig2;
    final BlockPos lieDown;
    final Direction along;
    final List<BlockPos> closes2;
    final List<BlockPos> opens2;
    Burrow.Step step2 = Burrow.Step.GO;
    private int trip = -1;
    private int went;
    private int number;
    private int pause;
    static final double ANGRY_NEARBY = 5.0;
    private int pushed;
    private long pushedIn;
    boolean layDown;
    private static final double HOME_NOT_DIG = 48.0;
    private static final Map<Object, Burrow.Move> MOVE = new WeakHashMap<>();

    private Burrow(Burrow.Kind kind, BlockPos stands2, List<BlockPos> dig2, BlockPos lieDown, Direction along, List<BlockPos> closes2, List<BlockPos> opens2) {
        this.kind = kind;
        this.stands2 = stands2;
        this.dig2 = dig2;
        this.lieDown = lieDown;
        this.along = along;
        this.closes2 = closes2;
        this.opens2 = opens2;
    }

    @Override
    public String toString() {
        return switch (this.kind) {
            case HOME -> "в дом, " + this.lieDown.toShortString();
            case WALL -> "ниша в стене у " + this.stands2.toShortString();
            case DOWN -> "канава у " + this.stands2.toShortString();
        };
    }

    static Burrow found(BoryaEntity who, ServerLevel world3) {
        Burrow home = inHome(who, world3);
        return home != null ? home : foundWithoutHome(who, world3);
    }

    static Burrow foundWithoutHome(BoryaEntity who, ServerLevel world3) {
        Burrow wall = inWall(who, world3);
        Burrow burrow = wall != null ? wall : down(who, world3);
        return burrow != null && burrow.digHome(placeHome(who, world3, 48.0)) ? null : burrow;
    }

    private boolean digHome(Set<BlockPos> home) {
        if (home.isEmpty()) {
            return false;
        }

        if (home.contains(this.stands2)) {
            return true;
        }

        for (BlockPos toward : this.dig2) {
            if (home.contains(toward)) {
                return true;
            }

            for (Direction sides : Direction.values()) {
                if (home.contains(toward.relative(sides))) {
                    return true;
                }
            }
        }

        return false;
    }

    public static Set<BlockPos> placeHome(BoryaEntity who, ServerLevel world3, double radius) {
        HomeMemory.Home home = who.home().home();
        if (home != null && home.cornerX().length >= 3 && !(Math.hypot(who.getX() - home.x(), who.getZ() - home.z()) > radius)) {
            double[] x = new double[home.cornerX().length];
            double[] z = new double[home.cornerZ().length];

            for (int i = 0; i < x.length; i++) {
                x[i] = home.cornerX()[i];
                z[i] = home.cornerZ()[i];
            }

            Set<BlockPos> place2 = new LinkedHashSet<>();

            for (BlockPos p : HomeGuess.place2(world3, new Zones.Zone(x, z, home.lower(), home.top(), 0), who.getBbHeight())) {
                if (!(world3.getBlockState(p).getBlock() instanceof DoorBlock) && !(world3.getBlockState(p.above()).getBlock() instanceof DoorBlock)) {
                    place2.add(p.immutable());
                }
            }

            return place2;
        } else {
            return Set.of();
        }
    }

    static BlockPos middleHome(Set<BlockPos> place2) {
        if (place2.isEmpty()) {
            return null;
        }

        double withX = 0.0;
        double withZ = 0.0;

        for (BlockPos p : place2) {
            withX += p.getX() + 0.5;
            withZ += p.getZ() + 0.5;
        }

        withX /= place2.size();
        withZ /= place2.size();
        BlockPos better = null;
        double nearest = Double.MAX_VALUE;

        for (BlockPos p : place2) {
            double far = Math.pow(p.getX() + 0.5 - withX, 2.0) + Math.pow(p.getZ() + 0.5 - withZ, 2.0);
            if (far < nearest) {
                nearest = far;
                better = p;
            }
        }

        return better;
    }

    private static Burrow inHome(BoryaEntity who, ServerLevel world3) {
        HomeMemory.Home home = who.home().home();
        if (home != null && home.cornerX().length >= 3 && !(Math.hypot(who.getX() - home.x(), who.getZ() - home.z()) > 32.0)) {
            double[] x = new double[home.cornerX().length];
            double[] z = new double[home.cornerZ().length];

            for (int i = 0; i < x.length; i++) {
                x[i] = home.cornerX()[i];
                z[i] = home.cornerZ()[i];
            }

            List<BlockPos> place2 = HomeGuess.place2(world3, new Zones.Zone(x, z, home.lower(), home.top(), 0), who.getBbHeight());
            BlockPos better = null;
            double nearest = 256.0;

            for (BlockPos p : place2) {
                double far = p.distToCenterSqr(who.position());
                if (far < nearest) {
                    nearest = far;
                    better = p;
                }
            }

            if (better == null) {
                return null;
            }

            Direction along = Direction.NORTH;

            for (Direction d : Plane.HORIZONTAL) {
                if (place2.contains(better.relative(d))) {
                    along = d;
                    break;
                }
            }

            return new Burrow(Burrow.Kind.HOME, better.immutable(), List.of(), better.immutable(), along, List.of(), List.of());
        } else {
            return null;
        }
    }

    private static Burrow inWall(BoryaEntity who, ServerLevel world3) {
        BlockPos by = who.blockPosition();
        Burrow better = null;
        double cheaper = Double.MAX_VALUE;
        int exists = block(who);

        for (int dx = -4; dx <= 4; dx++) {
            for (int dz = -4; dz <= 4; dz++) {
                for (int dy = -1; dy <= 1; dy++) {
                    BlockPos f1 = by.offset(dx, dy, dz);
                    if (standsMay(world3, f1)) {
                        for (Direction inDeeper : Plane.HORIZONTAL) {
                            Direction aside = inDeeper.getClockWise();
                            BlockPos f2 = f1.relative(aside);
                            BlockPos n1 = f1.relative(inDeeper);
                            BlockPos n2 = n1.relative(aside);
                            if (standsMay(world3, f2) && nobody(world3, who, List.of(f1, f2, f1.above(), f2.above()))) {
                                List<BlockPos> dig2 = List.of(n1.above(), n1, n2.above(), n2);
                                double time = time(who, world3, dig2);
                                if (!(time < 0.0)) {
                                    List<BlockPos> around = List.of(
                                        n1.relative(inDeeper),
                                        n1.above().relative(inDeeper),
                                        n2.relative(inDeeper),
                                        n2.above().relative(inDeeper),
                                        n1.relative(aside.getOpposite()),
                                        n1.above().relative(aside.getOpposite()),
                                        n2.relative(aside),
                                        n2.above().relative(aside),
                                        n1.above(2),
                                        n2.above(2),
                                        n1.below(),
                                        n2.below()
                                    );
                                    if (hard(world3, around) && dry(world3, dig2) && exists + willDrop(who, world3, dig2) >= 4) {
                                        double price = time + Math.sqrt(f1.distSqr(by)) * 5.0;
                                        if (price < cheaper) {
                                            cheaper = price;
                                            better = new Burrow(
                                                Burrow.Kind.WALL,
                                                f1.immutable(),
                                                dig2,
                                                n1.immutable(),
                                                aside,
                                                List.of(f1, f2, f1.above(), f2.above()),
                                                List.of(f1.above(), f1)
                                            );
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        return better;
    }

    private static Burrow down(BoryaEntity who, ServerLevel world3) {
        BlockPos by = who.blockPosition();
        Burrow better = null;
        double cheaper = Double.MAX_VALUE;
        int exists = block(who);

        for (int dx = -2; dx <= 2; dx++) {
            for (int dz = -2; dz <= 2; dz++) {
                for (int dy = -1; dy <= 1; dy++) {
                    BlockPos r1 = by.offset(dx, dy, dz);
                    if (standsMay(world3, r1)) {
                        for (Direction along : Plane.HORIZONTAL) {
                            Direction aside = along.getClockWise();
                            BlockPos r22 = r1.relative(along);
                            BlockPos tr1 = r1.below();
                            BlockPos tr2 = r22.below();
                            if (empty(world3, r22) && empty(world3, r22.above()) && nobody(world3, who, List.of(r1, r22))) {
                                List<BlockPos> dig2 = List.of(tr1, tr2);
                                double time = time(who, world3, dig2);
                                if (!(time < 0.0)) {
                                    List<BlockPos> around = List.of(
                                        tr1.relative(along.getOpposite()),
                                        tr2.relative(along),
                                        tr1.relative(aside),
                                        tr1.relative(aside.getOpposite()),
                                        tr2.relative(aside),
                                        tr2.relative(aside.getOpposite()),
                                        tr1.below(),
                                        tr2.below()
                                    );
                                    if (hard(world3, around) && dry(world3, dig2) && exists + willDrop(who, world3, dig2) >= 2) {
                                        double price = time + Math.sqrt(r1.distSqr(by)) * 5.0;
                                        if (price < cheaper) {
                                            cheaper = price;
                                            better = new Burrow(
                                                Burrow.Kind.DOWN, r1.immutable(), dig2, tr1.immutable(), along, List.of(r1, r22), List.of(r1, r22)
                                            );
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        return better;
    }

    boolean niche() {
        return this.kind == Burrow.Kind.WALL;
    }

    static boolean inGrowth(BoryaEntity who) {
        BlockPos feet = who.blockPosition();
        return who.level().getBlockState(feet).getCollisionShape(who.level(), feet).isEmpty()
            && who.level().getBlockState(feet.above()).getCollisionShape(who.level(), feet.above()).isEmpty();
    }

    void faceSkinTowardExit(BoryaEntity who) {
        for (Direction toward : Plane.HORIZONTAL) {
            if (this.lieDown.relative(toward).equals(this.stands2)) {
                layHim(who, this.lieDown, toward);
                return;
            }
        }
    }

    private static boolean standsMay(ServerLevel world3, BlockPos p) {
        return empty(world3, p) && empty(world3, p.above()) && world3.getBlockState(p.below()).isFaceSturdy(world3, p.below(), Direction.UP);
    }

    private static boolean nobody(ServerLevel world3, BoryaEntity who, List<BlockPos> where) {
        for (BlockPos p : where) {
            if (!world3.getEntitiesOfClass(LivingEntity.class, new AABB(p), e -> e != who).isEmpty()) {
                return false;
            }
        }

        return true;
    }

    private static Mob angryIn(ServerLevel world3, BlockPos where) {
        List<Mob> angry2 = world3.getEntitiesOfClass(Mob.class, new AABB(where), who2 -> who2.isAlive() && Enemies.angry(who2));
        return angry2.isEmpty() ? null : angry2.get(0);
    }

    private static boolean empty(ServerLevel world3, BlockPos p) {
        BlockState s = world3.getBlockState(p);
        return s.getFluidState().isEmpty() && (s.isAir() || s.canBeReplaced());
    }

    private static boolean hard(ServerLevel world3, List<BlockPos> where) {
        for (BlockPos p : where) {
            BlockState s = world3.getBlockState(p);
            if (!s.getFluidState().isEmpty() || !s.isCollisionShapeFullBlock(world3, p)) {
                return false;
            }
        }

        return true;
    }

    private static boolean dry(ServerLevel world3, List<BlockPos> where) {
        for (BlockPos p : where) {
            for (Direction d : Direction.values()) {
                if (!world3.getFluidState(p.relative(d)).isEmpty()) {
                    return false;
                }
            }
        }

        return true;
    }

    private static double time(BoryaEntity who, ServerLevel world3, List<BlockPos> where) {
        double all2 = 0.0;

        for (BlockPos p : where) {
            BlockState s = world3.getBlockState(p);
            if (s.isAir() || world3.getBlockEntity(p) != null || !s.isCollisionShapeFullBlock(world3, p)) {
                return -1.0;
            }

            double tick2 = Breaking.ticks(world3, p, s, bestFor(who, s));
            if (tick2 > 60.0) {
                return -1.0;
            }

            all2 += tick2;
        }

        return all2;
    }

    static ItemStack bestFor(BoryaEntity who, BlockState s) {
        ItemStack better = who.getMainHandItem();
        double cheaper = Breaking.perHardness(s, better, 0.0, 1.0, true);
        boolean mines2 = Breaking.withMines(s, better);

        for (int i = 0; i < who.bag().getContainerSize(); i++) {
            ItemStack with = who.bag().getItem(i);
            double price = Breaking.perHardness(s, with, 0.0, 1.0, true);
            boolean withMines = Breaking.withMines(s, with);
            if (Breaking.bestForMines(withMines, price, mines2, cheaper)) {
                cheaper = price;
                better = with;
                mines2 = withMines;
            }
        }

        return better;
    }

    private static int willDrop(BoryaEntity who, ServerLevel world3, List<BlockPos> where) {
        int all2 = 0;

        for (BlockPos p : where) {
            BlockState s = world3.getBlockState(p);
            ItemStack than = bestFor(who, s);
            if ((!s.requiresCorrectToolForDrops() || than.isCorrectToolForDrops(s)) && Moves.canLayWith(new ItemStack(s.getBlock().asItem()))) {
                all2++;
            }
        }

        return all2;
    }

    static int block(BoryaEntity who) {
        int all2 = Moves.canLayWith(who.getMainHandItem()) ? who.getMainHandItem().getCount() : 0;

        for (int i = 0; i < who.bag().getContainerSize(); i++) {
            ItemStack with = who.bag().getItem(i);
            if (Moves.canLayWith(with)) {
                all2 += with.getCount();
            }
        }

        return all2;
    }

    boolean tick(BoryaEntity who, ServerLevel world3) {
        switch (this.step2) {
            case GO:
                return this.go2(who);
            case DIG:
                return this.dig(who, world3);
            case CALL:
                return this.call(who);
            case CLOSES:
                return this.closes(who, world3);
            default:
                return true;
        }
    }

    private boolean go2(BoryaEntity who) {
        if (steppedTo2(who, this.stands2)) {
            if (this.trip >= 0 && who.trip() == this.trip) {
                who.stop();
            }

            this.step2 = this.kind == Burrow.Kind.HOME ? Burrow.Step.CALL : Burrow.Step.DIG;
            this.number = 0;
            return true;
        } else {
            if (this.trip < 0 || who.trip() != this.trip) {
                if (this.trip >= 0 || !who.sendTo(this.stands2)) {
                    McFriend.LOGGER.info("Боря: прячусь — до {} не дойти", this);
                    return false;
                }

                this.trip = who.trip();
            }

            if (++this.went > 400) {
                who.stop();
                McFriend.LOGGER.info("Боря: прячусь — до {} не дошёл за {} с", this, 20);
                return false;
            } else {
                return true;
            }
        }
    }

    private boolean dig(BoryaEntity who, ServerLevel world3) {
        while (this.number < this.dig2.size() && world3.getBlockState(this.dig2.get(this.number)).isAir()) {
            this.number++;
        }

        if (this.number >= this.dig2.size()) {
            this.step2 = this.kind == Burrow.Kind.DOWN ? Burrow.Step.CLOSES : Burrow.Step.CALL;
            this.number = 0;
            this.trip = -1;
            this.went = 0;
            if (this.kind == Burrow.Kind.DOWN) {
                layHim(who, this.lieDown, this.along);
                this.layDown = true;
            }

            return true;
        } else {
            BlockPos where = this.dig2.get(this.number);
            if (diggingOut(who, world3, where, this)) {
                this.number++;
            }

            return true;
        }
    }

    private boolean call(BoryaEntity who) {
        if (steppedTo2(who, this.lieDown)) {
            if (this.trip >= 0 && who.trip() == this.trip) {
                who.stop();
            }

            who.moveTo(this.lieDown.getX() + 0.5, this.lieDown.getY(), this.lieDown.getZ() + 0.5, who.getYRot(), who.getXRot());
            who.setDeltaMovement(Vec3.ZERO);
            if (this.kind == Burrow.Kind.HOME) {
                layHim(who, this.lieDown, this.along);
                this.layDown = true;
                this.step2 = Burrow.Step.LYING;
            } else {
                this.step2 = Burrow.Step.CLOSES;
                this.number = 0;
            }

            return true;
        } else {
            if (this.trip < 0 || who.trip() != this.trip) {
                if (this.trip >= 0 || !who.sendTo(this.lieDown)) {
                    McFriend.LOGGER.info("Боря: прячусь — в {} не зайти", this);
                    return false;
                }

                this.trip = who.trip();
            }

            if (++this.went > 400) {
                who.stop();
                return false;
            } else {
                return true;
            }
        }
    }

    private boolean closes(BoryaEntity who, ServerLevel world3) {
        if (this.pause > 0) {
            this.pause--;
            return true;
        }

        while (this.number < this.closes2.size() && !empty(world3, this.closes2.get(this.number))) {
            this.number++;
        }

        if (this.number >= this.closes2.size()) {
            who.burrowOpens(this.opens2);
            who.burrowEntrance(this.closes2);
            if (!this.layDown) {
                layHim(who, this.lieDown, this.along);
                this.layDown = true;
            }

            this.step2 = Burrow.Step.LYING;
            McFriend.LOGGER.info("Боря: спрятался — {}", this);
            return true;
        } else {
            BlockPos whereTo = null;

            for (int i = this.number; i < this.closes2.size() && whereTo == null; i++) {
                BlockPos where = this.closes2.get(i);
                if (empty(world3, where) && angryIn(world3, where) == null) {
                    whereTo = where;
                }
            }

            if (whereTo == null) {
                long now2 = world3.getGameTime();
                if (this.pushed < 2 && now2 >= this.pushedIn) {
                    for (int i = this.number; i < this.closes2.size(); i++) {
                        Mob angry = angryIn(world3, this.closes2.get(i));
                        if (angry != null) {
                            this.pushed++;
                            this.pushedIn = now2 + 12L;
                            Bunker.pushOff(who, angry);
                            break;
                        }
                    }
                }

                return true;
            } else {
                if (who.getBoundingBox().intersects(new AABB(whereTo))) {
                    BlockPos own2 = who.blockPosition();
                    who.moveTo(own2.getX() + 0.5, who.getY(), own2.getZ() + 0.5, who.getYRot(), who.getXRot());
                    if (who.getBoundingBox().intersects(new AABB(whereTo))) {
                        McFriend.LOGGER.info("Боря: прячусь — блок встал бы в меня, {}", this);
                        return false;
                    }
                }

                if (!setDown2(who, world3, whereTo)) {
                    McFriend.LOGGER.info("Боря: закрыться нечем — лежу как есть, {}", this);
                    who.burrowOpens(this.opens2);
                    who.burrowEntrance(this.closes2);
                    this.step2 = Burrow.Step.LYING;
                    return true;
                } else {
                    this.pause = who.hurtTime <= 0 && !who.enemy().nearby(who, 5.0) ? 5 : 0;
                    return true;
                }
            }
        }
    }

    static boolean diggingOut(BoryaEntity who, ServerLevel world3, BlockPos where, Object whose) {
        BlockState s = world3.getBlockState(where);
        if (!s.isAir() && !(s.getDestroySpeed(world3, where) < 0.0F)) {
            Burrow.Move move2 = move22(whose);
            if (!where.equals(move2.where)) {
                move2.where = where;
                move2.made = 0.0;
                move2.swing = 0;
                who.toolFor(s);
            }

            Vec3 middle = Vec3.atCenterOf(where);
            Gaze.eye3(who, middle);
            if (move2.swing++ % 6 == 0) {
                who.swing(InteractionHand.MAIN_HAND);
                SoundType sound = s.getSoundType();
                world3.playSound(null, where, sound.getHitSound(), SoundSource.BLOCKS, (sound.getVolume() + 1.0F) / 8.0F, sound.getPitch() * 0.5F);
                world3.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, s), middle.x, middle.y, middle.z, 6, 0.3, 0.3, 0.3, 0.02);
            }

            double tick2 = Math.max(1.0, Breaking.ticksHowOnPrepGround(world3, where, s, who));
            move2.made += 1.0 / tick2;
            world3.destroyBlockProgress(who.getId(), where, Math.min(9, (int)(move2.made * 10.0)));
            if (move2.made < 1.0) {
                return false;
            }

            world3.destroyBlockProgress(who.getId(), where, -1);
            world3.destroyBlock(where, true, who);
            who.underBack(where);
            move2.where = null;
            return true;
        } else {
            world3.destroyBlockProgress(who.getId(), where, -1);
            return true;
        }
    }

    private static Burrow.Move move22(Object whose) {
        return MOVE.computeIfAbsent(whose, toward -> new Burrow.Move());
    }

    static boolean setDown2(BoryaEntity who, ServerLevel world3, BlockPos where) {
        ItemStack than = Moves.canLayWith(who.getMainHandItem()) ? who.getMainHandItem() : ItemStack.EMPTY;
        if (than.isEmpty() && who.bag() instanceof BoryaSack sack) {
            sack.completeBlock();

            for (int i : BoryaSack.BLOCK) {
                if (than.isEmpty() && Moves.canLayWith(sack.getItem(i))) {
                    than = sack.getItem(i);
                }
            }
        }

        for (int i = 0; than.isEmpty() && i < who.bag().getContainerSize(); i++) {
            if (Moves.canLayWith(who.bag().getItem(i))) {
                than = who.bag().getItem(i);
            }
        }

        if (than.isEmpty()) {
            return false;
        }

        BlockState s = ((BlockItem)than.getItem()).getBlock().defaultBlockState();
        world3.setBlock(where, s, 3);
        world3.playSound(null, where, s.getSoundType().getPlaceSound(), SoundSource.BLOCKS, 1.0F, 0.8F);
        world3.gameEvent(GameEvent.BLOCK_PLACE, where, Context.of(who, s));
        who.swing(InteractionHand.MAIN_HAND);
        Gaze.eye3(who, Vec3.atCenterOf(where));
        than.shrink(1);
        return true;
    }

    static void layHim(BoryaEntity who, BlockPos where, Direction along) {
        who.stop();
        who.setDeltaMovement(Vec3.ZERO);
        who.moveTo(where.getX() + 0.5, where.getY(), where.getZ() + 0.5, along.toYRot(), 0.0F);
        who.setYBodyRot(along.toYRot());
        who.setYHeadRot(along.toYRot());
    }

    private static boolean steppedTo2(BoryaEntity who, BlockPos where) {
        double dx = who.getX() - (where.getX() + 0.5);
        double dz = who.getZ() - (where.getZ() + 0.5);
        return dx * dx + dz * dz <= 0.2025 && Math.abs(who.getY() - where.getY()) < 1.0;
    }

    static boolean opens2(BoryaEntity who, ServerLevel world3, Object whose) {
        List<BlockPos> what = new ArrayList<>(who.burrowOpens());

        while (!what.isEmpty() && world3.getBlockState(what.get(0)).isAir()) {
            what.remove(0);
        }

        who.burrowOpens(what);
        if (what.isEmpty()) {
            return true;
        }

        if (diggingOut(who, world3, what.get(0), whose)) {
            what.remove(0);
            who.burrowOpens(what);
        }

        return what.isEmpty();
    }

    enum Kind {
        HOME,
        WALL,
        DOWN;
    }

    private static final class Move {
        BlockPos where;
        double made;
        int swing;
    }

    enum Step {
        GO,
        DIG,
        CALL,
        CLOSES,
        LYING;
    }
}
