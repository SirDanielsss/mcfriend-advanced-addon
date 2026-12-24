package net.donila.friend.task;

import net.minecraft.util.math.Box;
import net.donila.friend.module.FriendModules;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.module.SecurityCraftProtection;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.donila.friend.module.WildlifeModule;
import net.donila.friend.module.ZombieAwarenessModule;
import net.minecraft.util.registry.Registry;
import net.minecraft.util.Identifier;
import net.minecraft.entity.Entity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.passive.TameableEntity;

public final class IntegrationWorld {
    private IntegrationWorld() {}

    public static boolean legacy() { return true; }
    public static Object level(BoryaEntity who) { return who.getEntityWorld(); }
    public static long time(BoryaEntity who) { return who.getEntityWorld().getTime(); }
    public static boolean interval(BoryaEntity who, int ticks) { return who.age % ticks == 0; }
    public static boolean night(BoryaEntity who) { return who.getEntityWorld().isNight(); }
    public static boolean sheltered(BoryaEntity who) {
        if (!who.burrowOpens().isEmpty()) return true;
        return who.tasks().current() instanceof Foe && interval(who, 20)
            && ((Foe) who.tasks().current()).inClosedShelter(who);
    }

    /** Weather2 does not exist for 1.16.5, so there is no upstream position to measure. */
    public static double flatDistance(BoryaEntity who, Object point) {
        return Double.NaN;
    }

    public static boolean nearSecurityTrap(BoryaEntity who) {
        World world = who.getEntityWorld();
        BlockPos feet = who.getBlockPos();
        for (BlockPos cell : BlockPos.iterate(feet.add(-2, -1, -2), feet.add(2, 1, 2))) {
            if (world.isChunkLoaded(cell) && SecurityCraftProtection.trap(world.getBlockState(cell).getBlock())) return true;
        }
        return false;
    }

    public static boolean noisyWork(BoryaEntity who) {
        Task work = who.tasks().current();
        return work instanceof Mines || work instanceof DigsStone || work instanceof Wood
            || work instanceof Blocks || work instanceof Dismantle;
    }

    private static Identifier species(MobEntity mob) {
        return Registry.ENTITY_TYPE.getId(mob.getType());
    }

    private static boolean tamed(MobEntity mob) {
        return mob instanceof TameableEntity && ((TameableEntity) mob).isTamed();
    }

    static boolean dangerous(MobEntity mob) {
        if (mob == null || !WildlifeModule.enabled() || tamed(mob)) return false;
        Identifier id = species(mob);
        return WildlifeModule.dangerous(id.getNamespace(), id.getPath());
    }

    static MobEntity retreatFrom(BoryaEntity who) {
        if (!WildlifeModule.enabled() && !ZombieAwarenessModule.alarmed(who)) return null;
        Object fireThreat = WildlifeModule.fireThreat(who);
        if (fireThreat instanceof MobEntity) {
            MobEntity dragon = (MobEntity) fireThreat;
            if (dragon.isAlive() && dragon.getEntityWorld() == who.getEntityWorld()) return dragon;
        }
        MobEntity nearest = nearbyDragon(who);
        double range = nearest == null ? 12.0 : Math.min(12.0, nearest.distanceTo(who));
        for (MobEntity mob : who.enemy().angry2()) {
            double distance = mob.distanceTo(who);
            if (!mob.isAlive() || mob.isInvisible() || distance >= range) continue;
            boolean flee = distance <= 7.0 && dangerous(mob) || ZombieAwarenessModule.retreat(who, mob);
            if (flee && who.canSee(mob)) {
                range = distance;
                nearest = mob;
            }
        }
        return nearest;
    }

    private static MobEntity nearbyDragon(BoryaEntity who) {
        if (!FriendModules.enabled(WildlifeModule.ICE_AND_FIRE)
                || !FriendModules.option(WildlifeModule.ICE_AND_FIRE + ".avoidance", true)) return null;
        MobEntity nearest = null;
        double distance = 18.0;
        for (MobEntity mob : who.getEntityWorld().getEntitiesByClass(MobEntity.class, who.getBoundingBox().expand(18),
                candidate -> candidate.isAlive() && !candidate.isInvisible() && !tamed(candidate))) {
            Identifier id = species(mob);
            if (!WildlifeModule.ICE_AND_FIRE.equals(id.getNamespace()) || !WildlifeModule.dangerous(id.getNamespace(), id.getPath())) continue;
            double nearby = mob.distanceTo(who);
            if (nearby < distance && who.canSee(mob)) {
                nearest = mob;
                distance = nearby;
            }
        }
        return nearest;
    }

    public static void dragonFire(Object source, double x, double y, double z) {
        if (!(source instanceof MobEntity)) return;
        MobEntity dragon = (MobEntity) source;
        if (dragon.getEntityWorld().isClient) return;
        Box area = new Box(x - 6, y - 4, z - 6, x + 6, y + 4, z + 6);
        for (BoryaEntity who : dragon.getEntityWorld().getEntitiesByClass(BoryaEntity.class, area,
                candidate -> candidate.isAlive() && !candidate.perished())) {
            WildlifeModule.rememberFire(who, dragon);
        }
    }

    public static void observeWildlife(BoryaEntity who, WildlifeModule module) {
        if (who.getEntityWorld().getClosestPlayer(who, 16.0) == null) return;
        for (MobEntity mob : who.getEntityWorld().getEntitiesByClass(MobEntity.class, who.getBoundingBox().expand(12.0),
                other -> other.isAlive() && !other.isInvisible() && module.id().equals(species(other).getNamespace()))) {
            if (mob.distanceTo(who) <= 12.0 && who.canSee(mob)) {
                module.observe(who, species(mob).getPath(), mob.getName().getString(), tamed(mob));
            }
        }
    }

    public static boolean crowd(BoryaEntity who, ZombieAwarenessModule.UpstreamPredicate enhanced)
            throws ReflectiveOperationException {
        int count = 0;
        for (MobEntity mob : who.enemy().angry2()) {
            if (mob.isAlive() && mob.distanceTo(who) <= 12.0 && enhanced.test(mob) && ++count >= 3) return true;
        }
        return false;
    }

    public static boolean soundNearby(BoryaEntity who, Class<?> scent, ZombieAwarenessModule.UpstreamPredicate sound)
            throws ReflectiveOperationException {
        for (Entity entity : who.getEntityWorld().getOtherEntities(who, who.getBoundingBox().expand(10.0), scent::isInstance)) {
            if (entity.distanceTo(who) <= 10.0 && sound.test(entity)) return true;
        }
        return false;
    }
}
