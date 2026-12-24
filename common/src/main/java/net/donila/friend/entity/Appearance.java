package net.donila.friend.entity;

import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.donila.friend.platform.Platform;
import net.donila.friend.McFriend;
import net.donila.friend.item.FormerOwnerPickaxe;
import net.donila.friend.talk.Lines;
import net.donila.friend.talk.Remark;
import net.donila.friend.task.Spots;
import net.donila.friend.task.Teleport;
import net.donila.friend.task.Departure;





import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.phys.Vec3;

public final class Appearance extends SavedData {
    private static final String NAME = "mcfriend_borya_appeared";
    private static final Factory<Appearance> FACTORY = new Factory<>(Appearance::new, Appearance::load, null);
    private static final long FIRST_BOTTOM = 1L;
    public static boolean firstBottomOnPrepWall;
    private static final boolean WALL = System.getProperty("fabric-api.gametest") != null;
    private static final long NEW_WORLD = 1200L;
    private boolean decision;
    private static final Set<UUID> LOADED = ConcurrentHashMap.newKeySet();

    public static boolean firstBottom(Level world3) {
        return (!WALL || firstBottomOnPrepWall) && world3.getGameTime() / 24000L < 1L && world3.getDayTime() / 24000L < 1L;
    }

    private Appearance() {
    }

    private static Appearance load(CompoundTag TAG, Provider registries) {
        Appearance memory = new Appearance();
        memory.decision = TAG.getBoolean("решено");
        return memory;
    }

    public CompoundTag save(CompoundTag nbt, Provider registryLookup) {
        nbt.putBoolean("решено", this.decision);
        return nbt;
    }

    public static void register() {
        Platform.get().events().playerJoin((connection, server) -> entered(connection, server));
        Platform.get().events().playerDisconnect((connection, server) -> LOADED.remove(connection.getUUID()));
        Platform.get().network().c2s(WorldLoaded.TYPE, WorldLoaded.CODEC);
        Platform.get().network().onServer(WorldLoaded.TYPE, (sign, context) -> context.server().execute(() -> loaded2(context.player())));
    }

    public static void loaded2(ServerPlayer player) {
        if (player != null) {
            LOADED.add(player.getUUID());
        }
    }

    static boolean loaded(Player player) {
        return LOADED.contains(player.getUUID());
    }

    public static void greet(BoryaEntity borya) {
        if (!Lines.know(Lines.FIRST_PHRASE)) {
            borya.greet(false);
        } else {
            for (Player player : borya.level().players()) {
                if (player.isAlive()
                    && !player.isSpectator()
                    && loaded(player)
                    && Teleport.onPrepScreenN(player, borya)
                    && Remark.say2(borya, Lines.FIRST_PHRASE, null)) {
                    borya.greet(false);
                    McFriend.LOGGER.info("Боря: новый мир — ты меня увидел, первая фраза");
                    return;
                }
            }
        }
    }

    private static void entered(ServerPlayer player, MinecraftServer server) {
        LOADED.remove(player.getUUID());
        if (System.getProperty("fabric-api.gametest") == null) {
            ServerLevel world3 = server.overworld();
            Appearance memory = (Appearance)world3.getDataStorage().computeIfAbsent(FACTORY, "mcfriend_borya_appeared");
            if (!memory.decision) {
                memory.decision = true;
                memory.setDirty();
                if (world3.getGameTime() < 1200L && player.serverLevel() == world3 && !hasCompanion(server)) {
                    BoryaEntity borya = appeared(player);
                    if (borya != null) {
                        borya.greet(true);
                    }
                }
            }
        }
    }

    private static boolean hasCompanion(MinecraftServer server) {
        for (ServerLevel level : server.getAllLevels()) {
            if (OwnLoading.of(level).hasSavedCompanion()
                || !level.getEntities(ModEntities.BORYA, borya -> borya.isAlive()).isEmpty()) {
                return true;
            }
        }
        return false;
    }

    public static BoryaEntity appeared(ServerPlayer player) {
        ServerLevel world3 = player.serverLevel();
        if (Departure.leave2(world3)) {
            McFriend.LOGGER.info("Боря: ушёл из этого мира навсегда — не появляюсь");
            return null;
        }

        BoryaEntity borya = (BoryaEntity)ModEntities.BORYA.create(world3);
        if (borya == null) {
            return null;
        }

        borya.bag().setItem(35, new ItemStack(Items.DIRT, 64));
        borya.bag().setItem(36, new ItemStack(Items.DIRT, 64));
        borya.bag().setItem(27, FormerOwnerPickaxe.newName());
        BlockPos ya = player.blockPosition();
        BlockPos place3 = Spots.near(world3, Spots.of(world3), ya, 2, 4, 4, 3, ya, borya.getBbHeight());
        Vec3 where = Vec3.atBottomCenterOf(place3 != null ? place3 : ya);
        float turns = (float)(Math.atan2(player.getZ() - where.z, player.getX() - where.x) * 180.0 / Math.PI) - 90.0F;
        borya.moveTo(where.x, where.y, where.z, turns, 0.0F);
        borya.setYHeadRot(turns);
        borya.finalizeSpawn(world3, world3.getCurrentDifficultyAt(borya.blockPosition()), MobSpawnType.COMMAND, null);
        world3.addFreshEntity(borya);
        McFriend.LOGGER.info("Боря: новый мир — появился рядом с тобой, {}", borya.blockPosition().toShortString());
        return borya;
    }
}
