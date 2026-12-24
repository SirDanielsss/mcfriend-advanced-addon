package net.donila.friend.task;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.Map.Entry;
import net.donila.friend.platform.Platform;
import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.talk.Lines;
import net.donila.friend.talk.Met;
import net.donila.friend.talk.Remark;


import net.minecraft.core.BlockPos;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Position;
import net.minecraft.core.Vec3i;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.tags.StructureTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.monster.MagmaCube;
import net.minecraft.world.entity.monster.Slime;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.AbstractMinecartContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.ClipContext.Block;
import net.minecraft.world.level.ClipContext.Fluid;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.EndPortalFrameBlock;
import net.minecraft.world.level.block.InfestedBlock;
import net.minecraft.world.level.block.TrialSpawnerBlock;
import net.minecraft.world.level.block.VaultBlock;
import net.minecraft.world.level.block.entity.SpawnerBlockEntity;
import net.minecraft.world.level.block.entity.trialspawner.TrialSpawnerState;
import net.minecraft.world.level.block.entity.vault.VaultState;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.BuiltinStructures;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceType;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult.Type;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;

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
    private final Set<String> said = new HashSet<>();
    private final Map<Long, String> spawner = new HashMap<>();
    private final Set<Long> dungeon = new HashSet<>();
    private boolean geodeSaw;
    private long spiderIn = -4611686018427387904L;
    private long lavaIn = -4611686018427387904L;
    private final Map<Long, BlockPos> entered = new HashMap<>();
    private final Map<Long, TrialSpawnerState> trial = new HashMap<>();
    private final Map<Long, VaultState> storage = new HashMap<>();
    private boolean darkness;
    private boolean crouch;
    private Buildings.Overview overview = Buildings.Overview.EMPTY;
    private boolean existsMet;
    private Vec3 youWas;
    private long youStandsWith;
    private List<Vec3> line;
    private double alongLine;
    private long wardenIn = -4611686018427387904L;
    private static final Set<UUID> TOUCHES_IT = Collections.synchronizedSet(new HashSet<>());
    static final double LAVA_YOU_NEAREST = 8.0;
    static final int HUGE_SPHERE = 12;
    static final double HUGE_AIR = 0.45;
    static final double BY_GEODE = 6.0;
    private static final List<Buildings.WeWait> WAIT = new ArrayList<>();

    public boolean existsMet() {
        return this.existsMet;
    }

    static StructureStart building2(ServerLevel world3, BlockPos where, ResourceKey<Structure> which) {
        StructureStart s = world3.structureManager().getStructureWithPieceAt(where, h -> h.is(which));
        return s.isValid() ? s : null;
    }

    static StructureStart building2(ServerLevel world3, BlockPos where, TagKey<Structure> genus) {
        StructureStart s = world3.structureManager().getStructureWithPieceAt(where, genus);
        return s.isValid() ? s : null;
    }

    static StructurePiece piece3(StructureStart s, BlockPos where) {
        for (StructurePiece p : s.getPieces()) {
            if (p.getBoundingBox().isInside(where)) {
                return p;
            }
        }

        return null;
    }

    static long key(StructureStart s) {
        return s.getChunkPos().toLong();
    }

    public static boolean inDarkness(Entity who) {
        return who.level().getBiome(who.blockPosition()).is(Biomes.DEEP_DARK);
    }

    public static float quiet(Entity who) {
        return who instanceof BoryaEntity && inDarkness(who) ? 0.33333334F : 1.0F;
    }

    public boolean darkness() {
        return this.darkness;
    }

    public boolean crouch() {
        return this.crouch;
    }

    public void tick(BoryaEntity who) {
        if (who.level() instanceof ServerLevel world3) {
            long var6 = world3.getGameTime();
            if (who.tickCount % 10 == 0) {
                boolean was = this.darkness;
                this.darkness = inDarkness(who);
                if (was != this.darkness) {
                    who.applyDefaultSpeed();
                    McFriend.LOGGER.info("Боря: {}", this.darkness ? "вошёл в глубокую тьму" : "вышел из глубокой тьмы");
                }

                this.trackBehindByYou(who, var6);
                this.noteDownEntrance(world3, who);
            }

            if (this.darkness) {
                who.eyes().fight(16);
                BlockPos goals2 = who.goalsMove();
                this.crouch = goals2 != null && Vec3.atBottomCenterOf(goals2).distanceTo(who.position()) <= 6.0;
            } else {
                this.crouch = false;
            }

            this.leadAlongRails(who);
            if (who.tickCount % 10 == 0) {
                this.spider(who, var6);
                this.trialAndStores(world3, who);
                this.torch(world3, who);
            }

            if (who.tickCount % 20 == 0) {
                if (Cramped.underGround(world3, who.blockPosition()) && Underground.you(who) != null) {
                    this.overview = this.inspects(world3, who);
                    this.forgetsFar(who);
                    this.existsMet = this.met(world3, who) != null;
                    if (Underground.free(who) && !who.bubble().say()) {
                        this.sayWhatSaw(world3, who, var6);
                    }
                } else {
                    this.overview = Buildings.Overview.EMPTY;
                    this.existsMet = false;
                }
            }
        }
    }

    private void trackBehindByYou(BoryaEntity who, long now2) {
        Player you = Underground.you(who);
        if (you == null) {
            this.youWas = null;
        } else {
            if (this.youWas == null || you.position().distanceTo(this.youWas) > 0.3) {
                this.youWas = you.position();
                this.youStandsWith = now2;
            }
        }
    }

    public boolean youStands(BoryaEntity who) {
        return this.youWas != null && who.level().getGameTime() - this.youStandsWith >= 60L;
    }

    private void noteDownEntrance(ServerLevel world3, BoryaEntity who) {
        BlockPos feet = who.blockPosition();

        for (ResourceKey<Structure> which : List.of(BuiltinStructures.STRONGHOLD, BuiltinStructures.ANCIENT_CITY, BuiltinStructures.TRIAL_CHAMBERS)) {
            StructureStart s = building2(world3, feet, which);
            if (s != null) {
                this.entered.putIfAbsent(key(s), feet);
            }
        }
    }

    private boolean inside(StructureStart s, BoryaEntity who) {
        BlockPos entrance = this.entered.get(key(s));
        return entrance != null && Vec3.atBottomCenterOf(entrance).distanceTo(who.position()) >= 6.0;
    }

    private void forgetsFar(BoryaEntity who) {
        BlockPos ya = who.blockPosition();
        this.entered.values().removeIf(where -> where.distSqr(ya) > 90000.0);
        this.trial.keySet().removeIf(toward -> BlockPos.of(toward).distSqr(ya) > 4096.0);
        this.storage.keySet().removeIf(toward -> BlockPos.of(toward).distSqr(ya) > 4096.0);
    }

    private Buildings.Overview inspects(ServerLevel world3, BoryaEntity who) {
        BlockPos ts = BlockPos.containing(who.getEyePosition());
        List<BlockPos> spawner = new ArrayList<>();
        List<BlockPos> rails = new ArrayList<>();
        List<BlockPos> props = new ArrayList<>();
        List<BlockPos> spider = new ArrayList<>();
        List<BlockPos> shelf = new ArrayList<>();
        List<BlockPos> frameBox = new ArrayList<>();
        List<BlockPos> screamer = new ArrayList<>();
        List<BlockPos> trial = new ArrayList<>();
        List<BlockPos> storage = new ArrayList<>();
        List<BlockPos> crystal2 = new ArrayList<>();
        List<BlockPos> amethyst = new ArrayList<>();
        List<BlockPos> bones = new ArrayList<>();
        List<BlockPos> obsidian = new ArrayList<>();
        List<BlockPos> rockShort = new ArrayList<>();
        List<BlockPos> moss = new ArrayList<>();
        List<BlockPos> hall = new ArrayList<>();
        MutableBlockPos toward = new MutableBlockPos();

        for (int dx = -10; dx <= 10; dx++) {
            for (int dy = -10; dy <= 10; dy++) {
                for (int dz = -10; dz <= 10; dz++) {
                    if (dx * dx + dy * dy + dz * dz <= 100) {
                        toward.set(ts.getX() + dx, ts.getY() + dy, ts.getZ() + dz);
                        BlockState s = world3.getBlockState(toward);
                        if (!s.isAir()) {
                            List<BlockPos> whereTo = s.is(Blocks.SPAWNER)
                                ? spawner
                                : (
                                    s.is(BlockTags.RAILS)
                                        ? rails
                                        : (
                                            s.is(BlockTags.WOODEN_FENCES)
                                                ? props
                                                : (
                                                    s.is(Blocks.COBWEB)
                                                        ? spider
                                                        : (
                                                            s.is(Blocks.BOOKSHELF)
                                                                ? shelf
                                                                : (
                                                                    s.is(Blocks.END_PORTAL_FRAME)
                                                                        ? frameBox
                                                                        : (
                                                                            s.is(Blocks.SCULK_SHRIEKER)
                                                                                ? screamer
                                                                                : (
                                                                                    s.is(Blocks.TRIAL_SPAWNER)
                                                                                        ? trial
                                                                                        : (
                                                                                            s.is(Blocks.VAULT)
                                                                                                ? storage
                                                                                                : (
                                                                                                    crystal(s)
                                                                                                        ? crystal2
                                                                                                        : (
                                                                                                            s.is(Blocks.AMETHYST_BLOCK)
                                                                                                                    || s.is(Blocks.BUDDING_AMETHYST)
                                                                                                                ? amethyst
                                                                                                                : (
                                                                                                                    s.is(Blocks.BONE_BLOCK)
                                                                                                                        ? bones
                                                                                                                        : (
                                                                                                                            s.is(Blocks.OBSIDIAN)
                                                                                                                                    || s.is(
                                                                                                                                        Blocks.CRYING_OBSIDIAN
                                                                                                                                    )
                                                                                                                                ? obsidian
                                                                                                                                : (
                                                                                                                                    s.is(Blocks.SCULK)
                                                                                                                                            || s.is(
                                                                                                                                                Blocks.SCULK_SENSOR
                                                                                                                                            )
                                                                                                                                            || s.is(
                                                                                                                                                Blocks.SCULK_CATALYST
                                                                                                                                            )
                                                                                                                                            || s.is(
                                                                                                                                                Blocks.SCULK_VEIN
                                                                                                                                            )
                                                                                                                                        ? rockShort
                                                                                                                                        : (
                                                                                                                                            s.is(
                                                                                                                                                    Blocks.MOSSY_COBBLESTONE
                                                                                                                                                )
                                                                                                                                                ? moss
                                                                                                                                                : (
                                                                                                                                                    !s.is(
                                                                                                                                                                Blocks.DECORATED_POT
                                                                                                                                                            )
                                                                                                                                                            && !s.is(
                                                                                                                                                                Blocks.WAXED_COPPER_BULB
                                                                                                                                                            )
                                                                                                                                                            && !s.is(
                                                                                                                                                                Blocks.WAXED_OXIDIZED_COPPER_BULB
                                                                                                                                                            )
                                                                                                                                                            && !s.is(
                                                                                                                                                                Blocks.WAXED_CHISELED_COPPER
                                                                                                                                                            )
                                                                                                                                                            && !s.is(
                                                                                                                                                                Blocks.CHISELED_TUFF
                                                                                                                                                            )
                                                                                                                                                            && !s.is(
                                                                                                                                                                Blocks.CHISELED_TUFF_BRICKS
                                                                                                                                                            )
                                                                                                                                                        ? null
                                                                                                                                                        : hall
                                                                                                                                                )
                                                                                                                                        )
                                                                                                                                )
                                                                                                                        )
                                                                                                                )
                                                                                                        )
                                                                                                )
                                                                                        )
                                                                                )
                                                                        )
                                                                )
                                                        )
                                                )
                                        )
                                );
                            if (whereTo != null) {
                                whereTo.add(toward.immutable());
                            }
                        }
                    }
                }
            }
        }

        Vec3 eye2 = who.getEyePosition();
        Comparator<BlockPos> nearest = Comparator.comparingDouble(r2 -> Vec3.atCenterOf(r2).distanceToSqr(eye2));

        for (List<BlockPos> list2 : List.of(
            spawner, rails, props, spider, shelf, frameBox, screamer, trial, storage, crystal2, amethyst, bones, obsidian, rockShort, moss, hall
        )) {
            list2.sort(nearest);
        }

        return new Buildings.Overview(
            spawner, rails, props, spider, shelf, frameBox, screamer, trial, storage, crystal2, amethyst, bones, obsidian, rockShort, moss, hall
        );
    }

    public static boolean crystal(BlockState s) {
        return s.is(Blocks.AMETHYST_CLUSTER) || s.is(Blocks.LARGE_AMETHYST_BUD) || s.is(Blocks.MEDIUM_AMETHYST_BUD) || s.is(Blocks.SMALL_AMETHYST_BUD);
    }

    static List<BlockPos> saw2(ServerLevel world3, BoryaEntity who, List<BlockPos> what, int n) {
        List<BlockPos> saw22 = new ArrayList<>();
        Vec3 eye2 = who.getEyePosition();

        for (BlockPos r2 : what) {
            if (saw22(world3, who, eye2, r2)) {
                saw22.add(r2);
                if (saw22.size() >= n) {
                    break;
                }
            }
        }

        return saw22;
    }

    static boolean saw22(Level world3, Entity who, Vec3 eye2, BlockPos toward) {
        BlockHitResult hit = world3.clip(new ClipContext(eye2, Vec3.atCenterOf(toward), Block.COLLIDER, Fluid.NONE, who));
        return hit.getType() == Type.MISS || hit.getBlockPos().equals(toward);
    }

    Underground.Meeting met(ServerLevel world3, BoryaEntity who) {
        BlockPos feet = who.blockPosition();
        Met met = who.met();
        StructureStart city = building2(world3, feet, BuiltinStructures.ANCIENT_CITY);
        if (city != null && met.met2(Lines.MINE_CITY) == 0 && this.inside(city, who)) {
            return first(Lines.MINE_CITY);
        }

        if (city == null && this.darkness && met.met2(Lines.MINE_DARKNESS) == 0) {
            return first(Lines.MINE_DARKNESS);
        }

        StructureStart STRONG = building2(world3, feet, BuiltinStructures.STRONGHOLD);
        if (STRONG != null && met.met2(Lines.MINE_STRONG) == 0 && this.inside(STRONG, who)) {
            return first(Lines.MINE_STRONG);
        }

        StructureStart hall = building2(world3, feet, BuiltinStructures.TRIAL_CHAMBERS);
        if (hall != null && met.met2(Lines.MINE_HALL) == 0 && this.inside(hall, who)) {
            return first(Lines.MINE_HALL);
        }

        StructureStart mine = building2(world3, feet, StructureTags.MINESHAFT);
        if (mine != null && met.met2(Lines.MINE_ABANDONED) == 0 && !this.goals(world3, who, Lines.MINE_ABANDONED).isEmpty()) {
            return first(Lines.MINE_ABANDONED);
        }

        if (met.met2(Lines.MINE_DUNGEON) == 0 && this.dungeonClean(world3, who) != null) {
            return first(Lines.MINE_DUNGEON);
        }

        if (!this.geodeSaw
            && met.met2(Lines.MINE_GEODE) == 0
            && inGeode(world3, who)
            && saw2(world3, who, inPlace(this.overview.crystal2(), this.overview.amethyst()), 4).size() >= 4) {
            return new Underground.Meeting(Underground.Manner.FIRST, Lines.MINE_GEODE, "общее", null, Set.of("первый взгляд"), Set.of("первый взгляд"));
        }

        if (met.met2(Lines.MINE_BONES) == 0 && saw2(world3, who, this.overview.bones(), 2).size() >= 2) {
            return first(Lines.MINE_BONES);
        }

        if (met.met2(Lines.MINE_CANYON) == 0 && canyon(world3, who) != null) {
            return first(Lines.MINE_CANYON);
        }

        if (met.met2(Lines.MINE_HUGE) == 0 && city == null && !this.darkness && STRONG == null && hall == null && huge(world3, who)) {
            return first(Lines.MINE_HUGE);
        }

        Entity minecart = this.minecart(world3, who);
        if (minecart == null) {
            return null;
        }

        StructureStart her = building2(world3, minecart.blockPosition(), StructureTags.MINESHAFT);
        boolean again = her != null && this.said.contains("m:" + key(her));
        return new Underground.Meeting(Underground.Manner.STANDS, Lines.MINE_MINECART, "общее", minecart, again ? Set.of("снова") : Set.of(), Set.of());
    }

    private static Underground.Meeting first(ResourceLocation kind) {
        return new Underground.Meeting(Underground.Manner.FIRST, kind, "общее", null);
    }

    private static List<BlockPos> inPlace(List<BlockPos> a, List<BlockPos> b) {
        List<BlockPos> all = new ArrayList<>(a);
        all.addAll(b);
        return all;
    }

    void began(BoryaEntity who, Underground.Meeting in) {
        if (Lines.MINE_MINECART.equals(in.kind()) && in.mob() != null && who.level() instanceof ServerLevel world3) {
            this.said.add("c:" + in.mob().getUUID());
            StructureStart her = building2(world3, in.mob().blockPosition(), StructureTags.MINESHAFT);
            if (her != null) {
                this.said.add("m:" + key(her));
            }
        }
    }

    boolean counted(BoryaEntity who, ResourceLocation kind) {
        if (Lines.MINE_GEODE.equals(kind)) {
            this.geodeSaw = true;
            return true;
        }

        if (Lines.MINE_CITY.equals(kind)) {
            who.met().met(Lines.MINE_DARKNESS);
        }

        return false;
    }

    List<Vec3> goals(ServerLevel world3, BoryaEntity who, ResourceLocation kind) {
        List<BlockPos> what;
        if (Lines.MINE_ABANDONED.equals(kind)) {
            List<BlockPos> r2 = saw2(world3, who, this.overview.rails(), 2);
            List<BlockPos> p = saw2(world3, who, this.overview.props(), 2);
            List<BlockPos> in = saw2(world3, who, this.overview.spider(), 2);
            what = new ArrayList<>();

            for (int i = 0; i < 2; i++) {
                for (List<BlockPos> from : List.of(r2, p, in)) {
                    if (i < from.size()) {
                        what.add(from.get(i));
                    }
                }
            }
        } else if (Lines.MINE_GEODE.equals(kind)) {
            what = saw2(world3, who, inPlace(this.overview.crystal2(), this.overview.amethyst()), 4);
        } else if (Lines.MINE_BONES.equals(kind)) {
            what = saw2(world3, who, this.overview.bones(), 4);
        } else if (Lines.MINE_DUNGEON.equals(kind)) {
            what = saw2(world3, who, this.overview.moss(), 4);
        } else if (Lines.MINE_HALL.equals(kind)) {
            what = saw2(world3, who, inPlace(this.overview.hall(), this.overview.trial()), 4);
        } else {
            if (!Lines.MINE_CITY.equals(kind) && !Lines.MINE_DARKNESS.equals(kind)) {
                if (Lines.MINE_CANYON.equals(kind)) {
                    BlockPos bottom = canyon(world3, who);
                    return bottom == null ? List.of() : List.of(Vec3.atCenterOf(bottom));
                }

                return List.of();
            }

            what = saw2(world3, who, inPlace(this.overview.rockShort(), this.overview.screamer()), 4);
        }

        List<Vec3> point2 = new ArrayList<>();

        for (BlockPos r2 : what) {
            point2.add(Vec3.atCenterOf(r2));
        }

        return List.copyOf(point2);
    }

    List<Vec3> rails(ServerLevel world3, BoryaEntity who) {
        List<Vec3> point2 = new ArrayList<>();

        for (BlockPos r2 : saw2(world3, who, this.overview.rails(), 3)) {
            point2.add(Vec3.atBottomCenterOf(r2).add(0.0, 0.1, 0.0));
        }

        return point2;
    }

    private Entity minecart(ServerLevel world3, BoryaEntity who) {
        Entity nearest2 = null;
        double nearest = Double.MAX_VALUE;

        for (AbstractMinecartContainer tr : world3.getEntitiesOfClass(
            AbstractMinecartContainer.class, who.getBoundingBox().inflate(12.0), trX -> trX.isAlive() && trX.getType() == EntityType.CHEST_MINECART
        )) {
            double far = tr.distanceToSqr(who);
            if (!(far >= nearest)
                && !(far > 144.0)
                && tr.getLootTable() != null
                && !TOUCHES_IT.contains(tr.getUUID())
                && !this.said.contains("c:" + tr.getUUID())
                && Underground.sawHis(world3, who, tr)) {
                nearest = far;
                nearest2 = tr;
            }
        }

        return nearest2;
    }

    private BlockPos dungeonClean(ServerLevel world3, BoryaEntity who) {
        for (long toward : this.dungeon) {
            BlockPos where = BlockPos.of(toward);
            if (!(where.distSqr(who.blockPosition()) > 100.0)
                && !world3.getBlockState(where).is(Blocks.SPAWNER)
                && saw22(world3, who, who.getEyePosition(), where)
                && world3.getEntitiesOfClass(Mob.class, new AABB(where).inflate(10.0), m -> m.isAlive() && m instanceof Enemy).isEmpty()) {
                return where;
            }
        }

        return null;
    }

    static BlockPos canyon(ServerLevel world3, BoryaEntity who) {
        return who.onGround() ? canyon(world3, who.blockPosition()) : null;
    }

    public static BlockPos canyon(ServerLevel world3, BlockPos feet) {
        BlockPos nearestBottom = cliff(world3, feet);
        if (nearestBottom == null) {
            return null;
        }

        double sx = 0.0;
        double sz = 0.0;
        double sxx = 0.0;
        double szz = 0.0;
        double sxz = 0.0;
        int n = 0;

        for (int dx = -12; dx <= 12; dx++) {
            for (int dz = -12; dz <= 12; dz++) {
                if (dx * dx + dz * dz <= 144 && bottom(world3, feet.getX() + dx, feet.getY(), feet.getZ() + dz) != null) {
                    n++;
                    sx += dx;
                    sz += dz;
                    sxx += dx * dx;
                    szz += dz * dz;
                    sxz += dx * dz;
                }
            }
        }

        if (n < 12) {
            return null;
        }

        double mx = sx / n;
        double mz = sz / n;
        double a = sxx / n - mx * mx;
        double c = szz / n - mz * mz;
        double b = sxz / n - mx * mz;
        double TRACK = a + c;
        double root = Math.sqrt(Math.max(0.0, (a - c) * (a - c) / 4.0 + b * b));
        double l1 = TRACK / 2.0 + root;
        double l2 = TRACK / 2.0 - root;
        return !(l2 > 9.0) && !(l1 < 4.0 * Math.max(l2, 0.25)) ? nearestBottom : null;
    }

    public static BlockPos cliff(ServerLevel world3, BlockPos feet) {
        for (int dx = -2; dx <= 2; dx++) {
            for (int dz = -2; dz <= 2; dz++) {
                BlockPos bottom = bottom(world3, feet.getX() + dx, feet.getY(), feet.getZ() + dz);
                if (bottom != null) {
                    return bottom;
                }
            }
        }

        return null;
    }

    static BlockPos bottom(ServerLevel world3, int x, int y, int z) {
        MutableBlockPos toward = new MutableBlockPos(x, y - 1, z);
        int empty = 0;

        while (empty < 64 && toward.getY() > world3.getMinBuildHeight()) {
            BlockState s = world3.getBlockState(toward);
            if (!s.getCollisionShape(world3, toward).isEmpty() || !s.getFluidState().isEmpty()) {
                break;
            }

            empty++;
            toward.move(0, -1, 0);
        }

        return empty >= 12 ? toward.immutable() : null;
    }

    private static BlockPos lavaDown(ServerLevel world3, BoryaEntity who) {
        return lavaDown(world3, who.blockPosition(), who.getEyePosition(), who);
    }

    private static BlockPos lavaDown(ServerLevel world3, BlockPos feet, Vec3 eye2, Entity who2) {
        for (int dx = -6; dx <= 6; dx++) {
            for (int dz = -6; dz <= 6; dz++) {
                BlockPos bottom = bottom(world3, feet.getX() + dx, feet.getY(), feet.getZ() + dz);
                if (bottom != null && world3.getFluidState(bottom).is(FluidTags.LAVA)) {
                    Vec3 top = Vec3.atCenterOf(bottom).add(0.0, 0.6, 0.0);
                    if (world3.clip(new ClipContext(eye2, top, Block.COLLIDER, Fluid.NONE, who2)).getType() == Type.MISS) {
                        return bottom;
                    }
                }
            }
        }

        return null;
    }

    static boolean huge(ServerLevel world3, BoryaEntity who) {
        return huge(world3, who.getEyePosition(), who);
    }

    public static boolean huge(ServerLevel world3, Vec3 eye2, Entity who) {
        if (ray(world3, who, eye2, new Vec3(0.0, 1.0, 0.0), 40.0) < 10.0) {
            return false;
        }

        BlockPos ts = BlockPos.containing(eye2);
        MutableBlockPos toward = new MutableBlockPos();
        int all2 = 0;
        int air = 0;
        int r = 12;

        for (int dx = -r; dx <= r; dx += 2) {
            for (int dy = -r; dy <= r; dy += 2) {
                for (int dz = -r; dz <= r; dz += 2) {
                    if (dx * dx + dy * dy + dz * dz <= r * r) {
                        all2++;
                        toward.set(ts.getX() + dx, ts.getY() + dy, ts.getZ() + dz);
                        if (world3.getBlockState(toward).isAir()) {
                            air++;
                        }
                    }
                }
            }
        }

        return air >= all2 * 0.45;
    }

    private static double ray(ServerLevel world3, Entity who, Vec3 offFrom, Vec3 whereTo, double far) {
        BlockHitResult hit = world3.clip(
            new ClipContext(
                offFrom, offFrom.add(whereTo.scale(far)), Block.COLLIDER, Fluid.NONE, who == null ? CollisionContext.empty() : CollisionContext.of(who)
            )
        );
        return hit.getType() == Type.MISS ? far : hit.getLocation().distanceTo(offFrom);
    }

    private void sayWhatSaw(ServerLevel world3, BoryaEntity who, long now2) {
        for (BlockPos where : saw2(world3, who, this.overview.spawner(), 3)) {
            String whose = whoseSpawner(world3, where);
            this.spawner.putIfAbsent(where.asLong(), whose == null ? "" : whose);
            if (dungeon2(whose)
                && building2(world3, where, StructureTags.MINESHAFT) == null
                && building2(world3, where, BuiltinStructures.STRONGHOLD) == null
                && building2(world3, where, BuiltinStructures.TRIAL_CHAMBERS) == null) {
                this.dungeon.add(where.asLong());
            }

            if (this.said.add("s:" + where.asLong()) && this.aboutItSpawner(who, where, whose)) {
                return;
            }
        }

        StructureStart mine = building2(world3, who.blockPosition(), StructureTags.MINESHAFT);
        if (mine != null && who.met().met2(Lines.MINE_ABANDONED) > 0 && !this.said.contains("r:" + key(mine))) {
            List<Vec3> line = this.lineRails(world3, who);
            if (line.size() >= 4) {
                this.line = line;
                this.alongLine = 0.0;
                who.lookForNowSay(line.get(0), this);
                if (Remark.say2(who, Lines.MINE_RAILS, this)) {
                    this.said.add("r:" + key(mine));
                    McFriend.LOGGER
                        .info("Боря: рельсы — гляжу вдоль, {} точек, от {}", line.size(), BlockPos.containing((Position)line.get(0)).toShortString());
                    return;
                }

                this.line = null;
            }
        }

        StructureStart STRONG = building2(world3, who.blockPosition(), BuiltinStructures.STRONGHOLD);
        if (STRONG != null) {
            StructurePiece piece3 = piece3(STRONG, who.blockPosition());
            if (piece3 != null && piece3.getType() == StructurePieceType.STRONGHOLD_LIBRARY) {
                String key = "l:" + piece3.getBoundingBox().getCenter().asLong();
                List<BlockPos> shelf = saw2(world3, who, this.overview.shelf(), 5);
                if (shelf.size() >= 5 && !this.said.contains(key)) {
                    who.lookForNowSay(Vec3.atCenterOf((Vec3i)shelf.get(0)), this);
                    if (Remark.say2(who, Lines.MINE_LIBRARY, this)) {
                        this.said.add(key);
                        return;
                    }
                }
            }
        }

        List<BlockPos> frameBox = saw2(world3, who, this.overview.frameBox(), 12);
        if (frameBox.size() >= 2) {
            BlockPos first = frameBox.get(0);
            StructureStart her = building2(world3, first, BuiltinStructures.STRONGHOLD);
            String key = "f:" + (her != null ? key(her) : first.asLong());
            if (!this.said.contains(key)) {
                who.lookForNowSay(middle(frameBox), this);
                if (Remark.say2(who, Lines.MINE_FRAME_BOX, this)) {
                    this.said.add(key);
                    return;
                }
            }
        }

        if (who.met().met2(Lines.MINE_SCREAMER) == 0) {
            List<BlockPos> SCREAMER = saw2(world3, who, this.overview.screamer(), 1);
            if (!SCREAMER.isEmpty()) {
                who.lookForNowSay(Vec3.atCenterOf((Vec3i)SCREAMER.get(0)), this);
                if (Remark.say2(who, Lines.MINE_SCREAMER, this)) {
                    who.met().met(Lines.MINE_SCREAMER);
                    return;
                }
            }
        }

        for (BlockPos stone2 : saw2(world3, who, this.overview.obsidian(), 3)) {
            StructureStart portal = building2(world3, stone2, StructureTags.RUINED_PORTAL);
            if (portal != null && !this.said.contains("p:" + key(portal))) {
                who.lookForNowSay(Vec3.atCenterOf(stone2), this);
                if (Remark.say2(who, Lines.MINE_RUINED_PORTAL, this)) {
                    this.said.add("p:" + key(portal));
                    return;
                }
            }
        }

        Player youLava = Underground.you(who);
        if (now2 - this.lavaIn >= 3600L && youLava != null && youLava.distanceTo(who) <= 8.0 && youLava.onGround() && cliff(world3, youLava.blockPosition()) != null) {
            BlockPos lava = lavaDown(world3, youLava.blockPosition(), youLava.getEyePosition(), youLava);
            if (lava == null) {
                lava = lavaDown(world3, who.blockPosition(), who.getEyePosition(), who);
            }

            if (lava != null) {
                who.lookForNowSay(Vec3.atCenterOf(lava), this);
                if (Remark.say2(who, Lines.MINE_CANYON_LAVA, this)) {
                    this.lavaIn = now2;
                }
            }
        }
    }

    private static Vec3 middle(List<BlockPos> what) {
        double x = 0.0;
        double y = 0.0;
        double z = 0.0;

        for (BlockPos r2 : what) {
            x += r2.getX() + 0.5;
            y += r2.getY() + 0.5;
            z += r2.getZ() + 0.5;
        }

        return new Vec3(x / what.size(), y / what.size(), z / what.size());
    }

    public static String whoseSpawner(Level world3, BlockPos where) {
        return world3.getBlockEntity(where) instanceof SpawnerBlockEntity with ? whose(with) : null;
    }

    static String whose(SpawnerBlockEntity with) {
        CompoundTag tr = with.getSpawner().save(new CompoundTag());
        String id = tr.getCompound("SpawnData").getCompound("entity").getString("id");
        return id.isEmpty() ? null : id;
    }

    static boolean dungeon2(String whose) {
        return "minecraft:zombie".equals(whose) || "minecraft:skeleton".equals(whose) || "minecraft:spider".equals(whose);
    }

    private boolean aboutItSpawner(BoryaEntity who, BlockPos where, String whose) {
        String var10000;
        if (whose == null) {
            var10000 = null;
        } else {
            switch (whose) {
                case "minecraft:zombie":
                    var10000 = "зомби";
                    break;
                case "minecraft:skeleton":
                    var10000 = "скелет";
                    break;
                case "minecraft:spider":
                    var10000 = "паук";
                    break;
                default:
                    var10000 = null;
            }
        }

        String mark = var10000;
        who.lookForNowSay(Vec3.atCenterOf(where), this);
        boolean willSay = "minecraft:cave_spider".equals(whose)
            ? Remark.say2(who, Lines.MINE_SPAWNER_SPIDER, this)
            : mark != null && Remark.say2(who, Lines.MINE_SPAWNER, this, Set.of(mark), Set.of(mark));
        McFriend.LOGGER.info("Боря: спавнер {} ({}) — {}", new Object[]{where.toShortString(), whose, willSay ? "сказал" : "фраз нет, молчу"});
        return willSay;
    }

    private void torch(ServerLevel world3, BoryaEntity who) {
        if (who.met().met2(Lines.MINE_TORCH) <= 0 && Underground.you(who) != null) {
            BlockPos climb = this.climb(world3, who);
            if (climb != null) {
                who.lookForNowSay(Vec3.atCenterOf(climb), this);
                if (Remark.say2(who, Lines.MINE_TORCH, this)) {
                    who.met().met(Lines.MINE_TORCH);
                    McFriend.LOGGER.info("Боря: из спавнера {} лезут — про факел", climb.toShortString());
                }
            }
        }
    }

    private BlockPos climb(ServerLevel world3, BoryaEntity who) {
        for (Entry<Long, String> e : this.spawner.entrySet()) {
            BlockPos where = BlockPos.of(e.getKey());
            if (!(where.distSqr(who.blockPosition()) > 256.0)
                && world3.getBlockState(where).is(Blocks.SPAWNER)
                && !world3.getEntitiesOfClass(Mob.class, new AABB(where).inflate(4.0), m -> m.isAlive() && m instanceof Enemy && m.tickCount < 60).isEmpty()) {
                return where;
            }
        }

        return null;
    }

    private List<Vec3> lineRails(ServerLevel world3, BoryaEntity who) {
        List<BlockPos> saw22 = saw2(world3, who, this.overview.rails(), 1);
        if (saw22.isEmpty()) {
            return List.of();
        }

        List<BlockPos> path = new ArrayList<>();
        Set<BlockPos> was = new HashSet<>();
        BlockPos now2 = saw22.get(0);
        Vec3 eye2 = who.getEyePosition();

        while (now2 != null && path.size() < 16) {
            path.add(now2);
            was.add(now2);
            BlockPos far2 = null;
            double farOffFrom = -1.0;

            for (Direction d : net.minecraft.core.Direction.Plane.HORIZONTAL) {
                for (int dy = -1; dy <= 1; dy++) {
                    BlockPos r2 = now2.relative(d).above(dy);
                    if (!was.contains(r2) && world3.getBlockState(r2).is(BlockTags.RAILS) && saw22(world3, who, eye2, r2)) {
                        double offFrom = Vec3.atCenterOf(r2).distanceToSqr(eye2);
                        if (offFrom > farOffFrom) {
                            farOffFrom = offFrom;
                            far2 = r2;
                        }
                    }
                }
            }

            now2 = far2;
        }

        List<Vec3> point2 = new ArrayList<>();

        for (BlockPos r2 : path) {
            point2.add(Vec3.atBottomCenterOf(r2).add(0.0, 0.1, 0.0));
        }

        return point2;
    }

    private void leadAlongRails(BoryaEntity who) {
        if (this.line != null) {
            if (!who.bubble().my(this) && who.bubble().whose() != this) {
                this.line = null;
            } else if (who.bubble().whose() == this) {
                this.alongLine += 0.125;
                int n = this.line.size();
                double circle = (n - 1) * 2.0;
                double tr = this.alongLine % circle;
                double where = tr <= n - 1 ? tr : circle - tr;
                int i = (int)Math.floor(where);
                Vec3 a = this.line.get(Math.min(i, n - 1));
                Vec3 b = this.line.get(Math.min(i + 1, n - 1));
                who.lookFar(a.lerp(b, where - i), this);
            }
        }
    }

    private void spider(BoryaEntity who, long now2) {
        if (now2 - this.spiderIn >= 2400L && Underground.you(who) != null) {
            BlockPos feet = who.blockPosition();
            if (who.level().getBlockState(feet).is(Blocks.COBWEB) || who.level().getBlockState(feet.above()).is(Blocks.COBWEB)) {
                if (Remark.say2(who, Lines.MINE_SPIDER, this)) {
                    this.spiderIn = now2;
                    McFriend.LOGGER.info("Боря: застрял в паутине");
                }
            }
        }
    }

    private void trialAndStores(ServerLevel world3, BoryaEntity who) {
        if (Underground.you(who) != null) {
            for (BlockPos where : this.overview.trial()) {
                BlockState s = world3.getBlockState(where);
                if (s.is(Blocks.TRIAL_SPAWNER)) {
                    TrialSpawnerState became = (TrialSpawnerState)s.getValue(TrialSpawnerBlock.STATE);
                    TrialSpawnerState was = this.trial.put(where.asLong(), became);
                    if (was != became && became == TrialSpawnerState.ACTIVE) {
                        who.lookForNowSay(Vec3.atCenterOf(where), this);
                        Remark.say2(who, Lines.MINE_TRIAL, this);
                        McFriend.LOGGER.info("Боря: испытательный спавнер {} ожил", where.toShortString());
                        return;
                    }
                }
            }

            for (BlockPos where : this.overview.storage()) {
                BlockState s = world3.getBlockState(where);
                if (s.is(Blocks.VAULT)) {
                    VaultState became = (VaultState)s.getValue(VaultBlock.STATE);
                    VaultState was = this.storage.put(where.asLong(), became);
                    if (was != null && was != became && became == VaultState.UNLOCKING) {
                        who.lookForNowSay(Vec3.atCenterOf(where), this);
                        Remark.say2(who, Lines.MINE_STORAGE, this);
                        McFriend.LOGGER.info("Боря: хранилище {} открылось ключом", where.toShortString());
                        return;
                    }
                }
            }
        }
    }

    public boolean ring(BoryaEntity who) {
        if (this.geodeSaw && who.met().met2(Lines.MINE_GEODE) <= 0 && who.onGround()) {
            BlockState under = who.level().getBlockState(who.blockPosition().below());
            return under.is(Blocks.AMETHYST_BLOCK) || under.is(Blocks.BUDDING_AMETHYST);
        } else {
            return false;
        }
    }

    public boolean play(BoryaEntity who) {
        return who.met().met2(Lines.MINE_GEODE) > 0
            && this.youByGeode(who)
            && !this.overview.crystal2().isEmpty()
            && who.level() instanceof ServerLevel world3
            && !saw2(world3, who, this.overview.crystal2(), 1).isEmpty();
    }

    public boolean youByGeode(BoryaEntity who) {
        Player you = Underground.you(who);
        if (you == null) {
            return false;
        }

        for (List<BlockPos> what : List.of(this.overview.crystal2(), this.overview.amethyst())) {
            for (BlockPos toward : what) {
                if (Vec3.atCenterOf(toward).distanceTo(you.position()) <= 6.0) {
                    return true;
                }
            }
        }

        return false;
    }

    static boolean inGeode(ServerLevel world3, BoryaEntity who) {
        BlockPos feet = who.blockPosition();
        if (!blockGeode(world3.getBlockState(feet.below())) && !blockGeode(world3.getBlockState(feet))) {
            BlockPos head = feet.above();
            int walls = 0;

            for (Direction d : Direction.values()) {
                for (int i = 1; i <= 5; i++) {
                    BlockState s = world3.getBlockState(head.relative(d, i));
                    if (!s.isAir()) {
                        if (blockGeode(s)) {
                            walls++;
                        }
                        break;
                    }
                }
            }

            return walls >= 4;
        } else {
            return true;
        }
    }

    static boolean blockGeode(BlockState s) {
        return s.is(Blocks.AMETHYST_BLOCK) || s.is(Blocks.BUDDING_AMETHYST) || s.is(Blocks.CALCITE) || s.is(Blocks.SMOOTH_BASALT) || crystal(s);
    }

    public List<BlockPos> crystal2(BoryaEntity who) {
        return who.level() instanceof ServerLevel world3 ? saw2(world3, who, this.overview.crystal2(), 6) : List.of();
    }

    public List<BlockPos> amethyst() {
        return this.overview.amethyst();
    }

    public static boolean noticed(BoryaEntity who, Mob m, Object whose) {
        ResourceLocation kind = m instanceof Slime && !(m instanceof MagmaCube)
            ? Lines.MINE_SLIME
            : (m.getType() == EntityType.BREEZE ? Lines.MINE_BREEZE : (m.getType() == EntityType.WARDEN ? Lines.MINE_WARDEN : null));
        if (kind == null) {
            return false;
        }

        long now2 = who.level().getGameTime();
        if (Lines.MINE_WARDEN.equals(kind)) {
            if (now2 - who.building22().wardenIn >= 200L && Remark.say2(who, kind, whose)) {
                who.building22().wardenIn = now2;
                McFriend.LOGGER.info("Боря: Варден — «уходим»");
            }

            who.underGround().willSayAboutIt(m);
            return true;
        } else if (who.met().met2(kind) > 0) {
            return false;
        } else if (Remark.say2(who, kind, null)) {
            who.met().met(kind);
            who.underGround().willSayAboutIt(m);
            McFriend.LOGGER.info("Боря: {} впервые", kind.getPath());
            return true;
        } else {
            return false;
        }
    }

    void spawnerBroke(BoryaEntity who, BlockPos where, String whose) {
        this.spawner.remove(where.asLong());
        if (who.level() instanceof ServerLevel world3
            && dungeon2(whose)
            && building2(world3, where, StructureTags.MINESHAFT) == null
            && building2(world3, where, BuiltinStructures.STRONGHOLD) == null) {
            this.dungeon.add(where.asLong());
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
        if (Underground.you(who) != null) {
            who.lookForNowSay(Vec3.atCenterOf(where), this);
            boolean home = who.home().home() != null;
            boolean willSay = edge
                ? Remark.say2(who, Lines.MINE_PORTAL_EDGE, this, home ? Set.of("дом") : Set.of())
                : Remark.say2(who, Lines.MINE_PORTAL_HELL, this);
            McFriend.LOGGER
                .info("Боря: портал {} открылся у {} — {}", new Object[]{edge ? "в Край" : "в ад", where.toShortString(), willSay ? "сказал" : "не сказал"});
        }
    }

    public static void underKey() {
        Platform.get().events().blockBroken((world3, you, where, what, block) -> {
            if (world3 instanceof ServerLevel server && !you.isSpectator()) {
                if (what.is(Blocks.SPAWNER)) {
                    String whose = block instanceof SpawnerBlockEntity with ? whose(with) : null;

                    for (BoryaEntity borya : server.getEntitiesOfClass(BoryaEntity.class, new AABB(where).inflate(24.0))) {
                        borya.building22().spawnerBroke(borya, where, whose);
                    }
                }

                if (what.getBlock() instanceof InfestedBlock && building2(server, where, BuiltinStructures.STRONGHOLD) != null) {
                    for (BoryaEntity borya : server.getEntitiesOfClass(BoryaEntity.class, new AABB(where).inflate(16.0))) {
                        borya.building22().silverfish(borya);
                    }
                }
            }
        });
        Platform.get().events().useBlock((you, world3, hand, hit) -> {
            if (!world3.isClientSide && world3 instanceof ServerLevel server && !you.isSpectator()) {
                ItemStack inHand = you.getItemInHand(hand);
                BlockPos where = hit.getBlockPos();
                BlockState s = world3.getBlockState(where);
                if (s.is(Blocks.END_PORTAL_FRAME) && inHand.is(Items.ENDER_EYE) && !(Boolean)s.getValue(EndPortalFrameBlock.HAS_EYE)) {
                    WAIT.add(new Buildings.WeWait(server, where, true, server.getGameTime() + 5L));
                } else if (inHand.is(Items.FLINT_AND_STEEL) || inHand.is(Items.FIRE_CHARGE)) {
                    WAIT.add(new Buildings.WeWait(server, where.relative(hit.getDirection()), false, server.getGameTime() + 5L));
                }

                return InteractionResult.PASS;
            } else {
                return InteractionResult.PASS;
            }
        });
        Platform.get().events().useEntity((you, world3, hand, who2, hit) -> {
            if (!world3.isClientSide && who2.getType() == EntityType.CHEST_MINECART) {
                TOUCHES_IT.add(who2.getUUID());
            }

            return InteractionResult.PASS;
        });
        Platform.get().events().attackEntity((you, world3, hand, who2, hit) -> {
            if (!world3.isClientSide && who2.getType() == EntityType.CHEST_MINECART) {
                TOUCHES_IT.add(who2.getUUID());
            }

            return InteractionResult.PASS;
        });
        Platform.get().events().serverTickEnd(server -> {
            if (!WAIT.isEmpty()) {
                for (Buildings.WeWait emph : List.copyOf(WAIT)) {
                    BlockPos portal = foundPortal(emph.world3(), emph.where(), emph.edge());
                    if (portal != null) {
                        WAIT.remove(emph);

                        for (BoryaEntity borya : emph.world3().getEntitiesOfClass(BoryaEntity.class, new AABB(portal).inflate(32.0))) {
                            borya.building22().portal(borya, emph.edge(), portal);
                        }
                    } else if (emph.world3().getGameTime() > emph.to()) {
                        WAIT.remove(emph);
                    }
                }
            }
        });
    }

    private static BlockPos foundPortal(ServerLevel world3, BlockPos where, boolean edge) {
        int r = edge ? 3 : 2;

        for (BlockPos r2 : BlockPos.betweenClosed(where.offset(-r, -r, -r), where.offset(r, r, r))) {
            BlockState s = world3.getBlockState(r2);
            if (edge ? s.is(Blocks.END_PORTAL) : s.is(Blocks.NETHER_PORTAL)) {
                return r2.immutable();
            }
        }

        return null;
    }

    public static boolean bySpawner(BoryaEntity who, BlockPos place3) {
        for (long toward : who.building22().spawner.keySet()) {
            BlockPos where = BlockPos.of(toward);
            if (Vec3.atCenterOf(where).distanceTo(Vec3.atBottomCenterOf(place3)) < 5.0 && who.level().getBlockState(where).is(Blocks.SPAWNER)) {
                return true;
            }
        }

        return false;
    }

    public void save(CompoundTag tag) {
        CompoundTag my2 = new CompoundTag();
        ListTag said = new ListTag();

        for (String with : this.said) {
            said.add(StringTag.valueOf(with));
        }

        my2.put("сказано", said);
        ListTag spawner = new ListTag();

        for (Entry<Long, String> e : this.spawner.entrySet()) {
            CompoundTag with = new CompoundTag();
            with.putLong("где", e.getKey());
            with.putString("чей", e.getValue());
            spawner.add(with);
        }

        my2.put("спавнеры", spawner);
        my2.putLongArray("темницы", this.dungeon.stream().mapToLong(Long::longValue).toArray());
        my2.putBoolean("жеодуВидел", this.geodeSaw);
        tag.put("mcfriend_постройки", my2);
    }

    public void load(CompoundTag tag) {
        if (tag.contains("mcfriend_постройки")) {
            CompoundTag my2 = tag.getCompound("mcfriend_постройки");
            this.said.clear();

            for (Tag with : my2.getList("сказано", 8)) {
                this.said.add(with.getAsString());
            }

            this.spawner.clear();

            for (Tag tr : my2.getList("спавнеры", 10)) {
                CompoundTag with = (CompoundTag)tr;
                this.spawner.put(with.getLong("где"), with.getString("чей"));
            }

            this.dungeon.clear();

            for (long toward : my2.getLongArray("темницы")) {
                this.dungeon.add(toward);
            }

            this.geodeSaw = my2.getBoolean("жеодуВидел");
        }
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
        Buildings.Overview o = this.overview;
        return "спавнеров "
            + o.spawner().size()
            + ", рельсов "
            + o.rails().size()
            + ", подпорок "
            + o.props().size()
            + ", паутины "
            + o.spider().size()
            + ", полок "
            + o.shelf().size()
            + ", рамок "
            + o.frameBox().size()
            + ", крикунов "
            + o.screamer().size()
            + ", кристаллов "
            + o.crystal2().size()
            + ", аметиста "
            + o.amethyst().size()
            + ", костей "
            + o.bones().size()
            + ", обсидиана "
            + o.obsidian().size()
            + ", скалка "
            + o.rockShort().size()
            + (this.darkness ? ", тьма" : "");
    }

    private record WeWait(ServerLevel world3, BlockPos where, boolean edge, long to) {
    }

    record Overview(
        List<BlockPos> spawner,
        List<BlockPos> rails,
        List<BlockPos> props,
        List<BlockPos> spider,
        List<BlockPos> shelf,
        List<BlockPos> frameBox,
        List<BlockPos> screamer,
        List<BlockPos> trial,
        List<BlockPos> storage,
        List<BlockPos> crystal2,
        List<BlockPos> amethyst,
        List<BlockPos> bones,
        List<BlockPos> obsidian,
        List<BlockPos> rockShort,
        List<BlockPos> moss,
        List<BlockPos> hall
    ) {
        static final Buildings.Overview EMPTY = new Buildings.Overview(
            List.of(),
            List.of(),
            List.of(),
            List.of(),
            List.of(),
            List.of(),
            List.of(),
            List.of(),
            List.of(),
            List.of(),
            List.of(),
            List.of(),
            List.of(),
            List.of(),
            List.of(),
            List.of()
        );
    }
}
