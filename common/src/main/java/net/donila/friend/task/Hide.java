package net.donila.friend.task;

import java.util.Locale;
import net.donila.friend.McFriend;
import net.donila.friend.diary.Diary;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.module.Weather2Module;
import net.donila.friend.perception.Weather;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

public final class Hide implements Task {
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
        if (who.switched("ходить за мной") && who.weather().outsideRain() && who.youStopped()) {
            Player you = who.level()
                .getNearestPlayer(who.getX(), who.getY(), who.getZ(), -1.0, who2 -> EntitySelector.NO_SPECTATORS.test(who2) && who2.isAlive());
            if (you != null && dryTowardYou(who, you)) {
                return false;
            }

            if (who.weather().inSheltered()) {
                return you == null || Math.hypot(who.getX() - you.getX(), who.getZ() - you.getZ()) <= 24.0;
            }

            Shelter.Place m = who.sheltered2().place3();
            return m != null
                && you != null
                && m.kind() != Shelter.Kind.THERE
                && Math.hypot(m.where().getX() + 0.5 - you.getX(), m.where().getZ() + 0.5 - you.getZ()) <= 24.0;
        } else {
            return false;
        }
    }

    static boolean dryTowardYou(BoryaEntity who, Player you) {
        Level world3 = who.level();
        BlockPos there = you.blockPosition().above();

        for (int dx = -4; dx <= 4; dx++) {
            for (int dz = -4; dz <= 4; dz++) {
                if (dx * dx + dz * dz <= 16 && world3.isRainingAt(there.offset(dx, 0, dz))) {
                    return false;
                }
            }
        }

        return true;
    }

    @Override
    public boolean claims(BoryaEntity who) {
        Weather weather = who.weather();
        if (!weather.outsideRain() || who.ordered()) {
            return false;
        } else if (who.inPathHome()) {
            return false;
        } else if (who.switched("ходить за мной") && !withByYouHid(who)) {
            return false;
        } else {
            Shelter.Place m = who.sheltered2().place3();
            if (m != null && m.kind() != Shelter.Kind.THERE && !steppedTo2(who, m.where())) {
                boolean home = m.kind() == Shelter.Kind.HOME || m.kind() == Shelter.Kind.HOME_BY_FURNACE;
                BlockPos hid2 = who.sheltered2().hid2();
                boolean notThere = hid2 == null || Math.sqrt(hid2.distSqr(m.where())) > 1.5;
                return !dry(who) || home && (notThere || Math.sqrt(who.blockPosition().distSqr(m.where())) > 4.5);
            } else {
                return false;
            }
        }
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
        } else {
            who.runsAway(true);
            who.withoutShovel(true);
            if (!who.sendTo(this.place3.where())) {
                this.notSteppedTo(who, "ноги не взяли цель");
            } else {
                this.trip = who.trip();
                McFriend.LOGGER.info("Боря: иду в укрытие — {} ({})", this.place3.word(), this.place3.where().toShortString());
            }
        }
    }

    @Override
    public void tick(BoryaEntity who) {
        if (!this.ended && this.place3 != null) {
            if (!who.level().isRaining() && !Weather2Module.sheltering(who)) {
                if (this.go2(who)) {
                    who.stop();
                }

                this.ended = true;
                McFriend.LOGGER.info("Боря: дождь кончился — в укрытие не бегу");
            } else if (steppedTo2(who, this.place3.where())) {
                if (this.go2(who)) {
                    who.stop();
                }

                this.steppedToHereTo(who);
            } else if (!this.go2(who)) {
                double far = Math.sqrt(who.blockPosition().distSqr(this.place3.where()));
                if (far <= 2.0 && this.steppedTo < 2 && who.sendTo(this.place3.where())) {
                    this.steppedTo++;
                    this.trip = who.trip();
                } else if (far <= 2.0 && dry(who)) {
                    this.steppedToHereTo(who);
                } else {
                    this.notSteppedTo(who, String.format(Locale.ROOT, "ноги встали в %.1f бл от места", far));
                }
            } else {
                if (++this.went > 1200) {
                    who.stop();
                    this.notSteppedTo(who, "за 60 с не дошёл");
                }
            }
        }
    }

    private void steppedToHereTo(BoryaEntity who) {
        this.ended = true;
        who.sheltered2().hid2(this.place3.where());
        who.aboutRain().hid2(who, this.place3.kind());
        who.diary().write(who.level().getGameTime(), "спрятался от дождя", this.place3.kind().word2, "", 1, "укрыться", who.weather().now2().what().word2);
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
        return who.blockPosition().equals(where);
    }

    static boolean dry(BoryaEntity who) {
        return who.level() instanceof ServerLevel world3 && Shelter.dry(world3, who.blockPosition());
    }

    static {
        Diary.category2("спрятался от дождя", Diary.Category.IMPRESSIONS);
    }
}
