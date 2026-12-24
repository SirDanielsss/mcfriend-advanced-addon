/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.task;

import java.util.Optional;
import java.util.UUID;
import net.donila.friend.entity.BoryaEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.brain.Brain;
import net.minecraft.entity.ai.brain.MemoryModuleType;
import net.minecraft.entity.mob.Angerable;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

public final class Threat {
    private static final double RAM = 2.0;

    private Threat() {
    }

    public static boolean threat(Entity who2) {
        if (who2 instanceof MobEntity && who2.isAlive() && IntegrationWorld.dangerous((MobEntity) who2)) return true;
        Optional whereTo;
        Angerable neutral;
        MobEntity mob;
        if (!(who2 instanceof MobEntity) || !(mob = (MobEntity)who2).isAlive()) {
            return false;
        }
        if (Threat.onPrepUs((Entity)Threat.goals2(mob))) {
            return true;
        }
        if (mob instanceof Angerable && (neutral = (Angerable)mob).hasAngerTime()) {
            ServerWorld world3;
            World world;
            if (neutral.isUniversallyAngry(mob.getEntityWorld())) {
                return true;
            }
            UUID onPrep = neutral.getAngryAt();
            if (onPrep != null && (world = mob.getEntityWorld()) instanceof ServerWorld && Threat.onPrepUs((world3 = (ServerWorld)world).getEntity(onPrep))) {
                return true;
            }
        }
        // 1.16.5: RAM_TARGET (козлы, 1.17+) нет — память тарана всегда пуста.
        return (whereTo = Optional.<Vec3d>empty()).isPresent() && !mob.getEntityWorld().getOtherEntities((Entity)mob, new Box((Vec3d)whereTo.get(), (Vec3d)whereTo.get()).expand(2.0), Threat::onPrepUs).isEmpty();
    }

    public static boolean occupied(MobEntity who2) {
        return Threat.goals2(who2) != null || Optional.<Vec3d>empty().isPresent();
    }

    public static LivingEntity onPrepWhomGen(MobEntity who2) {
        return Threat.goals2(who2);
    }

    private static LivingEntity goals2(MobEntity who2) {
        LivingEntity goals2 = who2.getTarget();
        if (goals2 != null && goals2.isAlive()) {
            return goals2;
        }
        return Threat.memory(who2.getBrain(), MemoryModuleType.ATTACK_TARGET).filter(LivingEntity::isAlive).orElse(null);
    }

    private static <U> Optional<U> memory(Brain<?> brain, MemoryModuleType<U> which) {
        return brain.hasMemoryModule(which) ? brain.getOptionalMemory(which) : Optional.empty();
    }

    private static boolean onPrepUs(Entity who2) {
        return who2 instanceof PlayerEntity || who2 instanceof BoryaEntity;
    }
}

