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
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.text.TranslatableText;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.Hand;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.world.GameRules;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.FenceBlock;
import net.minecraft.block.WallBlock;
import net.minecraft.block.BlockState;
import net.minecraft.util.math.Box;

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
        ServerWorld world = (ServerWorld) who.getEntityWorld();
        long now = world.getTime();
        if (plan != null) {
            if (accepted) {
                if (now >= reviewUntil) clear(now);
                return;
            }
            ServerPlayerEntity player = requester(world);
            if (!eligible(who, player) || now >= reviewUntil) {
                clear(now);
            } else if (now % 10 == 0) {
                for (BlockPos pos : plan.blocks) {
                    world.spawnParticles(player, ParticleTypes.HAPPY_VILLAGER, false,
                        pos.getX() + 0.5, pos.getY() + 0.65, pos.getZ() + 0.5, 5, 0.2, 0.22, 0.2, 0);
                }
            }
            return;
        }
        if (!BoryaSkills.learned(BoryaSkills.BUILD_UNLOCK) || now < nextOffer || now % 40 != 0
                || !who.tasks().withoutDoes() || who.hasBagOverflow()) return;

        PlayerEntity nearby = HouseholdChests.playerNearby(who, 6);
        if (!(nearby instanceof ServerPlayerEntity)) return;
        ServerPlayerEntity player = (ServerPlayerEntity) nearby;
        if (!eligible(who, player)) return;
        HomeMemory.Home home = who.home().home();
        if (home == null || !BoryaBed.inHome(home, who.getBlockPos())) return;
        Plan candidate = survey(world, player.getBlockPos(), home);
        if (candidate == null || !who.answer2(McFriend.id("build_offer"), player)) return;
        this.plan = candidate;
        this.requester = player.getUuid();
        this.reviewUntil = now + OFFER_DURATION;
        this.index = 0;
        player.sendMessage(new TranslatableText("mcfriend.build.offer", candidate.blocks.size()), false);
    }

    public boolean interact(BoryaEntity who, PlayerEntity player) {
        if (plan == null || !player.getUuid().equals(requester)) return false;
        ServerWorld world = (ServerWorld) who.getEntityWorld();
        long now = world.getTime();
        if (player.isSneaking()) {
            clear(now);
            player.sendMessage(new TranslatableText("mcfriend.build.stopped"), true);
            return true;
        }
        if (accepted) return true;
        if (now >= reviewUntil || !eligible(who, player) || !valid(world, who.home().home(), player, 0)) {
            clear(now);
            player.sendMessage(new TranslatableText("mcfriend.build.changed"), true);
        } else if (HouseholdChests.howManyInSack(who, stack -> stack.getItem() == plan.block.asItem()) < plan.blocks.size()) {
            player.sendMessage(new TranslatableText("mcfriend.build.materials",
                plan.blocks.size(), new TranslatableText(plan.block.getTranslationKey())), true);
        } else {
            accepted = true;
            reviewUntil = now + 20 * 60L;
        }
        return true;
    }

    private static Plan survey(ServerWorld world, BlockPos center, HomeMemory.Home home) {
        boolean walls = BuildingProgress.learned(BoryaSkills.BUILD_II);
        int limit = walls ? 8 : (BuildingProgress.learned(BoryaSkills.BUILD_I) ? 4 : 2);
        Plan continuation = null;
        for (BlockPos anchor : BlockPos.iterate(center.add(-4, -2, -4), center.add(4, 2, 4))) {
            if (!world.isChunkLoaded(anchor) || !BoryaBed.inHome(home, anchor)) continue;
            Block block = world.getBlockState(anchor).getBlock();
            if (!(block instanceof FenceBlock) && !(walls && masonry(block))) continue;
            for (Direction direction : java.util.Arrays.asList(Direction.EAST, Direction.SOUTH, Direction.WEST, Direction.NORTH)) {
                List<BlockPos> gap = new ArrayList<>();
                for (int step = 1; step <= limit + 1; step++) {
                    BlockPos next = anchor.offset(direction, step);
                    if (!world.isChunkLoaded(next) || !BoryaBed.inHome(home, next)) break;
                    if (!gap.isEmpty() && world.getBlockState(next).isOf(block)) return new Plan(anchor.toImmutable(), next, block, gap);
                    if (step > limit || !world.isAir(next) || world.isAir(next.down())) break;
                    gap.add(next);
                }
                if (continuation == null && walls && masonry(block) && gap.size() >= 3) {
                    BlockPos previous = anchor.offset(direction.getOpposite());
                    if (inside(world, home, previous) && world.getBlockState(previous).isOf(block)) {
                        continuation = new Plan(previous, anchor.toImmutable(), block, new ArrayList<>(gap.subList(0, 3)));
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

    private ServerPlayerEntity requester(ServerWorld world) {
        PlayerEntity player = world.getPlayerByUuid(requester);
        return player instanceof ServerPlayerEntity ? (ServerPlayerEntity) player : null;
    }

    private boolean valid(ServerWorld world, HomeMemory.Home home, PlayerEntity player, int from) {
        if (home == null || !inside(world, home, plan.start) || !inside(world, home, plan.end)
                || !world.getBlockState(plan.start).isOf(plan.block) || !world.getBlockState(plan.end).isOf(plan.block)) return false;
        for (int i = from; i < plan.blocks.size(); i++) {
            BlockPos pos = plan.blocks.get(i);
            if (!inside(world, home, pos) || !world.canPlayerModifyAt(player, pos)
                    || !world.isAir(pos) || world.isAir(pos.down())) return false;
        }
        return true;
    }

    private static boolean inside(ServerWorld world, HomeMemory.Home home, BlockPos pos) {
        return world.isChunkLoaded(pos) && world.getWorldBorder().contains(pos) && BoryaBed.inHome(home, pos);
    }

    private static boolean eligible(BoryaEntity who, PlayerEntity player) {
        return player != null && player.isAlive() && !player.isSpectator() && !who.refusesHelp(player)
            && who.squaredDistanceTo(player) <= 144 && HouseholdChests.mayWork(who) && !who.enemy().alert() && !who.hasBagOverflow()
            && who.getEntityWorld().getGameRules().getBoolean(GameRules.DO_MOB_GRIEFING);
    }

    @Override public String name() { return "достраивает"; }
    @Override public int rank() { return 13; }
    @Override public boolean claims(BoryaEntity who) { return accepted && plan != null; }

    @Override
    public void begin(BoryaEntity who) {
        long now = who.getEntityWorld().getTime();
        walk.anew(now);
        nextPlacement = now;
    }

    @Override
    public void tick(BoryaEntity who) {
        ServerWorld world = (ServerWorld) who.getEntityWorld();
        long now = world.getTime();
        PlayerEntity player = requester(world);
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
        if (now < nextPlacement || !world.getOtherEntities(null, new Box(pos)).isEmpty()) return;
        Item item = plan.block.asItem();
        int slot = materialSlot(who, item);
        BlockState state = Block.postProcessState(plan.block.getDefaultState(), world, pos);
        if (slot < 0 || state.isAir() || !state.canPlaceAt(world, pos) || !world.setBlockState(pos, state, 3)) {
            clear(now);
            return;
        }
        who.bag().removeStack(slot, 1);
        who.swingHand(Hand.MAIN_HAND);
        nextPlacement = now + 12;
        if (++index == plan.blocks.size()) {
            clear(now);
            if (BuildingProgress.completedProject()) {
                player.sendMessage(new TranslatableText("mcfriend.build.point"), true);
            }
        } else {
            walk.anew(now);
        }
    }

    private static int materialSlot(BoryaEntity who, Item item) {
        for (int slot = 0; slot < who.bag().size(); slot++) {
            if (who.bag().getStack(slot).getItem() == item) return slot;
        }
        return -1;
    }

    @Override public boolean done(BoryaEntity who) { return plan == null; }

    @Override
    public void end(BoryaEntity who) {
        walk.stop(who);
        clear(who.getEntityWorld().getTime());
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
