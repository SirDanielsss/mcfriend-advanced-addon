/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.perception;
import net.minecraft.world.event.GameEvent;
import net.minecraft.world.event.PositionSource;
import net.minecraft.world.event.EntityPositionSource;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.function.Predicate;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LightningEntity;
import net.minecraft.entity.TntEntity;
import net.minecraft.entity.mob.CreeperEntity;
import net.minecraft.entity.projectile.FireworkRocketEntity;
import net.minecraft.entity.vehicle.TntMinecartEntity;
import net.minecraft.util.registry.RegistryKey;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import net.minecraft.world.event.listener.GameEventListener;

public final class Ears
implements GameEventListener {
    public static final int LISTEN2 = 16;
    private static final int REMEMBERS = 100;
    private static final int NOT_MORE = 32;
    private final PositionSource where;
    private final ArrayDeque<Sound> sound = new ArrayDeque();
    private static final List<RegistryEntry.Reference<GameEvent>> LISTEN = List.of(GameEvent.EXPLODE, GameEvent.PRIME_FUSE, GameEvent.BLOCK_DESTROY, GameEvent.BLOCK_PLACE, GameEvent.CONTAINER_OPEN, GameEvent.BLOCK_OPEN, GameEvent.EAT);
    public static final int LIGHTNING_LISTEN = 48;
    public static final int BLAST_LISTEN = 25;
    private final List<Entity> hereHere = new ArrayList<Entity>();
    private final LinkedHashSet<Integer> lightning = new LinkedHashSet();

    public Ears(Entity who) {
        this.where = new EntityPositionSource(who, 1.0f);
    }

    public PositionSource getPositionSource() {
        return this.where;
    }

    public int getRange() {
        return 16;
    }

    private static boolean listen(RegistryEntry<GameEvent> what) {
        for (RegistryEntry.Reference<GameEvent> which2 : LISTEN) {
            if (!what.matchesKey(which2.registryKey())) continue;
            return true;
        }
        return false;
    }

    public void blast(Entity who) {
        World world = who.getEntityWorld();
        if (!(world instanceof ServerWorld)) {
            return;
        }
        ServerWorld world3 = (ServerWorld)world;
        long now2 = world3.getTime();
        for (Entity wasThere : this.hereHere) {
            Vec3d where = wasThere.getPos();
            if (!wasThere.removed || this.exists(now2, z2 -> z2.thisName((RegistryEntry.Reference<GameEvent>)GameEvent.EXPLODE) && now2 - z2.whenName() <= 2L && z2.where().distanceTo(where) < 4.0)) continue;
            this.remember(new Sound((RegistryEntry<GameEvent>)GameEvent.EXPLODE, where, wasThere, now2));
        }
        this.hereHere.clear();
        this.hereHere.addAll(world3.getOtherEntities(who, who.getBoundingBox().expand(25.0), who2 -> who2.distanceTo(who) <= 25.0f && Ears.dashed(who2)));
    }

    private static boolean dashed(Entity who2) {
        TntMinecartEntity minecart;
        if (!who2.isAlive()) {
            return false;
        }
        if (who2 instanceof TntEntity) {
            TntEntity tnt = (TntEntity)who2;
            return tnt.getFuse() <= 2;
        }
        if (who2 instanceof CreeperEntity) {
            CreeperEntity creeper = (CreeperEntity)who2;
            return creeper.getClientFuseTime(1.0f) >= 1.0f;
        }
        return who2 instanceof TntMinecartEntity && (minecart = (TntMinecartEntity)who2).isPrimed() && minecart.getFuseTicks() <= 2;
    }

    public void sky(Entity who) {
        World world = who.getEntityWorld();
        if (!(world instanceof ServerWorld)) {
            return;
        }
        ServerWorld world3 = (ServerWorld)world;
        List<LightningEntity> hit2 = world3.getEntitiesByClass(LightningEntity.class, who.getBoundingBox().expand(48.0), hit -> hit.isAlive() && hit.distanceTo(who) <= 48.0f);
        for (LightningEntity hit22 : hit2) {
            if (!this.lightning.add(hit22.getEntityId())) continue;
            while (this.lightning.size() > 16) {
                Iterator<Integer> i2 = this.lightning.iterator();
                i2.next();
                i2.remove();
            }
            this.remember(new Sound((RegistryEntry<GameEvent>)GameEvent.LIGHTNING_STRIKE, hit22.getPos(), (Entity)hit22, world3.getTime()));
        }
    }

    public boolean listen(ServerWorld world, RegistryEntry<GameEvent> event, GameEvent.Emitter emitter, Vec3d emitterPos) {
        if (!Ears.listen(event) || (event.matchesKey(GameEvent.EXPLODE.registryKey())
                && emitter.sourceEntity() instanceof FireworkRocketEntity)) {
            return false;
        }
        this.remember(new Sound(event, emitterPos, emitter.sourceEntity(), world.getTime()));
        return true;
    }

    private void remember(Sound z2) {
        this.forgets(z2.whenName());
        this.sound.addLast(z2);
        while (this.sound.size() > 32) {
            this.sound.removeFirst();
        }
    }

    public boolean exists(long now2, Predicate<Sound> which2) {
        this.forgets(now2);
        for (Sound z2 : this.sound) {
            if (!which2.test(z2)) continue;
            return true;
        }
        return false;
    }

    public Sound found(long now2, Predicate<Sound> which2) {
        this.forgets(now2);
        for (Sound z2 : this.sound) {
            if (!which2.test(z2)) continue;
            return z2;
        }
        return null;
    }

    public Sound take2(long now2, Predicate<Sound> which2) {
        this.forgets(now2);
        Iterator<Sound> i2 = this.sound.iterator();
        while (i2.hasNext()) {
            Sound z2 = i2.next();
            if (!which2.test(z2)) continue;
            i2.remove();
            return z2;
        }
        return null;
    }

    private void forgets(long now2) {
        while (!this.sound.isEmpty() && now2 - this.sound.peekFirst().whenName() > 100L) {
            this.sound.removeFirst();
        }
    }

    public static String word(RegistryEntry<GameEvent> what) {
        return what.getKey().map(RegistryKey::getValue).map(Object::toString).orElse("?");
    }

    public record Sound(RegistryEntry<GameEvent> what, Vec3d where, Entity who2, long whenName) {
        public boolean thisName(RegistryEntry.Reference<GameEvent> which2) {
            return this.what.matchesKey(which2.registryKey());
        }
    }
}

