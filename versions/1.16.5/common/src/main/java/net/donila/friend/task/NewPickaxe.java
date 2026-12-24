/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.task;

import java.util.List;
import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.talk.Lines;
import net.donila.friend.talk.Remark;
import net.donila.friend.task.Fear;
import net.donila.friend.task.Gaze;
import net.donila.friend.task.Task;
import net.donila.friend.task.WoodenThings;
import net.donila.friend.task.Crafts;
import net.donila.friend.task.Workshop;
import net.minecraft.block.Blocks;
import net.minecraft.item.ItemConvertible;
import net.minecraft.item.ItemStack;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.Vec3i;
import net.minecraft.world.World;

final class NewPickaxe
implements Task,
Crafts {
    static final int RANK = 12;
    static final double ANGRY_NEARBY = 10.0;
    private long tryBehind = Long.MIN_VALUE;
    private WoodenThings.Order which;
    private BlockPos craftingTable;
    private Workshop workshop;
    private boolean ended;

    NewPickaxe() {
    }

    @Override
    public String name() {
        return "делает кирку";
    }

    @Override
    public String doing() {
        return (this.which == null ? "" : this.which.displayName()) + (String)(this.craftingTable == null ? "" : ", верстак " + this.craftingTable.toShortString());
    }

    @Override
    public int rank() {
        return 12;
    }

    @Override
    public ItemStack master() {
        return this.workshop != null ? this.workshop.master() : (this.which == null ? ItemStack.EMPTY : new ItemStack((ItemConvertible)this.which.object()));
    }

    static WoodenThings.Order which(BoryaEntity who) {
        WoodenThings.Tree d3 = WoodenThings.inSack(who);
        for (WoodenThings.Tier with : new WoodenThings.Tier[]{WoodenThings.Tier.STONE, WoodenThings.Tier.TREE}) {
            WoodenThings.Order z2 = new WoodenThings.Order(WoodenThings.Thing.PICKAXE, with);
            if (!WoodenThings.can(z2.thing2(), with) || !WoodenThings.grip2(d3, List.of(z2), false) || WoodenThings.stoneByHim(who) < z2.stone2()) continue;
            return z2;
        }
        return null;
    }

    @Override
    public boolean claims(BoryaEntity who) {
        if (!(who.getEntityWorld() instanceof ServerWorld) || !WoodenThings.setNeed() || who.existsPickaxe() || who.isSleeping() || who.isTouchingWater() || who.inFaint() || who.ordered()) {
            return false;
        }
        long whenName = who.pickaxe().brokeIn;
        if (whenName < 0L || whenName == this.tryBehind || who.tasks().current() instanceof Fear || who.enemy().nearby(who, 10.0)) {
            return false;
        }
        if (!WoodenThings.craftingTableInSack(who) || (this.which = NewPickaxe.which(who)) == null) {
            this.tryBehind = whenName;
            McFriend.LOGGER.info("Боря: кирка сломалась — новую на месте сделать не из чего (верстак {}, палок {}, досок {}, камня {})", new Object[]{WoodenThings.craftingTableInSack(who), WoodenThings.inSack(who).stick(), WoodenThings.inSack(who).inPlank(), WoodenThings.stoneByHim(who)});
            return false;
        }
        return true;
    }

    @Override
    public void begin(BoryaEntity who) {
        ServerWorld world3;
        block6: {
            block5: {
                this.ended = false;
                this.workshop = null;
                this.craftingTable = null;
                this.tryBehind = who.pickaxe().brokeIn;
                World world = who.getEntityWorld();
                if (!(world instanceof ServerWorld)) break block5;
                world3 = (ServerWorld)world;
                if (this.which != null) break block6;
            }
            this.ended = true;
            return;
        }
        who.stop();
        BlockPos where = WoodenThings.whereSetDown(world3, who, who.getBlockPos());
        if (where == null || !WoodenThings.setDownCraftingTable(who, world3, where)) {
            McFriend.LOGGER.info("Боря: кирка сломалась — верстак поставить негде, новую на месте не делаю");
            this.ended = true;
            return;
        }
        this.craftingTable = where;
        this.workshop = new Workshop(where, List.of(this.which));
        this.workshop.withoutPhrase = true;
        if (WoodenThings.youNearby(who) != null) {
            Remark.say2(who, Lines.STONE_PICKAXE_THERE, this);
        }
        McFriend.LOGGER.info("Боря: кирка сломалась — ставлю верстак {} и делаю {} на месте", where.toShortString(), this.which.displayName());
    }

    @Override
    public void tick(BoryaEntity who) {
        ServerWorld world3;
        block5: {
            block4: {
                World world = who.getEntityWorld();
                if (!(world instanceof ServerWorld)) break block4;
                world3 = (ServerWorld)world;
                if (!this.ended && this.workshop != null) break block5;
            }
            this.ended = true;
            return;
        }
        if (!this.workshop.tick(who, world3, this)) {
            return;
        }
        McFriend.LOGGER.info("Боря: кирка — на месте сделал {}{}", this.workshop.made, this.workshop.whySo.isEmpty() ? "" : ", " + this.workshop.whySo);
        this.workshop = null;
        this.tookAway(who, world3);
        this.ended = true;
    }

    @Override
    public boolean done(BoryaEntity who) {
        return this.ended;
    }

    @Override
    public void end(BoryaEntity who) {
        World world;
        if (this.workshop != null) {
            this.workshop.throwName2(who);
            this.workshop = null;
        }
        if ((world = who.getEntityWorld()) instanceof ServerWorld) {
            ServerWorld world3 = (ServerWorld)world;
            this.tookAway(who, world3);
        }
        this.which = null;
    }

    private void tookAway(BoryaEntity who, ServerWorld world3) {
        if (this.craftingTable == null || !world3.getBlockState(this.craftingTable).isOf(Blocks.CRAFTING_TABLE)) {
            this.craftingTable = null;
            return;
        }
        if (this.craftingTable.getSquaredDistance(who.getBlockPos()) <= 36.0) {
            Gaze.eye3(who, Vec3d.ofCenter((Vec3i)this.craftingTable));
            WoodenThings.tookAwayCraftingTable(who, world3, this.craftingTable);
        } else {
            who.stockTree().streetCraftingTable(this.craftingTable);
        }
        this.craftingTable = null;
    }
}

