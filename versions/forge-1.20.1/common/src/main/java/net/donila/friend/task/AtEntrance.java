package net.donila.friend.task;

import java.util.List;
import net.donila.friend.McFriend;
import net.donila.friend.diary.Where;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.meter.Tiredness;
import net.donila.friend.move.Route;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.phys.Vec3;

public final class AtEntrance implements Task {
    static final int RANK = 0;
    static final double AROUND = 12.0;
    private static final double STEPPED_TO = 6.0;
    private static final int STANDS_OFF_FROM = 100;
    private static final int STANDS_TO = 400;
    private final Survey inspects = new Survey();
    private int trip = -1;
    private long standsTo;
    private long goNotEarly;
    private int notLeftPlace;
    private String makes = "";
    public static volatile boolean WITHOUT_BUILDING;
    static final double GO_AROUND_IN = 2.5;
    static final double GO_AROUND_STILL = 12.0;
    private boolean building;
    private boolean measure;

    @Override
    public String name() {
        return "ждёт у входа";
    }

    @Override
    public int rank() {
        return 0;
    }

    @Override
    public String doing() {
        return this.makes;
    }

    @Override
    public boolean claims(BoryaEntity who) {
        return who.mine().waitEntrance(who) && !who.isSleeping() && !who.inFaint();
    }

    @Override
    public void begin(BoryaEntity who) {
        this.trip = -1;
        this.standsTo = 0L;
        this.goNotEarly = 0L;
        this.notLeftPlace = 0;
        this.makes = "";
        this.building = false;
        this.measure = false;
        McFriend.LOGGER.info("Боря: ты внизу — жду у входа {}", who.mine().entrance().toShortString());
    }

    @Override
    public void tick(BoryaEntity who) {
        BlockPos entrance = who.mine().entrance();
        if (entrance != null && who.level() instanceof ServerLevel world3) {
            boolean go2 = this.trip >= 0 && who.trip() == this.trip;
            double offFromEntrance = Math.hypot(who.getX() - entrance.getX() - 0.5, who.getZ() - entrance.getZ() - 0.5);
            if (!(offFromEntrance > 6.0) && !Where.inMine(world3, who.blockPosition())) {
                this.notLeftPlace = 0;
                this.building = false;
                if (!go2) {
                    this.makes = "ждёт";
                    this.inspects.tick(who);
                    if (world3.getGameTime() >= this.standsTo) {
                        who.hurry(false);
                        who.swimming(false);
                        who.building3(false);
                        BlockPos whereTo = Spots.wander(world3, Spots.of(world3), who, Vec3.atBottomCenterOf(entrance), 4.0, 12.0, 12.0, 16, 6);
                        if (whereTo != null && world3.getGameTime() >= this.goNotEarly && !Where.inMine(world3, whereTo) && who.sendTo(whereTo)) {
                            this.trip = who.trip();
                            this.inspects.reset(who);
                            this.makes = "бродит у входа";
                            this.goNotEarly = world3.getGameTime() + 40L;
                        }

                        this.standsTo = world3.getGameTime() + 100L + who.getRandom().nextInt(300);
                    }
                }
            } else if (world3.getGameTime() % 20L == 0L && this.notLeftPlace > 1 && Where.inMine(world3, who.blockPosition()) && Teleport.up(who, entrance)) {
                this.trip = -1;
                this.notLeftPlace = 0;
            } else {
                if (!go2 && world3.getGameTime() >= this.goNotEarly) {
                    if (this.trip >= 0) {
                        this.notLeftPlace++;
                    }

                    who.hurry(true);
                    who.swimming(!Tiredness.tired(who));
                    who.building3(this.building && who.existsThanBuilding());
                    this.trip = who.sendTo(entrance) ? who.trip() : -1;
                    this.measure = false;
                    if (this.trip < 0) {
                        this.notLeftPlace++;
                    }

                    this.goNotEarly = world3.getGameTime() + (this.notLeftPlace > 1 ? 200 : 40);
                    this.makes = this.notLeftPlace > 1 ? "не может дойти ко входу" : "идёт ко входу";
                } else if (go2 && !this.measure && !this.building && !WITHOUT_BUILDING && !who.searchRoad()) {
                    this.measure2(who, entrance);
                }
            }
        }
    }

    @Override
    public void end(BoryaEntity who) {
        if (this.trip >= 0 && who.trip() == this.trip) {
            who.stop();
        }

        who.hurry(false);
        who.swimming(false);
        who.building3(false);
        this.inspects.reset(who);
        this.trip = -1;
    }

    private void measure2(BoryaEntity who, BlockPos entrance) {
        Route road = who.getRoute();
        if (road != null && !road.isEmpty()) {
            this.measure = true;
            if (who.existsThanBuilding()) {
                List<BlockPos> cell2 = road.positions();
                double onFoot = 0.0;

                for (int i = 1; i < cell2.size(); i++) {
                    onFoot += Math.sqrt(cell2.get(i).distSqr((Vec3i)cell2.get(i - 1)));
                }

                onFoot += Math.sqrt(cell2.get(cell2.size() - 1).distSqr(entrance));
                double straight = Math.sqrt(who.blockPosition().distSqr(entrance));
                if (!(onFoot <= straight * 2.5 + 12.0)) {
                    this.building = true;
                    who.building3(true);
                    this.trip = who.sendTo(entrance) ? who.trip() : -1;
                    McFriend.LOGGER
                        .info(
                            "Боря: ко входу {} пешком {} бл в обход, по прямой {} — лезу напрямик, блоки ставлю, как за тобой; я в {}",
                            new Object[]{entrance.toShortString(), Math.round(onFoot), Math.round(straight), who.blockPosition().toShortString()}
                        );
                }
            }
        }
    }

    @Override
    public boolean done(BoryaEntity who) {
        return !this.claims(who);
    }
}
