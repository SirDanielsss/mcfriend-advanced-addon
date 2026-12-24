package net.donila.friend.task;

import java.util.ArrayDeque;
import java.util.Locale;
import java.util.UUID;
import net.donila.friend.McFriend;
import net.donila.friend.diary.Where;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.home.HomeMemory;
import net.donila.friend.talk.Lines;
import net.donila.friend.talk.Remark;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

public final class LongRun {
    static final long FIRST = 2400L;
    static final long AGAIN = 3600L;
    static final long STANDS = 3600L;
    static final double NOT_ON_PREP_PLACE = 30.0;
    static final int BACK = 10;
    static final double BY_HOME = 16.0;
    static final double LISTEN2 = 10.0;
    static final int TIME_N_IN = 20;
    static final long WAIT_TIME_N_IN = 200L;
    private long run;
    private long stands;
    private boolean second;
    private int said;
    private final ArrayDeque<Vec3> youWas = new ArrayDeque<>();
    private UUID whose;
    private long written = -4611686018427387904L;
    private String wait2 = "";
    private long waitIn = -4611686018427387904L;

    public long run() {
        return this.run;
    }

    public long stands() {
        return this.stands;
    }

    public boolean second() {
        return this.second;
    }

    public int said() {
        return this.said;
    }

    public void setDown2(long run, long stands, boolean second) {
        this.run = run;
        this.stands = stands;
        this.second = second;
    }

    public void tick(BoryaEntity who) {
        if (who.tickCount % 20 == 0 && who.level() instanceof ServerLevel world3) {
            Player you = world3.getNearestPlayer(
                who.getX(), who.getY(), who.getZ(), -1.0, who2 -> EntitySelector.NO_SPECTATORS.test(who2) && who2.isAlive()
            );
            if (you == null) {
                this.youWas.clear();
            } else {
                this.written2(world3, you);
                if (you.isSleeping()) {
                    this.withBegan("ты лёг");
                } else {
                    HomeMemory.Home home = who.home().home();
                    if (home != null && Math.hypot(you.getX() - home.x(), you.getZ() - home.z()) <= 16.0) {
                        this.withBegan("ты у дома");
                    } else {
                        if (inPlace(who, you) && this.run2(world3, you)) {
                            this.run += 20L;
                            this.stands = 0L;
                        } else {
                            this.stands += 20L;
                            if (this.stands >= 3600L) {
                                this.withBegan("3 минуты не бежали");
                                return;
                            }
                        }

                        if (this.run >= (this.second ? 3600L : 2400L)) {
                            this.say2(who, world3, you);
                        }
                    }
                }
            }
        }
    }

    private void written2(ServerLevel world3, Player you) {
        long now2 = world3.getGameTime();
        if (!you.getUUID().equals(this.whose) || now2 - this.written > 25L) {
            this.youWas.clear();
        }

        this.whose = you.getUUID();
        this.written = now2;
        this.youWas.addLast(you.position());

        while (this.youWas.size() > 11) {
            this.youWas.removeFirst();
        }
    }

    static boolean inPlace(BoryaEntity who, Player you) {
        Task task2 = who.tasks().current();
        return who.distanceTo(you) <= 60.0
            && (task2 == null || task2 instanceof Follow || task2 instanceof NothingToDo)
            && !who.ordered()
            && !who.isSleeping()
            && !who.inFaint()
            && !who.byHome()
            && !who.mine().cannotBehindByYou()
            && !who.weather().inSheltered()
            && who.wasNearby();
    }

    private boolean run2(ServerLevel world3, Player you) {
        if (you.isSprinting()
            && !you.isInWater()
            && !you.isPassenger()
            && !you.isFallFlying()
            && !you.getAbilities().flying
            && this.youWas.size() > 10
            && !Where.underGround(world3, you.blockPosition())) {
            Vec3 then = this.youWas.peekFirst();
            Vec3 now2 = this.youWas.peekLast();
            return Math.hypot(now2.x - then.x, now2.z - then.z) > 30.0;
        } else {
            return false;
        }
    }

    private void say2(BoryaEntity who, ServerLevel world3, Player you) {
        long now2 = world3.getGameTime();
        if (!inPlace(who, you)) {
            this.wait2(now2, "Боря занят своим или не рядом");
        } else if (who.bubble().say()) {
            this.wait2(now2, "Боря говорит другое");
        } else if (!who.angrySilent(null) && !who.silentWithoutYouDat() && who.said().may(Lines.LONG_RUN, now2)) {
            double was = who.distanceTo(you);
            if (was > 10.0 && !Teleport.behindBackN(who, you, 10.0)) {
                this.wait2(now2, "до тебя дальше 10 блоков, а за спину не перенести: ты смотришь на него или места нет");
            } else {
                long seconds = this.run / 20L;
                if (!Remark.say2(who, Lines.LONG_RUN, null)) {
                    this.wait2(now2, "фраза не сказалась");
                } else {
                    McFriend.LOGGER
                        .info(
                            "Боря: долгий бег — {} с бега в счёт, спрашиваю, куда мы так долго бежим{}; до тебя {} бл (было {})",
                            new Object[]{
                                seconds,
                                this.second ? " (снова)" : "",
                                String.format(Locale.ROOT, "%.1f", who.distanceTo(you)),
                                String.format(Locale.ROOT, "%.1f", was)
                            }
                        );
                    this.run = 0L;
                    this.stands = 0L;
                    this.second = true;
                    this.said++;
                    this.wait2 = "";
                }
            }
        } else {
            this.wait2(now2, "Боря сейчас молчит");
        }
    }

    private void wait2(long now2, String whySo) {
        if (!whySo.equals(this.wait2) || now2 - this.waitIn >= 200L) {
            this.wait2 = whySo;
            this.waitIn = now2;
            McFriend.LOGGER.info("Боря: долгий бег — пора спросить, куда бежим, но ждёт: {}", whySo);
        }
    }

    private void withBegan(String whySo) {
        if (this.run > 0L || this.second) {
            McFriend.LOGGER
                .info(
                    "Боря: долгий бег — счёт с нуля: {} (было {} с бега в счёт{})",
                    new Object[]{whySo, this.run / 20L, this.second ? ", первая фраза была" : ""}
                );
        }

        this.run = 0L;
        this.stands = 0L;
        this.second = false;
    }

    public void save(CompoundTag tag) {
        tag.putLong("ДолгийБег", this.run);
        tag.putLong("ДолгийБегСтоим", this.stands);
        tag.putBoolean("ДолгийБегВторой", this.second);
    }

    public void load(CompoundTag tag) {
        this.run = tag.getLong("ДолгийБег");
        this.stands = tag.getLong("ДолгийБегСтоим");
        this.second = tag.getBoolean("ДолгийБегВторой");
        this.youWas.clear();
    }
}
