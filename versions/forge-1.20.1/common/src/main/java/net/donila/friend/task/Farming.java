package net.donila.friend.task;

import java.util.List;
import java.util.Map;
import java.util.function.Predicate;
import net.donila.friend.McFriend;
import net.donila.friend.module.delight.DelightModule;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.skills.BoryaSkills;
import net.donila.friend.skills.BranchPerks;
import net.donila.friend.skills.BranchPoints;
import net.donila.friend.skills.OpenSkills;
import net.donila.friend.skills.SkillTiers;
import net.donila.friend.talk.Lines;
import net.donila.friend.talk.Remark;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.HoeItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.AttachedStemBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.PitcherCropBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/** Уход за грядками: сбор урожая, арбузов/тыкв и тростника, посев и вскапывание мотыгой. */
public final class Farming implements Task {
    static final int RANK = 2;
    private static final double TOOK_OUT = 6.25;

    private static final Map<Item, Block> SOWING = Map.of(
        Items.WHEAT_SEEDS, Blocks.WHEAT,
        Items.CARROT, Blocks.CARROTS,
        Items.POTATO, Blocks.POTATOES,
        Items.BEETROOT_SEEDS, Blocks.BEETROOTS,
        Items.MELON_SEEDS, Blocks.MELON_STEM,
        Items.PUMPKIN_SEEDS, Blocks.PUMPKIN_STEM,
        Items.TORCHFLOWER_SEEDS, Blocks.TORCHFLOWER_CROP,
        Items.PITCHER_POD, Blocks.PITCHER_CROP
    );

    private static final Predicate<ItemStack> THIS_SEEDS = s -> !s.isEmpty() && SOWING.containsKey(s.getItem());
    private static final Predicate<ItemStack> THIS_HOE = s -> !s.isEmpty() && s.getItem() instanceof HoeItem;

    private enum Task {
        WITH_TAKE,
        PICK_TOMATO,
        GATHER_WILD,
        FRUIT,
        REEDS,
        PLANTED,
        TILL,
        SEEDS_FROM_CHEST,
        HOE_FROM_CHEST
    }

    private record Goal(BlockPos where, Task task2) {
    }

    private Goal goals2;
    private int wait;
    private int made;
    private int tomatoes;
    private final java.util.Set<BlockPos> rejected = new java.util.HashSet<>();
    private int onPrepPoints;
    private long trackTimeN;
    private long noChestTo;
    private long sayNoAfter;
    private boolean willSay;
    private final Parcel parcel = new Parcel();
    private final ToTheChest toChest = new ToTheChest();

    @Override
    public String name() {
        return "помогает на грядках";
    }

    @Override
    public String doing() {
        return this.goals2 == null ? "" : this.goals2.where().toShortString();
    }

    @Override
    public int rank() {
        return RANK;
    }

    @Override
    public boolean claims(BoryaEntity who) {
        if (!OpenSkills.garden() || !HouseholdChests.mayWork(who)) {
            return false;
        }
        if (!(who.level() instanceof ServerLevel world3)) {
            return false;
        }
        boolean ask = who.askedBed2();
        if (!ask && world3.getGameTime() < this.trackTimeN) {
            return false;
        }
        BlockPos center = HouseholdChests.center(who);
        if (center == null) {
            return false;
        }

        Goal foundItem = this.foundGoals(world3, who, center, ask);
        if (foundItem == null) {
            if (ask) {
                who.resetRequestWordBed();
                this.sayNotGrip(who, world3);
            }
            return false;
        }
        this.goals2 = foundItem;
        return true;
    }

    @Override
    public void begin(BoryaEntity who) {
        this.made = 0;
        this.tomatoes = 0;
        this.rejected.clear();
        this.wait = 0;
        this.willSay = false;
        this.parcel.reset();
        if (this.goals2 != null && (this.goals2.task2() == Task.SEEDS_FROM_CHEST || this.goals2.task2() == Task.HOE_FROM_CHEST)) {
            this.toChest.began2(who, this.goals2.where());
        } else if (Remark.say2(who, Lines.FARMING, this)) {
            this.willSay = true;
        }
        McFriend.LOGGER.info("Боря: пошёл помогать на грядках (цель {}, дело {})",
            this.goals2 == null ? "-" : this.goals2.where().toShortString(),
            this.goals2 == null ? "-" : this.goals2.task2());
    }

    @Override
    public void tick(BoryaEntity who) {
        if (this.goals2 == null || !(who.level() instanceof ServerLevel world3)) {
            return;
        }

        if (this.goals2.task2() == Task.SEEDS_FROM_CHEST || this.goals2.task2() == Task.HOE_FROM_CHEST) {
            Predicate<ItemStack> what = this.goals2.task2() == Task.SEEDS_FROM_CHEST ? THIS_SEEDS : THIS_HOE;
            int howMany = this.goals2.task2() == Task.SEEDS_FROM_CHEST ? 16 : 1;
            ToTheChest.Result result = this.toChest.tick(world3, who, boxN -> HouseholdChests.takeFromBoxN(who, boxN, what, howMany));
            if (result == ToTheChest.Result.GO) {
                return;
            }
            if (result == ToTheChest.Result.NOT_STEPPED_TO) {
                this.noChestTo = world3.getGameTime() + 400L;
            }
            this.nextGoals(world3, who);
            return;
        }

        BlockPos p = this.goals2.where();
        if (!this.goalsCurrent(world3, who, this.goals2)) {
            this.nextGoals(world3, who);
            return;
        }

        Vec3 centerBlock = Vec3.atCenterOf(p);
        if (who.distanceToSqr(centerBlock) > TOOK_OUT) {
            this.parcel.toward(who, p, centerBlock, 1.5);
            return;
        }

        who.stop();
        Gaze.eye3(who, centerBlock);
        if (!this.willSay && Remark.say2(who, Lines.FARMING, this)) {
            this.willSay = true;
        }

        if (this.wait > 0) {
            this.wait--;
            return;
        }

        if (this.goals2.task2() == Task.PICK_TOMATO || this.goals2.task2() == Task.GATHER_WILD) {
            if (!this.harvestDelight(world3, who, this.goals2)) {
                this.rejected.add(p.immutable());
                this.nextGoals(world3, who);
                return;
            }
        } else {
            this.done(world3, who, this.goals2);
        }
        this.made++;
        this.onPrepPoints++;
        if (this.onPrepPoints >= 2) {
            this.onPrepPoints = 0;
            BranchPoints.earned2(who, OpenSkills.GARDEN, 1);
        }

        if (this.made >= this.limitBehindTimeN()) {
            this.goals2 = null;
            return;
        }
        this.wait = this.pauseActions();
        this.nextGoals(world3, who);
    }

    @Override
    public void end(BoryaEntity who) {
        if (who.level() instanceof ServerLevel world3) {
            this.toChest.closes2(world3);
            if (this.tomatoes > 0) {
                who.diary().write(world3.getGameTime(), "собрал помидоры", "Кусты оставил расти", "", this.tomatoes, "Farmer’s Delight");
            }
            this.rejected.clear();
            int lvl = SkillTiers.tier(OpenSkills.GARDEN);
            long pause = Math.max(40L, 140L - lvl * 20L);
            if (BranchPerks.exists(OpenSkills.GARDEN, BranchPerks.HOE_IRON)) {
                pause = (long)(pause * 0.8);
            }
            if (BranchPerks.exists(OpenSkills.GARDEN, BranchPerks.HOE_MASTER)) {
                pause = (long)(pause * 0.75);
            }
            if (OpenSkills.opens(OpenSkills.BORYA, BoryaSkills.BED)) {
                pause = (long)(pause * 0.9);
            }
            this.trackTimeN = world3.getGameTime() + pause;
        }
        who.resetRequestWordBed();
        this.goals2 = null;
        this.parcel.reset();
    }

    @Override
    public boolean done(BoryaEntity who) {
        return this.goals2 == null;
    }

    private void nextGoals(ServerLevel world3, BoryaEntity who) {
        BlockPos ts = HouseholdChests.center(who);
        this.goals2 = ts == null ? null : this.foundGoals(world3, who, ts, who.askedBed2());
        if (this.goals2 != null && (this.goals2.task2() == Task.SEEDS_FROM_CHEST || this.goals2.task2() == Task.HOE_FROM_CHEST)) {
            this.toChest.began2(who, this.goals2.where());
        }
        this.parcel.reset();
    }

    private Goal foundGoals(ServerLevel world3, BoryaEntity who, BlockPos center, boolean ask) {
        int r = 5 + SkillTiers.tier(OpenSkills.GARDEN);
        boolean existsSeeds = HouseholdChests.existsInSack(who, THIS_SEEDS);
        boolean canDig2 = BranchPerks.exists(OpenSkills.GARDEN, BranchPerks.HOE_STONE);
        boolean existsHOE = canDig2 && HouseholdChests.existsInSack(who, THIS_HOE);

        Goal delight = null;
        double delightDistance = Double.MAX_VALUE;
        BlockPos ripe = null;
        BlockPos FRUIT = null;
        BlockPos REEDS = null;
        BlockPos empty = null;
        BlockPos underHoe = null;

        double dRipe = Double.MAX_VALUE;
        double dFruit = Double.MAX_VALUE;
        double dReeds = Double.MAX_VALUE;
        double dEmpty = Double.MAX_VALUE;
        double dHOE = Double.MAX_VALUE;

        for (BlockPos toward : BlockPos.betweenClosed(
            center.getX() - r, center.getY() - 3, center.getZ() - r,
            center.getX() + r, center.getY() + 4, center.getZ() + r
        )) {
            if (!world3.isLoaded(toward)) {
                continue;
            }
            BlockState st = world3.getBlockState(toward);
            double d = who.distanceToSqr(Vec3.atCenterOf(toward));

            if (d < delightDistance && !this.rejected.contains(toward)) {
                if (DelightModule.ripeTomato(st)) {
                    delight = new Goal(toward.immutable(), Task.PICK_TOMATO);
                    delightDistance = d;
                } else if (DelightModule.wild(st) && (!DelightModule.knifeRequired(st)
                        || HouseholdChests.existsInSack(who, DelightModule::knife))) {
                    delight = new Goal(toward.immutable(), Task.GATHER_WILD);
                    delightDistance = d;
                }
            }

            if (st.is(Blocks.FARMLAND)) {
                BlockPos above = toward.above();
                BlockState up = world3.getBlockState(above);
                if (ripeHarvest(up) && d < dRipe) {
                    dRipe = d;
                    ripe = above.immutable();
                } else if (up.isAir() && d < dEmpty && (!existsSeeds || !plantableSeed(who, world3, above).isEmpty())) {
                    dEmpty = d;
                    empty = above.immutable();
                }
            } else if ((st.is(Blocks.MELON) || st.is(Blocks.PUMPKIN)) && nearbyStem(world3, toward) && d < dFruit) {
                dFruit = d;
                FRUIT = toward.immutable();
            } else if (st.is(Blocks.SUGAR_CANE) && world3.getBlockState(toward.below()).is(Blocks.SUGAR_CANE)) {
                BlockPos top = topReeds(world3, toward);
                double dv = who.distanceToSqr(Vec3.atCenterOf(top));
                if (dv < dReeds) {
                    dReeds = dv;
                    REEDS = top;
                }
            } else if (canDig2 && (st.is(Blocks.DIRT) || st.is(Blocks.GRASS_BLOCK)) && world3.getBlockState(toward.above()).isAir()) {
                if (moistenedAndProper(world3, toward, ask) && d < dHOE) {
                    dHOE = d;
                    underHoe = toward.immutable();
                }
            }
        }

        if (delight != null && delightDistance <= dRipe) return delight;
        if (ripe != null) {
            return new Goal(ripe, Task.WITH_TAKE);
        }
        if (FRUIT != null) {
            return new Goal(FRUIT, Task.FRUIT);
        }
        if (REEDS != null) {
            return new Goal(REEDS, Task.REEDS);
        }
        if (empty != null) {
            if (existsSeeds) {
                return new Goal(empty, Task.PLANTED);
            }
            if (world3.getGameTime() >= this.noChestTo) {
                BlockPos chest = HouseholdChests.foundChest(who, world3, THIS_SEEDS);
                if (chest != null) {
                    return new Goal(chest, Task.SEEDS_FROM_CHEST);
                }
                this.noChestTo = world3.getGameTime() + 400L;
            }
            if (ask) {
                this.sayNotGrip(who, world3);
            }
        }
        if (underHoe != null) {
            if (existsHOE) {
                return new Goal(underHoe, Task.TILL);
            }
            if (world3.getGameTime() >= this.noChestTo) {
                BlockPos chest = HouseholdChests.foundChest(who, world3, THIS_HOE);
                if (chest != null) {
                    return new Goal(chest, Task.HOE_FROM_CHEST);
                }
                this.noChestTo = world3.getGameTime() + 400L;
            }
        }
        return null;
    }

    private void done(ServerLevel world3, BoryaEntity who, Goal ts) {
        BlockPos p = ts.where();
        BlockState st = world3.getBlockState(p);
        who.swing(InteractionHand.MAIN_HAND);

        switch (ts.task2()) {
            case WITH_TAKE -> {
                ItemStack TOOL = new ItemStack(Items.IRON_HOE);
                List<ItemStack> loot = Block.getDrops(st, world3, p, null, who, TOOL);
                world3.destroyBlock(p, false, who);
                HouseholdChests.placedDrop(who, loot);
                world3.playSound(null, p, SoundEvents.CROP_BREAK, SoundSource.BLOCKS, 0.9F, 1.0F);
                world3.sendParticles(ParticleTypes.COMPOSTER, p.getX() + 0.5, p.getY() + 0.3, p.getZ() + 0.5, 6, 0.25, 0.2, 0.25, 0.02);
            }
            case FRUIT, REEDS -> {
                List<ItemStack> loot = Block.getDrops(st, world3, p, null, who, ItemStack.EMPTY);
                world3.destroyBlock(p, false, who);
                HouseholdChests.placedDrop(who, loot);
                world3.sendParticles(ParticleTypes.HAPPY_VILLAGER, p.getX() + 0.5, p.getY() + 0.4, p.getZ() + 0.5, 5, 0.25, 0.2, 0.25, 0.02);
            }
            case PLANTED -> {
                ItemStack seed = plantableSeed(who, world3, p);
                if (seed.isEmpty()) {
                    return;
                }
                Block culture = SOWING.get(seed.getItem());
                if (culture == null) {
                    return;
                }
                boolean save = who.getRandom().nextDouble() < this.chanceNSaveItSeeds();
                if (!save && !HouseholdChests.spendConsumable(who, s -> s.is(seed.getItem()), 1)) {
                    return;
                }
                world3.setBlock(p, culture.defaultBlockState(), 3);
                world3.playSound(null, p, SoundEvents.CROP_PLANTED, SoundSource.BLOCKS, 0.8F, 1.0F);
                world3.sendParticles(ParticleTypes.COMPOSTER, p.getX() + 0.5, p.getY() + 0.2, p.getZ() + 0.5, 4, 0.2, 0.1, 0.2, 0.02);
            }
            case TILL -> {
                if (!HouseholdChests.existsInSack(who, THIS_HOE)) {
                    return;
                }
                world3.setBlock(p, Blocks.FARMLAND.defaultBlockState(), 3);
                HouseholdChests.wearTool(who, THIS_HOE);
                world3.playSound(null, p, SoundEvents.HOE_TILL, SoundSource.BLOCKS, 0.9F, 1.0F);
                world3.sendParticles(ParticleTypes.COMPOSTER, p.getX() + 0.5, p.getY() + 1.05, p.getZ() + 0.5, 5, 0.25, 0.1, 0.25, 0.02);
            }
            default -> {}
        }
    }

    private static ItemStack plantableSeed(BoryaEntity who, ServerLevel level, BlockPos pos) {
        return HouseholdChests.firstInSack(who, stack -> {
            if (stack.isEmpty()) return false;
            Block crop = SOWING.get(stack.getItem());
            return crop != null && SeasonalWork.canPlant(level, pos, crop);
        });
    }

    private boolean goalsCurrent(ServerLevel world3, BoryaEntity who, Goal ts) {
        BlockPos p = ts.where();
        if (!world3.isLoaded(p)) {
            return false;
        }
        BlockState st = world3.getBlockState(p);
        return switch (ts.task2()) {
            case PICK_TOMATO -> DelightModule.ripeTomato(st);
            case GATHER_WILD -> DelightModule.wild(st);
            case WITH_TAKE -> world3.getBlockState(p.below()).is(Blocks.FARMLAND) && ripeHarvest(st);
            case FRUIT -> (st.is(Blocks.MELON) || st.is(Blocks.PUMPKIN)) && nearbyStem(world3, p);
            case REEDS -> st.is(Blocks.SUGAR_CANE) && world3.getBlockState(p.below()).is(Blocks.SUGAR_CANE);
            case PLANTED -> world3.getBlockState(p.below()).is(Blocks.FARMLAND)
                && st.isAir()
                && !plantableSeed(who, world3, p).isEmpty();
            case TILL -> (st.is(Blocks.DIRT) || st.is(Blocks.GRASS_BLOCK))
                && world3.getBlockState(p.above()).isAir()
                && HouseholdChests.existsInSack(who, THIS_HOE);
            default -> false;
        };
    }

    private boolean harvestDelight(ServerLevel level, BoryaEntity who, Goal goal) {
        BlockPos pos = goal.where();
        BlockState before = level.getBlockState(pos);
        ItemStack knife = goal.task2() == Task.GATHER_WILD && DelightModule.knifeRequired(before)
            ? HouseholdChests.firstInSack(who, DelightModule::knife) : ItemStack.EMPTY;
        if (goal.task2() == Task.GATHER_WILD && DelightModule.knifeRequired(before) && knife.isEmpty()) return false;
        if (goal.task2() == Task.PICK_TOMATO && this.tomatoes == 0) {
            DelightModule.say(who, "delight_tomato_ready");
        }
        var bounds = new net.minecraft.world.phys.AABB(pos).inflate(1.0);
        var existingDrops = level.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, bounds);
        if (!DelightModule.act(who, level, pos, knife) || level.getBlockState(pos) == before) return false;
        int gathered = 0;
        var home = who.home().home();
        var owner = goal.task2() == Task.GATHER_WILD && home != null && home.whose() != null
            ? level.getPlayerByUUID(home.whose()) : null;
        boolean delivered = false;
        for (var drop : level.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, bounds)) {
            if (existingDrops.contains(drop)) continue;
            gathered += drop.getItem().getCount();
            ItemStack collected = drop.getItem().copy();
            if (owner != null && !owner.isSpectator() && owner.distanceToSqr(who) <= 16) {
                int count = collected.getCount();
                owner.getInventory().add(collected);
                delivered |= collected.getCount() < count;
            }
            HouseholdChests.placedThing(who, collected);
            drop.discard();
        }
        who.swing(InteractionHand.MAIN_HAND);
        if (goal.task2() == Task.PICK_TOMATO) {
            this.tomatoes += gathered;
            DelightModule.say(who, "delight_tomatoes");
        } else {
            who.diary().write(level.getGameTime(), "собрал дикое растение", "", before.getBlock().getName().getString(), gathered,
                "Farmer’s Delight");
            if (delivered) {
                DelightModule.say(who, "delight_delivered");
            } else {
                String kind = net.minecraft.core.registries.BuiltInRegistries.BLOCK.getKey(before.getBlock()).getPath();
                DelightModule.say(who, switch (kind) {
                    case "wild_rice" -> "delight_rice";
                    case "wild_onions" -> "delight_onion";
                    default -> "delight_wild";
                });
            }
        }
        return true;
    }

    private void sayNotGrip(BoryaEntity who, ServerLevel world3) {
        if (world3.getGameTime() >= this.sayNoAfter && Remark.say2(who, Lines.FARMING_NO, this)) {
            this.sayNoAfter = world3.getGameTime() + 1200L;
        }
    }

    private static boolean ripeHarvest(BlockState st) {
        if (DelightModule.tomato(st)) return false;
        if (st.getBlock() instanceof CropBlock crop) {
            return crop.isMaxAge(st);
        }
        return st.is(Blocks.PITCHER_CROP) && st.getValue(PitcherCropBlock.AGE) >= 4;
    }

    private static boolean nearbyStem(ServerLevel world3, BlockPos p) {
        for (Direction dir : Direction.Plane.HORIZONTAL) {
            BlockState s = world3.getBlockState(p.relative(dir));
            if (s.getBlock() instanceof AttachedStemBlock) {
                return true;
            }
        }
        return false;
    }

    private static BlockPos topReeds(ServerLevel world3, BlockPos startN) {
        BlockPos top = startN;
        while (top.getY() < world3.getMaxBuildHeight() - 1 && world3.getBlockState(top.above()).is(Blocks.SUGAR_CANE)) {
            top = top.above();
        }
        return top.immutable();
    }

    private static boolean moistenedAndProper(ServerLevel world3, BlockPos toward, boolean ask) {
        boolean water = false;
        boolean nearbyBED = ask;
        for (BlockPos q : BlockPos.betweenClosed(toward.getX() - 4, toward.getY(), toward.getZ() - 4, toward.getX() + 4, toward.getY() + 1, toward.getZ() + 4)) {
            if (world3.isLoaded(q) && world3.getFluidState(q).is(FluidTags.WATER)) {
                water = true;
                break;
            }
        }
        if (!water) {
            return false;
        }
        if (!nearbyBED) {
            for (BlockPos q : BlockPos.betweenClosed(toward.getX() - 2, toward.getY() - 1, toward.getZ() - 2, toward.getX() + 2, toward.getY() + 1, toward.getZ() + 2)) {
                if (world3.isLoaded(q) && world3.getBlockState(q).is(Blocks.FARMLAND)) {
                    nearbyBED = true;
                    break;
                }
            }
        }
        return nearbyBED;
    }

    private int limitBehindTimeN() {
        return 3 + SkillTiers.tier(OpenSkills.GARDEN);
    }

    private int pauseActions() {
        if (BranchPerks.exists(OpenSkills.GARDEN, BranchPerks.HOE_MASTER)) {
            return 2;
        }
        if (BranchPerks.exists(OpenSkills.GARDEN, BranchPerks.HOE_IRON)) {
            return 4;
        }
        return 6;
    }

    private double chanceNSaveItSeeds() {
        if (BranchPerks.exists(OpenSkills.GARDEN, BranchPerks.HOE_MASTER)) {
            return 0.50;
        }
        if (BranchPerks.exists(OpenSkills.GARDEN, BranchPerks.HOE_DIAMOND)) {
            return 0.30;
        }
        return 0.0;
    }
}
