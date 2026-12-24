package net.donila.friend.fabric;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import net.donila.friend.platform.Events;
import net.fabricmc.fabric.api.command.v1.CommandRegistrationCallback;
import net.fabricmc.fabric.api.entity.event.v1.ServerEntityWorldChangeEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerWorldEvents;
import net.fabricmc.fabric.api.event.player.AttackBlockCallback;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.fabricmc.fabric.api.event.player.UseItemCallback;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.world.ServerWorld;

/** Fabric event bus adapted to the shared Events SPI (1.16.5). */
public final class FabricEvents implements Events {

    // 1.16.5 Fabric API 0.42 lacks ServerLivingEntityEvents / ENTITY_UNLOAD — fired via fabric mixins.
    public static final List<LivingDamageHandler> DAMAGE_HANDLERS = new CopyOnWriteArrayList<>();
    public static final List<LivingDeathHandler> DEATH_HANDLERS = new CopyOnWriteArrayList<>();
    public static final List<BiConsumer<net.minecraft.entity.Entity, ServerWorld>> UNLOAD_HANDLERS = new CopyOnWriteArrayList<>();

    public static void fireDamaged(net.minecraft.entity.LivingEntity entity, net.minecraft.entity.damage.DamageSource source, float base, float taken, boolean blocked) {
        for (LivingDamageHandler h : DAMAGE_HANDLERS) h.damaged(entity, source, base, taken, blocked);
    }

    public static void fireDeath(net.minecraft.entity.LivingEntity entity, net.minecraft.entity.damage.DamageSource source) {
        for (LivingDeathHandler h : DEATH_HANDLERS) h.died(entity, source);
    }

    public static void fireUnload(net.minecraft.entity.Entity entity, ServerWorld world) {
        for (BiConsumer<net.minecraft.entity.Entity, ServerWorld> h : UNLOAD_HANDLERS) h.accept(entity, world);
    }

    @Override
    public void serverTickStart(Consumer<MinecraftServer> callback) {
        ServerTickEvents.START_SERVER_TICK.register(callback::accept);
    }

    @Override
    public void serverTickEnd(Consumer<MinecraftServer> callback) {
        ServerTickEvents.END_SERVER_TICK.register(callback::accept);
    }

    @Override
    public void worldTickEnd(Consumer<ServerWorld> callback) {
        ServerTickEvents.END_WORLD_TICK.register(callback::accept);
    }

    @Override
    public void serverStarting(Consumer<MinecraftServer> callback) {
        ServerLifecycleEvents.SERVER_STARTING.register(callback::accept);
    }

    @Override
    public void serverStarted(Consumer<MinecraftServer> callback) {
        ServerLifecycleEvents.SERVER_STARTED.register(callback::accept);
    }

    @Override
    public void serverStopping(Consumer<MinecraftServer> callback) {
        ServerLifecycleEvents.SERVER_STOPPING.register(callback::accept);
    }

    @Override
    public void serverStopped(Consumer<MinecraftServer> callback) {
        ServerLifecycleEvents.SERVER_STOPPED.register(callback::accept);
    }

    @Override
    public void playerJoin(BiConsumer<net.minecraft.server.network.ServerPlayerEntity, MinecraftServer> callback) {
        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> callback.accept(handler.player, server));
    }

    @Override
    public void playerDisconnect(BiConsumer<net.minecraft.server.network.ServerPlayerEntity, MinecraftServer> callback) {
        ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> callback.accept(handler.player, server));
    }

    @Override
    public void entityLoad(BiConsumer<net.minecraft.entity.Entity, ServerWorld> callback) {
        ServerEntityEvents.ENTITY_LOAD.register(callback::accept);
    }

    @Override
    public void entityUnload(BiConsumer<net.minecraft.entity.Entity, ServerWorld> callback) {
        UNLOAD_HANDLERS.add(callback);
    }

    @Override
    public void useBlock(UseBlockHandler callback) {
        UseBlockCallback.EVENT.register(callback::use);
    }

    @Override
    public void attackBlock(AttackBlockHandler callback) {
        AttackBlockCallback.EVENT.register(callback::attack);
    }

    @Override
    public void blockBroken(BlockBreakHandler callback) {
        PlayerBlockBreakEvents.AFTER.register(callback::broken);
    }

    @Override
    public void registerCommands(CommandHandler callback) {
        CommandRegistrationCallback.EVENT.register((dispatcher, dedicated) -> callback.register(dispatcher, dedicated, true));
    }

    @Override
    public void attackEntity(AttackEntityHandler callback) {
        AttackEntityCallback.EVENT.register(callback::attack);
    }

    @Override
    public void useEntity(UseEntityHandler callback) {
        UseEntityCallback.EVENT.register(callback::use);
    }

    @Override
    public void useItem(UseItemHandler callback) {
        UseItemCallback.EVENT.register(callback::use);
    }

    @Override
    public void worldLoad(WorldLoadHandler callback) {
        ServerWorldEvents.LOAD.register(callback::loaded);
    }

    @Override
    public void livingDamaged(LivingDamageHandler callback) {
        DAMAGE_HANDLERS.add(callback);
    }

    @Override
    public void livingDeath(LivingDeathHandler callback) {
        DEATH_HANDLERS.add(callback);
    }

    @Override
    public void playerChangedWorld(PlayerWorldChangeHandler callback) {
        ServerEntityWorldChangeEvents.AFTER_PLAYER_CHANGE_WORLD.register(callback::changed);
    }
}