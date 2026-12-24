package net.donila.friend.neoforge;

import java.util.LinkedHashMap;
import java.util.Map;
import net.donila.friend.platform.Network;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.neoforged.neoforge.network.handling.IPayloadHandler;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

/**
 * NeoForge-реализация сетевых сервисов, которыми пользуется общий код.
 *
 * <p>NeoForge хочет тип полезной нагрузки, её кодек и её обработчик в одном вызове регистрации,
 * а общий код объявляет типы и обработчики по отдельности. Обе половины собираются здесь и
 * соединяются на {@link RegisterPayloadHandlersEvent}, которое приходит уже после конструктора
 * мода, — поэтому слушатель ставится сразу, а читает накопители в момент события.
 */
public final class NeoNetwork implements Network {

    private static final String PROTOCOL_VERSION = "1";

    private final Map<CustomPacketPayload.Type<?>, StreamCodec<? super RegistryFriendlyByteBuf, ?>> clientbound = new LinkedHashMap<>();
    private final Map<CustomPacketPayload.Type<?>, StreamCodec<? super RegistryFriendlyByteBuf, ?>> serverbound = new LinkedHashMap<>();

    private final Map<CustomPacketPayload.Type<?>, Handler<?>> clientHandlers = new LinkedHashMap<>();
    private final Map<CustomPacketPayload.Type<?>, Handler<?>> serverHandlers = new LinkedHashMap<>();

    /** Объявления закрыты: до события дело ещё не дошло, но новые типы уже не принимаются. */
    private boolean closed;

    NeoNetwork(IEventBus modBus) {
        // .optional() — аналог необязательного канала Forge: клиент без мода может подключиться,
        // а пакеты ему просто не отправляются (см. canSend).
        modBus.addListener((RegisterPayloadHandlersEvent event) ->
                declare(event.registrar(PROTOCOL_VERSION).optional()));
    }

    @Override
    public <T extends CustomPacketPayload> void s2c(CustomPacketPayload.Type<T> type, StreamCodec<? super RegistryFriendlyByteBuf, T> codec) {
        checkOpen();
        clientbound.put(type, codec);
    }

    @Override
    public <T extends CustomPacketPayload> void c2s(CustomPacketPayload.Type<T> type, StreamCodec<? super RegistryFriendlyByteBuf, T> codec) {
        checkOpen();
        serverbound.put(type, codec);
    }

    @Override
    public <T extends CustomPacketPayload> void onServer(CustomPacketPayload.Type<T> type, Handler<T> handler) {
        checkOpen();
        serverHandlers.put(type, handler);
    }

    @Override
    public <T extends CustomPacketPayload> void onClient(CustomPacketPayload.Type<T> type, Handler<T> handler) {
        checkOpen();
        clientHandlers.put(type, handler);
    }

    /**
     * Закрывает объявление каналов.
     *
     * <p>У Forge здесь строился канал, и всё объявленное позже молча пропадало. NeoForge
     * регистрирует каналы сам и позже, поэтому закрытие — это запрет объявлений после барьера:
     * вместо тихой потери получается внятная ошибка.
     */
    void finish() {
        this.closed = true;
    }

    private void checkOpen() {
        if (closed) {
            throw new IllegalStateException("payload declared after the network was finished");
        }
    }

    @SuppressWarnings("unchecked")
    private void declare(PayloadRegistrar registrar) {
        clientbound.forEach((type, codec) -> registrar.playToClient(
                (CustomPacketPayload.Type<CustomPacketPayload>) type,
                (StreamCodec<? super RegistryFriendlyByteBuf, CustomPacketPayload>) codec,
                handlerFor(type, clientHandlers)));

        serverbound.forEach((type, codec) -> registrar.playToServer(
                (CustomPacketPayload.Type<CustomPacketPayload>) type,
                (StreamCodec<? super RegistryFriendlyByteBuf, CustomPacketPayload>) codec,
                handlerFor(type, serverHandlers)));
    }

    @SuppressWarnings("unchecked")
    private static IPayloadHandler<CustomPacketPayload> handlerFor(
            CustomPacketPayload.Type<?> type, Map<CustomPacketPayload.Type<?>, Handler<?>> handlers) {
        Handler<CustomPacketPayload> handler = (Handler<CustomPacketPayload>) handlers.get(type);
        return (payload, context) -> {
            if (handler != null) {
                handler.handle(payload, new NeoContext(context));
            }
        };
    }

    void sendToPlayer(ServerPlayer player, CustomPacketPayload payload) {
        PacketDistributor.sendToPlayer(player, payload);
    }

    boolean canSend(ServerPlayer player, CustomPacketPayload.Type<?> type) {
        // У NeoForge нет channel.isRemotePresent: наличие канала у собеседника спрашивается прямо
        // у слушателя соединения и означает ровно то же — удалённая сторона знает этот тип.
        return player.connection != null && player.connection.hasChannel(type);
    }

    void sendToServer(CustomPacketPayload payload) {
        PacketDistributor.sendToServer(payload);
    }

    boolean canSendToServer(CustomPacketPayload.Type<?> type) {
        if (!FMLEnvironment.dist.isClient()) {
            return false;
        }
        ClientPacketListener listener = Minecraft.getInstance().getConnection();
        return listener != null && listener.hasChannel(type);
    }

    /** Контекст полезной нагрузки в нейтральной к загрузчику форме, которую ждёт общий код. */
    private record NeoContext(IPayloadContext context) implements Network.Context {

        @Override
        public MinecraftServer server() {
            return context.player() instanceof ServerPlayer player ? player.server : null;
        }

        @Override
        public ServerPlayer player() {
            return context.player() instanceof ServerPlayer player ? player : null;
        }

        @Override
        public Minecraft client() {
            return FMLEnvironment.dist.isClient() ? Minecraft.getInstance() : null;
        }

        @Override
        public void execute(Runnable task) {
            // Обработчики NeoForge и так обёрнуты в MainThreadPayloadHandler, поэтому задача
            // выполняется сразу на главном потоке нужной стороны.
            context.enqueueWork(task);
        }
    }
}
