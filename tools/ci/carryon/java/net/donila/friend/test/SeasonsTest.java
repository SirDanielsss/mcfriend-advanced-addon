package net.donila.friend.test;

import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.List;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.entity.ModEntities;
import net.donila.friend.module.FriendModules;
import net.donila.friend.module.SeasonAccess;
import net.donila.friend.module.delight.DelightModule;
import net.donila.friend.module.dynamictrees.DynamicTreesModule;
import net.donila.friend.task.Farming;
import net.donila.friend.task.SeasonalWork;
import net.donila.friend.task.Wood;
import net.donila.friend.talk.Remark;
import net.donila.friend.wood.Trees;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.event.RegisterCommandsEvent;

final class SeasonsTest {
    private SeasonsTest() {}

    static void register(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("mcfriend_seasons_felling_test")
            .requires(source -> source.hasPermission(4))
            .executes(context -> {
                dynamicTree(context.getSource().getLevel());
                context.getSource().sendSuccess(() -> Component.literal("CI_SEASONS_DYNAMIC_TREE_OK"), false);
                return 1;
            }));
        event.getDispatcher().register(Commands.literal("mcfriend_seasons_harvest_test")
            .requires(source -> source.hasPermission(4))
            .executes(context -> {
                harvest(context.getSource().getLevel());
                context.getSource().sendSuccess(() -> Component.literal("CI_SEASONS_HARVEST_OK"), false);
                return 1;
            }));
        event.getDispatcher().register(Commands.literal("mcfriend_seasons_test")
            .requires(source -> source.hasPermission(4))
            .executes(context -> {
                crops(context.getSource().getLevel());
                context.getSource().sendSuccess(() -> Component.literal("CI_SEASONS_CROPS_OK"), false);
                return 1;
            }));
        event.getDispatcher().register(Commands.literal("mcfriend_seasons_messages_test")
            .requires(source -> source.hasPermission(4))
            .executes(context -> {
                messages(context.getSource().getLevel());
                context.getSource().sendSuccess(() -> Component.literal("CI_SEASONS_MESSAGES_OK"), false);
                return 1;
            }));
        event.getDispatcher().register(Commands.literal("mcfriend_seasons_stock_test")
            .requires(source -> source.hasPermission(4))
            .executes(context -> {
                reserves(context.getSource().getLevel());
                context.getSource().sendSuccess(() -> Component.literal("CI_SEASONS_RESERVES_OK"), false);
                return 1;
            }));
    }

    private static void dynamicTree(ServerLevel world) throws CommandSyntaxException {
        BlockPos base = new BlockPos(25, 100, 8);
        BoryaEntity borya = ModEntities.BORYA.create(world);
        require(borya != null && FriendModules.enabled("dynamictrees"), "Dynamic Trees autumn fixture");
        Entity walker = borya;
        walker.setPos(23.0, 100.0, 8.5);
        new SeasonalWork().tick(borya);
        require(borya.firewood() != null, "autumn wood request with Dynamic Trees enabled");
        Trees.Tree tree = Trees.lookOver(world, base, null);
        require(tree != null && tree.lower().equals(base), "use the base of the Dynamic Trees trunk");
        require(Trees.lookOver(world, base.above(), null) == null, "do not target the upper branch");
        ((LivingEntity)borya).setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.IRON_AXE));
        BlockState branch = world.getBlockState(base);
        checkFellingConditions(borya, world, tree, branch);
        if (!DynamicTreesModule.fell(borya, world, base, branch)) {
            try {
                Method cut = branch.getBlock().getClass().getMethod("futureBreak",
                    BlockState.class, Level.class, BlockPos.class, LivingEntity.class);
                cut.invoke(branch.getBlock(), branch, world, base, borya);
            } catch (ReflectiveOperationException e) {
                throw new IllegalStateException("Dynamic Trees futureBreak rejected the fixture", e);
            }
            require(false, "McFriend declined Dynamic Trees felling after its physical conditions passed");
        }
        require(world.getBlockState(base) != branch, "lower trunk block was felled");
    }

    private static void checkFellingConditions(BoryaEntity who, ServerLevel world, Trees.Tree tree, BlockState branch)
            throws CommandSyntaxException {
        BlockPos base = tree.lower();
        LivingEntity worker = who;
        require(!worker.getMainHandItem().isEmpty() && world.getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING)
            && DynamicTreesModule.trunkBase(world, base, branch), "tool, rules and root are ready");
        try {
            Method choose = Wood.class.getDeclaredMethod("whereStands", ServerLevel.class, Trees.Tree.class,
                BoryaEntity.class, LongOpenHashSet.class);
            choose.setAccessible(true);
            BlockPos blocked = (BlockPos)choose.invoke(null, world, tree, who, new LongOpenHashSet());
            if (blocked == null) {
                StringBuilder diagnostic = new StringBuilder("wood task finds an initial position; real approach:");
                for (Direction side : Direction.Plane.HORIZONTAL) {
                    for (int distance = 1; distance <= 4; distance++) {
                        BlockPos feet = base.relative(side, distance);
                        Vec3 candidate = Vec3.atBottomCenterOf(feet);
                        worker.setPos(candidate.x, candidate.y, candidate.z);
                        if (DynamicTreesModule.canStartFelling(who, world, base)) {
                            diagnostic.append(' ').append(feet.toShortString());
                        }
                    }
                }
                require(false, diagnostic.toString());
            }
            Vec3 standing = Vec3.atBottomCenterOf(blocked);
            worker.setPos(standing.x, standing.y, standing.z);
            require(DynamicTreesModule.canStartFelling(who, world, base), "initial position has a clear escape");
            Vec3 aim = new Vec3(base.getX() + 0.5, base.getY() + 0.7, base.getZ() + 0.5);
            BlockHitResult hit = world.clip(new ClipContext(worker.getEyePosition(), aim,
                ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, worker));
            Direction side = hit.getDirection();
            BlockPos left = blocked.relative(side.getClockWise());
            BlockPos right = blocked.relative(side.getCounterClockWise());
            BlockState leftBefore = world.getBlockState(left);
            BlockState rightBefore = world.getBlockState(right);
            world.setBlock(left, Blocks.STONE.defaultBlockState(), 3);
            world.setBlock(right, Blocks.STONE.defaultBlockState(), 3);
            try {
                require(!DynamicTreesModule.canStartFelling(who, world, base), "blocked sideways route fails before swinging");
                BlockPos alternate = (BlockPos)choose.invoke(null, world, tree, who, new LongOpenHashSet());
                require(alternate != null && !alternate.equals(blocked), "wood task selects another position for the same tree");
                Vec3 feet = Vec3.atBottomCenterOf(alternate);
                worker.setPos(feet.x, feet.y, feet.z);
                require(DynamicTreesModule.canStartFelling(who, world, base), "alternative has a clear escape and safe fall area");
            } finally {
                world.setBlock(left, leftBefore, 3);
                world.setBlock(right, rightBefore, 3);
            }
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Could not check the wood task's felling position", e);
        }
    }

    private static void harvest(ServerLevel world) throws CommandSyntaxException {
        BoryaEntity borya = ModEntities.BORYA.create(world);
        Block tomato = BuiltInRegistries.BLOCK.get(new ResourceLocation("farmersdelight", "tomatoes"));
        require(borya != null && tomato instanceof CropBlock && FriendModules.enabled("farmersdelight"),
            "Farmer's Delight tomato fixture");
        CropBlock crop = (CropBlock)tomato;
        BlockPos pos = new BlockPos(27, 100, 12);
        world.setBlock(pos.below(), Blocks.FARMLAND.defaultBlockState(), 3);
        world.setBlock(pos, crop.getStateForAge(crop.getMaxAge()), 3);
        ((Entity)borya).setPos(26.0, 100.0, 12.5);
        require(DelightModule.ripeTomato(world.getBlockState(pos)), "mature tomato remains harvestable in winter");
        require(DelightModule.act(borya, world, pos, ItemStack.EMPTY), "harvest using the Farmer's Delight interaction");
        require(!DelightModule.ripeTomato(world.getBlockState(pos)), "tomato returned to a growth stage");
    }

    private static void crops(ServerLevel world) throws CommandSyntaxException {
        require(FriendModules.enabled("sereneseasons"), "installed seasonal module");
        BlockPos open = new BlockPos(5, 100, 5);
        BlockPos glass = open.east(3).above(3);
        BlockPos underground = new BlockPos(5, -12, 8);
        BlockState glassBefore = world.getBlockState(glass);
        try {
            world.setBlock(glass, Blocks.GLASS.defaultBlockState(), 3);
            require(!world.canSeeSky(underground), "underground fixture is shielded from skylight");
            Method canPlant = SeasonalWork.class.getDeclaredMethod("canPlant", ServerLevel.class, BlockPos.class, Block.class);
            canPlant.setAccessible(true);
            boolean crops = FriendModules.option("sereneseasons.crops", true);
            require((Boolean)canPlant.invoke(null, world, open, Blocks.WHEAT) != crops, "winter wheat in open air");
            require((Boolean)canPlant.invoke(null, world, glass.below(3), Blocks.WHEAT), "winter wheat in a greenhouse");
            require((Boolean)canPlant.invoke(null, world, underground, Blocks.WHEAT), "winter wheat below a solid roof");
            checkDisabledDimension(world, canPlant, open);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Could not call the farming integration", e);
        } finally {
            world.setBlock(glass, glassBefore, 3);
        }
    }

    private static void checkDisabledDimension(ServerLevel world, Method canPlant, BlockPos pos)
            throws ReflectiveOperationException, CommandSyntaxException {
        Object config = Class.forName("sereneseasons.init.ModConfig").getField("seasons").get(null);
        Field allowed = config.getClass().getField("whitelistedDimensions");
        Object original = allowed.get(config);
        try {
            allowed.set(config, List.of());
            SeasonAccess.reset();
            require((Boolean)canPlant.invoke(null, world, pos, Blocks.WHEAT), "winter wheat in excluded dimension");
        } finally {
            allowed.set(config, original);
            SeasonAccess.reset();
        }
    }

    private static void reserves(ServerLevel world) throws CommandSyntaxException {
        BoryaEntity empty = ModEntities.BORYA.create(world);
        BoryaEntity stocked = ModEntities.BORYA.create(world);
        require(empty != null && stocked != null, "two autumn companions");
        ((Entity)empty).setPos(5, 100, 5);
        ((Entity)stocked).setPos(5, 100, 5);
        stocked.bag().setItem(0, new ItemStack(Items.OAK_LOG, 8));
        stocked.bag().setItem(1, new ItemStack(Items.BREAD, 8));
        new SeasonalWork().tick(empty);
        new SeasonalWork().tick(stocked);
        if (FriendModules.option("sereneseasons.behavior", true)) {
            require(empty.firewood() != null && empty.firewood().howMany == 8, "eight logs requested for empty reserves");
        } else {
            require(empty.firewood() == null, "disabled behavior skips the wood request");
        }
        require(stocked.firewood() == null, "full reserves skip lumber task");
        stocked.bag().setItem(0, new ItemStack(Items.MELON_SEEDS));
        stocked.bag().setItem(1, new ItemStack(Items.WHEAT_SEEDS));
        try {
            Method seed = Farming.class.getDeclaredMethod("plantableSeed", BoryaEntity.class, ServerLevel.class, BlockPos.class);
            seed.setAccessible(true);
            ItemStack choice = (ItemStack)seed.invoke(null, stocked, world, new BlockPos(5, 100, 5));
            require(choice.is(Items.WHEAT_SEEDS), "autumn planting skips melon seeds and chooses wheat");
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Could not call the seed selection", e);
        }
    }

    private static void messages(ServerLevel world) throws CommandSyntaxException {
        BoryaEntity borya = ModEntities.BORYA.create(world);
        require(borya != null, "seasonal dialogue fixture");
        ((Entity)borya).setPos(5, 100, 5);
        borya.bag().setItem(0, new ItemStack(Items.OAK_LOG, 8));
        borya.bag().setItem(1, new ItemStack(Items.BREAD, 8));
        CompoundTag entry = new CompoundTag();
        entry.putString("Season", "SUMMER");
        CompoundTag memories = new CompoundTag();
        memories.put("minecraft:overworld", entry);
        CompoundTag previous = new CompoundTag();
        previous.put("McFriendSeasons", memories);
        SeasonalWork.load(borya, previous);
        new SeasonalWork().tick(borya);
        CompoundTag diary = new CompoundTag();
        borya.diary().save(diary);
        require(diary.contains("Журнал") == FriendModules.option("sereneseasons.diary", true), "seasonal diary toggle");
        if (!FriendModules.option("sereneseasons.remarks", true)) {
            require(!borya.bubble().say(), "disabled seasonal remarks leave Borya quiet");
        }
        for (String line : List.of("patpat_admire", "exposure_after")) {
            BoryaEntity busy = ModEntities.BORYA.create(world);
            require(busy != null, "active integration dialogue fixture");
            ((Entity)busy).setPos(5, 100, 5);
            SeasonalWork.load(busy, previous);
            require(Remark.say2(busy, McFriend.id(line), null), "start " + line);
            new SeasonalWork().tick(busy);
            require(busy.bubble().say() && busy.said().may(McFriend.id("season_autumn"), world.getGameTime()),
                "seasonal dialogue waits for " + line);
        }
    }

    private static void require(boolean passed, String stage) throws CommandSyntaxException {
        if (!passed) throw new SimpleCommandExceptionType(Component.literal(stage)).create();
    }
}
