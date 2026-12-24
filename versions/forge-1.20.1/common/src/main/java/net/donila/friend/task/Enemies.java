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
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.NeutralMob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraft.world.entity.monster.AbstractSkeleton;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.monster.Drowned;
import net.minecraft.world.entity.monster.EnderMan;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.monster.Evoker;
import net.minecraft.world.entity.monster.Phantom;
import net.minecraft.world.entity.monster.Pillager;
import net.minecraft.world.entity.monster.RangedAttackMob;
import net.minecraft.world.entity.monster.Ravager;
import net.minecraft.world.entity.monster.Slime;
import net.minecraft.world.entity.monster.Spider;
import net.minecraft.world.entity.monster.Vindicator;
import net.minecraft.world.entity.monster.Witch;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.raid.Raider;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ProjectileWeaponItem;
import net.minecraft.world.item.TridentItem;
import net.minecraft.world.phys.Vec3;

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
    private final List<Mob> angry2 = new ArrayList<>();
    private final Map<UUID, Long> saw = new HashMap<>();
    private final Map<UUID, Long> listen = new HashMap<>();
    private final Map<UUID, Long> counted = new HashMap<>();
    private final Map<UUID, Long> noticed = new HashMap<>();
    private final Map<UUID, Long> lookedAround = new HashMap<>();
    private final Map<UUID, Long> sides = new HashMap<>();
    private final Map<UUID, Long> warned = new HashMap<>();
    private final Map<UUID, Long> bySawBehindUs = new HashMap<>();
    private final Map<UUID, Long> turnedBehindYouDat = new HashMap<>();
    private final Map<UUID, Long> youBeat = new HashMap<>();
    private final Map<UUID, Long> behindYouDat = new HashMap<>();
    private final Set<UUID> frightBehindYouDat = new HashSet<>();
    private final Map<UUID, Long> firstTime = new HashMap<>();
    private final Map<UUID, Long> hissesWith = new HashMap<>();
    private final Map<UUID, Long> aimWith = new HashMap<>();
    private final Map<UUID, Vec3> whereWas = new HashMap<>();
    private final Map<UUID, Long> whenWas = new HashMap<>();
    private final Map<UUID, Long> approach = new HashMap<>();
    private Mob guards;
    private long unseenWith = -1L;
    private Mob glancesOnPrep;
    private long glancesWith;
    private boolean pause;
    private long lastTimeN = -4611686018427387904L;
    private long killed = -4611686018427387904L;
    private long now2;
    static final double STOCK = 1.0;
    public static final List<String> LANDMARK = List.of("арбалет", "топор", "зелёный", "утопленник", "вызыватель", "трезубец");
    public static final List<String> GROUP = List.of("зомби", "скелет", "паук", "крипер", "ведьма", "разбойник", "слизень", "эндермен", "фантом", "зверь");
    static final double BURROW_LOWER = 3.0;
    private Vec3 moanWhere;
    private long moanIn = Long.MIN_VALUE;
    private boolean youBrawl;
    static final double BRAWL_NEARBY = 8.0;

    public void tick(BoryaEntity who) {
        if (!who.level().isClientSide && who.isAlive()) {
            this.now2 = who.level().getGameTime();

            for (Mob m : this.angry2) {
                UUID who2 = m.getUUID();
                if (m.isAlive() && hisses(m)) {
                    this.hissesWith.putIfAbsent(who2, this.now2);
                } else {
                    this.hissesWith.remove(who2);
                }

                if (m.isAlive() && Threat.onPrepWhomGen(m) == who) {
                    this.aimWith.putIfAbsent(who2, this.now2);
                } else {
                    this.aimWith.remove(who2);
                }
            }

            this.atLook(who);
            this.guardsEye(who);
            if (who.tickCount % 5 == 0) {
                for (Mob m : this.angry2) {
                    if (m.isDeadOrDying()) {
                        this.killed = this.now2;
                    }
                }

                this.angry2.clear();
                if (!who.perished() && !who.isSleeping()) {
                    for (Mob m : who.level()
                        .getEntitiesOfClass(Mob.class, who.getBoundingBox().inflate(48.0), mX -> angry(mX) && mX.distanceToSqr(who) <= 2304.0)) {
                        this.angry2.add(m);
                        UUID who2 = m.getUUID();
                        double far = m.distanceTo(who);
                        boolean knew = this.knowAtOnceNow(who2);
                        if (far <= 32.0 && !m.isInvisible() && Sights.sawPartsAhead(who, m)) {
                            this.saw.put(who2, this.now2);
                            if (far <= 16.0 || Threat.onPrepWhomGen(m) != null) {
                                this.lastTimeN = this.now2;
                            }
                        }

                        if (far <= 16.0 && hisses(m)) {
                            this.listen.put(who2, this.now2);
                            this.lastTimeN = this.now2;
                        }

                        if (far <= 16.0 && m instanceof Enemies.Voice voice) {
                            long sound = voice.mcfriend$sounded();
                            Long wasThere = this.counted.get(who2);
                            if (sound > Long.MIN_VALUE && (wasThere == null || sound > wasThere) && this.now2 - sound <= 10L) {
                                this.counted.put(who2, sound);
                                this.listen.put(who2, this.now2);
                                this.lastTimeN = this.now2;
                                this.moanWhere = m.getEyePosition();
                                this.moanIn = this.now2;
                            }
                        }

                        this.byKnow(who2, knew);
                        this.measureMove(who, m, who2);
                    }

                    if (who.getLastHurtByMob() instanceof Mob m && angry(m) && who.tickCount - who.getLastHurtByMobTimestamp() <= 10) {
                        boolean knew = this.knowAtOnceNow(m.getUUID());
                        this.saw.put(m.getUUID(), this.now2);
                        this.lastTimeN = this.now2;
                        this.byKnow(m.getUUID(), knew);
                        if (!this.angry2.contains(m)) {
                            this.angry2.add(m);
                        }
                    }

                    this.forgets();
                    this.choiceWhomGenGuards(who);
                } else {
                    this.guards = null;
                    this.unseenWith = -1L;
                }
            }
        }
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
        Set<UUID> nearby = new HashSet<>();

        for (Mob m : this.angry2) {
            nearby.add(m.getUUID());
        }

        this.hissesWith.keySet().retainAll(nearby);
        this.aimWith.keySet().retainAll(nearby);
        this.whereWas.keySet().retainAll(nearby);
        this.whenWas.keySet().retainAll(nearby);
        this.approach.keySet().retainAll(nearby);
    }

    private void measureMove(BoryaEntity who, Mob m, UUID who2) {
        Long whenName = this.whenWas.get(who2);
        if (whenName == null || this.now2 - whenName >= 20L) {
            Vec3 wasThere = this.whereWas.get(who2);
            if (whenName != null && wasThere != null && this.now2 - whenName <= 40L) {
                double kx = who.getX() - wasThere.x;
                double towardZ = who.getZ() - wasThere.z;
                double length = Math.hypot(kx, towardZ);
                double stepped = length < 0.01 ? 0.0 : ((m.getX() - wasThere.x) * kx + (m.getZ() - wasThere.z) * towardZ) / length;
                if (stepped >= 0.6) {
                    this.approach.put(who2, this.now2);
                } else {
                    this.approach.remove(who2);
                }
            }

            this.whereWas.put(who2, m.position());
            this.whenWas.put(who2, this.now2);
        }
    }

    public boolean approach2(Mob m) {
        Long whenName = this.approach.get(m.getUUID());
        return whenName != null && this.now2 - whenName <= 40L;
    }

    public Mob approach2(BoryaEntity who, double radius) {
        Mob nearest2 = null;
        double nearest = radius * radius;

        for (Mob m : this.angry2) {
            if (m.isAlive() && this.saw2(m) && this.approach2(m)) {
                double far = m.distanceToSqr(who);
                if (far <= nearest) {
                    nearest = far;
                    nearest2 = m;
                }
            }
        }

        return nearest2;
    }

    public static boolean nearestOther(Mob mob, LivingEntity goals2, TargetingConditions condition) {
        double x = mob.getX();
        double y = mob.getEyeY();
        double z = mob.getZ();
        LivingEntity other;
        if (goals2 instanceof BoryaEntity borya) {
            if (Foe.runTowardYou(borya)) {
                return false;
            }

            other = mob.level().getNearestPlayer(condition, mob, x, y, z);
        } else {
            if (!(goals2 instanceof Player)) {
                return false;
            }

            double far = mob.getAttributeValue(Attributes.FOLLOW_RANGE);
            List<BoryaEntity> BORYA = mob.level()
                .getEntitiesOfClass(BoryaEntity.class, mob.getBoundingBox().inflate(far, 4.0, far), boryaX -> Foe.hidBehind(boryaX) == null);
            other = BORYA.isEmpty() ? null : mob.level().getNearestEntity(BORYA, condition, mob, x, y, z);
        }

        return other != null && Math.sqrt(other.distanceToSqr(x, y, z)) < Math.sqrt(goals2.distanceToSqr(x, y, z)) - 1.0;
    }

    public static boolean angry(Mob m) {
        if (m.isAlive() && !m.isRemoved()) {
            if (m.getTags().contains("mcfriend_povtor")) {
                return false;
            } else if (Threat.threat(m)) {
                return true;
            } else {
                return !(m instanceof Enemy) ? false : !(m instanceof NeutralMob neutral && !neutral.isAngry());
            }
        } else {
            return false;
        }
    }

    static boolean notHostileNow(Mob m) {
        return m instanceof Spider && Threat.onPrepWhomGen(m) == null && m.getLightLevelDependentMagicValue() >= 0.5F;
    }

    public boolean know(Mob m) {
        return this.knowAtOnceNow(m.getUUID()) && this.responded(this.firstTime, m);
    }

    private boolean knowAtOnceNow(UUID who2) {
        Long in = this.saw.get(who2);
        Long with = this.listen.get(who2);
        return in != null && this.now2 - in <= 200L || with != null && this.now2 - with <= 200L;
    }

    private boolean responded(Map<UUID, Long> with, Mob m) {
        Long whenName = with.get(m.getUUID());
        return whenName == null || this.now2 - whenName >= 4L;
    }

    public boolean remembers(UUID who2) {
        return this.saw.containsKey(who2) || this.listen.containsKey(who2);
    }

    public boolean saw2(Mob m) {
        Long in = this.saw.get(m.getUUID());
        return in != null && this.now2 - in <= 5L && this.responded(this.firstTime, m);
    }

    public Mob aim(BoryaEntity who) {
        Mob nearest2 = null;
        double nearest = Double.MAX_VALUE;

        for (Mob m : this.angry2) {
            if (m.isAlive() && Threat.onPrepWhomGen(m) == who && this.know(m) && this.responded(this.aimWith, m)) {
                double far = m.distanceToSqr(who);
                if (far < nearest) {
                    nearest = far;
                    nearest2 = m;
                }
            }
        }

        return nearest2;
    }

    public static String group(Mob m) {
        if (m instanceof Zombie) {
            return "зомби";
        } else if (m instanceof AbstractSkeleton) {
            return "скелет";
        } else if (m instanceof Spider) {
            return "паук";
        } else if (m instanceof Creeper) {
            return "крипер";
        } else if (m instanceof Witch) {
            return "ведьма";
        } else if (m instanceof Raider && !(m instanceof Ravager)) {
            return "разбойник";
        } else if (m instanceof Slime) {
            return "слизень";
        } else if (m instanceof EnderMan) {
            return "эндермен";
        } else if (m instanceof Phantom) {
            return "фантом";
        } else {
            return m instanceof Enemy ? "" : "зверь";
        }
    }

    public static Set<String> aboutIt(Mob m) {
        String group = m == null ? "" : group(m);
        if (group.isEmpty()) {
            return Set.of();
        }

        Set<String> mark2 = new HashSet<>();
        mark2.add(group);
        if (m instanceof Pillager) {
            mark2.add("арбалет");
        } else if (m instanceof Vindicator) {
            mark2.add("топор");
        } else if (m.getType() == EntityType.ZOMBIE || m.getType() == EntityType.ZOMBIE_VILLAGER) {
            mark2.add("зелёный");
        } else if (m instanceof Drowned) {
            mark2.add("утопленник");
        } else if (m instanceof Evoker) {
            mark2.add("вызыватель");
        }

        if (m.getMainHandItem().is(Items.TRIDENT)) {
            mark2.add("трезубец");
        }

        return mark2;
    }

    public static boolean hisses(Mob m) {
        return m instanceof Creeper creeper && creeper.isAlive() && (creeper.getSwellDir() > 0 || creeper.isIgnited());
    }

    public Mob hisses(BoryaEntity who, double radius) {
        Mob nearest2 = null;
        double nearest = radius * radius;

        for (Mob m : this.angry2) {
            if (hisses(m) && this.know(m) && this.responded(this.hissesWith, m)) {
                double far = m.distanceToSqr(who);
                if (far <= nearest) {
                    nearest = far;
                    nearest2 = m;
                }
            }
        }

        return nearest2;
    }

    public static boolean arrow2(Mob m) {
        return !(m instanceof RangedAttackMob)
            ? false
            : m instanceof Witch || weapon(m.getMainHandItem().getItem()) || weapon(m.getOffhandItem().getItem());
    }

    private static boolean weapon(Item what) {
        return what instanceof ProjectileWeaponItem || what instanceof TridentItem;
    }

    static double beatTo(Mob m) {
        Item in = m.getMainHandItem().getItem();
        if (in instanceof BowItem) {
            return 15.0;
        } else {
            return in instanceof CrossbowItem ? 8.0 : 10.0;
        }
    }

    public Mob arrow2(BoryaEntity who) {
        Mob nearest2 = null;
        double nearest = Double.MAX_VALUE;

        for (Mob m : this.angry2) {
            if (m.isAlive()
                && arrow2(m)
                && Threat.onPrepWhomGen(m) == who
                && this.know(m)
                && this.responded(this.aimWith, m)
                && m.hasLineOfSight(who)
                && !(m.distanceTo(who) > beatTo(m))) {
                double far = m.distanceToSqr(who);
                if (far < nearest) {
                    nearest = far;
                    nearest2 = m;
                }
            }
        }

        return nearest2;
    }

    public Mob nearest2(BoryaEntity who, double radius) {
        Mob nearest2 = null;
        double nearest = radius * radius;

        for (Mob m : this.angry2) {
            if (m.isAlive() && this.saw2(m)) {
                double far = m.distanceToSqr(who);
                if (far <= nearest) {
                    nearest = far;
                    nearest2 = m;
                }
            }
        }

        return nearest2;
    }

    List<Mob> byBurrow(BoryaEntity who, Player you) {
        List<Mob> who2 = new ArrayList<>();

        for (Mob m : this.angry2) {
            if (m.isAlive() && (Threat.onPrepWhomGen(m) == who || m.distanceTo(who) <= 16.0 && m.getY() >= who.getY() - 3.0 && you.hasLineOfSight(m))) {
                who2.add(m);
            }
        }

        return who2;
    }

    public Mob newName(BoryaEntity who) {
        Mob nearest2 = null;
        double nearest = Double.MAX_VALUE;

        for (Mob m : this.angry2) {
            if (m.isAlive() && this.saw2(m) && !this.noticed.containsKey(m.getUUID())) {
                double far = m.distanceToSqr(who);
                if (far < nearest) {
                    nearest = far;
                    nearest2 = m;
                }
            }
        }

        return nearest2;
    }

    public boolean noticed2(Mob m) {
        return this.noticed.containsKey(m.getUUID());
    }

    public void noticed(Mob m) {
        this.noticed.put(m.getUUID(), this.now2);

        for (Mob other : this.angry2) {
            if (this.saw2(other)) {
                this.noticed.put(other.getUUID(), this.now2);
            }
        }
    }

    public Mob heard(BoryaEntity who) {
        Mob nearest2 = null;
        double nearest = Double.MAX_VALUE;

        for (Mob m : this.angry2) {
            UUID who2 = m.getUUID();
            Long with = this.listen.get(who2);
            Long ogl = this.lookedAround.get(who2);
            if (m.isAlive() && with != null && this.now2 - with <= 10L && this.now2 - with >= 2L && !this.saw2(m) && (ogl == null || this.now2 - ogl >= 200L)) {
                double far = m.distanceToSqr(who);
                if (far < nearest) {
                    nearest = far;
                    nearest2 = m;
                }
            }
        }

        return nearest2;
    }

    public void lookedAround2(Mob m) {
        this.lookedAround.put(m.getUUID(), this.now2);
    }

    public Mob listenUnseen2(BoryaEntity who, Predicate<Mob> fit) {
        Mob nearest2 = null;
        double nearest = Double.MAX_VALUE;

        for (Mob m : this.angry2) {
            Long with = this.listen.get(m.getUUID());
            if (m.isAlive() && with != null && this.now2 - with <= 10L && !this.saw2(m) && fit.test(m)) {
                double far = m.distanceToSqr(who);
                if (far < nearest) {
                    nearest = far;
                    nearest2 = m;
                }
            }
        }

        return nearest2;
    }

    public Mob angryNearby(Entity who, double far) {
        for (Mob m : this.angry2) {
            if (m.isAlive() && m.level() == who.level() && !(m.distanceTo(who) > far)) {
                Long with = this.listen.get(m.getUUID());
                if (this.noticed2(m) || this.saw2(m) || with != null && this.now2 - with <= 200L) {
                    return m;
                }
            }
        }

        return null;
    }

    public int listenUnseen() {
        int all2 = 0;

        for (Mob m : this.angry2) {
            Long with = this.listen.get(m.getUUID());
            if (m.isAlive() && with != null && this.now2 - with <= 200L && !this.saw2(m)) {
                all2++;
            }
        }

        return all2;
    }

    public boolean sides(Mob m) {
        Long whenName = this.sides.get(m.getUUID());
        return whenName != null && this.now2 - whenName < 300L;
    }

    public void sides2(Mob m) {
        this.sides.put(m.getUUID(), this.now2);
    }

    public long quiet() {
        return this.now2 - this.lastTimeN;
    }

    public Vec3 moanAfter(long after) {
        return this.moanIn > after ? this.moanWhere : null;
    }

    public long moanIn() {
        return this.moanIn;
    }

    public boolean nearby(BoryaEntity who, double radius) {
        for (Mob m : this.angry2) {
            if (m.isAlive() && m.distanceToSqr(who) < radius * radius) {
                return true;
            }
        }

        return false;
    }

    public boolean reaches(BoryaEntity who, double radius) {
        for (Mob m : this.angry2) {
            if (m.isAlive() && m.distanceToSqr(who) < radius * radius && (Threat.onPrepWhomGen(m) == who || m.hasLineOfSight(who))) {
                return true;
            }
        }

        return false;
    }

    public boolean killedLast() {
        return this.killed > this.lastTimeN;
    }

    public Mob inHome(BoryaEntity who, Set<BlockPos> place2) {
        for (Mob m : this.angry2) {
            if (m.isAlive() && place2.contains(m.blockPosition()) && m.hasLineOfSight(who)) {
                return m;
            }
        }

        return null;
    }

    public Mob onPrepYouDat(Player you) {
        Mob nearest2 = null;
        double nearest = Double.MAX_VALUE;

        for (Mob m : this.angry2) {
            if (m.isAlive() && Threat.onPrepWhomGen(m) == you && this.know(m)) {
                double far = m.distanceToSqr(you);
                if (far < nearest) {
                    nearest = far;
                    nearest2 = m;
                }
            }
        }

        return nearest2;
    }

    public List<Mob> angry2() {
        return Collections.unmodifiableList(this.angry2);
    }

    private void atLook(BoryaEntity who) {
        if (!Faint.lying(who) && !Foe.lying(who) && !who.perished() && !who.isSleeping()) {
            Player you = who.level()
                .getNearestPlayer(who.getX(), who.getY(), who.getZ(), 16.0, who2 -> EntitySelector.NO_SPECTATORS.test(who2) && who2.isAlive());
            if (you == null) {
                this.youBrawl = false;
            } else {
                int hitLongAgo = you.tickCount - you.getLastHurtMobTimestamp();
                if (you.getLastHurtMob() instanceof Mob beaten && hitLongAgo <= 600) {
                    this.youBeat.merge(beaten.getUUID(), this.now2 - hitLongAgo, Math::max);
                }

                for (Mob m : this.angry2) {
                    if (m.isAlive() && Threat.onPrepWhomGen(m) == you && this.know(m)) {
                        UUID who2 = m.getUUID();
                        if (!this.behindYouDat.containsKey(who2)) {
                            this.behindYouDat.put(who2, this.now2);
                        }

                        if (this.now2 - this.behindYouDat.get(who2) >= 4L) {
                            if (m.distanceTo(who) < 8.0 && !(who.tasks().current() instanceof Foe) && this.frightBehindYouDat.add(who2)) {
                                who.eyes().antic(5, 1.0F);
                            }

                            if (!this.warned.containsKey(who2)
                                && !this.youBeat.containsKey(who2)
                                && m.distanceTo(you) <= 6.0
                                && behindUs(you, m)
                                && m.hasLineOfSight(you)
                                && !Fight.beat2(who, m)) {
                                this.behindUsYouDat(who, m);
                            } else {
                                this.bySawBehindUs.remove(who2);
                            }
                        }
                    }
                }

                if (you.getLastHurtMob() instanceof Mob m
                    && angry(m)
                    && you.tickCount - you.getLastHurtMobTimestamp() <= 60
                    && m.distanceTo(who) <= 16.0
                    && (this.saw2(m) || Sights.sawPartsAhead(who, you))) {
                    boolean self = who.fightHimNow()
                        || (Fight.always || OpenSkills.fight()) && !who.getTags().contains("mcfriend.без_драки") && Confidence.canManage(who, m);
                    if (!self) {
                        Remark.say2(who, Lines.FIGHT_HOLD, null);
                    }

                    if (!this.youBrawl) {
                        McFriend.LOGGER.info("Боря: ты дерёшься рядом — {}", m.getType().getDescription().getString());
                    }

                    this.youBrawl = true;
                }

                if (this.youBrawl && !this.angryBy(you) && !(who.tasks().current() instanceof Foe)) {
                    this.youBrawl = false;
                    McFriend.LOGGER.info("Боря: злые у тебя кончились — гляну на тебя");
                    who.afterBrawl(you);
                }
            }
        }
    }

    private void behindUsYouDat(BoryaEntity who, Mob m) {
        UUID who2 = m.getUUID();
        if (Foe.turns(who, m) && Sights.sawParts2(who, m)) {
            this.bySawBehindUs.putIfAbsent(who2, this.now2);
            if (this.now2 - this.bySawBehindUs.get(who2) >= 4L && Remark.say2(who, Lines.FIGHT_BEHIND_US, null, aboutIt(m))) {
                this.warned.put(who2, this.now2);
                this.bySawBehindUs.remove(who2);
            }
        } else {
            this.bySawBehindUs.remove(who2);
            if (who.guardsMay() && !who.fightHimNow()) {
                Long with = this.turnedBehindYouDat.get(who2);
                if (with == null) {
                    McFriend.LOGGER.info("Боря: злой у тебя за спиной, а я его не вижу — оборачиваюсь ({})", m.getType().getDescription().getString());
                    this.turnedBehindYouDat.put(who2, this.now2);
                    with = this.now2;
                }

                if (this.now2 - with < 30L) {
                    who.eyes().flinch(m.getEyePosition(), 2);
                }
            }
        }
    }

    public void forgetsBrawl() {
        this.youBrawl = false;
    }

    boolean angryBy(Player you) {
        for (Mob m : this.angry2) {
            if (m.isAlive() && this.know(m)) {
                LivingEntity onPrep = Threat.onPrepWhomGen(m);
                if (onPrep == you || onPrep instanceof BoryaEntity || m.distanceTo(you) <= 8.0) {
                    return true;
                }
            }
        }

        return false;
    }

    static boolean behindUs(Player you, Mob m) {
        Vec3 gaze = you.getViewVector(1.0F);
        Vec3 to = m.position().subtract(you.position());
        double in = Math.hypot(gaze.x, gaze.z);
        double d3 = Math.hypot(to.x, to.z);
        return !(in < 1.0E-4) && !(d3 < 1.0E-4) ? (gaze.x * to.x + gaze.z * to.z) / (in * d3) < Math.cos(Math.toRadians(100.0)) : false;
    }

    private void guardsEye(BoryaEntity who) {
        Mob whomGen = this.guards;
        boolean may = who.guardsMay() && !Foe.lying(who) && !Faint.lying(who) && !Follow.onPrepMove(who);
        if (whomGen != null && (!whomGen.isAlive() || whomGen.isRemoved() || !may)) {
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

        Entity eyes = this.pause ? null : whomGen;
        if (this.guards == null && may && this.unseenWith >= 0L && this.now2 - this.unseenWith >= 40L) {
            Player you = who.level()
                .getNearestPlayer(who.getX(), who.getY(), who.getZ(), 16.0, who2 -> EntitySelector.NO_SPECTATORS.test(who2) && who2.isAlive());
            if (you != null && Sights.sawParts2(who, you)) {
                eyes = you;
            }
        }

        who.eyes().guards2(eyes);
    }

    private boolean calm(BoryaEntity who, Mob m) {
        LivingEntity onPrep = Threat.onPrepWhomGen(m);
        return !(onPrep instanceof Player) && !(onPrep instanceof BoryaEntity) && !hisses(m)
            ? Foe.sidHome(who) || !this.approach2(m) && (m.distanceTo(who) > 10.0 || this.sides(m))
            : false;
    }

    public Mob uneasy(BoryaEntity who, double radius) {
        Mob nearest2 = null;
        double nearest = radius * radius;

        for (Mob m : this.angry2) {
            if (m.isAlive() && this.saw2(m) && !this.calm(who, m)) {
                double far = m.distanceToSqr(who);
                if (far <= nearest) {
                    nearest = far;
                    nearest2 = m;
                }
            }
        }

        return nearest2;
    }

    private boolean knowWhomGen(BoryaEntity who) {
        for (Mob m : this.angry2) {
            if (m.isAlive() && !m.isRemoved() && m.level() == who.level() && m.distanceTo(who) <= 32.0 && this.know(m)) {
                return true;
            }
        }

        return false;
    }

    public boolean alert() {
        return this.guards != null || this.unseenWith >= 0L;
    }

    public String whySoNotGuards(BoryaEntity who) {
        Mob nearest2 = null;
        double nearest = Double.MAX_VALUE;

        for (Mob m : this.angry2) {
            if (m.isAlive() && !m.isRemoved() && m.level() == who.level() && m.distanceTo(who) < nearest) {
                nearest = m.distanceTo(who);
                nearest2 = m;
            }
        }

        if (nearest2 == null) {
            return "";
        } else if (this.pause && this.guards != null) {
            return this.guards.getName().getString() + ": спокойный — поглядывает";
        } else {
            String who2 = nearest2.getName().getString() + ": ";
            String cannot = who.whySoNotGuards();
            if (!cannot.isEmpty()) {
                return who2 + "нельзя — " + cannot;
            } else if (Foe.lying(who) || Faint.lying(who)) {
                return who2 + "нельзя — лежит";
            } else if (nearest2.isInvisible()) {
                return who2 + "невидимый";
            } else if (nearest > 32.0) {
                return who2 + "дальше 32";
            } else if (!this.know(nearest2)) {
                return who2 + "не знает — не видел и не слышал 10 с";
            } else {
                return Sights.sawParts2(who, nearest2) ? who2 + "ещё не выбрал" : who2 + "не видно";
            }
        }
    }

    private void choiceWhomGenGuards(BoryaEntity who) {
        Mob best2 = this.guards != null && this.fitGuards(who, this.guards) ? this.guards : null;
        double nearest = best2 != null ? best2.distanceTo(who) - 3.0 : 32.0;

        for (Mob m : this.angry2) {
            if (m != best2 && this.fitGuards(who, m)) {
                double far = m.distanceTo(who);
                if (far < nearest) {
                    nearest = far;
                    best2 = m;
                }
            }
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

    private boolean fitGuards(BoryaEntity who, Mob m) {
        return m.isAlive()
            && !m.isRemoved()
            && !m.isInvisible()
            && m.level() == who.level()
            && m.distanceTo(who) <= 32.0
            && this.know(m)
            && Sights.sawParts2(who, m);
    }

    public Mob guards() {
        return this.guards;
    }

    public void guards2(Mob m) {
        this.guards = m;
    }

    public interface Voice {
        long mcfriend$sounded();
    }

    public interface Goal {
        boolean mcfriend$onPrepPlayer();

        TargetingConditions mcfriend$condition();
    }
}
