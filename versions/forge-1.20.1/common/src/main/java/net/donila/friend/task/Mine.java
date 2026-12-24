package net.donila.friend.task;

import java.util.Locale;
import net.donila.friend.McFriend;
import net.donila.friend.diary.Where;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.home.HomeMemory;
import net.donila.friend.meter.Tiredness;
import net.donila.friend.skills.OpenSkills;
import net.donila.friend.talk.Lines;
import net.donila.friend.talk.Remark;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.player.Player;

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
        return who.level().getGameTime() < this.didNotAskTo;
    }

    public void recentlyRefusal(BoryaEntity who) {
        this.didNotAskTo = who.level().getGameTime() + 6000L;
    }

    public void answer(BoryaEntity who, boolean went) {
        if (this.self.waitAnswerInMine()) {
            this.self.answer(who, went);
        } else if (this.waitAnswer()) {
            long now2 = who.level().getGameTime();
            this.asked2 = false;
            this.waitAnswer = false;
            if (went) {
                this.calledOver(who);
                who.flip("ходить за мной", true);
                Remark.say2(who, Lines.MINE_I_WILL_GO, null);
                McFriend.LOGGER.info("Боря: колесо — «Пошли»: иду с тобой в шахту, кнопка заперта, пока оба не выйдем");
            } else {
                this.didNotAskTo = now2 + 6000L;
                this.waitTo = now2 + 600L;
                Remark.say2(who, Lines.MINE_NOT_TAKE, null);
                McFriend.LOGGER.info("Боря: колесо — «Нет»: поднимаюсь, жду у входа; 5 минут не прошусь");
            }
        }
    }

    public void keptQuiet(BoryaEntity who) {
        if (this.asked2) {
            boolean willSay = Remark.say2(who, Lines.MINE_NOT_TAKE, null);
            this.refusal(who, "не ответил за 20 секунд", willSay ? "фраза, как на «Нет»" : "фразу сказать не вышло");
        }
    }

    public void notAnswer(BoryaEntity who, String whySo) {
        this.refusal(who, whySo, "молча");
    }

    private void refusal(BoryaEntity who, String whySo, String how) {
        if (this.asked2) {
            long now2 = who.level().getGameTime();
            this.asked2 = false;
            this.waitAnswer = false;
            this.didNotAskTo = now2 + 6000L;
            this.waitTo = now2 + 600L;
            McFriend.LOGGER.info("Боря: просился — {}: как «Нет», {}; поднимаюсь, жду у входа; 5 минут не прошусь", whySo, how);
        }
    }

    public void calledOver(BoryaEntity who) {
        if (this.down && OpenSkills.mine()) {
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
    }

    public boolean youUnreachable() {
        return this.cannotBehindByYou() && !this.heDeeper;
    }

    public boolean mayThereTo(BoryaEntity who, BlockPos whereTo) {
        if (Cramped.underGround(who.level(), who.blockPosition()) && Cramped.underStalactite(who.level(), whereTo)) {
            return false;
        } else if (this.heDeeper || !(who.level() instanceof ServerLevel world3 && Where.inMine(world3, whereTo))) {
            return true;
        } else {
            return !this.inPlace && !this.asked2 ? this.heUnderGround && !this.lower(whereTo) : true;
        }
    }

    public boolean deeper(BoryaEntity who) {
        if (who.level() instanceof ServerLevel world3) {
            BlockPos var4 = who.blockPosition();
            if (!Where.inMine(world3, var4)) {
                return false;
            } else {
                return this.entrance != null ? this.lower(var4, 20) : Where.lowerTerrain(world3, var4) >= 20;
            }
        } else {
            return false;
        }
    }

    private boolean lower(BlockPos where) {
        return this.lower(where, 15);
    }

    private boolean lower(BlockPos where, int THRESHOLD) {
        return this.entrance != null && this.entrance.getY() - where.getY() >= THRESHOLD;
    }

    private static boolean onPrepGround(ServerLevel world3, Player you, BlockPos feet) {
        int lower = Where.lowerTerrain(world3, feet);
        return you.onGround() && lower <= 3 && lower >= -2 && !Where.underRoof(world3, feet);
    }

    public BlockPos entrance() {
        return this.entrance;
    }

    public boolean mayJump(BoryaEntity who) {
        return this.jumpTo >= 0L && !this.down && who.level().getGameTime() <= this.jumpTo;
    }

    public boolean heDeeper() {
        return this.heDeeper;
    }

    public boolean timeToHome(BoryaEntity who) {
        return this.cannotBehindByYou() && who.level().getGameTime() >= this.waitTo;
    }

    public boolean waitEntrance(BoryaEntity who) {
        return this.cannotBehindByYou() && this.entrance != null && !who.byHome() && (who.home().home() == null || !this.timeToHome(who));
    }

    public boolean met(BoryaEntity who) {
        return this.metTo >= 0L && !this.down && who.level().getGameTime() <= this.metTo;
    }

    public void tick(BoryaEntity who) {
        if (who.tickCount % 10 == 0 && who.level() instanceof ServerLevel world3) {
            this.self.tick(who, this.inPlace);
            if (!OpenSkills.mine() && (this.inPlace || this.asked2)) {
                this.inPlace = false;
                this.asked2 = false;
                this.waitAnswer = false;
            }

            Player you = world3.getNearestPlayer(
                who.getX(), who.getY(), who.getZ(), -1.0, who2 -> EntitySelector.NO_SPECTATORS.test(who2) && who2.isAlive()
            );
            if (you != null) {
                BlockPos feet = you.blockPosition();
                boolean underGround = Where.inMine(world3, feet) && !inHome(who, feet);
                BlockPos ya = who.blockPosition();
                this.heUnderGround = Where.inMine(world3, ya);
                this.heDeeper = this.heUnderGround && this.lower(ya);
                if (!underGround && onPrepGround(world3, you, feet)) {
                    this.entrance = feet;
                }

                if (this.inPlace) {
                    boolean both = !underGround && (!this.heUnderGround || inHome(who, ya));
                    if (!both) {
                        this.inARow = 0;
                    } else if (++this.inARow >= 6) {
                        this.inARow = 0;
                        this.inPlace = false;
                        who.behindMeFromHere(you.blockPosition(), world3.getGameTime());
                        McFriend.LOGGER.info("Боря: мы оба вышли из-под земли — «Иди за мной» снова можно выключить");
                    }
                } else {
                    boolean button = button(who);
                    int THRESHOLD = OpenSkills.mine() && !button ? 10 : 15;
                    boolean deeper = this.lower(feet, THRESHOLD)
                        || this.entrance == null && Where.lowerTerrain(world3, feet) >= 15 && (OpenSkills.mine() && button || !this.heUnderGround);
                    boolean other = this.down ? !underGround : underGround && deeper;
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

                    if (this.metTo >= 0L && (world3.getGameTime() > this.metTo || you.distanceTo(who) <= 5.0)) {
                        this.metTo = -1L;
                    }

                    if (this.jumpTo >= 0L && (world3.getGameTime() > this.jumpTo || you.distanceTo(who) <= 60.0)) {
                        this.jumpTo = -1L;
                    }
                }
            }
        }
    }

    static boolean button(BoryaEntity who) {
        return who.switched("ходить за мной") || who.firewood() != null && who.firewood().behindMe || who.foundFood() != null && who.foundFoodBehindMe();
    }

    private static boolean inHome(BoryaEntity who, BlockPos feet) {
        HomeMemory.Home home = who.home().home();
        if (home != null && feet.getY() >= home.lower() - 2 && feet.getY() <= home.top() + 2) {
            float[] x = home.cornerX();
            float[] z2 = home.cornerZ();
            if (x != null && z2 != null && x.length != 0 && z2.length != 0) {
                float left = Float.MAX_VALUE;
                float right = -Float.MAX_VALUE;
                float lower = Float.MAX_VALUE;
                float top = -Float.MAX_VALUE;

                for (float toward : x) {
                    left = Math.min(left, toward);
                    right = Math.max(right, toward);
                }

                for (float toward : z2) {
                    lower = Math.min(lower, toward);
                    top = Math.max(top, toward);
                }

                return feet.getX() >= left - 2.0F && feet.getX() <= right + 2.0F && feet.getZ() >= lower - 2.0F && feet.getZ() <= top + 2.0F;
            } else {
                return Math.hypot(feet.getX() - home.x(), feet.getZ() - home.z()) <= 8.0;
            }
        } else {
            return false;
        }
    }

    private void descentInPlace(Player you) {
        this.inPlace = true;
        this.metTo = -1L;
        this.jumpTo = -1L;
        McFriend.LOGGER
            .info("Боря: ты спустился под землю с «Иди за мной», {} — иду с тобой, кнопка заперта, пока оба не выйдем", you.blockPosition().toShortString());
    }

    private void descent(BoryaEntity who, ServerLevel world3, Player you) {
        long now2 = world3.getGameTime();
        double far = you.distanceTo(who);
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
        this.occupiedAtDescent = !free;
        if (OpenSkills.mine()) {
            who.flip("ходить за мной", false);
            if (free && far <= 32.0 && !who.isSleeping() && !who.inFaint() && !Tiredness.withoutStrength(who) && !who.angry() && now2 >= this.didNotAskTo) {
                this.asked2 = true;
                this.waitAnswer = false;
                McFriend.LOGGER
                    .info(
                        "Боря: ты спустился под землю, {}, ты в {} бл — навык шахты есть, кнопки нет: спускаюсь к тебе, попрошусь с тобой",
                        you.blockPosition().toShortString(),
                        String.format(Locale.ROOT, "%.0f", far)
                    );
            } else {
                McFriend.LOGGER
                    .info(
                        "Боря: ты спустился под землю, {}, ты в {} бл — навык шахты есть, кнопки нет: без тебя не иду, жду у входа {}",
                        new Object[]{
                            you.blockPosition().toShortString(), String.format(Locale.ROOT, "%.0f", far), this.entrance == null ? "?" : this.entrance.toShortString()
                        }
                    );
            }
        } else {
            McFriend.LOGGER
                .info(
                    "Боря: ты спустился под землю, {}, ты в {} бл — навыка шахты нет, не лезу: {}",
                    new Object[]{
                        you.blockPosition().toShortString(),
                        String.format(Locale.ROOT, "%.0f", far),
                        homeExists ? "домой" : "жду у входа " + (this.entrance == null ? "?" : this.entrance.toShortString())
                    }
                );
            if (far <= 64.0 && now2 - this.notifiedIn >= 1200L) {
                this.notifiedIn = now2;
                you.displayClientMessage(Component.translatable(Wood.givingWhenClimbedOut(who) ? "mcfriend.follow.mine.wood" : "mcfriend.follow.mine"), false);
            }

            who.flip("ходить за мной", false);
            if (free && far <= 32.0 && !who.isSleeping()) {
                Remark.say2(who, homeExists ? Lines.MINE_HOME : Lines.MINE_NOT_USEFUL, null);
            }
        }
    }

    private void leftPlace(BoryaEntity who, ServerLevel world3, Player you) {
        long now2 = world3.getGameTime();
        long stayed = now2 - this.descentIn;
        this.down = false;
        this.jumpTo = !this.nearbyAtDescent && !this.occupiedAtDescent ? -1L : now2 + 24000L;
        if (this.asked2) {
            this.asked2 = false;
            this.waitAnswer = false;
            this.didNotAskTo = now2 + 6000L;
            McFriend.LOGGER.info("Боря: просился, а ты вышел, не ответив — как «Нет»; 5 минут не прошусь");
        }

        McFriend.LOGGER
            .info(
                "Боря: ты вышел из-под земли, {}, был внизу {} с, ты в {} бл",
                new Object[]{you.blockPosition().toShortString(), stayed / 20L, String.format(Locale.ROOT, "%.0f", you.distanceTo(who))}
            );
        if (stayed >= 600L) {
            this.metTo = now2 + 24000L;
            if (who.firewood() == null && !who.hunger().waitWould(who, now2)) {
                who.willSayWhenYouWillCome(Lines.MINE_LEFT_PLACE, you, 24000L);
            }
        }
    }

    public void save(CompoundTag tag) {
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

    public void load(CompoundTag tag) {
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
        this.entrance = tag.contains("ШахтаВход") ? BlockPos.of(tag.getLong("ШахтаВход")) : null;
    }
}
