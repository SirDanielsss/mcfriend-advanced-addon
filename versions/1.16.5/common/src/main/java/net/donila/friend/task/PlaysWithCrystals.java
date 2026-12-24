/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.task;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.move.Terrain;
import net.donila.friend.talk.Lines;
import net.donila.friend.talk.Remark;
import net.donila.friend.task.Gaze;
import net.donila.friend.task.Spots;
import net.donila.friend.task.Task;
import net.donila.friend.task.Underground;
import net.donila.friend.task.Buildings;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.entity.Entity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.Vec3i;
import net.minecraft.world.BlockView;

final class PlaysWithCrystals
implements Task {
    static final int RANK = 11;
    static final int RUN_TICK = 160;
    static final int PLAYS_TICK = 900;
    static final int PHRASE_TIME_N_IN = 400;
    private Manner how;
    private PlayerEntity you;
    private int with;
    private boolean ended;
    private int trip = -1;
    private List<BlockPos> whereTo = List.of();
    private int step2;
    private BlockPos crystal;
    static final int TOUCHES_IT_TIME_N = 3;
    private int touches;
    private final Map<BlockPos, Integer> touchesIt = new HashMap<BlockPos, Integer>();
    static final int REMEMBERS_TICK = 1200;
    private int touchesItIn;
    static final double TOOK_OUT = 2.5;
    static final double STEPPED_TO_TOOK_OUT = 3.0;
    static final double WITH_STOCK = 2.2;
    private boolean steppedTo2;
    private final Set<BlockPos> cannotReach = new HashSet<BlockPos>();
    private int phraseIn;

    PlaysWithCrystals() {
    }

    @Override
    public String name() {
        return "играет с кристаллами";
    }

    @Override
    public String doing() {
        return this.how == Manner.RUN ? "бегает по кристаллам" : "играет с кристаллами";
    }

    @Override
    public int rank() {
        return 11;
    }

    @Override
    public boolean claims(BoryaEntity who) {
        if (who.tasks().current() == this) {
            return !this.ended;
        }
        if (!Underground.free(who) || who.bubble().say()) {
            return false;
        }
        PlayerEntity you = Underground.you(who);
        return you != null && (double)who.distanceTo((Entity)you) <= 8.0 && (who.building22().ring(who) || who.building22().play(who));
    }

    @Override
    public void begin(BoryaEntity who) {
        this.you = Underground.you(who);
        this.with = who.age;
        this.ended = this.you == null;
        this.trip = -1;
        this.step2 = 0;
        this.crystal = null;
        this.phraseIn = -400;
        if (this.ended) {
            return;
        }
        if (who.building22().ring(who)) {
            this.how = Manner.RUN;
            this.ring(who, who.getBlockPos().down(), 1.0f);
            boolean willSay = Remark.say2(who, Lines.MINE_GEODE, this, Set.of("зазвенел"), Set.of("зазвенел"));
            who.met().met(Lines.MINE_GEODE);
            ArrayList<BlockPos> floor2 = new ArrayList<BlockPos>();
            for (BlockPos r2 : who.building22().amethyst()) {
                BlockPos feet = r2.up();
                if (!(r2.getSquaredDistance((Vec3i)who.getBlockPos()) <= 49.0) || !Terrain.standable((BlockView)who.getEntityWorld(), feet, who.getHeight())) continue;
                floor2.add(feet);
            }
            Collections.shuffle(floor2, new Random(who.getEntityWorld().random.nextLong()));
            this.whereTo = floor2.subList(0, Math.min(5, floor2.size()));
            McFriend.LOGGER.info("Боря: жеода — зазвенело под лапой{}, бегаю: {} мест", (willSay ? ", сказал" : ""), this.whereTo.size());
            this.far2(who);
            return;
        }
        this.how = Manner.PLAYS;
        this.touchesIt.values().removeIf(tr -> who.age - tr > 1200 || tr > who.age);
        this.touches = 0;
        this.cannotReach.clear();
        this.crystal = this.next(who, null);
        boolean bl = this.ended = this.crystal == null;
        if (!this.ended) {
            this.alongWillReach(who);
            McFriend.LOGGER.info("Боря: жеода — ты стоишь, играю с кристаллом {}", this.crystal.toShortString());
        }
    }

    private void far2(BoryaEntity who) {
        if (this.step2 >= this.whereTo.size()) {
            this.ended = true;
            return;
        }
        who.hurry(true);
        who.WalkTo(this.whereTo.get(this.step2++));
        this.trip = who.trip();
    }

    private BlockPos next(BoryaEntity who, BlockPos except) {
        BlockPos best2 = null;
        int whenName = Integer.MAX_VALUE;
        for (BlockPos toward : who.building22().crystal2(who)) {
            int tr = this.touchesIt.getOrDefault(toward, Integer.MIN_VALUE);
            if (toward.equals(except) || this.cannotReach.contains(toward) || tr >= whenName || !this.tookOut(who, toward)) continue;
            whenName = tr;
            best2 = toward;
        }
        return best2;
    }

    private boolean tookOut(BoryaEntity who, BlockPos toward) {
        return Vec3d.ofCenter((Vec3i)toward).distanceTo(who.getPos()) <= 2.5 || PlaysWithCrystals.place3(who, toward) != null;
    }

    private static BlockPos place3(BoryaEntity who, BlockPos toward) {
        Vec3d middle = Vec3d.ofCenter((Vec3i)toward);
        return Spots.near((BlockView)who.getEntityWorld(), Spots.of(who.getEntityWorld()), toward, 1, 2, 2, 2, who.getBlockPos(), who.getHeight(), where -> Vec3d.ofBottomCenter((Vec3i)where).distanceTo(middle) <= 2.2);
    }

    private void cross(BoryaEntity who) {
        this.touches = 0;
        BlockPos other = this.next(who, this.crystal);
        if (other == null) {
            return;
        }
        Gaze.release2(who, Vec3d.ofCenter((Vec3i)this.crystal));
        McFriend.LOGGER.info("Боря: жеода — потрогал {} {} раза, к другому кристаллу {}", new Object[]{this.crystal.toShortString(), 3, other.toShortString()});
        this.crystal = other;
        who.crouch(false);
        this.alongWillReach(who);
    }

    private void alongWillReach(BoryaEntity who) {
        this.steppedTo2 = false;
        if (Vec3d.ofCenter((Vec3i)this.crystal).distanceTo(who.getPos()) <= 2.2) {
            who.stop();
            this.steppedTo2 = true;
            return;
        }
        BlockPos toward = PlaysWithCrystals.place3(who, this.crystal);
        if (toward == null || toward.equals(who.getBlockPos())) {
            who.stop();
            this.steppedTo2 = true;
            return;
        }
        who.hurry(false);
        who.WalkTo(toward);
        this.trip = who.trip();
    }

    private void cannotReach2(BoryaEntity who, double far) {
        this.cannotReach.add(this.crystal);
        BlockPos other = this.next(who, this.crystal);
        McFriend.LOGGER.info("Боря: жеода — до кристалла {} не достать, {} бл; {}", new Object[]{this.crystal.toShortString(), String.format(Locale.ROOT, "%.2f", far), other == null ? "других нет, кончил" : "к другому " + other.toShortString()});
        if (other == null) {
            this.ended = true;
            return;
        }
        Gaze.release2(who, Vec3d.ofCenter((Vec3i)this.crystal));
        this.crystal = other;
        this.touches = 0;
        who.crouch(false);
        this.alongWillReach(who);
    }

    private void ring(BoryaEntity who, BlockPos where, float height) {
        float howAtWalking = 0.5f + who.getEntityWorld().random.nextFloat() * 1.2f;
        who.getEntityWorld().playSound(null, where, SoundEvents.BLOCK_STONE_STEP, SoundCategory.BLOCKS, 1.0f, 1.0f);
        who.getEntityWorld().playSound(null, where, SoundEvents.BLOCK_GLASS_STEP, SoundCategory.BLOCKS, 1.3f, howAtWalking);
        McFriend.LOGGER.info("Боря: жеода — шаг по аметисту и звон в {} ({}), высота {}", new Object[]{where.toShortString(), this.how == Manner.RUN ? "бегает" : "трогает лапой", String.format(Locale.ROOT, "%.2f", Float.valueOf(howAtWalking))});
    }

    @Override
    public void tick(BoryaEntity who) {
        double far;
        if (this.ended || this.you == null) {
            return;
        }
        if (!this.you.isAlive() || (double)who.distanceTo((Entity)this.you) > 8.0) {
            this.ended = true;
            return;
        }
        if (this.how == Manner.RUN) {
            BlockState under = who.getEntityWorld().getBlockState(who.getBlockPos().down());
            if (who.age % 6 == 0 && (false)) {
                this.ring(who, who.getBlockPos().down(), 0.6f + who.getEntityWorld().random.nextFloat() * 1.2f);
            }
            if (who.trip() != this.trip || who.goalsMove() == null) {
                this.far2(who);
            }
            if (who.age - this.with > 160) {
                this.ended = true;
            }
            return;
        }
        if (!who.building22().youByGeode(who) || who.age - this.with > 900 || !Buildings.crystal(who.getEntityWorld().getBlockState(this.crystal))) {
            this.ended = true;
            return;
        }
        Vec3d point = Vec3d.ofCenter((Vec3i)this.crystal);
        Gaze.at((MobEntity)who, point);
        Vec3d look = who.eyes().point();
        if (look == null || look.squaredDistanceTo(point) > 1.0E-4) {
            who.eyes().look2(point, false);
        }
        if ((far = point.distanceTo(who.getPos())) > 2.5) {
            if (!this.steppedTo2 && who.trip() == this.trip && who.goalsMove() != null) {
                return;
            }
            this.steppedTo2 = true;
            if (far > 3.0) {
                this.cannotReach2(who, far);
                return;
            }
        }
        who.crouch(true);
        if (who.age >= this.touchesItIn) {
            this.touchesItIn = who.age + 25 + who.getEntityWorld().random.nextInt(25);
            who.swingHand(Hand.MAIN_HAND);
            this.ring(who, this.crystal, 0.5f + who.getEntityWorld().random.nextFloat() * 1.5f);
            if (who.age - this.phraseIn >= 400 && !who.bubble().say()) {
                who.lookForNowSay(point, this);
                if (Remark.say2(who, Lines.MINE_GEODE_PLAYS, this)) {
                    this.phraseIn = who.age;
                }
            }
            this.touchesIt.put(this.crystal, who.age);
            if (++this.touches >= 3) {
                this.cross(who);
            }
        }
    }

    @Override
    public void end(BoryaEntity who) {
        if (this.trip >= 0 && who.trip() == this.trip) {
            who.stop();
        }
        who.crouch(false);
        if (this.crystal != null) {
            Gaze.release2(who, Vec3d.ofCenter((Vec3i)this.crystal));
        }
        this.trip = -1;
        this.you = null;
    }

    @Override
    public boolean done(BoryaEntity who) {
        return this.ended || this.you == null;
    }

    private static enum Manner {
        RUN,
        PLAYS;

    }
}

