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
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.Sheep;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ShearsItem;
import net.minecraft.world.phys.AABB;

/** Разведение животных кормом и стрижка овец ножницами. */
public final class Husbandry implements Task {
    static final int RANK = 2;
    private static final double TOOK_OUT = 7.84;
    private static final Predicate<ItemStack> THIS_SHEARS = s -> !s.isEmpty() && s.getItem() instanceof ShearsItem;

    private enum Mode {
        FODDER,
        HAIRCUT,
        FODDER_FROM_CHEST,
        SHEARS_FROM_CHEST
    }

    private Mode mode2;
    private Animal first;
    private Animal second;
    private Sheep sheep;
    private boolean alongFodderFirst;
    private int steamReady;
    private int onPrepPoints;
    private long trackTimeN;
    private long noChestTo;
    private long sayNoAfter;
    private boolean willSay;
    private BlockPos chest;
    private Animal forFodder;
    private final Parcel parcel = new Parcel();
    private final ToTheChest toChest = new ToTheChest();

    @Override
    public String name() {
        return "помогает разводить зверей";
    }

    @Override
    public String doing() {
        if (this.mode2 == Mode.HAIRCUT && this.sheep != null) {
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
        if (!(who.level() instanceof ServerLevel world3)) {
            return false;
        }
        boolean ask = who.askedBeast2();
        if (!ask && world3.getGameTime() < this.trackTimeN) {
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
        if (this.mode2 == Mode.FODDER_FROM_CHEST || this.mode2 == Mode.SHEARS_FROM_CHEST) {
            this.toChest.began2(who, this.chest);
        } else if (Remark.say2(who, Lines.HUSBANDRY, this)) {
            this.willSay = true;
        }
        McFriend.LOGGER.info("Боря: занялся животными (режим {})", this.mode2);
    }

    @Override
    public void tick(BoryaEntity who) {
        if (!(who.level() instanceof ServerLevel world3) || this.mode2 == null) {
            this.clearAway();
            return;
        }

        if (this.mode2 == Mode.FODDER_FROM_CHEST || this.mode2 == Mode.SHEARS_FROM_CHEST) {
            Predicate<ItemStack> filter = this.mode2 == Mode.SHEARS_FROM_CHEST
                ? THIS_SHEARS
                : fodderFor(this.forFodder);
            int howMany = this.mode2 == Mode.SHEARS_FROM_CHEST ? 1 : 8;
            ToTheChest.Result result = this.toChest.tick(world3, who, boxN -> HouseholdChests.takeFromBoxN(who, boxN, filter, howMany));
            if (result == ToTheChest.Result.GO) {
                return;
            }
            if (result == ToTheChest.Result.NOT_STEPPED_TO) {
                this.noChestTo = world3.getGameTime() + 400L;
            }
            this.nextTask(world3, who);
            return;
        }

        if (this.mode2 == Mode.HAIRCUT) {
            this.tickHaircut(world3, who);
            return;
        }

        this.tickFodder(world3, who);
    }

    @Override
    public void end(BoryaEntity who) {
        if (who.level() instanceof ServerLevel world3) {
            this.toChest.closes2(world3);
            int lvl = SkillTiers.tier(OpenSkills.HERD);
            long pause = Math.max(80L, 240L - lvl * 30L);
            if (BranchPerks.exists(OpenSkills.HERD, BranchPerks.APPLE)) {
                pause = (long)(pause * 0.8);
            }
            if (OpenSkills.opens(OpenSkills.BORYA, BoryaSkills.BEAST)) {
                pause = (long)(pause * 0.9);
            }
            this.trackTimeN = world3.getGameTime() + pause;
        }
        who.resetRequestWordBeast();
        this.clearAway();
    }

    @Override
    public boolean done(BoryaEntity who) {
        return this.mode2 == null;
    }

    private void tickFodder(ServerLevel world3, BoryaEntity who) {
        Animal goals2 = this.alongFodderFirst ? this.second : this.first;
        if (goals2 == null || !readyTowardBreeding(goals2)) {
            this.nextTask(world3, who);
            return;
        }
        if (who.distanceToSqr(goals2) > TOOK_OUT) {
            this.parcel.toward(who, goals2.blockPosition(), goals2.position(), 1.5);
            return;
        }

        who.stop();
        Gaze.eye3(who, goals2.getEyePosition());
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

        who.swing(InteractionHand.MAIN_HAND);
        Player masterN = HouseholdChests.playerNearby(who, 32.0);
        goals2.setInLove(masterN);
        world3.playSound(null, goals2.blockPosition(), SoundEvents.GENERIC_EAT, SoundSource.NEUTRAL, 0.8F, 1.0F);
        world3.sendParticles(ParticleTypes.HEART, goals2.getX(), goals2.getY() + goals2.getBbHeight() * 0.8, goals2.getZ(), 6, 0.35, 0.25, 0.35, 0.02);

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

    private void tickHaircut(ServerLevel world3, BoryaEntity who) {
        if (this.sheep == null || !this.sheep.isAlive() || !this.sheep.readyForShearing() || !HouseholdChests.existsInSack(who, THIS_SHEARS)) {
            this.nextTask(world3, who);
            return;
        }
        if (who.distanceToSqr(this.sheep) > TOOK_OUT) {
            this.parcel.toward(who, this.sheep.blockPosition(), this.sheep.position(), 1.5);
            return;
        }

        who.stop();
        Gaze.eye3(who, this.sheep.getEyePosition());
        if (!this.willSay && Remark.say2(who, Lines.HUSBANDRY, this)) {
            this.willSay = true;
        }

        who.swing(InteractionHand.MAIN_HAND);
        this.sheep.shear(SoundSource.NEUTRAL);
        HouseholdChests.wearTool(who, THIS_SHEARS);
        world3.sendParticles(ParticleTypes.HAPPY_VILLAGER, this.sheep.getX(), this.sheep.getY() + 0.7, this.sheep.getZ(), 5, 0.3, 0.2, 0.3, 0.02);

        AABB nearby = this.sheep.getBoundingBox().inflate(2.0);
        for (ItemEntity drop : world3.getEntitiesOfClass(ItemEntity.class, nearby, ItemEntity::isAlive)) {
            ItemStack st = drop.getItem().copy();
            drop.discard();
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

    private void nextTask(ServerLevel world3, BoryaEntity who) {
        BlockPos ts = HouseholdChests.center(who);
        if (ts == null || !this.foundWork(world3, who, ts)) {
            this.clearAway();
            return;
        }
        this.alongFodderFirst = false;
        this.parcel.reset();
        if (this.mode2 == Mode.FODDER_FROM_CHEST || this.mode2 == Mode.SHEARS_FROM_CHEST) {
            this.toChest.began2(who, this.chest);
        }
    }

    private boolean foundWork(ServerLevel world3, BoryaEntity who, BlockPos center) {
        this.mode2 = null;
        this.first = null;
        this.second = null;
        this.sheep = null;
        this.chest = null;
        this.forFodder = null;

        double r = 8.0 + 2.0 * SkillTiers.tier(OpenSkills.HERD);
        AABB zones = new AABB(center).inflate(r, 4.0, r);
        List<Animal> beast = world3.getEntitiesOfClass(Animal.class, zones, Husbandry::readyTowardBreeding);

        Animal candidateWithoutFodder = null;
        for (int i = 0; i < beast.size(); i++) {
            Animal a = beast.get(i);
            Predicate<ItemStack> fodder = fodderFor(a);
            int inSack = HouseholdChests.howManyInSack(who, fodder);
            for (int j = i + 1; j < beast.size(); j++) {
                Animal b = beast.get(j);
                if (a.getClass() == b.getClass() && a.distanceToSqr(b) <= 64.0) {
                    if (inSack >= 2) {
                        this.mode2 = Mode.FODDER;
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
        Sheep candidateSheep = null;
        if (mayHaircut) {
            List<Sheep> sheep = world3.getEntitiesOfClass(Sheep.class, zones, o -> o.isAlive() && o.readyForShearing());
            if (!sheep.isEmpty()) {
                candidateSheep = sheep.get(0);
                if (HouseholdChests.existsInSack(who, THIS_SHEARS)) {
                    this.mode2 = Mode.HAIRCUT;
                    this.sheep = candidateSheep;
                    return true;
                }
            }
        }

        if (world3.getGameTime() >= this.noChestTo) {
            if (candidateWithoutFodder != null) {
                BlockPos boxN = HouseholdChests.foundChest(who, world3, fodderFor(candidateWithoutFodder));
                if (boxN != null) {
                    this.mode2 = Mode.FODDER_FROM_CHEST;
                    this.chest = boxN;
                    this.forFodder = candidateWithoutFodder;
                    return true;
                }
            }
            if (candidateSheep != null) {
                BlockPos boxN = HouseholdChests.foundChest(who, world3, THIS_SHEARS);
                if (boxN != null) {
                    this.mode2 = Mode.SHEARS_FROM_CHEST;
                    this.chest = boxN;
                    return true;
                }
            }
            if (candidateWithoutFodder != null || candidateSheep != null) {
                this.noChestTo = world3.getGameTime() + 400L;
            }
        }

        if (candidateWithoutFodder != null || candidateSheep != null) {
            this.sayNotGrip(who, world3);
        }
        return false;
    }

    private void sayNotGrip(BoryaEntity who, ServerLevel world3) {
        if (world3.getGameTime() >= this.sayNoAfter && Remark.say2(who, Lines.HUSBANDRY_NO, this)) {
            this.sayNoAfter = world3.getGameTime() + 1200L;
        }
    }

    private static boolean readyTowardBreeding(Animal a) {
        if (!a.isAlive() || a.isBaby() || a.getAge() != 0 || a.isInLove()) {
            return false;
        }
        return !(a instanceof TamableAnimal t && t.isOrderedToSit());
    }

    private static Predicate<ItemStack> fodderFor(Animal a) {
        return s -> !s.isEmpty()
            && !s.is(Items.GOLDEN_APPLE)
            && !s.is(Items.ENCHANTED_GOLDEN_APPLE)
            && a != null
            && a.isFood(s);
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
        this.mode2 = null;
        this.first = null;
        this.second = null;
        this.sheep = null;
        this.chest = null;
        this.forFodder = null;
        this.alongFodderFirst = false;
        this.parcel.reset();
    }
}
