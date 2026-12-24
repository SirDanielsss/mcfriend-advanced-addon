/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.task;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.talk.Lines;
import net.donila.friend.task.Gaze;
import net.donila.friend.task.Spots;
import net.donila.friend.task.Task;
import net.donila.friend.task.Underground;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.entity.Entity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.state.property.Property;
import net.minecraft.util.Identifier;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.Vec3i;
import net.minecraft.world.BlockView;
import net.minecraft.world.RaycastContext;
import net.minecraft.world.World;

public final class LooksOver
implements Task {
    static final int RANK = 11;
    static final int FIRST_NOT_FEW = 40;
    static final int LONG = 240;
    static final double ALONG_WILL_REACH = 2.5;
    static final double YOU_I_WILL_GO = 0.6;
    static final int LOOKED_AROUND = 30;
    private Underground.Meeting met;
    private PlayerEntity you;
    private Vec3d youWhere;
    private int with;
    private boolean willSay;
    private boolean finishedSaying;
    private boolean sounded;
    private boolean ended;
    private int trip = -1;
    private Vec3d look3;
    private int lookedAroundIn;
    private List<Vec3d> goals = List.of();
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
            default -> throw new IllegalStateException(null, null);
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
        PlayerEntity you = Underground.you(who);
        return who.underGround().met() != null && Underground.free(who) && you != null && (double)who.distanceTo((Entity)you) <= 8.0 && !who.bubble().say();
    }

    @Override
    public void begin(BoryaEntity who) {
        Lines.Phrase phrase;
        this.met = who.underGround().takeMet();
        this.you = Underground.you(who);
        this.with = who.age;
        this.willSay = false;
        this.finishedSaying = false;
        this.sounded = false;
        this.trip = -1;
        this.look3 = null;
        this.lookedAroundIn = 0;
        this.goals = List.of();
        this.goals2 = 0;
        boolean bl = this.ended = this.met == null || this.you == null;
        if (this.ended) {
            return;
        }
        this.youWhere = this.you.getPos();
        this.crouch = -1;
        if (this.met.how() != Underground.Manner.STANDS && this.met.mob() == null) {
            who.stop();
        }
        if ((phrase = this.phrase(who)) == null || phrase.empty()) {
            this.counted(who);
            this.ended = true;
            return;
        }
        if (this.met.how() == Underground.Manner.RECALL) {
            who.said().willSay(Lines.MINE_RECALL, who.getEntityWorld().getTime());
            who.met().met(Lines.MINE_RECALL);
        } else {
            who.said().willSay(this.met.kind(), who.getEntityWorld().getTime());
        }
        if (this.met.how() == Underground.Manner.STANDS) {
            who.met().met(this.met.kind());
        }
        if (this.met.mob() != null) {
            who.lookForNowSay(new Vec3d(this.met.mob().getX(), this.met.mob().getEyeY(), this.met.mob().getZ()), this);
        } else if (this.met.how() == Underground.Manner.FIRST) {
            World world;
            this.goals = LooksOver.goalsInCave(who, this.met.kind());
            if (phrase.onPrepRails() && (world = who.getEntityWorld()) instanceof ServerWorld) {
                ServerWorld world3 = (ServerWorld)world;
                List<Vec3d> rails = who.building22().rails(world3, who);
                if (!rails.isEmpty()) {
                    this.goals = rails;
                }
            }
            McFriend.LOGGER.info("Боря: под землёй — {} впервые, гляжу: {}", this.met.kind().getPath(), this.goals.isEmpty() ? "не на что, оглядываюсь" : this.goals.size() + ", ближний " + new BlockPos((this.goals.get(0))).toShortString());
            if (!this.goals.isEmpty()) {
                this.look3 = this.goals.get(0);
                this.goals2 = 1;
                this.lookedAroundIn = who.age + 30;
                who.eyes().lookOver(this.look3, 2);
            }
        }
        who.bubble().sayWithFaceSkin(phrase, this, this.met.kind().getPath());
        this.willSay = true;
        who.building22().began(who, this.met);
        McFriend.LOGGER.info("Боря: под землёй {} — {}: «{}»", new Object[]{this.doing(), this.met.kind().getPath(), phrase.text()});
    }

    private Lines.Phrase phrase(BoryaEntity who) {
        return switch (this.met.how()) {
            default -> throw new IllegalStateException(null, null);
            case FIRST, STANDS -> {
                if (this.met.mob() != null && this.met.kind().equals(Lines.name(this.met.mob()))) {
                    yield Lines.aboutIt(this.met.mob(), who.met(), who.getEntityWorld().random);
                }
                yield Lines.aboutIt(this.met.kind(), (Entity)who, who.met(), who.getEntityWorld().random, this.met.exists(), this.met.need());
            }
            case RECALL -> Lines.aboutIt(Lines.MINE_RECALL, (Entity)who, who.met(), who.getEntityWorld().random, java.util.Set.of(this.met.mark()), java.util.Set.of(this.met.mark()));
        };
    }

    private void counted(BoryaEntity who) {
        Identifier kind = this.met.kind();
        if (this.met.how() != Underground.Manner.STANDS && !who.building22().counted(who, kind)) {
            who.met().met(kind);
        }
        who.underGround().tookPlace(kind);
    }

    @Override
    public void tick(BoryaEntity who) {
        boolean youIWillGo;
        if (this.ended || this.you == null) {
            return;
        }
        if (this.you.getEntityWorld() != who.getEntityWorld()) {
            McFriend.LOGGER.info("Боря: под землёй — ты в другом мире, разглядывать бросаю");
            this.ended = true;
            return;
        }
        Entity mob = this.met.mob();
        boolean bl = youIWillGo = this.you.getPos().distanceTo(this.youWhere) > 0.6;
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
        if ((double)who.distanceTo((Entity)this.you) > 8.0 && (!this.sounded || this.finishedSaying)) {
            McFriend.LOGGER.info("Боря: под землёй — ты в {} бл, бросаю разглядывать, иду к тебе", String.format(Locale.ROOT, "%.0f", Float.valueOf(who.distanceTo((Entity)this.you))));
            this.ended = true;
            return;
        }
        switch (this.met.how()) {
            case FIRST: {
                boolean lookedEnough;
                if (mob != null && mob.isAlive()) {
                    Gaze.at((MobEntity)who, new Vec3d(mob.getX(), mob.getEyeY(), mob.getZ()));
                    if (this.alongWillReach(who, mob) && this.crouch < 0) {
                        this.crouch = who.age;
                    }
                } else {
                    this.lookedAround(who);
                }
                lookedEnough = mob == null ? who.age - this.with >= 40 : (this.crouch >= 0 && who.age - this.crouch >= 60);
                if (!this.finishedSaying || !lookedEnough) break;
                this.ended = true;
                break;
            }
            case STANDS: {
                if (youIWillGo || mob == null || !mob.isAlive()) {
                    this.ended = true;
                    return;
                }
                Gaze.at((MobEntity)who, new Vec3d(mob.getX(), mob.getEyeY(), mob.getZ()));
                this.alongWillReach(who, mob);
                break;
            }
            case RECALL: {
                if (!this.finishedSaying) break;
                this.ended = true;
            }
        }
    }

    private boolean alongWillReach(BoryaEntity who, Entity mob) {
        if ((double)who.distanceTo(mob) > 2.5) {
            if (this.trip < 0 || who.trip() != this.trip) {
                BlockPos toward = Spots.near((BlockView)who.getEntityWorld(), Spots.of(who.getEntityWorld()), mob.getBlockPos(), 1, 2, 3, 2, who.getBlockPos(), who.getHeight());
                if (toward == null) {
                    who.crouch(true);
                    return true;
                }
                who.crouch(false);
                who.WalkTo(toward);
                this.trip = who.trip();
            }
            return false;
        }
        who.stop();
        who.crouch(true);
        return true;
    }

    private void lookedAround(BoryaEntity who) {
        if (who.age >= this.lookedAroundIn) {
            this.lookedAroundIn = who.age + 30;
            if (!this.goals.isEmpty()) {
                this.look3 = this.goals.get(this.goals2 % this.goals.size());
                ++this.goals2;
            } else {
                float turns = who.getYaw(0.0f) + (who.getEntityWorld().random.nextFloat() - 0.5f) * 200.0f;
                double up = (double)who.getEntityWorld().random.nextFloat() * 0.8;
                Vec3d whereTo = Vec3d.fromPolar((float)0.0f, (float)turns).add(0.0, up, 0.0).normalize().multiply(6.0);
                this.look3 = new Vec3d(who.getX(), who.getEyeY(), who.getZ()).add(whereTo);
            }
        }
        if (this.look3 == null) {
            return;
        }
        if (!this.goals.isEmpty()) {
            who.eyes().lookOver(this.look3, 2);
        } else {
            Gaze.at((MobEntity)who, this.look3);
        }
    }

    public static List<Vec3d> goalsInCave(BoryaEntity who, Identifier kind) {
        boolean karst = Lines.MINE_KARST.equals(kind);
        if (!karst && !Lines.MINE_LUSH.equals(kind)) {
            List<Vec3d> list;
            World world = who.getEntityWorld();
            if (world instanceof ServerWorld) {
                ServerWorld world3 = (ServerWorld)world;
                list = who.building22().goals(world3, who, kind);
            } else {
                list = List.of();
            }
            return list;
        }
        World world3 = who.getEntityWorld();
        Vec3d eye2 = new Vec3d(who.getX(), who.getEyeY(), who.getZ());
        BlockPos ts = new BlockPos(eye2);
        ArrayList<BlockPos> found = new ArrayList<BlockPos>();
        BlockPos.Mutable toward = new BlockPos.Mutable();
        for (int dx = -10; dx <= 10; ++dx) {
            for (int dy = -10; dy <= 10; ++dy) {
                for (int dz = -10; dz <= 10; ++dz) {
                    if (dx * dx + dy * dy + dz * dz > 100) continue;
                    toward.set(ts.getX() + dx, ts.getY() + dy, ts.getZ() + dz);
                    BlockState what = world3.getBlockState((BlockPos)toward);
                    if (!(karst ? LooksOver.stalactite(what) : LooksOver.color(what)) || !LooksOver.saw22(world3, (Entity)who, eye2, (BlockPos)toward)) continue;
                    found.add(toward.toImmutable());
                }
            }
        }
        found.sort(Comparator.comparingDouble(r2 -> Vec3d.ofCenter((Vec3i)r2).squaredDistanceTo(eye2)));
        ArrayList<Vec3d> point2 = new ArrayList<Vec3d>();
        for (BlockPos r22 : found.subList(0, Math.min(4, found.size()))) {
            point2.add(Vec3d.ofCenter((Vec3i)r22).add(0.0, karst ? -0.3 : 0.0, 0.0));
        }
        return List.copyOf(point2);
    }

    public static boolean stalactite(BlockState what) {
        // 1.16.5: капельника нет — вырезано.
        return false;
    }

    public static boolean color(BlockState what) {
        // 1.16.5: пещерных лоз/спороцветов/азалий нет — вырезано.
        return false;
    }

    static boolean saw22(World world3, Entity who, Vec3d eye2, BlockPos toward) {
        BlockHitResult hit = world3.raycast(new RaycastContext(eye2, Vec3d.ofCenter((Vec3i)toward), RaycastContext.ShapeType.OUTLINE, RaycastContext.FluidHandling.NONE, who));
        return hit.getType() == HitResult.Type.MISS || hit.getBlockPos().equals(toward);
    }

    @Override
    public boolean done(BoryaEntity who) {
        return this.ended || this.you == null || !this.you.isAlive() || who.age - this.with > 240;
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
            Gaze.release2(who, new Vec3d(this.met.mob().getX(), this.met.mob().getEyeY(), this.met.mob().getZ()));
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

