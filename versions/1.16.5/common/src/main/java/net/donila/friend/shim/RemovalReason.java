package net.donila.friend.shim;

/**
 * 1.16.5: Entity.RemovalReason (1.17+) отсутствует. Перечисление причин удаления
 * сохранено, чтобы логика освобождения билетов/владения (OwnLoading) жила как в оригинале.
 */
public enum RemovalReason {
    KILLED,
    DISCARDED,
    UNLOADED_TO_CHUNK,
    UNLOADED_WITH_PLAYER,
    CHANGED_DIMENSION;

    public boolean shouldDestroy() {
        return this != UNLOADED_TO_CHUNK && this != UNLOADED_WITH_PLAYER;
    }
}