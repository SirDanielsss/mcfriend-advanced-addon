package net.donila.friend.task;

import java.util.Set;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.meter.Tiredness;
import net.donila.friend.talk.Lines;
import net.donila.friend.talk.Remark;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;

public final class TiredTalk {
    public static final double YAWNS = 5.0;
    static final double NEARBY = 16.0;
    static final int MORNING_ACROSS_PREP = 100;
    static final int MORNING_SCATTER = 100;
    private ResourceLocation morningKind;
    private long morningIn;

    public void morning(BoryaEntity who, ResourceLocation kind) {
        long now2 = who.level().getGameTime();
        this.morningKind = kind;
        this.morningIn = now2 + 100L + who.getRandom().nextInt(101);
        if (Lines.NOT_SLEPT_WELL.equals(kind)) {
            who.said().willSay(Lines.TIRED2, now2);
        }
    }

    private void morningSay(BoryaEntity who) {
        ResourceLocation kind = this.morningKind;
        this.morningKind = null;
        Task task2 = who.tasks().current();
        if (!who.isSleeping()
            && !who.inFaint()
            && !(task2 instanceof Boom)
            && !(task2 instanceof Fear)
            && !(task2 instanceof Foe)
            && !(task2 instanceof Fight)
            && !(task2 instanceof Fallen)) {
            Remark.say2(who, kind, null);
        }
    }

    public void tick(BoryaEntity who) {
        if (this.morningKind != null && who.level().getGameTime() >= this.morningIn) {
            this.morningSay(who);
        }

        if (who.tickCount % 20 == 0 && !who.isSleeping() && !who.inFaint() && !(who.meters().value("энергия") >= 5.0) && !who.bubble().say()) {
            Task task2 = who.tasks().current();
            if (!(task2 instanceof Boom)
                && !(task2 instanceof Fear)
                && !(task2 instanceof Tell)
                && !(task2 instanceof Ashore)
                && !(task2 instanceof Faint)
                && !(task2 instanceof Foe)
                && !(task2 instanceof Fallen)) {
                double strength = who.meters().value("энергия");
                if (!who.isInWater() || !(strength <= 1.0) || !this.inPlace(who, Lines.IN_WATER_WITHOUT_STRENGTH)) {
                    if (!(task2 instanceof Sleep)) {
                        if (who.switched("ходить за мной")
                            || !(who.level() instanceof ServerLevel world0 && Sleep.nights(world0) && Sleep.whereToLieDown(world0, who) != null)) {
                            if (!Tiredness.withoutStrength(who)
                                || !who.mine().locked()
                                || !(
                                    who.level() instanceof ServerLevel worldSh
                                        && worldSh.getNearestPlayer(who, 16.0) != null
                                        && Sleep.bedInMine(worldSh, who) == null
                                        && this.inPlace(who, Lines.MINE_WITHOUT_STRENGTH)
                                )) {
                                if (!Tiredness.tired(who)
                                    || who.mine().locked()
                                    || !(
                                        who.level() instanceof ServerLevel world3
                                            && world3.getNearestPlayer(who, 16.0) != null
                                            && Sleep.whereToLieDown(world3, who) == null
                                            && this.inPlace(
                                                who,
                                                who.home().home() == null ? Lines.NO_HOME : Lines.NO_BED,
                                                Sleep.homeVeryFar(who) ? Set.of("дом далеко") : Set.of("кровати нет")
                                            )
                                    )) {
                                    if (Tiredness.tired(who) && who.switched("ходить за мной")) {
                                        if (who.level() instanceof ServerLevel world32 && world32.getNearestPlayer(who, 16.0) != null) {
                                            this.inPlace(who, Lines.TIRED_BEHIND_BY_YOU);
                                        }
                                    } else if (who.waitNightsBy() == null
                                        || !(
                                            who.level() instanceof ServerLevel world22
                                                && world22.getNearestPlayer(who, 16.0) != null
                                                && this.inPlace(who, Lines.WAIT_NIGHTS)
                                        )) {
                                        Remark.say2(who, Lines.TIRED2, this);
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    private boolean inPlace(BoryaEntity who, ResourceLocation kind) {
        return this.inPlace(who, kind, Set.of());
    }

    private boolean inPlace(BoryaEntity who, ResourceLocation kind, Set<String> exists) {
        if (!Remark.say2(who, kind, this, exists)) {
            return false;
        }

        who.said().willSay(Lines.TIRED2, who.level().getGameTime());
        return true;
    }
}
