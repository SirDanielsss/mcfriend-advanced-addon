package net.donila.friend.module;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;
import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.talk.Remark;
import net.donila.friend.task.IntegrationWorld;

/**
 * Optional Weather2 (Corosus, mod id "weather2") integration. Borya notices storms and tornadoes in his own
 * dimension, warns once per storm as it escalates, and asks the existing rain shelter logic to find cover when
 * a tornado is close. Upstream is reached only through reflection and only on the server; without the mod
 * this class is never registered.
 */
public final class Weather2Module implements FriendModule {
    private static final String ID = "weather2";
    private static final String UPSTREAM = "weather2.";
    private static final int STORM = 1;
    private static final int TORNADO = 2;
    private static final int DANGER = 3;
    private static final String[] REMARKS = {"", "weather2_storm", "weather2_tornado", "weather2_shelter"};
    private static final int RESCAN_TICKS = 20;
    private static final long SHELTER_HOLD = 60L;
    private static final long REMARK_PAUSE = 200L;
    private static Weather2Module active;

    private final WeakHashMap<BoryaEntity, Watch> watches = new WeakHashMap<>();
    private Method[] managers;
    private Method stormList;
    private Class<?> stormClass;
    private Field stormId;
    private Field dead;
    private Field position;
    private Field stage;
    private Method tornado;
    private Method cyclone;
    private int thunder;

    static void register() {
        active = null;
        FriendModules.define(ID + ".warnings", "true");
        FriendModules.define(ID + ".shelter", "true");
        FriendModules.define(ID + ".diary", "true");
        FriendModules.define(ID + ".stormRadius", "48");
        FriendModules.define(ID + ".tornadoRadius", "160");
        FriendModules.define(ID + ".shelterRadius", "80");
        FriendModules.register(ID, ID, Weather2Module::new);
    }

    private static final class Watch {
        final Map<Long, Integer> warned = new HashMap<>();
        long nextRemark;
        long shelterUntil;
    }

    @Override public String id() { return ID; }

    @Override public void serverStarted() {
        active = null;
        watches.clear();
        try {
            Class<?> ticks = Class.forName(UPSTREAM + "ServerTickHandler");
            Class<?> manager = Class.forName(UPSTREAM + "weathersystem.WeatherManager");
            stormClass = Class.forName(UPSTREAM + "weathersystem.storm.StormObject");
            Class<?> object = Class.forName(UPSTREAM + "weathersystem.storm.WeatherObject");
            managers = methods(ticks, "getWeatherManagerFor");
            stormList = manager.getMethod("getStormObjects");
            stormId = object.getField("ID");
            dead = object.getField("isDead");
            position = object.getField("pos");
            stage = stormClass.getField("levelCurIntensityStage");
            tornado = stormClass.getMethod("isTornadoFormingOrGreater");
            cyclone = stormClass.getMethod("isCycloneFormingOrGreater");
            thunder = stormClass.getField("STATE_THUNDER").getInt(null);
            active = this;
        } catch (ReflectiveOperationException | LinkageError error) {
            unavailable(error);
        }
    }

    private static Method[] methods(Class<?> type, String name) throws NoSuchMethodException {
        ArrayList<Method> found = new ArrayList<>();
        for (Method method : type.getMethods()) {
            if (method.getName().equals(name) && method.getParameterCount() == 1) found.add(method);
        }
        if (found.isEmpty()) throw new NoSuchMethodException(name);
        return found.toArray(new Method[0]);
    }

    private static void unavailable(Throwable error) {
        active = null;
        McFriend.LOGGER.warn("Weather2 integration disabled: {}", error.toString());
    }

    /** True while a tornado is close enough that Borya should be taking cover. */
    public static boolean sheltering(BoryaEntity borya) {
        Weather2Module module = active;
        if (module == null) return false;
        Watch watch = module.watches.get(borya);
        return watch != null && IntegrationWorld.time(borya) < watch.shelterUntil;
    }

    @Override public void tick(BoryaEntity borya) {
        if (active != this || !IntegrationWorld.interval(borya, RESCAN_TICKS)) return;
        if (borya.perished() || borya.inFaint()) {
            watches.remove(borya);
            return;
        }
        try {
            scan(borya, watches.computeIfAbsent(borya, key -> new Watch()), IntegrationWorld.time(borya));
        } catch (ReflectiveOperationException | LinkageError | RuntimeException error) {
            unavailable(error);
        }
    }

    private Object manager(Object level) throws ReflectiveOperationException {
        for (Method method : managers) {
            if (method.getParameterTypes()[0].isInstance(level)) return method.invoke(null, level);
        }
        return null;
    }

    private void scan(BoryaEntity borya, Watch watch, long now) throws ReflectiveOperationException {
        Object weather = manager(IntegrationWorld.level(borya));
        if (weather == null) {
            watch.warned.clear();
            return;
        }
        int stormRadius = FriendModules.integer(ID + ".stormRadius", 8, 512);
        int tornadoRadius = FriendModules.integer(ID + ".tornadoRadius", 16, 1024);
        int shelterRadius = Math.min(tornadoRadius, FriendModules.integer(ID + ".shelterRadius", 8, 512));
        Set<Long> present = new HashSet<>();
        long worstId = 0L;
        int worst = 0;
        for (Object entry : new ArrayList<Object>((List<?>) stormList.invoke(weather))) {
            if (!stormClass.isInstance(entry) || dead.getBoolean(entry)) continue;
            long id = stormId.getLong(entry);
            present.add(id);
            double distance = IntegrationWorld.flatDistance(borya, position.get(entry));
            if (Double.isNaN(distance)) continue;
            int level = 0;
            if ((Boolean) tornado.invoke(entry) || (Boolean) cyclone.invoke(entry)) {
                level = distance <= shelterRadius ? DANGER : distance <= tornadoRadius ? TORNADO : 0;
            } else if (stage.getInt(entry) >= thunder && distance <= stormRadius) {
                level = STORM;
            }
            if (level > worst || level == worst && level > 0 && warnedLevel(watch, id) < warnedLevel(watch, worstId)) {
                worst = level;
                worstId = id;
            }
        }
        watch.warned.keySet().retainAll(present);

        if (worst == DANGER && FriendModules.option(ID + ".shelter", true)) watch.shelterUntil = now + SHELTER_HOLD;
        if (worst == 0 || worst <= warnedLevel(watch, worstId)) return;
        boolean quiet = !FriendModules.option(ID + ".warnings", true);
        if (!quiet && (now < watch.nextRemark || !say(borya, REMARKS[worst]))) return;
        watch.warned.put(worstId, worst);
        if (!quiet) watch.nextRemark = now + REMARK_PAUSE;
        if (worst == DANGER && FriendModules.option(ID + ".diary", true)) {
            borya.diary().write(now, "укрылся от торнадо", "воронка подошла ближе " + shelterRadius + " блоков", "", 1, "Weather2");
        }
    }

    private static int warnedLevel(Watch watch, long id) {
        return watch.warned.getOrDefault(id, 0);
    }

    private static boolean say(BoryaEntity borya, String key) {
        return !borya.isSleeping() && !borya.bubble().say() && Remark.say2(borya, McFriend.id(key), null);
    }
}
