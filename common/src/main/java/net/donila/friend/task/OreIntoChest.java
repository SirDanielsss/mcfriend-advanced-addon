package net.donila.friend.task;

import java.util.LinkedHashMap;
import java.util.Map;
import net.donila.friend.McFriend;
import net.donila.friend.box.Box;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.home.BoryaBed;
import net.donila.friend.home.HomeMemory;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.Container;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.BarrelBlock;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.entity.HopperBlockEntity;
import net.minecraft.world.phys.Vec3;

public final class OreIntoChest implements Task {
    static final int RANK = 1;
    static final int LOOK_EVERY = 40;
    static final int NO_CHEST = 200;
    static final double FAR = 64.0;
    static final int WILL_REACH = 1200;
    static final int BY_CHEST = 10;
    static final int CHEST = 4;
    private BlockPos decision;
    private long lookIn = -4611686018427387904L;
    private boolean ended;
    private BlockPos chest;
    private BlockPos opens;
    private int step2;
    private long pauseTo;
    private long with;
    private int trip = -1;
    private int sentOffIn = -1073741824;
    private int chest2;
    private int placed;

    @Override
    public String name() {
        return "кладёт руду в сундук";
    }

    @Override
    public String doing() {
        return this.chest == null ? "" : "сундук " + this.chest.toShortString();
    }

    @Override
    public int rank() {
        return 1;
    }

    @Override
    public boolean claims(BoryaEntity who) {
        if (who.tasks().current() == this) {
            return !this.ended;
        }

        if (Pickaxe.can() && !who.ordered() && !who.isSleeping() && !who.isInWater() && !who.inFaint() && who.level() instanceof ServerLevel world3) {
            Task now2 = who.tasks().current();
            if (now2 != null && !(now2 instanceof NothingToDo) && !(now2 instanceof HomeIdle)) {
                return false;
            }

            long t = world3.getGameTime();
            if (t - this.lookIn < 40L) {
                return this.decision != null;
            }

            this.lookIn = t;
            this.decision = null;
            if (who.home().home() != null && who.stockBlock().byOwnHome(who) && !carry(who).isEmpty()) {
                this.decision = chest(who, world3);
                if (this.decision == null) {
                    this.lookIn = t + 200L;
                }

                return this.decision != null;
            } else {
                return false;
            }
        } else {
            return false;
        }
    }

    static Map<Item, Integer> carry(BoryaEntity who) {
        Map<Item, Integer> exists = new LinkedHashMap<>();
        Container sack = who.bag();

        for (int i = 0; i < sack.getContainerSize(); i++) {
            ItemStack s = sack.getItem(i);
            if (Underground.ore2(s)) {
                exists.merge(s.getItem(), s.getCount(), Integer::sum);
            }
        }

        exists.replaceAll((what, n) -> n - who.underGround().your(what));
        exists.values().removeIf(n -> n <= 0);
        IronThings.leftBehindOneself(who, exists);
        return exists;
    }

    static BlockPos chest(BoryaEntity who, ServerLevel world3) {
        HomeMemory.Home home = who.home().home();
        if (home != null && !(Math.hypot(who.getX() - home.x(), who.getZ() - home.z()) > 88.0)) {
            Map<Item, Integer> ore = carry(who);
            if (ore.isEmpty()) {
                return null;
            }

            int cx = Mth.floor(home.x());
            int cz = Mth.floor(home.z());
            BlockPos best2 = null;
            int bestGenus = Integer.MAX_VALUE;
            double nearest = 4096.0;

            for (BlockPos p : BlockPos.betweenClosed(cx - 24, home.lower() - 1, cz - 24, cx + 24, home.top() + 1, cz + 24)) {
                if (world3.isLoaded(p) && storage(world3, p) && !Box.trapped(world3, p) && BoryaBed.inHome(home, p)) {
                    double d = who.distanceToSqr(Vec3.atCenterOf(p));
                    if (!(d > 4096.0)) {
                        Container boxN = Box.at(world3, p);
                        if (boxN != null && placeExists(boxN, ore)) {
                            int genus = genus(boxN, ore);
                            if (genus < bestGenus || genus == bestGenus && d < nearest) {
                                best2 = p.immutable();
                                bestGenus = genus;
                                nearest = d;
                            }
                        }
                    }
                }
            }

            return best2;
        } else {
            return null;
        }
    }

    // Куда класть руду: сундук или бочка. chest() выбирает, а tick() проверяет выбранное по одному правилу:
    // раньше chest() брал и бочку, а tick() пускал только сундук, и дело кончалось, ничего не положив.
    static boolean storage(ServerLevel world3, BlockPos p) {
        return world3.getBlockState(p).getBlock() instanceof ChestBlock || world3.getBlockState(p).getBlock() instanceof BarrelBlock;
    }

    static int genus(Container boxN, Map<Item, Integer> ore) {
        int genus = 2;

        for (int i = 0; i < boxN.getContainerSize(); i++) {
            ItemStack s = boxN.getItem(i);
            if (!s.isEmpty()) {
                if (ore.containsKey(s.getItem())) {
                    return 0;
                }

                if (Underground.ore2(s)) {
                    genus = 1;
                }
            }
        }

        return genus;
    }

    static boolean placeExists(Container boxN, Map<Item, Integer> ore) {
        for (int i = 0; i < boxN.getContainerSize(); i++) {
            ItemStack s = boxN.getItem(i);
            if (s.isEmpty() || ore.containsKey(s.getItem()) && s.getCount() < s.getMaxStackSize()) {
                return true;
            }
        }

        return false;
    }

    @Override
    public void begin(BoryaEntity who) {
        this.ended = this.decision == null;
        this.chest = this.decision;
        this.decision = null;
        this.step2 = 0;
        this.with = who.level().getGameTime();
        this.trip = -1;
        this.sentOffIn = -1073741824;
        this.chest2 = 1;
        this.placed = 0;
        if (!this.ended) {
            McFriend.LOGGER.info("Боря: дома — несу руду в сундук {}: {}", this.chest.toShortString(), carry(who));
        }
    }

    @Override
    public void tick(BoryaEntity who) {
        if (!this.ended && who.level() instanceof ServerLevel world3) {
            long var9 = world3.getGameTime();
            if (this.chest == null || !storage(world3, this.chest)) {
                this.far2(who, world3);
            } else if (this.step2 == 0) {
                double dx = who.getX() - (this.chest.getX() + 0.5);
                double dz = who.getZ() - (this.chest.getZ() + 0.5);
                if (Math.hypot(dx, dz) <= 1.8 && Math.abs(who.getY() - this.chest.getY()) < 2.5) {
                    this.stop(who);
                    Box.open(world3, this.chest);
                    this.opens = this.chest;
                    Gaze.eye3(who, Vec3.atCenterOf(this.chest));
                    this.step2 = 1;
                    this.pauseTo = var9 + 10L;
                } else if (var9 - this.with > 1200L) {
                    McFriend.LOGGER.info("Боря: дома — до сундука {} с рудой не дошёл", this.chest.toShortString());
                    this.ended = true;
                } else {
                    if (who.tickCount - this.sentOffIn >= 20) {
                        this.sentOffIn = who.tickCount;
                        if (who.sendTo(this.chest)) {
                            this.trip = who.trip();
                        }
                    }
                }
            } else {
                Gaze.eye3(who, Vec3.atCenterOf(this.chest));
                if (var9 >= this.pauseTo) {
                    if (this.step2 == 1) {
                        Container boxN = Box.at(world3, this.chest);
                        int n = boxN == null ? 0 : placed2(who, boxN);
                        this.placed += n;
                        McFriend.LOGGER.info("Боря: дома — положил руду в сундук {}: {} шт.", this.chest.toShortString(), n);
                        who.swing(InteractionHand.MAIN_HAND);
                        this.step2 = 2;
                        this.pauseTo = var9 + 10L;
                    } else {
                        this.closes2(world3);
                        this.far2(who, world3);
                    }
                }
            }
        }
    }

    private void far2(BoryaEntity who, ServerLevel world3) {
        this.closes2(world3);
        if (this.chest2 < 4 && !carry(who).isEmpty()) {
            BlockPos other = chest(who, world3);
            if (other != null && !other.equals(this.chest)) {
                this.chest = other;
                this.chest2++;
                this.step2 = 0;
                this.with = world3.getGameTime();
                this.sentOffIn = -1073741824;
            } else {
                this.ended = true;
            }
        } else {
            this.ended = true;
        }
    }

    static int placed2(BoryaEntity who, Container boxN) {
        Map<Item, Integer> carry = carry(who);
        Container sack = who.bag();
        int placed = 0;

        for (int i = 0; i < sack.getContainerSize(); i++) {
            ItemStack s = sack.getItem(i);
            Integer may = s.isEmpty() ? null : carry.get(s.getItem());
            if (may != null && may > 0) {
                int howMany = Math.min(may, s.getCount());
                ItemStack put = s.copyWithCount(howMany);
                ItemStack NOT = HopperBlockEntity.addItem(sack, boxN, put, Direction.UP);
                int lay = howMany - NOT.getCount();
                if (lay > 0) {
                    s.shrink(lay);
                    sack.setItem(i, s.isEmpty() ? ItemStack.EMPTY : s);
                    carry.put(put.getItem(), may - lay);
                    who.pickaxe().fromGave(put.getItem(), lay);
                    placed += lay;
                }
            }
        }

        boxN.setChanged();
        sack.setChanged();
        return placed;
    }

    private void stop(BoryaEntity who) {
        if (this.trip >= 0 && who.trip() == this.trip) {
            who.stop();
        }

        this.trip = -1;
    }

    private void closes2(ServerLevel world3) {
        if (this.opens != null) {
            Box.close(world3, this.opens);
            this.opens = null;
        }
    }

    @Override
    public boolean done(BoryaEntity who) {
        return this.ended;
    }

    @Override
    public void end(BoryaEntity who) {
        this.stop(who);
        if (who.level() instanceof ServerLevel world3) {
            this.closes2(world3);
        }

        this.chest = null;
        // Ничего не положил (место не приняло, не дошёл, прервали) - смотреть снова не через 40 тиков, а как
        // при «сундука нет», иначе дело берётся заново каждые две секунды, а руда так и лежит в мешке.
        this.lookIn = who.level().getGameTime() + (this.placed == 0 ? 200L : 0L);
    }
}
