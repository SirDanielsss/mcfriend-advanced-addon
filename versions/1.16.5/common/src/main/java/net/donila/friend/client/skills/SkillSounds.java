/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.client.skills;

import net.donila.friend.platform.ClientOnly;

import net.donila.friend.McFriend;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.client.sound.SoundInstance;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.Identifier;
import java.util.Random;

@ClientOnly
final class SkillSounds {
    static final Random CASE = new Random();
    static final SoundEvent PURR = new SoundEvent((Identifier)McFriend.id("skills.purr"));
    static final SoundEvent AMETHYST = new SoundEvent((Identifier)McFriend.id("skills.amethyst"));
    static final SoundEvent RISER = new SoundEvent((Identifier)McFriend.id("skills.riser"));
    static final SoundEvent KNOCK = new SoundEvent((Identifier)McFriend.id("skills.stone_hit"));
    static Hearing hearing;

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
            hearing.sound(z2.getId().toString(), thunder, height);
            return;
        }
        MinecraftClient.getInstance().getSoundManager().play((SoundInstance)PositionedSoundInstance.master((SoundEvent)z2, (float)((float)height), (float)((float)thunder)));
    }

    @ClientOnly
    static interface Hearing {
        public void sound(String var1, double var2, double var4);
    }
}

