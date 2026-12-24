/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.task;

import java.util.List;
import net.donila.friend.McFriend;
import net.donila.friend.diary.Where;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.meter.Tiredness;
import net.donila.friend.move.Route;
import net.donila.friend.task.Spots;
import net.donila.friend.task.Survey;
import net.donila.friend.task.Task;
import net.donila.friend.task.Teleport;
import net.minecraft.entity.Entity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.Vec3i;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;

public final class AtEntrance
implements Task {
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
        World world;
        BlockPos entrance = who.mine().entrance();
        if (entrance == null || !((world = who.getEntityWorld()) instanceof ServerWorld)) {
            return;
        }
        ServerWorld world3 = (ServerWorld)world;
        boolean go2 = this.trip >= 0 && who.trip() == this.trip;
        double offFromEntrance = Math.hypot(who.getX() - (double)entrance.getX() - 0.5, who.getZ() - (double)entrance.getZ() - 0.5);
        if (offFromEntrance > 6.0 || Where.inMine(world3, who.getBlockPos())) {
            if (world3.getTime() % 20L == 0L && this.notLeftPlace > 1 && Where.inMine(world3, who.getBlockPos()) && Teleport.up(who, entrance)) {
                this.trip = -1;
                this.notLeftPlace = 0;
                return;
            }
            if (!go2 && world3.getTime() >= this.goNotEarly) {
                if (this.trip >= 0) {
                    ++this.notLeftPlace;
                }
                who.hurry(true);
                who.swimming(!Tiredness.tired(who));
                who.building3(this.building && who.existsThanBuilding());
                this.trip = who.WalkTo(entrance) ? who.trip() : -1;
                this.measure = false;
                if (this.trip < 0) {
                    ++this.notLeftPlace;
                }
                this.goNotEarly = world3.getTime() + (long)(this.notLeftPlace > 1 ? 200 : 40);
                this.makes = this.notLeftPlace > 1 ? "не может дойти ко входу" : "идёт ко входу";
            } else if (!(!go2 || this.measure || this.building || WITHOUT_BUILDING || who.searchRoad())) {
                this.measure2(who, entrance);
            }
            return;
        }
        this.notLeftPlace = 0;
        this.building = false;
        if (go2) {
            return;
        }
        this.makes = "ждёт";
        this.inspects.tick(who);
        if (world3.getTime() < this.standsTo) {
            return;
        }
        who.hurry(false);
        who.swimming(false);
        who.building3(false);
        BlockPos whereTo = Spots.wander((BlockView)world3, Spots.of((World)world3), (Entity)who, Vec3d.ofBottomCenter((Vec3i)entrance), 4.0, 12.0, 12.0, 16, 6);
        if (whereTo != null && world3.getTime() >= this.goNotEarly && !Where.inMine(world3, whereTo) && who.WalkTo(whereTo)) {
            this.trip = who.trip();
            this.inspects.reset(who);
            this.makes = "бродит у входа";
            this.goNotEarly = world3.getTime() + 40L;
        }
        this.standsTo = world3.getTime() + 100L + (long)who.getEntityWorld().random.nextInt(300);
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
        double straight;
        Route road = who.getRoute();
        if (road == null || road.isEmpty()) {
            return;
        }
        this.measure = true;
        if (!who.existsThanBuilding()) {
            return;
        }
        List<BlockPos> cell2 = road.positions();
        double onFoot = 0.0;
        for (int i = 1; i < cell2.size(); ++i) {
            onFoot += Math.sqrt(cell2.get(i).getSquaredDistance((Vec3i)cell2.get(i - 1)));
        }
        if ((onFoot += Math.sqrt(cell2.get(cell2.size() - 1).getSquaredDistance((Vec3i)entrance))) <= (straight = Math.sqrt(who.getBlockPos().getSquaredDistance((Vec3i)entrance))) * 2.5 + 12.0) {
            return;
        }
        this.building = true;
        who.building3(true);
        this.trip = who.WalkTo(entrance) ? who.trip() : -1;
        McFriend.LOGGER.info("Боря: ко входу {} пешком {} бл в обход, по прямой {} — лезу напрямик, блоки ставлю, как за тобой; я в {}", new Object[]{entrance.toShortString(), Math.round(onFoot), Math.round(straight), who.getBlockPos().toShortString()});
    }

    @Override
    public boolean done(BoryaEntity who) {
        return !this.claims(who);
    }
}

