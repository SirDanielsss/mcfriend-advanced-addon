package net.donila.friend.okno;

import net.donila.friend.platform.Platform;
import net.minecraft.nbt.NbtCompound;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.entity.ModEntities;
import net.minecraft.entity.Entity;
import net.minecraft.screen.SimpleNamedScreenHandlerFactory;
import net.minecraft.server.network.ServerPlayerEntity;
import net.donila.friend.talk.PlayerLanguage;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.LiteralText;

/**
 * Порт 1.21.1 -> 1.16.5 (yarn). Регистрация кодеков окна + открытие меню Бори.
 * Стриминг живого мира (тик/послатьМир) из репозитория требует поле окно.мир и будет добавлен
 * отдельным проходом; сейчас окно получает состояние/фигуру/существ при открытии.
 */
public final class BoryaWindowServer {
    private BoryaWindowServer() {
    }

    public static void register() {
        Platform.get().network().c2s(BoryaWindowOpen.TYPE, BoryaWindowOpen.CODEC);
        Platform.get().network().s2c(BoryaWindowState.TYPE, BoryaWindowState.CODEC);
        Platform.get().network().s2c(SpeechHistoryPacket.TYPE, SpeechHistoryPacket.CODEC);
        Platform.get().network().s2c(BoryaWindowFigure.TYPE, BoryaWindowFigure.CODEC);
        Platform.get().network().s2c(BoryaWindowWorld.TYPE, BoryaWindowWorld.CODEC);
        Platform.get().network().s2c(BoryaWindowBeings.TYPE, BoryaWindowBeings.CODEC);
        Platform.get().network().onServer(BoryaWindowOpen.TYPE, (requestWord, context) -> context.server().execute(() -> opens2(context.player())));
    }

    public static BoryaEntity whose(ServerPlayerEntity player) {
        ServerWorld world3 = player.getServerWorld();
        BoryaEntity there = null;
        double best = Double.MAX_VALUE;
        for (Entity e : world3.getEntitiesByType(ModEntities.BORYA, b -> b.isAlive())) {
            BoryaEntity b = (BoryaEntity) e;
            double d = player.squaredDistanceTo(b);
            if (d < best) {
                best = d;
                there = b;
            }
        }
        return there;
    }

    static void opens2(ServerPlayerEntity player) {
        BoryaEntity borya = whose(player);
        if (borya == null) {
            player.sendMessage(new LiteralText(PlayerLanguage.tr(player, "Бори в этом мире нет")), true);
            return;
        }
        player.openHandledScreen(new SimpleNamedScreenHandlerFactory((id, your, who2) -> new BoryaWindow(id, your, borya), new LiteralText(PlayerLanguage.tr(player, "Боря"))));
        Platform.get().sendToPlayer(player, BoryaWindowState.from(borya));
        NbtCompound snapshot = new NbtCompound();
        snapshot.put("entries", borya.bubble().historySnapshot());
        Platform.get().sendToPlayer(player, new SpeechHistoryPacket(snapshot));
        Platform.get().sendToPlayer(player, BoryaWindowFigure.from(borya));
        Platform.get().sendToPlayer(player, BoryaWindowBeings.from(borya));
    }
}