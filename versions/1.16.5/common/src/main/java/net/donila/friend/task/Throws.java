/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.task;
import net.minecraft.item.SwordItem;
import net.donila.friend.shim.ItemOwner;
import net.minecraft.item.AxeItem;

import java.util.ArrayDeque;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.function.Predicate;
import net.donila.friend.McFriend;
import net.donila.friend.debug.TryGift;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.task.Pickup;
import net.donila.friend.task.Task;
import net.donila.friend.task.Tools;
import net.donila.friend.task.Eat;
import net.donila.friend.task.Fish;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ArmorItem;
import net.minecraft.item.ItemStack;
import net.minecraft.tag.ItemTags;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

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
    private final Map<UUID, Throw> all = new LinkedHashMap<UUID, Throw>();
    private final Map<UUID, ArrayDeque<Vec3d>> track = new HashMap<UUID, ArrayDeque<Vec3d>>();

    public void tick(BoryaEntity who) {
        World world = who.getEntityWorld();
        if (!(world instanceof ServerWorld)) {
            return;
        }
        ServerWorld world3 = (ServerWorld)world;
        long now2 = world3.getTime();
        for (PlayerEntity you : world3.getPlayers()) {
            ArrayDeque TRACK = this.track.computeIfAbsent(you.getUuid(), u -> new ArrayDeque());
            if ((double)you.distanceTo((Entity)who) > 32.0) {
                TRACK.clear();
                continue;
            }
            TRACK.addLast(you.getPos());
            while (TRACK.size() > 6) {
                TRACK.removeFirst();
            }
        }
        for (ItemEntity e : world3.getEntitiesByClass(ItemEntity.class, who.getBoundingBox().expand(16.0), in -> in.isAlive() && in.getItemAge() <= 2 && ItemOwner.of(in) instanceof PlayerEntity)) {
            Eat eat;
            PlayerEntity you;
            Entity entity;
            if (this.all.containsKey(e.getUuid()) || !((entity = ItemOwner.of(e)) instanceof PlayerEntity) || (you = (PlayerEntity)entity).isSpectator()) continue;
            Judgment judgment = Throws.requestWord(who, e.getStack(), now2) ? Judgment.REQUEST_WORD : Judgment.FLIES;
            this.all.put(e.getUuid(), new Throw(e, you, Throws.corner2(you, (Entity)who), you.distanceTo((Entity)who), this.speed(you), judgment, now2));
            if (judgment != Judgment.REQUEST_WORD) continue;
            Task task = who.tasks().current();
            boolean search2 = task instanceof Eat && !(eat = (Eat)task).asked3() && eat.searchOneself(who);
            McFriend.LOGGER.info("Боря: {} от тебя — {}, беру без суда", e.getStack().getName().getString(), (search2 ? "голоден, ищу еду" : "это я сам просил"));
        }
        Iterator<Map.Entry<UUID, Throw>> it = this.all.entrySet().iterator();
        while (it.hasNext()) {
            boolean lay;
            Throw b = it.next().getValue();
            ItemEntity e = b.thing2;
            if (!e.isAlive() || e.getEntityWorld() != world3 || (double)e.distanceTo((Entity)who) > 24.0 || e.getItemAge() > 6000) {
                it.remove();
                continue;
            }
            if (b.judgment != Judgment.FLIES || !(lay = e.isOnGround() || e.isTouchingWater() || e.getItemAge() > 5 && e.getVelocity().lengthSquared() < 4.0E-4 || e.getItemAge() >= 30 || !e.cannotPickup())) continue;
            this.judgment2(who, b, now2);
        }
    }

    private void judgment2(BoryaEntity who, Throw b, long now2) {
        double dx = b.thing2.getX() - who.getX();
        double dz = b.thing2.getZ() - who.getZ();
        b.fallen = Math.sqrt(dx * dx + dz * dz);
        double gaze = 2.5 * Throws.share2(b.corner2, 15.0, 60.0);
        double nearest = 1.5 * Throws.share2(b.far, 3.0, 8.0);
        double nearby = 1.5 * Throws.share2(b.fallen, 1.5, 3.5);
        double STANDS = 1.0 * Throws.share2(b.speed, 1.0, 5.0);
        b.percent = 1.0 / (1.0 + Math.exp(-(-3.0 + gaze + nearest + nearby + STANDS)));
        b.judgment = b.percent >= 0.65 ? Judgment.GIFT : Judgment.TRASH;
        b.judgmentIn = now2;
        String what = b.thing2.getStack().getName().getString();
        McFriend.LOGGER.info("Боря: {} — {} {}% (повёрнут {}°, ты в {} бл, легла в {} бл, шёл {} бл/с)", new Object[]{what, b.judgment == Judgment.GIFT ? "подарок" : "мусор, не беру", Math.round(b.percent * 100.0), String.format(Locale.ROOT, "%.0f", b.corner2), String.format(Locale.ROOT, "%.1f", b.far), String.format(Locale.ROOT, "%.1f", b.fallen), String.format(Locale.ROOT, "%.1f", b.speed)});
        if (who.getScoreboardTags().contains("mcfriend.proba_podarka")) {
            TryGift.say2(b.who2, what, b.percent, b.judgment == Judgment.GIFT, b.corner2, gaze, b.far, nearest, b.fallen, nearby, b.speed, STANDS);
        }
    }

    static boolean requestWord(BoryaEntity who, ItemStack s, long now2) {
        Eat eat;
        Task task;
        if (s.getItem().isFood() && ((task = who.tasks().current()) instanceof Eat && ((eat = (Eat)task).asked3() || eat.searchOneself(who) && Eat.mayFromHand(s)) || who.hunger().pieceWait(now2))) {
            return true;
        }
        if (s.getItem() instanceof AxeItem && Tools.waitAxe(who)) {
            return true;
        }
        if (who.stockTree().asked3(who, s) || who.stockIron().asked3(who, s)) {
            return true;
        }
        if (who.gear().wait2() && (who.gear().waitArmor() ? s.getItem() instanceof ArmorItem : s.getItem() instanceof SwordItem)) {
            return true;
        }
        return Fish.fish(s) && who.fish().wait2(now2);
    }

    static double corner2(PlayerEntity you, Entity toward) {
        double dz;
        double dx = toward.getX() - you.getX();
        if (dx * dx + (dz = toward.getZ() - you.getZ()) * dz < 1.0E-4) {
            return 0.0;
        }
        double must = Math.toDegrees(Math.atan2(-dx, dz));
        return Math.abs(MathHelper.wrapDegrees((double)((double)you.getYaw(0.0f) - must)));
    }

    double speed(PlayerEntity you) {
        ArrayDeque<Vec3d> TRACK = this.track.get(you.getUuid());
        if (TRACK == null || TRACK.size() < 2) {
            return 0.0;
        }
        Vec3d was = TRACK.peekFirst();
        Vec3d became = TRACK.peekLast();
        double dx = became.x - was.x;
        double dz = became.z - was.z;
        return Math.sqrt(dx * dx + dz * dz) * 20.0 / (double)(TRACK.size() - 1);
    }

    static double share2(double x, double yes, double no) {
        return MathHelper.clamp((double)((no - x) / (no - yes)), (double)0.0, (double)1.0);
    }

    public boolean trash(ItemEntity e) {
        Throw b = this.all.get(e.getUuid());
        return b != null && b.judgment == Judgment.TRASH;
    }

    public boolean waitJudgment(ItemEntity e) {
        Throw b = this.all.get(e.getUuid());
        return b != null && b.judgment == Judgment.FLIES;
    }

    public Boolean judgment(ItemEntity e) {
        Throw b = this.all.get(e.getUuid());
        if (b == null || b.judgment == Judgment.FLIES) {
            return null;
        }
        return b.take2();
    }

    public ItemEntity nearestGift(BoryaEntity who, Predicate<ItemStack> which2) {
        ItemEntity nearest2 = null;
        for (Throw b : this.all.values()) {
            ItemEntity e = b.thing2;
            if (!b.take2() || b.cannotReach || !e.isAlive() || !which2.test(e.getStack()) || !Pickup.lying(e) || Pickup.tookOut2(who, e) || (double)e.distanceTo((Entity)who) > 8.0 || nearest2 != null && !(e.squaredDistanceTo((Entity)who) < nearest2.squaredDistanceTo((Entity)who))) continue;
            nearest2 = e;
        }
        return nearest2;
    }

    public void cannotReach(ItemEntity e) {
        Throw b = this.all.get(e.getUuid());
        if (b != null) {
            b.cannotReach = true;
        }
    }

    public ItemEntity look(long now2) {
        Throw last = null;
        for (Throw b : this.all.values()) {
            boolean look = b.judgment == Judgment.FLIES || b.judgment == Judgment.REQUEST_WORD && now2 - b.throwIn <= 50L || b.judgmentIn >= 0L && now2 - b.judgmentIn <= 20L;
            if (!look || !b.thing2.isAlive() || last != null && b.throwIn < last.throwIn) continue;
            last = b;
        }
        return last != null ? last.thing2 : null;
    }

    public boolean trashNearby(PlayerEntity you, BoryaEntity who) {
        for (Throw b : this.all.values()) {
            if (b.judgment != Judgment.TRASH || b.who2 != you || !b.thing2.isAlive() || !((double)b.thing2.distanceTo((Entity)who) <= 8.0)) continue;
            return true;
        }
        return false;
    }

    public int thisYouDat(PlayerEntity you, BoryaEntity who) {
        int became = 0;
        for (Throw b : this.all.values()) {
            if (b.judgment != Judgment.TRASH || b.who2 != you || !b.thing2.isAlive() || !((double)b.thing2.distanceTo((Entity)who) <= 8.0)) continue;
            b.judgment = Judgment.GIFT;
            b.cannotReach = false;
            ++became;
        }
        McFriend.LOGGER.info("Боря: «Это тебе» — {} мусорных стали подарками", became);
        return became;
    }

    public static enum Judgment {
        FLIES,
        GIFT,
        TRASH,
        REQUEST_WORD;

    }

    public static final class Throw {
        final ItemEntity thing2;
        final PlayerEntity who2;
        final double corner2;
        final double far;
        final double speed;
        Judgment judgment;
        double percent = -1.0;
        double fallen = -1.0;
        long judgmentIn = -1L;
        long throwIn;
        boolean cannotReach;

        Throw(ItemEntity thing2, PlayerEntity who2, double corner2, double far, double speed, Judgment judgment, long throwIn) {
            this.thing2 = thing2;
            this.who2 = who2;
            this.corner2 = corner2;
            this.far = far;
            this.speed = speed;
            this.judgment = judgment;
            this.throwIn = throwIn;
        }

        boolean take2() {
            return this.judgment == Judgment.GIFT || this.judgment == Judgment.REQUEST_WORD;
        }
    }
}

