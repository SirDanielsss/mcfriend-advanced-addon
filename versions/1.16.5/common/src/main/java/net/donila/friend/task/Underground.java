/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.task;
import net.donila.friend.shim.Vecs;
import net.donila.friend.shim.ItemOwner;
import net.donila.friend.platform.Platform;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.donila.friend.McFriend;
import net.donila.friend.diary.Where;
import net.donila.friend.drop.Drops;
import net.donila.friend.drop.Toss;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.skills.OpenSkills;
import net.donila.friend.talk.Lines;
import net.donila.friend.talk.Remark;
import net.donila.friend.task.Enemies;
import net.donila.friend.task.Fight;
import net.donila.friend.task.Follow;
import net.donila.friend.task.NothingToDo;
import net.donila.friend.task.Pickup;
import net.donila.friend.task.Task;
import net.donila.friend.task.Blocks;
import net.donila.friend.task.BlockStock;
import net.donila.friend.task.Pickaxe;
import net.donila.friend.task.PicksUpOre;
import net.donila.friend.task.LooksOver;
import net.donila.friend.task.Cramped;
import net.donila.friend.task.Confidence;
import net.minecraft.block.BlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.mob.Monster;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.fluid.FluidState;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemConvertible;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtList;
import net.minecraft.predicate.entity.EntityPredicates;
import net.minecraft.util.registry.Registry;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.tag.BlockTags;
import net.minecraft.tag.FluidTags;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Identifier;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.Vec3i;
import net.minecraft.world.BlockView;
import net.minecraft.world.LightType;
import net.minecraft.world.RaycastContext;
import net.minecraft.world.World;
import net.minecraft.world.biome.BiomeKeys;

public final class Underground {
    public static volatile boolean hintNow;
    static final double FAR = 16.0;
    static final double YOU_FAR = 16.0;
    static final long KIND_TIME_N_IN = 2400L;
    static final long COAL_TIME_N_IN = 3600L;
    static final long MANY_TIME_N_IN = 2400L;
    static final double ORE_VEIN = 3.0;
    static final int FULL = 3;
    static final int LOOK_EVERY = 40;
    static final int DARK = 3;
    private final Map<Ore, Long> namedIn = new EnumMap<Ore, Long>(Ore.class);
    private final Set<Ore> named3 = EnumSet.noneOf(Ore.class);
    private final Set<BlockPos> named2 = new HashSet<BlockPos>();
    private final Set<BlockPos> youBreaks2 = new HashSet<BlockPos>();
    static final int ORE_VEIN_FAR = 8;
    static final int ORE_VEIN_BLOCK = 64;
    static final long LAVA_TIME_N_IN = 1200L;
    private long lavaIn = -1200L;
    private long manyIn = -2400L;
    private Display wait2;
    public static volatile boolean lastLavaUnder;
    static final double DROPPED_ITEM = 10.0;
    static final long REMEMBERS_DIGGING_OUT = 6000L;
    static final long UP = 40L;
    private final List<DugOut> diggingOut = new ArrayList<DugOut>();
    private ItemEntity droppedItem;
    private final Set<UUID> cannotReach = new HashSet<UUID>();
    private final Map<Item, Integer> your2 = new LinkedHashMap<Item, Integer>();
    private long youUpWith = -1L;
    static final double FROM_GIVE_SEARCH = 64.0;
    private final Map<UUID, Long> listen2 = new HashMap<UUID, Long>();
    static final long LISTEN_TIME_N_IN = 400L;
    private long listenIn = -400L;
    static final double BEHIND_WALL = 8.0;
    static final int MANY_ANGRY = 3;
    private MobEntity listen3;
    static final double NAMED = 0.6666666666666666;
    static final long DARK_TIME_N_IN = 1800L;
    static final double DARK_NEAREST = 16.0;
    static final long DARK_REMEMBERS = 6000L;
    private final Map<String, Long> darkKind = new HashMap<String, Long>();
    private final Map<UUID, Long> darkAboutIt = new HashMap<UUID, Long>();
    private Vec3d youWhere;
    private Vec3d youWent = Vec3d.ZERO;
    static final double GO = 0.4;
    static final double BEAST_FAR = 12.0;
    static final long CALM = 100L;
    private Meeting met;
    private final Map<Identifier, String> recall = new LinkedHashMap<Identifier, String>();
    private long angryWaitIn = -4611686018427387904L;
    static final long LANDMARK_TIME_N_IN = 2400L;
    static final long GRAVEL_TIME_N_IN = 1200L;
    static final int DRIPPED_FAR = 8;
    static final int LAVA_LISTEN = 8;
    private final Map<String, Long> landmarkIn = new HashMap<String, Long>();
    private final Set<BlockPos> drippedWhere = new HashSet<BlockPos>();
    static final double UP_WITH = 3.0;
    static final double DOWN_TO = -2.0;
    static final double UNDER_FEET = 4.0;

    public static Ore ore(BlockState state) {
        if (state.getBlock() == net.minecraft.block.Blocks.COAL_ORE) {
            return Ore.COAL;
        }
        if (state.getBlock() == net.minecraft.block.Blocks.IRON_ORE) {
            return Ore.IRON;
        }
        if (state.getBlock() == net.minecraft.block.Blocks.REDSTONE_ORE) {
            return Ore.RED;
        }
        if (state.getBlock() == net.minecraft.block.Blocks.LAPIS_ORE) {
            return Ore.LAPIS;
        }
        if (state.getBlock() == net.minecraft.block.Blocks.GOLD_ORE) {
            return Ore.GOLD;
        }
        if (state.getBlock() == net.minecraft.block.Blocks.EMERALD_ORE) {
            return Ore.EMERALD;
        }
        if (state.getBlock() == net.minecraft.block.Blocks.DIAMOND_ORE) {
            return Ore.DIAMOND;
        }
        return null;
    }

    public Display wait2() {
        return this.wait2;
    }

    public Display take2() {
        Display p = this.wait2;
        this.wait2 = null;
        return p;
    }

    public boolean showFit(BoryaEntity who, double offFromPlace2) {
        Display p = this.wait2;
        if (p == null) {
            return false;
        }
        boolean MANY = p.need().contains("много");
        if (!MANY && Underground.ore(who.getEntityWorld().getBlockState(p.where())) == null) {
            McFriend.LOGGER.info("Боря: под землёй — руды {} уже нет, молчу про неё", p.where().toShortString());
            this.wait2 = null;
            return false;
        }
        if (p.fromWhere() != null && who.getPos().distanceTo(p.fromWhere()) > offFromPlace2) {
            McFriend.LOGGER.info("Боря: под землёй — ушёл от места, где заметил руду {}, дальше {} бл, молчу про неё", p.where().toShortString(), ((int)offFromPlace2));
            this.wait2 = null;
            return false;
        }
        return true;
    }

    public Display takeNow(BoryaEntity who) {
        Display p = this.take2();
        if (p == null || p.need().contains("много")) {
            return p;
        }
        World world3 = who.getEntityWorld();
        BlockPos block = Underground.nearestInVein(world3, who, p.where());
        HashMap<String, String> word = new HashMap<String, String>(p.word());
        if (word.containsKey("где")) {
            word.put("где", Underground.where(who, block));
        }
        return new Display(block, Vec3d.ofCenter((Vec3i)block), p.kind(), p.need(), Map.copyOf(word), p.whenName(), p.gaze(), p.voice(), p.fromWhere());
    }

    static BlockPos nearestInVein(World world3, BoryaEntity who, BlockPos where) {
        Ore which = Underground.ore(world3.getBlockState(where));
        if (which == null) {
            return where;
        }
        Vec3d eye2 = new Vec3d(who.getX(), who.getEyeY(), who.getZ());
        BlockPos best = where;
        double nearest = Vec3d.ofCenter((Vec3i)where).squaredDistanceTo(eye2);
        int r = (int)Math.ceil(3.0);
        BlockPos.Mutable toward = new BlockPos.Mutable();
        for (int dx = -r; dx <= r; ++dx) {
            for (int dy = -r; dy <= r; ++dy) {
                for (int dz = -r; dz <= r; ++dz) {
                    double d3;
                    toward.set(where.getX() + dx, where.getY() + dy, where.getZ() + dz);
                    if (toward.getSquaredDistance((Vec3i)where) > 9.0 || Underground.ore(world3.getBlockState((BlockPos)toward)) != which || !((d3 = Vec3d.ofCenter((Vec3i)toward).squaredDistanceTo(eye2)) < nearest) || !Underground.saw2(world3, who, (BlockPos)toward)) continue;
                    nearest = d3;
                    best = toward.toImmutable();
                }
            }
        }
        return best;
    }

    public static void underKey() {
        Platform.get().events().attackBlock((you, world3, hand, where, sides) -> {
            if (world3 instanceof ServerWorld) {
                ServerWorld server = (ServerWorld)world3;
                if (!you.isSpectator()) {
                    Ore which;
                    if (world3.getBlockState(where.up()).isOf(net.minecraft.block.Blocks.GRAVEL)) {
                        for (BoryaEntity borya : server.getNonSpectatingEntities(BoryaEntity.class, you.getBoundingBox().expand(16.0))) {
                            borya.underGround().gravelAbove(borya, where.up());
                        }
                    }
                    if ((which = Underground.ore(world3.getBlockState(where))) != null) {
                        Set<BlockPos> oreVein = Underground.oreVein(world3, where, which);
                        for (BoryaEntity borya : server.getNonSpectatingEntities(BoryaEntity.class, new Box(where).expand(18.0))) {
                            borya.underGround().youBreaks(borya, where, oreVein);
                        }
                    }
                }
            }
            return ActionResult.PASS;
        });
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
            for (BoryaEntity borya : server.getNonSpectatingEntities(BoryaEntity.class, you.getBoundingBox().expand(16.0))) {
                borya.underGround().youBroke(borya, you, where);
                borya.underGround().youDiggingOut(server, where, what);
            }
        });
    }

    void youBreaks(BoryaEntity who, BlockPos where, Set<BlockPos> oreVein) {
        this.youBreaks2.addAll(oreVein);
        Display p = this.wait2;
        if (p != null && !p.need().contains("много") && oreVein.stream().anyMatch(b -> b.getSquaredDistance((Vec3i)p.where()) <= 9.0)) {
            this.wait2 = null;
            McFriend.LOGGER.info("Боря: под землёй — ты начал ломать руду {}, молчу про неё", where.toShortString());
        }
    }

    boolean lavaShow(ServerWorld world3, BoryaEntity who, BlockPos where, Pickaxe.Decision which) {
        long now2 = world3.getTime();
        Ore rl = Underground.ore(world3.getBlockState(where));
        if (rl == null || this.wait2 != null || now2 - this.lavaIn < 1200L || this.named2.stream().anyMatch(n2 -> n2.getSquaredDistance((Vec3i)where) <= 9.0) || Underground.you(who) == null) {
            return false;
        }
        this.wait2 = new Display(where.toImmutable(), Vec3d.ofCenter((Vec3i)where), which == Pickaxe.Decision.LAVA_BY ? Lines.MINE_LAVA_BY : Lines.MINE_LAVA_BEHIND, Underground.lavaMark(world3, which, where), Map.of("где", Underground.where(who, where), "руда", rl.name), now2, null, null, who.getPos());
        this.named(now2, rl, where);
        this.lavaIn = now2;
        McFriend.LOGGER.info("Боря: под землёй — {} в {}, а у неё лава ({}): не трогаю, говорю сразу", new Object[]{rl.mark, where.toShortString(), which == Pickaxe.Decision.LAVA_BY ? "видна" : "за камнем"});
        return true;
    }

    static Set<String> lavaMark(ServerWorld world3, Pickaxe.Decision which, BlockPos where) {
        boolean under;
        lastLavaUnder = under = which == Pickaxe.Decision.LAVA_BY && Pickaxe.oreVeinAboveLava(world3, where);
        McFriend.LOGGER.info("Боря: под землёй — лава у жилы {}: {}", where.toShortString(), (under ? "под ней" : "сбоку"));
        return under ? Set.of("под") : Set.of();
    }

    boolean youBreaksOreVein(BlockPos where) {
        return this.youBreaks2.stream().anyMatch(n2 -> n2.getSquaredDistance((Vec3i)where) <= 9.0);
    }

    static Set<BlockPos> oreVein(World world3, BlockPos where, Ore which) {
        HashSet<BlockPos> oreVein = new HashSet<BlockPos>();
        ArrayDeque<BlockPos> queue = new ArrayDeque<BlockPos>();
        oreVein.add(where.toImmutable());
        queue.add(where.toImmutable());
        int r = (int)Math.ceil(3.0);
        while (!queue.isEmpty() && oreVein.size() < 64) {
            BlockPos b = (BlockPos)queue.poll();
            for (int dx = -r; dx <= r; ++dx) {
                for (int dy = -r; dy <= r; ++dy) {
                    for (int dz = -r; dz <= r; ++dz) {
                        BlockPos toward = b.add(dx, dy, dz);
                        if (toward.getSquaredDistance((Vec3i)b) > 9.0 || toward.getSquaredDistance((Vec3i)where) > 64.0 || oreVein.contains(toward) || Underground.ore(world3.getBlockState(toward)) != which) continue;
                        oreVein.add(toward);
                        queue.add(toward);
                    }
                }
            }
        }
        return oreVein;
    }

    void youBroke(BoryaEntity who, PlayerEntity you, BlockPos where) {
        if (!Underground.free(who) || !Cramped.underGround(who.getEntityWorld(), who.getBlockPos())) {
            return;
        }
        World world3 = who.getEntityWorld();
        Vec3d eye2 = new Vec3d(who.getX(), who.getEyeY(), who.getZ());
        BlockPos best = null;
        Ore which = null;
        for (Direction d : Direction.values()) {
            BlockPos toward = where.offset(d);
            Ore r2 = Underground.ore(world3.getBlockState(toward));
            if (r2 == null || which != null && which.price >= r2.price || Vec3d.ofCenter((Vec3i)toward).distanceTo(eye2) > 16.0 || !Underground.saw2(world3, who, toward)) continue;
            best = toward;
            which = r2;
        }
        if (best == null || who.pickaxe().myOreVein(best) || !this.mayNamed(world3.getTime(), which, best)) {
            return;
        }
        Set<String> need = Set.of(which.mark);
        Set<String> exists = this.named3.contains(which) ? Set.of(which.mark, "снова") : Set.of(which.mark);
        who.lookForNowSay(Vec3d.ofCenter(best), this);
        if (Remark.say2(who, Lines.MINE_OPENED, this, exists, need)) {
            this.named(world3.getTime(), which, best);
            who.pickaxe().show(who, best, which);
            McFriend.LOGGER.info("Боря: под землёй — ты вскрыл руду: {} в {}", which.mark, best.toShortString());
        }
    }

    public void tick(BoryaEntity who) {
        World world = who.getEntityWorld();
        if (!(world instanceof ServerWorld)) {
            return;
        }
        ServerWorld world3 = (ServerWorld)world;
        if (who.age % 10 == 0) {
            this.searchDroppedItem(world3, who);
            this.trackUp(world3, who);
        }
        if (who.age % 10 == 0) {
            this.trackBehindByYou(who);
        }
        if (who.age % 20 == 0) {
            this.alive(world3, who);
            this.darkNearest(who);
        }
        if (who.age % 40 != 0) {
            return;
        }
        this.landmark2(world3, who);
        if (this.wait2 != null && world3.getTime() - this.wait2.whenName() > 600L) {
            this.wait2 = null;
        }
        this.named2.removeIf(toward -> toward.getSquaredDistance((Vec3i)who.getBlockPos()) > 4096.0);
        this.youBreaks2.removeIf(toward -> toward.getSquaredDistance((Vec3i)who.getBlockPos()) > 4096.0);
        if (this.wait2 != null || this.met != null || who.building22().existsMet() || !Underground.free(who) || !Cramped.underGround((World)world3, who.getBlockPos())) {
            return;
        }
        PlayerEntity you = world3.getClosestPlayer(who.getX(), who.getY(), who.getZ(), 16.0, who2 -> EntityPredicates.EXCEPT_SPECTATOR.test(who2) && who2.isAlive());
        if (you == null) {
            return;
        }
        this.inspects(world3, who);
    }

    private void inspects(ServerWorld world3, BoryaEntity who) {
        Enum r22;
        Enum which;
        Vec3d eye2 = new Vec3d(who.getX(), who.getEyeY(), who.getZ());
        BlockPos center = new BlockPos(eye2);
        int r = 16;
        ArrayList<BlockPos> saw22 = new ArrayList<BlockPos>();
        BlockPos.Mutable toward = new BlockPos.Mutable();
        for (int dx = -r; dx <= r; ++dx) {
            for (int dy = -r; dy <= r; ++dy) {
                for (int dz = -r; dz <= r; ++dz) {
                    if (dx * dx + dy * dy + dz * dz > r * r) continue;
                    toward.set(center.getX() + dx, center.getY() + dy, center.getZ() + dz);
                    if (Underground.ore(world3.getBlockState((BlockPos)toward)) == null || !Underground.saw2((World)world3, who, (BlockPos)toward)) continue;
                    saw22.add(toward.toImmutable());
                }
            }
        }
        if (saw22.isEmpty()) {
            return;
        }
        saw22.sort(Comparator.comparingDouble(r2 -> Vec3d.ofCenter((Vec3i)r2).squaredDistanceTo(eye2)));
        ArrayList<BlockPos> oreVein = new ArrayList<BlockPos>();
        for (BlockPos r3 : saw22) {
            if (!oreVein.stream().noneMatch(emph -> emph.getSquaredDistance((Vec3i)r3) <= 9.0)) continue;
            oreVein.add(r3);
        }
        oreVein.removeIf(emph -> this.named2.stream().anyMatch(n2 -> n2.getSquaredDistance((Vec3i)emph) <= 9.0));
        oreVein.removeIf(emph -> this.youBreaks2.stream().anyMatch(n2 -> n2.getSquaredDistance((Vec3i)emph) <= 9.0));
        PlayerEntity youInMine = Pickaxe.you(world3, who, 64.0);
        HashMap decision = new HashMap();
        oreVein.removeIf(emph -> {
            Pickaxe.Decision r2 = Pickaxe.inPlaceShow(world3, who, youInMine, emph);
            if (r2 != null) {
                decision.put(emph, r2);
            }
            return r2 == Pickaxe.Decision.WILL_GET || r2 == Pickaxe.Decision.SILENT;
        });
        if (oreVein.isEmpty()) {
            return;
        }
        long now2 = world3.getTime();
        if (now2 - this.lavaIn >= 1200L) {
            Ore rl;
            BlockPos byLava = null;
            which = null;
            for (BlockPos emph2 : oreVein) {
                r22 = (Pickaxe.Decision)(decision.get(emph2));
                if (r22 != Pickaxe.Decision.LAVA_BY && r22 != Pickaxe.Decision.LAVA_BEHIND || byLava != null && !(Vec3d.ofCenter((Vec3i)emph2).squaredDistanceTo(eye2) < Vec3d.ofCenter((Vec3i)byLava).squaredDistanceTo(eye2))) continue;
                byLava = emph2;
                which = r22;
            }
            rl = byLava == null ? null : Underground.ore(world3.getBlockState(byLava));
            if (rl != null) {
                this.wait2 = new Display(byLava, Vec3d.ofCenter(byLava), which == Pickaxe.Decision.LAVA_BY ? Lines.MINE_LAVA_BY : Lines.MINE_LAVA_BEHIND, Underground.lavaMark(world3, (Pickaxe.Decision)which, byLava), Map.of("где", Underground.where(who, byLava), "руда", ((Ore)(rl)).name), now2, null, null, who.getPos());
                this.named(now2, (Ore)(rl), byLava);
                this.lavaIn = now2;
                McFriend.LOGGER.info("Боря: под землёй — {} в {}, а у неё лава ({}): не трогаю", new Object[]{((Ore)(rl)).mark, byLava.toShortString(), which == Pickaxe.Decision.LAVA_BY ? "видна" : "за камнем"});
                return;
            }
        }
        if (oreVein.size() >= 3 && now2 - this.manyIn >= 2400L) {
            BlockPos nearest2 = Underground.nearest2(oreVein, eye2);
            this.wait2 = new Display(nearest2, Vec3d.ofCenter((Vec3i)nearest2), Lines.MINE_NOTICED, Set.of("много"), Map.of(), now2, null, null, who.getPos());
            this.manyIn = now2;
            this.named2.addAll(oreVein);
            return;
        }
        BlockPos best = null;
        which = null;
        for (BlockPos emph2 : oreVein) {
            r22 = Underground.ore(world3.getBlockState(emph2));
            if (r22 == null || which != null && ((Ore)which).price >= ((Ore)r22).price) continue;
            best = emph2;
            which = r22;
        }
        boolean otherNearby = saw22.stream().anyMatch(r2 -> Underground.ore(world3.getBlockState(r2)) != Ore.COAL);
        if (which == null || which == Ore.COAL && (oreVein.size() > 1 || otherNearby) || who.pickaxe().myOreVein(best) || !this.mayNamed(now2, (Ore)which, best)) {
            return;
        }
        Pickaxe.Decision decision2 = (Pickaxe.Decision)(decision.get(best));
        if (decision2 == Pickaxe.Decision.LAVA_BY || decision2 == Pickaxe.Decision.LAVA_BEHIND) {
            this.wait2 = new Display(best, Vec3d.ofCenter((Vec3i)best), decision2 == Pickaxe.Decision.LAVA_BY ? Lines.MINE_LAVA_BY : Lines.MINE_LAVA_BEHIND, Underground.lavaMark(world3, decision2, best), Map.of("где", Underground.where(who, best), "руда", ((Ore)which).name), now2, null, null, who.getPos());
            this.named(now2, (Ore)which, best);
            McFriend.LOGGER.info("Боря: под землёй — {} в {}, а у неё лава ({}): не трогаю", new Object[]{((Ore)which).mark, best.toShortString(), decision2 == Pickaxe.Decision.LAVA_BY ? "видна" : "за камнем"});
            return;
        }
        BlockState howExists = world3.getBlockState(best);
        if (Pickaxe.wasWould(who, howExists) && (hintNow || who.getEntityWorld().random.nextInt(5) == 0)) {
            hintNow = false;
            this.wait2 = new Display(best, Vec3d.ofCenter((Vec3i)best), Lines.MINE_NOT_TAKE2, Set.of(), Map.of("где", Underground.where(who, best), "руда", ((Ore)which).name, "кирка", Pickaxe.whichNeed(howExists)), now2, null, null, who.getPos());
            this.named(now2, (Ore)which, best);
            McFriend.LOGGER.info("Боря: под землёй — {} в {}: была бы у меня {}", new Object[]{((Ore)which).mark, best.toShortString(), Pickaxe.whichNeed(howExists)});
            return;
        }
        this.wait2 = Underground.dark((World)world3, best) ? new Display(best, Vec3d.ofCenter((Vec3i)best), Lines.MINE_NOTICED, Set.of("в темноте"), Map.of("где", Underground.where(who, best), "руда", ((Ore)which).name), now2, ((Ore)which).gaze, ((Ore)which).voice, who.getPos()) : new Display(best, Vec3d.ofCenter((Vec3i)best), Lines.MINE_NOTICED, Set.of(((Ore)which).mark), Map.of("где", Underground.where(who, best)), now2, null, null, who.getPos());
        this.named(now2, (Ore)which, best);
        McFriend.LOGGER.info("Боря: под землёй — заметил руду: {} в {}, жил {}", new Object[]{((Ore)which).mark, best.toShortString(), oreVein.size()});
    }

    private boolean mayNamed(long now2, Ore which, BlockPos where) {
        if (this.named2.stream().anyMatch(n2 -> n2.getSquaredDistance((Vec3i)where) <= 9.0)) {
            return false;
        }
        if (which.always()) {
            return true;
        }
        Long was = this.namedIn.get(which);
        return was == null || now2 - was >= (which == Ore.COAL ? 3600L : 2400L);
    }

    private void named(long now2, Ore which, BlockPos where) {
        this.namedIn.put(which, now2);
        this.named3.add(which);
        this.named2.add(where);
    }

    void cannotReach(ItemEntity e) {
        if (this.cannotReach.size() > 64) {
            this.cannotReach.clear();
        }
        this.cannotReach.add(e.getUuid());
    }

    static boolean ore2(ItemStack s) {
        BlockItem block;
        if (s.getItem() == Items.COAL || s.getItem() == Items.REDSTONE || s.getItem() == Items.LAPIS_LAZULI || s.getItem() == Items.EMERALD || s.getItem() == Items.DIAMOND) {
            return true;
        }
        Item item = s.getItem();
        return item instanceof BlockItem && Underground.ore((block = (BlockItem)item).getBlock().getDefaultState()) != null;
    }

    void youDiggingOut(ServerWorld world3, BlockPos where, BlockState what) {
        if (Underground.ore(what) == null) {
            return;
        }
        this.diggingOut.add(new DugOut(where.toImmutable(), world3.getTime()));
        while (this.diggingOut.size() > 64) {
            this.diggingOut.remove(0);
        }
    }

    public ItemEntity droppedItem() {
        return this.droppedItem != null && this.droppedItem.isAlive() ? this.droppedItem : null;
    }

    private boolean fromDiggingOut(ItemEntity e) {
        for (DugOut in : this.diggingOut) {
            double dx = e.getX() - ((double)in.where().getX() + 0.5);
            double dz = e.getZ() - ((double)in.where().getZ() + 0.5);
            double dy = e.getY() - (double)in.where().getY();
            if (!(dx * dx + dz * dz <= 6.25) || !(dy >= -3.0) || !(dy <= 1.5)) continue;
            return true;
        }
        return false;
    }

    private void searchDroppedItem(ServerWorld world3, BoryaEntity who) {
        long now2 = world3.getTime();
        this.diggingOut.removeIf(in -> now2 - in.whenName() > 6000L);
        this.droppedItem = null;
        if (this.diggingOut.isEmpty() || !Underground.free(who) || !Cramped.underGround((World)world3, who.getBlockPos())) {
            return;
        }
        PlayerEntity you = world3.getClosestPlayer(who.getX(), who.getY(), who.getZ(), 16.0, who2 -> EntityPredicates.EXCEPT_SPECTATOR.test(who2) && who2.isAlive());
        if (you == null) {
            return;
        }
        ItemEntity best = null;
        for (ItemEntity e2 : world3.getEntitiesByClass(ItemEntity.class, who.getBoundingBox().expand(16.0), e -> e.isAlive() && ItemOwner.of(e) == null && Underground.ore2(e.getStack()))) {
            if ((double)e2.distanceTo((Entity)you) < 10.0 || this.cannotReach.contains(e2.getUuid()) || !Pickup.lying(e2) || !this.fromDiggingOut(e2) || !Underground.sawThing((World)world3, who, e2) || best != null && !(e2.squaredDistanceTo((Entity)who) < best.squaredDistanceTo((Entity)who))) continue;
            best = e2;
        }
        this.droppedItem = best;
    }

    private static boolean sawThing(World world3, BoryaEntity who, ItemEntity e) {
        Vec3d thing2 = e.getPos().add(0.0, 0.2, 0.0);
        return world3.raycast(new RaycastContext(new Vec3d(who.getX(), who.getEyeY(), who.getZ()), thing2, RaycastContext.ShapeType.COLLIDER, RaycastContext.FluidHandling.NONE, (Entity)who)).getType() == HitResult.Type.MISS;
    }

    public void pickedUp(BoryaEntity who, Drops.Taken take) {
        if (take.from() != null || !Underground.ore2(take.what()) || !(who.tasks().current() instanceof PicksUpOre)) {
            return;
        }
        this.your2.merge(take.what().getItem(), take.what().getCount(), Integer::sum);
        McFriend.LOGGER.info("Боря: под землёй — подобрал твою руду: {} ×{}, отдам на выходе", take.what().getName().getString(), take.what().getCount());
    }

    public int your(Item what) {
        return this.your2.getOrDefault(what, 0);
    }

    public boolean existsYour() {
        return !this.your2.isEmpty();
    }

    static PlayerEntity youForOre(BoryaEntity who) {
        return who.getEntityWorld().getClosestPlayer(who.getX(), who.getY(), who.getZ(), 64.0, who2 -> EntityPredicates.EXCEPT_SPECTATOR.test(who2) && who2.isAlive());
    }

    private void trackUp(ServerWorld world3, BoryaEntity who) {
        PlayerEntity you;
        PlayerEntity playerEntity = you = this.your2.isEmpty() ? null : Underground.youForOre(who);
        if (you == null || Cramped.underGround((World)world3, you.getBlockPos()) || Where.inMine(world3, you.getBlockPos())) {
            this.youUpWith = -1L;
            return;
        }
        if (this.youUpWith < 0L) {
            this.youUpWith = world3.getTime();
        }
    }

    public boolean timeToFromGive(BoryaEntity who) {
        return !this.your2.isEmpty() && this.youUpWith >= 0L && who.getEntityWorld().getTime() - this.youUpWith >= 40L && Underground.youForOre(who) != null;
    }

    int fromGive(BoryaEntity who, PlayerEntity you) {
        int throwName = 0;
        for (Map.Entry<Item, Integer> e : this.your2.entrySet()) {
            ItemStack take;
            int remained = e.getValue();
            while (remained > 0 && !(take = Toss.take(who.bag(), new ItemStack((ItemConvertible)e.getKey()), Math.min(remained, e.getKey().getMaxCount()))).isEmpty()) {
                remained -= take.getCount();
                throwName += take.getCount();
                Toss.toss((LivingEntity)who, take, you.getPos());
            }
        }
        this.your2.clear();
        this.youUpWith = -1L;
        if (throwName > 0) {
            Remark.say2(who, Lines.MINE_GIVING, this);
            McFriend.LOGGER.info("Боря: вышли наверх — отдал тебе руду, что подобрал за тобой: {} шт.", throwName);
        }
        return throwName;
    }

    public void save(NbtCompound tag) {
        NbtList list2 = new NbtList();
        for (Map.Entry<Item, Integer> entry : this.your2.entrySet()) {
            NbtCompound nbtCompound = new NbtCompound();
            nbtCompound.putString("id", Registry.ITEM.getId(entry.getKey()).toString());
            nbtCompound.putInt("n", entry.getValue().intValue());
            list2.add(nbtCompound);
        }
        tag.put("ШахтаТвояРуда", (NbtElement)list2);
        NbtCompound recall = new NbtCompound();
        for (Map.Entry<Identifier, String> entry : this.recall.entrySet()) {
            recall.putString(entry.getKey().toString(), entry.getValue());
        }
        tag.put("ШахтаВспомнить", (NbtElement)recall);
        NbtCompound nbtCompound = new NbtCompound();
        for (Map.Entry<String, Long> e : this.darkKind.entrySet()) {
            nbtCompound.putLong(e.getKey(), e.getValue().longValue());
        }
        tag.put("ШахтаТемнота", (NbtElement)nbtCompound);
    }

    public void load(NbtCompound tag) {
        this.darkKind.clear();
        NbtCompound darkness = tag.getCompound("ШахтаТемнота");
        for (String kind : darkness.getKeys()) {
            this.darkKind.put(kind, darkness.getLong(kind));
        }
        this.recall.clear();
        NbtCompound recall = tag.getCompound("ШахтаВспомнить");
        for (String key : recall.getKeys()) {
            Identifier kind = Identifier.tryParse((String)key);
            if (kind == null) continue;
            this.recall.put(kind, recall.getString(key));
        }
        this.your2.clear();
        for (NbtElement tr : tag.getList("ШахтаТвояРуда", 10)) {
            NbtCompound toward = (NbtCompound)tr;
            Identifier id = Identifier.tryParse((String)toward.getString("id"));
            if (id == null || !Registry.ITEM.containsId(id) || toward.getInt("n") <= 0) continue;
            this.your2.merge((Item)Registry.ITEM.get(id), toward.getInt("n"), Integer::sum);
        }
    }

    static PlayerEntity you(BoryaEntity who) {
        return who.getEntityWorld().getClosestPlayer(who.getX(), who.getY(), who.getZ(), 16.0, who2 -> EntityPredicates.EXCEPT_SPECTATOR.test(who2) && who2.isAlive());
    }

    public static boolean listenSelf(BoryaEntity who) {
        return Cramped.underGround(who.getEntityWorld(), who.getBlockPos()) && Underground.you(who) != null;
    }

    public MobEntity heard(BoryaEntity who) {
        ServerWorld world3;
        World world = who.getEntityWorld();
        if (!(world instanceof ServerWorld) || (world3 = (ServerWorld)world).getTime() - this.listenIn < 400L || !Underground.free(who) || !Underground.listenSelf(who) || who.bubble().say()) {
            return null;
        }
        long now2 = world3.getTime();
        this.listen2.values().removeIf(whenName -> now2 - whenName > 600L);
        this.darkAboutIt.values().removeIf(whenName -> now2 - whenName > 6000L);
        this.listen3 = who.enemy().listenUnseen2(who, m -> !this.listen2.containsKey(m.getUuid()) && !this.darkAboutIt.containsKey(m.getUuid()));
        return this.listen3;
    }

    MobEntity takeHeard() {
        MobEntity m = this.listen3;
        this.listen3 = null;
        return m != null && m.isAlive() ? m : null;
    }

    void listen(BoryaEntity who, MobEntity m) {
        long now2 = who.getEntityWorld().getTime();
        this.listen2.put(m.getUuid(), now2);
        this.listenIn = now2;
    }

    static boolean notAfraid(BoryaEntity who, MobEntity m) {
        boolean fightHim = (Fight.always || OpenSkills.fight()) && !who.getScoreboardTags().contains("mcfriend.без_драки");
        return fightHim && Confidence.canManage(who, m);
    }

    static String whoThis(MobEntity m) {
        Set<String> aboutIt = Enemies.aboutIt(m);
        if (aboutIt.contains("утопленник")) {
            return "утопленник";
        }
        for (String toward : List.of("зомби", "скелет", "паук")) {
            if (!aboutIt.contains(toward)) continue;
            return toward;
        }
        return null;
    }

    static boolean sayAboutItAngry(BoryaEntity who, MobEntity m, Object whose, boolean inDark, boolean notAfraid) {
        Identifier kind;
        if (false) {
            return false;
        }
        HashSet<String> exists = new HashSet<String>();
        HashSet<String> need = new HashSet<String>();
        String who2 = Underground.whoThis(m);
        exists.add("кто-то");
        if (inDark) {
            exists.add("в темноте");
            need.add("в темноте");
            if (who.underGround().youGoToward(m)) {
                exists.add("туда");
            }
        } else {
            if (who.enemy().listenUnseen() >= 3) {
                exists.add("много");
                need.add("много");
            }
            if ((double)m.distanceTo((Entity)who) <= 8.0) {
                exists.add("за стеной");
            }
        }
        Identifier identifier = kind = notAfraid ? Lines.MINE_LISTEN_NOT_AFRAID : Lines.MINE_LISTEN_AFRAID;
        if (who2 != null && who.getEntityWorld().random.nextDouble() < 0.6666666666666666) {
            HashSet<String> withHim = new HashSet<String>(need);
            withHim.add(who2);
            if (Lines.withMark(kind, withHim)) {
                exists.add(who2);
                need = withHim;
            }
        }
        who.lookForNowSay(new Vec3d(m.getX(), m.getEyeY(), m.getZ()), whose);
        return Remark.say2(who, kind, whose, exists, need);
    }

    static boolean inDark(BoryaEntity who, MobEntity m) {
        return m != null && Underground.listenSelf(who) && Underground.darkIn(who.getEntityWorld(), new BlockPos(new BlockPos(m.getX(), m.getEyeY(), m.getZ())));
    }

    static boolean inDarkWillSay(BoryaEntity who, MobEntity m, Object whose) {
        return Underground.inDark(who, m) && who.underGround().warned2(who, m, whose);
    }

    public void willSayAboutIt(MobEntity m) {
        this.darkAboutIt.put(m.getUuid(), m.getEntityWorld().getTime());
    }

    boolean warned2(BoryaEntity who, MobEntity m, Object whose) {
        long now2 = who.getEntityWorld().getTime();
        this.darkAboutIt.values().removeIf(whenName -> now2 - whenName > 6000L);
        if (this.darkAboutIt.containsKey(m.getUuid())) {
            return false;
        }
        double far = Underground.toYouAll(who, m);
        String kind = Underground.kindAngry(m);
        if (far > 16.0) {
            McFriend.LOGGER.info("Боря: под землёй вижу злого в темноте — {} в {} бл, дальше {}: молчу, подойдёт — скажу", new Object[]{kind, String.format(Locale.ROOT, "%.1f", far), 16});
            return false;
        }
        Long was = this.darkKind.get(kind);
        if (was != null && now2 - was < 1800L) {
            this.darkAboutIt.put(m.getUuid(), now2);
            McFriend.LOGGER.info("Боря: под землёй вижу злого в темноте — {} в {} бл: про {} говорил {} с назад, молчу", new Object[]{kind, String.format(Locale.ROOT, "%.1f", far), kind, (now2 - was) / 20L});
            return false;
        }
        boolean notAfraid = Underground.notAfraid(who, m);
        if (!Underground.sayAboutItAngry(who, m, whose, true, notAfraid)) {
            return false;
        }
        this.darkAboutIt.put(m.getUuid(), now2);
        this.darkKind.put(kind, now2);
        McFriend.LOGGER.info("Боря: под землёй вижу злого в темноте, тебе не видно — {} в {} бл, {}", new Object[]{kind, String.format(Locale.ROOT, "%.1f", far), notAfraid ? "не боюсь" : "тревожно"});
        return true;
    }

    long aboutItKindEarly(BoryaEntity who, MobEntity m) {
        Long was = this.darkKind.get(Underground.kindAngry(m));
        long now2 = who.getEntityWorld().getTime();
        return was != null && now2 - was < 1800L ? (now2 - was) / 20L : -1L;
    }

    void aboutItKindWillSay(BoryaEntity who, MobEntity m) {
        this.darkKind.put(Underground.kindAngry(m), who.getEntityWorld().getTime());
    }

    private static double toYouAll(BoryaEntity who, MobEntity m) {
        PlayerEntity you = Underground.you(who);
        return Math.min((double)m.distanceTo((Entity)who), you == null ? Double.MAX_VALUE : (double)m.distanceTo((Entity)you));
    }

    static String kindAngry(MobEntity m) {
        String who2 = Underground.whoThis(m);
        if (who2 != null) {
            return who2;
        }
        String group = Enemies.group(m);
        return group != null ? group : Registry.ENTITY_TYPE.getId(m.getType()).getPath();
    }

    private void darkNearest(BoryaEntity who) {
        if (!Underground.listenSelf(who) || who.bubble().say() || who.isSleeping() || who.inFaint() || who.perished()) {
            return;
        }
        Enemies enemy = who.enemy();
        for (MobEntity m : enemy.angry2()) {
            if (!m.isAlive() || !enemy.noticed2(m) || !enemy.saw2(m) || this.darkAboutIt.containsKey(m.getUuid()) || !(Underground.toYouAll(who, m) <= 16.0) || !Underground.inDark(who, m) || !this.warned2(who, m, this)) continue;
            return;
        }
    }

    private void trackBehindByYou(BoryaEntity who) {
        PlayerEntity you = Underground.you(who);
        if (you == null) {
            this.youWhere = null;
            this.youWent = Vec3d.ZERO;
            return;
        }
        Vec3d where = you.getPos();
        this.youWent = this.youWhere == null ? Vec3d.ZERO : new Vec3d(where.x - this.youWhere.x, 0.0, where.z - this.youWhere.z);
        this.youWhere = where;
    }

    boolean youGoToward(MobEntity m) {
        if (this.youWhere == null || this.youWent.length() < 0.4) {
            return false;
        }
        Vec3d toward = new Vec3d(m.getX() - this.youWhere.x, 0.0, m.getZ() - this.youWhere.z);
        return toward.length() > 0.01 && this.youWent.dotProduct(toward) / (this.youWent.length() * toward.length()) >= 0.5;
    }

    public static boolean firstLeftBehind(BoryaEntity who, Entity beast) {
        return beast != null && Cramped.underGround(who.getEntityWorld(), who.getBlockPos()) && Lines.know(beast) && who.met().met2(Lines.name(beast)) == 0;
    }

    public Meeting met() {
        return this.met;
    }

    Meeting takeMet() {
        Meeting in = this.met;
        this.met = null;
        return in;
    }

    void interrupted(Identifier kind, String mark) {
        this.recall.put(kind, mark);
        McFriend.LOGGER.info("Боря: под землёй — первую встречу ({}) перебили, вспомню, когда будет спокойно", kind.getPath());
    }

    void tookPlace(Identifier kind) {
        this.recall.remove(kind);
    }

    static String markRecall(Identifier kind) {
        return switch (kind.getPath()) {
            case "bat" -> "летучая мышь";
            case "glow_squid" -> "спрут";
            case "axolotl" -> "аксолотль";
            default -> "общее";
        };
    }

    static Identifier cave(World world3, BlockPos where) {
        // 1.16.5: lush/dripstone caves (1.17+) вырезаны.
        return null;
    }

    static Entity sawBeast(ServerWorld world3, BoryaEntity who) {
        MobEntity nearest2 = null;
        MobEntity nearest2NewName = null;
        double nearest = Double.MAX_VALUE;
        double nearestNewName = Double.MAX_VALUE;
        for (MobEntity m2 : world3.getEntitiesByClass(MobEntity.class, who.getBoundingBox().expand(12.0), m -> m.isAlive() && !(m instanceof Monster) && Lines.know((Entity)m))) {
            double far = m2.squaredDistanceTo((Entity)who);
            if (far > 144.0 || far >= nearest && far >= nearestNewName || !Underground.sawHis((World)world3, who, (Entity)m2)) continue;
            if (who.met().met2(Lines.name((Entity)m2)) == 0 && far < nearestNewName) {
                nearestNewName = far;
                nearest2NewName = m2;
            }
            if (!(far < nearest)) continue;
            nearest = far;
            nearest2 = m2;
        }
        return nearest2NewName != null ? nearest2NewName : nearest2;
    }

    static boolean sawHis(World world3, BoryaEntity who, Entity who2) {
        Vec3d eye2 = new Vec3d(who.getX(), who.getEyeY(), who.getZ());
        Box box = who2.getBoundingBox();
        Vec3d middle = box.getCenter();
        for (Vec3d point : List.of(middle, new Vec3d(middle.x, box.maxY - 0.05, middle.z), new Vec3d(who2.getX(), who2.getEyeY(), who2.getZ()))) {
            if (world3.raycast(new RaycastContext(eye2, point, RaycastContext.ShapeType.COLLIDER, RaycastContext.FluidHandling.NONE, (Entity)who)).getType() != HitResult.Type.MISS) continue;
            return true;
        }
        return false;
    }

    private static boolean sawStill(ServerWorld world3, BoryaEntity who, Identifier kind) {
        if (Lines.MINE_LUSH.equals(kind) || Lines.MINE_KARST.equals(kind)) {
            return kind.equals(Underground.cave((World)world3, who.getBlockPos()));
        }
        for (MobEntity m2 : world3.getEntitiesByClass(MobEntity.class, who.getBoundingBox().expand(16.0), m -> m.isAlive() && kind.equals(Lines.name((Entity)m)))) {
            if (!Underground.sawHis((World)world3, who, (Entity)m2)) continue;
            return true;
        }
        return false;
    }

    private void alive(ServerWorld world3, BoryaEntity who) {
        this.met = null;
        if (!Underground.free(who) || !Cramped.underGround((World)world3, who.getBlockPos()) || Underground.you(who) == null) {
            return;
        }
        MobEntity angry = who.enemy().angryNearby((Entity)who, 16.0);
        if (angry != null) {
            if (world3.getTime() - this.angryWaitIn >= 100L) {
                this.angryWaitIn = world3.getTime();
                McFriend.LOGGER.info("Боря: под землёй злой рядом — «впервые» подождёт ({} в {} бл)", angry.getType().getName().getString(), String.format(Locale.ROOT, "%.1f", Float.valueOf(angry.distanceTo((Entity)who))));
            }
            return;
        }
        long now2 = world3.getTime();
        Identifier cave = Underground.cave((World)world3, who.getBlockPos());
        if (cave != null && who.met().met2(cave) == 0 && !LooksOver.goalsInCave(who, cave).isEmpty()) {
            this.met = new Meeting(Manner.FIRST, cave, Lines.MINE_LUSH.equals(cave) ? "пышная" : "карстовая", null);
            return;
        }
        Meeting place3 = who.building22().met(world3, who);
        if (place3 != null) {
            this.met = place3;
            return;
        }
        Entity beast = Underground.sawBeast(world3, who);
        if (beast != null) {
            Identifier kind = Lines.name(beast);
            if (who.met().met2(kind) == 0) {
                this.met = new Meeting(Manner.FIRST, kind, Underground.markRecall(kind), beast);
                return;
            }
            if (who.said().may(kind, now2) && !who.bubble().say()) {
                if (Follow.onPrepMove(who)) {
                    this.sayOnPrepMove(who, beast, kind);
                    return;
                }
                if (who.tasks().current() instanceof Follow) {
                    this.met = new Meeting(Manner.STANDS, kind, Underground.markRecall(kind), beast);
                    return;
                }
            }
        }
        if (!this.recall.isEmpty() && who.enemy().quiet() >= 100L && !who.bubble().say()) {
            for (Map.Entry<Identifier, String> e : this.recall.entrySet()) {
                if (Underground.sawStill(world3, who, e.getKey())) continue;
                this.met = new Meeting(Manner.RECALL, e.getKey(), e.getValue(), null);
                return;
            }
        }
    }

    private void sayOnPrepMove(BoryaEntity who, Entity beast, Identifier kind) {
        Lines.Phrase phrase = Lines.aboutIt(beast, who.met(), who.getEntityWorld().random);
        if (phrase.empty()) {
            return;
        }
        long now2 = who.getEntityWorld().getTime();
        who.said().willSay(kind, now2);
        who.met().met(kind);
        who.eyes().look(new Vec3d(beast.getX(), beast.getEyeY(), beast.getZ()));
        who.bubble().sayWithFaceSkin(phrase, who.tasks().current(), kind.getPath());
        McFriend.LOGGER.info("Боря: под землёй на ходу — {}: «{}»", kind.getPath(), phrase.text());
    }

    private void landmark2(ServerWorld world3, BoryaEntity who) {
        if (!Underground.free(who) || who.bubble().say() || !Cramped.underGround((World)world3, who.getBlockPos()) || Underground.you(who) == null) {
            return;
        }
        long now2 = world3.getTime();
        this.drippedWhere.removeIf(toward -> toward.getSquaredDistance((Vec3i)who.getBlockPos()) > 4096.0);
        for (boolean lava : new boolean[]{true, false}) {
            BlockPos CEILING;
            String mark;
            String string = mark = lava ? "лава сверху" : "вода сверху";
            if (now2 - this.landmarkIn.getOrDefault(mark, -2400L) < 2400L || lava && Underground.lavaYouDatSaw(world3, who) || (CEILING = this.dripped(world3, who, lava)) == null) continue;
            this.drippedWhere.add(CEILING);
            this.sayLandmark(who, mark, new Vec3d((double)CEILING.getX() + 0.5, (double)CEILING.getY() - 0.05, (double)CEILING.getZ() + 0.5));
            return;
        }
        if (now2 - this.landmarkIn.getOrDefault("лава звук", -2400L) >= 2400L && Underground.lavaBehindWall(world3, who) && !Underground.lavaYouDatSaw(world3, who)) {
            who.eyes().lookedAround2(new Vec3d(who.getX(), who.getEyeY(), who.getZ()).add(who.getRotationVector().multiply(-4.0)), 30);
            this.sayLandmark(who, "лава звук", null);
        }
    }

    private BlockPos dripped(ServerWorld world3, BoryaEntity who, boolean lava) {
        BlockPos ya = who.getBlockPos();
        Vec3d eye2 = new Vec3d(who.getX(), who.getEyeY(), who.getZ());
        BlockPos best2 = null;
        double nearest = Double.MAX_VALUE;
        for (int dx = -8; dx <= 8; ++dx) {
            for (int dz = -8; dz <= 8; ++dz) {
                for (int dy = 1; dy <= 8; ++dy) {
                    Vec3d dripped3;
                    double far;
                    FluidState liquid;
                    BlockState what;
                    BlockPos CEILING = ya.add(dx, dy, dz);
                    if (this.drippedWhere.contains(CEILING) || (what = world3.getBlockState(CEILING)).isAir() || !what.getFluidState().isEmpty() || what.getBlock().isIn(BlockTags.IMPERMEABLE) || !what.isFullCube((BlockView)world3, CEILING) || (liquid = world3.getFluidState(CEILING.up())).isEmpty()) continue;
                    if (lava) {
                        if (!liquid.isIn(FluidTags.LAVA)) continue;
                    } else if (!liquid.isIn(FluidTags.WATER)) continue;
                    BlockState under = world3.getBlockState(CEILING.down());
                    if (!under.getFluidState().isEmpty() || under.isFullCube((BlockView)world3, CEILING.down()) || (far = (dripped3 = new Vec3d((double)CEILING.getX() + 0.5, (double)CEILING.getY() - 0.05, (double)CEILING.getZ() + 0.5)).squaredDistanceTo(eye2)) >= nearest || world3.raycast(new RaycastContext(eye2, dripped3, RaycastContext.ShapeType.COLLIDER, RaycastContext.FluidHandling.NONE, (Entity)who)).getType() != HitResult.Type.MISS) continue;
                    nearest = far;
                    best2 = CEILING;
                }
            }
        }
        return best2;
    }

    private static boolean lavaBehindWall(ServerWorld world3, BoryaEntity who) {
        BlockPos ya = who.getBlockPos();
        Vec3d eye2 = new Vec3d(who.getX(), who.getEyeY(), who.getZ());
        for (BlockPos toward : BlockPos.iterate((BlockPos)ya.add(-8, -8, -8), (BlockPos)ya.add(8, 8, 8))) {
            Vec3d above;
            if (!world3.getFluidState(toward).isIn(FluidTags.LAVA) || !world3.getBlockState(toward.up()).isAir() || Vec3d.ofCenter((Vec3i)toward).distanceTo(eye2) > 8.0 || world3.raycast(new RaycastContext(eye2, above = Vec3d.ofCenter((Vec3i)toward.up()), RaycastContext.ShapeType.COLLIDER, RaycastContext.FluidHandling.NONE, (Entity)who)).getType() == HitResult.Type.MISS) continue;
            return true;
        }
        return false;
    }

    private static boolean lavaYouDatSaw(ServerWorld world3, BoryaEntity who) {
        PlayerEntity you = Underground.you(who);
        if (you == null || you.getEntityWorld() != world3) {
            return false;
        }
        BlockPos ya = who.getBlockPos();
        Vec3d hisEye = new Vec3d(who.getX(), who.getEyeY(), who.getZ());
        Vec3d yourEye = new Vec3d(you.getX(), you.getEyeY(), you.getZ());
        for (BlockPos toward : BlockPos.iterate((BlockPos)ya.add(-8, -8, -8), (BlockPos)ya.add(8, 8, 8))) {
            Vec3d top;
            if (!world3.getFluidState(toward).isIn(FluidTags.LAVA) || !world3.getBlockState(toward.up()).isAir() || Vec3d.ofCenter((Vec3i)toward).distanceTo(hisEye) > 8.0 || world3.raycast(new RaycastContext(yourEye, top = new Vec3d((double)toward.getX() + 0.5, (double)toward.getY() + 0.95, (double)toward.getZ() + 0.5), RaycastContext.ShapeType.COLLIDER, RaycastContext.FluidHandling.NONE, (Entity)you)).getType() != HitResult.Type.MISS) continue;
            return true;
        }
        return false;
    }

    void gravelAbove(BoryaEntity who, BlockPos gravel) {
        long now2 = who.getEntityWorld().getTime();
        if (now2 - this.landmarkIn.getOrDefault("гравий", -1200L) < 1200L || !Underground.free(who) || who.bubble().say() || !Cramped.underGround(who.getEntityWorld(), who.getBlockPos()) || Underground.you(who) == null) {
            return;
        }
        this.sayLandmark(who, "гравий", Vec3d.ofCenter((Vec3i)gravel));
    }

    private void sayLandmark(BoryaEntity who, String mark, Vec3d whereTo) {
        if (whereTo != null) {
            who.lookForNowSay(whereTo, this);
        }
        if (Remark.say2(who, Lines.MINE_LANDMARK, this, Set.of(mark), Set.of(mark))) {
            this.landmarkIn.put(mark, who.getEntityWorld().getTime());
            McFriend.LOGGER.info("Боря: под землёй примета — {}", mark);
        }
    }

    public static boolean stone2(ItemStack s) {
        return s.getItem() == Items.COBBLESTONE || s.getItem() == Items.STONE || s.getItem() == Items.DIORITE || s.getItem() == Items.ANDESITE || s.getItem() == Items.GRANITE || s.getItem() == Items.GRAVEL || s.getItem() == Items.DIRT;
    }

    public static boolean judgmentStone(ItemEntity e) {
        return Underground.stone2(e.getStack()) && Cramped.underGround(e.getEntityWorld(), e.getBlockPos());
    }

    public static boolean excessStone(BoryaEntity who, ItemEntity e) {
        return Underground.judgmentStone(e) && BlockStock.all2(who) >= 128;
    }

    static boolean free(BoryaEntity who) {
        if (who.isSleeping() || who.inFaint() || who.ordered() || who.notToTalk()) {
            return false;
        }
        Task task2 = who.tasks().current();
        return task2 == null || task2 instanceof NothingToDo || task2 instanceof Follow || task2 instanceof Blocks;
    }

    static boolean saw2(World world3, BoryaEntity who, BlockPos ore) {
        Vec3d eye2 = new Vec3d(who.getX(), who.getEyeY(), who.getZ());
        for (Direction d : Direction.values()) {
            Vec3d slightlyTo;
            BlockHitResult hit;
            Vec3d facet;
            Vec3d towardEyes;
            BlockPos BEFORE = ore.offset(d);
            BlockState what = world3.getBlockState(BEFORE);
            if (!what.isAir() && !what.getFluidState().isIn(FluidTags.WATER) || (towardEyes = eye2.subtract(facet = Vec3d.ofCenter((Vec3i)ore).add((double)d.getOffsetX() * 0.5, (double)d.getOffsetY() * 0.5, (double)d.getOffsetZ() * 0.5))).dotProduct(new Vec3d((double)d.getOffsetX(), (double)d.getOffsetY(), (double)d.getOffsetZ())) <= 0.0 || towardEyes.length() > 16.0 || (hit = world3.raycast(new RaycastContext(eye2, slightlyTo = facet.add(new Vec3d((double)d.getOffsetX(), (double)d.getOffsetY(), (double)d.getOffsetZ()).multiply(0.05)), RaycastContext.ShapeType.COLLIDER, RaycastContext.FluidHandling.NONE, (Entity)who))).getType() != HitResult.Type.MISS || Underground.lavaOnPrepRay(world3, eye2, slightlyTo)) continue;
            return true;
        }
        return false;
    }

    static boolean lavaOnPrepRay(World world3, Vec3d offFrom, Vec3d to) {
        double length = offFrom.distanceTo(to);
        int step2 = Math.max(1, (int)Math.ceil(length / 0.2));
        BlockPos.Mutable toward = new BlockPos.Mutable();
        for (int i = 1; i <= step2; ++i) {
            Vec3d tr = Vecs.lerp(offFrom, to, (double)i / (double)step2);
            toward.set(MathHelper.floor((double)tr.x), MathHelper.floor((double)tr.y), MathHelper.floor((double)tr.z));
            if (!world3.getFluidState((BlockPos)toward).isIn(FluidTags.LAVA)) continue;
            return true;
        }
        return false;
    }

    static boolean darkIn(World world3, BlockPos where) {
        return Math.max(world3.getLightLevel(LightType.BLOCK, where), world3.getLightLevel(LightType.SKY, where)) <= 3;
    }

    static boolean dark(World world3, BlockPos ore) {
        int lightN = 0;
        for (Direction d : Direction.values()) {
            BlockPos BEFORE = ore.offset(d);
            if (!world3.getBlockState(BEFORE).isAir()) continue;
            lightN = Math.max(lightN, Math.max(world3.getLightLevel(LightType.BLOCK, BEFORE), world3.getLightLevel(LightType.SKY, BEFORE)));
        }
        return lightN <= 3;
    }

    static String where(BoryaEntity who, BlockPos ore) {
        double higher = (double)ore.getY() + 0.5 - who.getY();
        double aside = Math.hypot((double)ore.getX() + 0.5 - who.getX(), (double)ore.getZ() + 0.5 - who.getZ());
        if (higher >= 3.0) {
            return "наверху";
        }
        if (higher <= -2.0) {
            return "внизу";
        }
        if (higher <= -0.5 && Underground.topOpens(who.getEntityWorld(), ore)) {
            return aside <= 4.0 ? "под ногами" : "на полу";
        }
        return "на стене";
    }

    static boolean topOpens(World world3, BlockPos ore) {
        BlockPos above = ore.up();
        return world3.getBlockState(above).getCollisionShape((BlockView)world3, above).isEmpty();
    }

    private static BlockPos nearest2(List<BlockPos> what, Vec3d toward) {
        BlockPos best = what.get(0);
        for (BlockPos r2 : what) {
            if (!(Vec3d.ofCenter((Vec3i)r2).squaredDistanceTo(toward) < Vec3d.ofCenter((Vec3i)best).squaredDistanceTo(toward))) continue;
            best = r2;
        }
        return best;
    }

    public static enum Ore {
        COAL("уголь", 1, "уголь", "обычный", "спокойно"),
        IRON("железо", 3, "железо", "радость", "радость"),
        RED("красная пыль", 4, "красная руда", "обычный", "спокойно"),
        LAPIS("лазурит", 4, "лазурит", "обычный", "спокойно"),
        GOLD("золото", 5, "золото", "радость", "радость"),
        EMERALD("изумруд", 8, "изумруд", "удивление", "радость"),
        DIAMOND("алмаз", 9, "алмазы", "удивление", "радость");

        public final String mark;
        final int price;
        public final String name;
        public final String gaze;
        public final String voice;

        private Ore(String mark, int price, String name, String gaze, String voice) {
            this.mark = mark;
            this.price = price;
            this.name = name;
            this.gaze = gaze;
            this.voice = voice;
        }

        boolean always() {
            return this == DIAMOND || this == EMERALD;
        }
    }

    public record Display(BlockPos where, Vec3d point, Identifier kind, Set<String> need, Map<String, String> word, long whenName, String gaze, String voice, Vec3d fromWhere) {
    }

    public record Meeting(Manner how, Identifier kind, String mark, Entity mob, Set<String> exists, Set<String> need) {
        public Meeting(Manner how, Identifier kind, String mark, Entity mob) {
            this(how, kind, mark, mob, Set.of(), Set.of());
        }
    }

    private record DugOut(BlockPos where, long whenName) {
    }

    public static enum Manner {
        FIRST,
        STANDS,
        RECALL;

    }
}

