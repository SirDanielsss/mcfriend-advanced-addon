package net.donila.friend.client.skills;

import net.donila.friend.platform.ClientOnly;

import net.donila.friend.McFriend;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.RandomSource;

@ClientOnly
final class SkillSounds {
    static final RandomSource CASE = RandomSource.create();
    static final SoundEvent PURR = SoundEvent.createVariableRangeEvent(McFriend.id("skills.purr"));
    static final SoundEvent AMETHYST = SoundEvent.createVariableRangeEvent(McFriend.id("skills.amethyst"));
    static final SoundEvent RISER = SoundEvent.createVariableRangeEvent(McFriend.id("skills.riser"));
    static final SoundEvent KNOCK = SoundEvent.createVariableRangeEvent(McFriend.id("skills.stone_hit"));
    static SkillSounds.Hearing hearing;

    private SkillSounds() {
    }

    static float rand(double a, double b) {
        return (float)(a + CASE.nextDouble() * (b - a));
    }

    static float scatter() {
        return CASE.nextFloat() - CASE.nextFloat();
    }

    static void sound(SoundEvent z2, double thunder, double height) {
        if (hearing != null) {
            hearing.sound(z2.getLocation().toString(), thunder, height);
        } else {
            Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(z2, (float)height, (float)thunder));
        }
    }

    @ClientOnly
    interface Hearing {
        void sound(String var1, double var2, double var4);
    }
}
