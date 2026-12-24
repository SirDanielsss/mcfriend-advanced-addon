package net.donila.friend.module.carryon;

import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.donila.friend.platform.Platform;
import net.donila.friend.talk.CarrySpeech;
import net.donila.friend.talk.PlayerLanguage;
import java.util.UUID;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.module.FriendModule;
import net.donila.friend.module.FriendModules;
import net.donila.friend.talk.Lines;
import net.donila.friend.talk.Remark;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.nbt.NbtString;

public final class CarryOnModule implements FriendModule {
    private static final String CARRIED = "mcfriend.carryon.placed";

    @Override public String id() { return "carryon"; }

    @Override
    public boolean canPickUp(BoryaEntity borya, UUID player) {
        if (!FriendModules.option("carryon.ownerOnly", true)) return true;
        return borya.home().home() == null || borya.home().home().whose() == null || player.equals(borya.home().home().whose());
    }

    // Only the copy owned by Carry On receives the marker.
    public static void markCarried(NbtCompound saved, BoryaEntity borya) {
        if (!FriendModules.enabled("carryon")) return;
        NbtList tags = saved.getList("Tags", 8);
        tags.add(NbtString.of(CARRIED));
        saved.put("Tags", tags);
        if (!FriendModules.option("carryon.remarks", true) || !(borya.getEntityWorld() instanceof ServerWorld)) return;
        ServerWorld level = (ServerWorld) borya.getEntityWorld();
        Lines.Phrase phrase = Lines.aboutIt(Lines.CARRY_PICKUP, borya, borya.met(), level.random);
        if (phrase.piece2().isEmpty()) return;
        String mood = phrase.piece2().get(0).voice();
        for (ServerPlayerEntity listener : level.getPlayers()) {
            if (listener.squaredDistanceTo(borya) > 64) continue;
            StringBuilder message = new StringBuilder();
            for (Lines.Piece piece : phrase.piece2()) {
                String text = piece.textFor(PlayerLanguage.code(listener));
                if (!text.isEmpty()) {
                    if (message.length() != 0) message.append(' ');
                    message.append(text);
                }
            }
            if (message.length() != 0) {
                Platform.get().sendToPlayer(listener, new CarrySpeech(message.toString(), mood == null ? "спокойно" : mood));
            }
        }
    }

    @Override
    public void tick(BoryaEntity borya) {
        if (!borya.removeScoreboardTag(CARRIED)) return;
        borya.stop();
        borya.diary().write(borya.getEntityWorld().getTime(), "меня перенесли", "Меня принесли на руках", "", 1, "Carry On");
        if (FriendModules.option("carryon.remarks", true) && !borya.isOnFire() && !borya.isInLava()
                && borya.getTarget() == null && !borya.inFaint()) {
            Remark.say2(borya, Lines.CARRY_SAFE, null);
        }
    }
}
