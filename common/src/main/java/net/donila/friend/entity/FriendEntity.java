package net.donila.friend.entity;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import net.donila.friend.platform.Platform;
import net.donila.friend.McFriend;
import net.donila.friend.debug.PathReport;
import net.donila.friend.mind.Mind;
import net.donila.friend.mind.Prompt;
import net.donila.friend.mind.Settings;
import net.donila.friend.perception.Descriptions;
import net.donila.friend.perception.Eyes;
import net.donila.friend.talk.Language;
import net.donila.friend.talk.PlayerLanguage;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier.Builder;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.PanicGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.WrappedGoal;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.phys.Vec3;

public class FriendEntity extends PathfinderMob {
    private static final int LOOK_INTERVAL = 5;
    private final Set<Block> known = new HashSet<>();
    private final Mind mind = new Mind();
    private int sinceLastLook = 0;
    private boolean staying = false;
    private final SimpleContainer bag = new SimpleContainer(27);
    private boolean lookRequested = false;
    private BlockPos miningTarget;
    private final Set<BlockPos> spotted = new HashSet<>();
    private static final double FORGET_DISTANCE = 24.0;
    private final Set<BlockPos> shelved = new HashSet<>();
    private static final int RECHECK_PER_LOOK = 3;
    private static final int SWING_DURATION = 6;
    private Vec3 lastSpot;
    private int stillTicks;
    private int stuckReports;
    private static final int REPORT_INTERVAL = 10;
    private static final double REPORT_RANGE = 64.0;
    private int sinceReport;
    private static final String SEP = System.lineSeparator() + "  ";
    private int sinceExplain;
    private String lastExplained = "";

    public FriendEntity(EntityType<? extends PathfinderMob> type, Level level) {
        super(type, level);
        this.setCanPickUpLoot(true);
    }

    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new PanicGoal(this, 1.5));
        this.goalSelector.addGoal(2, new PickUpGoal(this));
        this.goalSelector.addGoal(3, new MineGoal(this));
        this.goalSelector.addGoal(4, new SearchGoal(this) {
            @Override
            public boolean canUse() {
                return !FriendEntity.this.staying && super.canUse();
            }
        });
        this.goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 1.0) {
            public boolean canUse() {
                return !FriendEntity.this.staying && !FriendEntity.this.isWorking() && super.canUse();
            }
        });
        this.goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.goalSelector.addGoal(7, new RandomLookAroundGoal(this));
    }

    protected InteractionResult mobInteract(Player player, InteractionHand hand) {
        if (!this.level().isClientSide()) {
            ItemStack offered = player.getItemInHand(hand);
            if (MineGoal.isPickaxe(offered)) {
                ItemStack had = this.getItemBySlot(EquipmentSlot.MAINHAND);
                this.setItemSlot(EquipmentSlot.MAINHAND, offered.copyWithCount(1));
                offered.shrink(1);
                if (!had.isEmpty()) {
                    this.spawnAtLocation(had);
                }

                player.sendSystemMessage(Component.literal(PlayerLanguage.tr(player, "<Друг> Дай сюда. Я попробую этой штукой.")));
                return InteractionResult.SUCCESS;
            }

            this.staying = !this.staying;
            this.getNavigation().stop();
            player.sendSystemMessage(Component.literal(PlayerLanguage.tr(player, this.staying ? "<Друг> Хорошо, стою здесь." : "<Друг> Ладно, пойду побродить.")));
        }

        return InteractionResult.sidedSuccess(this.level().isClientSide());
    }

    public boolean removeWhenFarAway(double distanceSquared) {
        return false;
    }

    public void tick() {
        super.tick();
        if (this.swinging) {
            this.swingTime++;
            if (this.swingTime >= 6) {
                this.swingTime = 0;
                this.swinging = false;
            }
        } else {
            this.swingTime = 0;
        }

        this.attackAnim = this.swingTime / 6.0F;
    }

    private void watchForFreeze() {
        Vec3 here = this.position();
        if (this.lastSpot != null && here.distanceToSqr(this.lastSpot) < 0.01) {
            this.stillTicks++;
        } else {
            this.stillTicks = 0;
        }

        this.lastSpot = here;
        if (this.stillTicks >= 60 && this.stillTicks % 60 == 0 && this.stuckReports <= 12) {
            this.stuckReports++;
            StringBuilder running = new StringBuilder();

            for (WrappedGoal w : this.goalSelector.getAvailableGoals()) {
                if (w.isRunning()) {
                    running.append(w.getGoal().getClass().getSimpleName()).append('(').append(w.getPriority()).append(") ");
                }
            }

            String mine = this.miningTarget == null
                ? "нет"
                : this.miningTarget.toShortString()
                    + " дист="
                    + String.format("%.1f", this.getEyePosition().distanceTo(Vec3.atCenterOf(this.miningTarget)))
                    + " путь="
                    + this.canWalkTo(this.miningTarget);
            McFriend.LOGGER
                .info(
                    "ЗАЛИП {}с | цели: {}| руда: {} | навигация: done={} stuck={} цель={} | отложено={}",
                    new Object[]{
                        this.stillTicks / 20,
                        running,
                        mine,
                        this.getNavigation().isDone(),
                        this.getNavigation().isStuck(),
                        this.getNavigation().getTargetPos(),
                        this.shelved.size()
                    }
                );
        }
    }

    private void reportPaths() {
        if (Settings.get().showPaths && ++this.sinceReport >= 10) {
            this.sinceReport = 0;
            if (this.level() instanceof ServerLevel server) {
                BlockPos var12 = null;
                double best = Double.MAX_VALUE;

                for (BlockPos pos : this.shelved) {
                    double d = this.distanceToSqr(Vec3.atCenterOf(pos));
                    if (d < best) {
                        best = d;
                        var12 = pos;
                    }
                }

                Path deadEnd = var12 == null ? null : this.getNavigation().createPath(var12, 0);
                Path walking = this.getNavigation().getPath();
                List<BlockPos> rejected = new ArrayList<>(this.shelved);
                List<BlockPos> queued = new ArrayList<>();

                for (BlockPos pos : this.spotted) {
                    if (!this.shelved.contains(pos) && !pos.equals(this.miningTarget)) {
                        queued.add(pos);
                    }
                }

                PathReport report = new PathReport(
                    this.getId(),
                    PathReport.pointsOf(walking),
                    walking == null ? 0 : walking.getNextNodeIndex(),
                    PathReport.pointsOf(deadEnd),
                    this.miningTarget,
                    rejected,
                    queued
                );

                for (ServerPlayer player : server.players()) {
                    if (player.distanceToSqr(this) < 4096.0) {
                        Platform.get().sendToPlayer(player, report);
                    }
                }
            }
        }
    }

    protected void customServerAiStep() {
        super.customServerAiStep();
        this.watchForFreeze();
        this.reportPaths();
        Player nearby = this.level().getNearestPlayer(this, Settings.get().hearingRange);
        String answer = this.mind.take();
        if (answer != null && nearby != null) {
            this.speak(nearby, answer);
        }

        if (++this.sinceLastLook >= 5 || this.lookRequested) {
            this.sinceLastLook = 0;
            this.lookRequested = false;
            Eyes.Sighting fresh = null;
            List<Eyes.Sighting> seen = Eyes.look(this);

            for (Eyes.Sighting sighting : seen) {
                this.spotted.add(sighting.pos());
                if (!this.known.contains(sighting.block()) && (fresh == null || sighting.distance() < fresh.distance())) {
                    fresh = sighting;
                }
            }

            this.miningTarget = this.pickMiningTarget();
            this.explain(seen, this.miningTarget);
            if (fresh != null && nearby != null && !this.mind.isThinking()) {
                if (Settings.get().enabled) {
                    this.known.add(fresh.block());
                    boolean bright = this.level().getMaxLocalRawBrightness(this.blockPosition()) >= 8;
                    boolean english = !Language.isRussian(PlayerLanguage.code(nearby));
                    String situation = Prompt.noticed(fresh, bright, english);
                    if (!this.mind.ask(nearby.getName().getString(), null, situation, english)) {
                        this.speak(
                            nearby,
                            english
                                ? "Hey, look — " + Descriptions.of(fresh.block(), true) + ". What is this?"
                                : "Слушай, тут " + Descriptions.of(fresh.block()) + ". Что это?"
                        );
                    }
                }
            }
        }
    }

    public boolean wantsToPickUp(ItemStack stack) {
        return this.bag.canAddItem(stack);
    }

    public void collect(ItemEntity item) {
        this.pickUpItem(item);
    }

    protected void pickUpItem(ItemEntity item) {
        ItemStack stack = item.getItem();
        ItemStack left = this.bag.addItem(stack.copy());
        if (left.getCount() != stack.getCount()) {
            this.onItemPickup(item);
            this.take(item, stack.getCount() - left.getCount());
            this.playSound(SoundEvents.ITEM_PICKUP, 0.2F, 1.6F);
            if (left.isEmpty()) {
                item.discard();
            } else {
                item.setItem(left);
            }
        }
    }

    public SimpleContainer getBag() {
        return this.bag;
    }

    public void addAdditionalSaveData(CompoundTag nbt) {
        super.addAdditionalSaveData(nbt);
        nbt.put("Bag", this.bag.createTag(this.registryAccess()));
    }

    public void readAdditionalSaveData(CompoundTag nbt) {
        super.readAdditionalSaveData(nbt);
        this.bag.fromTag(nbt.getList("Bag", 10), this.registryAccess());
    }

    public void requestLook() {
        this.lookRequested = true;
    }

    public boolean isWorking() {
        return this.hasPickaxe();
    }

    public boolean hasPickaxe() {
        return MineGoal.isPickaxe(this.getItemBySlot(EquipmentSlot.MAINHAND));
    }

    public BlockPos getMiningTarget() {
        return this.miningTarget;
    }

    private BlockPos pickMiningTarget() {
        this.spotted.removeIf(posx -> !Eyes.isOre(this.level().getBlockState(posx)) || this.distanceToSqr(Vec3.atCenterOf(posx)) > 576.0);
        this.shelved.retainAll(this.spotted);
        List<BlockPos> candidates = new ArrayList<>(this.spotted);
        candidates.sort(Comparator.comparingDouble(p -> this.distanceToSqr(Vec3.atCenterOf(p))));
        int rechecked = 0;
        Iterator var3 = candidates.iterator();

        BlockPos pos;
        while (true) {
            if (!var3.hasNext()) {
                return null;
            }

            pos = (BlockPos)var3.next();
            if (!this.shelved.contains(pos)) {
                break;
            }

            if (rechecked < 3) {
                rechecked++;
                if (this.canWalkTo(pos)) {
                    this.shelved.remove(pos);
                    break;
                }
            }
        }

        return pos;
    }

    public Set<BlockPos> getSpotted() {
        return this.spotted;
    }

    public boolean isShelved(BlockPos pos) {
        return this.shelved.contains(pos);
    }

    public void forgetMiningTarget(BlockPos pos) {
        if (pos != null) {
            this.shelved.add(pos.immutable());
        }

        this.miningTarget = null;
    }

    public void onMined(BlockPos pos) {
        this.shelved.remove(pos);
        this.spotted.remove(pos);
        this.miningTarget = null;
    }

    public boolean canWalkTo(BlockPos pos) {
        if (this.getEyePosition().distanceTo(Vec3.atCenterOf(pos)) <= 3.2) {
            return true;
        }

        Path path = this.getNavigation().createPath(pos, 1);
        return path != null && path.canReach();
    }

    private void explain(List<Eyes.Sighting> seen, BlockPos chosen) {
        if (Settings.get().explain && ++this.sinceExplain >= 20) {
            this.sinceExplain = 0;
            if (seen.isEmpty()) {
                this.lastExplained = "";
            } else {
                StringBuilder sb = new StringBuilder();
                if (!this.hasPickaxe()) {
                    sb.append("нет кирки — не копает вообще. ");
                }

                for (Eyes.Sighting s : seen) {
                    String name = BuiltInRegistries.BLOCK.getKey(s.block()).getPath();
                    sb.append(SEP)
                        .append(name)
                        .append(' ')
                        .append(s.pos().toShortString())
                        .append(" в ")
                        .append(String.format("%.1f", s.distance()))
                        .append(" бл — ");
                    if (this.shelved.contains(s.pos())) {
                        sb.append("ОТЛОЖЕНА: дороги не было, жду появления");
                    } else if (!this.canWalkTo(s.pos())) {
                        sb.append("НЕ ДОЙТИ: путь не строится");
                    } else if (s.pos().equals(chosen)) {
                        sb.append("ЦЕЛЬ — иду копать");
                    } else {
                        sb.append("годна, но есть ближе");
                    }
                }

                String text = sb.toString();
                if (!text.equals(this.lastExplained)) {
                    this.lastExplained = text;
                    McFriend.LOGGER.info("ВИЖУ РУДУ: {}", text);
                }
            }
        }
    }

    private void speak(Player listener, String line) {
        listener.sendSystemMessage(Component.literal(PlayerLanguage.tr(listener, "<Друг>") + " " + line));
    }

    public static Builder createAttributes() {
        return Mob.createMobAttributes().add(Attributes.MAX_HEALTH, 20.0).add(Attributes.MOVEMENT_SPEED, 0.25);
    }
}
