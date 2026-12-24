/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.task;
import net.minecraft.entity.damage.DamageSource;
import net.donila.friend.platform.Platform;
import net.minecraft.text.TranslatableText;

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
import net.donila.friend.task.Enemies;
import net.donila.friend.task.Fear;
import net.donila.friend.task.Foe;
import net.donila.friend.task.Spots;
import net.donila.friend.task.Task;
import net.donila.friend.task.Threat;
import net.donila.friend.task.Gear;
import net.donila.friend.task.Confidence;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.mob.Angerable;
import net.minecraft.entity.mob.CreeperEntity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.mob.Monster;
import net.minecraft.entity.passive.IronGolemEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.projectile.PersistentProjectileEntity;
import net.minecraft.entity.projectile.ProjectileUtil;
import net.minecraft.item.CrossbowItem;
import net.minecraft.item.ItemConvertible;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.network.Packet;
import net.minecraft.network.packet.s2c.play.EntityAnimationS2CPacket;
import net.minecraft.particle.ParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.Vec3i;
import net.minecraft.world.BlockView;
import net.minecraft.world.Heightmap;
import net.minecraft.world.World;

public final class Fight
implements Task {
    static final int RANK = 56;
    public static boolean always;
    public static final String WITHOUT_BRAWL = "mcfriend.без_драки";
    static final float FIST = 2.0f;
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
    private static final float BOW_SCATTER = 2.0f;
    private static final float BOW_DAMAGE = 3.0f;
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
    private static final Map<UUID, BoryaEntity> BORYA_BEAT;
    private static final Map<UUID, Float> YOUR_DAMAGE;
    private final Map<UUID, Float> myDamage = new HashMap<UUID, Float>();
    private final Set<UUID> broken = new HashSet<UUID>();
    private final Set<String> groupBroken = new HashSet<String>();
    private UUID bounceWillSayAboutIt;
    private UUID shieldWillSayAboutIt;
    private boolean creeperDashed;
    private static final Map<UUID, Long> CREEPER_BRAWL;
    private final Map<UUID, PersistentProjectileEntity> fliesBorya = new HashMap<UUID, PersistentProjectileEntity>();
    public static final int RARELY = 3;
    private MobEntity goals2;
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
    private static final float IN_JUMP = 1.5f;
    private static final int JUMP_TICK = 16;
    private static final int JUMP_TO_DESCENT = 6;
    private static final int JUMP_TO_GROUND = 12;
    private long jumpIn = -1L;
    private long withoutJumpTo = -4611686018427387904L;
    private BlockPos jumpOnPrep = BlockPos.ORIGIN;
    static final int EXPERIENCE_GOLEM = 5;

    private void alongBeat(MobEntity m) {
        this.broken.add(m.getUuid());
        this.groupBroken.add(Enemies.group(m));
    }

    private void forgetsBroken() {
        this.broken.clear();
        this.groupBroken.clear();
    }

    public static boolean waitBlast(Entity who2, long whenName) {
        Long wasThere = who2 == null ? null : CREEPER_BRAWL.get(who2.getUuid());
        return wasThere != null && whenName - wasThere <= 100L;
    }

    boolean toDeaths() {
        return this.toDeaths;
    }

    public static void register() {
        Platform.get().events().livingDamaged((who2, fromWhere, base, howMany, block) -> {
            if (who2 instanceof MobEntity && fromWhere.getAttacker() instanceof PlayerEntity) {
                if (YOUR_DAMAGE.size() > 256) {
                    YOUR_DAMAGE.clear();
                }
                YOUR_DAMAGE.merge(who2.getUuid(), Float.valueOf(howMany), Float::sum);
            }
        });
        Platform.get().events().livingDeath((who2, fromWhere) -> {
            if (who2 instanceof MobEntity) {
                MobEntity m = (MobEntity)who2;
                BoryaEntity borya = BORYA_BEAT.remove(m.getUuid());
                YOUR_DAMAGE.remove(m.getUuid());
                if (borya != null && borya.isAlive()) {
                    Fight.experience(borya, m);
                }
            }
        });
    }

    private static void experience(BoryaEntity who, MobEntity m) {
        Object object;
        int weight = m instanceof IronGolemEntity ? 5 : (int)Math.min(Confidence.weight(m, Gear.netheriteAll(who)), 50.0);
        int levelN = FightProgress.addExperience(weight);
        McFriend.LOGGER.info("Боря: опыт боя +{} за {}, теперь {}/{}, уровень {}", new Object[]{weight, m.getName().getString(), FightProgress.experience(), FightProgress.needExperience(), FightProgress.levelN()});
        if (levelN > 0 && (object = who.getEntityWorld()) instanceof ServerWorld) {
            ServerWorld world3 = (ServerWorld)object;
            world3.spawnParticles((ParticleEffect)ParticleTypes.HAPPY_VILLAGER, who.getX(), who.getY() + 1.0, who.getZ(), 40, 0.5, 0.9, 0.5, 0.05);
            who.showLevelN();
            for (PlayerEntity player : world3.getPlayers()) {
                if (!((double)player.distanceTo((Entity)who) <= 32.0)) continue;
                player.sendMessage((Text)new TranslatableText((String)"mcfriend.fight.level", (Object[])new Object[]{levelN}), true);
                player.playSound(SoundEvents.BLOCK_GLASS_STEP, SoundCategory.PLAYERS, 1.0f, 1.0f);
                player.playSound((SoundEvent)SoundEvents.BLOCK_NOTE_BLOCK_BELL, SoundCategory.PLAYERS, 0.8f, 1.0f);
                player.sendMessage((Text)new TranslatableText((String)"mcfriend.fight.level_chat", (Object[])new Object[]{levelN, new TranslatableText((String)"key.mcfriend.skills")}).formatted(Formatting.GREEN), false);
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
        MobEntity m = who.enemy().aim(who);
        if (m != null && ((double)m.distanceTo((Entity)who) <= 8.0 || who.hurtTime > 0)) {
            return true;
        }
        return who.hurtTime > 0 && who.getAttacker() instanceof Monster;
    }

    @Override
    public boolean claims(BoryaEntity who) {
        boolean isTaken;
        Foe foe;
        if (this.fromBehindBackN && !(who.tasks().current() instanceof Fight) && Fight.angryNo(who)) {
            this.fromBehindBackN = false;
            this.runBehindBackNWith = -1L;
            this.harder = Double.MAX_VALUE;
            this.forgetsBroken();
        }
        if (!this.fromBehindBackN && Foe.runTowardYou(who)) {
            this.fromBehindBackN = true;
            this.runBehindBackNWith = who.getEntityWorld().getTime();
        }
        this.countsBehindBackN(who);
        boolean driven = Foe.driven(who);
        if (!always && !OpenSkills.fight() || who.getScoreboardTags().contains(WITHOUT_BRAWL) || !who.isAlive() || who.perished() || who.isSleeping() || who.ordered() || !driven && (Tiredness.tired(who) || who.getEntityWorld().getTime() < this.notTakeTo || who.inPathHome() && !Fight.onPrepHimOnTheWayThere(who)) || !who.burrowOpens().isEmpty()) {
            return false;
        }
        Task task = who.tasks().current();
        if (task instanceof Foe && (foe = (Foe)task).sheltered()) {
            return false;
        }
        MobEntity m = this.whomGen(who);
        if (m != null && driven) {
            McFriend.LOGGER.info("Боря: ни убежать, ни зарыться — дерусь до конца");
            this.toDeaths = true;
            return true;
        }
        boolean bl = isTaken = m != null && Foe.mayInBrawl(who, m) && Confidence.canManage(who, m) && !Fight.woundedOnPrepYouDat(who, m);
        if (!isTaken && m != null && this.goals2 != null && who.getEntityWorld().getTime() - this.withBeatIn <= 1L) {
            this.throwName(who, this.goals2, true);
        }
        return isTaken;
    }

    private void countsBehindBackN(BoryaEntity who) {
        if (this.runBehindBackNWith < 0L) {
            return;
        }
        long now2 = who.getEntityWorld().getTime();
        if (Foe.behindBackN(who)) {
            this.runBehindBackNWith = -1L;
            this.notTakeTo = now2 + 100L;
        } else if (Foe.runTowardYou(who)) {
            this.notTakeTo = now2 + 100L;
        } else if (now2 - this.runBehindBackNWith > 40L) {
            this.runBehindBackNWith = -1L;
        }
    }

    static boolean willTake(BoryaEntity who, MobEntity m) {
        return (always || OpenSkills.fight()) && !who.getScoreboardTags().contains(WITHOUT_BRAWL) && who.isAlive() && !who.perished() && !who.isSleeping() && !who.ordered() && !Tiredness.tired(who) && who.burrowOpens().isEmpty() && Confidence.canManage(who, m) && !Fight.woundedOnPrepYouDat(who, m) && !who.inPathHome();
    }

    private static boolean woundedOnPrepYouDat(BoryaEntity who, MobEntity m) {
        return who.wounded() && Threat.onPrepWhomGen(m) instanceof PlayerEntity && Confidence.close(m);
    }

    private MobEntity whomGen(BoryaEntity who) {
        MobEntity target = fightTarget(who);
        return IntegrationWorld.dangerous(target)
            || target != null && net.donila.friend.module.ZombieAwarenessModule.retreat(who, target) ? null : target;
    }

    private MobEntity fightTarget(BoryaEntity who) {
        MobEntity beat;
        MobEntity hit;
        MobEntity onPrepBorya2;
        MobEntity nearest;
        Enemies enemy = who.enemy();
        if (this.goals2 != null && this.goals2.isAlive() && this.goals2.getEntityWorld() == who.getEntityWorld() && (double)this.goals2.distanceTo((Entity)who) <= 40.0) {
            long now2 = who.getEntityWorld().getTime();
            nearest = this.nearestGoals(who, enemy, now2);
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
        if ((onPrepBorya2 = enemy.aim(who)) != null && (double)onPrepBorya2.distanceTo((Entity)who) <= 16.0 && (this.beat || enemy.saw2(onPrepBorya2) || (double)onPrepBorya2.distanceTo((Entity)who) < 4.0)) {
            return onPrepBorya2;
        }
        LivingEntity attacked = who.getAttacker();
        if (who.inPathHome() && who.hurtTime > 0 && attacked instanceof MobEntity && Enemies.angry(hit = (MobEntity)attacked) && (double)hit.distanceTo((Entity)who) <= 16.0) {
            return hit;
        }
        PlayerEntity you = who.getEntityWorld().getClosestPlayer((Entity)who, 32.0);
        if (you == null || you.isSpectator()) {
            return null;
        }
        MobEntity onPrepYouDat = enemy.onPrepYouDat(you);
        if (onPrepYouDat != null && (this.beat || enemy.saw2(onPrepYouDat))) {
            return onPrepYouDat;
        }
        LivingEntity livingEntity = you.getAttacking();
        return livingEntity instanceof MobEntity && (beat = (MobEntity)livingEntity).isAlive() && Enemies.angry(beat) && enemy.saw2(beat) && you.age - you.getLastAttackTime() <= 60 ? beat : null;
    }

    private MobEntity nearestGoals(BoryaEntity who, Enemies enemy, long now2) {
        if (now2 - this.shiftNGoalsIn < 20L) {
            return null;
        }
        MobEntity onPrepBorya2 = enemy.aim(who);
        if (onPrepBorya2 == null || onPrepBorya2 == this.goals2 || (double)onPrepBorya2.distanceTo((Entity)who) > 16.0 || !this.beat && !enemy.saw2(onPrepBorya2) && !((double)onPrepBorya2.distanceTo((Entity)who) < 4.0)) {
            return null;
        }
        return onPrepBorya2.distanceTo((Entity)who) < this.goals2.distanceTo((Entity)who) ? onPrepBorya2 : null;
    }

    @Override
    public void begin(BoryaEntity who) {
        boolean fresh;
        this.ended = false;
        this.leaving = 0;
        this.whereTo = null;
        this.tookOutWith = -1L;
        boolean bl = fresh = !this.beat && !this.fromBehindBackN;
        if (fresh) {
            this.harder = Double.MAX_VALUE;
            this.forgetsBroken();
        }
        who.fightHim(true);
        who.withoutShovel(true);
        MobEntity m = this.whomGen(who);
        if (m == null) {
            this.ended = true;
            return;
        }
        if (fresh) {
            who.gear().tookOutSword(who, (Entity)m);
        } else {
            who.gear().returnSword(who, (Entity)m);
        }
        long now2 = who.getEntityWorld().getTime();
        if (m != this.goals2) {
            this.withNew(who, m);
        }
        if (!this.fromBehindBackN && now2 - this.phraseIn >= 300L) {
            this.phraseBrawlIn = now2 + 10L;
        }
    }

    private void beforeBrawl(BoryaEntity who, MobEntity m, long now2) {
        if (this.phraseBrawlIn < 0L || now2 < this.phraseBrawlIn) {
            return;
        }
        this.phraseBrawlIn = -1L;
        if (this.beat) {
            return;
        }
        this.phraseIn = now2;
        boolean onPrepYouDat = Threat.onPrepWhomGen(m) instanceof PlayerEntity;
        McFriend.LOGGER.info("Боря: дерусь — {} в {} бл, {}, сумма {} из {}", new Object[]{m.getName().getString(), String.format(Locale.ROOT, "%.1f", Float.valueOf(m.distanceTo((Entity)who))), onPrepYouDat ? "на тебе, помогаю" : "на мне", String.format(Locale.ROOT, "%.1f", Confidence.sum(who, m)), String.format(Locale.ROOT, "%.1f", Confidence.stock(who))});
        if (onPrepYouDat) {
            this.help(who, m);
        } else {
            Remark.say2(who, Lines.FIGHT_FIGHT_HIM, this, Confidence.mark2(who, m));
        }
    }

    private void help(BoryaEntity who, MobEntity m) {
        Set<String> mark2 = Confidence.mark2(who, m);
        ArrayList<String> moreExact = new ArrayList<String>();
        if (mark2.contains("много")) {
            moreExact.add("много");
        }
        for (String string : Enemies.LANDMARK) {
            if (!mark2.contains(string)) continue;
            moreExact.add(string);
        }
        String group = Enemies.group(m);
        if (!group.isEmpty()) {
            moreExact.add(group);
        }
        for (String string : moreExact) {
            if (!Lines.withMark2(Lines.FIGHT_HELP, string)) continue;
            Remark.say2(who, Lines.FIGHT_HELP, this, mark2, Set.of(string));
            return;
        }
        HashSet<String> hashSet = new HashSet<String>(mark2);
        hashSet.removeAll(Enemies.GROUP);
        hashSet.removeAll(Enemies.LANDMARK);
        hashSet.remove("много");
        Remark.say2(who, Lines.FIGHT_HELP, this, hashSet);
    }

    static float strengthHunt(BoryaEntity who, MobEntity m) {
        double sum = Confidence.sum(who, m);
        if (sum <= 0.0) {
            return 1.0f;
        }
        return (float)MathHelper.clamp((double)(Confidence.stock(who, Confidence.arrowOnAccount(who, m), m) / sum - 1.0), (double)0.0, (double)1.0);
    }

    /*
     * Enabled force condition propagation
     * Lifted jumps to return sites
     */
    static boolean beat2(BoryaEntity who, MobEntity m) {
        Task task = who.tasks().current();
        if (!(task instanceof Fight)) return false;
        Fight brawl = (Fight)task;
        if (brawl.goals2 != m) return false;
        return true;
    }

    private void withNew(BoryaEntity who, MobEntity m) {
        this.goals2 = m;
        this.shiftNGoalsIn = who.getEntityWorld().getTime();
        who.eyes().guards2((Entity)m);
        this.withoutGoalsWith = -1L;
        this.onPrepWhomGen = Threat.onPrepWhomGen(m);
        this.againKeyIn = -4611686018427387904L;
        who.enemy().noticed(m);
    }

    @Override
    public void tick(BoryaEntity who) {
        CreeperEntity creeper;
        double far;
        if (this.ended) {
            return;
        }
        long tick = who.getEntityWorld().getTime();
        MobEntity mobEntity = this.goals2;
        if (mobEntity instanceof CreeperEntity) {
            CreeperEntity creeper2 = (CreeperEntity)mobEntity;
            if (!creeper2.isAlive() && creeper2.getHealth() > 0.0f && !this.creeperDashed) {
                this.dashed(who, creeper2, tick);
            } else if (creeper2.isAlive()) {
                CREEPER_BRAWL.put(creeper2.getUuid(), tick);
            }
        }
        if (tick % 200L == 0L) {
            CREEPER_BRAWL.values().removeIf(whenName -> tick - whenName > 200L);
        }
        this.past(who);
        MobEntity m = this.whomGen(who);
        if (m == null) {
            this.victory(who);
            return;
        }
        if (!this.toDeaths && (!Confidence.canManage(who, m) || Tiredness.tired(who) || Fight.woundedOnPrepYouDat(who, m))) {
            this.throwName(who, m, false);
            return;
        }
        if (m != this.goals2) {
            this.withNew(who, m);
        }
        long now2 = who.getEntityWorld().getTime();
        if (this.jumpIn >= 0L && who.isOnGround() && now2 - this.jumpIn > 2L) {
            this.jumpIn = -1L;
            this.withoutJumpTo = now2 + 20L;
        }
        who.huntStrength(Fight.strengthHunt(who, m));
        who.eyes().fight(17);
        this.beforeBrawl(who, m, now2);
        this.harder = Math.min(this.harder, Confidence.strength(who, m));
        who.gear().fightHim(who);
        this.enemy(who, m, now2);
        who.eyes().look2((Entity)m);
        who.enemy().guards2(m);
        Lines.Phrase phrase = who.bubble().phraseNow();
        if (phrase != null && phrase.backsAway() && who.bubble().my(this) && m instanceof CreeperEntity && Enemies.hisses(m) && (double)who.distanceTo((Entity)m) < 6.0) {
            McFriend.LOGGER.info("Боря: крипер зашипел — «{}» обрываю", phrase.text());
            who.bubble().fallSilent();
            phrase = null;
        }
        if (phrase != null && phrase.backsAway() && who.bubble().my(this)) {
            if (who.getRoute() != null && !who.getRoute().moves().isEmpty()) {
                who.stop();
            }
            Fear.stepBack(who, (Entity)m);
            return;
        }
        double d = far = this.jumpIn >= 0L && !who.isOnGround() ? Fight.alongGround((LivingEntity)who, (LivingEntity)m) : (double)who.distanceTo((Entity)m);
        if (this.bow(who, m, far, now2)) {
            return;
        }
        if (m instanceof CreeperEntity && this.withCreeper(who, creeper = (CreeperEntity)m, far, now2)) {
            return;
        }
        if (this.dodges(who, m, now2)) {
            return;
        }
        if (this.holdAhead(who, m, now2)) {
            return;
        }
        if (this.inCrowd(who, m, far, now2)) {
            return;
        }
        double d2 = this.jumpIn >= 0L && !who.isOnGround() ? 3.0 : 2.6;
        if (far > d2 || !who.canSee((Entity)m)) {
            if (this.jumpIn < 0L && !(m instanceof CreeperEntity) && now2 >= this.readyIn - 6L && who.canSee((Entity)m) && this.jump(who, m, now2)) {
                return;
            }
            this.alongWillReach(who, m, now2);
            return;
        }
        this.tookOutWith = -1L;
        if (who.getRoute() != null && !who.getRoute().moves().isEmpty()) {
            who.stop();
        }
        this.whereTo = null;
        if (this.grazes(who, m, now2)) {
            return;
        }
        if (Fight.crossbow(m) && (Fight.aimed(m) || Fight.flies(who, m)) && Fight.onPrepBorya2(who, m) && Gear.canShield(who) && who.gear().tookOutShield(who)) {
            who.liftsShield();
            return;
        }
        if (this.jumpIn >= 0L && this.inJump(who, m, now2)) {
            return;
        }
        if (now2 >= this.readyIn - 6L && this.jump(who, m, now2)) {
            return;
        }
        if (now2 >= this.readyIn) {
            who.lowerItShield();
            this.hit(who, m, now2, Fight.falls(who));
            return;
        }
        if (Gear.canShield(who) && Fight.onPrepBorya2(who, m) && who.gear().tookOutShield(who)) {
            who.liftsShield();
        } else {
            who.lowerItShield();
        }
        if (this.leaving > 0) {
            --this.leaving;
            Fear.stepBack(who, (Entity)m);
        }
    }

    private boolean bow(BoryaEntity who, MobEntity m, double far, long now2) {
        boolean dashed;
        boolean bl = dashed = m instanceof CreeperEntity && Enemies.hisses(m) && far < 6.0;
        if (far < 5.0 || far > 16.0 || dashed || !Gear.canBow(who) || !who.canSee((Entity)m) || Fight.onPrepLine(who, m)) {
            if (who.isUsingItem() && who.getActiveItem().getItem() == Items.BOW) {
                who.clearActiveItem();
            }
            who.gear().byTakeBow(who, (Entity)m);
            return false;
        }
        who.gear().tookOutBow(who);
        if (who.getRoute() != null && !who.getRoute().moves().isEmpty()) {
            who.stop();
        }
        this.whereTo = null;
        this.tookOutWith = -1L;
        if ((Fight.aimed(m) || Fight.flies(who, m)) && Fight.onPrepBorya2(who, m) && Gear.canShield(who) && who.gear().tookOutShield(who)) {
            who.liftsShield();
            return true;
        }
        who.lowerItShield();
        if (!who.isUsingItem()) {
            if (now2 >= this.readyIn && !who.gear().bowOnlyTake(who)) {
                who.setCurrentHand(Hand.MAIN_HAND);
                this.drawstringWith = now2;
            }
        } else if (now2 - this.drawstringWith >= 20L) {
            this.shot(who, m, now2);
        }
        return true;
    }

    private boolean withCreeper(BoryaEntity who, CreeperEntity creeper, double far, long now2) {
        if (far <= 2.6 && now2 >= this.readyIn && now2 >= this.bounceTo && who.canSee((Entity)creeper)) {
            who.lowerItShield();
            return false;
        }
        if (Enemies.hisses((MobEntity)creeper) && far < 6.0) {
            if (!Fight.willManage(who, creeper) && Gear.canShield(who) && who.gear().tookOutShield(who)) {
                if (who.getRoute() != null && !who.getRoute().moves().isEmpty()) {
                    who.stop();
                }
                Fear.body(who, (Entity)creeper);
                who.liftsShield();
                if (!creeper.getUuid().equals(this.shieldWillSayAboutIt)) {
                    this.shieldWillSayAboutIt = creeper.getUuid();
                    Remark.say2(who, Lines.FIGHT_CREEPER_SHIELD, this);
                }
                return true;
            }
            who.lowerItShield();
            this.bounce(who, (MobEntity)creeper, now2);
            this.bounceSay(who, creeper);
            return true;
        }
        if (now2 < this.bounceTo) {
            who.lowerItShield();
            this.bounce(who, (MobEntity)creeper, now2);
            if (Enemies.hisses((MobEntity)creeper)) {
                this.bounceSay(who, creeper);
            }
            return true;
        }
        return false;
    }

    private void bounceSay(BoryaEntity who, CreeperEntity creeper) {
        if (!creeper.getUuid().equals(this.bounceWillSayAboutIt)) {
            this.bounceWillSayAboutIt = creeper.getUuid();
            Remark.say2(who, Lines.FIGHT_CREEPER_BOUNCE, this);
        }
    }

    private void dashed(BoryaEntity who, CreeperEntity creeper, long now2) {
        this.creeperDashed = true;
        boolean grazed = now2 - who.blastIn() <= 5L;
        McFriend.LOGGER.info("Боря: крипер рванул, {}", (grazed ? "задело" : "цел"));
        Remark.say2(who, grazed ? Lines.FIGHT_CREEPER_GRAZES : Lines.FIGHT_CREEPER_WHOLE, this);
    }

    public static void dashedGrazes(BoryaEntity who) {
        McFriend.LOGGER.info("Боря: крипер рванул, задело");
        Remark.say2(who, Lines.FIGHT_CREEPER_GRAZES, null);
    }

    private void past(BoryaEntity who) {
        Vec3d speed;
        Vec3d torso = who.getPos().add(0.0, (double)who.getHeight() * 0.5, 0.0);
        for (PersistentProjectileEntity arrow : who.getEntityWorld().getEntitiesByClass(PersistentProjectileEntity.class, who.getBoundingBox().expand(24.0), with -> {
            MobEntity m;
            Entity patt0$temp;
            return with.isAlive() && (patt0$temp = with.getOwner()) instanceof MobEntity && Enemies.angry(m = (MobEntity)patt0$temp);
        })) {
            speed = arrow.getVelocity();
            if (!(speed.lengthSquared() > 0.25) || !(speed.dotProduct(torso.subtract(arrow.getPos())) > 0.0)) continue;
            this.fliesBorya.putIfAbsent(arrow.getUuid(), arrow);
        }
        Iterator<PersistentProjectileEntity> i2 = this.fliesBorya.values().iterator();
        while (i2.hasNext()) {
            boolean flies;
            PersistentProjectileEntity arrow;
            arrow = i2.next();
            speed = arrow.getVelocity();
            boolean bl = flies = arrow.isAlive() && speed.lengthSquared() > 0.25 && speed.dotProduct(torso.subtract(arrow.getPos())) > 0.0;
            if (flies) continue;
            i2.remove();
            if (!arrow.isAlive() || !(arrow.getPos().distanceTo(torso) <= 2.5) || who.arrowHitIt(arrow.getUuid()) || who.getEntityWorld().random.nextInt(3) != 0) continue;
            McFriend.LOGGER.info("Боря: стрела мимо");
            Remark.say2(who, Lines.FIGHT_PAST, this);
        }
    }

    private void bounce(BoryaEntity who, MobEntity offFrom, long now2) {
        boolean run2ThereTo;
        BlockPos goals2 = who.goalsMove();
        boolean bl = run2ThereTo = this.bounceWhereTo != null && this.bounceWhereTo.equals(goals2) && (who.searchRoad() || !who.getRoute().isEmpty());
        if (run2ThereTo && goals2.getSquaredDistance((Vec3i)offFrom.getBlockPos()) > who.getBlockPos().getSquaredDistance((Vec3i)offFrom.getBlockPos())) {
            return;
        }
        if (this.bounceWhereTo != null && now2 - this.bounceIn < 10L) {
            return;
        }
        this.whereTo = Foe.awayOffFrom(who, offFrom, 8.0, 0);
        if (this.whereTo == null) {
            double awayX = who.getX() - offFrom.getX();
            double awayZ = who.getZ() - offFrom.getZ();
            double far = Math.max(0.01, Math.hypot(awayX, awayZ));
            int x = MathHelper.floor((double)(who.getX() + awayX / far * 8.0));
            int z = MathHelper.floor((double)(who.getZ() + awayZ / far * 8.0));
            this.whereTo = new BlockPos(x, who.getEntityWorld().getTopY(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, x, z), z);
        }
        this.sentOffIn = now2;
        this.bounceIn = now2;
        who.hurry(true);
        who.WalkTo(this.whereTo);
        this.bounceWhereTo = who.goalsMove();
        ActionLog.bounce(who, (Entity)offFrom, this.whereTo);
    }

    private static boolean aimed(MobEntity m) {
        if (!Enemies.arrow2(m)) {
            return false;
        }
        if (Fight.crossbow(m)) {
            return Fight.charged(m);
        }
        return m.isUsingItem() && m.getItemUseTime() >= 6;
    }

    static boolean crossbow(MobEntity m) {
        return m.getMainHandStack().getItem() instanceof CrossbowItem || m.getOffHandStack().getItem() instanceof CrossbowItem;
    }

    static boolean charged(MobEntity m) {
        return CrossbowItem.isCharged((ItemStack)m.getMainHandStack()) || CrossbowItem.isCharged((ItemStack)m.getOffHandStack());
    }

    private static boolean onPrepBorya2(BoryaEntity who, MobEntity m) {
        return Threat.onPrepWhomGen(m) == who;
    }

    private static boolean flies(BoryaEntity who, MobEntity arrow2) {
        Vec3d torso = who.getPos().add(0.0, (double)who.getHeight() * 0.5, 0.0);
        for (PersistentProjectileEntity arrow : who.getEntityWorld().getEntitiesByClass(PersistentProjectileEntity.class, who.getBoundingBox().expand(24.0), with -> with.isAlive() && with.getOwner() == arrow2)) {
            Vec3d speed = arrow.getVelocity();
            if (!(speed.lengthSquared() > 0.25) || !(speed.dotProduct(torso.subtract(arrow.getPos())) > 0.0)) continue;
            return true;
        }
        return false;
    }

    static boolean willManage(BoryaEntity who, CreeperEntity creeper) {
        return Fight.willManage(who, creeper, 0);
    }

    private static boolean willManage(BoryaEntity who, CreeperEntity creeper, int later) {
        if (Fight.inPit(who, (MobEntity)creeper)) {
            return false;
        }
        double must = 6.0 - (double)who.distanceTo((Entity)creeper);
        if (must <= 0.0) {
            return true;
        }
        double remained = 30.0 - (double)creeper.getClientFuseTime(1.0f) * 28.0;
        return (double)(later + 3) + must / 0.28 < remained;
    }

    static boolean inPit(BoryaEntity who, MobEntity offFrom) {
        double dx = who.getX() - offFrom.getX();
        double dz = who.getZ() - offFrom.getZ();
        double far = Math.max(0.01, Math.hypot(dx, dz));
        int feet = who.getBlockPos().getY();
        for (int step2 = 1; step2 <= 6; ++step2) {
            int x = MathHelper.floor((double)(who.getX() + dx / far * (double)step2));
            int z = MathHelper.floor((double)(who.getZ() + dz / far * (double)step2));
            BlockPos ground = Spots.ground((BlockView)who.getEntityWorld(), x, z, feet, 3, 4, who.getHeight());
            if (ground != null && ground.getY() - feet < 2) continue;
            return true;
        }
        return false;
    }

    private boolean dodges(BoryaEntity who, MobEntity m, long now2) {
        boolean crossbowCharged;
        if (!Enemies.arrow2(m) || Gear.canShield(who) || !Fight.onPrepBorya2(who, m)) {
            return false;
        }
        double kx = m.getX() - who.getX();
        double towardZ = m.getZ() - who.getZ();
        double far = Math.max(0.01, Math.hypot(kx, towardZ));
        float faceSkin = (float)(MathHelper.atan2((double)towardZ, (double)kx) * 57.2957763671875) - 90.0f;
        float AHEAD = (float)MathHelper.clamp((double)((far - 5.0) / 4.0), (double)-0.5, (double)1.0);
        boolean bl = crossbowCharged = Fight.crossbow(m) && Fight.charged(m);
        if (crossbowCharged || m.isUsingItem() && m.getActiveItem().getItem() == Items.BOW && m.getItemUseTime() >= 4) {
            boolean began;
            boolean bl2 = began = now2 <= this.asideTo;
            if (!began) {
                Side side;
                int sides = -this.asideSides;
                Side thereTo = Fight.side(who, faceSkin, AHEAD, sides);
                Side back = Fight.side(who, faceSkin, AHEAD, -sides);
                if (thereTo == Side.CANNOT || thereTo == Side.STAIR && back == Side.EVENLY) {
                    sides = -sides;
                }
                if ((side = Fight.side(who, faceSkin, AHEAD, sides)) == Side.STAIR || crossbowCharged || m.getItemUseTime() >= 12) {
                    began = true;
                    this.asideSides = sides;
                    ActionLog.aside(who, (Entity)m, m.getItemUseTime(), (String)(side == Side.CANNOT ? "некуда: по бокам стена, яма или вода" : (sides > 0 ? "боком влево" : "боком вправо") + (side == Side.STAIR ? ", на ступеньку" : "")));
                }
            }
            if (began) {
                this.asideTo = now2 + 5L;
            }
        }
        if (now2 > this.asideTo) {
            return false;
        }
        if (Fight.side(who, faceSkin, AHEAD, this.asideSides) == Side.CANNOT) {
            if (Fight.side(who, faceSkin, AHEAD, -this.asideSides) == Side.CANNOT) {
                return false;
            }
            this.asideSides = -this.asideSides;
        }
        if (who.isOnGround() && Fight.stairAhead(who, faceSkin, AHEAD, this.asideSides)) {
            who.setSprinting(false);
            who.getJumpControl().setActive();
        }
        if (who.goalsMove() != null || who.searchRoad()) {
            who.stop();
        }
        this.whereTo = null;
        who.yaw = faceSkin;
        who.setBodyYaw(faceSkin);
        who.move(AHEAD, this.asideSides, 0.28 / (2.158 * who.getAttributeValue(EntityAttributes.GENERIC_MOVEMENT_SPEED)));
        who.lowerItShield();
        if (far <= 2.6 && now2 >= this.readyIn && who.canSee((Entity)m)) {
            this.hit(who, m, now2, Fight.falls(who));
        }
        return true;
    }

    private boolean holdAhead(BoryaEntity who, MobEntity m, long now2) {
        double uz;
        if (!Gear.canShield(who) || now2 < this.aheadNotTo) {
            return false;
        }
        ArrayList<MobEntity> angry2 = new ArrayList<MobEntity>();
        MobEntity nearest2 = null;
        for (MobEntity z2 : who.enemy().angry2()) {
            if (Enemies.arrow2(z2) && Fight.crossbow(z2)) continue;
            double far = z2.distanceTo((Entity)who);
            if (!z2.isAlive() || !(far <= 10.0) || !Fight.onPrepBorya2(who, z2) && !(far <= 4.0)) continue;
            angry2.add(z2);
            nearest2 = nearest2 == null || far < (double)nearest2.distanceTo((Entity)who) ? z2 : nearest2;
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
        for (MobEntity z2 : angry2) {
            double d3;
            double z;
            double x = z2.getX() - who.getX();
            allFront &= (x * bX + (z = z2.getZ() - who.getZ()) * bZ) / ((d3 = Math.max(0.01, Math.hypot(x, z))) * gd) >= THRESHOLD;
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
        for (MobEntity z2 : angry2) {
            cx += z2.getX() / (double)angry2.size();
            cz += z2.getZ() / (double)angry2.size();
        }
        double ux = who.getX() - cx;
        if (Math.hypot(ux, uz = who.getZ() - cz) < 0.5) {
            ux = who.getX() - nearest2.getX();
            uz = who.getZ() - nearest2.getZ();
        }
        double ud = Math.max(0.01, Math.hypot(ux, uz));
        ux /= ud;
        uz /= ud;
        double must = 0.0;
        for (MobEntity z2 : angry2) {
            double along = (z2.getX() - cx) * ux + (z2.getZ() - cz) * uz;
            double across = Math.abs((z2.getX() - cx) * -uz + (z2.getZ() - cz) * ux);
            must = Math.max(must, along + across / Math.tan(Math.toRadians(60.0)));
        }
        BlockPos thereTo = new BlockPos((double)(cx + ux * (must + 1.0)), (double)who.getY(), (double)(cz + uz * (must + 1.0)));
        if ((double)nearest2.distanceTo((Entity)who) <= 2.5 && who.gear().tookOutShield(who)) {
            who.liftsShield();
        } else {
            who.lowerItShield();
        }
        if (who.goalsMove() != null || who.searchRoad()) {
            who.stop();
        }
        this.whereTo = null;
        if (!Fear.faceSkinToward(who, (Entity)m, thereTo)) {
            this.aheadWith = -1L;
            this.aheadNotTo = now2 + 60L;
            return false;
        }
        if ((double)who.distanceTo((Entity)m) <= 2.6 && now2 >= this.readyIn && who.canSee((Entity)m)) {
            who.lowerItShield();
            this.hit(who, m, now2, Fight.falls(who));
        }
        return true;
    }

    private boolean inCrowd(BoryaEntity who, MobEntity m, double far, long now2) {
        if (m instanceof CreeperEntity) {
            this.crowdWaitWith = -1L;
            return false;
        }
        ArrayList<MobEntity> angry2 = new ArrayList<MobEntity>();
        MobEntity nearest2 = null;
        for (MobEntity z2 : who.enemy().angry2()) {
            if (!z2.isAlive() || z2 instanceof CreeperEntity || !Fight.onPrepBorya2(who, z2) || !((double)z2.distanceTo((Entity)who) <= 8.0)) continue;
            angry2.add(z2);
            nearest2 = nearest2 == null || z2.distanceTo((Entity)who) < nearest2.distanceTo((Entity)who) ? z2 : nearest2;
        }
        if (angry2.size() < 2) {
            this.crowdWaitWith = -1L;
            return false;
        }
        if ((double)nearest2.distanceTo((Entity)who) < 2.0 && this.offFromCrowd(who, m, angry2, nearest2)) {
            if (who.getRoute() != null && !who.getRoute().moves().isEmpty()) {
                who.stop();
            }
            this.whereTo = null;
            this.crowdWaitWith = -1L;
            if (far <= 2.6 && now2 >= this.readyIn && who.canSee((Entity)m)) {
                who.lowerItShield();
                this.hit(who, m, now2, Fight.falls(who));
            }
            return true;
        }
        if (far <= 2.6) {
            this.crowdWaitWith = -1L;
            return false;
        }
        boolean move = false;
        for (MobEntity z2 : angry2) {
            move |= !z2.isAiDisabled() && Math.hypot(z2.getX() - z2.prevX, z2.getZ() - z2.prevZ) > 0.02;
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

    private boolean offFromCrowd(BoryaEntity who, MobEntity m, List<MobEntity> angry2, MobEntity nearest2) {
        double uz;
        double cx = 0.0;
        double cz = 0.0;
        for (MobEntity z2 : angry2) {
            cx += z2.getX() / (double)angry2.size();
            cz += z2.getZ() / (double)angry2.size();
        }
        double ux = who.getX() - cx;
        if (Math.hypot(ux, uz = who.getZ() - cz) < 0.5) {
            ux = who.getX() - nearest2.getX();
            uz = who.getZ() - nearest2.getZ();
        }
        double ud = Math.max(0.01, Math.hypot(ux, uz));
        BlockPos thereTo = new BlockPos((double)(who.getX() + ux / ud * 2.0), (double)who.getY(), (double)(who.getZ() + uz / ud * 2.0));
        return Fear.faceSkinToward(who, (Entity)m, thereTo);
    }

    private static Side side(BoryaEntity who, float faceSkin, float AHEAD, int sides) {
        Side result = Side.EVENLY;
        for (int step2 = 1; step2 <= 2; ++step2) {
            BlockPos ground = Fight.groundAlongMove(who, faceSkin, AHEAD, sides, 0.8 * (double)step2);
            if (ground == null) {
                return Side.CANNOT;
            }
            if (ground.getY() <= who.getBlockPos().getY()) continue;
            BlockPos above = who.getBlockPos().up(2);
            if (!Terrain.passable((BlockView)who.getEntityWorld(), above) || !Terrain.passable((BlockView)who.getEntityWorld(), above.up())) {
                return Side.CANNOT;
            }
            result = Side.STAIR;
        }
        return result;
    }

    private static boolean stairAhead(BoryaEntity who, float faceSkin, float AHEAD, int sides) {
        BlockPos ground = Fight.groundAlongMove(who, faceSkin, AHEAD, sides, 1.4);
        return ground != null && ground.getY() == who.getBlockPos().getY() + 1;
    }

    private static BlockPos groundAlongMove(BoryaEntity who, float faceSkin, float AHEAD, int sides, double far) {
        double sin = MathHelper.sin((float)(faceSkin * ((float)Math.PI / 180)));
        double cos = MathHelper.cos((float)(faceSkin * ((float)Math.PI / 180)));
        double x = (double)sides * cos - (double)AHEAD * sin;
        double z = (double)AHEAD * cos + (double)sides * sin;
        double length = Math.max(0.01, Math.hypot(x, z));
        BlockPos ground = Spots.ground((BlockView)who.getEntityWorld(), MathHelper.floor((double)(who.getX() + x / length * far)), MathHelper.floor((double)(who.getZ() + z / length * far)), who.getBlockPos().getY(), 2, 1, who.getHeight());
        if (ground == null || Terrain.burning((BlockView)who.getEntityWorld(), ground) || Terrain.burning((BlockView)who.getEntityWorld(), ground.down())) {
            return null;
        }
        return ground;
    }

    private static boolean onPrepLine(BoryaEntity who, MobEntity m) {
        Vec3d offFrom = new Vec3d(who.getX(), who.getEyeY(), who.getZ());
        Vec3d to = new Vec3d(m.getX(), m.getEyeY(), m.getZ());
        for (PlayerEntity you : who.getEntityWorld().getPlayers()) {
            if (you.isSpectator() || !Fight.bothers((LivingEntity)you, offFrom, to)) continue;
            return true;
        }
        for (LivingEntity who2 : who.getEntityWorld().getEntitiesByClass(LivingEntity.class, new Box(offFrom, to).expand(1.0), toward -> {
            MobEntity mob;
            return toward != who && toward != m && toward.isAlive() && !(toward instanceof PlayerEntity) && (!(toward instanceof MobEntity) || !Enemies.angry(mob = (MobEntity)toward));
        })) {
            if (!Fight.bothers(who2, offFrom, to)) continue;
            return true;
        }
        return false;
    }

    private static boolean bothers(LivingEntity who2, Vec3d offFrom, Vec3d to) {
        Box circle = who2.getBoundingBox().expand(0.5);
        return circle.contains(offFrom) || circle.raycast(offFrom, to).isPresent();
    }

    private void shot(BoryaEntity who, MobEntity m, long now2) {
        who.clearActiveItem();
        this.readyIn = now2 + 10L;
        ItemStack BOW = who.getMainHandStack();
        PersistentProjectileEntity arrow = ProjectileUtil.createArrowProjectile((LivingEntity)who, (ItemStack)new ItemStack((ItemConvertible)Items.ARROW), (float)1.0f);
        arrow.pickupType = Gear.endless(BOW) ? PersistentProjectileEntity.PickupPermission.CREATIVE_ONLY : PersistentProjectileEntity.PickupPermission.ALLOWED;
        double whereToX = m.getX() - who.getX();
        double whereToZ = m.getZ() - who.getZ();
        double inFar = Math.max(0.01, Math.hypot(whereToX, whereToZ));
        arrow.refreshPositionAfterTeleport(who.getX() + whereToX / inFar * 0.5, who.getEyeY() - 0.2, who.getZ() + whereToZ / inFar * 0.5);
        whereToX = m.getX() - arrow.getX();
        whereToZ = m.getZ() - arrow.getZ();
        arrow.setVelocity(whereToX, m.getBodyY(0.3333) - arrow.getY() + Math.hypot(whereToX, whereToZ) * 0.2, whereToZ, 1.6f, 2.0f);
        who.playSound(SoundEvents.ENTITY_ARROW_SHOOT, 1.0f, 1.0f / (who.getEntityWorld().random.nextFloat() * 0.4f + 0.8f));
        who.getEntityWorld().spawnEntity((Entity)arrow);
        Gear.minusArrow(who, BOW);
        BOW.damage(1, who.getEntityWorld().random, null);
        if (who.getMainHandStack().isEmpty()) {
            McFriend.LOGGER.info("Боря: лук сломался");
            Remark.say2(who, Lines.FIGHT_BROKE, this, Set.of("лук"));
        } else if (!Gear.existsArrow(who)) {
            McFriend.LOGGER.info("Боря: стрелы кончились");
            Remark.say2(who, Lines.FIGHT_ARROW_NO, this);
        }
        BORYA_BEAT.put(m.getUuid(), who);
        this.alongBeat(m);
        this.myDamage.merge(m.getUuid(), Float.valueOf(3.0f), Float::sum);
        this.beat = true;
        ++this.hit2;
    }

    private void alongWillReach(BoryaEntity who, MobEntity m, long now2) {
        boolean droveOff;
        boolean shield;
        if (this.tookOutWith < 0L) {
            this.tookOutWith = now2;
        }
        if (now2 - this.tookOutWith > 200L) {
            McFriend.LOGGER.info("Боря: драка — {} не достать, бросаю", m.getName().getString());
            this.notTakeTo = now2 + 100L;
            this.ended = true;
            return;
        }
        BlockPos there2 = m.getBlockPos();
        boolean arrow2 = Enemies.arrow2(m);
        boolean onPrepHim = Fight.onPrepBorya2(who, m);
        boolean bl = shield = arrow2 && Gear.canShield(who);
        if (shield && onPrepHim && (Fight.aimed(m) || Fight.flies(who, m)) && who.gear().tookOutShield(who)) {
            who.liftsShield();
        } else if (!arrow2 && onPrepHim && (double)who.distanceTo((Entity)m) <= 4.0 && Gear.canShield(who) && who.gear().tookOutShield(who)) {
            who.liftsShield();
        } else {
            who.lowerItShield();
        }
        boolean bl2 = droveOff = this.whereTo == null || there2.getSquaredDistance((Vec3i)this.whereTo) > 2.25;
        if (droveOff && now2 - this.sentOffIn >= 10L) {
            this.sentOffIn = now2;
            this.whereTo = there2;
            who.hurry(true);
            who.caughtUp((double)who.distanceTo((Entity)m) > 6.0);
            who.WalkTo(there2);
        }
    }

    private boolean jump(BoryaEntity who, MobEntity m, long now2) {
        CreeperEntity creeper;
        if (!Gear.canJump(who) || now2 < this.withoutJumpTo || !who.isOnGround() || who.isTouchingWater() || who.isInLava() || who.isClimbing()) {
            return false;
        }
        if (m instanceof CreeperEntity && Enemies.hisses((MobEntity)(creeper = (CreeperEntity)m)) && !Fight.willManage(who, creeper, 12)) {
            return false;
        }
        double went = Fight.wentTowardShore(who, m);
        if (Fight.alongGround((LivingEntity)who, (LivingEntity)m) - went * 6.0 > 2.6 || Fight.tookOut(who, m, Fight.stepTowardShore(who, m, went))) {
            return false;
        }
        for (MobEntity z2 : who.enemy().angry2()) {
            if (z2 == m || !z2.isAlive() || !Fight.onPrepBorya2(who, z2) || !Fight.tookOut(who, z2, Fight.stepTowardShore(who, z2, Fight.wentTowardShore(who, z2)))) continue;
            return false;
        }
        BlockPos above = who.getBlockPos().up(2);
        if (!Terrain.passable((BlockView)who.getEntityWorld(), above) || !Terrain.passable((BlockView)who.getEntityWorld(), above.up())) {
            return false;
        }
        who.setSprinting(false);
        who.setVelocity(0.0, who.getVelocity().y, 0.0);
        this.leaving = 0;
        who.getJumpControl().setActive();
        this.jumpIn = now2;
        this.jumpOnPrep = who.getBlockPos();
        return true;
    }

    private static boolean falls(BoryaEntity who) {
        return Gear.canJump(who) && !who.isOnGround() && who.getVelocity().y < 0.0 && !who.isTouchingWater() && !who.isClimbing();
    }

    private boolean inJump(BoryaEntity who, MobEntity m, long now2) {
        if (who.isOnGround()) {
            return now2 - this.jumpIn <= 2L;
        }
        if (now2 - this.jumpIn > 16L) {
            this.jumpIn = -1L;
            return false;
        }
        if (now2 >= this.readyIn && who.getVelocity().y < 0.0 && Fight.alongGround((LivingEntity)who, (LivingEntity)m) <= 3.0 && who.canSee((Entity)m)) {
            who.lowerItShield();
            this.jumpIn = -1L;
            this.hit(who, m, now2, true);
            Fear.backInJump(who, (Entity)m, this.jumpOnPrep);
        }
        return true;
    }

    private static double wentTowardShore(BoryaEntity who, MobEntity m) {
        double dx = who.getX() - m.getX();
        double dz = who.getZ() - m.getZ();
        double far = Math.max(0.01, Math.hypot(dx, dz));
        return ((m.getX() - m.prevX) * dx + (m.getZ() - m.prevZ) * dz) / far;
    }

    private static double stepTowardShore(BoryaEntity who, MobEntity m, double went) {
        if (m.isAiDisabled() || Threat.onPrepWhomGen(m) != who) {
            return went;
        }
        double speed = m.getAttributeValue(EntityAttributes.GENERIC_MOVEMENT_SPEED);
        return Math.max(went, 2.158 * speed * speed);
    }

    private static boolean tookOut(BoryaEntity who, MobEntity m, double step2) {
        double dx = who.getX() - m.getX();
        double dz = who.getZ() - m.getZ();
        double far = Math.max(0.01, Math.hypot(dx, dz));
        double shift = Math.max(0.0, Math.min(far, step2 * 6.0));
        double aside = Math.sqrt(2.04) - 0.6 + 0.15;
        return m.getBoundingBox().offset(dx / far * shift, 0.0, dz / far * shift).expand(aside, 0.0, aside).intersects(who.getBoundingBox());
    }

    private static double alongGround(LivingEntity who2, LivingEntity to) {
        return Math.hypot(to.getX() - who2.getX(), to.getZ() - who2.getZ());
    }

    private void hit(BoryaEntity who, MobEntity m, long now2, boolean inJump) {
        PlayerEntity onPrep;
        LivingEntity livingEntity;
        this.readyIn = now2 + 12L;
        this.leaving = 8;
        who.swingHand(Hand.MAIN_HAND);
        float was = m.getHealth();
        ItemStack sword = who.getMainHandStack();
        boolean sword2 = Gear.tierSword(sword) > 0;
        float STRENGTH = sword2 ? Gear.damage(sword, (Entity)m) : 2.0f;
        boolean span = sword2 && Gear.canSpan(who);
        BORYA_BEAT.put(m.getUuid(), who);
        boolean creeper = m instanceof CreeperEntity;
        if (creeper) {
            this.bounceTo = now2 + 30L;
        }
        PlayerEntity wasThereOnPrep = (livingEntity = Threat.onPrepWhomGen(m)) instanceof PlayerEntity ? (onPrep = (PlayerEntity)livingEntity) : null;
        boolean landed = m.damage(DamageSource.mob((LivingEntity)who), inJump ? STRENGTH * 1.5f : STRENGTH);
        ActionLog.beat2(who, (Entity)m, landed, was, m.getHealth(), inJump);
        if (landed) {
            Fight.golemOnPrepYouDat(m, wasThereOnPrep);
        }
        if (landed) {
            World world;
            if (creeper) {
                m.takeKnockback(0.5f, who.getX() - m.getX(), who.getZ() - m.getZ());
            }
            who.onAttacking((Entity)m);
            if (inJump && (world = who.getEntityWorld()) instanceof ServerWorld) {
                ServerWorld world3 = (ServerWorld)world;
                world3.getChunkManager().sendToOtherNearbyPlayers((Entity)who, (Packet)new EntityAnimationS2CPacket((Entity)m, 4));
                who.playSound(SoundEvents.ENTITY_PLAYER_ATTACK_CRIT, 1.0f, 1.0f);
            } else {
                who.playSound(sword2 ? SoundEvents.ENTITY_PLAYER_ATTACK_STRONG : SoundEvents.ENTITY_PLAYER_ATTACK_WEAK, 1.0f, 1.0f);
            }
            this.myDamage.merge(m.getUuid(), Float.valueOf(Math.max(0.0f, was - m.getHealth())), Float::sum);
            this.alongBeat(m);
            this.beat = true;
            ++this.hit2;
            if (span) {
                this.span(who, m, STRENGTH);
            }
            if (sword2) {
                sword.damage(1, who.getEntityWorld().random, null);
                if (who.getMainHandStack().isEmpty()) {
                    McFriend.LOGGER.info("Боря: меч сломался");
                    Remark.say2(who, Lines.FIGHT_BROKE, this, Set.of("меч"));
                    who.gear().tookOutSword(who, (Entity)m);
                }
            }
        }
    }

    private void span(BoryaEntity who, MobEntity m, float STRENGTH) {
        boolean grazes = false;
        for (MobEntity other2 : who.getEntityWorld().getEntitiesByClass(MobEntity.class, m.getBoundingBox().expand(1.0, 0.25, 1.0), d3 -> d3 != m && d3.isAlive() && Enemies.angry(d3))) {
            PlayerEntity thatOne;
            PlayerEntity otherOnPrep;
            LivingEntity onPrep = Threat.onPrepWhomGen(other2);
            if (onPrep != who && !(onPrep instanceof PlayerEntity) || who.squaredDistanceTo((Entity)other2) > 9.0) continue;
            float was = other2.getHealth();
            BORYA_BEAT.put(other2.getUuid(), who);
            LivingEntity livingEntity = Threat.onPrepWhomGen(other2);
            PlayerEntity playerEntity = otherOnPrep = livingEntity instanceof PlayerEntity ? (thatOne = (PlayerEntity)livingEntity) : null;
            if (!other2.damage(DamageSource.mob((LivingEntity)who), STRENGTH / 2.0f)) continue;
            Fight.golemOnPrepYouDat(other2, otherOnPrep);
            other2.takeKnockback(0.4f, who.getX() - other2.getX(), who.getZ() - other2.getZ());
            this.myDamage.merge(other2.getUuid(), Float.valueOf(Math.max(0.0f, was - other2.getHealth())), Float::sum);
            this.alongBeat(other2);
            grazes = true;
        }
        if (grazes && who.getEntityWorld() instanceof ServerWorld) {
            ServerWorld world3 = (ServerWorld)who.getEntityWorld();
            double whereToX = m.getX() - who.getX();
            double whereToZ = m.getZ() - who.getZ();
            double far = Math.max(0.01, Math.hypot(whereToX, whereToZ));
            who.playSound(SoundEvents.ENTITY_PLAYER_ATTACK_SWEEP, 1.0f, 1.0f);
            world3.spawnParticles((ParticleEffect)ParticleTypes.SWEEP_ATTACK, who.getX() + whereToX / far, who.getBodyY(0.5), who.getZ() + whereToZ / far, 0, whereToX / far, 0.0, whereToZ / far, 0.0);
        }
    }

    private boolean grazes(BoryaEntity who, MobEntity m, long now2) {
        if (!this.beat || !(Threat.onPrepWhomGen(m) instanceof PlayerEntity) || !Confidence.close(m) || m.getAttributeInstance(EntityAttributes.GENERIC_ATTACK_DAMAGE) == null || Fight.golemWhole(m)) {
            return false;
        }
        if (this.grazesIn < 0L) {
            this.grazesIn = now2 + 60L + (long)who.getEntityWorld().random.nextInt(41);
        }
        if (now2 < this.grazesIn) {
            return false;
        }
        this.grazesIn = now2 + 60L + (long)who.getEntityWorld().random.nextInt(41);
        float corner2 = (float)(Math.atan2(who.getZ() - m.getZ(), who.getX() - m.getX()) * 180.0 / Math.PI) - 90.0f;
        m.yaw = corner2;
        m.setHeadYaw(corner2);
        m.setBodyYaw(corner2);
        m.swingHand(Hand.MAIN_HAND);
        boolean landed = m.tryAttack((Entity)who);
        McFriend.LOGGER.info("Боря: {} на тебе задел меня, попал {}, здоровье {}", new Object[]{m.getName().getString(), landed, String.format(Locale.ROOT, "%.1f", Float.valueOf(who.getHealth()))});
        return landed;
    }

    static boolean golemWhole(MobEntity m) {
        return m instanceof IronGolemEntity && m.getHealth() > m.getMaxHealth() / 2.0f;
    }

    private static void golemOnPrepYouDat(MobEntity m, PlayerEntity wasThereOnPrep) {
        if (wasThereOnPrep == null || !wasThereOnPrep.isAlive() || !Fight.golemWhole(m)) {
            return;
        }
        m.setAttacker((LivingEntity)wasThereOnPrep);
        if (m instanceof Angerable) {
            Angerable angry = (Angerable)m;
            angry.setAngryAt(wasThereOnPrep.getUuid());
        }
        m.setTarget((LivingEntity)wasThereOnPrep);
    }

    private void enemy(BoryaEntity who, MobEntity m, long now2) {
        LivingEntity must;
        boolean behindByYou;
        PlayerEntity you = who.getEntityWorld().getClosestPlayer((Entity)who, 32.0);
        float my = this.myDamage.getOrDefault(m.getUuid(), Float.valueOf(0.0f)).floatValue();
        float your = you == null ? 0.0f : YOUR_DAMAGE.getOrDefault(m.getUuid(), Float.valueOf(0.0f)).floatValue();
        boolean bl = behindByYou = this.fromBehindBackN && you != null && you.isAlive();
        if (my <= 0.0f && your <= 0.0f && !behindByYou) {
            this.onPrepWhomGen = Threat.onPrepWhomGen(m);
            return;
        }
        must = your > my || behindByYou ? you : who;
        if (must == who && you != null && Fight.golemWhole(m)) {
            must = you;
        }
        if (behindByYou) {
            for (MobEntity other : who.enemy().angry2()) {
                if (other == m || !other.isAlive() || other.getTarget() != who || !Confidence.close(other)) continue;
                other.setTarget((LivingEntity)you);
            }
        }
        if (must != this.onPrepWhomGen) {
            boolean behindBackN;
            boolean bl2 = behindBackN = you != null && (double)who.distanceTo((Entity)you) < 3.0;
            if (this.onPrepWhomGen == null || !this.onPrepWhomGen.isAlive() || now2 - this.againKeyIn >= (long)(behindBackN ? 20 : 100)) {
                this.onPrepWhomGen = must;
                this.againKeyIn = now2;
            }
        }
        if (this.onPrepWhomGen != null && this.onPrepWhomGen.isAlive() && m.getTarget() != this.onPrepWhomGen) {
            m.setTarget(this.onPrepWhomGen);
        }
    }

    private void victory(BoryaEntity who) {
        this.ended = true;
        boolean more = this.fromBehindBackN && !Fight.angryNo(who);
        double wasHarder = this.harder;
        if (this.beat && !this.creeperDashed) {
            boolean inPlace = this.goals2 != null && YOUR_DAMAGE.containsKey(this.goals2.getUuid());
            McFriend.LOGGER.info("Боря: драка кончилась, ударов {}, злых {}, здоровье {}{}", new Object[]{this.hit2, this.broken.size(), String.format(Locale.ROOT, "%.1f", Float.valueOf(who.getHealth())), inPlace ? ", вместе с тобой" : ""});
            HashSet<String> mark2 = new HashSet<String>();
            mark2.add(Confidence.tone(this.harder));
            mark2.add(this.broken.size() > 1 ? "много злых" : "один злой");
            if (inPlace) {
                mark2.add("вместе");
            }
            if (this.groupBroken.size() == 1 && (this.groupBroken.contains("крипер") || this.groupBroken.contains("скелет") || this.groupBroken.contains("ведьма"))) {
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
        return who.enemy().angry2().stream().noneMatch(m -> m.isAlive() && (double)m.distanceTo((Entity)who) <= 40.0);
    }

    private void throwName(BoryaEntity who, MobEntity m, boolean offFromHit) {
        this.ended = true;
        long now2 = who.getEntityWorld().getTime();
        this.notTakeTo = now2 + 100L;
        this.runBehindBackNWith = now2;
        HashSet<String> mark2 = new HashSet<String>(Enemies.aboutIt(m));
        mark2.add(offFromHit || who.getHealth() < who.getMaxHealth() * 0.6f ? "ранен" : "ещё");
        boolean helped = this.beat && YOUR_DAMAGE.containsKey(m.getUuid());
        McFriend.LOGGER.info("Боря: бросаю драку — сумма {} из {}, здоровье {}", new Object[]{String.format(Locale.ROOT, "%.1f", Confidence.sum(who, m)), String.format(Locale.ROOT, "%.1f", Confidence.stock(who)), String.format(Locale.ROOT, "%.1f", Float.valueOf(who.getHealth()))});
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
        this.withBeatIn = !this.ended && who.tasks().pushesOut() == null ? who.getEntityWorld().getTime() : -1L;
        this.toDeaths = false;
        if (who.isUsingItem()) {
            who.clearActiveItem();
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

    static {
        BORYA_BEAT = new ConcurrentHashMap<UUID, BoryaEntity>();
        YOUR_DAMAGE = new ConcurrentHashMap<UUID, Float>();
        CREEPER_BRAWL = new ConcurrentHashMap<UUID, Long>();
    }

    private static enum Side {
        CANNOT,
        EVENLY,
        STAIR;

    }
}

