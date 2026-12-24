package net.donila.friend.neoforge;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import net.donila.friend.platform.Events;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.EntityLeaveLevelEvent;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.player.AttackEntityEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.event.level.LevelEvent;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import net.neoforged.neoforge.event.server.ServerStartingEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.server.ServerStoppingEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

/**
 * NeoForge-реализация серверных игровых событий.
 *
 * <p>Общий код подписывается обычными колбэками; здесь лежат их списки и по одному слушателю
 * NeoForge на каждый момент, который раздаёт вызов по списку.
 */
public final class NeoEvents implements Events {

    private static final List<java.util.function.Consumer<net.minecraft.server.MinecraftServer>> SERVER_TICK_START = new CopyOnWriteArrayList<>();
    private static final List<java.util.function.Consumer<net.minecraft.server.MinecraftServer>> SERVER_TICK_END = new CopyOnWriteArrayList<>();
    private static final List<java.util.function.Consumer<ServerLevel>> WORLD_TICK_END = new CopyOnWriteArrayList<>();
    private static final List<java.util.function.Consumer<net.minecraft.server.MinecraftServer>> SERVER_STARTING = new CopyOnWriteArrayList<>();
    private static final List<java.util.function.Consumer<net.minecraft.server.MinecraftServer>> SERVER_STARTED = new CopyOnWriteArrayList<>();
    private static final List<java.util.function.Consumer<net.minecraft.server.MinecraftServer>> SERVER_STOPPING = new CopyOnWriteArrayList<>();
    private static final List<java.util.function.Consumer<net.minecraft.server.MinecraftServer>> SERVER_STOPPED = new CopyOnWriteArrayList<>();
    private static final List<java.util.function.BiConsumer<ServerPlayer, net.minecraft.server.MinecraftServer>> PLAYER_JOIN = new CopyOnWriteArrayList<>();
    private static final List<java.util.function.BiConsumer<ServerPlayer, net.minecraft.server.MinecraftServer>> PLAYER_DISCONNECT = new CopyOnWriteArrayList<>();
    private static final List<java.util.function.BiConsumer<Entity, ServerLevel>> ENTITY_LOAD = new CopyOnWriteArrayList<>();
    private static final List<java.util.function.BiConsumer<Entity, ServerLevel>> ENTITY_UNLOAD = new CopyOnWriteArrayList<>();
    private static final List<UseBlockHandler> USE_BLOCK = new CopyOnWriteArrayList<>();
    private static final List<AttackBlockHandler> ATTACK_BLOCK = new CopyOnWriteArrayList<>();
    private static final List<BlockBreakHandler> BLOCK_BROKEN = new CopyOnWriteArrayList<>();
    private static final List<CommandHandler> COMMANDS = new CopyOnWriteArrayList<>();
    private static final List<AttackEntityHandler> ATTACK_ENTITY = new CopyOnWriteArrayList<>();
    private static final List<UseEntityHandler> USE_ENTITY = new CopyOnWriteArrayList<>();
    private static final List<UseItemHandler> USE_ITEM = new CopyOnWriteArrayList<>();
    private static final List<WorldLoadHandler> WORLD_LOAD = new CopyOnWriteArrayList<>();
    private static final List<LivingDamageHandler> LIVING_DAMAGED = new CopyOnWriteArrayList<>();
    private static final List<LivingDeathHandler> LIVING_DEATH = new CopyOnWriteArrayList<>();
    private static final List<PlayerWorldChangeHandler> PLAYER_CHANGED_WORLD = new CopyOnWriteArrayList<>();

    static void init() {
        NeoForge.EVENT_BUS.addListener((ServerTickEvent.Pre event) -> {
            for (var callback : SERVER_TICK_START) {
                callback.accept(event.getServer());
            }
        });

        NeoForge.EVENT_BUS.addListener((ServerTickEvent.Post event) -> {
            for (var callback : SERVER_TICK_END) {
                callback.accept(event.getServer());
            }
        });

        NeoForge.EVENT_BUS.addListener((LevelTickEvent.Post event) -> {
            if (event.getLevel() instanceof ServerLevel level) {
                for (var callback : WORLD_TICK_END) {
                    callback.accept(level);
                }
            }
        });

        NeoForge.EVENT_BUS.addListener((ServerStartingEvent event) -> SERVER_STARTING.forEach(c -> c.accept(event.getServer())));
        NeoForge.EVENT_BUS.addListener((ServerStartedEvent event) -> SERVER_STARTED.forEach(c -> c.accept(event.getServer())));
        NeoForge.EVENT_BUS.addListener((ServerStoppingEvent event) -> SERVER_STOPPING.forEach(c -> c.accept(event.getServer())));
        NeoForge.EVENT_BUS.addListener((ServerStoppedEvent event) -> SERVER_STOPPED.forEach(c -> c.accept(event.getServer())));

        NeoForge.EVENT_BUS.addListener((PlayerEvent.PlayerLoggedInEvent event) -> {
            if (event.getEntity() instanceof ServerPlayer player) {
                PLAYER_JOIN.forEach(c -> c.accept(player, player.server));
            }
        });

        NeoForge.EVENT_BUS.addListener((PlayerEvent.PlayerLoggedOutEvent event) -> {
            if (event.getEntity() instanceof ServerPlayer player) {
                PLAYER_DISCONNECT.forEach(c -> c.accept(player, player.server));
            }
        });

        NeoForge.EVENT_BUS.addListener((PlayerEvent.PlayerChangedDimensionEvent event) -> {
            if (event.getEntity() instanceof ServerPlayer player && player.server != null) {
                ServerLevel from = player.server.getLevel(event.getFrom());
                ServerLevel to = player.server.getLevel(event.getTo());
                if (from != null && to != null) {
                    PLAYER_CHANGED_WORLD.forEach(c -> c.changed(player, from, to));
                }
            }
        });

        NeoForge.EVENT_BUS.addListener((EntityJoinLevelEvent event) -> {
            if (event.getLevel() instanceof ServerLevel level) {
                ENTITY_LOAD.forEach(c -> c.accept(event.getEntity(), level));
            }
        });

        NeoForge.EVENT_BUS.addListener((EntityLeaveLevelEvent event) -> {
            if (event.getLevel() instanceof ServerLevel level) {
                ENTITY_UNLOAD.forEach(c -> c.accept(event.getEntity(), level));
            }
        });

        NeoForge.EVENT_BUS.addListener((PlayerInteractEvent.RightClickBlock event) -> {
            for (var callback : USE_BLOCK) {
                InteractionResult result = callback.use(event.getEntity(), event.getLevel(), event.getHand(), event.getHitVec());
                if (result != InteractionResult.PASS) {
                    event.setCanceled(true);
                }
            }
        });

        NeoForge.EVENT_BUS.addListener((PlayerInteractEvent.LeftClickBlock event) -> {
            for (var callback : ATTACK_BLOCK) {
                InteractionResult result = callback.attack(event.getEntity(), event.getLevel(), event.getHand(), event.getPos(), event.getFace());
                if (result != InteractionResult.PASS) {
                    event.setCanceled(true);
                }
            }
        });

        NeoForge.EVENT_BUS.addListener((BlockEvent.BreakEvent event) -> {
            if (!(event.getLevel() instanceof Level level)) {
                return;
            }
            BlockPos pos = event.getPos();
            BlockState state = event.getState();
            BlockEntity blockEntity = level.getBlockEntity(pos);
            for (var callback : BLOCK_BROKEN) {
                callback.broken(level, event.getPlayer(), pos, state, blockEntity);
            }
        });

        NeoForge.EVENT_BUS.addListener((RegisterCommandsEvent event) -> {
            for (var callback : COMMANDS) {
                callback.register(event.getDispatcher(), event.getBuildContext(), event.getCommandSelection());
            }
        });

        NeoForge.EVENT_BUS.addListener((AttackEntityEvent event) -> {
            for (var callback : ATTACK_ENTITY) {
                InteractionResult result = callback.attack(event.getEntity(), event.getEntity().level(), InteractionHand.MAIN_HAND, event.getTarget(), null);
                if (result != InteractionResult.PASS) {
                    event.setCanceled(true);
                }
            }
        });

        NeoForge.EVENT_BUS.addListener((PlayerInteractEvent.EntityInteract event) -> {
            for (var callback : USE_ENTITY) {
                InteractionResult result = callback.use(event.getEntity(), event.getLevel(), event.getHand(), event.getTarget(), null);
                if (result != InteractionResult.PASS) {
                    event.setCanceled(true);
                }
            }
        });

        NeoForge.EVENT_BUS.addListener((PlayerInteractEvent.RightClickItem event) -> {
            for (var callback : USE_ITEM) {
                InteractionResultHolder<ItemStack> result = callback.use(event.getEntity(), event.getLevel(), event.getHand());
                if (result.getResult() != InteractionResult.PASS) {
                    event.setCanceled(true);
                }
            }
        });

        NeoForge.EVENT_BUS.addListener((LevelEvent.Load event) -> {
            if (event.getLevel() instanceof ServerLevel level && level.getServer() != null) {
                for (var callback : WORLD_LOAD) {
                    callback.loaded(level.getServer(), level);
                }
            }
        });

        // NeoForge делит урон на Pre и Post. Post приходит после применения урона и, в отличие от
        // Forge, помнит исходную величину и заблокированную часть, поэтому колбэк получает те же
        // числа, что и на Fabric (AFTER_DAMAGE): базовый урон, фактически снятое здоровье и признак блока.
        NeoForge.EVENT_BUS.addListener((LivingDamageEvent.Post event) -> {
            LivingEntity entity = event.getEntity();
            boolean blocked = event.getBlockedDamage() > 0.0F;
            for (var callback : LIVING_DAMAGED) {
                callback.damaged(entity, event.getSource(), event.getOriginalDamage(), event.getNewDamage(), blocked);
            }
        });

        NeoForge.EVENT_BUS.addListener((LivingDeathEvent event) -> {
            for (var callback : LIVING_DEATH) {
                callback.died(event.getEntity(), event.getSource());
            }
        });
    }

    @Override
    public void serverTickStart(java.util.function.Consumer<net.minecraft.server.MinecraftServer> callback) {
        SERVER_TICK_START.add(callback);
    }

    @Override
    public void serverTickEnd(java.util.function.Consumer<net.minecraft.server.MinecraftServer> callback) {
        SERVER_TICK_END.add(callback);
    }

    @Override
    public void worldTickEnd(java.util.function.Consumer<ServerLevel> callback) {
        WORLD_TICK_END.add(callback);
    }

    @Override
    public void serverStarting(java.util.function.Consumer<net.minecraft.server.MinecraftServer> callback) {
        SERVER_STARTING.add(callback);
    }

    @Override
    public void serverStarted(java.util.function.Consumer<net.minecraft.server.MinecraftServer> callback) {
        SERVER_STARTED.add(callback);
    }

    @Override
    public void serverStopping(java.util.function.Consumer<net.minecraft.server.MinecraftServer> callback) {
        SERVER_STOPPING.add(callback);
    }

    @Override
    public void serverStopped(java.util.function.Consumer<net.minecraft.server.MinecraftServer> callback) {
        SERVER_STOPPED.add(callback);
    }

    @Override
    public void playerJoin(java.util.function.BiConsumer<ServerPlayer, net.minecraft.server.MinecraftServer> callback) {
        PLAYER_JOIN.add(callback);
    }

    @Override
    public void playerDisconnect(java.util.function.BiConsumer<ServerPlayer, net.minecraft.server.MinecraftServer> callback) {
        PLAYER_DISCONNECT.add(callback);
    }

    @Override
    public void entityLoad(java.util.function.BiConsumer<Entity, ServerLevel> callback) {
        ENTITY_LOAD.add(callback);
    }

    @Override
    public void entityUnload(java.util.function.BiConsumer<Entity, ServerLevel> callback) {
        ENTITY_UNLOAD.add(callback);
    }

    @Override
    public void useBlock(UseBlockHandler callback) {
        USE_BLOCK.add(callback);
    }

    @Override
    public void attackBlock(AttackBlockHandler callback) {
        ATTACK_BLOCK.add(callback);
    }

    @Override
    public void blockBroken(BlockBreakHandler callback) {
        BLOCK_BROKEN.add(callback);
    }

    @Override
    public void registerCommands(CommandHandler callback) {
        COMMANDS.add(callback);
    }

    @Override
    public void attackEntity(AttackEntityHandler callback) {
        ATTACK_ENTITY.add(callback);
    }

    @Override
    public void useEntity(UseEntityHandler callback) {
        USE_ENTITY.add(callback);
    }

    @Override
    public void useItem(UseItemHandler callback) {
        USE_ITEM.add(callback);
    }

    @Override
    public void worldLoad(WorldLoadHandler callback) {
        WORLD_LOAD.add(callback);
    }

    @Override
    public void livingDamaged(LivingDamageHandler callback) {
        LIVING_DAMAGED.add(callback);
    }

    @Override
    public void livingDeath(LivingDeathHandler callback) {
        LIVING_DEATH.add(callback);
    }

    @Override
    public void playerChangedWorld(PlayerWorldChangeHandler callback) {
        PLAYER_CHANGED_WORLD.add(callback);
    }
}
