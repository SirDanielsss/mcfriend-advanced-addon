package net.donila.friend.task;

import java.util.List;
import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.talk.Lines;
import net.donila.friend.talk.Remark;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

final class NewPickaxe implements Task, Crafts {
    static final int RANK = 12;
    static final double ANGRY_NEARBY = 10.0;
    private long tryBehind = Long.MIN_VALUE;
    private WoodenThings.Order which;
    private BlockPos craftingTable;
    private Workshop workshop;
    private boolean ended;

    @Override
    public String name() {
        return "делает кирку";
    }

    @Override
    public String doing() {
        return (this.which == null ? "" : this.which.displayName()) + (this.craftingTable == null ? "" : ", верстак " + this.craftingTable.toShortString());
    }

    @Override
    public int rank() {
        return 12;
    }

    @Override
    public ItemStack master() {
        return this.workshop != null ? this.workshop.master() : (this.which == null ? ItemStack.EMPTY : new ItemStack(this.which.object()));
    }

    static WoodenThings.Order which(BoryaEntity who) {
        WoodenThings.Tree d3 = WoodenThings.inSack(who);

        for (WoodenThings.Tier with : new WoodenThings.Tier[]{WoodenThings.Tier.STONE, WoodenThings.Tier.TREE}) {
            WoodenThings.Order z2 = new WoodenThings.Order(WoodenThings.Thing.PICKAXE, with);
            if (WoodenThings.can(z2.thing2(), with) && WoodenThings.grip2(d3, List.of(z2), false) && WoodenThings.stoneByHim(who) >= z2.stone2()) {
                return z2;
            }
        }

        return null;
    }

    @Override
    public boolean claims(BoryaEntity who) {
        if (who.level() instanceof ServerLevel
            && WoodenThings.setNeed()
            && !who.existsPickaxe()
            && !who.isSleeping()
            && !who.isInWater()
            && !who.inFaint()
            && !who.ordered()) {
            long whenName = who.pickaxe().brokeIn;
            if (whenName < 0L || whenName == this.tryBehind || who.tasks().current() instanceof Fear || who.enemy().nearby(who, 10.0)) {
                return false;
            }

            if (WoodenThings.craftingTableInSack(who) && (this.which = which(who)) != null) {
                return true;
            }

            this.tryBehind = whenName;
            McFriend.LOGGER
                .info(
                    "Боря: кирка сломалась — новую на месте сделать не из чего (верстак {}, палок {}, досок {}, камня {})",
                    new Object[]{
                        WoodenThings.craftingTableInSack(who),
                        WoodenThings.inSack(who).stick(),
                        WoodenThings.inSack(who).inPlank(),
                        WoodenThings.stoneByHim(who)
                    }
                );
            return false;
        } else {
            return false;
        }
    }

    @Override
    public void begin(BoryaEntity who) {
        this.ended = false;
        this.workshop = null;
        this.craftingTable = null;
        this.tryBehind = who.pickaxe().brokeIn;
        if (who.level() instanceof ServerLevel world3 && this.which != null) {
            who.stop();
            BlockPos where = WoodenThings.whereSetDown(world3, who, who.blockPosition());
            if (where != null && WoodenThings.setDownCraftingTable(who, world3, where)) {
                this.craftingTable = where;
                this.workshop = new Workshop(where, List.of(this.which));
                this.workshop.withoutPhrase = true;
                if (WoodenThings.youNearby(who) != null) {
                    Remark.say2(who, Lines.STONE_PICKAXE_THERE, this);
                }

                McFriend.LOGGER.info("Боря: кирка сломалась — ставлю верстак {} и делаю {} на месте", where.toShortString(), this.which.displayName());
            } else {
                McFriend.LOGGER.info("Боря: кирка сломалась — верстак поставить негде, новую на месте не делаю");
                this.ended = true;
            }
        } else {
            this.ended = true;
        }
    }

    @Override
    public void tick(BoryaEntity who) {
        if (!(who.level() instanceof ServerLevel world3 && !this.ended && this.workshop != null)) {
            this.ended = true;
        } else if (this.workshop.tick(who, world3, this)) {
            McFriend.LOGGER
                .info("Боря: кирка — на месте сделал {}{}", this.workshop.made, this.workshop.whySo.isEmpty() ? "" : ", " + this.workshop.whySo);
            this.workshop = null;
            this.tookAway(who, world3);
            this.ended = true;
        }
    }

    @Override
    public boolean done(BoryaEntity who) {
        return this.ended;
    }

    @Override
    public void end(BoryaEntity who) {
        if (this.workshop != null) {
            this.workshop.throwName2(who);
            this.workshop = null;
        }

        if (who.level() instanceof ServerLevel world3) {
            this.tookAway(who, world3);
        }

        this.which = null;
    }

    private void tookAway(BoryaEntity who, ServerLevel world3) {
        if (this.craftingTable != null && world3.getBlockState(this.craftingTable).is(Blocks.CRAFTING_TABLE)) {
            if (this.craftingTable.distToCenterSqr(who.position()) <= 36.0) {
                Gaze.eye3(who, Vec3.atCenterOf(this.craftingTable));
                WoodenThings.tookAwayCraftingTable(who, world3, this.craftingTable);
            } else {
                who.stockTree().streetCraftingTable(this.craftingTable);
            }

            this.craftingTable = null;
        } else {
            this.craftingTable = null;
        }
    }
}
