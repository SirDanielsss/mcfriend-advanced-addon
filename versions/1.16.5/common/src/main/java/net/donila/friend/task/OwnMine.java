/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.task;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.talk.Lines;
import net.donila.friend.task.Wood;
import net.donila.friend.task.Underground;
import net.donila.friend.task.OreIntoChest;
import net.donila.friend.wheel.Wheel;
import net.minecraft.block.Blocks;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3i;
import net.minecraft.world.BlockView;
import net.minecraft.world.Heightmap;
import net.minecraft.world.World;

public final class OwnMine {
    public static final int BOTTOM = -58;
    public static final int NORM_OFF_FROM = 8;
    public static final int NORM_TO = 32;
    public static final long TRIP_NOT_LONG = 24000L;
    public static final int BELT = 3;
    public static final int KIND = Underground.Ore.values().length;
    public static final int[] FLOOR_N = new int[]{16, -16, -58};
    public static final int CORRIDOR = 64;
    public static final int BRANCH = 16;
    public static final int BETWEEN = 3;
    public static final int STOREY_STEP = 5;
    private static final int[][] SIDES = new int[][]{{1, 0}, {0, 1}, {-1, 0}, {0, -1}};
    private final Storey[] floorN = new Storey[]{new Storey(), new Storey(), new Storey()};
    private final Map<Long, Integer> move22 = new HashMap<Long, Integer>();
    private BlockPos entrance;
    private final List<BlockPos> step = new ArrayList<BlockPos>();
    private final Set<Long> floor22 = new HashSet<Long>();
    private final Set<Long> own = new HashSet<Long>();
    private final Set<Long> place2 = new HashSet<Long>();
    private final List<BlockPos> crumbs2 = new ArrayList<BlockPos>();
    private static final int CRUMBS = 600;
    private final List<BlockPos> danger = new ArrayList<BlockPos>();
    private static final int DANGER = 24;
    static final int DANGEROUS_CLOSE = 6;
    static final int DANGEROUS_GO_AROUND = 14;
    static final int DANGEROUS_PRICE = 150;
    private final List<BlockPos> wall2 = new ArrayList<BlockPos>();
    private DroveOff droveAway2;
    private boolean upSelf;
    private final Set<BlockPos> notDig = new HashSet<BlockPos>();
    private BlockPos window;
    private long calmWith = -1L;
    private long boxWith = -1L;
    private long boxSaw = -1L;
    private Expedition trip;
    private boolean returnButton;
    public static final double FAR = 200.0;
    private static final long WAIT_RAIN = 24000L;
    private UUID afterRainWhose;
    private long afterRainWith = -1L;

    public static int belt(int y) {
        return y >= 0 ? 0 : (y >= -32 ? 1 : 2);
    }

    public static boolean heightFloorN(int belt, int y) {
        return OwnMine.belt(y) == belt && Math.floorMod(FLOOR_N[belt] - y, 5) == 0 && (belt == 2 ? y >= FLOOR_N[belt] : y <= FLOOR_N[belt]);
    }

    public Storey storey(int belt) {
        return this.floorN[belt];
    }

    public int storeyWhere(BoryaEntity who) {
        BlockPos ya = who.getBlockPos();
        for (BlockPos toward : new BlockPos[]{ya, ya.north(), ya.south(), ya.east(), ya.west()}) {
            Integer storey = this.move22.get(toward.asLong());
            if (storey == null) continue;
            return storey;
        }
        return -1;
    }

    public int storeyCell(BlockPos feet) {
        Integer storey = this.move22.get(feet.asLong());
        return storey == null ? -1 : storey;
    }

    public void beganStorey(int belt, BlockPos platform, int along) {
        this.floorN[belt].began2(platform, along);
    }

    public void pastTense(int belt, WorkingFace z2) {
        this.floorN[belt].pastTense(z2);
        this.accountForMove(belt, z2.toward());
    }

    private void accountForMove(int belt, BlockPos feet) {
        this.place2.add(feet.asLong());
        this.move22.put(feet.asLong(), belt);
        this.floor22.add(feet.down().asLong());
        this.own.add(feet.asLong());
        this.own.add(feet.up().asLong());
    }

    public void crumbs(BlockPos where) {
        if (this.wasThere(where, 1.0)) {
            return;
        }
        this.crumbs2.add(where.toImmutable());
        if (this.crumbs2.size() > 600) {
            this.crumbs2.remove(0);
        }
    }

    public boolean wasThere(BlockPos where, double nearest) {
        for (BlockPos crumbs : this.crumbs2) {
            if (!(crumbs.getSquaredDistance((Vec3i)where) < nearest * nearest)) continue;
            return true;
        }
        return false;
    }

    public void dangerous(BlockPos where) {
        if (this.dangerousNearest(where, 3.0)) {
            return;
        }
        this.danger.add(where.toImmutable());
        if (this.danger.size() > 24) {
            this.danger.remove(0);
        }
    }

    public List<BlockPos> danger() {
        return this.danger;
    }

    public boolean dangerousNearest(BlockPos where, double nearest) {
        for (BlockPos o : this.danger) {
            if (!(o.getSquaredDistance((Vec3i)where) < nearest * nearest)) continue;
            return true;
        }
        return false;
    }

    int priceDanger(int x, int y, int z, BlockPos startN) {
        int price = 0;
        for (BlockPos o : this.danger) {
            double dz;
            double dy;
            double dx = x - o.getX();
            double far = dx * dx + (dy = (double)(y - o.getY())) * dy + (dz = (double)(z - o.getZ())) * dz;
            if (far < 36.0 && far <= o.getSquaredDistance((Vec3i)startN)) {
                return -1;
            }
            if (!(far < 196.0)) continue;
            price += 150;
        }
        return price;
    }

    public void wall(BlockPos where) {
        this.wall2.add(where.toImmutable());
        if (this.wall2.size() > 64) {
            this.wall2.remove(0);
        }
    }

    public List<BlockPos> wall2() {
        return this.wall2;
    }

    public void droveAway(BlockPos angry, List<BlockPos> wall, long whenName) {
        this.droveAway2 = new DroveOff(angry.toImmutable(), wall == null ? List.of() : List.copyOf(wall), whenName);
    }

    public DroveOff takeDroveAway() {
        DroveOff with = this.droveAway2;
        this.droveAway2 = null;
        return with;
    }

    public void upSelf(boolean self) {
        this.upSelf = self;
    }

    public boolean upSelf() {
        return this.upSelf;
    }

    public Set<BlockPos> notDig() {
        return this.notDig;
    }

    public void ban(Set<BlockPos> wall2) {
        this.notDig.clear();
        this.notDig.addAll(wall2);
    }

    public BlockPos window() {
        return this.window;
    }

    public void window(BlockPos window) {
        this.window = window == null ? null : window.toImmutable();
    }

    public long calmWith() {
        return this.calmWith;
    }

    public void calmWith(long with) {
        this.calmWith = with;
    }

    public long boxWith() {
        return this.boxWith;
    }

    public void boxWith(long with) {
        this.boxWith = with;
    }

    public long boxSaw() {
        return this.boxSaw;
    }

    public void boxSaw(long with) {
        this.boxSaw = with;
    }

    public int trim(int to) {
        if (to < 0 || to >= this.step.size() - 1) {
            return 0;
        }
        int was = this.step.size();
        HashSet<Long> thrown = new HashSet<Long>();
        for (int i = to + 1; i < was; ++i) {
            thrown.add(this.step.get(i).asLong());
        }
        this.step.subList(to + 1, was).clear();
        for (Storey eh : this.floorN) {
            if (!eh.began() || !thrown.contains(eh.platform().asLong())) continue;
            eh.load(new NbtCompound());
        }
        this.floor22.clear();
        this.own.clear();
        this.place2.clear();
        this.move22.clear();
        for (BlockPos with : this.step) {
            this.accountFor(with);
        }
        for (int i = 0; i < this.floorN.length; ++i) {
            for (BlockPos cell : this.floorN[i].cell2()) {
                this.accountForMove(i, cell);
            }
        }
        return was - this.step.size();
    }

    public boolean exists() {
        return this.entrance != null && !this.step.isEmpty();
    }

    public BlockPos entrance() {
        return this.entrance;
    }

    public List<BlockPos> step() {
        return this.step;
    }

    public BlockPos lower() {
        return this.step.isEmpty() ? null : this.step.get(this.step.size() - 1);
    }

    public Expedition trip() {
        return this.trip;
    }

    public boolean inTrip() {
        return this.trip != null && this.trip.go2();
    }

    public boolean floor2(BlockPos where) {
        return this.floor22.contains(where.asLong());
    }

    public boolean own2(BlockPos where) {
        return this.own.contains(where.asLong());
    }

    public boolean place3(BlockPos feet) {
        return this.place2.contains(feet.asLong());
    }

    public void foundOn(BlockPos entrance) {
        this.entrance = entrance.toImmutable();
        this.step.clear();
        this.floor22.clear();
        this.own.clear();
        this.place2.clear();
        this.forgetsFloorN();
        this.add(entrance);
    }

    private void forgetsFloorN() {
        this.move22.clear();
        this.crumbs2.clear();
        this.danger.clear();
        this.wall2.clear();
        for (Storey eh : this.floorN) {
            eh.load(new NbtCompound());
        }
    }

    public void add(BlockPos feet) {
        BlockPos tier = feet.toImmutable();
        this.step.add(tier);
        this.accountFor(tier);
    }

    private void accountFor(BlockPos tier) {
        this.place2.add(tier.asLong());
        this.floor22.add(tier.down().asLong());
        this.own.add(tier.asLong());
        this.own.add(tier.up().asLong());
        this.own.add(tier.up(2).asLong());
    }

    public void fallsAsleepAndForget(ServerWorld world3) {
        ArrayList<BlockPos> cell2 = new ArrayList<BlockPos>(this.step);
        for (Storey eh : this.floorN) {
            cell2.addAll(eh.cell2());
        }
        for (BlockPos tier : cell2) {
            world3.getChunk(tier.getX() >> 4, tier.getZ() >> 4);
            int ground = world3.getChunkManager().getChunkGenerator().getHeight(tier.getX(), tier.getZ(), Heightmap.Type.OCEAN_FLOOR_WG);
            for (int i = 0; i < 3; ++i) {
                BlockPos toward = tier.up(i);
                if (toward.getY() >= ground || !world3.getBlockState(toward).getCollisionShape((BlockView)world3, toward).isEmpty() || !world3.getFluidState(toward).isEmpty()) continue;
                world3.setBlockState(toward, (toward.getY() == ground - 1 ? Blocks.GRASS_BLOCK : (toward.getY() >= ground - 4 ? Blocks.DIRT : (toward.getY() >= 0 ? Blocks.STONE : Blocks.STONE))).getDefaultState(), 3);
            }
        }
        this.entrance = null;
        this.step.clear();
        this.floor22.clear();
        this.own.clear();
        this.place2.clear();
        this.forgetsFloorN();
        this.trip = null;
        this.returnButton = false;
    }

    public int whereI(BoryaEntity who) {
        BlockPos ya = who.getBlockPos();
        int best = -1;
        double nearest = 2.5600000000000005;
        for (int i = 0; i < this.step.size(); ++i) {
            double far;
            BlockPos with = this.step.get(i);
            if (Math.abs(with.getY() - ya.getY()) > 1 || !((far = who.squaredDistanceTo((double)with.getX() + 0.5, with.getY(), (double)with.getZ() + 0.5)) < nearest)) continue;
            nearest = far;
            best = i;
        }
        return best;
    }

    public int nearest2(BoryaEntity who) {
        int best = -1;
        double nearest = Double.MAX_VALUE;
        for (int i = 0; i < this.step.size(); ++i) {
            BlockPos with = this.step.get(i);
            double far = who.squaredDistanceTo((double)with.getX() + 0.5, with.getY(), (double)with.getZ() + 0.5);
            if (!(far < nearest)) continue;
            nearest = far;
            best = i;
        }
        return best;
    }

    public static int norm(int levelN, int last) {
        if (last <= 1) {
            return 32;
        }
        int by = Math.max(1, Math.min(last, levelN));
        return 8 + Math.round((float)(24 * (by - 1)) / (float)(last - 1));
    }

    public void afterRain(UUID whose, long now2) {
        this.afterRainWhose = whose;
        this.afterRainWith = now2;
    }

    public boolean waitRain() {
        return this.afterRainWhose != null;
    }

    public boolean guest() {
        return this.trip != null && this.trip.guest;
    }

    public void forgets() {
        this.entrance = null;
        this.step.clear();
        this.floor22.clear();
        this.own.clear();
        this.place2.clear();
        this.crumbs2.clear();
        this.forgetsFloorN();
        this.trip = null;
        this.returnButton = false;
    }

    public Expedition began2(UUID whose, long now2, int norm, boolean behindMe) {
        this.afterRainWhose = null;
        Expedition p = new Expedition();
        p.whose = whose;
        p.began = now2;
        p.norm = Math.max(1, norm);
        p.behindMe = behindMe;
        p.step2 = this.exists() ? Step.DOWN : Step.PLACE;
        for (int i = 0; i < 3; ++i) {
            p.share2[i] = p.norm / 3 + (i < p.norm % 3 ? 1 : 0);
        }
        this.trip = p;
        this.returnButton = false;
        this.notDig.clear();
        return p;
    }

    public void ended(boolean button) {
        this.trip = null;
        this.upSelf = false;
        this.notDig.clear();
        this.returnButton = button;
    }

    public void tick(BoryaEntity who) {
        World world;
        if (who.age % 20 != 0 || !((world = who.getEntityWorld()) instanceof ServerWorld)) {
            return;
        }
        ServerWorld world3 = (ServerWorld)world;
        this.afterRainCheck(who, world3);
        if (!this.returnButton) {
            return;
        }
        PlayerEntity you = world3.getClosestPlayer((Entity)who, 16.0);
        if (OreIntoChest.carry(who).isEmpty() || you != null && you.isAlive() && !you.isSpectator()) {
            this.returnButton = false;
            if (!who.mine().cannotBehindByYou()) {
                who.flip("ходить за мной", true);
            }
        }
    }

    private void afterRainCheck(BoryaEntity who, ServerWorld world3) {
        ServerPlayerEntity player;
        if (this.afterRainWhose == null) {
            return;
        }
        long now2 = world3.getTime();
        if (this.trip != null || now2 - this.afterRainWith > 24000L) {
            this.afterRainWhose = null;
            return;
        }
        if (Wood.rain(world3, who) || !Wheel.inMineCannot(who).isEmpty()) {
            return;
        }
        UUID whose = this.afterRainWhose;
        McFriend.LOGGER.info("Боря: своя шахта — дождь кончился: иду в шахту, как обещал");
        Wheel.inMineIWillGo(who, whose, now2);
        PlayerEntity playerEntity = world3.getPlayerByUuid(whose);
        if (playerEntity instanceof ServerPlayerEntity && (player = (ServerPlayerEntity)playerEntity).isAlive() && (double)player.distanceTo((Entity)who) <= 24.0) {
            who.answer2(Lines.SELF_IN_MINE_GO, (PlayerEntity)player);
        }
    }

    public void save(NbtCompound tag) {
        NbtCompound tr = new NbtCompound();
        if (this.entrance != null) {
            int i;
            tr.putLong("entry", this.entrance.asLong());
            long[] step = new long[this.step.size()];
            for (i = 0; i < step.length; ++i) {
                step[i] = this.step.get(i).asLong();
            }
            tr.putLongArray("steps", step);
            for (i = 0; i < this.floorN.length; ++i) {
                tr.put("floor" + i, (NbtElement)this.floorN[i].save());
            }
            long[] crumbs2 = new long[this.crumbs2.size()];
            for (int i2 = 0; i2 < crumbs2.length; ++i2) {
                crumbs2[i2] = this.crumbs2.get(i2).asLong();
            }
            tr.putLongArray("crumbs", crumbs2);
            long[] danger = new long[this.danger.size()];
            for (int i3 = 0; i3 < danger.length; ++i3) {
                danger[i3] = this.danger.get(i3).asLong();
            }
            tr.putLongArray("danger", danger);
            long[] wall2 = new long[this.wall2.size()];
            for (int i4 = 0; i4 < wall2.length; ++i4) {
                wall2[i4] = this.wall2.get(i4).asLong();
            }
            tr.putLongArray("walls", wall2);
        }
        tr.putBoolean("button", this.returnButton);
        if (this.afterRainWhose != null) {
            tr.putUuid("rainOwner", this.afterRainWhose);
            tr.putLong("rainSince", this.afterRainWith);
        }
        if (this.trip != null) {
            NbtCompound p = new NbtCompound();
            if (this.trip.whose != null) {
                p.putUuid("owner", this.trip.whose);
            }
            p.putLong("start", this.trip.began);
            p.putInt("quota", this.trip.norm);
            p.putIntArray("share", this.trip.share2);
            p.putIntArray("got", this.trip.mines);
            p.putIntArray("kinds", this.trip.kind2);
            p.putString("step", this.trip.step2.name());
            p.putBoolean("follow", this.trip.behindMe);
            p.putString("quit", this.trip.throwName);
            p.putLong("notBefore", this.trip.notEarly);
            p.putBoolean("guest", this.trip.guest);
            p.putInt("scared", this.trip.droveAway2);
            p.putBoolean("upself", this.upSelf);
            tr.put("trip", (NbtElement)p);
        }
        tag.put("СвояШахта", (NbtElement)tr);
    }

    public void load(NbtCompound tag, long now2) {
        this.entrance = null;
        this.step.clear();
        this.floor22.clear();
        this.own.clear();
        this.place2.clear();
        this.forgetsFloorN();
        this.trip = null;
        this.returnButton = false;
        this.afterRainWhose = null;
        this.afterRainWith = -1L;
        this.crumbs2.clear();
        this.droveAway2 = null;
        this.upSelf = false;
        this.window = null;
        this.notDig.clear();
        if (!tag.contains("СвояШахта")) {
            return;
        }
        NbtCompound tr = tag.getCompound("СвояШахта");
        if (tr.containsUuid("rainOwner")) {
            this.afterRainWhose = tr.getUuid("rainOwner");
            this.afterRainWith = Math.min(tr.getLong("rainSince"), now2);
        }
        if (tr.contains("entry")) {
            this.entrance = BlockPos.fromLong((long)tr.getLong("entry"));
            for (long tier : tr.getLongArray("steps")) {
                BlockPos with = BlockPos.fromLong((long)tier);
                this.step.add(with);
                this.accountFor(with);
            }
            if (this.step.isEmpty()) {
                this.add(this.entrance);
            }
            for (int i = 0; i < this.floorN.length; ++i) {
                this.floorN[i].load(tr.getCompound("floor" + i));
                for (BlockPos cell : this.floorN[i].cell2()) {
                    this.accountForMove(i, cell);
                }
            }
            for (long crumbs : tr.getLongArray("crumbs")) {
                this.crumbs2.add(BlockPos.fromLong((long)crumbs));
            }
            for (long o : tr.getLongArray("danger")) {
                this.danger.add(BlockPos.fromLong((long)o));
            }
            for (long with : tr.getLongArray("walls")) {
                this.wall2.add(BlockPos.fromLong((long)with));
            }
        }
        this.returnButton = tr.getBoolean("button");
        if (tr.contains("trip")) {
            NbtCompound p = tr.getCompound("trip");
            Expedition trip = new Expedition();
            trip.whose = p.containsUuid("owner") ? p.getUuid("owner") : null;
            trip.began = Math.min(p.getLong("start"), now2);
            trip.norm = Math.max(1, p.getInt("quota"));
            int[] share2 = p.getIntArray("share");
            int[] mines = p.getIntArray("got");
            for (int i = 0; i < 3; ++i) {
                trip.share2[i] = i < share2.length ? share2[i] : 0;
                trip.mines[i] = i < mines.length ? mines[i] : 0;
            }
            int[] kind2 = p.getIntArray("kinds");
            for (int i = 0; i < trip.kind2.length && i < kind2.length; ++i) {
                trip.kind2[i] = kind2[i];
            }
            try {
                trip.step2 = Step.valueOf(p.getString("step"));
            }
            catch (IllegalArgumentException unknown) {
                trip.step2 = Step.UP;
            }
            trip.behindMe = p.getBoolean("follow");
            trip.throwName = p.getString("quit");
            trip.notEarly = p.contains("notBefore") ? Math.min(p.getLong("notBefore"), now2 + 1200L) : -1L;
            trip.guest = p.getBoolean("guest");
            trip.droveAway2 = p.getInt("scared");
            this.upSelf = p.getBoolean("upself");
            if (!this.exists() && trip.step2 == Step.DOWN) {
                trip.step2 = Step.PLACE;
            }
            this.trip = trip;
        }
    }

    public static final class Storey {
        private BlockPos platform;
        private int along;
        private final int[] length = new int[2];
        private final boolean[] closes2 = new boolean[2];
        private final int[] branchTo = new int[2];
        private final int[] branch = new int[4];
        private final boolean[] branchCloses = new boolean[4];

        public boolean began() {
            return this.platform != null;
        }

        public BlockPos platform() {
            return this.platform;
        }

        void began2(BlockPos platform, int along) {
            this.platform = platform.toImmutable();
            this.along = Math.floorMod(along, 4);
            Arrays.fill(this.length, 0);
            Arrays.fill(this.closes2, false);
            Arrays.fill(this.branchTo, 0);
            Arrays.fill(this.branch, 0);
            Arrays.fill(this.branchCloses, false);
        }

        public int diggingOut() {
            return this.cell2().size();
        }

        private int aside(int corridor) {
            return (this.along + (corridor == 0 ? 1 : 3)) % 4;
        }

        private BlockPos inCorridor(int corridor, int i) {
            int d = this.aside(corridor);
            return this.platform.add(SIDES[d][0] * i, 0, SIDES[d][1] * i);
        }

        private BlockPos inBranch(int corridor, int by, int side, int j) {
            int d = side == 0 ? this.along : (this.along + 2) % 4;
            return this.inCorridor(corridor, by).add(SIDES[d][0] * j, 0, SIDES[d][1] * j);
        }

        public WorkingFace next() {
            if (this.platform == null) {
                return null;
            }
            for (int toward = 0; toward < 2; ++toward) {
                if (this.closes2[toward]) continue;
                int by = this.length[toward];
                if (by > 0 && by % 4 == 0 && this.branchTo[toward] < by) {
                    int side;
                    for (side = 0; side < 2; ++side) {
                        int m = toward * 2 + side;
                        if (this.branchCloses[m] || this.branch[m] >= 16) continue;
                        return new WorkingFace(this.inBranch(toward, by, side, this.branch[m]), this.inBranch(toward, by, side, this.branch[m] + 1), toward, side);
                    }
                    this.branchTo[toward] = by;
                    for (side = 0; side < 2; ++side) {
                        this.branch[toward * 2 + side] = 0;
                        this.branchCloses[toward * 2 + side] = false;
                    }
                }
                if (by >= 64) {
                    this.closes2[toward] = true;
                    continue;
                }
                return new WorkingFace(this.inCorridor(toward, by), this.inCorridor(toward, by + 1), toward, -1);
            }
            return null;
        }

        void pastTense(WorkingFace z2) {
            if (z2.branch() < 0) {
                int n = z2.corridor();
                this.length[n] = this.length[n] + 1;
            } else {
                int n = z2.corridor() * 2 + z2.branch();
                this.branch[n] = this.branch[n] + 1;
            }
        }

        void springy2(WorkingFace z2) {
            if (z2.branch() < 0) {
                this.closes2[z2.corridor()] = true;
            } else {
                this.branchCloses[z2.corridor() * 2 + z2.branch()] = true;
            }
        }

        void closes2(int corridor) {
            this.closes2[corridor] = true;
            this.branchCloses[corridor * 2] = true;
            this.branchCloses[corridor * 2 + 1] = true;
        }

        int corridorWhere(BlockPos feet) {
            if (this.platform == null) {
                return -1;
            }
            for (int toward = 0; toward < 2; ++toward) {
                int d = this.aside(toward);
                if ((feet.getX() - this.platform.getX()) * SIDES[d][0] + (feet.getZ() - this.platform.getZ()) * SIDES[d][1] <= 0) continue;
                return toward;
            }
            return -1;
        }

        List<BlockPos> cell2() {
            ArrayList<BlockPos> cell2 = new ArrayList<BlockPos>();
            if (this.platform == null) {
                return cell2;
            }
            for (int toward = 0; toward < 2; ++toward) {
                for (int i = 1; i <= this.length[toward]; ++i) {
                    cell2.add(this.inCorridor(toward, i));
                    if (i % 4 != 0) continue;
                    for (int side = 0; side < 2; ++side) {
                        int to = i <= this.branchTo[toward] ? 16 : (i == this.length[toward] ? this.branch[toward * 2 + side] : 0);
                        for (int j = 1; j <= to; ++j) {
                            cell2.add(this.inBranch(toward, i, side, j));
                        }
                    }
                }
            }
            return cell2;
        }

        NbtCompound save() {
            NbtCompound tr = new NbtCompound();
            if (this.platform != null) {
                tr.putLong("landing", this.platform.asLong());
                tr.putInt("along", this.along);
                tr.putIntArray("length", this.length);
                tr.putIntArray("branchesUpTo", this.branchTo);
                tr.putIntArray("branch", this.branch);
                tr.putByteArray("closed", new byte[]{(byte)(this.closes2[0] ? 1 : 0), (byte)(this.closes2[1] ? 1 : 0)});
                byte[] BRANCH = new byte[4];
                for (int i = 0; i < 4; ++i) {
                    BRANCH[i] = (byte)(this.branchCloses[i] ? 1 : 0);
                }
                tr.putByteArray("branchClosed", BRANCH);
            }
            return tr;
        }

        void load(NbtCompound tr) {
            int i;
            this.platform = null;
            Arrays.fill(this.length, 0);
            Arrays.fill(this.closes2, false);
            Arrays.fill(this.branchTo, 0);
            Arrays.fill(this.branch, 0);
            Arrays.fill(this.branchCloses, false);
            if (!tr.contains("landing")) {
                return;
            }
            this.platform = BlockPos.fromLong((long)tr.getLong("landing"));
            this.along = Math.floorMod(tr.getInt("along"), 4);
            int[] length = tr.getIntArray("length");
            int[] branchTo = tr.getIntArray("branchesUpTo");
            int[] branch = tr.getIntArray("branch");
            byte[] closes2 = tr.getByteArray("closed");
            byte[] BRANCH = tr.getByteArray("branchClosed");
            for (i = 0; i < 2; ++i) {
                this.length[i] = i < length.length ? Math.max(0, Math.min(64, length[i])) : 0;
                this.branchTo[i] = i < branchTo.length ? branchTo[i] : 0;
                this.closes2[i] = i < closes2.length && closes2[i] != 0;
            }
            for (i = 0; i < 4; ++i) {
                this.branch[i] = i < branch.length ? Math.max(0, Math.min(16, branch[i])) : 0;
                this.branchCloses[i] = i < BRANCH.length && BRANCH[i] != 0;
            }
        }
    }

    public record WorkingFace(BlockPos offFrom, BlockPos toward, int corridor, int branch) {
    }

    public record DroveOff(BlockPos angry, List<BlockPos> wall, long whenName) {
    }

    public static final class Expedition {
        public UUID whose;
        public long began;
        public int norm;
        public final int[] share2 = new int[3];
        public final int[] mines = new int[3];
        public Step step2 = Step.DOWN;
        public boolean behindMe;
        public String throwName = "";
        public long notEarly = -1L;
        public boolean guest;
        public int droveAway2;
        public final int[] kind2 = new int[3 * KIND];

        public int all2() {
            int all2 = 0;
            for (int howMany : this.mines) {
                all2 += howMany;
            }
            return all2;
        }

        public boolean must(int belt) {
            return this.mines[belt] < this.share2[belt];
        }

        public boolean inTally(int belt, Underground.Ore which) {
            if (!this.must(belt)) {
                return false;
            }
            if (belt == 2) {
                return true;
            }
            int kind = which.ordinal();
            int all2 = 0;
            for (int i = 0; i < 3; ++i) {
                all2 += this.kind2[i * KIND + kind];
            }
            return this.kind2[belt * KIND + kind] < (this.share2[belt] + 1) / 2 && all2 < (this.norm + 2) / 3;
        }

        public void againCarryDown(int belt) {
            for (int higher = 0; higher < belt; ++higher) {
                int remainder = this.share2[higher] - this.mines[higher];
                if (remainder <= 0) continue;
                int n = higher;
                this.share2[n] = this.share2[n] - remainder;
                int n2 = belt;
                this.share2[n2] = this.share2[n2] + remainder;
            }
        }

        public void diggingOut(int belt, Underground.Ore which) {
            int n = belt;
            this.mines[n] = this.mines[n] + 1;
            int n2 = belt * KIND + which.ordinal();
            this.kind2[n2] = this.kind2[n2] + 1;
        }

        public boolean gathered() {
            if (this.all2() >= this.norm) {
                return true;
            }
            for (int i = 0; i < 3; ++i) {
                if (!this.must(i)) continue;
                return false;
            }
            return true;
        }

        public boolean go2() {
            return this.step2 != Step.AT_MET;
        }
    }

    public static enum Step {
        PLACE,
        DOWN,
        UP,
        FROM_GIVE,
        AT_MET;

    }
}

