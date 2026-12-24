/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.task;
import net.minecraft.text.TranslatableText;

import java.util.Locale;
import net.donila.friend.McFriend;
import net.donila.friend.diary.Where;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.home.HomeMemory;
import net.donila.friend.meter.Tiredness;
import net.donila.friend.skills.OpenSkills;
import net.donila.friend.talk.Lines;
import net.donila.friend.talk.Remark;
import net.donila.friend.task.Follow;
import net.donila.friend.task.HomeIdle;
import net.donila.friend.task.NothingToDo;
import net.donila.friend.task.Task;
import net.donila.friend.task.Wood;
import net.donila.friend.task.AsksHimself;
import net.donila.friend.task.Cramped;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.predicate.entity.EntityPredicates;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public final class Mine {
    private static final int EVERY = 10;
    private static final int DESCENT_ACROSS_PREP = 2;
    private static final int LEFT_PLACE_ACROSS_PREP = 6;
    private static final long WAIT_A_BIT = 600L;
    public static final int DEEPER = 15;
    public static final int DEEPER_ASKED = 10;
    public static final int DEEPER2 = 20;
    private static final int GROUND_NOT_LOWER = 3;
    private static final int GROUND_NOT_HIGHER = 2;
    private static final double NOTIFY_NEAREST = 64.0;
    private static final double SAY_NEAREST = 32.0;
    private static final long NOTIFY_NOT_OFTEN = 1200L;
    private static final long LONG = 600L;
    private static final long MET_REMEMBERS = 24000L;
    private boolean down;
    private boolean heUnderGround;
    private boolean heDeeper;
    private int inARow;
    private BlockPos entrance;
    private long descentIn;
    private long waitTo = -1L;
    private boolean nearbyAtDescent;
    private boolean occupiedAtDescent;
    private long jumpTo = -1L;
    private long notifiedIn = -4611686018427387904L;
    private long metTo = -1L;
    private boolean inPlace;
    private boolean asked2;
    private boolean waitAnswer;
    private long didNotAskTo = -1L;
    public static final long NOT_ASKED = 6000L;
    private final AsksHimself self = new AsksHimself();
    private long waitAnswerWith = -1L;
    static final long NOT_ANSWER_BEHIND = 400L;

    public AsksHimself self() {
        return this.self;
    }

    public boolean locked() {
        return this.inPlace;
    }

    public boolean cannotBehindByYou() {
        return this.down;
    }

    public boolean asked2() {
        return this.asked2 && this.down && OpenSkills.mine();
    }

    public boolean waitAnswer() {
        return this.asked2() && this.waitAnswer || this.self.waitAnswerInMine();
    }

    public void asked() {
        this.waitAnswer = true;
        this.waitAnswerWith = -1L;
    }

    public boolean waitLong(long now2) {
        if (!this.waitAnswer) {
            return false;
        }
        if (this.waitAnswerWith < 0L) {
            this.waitAnswerWith = now2;
        }
        return now2 - this.waitAnswerWith >= 400L;
    }

    public void askedAgain() {
        this.waitAnswer = false;
    }

    public boolean didNotAsk(BoryaEntity who) {
        return who.getEntityWorld().getTime() < this.didNotAskTo;
    }

    public void recentlyRefusal(BoryaEntity who) {
        this.didNotAskTo = who.getEntityWorld().getTime() + 6000L;
    }

    public void answer(BoryaEntity who, boolean went) {
        if (this.self.waitAnswerInMine()) {
            this.self.answer(who, went);
            return;
        }
        if (!this.waitAnswer()) {
            return;
        }
        long now2 = who.getEntityWorld().getTime();
        this.asked2 = false;
        this.waitAnswer = false;
        if (went) {
            this.calledOver(who);
            who.flip("ходить за мной", true);
            Remark.say2(who, Lines.MINE_I_WILL_GO, null);
            McFriend.LOGGER.info("Боря: колесо — «Пошли»: иду с тобой в шахту, кнопка заперта, пока оба не выйдем");
            return;
        }
        this.didNotAskTo = now2 + 6000L;
        this.waitTo = now2 + 600L;
        Remark.say2(who, Lines.MINE_NOT_TAKE, null);
        McFriend.LOGGER.info("Боря: колесо — «Нет»: поднимаюсь, жду у входа; 5 минут не прошусь");
    }

    public void keptQuiet(BoryaEntity who) {
        if (!this.asked2) {
            return;
        }
        boolean willSay = Remark.say2(who, Lines.MINE_NOT_TAKE, null);
        this.refusal(who, "не ответил за 20 секунд", willSay ? "фраза, как на «Нет»" : "фразу сказать не вышло");
    }

    public void notAnswer(BoryaEntity who, String whySo) {
        this.refusal(who, whySo, "молча");
    }

    private void refusal(BoryaEntity who, String whySo, String how) {
        if (!this.asked2) {
            return;
        }
        long now2 = who.getEntityWorld().getTime();
        this.asked2 = false;
        this.waitAnswer = false;
        this.didNotAskTo = now2 + 6000L;
        this.waitTo = now2 + 600L;
        McFriend.LOGGER.info("Боря: просился — {}: как «Нет», {}; поднимаюсь, жду у входа; 5 минут не прошусь", whySo, how);
    }

    public void calledOver(BoryaEntity who) {
        if (!this.down || !OpenSkills.mine()) {
            return;
        }
        this.down = false;
        this.inPlace = true;
        this.asked2 = false;
        this.waitAnswer = false;
        this.inARow = 0;
        this.waitTo = -1L;
        this.metTo = -1L;
        this.jumpTo = -1L;
        if (Lines.MINE_LEFT_PLACE.equals(who.willSayWhenYouWillCome())) {
            who.willSayWhenYouWillCome(null, null, 0L);
        }
        McFriend.LOGGER.info("Боря: ты позвал «Иди за мной», а ты уже под землёй — иду к тебе, кнопка заперта, пока оба не выйдем");
    }

    public boolean youUnreachable() {
        return this.cannotBehindByYou() && !this.heDeeper;
    }

    public boolean mayThereTo(BoryaEntity who, BlockPos whereTo) {
        ServerWorld world3;
        World world;
        if (Cramped.underGround(who.getEntityWorld(), who.getBlockPos()) && Cramped.underStalactite(who.getEntityWorld(), whereTo)) {
            return false;
        }
        if (this.heDeeper || !((world = who.getEntityWorld()) instanceof ServerWorld) || !Where.inMine(world3 = (ServerWorld)world, whereTo)) {
            return true;
        }
        if (this.inPlace || this.asked2) {
            return true;
        }
        return this.heUnderGround && !this.lower(whereTo);
    }

    public boolean deeper(BoryaEntity who) {
        World world = who.getEntityWorld();
        if (!(world instanceof ServerWorld)) {
            return false;
        }
        ServerWorld world3 = (ServerWorld)world;
        BlockPos ya = who.getBlockPos();
        if (!Where.inMine(world3, ya)) {
            return false;
        }
        return this.entrance != null ? this.lower(ya, 20) : Where.lowerTerrain(world3, ya) >= 20;
    }

    private boolean lower(BlockPos where) {
        return this.lower(where, 15);
    }

    private boolean lower(BlockPos where, int THRESHOLD) {
        return this.entrance != null && this.entrance.getY() - where.getY() >= THRESHOLD;
    }

    private static boolean onPrepGround(ServerWorld world3, PlayerEntity you, BlockPos feet) {
        int lower = Where.lowerTerrain(world3, feet);
        return you.isOnGround() && lower <= 3 && lower >= -2 && !Where.underRoof(world3, feet);
    }

    public BlockPos entrance() {
        return this.entrance;
    }

    public boolean mayJump(BoryaEntity who) {
        return this.jumpTo >= 0L && !this.down && who.getEntityWorld().getTime() <= this.jumpTo;
    }

    public boolean heDeeper() {
        return this.heDeeper;
    }

    public boolean timeToHome(BoryaEntity who) {
        return this.cannotBehindByYou() && who.getEntityWorld().getTime() >= this.waitTo;
    }

    public boolean waitEntrance(BoryaEntity who) {
        return this.cannotBehindByYou() && this.entrance != null && !who.byHome() && (who.home().home() == null || !this.timeToHome(who));
    }

    public boolean met(BoryaEntity who) {
        return this.metTo >= 0L && !this.down && who.getEntityWorld().getTime() <= this.metTo;
    }

    public void tick(BoryaEntity who) {
        boolean other;
        boolean deeper;
        PlayerEntity you;
        World world;
        if (who.age % 10 != 0 || !((world = who.getEntityWorld()) instanceof ServerWorld)) {
            return;
        }
        ServerWorld world3 = (ServerWorld)world;
        this.self.tick(who, this.inPlace);
        if (!OpenSkills.mine() && (this.inPlace || this.asked2)) {
            this.inPlace = false;
            this.asked2 = false;
            this.waitAnswer = false;
        }
        if ((you = world3.getClosestPlayer(who.getX(), who.getY(), who.getZ(), -1.0, who2 -> EntityPredicates.EXCEPT_SPECTATOR.test(who2) && who2.isAlive())) == null) {
            return;
        }
        BlockPos feet = you.getBlockPos();
        boolean underGround = Where.inMine(world3, feet) && !Mine.inHome(who, feet);
        BlockPos ya = who.getBlockPos();
        this.heUnderGround = Where.inMine(world3, ya);
        boolean bl = this.heDeeper = this.heUnderGround && this.lower(ya);
        if (!underGround && Mine.onPrepGround(world3, you, feet)) {
            this.entrance = feet;
        }
        if (this.inPlace) {
            boolean both;
            boolean bl2 = both = !underGround && (!this.heUnderGround || Mine.inHome(who, ya));
            if (!both) {
                this.inARow = 0;
            } else if (++this.inARow >= 6) {
                this.inARow = 0;
                this.inPlace = false;
                who.behindMeFromHere(you.getBlockPos(), world3.getTime());
                McFriend.LOGGER.info("Боря: мы оба вышли из-под земли — «Иди за мной» снова можно выключить");
            }
            return;
        }
        boolean button = Mine.button(who);
        int THRESHOLD = OpenSkills.mine() && !button ? 10 : 15;
        boolean bl3 = deeper = this.lower(feet, THRESHOLD) || this.entrance == null && Where.lowerTerrain(world3, feet) >= 15 && (OpenSkills.mine() && button || !this.heUnderGround);
        other = this.down ? !underGround : underGround && deeper;
        if (!other) {
            this.inARow = 0;
        } else if (++this.inARow >= (this.down ? 6 : 2)) {
            this.inARow = 0;
            if (this.down) {
                this.leftPlace(who, world3, you);
            } else if (OpenSkills.mine() && button) {
                this.descentInPlace(you);
            } else {
                this.descent(who, world3, you);
            }
        }
        if (this.down && who.switched("ходить за мной")) {
            who.flip("ходить за мной", false);
        }
        if (this.metTo >= 0L && (world3.getTime() > this.metTo || (double)you.distanceTo((Entity)who) <= 5.0)) {
            this.metTo = -1L;
        }
        if (this.jumpTo >= 0L && (world3.getTime() > this.jumpTo || (double)you.distanceTo((Entity)who) <= 60.0)) {
            this.jumpTo = -1L;
        }
    }

    static boolean button(BoryaEntity who) {
        return who.switched("ходить за мной") || who.firewood() != null && who.firewood().behindMe || who.foundFood() != null && who.foundFoodBehindMe();
    }

    private static boolean inHome(BoryaEntity who, BlockPos feet) {
        HomeMemory.Home home = who.home().home();
        if (home == null || feet.getY() < home.lower() - 2 || feet.getY() > home.top() + 2) {
            return false;
        }
        float[] x = home.cornerX();
        float[] z2 = home.cornerZ();
        if (x == null || z2 == null || x.length == 0 || z2.length == 0) {
            return Math.hypot((double)feet.getX() - home.x(), (double)feet.getZ() - home.z()) <= 8.0;
        }
        float left = Float.MAX_VALUE;
        float right = -3.4028235E38f;
        float lower = Float.MAX_VALUE;
        float top = -3.4028235E38f;
        for (float toward : x) {
            left = Math.min(left, toward);
            right = Math.max(right, toward);
        }
        for (float toward : z2) {
            lower = Math.min(lower, toward);
            top = Math.max(top, toward);
        }
        return (float)feet.getX() >= left - 2.0f && (float)feet.getX() <= right + 2.0f && (float)feet.getZ() >= lower - 2.0f && (float)feet.getZ() <= top + 2.0f;
    }

    private void descentInPlace(PlayerEntity you) {
        this.inPlace = true;
        this.metTo = -1L;
        this.jumpTo = -1L;
        McFriend.LOGGER.info("Боря: ты спустился под землю с «Иди за мной», {} — иду с тобой, кнопка заперта, пока оба не выйдем", you.getBlockPos().toShortString());
    }

    private void descent(BoryaEntity who, ServerWorld world3, PlayerEntity you) {
        long now2 = world3.getTime();
        double far = you.distanceTo((Entity)who);
        this.down = true;
        this.descentIn = now2;
        this.metTo = -1L;
        this.waitTo = far <= 32.0 ? now2 + 600L : -1L;
        this.nearbyAtDescent = far <= 64.0;
        this.jumpTo = -1L;
        if (Lines.MINE_LEFT_PLACE.equals(who.willSayWhenYouWillCome())) {
            who.willSayWhenYouWillCome(null, null, 0L);
        }
        boolean homeExists = who.home().home() != null;
        Task task2 = who.tasks().current();
        boolean free = task2 == null || task2 instanceof NothingToDo || task2 instanceof Follow || task2 instanceof HomeIdle;
        boolean bl = this.occupiedAtDescent = !free;
        if (OpenSkills.mine()) {
            who.flip("ходить за мной", false);
            if (free && far <= 32.0 && !who.isSleeping() && !who.inFaint() && !Tiredness.withoutStrength(who) && !who.angry() && now2 >= this.didNotAskTo) {
                this.asked2 = true;
                this.waitAnswer = false;
                McFriend.LOGGER.info("Боря: ты спустился под землю, {}, ты в {} бл — навык шахты есть, кнопки нет: спускаюсь к тебе, попрошусь с тобой", you.getBlockPos().toShortString(), String.format(Locale.ROOT, "%.0f", far));
                return;
            }
            McFriend.LOGGER.info("Боря: ты спустился под землю, {}, ты в {} бл — навык шахты есть, кнопки нет: без тебя не иду, жду у входа {}", new Object[]{you.getBlockPos().toShortString(), String.format(Locale.ROOT, "%.0f", far), this.entrance == null ? "?" : this.entrance.toShortString()});
            return;
        }
        McFriend.LOGGER.info("Боря: ты спустился под землю, {}, ты в {} бл — навыка шахты нет, не лезу: {}", new Object[]{you.getBlockPos().toShortString(), String.format(Locale.ROOT, "%.0f", far), homeExists ? "домой" : "жду у входа " + (this.entrance == null ? "?" : this.entrance.toShortString())});
        if (far <= 64.0 && now2 - this.notifiedIn >= 1200L) {
            this.notifiedIn = now2;
            you.sendMessage((Text)new TranslatableText((String)(Wood.givingWhenClimbedOut(who) ? "mcfriend.follow.mine.wood" : "mcfriend.follow.mine")), false);
        }
        who.flip("ходить за мной", false);
        if (free && far <= 32.0 && !who.isSleeping()) {
            Remark.say2(who, homeExists ? Lines.MINE_HOME : Lines.MINE_NOT_USEFUL, null);
        }
    }

    private void leftPlace(BoryaEntity who, ServerWorld world3, PlayerEntity you) {
        long now2 = world3.getTime();
        long stayed = now2 - this.descentIn;
        this.down = false;
        long l = this.jumpTo = this.nearbyAtDescent || this.occupiedAtDescent ? now2 + 24000L : -1L;
        if (this.asked2) {
            this.asked2 = false;
            this.waitAnswer = false;
            this.didNotAskTo = now2 + 6000L;
            McFriend.LOGGER.info("Боря: просился, а ты вышел, не ответив — как «Нет»; 5 минут не прошусь");
        }
        McFriend.LOGGER.info("Боря: ты вышел из-под земли, {}, был внизу {} с, ты в {} бл", new Object[]{you.getBlockPos().toShortString(), stayed / 20L, String.format(Locale.ROOT, "%.0f", Float.valueOf(you.distanceTo((Entity)who)))});
        if (stayed >= 600L) {
            this.metTo = now2 + 24000L;
            if (who.firewood() == null && !who.hunger().waitWould(who, now2)) {
                who.willSayWhenYouWillCome(Lines.MINE_LEFT_PLACE, you, 24000L);
            }
        }
    }

    public void save(NbtCompound tag) {
        tag.putBoolean("ШахтаВнизу", this.down);
        tag.putLong("ШахтаСпустилсяВ", this.descentIn);
        tag.putLong("ШахтаЖдатьДо", this.waitTo);
        tag.putBoolean("ШахтаРядомПриСпуске", this.nearbyAtDescent);
        tag.putBoolean("ШахтаЗанятПриСпуске", this.occupiedAtDescent);
        tag.putLong("ШахтаПрыгнутьДо", this.jumpTo);
        tag.putLong("ШахтаВстретитьДо", this.metTo);
        tag.putBoolean("ШахтаВместе", this.inPlace);
        tag.putBoolean("ШахтаПросится", this.asked2);
        tag.putBoolean("ШахтаЖдётОтвета", this.waitAnswer);
        tag.putLong("ШахтаНеПроситьДо", this.didNotAskTo);
        this.self.save(tag);
        if (this.entrance != null) {
            tag.putLong("ШахтаВход", this.entrance.asLong());
        }
    }

    public void load(NbtCompound tag) {
        this.down = tag.getBoolean("ШахтаВнизу");
        this.descentIn = tag.getLong("ШахтаСпустилсяВ");
        this.waitTo = tag.contains("ШахтаЖдатьДо") ? tag.getLong("ШахтаЖдатьДо") : -1L;
        this.nearbyAtDescent = tag.getBoolean("ШахтаРядомПриСпуске");
        this.occupiedAtDescent = tag.getBoolean("ШахтаЗанятПриСпуске");
        this.jumpTo = tag.contains("ШахтаПрыгнутьДо") ? tag.getLong("ШахтаПрыгнутьДо") : -1L;
        this.metTo = tag.contains("ШахтаВстретитьДо") ? tag.getLong("ШахтаВстретитьДо") : -1L;
        this.inPlace = tag.getBoolean("ШахтаВместе");
        this.asked2 = tag.getBoolean("ШахтаПросится");
        this.waitAnswer = tag.getBoolean("ШахтаЖдётОтвета");
        this.didNotAskTo = tag.contains("ШахтаНеПроситьДо") ? tag.getLong("ШахтаНеПроситьДо") : -1L;
        this.self.load(tag);
        this.entrance = tag.contains("ШахтаВход") ? BlockPos.fromLong((long)tag.getLong("ШахтаВход")) : null;
    }
}

