package net.donila.friend.module;

import java.util.Collections;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.talk.Remark;
import net.donila.friend.task.IntegrationWorld;

public final class WildlifeModule implements FriendModule {
    public static final String NATURALIST = "naturalist";
    public static final String ALEXS_MOBS = "alexsmobs";
    public static final String ICE_AND_FIRE = "iceandfire";

    private static final String NATURALIST_DANGERS = "alligator,bear,black_bear,boar,elephant,hippo,komodo_dragon,"
        + "lion,mammoth,rhino,snake,coral_snake,rattlesnake,tiger";
    private static final String ALEX_DANGERS = "grizzly_bear,crocodile,bone_serpent,komodo_dragon,tiger,orca,elephant,"
        + "centipede_head,froststalker,void_worm,void_worm_part,warped_mosco,dropbear";
    private static final Set<String> naturalistDangers = new HashSet<>();
    private static final Set<String> alexDangers = new HashSet<>();
    private static final Set<String> dragons = new HashSet<>();
    private static final Map<BoryaEntity, FireThreat> dragonFire = new WeakHashMap<>();

    private final String id;
    private final String title;

    private WildlifeModule(String id, String title) {
        this.id = id;
        this.title = title;
    }

    static void register() {
        settings(NATURALIST, NATURALIST_DANGERS, naturalistDangers);
        settings(ALEXS_MOBS, ALEX_DANGERS, alexDangers);
        settings(ICE_AND_FIRE, "fire_dragon,ice_dragon,lightning_dragon", dragons);
        FriendModules.register(NATURALIST, NATURALIST, () -> new WildlifeModule(NATURALIST, "Naturalist"));
        FriendModules.register(ALEXS_MOBS, ALEXS_MOBS, () -> new WildlifeModule(ALEXS_MOBS, "Alex's Mobs"));
        FriendModules.register(ICE_AND_FIRE, ICE_AND_FIRE, () -> new WildlifeModule(ICE_AND_FIRE, "Ice and Fire"));
    }

    private static void settings(String id, String defaults, Set<String> dangers) {
        FriendModules.define(id + ".avoidance", "true");
        FriendModules.define(id + ".remarks", "true");
        FriendModules.define(id + ".diary", "true");
        FriendModules.define(id + ".dangerousSpecies", defaults);
        dangers.clear();
        for (String value : FriendModules.value(id + ".dangerousSpecies").split(",")) {
            if (!value.trim().isEmpty()) dangers.add(value.trim());
        }
    }

    public static boolean enabled() {
        return FriendModules.enabled(NATURALIST) || FriendModules.enabled(ALEXS_MOBS) || FriendModules.enabled(ICE_AND_FIRE);
    }

    public static boolean dangerous(String namespace, String species) {
        if (NATURALIST.equals(namespace)) {
            return naturalistDangers.contains(species) && FriendModules.enabled(NATURALIST)
                && FriendModules.option(NATURALIST + ".avoidance", true);
        }
        if (ICE_AND_FIRE.equals(namespace)) {
            return dragons.contains(species) && FriendModules.enabled(ICE_AND_FIRE)
                && FriendModules.option(ICE_AND_FIRE + ".avoidance", true);
        }
        return ALEXS_MOBS.equals(namespace) && alexDangers.contains(species) && FriendModules.enabled(ALEXS_MOBS)
            && FriendModules.option(ALEXS_MOBS + ".avoidance", true);
    }

    @Override public String id() { return this.id; }

    @Override public void serverStarted() {
        if (ICE_AND_FIRE.equals(this.id)) dragonFire.clear();
    }

    public static void registerDragonFire(BiConsumer<Class<?>, Consumer<Object>> subscribe) {
        if (!FriendModules.enabled(ICE_AND_FIRE)) return;
        try {
            Class<?> type = Class.forName("com.github.alexthe666.iceandfire.api.event.DragonFireEvent");
            java.lang.reflect.Method dragon = type.getMethod("getDragon");
            java.lang.reflect.Method x = type.getMethod("getTargetX");
            java.lang.reflect.Method y = type.getMethod("getTargetY");
            java.lang.reflect.Method z = type.getMethod("getTargetZ");
            subscribe.accept(type, event -> {
                if (!FriendModules.option(ICE_AND_FIRE + ".avoidance", true)) return;
                try {
                    IntegrationWorld.dragonFire(dragon.invoke(event), ((Number) x.invoke(event)).doubleValue(),
                        ((Number) y.invoke(event)).doubleValue(), ((Number) z.invoke(event)).doubleValue());
                } catch (ReflectiveOperationException error) {
                    McFriend.LOGGER.debug("Could not read the Ice and Fire dragon breath event", error);
                }
            });
        } catch (ReflectiveOperationException | LinkageError error) {
            McFriend.LOGGER.warn("Could not register the Ice and Fire dragon breath event", error);
        }
    }

    public static void rememberFire(BoryaEntity who, Object dragon) {
        dragonFire.put(who, new FireThreat(dragon, IntegrationWorld.time(who) + 60));
    }

    public static Object fireThreat(BoryaEntity who) {
        FireThreat fire = dragonFire.get(who);
        if (fire == null) return null;
        if (IntegrationWorld.time(who) < fire.until) return fire.dragon;
        dragonFire.remove(who);
        return null;
    }

    @Override public void tick(BoryaEntity borya) {
        if (!IntegrationWorld.interval(borya, 40) || borya.perished() || borya.inFaint() || borya.isSleeping()) return;
        if (FriendModules.option(this.id + ".remarks", true) || FriendModules.option(this.id + ".diary", true)) {
            IntegrationWorld.observeWildlife(borya, this);
        }
    }

    public void observe(BoryaEntity borya, String species, String name, boolean tamed) {
        String key = this.id + ":" + species + (ICE_AND_FIRE.equals(this.id) && tamed ? ":tamed" : "");
        long now = IntegrationWorld.time(borya);
        if (FriendModules.option(this.id + ".diary", true) && borya.diary().rememberWildlife("diary:" + key)) {
            borya.diary().write(now, "видели вместе", "", name, 1, this.title);
        }
        if (borya.bubble().say() || !FriendModules.option(this.id + ".remarks", true)
                || borya.diary().remembersWildlife("remark:" + key)) return;
        Set<String> dangerousSpecies = ICE_AND_FIRE.equals(this.id) ? dragons
            : NATURALIST.equals(this.id) ? naturalistDangers : alexDangers;
        boolean danger = !tamed && dangerousSpecies.contains(species);
        if (!danger && (!borya.tasks().withoutDoes() || borya.runsAwayNow())) return;
        String line = danger ? "wildlife_danger" : "wildlife_spotted";
        if (Remark.say2(borya, McFriend.id(line), null, Collections.emptySet(), Collections.emptySet(),
                Collections.singletonMap("вещь", name))) {
            borya.diary().rememberWildlife("remark:" + key);
        }
    }

    private static final class FireThreat {
        final Object dragon;
        final long until;

        FireThreat(Object dragon, long until) {
            this.dragon = dragon;
            this.until = until;
        }
    }
}
