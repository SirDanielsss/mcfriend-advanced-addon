package net.donila.friend.module.patpat;

import java.util.Map;
import java.util.WeakHashMap;
import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.module.FriendModule;
import net.donila.friend.module.FriendModules;
import net.donila.friend.talk.Remark;
import net.minecraft.server.network.ServerPlayerEntity;

public final class PatPatModule implements FriendModule {
    private static final String ID = "patpat";
    private static final Map<BoryaEntity, Reaction> reactions = new WeakHashMap<>();

    @Override public String id() { return ID; }
    @Override public void serverStarted() { reactions.clear(); }

    public static void patted(BoryaEntity borya, ServerPlayerEntity player) {
        if (!FriendModules.enabled(ID) || borya.getEntityWorld() != player.getEntityWorld()
                || !player.isAlive() || player.isSpectator() || player.distanceTo(borya) > 5
                || !canReact(borya)) return;

        long now = borya.getEntityWorld().getTime();
        Reaction reaction = reactions.computeIfAbsent(borya, ignored -> new Reaction());
        if (now < reaction.nextPat) {
            if (FriendModules.option("patpat.grumble", true) && now >= reaction.nextGrumble
                    && !borya.bubble().say() && Remark.say2(borya, McFriend.id("patpat_enough"), null)) {
                reaction.nextGrumble = now + 200;
            }
            return;
        }

        reaction.nextPat = now + 100;
        if (FriendModules.option("patpat.remarks", true)) {
            reaction.pendingUntil = now + 80;
            admire(borya, reaction);
        }
        if (FriendModules.option("patpat.diary", true) && now >= reaction.nextDiary
                && borya.getRandom().nextInt(5) == 0) {
            reaction.nextDiary = now + 24000;
            borya.diary().write(now, "меня погладили", "Меня погладил " + player.getGameProfile().getName(), "", 1, "PatPat");
        }
    }

    @Override
    public void tick(BoryaEntity borya) {
        Reaction reaction = reactions.get(borya);
        if (reaction == null || reaction.pendingUntil == 0) return;
        if (borya.getEntityWorld().getTime() >= reaction.pendingUntil || !canReact(borya)) {
            reaction.pendingUntil = 0;
        } else if (borya.age % 5 == 0) {
            admire(borya, reaction);
        }
    }

    private static boolean canReact(BoryaEntity borya) {
        return borya.isAlive() && !borya.perished() && !borya.isInvisible() && !borya.isSleeping()
            && !borya.inFaint() && !borya.fightHimNow() && !borya.runsAwayNow();
    }

    private static void admire(BoryaEntity borya, Reaction reaction) {
        if (!borya.bubble().say() && Remark.say2(borya, McFriend.id("patpat_admire"), null)) {
            reaction.pendingUntil = 0;
        }
    }

    private static final class Reaction {
        long pendingUntil;
        long nextPat;
        long nextGrumble;
        long nextDiary;
    }
}
