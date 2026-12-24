/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.task;
import net.minecraft.util.math.Box;
import net.donila.friend.platform.Platform;

import java.util.HashSet;
import java.util.Iterator;
import java.util.Set;
import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.entity.ModEntities;
import net.donila.friend.home.HomeMemory;
import net.donila.friend.talk.Lines;
import net.donila.friend.talk.Remark;
import net.donila.friend.task.Teleport;
import net.donila.friend.task.Cramped;
import net.minecraft.entity.Entity;
import net.minecraft.entity.boss.dragon.EnderDragonEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;

public final class OtherWorld {
    static final double CAUGHT_UP = 10.0;
    static final double STEPPED_TO = 5.0;
    static final int HOLD = 1;
    private boolean homeOnFoot;
    private BlockPos whereTo;
    private boolean youReturn;
    private final Set<Long> hold3 = new HashSet<Long>();
    private boolean dragonVictory;
    public static boolean YOU_OUTSIDE_FOR_WALL;

    public boolean homeOnFoot() {
        return this.homeOnFoot;
    }

    public BlockPos whereTo() {
        return this.whereTo;
    }

    public static boolean top(net.minecraft.world.World world3) {
        return World.which2(world3) == World.TOP;
    }

    public static void underKey() {
        Platform.get().events().playerChangedWorld((you, fromWhere, whereTo) -> {
            for (ServerWorld world3 : you.server.getWorlds()) {
                if (!OtherWorld.top((net.minecraft.world.World)world3)) continue;
                for (net.minecraft.entity.Entity boryaE : world3.getEntitiesByType(ModEntities.BORYA, b -> b.isAlive())) {
                BoryaEntity borya = (BoryaEntity) boryaE;
                    borya.otherWorld().youCrossed(borya, World.which2((net.minecraft.world.World)fromWhere), World.which2((net.minecraft.world.World)whereTo));
                }
            }
        });
        Platform.get().events().entityUnload((who2, edge) -> {
            if (!(who2 instanceof EnderDragonEntity) || who2.isAlive() || World.which2((net.minecraft.world.World)edge) != World.EDGE || edge.getPlayers().isEmpty()) {
                return;
            }
            for (ServerWorld world3 : edge.getServer().getWorlds()) {
                if (!OtherWorld.top((net.minecraft.world.World)world3)) continue;
                for (net.minecraft.entity.Entity boryaE : world3.getEntitiesByType(ModEntities.BORYA, b -> b.isAlive())) {
                BoryaEntity borya = (BoryaEntity) boryaE;
                    if (borya.met().met2(Lines.MINE_DRAGON) != 0) continue;
                    borya.otherWorld().dragonVictory = true;
                    McFriend.LOGGER.info("Боря: дракон в Крае убит, пока ты там — при встрече порадуюсь");
                }
            }
        });
    }

    public void youCrossed(BoryaEntity who, World fromWhere, World whereTo) {
        boolean sawOff;
        if (whereTo == World.TOP) {
            if (this.homeOnFoot && fromWhere != World.TOP) {
                this.youReturn = true;
                McFriend.LOGGER.info("Боря: ты вернулся из {}, я иду домой — догонишь, пойду с тобой", (fromWhere == World.HELL ? "ада" : "Края"));
            }
            return;
        }
        if (fromWhere != World.TOP) {
            return;
        }
        boolean button = who.switched("ходить за мной");
        boolean inPlaceInMine = who.mine().locked();
        boolean bl = sawOff = who.conduct() != BoryaEntity.SeeOff.NO && Cramped.underGround(who.getEntityWorld(), who.getBlockPos());
        if (button) {
            who.flip("ходить за мной", false);
        }
        BlockPos home2 = this.home2(who);
        if (whereTo == World.EDGE) {
            this.homeOnFoot = false;
            this.youReturn = false;
            boolean TRANSFER = Teleport.inWorld(who, home2, "ты ушёл в Край — сразу " + (who.home().home() != null ? "домой" : "к точке появления мира"));
            McFriend.LOGGER.info("Боря: ты в Крае — кнопка {}, {}", (button ? "погасла" : "не была"), (TRANSFER ? "перенёсся" : "перенестись не вышло"));
            this.holdAtOnceNow(who);
            return;
        }
        if (button || inPlaceInMine || sawOff) {
            this.homeOnFoot = true;
            this.whereTo = home2;
            this.youReturn = false;
            who.conduct(BoryaEntity.SeeOff.NO);
            who.stop();
            McFriend.LOGGER.info("Боря: ты ушёл в ад ({}) — иду {} пешком, {}", new Object[]{button ? "с кнопкой" : (inPlaceInMine ? "шахта вместе" : "проводы"), who.home().home() != null ? "домой" : "к точке появления", home2.toShortString()});
        } else {
            McFriend.LOGGER.info("Боря: ты ушёл в ад — живу, как жил");
        }
        this.holdAtOnceNow(who);
    }

    private void holdAtOnceNow(BoryaEntity who) {
        net.minecraft.world.World world = who.getEntityWorld();
        if (world instanceof ServerWorld) {
            ServerWorld world3 = (ServerWorld)world;
            this.hold(world3, who);
        }
    }

    private BlockPos home2(BoryaEntity who) {
        HomeMemory.Home home = who.home().home();
        if (home != null) {
            return new BlockPos((double)home.x(), (double)home.lower(), (double)home.z());
        }
        return ((net.minecraft.server.world.ServerWorld)who.getEntityWorld()).getSpawnPos();
    }

    public void tick(BoryaEntity who) {
        net.minecraft.world.World world = who.getEntityWorld();
        if (!(world instanceof ServerWorld)) {
            return;
        }
        ServerWorld world3 = (ServerWorld)world;
        if (who.age % 10 == 0 && this.homeOnFoot) {
            this.roadHome(world3, who);
        }
        if (who.age % 20 == 0) {
            this.hold(world3, who);
            this.gladVictory(world3, who);
        }
    }

    private void gladVictory(ServerWorld world3, BoryaEntity who) {
        if (!this.dragonVictory) {
            return;
        }
        if (who.met().met2(Lines.MINE_DRAGON) > 0) {
            this.dragonVictory = false;
            return;
        }
        if (who.isSleeping() || who.inFaint()) {
            return;
        }
        PlayerEntity you = world3.getClosestPlayer((Entity)who, 10.0);
        if (you == null || you.isSpectator() || !you.isAlive() || !who.canSee((Entity)you)) {
            return;
        }
        if (Remark.say2(who, Lines.MINE_DRAGON, null)) {
            who.met().met(Lines.MINE_DRAGON);
            this.dragonVictory = false;
            McFriend.LOGGER.info("Боря: ты вернулся из Края с победой — радуюсь");
        }
    }

    private void roadHome(ServerWorld world3, BoryaEntity who) {
        double dz;
        if (this.whereTo == null) {
            this.homeOnFoot = false;
            return;
        }
        double dx = (double)this.whereTo.getX() + 0.5 - who.getX();
        if (Math.sqrt(dx * dx + (dz = (double)this.whereTo.getZ() + 0.5 - who.getZ()) * dz) <= 5.0) {
            this.homeOnFoot = false;
            this.youReturn = false;
            who.stop();
            McFriend.LOGGER.info("Боря: дошёл {} пешком", (who.home().home() != null ? "домой" : "до точки появления"));
            return;
        }
        if (!this.youReturn) {
            return;
        }
        PlayerEntity you = world3.getClosestPlayer((Entity)who, 10.0);
        if (you == null || you.isSpectator() || !you.isAlive() || !who.canSee((Entity)you)) {
            return;
        }
        this.homeOnFoot = false;
        this.youReturn = false;
        who.stop();
        who.flip("ходить за мной", true);
        who.behindMeFromHere(you.getBlockPos(), world3.getTime());
        boolean willSay = Remark.say2(who, Lines.MINE_RETURN, null);
        McFriend.LOGGER.info("Боря: ты догнал меня по дороге домой — снова «иди за мной»{}", (willSay ? ", рад" : ""));
    }

    private void hold(ServerWorld world3, BoryaEntity who) {
        boolean must = this.homeOnFoot;
        for (ServerPlayerEntity player : world3.getServer().getPlayerManager().getPlayerList()) {
            if (OtherWorld.top(player.getEntityWorld())) continue;
            must = true;
        }
        if (YOU_OUTSIDE_FOR_WALL) {
            must = true;
        }
        HashSet<Long> piece2 = new HashSet<Long>();
        if (must && OtherWorld.top((net.minecraft.world.World)world3)) {
            ChunkPos ts = new ChunkPos(who.getBlockPos());
            for (int dx = -1; dx <= 1; ++dx) {
                for (int dz = -1; dz <= 1; ++dz) {
                    piece2.add(ChunkPos.toLong((int)(ts.x + dx), (int)(ts.z + dz)));
                }
            }
        }
        Iterator<Long> iterator = piece2.iterator();
        while (iterator.hasNext()) {
            long toward = (Long)iterator.next();
            if (this.hold3.contains(toward) || world3.getForcedChunks().contains(toward)) continue;
            world3.setChunkForced(ChunkPos.getPackedX((long)toward), ChunkPos.getPackedZ((long)toward), true);
            this.hold3.add(toward);
        }
        iterator = Set.copyOf(this.hold3).iterator();
        while (iterator.hasNext()) {
            long toward = (Long)iterator.next();
            if (piece2.contains(toward)) continue;
            world3.setChunkForced(ChunkPos.getPackedX((long)toward), ChunkPos.getPackedZ((long)toward), false);
            this.hold3.remove(toward);
        }
    }

    public void release2(BoryaEntity who) {
        net.minecraft.world.World world = who.getEntityWorld();
        if (!(world instanceof ServerWorld)) {
            return;
        }
        ServerWorld world3 = (ServerWorld)world;
        Iterator<Long> iterator = this.hold3.iterator();
        while (iterator.hasNext()) {
            long toward = iterator.next();
            world3.setChunkForced(ChunkPos.getPackedX((long)toward), ChunkPos.getPackedZ((long)toward), false);
        }
        this.hold3.clear();
    }

    public int hold2() {
        return this.hold3.size();
    }

    public void save(NbtCompound tag) {
        NbtCompound my2 = new NbtCompound();
        my2.putBoolean("домойПешком", this.homeOnFoot);
        my2.putBoolean("тыВернулся", this.youReturn);
        my2.putBoolean("драконПобеждён", this.dragonVictory);
        if (this.whereTo != null) {
            my2.putLong("куда", this.whereTo.asLong());
        }
        my2.putLongArray("держу", this.hold3.stream().mapToLong(Long::longValue).toArray());
        tag.put("mcfriend_другой_мир", (NbtElement)my2);
    }

    public void load(NbtCompound tag) {
        if (!tag.contains("mcfriend_другой_мир")) {
            return;
        }
        NbtCompound my2 = tag.getCompound("mcfriend_другой_мир");
        this.homeOnFoot = my2.getBoolean("домойПешком");
        this.youReturn = my2.getBoolean("тыВернулся");
        this.dragonVictory = my2.getBoolean("драконПобеждён");
        this.whereTo = my2.contains("куда") ? BlockPos.fromLong((long)my2.getLong("куда")) : null;
        this.hold3.clear();
        for (long toward : my2.getLongArray("держу")) {
            this.hold3.add(toward);
        }
    }

    public static enum World {
        TOP,
        HELL,
        EDGE;


        public static World which2(net.minecraft.world.World world3) {
            return world3.getRegistryKey() == net.minecraft.world.World.NETHER ? HELL : (world3.getRegistryKey() == net.minecraft.world.World.END ? EDGE : TOP);
        }
    }
}

