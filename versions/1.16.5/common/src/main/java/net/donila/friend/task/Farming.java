package net.donila.friend.task;

import java.util.List;
import java.util.function.Predicate;
import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.skills.BoryaSkills;
import net.donila.friend.skills.BranchPerks;
import net.donila.friend.skills.BranchPoints;
import net.donila.friend.skills.OpenSkills;
import net.donila.friend.skills.SkillTiers;
import net.donila.friend.talk.Lines;
import net.donila.friend.talk.Remark;
import net.minecraft.block.AttachedStemBlock;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.CropBlock;
import net.minecraft.block.FarmlandBlock;
import net.minecraft.entity.Entity;
import net.minecraft.item.HoeItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemConvertible;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.particle.ParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.tag.FluidTags;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.Vec3i;

/** Уход за грядками (1.16.5): сбор урожая, арбузов/тыкв и тростника, посев и вскапывание мотыгой. */
public final class Farming implements Task {
    static final int RANK = 2;
    private static final double TOOK_OUT = 6.25;

    private static final int TASK_WITH_TAKE = 0;
    private static final int TASK_FRUIT = 1;
    private static final int TASK_REEDS = 2;
    private static final int TASK_PLANTED = 3;
    private static final int TASK_TILL = 4;
    private static final int TASK_SEEDS_CHEST = 5;
    private static final int TASK_HOE_CHEST = 6;

    private static final Predicate<ItemStack> THIS_SEEDS = s -> !s.isEmpty() && culture(s.getItem()) != null;
    private static final Predicate<ItemStack> THIS_HOE = s -> !s.isEmpty() && s.getItem() instanceof HoeItem;

    private BlockPos goals2Pos;
    private int goals2Task = -1;
    private int wait;
    private int made;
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
        return this.goals2Pos == null ? "" : this.goals2Pos.toShortString();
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
        if (!(who.getEntityWorld() instanceof ServerWorld)) {
            return false;
        }
        ServerWorld world3 = (ServerWorld)who.getEntityWorld();
        boolean ask = who.askedBed2();
        if (!ask && world3.getTime() < this.trackTimeN) {
            return false;
        }
        BlockPos center = HouseholdChests.center(who);
        if (center == null) {
            return false;
        }

        if (!this.foundGoals(world3, who, center, ask)) {
            if (ask) {
                who.resetRequestWordBed();
                this.sayNotGrip(who, world3);
            }
            return false;
        }
        return true;
    }

    @Override
    public void begin(BoryaEntity who) {
        this.made = 0;
        this.wait = 0;
        this.willSay = false;
        this.parcel.reset();
        if (this.goals2Pos != null && (this.goals2Task == TASK_SEEDS_CHEST || this.goals2Task == TASK_HOE_CHEST)) {
            this.toChest.began2(who, this.goals2Pos);
        } else if (Remark.say2(who, Lines.FARMING, this)) {
            this.willSay = true;
        }
        McFriend.LOGGER.info("Боря: пошёл помогать на грядках (цель {}, дело {})",
            this.goals2Pos == null ? "-" : this.goals2Pos.toShortString(), Integer.valueOf(this.goals2Task));
    }

    @Override
    public void tick(BoryaEntity who) {
        if (this.goals2Pos == null || !(who.getEntityWorld() instanceof ServerWorld)) {
            this.goals2Pos = null;
            return;
        }
        ServerWorld world3 = (ServerWorld)who.getEntityWorld();

        if (this.goals2Task == TASK_SEEDS_CHEST || this.goals2Task == TASK_HOE_CHEST) {
            Predicate<ItemStack> what = this.goals2Task == TASK_SEEDS_CHEST ? THIS_SEEDS : THIS_HOE;
            int howMany = this.goals2Task == TASK_SEEDS_CHEST ? 16 : 1;
            ToTheChest.Result result = this.toChest.tick(world3, who, boxN -> HouseholdChests.takeFromBoxN(who, boxN, what, howMany));
            if (result == ToTheChest.Result.GO) {
                return;
            }
            if (result == ToTheChest.Result.NOT_STEPPED_TO) {
                this.noChestTo = world3.getTime() + 400L;
            }
            this.nextGoals(world3, who);
            return;
        }

        BlockPos p = this.goals2Pos;
        if (!this.goalsCurrent(world3, who, p, this.goals2Task)) {
            this.nextGoals(world3, who);
            return;
        }

        Vec3d centerBlock = Vec3d.ofCenter((Vec3i)p);
        if (who.getPos().squaredDistanceTo(centerBlock) > TOOK_OUT) {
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

        this.done(world3, who, p, this.goals2Task);
        this.made++;
        this.onPrepPoints++;
        if (this.onPrepPoints >= 2) {
            this.onPrepPoints = 0;
            BranchPoints.earned2(who, OpenSkills.GARDEN, 1);
        }

        if (this.made >= this.limitBehindTimeN()) {
            this.goals2Pos = null;
            return;
        }
        this.wait = this.pauseActions();
        this.nextGoals(world3, who);
    }

    @Override
    public void end(BoryaEntity who) {
        if (who.getEntityWorld() instanceof ServerWorld) {
            ServerWorld world3 = (ServerWorld)who.getEntityWorld();
            this.toChest.closes2(world3);
            int lvl = SkillTiers.tier(OpenSkills.GARDEN);
            long pause = Math.max(40L, 140L - (long)lvl * 20L);
            if (BranchPerks.exists(OpenSkills.GARDEN, BranchPerks.HOE_IRON)) {
                pause = (long)((double)pause * 0.8);
            }
            if (BranchPerks.exists(OpenSkills.GARDEN, BranchPerks.HOE_MASTER)) {
                pause = (long)((double)pause * 0.75);
            }
            if (OpenSkills.opens(OpenSkills.BORYA, BoryaSkills.BED)) {
                pause = (long)((double)pause * 0.9);
            }
            this.trackTimeN = world3.getTime() + pause;
        }
        who.resetRequestWordBed();
        this.goals2Pos = null;
        this.parcel.reset();
    }

    @Override
    public boolean done(BoryaEntity who) {
        return this.goals2Pos == null;
    }

    private void nextGoals(ServerWorld world3, BoryaEntity who) {
        BlockPos ts = HouseholdChests.center(who);
        if (ts == null || !this.foundGoals(world3, who, ts, who.askedBed2())) {
            this.goals2Pos = null;
        } else if (this.goals2Task == TASK_SEEDS_CHEST || this.goals2Task == TASK_HOE_CHEST) {
            this.toChest.began2(who, this.goals2Pos);
        }
        this.parcel.reset();
    }

    private boolean foundGoals(ServerWorld world3, BoryaEntity who, BlockPos center, boolean ask) {
        this.goals2Pos = null;
        this.goals2Task = -1;

        int r = 5 + SkillTiers.tier(OpenSkills.GARDEN);
        boolean existsSeeds = HouseholdChests.existsInSack(who, THIS_SEEDS);
        boolean canDig2 = BranchPerks.exists(OpenSkills.GARDEN, BranchPerks.HOE_STONE);
        boolean existsHOE = canDig2 && HouseholdChests.existsInSack(who, THIS_HOE);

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

        for (BlockPos toward : BlockPos.iterate(
            center.getX() - r, center.getY() - 3, center.getZ() - r,
            center.getX() + r, center.getY() + 4, center.getZ() + r
        )) {
            if (!world3.isChunkLoaded(toward)) {
                continue;
            }
            BlockState st = world3.getBlockState(toward);
            double d = who.getPos().squaredDistanceTo(Vec3d.ofCenter((Vec3i)toward));

            if (st.getBlock() instanceof FarmlandBlock) {
                BlockPos above = toward.up();
                BlockState up = world3.getBlockState(above);
                if (ripeHarvest(up) && d < dRipe) {
                    dRipe = d;
                    ripe = above.toImmutable();
                } else if (up.isAir() && d < dEmpty && (!existsSeeds || !plantableSeed(who, world3, toward.up()).isEmpty())) {
                    dEmpty = d;
                    empty = above.toImmutable();
                }
            } else if ((st.isOf(Blocks.MELON) || st.isOf(Blocks.PUMPKIN)) && nearbyStem(world3, toward) && d < dFruit) {
                dFruit = d;
                FRUIT = toward.toImmutable();
            } else if (st.isOf(Blocks.SUGAR_CANE) && world3.getBlockState(toward.down()).isOf(Blocks.SUGAR_CANE)) {
                BlockPos top = topReeds(world3, toward);
                double dv = who.getPos().squaredDistanceTo(Vec3d.ofCenter((Vec3i)top));
                if (dv < dReeds) {
                    dReeds = dv;
                    REEDS = top;
                }
            } else if (canDig2 && (st.isOf(Blocks.DIRT) || st.isOf(Blocks.GRASS_BLOCK)) && world3.getBlockState(toward.up()).isAir()) {
                if (moistenedAndProper(world3, toward, ask) && d < dHOE) {
                    dHOE = d;
                    underHoe = toward.toImmutable();
                }
            }
        }

        if (ripe != null) {
            this.goals2Pos = ripe;
            this.goals2Task = TASK_WITH_TAKE;
            return true;
        }
        if (FRUIT != null) {
            this.goals2Pos = FRUIT;
            this.goals2Task = TASK_FRUIT;
            return true;
        }
        if (REEDS != null) {
            this.goals2Pos = REEDS;
            this.goals2Task = TASK_REEDS;
            return true;
        }
        if (empty != null) {
            if (existsSeeds) {
                this.goals2Pos = empty;
                this.goals2Task = TASK_PLANTED;
                return true;
            }
            if (world3.getTime() >= this.noChestTo) {
                BlockPos chest = HouseholdChests.foundChest(who, world3, THIS_SEEDS);
                if (chest != null) {
                    this.goals2Pos = chest;
                    this.goals2Task = TASK_SEEDS_CHEST;
                    return true;
                }
                this.noChestTo = world3.getTime() + 400L;
            }
            if (ask) {
                this.sayNotGrip(who, world3);
            }
        }
        if (underHoe != null) {
            if (existsHOE) {
                this.goals2Pos = underHoe;
                this.goals2Task = TASK_TILL;
                return true;
            }
            if (world3.getTime() >= this.noChestTo) {
                BlockPos chest = HouseholdChests.foundChest(who, world3, THIS_HOE);
                if (chest != null) {
                    this.goals2Pos = chest;
                    this.goals2Task = TASK_HOE_CHEST;
                    return true;
                }
                this.noChestTo = world3.getTime() + 400L;
            }
        }
        return false;
    }

    private void done(ServerWorld world3, BoryaEntity who, BlockPos p, int task2) {
        BlockState st = world3.getBlockState(p);
        who.swingHand(Hand.MAIN_HAND);

        if (task2 == TASK_WITH_TAKE) {
            ItemStack TOOL = new ItemStack((ItemConvertible)Items.IRON_HOE);
            List<ItemStack> loot = Block.getDroppedStacks(st, world3, p, null, (Entity)who, TOOL);
            world3.breakBlock(p, false, (Entity)who);
            HouseholdChests.placedDrop(who, loot);
            world3.playSound(null, p, SoundEvents.BLOCK_CROP_BREAK, SoundCategory.BLOCKS, 0.9f, 1.0f);
            world3.spawnParticles((ParticleEffect)ParticleTypes.COMPOSTER, (double)p.getX() + 0.5, (double)p.getY() + 0.3, (double)p.getZ() + 0.5, 6, 0.25, 0.2, 0.25, 0.02);
        } else if (task2 == TASK_FRUIT || task2 == TASK_REEDS) {
            List<ItemStack> loot = Block.getDroppedStacks(st, world3, p, null, (Entity)who, ItemStack.EMPTY);
            world3.breakBlock(p, false, (Entity)who);
            HouseholdChests.placedDrop(who, loot);
            world3.spawnParticles((ParticleEffect)ParticleTypes.HAPPY_VILLAGER, (double)p.getX() + 0.5, (double)p.getY() + 0.4, (double)p.getZ() + 0.5, 5, 0.25, 0.2, 0.25, 0.02);
        } else if (task2 == TASK_PLANTED) {
            ItemStack seed = plantableSeed(who, world3, p);
            if (seed.isEmpty()) {
                return;
            }
            Block b = culture(seed.getItem());
            if (b == null) {
                return;
            }
            boolean save = who.getRandom().nextDouble() < this.chanceNSaveItSeeds();
            if (!save && !HouseholdChests.spendConsumable(who, s -> s.getItem() == seed.getItem(), 1)) {
                return;
            }
            world3.setBlockState(p, b.getDefaultState(), 3);
            world3.playSound(null, p, SoundEvents.ITEM_CROP_PLANT, SoundCategory.BLOCKS, 0.8f, 1.0f);
            world3.spawnParticles((ParticleEffect)ParticleTypes.COMPOSTER, (double)p.getX() + 0.5, (double)p.getY() + 0.2, (double)p.getZ() + 0.5, 4, 0.2, 0.1, 0.2, 0.02);
        } else if (task2 == TASK_TILL) {
            if (!HouseholdChests.existsInSack(who, THIS_HOE)) {
                return;
            }
            world3.setBlockState(p, Blocks.FARMLAND.getDefaultState(), 3);
            HouseholdChests.wearTool(who, THIS_HOE);
            world3.playSound(null, p, SoundEvents.ITEM_HOE_TILL, SoundCategory.BLOCKS, 0.9f, 1.0f);
            world3.spawnParticles((ParticleEffect)ParticleTypes.COMPOSTER, (double)p.getX() + 0.5, (double)p.getY() + 1.05, (double)p.getZ() + 0.5, 5, 0.25, 0.1, 0.25, 0.02);
        }
    }

    private static ItemStack plantableSeed(BoryaEntity who, ServerWorld level, BlockPos pos) {
        return HouseholdChests.firstInSack(who, stack -> {
            if (stack.isEmpty()) return false;
            Block crop = culture(stack.getItem());
            return crop != null && SeasonalWork.canPlant(level, pos, crop);
        });
    }

    private boolean goalsCurrent(ServerWorld world3, BoryaEntity who, BlockPos p, int task2) {
        if (!world3.isChunkLoaded(p)) {
            return false;
        }
        BlockState st = world3.getBlockState(p);
        if (task2 == TASK_WITH_TAKE) {
            return world3.getBlockState(p.down()).getBlock() instanceof FarmlandBlock && ripeHarvest(st);
        }
        if (task2 == TASK_FRUIT) {
            return (st.isOf(Blocks.MELON) || st.isOf(Blocks.PUMPKIN)) && nearbyStem(world3, p);
        }
        if (task2 == TASK_REEDS) {
            return st.isOf(Blocks.SUGAR_CANE) && world3.getBlockState(p.down()).isOf(Blocks.SUGAR_CANE);
        }
        if (task2 == TASK_PLANTED) {
            return world3.getBlockState(p.down()).getBlock() instanceof FarmlandBlock
                && st.isAir()
                && !plantableSeed(who, world3, p).isEmpty();
        }
        if (task2 == TASK_TILL) {
            return (st.isOf(Blocks.DIRT) || st.isOf(Blocks.GRASS_BLOCK))
                && world3.getBlockState(p.up()).isAir()
                && HouseholdChests.existsInSack(who, THIS_HOE);
        }
        return false;
    }

    private void sayNotGrip(BoryaEntity who, ServerWorld world3) {
        if (world3.getTime() >= this.sayNoAfter && Remark.say2(who, Lines.FARMING_NO, this)) {
            this.sayNoAfter = world3.getTime() + 1200L;
        }
    }

    private static Block culture(Item item) {
        if (item == Items.WHEAT_SEEDS) return Blocks.WHEAT;
        if (item == Items.CARROT) return Blocks.CARROTS;
        if (item == Items.POTATO) return Blocks.POTATOES;
        if (item == Items.BEETROOT_SEEDS) return Blocks.BEETROOTS;
        if (item == Items.MELON_SEEDS) return Blocks.MELON_STEM;
        if (item == Items.PUMPKIN_SEEDS) return Blocks.PUMPKIN_STEM;
        return null;
    }

    private static boolean ripeHarvest(BlockState st) {
        if (st.getBlock() instanceof CropBlock) {
            return ((CropBlock)st.getBlock()).isMature(st);
        }
        return false;
    }

    private static boolean nearbyStem(ServerWorld world3, BlockPos p) {
        for (Direction dir : Direction.Type.HORIZONTAL) {
            BlockState s = world3.getBlockState(p.offset(dir));
            if (s.getBlock() instanceof AttachedStemBlock) {
                return true;
            }
        }
        return false;
    }

    private static BlockPos topReeds(ServerWorld world3, BlockPos startN) {
        BlockPos top = startN;
        while (top.getY() < world3.getHeight() - 1 && world3.getBlockState(top.up()).isOf(Blocks.SUGAR_CANE)) {
            top = top.up();
        }
        return top.toImmutable();
    }

    private static boolean moistenedAndProper(ServerWorld world3, BlockPos toward, boolean ask) {
        boolean water = false;
        boolean nearbyBED = ask;
        for (BlockPos q : BlockPos.iterate(toward.getX() - 4, toward.getY(), toward.getZ() - 4, toward.getX() + 4, toward.getY() + 1, toward.getZ() + 4)) {
            if (world3.isChunkLoaded(q) && world3.getFluidState(q).isIn(FluidTags.WATER)) {
                water = true;
                break;
            }
        }
        if (!water) {
            return false;
        }
        if (!nearbyBED) {
            for (BlockPos q : BlockPos.iterate(toward.getX() - 2, toward.getY() - 1, toward.getZ() - 2, toward.getX() + 2, toward.getY() + 1, toward.getZ() + 2)) {
                if (world3.isChunkLoaded(q) && world3.getBlockState(q).getBlock() instanceof FarmlandBlock) {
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
