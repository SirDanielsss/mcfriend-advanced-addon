package net.donila.friend.module;

import java.util.UUID;
import net.donila.friend.entity.BoryaEntity;

/** A loader-neutral feature. Hooks run on the game thread. */
public interface FriendModule {
    String id();
    default void init() {}
    default void serverStarted() {}
    default void clientStarted() {}
    default void tick(BoryaEntity borya) {}
    default boolean canPickUp(BoryaEntity borya, UUID player) { return true; }
}
