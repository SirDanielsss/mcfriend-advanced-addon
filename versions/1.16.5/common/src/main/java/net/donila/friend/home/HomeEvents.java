/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.home;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import net.donila.friend.McFriend;
import net.donila.friend.diary.Diary;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.home.HomeGuess;
import net.donila.friend.home.HomeMemory;
import net.donila.friend.home.Placed;
import net.donila.friend.home.Structures;
import net.donila.friend.home.Zones;
import net.donila.friend.talk.Lines;
import net.minecraft.block.BarrelBlock;
import net.minecraft.block.BedBlock;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.ChestBlock;
import net.minecraft.block.DoorBlock;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtList;
import net.minecraft.nbt.NbtString;
import net.minecraft.util.registry.Registry;
import net.minecraft.tag.BlockTags;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

public final class HomeEvents {
    public static final String SETTLES = "дом обустраивает";
    public static final String ALMOST_HOME = "дом почти";
    public static final String BECAME_HOME = "дом стал";
    public static final int FAR_BORYA = 32;
    public static final long WINDOW = 2400L;
    public static final int NEED_BLOCK = 20;
    public static final double THRESHOLD_THING = 0.35;
    public static final double THRESHOLD_ALMOST = 0.65;
    public static final long AFTER_PREVIOUS = 6000L;
    public static final long DEFERRED = 1200L;
    public static final long BREAK_TIME = 12000L;
    private static final double THAT_ONE_SAME = 4.0;
    public static final int BY_BUILDING = 3;
    private final List<Place> place2 = new ArrayList<Place>();
    private final List<double[]> higher = new ArrayList<double[]>();
    private final List<double[]> home = new ArrayList<double[]>();
    private long last = -4611686018427387904L;
    private Awaits wait2;
    private Entry entry;
    private Manner was;
    private Set<String> mark2 = Set.of();
    private String last2;
    private Said sounded;
    static final String OWN_IN_VILLAGE = "свой в деревне";
    static final int BY_VILLAGE = 16;

    public Manner was() {
        return this.was;
    }

    public Entry entry() {
        return this.entry;
    }

    public Set<String> mark2() {
        return this.mark2;
    }

    public boolean wait2() {
        return this.wait2 != null;
    }

    public boolean youAtBuilding(PlayerEntity you) {
        return this.wait2 != null && you != null && HomeEvents.by(this.wait2.zones(), you);
    }

    private static boolean by(Zones.Zone z2, PlayerEntity you) {
        return you.getY() >= (double)(z2.lower() - 3) && you.getY() <= (double)(z2.top() + 3) && HomeGuess.nearby(z2, you.getX(), you.getZ(), 3);
    }

    public Zones.Zone zones() {
        return this.wait2 == null ? null : this.wait2.zones();
    }

    public boolean youInHome(PlayerEntity you) {
        if (this.wait2 == null || you == null) {
            return false;
        }
        Zones.Zone z2 = this.wait2.zones();
        return you.getY() >= (double)(z2.lower() - 1) && you.getY() <= (double)(z2.top() + 1) && HomeGuess.inside(z2, you.getX(), you.getZ());
    }

    public boolean deferred(long now2) {
        return this.wait2 != null && now2 - this.wait2.place3().deferred2 < 1200L;
    }

    public void deferred3(long now2) {
        if (this.wait2 != null) {
            this.wait2.place3().deferred2 = now2;
        }
    }

    public Said atReady(BoryaEntity who) {
        if (this.wait2 == null) {
            return null;
        }
        Awaits emph = this.wait2;
        Lines.Phrase phrase = HomeEvents.phrase(who, emph);
        List<Thing> thing = phrase.onPrepThing() ? HomeEvents.newThing(who.getEntityWorld(), emph.zones(), emph.place3(), new Vec3d(who.getX(), who.getEyeY(), who.getZ())) : List.of();
        return new Said(phrase, thing, emph.place3(), emph.entry());
    }

    public String ready() {
        if (this.wait2 == null || this.wait2.place3().ready == null || this.wait2.place3().readyEntry != this.wait2.entry()) {
            return null;
        }
        return this.wait2.place3().ready.text();
    }

    public String saidLast() {
        return this.last2;
    }

    public void say(Said said) {
        this.sounded = said;
    }

    public void finishedSaying() {
        this.sounded = null;
    }

    public int newThing2(World level) {
        return this.wait2 == null ? -1 : HomeEvents.newThing(level, this.wait2.zones(), this.wait2.place3(), Vec3d.ZERO).size();
    }

    private static Lines.Phrase phrase(BoryaEntity who, Awaits emph) {
        Place m = emph.place3();
        if (m.ready == null || m.readyEntry != emph.entry()) {
            m.ready = emph.entry() == Entry.BEGAN && emph.mark2().contains(OWN_IN_VILLAGE) ? Lines.aboutIt(emph.entry().file, (Entity)who, who.met(), who.getEntityWorld().random, emph.mark2(), Set.of(OWN_IN_VILLAGE)) : Lines.aboutIt(emph.entry().file, (Entity)who, who.met(), who.getEntityWorld().random, emph.mark2());
            m.readyEntry = emph.entry();
        }
        return m.ready;
    }

    public void reset2() {
        this.last = -4611686018427387904L;
        this.place2.clear();
        this.higher.clear();
        this.home.clear();
        this.wait2 = null;
        this.entry = null;
        this.was = null;
        this.mark2 = Set.of();
        this.last2 = null;
        this.sounded = null;
    }

    public void check(BoryaEntity who, ServerPlayerEntity player, List<HomeGuess.Score> nearby) {
        ServerWorld world3 = player.getServerWorld();
        long now2 = world3.getTime();
        ArrayList<double[]> past = new ArrayList<double[]>(this.higher);
        ArrayList<double[]> wereHome = new ArrayList<double[]>(this.home);
        this.higher.clear();
        this.home.clear();
        for (HomeGuess.Score o : nearby) {
            if (o.chance() >= 0.65) {
                this.higher.add(HomeEvents.middle(o));
            }
            if (this.tier(o) != HomeGuess.Tier.HOME) continue;
            this.home.add(HomeEvents.middle(o));
        }
        if (!this.entryFirst(who, world3, nearby, now2)) {
            this.entrySecond(who, world3, nearby, past, now2);
            this.entryThird(who, world3, nearby, wereHome, now2);
        }
        this.inQueue(player, nearby, now2);
    }

    private boolean entryFirst(BoryaEntity who, ServerWorld world3, List<HomeGuess.Score> nearby, long now2) {
        if (now2 - this.last < 12000L) {
            return false;
        }
        List<BlockPos> fresh = Placed.of(world3).fresh(who.getBlockPos(), 32, now2 - 2400L);
        if (fresh.isEmpty()) {
            return false;
        }
        for (BlockPos p : fresh) {
            Manner how;
            HomeGuess.Score o;
            BlockState state = world3.getBlockState(p);
            if (!HomeEvents.thing2(state) || (o = HomeEvents.zones(nearby, p)) == null || !o.exists(HomeGuess.Clue.BOX) || o.chance() < 0.35 || o.features().nature() < 0.5f || this.place3(o) != null || HomeEvents.otherHome(who, o)) continue;
            float foreign = o.features().foreign();
            float nature = o.features().nature() - foreign;
            Structures.Building building2 = Structures.which(world3, p);
            LinkedHashSet<String> mark2 = new LinkedHashSet<String>();
            if (building2 != null) {
                how = Manner.FOREIGN;
                mark2.addAll(building2.mark2());
            } else if (nature >= 0.5f) {
                how = Manner.CAVE;
            } else {
                if (!(foreign >= 0.5f)) continue;
                how = Manner.FOREIGN;
                mark2.add("чужая постройка");
            }
            this.event(who, o, how, mark2, now2, String.format(Locale.ROOT, "поставил %s%s; стены: природа %.0f%%, чужое %.0f%%", state.getBlock().getName().getString(), building2 == null || building2.parts2().isEmpty() ? "" : "; часть " + building2.parts2(), Float.valueOf(nature * 100.0f), Float.valueOf(foreign * 100.0f)));
            return true;
        }
        for (HomeGuess.Score o : nearby) {
            if (this.place3(o) != null || HomeEvents.otherHome(who, o)) continue;
            int fresh2 = 0;
            for (BlockPos p : fresh) {
                if (!HomeEvents.inside(o, p)) continue;
                ++fresh2;
            }
            if (fresh2 < 20 || fresh2 * 2 < o.zones().cell2()) continue;
            this.event(who, o, Manner.BUILDING, HomeEvents.own(world3, o), now2, String.format(Locale.ROOT, "%d свежих из %d", fresh2, o.zones().cell2()));
            return true;
        }
        return false;
    }

    private void entrySecond(BoryaEntity who, ServerWorld world3, List<HomeGuess.Score> nearby, List<double[]> past, long now2) {
        for (HomeGuess.Score o : nearby) {
            if (o.chance() < 0.65 || !HomeEvents.hold(past, o) || HomeEvents.otherHome(who, o)) continue;
            Place m = this.place3(o);
            if (m == null) {
                if (now2 - this.last < 12000L) continue;
                LinkedHashSet<String> building2 = new LinkedHashSet<String>();
                Manner how = HomeEvents.howArranged(world3, o, building2);
                m = this.event(who, o, how, building2, now2, String.format(Locale.ROOT, "место уже %.0f%%, а пункт 1 про него не звучал", o.chance() * 100.0));
            }
            if (m.placed[Entry.ALMOST.ordinal()]) continue;
            m.placed[Entry.ALMOST.ordinal()] = true;
            LinkedHashSet<String> mark2 = new LinkedHashSet<String>(m.mark2);
            mark2.add(o.tier().word2);
            this.mark2 = Collections.unmodifiableSet(mark2);
            who.diary().write(now2, ALMOST_HOME, String.join((CharSequence)", ", mark2), "", 1, "", String.format(Locale.ROOT, "%.0f%%, у %.0f %.0f", o.chance() * 100.0, m.x, m.z));
            return;
        }
    }

    private void entryThird(BoryaEntity who, ServerWorld world3, List<HomeGuess.Score> nearby, List<double[]> wereHome, long now2) {
        for (HomeGuess.Score o : nearby) {
            if (!HomeEvents.hold(this.home, o) || !HomeEvents.hold(wereHome, o) || HomeEvents.otherHome(who, o)) continue;
            Place m = this.place3(o);
            if (m == null) {
                if (now2 - this.last < 12000L) continue;
                LinkedHashSet<String> building2 = new LinkedHashSet<String>();
                Manner how = HomeEvents.howArranged(world3, o, building2);
                m = this.event(who, o, how, building2, now2, String.format(Locale.ROOT, "место уже дом, %.0f%%, а пункт 1 про него не звучал", o.chance() * 100.0));
            }
            if (m.placed[Entry.HOME.ordinal()]) continue;
            LinkedHashSet<String> mark2 = new LinkedHashSet<String>(m.mark2);
            mark2.add(o.tier().word2);
            String where = String.format(Locale.ROOT, "%.0f%%, у %.0f %.0f", o.chance() * 100.0, m.x, m.z);
            if (!m.placed[Entry.ALMOST.ordinal()]) {
                m.placed[Entry.ALMOST.ordinal()] = true;
                who.diary().write(now2, ALMOST_HOME, String.join((CharSequence)", ", mark2), "", 1, "", where + ", вместе с пунктом 3");
            }
            m.placed[Entry.HOME.ordinal()] = true;
            this.mark2 = Collections.unmodifiableSet(mark2);
            who.diary().write(now2, BECAME_HOME, String.join((CharSequence)", ", mark2), "", 1, "", where);
            return;
        }
    }

    private HomeGuess.Tier tier(HomeGuess.Score o) {
        Place m = this.place3(o);
        if (m == null) {
            return o.tier();
        }
        m.tier = HomeGuess.tier(o.chance(), m.tier);
        return m.tier;
    }

    private static boolean hold(List<double[]> past, HomeGuess.Score o) {
        double[] with = HomeEvents.middle(o);
        for (double[] was : past) {
            if (!(Math.hypot(was[0] - with[0], was[1] - with[1]) <= 4.0) && !HomeGuess.inside(o.zones(), was[0], was[1])) continue;
            return true;
        }
        return false;
    }

    private static Set<String> own(ServerWorld world3, HomeGuess.Score o) {
        LinkedHashSet<String> mark2 = new LinkedHashSet<String>();
        double[] with = HomeEvents.middle(o);
        BlockPos where = new BlockPos((double)with[0], (double)o.zones().lower(), (double)with[1]);
        Structures.Building games = Structures.which(world3, where);
        if (games != null && games.mark2().contains("деревня") || world3.isNearOccupiedPointOfInterest(where) || Structures.byVillage(world3, where, 16)) {
            mark2.add(OWN_IN_VILLAGE);
        }
        return mark2;
    }

    private static Manner howArranged(ServerWorld world3, HomeGuess.Score o, Set<String> building2) {
        double[] with = HomeEvents.middle(o);
        Structures.Building games = Structures.which(world3, new BlockPos((double)with[0], (double)o.zones().lower(), (double)with[1]));
        if (games != null) {
            if (o.features().nature() < 0.5f) {
                building2.addAll(HomeEvents.own(world3, o));
                return Manner.BUILDING;
            }
            building2.addAll(games.mark2());
            return Manner.FOREIGN;
        }
        float foreign = o.features().foreign();
        if (o.features().nature() - foreign >= 0.5f) {
            return Manner.CAVE;
        }
        if (foreign >= 0.5f) {
            building2.add("чужая постройка");
            return Manner.FOREIGN;
        }
        return Manner.BUILDING;
    }

    private void inQueue(ServerPlayerEntity player, List<HomeGuess.Score> nearby, long now2) {
        HomeGuess.Score choice = null;
        Place place3 = null;
        Entry which2 = null;
        boolean thereYou = false;
        for (HomeGuess.Score o : nearby) {
            Entry p;
            Place m = this.place3(o);
            Entry entry = p = m == null ? null : m.next(now2);
            if (p == null) continue;
            boolean you = HomeEvents.by(o.zones(), (PlayerEntity)player);
            if (choice != null && (!you || thereYou)) continue;
            choice = o;
            place3 = m;
            which2 = p;
            thereYou = you;
        }
        if (choice == null) {
            return;
        }
        if (this.wait2 != null && this.wait2.place3() != place3 && (!thereYou || this.youAtBuilding((PlayerEntity)player))) {
            return;
        }
        LinkedHashSet<String> mark2 = new LinkedHashSet<String>(place3.mark2);
        if (place3.mark2.contains(Manner.FOREIGN.word2) && choice.features().nature() < 0.5f) {
            mark2 = new LinkedHashSet();
            mark2.add(Manner.BUILDING.word2);
            mark2.addAll(HomeEvents.own(player.getServerWorld(), choice));
        }
        mark2.add(choice.tier().word2);
        this.wait2 = new Awaits(which2, Collections.unmodifiableSet(mark2), choice.zones(), place3);
        this.entry = which2;
    }

    public Said sayYouDat(BoryaEntity who, Object whose) {
        if (this.wait2 == null) {
            return null;
        }
        Awaits emph = this.wait2;
        this.wait2 = null;
        emph.place3().willSay[emph.entry().ordinal()] = who.getEntityWorld().getTime();
        Lines.Phrase phrase = HomeEvents.phrase(who, emph);
        emph.place3().ready = null;
        emph.place3().readyEntry = null;
        List<Thing> thing = phrase.onPrepThing() ? HomeEvents.newThing(who.getEntityWorld(), emph.zones(), emph.place3(), new Vec3d(who.getX(), who.getEyeY(), who.getZ())) : List.of();
        McFriend.LOGGER.info("Боря: дом — {}{} — {}{}", new Object[]{String.join((CharSequence)", ", emph.mark2()), emph.entry() == Entry.ALMOST ? " (почти дом)" : (emph.entry() == Entry.HOME ? " (стало домом)" : ""), phrase.piece2().isEmpty() ? "реплики нет, молчит" : "«" + phrase.text() + "»", phrase.onPrepThing() ? "; новых вещей " + thing.size() : ""});
        who.bubble().sayWithFaceSkin(phrase, whose);
        this.last2 = phrase.text();
        return new Said(phrase, thing, emph.place3(), emph.entry());
    }

    private Place event(BoryaEntity who, HomeGuess.Score o, Manner how, Set<String> building2, long now2, String whySo) {
        LinkedHashSet<String> own = new LinkedHashSet<String>();
        own.add(how.word2);
        own.addAll(building2);
        LinkedHashSet<String> mark2 = new LinkedHashSet<String>(own);
        mark2.add(o.tier().word2);
        double[] middle = HomeEvents.middle(o);
        Place m = new Place(middle[0], middle[1], Collections.unmodifiableSet(own));
        m.placed[Entry.BEGAN.ordinal()] = true;
        m.tier = o.tier();
        this.place2.add(m);
        this.last = now2;
        this.was = how;
        this.mark2 = Collections.unmodifiableSet(mark2);
        who.diary().write(now2, SETTLES, String.join((CharSequence)", ", mark2), "", 1, "", String.format(Locale.ROOT, "%s, у %.0f %.0f", whySo, middle[0], middle[1]));
        return m;
    }

    private Place place3(HomeGuess.Score o) {
        double[] with = HomeEvents.middle(o);
        for (Place m : this.place2) {
            if (!(Math.hypot(m.x - with[0], m.z - with[1]) <= 4.0) && !HomeGuess.inside(o.zones(), m.x, m.z)) continue;
            return m;
        }
        return null;
    }

    private static boolean otherHome(BoryaEntity who, HomeGuess.Score o) {
        HomeMemory.Home home = who.home().home();
        if (home == null) {
            return false;
        }
        double[] with = HomeEvents.middle(o);
        return Math.hypot(home.x() - with[0], home.z() - with[1]) > 4.0 && !HomeGuess.inside(o.zones(), home.x(), home.z());
    }

    private static List<Thing> newThing(World level, Zones.Zone z2, Place place3, Vec3d eye2) {
        if (!(level instanceof ServerWorld)) {
            return List.of();
        }
        ServerWorld world3 = (ServerWorld)level;
        Placed mark = Placed.of(world3);
        LinkedHashMap<Long, BlockState> cell2 = new LinkedHashMap<Long, BlockState>();
        double x0 = Double.MAX_VALUE;
        double x1 = -1.7976931348623157E308;
        double z0 = Double.MAX_VALUE;
        double z1 = -1.7976931348623157E308;
        for (int i = 0; i < z2.x().length; ++i) {
            x0 = Math.min(x0, z2.x()[i]);
            x1 = Math.max(x1, z2.x()[i]);
            z0 = Math.min(z0, z2.z()[i]);
            z1 = Math.max(z1, z2.z()[i]);
        }
        BlockPos.Mutable p = new BlockPos.Mutable();
        for (int y = z2.lower(); y < z2.top(); ++y) {
            int x = (int)Math.floor(x0);
            while ((double)x < Math.ceil(x1)) {
                int z = (int)Math.floor(z0);
                while ((double)z < Math.ceil(z1)) {
                    if (HomeGuess.inside(z2, (double)x + 0.5, (double)z + 0.5)) {
                        BlockState s;
                        p.set(x, y, z);
                        if (mark.exists((BlockPos)p) && HomeEvents.forInspects(s = world3.getBlockState((BlockPos)p))) {
                            cell2.put(p.asLong(), s);
                        }
                    }
                    ++z;
                }
                ++x;
            }
        }
        ArrayList<Thing> thing = new ArrayList<Thing>();
        HashSet<Long> take = new HashSet<Long>();
        for (Map.Entry toward : cell2.entrySet()) {
            if (!take.add((Long)toward.getKey())) continue;
            Block block = ((BlockState)toward.getValue()).getBlock();
            ArrayList<Long> own2 = new ArrayList<Long>();
            ArrayDeque<Long> queue = new ArrayDeque<Long>();
            own2.add((Long)toward.getKey());
            queue.add((Long)toward.getKey());
            while (!queue.isEmpty()) {
                BlockPos there = BlockPos.fromLong((long)((Long)queue.poll()));
                for (Direction sides : Direction.values()) {
                    long nearby = there.offset(sides).asLong();
                    BlockState there2 = (BlockState)cell2.get(nearby);
                    if (there2 == null || there2.getBlock() != block || !take.add(nearby)) continue;
                    own2.add(nearby);
                    queue.add(nearby);
                }
            }
            int sign = HomeEvents.sign(block);
            long[] where = new long[own2.size()];
            double sx = 0.0;
            double sy = 0.0;
            double sz = 0.0;
            boolean newName = false;
            for (int i = 0; i < where.length; ++i) {
                where[i] = (Long)own2.get(i);
                BlockPos cell = BlockPos.fromLong((long)where[i]);
                sx += (double)cell.getX() + 0.5;
                sy += (double)cell.getY() + 0.5;
                sz += (double)cell.getZ() + 0.5;
                Integer wasThere = place3.inspects.get(where[i]);
                newName |= wasThere == null || wasThere != sign;
            }
            if (!newName) continue;
            thing.add(new Thing(new Vec3d(sx / (double)where.length, sy / (double)where.length, sz / (double)where.length), where, sign));
        }
        thing.sort(Comparator.comparingDouble(in -> in.where().squaredDistanceTo(eye2)));
        return thing;
    }

    private static boolean forInspects(BlockState s) {
        if (s.getBlock().isIn(BlockTags.CARPETS)) {
            return false;
        }
        return HomeGuess.furniture(s) || s.getBlock() instanceof DoorBlock || s.getLuminance() > 0;
    }

    private static int sign(Block block) {
        return Registry.BLOCK.getId(block).toString().hashCode();
    }

    public void save(NbtCompound tag) {
        NbtCompound with = new NbtCompound();
        NbtList list2 = new NbtList();
        for (Place m : this.place2) {
            NbtCompound point = new NbtCompound();
            point.putDouble("x", m.x);
            point.putDouble("z", m.z);
            NbtList mark2 = new NbtList();
            for (String mark : m.mark2) {
                mark2.add(NbtString.of((String)mark));
            }
            point.put("метки", (NbtElement)mark2);
            byte[] placed = new byte[m.placed.length];
            for (int i = 0; i < placed.length; ++i) {
                placed[i] = (byte)(m.placed[i] ? 1 : 0);
            }
            point.putByteArray("положен", placed);
            long[] willSay = (long[])m.willSay.clone();
            if (this.sounded != null && this.sounded.place3 == m) {
                willSay[this.sounded.entry.ordinal()] = -1L;
            }
            point.putLongArray("сказан", willSay);
            long[] cell2 = new long[m.inspects.size()];
            int[] sign = new int[cell2.length];
            int k = 0;
            for (Map.Entry<Long, Integer> o : m.inspects.entrySet()) {
                cell2[k] = o.getKey();
                sign[k] = o.getValue();
                ++k;
            }
            point.putLongArray("осмотрено", cell2);
            point.putIntArray("знаки", sign);
            point.putLong("отложено", m.deferred2);
            point.putByte("ступень", (byte)(m.tier == null ? -1 : m.tier.ordinal()));
            list2.add(point);
        }
        with.put("места", (NbtElement)list2);
        with.putLong("последнее", this.last);
        tag.put("СобытияДома", (NbtElement)with);
    }

    public void load(NbtCompound tag, long now2) {
        this.place2.clear();
        this.higher.clear();
        this.home.clear();
        this.wait2 = null;
        this.sounded = null;
        this.last = -4611686018427387904L;
        if (!tag.contains("СобытияДома")) {
            return;
        }
        NbtCompound with = tag.getCompound("СобытияДома");
        NbtList previous = with.getList("объявлено", 10);
        for (int i = 0; i < previous.size(); ++i) {
            NbtCompound point = previous.getCompound(i);
            Place m = new Place(point.getDouble("x"), point.getDouble("z"), Set.of());
            m.placed[Entry.BEGAN.ordinal()] = true;
            m.willSay[Entry.BEGAN.ordinal()] = now2;
            this.place2.add(m);
        }
        NbtList list2 = with.getList("места", 10);
        for (int i = 0; i < list2.size(); ++i) {
            NbtCompound point = list2.getCompound(i);
            NbtList mark2 = point.getList("метки", 8);
            LinkedHashSet<String> own = new LinkedHashSet<String>();
            for (int k = 0; k < mark2.size(); ++k) {
                own.add(mark2.getString(k));
            }
            Place m = new Place(point.getDouble("x"), point.getDouble("z"), Collections.unmodifiableSet(own));
            if (point.contains("положен")) {
                int tier;
                byte[] placed = point.getByteArray("положен");
                long[] willSay = point.getLongArray("сказан");
                for (int k = 0; k < m.placed.length; ++k) {
                    m.placed[k] = k < placed.length && placed[k] != 0;
                    m.willSay[k] = k < willSay.length && willSay[k] >= 0L ? Math.min(willSay[k], now2) : -1L;
                }
                long[] cell2 = point.getLongArray("осмотрено");
                int[] sign = point.getIntArray("знаки");
                for (int k = 0; k < cell2.length && k < sign.length; ++k) {
                    m.inspects.put(cell2[k], sign[k]);
                }
                if (point.contains("отложено")) {
                    m.deferred2 = Math.min(point.getLong("отложено"), now2);
                }
                int n = tier = point.contains("ступень") ? (int)point.getByte("ступень") : -1;
                if (tier >= 0 && tier < HomeGuess.Tier.values().length) {
                    m.tier = HomeGuess.Tier.values()[tier];
                }
            } else {
                long whenName = point.getLong("первыйДосказан");
                m.placed[Entry.BEGAN.ordinal()] = true;
                long l = m.willSay[Entry.BEGAN.ordinal()] = whenName < 0L ? -1L : Math.min(whenName, now2);
                if (point.getBoolean("почти")) {
                    m.placed[Entry.ALMOST.ordinal()] = true;
                    m.willSay[Entry.ALMOST.ordinal()] = now2;
                }
            }
            this.place2.add(m);
        }
        if (with.contains("последнее")) {
            this.last = Math.min(with.getLong("последнее"), now2);
        }
    }

    private static boolean thing2(BlockState state) {
        return state.getBlock() instanceof BedBlock || state.getBlock() instanceof ChestBlock || state.getBlock() instanceof BarrelBlock || state.getBlock() instanceof DoorBlock;
    }

    private static HomeGuess.Score zones(List<HomeGuess.Score> nearby, BlockPos p) {
        for (HomeGuess.Score o : nearby) {
            if (!HomeEvents.inside(o, p)) continue;
            return o;
        }
        return null;
    }

    private static boolean inside(HomeGuess.Score o, BlockPos p) {
        return p.getY() >= o.zones().lower() && p.getY() < o.zones().top() && HomeGuess.inside(o.zones(), (double)p.getX() + 0.5, (double)p.getZ() + 0.5);
    }

    private static double[] middle(HomeGuess.Score o) {
        double cx = 0.0;
        double cz = 0.0;
        int n = o.zones().x().length;
        for (int i = 0; i < n; ++i) {
            cx += o.zones().x()[i] / (double)n;
            cz += o.zones().z()[i] / (double)n;
        }
        return new double[]{cx, cz};
    }

    static {
        Diary.category2(SETTLES, Diary.Category.IMPRESSIONS);
        Diary.category2(ALMOST_HOME, Diary.Category.IMPRESSIONS);
        Diary.category2(BECAME_HOME, Diary.Category.IMPRESSIONS);
    }

    public static enum Manner {
        BUILDING("строит сам"),
        CAVE("пещера"),
        FOREIGN("чужой дом");

        public final String word2;

        private Manner(String word2) {
            this.word2 = word2;
        }
    }

    public static enum Entry {
        BEGAN(Lines.HOME_BEGAN),
        ALMOST(Lines.HOME_ALMOST),
        HOME(Lines.HOME_BECAME);

        public final Identifier file;

        private Entry(Identifier file) {
            this.file = file;
        }
    }

    private record Awaits(Entry entry, Set<String> mark2, Zones.Zone zones, Place place3) {
    }

    private static final class Place {
        final double x;
        final double z;
        final Set<String> mark2;
        final boolean[] placed = new boolean[Entry.values().length];
        final long[] willSay = new long[Entry.values().length];
        final Map<Long, Integer> inspects = new HashMap<Long, Integer>();
        long deferred2 = -4611686018427387904L;
        HomeGuess.Tier tier;
        Lines.Phrase ready;
        Entry readyEntry;

        Place(double x, double z, Set<String> mark2) {
            this.x = x;
            this.z = z;
            this.mark2 = mark2;
            Arrays.fill(this.willSay, -1L);
        }

        Entry next(long now2) {
            for (Entry p : Entry.values()) {
                int i = p.ordinal();
                if (!this.placed[i]) {
                    return null;
                }
                if (this.willSay[i] >= 0L) continue;
                return i > 0 && now2 - this.willSay[i - 1] < 6000L ? null : p;
            }
            return null;
        }
    }

    public static final class Said {
        private final Lines.Phrase phrase;
        private final List<Thing> thing;
        private final Place place3;
        private final Entry entry;

        private Said(Lines.Phrase phrase, List<Thing> thing, Place place3, Entry entry) {
            this.phrase = phrase;
            this.thing = thing;
            this.place3 = place3;
            this.entry = entry;
        }

        public void unsaid(long now2) {
            this.place3.willSay[this.entry.ordinal()] = -1L;
            this.place3.ready = this.phrase;
            this.place3.readyEntry = this.entry;
            this.place3.deferred2 = now2;
        }

        public Lines.Phrase phrase() {
            return this.phrase;
        }

        public List<Thing> thing() {
            return this.thing;
        }

        public void inspects(Thing thing2) {
            for (long cell : thing2.cell2()) {
                this.place3.inspects.put(cell, thing2.sign());
            }
        }
    }

    public record Thing(Vec3d where, long[] cell2, int sign) {
    }
}

