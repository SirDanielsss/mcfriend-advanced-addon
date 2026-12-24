package net.donila.friend.client;

import java.util.Objects;
import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.entity.ModEntities;
import net.donila.friend.module.FriendModules;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.levelgen.Heightmap;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.loader.api.FabricLoader;

public final class EmotecraftServerAcceptance implements ModInitializer {
    private BoryaEntity near;
    private BoryaEntity far;
    private boolean noticedUnknown;

    @Override
    public void onInitialize() {
        ServerLifecycleEvents.SERVER_STARTED.register(server -> {
            String scenario = System.getenv("EMOTE_CASE");
            if (FabricLoader.getInstance().isModLoaded("emotecraft") != !"absent".equals(scenario)
                    || FriendModules.enabled("emotecraft") != "enabled".equals(scenario)) {
                throw new IllegalStateException("Unexpected Emotecraft installation or integration state");
            }
        });
        ServerPlayConnectionEvents.JOIN.register((listener, sender, server) -> {
            var player = listener.player;
            ServerLevel level = player.serverLevel();
            int y = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, 0, 0);
            player.teleportTo(level, 0.5, y, 0.5, 0.0F, 0.0F);
            this.near = spawn(level, 3.5, "EmoteNear");
            // Track the distant entity behind the camera so its shared renderer cannot overwrite the near pose.
            this.far = spawn(level, -19.5, "EmoteFar");
        });
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            if (this.near != null && !this.noticedUnknown && this.near.bubble().sounded2().stream()
                    .anyMatch(phrase -> "emotecraft_notice".equals(phrase.place3()))) {
                this.noticedUnknown = true;
            }
        });
        CommandRegistrationCallback.EVENT.register((dispatcher, access, environment) ->
            dispatcher.register(Commands.literal("emotecraft_acceptance_finish").executes(context -> {
                boolean active = FriendModules.enabled("emotecraft");
                if (danceEntries(this.near) != (active ? 1 : 0) || danceEntries(this.far) != 0
                        || this.noticedUnknown != active) {
                    McFriend.LOGGER.error("CI_EMOTECRAFT_FAILED near={}, far={}, fallback={}",
                        danceEntries(this.near), danceEntries(this.far), this.noticedUnknown);
                    return 0;
                }
                McFriend.LOGGER.info("CI_EMOTECRAFT_SERVER_OK");
                return 1;
            }))
        );
    }

    private static BoryaEntity spawn(ServerLevel level, double z, String name) {
        BoryaEntity borya = Objects.requireNonNull(ModEntities.BORYA.create(level));
        int y = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, 0, (int) z);
        borya.moveTo(0.5, y, z, 180.0F, 0.0F);
        borya.setNoAi(true);
        borya.setNoGravity(true);
        borya.setCustomName(Component.literal(name));
        borya.setPersistenceRequired();
        level.addFreshEntity(borya);
        return borya;
    }

    private static int danceEntries(BoryaEntity borya) {
        return borya.diary().all(borya.level().getGameTime()).stream()
            .filter(entry -> entry.chapter().equals("Emotecraft")).mapToInt(entry -> entry.count()).sum();
    }
}
