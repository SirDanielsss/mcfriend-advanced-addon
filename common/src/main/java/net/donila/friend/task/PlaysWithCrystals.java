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
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

final class PlaysWithCrystals implements Task {
    static final int RANK = 11;
    static final int RUN_TICK = 160;
    static final int PLAYS_TICK = 900;
    static final int PHRASE_TIME_N_IN = 400;
    private PlaysWithCrystals.Manner how;
    private Player you;
    private int with;
    private boolean ended;
    private int trip = -1;
    private List<BlockPos> whereTo = List.of();
    private int step2;
    private BlockPos crystal;
    static final int TOUCHES_IT_TIME_N = 3;
    private int touches;
    private final Map<BlockPos, Integer> touchesIt = new HashMap<>();
    static final int REMEMBERS_TICK = 1200;
    private int touchesItIn;
    static final double TOOK_OUT = 2.5;
    static final double STEPPED_TO_TOOK_OUT = 3.0;
    static final double WITH_STOCK = 2.2;
    private boolean steppedTo2;
    private final Set<BlockPos> cannotReach = new HashSet<>();
    private int phraseIn;

    @Override
    public String name() {
        return "играет с кристаллами";
    }

    @Override
    public String doing() {
        return this.how == PlaysWithCrystals.Manner.RUN ? "бегает по кристаллам" : "играет с кристаллами";
    }

    @Override
    public int rank() {
        return 11;
    }

    @Override
    public boolean claims(BoryaEntity who) {
        if (who.tasks().current() == this) {
            return !this.ended;
        } else if (Underground.free(who) && !who.bubble().say()) {
            Player you = Underground.you(who);
            return you != null && who.distanceTo(you) <= 8.0 && (who.building22().ring(who) || who.building22().play(who));
        } else {
            return false;
        }
    }

    @Override
    public void begin(BoryaEntity who) {
        this.you = Underground.you(who);
        this.with = who.tickCount;
        this.ended = this.you == null;
        this.trip = -1;
        this.step2 = 0;
        this.crystal = null;
        this.phraseIn = -400;
        if (!this.ended) {
            if (who.building22().ring(who)) {
                this.how = PlaysWithCrystals.Manner.RUN;
                this.ring(who, who.blockPosition().below(), 1.0F);
                boolean willSay = Remark.say2(who, Lines.MINE_GEODE, this, Set.of("зазвенел"), Set.of("зазвенел"));
                who.met().met(Lines.MINE_GEODE);
                List<BlockPos> floor2 = new ArrayList<>();

                for (BlockPos r2 : who.building22().amethyst()) {
                    BlockPos feet = r2.above();
                    if (r2.distSqr(who.blockPosition()) <= 49.0 && Terrain.standable(who.level(), feet, who.getBbHeight())) {
                        floor2.add(feet);
                    }
                }

                Collections.shuffle(floor2, new Random(who.getRandom().nextLong()));
                this.whereTo = floor2.subList(0, Math.min(5, floor2.size()));
                McFriend.LOGGER.info("Боря: жеода — зазвенело под лапой{}, бегаю: {} мест", willSay ? ", сказал" : "", this.whereTo.size());
                this.far2(who);
            } else {
                this.how = PlaysWithCrystals.Manner.PLAYS;
                this.touchesIt.values().removeIf(tr -> who.tickCount - tr > 1200 || tr > who.tickCount);
                this.touches = 0;
                this.cannotReach.clear();
                this.crystal = this.next(who, null);
                this.ended = this.crystal == null;
                if (!this.ended) {
                    this.alongWillReach(who);
                    McFriend.LOGGER.info("Боря: жеода — ты стоишь, играю с кристаллом {}", this.crystal.toShortString());
                }
            }
        }
    }

    private void far2(BoryaEntity who) {
        if (this.step2 >= this.whereTo.size()) {
            this.ended = true;
        } else {
            who.hurry(true);
            who.sendTo(this.whereTo.get(this.step2++));
            this.trip = who.trip();
        }
    }

    private BlockPos next(BoryaEntity who, BlockPos except) {
        BlockPos best2 = null;
        int whenName = Integer.MAX_VALUE;

        for (BlockPos toward : who.building22().crystal2(who)) {
            int tr = this.touchesIt.getOrDefault(toward, Integer.MIN_VALUE);
            if (!toward.equals(except) && !this.cannotReach.contains(toward) && tr < whenName && this.tookOut(who, toward)) {
                whenName = tr;
                best2 = toward;
            }
        }

        return best2;
    }

    private boolean tookOut(BoryaEntity who, BlockPos toward) {
        return Vec3.atCenterOf(toward).distanceTo(who.position()) <= 2.5 || place3(who, toward) != null;
    }

    private static BlockPos place3(BoryaEntity who, BlockPos toward) {
        Vec3 middle = Vec3.atCenterOf(toward);
        return Spots.near(
            who.level(),
            Spots.of(who.level()),
            toward,
            1,
            2,
            2,
            2,
            who.blockPosition(),
            who.getBbHeight(),
            where -> Vec3.atBottomCenterOf(where).distanceTo(middle) <= 2.2
        );
    }

    private void cross(BoryaEntity who) {
        this.touches = 0;
        BlockPos other = this.next(who, this.crystal);
        if (other != null) {
            Gaze.release2(who, Vec3.atCenterOf(this.crystal));
            McFriend.LOGGER
                .info("Боря: жеода — потрогал {} {} раза, к другому кристаллу {}", new Object[]{this.crystal.toShortString(), 3, other.toShortString()});
            this.crystal = other;
            who.crouch(false);
            this.alongWillReach(who);
        }
    }

    private void alongWillReach(BoryaEntity who) {
        this.steppedTo2 = false;
        if (Vec3.atCenterOf(this.crystal).distanceTo(who.position()) <= 2.2) {
            who.stop();
            this.steppedTo2 = true;
        } else {
            BlockPos toward = place3(who, this.crystal);
            if (toward != null && !toward.equals(who.blockPosition())) {
                who.hurry(false);
                who.sendTo(toward);
                this.trip = who.trip();
            } else {
                who.stop();
                this.steppedTo2 = true;
            }
        }
    }

    private void cannotReach2(BoryaEntity who, double far) {
        this.cannotReach.add(this.crystal);
        BlockPos other = this.next(who, this.crystal);
        McFriend.LOGGER
            .info(
                "Боря: жеода — до кристалла {} не достать, {} бл; {}",
                new Object[]{
                    this.crystal.toShortString(),
                    String.format(Locale.ROOT, "%.2f", far),
                    other == null ? "других нет, кончил" : "к другому " + other.toShortString()
                }
            );
        if (other == null) {
            this.ended = true;
        } else {
            Gaze.release2(who, Vec3.atCenterOf(this.crystal));
            this.crystal = other;
            this.touches = 0;
            who.crouch(false);
            this.alongWillReach(who);
        }
    }

    private void ring(BoryaEntity who, BlockPos where, float height) {
        float howAtWalking = 0.5F + who.getRandom().nextFloat() * 1.2F;
        who.level().playSound(null, where, SoundEvents.AMETHYST_BLOCK_STEP, SoundSource.BLOCKS, 1.0F, 1.0F);
        who.level().playSound(null, where, SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.BLOCKS, 1.3F, howAtWalking);
        McFriend.LOGGER
            .info(
                "Боря: жеода — шаг по аметисту и звон в {} ({}), высота {}",
                new Object[]{
                    where.toShortString(),
                    this.how == PlaysWithCrystals.Manner.RUN ? "бегает" : "трогает лапой",
                    String.format(Locale.ROOT, "%.2f", howAtWalking)
                }
            );
    }

    @Override
    public void tick(BoryaEntity who) {
        if (!this.ended && this.you != null) {
            if (!this.you.isAlive() || who.distanceTo(this.you) > 8.0) {
                this.ended = true;
            } else if (this.how == PlaysWithCrystals.Manner.RUN) {
                BlockState under = who.level().getBlockState(who.blockPosition().below());
                if (who.tickCount % 6 == 0 && (under.is(Blocks.AMETHYST_BLOCK) || under.is(Blocks.BUDDING_AMETHYST))) {
                    this.ring(who, who.blockPosition().below(), 0.6F + who.getRandom().nextFloat() * 1.2F);
                }

                if (who.trip() != this.trip || who.goalsMove() == null) {
                    this.far2(who);
                }

                if (who.tickCount - this.with > 160) {
                    this.ended = true;
                }
            } else if (who.building22().youByGeode(who) && who.tickCount - this.with <= 900 && Buildings.crystal(who.level().getBlockState(this.crystal))) {
                Vec3 point = Vec3.atCenterOf(this.crystal);
                Gaze.at(who, point);
                Vec3 look = who.eyes().point();
                if (look == null || look.distanceToSqr(point) > 1.0E-4) {
                    who.eyes().look2(point, false);
                }

                double far = point.distanceTo(who.position());
                if (far > 2.5) {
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
                if (who.tickCount >= this.touchesItIn) {
                    this.touchesItIn = who.tickCount + 25 + who.getRandom().nextInt(25);
                    who.swing(InteractionHand.MAIN_HAND);
                    this.ring(who, this.crystal, 0.5F + who.getRandom().nextFloat() * 1.5F);
                    if (who.tickCount - this.phraseIn >= 400 && !who.bubble().say()) {
                        who.lookForNowSay(point, this);
                        if (Remark.say2(who, Lines.MINE_GEODE_PLAYS, this)) {
                            this.phraseIn = who.tickCount;
                        }
                    }

                    this.touchesIt.put(this.crystal, who.tickCount);
                    if (++this.touches >= 3) {
                        this.cross(who);
                    }
                }
            } else {
                this.ended = true;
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
            Gaze.release2(who, Vec3.atCenterOf(this.crystal));
        }

        this.trip = -1;
        this.you = null;
    }

    @Override
    public boolean done(BoryaEntity who) {
        return this.ended || this.you == null;
    }

    private enum Manner {
        RUN,
        PLAYS;
    }
}
