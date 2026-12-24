package net.donila.friend.task;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.home.BoryaBed;
import net.donila.friend.home.HomeMemory;
import net.donila.friend.skills.BoryaSkills;
import net.donila.friend.skills.BuildingProgress;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FenceBlock;
import net.minecraft.world.level.block.WallBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

public final class HomeBuilding implements Task {
    private static final long OFFER_DURATION = 20 * 20L;
    private static final long RETRY_DELAY = 20 * 60L;
    private final TowardTheChest walk = new TowardTheChest(16.0);
    private Plan plan;
    private UUID requester;
    private long reviewUntil;
    private long nextOffer;
    private long nextPlacement;
    private boolean accepted;
    private int index;

    public void offer(BoryaEntity who) {
        ServerLevel world = (ServerLevel) who.level();
        long now = world.getGameTime();
        if (plan != null) {
            if (accepted) {
                if (now >= reviewUntil) clear(now);
                return;
            }
            ServerPlayer player = requester(world);
            if (!eligible(who, player) || now >= reviewUntil) {
                clear(now);
            } else if (now % 10 == 0) {
                for (BlockPos pos : plan.blocks) {
                    world.sendParticles(player, ParticleTypes.HAPPY_VILLAGER, false,
                        pos.getX() + 0.5, pos.getY() + 0.65, pos.getZ() + 0.5, 5, 0.2, 0.22, 0.2, 0);
                }
            }
            return;
        }
        if (!BoryaSkills.learned(BoryaSkills.BUILD_UNLOCK) || now < nextOffer || now % 40 != 0
                || !who.tasks().withoutDoes() || who.hasBagOverflow()) return;

        Player nearby = HouseholdChests.playerNearby(who, 6);
        if (!(nearby instanceof ServerPlayer player) || !eligible(who, player)) return;
        HomeMemory.Home home = who.home().home();
        if (home == null || !BoryaBed.inHome(home, who.blockPosition())) return;
        Plan candidate = survey(world, player.blockPosition(), home);
        if (candidate == null || !who.answer2(McFriend.id("build_offer"), player)) return;
        this.plan = candidate;
        this.requester = player.getUUID();
        this.reviewUntil = now + OFFER_DURATION;
        this.index = 0;
        player.displayClientMessage(Component.translatable("mcfriend.build.offer", candidate.blocks.size()), false);
    }

    public boolean interact(BoryaEntity who, Player player) {
        if (plan == null || !player.getUUID().equals(requester)) return false;
        ServerLevel world = (ServerLevel) who.level();
        long now = world.getGameTime();
        if (player.isShiftKeyDown()) {
            clear(now);
            player.displayClientMessage(Component.translatable("mcfriend.build.stopped"), true);
            return true;
        }
        if (accepted) return true;
        if (now >= reviewUntil || !eligible(who, player) || !valid(world, who.home().home(), player, 0)) {
            clear(now);
            player.displayClientMessage(Component.translatable("mcfriend.build.changed"), true);
        } else if (HouseholdChests.howManyInSack(who, stack -> stack.is(plan.block.asItem())) < plan.blocks.size()) {
            player.displayClientMessage(Component.translatable("mcfriend.build.materials",
                plan.blocks.size(), plan.block.getName()), true);
        } else {
            accepted = true;
            reviewUntil = now + 20 * 60L;
        }
        return true;
    }

    private static Plan survey(ServerLevel world, BlockPos center, HomeMemory.Home home) {
        boolean walls = BuildingProgress.learned(BoryaSkills.BUILD_II);
        int limit = walls ? 8 : (BuildingProgress.learned(BoryaSkills.BUILD_I) ? 4 : 2);
        Plan continuation = null;
        for (BlockPos anchor : BlockPos.betweenClosed(center.offset(-4, -2, -4), center.offset(4, 2, 4))) {
            if (!world.isLoaded(anchor) || !BoryaBed.inHome(home, anchor)) continue;
            Block block = world.getBlockState(anchor).getBlock();
            if (!(block instanceof FenceBlock) && !(walls && masonry(block))) continue;
            for (Direction direction : List.of(Direction.EAST, Direction.SOUTH, Direction.WEST, Direction.NORTH)) {
                List<BlockPos> gap = new ArrayList<>();
                for (int step = 1; step <= limit + 1; step++) {
                    BlockPos next = anchor.relative(direction, step);
                    if (!world.isLoaded(next) || !BoryaBed.inHome(home, next)) break;
                    if (!gap.isEmpty() && world.getBlockState(next).is(block)) return new Plan(anchor.immutable(), next, block, gap);
                    if (step > limit || !world.isEmptyBlock(next) || world.isEmptyBlock(next.below())) break;
                    gap.add(next);
                }
                if (continuation == null && walls && masonry(block) && gap.size() >= 3) {
                    BlockPos previous = anchor.relative(direction.getOpposite());
                    if (inside(world, home, previous) && world.getBlockState(previous).is(block)) {
                        continuation = new Plan(previous, anchor.immutable(), block, new ArrayList<>(gap.subList(0, 3)));
                    }
                }
            }
        }
        return continuation;
    }

    private static boolean masonry(Block block) {
        return block instanceof WallBlock || block == Blocks.BRICKS || block == Blocks.STONE_BRICKS
            || block == Blocks.COBBLESTONE || block == Blocks.MOSSY_STONE_BRICKS;
    }

    private ServerPlayer requester(ServerLevel world) {
        Player player = world.getPlayerByUUID(requester);
        return player instanceof ServerPlayer serverPlayer ? serverPlayer : null;
    }

    private boolean valid(ServerLevel world, HomeMemory.Home home, Player player, int from) {
        if (home == null || !inside(world, home, plan.start) || !inside(world, home, plan.end)
                || !world.getBlockState(plan.start).is(plan.block) || !world.getBlockState(plan.end).is(plan.block)) return false;
        for (int i = from; i < plan.blocks.size(); i++) {
            BlockPos pos = plan.blocks.get(i);
            if (!inside(world, home, pos) || !world.mayInteract(player, pos)
                    || !world.isEmptyBlock(pos) || world.isEmptyBlock(pos.below())) return false;
        }
        return true;
    }

    private static boolean inside(ServerLevel world, HomeMemory.Home home, BlockPos pos) {
        return world.isLoaded(pos) && world.getWorldBorder().isWithinBounds(pos) && BoryaBed.inHome(home, pos);
    }

    private static boolean eligible(BoryaEntity who, Player player) {
        return player != null && player.isAlive() && !player.isSpectator() && !who.refusesHelp(player)
            && who.distanceToSqr(player) <= 144 && HouseholdChests.mayWork(who) && !who.enemy().alert() && !who.hasBagOverflow()
            && who.level().getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING);
    }

    @Override public String name() { return "достраивает"; }
    @Override public int rank() { return 13; }
    @Override public boolean claims(BoryaEntity who) { return accepted && plan != null; }

    @Override
    public void begin(BoryaEntity who) {
        long now = who.level().getGameTime();
        walk.anew(now);
        nextPlacement = now;
    }

    @Override
    public void tick(BoryaEntity who) {
        ServerLevel world = (ServerLevel) who.level();
        long now = world.getGameTime();
        Player player = requester(world);
        if (!eligible(who, player) || now >= reviewUntil || !valid(world, who.home().home(), player, index)) {
            clear(now);
            return;
        }
        BlockPos pos = plan.blocks.get(index);
        if (!walk.alongWillReach(who, pos, 1.8)) {
            if (walk.notLeftPlace(now)) clear(now);
            return;
        }
        walk.stop(who);
        if (now < nextPlacement || !world.getEntities(null, new AABB(pos)).isEmpty()) return;
        Item item = plan.block.asItem();
        int slot = materialSlot(who, item);
        BlockState state = Block.updateFromNeighbourShapes(plan.block.defaultBlockState(), world, pos);
        if (slot < 0 || state.isAir() || !state.canSurvive(world, pos) || !world.setBlockAndUpdate(pos, state)) {
            clear(now);
            return;
        }
        who.bag().removeItem(slot, 1);
        who.swing(InteractionHand.MAIN_HAND);
        nextPlacement = now + 12;
        if (++index == plan.blocks.size()) {
            clear(now);
            if (BuildingProgress.completedProject()) {
                player.displayClientMessage(Component.translatable("mcfriend.build.point"), true);
            }
        } else {
            walk.anew(now);
        }
    }

    private static int materialSlot(BoryaEntity who, Item item) {
        for (int slot = 0; slot < who.bag().getContainerSize(); slot++) {
            if (who.bag().getItem(slot).is(item)) return slot;
        }
        return -1;
    }

    @Override public boolean done(BoryaEntity who) { return plan == null; }

    @Override
    public void end(BoryaEntity who) {
        walk.stop(who);
        clear(who.level().getGameTime());
    }

    private void clear(long now) {
        plan = null;
        requester = null;
        accepted = false;
        nextOffer = now + RETRY_DELAY;
    }

    private static final class Plan {
        final BlockPos start;
        final BlockPos end;
        final Block block;
        final List<BlockPos> blocks;

        Plan(BlockPos start, BlockPos end, Block block, List<BlockPos> blocks) {
            this.start = start;
            this.end = end;
            this.block = block;
            this.blocks = blocks;
        }
    }
}
