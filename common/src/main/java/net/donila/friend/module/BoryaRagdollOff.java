package net.donila.friend.module;

import java.lang.reflect.Method;
import net.donila.friend.McFriend;
import net.donila.friend.platform.Platform;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;

/**
 * Disables Sable Ragdolls (sable_player_ragdoll / ragdoll_reactions) for Borya. The ragdoll mod
 * whitelists all mobs and keeps its blacklist in per-level saved data; we add Borya there on server
 * start so he is never turned into a physics ragdoll. Reflection keeps this optional.
 */
public final class BoryaRagdollOff {
    private static final ResourceLocation BORYA = ResourceLocation.fromNamespaceAndPath("mcfriend", "borya");

    private BoryaRagdollOff() {}

    public static void register() {
        Platform.get().events().serverStarted(BoryaRagdollOff::block);
    }

    private static void block(MinecraftServer server) {
        if (!Platform.get().isModLoaded("sable_player_ragdoll")) return;
        try {
            Class<?> dataType = Class.forName("dev.leo.sableplayerragdoll.mob.MobRagdollBlacklistSavedData");
            Method get = dataType.getMethod("get", ServerLevel.class);
            Method isBlacklisted = dataType.getMethod("isBlacklisted", ResourceLocation.class);
            Method addEntity = dataType.getMethod("addEntity", ResourceLocation.class);
            boolean changed = false;
            for (ServerLevel level : server.getAllLevels()) {
                Object data = get.invoke(null, level);
                if (data != null && !Boolean.TRUE.equals(isBlacklisted.invoke(data, BORYA))) {
                    if (Boolean.TRUE.equals(addEntity.invoke(data, BORYA))) changed = true;
                }
            }
            if (changed) McFriend.LOGGER.info("Боря: рэгдолл для него отключён в {}/{}", BORYA.getNamespace(), BORYA.getPath());
        } catch (ReflectiveOperationException | LinkageError error) {
            McFriend.LOGGER.warn("Не удалось отключить рэгдолл для Бори: {}", error.toString());
        }
    }
}
