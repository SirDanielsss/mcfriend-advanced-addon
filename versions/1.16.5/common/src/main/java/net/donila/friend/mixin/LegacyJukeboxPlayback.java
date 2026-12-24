package net.donila.friend.mixin;

import net.donila.friend.entity.PlayingRecord;
import net.minecraft.block.entity.JukeboxBlockEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.registry.Registry;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(JukeboxBlockEntity.class)
public abstract class LegacyJukeboxPlayback implements PlayingRecord {
    @Unique private long mcfriend$endsAt;

    @Inject(method = "setRecord", at = @At("RETURN"))
    private void mcfriend$recordChanged(ItemStack stack, CallbackInfo ci) {
        World world = ((JukeboxBlockEntity)(Object)this).getWorld();
        if (world == null || world.isClient || stack.isEmpty()) {
            mcfriend$endsAt = 0;
            return;
        }
        // Legacy discs have no server-side playback clock.
        int seconds;
        switch (Registry.ITEM.getId(stack.getItem()).getPath()) {
            case "music_disc_13": seconds = 178; break;
            case "music_disc_cat": case "music_disc_chirp": seconds = 185; break;
            case "music_disc_blocks": seconds = 345; break;
            case "music_disc_far": seconds = 174; break;
            case "music_disc_mall": seconds = 197; break;
            case "music_disc_mellohi": seconds = 96; break;
            case "music_disc_stal": seconds = 150; break;
            case "music_disc_strad": seconds = 188; break;
            case "music_disc_ward": seconds = 251; break;
            case "music_disc_11": seconds = 71; break;
            case "music_disc_wait": seconds = 238; break;
            case "music_disc_pigstep": seconds = 148; break;
            default: seconds = 60;
        }
        mcfriend$endsAt = world.getTime() + seconds * 20L;
    }

    @Override
    public boolean mcfriend$isPlaying() {
        JukeboxBlockEntity box = (JukeboxBlockEntity)(Object)this;
        return box.getWorld() != null && !box.getRecord().isEmpty() && box.getWorld().getTime() < mcfriend$endsAt;
    }
}
