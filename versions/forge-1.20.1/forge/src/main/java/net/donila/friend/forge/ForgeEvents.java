package net.donila.friend.forge;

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
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.EntityLeaveLevelEvent;
import net.minecraftforge.event.entity.living.LivingDamageEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.player.AttackEntityEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.event.level.LevelEvent;
import net.minecraftforge.event.server.ServerStartedEvent;
import net.minecraftforge.event.server.ServerStartingEvent;
import net.minecraftforge.event.server.ServerStoppedEvent;
import net.minecraftforge.event.server.ServerStoppingEvent;

/**
 * Forge implementation of the server-side game events.
 *
 * <p>The shared code subscribes through plain callbacks; this class keeps the callback lists
 * and registers one Forge listener per moment that fans out to them.
 */
public final class ForgeEvents implements Events {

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
        // 1.20.1 has one tick event class per side and tells the two moments apart by phase,
        // where 1.21 has a Pre/Post class for each of them.
        MinecraftForge.EVENT_BUS.addListener((TickEvent.ServerTickEvent event) -> {
            if (event.phase != TickEvent.Phase.START) {
                return;
            }
            for (var callback : SERVER_TICK_START) {
                callback.accept(event.getServer());
            }
        });

        MinecraftForge.EVENT_BUS.addListener((TickEvent.ServerTickEvent event) -> {
            if (event.phase != TickEvent.Phase.END) {
                return;
            }
            for (var callback : SERVER_TICK_END) {
                callback.accept(event.getServer());
            }
        });

        MinecraftForge.EVENT_BUS.addListener((TickEvent.LevelTickEvent event) -> {
            if (event.phase != TickEvent.Phase.END) {
                return;
            }
            if (event.level instanceof ServerLevel level) {
                for (var callback : WORLD_TICK_END) {
                    callback.accept(level);
                }
            }
        });

        MinecraftForge.EVENT_BUS.addListener((ServerStartingEvent event) -> SERVER_STARTING.forEach(c -> c.accept(event.getServer())));
        MinecraftForge.EVENT_BUS.addListener((ServerStartedEvent event) -> SERVER_STARTED.forEach(c -> c.accept(event.getServer())));
        MinecraftForge.EVENT_BUS.addListener((ServerStoppingEvent event) -> SERVER_STOPPING.forEach(c -> c.accept(event.getServer())));
        MinecraftForge.EVENT_BUS.addListener((ServerStoppedEvent event) -> SERVER_STOPPED.forEach(c -> c.accept(event.getServer())));

        MinecraftForge.EVENT_BUS.addListener((PlayerEvent.PlayerLoggedInEvent event) -> {
            if (event.getEntity() instanceof ServerPlayer player) {
                PLAYER_JOIN.forEach(c -> c.accept(player, player.server));
            }
        });

        MinecraftForge.EVENT_BUS.addListener((PlayerEvent.PlayerLoggedOutEvent event) -> {
            if (event.getEntity() instanceof ServerPlayer player) {
                PLAYER_DISCONNECT.forEach(c -> c.accept(player, player.server));
            }
        });

        MinecraftForge.EVENT_BUS.addListener((PlayerEvent.PlayerChangedDimensionEvent event) -> {
            if (event.getEntity() instanceof ServerPlayer player && player.server != null) {
                ServerLevel from = player.server.getLevel(event.getFrom());
                ServerLevel to = player.server.getLevel(event.getTo());
                if (from != null && to != null) {
                    PLAYER_CHANGED_WORLD.forEach(c -> c.changed(player, from, to));
                }
            }
        });

        MinecraftForge.EVENT_BUS.addListener((EntityJoinLevelEvent event) -> {
            if (event.getLevel() instanceof ServerLevel level) {
                ENTITY_LOAD.forEach(c -> c.accept(event.getEntity(), level));
            }
        });

        MinecraftForge.EVENT_BUS.addListener((EntityLeaveLevelEvent event) -> {
            if (event.getLevel() instanceof ServerLevel level) {
                ENTITY_UNLOAD.forEach(c -> c.accept(event.getEntity(), level));
            }
        });

        MinecraftForge.EVENT_BUS.addListener((PlayerInteractEvent.RightClickBlock event) -> {
            for (var callback : USE_BLOCK) {
                InteractionResult result = callback.use(event.getEntity(), event.getLevel(), event.getHand(), event.getHitVec());
                if (result != InteractionResult.PASS) {
                    event.setCanceled(true);
                }
            }
        });

        MinecraftForge.EVENT_BUS.addListener((PlayerInteractEvent.LeftClickBlock event) -> {
            for (var callback : ATTACK_BLOCK) {
                InteractionResult result = callback.attack(event.getEntity(), event.getLevel(), event.getHand(), event.getPos(), event.getFace());
                if (result != InteractionResult.PASS) {
                    event.setCanceled(true);
                }
            }
        });

        MinecraftForge.EVENT_BUS.addListener((BlockEvent.BreakEvent event) -> {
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

        MinecraftForge.EVENT_BUS.addListener((RegisterCommandsEvent event) -> {
            for (var callback : COMMANDS) {
                callback.register(event.getDispatcher(), event.getBuildContext(), event.getCommandSelection());
            }
        });

        MinecraftForge.EVENT_BUS.addListener((AttackEntityEvent event) -> {
            for (var callback : ATTACK_ENTITY) {
                InteractionResult result = callback.attack(event.getEntity(), event.getEntity().level(), InteractionHand.MAIN_HAND, event.getTarget(), null);
                if (result != InteractionResult.PASS) {
                    event.setCanceled(true);
                }
            }
        });

        MinecraftForge.EVENT_BUS.addListener((PlayerInteractEvent.EntityInteract event) -> {
            for (var callback : USE_ENTITY) {
                InteractionResult result = callback.use(event.getEntity(), event.getLevel(), event.getHand(), event.getTarget(), null);
                if (result != InteractionResult.PASS) {
                    event.setCanceled(true);
                }
            }
        });

        MinecraftForge.EVENT_BUS.addListener((PlayerInteractEvent.RightClickItem event) -> {
            for (var callback : USE_ITEM) {
                InteractionResultHolder<ItemStack> result = callback.use(event.getEntity(), event.getLevel(), event.getHand());
                if (result.getResult() != InteractionResult.PASS) {
                    event.setCanceled(true);
                }
            }
        });

        MinecraftForge.EVENT_BUS.addListener((LevelEvent.Load event) -> {
            if (event.getLevel() instanceof ServerLevel level && level.getServer() != null) {
                for (var callback : WORLD_LOAD) {
                    callback.loaded(level.getServer(), level);
                }
            }
        });

        MinecraftForge.EVENT_BUS.addListener((LivingDamageEvent event) -> {
            LivingEntity entity = event.getEntity();
            for (var callback : LIVING_DAMAGED) {
                // Forge's damage event is post-mitigation only, so base and taken are the same number
                // here and nothing reports the damage as blocked.
                callback.damaged(entity, event.getSource(), event.getAmount(), event.getAmount(), false);
            }
        });

        MinecraftForge.EVENT_BUS.addListener((LivingDeathEvent event) -> {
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
