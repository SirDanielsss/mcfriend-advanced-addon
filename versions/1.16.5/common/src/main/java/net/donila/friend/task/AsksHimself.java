/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.task;
import net.minecraft.text.TranslatableText;

import net.donila.friend.McFriend;
import net.donila.friend.diary.Where;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.entity.Appearance;
import net.donila.friend.meter.Tiredness;
import net.donila.friend.skills.FightProgress;
import net.donila.friend.skills.MineProgress;
import net.donila.friend.skills.OpenSkills;
import net.donila.friend.talk.Lines;
import net.donila.friend.talk.Remark;
import net.donila.friend.task.Fight;
import net.donila.friend.task.Follow;
import net.donila.friend.task.NothingToDo;
import net.donila.friend.task.Sleep;
import net.donila.friend.task.Task;
import net.donila.friend.wheel.Wheel;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.predicate.entity.EntityPredicates;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.world.World;

public final class AsksHimself {
    static final double NEARBY = 16.0;
    static final long DAY_WITH = 1000L;
    static final long DAY_TO = 11000L;
    private static final boolean ON_PREP_WALL = System.getProperty("fabric-api.gametest") != null;
    static final int ONLY_APPEARED = 40;
    private long dayLot = -1L;
    private boolean wantsInMine;
    private boolean asked2;
    private boolean waitAnswer;
    private long waitAnswerWith = -1L;
    private long dayInMine = -1L;
    static final double BRAWL_NEARBY = 32.0;
    private long nightsLot = -1L;
    private boolean wantsBrawl;
    private boolean askedBrawl;
    private long nightsRequestWord = -1L;
    private long nightsBrawl = -1L;
    static final int NOTIFY = 6;
    private int notify3;
    private String notify2 = "";

    public int notify3() {
        return this.notify3;
    }

    public String notify2() {
        return this.notify2;
    }

    void notify(BoryaEntity who, PlayerEntity you, String which) {
        if (!(you instanceof ServerPlayerEntity)) {
            return;
        }
        ServerPlayerEntity player = (ServerPlayerEntity)you;
        int n = 1 + who.getEntityWorld().random.nextInt(6);
        if (("mcfriend.ask." + which + "." + n).equals(this.notify2)) {
            n = n % 6 + 1;
        }
        this.notify2 = "mcfriend.ask." + which + "." + n;
        ++this.notify3;
        player.sendMessage((Text)new TranslatableText((String)this.notify2, (Object[])new Object[]{new TranslatableText((String)"key.mcfriend.wheel")}).formatted(Formatting.GREEN), false);
        McFriend.LOGGER.info("Боря: оповещение тебе в чат — {}", this.notify2);
    }

    static long day(ServerWorld world3) {
        return world3.getTimeOfDay() / 24000L;
    }

    void tick(BoryaEntity who, boolean inPlaceInMine) {
        World world = who.getEntityWorld();
        if (!(world instanceof ServerWorld)) {
            return;
        }
        ServerWorld world3 = (ServerWorld)world;
        if (inPlaceInMine) {
            this.dayInMine = AsksHimself.day(world3);
        }
        if (Sleep.nights(world3) && who.tasks().current() instanceof Fight && this.nightsBrawl != AsksHimself.day(world3) && who.getEntityWorld().getClosestPlayer(who.getX(), who.getY(), who.getZ(), 32.0, who2 -> EntityPredicates.EXCEPT_SPECTATOR.test(who2) && who2.isAlive()) != null) {
            this.nightsBrawl = AsksHimself.day(world3);
            McFriend.LOGGER.info("Боря: ночью дерусь, а ты рядом — дрались вместе: этой и следующей ночью тренироваться не прошусь");
        }
    }

    public boolean askedBrawl() {
        return this.askedBrawl;
    }

    boolean timeToBrawl(BoryaEntity who) {
        ServerWorld world3;
        block7: {
            block6: {
                World world = who.getEntityWorld();
                if (!(world instanceof ServerWorld)) break block6;
                world3 = (ServerWorld)world;
                if (who.age >= 40 && OpenSkills.fight() && !FightProgress.take("м3") && Sleep.nights(world3)) break block7;
            }
            return false;
        }
        long nights = AsksHimself.day(world3);
        if (this.nightsLot != nights) {
            this.nightsLot = nights;
            this.wantsBrawl = !ON_PREP_WALL && who.getEntityWorld().random.nextBoolean();
            McFriend.LOGGER.info("Боря: жребий ночи {} — тренироваться драться {}", nights, (this.wantsBrawl ? "попрошусь" : "не прошусь"));
        }
        if (this.nightsBrawl > nights) {
            McFriend.LOGGER.info("Боря: ночь драки {} позже сегодняшней {} — время мира отмотали назад, забываю её", this.nightsBrawl, nights);
            this.nightsBrawl = -1L;
        }
        if (!this.wantsBrawl || this.nightsBrawl >= 0L && this.nightsBrawl >= nights - 1L) {
            return false;
        }
        if (who.isSleeping() || who.inFaint() || who.perished() || who.ordered() || !AsksHimself.withoutDoes(who) || who.meters().value("сытость") < 5.0 || Tiredness.tired(who) || who.mine().cannotBehindByYou() || who.mine().locked() || Wheel.waitAnswer(who)) {
            return false;
        }
        PlayerEntity you = AsksHimself.youNearby(who);
        return you != null && !Where.underGround(world3, who.getBlockPos()) && !Where.underGround(world3, you.getBlockPos());
    }

    void beganNights() {
        this.askedBrawl = true;
    }

    void askedNights(BoryaEntity who) {
        this.askedBrawl = false;
        this.wantsBrawl = false;
        World world = who.getEntityWorld();
        if (world instanceof ServerWorld) {
            ServerWorld world3 = (ServerWorld)world;
            this.nightsRequestWord = AsksHimself.day(world3);
        }
    }

    void notAskedNights(BoryaEntity who, String whySo) {
        this.askedBrawl = false;
        this.wantsBrawl = false;
        McFriend.LOGGER.info("Боря: шёл проситься тренироваться — {}: этой ночью не прошусь", whySo);
    }

    void askedNightsAgain() {
        this.askedBrawl = false;
    }

    public boolean trainingNights(BoryaEntity who) {
        ServerWorld world3;
        World world;
        return this.nightsRequestWord >= 0L && (world = who.getEntityWorld()) instanceof ServerWorld && this.nightsRequestWord == AsksHimself.day(world3 = (ServerWorld)world) && Sleep.nights(world3);
    }

    public boolean wantedBrawl(BoryaEntity who) {
        return this.trainingNights(who) && this.nightsBrawl != this.nightsRequestWord;
    }

    public void lotNights(BoryaEntity who, boolean fellOut) {
        World world = who.getEntityWorld();
        if (world instanceof ServerWorld) {
            ServerWorld world3 = (ServerWorld)world;
            this.nightsLot = AsksHimself.day(world3);
            this.wantsBrawl = fellOut;
            this.askedBrawl = false;
            this.nightsRequestWord = -1L;
            this.nightsBrawl = -1L;
        }
    }

    public void pastTenseNightsBrawl(BoryaEntity who) {
        World world = who.getEntityWorld();
        if (world instanceof ServerWorld) {
            ServerWorld world3 = (ServerWorld)world;
            this.nightsBrawl = AsksHimself.day(world3) - 1L;
        }
    }

    public boolean brawlThisNights(BoryaEntity who) {
        ServerWorld world3;
        World world;
        return this.nightsBrawl >= 0L && (world = who.getEntityWorld()) instanceof ServerWorld && this.nightsBrawl == AsksHimself.day(world3 = (ServerWorld)world);
    }

    public boolean askedInMine() {
        return this.asked2;
    }

    public boolean waitAnswerInMine() {
        return this.asked2 && this.waitAnswer;
    }

    private static PlayerEntity youNearby(BoryaEntity who) {
        PlayerEntity you = who.getEntityWorld().getClosestPlayer(who.getX(), who.getY(), who.getZ(), 16.0, who2 -> EntityPredicates.EXCEPT_SPECTATOR.test(who2) && who2.isAlive());
        return you != null && !you.isSleeping() ? you : null;
    }

    private static boolean withoutDoes(BoryaEntity who) {
        Follow behind;
        Task now2 = who.tasks().current();
        return now2 == null || now2 instanceof NothingToDo || now2 instanceof Follow && (behind = (Follow)now2).standsNearby(who);
    }

    boolean timeToInMine(BoryaEntity who) {
        ServerWorld world3;
        block8: {
            block7: {
                World world = who.getEntityWorld();
                if (!(world instanceof ServerWorld)) break block7;
                world3 = (ServerWorld)world;
                if (who.age >= 40 && OpenSkills.mine() && !MineProgress.take("сам") && !Appearance.firstBottom((World)world3)) break block8;
            }
            return false;
        }
        long today = AsksHimself.day(world3);
        if (this.dayLot != today) {
            this.dayLot = today;
            this.wantsInMine = !ON_PREP_WALL && who.getEntityWorld().random.nextBoolean();
            McFriend.LOGGER.info("Боря: жребий дня {} — в шахту сегодня {}", today, (this.wantsInMine ? "попрошусь" : "не прошусь"));
        }
        if (this.dayInMine > today) {
            McFriend.LOGGER.info("Боря: день в шахте {} позже сегодняшнего {} — время мира отмотали назад, забываю его", this.dayInMine, today);
            this.dayInMine = -1L;
        }
        if (!this.wantsInMine) {
            return false;
        }
        long hour = world3.getTimeOfDay() % 24000L;
        if (hour < 1000L || hour >= 11000L || this.dayInMine >= today - 1L && this.dayInMine >= 0L) {
            return false;
        }
        if (who.isSleeping() || who.inFaint() || who.perished() || who.ordered() || !AsksHimself.withoutDoes(who) || who.weather().outsideRain() || who.meters().value("сытость") < 5.0 || Tiredness.step(who) || who.mine().cannotBehindByYou() || who.mine().locked() || Wheel.waitAnswer(who)) {
            return false;
        }
        PlayerEntity you = AsksHimself.youNearby(who);
        return you != null && !Where.underGround(world3, who.getBlockPos()) && !Where.underGround(world3, you.getBlockPos());
    }

    void began() {
        this.asked2 = true;
        this.waitAnswer = false;
        this.waitAnswerWith = -1L;
    }

    void asked() {
        this.waitAnswer = true;
        this.waitAnswerWith = -1L;
    }

    void askedAgain() {
        this.asked2 = false;
        this.waitAnswer = false;
        this.waitAnswerWith = -1L;
    }

    boolean waitLong(long now2) {
        if (!this.waitAnswer) {
            return false;
        }
        if (this.waitAnswerWith < 0L) {
            this.waitAnswerWith = now2;
        }
        return now2 - this.waitAnswerWith >= 400L;
    }

    private void ended() {
        this.asked2 = false;
        this.waitAnswer = false;
        this.waitAnswerWith = -1L;
        this.wantsInMine = false;
    }

    void answer(BoryaEntity who, boolean went) {
        if (!this.waitAnswerInMine()) {
            return;
        }
        this.ended();
        if (went) {
            who.flip("ходить за мной", true);
            Remark.say2(who, Lines.MINE_DAY_I_WILL_GO, null);
            McFriend.LOGGER.info("Боря: колесо — «Пошли»: «Иди за мной» включена, идём в шахту");
            return;
        }
        Remark.say2(who, Lines.MINE_DAY_NO, null);
        McFriend.LOGGER.info("Боря: колесо — «Нет»: в шахту сегодня больше не прошусь");
    }

    void keptQuiet(BoryaEntity who) {
        if (!this.asked2) {
            return;
        }
        boolean willSay = Remark.say2(who, Lines.MINE_DAY_NO, null);
        this.ended();
        McFriend.LOGGER.info("Боря: просился в шахту — не ответил за {} секунд: как «Нет», {}; сегодня больше не прошусь", 20L, (willSay ? "фраза, как на «Нет»" : "фразу сказать не вышло"));
    }

    void notAnswer(BoryaEntity who, String whySo) {
        if (!this.asked2) {
            return;
        }
        this.ended();
        McFriend.LOGGER.info("Боря: просился в шахту — {}: как «Нет», молча; сегодня больше не прошусь", whySo);
    }

    public void lot(BoryaEntity who, boolean fellOut) {
        World world = who.getEntityWorld();
        if (world instanceof ServerWorld) {
            ServerWorld world3 = (ServerWorld)world;
            this.dayLot = AsksHimself.day(world3);
            this.wantsInMine = fellOut;
            this.asked2 = false;
            this.waitAnswer = false;
            this.waitAnswerWith = -1L;
            this.dayInMine = -1L;
        }
    }

    public void yesterdayInMine(BoryaEntity who) {
        World world = who.getEntityWorld();
        if (world instanceof ServerWorld) {
            ServerWorld world3 = (ServerWorld)world;
            this.dayInMine = AsksHimself.day(world3) - 1L;
        }
    }

    public boolean wantsInMine() {
        return this.wantsInMine;
    }

    void save(NbtCompound tag) {
        tag.putLong("СамДеньЖребия", this.dayLot);
        tag.putBoolean("СамХочетВШахту", this.wantsInMine);
        tag.putLong("СамДеньВШахте", this.dayInMine);
        tag.putLong("СамНочьЖребия", this.nightsLot);
        tag.putBoolean("СамХочетДраться", this.wantsBrawl);
        tag.putLong("СамНочьПросьбы", this.nightsRequestWord);
        tag.putLong("СамНочьДраки", this.nightsBrawl);
    }

    void load(NbtCompound tag) {
        this.dayLot = tag.contains("СамДеньЖребия") ? tag.getLong("СамДеньЖребия") : -1L;
        this.wantsInMine = tag.getBoolean("СамХочетВШахту");
        this.dayInMine = tag.contains("СамДеньВШахте") ? tag.getLong("СамДеньВШахте") : -1L;
        this.nightsLot = tag.contains("СамНочьЖребия") ? tag.getLong("СамНочьЖребия") : -1L;
        this.wantsBrawl = tag.getBoolean("СамХочетДраться");
        this.nightsRequestWord = tag.contains("СамНочьПросьбы") ? tag.getLong("СамНочьПросьбы") : -1L;
        this.nightsBrawl = tag.contains("СамНочьДраки") ? tag.getLong("СамНочьДраки") : -1L;
        this.askedBrawl = false;
        this.asked2 = false;
        this.waitAnswer = false;
        this.waitAnswerWith = -1L;
    }
}

