package net.donila.friend.entity;

import net.donila.friend.talk.Lines;
import net.donila.friend.talk.Remark;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.JukeboxBlockEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.registry.Registry;
import net.minecraft.world.chunk.WorldChunk;

final class MusicReaction {
    private BlockPos lastSource;
    private String lastDisc;
    private long nextRemark;

    void listen(BoryaEntity who) {
        ServerWorld world = (ServerWorld) who.getEntityWorld();
        BlockPos here = who.getBlockPos();
        JukeboxBlockEntity nearest = null;
        double distance = 144;
        for (int x = (here.getX() - 12) >> 4; x <= (here.getX() + 12) >> 4; x++) {
            for (int z = (here.getZ() - 12) >> 4; z <= (here.getZ() + 12) >> 4; z++) {
                WorldChunk chunk = world.getChunkManager().getWorldChunk(x, z);
                if (chunk == null) continue;
                for (BlockEntity entity : chunk.getBlockEntities().values()) {
                    if (!(entity instanceof JukeboxBlockEntity) || !((PlayingRecord) entity).mcfriend$isPlaying()) continue;
                    JukeboxBlockEntity box = (JukeboxBlockEntity) entity;
                    BlockPos pos = box.getPos();
                    double d = who.squaredDistanceTo(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5);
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

        BlockPos pos = nearest.getPos();
        String disc = Registry.ITEM.getId(nearest.getRecord().getItem()).getPath();
        long now = world.getTime();
        boolean changed = !pos.equals(lastSource) || !disc.equals(lastDisc);
        if (changed && now >= nextRemark && !who.bubble().say()) {
            boolean creepy = disc.equals("music_disc_5") || disc.equals("music_disc_11") || disc.equals("music_disc_13");
            boolean special = disc.equals("music_disc_pigstep") || disc.equals("music_disc_otherside");
            Remark.say2(who, creepy ? Lines.MUSIC_CREEPY : special ? Lines.MUSIC_SPECIAL : Lines.MUSIC, this);
            lastSource = pos;
            lastDisc = disc;
            nextRemark = now + 200;
        }
        if (distance > 16 && who.getNavigation().isIdle()) {
            who.getNavigation().startMovingTo(pos.getX() + 0.5, pos.getY() + 1, pos.getZ() + 0.5, 0.8);
        }
        double sway = Math.sin(now * Math.PI / 20) * 0.45;
        who.getLookControl().lookAt(pos.getX() + 0.5 + sway, pos.getY() + 0.8, pos.getZ() + 0.5);
    }
}
