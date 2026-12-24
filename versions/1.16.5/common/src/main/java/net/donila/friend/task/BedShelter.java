/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.task;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.home.BoryaBed;
import net.donila.friend.home.HomeMemory;
import net.donila.friend.move.Route;
import net.donila.friend.move.Terrain;
import net.donila.friend.move.Thinker;
import net.minecraft.block.BlockState;
import net.minecraft.block.DoorBlock;
import net.minecraft.block.FenceGateBlock;
import net.minecraft.block.TrapdoorBlock;
import net.minecraft.tag.BlockTags;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3i;
import net.minecraft.world.BlockView;
import net.minecraft.world.Heightmap;
import net.minecraft.world.World;

public final class BedShelter {
    static final int FAR = 50;
    static final int BEHIND_TICK = 400;
    static final int DOWN = 12;
    static final int ALONG_HEIGHT = 24;
    static final int PATH = 8;
    static final int NEARBY_WITH_FAILURE = 3;
    private Step step2 = Step.NOT_SEARCH;
    private BlockPos fromWhere;
    private HomeMemory.Home home;
    private int ringShape2;
    private int inRingShape;
    private final List<Place> candidate = new ArrayList<Place>();
    private final List<BlockPos> failure2 = new ArrayList<BlockPos>();
    private Thinker road;
    private Place tryName2;
    private Place found2;
    private int path;
    private int pillar;
    private String result = "";

    Place place3() {
        return this.step2 == Step.FOUND ? this.found2 : null;
    }

    boolean no() {
        return this.step2 == Step.NO;
    }

    String result() {
        return this.result;
    }

    void search(BoryaEntity who, BlockPos fromWhere, Set<BlockPos> except) {
        this.throwName2();
        this.fromWhere = fromWhere.toImmutable();
        this.home = who.home().home();
        this.ringShape2 = 0;
        this.inRingShape = 0;
        this.path = 0;
        this.pillar = 0;
        this.candidate.clear();
        this.failure2.clear();
        this.failure2.addAll(except);
        this.found2 = null;
        this.result = "";
        this.step2 = Step.RING_SHAPE;
    }

    void throwName2() {
        if (this.road != null) {
            this.road.drop();
            this.road = null;
        }
        this.step2 = Step.NOT_SEARCH;
    }

    void tick(BoryaEntity who) {
        World world = who.getEntityWorld();
        if (!(world instanceof ServerWorld)) {
            return;
        }
        ServerWorld world3 = (ServerWorld)world;
        switch (this.step2.ordinal()) {
            case 1: {
                this.ringShape(who, world3);
                break;
            }
            case 2: {
                this.waitRoad(who);
                break;
            }
        }
    }

    private void ringShape(BoryaEntity who, ServerWorld world3) {
        int remained = 400;
        while (remained > 0) {
            int length;
            if (this.ringShape2 > 50) {
                this.candidate.sort(Comparator.comparing((Place m) -> !m.inHome()).thenComparingDouble(Place::far));
                this.next(who);
                return;
            }
            int r = this.ringShape2;
            int n = length = r == 0 ? 1 : 8 * r;
            while (this.inRingShape < length && remained > 0) {
                int[] dxz = BedShelter.onPrepRingShape(r, this.inRingShape);
                if (dxz[0] * dxz[0] + dxz[1] * dxz[1] <= 2500) {
                    ++this.pillar;
                    Place m2 = this.inPillar(world3, this.fromWhere.getX() + dxz[0], this.fromWhere.getZ() + dxz[1], who.getHeight());
                    if (m2 != null) {
                        this.candidate.add(m2);
                    }
                }
                ++this.inRingShape;
                --remained;
            }
            if (this.inRingShape < length) {
                return;
            }
            ++this.ringShape2;
            this.inRingShape = 0;
        }
    }

    private static int[] onPrepRingShape(int r, int i) {
        int[] nArray;
        if (r == 0) {
            return new int[]{0, 0};
        }
        int sides = 2 * r;
        int facet = i / sides;
        int step2 = i % sides;
        switch (facet) {
            case 0: {
                int[] nArray2 = new int[2];
                nArray2[0] = -r + step2;
                nArray = nArray2;
                nArray2[1] = -r;
                break;
            }
            case 1: {
                int[] nArray3 = new int[2];
                nArray3[0] = r;
                nArray = nArray3;
                nArray3[1] = -r + step2;
                break;
            }
            case 2: {
                int[] nArray4 = new int[2];
                nArray4[0] = r - step2;
                nArray = nArray4;
                nArray4[1] = r;
                break;
            }
            default: {
                int[] nArray5 = new int[2];
                nArray5[0] = -r;
                nArray = nArray5;
                nArray5[1] = r - step2;
            }
        }
        return nArray;
    }

    private Place inPillar(ServerWorld world3, int x, int z, double growth) {
        if (!world3.isChunkLoaded(x >> 4, z >> 4)) {
            return null;
        }
        int top = world3.getTopY(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, x, z);
        int lower = Math.max(top - 12, this.fromWhere.getY() - 24);
        BlockPos.Mutable where = new BlockPos.Mutable();
        for (int y = Math.min(top, this.fromWhere.getY() + 24); y >= lower; --y) {
            Place m;
            where.set(x, y, z);
            if (where.getSquaredDistance((Vec3i)this.fromWhere) > 2500.0 || (m = BedShelter.place3(world3, where.toImmutable(), growth, this.home, this.fromWhere)) == null) continue;
            return m;
        }
        return null;
    }

    static Place place3(ServerWorld world3, BlockPos head, double growth, HomeMemory.Home home, BlockPos fromWhere) {
        if (!BedShelter.cell(world3, head)) {
            return null;
        }
        Place onPrepBed = null;
        for (Direction look3 : Direction.Type.HORIZONTAL) {
            BlockPos gettingUp = BedShelter.fit(world3, head, look3, growth);
            if (gettingUp == null) continue;
            Place m = new Place(head, look3, gettingUp, home != null && BoryaBed.inHome(home, head), Math.sqrt(head.getSquaredDistance((Vec3i)fromWhere)));
            if (!gettingUp.equals(head)) {
                return m;
            }
            if (onPrepBed != null) continue;
            onPrepBed = m;
        }
        return onPrepBed;
    }

    public static BlockPos fit(ServerWorld world3, BlockPos head, Direction look3, double growth) {
        BlockPos feet = head.offset(look3.getOpposite());
        if (!BedShelter.cell(world3, head) || !BedShelter.cell(world3, feet)) {
            return null;
        }
        for (BlockPos half : new BlockPos[]{head, feet}) {
            for (Direction d : Direction.Type.HORIZONTAL) {
                BlockPos nearby = half.offset(d);
                if (nearby.equals(head) || nearby.equals(feet) || !world3.getFluidState(nearby).isEmpty() || !Terrain.standable((BlockView)world3, nearby, growth)) continue;
                return nearby.toImmutable();
            }
        }
        if (BedShelter.empty(world3, head.up()) && BedShelter.empty(world3, head.up(2))) {
            return head.toImmutable();
        }
        return null;
    }

    static boolean cell(ServerWorld world3, BlockPos toward) {
        BlockState s = world3.getBlockState(toward);
        if (!s.getFluidState().isEmpty() || s.getBlock().isIn(BlockTags.FIRE) || !s.isAir() && !s.getMaterial().isReplaceable()) {
            return false;
        }
        BlockPos under = toward.down();
        if (!world3.getBlockState(under).isSideSolidFullSquare((BlockView)world3, under, Direction.UP)) {
            return false;
        }
        return BedShelter.underRoof(world3, toward) && !BedShelter.byDoor(world3, toward);
    }

    static boolean underRoof(ServerWorld world3, BlockPos toward) {
        return world3.getTopPosition(Heightmap.Type.MOTION_BLOCKING, toward).getY() > toward.getY() + 1;
    }

    private static boolean byDoor(ServerWorld world3, BlockPos toward) {
        for (Direction d : Direction.Type.HORIZONTAL) {
            BlockState s = world3.getBlockState(toward.offset(d));
            if (!(s.getBlock() instanceof DoorBlock) && !(s.getBlock() instanceof FenceGateBlock) && !(s.getBlock() instanceof TrapdoorBlock)) continue;
            return true;
        }
        return false;
    }

    private static boolean empty(ServerWorld world3, BlockPos toward) {
        return world3.getBlockState(toward).getCollisionShape((BlockView)world3, toward).isEmpty() && world3.getFluidState(toward).isEmpty();
    }

    private void next(BoryaEntity who) {
        this.candidate.removeIf(m -> this.byFailure(m.head()));
        if (this.candidate.isEmpty()) {
            this.ended(String.format(Locale.ROOT, "под крышей мест нет до %d бл, столбов %d, путей %d", 50, this.pillar, this.path));
            return;
        }
        if (this.path >= 8) {
            this.ended(String.format(Locale.ROOT, "до %d ближних не дойти, столбов %d", this.path, this.pillar));
            return;
        }
        this.tryName2 = this.candidate.remove(0);
        ++this.path;
        this.road = Thinker.start(who.getEntityWorld(), who.getBlockPos(), this.tryName2.gettingUp(), who.body(), 0.0, false);
        this.step2 = Step.PATH;
    }

    private void waitRoad(BoryaEntity who) {
        if (this.road == null || !this.road.ready()) {
            return;
        }
        Route answer = this.road.answer();
        this.road = null;
        if (answer.reached()) {
            this.found2 = this.tryName2;
            this.step2 = Step.FOUND;
            McFriend.LOGGER.info("Боря: навес для кровати — {} (столбов {}, путей {})", new Object[]{this.found2.word(), this.pillar, this.path});
            return;
        }
        McFriend.LOGGER.info("Боря: навес для кровати {} — не дойти: {}", this.tryName2.head().toShortString(), answer.why());
        this.failure2.add(this.tryName2.head());
        this.next(who);
    }

    private boolean byFailure(BlockPos where) {
        for (BlockPos n2 : this.failure2) {
            if (n2.getManhattanDistance((Vec3i)where) > 3) continue;
            return true;
        }
        return false;
    }

    private void ended(String whySo) {
        this.step2 = Step.NO;
        this.result = whySo;
        McFriend.LOGGER.info("Боря: навеса для кровати нет — {}", whySo);
    }

    private static enum Step {
        NOT_SEARCH,
        RING_SHAPE,
        PATH,
        FOUND,
        NO;

    }

    record Place(BlockPos head, Direction look3, BlockPos gettingUp, boolean inHome, double far) {
        BlockPos feet() {
            return this.head.offset(this.look3.getOpposite());
        }

        String word() {
            return String.format(Locale.ROOT, "%s%s, %.0f бл от старой, встать %s", this.head.toShortString(), this.inHome ? " в доме" : "", this.far, this.gettingUp.equals(this.head) ? "на кровать" : "рядом");
        }
    }
}

