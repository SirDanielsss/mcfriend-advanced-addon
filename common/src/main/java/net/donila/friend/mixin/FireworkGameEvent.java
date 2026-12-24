package net.donila.friend.mixin;

import net.donila.friend.perception.Ears;
import net.minecraft.core.Holder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.projectile.FireworkRocketEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.gameevent.GameEvent;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(FireworkRocketEntity.class)
abstract class FireworkGameEvent extends Projectile {
    protected FireworkGameEvent(EntityType<? extends Projectile> type, Level level) {
        super(type, level);
    }

    @Override
    public void gameEvent(Holder<GameEvent> event, Entity source) {
        if (event.is(GameEvent.EXPLODE)) {
            Ears.emitFirework(position(), () -> super.gameEvent(event, source));
            return;
        }
        super.gameEvent(event, source);
    }
}
