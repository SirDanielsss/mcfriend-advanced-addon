package net.donila.friend.entity;

import java.util.Comparator;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.Map.Entry;
import net.donila.friend.platform.Platform;
import net.donila.friend.McFriend;
import net.donila.friend.mind.Settings;

import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerChunkCache;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.TicketType;
import net.minecraft.world.entity.Entity.RemovalReason;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.saveddata.SavedData;

public final class OwnLoading extends SavedData {
    private static final String NAME = "mcfriend_own_loading";
    public static final Factory<OwnLoading> FACTORY = new Factory<>(OwnLoading::new, OwnLoading::load, null);
    public static final TicketType<ChunkPos> TICKET = TicketType.create("mcfriend_borya", Comparator.comparingLong(ChunkPos::toLong));
    private static final int WAKE = 1200;
    public static final TicketType<ChunkPos> ALARM = TicketType.create("mcfriend_borya_wake", Comparator.comparingLong(ChunkPos::toLong), 1200);
    private final Map<UUID, Long> where = new HashMap<>();

    public static OwnLoading of(ServerLevel level) {
        return (OwnLoading)level.getDataStorage().computeIfAbsent(FACTORY, "mcfriend_own_loading");
    }

    boolean hasSavedCompanion() {
        return !this.where.isEmpty();
    }

    public static void register() {
        Platform.get().events().serverStarted(OwnLoading::wokeHim);
    }

    private static void wokeHim(MinecraftServer server) {
        int radius = Settings.get().ownLoading();

        for (ServerLevel level : server.getAllLevels()) {
            for (Entry<UUID, Long> e : of(level).where.entrySet()) {
                ChunkPos piece3 = new ChunkPos(e.getValue());
                level.getChunkSource().addRegionTicket(ALARM, piece3, radius, piece3);
                McFriend.LOGGER.info("Своя прогрузка: бужу место Бори {} в {}, кусок {}", new Object[]{e.getKey(), level.dimension().location(), piece3});
            }
        }
    }

    static void hold(BoryaEntity borya) {
        ServerLevel level = (ServerLevel)borya.level();
        ChunkPos here = borya.chunkPosition();
        int radius = Settings.get().ownLoading();
        if (!here.equals(borya.ticketWhere) || radius != borya.ticketRadius) {
            ServerChunkCache piece2 = level.getChunkSource();
            piece2.addRegionTicket(TICKET, here, radius, here);
            if (borya.ticketWhere != null) {
                piece2.removeRegionTicket(TICKET, borya.ticketWhere, borya.ticketRadius, borya.ticketWhere);
            }

            borya.ticketWhere = here;
            borya.ticketRadius = radius;
            OwnLoading data = of(level);
            data.where.put(borya.getUUID(), here.toLong());
            data.setDirty();
        }
    }

    static void release2(BoryaEntity borya, RemovalReason whySo) {
        ServerLevel level = (ServerLevel)borya.level();
        if (borya.ticketWhere != null) {
            level.getChunkSource().removeRegionTicket(TICKET, borya.ticketWhere, borya.ticketRadius, borya.ticketWhere);
            borya.ticketWhere = null;
        }

        if (whySo != RemovalReason.UNLOADED_TO_CHUNK && whySo != RemovalReason.UNLOADED_WITH_PLAYER) {
            OwnLoading data = of(level);
            if (data.where.remove(borya.getUUID()) != null) {
                data.setDirty();
            }
        }
    }

    public CompoundTag save(CompoundTag nbt, Provider registryLookup) {
        CompoundTag all = new CompoundTag();

        for (Entry<UUID, Long> e : this.where.entrySet()) {
            all.putLong(e.getKey().toString(), e.getValue());
        }

        nbt.put("borya", all);
        return nbt;
    }

    public static OwnLoading load(CompoundTag tag, Provider registries) {
        OwnLoading data = new OwnLoading();
        CompoundTag all = tag.getCompound("borya");

        for (String key : all.getAllKeys()) {
            try {
                data.where.put(UUID.fromString(key), all.getLong(key));
            } catch (IllegalArgumentException var7) {
            }
        }

        return data;
    }
}
