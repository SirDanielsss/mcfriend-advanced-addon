package net.donila.friend.task;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.talk.Lines;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

public final class WoodStock {
    static final int COUNTS = 20;
    static final long NO_TREE = 12000L;
    private final List<WoodenThings.Order> need2 = new ArrayList<>();
    private long stoneNoTo = -1L;
    static final long NO_STONE = 12000L;
    private boolean stoneAsked;
    private int digStone;
    private boolean stoneNearby;
    private BlockPos ladder;
    private Direction ladderWhereTo = Direction.NORTH;
    private int ladderDeeper;
    final List<BlockPos> withoutStone = new ArrayList<>();
    private Player youStands;
    private Vec3 youWhere;
    private long youStandsWith;
    private Vec3 nearbyEmptyWhere;
    private BoryaEntity.PickedUp saw;
    private long noTreeTo = -1L;
    private boolean askedTree2;
    private BlockPos streetCraftingTable;
    String question = "";
    String answer = "";
    public static final String CRAFTING_TABLE = "верстак";
    public static final String SHOW = "покажу";
    public static final String WHERE_WANTED = "где хочешь";
    private UUID show3;
    private BlockPos show2;
    private int inWindow;
    private int changes;
    private boolean doesNearby;
    private static final double YOU_NEARBY = 16.0;

    public boolean stoneNo(ServerLevel world3) {
        return world3.getGameTime() < this.stoneNoTo;
    }

    public void stoneNoNearby(ServerLevel world3) {
        this.stoneNoTo = world3.getGameTime() + 12000L;
        McFriend.LOGGER.info("Боря: добыча — камня до 64 блоков от дома нет, не ищу до {}", this.stoneNoTo);
    }

    boolean stoneAsked() {
        return this.stoneAsked;
    }

    void askedStone() {
        this.stoneAsked = true;
    }

    int digStone() {
        return this.digStone;
    }

    void digStone(int howMany) {
        this.digStone = Math.max(0, howMany);
    }

    boolean stoneNearby() {
        return this.stoneNearby;
    }

    void stoneNearbyEmpty() {
        this.nearbyEmptyWhere = this.youWhere;
        this.stoneNearby = false;
    }

    void stoneNearbyGrip() {
        this.stoneNearby = false;
    }

    Player youStands() {
        return this.youStands;
    }

    BlockPos ladder() {
        return this.ladder;
    }

    Direction ladderWhereTo() {
        return this.ladderWhereTo;
    }

    int ladderDeeper() {
        return this.ladderDeeper;
    }

    void ladder(BlockPos top, Direction whereTo, int DEEPER) {
        this.ladder = top == null ? null : top.immutable();
        this.ladderWhereTo = whereTo;
        this.ladderDeeper = DEEPER;
    }

    public boolean waitShow2(UUID who2) {
        return who2 != null && who2.equals(this.show3) && this.show2 == null;
    }

    public boolean showWait() {
        return this.show3 != null && this.show2 == null || "верстак".equals(this.question) && "покажу".equals(this.answer);
    }

    void waitShow(UUID who2) {
        this.show3 = who2;
        this.show2 = null;
    }

    public void show(BlockPos where) {
        this.show2 = where.immutable();
    }

    BlockPos show2() {
        return this.show2;
    }

    void showEnded() {
        this.show3 = null;
        this.show2 = null;
    }

    public List<WoodenThings.Order> need2() {
        return this.need2;
    }

    public int thingInWindow() {
        return this.inWindow;
    }

    private static int mask(List<WoodenThings.Order> thing) {
        int mask = 0;

        for (WoodenThings.Order in : thing) {
            mask |= in.bit();
        }

        return mask;
    }

    public int changes() {
        return this.changes;
    }

    public boolean waitAnswer() {
        return "верстак".equals(this.question);
    }

    public boolean waitYourAnswer() {
        return "верстак".equals(this.question) && this.answer.isEmpty();
    }

    public void answer2(String what) {
        if (this.waitAnswer()) {
            this.answer = what;
        }
    }

    public boolean asked3(BoryaEntity who, ItemStack s) {
        if (!this.need2.isEmpty() && WoodenThings.mines2()) {
            for (WoodenThings.Order z2 : this.need2) {
                if (WoodenThings.fit(z2.thing2(), s)
                    && (z2.tier() == WoodenThings.Tier.TREE || !WoodenThings.worse(z2.thing2(), List.of(s), z2.tier()))) {
                    return true;
                }
            }

            return WoodenThings.stone2(s)
                ? WoodenThings.stoneByHim(who) < WoodenThings.stoneOnPrep(WoodenThings.stone(this.need2))
                : WoodenThings.tree(s) && !WoodenThings.grip2(WoodenThings.inSack(who), this.need2, false);
        } else {
            return false;
        }
    }

    boolean treeNo(ServerLevel world3) {
        return world3.getGameTime() < this.noTreeTo;
    }

    public void noTree(ServerLevel world3) {
        this.noTreeTo = world3.getGameTime() + 12000L;
        McFriend.LOGGER.info("Боря: добыча — деревьев нет, в поход не раньше {}", this.noTreeTo);
    }

    boolean askedTree2() {
        return this.askedTree2;
    }

    void askedTree() {
        this.askedTree2 = true;
    }

    BlockPos streetCraftingTable() {
        return this.streetCraftingTable;
    }

    void streetCraftingTable(BlockPos where) {
        this.streetCraftingTable = where == null ? null : where.immutable();
    }

    public void tick(BoryaEntity who) {
        if (who.level() instanceof ServerLevel world3) {
            List<WoodenThings.Order> now = who.tickCount % 20 == 0 ? WoodenThings.needAlways(who) : null;
            if (now != null) {
                this.inWindow = mask(now);
            }

            if (!WoodenThings.mines2()) {
                this.need2.clear();
                this.question = "";
                this.answer = "";
            } else {
                BoryaEntity.PickedUp p = who.pickedUp();
                if (p != null && p != this.saw) {
                    this.saw = p;
                    this.gift2(who, p);
                    if (p.offFrom() != null && (WoodenThings.tree(p.what()) || WoodenThings.stone2(p.what()) || WoodenThings.Thing.from(p.what()) != null)) {
                        this.changes++;
                    }
                }

                if (now != null) {
                    if (!now.equals(this.need2)) {
                        McFriend.LOGGER.info("Боря: добыча — нужно {} (было {})", now, this.need2);
                        this.need2.clear();
                        this.need2.addAll(now);
                        this.changes++;
                    }

                    if (!this.treeNo(world3)) {
                        this.askedTree2 = false;
                    }

                    if (WoodenThings.stone(this.need2).isEmpty()
                        || WoodenThings.stoneByHim(who) >= WoodenThings.stoneOnPrep(WoodenThings.stone(this.need2))) {
                        this.stoneAsked = false;
                        this.digStone = 0;
                    }

                    this.youStands(world3, who);
                    this.stoneNearby = this.countsStoneNearby(world3, who);
                    this.doesNearby = !this.stoneNearby && this.countsDoesNearby(world3, who);
                }
            }
        }
    }

    boolean doesNearby() {
        return this.doesNearby;
    }

    private boolean countsDoesNearby(ServerLevel world3, BoryaEntity who) {
        if (who.home().home() == null
            && !this.need2.isEmpty()
            && this.youStands != null
            && world3.getGameTime() - this.youStandsWith >= 60L
            && !who.ordered()
            && !who.isSleeping()
            && !who.isInWater()
            && !who.inFaint()
            && !who.angry()
            && !(who.distanceTo(this.youStands) > 16.0)) {
            if (who.tasks().current() instanceof Follow behind && behind.standsNearby(who)) {
                List<WoodenThings.Order> does = WoodenThings.madeFrom(who, world3, this.need2, WoodenThings.stoneByHim(who));
                boolean craftingTable = WoodenThings.craftingTableInSack(who) || WoodenThings.craftingTableNearby(world3, who.blockPosition()) != null;
                return !does.isEmpty() && WoodenThings.grip2(WoodenThings.inSack(who), does, !craftingTable);
            } else {
                return false;
            }
        } else {
            return false;
        }
    }

    private void youStands(ServerLevel world3, BoryaEntity who) {
        Player you = world3.getNearestPlayer(who, 16.0);
        if (you != null && !you.isSpectator()) {
            if (you != this.youStands || this.youWhere == null || you.position().distanceTo(this.youWhere) > 1.0) {
                this.youStands = you;
                this.youWhere = you.position();
                this.youStandsWith = world3.getGameTime();
            }
        } else {
            this.youStands = null;
            this.youWhere = null;
        }
    }

    private boolean countsStoneNearby(ServerLevel world3, BoryaEntity who) {
        if (who.home().home() != null
            || this.youStands == null
            || world3.getGameTime() - this.youStandsWith < 60L
            || this.youWhere == this.nearbyEmptyWhere
            || who.stockBlock().release2()) {
            return false;
        } else if (who.ordered()
            || who.isSleeping()
            || who.isInWater()
            || who.inFaint()
            || who.angry()
            || who.distanceTo(this.youStands) > 16.0
            || Pickaxe.tierPickaxe() < 1
            || !who.existsPickaxe()) {
            return false;
        } else if (BlockStock.day(world3)
            && !Sleep.youLayDown(world3, who)
            && !(who.meters().value("энергия") < 5.0)
            && (!world3.isRaining() || !world3.isRainingAt(this.youStands.blockPosition().above()))) {
            Task task2 = who.tasks().current();
            return task2 == null || task2 instanceof NothingToDo || task2 instanceof DigsStone || task2 instanceof Follow behind && behind.standsNearby(who)
                ? !WoodenThings.waitStone(this.need2, WoodenThings.stoneByHim(who)).isEmpty()
                : false;
        } else {
            return false;
        }
    }

    private void gift2(BoryaEntity who, BoryaEntity.PickedUp p) {
        if (p.offFrom() != null && !this.need2.isEmpty()) {
            if (WoodenThings.stone2(p.what())) {
                if (stoneNotGrip(who, p, this.need2)) {
                    who.answer2(Lines.STONE_THANKS, p.offFrom());
                }

                McFriend.LOGGER
                    .info(
                        "Боря: добыча — ты дал камня {} {}, у меня теперь {}",
                        new Object[]{p.what().getCount(), p.what().getItem(), WoodenThings.stoneByHim(who)}
                    );
            } else if (WoodenThings.tree(p.what())) {
                WoodenThings.Tree now2 = WoodenThings.inSack(who);
                int was = Math.max(0, now2.inPlank() - inPlank(p.what()));
                if (was < WoodenThings.plankOnPrep(this.need2, false, now2.stick())) {
                    who.answer2(Lines.TOOL_SHORT_THANKS, p.offFrom());
                }

                McFriend.LOGGER.info("Боря: добыча — ты дал {} {}, досок было {}", new Object[]{p.what().getCount(), p.what().getItem(), was});
            }
        }
    }

    static boolean stoneNotGrip(BoryaEntity who, BoryaEntity.PickedUp p, List<WoodenThings.Order> need2) {
        if (WoodenThings.mines2() && WoodenThings.stone2(p.what())) {
            int was = Math.max(0, WoodenThings.stoneByHim(who) - p.what().getCount());
            return was < WoodenThings.stoneOnPrep(WoodenThings.stone(need2));
        } else {
            return false;
        }
    }

    private static int inPlank(ItemStack s) {
        if (WoodenThings.log(s)) {
            return s.getCount() * 4;
        } else {
            return WoodenThings.plank(s) ? s.getCount() : 0;
        }
    }

    public void saved(CompoundTag t) {
        t.putLong("ДеревоНетДо", this.noTreeTo);
        t.putBoolean("ДеревоПросил", this.askedTree2);
        if (this.streetCraftingTable != null) {
            t.putLong("ДеревоУличныйВерстак", this.streetCraftingTable.asLong());
        }

        t.putLong("КаменьНетДо", this.stoneNoTo);
        t.putBoolean("КаменьПросил", this.stoneAsked);
        if (this.ladder != null) {
            t.putLong("КаменьЛесенка", this.ladder.asLong());
            t.putInt("КаменьЛесенкаКуда", this.ladderWhereTo.get2DDataValue());
            t.putInt("КаменьЛесенкаГлубже", this.ladderDeeper);
        }
    }

    public void readIt(CompoundTag t, long now2) {
        this.noTreeTo = t.contains("ДеревоНетДо") ? Math.min(t.getLong("ДеревоНетДо"), now2 + 12000L) : -1L;
        this.askedTree2 = t.getBoolean("ДеревоПросил");
        this.streetCraftingTable = t.contains("ДеревоУличныйВерстак") ? BlockPos.of(t.getLong("ДеревоУличныйВерстак")) : null;
        this.stoneNoTo = t.contains("КаменьНетДо") ? Math.min(t.getLong("КаменьНетДо"), now2 + 12000L) : -1L;
        this.stoneAsked = t.getBoolean("КаменьПросил");
        this.ladder = t.contains("КаменьЛесенка") ? BlockPos.of(t.getLong("КаменьЛесенка")) : null;
        this.ladderWhereTo = Direction.from2DDataValue(t.getInt("КаменьЛесенкаКуда"));
        this.ladderDeeper = t.getInt("КаменьЛесенкаГлубже");
    }
}
