/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.task;
import net.donila.friend.platform.Platform;
import net.minecraft.text.TranslatableText;

import java.util.Set;
import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.talk.Lines;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LightningEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.particle.ParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.PersistentState;
import net.minecraft.world.World;

public final class Departure
extends PersistentState {
    public Departure() { super(NAME); }
    public static final boolean ON = true;
    static final int PARTICLE = 320;
    private static final String NAME = "mcfriend_borya_left";
    private boolean leave2;

    public void fromTag(NbtCompound TAG) {
        this.leave2 = TAG.getBoolean("ушёл");
    }

    public NbtCompound writeNbt(NbtCompound nbt) {
        nbt.putBoolean("ушёл", this.leave2);
        return nbt;
    }

    private static Departure of(MinecraftServer server) {
        return (Departure)server.getOverworld().getPersistentStateManager().getOrCreate(Departure::new, NAME);
    }

    /*
     * Enabled force condition propagation
     * Lifted jumps to return sites
     */
    public static boolean leave2(World world3) {
        if (!(world3 instanceof ServerWorld)) return false;
        ServerWorld with = (ServerWorld)world3;
        if (!Departure.of((MinecraftServer)with.getServer()).leave2) return false;
        return true;
    }

    public static void forgetsForCheck(ServerWorld world3) {
        Departure by = Departure.of(world3.getServer());
        by.leave2 = false;
        by.markDirty();
    }

    public static void register() {
        Platform.get().events().entityLoad((entity, world3) -> {
            if (entity instanceof BoryaEntity && Departure.leave2((World)world3)) {
                McFriend.LOGGER.info("Боря: он ушёл из этого мира навсегда — не появляется");
                entity.remove();
            }
        });
    }

    static void warned2(BoryaEntity who, PlayerEntity you) {
        McFriend.LOGGER.info("Боря: замуровал — ты снова заложил проход: предупреждаю");
        who.bubble().fallSilent();
        if (you != null) {
            who.grumbling2(Lines.WALLED_WARNED, Set.of(), you);
            you.sendMessage((Text)new TranslatableText((String)"mcfriend.walled.warn").formatted(Formatting.RED), false);
        } else {
            who.grumblingNotLook(Lines.WALLED_WARNED);
        }
    }

    static void sayGoodbye(BoryaEntity who, PlayerEntity you) {
        who.bubble().fallSilent();
        if (you != null) {
            who.grumbling2(Lines.WALLED_LEAVE, Set.of(), you);
        } else {
            who.grumblingNotLook(Lines.WALLED_LEAVE);
        }
    }

    static void leave(BoryaEntity who, ServerWorld world3) {
        if (who.removed) {
            return;
        }
        Vec3d where = who.getPos();
        world3.spawnParticles((ParticleEffect)ParticleTypes.PORTAL, where.x, where.y + (double)who.getHeight() * 0.5, where.z, 320, 0.6, (double)who.getHeight() * 0.5, 0.6, 0.8);
        world3.playSound(null, where.x, where.y, where.z, SoundEvents.ENTITY_ENDERMAN_TELEPORT, SoundCategory.NEUTRAL, 1.0f, 1.0f);
        LightningEntity lightning = (LightningEntity)EntityType.LIGHTNING_BOLT.create((World)world3);
        if (lightning != null) {
            lightning.refreshPositionAfterTeleport(where.x, where.y, where.z);
            world3.spawnEntity((Entity)lightning);
        }
        for (ServerPlayerEntity player : world3.getServer().getPlayerManager().getPlayerList()) {
            player.sendMessage((Text)new TranslatableText((String)"mcfriend.walled.left").formatted(Formatting.RED), false);
        }
        Departure by = Departure.of(world3.getServer());
        by.leave2 = true;
        by.markDirty();
        McFriend.LOGGER.info("Боря: ушёл из этого мира навсегда, у {} {} {}", new Object[]{Math.round(where.x), Math.round(where.y), Math.round(where.z)});
        who.remove();
    }
}

