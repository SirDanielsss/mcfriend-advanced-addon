package net.donila.friend.talk;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.mind.Settings;
import net.donila.friend.nodes.Action;
import net.donila.friend.nodes.Run;
import net.donila.friend.nodes.Step;
import net.donila.friend.task.Gaze;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

public final class TalkAction implements Action {
    static final double HEARING = 32.0;
    static final double FETCH_FROM = 16.0;
    static final int WALK_GIVE_UP = 200;
    static final int LOOK_EVERY = 5;
    static final double REAIM = 1.5;
    private final String name;
    private final String task;
    private final List<String> answers;
    private final boolean wait;
    private final int seconds;
    private final boolean looking;
    private final int held;
    private Talk.Line line;
    private Player to;
    private int said;
    private ItemEntity fetching;
    private Vec3 aimedAt = Vec3.ZERO;
    private int trip = -1;
    private int walked;
    private int nextLook;
    private final Set<ItemEntity> refused = new HashSet<>();
    private Object gaze;

    public TalkAction(String name, String task, List<String> answers, boolean wait, int seconds, boolean looking, int held) {
        this.name = name;
        this.task = task;
        this.answers = List.copyOf(answers);
        this.wait = wait;
        this.seconds = seconds;
        this.looking = looking;
        this.held = held;
    }

    private int pause() {
        return this.held > 0 ? this.held : Settings.get().talkPause();
    }

    @Override
    public Step start(Run run) {
        BoryaEntity who = run.who();
        this.to = run.player() != null ? run.player() : who.level().getNearestPlayer(who, 32.0);
        this.said = who.tickCount;
        if (this.to instanceof ServerPlayer player) {
            this.line = Talk.begin(
                who, player, this.name, this.task, this.answers, this.wait, this.seconds, who.switched("говорить через ЛЛМ"), who.tasks().current()
            );
            this.watch(who);
            return this.line.answer() == null ? Step.RUNNING : this.step(run);
        } else {
            this.line = null;
            return Step.done(this.wait ? "молчит" : "");
        }
    }

    @Override
    public Step tick(Run run) {
        return this.line == null ? Step.done(this.wait ? "молчит" : "") : this.step(run);
    }

    private Step step(Run run) {
        BoryaEntity who = run.who();
        String answer = this.line.answer();
        if (answer == null) {
            this.fetch(who);
            return Step.RUNNING;
        }

        if (!this.wait && who.tickCount - this.said < this.pause()) {
            this.watch(who);
            return Step.RUNNING;
        }

        this.halt(who);
        this.notLook(who);
        if ("дал вещь".equals(answer)) {
            run.gift(this.line.given(), this.line.giver());
        }

        return Step.done(answer);
    }

    private void fetch(BoryaEntity who) {
        if (this.wait && this.line.wantsGift) {
            if (this.fetching != null && !alive(this.fetching)) {
                this.giveUp(who, "вещь пропала");
            }

            if (this.fetching == null) {
                if (who.tickCount < this.nextLook) {
                    this.watch(who);
                    return;
                }

                this.nextLook = who.tickCount + 5;
                this.fetching = this.thrown(who);
                if (this.fetching == null) {
                    this.watch(who);
                    return;
                }

                this.trip = -1;
                this.walked = 0;
                McFriend.LOGGER.info("Боря: «{}» — за брошенным: {}", this.name, this.fetching.getItem().getHoverName().getString());
            }

            if (this.looking) {
                Gaze.eye3(who, this.fetching);
                this.gaze = this.fetching;
            }

            Talk.hold(this.line);
            if (this.within(who, this.fetching)) {
                this.halt(who);
            } else if (!this.mine(who)) {
                if (this.trip >= 0) {
                    this.giveUp(who, "ноги встали, а до вещи не добрались");
                } else {
                    this.aim(who);
                }
            } else if (++this.walked > 200) {
                this.giveUp(who, "иду слишком долго");
            } else {
                if (who.tickCount >= this.nextLook) {
                    this.nextLook = who.tickCount + 5;
                    if (this.fetching.position().distanceToSqr(this.aimedAt) > 2.25) {
                        this.aim(who);
                    }
                }
            }
        } else {
            this.watch(who);
        }
    }

    private ItemEntity thrown(BoryaEntity who) {
        if (this.to == null) {
            return null;
        }

        ItemEntity best = null;
        double closest = 256.0;

        for (ItemEntity dropped : who.level().getEntitiesOfClass(ItemEntity.class, who.getBoundingBox().inflate(16.0, 8.0, 16.0))) {
            if (alive(dropped) && !this.refused.contains(dropped) && dropped.getOwner() == this.to) {
                double away = who.distanceToSqr(dropped);
                if (away < closest) {
                    closest = away;
                    best = dropped;
                }
            }
        }

        return best;
    }

    private void aim(BoryaEntity who) {
        who.sendTo(this.fetching.blockPosition());
        this.aimedAt = this.fetching.position();
        this.trip = who.trip();
        this.walked = 0;
        this.nextLook = who.tickCount + 5;
    }

    private void giveUp(BoryaEntity who, String why) {
        if (this.fetching != null) {
            this.refused.add(this.fetching);
            McFriend.LOGGER.info("Боря: «{}» — за брошенным не пошёл: {}", this.name, why);
        }

        this.halt(who);
        this.fetching = null;
    }

    private void halt(BoryaEntity who) {
        if (this.mine(who)) {
            who.stop();
        }

        this.trip = -1;
    }

    private void watch(BoryaEntity who) {
        if (this.looking && this.to != null && this.to.isAlive()) {
            Gaze.eye3(who, this.to);
            this.gaze = this.to;
        }
    }

    private void notLook(BoryaEntity who) {
        Gaze.release2(who, this.gaze);
        this.gaze = null;
    }

    private boolean mine(BoryaEntity who) {
        return this.trip >= 0 && who.trip() == this.trip;
    }

    private boolean within(BoryaEntity who, ItemEntity what) {
        double reach = Settings.get().pickupReach();
        return who.getBoundingBox().inflate(reach, 0.5, reach).intersects(what.getBoundingBox());
    }

    private static boolean alive(ItemEntity what) {
        return what.isAlive() && !what.isRemoved();
    }

    @Override
    public void stop(Run run) {
        this.halt(run.who());
        this.notLook(run.who());
        this.fetching = null;
        this.refused.clear();
        Talk.cancel(this.line);
        this.line = null;
    }

    @Override
    public String doing() {
        if (this.fetching != null) {
            return "идёт за брошенным";
        } else {
            return this.wait ? "ждёт ответа" : "говорит";
        }
    }

    @Override
    public boolean gazes() {
        return this.looking;
    }
}
