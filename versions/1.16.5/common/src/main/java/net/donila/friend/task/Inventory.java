/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.task;
import net.donila.friend.shim.ItemOwner;

import java.util.function.Predicate;
import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.talk.Lines;
import net.donila.friend.wood.Axes;
import net.donila.friend.task.Follow;
import net.donila.friend.task.Task;
import net.donila.friend.task.Excess;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.predicate.entity.EntityPredicates;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.world.World;

public final class Inventory {
    public static final double WITH_BUTTON = 32.0;
    public static final double WITHOUT_BUTTON = 64.0;
    public static final double YOU_NEAREST = 10.0;
    static final long TOSSED_BREAK_TIME = 1200L;
    static final long NOT_STEPPED_TO_BREAK_TIME = 2400L;
    static final int LOOK_EVERY = 40;
    private Request request;
    private boolean warned;
    private final java.util.Map<BlockPos, Long> blockedOverflowChests = new java.util.HashMap<>();
    private long tossedPhraseIn = -4611686018427387904L;
    private long notSteppedToTo = -4611686018427387904L;
    private long lookIn = -4611686018427387904L;
    private ItemEntity nowhereAboutIt;
    private long nowhereTo;
    static final int NOWHERE_BREAK_TIME = 100;

    public Request request() {
        return this.request;
    }

    void tookOffRequest() {
        this.request = null;
    }

    void unloaded() {
        this.warned = false;
    }

    void notSteppedTo(long now2) {
        this.notSteppedToTo = now2 + 2400L;
    }

    void chestUnreachable(BoryaEntity who, BlockPos chest, long now) {
        if (who.hasBagOverflow() && chest != null) {
            this.blockedOverflowChests.put(chest, now + NOT_STEPPED_TO_BREAK_TIME);
        } else {
            this.notSteppedTo(now);
        }
    }

    BlockPos chest(BoryaEntity who, ServerWorld world3, double far) {
        long now = world3.getTime();
        if (who.hasBagOverflow()) {
            this.blockedOverflowChests.values().removeIf(until -> until <= now);
            return Excess.chest(who, world3, far, pos -> !this.blockedOverflowChests.containsKey(pos));
        }
        return now < this.notSteppedToTo ? null : Excess.chest(who, world3, far);
    }

    public static PlayerEntity you(BoryaEntity who) {
        return who.getEntityWorld().getClosestPlayer(who.getX(), who.getY(), who.getZ(), 10.0, who2 -> EntityPredicates.EXCEPT_SPECTATOR.test(who2) && who2.isAlive());
    }

    public void picksUp(BoryaEntity who, Box box, Predicate<ItemEntity> TAKE) {
        SimpleInventory sack;
        ServerWorld world3;
        World world = who.getEntityWorld();
        if (!(world instanceof ServerWorld)) {
            return;
        }
        world3 = (ServerWorld)world;
        net.minecraft.inventory.Inventory bag = who.bag();
        if (!(bag instanceof SimpleInventory)) {
            return;
        }
        sack = (SimpleInventory)bag;
        if (Excess.packed(who)) {
            return;
        }
        long now2 = world3.getTime();
        this.warned2(who, world3, now2);
        if (this.request != null && now2 - this.request.whenName() <= 40L) {
            return;
        }
        for (ItemEntity e2 : world3.getEntitiesByClass(ItemEntity.class, box, e -> e.isAlive() && TAKE.test((ItemEntity)e) && !sack.canInsert(e.getStack()))) {
            boolean gift2;
            if (e2 == this.nowhereAboutIt && now2 < this.nowhereTo || !(gift2 = ItemOwner.of(e2) instanceof PlayerEntity) && !Excess.needDoes(who, e2)) continue;
            this.notFits(who, world3, e2, gift2, now2);
            return;
        }
    }

    private void notFits(BoryaEntity who, ServerWorld world3, ItemEntity e, boolean gift2, long now2) {
        boolean button = who.switched("ходить за мной");
        double far = button ? 32.0 : 64.0;
        BlockPos chest = this.chest(who, world3, far);
        String what = e.getStack().getName().getString();
        if (chest != null && (button || !gift2)) {
            this.request = new Request(e, now2, far, button);
            McFriend.LOGGER.info("Боря: инвентарь забит, {} не влезает — схожу разгрузиться в сундук {}{}", new Object[]{what, chest.toShortString(), button ? " (с «Иди за мной», догоню)" : ""});
            return;
        }
        if (chest != null) {
            this.nowhereAboutIt = e;
            this.nowhereTo = now2 + 100L;
            return;
        }
        ItemStack offered = e.getStack();
        // У Tools есть отдельный возврат подарка при полном мешке.
        if (gift2 && Tools.genus(offered) != null && !(Tools.waitAxe(who) && Axes.fit(offered))) {
            this.nowhereAboutIt = e;
            this.nowhereTo = now2 + NOWHERE_BREAK_TIME;
            return;
        }
        ItemStack threwOut = Excess.tossed(who);
        if (threwOut.isEmpty()) {
            McFriend.LOGGER.info("Боря: инвентарь забит, {} не влезает, выкинуть нечего — лежит", what);
            this.nowhereAboutIt = e;
            this.nowhereTo = now2 + 100L;
            return;
        }
        McFriend.LOGGER.info("Боря: инвентарь забит, до сундука не дойти — выкинул {} ×{}, беру {}", new Object[]{threwOut.getName().getString(), threwOut.getCount(), what});
        who.pull(e);
        PlayerEntity you = Inventory.you(who);
        if (you != null && now2 - this.tossedPhraseIn >= 1200L && !who.angry() && who.answer2(Lines.INV_TOSSED, you)) {
            this.tossedPhraseIn = now2;
        }
    }

    private void warned2(BoryaEntity who, ServerWorld world3, long now2) {
        if (this.warned || !who.switched("ходить за мной") || now2 - this.lookIn < 40L || who.angry()) {
            return;
        }
        Task task2 = who.tasks().current();
        if (task2 != null && !(task2 instanceof Follow)) {
            return;
        }
        this.lookIn = now2;
        PlayerEntity you = Inventory.you(who);
        if (you == null || Excess.place(who) == 0 || this.chest(who, world3, 32.0) != null) {
            return;
        }
        if (who.answer2(Lines.INV_PACKED, you)) {
            this.warned = true;
            McFriend.LOGGER.info("Боря: инвентарь забит, дом далеко — сказал тебе, что неплохо бы домой разгрузиться");
        }
    }

    public NbtCompound save() {
        NbtCompound t = new NbtCompound();
        t.putBoolean("Предупредил", this.warned);
        t.putLong("ВыкинулФраза", this.tossedPhraseIn);
        t.putLong("НеДошёлДо", this.notSteppedToTo);
        return t;
    }

    public void load(NbtCompound t) {
        this.warned = t.getBoolean("Предупредил");
        this.tossedPhraseIn = t.contains("ВыкинулФраза") ? t.getLong("ВыкинулФраза") : -4611686018427387904L;
        this.notSteppedToTo = t.contains("НеДошёлДо") ? t.getLong("НеДошёлДо") : -4611686018427387904L;
    }

    public record Request(ItemEntity thing2, long whenName, double far, boolean button) {
    }
}

