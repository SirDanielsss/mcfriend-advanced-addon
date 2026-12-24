package net.donila.friend.skills;

import java.util.List;
import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.talk.Lines;
import net.donila.friend.talk.Remark;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.particle.ParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableText;
import net.minecraft.util.Formatting;
import net.minecraft.util.Identifier;

/** Отдельные очки и прокачка веток «Садовничество» и «Животноводство». */
public final class BranchPoints {
    public static final int MAX_POINTS = 5;
    static final long COOLDOWN_TICK = 1200L;

    private BranchPoints() {
    }

    public static boolean own2(String branch) {
        return OpenSkills.GARDEN.equals(branch) || OpenSkills.HERD.equals(branch);
    }

    public static boolean opensBranch(String branch) {
        if (OpenSkills.GARDEN.equals(branch)) {
            return OpenSkills.garden();
        }
        if (OpenSkills.HERD.equals(branch)) {
            return OpenSkills.husbandry();
        }
        return false;
    }

    public static int earned(String branch) {
        WorldSkills p = WorldSkills.get();
        int n = OpenSkills.GARDEN.equals(branch)
            ? p.earnedGarden
            : (OpenSkills.HERD.equals(branch) ? p.earnedHerd : 0);
        return Math.max(0, Math.min(MAX_POINTS, n));
    }

    public static int points(String branch) {
        if (!own2(branch)) {
            return 0;
        }
        return Math.max(0, earned(branch) - OpenSkills.opensInBranch(branch));
    }

    public static boolean existsWhatTake(String branch) {
        List<String> node = BranchPerks.orderly(branch);
        for (int i = 0; i < node.size(); i++) {
            String item = i == 0 ? null : node.get(i - 1);
            if (reachable(branch, node.get(i), item)) {
                return true;
            }
        }
        return false;
    }

    public static boolean existsOnPrepWhatSpend(String branch) {
        return opensBranch(branch) && points(branch) > 0 && existsWhatTake(branch);
    }

    public static boolean reachable(String branch, String id, String item) {
        if (!own2(branch) || OpenSkills.opens(branch, id)) {
            return false;
        }
        return item == null || item.isEmpty() || OpenSkills.opens(branch, item);
    }

    public static synchronized boolean take2(String branch, String id, String item) {
        if (!own2(branch) || points(branch) <= 0 || !reachable(branch, id, item)) {
            return false;
        }
        OpenSkills.opens2(branch, id);
        return true;
    }

    public static synchronized boolean earned2(BoryaEntity who, String branch, int howMany) {
        if (who == null || !(who.getEntityWorld() instanceof ServerWorld) || !own2(branch) || howMany <= 0) {
            return false;
        }
        if (!opensBranch(branch)) {
            return false;
        }

        ServerWorld world3 = (ServerWorld)who.getEntityWorld();
        WorldSkills p = WorldSkills.get();
        int was = earned(branch);
        if (was >= MAX_POINTS) {
            return false;
        }

        long now2 = world3.getTime();
        long after = OpenSkills.GARDEN.equals(branch) ? p.pointsGardenAfter : p.pointsHerdAfter;
        if (now2 < after) {
            return false;
        }

        int became = Math.min(MAX_POINTS, was + howMany);
        if (OpenSkills.GARDEN.equals(branch)) {
            p.earnedGarden = became;
            p.pointsGardenAfter = now2 + COOLDOWN_TICK;
        } else {
            p.earnedHerd = became;
            p.pointsHerdAfter = now2 + COOLDOWN_TICK;
        }
        p.changed();

        McFriend.LOGGER.info("Боря: новое очко ветки {}, заработано {}, свободно {}", branch, became, points(branch));
        world3.spawnParticles((ParticleEffect)ParticleTypes.HAPPY_VILLAGER, who.getX(), who.getY() + 1.0, who.getZ(), 40, 0.5, 0.9, 0.5, 0.05);
        who.showLevelN();

        String key = OpenSkills.GARDEN.equals(branch) ? "mcfriend.garden.point" : "mcfriend.herd.point";
        String keyChat = key + "_chat";
        for (PlayerEntity player : world3.getPlayers()) {
            if ((double)player.distanceTo((Entity)who) <= 32.0) {
                player.sendMessage((Text)new TranslatableText(key), true);
                player.playSound(SoundEvents.BLOCK_GLASS_STEP, SoundCategory.PLAYERS, 1.0f, 1.0f);
                player.playSound(SoundEvents.BLOCK_NOTE_BLOCK_BELL, SoundCategory.PLAYERS, 0.8f, 1.0f);
                player.sendMessage(
                    (Text)new TranslatableText(keyChat, new Object[]{new TranslatableText("key.mcfriend.skills")}).formatted(Formatting.GREEN),
                    false
                );
            }
        }
        return true;
    }

    public static synchronized void plusPoints(String branch, int howMany) {
        if (!own2(branch) || howMany <= 0) {
            return;
        }
        WorldSkills p = WorldSkills.get();
        int became = Math.min(MAX_POINTS, earned(branch) + howMany);
        if (OpenSkills.GARDEN.equals(branch)) {
            p.earnedGarden = became;
        } else {
            p.earnedHerd = became;
        }
        p.changed();
    }

    public static synchronized void setDownTier(String branch, int tier) {
        if (!own2(branch)) {
            return;
        }
        int goals2 = Math.max(0, Math.min(MAX_POINTS, tier));
        OpenSkills.closesBranch(branch);
        List<String> node = BranchPerks.orderly(branch);
        for (int i = 0; i < Math.min(goals2, node.size()); i++) {
            OpenSkills.opens2(branch, node.get(i));
        }
        WorldSkills p = WorldSkills.get();
        int needEarned = Math.max(earned(branch), goals2);
        Integer pok = Integer.valueOf(Math.max(1, goals2));
        if (OpenSkills.GARDEN.equals(branch)) {
            p.earnedGarden = needEarned;
            p.tierGardenShow = pok;
        } else {
            p.earnedHerd = needEarned;
            p.tierHerdShow = pok;
        }
        p.changed();
    }

    /** Реакции Бори при открытии веток и покупке новых перков садовничества/животноводства. */
    public static void tickReaction(BoryaEntity who) {
        if (who == null || !(who.getEntityWorld() instanceof ServerWorld) || !who.isAlive() || who.isSleeping() || who.inFaint()) {
            return;
        }
        ServerWorld world3 = (ServerWorld)who.getEntityWorld();
        WorldSkills p = WorldSkills.get();
        if (OpenSkills.garden() && !p.reactionGardenOpens) {
            p.reactionGardenOpens = true;
            p.changed();
            holiday(who, world3, Lines.GARDEN_OPENS);
            return;
        }
        if (OpenSkills.husbandry() && !p.reactionHerdOpens) {
            p.reactionHerdOpens = true;
            p.changed();
            holiday(who, world3, Lines.HERD_OPENS);
            return;
        }
        int GARDEN = OpenSkills.opensInBranch(OpenSkills.GARDEN);
        if (GARDEN > p.reactionGardenTier) {
            p.reactionGardenTier = GARDEN;
            p.changed();
            holiday(who, world3, Lines.GARDEN_TIER);
            return;
        }
        int HERD = OpenSkills.opensInBranch(OpenSkills.HERD);
        if (HERD > p.reactionHerdTier) {
            p.reactionHerdTier = HERD;
            p.changed();
            holiday(who, world3, Lines.HERD_TIER);
        }
    }

    private static void holiday(BoryaEntity who, ServerWorld world3, Identifier line) {
        world3.spawnParticles((ParticleEffect)ParticleTypes.HAPPY_VILLAGER, who.getX(), who.getY() + 1.0, who.getZ(), 24, 0.45, 0.8, 0.45, 0.04);
        who.showLevelN();
        Remark.say2(who, line, null);
    }

    public static synchronized void reset(String branch) {
        if (!own2(branch)) {
            return;
        }
        OpenSkills.closesBranch(branch);
        WorldSkills p = WorldSkills.get();
        if (OpenSkills.GARDEN.equals(branch)) {
            p.earnedGarden = 0;
            p.tierGardenShow = null;
            p.pointsGardenAfter = 0L;
            p.reactionGardenTier = 0;
        } else {
            p.earnedHerd = 0;
            p.tierHerdShow = null;
            p.pointsHerdAfter = 0L;
            p.reactionHerdTier = 0;
        }
        p.changed();
    }
}
