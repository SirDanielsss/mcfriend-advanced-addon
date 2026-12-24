package net.donila.friend.home;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.UUID;
import net.donila.friend.diary.Diary;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.task.OtherWorld;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.IntArrayTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.level.block.AbstractFurnaceBlock;
import net.minecraft.world.level.block.BarrelBlock;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.state.BlockState;

public final class HomeMemory {
    public static final int EVERY = 200;
    private static final int RADIUS = 48;
    private static final int SAW = 44;
    private static final double PLAYER_FAR = 128.0;
    private static final double THAT_ONE_SAME = 3.0;
    public static final String FOUND = "дом нашёл";
    public static final String MOVE_HOUSE = "дом переезд";
    public static final String TIER = "дом ступень";
    private HomeMemory.Home home;
    private HomeMemory.Home wait2;
    private HomeMemory.Home temporaryHome;
    private BlockPos awaitingCamp;
    private int campEmpty;
    private final List<HomeMemory.OldHome> old = new ArrayList<>();
    private boolean manual;
    private int tick2;
    private double boryaX;
    private double boryaZ;
    private boolean hasPosition;
    private HomeMemory.Question question = HomeMemory.Question.NO;
    private HomeMemory.Home candidate;
    private long questionUntil = -1L;
    private double askedX = Double.NaN;
    private double askedZ = Double.NaN;
    private long nostalgiaUntil = -1L;
    private List<HomeGuess.Score> last = List.of();
    private ServerPlayer player;
    static final double OTHER_BEHIND = 0.5;
    static final int NIGHTS_IN_A_ROW = 2;
    static final long NOT_WAS = 72000L;
    static final double WAS_BY = 16.0;
    private static final double CAMP_RADIUS = 96.0;
    private static final double CAMP_DISTANCE_FROM_HOME = 80.0;
    private static final double OLD_HOME_RADIUS = 20.0;
    private static final float CAMP_HALF_WIDTH = 14.0F;
    private static final int MAX_OLD_HOMES = 8;
    private static final String[] OLD_HOME_LINES = new String[]{
        "О, наш старый дом…",
        "Помнишь, как мы тут жили?",
        "Зашли проведать старый дом?",
        "Старая база. Сколько тут всего было…"
    };
    private int nights;
    private double otherX;
    private double otherZ;
    private long day = -1L;

    public HomeMemory.Home home() {
        if (this.temporaryHome != null) {
            if (this.home == null) {
                return this.temporaryHome;
            }
            if (this.hasPosition) {
                double campDistance = Math.hypot(this.boryaX - this.temporaryHome.x(), this.boryaZ - this.temporaryHome.z());
                double homeDistance = Math.hypot(this.boryaX - this.home.x(), this.boryaZ - this.home.z());
                if (campDistance <= CAMP_RADIUS && campDistance < homeDistance) {
                    return this.temporaryHome;
                }
            }
        }
        return this.home;
    }

    public HomeMemory.Home primaryHome() {
        return this.home;
    }

    public HomeMemory.Home temporaryHome() {
        return this.temporaryHome;
    }

    public List<HomeMemory.OldHome> old() {
        return this.old;
    }

    public boolean manual() {
        return this.manual;
    }

    public HomeMemory.Question question(long now2) {
        if (this.question != HomeMemory.Question.NO && now2 >= this.questionUntil) {
            this.question = HomeMemory.Question.NO;
            this.candidate = null;
        }
        return this.question;
    }

    public void answerQuestion(BoryaEntity who, boolean isHome, long now2) {
        HomeMemory.Question type = this.question(now2);
        HomeMemory.Home place3 = this.candidate;
        this.question = HomeMemory.Question.NO;
        this.candidate = null;
        this.questionUntil = -1L;
        if (type == HomeMemory.Question.NO || place3 == null) {
            return;
        }

        if (isHome) {
            HomeMemory.Home asPrimary = new HomeMemory.Home(
                place3.x(),
                place3.z(),
                place3.lower(),
                place3.top(),
                place3.cornerX(),
                place3.cornerZ(),
                HomeGuess.Tier.HOME,
                1.0,
                place3.spendsNight(),
                place3.with(),
                place3.whose()
            );
            this.assignManually(who, asPrimary, now2);
            if (type == HomeMemory.Question.MOVE_HOUSE) {
                who.bubble().say2("Понял, переезжаем! Старый дом вычеркнул, теперь живём тут.");
            } else {
                who.bubble().say2("Как так? Ни стен, ни крыши... Но раз насовсем — значит наш дом!");
            }
        } else {
            this.temporaryHome = place3;
            who.bubble().say2(
                type == HomeMemory.Question.MOVE_HOUSE
                    ? "Ага, понял. Просто времянка, главный дом не трогаю."
                    : "Ладно, понял. Просто перекантуемся тут."
            );
        }
    }

    public void setDown2(HomeMemory.Home home) {
        this.home = home;
        this.wait2 = null;
        this.manual = false;
    }

    public void assignManually(BoryaEntity who, HomeMemory.Home home, long now2) {
        HomeMemory.Home was = this.home;
        if (was != null && home != null && Math.hypot(was.x() - home.x(), was.z() - home.z()) > 16.0) {
            this.archiveHome(was, now2);
        }
        this.home = home;
        this.wait2 = null;
        this.manual = true;
        this.nights = 0;
        this.question = HomeMemory.Question.NO;
        this.candidate = null;
        if (this.temporaryHome != null && home != null && Math.hypot(this.temporaryHome.x() - home.x(), this.temporaryHome.z() - home.z()) <= 20.0) {
            this.temporaryHome = null;
        }
        this.removeOldHome(home);
        this.written2(who, was, home, now2);
    }

    public void forgets() {
        this.home = null;
        this.wait2 = null;
        this.temporaryHome = null;
        this.awaitingCamp = null;
        this.campEmpty = 0;
        this.old.clear();
        this.manual = false;
        this.nights = 0;
        this.question = HomeMemory.Question.NO;
        this.candidate = null;
    }

    public List<HomeGuess.Score> last() {
        return this.last;
    }

    public ServerPlayer player() {
        return this.player;
    }

    public boolean tick(BoryaEntity who) {
        this.boryaX = who.getX();
        this.boryaZ = who.getZ();
        this.hasPosition = true;
        if (who.level() instanceof ServerLevel world3) {
            this.question(world3.getGameTime());
            if (++this.tick2 >= 200) {
                this.tick2 = 0;
                if (world3.getNearestPlayer(who.getX(), who.getY(), who.getZ(), 128.0, EntitySelector.NO_SPECTATORS) instanceof ServerPlayer player
                    && player.isAlive()) {
                    this.check(who, player);
                    return true;
                } else {
                    return false;
                }
            }
        }
        return false;
    }

    public void check(BoryaEntity who, ServerPlayer player) {
        ServerLevel world3 = player.serverLevel();
        if (!OtherWorld.top(world3)) {
            return;
        }
        long now2 = world3.getGameTime();
        List<HomeGuess.Score> allNearby = HomeGuess.rate(world3, player.blockPosition(), 48, player);
        List<HomeGuess.Score> nearby = new ArrayList<>();
        for (HomeGuess.Score o : allNearby) {
            if (!this.inOldHome(o)) {
                nearby.add(o);
            }
        }
        this.last = allNearby;
        this.player = player;
        this.nights2(player, nearby);
        HomeMemory.Home suggested = this.offer(player, nearby, now2);
        if (one(suggested, this.home)) {
            this.home = suggested;
            this.wait2 = null;
        } else if (this.wait2 != null && one(suggested, this.wait2)) {
            HomeMemory.Home was = this.home;
            this.written2(who, was, suggested, now2);
            if (was != null && suggested != null && !was.thereSame(suggested)) {
                if (Math.hypot(was.x() - suggested.x(), was.z() - suggested.z()) > 16.0) {
                    this.archiveHome(was, now2);
                }
                this.nights = 0;
            }

            this.home = suggested;
            this.wait2 = null;
            if (this.home != null && this.temporaryHome != null && Math.hypot(this.temporaryHome.x() - this.home.x(), this.temporaryHome.z() - this.home.z()) <= 20.0) {
                this.temporaryHome = null;
                who.bubble().say2("Ого, достроились! Ну всё, теперь это наш настоящий дом.");
            }
        } else {
            this.wait2 = suggested;
        }

        this.checkRelocation(who, player, nearby, now2);
        this.checkCamp(who, player, nearby, now2);
        this.checkOldHome(who, player, now2);
    }

    private HomeMemory.Home offer(ServerPlayer player, List<HomeGuess.Score> nearby, long now2) {
        if (this.manual && this.home != null) {
            if (this.saw22(this.home, player)) {
                for (HomeGuess.Score o : nearby) {
                    if (o.exists(HomeGuess.Clue.BOX)
                        && o.tier().ordinal() >= HomeGuess.Tier.ALMOST_HOME.ordinal()
                        && this.thatOne(this.home, o)) {
                        return new HomeMemory.Home(
                            this.home.x(),
                            this.home.z(),
                            o.zones().lower(),
                            o.zones().top(),
                            toFloats(o.zones().x()),
                            toFloats(o.zones().z()),
                            HomeGuess.Tier.HOME,
                            1.0,
                            o.exists(HomeGuess.Clue.SPENDS_NIGHT) || this.home.spendsNight(),
                            this.home.with(),
                            this.home.whose()
                        );
                    }
                }

                BlockPos center = BlockPos.containing(this.home.x(), this.home.lower() + 2, this.home.z());
                HomeMemory.Home updated = clusterArea(
                    player.serverLevel(), center, this.home.whose(), this.home.with(), HomeGuess.Tier.HOME, 1.0
                );
                return new HomeMemory.Home(
                    this.home.x(),
                    this.home.z(),
                    Math.min(this.home.lower(), updated.lower()),
                    Math.max(this.home.top(), updated.top()),
                    updated.cornerX(),
                    updated.cornerZ(),
                    HomeGuess.Tier.HOME,
                    1.0,
                    this.home.spendsNight(),
                    this.home.with(),
                    this.home.whose()
                );
            }

            return this.home;
        }

        if (this.home != null && this.nights >= 2 && this.notWas(player, now2)) {
            HomeGuess.Score newName = nearby.isEmpty() ? null : nearby.get(0);
            if (newName != null && newName.tier().ordinal() >= HomeGuess.Tier.ALMOST_HOME.ordinal() && !this.thatOne(this.home, newName)) {
                return this.howHome(newName, player, now2);
            }
        }

        if (this.home == null) {
            for (HomeGuess.Score o : nearby) {
                if (o.exists(HomeGuess.Clue.SPENDS_NIGHT) && o.exists(HomeGuess.Clue.BOX)) {
                    return this.howHome(o, player, now2);
                }
            }
        }

        boolean saw22 = this.home != null && this.saw22(this.home, player);
        BlockPos bed = player.getRespawnDimension() == player.serverLevel().dimension() ? player.getRespawnPosition() : null;
        if (this.home != null && !saw22 && bed != null && Math.hypot(bed.getX() + 0.5 - this.home.x(), bed.getZ() + 0.5 - this.home.z()) <= 9.0) {
            return this.home;
        }

        HomeMemory.Home current = this.home;
        if (saw22) {
            HomeGuess.Score found = null;

            for (HomeGuess.Score o : nearby) {
                if (this.thatOne(this.home, o)) {
                    found = o;
                    break;
                }
            }

            current = found != null
                ? this.howHome(found, player, now2)
                : new HomeMemory.Home(
                    this.home.x(),
                    this.home.z(),
                    this.home.lower(),
                    this.home.top(),
                    this.home.cornerX(),
                    this.home.cornerZ(),
                    HomeGuess.Tier.BUILDING,
                    0.0,
                    false,
                    this.home.with(),
                    this.home.whose()
                );
        }

        HomeGuess.Score best2 = nearby.isEmpty() ? null : nearby.get(0);
        return best2 == null
                || best2.tier().ordinal() < HomeGuess.Tier.ALMOST_HOME.ordinal()
                || current != null && (this.thatOne(current, best2) || !(best2.chance() * 0.5 > current.chance() + 0.05))
            ? current
            : this.howHome(best2, player, now2);
    }

    private void nights2(ServerPlayer player, List<HomeGuess.Score> nearby) {
        long day = player.serverLevel().getDayTime() / 24000L;
        if (this.day < 0L || day < this.day) {
            this.day = day;
        } else if (day != this.day) {
            HomeGuess.Score there2 = null;
            if (this.home != null && day - this.day == 1L) {
                for (HomeGuess.Score o : nearby) {
                    if (o.exists(HomeGuess.Clue.SPENDS_NIGHT) && o.tier().ordinal() >= HomeGuess.Tier.ALMOST_HOME.ordinal() && !this.thatOne(this.home, o)) {
                        there2 = o;
                        break;
                    }
                }
            }

            if (there2 == null) {
                this.nights = 0;
            } else {
                double cx = 0.0;
                double cz = 0.0;
                int n = there2.zones().x().length;

                for (int i = 0; i < n; i++) {
                    cx += there2.zones().x()[i] / n;
                    cz += there2.zones().z()[i] / n;
                }

                this.nights = this.nights > 0 && Math.hypot(cx - this.otherX, cz - this.otherZ) <= 9.0 ? this.nights + 1 : 1;
                this.otherX = cx;
                this.otherZ = cz;
            }

            this.day = day;
        }
    }

    private boolean notWas(ServerPlayer player, long now2) {
        long wasThere = Presence.of(player.serverLevel()).last(player.getUUID(), this.home.x(), this.home.z(), this.home.lower(), this.home.top(), 16.0);
        return wasThere == Long.MIN_VALUE || now2 - wasThere >= 72000L;
    }

    private HomeMemory.Home howHome(HomeGuess.Score o, ServerPlayer player, long now2) {
        Zones.Zone z2 = o.zones();
        double cx = 0.0;
        double cz = 0.0;
        float[] ux = new float[z2.x().length];
        float[] uz = new float[z2.z().length];

        for (int i = 0; i < ux.length; i++) {
            cx += z2.x()[i] / ux.length;
            cz += z2.z()[i] / uz.length;
            ux[i] = (float)z2.x()[i];
            uz[i] = (float)z2.z()[i];
        }

        boolean thatOneSame = this.home != null && this.thatOne(this.home, o);
        HomeGuess.Tier tier = thatOneSame ? HomeGuess.tier(o.chance(), this.home.tier()) : o.tier();
        return new HomeMemory.Home(
            thatOneSame ? this.home.x() : cx,
            thatOneSame ? this.home.z() : cz,
            z2.lower(),
            z2.top(),
            ux,
            uz,
            tier,
            o.chance(),
            o.exists(HomeGuess.Clue.SPENDS_NIGHT),
            thatOneSame ? this.home.with() : now2,
            player.getUUID()
        );
    }

    private boolean thatOne(HomeMemory.Home home, HomeGuess.Score o) {
        if (home == null) {
            return false;
        }

        if (HomeGuess.inside(o.zones(), home.x(), home.z())) {
            return true;
        }

        double cx = 0.0;
        double cz = 0.0;
        int n = o.zones().x().length;

        for (int i = 0; i < n; i++) {
            cx += o.zones().x()[i] / n;
            cz += o.zones().z()[i] / n;
        }

        return Math.hypot(cx - home.x(), cz - home.z()) <= 3.0;
    }

    private boolean saw22(HomeMemory.Home home, ServerPlayer player) {
        return Math.abs(home.x() - player.getX()) <= 44.0
            && Math.abs(home.z() - player.getZ()) <= 44.0
            && Math.abs(home.lower() - player.getY()) <= 44.0
            && player.serverLevel().getChunkSource().getChunkNow((int)Math.floor(home.x()) >> 4, (int)Math.floor(home.z()) >> 4) != null;
    }

    private static boolean one(HomeMemory.Home a, HomeMemory.Home b) {
        return a != null && b != null ? a.thereSame(b) && a.tier() == b.tier() : a == b;
    }

    private void written2(BoryaEntity who, HomeMemory.Home was, HomeMemory.Home became, long now2) {
        if (became != null) {
            String where = String.format(Locale.ROOT, "%.0f %.0f", became.x(), became.z());
            if (was == null) {
                who.diary()
                    .write(
                        now2,
                        "дом нашёл",
                        became.tier().word2,
                        "",
                        1,
                        "",
                        String.format(Locale.ROOT, "%.0f%%%s, у %s", became.chance() * 100.0, became.spendsNight() ? ", ты тут ночуешь" : "", where)
                    );
            } else if (!was.thereSame(became)) {
                who.diary()
                    .write(
                        now2,
                        "дом переезд",
                        became.tier().word2,
                        "",
                        1,
                        "",
                        String.format(Locale.ROOT, "%.0f%%%s, у %s", became.chance() * 100.0, became.spendsNight() ? ", ты тут ночуешь" : "", where)
                    );
            } else {
                who.diary()
                    .write(
                        now2,
                        "дом ступень",
                        was.tier().word2 + " → " + became.tier().word2,
                        "",
                        1,
                        "",
                        String.format(Locale.ROOT, "%.0f%%, у %s", became.chance() * 100.0, where)
                    );
            }
        }
    }

    public void save(CompoundTag tag) {
        tag.putInt("ДомНочей", this.nights);
        tag.putDouble("ДомДругойX", this.otherX);
        tag.putDouble("ДомДругойZ", this.otherZ);
        tag.putLong("ДомДень", this.day);
        tag.putBoolean("ДомРучной", this.manual);
        if (!Double.isNaN(this.askedX) && !Double.isNaN(this.askedZ)) {
            tag.putDouble("ДомСпросилX", this.askedX);
            tag.putDouble("ДомСпросилZ", this.askedZ);
        }
        if (this.home != null) {
            tag.put("Дом", saveHome(this.home));
        }
        if (this.temporaryHome != null) {
            tag.put("Времянка", saveHome(this.temporaryHome));
        }
        if (!this.old.isEmpty()) {
            ListTag list2 = new ListTag();
            for (HomeMemory.OldHome st : this.old) {
                CompoundTag eh = new CompoundTag();
                eh.putDouble("x", st.x());
                eh.putDouble("z", st.z());
                eh.putLong("с", st.with());
                list2.add(eh);
            }
            tag.put("СтарыеДома", list2);
        }
    }

    private static CompoundTag saveHome(HomeMemory.Home homeMarker) {
        CompoundTag d3 = new CompoundTag();
        d3.putDouble("x", homeMarker.x());
        d3.putDouble("z", homeMarker.z());
        d3.putInt("низ", homeMarker.lower());
        d3.putInt("верх", homeMarker.top());
        d3.put("углыX", new IntArrayTag(bit(homeMarker.cornerX())));
        d3.put("углыZ", new IntArrayTag(bit(homeMarker.cornerZ())));
        d3.putString("ступень", homeMarker.tier().savedName);
        d3.putDouble("вероятность", homeMarker.chance());
        d3.putBoolean("ночует", homeMarker.spendsNight());
        d3.putLong("с", homeMarker.with());
        if (homeMarker.whose() != null) {
            d3.putUUID("чей", homeMarker.whose());
        }
        return d3;
    }

    private static HomeMemory.Home loadHome(CompoundTag d3) {
        HomeGuess.Tier tier;
        try {
            tier = HomeGuess.Tier.fromSavedName(d3.getString("ступень"));
        } catch (IllegalArgumentException trouble) {
            tier = HomeGuess.Tier.BUILDING;
        }
        return new HomeMemory.Home(
            d3.getDouble("x"),
            d3.getDouble("z"),
            d3.getInt("низ"),
            d3.getInt("верх"),
            numbers(d3.getIntArray("углыX")),
            numbers(d3.getIntArray("углыZ")),
            tier,
            d3.getDouble("вероятность"),
            d3.getBoolean("ночует"),
            d3.getLong("с"),
            d3.hasUUID("чей") ? d3.getUUID("чей") : null
        );
    }

    public void load(CompoundTag tag) {
        this.home = null;
        this.wait2 = null;
        this.temporaryHome = null;
        this.old.clear();
        this.question = HomeMemory.Question.NO;
        this.candidate = null;
        this.nights = tag.getInt("ДомНочей");
        this.otherX = tag.getDouble("ДомДругойX");
        this.otherZ = tag.getDouble("ДомДругойZ");
        this.day = tag.contains("ДомДень") ? tag.getLong("ДомДень") : -1L;
        this.manual = tag.getBoolean("ДомРучной");
        this.askedX = tag.contains("ДомСпросилX") ? tag.getDouble("ДомСпросилX") : Double.NaN;
        this.askedZ = tag.contains("ДомСпросилZ") ? tag.getDouble("ДомСпросилZ") : Double.NaN;
        if (tag.contains("Дом")) {
            this.home = loadHome(tag.getCompound("Дом"));
        }
        if (tag.contains("Времянка")) {
            this.temporaryHome = loadHome(tag.getCompound("Времянка"));
        }
        if (tag.contains("СтарыеДома", Tag.TAG_LIST)) {
            ListTag list2 = tag.getList("СтарыеДома", Tag.TAG_COMPOUND);
            for (int i = 0; i < list2.size() && this.old.size() < MAX_OLD_HOMES; i++) {
                CompoundTag eh = list2.getCompound(i);
                this.old.add(new HomeMemory.OldHome(eh.getDouble("x"), eh.getDouble("z"), eh.getLong("с")));
            }
        }
    }

    public static float[] toFloats(double[] a) {
        float[] b = new float[a.length];

        for (int i = 0; i < a.length; i++) {
            b[i] = (float)a[i];
        }

        return b;
    }

    private static int[] bit(float[] a) {
        int[] b = new int[a.length];

        for (int i = 0; i < a.length; i++) {
            b[i] = Float.floatToIntBits(a[i]);
        }

        return b;
    }

    private static float[] numbers(int[] b) {
        float[] a = new float[b.length];

        for (int i = 0; i < b.length; i++) {
            a[i] = Float.intBitsToFloat(b[i]);
        }

        return a;
    }

    static {
        Diary.category2("дом нашёл", Diary.Category.IMPRESSIONS);
        Diary.category2("дом переезд", Diary.Category.IMPRESSIONS);
        Diary.category2("дом ступень", Diary.Category.IMPRESSIONS);
    }

    private void archiveHome(HomeMemory.Home former, long now2) {
        if (former == null) {
            return;
        }
        this.removeOldHome(former);
        this.old.add(new HomeMemory.OldHome(former.x(), former.z(), now2));
        while (this.old.size() > MAX_OLD_HOMES) {
            this.old.remove(0);
        }
    }

    private void removeOldHome(HomeMemory.Home place3) {
        if (place3 != null) {
            this.old.removeIf(st -> Math.hypot(st.x() - place3.x(), st.z() - place3.z()) <= OLD_HOME_RADIUS);
        }
    }

    private boolean inOldHome(double x, double z) {
        for (HomeMemory.OldHome st : this.old) {
            if (Math.hypot(st.x() - x, st.z() - z) <= OLD_HOME_RADIUS) {
                return true;
            }
        }
        return false;
    }

    private boolean inOldHome(HomeGuess.Score o) {
        double cx = 0.0;
        double cz = 0.0;
        int n = o.zones().x().length;
        if (n == 0) {
            return false;
        }
        for (int i = 0; i < n; i++) {
            cx += o.zones().x()[i] / n;
            cz += o.zones().z()[i] / n;
        }
        return this.inOldHome(cx, cz);
    }

    private static boolean baseBlock(BlockState state) {
        Block b = state.getBlock();
        return b == Blocks.CRAFTING_TABLE
            || b instanceof ChestBlock
            || b instanceof BarrelBlock
            || b instanceof AbstractFurnaceBlock
            || b instanceof BedBlock;
    }

    private static boolean anchorBlock(BlockState state) {
        Block b = state.getBlock();
        return b instanceof ChestBlock
            || b instanceof BarrelBlock
            || b instanceof BedBlock;
    }

    public static HomeMemory.Home clusterArea(
        ServerLevel world3, BlockPos center, UUID whose, long now2, HomeGuess.Tier tier, double chance
    ) {
        int minX = center.getX();
        int maxX = center.getX();
        int minY = center.getY();
        int maxY = center.getY();
        int minZ = center.getZ();
        int maxZ = center.getZ();

        for (BlockPos p : BlockPos.betweenClosed(
            center.getX() - 24, center.getY() - 6, center.getZ() - 24,
            center.getX() + 24, center.getY() + 8, center.getZ() + 24
        )) {
            if (world3.isLoaded(p) && baseBlock(world3.getBlockState(p))) {
                if (p.getX() < minX) minX = p.getX();
                if (p.getX() > maxX) maxX = p.getX();
                if (p.getY() < minY) minY = p.getY();
                if (p.getY() > maxY) maxY = p.getY();
                if (p.getZ() < minZ) minZ = p.getZ();
                if (p.getZ() > maxZ) maxZ = p.getZ();
            }
        }

        double cx = (minX + maxX + 1) * 0.5;
        double cz = (minZ + maxZ + 1) * 0.5;
        float x0 = (float)Math.max(center.getX() - 28, Math.min(center.getX() - CAMP_HALF_WIDTH, minX - 6));
        float x1 = (float)Math.min(center.getX() + 29, Math.max(center.getX() + 1 + CAMP_HALF_WIDTH, maxX + 7));
        float z0 = (float)Math.max(center.getZ() - 28, Math.min(center.getZ() - CAMP_HALF_WIDTH, minZ - 6));
        float z1 = (float)Math.min(center.getZ() + 29, Math.max(center.getZ() + 1 + CAMP_HALF_WIDTH, maxZ + 7));
        return new HomeMemory.Home(
            cx,
            cz,
            minY - 2,
            maxY + 6,
            new float[]{x0, x1, x1, x0},
            new float[]{z0, z0, z1, z1},
            tier,
            chance,
            false,
            now2,
            whose
        );
    }

    private void checkRelocation(BoryaEntity who, ServerPlayer player, List<HomeGuess.Score> nearby, long now2) {
        if (this.home == null || this.question(now2) != HomeMemory.Question.NO) {
            return;
        }
        for (HomeGuess.Score o : nearby) {
            if (!o.exists(HomeGuess.Clue.BOX) || o.tier().ordinal() < HomeGuess.Tier.ALMOST_HOME.ordinal()) {
                continue;
            }
            if (this.thatOne(this.home, o)) {
                continue;
            }
            HomeMemory.Home newName = this.howHome(o, player, now2);
            if (Math.hypot(newName.x() - this.home.x(), newName.z() - this.home.z()) <= 32.0) {
                continue;
            }
            boolean seriously = o.exists(HomeGuess.Clue.SPENDS_NIGHT) || this.nights >= 2;
            if (!seriously) {
                continue;
            }
            if (!Double.isNaN(this.askedX) && Math.hypot(newName.x() - this.askedX, newName.z() - this.askedZ) <= 20.0) {
                continue;
            }
            this.question = HomeMemory.Question.MOVE_HOUSE;
            this.candidate = newName;
            this.questionUntil = now2 + 1200L;
            this.askedX = newName.x();
            this.askedZ = newName.z();
            who.bubble().say2("Ого, мы переезжаем? Или это просто времянка?");
            return;
        }
    }

    private void checkCamp(BoryaEntity who, ServerPlayer player, List<HomeGuess.Score> nearby, long now2) {
        ServerLevel world3 = player.serverLevel();
        if (!OtherWorld.top(world3)) {
            return;
        }
        if (this.temporaryHome != null && this.home != null
            && Math.hypot(this.temporaryHome.x() - this.home.x(), this.temporaryHome.z() - this.home.z()) <= 20.0) {
            this.temporaryHome = null;
            this.campEmpty = 0;
        }

        if (this.temporaryHome != null && this.saw22(this.temporaryHome, player)) {
            int cx = (int)Math.floor(this.temporaryHome.x());
            int cz = (int)Math.floor(this.temporaryHome.z());
            boolean liveState = false;
            for (BlockPos p : BlockPos.betweenClosed(cx - 14, this.temporaryHome.lower(), cz - 14, cx + 14, this.temporaryHome.top(), cz + 14)) {
                if (world3.isLoaded(p) && baseBlock(world3.getBlockState(p))) {
                    liveState = true;
                    break;
                }
            }
            if (liveState) {
                this.campEmpty = 0;
            } else if (++this.campEmpty >= 2) {
                this.temporaryHome = null;
                this.campEmpty = 0;
                who.bubble().say2("Сворачиваем лагерь? Понял.");
            }
        }

        Placed setDown = Placed.of(world3);
        BlockPos playerCenter = player.blockPosition();
        BlockPos craftingTable = null;
        double nearest = Double.MAX_VALUE;
        for (BlockPos p : BlockPos.betweenClosed(
            playerCenter.getX() - 16, playerCenter.getY() - 4, playerCenter.getZ() - 16,
            playerCenter.getX() + 16, playerCenter.getY() + 6, playerCenter.getZ() + 16
        )) {
            if (world3.isLoaded(p) && world3.getBlockState(p).is(Blocks.CRAFTING_TABLE) && setDown.exists(p)) {
                double d = p.distSqr(playerCenter);
                if (d < nearest) {
                    nearest = d;
                    craftingTable = p.immutable();
                }
            }
        }

        if (craftingTable == null) {
            this.awaitingCamp = null;
            return;
        }

        double vx = craftingTable.getX() + 0.5;
        double vz = craftingTable.getZ() + 0.5;
        if (this.inOldHome(vx, vz)) {
            this.awaitingCamp = null;
            return;
        }
        if (this.home != null && Math.hypot(vx - this.home.x(), vz - this.home.z()) <= CAMP_DISTANCE_FROM_HOME) {
            this.awaitingCamp = null;
            return;
        }
        if (this.temporaryHome != null && Math.hypot(vx - this.temporaryHome.x(), vz - this.temporaryHome.z()) <= 24.0) {
            this.temporaryHome = clusterArea(world3, craftingTable, player.getUUID(), this.temporaryHome.with(), HomeGuess.Tier.SHACK, 0.5);
            this.awaitingCamp = null;
            return;
        }
        for (HomeGuess.Score o : nearby) {
            if (o.tier().ordinal() >= HomeGuess.Tier.ALMOST_HOME.ordinal() && HomeGuess.inside(o.zones(), vx, vz)) {
                this.awaitingCamp = null;
                return;
            }
        }

        boolean hasAnchor = false;
        for (BlockPos p : BlockPos.betweenClosed(
            craftingTable.getX() - 10, craftingTable.getY() - 3, craftingTable.getZ() - 10,
            craftingTable.getX() + 10, craftingTable.getY() + 4, craftingTable.getZ() + 10
        )) {
            if (world3.isLoaded(p) && setDown.exists(p) && anchorBlock(world3.getBlockState(p))) {
                hasAnchor = true;
                break;
            }
        }
        BlockPos bed = player.getRespawnDimension() == world3.dimension() ? player.getRespawnPosition() : null;
        boolean sleepsNearby = bed != null && bed.distSqr(craftingTable) <= 100.0;
        if (!hasAnchor && !sleepsNearby) {
            this.awaitingCamp = null;
            return;
        }

        if (this.awaitingCamp == null || this.awaitingCamp.distSqr(craftingTable) > 64.0) {
            this.awaitingCamp = craftingTable;
            return;
        }

        this.awaitingCamp = null;
        this.campEmpty = 0;
        HomeMemory.Home hadCamp = this.temporaryHome;
        HomeMemory.Home newCamp = clusterArea(world3, craftingTable, player.getUUID(), now2, HomeGuess.Tier.SHACK, 0.5);
        this.temporaryHome = newCamp;
        if (this.home == null) {
            if (hadCamp == null) {
                this.question = HomeMemory.Question.CAMP;
                this.candidate = newCamp;
                this.questionUntil = now2 + 900L;
                who.bubble().say2("О, лагерь разбили? Мы тут надолго или так, перекантоваться?");
            } else {
                who.bubble().say2("Ладно, перенесли лагерь сюда.");
            }
        } else if (hadCamp != null) {
            who.bubble().say2("Перебираемся? Старую времянку забыл, теперь лагерь тут.");
        } else {
            who.bubble().say2("Ага, тут временный лагерь. А главный дом я помню.");
        }
    }

    private void checkOldHome(BoryaEntity who, ServerPlayer player, long now2) {
        // Вспоминает старый дом сам Боря, когда он там вместе с игроком: игрок, возродившийся у старого дома,
        // пока Боря спит в новом, не должен ни слышать реплику издалека, ни тратить на неё перерыв.
        if (this.old.isEmpty() || now2 < this.nostalgiaUntil || who.isSleeping() || who.distanceTo(player) > 16.0) {
            return;
        }
        for (HomeMemory.OldHome st : this.old) {
            if (Math.hypot(who.getX() - st.x(), who.getZ() - st.z()) <= 16.0
                && Math.hypot(player.getX() - st.x(), player.getZ() - st.z()) <= 16.0) {
                this.nostalgiaUntil = now2 + 12000L;
                who.bubble().say2(OLD_HOME_LINES[who.getRandom().nextInt(OLD_HOME_LINES.length)]);
                return;
            }
        }
    }

    public void enablePoint(BlockPos p) {
        HomeMemory.Home d3 = this.home();
        if (d3 == null || BoryaBed.inHome(d3, p)) {
            return;
        }
        float minX = Float.POSITIVE_INFINITY;
        float maxX = Float.NEGATIVE_INFINITY;
        float minZ = Float.POSITIVE_INFINITY;
        float maxZ = Float.NEGATIVE_INFINITY;
        for (float v : d3.cornerX()) {
            if (v < minX) minX = v;
            if (v > maxX) maxX = v;
        }
        for (float v : d3.cornerZ()) {
            if (v < minZ) minZ = v;
            if (v > maxZ) maxZ = v;
        }
        if (!Float.isFinite(minX) || !Float.isFinite(minZ)) {
            minX = (float)(d3.x() - CAMP_HALF_WIDTH);
            maxX = (float)(d3.x() + CAMP_HALF_WIDTH);
            minZ = (float)(d3.z() - CAMP_HALF_WIDTH);
            maxZ = (float)(d3.z() + CAMP_HALF_WIDTH);
        }
        float x0 = Math.min(minX, p.getX() - 4.0F);
        float x1 = Math.max(maxX, p.getX() + 5.0F);
        float z0 = Math.min(minZ, p.getZ() - 4.0F);
        float z1 = Math.max(maxZ, p.getZ() + 5.0F);
        HomeMemory.Home expanded = new HomeMemory.Home(
            d3.x(),
            d3.z(),
            Math.min(d3.lower(), p.getY() - 2),
            Math.max(d3.top(), p.getY() + 4),
            new float[]{x0, x1, x1, x0},
            new float[]{z0, z0, z1, z1},
            d3.tier(),
            d3.chance(),
            d3.spendsNight(),
            d3.with(),
            d3.whose()
        );
        if (d3 == this.temporaryHome) {
            this.temporaryHome = expanded;
        } else {
            this.home = expanded;
        }
    }

    public enum Question {
        NO,
        CAMP,
        MOVE_HOUSE
    }

    public record OldHome(double x, double z, long with) {
    }

    public record Home(
        double x, double z, int lower, int top, float[] cornerX, float[] cornerZ, HomeGuess.Tier tier, double chance, boolean spendsNight, long with, UUID whose
    ) {
        boolean thereSame(HomeMemory.Home other) {
            return other != null && Math.hypot(this.x - other.x, this.z - other.z) <= 3.0;
        }
    }
}
