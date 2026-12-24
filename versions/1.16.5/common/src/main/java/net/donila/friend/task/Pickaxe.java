/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.task;
import net.minecraft.block.Blocks;
import net.donila.friend.platform.Platform;
import net.donila.friend.shim.Boxes;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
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
import net.donila.friend.task.Sleep;
import net.donila.friend.task.Mines;
import net.donila.friend.task.Underground;
import net.donila.friend.task.Received;
import net.donila.friend.task.AfterSleep;
import net.donila.friend.task.Cramped;
import net.donila.friend.task.LearnsToDig;
import net.minecraft.block.BedBlock;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.FallingBlock;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemConvertible;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.item.PickaxeItem;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtList;
import net.minecraft.predicate.entity.EntityPredicates;
import net.minecraft.util.registry.Registry;
import net.minecraft.tag.BlockTags;
import net.minecraft.tag.FluidTags;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.Identifier;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.Vec3i;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.world.BlockView;
import net.minecraft.world.RaycastContext;
import net.minecraft.world.World;

public final class Pickaxe {
    public static final long IN_PLACE_MUST = 12000L;
    public static final long IN_PLACE_SELF = 36000L;
    public static final double IN_PLACE_NEAREST = 20.0;
    public static final int ORE_MUST = 2;
    static final long REMEMBERS_SHOW = 24000L;
    static final int SHOW = 32;
    static final String IRON = "к3";
    private final List<Shown> show = new ArrayList<Shown>();
    boolean windowWait;
    private final Map<Item, Integer> own2 = new LinkedHashMap<Item, Integer>();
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
    Vein oreVein;
    final Set<BlockPos> floorKnockedOut = new LinkedHashSet<BlockPos>();
    final Set<BlockPos> placeLava = new HashSet<BlockPos>();
    boolean crackleWillSay;
    private final Map<BlockPos, Long> notTouchesIt = new HashMap<BlockPos, Long>();
    final Set<BlockPos> my = new HashSet<BlockPos>();
    final Set<Long> badPlace = new HashSet<Long>();
    private final List<YouBroke> youBroke = new ArrayList<YouBroke>();
    private int searchIn = -1073741824;
    private BlockPos found2;
    public static boolean skillOnPrepWall;
    private static final boolean WALL;
    boolean otherPickaxe;
    private static final double[] POINT_FACES;
    static final double NEAREST = 2.5;
    static final double HAND_BUILDING = 3.7;
    private String selfLogBook;
    private int selfLogBookIn = -1073741824;
    private final Map<BlockPos, int[]> banOffFrom = new HashMap<BlockPos, int[]>();
    private final Map<BlockPos, Integer> deferred2 = new HashMap<BlockPos, Integer>();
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

    static PlayerEntity you(ServerWorld world3, BoryaEntity who, double nearest) {
        return world3.getClosestPlayer(who.getX(), who.getY(), who.getZ(), nearest, who2 -> EntityPredicates.EXCEPT_SPECTATOR.test(who2) && who2.isAlive());
    }

    static boolean inPlace(ServerWorld world3, BoryaEntity who, PlayerEntity you) {
        return you != null && (double)who.distanceTo((Entity)you) <= 20.0 && Where.inMine(world3, who.getBlockPos()) && Where.inMine(world3, you.getBlockPos());
    }

    public static boolean can() {
        return MineProgress.take("к1");
    }

    public static boolean timeToLearns() {
        if (Pickaxe.can() || !OpenSkills.mine()) {
            return false;
        }
        long inPlace = MineProgress.inPlaceInMine();
        return inPlace >= 36000L || inPlace >= 12000L && MineProgress.oreLearns().size() >= 2;
    }

    public void tick(BoryaEntity who) {
        PlayerEntity you;
        ServerWorld world3;
        block11: {
            block10: {
                World world = who.getEntityWorld();
                if (!(world instanceof ServerWorld)) break block10;
                world3 = (ServerWorld)world;
                if (who.age % 20 == 0) break block11;
            }
            return;
        }
        if (OpenSkills.mine() && !Pickaxe.can() && Pickaxe.inPlace(world3, who, you = Pickaxe.you(world3, who, 20.0))) {
            boolean was = Pickaxe.timeToLearns();
            long became = MineProgress.plusInPlace(20L);
            if (became % 1200L < 20L) {
                McFriend.LOGGER.info("Боря: учёба кирке — вместе в шахте {} мин, руд {} {}", new Object[]{became / 1200L, MineProgress.oreLearns().size(), MineProgress.oreLearns()});
            }
            if (!was && Pickaxe.timeToLearns()) {
                McFriend.LOGGER.info("Боря: учёба кирке — пора: вместе {} мин, руды {}", (became / 1200L), MineProgress.oreLearns());
            }
        }
        this.show.removeIf(p -> world3.getTime() - p.whenName() > 24000L);
        if (!this.my.isEmpty() && !who.mine().locked()) {
            this.my.clear();
        }
        this.askedPickaxe(world3, who);
        this.noSecond(world3, who);
        if (this.afterLoaded) {
            this.afterLoaded = false;
            if (Pickaxe.show3(who.getOffHandStack()) && !(who.tasks().current() instanceof Mines)) {
                this.show2 = who.getOffHandStack().getItem();
                Pickaxe.byTakeShow(who);
            }
        }
        if (this.windowWait && Underground.free(who) && !who.bubble().say() && (you = Pickaxe.you(world3, who, 64.0)) != null) {
            this.windowWait = false;
            LearnsToDig.sentOffWindow(you);
        }
    }

    public void show(BoryaEntity who, BlockPos where, Underground.Ore which) {
        if (where == null || which == null || Pickaxe.can()) {
            return;
        }
        this.show.add(new Shown(where.toImmutable(), which, who.getEntityWorld().getTime()));
        while (this.show.size() > 32) {
            this.show.remove(0);
        }
    }

    public static void underKey() {
        Platform.get().events().blockBroken((world3, you, where, what, block) -> {
            ServerWorld server;
            block4: {
                block3: {
                    if (!(world3 instanceof ServerWorld)) break block3;
                    server = (ServerWorld)world3;
                    if (!you.isSpectator()) break block4;
                }
                return;
            }
            boolean ore = Pickaxe.oreAny(what);
            for (BoryaEntity borya : server.getNonSpectatingEntities(BoryaEntity.class, you.getBoundingBox().expand(24.0))) {
                borya.pickaxe().youBrokeBlock(server, where);
                if (!ore) continue;
                borya.pickaxe().youMines(server, borya, you, where, what);
            }
        });
    }

    static boolean oreAny(BlockState s) {
        return s.getBlock() == Blocks.COAL_ORE || s.getBlock() == Blocks.IRON_ORE || s.getBlock() == Blocks.AIR /* copper cut */ || s.getBlock() == Blocks.GOLD_ORE || s.getBlock() == Blocks.REDSTONE_ORE || s.getBlock() == Blocks.LAPIS_ORE || s.getBlock() == Blocks.DIAMOND_ORE || s.getBlock() == Blocks.EMERALD_ORE;
    }

    void youMines(ServerWorld world3, BoryaEntity who, PlayerEntity you, BlockPos where, BlockState what) {
        Underground.Ore which;
        if (!OpenSkills.mine() || !Pickaxe.inPlace(world3, who, you)) {
            return;
        }
        if (!MineProgress.take(IRON)) {
            int levelN = MineProgress.addExperience(1);
            McFriend.LOGGER.info("Боря: шахта — ты добыл руду при мне, +1 опыта ({} из {}{})", new Object[]{MineProgress.experience(), MineProgress.needExperience(), levelN > 0 ? ", уровень " + levelN : ""});
        }
        if ((which = Underground.ore(what)) == null || Pickaxe.can()) {
            return;
        }
        for (Shown p : this.show) {
            if (p.which() != which || !Pickaxe.nearest(p.where(), where)) continue;
            if (MineProgress.plusOre(which.mark)) {
                McFriend.LOGGER.info("Боря: учёба кирке — ты добыл руду, что я показал: {} (всего {} {})", new Object[]{which.mark, MineProgress.oreLearns().size(), MineProgress.oreLearns()});
            }
            return;
        }
    }

    private static boolean nearest(BlockPos shown, BlockPos where) {
        return shown.getSquaredDistance((Vec3i)where) <= 64.0;
    }

    public void mines(Item what, int howMany) {
        if (howMany > 0) {
            this.own2.merge(what, howMany, Integer::sum);
        }
    }

    public int own2(BoryaEntity who, Item what) {
        Integer n = this.own2.get(what);
        return n == null ? 0 : Math.min(n, Pickaxe.howManyByHim(who, what));
    }

    public Map<Item, Integer> own2(BoryaEntity who) {
        LinkedHashMap<Item, Integer> exists = new LinkedHashMap<Item, Integer>();
        for (Item what : this.own2.keySet()) {
            int n = this.own2(who, what);
            if (n <= 0) continue;
            exists.put(what, n);
        }
        return exists;
    }

    public void fromGave(Item what, int howMany) {
        Integer n = this.own2.get(what);
        if (n == null) {
            return;
        }
        if (n - howMany <= 0) {
            this.own2.remove(what);
        } else {
            this.own2.put(what, n - howMany);
        }
    }

    static int howManyByHim(BoryaEntity who, Item what) {
        int n = 0;
        if (who.getMainHandStack().getItem() == what) {
            n += who.getMainHandStack().getCount();
        }
        for (int i = 0; i < who.bag().size(); ++i) {
            if (!(who.bag().getStack(i).getItem() == what)) continue;
            n += who.bag().getStack(i).getCount();
        }
        return n;
    }

    boolean self() {
        return this.selfOffFrom != null;
    }

    boolean myOreVein(BlockPos where) {
        return this.my.stream().anyMatch(m -> m.getSquaredDistance((Vec3i)where) <= 9.0);
    }

    public static int tierPickaxe() {
        if (!Pickaxe.howWiggle()) {
            return 5;
        }
        if (MineProgress.take("к5")) {
            return 5;
        }
        if (MineProgress.take("к4")) {
            return 4;
        }
        if (MineProgress.take(IRON)) {
            return 3;
        }
        if (MineProgress.take("к2")) {
            return 2;
        }
        return Pickaxe.can() ? 1 : 0;
    }

    public static boolean howWiggle() {
        return !WALL || skillOnPrepWall;
    }

    public static boolean masterNInDoes(BoryaEntity who) {
        return Pickaxe.howWiggle() && Pickaxe.can() && Pickaxe.existsMasterN(who) && !who.pickaxe().otherPickaxe;
    }

    static boolean masterNNotTake(BoryaEntity who, BlockState s) {
        return Pickaxe.howWiggle() && Pickaxe.can() && Pickaxe.existsMasterN(who) && !FormerOwnerPickaxe.newName().isSuitableFor(s);
    }

    static ItemStack reference() {
        if (MineProgress.take("к5")) {
            return new ItemStack((ItemConvertible)Items.NETHERITE_PICKAXE);
        }
        if (MineProgress.take("к4")) {
            return new ItemStack((ItemConvertible)Items.DIAMOND_PICKAXE);
        }
        if (MineProgress.take(IRON)) {
            return new ItemStack((ItemConvertible)Items.IRON_PICKAXE);
        }
        if (MineProgress.take("к2")) {
            return new ItemStack((ItemConvertible)Items.STONE_PICKAXE);
        }
        return Pickaxe.can() ? new ItemStack((ItemConvertible)Items.WOODEN_PICKAXE) : ItemStack.EMPTY;
    }

    static boolean alongSkill(BlockState s) {
        ItemStack eh = Pickaxe.reference();
        return !eh.isEmpty() && Underground.ore(s) != null && eh.isSuitableFor(s);
    }

    static boolean existsThan(BoryaEntity who, BlockState s) {
        if (Pickaxe.fit(who.getMainHandStack(), s)) {
            return true;
        }
        for (int i = 0; i < who.bag().size(); ++i) {
            if (!Pickaxe.fit(who.bag().getStack(i), s)) continue;
            return true;
        }
        return false;
    }

    private static boolean fit(ItemStack toward, BlockState s) {
        return toward.getItem() instanceof PickaxeItem && !FormerOwnerPickaxe.hid(toward) && BoryaSack.alongStrength(toward) && toward.isSuitableFor(s);
    }

    static String whichNeed(BlockState s) {
        if (new ItemStack((ItemConvertible)Items.WOODEN_PICKAXE).isSuitableFor(s)) {
            return "деревянная кирка";
        }
        if (new ItemStack((ItemConvertible)Items.STONE_PICKAXE).isSuitableFor(s)) {
            return "каменная кирка";
        }
        return new ItemStack((ItemConvertible)Items.IRON_PICKAXE).isSuitableFor(s) ? "железная кирка" : "алмазная кирка";
    }

    static String whichCan() {
        if (MineProgress.take("к5")) {
            return "незеритовая кирка";
        }
        if (MineProgress.take("к4")) {
            return "алмазная кирка";
        }
        if (MineProgress.take(IRON)) {
            return "железная кирка";
        }
        return MineProgress.take("к2") ? "каменная кирка" : "деревянная кирка";
    }

    static boolean wasWould(BoryaEntity who, BlockState s) {
        return Pickaxe.can() && Pickaxe.alongSkill(s) && !Pickaxe.existsThan(who, s);
    }

    static Decision inPlaceShow(ServerWorld world3, BoryaEntity who, PlayerEntity you, BlockPos b) {
        BlockState s = world3.getBlockState(b);
        if (!Pickaxe.alongSkill(s) || !Pickaxe.existsThan(who, s) || Tiredness.tired(who) || you == null || Vec3d.ofCenter((Vec3i)b).distanceTo(you.getPos()) > 24.0) {
            return null;
        }
        return Pickaxe.decisionOreVein(world3, who, b);
    }

    static Decision decisionOreVein(ServerWorld world3, BoryaEntity who, BlockPos b) {
        BlockPos toward2;
        Boolean l;
        Underground.Ore which = Underground.ore(world3.getBlockState(b));
        if (which == null) {
            return Decision.SILENT;
        }
        Set<BlockPos> oreVein = Underground.oreVein((World)world3, b, which);
        Boolean lava = null;
        Iterator<BlockPos> iterator = oreVein.iterator();
        while (iterator.hasNext() && ((l = Pickaxe.lavaBy(world3, who, toward2 = iterator.next())) == null || !(lava = Boolean.valueOf(l != false || lava != null && lava != false)).booleanValue())) {
        }
        if (lava != null) {
            return lava != false ? Decision.LAVA_BY : Decision.LAVA_BEHIND;
        }
        for (BlockPos toward3 : oreVein) {
            if (!Pickaxe.waterBy(world3, toward3)) continue;
            return Decision.SILENT;
        }
        return Decision.WILL_GET;
    }

    static Boolean lavaBy(ServerWorld world3, BoryaEntity who, BlockPos ore) {
        Boolean saw = null;
        Vec3d eye2 = new Vec3d(who.getX(), who.getEyeY(), who.getZ());
        int ray = 0;
        for (BlockPos toward : Pickaxe.dangerCell(world3, ore)) {
            if (!Pickaxe.lava(world3, toward)) continue;
            if (saw == null) {
                saw = false;
            }
            if (saw.booleanValue() || ray++ >= 24) continue;
            double top = world3.getFluidState(toward).getHeight((BlockView)world3, toward);
            saw = Pickaxe.sawPoint(world3, who, eye2, new Vec3d((double)toward.getX() + 0.5, (double)toward.getY() + Math.max(0.05, top - 0.05), (double)toward.getZ() + 0.5)) || Pickaxe.sawPoint(world3, who, eye2, Vec3d.ofCenter((Vec3i)toward));
        }
        return saw;
    }

    static List<BlockPos> dangerCell(ServerWorld world3, BlockPos ore) {
        ArrayList<BlockPos> cell2 = new ArrayList<BlockPos>();
        for (Direction d : Direction.values()) {
            cell2.add(ore.offset(d));
        }
        cell2.add(ore.down(2));
        return cell2;
    }

    static boolean lava(ServerWorld world3, BlockPos toward) {
        return world3.getFluidState(toward).isIn(FluidTags.LAVA);
    }

    static boolean lavaUnder(ServerWorld world3, BlockPos ore) {
        return Pickaxe.lava(world3, ore.down()) || Pickaxe.lava(world3, ore.down(2));
    }

    static boolean oreVeinAboveLava(ServerWorld world3, BlockPos b) {
        Underground.Ore which = Underground.ore(world3.getBlockState(b));
        if (which == null) {
            return false;
        }
        for (BlockPos toward : Underground.oreVein((World)world3, b, which)) {
            if (!Pickaxe.lavaUnder(world3, toward)) continue;
            return true;
        }
        return false;
    }

    private static boolean sawPoint(ServerWorld world3, BoryaEntity who, Vec3d eye2, Vec3d point) {
        BlockHitResult ray = world3.raycast(new RaycastContext(eye2, point, RaycastContext.ShapeType.COLLIDER, RaycastContext.FluidHandling.ANY, (Entity)who));
        return ray.getType() != HitResult.Type.MISS && world3.getFluidState(ray.getBlockPos()).isIn(FluidTags.LAVA);
    }

    static boolean waterBy(ServerWorld world3, BlockPos ore) {
        for (Direction d : Direction.values()) {
            if (!world3.getFluidState(ore.offset(d)).isIn(FluidTags.WATER)) continue;
            return true;
        }
        return false;
    }

    static boolean spillsWithTop(ServerWorld world3, BlockPos ore) {
        return world3.getBlockState(ore.up()).getBlock() instanceof FallingBlock;
    }

    static boolean oreWhether(ServerWorld world3, BlockPos b, Underground.Ore which) {
        return Underground.ore(world3.getBlockState(b)) == which;
    }

    static boolean opens(ServerWorld world3, BlockPos b) {
        for (Direction d : Direction.values()) {
            BlockPos BEFORE = b.offset(d);
            if (!world3.getBlockState(BEFORE).getCollisionShape((BlockView)world3, BEFORE).isEmpty() || !world3.getFluidState(BEFORE).isEmpty()) continue;
            return true;
        }
        return false;
    }

    static boolean mayUnderSelf(ServerWorld world3, BlockPos ore) {
        BlockPos under = ore.down();
        return Block.isShapeFullCube((VoxelShape)world3.getBlockState(under).getCollisionShape((BlockView)world3, under)) && world3.getFluidState(under).isEmpty() && !Pickaxe.lavaUnder(world3, ore);
    }

    static boolean underByYou(PlayerEntity you, BlockPos b) {
        if (you == null) {
            return false;
        }
        Box body = you.getBoundingBox();
        Box under = new Box(body.minX, body.minY - 0.6, body.minZ, body.maxX, body.minY, body.maxZ);
        return under.intersects(new Box(b));
    }

    static boolean willReachFor(ServerWorld world3, BoryaEntity who, Vec3d eye2, BlockPos b) {
        return Pickaxe.willReachFor(world3, who, eye2, b, 4.5);
    }

    static boolean willReachFor(ServerWorld world3, BoryaEntity who, Vec3d eye2, BlockPos b, double hand) {
        Box box = new Box(b);
        if (Boxes.squaredDistanceTo(box, eye2) > hand * hand) {
            return false;
        }
        for (Direction d : Direction.values()) {
            BlockPos BEFORE = b.offset(d);
            if (!world3.getBlockState(BEFORE).getCollisionShape((BlockView)world3, BEFORE).isEmpty()) continue;
            Vec3d normal = new Vec3d((double)d.getOffsetX(), (double)d.getOffsetY(), (double)d.getOffsetZ());
            Vec3d by = d.getAxis() == Direction.Axis.Y ? new Vec3d(1.0, 0.0, 0.0) : new Vec3d(0.0, 1.0, 0.0);
            Vec3d in = d.getAxis() == Direction.Axis.Z ? new Vec3d(1.0, 0.0, 0.0) : new Vec3d(0.0, 0.0, 1.0);
            for (double a : POINT_FACES) {
                for (double bb : POINT_FACES) {
                    BlockHitResult ray;
                    Vec3d point = Vec3d.ofCenter((Vec3i)b).add(normal.multiply(0.45)).add(by.multiply(a)).add(in.multiply(bb));
                    if (eye2.subtract(point).dotProduct(normal) <= 0.0 || (ray = world3.raycast(new RaycastContext(eye2, point, RaycastContext.ShapeType.COLLIDER, RaycastContext.FluidHandling.NONE, (Entity)who))).getType() != HitResult.Type.MISS && !ray.getBlockPos().equals(b)) continue;
                    return true;
                }
            }
        }
        return false;
    }

    static BlockPos whereStands(ServerWorld world3, BoryaEntity who) {
        BlockPos ya = who.getBlockPos();
        if (!who.isOnGround() || Terrain.standable((BlockView)world3, ya, who.getHeight())) {
            return ya;
        }
        Box box = who.getBoundingBox();
        BlockPos best = null;
        double nearest = Double.MAX_VALUE;
        for (int x = MathHelper.floor((double)(box.minX + 0.001)); x <= MathHelper.floor((double)(box.maxX - 0.001)); ++x) {
            for (int z = MathHelper.floor((double)(box.minZ + 0.001)); z <= MathHelper.floor((double)(box.maxZ - 0.001)); ++z) {
                double far;
                BlockPos cell = new BlockPos(x, ya.getY(), z);
                if (!Terrain.standable((BlockView)world3, cell, who.getHeight()) || !((far = who.squaredDistanceTo((double)x + 0.5, who.getY(), (double)z + 0.5)) < nearest)) continue;
                nearest = far;
                best = cell;
            }
        }
        return best != null ? best : ya;
    }

    static Vec3d eyeIn(BoryaEntity who, BlockPos feet) {
        return Vec3d.ofBottomCenter((Vec3i)feet).add(0.0, (double)who.getStandingEyeHeight(), 0.0);
    }

    static BlockPos whereGettingUp(ServerWorld world3, BoryaEntity who, BlockPos b) {
        boolean[] byLava;
        Heat heat = Heat.of((BlockView)world3);
        BlockPos nearest = Pickaxe.whereGettingUp(world3, who, b, 2.5, heat, byLava = new boolean[1]);
        if (nearest != null || byLava[0]) {
            return nearest;
        }
        return Pickaxe.whereGettingUp(world3, who, b, 4.2, heat, byLava);
    }

    static boolean placeLava2(ServerWorld world3, BoryaEntity who, BlockPos b) {
        boolean[] byLava;
        Heat heat = Heat.of((BlockView)world3);
        if (Pickaxe.whereGettingUp(world3, who, b, 2.5, heat, byLava = new boolean[1]) != null) {
            return false;
        }
        if (byLava[0]) {
            return true;
        }
        if (Pickaxe.whereGettingUp(world3, who, b, 4.2, heat, byLava) != null) {
            return false;
        }
        if (byLava[0]) {
            return true;
        }
        boolean[] pointByLava = new boolean[1];
        return Pickaxe.whereBuilding(world3, who, b, who.pickaxe().badPlace, heat, pointByLava) == null && pointByLava[0];
    }

    void byLava(ServerWorld world3, BlockPos b) {
        if (this.placeLava.size() > 256) {
            this.placeLava.clear();
        }
        this.placeLava.add(b.toImmutable());
        this.cannotReach2(world3, b);
    }

    static boolean nearest(BoryaEntity who, BlockPos place3, BlockPos b) {
        return Boxes.squaredDistanceTo(new Box(b), Pickaxe.eyeIn(who, place3)) <= 6.250001;
    }

    private static BlockPos whereGettingUp(ServerWorld world3, BoryaEntity who, BlockPos b, double far2, Heat heat, boolean[] byLava) {
        boolean spills = Pickaxe.spillsWithTop(world3, b);
        Set<Long> bad = who.pickaxe().badPlace;
        BlockPos best = null;
        double better = Double.MAX_VALUE;
        double hand = far2 * far2;
        for (BlockPos toward : BlockPos.iterate((BlockPos)b.add(-4, -6, -4), (BlockPos)b.add(4, 1, 4))) {
            boolean hot;
            if (toward.equals(b) || toward.down().equals(b) || bad.contains(toward.asLong()) || Pickaxe.lava(world3, toward.down()) || Pickaxe.lava(world3, toward.down(2)) || spills && toward.getX() == b.getX() && toward.getZ() == b.getZ() && toward.getY() < b.getY()) continue;
            Vec3d eye2 = Pickaxe.eyeIn(who, toward);
            if (Boxes.squaredDistanceTo(new Box(b), eye2) > hand) continue;
            double rate = toward.getSquaredDistance((Vec3i)who.getBlockPos()) + 0.5 * Vec3d.ofCenter((Vec3i)b).squaredDistanceTo(eye2);
            boolean bl = hot = heat.body(toward) < 3;
            if (!hot ? rate >= better : byLava[0]) continue;
            if (!Terrain.standable((BlockView)world3, toward, who.getHeight()) || !Pickaxe.willReachFor(world3, who, eye2, b)) continue;
            if (hot) {
                byLava[0] = true;
                continue;
            }
            best = toward.toImmutable();
            better = rate;
        }
        return best;
    }

    static BlockPos whereBuilding(ServerWorld world3, BoryaEntity who, BlockPos b) {
        return Pickaxe.whereBuilding(world3, who, b, who.pickaxe().badPlace);
    }

    private static BlockPos whereBuilding(ServerWorld world3, BoryaEntity who, BlockPos b, Set<Long> bad) {
        return Pickaxe.whereBuilding(world3, who, b, bad, Heat.of((BlockView)world3), new boolean[1]);
    }

    private static BlockPos whereBuilding(ServerWorld world3, BoryaEntity who, BlockPos b, Set<Long> bad, Heat heat, boolean[] byLava) {
        if (!who.existsThanBuilding()) {
            return null;
        }
        boolean spills = Pickaxe.spillsWithTop(world3, b);
        int growth = MathHelper.ceil((float)who.getHeight());
        double hand = 13.690000000000001;
        ArrayList<BlockPos> fit = new ArrayList<BlockPos>();
        ArrayList<BlockPos> hot = new ArrayList<BlockPos>();
        for (BlockPos toward2 : BlockPos.iterate((BlockPos)b.add(-4, -6, -4), (BlockPos)b.add(4, 2, 4))) {
            if (toward2.equals(b) || toward2.down().equals(b) || bad.contains(toward2.asLong()) || toward2.getX() == b.getX() && toward2.getZ() == b.getZ() && toward2.getY() > b.getY() || spills && toward2.getX() == b.getX() && toward2.getZ() == b.getZ() && toward2.getY() < b.getY()) continue;
            if (Boxes.squaredDistanceTo(new Box(b), Pickaxe.eyeIn(who, toward2)) > hand || Pickaxe.lava(world3, toward2.down()) || Pickaxe.lava(world3, toward2.down(2))) continue;
            boolean empty = true;
            for (int y = 0; y < growth && empty; ++y) {
                BlockPos cell = toward2.up(y);
                empty = world3.getBlockState(cell).getCollisionShape((BlockView)world3, cell).isEmpty() && world3.getFluidState(cell).isEmpty();
            }
            if (!empty || Terrain.standable((BlockView)world3, toward2, who.getHeight())) continue;
            (heat.body(toward2) < 3 ? hot : fit).add(toward2.toImmutable());
        }
        BlockPos ya = who.getBlockPos();
        fit.sort(Comparator.comparingDouble(toward -> toward.getSquaredDistance((Vec3i)ya) + 0.5 * Vec3d.ofCenter((Vec3i)b).squaredDistanceTo(Pickaxe.eyeIn(who, toward))));
        for (BlockPos toward3 : fit) {
            if (!Pickaxe.willReachFor(world3, who, Pickaxe.eyeIn(who, toward3), b, 3.7)) continue;
            return toward3;
        }
        for (BlockPos toward4 : hot) {
            if (!Pickaxe.willReachFor(world3, who, Pickaxe.eyeIn(who, toward4), b, 3.7)) continue;
            byLava[0] = true;
            break;
        }
        return null;
    }

    BlockPos found(ServerWorld world3, BoryaEntity who) {
        if (who.age - this.searchIn < 20 && who.age >= this.searchIn) {
            return this.found2;
        }
        this.searchIn = who.age;
        this.found2 = this.search(world3, who);
        return this.found2;
    }

    private BlockPos search(ServerWorld world3, BoryaEntity who) {
        String result;
        boolean self = this.self();
        if (!Pickaxe.can() || Tiredness.tired(who) || !self && !Cramped.underGround((World)world3, who.getBlockPos()) || who.getHealth() <= who.getMaxHealth() / 2.0f) {
            return null;
        }
        PlayerEntity you = Pickaxe.you(world3, who, 40.0);
        if (you == null && !self) {
            return null;
        }
        long now2 = world3.getTime();
        this.notTouchesIt.values().removeIf(to -> to <= now2);
        this.tookOffBanAlongPlace();
        this.youBroke.removeIf(tr -> now2 - tr.whenName() > 100L);
        Vec3d eye2 = new Vec3d(who.getX(), who.getEyeY(), who.getZ());
        BlockPos center = new BlockPos(eye2);
        int r = 16;
        ArrayList<BlockPos> fit = new ArrayList<BlockPos>();
        BlockPos.Mutable toward = new BlockPos.Mutable();
        for (int dx = -r; dx <= r; ++dx) {
            for (int dy = -r; dy <= r; ++dy) {
                for (int dz = -r; dz <= r; ++dz) {
                    if (dx * dx + dy * dy + dz * dz > r * r) continue;
                    toward.set(center.getX() + dx, center.getY() + dy, center.getZ() + dz);
                    BlockState s = world3.getBlockState((BlockPos)toward);
                    if (!Pickaxe.alongSkill(s) || this.notTouchesIt.containsKey(toward) || (self ? toward.getSquaredDistance((Vec3i)this.selfOffFrom) > 256.0 : Vec3d.ofCenter((Vec3i)toward).distanceTo(you.getPos()) > 24.0)) continue;
                    fit.add(toward.toImmutable());
                }
            }
        }
        fit.sort(Comparator.comparingDouble(b -> Vec3d.ofCenter((Vec3i)b).squaredDistanceTo(eye2)));
        HashSet<BlockPos> past = new HashSet<BlockPos>();
        int notSee = 0;
        int notTake = 0;
        int lavaWater = 0;
        for (BlockPos b2 : fit) {
            if (past.contains(b2)) {
                ++lavaWater;
                continue;
            }
            BlockState s = world3.getBlockState(b2);
            if (!Pickaxe.existsThan(who, s)) {
                ++notTake;
                continue;
            }
            if (!Underground.saw2((World)world3, who, b2)) {
                ++notSee;
                continue;
            }
            if (who.underGround().youBreaksOreVein(b2) || Pickaxe.underByYou(you, b2) || Placed.of(world3).exists(b2) || this.youOpenedRecently(b2)) continue;
            Decision r2 = Pickaxe.decisionOreVein(world3, who, b2);
            if (r2 != Decision.WILL_GET) {
                past.addAll(Underground.oreVein((World)world3, b2, Underground.ore(s)));
                ++lavaWater;
                if (self || r2 != Decision.LAVA_BY && r2 != Decision.LAVA_BEHIND || !who.underGround().lavaShow(world3, who, b2, r2)) continue;
                return null;
            }
            return b2;
        }
        if (self && !fit.isEmpty() && !(result = fit.size() + " бл, не вижу " + notSee + ", у лавы или воды " + lavaWater + ", кирка не берёт " + notTake).equals(this.selfLogBook) && who.age - this.selfLogBookIn >= 200) {
            this.selfLogBook = result;
            this.selfLogBookIn = who.age;
            McFriend.LOGGER.info("Боря: добыча — руда не дальше {} бл от моего хода: {}; не беру; я в {}, смотрю от {}", new Object[]{16, result, who.getBlockPos().toShortString(), this.selfOffFrom.toShortString()});
        }
        return null;
    }

    private boolean youOpenedRecently(BlockPos b) {
        for (YouBroke tr : this.youBroke) {
            if (!(tr.where().getSquaredDistance((Vec3i)b) <= 3.0)) continue;
            return true;
        }
        return false;
    }

    void youBrokeBlock(ServerWorld world3, BlockPos where) {
        this.youBroke.add(new YouBroke(where.toImmutable(), world3.getTime()));
        while (this.youBroke.size() > 32) {
            this.youBroke.remove(0);
        }
    }

    boolean began2(ServerWorld world3, BoryaEntity who, BlockPos began) {
        BlockState s = world3.getBlockState(began);
        Underground.Ore which = Underground.ore(s);
        if (which == null) {
            return false;
        }
        this.oreVein = new Vein(Underground.oreVein((World)world3, began, which), which, s);
        this.my.addAll(this.oreVein.block2);
        this.badPlace.clear();
        this.deferred2.clear();
        this.found2 = null;
        this.searchIn = -1073741824;
        McFriend.LOGGER.info("Боря: добыча — беру жилу: {} в {}, блоков {}, ты в {} бл", new Object[]{which.mark, began.toShortString(), this.oreVein.block2.size(), String.format(Locale.ROOT, "%.0f", Math.sqrt(began.getSquaredDistance(who.getBlockPos())))});
        return true;
    }

    BlockPos next(ServerWorld world3, BoryaEntity who, BlockPos pastTense) {
        if (this.oreVein == null) {
            return null;
        }
        PlayerEntity you = Pickaxe.you(world3, who, 64.0);
        Vec3d eye2 = new Vec3d(who.getX(), who.getEyeY(), who.getZ());
        BlockPos best = null;
        double nearest = Double.MAX_VALUE;
        for (BlockPos b : this.oreVein.block2) {
            double d3 = Vec3d.ofCenter((Vec3i)b).squaredDistanceTo(eye2);
            if (d3 >= nearest || !Pickaxe.oreWhether(world3, b, this.oreVein.which) || !Pickaxe.opens(world3, b) || this.notTouchesIt.containsKey(b) || Pickaxe.underByYou(you, b) || Placed.of(world3).exists(b) || Pickaxe.lavaBy(world3, who, b) != null || Pickaxe.waterBy(world3, b) || this.deferred(b)) continue;
            best = b;
            nearest = d3;
        }
        return best;
    }

    int remained(ServerWorld world3) {
        if (this.oreVein == null) {
            return 0;
        }
        int n = 0;
        for (BlockPos b : this.oreVein.block2) {
            if (!Pickaxe.oreWhether(world3, b, this.oreVein.which)) continue;
            ++n;
        }
        return n;
    }

    boolean dugTo2(ServerWorld world3, BoryaEntity who) {
        return this.oreVein != null && (this.self() || Pickaxe.you(world3, who, 24.0) != null) && who.getHealth() > who.getMaxHealth() / 2.0f && !Tiredness.tired(who) && Pickaxe.existsThan(who, this.oreVein.sample) && this.remained(world3) > 0 && this.oreVein.withoutYouDat <= 600;
    }

    void throwName2(ServerWorld world3, String whySo) {
        if (this.oreVein == null) {
            return;
        }
        long to = world3.getTime() + (this.self() ? 24000L : 3600L);
        for (BlockPos b : this.oreVein.block2) {
            this.notTouchesIt.put(b, to);
        }
        McFriend.LOGGER.info("Боря: добыча — бросаю жилу ({}): {}, добыл {}, копал {} с", new Object[]{whySo, this.oreVein.which.mark, this.oreVein.mines, this.oreVein.tick2 / 20});
        this.deferred2.clear();
        this.oreVein = null;
    }

    void dugTo(ServerWorld world3) {
        if (this.oreVein != null) {
            for (BlockPos b : this.deferred2.keySet()) {
                if (!Pickaxe.oreWhether(world3, b, this.oreVein.which)) continue;
                this.cannotReach2(world3, b);
            }
        }
        this.deferred2.clear();
        this.oreVein = null;
    }

    void cannotReach2(ServerWorld world3, BlockPos b) {
        this.notTouchesIt.put(b.toImmutable(), world3.getTime() + (this.self() ? 24000L : 1200L));
        if (this.self()) {
            int[] was = this.banOffFrom.get(b);
            this.banOffFrom.put(b.toImmutable(), new int[]{this.selfOffFrom.getX(), this.selfOffFrom.getY(), this.selfOffFrom.getZ(), was == null ? 0 : was[3] + 1});
        }
    }

    private void tookOffBanAlongPlace() {
        if (!this.self() || this.banOffFrom.isEmpty()) {
            return;
        }
        for (Map.Entry<BlockPos, int[]> e : this.banOffFrom.entrySet()) {
            int[] o = e.getValue();
            if (o[3] >= 2) continue;
            BlockPos blockPos = new BlockPos(o[0], o[1], o[2]);
            if (!(this.selfOffFrom.getSquaredDistance((Vec3i)blockPos) >= 9.0)) continue;
            this.notTouchesIt.remove(e.getKey());
            o[3] = o[3] + 1;
            o[0] = -536870912;
        }
    }

    void deferred3(BlockPos b) {
        if (this.oreVein != null) {
            this.deferred2.put(b.toImmutable(), this.oreVein.mines);
        }
    }

    private boolean deferred(BlockPos b) {
        Integer was = this.deferred2.get(b);
        return was != null && this.oreVein != null && was >= this.oreVein.mines;
    }

    static BlockPos interference(ServerWorld world3, BoryaEntity who, BlockPos b) {
        Vec3d eye2 = new Vec3d(who.getX(), who.getEyeY(), who.getZ());
        Box box = new Box(b);
        if (Boxes.squaredDistanceTo(box, eye2) > 20.25) {
            return null;
        }
        double[] shift = POINT_FACES;
        BlockPos best = null;
        double nearest = Double.MAX_VALUE;
        for (Direction d : Direction.values()) {
            BlockPos BEFORE = b.offset(d);
            if (!world3.getBlockState(BEFORE).getCollisionShape((BlockView)world3, BEFORE).isEmpty()) continue;
            Vec3d normal = new Vec3d((double)d.getOffsetX(), (double)d.getOffsetY(), (double)d.getOffsetZ());
            Vec3d by = d.getAxis() == Direction.Axis.Y ? new Vec3d(1.0, 0.0, 0.0) : new Vec3d(0.0, 1.0, 0.0);
            Vec3d in = d.getAxis() == Direction.Axis.Z ? new Vec3d(1.0, 0.0, 0.0) : new Vec3d(0.0, 0.0, 1.0);
            for (double a : shift) {
                for (double bb : shift) {
                    BlockPos toward;
                    double far;
                    BlockHitResult ray;
                    Vec3d point = Vec3d.ofCenter((Vec3i)b).add(normal.multiply(0.45)).add(by.multiply(a)).add(in.multiply(bb));
                    if (eye2.subtract(point).dotProduct(normal) <= 0.0 || (ray = world3.raycast(new RaycastContext(eye2, point, RaycastContext.ShapeType.COLLIDER, RaycastContext.FluidHandling.NONE, (Entity)who))).getType() == HitResult.Type.MISS || ray.getBlockPos().equals(b) || !((far = (toward = ray.getBlockPos()).getSquaredDistance((Vec3i)b)) < nearest) || !Pickaxe.fitInterference(world3, who, toward, eye2)) continue;
                    nearest = far;
                    best = toward.toImmutable();
                }
            }
        }
        return best;
    }

    static BlockPos screen(ServerWorld world3, BoryaEntity who, BlockPos b) {
        Vec3d eye2 = new Vec3d(who.getX(), who.getEyeY(), who.getZ());
        Box box = new Box(b);
        if (Boxes.squaredDistanceTo(box, eye2) > 20.25) {
            return null;
        }
        PlayerEntity you = Pickaxe.you(world3, who, 64.0);
        BlockPos best2 = null;
        double nearest = Double.MAX_VALUE;
        for (Direction d : Direction.values()) {
            double far;
            BlockHitResult ray;
            BlockPos toward;
            BlockState s;
            Vec3d normal = new Vec3d((double)d.getOffsetX(), (double)d.getOffsetY(), (double)d.getOffsetZ());
            if (eye2.subtract(Vec3d.ofCenter((Vec3i)b).add(normal.multiply(0.5))).dotProduct(normal) <= 0.0 || (s = world3.getBlockState(toward = b.offset(d))).getCollisionShape((BlockView)world3, toward).isEmpty() || Underground.ore(s) != null || Pickaxe.underByYou(you, toward) || !Pickaxe.fitInterference(world3, who, toward, eye2) || (ray = world3.raycast(new RaycastContext(eye2, Vec3d.ofCenter((Vec3i)toward), RaycastContext.ShapeType.COLLIDER, RaycastContext.FluidHandling.NONE, (Entity)who))).getType() == HitResult.Type.MISS || !ray.getBlockPos().equals(toward) || !((far = Vec3d.ofCenter((Vec3i)toward).squaredDistanceTo(eye2)) < nearest)) continue;
            nearest = far;
            best2 = toward.toImmutable();
        }
        return best2;
    }

    private static boolean fitInterference(ServerWorld world3, BoryaEntity who, BlockPos toward, Vec3d eye2) {
        BlockState s = world3.getBlockState(toward);
        if (!Terrain.natural(s) || s.getHardness((BlockView)world3, toward) < 0.0f || Boxes.squaredDistanceTo(new Box(toward), eye2) > 20.25 || who.ownMine().floor2(toward) || toward.equals(who.getBlockPos().down()) || Placed.of(world3).exists(toward) || world3.getBlockState(toward.up()).getBlock() instanceof FallingBlock) {
            return false;
        }
        for (Direction d : Direction.values()) {
            if (world3.getFluidState(toward.offset(d)).isEmpty()) continue;
            return false;
        }
        return true;
    }

    static BlockPos whereGettingUpWithoutRay(ServerWorld world3, BoryaEntity who, BlockPos b) {
        Heat heat = Heat.of((BlockView)world3);
        BlockPos best = null;
        double better = Double.MAX_VALUE;
        double hand = 16.0;
        for (BlockPos toward : BlockPos.iterate((BlockPos)b.add(-4, -5, -4), (BlockPos)b.add(4, 1, 4))) {
            double rate;
            if (toward.equals(b) || toward.down().equals(b) || Pickaxe.lava(world3, toward.down()) || Pickaxe.lava(world3, toward.down(2)) || heat.body(toward) < 3 || Boxes.squaredDistanceTo(new Box(b), Pickaxe.eyeIn(who, toward)) > hand || !((rate = toward.getSquaredDistance((Vec3i)who.getBlockPos()) + 0.5 * Vec3d.ofCenter((Vec3i)b).squaredDistanceTo(Pickaxe.eyeIn(who, toward))) < better) || !Terrain.standable((BlockView)world3, toward, who.getHeight())) continue;
            best = toward.toImmutable();
            better = rate;
        }
        return best;
    }

    static String whySoRemained(ServerWorld world3, BoryaEntity who, BlockPos b) {
        String whySo = Pickaxe.whySoRemainedBlock(world3, who, b);
        return who.ownMine().floor2(b) ? "в полу его хода; " + whySo : whySo;
    }

    private static String whySoRemainedBlock(ServerWorld world3, BoryaEntity who, BlockPos b) {
        if (Pickaxe.lavaBy(world3, who, b) != null || Pickaxe.waterBy(world3, b)) {
            return "у лавы или воды (не берёт по правилу)";
        }
        if (who.pickaxe().placeLava.contains(b)) {
            return "у лавы или воды (не берёт по правилу): встать можно только ближе трёх клеток к лаве";
        }
        BlockPos alongRule = null;
        double nearest = Double.MAX_VALUE;
        for (BlockPos toward : BlockPos.iterate((BlockPos)b.add(-4, -6, -4), (BlockPos)b.add(4, 2, 4))) {
            Vec3d eye2;
            double far;
            if (toward.equals(b) || toward.down().equals(b) || !Terrain.standable((BlockView)world3, toward, who.getHeight()) || !((far = Boxes.squaredDistanceTo(new Box(b), eye2 = Pickaxe.eyeIn(who, toward))) < nearest) || !(far <= 20.25) || !Pickaxe.willReachFor(world3, who, eye2, b)) continue;
            nearest = far;
            alongRule = toward.toImmutable();
        }
        if (alongRule != null) {
            return String.format(Locale.ROOT, "место есть в %s, оттуда достаёт (%.1f бл): не дошёл или место записано плохим", alongRule.toShortString(), Math.sqrt(nearest));
        }
        if (!who.existsThanBuilding()) {
            return "готового места нет, а строить нечем";
        }
        BlockPos point = Pickaxe.whereBuilding(world3, who, b, Set.of());
        if (point != null) {
            return "точка для стройки есть в " + point.toShortString() + (who.pickaxe().badPlace.contains(point.asLong()) ? ": записана плохой (ходок к ней не дошёл или оттуда не достал)" : ": к ней не шёл или не дошёл");
        }
        return "ни готового места, ни точки для стройки (грань в тесной щели или под точкой лава)";
    }

    static int[] remainedOpens(ServerWorld world3, BoryaEntity who, Vein oreVein) {
        int[] tally = new int[3];
        for (BlockPos b : oreVein.block2) {
            if (!Pickaxe.oreWhether(world3, b, oreVein.which)) continue;
            tally[0] = tally[0] + 1;
            if (!Pickaxe.opens(world3, b)) continue;
            tally[1] = tally[1] + 1;
            if (Pickaxe.lavaBy(world3, who, b) == null && !Pickaxe.waterBy(world3, b) && !who.pickaxe().placeLava.contains(b)) continue;
            tally[2] = tally[2] + 1;
        }
        return tally;
    }

    void badPlace2(BlockPos toward) {
        this.badPlace.add(toward.asLong());
    }

    static Map<Item, Integer> oreByHim(BoryaEntity who) {
        HashMap<Item, Integer> exists = new HashMap<Item, Integer>();
        if (Underground.ore2(who.getMainHandStack())) {
            exists.merge(who.getMainHandStack().getItem(), who.getMainHandStack().getCount(), Integer::sum);
        }
        for (int i = 0; i < who.bag().size(); ++i) {
            ItemStack s = who.bag().getStack(i);
            if (!Underground.ore2(s)) continue;
            exists.merge(s.getItem(), s.getCount(), Integer::sum);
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
        if (toward.show2 != null && who.getOffHandStack().getItem() == toward.show2) {
            who.equipStack(EquipmentSlot.OFFHAND, ItemStack.EMPTY);
            who.setEquipmentDropChance(EquipmentSlot.OFFHAND, 0.085f);
        }
        toward.show2 = null;
    }

    PlayerEntity oreYouDat(BoryaEntity who) {
        PlayerEntity you = this.oreYouDatWhomDat == null ? null : who.getEntityWorld().getPlayerByUuid(this.oreYouDatWhomDat);
        return you != null && you.isAlive() && !you.isSpectator() && (double)who.distanceTo((Entity)you) <= 64.0 ? you : null;
    }

    static boolean existsMasterN(BoryaEntity who) {
        if (FormerOwnerPickaxe.she(who.getMainHandStack())) {
            return true;
        }
        for (int i = 0; i < who.bag().size(); ++i) {
            if (!FormerOwnerPickaxe.she(who.bag().getStack(i))) continue;
            return true;
        }
        return false;
    }

    public void broke(BoryaEntity who, Item what) {
        World world;
        if (!(what instanceof PickaxeItem) || !((world = who.getEntityWorld()) instanceof ServerWorld)) {
            return;
        }
        ServerWorld world3 = (ServerWorld)world;
        boolean owners = this.wasMasterN && !Pickaxe.existsMasterN(who);
        this.wasMasterN = Pickaxe.existsMasterN(who);
        this.brokeIn = world3.getTime();
        if (owners) {
            this.griefTo = world3.getTime() + 60L;
        }
        Remark.say2(who, owners ? Lines.MINE_PICKAXE_OWNER_ALL : Lines.MINE_PICKAXE_ALL, null);
        McFriend.LOGGER.info("Боря: кирка сломалась — {}", (owners ? "кирка хозяйки" : what));
    }

    private void askedPickaxe(ServerWorld world3, BoryaEntity who) {
        this.wasMasterN = Pickaxe.existsMasterN(who);
        if (!who.mine().locked()) {
            this.askedBehindDescent = false;
        }
        if (this.brokeIn < 0L) {
            return;
        }
        if (who.existsPickaxe()) {
            this.brokeIn = -1L;
            return;
        }
        if (!Pickaxe.can() || !who.mine().locked() || this.askedBehindDescent || world3.getTime() - this.brokeIn < 1200L || !Underground.free(who) || who.bubble().say() || Pickaxe.you(world3, who, 24.0) == null) {
            return;
        }
        if (Remark.say2(who, Lines.MINE_GIVE_PICKAXE, null, Set.of(), Set.of(), Map.of("кирка", Pickaxe.whichCan()))) {
            this.askedBehindDescent = true;
            McFriend.LOGGER.info("Боря: кирка сломалась минуту назад, новой нет — прошу у тебя ({})", Pickaxe.whichCan());
        }
    }

    public BlockPos youSetDownBed(BoryaEntity who) {
        World world = who.getEntityWorld();
        if (!(world instanceof ServerWorld)) {
            return null;
        }
        ServerWorld world3 = (ServerWorld)world;
        for (BlockPos p : Placed.of(world3).fresh(who.getBlockPos(), 8, world3.getTime() - 2400L)) {
            BlockState s = world3.getBlockState(p);
            if (!(s.getBlock() instanceof BedBlock)) continue;
            return AfterSleep.headboard(p, s);
        }
        return null;
    }

    public void wokeInMine(BoryaEntity who, ServerWorld world3, BlockPos bed) {
        PlayerEntity you = Pickaxe.you(world3, who, 512.0);
        this.bedAfterSleep = bed == null ? null : bed.toImmutable();
        this.youWasThere = you != null && (double)who.distanceTo((Entity)you) <= 8.0;
        this.wokeIn = world3.getTime();
        McFriend.LOGGER.info("Боря: сон в шахте — выспался до 7, ты {}", (you == null ? "далеко" : String.format(Locale.ROOT, "в %.0f бл", Float.valueOf(who.distanceTo((Entity)you)))));
    }

    private void noSecond(ServerWorld world3, BoryaEntity who) {
        if (!who.mine().locked() || who.isSleeping() || !Sleep.youLayDown(world3, who)) {
            this.willSayNoSecond = false;
            return;
        }
        if (this.willSayNoSecond || Sleep.whereToLieDown(world3, who) != null || who.bubble().say()) {
            return;
        }
        this.willSayNoSecond = Remark.say2(who, Lines.DREAM_NO_SECOND, null);
        if (this.willSayNoSecond) {
            McFriend.LOGGER.info("Боря: сон в шахте — ты лёг, а второй кровати рядом нет");
        }
    }

    public void save(NbtCompound tag) {
        NbtList list2 = new NbtList();
        for (Map.Entry<Item, Integer> e : this.own2.entrySet()) {
            NbtCompound tr = new NbtCompound();
            tr.putString("id", Registry.ITEM.getId(e.getKey()).toString());
            tr.putInt("n", e.getValue().intValue());
            list2.add(tr);
        }
        tag.put("КиркаСвояРуда", (NbtElement)list2);
        NbtList show = new NbtList();
        for (Shown p : this.show) {
            NbtCompound tr = new NbtCompound();
            tr.putLong("где", p.where().asLong());
            tr.putString("руда", p.which().name());
            tr.putLong("когда", p.whenName());
            show.add(tr);
        }
        tag.put("КиркаПоказал", (NbtElement)show);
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

    public void load(NbtCompound tag) {
        NbtCompound toward;
        this.own2.clear();
        for (NbtElement tr : tag.getList("КиркаСвояРуда", 10)) {
            toward = (NbtCompound)tr;
            Identifier id = Identifier.tryParse((String)toward.getString("id"));
            if (id == null || !Registry.ITEM.containsId(id) || toward.getInt("n") <= 0) continue;
            this.own2.merge((Item)Registry.ITEM.get(id), toward.getInt("n"), Integer::sum);
        }
        this.show.clear();
        for (NbtElement tr : tag.getList("КиркаПоказал", 10)) {
            toward = (NbtCompound)tr;
            try {
                this.show.add(new Shown(BlockPos.fromLong((long)toward.getLong("где")), Underground.Ore.valueOf(toward.getString("руда")), toward.getLong("когда")));
            }
            catch (IllegalArgumentException illegalArgumentException) {}
        }
        this.windowWait = tag.getBoolean("КиркаОкноЖдёт");
        this.crackleWillSay = tag.getBoolean("КиркаТрещала");
        this.brokeIn = tag.contains("КиркаСломалась") ? tag.getLong("КиркаСломалась") : -1L;
        this.askedBehindDescent = tag.getBoolean("КиркаПросил");
        this.bedAfterSleep = tag.contains("КиркаКроватьСна") ? BlockPos.fromLong((long)tag.getLong("КиркаКроватьСна")) : null;
        this.youWasThere = tag.getBoolean("КиркаТыБылТут");
        this.wokeIn = tag.contains("КиркаПроснулся") ? tag.getLong("КиркаПроснулся") : -1L;
        this.carryBed = tag.getBoolean("КиркаНесётКровать");
    }

    static {
        WALL = System.getProperty("fabric-api.gametest") != null;
        POINT_FACES = new double[]{0.0, -0.35, 0.35};
    }

    private record Shown(BlockPos where, Underground.Ore which, long whenName) {
    }

    public static enum Decision {
        WILL_GET,
        LAVA_BEHIND,
        LAVA_BY,
        SILENT;

    }

    private record YouBroke(BlockPos where, long whenName) {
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
}

