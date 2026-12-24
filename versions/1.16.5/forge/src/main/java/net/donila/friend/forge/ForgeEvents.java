package net.donila.friend.forge;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import net.donila.friend.platform.Events;
import net.minecraft.command.Commands;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.ActionResultType;
import net.minecraft.util.DamageSource;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockRayTraceResult;
import net.minecraft.util.math.EntityRayTraceResult;
import net.minecraft.world.IWorld;
import net.minecraft.world.World;
import net.minecraft.world.server.ServerWorld;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.EntityJoinWorldEvent;
import net.minecraftforge.event.entity.EntityLeaveWorldEvent;
import net.minecraftforge.event.entity.living.LivingDamageEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.player.AttackEntityEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.world.BlockEvent;
import net.minecraftforge.event.world.WorldEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.event.server.FMLServerStartedEvent;
import net.minecraftforge.fml.event.server.FMLServerStartingEvent;
import net.minecraftforge.fml.event.server.FMLServerStoppedEvent;
import net.minecraftforge.fml.event.server.FMLServerStoppingEvent;
import net.minecraftforge.fml.server.ServerLifecycleHooks;

/** Forge event bus adapted to the shared Events SPI (1.16.5, MCP names). */
public final class ForgeEvents implements Events {

    private final List<Consumer<MinecraftServer>> serverTickStart = new CopyOnWriteArrayList<>();
    private final List<Consumer<MinecraftServer>> serverTickEnd = new CopyOnWriteArrayList<>();
    private final List<Consumer<ServerWorld>> worldTickEnd = new CopyOnWriteArrayList<>();
    private final List<Consumer<MinecraftServer>> serverStarting = new CopyOnWriteArrayList<>();
    private final List<Consumer<MinecraftServer>> serverStarted = new CopyOnWriteArrayList<>();
    private final List<Consumer<MinecraftServer>> serverStopping = new CopyOnWriteArrayList<>();
    private final List<Consumer<MinecraftServer>> serverStopped = new CopyOnWriteArrayList<>();
    private final List<BiConsumer<ServerPlayerEntity, MinecraftServer>> playerJoin = new CopyOnWriteArrayList<>();
    private final List<BiConsumer<ServerPlayerEntity, MinecraftServer>> playerDisconnect = new CopyOnWriteArrayList<>();
    private final List<BiConsumer<Entity, ServerWorld>> entityLoad = new CopyOnWriteArrayList<>();
    private final List<BiConsumer<Entity, ServerWorld>> entityUnload = new CopyOnWriteArrayList<>();
    private final List<UseBlockHandler> useBlock = new CopyOnWriteArrayList<>();
    private final List<AttackBlockHandler> attackBlock = new CopyOnWriteArrayList<>();
    private final List<BlockBreakHandler> blockBroken = new CopyOnWriteArrayList<>();
    private final List<CommandHandler> commands = new CopyOnWriteArrayList<>();
    private final List<AttackEntityHandler> attackEntity = new CopyOnWriteArrayList<>();
    private final List<UseEntityHandler> useEntity = new CopyOnWriteArrayList<>();
    private final List<UseItemHandler> useItem = new CopyOnWriteArrayList<>();
    private final List<WorldLoadHandler> worldLoad = new CopyOnWriteArrayList<>();
    private final List<LivingDamageHandler> livingDamaged = new CopyOnWriteArrayList<>();
    private final List<LivingDeathHandler> livingDeath = new CopyOnWriteArrayList<>();
    private final List<PlayerWorldChangeHandler> playerChangedWorld = new CopyOnWriteArrayList<>();

    public ForgeEvents() {
        MinecraftForge.EVENT_BUS.register(this);
    }

    @Override
    public void serverTickStart(Consumer<MinecraftServer> callback) {
        serverTickStart.add(callback);
    }

    @Override
    public void serverTickEnd(Consumer<MinecraftServer> callback) {
        serverTickEnd.add(callback);
    }

    @Override
    public void worldTickEnd(Consumer<ServerWorld> callback) {
        worldTickEnd.add(callback);
    }

    @Override
    public void serverStarting(Consumer<MinecraftServer> callback) {
        serverStarting.add(callback);
    }

    @Override
    public void serverStarted(Consumer<MinecraftServer> callback) {
        serverStarted.add(callback);
    }

    @Override
    public void serverStopping(Consumer<MinecraftServer> callback) {
        serverStopping.add(callback);
    }

    @Override
    public void serverStopped(Consumer<MinecraftServer> callback) {
        serverStopped.add(callback);
    }

    @Override
    public void playerJoin(BiConsumer<ServerPlayerEntity, MinecraftServer> callback) {
        playerJoin.add(callback);
    }

    @Override
    public void playerDisconnect(BiConsumer<ServerPlayerEntity, MinecraftServer> callback) {
        playerDisconnect.add(callback);
    }

    @Override
    public void entityLoad(BiConsumer<Entity, ServerWorld> callback) {
        entityLoad.add(callback);
    }

    @Override
    public void entityUnload(BiConsumer<Entity, ServerWorld> callback) {
        entityUnload.add(callback);
    }

    @Override
    public void useBlock(UseBlockHandler callback) {
        useBlock.add(callback);
    }

    @Override
    public void attackBlock(AttackBlockHandler callback) {
        attackBlock.add(callback);
    }

    @Override
    public void blockBroken(BlockBreakHandler callback) {
        blockBroken.add(callback);
    }

    @Override
    public void registerCommands(CommandHandler callback) {
        commands.add(callback);
    }

    @Override
    public void attackEntity(AttackEntityHandler callback) {
        attackEntity.add(callback);
    }

    @Override
    public void useEntity(UseEntityHandler callback) {
        useEntity.add(callback);
    }

    @Override
    public void useItem(UseItemHandler callback) {
        useItem.add(callback);
    }

    @Override
    public void worldLoad(WorldLoadHandler callback) {
        worldLoad.add(callback);
    }

    @Override
    public void livingDamaged(LivingDamageHandler callback) {
        livingDamaged.add(callback);
    }

    @Override
    public void livingDeath(LivingDeathHandler callback) {
        livingDeath.add(callback);
    }

    @Override
    public void playerChangedWorld(PlayerWorldChangeHandler callback) {
        playerChangedWorld.add(callback);
    }

    // ---------------------------------------------------------------- handlers

    @SubscribeEvent
    public void onServerTick(TickEvent.ServerTickEvent event) {
        MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
        if (server == null) {
            return;
        }
        List<Consumer<MinecraftServer>> callbacks =
                event.phase == TickEvent.Phase.START ? serverTickStart : serverTickEnd;
        for (Consumer<MinecraftServer> callback : callbacks) {
            callback.accept(server);
        }
    }

    @SubscribeEvent
    public void onWorldTick(TickEvent.WorldTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.world instanceof ServerWorld)) {
            return;
        }
        ServerWorld world = (ServerWorld) event.world;
        for (Consumer<ServerWorld> callback : worldTickEnd) {
            callback.accept(world);
        }
    }

    @SubscribeEvent
    public void onServerStarting(FMLServerStartingEvent event) {
        for (Consumer<MinecraftServer> callback : serverStarting) {
            callback.accept(event.getServer());
        }
    }

    @SubscribeEvent
    public void onServerStarted(FMLServerStartedEvent event) {
        for (Consumer<MinecraftServer> callback : serverStarted) {
            callback.accept(event.getServer());
        }
    }

    @SubscribeEvent
    public void onServerStopping(FMLServerStoppingEvent event) {
        for (Consumer<MinecraftServer> callback : serverStopping) {
            callback.accept(event.getServer());
        }
    }

    @SubscribeEvent
    public void onServerStopped(FMLServerStoppedEvent event) {
        for (Consumer<MinecraftServer> callback : serverStopped) {
            callback.accept(event.getServer());
        }
    }

    @SubscribeEvent
    public void onPlayerJoin(PlayerEvent.PlayerLoggedInEvent event) {
        if (!(event.getPlayer() instanceof ServerPlayerEntity)) {
            return;
        }
        ServerPlayerEntity player = (ServerPlayerEntity) event.getPlayer();
        for (BiConsumer<ServerPlayerEntity, MinecraftServer> callback : playerJoin) {
            callback.accept(player, player.server);
        }
    }

    @SubscribeEvent
    public void onPlayerLeave(PlayerEvent.PlayerLoggedOutEvent event) {
        if (!(event.getPlayer() instanceof ServerPlayerEntity)) {
            return;
        }
        ServerPlayerEntity player = (ServerPlayerEntity) event.getPlayer();
        for (BiConsumer<ServerPlayerEntity, MinecraftServer> callback : playerDisconnect) {
            callback.accept(player, player.server);
        }
    }

    @SubscribeEvent
    public void onEntityJoin(EntityJoinWorldEvent event) {
        if (!(event.getWorld() instanceof ServerWorld)) {
            return;
        }
        ServerWorld world = (ServerWorld) event.getWorld();
        for (BiConsumer<Entity, ServerWorld> callback : entityLoad) {
            callback.accept(event.getEntity(), world);
        }
    }

    @SubscribeEvent
    public void onEntityLeave(EntityLeaveWorldEvent event) {
        if (!(event.getWorld() instanceof ServerWorld)) {
            return;
        }
        ServerWorld world = (ServerWorld) event.getWorld();
        for (BiConsumer<Entity, ServerWorld> callback : entityUnload) {
            callback.accept(event.getEntity(), world);
        }
    }

    @SubscribeEvent
    public void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
        if (useBlock.isEmpty()) {
            return;
        }
        BlockRayTraceResult hit = event.getHitVec();
        ActionResultType result = null;
        for (UseBlockHandler handler : useBlock) {
            ActionResultType current = handler.use(event.getPlayer(), event.getWorld(),
                    event.getHand(), hit);
            if (current != null && current != ActionResultType.PASS) {
                result = current;
            }
        }
        if (result != null) {
            event.setCanceled(true);
            event.setCancellationResult(result);
        }
    }

    @SubscribeEvent
    public void onLeftClickBlock(PlayerInteractEvent.LeftClickBlock event) {
        if (attackBlock.isEmpty()) {
            return;
        }
        ActionResultType result = null;
        for (AttackBlockHandler handler : attackBlock) {
            ActionResultType current = handler.attack(event.getPlayer(), event.getWorld(),
                    event.getHand(), event.getPos(), event.getFace());
            if (current != null && current != ActionResultType.PASS) {
                result = current;
            }
        }
        if (result != null) {
            event.setCanceled(true);
            event.setCancellationResult(result);
        }
    }

    @SubscribeEvent
    public void onBlockBreak(BlockEvent.BreakEvent event) {
        if (blockBroken.isEmpty()) {
            return;
        }
        IWorld iworld = event.getWorld();
        if (!(iworld instanceof World)) {
            return;
        }
        World world = (World) iworld;
        for (BlockBreakHandler handler : blockBroken) {
            handler.broken(world, event.getPlayer(), event.getPos(), event.getState(), null);
        }
    }

    @SubscribeEvent
    public void onRegisterCommands(RegisterCommandsEvent event) {
        for (CommandHandler handler : commands) {
            handler.register(event.getDispatcher(),
                    event.getEnvironment() == Commands.EnvironmentType.DEDICATED, true);
        }
    }

    @SubscribeEvent
    public void onAttackEntity(AttackEntityEvent event) {
        if (attackEntity.isEmpty()) {
            return;
        }
        PlayerEntity player = event.getPlayer();
        ActionResultType result = null;
        for (AttackEntityHandler handler : attackEntity) {
            ActionResultType current = handler.attack(player, player.level, Hand.MAIN_HAND,
                    event.getTarget(), null);
            if (current != null && current != ActionResultType.PASS) {
                result = current;
            }
        }
        if (result == ActionResultType.FAIL) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public void onEntityInteract(PlayerInteractEvent.EntityInteract event) {
        if (useEntity.isEmpty()) {
            return;
        }
        EntityRayTraceResult hit = new EntityRayTraceResult(event.getTarget());
        ActionResultType result = null;
        for (UseEntityHandler handler : useEntity) {
            ActionResultType current = handler.use(event.getPlayer(), event.getWorld(),
                    event.getHand(), event.getTarget(), hit);
            if (current != null && current != ActionResultType.PASS) {
                result = current;
            }
        }
        if (result != null) {
            event.setCanceled(true);
            event.setCancellationResult(result);
        }
    }

    @SubscribeEvent
    public void onRightClickItem(PlayerInteractEvent.RightClickItem event) {
        if (useItem.isEmpty()) {
            return;
        }
        ActionResultType result = null;
        for (UseItemHandler handler : useItem) {
            net.minecraft.util.ActionResult<net.minecraft.item.ItemStack> current =
                    handler.use(event.getPlayer(), event.getWorld(), event.getHand());
            if (current != null && current.getResult() != ActionResultType.PASS) {
                result = current.getResult();
            }
        }
        if (result != null) {
            event.setCanceled(true);
            event.setCancellationResult(result);
        }
    }

    @SubscribeEvent
    public void onWorldLoad(WorldEvent.Load event) {
        if (worldLoad.isEmpty() || !(event.getWorld() instanceof ServerWorld)) {
            return;
        }
        ServerWorld world = (ServerWorld) event.getWorld();
        for (WorldLoadHandler handler : worldLoad) {
            handler.loaded(world.getServer(), world);
        }
    }

    @SubscribeEvent
    public void onLivingDamage(LivingDamageEvent event) {
        LivingEntity entity = event.getEntityLiving();
        DamageSource source = event.getSource();
        float amount = event.getAmount();
        for (LivingDamageHandler handler : livingDamaged) {
            handler.damaged(entity, source, amount, amount, false);
        }
    }

    @SubscribeEvent
    public void onLivingDeath(LivingDeathEvent event) {
        LivingEntity entity = event.getEntityLiving();
        DamageSource source = event.getSource();
        for (LivingDeathHandler handler : livingDeath) {
            handler.died(entity, source);
        }
    }

    @SubscribeEvent
    public void onPlayerChangedDimension(PlayerEvent.PlayerChangedDimensionEvent event) {
        if (playerChangedWorld.isEmpty() || !(event.getPlayer() instanceof ServerPlayerEntity)) {
            return;
        }
        ServerPlayerEntity player = (ServerPlayerEntity) event.getPlayer();
        MinecraftServer server = player.server;
        if (server == null) {
            return;
        }
        ServerWorld from = server.getLevel(event.getFrom());
        ServerWorld to = server.getLevel(event.getTo());
        if (from == null || to == null) {
            return;
        }
        for (PlayerWorldChangeHandler handler : playerChangedWorld) {
            handler.changed(player, from, to);
        }
    }
}
