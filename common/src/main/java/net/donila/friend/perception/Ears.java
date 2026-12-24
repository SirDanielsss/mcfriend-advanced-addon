package net.donila.friend.perception;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.function.Predicate;
import net.minecraft.core.Holder;
import net.minecraft.core.Holder.Reference;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Entity.RemovalReason;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.item.PrimedTnt;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.vehicle.AbstractMinecart;
import net.minecraft.world.entity.vehicle.MinecartTNT;
import net.minecraft.world.level.gameevent.EntityPositionSource;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.gameevent.GameEvent.Context;
import net.minecraft.world.level.gameevent.GameEventListener;
import net.minecraft.world.level.gameevent.PositionSource;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public final class Ears implements GameEventListener {
    private static final ThreadLocal<Vec3> FIREWORK_ORIGIN = new ThreadLocal<>();
    public static final int LISTEN2 = 16;
    private static final int REMEMBERS = 100;
    private static final int NOT_MORE = 32;
    private final PositionSource where;
    private final ArrayDeque<Ears.Sound> sound = new ArrayDeque<>();
    private static final List<Reference<GameEvent>> LISTEN = List.of(
        GameEvent.EXPLODE, GameEvent.PRIME_FUSE, GameEvent.BLOCK_DESTROY, GameEvent.BLOCK_PLACE, GameEvent.ENTITY_PLACE, GameEvent.CONTAINER_OPEN, GameEvent.BLOCK_OPEN, GameEvent.EAT
    );
    public static final int LIGHTNING_LISTEN = 48;
    public static final int BLAST_LISTEN = 25;
    private final List<Entity> hereHere = new ArrayList<>();
    private final LinkedHashSet<Integer> lightning = new LinkedHashSet<>();

    public Ears(Entity who) {
        this.where = new EntityPositionSource(who, 1.0F);
    }

    public PositionSource getListenerSource() {
        return this.where;
    }

    public int getListenerRadius() {
        return 16;
    }

    private static boolean listen(Holder<GameEvent> what) {
        for (Reference<GameEvent> which2 : LISTEN) {
            if (what.is(which2.key())) {
                return true;
            }
        }

        return false;
    }

    public void blast(Entity who) {
        if (who.level() instanceof ServerLevel world3) {
            long var8 = world3.getGameTime();

            for (Entity wasThere : this.hereHere) {
                if (wasThere.getRemovalReason() == RemovalReason.DISCARDED) {
                    Vec3 where = wasThere.position();
                    if (!this.exists(var8, z2 -> z2.thisName(GameEvent.EXPLODE) && var8 - z2.whenName() <= 2L && z2.where().distanceTo(where) < 4.0)) {
                        this.remember(new Ears.Sound(GameEvent.EXPLODE, where, wasThere, var8));
                    }
                }
            }

            this.hereHere.clear();
            this.hereHere.addAll(world3.getEntities(who, who.getBoundingBox().inflate(25.0), who2 -> who2.distanceTo(who) <= 25.0F && dashed(who2)));
        }
    }

    private static boolean dashed(Entity who2) {
        if (!who2.isAlive()) {
            return false;
        } else if (who2 instanceof PrimedTnt tnt) {
            return tnt.getFuse() <= 2;
        } else {
            return who2 instanceof Creeper creeper
                ? creeper.getSwelling(1.0F) >= 1.0F
                : who2 instanceof MinecartTNT minecart && minecart.isPrimed() && minecart.getFuse() <= 2;
        }
    }

    public void sky(Entity who) {
        if (who.level() instanceof ServerLevel world3) {
            for (LightningBolt hit : world3.getEntitiesOfClass(
                LightningBolt.class, who.getBoundingBox().inflate(48.0), hitValue -> hitValue.isAlive() && hitValue.distanceTo(who) <= 48.0F
            )) {
                if (this.lightning.add(hit.getId())) {
                    while (this.lightning.size() > 16) {
                        Iterator<Integer> i2 = this.lightning.iterator();
                        i2.next();
                        i2.remove();
                    }

                    this.remember(new Ears.Sound(GameEvent.LIGHTNING_STRIKE, hit.position(), hit, world3.getGameTime()));
                }
            }
        }
    }

    public static void emitFirework(Vec3 position, Runnable emit) {
        Vec3 previous = FIREWORK_ORIGIN.get();
        FIREWORK_ORIGIN.set(position);
        try {
            emit.run();
        } finally {
            if (previous == null) {
                FIREWORK_ORIGIN.remove();
            } else {
                FIREWORK_ORIGIN.set(previous);
            }
        }
    }

    public boolean handleGameEvent(ServerLevel world, Holder<GameEvent> event, Context emitter, Vec3 emitterPos) {
        if (event.is(GameEvent.EXPLODE) && emitterPos.equals(FIREWORK_ORIGIN.get())) {
            return false;
        }
        if (!listen(event)) {
            return false;
        }

        if (event.is(GameEvent.ENTITY_PLACE)) {
            Entity source = emitter.sourceEntity();
            Entity placed = source instanceof AbstractMinecart ? source : world.getEntitiesOfClass(
                    AbstractMinecart.class, new AABB(emitterPos, emitterPos).inflate(1.0),
                    cart -> cart.isAlive() && cart.tickCount == 0 && cart.distanceToSqr(emitterPos) <= 1.0)
                .stream().min(Comparator.comparingDouble(cart -> cart.distanceToSqr(emitterPos))).orElse(null);
            if (!(placed instanceof MinecartTNT cart) || cart.isPrimed()) {
                return false;
            }
            this.remember(new Ears.Sound(event, cart.position(), source, world.getGameTime(), cart));
            return true;
        }

        this.remember(new Ears.Sound(event, emitterPos, emitter.sourceEntity(), world.getGameTime()));
        return true;
    }

    private void remember(Ears.Sound z2) {
        this.forgets(z2.whenName());
        this.sound.addLast(z2);

        while (this.sound.size() > 32) {
            this.sound.removeFirst();
        }
    }

    public boolean exists(long now2, Predicate<Ears.Sound> which2) {
        this.forgets(now2);

        for (Ears.Sound z2 : this.sound) {
            if (which2.test(z2)) {
                return true;
            }
        }

        return false;
    }

    public Ears.Sound found(long now2, Predicate<Ears.Sound> which2) {
        this.forgets(now2);

        for (Ears.Sound z2 : this.sound) {
            if (which2.test(z2)) {
                return z2;
            }
        }

        return null;
    }

    public Ears.Sound take2(long now2, Predicate<Ears.Sound> which2) {
        this.forgets(now2);
        Iterator<Ears.Sound> i2 = this.sound.iterator();

        while (i2.hasNext()) {
            Ears.Sound z2 = i2.next();
            if (which2.test(z2)) {
                i2.remove();
                return z2;
            }
        }

        return null;
    }

    private void forgets(long now2) {
        while (!this.sound.isEmpty() && now2 - this.sound.peekFirst().whenName() > 100L) {
            this.sound.removeFirst();
        }
    }

    public static String word(Holder<GameEvent> what) {
        return what.unwrapKey().<ResourceLocation>map(ResourceKey::location).map(Object::toString).orElse("?");
    }

    public record Sound(Holder<GameEvent> what, Vec3 where, Entity who2, long whenName, MinecartTNT placedCart) {
        public Sound(Holder<GameEvent> what, Vec3 where, Entity who2, long whenName) {
            this(what, where, who2, whenName, null);
        }

        public boolean thisName(Reference<GameEvent> which2) {
            return this.what.is(which2.key());
        }
    }
}
