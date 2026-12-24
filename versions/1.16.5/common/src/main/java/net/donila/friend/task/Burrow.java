/*
 * Decompiled with CFR 0.152.
 */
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
import net.donila.friend.task.Bunker;
import net.donila.friend.task.Enemies;
import net.donila.friend.task.Gaze;
import net.minecraft.block.BlockState;
import net.minecraft.block.DoorBlock;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.inventory.Inventory;
import net.minecraft.item.BlockItem;
import net.minecraft.item.ItemConvertible;
import net.minecraft.item.ItemStack;
import net.minecraft.particle.BlockStateParticleEffect;
import net.minecraft.particle.ParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.BlockSoundGroup;
import net.minecraft.sound.SoundCategory;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.Vec3i;
import net.minecraft.world.BlockView;

public final class Burrow {
    static final double HOME_NEAREST = 16.0;
    static final int WALL_NEAREST = 4;
    static final int DOWN_NEAREST = 2;
    static final double DIG_LONG = 60.0;
    static final int GO_LONG = 400;
    static final int PLACES = 5;
    static final int SWING = 6;
    final Kind kind;
    final BlockPos stands2;
    final List<BlockPos> dig2;
    final BlockPos lieDown;
    final Direction along;
    final List<BlockPos> closes2;
    final List<BlockPos> opens2;
    Step step2 = Step.GO;
    private int trip = -1;
    private int went;
    private int number;
    private int pause;
    static final double ANGRY_NEARBY = 5.0;
    private int pushed;
    private long pushedIn;
    boolean layDown;
    private static final double HOME_NOT_DIG = 48.0;
    private static final Map<Object, Move> MOVE = new WeakHashMap<Object, Move>();

    private Burrow(Kind kind, BlockPos stands2, List<BlockPos> dig2, BlockPos lieDown, Direction along, List<BlockPos> closes2, List<BlockPos> opens2) {
        this.kind = kind;
        this.stands2 = stands2;
        this.dig2 = dig2;
        this.lieDown = lieDown;
        this.along = along;
        this.closes2 = closes2;
        this.opens2 = opens2;
    }

    public String toString() {
        return switch (this.kind.ordinal()) {
            default -> throw new IllegalStateException(null, null);
            case 0 -> "в дом, " + this.stands2.toShortString();
            case 1 -> "ниша в стене у " + this.stands2.toShortString();
            case 2 -> "канава у " + this.stands2.toShortString();
        };
    }

    static Burrow found(BoryaEntity who, ServerWorld world3) {
        Burrow home = Burrow.inHome(who, world3);
        if (home != null) {
            return home;
        }
        return Burrow.foundWithoutHome(who, world3);
    }

    static Burrow foundWithoutHome(BoryaEntity who, ServerWorld world3) {
        Burrow wall = Burrow.inWall(who, world3);
        Burrow burrow = wall != null ? wall : Burrow.down(who, world3);
        return burrow != null && burrow.digHome(Burrow.placeHome(who, world3, 48.0)) ? null : burrow;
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
                if (!home.contains(toward.offset(sides))) continue;
                return true;
            }
        }
        return false;
    }

    public static Set<BlockPos> placeHome(BoryaEntity who, ServerWorld world3, double radius) {
        HomeMemory.Home home = who.home().home();
        if (home == null || home.cornerX().length < 3 || Math.hypot(who.getX() - home.x(), who.getZ() - home.z()) > radius) {
            return Set.of();
        }
        double[] x = new double[home.cornerX().length];
        double[] z = new double[home.cornerZ().length];
        for (int i = 0; i < x.length; ++i) {
            x[i] = home.cornerX()[i];
            z[i] = home.cornerZ()[i];
        }
        LinkedHashSet<BlockPos> place2 = new LinkedHashSet<BlockPos>();
        for (BlockPos p : HomeGuess.place2(world3, new Zones.Zone(x, z, home.lower(), home.top(), 0), who.getHeight())) {
            if (world3.getBlockState(p).getBlock() instanceof DoorBlock || world3.getBlockState(p.up()).getBlock() instanceof DoorBlock) continue;
            place2.add(p.toImmutable());
        }
        return place2;
    }

    static BlockPos middleHome(Set<BlockPos> place2) {
        if (place2.isEmpty()) {
            return null;
        }
        double withX = 0.0;
        double withZ = 0.0;
        for (BlockPos p : place2) {
            withX += (double)p.getX() + 0.5;
            withZ += (double)p.getZ() + 0.5;
        }
        withX /= (double)place2.size();
        withZ /= (double)place2.size();
        BlockPos better = null;
        double nearest = Double.MAX_VALUE;
        for (BlockPos p : place2) {
            double far = Math.pow((double)p.getX() + 0.5 - withX, 2.0) + Math.pow((double)p.getZ() + 0.5 - withZ, 2.0);
            if (!(far < nearest)) continue;
            nearest = far;
            better = p;
        }
        return better;
    }

    private static Burrow inHome(BoryaEntity who, ServerWorld world3) {
        HomeMemory.Home home = who.home().home();
        if (home == null || home.cornerX().length < 3 || Math.hypot(who.getX() - home.x(), who.getZ() - home.z()) > 32.0) {
            return null;
        }
        double[] x = new double[home.cornerX().length];
        double[] z = new double[home.cornerZ().length];
        for (int i = 0; i < x.length; ++i) {
            x[i] = home.cornerX()[i];
            z[i] = home.cornerZ()[i];
        }
        List<BlockPos> place2 = HomeGuess.place2(world3, new Zones.Zone(x, z, home.lower(), home.top(), 0), who.getHeight());
        BlockPos better = null;
        double nearest = 256.0;
        for (BlockPos p : place2) {
            double far = p.getSquaredDistance(who.getBlockPos());
            if (!(far < nearest)) continue;
            nearest = far;
            better = p;
        }
        if (better == null) {
            return null;
        }
        Direction along = Direction.NORTH;
        for (Direction d : Direction.Type.HORIZONTAL) {
            if (!place2.contains(better.offset(d))) continue;
            along = d;
            break;
        }
        return new Burrow(Kind.HOME, better.toImmutable(), List.of(), better.toImmutable(), along, List.of(), List.of());
    }

    private static Burrow inWall(BoryaEntity who, ServerWorld world3) {
        BlockPos by = who.getBlockPos();
        Burrow better = null;
        double cheaper = Double.MAX_VALUE;
        int exists = Burrow.block(who);
        for (int dx = -4; dx <= 4; ++dx) {
            for (int dz = -4; dz <= 4; ++dz) {
                for (int dy = -1; dy <= 1; ++dy) {
                    BlockPos f1 = by.add(dx, dy, dz);
                    if (!Burrow.standsMay(world3, f1)) continue;
                    for (Direction inDeeper : Direction.Type.HORIZONTAL) {
                        double price;
                        List<BlockPos> around;
                        List<BlockPos> dig2;
                        double time;
                        Direction aside = inDeeper.rotateYClockwise();
                        BlockPos f2 = f1.offset(aside);
                        BlockPos n1 = f1.offset(inDeeper);
                        BlockPos n2 = n1.offset(aside);
                        if (!Burrow.standsMay(world3, f2) || !Burrow.nobody(world3, who, List.of(f1, f2, f1.up(), f2.up())) || (time = Burrow.time(who, world3, dig2 = List.of(n1.up(), n1, n2.up(), n2))) < 0.0 || !Burrow.hard(world3, around = List.of(n1.offset(inDeeper), n1.up().offset(inDeeper), n2.offset(inDeeper), n2.up().offset(inDeeper), n1.offset(aside.getOpposite()), n1.up().offset(aside.getOpposite()), n2.offset(aside), n2.up().offset(aside), n1.up(2), n2.up(2), n1.down(), n2.down())) || !Burrow.dry(world3, dig2) || exists + Burrow.willDrop(who, world3, dig2) < 4 || !((price = time + Math.sqrt(f1.getSquaredDistance((Vec3i)by)) * 5.0) < cheaper)) continue;
                        cheaper = price;
                        better = new Burrow(Kind.WALL, f1.toImmutable(), dig2, n1.toImmutable(), aside, List.of(f1, f2, f1.up(), f2.up()), List.of(f1.up(), f1));
                    }
                }
            }
        }
        return better;
    }

    private static Burrow down(BoryaEntity who, ServerWorld world3) {
        BlockPos by = who.getBlockPos();
        Burrow better = null;
        double cheaper = Double.MAX_VALUE;
        int exists = Burrow.block(who);
        for (int dx = -2; dx <= 2; ++dx) {
            for (int dz = -2; dz <= 2; ++dz) {
                for (int dy = -1; dy <= 1; ++dy) {
                    BlockPos r1 = by.add(dx, dy, dz);
                    if (!Burrow.standsMay(world3, r1)) continue;
                    for (Direction along : Direction.Type.HORIZONTAL) {
                        double price;
                        List<BlockPos> around;
                        List<BlockPos> dig2;
                        double time;
                        Direction aside = along.rotateYClockwise();
                        BlockPos r22 = r1.offset(along);
                        BlockPos tr1 = r1.down();
                        BlockPos tr2 = r22.down();
                        if (!Burrow.empty(world3, r22) || !Burrow.empty(world3, r22.up()) || !Burrow.nobody(world3, who, List.of(r1, r22)) || (time = Burrow.time(who, world3, dig2 = List.of(tr1, tr2))) < 0.0 || !Burrow.hard(world3, around = List.of(tr1.offset(along.getOpposite()), tr2.offset(along), tr1.offset(aside), tr1.offset(aside.getOpposite()), tr2.offset(aside), tr2.offset(aside.getOpposite()), tr1.down(), tr2.down())) || !Burrow.dry(world3, dig2) || exists + Burrow.willDrop(who, world3, dig2) < 2 || !((price = time + Math.sqrt(r1.getSquaredDistance((Vec3i)by)) * 5.0) < cheaper)) continue;
                        cheaper = price;
                        better = new Burrow(Kind.DOWN, r1.toImmutable(), dig2, tr1.toImmutable(), along, List.of(r1, r22), List.of(r1, r22));
                    }
                }
            }
        }
        return better;
    }

    boolean niche() {
        return this.kind == Kind.WALL;
    }

    static boolean inGrowth(BoryaEntity who) {
        BlockPos feet = who.getBlockPos();
        return who.getEntityWorld().getBlockState(feet).getCollisionShape((BlockView)who.getEntityWorld(), feet).isEmpty() && who.getEntityWorld().getBlockState(feet.up()).getCollisionShape((BlockView)who.getEntityWorld(), feet.up()).isEmpty();
    }

    void faceSkinTowardExit(BoryaEntity who) {
        for (Direction toward : Direction.Type.HORIZONTAL) {
            if (!this.lieDown.offset(toward).equals(this.stands2)) continue;
            Burrow.layHim(who, this.lieDown, toward);
            return;
        }
    }

    private static boolean standsMay(ServerWorld world3, BlockPos p) {
        return Burrow.empty(world3, p) && Burrow.empty(world3, p.up()) && world3.getBlockState(p.down()).isSideSolidFullSquare((BlockView)world3, p.down(), Direction.UP);
    }

    private static boolean nobody(ServerWorld world3, BoryaEntity who, List<BlockPos> where) {
        for (BlockPos p : where) {
            if (world3.getEntitiesByClass(LivingEntity.class, new Box(p), e -> e != who).isEmpty()) continue;
            return false;
        }
        return true;
    }

    private static MobEntity angryIn(ServerWorld world3, BlockPos where) {
        List angry2 = world3.getEntitiesByClass(MobEntity.class, new Box(where), who2 -> who2.isAlive() && Enemies.angry(who2));
        return angry2.isEmpty() ? null : (MobEntity)angry2.get(0);
    }

    private static boolean empty(ServerWorld world3, BlockPos p) {
        BlockState s = world3.getBlockState(p);
        return s.getFluidState().isEmpty() && (s.isAir() || s.getMaterial().isReplaceable());
    }

    private static boolean hard(ServerWorld world3, List<BlockPos> where) {
        for (BlockPos p : where) {
            BlockState s = world3.getBlockState(p);
            if (s.getFluidState().isEmpty() && s.isFullCube((BlockView)world3, p)) continue;
            return false;
        }
        return true;
    }

    private static boolean dry(ServerWorld world3, List<BlockPos> where) {
        for (BlockPos p : where) {
            for (Direction d : Direction.values()) {
                if (world3.getFluidState(p.offset(d)).isEmpty()) continue;
                return false;
            }
        }
        return true;
    }

    private static double time(BoryaEntity who, ServerWorld world3, List<BlockPos> where) {
        double all2 = 0.0;
        for (BlockPos p : where) {
            BlockState s = world3.getBlockState(p);
            if (s.isAir() || world3.getBlockEntity(p) != null || !s.isFullCube((BlockView)world3, p)) {
                return -1.0;
            }
            double tick2 = Breaking.ticks((BlockView)world3, p, s, Burrow.bestFor(who, s));
            if (tick2 > 60.0) {
                return -1.0;
            }
            all2 += tick2;
        }
        return all2;
    }

    static ItemStack bestFor(BoryaEntity who, BlockState s) {
        ItemStack better = who.getMainHandStack();
        double cheaper = Breaking.perHardness(s, better, 0.0, 1.0, true);
        boolean mines2 = Breaking.withMines(s, better);
        for (int i = 0; i < who.bag().size(); ++i) {
            ItemStack with = who.bag().getStack(i);
            double price = Breaking.perHardness(s, with, 0.0, 1.0, true);
            boolean withMines = Breaking.withMines(s, with);
            if (!Breaking.bestForMines(withMines, price, mines2, cheaper)) continue;
            cheaper = price;
            better = with;
            mines2 = withMines;
        }
        return better;
    }

    private static int willDrop(BoryaEntity who, ServerWorld world3, List<BlockPos> where) {
        int all2 = 0;
        for (BlockPos p : where) {
            BlockState s = world3.getBlockState(p);
            ItemStack than = Burrow.bestFor(who, s);
            if (s.isToolRequired() && !than.isSuitableFor(s) || !Moves.canLayWith(new ItemStack((ItemConvertible)s.getBlock().asItem()))) continue;
            ++all2;
        }
        return all2;
    }

    static int block(BoryaEntity who) {
        int all2 = Moves.canLayWith(who.getMainHandStack()) ? who.getMainHandStack().getCount() : 0;
        for (int i = 0; i < who.bag().size(); ++i) {
            ItemStack with = who.bag().getStack(i);
            if (!Moves.canLayWith(with)) continue;
            all2 += with.getCount();
        }
        return all2;
    }

    boolean tick(BoryaEntity who, ServerWorld world3) {
        switch (this.step2.ordinal()) {
            case 0: {
                return this.go2(who);
            }
            case 1: {
                return this.dig(who, world3);
            }
            case 2: {
                return this.call(who);
            }
            case 3: {
                return this.closes(who, world3);
            }
        }
        return true;
    }

    private boolean go2(BoryaEntity who) {
        if (Burrow.steppedTo2(who, this.stands2)) {
            if (this.trip >= 0 && who.trip() == this.trip) {
                who.stop();
            }
            this.step2 = this.kind == Kind.HOME ? Step.CALL : Step.DIG;
            this.number = 0;
            return true;
        }
        if (this.trip < 0 || who.trip() != this.trip) {
            if (this.trip >= 0 || !who.WalkTo(this.stands2)) {
                McFriend.LOGGER.info("Боря: прячусь — до {} не дойти", this);
                return false;
            }
            this.trip = who.trip();
        }
        if (++this.went > 400) {
            who.stop();
            McFriend.LOGGER.info("Боря: прячусь — до {} не дошёл за {} с", this, 20);
            return false;
        }
        return true;
    }

    private boolean dig(BoryaEntity who, ServerWorld world3) {
        while (this.number < this.dig2.size() && world3.getBlockState(this.dig2.get(this.number)).isAir()) {
            ++this.number;
        }
        if (this.number >= this.dig2.size()) {
            this.step2 = this.kind == Kind.DOWN ? Step.CLOSES : Step.CALL;
            this.number = 0;
            this.trip = -1;
            this.went = 0;
            if (this.kind == Kind.DOWN) {
                Burrow.layHim(who, this.lieDown, this.along);
                this.layDown = true;
            }
            return true;
        }
        BlockPos where = this.dig2.get(this.number);
        if (Burrow.diggingOut(who, world3, where, this)) {
            ++this.number;
        }
        return true;
    }

    private boolean call(BoryaEntity who) {
        if (Burrow.steppedTo2(who, this.lieDown)) {
            if (this.trip >= 0 && who.trip() == this.trip) {
                who.stop();
            }
            who.refreshPositionAndAngles((double)this.lieDown.getX() + 0.5, this.lieDown.getY(), (double)this.lieDown.getZ() + 0.5, who.getYaw(0.0f), who.getPitch(0.0f));
            who.setVelocity(Vec3d.ZERO);
            if (this.kind == Kind.HOME) {
                Burrow.layHim(who, this.lieDown, this.along);
                this.layDown = true;
                this.step2 = Step.LYING;
            } else {
                this.step2 = Step.CLOSES;
                this.number = 0;
            }
            return true;
        }
        if (this.trip < 0 || who.trip() != this.trip) {
            if (this.trip >= 0 || !who.WalkTo(this.lieDown)) {
                McFriend.LOGGER.info("Боря: прячусь — в {} не зайти", this);
                return false;
            }
            this.trip = who.trip();
        }
        if (++this.went > 400) {
            who.stop();
            return false;
        }
        return true;
    }

    private boolean closes(BoryaEntity who, ServerWorld world3) {
        if (this.pause > 0) {
            --this.pause;
            return true;
        }
        while (this.number < this.closes2.size() && !Burrow.empty(world3, this.closes2.get(this.number))) {
            ++this.number;
        }
        if (this.number >= this.closes2.size()) {
            who.burrowOpens(this.opens2);
            who.burrowEntrance(this.closes2);
            if (!this.layDown) {
                Burrow.layHim(who, this.lieDown, this.along);
                this.layDown = true;
            }
            this.step2 = Step.LYING;
            McFriend.LOGGER.info("Боря: спрятался — {}", this);
            return true;
        }
        BlockPos whereTo = null;
        for (int i = this.number; i < this.closes2.size() && whereTo == null; ++i) {
            BlockPos where = this.closes2.get(i);
            if (!Burrow.empty(world3, where) || Burrow.angryIn(world3, where) != null) continue;
            whereTo = where;
        }
        if (whereTo == null) {
            long now2 = world3.getTime();
            if (this.pushed < 2 && now2 >= this.pushedIn) {
                for (int i = this.number; i < this.closes2.size(); ++i) {
                    MobEntity angry = Burrow.angryIn(world3, this.closes2.get(i));
                    if (angry == null) continue;
                    ++this.pushed;
                    this.pushedIn = now2 + 12L;
                    Bunker.pushOff(who, angry);
                    break;
                }
            }
            return true;
        }
        if (who.getBoundingBox().intersects(new Box(whereTo))) {
            BlockPos own2 = who.getBlockPos();
            who.refreshPositionAndAngles((double)own2.getX() + 0.5, who.getY(), (double)own2.getZ() + 0.5, who.getYaw(0.0f), who.getPitch(0.0f));
            if (who.getBoundingBox().intersects(new Box(whereTo))) {
                McFriend.LOGGER.info("Боря: прячусь — блок встал бы в меня, {}", this);
                return false;
            }
        }
        if (!Burrow.setDown2(who, world3, whereTo)) {
            McFriend.LOGGER.info("Боря: закрыться нечем — лежу как есть, {}", this);
            who.burrowOpens(this.opens2);
            who.burrowEntrance(this.closes2);
            this.step2 = Step.LYING;
            return true;
        }
        this.pause = who.hurtTime > 0 || who.enemy().nearby(who, 5.0) ? 0 : 5;
        return true;
    }

    static boolean diggingOut(BoryaEntity who, ServerWorld world3, BlockPos where, Object whose) {
        BlockState s = world3.getBlockState(where);
        if (s.isAir() || s.getHardness((BlockView)world3, where) < 0.0f) {
            world3.setBlockBreakingInfo(who.getEntityId(), where, -1);
            return true;
        }
        Move move2 = Burrow.move22(whose);
        if (!where.equals(move2.where)) {
            move2.where = where;
            move2.made = 0.0;
            move2.swing = 0;
            who.toolFor(s);
        }
        Vec3d middle = Vec3d.ofCenter((Vec3i)where);
        Gaze.eye3(who, middle);
        if (move2.swing++ % 6 == 0) {
            who.swingHand(Hand.MAIN_HAND);
            BlockSoundGroup sound = s.getSoundGroup();
            world3.playSound(null, where, sound.getHitSound(), SoundCategory.BLOCKS, (sound.getVolume() + 1.0f) / 8.0f, sound.getPitch() * 0.5f);
            world3.spawnParticles((ParticleEffect)new BlockStateParticleEffect(ParticleTypes.BLOCK, s), middle.x, middle.y, middle.z, 6, 0.3, 0.3, 0.3, 0.02);
        }
        double tick2 = Math.max(1.0, Breaking.ticksHowOnPrepGround((BlockView)world3, where, s, (LivingEntity)who));
        move2.made += 1.0 / tick2;
        world3.setBlockBreakingInfo(who.getEntityId(), where, Math.min(9, (int)(move2.made * 10.0)));
        if (move2.made < 1.0) {
            return false;
        }
        world3.setBlockBreakingInfo(who.getEntityId(), where, -1);
        world3.breakBlock(where, true, (Entity)who);
        who.underBack(where);
        move2.where = null;
        return true;
    }

    private static Move move22(Object whose) {
        return MOVE.computeIfAbsent(whose, toward -> new Move());
    }

    static boolean setDown2(BoryaEntity who, ServerWorld world3, BlockPos where) {
        Inventory object;
        ItemStack than;
        ItemStack itemStack = than = Moves.canLayWith(who.getMainHandStack()) ? who.getMainHandStack() : ItemStack.EMPTY;
        if (than.isEmpty() && (object = who.bag()) instanceof BoryaSack) {
            BoryaSack sack = (BoryaSack)object;
            sack.completeBlock();
            for (int i : BoryaSack.BLOCK) {
                if (!than.isEmpty() || !Moves.canLayWith(sack.getStack(i))) continue;
                than = sack.getStack(i);
            }
        }
        for (int i = 0; than.isEmpty() && i < who.bag().size(); ++i) {
            if (!Moves.canLayWith(who.bag().getStack(i))) continue;
            than = who.bag().getStack(i);
        }
        if (than.isEmpty()) {
            return false;
        }
        BlockState s = ((BlockItem)than.getItem()).getBlock().getDefaultState();
        world3.setBlockState(where, s, 3);
        world3.playSound(null, where, s.getSoundGroup().getPlaceSound(), SoundCategory.BLOCKS, 1.0f, 0.8f);
        /* 1.16.5: emitGameEvent вырезан (game events нет) */;
        who.swingHand(Hand.MAIN_HAND);
        Gaze.eye3(who, Vec3d.ofCenter((Vec3i)where));
        than.decrement(1);
        return true;
    }

    static void layHim(BoryaEntity who, BlockPos where, Direction along) {
        who.stop();
        who.setVelocity(Vec3d.ZERO);
        who.refreshPositionAndAngles((double)where.getX() + 0.5, where.getY(), (double)where.getZ() + 0.5, along.asRotation(), 0.0f);
        who.setBodyYaw(along.asRotation());
        who.setHeadYaw(along.asRotation());
    }

    private static boolean steppedTo2(BoryaEntity who, BlockPos where) {
        double dz;
        double dx = who.getX() - ((double)where.getX() + 0.5);
        return dx * dx + (dz = who.getZ() - ((double)where.getZ() + 0.5)) * dz <= 0.2025 && Math.abs(who.getY() - (double)where.getY()) < 1.0;
    }

    static boolean opens2(BoryaEntity who, ServerWorld world3, Object whose) {
        ArrayList<BlockPos> what = new ArrayList<BlockPos>(who.burrowOpens());
        while (!what.isEmpty() && world3.getBlockState((BlockPos)what.get(0)).isAir()) {
            what.remove(0);
        }
        who.burrowOpens(what);
        if (what.isEmpty()) {
            return true;
        }
        if (Burrow.diggingOut(who, world3, (BlockPos)what.get(0), whose)) {
            what.remove(0);
            who.burrowOpens(what);
        }
        return what.isEmpty();
    }

    static enum Step {
        GO,
        DIG,
        CALL,
        CLOSES,
        LYING;

    }

    static enum Kind {
        HOME,
        WALL,
        DOWN;

    }

    private static final class Move {
        BlockPos where;
        double made;
        int swing;

        private Move() {
        }
    }
}

