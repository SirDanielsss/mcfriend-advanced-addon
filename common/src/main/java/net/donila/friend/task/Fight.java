package net.donila.friend.task;

import net.donila.friend.platform.Platform;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.donila.friend.McFriend;
import net.donila.friend.debug.ActionLog;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.meter.Tiredness;
import net.donila.friend.move.Terrain;
import net.donila.friend.skills.FightProgress;
import net.donila.friend.skills.OpenSkills;
import net.donila.friend.talk.Lines;
import net.donila.friend.talk.Remark;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundAnimatePacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.NeutralMob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.IronGolem;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.AbstractArrow.Pickup;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.levelgen.Heightmap.Types;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public final class Fight implements Task {
    static final int RANK = 56;
    public static boolean always;
    public static final String WITHOUT_BRAWL = "mcfriend.без_драки";
    static final float FIST = 2.0F;
    static final double TOOK_OUT = 2.6;
    static final int HIT_EVERY = 12;
    static final int LEAVING = 8;
    static final double ON_PREP_BORYA = 16.0;
    public static final double ON_PREP_YOU_DAT = 32.0;
    static final double HOLD = 40.0;
    static final int NOT_TOOK_OUT = 200;
    static final int AFTER_THROW = 100;
    static final int HOLD_WITHOUT_GOALS = 30;
    static final int SHIFT_N_GOALS = 20;
    private static final double BOW_NEAREST = 5.0;
    private static final double BOW_FAR = 16.0;
    private static final int BOW_DRAWSTRING = 20;
    private static final int BOW_PAUSE = 10;
    private static final float BOW_SCATTER = 2.0F;
    private static final float BOW_DAMAGE = 3.0F;
    private static final int ASIDE_WITH_TICK = 12;
    private static final int ASIDE_WITH_TICK_ON_PREP_STEP = 4;
    private static final int ASIDE_AFTER = 5;
    private static final double ASIDE_STRAIGHT = 5.0;
    private static final double ASIDE_BEHIND_TICK = 0.28;
    private static final double MOVE_BEHIND_TICK = 2.158;
    private static final double BOW_AHEAD = 0.5;
    private static final double BOW_LOWER_EYE = 0.2;
    private static final double BOUNCE = 8.0;
    private static final int BOUNCE_TICK = 30;
    private static final double CREEPER_DANGEROUS = 6.0;
    private static final double RUN_BEHIND_TICK = 0.28;
    private static final int RUN_UP = 3;
    private static final int PIT_LOOK = 6;
    private static final int PIT_HIGHER = 2;
    private static final double CREEPER_DISCARD = 0.5;
    private long bounceTo;
    private static final double SHIELD_NEARBY = 4.0;
    private static final int NOT_TOWARD_YOU_DAT_AFTER = 40;
    static final int GRAZES_OFF_FROM = 60;
    static final int GRAZES_SCATTER = 40;
    static final int PHRASE_NOT_OFTEN = 300;
    static final int PHRASE_ACROSS_PREP = 10;
    static final int SWITCH = 100;
    static final int SWITCH_BEHIND_BACK_N = 20;
    private static final Map<UUID, BoryaEntity> BORYA_BEAT = new ConcurrentHashMap<>();
    private static final Map<UUID, Float> YOUR_DAMAGE = new ConcurrentHashMap<>();
    private final Map<UUID, Float> myDamage = new HashMap<>();
    private final Set<UUID> broken = new HashSet<>();
    private final Set<String> groupBroken = new HashSet<>();
    private UUID bounceWillSayAboutIt;
    private UUID shieldWillSayAboutIt;
    private boolean creeperDashed;
    private static final Map<UUID, Long> CREEPER_BRAWL = new ConcurrentHashMap<>();
    private final Map<UUID, AbstractArrow> fliesBorya = new HashMap<>();
    public static final int RARELY = 3;
    private Mob goals2;
    private boolean beat;
    private boolean ended;
    private long withBeatIn = -1L;
    private long drawstringWith;
    private long readyIn;
    private long sentOffIn = -4611686018427387904L;
    private BlockPos whereTo;
    private BlockPos bounceWhereTo;
    private long bounceIn = -4611686018427387904L;
    private long asideTo = -4611686018427387904L;
    private int asideSides = 1;
    private int leaving;
    private long tookOutWith = -1L;
    private long notTakeTo = -4611686018427387904L;
    private long phraseIn = -4611686018427387904L;
    private long phraseBrawlIn = -1L;
    private double harder = Double.MAX_VALUE;
    private boolean fromBehindBackN;
    private long runBehindBackNWith = -1L;
    private long withoutGoalsWith = -1L;
    private long grazesIn = -1L;
    private LivingEntity onPrepWhomGen;
    private long againKeyIn = -4611686018427387904L;
    private long shiftNGoalsIn = -4611686018427387904L;
    private int hit2;
    private boolean toDeaths;
    static final double FIGHTS_OFF_NEAREST = 8.0;
    private static final double PAST_NEARBY = 2.5;
    private static final double CROWD_COUNTS = 8.0;
    private static final double CROWD_HOLD = 2.0;
    private static final double CROWD_MOVED = 0.02;
    private static final int CROWD_WAIT = 60;
    private long crowdWaitWith = -1L;
    private static final double AHEAD_CORNER = 70.0;
    private static final double AHEAD_COUNTS = 10.0;
    private static final double AHEAD_BEHIND_SHIELD = 2.5;
    private static final int AHEAD_TICK = 60;
    private long aheadWith = -1L;
    private long aheadNotTo = -4611686018427387904L;
    private static final double TOOK_OUT_WITH_TOP = 3.0;
    private static final double JUMP_STOCK = 0.15;
    private static final int MISS_WITHOUT_JUMP = 20;
    private static final float IN_JUMP = 1.5F;
    private static final int JUMP_TICK = 16;
    private static final int JUMP_TO_DESCENT = 6;
    private static final int JUMP_TO_GROUND = 12;
    private long jumpIn = -1L;
    private long withoutJumpTo = -4611686018427387904L;
    private BlockPos jumpOnPrep = BlockPos.ZERO;
    static final int EXPERIENCE_GOLEM = 5;

    private void alongBeat(Mob m) {
        this.broken.add(m.getUUID());
        this.groupBroken.add(Enemies.group(m));
    }

    private void forgetsBroken() {
        this.broken.clear();
        this.groupBroken.clear();
    }

    public static boolean waitBlast(Entity who2, long whenName) {
        Long wasThere = who2 == null ? null : CREEPER_BRAWL.get(who2.getUUID());
        return wasThere != null && whenName - wasThere <= 100L;
    }

    boolean toDeaths() {
        return this.toDeaths;
    }

    public static void register() {
        Platform.get().events().livingDamaged((who2, fromWhere, base, howMany, block) -> {
            if (who2 instanceof Mob && fromWhere.getEntity() instanceof Player) {
                if (YOUR_DAMAGE.size() > 256) {
                    YOUR_DAMAGE.clear();
                }

                YOUR_DAMAGE.merge(who2.getUUID(), howMany, Float::sum);
            }
        });
        Platform.get().events().livingDeath((who2, fromWhere) -> {
            if (who2 instanceof Mob m) {
                BoryaEntity borya = BORYA_BEAT.remove(m.getUUID());
                YOUR_DAMAGE.remove(m.getUUID());
                if (borya != null && borya.isAlive()) {
                    experience(borya, m);
                }
            }
        });
    }

    private static void experience(BoryaEntity who, Mob m) {
        int weight = m instanceof IronGolem ? 5 : (int)Math.min(Confidence.weight(m, Gear.netheriteAll(who)), 50.0);
        int levelN = FightProgress.addExperience(weight);
        McFriend.LOGGER
            .info(
                "Боря: опыт боя +{} за {}, теперь {}/{}, уровень {}",
                new Object[]{weight, m.getName().getString(), FightProgress.experience(), FightProgress.needExperience(), FightProgress.levelN()}
            );
        if (levelN > 0 && who.level() instanceof ServerLevel world3) {
            world3.sendParticles(ParticleTypes.HAPPY_VILLAGER, who.getX(), who.getY() + 1.0, who.getZ(), 40, 0.5, 0.9, 0.5, 0.05);
            who.showLevelN();

            for (Player player : world3.players()) {
                if (player.distanceTo(who) <= 32.0) {
                    player.displayClientMessage(Component.translatable("mcfriend.fight.level", new Object[]{levelN}), true);
                    player.playNotifySound(SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 1.0F, 1.0F);
                    player.playNotifySound((SoundEvent)SoundEvents.NOTE_BLOCK_BELL.value(), SoundSource.PLAYERS, 0.8F, 1.0F);
                    player.displayClientMessage(
                        Component.translatable("mcfriend.fight.level_chat", new Object[]{levelN, Component.keybind("key.mcfriend.skills")}).withStyle(ChatFormatting.GREEN),
                        false
                    );
                }
            }
        }
    }

    @Override
    public String name() {
        return "дерётся";
    }

    @Override
    public int rank() {
        return 56;
    }

    @Override
    public String doing() {
        return this.goals2 == null ? "" : this.goals2.getName().getString();
    }

    private static boolean onPrepHimOnTheWayThere(BoryaEntity who) {
        Mob m = who.enemy().aim(who);
        return m == null || !(m.distanceTo(who) <= 8.0) && who.hurtTime <= 0 ? who.hurtTime > 0 && who.getLastHurtByMob() instanceof Enemy : true;
    }

    @Override
    public boolean claims(BoryaEntity who) {
        if (this.fromBehindBackN && !(who.tasks().current() instanceof Fight) && angryNo(who)) {
            this.fromBehindBackN = false;
            this.runBehindBackNWith = -1L;
            this.harder = Double.MAX_VALUE;
            this.forgetsBroken();
        }

        if (!this.fromBehindBackN && Foe.runTowardYou(who)) {
            this.fromBehindBackN = true;
            this.runBehindBackNWith = who.level().getGameTime();
        }

        this.countsBehindBackN(who);
        boolean driven = Foe.driven(who);
        if ((always || OpenSkills.fight())
            && !who.getTags().contains("mcfriend.без_драки")
            && who.isAlive()
            && !who.perished()
            && !who.isSleeping()
            && !who.ordered()
            && (driven || !Tiredness.tired(who) && who.level().getGameTime() >= this.notTakeTo && (!who.inPathHome() || onPrepHimOnTheWayThere(who)))
            && who.burrowOpens().isEmpty()) {
            if (who.tasks().current() instanceof Foe foe && foe.sheltered()) {
                return false;
            } else {
                Mob m = this.whomGen(who);
                if (m != null && driven) {
                    McFriend.LOGGER.info("Боря: ни убежать, ни зарыться — дерусь до конца");
                    this.toDeaths = true;
                    return true;
                }

                boolean isTaken = m != null && Foe.mayInBrawl(who, m) && Confidence.canManage(who, m) && !woundedOnPrepYouDat(who, m);
                if (!isTaken && m != null && this.goals2 != null && who.level().getGameTime() - this.withBeatIn <= 1L) {
                    this.throwName(who, this.goals2, true);
                }

                return isTaken;
            }
        } else {
            return false;
        }
    }

    private void countsBehindBackN(BoryaEntity who) {
        if (this.runBehindBackNWith >= 0L) {
            long now2 = who.level().getGameTime();
            if (Foe.behindBackN(who)) {
                this.runBehindBackNWith = -1L;
                this.notTakeTo = now2 + 100L;
            } else if (Foe.runTowardYou(who)) {
                this.notTakeTo = now2 + 100L;
            } else if (now2 - this.runBehindBackNWith > 40L) {
                this.runBehindBackNWith = -1L;
            }
        }
    }

    static boolean willTake(BoryaEntity who, Mob m) {
        return (always || OpenSkills.fight())
            && !who.getTags().contains("mcfriend.без_драки")
            && who.isAlive()
            && !who.perished()
            && !who.isSleeping()
            && !who.ordered()
            && !Tiredness.tired(who)
            && who.burrowOpens().isEmpty()
            && Confidence.canManage(who, m)
            && !woundedOnPrepYouDat(who, m)
            && !who.inPathHome();
    }

    private static boolean woundedOnPrepYouDat(BoryaEntity who, Mob m) {
        return who.wounded() && Threat.onPrepWhomGen(m) instanceof Player && Confidence.close(m);
    }

    private Mob whomGen(BoryaEntity who) {
        Mob target = fightTarget(who);
        return IntegrationWorld.dangerous(target)
            || target != null && net.donila.friend.module.ZombieAwarenessModule.retreat(who, target) ? null : target;
    }

    private Mob fightTarget(BoryaEntity who) {
        Enemies enemy = who.enemy();
        if (this.goals2 != null && this.goals2.isAlive() && this.goals2.level() == who.level() && this.goals2.distanceTo(who) <= 40.0) {
            long now2 = who.level().getGameTime();
            Mob nearest = this.nearestGoals(who, enemy, now2);
            if (nearest != null) {
                return nearest;
            }

            if (this.beat || Threat.onPrepWhomGen(this.goals2) != null) {
                this.withoutGoalsWith = -1L;
                return this.goals2;
            }

            if (this.withoutGoalsWith < 0L) {
                this.withoutGoalsWith = now2;
            }

            if (now2 - this.withoutGoalsWith <= 30L) {
                return this.goals2;
            }
        }

        Mob onPrepBorya2 = enemy.aim(who);
        if (onPrepBorya2 != null && onPrepBorya2.distanceTo(who) <= 16.0 && (this.beat || enemy.saw2(onPrepBorya2) || onPrepBorya2.distanceTo(who) < 4.0)) {
            return onPrepBorya2;
        }

        if (who.inPathHome() && who.hurtTime > 0 && who.getLastHurtByMob() instanceof Mob hit && Enemies.angry(hit) && hit.distanceTo(who) <= 16.0) {
            return hit;
        }

        Mob pinged = net.donila.friend.module.pingwheel.PingWheelModule.hostileTarget(who);
        if (pinged != null && willTake(who, pinged)) return pinged;

        Player you = who.level().getNearestPlayer(who, 32.0);
        if (you != null && !you.isSpectator()) {
            Mob onPrepYouDat = enemy.onPrepYouDat(you);
            if (onPrepYouDat == null || !this.beat && !enemy.saw2(onPrepYouDat)) {
                return you.getLastHurtMob() instanceof Mob beat
                        && beat.isAlive()
                        && Enemies.angry(beat)
                        && enemy.saw2(beat)
                        && you.tickCount - you.getLastHurtMobTimestamp() <= 60
                    ? beat
                    : null;
            } else {
                return onPrepYouDat;
            }
        } else {
            return null;
        }
    }

    private Mob nearestGoals(BoryaEntity who, Enemies enemy, long now2) {
        if (now2 - this.shiftNGoalsIn < 20L) {
            return null;
        } else {
            Mob onPrepBorya2 = enemy.aim(who);
            if (onPrepBorya2 != null && onPrepBorya2 != this.goals2 && !(onPrepBorya2.distanceTo(who) > 16.0) && (this.beat || enemy.saw2(onPrepBorya2) || onPrepBorya2.distanceTo(who) < 4.0)) {
                return onPrepBorya2.distanceTo(who) < this.goals2.distanceTo(who) ? onPrepBorya2 : null;
            } else {
                return null;
            }
        }
    }

    @Override
    public void begin(BoryaEntity who) {
        this.ended = false;
        this.leaving = 0;
        this.whereTo = null;
        this.tookOutWith = -1L;
        boolean fresh = !this.beat && !this.fromBehindBackN;
        if (fresh) {
            this.harder = Double.MAX_VALUE;
            this.forgetsBroken();
        }

        who.fightHim(true);
        who.withoutShovel(true);
        Mob m = this.whomGen(who);
        if (m == null) {
            this.ended = true;
        } else {
            if (fresh) {
                who.gear().tookOutSword(who, m);
            } else {
                who.gear().returnSword(who, m);
            }

            long now2 = who.level().getGameTime();
            if (m != this.goals2) {
                this.withNew(who, m);
            }

            if (!this.fromBehindBackN && now2 - this.phraseIn >= 300L) {
                this.phraseBrawlIn = now2 + 10L;
            }
        }
    }

    private void beforeBrawl(BoryaEntity who, Mob m, long now2) {
        if (this.phraseBrawlIn >= 0L && now2 >= this.phraseBrawlIn) {
            this.phraseBrawlIn = -1L;
            if (!this.beat) {
                this.phraseIn = now2;
                boolean onPrepYouDat = Threat.onPrepWhomGen(m) instanceof Player;
                McFriend.LOGGER
                    .info(
                        "Боря: дерусь — {} в {} бл, {}, сумма {} из {}",
                        new Object[]{
                            m.getName().getString(),
                            String.format(Locale.ROOT, "%.1f", m.distanceTo(who)),
                            onPrepYouDat ? "на тебе, помогаю" : "на мне",
                            String.format(Locale.ROOT, "%.1f", Confidence.sum(who, m)),
                            String.format(Locale.ROOT, "%.1f", Confidence.stock(who))
                        }
                    );
                if (onPrepYouDat) {
                    this.help(who, m);
                } else {
                    Remark.say2(who, Lines.FIGHT_FIGHT_HIM, this, Confidence.mark2(who, m));
                }
            }
        }
    }

    private void help(BoryaEntity who, Mob m) {
        Set<String> mark2 = Confidence.mark2(who, m);
        List<String> moreExact = new ArrayList<>();
        if (mark2.contains("много")) {
            moreExact.add("много");
        }

        for (String landmark : Enemies.LANDMARK) {
            if (mark2.contains(landmark)) {
                moreExact.add(landmark);
            }
        }

        String group = Enemies.group(m);
        if (!group.isEmpty()) {
            moreExact.add(group);
        }

        for (String mark : moreExact) {
            if (Lines.withMark2(Lines.FIGHT_HELP, mark)) {
                Remark.say2(who, Lines.FIGHT_HELP, this, mark2, Set.of(mark));
                return;
            }
        }

        Set<String> sharedValues = new HashSet<>(mark2);
        sharedValues.removeAll(Enemies.GROUP);
        sharedValues.removeAll(Enemies.LANDMARK);
        sharedValues.remove("много");
        Remark.say2(who, Lines.FIGHT_HELP, this, sharedValues);
    }

    static float strengthHunt(BoryaEntity who, Mob m) {
        double sum = Confidence.sum(who, m);
        return sum <= 0.0 ? 1.0F : (float)Mth.clamp(Confidence.stock(who, Confidence.arrowOnAccount(who, m), m) / sum - 1.0, 0.0, 1.0);
    }

    static boolean beat2(BoryaEntity who, Mob m) {
        return who.tasks().current() instanceof Fight brawl && brawl.goals2 == m;
    }

    private void withNew(BoryaEntity who, Mob m) {
        this.goals2 = m;
        this.shiftNGoalsIn = who.level().getGameTime();
        who.eyes().guards2(m);
        this.withoutGoalsWith = -1L;
        this.onPrepWhomGen = Threat.onPrepWhomGen(m);
        this.againKeyIn = -4611686018427387904L;
        who.enemy().noticed(m);
    }

    @Override
    public void tick(BoryaEntity who) {
        if (!this.ended) {
            long tick = who.level().getGameTime();
            if (this.goals2 instanceof Creeper creeper) {
                if (!creeper.isAlive() && creeper.getHealth() > 0.0F && !this.creeperDashed) {
                    this.dashed(who, creeper, tick);
                } else if (creeper.isAlive()) {
                    CREEPER_BRAWL.put(creeper.getUUID(), tick);
                }
            }

            if (tick % 200L == 0L) {
                CREEPER_BRAWL.values().removeIf(whenName -> tick - whenName > 200L);
            }

            this.past(who);
            Mob m = this.whomGen(who);
            if (m == null) {
                this.victory(who);
            } else if (this.toDeaths || Confidence.canManage(who, m) && !Tiredness.tired(who) && !woundedOnPrepYouDat(who, m)) {
                if (m != this.goals2) {
                    this.withNew(who, m);
                }

                long now2 = who.level().getGameTime();
                if (this.jumpIn >= 0L && who.onGround() && now2 - this.jumpIn > 2L) {
                    this.jumpIn = -1L;
                    this.withoutJumpTo = now2 + 20L;
                }

                who.huntStrength(strengthHunt(who, m));
                who.eyes().fight(17);
                this.beforeBrawl(who, m, now2);
                this.harder = Math.min(this.harder, Confidence.strength(who, m));
                who.gear().fightHim(who);
                this.enemy(who, m, now2);
                who.eyes().look2(m);
                who.enemy().guards2(m);
                Lines.Phrase phrase = who.bubble().phraseNow();
                if (phrase != null && phrase.backsAway() && who.bubble().my(this) && m instanceof Creeper && Enemies.hisses(m) && who.distanceTo(m) < 6.0) {
                    McFriend.LOGGER.info("Боря: крипер зашипел — «{}» обрываю", phrase.text());
                    who.bubble().fallSilent();
                    phrase = null;
                }

                if (phrase != null && phrase.backsAway() && who.bubble().my(this)) {
                    if (who.getRoute() != null && !who.getRoute().moves().isEmpty()) {
                        who.stop();
                    }

                    Fear.stepBack(who, m);
                } else {
                    double far = this.jumpIn >= 0L && !who.onGround() ? alongGround(who, m) : who.distanceTo(m);
                    if (CombatIntegrations.avoidSwing(who) || CombatIntegrations.dodge(who, m)) return;
                    if (TaczCombat.attack(who, m, now2)) return;
                    if (!this.bow(who, m, far, now2)) {
                        if (!(m instanceof Creeper creeper && this.withCreeper(who, creeper, far, now2))) {
                            if (!this.dodges(who, m, now2)) {
                                if (!this.holdAhead(who, m, now2)) {
                                    if (!this.inCrowd(who, m, far, now2)) {
                                        double meleeReach = CombatIntegrations.reach(who, this.jumpIn >= 0L && !who.onGround() ? 3.0 : 2.6);
                                        if (far <= meleeReach && who.hasLineOfSight(m)) {
                                            this.tookOutWith = -1L;
                                            if (who.getRoute() != null && !who.getRoute().moves().isEmpty()) {
                                                who.stop();
                                            }

                                            this.whereTo = null;
                                            if (!this.grazes(who, m, now2)) {
                                                if (crossbow(m)
                                                    && (aimed(m) || flies(who, m))
                                                    && onPrepBorya2(who, m)
                                                    && Gear.canShield(who)
                                                    && who.gear().tookOutShield(who)) {
                                                    who.liftsShield();
                                                } else if (this.jumpIn < 0L || !this.inJump(who, m, now2)) {
                                                    if (now2 < this.readyIn - 6L || !this.jump(who, m, now2)) {
                                                        if (now2 >= this.readyIn) {
                                                            who.lowerItShield();
                                                            this.hit(who, m, now2, falls(who));
                                                        } else {
                                                            if (Gear.canShield(who) && onPrepBorya2(who, m) && who.gear().tookOutShield(who)) {
                                                                who.liftsShield();
                                                            } else {
                                                                who.lowerItShield();
                                                            }

                                                            if (this.leaving > 0) {
                                                                this.leaving--;
                                                                Fear.stepBack(who, m);
                                                            }
                                                        }
                                                    }
                                                }
                                            }
                                        } else if (this.jumpIn >= 0L
                                            || m instanceof Creeper
                                            || now2 < this.readyIn - 6L
                                            || !who.hasLineOfSight(m)
                                            || !this.jump(who, m, now2)) {
                                            this.alongWillReach(who, m, now2);
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            } else {
                this.throwName(who, m, false);
            }
        }
    }

    private boolean bow(BoryaEntity who, Mob m, double far, long now2) {
        boolean dashed = m instanceof Creeper && Enemies.hisses(m) && far < 6.0;
        if (!(far < 5.0) && !(far > 16.0) && !dashed && Gear.canBow(who) && who.hasLineOfSight(m) && !onPrepLine(who, m)) {
            who.gear().tookOutBow(who);
            if (who.getRoute() != null && !who.getRoute().moves().isEmpty()) {
                who.stop();
            }

            this.whereTo = null;
            this.tookOutWith = -1L;
            if ((aimed(m) || flies(who, m)) && onPrepBorya2(who, m) && Gear.canShield(who) && who.gear().tookOutShield(who)) {
                who.liftsShield();
                return true;
            }

            who.lowerItShield();
            if (!who.isUsingItem()) {
                if (now2 >= this.readyIn && !who.gear().bowOnlyTake(who)) {
                    who.startUsingItem(InteractionHand.MAIN_HAND);
                    this.drawstringWith = now2;
                }
            } else if (now2 - this.drawstringWith >= 20L) {
                this.shot(who, m, now2);
            }

            return true;
        } else {
            if (who.isUsingItem() && who.getUseItem().is(Items.BOW)) {
                who.stopUsingItem();
            }

            who.gear().byTakeBow(who, m);
            return false;
        }
    }

    private boolean withCreeper(BoryaEntity who, Creeper creeper, double far, long now2) {
        if (far <= 2.6 && now2 >= this.readyIn && now2 >= this.bounceTo && who.hasLineOfSight(creeper)) {
            who.lowerItShield();
            return false;
        }

        if (Enemies.hisses(creeper) && far < 6.0) {
            if (!willManage(who, creeper) && Gear.canShield(who) && who.gear().tookOutShield(who)) {
                if (who.getRoute() != null && !who.getRoute().moves().isEmpty()) {
                    who.stop();
                }

                Fear.body(who, creeper);
                who.liftsShield();
                if (!creeper.getUUID().equals(this.shieldWillSayAboutIt)) {
                    this.shieldWillSayAboutIt = creeper.getUUID();
                    Remark.say2(who, Lines.FIGHT_CREEPER_SHIELD, this);
                }

                return true;
            } else {
                who.lowerItShield();
                this.bounce(who, creeper, now2);
                this.bounceSay(who, creeper);
                return true;
            }
        } else if (now2 < this.bounceTo) {
            who.lowerItShield();
            this.bounce(who, creeper, now2);
            if (Enemies.hisses(creeper)) {
                this.bounceSay(who, creeper);
            }

            return true;
        } else {
            return false;
        }
    }

    private void bounceSay(BoryaEntity who, Creeper creeper) {
        if (!creeper.getUUID().equals(this.bounceWillSayAboutIt)) {
            this.bounceWillSayAboutIt = creeper.getUUID();
            Remark.say2(who, Lines.FIGHT_CREEPER_BOUNCE, this);
        }
    }

    private void dashed(BoryaEntity who, Creeper creeper, long now2) {
        this.creeperDashed = true;
        boolean grazed = now2 - who.blastIn() <= 5L;
        McFriend.LOGGER.info("Боря: крипер рванул, {}", grazed ? "задело" : "цел");
        Remark.say2(who, grazed ? Lines.FIGHT_CREEPER_GRAZES : Lines.FIGHT_CREEPER_WHOLE, this);
    }

    public static void dashedGrazes(BoryaEntity who) {
        McFriend.LOGGER.info("Боря: крипер рванул, задело");
        Remark.say2(who, Lines.FIGHT_CREEPER_GRAZES, null);
    }

    private void past(BoryaEntity who) {
        Vec3 torso = who.position().add(0.0, who.getBbHeight() * 0.5, 0.0);

        for (AbstractArrow arrow : who.level()
            .getEntitiesOfClass(
                AbstractArrow.class, who.getBoundingBox().inflate(24.0), with -> with.isAlive() && with.getOwner() instanceof Mob m && Enemies.angry(m)
            )) {
            Vec3 speed = arrow.getDeltaMovement();
            if (speed.lengthSqr() > 0.25 && speed.dot(torso.subtract(arrow.position())) > 0.0) {
                this.fliesBorya.putIfAbsent(arrow.getUUID(), arrow);
            }
        }

        Iterator<AbstractArrow> i2 = this.fliesBorya.values().iterator();

        while (i2.hasNext()) {
            AbstractArrow arrow = i2.next();
            Vec3 speed = arrow.getDeltaMovement();
            boolean flies = arrow.isAlive() && speed.lengthSqr() > 0.25 && speed.dot(torso.subtract(arrow.position())) > 0.0;
            if (!flies) {
                i2.remove();
                if (arrow.isAlive() && arrow.position().distanceTo(torso) <= 2.5 && !who.arrowHitIt(arrow.getUUID()) && who.getRandom().nextInt(3) == 0) {
                    McFriend.LOGGER.info("Боря: стрела мимо");
                    Remark.say2(who, Lines.FIGHT_PAST, this);
                }
            }
        }
    }

    private void bounce(BoryaEntity who, Mob offFrom, long now2) {
        BlockPos goals2 = who.goalsMove();
        boolean run2ThereTo = this.bounceWhereTo != null && this.bounceWhereTo.equals(goals2) && (who.searchRoad() || !who.getRoute().isEmpty());
        if (!run2ThereTo || !(goals2.distSqr(offFrom.blockPosition()) > who.blockPosition().distSqr(offFrom.blockPosition()))) {
            if (this.bounceWhereTo == null || now2 - this.bounceIn >= 10L) {
                this.whereTo = Foe.awayOffFrom(who, offFrom, 8.0, 0);
                if (this.whereTo == null) {
                    double awayX = who.getX() - offFrom.getX();
                    double awayZ = who.getZ() - offFrom.getZ();
                    double far = Math.max(0.01, Math.hypot(awayX, awayZ));
                    int x = Mth.floor(who.getX() + awayX / far * 8.0);
                    int z = Mth.floor(who.getZ() + awayZ / far * 8.0);
                    this.whereTo = new BlockPos(x, who.level().getHeight(Types.MOTION_BLOCKING_NO_LEAVES, x, z), z);
                }

                this.sentOffIn = now2;
                this.bounceIn = now2;
                who.hurry(true);
                who.sendTo(this.whereTo);
                this.bounceWhereTo = who.goalsMove();
                ActionLog.bounce(who, offFrom, this.whereTo);
            }
        }
    }

    private static boolean aimed(Mob m) {
        if (!Enemies.arrow2(m)) {
            return false;
        } else {
            return crossbow(m) ? charged(m) : m.isUsingItem() && m.getTicksUsingItem() >= 6;
        }
    }

    static boolean crossbow(Mob m) {
        return m.getMainHandItem().getItem() instanceof CrossbowItem || m.getOffhandItem().getItem() instanceof CrossbowItem;
    }

    static boolean charged(Mob m) {
        return CrossbowItem.isCharged(m.getMainHandItem()) || CrossbowItem.isCharged(m.getOffhandItem());
    }

    private static boolean onPrepBorya2(BoryaEntity who, Mob m) {
        return Threat.onPrepWhomGen(m) == who;
    }

    private static boolean flies(BoryaEntity who, Mob arrow2) {
        Vec3 torso = who.position().add(0.0, who.getBbHeight() * 0.5, 0.0);

        for (AbstractArrow arrow : who.level()
            .getEntitiesOfClass(AbstractArrow.class, who.getBoundingBox().inflate(24.0), with -> with.isAlive() && with.getOwner() == arrow2)) {
            Vec3 speed = arrow.getDeltaMovement();
            if (speed.lengthSqr() > 0.25 && speed.dot(torso.subtract(arrow.position())) > 0.0) {
                return true;
            }
        }

        return false;
    }

    static boolean willManage(BoryaEntity who, Creeper creeper) {
        return willManage(who, creeper, 0);
    }

    private static boolean willManage(BoryaEntity who, Creeper creeper, int later) {
        if (inPit(who, creeper)) {
            return false;
        }

        double must = 6.0 - who.distanceTo(creeper);
        if (must <= 0.0) {
            return true;
        }

        double remained = 30.0 - creeper.getSwelling(1.0F) * 28.0;
        return later + 3 + must / 0.28 < remained;
    }

    static boolean inPit(BoryaEntity who, Mob offFrom) {
        double dx = who.getX() - offFrom.getX();
        double dz = who.getZ() - offFrom.getZ();
        double far = Math.max(0.01, Math.hypot(dx, dz));
        int feet = who.getBlockY();

        for (int step2 = 1; step2 <= 6; step2++) {
            int x = Mth.floor(who.getX() + dx / far * step2);
            int z = Mth.floor(who.getZ() + dz / far * step2);
            BlockPos ground = Spots.ground(who.level(), x, z, feet, 3, 4, who.getBbHeight());
            if (ground == null || ground.getY() - feet >= 2) {
                return true;
            }
        }

        return false;
    }

    private boolean dodges(BoryaEntity who, Mob m, long now2) {
        if (Enemies.arrow2(m) && !Gear.canShield(who) && onPrepBorya2(who, m)) {
            double kx = m.getX() - who.getX();
            double towardZ = m.getZ() - who.getZ();
            double far = Math.max(0.01, Math.hypot(kx, towardZ));
            float faceSkin = (float)(Mth.atan2(towardZ, kx) * 180.0F / (float)Math.PI) - 90.0F;
            float AHEAD = (float)Mth.clamp((far - 5.0) / 4.0, -0.5, 1.0);
            boolean crossbowCharged = crossbow(m) && charged(m);
            if (crossbowCharged || m.isUsingItem() && m.getUseItem().is(Items.BOW) && m.getTicksUsingItem() >= 4) {
                boolean began = now2 <= this.asideTo;
                if (!began) {
                    int sides = -this.asideSides;
                    Fight.Side thereTo = side(who, faceSkin, AHEAD, sides);
                    Fight.Side back = side(who, faceSkin, AHEAD, -sides);
                    if (thereTo == Fight.Side.CANNOT || thereTo == Fight.Side.STAIR && back == Fight.Side.EVENLY) {
                        sides = -sides;
                    }

                    Fight.Side side = side(who, faceSkin, AHEAD, sides);
                    if (side == Fight.Side.STAIR || crossbowCharged || m.getTicksUsingItem() >= 12) {
                        began = true;
                        this.asideSides = sides;
                        ActionLog.aside(
                            who,
                            m,
                            m.getTicksUsingItem(),
                            side == Fight.Side.CANNOT
                                ? "некуда: по бокам стена, яма или вода"
                                : (sides > 0 ? "боком влево" : "боком вправо") + (side == Fight.Side.STAIR ? ", на ступеньку" : "")
                        );
                    }
                }

                if (began) {
                    this.asideTo = now2 + 5L;
                }
            }

            if (now2 > this.asideTo) {
                return false;
            }

            if (side(who, faceSkin, AHEAD, this.asideSides) == Fight.Side.CANNOT) {
                if (side(who, faceSkin, AHEAD, -this.asideSides) == Fight.Side.CANNOT) {
                    return false;
                }

                this.asideSides = -this.asideSides;
            }

            if (who.onGround() && stairAhead(who, faceSkin, AHEAD, this.asideSides)) {
                who.setSprinting(false);
                who.getJumpControl().jump();
            }

            if (who.goalsMove() != null || who.searchRoad()) {
                who.stop();
            }

            this.whereTo = null;
            who.setYRot(faceSkin);
            who.setYBodyRot(faceSkin);
            who.move(AHEAD, this.asideSides, 0.28 / (2.158 * who.getAttributeValue(Attributes.MOVEMENT_SPEED)));
            who.lowerItShield();
            if (far <= 2.6 && now2 >= this.readyIn && who.hasLineOfSight(m)) {
                this.hit(who, m, now2, falls(who));
            }

            return true;
        } else {
            return false;
        }
    }

    private boolean holdAhead(BoryaEntity who, Mob m, long now2) {
        if (Gear.canShield(who) && now2 >= this.aheadNotTo) {
            List<Mob> angry2 = new ArrayList<>();
            Mob nearest2 = null;

            for (Mob z2 : who.enemy().angry2()) {
                if (!Enemies.arrow2(z2) || !crossbow(z2)) {
                    double far = z2.distanceTo(who);
                    if (z2.isAlive() && far <= 10.0 && (onPrepBorya2(who, z2) || far <= 4.0)) {
                        angry2.add(z2);
                        nearest2 = nearest2 != null && !(far < nearest2.distanceTo(who)) ? nearest2 : z2;
                    }
                }
            }

            if (angry2.size() < 2) {
                this.aheadWith = -1L;
                return false;
            }

            double bX = m.getX() - who.getX();
            double bZ = m.getZ() - who.getZ();
            double gd = Math.max(0.01, Math.hypot(bX, bZ));
            double THRESHOLD = Math.cos(Math.toRadians(70.0));
            boolean allFront = true;

            for (Mob z2 : angry2) {
                double x = z2.getX() - who.getX();
                double z = z2.getZ() - who.getZ();
                double d3 = Math.max(0.01, Math.hypot(x, z));
                allFront &= (x * bX + z * bZ) / (d3 * gd) >= THRESHOLD;
            }

            if (allFront) {
                this.aheadWith = -1L;
                return false;
            }

            if (this.aheadWith < 0L) {
                this.aheadWith = now2;
            } else if (now2 - this.aheadWith > 60L) {
                this.aheadWith = -1L;
                this.aheadNotTo = now2 + 60L;
                return false;
            }

            double cx = 0.0;
            double cz = 0.0;

            for (Mob z2 : angry2) {
                cx += z2.getX() / angry2.size();
                cz += z2.getZ() / angry2.size();
            }

            double ux = who.getX() - cx;
            double uz = who.getZ() - cz;
            if (Math.hypot(ux, uz) < 0.5) {
                ux = who.getX() - nearest2.getX();
                uz = who.getZ() - nearest2.getZ();
            }

            double ud = Math.max(0.01, Math.hypot(ux, uz));
            ux /= ud;
            uz /= ud;
            double must = 0.0;

            for (Mob z2 : angry2) {
                double along = (z2.getX() - cx) * ux + (z2.getZ() - cz) * uz;
                double across = Math.abs((z2.getX() - cx) * -uz + (z2.getZ() - cz) * ux);
                must = Math.max(must, along + across / Math.tan(Math.toRadians(60.0)));
            }

            BlockPos thereTo = BlockPos.containing(cx + ux * (must + 1.0), who.getY(), cz + uz * (must + 1.0));
            if (nearest2.distanceTo(who) <= 2.5 && who.gear().tookOutShield(who)) {
                who.liftsShield();
            } else {
                who.lowerItShield();
            }

            if (who.goalsMove() != null || who.searchRoad()) {
                who.stop();
            }

            this.whereTo = null;
            if (!Fear.faceSkinToward(who, m, thereTo)) {
                this.aheadWith = -1L;
                this.aheadNotTo = now2 + 60L;
                return false;
            }

            if (who.distanceTo(m) <= 2.6 && now2 >= this.readyIn && who.hasLineOfSight(m)) {
                who.lowerItShield();
                this.hit(who, m, now2, falls(who));
            }

            return true;
        } else {
            return false;
        }
    }

    private boolean inCrowd(BoryaEntity who, Mob m, double far, long now2) {
        if (m instanceof Creeper) {
            this.crowdWaitWith = -1L;
            return false;
        }

        List<Mob> angry2 = new ArrayList<>();
        Mob nearest2 = null;

        for (Mob z2 : who.enemy().angry2()) {
            if (z2.isAlive() && !(z2 instanceof Creeper) && onPrepBorya2(who, z2) && z2.distanceTo(who) <= 8.0) {
                angry2.add(z2);
                nearest2 = nearest2 != null && !(z2.distanceTo(who) < nearest2.distanceTo(who)) ? nearest2 : z2;
            }
        }

        if (angry2.size() < 2) {
            this.crowdWaitWith = -1L;
            return false;
        }

        if (nearest2.distanceTo(who) < 2.0 && this.offFromCrowd(who, m, angry2, nearest2)) {
            if (who.getRoute() != null && !who.getRoute().moves().isEmpty()) {
                who.stop();
            }

            this.whereTo = null;
            this.crowdWaitWith = -1L;
            if (far <= 2.6 && now2 >= this.readyIn && who.hasLineOfSight(m)) {
                who.lowerItShield();
                this.hit(who, m, now2, falls(who));
            }

            return true;
        } else {
            if (far <= 2.6) {
                this.crowdWaitWith = -1L;
                return false;
            }

            boolean move = false;

            for (Mob z2 : angry2) {
                move |= !z2.isNoAi() && Math.hypot(z2.getX() - z2.xo, z2.getZ() - z2.zo) > 0.02;
            }

            if (!move) {
                this.crowdWaitWith = -1L;
                return false;
            }

            if (this.crowdWaitWith < 0L) {
                this.crowdWaitWith = now2;
            }

            if (now2 - this.crowdWaitWith > 60L) {
                return false;
            }

            if (who.goalsMove() != null || who.searchRoad()) {
                who.stop();
            }

            this.whereTo = null;
            return true;
        }
    }

    private boolean offFromCrowd(BoryaEntity who, Mob m, List<Mob> angry2, Mob nearest2) {
        double cx = 0.0;
        double cz = 0.0;

        for (Mob z2 : angry2) {
            cx += z2.getX() / angry2.size();
            cz += z2.getZ() / angry2.size();
        }

        double ux = who.getX() - cx;
        double uz = who.getZ() - cz;
        if (Math.hypot(ux, uz) < 0.5) {
            ux = who.getX() - nearest2.getX();
            uz = who.getZ() - nearest2.getZ();
        }

        double ud = Math.max(0.01, Math.hypot(ux, uz));
        BlockPos thereTo = BlockPos.containing(who.getX() + ux / ud * 2.0, who.getY(), who.getZ() + uz / ud * 2.0);
        return Fear.faceSkinToward(who, m, thereTo);
    }

    private static Fight.Side side(BoryaEntity who, float faceSkin, float AHEAD, int sides) {
        Fight.Side result = Fight.Side.EVENLY;

        for (int step2 = 1; step2 <= 2; step2++) {
            BlockPos ground = groundAlongMove(who, faceSkin, AHEAD, sides, 0.8 * step2);
            if (ground == null) {
                return Fight.Side.CANNOT;
            }

            if (ground.getY() > who.getBlockY()) {
                BlockPos above = who.blockPosition().above(2);
                if (!Terrain.passable(who.level(), above) || !Terrain.passable(who.level(), above.above())) {
                    return Fight.Side.CANNOT;
                }

                result = Fight.Side.STAIR;
            }
        }

        return result;
    }

    private static boolean stairAhead(BoryaEntity who, float faceSkin, float AHEAD, int sides) {
        BlockPos ground = groundAlongMove(who, faceSkin, AHEAD, sides, 1.4);
        return ground != null && ground.getY() == who.getBlockY() + 1;
    }

    private static BlockPos groundAlongMove(BoryaEntity who, float faceSkin, float AHEAD, int sides, double far) {
        double sin = Mth.sin(faceSkin * (float) (Math.PI / 180.0));
        double cos = Mth.cos(faceSkin * (float) (Math.PI / 180.0));
        double x = sides * cos - AHEAD * sin;
        double z = AHEAD * cos + sides * sin;
        double length = Math.max(0.01, Math.hypot(x, z));
        BlockPos ground = Spots.ground(
            who.level(),
            Mth.floor(who.getX() + x / length * far),
            Mth.floor(who.getZ() + z / length * far),
            who.getBlockY(),
            2,
            1,
            who.getBbHeight()
        );
        return ground != null && !Terrain.burning(who.level(), ground) && !Terrain.burning(who.level(), ground.below()) ? ground : null;
    }

    private static boolean onPrepLine(BoryaEntity who, Mob m) {
        Vec3 offFrom = who.getEyePosition();
        Vec3 to = m.getEyePosition();

        for (Player you : who.level().players()) {
            if (!you.isSpectator() && bothers(you, offFrom, to)) {
                return true;
            }
        }

        for (LivingEntity who2 : who.level()
            .getEntitiesOfClass(
                LivingEntity.class,
                new AABB(offFrom, to).inflate(1.0),
                toward -> toward != who && toward != m && toward.isAlive() && !(toward instanceof Player) && !(toward instanceof Mob mob && Enemies.angry(mob))
            )) {
            if (bothers(who2, offFrom, to)) {
                return true;
            }
        }

        return false;
    }

    private static boolean bothers(LivingEntity who2, Vec3 offFrom, Vec3 to) {
        AABB circle = who2.getBoundingBox().inflate(0.5);
        return circle.contains(offFrom) || circle.clip(offFrom, to).isPresent();
    }

    private void shot(BoryaEntity who, Mob m, long now2) {
        who.stopUsingItem();
        this.readyIn = now2 + 10L;
        ItemStack BOW = who.getMainHandItem();
        AbstractArrow arrow = ProjectileUtil.getMobArrow(who, new ItemStack(Items.ARROW), 1.0F, BOW);
        arrow.pickup = Gear.endless(BOW) ? Pickup.CREATIVE_ONLY : Pickup.ALLOWED;
        double whereToX = m.getX() - who.getX();
        double whereToZ = m.getZ() - who.getZ();
        double inFar = Math.max(0.01, Math.hypot(whereToX, whereToZ));
        arrow.moveTo(who.getX() + whereToX / inFar * 0.5, who.getEyeY() - 0.2, who.getZ() + whereToZ / inFar * 0.5);
        whereToX = m.getX() - arrow.getX();
        whereToZ = m.getZ() - arrow.getZ();
        arrow.shoot(whereToX, m.getY(0.3333) - arrow.getY() + Math.hypot(whereToX, whereToZ) * 0.2, whereToZ, 1.6F, 2.0F);
        who.playSound(SoundEvents.ARROW_SHOOT, 1.0F, 1.0F / (who.getRandom().nextFloat() * 0.4F + 0.8F));
        who.level().addFreshEntity(arrow);
        Gear.minusArrow(who, BOW);
        BOW.hurtAndBreak(1, who, EquipmentSlot.MAINHAND);
        if (who.getMainHandItem().isEmpty()) {
            McFriend.LOGGER.info("Боря: лук сломался");
            Remark.say2(who, Lines.FIGHT_BROKE, this, Set.of("лук"));
        } else if (!Gear.existsArrow(who)) {
            McFriend.LOGGER.info("Боря: стрелы кончились");
            Remark.say2(who, Lines.FIGHT_ARROW_NO, this);
        }

        BORYA_BEAT.put(m.getUUID(), who);
        this.alongBeat(m);
        this.myDamage.merge(m.getUUID(), 3.0F, Float::sum);
        this.beat = true;
        this.hit2++;
    }

    private void alongWillReach(BoryaEntity who, Mob m, long now2) {
        if (this.tookOutWith < 0L) {
            this.tookOutWith = now2;
        }

        if (now2 - this.tookOutWith > 200L) {
            McFriend.LOGGER.info("Боря: драка — {} не достать, бросаю", m.getName().getString());
            this.notTakeTo = now2 + 100L;
            this.ended = true;
        } else {
            BlockPos there2 = m.blockPosition();
            boolean arrow2 = Enemies.arrow2(m);
            boolean onPrepHim = onPrepBorya2(who, m);
            boolean shield = arrow2 && Gear.canShield(who);
            if (shield && onPrepHim && (aimed(m) || flies(who, m)) && who.gear().tookOutShield(who)) {
                who.liftsShield();
            } else if (!arrow2 && onPrepHim && who.distanceTo(m) <= 4.0 && Gear.canShield(who) && who.gear().tookOutShield(who)) {
                who.liftsShield();
            } else {
                who.lowerItShield();
            }

            boolean droveOff = this.whereTo == null || there2.distSqr(this.whereTo) > 2.25;
            if (droveOff && now2 - this.sentOffIn >= 10L) {
                this.sentOffIn = now2;
                this.whereTo = there2;
                who.hurry(true);
                who.caughtUp(who.distanceTo(m) > 6.0);
                who.sendTo(there2);
            }
        }
    }

    private boolean jump(BoryaEntity who, Mob m, long now2) {
        if (Gear.canJump(who) && now2 >= this.withoutJumpTo && who.onGround() && !who.isInWater() && !who.isInLava() && !who.onClimbable()) {
            if (m instanceof Creeper creeper && Enemies.hisses(creeper) && !willManage(who, creeper, 12)) {
                return false;
            } else {
                double went = wentTowardShore(who, m);
                if (!(alongGround(who, m) - went * 6.0 > 2.6) && !tookOut(who, m, stepTowardShore(who, m, went))) {
                    for (Mob z2 : who.enemy().angry2()) {
                        if (z2 != m && z2.isAlive() && onPrepBorya2(who, z2) && tookOut(who, z2, stepTowardShore(who, z2, wentTowardShore(who, z2)))) {
                            return false;
                        }
                    }

                    BlockPos above = who.blockPosition().above(2);
                    if (Terrain.passable(who.level(), above) && Terrain.passable(who.level(), above.above())) {
                        who.setSprinting(false);
                        who.setDeltaMovement(0.0, who.getDeltaMovement().y, 0.0);
                        this.leaving = 0;
                        who.getJumpControl().jump();
                        this.jumpIn = now2;
                        this.jumpOnPrep = who.blockPosition();
                        return true;
                    } else {
                        return false;
                    }
                } else {
                    return false;
                }
            }
        } else {
            return false;
        }
    }

    private static boolean falls(BoryaEntity who) {
        return Gear.canJump(who) && !who.onGround() && who.getDeltaMovement().y < 0.0 && !who.isInWater() && !who.onClimbable();
    }

    private boolean inJump(BoryaEntity who, Mob m, long now2) {
        if (who.onGround()) {
            return now2 - this.jumpIn <= 2L;
        }

        if (now2 - this.jumpIn > 16L) {
            this.jumpIn = -1L;
            return false;
        }

        if (now2 >= this.readyIn && who.getDeltaMovement().y < 0.0 && alongGround(who, m) <= 3.0 && who.hasLineOfSight(m)) {
            who.lowerItShield();
            this.jumpIn = -1L;
            this.hit(who, m, now2, true);
            Fear.backInJump(who, m, this.jumpOnPrep);
        }

        return true;
    }

    private static double wentTowardShore(BoryaEntity who, Mob m) {
        double dx = who.getX() - m.getX();
        double dz = who.getZ() - m.getZ();
        double far = Math.max(0.01, Math.hypot(dx, dz));
        return ((m.getX() - m.xo) * dx + (m.getZ() - m.zo) * dz) / far;
    }

    private static double stepTowardShore(BoryaEntity who, Mob m, double went) {
        if (!m.isNoAi() && Threat.onPrepWhomGen(m) == who) {
            double speed = m.getAttributeValue(Attributes.MOVEMENT_SPEED);
            return Math.max(went, 2.158 * speed * speed);
        } else {
            return went;
        }
    }

    private static boolean tookOut(BoryaEntity who, Mob m, double step2) {
        double dx = who.getX() - m.getX();
        double dz = who.getZ() - m.getZ();
        double far = Math.max(0.01, Math.hypot(dx, dz));
        double shift = Math.max(0.0, Math.min(far, step2 * 6.0));
        double aside = Math.sqrt(2.04) - 0.6 + 0.15;
        return m.getBoundingBox().move(dx / far * shift, 0.0, dz / far * shift).inflate(aside, 0.0, aside).intersects(who.getBoundingBox());
    }

    private static double alongGround(LivingEntity who2, LivingEntity to) {
        return Math.hypot(to.getX() - who2.getX(), to.getZ() - who2.getZ());
    }

    private void hit(BoryaEntity who, Mob m, long now2, boolean inJump) {
        this.readyIn = now2 + 12L;
        this.leaving = 8;
        who.swing(InteractionHand.MAIN_HAND);
        float was = m.getHealth();
        ItemStack sword = who.getMainHandItem();
        boolean sword2 = Gear.tierSword(sword) > 0;
        float STRENGTH = sword2 ? Gear.damage(sword, m) : 2.0F;
        boolean span = sword2 && Gear.canSpan(who);
        BORYA_BEAT.put(m.getUUID(), who);
        boolean creeper = m instanceof Creeper;
        if (creeper) {
            this.bounceTo = now2 + 30L;
        }

        Player wasThereOnPrep = Threat.onPrepWhomGen(m) instanceof Player onPrep ? onPrep : null;
        boolean landed = m.hurt(who.damageSources().mobAttack(who), inJump ? STRENGTH * 1.5F : STRENGTH);
        ActionLog.beat2(who, m, landed, was, m.getHealth(), inJump);
        if (landed) {
            golemOnPrepYouDat(m, wasThereOnPrep);
        }

        if (landed) {
            if (creeper) {
                m.knockback(0.5, who.getX() - m.getX(), who.getZ() - m.getZ());
            }

            who.setLastHurtMob(m);
            if (inJump && who.level() instanceof ServerLevel world3) {
                world3.getChunkSource().broadcast(who, new ClientboundAnimatePacket(m, 4));
                who.playSound(SoundEvents.PLAYER_ATTACK_CRIT, 1.0F, 1.0F);
            } else {
                who.playSound(sword2 ? SoundEvents.PLAYER_ATTACK_STRONG : SoundEvents.PLAYER_ATTACK_WEAK, 1.0F, 1.0F);
            }

            this.myDamage.merge(m.getUUID(), Math.max(0.0F, was - m.getHealth()), Float::sum);
            this.alongBeat(m);
            this.beat = true;
            this.hit2++;
            if (span) {
                this.span(who, m, STRENGTH);
            }

            if (sword2) {
                sword.hurtAndBreak(1, who, EquipmentSlot.MAINHAND);
                if (who.getMainHandItem().isEmpty()) {
                    McFriend.LOGGER.info("Боря: меч сломался");
                    Remark.say2(who, Lines.FIGHT_BROKE, this, Set.of("меч"));
                    who.gear().tookOutSword(who, m);
                }
            }
        }
    }

    private void span(BoryaEntity who, Mob m, float STRENGTH) {
        boolean grazes = false;

        for (Mob other : who.level()
            .getEntitiesOfClass(Mob.class, m.getBoundingBox().inflate(1.0, 0.25, 1.0), d3 -> d3 != m && d3.isAlive() && Enemies.angry(d3))) {
            LivingEntity onPrep = Threat.onPrepWhomGen(other);
            if ((onPrep == who || onPrep instanceof Player) && !(who.distanceToSqr(other) > 9.0)) {
                float was = other.getHealth();
                BORYA_BEAT.put(other.getUUID(), who);
                Player otherOnPrep = Threat.onPrepWhomGen(other) instanceof Player thatOne ? thatOne : null;
                if (other.hurt(who.damageSources().mobAttack(who), STRENGTH / 2.0F)) {
                    golemOnPrepYouDat(other, otherOnPrep);
                    other.knockback(0.4, who.getX() - other.getX(), who.getZ() - other.getZ());
                    this.myDamage.merge(other.getUUID(), Math.max(0.0F, was - other.getHealth()), Float::sum);
                    this.alongBeat(other);
                    grazes = true;
                }
            }
        }

        if (grazes && who.level() instanceof ServerLevel world3) {
            double whereToX = m.getX() - who.getX();
            double whereToZ = m.getZ() - who.getZ();
            double far = Math.max(0.01, Math.hypot(whereToX, whereToZ));
            who.playSound(SoundEvents.PLAYER_ATTACK_SWEEP, 1.0F, 1.0F);
            world3.sendParticles(
                ParticleTypes.SWEEP_ATTACK, who.getX() + whereToX / far, who.getY(0.5), who.getZ() + whereToZ / far, 0, whereToX / far, 0.0, whereToZ / far, 0.0
            );
        }
    }

    private boolean grazes(BoryaEntity who, Mob m, long now2) {
        if (this.beat
            && Threat.onPrepWhomGen(m) instanceof Player
            && Confidence.close(m)
            && m.getAttribute(Attributes.ATTACK_DAMAGE) != null
            && !golemWhole(m)) {
            if (this.grazesIn < 0L) {
                this.grazesIn = now2 + 60L + who.getRandom().nextInt(41);
            }

            if (now2 < this.grazesIn) {
                return false;
            }

            this.grazesIn = now2 + 60L + who.getRandom().nextInt(41);
            float corner2 = (float)(Math.atan2(who.getZ() - m.getZ(), who.getX() - m.getX()) * 180.0 / Math.PI) - 90.0F;
            m.setYRot(corner2);
            m.setYHeadRot(corner2);
            m.setYBodyRot(corner2);
            m.swing(InteractionHand.MAIN_HAND);
            boolean landed = m.doHurtTarget(who);
            McFriend.LOGGER
                .info(
                    "Боря: {} на тебе задел меня, попал {}, здоровье {}",
                    new Object[]{m.getName().getString(), landed, String.format(Locale.ROOT, "%.1f", who.getHealth())}
                );
            return landed;
        } else {
            return false;
        }
    }

    static boolean golemWhole(Mob m) {
        return m instanceof IronGolem && m.getHealth() > m.getMaxHealth() / 2.0F;
    }

    private static void golemOnPrepYouDat(Mob m, Player wasThereOnPrep) {
        if (wasThereOnPrep != null && wasThereOnPrep.isAlive() && golemWhole(m)) {
            m.setLastHurtByMob(wasThereOnPrep);
            if (m instanceof NeutralMob angry) {
                angry.setPersistentAngerTarget(wasThereOnPrep.getUUID());
            }

            m.setTarget(wasThereOnPrep);
        }
    }

    private void enemy(BoryaEntity who, Mob m, long now2) {
        Player you = who.level().getNearestPlayer(who, 32.0);
        float my = this.myDamage.getOrDefault(m.getUUID(), 0.0F);
        float your = you == null ? 0.0F : YOUR_DAMAGE.getOrDefault(m.getUUID(), 0.0F);
        boolean behindByYou = this.fromBehindBackN && you != null && you.canBeSeenAsEnemy();
        if (my <= 0.0F && your <= 0.0F && !behindByYou) {
            this.onPrepWhomGen = Threat.onPrepWhomGen(m);
        } else {
            LivingEntity must = (LivingEntity)(!(your > my) && !behindByYou ? who : you);
            if (must == who && you != null && golemWhole(m)) {
                must = you;
            }

            if (behindByYou) {
                for (Mob other : who.enemy().angry2()) {
                    if (other != m && other.isAlive() && other.getTarget() == who && Confidence.close(other)) {
                        other.setTarget(you);
                    }
                }
            }

            if (must != this.onPrepWhomGen) {
                boolean behindBackN = you != null && who.distanceTo(you) < 3.0;
                if (this.onPrepWhomGen == null || !this.onPrepWhomGen.isAlive() || now2 - this.againKeyIn >= (behindBackN ? 20 : 100)) {
                    this.onPrepWhomGen = must;
                    this.againKeyIn = now2;
                }
            }

            if (this.onPrepWhomGen != null && this.onPrepWhomGen.isAlive() && m.getTarget() != this.onPrepWhomGen) {
                m.setTarget(this.onPrepWhomGen);
            }
        }
    }

    private void victory(BoryaEntity who) {
        this.ended = true;
        boolean more = this.fromBehindBackN && !angryNo(who);
        double wasHarder = this.harder;
        if (this.beat && !this.creeperDashed) {
            boolean inPlace = this.goals2 != null && YOUR_DAMAGE.containsKey(this.goals2.getUUID());
            McFriend.LOGGER
                .info(
                    "Боря: драка кончилась, ударов {}, злых {}, здоровье {}{}",
                    new Object[]{this.hit2, this.broken.size(), String.format(Locale.ROOT, "%.1f", who.getHealth()), inPlace ? ", вместе с тобой" : ""}
                );
            Set<String> mark2 = new HashSet<>();
            mark2.add(Confidence.tone(this.harder));
            mark2.add(this.broken.size() > 1 ? "много злых" : "один злой");
            if (inPlace) {
                mark2.add("вместе");
            }

            if (this.groupBroken.size() == 1
                && (this.groupBroken.contains("крипер") || this.groupBroken.contains("скелет") || this.groupBroken.contains("ведьма"))) {
                mark2.addAll(this.groupBroken);
            }

            if (this.groupBroken.size() == 1 && this.groupBroken.contains("ведьма")) {
                Remark.say2(who, Lines.FIGHT_VICTORY, this, mark2, Set.of("ведьма"));
            } else {
                Remark.say2(who, Lines.FIGHT_VICTORY, this, mark2);
            }
        }

        this.forgets();
        this.fromBehindBackN = more;
        if (more) {
            this.harder = wasHarder;
        } else {
            this.forgetsBroken();
        }
    }

    private static boolean angryNo(BoryaEntity who) {
        return who.enemy().angry2().stream().noneMatch(m -> m.isAlive() && m.distanceTo(who) <= 40.0);
    }

    private void throwName(BoryaEntity who, Mob m, boolean offFromHit) {
        this.ended = true;
        long now2 = who.level().getGameTime();
        this.notTakeTo = now2 + 100L;
        this.runBehindBackNWith = now2;
        Set<String> mark2 = new HashSet<>(Enemies.aboutIt(m));
        mark2.add(!offFromHit && !(who.getHealth() < who.getMaxHealth() * 0.6F) ? "ещё" : "ранен");
        boolean helped = this.beat && YOUR_DAMAGE.containsKey(m.getUUID());
        McFriend.LOGGER
            .info(
                "Боря: бросаю драку — сумма {} из {}, здоровье {}",
                new Object[]{
                    String.format(Locale.ROOT, "%.1f", Confidence.sum(who, m)),
                    String.format(Locale.ROOT, "%.1f", Confidence.stock(who)),
                    String.format(Locale.ROOT, "%.1f", who.getHealth())
                }
            );
        Remark.say2(who, helped ? Lines.FIGHT_SORRY : Lines.FIGHT_THROW, this, mark2);
        double wasHarder = Math.min(this.harder, Confidence.strength(who, m));
        this.forgets();
        this.harder = wasHarder;
        this.fromBehindBackN = true;
    }

    private void forgets() {
        this.goals2 = null;
        this.beat = false;
        this.creeperDashed = false;
        this.bounceWillSayAboutIt = null;
        this.shieldWillSayAboutIt = null;
        this.fliesBorya.clear();
        this.harder = Double.MAX_VALUE;
        this.hit2 = 0;
        this.onPrepWhomGen = null;
        this.myDamage.clear();
        this.grazesIn = -1L;
        this.phraseBrawlIn = -1L;
    }

    @Override
    public boolean done(BoryaEntity who) {
        return this.ended;
    }

    @Override
    public void end(BoryaEntity who) {
        this.withBeatIn = !this.ended && who.tasks().pushesOut() == null ? who.level().getGameTime() : -1L;
        this.toDeaths = false;
        if (who.isUsingItem()) {
            who.stopUsingItem();
        }

        who.fightHim(false);
        who.withoutShovel(false);
        who.hurry(false);
        who.caughtUp(false);
        who.eyes().release2();
        if (who.getRoute() != null && !who.getRoute().moves().isEmpty()) {
            who.stop();
        }
    }

    private enum Side {
        CANNOT,
        EVENLY,
        STAIR;
    }
}
