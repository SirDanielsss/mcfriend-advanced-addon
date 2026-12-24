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
import net.minecraft.core.BlockPos;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.FenceGateBlock;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap.Types;

public final class BedShelter {
    static final int FAR = 50;
    static final int BEHIND_TICK = 400;
    static final int DOWN = 12;
    static final int ALONG_HEIGHT = 24;
    static final int PATH = 8;
    static final int NEARBY_WITH_FAILURE = 3;
    private BedShelter.Step step2 = BedShelter.Step.NOT_SEARCH;
    private BlockPos fromWhere;
    private HomeMemory.Home home;
    private int ringShape2;
    private int inRingShape;
    private final List<BedShelter.Place> candidate = new ArrayList<>();
    private final List<BlockPos> failure2 = new ArrayList<>();
    private Thinker road;
    private BedShelter.Place tryName2;
    private BedShelter.Place found2;
    private int path;
    private int pillar;
    private String result = "";

    BedShelter.Place place3() {
        return this.step2 == BedShelter.Step.FOUND ? this.found2 : null;
    }

    boolean no() {
        return this.step2 == BedShelter.Step.NO;
    }

    String result() {
        return this.result;
    }

    void search(BoryaEntity who, BlockPos fromWhere, Set<BlockPos> except) {
        this.throwName2();
        this.fromWhere = fromWhere.immutable();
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
        this.step2 = BedShelter.Step.RING_SHAPE;
    }

    void throwName2() {
        if (this.road != null) {
            this.road.drop();
            this.road = null;
        }

        this.step2 = BedShelter.Step.NOT_SEARCH;
    }

    void tick(BoryaEntity who) {
        if (who.level() instanceof ServerLevel world3) {
            switch (this.step2) {
                case RING_SHAPE:
                    this.ringShape(who, world3);
                    break;
                case PATH:
                    this.waitRoad(who);
            }
        }
    }

    private void ringShape(BoryaEntity who, ServerLevel world3) {
        int remained = 400;

        while (remained > 0) {
            if (this.ringShape2 > 50) {
                this.candidate.sort(Comparator.<BedShelter.Place, Boolean>comparing(mX -> !mX.inHome()).thenComparingDouble(BedShelter.Place::far));
                this.next(who);
                return;
            }

            int r = this.ringShape2;

            int length;
            for (length = r == 0 ? 1 : 8 * r; this.inRingShape < length && remained > 0; remained--) {
                int[] dxz = onPrepRingShape(r, this.inRingShape);
                if (dxz[0] * dxz[0] + dxz[1] * dxz[1] <= 2500) {
                    this.pillar++;
                    BedShelter.Place m = this.inPillar(world3, this.fromWhere.getX() + dxz[0], this.fromWhere.getZ() + dxz[1], who.getBbHeight());
                    if (m != null) {
                        this.candidate.add(m);
                    }
                }

                this.inRingShape++;
            }

            if (this.inRingShape < length) {
                return;
            }

            this.ringShape2++;
            this.inRingShape = 0;
        }
    }

    private static int[] onPrepRingShape(int r, int i) {
        if (r == 0) {
            return new int[]{0, 0};
        }

        int sides = 2 * r;
        int facet = i / sides;
        int step2 = i % sides;

        return switch (facet) {
            case 0 -> new int[]{-r + step2, -r};
            case 1 -> new int[]{r, -r + step2};
            case 2 -> new int[]{r - step2, r};
            default -> new int[]{-r, r - step2};
        };
    }

    private BedShelter.Place inPillar(ServerLevel world3, int x, int z, double growth) {
        if (!world3.hasChunk(x >> 4, z >> 4)) {
            return null;
        }

        int top = world3.getHeight(Types.MOTION_BLOCKING_NO_LEAVES, x, z);
        int lower = Math.max(top - 12, this.fromWhere.getY() - 24);
        MutableBlockPos where = new MutableBlockPos();

        for (int y = Math.min(top, this.fromWhere.getY() + 24); y >= lower; y--) {
            where.set(x, y, z);
            if (!(where.distSqr(this.fromWhere) > 2500.0)) {
                BedShelter.Place m = place3(world3, where.immutable(), growth, this.home, this.fromWhere);
                if (m != null) {
                    return m;
                }
            }
        }

        return null;
    }

    static BedShelter.Place place3(ServerLevel world3, BlockPos head, double growth, HomeMemory.Home home, BlockPos fromWhere) {
        if (!cell(world3, head)) {
            return null;
        }

        BedShelter.Place onPrepBed = null;

        for (Direction look3 : net.minecraft.core.Direction.Plane.HORIZONTAL) {
            BlockPos gettingUp = fit(world3, head, look3, growth);
            if (gettingUp != null) {
                BedShelter.Place m = new BedShelter.Place(
                    head, look3, gettingUp, home != null && BoryaBed.inHome(home, head), Math.sqrt(head.distSqr(fromWhere))
                );
                if (!gettingUp.equals(head)) {
                    return m;
                }

                if (onPrepBed == null) {
                    onPrepBed = m;
                }
            }
        }

        return onPrepBed;
    }

    public static BlockPos fit(ServerLevel world3, BlockPos head, Direction look3, double growth) {
        BlockPos feet = head.relative(look3.getOpposite());
        if (cell(world3, head) && cell(world3, feet)) {
            for (BlockPos half : new BlockPos[]{head, feet}) {
                for (Direction d : net.minecraft.core.Direction.Plane.HORIZONTAL) {
                    BlockPos nearby = half.relative(d);
                    if (!nearby.equals(head) && !nearby.equals(feet) && world3.getFluidState(nearby).isEmpty() && Terrain.standable(world3, nearby, growth)) {
                        return nearby.immutable();
                    }
                }
            }

            return empty(world3, head.above()) && empty(world3, head.above(2)) ? head.immutable() : null;
        } else {
            return null;
        }
    }

    static boolean cell(ServerLevel world3, BlockPos toward) {
        BlockState s = world3.getBlockState(toward);
        if (s.getFluidState().isEmpty() && !s.is(BlockTags.FIRE) && (s.isAir() || s.canBeReplaced())) {
            BlockPos under = toward.below();
            return !world3.getBlockState(under).isFaceSturdy(world3, under, Direction.UP) ? false : underRoof(world3, toward) && !byDoor(world3, toward);
        } else {
            return false;
        }
    }

    static boolean underRoof(ServerLevel world3, BlockPos toward) {
        return world3.getHeightmapPos(Types.MOTION_BLOCKING, toward).getY() > toward.getY() + 1;
    }

    private static boolean byDoor(ServerLevel world3, BlockPos toward) {
        for (Direction d : net.minecraft.core.Direction.Plane.HORIZONTAL) {
            BlockState s = world3.getBlockState(toward.relative(d));
            if (s.getBlock() instanceof DoorBlock || s.getBlock() instanceof FenceGateBlock || s.getBlock() instanceof TrapDoorBlock) {
                return true;
            }
        }

        return false;
    }

    private static boolean empty(ServerLevel world3, BlockPos toward) {
        return world3.getBlockState(toward).getCollisionShape(world3, toward).isEmpty() && world3.getFluidState(toward).isEmpty();
    }

    private void next(BoryaEntity who) {
        this.candidate.removeIf(m -> this.byFailure(m.head()));
        if (this.candidate.isEmpty()) {
            this.ended(String.format(Locale.ROOT, "под крышей мест нет до %d бл, столбов %d, путей %d", 50, this.pillar, this.path));
        } else if (this.path >= 8) {
            this.ended(String.format(Locale.ROOT, "до %d ближних не дойти, столбов %d", this.path, this.pillar));
        } else {
            this.tryName2 = this.candidate.remove(0);
            this.path++;
            this.road = Thinker.start(who.level(), who.blockPosition(), this.tryName2.gettingUp(), who.body(), 0.0, false);
            this.step2 = BedShelter.Step.PATH;
        }
    }

    private void waitRoad(BoryaEntity who) {
        if (this.road != null && this.road.ready()) {
            Route answer = this.road.answer();
            this.road = null;
            if (answer.reached()) {
                this.found2 = this.tryName2;
                this.step2 = BedShelter.Step.FOUND;
                McFriend.LOGGER.info("Боря: навес для кровати — {} (столбов {}, путей {})", new Object[]{this.found2.word(), this.pillar, this.path});
            } else {
                McFriend.LOGGER.info("Боря: навес для кровати {} — не дойти: {}", this.tryName2.head().toShortString(), answer.why());
                this.failure2.add(this.tryName2.head());
                this.next(who);
            }
        }
    }

    private boolean byFailure(BlockPos where) {
        for (BlockPos n2 : this.failure2) {
            if (n2.distManhattan(where) <= 3) {
                return true;
            }
        }

        return false;
    }

    private void ended(String whySo) {
        this.step2 = BedShelter.Step.NO;
        this.result = whySo;
        McFriend.LOGGER.info("Боря: навеса для кровати нет — {}", whySo);
    }

    record Place(BlockPos head, Direction look3, BlockPos gettingUp, boolean inHome, double far) {
        BlockPos feet() {
            return this.head.relative(this.look3.getOpposite());
        }

        String word() {
            return String.format(
                Locale.ROOT,
                "%s%s, %.0f бл от старой, встать %s",
                this.head.toShortString(),
                this.inHome ? " в доме" : "",
                this.far,
                this.gettingUp.equals(this.head) ? "на кровать" : "рядом"
            );
        }
    }

    private enum Step {
        NOT_SEARCH,
        RING_SHAPE,
        PATH,
        FOUND,
        NO;
    }
}
