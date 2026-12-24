package net.donila.friend.platform;

import com.mojang.brigadier.CommandDispatcher;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;

/**
 * Server-side game events the shared code subscribes to.
 *
 * <p>Every loader exposes the same moments under different names, so the shared code
 * subscribes here and each loader adapts its own event bus. Handlers run on the server
 * thread unless the loader docs say otherwise.
 */
public interface Events {

    /** Start of a server tick. */
    void serverTickStart(Consumer<MinecraftServer> callback);

    /** End of a server tick. */
    void serverTickEnd(Consumer<MinecraftServer> callback);

    /** End of a per-world tick. */
    void worldTickEnd(Consumer<ServerLevel> callback);

    /** A server is being created, before worlds load. */
    void serverStarting(Consumer<MinecraftServer> callback);

    /** A server finished starting. */
    void serverStarted(Consumer<MinecraftServer> callback);

    /** A server is about to stop. */
    void serverStopping(Consumer<MinecraftServer> callback);

    /** A server finished stopping. */
    void serverStopped(Consumer<MinecraftServer> callback);

    /** A player joined. */
    void playerJoin(BiConsumer<ServerPlayer, MinecraftServer> callback);

    /** A player disconnected. */
    void playerDisconnect(BiConsumer<ServerPlayer, MinecraftServer> callback);

    /** An entity was added to a world. */
    void entityLoad(BiConsumer<Entity, ServerLevel> callback);

    /** An entity was removed from a world. */
    void entityUnload(BiConsumer<Entity, ServerLevel> callback);

    /** A player right-clicked a block. Return value decides what happens next. */
    void useBlock(UseBlockHandler callback);

    /** A player left-clicked a block. Return value decides what happens next. */
    void attackBlock(AttackBlockHandler callback);

    /** A block was actually broken by a player. */
    void blockBroken(BlockBreakHandler callback);

    /** Register the mod's server commands. */
    void registerCommands(CommandHandler callback);

    /** A player attacked an entity. */
    void attackEntity(AttackEntityHandler callback);

    /** A player right-clicked an entity. */
    void useEntity(UseEntityHandler callback);

    /** A player used an item. */
    void useItem(UseItemHandler callback);

    /** A world finished loading. */
    void worldLoad(WorldLoadHandler callback);

    /** A living entity took damage. */
    void livingDamaged(LivingDamageHandler callback);

    /** A living entity died. */
    void livingDeath(LivingDeathHandler callback);

    /** A player moved between worlds. */
    void playerChangedWorld(PlayerWorldChangeHandler callback);

    @FunctionalInterface
    interface AttackEntityHandler {
        InteractionResult attack(Player player, Level level, InteractionHand hand, Entity target, EntityHitResult hit);
    }

    @FunctionalInterface
    interface UseEntityHandler {
        InteractionResult use(Player player, Level level, InteractionHand hand, Entity target, EntityHitResult hit);
    }

    @FunctionalInterface
    interface UseItemHandler {
        InteractionResultHolder<ItemStack> use(Player player, Level level, InteractionHand hand);
    }

    @FunctionalInterface
    interface WorldLoadHandler {
        void loaded(MinecraftServer server, ServerLevel world);
    }

    @FunctionalInterface
    interface LivingDamageHandler {
        void damaged(LivingEntity entity, DamageSource source, float baseDamage, float damageTaken, boolean blocked);
    }

    @FunctionalInterface
    interface LivingDeathHandler {
        void died(LivingEntity entity, DamageSource source);
    }

    @FunctionalInterface
    interface PlayerWorldChangeHandler {
        void changed(ServerPlayer player, ServerLevel from, ServerLevel to);
    }

    @FunctionalInterface
    interface CommandHandler {
        void register(CommandDispatcher<CommandSourceStack> dispatcher, CommandBuildContext buildContext, Commands.CommandSelection selection);
    }

    @FunctionalInterface
    interface UseBlockHandler {
        InteractionResult use(Player player, Level level, InteractionHand hand, BlockHitResult hit);
    }

    @FunctionalInterface
    interface AttackBlockHandler {
        InteractionResult attack(Player player, Level level, InteractionHand hand, BlockPos pos, Direction direction);
    }

    @FunctionalInterface
    interface BlockBreakHandler {
        void broken(Level level, Player player, BlockPos pos, BlockState state, BlockEntity blockEntity);
    }
}
