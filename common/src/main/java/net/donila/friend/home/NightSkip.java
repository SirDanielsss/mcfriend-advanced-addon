package net.donila.friend.home;

import java.util.List;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.task.Sleep;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.entity.EntityTypeTest;

public final class NightSkip {
    static final int LABEL_EVERY = 20;
    public static final String GO = "mcfriend.sleep.borya_going";
    public static final String FALLS_ASLEEP = "mcfriend.sleep.borya_falling_asleep";
    public static final String ANGRY = "mcfriend.sleep.borya_angry";
    public static final String NOT_FOUND = "mcfriend.sleep.borya_no_bed";
    public static volatile String label2;
    public static volatile long labelWhen = -1L;

    private NightSkip() {
    }

    public static boolean may(ServerLevel world3) {
        List<? extends BoryaEntity> BORYA = world3.getEntities(EntityTypeTest.forClass(BoryaEntity.class), LivingEntity::isAlive);
        if (BORYA.isEmpty()) {
            return true;
        }

        boolean sleepAll = true;

        for (BoryaEntity borya : BORYA) {
            if (!Sleep.sleepLong(borya) && !borya.inFaint()) {
                sleepAll = false;
            }
        }

        if (sleepAll) {
            return true;
        }

        if (world3.getGameTime() % 20L == 0L) {
            boolean notFound = false;
            boolean go2 = false;
            boolean angry = false;

            for (BoryaEntity borya : BORYA) {
                if (!Sleep.sleepLong(borya) && !borya.isSleeping() && !borya.inFaint()) {
                    if (world3.getGameTime() < borya.hurtTo()) {
                        angry = true;
                    } else {
                        borya.bed().check(borya);
                        if (Sleep.goSleep(borya)) {
                            go2 = true;
                        } else {
                            notFound = true;
                        }
                    }
                }
            }

            String key = angry
                ? "mcfriend.sleep.borya_angry"
                : (notFound ? "mcfriend.sleep.borya_no_bed" : (go2 ? "mcfriend.sleep.borya_going" : "mcfriend.sleep.borya_falling_asleep"));
            Component text = Component.translatable(key);

            for (ServerPlayer player : world3.players()) {
                if (player.isSleeping()) {
                    player.displayClientMessage(text, true);
                }
            }

            label2 = key;
            labelWhen = world3.getGameTime();
        }

        return false;
    }
}
