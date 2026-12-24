package net.donila.friend.okno;

import java.util.Comparator;
import java.util.HashSet;
import java.util.Set;
import net.donila.friend.platform.Platform;
import net.minecraft.nbt.CompoundTag;
import net.donila.friend.platform.Network;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.entity.ModEntities;
import net.donila.friend.entity.BoryaSack;
import net.donila.friend.talk.PlayerLanguage;
import net.donila.friend.task.Task;
import net.donila.friend.task.BringBack;
import net.donila.friend.task.OtherWorld;
import net.donila.friend.task.Received;



import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.item.Items;

public final class BoryaWindowServer {
    static final int OFTEN = 10;
    static final int WORLD = 5;

    private BoryaWindowServer() {
    }

    public static void register() {
        BoryaWindow.TYPE.getClass();
        Platform.get().network().c2s(new Network.Type<>(BoryaWindowOpen.class, BoryaWindowOpen.ID, BoryaWindowOpen::read));
        Platform.get().network().s2c(new Network.Type<>(BoryaWindowState.class, BoryaWindowState.ID, BoryaWindowState::readIt));
        Platform.get().network().s2c(new Network.Type<>(SpeechHistoryPacket.class, SpeechHistoryPacket.ID, SpeechHistoryPacket::readPacket));
        Platform.get().network().s2c(new Network.Type<>(BoryaWindowFigure.class, BoryaWindowFigure.ID, BoryaWindowFigure::readIt));
        Platform.get().network().s2c(new Network.Type<>(BoryaWindowWorld.class, BoryaWindowWorld.ID, BoryaWindowWorld::readIt));
        Platform.get().network().s2c(new Network.Type<>(BoryaWindowBeings.class, BoryaWindowBeings.ID, BoryaWindowBeings::readIt));
        Platform.get().network().onServer(BoryaWindowOpen.class, (requestWord, context) -> context.server().execute(() -> opens2(context.player())));
        Platform.get().events().serverTickEnd(BoryaWindowServer::tick);
    }

    public static BoryaEntity whose(ServerPlayer player) {
        BoryaEntity there = player.serverLevel()
            .getEntities(ModEntities.BORYA, b -> b.isAlive())
            .stream()
            .min(Comparator.comparingDouble(player::distanceToSqr))
            .orElse(null);
        if (there == null && !OtherWorld.top(player.serverLevel())) {
            for (ServerLevel world3 : player.server.getAllLevels()) {
                if (there == null && OtherWorld.top(world3)) {
                    there = (BoryaEntity)world3.getEntities(ModEntities.BORYA, b -> b.isAlive()).stream().findFirst().orElse(null);
                }
            }
        }

        return there;
    }

    static void opens2(ServerPlayer player) {
        BoryaEntity borya = whose(player);
        if (borya == null) {
            player.displayClientMessage(Component.literal(PlayerLanguage.tr(player, "Бори в этом мире нет")), true);
        } else {
            player.openMenu(new SimpleMenuProvider((id, your, who2) -> new BoryaWindow(id, your, borya), Component.literal(PlayerLanguage.tr(player, "Боря"))));
            Platform.get().sendToPlayer(player, BoryaWindowState.from(borya));
            CompoundTag snapshot = new CompoundTag();
            snapshot.put("entries", borya.bubble().historySnapshot());
            Platform.get().sendToPlayer(player, new SpeechHistoryPacket(snapshot));
            Platform.get().sendToPlayer(player, BoryaWindowFigure.from(borya));
            Platform.get().sendToPlayer(player, BoryaWindowBeings.from(borya));
            if (player.containerMenu instanceof BoryaWindow window) {
                sentOffWorld(player, window);
            }
        }
    }

    static void sentOffWorld(ServerPlayer player, BoryaWindow window) {
        BoryaWindowWorld world3 = window.whose() == null ? null : WorldAroundBorya.what(window.world3, window.whose());
        if (world3 != null) {
            Platform.get().sendToPlayer(player, world3);
        }
    }

    static Set<Integer> inHand(BoryaEntity borya) {
        Set<Integer> occupiedTiles = new HashSet<>();
        int rightSide = BoryaSack.own2(borya.getMainHandItem());
        if (rightSide >= 0 && rightSide != 35) {
            occupiedTiles.add(rightSide);
        }

        Task task2 = borya.tasks().current();
        if (borya.getOffhandItem().is(Items.SHIELD) && !(task2 instanceof Received) && !(task2 instanceof BringBack)) {
            occupiedTiles.add(34);
        }

        return occupiedTiles;
    }

    static void tick(MinecraftServer server) {
        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            if (player.containerMenu instanceof BoryaWindow window && window.whose() != null) {
                Platform.get().sendToPlayer(player, BoryaWindowFigure.from(window.whose()));
                Platform.get().sendToPlayer(player, BoryaWindowBeings.from(window.whose()));
            }
        }

        if (server.getTickCount() % 5 == 0) {
            for (ServerPlayer player : server.getPlayerList().getPlayers()) {
                if (player.containerMenu instanceof BoryaWindow window) {
                    sentOffWorld(player, window);
                }
            }
        }

        if (server.getTickCount() % 10 == 0) {
            for (ServerLevel world3 : server.getAllLevels()) {
                for (BoryaEntity borya : world3.getEntities(ModEntities.BORYA, b -> b.isAlive())) {
                    if (borya.bag() instanceof BoryaSack sack) {
                        sack.atTake(inHand(borya));
                    }
                }
            }

            for (ServerPlayer player : server.getPlayerList().getPlayers()) {
                if (player.containerMenu instanceof BoryaWindow window && window.whose() != null) {
                    Platform.get().sendToPlayer(player, BoryaWindowState.from(window.whose()));
                }
            }
        }
    }
}
