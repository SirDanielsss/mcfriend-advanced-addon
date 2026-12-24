/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.entity;
import net.donila.friend.platform.Platform;

import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.entity.ModEntities;
import net.donila.friend.entity.WorldLoaded;
import net.donila.friend.item.FormerOwnerPickaxe;
import net.donila.friend.talk.Lines;
import net.donila.friend.talk.Remark;
import net.donila.friend.task.Spots;
import net.donila.friend.task.Teleport;
import net.donila.friend.task.Departure;
import net.minecraft.entity.Entity;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemConvertible;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.Vec3i;
import net.minecraft.world.BlockView;
import net.minecraft.world.PersistentState;
import net.minecraft.world.ServerWorldAccess;
import net.minecraft.world.World;

public final class Appearance
extends PersistentState {
    public Appearance() { super(NAME); }
    private static final String NAME = "mcfriend_borya_appeared";
    private static final long FIRST_BOTTOM = 1L;
    public static boolean firstBottomOnPrepWall;
    private static final boolean WALL;
    private static final long NEW_WORLD = 1200L;
    private boolean decision;
    private static final Set<UUID> LOADED;

    public static boolean firstBottom(World world3) {
        return (!WALL || firstBottomOnPrepWall) && world3.getTime() / 24000L < 1L && world3.getTimeOfDay() / 24000L < 1L;
    }

    public void fromTag(NbtCompound TAG) {
        this.decision = TAG.getBoolean("решено");
    }

    public NbtCompound writeNbt(NbtCompound nbt) {
        nbt.putBoolean("решено", this.decision);
        return nbt;
    }

    public static void register() {
        Platform.get().events().playerJoin((player, server) -> Appearance.entered(player, server));
        Platform.get().events().playerDisconnect((player, server) -> LOADED.remove(player.getUuid()));
        Platform.get().network().c2s(WorldLoaded.TYPE, WorldLoaded.CODEC);
        Platform.get().network().onServer(WorldLoaded.TYPE, (sign, context) -> context.server().execute(() -> Appearance.loaded2(context.player())));
    }

    public static void loaded2(ServerPlayerEntity player) {
        if (player != null) {
            LOADED.add(player.getUuid());
        }
    }

    static boolean loaded(PlayerEntity player) {
        return LOADED.contains(player.getUuid());
    }

    public static void greet(BoryaEntity borya) {
        if (!Lines.know(Lines.FIRST_PHRASE)) {
            borya.greet(false);
            return;
        }
        for (PlayerEntity player : borya.getEntityWorld().getPlayers()) {
            if (!player.isAlive() || player.isSpectator() || !Appearance.loaded(player) || !Teleport.onPrepScreenN(player, borya) || !Remark.say2(borya, Lines.FIRST_PHRASE, null)) continue;
            borya.greet(false);
            McFriend.LOGGER.info("Боря: новый мир — ты меня увидел, первая фраза");
            return;
        }
    }

    private static void entered(ServerPlayerEntity player, MinecraftServer server) {
        BoryaEntity borya;
        LOADED.remove(player.getUuid());
        if (System.getProperty("fabric-api.gametest") != null) {
            return;
        }
        ServerWorld world3 = server.getOverworld();
        Appearance memory = (Appearance)world3.getPersistentStateManager().getOrCreate(Appearance::new, NAME);
        if (memory.decision) {
            return;
        }
        memory.decision = true;
        memory.markDirty();
        if (world3.getTime() < 1200L && player.getServerWorld() == world3 && !hasCompanion(server)
            && (borya = Appearance.appeared(player)) != null) {
            borya.greet(true);
        }
    }

    private static boolean hasCompanion(MinecraftServer server) {
        for (ServerWorld level : server.getWorlds()) {
            if (OwnLoading.of(level).hasSavedCompanion()
                || !level.getEntitiesByType(ModEntities.BORYA, borya -> borya.isAlive()).isEmpty()) {
                return true;
            }
        }
        return false;
    }

    public static BoryaEntity appeared(ServerPlayerEntity player) {
        ServerWorld world3 = player.getServerWorld();
        if (Departure.leave2((World)world3)) {
            McFriend.LOGGER.info("Боря: ушёл из этого мира навсегда — не появляюсь");
            return null;
        }
        BoryaEntity borya = (BoryaEntity)ModEntities.BORYA.create((World)world3);
        if (borya == null) {
            return null;
        }
        borya.bag().setStack(35, new ItemStack((ItemConvertible)Items.DIRT, 64));
        borya.bag().setStack(36, new ItemStack((ItemConvertible)Items.DIRT, 64));
        borya.bag().setStack(27, FormerOwnerPickaxe.newName());
        BlockPos ya = player.getBlockPos();
        BlockPos place3 = Spots.near((BlockView)world3, Spots.of((World)world3), ya, 2, 4, 4, 3, ya, borya.getHeight());
        Vec3d where = Vec3d.ofBottomCenter((Vec3i)(place3 != null ? place3 : ya));
        float turns = (float)(Math.atan2(player.getZ() - where.z, player.getX() - where.x) * 180.0 / Math.PI) - 90.0f;
        borya.refreshPositionAndAngles(where.x, where.y, where.z, turns, 0.0f);
        borya.setHeadYaw(turns);
        borya.initialize((ServerWorldAccess)world3, world3.getLocalDifficulty(borya.getBlockPos()), SpawnReason.COMMAND, null, null);
        world3.spawnEntity((Entity)borya);
        McFriend.LOGGER.info("Боря: новый мир — появился рядом с тобой, {}", borya.getBlockPos().toShortString());
        return borya;
    }

    static {
        WALL = System.getProperty("fabric-api.gametest") != null;
        LOADED = ConcurrentHashMap.newKeySet();
    }
}

