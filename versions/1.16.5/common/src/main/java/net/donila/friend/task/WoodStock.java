/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.task;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.talk.Lines;
import net.donila.friend.task.Follow;
import net.donila.friend.task.NothingToDo;
import net.donila.friend.task.Sleep;
import net.donila.friend.task.Task;
import net.donila.friend.task.WoodenThings;
import net.donila.friend.task.BlockStock;
import net.donila.friend.task.Pickaxe;
import net.donila.friend.task.DigsStone;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

public final class WoodStock {
    static final int COUNTS = 20;
    static final long NO_TREE = 12000L;
    private final List<WoodenThings.Order> need2 = new ArrayList<WoodenThings.Order>();
    private long stoneNoTo = -1L;
    static final long NO_STONE = 12000L;
    private boolean stoneAsked;
    private int digStone;
    private boolean stoneNearby;
    private BlockPos ladder;
    private Direction ladderWhereTo = Direction.NORTH;
    private int ladderDeeper;
    final List<BlockPos> withoutStone = new ArrayList<BlockPos>();
    private PlayerEntity youStands;
    private Vec3d youWhere;
    private long youStandsWith;
    private Vec3d nearbyEmptyWhere;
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

    public boolean stoneNo(ServerWorld world3) {
        return world3.getTime() < this.stoneNoTo;
    }

    public void stoneNoNearby(ServerWorld world3) {
        this.stoneNoTo = world3.getTime() + 12000L;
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

    PlayerEntity youStands() {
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
        this.ladder = top == null ? null : top.toImmutable();
        this.ladderWhereTo = whereTo;
        this.ladderDeeper = DEEPER;
    }

    public boolean waitShow2(UUID who2) {
        return who2 != null && who2.equals(this.show3) && this.show2 == null;
    }

    public boolean showWait() {
        return this.show3 != null && this.show2 == null || CRAFTING_TABLE.equals(this.question) && SHOW.equals(this.answer);
    }

    void waitShow(UUID who2) {
        this.show3 = who2;
        this.show2 = null;
    }

    public void show(BlockPos where) {
        this.show2 = where.toImmutable();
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
        return CRAFTING_TABLE.equals(this.question);
    }

    public boolean waitYourAnswer() {
        return CRAFTING_TABLE.equals(this.question) && this.answer.isEmpty();
    }

    public void answer2(String what) {
        if (this.waitAnswer()) {
            this.answer = what;
        }
    }

    public boolean asked3(BoryaEntity who, ItemStack s) {
        if (this.need2.isEmpty() || !WoodenThings.mines2()) {
            return false;
        }
        for (WoodenThings.Order z2 : this.need2) {
            if (!WoodenThings.fit(z2.thing2(), s) || z2.tier() != WoodenThings.Tier.TREE && WoodenThings.worse(z2.thing2(), List.of(s), z2.tier())) continue;
            return true;
        }
        if (WoodenThings.stone2(s)) {
            return WoodenThings.stoneByHim(who) < WoodenThings.stoneOnPrep(WoodenThings.stone(this.need2));
        }
        return WoodenThings.tree(s) && !WoodenThings.grip2(WoodenThings.inSack(who), this.need2, false);
    }

    boolean treeNo(ServerWorld world3) {
        return world3.getTime() < this.noTreeTo;
    }

    public void noTree(ServerWorld world3) {
        this.noTreeTo = world3.getTime() + 12000L;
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
        this.streetCraftingTable = where == null ? null : where.toImmutable();
    }

    public void tick(BoryaEntity who) {
        List<WoodenThings.Order> now;
        World world = who.getEntityWorld();
        if (!(world instanceof ServerWorld)) {
            return;
        }
        ServerWorld world3 = (ServerWorld)world;
        List<WoodenThings.Order> list = now = who.age % 20 == 0 ? WoodenThings.needAlways(who) : null;
        if (now != null) {
            this.inWindow = WoodStock.mask(now);
        }
        if (!WoodenThings.mines2()) {
            this.need2.clear();
            this.question = "";
            this.answer = "";
            return;
        }
        BoryaEntity.PickedUp p = who.pickedUp();
        if (p != null && p != this.saw) {
            this.saw = p;
            this.gift2(who, p);
            if (p.offFrom() != null && (WoodenThings.tree(p.what()) || WoodenThings.stone2(p.what()) || WoodenThings.Thing.from(p.what()) != null)) {
                ++this.changes;
            }
        }
        if (now == null) {
            return;
        }
        if (!now.equals(this.need2)) {
            McFriend.LOGGER.info("Боря: добыча — нужно {} (было {})", now, this.need2);
            this.need2.clear();
            this.need2.addAll(now);
            ++this.changes;
        }
        if (!this.treeNo(world3)) {
            this.askedTree2 = false;
        }
        if (WoodenThings.stone(this.need2).isEmpty() || WoodenThings.stoneByHim(who) >= WoodenThings.stoneOnPrep(WoodenThings.stone(this.need2))) {
            this.stoneAsked = false;
            this.digStone = 0;
        }
        this.youStands(world3, who);
        this.stoneNearby = this.countsStoneNearby(world3, who);
        this.doesNearby = !this.stoneNearby && this.countsDoesNearby(world3, who);
    }

    boolean doesNearby() {
        return this.doesNearby;
    }

    private boolean countsDoesNearby(ServerWorld world3, BoryaEntity who) {
        boolean craftingTable;
        Follow behind;
        if (who.home().home() != null || this.need2.isEmpty() || this.youStands == null || world3.getTime() - this.youStandsWith < 60L || who.ordered() || who.isSleeping() || who.isTouchingWater() || who.inFaint() || who.angry() || (double)who.distanceTo((Entity)this.youStands) > 16.0) {
            return false;
        }
        Task task = who.tasks().current();
        if (!(task instanceof Follow) || !(behind = (Follow)task).standsNearby(who)) {
            return false;
        }
        List<WoodenThings.Order> does = WoodenThings.madeFrom(who, world3, this.need2, WoodenThings.stoneByHim(who));
        boolean bl = craftingTable = WoodenThings.craftingTableInSack(who) || WoodenThings.craftingTableNearby(world3, who.getBlockPos()) != null;
        return !does.isEmpty() && WoodenThings.grip2(WoodenThings.inSack(who), does, !craftingTable);
    }

    private void youStands(ServerWorld world3, BoryaEntity who) {
        PlayerEntity you = world3.getClosestPlayer((Entity)who, 16.0);
        if (you == null || you.isSpectator()) {
            this.youStands = null;
            this.youWhere = null;
            return;
        }
        if (you != this.youStands || this.youWhere == null || you.getPos().distanceTo(this.youWhere) > 1.0) {
            this.youStands = you;
            this.youWhere = you.getPos();
            this.youStandsWith = world3.getTime();
        }
    }

    private boolean countsStoneNearby(ServerWorld world3, BoryaEntity who) {
        Follow behind;
        if (who.home().home() != null || this.youStands == null || world3.getTime() - this.youStandsWith < 60L || this.youWhere == this.nearbyEmptyWhere || who.stockBlock().release2()) {
            return false;
        }
        if (who.ordered() || who.isSleeping() || who.isTouchingWater() || who.inFaint() || who.angry() || (double)who.distanceTo((Entity)this.youStands) > 16.0 || Pickaxe.tierPickaxe() < 1 || !who.existsPickaxe()) {
            return false;
        }
        if (!BlockStock.day(world3) || Sleep.youLayDown(world3, who) || who.meters().value("энергия") < 5.0 || world3.isRaining() && world3.hasRain(this.youStands.getBlockPos().up())) {
            return false;
        }
        Task task2 = who.tasks().current();
        if (!(task2 == null || task2 instanceof NothingToDo || task2 instanceof DigsStone || task2 instanceof Follow && (behind = (Follow)task2).standsNearby(who))) {
            return false;
        }
        return !WoodenThings.waitStone(this.need2, WoodenThings.stoneByHim(who)).isEmpty();
    }

    private void gift2(BoryaEntity who, BoryaEntity.PickedUp p) {
        if (p.offFrom() == null || this.need2.isEmpty()) {
            return;
        }
        if (WoodenThings.stone2(p.what())) {
            if (WoodStock.stoneNotGrip(who, p, this.need2)) {
                who.answer2(Lines.STONE_THANKS, p.offFrom());
            }
            McFriend.LOGGER.info("Боря: добыча — ты дал камня {} {}, у меня теперь {}", new Object[]{p.what().getCount(), p.what().getItem(), WoodenThings.stoneByHim(who)});
            return;
        }
        if (!WoodenThings.tree(p.what())) {
            return;
        }
        WoodenThings.Tree now2 = WoodenThings.inSack(who);
        int was = Math.max(0, now2.inPlank() - WoodStock.inPlank(p.what()));
        if (was < WoodenThings.plankOnPrep(this.need2, false, now2.stick())) {
            who.answer2(Lines.TOOL_SHORT_THANKS, p.offFrom());
        }
        McFriend.LOGGER.info("Боря: добыча — ты дал {} {}, досок было {}", new Object[]{p.what().getCount(), p.what().getItem(), was});
    }

    static boolean stoneNotGrip(BoryaEntity who, BoryaEntity.PickedUp p, List<WoodenThings.Order> need2) {
        if (!WoodenThings.mines2() || !WoodenThings.stone2(p.what())) {
            return false;
        }
        int was = Math.max(0, WoodenThings.stoneByHim(who) - p.what().getCount());
        return was < WoodenThings.stoneOnPrep(WoodenThings.stone(need2));
    }

    private static int inPlank(ItemStack s) {
        if (WoodenThings.log(s)) {
            return s.getCount() * 4;
        }
        return WoodenThings.plank(s) ? s.getCount() : 0;
    }

    public void saved(NbtCompound t) {
        t.putLong("ДеревоНетДо", this.noTreeTo);
        t.putBoolean("ДеревоПросил", this.askedTree2);
        if (this.streetCraftingTable != null) {
            t.putLong("ДеревоУличныйВерстак", this.streetCraftingTable.asLong());
        }
        t.putLong("КаменьНетДо", this.stoneNoTo);
        t.putBoolean("КаменьПросил", this.stoneAsked);
        if (this.ladder != null) {
            t.putLong("КаменьЛесенка", this.ladder.asLong());
            t.putInt("КаменьЛесенкаКуда", this.ladderWhereTo.getHorizontal());
            t.putInt("КаменьЛесенкаГлубже", this.ladderDeeper);
        }
    }

    public void readIt(NbtCompound t, long now2) {
        this.noTreeTo = t.contains("ДеревоНетДо") ? Math.min(t.getLong("ДеревоНетДо"), now2 + 12000L) : -1L;
        this.askedTree2 = t.getBoolean("ДеревоПросил");
        this.streetCraftingTable = t.contains("ДеревоУличныйВерстак") ? BlockPos.fromLong((long)t.getLong("ДеревоУличныйВерстак")) : null;
        this.stoneNoTo = t.contains("КаменьНетДо") ? Math.min(t.getLong("КаменьНетДо"), now2 + 12000L) : -1L;
        this.stoneAsked = t.getBoolean("КаменьПросил");
        this.ladder = t.contains("КаменьЛесенка") ? BlockPos.fromLong((long)t.getLong("КаменьЛесенка")) : null;
        this.ladderWhereTo = Direction.fromHorizontal((int)t.getInt("КаменьЛесенкаКуда"));
        this.ladderDeeper = t.getInt("КаменьЛесенкаГлубже");
    }
}

