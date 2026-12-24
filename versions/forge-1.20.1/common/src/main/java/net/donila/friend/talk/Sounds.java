package net.donila.friend.talk;



import net.donila.friend.task.RandomEvent;import net.donila.friend.platform.Platform;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.donila.friend.McFriend;
import net.donila.friend.task.Buildings;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;

public final class Sounds {
    private static final Map<String, List<SoundEvent>> VOICE = new LinkedHashMap<>();
    private static final Map<String, Integer> PAST_TENSE = new LinkedHashMap<>();
    private static final Map<String, String> FOR_NOW = Map.of("злой", "ворчит");
    public static final String DAMAGE = "урон";
    public static final String PURR = "мурчит";

    private Sounds() {
    }

    public static void register() {
        wound("спокойно", "calm", 6);
        wound("радость", "joy", 0);
        wound("испуг", "fear", 0);
        wound("вопрос", "ask", 0);
        wound("ворчит", "mad", 5);
        wound("злой", "angry", 0);
    }

    private static String which(String mood) {
        if (exists(mood)) {
            return mood;
        }

        String replacement = FOR_NOW.get(mood);
        return replacement != null && exists(replacement) ? replacement : "спокойно";
    }

    private static boolean exists(String mood) {
        return VOICE.containsKey(mood) && !VOICE.get(mood).isEmpty();
    }

    public static void ow(Entity who) {
        who.level().playSound(null, who, SoundEvents.CAT_HURT, SoundSource.NEUTRAL, Buildings.quiet(who), 1.0F);
    }

    public static void voice(Entity who, String mood) {
        if ("урон".equals(mood)) {
            ow(who);
        } else {
            List<SoundEvent> VOICE = Sounds.VOICE.get(which(mood));
            if (VOICE != null && !VOICE.isEmpty()) {
                who.level()
                    .playSound(null, who, VOICE.get(RandomEvent.by(who).nextInt(VOICE.size())), SoundSource.NEUTRAL, Buildings.quiet(who), 1.0F);
            }
        }
    }

    public static boolean know(String mood) {
        return "урон".equals(mood) || VOICE.containsKey(mood);
    }

    private static void wound(String mood, String file, int howMany) {
        List<SoundEvent> VOICE = new ArrayList<>();

        for (int number = 1; number <= howMany; number++) {
            ResourceLocation name = McFriend.id(file + number);
            VOICE.add((SoundEvent)Platform.get().registry().register(BuiltInRegistries.SOUND_EVENT, name, SoundEvent.createVariableRangeEvent(name)));
        }

        Sounds.VOICE.put(mood, VOICE);
    }

    public static void meow(Entity who, String mood) {
        float thunder = Buildings.quiet(who);
        if ("урон".equals(mood)) {
            who.level().playLocalSound(who.getX(), who.getY(0.0), who.getZ(), SoundEvents.CAT_HURT, SoundSource.NEUTRAL, thunder, 1.0F, false);
        } else if ("мурчит".equals(mood)) {
            who.level().playLocalSound(who.getX(), who.getY(0.0), who.getZ(), SoundEvents.CAT_PURR, SoundSource.NEUTRAL, thunder, 1.0F, false);
        } else {
            String which = which(mood);
            List<SoundEvent> VOICE = Sounds.VOICE.get(which);
            if (VOICE != null && !VOICE.isEmpty()) {
                who.level().playLocalSound(who.getX(), who.getY(0.0), who.getZ(), choice(which, VOICE), SoundSource.NEUTRAL, thunder, 1.0F, false);
            }
        }
    }

    private static SoundEvent choice(String mood, List<SoundEvent> VOICE) {
        if (VOICE.size() == 1) {
            return VOICE.get(0);
        }

        Integer PAST_TENSE = Sounds.PAST_TENSE.get(mood);
        int take = (int)(Math.random() * (VOICE.size() - (PAST_TENSE == null ? 0 : 1)));
        if (PAST_TENSE != null && take >= PAST_TENSE) {
            take++;
        }

        Sounds.PAST_TENSE.put(mood, take);
        return VOICE.get(take);
    }
}
