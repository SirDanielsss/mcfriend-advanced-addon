/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.home;

import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.UUID;
import net.donila.friend.diary.Diary;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.home.HomeGuess;
import net.donila.friend.home.Presence;
import net.donila.friend.home.Zones;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtIntArray;
import net.minecraft.predicate.entity.EntityPredicates;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public final class HomeMemory {
    public static final int EVERY = 200;
    private static final int RADIUS = 48;
    private static final int SAW = 44;
    private static final double PLAYER_FAR = 128.0;
    private static final double THAT_ONE_SAME = 3.0;
    public static final String FOUND = "дом нашёл";
    public static final String MOVE_HOUSE = "дом переезд";
    public static final String TIER = "дом ступень";
    private Home home;
    private Home wait2;
    private int tick2;
    private List<HomeGuess.Score> last = List.of();
    private ServerPlayerEntity player;
    static final double OTHER_BEHIND = 0.5;
    static final int NIGHTS_IN_A_ROW = 2;
    static final long NOT_WAS = 72000L;
    static final double WAS_BY = 16.0;
    private int nights;
    private double otherX;
    private double otherZ;
    private long day = -1L;

    public Home home() {
        return this.home;
    }

    public void setDown2(Home home) {
        this.home = home;
        this.wait2 = null;
    }

    public void forgets() {
        this.home = null;
        this.wait2 = null;
        this.nights = 0;
    }

    public List<HomeGuess.Score> last() {
        return this.last;
    }

    public ServerPlayerEntity player() {
        return this.player;
    }

    public boolean tick(BoryaEntity who) {
        ServerPlayerEntity player;
        World world;
        if (++this.tick2 < 200 || !((world = who.getEntityWorld()) instanceof ServerWorld)) {
            return false;
        }
        ServerWorld world3 = (ServerWorld)world;
        this.tick2 = 0;
        PlayerEntity playerEntity = world3.getClosestPlayer(who.getX(), who.getY(), who.getZ(), 128.0, EntityPredicates.EXCEPT_SPECTATOR);
        if (playerEntity instanceof ServerPlayerEntity && (player = (ServerPlayerEntity)playerEntity).isAlive()) {
            this.check(who, player);
            return true;
        }
        return false;
    }

    public void check(BoryaEntity who, ServerPlayerEntity player) {
        ServerWorld world3 = player.getServerWorld();
        long now2 = world3.getTime();
        List<HomeGuess.Score> nearby = HomeGuess.rate(world3, player.getBlockPos(), 48, player);
        this.last = nearby;
        this.player = player;
        this.nights2(player, nearby);
        Home suggested = this.offer(player, nearby, now2);
        if (HomeMemory.one(suggested, this.home)) {
            this.home = suggested;
            this.wait2 = null;
            return;
        }
        if (this.wait2 != null && HomeMemory.one(suggested, this.wait2)) {
            this.written2(who, this.home, suggested, now2);
            if (this.home != null && suggested != null && !this.home.thereSame(suggested)) {
                this.nights = 0;
            }
            this.home = suggested;
            this.wait2 = null;
            return;
        }
        this.wait2 = suggested;
    }

    private Home offer(ServerPlayerEntity player, List<HomeGuess.Score> nearby, long now2) {
        HomeGuess.Score best2;
        BlockPos bed;
        if (this.home != null && this.nights >= 2 && this.notWas(player, now2)) {
            HomeGuess.Score newName = nearby.isEmpty() ? null : nearby.get(0);
            if (newName != null && newName.tier().ordinal() >= HomeGuess.Tier.ALMOST_HOME.ordinal() && !this.thatOne(this.home, newName)) {
                return this.howHome(newName, player, now2);
            }
        }
        if (this.home == null) {
            for (HomeGuess.Score o : nearby) {
                if (!o.exists(HomeGuess.Clue.SPENDS_NIGHT)) continue;
                return this.howHome(o, player, now2);
            }
        }
        boolean saw22 = this.home != null && this.saw22(this.home, player);
        BlockPos blockPos = bed = player.getSpawnPointDimension() == player.getServerWorld().getRegistryKey() ? player.getSpawnPointPosition() : null;
        if (this.home != null && !saw22 && bed != null && Math.hypot((double)bed.getX() + 0.5 - this.home.x(), (double)bed.getZ() + 0.5 - this.home.z()) <= 9.0) {
            return this.home;
        }
        Home current = this.home;
        if (saw22) {
            HomeGuess.Score found = null;
            for (HomeGuess.Score o : nearby) {
                if (!this.thatOne(this.home, o)) continue;
                found = o;
                break;
            }
            current = found != null ? this.howHome(found, player, now2) : new Home(this.home.x(), this.home.z(), this.home.lower(), this.home.top(), this.home.cornerX(), this.home.cornerZ(), HomeGuess.Tier.BUILDING, 0.0, false, this.home.with(), this.home.whose());
        }
        HomeGuess.Score rate = best2 = nearby.isEmpty() ? null : nearby.get(0);
        if (best2 != null && best2.tier().ordinal() >= HomeGuess.Tier.ALMOST_HOME.ordinal() && (current == null || !this.thatOne(current, best2) && best2.chance() * 0.5 > current.chance() + 0.05)) {
            return this.howHome(best2, player, now2);
        }
        return current;
    }

    private void nights2(ServerPlayerEntity player, List<HomeGuess.Score> nearby) {
        long day = player.getServerWorld().getTimeOfDay() / 24000L;
        if (this.day < 0L || day < this.day) {
            this.day = day;
            return;
        }
        if (day == this.day) {
            return;
        }
        HomeGuess.Score there2 = null;
        if (this.home != null && day - this.day == 1L) {
            for (HomeGuess.Score o : nearby) {
                if (!o.exists(HomeGuess.Clue.SPENDS_NIGHT) || o.tier().ordinal() < HomeGuess.Tier.ALMOST_HOME.ordinal() || this.thatOne(this.home, o)) continue;
                there2 = o;
                break;
            }
        }
        if (there2 == null) {
            this.nights = 0;
        } else {
            double cx = 0.0;
            double cz = 0.0;
            int n = there2.zones().x().length;
            for (int i = 0; i < n; ++i) {
                cx += there2.zones().x()[i] / (double)n;
                cz += there2.zones().z()[i] / (double)n;
            }
            this.nights = this.nights > 0 && Math.hypot(cx - this.otherX, cz - this.otherZ) <= 9.0 ? this.nights + 1 : 1;
            this.otherX = cx;
            this.otherZ = cz;
        }
        this.day = day;
    }

    private boolean notWas(ServerPlayerEntity player, long now2) {
        long wasThere = Presence.of(player.getServerWorld()).last(player.getUuid(), this.home.x(), this.home.z(), this.home.lower(), this.home.top(), 16.0);
        return wasThere == Long.MIN_VALUE || now2 - wasThere >= 72000L;
    }

    private Home howHome(HomeGuess.Score o, ServerPlayerEntity player, long now2) {
        Zones.Zone z2 = o.zones();
        double cx = 0.0;
        double cz = 0.0;
        float[] ux = new float[z2.x().length];
        float[] uz = new float[z2.z().length];
        for (int i = 0; i < ux.length; ++i) {
            cx += z2.x()[i] / (double)ux.length;
            cz += z2.z()[i] / (double)uz.length;
            ux[i] = (float)z2.x()[i];
            uz[i] = (float)z2.z()[i];
        }
        boolean thatOneSame = this.home != null && this.thatOne(this.home, o);
        HomeGuess.Tier tier = thatOneSame ? HomeGuess.tier(o.chance(), this.home.tier()) : o.tier();
        return new Home(thatOneSame ? this.home.x() : cx, thatOneSame ? this.home.z() : cz, z2.lower(), z2.top(), ux, uz, tier, o.chance(), o.exists(HomeGuess.Clue.SPENDS_NIGHT), thatOneSame ? this.home.with() : now2, player.getUuid());
    }

    private boolean thatOne(Home home, HomeGuess.Score o) {
        if (home == null) {
            return false;
        }
        if (HomeGuess.inside(o.zones(), home.x(), home.z())) {
            return true;
        }
        double cx = 0.0;
        double cz = 0.0;
        int n = o.zones().x().length;
        for (int i = 0; i < n; ++i) {
            cx += o.zones().x()[i] / (double)n;
            cz += o.zones().z()[i] / (double)n;
        }
        return Math.hypot(cx - home.x(), cz - home.z()) <= 3.0;
    }

    private boolean saw22(Home home, ServerPlayerEntity player) {
        return Math.abs(home.x() - player.getX()) <= 44.0 && Math.abs(home.z() - player.getZ()) <= 44.0 && Math.abs((double)home.lower() - player.getY()) <= 44.0 && player.getServerWorld().getChunkManager().getWorldChunk((int)Math.floor(home.x()) >> 4, (int)Math.floor(home.z()) >> 4) != null;
    }

    private static boolean one(Home a, Home b) {
        if (a == null || b == null) {
            return a == b;
        }
        return a.thereSame(b) && a.tier() == b.tier();
    }

    private void written2(BoryaEntity who, Home was, Home became, long now2) {
        if (became == null) {
            return;
        }
        String where = String.format(Locale.ROOT, "%.0f %.0f", became.x(), became.z());
        if (was == null) {
            who.diary().write(now2, FOUND, became.tier().word2, "", 1, "", String.format(Locale.ROOT, "%.0f%%%s, у %s", became.chance() * 100.0, became.spendsNight() ? ", ты тут ночуешь" : "", where));
        } else if (!was.thereSame(became)) {
            who.diary().write(now2, MOVE_HOUSE, became.tier().word2, "", 1, "", String.format(Locale.ROOT, "%.0f%%%s, у %s", became.chance() * 100.0, became.spendsNight() ? ", ты тут ночуешь" : "", where));
        } else {
            who.diary().write(now2, TIER, was.tier().word2 + " → " + became.tier().word2, "", 1, "", String.format(Locale.ROOT, "%.0f%%, у %s", became.chance() * 100.0, where));
        }
    }

    public void save(NbtCompound tag) {
        tag.putInt("ДомНочей", this.nights);
        tag.putDouble("ДомДругойX", this.otherX);
        tag.putDouble("ДомДругойZ", this.otherZ);
        tag.putLong("ДомДень", this.day);
        if (this.home == null) {
            return;
        }
        NbtCompound d3 = new NbtCompound();
        d3.putDouble("x", this.home.x());
        d3.putDouble("z", this.home.z());
        d3.putInt("низ", this.home.lower());
        d3.putInt("верх", this.home.top());
        d3.put("углыX", (NbtElement)new NbtIntArray(HomeMemory.bit(this.home.cornerX())));
        d3.put("углыZ", (NbtElement)new NbtIntArray(HomeMemory.bit(this.home.cornerZ())));
        d3.putString("ступень", this.home.tier().name());
        d3.putDouble("вероятность", this.home.chance());
        d3.putBoolean("ночует", this.home.spendsNight());
        d3.putLong("с", this.home.with());
        if (this.home.whose() != null) {
            d3.putUuid("чей", this.home.whose());
        }
        tag.put("Дом", (NbtElement)d3);
    }

    public void load(NbtCompound tag) {
        HomeGuess.Tier tier;
        this.home = null;
        this.wait2 = null;
        this.nights = tag.getInt("ДомНочей");
        this.otherX = tag.getDouble("ДомДругойX");
        this.otherZ = tag.getDouble("ДомДругойZ");
        long l = this.day = tag.contains("ДомДень") ? tag.getLong("ДомДень") : -1L;
        if (!tag.contains("Дом")) {
            return;
        }
        NbtCompound d3 = tag.getCompound("Дом");
        try {
            tier = HomeGuess.Tier.valueOf(d3.getString("ступень"));
        }
        catch (IllegalArgumentException trouble) {
            tier = HomeGuess.Tier.BUILDING;
        }
        this.home = new Home(d3.getDouble("x"), d3.getDouble("z"), d3.getInt("низ"), d3.getInt("верх"), HomeMemory.numbers(d3.getIntArray("углыX")), HomeMemory.numbers(d3.getIntArray("углыZ")), tier, d3.getDouble("вероятность"), d3.getBoolean("ночует"), d3.getLong("с"), d3.containsUuid("чей") ? d3.getUuid("чей") : null);
    }

    private static int[] bit(float[] a) {
        int[] b = new int[a.length];
        for (int i = 0; i < a.length; ++i) {
            b[i] = Float.floatToIntBits(a[i]);
        }
        return b;
    }

    private static float[] numbers(int[] b) {
        float[] a = new float[b.length];
        for (int i = 0; i < b.length; ++i) {
            a[i] = Float.intBitsToFloat(b[i]);
        }
        return a;
    }

    static {
        Diary.category2(FOUND, Diary.Category.IMPRESSIONS);
        Diary.category2(MOVE_HOUSE, Diary.Category.IMPRESSIONS);
        Diary.category2(TIER, Diary.Category.IMPRESSIONS);
    }

    public record Home(double x, double z, int lower, int top, float[] cornerX, float[] cornerZ, HomeGuess.Tier tier, double chance, boolean spendsNight, long with, UUID whose) {
        boolean thereSame(Home other) {
            return other != null && Math.hypot(this.x - other.x, this.z - other.z) <= 3.0;
        }
    }
}

