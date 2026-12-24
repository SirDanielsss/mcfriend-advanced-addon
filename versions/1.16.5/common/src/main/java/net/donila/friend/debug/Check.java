package net.donila.friend.debug;

import net.minecraft.server.MinecraftServer;

/**
 * ВРЕМЕННАЯ заглушка подсистемы тестовых сценариев, чтобы клиент компилировался и запускался.
 * Полная подсистема «Проверка» (26 файлов сценариев из репозитория) портируется отдельным проходом
 * и заменит этот файл. Сейчас клавиша проверки ничего не ставит.
 */
public final class Check {

    private Check() {
    }

    public static boolean trash(MinecraftServer server) {
        return false;
    }

    public static void key(MinecraftServer server, boolean far2) {
        // заглушка: сценарии будут после полного порта подсистемы Проверка
    }
}