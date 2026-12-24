package net.donila.friend.net;

import java.util.function.BiConsumer;
import java.util.function.Function;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.util.Identifier;

/**
 * Loader-neutral custom payload marker (1.16.5 has no vanilla CustomPacketPayload).
 * Payload records keep the author's 1.21 shape; transport is plain Fabric Identifier
 * channels supplied by the loader wrapper through the Network SPI.
 */
public interface CustomPayload {
    Id<? extends CustomPayload> getId();

    final class Id<T extends CustomPayload> {
        private final Identifier id;

        public Id(Identifier id) {
            this.id = id;
        }

        public Identifier id() {
            return this.id;
        }
    }

    static <B, T extends CustomPayload> PacketCodec<B, T> codecOf(BiConsumer<T, B> writer, Function<B, T> reader) {
        return new PacketCodec<B, T>() {
            @Override
            public void encode(B buf, T value) {
                writer.accept(value, buf);
            }

            @Override
            public T decode(B buf) {
                return reader.apply(buf);
            }
        };
    }
}