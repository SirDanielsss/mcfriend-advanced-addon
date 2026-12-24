package net.donila.friend.task;

import java.util.Set;
import net.donila.friend.platform.Platform;
import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.talk.Lines;


import net.minecraft.ChatFormatting;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.phys.Vec3;

public final class Departure extends SavedData {
    public static final boolean ON = true;
    static final int PARTICLE = 320;
    private static final String NAME = "mcfriend_borya_left";
    private static final Factory<Departure> FACTORY = new Factory<>(Departure::new, Departure::load, null);
    private boolean leave2;

    private Departure() {
    }

    private static Departure load(CompoundTag TAG, Provider registries) {
        Departure by = new Departure();
        by.leave2 = TAG.getBoolean("ушёл");
        return by;
    }

    public CompoundTag save(CompoundTag nbt, Provider registryLookup) {
        nbt.putBoolean("ушёл", this.leave2);
        return nbt;
    }

    private static Departure of(MinecraftServer server) {
        return (Departure)server.overworld().getDataStorage().computeIfAbsent(FACTORY, "mcfriend_borya_left");
    }

    public static boolean leave2(Level world3) {
        return world3 instanceof ServerLevel with && of(with.getServer()).leave2;
    }

    public static void forgetsForCheck(ServerLevel world3) {
        Departure by = of(world3.getServer());
        by.leave2 = false;
        by.setDirty();
    }

    public static void register() {
        Platform.get().events().entityLoad((entity, world3) -> {
            if (entity instanceof BoryaEntity && leave2(world3)) {
                McFriend.LOGGER.info("Боря: он ушёл из этого мира навсегда — не появляется");
                entity.discard();
            }
        });
    }

    static void warned2(BoryaEntity who, Player you) {
        McFriend.LOGGER.info("Боря: замуровал — ты снова заложил проход: предупреждаю");
        who.bubble().fallSilent();
        if (you != null) {
            who.grumbling2(Lines.WALLED_WARNED, Set.of(), you);
            you.sendSystemMessage(Component.translatable("mcfriend.walled.warn").withStyle(ChatFormatting.RED));
        } else {
            who.grumblingNotLook(Lines.WALLED_WARNED);
        }
    }

    static void sayGoodbye(BoryaEntity who, Player you) {
        who.bubble().fallSilent();
        if (you != null) {
            who.grumbling2(Lines.WALLED_LEAVE, Set.of(), you);
        } else {
            who.grumblingNotLook(Lines.WALLED_LEAVE);
        }
    }

    static void leave(BoryaEntity who, ServerLevel world3) {
        if (!who.isRemoved()) {
            Vec3 where = who.position();
            world3.sendParticles(ParticleTypes.PORTAL, where.x, where.y + who.getBbHeight() * 0.5, where.z, 320, 0.6, who.getBbHeight() * 0.5, 0.6, 0.8);
            world3.playSound(null, where.x, where.y, where.z, SoundEvents.ENDERMAN_TELEPORT, SoundSource.NEUTRAL, 1.0F, 1.0F);
            LightningBolt lightning = (LightningBolt)EntityType.LIGHTNING_BOLT.create(world3);
            if (lightning != null) {
                lightning.moveTo(where.x, where.y, where.z);
                world3.addFreshEntity(lightning);
            }

            for (ServerPlayer player : world3.getServer().getPlayerList().getPlayers()) {
                player.sendSystemMessage(Component.translatable("mcfriend.walled.left").withStyle(ChatFormatting.RED));
            }

            Departure by = of(world3.getServer());
            by.leave2 = true;
            by.setDirty();
            McFriend.LOGGER.info("Боря: ушёл из этого мира навсегда, у {} {} {}", new Object[]{Math.round(where.x), Math.round(where.y), Math.round(where.z)});
            who.discard();
        }
    }
}
