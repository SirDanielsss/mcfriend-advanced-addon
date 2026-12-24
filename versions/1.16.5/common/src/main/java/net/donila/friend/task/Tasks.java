/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.task;

import net.minecraft.entity.player.PlayerEntity;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import net.donila.friend.McFriend;
import net.donila.friend.module.FriendModules;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.talk.Lines;
import net.donila.friend.talk.Remark;
import net.donila.friend.task.Afar;
import net.donila.friend.task.Ashore;
import net.donila.friend.task.BedCarry;
import net.donila.friend.task.Boom;
import net.donila.friend.task.Faint;
import net.donila.friend.task.Fallen;
import net.donila.friend.task.Fear;
import net.donila.friend.task.Fight;
import net.donila.friend.task.Foe;
import net.donila.friend.task.Follow;
import net.donila.friend.task.Grumble;
import net.donila.friend.task.Hide;
import net.donila.friend.task.HomeIdle;
import net.donila.friend.task.NothingToDo;
import net.donila.friend.task.Pickup;
import net.donila.friend.task.Sleep;
import net.donila.friend.task.Task;
import net.donila.friend.task.Tell;
import net.donila.friend.task.Wood;
import net.donila.friend.task.Blocks;
import net.donila.friend.task.BringBack;
import net.donila.friend.task.PickaxeGrief;
import net.donila.friend.task.MakesThings;
import net.donila.friend.task.HoldsFish;
import net.donila.friend.task.HoldsValuable;
import net.donila.friend.task.Mines;
import net.donila.friend.task.WalkHome;
import net.donila.friend.task.ForGift;
import net.donila.friend.task.ForSaplings;
import net.donila.friend.task.WalledIn;
import net.donila.friend.task.PlaysWithCrystals;
import net.donila.friend.task.Tool;
import net.donila.friend.task.DigsStone;
import net.donila.friend.task.NewPickaxe;
import net.donila.friend.task.GivesOre;
import net.donila.friend.task.PicksUpOre;
import net.donila.friend.task.Eat;
import net.donila.friend.task.ShowsOre;
import net.donila.friend.task.Received;
import net.donila.friend.task.AfterSleep;
import net.donila.friend.task.Listens;
import net.donila.friend.task.AsksForPiece;
import net.donila.friend.task.AsksIntoMine;
import net.donila.friend.task.AsksByDay;
import net.donila.friend.task.AsksByNight;
import net.donila.friend.task.LooksOver;
import net.donila.friend.task.Unload;
import net.donila.friend.task.Unloading;
import net.donila.friend.task.Dismantle;
import net.donila.friend.task.OreIntoChest;
import net.donila.friend.task.OreForYou;
import net.donila.friend.task.PlantsGrove;
import net.donila.friend.task.SaplingsIntoChest;
import net.donila.friend.task.HimselfIntoMine;
import net.donila.friend.task.GoesOut;
import net.donila.friend.task.AtEntrance;
import net.donila.friend.task.GivesWay;
import net.donila.friend.task.LearnsToDig;
import net.donila.friend.task.Flower;
import net.donila.friend.task.Berries;

public final class Tasks {
    // Раньше один сбой в задаче парализовал Борю на 30 секунд — выглядело как «застрял».
    private static final int BROKEN_TICKS = 40;
    private final List<Task> all;
    private Task current;
    private Task pushesOut;
    private int broken;
    private final Idle boatIdle = new Idle(true, 50.0F);
    private int boatTalkIn = -1;

    private Tasks(List<Task> tasks) {
        this.all = new ArrayList<Task>(tasks);
        this.all.sort(Comparator.comparingInt(Task::rank).reversed());
    }

    public static Tasks forBorya(HomeBuilding building) {
        List<Task> tasks = new ArrayList<>(TaskRegistry.all());
        tasks.add(building);
        return new Tasks(tasks);
    }

    public boolean withoutDoes() {
        return this.current == null || this.current instanceof Follow || this.current instanceof NothingToDo || this.current instanceof HomeIdle || this.current instanceof AtEntrance || this.current instanceof Blocks;
    }

    public boolean standsBehindByYou(BoryaEntity who) {
        Follow behind;
        Task task = this.current;
        return task instanceof Follow && (behind = (Follow)task).standsNearby(who);
    }

    public boolean leadInTunnel(BoryaEntity who) {
        Follow behind;
        Task task = this.current;
        return task instanceof Follow && (behind = (Follow)task).leadInTunnel(who);
    }

    public boolean behindByYou() {
        return this.current instanceof Follow;
    }

    public PlayerEntity boatCompanion() {
        return this.current instanceof Follow ? ((Follow)this.current).boatCompanion() : null;
    }

    public Task current() {
        return this.current;
    }

    public Task pushesOut() {
        return this.pushesOut;
    }

    public String fromWhere() {
        if (this.current == null) {
            return null;
        }
        String where = this.current.fromWhere();
        return where != null ? where : this.current.getClass().getSimpleName() + ".claims";
    }

    public String now() {
        if (this.current == null) {
            return "—";
        }
        String doing = this.current.doing();
        return doing.isEmpty() ? this.current.name() : this.current.name() + " · " + doing;
    }

    public void tick(BoryaEntity who) {
        if (this.broken > 0) {
            --this.broken;
            return;
        }
        try {
            if (FriendModules.ridingWithPlayer(who)) {
                this.stepInBoat(who);
            } else {
                this.boatTalkIn = -1;
                this.step(who);
            }
        }
        catch (RuntimeException fault) {
            this.fault(who, fault);
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private void stepInBoat(BoryaEntity who) {
        if (this.boatTalkIn < 0) {
            this.boatIdle.halt();
            this.boatTalkIn = 40;
        }
        if (this.current instanceof Eat && ((Eat)this.current).eatingInPlace()) {
            if (this.current.done(who)) {
                this.drop(who, "закончил есть в лодке", false);
            } else {
                ((Eat)this.current).eatInPlace(who);
            }
            return;
        }

        this.drop(who, "едет в лодке", true);
        for (Task task : this.all) {
            if (task instanceof Eat && task.claims(who)) {
                this.current = task;
                task.begin(who);
                ((Eat)task).eatInPlace(who);
                return;
            }
        }

        if (who.inFaint() || who.isSleeping() || who.bubble().say()) return;
        this.boatIdle.tick(who, false);
        if (--this.boatTalkIn > 0) return;

        this.boatTalkIn = 20;
        if (!who.angry() && !who.enemy().alert()
                && who.getVehicle() != null
                && who.getVehicle().getPassengerList().stream().anyMatch(passenger -> passenger instanceof PlayerEntity)
                && Remark.say2(who, Lines.THOUGHT, null)) {
            this.boatTalkIn = 3600;
        }
    }

    private void step(BoryaEntity who) {
        if (who.ordered()) {
            this.drop(who, "приказ человека", true);
            return;
        }
        if (who.fleeing()) {
            this.drop(who, "жар — отходит", true);
            return;
        }
        if (who.getsOut()) {
            this.drop(who, "застрял — выбирается", true);
            return;
        }
        Task ended = null;
        if (this.current != null && this.current.done(who)) {
            ended = this.current;
            this.drop(who, "кончилось само", false);
            who.freed();
        }
        for (Task task : this.all) {
            if (this.current != null && task.rank() <= this.current.rank()) break;
            if (task == ended || !task.claims(who)) continue;
            if (this.current != null && this.current.hold2(who) && task.rank() < 60) break;
            this.pushesOut = task;
            try {
                this.drop(who, "важнее «" + task.name() + "»", true);
            }
            finally {
                this.pushesOut = null;
            }
            this.current = task;
            McFriend.LOGGER.info("Боря: взялся за «{}»", task.name());
            task.begin(who);
            break;
        }
        if (this.current != null) {
            this.current.tick(who);
        }
    }

    public void interrupted(BoryaEntity who, String why) {
        try {
            this.drop(who, why, true);
        }
        catch (RuntimeException fault) {
            this.fault(who, fault);
        }
    }

    private void drop(BoryaEntity who, String why, boolean interrupted) {
        if (this.current == null) {
            return;
        }
        Task was = this.current;
        this.current = null;
        McFriend.LOGGER.info("Боря: бросил «{}» — {}", was.name(), why);
        if (!(!interrupted || was instanceof Foe && this.pushesOut instanceof Fight)) {
            who.bubble().breakOff(was);
        }
        was.end(who);
    }

    private void fault(BoryaEntity who, RuntimeException fault) {
        Task was = this.current;
        this.current = null;
        this.broken = 600;
        McFriend.LOGGER.error("Боря: ДЕЛО УПАЛО{} — дела стоят {} с", new Object[]{was == null ? "" : " в «" + was.name() + "»", BROKEN_TICKS / 20, fault});
        if (was == null) {
            return;
        }
        who.bubble().breakOff(was);
        try {
            was.end(who);
        }
        catch (RuntimeException again) {
            McFriend.LOGGER.error("Боря: и убрать за делом не вышло", (Throwable)again);
        }
    }
}

