package net.donila.friend.task;

import java.util.Map;
import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.home.BoryaBed;
import net.donila.friend.home.HomeMemory;
import net.donila.friend.home.Placed;
import net.donila.friend.home.Structures;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Container;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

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

    static boolean weather(ServerLevel world3) {
        return world3.isDay() && !Sleep.nights(world3) && !world3.isRaining() && !world3.isThundering();
    }

    static boolean angryNearby(ServerLevel world3, Vec3 where) {
        return !world3.getEntitiesOfClass(Mob.class, new AABB(where, where).inflate(24.0), m -> Enemies.angry(m) && m.distanceToSqr(where) <= 576.0).isEmpty();
    }

    static VillagerHome.Chest found(BoryaEntity who, ServerLevel world3, boolean button, Map<Long, Long> cannotReach2, long now2) {
        if (weather(world3) && !angryNearby(world3, who.position())) {
            cannotReach2.values().removeIf(to -> to < now2);
            int far = button ? 32 : 64;
            HomeMemory.Home home = who.home().home();
            BlockPos ya = who.blockPosition();
            Placed setDown = Placed.of(world3);
            VillagerHome.Chest best2 = null;
            double nearest = (double)far * far;

            for (int cx = ya.getX() - far >> 4; cx <= ya.getX() + far >> 4; cx++) {
                for (int cz = ya.getZ() - far >> 4; cz <= ya.getZ() + far >> 4; cz++) {
                    LevelChunk piece3 = world3.getChunkSource().getChunkNow(cx, cz);
                    if (piece3 != null) {
                        for (BlockEntity boxNInWorld : piece3.getBlockEntities().values()) {
                            if (boxNInWorld instanceof ChestBlockEntity) {
                                BlockPos p = boxNInWorld.getBlockPos();
                                double d = who.distanceToSqr(Vec3.atCenterOf(p));
                                if (Math.abs(p.getY() - ya.getY()) <= 4
                                    && !(d > nearest)
                                    && !cannotReach2.containsKey(p.asLong())
                                    && !net.donila.friend.box.Box.trapped(world3, p)
                                    && (home == null || !BoryaBed.inHome(home, p))
                                    && who.mine().mayThereTo(who, p)
                                    && Structures.existsParts(world3, p)) {
                                    Structures.Building whose = Structures.which(world3, p);
                                    if (whose != null && "деревня".equals(whose.group()) && !angryNearby(world3, Vec3.atCenterOf(p))) {
                                        if (boxNInWorld instanceof RandomizableContainerBlockEntity mines2) {
                                            mines2.unpackLootTable(null);
                                        }

                                        Container boxN = net.donila.friend.box.Box.at(world3, p);
                                        if (boxN != null && net.donila.friend.box.Box.has(boxN, Eat::maySelf)) {
                                            best2 = new VillagerHome.Chest(p.immutable(), setDown.exists(p));
                                            nearest = d;
                                        }
                                    }
                                }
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

    static void towardYouDat(BoryaEntity who) {
        Player you = who.level()
            .getNearestPlayer(who.getX(), who.getY(), who.getZ(), -1.0, who2 -> EntitySelector.NO_SPECTATORS.test(who2) && who2.isAlive());
        if (you != null && who.distanceTo(you) > 32.0 && Teleport.alongNearest(who, you)) {
            McFriend.LOGGER.info("Боря: в деревне злой, а ты далеко — к тебе, незаметно");
        }
    }

    record Chest(BlockPos where, boolean your) {
    }
}
