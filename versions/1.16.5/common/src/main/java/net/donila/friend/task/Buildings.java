/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.task;
import net.donila.friend.shim.Vecs;
import net.donila.friend.platform.Platform;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.talk.Lines;
import net.donila.friend.talk.Met;
import net.donila.friend.talk.Remark;
import net.donila.friend.task.Underground;
import net.donila.friend.task.Cramped;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.EndPortalFrameBlock;
import net.minecraft.block.InfestedBlock;
import net.minecraft.block.ShapeContext;
import net.minecraft.block.SpawnerBlock;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.MobSpawnerBlockEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.mob.MagmaCubeEntity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.mob.Monster;
import net.minecraft.entity.mob.SlimeEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.vehicle.StorageMinecartEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtList;
import net.minecraft.nbt.NbtString;
import net.minecraft.util.registry.RegistryKey;
import net.minecraft.tag.BlockTags;
import net.minecraft.tag.FluidTags;
import net.minecraft.tag.Tag;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.state.property.Property;
import net.minecraft.structure.StructurePiece;
import net.minecraft.structure.StructurePieceType;
import net.minecraft.structure.StructureStart;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Identifier;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.Vec3i;
import net.minecraft.world.BlockView;
import net.minecraft.world.RaycastContext;
import net.minecraft.world.World;
import net.minecraft.world.biome.BiomeKeys;
import net.minecraft.world.gen.feature.StructureFeature;

public final class Buildings {
    static final int FAR = 10;
    static final double INSIDE = 6.0;
    static final long SPIDER_TIME_N_IN = 2400L;
    public static final double OFF_FROM_SPAWNER = 5.0;
    static final int CANYON_DEEPER = 12;
    static final double HUGE_UP = 10.0;
    static final long LAVA_TIME_N_IN = 3600L;
    static final double YOU_SHIFT = 0.3;
    static final int YOU_STANDS = 60;
    private final Set<String> said = new HashSet<String>();
    private final Map<Long, String> spawner = new HashMap<Long, String>();
    private final Set<Long> dungeon = new HashSet<Long>();
    private boolean geodeSaw;
    private long spiderIn = -4611686018427387904L;
    private long lavaIn = -4611686018427387904L;
    private final Map<Long, BlockPos> entered = new HashMap<Long, BlockPos>();
    private boolean darkness;
    private boolean crouch;
    private Overview overview = Overview.EMPTY;
    private boolean existsMet;
    private Vec3d youWas;
    private long youStandsWith;
    private List<Vec3d> line;
    private double alongLine;
    private long wardenIn = -4611686018427387904L;
    private static final Set<UUID> TOUCHES_IT = Collections.synchronizedSet(new HashSet());
    static final double LAVA_YOU_NEAREST = 8.0;
    static final int HUGE_SPHERE = 12;
    static final double HUGE_AIR = 0.45;
    static final double BY_GEODE = 6.0;
    private static final List<WeWait> WAIT = new ArrayList<WeWait>();

    public boolean existsMet() {
        return this.existsMet;
    }

    static StructureStart building2(ServerWorld world3, BlockPos where, StructureFeature<?> which) {
        if (which == null) {
            return null;
        }
        StructureStart<?> s = world3.getStructureAccessor().getStructureAt(where, true, which);
        return s != null && s.hasChildren() ? s : null;
    }

    static StructurePiece piece3(StructureStart s, BlockPos where) {
        for (Object o : s.getChildren()) {
            StructurePiece p = (StructurePiece)o;
            if (!p.getBoundingBox().contains((Vec3i)where)) continue;
            return p;
        }
        return null;
    }

    static long key(StructureStart s) {
        return new net.minecraft.util.math.ChunkPos(s.getChunkX(), s.getChunkZ()).toLong();
    }

    public static boolean inDarkness(Entity who) {
        // 1.16.5: биома deep_dark нет.
        return false;
    }

    public static float quiet(Entity who) {
        return who instanceof BoryaEntity && Buildings.inDarkness(who) ? 0.33333334f : 1.0f;
    }

    public boolean darkness() {
        return this.darkness;
    }

    public boolean crouch() {
        return this.crouch;
    }

    public void tick(BoryaEntity who) {
        World world = who.getEntityWorld();
        if (!(world instanceof ServerWorld)) {
            return;
        }
        ServerWorld world3 = (ServerWorld)world;
        long now2 = world3.getTime();
        if (who.age % 10 == 0) {
            boolean was = this.darkness;
            this.darkness = Buildings.inDarkness((Entity)who);
            if (was != this.darkness) {
                who.applyDefaultSpeed();
                McFriend.LOGGER.info("Боря: {}", (this.darkness ? "вошёл в глубокую тьму" : "вышел из глубокой тьмы"));
            }
            this.trackBehindByYou(who, now2);
            this.noteDownEntrance(world3, who);
        }
        if (this.darkness) {
            who.eyes().fight(16);
            BlockPos goals2 = who.goalsMove();
            this.crouch = goals2 != null && Vec3d.ofBottomCenter((Vec3i)goals2).distanceTo(who.getPos()) <= 6.0;
        } else {
            this.crouch = false;
        }
        this.leadAlongRails(who);
        if (who.age % 10 == 0) {
            this.spider(who, now2);
            this.trialAndStores(world3, who);
            this.torch(world3, who);
        }
        if (who.age % 20 != 0) {
            return;
        }
        if (!Cramped.underGround((World)world3, who.getBlockPos()) || Underground.you(who) == null) {
            this.overview = Overview.EMPTY;
            this.existsMet = false;
            return;
        }
        this.overview = this.inspects(world3, who);
        this.forgetsFar(who);
        boolean bl = this.existsMet = this.met(world3, who) != null;
        if (!Underground.free(who) || who.bubble().say()) {
            return;
        }
        this.sayWhatSaw(world3, who, now2);
    }

    private void trackBehindByYou(BoryaEntity who, long now2) {
        PlayerEntity you = Underground.you(who);
        if (you == null) {
            this.youWas = null;
            return;
        }
        if (this.youWas == null || you.getPos().distanceTo(this.youWas) > 0.3) {
            this.youWas = you.getPos();
            this.youStandsWith = now2;
        }
    }

    public boolean youStands(BoryaEntity who) {
        return this.youWas != null && who.getEntityWorld().getTime() - this.youStandsWith >= 60L;
    }

    private void noteDownEntrance(ServerWorld world3, BoryaEntity who) {
        BlockPos feet = who.getBlockPos();
        for (StructureFeature<?> which : List.of(StructureFeature.STRONGHOLD)) {
            StructureStart s = Buildings.building2(world3, feet, which);
            if (s == null) continue;
            this.entered.putIfAbsent(Buildings.key(s), feet);
        }
    }

    private boolean inside(StructureStart s, BoryaEntity who) {
        BlockPos entrance = this.entered.get(Buildings.key(s));
        return entrance != null && Vec3d.ofBottomCenter((Vec3i)entrance).distanceTo(who.getPos()) >= 6.0;
    }

    private void forgetsFar(BoryaEntity who) {
        BlockPos ya = who.getBlockPos();
        this.entered.values().removeIf(where -> where.getSquaredDistance((Vec3i)ya) > 90000.0);
    }

    private Overview inspects(ServerWorld world3, BoryaEntity who) {
        BlockPos ts = new BlockPos(new BlockPos(who.getX(), who.getEyeY(), who.getZ()));
        ArrayList<BlockPos> spawner = new ArrayList<BlockPos>();
        ArrayList<BlockPos> rails = new ArrayList<BlockPos>();
        ArrayList<BlockPos> props = new ArrayList<BlockPos>();
        ArrayList<BlockPos> spider = new ArrayList<BlockPos>();
        ArrayList<BlockPos> shelf = new ArrayList<BlockPos>();
        ArrayList<BlockPos> frameBox = new ArrayList<BlockPos>();
        ArrayList<BlockPos> screamer = new ArrayList<BlockPos>();
        ArrayList<BlockPos> trial = new ArrayList<BlockPos>();
        ArrayList<BlockPos> storage = new ArrayList<BlockPos>();
        ArrayList<BlockPos> crystal2 = new ArrayList<BlockPos>();
        ArrayList<BlockPos> amethyst = new ArrayList<BlockPos>();
        ArrayList<BlockPos> bones = new ArrayList<BlockPos>();
        ArrayList<BlockPos> obsidian = new ArrayList<BlockPos>();
        ArrayList<BlockPos> rockShort = new ArrayList<BlockPos>();
        ArrayList<BlockPos> moss = new ArrayList<BlockPos>();
        ArrayList<BlockPos> hall = new ArrayList<BlockPos>();
        BlockPos.Mutable toward = new BlockPos.Mutable();
        for (int dx = -10; dx <= 10; ++dx) {
            for (int dy = -10; dy <= 10; ++dy) {
                for (int dz = -10; dz <= 10; ++dz) {
                    ArrayList<BlockPos> whereTo = null;
                    if (dx * dx + dy * dy + dz * dz > 100) continue;
                    toward.set(ts.getX() + dx, ts.getY() + dy, ts.getZ() + dz);
                    BlockState s = world3.getBlockState((BlockPos)toward);
                    if (s.isAir()) continue;
                    ArrayList<BlockPos> arrayList = s.isOf(Blocks.SPAWNER) ? spawner : (s.getBlock().isIn(BlockTags.RAILS) ? rails : (s.getBlock().isIn(BlockTags.WOODEN_FENCES) ? props : (s.isOf(Blocks.COBWEB) ? spider : (s.isOf(Blocks.BOOKSHELF) ? shelf : (s.isOf(Blocks.END_PORTAL_FRAME) ? frameBox : ((((Buildings.crystal(s) ? crystal2 : ((s.isOf(Blocks.BONE_BLOCK) ? bones : (s.isOf(Blocks.OBSIDIAN) || s.isOf(Blocks.CRYING_OBSIDIAN) ? obsidian : ((s.isOf(Blocks.MOSSY_COBBLESTONE) ? moss : (whereTo = null)))))))))))))));
                    if (whereTo == null) continue;
                    whereTo.add(toward.toImmutable());
                }
            }
        }
        Vec3d eye2 = new Vec3d(who.getX(), who.getEyeY(), who.getZ());
        Comparator<BlockPos> nearest = Comparator.comparingDouble(r2 -> Vec3d.ofCenter((Vec3i)r2).squaredDistanceTo(eye2));
        for (List list2 : List.of(spawner, rails, props, spider, shelf, frameBox, screamer, trial, storage, crystal2, amethyst, bones, obsidian, rockShort, moss, hall)) {
            list2.sort(nearest);
        }
        return new Overview(spawner, rails, props, spider, shelf, frameBox, screamer, trial, storage, crystal2, amethyst, bones, obsidian, rockShort, moss, hall);
    }

    public static boolean crystal(BlockState s) {
        // 1.16.5: аметистовых кристаллов/почек нет — вырезано.
        return false;
    }

    static List<BlockPos> saw2(ServerWorld world3, BoryaEntity who, List<BlockPos> what, int n) {
        ArrayList<BlockPos> saw22 = new ArrayList<BlockPos>();
        Vec3d eye2 = new Vec3d(who.getX(), who.getEyeY(), who.getZ());
        for (BlockPos r2 : what) {
            if (!Buildings.saw22((World)world3, (Entity)who, eye2, r2)) continue;
            saw22.add(r2);
            if (saw22.size() < n) continue;
            break;
        }
        return saw22;
    }

    static boolean saw22(World world3, Entity who, Vec3d eye2, BlockPos toward) {
        BlockHitResult hit = world3.raycast(new RaycastContext(eye2, Vec3d.ofCenter((Vec3i)toward), RaycastContext.ShapeType.COLLIDER, RaycastContext.FluidHandling.NONE, who));
        return hit.getType() == HitResult.Type.MISS || hit.getBlockPos().equals(toward);
    }

    Underground.Meeting met(ServerWorld world3, BoryaEntity who) {
        BlockPos feet = who.getBlockPos();
        Met met = who.met();
        StructureStart city = Buildings.building2(world3, feet, (StructureFeature<?>)null);
        if (city != null && met.met2(Lines.MINE_CITY) == 0 && this.inside(city, who)) {
            return Buildings.first(Lines.MINE_CITY);
        }
        if (city == null && this.darkness && met.met2(Lines.MINE_DARKNESS) == 0) {
            return Buildings.first(Lines.MINE_DARKNESS);
        }
        StructureStart STRONG = Buildings.building2(world3, feet, StructureFeature.STRONGHOLD);
        if (STRONG != null && met.met2(Lines.MINE_STRONG) == 0 && this.inside(STRONG, who)) {
            return Buildings.first(Lines.MINE_STRONG);
        }
        StructureStart hall = Buildings.building2(world3, feet, (StructureFeature<?>)null);
        if (hall != null && met.met2(Lines.MINE_HALL) == 0 && this.inside(hall, who)) {
            return Buildings.first(Lines.MINE_HALL);
        }
        StructureStart mine = Buildings.building2(world3, feet, StructureFeature.MINESHAFT);
        if (mine != null && met.met2(Lines.MINE_ABANDONED) == 0 && !this.goals(world3, who, Lines.MINE_ABANDONED).isEmpty()) {
            return Buildings.first(Lines.MINE_ABANDONED);
        }
        if (met.met2(Lines.MINE_DUNGEON) == 0 && this.dungeonClean(world3, who) != null) {
            return Buildings.first(Lines.MINE_DUNGEON);
        }
        if (!this.geodeSaw && met.met2(Lines.MINE_GEODE) == 0 && Buildings.inGeode(world3, who) && Buildings.saw2(world3, who, Buildings.inPlace(this.overview.crystal2(), this.overview.amethyst()), 4).size() >= 4) {
            return new Underground.Meeting(Underground.Manner.FIRST, Lines.MINE_GEODE, "общее", null, Set.of("первый взгляд"), Set.of("первый взгляд"));
        }
        if (met.met2(Lines.MINE_BONES) == 0 && Buildings.saw2(world3, who, this.overview.bones(), 2).size() >= 2) {
            return Buildings.first(Lines.MINE_BONES);
        }
        if (met.met2(Lines.MINE_CANYON) == 0 && Buildings.canyon(world3, who) != null) {
            return Buildings.first(Lines.MINE_CANYON);
        }
        if (met.met2(Lines.MINE_HUGE) == 0 && city == null && !this.darkness && STRONG == null && hall == null && Buildings.huge(world3, who)) {
            return Buildings.first(Lines.MINE_HUGE);
        }
        Entity minecart = this.minecart(world3, who);
        if (minecart != null) {
            StructureStart her = Buildings.building2(world3, minecart.getBlockPos(), StructureFeature.MINESHAFT);
            boolean again = her != null && this.said.contains("m:" + Buildings.key(her));
            return new Underground.Meeting(Underground.Manner.STANDS, Lines.MINE_MINECART, "общее", minecart, again ? Set.of("снова") : Set.of(), Set.of());
        }
        return null;
    }

    private static Underground.Meeting first(Identifier kind) {
        return new Underground.Meeting(Underground.Manner.FIRST, kind, "общее", null);
    }

    private static List<BlockPos> inPlace(List<BlockPos> a, List<BlockPos> b) {
        ArrayList<BlockPos> all = new ArrayList<BlockPos>(a);
        all.addAll(b);
        return all;
    }

    void began(BoryaEntity who, Underground.Meeting in) {
        World world;
        if (Lines.MINE_MINECART.equals(in.kind()) && in.mob() != null && (world = who.getEntityWorld()) instanceof ServerWorld) {
            ServerWorld world3 = (ServerWorld)world;
            this.said.add("c:" + String.valueOf(in.mob().getUuid()));
            StructureStart her = Buildings.building2(world3, in.mob().getBlockPos(), StructureFeature.MINESHAFT);
            if (her != null) {
                this.said.add("m:" + Buildings.key(her));
            }
        }
    }

    boolean counted(BoryaEntity who, Identifier kind) {
        if (Lines.MINE_GEODE.equals(kind)) {
            this.geodeSaw = true;
            return true;
        }
        if (Lines.MINE_CITY.equals(kind)) {
            who.met().met(Lines.MINE_DARKNESS);
        }
        return false;
    }

    List<Vec3d> goals(ServerWorld world3, BoryaEntity who, Identifier kind) {
        List<BlockPos> what;
        if (Lines.MINE_ABANDONED.equals(kind)) {
            List<BlockPos> r2 = Buildings.saw2(world3, who, this.overview.rails(), 2);
            List<BlockPos> p = Buildings.saw2(world3, who, this.overview.props(), 2);
            List<BlockPos> in = Buildings.saw2(world3, who, this.overview.spider(), 2);
            what = new ArrayList<BlockPos>();
            for (int i = 0; i < 2; ++i) {
                for (List<BlockPos> from : List.of(r2, p, in)) {
                    if (i >= from.size()) continue;
                    what.add(from.get(i));
                }
            }
        } else if (Lines.MINE_GEODE.equals(kind)) {
            what = Buildings.saw2(world3, who, Buildings.inPlace(this.overview.crystal2(), this.overview.amethyst()), 4);
        } else if (Lines.MINE_BONES.equals(kind)) {
            what = Buildings.saw2(world3, who, this.overview.bones(), 4);
        } else if (Lines.MINE_DUNGEON.equals(kind)) {
            what = Buildings.saw2(world3, who, this.overview.moss(), 4);
        } else if (Lines.MINE_HALL.equals(kind)) {
            what = Buildings.saw2(world3, who, Buildings.inPlace(this.overview.hall(), this.overview.trial()), 4);
        } else if (Lines.MINE_CITY.equals(kind) || Lines.MINE_DARKNESS.equals(kind)) {
            what = Buildings.saw2(world3, who, Buildings.inPlace(this.overview.rockShort(), this.overview.screamer()), 4);
        } else {
            if (Lines.MINE_CANYON.equals(kind)) {
                BlockPos bottom = Buildings.canyon(world3, who);
                return bottom == null ? List.of() : List.of(Vec3d.ofCenter((Vec3i)bottom));
            }
            return List.of();
        }
        ArrayList<Vec3d> point2 = new ArrayList<Vec3d>();
        for (BlockPos r2 : what) {
            point2.add(Vec3d.ofCenter((Vec3i)r2));
        }
        return List.copyOf(point2);
    }

    List<Vec3d> rails(ServerWorld world3, BoryaEntity who) {
        ArrayList<Vec3d> point2 = new ArrayList<Vec3d>();
        for (BlockPos r2 : Buildings.saw2(world3, who, this.overview.rails(), 3)) {
            point2.add(Vec3d.ofBottomCenter((Vec3i)r2).add(0.0, 0.1, 0.0));
        }
        return point2;
    }

    private Entity minecart(ServerWorld world3, BoryaEntity who) {
        StorageMinecartEntity nearest2 = null;
        double nearest = Double.MAX_VALUE;
        for (StorageMinecartEntity tr2 : world3.getEntitiesByClass(StorageMinecartEntity.class, who.getBoundingBox().expand(12.0), tr -> tr.isAlive() && tr.getType() == EntityType.CHEST_MINECART)) {
            double far = tr2.squaredDistanceTo((Entity)who);
            if (far >= nearest || far > 144.0 || false /* 1.16.5: StorageMinecart.getLootTable нет (см. DELTA) */ || TOUCHES_IT.contains(tr2.getUuid()) || this.said.contains("c:" + String.valueOf(tr2.getUuid())) || !Underground.sawHis((World)world3, who, (Entity)tr2)) continue;
            nearest = far;
            nearest2 = tr2;
        }
        return nearest2;
    }

    private BlockPos dungeonClean(ServerWorld world3, BoryaEntity who) {
        for (long toward : this.dungeon) {
            BlockPos where = BlockPos.fromLong((long)toward);
            if (where.getSquaredDistance((Vec3i)who.getBlockPos()) > 100.0 || world3.getBlockState(where).isOf(Blocks.SPAWNER) || !Buildings.saw22((World)world3, (Entity)who, new Vec3d(who.getX(), who.getEyeY(), who.getZ()), where) || !world3.getEntitiesByClass(MobEntity.class, new Box(where).expand(10.0), m -> m.isAlive() && m instanceof Monster).isEmpty()) continue;
            return where;
        }
        return null;
    }

    static BlockPos canyon(ServerWorld world3, BoryaEntity who) {
        return who.isOnGround() ? Buildings.canyon(world3, who.getBlockPos()) : null;
    }

    public static BlockPos canyon(ServerWorld world3, BlockPos feet) {
        BlockPos nearestBottom = Buildings.cliff(world3, feet);
        if (nearestBottom == null) {
            return null;
        }
        double sx = 0.0;
        double sz = 0.0;
        double sxx = 0.0;
        double szz = 0.0;
        double sxz = 0.0;
        int n = 0;
        for (int dx = -12; dx <= 12; ++dx) {
            for (int dz = -12; dz <= 12; ++dz) {
                if (dx * dx + dz * dz > 144 || Buildings.bottom(world3, feet.getX() + dx, feet.getY(), feet.getZ() + dz) == null) continue;
                ++n;
                sx += (double)dx;
                sz += (double)dz;
                sxx += (double)(dx * dx);
                szz += (double)(dz * dz);
                sxz += (double)(dx * dz);
            }
        }
        if (n < 12) {
            return null;
        }
        double mx = sx / (double)n;
        double mz = sz / (double)n;
        double a = sxx / (double)n - mx * mx;
        double c = szz / (double)n - mz * mz;
        double b = sxz / (double)n - mx * mz;
        double TRACK = a + c;
        double root = Math.sqrt(Math.max(0.0, (a - c) * (a - c) / 4.0 + b * b));
        double l1 = TRACK / 2.0 + root;
        double l2 = TRACK / 2.0 - root;
        if (l2 > 9.0 || l1 < 4.0 * Math.max(l2, 0.25)) {
            return null;
        }
        return nearestBottom;
    }

    public static BlockPos cliff(ServerWorld world3, BlockPos feet) {
        for (int dx = -2; dx <= 2; ++dx) {
            for (int dz = -2; dz <= 2; ++dz) {
                BlockPos bottom = Buildings.bottom(world3, feet.getX() + dx, feet.getY(), feet.getZ() + dz);
                if (bottom == null) continue;
                return bottom;
            }
        }
        return null;
    }

    static BlockPos bottom(ServerWorld world3, int x, int y, int z) {
        BlockState s;
        int empty;
        BlockPos.Mutable toward = new BlockPos.Mutable(x, y - 1, z);
        for (empty = 0; empty < 64 && toward.getY() > 0 && (s = world3.getBlockState((BlockPos)toward)).getCollisionShape((BlockView)world3, (BlockPos)toward).isEmpty() && s.getFluidState().isEmpty(); ++empty) {
            toward.move(0, -1, 0);
        }
        return empty >= 12 ? toward.toImmutable() : null;
    }

    private static BlockPos lavaDown(ServerWorld world3, BoryaEntity who) {
        return Buildings.lavaDown(world3, who.getBlockPos(), new Vec3d(who.getX(), who.getEyeY(), who.getZ()), (Entity)who);
    }

    private static BlockPos lavaDown(ServerWorld world3, BlockPos feet, Vec3d eye2, Entity who2) {
        for (int dx = -6; dx <= 6; ++dx) {
            for (int dz = -6; dz <= 6; ++dz) {
                Vec3d top;
                BlockPos bottom = Buildings.bottom(world3, feet.getX() + dx, feet.getY(), feet.getZ() + dz);
                if (bottom == null || !world3.getFluidState(bottom).isIn(FluidTags.LAVA) || world3.raycast(new RaycastContext(eye2, top = Vec3d.ofCenter((Vec3i)bottom).add(0.0, 0.6, 0.0), RaycastContext.ShapeType.COLLIDER, RaycastContext.FluidHandling.NONE, who2)).getType() != HitResult.Type.MISS) continue;
                return bottom;
            }
        }
        return null;
    }

    static boolean huge(ServerWorld world3, BoryaEntity who) {
        return Buildings.huge(world3, new Vec3d(who.getX(), who.getEyeY(), who.getZ()), (Entity)who);
    }

    public static boolean huge(ServerWorld world3, Vec3d eye2, Entity who) {
        Vec3d vec3d = new Vec3d(0.0, 1.0, 0.0);
        if (Buildings.ray(world3, who, eye2, vec3d, 40.0) < 10.0) {
            return false;
        }
        BlockPos ts = new BlockPos(eye2);
        BlockPos.Mutable toward = new BlockPos.Mutable();
        int all2 = 0;
        int air = 0;
        int r = 12;
        for (int dx = -r; dx <= r; dx += 2) {
            for (int dy = -r; dy <= r; dy += 2) {
                for (int dz = -r; dz <= r; dz += 2) {
                    if (dx * dx + dy * dy + dz * dz > r * r) continue;
                    ++all2;
                    toward.set(ts.getX() + dx, ts.getY() + dy, ts.getZ() + dz);
                    if (!world3.getBlockState((BlockPos)toward).isAir()) continue;
                    ++air;
                }
            }
        }
        return (double)air >= (double)all2 * 0.45;
    }

    private static double ray(ServerWorld world3, Entity who, Vec3d offFrom, Vec3d whereTo, double far) {
        BlockHitResult hit = world3.raycast(new RaycastContext(offFrom, offFrom.add(whereTo.multiply(far)), RaycastContext.ShapeType.COLLIDER, RaycastContext.FluidHandling.NONE, who));
        return hit.getType() == HitResult.Type.MISS ? far : hit.getPos().distanceTo(offFrom);
    }

    private void sayWhatSaw(ServerWorld world3, BoryaEntity who, long now2) {
        Object SCREAMER;
        BlockPos first;
        StructureStart her;
        String key;
        List<BlockPos> frameBox;
        StructurePiece piece3;
        StructureStart STRONG;
        List<Vec3d> line;
        for (BlockPos where : Buildings.saw2(world3, who, this.overview.spawner(), 3)) {
            String whose = Buildings.whoseSpawner((World)world3, where);
            this.spawner.putIfAbsent(where.asLong(), whose == null ? "" : whose);
            if (Buildings.dungeon2(whose) && Buildings.building2(world3, where, StructureFeature.MINESHAFT) == null && Buildings.building2(world3, where, StructureFeature.STRONGHOLD) == null && Buildings.building2(world3, where, (StructureFeature<?>)null) == null) {
                this.dungeon.add(where.asLong());
            }
            if (!this.said.add("s:" + where.asLong()) || !this.aboutItSpawner(who, where, whose)) continue;
            return;
        }
        StructureStart mine = Buildings.building2(world3, who.getBlockPos(), StructureFeature.MINESHAFT);
        if (mine != null && who.met().met2(Lines.MINE_ABANDONED) > 0 && !this.said.contains("r:" + Buildings.key(mine)) && (line = this.lineRails(world3, who)).size() >= 4) {
            this.line = line;
            this.alongLine = 0.0;
            who.lookForNowSay(line.get(0), this);
            if (Remark.say2(who, Lines.MINE_RAILS, this)) {
                this.said.add("r:" + Buildings.key(mine));
                McFriend.LOGGER.info("Боря: рельсы — гляжу вдоль, {} точек, от {}", line.size(), new BlockPos((line.get(0))).toShortString());
                return;
            }
            this.line = null;
        }
        if ((STRONG = Buildings.building2(world3, who.getBlockPos(), StructureFeature.STRONGHOLD)) != null && (piece3 = Buildings.piece3(STRONG, who.getBlockPos())) != null && piece3.getType() == StructurePieceType.STRONGHOLD_LIBRARY) {
            String key2 = "l:" + new BlockPos(piece3.getBoundingBox().getCenter()).asLong();
            List<BlockPos> shelf = Buildings.saw2(world3, who, this.overview.shelf(), 5);
            if (shelf.size() >= 5 && !this.said.contains(key2)) {
                who.lookForNowSay(Vec3d.ofCenter((Vec3i)((Vec3i)shelf.get(0))), this);
                if (Remark.say2(who, Lines.MINE_LIBRARY, this)) {
                    this.said.add(key2);
                    return;
                }
            }
        }
        if ((frameBox = Buildings.saw2(world3, who, this.overview.frameBox(), 12)).size() >= 2 && !this.said.contains(key = "f:" + ((her = Buildings.building2(world3, first = frameBox.get(0), StructureFeature.STRONGHOLD)) != null ? Buildings.key(her) : first.asLong()))) {
            who.lookForNowSay(Buildings.middle(frameBox), this);
            if (Remark.say2(who, Lines.MINE_FRAME_BOX, this)) {
                this.said.add(key);
                return;
            }
        }
        List<BlockPos> screamerVisible = Buildings.saw2(world3, who, this.overview.screamer(), 1);
        if (who.met().met2(Lines.MINE_SCREAMER) == 0 && !screamerVisible.isEmpty()) {
            who.lookForNowSay(Vec3d.ofCenter((Vec3i)screamerVisible.get(0)), this);
            if (Remark.say2(who, Lines.MINE_SCREAMER, this)) {
                who.met().met(Lines.MINE_SCREAMER);
                return;
            }
        }
        for (BlockPos stone2 : Buildings.saw2(world3, who, this.overview.obsidian(), 3)) {
            StructureStart portal = Buildings.building2(world3, stone2, StructureFeature.RUINED_PORTAL);
            if (portal == null || this.said.contains("p:" + Buildings.key(portal))) continue;
            who.lookForNowSay(Vec3d.ofCenter((Vec3i)stone2), this);
            if (!Remark.say2(who, Lines.MINE_RUINED_PORTAL, this)) continue;
            this.said.add("p:" + Buildings.key(portal));
            return;
        }
        PlayerEntity youLava = Underground.you(who);
        if (now2 - this.lavaIn >= 3600L && youLava != null && (double)youLava.distanceTo((Entity)who) <= 8.0 && youLava.isOnGround() && Buildings.cliff(world3, youLava.getBlockPos()) != null) {
            BlockPos lava = Buildings.lavaDown(world3, youLava.getBlockPos(), new Vec3d(youLava.getX(), youLava.getEyeY(), youLava.getZ()), (Entity)youLava);
            if (lava == null) {
                lava = Buildings.lavaDown(world3, who.getBlockPos(), new Vec3d(who.getX(), who.getEyeY(), who.getZ()), (Entity)who);
            }
            if (lava != null) {
                who.lookForNowSay(Vec3d.ofCenter((Vec3i)lava), this);
                if (Remark.say2(who, Lines.MINE_CANYON_LAVA, this)) {
                    this.lavaIn = now2;
                }
            }
        }
    }

    private static Vec3d middle(List<BlockPos> what) {
        double x = 0.0;
        double y = 0.0;
        double z = 0.0;
        for (BlockPos r2 : what) {
            x += (double)r2.getX() + 0.5;
            y += (double)r2.getY() + 0.5;
            z += (double)r2.getZ() + 0.5;
        }
        return new Vec3d(x / (double)what.size(), y / (double)what.size(), z / (double)what.size());
    }

    public static String whoseSpawner(World world3, BlockPos where) {
        BlockEntity blockEntity = world3.getBlockEntity(where);
        if (!(blockEntity instanceof MobSpawnerBlockEntity)) {
            return null;
        }
        MobSpawnerBlockEntity with = (MobSpawnerBlockEntity)blockEntity;
        return Buildings.whose(with);
    }

    static String whose(MobSpawnerBlockEntity with) {
        NbtCompound tr = with.getLogic().toTag(new NbtCompound());
        String id = tr.getCompound("SpawnData").getCompound("entity").getString("id");
        return id.isEmpty() ? null : id;
    }

    static boolean dungeon2(String whose) {
        return "minecraft:zombie".equals(whose) || "minecraft:skeleton".equals(whose) || "minecraft:spider".equals(whose);
    }

    private boolean aboutItSpawner(BoryaEntity who, BlockPos where, String whose) {
        String string;
        if (whose == null) {
            string = null;
        } else {
            switch (whose) {
                case "minecraft:zombie": {
                    string = "зомби";
                    break;
                }
                case "minecraft:skeleton": {
                    string = "скелет";
                    break;
                }
                case "minecraft:spider": {
                    string = "паук";
                    break;
                }
                default: {
                    string = null;
                }
            }
        }
        String mark = string;
        who.lookForNowSay(Vec3d.ofCenter((Vec3i)where), this);
        boolean willSay = "minecraft:cave_spider".equals(whose) ? Remark.say2(who, Lines.MINE_SPAWNER_SPIDER, this) : mark != null && Remark.say2(who, Lines.MINE_SPAWNER, this, Set.of(mark), Set.of(mark));
        McFriend.LOGGER.info("Боря: спавнер {} ({}) — {}", new Object[]{where.toShortString(), whose, willSay ? "сказал" : "фраз нет, молчу"});
        return willSay;
    }

    private void torch(ServerWorld world3, BoryaEntity who) {
        if (who.met().met2(Lines.MINE_TORCH) > 0 || Underground.you(who) == null) {
            return;
        }
        BlockPos climb = this.climb(world3, who);
        if (climb == null) {
            return;
        }
        who.lookForNowSay(Vec3d.ofCenter((Vec3i)climb), this);
        if (Remark.say2(who, Lines.MINE_TORCH, this)) {
            who.met().met(Lines.MINE_TORCH);
            McFriend.LOGGER.info("Боря: из спавнера {} лезут — про факел", climb.toShortString());
        }
    }

    private BlockPos climb(ServerWorld world3, BoryaEntity who) {
        for (Map.Entry<Long, String> e : this.spawner.entrySet()) {
            BlockPos where = BlockPos.fromLong((long)e.getKey());
            if (where.getSquaredDistance((Vec3i)who.getBlockPos()) > 256.0 || !world3.getBlockState(where).isOf(Blocks.SPAWNER) || world3.getEntitiesByClass(MobEntity.class, new Box(where).expand(4.0), m -> m.isAlive() && m instanceof Monster && m.age < 60).isEmpty()) continue;
            return where;
        }
        return null;
    }

    private List<Vec3d> lineRails(ServerWorld world3, BoryaEntity who) {
        List<BlockPos> saw22 = Buildings.saw2(world3, who, this.overview.rails(), 1);
        if (saw22.isEmpty()) {
            return List.of();
        }
        ArrayList<BlockPos> path = new ArrayList<BlockPos>();
        HashSet<BlockPos> was = new HashSet<BlockPos>();
        BlockPos now2 = saw22.get(0);
        Vec3d eye2 = new Vec3d(who.getX(), who.getEyeY(), who.getZ());
        while (now2 != null && path.size() < 16) {
            path.add(now2);
            was.add(now2);
            BlockPos far2 = null;
            double farOffFrom = -1.0;
            for (Direction d : Direction.Type.HORIZONTAL) {
                for (int dy = -1; dy <= 1; ++dy) {
                    double offFrom;
                    BlockPos r2 = now2.offset(d).up(dy);
                    if (was.contains(r2) || !world3.getBlockState(r2).isIn(BlockTags.RAILS) || !Buildings.saw22((World)world3, (Entity)who, eye2, r2) || !((offFrom = Vec3d.ofCenter((Vec3i)r2).squaredDistanceTo(eye2)) > farOffFrom)) continue;
                    farOffFrom = offFrom;
                    far2 = r2;
                }
            }
            now2 = far2;
        }
        ArrayList<Vec3d> point2 = new ArrayList<Vec3d>();
        for (BlockPos r2 : path) {
            point2.add(Vec3d.ofBottomCenter((Vec3i)r2).add(0.0, 0.1, 0.0));
        }
        return point2;
    }

    private void leadAlongRails(BoryaEntity who) {
        if (this.line == null) {
            return;
        }
        if (!who.bubble().my(this) && who.bubble().whose() != this) {
            this.line = null;
            return;
        }
        if (who.bubble().whose() != this) {
            return;
        }
        this.alongLine += 0.125;
        int n = this.line.size();
        double circle = (double)(n - 1) * 2.0;
        double tr = this.alongLine % circle;
        double where = tr <= (double)(n - 1) ? tr : circle - tr;
        int i = (int)Math.floor(where);
        Vec3d a = this.line.get(Math.min(i, n - 1));
        Vec3d b = this.line.get(Math.min(i + 1, n - 1));
        who.lookFar(Vecs.lerp(a, b, where - (double)i), this);
    }

    private void spider(BoryaEntity who, long now2) {
        if (now2 - this.spiderIn < 2400L || Underground.you(who) == null) {
            return;
        }
        BlockPos feet = who.getBlockPos();
        if (!who.getEntityWorld().getBlockState(feet).isOf(Blocks.COBWEB) && !who.getEntityWorld().getBlockState(feet.up()).isOf(Blocks.COBWEB)) {
            return;
        }
        if (Remark.say2(who, Lines.MINE_SPIDER, this)) {
            this.spiderIn = now2;
            McFriend.LOGGER.info("Боря: застрял в паутине");
        }
    }

    private void trialAndStores(ServerWorld world3, BoryaEntity who) {
        // 1.16.5: испытательных спавнеров и хранилищ нет — вырезано.
    }

    public boolean ring(BoryaEntity who) {
        if (!this.geodeSaw || who.met().met2(Lines.MINE_GEODE) > 0 || !who.isOnGround()) {
            return false;
        }
        BlockState under = who.getEntityWorld().getBlockState(who.getBlockPos().down());
        return false;
    }

    public boolean play(BoryaEntity who) {
        ServerWorld world3;
        World world;
        return who.met().met2(Lines.MINE_GEODE) > 0 && this.youByGeode(who) && !this.overview.crystal2().isEmpty() && (world = who.getEntityWorld()) instanceof ServerWorld && !Buildings.saw2(world3 = (ServerWorld)world, who, this.overview.crystal2(), 1).isEmpty();
    }

    public boolean youByGeode(BoryaEntity who) {
        PlayerEntity you = Underground.you(who);
        if (you == null) {
            return false;
        }
        for (List<BlockPos> what : List.of(this.overview.crystal2(), this.overview.amethyst())) {
            for (BlockPos toward : what) {
                if (!(Vec3d.ofCenter((Vec3i)toward).distanceTo(you.getPos()) <= 6.0)) continue;
                return true;
            }
        }
        return false;
    }

    static boolean inGeode(ServerWorld world3, BoryaEntity who) {
        BlockPos feet = who.getBlockPos();
        if (Buildings.blockGeode(world3.getBlockState(feet.down())) || Buildings.blockGeode(world3.getBlockState(feet))) {
            return true;
        }
        BlockPos head = feet.up();
        int walls = 0;
        block0: for (Direction d : Direction.values()) {
            for (int i = 1; i <= 5; ++i) {
                BlockState s = world3.getBlockState(head.offset(d, i));
                if (s.isAir()) continue;
                if (!Buildings.blockGeode(s)) continue block0;
                ++walls;
                continue block0;
            }
        }
        return walls >= 4;
    }

    static boolean blockGeode(BlockState s) {
        return s.isOf(Blocks.BASALT) || Buildings.crystal(s);
    }

    public List<BlockPos> crystal2(BoryaEntity who) {
        List<BlockPos> list;
        World world = who.getEntityWorld();
        if (world instanceof ServerWorld) {
            ServerWorld world3 = (ServerWorld)world;
            list = Buildings.saw2(world3, who, this.overview.crystal2(), 6);
        } else {
            list = List.of();
        }
        return list;
    }

    public List<BlockPos> amethyst() {
        return this.overview.amethyst();
    }

    public static boolean noticed(BoryaEntity who, MobEntity m, Object whose) {
        Identifier kind = null;
        Object object = m instanceof SlimeEntity && !(m instanceof MagmaCubeEntity) ? Lines.MINE_SLIME : (false ? Lines.MINE_BREEZE : (kind = false ? Lines.MINE_WARDEN : null));
        if (kind == null) {
            return false;
        }
        long now2 = who.getEntityWorld().getTime();
        if (Lines.MINE_WARDEN.equals(kind)) {
            if (now2 - who.building22().wardenIn >= 200L && Remark.say2(who, kind, whose)) {
                who.building22().wardenIn = now2;
                McFriend.LOGGER.info("Боря: Варден — «уходим»");
            }
            who.underGround().willSayAboutIt(m);
            return true;
        }
        if (who.met().met2(kind) > 0) {
            return false;
        }
        if (Remark.say2(who, kind, null)) {
            who.met().met(kind);
            who.underGround().willSayAboutIt(m);
            McFriend.LOGGER.info("Боря: {} впервые", kind.getPath());
            return true;
        }
        return false;
    }

    void spawnerBroke(BoryaEntity who, BlockPos where, String whose) {
        this.spawner.remove(where.asLong());
        World world = who.getEntityWorld();
        if (world instanceof ServerWorld) {
            ServerWorld world3 = (ServerWorld)world;
            if (Buildings.dungeon2(whose) && Buildings.building2(world3, where, StructureFeature.MINESHAFT) == null && Buildings.building2(world3, where, StructureFeature.STRONGHOLD) == null) {
                this.dungeon.add(where.asLong());
            }
        }
        if (Underground.you(who) != null && Remark.say2(who, Lines.MINE_SPAWNER_BROKE, this)) {
            McFriend.LOGGER.info("Боря: ты сломал спавнер {} ({}) — рад", where.toShortString(), whose);
        }
    }

    void silverfish(BoryaEntity who) {
        if (who.met().met2(Lines.MINE_SILVERFISH) == 0 && Underground.you(who) != null && Remark.say2(who, Lines.MINE_SILVERFISH, this)) {
            who.met().met(Lines.MINE_SILVERFISH);
            McFriend.LOGGER.info("Боря: чешуйница из камня в крепости");
        }
    }

    void portal(BoryaEntity who, boolean edge, BlockPos where) {
        boolean home;
        if (Underground.you(who) == null) {
            return;
        }
        who.lookForNowSay(Vec3d.ofCenter((Vec3i)where), this);
        boolean bl = home = who.home().home() != null;
        boolean willSay = edge ? Remark.say2(who, Lines.MINE_PORTAL_EDGE, this, home ? Set.of("дом") : Set.of()) : Remark.say2(who, Lines.MINE_PORTAL_HELL, this);
        McFriend.LOGGER.info("Боря: портал {} открылся у {} — {}", new Object[]{edge ? "в Край" : "в ад", where.toShortString(), willSay ? "сказал" : "не сказал"});
    }

    public static void underKey() {
        Platform.get().events().blockBroken((world3, you, where, what, block) -> {
            ServerWorld server;
            block10: {
                block9: {
                    if (!(world3 instanceof ServerWorld)) break block9;
                    server = (ServerWorld)world3;
                    if (!you.isSpectator()) break block10;
                }
                return;
            }
            if (what.isOf(Blocks.SPAWNER)) {
                String string;
                if (block instanceof MobSpawnerBlockEntity) {
                    MobSpawnerBlockEntity with = (MobSpawnerBlockEntity)block;
                    string = Buildings.whose(with);
                } else {
                    string = null;
                }
                String whose = string;
                for (BoryaEntity borya : server.getNonSpectatingEntities(BoryaEntity.class, new Box(where).expand(24.0))) {
                    borya.building22().spawnerBroke(borya, where, whose);
                }
            }
            if (what.getBlock() instanceof InfestedBlock && Buildings.building2(server, where, StructureFeature.STRONGHOLD) != null) {
                for (BoryaEntity borya : server.getNonSpectatingEntities(BoryaEntity.class, new Box(where).expand(16.0))) {
                    borya.building22().silverfish(borya);
                }
            }
        });
        Platform.get().events().useBlock((you, world3, hand, hit) -> {
            ServerWorld server;
            block7: {
                block6: {
                    if (world3.isClient || !(world3 instanceof ServerWorld)) break block6;
                    server = (ServerWorld)world3;
                    if (!you.isSpectator()) break block7;
                }
                return ActionResult.PASS;
            }
            ItemStack inHand = you.getStackInHand(hand);
            BlockPos where = hit.getBlockPos();
            BlockState s = world3.getBlockState(where);
            if (s.isOf(Blocks.END_PORTAL_FRAME) && inHand.getItem() == Items.ENDER_EYE && !((Boolean)s.get((Property)EndPortalFrameBlock.EYE)).booleanValue()) {
                WAIT.add(new WeWait(server, where, true, server.getTime() + 5L));
            } else if (inHand.getItem() == Items.FLINT_AND_STEEL || inHand.getItem() == Items.FIRE_CHARGE) {
                WAIT.add(new WeWait(server, where.offset(hit.getSide()), false, server.getTime() + 5L));
            }
            return ActionResult.PASS;
        });
        Platform.get().events().useEntity((you, world3, hand, who2, hit) -> {
            if (!world3.isClient && who2.getType() == EntityType.CHEST_MINECART) {
                TOUCHES_IT.add(who2.getUuid());
            }
            return ActionResult.PASS;
        });
        Platform.get().events().attackEntity((you, world3, hand, who2, hit) -> {
            if (!world3.isClient && who2.getType() == EntityType.CHEST_MINECART) {
                TOUCHES_IT.add(who2.getUuid());
            }
            return ActionResult.PASS;
        });
        Platform.get().events().serverTickEnd(server -> {
            if (WAIT.isEmpty()) {
                return;
            }
            for (WeWait emph : List.copyOf(WAIT)) {
                BlockPos portal = Buildings.foundPortal(emph.world3(), emph.where(), emph.edge());
                if (portal != null) {
                    WAIT.remove(emph);
                    for (BoryaEntity borya : emph.world3().getNonSpectatingEntities(BoryaEntity.class, new Box(portal).expand(32.0))) {
                        borya.building22().portal(borya, emph.edge(), portal);
                    }
                    continue;
                }
                if (emph.world3().getTime() <= emph.to()) continue;
                WAIT.remove(emph);
            }
        });
    }

    private static BlockPos foundPortal(ServerWorld world3, BlockPos where, boolean edge) {
        int r = edge ? 3 : 2;
        for (BlockPos r2 : BlockPos.iterate((BlockPos)where.add(-r, -r, -r), (BlockPos)where.add(r, r, r))) {
            BlockState s = world3.getBlockState(r2);
            if (!(edge ? s.isOf(Blocks.END_PORTAL) : s.isOf(Blocks.NETHER_PORTAL))) continue;
            return r2.toImmutable();
        }
        return null;
    }

    public static boolean bySpawner(BoryaEntity who, BlockPos place3) {
        for (long toward : who.building22().spawner.keySet()) {
            BlockPos where = BlockPos.fromLong((long)toward);
            if (!(Vec3d.ofCenter((Vec3i)where).distanceTo(Vec3d.ofBottomCenter((Vec3i)place3)) < 5.0) || !who.getEntityWorld().getBlockState(where).isOf(Blocks.SPAWNER)) continue;
            return true;
        }
        return false;
    }

    public void save(NbtCompound tag) {
        NbtCompound my2 = new NbtCompound();
        NbtList said = new NbtList();
        for (String with : this.said) {
            said.add(NbtString.of((String)with));
        }
        my2.put("сказано", (NbtElement)said);
        NbtList spawner = new NbtList();
        for (Map.Entry<Long, String> e : this.spawner.entrySet()) {
            NbtCompound with = new NbtCompound();
            with.putLong("где", e.getKey().longValue());
            with.putString("чей", e.getValue());
            spawner.add(with);
        }
        my2.put("спавнеры", (NbtElement)spawner);
        my2.putLongArray("темницы", this.dungeon.stream().mapToLong(Long::longValue).toArray());
        my2.putBoolean("жеодуВидел", this.geodeSaw);
        tag.put("mcfriend_постройки", (NbtElement)my2);
    }

    public void load(NbtCompound tag) {
        if (!tag.contains("mcfriend_постройки")) {
            return;
        }
        NbtCompound my2 = tag.getCompound("mcfriend_постройки");
        this.said.clear();
        for (NbtElement with : my2.getList("сказано", 8)) {
            this.said.add(with.asString());
        }
        this.spawner.clear();
        for (NbtElement tr : my2.getList("спавнеры", 10)) {
            NbtCompound with = (NbtCompound)tr;
            this.spawner.put(with.getLong("где"), with.getString("чей"));
        }
        this.dungeon.clear();
        for (long toward : my2.getLongArray("темницы")) {
            this.dungeon.add(toward);
        }
        this.geodeSaw = my2.getBoolean("жеодуВидел");
    }

    public void forgets() {
        this.said.clear();
        this.spawner.clear();
        this.dungeon.clear();
        this.geodeSaw = false;
        this.entered.clear();
        this.spiderIn = -4611686018427387904L;
        this.lavaIn = -4611686018427387904L;
        this.wardenIn = -4611686018427387904L;
    }

    public String overviewLines() {
        Overview o = this.overview;
        return "спавнеров " + o.spawner().size() + ", рельсов " + o.rails().size() + ", подпорок " + o.props().size() + ", паутины " + o.spider().size() + ", полок " + o.shelf().size() + ", рамок " + o.frameBox().size() + ", крикунов " + o.screamer().size() + ", кристаллов " + o.crystal2().size() + ", аметиста " + o.amethyst().size() + ", костей " + o.bones().size() + ", обсидиана " + o.obsidian().size() + ", скалка " + o.rockShort().size() + (this.darkness ? ", тьма" : "");
    }

    record Overview(List<BlockPos> spawner, List<BlockPos> rails, List<BlockPos> props, List<BlockPos> spider, List<BlockPos> shelf, List<BlockPos> frameBox, List<BlockPos> screamer, List<BlockPos> trial, List<BlockPos> storage, List<BlockPos> crystal2, List<BlockPos> amethyst, List<BlockPos> bones, List<BlockPos> obsidian, List<BlockPos> rockShort, List<BlockPos> moss, List<BlockPos> hall) {
        static final Overview EMPTY = new Overview(List.of(), List.of(), List.of(), List.of(), List.of(), List.of(), List.of(), List.of(), List.of(), List.of(), List.of(), List.of(), List.of(), List.of(), List.of(), List.of());
    }

    private record WeWait(ServerWorld world3, BlockPos where, boolean edge, long to) {
    }
}

