package net.donila.friend.task;

import java.util.UUID;
import net.donila.friend.entity.BoryaEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;

public final class MinePrep implements Task {
    static final int RANK = 13;
    private int trip = -1;
    private int sentOffIn = -100;

    @Override
    public String name() {
        return "подготовка к шахте";
    }

    @Override
    public String doing() {
        return "готовится к шахте";
    }

    @Override
    public int rank() {
        return RANK;
    }

    @Override
    public boolean claims(BoryaEntity who) {
        OwnMine sh = who.ownMine();
        return (sh.fetchingTorches() || sh.requestingTorches())
            && !who.isSleeping()
            && !who.inFaint()
            && !who.perished()
            && !who.ordered();
    }

    @Override
    public void begin(BoryaEntity who) {
        this.trip = -1;
        this.sentOffIn = -100;
        if (who.ownMine().requestingTorches()) {
            who.stop();
        }
    }

    @Override
    public void tick(BoryaEntity who) {
        if (!(who.level() instanceof ServerLevel world3)) {
            return;
        }
        OwnMine sh = who.ownMine();
        if (sh.requestingTorches()) {
            if (who.goalsMove() != null) {
                who.stop();
            }
            UUID whose = sh.torchRequester();
            if (whose != null && world3.getPlayerByUUID(whose) instanceof ServerPlayer player && player.isAlive()) {
                who.getLookControl().setLookAt(player, 30.0F, 30.0F);
            }
            return;
        }

        if (sh.fetchingTorches()) {
            BlockPos chest = sh.torchChest();
            if (chest == null) {
                return;
            }
            double distSq = who.position().distanceToSqr(chest.getX() + 0.5, chest.getY() + 0.5, chest.getZ() + 0.5);
            boolean timeout = world3.getGameTime() - sh.torchChestSince() >= 240L;
            if (distSq <= 10.24 || timeout) {
                who.stop();
                who.getLookControl().setLookAt(chest.getX() + 0.5, chest.getY() + 0.5, chest.getZ() + 0.5);
                who.swing(InteractionHand.MAIN_HAND);
                world3.playSound(null, chest, SoundEvents.CHEST_OPEN, SoundSource.BLOCKS, 0.5F, 1.0F);
                sh.finishTorchChest(who, world3);
                return;
            }
            if ((who.trip() != this.trip || who.goalsMove() == null) && who.tickCount - this.sentOffIn >= 20) {
                who.hurry(true);
                who.sendTo(chest);
                this.trip = who.trip();
                this.sentOffIn = who.tickCount;
            }
        }
    }

    @Override
    public void end(BoryaEntity who) {
        if (this.trip >= 0 && who.trip() == this.trip) {
            who.stop();
        }
        this.trip = -1;
    }

    @Override
    public boolean done(BoryaEntity who) {
        OwnMine sh = who.ownMine();
        return !sh.fetchingTorches() && !sh.requestingTorches();
    }
}
