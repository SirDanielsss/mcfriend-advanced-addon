package net.donila.friend.task;

import net.minecraft.world.phys.AABB;
import net.donila.friend.module.FriendModules;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.module.SecurityCraftProtection;
import net.minecraft.core.BlockPos;
import net.donila.friend.module.WildlifeModule;
import net.donila.friend.module.ZombieAwarenessModule;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.phys.Vec3;

public final class IntegrationWorld {
    private IntegrationWorld() {}

    public static boolean legacy() { return false; }
    public static Object level(BoryaEntity who) { return who.level(); }
    public static long time(BoryaEntity who) { return who.level().getGameTime(); }
    public static boolean interval(BoryaEntity who, int ticks) { return who.tickCount % ticks == 0; }
    public static boolean night(BoryaEntity who) { return who.level().isNight(); }
    public static boolean sheltered(BoryaEntity who) {
        if (!who.burrowOpens().isEmpty()) return true;
        return who.tasks().current() instanceof Foe foe && interval(who, 20) && foe.inClosedShelter(who);
    }

    /** Horizontal distance from Borya to an upstream Vec3, or NaN when it is not one. */
    public static double flatDistance(BoryaEntity who, Object point) {
        return point instanceof Vec3 at ? Math.hypot(at.x - who.getX(), at.z - who.getZ()) : Double.NaN;
    }

    public static boolean nearSecurityTrap(BoryaEntity who) {
        var world = who.level();
        var feet = who.blockPosition();
        for (BlockPos cell : BlockPos.betweenClosed(feet.offset(-2, -1, -2), feet.offset(2, 1, 2))) {
            if (world.hasChunkAt(cell) && SecurityCraftProtection.trap(world.getBlockState(cell).getBlock())) return true;
        }
        return false;
    }

    public static boolean noisyWork(BoryaEntity who) {
        Task work = who.tasks().current();
        return work instanceof Mines || work instanceof DigsStone || work instanceof Wood
            || work instanceof Blocks || work instanceof Dismantle;
    }

    private static ResourceLocation species(Mob mob) {
        return BuiltInRegistries.ENTITY_TYPE.getKey(mob.getType());
    }

    private static boolean tamed(Mob mob) {
        return mob instanceof TamableAnimal && ((TamableAnimal) mob).isTame();
    }

    static boolean dangerous(Mob mob) {
        if (mob == null || !WildlifeModule.enabled() || tamed(mob)) return false;
        ResourceLocation id = species(mob);
        return WildlifeModule.dangerous(id.getNamespace(), id.getPath());
    }

    static Mob retreatFrom(BoryaEntity who) {
        if (!WildlifeModule.enabled() && !ZombieAwarenessModule.alarmed(who)) return null;
        Object fireThreat = WildlifeModule.fireThreat(who);
        if (fireThreat instanceof Mob) {
            Mob dragon = (Mob) fireThreat;
            if (dragon.isAlive() && dragon.level() == who.level()) return dragon;
        }
        Mob nearest = nearbyDragon(who);
        double range = nearest == null ? 12.0 : Math.min(12.0, nearest.distanceTo(who));
        for (Mob mob : who.enemy().angry2()) {
            double distance = mob.distanceTo(who);
            if (!mob.isAlive() || mob.isInvisible() || distance >= range) continue;
            boolean flee = distance <= 7.0 && dangerous(mob) || ZombieAwarenessModule.retreat(who, mob);
            if (flee && who.hasLineOfSight(mob)) {
                range = distance;
                nearest = mob;
            }
        }
        return nearest;
    }

    private static Mob nearbyDragon(BoryaEntity who) {
        if (!FriendModules.enabled(WildlifeModule.ICE_AND_FIRE)
                || !FriendModules.option(WildlifeModule.ICE_AND_FIRE + ".avoidance", true)) return null;
        Mob nearest = null;
        double distance = 18.0;
        for (Mob mob : who.level().getEntitiesOfClass(Mob.class, who.getBoundingBox().inflate(18),
                candidate -> candidate.isAlive() && !candidate.isInvisible() && !tamed(candidate))) {
            ResourceLocation id = species(mob);
            if (!WildlifeModule.ICE_AND_FIRE.equals(id.getNamespace()) || !WildlifeModule.dangerous(id.getNamespace(), id.getPath())) continue;
            double nearby = mob.distanceTo(who);
            if (nearby < distance && who.hasLineOfSight(mob)) {
                nearest = mob;
                distance = nearby;
            }
        }
        return nearest;
    }

    public static void dragonFire(Object source, double x, double y, double z) {
        if (!(source instanceof Mob)) return;
        Mob dragon = (Mob) source;
        if (dragon.level().isClientSide) return;
        AABB area = new AABB(x - 6, y - 4, z - 6, x + 6, y + 4, z + 6);
        for (BoryaEntity who : dragon.level().getEntitiesOfClass(BoryaEntity.class, area,
                candidate -> candidate.isAlive() && !candidate.perished())) {
            WildlifeModule.rememberFire(who, dragon);
        }
    }

    public static void observeWildlife(BoryaEntity who, WildlifeModule module) {
        if (who.level().getNearestPlayer(who, 16.0) == null) return;
        for (Mob mob : who.level().getEntitiesOfClass(Mob.class, who.getBoundingBox().inflate(12.0),
                other -> other.isAlive() && !other.isInvisible() && module.id().equals(species(other).getNamespace()))) {
            if (mob.distanceTo(who) <= 12.0 && who.hasLineOfSight(mob)) {
                module.observe(who, species(mob).getPath(), mob.getName().getString(), tamed(mob));
            }
        }
    }

    public static boolean crowd(BoryaEntity who, ZombieAwarenessModule.UpstreamPredicate enhanced)
            throws ReflectiveOperationException {
        int count = 0;
        for (Mob mob : who.enemy().angry2()) {
            if (mob.isAlive() && mob.distanceTo(who) <= 12.0 && enhanced.test(mob) && ++count >= 3) return true;
        }
        return false;
    }

    public static boolean soundNearby(BoryaEntity who, Class<?> scent, ZombieAwarenessModule.UpstreamPredicate sound)
            throws ReflectiveOperationException {
        for (Entity entity : who.level().getEntities(who, who.getBoundingBox().inflate(10.0), scent::isInstance)) {
            if (entity.distanceTo(who) <= 10.0 && sound.test(entity)) return true;
        }
        return false;
    }
}
