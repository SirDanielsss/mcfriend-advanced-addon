package net.donila.friend.task;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.entity.BoryaSack;
import net.donila.friend.talk.Lines;
import net.donila.friend.talk.Remark;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Container;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

final class Workshop {
    static final int KNOCK = 3;
    static final int BETWEEN = 7;
    static final int SHOW = 20;
    static final int PHRASE_WAIT = 200;
    static final double CLOSE = 2.0;
    static final int WILL_REACH = 1200;
    private final BlockPos craftingTable;
    private final ArrayDeque<WoodenThings.Product> queue;
    final List<WoodenThings.Product> made = new ArrayList<>();
    private Workshop.Step step2 = Workshop.Step.GO;
    private int tick2;
    private int knock;
    private boolean show3;
    private ItemStack wasLeft = ItemStack.EMPTY;
    private ItemStack made2 = ItemStack.EMPTY;
    private int trip = -1;
    private BlockPos sentOff;
    private long goNotEarly;
    private long willReachTo = -1L;
    private int notLeftPlace;
    String whySo = "";
    private Object phrase;
    private int phraseWait;
    private Vec3 hand;
    boolean withoutPhrase;

    Workshop(BlockPos craftingTable, List<? extends WoodenThings.Product> what) {
        this.craftingTable = craftingTable.immutable();
        this.queue = new ArrayDeque<>(what);
    }

    BlockPos craftingTable() {
        return this.craftingTable;
    }

    WoodenThings.Product now2() {
        return this.queue.peek();
    }

    ItemStack master() {
        WoodenThings.Product z2 = this.queue.peek();
        return z2 == null ? ItemStack.EMPTY : new ItemStack(z2.object());
    }

    Workshop.Step step2() {
        return this.step2;
    }

    boolean tick(BoryaEntity who, ServerLevel world3, Object whose) {
        if (this.step2 != Workshop.Step.READY && this.step2 != Workshop.Step.NOT_LEFT_PLACE) {
            if (!world3.getBlockState(this.craftingTable).is(Blocks.CRAFTING_TABLE)) {
                return this.notLeftPlace(who, "верстака нет");
            }

            if (who.answer3()) {
                return false;
            }

            Vec3 center = Vec3.atCenterOf(this.craftingTable);
            switch (this.step2) {
                case GO:
                    if (this.willReachTo < 0L) {
                        this.willReachTo = world3.getGameTime() + 1200L;
                    }

                    if (this.alongWillReach(who, world3)) {
                        if (this.trip >= 0 && who.trip() == this.trip) {
                            who.stop();
                        }

                        this.trip = -1;
                        this.step2 = Workshop.Step.ALONG_RETURN;
                        this.tick2 = 0;
                    } else if (this.notLeftPlace >= 3 || world3.getGameTime() > this.willReachTo) {
                        return this.notLeftPlace(who, "не дошёл до верстака");
                    }
                    break;
                case ALONG_RETURN:
                    Gaze.eye3(who, center);
                    if (++this.tick2 >= 6 && (Gaze.asideTo(who, center) <= 15.0 || this.tick2 >= 30)) {
                        this.step2 = Workshop.Step.KNOCK;
                        this.tick2 = 0;
                        this.knock = 0;
                    }
                    break;
                case KNOCK:
                    Gaze.eye3(who, center);
                    if (this.tick2 % 7 == 0 && this.knock < 3) {
                        who.swing(InteractionHand.MAIN_HAND);
                        world3.playSound(null, this.craftingTable, SoundEvents.WOOD_HIT, SoundSource.BLOCKS, 0.7F, 0.85F + who.getRandom().nextFloat() * 0.2F);
                        this.knock++;
                    }

                    this.tick2++;
                    if (this.knock >= 3 && this.tick2 >= 21) {
                        WoodenThings.Product in = this.queue.peek();
                        ItemStack thing2 = in instanceof WoodenThings.Order order
                            ? WoodenThings.withDoes(who, world3, order)
                            : IronThings.withDoes(who, world3, (IronThings.ArmorPiece)in);
                        if (thing2.isEmpty()) {
                            return this.notLeftPlace(
                                who,
                                (
                                        in.tier() == WoodenThings.Tier.IRON
                                            ? "не хватило слитков, палок или досок на "
                                            : (in.tier() == WoodenThings.Tier.STONE ? "не хватило камня или палок на " : "не хватило дерева на ")
                                    )
                                    + in.displayName()
                            );
                        }

                        who.stockIron().recount();
                        this.show2(who, thing2);
                        this.made2 = thing2.copy();
                        ItemStack remainder = who.stow(thing2);
                        if (!remainder.isEmpty()) {
                            who.spawnAtLocation(remainder);
                        }

                        world3.playSound(null, who.blockPosition(), SoundEvents.ITEM_PICKUP, SoundSource.NEUTRAL, 0.3F, 1.5F);
                        McFriend.LOGGER.info("Боря: добыча — сделал {} у верстака {}", in.displayName(), this.craftingTable.toShortString());
                        this.phrase = null;
                        this.phraseWait = 0;
                        if (!this.withoutPhrase && WoodenThings.youNearby(who) != null) {
                            Object sign = new Object();
                            List<ResourceLocation> all = List.of(Lines.TOOL_SHORT_MADE, Lines.STONE_MADE, Lines.IRON_MADE);
                            ResourceLocation kind = in.tier() == WoodenThings.Tier.IRON
                                ? Lines.IRON_MADE
                                : (in.tier() == WoodenThings.Tier.STONE ? Lines.STONE_MADE : Lines.TOOL_SHORT_MADE);
                            long t = world3.getGameTime();
                            boolean may = all.stream().allMatch(dX -> dX.equals(kind) || who.said().may(dX, t));
                            if (may && Remark.say2(who, kind, sign, Set.of(), Set.of(), Map.of("вещь", in.displayName()))) {
                                this.phrase = sign;

                                for (ResourceLocation d3 : all) {
                                    if (!d3.equals(kind)) {
                                        who.said().was(d3, t);
                                    }
                                }
                            }
                        }

                        this.hand = LearnsToDig.whereHand(who);
                        this.step2 = Workshop.Step.SHOW;
                        this.tick2 = 0;
                    }
                    break;
                case SHOW:
                    who.eyes().look2(this.hand, false);
                    this.tick2++;
                    boolean say = this.phrase != null && who.bubble().my(this.phrase);
                    if (say && who.bubble().whose() != this.phrase && ++this.phraseWait >= 200) {
                        McFriend.LOGGER.info("Боря: добыча — фраза про {} не дождалась очереди за {} с: не говорю", this.queue.peek().displayName(), 10);
                        this.phraseAway(who);
                        say = false;
                    }

                    if (this.tick2 >= 20 && !say) {
                        this.phrase = null;
                        this.byTakeShow(who);
                        inPawBest(who, this.made2);
                        if (this.queue.peek() instanceof IronThings.ArmorPiece) {
                            Gear.wearIt(who);
                        }

                        this.made2 = ItemStack.EMPTY;
                        this.made.add(this.queue.poll());
                        if (this.queue.isEmpty()) {
                            this.releaseGaze(who);
                            this.step2 = Workshop.Step.READY;
                            return true;
                        }

                        this.step2 = Workshop.Step.KNOCK;
                        this.tick2 = 0;
                        this.knock = 0;
                    }
            }

            return false;
        } else {
            return true;
        }
    }

    private boolean notLeftPlace(BoryaEntity who, String whySo) {
        this.whySo = whySo;
        this.step2 = Workshop.Step.NOT_LEFT_PLACE;
        this.phraseAway(who);
        this.byTakeShow(who);
        this.releaseGaze(who);
        McFriend.LOGGER.info("Боря: добыча — за верстаком не вышло: {}", whySo);
        return true;
    }

    private static void inPawBest(BoryaEntity who, ItemStack made) {
        ItemStack inPaw = who.getMainHandItem();
        int cellN = BoryaSack.own2(made);
        if (!made.isEmpty()
            && !inPaw.isEmpty()
            && cellN >= 0
            && BoryaSack.own2(inPaw) == cellN
            && BoryaSack.weightTool(made) > BoryaSack.weightTool(inPaw)) {
            Container sack = who.bag();

            for (int i = 0; i < sack.getContainerSize(); i++) {
                ItemStack s = sack.getItem(i);
                if (ItemStack.isSameItemSameComponents(s, made)) {
                    sack.setItem(i, inPaw);
                    who.setItemInHand(InteractionHand.MAIN_HAND, s);
                    who.setDropChance(EquipmentSlot.MAINHAND, 2.0F);
                    McFriend.LOGGER.info("Боря: добыча — {} в лапу вместо {}", s.getHoverName().getString(), inPaw.getHoverName().getString());
                    return;
                }
            }
        }
    }

    private void show2(BoryaEntity who, ItemStack thing2) {
        if (!this.show3) {
            this.wasLeft = who.getOffhandItem().copy();
        }

        who.setItemSlot(EquipmentSlot.OFFHAND, thing2.copyWithCount(1));
        who.setDropChance(EquipmentSlot.OFFHAND, 0.0F);
        who.show2(true);
        this.show3 = true;
    }

    void byTakeShow(BoryaEntity who) {
        if (this.show3) {
            this.show3 = false;
            who.show2(false);
            who.setItemSlot(EquipmentSlot.OFFHAND, this.wasLeft);
            who.setDropChance(EquipmentSlot.OFFHAND, 0.085F);
            this.wasLeft = ItemStack.EMPTY;
        }
    }

    private void phraseAway(BoryaEntity who) {
        if (this.phrase != null && who.bubble().my(this.phrase) && who.bubble().whose() != this.phrase) {
            who.bubble().breakOff(this.phrase);
        }

        this.phrase = null;
    }

    private void releaseGaze(BoryaEntity who) {
        Gaze.release2(who, this.hand);
        Gaze.release2(who, Vec3.atCenterOf(this.craftingTable));
        this.hand = null;
    }

    void throwName2(BoryaEntity who) {
        this.phraseAway(who);
        this.byTakeShow(who);
        this.releaseGaze(who);
        if (this.trip >= 0 && who.trip() == this.trip) {
            who.stop();
        }

        this.trip = -1;
    }

    private boolean alongWillReach(BoryaEntity who, ServerLevel world3) {
        double dx = who.getX() - (this.craftingTable.getX() + 0.5);
        double dz = who.getZ() - (this.craftingTable.getZ() + 0.5);
        if (Math.hypot(dx, dz) <= 2.0 && Math.abs(who.getY() - this.craftingTable.getY()) < 2.5) {
            return true;
        }

        long now2 = world3.getGameTime();
        boolean go2 = this.trip >= 0 && who.trip() == this.trip;
        if (!go2 && now2 >= this.goNotEarly) {
            BlockPos whereTo = WoodenThings.whereGettingUp(world3, who, this.craftingTable);
            if (whereTo != null && who.sendTo(whereTo)) {
                this.trip = who.trip();
                this.sentOff = whereTo;
            } else {
                this.notLeftPlace++;
            }

            this.goNotEarly = now2 + 20L;
        }

        return false;
    }

    enum Step {
        GO,
        ALONG_RETURN,
        KNOCK,
        SHOW,
        READY,
        NOT_LEFT_PLACE;
    }
}
