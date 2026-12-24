package net.donila.friend.platform;

import com.mojang.brigadier.CommandDispatcher;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

/** Server-side game events; each loader adapts its own event bus (1.16.5 / yarn). */
public interface Events {

    void serverTickStart(Consumer<MinecraftServer> callback);

    void serverTickEnd(Consumer<MinecraftServer> callback);

    void worldTickEnd(Consumer<ServerWorld> callback);

    void serverStarting(Consumer<MinecraftServer> callback);

    void serverStarted(Consumer<MinecraftServer> callback);

    void serverStopping(Consumer<MinecraftServer> callback);

    void serverStopped(Consumer<MinecraftServer> callback);

    void playerJoin(BiConsumer<ServerPlayerEntity, MinecraftServer> callback);

    void playerDisconnect(BiConsumer<ServerPlayerEntity, MinecraftServer> callback);

    void entityLoad(BiConsumer<Entity, ServerWorld> callback);

    void entityUnload(BiConsumer<Entity, ServerWorld> callback);

    void useBlock(UseBlockHandler callback);

    void attackBlock(AttackBlockHandler callback);

    void blockBroken(BlockBreakHandler callback);

    void registerCommands(CommandHandler callback);

    void attackEntity(AttackEntityHandler callback);

    void useEntity(UseEntityHandler callback);

    void useItem(UseItemHandler callback);

    void worldLoad(WorldLoadHandler callback);

    void livingDamaged(LivingDamageHandler callback);

    void livingDeath(LivingDeathHandler callback);

    void playerChangedWorld(PlayerWorldChangeHandler callback);

    @FunctionalInterface
    interface AttackEntityHandler {
        ActionResult attack(PlayerEntity player, World world, Hand hand, Entity target, EntityHitResult hit);
    }

    @FunctionalInterface
    interface UseEntityHandler {
        ActionResult use(PlayerEntity player, World world, Hand hand, Entity target, EntityHitResult hit);
    }

    @FunctionalInterface
    interface UseItemHandler {
        TypedActionResult<ItemStack> use(PlayerEntity player, World world, Hand hand);
    }

    @FunctionalInterface
    interface WorldLoadHandler {
        void loaded(MinecraftServer server, ServerWorld world);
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
        void changed(ServerPlayerEntity player, ServerWorld from, ServerWorld to);
    }

    @FunctionalInterface
    interface CommandHandler {
        void register(CommandDispatcher<ServerCommandSource> dispatcher, boolean dedicated, boolean includeIntegratedServer);
    }

    @FunctionalInterface
    interface UseBlockHandler {
        ActionResult use(PlayerEntity player, World world, Hand hand, BlockHitResult hit);
    }

    @FunctionalInterface
    interface AttackBlockHandler {
        ActionResult attack(PlayerEntity player, World world, Hand hand, BlockPos pos, Direction direction);
    }

    @FunctionalInterface
    interface BlockBreakHandler {
        void broken(World world, PlayerEntity player, BlockPos pos, BlockState state, BlockEntity blockEntity);
    }
}