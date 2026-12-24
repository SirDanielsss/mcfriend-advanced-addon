package net.donila.friend.home;

import java.util.ArrayList;
import java.util.List;
import net.donila.friend.McFriend;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public record HomeZones(List<HomeZones.Zone> zones2) implements CustomPacketPayload {
    public static final Type<HomeZones> TYPE = new Type(McFriend.id("home_zones"));
    public static final StreamCodec<FriendlyByteBuf, HomeZones> CODEC = CustomPacketPayload.codec(HomeZones::write, HomeZones::read);

    public static final int HOME_ROLE = 10;
    public static final int CAMP_ROLE = 11;
    public static final int OLD_HOME_ROLE = 12;

    public static HomeZones from(List<HomeGuess.Score> scores) {
        return from(scores, (HomeMemory.Home)null);
    }

    public static HomeZones from(List<HomeGuess.Score> scores, HomeMemory memory) {
        if (memory == null) {
            return new HomeZones(List.of());
        }
        List<HomeZones.Zone> zones2 = new ArrayList<>();
        float[] emptyFraction = new float[HomeGuess.Material.values().length];
        HomeMemory.Home primary = memory.primaryHome();
        if (primary != null && primary.cornerX().length >= 3) {
            zones2.add(new HomeZones.Zone(
                primary.cornerX(), primary.cornerZ(), primary.lower(), primary.top(),
                1.0F, 0, emptyFraction, 0.0F, 0.0F, HOME_ROLE
            ));
        }
        HomeMemory.Home time = memory.temporaryHome();
        if (time != null && time.cornerX().length >= 3) {
            zones2.add(new HomeZones.Zone(
                time.cornerX(), time.cornerZ(), time.lower(), time.top(),
                0.5F, 0, emptyFraction, 0.0F, 0.0F, CAMP_ROLE
            ));
        }
        for (HomeMemory.OldHome st : memory.old()) {
            float x0 = (float)(st.x() - 10.0);
            float x1 = (float)(st.x() + 10.0);
            float z0 = (float)(st.z() - 10.0);
            float z1 = (float)(st.z() + 10.0);
            int y = primary != null ? primary.lower() : 62;
            zones2.add(new HomeZones.Zone(
                new float[]{x0, x1, x1, x0}, new float[]{z0, z0, z1, z1}, y, y + 6,
                0.0F, 0, emptyFraction, 0.0F, 0.0F, OLD_HOME_ROLE
            ));
        }
        return new HomeZones(zones2);
    }

    public static HomeZones from(List<HomeGuess.Score> scores, HomeMemory.Home home) {
        List<HomeZones.Zone> zones2 = new ArrayList<>();

        for (HomeGuess.Score o : scores) {
            float[] x = new float[o.zones().x().length];
            float[] z = new float[x.length];

            for (int i = 0; i < x.length; i++) {
                x[i] = (float)o.zones().x()[i];
                z[i] = (float)o.zones().z()[i];
            }

            zones2.add(
                new HomeZones.Zone(
                    x,
                    z,
                    o.zones().lower(),
                    o.zones().top(),
                    (float)o.chance(),
                    o.clue(),
                    (float[])o.features().share().clone(),
                    o.features().nature(),
                    o.features().livedIn(),
                    home != null && HomeGuess.inside(o.zones(), home.x(), home.z()) ? home.tier().ordinal() : -1
                )
            );
        }

        return new HomeZones(zones2);
    }

    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    private void write(FriendlyByteBuf buf) {
        buf.writeVarInt(this.zones2.size());

        for (HomeZones.Zone z2 : this.zones2) {
            buf.writeVarInt(z2.x().length);

            for (int i = 0; i < z2.x().length; i++) {
                buf.writeFloat(z2.x()[i]);
                buf.writeFloat(z2.z()[i]);
            }

            buf.writeVarInt(z2.lower());
            buf.writeVarInt(z2.top());
            buf.writeFloat(z2.chance());
            buf.writeVarInt(z2.clue());

            for (float share2 : z2.share()) {
                buf.writeFloat(share2);
            }

            buf.writeFloat(z2.nature());
            buf.writeFloat(z2.livedIn());
            buf.writeVarInt(z2.borya() + 1);
        }
    }

    private static HomeZones read(FriendlyByteBuf buf) {
        int howMany = buf.readVarInt();
        List<HomeZones.Zone> zones2 = new ArrayList<>(howMany);

        for (int k = 0; k < howMany; k++) {
            int n = buf.readVarInt();
            float[] x = new float[n];
            float[] z = new float[n];

            for (int i = 0; i < n; i++) {
                x[i] = buf.readFloat();
                z[i] = buf.readFloat();
            }

            int lower = buf.readVarInt();
            int top = buf.readVarInt();
            float chance = buf.readFloat();
            int clue = buf.readVarInt();
            float[] share = new float[HomeGuess.Material.values().length];

            for (int i = 0; i < share.length; i++) {
                share[i] = buf.readFloat();
            }

            float nature = buf.readFloat();
            float livedIn = buf.readFloat();
            zones2.add(new HomeZones.Zone(x, z, lower, top, chance, clue, share, nature, livedIn, buf.readVarInt() - 1));
        }

        return new HomeZones(zones2);
    }

    public record Zone(float[] x, float[] z, int lower, int top, float chance, int clue, float[] share, float nature, float livedIn, int borya) {
    }
}
