package net.donila.friend.task;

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
import net.donila.friend.wheel.Wheel;
import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.player.Player;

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

    void notify(BoryaEntity who, Player you, String which) {
        if (you instanceof ServerPlayer player) {
            int n = 1 + who.getRandom().nextInt(6);
            if (("mcfriend.ask." + which + "." + n).equals(this.notify2)) {
                n = n % 6 + 1;
            }

            this.notify2 = "mcfriend.ask." + which + "." + n;
            this.notify3++;
            player.displayClientMessage(Component.translatable(this.notify2, new Object[]{Component.keybind("key.mcfriend.wheel")}).withStyle(ChatFormatting.GREEN), false);
            McFriend.LOGGER.info("Боря: оповещение тебе в чат — {}", this.notify2);
        }
    }

    static long day(ServerLevel world3) {
        return world3.getDayTime() / 24000L;
    }

    void tick(BoryaEntity who, boolean inPlaceInMine) {
        if (who.level() instanceof ServerLevel world3) {
            if (inPlaceInMine) {
                this.dayInMine = day(world3);
            }

            if (Sleep.nights(world3)
                && who.tasks().current() instanceof Fight
                && this.nightsBrawl != day(world3)
                && who.level()
                        .getNearestPlayer(who.getX(), who.getY(), who.getZ(), 32.0, who2 -> EntitySelector.NO_SPECTATORS.test(who2) && who2.isAlive())
                    != null) {
                this.nightsBrawl = day(world3);
                McFriend.LOGGER.info("Боря: ночью дерусь, а ты рядом — дрались вместе: этой и следующей ночью тренироваться не прошусь");
            }
        }
    }

    public boolean askedBrawl() {
        return this.askedBrawl;
    }

    boolean timeToBrawl(BoryaEntity who) {
        if (who.level() instanceof ServerLevel world3 && who.tickCount >= 40 && OpenSkills.fight() && !FightProgress.take("м3") && Sleep.nights(world3)) {
            long nights = day(world3);
            if (this.nightsLot != nights) {
                this.nightsLot = nights;
                this.wantsBrawl = !ON_PREP_WALL && who.getRandom().nextBoolean();
                McFriend.LOGGER.info("Боря: жребий ночи {} — тренироваться драться {}", nights, this.wantsBrawl ? "попрошусь" : "не прошусь");
            }

            if (this.nightsBrawl > nights) {
                McFriend.LOGGER.info("Боря: ночь драки {} позже сегодняшней {} — время мира отмотали назад, забываю её", this.nightsBrawl, nights);
                this.nightsBrawl = -1L;
            }

            if (!this.wantsBrawl || this.nightsBrawl >= 0L && this.nightsBrawl >= nights - 1L) {
                return false;
            } else if (!who.isSleeping()
                && !who.inFaint()
                && !who.perished()
                && !who.ordered()
                && withoutDoes(who)
                && !(who.meters().value("сытость") < 5.0)
                && !Tiredness.tired(who)
                && !who.mine().cannotBehindByYou()
                && !who.mine().locked()
                && !Wheel.waitAnswer(who)) {
                Player you = youNearby(who);
                return you != null && !Where.underGround(world3, who.blockPosition()) && !Where.underGround(world3, you.blockPosition());
            } else {
                return false;
            }
        } else {
            return false;
        }
    }

    void beganNights() {
        this.askedBrawl = true;
    }

    void askedNights(BoryaEntity who) {
        this.askedBrawl = false;
        this.wantsBrawl = false;
        if (who.level() instanceof ServerLevel world3) {
            this.nightsRequestWord = day(world3);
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
        return this.nightsRequestWord >= 0L && who.level() instanceof ServerLevel world3 && this.nightsRequestWord == day(world3) && Sleep.nights(world3);
    }

    public boolean wantedBrawl(BoryaEntity who) {
        return this.trainingNights(who) && this.nightsBrawl != this.nightsRequestWord;
    }

    public void lotNights(BoryaEntity who, boolean fellOut) {
        if (who.level() instanceof ServerLevel world3) {
            this.nightsLot = day(world3);
            this.wantsBrawl = fellOut;
            this.askedBrawl = false;
            this.nightsRequestWord = -1L;
            this.nightsBrawl = -1L;
        }
    }

    public void pastTenseNightsBrawl(BoryaEntity who) {
        if (who.level() instanceof ServerLevel world3) {
            this.nightsBrawl = day(world3) - 1L;
        }
    }

    public boolean brawlThisNights(BoryaEntity who) {
        return this.nightsBrawl >= 0L && who.level() instanceof ServerLevel world3 && this.nightsBrawl == day(world3);
    }

    public boolean askedInMine() {
        return this.asked2;
    }

    public boolean waitAnswerInMine() {
        return this.asked2 && this.waitAnswer;
    }

    private static Player youNearby(BoryaEntity who) {
        Player you = who.level()
            .getNearestPlayer(who.getX(), who.getY(), who.getZ(), 16.0, who2 -> EntitySelector.NO_SPECTATORS.test(who2) && who2.isAlive());
        return you != null && !you.isSleeping() ? you : null;
    }

    private static boolean withoutDoes(BoryaEntity who) {
        Task now2 = who.tasks().current();
        return now2 == null || now2 instanceof NothingToDo || now2 instanceof Follow behind && behind.standsNearby(who);
    }

    boolean timeToInMine(BoryaEntity who) {
        if (who.level() instanceof ServerLevel world3 && who.tickCount >= 40 && OpenSkills.mine() && !MineProgress.take("сам") && !Appearance.firstBottom(world3)) {
            long today = day(world3);
            if (this.dayLot != today) {
                this.dayLot = today;
                this.wantsInMine = !ON_PREP_WALL && who.getRandom().nextBoolean();
                McFriend.LOGGER.info("Боря: жребий дня {} — в шахту сегодня {}", today, this.wantsInMine ? "попрошусь" : "не прошусь");
            }

            if (this.dayInMine > today) {
                McFriend.LOGGER.info("Боря: день в шахте {} позже сегодняшнего {} — время мира отмотали назад, забываю его", this.dayInMine, today);
                this.dayInMine = -1L;
            }

            if (!this.wantsInMine) {
                return false;
            } else {
                long hour = world3.getDayTime() % 24000L;
                if (hour < 1000L || hour >= 11000L || this.dayInMine >= today - 1L && this.dayInMine >= 0L) {
                    return false;
                } else if (!who.isSleeping()
                    && !who.inFaint()
                    && !who.perished()
                    && !who.ordered()
                    && withoutDoes(who)
                    && !who.weather().outsideRain()
                    && !(who.meters().value("сытость") < 5.0)
                    && !Tiredness.step(who)
                    && !who.mine().cannotBehindByYou()
                    && !who.mine().locked()
                    && !Wheel.waitAnswer(who)) {
                    Player you = youNearby(who);
                    return you != null && !Where.underGround(world3, who.blockPosition()) && !Where.underGround(world3, you.blockPosition());
                } else {
                    return false;
                }
            }
        } else {
            return false;
        }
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
        if (this.waitAnswerInMine()) {
            this.ended();
            if (went) {
                who.flip("ходить за мной", true);
                Remark.say2(who, Lines.MINE_DAY_I_WILL_GO, null);
                McFriend.LOGGER.info("Боря: колесо — «Пошли»: «Иди за мной» включена, идём в шахту");
            } else {
                Remark.say2(who, Lines.MINE_DAY_NO, null);
                McFriend.LOGGER.info("Боря: колесо — «Нет»: в шахту сегодня больше не прошусь");
            }
        }
    }

    void keptQuiet(BoryaEntity who) {
        if (this.asked2) {
            boolean willSay = Remark.say2(who, Lines.MINE_DAY_NO, null);
            this.ended();
            McFriend.LOGGER
                .info(
                    "Боря: просился в шахту — не ответил за {} секунд: как «Нет», {}; сегодня больше не прошусь",
                    20L,
                    willSay ? "фраза, как на «Нет»" : "фразу сказать не вышло"
                );
        }
    }

    void notAnswer(BoryaEntity who, String whySo) {
        if (this.asked2) {
            this.ended();
            McFriend.LOGGER.info("Боря: просился в шахту — {}: как «Нет», молча; сегодня больше не прошусь", whySo);
        }
    }

    public void lot(BoryaEntity who, boolean fellOut) {
        if (who.level() instanceof ServerLevel world3) {
            this.dayLot = day(world3);
            this.wantsInMine = fellOut;
            this.asked2 = false;
            this.waitAnswer = false;
            this.waitAnswerWith = -1L;
            this.dayInMine = -1L;
        }
    }

    public void yesterdayInMine(BoryaEntity who) {
        if (who.level() instanceof ServerLevel world3) {
            this.dayInMine = day(world3) - 1L;
        }
    }

    public boolean wantsInMine() {
        return this.wantsInMine;
    }

    void save(CompoundTag tag) {
        tag.putLong("СамДеньЖребия", this.dayLot);
        tag.putBoolean("СамХочетВШахту", this.wantsInMine);
        tag.putLong("СамДеньВШахте", this.dayInMine);
        tag.putLong("СамНочьЖребия", this.nightsLot);
        tag.putBoolean("СамХочетДраться", this.wantsBrawl);
        tag.putLong("СамНочьПросьбы", this.nightsRequestWord);
        tag.putLong("СамНочьДраки", this.nightsBrawl);
    }

    void load(CompoundTag tag) {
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
