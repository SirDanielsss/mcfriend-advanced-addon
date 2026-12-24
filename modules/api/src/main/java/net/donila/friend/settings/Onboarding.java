package net.donila.friend.settings;

/** First-join wizard flag in mcfriend-client.properties. */
public final class Onboarding {
    public static final String KEY = "onboarding.done";

    private Onboarding() {
    }

    public static boolean done() {
        return "true".equalsIgnoreCase(SettingsFile.client().get(KEY, "false"));
    }

    public static void markDone() {
        SettingsFile.client().set(KEY, "true");
    }
}
