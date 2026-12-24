package net.donila.friend.entity;

import net.donila.friend.talk.Lines;
import net.donila.friend.talk.Remark;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.JukeboxBlockEntity;
import net.minecraft.world.level.chunk.LevelChunk;

final class MusicReaction {
    private BlockPos lastSource;
    private String lastDisc;
    private long nextRemark;

    void listen(BoryaEntity who) {
        ServerLevel world = (ServerLevel) who.level();
        BlockPos here = who.blockPosition();
        JukeboxBlockEntity nearest = null;
        double distance = 144;
        for (int x = (here.getX() - 12) >> 4; x <= (here.getX() + 12) >> 4; x++) {
            for (int z = (here.getZ() - 12) >> 4; z <= (here.getZ() + 12) >> 4; z++) {
                LevelChunk chunk = world.getChunkSource().getChunkNow(x, z);
                if (chunk == null) continue;
                for (BlockEntity entity : chunk.getBlockEntities().values()) {
                    if (!(entity instanceof JukeboxBlockEntity box) || !box.getSongPlayer().isPlaying()) continue;
                    BlockPos pos = box.getBlockPos();
                    double d = who.distanceToSqr(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5);
                    if (d <= distance) {
                        nearest = box;
                        distance = d;
                    }
                }
            }
        }
        if (nearest == null) {
            lastSource = null;
            return;
        }

        BlockPos pos = nearest.getBlockPos();
        String disc = BuiltInRegistries.ITEM.getKey(nearest.getItem(0).getItem()).getPath();
        long now = world.getGameTime();
        boolean changed = !pos.equals(lastSource) || !disc.equals(lastDisc);
        if (changed && now >= nextRemark && !who.bubble().say()) {
            boolean creepy = disc.equals("music_disc_5") || disc.equals("music_disc_11") || disc.equals("music_disc_13");
            boolean special = disc.equals("music_disc_pigstep") || disc.equals("music_disc_otherside");
            Remark.say2(who, creepy ? Lines.MUSIC_CREEPY : special ? Lines.MUSIC_SPECIAL : Lines.MUSIC, this);
            lastSource = pos;
            lastDisc = disc;
            nextRemark = now + 200;
        }
        if (distance > 16 && who.getNavigation().isDone()) {
            who.getNavigation().moveTo(pos.getX() + 0.5, pos.getY() + 1, pos.getZ() + 0.5, 0.8);
        }
        double sway = Math.sin(now * Math.PI / 20) * 0.45;
        who.getLookControl().setLookAt(pos.getX() + 0.5 + sway, pos.getY() + 0.8, pos.getZ() + 0.5);
    }
}
