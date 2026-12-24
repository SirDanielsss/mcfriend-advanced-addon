/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.task;
import net.minecraft.world.event.GameEvent;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.donila.friend.McFriend;
import net.donila.friend.diary.Where;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.perception.Ears;
import net.donila.friend.perception.Weather;
import net.donila.friend.talk.Lines;
import net.donila.friend.talk.Sounds;
import net.donila.friend.task.Enemies;
import net.donila.friend.task.Fight;
import net.donila.friend.task.Sights;
import net.donila.friend.task.Spots;
import net.donila.friend.task.Task;
import net.minecraft.block.BedBlock;
import net.minecraft.entity.Entity;
import net.minecraft.entity.TntEntity;
import net.minecraft.entity.mob.CreeperEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.predicate.entity.EntityPredicates;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.tag.FluidTags;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.Vec3i;
import java.util.Random;
import net.minecraft.world.BlockView;
import net.minecraft.world.Heightmap;
import net.minecraft.world.World;
import net.minecraft.world.biome.Biome;

public final class Boom
implements Task {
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
    private Move move2 = Move.READY;
    private Identifier kind;
    private Vec3d where;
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
    private TntEntity tnt;
    private long noticedIn;
    private PlayerEntity setFire;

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
        long now2 = who.getEntityWorld().getTime();
        return who.ears().exists(now2, z2 -> Boom.thunder(z2, now2) || Boom.ourFuse(who, z2) != null);
    }

    @Override
    public void begin(BoryaEntity who) {
        TntEntity tnt;
        this.reset();
        long now2 = who.getEntityWorld().getTime();
        Ears.Sound hisses = who.ears().take2(now2, z2 -> Boom.ourFuse(who, z2) != null);
        if (hisses != null && (tnt = Boom.ourFuse(who, hisses)) != null) {
            this.fuse(who, tnt, (PlayerEntity)hisses.who2());
            return;
        }
        Ears.Sound thunder = who.ears().take2(now2, z2 -> Boom.thunder(z2, now2));
        if (thunder == null) {
            this.move2 = Move.READY;
            return;
        }
        this.thunder(who, thunder.thisName((RegistryEntry.Reference<GameEvent>)GameEvent.EXPLODE) ? Lines.BLAST : Lines.LIGHTNING, thunder.where(), thunder.who2());
    }

    @Override
    public void tick(BoryaEntity who) {
        long now2 = who.getEntityWorld().getTime();
        if (this.tnt != null && this.tnt.isAlive()) {
            this.where = this.tnt.getPos();
        }
        switch (this.move2.ordinal()) {
            case 8: 
            case 9: 
            case 10: 
            case 11: 
            case 12: {
                if (!this.bang(who, now2)) break;
                return;
            }
            default: {
                this.stillThunder(who, now2);
            }
        }
        switch (this.move2.ordinal()) {
            case 0: {
                this.say(who);
                break;
            }
            case 1: {
                if (--this.wait2 > 0) break;
                PlayerEntity you = Boom.player(who);
                if (you != null) {
                    who.eyes().look2((Entity)you);
                }
                this.move2 = Move.ACTS_BRAVE_TOWARD_YOU_DAT;
                this.wait2 = 50;
                break;
            }
            case 2: {
                if (this.wait2 > 20 && (who.eyes().onPrepGoals() || this.wait2 == 21)) {
                    this.wait2 = 21;
                    who.eyes().antic(10, 1.0f + this.phrase.runThrough(0));
                    this.gaze = 10;
                }
                if (--this.wait2 > 0) break;
                this.say2(who, this.phrase, this.whySo);
                break;
            }
            case 3: {
                if (this.go2(who) && --this.wait2 > 0) break;
                this.became(who);
                who.sneaks(true);
                this.move2 = Move.HID_SID;
                this.wait2 = 600;
                break;
            }
            case 4: {
                PlayerEntity you = Boom.player(who);
                if (you != null && (double)you.distanceTo((Entity)who) <= 3.5) {
                    who.eyes().look2((Entity)you);
                    this.move2 = Move.HID_FOUND;
                    this.wait2 = 45;
                    return;
                }
                if (--this.wait2 > 0) break;
                who.sneaks(false);
                this.move2 = Move.READY;
                break;
            }
            case 5: {
                if (this.wait2 > 15 && (who.eyes().onPrepGoals() || this.wait2 == 16)) {
                    this.wait2 = 16;
                }
                if (--this.wait2 > 0) break;
                who.sneaks(false);
                this.finishedSaying(who, Lines.HID2, "спрятался от молнии, а ты подошёл");
                break;
            }
            case 6: {
                if (this.go2(who) && --this.wait2 > 0) break;
                this.became(who);
                who.eyes().look2(Vec3d.ofCenter((Vec3i)this.bed), false);
                who.eyes().antic(3, 3.0f);
                this.gaze = 3;
                this.move2 = Move.BY_BED;
                this.wait2 = 30;
                break;
            }
            case 7: {
                if (!who.eyes().onPrepGoals() && --this.wait2 > 0) break;
                this.finishedSaying(who, Lines.BED, "хотел спрятаться под кровать от молнии");
                break;
            }
            case 8: {
                if (!who.eyes().onPrepGoals() && --this.wait2 > 0) break;
                if (this.saw2(who)) {
                    this.noticed(who);
                    break;
                }
                this.move2 = Move.FUSE_BEHIND_WALL;
                break;
            }
            case 9: {
                who.eyes().look2(this.where, false);
                if (who.age % 40 == 0) {
                    who.eyes().antic(8, 2.5f);
                }
                if (!this.saw2(who)) break;
                this.noticed(who);
                break;
            }
            case 10: {
                who.eyes().look2(this.where, false);
                if (now2 - this.noticedIn < 2L) break;
                this.bySaw(who);
                break;
            }
            case 11: {
                if (this.go2(who) && --this.wait2 > 0) break;
                this.became(who);
                this.move2 = Move.FUSE_WAIT;
                break;
            }
            case 12: {
                who.eyes().look2(this.where, false);
                if (this.tnt != null && !this.tnt.removed) break;
                this.move2 = Move.HOLD_OUT;
                this.wait2 = 30;
                break;
            }
            case 13: {
                if (--this.wait2 > 0) break;
                if (this.setFire != null && this.setFire.isAlive()) {
                    who.eyes().look2((Entity)this.setFire);
                }
                this.move2 = Move.AFTER_TOWARD_YOU_DAT;
                this.wait2 = 30;
                break;
            }
            case 14: {
                if (!who.eyes().onPrepGoals() && --this.wait2 > 0) break;
                this.after(who, now2);
                break;
            }
            case 16: {
                if (--this.wait2 > 0) break;
                this.move2 = Move.READY;
                break;
            }
            case 15: {
                if (--this.wait2 > 0 && !Boom.dangerousNearby(who)) break;
                this.move2 = Move.READY;
                break;
            }
        }
    }

    static boolean dangerousNearby(BoryaEntity who) {
        Enemies enemy = who.enemy();
        PlayerEntity you = who.getEntityWorld().getClosestPlayer(who.getX(), who.getY(), who.getZ(), 16.0, who2 -> EntityPredicates.EXCEPT_SPECTATOR.test(who2) && who2.isAlive());
        return enemy.aim(who) != null || you != null && enemy.angryBy(you);
    }

    public static boolean lookOnPrepBlast(BoryaEntity who) {
        Task task = who.tasks().current();
        if (task instanceof Boom) {
            Boom task2 = (Boom)task;
            if (task2.move2 == Move.CREEPER_DASHED) {
                return true;
            }
        }
        return who.ears().exists(who.getEntityWorld().getTime(), z2 -> z2.thisName((RegistryEntry.Reference<GameEvent>)GameEvent.EXPLODE));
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
        return this.move2 == Move.READY;
    }

    private void reset() {
        this.move2 = Move.READY;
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
        return z2.thisName((RegistryEntry.Reference<GameEvent>)GameEvent.EXPLODE) && !Fight.waitBlast(z2.who2(), z2.whenName()) || z2.thisName((RegistryEntry.Reference<GameEvent>)GameEvent.LIGHTNING_STRIKE) && now2 - z2.whenName() >= 3L;
    }

    private void thunder(BoryaEntity who, Identifier kind, Vec3d where, Entity who2) {
        long now2 = who.getEntityWorld().getTime();
        this.kind = kind;
        this.where = where;
        Set<String> exists = this.situation(who, kind, where);
        boolean wait = who2 instanceof CreeperEntity && who.enemy().remembers(who2.getUuid());
        this.whySo = (Lines.BLAST.equals(kind) ? "рядом взорвалось" : "рядом ударила молния") + (wait ? ", крипер, которого видел" : "") + (exists.contains("рядом") ? ", совсем близко" : "") + (exists.contains("видел") ? ", прямо перед глазами" : "");
        Lines.Phrase phrase = null;
        if (!wait && who.said().may(kind, now2) && (phrase = Lines.aboutIt(kind, (Entity)who, who.met(), who.getEntityWorld().random, exists)).empty()) {
            phrase = null;
        }
        this.flinch(who, where, phrase);
        if (Lines.LIGHTNING.equals(kind) && Boom.nearest(who, where)) {
            this.jumpOff(who, where);
        }
        if (phrase == null) {
            who.diary().write(now2, "вздрогнул", Lines.BLAST.equals(kind) ? "от взрыва" : "от молнии", "", 1, this.name(), this.whySo);
            who.eyes().look2(where, false);
            this.move2 = wait ? Move.CREEPER_DASHED : Move.HOLD_OUT;
            this.wait2 = wait ? 60 : 30;
            McFriend.LOGGER.info("Боря: грохот — {} — вздрогнул молча{}", kind.getPath(), (wait ? ", смотрю, где рванул крипер" : ""));
            return;
        }
        who.said().willSay(kind, now2);
        who.met().met(kind);
        who.eyes().look2(where, false);
        if (phrase.actsBrave()) {
            this.phrase = phrase;
            who.eyes().antic(5, 3.0f);
            this.gaze = 5;
            this.move2 = Move.ACTS_BRAVE_LOOK;
            this.wait2 = 60;
            return;
        }
        this.say2(who, phrase, this.whySo);
    }

    private void flinch(BoryaEntity who, Vec3d where, Lines.Phrase phrase) {
        boolean owInRemark;
        who.eyes().flinch(where, 12);
        who.eyes().antic(5, 1.0f);
        this.gaze = 5;
        boolean bl = owInRemark = phrase != null && !phrase.piece2().isEmpty() && phrase.piece2().get(0).pause() == 0 && "урон".equals(phrase.piece2().get(0).voice());
        if (!owInRemark) {
            Sounds.ow((Entity)who);
        }
    }

    static void flinchBorya(BoryaEntity who, Vec3d where) {
        who.eyes().flinch(where, 12);
        who.eyes().antic(5, 1.0f);
        Sounds.ow((Entity)who);
        who.diary().write(who.getEntityWorld().getTime(), "вздрогнул", "от взрыва", "", 1, "враг атакует", "рядом взорвалось, в бою");
    }

    private void jumpOff(BoryaEntity who, Vec3d offFrom) {
        double awayZ;
        if (!who.isOnGround() || who.isTouchingWater() || who.isInLava()) {
            return;
        }
        double awayX = who.getX() - offFrom.x;
        double length = Math.hypot(awayX, awayZ = who.getZ() - offFrom.z);
        if (length < 0.01) {
            Vec3d gaze = who.getRotationVec(1.0f);
            awayX = -gaze.x;
            awayZ = -gaze.z;
            length = Math.max(0.01, Math.hypot(awayX, awayZ));
        }
        int x = MathHelper.floor((double)(who.getX() + (awayX /= length) * 1.6));
        int z = MathHelper.floor((double)(who.getZ() + (awayZ /= length) * 1.6));
        if (Spots.ground((BlockView)who.getEntityWorld(), x, z, who.getBlockPos().getY(), 1, 1, who.getHeight()) == null) {
            McFriend.LOGGER.info("Боря: грохот — отпрыгнуть некуда");
            return;
        }
        who.setVelocity(awayX * 0.28, 0.32, awayZ * 0.28);
        who.velocityDirty = true;
    }

    private void stillThunder(BoryaEntity who, long now2) {
        Ears.Sound more = who.ears().take2(now2, z2 -> Boom.thunder(z2, now2));
        if (more == null) {
            return;
        }
        who.eyes().flinch(more.where(), 12);
        Sounds.ow((Entity)who);
        if (!who.bubble().say()) {
            who.eyes().antic(5, 1.0f);
            this.gaze = 5;
        }
        if (more.thisName((RegistryEntry.Reference<GameEvent>)GameEvent.LIGHTNING_STRIKE) && Boom.nearest(who, more.where()) && this.stands()) {
            this.jumpOff(who, more.where());
        }
    }

    private static boolean nearest(BoryaEntity who, Vec3d where) {
        return who.getPos().distanceTo(where) <= 16.0;
    }

    private boolean stands() {
        return switch (this.move2.ordinal()) {
            case 0, 1, 2, 7, 13, 14, 15, 16 -> true;
            default -> false;
        };
    }

    private Set<String> situation(BoryaEntity who, Identifier kind, Vec3d where) {
        HashSet<String> exists = new HashSet<String>();
        if (who.getPos().distanceTo(where) <= 16.0) {
            exists.add("близко");
        }
        if (Lines.LIGHTNING.equals(kind)) {
            if (who.getPos().distanceTo(where) <= 6.0) {
                exists.add("рядом");
            }
            if (Sights.sawPoint((Entity)who, where)) {
                exists.add("видел");
            }
        }
        if (Boom.byRiver(who)) {
            exists.add("у реки");
        }
        this.bed = Boom.bed(who);
        exists.add(this.bed != null ? "есть кровать" : "нет кровати");
        World world = who.getEntityWorld();
        if (world instanceof ServerWorld) {
            ServerWorld world3 = (ServerWorld)world;
            exists.add(Where.underRoof(world3, who.getBlockPos()) ? "под крышей" : "не под крышей");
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
        World world3 = who.getEntityWorld();
        BlockPos.Mutable cell = new BlockPos.Mutable();
        for (int dx = -16; dx <= 16; dx += 2) {
            for (int dz = -16; dz <= 16; dz += 2) {
                int z;
                int x = who.getBlockPos().getX() + dx;
                if (!world3.isChunkLoaded(x >> 4, (z = who.getBlockPos().getZ() + dz) >> 4)) continue;
                cell.set(x, world3.getTopY(Heightmap.Type.WORLD_SURFACE, x, z) - 1, z);
                if (!world3.getFluidState((BlockPos)cell).isIn(FluidTags.WATER) || world3.getBiome((BlockPos)cell).getCategory() != Biome.Category.RIVER) continue;
                return true;
            }
        }
        return false;
    }

    private static BlockPos bed(BoryaEntity who) {
        BlockPos where = who.getBlockPos();
        BlockPos nearest2 = null;
        double nearest = Double.MAX_VALUE;
        for (BlockPos cell : BlockPos.iterate((BlockPos)where.add(-12, -3, -12), (BlockPos)where.add(12, 3, 12))) {
            double far;
            if (!(who.getEntityWorld().getBlockState(cell).getBlock() instanceof BedBlock) || !((far = cell.getSquaredDistance((Vec3i)where)) < nearest)) continue;
            nearest = far;
            nearest2 = cell.toImmutable();
        }
        return nearest2;
    }

    private void say2(BoryaEntity who, Lines.Phrase phrase, String whySo) {
        long now2 = who.getEntityWorld().getTime();
        this.phrase = phrase;
        this.piece3 = -1;
        this.say = 0;
        this.onPrepYouDat = false;
        this.move2 = Move.SAY;
        who.bubble().say2(phrase, this);
        this.faceSkinOnPrepAll(who, phrase, 0);
        who.diary().write(now2, phrase.youDat() ? "сказал игроку" : "сказал про грохот", "«" + phrase.text() + "»", "", 1, this.name(), whySo);
        McFriend.LOGGER.info("Боря: грохот — «{}» ({})", phrase.text(), whySo);
    }

    private void finishedSaying(BoryaEntity who, Identifier what, String whySo) {
        long now2 = who.getEntityWorld().getTime();
        Lines.Phrase phrase = Lines.aboutIt(what, (Entity)who, who.met(), who.getEntityWorld().random);
        if (phrase.empty()) {
            this.move2 = Move.HOLD_OUT;
            this.wait2 = 30;
            return;
        }
        who.said().willSay(what, now2);
        who.met().met(what);
        this.say2(who, phrase, whySo);
        this.phrase = new Lines.Phrase(phrase.piece2(), phrase.gaze(), phrase.voice());
    }

    private void say(BoryaEntity who) {
        ++this.say;
        this.faceSkinAlongPiece(who);
        if (!this.onPrepYouDat && this.phrase.youDat() && this.setFire == null && this.say >= 12 && (who.eyes().onPrepGoals() || this.say >= 40)) {
            PlayerEntity you = Boom.player(who);
            if (you != null) {
                who.eyes().look2((Entity)you);
            }
            this.onPrepYouDat = true;
        }
        if (who.bubble().say()) {
            return;
        }
        if (this.phrase.hid()) {
            this.hid(who);
        } else if (this.phrase.underBed() && this.bed != null) {
            this.towardBed(who);
        } else {
            this.move2 = Move.HOLD_OUT;
            this.wait2 = 30;
        }
    }

    private void faceSkinAlongPiece(BoryaEntity who) {
        int now2;
        int n = now2 = who.bubble().whose() == this ? who.bubble().piece3() : -1;
        if (this.phrase == null || now2 < 0 || now2 == this.piece3) {
            return;
        }
        this.piece3 = now2;
        if (now2 < this.phrase.piece2().size() && this.phrase.piece2().get(now2).blink2()) {
            who.eyes().blinkNow();
        }
        if (this.phrase.gazePiece(now2) == this.gaze) {
            return;
        }
        this.faceSkinOnPrepAll(who, this.phrase, now2);
    }

    private void faceSkinOnPrepAll(BoryaEntity who, Lines.Phrase phrase, int with) {
        int faceSkin = phrase.gazePiece(with);
        if (faceSkin == 0) {
            this.gaze = faceSkin;
            return;
        }
        if (who.eyes().anticNow() == faceSkin) {
            who.eyes().extend(faceSkin, phrase.hold(with));
        } else {
            who.eyes().antic(faceSkin, phrase.hold(with));
        }
        this.gaze = faceSkin;
    }

    private void hid(BoryaEntity who) {
        BlockPos whereTo = this.foundSheltered(who);
        if (whereTo == null) {
            whereTo = this.sheltered2;
        }
        this.move2 = Move.HID_RUN;
        this.wait2 = 120;
        if (whereTo == null) {
            this.trip = -1;
            return;
        }
        who.withoutShovel(true);
        who.runsAway(true);
        who.eyes().release2();
        who.WalkTo(whereTo);
        this.trip = who.trip();
    }

    private BlockPos foundSheltered(BoryaEntity who) {
        Spots.Columns columns = Spots.of(who.getEntityWorld());
        PlayerEntity you = Boom.player(who);
        if (you == null) {
            return null;
        }
        double offFromYouDat = Math.atan2(who.getZ() - you.getZ(), who.getX() - you.getX());
        for (int far = 2; far <= 10; ++far) {
            for (int step2 = 0; step2 < 24; ++step2) {
                BlockPos cell;
                int z;
                double corner2 = offFromYouDat + Math.toRadians(15.0 * (double)((step2 + 1) / 2) * (double)(step2 % 2 == 0 ? 1 : -1));
                int x = MathHelper.floor((double)(who.getX() + Math.cos(corner2) * (double)far));
                if (!columns.loaded(x, z = MathHelper.floor((double)(who.getZ() + Math.sin(corner2) * (double)far))) || (cell = Spots.ground((BlockView)who.getEntityWorld(), x, z, who.getBlockPos().getY(), 3, 3, who.getHeight())) == null || Sights.sawFromThere((Entity)who, cell, (Entity)you) || Boom.underRain(who, cell)) continue;
                return cell;
            }
        }
        return null;
    }

    private static boolean underRain(BoryaEntity who, BlockPos cell) {
        World world3 = who.getEntityWorld();
        return Weather.falls(world3, cell) == Biome.Precipitation.RAIN || Weather.falls(world3, cell.up()) == Biome.Precipitation.RAIN;
    }

    private void towardBed(BoryaEntity who) {
        this.move2 = Move.TOWARD_BED;
        this.wait2 = 120;
        BlockPos nearby = null;
        for (Direction sides : Direction.Type.HORIZONTAL) {
            BlockPos cell = Spots.ground((BlockView)who.getEntityWorld(), this.bed.getX() + sides.getOffsetX(), this.bed.getZ() + sides.getOffsetZ(), this.bed.getY(), 2, 2, who.getHeight());
            if (cell == null) continue;
            nearby = cell;
            break;
        }
        if (nearby == null) {
            this.trip = -1;
            return;
        }
        who.runsAway(true);
        who.WalkTo(nearby);
        this.trip = who.trip();
    }

    private static TntEntity ourFuse(BoryaEntity who, Ears.Sound z2) {
        Entity entity;
        if (!z2.thisName((RegistryEntry.Reference<GameEvent>)GameEvent.PRIME_FUSE) || !((entity = z2.who2()) instanceof PlayerEntity)) {
            return null;
        }
        PlayerEntity player = (PlayerEntity)entity;
        List<TntEntity> nearby = who.getEntityWorld().getEntitiesByClass(TntEntity.class, new Box(new BlockPos(z2.where())).expand(1.5), tnt -> tnt.isAlive() && tnt.getCausingEntity() == player);
        for (TntEntity tnt2 : nearby) {
            if (!((double)tnt2.distanceTo((Entity)who) <= 8.0)) continue;
            return tnt2;
        }
        return null;
    }

    private void fuse(BoryaEntity who, TntEntity tnt, PlayerEntity setFire) {
        this.tnt = tnt;
        this.setFire = setFire;
        this.where = tnt.getPos();
        this.kind = Lines.FUSE;
        if (this.saw2(who)) {
            this.noticed(who);
            return;
        }
        who.eyes().flinch(this.where, 24);
        who.eyes().look2(this.where, false);
        who.eyes().antic(8, 2.5f);
        this.gaze = 8;
        this.move2 = Move.FUSE_LISTEN;
        this.wait2 = 24;
        McFriend.LOGGER.info("Боря: грохот — шипит за спиной, поворачиваюсь");
    }

    private boolean saw2(BoryaEntity who) {
        return this.tnt != null && this.tnt.isAlive() && Sights.sawParts((Entity)who, (Entity)this.tnt);
    }

    private void noticed(BoryaEntity who) {
        who.eyes().look2(this.where, false);
        this.move2 = Move.FUSE_NOTICED;
        this.noticedIn = who.getEntityWorld().getTime();
    }

    private void bySaw(BoryaEntity who) {
        Lines.Phrase scream;
        long now2 = who.getEntityWorld().getTime();
        this.whySo = "игрок поджёг динамит рядом со мной";
        Sounds.ow((Entity)who);
        who.eyes().flinch(this.where, 6);
        who.eyes().antic(5, 2.0f);
        this.gaze = 5;
        who.diary().write(now2, "игрок поджёг динамит", "увидел горящий динамит и убежал", "", 1, this.name(), this.whySo);
        if (who.said().may(Lines.FUSE, now2) && !(scream = Lines.aboutIt(Lines.FUSE, (Entity)who, who.met(), who.getEntityWorld().random)).empty()) {
            who.said().willSay(Lines.FUSE, now2);
            who.met().met(Lines.FUSE);
            who.bubble().say2(scream, this);
            this.faceSkinOnPrepAll(who, scream, 0);
            who.diary().write(now2, scream.youDat() ? "сказал игроку" : "сказал про грохот", "«" + scream.text() + "»", "", 1, this.name(), this.whySo);
            McFriend.LOGGER.info("Боря: грохот — динамит! «{}»", scream.text());
        }
        BlockPos whereTo = this.away(who);
        this.wait2 = 120;
        if (whereTo == null) {
            McFriend.LOGGER.info("Боря: грохот — бежать от динамита некуда");
            this.move2 = Move.FUSE_WAIT;
            return;
        }
        who.withoutShovel(true);
        who.runsAway(true);
        who.eyes().release2();
        who.WalkTo(whereTo);
        this.trip = who.trip();
        this.move2 = Move.FUSE_RUN;
    }

    private BlockPos away(BoryaEntity who) {
        BlockPos whereTo = this.away(who, 15.0, 20.0);
        return whereTo != null ? whereTo : this.away(who, 9.0, 13.0);
    }

    private BlockPos away(BoryaEntity who, double offFromTnt, double toTnt) {
        double awayZ;
        Random lot = who.getEntityWorld().random;
        Spots.Columns columns = Spots.of(who.getEntityWorld());
        double awayX = who.getX() - this.where.x;
        double away = Math.hypot(awayX, awayZ = who.getZ() - this.where.z) < 0.01 ? lot.nextDouble() * Math.PI * 2.0 : Math.atan2(awayZ, awayX);
        BlockPos best = null;
        double better = 0.0;
        for (int attempt = 0; attempt < 24; ++attempt) {
            double fromThere;
            BlockPos cell;
            int z;
            double corner2 = away + (lot.nextDouble() - 0.5) * Math.PI;
            double far = offFromTnt + lot.nextDouble() * (toTnt - offFromTnt);
            int x = MathHelper.floor((double)(this.where.x + Math.cos(corner2) * far));
            if (!columns.loaded(x, z = MathHelper.floor((double)(this.where.z + Math.sin(corner2) * far))) || (cell = Spots.ground((BlockView)who.getEntityWorld(), x, z, who.getBlockPos().getY(), 3, 3, who.getHeight())) == null || !((fromThere = Vec3d.ofBottomCenter((Vec3i)cell).distanceTo(this.where)) >= offFromTnt)) continue;
            double path = cell.getSquaredDistance(who.getBlockPos());
            if (best != null && !(path < better)) continue;
            best = cell;
            better = path;
        }
        return best;
    }

    private boolean bang(BoryaEntity who, long now2) {
        Ears.Sound bang = who.ears().take2(now2, z2 -> z2.thisName((RegistryEntry.Reference<GameEvent>)GameEvent.EXPLODE) && z2.where().distanceTo(this.where) < 3.0);
        if (bang == null) {
            return false;
        }
        if (this.move2 == Move.FUSE_LISTEN || this.move2 == Move.FUSE_BEHIND_WALL || this.move2 == Move.FUSE_NOTICED) {
            this.tnt = null;
            this.setFire = null;
            this.thunder(who, Lines.BLAST, bang.where(), null);
            return true;
        }
        if (this.go2(who)) {
            who.stop();
        }
        this.became(who);
        Sounds.ow((Entity)who);
        who.eyes().flinch(bang.where(), 12);
        who.eyes().antic(5, 1.0f);
        who.eyes().look2(bang.where(), false);
        this.gaze = 5;
        this.where = bang.where();
        this.move2 = Move.AFTER_BLAST;
        this.wait2 = 30;
        return true;
    }

    private void after(BoryaEntity who, long now2) {
        if (!who.said().may(Lines.AFTER_FUSE, now2)) {
            this.pinch(who);
            return;
        }
        Lines.Phrase phrase = Lines.aboutIt(Lines.AFTER_FUSE, (Entity)who, who.met(), who.getEntityWorld().random);
        if (phrase.empty()) {
            this.pinch(who);
            return;
        }
        who.said().willSay(Lines.AFTER_FUSE, now2);
        who.met().met(Lines.AFTER_FUSE);
        this.say2(who, phrase, "игрок поджёг динамит рядом со мной");
    }

    private void pinch(BoryaEntity who) {
        who.eyes().antic(3, 2.0f);
        this.gaze = 3;
        Sounds.voice((Entity)who, "злой");
        this.move2 = Move.HOLD_OUT;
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

    static PlayerEntity player(BoryaEntity who) {
        return who.getEntityWorld().getClosestPlayer(who.getX(), who.getY(), who.getZ(), 64.0, who2 -> EntityPredicates.EXCEPT_SPECTATOR.test(who2) && who2.isAlive());
    }

    public String move2() {
        return this.move2.name();
    }

    public Lines.Phrase phrase() {
        return this.phrase;
    }

    public Identifier kind() {
        return this.kind;
    }

    static boolean burns(Entity who2) {
        TntEntity tnt;
        return who2 instanceof TntEntity && (tnt = (TntEntity)who2).isAlive();
    }

    private static enum Move {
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

        private Move(String word) {
            this.word = word;
        }
    }
}

