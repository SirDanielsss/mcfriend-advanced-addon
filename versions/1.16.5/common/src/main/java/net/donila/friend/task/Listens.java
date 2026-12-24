/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.task;

import java.util.Locale;
import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.move.Terrain;
import net.donila.friend.task.Gaze;
import net.donila.friend.task.Task;
import net.donila.friend.task.Underground;
import net.minecraft.entity.Entity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.Vec3i;
import net.minecraft.world.BlockView;

public final class Listens
implements Task {
    static final int RANK = 11;
    static final int LONG = 120;
    static final int FREEZES = 25;
    static final int LISTEN_OFF_FROM = 20;
    static final int LISTEN_TO = 40;
    private int sayIn;
    private boolean willSay;
    static final double YOU_I_WILL_GO = 0.6;
    static final double BETWEEN = 1.5;
    static final double HUDDLES = 1.2;
    private MobEntity mob;
    private Vec3d sound;
    private PlayerEntity you;
    private boolean notAfraid;
    private boolean ended;
    private int with;
    private Vec3d youWhere;
    private int youIWillGoIn;
    private int trip = -1;
    private boolean onPrepPlace;

    @Override
    public String name() {
        return "прислушивается";
    }

    @Override
    public String doing() {
        return this.notAfraid ? "встал между тобой и звуком" : "жмётся к тебе";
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
        return who.underGround().heard(who) != null;
    }

    @Override
    public void begin(BoryaEntity who) {
        this.mob = who.underGround().takeHeard();
        this.you = Underground.you(who);
        this.with = who.age;
        this.ended = this.mob == null || this.you == null;
        this.trip = -1;
        this.onPrepPlace = false;
        this.youIWillGoIn = -1;
        if (this.ended) {
            return;
        }
        who.underGround().listen(who, this.mob);
        who.enemy().lookedAround2(this.mob);
        this.sound = new Vec3d(this.mob.getX(), this.mob.getEyeY(), this.mob.getZ());
        this.notAfraid = Underground.notAfraid(who, this.mob);
        this.youWhere = this.you.getPos();
        who.stop();
        who.eyes().look2(this.sound, false);
        this.willSay = false;
        this.sayIn = this.with + 20 + who.getEntityWorld().random.nextInt(21);
        McFriend.LOGGER.info("Боря: под землёй слышу злого, не вижу — {} в {} бл: {}", new Object[]{this.mob.getType().getName().getString(), String.format(Locale.ROOT, "%.1f", Float.valueOf(this.mob.distanceTo((Entity)who))), this.notAfraid ? "встаю между тобой и звуком" : "жмусь к тебе"});
    }

    @Override
    public void tick(BoryaEntity who) {
        boolean iWillGo;
        if (this.ended || this.you == null) {
            return;
        }
        who.eyes().fight(this.notAfraid ? 10 : 15);
        Gaze.at((MobEntity)who, this.sound);
        boolean bl = iWillGo = this.you.getPos().distanceTo(this.youWhere) > 0.6;
        if (iWillGo && this.youIWillGoIn < 0) {
            this.youIWillGoIn = who.age;
        }
        if (!this.willSay && (who.age >= this.sayIn || this.youIWillGoIn >= 0 && who.age - this.youIWillGoIn >= 25)) {
            boolean said;
            this.willSay = true;
            long early = who.underGround().aboutItKindEarly(who, this.mob);
            boolean bl2 = said = early < 0L && Underground.sayAboutItAngry(who, this.mob, this, false, this.notAfraid);
            if (said) {
                who.underGround().aboutItKindWillSay(who, this.mob);
            }
            McFriend.LOGGER.info("Боря: дослушал — слышно злых, не видных: {}{}", who.enemy().listenUnseen(), said ? "" : (early >= 0L ? ", промолчал: про этот вид говорил " + early + " с назад" : ", промолчал"));
        }
        if (iWillGo) {
            if (who.age - this.youIWillGoIn >= 25) {
                this.ended = true;
            }
            return;
        }
        if (this.trip < 0 && !this.onPrepPlace && who.age - this.with >= 10) {
            BlockPos place3 = this.place3(who);
            if (place3 == null || who.getPos().distanceTo(Vec3d.ofBottomCenter((Vec3i)place3)) <= 0.8) {
                this.onPrepPlace = true;
            } else {
                who.WalkTo(place3);
                this.trip = who.trip();
            }
        }
    }

    private BlockPos place3(BoryaEntity who) {
        Vec3d tr = this.you.getPos();
        Vec3d towardSound = this.sound.subtract(tr).multiply(1.0, 0.0, 1.0);
        if (towardSound.length() < 0.001) {
            towardSound = who.getPos().subtract(tr).multiply(1.0, 0.0, 1.0);
        }
        if (towardSound.length() < 0.001) {
            return null;
        }
        Vec3d point = tr.add(towardSound.normalize().multiply(this.notAfraid ? 1.5 : -1.2));
        BlockPos ts = new BlockPos(point);
        BlockPos best = null;
        double nearest = Double.MAX_VALUE;
        for (int dx = -1; dx <= 1; ++dx) {
            for (int dy = -1; dy <= 1; ++dy) {
                for (int dz = -1; dz <= 1; ++dz) {
                    double far;
                    BlockPos toward = ts.add(dx, dy, dz);
                    if (toward.equals(this.you.getBlockPos()) || !Terrain.standable((BlockView)who.getEntityWorld(), toward, who.getHeight()) || !((far = Vec3d.ofBottomCenter((Vec3i)toward).squaredDistanceTo(point)) < nearest)) continue;
                    nearest = far;
                    best = toward;
                }
            }
        }
        return best;
    }

    @Override
    public boolean done(BoryaEntity who) {
        return this.ended || this.you == null || !this.you.isAlive() || this.mob == null || who.age - this.with > 120 || who.enemy().saw2(this.mob);
    }

    @Override
    public void end(BoryaEntity who) {
        if (this.trip >= 0 && who.trip() == this.trip) {
            who.stop();
        }
        if (this.sound != null) {
            Gaze.release2(who, this.sound);
        }
        this.mob = null;
        this.you = null;
        this.trip = -1;
    }
}

