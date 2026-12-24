package net.donila.friend.task;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.UUID;
import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.food.Food;
import net.donila.friend.meter.Meter;
import net.donila.friend.talk.Lines;
import net.donila.friend.talk.Remark;
import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;

public final class Hunger {
    static final long ASKED_NOT_OFTEN = 6000L;
    static final long WAIT_LONG = 2400L;
    public static final String WAIT_FAST = "голод_ждал_быстро";
    static final long WAIT_FAST_TICK = 400L;
    public static final String ASKED_FAST = "голод_просит_быстро";
    static final long ASKED_FAST_TICK = 500L;
    private long withoutYouDatWith = -1L;
    private boolean waitYouDat;
    public static final double QUITE = 2.0;
    static final int LOSES_EVERY = 80;
    public static final String WITHOUT_GO_AROUND = "голод_без_обхода";
    public static final String WITHOUT_LOT = "голод_без_жребия";
    private long askedIn = -1L;
    private boolean reported;
    private boolean hunger;
    private boolean atOnceNowAsked;
    private boolean leaveWithButton;
    private boolean ateWithButton;
    private long goAroundIn = -1L;
    static final long GO_AROUND_NOT_OFTEN = 6000L;
    static final double ATE_NEARBY = 8.0;
    private boolean nowhere;
    private UUID waitOffFrom;
    private boolean answerNo2;
    private UUID pieceOffFrom;
    private long pieceIn = -4611686018427387904L;
    private BoryaEntity.PickedUp pieceFar;
    static final long PIECE_WAIT = 600L;
    static final long PIECE_NOT_OFTEN = 1200L;
    private long sawTo = Long.MIN_VALUE;
    static final double STRIPE = 10.0;

    public void tick(BoryaEntity who) {
        if (who.level() instanceof ServerLevel world3) {
            BoryaEntity.PickedUp pickedUp = who.pickedUp();
            if (pickedUp != null && pickedUp.whenName() > this.sawTo) {
                List<BoryaEntity.PickedUp> newOne = new ArrayList<>();

                for (BoryaEntity.PickedUp p : who.picksUp()) {
                    if (p.whenName() > this.sawTo) {
                        newOne.add(p);
                    }
                }

                this.sawTo = pickedUp.whenName();
                this.far2(who, newOne, world3.getGameTime());
            }

            double sated = who.meters().value("сытость");
            Meter satiety = who.meters().get("сытость");
            if (satiety != null) {
                satiety.speed(who.isSleeping() ? 0.5 : 1.0);
            }

            if (sated < 5.0) {
                if (!this.hunger) {
                    this.hunger = true;
                    this.atOnceNowAsked = !who.getTags().contains("голод_без_жребия") && who.getRandom().nextInt(10) == 0;
                    this.ateWithButton = false;
                }

                if (who.tickCount % 20 == 0) {
                    this.withoutYouDat(who, world3);
                }
            } else {
                this.hunger = false;
                this.atOnceNowAsked = false;
                this.goAroundIn = -1L;
                this.nowhere = false;
                this.withoutYouDatWith = -1L;
                this.waitYouDat = false;
            }

            if (sated >= 2.0) {
                this.reported = false;
            } else if (!this.reported && this.nowhere && !who.perished() && Eat.choice(who, sated).isEmpty() && !(who.tasks().current() instanceof Eat)) {
                this.reported = true;
                McFriend.LOGGER.info("Боря: голоден, сытость {}, еды не достать — в чат", String.format(Locale.ROOT, "%.1f", sated));

                for (ServerPlayer you : world3.getServer().getPlayerList().getPlayers()) {
                    you.displayClientMessage(Component.translatable("mcfriend.hungry").withStyle(ChatFormatting.RED), false);
                }
            }

            if (sated <= 0.0 && who.isAlive() && !who.perished() && !who.isSleeping() && who.getHealth() > 1.0F && who.tickCount % 80 == 0) {
                who.hurt(who.damageSources().starve(), Math.min(1.0F, who.getHealth() - 1.0F));
            }

            if (this.ateWithButton && !(who.tasks().current() instanceof Eat)) {
                if (!who.switched("ходить за мной")) {
                    this.ateWithButton = false;
                } else {
                    Player you = world3.getNearestPlayer(who.getX(), who.getY(), who.getZ(), 8.0, who2 -> !who2.isSpectator() && who2.isAlive());
                    if (you != null && who.hasLineOfSight(you)) {
                        this.ateWithButton = false;
                        Remark.say2(who, Lines.FOOD_ATE, null);
                    }
                }
            }
        }
    }

    private void far2(BoryaEntity who, List<BoryaEntity.PickedUp> newOne, long now2) {
        Player offFrom = null;
        List<BoryaEntity.PickedUp> food = new ArrayList<>();

        for (BoryaEntity.PickedUp p : newOne) {
            if (p.offFrom() != null && !p.offFrom().isSpectator() && Eat.mayFromHand(p.what()) && (offFrom == null || p.offFrom() == offFrom)) {
                if (who.fish().task2(p)) {
                    McFriend.LOGGER.info("Боря: {} — рыба в минуту после «сколько дашь рыбы», про еду молчу", p.what().getHoverName().getString());
                } else {
                    offFrom = p.offFrom();
                    food.add(p);
                }
            }
        }

        if (!food.isEmpty() && this.waitOffFrom == null && !(who.tasks().current() instanceof Eat eat && eat.asked3())) {
            BoryaEntity.PickedUp first = food.get(0);
            if (this.pieceOffFrom != null && this.pieceOffFrom.equals(offFrom.getUUID()) && first.whenName() - this.pieceIn <= 600L) {
                this.pieceOffFrom = null;
                this.pieceFar = first;
                McFriend.LOGGER.info("Боря: ты дал {} на «дашь откусить?» — съем сразу и спасибо", first.what().getHoverName().getString());
            } else {
                StringBuilder what = new StringBuilder();
                double arrived = 0.0;

                for (BoryaEntity.PickedUp p : food) {
                    what.append(what.isEmpty() ? "" : ", ").append(p.what().getCount()).append(' ').append(p.what().getHoverName().getString());
                    if (Eat.maySelf(p.what())) {
                        arrived += Food.restores(p.what()) * p.what().getCount();
                    }
                }

                if (!who.angry() && !who.isSleeping() && !who.inFaint() && !Foe.nearbyDangerous(who)) {
                    double was = Eat.stock(who) - arrived;
                    if (was < 10.0) {
                        who.answer2(Lines.FOOD_WITHOUT_REQUEST_WORD, offFrom);
                    } else if (was >= 30.0) {
                        who.answer2(Lines.FOOD_WITHOUT_REQUEST_WORD_MANY, offFrom);
                    }

                    McFriend.LOGGER
                        .info(
                            "Боря: ты дал {} без просьбы, еды у меня было на {} — {}",
                            new Object[]{what, String.format(Locale.ROOT, "%.1f", was), was < 10.0 ? "спасибо" : (was >= 30.0 ? "и так много" : "молча")}
                        );
                } else {
                    McFriend.LOGGER.info("Боря: ты дал {} без просьбы — не до того, молча", what);
                }
            }
        }
    }

    boolean pieceWait(long now2) {
        return this.pieceOffFrom != null && now2 - this.pieceIn <= 600L;
    }

    boolean mayPiece(long now2) {
        return now2 - this.pieceIn >= 1200L;
    }

    void piece(UUID whomDat, long now2) {
        this.pieceOffFrom = whomDat;
        this.pieceIn = now2;
    }

    BoryaEntity.PickedUp pieceFar() {
        return this.pieceFar;
    }

    BoryaEntity.PickedUp takePiece() {
        BoryaEntity.PickedUp p = this.pieceFar;
        this.pieceFar = null;
        return p;
    }

    boolean mayAsked(BoryaEntity who, long now2) {
        return this.askedIn < 0L || now2 - this.askedIn >= (who.getTags().contains("голод_просит_быстро") ? 500L : 6000L);
    }

    private void withoutYouDat(BoryaEntity who, ServerLevel world3) {
        long now2 = world3.getGameTime();
        if (Eat.nearby(who, world3) == null) {
            if (this.withoutYouDatWith < 0L) {
                this.withoutYouDatWith = now2;
            }
        } else {
            if (this.waitWould(who, now2)) {
                this.waitYouDat = true;
                McFriend.LOGGER.info("Боря: голоден, тебя не было {} с, ты вернулся — попрошу «наконец-то!»", (now2 - this.withoutYouDatWith) / 20L);
                withoutLeftPlace(who);
            }

            this.withoutYouDatWith = -1L;
        }
    }

    private static void withoutLeftPlace(BoryaEntity who) {
        if (Lines.MINE_LEFT_PLACE.equals(who.willSayWhenYouWillCome())) {
            who.willSayWhenYouWillCome(null, null, 0L);
        }
    }

    boolean waitWould(BoryaEntity who, long now2) {
        return this.hunger && this.withoutYouDatWith >= 0L && now2 - this.withoutYouDatWith >= (who.getTags().contains("голод_ждал_быстро") ? 400L : 2400L);
    }

    boolean waitYouDat() {
        return this.waitYouDat;
    }

    void waitedUntil(BoryaEntity who) {
        this.waitYouDat = false;
        this.withoutYouDatWith = -1L;
        withoutLeftPlace(who);
    }

    void didNotAsk() {
        this.askedIn = -1L;
    }

    void asked(long now2) {
        this.askedIn = now2;
    }

    boolean atOnceNowAsked() {
        return this.atOnceNowAsked;
    }

    void nowhere(boolean nowhere) {
        this.nowhere = nowhere;
    }

    public boolean waitAnswer() {
        return this.waitOffFrom != null;
    }

    public void answerNo(Player you) {
        if (this.waitOffFrom != null && this.waitOffFrom.equals(you.getUUID())) {
            this.answerNo2 = true;
        }
    }

    void wait2(UUID whomGen) {
        this.waitOffFrom = whomGen;
        this.answerNo2 = false;
    }

    void notWait() {
        this.waitOffFrom = null;
        this.answerNo2 = false;
    }

    boolean answerNo2() {
        return this.answerNo2;
    }

    boolean leaveWithButton() {
        return this.leaveWithButton;
    }

    void leaveWithButton(boolean leave2) {
        this.leaveWithButton = leave2;
    }

    void ateWithButton(boolean ate) {
        this.ateWithButton = ate;
    }

    boolean goAroundRecently(long now2) {
        return this.goAroundIn >= 0L && now2 - this.goAroundIn < 6000L;
    }

    void goAround(long now2) {
        this.goAroundIn = now2;
    }

    public void save(CompoundTag tag) {
        tag.putLong("ГолодПросилВ", this.askedIn);
        tag.putBoolean("ГолодСообщил", this.reported);
        tag.putLong("ГолодБезТебяС", this.withoutYouDatWith);
        tag.putBoolean("ГолодЖдалТебя", this.waitYouDat);
    }

    public void load(CompoundTag tag, long now2) {
        this.askedIn = tag.contains("ГолодПросилВ") ? Math.min(tag.getLong("ГолодПросилВ"), now2) : -1L;
        this.reported = tag.getBoolean("ГолодСообщил");
        this.withoutYouDatWith = tag.contains("ГолодБезТебяС") && tag.getLong("ГолодБезТебяС") >= 0L ? Math.min(tag.getLong("ГолодБезТебяС"), now2) : -1L;
        this.waitYouDat = tag.getBoolean("ГолодЖдалТебя");
    }
}
