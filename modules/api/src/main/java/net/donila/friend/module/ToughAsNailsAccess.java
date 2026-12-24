package net.donila.friend.module;

import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import net.donila.friend.McFriend;

/** Optional API bindings. Resolve runtime parameter types without depending on loader mappings. */
public final class ToughAsNailsAccess {
    private Mechanics thirst;
    private Mechanics temperature;
    private Method thirstLevel;
    private Method ambientTemperature;

    public void bind(boolean temperatureSupported) {
        thirst = null;
        thirstLevel = null;
        temperature = null;
        ambientTemperature = null;
        try {
            thirst = new Mechanics("thirst.ThirstHelper", "isThirstEnabled", "getThirst");
            thirstLevel = thirst.playerValue.getReturnType().getMethod("getThirst");
            McFriend.LOGGER.info("Tough As Nails thirst API ready");
        } catch (ReflectiveOperationException | LinkageError failure) {
            thirst = null;
            McFriend.LOGGER.warn("Tough As Nails thirst API unavailable", failure);
        }
        if (!temperatureSupported) return;
        try {
            temperature = new Mechanics("temperature.TemperatureHelper", "isTemperatureEnabled", "getTemperatureForPlayer");
            ambientTemperature = method(temperature.playerValue.getDeclaringClass(), "getTemperatureAtPos", 2);
            McFriend.LOGGER.info("Tough As Nails temperature API ready");
        } catch (ReflectiveOperationException | LinkageError failure) {
            temperature = null;
            McFriend.LOGGER.warn("Tough As Nails temperature API unavailable", failure);
        }
    }

    public boolean thirsty(Object player) {
        if (thirst == null) return false;
        try {
            if (!thirst.enabled()) return false;
            Object data = thirst.playerValue.invoke(null, player);
            return data != null && ((Number) thirstLevel.invoke(data)).intValue() <= 6;
        } catch (ReflectiveOperationException | RuntimeException | LinkageError failure) {
            thirst = null;
            McFriend.LOGGER.warn("Tough As Nails thirst API unavailable", failure);
            return false;
        }
    }

    public String temperature(Object player, Object world, Object position) {
        if (temperature == null) return "";
        try {
            if (!temperature.enabled()) return "";
            String playerLevel = extreme(temperature.playerValue.invoke(null, player));
            if (!playerLevel.isEmpty()) return "tan_player_" + playerLevel;
            String ambient = extreme(ambientTemperature.invoke(null, world, position));
            return ambient.isEmpty() ? "" : "tan_ambient_" + ambient;
        } catch (ReflectiveOperationException | RuntimeException | LinkageError failure) {
            temperature = null;
            McFriend.LOGGER.warn("Tough As Nails temperature API unavailable", failure);
            return "";
        }
    }

    private static String extreme(Object value) {
        if (!(value instanceof Enum<?>)) return "";
        String name = ((Enum<?>) value).name();
        if ("HOT".equals(name)) return "hot";
        return "ICY".equals(name) ? "cold" : "";
    }

    private static Method method(Class<?> owner, String name, int parameters) throws NoSuchMethodException {
        for (Method method : owner.getMethods()) {
            if (method.getName().equals(name) && method.getParameterCount() == parameters
                    && Modifier.isStatic(method.getModifiers())) return method;
        }
        throw new NoSuchMethodException(owner.getName() + "." + name);
    }

    private static final class Mechanics {
        final Method toggle;
        final Method playerValue;

        Mechanics(String helper, String toggle, String playerValue) throws ReflectiveOperationException {
            Class<?> type = Class.forName("toughasnails.api." + helper);
            this.toggle = type.getMethod(toggle);
            this.playerValue = method(type, playerValue, 1);
        }

        boolean enabled() throws ReflectiveOperationException {
            return Boolean.TRUE.equals(toggle.invoke(null));
        }
    }
}
