package net.donila.friend.task;

import net.minecraft.world.entity.player.Player;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Set;
import net.donila.friend.McFriend;
import net.donila.friend.module.FriendModules;
import net.donila.friend.module.recovery.RecoveryTask;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.talk.Lines;
import net.donila.friend.talk.Remark;
import net.donila.friend.nodes.built.Built;

public final class Tasks {
    private static final int BROKEN_TICKS = 600;
    static final Set<String> OFF = Set.of("Поесть");
    private final List<Task> all;
    private final DeliverCarcass carcasses = new DeliverCarcass();
    private Task current;
    private Task pushesOut;
    private int broken;
    private final Idle boatIdle = new Idle(true, 50.0F);
    private int boatTalkIn = -1;

    private Tasks(List<Task> tasks) {
        this.all = new ArrayList<>(tasks);
        this.all.add(0, this.carcasses);
        this.all.sort(Comparator.comparingInt(Task::rank).reversed());
    }

    public static void registerIntegrations() {
        FogRetreat.register();
    }

    public static Tasks forBorya(HomeBuilding building) {
        List<Task> tasks = new ArrayList<>(
            List.of(
                new Fallen(),
                new Faint(),
                new GoesOut(),
                new Fight(),
                new Foe(),
                new WalledIn(),
                new LeadHome(),
                new RecoveryTask(),
                new MinePrep(),
                building,
                new Unload(),
                new WalkHome(),
                new FogRetreat(),
                new LearnsToDig(),
                new PickaxeGrief(),
                new NewPickaxe(),
                new OreForYou(),
                new GiveItem(),
                new AfterSleep(),
                new GivesWay(),
                new Flower(),
                new ShowsOre(),
                new PicksUpOre(),
                new Mines(),
                new Listens(),
                new GivesOre(),
                new LooksOver(),
                new PlaysWithCrystals(),
                new Berries(),
                new HoldsFish(),
                new ForGift(),
                new Received(),
                new BringBack(),
                new Tool(),
                new HoldsValuable(),
                new Eat(),
                new AsksForPiece(),
                new AsksIntoMine(),
                new AsksByDay(),
                new AsksByNight(),
                new Follow(),
                new Boom(),
                new Ashore(),
                new Fear(),
                new Sleep(),
                new Pickup(),
                new BedCarry(),
                new Grumble(),
                new Tell(),
                new Hide(),
                new Wood(),
                new HimselfIntoMine(),
                new Afar(),
                new Dismantle(),
                new Unloading(),
                new OreIntoChest(),
                new ForSaplings(),
                new PlantsGrove(),
                new SaplingsIntoChest(),
                new Farming(),
                new Husbandry(),
                new DigsStone(),
                new Blocks(),
                new MakesThings(),
                new HomeIdle(),
                new AtEntrance(),
                new NothingToDo()
            )
        );

        for (Task drawn : Built.all()) {
            if (!OFF.contains(drawn.name())) {
                tasks.add(drawn);
            }
        }

        return new Tasks(tasks);
    }

    public boolean withoutDoes() {
        return this.current == null
            || this.current instanceof Follow
            || this.current instanceof NothingToDo
            || this.current instanceof HomeIdle
            || this.current instanceof AtEntrance
            || this.current instanceof Blocks;
    }

    public boolean standsBehindByYou(BoryaEntity who) {
        return this.current instanceof Follow behind && behind.standsNearby(who);
    }

    public boolean leadInTunnel(BoryaEntity who) {
        return this.current instanceof Follow behind && behind.leadInTunnel(who);
    }

    public boolean behindByYou() {
        return this.current instanceof Follow;
    }

    public boolean reservesCarcass(net.minecraft.world.item.ItemStack stack) {
        return this.carcasses.reserves(stack);
    }

    public void saveCarcasses(net.minecraft.nbt.CompoundTag tag) {
        this.carcasses.save(tag);
    }

    public void loadCarcasses(net.minecraft.nbt.CompoundTag tag) {
        this.carcasses.load(tag);
    }

    public Player boatCompanion() {
        return this.current instanceof Follow follow ? follow.boatCompanion() : null;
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
            this.broken--;
        } else {
            try {
                if (FriendModules.ridingWithPlayer(who)) {
                    this.stepInBoat(who);
                } else {
                    this.boatTalkIn = -1;
                    this.step(who);
                }
            } catch (RuntimeException fault) {
                this.fault(who, fault);
            }
        }
    }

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
                && who.getVehicle().getPassengers().stream().anyMatch(passenger -> passenger instanceof Player)
                && Remark.say2(who, Lines.THOUGHT, null)) {
            this.boatTalkIn = 3600;
        }
    }

    private void step(BoryaEntity who) {
        if (who.ordered()) {
            this.drop(who, "приказ человека", true);
        } else if (who.fleeing()) {
            this.drop(who, "жар — отходит", true);
        } else if (who.getsOut()) {
            this.drop(who, "застрял — выбирается", true);
        } else {
            Task ended = null;
            if (this.current != null && this.current.done(who)) {
                ended = this.current;
                this.drop(who, "кончилось само", false);
                who.freed();
            }

            for (Task task : this.all) {
                if (this.current != null && task.rank() <= this.current.rank()) {
                    break;
                }

                if (task != ended && task.claims(who)) {
                    if (this.current != null && this.current.hold2(who) && task.rank() < 60) {
                        break;
                    }

                    this.pushesOut = task;

                    try {
                        this.drop(who, "важнее «" + task.name() + "»", true);
                    } finally {
                        this.pushesOut = null;
                    }

                    this.current = task;
                    McFriend.LOGGER.info("Боря: взялся за «{}»", task.name());
                    task.begin(who);
                    break;
                }
            }

            if (this.current != null) {
                this.current.tick(who);
            }
        }
    }

    public void interrupted(BoryaEntity who, String why) {
        try {
            this.drop(who, why, true);
        } catch (RuntimeException fault) {
            this.fault(who, fault);
        }
    }

    private void drop(BoryaEntity who, String why, boolean interrupted) {
        if (this.current != null) {
            Task was = this.current;
            this.current = null;
            McFriend.LOGGER.info("Боря: бросил «{}» — {}", was.name(), why);
            if (interrupted && (!(was instanceof Foe) || !(this.pushesOut instanceof Fight))) {
                who.bubble().breakOff(was);
            }

            was.end(who);
        }
    }

    private void fault(BoryaEntity who, RuntimeException fault) {
        Task was = this.current;
        this.current = null;
        this.broken = 600;
        McFriend.LOGGER.error("Боря: ДЕЛО УПАЛО{} — дела стоят {} с", new Object[]{was == null ? "" : " в «" + was.name() + "»", 30, fault});
        if (was != null) {
            who.bubble().breakOff(was);

            try {
                was.end(who);
            } catch (RuntimeException again) {
                McFriend.LOGGER.error("Боря: и убрать за делом не вышло", again);
            }
        }
    }
}
