package net.donila.friend.task;

import java.util.Optional;
import java.util.UUID;
import net.donila.friend.entity.BoryaEntity;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.NeutralMob;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public final class Threat {
    private static final double RAM = 2.0;

    private Threat() {
    }

    public static boolean threat(Entity who2) {
        if (who2 instanceof Mob && who2.isAlive() && IntegrationWorld.dangerous((Mob) who2)) return true;
        if (!(who2 instanceof Mob mob && mob.isAlive())) {
            return false;
        } else {
            if (onPrepUs(goals2(mob))) {
                return true;
            }

            if (mob instanceof NeutralMob neutral && neutral.isAngry()) {
                if (neutral.isAngryAtAllPlayers(mob.level())) {
                    return true;
                }

                UUID onPrep = neutral.getPersistentAngerTarget();
                if (onPrep != null && mob.level() instanceof ServerLevel world3 && onPrepUs(world3.getEntity(onPrep))) {
                    return true;
                }
            }

            Optional<Vec3> whereTo = memory(mob.getBrain(), MemoryModuleType.RAM_TARGET);
            return whereTo.isPresent() && !mob.level().getEntities(mob, new AABB(whereTo.get(), whereTo.get()).inflate(2.0), Threat::onPrepUs).isEmpty();
        }
    }

    public static boolean occupied(Mob who2) {
        return goals2(who2) != null || memory(who2.getBrain(), MemoryModuleType.RAM_TARGET).isPresent();
    }

    public static LivingEntity onPrepWhomGen(Mob who2) {
        return goals2(who2);
    }

    private static LivingEntity goals2(Mob who2) {
        LivingEntity goals2 = who2.getTarget();
        return goals2 != null && goals2.isAlive() ? goals2 : memory(who2.getBrain(), MemoryModuleType.ATTACK_TARGET).filter(LivingEntity::isAlive).orElse(null);
    }

    private static <U> Optional<U> memory(Brain<?> brain, MemoryModuleType<U> which) {
        return brain.hasMemoryValue(which) ? brain.getMemory(which) : Optional.empty();
    }

    private static boolean onPrepUs(Entity who2) {
        return who2 instanceof Player || who2 instanceof BoryaEntity;
    }
}
