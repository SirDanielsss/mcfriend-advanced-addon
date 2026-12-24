package net.donila.friend.net;

/** Loader-neutral packet codec (1.16.5 has no vanilla StreamCodec). */
public interface PacketCodec<B, V> {
    V decode(B buf);

    void encode(B buf, V value);

    static <B, V> PacketCodec<B, V> ofStatic(Encoder<B, V> encoder, Decoder<B, V> decoder) {
        return new PacketCodec<B, V>() {
            @Override
            public V decode(B buf) {
                return decoder.decode(buf);
            }

            @Override
            public void encode(B buf, V value) {
                encoder.encode(buf, value);
            }
        };
    }

    static <B, V> PacketCodec<B, V> unit(V value) {
        return new PacketCodec<B, V>() {
            @Override
            public V decode(B buf) {
                return value;
            }

            @Override
            public void encode(B buf, V ignored) {
            }
        };
    }

    interface Encoder<B, V> {
        void encode(B buf, V value);
    }

    interface Decoder<B, V> {
        V decode(B buf);
    }
}