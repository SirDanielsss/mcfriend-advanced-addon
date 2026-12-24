package net.donila.friend.task;

import java.util.List;
import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.move.Terrain;
import net.donila.friend.talk.Lines;
import net.donila.friend.talk.Sounds;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

public final class Fear implements Task {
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
    private Fear.Phase phase = Fear.Phase.DONE;
    private Entity fearN;
    private int left;
    private int trip = -1;
    private int pastTense;
    static final double FACE_SKIN_MOVE = 0.35;
    static final float BACKS_AWAY_MOVE = 0.3F;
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
        if (this.frightWhomGen != null && (!this.frightWhomGen.isAlive() || this.frightWhomGen.distanceTo(who) > 6.0)) {
            this.frightWhomGen = null;
        }

        Task now2 = who.tasks().current();
        return now2 != null
                && !(now2 instanceof NothingToDo)
                && !(now2 instanceof Afar)
                && !(now2 instanceof Tell)
                && !(now2 instanceof Wood)
                && !(now2 instanceof HomeIdle)
            ? false
            : fearN(who, 3.0) != null;
    }

    @Override
    public void begin(BoryaEntity who) {
        this.fearN = fearN(who, 3.0);
        this.trip = -1;
        if (this.fearN == null) {
            this.phase = Fear.Phase.DONE;
        } else {
            this.fright(who);
        }
    }

    @Override
    public void tick(BoryaEntity who) {
        if (this.phase != Fear.Phase.DONE) {
            Entity he = this.fearN;
            if (he != null && he.isAlive() && !he.isRemoved() && !(he.distanceTo(who) > 24.0) && !Threat.threat(he)) {
                this.pastTense++;
                switch (this.phase) {
                    case RUN:
                        boolean steppedTo2 = !this.go2(who);
                        if (steppedTo2 || this.pastTense > 200) {
                            if (!steppedTo2) {
                                who.stop();
                            }

                            who.runsAway(false);
                            this.look2(who);
                        }
                        break;
                    case BACK:
                        if (he.distanceTo(who) >= 5.0 || this.pastTense > 100 || !stepBack(who, he)) {
                            who.sneaks(false);
                            this.look2(who);
                        }
                        break;
                    case WATCH:
                        who.eyes().look2(he);
                        Entity nearby = fearN(who, 3.0);
                        if (nearby != null) {
                            this.fearN = nearby;
                            this.fright(who);
                            return;
                        }

                        if (--this.left <= 0) {
                            this.ended(who);
                        }
                }
            } else {
                this.ended(who);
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
        this.phase = Fear.Phase.DONE;
        this.fearN = null;
        this.trip = -1;
    }

    @Override
    public boolean done(BoryaEntity who) {
        return this.phase == Fear.Phase.DONE;
    }

    private void fright(BoryaEntity who) {
        Entity he = this.fearN;
        ResourceLocation kind = Lines.name(he);
        long now2 = who.level().getGameTime();
        boolean thatOneSameFright = he == this.frightWhomGen && now2 - this.frightIn < 600L;
        if (!thatOneSameFright) {
            this.frightWhomGen = he;
            this.frightIn = now2;
        }

        Lines.Phrase phrase = null;
        if (!thatOneSameFright && !who.silentWithoutYouDat() && who.said().may(kind, now2)) {
            phrase = Lines.aboutIt(he, who.met(), who.getRandom());
        }

        if (phrase != null && !phrase.empty()) {
            who.said().willSay(kind, now2);
            who.met().met(kind);
            who.bubble().say2(phrase, this);
            who.eyes().antic(phrase.gazeBegan(), phrase.runThrough(0));
            McFriend.LOGGER.info("Боря: испугался {} — «{}»", kind, phrase.text());
        } else if (!thatOneSameFright) {
            Sounds.ow(who);
            who.eyes().antic(5, 1.5F);
            McFriend.LOGGER.info("Боря: испугался {} — молча, кричал меньше минуты назад", kind);
        }

        this.pastTense = 0;
        if (phrase != null && phrase.backsAway()) {
            this.phase = Fear.Phase.BACK;
            who.stop();
            who.sneaks(true);
            who.eyes().look2(he);
        } else {
            BlockPos whereTo = this.whereTo(who, he);
            if (whereTo == null) {
                McFriend.LOGGER.info("Боря: бежать от {} некуда — смотрю отсюда", kind);
                this.look2(who);
            } else {
                this.phase = Fear.Phase.RUN;
                who.withoutShovel(true);
                who.runsAway(true);
                who.eyes().release2();
                who.sendTo(whereTo);
                this.trip = who.trip();
            }
        }
    }

    private void look2(BoryaEntity who) {
        this.phase = Fear.Phase.WATCH;
        this.left = 100 + who.getRandom().nextInt(101);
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
        this.phase = Fear.Phase.DONE;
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
        RandomSource lot = who.getRandom();
        Spots.Columns columns = Spots.of(who.level());
        Player player = player(who);
        double awayX = who.getX() - he.getX();
        double awayZ = who.getZ() - he.getZ();
        double away = Math.hypot(awayX, awayZ) < 0.01 ? lot.nextDouble() * Math.PI * 2.0 : Math.atan2(awayZ, awayX);

        for (int attempt = 0; attempt < 24; attempt++) {
            double corner2 = away + (lot.nextDouble() - 0.5) * Math.PI;
            double far = 6.0 + lot.nextDouble() * 3.0;
            int x = Mth.floor(who.getX() + Math.cos(corner2) * far);
            int z = Mth.floor(who.getZ() + Math.sin(corner2) * far);
            if (columns.loaded(x, z) && (!LEASH || player == null || !(Math.hypot(x + 0.5 - player.getX(), z + 0.5 - player.getZ()) > 24.0))) {
                BlockPos cell = Spots.ground(who.level(), x, z, who.getBlockY(), 3, 3, who.getBbHeight());
                if (cell != null && !(Vec3.atBottomCenterOf(cell).distanceTo(he.position()) < 6.0)) {
                    return cell;
                }
            }
        }

        return null;
    }

    private static Player player(BoryaEntity who) {
        return who.level()
            .getNearestPlayer(who.getX(), who.getY(), who.getZ(), 64.0, entity -> EntitySelector.NO_SPECTATORS.test(entity) && entity.isAlive());
    }

    static boolean stepBack(BoryaEntity who, Entity he) {
        if (!stepBack(who, he.getX(), he.getZ())) {
            return false;
        }

        who.eyes().look2(he);
        return true;
    }

    static boolean faceSkinToward(BoryaEntity who, Entity he, BlockPos whereTo) {
        double kx = he.getX() - who.getX();
        double towardZ = he.getZ() - who.getZ();
        double goX = whereTo.getX() + 0.5 - who.getX();
        double goZ = whereTo.getZ() + 0.5 - who.getZ();
        double go = Math.hypot(goX, goZ);
        if (!(Math.hypot(kx, towardZ) < 0.01)
            && !(go < 0.01)
            && evenly(who, BlockPos.containing(who.getX() + goX / go * 0.8, who.getY(), who.getZ() + goZ / go * 0.8))) {
            float faceSkin = (float)(Mth.atan2(towardZ, kx) * 180.0F / (float)Math.PI) - 90.0F;
            who.setYRot(faceSkin);
            who.setYBodyRot(faceSkin);
            double sin = Mth.sin(faceSkin * (float) (Math.PI / 180.0));
            double cos = Mth.cos(faceSkin * (float) (Math.PI / 180.0));
            who.move((float)((goZ * cos - goX * sin) / go), (float)((goX * cos + goZ * sin) / go), 0.35);
            who.eyes().look2(he);
            return true;
        } else {
            return false;
        }
    }

    static void body(BoryaEntity who, Entity he) {
        double kx = he.getX() - who.getX();
        double towardZ = he.getZ() - who.getZ();
        if (!(Math.hypot(kx, towardZ) < 0.01)) {
            float faceSkin = (float)(Mth.atan2(towardZ, kx) * 180.0F / (float)Math.PI) - 90.0F;
            who.setYRot(faceSkin);
            who.setYBodyRot(faceSkin);
        }
    }

    static boolean stepBack(BoryaEntity who, Vec3 point) {
        if (!stepBack(who, point.x, point.z)) {
            return false;
        }

        who.eyes().look2(point, false);
        return true;
    }

    private static boolean stepBack(BoryaEntity who, double offFromX, double offFromZ) {
        double kx = offFromX - who.getX();
        double towardZ = offFromZ - who.getZ();
        double length = Math.hypot(kx, towardZ);
        if (length < 0.01) {
            return false;
        }

        BlockPos behindUs = BlockPos.containing(who.getX() - kx / length * 0.8, who.getY(), who.getZ() - towardZ / length * 0.8);
        if (!evenly(who, behindUs)) {
            return false;
        }

        float faceSkin = (float)(Mth.atan2(towardZ, kx) * 180.0F / (float)Math.PI) - 90.0F;
        who.setYRot(faceSkin);
        who.setYBodyRot(faceSkin);
        who.getMoveControl().strafe(-0.3F, 0.0F);
        return true;
    }

    static void backInJump(BoryaEntity who, Entity he, BlockPos feet) {
        double kx = he.getX() - who.getX();
        double towardZ = he.getZ() - who.getZ();
        double length = Math.hypot(kx, towardZ);
        if (!(length < 0.01)) {
            for (double step2 : new double[]{0.8, 1.4}) {
                if (!evenly(who, feet, BlockPos.containing(who.getX() - kx / length * step2, feet.getY(), who.getZ() - towardZ / length * step2))) {
                    return;
                }
            }

            who.setDeltaMovement(-kx / length * 0.1, who.getDeltaMovement().y, -towardZ / length * 0.1);
        }
    }

    private static boolean evenly(BoryaEntity who, BlockPos cell) {
        return evenly(who, who.blockPosition(), cell);
    }

    private static boolean evenly(BoryaEntity who, BlockPos feet, BlockPos cell) {
        BlockState here = who.level().getBlockState(feet);
        BlockState there2 = who.level().getBlockState(cell);
        if (!Terrain.wet(there2) && !Terrain.climbable(there2)) {
            return !Terrain.standable(who.level(), cell, who.getBbHeight(), there2)
                ? false
                : cell.getY() == feet.getY()
                    && Math.abs(Terrain.footHeight(who.level(), cell, there2) - Terrain.footHeight(who.level(), feet, here)) < 0.6;
        } else {
            return false;
        }
    }

    static Entity fearN(BoryaEntity who, double radius) {
        List<Mob> nearby = who.level()
            .getEntitiesOfClass(Mob.class, who.getBoundingBox().inflate(radius), actorValue -> actorValue.isAlive() && Lines.afraid(actorValue) && !Threat.threat(actorValue));
        Entity nearest2 = null;
        double nearest = radius * radius;

        for (Mob who2 : nearby) {
            double far = who2.distanceToSqr(who);
            if (far <= nearest) {
                nearest = far;
                nearest2 = who2;
            }
        }

        return nearest2;
    }

    private enum Phase {
        RUN("убегает от пчелы"),
        BACK("пятится от пчелы"),
        WATCH("смотрит издалека"),
        DONE("отбоялся");

        final String label;

        Phase(String label) {
            this.label = label;
        }
    }
}
