/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.task;
import net.donila.friend.platform.Platform;
import net.donila.friend.shim.Stacks;
import net.minecraft.text.TranslatableText;

import java.util.List;
import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.item.FormerOwnerPickaxe;
import net.donila.friend.skills.MineProgress;
import net.donila.friend.skills.MineWindow;
import net.donila.friend.talk.Lines;
import net.donila.friend.talk.Remark;
import net.donila.friend.task.Gaze;
import net.donila.friend.task.Task;
import net.donila.friend.task.Pickaxe;
import net.donila.friend.task.Underground;
import net.donila.friend.task.Received;
import net.minecraft.block.Blocks;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.inventory.Inventory;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.item.PickaxeItem;
import net.donila.friend.net.CustomPayload;
import net.minecraft.particle.ParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Hand;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

public final class LearnsToDig
implements Task {
    static final int RANK = 12;
    static final int LOOK2 = 15;
    static final int LONG = 600;
    private Step step2 = Step.TOOK_OUT;
    private PlayerEntity you;
    private int with;
    private boolean ended;
    private boolean learned;
    private boolean window;
    private Vec3d hand;
    public static volatile int effect;

    @Override
    public String name() {
        return "учится копать";
    }

    @Override
    public String doing() {
        return this.step2 == Step.TOOK_OUT ? "достаёт кирку хозяйки" : "научился копать";
    }

    @Override
    public int rank() {
        return 12;
    }

    @Override
    public boolean claims(BoryaEntity who) {
        World world;
        if (who.tasks().current() == this) {
            return !this.ended;
        }
        if (!Pickaxe.timeToLearns() || !((world = who.getEntityWorld()) instanceof ServerWorld)) {
            return false;
        }
        ServerWorld world3 = (ServerWorld)world;
        PlayerEntity you = Pickaxe.you(world3, who, 20.0);
        return Pickaxe.inPlace(world3, who, you) && Underground.free(who) && !who.bubble().say() && who.isOnGround() && !who.isTouchingWater();
    }

    @Override
    public void begin(BoryaEntity who) {
        PlayerEntity playerEntity;
        this.step2 = Step.TOOK_OUT;
        this.with = who.age;
        this.ended = false;
        this.learned = false;
        this.window = false;
        World world = who.getEntityWorld();
        if (world instanceof ServerWorld) {
            ServerWorld world3 = (ServerWorld)world;
            playerEntity = Pickaxe.you(world3, who, 28.0);
        } else {
            playerEntity = null;
        }
        this.you = playerEntity;
        who.stop();
        ItemStack pickaxe = LearnsToDig.foundPickaxe(who);
        if (!pickaxe.isEmpty()) {
            Inventory inventory;
            ItemStack inRightSide = who.getMainHandStack();
            if (!inRightSide.isEmpty() && (inventory = who.bag()) instanceof SimpleInventory) {
                SimpleInventory sack = (SimpleInventory)inventory;
                ItemStack NOT = sack.addStack(inRightSide.copy());
                who.setStackInHand(Hand.MAIN_HAND, NOT.isEmpty() ? ItemStack.EMPTY : NOT);
            }
            who.equipStack(EquipmentSlot.OFFHAND, Stacks.copyWithCount(pickaxe, 1));
            who.setEquipmentDropChance(EquipmentSlot.OFFHAND, 0.0f);
            who.show2(true);
        }
        this.hand = LearnsToDig.whereHand(who);
        who.eyes().look2(this.hand, false);
        McFriend.LOGGER.info("Боря: учёба кирке — достаю кирку {}", (pickaxe.isEmpty() ? "(кирки нет)" : pickaxe.getName().getString()));
    }

    static ItemStack foundPickaxe(BoryaEntity who) {
        ItemStack any = ItemStack.EMPTY;
        if (FormerOwnerPickaxe.she(who.getMainHandStack())) {
            return who.getMainHandStack();
        }
        if (who.getMainHandStack().getItem() instanceof PickaxeItem) {
            any = who.getMainHandStack();
        }
        for (int i = 0; i < who.bag().size(); ++i) {
            ItemStack s = who.bag().getStack(i);
            if (FormerOwnerPickaxe.she(s)) {
                return s;
            }
            if (!any.isEmpty() || !(s.getItem() instanceof PickaxeItem)) continue;
            any = s;
        }
        return any;
    }

    static Vec3d whereHand(BoryaEntity who) {
        float corner2 = who.bodyYaw * ((float)Math.PI / 180);
        double AHEAD = 0.55;
        double LEFT = 0.3;
        return new Vec3d(who.getX() - (double)MathHelper.sin((float)corner2) * AHEAD + (double)MathHelper.cos((float)corner2) * LEFT, who.getY() + (double)who.getHeight() * 0.58, who.getZ() + (double)MathHelper.cos((float)corner2) * AHEAD + (double)MathHelper.sin((float)corner2) * LEFT);
    }

    @Override
    public void tick(BoryaEntity who) {
        if (this.ended) {
            return;
        }
        if (who.age - this.with > 600) {
            this.ended = true;
            return;
        }
        who.eyes().look2(this.hand, false);
        if (this.step2 == Step.TOOK_OUT) {
            if (who.age - this.with >= 15) {
                this.learned2(who);
            }
            return;
        }
        if (!who.bubble().my(this)) {
            this.opensWindow(who);
            this.ended = true;
        }
    }

    private void learned2(BoryaEntity who) {
        World world;
        this.step2 = Step.SAY;
        if (!Pickaxe.can()) {
            ServerPlayerEntity player;
            if (MineProgress.showWall() == null || MineProgress.showNode() == null) {
                MineProgress.show2(List.of(), List.of("к1"));
            }
            MineProgress.plusLevelN();
            player = this.you instanceof ServerPlayerEntity ? (ServerPlayerEntity)this.you : null;
            if (player != null && Platform.get().canSend(player, MineWindow.TYPE)) {
                MineProgress.waitFirstDig();
            }
        }
        this.learned = true;
        world = who.getEntityWorld();
        if (world instanceof ServerWorld) {
            ServerWorld world3 = (ServerWorld)world;
            world3.spawnParticles((ParticleEffect)ParticleTypes.HAPPY_VILLAGER, who.getX(), who.getY() + 1.0, who.getZ(), 40, 0.5, 0.9, 0.5, 0.05);
        }
        who.showLevelN();
        if (this.you != null) {
            this.you.sendMessage((Text)new TranslatableText((String)"mcfriend.mine.level", (Object[])new Object[]{MineProgress.levelN()}), true);
            this.you.playSound(SoundEvents.BLOCK_GLASS_STEP, SoundCategory.PLAYERS, 1.0f, 1.0f);
            this.you.playSound((SoundEvent)SoundEvents.BLOCK_NOTE_BLOCK_BELL, SoundCategory.PLAYERS, 0.8f, 1.0f);
            this.you.sendMessage((Text)new TranslatableText((String)"mcfriend.mine.learned").formatted(Formatting.GREEN), false);
        }
        ++effect;
        McFriend.LOGGER.info("Боря: учёба кирке — как новый уровень: искры, звук, строка «уровень шахты {}», зелёная надпись", MineProgress.levelN());
        McFriend.LOGGER.info("Боря: учёба кирке — научился копать: «Деревянная кирка» открыта, уровень шахты {}, вместе {} мин, руды {}", new Object[]{MineProgress.levelN(), MineProgress.inPlaceInMine() / 1200L, MineProgress.oreLearns()});
        if (!Remark.say2(who, Lines.MINE_LEARNED, this)) {
            this.opensWindow(who);
            this.ended = true;
        }
    }

    private void opensWindow(BoryaEntity who) {
        if (this.window) {
            return;
        }
        this.window = true;
        who.pickaxe().windowWait = false;
        LearnsToDig.sentOffWindow(this.you);
    }

    static void sentOffWindow(PlayerEntity you) {
        ServerPlayerEntity player;
        if (you instanceof ServerPlayerEntity && Platform.get().canSend((ServerPlayerEntity)(player = (ServerPlayerEntity)you), MineWindow.TYPE)) {
            Platform.get().sendToPlayer((ServerPlayerEntity)player, (CustomPayload)new MineWindow());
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
        who.toolFor(Blocks.COAL_ORE.getDefaultState());
        Gaze.release2(who, this.hand);
        if (this.learned && !this.window) {
            who.pickaxe().windowWait = true;
        }
        this.you = null;
        this.hand = null;
    }

    private static enum Step {
        TOOK_OUT,
        SAY;

    }
}

