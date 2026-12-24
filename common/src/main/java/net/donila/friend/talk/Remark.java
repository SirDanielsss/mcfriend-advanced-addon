package net.donila.friend.talk;

import java.util.Map;
import java.util.Set;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.task.Wood;
import net.minecraft.resources.ResourceLocation;

public final class Remark {
    public static final double FRIGHT_NEAREST = 8.0;
    private static final Set<ResourceLocation> URGENT = Set.of(
        Lines.FIGHT_CREEPER,
        Lines.FIGHT_BEHIND_US,
        Lines.FIGHT_ARROW,
        Lines.FIGHT_IN_HOME,
        Lines.FIGHT_THROW,
        Lines.FIGHT_SORRY,
        Lines.FIGHT_CREEPER_WHOLE,
        Lines.FIGHT_CREEPER_GRAZES
    );
    private static final Set<ResourceLocation> BRAWL = Set.of(
        Lines.FIGHT_FIGHT_HIM,
        Lines.FIGHT_HELP,
        Lines.FIGHT_BROKE,
        Lines.FIGHT_ARROW_NO,
        Lines.FIGHT_PAST,
        Lines.FIGHT_IN_SHIELD,
        Lines.FIGHT_CREEPER_BOUNCE,
        Lines.FIGHT_CREEPER_SHIELD
    );
    private static final Set<ResourceLocation> IN_FIGHT = Set.of(
        Lines.FIGHT_NOTICED,
        Lines.FIGHT_TOWARD_YOU_DAT,
        Lines.FIGHT_BEHIND_BACK_N,
        Lines.FIGHT_HOME,
        Lines.FIGHT_ESCAPED,
        Lines.FIGHT_BEHIND_US,
        Lines.FIGHT_HOLD,
        Lines.FIGHT_WOUNDED,
        Lines.FIGHT_ON_PREP_PILLAR,
        Lines.FIGHT_IN_HOME,
        Lines.FIGHT_BURROW,
        Lines.FIGHT_CREEPER,
        Lines.FIGHT_ARROW
    );

    private Remark() {
    }

    public static boolean say2(BoryaEntity who, ResourceLocation kind, Object whose) {
        return say2(who, kind, whose, Set.of());
    }

    public static boolean say2(BoryaEntity who, ResourceLocation kind, Object whose, Set<String> exists) {
        return say2(who, kind, whose, exists, Set.of());
    }

    public static boolean say2(BoryaEntity who, ResourceLocation kind, Object whose, Set<String> exists, Set<String> need) {
        return say2(who, kind, whose, exists, need, Map.of());
    }

    public static boolean say2(BoryaEntity who, ResourceLocation kind, Object whose, Set<String> exists, Set<String> need, Map<String, String> word) {
        return say2(who, kind, whose, exists, need, word, null, null);
    }

    public static boolean say2(
        BoryaEntity who, ResourceLocation kind, Object whose, Set<String> exists, Set<String> need, Map<String, String> word, String gaze, String voice
    ) {
        long now2 = who.level().getGameTime();
        if (!Lines.know(kind) || !who.said().may(kind, now2) || who.angrySilent(whose) || who.silentWithoutYouDat()) {
            return false;
        }

        if (whose instanceof Wood && who.firewood() != null && who.firewood().oneself && kind.getPath().startsWith("wood_")) {
            return false;
        }

        boolean fight = IN_FIGHT.contains(kind);
        boolean brawl = BRAWL.contains(kind);
        if (!fight || URGENT.contains(kind) || !who.said().pauseFear(now2) && !who.bubble().say()) {
            if (!brawl || !who.said().pauseBrawl(now2) && !who.bubble().say()) {
                Lines.Phrase phrase = Lines.aboutIt(kind, who, who.met(), who.getRandom(), exists, need);
                if (phrase.empty()) {
                    return false;
                }

                phrase = phrase.putUnder(word);
                if (gaze != null || voice != null) {
                    phrase = phrase.tone(gaze, voice);
                }

                if (fight && !Lines.FIGHT_BEHIND_US.equals(kind) && !who.enemy().nearby(who, 8.0)) {
                    phrase = phrase.withoutFright();
                }

                who.said().willSay(kind, now2);
                who.met().met(kind);
                if (fight || brawl || URGENT.contains(kind) || Lines.FIGHT_VICTORY.equals(kind)) {
                    who.said().willSayBorya(now2);
                }

                if (URGENT.contains(kind) || Lines.BURNS.equals(kind) || Lines.HURT.contains(kind)) {
                    who.bubble().fallSilent();
                }

                if (SpeechMute.muted()) {
                    return true;
                }

                if (WorldRemark.speak(who, kind, whose, phrase, kind.getPath())) {
                    return true;
                }

                who.bubble().sayWithFaceSkin(phrase, whose, kind.getPath());
                return true;
            } else {
                return false;
            }
        } else {
            return false;
        }
    }
}
