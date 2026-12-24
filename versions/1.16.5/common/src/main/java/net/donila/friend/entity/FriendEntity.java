/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.entity;
import net.donila.friend.platform.Platform;
import net.donila.friend.shim.Stacks;
import net.minecraft.text.LiteralText;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.donila.friend.McFriend;
import net.donila.friend.debug.PathReport;
import net.donila.friend.entity.MineGoal;
import net.donila.friend.entity.PickUpGoal;
import net.donila.friend.entity.SearchGoal;
import net.donila.friend.mind.Settings;
import net.donila.friend.perception.Descriptions;
import net.donila.friend.perception.Eyes;
import net.donila.friend.talk.Language;
import net.donila.friend.talk.PlayerLanguage;
import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.ai.goal.EscapeDangerGoal;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.entity.ai.goal.LookAroundGoal;
import net.minecraft.entity.ai.goal.LookAtEntityGoal;
import net.minecraft.entity.ai.goal.PrioritizedGoal;
import net.minecraft.entity.ai.goal.SwimGoal;
import net.minecraft.entity.ai.goal.WanderAroundFarGoal;
import net.minecraft.entity.ai.pathing.Path;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.mob.PathAwareEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.donila.friend.net.CustomPayload;
import net.minecraft.util.registry.Registry;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.Vec3i;
import net.minecraft.world.World;

public class FriendEntity
extends PathAwareEntity {
    private static final int LOOK_INTERVAL = 5;
    private final Set<Block> known = new HashSet<Block>();
    private int sinceLastLook = 0;
    private boolean staying = false;
    private final SimpleInventory bag = new SimpleInventory(27);
    private boolean lookRequested = false;
    private BlockPos miningTarget;
    private final Set<BlockPos> spotted = new HashSet<BlockPos>();
    private static final double FORGET_DISTANCE = 24.0;
    private final Set<BlockPos> shelved = new HashSet<BlockPos>();
    private static final int RECHECK_PER_LOOK = 3;
    private static final int SWING_DURATION = 6;
    private Vec3d lastSpot;
    private int stillTicks;
    private int stuckReports;
    private static final int REPORT_INTERVAL = 10;
    private static final double REPORT_RANGE = 64.0;
    private int sinceReport;
    private static final String SEP = System.lineSeparator() + "  ";
    private int sinceExplain;
    private String lastExplained = "";

    public FriendEntity(EntityType<? extends PathAwareEntity> type, World level) {
        super(type, level);
        this.setCanPickUpLoot(true);
    }

    protected void initGoals() {
        this.goalSelector.add(0, (Goal)new SwimGoal((MobEntity)this));
        this.goalSelector.add(1, (Goal)new EscapeDangerGoal((PathAwareEntity)this, 1.5));
        this.goalSelector.add(2, (Goal)new PickUpGoal(this));
        this.goalSelector.add(3, (Goal)new MineGoal(this));
        this.goalSelector.add(4, (Goal)new SearchGoal(this){

            @Override
            public boolean canStart() {
                return !FriendEntity.this.staying && super.canStart();
            }
        });
        this.goalSelector.add(5, (Goal)new WanderAroundFarGoal(this, 1.0){

            public boolean canStart() {
                return !FriendEntity.this.staying && !FriendEntity.this.isWorking() && super.canStart();
            }
        });
        this.goalSelector.add(6, (Goal)new LookAtEntityGoal((MobEntity)this, PlayerEntity.class, 8.0f));
        this.goalSelector.add(7, (Goal)new LookAroundGoal((MobEntity)this));
    }

    protected ActionResult interactMob(PlayerEntity player, Hand hand) {
        if (!this.getEntityWorld().isClient()) {
            ItemStack offered = player.getStackInHand(hand);
            if (MineGoal.isPickaxe(offered)) {
                ItemStack had = this.getEquippedStack(EquipmentSlot.MAINHAND);
                this.equipStack(EquipmentSlot.MAINHAND, Stacks.copyWithCount(offered, 1));
                offered.decrement(1);
                if (!had.isEmpty()) {
                    this.dropStack(had);
                }
                player.sendMessage((Text)new LiteralText(PlayerLanguage.tr(player, "<Друг> Дай сюда. Я попробую этой штукой.")), false);
                return ActionResult.SUCCESS;
            }
            this.staying = !this.staying;
            this.getNavigation().stop();
            player.sendMessage((Text)new LiteralText(PlayerLanguage.tr(player, this.staying ? "<Друг> Хорошо, стою здесь." : "<Друг> Ладно, пойду побродить.")), false);
        }
        return ActionResult.success((boolean)this.getEntityWorld().isClient());
    }

    public boolean canImmediatelyDespawn(double distanceSquared) {
        return false;
    }

    public void tick() {
        super.tick();
        if (this.handSwinging) {
            ++this.handSwingTicks;
            if (this.handSwingTicks >= 6) {
                this.handSwingTicks = 0;
                this.handSwinging = false;
            }
        } else {
            this.handSwingTicks = 0;
        }
        this.handSwingProgress = (float)this.handSwingTicks / 6.0f;
    }

    private void watchForFreeze() {
        Vec3d here = this.getPos();
        this.stillTicks = this.lastSpot != null && here.squaredDistanceTo(this.lastSpot) < 0.01 ? ++this.stillTicks : 0;
        this.lastSpot = here;
        if (this.stillTicks < 60 || this.stillTicks % 60 != 0 || this.stuckReports > 12) {
            return;
        }
        ++this.stuckReports;
        StringBuilder running = new StringBuilder();
        this.goalSelector.getRunningGoals().forEach(w -> running.append(w.getGoal().getClass().getSimpleName()).append('(').append(w.getPriority()).append(") "));
        String mine = this.miningTarget == null ? "нет" : this.miningTarget.toShortString() + " дист=" + String.format("%.1f", new Vec3d(this.getX(), this.getEyeY(), this.getZ()).distanceTo(Vec3d.ofCenter((Vec3i)this.miningTarget))) + " путь=" + this.canWalkTo(this.miningTarget);
        McFriend.LOGGER.info("ЗАЛИП {}с | цели: {}| руда: {} | навигация: done={} stuck={} цель={} | отложено={}", new Object[]{this.stillTicks / 20, running, mine, this.getNavigation().isIdle(), this.getNavigation().isNearPathStartPos(), this.getNavigation().getTargetPos(), this.shelved.size()});
    }

    private void reportPaths() {
        if (!Settings.get().showPaths || ++this.sinceReport < 10) {
            return;
        }
        this.sinceReport = 0;
        World world = this.getEntityWorld();
        if (!(world instanceof ServerWorld)) {
            return;
        }
        ServerWorld server = (ServerWorld)world;
        BlockPos nearestBad = null;
        double best = Double.MAX_VALUE;
        for (BlockPos pos : this.shelved) {
            double d = this.squaredDistanceTo(Vec3d.ofCenter((Vec3i)pos));
            if (!(d < best)) continue;
            best = d;
            nearestBad = pos;
        }
        Path deadEnd = nearestBad == null ? null : this.getNavigation().findPathTo(nearestBad, 0);
        Path walking = this.getNavigation().getCurrentPath();
        ArrayList<BlockPos> rejected = new ArrayList<BlockPos>(this.shelved);
        ArrayList<BlockPos> queued = new ArrayList<BlockPos>();
        for (BlockPos pos : this.spotted) {
            if (this.shelved.contains(pos) || pos.equals(this.miningTarget)) continue;
            queued.add(pos);
        }
        PathReport report = new PathReport(this.getEntityId(), PathReport.pointsOf(walking), walking == null ? 0 : walking.getCurrentNodeIndex(), PathReport.pointsOf(deadEnd), this.miningTarget, rejected, queued);
        for (ServerPlayerEntity player : server.getPlayers()) {
            if (!(player.squaredDistanceTo((Entity)this) < 4096.0)) continue;
            Platform.get().sendToPlayer((ServerPlayerEntity)player, (CustomPayload)report);
        }
    }

    protected void mobTick() {
        super.mobTick();
        this.watchForFreeze();
        this.reportPaths();
        PlayerEntity nearby = this.getEntityWorld().getClosestPlayer((Entity)this, Settings.get().hearingRange);
        if (++this.sinceLastLook < 5 && !this.lookRequested) {
            return;
        }
        this.sinceLastLook = 0;
        this.lookRequested = false;
        Eyes.Sighting fresh = null;
        List<Eyes.Sighting> seen = Eyes.look(this);
        for (Eyes.Sighting sighting : seen) {
            this.spotted.add(sighting.pos());
            if (this.known.contains(sighting.block()) || fresh != null && !(sighting.distance() < fresh.distance())) continue;
            fresh = sighting;
        }
        this.miningTarget = this.pickMiningTarget();
        this.explain(seen, this.miningTarget);
        if (fresh == null || nearby == null) {
            return;
        }
        this.known.add(fresh.block());
        boolean english = !Language.isRussian(PlayerLanguage.code(nearby));
        this.speak(
            nearby,
            english
                ? "Hey, look — " + Descriptions.of(fresh.block(), true) + ". What is this?"
                : "Слушай, тут " + Descriptions.of(fresh.block()) + ". Что это?"
        );
    }

    public boolean canGather(ItemStack stack) {
        return this.bag.canInsert(stack);
    }

    public void collect(ItemEntity item) {
        this.loot(item);
    }

    protected void loot(ItemEntity item) {
        ItemStack stack = item.getStack();
        ItemStack left = this.bag.addStack(stack.copy());
        if (left.getCount() == stack.getCount()) {
            return;
        }
        this.sendPickup((Entity)item, stack.getCount() - left.getCount());
        this.playSound(SoundEvents.ENTITY_ITEM_PICKUP, 0.2f, 1.6f);
        if (left.isEmpty()) {
            item.remove();
        } else {
            item.setStack(left);
        }
    }

    public SimpleInventory getBag() {
        return this.bag;
    }

    public void writeCustomDataToNbt(NbtCompound nbt) {
        super.writeCustomDataToNbt(nbt);
        nbt.put("Bag", (NbtElement)this.bag.toNbtList());
    }

    public void readCustomDataFromNbt(NbtCompound nbt) {
        super.readCustomDataFromNbt(nbt);
        this.bag.readNbtList(nbt.getList("Bag", 10));
    }

    public void requestLook() {
        this.lookRequested = true;
    }

    public boolean isWorking() {
        return this.hasPickaxe();
    }

    public boolean hasPickaxe() {
        return MineGoal.isPickaxe(this.getEquippedStack(EquipmentSlot.MAINHAND));
    }

    public BlockPos getMiningTarget() {
        return this.miningTarget;
    }

    private BlockPos pickMiningTarget() {
        this.spotted.removeIf(pos -> !Eyes.isOre(this.getEntityWorld().getBlockState(pos)) || this.squaredDistanceTo(Vec3d.ofCenter((Vec3i)pos)) > 576.0);
        this.shelved.retainAll(this.spotted);
        ArrayList<BlockPos> candidates = new ArrayList<BlockPos>(this.spotted);
        candidates.sort(Comparator.comparingDouble(p -> this.squaredDistanceTo(Vec3d.ofCenter((Vec3i)p))));
        int rechecked = 0;
        for (BlockPos pos2 : candidates) {
            if (this.shelved.contains(pos2)) {
                if (rechecked >= 3) continue;
                ++rechecked;
                if (!this.canWalkTo(pos2)) continue;
                this.shelved.remove(pos2);
            }
            return pos2;
        }
        return null;
    }

    public Set<BlockPos> getSpotted() {
        return this.spotted;
    }

    public boolean isShelved(BlockPos pos) {
        return this.shelved.contains(pos);
    }

    public void forgetMiningTarget(BlockPos pos) {
        if (pos != null) {
            this.shelved.add(pos.toImmutable());
        }
        this.miningTarget = null;
    }

    public void onMined(BlockPos pos) {
        this.shelved.remove(pos);
        this.spotted.remove(pos);
        this.miningTarget = null;
    }

    public boolean canWalkTo(BlockPos pos) {
        if (new Vec3d(this.getX(), this.getEyeY(), this.getZ()).distanceTo(Vec3d.ofCenter((Vec3i)pos)) <= 3.2) {
            return true;
        }
        Path path = this.getNavigation().findPathTo(pos, 1);
        return path != null && path.reachesTarget();
    }

    private void explain(List<Eyes.Sighting> seen, BlockPos chosen) {
        if (!Settings.get().explain || ++this.sinceExplain < 20) {
            return;
        }
        this.sinceExplain = 0;
        if (seen.isEmpty()) {
            this.lastExplained = "";
            return;
        }
        StringBuilder sb = new StringBuilder();
        if (!this.hasPickaxe()) {
            sb.append("нет кирки — не копает вообще. ");
        }
        for (Eyes.Sighting s : seen) {
            String name = Registry.BLOCK.getId(s.block()).getPath();
            sb.append(SEP).append(name).append(' ').append(s.pos().toShortString()).append(" в ").append(String.format("%.1f", s.distance())).append(" бл — ");
            if (this.shelved.contains(s.pos())) {
                sb.append("ОТЛОЖЕНА: дороги не было, жду появления");
                continue;
            }
            if (!this.canWalkTo(s.pos())) {
                sb.append("НЕ ДОЙТИ: путь не строится");
                continue;
            }
            if (s.pos().equals(chosen)) {
                sb.append("ЦЕЛЬ — иду копать");
                continue;
            }
            sb.append("годна, но есть ближе");
        }
        String text = sb.toString();
        if (text.equals(this.lastExplained)) {
            return;
        }
        this.lastExplained = text;
        McFriend.LOGGER.info("ВИЖУ РУДУ: {}", text);
    }

    private void speak(PlayerEntity listener, String line) {
        listener.sendMessage((Text)new LiteralText(PlayerLanguage.tr(listener, "<Друг>") + " " + line), false);
    }

    public static DefaultAttributeContainer.Builder createAttributes() {
        return MobEntity.createMobAttributes().add(EntityAttributes.GENERIC_MAX_HEALTH, 20.0).add(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.25);
    }
}

