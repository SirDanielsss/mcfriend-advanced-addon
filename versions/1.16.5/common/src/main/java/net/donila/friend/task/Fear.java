/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.task;

import java.util.List;
import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.move.Terrain;
import net.donila.friend.talk.Lines;
import net.donila.friend.talk.Sounds;
import net.donila.friend.task.Afar;
import net.donila.friend.task.HomeIdle;
import net.donila.friend.task.NothingToDo;
import net.donila.friend.task.Spots;
import net.donila.friend.task.Task;
import net.donila.friend.task.Tell;
import net.donila.friend.task.Threat;
import net.donila.friend.task.Wood;
import net.minecraft.block.BlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.predicate.entity.EntityPredicates;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.Vec3i;
import java.util.Random;
import net.minecraft.world.BlockView;

public final class Fear
implements Task {
    static final int RANK = 3;
    static final double NEAREST = 3.0;
    static final long FRIGHT_NOT_OFTEN = 600L;
    static final double FLEW_OFF = 6.0;
    private Entity frightWhomGen;
    private long frightIn = -1000L;
    static final double RUN_OFF_FROM = 6.0;
    static final double RUN_TO = 9.0;
    static final double ALONG_FAR = 6.0;
    static final int ATTEMPTS = 24;
    static final int RUN_TICK = 200;
    static final int LOOK_OFF_FROM = 100;
    static final int LOOK_TO = 200;
    static final double BACKS_AWAY_TO = 5.0;
    static final int BACKS_AWAY_TICK = 100;
    static final double FAR = 24.0;
    private Phase phase = Phase.DONE;
    private Entity fearN;
    private int left;
    private int trip = -1;
    private int pastTense;
    static final double FACE_SKIN_MOVE = 0.35;
    static final float BACKS_AWAY_MOVE = 0.3f;
    private static final double BACK_IN_JUMP = 0.1;

    @Override
    public String name() {
        return "страх";
    }

    @Override
    public int rank() {
        return 3;
    }

    @Override
    public String doing() {
        return this.phase.label;
    }

    @Override
    public boolean claims(BoryaEntity who) {
        Task now2;
        if (this.frightWhomGen != null && (!this.frightWhomGen.isAlive() || (double)this.frightWhomGen.distanceTo((Entity)who) > 6.0)) {
            this.frightWhomGen = null;
        }
        if (!((now2 = who.tasks().current()) == null || now2 instanceof NothingToDo || now2 instanceof Afar || now2 instanceof Tell || now2 instanceof Wood || now2 instanceof HomeIdle)) {
            return false;
        }
        return Fear.fearN(who, 3.0) != null;
    }

    @Override
    public void begin(BoryaEntity who) {
        this.fearN = Fear.fearN(who, 3.0);
        this.trip = -1;
        if (this.fearN == null) {
            this.phase = Phase.DONE;
            return;
        }
        this.fright(who);
    }

    @Override
    public void tick(BoryaEntity who) {
        if (this.phase == Phase.DONE) {
            return;
        }
        Entity he = this.fearN;
        if (he == null || !he.isAlive() || he.removed || (double)he.distanceTo((Entity)who) > 24.0 || Threat.threat(he)) {
            this.ended(who);
            return;
        }
        ++this.pastTense;
        switch (this.phase.ordinal()) {
            case 0: {
                boolean steppedTo2;
                boolean bl = steppedTo2 = !this.go2(who);
                if (!steppedTo2 && this.pastTense <= 200) break;
                if (!steppedTo2) {
                    who.stop();
                }
                who.runsAway(false);
                this.look2(who);
                break;
            }
            case 1: {
                if (!((double)he.distanceTo((Entity)who) >= 5.0) && this.pastTense <= 100 && Fear.stepBack(who, he)) break;
                who.sneaks(false);
                this.look2(who);
                break;
            }
            case 2: {
                who.eyes().look2(he);
                Entity nearby = Fear.fearN(who, 3.0);
                if (nearby != null) {
                    this.fearN = nearby;
                    this.fright(who);
                    return;
                }
                if (--this.left > 0) break;
                this.ended(who);
                break;
            }
        }
    }

    @Override
    public void end(BoryaEntity who) {
        if (this.go2(who)) {
            who.stop();
        }
        who.hurry(false);
        who.runsAway(false);
        who.withoutShovel(false);
        who.sneaks(false);
        who.eyes().release2();
        this.phase = Phase.DONE;
        this.fearN = null;
        this.trip = -1;
    }

    @Override
    public boolean done(BoryaEntity who) {
        return this.phase == Phase.DONE;
    }

    private void fright(BoryaEntity who) {
        boolean thatOneSameFright;
        Entity he = this.fearN;
        Identifier kind = Lines.name(he);
        long now2 = who.getEntityWorld().getTime();
        boolean bl = thatOneSameFright = he == this.frightWhomGen && now2 - this.frightIn < 600L;
        if (!thatOneSameFright) {
            this.frightWhomGen = he;
            this.frightIn = now2;
        }
        Lines.Phrase phrase = null;
        if (!thatOneSameFright && !who.silentWithoutYouDat() && who.said().may(kind, now2)) {
            phrase = Lines.aboutIt(he, who.met(), who.getEntityWorld().random);
        }
        if (phrase != null && !phrase.empty()) {
            who.said().willSay(kind, now2);
            who.met().met(kind);
            who.bubble().say2(phrase, this);
            who.eyes().antic(phrase.gazeBegan(), phrase.runThrough(0));
            McFriend.LOGGER.info("Боря: испугался {} — «{}»", kind, phrase.text());
        } else if (!thatOneSameFright) {
            Sounds.ow((Entity)who);
            who.eyes().antic(5, 1.5f);
            McFriend.LOGGER.info("Боря: испугался {} — молча, кричал меньше минуты назад", kind);
        }
        this.pastTense = 0;
        if (phrase != null && phrase.backsAway()) {
            this.phase = Phase.BACK;
            who.stop();
            who.sneaks(true);
            who.eyes().look2(he);
            return;
        }
        BlockPos whereTo = this.whereTo(who, he);
        if (whereTo == null) {
            McFriend.LOGGER.info("Боря: бежать от {} некуда — смотрю отсюда", kind);
            this.look2(who);
            return;
        }
        this.phase = Phase.RUN;
        who.withoutShovel(true);
        who.runsAway(true);
        who.eyes().release2();
        who.WalkTo(whereTo);
        this.trip = who.trip();
    }

    private void look2(BoryaEntity who) {
        this.phase = Phase.WATCH;
        this.left = 100 + who.getEntityWorld().random.nextInt(101);
        this.trip = -1;
        who.withoutShovel(false);
        who.runsAway(false);
        if (this.fearN != null) {
            who.eyes().look2(this.fearN);
        }
    }

    private void ended(BoryaEntity who) {
        if (this.go2(who)) {
            who.stop();
        }
        who.hurry(false);
        who.runsAway(false);
        who.withoutShovel(false);
        who.sneaks(false);
        who.eyes().release2();
        this.phase = Phase.DONE;
        this.fearN = null;
    }

    private boolean go2(BoryaEntity who) {
        return this.trip >= 0 && who.trip() == this.trip;
    }

    private BlockPos whereTo(BoryaEntity who, Entity he) {
        BlockPos nearbyWithYou = this.whereTo(who, he, true);
        return nearbyWithYou != null ? nearbyWithYou : this.whereTo(who, he, false);
    }

    private BlockPos whereTo(BoryaEntity who, Entity he, boolean LEASH) {
        double awayZ;
        Random lot = who.getEntityWorld().random;
        Spots.Columns columns = Spots.of(who.getEntityWorld());
        PlayerEntity player = Fear.player(who);
        double awayX = who.getX() - he.getX();
        double away = Math.hypot(awayX, awayZ = who.getZ() - he.getZ()) < 0.01 ? lot.nextDouble() * Math.PI * 2.0 : Math.atan2(awayZ, awayX);
        for (int attempt = 0; attempt < 24; ++attempt) {
            BlockPos cell;
            int z;
            double corner2 = away + (lot.nextDouble() - 0.5) * Math.PI;
            double far = 6.0 + lot.nextDouble() * 3.0;
            int x = MathHelper.floor((double)(who.getX() + Math.cos(corner2) * far));
            if (!columns.loaded(x, z = MathHelper.floor((double)(who.getZ() + Math.sin(corner2) * far))) || LEASH && player != null && Math.hypot((double)x + 0.5 - player.getX(), (double)z + 0.5 - player.getZ()) > 24.0 || (cell = Spots.ground((BlockView)who.getEntityWorld(), x, z, who.getBlockPos().getY(), 3, 3, who.getHeight())) == null || Vec3d.ofBottomCenter((Vec3i)cell).distanceTo(he.getPos()) < 6.0) continue;
            return cell;
        }
        return null;
    }

    private static PlayerEntity player(BoryaEntity who) {
        return who.getEntityWorld().getClosestPlayer(who.getX(), who.getY(), who.getZ(), 64.0, entity -> EntityPredicates.EXCEPT_SPECTATOR.test(entity) && entity.isAlive());
    }

    static boolean stepBack(BoryaEntity who, Entity he) {
        if (!Fear.stepBack(who, he.getX(), he.getZ())) {
            return false;
        }
        who.eyes().look2(he);
        return true;
    }

    static boolean faceSkinToward(BoryaEntity who, Entity he, BlockPos whereTo) {
        double kx = he.getX() - who.getX();
        double towardZ = he.getZ() - who.getZ();
        double goX = (double)whereTo.getX() + 0.5 - who.getX();
        double goZ = (double)whereTo.getZ() + 0.5 - who.getZ();
        double go = Math.hypot(goX, goZ);
        if (Math.hypot(kx, towardZ) < 0.01 || go < 0.01 || !Fear.evenly(who, new BlockPos((double)(who.getX() + goX / go * 0.8), (double)who.getY(), (double)(who.getZ() + goZ / go * 0.8)))) {
            return false;
        }
        float faceSkin = (float)(MathHelper.atan2((double)towardZ, (double)kx) * 57.2957763671875) - 90.0f;
        who.yaw = faceSkin;
        who.setBodyYaw(faceSkin);
        double sin = MathHelper.sin((float)(faceSkin * ((float)Math.PI / 180)));
        double cos = MathHelper.cos((float)(faceSkin * ((float)Math.PI / 180)));
        who.move((float)((goZ * cos - goX * sin) / go), (float)((goX * cos + goZ * sin) / go), 0.35);
        who.eyes().look2(he);
        return true;
    }

    static void body(BoryaEntity who, Entity he) {
        double towardZ;
        double kx = he.getX() - who.getX();
        if (Math.hypot(kx, towardZ = he.getZ() - who.getZ()) < 0.01) {
            return;
        }
        float faceSkin = (float)(MathHelper.atan2((double)towardZ, (double)kx) * 57.2957763671875) - 90.0f;
        who.yaw = faceSkin;
        who.setBodyYaw(faceSkin);
    }

    static boolean stepBack(BoryaEntity who, Vec3d point) {
        if (!Fear.stepBack(who, point.x, point.z)) {
            return false;
        }
        who.eyes().look2(point, false);
        return true;
    }

    private static boolean stepBack(BoryaEntity who, double offFromX, double offFromZ) {
        double towardZ;
        double kx = offFromX - who.getX();
        double length = Math.hypot(kx, towardZ = offFromZ - who.getZ());
        if (length < 0.01) {
            return false;
        }
        BlockPos behindUs = new BlockPos((double)(who.getX() - kx / length * 0.8), (double)who.getY(), (double)(who.getZ() - towardZ / length * 0.8));
        if (!Fear.evenly(who, behindUs)) {
            return false;
        }
        float faceSkin = (float)(MathHelper.atan2((double)towardZ, (double)kx) * 57.2957763671875) - 90.0f;
        who.yaw = faceSkin;
        who.setBodyYaw(faceSkin);
        who.getMoveControl().strafeTo(-0.3f, 0.0f);
        return true;
    }

    static void backInJump(BoryaEntity who, Entity he, BlockPos feet) {
        double towardZ;
        double kx = he.getX() - who.getX();
        double length = Math.hypot(kx, towardZ = he.getZ() - who.getZ());
        if (length < 0.01) {
            return;
        }
        for (double step2 : new double[]{0.8, 1.4}) {
            if (Fear.evenly(who, feet, new BlockPos((double)(who.getX() - kx / length * step2), (double)feet.getY(), (double)(who.getZ() - towardZ / length * step2)))) continue;
            return;
        }
        who.setVelocity(-kx / length * 0.1, who.getVelocity().y, -towardZ / length * 0.1);
    }

    private static boolean evenly(BoryaEntity who, BlockPos cell) {
        return Fear.evenly(who, who.getBlockPos(), cell);
    }

    private static boolean evenly(BoryaEntity who, BlockPos feet, BlockPos cell) {
        BlockState here = who.getEntityWorld().getBlockState(feet);
        BlockState there2 = who.getEntityWorld().getBlockState(cell);
        if (Terrain.wet(there2) || Terrain.climbable(there2)) {
            return false;
        }
        if (!Terrain.standable((BlockView)who.getEntityWorld(), cell, who.getHeight(), there2)) {
            return false;
        }
        return cell.getY() == feet.getY() && Math.abs(Terrain.footHeight((BlockView)who.getEntityWorld(), cell, there2) - Terrain.footHeight((BlockView)who.getEntityWorld(), feet, here)) < 0.6;
    }

    static Entity fearN(BoryaEntity who, double radius) {
        List<MobEntity> nearby = who.getEntityWorld().getEntitiesByClass(MobEntity.class, who.getBoundingBox().expand(radius), who2 -> who2.isAlive() && Lines.afraid((Entity)who2) && !Threat.threat((Entity)who2));
        MobEntity nearest2 = null;
        double nearest = radius * radius;
        for (MobEntity who2 : nearby) {
            double far = who2.squaredDistanceTo((Entity)who);
            if (!(far <= nearest)) continue;
            nearest = far;
            nearest2 = who2;
        }
        return nearest2;
    }

    private static enum Phase {
        RUN("убегает от пчелы"),
        BACK("пятится от пчелы"),
        WATCH("смотрит издалека"),
        DONE("отбоялся");

        final String label;

        private Phase(String label) {
            this.label = label;
        }
    }
}

