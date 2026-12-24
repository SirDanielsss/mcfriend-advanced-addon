package net.donila.friend.task;

import net.donila.friend.platform.Platform;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.Map.Entry;
import net.donila.friend.McFriend;
import net.donila.friend.diary.Where;
import net.donila.friend.drop.Drops;
import net.donila.friend.drop.Toss;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.skills.OpenSkills;
import net.donila.friend.talk.Lines;
import net.donila.friend.talk.Remark;
import net.minecraft.core.BlockPos;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.ClipContext.Block;
import net.minecraft.world.level.ClipContext.Fluid;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult.Type;
import net.minecraft.world.phys.Vec3;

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
    private final Map<Underground.Ore, Long> namedIn = new EnumMap<>(Underground.Ore.class);
    private final Set<Underground.Ore> named3 = EnumSet.noneOf(Underground.Ore.class);
    private final Set<BlockPos> named2 = new HashSet<>();
    private final Set<BlockPos> youBreaks2 = new HashSet<>();
    static final int ORE_VEIN_FAR = 8;
    static final int ORE_VEIN_BLOCK = 64;
    static final long LAVA_TIME_N_IN = 1200L;
    private long lavaIn = -1200L;
    private long manyIn = -2400L;
    private Underground.Display wait2;
    public static volatile boolean lastLavaUnder;
    static final double DROPPED_ITEM = 10.0;
    static final long REMEMBERS_DIGGING_OUT = 6000L;
    static final long UP = 40L;
    private final List<Underground.DugOut> diggingOut = new ArrayList<>();
    private ItemEntity droppedItem;
    private final Set<UUID> cannotReach = new HashSet<>();
    private final Map<Item, Integer> your2 = new LinkedHashMap<>();
    private long youUpWith = -1L;
    static final double FROM_GIVE_SEARCH = 64.0;
    private final Map<UUID, Long> listen2 = new HashMap<>();
    static final long LISTEN_TIME_N_IN = 400L;
    private long listenIn = -400L;
    static final double BEHIND_WALL = 8.0;
    static final int MANY_ANGRY = 3;
    private Mob listen3;
    static final double NAMED = 0.6666666666666666;
    static final long DARK_TIME_N_IN = 1800L;
    static final double DARK_NEAREST = 16.0;
    static final long DARK_REMEMBERS = 6000L;
    private final Map<String, Long> darkKind = new HashMap<>();
    private final Map<UUID, Long> darkAboutIt = new HashMap<>();
    private Vec3 youWhere;
    private Vec3 youWent = Vec3.ZERO;
    static final double GO = 0.4;
    static final double BEAST_FAR = 12.0;
    static final long CALM = 100L;
    private Underground.Meeting met;
    private final Map<ResourceLocation, String> recall = new LinkedHashMap<>();
    private long angryWaitIn = -4611686018427387904L;
    static final long LANDMARK_TIME_N_IN = 2400L;
    static final long GRAVEL_TIME_N_IN = 1200L;
    static final int DRIPPED_FAR = 8;
    static final int LAVA_LISTEN = 8;
    private final Map<String, Long> landmarkIn = new HashMap<>();
    private final Set<BlockPos> drippedWhere = new HashSet<>();
    static final double UP_WITH = 3.0;
    static final double DOWN_TO = -2.0;
    static final double UNDER_FEET = 4.0;

    public static Underground.Ore ore(BlockState state) {
        if (state.is(BlockTags.COAL_ORES)) {
            return Underground.Ore.COAL;
        } else if (state.is(BlockTags.IRON_ORES)) {
            return Underground.Ore.IRON;
        } else if (state.is(BlockTags.REDSTONE_ORES)) {
            return Underground.Ore.RED;
        } else if (state.is(BlockTags.LAPIS_ORES)) {
            return Underground.Ore.LAPIS;
        } else if (state.is(BlockTags.GOLD_ORES)) {
            return Underground.Ore.GOLD;
        } else if (state.is(BlockTags.EMERALD_ORES)) {
            return Underground.Ore.EMERALD;
        } else {
            return state.is(BlockTags.DIAMOND_ORES) ? Underground.Ore.DIAMOND : null;
        }
    }

    public Underground.Display wait2() {
        return this.wait2;
    }

    public Underground.Display take2() {
        Underground.Display p = this.wait2;
        this.wait2 = null;
        return p;
    }

    public boolean showFit(BoryaEntity who, double offFromPlace2) {
        Underground.Display p = this.wait2;
        if (p == null) {
            return false;
        } else {
            boolean MANY = p.need().contains("много");
            if (!MANY && ore(who.level().getBlockState(p.where())) == null) {
                McFriend.LOGGER.info("Боря: под землёй — руды {} уже нет, молчу про неё", p.where().toShortString());
                this.wait2 = null;
                return false;
            } else if (p.fromWhere() != null && who.position().distanceTo(p.fromWhere()) > offFromPlace2) {
                McFriend.LOGGER
                    .info("Боря: под землёй — ушёл от места, где заметил руду {}, дальше {} бл, молчу про неё", p.where().toShortString(), (int)offFromPlace2);
                this.wait2 = null;
                return false;
            } else {
                return true;
            }
        }
    }

    public Underground.Display takeNow(BoryaEntity who) {
        Underground.Display p = this.take2();
        if (p != null && !p.need().contains("много")) {
            Level world3 = who.level();
            BlockPos block = nearestInVein(world3, who, p.where());
            Map<String, String> word = new HashMap<>(p.word());
            if (word.containsKey("где")) {
                word.put("где", where(who, block));
            }

            return new Underground.Display(block, Vec3.atCenterOf(block), p.kind(), p.need(), Map.copyOf(word), p.whenName(), p.gaze(), p.voice(), p.fromWhere());
        } else {
            return p;
        }
    }

    static BlockPos nearestInVein(Level world3, BoryaEntity who, BlockPos where) {
        Underground.Ore which = ore(world3.getBlockState(where));
        if (which == null) {
            return where;
        }

        Vec3 eye2 = who.getEyePosition();
        BlockPos best = where;
        double nearest = Vec3.atCenterOf(where).distanceToSqr(eye2);
        int r = (int)Math.ceil(3.0);
        MutableBlockPos toward = new MutableBlockPos();

        for (int dx = -r; dx <= r; dx++) {
            for (int dy = -r; dy <= r; dy++) {
                for (int dz = -r; dz <= r; dz++) {
                    toward.set(where.getX() + dx, where.getY() + dy, where.getZ() + dz);
                    if (!(toward.distSqr(where) > 9.0) && ore(world3.getBlockState(toward)) == which) {
                        double d3 = Vec3.atCenterOf(toward).distanceToSqr(eye2);
                        if (d3 < nearest && saw2(world3, who, toward)) {
                            nearest = d3;
                            best = toward.immutable();
                        }
                    }
                }
            }
        }

        return best;
    }

    public static void underKey() {
        Platform.get().events().attackBlock((you, world3, hand, where, sides) -> {
            if (world3 instanceof ServerLevel server && !you.isSpectator()) {
                if (world3.getBlockState(where.above()).is(Blocks.GRAVEL)) {
                    for (BoryaEntity borya : server.getEntitiesOfClass(BoryaEntity.class, you.getBoundingBox().inflate(16.0))) {
                        borya.underGround().gravelAbove(borya, where.above());
                    }
                }

                Underground.Ore which = ore(world3.getBlockState(where));
                if (which != null) {
                    Set<BlockPos> oreVein = oreVein(world3, where, which);

                    for (BoryaEntity borya : server.getEntitiesOfClass(BoryaEntity.class, new AABB(where).inflate(18.0))) {
                        borya.underGround().youBreaks(borya, where, oreVein);
                    }
                }
            }

            return InteractionResult.PASS;
        });
        Platform.get().events().blockBroken((world3, you, where, what, block) -> {
            if (world3 instanceof ServerLevel server && !you.isSpectator()) {
                for (BoryaEntity borya : server.getEntitiesOfClass(BoryaEntity.class, you.getBoundingBox().inflate(16.0))) {
                    borya.underGround().youBroke(borya, you, where);
                    borya.underGround().youDiggingOut(server, where, what);
                }
            }
        });
    }

    void youBreaks(BoryaEntity who, BlockPos where, Set<BlockPos> oreVein) {
        this.youBreaks2.addAll(oreVein);
        Underground.Display p = this.wait2;
        if (p != null && !p.need().contains("много") && oreVein.stream().anyMatch(b -> b.distSqr(p.where()) <= 9.0)) {
            this.wait2 = null;
            McFriend.LOGGER.info("Боря: под землёй — ты начал ломать руду {}, молчу про неё", where.toShortString());
        }
    }

    boolean lavaShow(ServerLevel world3, BoryaEntity who, BlockPos where, Pickaxe.Decision which) {
        long now2 = world3.getGameTime();
        Underground.Ore rl = ore(world3.getBlockState(where));
        if (rl != null
            && this.wait2 == null
            && now2 - this.lavaIn >= 1200L
            && !this.named2.stream().anyMatch(n2 -> n2.distSqr(where) <= 9.0)
            && you(who) != null) {
            this.wait2 = new Underground.Display(
                where.immutable(),
                Vec3.atCenterOf(where),
                which == Pickaxe.Decision.LAVA_BY ? Lines.MINE_LAVA_BY : Lines.MINE_LAVA_BEHIND,
                lavaMark(world3, which, where),
                Map.of("где", where(who, where), "руда", rl.name),
                now2,
                null,
                null,
                who.position()
            );
            this.named(now2, rl, where);
            this.lavaIn = now2;
            McFriend.LOGGER
                .info(
                    "Боря: под землёй — {} в {}, а у неё лава ({}): не трогаю, говорю сразу",
                    new Object[]{rl.mark, where.toShortString(), which == Pickaxe.Decision.LAVA_BY ? "видна" : "за камнем"}
                );
            return true;
        } else {
            return false;
        }
    }

    static Set<String> lavaMark(ServerLevel world3, Pickaxe.Decision which, BlockPos where) {
        boolean under = which == Pickaxe.Decision.LAVA_BY && Pickaxe.oreVeinAboveLava(world3, where);
        lastLavaUnder = under;
        McFriend.LOGGER.info("Боря: под землёй — лава у жилы {}: {}", where.toShortString(), under ? "под ней" : "сбоку");
        return under ? Set.of("под") : Set.of();
    }

    boolean youBreaksOreVein(BlockPos where) {
        return this.youBreaks2.stream().anyMatch(n2 -> n2.distSqr(where) <= 9.0);
    }

    static Set<BlockPos> oreVein(Level world3, BlockPos where, Underground.Ore which) {
        Set<BlockPos> oreVein = new HashSet<>();
        ArrayDeque<BlockPos> queue = new ArrayDeque<>();
        oreVein.add(where.immutable());
        queue.add(where.immutable());
        int r = (int)Math.ceil(3.0);

        while (!queue.isEmpty() && oreVein.size() < 64) {
            BlockPos b = queue.poll();

            for (int dx = -r; dx <= r; dx++) {
                for (int dy = -r; dy <= r; dy++) {
                    for (int dz = -r; dz <= r; dz++) {
                        BlockPos toward = b.offset(dx, dy, dz);
                        if (!(toward.distSqr(b) > 9.0) && !(toward.distSqr(where) > 64.0) && !oreVein.contains(toward) && ore(world3.getBlockState(toward)) == which
                            )
                         {
                            oreVein.add(toward);
                            queue.add(toward);
                        }
                    }
                }
            }
        }

        return oreVein;
    }

    void youBroke(BoryaEntity who, Player you, BlockPos where) {
        if (free(who) && Cramped.underGround(who.level(), who.blockPosition())) {
            Level world3 = who.level();
            Vec3 eye2 = who.getEyePosition();
            BlockPos best = null;
            Underground.Ore which = null;

            for (Direction d : Direction.values()) {
                BlockPos toward = where.relative(d);
                Underground.Ore r2 = ore(world3.getBlockState(toward));
                if (r2 != null && (which == null || which.price < r2.price) && !(Vec3.atCenterOf(toward).distanceTo(eye2) > 16.0) && saw2(world3, who, toward)) {
                    best = toward;
                    which = r2;
                }
            }

            if (best != null && !who.pickaxe().myOreVein(best) && this.mayNamed(world3.getGameTime(), which, best)) {
                Set<String> need = Set.of(which.mark);
                Set<String> exists = this.named3.contains(which) ? Set.of(which.mark, "снова") : Set.of(which.mark);
                who.lookForNowSay(Vec3.atCenterOf(best), this);
                if (Remark.say2(who, Lines.MINE_OPENED, this, exists, need)) {
                    this.named(world3.getGameTime(), which, best);
                    who.pickaxe().show(who, best, which);
                    McFriend.LOGGER.info("Боря: под землёй — ты вскрыл руду: {} в {}", which.mark, best.toShortString());
                }
            }
        }
    }

    public void tick(BoryaEntity who) {
        if (who.level() instanceof ServerLevel world3) {
            if (who.tickCount % 10 == 0) {
                this.searchDroppedItem(world3, who);
                this.trackUp(world3, who);
            }

            if (who.tickCount % 10 == 0) {
                this.trackBehindByYou(who);
            }

            if (who.tickCount % 20 == 0) {
                this.alive(world3, who);
                this.darkNearest(who);
            }

            if (who.tickCount % 40 == 0) {
                this.landmark2(world3, who);
                if (this.wait2 != null && world3.getGameTime() - this.wait2.whenName() > 600L) {
                    this.wait2 = null;
                }

                this.named2.removeIf(toward -> toward.distSqr(who.blockPosition()) > 4096.0);
                this.youBreaks2.removeIf(toward -> toward.distSqr(who.blockPosition()) > 4096.0);
                if (this.wait2 == null && this.met == null && !who.building22().existsMet() && free(who) && Cramped.underGround(world3, who.blockPosition())) {
                    Player you = world3.getNearestPlayer(
                        who.getX(), who.getY(), who.getZ(), 16.0, who2 -> EntitySelector.NO_SPECTATORS.test(who2) && who2.isAlive()
                    );
                    if (you != null) {
                        this.inspects(world3, who);
                    }
                }
            }
        }
    }

    private void inspects(ServerLevel world3, BoryaEntity who) {
        Vec3 eye2 = who.getEyePosition();
        BlockPos center = BlockPos.containing(eye2);
        int r = 16;
        List<BlockPos> saw22 = new ArrayList<>();
        MutableBlockPos toward = new MutableBlockPos();

        for (int dx = -r; dx <= r; dx++) {
            for (int dy = -r; dy <= r; dy++) {
                for (int dz = -r; dz <= r; dz++) {
                    if (dx * dx + dy * dy + dz * dz <= r * r) {
                        toward.set(center.getX() + dx, center.getY() + dy, center.getZ() + dz);
                        if (ore(world3.getBlockState(toward)) != null && saw2(world3, who, toward)) {
                            saw22.add(toward.immutable());
                        }
                    }
                }
            }
        }

        if (!saw22.isEmpty()) {
            saw22.sort(Comparator.comparingDouble(r2 -> Vec3.atCenterOf(r2).distanceToSqr(eye2)));
            List<BlockPos> oreVein = new ArrayList<>();

            for (BlockPos r2 : saw22) {
                if (oreVein.stream().noneMatch(emph -> emph.distSqr(r2) <= 9.0)) {
                    oreVein.add(r2);
                }
            }

            oreVein.removeIf(emph -> this.named2.stream().anyMatch(n2 -> n2.distSqr(emph) <= 9.0));
            oreVein.removeIf(emph -> this.youBreaks2.stream().anyMatch(n2 -> n2.distSqr(emph) <= 9.0));
            Player youInMine = Pickaxe.you(world3, who, 64.0);
            Map<BlockPos, Pickaxe.Decision> decision = new HashMap<>();
            oreVein.removeIf(emph -> {
                Pickaxe.Decision r2 = Pickaxe.inPlaceShow(world3, who, youInMine, emph);
                if (r2 != null) {
                    decision.put(emph, r2);
                }

                return r2 == Pickaxe.Decision.WILL_GET || r2 == Pickaxe.Decision.SILENT;
            });
            if (!oreVein.isEmpty()) {
                long now2 = world3.getGameTime();
                if (now2 - this.lavaIn >= 1200L) {
                    BlockPos byLava = null;
                    Pickaxe.Decision which = null;

                    for (BlockPos emph : oreVein) {
                        Pickaxe.Decision r2 = decision.get(emph);
                        if ((r2 == Pickaxe.Decision.LAVA_BY || r2 == Pickaxe.Decision.LAVA_BEHIND)
                            && (byLava == null || Vec3.atCenterOf(emph).distanceToSqr(eye2) < Vec3.atCenterOf(byLava).distanceToSqr(eye2))) {
                            byLava = emph;
                            which = r2;
                        }
                    }

                    Underground.Ore rl = byLava == null ? null : ore(world3.getBlockState(byLava));
                    if (rl != null) {
                        this.wait2 = new Underground.Display(
                            byLava,
                            Vec3.atCenterOf(byLava),
                            which == Pickaxe.Decision.LAVA_BY ? Lines.MINE_LAVA_BY : Lines.MINE_LAVA_BEHIND,
                            lavaMark(world3, which, byLava),
                            Map.of("где", where(who, byLava), "руда", rl.name),
                            now2,
                            null,
                            null,
                            who.position()
                        );
                        this.named(now2, rl, byLava);
                        this.lavaIn = now2;
                        McFriend.LOGGER
                            .info(
                                "Боря: под землёй — {} в {}, а у неё лава ({}): не трогаю",
                                new Object[]{rl.mark, byLava.toShortString(), which == Pickaxe.Decision.LAVA_BY ? "видна" : "за камнем"}
                            );
                        return;
                    }
                }

                if (oreVein.size() >= 3 && now2 - this.manyIn >= 2400L) {
                    BlockPos nearest2 = nearest2(oreVein, eye2);
                    this.wait2 = new Underground.Display(
                        nearest2, Vec3.atCenterOf(nearest2), Lines.MINE_NOTICED, Set.of("много"), Map.of(), now2, null, null, who.position()
                    );
                    this.manyIn = now2;
                    this.named2.addAll(oreVein);
                } else {
                    BlockPos best = null;
                    Underground.Ore which = null;

                    for (BlockPos emph : oreVein) {
                        Underground.Ore r2 = ore(world3.getBlockState(emph));
                        if (r2 != null && (which == null || which.price < r2.price)) {
                            best = emph;
                            which = r2;
                        }
                    }

                    boolean otherNearby = saw22.stream().anyMatch(r2 -> ore(world3.getBlockState(r2)) != Underground.Ore.COAL);
                    if (which != null
                        && (which != Underground.Ore.COAL || oreVein.size() <= 1 && !otherNearby)
                        && !who.pickaxe().myOreVein(best)
                        && this.mayNamed(now2, which, best)) {
                        Pickaxe.Decision decision2 = decision.get(best);
                        if (decision2 != Pickaxe.Decision.LAVA_BY && decision2 != Pickaxe.Decision.LAVA_BEHIND) {
                            BlockState howExists = world3.getBlockState(best);
                            if (!Pickaxe.wasWould(who, howExists) || !hintNow && who.getRandom().nextInt(5) != 0) {
                                if (dark(world3, best)) {
                                    this.wait2 = new Underground.Display(
                                        best,
                                        Vec3.atCenterOf(best),
                                        Lines.MINE_NOTICED,
                                        Set.of("в темноте"),
                                        Map.of("где", where(who, best), "руда", which.name),
                                        now2,
                                        which.gaze,
                                        which.voice,
                                        who.position()
                                    );
                                } else {
                                    this.wait2 = new Underground.Display(
                                        best,
                                        Vec3.atCenterOf(best),
                                        Lines.MINE_NOTICED,
                                        Set.of(which.mark),
                                        Map.of("где", where(who, best)),
                                        now2,
                                        null,
                                        null,
                                        who.position()
                                    );
                                }

                                this.named(now2, which, best);
                                McFriend.LOGGER
                                    .info("Боря: под землёй — заметил руду: {} в {}, жил {}", new Object[]{which.mark, best.toShortString(), oreVein.size()});
                            } else {
                                hintNow = false;
                                this.wait2 = new Underground.Display(
                                    best,
                                    Vec3.atCenterOf(best),
                                    Lines.MINE_NOT_TAKE2,
                                    Set.of(),
                                    Map.of("где", where(who, best), "руда", which.name, "кирка", Pickaxe.whichNeed(howExists)),
                                    now2,
                                    null,
                                    null,
                                    who.position()
                                );
                                this.named(now2, which, best);
                                McFriend.LOGGER
                                    .info(
                                        "Боря: под землёй — {} в {}: была бы у меня {}",
                                        new Object[]{which.mark, best.toShortString(), Pickaxe.whichNeed(howExists)}
                                    );
                            }
                        } else {
                            this.wait2 = new Underground.Display(
                                best,
                                Vec3.atCenterOf(best),
                                decision2 == Pickaxe.Decision.LAVA_BY ? Lines.MINE_LAVA_BY : Lines.MINE_LAVA_BEHIND,
                                lavaMark(world3, decision2, best),
                                Map.of("где", where(who, best), "руда", which.name),
                                now2,
                                null,
                                null,
                                who.position()
                            );
                            this.named(now2, which, best);
                            McFriend.LOGGER
                                .info(
                                    "Боря: под землёй — {} в {}, а у неё лава ({}): не трогаю",
                                    new Object[]{which.mark, best.toShortString(), decision2 == Pickaxe.Decision.LAVA_BY ? "видна" : "за камнем"}
                                );
                        }
                    }
                }
            }
        }
    }

    private boolean mayNamed(long now2, Underground.Ore which, BlockPos where) {
        if (this.named2.stream().anyMatch(n2 -> n2.distSqr(where) <= 9.0)) {
            return false;
        }

        if (which.always()) {
            return true;
        }

        Long was = this.namedIn.get(which);
        return was == null || now2 - was >= (which == Underground.Ore.COAL ? 3600L : 2400L);
    }

    private void named(long now2, Underground.Ore which, BlockPos where) {
        this.namedIn.put(which, now2);
        this.named3.add(which);
        this.named2.add(where);
    }

    void cannotReach(ItemEntity e) {
        if (this.cannotReach.size() > 64) {
            this.cannotReach.clear();
        }

        this.cannotReach.add(e.getUUID());
    }

    static boolean ore2(ItemStack s) {
        return !s.is(Items.COAL)
                && !s.is(Items.RAW_IRON)
                && !s.is(Items.RAW_GOLD)
                && !s.is(Items.REDSTONE)
                && !s.is(Items.LAPIS_LAZULI)
                && !s.is(Items.EMERALD)
                && !s.is(Items.DIAMOND)
            ? s.getItem() instanceof BlockItem block && ore(block.getBlock().defaultBlockState()) != null
            : true;
    }

    void youDiggingOut(ServerLevel world3, BlockPos where, BlockState what) {
        if (ore(what) != null) {
            this.diggingOut.add(new Underground.DugOut(where.immutable(), world3.getGameTime()));

            while (this.diggingOut.size() > 64) {
                this.diggingOut.remove(0);
            }
        }
    }

    public ItemEntity droppedItem() {
        return this.droppedItem != null && this.droppedItem.isAlive() ? this.droppedItem : null;
    }

    private boolean fromDiggingOut(ItemEntity e) {
        for (Underground.DugOut in : this.diggingOut) {
            double dx = e.getX() - (in.where().getX() + 0.5);
            double dz = e.getZ() - (in.where().getZ() + 0.5);
            double dy = e.getY() - in.where().getY();
            if (dx * dx + dz * dz <= 6.25 && dy >= -3.0 && dy <= 1.5) {
                return true;
            }
        }

        return false;
    }

    private void searchDroppedItem(ServerLevel world3, BoryaEntity who) {
        long now2 = world3.getGameTime();
        this.diggingOut.removeIf(in -> now2 - in.whenName() > 6000L);
        this.droppedItem = null;
        if (!this.diggingOut.isEmpty() && free(who) && Cramped.underGround(world3, who.blockPosition())) {
            Player you = world3.getNearestPlayer(
                who.getX(), who.getY(), who.getZ(), 16.0, who2 -> EntitySelector.NO_SPECTATORS.test(who2) && who2.isAlive()
            );
            if (you != null) {
                ItemEntity best = null;

                for (ItemEntity e : world3.getEntitiesOfClass(
                    ItemEntity.class, who.getBoundingBox().inflate(16.0), ex -> ex.isAlive() && ex.getOwner() == null && ore2(ex.getItem())
                )) {
                    if (!(e.distanceTo(you) < 10.0)
                        && !this.cannotReach.contains(e.getUUID())
                        && Pickup.lying(e)
                        && this.fromDiggingOut(e)
                        && sawThing(world3, who, e)
                        && (best == null || e.distanceToSqr(who) < best.distanceToSqr(who))) {
                        best = e;
                    }
                }

                this.droppedItem = best;
            }
        }
    }

    private static boolean sawThing(Level world3, BoryaEntity who, ItemEntity e) {
        Vec3 thing2 = e.position().add(0.0, 0.2, 0.0);
        return world3.clip(new ClipContext(who.getEyePosition(), thing2, Block.COLLIDER, Fluid.NONE, who)).getType() == Type.MISS;
    }

    public void pickedUp(BoryaEntity who, Drops.Taken take) {
        if (take.from() == null && ore2(take.what()) && who.tasks().current() instanceof PicksUpOre) {
            this.your2.merge(take.what().getItem(), take.what().getCount(), Integer::sum);
            McFriend.LOGGER.info("Боря: под землёй — подобрал твою руду: {} ×{}, отдам на выходе", take.what().getHoverName().getString(), take.what().getCount());
        }
    }

    public int your(Item what) {
        return this.your2.getOrDefault(what, 0);
    }

    public boolean existsYour() {
        return !this.your2.isEmpty();
    }

    static Player youForOre(BoryaEntity who) {
        return who.level().getNearestPlayer(who.getX(), who.getY(), who.getZ(), 64.0, who2 -> EntitySelector.NO_SPECTATORS.test(who2) && who2.isAlive());
    }

    private void trackUp(ServerLevel world3, BoryaEntity who) {
        Player you = this.your2.isEmpty() ? null : youForOre(who);
        if (you != null && !Cramped.underGround(world3, you.blockPosition()) && !Where.inMine(world3, you.blockPosition())) {
            if (this.youUpWith < 0L) {
                this.youUpWith = world3.getGameTime();
            }
        } else {
            this.youUpWith = -1L;
        }
    }

    public boolean timeToFromGive(BoryaEntity who) {
        return !this.your2.isEmpty() && this.youUpWith >= 0L && who.level().getGameTime() - this.youUpWith >= 40L && youForOre(who) != null;
    }

    int fromGive(BoryaEntity who, Player you) {
        int throwName = 0;

        for (Entry<Item, Integer> e : this.your2.entrySet()) {
            int remained = e.getValue();

            while (remained > 0) {
                ItemStack take = Toss.take(who.bag(), new ItemStack((ItemLike)e.getKey()), Math.min(remained, e.getKey().getDefaultMaxStackSize()));
                if (take.isEmpty()) {
                    break;
                }

                remained -= take.getCount();
                throwName += take.getCount();
                Toss.toss(who, take, you.position());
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

    public void save(CompoundTag tag) {
        ListTag list2 = new ListTag();

        for (Entry<Item, Integer> e : this.your2.entrySet()) {
            CompoundTag tr = new CompoundTag();
            tr.putString("id", BuiltInRegistries.ITEM.getKey(e.getKey()).toString());
            tr.putInt("n", e.getValue());
            list2.add(tr);
        }

        tag.put("ШахтаТвояРуда", list2);
        CompoundTag recall = new CompoundTag();

        for (Entry<ResourceLocation, String> e : this.recall.entrySet()) {
            recall.putString(e.getKey().toString(), e.getValue());
        }

        tag.put("ШахтаВспомнить", recall);
        CompoundTag darkness = new CompoundTag();

        for (Entry<String, Long> e : this.darkKind.entrySet()) {
            darkness.putLong(e.getKey(), e.getValue());
        }

        tag.put("ШахтаТемнота", darkness);
    }

    public void load(CompoundTag tag) {
        this.darkKind.clear();
        CompoundTag darkness = tag.getCompound("ШахтаТемнота");

        for (String kind : darkness.getAllKeys()) {
            this.darkKind.put(kind, darkness.getLong(kind));
        }

        this.recall.clear();
        CompoundTag recall = tag.getCompound("ШахтаВспомнить");

        for (String key : recall.getAllKeys()) {
            ResourceLocation kind = ResourceLocation.tryParse(key);
            if (kind != null) {
                this.recall.put(kind, recall.getString(key));
            }
        }

        this.your2.clear();

        for (Tag tr : tag.getList("ШахтаТвояРуда", 10)) {
            CompoundTag toward = (CompoundTag)tr;
            ResourceLocation id = ResourceLocation.tryParse(toward.getString("id"));
            if (id != null && BuiltInRegistries.ITEM.containsKey(id) && toward.getInt("n") > 0) {
                this.your2.merge((Item)BuiltInRegistries.ITEM.get(id), toward.getInt("n"), Integer::sum);
            }
        }
    }

    static Player you(BoryaEntity who) {
        return who.level().getNearestPlayer(who.getX(), who.getY(), who.getZ(), 16.0, who2 -> EntitySelector.NO_SPECTATORS.test(who2) && who2.isAlive());
    }

    public static boolean listenSelf(BoryaEntity who) {
        return Cramped.underGround(who.level(), who.blockPosition()) && you(who) != null;
    }

    public Mob heard(BoryaEntity who) {
        if (who.level() instanceof ServerLevel world3 && world3.getGameTime() - this.listenIn >= 400L && free(who) && listenSelf(who) && !who.bubble().say()) {
            long now2 = world3.getGameTime();
            this.listen2.values().removeIf(whenName -> now2 - whenName > 600L);
            this.darkAboutIt.values().removeIf(whenName -> now2 - whenName > 6000L);
            this.listen3 = who.enemy().listenUnseen2(who, m -> !this.listen2.containsKey(m.getUUID()) && !this.darkAboutIt.containsKey(m.getUUID()));
            return this.listen3;
        } else {
            return null;
        }
    }

    Mob takeHeard() {
        Mob m = this.listen3;
        this.listen3 = null;
        return m != null && m.isAlive() ? m : null;
    }

    void listen(BoryaEntity who, Mob m) {
        long now2 = who.level().getGameTime();
        this.listen2.put(m.getUUID(), now2);
        this.listenIn = now2;
    }

    static boolean notAfraid(BoryaEntity who, Mob m) {
        boolean fightHim = (Fight.always || OpenSkills.fight()) && !who.getTags().contains("mcfriend.без_драки");
        return fightHim && Confidence.canManage(who, m);
    }

    static String whoThis(Mob m) {
        Set<String> aboutIt = Enemies.aboutIt(m);
        if (aboutIt.contains("утопленник")) {
            return "утопленник";
        }

        for (String toward : List.of("зомби", "скелет", "паук")) {
            if (aboutIt.contains(toward)) {
                return toward;
            }
        }

        return null;
    }

    static boolean sayAboutItAngry(BoryaEntity who, Mob m, Object whose, boolean inDark, boolean notAfraid) {
        if (m.getType() == EntityType.WARDEN) {
            return false;
        }

        Set<String> exists = new HashSet<>();
        Set<String> need = new HashSet<>();
        String who2 = whoThis(m);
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

            if (m.distanceTo(who) <= 8.0) {
                exists.add("за стеной");
            }
        }

        ResourceLocation kind = notAfraid ? Lines.MINE_LISTEN_NOT_AFRAID : Lines.MINE_LISTEN_AFRAID;
        if (who2 != null && who.getRandom().nextDouble() < 0.6666666666666666) {
            Set<String> withHim = new HashSet<>(need);
            withHim.add(who2);
            if (Lines.withMark(kind, withHim)) {
                exists.add(who2);
                need = withHim;
            }
        }

        who.lookForNowSay(m.getEyePosition(), whose);
        return Remark.say2(who, kind, whose, exists, need);
    }

    static boolean inDark(BoryaEntity who, Mob m) {
        return m != null && listenSelf(who) && darkIn(who.level(), BlockPos.containing(m.getEyePosition()));
    }

    static boolean inDarkWillSay(BoryaEntity who, Mob m, Object whose) {
        return inDark(who, m) && who.underGround().warned2(who, m, whose);
    }

    public void willSayAboutIt(Mob m) {
        this.darkAboutIt.put(m.getUUID(), m.level().getGameTime());
    }

    boolean warned2(BoryaEntity who, Mob m, Object whose) {
        long now2 = who.level().getGameTime();
        this.darkAboutIt.values().removeIf(whenName -> now2 - whenName > 6000L);
        if (this.darkAboutIt.containsKey(m.getUUID())) {
            return false;
        }

        double far = toYouAll(who, m);
        String kind = kindAngry(m);
        if (far > 16.0) {
            McFriend.LOGGER
                .info(
                    "Боря: под землёй вижу злого в темноте — {} в {} бл, дальше {}: молчу, подойдёт — скажу",
                    new Object[]{kind, String.format(Locale.ROOT, "%.1f", far), 16}
                );
            return false;
        }

        Long was = this.darkKind.get(kind);
        if (was != null && now2 - was < 1800L) {
            this.darkAboutIt.put(m.getUUID(), now2);
            McFriend.LOGGER
                .info(
                    "Боря: под землёй вижу злого в темноте — {} в {} бл: про {} говорил {} с назад, молчу",
                    new Object[]{kind, String.format(Locale.ROOT, "%.1f", far), kind, (now2 - was) / 20L}
                );
            return false;
        }

        boolean notAfraid = notAfraid(who, m);
        if (!sayAboutItAngry(who, m, whose, true, notAfraid)) {
            return false;
        }

        this.darkAboutIt.put(m.getUUID(), now2);
        this.darkKind.put(kind, now2);
        McFriend.LOGGER
            .info(
                "Боря: под землёй вижу злого в темноте, тебе не видно — {} в {} бл, {}",
                new Object[]{kind, String.format(Locale.ROOT, "%.1f", far), notAfraid ? "не боюсь" : "тревожно"}
            );
        return true;
    }

    long aboutItKindEarly(BoryaEntity who, Mob m) {
        Long was = this.darkKind.get(kindAngry(m));
        long now2 = who.level().getGameTime();
        return was != null && now2 - was < 1800L ? (now2 - was) / 20L : -1L;
    }

    void aboutItKindWillSay(BoryaEntity who, Mob m) {
        this.darkKind.put(kindAngry(m), who.level().getGameTime());
    }

    private static double toYouAll(BoryaEntity who, Mob m) {
        Player you = you(who);
        return Math.min(m.distanceTo(who), you == null ? Double.MAX_VALUE : m.distanceTo(you));
    }

    static String kindAngry(Mob m) {
        String who2 = whoThis(m);
        if (who2 != null) {
            return who2;
        }

        String group = Enemies.group(m);
        return group != null ? group : BuiltInRegistries.ENTITY_TYPE.getKey(m.getType()).getPath();
    }

    private void darkNearest(BoryaEntity who) {
        if (listenSelf(who) && !who.bubble().say() && !who.isSleeping() && !who.inFaint() && !who.perished()) {
            Enemies enemy = who.enemy();

            for (Mob m : enemy.angry2()) {
                if (m.isAlive()
                    && enemy.noticed2(m)
                    && enemy.saw2(m)
                    && !this.darkAboutIt.containsKey(m.getUUID())
                    && toYouAll(who, m) <= 16.0
                    && inDark(who, m)
                    && this.warned2(who, m, this)) {
                    return;
                }
            }
        }
    }

    private void trackBehindByYou(BoryaEntity who) {
        Player you = you(who);
        if (you == null) {
            this.youWhere = null;
            this.youWent = Vec3.ZERO;
        } else {
            Vec3 where = you.position();
            this.youWent = this.youWhere == null ? Vec3.ZERO : new Vec3(where.x - this.youWhere.x, 0.0, where.z - this.youWhere.z);
            this.youWhere = where;
        }
    }

    boolean youGoToward(Mob m) {
        if (this.youWhere != null && !(this.youWent.length() < 0.4)) {
            Vec3 toward = new Vec3(m.getX() - this.youWhere.x, 0.0, m.getZ() - this.youWhere.z);
            return toward.length() > 0.01 && this.youWent.dot(toward) / (this.youWent.length() * toward.length()) >= 0.5;
        } else {
            return false;
        }
    }

    public static boolean firstLeftBehind(BoryaEntity who, Entity beast) {
        return beast != null && Cramped.underGround(who.level(), who.blockPosition()) && Lines.know(beast) && who.met().met2(Lines.name(beast)) == 0;
    }

    public Underground.Meeting met() {
        return this.met;
    }

    Underground.Meeting takeMet() {
        Underground.Meeting in = this.met;
        this.met = null;
        return in;
    }

    void interrupted(ResourceLocation kind, String mark) {
        this.recall.put(kind, mark);
        McFriend.LOGGER.info("Боря: под землёй — первую встречу ({}) перебили, вспомню, когда будет спокойно", kind.getPath());
    }

    void tookPlace(ResourceLocation kind) {
        this.recall.remove(kind);
    }

    static String markRecall(ResourceLocation kind) {
        return switch (kind.getPath()) {
            case "bat" -> "летучая мышь";
            case "glow_squid" -> "спрут";
            case "axolotl" -> "аксолотль";
            default -> "общее";
        };
    }

    static ResourceLocation cave(Level world3, BlockPos where) {
        Holder<Biome> biome = world3.getBiome(where);
        if (biome.is(Biomes.LUSH_CAVES)) {
            return Lines.MINE_LUSH;
        } else {
            return biome.is(Biomes.DRIPSTONE_CAVES) ? Lines.MINE_KARST : null;
        }
    }

    static Entity sawBeast(ServerLevel world3, BoryaEntity who) {
        Entity nearest2 = null;
        Entity nearest2NewName = null;
        double nearest = Double.MAX_VALUE;
        double nearestNewName = Double.MAX_VALUE;

        for (Mob m : world3.getEntitiesOfClass(
            Mob.class, who.getBoundingBox().inflate(12.0), mX -> mX.isAlive() && !(mX instanceof Enemy) && Lines.know(mX)
        )) {
            double far = m.distanceToSqr(who);
            if (!(far > 144.0) && (!(far >= nearest) || !(far >= nearestNewName)) && sawHis(world3, who, m)) {
                if (who.met().met2(Lines.name(m)) == 0 && far < nearestNewName) {
                    nearestNewName = far;
                    nearest2NewName = m;
                }

                if (far < nearest) {
                    nearest = far;
                    nearest2 = m;
                }
            }
        }

        return nearest2NewName != null ? nearest2NewName : nearest2;
    }

    static boolean sawHis(Level world3, BoryaEntity who, Entity who2) {
        Vec3 eye2 = who.getEyePosition();
        AABB box = who2.getBoundingBox();
        Vec3 middle = box.getCenter();

        for (Vec3 point : List.of(middle, new Vec3(middle.x, box.maxY - 0.05, middle.z), who2.getEyePosition())) {
            if (world3.clip(new ClipContext(eye2, point, Block.COLLIDER, Fluid.NONE, who)).getType() == Type.MISS) {
                return true;
            }
        }

        return false;
    }

    private static boolean sawStill(ServerLevel world3, BoryaEntity who, ResourceLocation kind) {
        if (!Lines.MINE_LUSH.equals(kind) && !Lines.MINE_KARST.equals(kind)) {
            for (Mob m : world3.getEntitiesOfClass(Mob.class, who.getBoundingBox().inflate(16.0), mX -> mX.isAlive() && kind.equals(Lines.name(mX)))) {
                if (sawHis(world3, who, m)) {
                    return true;
                }
            }

            return false;
        } else {
            return kind.equals(cave(world3, who.blockPosition()));
        }
    }

    private void alive(ServerLevel world3, BoryaEntity who) {
        this.met = null;
        if (free(who) && Cramped.underGround(world3, who.blockPosition()) && you(who) != null) {
            Mob angry = who.enemy().angryNearby(who, 16.0);
            if (angry != null) {
                if (world3.getGameTime() - this.angryWaitIn >= 100L) {
                    this.angryWaitIn = world3.getGameTime();
                    McFriend.LOGGER
                        .info(
                            "Боря: под землёй злой рядом — «впервые» подождёт ({} в {} бл)",
                            angry.getType().getDescription().getString(),
                            String.format(Locale.ROOT, "%.1f", angry.distanceTo(who))
                        );
                }
            } else {
                long now2 = world3.getGameTime();
                ResourceLocation cave = cave(world3, who.blockPosition());
                if (cave != null && who.met().met2(cave) == 0 && !LooksOver.goalsInCave(who, cave).isEmpty()) {
                    this.met = new Underground.Meeting(Underground.Manner.FIRST, cave, Lines.MINE_LUSH.equals(cave) ? "пышная" : "карстовая", null);
                } else {
                    Underground.Meeting place3 = who.building22().met(world3, who);
                    if (place3 != null) {
                        this.met = place3;
                    } else {
                        Entity beast = sawBeast(world3, who);
                        if (beast != null) {
                            ResourceLocation kind = Lines.name(beast);
                            if (who.met().met2(kind) == 0) {
                                this.met = new Underground.Meeting(Underground.Manner.FIRST, kind, markRecall(kind), beast);
                                return;
                            }

                            if (who.said().may(kind, now2) && !who.bubble().say()) {
                                if (Follow.onPrepMove(who)) {
                                    this.sayOnPrepMove(who, beast, kind);
                                    return;
                                }

                                if (who.tasks().current() instanceof Follow) {
                                    this.met = new Underground.Meeting(Underground.Manner.STANDS, kind, markRecall(kind), beast);
                                    return;
                                }
                            }
                        }

                        if (!this.recall.isEmpty() && who.enemy().quiet() >= 100L && !who.bubble().say()) {
                            for (Entry<ResourceLocation, String> e : this.recall.entrySet()) {
                                if (!sawStill(world3, who, e.getKey())) {
                                    this.met = new Underground.Meeting(Underground.Manner.RECALL, e.getKey(), e.getValue(), null);
                                    return;
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    private void sayOnPrepMove(BoryaEntity who, Entity beast, ResourceLocation kind) {
        Lines.Phrase phrase = Lines.aboutIt(beast, who.met(), who.getRandom());
        if (!phrase.empty()) {
            long now2 = who.level().getGameTime();
            who.said().willSay(kind, now2);
            who.met().met(kind);
            who.eyes().look(beast.getEyePosition());
            who.bubble().sayWithFaceSkin(phrase, who.tasks().current(), kind.getPath());
            McFriend.LOGGER.info("Боря: под землёй на ходу — {}: «{}»", kind.getPath(), phrase.text());
        }
    }

    private void landmark2(ServerLevel world3, BoryaEntity who) {
        if (free(who) && !who.bubble().say() && Cramped.underGround(world3, who.blockPosition()) && you(who) != null) {
            long now2 = world3.getGameTime();
            this.drippedWhere.removeIf(toward -> toward.distSqr(who.blockPosition()) > 4096.0);

            for (boolean lava : new boolean[]{true, false}) {
                String mark = lava ? "лава сверху" : "вода сверху";
                if (now2 - this.landmarkIn.getOrDefault(mark, -2400L) >= 2400L && (!lava || !lavaYouDatSaw(world3, who))) {
                    BlockPos CEILING = this.dripped(world3, who, lava);
                    if (CEILING != null) {
                        this.drippedWhere.add(CEILING);
                        this.sayLandmark(who, mark, new Vec3(CEILING.getX() + 0.5, CEILING.getY() - 0.05, CEILING.getZ() + 0.5));
                        return;
                    }
                }
            }

            if (now2 - this.landmarkIn.getOrDefault("лава звук", -2400L) >= 2400L && lavaBehindWall(world3, who) && !lavaYouDatSaw(world3, who)) {
                who.eyes().lookedAround2(who.getEyePosition().add(who.getLookAngle().scale(-4.0)), 30);
                this.sayLandmark(who, "лава звук", null);
            }
        }
    }

    private BlockPos dripped(ServerLevel world3, BoryaEntity who, boolean lava) {
        BlockPos ya = who.blockPosition();
        Vec3 eye2 = who.getEyePosition();
        BlockPos best2 = null;
        double nearest = Double.MAX_VALUE;

        for (int dx = -8; dx <= 8; dx++) {
            for (int dz = -8; dz <= 8; dz++) {
                for (int dy = 1; dy <= 8; dy++) {
                    BlockPos CEILING = ya.offset(dx, dy, dz);
                    if (!this.drippedWhere.contains(CEILING)) {
                        BlockState what = world3.getBlockState(CEILING);
                        if (!what.isAir() && what.getFluidState().isEmpty() && !what.is(BlockTags.IMPERMEABLE) && what.isCollisionShapeFullBlock(world3, CEILING)) {
                            FluidState liquid = world3.getFluidState(CEILING.above());
                            if (!liquid.isEmpty() && (lava ? liquid.is(FluidTags.LAVA) : liquid.is(FluidTags.WATER))) {
                                BlockState under = world3.getBlockState(CEILING.below());
                                if (under.getFluidState().isEmpty() && !under.isCollisionShapeFullBlock(world3, CEILING.below())) {
                                    Vec3 dripped3 = new Vec3(CEILING.getX() + 0.5, CEILING.getY() - 0.05, CEILING.getZ() + 0.5);
                                    double far = dripped3.distanceToSqr(eye2);
                                    if (!(far >= nearest)
                                        && world3.clip(new ClipContext(eye2, dripped3, Block.COLLIDER, Fluid.NONE, who)).getType() == Type.MISS) {
                                        nearest = far;
                                        best2 = CEILING;
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        return best2;
    }

    private static boolean lavaBehindWall(ServerLevel world3, BoryaEntity who) {
        BlockPos ya = who.blockPosition();
        Vec3 eye2 = who.getEyePosition();

        for (BlockPos toward : BlockPos.betweenClosed(ya.offset(-8, -8, -8), ya.offset(8, 8, 8))) {
            if (world3.getFluidState(toward).is(FluidTags.LAVA) && world3.getBlockState(toward.above()).isAir() && !(Vec3.atCenterOf(toward).distanceTo(eye2) > 8.0)) {
                Vec3 above = Vec3.atCenterOf(toward.above());
                if (world3.clip(new ClipContext(eye2, above, Block.COLLIDER, Fluid.NONE, who)).getType() != Type.MISS) {
                    return true;
                }
            }
        }

        return false;
    }

    private static boolean lavaYouDatSaw(ServerLevel world3, BoryaEntity who) {
        Player you = you(who);
        if (you != null && you.level() == world3) {
            BlockPos ya = who.blockPosition();
            Vec3 hisEye = who.getEyePosition();
            Vec3 yourEye = you.getEyePosition();

            for (BlockPos toward : BlockPos.betweenClosed(ya.offset(-8, -8, -8), ya.offset(8, 8, 8))) {
                if (world3.getFluidState(toward).is(FluidTags.LAVA) && world3.getBlockState(toward.above()).isAir() && !(Vec3.atCenterOf(toward).distanceTo(hisEye) > 8.0)) {
                    Vec3 top = new Vec3(toward.getX() + 0.5, toward.getY() + 0.95, toward.getZ() + 0.5);
                    if (world3.clip(new ClipContext(yourEye, top, Block.COLLIDER, Fluid.NONE, you)).getType() == Type.MISS) {
                        return true;
                    }
                }
            }

            return false;
        } else {
            return false;
        }
    }

    void gravelAbove(BoryaEntity who, BlockPos gravel) {
        long now2 = who.level().getGameTime();
        if (now2 - this.landmarkIn.getOrDefault("гравий", -1200L) >= 1200L
            && free(who)
            && !who.bubble().say()
            && Cramped.underGround(who.level(), who.blockPosition())
            && you(who) != null) {
            this.sayLandmark(who, "гравий", Vec3.atCenterOf(gravel));
        }
    }

    private void sayLandmark(BoryaEntity who, String mark, Vec3 whereTo) {
        if (whereTo != null) {
            who.lookForNowSay(whereTo, this);
        }

        if (Remark.say2(who, Lines.MINE_LANDMARK, this, Set.of(mark), Set.of(mark))) {
            this.landmarkIn.put(mark, who.level().getGameTime());
            McFriend.LOGGER.info("Боря: под землёй примета — {}", mark);
        }
    }

    public static boolean stone2(ItemStack s) {
        return s.is(Items.COBBLESTONE)
            || s.is(Items.STONE)
            || s.is(Items.DIORITE)
            || s.is(Items.ANDESITE)
            || s.is(Items.GRANITE)
            || s.is(Items.TUFF)
            || s.is(Items.COBBLED_DEEPSLATE)
            || s.is(Items.DEEPSLATE)
            || s.is(Items.GRAVEL)
            || s.is(Items.DIRT);
    }

    public static boolean judgmentStone(ItemEntity e) {
        return stone2(e.getItem()) && Cramped.underGround(e.level(), e.blockPosition());
    }

    public static boolean excessStone(BoryaEntity who, ItemEntity e) {
        return judgmentStone(e) && BlockStock.all2(who) >= 128;
    }

    static boolean free(BoryaEntity who) {
        if (!who.isSleeping() && !who.inFaint() && !who.ordered() && !who.notToTalk()) {
            Task task2 = who.tasks().current();
            return task2 == null || task2 instanceof NothingToDo || task2 instanceof Follow || task2 instanceof Blocks;
        } else {
            return false;
        }
    }

    static boolean saw2(Level world3, BoryaEntity who, BlockPos ore) {
        Vec3 eye2 = who.getEyePosition();

        for (Direction d : Direction.values()) {
            BlockPos BEFORE = ore.relative(d);
            BlockState what = world3.getBlockState(BEFORE);
            if (what.isAir() || what.getFluidState().is(FluidTags.WATER)) {
                Vec3 facet = Vec3.atCenterOf(ore).add(d.getStepX() * 0.5, d.getStepY() * 0.5, d.getStepZ() * 0.5);
                Vec3 towardEyes = eye2.subtract(facet);
                if (!(towardEyes.dot(new Vec3(d.getStepX(), d.getStepY(), d.getStepZ())) <= 0.0) && !(towardEyes.length() > 16.0)) {
                    Vec3 slightlyTo = facet.add(new Vec3(d.getStepX(), d.getStepY(), d.getStepZ()).scale(0.05));
                    BlockHitResult hit = world3.clip(new ClipContext(eye2, slightlyTo, Block.COLLIDER, Fluid.NONE, who));
                    if (hit.getType() == Type.MISS && !lavaOnPrepRay(world3, eye2, slightlyTo)) {
                        return true;
                    }
                }
            }
        }

        return false;
    }

    static boolean lavaOnPrepRay(Level world3, Vec3 offFrom, Vec3 to) {
        double length = offFrom.distanceTo(to);
        int step2 = Math.max(1, (int)Math.ceil(length / 0.2));
        MutableBlockPos toward = new MutableBlockPos();

        for (int i = 1; i <= step2; i++) {
            Vec3 tr = offFrom.lerp(to, (double)i / step2);
            toward.set(Mth.floor(tr.x), Mth.floor(tr.y), Mth.floor(tr.z));
            if (world3.getFluidState(toward).is(FluidTags.LAVA)) {
                return true;
            }
        }

        return false;
    }

    static boolean darkIn(Level world3, BlockPos where) {
        return Math.max(world3.getBrightness(LightLayer.BLOCK, where), world3.getBrightness(LightLayer.SKY, where)) <= 3;
    }

    static boolean dark(Level world3, BlockPos ore) {
        int lightN = 0;

        for (Direction d : Direction.values()) {
            BlockPos BEFORE = ore.relative(d);
            if (world3.getBlockState(BEFORE).isAir()) {
                lightN = Math.max(lightN, Math.max(world3.getBrightness(LightLayer.BLOCK, BEFORE), world3.getBrightness(LightLayer.SKY, BEFORE)));
            }
        }

        return lightN <= 3;
    }

    static String where(BoryaEntity who, BlockPos ore) {
        double higher = ore.getY() + 0.5 - who.getY();
        double aside = Math.hypot(ore.getX() + 0.5 - who.getX(), ore.getZ() + 0.5 - who.getZ());
        if (higher >= 3.0) {
            return "наверху";
        } else if (higher <= -2.0) {
            return "внизу";
        } else if (higher <= -0.5 && topOpens(who.level(), ore)) {
            return aside <= 4.0 ? "под ногами" : "на полу";
        } else {
            return "на стене";
        }
    }

    static boolean topOpens(Level world3, BlockPos ore) {
        BlockPos above = ore.above();
        return world3.getBlockState(above).getCollisionShape(world3, above).isEmpty();
    }

    private static BlockPos nearest2(List<BlockPos> what, Vec3 toward) {
        BlockPos best = what.get(0);

        for (BlockPos r2 : what) {
            if (Vec3.atCenterOf(r2).distanceToSqr(toward) < Vec3.atCenterOf(best).distanceToSqr(toward)) {
                best = r2;
            }
        }

        return best;
    }

    public record Meeting(Underground.Manner how, ResourceLocation kind, String mark, Entity mob, Set<String> exists, Set<String> need) {
        public Meeting(Underground.Manner how, ResourceLocation kind, String mark, Entity mob) {
            this(how, kind, mark, mob, Set.of(), Set.of());
        }
    }

    private record DugOut(BlockPos where, long whenName) {
    }

    public enum Manner {
        FIRST,
        STANDS,
        RECALL;
    }

    public record Display(
        BlockPos where, Vec3 point, ResourceLocation kind, Set<String> need, Map<String, String> word, long whenName, String gaze, String voice, Vec3 fromWhere
    ) {
    }

    public enum Ore {
        COAL("УГОЛЬ", "уголь", 1, "уголь", "обычный", "спокойно"),
        IRON("ЖЕЛЕЗО", "железо", 3, "железо", "радость", "радость"),
        RED("КРАСНАЯ", "красная пыль", 4, "красная руда", "обычный", "спокойно"),
        LAPIS("ЛАЗУРИТ", "лазурит", 4, "лазурит", "обычный", "спокойно"),
        GOLD("ЗОЛОТО", "золото", 5, "золото", "радость", "радость"),
        EMERALD("ИЗУМРУД", "изумруд", 8, "изумруд", "удивление", "радость"),
        DIAMOND("АЛМАЗ", "алмаз", 9, "алмазы", "удивление", "радость");

        public final String savedName;

        public static Ore fromSavedName(String name) {
            for (Ore value : values()) {
                if (value.savedName.equals(name)) {
                    return value;
                }
            }
            return valueOf(name);
        }

        public final String mark;
        final int price;
        public final String name;
        public final String gaze;
        public final String voice;

        Ore(String savedName, String mark, int price, String name, String gaze, String voice) {
            this.savedName = savedName;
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
}
