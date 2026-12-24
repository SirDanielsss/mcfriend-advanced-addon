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
import net.donila.friend.drop.Toss;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.entity.BoryaSack;
import net.donila.friend.talk.Lines;
import net.donila.friend.wheel.Wheel;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BarrelBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.levelgen.Heightmap.Types;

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
    private final OwnMine.Storey[] floorN = new OwnMine.Storey[]{new OwnMine.Storey(), new OwnMine.Storey(), new OwnMine.Storey()};
    private final Map<Long, Integer> move22 = new HashMap<>();
    private BlockPos entrance;
    private final List<BlockPos> step = new ArrayList<>();
    private final Set<Long> floor22 = new HashSet<>();
    private final Set<Long> own = new HashSet<>();
    private final Set<Long> place2 = new HashSet<>();
    private final List<BlockPos> crumbs2 = new ArrayList<>();
    private static final int CRUMBS = 600;
    private final List<BlockPos> danger = new ArrayList<>();
    private static final int DANGER = 24;
    static final int DANGEROUS_CLOSE = 6;
    static final int DANGEROUS_GO_AROUND = 14;
    static final int DANGEROUS_PRICE = 150;
    private final List<BlockPos> wall2 = new ArrayList<>();
    private OwnMine.DroveOff droveAway2;
    private boolean upSelf;
    private final Set<BlockPos> notDig = new HashSet<>();
    private BlockPos window;
    private long calmWith = -1L;
    private long boxWith = -1L;
    private long boxSaw = -1L;
    private OwnMine.Expedition trip;
    private boolean returnButton;
    public static final double FAR = 200.0;
    private static final long WAIT_RAIN = 24000L;
    private UUID afterRainWhose;
    private long afterRainWith = -1L;
    private OwnMine.Goal afterRainGoal = OwnMine.Goal.ALL;
    private UUID pickaxeRequester;
    private long waitingForPickaxeSince = -1L;
    private OwnMine.Goal pickaxeWaitTarget = OwnMine.Goal.DIAMOND;
    private UUID torchRequester;
    private long torchRequestSince = -1L;
    private OwnMine.Goal torchRequestTarget = OwnMine.Goal.ALL;
    private int previousTorchRequest;
    private BlockPos torchChest;
    private UUID torchChestOwner;
    private long torchChestSince = -1L;
    private OwnMine.Goal torchChestTarget = OwnMine.Goal.ALL;

    public static int belt(int y) {
        return y >= 0 ? 0 : (y >= -32 ? 1 : 2);
    }

    public static boolean heightFloorN(int belt, int y) {
        return belt(y) == belt && Math.floorMod(FLOOR_N[belt] - y, 5) == 0 && (belt == 2 ? y >= FLOOR_N[belt] : y <= FLOOR_N[belt]);
    }

    public OwnMine.Storey storey(int belt) {
        return this.floorN[belt];
    }

    public int storeyWhere(BoryaEntity who) {
        BlockPos ya = who.blockPosition();

        for (BlockPos toward : new BlockPos[]{ya, ya.north(), ya.south(), ya.east(), ya.west()}) {
            Integer storey = this.move22.get(toward.asLong());
            if (storey != null) {
                return storey;
            }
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

    public void pastTense(int belt, OwnMine.WorkingFace z2) {
        this.floorN[belt].pastTense(z2);
        this.accountForMove(belt, z2.toward());
    }

    private void accountForMove(int belt, BlockPos feet) {
        this.place2.add(feet.asLong());
        this.move22.put(feet.asLong(), belt);
        this.floor22.add(feet.below().asLong());
        this.own.add(feet.asLong());
        this.own.add(feet.above().asLong());
    }

    public void crumbs(BlockPos where) {
        if (!this.wasThere(where, 1.0)) {
            this.crumbs2.add(where.immutable());
            if (this.crumbs2.size() > 600) {
                this.crumbs2.remove(0);
            }
        }
    }

    public boolean wasThere(BlockPos where, double nearest) {
        for (BlockPos crumbs : this.crumbs2) {
            if (crumbs.distSqr(where) < nearest * nearest) {
                return true;
            }
        }

        return false;
    }

    public void dangerous(BlockPos where) {
        if (!this.dangerousNearest(where, 3.0)) {
            this.danger.add(where.immutable());
            if (this.danger.size() > 24) {
                this.danger.remove(0);
            }
        }
    }

    public List<BlockPos> danger() {
        return this.danger;
    }

    public boolean dangerousNearest(BlockPos where, double nearest) {
        for (BlockPos o : this.danger) {
            if (o.distSqr(where) < nearest * nearest) {
                return true;
            }
        }

        return false;
    }

    int priceDanger(int x, int y, int z, BlockPos startN) {
        int price = 0;

        for (BlockPos o : this.danger) {
            double dx = x - o.getX();
            double dy = y - o.getY();
            double dz = z - o.getZ();
            double far = dx * dx + dy * dy + dz * dz;
            if (far < 36.0 && far <= o.distSqr(startN)) {
                return -1;
            }

            if (far < 196.0) {
                price += 150;
            }
        }

        return price;
    }

    public void wall(BlockPos where) {
        this.wall2.add(where.immutable());
        if (this.wall2.size() > 64) {
            this.wall2.remove(0);
        }
    }

    public List<BlockPos> wall2() {
        return this.wall2;
    }

    public void droveAway(BlockPos angry, List<BlockPos> wall, long whenName) {
        this.droveAway2 = new OwnMine.DroveOff(angry.immutable(), wall == null ? List.of() : List.copyOf(wall), whenName);
    }

    public OwnMine.DroveOff takeDroveAway() {
        OwnMine.DroveOff with = this.droveAway2;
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
        this.window = window == null ? null : window.immutable();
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
        if (to >= 0 && to < this.step.size() - 1) {
            int was = this.step.size();
            Set<Long> thrown = new HashSet<>();

            for (int i = to + 1; i < was; i++) {
                thrown.add(this.step.get(i).asLong());
            }

            this.step.subList(to + 1, was).clear();

            for (OwnMine.Storey eh : this.floorN) {
                if (eh.began() && thrown.contains(eh.platform().asLong())) {
                    eh.load(new CompoundTag());
                }
            }

            this.floor22.clear();
            this.own.clear();
            this.place2.clear();
            this.move22.clear();

            for (BlockPos with : this.step) {
                this.accountFor(with);
            }

            for (int i = 0; i < this.floorN.length; i++) {
                for (BlockPos cell : this.floorN[i].cell2()) {
                    this.accountForMove(i, cell);
                }
            }

            return was - this.step.size();
        } else {
            return 0;
        }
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

    public OwnMine.Expedition trip() {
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

    public boolean storeyPlanned(BlockPos where) {
        for (OwnMine.Storey eh : this.floorN) {
            if (eh.planned(where)) {
                return true;
            }
        }

        return false;
    }

    public void foundOn(BlockPos entrance) {
        this.entrance = entrance.immutable();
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

        for (OwnMine.Storey eh : this.floorN) {
            eh.load(new CompoundTag());
        }
    }

    public void add(BlockPos feet) {
        BlockPos tier = feet.immutable();
        this.step.add(tier);
        this.accountFor(tier);
    }

    private void accountFor(BlockPos tier) {
        this.place2.add(tier.asLong());
        this.floor22.add(tier.below().asLong());
        this.own.add(tier.asLong());
        this.own.add(tier.above().asLong());
        this.own.add(tier.above(2).asLong());
    }

    public void fallsAsleepAndForget(ServerLevel world3) {
        List<BlockPos> cell2 = new ArrayList<>(this.step);

        for (OwnMine.Storey eh : this.floorN) {
            cell2.addAll(eh.cell2());
        }

        for (BlockPos tier : cell2) {
            world3.getChunk(tier.getX() >> 4, tier.getZ() >> 4);
            int ground = world3.getChunkSource()
                .getGenerator()
                .getBaseHeight(tier.getX(), tier.getZ(), Types.OCEAN_FLOOR_WG, world3, world3.getChunkSource().randomState());

            for (int i = 0; i < 3; i++) {
                BlockPos toward = tier.above(i);
                if (toward.getY() < ground && world3.getBlockState(toward).getCollisionShape(world3, toward).isEmpty() && world3.getFluidState(toward).isEmpty()) {
                    world3.setBlock(
                        toward,
                        (toward.getY() == ground - 1 ? Blocks.GRASS_BLOCK : (toward.getY() >= ground - 4 ? Blocks.DIRT : (toward.getY() >= 0 ? Blocks.STONE : Blocks.DEEPSLATE)))
                            .defaultBlockState(),
                        3
                    );
                }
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
        BlockPos ya = who.blockPosition();
        int best = -1;
        double nearest = 2.5600000000000005;

        for (int i = 0; i < this.step.size(); i++) {
            BlockPos with = this.step.get(i);
            if (Math.abs(with.getY() - ya.getY()) <= 1) {
                double far = who.distanceToSqr(with.getX() + 0.5, with.getY(), with.getZ() + 0.5);
                if (far < nearest) {
                    nearest = far;
                    best = i;
                }
            }
        }

        return best;
    }

    public int nearest2(BoryaEntity who) {
        int best = -1;
        double nearest = Double.MAX_VALUE;

        for (int i = 0; i < this.step.size(); i++) {
            BlockPos with = this.step.get(i);
            double far = who.distanceToSqr(with.getX() + 0.5, with.getY(), with.getZ() + 0.5);
            if (far < nearest) {
                nearest = far;
                best = i;
            }
        }

        return best;
    }

    public static int norm(int levelN, int last) {
        if (last <= 1) {
            return 32;
        }

        int by = Math.max(1, Math.min(last, levelN));
        return 8 + Math.round((float)(24 * (by - 1)) / (last - 1));
    }

    public void afterRain(UUID whose, long now2, OwnMine.Goal goal) {
        this.afterRainWhose = whose;
        this.afterRainWith = now2;
        this.afterRainGoal = goal;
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

    public OwnMine.Expedition began2(UUID whose, long now2, int norm, boolean behindMe) {
        return this.began2(whose, now2, norm, behindMe, OwnMine.Goal.ALL);
    }

    public OwnMine.Expedition began2(UUID whose, long now2, int norm, boolean behindMe, OwnMine.Goal goals2) {
        this.cancelAfterRain();
        this.pickaxeRequester = null;
        this.torchRequester = null;
        this.torchChest = null;
        this.torchChestOwner = null;
        OwnMine.Expedition p = new OwnMine.Expedition();
        p.whose = whose;
        p.began = now2;
        p.norm = Math.max(1, norm);
        p.behindMe = behindMe;
        p.goals2 = goals2 == null ? OwnMine.Goal.ALL : goals2;
        p.step2 = this.exists() ? OwnMine.Step.DOWN : OwnMine.Step.PLACE;

        if (p.goals2 == OwnMine.Goal.TOP) {
            p.share2[0] = p.norm / 2;
            p.share2[1] = p.norm - p.share2[0];
            p.share2[2] = 0;
        } else if (p.goals2 == OwnMine.Goal.DIAMOND) {
            p.share2[0] = 0;
            p.share2[1] = 0;
            p.share2[2] = p.norm;
        } else {
            for (int i = 0; i < 3; i++) {
                p.share2[i] = p.norm / 3 + (i < p.norm % 3 ? 1 : 0);
            }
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
        if (who.tickCount % 20 == 0 && who.level() instanceof ServerLevel world3) {
            this.afterRainCheck(who, world3);
            this.checkPickaxeWait(who, world3);
            this.checkTorchRequest(who, world3);
            if (this.returnButton) {
                Player you = world3.getNearestPlayer(who, 16.0);
                if (OreIntoChest.carry(who).isEmpty() || you != null && you.isAlive() && !you.isSpectator()) {
                    this.returnButton = false;
                    if (!who.mine().cannotBehindByYou()) {
                        who.flip("ходить за мной", true);
                    }
                }
            }
        }
    }

    private void afterRainCheck(BoryaEntity who, ServerLevel world3) {
        if (this.afterRainWhose != null) {
            long now2 = world3.getGameTime();
            if (this.trip != null || now2 - this.afterRainWith > 24000L) {
                this.cancelAfterRain();
            } else if (!Wood.rain(world3, who) && Wheel.inMineCannot(who).isEmpty()) {
                UUID whose = this.afterRainWhose;
                McFriend.LOGGER.info("Боря: своя шахта — дождь кончился: иду в шахту, как обещал");
                Wheel.inMineIWillGo(who, whose, now2, this.afterRainGoal);
                if (world3.getPlayerByUUID(whose) instanceof ServerPlayer player && player.isAlive() && player.distanceTo(who) <= 24.0) {
                    who.answer2(Lines.SELF_IN_MINE_GO, player);
                }
            }
        }
    }

    public static boolean hasDiamondMiningPick(BoryaEntity who) {
        return Pickaxe.existsThan(who, Blocks.DIAMOND_ORE.defaultBlockState());
    }

    public static boolean canCraftIronPickaxe(BoryaEntity who) {
        int ingot = IronThings.ingotByHim(who);
        if (ingot >= 3) {
            return true;
        }
        if (!(who.level() instanceof ServerLevel world3)) {
            return false;
        }
        net.donila.friend.home.HomeMemory.Home home = who.home().home();
        if (home == null) {
            return false;
        }
        int cx = (int)Math.floor(home.x());
        int cy = home.lower();
        int cz = (int)Math.floor(home.z());
        for (BlockPos toward : BlockPos.betweenClosed(cx - 14, cy - 3, cz - 14, cx + 14, cy + 8, cz + 14)) {
            if (!world3.isLoaded(toward)) {
                continue;
            }
            BlockEntity be = world3.getBlockEntity(toward);
            if ((be instanceof ChestBlockEntity || be instanceof BarrelBlockEntity) && be instanceof Container cont) {
                for (int i = 0; i < cont.getContainerSize(); i++) {
                    ItemStack s = cont.getItem(i);
                    if (s.is(Items.IRON_INGOT)) {
                        ingot += s.getCount();
                        if (ingot >= 3) {
                            return true;
                        }
                    }
                }
            }
        }
        return false;
    }

    public boolean awaitingPickaxe() {
        return this.pickaxeRequester != null;
    }

    public void waitForPickaxe(UUID whose, long now2, OwnMine.Goal goals2) {
        this.pickaxeRequester = whose;
        this.waitingForPickaxeSince = now2;
        this.pickaxeWaitTarget = goals2 == null ? OwnMine.Goal.DIAMOND : goals2;
    }

    public void cancelPickaxeWait() {
        this.pickaxeRequester = null;
        this.waitingForPickaxeSince = -1L;
    }

    private void checkPickaxeWait(BoryaEntity who, ServerLevel world3) {
        if (this.pickaxeRequester == null) {
            return;
        }
        long now2 = world3.getGameTime();
        if (this.trip != null) {
            this.pickaxeRequester = null;
            return;
        }
        if (now2 - this.waitingForPickaxeSince > 6000L) {
            UUID whose = this.pickaxeRequester;
            this.pickaxeRequester = null;
            McFriend.LOGGER.info("Боря: своя шахта — не удалось сделать железную кирку за 5 минут, отменяю поход за алмазами");
            if (world3.getPlayerByUUID(whose) instanceof ServerPlayer player && player.isAlive() && player.distanceTo(who) <= 32.0) {
                who.bubble().say2("Не вышло сделать железную кирку… За алмазами пока не пойду.");
            }
            return;
        }
        if (hasDiamondMiningPick(who) && Wheel.inMineCannot(who).isEmpty()) {
            UUID whose = this.pickaxeRequester;
            OwnMine.Goal goals2 = this.pickaxeWaitTarget;
            this.pickaxeRequester = null;
            McFriend.LOGGER.info("Боря: своя шахта — железная кирка готова! Иду в шахту ({})", goals2);
            Wheel.inMineIWillGo(who, whose, now2, goals2);
            if (world3.getPlayerByUUID(whose) instanceof ServerPlayer player && player.isAlive() && player.distanceTo(who) <= 24.0) {
                who.bubble().say2("Кирка готова! Пошёл за алмазами.");
            }
        }
    }

    public static int carriedTorchCount(BoryaEntity who) {
        int n = 0;
        for (int i = 0; i < 27; i++) {
            ItemStack s = who.bag().getItem(i);
            if (s.is(Items.TORCH)) {
                n += s.getCount();
            }
        }
        return n;
    }

    public static boolean prepareTorches(BoryaEntity who) {
        if (carriedTorchCount(who) >= 8) {
            return true;
        }
        // 1. Пробуем скрафтить из своей сумки (до 16 факелов)
        craftTorchesFromBag(who, 16);
        if (carriedTorchCount(who) >= 8) {
            return true;
        }
        // 2. Ищем готовые факелы или ресурсы для них в сундуках/бочках дома
        if (who.level() instanceof ServerLevel world3) {
            net.donila.friend.home.HomeMemory.Home home = who.home().home();
            if (home != null && who.bag() instanceof BoryaSack sack) {
                collectFromHome(world3, home, sack, stack -> stack.is(Items.TORCH), 16 - carriedTorchCount(who));
                if (carriedTorchCount(who) < 8) {
                    // Пробуем взять немного угля и палок из сундуков дома и скрафтить факелы
                    collectFromHome(world3, home, sack, s -> s.is(Items.COAL) || s.is(Items.CHARCOAL), 4);
                    collectFromHome(world3, home, sack, s -> s.is(Items.STICK), 4);
                    craftTorchesFromBag(who, 16);
                }
            }
        }
        int became = carriedTorchCount(who);
        if (became >= 4) {
            McFriend.LOGGER.info("Боря: своя шахта — подготовил {} факелов перед походом", became);
            return true;
        }
        return false;
    }

    private static void collectFromHome(
        ServerLevel world3,
        net.donila.friend.home.HomeMemory.Home home,
        BoryaSack sack,
        java.util.function.Predicate<ItemStack> filter,
        int maximum
    ) {
        int must = maximum;
        int cx = (int)Math.floor(home.x());
        int cy = home.lower();
        int cz = (int)Math.floor(home.z());
        for (BlockPos toward : BlockPos.betweenClosed(cx - 14, cy - 3, cz - 14, cx + 14, cy + 8, cz + 14)) {
            if (must <= 0) {
                return;
            }
            if (!world3.isLoaded(toward)) {
                continue;
            }
            BlockEntity be = world3.getBlockEntity(toward);
            if ((be instanceof ChestBlockEntity || be instanceof BarrelBlockEntity) && be instanceof Container cont) {
                for (int i = 0; i < cont.getContainerSize() && must > 0; i++) {
                    ItemStack s = cont.getItem(i);
                    if (!s.isEmpty() && filter.test(s)) {
                        must -= transferToSack(cont, i, sack, must);
                    }
                }
            }
        }
    }

    private static int transferToSack(Container source, int slot, BoryaSack sack, int maximum) {
        ItemStack stack = source.getItem(slot);
        int offered = Math.min(maximum, stack.getCount());
        int moved = offered - sack.addItem(stack.copyWithCount(offered)).getCount();
        if (moved > 0) {
            source.removeItem(slot, moved);
            source.setChanged();
        }
        return moved;
    }

    private static boolean storeCrafted(BoryaEntity who, BoryaSack sack, ItemStack output) {
        ItemStack remainder = sack.addItem(output);
        if (remainder.isEmpty()) {
            return true;
        }
        Toss.underFeet(who, remainder, who.position());
        return false;
    }

    private static void craftTorchesFromBag(BoryaEntity who, int torchTarget) {
        if (!(who.bag() instanceof BoryaSack sack)) {
            return;
        }
        while (carriedTorchCount(who) < torchTarget) {
            int coalSlot = -1;
            for (int i = 0; i < 27; i++) {
                ItemStack s = sack.getItem(i);
                if (s.is(Items.COAL) || s.is(Items.CHARCOAL)) {
                    coalSlot = i;
                    break;
                }
            }
            if (coalSlot < 0) {
                return;
            }
            int stickSlot = -1;
            for (int i = 0; i < 27; i++) {
                if (sack.getItem(i).is(Items.STICK)) {
                    stickSlot = i;
                    break;
                }
            }
            if (stickSlot < 0) {
                int planksSlot = -1;
                for (int i = 0; i < 27; i++) {
                    ItemStack s = sack.getItem(i);
                    if (s.is(ItemTags.PLANKS) && s.getCount() >= 2) {
                        planksSlot = i;
                        break;
                    }
                }
                if (planksSlot < 0) {
                    for (int i = 0; i < 27; i++) {
                        ItemStack s = sack.getItem(i);
                        if (s.is(ItemTags.LOGS)) {
                            s.shrink(1);
                            if (s.isEmpty()) {
                                sack.setItem(i, ItemStack.EMPTY);
                            }
                            if (!storeCrafted(who, sack, new ItemStack(Items.OAK_PLANKS, 4))) return;
                            for (int j = 0; j < 27; j++) {
                                if (sack.getItem(j).is(ItemTags.PLANKS) && sack.getItem(j).getCount() >= 2) {
                                    planksSlot = j;
                                    break;
                                }
                            }
                            break;
                        }
                    }
                }
                if (planksSlot >= 0) {
                    ItemStack d3 = sack.getItem(planksSlot);
                    d3.shrink(2);
                    if (d3.isEmpty()) {
                        sack.setItem(planksSlot, ItemStack.EMPTY);
                    }
                    if (!storeCrafted(who, sack, new ItemStack(Items.STICK, 4))) return;
                    for (int i = 0; i < 27; i++) {
                        if (sack.getItem(i).is(Items.STICK)) {
                            stickSlot = i;
                            break;
                        }
                    }
                }
            }
            if (stickSlot < 0) {
                return;
            }
            ItemStack by = sack.getItem(coalSlot);
            by.shrink(1);
            if (by.isEmpty()) {
                sack.setItem(coalSlot, ItemStack.EMPTY);
            }
            ItemStack p = sack.getItem(stickSlot);
            p.shrink(1);
            if (p.isEmpty()) {
                sack.setItem(stickSlot, ItemStack.EMPTY);
            }
            if (!storeCrafted(who, sack, new ItemStack(Items.TORCH, 4))) return;
        }
    }

    public boolean requestingTorches() {
        return this.torchRequester != null;
    }

    public UUID torchRequester() {
        return this.torchRequester;
    }

    public void cancelAfterRain() {
        this.afterRainWhose = null;
        this.afterRainWith = -1L;
        this.afterRainGoal = OwnMine.Goal.ALL;
    }

    public boolean fetchingTorches() {
        return this.torchChest != null && this.torchChestOwner != null;
    }

    public BlockPos torchChest() {
        return this.torchChest;
    }

    public long torchChestSince() {
        return this.torchChestSince;
    }

    public void fetchTorches(UUID whose, long now2, BlockPos chest, OwnMine.Goal goals2) {
        this.torchChestOwner = whose;
        this.torchChestSince = now2;
        this.torchChest = chest.immutable();
        this.torchChestTarget = goals2 == null ? OwnMine.Goal.ALL : goals2;
    }

    public static boolean prepareTorchesFromBag(BoryaEntity who) {
        if (carriedTorchCount(who) >= 8) {
            return true;
        }
        craftTorchesFromBag(who, 16);
        return carriedTorchCount(who) >= 4;
    }

    public static BlockPos findTorchChest(BoryaEntity who) {
        if (!(who.level() instanceof ServerLevel world3)) {
            return null;
        }
        net.donila.friend.home.HomeMemory.Home home = who.home().home();
        if (home == null) {
            return null;
        }
        int cx = (int)Math.floor(home.x());
        int cy = home.lower();
        int cz = (int)Math.floor(home.z());
        BlockPos withTorches = null;
        double torchDistance = Double.MAX_VALUE;
        BlockPos withCoal = null;
        double coalDistance = Double.MAX_VALUE;
        for (BlockPos toward : BlockPos.betweenClosed(cx - 14, cy - 3, cz - 14, cx + 14, cy + 8, cz + 14)) {
            if (!world3.isLoaded(toward)) {
                continue;
            }
            BlockEntity be = world3.getBlockEntity(toward);
            if ((be instanceof ChestBlockEntity || be instanceof BarrelBlockEntity) && be instanceof Container cont) {
                boolean hasTorch = false;
                boolean hasCoal = false;
                for (int i = 0; i < cont.getContainerSize(); i++) {
                    ItemStack s = cont.getItem(i);
                    if (s.is(Items.TORCH)) {
                        hasTorch = true;
                        break;
                    }
                    if (s.is(Items.COAL) || s.is(Items.CHARCOAL)) {
                        hasCoal = true;
                    }
                }
                double d = toward.distToCenterSqr(who.position());
                if (hasTorch && d < torchDistance) {
                    torchDistance = d;
                    withTorches = toward.immutable();
                } else if (hasCoal && d < coalDistance) {
                    coalDistance = d;
                    withCoal = toward.immutable();
                }
            }
        }
        return withTorches != null ? withTorches : withCoal;
    }

    public void finishTorchChest(BoryaEntity who, ServerLevel world3) {
        UUID whose = this.torchChestOwner;
        OwnMine.Goal goals2 = this.torchChestTarget;
        this.torchChest = null;
        this.torchChestOwner = null;
        this.torchChestSince = -1L;
        if (whose == null) {
            return;
        }
        boolean enough = prepareTorches(who);
        ServerPlayer player = world3.getPlayerByUUID(whose) instanceof ServerPlayer sp ? sp : null;
        if (!enough && player != null && player.isAlive() && player.distanceTo(who) <= 24.0) {
            this.requestTorches(who, player, goals2);
        } else {
            Wheel.inMineIWillGo(who, whose, world3.getGameTime(), goals2);
            if (player != null && player.isAlive() && player.distanceTo(who) <= 24.0) {
                who.answer2(Lines.SELF_IN_MINE_GO, player);
            }
        }
    }

    public void requestTorches(BoryaEntity who, ServerPlayer player, OwnMine.Goal goals2) {
        this.torchRequester = player.getUUID();
        this.torchRequestSince = who.level().getGameTime();
        this.torchRequestTarget = goals2 == null ? OwnMine.Goal.ALL : goals2;
        this.previousTorchRequest = carriedTorchCount(who);
        who.getLookControl().setLookAt(player, 30.0F, 30.0F);
        who.bubble().say2("В шахте темно, а факелов нет ни у меня, ни дома… Поделишься факелами?");
        McFriend.LOGGER.info("Боря: своя шахта — прошу у игрока факелы перед походом ({})", this.torchRequestTarget);
    }

    public void answerTorchRequest(BoryaEntity who, ServerPlayer player, boolean gave) {
        if (!player.getUUID().equals(this.torchRequester)) {
            return;
        }
        OwnMine.Goal goals2 = this.torchRequestTarget;
        this.torchRequester = null;
        this.torchRequestSince = -1L;

        if (gave && who.bag() instanceof BoryaSack sack) {
            int must = 16;
            for (int i = 0; i < player.getInventory().getContainerSize() && must > 0; i++) {
                if (player.getInventory().getItem(i).is(Items.TORCH)) {
                    must -= transferToSack(player.getInventory(), i, sack, must);
                }
            }
            if (must < 16) {
                who.bubble().say2("О, спасибо! Теперь светло будет. Пошёл в шахту!");
            } else {
                who.bubble().say2("Не вышло взять факелы. Пойду с тем, что есть.");
            }
            McFriend.LOGGER.info("Боря: своя шахта — получил {} факелов от игрока, иду в шахту", 16 - must);
        } else {
            String[] grumbling3 = new String[]{
                "Ну и ладно, в темноте покопаюсь… Потом не удивляйся, если мобы набегут!",
                "Жадина… Ладно, пойду без факелов, сам как-нибудь разберусь.",
                "Понятно, придётся на ощупь. Иду уж в шахту."
            };
            who.bubble().say2(grumbling3[who.getRandom().nextInt(grumbling3.length)]);
            McFriend.LOGGER.info("Боря: своя шахта — игрок отказал в факелах, ворчу и иду без них");
        }

        Wheel.inMineIWillGo(who, player.getUUID(), who.level().getGameTime(), goals2);
    }

    private void checkTorchRequest(BoryaEntity who, ServerLevel world3) {
        if (this.torchRequester == null) {
            return;
        }
        if (this.trip != null) {
            this.torchRequester = null;
            return;
        }
        UUID whose = this.torchRequester;
        OwnMine.Goal goals2 = this.torchRequestTarget;
        // Если игрок просто бросил факелы на землю и Боря их подобрал
        if (carriedTorchCount(who) > this.previousTorchRequest) {
            this.torchRequester = null;
            this.torchRequestSince = -1L;
            who.bubble().say2("О, спасибо за факелы! Пошёл в шахту!");
            Wheel.inMineIWillGo(who, whose, world3.getGameTime(), goals2);
            return;
        }
        ServerPlayer player = world3.getPlayerByUUID(whose) instanceof ServerPlayer sp ? sp : null;
        boolean leave2 = player == null || !player.isAlive() || player.distanceTo(who) > 24.0;
        if (leave2 || world3.getGameTime() - this.torchRequestSince >= 500L) {
            this.torchRequester = null;
            this.torchRequestSince = -1L;
            who.bubble().say2("Ладно, понял, факелов нет… Пойду так.");
            McFriend.LOGGER.info("Боря: своя шахта — не дождался ответа про факелы, иду без них");
            Wheel.inMineIWillGo(who, whose, world3.getGameTime(), goals2);
        }
    }

    public void save(CompoundTag tag) {
        CompoundTag tr = new CompoundTag();
        if (this.entrance != null) {
            tr.putLong("entry", this.entrance.asLong());
            long[] step = new long[this.step.size()];

            for (int i = 0; i < step.length; i++) {
                step[i] = this.step.get(i).asLong();
            }

            tr.putLongArray("steps", step);

            for (int i = 0; i < this.floorN.length; i++) {
                tr.put("floor" + i, this.floorN[i].save());
            }

            long[] crumbs2 = new long[this.crumbs2.size()];

            for (int i = 0; i < crumbs2.length; i++) {
                crumbs2[i] = this.crumbs2.get(i).asLong();
            }

            tr.putLongArray("crumbs", crumbs2);
            long[] danger = new long[this.danger.size()];

            for (int i = 0; i < danger.length; i++) {
                danger[i] = this.danger.get(i).asLong();
            }

            tr.putLongArray("danger", danger);
            long[] wall2 = new long[this.wall2.size()];

            for (int i = 0; i < wall2.length; i++) {
                wall2[i] = this.wall2.get(i).asLong();
            }

            tr.putLongArray("walls", wall2);
        }

        tr.putBoolean("button", this.returnButton);
        if (this.afterRainWhose != null) {
            tr.putUUID("rainOwner", this.afterRainWhose);
            tr.putLong("rainSince", this.afterRainWith);
            tr.putString("rainGoal", this.afterRainGoal.savedName);
        }

        if (this.trip != null) {
            CompoundTag p = new CompoundTag();
            if (this.trip.whose != null) {
                p.putUUID("owner", this.trip.whose);
            }

            p.putLong("start", this.trip.began);
            p.putInt("quota", this.trip.norm);
            p.putIntArray("share", this.trip.share2);
            p.putIntArray("got", this.trip.mines);
            p.putIntArray("kinds", this.trip.kind2);
            p.putString("step", this.trip.step2.savedName);
            p.putString("goal", this.trip.goals2.savedName);
            p.putBoolean("follow", this.trip.behindMe);
            p.putString("quit", this.trip.throwName);
            p.putLong("notBefore", this.trip.notEarly);
            p.putBoolean("guest", this.trip.guest);
            p.putInt("scared", this.trip.droveAway2);
            p.putBoolean("upself", this.upSelf);
            tr.put("trip", p);
        }

        tag.put("СвояШахта", tr);
    }

    public void load(CompoundTag tag, long now2) {
        this.entrance = null;
        this.step.clear();
        this.floor22.clear();
        this.own.clear();
        this.place2.clear();
        this.forgetsFloorN();
        this.trip = null;
        this.returnButton = false;
        this.cancelAfterRain();
        this.crumbs2.clear();
        this.droveAway2 = null;
        this.upSelf = false;
        this.window = null;
        this.notDig.clear();
        if (tag.contains("СвояШахта")) {
            CompoundTag tr = tag.getCompound("СвояШахта");
            if (tr.hasUUID("rainOwner")) {
                this.afterRainWhose = tr.getUUID("rainOwner");
                this.afterRainWith = Math.min(tr.getLong("rainSince"), now2);
                this.afterRainGoal = readGoal(tr, "rainGoal");
            }

            if (tr.contains("entry")) {
                this.entrance = BlockPos.of(tr.getLong("entry"));

                for (long tier : tr.getLongArray("steps")) {
                    BlockPos with = BlockPos.of(tier);
                    this.step.add(with);
                    this.accountFor(with);
                }

                if (this.step.isEmpty()) {
                    this.add(this.entrance);
                }

                for (int i = 0; i < this.floorN.length; i++) {
                    this.floorN[i].load(tr.getCompound("floor" + i));

                    for (BlockPos cell : this.floorN[i].cell2()) {
                        this.accountForMove(i, cell);
                    }
                }

                for (long crumbs : tr.getLongArray("crumbs")) {
                    this.crumbs2.add(BlockPos.of(crumbs));
                }

                for (long o : tr.getLongArray("danger")) {
                    this.danger.add(BlockPos.of(o));
                }

                for (long with : tr.getLongArray("walls")) {
                    this.wall2.add(BlockPos.of(with));
                }
            }

            this.returnButton = tr.getBoolean("button");
            if (tr.contains("trip")) {
                CompoundTag p = tr.getCompound("trip");
                OwnMine.Expedition trip = new OwnMine.Expedition();
                trip.whose = p.hasUUID("owner") ? p.getUUID("owner") : null;
                trip.began = Math.min(p.getLong("start"), now2);
                trip.norm = Math.max(1, p.getInt("quota"));
                int[] share2 = p.getIntArray("share");
                int[] mines = p.getIntArray("got");

                for (int i = 0; i < 3; i++) {
                    trip.share2[i] = i < share2.length ? share2[i] : 0;
                    trip.mines[i] = i < mines.length ? mines[i] : 0;
                }

                int[] kind2 = p.getIntArray("kinds");

                for (int i = 0; i < trip.kind2.length && i < kind2.length; i++) {
                    trip.kind2[i] = kind2[i];
                }

                try {
                    trip.step2 = OwnMine.Step.fromSavedName(p.getString("step"));
                } catch (IllegalArgumentException unknown) {
                    trip.step2 = OwnMine.Step.UP;
                }

                trip.goals2 = readGoal(p, "goal");

                trip.behindMe = p.getBoolean("follow");
                trip.throwName = p.getString("quit");
                trip.notEarly = p.contains("notBefore") ? Math.min(p.getLong("notBefore"), now2 + 1200L) : -1L;
                trip.guest = p.getBoolean("guest");
                trip.droveAway2 = p.getInt("scared");
                this.upSelf = p.getBoolean("upself");
                if (!this.exists() && trip.step2 == OwnMine.Step.DOWN) {
                    trip.step2 = OwnMine.Step.PLACE;
                }

                this.trip = trip;
            }
        }
    }

    public record WorkingFace(BlockPos offFrom, BlockPos toward, int corridor, int branch) {
    }

    private static OwnMine.Goal readGoal(CompoundTag tag, String key) {
        try {
            return OwnMine.Goal.fromSavedName(tag.getString(key));
        } catch (IllegalArgumentException unknown) {
            return OwnMine.Goal.ALL;
        }
    }

    public enum Goal {
        ALL("ВСЁ"),
        TOP("ВЕРХ"),
        DIAMOND("АЛМАЗЫ");

        public final String savedName;

        Goal(String savedName) {
            this.savedName = savedName;
        }

        public static Goal fromSavedName(String name) {
            for (Goal value : values()) {
                if (value.savedName.equals(name)) {
                    return value;
                }
            }
            return valueOf(name);
        }
    }

    public static final class Expedition {
        public UUID whose;
        public long began;
        public int norm;
        public final int[] share2 = new int[3];
        public final int[] mines = new int[3];
        public OwnMine.Step step2 = OwnMine.Step.DOWN;
        public OwnMine.Goal goals2 = OwnMine.Goal.ALL;
        public boolean behindMe;
        public String throwName = "";
        public long notEarly = -1L;
        public boolean guest;
        public int droveAway2;
        public final int[] kind2 = new int[3 * OwnMine.KIND];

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

            if (belt == 2 || this.goals2 == OwnMine.Goal.TOP) {
                return true;
            }

            int kind = which.ordinal();
            int all2 = 0;

            for (int i = 0; i < 3; i++) {
                all2 += this.kind2[i * OwnMine.KIND + kind];
            }

            return this.kind2[belt * OwnMine.KIND + kind] < (this.share2[belt] + 1) / 2 && all2 < (this.norm + 2) / 3;
        }

        public void againCarryDown(int belt) {
            for (int higher = 0; higher < belt; higher++) {
                int remainder = this.share2[higher] - this.mines[higher];
                if (remainder > 0) {
                    this.share2[higher] = this.share2[higher] - remainder;
                    this.share2[belt] = this.share2[belt] + remainder;
                }
            }
        }

        public void diggingOut(int belt, Underground.Ore which) {
            this.mines[belt]++;
            this.kind2[belt * OwnMine.KIND + which.ordinal()]++;
        }

        public boolean gathered() {
            if (this.all2() >= this.norm) {
                return true;
            }

            for (int i = 0; i < 3; i++) {
                if (this.must(i)) {
                    return false;
                }
            }

            return true;
        }

        public boolean go2() {
            return this.step2 != OwnMine.Step.AT_MET;
        }
    }

    public record DroveOff(BlockPos angry, List<BlockPos> wall, long whenName) {
    }

    public enum Step {
        PLACE("МЕСТО"),
        DOWN("ВНИЗ"),
        UP("НАВЕРХ"),
        FROM_GIVE("ОТДАТЬ"),
        AT_MET("ПРИ_ВСТРЕЧЕ");

        public final String savedName;

        Step(String savedName) {
            this.savedName = savedName;
        }

        public static Step fromSavedName(String name) {
            for (Step value : values()) {
                if (value.savedName.equals(name)) {
                    return value;
                }
            }
            return valueOf(name);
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
            this.platform = platform.immutable();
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
            return this.platform.offset(OwnMine.SIDES[d][0] * i, 0, OwnMine.SIDES[d][1] * i);
        }

        private BlockPos inBranch(int corridor, int by, int side, int j) {
            int d = side == 0 ? this.along : (this.along + 2) % 4;
            return this.inCorridor(corridor, by).offset(OwnMine.SIDES[d][0] * j, 0, OwnMine.SIDES[d][1] * j);
        }

        public OwnMine.WorkingFace next() {
            if (this.platform == null) {
                return null;
            }

            for (int toward = 0; toward < 2; toward++) {
                if (!this.closes2[toward]) {
                    int by = this.length[toward];
                    if (by > 0 && by % 4 == 0 && this.branchTo[toward] < by) {
                        for (int side = 0; side < 2; side++) {
                            int m = toward * 2 + side;
                            if (!this.branchCloses[m] && this.branch[m] < 16) {
                                return new OwnMine.WorkingFace(this.inBranch(toward, by, side, this.branch[m]), this.inBranch(toward, by, side, this.branch[m] + 1), toward, side);
                            }
                        }

                        this.branchTo[toward] = by;

                        for (int side = 0; side < 2; side++) {
                            this.branch[toward * 2 + side] = 0;
                            this.branchCloses[toward * 2 + side] = false;
                        }
                    }

                    if (by < 64) {
                        return new OwnMine.WorkingFace(this.inCorridor(toward, by), this.inCorridor(toward, by + 1), toward, -1);
                    }

                    this.closes2[toward] = true;
                }
            }

            return null;
        }

        void pastTense(OwnMine.WorkingFace z2) {
            if (z2.branch() < 0) {
                this.length[z2.corridor()]++;
            } else {
                this.branch[z2.corridor() * 2 + z2.branch()]++;
            }
        }

        void springy2(OwnMine.WorkingFace z2) {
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

            for (int toward = 0; toward < 2; toward++) {
                int d = this.aside(toward);
                if ((feet.getX() - this.platform.getX()) * OwnMine.SIDES[d][0] + (feet.getZ() - this.platform.getZ()) * OwnMine.SIDES[d][1] > 0) {
                    return toward;
                }
            }

            return -1;
        }

        // Клетка (ноги или голова) коридора или ветки этого этажа по разметке: Боря её выкопает или уже выкопал
        boolean planned(BlockPos where) {
            if (this.platform == null) {
                return false;
            }

            int dy = where.getY() - this.platform.getY();
            if (dy < 0 || dy > 1) {
                return false;
            }

            int dx = where.getX() - this.platform.getX();
            int dz = where.getZ() - this.platform.getZ();
            int across = dx * OwnMine.SIDES[this.along][0] + dz * OwnMine.SIDES[this.along][1];
            for (int toward = 0; toward < 2; toward++) {
                int d = this.aside(toward);
                int by = dx * OwnMine.SIDES[d][0] + dz * OwnMine.SIDES[d][1];
                if (by < 1 || by > 64) {
                    continue;
                }

                if (across == 0 || by % 4 == 0 && Math.abs(across) <= 16) {
                    return true;
                }
            }

            return false;
        }

        List<BlockPos> cell2() {
            List<BlockPos> cell2 = new ArrayList<>();
            if (this.platform == null) {
                return cell2;
            }

            for (int toward = 0; toward < 2; toward++) {
                for (int i = 1; i <= this.length[toward]; i++) {
                    cell2.add(this.inCorridor(toward, i));
                    if (i % 4 == 0) {
                        for (int side = 0; side < 2; side++) {
                            int to = i <= this.branchTo[toward] ? 16 : (i == this.length[toward] ? this.branch[toward * 2 + side] : 0);

                            for (int j = 1; j <= to; j++) {
                                cell2.add(this.inBranch(toward, i, side, j));
                            }
                        }
                    }
                }
            }

            return cell2;
        }

        CompoundTag save() {
            CompoundTag tr = new CompoundTag();
            if (this.platform != null) {
                tr.putLong("landing", this.platform.asLong());
                tr.putInt("along", this.along);
                tr.putIntArray("length", this.length);
                tr.putIntArray("branchesUpTo", this.branchTo);
                tr.putIntArray("branch", this.branch);
                tr.putByteArray("closed", new byte[]{(byte)(this.closes2[0] ? 1 : 0), (byte)(this.closes2[1] ? 1 : 0)});
                byte[] BRANCH = new byte[4];

                for (int i = 0; i < 4; i++) {
                    BRANCH[i] = (byte)(this.branchCloses[i] ? 1 : 0);
                }

                tr.putByteArray("branchClosed", BRANCH);
            }

            return tr;
        }

        void load(CompoundTag tr) {
            this.platform = null;
            Arrays.fill(this.length, 0);
            Arrays.fill(this.closes2, false);
            Arrays.fill(this.branchTo, 0);
            Arrays.fill(this.branch, 0);
            Arrays.fill(this.branchCloses, false);
            if (tr.contains("landing")) {
                this.platform = BlockPos.of(tr.getLong("landing"));
                this.along = Math.floorMod(tr.getInt("along"), 4);
                int[] length = tr.getIntArray("length");
                int[] branchTo = tr.getIntArray("branchesUpTo");
                int[] branch = tr.getIntArray("branch");
                byte[] closes2 = tr.getByteArray("closed");
                byte[] BRANCH = tr.getByteArray("branchClosed");

                for (int i = 0; i < 2; i++) {
                    this.length[i] = i < length.length ? Math.max(0, Math.min(64, length[i])) : 0;
                    this.branchTo[i] = i < branchTo.length ? branchTo[i] : 0;
                    this.closes2[i] = i < closes2.length && closes2[i] != 0;
                }

                for (int i = 0; i < 4; i++) {
                    this.branch[i] = i < branch.length ? Math.max(0, Math.min(16, branch[i])) : 0;
                    this.branchCloses[i] = i < BRANCH.length && BRANCH[i] != 0;
                }
            }
        }
    }
}
