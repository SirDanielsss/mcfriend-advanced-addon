package net.donila.friend.task;

import net.donila.friend.platform.Platform;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.Map.Entry;
import net.donila.friend.McFriend;
import net.donila.friend.diary.Where;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.entity.BoryaSack;
import net.donila.friend.home.Placed;
import net.donila.friend.item.FormerOwnerPickaxe;
import net.donila.friend.meter.Tiredness;
import net.donila.friend.move.Heat;
import net.donila.friend.move.Terrain;
import net.donila.friend.skills.MineProgress;
import net.donila.friend.skills.OpenSkills;
import net.donila.friend.talk.Lines;
import net.donila.friend.talk.Remark;
import net.minecraft.core.BlockPos;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.PickaxeItem;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.ClipContext.Block;
import net.minecraft.world.level.ClipContext.Fluid;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.FallingBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult.Type;
import net.minecraft.world.phys.Vec3;

public final class Pickaxe {
    public static final long IN_PLACE_MUST = 12000L;
    public static final long IN_PLACE_SELF = 36000L;
    public static final double IN_PLACE_NEAREST = 20.0;
    public static final int ORE_MUST = 2;
    static final long REMEMBERS_SHOW = 24000L;
    static final int SHOW = 32;
    static final String IRON = "к3";
    private final List<Pickaxe.Shown> show = new ArrayList<>();
    boolean windowWait;
    private final Map<Item, Integer> own2 = new LinkedHashMap<>();
    BlockPos selfOffFrom;
    static final double LEASH = 16.0;
    static final int ORE_VEIN_TICK = 600;
    static final double OFF_FROM_YOU_DAT = 24.0;
    static final long YOU_OPENED_WAIT = 100L;
    static final long THROW_NOT_TOUCHES_IT = 3600L;
    static final long NOT_TOOK_OUT = 1200L;
    static final int LAVA_AROUND = 2;
    static final int LAVA_UNDER = 4;
    long griefTo = -1L;
    Pickaxe.Vein oreVein;
    final Set<BlockPos> floorKnockedOut = new LinkedHashSet<>();
    final Set<BlockPos> placeLava = new HashSet<>();
    boolean crackleWillSay;
    private final Map<BlockPos, Long> notTouchesIt = new HashMap<>();
    final Set<BlockPos> my = new HashSet<>();
    final Set<Long> badPlace = new HashSet<>();
    private final List<Pickaxe.YouBroke> youBroke = new ArrayList<>();
    private int searchIn = -1073741824;
    private BlockPos found2;
    public static boolean skillOnPrepWall;
    private static final boolean WALL = System.getProperty("fabric-api.gametest") != null;
    boolean otherPickaxe;
    private static final double[] POINT_FACES = new double[]{0.0, -0.35, 0.35};
    static final double NEAREST = 2.5;
    static final double HAND_BUILDING = 3.7;
    private String selfLogBook;
    private int selfLogBookIn = -1073741824;
    private final Map<BlockPos, int[]> banOffFrom = new HashMap<>();
    private final Map<BlockPos, Integer> deferred2 = new HashMap<>();
    Item show2;
    private boolean afterLoaded = true;
    long oreYouDatIn = -1L;
    UUID oreYouDatWhomDat;
    static final long ASKED_ACROSS_PREP = 1200L;
    long brokeIn = -1L;
    boolean askedBehindDescent;
    private boolean wasMasterN;
    static final int BED_NEARBY = 8;
    static final long BED_FRESH = 2400L;
    static final double YOU_THERE = 8.0;
    BlockPos bedAfterSleep;
    boolean youWasThere;
    long wokeIn = -1L;
    boolean carryBed;
    public BlockPos thankedBehind;
    private boolean willSayNoSecond;

    static Player you(ServerLevel world3, BoryaEntity who, double nearest) {
        return world3.getNearestPlayer(who.getX(), who.getY(), who.getZ(), nearest, who2 -> EntitySelector.NO_SPECTATORS.test(who2) && who2.isAlive());
    }

    static boolean inPlace(ServerLevel world3, BoryaEntity who, Player you) {
        return you != null && who.distanceTo(you) <= 20.0 && Where.inMine(world3, who.blockPosition()) && Where.inMine(world3, you.blockPosition());
    }

    public static boolean can() {
        return MineProgress.take("к1");
    }

    public static boolean timeToLearns() {
        if (!can() && OpenSkills.mine()) {
            long inPlace = MineProgress.inPlaceInMine();
            return inPlace >= 36000L || inPlace >= 12000L && MineProgress.oreLearns().size() >= 2;
        } else {
            return false;
        }
    }

    public void tick(BoryaEntity who) {
        if (who.level() instanceof ServerLevel world3 && who.tickCount % 20 == 0) {
            if (OpenSkills.mine() && !can()) {
                Player you = you(world3, who, 20.0);
                if (inPlace(world3, who, you)) {
                    boolean was = timeToLearns();
                    long became = MineProgress.plusInPlace(20L);
                    if (became % 1200L < 20L) {
                        McFriend.LOGGER
                            .info(
                                "Боря: учёба кирке — вместе в шахте {} мин, руд {} {}",
                                new Object[]{became / 1200L, MineProgress.oreLearns().size(), MineProgress.oreLearns()}
                            );
                    }

                    if (!was && timeToLearns()) {
                        McFriend.LOGGER.info("Боря: учёба кирке — пора: вместе {} мин, руды {}", became / 1200L, MineProgress.oreLearns());
                    }
                }
            }

            this.show.removeIf(p -> world3.getGameTime() - p.whenName() > 24000L);
            if (!this.my.isEmpty() && !who.mine().locked()) {
                this.my.clear();
            }

            this.askedPickaxe(world3, who);
            this.noSecond(world3, who);
            if (this.afterLoaded) {
                this.afterLoaded = false;
                if (show3(who.getOffhandItem()) && !(who.tasks().current() instanceof Mines)) {
                    this.show2 = who.getOffhandItem().getItem();
                    byTakeShow(who);
                }
            }

            if (this.windowWait && Underground.free(who) && !who.bubble().say()) {
                Player you = you(world3, who, 64.0);
                if (you != null) {
                    this.windowWait = false;
                    LearnsToDig.sentOffWindow(you);
                }
            }
        }
    }

    public void show(BoryaEntity who, BlockPos where, Underground.Ore which) {
        if (where != null && which != null && !can()) {
            this.show.add(new Pickaxe.Shown(where.immutable(), which, who.level().getGameTime()));

            while (this.show.size() > 32) {
                this.show.remove(0);
            }
        }
    }

    public static void underKey() {
        Platform.get().events().blockBroken((world3, you, where, what, block) -> {
            if (world3 instanceof ServerLevel server && !you.isSpectator()) {
                boolean ore = oreAny(what);

                for (BoryaEntity borya : server.getEntitiesOfClass(BoryaEntity.class, you.getBoundingBox().inflate(24.0))) {
                    borya.pickaxe().youBrokeBlock(server, where);
                    if (ore) {
                        borya.pickaxe().youMines(server, borya, you, where, what);
                    }
                }
            }
        });
    }

    static boolean oreAny(BlockState s) {
        return s.is(BlockTags.COAL_ORES)
            || s.is(BlockTags.IRON_ORES)
            || s.is(BlockTags.COPPER_ORES)
            || s.is(BlockTags.GOLD_ORES)
            || s.is(BlockTags.REDSTONE_ORES)
            || s.is(BlockTags.LAPIS_ORES)
            || s.is(BlockTags.DIAMOND_ORES)
            || s.is(BlockTags.EMERALD_ORES);
    }

    void youMines(ServerLevel world3, BoryaEntity who, Player you, BlockPos where, BlockState what) {
        if (OpenSkills.mine() && inPlace(world3, who, you)) {
            if (!MineProgress.take("к3")) {
                int levelN = MineProgress.addExperience(1);
                McFriend.LOGGER
                    .info(
                        "Боря: шахта — ты добыл руду при мне, +1 опыта ({} из {}{})",
                        new Object[]{MineProgress.experience(), MineProgress.needExperience(), levelN > 0 ? ", уровень " + levelN : ""}
                    );
            }

            Underground.Ore which = Underground.ore(what);
            if (which != null && !can()) {
                for (Pickaxe.Shown p : this.show) {
                    if (p.which() == which && nearest(p.where(), where)) {
                        if (MineProgress.plusOre(which.mark)) {
                            McFriend.LOGGER
                                .info(
                                    "Боря: учёба кирке — ты добыл руду, что я показал: {} (всего {} {})",
                                    new Object[]{which.mark, MineProgress.oreLearns().size(), MineProgress.oreLearns()}
                                );
                        }

                        return;
                    }
                }
            }
        }
    }

    private static boolean nearest(BlockPos shown, BlockPos where) {
        return shown.distSqr(where) <= 64.0;
    }

    public void mines(Item what, int howMany) {
        if (howMany > 0) {
            this.own2.merge(what, howMany, Integer::sum);
        }
    }

    public int own2(BoryaEntity who, Item what) {
        Integer n = this.own2.get(what);
        return n == null ? 0 : Math.min(n, howManyByHim(who, what));
    }

    public Map<Item, Integer> own2(BoryaEntity who) {
        Map<Item, Integer> exists = new LinkedHashMap<>();

        for (Item what : this.own2.keySet()) {
            int n = this.own2(who, what);
            if (n > 0) {
                exists.put(what, n);
            }
        }

        return exists;
    }

    public void fromGave(Item what, int howMany) {
        Integer n = this.own2.get(what);
        if (n != null) {
            if (n - howMany <= 0) {
                this.own2.remove(what);
            } else {
                this.own2.put(what, n - howMany);
            }
        }
    }

    static int howManyByHim(BoryaEntity who, Item what) {
        int n = 0;
        if (who.getMainHandItem().is(what)) {
            n += who.getMainHandItem().getCount();
        }

        for (int i = 0; i < who.bag().getContainerSize(); i++) {
            if (who.bag().getItem(i).is(what)) {
                n += who.bag().getItem(i).getCount();
            }
        }

        return n;
    }

    boolean self() {
        return this.selfOffFrom != null;
    }

    boolean myOreVein(BlockPos where) {
        return this.my.stream().anyMatch(m -> m.distSqr(where) <= 9.0);
    }

    public static int tierPickaxe() {
        if (!howWiggle()) {
            return 5;
        } else if (MineProgress.take("к5")) {
            return 5;
        } else if (MineProgress.take("к4")) {
            return 4;
        } else if (MineProgress.take("к3")) {
            return 3;
        } else if (MineProgress.take("к2")) {
            return 2;
        } else {
            return can() ? 1 : 0;
        }
    }

    public static boolean howWiggle() {
        return !WALL || skillOnPrepWall;
    }

    public static boolean masterNInDoes(BoryaEntity who) {
        return howWiggle() && can() && existsMasterN(who) && !who.pickaxe().otherPickaxe;
    }

    static boolean masterNNotTake(BoryaEntity who, BlockState s) {
        return howWiggle() && can() && existsMasterN(who) && !FormerOwnerPickaxe.newName().isCorrectToolForDrops(s);
    }

    static ItemStack reference() {
        if (MineProgress.take("к5")) {
            return new ItemStack(Items.NETHERITE_PICKAXE);
        } else if (MineProgress.take("к4")) {
            return new ItemStack(Items.DIAMOND_PICKAXE);
        } else if (MineProgress.take("к3")) {
            return new ItemStack(Items.IRON_PICKAXE);
        } else if (MineProgress.take("к2")) {
            return new ItemStack(Items.STONE_PICKAXE);
        } else {
            return can() ? new ItemStack(Items.WOODEN_PICKAXE) : ItemStack.EMPTY;
        }
    }

    static boolean alongSkill(BlockState s) {
        ItemStack eh = reference();
        return !eh.isEmpty() && Underground.ore(s) != null && eh.isCorrectToolForDrops(s);
    }

    static boolean existsThan(BoryaEntity who, BlockState s) {
        if (fit(who.getMainHandItem(), s)) {
            return true;
        }

        for (int i = 0; i < who.bag().getContainerSize(); i++) {
            if (fit(who.bag().getItem(i), s)) {
                return true;
            }
        }

        return false;
    }

    private static boolean fit(ItemStack toward, BlockState s) {
        return toward.getItem() instanceof PickaxeItem && !FormerOwnerPickaxe.hid(toward) && BoryaSack.alongStrength(toward) && toward.isCorrectToolForDrops(s);
    }

    static String whichNeed(BlockState s) {
        if (new ItemStack(Items.WOODEN_PICKAXE).isCorrectToolForDrops(s)) {
            return "деревянная кирка";
        } else if (new ItemStack(Items.STONE_PICKAXE).isCorrectToolForDrops(s)) {
            return "каменная кирка";
        } else {
            return new ItemStack(Items.IRON_PICKAXE).isCorrectToolForDrops(s) ? "железная кирка" : "алмазная кирка";
        }
    }

    static String whichCan() {
        if (MineProgress.take("к5")) {
            return "незеритовая кирка";
        } else if (MineProgress.take("к4")) {
            return "алмазная кирка";
        } else if (MineProgress.take("к3")) {
            return "железная кирка";
        } else {
            return MineProgress.take("к2") ? "каменная кирка" : "деревянная кирка";
        }
    }

    static boolean wasWould(BoryaEntity who, BlockState s) {
        return can() && alongSkill(s) && !existsThan(who, s);
    }

    static Pickaxe.Decision inPlaceShow(ServerLevel world3, BoryaEntity who, Player you, BlockPos b) {
        BlockState s = world3.getBlockState(b);
        return alongSkill(s) && existsThan(who, s) && !Tiredness.tired(who) && you != null && !(Vec3.atCenterOf(b).distanceTo(you.position()) > 24.0)
            ? decisionOreVein(world3, who, b)
            : null;
    }

    static Pickaxe.Decision decisionOreVein(ServerLevel world3, BoryaEntity who, BlockPos b) {
        Underground.Ore which = Underground.ore(world3.getBlockState(b));
        if (which == null) {
            return Pickaxe.Decision.SILENT;
        }

        Set<BlockPos> oreVein = Underground.oreVein(world3, b, which);
        Boolean lava = null;

        for (BlockPos toward : oreVein) {
            Boolean l = lavaBy(world3, who, toward);
            if (l != null) {
                lava = l || lava != null && lava;
                if (lava) {
                    break;
                }
            }
        }

        if (lava != null) {
            return lava ? Pickaxe.Decision.LAVA_BY : Pickaxe.Decision.LAVA_BEHIND;
        }

        for (BlockPos toward : oreVein) {
            if (waterBy(world3, toward)) {
                return Pickaxe.Decision.SILENT;
            }
        }

        return Pickaxe.Decision.WILL_GET;
    }

    static Boolean lavaBy(ServerLevel world3, BoryaEntity who, BlockPos ore) {
        Boolean saw = null;
        Vec3 eye2 = who.getEyePosition();
        int ray = 0;

        for (BlockPos toward : dangerCell(world3, ore)) {
            if (lava(world3, toward)) {
                if (saw == null) {
                    saw = false;
                }

                if (!saw && ray++ < 24) {
                    double top = world3.getFluidState(toward).getHeight(world3, toward);
                    saw = sawPoint(world3, who, eye2, new Vec3(toward.getX() + 0.5, toward.getY() + Math.max(0.05, top - 0.05), toward.getZ() + 0.5))
                        || sawPoint(world3, who, eye2, Vec3.atCenterOf(toward));
                }
            }
        }

        return saw;
    }

    static List<BlockPos> dangerCell(ServerLevel world3, BlockPos ore) {
        List<BlockPos> cell2 = new ArrayList<>();

        for (Direction d : Direction.values()) {
            cell2.add(ore.relative(d));
        }

        cell2.add(ore.below(2));
        return cell2;
    }

    static boolean lava(ServerLevel world3, BlockPos toward) {
        return world3.getFluidState(toward).is(FluidTags.LAVA);
    }

    static boolean lavaUnder(ServerLevel world3, BlockPos ore) {
        return lava(world3, ore.below()) || lava(world3, ore.below(2));
    }

    static boolean oreVeinAboveLava(ServerLevel world3, BlockPos b) {
        Underground.Ore which = Underground.ore(world3.getBlockState(b));
        if (which == null) {
            return false;
        }

        for (BlockPos toward : Underground.oreVein(world3, b, which)) {
            if (lavaUnder(world3, toward)) {
                return true;
            }
        }

        return false;
    }

    private static boolean sawPoint(ServerLevel world3, BoryaEntity who, Vec3 eye2, Vec3 point) {
        BlockHitResult ray = world3.clip(new ClipContext(eye2, point, Block.COLLIDER, Fluid.ANY, who));
        return ray.getType() != Type.MISS && world3.getFluidState(ray.getBlockPos()).is(FluidTags.LAVA);
    }

    static boolean waterBy(ServerLevel world3, BlockPos ore) {
        for (Direction d : Direction.values()) {
            if (world3.getFluidState(ore.relative(d)).is(FluidTags.WATER)) {
                return true;
            }
        }

        return false;
    }

    static boolean spillsWithTop(ServerLevel world3, BlockPos ore) {
        return world3.getBlockState(ore.above()).getBlock() instanceof FallingBlock;
    }

    static boolean oreWhether(ServerLevel world3, BlockPos b, Underground.Ore which) {
        return Underground.ore(world3.getBlockState(b)) == which;
    }

    static boolean opens(ServerLevel world3, BlockPos b) {
        for (Direction d : Direction.values()) {
            BlockPos BEFORE = b.relative(d);
            if (world3.getBlockState(BEFORE).getCollisionShape(world3, BEFORE).isEmpty() && world3.getFluidState(BEFORE).isEmpty()) {
                return true;
            }
        }

        return false;
    }

    static boolean mayUnderSelf(ServerLevel world3, BlockPos ore) {
        BlockPos under = ore.below();
        return net.minecraft.world.level.block.Block.isShapeFullBlock(world3.getBlockState(under).getCollisionShape(world3, under)) && world3.getFluidState(under).isEmpty() && !lavaUnder(world3, ore);
    }

    static boolean underByYou(Player you, BlockPos b) {
        if (you == null) {
            return false;
        }

        AABB body = you.getBoundingBox();
        AABB under = new AABB(body.minX, body.minY - 0.6, body.minZ, body.maxX, body.minY, body.maxZ);
        return under.intersects(new AABB(b));
    }

    static boolean willReachFor(ServerLevel world3, BoryaEntity who, Vec3 eye2, BlockPos b) {
        return willReachFor(world3, who, eye2, b, 4.5);
    }

    static boolean willReachFor(ServerLevel world3, BoryaEntity who, Vec3 eye2, BlockPos b, double hand) {
        if (new AABB(b).distanceToSqr(eye2) > hand * hand) {
            return false;
        }

        for (Direction d : Direction.values()) {
            BlockPos BEFORE = b.relative(d);
            if (world3.getBlockState(BEFORE).getCollisionShape(world3, BEFORE).isEmpty()) {
                Vec3 normal = new Vec3(d.getStepX(), d.getStepY(), d.getStepZ());
                Vec3 by = d.getAxis() == Axis.Y ? new Vec3(1.0, 0.0, 0.0) : new Vec3(0.0, 1.0, 0.0);
                Vec3 in = d.getAxis() == Axis.Z ? new Vec3(1.0, 0.0, 0.0) : new Vec3(0.0, 0.0, 1.0);

                for (double a : POINT_FACES) {
                    for (double bb : POINT_FACES) {
                        Vec3 point = Vec3.atCenterOf(b).add(normal.scale(0.45)).add(by.scale(a)).add(in.scale(bb));
                        if (!(eye2.subtract(point).dot(normal) <= 0.0)) {
                            BlockHitResult ray = world3.clip(new ClipContext(eye2, point, Block.COLLIDER, Fluid.NONE, who));
                            if (ray.getType() == Type.MISS || ray.getBlockPos().equals(b)) {
                                return true;
                            }
                        }
                    }
                }
            }
        }

        return false;
    }

    static BlockPos whereStands(ServerLevel world3, BoryaEntity who) {
        BlockPos ya = who.blockPosition();
        if (who.onGround() && !Terrain.standable(world3, ya, who.getBbHeight())) {
            AABB box = who.getBoundingBox();
            BlockPos best = null;
            double nearest = Double.MAX_VALUE;

            for (int x = Mth.floor(box.minX + 0.001); x <= Mth.floor(box.maxX - 0.001); x++) {
                for (int z = Mth.floor(box.minZ + 0.001); z <= Mth.floor(box.maxZ - 0.001); z++) {
                    BlockPos cell = new BlockPos(x, ya.getY(), z);
                    if (Terrain.standable(world3, cell, who.getBbHeight())) {
                        double far = who.distanceToSqr(x + 0.5, who.getY(), z + 0.5);
                        if (far < nearest) {
                            nearest = far;
                            best = cell;
                        }
                    }
                }
            }

            return best != null ? best : ya;
        } else {
            return ya;
        }
    }

    static Vec3 eyeIn(BoryaEntity who, BlockPos feet) {
        return Vec3.atBottomCenterOf(feet).add(0.0, who.getEyeHeight(), 0.0);
    }

    static BlockPos whereGettingUp(ServerLevel world3, BoryaEntity who, BlockPos b) {
        Heat heat = Heat.of(world3);
        boolean[] byLava = new boolean[1];
        BlockPos nearest = whereGettingUp(world3, who, b, 2.5, heat, byLava);
        return nearest == null && !byLava[0] ? whereGettingUp(world3, who, b, 4.2, heat, byLava) : nearest;
    }

    static boolean placeLava2(ServerLevel world3, BoryaEntity who, BlockPos b) {
        Heat heat = Heat.of(world3);
        boolean[] byLava = new boolean[1];
        if (whereGettingUp(world3, who, b, 2.5, heat, byLava) != null) {
            return false;
        }

        if (byLava[0]) {
            return true;
        }

        if (whereGettingUp(world3, who, b, 4.2, heat, byLava) != null) {
            return false;
        }

        if (byLava[0]) {
            return true;
        }

        boolean[] pointByLava = new boolean[1];
        return whereBuilding(world3, who, b, who.pickaxe().badPlace, heat, pointByLava) == null && pointByLava[0];
    }

    void byLava(ServerLevel world3, BlockPos b) {
        if (this.placeLava.size() > 256) {
            this.placeLava.clear();
        }

        this.placeLava.add(b.immutable());
        this.cannotReach2(world3, b);
    }

    static boolean nearest(BoryaEntity who, BlockPos place3, BlockPos b) {
        return new AABB(b).distanceToSqr(eyeIn(who, place3)) <= 6.250001;
    }

    private static BlockPos whereGettingUp(ServerLevel world3, BoryaEntity who, BlockPos b, double far2, Heat heat, boolean[] byLava) {
        boolean spills = spillsWithTop(world3, b);
        Set<Long> bad = who.pickaxe().badPlace;
        BlockPos best = null;
        double better = Double.MAX_VALUE;
        double hand = far2 * far2;

        for (BlockPos toward : BlockPos.betweenClosed(b.offset(-4, -6, -4), b.offset(4, 1, 4))) {
            if (!toward.equals(b)
                && !toward.below().equals(b)
                && !bad.contains(toward.asLong())
                && !lava(world3, toward.below())
                && !lava(world3, toward.below(2))
                && (!spills || toward.getX() != b.getX() || toward.getZ() != b.getZ() || toward.getY() >= b.getY())) {
                Vec3 eye2 = eyeIn(who, toward);
                if (!(new AABB(b).distanceToSqr(eye2) > hand)) {
                    double rate = toward.distSqr(who.blockPosition()) + 0.5 * Vec3.atCenterOf(b).distanceToSqr(eye2);
                    boolean hot = heat.body(toward) < 3;
                    if ((hot ? !byLava[0] : !(rate >= better)) && Terrain.standable(world3, toward, who.getBbHeight()) && willReachFor(world3, who, eye2, b)) {
                        if (hot) {
                            byLava[0] = true;
                        } else {
                            best = toward.immutable();
                            better = rate;
                        }
                    }
                }
            }
        }

        return best;
    }

    static BlockPos whereBuilding(ServerLevel world3, BoryaEntity who, BlockPos b) {
        return whereBuilding(world3, who, b, who.pickaxe().badPlace);
    }

    private static BlockPos whereBuilding(ServerLevel world3, BoryaEntity who, BlockPos b, Set<Long> bad) {
        return whereBuilding(world3, who, b, bad, Heat.of(world3), new boolean[1]);
    }

    private static BlockPos whereBuilding(ServerLevel world3, BoryaEntity who, BlockPos b, Set<Long> bad, Heat heat, boolean[] byLava) {
        if (!who.existsThanBuilding()) {
            return null;
        }

        boolean spills = spillsWithTop(world3, b);
        int growth = Mth.ceil(who.getBbHeight());
        double hand = 13.690000000000001;
        List<BlockPos> fit = new ArrayList<>();
        List<BlockPos> hot = new ArrayList<>();

        for (BlockPos toward : BlockPos.betweenClosed(b.offset(-4, -6, -4), b.offset(4, 2, 4))) {
            if (!toward.equals(b)
                && !toward.below().equals(b)
                && !bad.contains(toward.asLong())
                && (toward.getX() != b.getX() || toward.getZ() != b.getZ() || toward.getY() <= b.getY())
                && (!spills || toward.getX() != b.getX() || toward.getZ() != b.getZ() || toward.getY() >= b.getY())
                && !(new AABB(b).distanceToSqr(eyeIn(who, toward)) > hand)
                && !lava(world3, toward.below())
                && !lava(world3, toward.below(2))) {
                boolean empty = true;

                for (int y = 0; y < growth && empty; y++) {
                    BlockPos cell = toward.above(y);
                    empty = world3.getBlockState(cell).getCollisionShape(world3, cell).isEmpty() && world3.getFluidState(cell).isEmpty();
                }

                if (empty && !Terrain.standable(world3, toward, who.getBbHeight())) {
                    (heat.body(toward) < 3 ? hot : fit).add(toward.immutable());
                }
            }
        }

        BlockPos ya = who.blockPosition();
        fit.sort(Comparator.comparingDouble(kx -> kx.distSqr(ya) + 0.5 * Vec3.atCenterOf(b).distanceToSqr(eyeIn(who, kx))));

        for (BlockPos toward : fit) {
            if (willReachFor(world3, who, eyeIn(who, toward), b, 3.7)) {
                return toward;
            }
        }

        for (BlockPos toward : hot) {
            if (willReachFor(world3, who, eyeIn(who, toward), b, 3.7)) {
                byLava[0] = true;
                break;
            }
        }

        return null;
    }

    BlockPos found(ServerLevel world3, BoryaEntity who) {
        if (who.tickCount - this.searchIn < 20 && who.tickCount >= this.searchIn) {
            return this.found2;
        }

        this.searchIn = who.tickCount;
        this.found2 = this.search(world3, who);
        return this.found2;
    }

    private BlockPos search(ServerLevel world3, BoryaEntity who) {
        boolean self = this.self();
        if (can() && !Tiredness.tired(who) && (self || Cramped.underGround(world3, who.blockPosition())) && !(who.getHealth() <= who.getMaxHealth() / 2.0F)) {
            Player you = you(world3, who, 40.0);
            if (you == null && !self) {
                return null;
            }

            long now2 = world3.getGameTime();
            this.notTouchesIt.values().removeIf(to -> to <= now2);
            this.tookOffBanAlongPlace();
            this.youBroke.removeIf(tr -> now2 - tr.whenName() > 100L);
            Vec3 eye2 = who.getEyePosition();
            BlockPos center = BlockPos.containing(eye2);
            int r = 16;
            List<BlockPos> fit = new ArrayList<>();
            MutableBlockPos toward = new MutableBlockPos();

            for (int dx = -r; dx <= r; dx++) {
                for (int dy = -r; dy <= r; dy++) {
                    for (int dz = -r; dz <= r; dz++) {
                        if (dx * dx + dy * dy + dz * dz <= r * r) {
                            toward.set(center.getX() + dx, center.getY() + dy, center.getZ() + dz);
                            BlockState s = world3.getBlockState(toward);
                            if (alongSkill(s)
                                && !this.notTouchesIt.containsKey(toward)
                                && (self ? !(toward.distSqr(this.selfOffFrom) > 256.0) : !(Vec3.atCenterOf(toward).distanceTo(you.position()) > 24.0))) {
                                fit.add(toward.immutable());
                            }
                        }
                    }
                }
            }

            fit.sort(Comparator.comparingDouble(bX -> Vec3.atCenterOf(bX).distanceToSqr(eye2)));
            Set<BlockPos> past = new HashSet<>();
            int notSee = 0;
            int notTake = 0;
            int lavaWater = 0;

            for (BlockPos b : fit) {
                if (past.contains(b)) {
                    lavaWater++;
                } else {
                    BlockState s = world3.getBlockState(b);
                    if (!existsThan(who, s)) {
                        notTake++;
                    } else if (!Underground.saw2(world3, who, b)) {
                        notSee++;
                    } else if (!who.underGround().youBreaksOreVein(b) && !underByYou(you, b) && !Placed.of(world3).exists(b) && !this.youOpenedRecently(b)) {
                        Pickaxe.Decision r2 = decisionOreVein(world3, who, b);
                        if (r2 == Pickaxe.Decision.WILL_GET) {
                            return b;
                        }

                        past.addAll(Underground.oreVein(world3, b, Underground.ore(s)));
                        lavaWater++;
                        if (!self && (r2 == Pickaxe.Decision.LAVA_BY || r2 == Pickaxe.Decision.LAVA_BEHIND) && who.underGround().lavaShow(world3, who, b, r2)) {
                            return null;
                        }
                    }
                }
            }

            if (self && !fit.isEmpty()) {
                String result = fit.size() + " бл, не вижу " + notSee + ", у лавы или воды " + lavaWater + ", кирка не берёт " + notTake;
                if (!result.equals(this.selfLogBook) && who.tickCount - this.selfLogBookIn >= 200) {
                    this.selfLogBook = result;
                    this.selfLogBookIn = who.tickCount;
                    McFriend.LOGGER
                        .info(
                            "Боря: добыча — руда не дальше {} бл от моего хода: {}; не беру; я в {}, смотрю от {}",
                            new Object[]{16, result, who.blockPosition().toShortString(), this.selfOffFrom.toShortString()}
                        );
                }
            }

            return null;
        } else {
            return null;
        }
    }

    private boolean youOpenedRecently(BlockPos b) {
        for (Pickaxe.YouBroke tr : this.youBroke) {
            if (tr.where().distSqr(b) <= 3.0) {
                return true;
            }
        }

        return false;
    }

    void youBrokeBlock(ServerLevel world3, BlockPos where) {
        this.youBroke.add(new Pickaxe.YouBroke(where.immutable(), world3.getGameTime()));

        while (this.youBroke.size() > 32) {
            this.youBroke.remove(0);
        }
    }

    boolean began2(ServerLevel world3, BoryaEntity who, BlockPos began) {
        BlockState s = world3.getBlockState(began);
        Underground.Ore which = Underground.ore(s);
        if (which == null) {
            return false;
        }

        this.oreVein = new Pickaxe.Vein(Underground.oreVein(world3, began, which), which, s);
        this.my.addAll(this.oreVein.block2);
        this.badPlace.clear();
        this.deferred2.clear();
        this.found2 = null;
        this.searchIn = -1073741824;
        McFriend.LOGGER
            .info(
                "Боря: добыча — беру жилу: {} в {}, блоков {}, ты в {} бл",
                new Object[]{
                    which.mark,
                    began.toShortString(),
                    this.oreVein.block2.size(),
                    String.format(Locale.ROOT, "%.0f", Math.sqrt(began.distToCenterSqr(who.position())))
                }
            );
        return true;
    }

    BlockPos next(ServerLevel world3, BoryaEntity who, BlockPos pastTense) {
        if (this.oreVein == null) {
            return null;
        }

        Player you = you(world3, who, 64.0);
        Vec3 eye2 = who.getEyePosition();
        BlockPos best = null;
        double nearest = Double.MAX_VALUE;

        for (BlockPos b : this.oreVein.block2) {
            double d3 = Vec3.atCenterOf(b).distanceToSqr(eye2);
            if (!(d3 >= nearest)
                && oreWhether(world3, b, this.oreVein.which)
                && opens(world3, b)
                && !this.notTouchesIt.containsKey(b)
                && !underByYou(you, b)
                && !Placed.of(world3).exists(b)
                && lavaBy(world3, who, b) == null
                && !waterBy(world3, b)
                && !this.deferred(b)) {
                best = b;
                nearest = d3;
            }
        }

        return best;
    }

    int remained(ServerLevel world3) {
        if (this.oreVein == null) {
            return 0;
        }

        int n = 0;

        for (BlockPos b : this.oreVein.block2) {
            if (oreWhether(world3, b, this.oreVein.which)) {
                n++;
            }
        }

        return n;
    }

    boolean dugTo2(ServerLevel world3, BoryaEntity who) {
        return this.oreVein != null
            && (this.self() || you(world3, who, 24.0) != null)
            && who.getHealth() > who.getMaxHealth() / 2.0F
            && !Tiredness.tired(who)
            && existsThan(who, this.oreVein.sample)
            && this.remained(world3) > 0
            && this.oreVein.withoutYouDat <= 600;
    }

    void throwName2(ServerLevel world3, String whySo) {
        if (this.oreVein != null) {
            long to = world3.getGameTime() + (this.self() ? 24000L : 3600L);

            for (BlockPos b : this.oreVein.block2) {
                this.notTouchesIt.put(b, to);
            }

            McFriend.LOGGER
                .info(
                    "Боря: добыча — бросаю жилу ({}): {}, добыл {}, копал {} с",
                    new Object[]{whySo, this.oreVein.which.mark, this.oreVein.mines, this.oreVein.tick2 / 20}
                );
            this.deferred2.clear();
            this.oreVein = null;
        }
    }

    void dugTo(ServerLevel world3) {
        if (this.oreVein != null) {
            for (BlockPos b : this.deferred2.keySet()) {
                if (oreWhether(world3, b, this.oreVein.which)) {
                    this.cannotReach2(world3, b);
                }
            }
        }

        this.deferred2.clear();
        this.oreVein = null;
    }

    void cannotReach2(ServerLevel world3, BlockPos b) {
        this.notTouchesIt.put(b.immutable(), world3.getGameTime() + (this.self() ? 24000L : 1200L));
        if (this.self()) {
            int[] was = this.banOffFrom.get(b);
            this.banOffFrom.put(b.immutable(), new int[]{this.selfOffFrom.getX(), this.selfOffFrom.getY(), this.selfOffFrom.getZ(), was == null ? 0 : was[3] + 1});
        }
    }

    private void tookOffBanAlongPlace() {
        if (this.self() && !this.banOffFrom.isEmpty()) {
            for (Entry<BlockPos, int[]> e : this.banOffFrom.entrySet()) {
                int[] o = e.getValue();
                if (o[3] < 2 && this.selfOffFrom.distSqr(new BlockPos(o[0], o[1], o[2])) >= 9.0) {
                    this.notTouchesIt.remove(e.getKey());
                    o[3]++;
                    o[0] = -536870912;
                }
            }
        }
    }

    void deferred3(BlockPos b) {
        if (this.oreVein != null) {
            this.deferred2.put(b.immutable(), this.oreVein.mines);
        }
    }

    private boolean deferred(BlockPos b) {
        Integer was = this.deferred2.get(b);
        return was != null && this.oreVein != null && was >= this.oreVein.mines;
    }

    static BlockPos interference(ServerLevel world3, BoryaEntity who, BlockPos b) {
        Vec3 eye2 = who.getEyePosition();
        if (new AABB(b).distanceToSqr(eye2) > 20.25) {
            return null;
        }

        double[] shift = POINT_FACES;
        BlockPos best = null;
        double nearest = Double.MAX_VALUE;

        for (Direction d : Direction.values()) {
            BlockPos BEFORE = b.relative(d);
            if (world3.getBlockState(BEFORE).getCollisionShape(world3, BEFORE).isEmpty()) {
                Vec3 normal = new Vec3(d.getStepX(), d.getStepY(), d.getStepZ());
                Vec3 by = d.getAxis() == Axis.Y ? new Vec3(1.0, 0.0, 0.0) : new Vec3(0.0, 1.0, 0.0);
                Vec3 in = d.getAxis() == Axis.Z ? new Vec3(1.0, 0.0, 0.0) : new Vec3(0.0, 0.0, 1.0);

                for (double a : shift) {
                    for (double bb : shift) {
                        Vec3 point = Vec3.atCenterOf(b).add(normal.scale(0.45)).add(by.scale(a)).add(in.scale(bb));
                        if (!(eye2.subtract(point).dot(normal) <= 0.0)) {
                            BlockHitResult ray = world3.clip(new ClipContext(eye2, point, Block.COLLIDER, Fluid.NONE, who));
                            if (ray.getType() != Type.MISS && !ray.getBlockPos().equals(b)) {
                                BlockPos toward = ray.getBlockPos();
                                double far = toward.distSqr(b);
                                if (far < nearest && fitInterference(world3, who, toward, eye2)) {
                                    nearest = far;
                                    best = toward.immutable();
                                }
                            }
                        }
                    }
                }
            }
        }

        return best;
    }

    static BlockPos screen(ServerLevel world3, BoryaEntity who, BlockPos b) {
        Vec3 eye2 = who.getEyePosition();
        if (new AABB(b).distanceToSqr(eye2) > 20.25) {
            return null;
        }

        Player you = you(world3, who, 64.0);
        BlockPos best2 = null;
        double nearest = Double.MAX_VALUE;

        for (Direction d : Direction.values()) {
            Vec3 normal = new Vec3(d.getStepX(), d.getStepY(), d.getStepZ());
            if (!(eye2.subtract(Vec3.atCenterOf(b).add(normal.scale(0.5))).dot(normal) <= 0.0)) {
                BlockPos toward = b.relative(d);
                BlockState s = world3.getBlockState(toward);
                if (!s.getCollisionShape(world3, toward).isEmpty() && Underground.ore(s) == null && !underByYou(you, toward) && fitInterference(world3, who, toward, eye2)) {
                    BlockHitResult ray = world3.clip(new ClipContext(eye2, Vec3.atCenterOf(toward), Block.COLLIDER, Fluid.NONE, who));
                    if (ray.getType() != Type.MISS && ray.getBlockPos().equals(toward)) {
                        double far = Vec3.atCenterOf(toward).distanceToSqr(eye2);
                        if (far < nearest) {
                            nearest = far;
                            best2 = toward.immutable();
                        }
                    }
                }
            }
        }

        return best2;
    }

    private static boolean fitInterference(ServerLevel world3, BoryaEntity who, BlockPos toward, Vec3 eye2) {
        BlockState s = world3.getBlockState(toward);
        if (Terrain.natural(s)
            && !(s.getDestroySpeed(world3, toward) < 0.0F)
            && !(new AABB(toward).distanceToSqr(eye2) > 20.25)
            && !who.ownMine().floor2(toward)
            && !toward.equals(who.blockPosition().below())
            && !Placed.of(world3).exists(toward)
            && !(world3.getBlockState(toward.above()).getBlock() instanceof FallingBlock)) {
            for (Direction d : Direction.values()) {
                if (!world3.getFluidState(toward.relative(d)).isEmpty()) {
                    return false;
                }
            }

            return true;
        } else {
            return false;
        }
    }

    static BlockPos whereGettingUpWithoutRay(ServerLevel world3, BoryaEntity who, BlockPos b) {
        Heat heat = Heat.of(world3);
        BlockPos best = null;
        double better = Double.MAX_VALUE;
        double hand = 16.0;

        for (BlockPos toward : BlockPos.betweenClosed(b.offset(-4, -5, -4), b.offset(4, 1, 4))) {
            if (!toward.equals(b)
                && !toward.below().equals(b)
                && !lava(world3, toward.below())
                && !lava(world3, toward.below(2))
                && heat.body(toward) >= 3
                && !(new AABB(b).distanceToSqr(eyeIn(who, toward)) > hand)) {
                double rate = toward.distSqr(who.blockPosition()) + 0.5 * Vec3.atCenterOf(b).distanceToSqr(eyeIn(who, toward));
                if (rate < better && Terrain.standable(world3, toward, who.getBbHeight())) {
                    best = toward.immutable();
                    better = rate;
                }
            }
        }

        return best;
    }

    static String whySoRemained(ServerLevel world3, BoryaEntity who, BlockPos b) {
        String whySo = whySoRemainedBlock(world3, who, b);
        return who.ownMine().floor2(b) ? "в полу его хода; " + whySo : whySo;
    }

    private static String whySoRemainedBlock(ServerLevel world3, BoryaEntity who, BlockPos b) {
        if (lavaBy(world3, who, b) == null && !waterBy(world3, b)) {
            if (who.pickaxe().placeLava.contains(b)) {
                return "у лавы или воды (не берёт по правилу): встать можно только ближе трёх клеток к лаве";
            }

            BlockPos alongRule = null;
            double nearest = Double.MAX_VALUE;

            for (BlockPos toward : BlockPos.betweenClosed(b.offset(-4, -6, -4), b.offset(4, 2, 4))) {
                if (!toward.equals(b) && !toward.below().equals(b) && Terrain.standable(world3, toward, who.getBbHeight())) {
                    Vec3 eye2 = eyeIn(who, toward);
                    double far = new AABB(b).distanceToSqr(eye2);
                    if (far < nearest && far <= 20.25 && willReachFor(world3, who, eye2, b)) {
                        nearest = far;
                        alongRule = toward.immutable();
                    }
                }
            }

            if (alongRule != null) {
                return String.format(
                    Locale.ROOT, "место есть в %s, оттуда достаёт (%.1f бл): не дошёл или место записано плохим", alongRule.toShortString(), Math.sqrt(nearest)
                );
            }

            if (!who.existsThanBuilding()) {
                return "готового места нет, а строить нечем";
            }

            BlockPos point = whereBuilding(world3, who, b, Set.of());
            return point != null
                ? "точка для стройки есть в "
                    + point.toShortString()
                    + (
                        who.pickaxe().badPlace.contains(point.asLong())
                            ? ": записана плохой (ходок к ней не дошёл или оттуда не достал)"
                            : ": к ней не шёл или не дошёл"
                    )
                : "ни готового места, ни точки для стройки (грань в тесной щели или под точкой лава)";
        } else {
            return "у лавы или воды (не берёт по правилу)";
        }
    }

    static int[] remainedOpens(ServerLevel world3, BoryaEntity who, Pickaxe.Vein oreVein) {
        int[] tally = new int[3];

        for (BlockPos b : oreVein.block2) {
            if (oreWhether(world3, b, oreVein.which)) {
                tally[0]++;
                if (opens(world3, b)) {
                    tally[1]++;
                    if (lavaBy(world3, who, b) != null || waterBy(world3, b) || who.pickaxe().placeLava.contains(b)) {
                        tally[2]++;
                    }
                }
            }
        }

        return tally;
    }

    void badPlace2(BlockPos toward) {
        this.badPlace.add(toward.asLong());
    }

    static Map<Item, Integer> oreByHim(BoryaEntity who) {
        Map<Item, Integer> exists = new HashMap<>();
        if (Underground.ore2(who.getMainHandItem())) {
            exists.merge(who.getMainHandItem().getItem(), who.getMainHandItem().getCount(), Integer::sum);
        }

        for (int i = 0; i < who.bag().getContainerSize(); i++) {
            ItemStack s = who.bag().getItem(i);
            if (Underground.ore2(s)) {
                exists.merge(s.getItem(), s.getCount(), Integer::sum);
            }
        }

        return exists;
    }

    static boolean show3(ItemStack s) {
        return Mines.show3(s);
    }

    static void byTakeShow(BoryaEntity who) {
        who.show2(false);
        Received.byTakeFromHand(who);
        Pickaxe toward = who.pickaxe();
        if (toward.show2 != null && who.getOffhandItem().is(toward.show2)) {
            who.setItemSlot(EquipmentSlot.OFFHAND, ItemStack.EMPTY);
            who.setDropChance(EquipmentSlot.OFFHAND, 0.085F);
        }

        toward.show2 = null;
    }

    Player oreYouDat(BoryaEntity who) {
        Player you = this.oreYouDatWhomDat == null ? null : who.level().getPlayerByUUID(this.oreYouDatWhomDat);
        return you != null && you.isAlive() && !you.isSpectator() && who.distanceTo(you) <= 64.0 ? you : null;
    }

    static boolean existsMasterN(BoryaEntity who) {
        if (FormerOwnerPickaxe.she(who.getMainHandItem())) {
            return true;
        }

        for (int i = 0; i < who.bag().getContainerSize(); i++) {
            if (FormerOwnerPickaxe.she(who.bag().getItem(i))) {
                return true;
            }
        }

        return false;
    }

    public void broke(BoryaEntity who, Item what) {
        if (what instanceof PickaxeItem && who.level() instanceof ServerLevel world3) {
            boolean owners = this.wasMasterN && !existsMasterN(who);
            this.wasMasterN = existsMasterN(who);
            this.brokeIn = world3.getGameTime();
            if (owners) {
                this.griefTo = world3.getGameTime() + 60L;
            }

            Remark.say2(who, owners ? Lines.MINE_PICKAXE_OWNER_ALL : Lines.MINE_PICKAXE_ALL, null);
            McFriend.LOGGER.info("Боря: кирка сломалась — {}", owners ? "кирка хозяйки" : what);
        }
    }

    private void askedPickaxe(ServerLevel world3, BoryaEntity who) {
        this.wasMasterN = existsMasterN(who);
        if (!who.mine().locked()) {
            this.askedBehindDescent = false;
        }

        if (this.brokeIn >= 0L) {
            if (who.existsPickaxe()) {
                this.brokeIn = -1L;
            } else if (can()
                && who.mine().locked()
                && !this.askedBehindDescent
                && world3.getGameTime() - this.brokeIn >= 1200L
                && Underground.free(who)
                && !who.bubble().say()
                && you(world3, who, 24.0) != null) {
                if (Remark.say2(who, Lines.MINE_GIVE_PICKAXE, null, Set.of(), Set.of(), Map.of("кирка", whichCan()))) {
                    this.askedBehindDescent = true;
                    McFriend.LOGGER.info("Боря: кирка сломалась минуту назад, новой нет — прошу у тебя ({})", whichCan());
                }
            }
        }
    }

    public BlockPos youSetDownBed(BoryaEntity who) {
        if (who.level() instanceof ServerLevel world3) {
            for (BlockPos p : Placed.of(world3).fresh(who.blockPosition(), 8, world3.getGameTime() - 2400L)) {
                BlockState s = world3.getBlockState(p);
                if (s.getBlock() instanceof BedBlock) {
                    return AfterSleep.headboard(p, s);
                }
            }

            return null;
        } else {
            return null;
        }
    }

    public void wokeInMine(BoryaEntity who, ServerLevel world3, BlockPos bed) {
        Player you = you(world3, who, 512.0);
        this.bedAfterSleep = bed == null ? null : bed.immutable();
        this.youWasThere = you != null && who.distanceTo(you) <= 8.0;
        this.wokeIn = world3.getGameTime();
        McFriend.LOGGER.info("Боря: сон в шахте — выспался до 7, ты {}", you == null ? "далеко" : String.format(Locale.ROOT, "в %.0f бл", who.distanceTo(you)));
    }

    private void noSecond(ServerLevel world3, BoryaEntity who) {
        if (!who.mine().locked() || who.isSleeping() || !Sleep.youLayDown(world3, who)) {
            this.willSayNoSecond = false;
        } else if (!this.willSayNoSecond && Sleep.whereToLieDown(world3, who) == null && !who.bubble().say()) {
            this.willSayNoSecond = Remark.say2(who, Lines.DREAM_NO_SECOND, null);
            if (this.willSayNoSecond) {
                McFriend.LOGGER.info("Боря: сон в шахте — ты лёг, а второй кровати рядом нет");
            }
        }
    }

    public void save(CompoundTag tag) {
        ListTag list2 = new ListTag();

        for (Entry<Item, Integer> e : this.own2.entrySet()) {
            CompoundTag tr = new CompoundTag();
            tr.putString("id", BuiltInRegistries.ITEM.getKey(e.getKey()).toString());
            tr.putInt("n", e.getValue());
            list2.add(tr);
        }

        tag.put("КиркаСвояРуда", list2);
        ListTag show = new ListTag();

        for (Pickaxe.Shown p : this.show) {
            CompoundTag tr = new CompoundTag();
            tr.putLong("где", p.where().asLong());
            tr.putString("руда", p.which().savedName);
            tr.putLong("когда", p.whenName());
            show.add(tr);
        }

        tag.put("КиркаПоказал", show);
        tag.putBoolean("КиркаОкноЖдёт", this.windowWait);
        tag.putBoolean("КиркаТрещала", this.crackleWillSay);
        tag.putLong("КиркаСломалась", this.brokeIn);
        tag.putBoolean("КиркаПросил", this.askedBehindDescent);
        if (this.bedAfterSleep != null) {
            tag.putLong("КиркаКроватьСна", this.bedAfterSleep.asLong());
        }

        tag.putBoolean("КиркаТыБылТут", this.youWasThere);
        tag.putLong("КиркаПроснулся", this.wokeIn);
        tag.putBoolean("КиркаНесётКровать", this.carryBed);
    }

    public void load(CompoundTag tag) {
        this.own2.clear();

        for (Tag tr : tag.getList("КиркаСвояРуда", 10)) {
            CompoundTag toward = (CompoundTag)tr;
            ResourceLocation id = ResourceLocation.tryParse(toward.getString("id"));
            if (id != null && BuiltInRegistries.ITEM.containsKey(id) && toward.getInt("n") > 0) {
                this.own2.merge((Item)BuiltInRegistries.ITEM.get(id), toward.getInt("n"), Integer::sum);
            }
        }

        this.show.clear();

        for (Tag tr : tag.getList("КиркаПоказал", 10)) {
            CompoundTag toward = (CompoundTag)tr;

            try {
                this.show.add(new Pickaxe.Shown(BlockPos.of(toward.getLong("где")), Underground.Ore.fromSavedName(toward.getString("руда")), toward.getLong("когда")));
            } catch (IllegalArgumentException var6) {
            }
        }

        this.windowWait = tag.getBoolean("КиркаОкноЖдёт");
        this.crackleWillSay = tag.getBoolean("КиркаТрещала");
        this.brokeIn = tag.contains("КиркаСломалась") ? tag.getLong("КиркаСломалась") : -1L;
        this.askedBehindDescent = tag.getBoolean("КиркаПросил");
        this.bedAfterSleep = tag.contains("КиркаКроватьСна") ? BlockPos.of(tag.getLong("КиркаКроватьСна")) : null;
        this.youWasThere = tag.getBoolean("КиркаТыБылТут");
        this.wokeIn = tag.contains("КиркаПроснулся") ? tag.getLong("КиркаПроснулся") : -1L;
        this.carryBed = tag.getBoolean("КиркаНесётКровать");
    }

    static final class Vein {
        final Set<BlockPos> block2;
        final Underground.Ore which;
        final BlockState sample;
        int tick2;
        int withoutYouDat;
        int mines;

        Vein(Set<BlockPos> block2, Underground.Ore which, BlockState sample) {
            this.block2 = block2;
            this.which = which;
            this.sample = sample;
        }

        BlockState ore() {
            return this.sample;
        }
    }

    private record Shown(BlockPos where, Underground.Ore which, long whenName) {
    }

    public enum Decision {
        WILL_GET,
        LAVA_BEHIND,
        LAVA_BY,
        SILENT;
    }

    private record YouBroke(BlockPos where, long whenName) {
    }
}
