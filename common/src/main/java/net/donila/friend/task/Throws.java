package net.donila.friend.task;

import java.util.ArrayDeque;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.Map.Entry;
import java.util.function.Predicate;
import net.donila.friend.McFriend;
import net.donila.friend.debug.TryGift;
import net.donila.friend.entity.BoryaEntity;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.ItemTags;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

public final class Throws {
    public static final double THRESHOLD = 0.65;
    static final double BASIS = -3.0;
    static final double GAZE = 2.5;
    static final double NEAREST = 1.5;
    static final double FALLEN = 1.5;
    static final double STANDS = 1.0;
    static final double CORNER_YES = 15.0;
    static final double CORNER_NO = 60.0;
    static final double FAR_YES = 3.0;
    static final double FAR_NO = 8.0;
    static final double FALLEN_YES = 1.5;
    static final double FALLEN_NO = 3.5;
    static final double SPEED_YES = 1.0;
    static final double SPEED_NO = 5.0;
    static final double NOTICED = 16.0;
    static final int LIE_DOWN_LONG = 30;
    static final int LOOK = 20;
    static final double FORGETS_FAR = 24.0;
    static final int FORGETS_AFTER = 6000;
    static final int TRACK = 6;
    private final Map<UUID, Throws.Throw> all = new LinkedHashMap<>();
    private final Map<UUID, ArrayDeque<Vec3>> track = new HashMap<>();

    public void tick(BoryaEntity who) {
        if (who.level() instanceof ServerLevel world3) {
            long var12 = world3.getGameTime();

            for (Player you : world3.players()) {
                ArrayDeque<Vec3> TRACK = this.track.computeIfAbsent(you.getUUID(), u -> new ArrayDeque<>());
                if (you.distanceTo(who) > 32.0) {
                    TRACK.clear();
                } else {
                    TRACK.addLast(you.position());

                    while (TRACK.size() > 6) {
                        TRACK.removeFirst();
                    }
                }
            }

            for (ItemEntity e : world3.getEntitiesOfClass(
                ItemEntity.class, who.getBoundingBox().inflate(16.0), in -> in.isAlive() && in.getAge() <= 2 && in.getOwner() instanceof Player
            )) {
                if (!this.all.containsKey(e.getUUID()) && e.getOwner() instanceof Player you && !you.isSpectator()) {
                    Throws.Judgment judgment = requestWord(who, e.getItem(), var12) ? Throws.Judgment.REQUEST_WORD : Throws.Judgment.FLIES;
                    this.all.put(e.getUUID(), new Throws.Throw(e, you, corner2(you, who), you.distanceTo(who), this.speed(you), judgment, var12));
                    if (judgment == Throws.Judgment.REQUEST_WORD) {
                        boolean search2 = who.tasks().current() instanceof Eat eat && !eat.asked3() && eat.searchOneself(who);
                        McFriend.LOGGER
                            .info("Боря: {} от тебя — {}, беру без суда", e.getItem().getHoverName().getString(), search2 ? "голоден, ищу еду" : "это я сам просил");
                    }
                }
            }

            Iterator<Entry<UUID, Throws.Throw>> it = this.all.entrySet().iterator();

            while (it.hasNext()) {
                Throws.Throw b = it.next().getValue();
                ItemEntity e = b.thing2;
                if (!e.isAlive() || e.level() != world3 || e.distanceTo(who) > 24.0 || e.getAge() > 6000) {
                    it.remove();
                } else if (b.judgment == Throws.Judgment.FLIES) {
                    boolean lay = e.onGround()
                        || e.isInWater()
                        || e.getAge() > 5 && e.getDeltaMovement().lengthSqr() < 4.0E-4
                        || e.getAge() >= 30
                        || !e.hasPickUpDelay();
                    if (lay) {
                        this.judgment2(who, b, var12);
                    }
                }
            }
        }
    }

    private void judgment2(BoryaEntity who, Throws.Throw b, long now2) {
        double dx = b.thing2.getX() - who.getX();
        double dz = b.thing2.getZ() - who.getZ();
        b.fallen = Math.sqrt(dx * dx + dz * dz);
        double gaze = 2.5 * share2(b.corner2, 15.0, 60.0);
        double nearest = 1.5 * share2(b.far, 3.0, 8.0);
        double nearby = 1.5 * share2(b.fallen, 1.5, 3.5);
        double STANDS = 1.0 * share2(b.speed, 1.0, 5.0);
        b.percent = 1.0 / (1.0 + Math.exp(-(-3.0 + gaze + nearest + nearby + STANDS)));
        b.judgment = b.percent >= 0.65 ? Throws.Judgment.GIFT : Throws.Judgment.TRASH;
        b.judgmentIn = now2;
        String what = b.thing2.getItem().getHoverName().getString();
        McFriend.LOGGER
            .info(
                "Боря: {} — {} {}% (повёрнут {}°, ты в {} бл, легла в {} бл, шёл {} бл/с)",
                new Object[]{
                    what,
                    b.judgment == Throws.Judgment.GIFT ? "подарок" : "мусор, не беру",
                    Math.round(b.percent * 100.0),
                    String.format(Locale.ROOT, "%.0f", b.corner2),
                    String.format(Locale.ROOT, "%.1f", b.far),
                    String.format(Locale.ROOT, "%.1f", b.fallen),
                    String.format(Locale.ROOT, "%.1f", b.speed)
                }
            );
        if (who.getTags().contains("mcfriend.proba_podarka")) {
            TryGift.say2(b.who2, what, b.percent, b.judgment == Throws.Judgment.GIFT, b.corner2, gaze, b.far, nearest, b.fallen, nearby, b.speed, STANDS);
        }
    }

    static boolean requestWord(BoryaEntity who, ItemStack s, long now2) {
        if (!s.has(DataComponents.FOOD)
            || !(who.tasks().current() instanceof Eat eat && (eat.asked3() || eat.searchOneself(who) && Eat.mayFromHand(s)))
                && !who.hunger().pieceWait(now2)) {
            if (s.is(ItemTags.AXES) && Tools.waitAxe(who)) {
                return true;
            } else if (who.stockTree().asked3(who, s) || who.stockIron().asked3(who, s)) {
                return true;
            } else {
                return !who.gear().wait2() || (who.gear().waitArmor() ? !(s.getItem() instanceof ArmorItem) : !s.is(ItemTags.SWORDS))
                    ? Fish.fish(s) && who.fish().wait2(now2)
                    : true;
            }
        } else {
            return true;
        }
    }

    static double corner2(Player you, Entity toward) {
        double dx = toward.getX() - you.getX();
        double dz = toward.getZ() - you.getZ();
        if (dx * dx + dz * dz < 1.0E-4) {
            return 0.0;
        }

        double must = Math.toDegrees(Math.atan2(-dx, dz));
        return Math.abs(Mth.wrapDegrees(you.getYRot() - must));
    }

    double speed(Player you) {
        ArrayDeque<Vec3> TRACK = this.track.get(you.getUUID());
        if (TRACK != null && TRACK.size() >= 2) {
            Vec3 was = TRACK.peekFirst();
            Vec3 became = TRACK.peekLast();
            double dx = became.x - was.x;
            double dz = became.z - was.z;
            return Math.sqrt(dx * dx + dz * dz) * 20.0 / (TRACK.size() - 1);
        } else {
            return 0.0;
        }
    }

    static double share2(double x, double yes, double no) {
        return Mth.clamp((no - x) / (no - yes), 0.0, 1.0);
    }

    public boolean trash(ItemEntity e) {
        Throws.Throw b = this.all.get(e.getUUID());
        return b != null && b.judgment == Throws.Judgment.TRASH;
    }

    public boolean waitJudgment(ItemEntity e) {
        Throws.Throw b = this.all.get(e.getUUID());
        return b != null && b.judgment == Throws.Judgment.FLIES;
    }

    public Boolean judgment(ItemEntity e) {
        Throws.Throw b = this.all.get(e.getUUID());
        return b != null && b.judgment != Throws.Judgment.FLIES ? b.take2() : null;
    }

    public ItemEntity nearestGift(BoryaEntity who, Predicate<ItemStack> which2) {
        ItemEntity nearest2 = null;

        for (Throws.Throw b : this.all.values()) {
            ItemEntity e = b.thing2;
            if (b.take2()
                && !b.cannotReach
                && e.isAlive()
                && which2.test(e.getItem())
                && Pickup.lying(e)
                && !Pickup.tookOut2(who, e)
                && !(e.distanceTo(who) > 8.0)
                && (nearest2 == null || e.distanceToSqr(who) < nearest2.distanceToSqr(who))) {
                nearest2 = e;
            }
        }

        return nearest2;
    }

    public void cannotReach(ItemEntity e) {
        Throws.Throw b = this.all.get(e.getUUID());
        if (b != null) {
            b.cannotReach = true;
        }
    }

    public ItemEntity look(long now2) {
        Throws.Throw last = null;

        for (Throws.Throw b : this.all.values()) {
            boolean look = b.judgment == Throws.Judgment.FLIES
                || b.judgment == Throws.Judgment.REQUEST_WORD && now2 - b.throwIn <= 50L
                || b.judgmentIn >= 0L && now2 - b.judgmentIn <= 20L;
            if (look && b.thing2.isAlive() && (last == null || b.throwIn >= last.throwIn)) {
                last = b;
            }
        }

        return last != null ? last.thing2 : null;
    }

    public boolean trashNearby(Player you, BoryaEntity who) {
        for (Throws.Throw b : this.all.values()) {
            if (b.judgment == Throws.Judgment.TRASH && b.who2 == you && b.thing2.isAlive() && b.thing2.distanceTo(who) <= 8.0) {
                return true;
            }
        }

        return false;
    }

    public int thisYouDat(Player you, BoryaEntity who) {
        int became = 0;

        for (Throws.Throw b : this.all.values()) {
            if (b.judgment == Throws.Judgment.TRASH && b.who2 == you && b.thing2.isAlive() && b.thing2.distanceTo(who) <= 8.0) {
                b.judgment = Throws.Judgment.GIFT;
                b.cannotReach = false;
                became++;
            }
        }

        McFriend.LOGGER.info("Боря: «Это тебе» — {} мусорных стали подарками", became);
        return became;
    }

    public static final class Throw {
        final ItemEntity thing2;
        final Player who2;
        final double corner2;
        final double far;
        final double speed;
        Throws.Judgment judgment;
        double percent = -1.0;
        double fallen = -1.0;
        long judgmentIn = -1L;
        long throwIn;
        boolean cannotReach;

        Throw(ItemEntity thing2, Player who2, double corner2, double far, double speed, Throws.Judgment judgment, long throwIn) {
            this.thing2 = thing2;
            this.who2 = who2;
            this.corner2 = corner2;
            this.far = far;
            this.speed = speed;
            this.judgment = judgment;
            this.throwIn = throwIn;
        }

        boolean take2() {
            return this.judgment == Throws.Judgment.GIFT || this.judgment == Throws.Judgment.REQUEST_WORD;
        }
    }

    public enum Judgment {
        FLIES,
        GIFT,
        TRASH,
        REQUEST_WORD;
    }
}
