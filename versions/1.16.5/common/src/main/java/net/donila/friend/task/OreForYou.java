/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.task;
import net.minecraft.util.math.Vec3d;

import java.util.LinkedHashMap;
import java.util.Map;
import net.donila.friend.McFriend;
import net.donila.friend.drop.Toss;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.talk.Lines;
import net.donila.friend.talk.Remark;
import net.donila.friend.task.Gaze;
import net.donila.friend.task.Spots;
import net.donila.friend.task.Task;
import net.donila.friend.task.IronThings;
import net.donila.friend.task.Pickaxe;
import net.donila.friend.task.Parcel;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemConvertible;
import net.minecraft.item.ItemStack;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;

public final class OreForYou
implements Task {
    static final int RANK = 12;
    static final double NEAREST = 2.5;
    static final int LONG = 300;
    static final long REQUEST_WORD_ALIVE = 600L;
    private PlayerEntity you;
    private int with;
    private final Parcel parcel = new Parcel();
    private int trip = -1;
    private boolean ended;

    @Override
    public String name() {
        return "отдаёт свою руду";
    }

    @Override
    public String doing() {
        return "несёт тебе свою руду";
    }

    @Override
    public int rank() {
        return 12;
    }

    @Override
    public boolean claims(BoryaEntity who) {
        if (who.tasks().current() == this) {
            return !this.ended;
        }
        Pickaxe toward = who.pickaxe();
        return toward.oreYouDatIn >= 0L && who.getEntityWorld().getTime() - toward.oreYouDatIn <= 600L && !who.isSleeping() && !who.inFaint() && toward.oreYouDat(who) != null;
    }

    @Override
    public void begin(BoryaEntity who) {
        this.you = who.pickaxe().oreYouDat(who);
        this.with = who.age;
        this.parcel.reset();
        this.trip = -1;
        this.ended = this.you == null || who.pickaxe().own2(who).isEmpty();
        who.pickaxe().oreYouDatIn = -1L;
        if (!this.ended) {
            McFriend.LOGGER.info("Боря: «Отдай мне руду» — несу тебе свою руду: {}", who.pickaxe().own2(who));
        }
    }

    @Override
    public void tick(BoryaEntity who) {
        boolean longName;
        if (this.ended || this.you == null) {
            return;
        }
        boolean bl = longName = who.age - this.with > 300;
        if ((double)who.distanceTo((Entity)this.you) <= 2.5 || longName && (double)who.distanceTo((Entity)this.you) <= 5.0) {
            who.stop();
            Gaze.at((MobEntity)who, new Vec3d(this.you.getX(), this.you.getEyeY(), this.you.getZ()));
            this.threw2(who);
            this.ended = true;
            return;
        }
        if (longName) {
            McFriend.LOGGER.info("Боря: «Отдай мне руду» — до тебя не дошёл, руда пока у меня");
            this.ended = true;
            return;
        }
        if (this.parcel.timeTo(who, this.you.getPos(), 2.0)) {
            BlockPos toward = Spots.near((BlockView)who.getEntityWorld(), Spots.of(who.getEntityWorld()), this.you.getBlockPos(), 1, 2, 2, 2, who.getBlockPos(), who.getHeight());
            this.parcel.towardYouDat(who, toward != null ? toward : this.you.getBlockPos(), this.you.getPos(), 2.0);
            this.trip = who.trip();
        }
    }

    private void threw2(BoryaEntity who) {
        Pickaxe toward = who.pickaxe();
        int threw = 0;
        LinkedHashMap<Item, Integer> GIVES = new LinkedHashMap<Item, Integer>(toward.own2(who));
        int oneself = IronThings.leftBehindOneself(who, GIVES);
        for (Map.Entry e : GIVES.entrySet()) {
            ItemStack take;
            int remained = (Integer)e.getValue();
            while (remained > 0 && !(take = Toss.take(who.bag(), new ItemStack((ItemConvertible)e.getKey()), Math.min(remained, ((Item)e.getKey()).getMaxCount()))).isEmpty()) {
                remained -= take.getCount();
                threw += take.getCount();
                toward.fromGave((Item)e.getKey(), take.getCount());
                Toss.underFeet((LivingEntity)who, take, this.you.getPos());
            }
        }
        if (threw > 0) {
            Remark.say2(who, Lines.MINE_FROM_GAVE_ORE, null);
        }
        if (oneself > 0) {
            Remark.say2(who, Lines.MINE_LEFT_BEHIND_ONESELF, null);
        }
        McFriend.LOGGER.info("Боря: «Отдай мне руду» — кинул тебе {} шт., себе оставил {}", threw, oneself);
    }

    @Override
    public boolean done(BoryaEntity who) {
        return this.ended || this.you == null || !this.you.isAlive();
    }

    @Override
    public void end(BoryaEntity who) {
        if (this.trip >= 0 && who.trip() == this.trip) {
            who.stop();
        }
        Gaze.release2(who, this.you != null ? new Vec3d(this.you.getX(), this.you.getEyeY(), this.you.getZ()) : null);
        this.you = null;
        this.trip = -1;
    }

    public static void pressed(BoryaEntity who, PlayerEntity you) {
        World world = who.getEntityWorld();
        if (world instanceof ServerWorld) {
            ServerWorld world3 = (ServerWorld)world;
            who.pickaxe().oreYouDatIn = world3.getTime();
            who.pickaxe().oreYouDatWhomDat = you.getUuid();
        }
    }
}

