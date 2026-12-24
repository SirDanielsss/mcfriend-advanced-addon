/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.talk;
import net.donila.friend.shim.ItemOwner;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.mind.Settings;
import net.donila.friend.nodes.Action;
import net.donila.friend.nodes.Run;
import net.donila.friend.nodes.Step;
import net.donila.friend.talk.Talk;
import net.donila.friend.task.Gaze;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.math.Vec3d;

public final class TalkAction
implements Action {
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
    private PlayerEntity to;
    private int said;
    private ItemEntity fetching;
    private Vec3d aimedAt = Vec3d.ZERO;
    private int trip = -1;
    private int walked;
    private int nextLook;
    private final Set<ItemEntity> refused = new HashSet<ItemEntity>();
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
        this.to = run.player() != null ? run.player() : who.getEntityWorld().getClosestPlayer((Entity)who, 32.0);
        this.said = who.age;
        PlayerEntity playerEntity = this.to;
        if (!(playerEntity instanceof ServerPlayerEntity)) {
            this.line = null;
            return Step.done(this.wait ? "молчит" : "");
        }
        ServerPlayerEntity player = (ServerPlayerEntity)playerEntity;
        this.line = Talk.begin(who, player, this.name, this.task, this.answers, this.wait, this.seconds, who.switched("говорить через ЛЛМ"), who.tasks().current());
        this.watch(who);
        return this.line.answer() == null ? Step.RUNNING : this.step(run);
    }

    @Override
    public Step tick(Run run) {
        if (this.line == null) {
            return Step.done(this.wait ? "молчит" : "");
        }
        return this.step(run);
    }

    private Step step(Run run) {
        BoryaEntity who = run.who();
        String answer = this.line.answer();
        if (answer == null) {
            this.fetch(who);
            return Step.RUNNING;
        }
        if (!this.wait && who.age - this.said < this.pause()) {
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
        if (!this.wait || !this.line.wantsGift) {
            this.watch(who);
            return;
        }
        if (this.fetching != null && !TalkAction.alive(this.fetching)) {
            this.giveUp(who, "вещь пропала");
        }
        if (this.fetching == null) {
            if (who.age < this.nextLook) {
                this.watch(who);
                return;
            }
            this.nextLook = who.age + 5;
            this.fetching = this.thrown(who);
            if (this.fetching == null) {
                this.watch(who);
                return;
            }
            this.trip = -1;
            this.walked = 0;
            McFriend.LOGGER.info("Боря: «{}» — за брошенным: {}", this.name, this.fetching.getStack().getName().getString());
        }
        if (this.looking) {
            Gaze.eye3(who, (Entity)this.fetching);
            this.gaze = this.fetching;
        }
        Talk.hold(this.line);
        if (this.within(who, this.fetching)) {
            this.halt(who);
            return;
        }
        if (!this.mine(who)) {
            if (this.trip >= 0) {
                this.giveUp(who, "ноги встали, а до вещи не добрались");
            } else {
                this.aim(who);
            }
            return;
        }
        if (++this.walked > 200) {
            this.giveUp(who, "иду слишком долго");
            return;
        }
        if (who.age >= this.nextLook) {
            this.nextLook = who.age + 5;
            if (this.fetching.getPos().squaredDistanceTo(this.aimedAt) > 2.25) {
                this.aim(who);
            }
        }
    }

    private ItemEntity thrown(BoryaEntity who) {
        if (this.to == null) {
            return null;
        }
        ItemEntity best = null;
        double closest = 256.0;
        for (ItemEntity dropped : who.getEntityWorld().getNonSpectatingEntities(ItemEntity.class, who.getBoundingBox().expand(16.0, 8.0, 16.0))) {
            double away;
            if (!TalkAction.alive(dropped) || this.refused.contains(dropped) || ItemOwner.of(dropped) != this.to || !((away = who.squaredDistanceTo((Entity)dropped)) < closest)) continue;
            closest = away;
            best = dropped;
        }
        return best;
    }

    private void aim(BoryaEntity who) {
        who.WalkTo(this.fetching.getBlockPos());
        this.aimedAt = this.fetching.getPos();
        this.trip = who.trip();
        this.walked = 0;
        this.nextLook = who.age + 5;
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
            Gaze.eye3(who, (Entity)this.to);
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
        return who.getBoundingBox().expand(reach, 0.5, reach).intersects(what.getBoundingBox());
    }

    private static boolean alive(ItemEntity what) {
        return what.isAlive() && !what.removed;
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
        }
        return this.wait ? "ждёт ответа" : "говорит";
    }

    @Override
    public boolean gazes() {
        return this.looking;
    }
}

