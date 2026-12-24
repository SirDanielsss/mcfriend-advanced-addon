/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.talk;
import net.donila.friend.platform.Platform;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.donila.friend.McFriend;
import net.donila.friend.task.Buildings;
import net.minecraft.entity.Entity;
import net.minecraft.util.registry.Registry;
import net.minecraft.util.registry.Registry;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.Identifier;

public final class Sounds {
    private static final Map<String, List<SoundEvent>> VOICE = new LinkedHashMap<String, List<SoundEvent>>();
    private static final Map<String, Integer> PAST_TENSE = new LinkedHashMap<String, Integer>();
    private static final Map<String, String> FOR_NOW = Map.of("злой", "ворчит");
    public static final String DAMAGE = "урон";
    public static final String PURR = "мурчит";

    private Sounds() {
    }

    public static void register() {
        Sounds.wound("спокойно", "calm", 6);
        Sounds.wound("радость", "joy", 0);
        Sounds.wound("испуг", "fear", 0);
        Sounds.wound("вопрос", "ask", 0);
        Sounds.wound("ворчит", "mad", 5);
        Sounds.wound("злой", "angry", 0);
    }

    private static String which(String mood) {
        if (Sounds.exists(mood)) {
            return mood;
        }
        String replacement = FOR_NOW.get(mood);
        return replacement != null && Sounds.exists(replacement) ? replacement : "спокойно";
    }

    private static boolean exists(String mood) {
        return VOICE.containsKey(mood) && !VOICE.get(mood).isEmpty();
    }

    public static void ow(Entity who) {
        who.getEntityWorld().playSoundFromEntity(null, who, SoundEvents.ENTITY_CAT_HURT, SoundCategory.NEUTRAL, Buildings.quiet(who), 1.0f);
    }

    public static void voice(Entity who, String mood) {
        if (DAMAGE.equals(mood)) {
            Sounds.ow(who);
            return;
        }
        List<SoundEvent> VOICE = Sounds.VOICE.get(Sounds.which(mood));
        if (VOICE == null || VOICE.isEmpty()) {
            return;
        }
        who.getEntityWorld().playSoundFromEntity(null, who, VOICE.get(who.getEntityWorld().random.nextInt(VOICE.size())), SoundCategory.NEUTRAL, Buildings.quiet(who), 1.0f);
    }

    public static boolean know(String mood) {
        return DAMAGE.equals(mood) || VOICE.containsKey(mood);
    }

    private static void wound(String mood, String file, int howMany) {
        ArrayList<SoundEvent> VOICE = new ArrayList<SoundEvent>();
        for (int number = 1; number <= howMany; ++number) {
            Identifier name = McFriend.id(file + number);
            VOICE.add((SoundEvent)Platform.get().registry().register((Registry)Registry.SOUND_EVENT, (Identifier)name, new SoundEvent((Identifier)name)));
        }
        Sounds.VOICE.put(mood, VOICE);
    }

    public static void meow(Entity who, String mood) {
        float thunder = Buildings.quiet(who);
        if (DAMAGE.equals(mood)) {
            who.getEntityWorld().playSoundFromEntity(null, who, SoundEvents.ENTITY_CAT_HURT, SoundCategory.NEUTRAL, thunder, 1.0f);
            return;
        }
        if (PURR.equals(mood)) {
            who.getEntityWorld().playSoundFromEntity(null, who, SoundEvents.ENTITY_CAT_PURR, SoundCategory.NEUTRAL, thunder, 1.0f);
            return;
        }
        String which = Sounds.which(mood);
        List<SoundEvent> VOICE = Sounds.VOICE.get(which);
        if (VOICE == null || VOICE.isEmpty()) {
            return;
        }
        who.getEntityWorld().playSoundFromEntity(null, who, Sounds.choice(which, VOICE), SoundCategory.NEUTRAL, thunder, 1.0f);
    }

    private static SoundEvent choice(String mood, List<SoundEvent> VOICE) {
        if (VOICE.size() == 1) {
            return VOICE.get(0);
        }
        Integer PAST_TENSE = Sounds.PAST_TENSE.get(mood);
        int take = (int)(Math.random() * (double)(VOICE.size() - (PAST_TENSE == null ? 0 : 1)));
        if (PAST_TENSE != null && take >= PAST_TENSE) {
            ++take;
        }
        Sounds.PAST_TENSE.put(mood, take);
        return VOICE.get(take);
    }
}

