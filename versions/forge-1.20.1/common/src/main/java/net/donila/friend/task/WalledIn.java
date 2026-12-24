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
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Plane;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.Vec3;

public final class WalledIn implements Task {
    static final int RANK = 12;
    static final int FAR = 32;
    static final int OPENS_CELL = 800;
    static final long WAIT = 200L;
    static final long GRUMBLING_TIME_N_IN = 400L;
    static final double TOOK_OUT = 4.0;
    static final float NOT_WITH_BREAKS = 30.0F;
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
    private Player leaveWhomDat;
    private Lines.Phrase warned;
    private long finishedSayingIn = -1L;
    static final long SECOND_NOT_EARLY = 100L;
    static final double ANGRY_NEAREST = 16.0;
    static final int LAVA_NEAREST = 2;
    static final long GOODBYE_LONG = 400L;
    private WalledIn.Phase phase = WalledIn.Phase.WAIT;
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
        hold3 = who.getUUID();
        holdWith = who.level().getGameTime();
    }

    private static boolean hold3(BoryaEntity who, ServerLevel world3) {
        if (!who.getUUID().equals(hold3)) {
            return false;
        }

        if (who.enemy().nearest2(who, 16.0) == null
            && world3.getGameTime() - holdWith <= 2400L
            && !Sleep.youLayDown(world3, who)
            && Placed.of(world3).fresh(who.blockPosition(), 32, holdWith + 1L).isEmpty()) {
            return true;
        }

        hold3 = null;
        return false;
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
        return switch (this.phase) {
            case WAIT -> "ждёт, что откроешь";
            case BREAKS -> "ломает выход";
            case GRUMBLING -> "не сломать, ворчит";
            case EXIT -> "выходит наружу";
            case LEAVE -> "уходит навсегда";
        };
    }

    @Override
    public boolean claims(BoryaEntity who) {
        if (!(who.level() instanceof ServerLevel world3 && !who.isSleeping() && !who.inFaint())) {
            return false;
        } else if (who.walled() == null && !hold3(who, world3)) {
            List<BlockPos> fresh = Placed.of(world3).fresh(who.blockPosition(), 32, this.lookIn);
            this.lookIn = world3.getGameTime();
            if (fresh.isEmpty()) {
                return false;
            }

            LongOpenHashSet cell2 = closes2(world3, who.blockPosition(), null);
            if (cell2 == null) {
                return false;
            }

            for (int i = fresh.size() - 1; i >= 0; i--) {
                BlockPos block = fresh.get(i);
                if (!empty(world3, block, null) && (closes2(world3, who.blockPosition(), block) == null || closesWithTop(world3, cell2, block))) {
                    Player you = world3.getNearestPlayer(block.getX() + 0.5, block.getY() + 0.5, block.getZ() + 0.5, 32.0, false);
                    if (!inside(cell2, you)) {
                        who.walled(block, you == null ? null : you.getUUID());
                        McFriend.LOGGER
                            .info("Боря: замуровал — блок {} закрыл последний выход, я в {}", block.toShortString(), who.blockPosition().toShortString());
                        return true;
                    }

                    McFriend.LOGGER.info("Боря: блок {} закрыл выход, но ты внутри со мной — укрытие", block.toShortString());
                }
            }

            return false;
        } else {
            return true;
        }
    }

    @Override
    public void begin(BoryaEntity who) {
        long now2 = who.level().getGameTime();
        if (!this.story && who.walled() != null && who.level() instanceof ServerLevel worldStory) {
            this.beganStory(who, worldStory, now2);
        }

        who.stop();
        this.phase = WalledIn.Phase.WAIT;
        this.with = now2;
        this.goals2 = null;
        this.made = 0.0;
        this.trip = -1;
        this.pocket = null;
        this.lid = false;
        if (who.walled() != null && who.level() instanceof ServerLevel world3) {
            this.pocket = closes2(world3, who.blockPosition(), null);
            this.lid = this.pocket != null && closes2(world3, who.blockPosition(), who.walled()) != null;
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
        if (who.level() instanceof ServerLevel world3) {
            if (this.phase == WalledIn.Phase.LEAVE) {
                this.leave2(who, world3);
            } else if (!this.story || !this.bookmarkNoticed(who, world3)) {
                if (this.phase == WalledIn.Phase.EXIT) {
                    this.exit(who, world3);
                } else if (who.walled() != null) {
                    long now2 = world3.getGameTime();
                    Player you = who2(world3, who);
                    if (now2 % 10L != 0L || you == null || !this.sheltered2(who, world3, you)) {
                        if (now2 % 10L == 0L && closes2(world3, who.blockPosition(), null) == null) {
                            this.exitExists(who, world3);
                        } else if (this.lid && this.broke2 == null && empty(world3, who.walled(), null)) {
                            this.forgave(who);
                            this.diggingOut(who, world3);
                        } else {
                            switch (this.phase) {
                                case WAIT:
                                    if (you != null) {
                                        Gaze.eye3(who, you);
                                    }

                                    if (now2 - this.with >= 200L) {
                                        who.hurtBehindWall(now2 + 1200L);
                                        if (next(world3, who) == null && !mayDiggingOut(world3, who)) {
                                            this.phase = WalledIn.Phase.GRUMBLING;
                                            this.grumblingIn = now2;
                                            McFriend.LOGGER.info("Боря: замуровал — сломать нечего, ворчу");
                                        } else {
                                            this.phase = WalledIn.Phase.BREAKS;
                                            who.grumblingNotLook(Lines.WALLED_BREAKS);
                                            McFriend.LOGGER.info("Боря: замуровал — не открыл, ломаю сам");
                                        }
                                    }
                                    break;
                                case BREAKS:
                                    this.breaks(who, world3);
                                    break;
                                case GRUMBLING:
                                    if (you != null) {
                                        Gaze.eye3(who, you);
                                    }

                                    if (now2 - this.grumblingIn >= 400L) {
                                        this.grumblingIn = now2;
                                        who.hurtBehindWall(now2 + 1200L);
                                        this.grumbling2(who, Lines.WALLED_WHY);
                                    }
                            }
                        }
                    }
                }
            }
        }
    }

    private void grumbling2(BoryaEntity who, ResourceLocation kind) {
        if (who.level() instanceof ServerLevel world3) {
            Player you = who2(world3, who);
            if (you != null) {
                who.grumbling2(kind, Set.of(), you);
            }
        }
    }

    private static Player who2(ServerLevel world3, BoryaEntity who) {
        return who.walledWho() == null ? world3.getNearestPlayer(who, 64.0) : world3.getPlayerByUUID(who.walledWho());
    }

    private void forgave(BoryaEntity who) {
        who.hurtTo(this.hurtWas);
        McFriend.LOGGER.info("Боря: замуровал — ты сам откопал, не злюсь");
    }

    private void exitExists(BoryaEntity who, ServerLevel world3) {
        if (this.broke2 == null) {
            this.forgave(who);
        }

        BlockPos offFrom = this.broke2 != null ? this.broke2 : who.walled();
        BlockPos whereTo = offFrom != null && this.pocket != null ? outward(world3, who.blockPosition(), offFrom, this.pocket) : null;
        McFriend.LOGGER.info("Боря: замуровал — выход есть{}", whereTo == null ? ", всё" : ", выхожу в " + whereTo.toShortString());
        this.leave(who, world3, whereTo);
    }

    private void diggingOut(BoryaEntity who, ServerLevel world3) {
        BlockPos whereTo = up(world3, who.blockPosition());
        McFriend.LOGGER.info("Боря: замуровал — выкапываюсь{}", whereTo == null ? ", некуда" : " в " + whereTo.toShortString());
        this.leave(who, world3, whereTo);
    }

    private void leave(BoryaEntity who, ServerLevel world3, BlockPos whereTo) {
        who.walled(null, null);
        this.willSayBehind = null;
        who.eyes().release2();
        who.hurry(false);
        if (whereTo != null && who.sendTo(whereTo)) {
            this.phase = WalledIn.Phase.EXIT;
            this.outward = whereTo;
            this.with = world3.getGameTime();
            this.trip = who.trip();
        } else {
            this.endStory("выход есть, идти некуда");
        }
    }

    private void nothingBreaks(BoryaEntity who, ServerLevel world3) {
        if (mayDiggingOut(world3, who)) {
            this.diggingOut(who, world3);
        } else {
            McFriend.LOGGER.info("Боря: замуровал — сломать нечего, ворчу");
            this.phase = WalledIn.Phase.GRUMBLING;
            this.grumblingIn = world3.getGameTime();
        }
    }

    private void exit(BoryaEntity who, ServerLevel world3) {
        double dx = this.outward.getX() + 0.5 - who.getX();
        double dz = this.outward.getZ() + 0.5 - who.getZ();
        boolean steppedTo2 = dx * dx + dz * dz <= 0.36;
        if (!steppedTo2 && world3.getGameTime() % 10L == 0L) {
            List<BlockPos> fresh = Placed.of(world3).fresh(who.blockPosition(), 32, this.with - 20L);
            LongOpenHashSet cell2 = fresh.isEmpty() ? null : closes2(world3, who.blockPosition(), null);
            BlockPos your = cell2 == null ? null : closes(world3, who, fresh);
            if (your != null) {
                McFriend.LOGGER.info("Боря: замуровал — выхожу, а ты закрыл проход блоком {}: ломаю его", your.toShortString());
                this.again(who, world3, cell2, your);
                return;
            }
        }

        if (steppedTo2 || who.trip() != this.trip || world3.getGameTime() - this.with > 400L) {
            if (who.trip() == this.trip) {
                who.stop();
            }

            this.trip = -1;
            LongOpenHashSet cell2 = steppedTo2 ? null : closes2(world3, who.blockPosition(), null);
            if (cell2 != null) {
                McFriend.LOGGER.info("Боря: замуровал — встал в {}, а выхода нет: не вышел, ломаю дальше", who.blockPosition().toShortString());
                this.again(who, world3, cell2, null);
                return;
            }

            McFriend.LOGGER.info("Боря: замуровал — вышел, я в {}", who.blockPosition().toShortString());
            this.phase = WalledIn.Phase.WAIT;
            this.endStory("вышел");
        }
    }

    private void again(BoryaEntity who, ServerLevel world3, LongOpenHashSet cell2, BlockPos your) {
        if (who.trip() == this.trip) {
            who.stop();
        }

        this.trip = -1;
        Player you = world3.getNearestPlayer(who, 64.0);
        who.walled(your != null ? your : who.blockPosition(), you == null ? null : you.getUUID());
        this.pocket = cell2;
        this.lid = false;
        this.goals2 = null;
        this.phase = WalledIn.Phase.BREAKS;
    }

    private static BlockPos closes(ServerLevel world3, BoryaEntity who, List<BlockPos> fresh) {
        BlockPos feet = who.blockPosition();

        for (int i = fresh.size() - 1; i >= 0; i--) {
            BlockPos block = fresh.get(i);
            if (!empty(world3, block, null) && mayWithBreaks(world3, block) && closes2(world3, feet, block) == null) {
                return block;
            }
        }

        for (int i = fresh.size() - 1; i >= 0; i--) {
            BlockPos block = fresh.get(i);
            if (!empty(world3, block, null) && mayWithBreaks(world3, block) && block.distSqr(feet) <= 36.0) {
                return block;
            }
        }

        return null;
    }

    private void breaks(BoryaEntity who, ServerLevel world3) {
        if (this.goals2 == null || world3.getBlockState(this.goals2).isAir()) {
            LongOpenHashSet cell2 = closes2(world3, who.blockPosition(), null);
            if (cell2 == null) {
                this.exitExists(who, world3);
                return;
            }

            this.pocket = cell2;
            this.goals2 = next(world3, who);
            this.made = 0.0;
            if (this.goals2 == null) {
                this.nothingBreaks(who, world3);
                return;
            }

            McFriend.LOGGER.info("Боря: замуровал — ломаю {}", this.goals2.toShortString());
        }

        BlockPos where = this.goals2;
        BlockState block = world3.getBlockState(where);
        Vec3 middle = Vec3.atCenterOf(where);
        if (who.getEyePosition().distanceTo(middle) > 4.0) {
            if (who.trip() != this.trip && who.tickCount - this.sendIIn >= 40) {
                BlockPos nearest = alongNearest(world3, who, where);
                if (nearest.equals(who.blockPosition())) {
                    this.goals2 = null;
                    this.nothingBreaks(who, world3);
                    return;
                }

                this.sendIIn = who.tickCount;
                who.eyes().release2();
                who.hurry(true);
                who.sendTo(nearest);
                this.trip = who.trip();
            }
        } else {
            if (who.trip() == this.trip) {
                who.stop();
            }

            this.trip = -1;
            Gaze.eye3(who, middle);
            double asideX = middle.x - who.getX();
            double asideZ = middle.z - who.getZ();
            if (!(asideX * asideX + asideZ * asideZ > 1.0) || !(Gaze.asideTo(who, middle) > 25.0)) {
                if (this.swing++ % 5 == 0) {
                    who.swing(InteractionHand.MAIN_HAND);
                    SoundType sound = block.getSoundType();
                    world3.playSound(null, where, sound.getHitSound(), SoundSource.BLOCKS, (sound.getVolume() + 1.0F) / 8.0F, sound.getPitch() * 0.5F);
                }

                this.made = this.made + 1.0 / Math.max(1.0, Breaking.ticks(world3, where, block, who));
                world3.destroyBlockProgress(who.getId(), where, Math.min(9, (int)(this.made * 10.0)));
                if (this.made >= 1.0) {
                    world3.destroyBlockProgress(who.getId(), where, -1);
                    world3.destroyBlock(where, true, who);
                    this.broke2 = where;
                    this.goals2 = null;
                    this.tryName.add(where.asLong());
                    if (this.filledIn.contains(where.asLong())) {
                        this.brokeFilledIn = true;
                        McFriend.LOGGER.info("Боря: замуровал — снова сломал то, что ты заложил после предупреждения");
                    }
                }
            }
        }
    }

    private static BlockPos next(ServerLevel world3, BoryaEntity who) {
        BlockPos key = who.walled();
        BlockPos feet = who.blockPosition();
        if (key != null && mayWithBreaks(world3, key)) {
            return key;
        }

        LongOpenHashSet cell2 = closes2(world3, feet, null);
        if (cell2 == null) {
            return null;
        }

        Placed mark = Placed.of(world3);
        LongOpenHashSet look2 = new LongOpenHashSet();
        List<BlockPos> your = new ArrayList<>();
        LongIterator var8 = cell2.iterator();

        while (var8.hasNext()) {
            long toward = (Long)var8.next();
            BlockPos cell = BlockPos.of(toward);
            List<BlockPos> around = wall2(cell);
            around.add(cell.below());

            for (BlockPos with : around) {
                if (look2.add(with.asLong()) && mark.exists(with) && mayWithBreaks(world3, with)) {
                    your.add(with);
                }
            }
        }

        if (your.isEmpty()) {
            return null;
        }

        your.sort(Comparator.comparingDouble(withX -> withX.distSqr(feet)));

        for (BlockPos with : your.subList(0, Math.min(64, your.size()))) {
            if (closes2(world3, feet, with) == null) {
                return with;
            }
        }

        return your.get(0);
    }

    private static List<BlockPos> wall2(BlockPos cell) {
        List<BlockPos> around = new ArrayList<>(List.of(cell.above(2)));

        for (Direction sides : Plane.HORIZONTAL) {
            around.add(cell.relative(sides));
            around.add(cell.above().relative(sides));
        }

        return around;
    }

    private static boolean mayDiggingOut(ServerLevel world3, BoryaEntity who) {
        LongOpenHashSet cell2 = closes2(world3, who.blockPosition(), null);
        if (cell2 == null) {
            return false;
        }

        Placed mark = Placed.of(world3);
        LongIterator var4 = cell2.iterator();

        while (var4.hasNext()) {
            long toward = (Long)var4.next();

            for (BlockPos with : wall2(BlockPos.of(toward))) {
                if (!empty(world3, with, null) && !mark.exists(with) && mayWithBreaks(world3, with)) {
                    return true;
                }
            }
        }

        return false;
    }

    private static BlockPos up(ServerLevel world3, BlockPos feet) {
        BlockPos best = null;
        int better = 9;

        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                if (dx != 0 || dz != 0) {
                    int x = feet.getX() + dx * 5;
                    int z = feet.getZ() + dz * 5;
                    BlockPos place3 = new BlockPos(x, world3.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z), z);
                    int difference = Math.abs(place3.getY() - feet.getY());
                    if (difference < better && world3.getFluidState(place3).isEmpty() && world3.getFluidState(place3.below()).isEmpty()) {
                        better = difference;
                        best = place3;
                    }
                }
            }
        }

        return best;
    }

    private static BlockPos alongNearest(ServerLevel world3, BoryaEntity who, BlockPos block) {
        LongOpenHashSet cell2 = closes2(world3, who.blockPosition(), null);
        BlockPos best = who.blockPosition();
        if (cell2 != null) {
            double far = Double.MAX_VALUE;
            LongIterator var7 = cell2.iterator();

            while (var7.hasNext()) {
                long toward = (Long)var7.next();
                BlockPos cell = BlockPos.of(toward);
                if (cell.distSqr(block) < far) {
                    far = cell.distSqr(block);
                    best = cell;
                }
            }
        }

        return best;
    }

    private static boolean mayWithBreaks(ServerLevel world3, BlockPos where) {
        BlockState block = world3.getBlockState(where);
        float durability = block.getDestroySpeed(world3, where);
        return !block.isAir() && durability >= 0.0F && durability < 30.0F;
    }

    private void beganStory(BoryaEntity who, ServerLevel world3, long now2) {
        this.story = true;
        this.tryName.clear();
        this.filledIn.clear();
        this.warnedIn = -1L;
        this.warned = null;
        this.finishedSayingIn = -1L;
        this.brokeFilledIn = false;
        this.pocketBegan = closes2(world3, who.blockPosition(), null);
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

    private static boolean inside(LongOpenHashSet cell2, Player you) {
        return cell2 != null
            && you != null
            && !you.isSpectator()
            && (cell2.contains(you.blockPosition().asLong()) || cell2.contains(you.blockPosition().below().asLong()));
    }

    private boolean sheltered2(BoryaEntity who, ServerLevel world3, Player you) {
        LongOpenHashSet cell2 = closes2(world3, who.blockPosition(), null);
        if (!inside(cell2, you)) {
            return false;
        }

        McFriend.LOGGER.info("Боря: замуровал — ты запрыгнул ко мне: укрытие, не злюсь");
        if (this.goals2 != null) {
            world3.destroyBlockProgress(who.getId(), this.goals2, -1);
            this.goals2 = null;
        }

        who.hurtTo(this.hurtWas);
        who.walled(null, null);
        this.willSayBehind = null;
        this.phase = WalledIn.Phase.WAIT;
        this.endStory("укрытие");
        Remark.say2(who, Lines.WALLED_SHELTERED, null);
        Gaze.eye3(who, you);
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
            if (this.tryName.contains(where.relative(sides).asLong())) {
                return true;
            }
        }

        return false;
    }

    private static boolean angryNearby(BoryaEntity who, Player you) {
        for (Mob m : who.enemy().angry2()) {
            if (m.isAlive() && (m.distanceTo(who) <= 16.0 || you != null && m.distanceTo(you) <= 16.0)) {
                return true;
            }
        }

        return false;
    }

    private static boolean lavaBy(ServerLevel world3, BlockPos where) {
        for (BlockPos with : BlockPos.betweenClosed(where.offset(-2, -2, -2), where.offset(2, 2, 2))) {
            BlockState b = world3.getBlockState(with);
            if (b.getFluidState().is(FluidTags.LAVA) || b.is(BlockTags.FIRE)) {
                return true;
            }
        }

        return false;
    }

    private boolean bookmarkNoticed(BoryaEntity who, ServerLevel world3) {
        if (world3.getGameTime() % 5L != 0L) {
            return false;
        }

        long now2 = world3.getGameTime();
        if (this.warnedIn >= 0L && this.finishedSayingIn < 0L && who.bubble().phraseNow() != this.warned) {
            this.finishedSayingIn = now2;
            McFriend.LOGGER.info("Боря: замуровал — договорил предупреждение: дальше заклад в счёт");
        }

        List<BlockPos> fresh = Placed.of(world3).fresh(who.blockPosition(), 32, this.bookmarkLookIn);
        this.bookmarkLookIn = now2;

        for (BlockPos where : fresh) {
            if (!empty(world3, where, null) && this.inPassageWay(where)) {
                Player you = world3.getNearestPlayer(where.getX() + 0.5, where.getY() + 0.5, where.getZ() + 0.5, 32.0, false);
                LongOpenHashSet cell2 = closes2(world3, who.blockPosition(), null);
                if (inside(cell2, you)) {
                    McFriend.LOGGER.info("Боря: заклад {} — ты внутри со мной, укрытие, не в счёт", where.toShortString());
                } else if (angryNearby(who, you)) {
                    McFriend.LOGGER.info("Боря: заклад {} — рядом злой, ты мог закрывать от него, не в счёт", where.toShortString());
                } else if (lavaBy(world3, where)) {
                    McFriend.LOGGER.info("Боря: заклад {} — у прохода лава или огонь, не в счёт", where.toShortString());
                } else if (this.warnedIn < 0L) {
                    this.warnedIn = now2;
                    this.filledIn.add(where.asLong());
                    this.brokeFilledIn = false;
                    McFriend.LOGGER.info("Боря: заклад {} — ты заложил мой проход, предупреждаю", where.toShortString());
                    Departure.warned2(who, you);
                    this.warned = who.bubble().phraseNow();
                    this.finishedSayingIn = this.warned == null ? now2 : -1L;
                } else {
                    if (this.finishedSayingIn >= 0L && now2 - this.warnedIn >= 100L && this.brokeFilledIn) {
                        this.leave3(who, world3, you);
                        return true;
                    }

                    this.filledIn.add(where.asLong());
                    McFriend.LOGGER
                        .info(
                            "Боря: заклад {} — {}",
                            where.toShortString(),
                            this.finishedSayingIn < 0L
                                ? "ещё говорю предупреждение, за тот же раз"
                                : (now2 - this.warnedIn < 100L ? "одним махом с прошлым, одно предупреждение" : "заложенное ещё не сломал, не в счёт")
                        );
                }
            }
        }

        return false;
    }

    private void leave3(BoryaEntity who, ServerLevel world3, Player you) {
        McFriend.LOGGER.info("Боря: ты снова заложил мой проход после предупреждения — ухожу навсегда");
        if (this.goals2 != null) {
            world3.destroyBlockProgress(who.getId(), this.goals2, -1);
            this.goals2 = null;
        }

        if (who.trip() == this.trip) {
            who.stop();
        }

        who.stop();
        this.trip = -1;
        this.phase = WalledIn.Phase.LEAVE;
        this.leaveWith = world3.getGameTime();
        this.leaveWhomDat = you;
        Departure.sayGoodbye(who, you);
    }

    private void leave2(BoryaEntity who, ServerLevel world3) {
        if (this.leaveWhomDat != null && this.leaveWhomDat.isAlive()) {
            Gaze.eye3(who, this.leaveWhomDat);
        }

        long pastTense = world3.getGameTime() - this.leaveWith;
        if (pastTense > 10L && !who.bubble().say() || pastTense > 400L) {
            this.endStory("ушёл навсегда");
            Departure.leave(who, world3);
        }
    }

    @Override
    public void end(BoryaEntity who) {
        if (this.phase == WalledIn.Phase.LEAVE && who.level() instanceof ServerLevel worldDeparture && !who.isRemoved()) {
            this.endStory("ушёл навсегда");
            Departure.leave(who, worldDeparture);
        }

        if (who.level() instanceof ServerLevel world3 && this.goals2 != null) {
            world3.destroyBlockProgress(who.getId(), this.goals2, -1);
        }

        this.goals2 = null;
        if (who.trip() == this.trip) {
            who.stop();
        }

        this.trip = -1;
        this.phase = WalledIn.Phase.WAIT;
        who.hurry(false);
        who.eyes().release2();
    }

    @Override
    public boolean done(BoryaEntity who) {
        return who.walled() == null
            && this.phase != WalledIn.Phase.EXIT
            && this.phase != WalledIn.Phase.LEAVE
            && !(who.level() instanceof ServerLevel world3 && hold3(who, world3));
    }

    public static LongOpenHashSet closes2(ServerLevel world3, BlockPos feet, BlockPos WITHOUT) {
        LongOpenHashSet saw = new LongOpenHashSet();
        return goAround(world3, feet, WITHOUT, saw, toward -> saw.size() > 800) != null ? null : saw;
    }

    private static boolean closesWithTop(ServerLevel world3, LongOpenHashSet cell2, BlockPos block) {
        for (int h = 1; h <= 8; h++) {
            if (!empty(world3, block.above(h), null)) {
                return false;
            }
        }

        boolean above = false;
        LongIterator var4 = cell2.iterator();

        while (var4.hasNext()) {
            long toward = (Long)var4.next();
            BlockPos roof = roof(world3, BlockPos.of(toward));
            if (roof == null) {
                return false;
            }

            above |= roof.equals(block);
        }

        return above;
    }

    private static BlockPos roof(ServerLevel world3, BlockPos cell) {
        for (int h = 1; h <= 8; h++) {
            BlockPos above = cell.above(h);
            if (!empty(world3, above, null)) {
                return above;
            }
        }

        return null;
    }

    private static BlockPos outward(ServerLevel world3, BlockPos feet, BlockPos hole, LongOpenHashSet pocket) {
        return goAround(world3, feet, null, new LongOpenHashSet(), toward -> {
            double dx = toward.getX() - hole.getX();
            double dz = toward.getZ() - hole.getZ();
            return !pocket.contains(toward.asLong()) && dx * dx + dz * dz >= 25.0 && !empty(world3, toward.below(), null) && world3.getFluidState(toward).isEmpty();
        });
    }

    private static BlockPos goAround(ServerLevel world3, BlockPos feet, BlockPos WITHOUT, LongOpenHashSet saw, Predicate<BlockPos> grip2) {
        ArrayDeque<BlockPos> queue = new ArrayDeque<>();
        queue.add(feet.immutable());
        saw.add(feet.asLong());

        while (!queue.isEmpty() && saw.size() < 4096) {
            BlockPos toward = queue.poll();
            if (grip2.test(toward)) {
                return toward;
            }

            for (Direction sides : Plane.HORIZONTAL) {
                BlockPos tr = toward.relative(sides);
                if (empty(world3, tr, WITHOUT) && empty(world3, tr.above(), WITHOUT)) {
                    add(tr, saw, queue);
                } else if (empty(world3, toward.above(2), WITHOUT) && empty(world3, tr.above(), WITHOUT) && empty(world3, tr.above(2), WITHOUT)) {
                    add(tr.above(), saw, queue);
                }
            }

            if (empty(world3, toward.below(), WITHOUT)) {
                add(toward.below(), saw, queue);
            }

            if (world3.getFluidState(toward).is(Fluids.WATER) && empty(world3, toward.above(), WITHOUT)) {
                add(toward.above(), saw, queue);
            }
        }

        return null;
    }

    private static void add(BlockPos where, LongOpenHashSet saw, ArrayDeque<BlockPos> queue) {
        if (saw.add(where.asLong())) {
            queue.add(where);
        }
    }

    private static boolean empty(ServerLevel world3, BlockPos where, BlockPos WITHOUT) {
        if (!where.equals(WITHOUT) && world3.isLoaded(where)) {
            BlockState block = world3.getBlockState(where);
            return block.getCollisionShape(world3, where).isEmpty()
                || block.is(BlockTags.WOODEN_DOORS)
                || block.is(BlockTags.FENCE_GATES)
                || block.is(BlockTags.WOODEN_TRAPDOORS);
        } else {
            return true;
        }
    }

    private enum Phase {
        WAIT,
        BREAKS,
        GRUMBLING,
        EXIT,
        LEAVE;
    }
}
