package net.donila.friend.task;

import java.util.HashSet;
import java.util.Set;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.home.HomeMemory;
import net.donila.friend.skills.OpenSkills;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.monster.Drowned;
import net.minecraft.world.entity.monster.MagmaCube;
import net.minecraft.world.entity.monster.Slime;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;

final class Confidence {
    static final double STOCK = 10.0;
    static final double COUNTS = 16.0;
    static final double ON_PREP_YOU_DAT = 5.0;
    static final double ON_PREP_YOU_DAT_NOT_FROM_TABLE = 2.0;
    static final double NOT_FROM_TABLE = 50.0;
    static final double NEVER = 1000.0;
    private static final float ALL_STOCK_OFF_FROM = 0.75F;
    private static final double NEXT_AT_SPAN = 0.6666666666666666;
    private static final double CREEPER_BY_HOME = 12.0;
    static final double NEUTRAL_OFF_FROM = 5.0;
    static final double CONFIDENCE_OFF_FROM = 10.0;

    static double weight(Mob m, boolean netheriteAll) {
        EntityType<?> tr = m.getType();
        if (tr != EntityType.BEE
            && tr != EntityType.WARDEN
            && tr != EntityType.WITHER
            && tr != EntityType.ENDER_DRAGON
            && tr != EntityType.ELDER_GUARDIAN
            && tr != EntityType.PHANTOM) {
            if (m instanceof Slime slime && !(m instanceof MagmaCube)) {
                return slime.getSize() >= 4 ? 8.0 : 2.0;
            } else {
                if (tr == EntityType.SILVERFISH || tr == EntityType.ENDERMITE || tr == EntityType.GOAT) {
                    return 2.0;
                }

                if (tr == EntityType.SPIDER || tr == EntityType.WOLF) {
                    return 4.0;
                }

                if (tr != EntityType.SKELETON && tr != EntityType.STRAY && tr != EntityType.BOGGED && tr != EntityType.PILLAGER) {
                    if (tr == EntityType.DROWNED && m.getMainHandItem().is(Items.TRIDENT)) {
                        return netheriteAll ? 15.0 : 1000.0;
                    }

                    if (tr == EntityType.CREEPER) {
                        return Gear.skillCreeper() ? 12.0 : 1000.0;
                    }

                    if (tr != EntityType.ZOMBIE && tr != EntityType.HUSK && tr != EntityType.ZOMBIE_VILLAGER && tr != EntityType.DROWNED) {
                        if (tr == EntityType.CAVE_SPIDER) {
                            return 8.0;
                        } else if (tr == EntityType.WITCH
                            || tr == EntityType.POLAR_BEAR
                            || tr == EntityType.GUARDIAN
                            || tr == EntityType.ZOMBIFIED_PIGLIN
                            || tr == EntityType.VEX) {
                            return 16.0;
                        } else {
                            return tr != EntityType.VINDICATOR && tr != EntityType.ENDERMAN && tr != EntityType.EVOKER ? 50.0 : 30.0;
                        }
                    } else {
                        return m instanceof Zombie zombie && zombie.isBaby() ? 8.0 : 6.0;
                    }
                } else {
                    return Gear.skillSkeleton() ? 15.0 : 1000.0;
                }
            }
        } else {
            return 1000.0;
        }
    }

    static boolean close(Mob m) {
        EntityType<?> tr = m.getType();
        return !Enemies.arrow2(m)
            && tr != EntityType.WITCH
            && tr != EntityType.CREEPER
            && tr != EntityType.GUARDIAN
            && tr != EntityType.EVOKER
            && (tr != EntityType.DROWNED || !m.getMainHandItem().is(Items.TRIDENT));
    }

    static double stock(BoryaEntity who) {
        return stock(who, false, null);
    }

    static double stock(BoryaEntity who, boolean arrows, Mob goals2) {
        float share2 = who.getHealth() / who.getMaxHealth();
        return (10.0 + Gear.bonus(who, arrows, goals2)) * (share2 > 0.75F ? 1.0F : share2);
    }

    static boolean arrowOnAccount(BoryaEntity who, Mob goals2) {
        if (goals2 != null && Enemies.arrow2(goals2)) {
            return true;
        }

        Enemies enemy = who.enemy();

        for (Mob m : enemy.angry2()) {
            if (m.isAlive() && m.distanceTo(who) <= 16.0 && enemy.know(m) && Enemies.arrow2(m)) {
                return true;
            }
        }

        return false;
    }

    static double sum(BoryaEntity who, Mob goals2) {
        double sum = 0.0;
        double most = goals2 == null ? 0.0 : howMany(who, goals2);
        Enemies enemy = who.enemy();

        for (Mob m : enemy.angry2()) {
            if (m.isAlive() && m != goals2 && !(m.distanceTo(who) > 16.0) && enemy.know(m)) {
                sum += howMany(who, m);
                most = Math.max(most, howMany(who, m));
            }
        }

        sum = goals2 == null ? sum : sum + howMany(who, goals2);
        return Gear.canSpan(who) ? most + (sum - most) * 0.6666666666666666 : sum;
    }

    private static double howMany(BoryaEntity who, Mob m) {
        double weight = weight(m, Gear.netheriteAll(who));
        return Threat.onPrepWhomGen(m) instanceof Player && close(m) ? weight / (weight == 50.0 ? 2.0 : 5.0) : weight;
    }

    static boolean canManage(BoryaEntity who, Mob goals2) {
        if (IntegrationWorld.dangerous(goals2)) return false;
        return sum(who, goals2) <= stock(who, arrowOnAccount(who, goals2), goals2);
    }

    static Set<String> mark2(BoryaEntity who, Mob goals2) {
        Set<String> mark2 = new HashSet<>(Enemies.aboutIt(goals2));
        Enemies enemy = who.enemy();
        int more = 0;
        boolean various = false;

        for (Mob m : enemy.angry2()) {
            if (m.isAlive() && m != goals2 && m.distanceTo(who) <= 16.0 && enemy.know(m)) {
                more++;
                various |= m.getType() != goals2.getType();
            }
        }

        if (more > 0) {
            mark2.add("много");
        }

        if (various) {
            mark2.add("разные");
        }

        if (goals2 instanceof Drowned) {
            mark2.add(goals2.isInWater() ? "в воде" : "на суше");
        }

        if (who.level() instanceof ServerLevel world3 && world3.isVillage(who.blockPosition())) {
            mark2.add("в деревне");
        }

        HomeMemory.Home home = who.home().home();
        if (goals2 instanceof Creeper && home != null && Math.hypot(goals2.getX() - home.x(), goals2.getZ() - home.z()) <= 12.0) {
            mark2.add("у дома");
        }

        mark2.add(tone(strength(who, goals2)));
        if (who.getMainHandItem().isEmpty()) {
            mark2.add("кулаки");
        }

        return mark2;
    }

    static double strength(BoryaEntity who, Mob goals2) {
        return stock(who, arrowOnAccount(who, goals2), goals2) - sum(who, goals2);
    }

    static String tone(double strength) {
        return strength >= 10.0 ? "уверенный" : (strength >= 5.0 ? "нейтральный" : "неуверенный");
    }

    static String toneToBrawl(BoryaEntity who, Mob goals2) {
        boolean fightHim = (Fight.always || OpenSkills.fight()) && !who.getTags().contains("mcfriend.без_драки");
        return fightHim ? tone(strength(who, goals2)) : "неуверенный";
    }

    private Confidence() {
    }
}
