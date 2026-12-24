/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.entity;
import net.donila.friend.shim.RemovalReason;
import net.donila.friend.platform.Platform;

import java.util.Comparator;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.mind.Settings;
import net.minecraft.entity.Entity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.world.ChunkTicketType;
import net.minecraft.server.world.ServerChunkManager;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.PersistentState;

public final class OwnLoading
extends PersistentState {
    public OwnLoading() { super(NAME); }
    private static final String NAME = "mcfriend_own_loading";
    public static final ChunkTicketType<ChunkPos> TICKET = ChunkTicketType.create((String)"mcfriend_borya", Comparator.comparingLong(ChunkPos::toLong));
    private static final int WAKE = 1200;
    public static final ChunkTicketType<ChunkPos> ALARM = ChunkTicketType.create((String)"mcfriend_borya_wake", Comparator.comparingLong(ChunkPos::toLong), (int)1200);
    private final Map<UUID, Long> where = new HashMap<UUID, Long>();

    public static OwnLoading of(ServerWorld level) {
        return (OwnLoading)level.getPersistentStateManager().getOrCreate(OwnLoading::new, NAME);
    }

    boolean hasSavedCompanion() {
        return !this.where.isEmpty();
    }

    public static void register() {
        Platform.get().events().serverStarted(OwnLoading::wokeHim);
    }

    private static void wokeHim(MinecraftServer server) {
        int radius = Settings.get().ownLoading();
        for (ServerWorld level : server.getWorlds()) {
            for (Map.Entry<UUID, Long> e : OwnLoading.of((ServerWorld)level).where.entrySet()) {
                ChunkPos piece3 = new ChunkPos(e.getValue().longValue());
                level.getChunkManager().addTicket(ALARM, piece3, radius, piece3);
                McFriend.LOGGER.info("Своя прогрузка: бужу место Бори {} в {}, кусок {}", new Object[]{e.getKey(), level.getRegistryKey().getValue(), piece3});
            }
        }
    }

    static void hold(BoryaEntity borya) {
        ServerWorld level = (ServerWorld)borya.getEntityWorld();
        ChunkPos here = new ChunkPos(borya.getBlockPos());
        int radius = Settings.get().ownLoading();
        if (here.equals(borya.ticketWhere) && radius == borya.ticketRadius) {
            return;
        }
        ServerChunkManager piece2 = level.getChunkManager();
        piece2.addTicket(TICKET, here, radius, here);
        if (borya.ticketWhere != null) {
            piece2.removeTicket(TICKET, borya.ticketWhere, borya.ticketRadius, borya.ticketWhere);
        }
        borya.ticketWhere = here;
        borya.ticketRadius = radius;
        OwnLoading data = OwnLoading.of(level);
        data.where.put(borya.getUuid(), here.toLong());
        data.markDirty();
    }

    static void release2(BoryaEntity borya, RemovalReason whySo) {
        ServerWorld level = (ServerWorld)borya.getEntityWorld();
        if (borya.ticketWhere != null) {
            level.getChunkManager().removeTicket(TICKET, borya.ticketWhere, borya.ticketRadius, borya.ticketWhere);
            borya.ticketWhere = null;
        }
        if (whySo == RemovalReason.UNLOADED_TO_CHUNK || whySo == RemovalReason.UNLOADED_WITH_PLAYER) {
            return;
        }
        OwnLoading data = OwnLoading.of(level);
        if (data.where.remove(borya.getUuid()) != null) {
            data.markDirty();
        }
    }

    public NbtCompound writeNbt(NbtCompound nbt) {
        NbtCompound all = new NbtCompound();
        for (Map.Entry<UUID, Long> e : this.where.entrySet()) {
            all.putLong(e.getKey().toString(), e.getValue().longValue());
        }
        nbt.put("borya", (NbtElement)all);
        return nbt;
    }

    public void fromTag(NbtCompound tag) {
                NbtCompound all = tag.getCompound("borya");
        for (String key : all.getKeys()) {
            try {
                this.where.put(UUID.fromString(key), all.getLong(key));
            }
            catch (IllegalArgumentException illegalArgumentException) {}
        }
        }
}

