package net.donila.friend.platform;

import net.minecraft.server.MinecraftServer;

/** Последний запущенный сервер (в одиночной игре — встроенный), нужен модулям без прямого доступа к событиям. */
public final class CurrentServer {
    private static volatile MinecraftServer current;

    private CurrentServer() {
    }

    public static MinecraftServer get() {
        return current;
    }

    public static void set(MinecraftServer server) {
        current = server;
    }
}
