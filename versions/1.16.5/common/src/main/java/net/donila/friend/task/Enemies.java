/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.task;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.function.Predicate;
import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.skills.OpenSkills;
import net.donila.friend.talk.Lines;
import net.donila.friend.talk.Remark;
import net.donila.friend.task.Faint;
import net.donila.friend.task.Fight;
import net.donila.friend.task.Foe;
import net.donila.friend.task.Follow;
import net.donila.friend.task.Sights;
import net.donila.friend.task.Threat;
import net.donila.friend.task.Confidence;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.RangedAttackMob;
import net.minecraft.entity.ai.TargetPredicate;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.mob.AbstractSkeletonEntity;
import net.minecraft.entity.mob.Angerable;
import net.minecraft.entity.mob.CreeperEntity;
import net.minecraft.entity.mob.DrownedEntity;
import net.minecraft.entity.mob.EndermanEntity;
import net.minecraft.entity.mob.EvokerEntity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.mob.Monster;
import net.minecraft.entity.mob.PhantomEntity;
import net.minecraft.entity.mob.PillagerEntity;
import net.minecraft.entity.mob.RavagerEntity;
import net.minecraft.entity.mob.SlimeEntity;
import net.minecraft.entity.mob.SpiderEntity;
import net.minecraft.entity.mob.VindicatorEntity;
import net.minecraft.entity.mob.WitchEntity;
import net.minecraft.entity.mob.ZombieEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.raid.RaiderEntity;
import net.minecraft.item.BowItem;
import net.minecraft.item.CrossbowItem;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.item.RangedWeaponItem;
import net.minecraft.item.TridentItem;
import net.minecraft.predicate.entity.EntityPredicates;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;

public final class Enemies {
    static final int EVERY = 5;
    public static final double SAW = 32.0;
    static final double LISTEN2 = 16.0;
    static final double SEARCH = 48.0;
    static final int REMEMBERS = 200;
    static final int APPROACH_BEHIND = 20;
    static final double APPROACH_ON_PREP = 0.6;
    static final int FORGETS = 600;
    static final int LOOKED_AROUND_NOT_OFTEN = 200;
    static final int SIDES_NOT_OFTEN = 300;
    static final double WATCHES_OVER = 16.0;
    static final double BEHIND_US_NEAREST = 6.0;
    static final double BEHIND_US_CORNER = 100.0;
    static final int TURNED_BEHIND_YOU_DAT = 30;
    static final int FIGHT_HIM = 60;
    public static final int REACTION = 4;
    static final int GAZE_IS_LATE = 2;
    static final double GUARDS = 32.0;
    static final double GUARDS_OTHER = 3.0;
    static final int NOT_SAW_YOU_DAT = 40;
    static final int GLANCES_ON_PREP = 20;
    static final int GLANCES_PAUSE = 80;
    static final double CALM_FAR = 10.0;
    private final List<MobEntity> angry2 = new ArrayList<MobEntity>();
    private final Map<UUID, Long> saw = new HashMap<UUID, Long>();
    private final Map<UUID, Long> listen = new HashMap<UUID, Long>();
    private final Map<UUID, Long> counted = new HashMap<UUID, Long>();
    private final Map<UUID, Long> noticed = new HashMap<UUID, Long>();
    private final Map<UUID, Long> lookedAround = new HashMap<UUID, Long>();
    private final Map<UUID, Long> sides = new HashMap<UUID, Long>();
    private final Map<UUID, Long> warned = new HashMap<UUID, Long>();
    private final Map<UUID, Long> bySawBehindUs = new HashMap<UUID, Long>();
    private final Map<UUID, Long> turnedBehindYouDat = new HashMap<UUID, Long>();
    private final Map<UUID, Long> youBeat = new HashMap<UUID, Long>();
    private final Map<UUID, Long> behindYouDat = new HashMap<UUID, Long>();
    private final Set<UUID> frightBehindYouDat = new HashSet<UUID>();
    private final Map<UUID, Long> firstTime = new HashMap<UUID, Long>();
    private final Map<UUID, Long> hissesWith = new HashMap<UUID, Long>();
    private final Map<UUID, Long> aimWith = new HashMap<UUID, Long>();
    private final Map<UUID, Vec3d> whereWas = new HashMap<UUID, Vec3d>();
    private final Map<UUID, Long> whenWas = new HashMap<UUID, Long>();
    private final Map<UUID, Long> approach = new HashMap<UUID, Long>();
    private MobEntity guards;
    private long unseenWith = -1L;
    private MobEntity glancesOnPrep;
    private long glancesWith;
    private boolean pause;
    private long lastTimeN = -4611686018427387904L;
    private long killed = -4611686018427387904L;
    private long now2;
    static final double STOCK = 1.0;
    public static final List<String> LANDMARK = List.of("арбалет", "топор", "зелёный", "утопленник", "вызыватель", "трезубец");
    public static final List<String> GROUP = List.of("зомби", "скелет", "паук", "крипер", "ведьма", "разбойник", "слизень", "эндермен", "фантом", "зверь");
    static final double BURROW_LOWER = 3.0;
    private Vec3d moanWhere;
    private long moanIn = Long.MIN_VALUE;
    private boolean youBrawl;
    static final double BRAWL_NEARBY = 8.0;

    public void tick(BoryaEntity who) {
        UUID who2;
        if (who.getEntityWorld().isClient || !who.isAlive()) {
            return;
        }
        this.now2 = who.getEntityWorld().getTime();
        for (MobEntity m22 : this.angry2) {
            who2 = m22.getUuid();
            if (m22.isAlive() && Enemies.hisses(m22)) {
                this.hissesWith.putIfAbsent(who2, this.now2);
            } else {
                this.hissesWith.remove(who2);
            }
            if (m22.isAlive() && Threat.onPrepWhomGen(m22) == who) {
                this.aimWith.putIfAbsent(who2, this.now2);
                continue;
            }
            this.aimWith.remove(who2);
        }
        this.atLook(who);
        this.guardsEye(who);
        if (who.age % 5 != 0) {
            return;
        }
        for (MobEntity m22 : this.angry2) {
            if (!m22.isDead()) continue;
            this.killed = this.now2;
        }
        this.angry2.clear();
        if (who.perished() || who.isSleeping()) {
            this.guards = null;
            this.unseenWith = -1L;
            return;
        }
        for (MobEntity m22 : who.getEntityWorld().getEntitiesByClass(MobEntity.class, who.getBoundingBox().expand(48.0), m -> Enemies.angry(m) && m.squaredDistanceTo((Entity)who) <= 2304.0)) {
            this.angry2.add(m22);
            who2 = m22.getUuid();
            double far = m22.distanceTo((Entity)who);
            boolean knew = this.knowAtOnceNow(who2);
            if (far <= 32.0 && !m22.isInvisible() && Sights.sawPartsAhead((Entity)who, (Entity)m22)) {
                this.saw.put(who2, this.now2);
                if (far <= 16.0 || Threat.onPrepWhomGen(m22) != null) {
                    this.lastTimeN = this.now2;
                }
            }
            if (far <= 16.0 && Enemies.hisses(m22)) {
                this.listen.put(who2, this.now2);
                this.lastTimeN = this.now2;
            }
            if (far <= 16.0 && m22 instanceof Voice) {
                Voice voice = (Voice)m22;
                long sound = voice.mcfriendSounded();
                Long wasThere = this.counted.get(who2);
                if (sound > Long.MIN_VALUE && (wasThere == null || sound > wasThere) && this.now2 - sound <= 10L) {
                    this.counted.put(who2, sound);
                    this.listen.put(who2, this.now2);
                    this.lastTimeN = this.now2;
                    this.moanWhere = new Vec3d(m22.getX(), m22.getEyeY(), m22.getZ());
                    this.moanIn = this.now2;
                }
            }
            this.byKnow(who2, knew);
            this.measureMove(who, m22, who2);
        }
        LivingEntity hurt = who.getAttacker();
        MobEntity m22;
        if (hurt instanceof MobEntity && Enemies.angry(m22 = (MobEntity)hurt) && who.age - who.getLastAttackedTime() <= 10) {
            boolean knew = this.knowAtOnceNow(m22.getUuid());
            this.saw.put(m22.getUuid(), this.now2);
            this.lastTimeN = this.now2;
            this.byKnow(m22.getUuid(), knew);
            if (!this.angry2.contains(m22)) {
                this.angry2.add(m22);
            }
        }
        this.forgets();
        this.choiceWhomGenGuards(who);
    }

    private void byKnow(UUID who2, boolean knew) {
        if (!knew && this.knowAtOnceNow(who2)) {
            this.firstTime.put(who2, this.now2 - 2L);
        }
    }

    private void forgets() {
        this.saw.values().removeIf(whenName -> this.now2 - whenName > 600L);
        this.listen.values().removeIf(whenName -> this.now2 - whenName > 600L);
        this.counted.values().removeIf(whenName -> this.now2 - whenName > 600L);
        this.noticed.keySet().removeIf(who2 -> !this.saw.containsKey(who2));
        this.lookedAround.values().removeIf(whenName -> this.now2 - whenName > 600L);
        this.sides.values().removeIf(whenName -> this.now2 - whenName > 600L);
        this.warned.values().removeIf(whenName -> this.now2 - whenName > 600L);
        this.bySawBehindUs.keySet().removeIf(who2 -> !this.saw.containsKey(who2));
        this.turnedBehindYouDat.values().removeIf(whenName -> this.now2 - whenName > 200L);
        this.youBeat.values().removeIf(whenName -> this.now2 - whenName > 600L);
        this.behindYouDat.values().removeIf(whenName -> this.now2 - whenName > 600L);
        this.frightBehindYouDat.removeIf(who2 -> !this.behindYouDat.containsKey(who2));
        this.firstTime.keySet().removeIf(who2 -> !this.saw.containsKey(who2) && !this.listen.containsKey(who2));
        HashSet<UUID> nearby = new HashSet<UUID>();
        for (MobEntity m : this.angry2) {
            nearby.add(m.getUuid());
        }
        this.hissesWith.keySet().retainAll(nearby);
        this.aimWith.keySet().retainAll(nearby);
        this.whereWas.keySet().retainAll(nearby);
        this.whenWas.keySet().retainAll(nearby);
        this.approach.keySet().retainAll(nearby);
    }

    private void measureMove(BoryaEntity who, MobEntity m, UUID who2) {
        Long whenName = this.whenWas.get(who2);
        if (whenName != null && this.now2 - whenName < 20L) {
            return;
        }
        Vec3d wasThere = this.whereWas.get(who2);
        if (whenName != null && wasThere != null && this.now2 - whenName <= 40L) {
            double stepped;
            double towardZ;
            double kx = who.getX() - wasThere.x;
            double length = Math.hypot(kx, towardZ = who.getZ() - wasThere.z);
            double d = stepped = length < 0.01 ? 0.0 : ((m.getX() - wasThere.x) * kx + (m.getZ() - wasThere.z) * towardZ) / length;
            if (stepped >= 0.6) {
                this.approach.put(who2, this.now2);
            } else {
                this.approach.remove(who2);
            }
        }
        this.whereWas.put(who2, m.getPos());
        this.whenWas.put(who2, this.now2);
    }

    public boolean approach2(MobEntity m) {
        Long whenName = this.approach.get(m.getUuid());
        return whenName != null && this.now2 - whenName <= 40L;
    }

    public MobEntity approach2(BoryaEntity who, double radius) {
        MobEntity nearest2 = null;
        double nearest = radius * radius;
        for (MobEntity m : this.angry2) {
            double far;
            if (!m.isAlive() || !this.saw2(m) || !this.approach2(m) || !((far = m.squaredDistanceTo((Entity)who)) <= nearest)) continue;
            nearest = far;
            nearest2 = m;
        }
        return nearest2;
    }

    public static boolean nearestOther(MobEntity mob, LivingEntity goals2, TargetPredicate condition) {
        LivingEntity other;
        double x = mob.getX();
        double y = mob.getEyeY();
        double z = mob.getZ();
        if (goals2 instanceof BoryaEntity) {
            BoryaEntity borya2 = (BoryaEntity)goals2;
            if (Foe.runTowardYou(borya2)) {
                return false;
            }
            other = mob.getEntityWorld().getClosestPlayer(condition, (LivingEntity)mob, x, y, z);
        } else if (goals2 instanceof PlayerEntity) {
            double far = mob.getAttributeValue(EntityAttributes.GENERIC_FOLLOW_RANGE);
            List<BoryaEntity> BORYA = mob.getEntityWorld().getEntitiesByClass(BoryaEntity.class, mob.getBoundingBox().expand(far, 4.0, far), borya -> Foe.hidBehind(borya) == null);
            other = BORYA.isEmpty() ? null : mob.getEntityWorld().<LivingEntity>getClosestEntity(BORYA, condition, (LivingEntity)mob, x, y, z);
        } else {
            return false;
        }
        return other != null && Math.sqrt(other.squaredDistanceTo(x, y, z)) < Math.sqrt(goals2.squaredDistanceTo(x, y, z)) - 1.0;
    }

    public static boolean angry(MobEntity m) {
        Angerable neutral;
        if (!m.isAlive() || m.removed) {
            return false;
        }
        if (m.getScoreboardTags().contains("mcfriend_povtor")) {
            return false;
        }
        if (Threat.threat((Entity)m)) {
            return true;
        }
        if (!(m instanceof Monster)) {
            return false;
        }
        return !(m instanceof Angerable) || (neutral = (Angerable)m).hasAngerTime();
    }

    static boolean notHostileNow(MobEntity m) {
        return m instanceof SpiderEntity && Threat.onPrepWhomGen(m) == null && m.getBrightnessAtEyes() >= 0.5f;
    }

    public boolean know(MobEntity m) {
        return this.knowAtOnceNow(m.getUuid()) && this.responded(this.firstTime, m);
    }

    private boolean knowAtOnceNow(UUID who2) {
        Long in = this.saw.get(who2);
        Long with = this.listen.get(who2);
        return in != null && this.now2 - in <= 200L || with != null && this.now2 - with <= 200L;
    }

    private boolean responded(Map<UUID, Long> with, MobEntity m) {
        Long whenName = with.get(m.getUuid());
        return whenName == null || this.now2 - whenName >= 4L;
    }

    public boolean remembers(UUID who2) {
        return this.saw.containsKey(who2) || this.listen.containsKey(who2);
    }

    public boolean saw2(MobEntity m) {
        Long in = this.saw.get(m.getUuid());
        return in != null && this.now2 - in <= 5L && this.responded(this.firstTime, m);
    }

    public MobEntity aim(BoryaEntity who) {
        MobEntity nearest2 = null;
        double nearest = Double.MAX_VALUE;
        for (MobEntity m : this.angry2) {
            double far;
            if (!m.isAlive() || Threat.onPrepWhomGen(m) != who || !this.know(m) || !this.responded(this.aimWith, m) || !((far = m.squaredDistanceTo((Entity)who)) < nearest)) continue;
            nearest = far;
            nearest2 = m;
        }
        return nearest2;
    }

    public static String group(MobEntity m) {
        if (m instanceof ZombieEntity) {
            return "зомби";
        }
        if (m instanceof AbstractSkeletonEntity) {
            return "скелет";
        }
        if (m instanceof SpiderEntity) {
            return "паук";
        }
        if (m instanceof CreeperEntity) {
            return "крипер";
        }
        if (m instanceof WitchEntity) {
            return "ведьма";
        }
        if (m instanceof RaiderEntity && !(m instanceof RavagerEntity)) {
            return "разбойник";
        }
        if (m instanceof SlimeEntity) {
            return "слизень";
        }
        if (m instanceof EndermanEntity) {
            return "эндермен";
        }
        if (m instanceof PhantomEntity) {
            return "фантом";
        }
        return m instanceof Monster ? "" : "зверь";
    }

    public static Set<String> aboutIt(MobEntity m) {
        String group;
        String string = group = m == null ? "" : Enemies.group(m);
        if (group.isEmpty()) {
            return Set.of();
        }
        HashSet<String> mark2 = new HashSet<String>();
        mark2.add(group);
        if (m instanceof PillagerEntity) {
            mark2.add("арбалет");
        } else if (m instanceof VindicatorEntity) {
            mark2.add("топор");
        } else if (m.getType() == EntityType.ZOMBIE || m.getType() == EntityType.ZOMBIE_VILLAGER) {
            mark2.add("зелёный");
        } else if (m instanceof DrownedEntity) {
            mark2.add("утопленник");
        } else if (m instanceof EvokerEntity) {
            mark2.add("вызыватель");
        }
        if (m.getMainHandStack().getItem() == Items.TRIDENT) {
            mark2.add("трезубец");
        }
        return mark2;
    }

    public static boolean hisses(MobEntity m) {
        CreeperEntity creeper;
        return m instanceof CreeperEntity && (creeper = (CreeperEntity)m).isAlive() && (creeper.getFuseSpeed() > 0 || creeper.isIgnited());
    }

    public MobEntity hisses(BoryaEntity who, double radius) {
        MobEntity nearest2 = null;
        double nearest = radius * radius;
        for (MobEntity m : this.angry2) {
            double far;
            if (!Enemies.hisses(m) || !this.know(m) || !this.responded(this.hissesWith, m) || !((far = m.squaredDistanceTo((Entity)who)) <= nearest)) continue;
            nearest = far;
            nearest2 = m;
        }
        return nearest2;
    }

    public static boolean arrow2(MobEntity m) {
        if (!(m instanceof RangedAttackMob)) {
            return false;
        }
        return m instanceof WitchEntity || Enemies.weapon(m.getMainHandStack().getItem()) || Enemies.weapon(m.getOffHandStack().getItem());
    }

    private static boolean weapon(Item what) {
        return what instanceof RangedWeaponItem || what instanceof TridentItem;
    }

    static double beatTo(MobEntity m) {
        Item in = m.getMainHandStack().getItem();
        if (in instanceof BowItem) {
            return 15.0;
        }
        return in instanceof CrossbowItem ? 8.0 : 10.0;
    }

    public MobEntity arrow2(BoryaEntity who) {
        MobEntity nearest2 = null;
        double nearest = Double.MAX_VALUE;
        for (MobEntity m : this.angry2) {
            double far;
            if (!m.isAlive() || !Enemies.arrow2(m) || Threat.onPrepWhomGen(m) != who || !this.know(m) || !this.responded(this.aimWith, m) || !m.canSee((Entity)who) || (double)m.distanceTo((Entity)who) > Enemies.beatTo(m) || !((far = m.squaredDistanceTo((Entity)who)) < nearest)) continue;
            nearest = far;
            nearest2 = m;
        }
        return nearest2;
    }

    public MobEntity nearest2(BoryaEntity who, double radius) {
        MobEntity nearest2 = null;
        double nearest = radius * radius;
        for (MobEntity m : this.angry2) {
            double far;
            if (!m.isAlive() || !this.saw2(m) || !((far = m.squaredDistanceTo((Entity)who)) <= nearest)) continue;
            nearest = far;
            nearest2 = m;
        }
        return nearest2;
    }

    List<MobEntity> byBurrow(BoryaEntity who, PlayerEntity you) {
        ArrayList<MobEntity> who2 = new ArrayList<MobEntity>();
        for (MobEntity m : this.angry2) {
            if (!m.isAlive() || Threat.onPrepWhomGen(m) != who && (!((double)m.distanceTo((Entity)who) <= 16.0) || !(m.getY() >= who.getY() - 3.0) || !you.canSee((Entity)m))) continue;
            who2.add(m);
        }
        return who2;
    }

    public MobEntity newName(BoryaEntity who) {
        MobEntity nearest2 = null;
        double nearest = Double.MAX_VALUE;
        for (MobEntity m : this.angry2) {
            double far;
            if (!m.isAlive() || !this.saw2(m) || this.noticed.containsKey(m.getUuid()) || !((far = m.squaredDistanceTo((Entity)who)) < nearest)) continue;
            nearest = far;
            nearest2 = m;
        }
        return nearest2;
    }

    public boolean noticed2(MobEntity m) {
        return this.noticed.containsKey(m.getUuid());
    }

    public void noticed(MobEntity m) {
        this.noticed.put(m.getUuid(), this.now2);
        for (MobEntity other : this.angry2) {
            if (!this.saw2(other)) continue;
            this.noticed.put(other.getUuid(), this.now2);
        }
    }

    public MobEntity heard(BoryaEntity who) {
        MobEntity nearest2 = null;
        double nearest = Double.MAX_VALUE;
        for (MobEntity m : this.angry2) {
            double far;
            UUID who2 = m.getUuid();
            Long with = this.listen.get(who2);
            Long ogl = this.lookedAround.get(who2);
            if (!m.isAlive() || with == null || this.now2 - with > 10L || this.now2 - with < 2L || this.saw2(m) || ogl != null && this.now2 - ogl < 200L || !((far = m.squaredDistanceTo((Entity)who)) < nearest)) continue;
            nearest = far;
            nearest2 = m;
        }
        return nearest2;
    }

    public void lookedAround2(MobEntity m) {
        this.lookedAround.put(m.getUuid(), this.now2);
    }

    public MobEntity listenUnseen2(BoryaEntity who, Predicate<MobEntity> fit) {
        MobEntity nearest2 = null;
        double nearest = Double.MAX_VALUE;
        for (MobEntity m : this.angry2) {
            double far;
            Long with = this.listen.get(m.getUuid());
            if (!m.isAlive() || with == null || this.now2 - with > 10L || this.saw2(m) || !fit.test(m) || !((far = m.squaredDistanceTo((Entity)who)) < nearest)) continue;
            nearest = far;
            nearest2 = m;
        }
        return nearest2;
    }

    public MobEntity angryNearby(Entity who, double far) {
        for (MobEntity m : this.angry2) {
            if (!m.isAlive() || m.getEntityWorld() != who.getEntityWorld() || (double)m.distanceTo(who) > far) continue;
            Long with = this.listen.get(m.getUuid());
            if (!this.noticed2(m) && !this.saw2(m) && (with == null || this.now2 - with > 200L)) continue;
            return m;
        }
        return null;
    }

    public int listenUnseen() {
        int all2 = 0;
        for (MobEntity m : this.angry2) {
            Long with = this.listen.get(m.getUuid());
            if (!m.isAlive() || with == null || this.now2 - with > 200L || this.saw2(m)) continue;
            ++all2;
        }
        return all2;
    }

    public boolean sides(MobEntity m) {
        Long whenName = this.sides.get(m.getUuid());
        return whenName != null && this.now2 - whenName < 300L;
    }

    public void sides2(MobEntity m) {
        this.sides.put(m.getUuid(), this.now2);
    }

    public long quiet() {
        return this.now2 - this.lastTimeN;
    }

    public Vec3d moanAfter(long after) {
        return this.moanIn > after ? this.moanWhere : null;
    }

    public long moanIn() {
        return this.moanIn;
    }

    public boolean nearby(BoryaEntity who, double radius) {
        for (MobEntity m : this.angry2) {
            if (!m.isAlive() || !(m.squaredDistanceTo((Entity)who) < radius * radius)) continue;
            return true;
        }
        return false;
    }

    public boolean reaches(BoryaEntity who, double radius) {
        for (MobEntity m : this.angry2) {
            if (!m.isAlive() || !(m.squaredDistanceTo((Entity)who) < radius * radius) || Threat.onPrepWhomGen(m) != who && !m.canSee((Entity)who)) continue;
            return true;
        }
        return false;
    }

    public boolean killedLast() {
        return this.killed > this.lastTimeN;
    }

    public MobEntity inHome(BoryaEntity who, Set<BlockPos> place2) {
        for (MobEntity m : this.angry2) {
            if (!m.isAlive() || !place2.contains(m.getBlockPos()) || !m.canSee((Entity)who)) continue;
            return m;
        }
        return null;
    }

    public MobEntity onPrepYouDat(PlayerEntity you) {
        MobEntity nearest2 = null;
        double nearest = Double.MAX_VALUE;
        for (MobEntity m : this.angry2) {
            double far;
            if (!m.isAlive() || Threat.onPrepWhomGen(m) != you || !this.know(m) || !((far = m.squaredDistanceTo((Entity)you)) < nearest)) continue;
            nearest = far;
            nearest2 = m;
        }
        return nearest2;
    }

    public List<MobEntity> angry2() {
        return Collections.unmodifiableList(this.angry2);
    }

    private void atLook(BoryaEntity who) {
        if (Faint.lying(who) || Foe.lying(who) || who.perished() || who.isSleeping()) {
            return;
        }
        PlayerEntity you = who.getEntityWorld().getClosestPlayer(who.getX(), who.getY(), who.getZ(), 16.0, who2 -> EntityPredicates.EXCEPT_SPECTATOR.test(who2) && who2.isAlive());
        if (you == null) {
            this.youBrawl = false;
            return;
        }
        int hitLongAgo = you.age - you.getLastAttackTime();
        LivingEntity livingEntity = you.getAttacking();
        if (livingEntity instanceof MobEntity) {
            MobEntity beaten = (MobEntity)livingEntity;
            if (hitLongAgo <= 600) {
                this.youBeat.merge(beaten.getUuid(), this.now2 - (long)hitLongAgo, Math::max);
            }
        }
        for (MobEntity m2 : this.angry2) {
            if (!m2.isAlive() || Threat.onPrepWhomGen(m2) != you || !this.know(m2)) continue;
            UUID who2 = m2.getUuid();
            if (!this.behindYouDat.containsKey(who2)) {
                this.behindYouDat.put(who2, this.now2);
            }
            if (this.now2 - this.behindYouDat.get(who2) < 4L) continue;
            if ((double)m2.distanceTo((Entity)who) < 8.0 && !(who.tasks().current() instanceof Foe) && this.frightBehindYouDat.add(who2)) {
                who.eyes().antic(5, 1.0f);
            }
            if (!this.warned.containsKey(who2) && !this.youBeat.containsKey(who2) && (double)m2.distanceTo((Entity)you) <= 6.0 && Enemies.behindUs(you, m2) && m2.canSee((Entity)you) && !Fight.beat2(who, m2)) {
                this.behindUsYouDat(who, m2);
                continue;
            }
            this.bySawBehindUs.remove(who2);
        }
        LivingEntity beat = you.getAttacking();
        MobEntity m2;
        if (beat instanceof MobEntity && Enemies.angry(m2 = (MobEntity)beat) && you.age - you.getLastAttackTime() <= 60 && (double)m2.distanceTo((Entity)who) <= 16.0 && (this.saw2(m2) || Sights.sawPartsAhead((Entity)who, (Entity)you))) {
            boolean self;
            boolean bl = self = who.fightHimNow() || (Fight.always || OpenSkills.fight()) && !who.getScoreboardTags().contains("mcfriend.без_драки") && Confidence.canManage(who, m2);
            if (!self) {
                Remark.say2(who, Lines.FIGHT_HOLD, null);
            }
            if (!this.youBrawl) {
                McFriend.LOGGER.info("Боря: ты дерёшься рядом — {}", m2.getType().getName().getString());
            }
            this.youBrawl = true;
        }
        if (this.youBrawl && !this.angryBy(you) && !(who.tasks().current() instanceof Foe)) {
            this.youBrawl = false;
            McFriend.LOGGER.info("Боря: злые у тебя кончились — гляну на тебя");
            who.afterBrawl(you);
        }
    }

    private void behindUsYouDat(BoryaEntity who, MobEntity m) {
        UUID who2 = m.getUuid();
        if (Foe.turns(who, m) && Sights.sawParts2((Entity)who, (Entity)m)) {
            this.bySawBehindUs.putIfAbsent(who2, this.now2);
            if (this.now2 - this.bySawBehindUs.get(who2) >= 4L && Remark.say2(who, Lines.FIGHT_BEHIND_US, null, Enemies.aboutIt(m))) {
                this.warned.put(who2, this.now2);
                this.bySawBehindUs.remove(who2);
            }
            return;
        }
        this.bySawBehindUs.remove(who2);
        if (!who.guardsMay() || who.fightHimNow()) {
            return;
        }
        Long with = this.turnedBehindYouDat.get(who2);
        if (with == null) {
            McFriend.LOGGER.info("Боря: злой у тебя за спиной, а я его не вижу — оборачиваюсь ({})", m.getType().getName().getString());
            this.turnedBehindYouDat.put(who2, this.now2);
            with = this.now2;
        }
        if (this.now2 - with < 30L) {
            who.eyes().flinch(new Vec3d(m.getX(), m.getEyeY(), m.getZ()), 2);
        }
    }

    public void forgetsBrawl() {
        this.youBrawl = false;
    }

    boolean angryBy(PlayerEntity you) {
        for (MobEntity m : this.angry2) {
            LivingEntity onPrep;
            if (!m.isAlive() || !this.know(m) || (onPrep = Threat.onPrepWhomGen(m)) != you && !(onPrep instanceof BoryaEntity) && !((double)m.distanceTo((Entity)you) <= 8.0)) continue;
            return true;
        }
        return false;
    }

    static boolean behindUs(PlayerEntity you, MobEntity m) {
        Vec3d gaze = you.getRotationVec(1.0f);
        Vec3d to = m.getPos().subtract(you.getPos());
        double in = Math.hypot(gaze.x, gaze.z);
        double d3 = Math.hypot(to.x, to.z);
        if (in < 1.0E-4 || d3 < 1.0E-4) {
            return false;
        }
        return (gaze.x * to.x + gaze.z * to.z) / (in * d3) < Math.cos(Math.toRadians(100.0));
    }

    private void guardsEye(BoryaEntity who) {
        PlayerEntity you;
        Entity eyes;
        boolean may;
        MobEntity whomGen = this.guards;
        boolean bl = may = who.guardsMay() && !Foe.lying(who) && !Faint.lying(who) && !Follow.onPrepMove(who);
        if (!(whomGen == null || whomGen.isAlive() && !whomGen.removed && may)) {
            whomGen = null;
        }
        this.pause = false;
        if (whomGen != null && this.calm(who, whomGen)) {
            if (this.glancesOnPrep != whomGen) {
                this.glancesOnPrep = whomGen;
                this.glancesWith = this.now2;
            }
            this.pause = (this.now2 - this.glancesWith) % 100L >= 20L;
        } else {
            this.glancesOnPrep = null;
        }
        eyes = this.pause ? null : whomGen;
        if (this.guards == null && may && this.unseenWith >= 0L && this.now2 - this.unseenWith >= 40L && (you = who.getEntityWorld().getClosestPlayer(who.getX(), who.getY(), who.getZ(), 16.0, who2 -> EntityPredicates.EXCEPT_SPECTATOR.test(who2) && who2.isAlive())) != null && Sights.sawParts2((Entity)who, (Entity)you)) {
            eyes = you;
        }
        who.eyes().guards2((Entity)eyes);
    }

    private boolean calm(BoryaEntity who, MobEntity m) {
        LivingEntity onPrep = Threat.onPrepWhomGen(m);
        if (onPrep instanceof PlayerEntity || onPrep instanceof BoryaEntity || Enemies.hisses(m)) {
            return false;
        }
        return Foe.sidHome(who) || !this.approach2(m) && ((double)m.distanceTo((Entity)who) > 10.0 || this.sides(m));
    }

    public MobEntity uneasy(BoryaEntity who, double radius) {
        MobEntity nearest2 = null;
        double nearest = radius * radius;
        for (MobEntity m : this.angry2) {
            double far;
            if (!m.isAlive() || !this.saw2(m) || this.calm(who, m) || !((far = m.squaredDistanceTo((Entity)who)) <= nearest)) continue;
            nearest = far;
            nearest2 = m;
        }
        return nearest2;
    }

    private boolean knowWhomGen(BoryaEntity who) {
        for (MobEntity m : this.angry2) {
            if (!m.isAlive() || m.removed || m.getEntityWorld() != who.getEntityWorld() || !((double)m.distanceTo((Entity)who) <= 32.0) || !this.know(m)) continue;
            return true;
        }
        return false;
    }

    public boolean alert() {
        return this.guards != null || this.unseenWith >= 0L;
    }

    public String whySoNotGuards(BoryaEntity who) {
        MobEntity nearest2 = null;
        double nearest = Double.MAX_VALUE;
        for (MobEntity m : this.angry2) {
            if (!m.isAlive() || m.removed || m.getEntityWorld() != who.getEntityWorld() || !((double)m.distanceTo((Entity)who) < nearest)) continue;
            nearest = m.distanceTo((Entity)who);
            nearest2 = m;
        }
        if (nearest2 == null) {
            return "";
        }
        if (this.pause && this.guards != null) {
            return this.guards.getName().getString() + ": спокойный — поглядывает";
        }
        String who2 = nearest2.getName().getString() + ": ";
        String cannot = who.whySoNotGuards();
        if (!cannot.isEmpty()) {
            return who2 + "нельзя — " + cannot;
        }
        if (Foe.lying(who) || Faint.lying(who)) {
            return who2 + "нельзя — лежит";
        }
        if (nearest2.isInvisible()) {
            return who2 + "невидимый";
        }
        if (nearest > 32.0) {
            return who2 + "дальше 32";
        }
        if (!this.know(nearest2)) {
            return who2 + "не знает — не видел и не слышал 10 с";
        }
        return Sights.sawParts2((Entity)who, (Entity)nearest2) ? who2 + "ещё не выбрал" : who2 + "не видно";
    }

    private void choiceWhomGenGuards(BoryaEntity who) {
        MobEntity best2 = this.guards != null && this.fitGuards(who, this.guards) ? this.guards : null;
        double nearest = best2 != null ? (double)best2.distanceTo((Entity)who) - 3.0 : 32.0;
        for (MobEntity m : this.angry2) {
            double far;
            if (m == best2 || !this.fitGuards(who, m) || !((far = (double)m.distanceTo((Entity)who)) < nearest)) continue;
            nearest = far;
            best2 = m;
        }
        this.guards = best2;
        if (best2 != null) {
            this.unseenWith = -1L;
        } else if (this.knowWhomGen(who)) {
            if (this.unseenWith < 0L) {
                this.unseenWith = this.now2;
            }
        } else {
            this.unseenWith = -1L;
        }
    }

    private boolean fitGuards(BoryaEntity who, MobEntity m) {
        return m.isAlive() && !m.removed && !m.isInvisible() && m.getEntityWorld() == who.getEntityWorld() && (double)m.distanceTo((Entity)who) <= 32.0 && this.know(m) && Sights.sawParts2((Entity)who, (Entity)m);
    }

    public MobEntity guards() {
        return this.guards;
    }

    public void guards2(MobEntity m) {
        this.guards = m;
    }

    public static interface Voice {
        public long mcfriendSounded();
    }

    public static interface Goal {
        public boolean mcfriendOnPrepPlayer();

        public TargetPredicate mcfriendCondition();
    }
}

