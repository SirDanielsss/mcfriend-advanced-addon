/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.task;

import java.util.Map;
import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.home.BoryaBed;
import net.donila.friend.home.HomeMemory;
import net.donila.friend.home.Placed;
import net.donila.friend.home.Structures;
import net.donila.friend.task.Enemies;
import net.donila.friend.task.Sleep;
import net.donila.friend.task.Teleport;
import net.donila.friend.task.Eat;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.ChestBlockEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.inventory.Inventory;
import net.minecraft.block.entity.LootableContainerBlockEntity;
import net.minecraft.predicate.entity.EntityPredicates;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.Vec3i;
import net.minecraft.world.World;
import net.minecraft.world.chunk.WorldChunk;

final class VillagerHome {
    static final int FAR_WITH_BUTTON = 32;
    static final int FAR = 64;
    static final int HIGHER_LOWER = 4;
    static final double ANGRY = 24.0;
    static final int WILL_REACH = 300;
    static final int ALL_WITH_BUTTON = 600;
    static final long NOT_GO = 6000L;
    static final double TOWARD_YOU_DAT_RUN = 32.0;

    private VillagerHome() {
    }

    static boolean weather(ServerWorld world3) {
        return world3.isDay() && !Sleep.nights(world3) && !world3.isRaining() && !world3.isThundering();
    }

    static boolean angryNearby(ServerWorld world3, Vec3d where) {
        return !world3.getEntitiesByClass(MobEntity.class, new Box(where, where).expand(24.0), m -> Enemies.angry(m) && m.squaredDistanceTo(where) <= 576.0).isEmpty();
    }

    static Chest found(BoryaEntity who, ServerWorld world3, boolean button, Map<Long, Long> cannotReach2, long now2) {
        if (!VillagerHome.weather(world3) || VillagerHome.angryNearby(world3, who.getPos())) {
            return null;
        }
        cannotReach2.values().removeIf(to -> to < now2);
        int far = button ? 32 : 64;
        HomeMemory.Home home = who.home().home();
        BlockPos ya = who.getBlockPos();
        Placed setDown = Placed.of(world3);
        Chest best2 = null;
        double nearest = (double)far * (double)far;
        for (int cx = ya.getX() - far >> 4; cx <= ya.getX() + far >> 4; ++cx) {
            for (int cz = ya.getZ() - far >> 4; cz <= ya.getZ() + far >> 4; ++cz) {
                WorldChunk piece3 = world3.getChunkManager().getWorldChunk(cx, cz);
                if (piece3 == null) continue;
                for (BlockEntity boxNInWorld : piece3.getBlockEntities().values()) {
                    Inventory boxN;
                    Structures.Building whose;
                    if (!(boxNInWorld instanceof ChestBlockEntity)) continue;
                    BlockPos p = boxNInWorld.getPos();
                    double d = who.squaredDistanceTo(Vec3d.ofCenter((Vec3i)p));
                    if (Math.abs(p.getY() - ya.getY()) > 4 || d > nearest || cannotReach2.containsKey(p.asLong()) || net.donila.friend.box.Box.trapped((World)world3, p) || home != null && BoryaBed.inHome(home, p) || !who.mine().mayThereTo(who, p) || !Structures.existsParts(world3, p) || (whose = Structures.which(world3, p)) == null || !"деревня".equals(whose.group()) || VillagerHome.angryNearby(world3, Vec3d.ofCenter((Vec3i)p))) continue;
                    if (boxNInWorld instanceof LootableContainerBlockEntity) {
                        LootableContainerBlockEntity mines2 = (LootableContainerBlockEntity)boxNInWorld;
                        mines2.checkLootInteraction(null);
                    }
                    if ((boxN = net.donila.friend.box.Box.at((World)world3, p)) == null || !net.donila.friend.box.Box.has(boxN, Eat::maySelf)) continue;
                    best2 = new Chest(p.toImmutable(), setDown.exists(p));
                    nearest = d;
                }
            }
        }
        return best2;
    }

    static void towardYouDat(BoryaEntity who) {
        PlayerEntity you = who.getEntityWorld().getClosestPlayer(who.getX(), who.getY(), who.getZ(), -1.0, who2 -> EntityPredicates.EXCEPT_SPECTATOR.test(who2) && who2.isAlive());
        if (you != null && (double)who.distanceTo((Entity)you) > 32.0 && Teleport.alongNearest(who, you)) {
            McFriend.LOGGER.info("Боря: в деревне злой, а ты далеко — к тебе, незаметно");
        }
    }

    record Chest(BlockPos where, boolean your) {
    }
}

