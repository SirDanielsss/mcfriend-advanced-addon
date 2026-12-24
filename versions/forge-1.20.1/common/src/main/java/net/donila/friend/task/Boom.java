package net.donila.friend.task;

import java.util.HashSet;
import java.util.Set;
import net.donila.friend.McFriend;
import net.donila.friend.diary.Where;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.perception.Ears;
import net.donila.friend.perception.Weather;
import net.donila.friend.talk.Lines;
import net.donila.friend.talk.Sounds;
import net.minecraft.core.BlockPos;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BiomeTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.item.PrimedTnt;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome.Precipitation;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.levelgen.Heightmap.Types;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public final class Boom implements Task {
    static final int RANK = 50;
    static final double NEARBY = 6.0;
    static final int LIGHTNING_DELAY = 3;
    static final double JUMP_AWAY = 0.28;
    static final double JUMP_UP = 0.32;
    static final double JUMP_FAR = 1.6;
    static final double FUSE_FAR = 8.0;
    static final double ALONG_FAR = 15.0;
    static final double RUN_TO = 20.0;
    static final double WANTED_ALONG_FAR = 9.0;
    static final double WANTED_TO = 13.0;
    static final int NOTICED = 2;
    static final int SQUINTS = 40;
    static final int FLINCH = 12;
    static final int ALONG_RETURN = 24;
    static final int ACTS_BRAVE_LOOK = 60;
    static final int ACTS_BRAVE_SILENT = 20;
    static final int HID_SID = 600;
    static final double ALONG_STEPPED_TO = 3.5;
    static final int ALONG_LOOK = 15;
    static final int ON_PREP_YOU_DAT_NOT_LATER = 40;
    static final int BED_FAR = 12;
    static final int RIVER_FAR = 16;
    static final int AFTER_LOOK = 30;
    static final int CREEPER_LOOK = 60;
    static final int TURN_MORE = 30;
    static final int RUN_TICK = 120;
    static final int HOLD_OUT = 30;
    private static final int ATTEMPTS = 24;
    private Boom.Move move2 = Boom.Move.READY;
    private ResourceLocation kind;
    private Vec3 where;
    private Lines.Phrase phrase;
    private String whySo = "";
    private int piece3 = -1;
    private int gaze = 0;
    private int wait2;
    private int say;
    private boolean onPrepYouDat;
    private int trip = -1;
    private BlockPos bed;
    private BlockPos sheltered2;
    private PrimedTnt tnt;
    private long noticedIn;
    private Player setFire;

    @Override
    public String name() {
        return "грохот";
    }

    @Override
    public int rank() {
        return 50;
    }

    @Override
    public String doing() {
        return this.move2.word;
    }

    @Override
    public boolean claims(BoryaEntity who) {
        long now2 = who.level().getGameTime();
        return who.ears().exists(now2, z2 -> thunder(z2, now2) || ourFuse(who, z2) != null);
    }

    @Override
    public void begin(BoryaEntity who) {
        this.reset();
        long now2 = who.level().getGameTime();
        Ears.Sound hisses = who.ears().take2(now2, z2 -> ourFuse(who, z2) != null);
        if (hisses != null) {
            PrimedTnt tnt = ourFuse(who, hisses);
            if (tnt != null) {
                this.fuse(who, tnt, (Player)hisses.who2());
                return;
            }
        }

        Ears.Sound thunder = who.ears().take2(now2, z2 -> thunder(z2, now2));
        if (thunder == null) {
            this.move2 = Boom.Move.READY;
        } else {
            this.thunder(who, thunder.thisName(GameEvent.EXPLODE) ? Lines.BLAST : Lines.LIGHTNING, thunder.where(), thunder.who2());
        }
    }

    @Override
    public void tick(BoryaEntity who) {
        long now2 = who.level().getGameTime();
        if (this.tnt != null && this.tnt.isAlive()) {
            this.where = this.tnt.position();
        }

        switch (this.move2) {
            case FUSE_LISTEN:
            case FUSE_BEHIND_WALL:
            case FUSE_NOTICED:
            case FUSE_RUN:
            case FUSE_WAIT:
                if (this.bang(who, now2)) {
                    return;
                }
                break;
            default:
                this.stillThunder(who, now2);
        }

        switch (this.move2) {
            case SAY:
                this.say(who);
                break;
            case ACTS_BRAVE_LOOK:
                if (--this.wait2 <= 0) {
                    Player you = player(who);
                    if (you != null) {
                        who.eyes().look2(you);
                    }

                    this.move2 = Boom.Move.ACTS_BRAVE_TOWARD_YOU_DAT;
                    this.wait2 = 50;
                }
                break;
            case ACTS_BRAVE_TOWARD_YOU_DAT:
                if (this.wait2 > 20 && (who.eyes().onPrepGoals() || this.wait2 == 21)) {
                    this.wait2 = 21;
                    who.eyes().antic(10, 1.0F + this.phrase.runThrough(0));
                    this.gaze = 10;
                }

                if (--this.wait2 <= 0) {
                    this.say2(who, this.phrase, this.whySo);
                }
                break;
            case HID_RUN:
                if (!this.go2(who) || --this.wait2 <= 0) {
                    this.became(who);
                    who.sneaks(true);
                    this.move2 = Boom.Move.HID_SID;
                    this.wait2 = 600;
                }
                break;
            case HID_SID:
                Player you = player(who);
                if (you != null && you.distanceTo(who) <= 3.5) {
                    who.eyes().look2(you);
                    this.move2 = Boom.Move.HID_FOUND;
                    this.wait2 = 45;
                    return;
                }

                if (--this.wait2 <= 0) {
                    who.sneaks(false);
                    this.move2 = Boom.Move.READY;
                }
                break;
            case HID_FOUND:
                if (this.wait2 > 15 && (who.eyes().onPrepGoals() || this.wait2 == 16)) {
                    this.wait2 = 16;
                }

                if (--this.wait2 <= 0) {
                    who.sneaks(false);
                    this.finishedSaying(who, Lines.HID2, "спрятался от молнии, а ты подошёл");
                }
                break;
            case TOWARD_BED:
                if (!this.go2(who) || --this.wait2 <= 0) {
                    this.became(who);
                    who.eyes().look2(Vec3.atCenterOf(this.bed), false);
                    who.eyes().antic(3, 3.0F);
                    this.gaze = 3;
                    this.move2 = Boom.Move.BY_BED;
                    this.wait2 = 30;
                }
                break;
            case BY_BED:
                if (who.eyes().onPrepGoals() || --this.wait2 <= 0) {
                    this.finishedSaying(who, Lines.BED, "хотел спрятаться под кровать от молнии");
                }
                break;
            case FUSE_LISTEN:
                if (who.eyes().onPrepGoals() || --this.wait2 <= 0) {
                    if (this.saw2(who)) {
                        this.noticed(who);
                    } else {
                        this.move2 = Boom.Move.FUSE_BEHIND_WALL;
                    }
                }
                break;
            case FUSE_BEHIND_WALL:
                who.eyes().look2(this.where, false);
                if (who.tickCount % 40 == 0) {
                    who.eyes().antic(8, 2.5F);
                }

                if (this.saw2(who)) {
                    this.noticed(who);
                }
                break;
            case FUSE_NOTICED:
                who.eyes().look2(this.where, false);
                if (now2 - this.noticedIn >= 2L) {
                    this.bySaw(who);
                }
                break;
            case FUSE_RUN:
                if (!this.go2(who) || --this.wait2 <= 0) {
                    this.became(who);
                    this.move2 = Boom.Move.FUSE_WAIT;
                }
                break;
            case FUSE_WAIT:
                who.eyes().look2(this.where, false);
                if (this.tnt == null || this.tnt.isRemoved()) {
                    this.move2 = Boom.Move.HOLD_OUT;
                    this.wait2 = 30;
                }
                break;
            case AFTER_BLAST:
                if (--this.wait2 <= 0) {
                    if (this.setFire != null && this.setFire.isAlive()) {
                        who.eyes().look2(this.setFire);
                    }

                    this.move2 = Boom.Move.AFTER_TOWARD_YOU_DAT;
                    this.wait2 = 30;
                }
                break;
            case AFTER_TOWARD_YOU_DAT:
                if (who.eyes().onPrepGoals() || --this.wait2 <= 0) {
                    this.after(who, now2);
                }
                break;
            case CREEPER_DASHED:
                if (--this.wait2 <= 0 || dangerousNearby(who)) {
                    this.move2 = Boom.Move.READY;
                }
                break;
            case HOLD_OUT:
                if (--this.wait2 <= 0) {
                    this.move2 = Boom.Move.READY;
                }
            case READY:
        }
    }

    static boolean dangerousNearby(BoryaEntity who) {
        Enemies enemy = who.enemy();
        Player you = who.level()
            .getNearestPlayer(who.getX(), who.getY(), who.getZ(), 16.0, who2 -> EntitySelector.NO_SPECTATORS.test(who2) && who2.isAlive());
        return enemy.aim(who) != null || you != null && enemy.angryBy(you);
    }

    public static boolean lookOnPrepBlast(BoryaEntity who) {
        return who.tasks().current() instanceof Boom task2 && task2.move2 == Boom.Move.CREEPER_DASHED
            ? true
            : who.ears().exists(who.level().getGameTime(), z2 -> z2.thisName(GameEvent.EXPLODE));
    }

    @Override
    public void end(BoryaEntity who) {
        if (this.go2(who)) {
            who.stop();
        }

        who.runsAway(false);
        who.withoutShovel(false);
        who.sneaks(false);
        who.eyes().release2();
        if (this.gaze != 0) {
            who.eyes().extinguish(this.gaze);
        }

        this.reset();
    }

    @Override
    public boolean done(BoryaEntity who) {
        return this.move2 == Boom.Move.READY;
    }

    private void reset() {
        this.move2 = Boom.Move.READY;
        this.kind = null;
        this.where = null;
        this.phrase = null;
        this.whySo = "";
        this.piece3 = -1;
        this.gaze = 0;
        this.wait2 = 0;
        this.say = 0;
        this.onPrepYouDat = false;
        this.trip = -1;
        this.bed = null;
        this.sheltered2 = null;
        this.tnt = null;
        this.setFire = null;
    }

    private static boolean thunder(Ears.Sound z2, long now2) {
        return z2.thisName(GameEvent.EXPLODE) && !Fight.waitBlast(z2.who2(), z2.whenName()) || z2.thisName(GameEvent.LIGHTNING_STRIKE) && now2 - z2.whenName() >= 3L;
    }

    private void thunder(BoryaEntity who, ResourceLocation kind, Vec3 where, Entity who2) {
        long now2 = who.level().getGameTime();
        this.kind = kind;
        this.where = where;
        Set<String> exists = this.situation(who, kind, where);
        boolean wait = who2 instanceof Creeper && who.enemy().remembers(who2.getUUID());
        this.whySo = (Lines.BLAST.equals(kind) ? "рядом взорвалось" : "рядом ударила молния")
            + (wait ? ", крипер, которого видел" : "")
            + (exists.contains("рядом") ? ", совсем близко" : "")
            + (exists.contains("видел") ? ", прямо перед глазами" : "");
        Lines.Phrase phrase = null;
        if (!wait && who.said().may(kind, now2)) {
            phrase = Lines.aboutIt(kind, who, who.met(), who.getRandom(), exists);
            if (phrase.empty()) {
                phrase = null;
            }
        }

        this.flinch(who, where, phrase);
        if (Lines.LIGHTNING.equals(kind) && nearest(who, where)) {
            this.jumpOff(who, where);
        }

        if (phrase == null) {
            who.diary().write(now2, "вздрогнул", Lines.BLAST.equals(kind) ? "от взрыва" : "от молнии", "", 1, this.name(), this.whySo);
            who.eyes().look2(where, false);
            this.move2 = wait ? Boom.Move.CREEPER_DASHED : Boom.Move.HOLD_OUT;
            this.wait2 = wait ? 60 : 30;
            McFriend.LOGGER.info("Боря: грохот — {} — вздрогнул молча{}", kind.getPath(), wait ? ", смотрю, где рванул крипер" : "");
        } else {
            who.said().willSay(kind, now2);
            who.met().met(kind);
            who.eyes().look2(where, false);
            if (phrase.actsBrave()) {
                this.phrase = phrase;
                who.eyes().antic(5, 3.0F);
                this.gaze = 5;
                this.move2 = Boom.Move.ACTS_BRAVE_LOOK;
                this.wait2 = 60;
            } else {
                this.say2(who, phrase, this.whySo);
            }
        }
    }

    private void flinch(BoryaEntity who, Vec3 where, Lines.Phrase phrase) {
        who.eyes().flinch(where, 12);
        who.eyes().antic(5, 1.0F);
        this.gaze = 5;
        boolean owInRemark = phrase != null && !phrase.piece2().isEmpty() && phrase.piece2().get(0).pause() == 0 && "урон".equals(phrase.piece2().get(0).voice());
        if (!owInRemark) {
            Sounds.ow(who);
        }
    }

    static void flinchBorya(BoryaEntity who, Vec3 where) {
        who.eyes().flinch(where, 12);
        who.eyes().antic(5, 1.0F);
        Sounds.ow(who);
        who.diary().write(who.level().getGameTime(), "вздрогнул", "от взрыва", "", 1, "враг атакует", "рядом взорвалось, в бою");
    }

    private void jumpOff(BoryaEntity who, Vec3 offFrom) {
        if (who.onGround() && !who.isInWater() && !who.isInLava()) {
            double awayX = who.getX() - offFrom.x;
            double awayZ = who.getZ() - offFrom.z;
            double length = Math.hypot(awayX, awayZ);
            if (length < 0.01) {
                Vec3 gaze = who.getViewVector(1.0F);
                awayX = -gaze.x;
                awayZ = -gaze.z;
                length = Math.max(0.01, Math.hypot(awayX, awayZ));
            }

            awayX /= length;
            awayZ /= length;
            int x = Mth.floor(who.getX() + awayX * 1.6);
            int z = Mth.floor(who.getZ() + awayZ * 1.6);
            if (Spots.ground(who.level(), x, z, who.getBlockY(), 1, 1, who.getBbHeight()) == null) {
                McFriend.LOGGER.info("Боря: грохот — отпрыгнуть некуда");
            } else {
                who.setDeltaMovement(awayX * 0.28, 0.32, awayZ * 0.28);
                who.hasImpulse = true;
            }
        }
    }

    private void stillThunder(BoryaEntity who, long now2) {
        Ears.Sound more = who.ears().take2(now2, z2 -> thunder(z2, now2));
        if (more != null) {
            who.eyes().flinch(more.where(), 12);
            Sounds.ow(who);
            if (!who.bubble().say()) {
                who.eyes().antic(5, 1.0F);
                this.gaze = 5;
            }

            if (more.thisName(GameEvent.LIGHTNING_STRIKE) && nearest(who, more.where()) && this.stands()) {
                this.jumpOff(who, more.where());
            }
        }
    }

    private static boolean nearest(BoryaEntity who, Vec3 where) {
        return who.position().distanceTo(where) <= 16.0;
    }

    private boolean stands() {
        return switch (this.move2) {
            case SAY, ACTS_BRAVE_LOOK, ACTS_BRAVE_TOWARD_YOU_DAT, BY_BED, AFTER_BLAST, AFTER_TOWARD_YOU_DAT, CREEPER_DASHED, HOLD_OUT -> true;
            default -> false;
        };
    }

    private Set<String> situation(BoryaEntity who, ResourceLocation kind, Vec3 where) {
        Set<String> exists = new HashSet<>();
        if (who.position().distanceTo(where) <= 16.0) {
            exists.add("близко");
        }

        if (Lines.LIGHTNING.equals(kind)) {
            if (who.position().distanceTo(where) <= 6.0) {
                exists.add("рядом");
            }

            if (Sights.sawPoint(who, where)) {
                exists.add("видел");
            }
        }

        if (byRiver(who)) {
            exists.add("у реки");
        }

        this.bed = bed(who);
        exists.add(this.bed != null ? "есть кровать" : "нет кровати");
        if (who.level() instanceof ServerLevel world3) {
            exists.add(Where.underRoof(world3, who.blockPosition()) ? "под крышей" : "не под крышей");
        }

        if (Lines.LIGHTNING.equals(kind)) {
            this.sheltered2 = this.foundSheltered(who);
            if (this.sheltered2 != null) {
                exists.add("есть укрытие");
            }
        }

        return exists;
    }

    private static boolean byRiver(BoryaEntity who) {
        Level world3 = who.level();
        MutableBlockPos cell = new MutableBlockPos();

        for (int dx = -16; dx <= 16; dx += 2) {
            for (int dz = -16; dz <= 16; dz += 2) {
                int x = who.getBlockX() + dx;
                int z = who.getBlockZ() + dz;
                if (world3.hasChunk(x >> 4, z >> 4)) {
                    cell.set(x, world3.getHeight(Types.WORLD_SURFACE, x, z) - 1, z);
                    if (world3.getFluidState(cell).is(FluidTags.WATER) && world3.getBiome(cell).is(BiomeTags.IS_RIVER)) {
                        return true;
                    }
                }
            }
        }

        return false;
    }

    private static BlockPos bed(BoryaEntity who) {
        BlockPos where = who.blockPosition();
        BlockPos nearest2 = null;
        double nearest = Double.MAX_VALUE;

        for (BlockPos cell : BlockPos.betweenClosed(where.offset(-12, -3, -12), where.offset(12, 3, 12))) {
            if (who.level().getBlockState(cell).getBlock() instanceof BedBlock) {
                double far = cell.distSqr(where);
                if (far < nearest) {
                    nearest = far;
                    nearest2 = cell.immutable();
                }
            }
        }

        return nearest2;
    }

    private void say2(BoryaEntity who, Lines.Phrase phrase, String whySo) {
        long now2 = who.level().getGameTime();
        this.phrase = phrase;
        this.piece3 = -1;
        this.say = 0;
        this.onPrepYouDat = false;
        this.move2 = Boom.Move.SAY;
        who.bubble().say2(phrase, this);
        this.faceSkinOnPrepAll(who, phrase, 0);
        who.diary().write(now2, phrase.youDat() ? "сказал игроку" : "сказал про грохот", "«" + phrase.text() + "»", "", 1, this.name(), whySo);
        McFriend.LOGGER.info("Боря: грохот — «{}» ({})", phrase.text(), whySo);
    }

    private void finishedSaying(BoryaEntity who, ResourceLocation what, String whySo) {
        long now2 = who.level().getGameTime();
        Lines.Phrase phrase = Lines.aboutIt(what, who, who.met(), who.getRandom());
        if (phrase.empty()) {
            this.move2 = Boom.Move.HOLD_OUT;
            this.wait2 = 30;
        } else {
            who.said().willSay(what, now2);
            who.met().met(what);
            this.say2(who, phrase, whySo);
            this.phrase = new Lines.Phrase(phrase.piece2(), phrase.gaze(), phrase.voice());
        }
    }

    private void say(BoryaEntity who) {
        this.say++;
        this.faceSkinAlongPiece(who);
        if (!this.onPrepYouDat && this.phrase.youDat() && this.setFire == null && this.say >= 12 && (who.eyes().onPrepGoals() || this.say >= 40)) {
            Player you = player(who);
            if (you != null) {
                who.eyes().look2(you);
            }

            this.onPrepYouDat = true;
        }

        if (!who.bubble().say()) {
            if (this.phrase.hid()) {
                this.hid(who);
            } else if (this.phrase.underBed() && this.bed != null) {
                this.towardBed(who);
            } else {
                this.move2 = Boom.Move.HOLD_OUT;
                this.wait2 = 30;
            }
        }
    }

    private void faceSkinAlongPiece(BoryaEntity who) {
        int now2 = who.bubble().whose() == this ? who.bubble().piece3() : -1;
        if (this.phrase != null && now2 >= 0 && now2 != this.piece3) {
            this.piece3 = now2;
            if (now2 < this.phrase.piece2().size() && this.phrase.piece2().get(now2).blink2()) {
                who.eyes().blinkNow();
            }

            if (this.phrase.gazePiece(now2) != this.gaze) {
                this.faceSkinOnPrepAll(who, this.phrase, now2);
            }
        }
    }

    private void faceSkinOnPrepAll(BoryaEntity who, Lines.Phrase phrase, int with) {
        int faceSkin = phrase.gazePiece(with);
        if (faceSkin == 0) {
            this.gaze = faceSkin;
        } else {
            if (who.eyes().anticNow() == faceSkin) {
                who.eyes().extend(faceSkin, phrase.hold(with));
            } else {
                who.eyes().antic(faceSkin, phrase.hold(with));
            }

            this.gaze = faceSkin;
        }
    }

    private void hid(BoryaEntity who) {
        BlockPos whereTo = this.foundSheltered(who);
        if (whereTo == null) {
            whereTo = this.sheltered2;
        }

        this.move2 = Boom.Move.HID_RUN;
        this.wait2 = 120;
        if (whereTo == null) {
            this.trip = -1;
        } else {
            who.withoutShovel(true);
            who.runsAway(true);
            who.eyes().release2();
            who.sendTo(whereTo);
            this.trip = who.trip();
        }
    }

    private BlockPos foundSheltered(BoryaEntity who) {
        Spots.Columns columns = Spots.of(who.level());
        Player you = player(who);
        if (you == null) {
            return null;
        }

        double offFromYouDat = Math.atan2(who.getZ() - you.getZ(), who.getX() - you.getX());

        for (int far = 2; far <= 10; far++) {
            for (int step2 = 0; step2 < 24; step2++) {
                double corner2 = offFromYouDat + Math.toRadians(15.0 * ((step2 + 1) / 2) * (step2 % 2 == 0 ? 1 : -1));
                int x = Mth.floor(who.getX() + Math.cos(corner2) * far);
                int z = Mth.floor(who.getZ() + Math.sin(corner2) * far);
                if (columns.loaded(x, z)) {
                    BlockPos cell = Spots.ground(who.level(), x, z, who.getBlockY(), 3, 3, who.getBbHeight());
                    if (cell != null && !Sights.sawFromThere(who, cell, you) && !underRain(who, cell)) {
                        return cell;
                    }
                }
            }
        }

        return null;
    }

    private static boolean underRain(BoryaEntity who, BlockPos cell) {
        Level world3 = who.level();
        return Weather.falls(world3, cell) == Precipitation.RAIN || Weather.falls(world3, cell.above()) == Precipitation.RAIN;
    }

    private void towardBed(BoryaEntity who) {
        this.move2 = Boom.Move.TOWARD_BED;
        this.wait2 = 120;
        BlockPos nearby = null;

        for (Direction sides : net.minecraft.core.Direction.Plane.HORIZONTAL) {
            BlockPos cell = Spots.ground(
                who.level(),
                this.bed.getX() + sides.getStepX(),
                this.bed.getZ() + sides.getStepZ(),
                this.bed.getY(),
                2,
                2,
                who.getBbHeight()
            );
            if (cell != null) {
                nearby = cell;
                break;
            }
        }

        if (nearby == null) {
            this.trip = -1;
        } else {
            who.runsAway(true);
            who.sendTo(nearby);
            this.trip = who.trip();
        }
    }

    private static PrimedTnt ourFuse(BoryaEntity who, Ears.Sound z2) {
        if (z2.thisName(GameEvent.PRIME_FUSE) && z2.who2() instanceof Player player) {
            for (PrimedTnt tnt : who.level()
                .getEntitiesOfClass(
                    PrimedTnt.class, new AABB(BlockPos.containing(z2.where())).inflate(1.5), tntEntity -> tntEntity.isAlive() && tntEntity.getOwner() == player
                )) {
                if (tnt.distanceTo(who) <= 8.0) {
                    return tnt;
                }
            }

            return null;
        } else {
            return null;
        }
    }

    private void fuse(BoryaEntity who, PrimedTnt tnt, Player setFire) {
        this.tnt = tnt;
        this.setFire = setFire;
        this.where = tnt.position();
        this.kind = Lines.FUSE;
        if (this.saw2(who)) {
            this.noticed(who);
        } else {
            who.eyes().flinch(this.where, 24);
            who.eyes().look2(this.where, false);
            who.eyes().antic(8, 2.5F);
            this.gaze = 8;
            this.move2 = Boom.Move.FUSE_LISTEN;
            this.wait2 = 24;
            McFriend.LOGGER.info("Боря: грохот — шипит за спиной, поворачиваюсь");
        }
    }

    private boolean saw2(BoryaEntity who) {
        return this.tnt != null && this.tnt.isAlive() && Sights.sawParts(who, this.tnt);
    }

    private void noticed(BoryaEntity who) {
        who.eyes().look2(this.where, false);
        this.move2 = Boom.Move.FUSE_NOTICED;
        this.noticedIn = who.level().getGameTime();
    }

    private void bySaw(BoryaEntity who) {
        long now2 = who.level().getGameTime();
        this.whySo = "игрок поджёг динамит рядом со мной";
        Sounds.ow(who);
        who.eyes().flinch(this.where, 6);
        who.eyes().antic(5, 2.0F);
        this.gaze = 5;
        who.diary().write(now2, "игрок поджёг динамит", "увидел горящий динамит и убежал", "", 1, this.name(), this.whySo);
        if (who.said().may(Lines.FUSE, now2)) {
            Lines.Phrase scream = Lines.aboutIt(Lines.FUSE, who, who.met(), who.getRandom());
            if (!scream.empty()) {
                who.said().willSay(Lines.FUSE, now2);
                who.met().met(Lines.FUSE);
                who.bubble().say2(scream, this);
                this.faceSkinOnPrepAll(who, scream, 0);
                who.diary().write(now2, scream.youDat() ? "сказал игроку" : "сказал про грохот", "«" + scream.text() + "»", "", 1, this.name(), this.whySo);
                McFriend.LOGGER.info("Боря: грохот — динамит! «{}»", scream.text());
            }
        }

        BlockPos whereTo = this.away(who);
        this.wait2 = 120;
        if (whereTo == null) {
            McFriend.LOGGER.info("Боря: грохот — бежать от динамита некуда");
            this.move2 = Boom.Move.FUSE_WAIT;
        } else {
            who.withoutShovel(true);
            who.runsAway(true);
            who.eyes().release2();
            who.sendTo(whereTo);
            this.trip = who.trip();
            this.move2 = Boom.Move.FUSE_RUN;
        }
    }

    private BlockPos away(BoryaEntity who) {
        BlockPos whereTo = this.away(who, 15.0, 20.0);
        return whereTo != null ? whereTo : this.away(who, 9.0, 13.0);
    }

    private BlockPos away(BoryaEntity who, double offFromTnt, double toTnt) {
        RandomSource lot = who.getRandom();
        Spots.Columns columns = Spots.of(who.level());
        double awayX = who.getX() - this.where.x;
        double awayZ = who.getZ() - this.where.z;
        double away = Math.hypot(awayX, awayZ) < 0.01 ? lot.nextDouble() * Math.PI * 2.0 : Math.atan2(awayZ, awayX);
        BlockPos best = null;
        double better = 0.0;

        for (int attempt = 0; attempt < 24; attempt++) {
            double corner2 = away + (lot.nextDouble() - 0.5) * Math.PI;
            double far = offFromTnt + lot.nextDouble() * (toTnt - offFromTnt);
            int x = Mth.floor(this.where.x + Math.cos(corner2) * far);
            int z = Mth.floor(this.where.z + Math.sin(corner2) * far);
            if (columns.loaded(x, z)) {
                BlockPos cell = Spots.ground(who.level(), x, z, who.getBlockY(), 3, 3, who.getBbHeight());
                if (cell != null) {
                    double fromThere = Vec3.atBottomCenterOf(cell).distanceTo(this.where);
                    if (fromThere >= offFromTnt) {
                        double path = cell.distToCenterSqr(who.position());
                        if (best == null || path < better) {
                            best = cell;
                            better = path;
                        }
                    }
                }
            }
        }

        return best;
    }

    private boolean bang(BoryaEntity who, long now2) {
        Ears.Sound bang = who.ears().take2(now2, z2 -> z2.thisName(GameEvent.EXPLODE) && z2.where().distanceTo(this.where) < 3.0);
        if (bang == null) {
            return false;
        }

        if (this.move2 != Boom.Move.FUSE_LISTEN && this.move2 != Boom.Move.FUSE_BEHIND_WALL && this.move2 != Boom.Move.FUSE_NOTICED) {
            if (this.go2(who)) {
                who.stop();
            }

            this.became(who);
            Sounds.ow(who);
            who.eyes().flinch(bang.where(), 12);
            who.eyes().antic(5, 1.0F);
            who.eyes().look2(bang.where(), false);
            this.gaze = 5;
            this.where = bang.where();
            this.move2 = Boom.Move.AFTER_BLAST;
            this.wait2 = 30;
            return true;
        } else {
            this.tnt = null;
            this.setFire = null;
            this.thunder(who, Lines.BLAST, bang.where(), null);
            return true;
        }
    }

    private void after(BoryaEntity who, long now2) {
        if (!who.said().may(Lines.AFTER_FUSE, now2)) {
            this.pinch(who);
        } else {
            Lines.Phrase phrase = Lines.aboutIt(Lines.AFTER_FUSE, who, who.met(), who.getRandom());
            if (phrase.empty()) {
                this.pinch(who);
            } else {
                who.said().willSay(Lines.AFTER_FUSE, now2);
                who.met().met(Lines.AFTER_FUSE);
                this.say2(who, phrase, "игрок поджёг динамит рядом со мной");
            }
        }
    }

    private void pinch(BoryaEntity who) {
        who.eyes().antic(3, 2.0F);
        this.gaze = 3;
        Sounds.voice(who, "злой");
        this.move2 = Boom.Move.HOLD_OUT;
        this.wait2 = 40;
        McFriend.LOGGER.info("Боря: грохот — молча щурится на тебя");
    }

    private boolean go2(BoryaEntity who) {
        return this.trip >= 0 && who.trip() == this.trip;
    }

    private void became(BoryaEntity who) {
        this.trip = -1;
        who.runsAway(false);
        who.withoutShovel(false);
    }

    static Player player(BoryaEntity who) {
        return who.level().getNearestPlayer(who.getX(), who.getY(), who.getZ(), 64.0, who2 -> EntitySelector.NO_SPECTATORS.test(who2) && who2.isAlive());
    }

    public String move2() {
        return this.move2.name();
    }

    public Lines.Phrase phrase() {
        return this.phrase;
    }

    public ResourceLocation kind() {
        return this.kind;
    }

    static boolean burns(Entity who2) {
        return who2 instanceof PrimedTnt tnt && tnt.isAlive();
    }

    private enum Move {
        SAY("говорит"),
        ACTS_BRAVE_LOOK("смотрит на место взрыва"),
        ACTS_BRAVE_TOWARD_YOU_DAT("храбрится"),
        HID_RUN("бежит прятаться"),
        HID_SID("прячется"),
        HID_FOUND("его нашли — смотрит на тебя"),
        TOWARD_BED("бежит к кровати"),
        BY_BED("смотрит на кровать"),
        FUSE_LISTEN("слышит шипение"),
        FUSE_BEHIND_WALL("смотрит, что шипит"),
        FUSE_NOTICED("заметил динамит"),
        FUSE_RUN("бежит от динамита"),
        FUSE_WAIT("ждёт взрыва"),
        AFTER_BLAST("смотрит на место взрыва"),
        AFTER_TOWARD_YOU_DAT("поворачивается к тебе"),
        CREEPER_DASHED("смотрит, где рванул крипер"),
        HOLD_OUT("стоит"),
        READY("");

        final String word;

        Move(String word) {
            this.word = word;
        }
    }
}
