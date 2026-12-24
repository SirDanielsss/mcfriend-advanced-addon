/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.task;
import net.donila.friend.shim.Stacks;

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
import net.donila.friend.task.Gaze;
import net.donila.friend.task.WoodenThings;
import net.donila.friend.task.IronThings;
import net.donila.friend.task.Gear;
import net.donila.friend.task.LearnsToDig;
import net.minecraft.block.Blocks;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.inventory.Inventory;
import net.minecraft.item.ItemConvertible;
import net.minecraft.item.ItemStack;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.Hand;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.Vec3i;

final class Workshop {
    static final int KNOCK = 3;
    static final int BETWEEN = 7;
    static final int SHOW = 20;
    static final int PHRASE_WAIT = 200;
    static final double CLOSE = 2.0;
    static final int WILL_REACH = 1200;
    private final BlockPos craftingTable;
    private final ArrayDeque<WoodenThings.Product> queue;
    final List<WoodenThings.Product> made = new ArrayList<WoodenThings.Product>();
    private Step step2 = Step.GO;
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
    private Vec3d hand;
    boolean withoutPhrase;

    Workshop(BlockPos craftingTable, List<? extends WoodenThings.Product> what) {
        this.craftingTable = craftingTable.toImmutable();
        this.queue = new ArrayDeque<WoodenThings.Product>(what);
    }

    BlockPos craftingTable() {
        return this.craftingTable;
    }

    WoodenThings.Product now2() {
        return this.queue.peek();
    }

    ItemStack master() {
        WoodenThings.Product z2 = this.queue.peek();
        return z2 == null ? ItemStack.EMPTY : new ItemStack((ItemConvertible)z2.object());
    }

    Step step2() {
        return this.step2;
    }

    boolean tick(BoryaEntity who, ServerWorld world3, Object whose) {
        if (this.step2 == Step.READY || this.step2 == Step.NOT_LEFT_PLACE) {
            return true;
        }
        if (!world3.getBlockState(this.craftingTable).isOf(Blocks.CRAFTING_TABLE)) {
            return this.notLeftPlace(who, "верстака нет");
        }
        if (who.answer3()) {
            return false;
        }
        Vec3d center = Vec3d.ofCenter((Vec3i)this.craftingTable);
        switch (this.step2.ordinal()) {
            case 0: {
                if (this.willReachTo < 0L) {
                    this.willReachTo = world3.getTime() + 1200L;
                }
                if (this.alongWillReach(who, world3)) {
                    if (this.trip >= 0 && who.trip() == this.trip) {
                        who.stop();
                    }
                    this.trip = -1;
                    this.step2 = Step.ALONG_RETURN;
                    this.tick2 = 0;
                    break;
                }
                if (this.notLeftPlace < 3 && world3.getTime() <= this.willReachTo) break;
                return this.notLeftPlace(who, "не дошёл до верстака");
            }
            case 1: {
                Gaze.eye3(who, center);
                if (++this.tick2 < 6 || !(Gaze.asideTo((MobEntity)who, center) <= 15.0) && this.tick2 < 30) break;
                this.step2 = Step.KNOCK;
                this.tick2 = 0;
                this.knock = 0;
                break;
            }
            case 2: {
                ItemStack thing2;
                Gaze.eye3(who, center);
                if (this.tick2 % 7 == 0 && this.knock < 3) {
                    who.swingHand(Hand.MAIN_HAND);
                    world3.playSound(null, this.craftingTable, SoundEvents.BLOCK_WOOD_HIT, SoundCategory.BLOCKS, 0.7f, 0.85f + who.getEntityWorld().random.nextFloat() * 0.2f);
                    ++this.knock;
                }
                ++this.tick2;
                if (this.knock < 3 || this.tick2 < 21) break;
                WoodenThings.Product in = this.queue.peek();
                if (in instanceof WoodenThings.Order) {
                    WoodenThings.Order order = (WoodenThings.Order)in;
                    thing2 = WoodenThings.withDoes(who, world3, order);
                } else {
                    thing2 = IronThings.withDoes(who, world3, (IronThings.ArmorPiece)in);
                }
                if (thing2.isEmpty()) {
                    return this.notLeftPlace(who, (in.tier() == WoodenThings.Tier.IRON ? "не хватило слитков, палок или досок на " : (in.tier() == WoodenThings.Tier.STONE ? "не хватило камня или палок на " : "не хватило дерева на ")) + in.displayName());
                }
                who.stockIron().recount();
                this.show2(who, thing2);
                this.made2 = thing2.copy();
                ItemStack remainder = who.stow(thing2);
                if (!remainder.isEmpty()) {
                    who.dropStack(remainder);
                }
                world3.playSound(null, who.getBlockPos(), SoundEvents.ENTITY_ITEM_PICKUP, SoundCategory.NEUTRAL, 0.3f, 1.5f);
                McFriend.LOGGER.info("Боря: добыча — сделал {} у верстака {}", in.displayName(), this.craftingTable.toShortString());
                this.phrase = null;
                this.phraseWait = 0;
                if (!this.withoutPhrase && WoodenThings.youNearby(who) != null) {
                    Object sign = new Object();
                    List<Identifier> all = List.of(Lines.TOOL_SHORT_MADE, Lines.STONE_MADE, Lines.IRON_MADE);
                    Identifier kind = in.tier() == WoodenThings.Tier.IRON ? Lines.IRON_MADE : (in.tier() == WoodenThings.Tier.STONE ? Lines.STONE_MADE : Lines.TOOL_SHORT_MADE);
                    long t = world3.getTime();
                    boolean may = all.stream().allMatch(d3 -> d3.equals(kind) || who.said().may((Identifier)d3, t));
                    if (may && Remark.say2(who, kind, sign, Set.of(), Set.of(), Map.of("вещь", in.displayName()))) {
                        this.phrase = sign;
                        for (Identifier d22 : all) {
                            if (d22.equals(kind)) continue;
                            who.said().was(d22, t);
                        }
                    }
                }
                this.hand = LearnsToDig.whereHand(who);
                this.step2 = Step.SHOW;
                this.tick2 = 0;
                break;
            }
            case 3: {
                boolean say;
                who.eyes().look2(this.hand, false);
                ++this.tick2;
                boolean bl = say = this.phrase != null && who.bubble().my(this.phrase);
                if (say && who.bubble().whose() != this.phrase && ++this.phraseWait >= 200) {
                    McFriend.LOGGER.info("Боря: добыча — фраза про {} не дождалась очереди за {} с: не говорю", this.queue.peek().displayName(), 10);
                    this.phraseAway(who);
                    say = false;
                }
                if (this.tick2 < 20 || say) break;
                this.phrase = null;
                this.byTakeShow(who);
                Workshop.inPawBest(who, this.made2);
                if (this.queue.peek() instanceof IronThings.ArmorPiece) {
                    Gear.wearIt(who);
                }
                this.made2 = ItemStack.EMPTY;
                this.made.add(this.queue.poll());
                if (this.queue.isEmpty()) {
                    this.releaseGaze(who);
                    this.step2 = Step.READY;
                    return true;
                }
                this.step2 = Step.KNOCK;
                this.tick2 = 0;
                this.knock = 0;
                break;
            }
        }
        return false;
    }

    private boolean notLeftPlace(BoryaEntity who, String whySo) {
        this.whySo = whySo;
        this.step2 = Step.NOT_LEFT_PLACE;
        this.phraseAway(who);
        this.byTakeShow(who);
        this.releaseGaze(who);
        McFriend.LOGGER.info("Боря: добыча — за верстаком не вышло: {}", whySo);
        return true;
    }

    private static void inPawBest(BoryaEntity who, ItemStack made) {
        ItemStack inPaw = who.getMainHandStack();
        int cellN = BoryaSack.own2(made);
        if (made.isEmpty() || inPaw.isEmpty() || cellN < 0 || BoryaSack.own2(inPaw) != cellN || BoryaSack.weightTool(made) <= BoryaSack.weightTool(inPaw)) {
            return;
        }
        Inventory sack = who.bag();
        for (int i = 0; i < sack.size(); ++i) {
            ItemStack s = sack.getStack(i);
            if (!ItemStack.areEqual((ItemStack)s, (ItemStack)made)) continue;
            sack.setStack(i, inPaw);
            who.setStackInHand(Hand.MAIN_HAND, s);
            who.setEquipmentDropChance(EquipmentSlot.MAINHAND, 2.0f);
            McFriend.LOGGER.info("Боря: добыча — {} в лапу вместо {}", s.getName().getString(), inPaw.getName().getString());
            return;
        }
    }

    private void show2(BoryaEntity who, ItemStack thing2) {
        if (!this.show3) {
            this.wasLeft = who.getOffHandStack().copy();
        }
        who.equipStack(EquipmentSlot.OFFHAND, Stacks.copyWithCount(thing2, 1));
        who.setEquipmentDropChance(EquipmentSlot.OFFHAND, 0.0f);
        who.show2(true);
        this.show3 = true;
    }

    void byTakeShow(BoryaEntity who) {
        if (!this.show3) {
            return;
        }
        this.show3 = false;
        who.show2(false);
        who.equipStack(EquipmentSlot.OFFHAND, this.wasLeft);
        who.setEquipmentDropChance(EquipmentSlot.OFFHAND, 0.085f);
        this.wasLeft = ItemStack.EMPTY;
    }

    private void phraseAway(BoryaEntity who) {
        if (this.phrase != null && who.bubble().my(this.phrase) && who.bubble().whose() != this.phrase) {
            who.bubble().breakOff(this.phrase);
        }
        this.phrase = null;
    }

    private void releaseGaze(BoryaEntity who) {
        Gaze.release2(who, this.hand);
        Gaze.release2(who, Vec3d.ofCenter((Vec3i)this.craftingTable));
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

    private boolean alongWillReach(BoryaEntity who, ServerWorld world3) {
        boolean go2;
        double dz;
        double dx = who.getX() - ((double)this.craftingTable.getX() + 0.5);
        if (Math.hypot(dx, dz = who.getZ() - ((double)this.craftingTable.getZ() + 0.5)) <= 2.0 && Math.abs(who.getY() - (double)this.craftingTable.getY()) < 2.5) {
            return true;
        }
        long now2 = world3.getTime();
        boolean bl = go2 = this.trip >= 0 && who.trip() == this.trip;
        if (!go2 && now2 >= this.goNotEarly) {
            BlockPos whereTo = WoodenThings.whereGettingUp(world3, who, this.craftingTable);
            if (whereTo != null && who.WalkTo(whereTo)) {
                this.trip = who.trip();
                this.sentOff = whereTo;
            } else {
                ++this.notLeftPlace;
            }
            this.goNotEarly = now2 + 20L;
        }
        return false;
    }

    static enum Step {
        GO,
        ALONG_RETURN,
        KNOCK,
        SHOW,
        READY,
        NOT_LEFT_PLACE;

    }
}

