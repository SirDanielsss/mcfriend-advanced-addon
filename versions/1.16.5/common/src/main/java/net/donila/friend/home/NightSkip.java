/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.home;
import net.minecraft.text.TranslatableText;

import java.util.List;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.task.Sleep;
import net.minecraft.entity.LivingEntity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.MutableText;
import net.minecraft.text.Text;

public final class NightSkip {
    static final int LABEL_EVERY = 20;
    public static final String GO = "mcfriend.sleep.borya_going";
    public static final String FALLS_ASLEEP = "mcfriend.sleep.borya_falling_asleep";
    public static final String ANGRY = "mcfriend.sleep.borya_angry";
    public static final String NOT_FOUND = "mcfriend.sleep.borya_no_bed";
    public static volatile String label2;
    public static volatile long labelWhen;

    private NightSkip() {
    }

    public static boolean may(ServerWorld world3) {
        List<net.minecraft.entity.Entity> BORYA = world3.getEntitiesByType(net.donila.friend.entity.ModEntities.BORYA, net.minecraft.entity.Entity::isAlive);
        if (BORYA.isEmpty()) {
            return true;
        }
        boolean sleepAll = true;
        for (net.minecraft.entity.Entity boryaE : BORYA) {
            BoryaEntity borya = (BoryaEntity) boryaE;
            if (Sleep.sleepLong(borya) || borya.inFaint()) continue;
            sleepAll = false;
        }
        if (sleepAll) {
            return true;
        }
        if (world3.getTime() % 20L == 0L) {
            boolean notFound = false;
            boolean go2 = false;
            boolean angry = false;
            for (net.minecraft.entity.Entity boryaE : BORYA) {
                BoryaEntity borya = (BoryaEntity) boryaE;
                if (Sleep.sleepLong(borya) || borya.isSleeping() || borya.inFaint()) continue;
                if (world3.getTime() < borya.hurtTo()) {
                    angry = true;
                    continue;
                }
                borya.bed().check(borya);
                if (Sleep.goSleep(borya)) {
                    go2 = true;
                    continue;
                }
                notFound = true;
            }
            String key = angry ? ANGRY : (notFound ? NOT_FOUND : (go2 ? GO : FALLS_ASLEEP));
            MutableText text = new TranslatableText((String)key);
            for (ServerPlayerEntity player : world3.getPlayers()) {
                if (!player.isSleeping()) continue;
                player.sendMessage((Text)text, true);
            }
            label2 = key;
            labelWhen = world3.getTime();
        }
        return false;
    }

    static {
        labelWhen = -1L;
    }
}

