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
import net.minecraft.entity.Entity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.passive.AnimalEntity;
import net.minecraft.entity.passive.SheepEntity;
import net.minecraft.entity.passive.TameableEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.item.ShearsItem;
import net.minecraft.particle.ParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;

/** Разведение животных кормом и стрижка овец ножницами (1.16.5). */
public final class Husbandry implements Task {
    static final int RANK = 2;
    private static final double TOOK_OUT = 7.84;
    private static final Predicate<ItemStack> THIS_SHEARS = s -> !s.isEmpty() && s.getItem() instanceof ShearsItem;

    private static final int MODE_FODDER = 0;
    private static final int MODE_HAIRCUT = 1;
    private static final int MODE_FODDER_CHEST = 2;
    private static final int MODE_SHEARS_CHEST = 3;

    private int mode2 = -1;
    private AnimalEntity first;
    private AnimalEntity second;
    private SheepEntity sheep;
    private boolean alongFodderFirst;
    private int steamReady;
    private int onPrepPoints;
    private long trackTimeN;
    private long noChestTo;
    private long sayNoAfter;
    private boolean willSay;
    private BlockPos chest;
    private AnimalEntity forFodder;
    private final Parcel parcel = new Parcel();
    private final ToTheChest toChest = new ToTheChest();

    @Override
    public String name() {
        return "помогает разводить зверей";
    }

    @Override
    public String doing() {
        if (this.mode2 == MODE_HAIRCUT && this.sheep != null) {
            return this.sheep.getName().getString();
        }
        return this.first == null ? "" : this.first.getName().getString();
    }

    @Override
    public int rank() {
        return RANK;
    }

    @Override
    public boolean claims(BoryaEntity who) {
        if (!OpenSkills.husbandry() || !HouseholdChests.mayWork(who)) {
            return false;
        }
        if (!(who.getEntityWorld() instanceof ServerWorld)) {
            return false;
        }
        ServerWorld world3 = (ServerWorld)who.getEntityWorld();
        boolean ask = who.askedBeast2();
        if (!ask && world3.getTime() < this.trackTimeN) {
            return false;
        }
        BlockPos center = HouseholdChests.center(who);
        if (center == null) {
            return false;
        }

        if (!this.foundWork(world3, who, center)) {
            if (ask) {
                who.resetRequestWordBeast();
                this.sayNotGrip(who, world3);
            }
            return false;
        }
        return true;
    }

    @Override
    public void begin(BoryaEntity who) {
        this.steamReady = 0;
        this.alongFodderFirst = false;
        this.willSay = false;
        this.parcel.reset();
        if (this.mode2 == MODE_FODDER_CHEST || this.mode2 == MODE_SHEARS_CHEST) {
            this.toChest.began2(who, this.chest);
        } else if (Remark.say2(who, Lines.HUSBANDRY, this)) {
            this.willSay = true;
        }
        McFriend.LOGGER.info("Боря: занялся животными (режим {})", Integer.valueOf(this.mode2));
    }

    @Override
    public void tick(BoryaEntity who) {
        if (!(who.getEntityWorld() instanceof ServerWorld) || this.mode2 < 0) {
            this.clearAway();
            return;
        }
        ServerWorld world3 = (ServerWorld)who.getEntityWorld();

        if (this.mode2 == MODE_FODDER_CHEST || this.mode2 == MODE_SHEARS_CHEST) {
            Predicate<ItemStack> filter = this.mode2 == MODE_SHEARS_CHEST
                ? THIS_SHEARS
                : fodderFor(this.forFodder);
            int howMany = this.mode2 == MODE_SHEARS_CHEST ? 1 : 8;
            ToTheChest.Result result = this.toChest.tick(world3, who, boxN -> HouseholdChests.takeFromBoxN(who, boxN, filter, howMany));
            if (result == ToTheChest.Result.GO) {
                return;
            }
            if (result == ToTheChest.Result.NOT_STEPPED_TO) {
                this.noChestTo = world3.getTime() + 400L;
            }
            this.nextTask(world3, who);
            return;
        }

        if (this.mode2 == MODE_HAIRCUT) {
            this.tickHaircut(world3, who);
            return;
        }

        this.tickFodder(world3, who);
    }

    @Override
    public void end(BoryaEntity who) {
        if (who.getEntityWorld() instanceof ServerWorld) {
            ServerWorld world3 = (ServerWorld)who.getEntityWorld();
            this.toChest.closes2(world3);
            int lvl = SkillTiers.tier(OpenSkills.HERD);
            long pause = Math.max(80L, 240L - (long)lvl * 30L);
            if (BranchPerks.exists(OpenSkills.HERD, BranchPerks.APPLE)) {
                pause = (long)((double)pause * 0.8);
            }
            if (OpenSkills.opens(OpenSkills.BORYA, BoryaSkills.BEAST)) {
                pause = (long)((double)pause * 0.9);
            }
            this.trackTimeN = world3.getTime() + pause;
        }
        who.resetRequestWordBeast();
        this.clearAway();
    }

    @Override
    public boolean done(BoryaEntity who) {
        return this.mode2 < 0;
    }

    private void tickFodder(ServerWorld world3, BoryaEntity who) {
        AnimalEntity goals2 = this.alongFodderFirst ? this.second : this.first;
        if (goals2 == null || !readyTowardBreeding(goals2)) {
            this.nextTask(world3, who);
            return;
        }
        if (who.squaredDistanceTo((Entity)goals2) > TOOK_OUT) {
            this.parcel.toward(who, goals2.getBlockPos(), goals2.getPos(), 1.5);
            return;
        }

        who.stop();
        Gaze.eye3(who, goals2.getCameraPosVec(1.0f));
        if (!this.willSay && Remark.say2(who, Lines.HUSBANDRY, this)) {
            this.willSay = true;
        }

        Predicate<ItemStack> fodder = fodderFor(goals2);
        boolean save = BranchPerks.exists(OpenSkills.HERD, BranchPerks.GOLD_CARROT) && who.getRandom().nextDouble() < 0.35;
        if (!HouseholdChests.existsInSack(who, fodder)) {
            this.nextTask(world3, who);
            return;
        }
        if (!save && !HouseholdChests.spendConsumable(who, fodder, 1)) {
            this.nextTask(world3, who);
            return;
        }

        who.swingHand(Hand.MAIN_HAND);
        PlayerEntity masterN = HouseholdChests.playerNearby(who, 32.0);
        goals2.lovePlayer(masterN);
        world3.playSound(null, goals2.getBlockPos(), SoundEvents.ENTITY_GENERIC_EAT, SoundCategory.NEUTRAL, 0.8f, 1.0f);
        world3.spawnParticles((ParticleEffect)ParticleTypes.HEART, goals2.getX(), goals2.getY() + (double)goals2.getHeight() * 0.8, goals2.getZ(), 6, 0.35, 0.25, 0.35, 0.02);

        if (!this.alongFodderFirst) {
            this.alongFodderFirst = true;
            this.parcel.reset();
            return;
        }

        this.steamReady++;
        this.countedPoints(who);
        if (this.steamReady >= this.limitSteam()) {
            this.clearAway();
            return;
        }
        this.nextTask(world3, who);
    }

    private void tickHaircut(ServerWorld world3, BoryaEntity who) {
        if (this.sheep == null || !this.sheep.isAlive() || !this.sheep.isShearable() || !HouseholdChests.existsInSack(who, THIS_SHEARS)) {
            this.nextTask(world3, who);
            return;
        }
        if (who.squaredDistanceTo((Entity)this.sheep) > TOOK_OUT) {
            this.parcel.toward(who, this.sheep.getBlockPos(), this.sheep.getPos(), 1.5);
            return;
        }

        who.stop();
        Gaze.eye3(who, this.sheep.getCameraPosVec(1.0f));
        if (!this.willSay && Remark.say2(who, Lines.HUSBANDRY, this)) {
            this.willSay = true;
        }

        who.swingHand(Hand.MAIN_HAND);
        this.sheep.sheared(SoundCategory.NEUTRAL);
        HouseholdChests.wearTool(who, THIS_SHEARS);
        world3.spawnParticles((ParticleEffect)ParticleTypes.HAPPY_VILLAGER, this.sheep.getX(), this.sheep.getY() + 0.7, this.sheep.getZ(), 5, 0.3, 0.2, 0.3, 0.02);

        Box nearby = this.sheep.getBoundingBox().expand(2.0);
        for (ItemEntity drop : world3.getEntitiesByClass(ItemEntity.class, nearby, ItemEntity::isAlive)) {
            ItemStack st = drop.getStack().copy();
            drop.remove();
            HouseholdChests.placedThing(who, st);
        }

        this.steamReady++;
        this.countedPoints(who);
        if (this.steamReady >= this.limitSteam()) {
            this.clearAway();
            return;
        }
        this.nextTask(world3, who);
    }

    private void countedPoints(BoryaEntity who) {
        this.onPrepPoints++;
        if (this.onPrepPoints >= 2) {
            this.onPrepPoints = 0;
            BranchPoints.earned2(who, OpenSkills.HERD, 1);
        }
    }

    private void nextTask(ServerWorld world3, BoryaEntity who) {
        BlockPos ts = HouseholdChests.center(who);
        if (ts == null || !this.foundWork(world3, who, ts)) {
            this.clearAway();
            return;
        }
        this.alongFodderFirst = false;
        this.parcel.reset();
        if (this.mode2 == MODE_FODDER_CHEST || this.mode2 == MODE_SHEARS_CHEST) {
            this.toChest.began2(who, this.chest);
        }
    }

    private boolean foundWork(ServerWorld world3, BoryaEntity who, BlockPos center) {
        this.mode2 = -1;
        this.first = null;
        this.second = null;
        this.sheep = null;
        this.chest = null;
        this.forFodder = null;

        double r = 8.0 + 2.0 * (double)SkillTiers.tier(OpenSkills.HERD);
        Box zones = new Box(center).expand(r, 4.0, r);
        List<AnimalEntity> beast = world3.getEntitiesByClass(AnimalEntity.class, zones, Husbandry::readyTowardBreeding);

        AnimalEntity candidateWithoutFodder = null;
        for (int i = 0; i < beast.size(); i++) {
            AnimalEntity a = beast.get(i);
            Predicate<ItemStack> fodder = fodderFor(a);
            int inSack = HouseholdChests.howManyInSack(who, fodder);
            for (int j = i + 1; j < beast.size(); j++) {
                AnimalEntity b = beast.get(j);
                if (a.getType() == b.getType() && a.squaredDistanceTo((Entity)b) <= 64.0) {
                    if (inSack >= 2) {
                        this.mode2 = MODE_FODDER;
                        this.first = a;
                        this.second = b;
                        return true;
                    }
                    if (candidateWithoutFodder == null) {
                        candidateWithoutFodder = a;
                    }
                }
            }
        }

        boolean mayHaircut = BranchPerks.exists(OpenSkills.HERD, BranchPerks.WHEAT);
        SheepEntity candidateSheep = null;
        if (mayHaircut) {
            List<SheepEntity> sheep = world3.getEntitiesByClass(SheepEntity.class, zones, o -> o.isAlive() && o.isShearable());
            if (!sheep.isEmpty()) {
                candidateSheep = sheep.get(0);
                if (HouseholdChests.existsInSack(who, THIS_SHEARS)) {
                    this.mode2 = MODE_HAIRCUT;
                    this.sheep = candidateSheep;
                    return true;
                }
            }
        }

        if (world3.getTime() >= this.noChestTo) {
            if (candidateWithoutFodder != null) {
                BlockPos boxN = HouseholdChests.foundChest(who, world3, fodderFor(candidateWithoutFodder));
                if (boxN != null) {
                    this.mode2 = MODE_FODDER_CHEST;
                    this.chest = boxN;
                    this.forFodder = candidateWithoutFodder;
                    return true;
                }
            }
            if (candidateSheep != null) {
                BlockPos boxN = HouseholdChests.foundChest(who, world3, THIS_SHEARS);
                if (boxN != null) {
                    this.mode2 = MODE_SHEARS_CHEST;
                    this.chest = boxN;
                    return true;
                }
            }
            if (candidateWithoutFodder != null || candidateSheep != null) {
                this.noChestTo = world3.getTime() + 400L;
            }
        }

        if (candidateWithoutFodder != null || candidateSheep != null) {
            this.sayNotGrip(who, world3);
        }
        return false;
    }

    private void sayNotGrip(BoryaEntity who, ServerWorld world3) {
        if (world3.getTime() >= this.sayNoAfter && Remark.say2(who, Lines.HUSBANDRY_NO, this)) {
            this.sayNoAfter = world3.getTime() + 1200L;
        }
    }

    private static boolean readyTowardBreeding(AnimalEntity a) {
        if (!a.isAlive() || a.isBaby() || a.getBreedingAge() != 0 || a.isInLove()) {
            return false;
        }
        return !(a instanceof TameableEntity && ((TameableEntity)a).isInSittingPose());
    }

    private static Predicate<ItemStack> fodderFor(AnimalEntity a) {
        return s -> !s.isEmpty()
            && s.getItem() != Items.GOLDEN_APPLE
            && s.getItem() != Items.ENCHANTED_GOLDEN_APPLE
            && a != null
            && a.isBreedingItem(s);
    }

    private int limitSteam() {
        int lvl = SkillTiers.tier(OpenSkills.HERD);
        int steam = 1 + Math.max(0, lvl - 2);
        if (BranchPerks.exists(OpenSkills.HERD, BranchPerks.GOLD_CARROT)) {
            steam++;
        }
        return steam;
    }

    private void clearAway() {
        this.mode2 = -1;
        this.first = null;
        this.second = null;
        this.sheep = null;
        this.chest = null;
        this.forFodder = null;
        this.alongFodderFirst = false;
        this.parcel.reset();
    }
}
