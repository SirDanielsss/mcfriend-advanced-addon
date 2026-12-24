package net.donila.friend.task;

import java.lang.reflect.Method;
import java.util.Map;
import java.util.Optional;
import java.util.WeakHashMap;
import java.util.function.Supplier;
import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.module.FriendModule;
import net.donila.friend.module.FriendModules;
import net.donila.friend.skills.BoryaSkills;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.Container;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public final class TaczCombat implements FriendModule {
    private static final String ID = "tacz";
    private static final double MAX_RANGE = 16;
    private static TaczCombat active;
    private static boolean magazineAccess;
    private final Map<BoryaEntity, Firing> firing = new WeakHashMap<>();
    private GunApi api;

    public static void register() {
        active = null;
        FriendModules.define(ID, "false");
        FriendModules.register(ID, ID, TaczCombat::new);
    }

    @Override
    public String id() {
        return ID;
    }

    @Override
    public void init() {
        try {
            api = new GunApi();
            active = this;
            McFriend.LOGGER.info("TaCZ combat API ready");
        } catch (ReflectiveOperationException | LinkageError error) {
            McFriend.LOGGER.warn("TaCZ combat API unavailable", error);
        }
    }

    public static boolean available() {
        return active != null && FriendModules.option(ID, false);
    }

    public static void enableMagazineAccess() {
        magazineAccess = true;
    }

    public static boolean exposesAmmo(BoryaEntity who) {
        TaczCombat module = active;
        return magazineAccess && module != null && FriendModules.option(ID, false)
            && module.firing.containsKey(who) && !who.level().isClientSide && who.isAlive()
            && module.firing.get(who).gun == who.getMainHandItem();
    }

    public static boolean compatibleAmmo(BoryaEntity who, ItemStack stack) {
        if (!exposesAmmo(who) || stack.isEmpty()) return false;
        try {
            return active.api.matches(who.getMainHandItem(), stack);
        } catch (ReflectiveOperationException | LinkageError error) {
            active = null;
            McFriend.LOGGER.warn("TaCZ ammo bridge disabled after API failure", error);
            return false;
        }
    }

    static boolean attack(BoryaEntity who, Mob target, long now) {
        TaczCombat module = active;
        if (!available() || !BoryaSkills.learned(BoryaSkills.TACZ_SINGLE)
            || who.isInWater() || !who.onGround() || !(target instanceof Enemy) || !target.isAlive()
            || target.isAlliedTo(who)) return false;
        try {
            if (safeShot(who, target)) {
                if (magazineAccess && module.api.reloading(who)) module.api.cancelReload.invoke(who);
                return module.tryShot(who, target, now, BoryaSkills.learned(BoryaSkills.TACZ_SEQUENCE));
            }
            return magazineAccess && BoryaSkills.learned(BoryaSkills.TACZ_RELOAD) && !who.hasLineOfSight(target)
                && who.distanceTo(target) >= 5 && who.distanceTo(target) <= MAX_RANGE
                && module.reloadInCover(who, now);
        } catch (ReflectiveOperationException | LinkageError error) {
            active = null;
            McFriend.LOGGER.warn("TaCZ combat disabled after API failure", error);
            return false;
        }
    }

    private boolean reloadInCover(BoryaEntity who, long now) throws ReflectiveOperationException {
        ItemStack held = who.getMainHandItem();
        if (!api.operator.isInstance(who) || who.hasBagOverflow() || !api.supports(held) || api.hasRounds(held)) return false;
        Firing state = firing.computeIfAbsent(who, unused -> new Firing());
        if (state.gun != held) {
            api.draw.invoke(who, (Supplier<ItemStack>) who::getMainHandItem);
            state.gun = held;
            state.shots = 0;
            state.next = now + 12;
        }
        if (api.reloading(who)) {
            who.stop();
            return true;
        }
        if (!(boolean) api.canReload.invoke(held.getItem(), who, held)) return false;
        who.stop();
        if (now >= state.next) {
            api.reload.invoke(who);
            state.next = now + 10;
        }
        return true;
    }

    private boolean tryShot(BoryaEntity who, Mob target, long now, boolean sequence) throws ReflectiveOperationException {
        if (!api.operator.isInstance(who)) return false;
        ItemStack held = who.getMainHandItem();
        if (!api.supports(held)) {
            if (!held.isEmpty() || who.hasBagOverflow()) return false;
            Container bag = who.bag();
            for (int slot = 0; slot < net.donila.friend.skills.BoryaSkills.bagSlots(); slot++) {
                ItemStack candidate = bag.getItem(slot);
                if (api.supports(candidate) && api.hasRounds(candidate)) {
                    held = candidate;
                    bag.setItem(slot, ItemStack.EMPTY);
                    who.setItemInHand(InteractionHand.MAIN_HAND, held);
                    bag.setChanged();
                    break;
                }
            }
        }
        if (!api.supports(held) || !api.hasRounds(held)) return false;

        Firing state = firing.computeIfAbsent(who, unused -> new Firing());
        if (state.gun != held) {
            api.draw.invoke(who, (Supplier<ItemStack>) who::getMainHandItem);
            state.gun = held;
            state.shots = 0;
            state.next = now + 12;
        }

        who.stop();
        who.getLookControl().setLookAt(target, 30F, 30F);
        if (now < state.next) return true;
        Vec3 aim = target.getBoundingBox().getCenter().subtract(who.getEyePosition());
        float pitch = (float) Math.toDegrees(-Math.atan2(aim.y, Math.hypot(aim.x, aim.z)));
        float yaw = (float) Math.toDegrees(Math.atan2(aim.z, aim.x)) - 90F;
        Object result = api.shoot.invoke(who, (Supplier<Float>) () -> pitch, (Supplier<Float>) () -> yaw);
        String status = ((Enum<?>) result).name();
        if (status.equals("NEED_BOLT")) {
            api.bolt.invoke(who);
            state.next = now + 8;
            return true;
        }
        if (status.equals("IS_DRAWING") || status.equals("COOL_DOWN") || status.equals("IS_BOLTING")) {
            state.next = now + 4;
            return true;
        }
        if (!status.equals("SUCCESS")) {
            state.next = now + 20;
            return false;
        }
        if (sequence && ++state.shots < 3) {
            state.next = now + 5;
        } else {
            state.shots = 0;
            state.next = now + 24;
        }
        return true;
    }

    private static boolean safeShot(BoryaEntity who, Mob target) {
        double distance = who.distanceTo(target);
        if (!(target instanceof Enemy) || !target.isAlive() || target.isAlliedTo(who)
            || distance < 4 || distance > MAX_RANGE || !who.hasLineOfSight(target)) return false;
        Vec3 from = who.getEyePosition().add(0, -0.1, 0);
        Vec3 direction = target.getBoundingBox().getCenter().subtract(from).normalize();
        Vec3 beyond = from.add(direction.scale(32));
        AABB corridor = new AABB(from, beyond).inflate(3D);
        for (LivingEntity entity : who.level().getEntitiesOfClass(LivingEntity.class, corridor,
            entity -> entity != who && entity != target && entity.isAlive() && !entity.isSpectator()
                && (!(entity instanceof Enemy) || entity.isAlliedTo(who)))) {
            AABB bounds = entity.getBoundingBox().inflate(2);
            if (bounds.contains(from) || bounds.clip(from, beyond).isPresent()) return false;
        }
        return true;
    }

    private static final class Firing {
        private ItemStack gun = ItemStack.EMPTY;
        private long next;
        private int shots;
    }

    private static final class GunApi {
        private final Class<?> operator = Class.forName("com.tacz.guns.api.entity.IGunOperator");
        private final Class<?> gun = Class.forName("com.tacz.guns.api.item.gun.AbstractGunItem");
        private final Method draw = operator.getMethod("draw", Supplier.class);
        private final Method bolt = operator.getMethod("bolt");
        private final Method reload = operator.getMethod("reload");
        private final Method cancelReload = operator.getMethod("cancelReload");
        private final Method reloadState = operator.getMethod("getSynReloadState");
        private final Method reloadStateType = reloadState.getReturnType().getMethod("getStateType");
        private final Method reloading = reloadStateType.getReturnType().getMethod("isReloading");
        private final Method canReload = gun.getMethod("canReload", LivingEntity.class, ItemStack.class);
        private final Class<?> cartridge = Class.forName("com.tacz.guns.api.item.IAmmo");
        private final Class<?> ammoBox = Class.forName("com.tacz.guns.api.item.IAmmoBox");
        private final Method matchesCartridge = cartridge.getMethod("isAmmoOfGun", ItemStack.class, ItemStack.class);
        private final Method matchesBox = ammoBox.getMethod("isAmmoBoxOfGun", ItemStack.class, ItemStack.class);
        private final Method boxCreative = ammoBox.getMethod("isCreative", ItemStack.class);
        private final Method boxCount = ammoBox.getMethod("getAmmoCount", ItemStack.class);
        private final Method shoot = operator.getMethod("shoot", Supplier.class, Supplier.class);
        private final Method gunId = gun.getMethod("getGunId", ItemStack.class);
        private final Method ammo = gun.getMethod("getCurrentAmmoCount", ItemStack.class);
        private final Method chambered = gun.getMethod("hasBulletInBarrel", ItemStack.class);
        private final Method dummy = gun.getMethod("useDummyAmmo", ItemStack.class);
        private final Method inventoryAmmo = gun.getMethod("useInventoryAmmo", ItemStack.class);
        private final Method mode = gun.getMethod("getFireMode", ItemStack.class);
        private final Method lookup = Class.forName("com.tacz.guns.api.TimelessAPI")
            .getMethod("getCommonGunIndex", ResourceLocation.class);

        private GunApi() throws ReflectiveOperationException {}

        private boolean reloading(BoryaEntity borya) throws ReflectiveOperationException {
            return operator.isInstance(borya)
                && (boolean) reloading.invoke(reloadStateType.invoke(reloadState.invoke(borya)));
        }

        private boolean matches(ItemStack gunStack, ItemStack possibleAmmo) throws ReflectiveOperationException {
            Object item = possibleAmmo.getItem();
            if (cartridge.isInstance(item)) return (boolean) matchesCartridge.invoke(item, gunStack, possibleAmmo);
            return ammoBox.isInstance(item) && !(boolean) boxCreative.invoke(item, possibleAmmo)
                && (int) boxCount.invoke(item, possibleAmmo) > 0 && (boolean) matchesBox.invoke(item, gunStack, possibleAmmo);
        }

        private boolean supports(ItemStack stack) throws ReflectiveOperationException {
            if (stack.isEmpty() || !gun.isInstance(stack.getItem())) return false;
            Object item = stack.getItem();
            ResourceLocation key = (ResourceLocation) gunId.invoke(item, stack);
            if (key == null || !key.getNamespace().equals("tacz") || !key.getPath().equals("glock_17") || Boolean.TRUE.equals(dummy.invoke(item, stack))
                || Boolean.TRUE.equals(inventoryAmmo.invoke(item, stack))
                || !((Enum<?>) mode.invoke(item, stack)).name().equals("SEMI")) return false;
            var index = (Optional<?>) lookup.invoke(null, key);
            return index.isPresent();
        }

        private boolean hasRounds(ItemStack stack) throws ReflectiveOperationException {
            Object item = stack.getItem();
            return (int) ammo.invoke(item, stack) > 0 || (boolean) chambered.invoke(item, stack);
        }
    }
}
