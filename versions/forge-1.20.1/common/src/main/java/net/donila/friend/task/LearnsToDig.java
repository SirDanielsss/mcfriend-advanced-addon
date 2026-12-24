package net.donila.friend.task;

import java.util.List;
import net.donila.friend.platform.Platform;
import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.item.FormerOwnerPickaxe;
import net.donila.friend.skills.MineProgress;
import net.donila.friend.skills.MineWindow;
import net.donila.friend.skills.SkillSync;
import net.donila.friend.talk.Lines;
import net.donila.friend.talk.Remark;

import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.PickaxeItem;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

public final class LearnsToDig implements Task {
    static final int RANK = 12;
    static final int LOOK2 = 15;
    static final int LONG = 600;
    private LearnsToDig.Step step2 = LearnsToDig.Step.TOOK_OUT;
    private Player you;
    private int with;
    private boolean ended;
    private boolean learned;
    private boolean window;
    private Vec3 hand;
    public static volatile int effect;

    @Override
    public String name() {
        return "учится копать";
    }

    @Override
    public String doing() {
        return this.step2 == LearnsToDig.Step.TOOK_OUT ? "достаёт кирку хозяйки" : "научился копать";
    }

    @Override
    public int rank() {
        return 12;
    }

    @Override
    public boolean claims(BoryaEntity who) {
        if (who.tasks().current() == this) {
            return !this.ended;
        } else if (Pickaxe.timeToLearns() && who.level() instanceof ServerLevel world3) {
            Player var4 = Pickaxe.you(world3, who, 20.0);
            return Pickaxe.inPlace(world3, who, var4) && Underground.free(who) && !who.bubble().say() && who.onGround() && !who.isInWater();
        } else {
            return false;
        }
    }

    @Override
    public void begin(BoryaEntity who) {
        this.step2 = LearnsToDig.Step.TOOK_OUT;
        this.with = who.tickCount;
        this.ended = false;
        this.learned = false;
        this.window = false;
        this.you = who.level() instanceof ServerLevel world3 ? Pickaxe.you(world3, who, 28.0) : null;
        who.stop();
        ItemStack pickaxe = foundPickaxe(who);
        if (!pickaxe.isEmpty()) {
            ItemStack inRightSide = who.getMainHandItem();
            if (!inRightSide.isEmpty() && who.bag() instanceof SimpleContainer sack) {
                ItemStack NOT = sack.addItem(inRightSide.copy());
                who.setItemInHand(InteractionHand.MAIN_HAND, NOT.isEmpty() ? ItemStack.EMPTY : NOT);
            }

            who.setItemSlot(EquipmentSlot.OFFHAND, pickaxe.copyWithCount(1));
            who.setDropChance(EquipmentSlot.OFFHAND, 0.0F);
            who.show2(true);
        }

        this.hand = whereHand(who);
        who.eyes().look2(this.hand, false);
        McFriend.LOGGER.info("Боря: учёба кирке — достаю кирку {}", pickaxe.isEmpty() ? "(кирки нет)" : pickaxe.getHoverName().getString());
    }

    static ItemStack foundPickaxe(BoryaEntity who) {
        ItemStack any = ItemStack.EMPTY;
        if (FormerOwnerPickaxe.she(who.getMainHandItem())) {
            return who.getMainHandItem();
        }

        if (who.getMainHandItem().getItem() instanceof PickaxeItem) {
            any = who.getMainHandItem();
        }

        for (int i = 0; i < who.bag().getContainerSize(); i++) {
            ItemStack s = who.bag().getItem(i);
            if (FormerOwnerPickaxe.she(s)) {
                return s;
            }

            if (any.isEmpty() && s.getItem() instanceof PickaxeItem) {
                any = s;
            }
        }

        return any;
    }

    static Vec3 whereHand(BoryaEntity who) {
        float corner2 = who.yBodyRot * (float) (Math.PI / 180.0);
        double AHEAD = 0.55;
        double LEFT = 0.3;
        return new Vec3(
            who.getX() - Mth.sin(corner2) * AHEAD + Mth.cos(corner2) * LEFT,
            who.getY() + who.getBbHeight() * 0.58,
            who.getZ() + Mth.cos(corner2) * AHEAD + Mth.sin(corner2) * LEFT
        );
    }

    @Override
    public void tick(BoryaEntity who) {
        if (!this.ended) {
            if (who.tickCount - this.with > 600) {
                this.ended = true;
            } else {
                who.eyes().look2(this.hand, false);
                if (this.step2 == LearnsToDig.Step.TOOK_OUT) {
                    if (who.tickCount - this.with >= 15) {
                        this.learned2(who);
                    }
                } else {
                    if (!who.bubble().my(this)) {
                        this.opensWindow(who);
                        this.ended = true;
                    }
                }
            }
        }
    }

    private void learned2(BoryaEntity who) {
        this.step2 = LearnsToDig.Step.SAY;
        if (!Pickaxe.can()) {
            if (MineProgress.showWall() == null || MineProgress.showNode() == null) {
                MineProgress.show2(List.of(), List.of("к1"));
            }

            MineProgress.plusLevelN();
            if (this.you instanceof ServerPlayer player && Platform.get().canSend(player, MineWindow.ID)) {
                MineProgress.waitFirstDig();
            }
        }

        this.learned = true;
        if (who.level() instanceof ServerLevel world3) {
            world3.sendParticles(ParticleTypes.HAPPY_VILLAGER, who.getX(), who.getY() + 1.0, who.getZ(), 40, 0.5, 0.9, 0.5, 0.05);
        }

        who.showLevelN();
        if (this.you != null) {
            this.you.displayClientMessage(Component.translatable("mcfriend.mine.level", new Object[]{MineProgress.levelN()}), true);
            this.you.playNotifySound(SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 1.0F, 1.0F);
            this.you.playNotifySound((SoundEvent)SoundEvents.NOTE_BLOCK_BELL.value(), SoundSource.PLAYERS, 0.8F, 1.0F);
            this.you.displayClientMessage(Component.translatable("mcfriend.mine.learned").withStyle(ChatFormatting.GREEN), false);
        }

        effect++;
        McFriend.LOGGER.info("Боря: учёба кирке — как новый уровень: искры, звук, строка «уровень шахты {}», зелёная надпись", MineProgress.levelN());
        McFriend.LOGGER
            .info(
                "Боря: учёба кирке — научился копать: «Деревянная кирка» открыта, уровень шахты {}, вместе {} мин, руды {}",
                new Object[]{MineProgress.levelN(), MineProgress.inPlaceInMine() / 1200L, MineProgress.oreLearns()}
            );
        if (!Remark.say2(who, Lines.MINE_LEARNED, this)) {
            this.opensWindow(who);
            this.ended = true;
        }
    }

    private void opensWindow(BoryaEntity who) {
        if (!this.window) {
            this.window = true;
            who.pickaxe().windowWait = false;
            sentOffWindow(this.you);
        }
    }

    static void sentOffWindow(Player you) {
        if (you instanceof ServerPlayer player && Platform.get().canSend(player, MineWindow.ID)) {
            SkillSync.sendNow(player);
            Platform.get().sendToPlayer(player, new MineWindow());
            McFriend.LOGGER.info("Боря: учёба кирке — окно шахты у тебя");
        }
    }

    @Override
    public boolean done(BoryaEntity who) {
        return this.ended;
    }

    @Override
    public void end(BoryaEntity who) {
        who.show2(false);
        Received.byTakeFromHand(who);
        who.toolFor(Blocks.COAL_ORE.defaultBlockState());
        Gaze.release2(who, this.hand);
        if (this.learned && !this.window) {
            who.pickaxe().windowWait = true;
        }

        this.you = null;
        this.hand = null;
    }

    private enum Step {
        TOOK_OUT,
        SAY;
    }
}
