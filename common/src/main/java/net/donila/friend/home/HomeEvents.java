package net.donila.friend.home;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.Map.Entry;
import net.donila.friend.McFriend;
import net.donila.friend.diary.Diary;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.talk.Lines;
import net.minecraft.core.BlockPos;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BarrelBlock;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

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
    private final List<HomeEvents.Place> place2 = new ArrayList<>();
    private final List<double[]> higher = new ArrayList<>();
    private final List<double[]> home = new ArrayList<>();
    private long last = -4611686018427387904L;
    private HomeEvents.Awaits wait2;
    private HomeEvents.Entry entry;
    private HomeEvents.Manner was;
    private Set<String> mark2 = Set.of();
    private String last2;
    private HomeEvents.Said sounded;
    static final String OWN_IN_VILLAGE = "свой в деревне";
    static final int BY_VILLAGE = 16;

    public HomeEvents.Manner was() {
        return this.was;
    }

    public HomeEvents.Entry entry() {
        return this.entry;
    }

    public Set<String> mark2() {
        return this.mark2;
    }

    public boolean wait2() {
        return this.wait2 != null;
    }

    public boolean youAtBuilding(Player you) {
        return this.wait2 != null && you != null && by(this.wait2.zones(), you);
    }

    private static boolean by(Zones.Zone z2, Player you) {
        return you.getY() >= z2.lower() - 3 && you.getY() <= z2.top() + 3 && HomeGuess.nearby(z2, you.getX(), you.getZ(), 3);
    }

    public Zones.Zone zones() {
        return this.wait2 == null ? null : this.wait2.zones();
    }

    public boolean youInHome(Player you) {
        if (this.wait2 != null && you != null) {
            Zones.Zone z2 = this.wait2.zones();
            return you.getY() >= z2.lower() - 1 && you.getY() <= z2.top() + 1 && HomeGuess.inside(z2, you.getX(), you.getZ());
        } else {
            return false;
        }
    }

    public boolean deferred(long now2) {
        return this.wait2 != null && now2 - this.wait2.place3().deferred2 < 1200L;
    }

    public void deferred3(long now2) {
        if (this.wait2 != null) {
            this.wait2.place3().deferred2 = now2;
        }
    }

    public HomeEvents.Said atReady(BoryaEntity who) {
        if (this.wait2 == null) {
            return null;
        }

        HomeEvents.Awaits emph = this.wait2;
        Lines.Phrase phrase = phrase(who, emph);
        List<HomeEvents.Thing> thing = phrase.onPrepThing() ? newThing(who.level(), emph.zones(), emph.place3(), who.getEyePosition()) : List.of();
        return new HomeEvents.Said(phrase, thing, emph.place3(), emph.entry());
    }

    public String ready() {
        return this.wait2 != null && this.wait2.place3().ready != null && this.wait2.place3().readyEntry == this.wait2.entry()
            ? this.wait2.place3().ready.text()
            : null;
    }

    public String saidLast() {
        return this.last2;
    }

    public void say(HomeEvents.Said said) {
        this.sounded = said;
    }

    public void finishedSaying() {
        this.sounded = null;
    }

    public int newThing2(Level level) {
        return this.wait2 == null ? -1 : newThing(level, this.wait2.zones(), this.wait2.place3(), Vec3.ZERO).size();
    }

    private static Lines.Phrase phrase(BoryaEntity who, HomeEvents.Awaits emph) {
        HomeEvents.Place m = emph.place3();
        if (m.ready == null || m.readyEntry != emph.entry()) {
            m.ready = emph.entry() == HomeEvents.Entry.BEGAN && emph.mark2().contains("свой в деревне")
                ? Lines.aboutIt(emph.entry().file, who, who.met(), who.getRandom(), emph.mark2(), Set.of("свой в деревне"))
                : Lines.aboutIt(emph.entry().file, who, who.met(), who.getRandom(), emph.mark2());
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

    public void check(BoryaEntity who, ServerPlayer player, List<HomeGuess.Score> nearby) {
        ServerLevel world3 = player.serverLevel();
        long now2 = world3.getGameTime();
        List<double[]> past = new ArrayList<>(this.higher);
        List<double[]> wereHome = new ArrayList<>(this.home);
        this.higher.clear();
        this.home.clear();

        for (HomeGuess.Score o : nearby) {
            if (o.chance() >= 0.65) {
                this.higher.add(middle(o));
            }

            if (this.tier(o) == HomeGuess.Tier.HOME) {
                this.home.add(middle(o));
            }
        }

        if (!this.entryFirst(who, world3, nearby, now2)) {
            this.entrySecond(who, world3, nearby, past, now2);
            this.entryThird(who, world3, nearby, wereHome, now2);
        }

        this.inQueue(player, nearby, now2);
    }

    private boolean entryFirst(BoryaEntity who, ServerLevel world3, List<HomeGuess.Score> nearby, long now2) {
        if (now2 - this.last < 12000L) {
            return false;
        }

        List<BlockPos> fresh = Placed.of(world3).fresh(who.blockPosition(), 32, now2 - 2400L);
        if (fresh.isEmpty()) {
            return false;
        }

        Iterator var7 = fresh.iterator();

        BlockState state;
        HomeGuess.Score o;
        float foreign;
        float nature;
        Structures.Building building2;
        HomeEvents.Manner how;
        Set<String> mark2;
        while (true) {
            if (!var7.hasNext()) {
                for (HomeGuess.Score objectValue : nearby) {
                    if (this.place3(objectValue) == null && !otherHome(who, objectValue)) {
                        int fresh2 = 0;

                        for (BlockPos p : fresh) {
                            if (inside(objectValue, p)) {
                                fresh2++;
                            }
                        }

                        if (fresh2 >= 20 && fresh2 * 2 >= objectValue.zones().cell2()) {
                            this.event(
                                who,
                                objectValue,
                                HomeEvents.Manner.BUILDING,
                                own(world3, objectValue),
                                now2,
                                String.format(Locale.ROOT, "%d свежих из %d", fresh2, objectValue.zones().cell2())
                            );
                            return true;
                        }
                    }
                }

                return false;
            }

            BlockPos p = (BlockPos)var7.next();
            state = world3.getBlockState(p);
            if (thing2(state)) {
                o = zones(nearby, p);
                if (o != null
                    && o.exists(HomeGuess.Clue.BOX)
                    && !(o.chance() < 0.35)
                    && !(o.features().nature() < 0.5F)
                    && this.place3(o) == null
                    && !otherHome(who, o)) {
                    foreign = o.features().foreign();
                    nature = o.features().nature() - foreign;
                    building2 = Structures.which(world3, p);
                    mark2 = new LinkedHashSet<>();
                    if (building2 != null) {
                        how = HomeEvents.Manner.FOREIGN;
                        mark2.addAll(building2.mark2());
                        break;
                    }

                    if (nature >= 0.5F) {
                        how = HomeEvents.Manner.CAVE;
                        break;
                    }

                    if (foreign >= 0.5F) {
                        how = HomeEvents.Manner.FOREIGN;
                        mark2.add("чужая постройка");
                        break;
                    }
                }
            }
        }

        this.event(
            who,
            o,
            how,
            mark2,
            now2,
            String.format(
                Locale.ROOT,
                "поставил %s%s; стены: природа %.0f%%, чужое %.0f%%",
                state.getBlock().getName().getString(),
                building2 != null && !building2.parts2().isEmpty() ? "; часть " + building2.parts2() : "",
                nature * 100.0F,
                foreign * 100.0F
            )
        );
        return true;
    }

    private void entrySecond(BoryaEntity who, ServerLevel world3, List<HomeGuess.Score> nearby, List<double[]> past, long now2) {
        for (HomeGuess.Score o : nearby) {
            if (!(o.chance() < 0.65) && hold(past, o) && !otherHome(who, o)) {
                HomeEvents.Place m = this.place3(o);
                if (m == null) {
                    if (now2 - this.last < 12000L) {
                        continue;
                    }

                    Set<String> building2 = new LinkedHashSet<>();
                    HomeEvents.Manner how = howArranged(world3, o, building2);
                    m = this.event(
                        who, o, how, building2, now2, String.format(Locale.ROOT, "место уже %.0f%%, а пункт 1 про него не звучал", o.chance() * 100.0)
                    );
                }

                if (!m.placed[HomeEvents.Entry.ALMOST.ordinal()]) {
                    m.placed[HomeEvents.Entry.ALMOST.ordinal()] = true;
                    Set<String> mark2 = new LinkedHashSet<>(m.mark2);
                    mark2.add(o.tier().word2);
                    this.mark2 = Collections.unmodifiableSet(mark2);
                    who.diary()
                        .write(
                            now2,
                            "дом почти",
                            String.join(", ", mark2),
                            "",
                            1,
                            "",
                            String.format(Locale.ROOT, "%.0f%%, у %.0f %.0f", o.chance() * 100.0, m.x, m.z)
                        );
                    return;
                }
            }
        }
    }

    private void entryThird(BoryaEntity who, ServerLevel world3, List<HomeGuess.Score> nearby, List<double[]> wereHome, long now2) {
        for (HomeGuess.Score o : nearby) {
            if (hold(this.home, o) && hold(wereHome, o) && !otherHome(who, o)) {
                HomeEvents.Place m = this.place3(o);
                if (m == null) {
                    if (now2 - this.last < 12000L) {
                        continue;
                    }

                    Set<String> building2 = new LinkedHashSet<>();
                    HomeEvents.Manner how = howArranged(world3, o, building2);
                    m = this.event(
                        who,
                        o,
                        how,
                        building2,
                        now2,
                        String.format(Locale.ROOT, "место уже дом, %.0f%%, а пункт 1 про него не звучал", o.chance() * 100.0)
                    );
                }

                if (!m.placed[HomeEvents.Entry.HOME.ordinal()]) {
                    Set<String> mark2 = new LinkedHashSet<>(m.mark2);
                    mark2.add(o.tier().word2);
                    String where = String.format(Locale.ROOT, "%.0f%%, у %.0f %.0f", o.chance() * 100.0, m.x, m.z);
                    if (!m.placed[HomeEvents.Entry.ALMOST.ordinal()]) {
                        m.placed[HomeEvents.Entry.ALMOST.ordinal()] = true;
                        who.diary().write(now2, "дом почти", String.join(", ", mark2), "", 1, "", where + ", вместе с пунктом 3");
                    }

                    m.placed[HomeEvents.Entry.HOME.ordinal()] = true;
                    this.mark2 = Collections.unmodifiableSet(mark2);
                    who.diary().write(now2, "дом стал", String.join(", ", mark2), "", 1, "", where);
                    return;
                }
            }
        }
    }

    private HomeGuess.Tier tier(HomeGuess.Score o) {
        HomeEvents.Place m = this.place3(o);
        if (m == null) {
            return o.tier();
        }

        m.tier = HomeGuess.tier(o.chance(), m.tier);
        return m.tier;
    }

    private static boolean hold(List<double[]> past, HomeGuess.Score o) {
        double[] with = middle(o);

        for (double[] was : past) {
            if (Math.hypot(was[0] - with[0], was[1] - with[1]) <= 4.0 || HomeGuess.inside(o.zones(), was[0], was[1])) {
                return true;
            }
        }

        return false;
    }

    private static Set<String> own(ServerLevel world3, HomeGuess.Score o) {
        Set<String> mark2 = new LinkedHashSet<>();
        double[] with = middle(o);
        BlockPos where = BlockPos.containing(with[0], o.zones().lower(), with[1]);
        Structures.Building games = Structures.which(world3, where);
        if (games != null && games.mark2().contains("деревня") || world3.isVillage(where) || Structures.byVillage(world3, where, 16)) {
            mark2.add("свой в деревне");
        }

        return mark2;
    }

    private static HomeEvents.Manner howArranged(ServerLevel world3, HomeGuess.Score o, Set<String> building2) {
        double[] with = middle(o);
        Structures.Building games = Structures.which(world3, BlockPos.containing(with[0], o.zones().lower(), with[1]));
        if (games != null) {
            if (o.features().nature() < 0.5F) {
                building2.addAll(own(world3, o));
                return HomeEvents.Manner.BUILDING;
            } else {
                building2.addAll(games.mark2());
                return HomeEvents.Manner.FOREIGN;
            }
        } else {
            float foreign = o.features().foreign();
            if (o.features().nature() - foreign >= 0.5F) {
                return HomeEvents.Manner.CAVE;
            } else if (foreign >= 0.5F) {
                building2.add("чужая постройка");
                return HomeEvents.Manner.FOREIGN;
            } else {
                return HomeEvents.Manner.BUILDING;
            }
        }
    }

    private void inQueue(ServerPlayer player, List<HomeGuess.Score> nearby, long now2) {
        HomeGuess.Score choice = null;
        HomeEvents.Place place3 = null;
        HomeEvents.Entry which2 = null;
        boolean thereYou = false;

        for (HomeGuess.Score o : nearby) {
            HomeEvents.Place m = this.place3(o);
            HomeEvents.Entry p = m == null ? null : m.next(now2);
            if (p != null) {
                boolean you = by(o.zones(), player);
                if (choice == null || you && !thereYou) {
                    choice = o;
                    place3 = m;
                    which2 = p;
                    thereYou = you;
                }
            }
        }

        if (choice != null) {
            if (this.wait2 == null || this.wait2.place3() == place3 || thereYou && !this.youAtBuilding(player)) {
                Set<String> mark2 = new LinkedHashSet<>(place3.mark2);
                if (place3.mark2.contains(HomeEvents.Manner.FOREIGN.word2) && choice.features().nature() < 0.5F) {
                    mark2 = new LinkedHashSet<>();
                    mark2.add(HomeEvents.Manner.BUILDING.word2);
                    mark2.addAll(own(player.serverLevel(), choice));
                }

                mark2.add(choice.tier().word2);
                this.wait2 = new HomeEvents.Awaits(which2, Collections.unmodifiableSet(mark2), choice.zones(), place3);
                this.entry = which2;
            }
        }
    }

    public HomeEvents.Said sayYouDat(BoryaEntity who, Object whose) {
        if (this.wait2 == null) {
            return null;
        }

        HomeEvents.Awaits emph = this.wait2;
        this.wait2 = null;
        emph.place3().willSay[emph.entry().ordinal()] = who.level().getGameTime();
        Lines.Phrase phrase = phrase(who, emph);
        emph.place3().ready = null;
        emph.place3().readyEntry = null;
        List<HomeEvents.Thing> thing = phrase.onPrepThing() ? newThing(who.level(), emph.zones(), emph.place3(), who.getEyePosition()) : List.of();
        McFriend.LOGGER
            .info(
                "Боря: дом — {}{} — {}{}",
                new Object[]{
                    String.join(", ", emph.mark2()),
                    emph.entry() == HomeEvents.Entry.ALMOST ? " (почти дом)" : (emph.entry() == HomeEvents.Entry.HOME ? " (стало домом)" : ""),
                    phrase.piece2().isEmpty() ? "реплики нет, молчит" : "«" + phrase.text() + "»",
                    phrase.onPrepThing() ? "; новых вещей " + thing.size() : ""
                }
            );
        who.bubble().sayWithFaceSkin(phrase, whose);
        this.last2 = phrase.text();
        return new HomeEvents.Said(phrase, thing, emph.place3(), emph.entry());
    }

    private HomeEvents.Place event(BoryaEntity who, HomeGuess.Score o, HomeEvents.Manner how, Set<String> building2, long now2, String whySo) {
        Set<String> own = new LinkedHashSet<>();
        own.add(how.word2);
        own.addAll(building2);
        Set<String> mark2 = new LinkedHashSet<>(own);
        mark2.add(o.tier().word2);
        double[] middle = middle(o);
        HomeEvents.Place m = new HomeEvents.Place(middle[0], middle[1], Collections.unmodifiableSet(own));
        m.placed[HomeEvents.Entry.BEGAN.ordinal()] = true;
        m.tier = o.tier();
        this.place2.add(m);
        this.last = now2;
        this.was = how;
        this.mark2 = Collections.unmodifiableSet(mark2);
        who.diary()
            .write(
                now2,
                "дом обустраивает",
                String.join(", ", mark2),
                "",
                1,
                "",
                String.format(Locale.ROOT, "%s, у %.0f %.0f", whySo, middle[0], middle[1])
            );
        return m;
    }

    private HomeEvents.Place place3(HomeGuess.Score o) {
        double[] with = middle(o);

        for (HomeEvents.Place m : this.place2) {
            if (Math.hypot(m.x - with[0], m.z - with[1]) <= 4.0 || HomeGuess.inside(o.zones(), m.x, m.z)) {
                return m;
            }
        }

        return null;
    }

    private static boolean otherHome(BoryaEntity who, HomeGuess.Score o) {
        HomeMemory.Home home = who.home().home();
        if (home == null) {
            return false;
        }

        double[] with = middle(o);
        return Math.hypot(home.x() - with[0], home.z() - with[1]) > 4.0 && !HomeGuess.inside(o.zones(), home.x(), home.z());
    }

    private static List<HomeEvents.Thing> newThing(Level level, Zones.Zone z2, HomeEvents.Place place3, Vec3 eye2) {
        if (!(level instanceof ServerLevel world3)) {
            return List.of();
        } else {
            Placed mark = Placed.of(world3);
            LinkedHashMap<Long, BlockState> cell2 = new LinkedHashMap<>();
            double x0 = Double.MAX_VALUE;
            double x1 = -Double.MAX_VALUE;
            double z0 = Double.MAX_VALUE;
            double z1 = -Double.MAX_VALUE;

            for (int p = 0; p < z2.x().length; p++) {
                x0 = Math.min(x0, z2.x()[p]);
                x1 = Math.max(x1, z2.x()[p]);
                z0 = Math.min(z0, z2.z()[p]);
                z1 = Math.max(z1, z2.z()[p]);
            }

            MutableBlockPos p = new MutableBlockPos();
            int xEnd = (int) Math.ceil(x1);
            int zEnd = (int) Math.ceil(z1);

            for (int y = z2.lower(); y < z2.top(); y++) {
                for (int x = (int)Math.floor(x0); x < xEnd; x++) {
                    for (int z = (int)Math.floor(z0); z < zEnd; z++) {
                        if (HomeGuess.inside(z2, x + 0.5, z + 0.5)) {
                            p.set(x, y, z);
                            if (mark.exists(p)) {
                                BlockState s = world3.getBlockState(p);
                                if (forInspects(s)) {
                                    cell2.put(p.asLong(), s);
                                }
                            }
                        }
                    }
                }
            }

            List<HomeEvents.Thing> thing = new ArrayList<>();
            Set<Long> take = new HashSet<>();

            for (java.util.Map.Entry<Long, BlockState> toward : cell2.entrySet()) {
                if (take.add(toward.getKey())) {
                    Block block = toward.getValue().getBlock();
                    List<Long> own2 = new ArrayList<>();
                    ArrayDeque<Long> queue = new ArrayDeque<>();
                    own2.add(toward.getKey());
                    queue.add(toward.getKey());

                    while (!queue.isEmpty()) {
                        BlockPos there = BlockPos.of(queue.poll());

                        for (Direction sides : Direction.values()) {
                            long nearby = there.relative(sides).asLong();
                            BlockState there2 = (BlockState)cell2.get(nearby);
                            if (there2 != null && there2.getBlock() == block && take.add(nearby)) {
                                own2.add(nearby);
                                queue.add(nearby);
                            }
                        }
                    }

                    int sign = sign(block);
                    long[] where = new long[own2.size()];
                    double sx = 0.0;
                    double sy = 0.0;
                    double sz = 0.0;
                    boolean newName = false;

                    for (int i = 0; i < where.length; i++) {
                        where[i] = own2.get(i);
                        BlockPos cell = BlockPos.of(where[i]);
                        sx += cell.getX() + 0.5;
                        sy += cell.getY() + 0.5;
                        sz += cell.getZ() + 0.5;
                        Integer wasThere = place3.inspects.get(where[i]);
                        newName |= wasThere == null || wasThere != sign;
                    }

                    if (newName) {
                        thing.add(new HomeEvents.Thing(new Vec3(sx / where.length, sy / where.length, sz / where.length), where, sign));
                    }
                }
            }

            thing.sort(Comparator.comparingDouble(in -> in.where().distanceToSqr(eye2)));
            return thing;
        }
    }

    private static boolean forInspects(BlockState s) {
        return s.is(BlockTags.WOOL_CARPETS) ? false : HomeGuess.furniture(s) || s.getBlock() instanceof DoorBlock || s.getLightEmission() > 0;
    }

    private static int sign(Block block) {
        return BuiltInRegistries.BLOCK.getKey(block).toString().hashCode();
    }

    public void save(CompoundTag tag) {
        CompoundTag with = new CompoundTag();
        ListTag list2 = new ListTag();

        for (HomeEvents.Place m : this.place2) {
            CompoundTag point = new CompoundTag();
            point.putDouble("x", m.x);
            point.putDouble("z", m.z);
            ListTag mark2 = new ListTag();

            for (String mark : m.mark2) {
                mark2.add(StringTag.valueOf(mark));
            }

            point.put("метки", mark2);
            byte[] placed = new byte[m.placed.length];

            for (int i = 0; i < placed.length; i++) {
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

            for (java.util.Map.Entry<Long, Integer> o : m.inspects.entrySet()) {
                cell2[k] = o.getKey();
                sign[k] = o.getValue();
                k++;
            }

            point.putLongArray("осмотрено", cell2);
            point.putIntArray("знаки", sign);
            point.putLong("отложено", m.deferred2);
            point.putByte("ступень", (byte)(m.tier == null ? -1 : m.tier.ordinal()));
            list2.add(point);
        }

        with.put("места", list2);
        with.putLong("последнее", this.last);
        tag.put("СобытияДома", with);
    }

    public void load(CompoundTag tag, long now2) {
        this.place2.clear();
        this.higher.clear();
        this.home.clear();
        this.wait2 = null;
        this.sounded = null;
        this.last = -4611686018427387904L;
        if (tag.contains("СобытияДома")) {
            CompoundTag with = tag.getCompound("СобытияДома");
            ListTag previous = with.getList("объявлено", 10);

            for (int i = 0; i < previous.size(); i++) {
                CompoundTag point = previous.getCompound(i);
                HomeEvents.Place m = new HomeEvents.Place(point.getDouble("x"), point.getDouble("z"), Set.of());
                m.placed[HomeEvents.Entry.BEGAN.ordinal()] = true;
                m.willSay[HomeEvents.Entry.BEGAN.ordinal()] = now2;
                this.place2.add(m);
            }

            ListTag list2 = with.getList("места", 10);

            for (int i = 0; i < list2.size(); i++) {
                CompoundTag point = list2.getCompound(i);
                ListTag mark2 = point.getList("метки", 8);
                Set<String> own = new LinkedHashSet<>();

                for (int k = 0; k < mark2.size(); k++) {
                    own.add(mark2.getString(k));
                }

                HomeEvents.Place m = new HomeEvents.Place(point.getDouble("x"), point.getDouble("z"), Collections.unmodifiableSet(own));
                if (!point.contains("положен")) {
                    long whenName = point.getLong("первыйДосказан");
                    m.placed[HomeEvents.Entry.BEGAN.ordinal()] = true;
                    m.willSay[HomeEvents.Entry.BEGAN.ordinal()] = whenName < 0L ? -1L : Math.min(whenName, now2);
                    if (point.getBoolean("почти")) {
                        m.placed[HomeEvents.Entry.ALMOST.ordinal()] = true;
                        m.willSay[HomeEvents.Entry.ALMOST.ordinal()] = now2;
                    }
                } else {
                    byte[] placed = point.getByteArray("положен");
                    long[] willSay = point.getLongArray("сказан");

                    for (int k = 0; k < m.placed.length; k++) {
                        m.placed[k] = k < placed.length && placed[k] != 0;
                        m.willSay[k] = k < willSay.length && willSay[k] >= 0L ? Math.min(willSay[k], now2) : -1L;
                    }

                    long[] cell2 = point.getLongArray("осмотрено");
                    int[] sign = point.getIntArray("знаки");

                    for (int k = 0; k < cell2.length && k < sign.length; k++) {
                        m.inspects.put(cell2[k], sign[k]);
                    }

                    if (point.contains("отложено")) {
                        m.deferred2 = Math.min(point.getLong("отложено"), now2);
                    }

                    int tier = point.contains("ступень") ? point.getByte("ступень") : -1;
                    if (tier >= 0 && tier < HomeGuess.Tier.values().length) {
                        m.tier = HomeGuess.Tier.values()[tier];
                    }
                }

                this.place2.add(m);
            }

            if (with.contains("последнее")) {
                this.last = Math.min(with.getLong("последнее"), now2);
            }
        }
    }

    private static boolean thing2(BlockState state) {
        return state.getBlock() instanceof BedBlock
            || state.getBlock() instanceof ChestBlock
            || state.getBlock() instanceof BarrelBlock
            || state.getBlock() instanceof DoorBlock;
    }

    private static HomeGuess.Score zones(List<HomeGuess.Score> nearby, BlockPos p) {
        for (HomeGuess.Score o : nearby) {
            if (inside(o, p)) {
                return o;
            }
        }

        return null;
    }

    private static boolean inside(HomeGuess.Score o, BlockPos p) {
        return p.getY() >= o.zones().lower() && p.getY() < o.zones().top() && HomeGuess.inside(o.zones(), p.getX() + 0.5, p.getZ() + 0.5);
    }

    private static double[] middle(HomeGuess.Score o) {
        double cx = 0.0;
        double cz = 0.0;
        int n = o.zones().x().length;

        for (int i = 0; i < n; i++) {
            cx += o.zones().x()[i] / n;
            cz += o.zones().z()[i] / n;
        }

        return new double[]{cx, cz};
    }

    static {
        Diary.category2("дом обустраивает", Diary.Category.IMPRESSIONS);
        Diary.category2("дом почти", Diary.Category.IMPRESSIONS);
        Diary.category2("дом стал", Diary.Category.IMPRESSIONS);
    }

    public record Thing(Vec3 where, long[] cell2, int sign) {
    }

    private record Awaits(HomeEvents.Entry entry, Set<String> mark2, Zones.Zone zones, HomeEvents.Place place3) {
    }

    public enum Manner {
        BUILDING("строит сам"),
        CAVE("пещера"),
        FOREIGN("чужой дом");

        public final String word2;

        Manner(String word2) {
            this.word2 = word2;
        }
    }

    private static final class Place {
        final double x;
        final double z;
        final Set<String> mark2;
        final boolean[] placed = new boolean[HomeEvents.Entry.values().length];
        final long[] willSay = new long[HomeEvents.Entry.values().length];
        final Map<Long, Integer> inspects = new HashMap<>();
        long deferred2 = -4611686018427387904L;
        HomeGuess.Tier tier;
        Lines.Phrase ready;
        HomeEvents.Entry readyEntry;

        Place(double x, double z, Set<String> mark2) {
            this.x = x;
            this.z = z;
            this.mark2 = mark2;
            Arrays.fill(this.willSay, -1L);
        }

        HomeEvents.Entry next(long now2) {
            for (HomeEvents.Entry p : HomeEvents.Entry.values()) {
                int i = p.ordinal();
                if (!this.placed[i]) {
                    return null;
                }

                if (this.willSay[i] < 0L) {
                    return i > 0 && now2 - this.willSay[i - 1] < 6000L ? null : p;
                }
            }

            return null;
        }
    }

    public enum Entry {
        BEGAN(Lines.HOME_BEGAN),
        ALMOST(Lines.HOME_ALMOST),
        HOME(Lines.HOME_BECAME);

        public final ResourceLocation file;

        Entry(ResourceLocation file) {
            this.file = file;
        }
    }

    public static final class Said {
        private final Lines.Phrase phrase;
        private final List<HomeEvents.Thing> thing;
        private final HomeEvents.Place place3;
        private final HomeEvents.Entry entry;

        private Said(Lines.Phrase phrase, List<HomeEvents.Thing> thing, HomeEvents.Place place3, HomeEvents.Entry entry) {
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

        public List<HomeEvents.Thing> thing() {
            return this.thing;
        }

        public void inspects(HomeEvents.Thing thing2) {
            for (long cell : thing2.cell2()) {
                this.place3.inspects.put(cell, thing2.sign());
            }
        }
    }
}
