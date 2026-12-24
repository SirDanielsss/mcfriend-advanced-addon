/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.task;

import it.unimi.dsi.fastutil.longs.LongIterator;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.function.Predicate;
import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.home.Placed;
import net.donila.friend.move.Breaking;
import net.donila.friend.talk.Lines;
import net.donila.friend.talk.Remark;
import net.donila.friend.task.Gaze;
import net.donila.friend.task.Sleep;
import net.donila.friend.task.Task;
import net.donila.friend.task.Departure;
import net.minecraft.block.BlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.fluid.Fluid;
import net.minecraft.fluid.Fluids;
import net.minecraft.tag.BlockTags;
import net.minecraft.tag.FluidTags;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.BlockSoundGroup;
import net.minecraft.sound.SoundCategory;
import net.minecraft.util.Hand;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.Vec3i;
import net.minecraft.world.BlockView;
import net.minecraft.world.Heightmap;
import net.minecraft.world.World;

public final class WalledIn
implements Task {
    static final int RANK = 12;
    static final int FAR = 32;
    static final int OPENS_CELL = 800;
    static final long WAIT = 200L;
    static final long GRUMBLING_TIME_N_IN = 400L;
    static final double TOOK_OUT = 4.0;
    static final float NOT_WITH_BREAKS = 30.0f;
    static final int SEARCH_EXIT = 64;
    static final int STEP_AWAY = 5;
    static final long EXIT_TICK = 400L;
    static final int ROOF_TO = 8;
    static final double STEPPED_TO = 0.6;
    static final double ALONG_RETURN = 25.0;
    static final int GO_AROUND_TO = 4096;
    static final long HOLD_TICK = 2400L;
    private static UUID hold3;
    private static long holdWith;
    private boolean story;
    private final LongOpenHashSet tryName = new LongOpenHashSet();
    private LongOpenHashSet pocketBegan;
    private long bookmarkLookIn;
    private long warnedIn = -1L;
    private final LongOpenHashSet filledIn = new LongOpenHashSet();
    private boolean brokeFilledIn;
    private long leaveWith;
    private PlayerEntity leaveWhomDat;
    private Lines.Phrase warned;
    private long finishedSayingIn = -1L;
    static final long SECOND_NOT_EARLY = 100L;
    static final double ANGRY_NEAREST = 16.0;
    static final int LAVA_NEAREST = 2;
    static final long GOODBYE_LONG = 400L;
    private Phase phase = Phase.WAIT;
    private long hurtWas = -1L;
    private long with;
    private long grumblingIn;
    private BlockPos goals2;
    private double made;
    private int swing;
    private int sendIIn;
    private BlockPos willSayBehind;
    private long lookIn;
    private int trip = -1;
    private LongOpenHashSet pocket;
    private BlockPos broke2;
    private BlockPos outward;
    private boolean lid;

    public static void hold(BoryaEntity who) {
        hold3 = who.getUuid();
        holdWith = who.getEntityWorld().getTime();
    }

    private static boolean hold3(BoryaEntity who, ServerWorld world3) {
        if (!who.getUuid().equals(hold3)) {
            return false;
        }
        if (who.enemy().nearest2(who, 16.0) != null || world3.getTime() - holdWith > 2400L || Sleep.youLayDown(world3, who) || !Placed.of(world3).fresh(who.getBlockPos(), 32, holdWith + 1L).isEmpty()) {
            hold3 = null;
            return false;
        }
        return true;
    }

    @Override
    public String name() {
        return "замурован";
    }

    @Override
    public int rank() {
        return 12;
    }

    @Override
    public String doing() {
        return switch (this.phase.ordinal()) {
            default -> throw new IllegalStateException(null, null);
            case 0 -> "ждёт, что откроешь";
            case 1 -> "ломает выход";
            case 2 -> "не сломать, ворчит";
            case 3 -> "выходит наружу";
            case 4 -> "уходит навсегда";
        };
    }

    @Override
    public boolean claims(BoryaEntity who) {
        ServerWorld world3;
        block9: {
            block8: {
                World world = who.getEntityWorld();
                if (!(world instanceof ServerWorld)) break block8;
                world3 = (ServerWorld)world;
                if (!who.isSleeping() && !who.inFaint()) break block9;
            }
            return false;
        }
        if (who.walled() != null || WalledIn.hold3(who, world3)) {
            return true;
        }
        List<BlockPos> fresh = Placed.of(world3).fresh(who.getBlockPos(), 32, this.lookIn);
        this.lookIn = world3.getTime();
        if (fresh.isEmpty()) {
            return false;
        }
        LongOpenHashSet cell2 = WalledIn.closes2(world3, who.getBlockPos(), null);
        if (cell2 == null) {
            return false;
        }
        for (int i = fresh.size() - 1; i >= 0; --i) {
            BlockPos block = fresh.get(i);
            if (WalledIn.empty(world3, block, null) || WalledIn.closes2(world3, who.getBlockPos(), block) != null && !WalledIn.closesWithTop(world3, cell2, block)) continue;
            PlayerEntity you = world3.getClosestPlayer((double)block.getX() + 0.5, (double)block.getY() + 0.5, (double)block.getZ() + 0.5, 32.0, false);
            if (WalledIn.inside(cell2, you)) {
                McFriend.LOGGER.info("Боря: блок {} закрыл выход, но ты внутри со мной — укрытие", block.toShortString());
                continue;
            }
            who.walled(block, you == null ? null : you.getUuid());
            McFriend.LOGGER.info("Боря: замуровал — блок {} закрыл последний выход, я в {}", block.toShortString(), who.getBlockPos().toShortString());
            return true;
        }
        return false;
    }

    @Override
    public void begin(BoryaEntity who) {
        World world;
        long now2 = who.getEntityWorld().getTime();
        if (!this.story && who.walled() != null && (world = who.getEntityWorld()) instanceof ServerWorld) {
            ServerWorld worldStory = (ServerWorld)world;
            this.beganStory(who, worldStory, now2);
        }
        who.stop();
        this.phase = Phase.WAIT;
        this.with = now2;
        this.goals2 = null;
        this.made = 0.0;
        this.trip = -1;
        this.pocket = null;
        this.lid = false;
        if (who.walled() != null && (world = who.getEntityWorld()) instanceof ServerWorld) {
            ServerWorld world3 = (ServerWorld)world;
            this.pocket = WalledIn.closes2(world3, who.getBlockPos(), null);
            this.lid = this.pocket != null && WalledIn.closes2(world3, who.getBlockPos(), who.walled()) != null;
        }
        this.broke2 = null;
        this.outward = null;
        if (who.walled() != null && !who.walled().equals(this.willSayBehind)) {
            this.willSayBehind = who.walled();
            this.hurtWas = who.hurtTo();
            who.hurtBehindWall(now2 + 1200L);
            this.grumbling2(who, Lines.WALLED_WHY);
        }
    }

    @Override
    public void tick(BoryaEntity who) {
        World world = who.getEntityWorld();
        if (!(world instanceof ServerWorld)) {
            return;
        }
        ServerWorld world3 = (ServerWorld)world;
        if (this.phase == Phase.LEAVE) {
            this.leave2(who, world3);
            return;
        }
        if (this.story && this.bookmarkNoticed(who, world3)) {
            return;
        }
        if (this.phase == Phase.EXIT) {
            this.exit(who, world3);
            return;
        }
        if (who.walled() == null) {
            return;
        }
        long now2 = world3.getTime();
        PlayerEntity you = WalledIn.who2(world3, who);
        if (now2 % 10L == 0L && you != null && this.sheltered2(who, world3, you)) {
            return;
        }
        if (now2 % 10L == 0L && WalledIn.closes2(world3, who.getBlockPos(), null) == null) {
            this.exitExists(who, world3);
            return;
        }
        if (this.lid && this.broke2 == null && WalledIn.empty(world3, who.walled(), null)) {
            this.forgave(who);
            this.diggingOut(who, world3);
            return;
        }
        switch (this.phase.ordinal()) {
            case 0: {
                if (you != null) {
                    Gaze.eye3(who, (Entity)you);
                }
                if (now2 - this.with < 200L) break;
                who.hurtBehindWall(now2 + 1200L);
                if (WalledIn.next(world3, who) == null && !WalledIn.mayDiggingOut(world3, who)) {
                    this.phase = Phase.GRUMBLING;
                    this.grumblingIn = now2;
                    McFriend.LOGGER.info("Боря: замуровал — сломать нечего, ворчу");
                    break;
                }
                this.phase = Phase.BREAKS;
                who.grumblingNotLook(Lines.WALLED_BREAKS);
                McFriend.LOGGER.info("Боря: замуровал — не открыл, ломаю сам");
                break;
            }
            case 1: {
                this.breaks(who, world3);
                break;
            }
            case 2: {
                if (you != null) {
                    Gaze.eye3(who, (Entity)you);
                }
                if (now2 - this.grumblingIn < 400L) break;
                this.grumblingIn = now2;
                who.hurtBehindWall(now2 + 1200L);
                this.grumbling2(who, Lines.WALLED_WHY);
            }
        }
    }

    private void grumbling2(BoryaEntity who, Identifier kind) {
        ServerWorld world3;
        World world = who.getEntityWorld();
        if (world instanceof ServerWorld) {
            PlayerEntity you = WalledIn.who2(world3 = (ServerWorld)world, who);
            if (you != null) {
                who.grumbling2(kind, Set.of(), you);
            }
        }
    }

    private static PlayerEntity who2(ServerWorld world3, BoryaEntity who) {
        return who.walledWho() == null ? world3.getClosestPlayer((Entity)who, 64.0) : world3.getPlayerByUuid(who.walledWho());
    }

    private void forgave(BoryaEntity who) {
        who.hurtTo(this.hurtWas);
        McFriend.LOGGER.info("Боря: замуровал — ты сам откопал, не злюсь");
    }

    private void exitExists(BoryaEntity who, ServerWorld world3) {
        if (this.broke2 == null) {
            this.forgave(who);
        }
        BlockPos offFrom = this.broke2 != null ? this.broke2 : who.walled();
        BlockPos whereTo = offFrom == null || this.pocket == null ? null : WalledIn.outward(world3, who.getBlockPos(), offFrom, this.pocket);
        McFriend.LOGGER.info("Боря: замуровал — выход есть{}", whereTo == null ? ", всё" : ", выхожу в " + whereTo.toShortString());
        this.leave(who, world3, whereTo);
    }

    private void diggingOut(BoryaEntity who, ServerWorld world3) {
        BlockPos whereTo = WalledIn.up(world3, who.getBlockPos());
        McFriend.LOGGER.info("Боря: замуровал — выкапываюсь{}", whereTo == null ? ", некуда" : " в " + whereTo.toShortString());
        this.leave(who, world3, whereTo);
    }

    private void leave(BoryaEntity who, ServerWorld world3, BlockPos whereTo) {
        who.walled(null, null);
        this.willSayBehind = null;
        who.eyes().release2();
        who.hurry(false);
        if (whereTo != null && who.WalkTo(whereTo)) {
            this.phase = Phase.EXIT;
            this.outward = whereTo;
            this.with = world3.getTime();
            this.trip = who.trip();
        } else {
            this.endStory("выход есть, идти некуда");
        }
    }

    private void nothingBreaks(BoryaEntity who, ServerWorld world3) {
        if (WalledIn.mayDiggingOut(world3, who)) {
            this.diggingOut(who, world3);
            return;
        }
        McFriend.LOGGER.info("Боря: замуровал — сломать нечего, ворчу");
        this.phase = Phase.GRUMBLING;
        this.grumblingIn = world3.getTime();
    }

    private void exit(BoryaEntity who, ServerWorld world3) {
        double dz;
        boolean steppedTo2;
        double dx = (double)this.outward.getX() + 0.5 - who.getX();
        boolean bl = steppedTo2 = dx * dx + (dz = (double)this.outward.getZ() + 0.5 - who.getZ()) * dz <= 0.36;
        if (!steppedTo2 && world3.getTime() % 10L == 0L) {
            BlockPos your;
            List<BlockPos> fresh = Placed.of(world3).fresh(who.getBlockPos(), 32, this.with - 20L);
            LongOpenHashSet cell2 = fresh.isEmpty() ? null : WalledIn.closes2(world3, who.getBlockPos(), null);
            BlockPos blockPos = your = cell2 == null ? null : WalledIn.closes(world3, who, fresh);
            if (your != null) {
                McFriend.LOGGER.info("Боря: замуровал — выхожу, а ты закрыл проход блоком {}: ломаю его", your.toShortString());
                this.again(who, world3, cell2, your);
                return;
            }
        }
        if (steppedTo2 || who.trip() != this.trip || world3.getTime() - this.with > 400L) {
            LongOpenHashSet cell2;
            if (who.trip() == this.trip) {
                who.stop();
            }
            this.trip = -1;
            LongOpenHashSet longOpenHashSet = cell2 = steppedTo2 ? null : WalledIn.closes2(world3, who.getBlockPos(), null);
            if (cell2 != null) {
                McFriend.LOGGER.info("Боря: замуровал — встал в {}, а выхода нет: не вышел, ломаю дальше", who.getBlockPos().toShortString());
                this.again(who, world3, cell2, null);
                return;
            }
            McFriend.LOGGER.info("Боря: замуровал — вышел, я в {}", who.getBlockPos().toShortString());
            this.phase = Phase.WAIT;
            this.endStory("вышел");
        }
    }

    private void again(BoryaEntity who, ServerWorld world3, LongOpenHashSet cell2, BlockPos your) {
        if (who.trip() == this.trip) {
            who.stop();
        }
        this.trip = -1;
        PlayerEntity you = world3.getClosestPlayer((Entity)who, 64.0);
        who.walled(your != null ? your : who.getBlockPos(), you == null ? null : you.getUuid());
        this.pocket = cell2;
        this.lid = false;
        this.goals2 = null;
        this.phase = Phase.BREAKS;
    }

    private static BlockPos closes(ServerWorld world3, BoryaEntity who, List<BlockPos> fresh) {
        BlockPos block;
        int i;
        BlockPos feet = who.getBlockPos();
        for (i = fresh.size() - 1; i >= 0; --i) {
            block = fresh.get(i);
            if (WalledIn.empty(world3, block, null) || !WalledIn.mayWithBreaks(world3, block) || WalledIn.closes2(world3, feet, block) != null) continue;
            return block;
        }
        for (i = fresh.size() - 1; i >= 0; --i) {
            block = fresh.get(i);
            if (WalledIn.empty(world3, block, null) || !WalledIn.mayWithBreaks(world3, block) || !(block.getSquaredDistance((Vec3i)feet) <= 36.0)) continue;
            return block;
        }
        return null;
    }

    private void breaks(BoryaEntity who, ServerWorld world3) {
        if (this.goals2 == null || world3.getBlockState(this.goals2).isAir()) {
            LongOpenHashSet cell2 = WalledIn.closes2(world3, who.getBlockPos(), null);
            if (cell2 == null) {
                this.exitExists(who, world3);
                return;
            }
            this.pocket = cell2;
            this.goals2 = WalledIn.next(world3, who);
            this.made = 0.0;
            if (this.goals2 == null) {
                this.nothingBreaks(who, world3);
                return;
            }
            McFriend.LOGGER.info("Боря: замуровал — ломаю {}", this.goals2.toShortString());
        }
        BlockPos where = this.goals2;
        BlockState block = world3.getBlockState(where);
        Vec3d middle = Vec3d.ofCenter((Vec3i)where);
        if (new Vec3d(who.getX(), who.getEyeY(), who.getZ()).distanceTo(middle) > 4.0) {
            if (who.trip() != this.trip && who.age - this.sendIIn >= 40) {
                BlockPos nearest = WalledIn.alongNearest(world3, who, where);
                if (nearest.equals(who.getBlockPos())) {
                    this.goals2 = null;
                    this.nothingBreaks(who, world3);
                    return;
                }
                this.sendIIn = who.age;
                who.eyes().release2();
                who.hurry(true);
                who.WalkTo(nearest);
                this.trip = who.trip();
            }
            return;
        }
        if (who.trip() == this.trip) {
            who.stop();
        }
        this.trip = -1;
        Gaze.eye3(who, middle);
        double asideX = middle.x - who.getX();
        double asideZ = middle.z - who.getZ();
        if (asideX * asideX + asideZ * asideZ > 1.0 && Gaze.asideTo((MobEntity)who, middle) > 25.0) {
            return;
        }
        if (this.swing++ % 5 == 0) {
            who.swingHand(Hand.MAIN_HAND);
            BlockSoundGroup sound = block.getSoundGroup();
            world3.playSound(null, where, sound.getHitSound(), SoundCategory.BLOCKS, (sound.getVolume() + 1.0f) / 8.0f, sound.getPitch() * 0.5f);
        }
        this.made += 1.0 / Math.max(1.0, Breaking.ticks((BlockView)world3, where, block, (LivingEntity)who));
        world3.setBlockBreakingInfo(who.getEntityId(), where, Math.min(9, (int)(this.made * 10.0)));
        if (this.made >= 1.0) {
            world3.setBlockBreakingInfo(who.getEntityId(), where, -1);
            world3.breakBlock(where, true, (Entity)who);
            this.broke2 = where;
            this.goals2 = null;
            this.tryName.add(where.asLong());
            if (this.filledIn.contains(where.asLong())) {
                this.brokeFilledIn = true;
                McFriend.LOGGER.info("Боря: замуровал — снова сломал то, что ты заложил после предупреждения");
            }
        }
    }

    private static BlockPos next(ServerWorld world3, BoryaEntity who) {
        BlockPos key = who.walled();
        BlockPos feet = who.getBlockPos();
        if (key != null && WalledIn.mayWithBreaks(world3, key)) {
            return key;
        }
        LongOpenHashSet cell2 = WalledIn.closes2(world3, feet, null);
        if (cell2 == null) {
            return null;
        }
        Placed mark = Placed.of(world3);
        LongOpenHashSet look2 = new LongOpenHashSet();
        ArrayList<BlockPos> your = new ArrayList<BlockPos>();
        LongIterator longIterator = cell2.iterator();
        while (longIterator.hasNext()) {
            long toward = (Long)longIterator.next();
            BlockPos cell = BlockPos.fromLong((long)toward);
            List<BlockPos> around = WalledIn.wall2(cell);
            around.add(cell.down());
            for (BlockPos with2 : around) {
                if (!look2.add(with2.asLong()) || !mark.exists(with2) || !WalledIn.mayWithBreaks(world3, with2)) continue;
                your.add(with2);
            }
        }
        if (your.isEmpty()) {
            return null;
        }
        your.sort(Comparator.comparingDouble(with -> with.getSquaredDistance((Vec3i)feet)));
        for (BlockPos with3 : your.subList(0, Math.min(64, your.size()))) {
            if (WalledIn.closes2(world3, feet, with3) != null) continue;
            return with3;
        }
        return (BlockPos)your.get(0);
    }

    private static List<BlockPos> wall2(BlockPos cell) {
        ArrayList<BlockPos> around = new ArrayList<BlockPos>(List.of(cell.up(2)));
        for (Direction sides : Direction.Type.HORIZONTAL) {
            around.add(cell.offset(sides));
            around.add(cell.up().offset(sides));
        }
        return around;
    }

    private static boolean mayDiggingOut(ServerWorld world3, BoryaEntity who) {
        LongOpenHashSet cell2 = WalledIn.closes2(world3, who.getBlockPos(), null);
        if (cell2 == null) {
            return false;
        }
        Placed mark = Placed.of(world3);
        LongIterator longIterator = cell2.iterator();
        while (longIterator.hasNext()) {
            long toward = (Long)longIterator.next();
            for (BlockPos with : WalledIn.wall2(BlockPos.fromLong((long)toward))) {
                if (WalledIn.empty(world3, with, null) || mark.exists(with) || !WalledIn.mayWithBreaks(world3, with)) continue;
                return true;
            }
        }
        return false;
    }

    private static BlockPos up(ServerWorld world3, BlockPos feet) {
        BlockPos best = null;
        int better = 9;
        for (int dx = -1; dx <= 1; ++dx) {
            for (int dz = -1; dz <= 1; ++dz) {
                int z;
                int x;
                BlockPos place3;
                int difference;
                if (dx == 0 && dz == 0 || (difference = Math.abs((place3 = new BlockPos(x = feet.getX() + dx * 5, world3.getTopY(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, x, z = feet.getZ() + dz * 5), z)).getY() - feet.getY())) >= better || !world3.getFluidState(place3).isEmpty() || !world3.getFluidState(place3.down()).isEmpty()) continue;
                better = difference;
                best = place3;
            }
        }
        return best;
    }

    private static BlockPos alongNearest(ServerWorld world3, BoryaEntity who, BlockPos block) {
        LongOpenHashSet cell2 = WalledIn.closes2(world3, who.getBlockPos(), null);
        BlockPos best = who.getBlockPos();
        if (cell2 != null) {
            double far = Double.MAX_VALUE;
            LongIterator longIterator = cell2.iterator();
            while (longIterator.hasNext()) {
                long toward = (Long)longIterator.next();
                BlockPos cell = BlockPos.fromLong((long)toward);
                if (!(cell.getSquaredDistance((Vec3i)block) < far)) continue;
                far = cell.getSquaredDistance((Vec3i)block);
                best = cell;
            }
        }
        return best;
    }

    private static boolean mayWithBreaks(ServerWorld world3, BlockPos where) {
        BlockState block = world3.getBlockState(where);
        float durability = block.getHardness((BlockView)world3, where);
        return !block.isAir() && durability >= 0.0f && durability < 30.0f;
    }

    private void beganStory(BoryaEntity who, ServerWorld world3, long now2) {
        this.story = true;
        this.tryName.clear();
        this.filledIn.clear();
        this.warnedIn = -1L;
        this.warned = null;
        this.finishedSayingIn = -1L;
        this.brokeFilledIn = false;
        this.pocketBegan = WalledIn.closes2(world3, who.getBlockPos(), null);
        this.bookmarkLookIn = now2;
        McFriend.LOGGER.info("Боря: замуровал — история со стеной началась");
    }

    private void endStory(String whySo) {
        if (this.story) {
            McFriend.LOGGER.info("Боря: замуровал — история со стеной кончилась ({}), предупреждение забыто", whySo);
        }
        this.story = false;
        this.tryName.clear();
        this.filledIn.clear();
        this.warnedIn = -1L;
        this.warned = null;
        this.finishedSayingIn = -1L;
        this.brokeFilledIn = false;
        this.pocketBegan = null;
    }

    private static boolean inside(LongOpenHashSet cell2, PlayerEntity you) {
        return cell2 != null && you != null && !you.isSpectator() && (cell2.contains(you.getBlockPos().asLong()) || cell2.contains(you.getBlockPos().down().asLong()));
    }

    private boolean sheltered2(BoryaEntity who, ServerWorld world3, PlayerEntity you) {
        LongOpenHashSet cell2 = WalledIn.closes2(world3, who.getBlockPos(), null);
        if (!WalledIn.inside(cell2, you)) {
            return false;
        }
        McFriend.LOGGER.info("Боря: замуровал — ты запрыгнул ко мне: укрытие, не злюсь");
        if (this.goals2 != null) {
            world3.setBlockBreakingInfo(who.getEntityId(), this.goals2, -1);
            this.goals2 = null;
        }
        who.hurtTo(this.hurtWas);
        who.walled(null, null);
        this.willSayBehind = null;
        this.phase = Phase.WAIT;
        this.endStory("укрытие");
        Remark.say2(who, Lines.WALLED_SHELTERED, null);
        Gaze.eye3(who, (Entity)you);
        return true;
    }

    private boolean inPassageWay(BlockPos where) {
        long toward = where.asLong();
        if (this.tryName.contains(toward)) {
            return true;
        }
        if (this.pocketBegan != null && this.pocketBegan.contains(toward)) {
            return false;
        }
        for (Direction sides : Direction.values()) {
            if (!this.tryName.contains(where.offset(sides).asLong())) continue;
            return true;
        }
        return false;
    }

    private static boolean angryNearby(BoryaEntity who, PlayerEntity you) {
        for (MobEntity m : who.enemy().angry2()) {
            if (!m.isAlive() || !((double)m.distanceTo((Entity)who) <= 16.0) && (you == null || !((double)m.distanceTo((Entity)you) <= 16.0))) continue;
            return true;
        }
        return false;
    }

    private static boolean lavaBy(ServerWorld world3, BlockPos where) {
        for (BlockPos with : BlockPos.iterate((BlockPos)where.add(-2, -2, -2), (BlockPos)where.add(2, 2, 2))) {
            BlockState b = world3.getBlockState(with);
            if (!b.getFluidState().isIn(FluidTags.LAVA) && !b.getBlock().isIn(BlockTags.FIRE)) continue;
            return true;
        }
        return false;
    }

    private boolean bookmarkNoticed(BoryaEntity who, ServerWorld world3) {
        if (world3.getTime() % 5L != 0L) {
            return false;
        }
        long now2 = world3.getTime();
        if (this.warnedIn >= 0L && this.finishedSayingIn < 0L && who.bubble().phraseNow() != this.warned) {
            this.finishedSayingIn = now2;
            McFriend.LOGGER.info("Боря: замуровал — договорил предупреждение: дальше заклад в счёт");
        }
        List<BlockPos> fresh = Placed.of(world3).fresh(who.getBlockPos(), 32, this.bookmarkLookIn);
        this.bookmarkLookIn = now2;
        for (BlockPos where : fresh) {
            if (WalledIn.empty(world3, where, null) || !this.inPassageWay(where)) continue;
            PlayerEntity you = world3.getClosestPlayer((double)where.getX() + 0.5, (double)where.getY() + 0.5, (double)where.getZ() + 0.5, 32.0, false);
            LongOpenHashSet cell2 = WalledIn.closes2(world3, who.getBlockPos(), null);
            if (WalledIn.inside(cell2, you)) {
                McFriend.LOGGER.info("Боря: заклад {} — ты внутри со мной, укрытие, не в счёт", where.toShortString());
                continue;
            }
            if (WalledIn.angryNearby(who, you)) {
                McFriend.LOGGER.info("Боря: заклад {} — рядом злой, ты мог закрывать от него, не в счёт", where.toShortString());
                continue;
            }
            if (WalledIn.lavaBy(world3, where)) {
                McFriend.LOGGER.info("Боря: заклад {} — у прохода лава или огонь, не в счёт", where.toShortString());
                continue;
            }
            if (this.warnedIn < 0L) {
                this.warnedIn = now2;
                this.filledIn.add(where.asLong());
                this.brokeFilledIn = false;
                McFriend.LOGGER.info("Боря: заклад {} — ты заложил мой проход, предупреждаю", where.toShortString());
                Departure.warned2(who, you);
                this.warned = who.bubble().phraseNow();
                this.finishedSayingIn = this.warned == null ? now2 : -1L;
                continue;
            }
            if (this.finishedSayingIn < 0L || now2 - this.warnedIn < 100L || !this.brokeFilledIn) {
                this.filledIn.add(where.asLong());
                McFriend.LOGGER.info("Боря: заклад {} — {}", where.toShortString(), (this.finishedSayingIn < 0L ? "ещё говорю предупреждение, за тот же раз" : (now2 - this.warnedIn < 100L ? "одним махом с прошлым, одно предупреждение" : "заложенное ещё не сломал, не в счёт")));
                continue;
            }
            this.leave3(who, world3, you);
            return true;
        }
        return false;
    }

    private void leave3(BoryaEntity who, ServerWorld world3, PlayerEntity you) {
        McFriend.LOGGER.info("Боря: ты снова заложил мой проход после предупреждения — ухожу навсегда");
        if (this.goals2 != null) {
            world3.setBlockBreakingInfo(who.getEntityId(), this.goals2, -1);
            this.goals2 = null;
        }
        if (who.trip() == this.trip) {
            who.stop();
        }
        who.stop();
        this.trip = -1;
        this.phase = Phase.LEAVE;
        this.leaveWith = world3.getTime();
        this.leaveWhomDat = you;
        Departure.sayGoodbye(who, you);
    }

    private void leave2(BoryaEntity who, ServerWorld world3) {
        long pastTense;
        if (this.leaveWhomDat != null && this.leaveWhomDat.isAlive()) {
            Gaze.eye3(who, (Entity)this.leaveWhomDat);
        }
        if ((pastTense = world3.getTime() - this.leaveWith) > 10L && !who.bubble().say() || pastTense > 400L) {
            this.endStory("ушёл навсегда");
            Departure.leave(who, world3);
        }
    }

    @Override
    public void end(BoryaEntity who) {
        World world;
        if (this.phase == Phase.LEAVE && (world = who.getEntityWorld()) instanceof ServerWorld) {
            ServerWorld worldDeparture = (ServerWorld)world;
            if (!who.removed) {
                this.endStory("ушёл навсегда");
                Departure.leave(who, worldDeparture);
            }
        }
        if ((world = who.getEntityWorld()) instanceof ServerWorld) {
            ServerWorld world3 = (ServerWorld)world;
            if (this.goals2 != null) {
                world3.setBlockBreakingInfo(who.getEntityId(), this.goals2, -1);
            }
        }
        this.goals2 = null;
        if (who.trip() == this.trip) {
            who.stop();
        }
        this.trip = -1;
        this.phase = Phase.WAIT;
        who.hurry(false);
        who.eyes().release2();
    }

    @Override
    public boolean done(BoryaEntity who) {
        ServerWorld world3;
        World world;
        return who.walled() == null && this.phase != Phase.EXIT && this.phase != Phase.LEAVE && (!((world = who.getEntityWorld()) instanceof ServerWorld) || !WalledIn.hold3(who, world3 = (ServerWorld)world));
    }

    public static LongOpenHashSet closes2(ServerWorld world3, BlockPos feet, BlockPos WITHOUT) {
        LongOpenHashSet saw = new LongOpenHashSet();
        return WalledIn.goAround(world3, feet, WITHOUT, saw, toward -> saw.size() > 800) != null ? null : saw;
    }

    private static boolean closesWithTop(ServerWorld world3, LongOpenHashSet cell2, BlockPos block) {
        for (int h = 1; h <= 8; ++h) {
            if (WalledIn.empty(world3, block.up(h), null)) continue;
            return false;
        }
        boolean above = false;
        LongIterator longIterator = cell2.iterator();
        while (longIterator.hasNext()) {
            long toward = (Long)longIterator.next();
            BlockPos roof = WalledIn.roof(world3, BlockPos.fromLong((long)toward));
            if (roof == null) {
                return false;
            }
            above |= roof.equals(block);
        }
        return above;
    }

    private static BlockPos roof(ServerWorld world3, BlockPos cell) {
        for (int h = 1; h <= 8; ++h) {
            BlockPos above = cell.up(h);
            if (WalledIn.empty(world3, above, null)) continue;
            return above;
        }
        return null;
    }

    private static BlockPos outward(ServerWorld world3, BlockPos feet, BlockPos hole, LongOpenHashSet pocket) {
        return WalledIn.goAround(world3, feet, null, new LongOpenHashSet(), toward -> {
            double dx = toward.getX() - hole.getX();
            double dz = toward.getZ() - hole.getZ();
            return !pocket.contains(toward.asLong()) && dx * dx + dz * dz >= 25.0 && !WalledIn.empty(world3, toward.down(), null) && world3.getFluidState(toward).isEmpty();
        });
    }

    private static BlockPos goAround(ServerWorld world3, BlockPos feet, BlockPos WITHOUT, LongOpenHashSet saw, Predicate<BlockPos> grip2) {
        ArrayDeque<BlockPos> queue = new ArrayDeque<BlockPos>();
        queue.add(feet.toImmutable());
        saw.add(feet.asLong());
        while (!queue.isEmpty() && saw.size() < 4096) {
            BlockPos toward = (BlockPos)queue.poll();
            if (grip2.test(toward)) {
                return toward;
            }
            for (Direction sides : Direction.Type.HORIZONTAL) {
                BlockPos tr = toward.offset(sides);
                if (WalledIn.empty(world3, tr, WITHOUT) && WalledIn.empty(world3, tr.up(), WITHOUT)) {
                    WalledIn.add(tr, saw, queue);
                    continue;
                }
                if (!WalledIn.empty(world3, toward.up(2), WITHOUT) || !WalledIn.empty(world3, tr.up(), WITHOUT) || !WalledIn.empty(world3, tr.up(2), WITHOUT)) continue;
                WalledIn.add(tr.up(), saw, queue);
            }
            if (WalledIn.empty(world3, toward.down(), WITHOUT)) {
                WalledIn.add(toward.down(), saw, queue);
            }
            if (world3.getFluidState(toward).getFluid() != Fluids.WATER || !WalledIn.empty(world3, toward.up(), WITHOUT)) continue;
            WalledIn.add(toward.up(), saw, queue);
        }
        return null;
    }

    private static void add(BlockPos where, LongOpenHashSet saw, ArrayDeque<BlockPos> queue) {
        if (saw.add(where.asLong())) {
            queue.add(where);
        }
    }

    private static boolean empty(ServerWorld world3, BlockPos where, BlockPos WITHOUT) {
        if (where.equals(WITHOUT) || !world3.canSetBlock(where)) {
            return true;
        }
        BlockState block = world3.getBlockState(where);
        return block.getCollisionShape((BlockView)world3, where).isEmpty() || block.getBlock().isIn(BlockTags.WOODEN_DOORS) || block.getBlock().isIn(BlockTags.FENCE_GATES) || block.getBlock().isIn(BlockTags.WOODEN_TRAPDOORS);
    }

    private static enum Phase {
        WAIT,
        BREAKS,
        GRUMBLING,
        EXIT,
        LEAVE;

    }
}

