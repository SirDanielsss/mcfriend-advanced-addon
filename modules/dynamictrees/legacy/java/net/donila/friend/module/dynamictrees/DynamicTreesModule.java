package net.donila.friend.module.dynamictrees;

import java.lang.reflect.Method;
import java.util.Map;
import java.util.Optional;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.entity.player.PlayerEntity;
import java.util.WeakHashMap;
import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.module.FriendModule;
import net.donila.friend.module.FriendModules;
import net.donila.friend.talk.Remark;
import net.minecraft.command.argument.EntityAnchorArgumentType;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.Entity;
import net.minecraft.world.RaycastContext;
import net.minecraft.world.GameRules;
import net.minecraft.world.World;
import net.minecraft.block.BlockState;
import net.minecraft.util.math.Box;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.Vec3d;

public final class DynamicTreesModule implements FriendModule {
    private static final String ID = "dynamictrees";
    private static final Map<BoryaEntity, Long> CLEARING = new WeakHashMap<>();

    @Override public String id() { return ID; }

    public static boolean active() {
        return FriendModules.enabled(ID);
    }

    public static boolean branch(BlockState state) {
        return type(state, "BranchBlock");
    }

    public static boolean trunkBase(ServerWorld level, BlockPos pos, BlockState state) {
        return active() && FriendModules.option(ID + ".felling", true)
            && branch(state) && root(level.getBlockState(pos.down()));
    }

    public static boolean seed(Item item) {
        if (!FriendModules.enabled(ID) || !FriendModules.option(ID + ".planting", true)) return false;
        for (Class<?> type = item.getClass(); type != null; type = type.getSuperclass()) {
            if (type.getName().contains(".dynamictrees.") && type.getSimpleName().equals("Seed")) return true;
        }
        return false;
    }

    public static BlockState sapling(Item item) {
        try {
            Object species = item.getClass().getMethod("getSpecies").invoke(item);
            Object result = species.getClass().getMethod("getSapling").invoke(species);
            if (result instanceof Optional<?>) {
                Object block = ((Optional<?>)result).orElse(null);
                if (block instanceof Block) return ((Block)block).getDefaultState();
            }
        } catch (ReflectiveOperationException e) {
            McFriend.LOGGER.debug("Could not resolve a dynamic sapling", e);
        }
        return Blocks.AIR.getDefaultState();
    }

    public static boolean plant(BoryaEntity who, ServerWorld level, BlockPos pos, ItemStack seed) {
        try {
            Method plant = seed.getItem().getClass().getMethod("doPlanting", World.class,
                BlockPos.class, PlayerEntity.class, ItemStack.class);
            if (!Boolean.TRUE.equals(plant.invoke(seed.getItem(), level, pos, null, seed))) return false;
            Remark.say2(who, McFriend.id("dynamic_tree_planted"), null);
            who.diary().write(level.getTime(), "посадил динамическое дерево",
                "", seed.getName().getString(), 1, "Dynamic Trees");
            return true;
        } catch (ReflectiveOperationException e) {
            McFriend.LOGGER.debug("Could not plant a dynamic sapling", e);
            return false;
        }
    }

    public static boolean leaves(BlockState state) {
        return FriendModules.enabled(ID) && type(state, "DynamicLeavesBlock");
    }

    private static boolean root(BlockState state) {
        return type(state, "RootyBlock");
    }

    private static boolean type(BlockState state, String simpleName) {
        for (Class<?> type = state.getBlock().getClass(); type != null; type = type.getSuperclass()) {
            if (type.getSimpleName().equals(simpleName) && type.getName().contains(".dynamictrees.")) return true;
        }
        return false;
    }

    public static boolean waiting(BoryaEntity borya) {
        Long until = CLEARING.get(borya);
        return until != null && until > borya.getEntityWorld().getTime();
    }

    public static boolean canApproach(BoryaEntity borya, ServerWorld level, BlockPos cut, BlockPos feet) {
        double eyeHeight = borya.getEyeY() - borya.getY();
        Vec3d eye = new Vec3d(feet.getX() + 0.5, feet.getY() + eyeHeight, feet.getZ() + 0.5);
        if (eye.distanceTo(new Vec3d(cut.getX() + 0.5, cut.getY() + 0.5, cut.getZ() + 0.5)) > 4.5) return false;
        Direction side = cutSide(borya, level, cut, eye, cuttingPoint(cut));
        return side != null && escape(level, feet, side) != null && safeFall(borya, level, cut, side);
    }

    public static boolean canStartFelling(BoryaEntity borya, ServerWorld level, BlockPos cut) {
        if (borya.getMainHandStack().isEmpty() || !level.getGameRules().getBoolean(GameRules.DO_MOB_GRIEFING)) return false;
        Direction side = cutSide(borya, level, cut, new Vec3d(borya.getX(), borya.getEyeY(), borya.getZ()), cuttingPoint(cut));
        return side != null && escape(level, borya.getBlockPos(), side) != null && safeFall(borya, level, cut, side);
    }

    private static Vec3d cuttingPoint(BlockPos cut) {
        return new Vec3d(cut.getX() + 0.5, cut.getY() + 0.7, cut.getZ() + 0.5);
    }

    private static Direction cutSide(BoryaEntity borya, ServerWorld level, BlockPos cut, Vec3d eye, Vec3d aim) {
        BlockHitResult hit = level.raycast(new RaycastContext(eye, aim,
            RaycastContext.ShapeType.COLLIDER, RaycastContext.FluidHandling.NONE, borya));
        if (hit.getType() != HitResult.Type.BLOCK || !hit.getBlockPos().equals(cut)
                || !hit.getSide().getAxis().isHorizontal()) return null;
        return hit.getSide();
    }

    private static boolean safeFall(BoryaEntity borya, ServerWorld level, BlockPos cut, Direction side) {
        // A tree can be tall, and the mod can vary its crown. Yield to nearby players and mobs.
        Box fallArea = new Box(cut).stretch(side.getOpposite().getOffsetX() * 32, 12,
            side.getOpposite().getOffsetZ() * 32).expand(5);
        return level.getEntitiesByClass(LivingEntity.class, fallArea, entity -> entity != borya).isEmpty();
    }

    public static boolean fell(BoryaEntity borya, ServerWorld level, BlockPos cut, BlockState branch) {
        if (!trunkBase(level, cut, branch) || borya.getMainHandStack().isEmpty()
                || !level.getGameRules().getBoolean(GameRules.DO_MOB_GRIEFING)) return false;
        Vec3d aim = cuttingPoint(cut);
        Direction side = cutSide(borya, level, cut, new Vec3d(borya.getX(), borya.getEyeY(), borya.getZ()), aim);
        if (side == null) return false;
        BlockPos escape = escape(level, borya.getBlockPos(), side);
        if (escape == null) {
            Remark.say2(borya, McFriend.id("dynamic_tree_blocked"), null);
            return false;
        }
        if (!safeFall(borya, level, cut, side)) return false;

        try {
            Method fell = branch.getBlock().getClass().getMethod("futureBreak",
                BlockState.class, World.class, BlockPos.class, LivingEntity.class);
            borya.setSneaking(false);
            borya.lookAt(EntityAnchorArgumentType.EntityAnchor.EYES, aim);
            fell.invoke(branch.getBlock(), branch, level, cut, borya);
            if (level.getBlockState(cut) == branch) return false;
            Remark.say2(borya, McFriend.id("dynamic_tree_falls"), null);
            if (borya.addScoreboardTag("mcfriend.dynamic_tree_learned")) {
                borya.diary().write(level.getTime(), "научился валить динамические деревья",
                    "", branch.getBlock().getName().getString(), 1, "Dynamic Trees");
            }
            CLEARING.put(borya, level.getTime() + 120);
            borya.sendTo(escape);
            return true;
        } catch (ReflectiveOperationException e) {
            McFriend.LOGGER.debug("Could not fell the dynamic tree at {}", cut, e);
            return false;
        }
    }

    @Override
    public void tick(BoryaEntity borya) {
        if (!(borya.getEntityWorld() instanceof ServerWorld)) return;
        ServerWorld level = (ServerWorld)borya.getEntityWorld();
        if (borya.age % 5 != 0 || !FriendModules.option(ID + ".felling", true) || waiting(borya)
                || borya.inFaint() || borya.isSleeping() || borya.hasVehicle()) return;
        for (Entity tree : level.getOtherEntities(borya, borya.getBoundingBox().expand(20),
                entity -> entity.getClass().getName().endsWith("dynamictrees.entities.FallingTreeEntity"))) {
            try {
                Object data = tree.getClass().getMethod("getDestroyData").invoke(tree);
                Direction side = (Direction)data.getClass().getField("toolDir").get(data);
                if (side == null || side.getAxis() == Direction.Axis.Y) continue;
                double x = borya.getX() - tree.getX();
                double z = borya.getZ() - tree.getZ();
                double along = -x * side.getOffsetX() - z * side.getOffsetZ();
                double across = Math.abs(x * side.getOffsetZ() - z * side.getOffsetX());
                if (along < -1 || across > 3) continue;
                BlockPos safe = escape(level, borya.getBlockPos(), side);
                if (safe != null && borya.sendTo(safe)) {
                    CLEARING.put(borya, level.getTime() + 60);
                    Remark.say2(borya, McFriend.id("dynamic_tree_falls"), null);
                    return;
                }
            } catch (ReflectiveOperationException e) {
                McFriend.LOGGER.debug("Could not read the falling tree direction", e);
            }
        }
    }

    private static BlockPos escape(ServerWorld level, BlockPos start, Direction away) {
        for (Direction side : new Direction[]{away.rotateYClockwise(), away.rotateYCounterclockwise()}) {
            boolean clear = true;
            BlockPos step = start;
            for (int i = 0; i < 4; i++) {
                step = step.offset(side);
                BlockPos floor = step.down();
                if (!level.isChunkLoaded(step) || !level.getWorldBorder().contains(step)
                        || !level.isAir(step) || !level.isAir(step.up())
                        || !level.getBlockState(floor).isSideSolidFullSquare(level, floor, Direction.UP)) {
                    clear = false;
                    break;
                }
            }
            if (clear) return step;
        }
        return null;
    }
}
