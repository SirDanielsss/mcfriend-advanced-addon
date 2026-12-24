package net.donila.friend.task;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.talk.Lines;
import net.minecraft.core.BlockPos;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Position;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.ClipContext.Block;
import net.minecraft.world.level.ClipContext.Fluid;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CaveVines;
import net.minecraft.world.level.block.PointedDripstoneBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DripstoneThickness;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult.Type;
import net.minecraft.world.phys.Vec3;

public final class LooksOver implements Task {
    static final int RANK = 11;
    static final int FIRST_NOT_FEW = 40;
    static final int LONG = 240;
    static final double ALONG_WILL_REACH = 2.5;
    static final double YOU_I_WILL_GO = 0.6;
    static final int LOOKED_AROUND = 30;
    private Underground.Meeting met;
    private Player you;
    private Vec3 youWhere;
    private int with;
    private boolean willSay;
    private boolean finishedSaying;
    private boolean sounded;
    private boolean ended;
    private int trip = -1;
    private Vec3 look3;
    private int lookedAroundIn;
    private List<Vec3> goals = List.of();
    private int goals2;
    static final int GOALS_FAR = 10;
    static final int GOALS = 4;
    static final double YOU_NEAREST = 8.0;
    static final int FIRST_SID = 60;
    private int crouch = -1;

    @Override
    public String name() {
        return "разглядывает";
    }

    @Override
    public String doing() {
        if (this.met == null) {
            return "";
        }

        return switch (this.met.how()) {
            case FIRST -> "видит впервые";
            case STANDS -> "разглядывает";
            case RECALL -> "вспоминает";
        };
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

        Player you = Underground.you(who);
        return who.underGround().met() != null && Underground.free(who) && you != null && who.distanceTo(you) <= 8.0 && !who.bubble().say();
    }

    @Override
    public void begin(BoryaEntity who) {
        this.met = who.underGround().takeMet();
        this.you = Underground.you(who);
        this.with = who.tickCount;
        this.willSay = false;
        this.finishedSaying = false;
        this.sounded = false;
        this.trip = -1;
        this.look3 = null;
        this.lookedAroundIn = 0;
        this.goals = List.of();
        this.goals2 = 0;
        this.ended = this.met == null || this.you == null;
        if (!this.ended) {
            this.youWhere = this.you.position();
            this.crouch = -1;
            if (this.met.how() != Underground.Manner.STANDS && this.met.mob() == null) {
                who.stop();
            }

            Lines.Phrase phrase = this.phrase(who);
            if (phrase != null && !phrase.empty()) {
                if (this.met.how() == Underground.Manner.RECALL) {
                    who.said().willSay(Lines.MINE_RECALL, who.level().getGameTime());
                    who.met().met(Lines.MINE_RECALL);
                } else {
                    who.said().willSay(this.met.kind(), who.level().getGameTime());
                }

                if (this.met.how() == Underground.Manner.STANDS) {
                    who.met().met(this.met.kind());
                }

                if (this.met.mob() != null) {
                    who.lookForNowSay(this.met.mob().getEyePosition(), this);
                } else if (this.met.how() == Underground.Manner.FIRST) {
                    this.goals = goalsInCave(who, this.met.kind());
                    if (phrase.onPrepRails() && who.level() instanceof ServerLevel world3) {
                        List<Vec3> rails = who.building22().rails(world3, who);
                        if (!rails.isEmpty()) {
                            this.goals = rails;
                        }
                    }

                    McFriend.LOGGER
                        .info(
                            "Боря: под землёй — {} впервые, гляжу: {}",
                            this.met.kind().getPath(),
                            this.goals.isEmpty()
                                ? "не на что, оглядываюсь"
                                : this.goals.size() + ", ближний " + BlockPos.containing((Position)this.goals.get(0)).toShortString()
                        );
                    if (!this.goals.isEmpty()) {
                        this.look3 = this.goals.get(0);
                        this.goals2 = 1;
                        this.lookedAroundIn = who.tickCount + 30;
                        who.eyes().lookOver(this.look3, 2);
                    }
                }

                who.bubble().sayWithFaceSkin(phrase, this, this.met.kind().getPath());
                this.willSay = true;
                who.building22().began(who, this.met);
                McFriend.LOGGER.info("Боря: под землёй {} — {}: «{}»", new Object[]{this.doing(), this.met.kind().getPath(), phrase.text()});
            } else {
                this.counted(who);
                this.ended = true;
            }
        }
    }

    private Lines.Phrase phrase(BoryaEntity who) {
        return switch (this.met.how()) {
            case FIRST, STANDS -> this.met.mob() != null && this.met.kind().equals(Lines.name(this.met.mob()))
                ? Lines.aboutIt(this.met.mob(), who.met(), who.getRandom())
                : Lines.aboutIt(this.met.kind(), who, who.met(), who.getRandom(), this.met.exists(), this.met.need());
            case RECALL -> Lines.aboutIt(Lines.MINE_RECALL, who, who.met(), who.getRandom(), Set.of(this.met.mark()), Set.of(this.met.mark()));
        };
    }

    private void counted(BoryaEntity who) {
        ResourceLocation kind = this.met.kind();
        if (this.met.how() != Underground.Manner.STANDS && !who.building22().counted(who, kind)) {
            who.met().met(kind);
        }

        who.underGround().tookPlace(kind);
    }

    @Override
    public void tick(BoryaEntity who) {
        if (!this.ended && this.you != null) {
            if (this.you.level() != who.level()) {
                McFriend.LOGGER.info("Боря: под землёй — ты в другом мире, разглядывать бросаю");
                this.ended = true;
            } else {
                Entity mob = this.met.mob();
                boolean youIWillGo = this.you.position().distanceTo(this.youWhere) > 0.6;
                if (who.bubble().whose() == this) {
                    this.sounded = true;
                }

                if (this.willSay && !this.finishedSaying && !who.bubble().my(this)) {
                    if (!this.sounded) {
                        McFriend.LOGGER.info("Боря: под землёй — фразу ({}) не сказал, встреча не считается", this.met.kind().getPath());
                        this.ended = true;
                        return;
                    }

                    this.finishedSaying = true;
                    if (this.met.how() != Underground.Manner.STANDS) {
                        this.counted(who);
                    }
                }

                if (!(who.distanceTo(this.you) > 8.0) || this.sounded && !this.finishedSaying) {
                    switch (this.met.how()) {
                        case FIRST:
                            if (mob != null && mob.isAlive()) {
                                Gaze.at(who, mob.getEyePosition());
                                if (this.alongWillReach(who, mob) && this.crouch < 0) {
                                    this.crouch = who.tickCount;
                                }
                            } else {
                                this.lookedAround(who);
                            }

                            boolean lookedEnough = mob == null ? who.tickCount - this.with >= 40 : this.crouch >= 0 && who.tickCount - this.crouch >= 60;
                            if (this.finishedSaying && lookedEnough) {
                                this.ended = true;
                            }
                            break;
                        case STANDS:
                            if (youIWillGo || mob == null || !mob.isAlive()) {
                                this.ended = true;
                                return;
                            }

                            Gaze.at(who, mob.getEyePosition());
                            this.alongWillReach(who, mob);
                            break;
                        case RECALL:
                            if (this.finishedSaying) {
                                this.ended = true;
                            }
                    }
                } else {
                    McFriend.LOGGER
                        .info("Боря: под землёй — ты в {} бл, бросаю разглядывать, иду к тебе", String.format(Locale.ROOT, "%.0f", who.distanceTo(this.you)));
                    this.ended = true;
                }
            }
        }
    }

    private boolean alongWillReach(BoryaEntity who, Entity mob) {
        if (!(who.distanceTo(mob) > 2.5)) {
            who.stop();
            who.crouch(true);
            return true;
        }

        if (this.trip < 0 || who.trip() != this.trip) {
            BlockPos toward = Spots.near(who.level(), Spots.of(who.level()), mob.blockPosition(), 1, 2, 3, 2, who.blockPosition(), who.getBbHeight());
            if (toward == null) {
                who.crouch(true);
                return true;
            }

            who.crouch(false);
            who.sendTo(toward);
            this.trip = who.trip();
        }

        return false;
    }

    private void lookedAround(BoryaEntity who) {
        if (who.tickCount >= this.lookedAroundIn) {
            this.lookedAroundIn = who.tickCount + 30;
            if (!this.goals.isEmpty()) {
                this.look3 = this.goals.get(this.goals2 % this.goals.size());
                this.goals2++;
            } else {
                float turns = who.getYRot() + (who.getRandom().nextFloat() - 0.5F) * 200.0F;
                double up = who.getRandom().nextFloat() * 0.8;
                Vec3 whereTo = Vec3.directionFromRotation(0.0F, turns).add(0.0, up, 0.0).normalize().scale(6.0);
                this.look3 = who.getEyePosition().add(whereTo);
            }
        }

        if (this.look3 != null) {
            if (!this.goals.isEmpty()) {
                who.eyes().lookOver(this.look3, 2);
            } else {
                Gaze.at(who, this.look3);
            }
        }
    }

    public static List<Vec3> goalsInCave(BoryaEntity who, ResourceLocation kind) {
        boolean karst = Lines.MINE_KARST.equals(kind);
        if (!karst && !Lines.MINE_LUSH.equals(kind)) {
            return who.level() instanceof ServerLevel world3 ? who.building22().goals(world3, who, kind) : List.of();
        }

        Level world3 = who.level();
        Vec3 eye2 = who.getEyePosition();
        BlockPos ts = BlockPos.containing(eye2);
        List<BlockPos> found = new ArrayList<>();
        MutableBlockPos toward = new MutableBlockPos();

        for (int dx = -10; dx <= 10; dx++) {
            for (int dy = -10; dy <= 10; dy++) {
                for (int dz = -10; dz <= 10; dz++) {
                    if (dx * dx + dy * dy + dz * dz <= 100) {
                        toward.set(ts.getX() + dx, ts.getY() + dy, ts.getZ() + dz);
                        BlockState what = world3.getBlockState(toward);
                        if ((karst ? stalactite(what) : color(what)) && saw22(world3, who, eye2, toward)) {
                            found.add(toward.immutable());
                        }
                    }
                }
            }
        }

        found.sort(Comparator.comparingDouble(resultValue -> Vec3.atCenterOf(resultValue).distanceToSqr(eye2)));
        List<Vec3> point2 = new ArrayList<>();

        for (BlockPos r2 : found.subList(0, Math.min(4, found.size()))) {
            point2.add(Vec3.atCenterOf(r2).add(0.0, karst ? -0.3 : 0.0, 0.0));
        }

        return List.copyOf(point2);
    }

    public static boolean stalactite(BlockState what) {
        return what.is(Blocks.POINTED_DRIPSTONE)
            && what.getValue(PointedDripstoneBlock.TIP_DIRECTION) == Direction.DOWN
            && what.getValue(PointedDripstoneBlock.THICKNESS) == DripstoneThickness.TIP;
    }

    public static boolean color(BlockState what) {
        return (what.is(Blocks.CAVE_VINES) || what.is(Blocks.CAVE_VINES_PLANT)) && (Boolean)what.getValue(CaveVines.BERRIES)
            || what.is(Blocks.SPORE_BLOSSOM)
            || what.is(Blocks.FLOWERING_AZALEA)
            || what.is(Blocks.AZALEA);
    }

    static boolean saw22(Level world3, Entity who, Vec3 eye2, BlockPos toward) {
        BlockHitResult hit = world3.clip(new ClipContext(eye2, Vec3.atCenterOf(toward), Block.OUTLINE, Fluid.NONE, who));
        return hit.getType() == Type.MISS || hit.getBlockPos().equals(toward);
    }

    @Override
    public boolean done(BoryaEntity who) {
        return this.ended || this.you == null || !this.you.isAlive() || who.tickCount - this.with > 240;
    }

    @Override
    public void end(BoryaEntity who) {
        if (this.met != null && this.willSay && !this.finishedSaying && !this.sounded) {
            who.bubble().breakOff(this);
        } else if (this.met != null && this.met.how() == Underground.Manner.FIRST && this.willSay && !this.finishedSaying) {
            who.underGround().interrupted(this.met.kind(), this.met.mark());
        }

        if (this.trip >= 0 && who.trip() == this.trip) {
            who.stop();
        }

        who.crouch(false);
        if (this.met != null && this.met.mob() != null) {
            Gaze.release2(who, this.met.mob().getEyePosition());
        }

        if (this.look3 != null) {
            Gaze.release2(who, this.look3);
        }

        this.met = null;
        this.you = null;
        this.look3 = null;
        this.trip = -1;
    }
}
