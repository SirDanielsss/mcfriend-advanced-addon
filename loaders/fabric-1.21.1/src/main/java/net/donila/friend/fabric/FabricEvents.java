package net.donila.friend.fabric;

import java.util.function.BiConsumer;
import java.util.function.Consumer;
import net.donila.friend.platform.Events;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.entity.event.v1.ServerEntityWorldChangeEvents;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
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
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;

/** Fabric implementation of the server events used by the shared code. */
public final class FabricEvents implements Events {

    @Override
    public void serverTickStart(Consumer<MinecraftServer> callback) {
        ServerTickEvents.START_SERVER_TICK.register(callback::accept);
    }

    @Override
    public void serverTickEnd(Consumer<MinecraftServer> callback) {
        ServerTickEvents.END_SERVER_TICK.register(callback::accept);
    }

    @Override
    public void worldTickEnd(Consumer<ServerLevel> callback) {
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
    public void playerJoin(BiConsumer<ServerPlayer, MinecraftServer> callback) {
        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> callback.accept(handler.getPlayer(), server));
    }

    @Override
    public void playerDisconnect(BiConsumer<ServerPlayer, MinecraftServer> callback) {
        ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> callback.accept(handler.getPlayer(), server));
    }

    @Override
    public void entityLoad(BiConsumer<Entity, ServerLevel> callback) {
        ServerEntityEvents.ENTITY_LOAD.register((entity, world) -> callback.accept(entity, world));
    }

    @Override
    public void entityUnload(BiConsumer<Entity, ServerLevel> callback) {
        ServerEntityEvents.ENTITY_UNLOAD.register((entity, world) -> callback.accept(entity, world));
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
        CommandRegistrationCallback.EVENT.register(callback::register);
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
        ServerLivingEntityEvents.AFTER_DAMAGE.register(callback::damaged);
    }

    @Override
    public void livingDeath(LivingDeathHandler callback) {
        ServerLivingEntityEvents.AFTER_DEATH.register(callback::died);
    }

    @Override
    public void playerChangedWorld(PlayerWorldChangeHandler callback) {
        ServerEntityWorldChangeEvents.AFTER_PLAYER_CHANGE_WORLD.register(callback::changed);
    }
}
