package net.donila.friend.task;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.WeakHashMap;
import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.module.FriendModule;
import net.donila.friend.module.FriendModules;
import net.donila.friend.module.ToughAsNailsAccess;
import net.minecraft.world.entity.player.Player;

public final class ToughAsNails implements FriendModule {
    private static final String ID = "toughasnails";
    private static final long REMINDER = 20 * 90L;
    private final ToughAsNailsAccess api = new ToughAsNailsAccess();
    private final Map<BoryaEntity, Map<UUID, Long>> recent = new WeakHashMap<>();

    public static void register() {
        FriendModules.register(ID, ID, ToughAsNails::new);
    }

    @Override public String id() { return ID; }

    @Override
    public void serverStarted() {
        recent.clear();
        api.bind(true);
    }

    @Override
    public void tick(BoryaEntity who) {
        if (who.tickCount % 40 != 0 || !who.isAlive() || who.perished() || who.isSleeping()
                || who.inFaint() || who.bubble().say() || who.enemy().alert()) return;

        Player player = HouseholdChests.playerNearby(who, 8.0);
        if (player == null || player.isCreative() || who.refusesHelp(player)) return;
        long now = who.level().getGameTime();
        Map<UUID, Long> reminders = recent.computeIfAbsent(who, ignored -> new HashMap<>());
        reminders.values().removeIf(until -> until <= now);
        if (reminders.containsKey(player.getUUID())) return;

        String line = api.temperature(player, who.level(), who.blockPosition());
        if ((line.isEmpty() || line.startsWith("tan_ambient_")) && api.thirsty(player)) line = "tan_player_thirst";
        if (!line.isEmpty() && who.answer2(McFriend.id(line), player)) reminders.put(player.getUUID(), now + REMINDER);
    }
}
