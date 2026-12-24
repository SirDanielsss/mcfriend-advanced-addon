package net.donila.friend.module;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.WeakHashMap;
import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.talk.Remark;
import net.donila.friend.task.IntegrationWorld;

public final class ZombieAwarenessModule implements FriendModule {
    private static final String ID = "zombieawareness";
    private static final String UPSTREAM = "com.corosus.zombieawareness.";
    private static ZombieAwarenessModule active;

    private final WeakHashMap<BoryaEntity, Encounter> encounters = new WeakHashMap<>();
    private Method spawnSense;
    private Constructor<?> position;
    private Object bloodType;
    private Class<?> scentEntity;
    private Method senseType;
    private Field legacySenseType;
    private int soundType;
    private Method enhanced;
    private Field bloodEnabled;
    private Field soundEnabled;
    private Field bloodStrength;

    static void register() {
        active = null;
        FriendModules.define(ID + ".noise", "true");
        FriendModules.define(ID + ".blood", "true");
        FriendModules.define(ID + ".warnings", "true");
        FriendModules.define(ID + ".diary", "true");
        FriendModules.register(ID, ID, ZombieAwarenessModule::new);
    }

    private static final class Encounter {
        long nextBleed;
        long nextWorkRemark;
        long nextBloodRemark;
        long shelterDeadline;
        boolean bleeding;
        boolean crowd;
        boolean warned;
        boolean recorded;
    }

    @Override public String id() { return ID; }

    @Override public void serverStarted() {
        active = null;
        encounters.clear();
        try {
            Class<?> util = Class.forName(UPSTREAM + "ZAUtil");
            Class<?> features = Class.forName(UPSTREAM + "config.ZAConfigFeatures");
            Class<?> settings = Class.forName(UPSTREAM + (IntegrationWorld.legacy()
                ? "config.ZAConfig" : "config.ZAConfigGeneral"));
            spawnSense = upstreamMethod(util, "spawnOrBuffSenseAtPos", 5);
            Class<?>[] params = spawnSense.getParameterTypes();
            position = params[1].getConstructor(double.class, double.class, double.class);
            bloodType = params[2].getField("SCENT_BLOOD").get(null);
            soundType = ((Enum<?>) params[2].getField("SOUND").get(null)).ordinal();
            scentEntity = spawnSense.getReturnType();
            if (IntegrationWorld.legacy()) {
                legacySenseType = scentEntity.getField("type");
            } else {
                senseType = scentEntity.getMethod("getSenseType");
            }
            enhanced = upstreamMethod(Class.forName(UPSTREAM + "ZombieAwareness"), "canProcessEntity", 1);
            bloodEnabled = features.getField("awareness_Scent");
            soundEnabled = features.getField("awareness_Sound");
            bloodStrength = settings.getField("scentStrength");
            active = this;
        } catch (ReflectiveOperationException | LinkageError error) {
            unavailable(error);
        }
    }

    private static Method upstreamMethod(Class<?> type, String name, int count) throws NoSuchMethodException {
        for (Method method : type.getMethods()) {
            if (method.getName().equals(name) && method.getParameterCount() == count) return method;
        }
        throw new NoSuchMethodException(name);
    }

    private static void unavailable(Throwable error) {
        active = null;
        McFriend.LOGGER.warn("Zombie Awareness integration disabled: {}", error.toString());
    }

    public static boolean alarmed(BoryaEntity borya) {
        if (active == null) return false;
        Encounter encounter = active.encounters.get(borya);
        return encounter != null && (encounter.crowd || encounter.bleeding);
    }

    public static boolean retreat(BoryaEntity borya, Object mob) {
        if (!alarmed(borya)) return false;
        try {
            return (Boolean) active.enhanced.invoke(null, mob);
        } catch (ReflectiveOperationException | LinkageError error) {
            unavailable(error);
            return false;
        }
    }

    @Override public void tick(BoryaEntity borya) {
        if (active != this || !IntegrationWorld.interval(borya, 10)) return;
        if (borya.perished() || borya.inFaint()) {
            encounters.remove(borya);
            return;
        }

        Encounter state = encounters.computeIfAbsent(borya, key -> new Encounter());
        long now = IntegrationWorld.time(borya);
        boolean warnings = FriendModules.option(ID + ".warnings", true);
        try {
            state.bleeding = FriendModules.option(ID + ".blood", true) && bloodEnabled.getBoolean(null)
                && borya.getHealth() < borya.getMaxHealth() * 0.6F;
            if (state.bleeding && now >= state.nextBleed) {
                Object pos = position.newInstance(borya.getX(), borya.getY(), borya.getZ());
                spawnSense.invoke(null, IntegrationWorld.level(borya), pos, bloodType, bloodStrength.getInt(null), false);
                state.nextBleed = now + 100;
            }
            boolean noise = FriendModules.option(ID + ".noise", true) && soundEnabled.getBoolean(null);
            boolean night = IntegrationWorld.night(borya);
            if (noise && night && warnings && now >= state.nextWorkRemark && IntegrationWorld.noisyWork(borya)
                    && say(borya, "za_night_work")) {
                state.nextWorkRemark = now + 1200;
            }
            boolean crowd = noise && IntegrationWorld.crowd(borya, mob -> (Boolean) enhanced.invoke(null, mob))
                && IntegrationWorld.soundNearby(borya, scentEntity, scent ->
                    (senseType != null ? (Integer) senseType.invoke(scent) : legacySenseType.getInt(scent)) == soundType);
            if (!crowd && now >= state.shelterDeadline) {
                state.warned = false;
                state.recorded = false;
            }
            state.crowd = crowd;
            if (crowd && warnings && !state.warned) state.warned = say(borya, "za_crowd");
            if (state.bleeding && warnings && now >= state.nextBloodRemark && say(borya, "za_blood")) {
                state.nextBloodRemark = now + 600;
            }
            if (crowd && night) state.shelterDeadline = now + 600;
            if (noise && now < state.shelterDeadline && !state.recorded && IntegrationWorld.sheltered(borya)
                    && FriendModules.option(ID + ".diary", true)) {
                borya.diary().write(now, "переждали толпу в укрытии", "ночью мобы собрались на шум", "", 1, "Zombie Awareness");
                state.recorded = true;
            }
        } catch (ReflectiveOperationException | LinkageError error) {
            unavailable(error);
        }
    }

    @FunctionalInterface
    public interface UpstreamPredicate {
        boolean test(Object entity) throws ReflectiveOperationException;
    }

    private static boolean say(BoryaEntity borya, String key) {
        return !borya.isSleeping() && !borya.bubble().say() && Remark.say2(borya, McFriend.id(key), null);
    }
}
