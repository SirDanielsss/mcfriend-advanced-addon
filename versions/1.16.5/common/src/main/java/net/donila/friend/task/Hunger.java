/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.task;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.text.TranslatableText;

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
import net.donila.friend.task.Foe;
import net.donila.friend.task.Task;
import net.donila.friend.task.Eat;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.world.World;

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
        World world = who.getEntityWorld();
        if (!(world instanceof ServerWorld)) {
            return;
        }
        ServerWorld world3 = (ServerWorld)world;
        BoryaEntity.PickedUp pickedUp = who.pickedUp();
        if (pickedUp != null && pickedUp.whenName() > this.sawTo) {
            ArrayList<BoryaEntity.PickedUp> newOne = new ArrayList<BoryaEntity.PickedUp>();
            for (BoryaEntity.PickedUp p : who.picksUp()) {
                if (p.whenName() <= this.sawTo) continue;
                newOne.add(p);
            }
            this.sawTo = pickedUp.whenName();
            this.far2(who, newOne, world3.getTime());
        }
        double sated = who.meters().value("сытость");
        Meter satiety = who.meters().get("сытость");
        if (satiety != null) {
            satiety.speed(who.isSleeping() ? 0.5 : 1.0);
        }
        if (sated < 5.0) {
            if (!this.hunger) {
                this.hunger = true;
                this.atOnceNowAsked = !who.getScoreboardTags().contains(WITHOUT_LOT) && who.getEntityWorld().random.nextInt(10) == 0;
                this.ateWithButton = false;
            }
            if (who.age % 20 == 0) {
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
            for (ServerPlayerEntity you : world3.getServer().getPlayerManager().getPlayerList()) {
                you.sendMessage((Text)new TranslatableText((String)"mcfriend.hungry").formatted(Formatting.RED), false);
            }
        }
        if (sated <= 0.0 && who.isAlive() && !who.perished() && !who.isSleeping() && who.getHealth() > 1.0f && who.age % 80 == 0) {
            who.damage(DamageSource.STARVE, Math.min(1.0f, who.getHealth() - 1.0f));
        }
        if (this.ateWithButton && !(who.tasks().current() instanceof Eat)) {
            if (!who.switched("ходить за мной")) {
                this.ateWithButton = false;
            } else {
                PlayerEntity you = world3.getClosestPlayer(who.getX(), who.getY(), who.getZ(), 8.0, who2 -> !who2.isSpectator() && who2.isAlive());
                if (you != null && who.canSee((Entity)you)) {
                    this.ateWithButton = false;
                    Remark.say2(who, Lines.FOOD_ATE, null);
                }
            }
        }
    }

    private void far2(BoryaEntity who, List<BoryaEntity.PickedUp> newOne, long now2) {
        Eat eat;
        Task task;
        PlayerEntity offFrom = null;
        ArrayList<BoryaEntity.PickedUp> food = new ArrayList<BoryaEntity.PickedUp>();
        for (BoryaEntity.PickedUp pickedUp : newOne) {
            if (pickedUp.offFrom() == null || pickedUp.offFrom().isSpectator() || !Eat.mayFromHand(pickedUp.what()) || offFrom != null && pickedUp.offFrom() != offFrom) continue;
            if (who.fish().task2(pickedUp)) {
                McFriend.LOGGER.info("Боря: {} — рыба в минуту после «сколько дашь рыбы», про еду молчу", pickedUp.what().getName().getString());
                continue;
            }
            offFrom = pickedUp.offFrom();
            food.add(pickedUp);
        }
        if (food.isEmpty() || this.waitOffFrom != null || (task = who.tasks().current()) instanceof Eat && (eat = (Eat)task).asked3()) {
            return;
        }
        BoryaEntity.PickedUp first = (BoryaEntity.PickedUp)food.get(0);
        if (this.pieceOffFrom != null && this.pieceOffFrom.equals(offFrom.getUuid()) && first.whenName() - this.pieceIn <= 600L) {
            this.pieceOffFrom = null;
            this.pieceFar = first;
            McFriend.LOGGER.info("Боря: ты дал {} на «дашь откусить?» — съем сразу и спасибо", first.what().getName().getString());
            return;
        }
        StringBuilder stringBuilder = new StringBuilder();
        double arrived = 0.0;
        for (BoryaEntity.PickedUp pickedUp : food) {
            stringBuilder.append(stringBuilder.isEmpty() ? "" : ", ").append(pickedUp.what().getCount()).append(' ').append(pickedUp.what().getName().getString());
            if (!Eat.maySelf(pickedUp.what())) continue;
            arrived += Food.restores(pickedUp.what()) * (double)pickedUp.what().getCount();
        }
        if (who.angry() || who.isSleeping() || who.inFaint() || Foe.nearbyDangerous(who)) {
            McFriend.LOGGER.info("Боря: ты дал {} без просьбы — не до того, молча", stringBuilder);
            return;
        }
        double was = Eat.stock(who) - arrived;
        if (was < 10.0) {
            who.answer2(Lines.FOOD_WITHOUT_REQUEST_WORD, offFrom);
        } else if (was >= 30.0) {
            who.answer2(Lines.FOOD_WITHOUT_REQUEST_WORD_MANY, offFrom);
        }
        McFriend.LOGGER.info("Боря: ты дал {} без просьбы, еды у меня было на {} — {}", new Object[]{stringBuilder, String.format(Locale.ROOT, "%.1f", was), was < 10.0 ? "спасибо" : (was >= 30.0 ? "и так много" : "молча")});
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
        return this.askedIn < 0L || now2 - this.askedIn >= (who.getScoreboardTags().contains(ASKED_FAST) ? 500L : 6000L);
    }

    private void withoutYouDat(BoryaEntity who, ServerWorld world3) {
        long now2 = world3.getTime();
        if (Eat.nearby(who, world3) == null) {
            if (this.withoutYouDatWith < 0L) {
                this.withoutYouDatWith = now2;
            }
            return;
        }
        if (this.waitWould(who, now2)) {
            this.waitYouDat = true;
            McFriend.LOGGER.info("Боря: голоден, тебя не было {} с, ты вернулся — попрошу «наконец-то!»", ((now2 - this.withoutYouDatWith) / 20L));
            Hunger.withoutLeftPlace(who);
        }
        this.withoutYouDatWith = -1L;
    }

    private static void withoutLeftPlace(BoryaEntity who) {
        if (Lines.MINE_LEFT_PLACE.equals(who.willSayWhenYouWillCome())) {
            who.willSayWhenYouWillCome(null, null, 0L);
        }
    }

    boolean waitWould(BoryaEntity who, long now2) {
        return this.hunger && this.withoutYouDatWith >= 0L && now2 - this.withoutYouDatWith >= (who.getScoreboardTags().contains(WAIT_FAST) ? 400L : 2400L);
    }

    boolean waitYouDat() {
        return this.waitYouDat;
    }

    void waitedUntil(BoryaEntity who) {
        this.waitYouDat = false;
        this.withoutYouDatWith = -1L;
        Hunger.withoutLeftPlace(who);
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

    public void answerNo(PlayerEntity you) {
        if (this.waitOffFrom != null && this.waitOffFrom.equals(you.getUuid())) {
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

    public void save(NbtCompound tag) {
        tag.putLong("ГолодПросилВ", this.askedIn);
        tag.putBoolean("ГолодСообщил", this.reported);
        tag.putLong("ГолодБезТебяС", this.withoutYouDatWith);
        tag.putBoolean("ГолодЖдалТебя", this.waitYouDat);
    }

    public void load(NbtCompound tag, long now2) {
        this.askedIn = tag.contains("ГолодПросилВ") ? Math.min(tag.getLong("ГолодПросилВ"), now2) : -1L;
        this.reported = tag.getBoolean("ГолодСообщил");
        this.withoutYouDatWith = tag.contains("ГолодБезТебяС") && tag.getLong("ГолодБезТебяС") >= 0L ? Math.min(tag.getLong("ГолодБезТебяС"), now2) : -1L;
        this.waitYouDat = tag.getBoolean("ГолодЖдалТебя");
    }
}

