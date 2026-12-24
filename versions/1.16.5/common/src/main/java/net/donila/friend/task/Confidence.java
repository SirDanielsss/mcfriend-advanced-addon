/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.task;

import java.util.HashSet;
import java.util.Set;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.home.HomeMemory;
import net.donila.friend.skills.OpenSkills;
import net.donila.friend.task.Enemies;
import net.donila.friend.task.Fight;
import net.donila.friend.task.Threat;
import net.donila.friend.task.Gear;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.mob.CreeperEntity;
import net.minecraft.entity.mob.DrownedEntity;
import net.minecraft.entity.mob.MagmaCubeEntity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.mob.SlimeEntity;
import net.minecraft.entity.mob.ZombieEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Items;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.world.World;

final class Confidence {
    static final double STOCK = 10.0;
    static final double COUNTS = 16.0;
    static final double ON_PREP_YOU_DAT = 5.0;
    static final double ON_PREP_YOU_DAT_NOT_FROM_TABLE = 2.0;
    static final double NOT_FROM_TABLE = 50.0;
    static final double NEVER = 1000.0;
    private static final float ALL_STOCK_OFF_FROM = 0.75f;
    private static final double NEXT_AT_SPAN = 0.6666666666666666;
    private static final double CREEPER_BY_HOME = 12.0;
    static final double NEUTRAL_OFF_FROM = 5.0;
    static final double CONFIDENCE_OFF_FROM = 10.0;

    static double weight(MobEntity m, boolean netheriteAll) {
        EntityType tr = m.getType();
        if (tr == EntityType.BEE || false || tr == EntityType.WITHER || tr == EntityType.ENDER_DRAGON || tr == EntityType.ELDER_GUARDIAN || tr == EntityType.PHANTOM) {
            return 1000.0;
        }
        if (m instanceof SlimeEntity) {
            SlimeEntity slime = (SlimeEntity)m;
            if (!(m instanceof MagmaCubeEntity)) {
                return slime.getSize() >= 4 ? 8.0 : 2.0;
            }
        }
        if (tr == EntityType.SILVERFISH || tr == EntityType.ENDERMITE || false) {
            return 2.0;
        }
        if (tr == EntityType.SPIDER || tr == EntityType.WOLF) {
            return 4.0;
        }
        if (tr == EntityType.SKELETON || tr == EntityType.STRAY || false || tr == EntityType.PILLAGER) {
            return Gear.skillSkeleton() ? 15.0 : 1000.0;
        }
        if (tr == EntityType.DROWNED && m.getMainHandStack().getItem() == Items.TRIDENT) {
            return netheriteAll ? 15.0 : 1000.0;
        }
        if (tr == EntityType.CREEPER) {
            return Gear.skillCreeper() ? 12.0 : 1000.0;
        }
        if (tr == EntityType.ZOMBIE || tr == EntityType.HUSK || tr == EntityType.ZOMBIE_VILLAGER || tr == EntityType.DROWNED) {
            ZombieEntity zombie;
            return m instanceof ZombieEntity && (zombie = (ZombieEntity)m).isBaby() ? 8.0 : 6.0;
        }
        if (tr == EntityType.CAVE_SPIDER) {
            return 8.0;
        }
        if (tr == EntityType.WITCH || tr == EntityType.POLAR_BEAR || tr == EntityType.GUARDIAN || tr == EntityType.ZOMBIFIED_PIGLIN || tr == EntityType.VEX) {
            return 16.0;
        }
        if (tr == EntityType.VINDICATOR || tr == EntityType.ENDERMAN || tr == EntityType.EVOKER) {
            return 30.0;
        }
        return 50.0;
    }

    static boolean close(MobEntity m) {
        EntityType tr = m.getType();
        return !Enemies.arrow2(m) && tr != EntityType.WITCH && tr != EntityType.CREEPER && tr != EntityType.GUARDIAN && tr != EntityType.EVOKER && (tr != EntityType.DROWNED || !(m.getMainHandStack().getItem() == Items.TRIDENT));
    }

    static double stock(BoryaEntity who) {
        return Confidence.stock(who, false, null);
    }

    static double stock(BoryaEntity who, boolean arrows, MobEntity goals2) {
        float share2 = who.getHealth() / who.getMaxHealth();
        return (10.0 + Gear.bonus(who, arrows, (Entity)goals2)) * (double)(share2 > 0.75f ? 1.0f : share2);
    }

    static boolean arrowOnAccount(BoryaEntity who, MobEntity goals2) {
        if (goals2 != null && Enemies.arrow2(goals2)) {
            return true;
        }
        Enemies enemy = who.enemy();
        for (MobEntity m : enemy.angry2()) {
            if (!m.isAlive() || !((double)m.distanceTo((Entity)who) <= 16.0) || !enemy.know(m) || !Enemies.arrow2(m)) continue;
            return true;
        }
        return false;
    }

    static double sum(BoryaEntity who, MobEntity goals2) {
        double sum = 0.0;
        double most = goals2 == null ? 0.0 : Confidence.howMany(who, goals2);
        Enemies enemy = who.enemy();
        for (MobEntity m : enemy.angry2()) {
            if (!m.isAlive() || m == goals2 || (double)m.distanceTo((Entity)who) > 16.0 || !enemy.know(m)) continue;
            sum += Confidence.howMany(who, m);
            most = Math.max(most, Confidence.howMany(who, m));
        }
        sum = goals2 == null ? sum : sum + Confidence.howMany(who, goals2);
        return Gear.canSpan(who) ? most + (sum - most) * 0.6666666666666666 : sum;
    }

    private static double howMany(BoryaEntity who, MobEntity m) {
        double weight = Confidence.weight(m, Gear.netheriteAll(who));
        return Threat.onPrepWhomGen(m) instanceof PlayerEntity && Confidence.close(m) ? weight / (weight == 50.0 ? 2.0 : 5.0) : weight;
    }

    static boolean canManage(BoryaEntity who, MobEntity goals2) {
        if (IntegrationWorld.dangerous(goals2)) return false;
        return Confidence.sum(who, goals2) <= Confidence.stock(who, Confidence.arrowOnAccount(who, goals2), goals2);
    }

    static Set<String> mark2(BoryaEntity who, MobEntity goals2) {
        ServerWorld world3;
        World world;
        HashSet<String> mark2 = new HashSet<String>(Enemies.aboutIt(goals2));
        Enemies enemy = who.enemy();
        int more = 0;
        boolean various = false;
        for (MobEntity m : enemy.angry2()) {
            if (!m.isAlive() || m == goals2 || !((double)m.distanceTo((Entity)who) <= 16.0) || !enemy.know(m)) continue;
            ++more;
            various |= m.getType() != goals2.getType();
        }
        if (more > 0) {
            mark2.add("много");
        }
        if (various) {
            mark2.add("разные");
        }
        if (goals2 instanceof DrownedEntity) {
            mark2.add(goals2.isTouchingWater() ? "в воде" : "на суше");
        }
        if ((world = who.getEntityWorld()) instanceof ServerWorld && (world3 = (ServerWorld)world).isNearOccupiedPointOfInterest(who.getBlockPos())) {
            mark2.add("в деревне");
        }
        HomeMemory.Home home = who.home().home();
        if (goals2 instanceof CreeperEntity && home != null && Math.hypot(goals2.getX() - home.x(), goals2.getZ() - home.z()) <= 12.0) {
            mark2.add("у дома");
        }
        mark2.add(Confidence.tone(Confidence.strength(who, goals2)));
        if (who.getMainHandStack().isEmpty()) {
            mark2.add("кулаки");
        }
        return mark2;
    }

    static double strength(BoryaEntity who, MobEntity goals2) {
        return Confidence.stock(who, Confidence.arrowOnAccount(who, goals2), goals2) - Confidence.sum(who, goals2);
    }

    static String tone(double strength) {
        return strength >= 10.0 ? "уверенный" : (strength >= 5.0 ? "нейтральный" : "неуверенный");
    }

    static String toneToBrawl(BoryaEntity who, MobEntity goals2) {
        boolean fightHim = (Fight.always || OpenSkills.fight()) && !who.getScoreboardTags().contains("mcfriend.без_драки");
        return fightHim ? Confidence.tone(Confidence.strength(who, goals2)) : "неуверенный";
    }

    private Confidence() {
    }
}

