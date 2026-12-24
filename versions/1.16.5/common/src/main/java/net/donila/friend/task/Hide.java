/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.task;

import java.util.Locale;
import net.donila.friend.McFriend;
import net.donila.friend.diary.Diary;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.perception.Weather;
import net.donila.friend.task.Shelter;
import net.donila.friend.task.Task;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.predicate.entity.EntityPredicates;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3i;
import net.minecraft.world.World;

public final class Hide
implements Task {
    static final int RANK = 2;
    static final double NEARBY = 2.0;
    static final int STEPPED_TO = 2;
    static final double OFF_FROM_PLACE = 4.0;
    static final int GO = 1200;
    public static final String HID2 = "спрятался от дождя";
    private Shelter.Place place3;
    private int trip = -1;
    private int went;
    private boolean ended;
    private int steppedTo;
    static final double WITH_YOU_SHELTERED = 24.0;
    static final int DRY_AROUND = 4;

    @Override
    public String name() {
        return "укрыться";
    }

    @Override
    public int rank() {
        return 2;
    }

    @Override
    public String doing() {
        return this.place3 == null ? "" : "идёт в укрытие: " + this.place3.word();
    }

    public static boolean withByYouHid(BoryaEntity who) {
        if (!(who.switched("ходить за мной") && who.weather().outsideRain() && who.youStopped())) {
            return false;
        }
        PlayerEntity you = who.getEntityWorld().getClosestPlayer(who.getX(), who.getY(), who.getZ(), -1.0, who2 -> EntityPredicates.EXCEPT_SPECTATOR.test(who2) && who2.isAlive());
        if (you != null && Hide.dryTowardYou(who, you)) {
            return false;
        }
        if (who.weather().inSheltered()) {
            return you == null || Math.hypot(who.getX() - you.getX(), who.getZ() - you.getZ()) <= 24.0;
        }
        Shelter.Place m = who.sheltered2().place3();
        return m != null && you != null && m.kind() != Shelter.Kind.THERE && Math.hypot((double)m.where().getX() + 0.5 - you.getX(), (double)m.where().getZ() + 0.5 - you.getZ()) <= 24.0;
    }

    static boolean dryTowardYou(BoryaEntity who, PlayerEntity you) {
        World world3 = who.getEntityWorld();
        BlockPos there = you.getBlockPos().up();
        for (int dx = -4; dx <= 4; ++dx) {
            for (int dz = -4; dz <= 4; ++dz) {
                if (dx * dx + dz * dz > 16 || !world3.hasRain(there.add(dx, 0, dz))) continue;
                return false;
            }
        }
        return true;
    }

    @Override
    public boolean claims(BoryaEntity who) {
        Weather weather = who.weather();
        if (!weather.outsideRain() || who.ordered()) {
            return false;
        }
        if (who.inPathHome()) {
            return false;
        }
        if (who.switched("ходить за мной") && !Hide.withByYouHid(who)) {
            return false;
        }
        Shelter.Place m = who.sheltered2().place3();
        if (m == null || m.kind() == Shelter.Kind.THERE || Hide.steppedTo2(who, m.where())) {
            return false;
        }
        boolean home = m.kind() == Shelter.Kind.HOME || m.kind() == Shelter.Kind.HOME_BY_FURNACE;
        BlockPos hid2 = who.sheltered2().hid2();
        boolean notThere = hid2 == null || Math.sqrt(hid2.getSquaredDistance((Vec3i)m.where())) > 1.5;
        return !Hide.dry(who) || home && (notThere || Math.sqrt(who.getBlockPos().getSquaredDistance((Vec3i)m.where())) > 4.5);
    }

    @Override
    public void begin(BoryaEntity who) {
        this.place3 = who.sheltered2().place3();
        this.went = 0;
        this.ended = false;
        this.trip = -1;
        this.steppedTo = 0;
        if (this.place3 == null) {
            this.ended = true;
            return;
        }
        who.runsAway(true);
        who.withoutShovel(true);
        if (!who.WalkTo(this.place3.where())) {
            this.notSteppedTo(who, "ноги не взяли цель");
            return;
        }
        this.trip = who.trip();
        McFriend.LOGGER.info("Боря: иду в укрытие — {} ({})", this.place3.word(), this.place3.where().toShortString());
    }

    @Override
    public void tick(BoryaEntity who) {
        if (this.ended || this.place3 == null) {
            return;
        }
        if (!who.getEntityWorld().isRaining()) {
            if (this.go2(who)) {
                who.stop();
            }
            this.ended = true;
            McFriend.LOGGER.info("Боря: дождь кончился — в укрытие не бегу");
            return;
        }
        if (Hide.steppedTo2(who, this.place3.where())) {
            if (this.go2(who)) {
                who.stop();
            }
            this.steppedToHereTo(who);
            return;
        }
        if (!this.go2(who)) {
            double far = Math.sqrt(who.getBlockPos().getSquaredDistance((Vec3i)this.place3.where()));
            if (far <= 2.0 && this.steppedTo < 2 && who.WalkTo(this.place3.where())) {
                ++this.steppedTo;
                this.trip = who.trip();
                return;
            }
            if (far <= 2.0 && Hide.dry(who)) {
                this.steppedToHereTo(who);
                return;
            }
            this.notSteppedTo(who, String.format(Locale.ROOT, "ноги встали в %.1f бл от места", far));
            return;
        }
        if (++this.went > 1200) {
            who.stop();
            this.notSteppedTo(who, "за 60 с не дошёл");
        }
    }

    private void steppedToHereTo(BoryaEntity who) {
        this.ended = true;
        who.sheltered2().hid2(this.place3.where());
        who.aboutRain().hid2(who, this.place3.kind());
        who.diary().write(who.getEntityWorld().getTime(), HID2, this.place3.kind().word2, "", 1, "укрыться", who.weather().now2().what().word2);
        McFriend.LOGGER.info("Боря: спрятался от дождя — {}", this.place3.kind().word2);
    }

    private void notSteppedTo(BoryaEntity who, String whySo) {
        this.ended = true;
        McFriend.LOGGER.info("Боря: до укрытия не дошёл — {}", whySo);
        who.sheltered2().failure(who, this.place3.where());
    }

    @Override
    public void end(BoryaEntity who) {
        if (this.go2(who)) {
            who.stop();
        }
        who.runsAway(false);
        who.withoutShovel(false);
        this.trip = -1;
        this.place3 = null;
    }

    @Override
    public boolean done(BoryaEntity who) {
        return this.ended;
    }

    private boolean go2(BoryaEntity who) {
        return this.trip >= 0 && who.trip() == this.trip;
    }

    static boolean steppedTo2(BoryaEntity who, BlockPos where) {
        return who.getBlockPos().equals(where);
    }

    static boolean dry(BoryaEntity who) {
        ServerWorld world3;
        World world = who.getEntityWorld();
        return world instanceof ServerWorld && Shelter.dry(world3 = (ServerWorld)world, who.getBlockPos());
    }

    static {
        Diary.category2(HID2, Diary.Category.IMPRESSIONS);
    }
}

