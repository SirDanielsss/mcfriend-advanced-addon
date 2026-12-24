package net.donila.friend.module.emotecraft;

import java.util.Map;
import java.util.UUID;
import java.util.WeakHashMap;
import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.home.HomeMemory;
import net.donila.friend.module.FriendModule;
import net.donila.friend.module.FriendModules;
import net.donila.friend.talk.Remark;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.server.network.ServerPlayerEntity;

public final class EmotecraftModule implements FriendModule {
    public static final String ID = "emotecraft";
    private static final String ANIMATIONS = ID + ".animations";
    private static final String REACTIONS = ID + ".reactions";
    private static final String DIARY = ID + ".diary";
    private static final double REACTION_RANGE = 10.0;
    private static final Map<UUID, BoryaGesture> KNOWN_GESTURES = Map.of(
        UUID.fromString("33b912f8-0aa0-45e6-a2d4-9b5677e6f35c"), BoryaGesture.WAVE,
        UUID.fromString("01a53a42-2fd2-418c-8e46-e4ee1ff9ee6a"), BoryaGesture.DANCE,
        UUID.fromString("f9f6669d-f1b3-4170-8bc5-475a9a600439"), BoryaGesture.DANCE
    );

    private final Map<BoryaEntity, Reaction> reactions = new WeakHashMap<>();

    public static void registerOptions() {
        FriendModules.define(ID, "true");
        FriendModules.define(ANIMATIONS, "true");
        FriendModules.define(REACTIONS, "true");
        FriendModules.define(DIARY, "true");
    }

    @Override public String id() { return ID; }
    @Override public void serverStarted() { this.reactions.clear(); }

    public void playerEmoted(ServerPlayerEntity player, UUID emote) {
        if (!player.isAlive() || player.isSpectator()) return;
        BoryaGesture gesture = KNOWN_GESTURES.get(emote);
        for (BoryaEntity borya : player.getServerWorld().getEntitiesByClass(BoryaEntity.class,
                player.getBoundingBox().expand(REACTION_RANGE),
                candidate -> candidate.squaredDistanceTo(player) <= REACTION_RANGE * REACTION_RANGE && canReact(candidate))) {
            long now = borya.getEntityWorld().getTime();
            Reaction reaction = this.reactions.computeIfAbsent(borya, ignored -> new Reaction());
            if (now < reaction.nextEmote) continue;
            reaction.nextEmote = now + 80;

            boolean played = gesture != null && play(borya, gesture);
            if (!played && FriendModules.option(REACTIONS, true) && !borya.bubble().say()) {
                Remark.say2(borya, McFriend.id("emotecraft_notice"), null);
            }
            if (played && gesture == BoryaGesture.DANCE && FriendModules.option(DIARY, true)) {
                borya.diary().write(now, "станцевали вместе", "Мы станцевали с " + player.getGameProfile().getName(), "", 1, "Emotecraft");
            }
        }
    }

    public static boolean play(BoryaEntity borya, BoryaGesture gesture) {
        if (borya.getEntityWorld().isClient || !FriendModules.enabled(ID)
                || !FriendModules.option(ANIMATIONS, true) || !canReact(borya)) return false;
        return borya.startGesture(gesture);
    }

    @Override
    public void tick(BoryaEntity borya) {
        if (!(borya.getEntityWorld() instanceof ServerWorld)
                || borya.age % 10 != 0 || !FriendModules.option(ANIMATIONS, true)) return;
        ServerWorld level = (ServerWorld) borya.getEntityWorld();
        HomeMemory.Home home = borya.home().home();
        Reaction reaction = this.reactions.computeIfAbsent(borya, ignored -> new Reaction());
        if (home == null || home.whose() == null) {
            reaction.home = null;
            return;
        }
        ServerPlayerEntity resident = level.getServer().getPlayerManager().getPlayer(home.whose());
        if (resident == null || resident.getEntityWorld() != borya.getEntityWorld() || !resident.isAlive() || resident.isSpectator()) {
            reaction.home = null;
            return;
        }
        boolean atHome = nearHome(resident.getX(), resident.getY(), resident.getZ(), home);
        if (reaction.home == home && !reaction.residentAtHome && atHome
                && nearHome(borya.getX(), borya.getY(), borya.getZ(), home)
                && resident.squaredDistanceTo(borya) <= REACTION_RANGE * REACTION_RANGE) {
            play(borya, BoryaGesture.WAVE);
        }
        reaction.home = home;
        reaction.residentAtHome = atHome;
    }

    private static boolean nearHome(double x, double y, double z, HomeMemory.Home home) {
        return Math.hypot(x - home.x(), z - home.z()) <= 8 && y >= home.lower() - 1 && y <= home.top() + 1;
    }

    private static boolean canReact(BoryaEntity borya) {
        return borya.isAlive() && !borya.perished() && !borya.isInvisible() && !borya.isSleeping()
            && !borya.inFaint() && !borya.isTouchingWater() && !borya.hasVehicle() && !borya.isUsingItem()
            && !borya.fightHimNow() && !borya.runsAwayNow();
    }

    private static final class Reaction {
        long nextEmote;
        HomeMemory.Home home;
        boolean residentAtHome;
    }
}
