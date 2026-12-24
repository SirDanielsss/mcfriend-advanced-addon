package net.donila.friend.module.exposure;

import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.Function;
import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.module.FriendModule;
import net.donila.friend.module.FriendModules;
import net.donila.friend.platform.Platform;
import net.donila.friend.talk.Remark;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.decoration.HangingEntity;
import net.minecraft.world.entity.decoration.ItemFrame;
import net.minecraft.tags.BiomeTags;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

public final class ExposureModule implements FriendModule {
    private static final String ID = "exposure";
    private static final String SOURCE = "io.github.mortuusars.exposure.";
    private static final String SUBJECTS = "mcfriend_subjects";
    private static final String RECORDED = "mcfriend.exposure.last:";
    private static Function<ItemStack, CompoundTag> legacyPhotographTag;

    private final Map<BoryaEntity, Set<String>> noticedPhotographs = new WeakHashMap<>();

    @Override public String id() { return ID; }

    public static void register(BiConsumer<Class<?>, Consumer<Object>> subscribe, String loader) {
        register(subscribe, loader, null);
    }

    public static void register(BiConsumer<Class<?>, Consumer<Object>> subscribe, String loader,
                                Function<ItemStack, CompoundTag> legacyTag) {
        legacyPhotographTag = legacyTag;
        FriendModules.register(ID, ID, () -> {
            try {
                if (subscribe == null) {
                    fabric("ModifyFrameExtraDataCallback", args -> addMetadata((List<?>)args[4], (CompoundTag)args[5]));
                    fabric("FrameAddedCallback", args -> record(args[0], args[2], (List<?>)args[4]));
                } else {
                    String prefix = SOURCE + loader + ".api.event.";
                    Class<?> added = Class.forName(prefix + "FrameAddedEvent");
                    if (legacyTag != null) {
                        subscribe.accept(Class.forName(prefix + "ModifyFrameDataEvent"), ExposureModule::legacyMetadataEvent);
                        subscribe.accept(added, ExposureModule::legacyAddedEvent);
                    } else {
                        subscribe.accept(Class.forName(prefix + "ModifyFrameExtraDataEvent"), ExposureModule::metadataEvent);
                        subscribe.accept(added, ExposureModule::addedEvent);
                    }
                }
            } catch (ReflectiveOperationException | LinkageError | RuntimeException e) {
                McFriend.LOGGER.warn("Could not register the Exposure integration", e);
            }
            return new ExposureModule();
        });
    }

    private static void fabric(String name, Consumer<Object[]> callback) throws ReflectiveOperationException {
        Class<?> type = Class.forName(SOURCE + "fabric.api.event." + name);
        Object event = type.getField("EVENT").get(null);
        Class<?> eventType = type.getField("EVENT").getType();
        Method register = eventType.getMethod("register", Object.class);
        Object listener = Proxy.newProxyInstance(type.getClassLoader(), new Class<?>[]{type}, (proxy, method, args) -> {
            if (method.getDeclaringClass() == Object.class) {
                return switch (method.getName()) {
                    case "hashCode" -> System.identityHashCode(proxy);
                    case "equals" -> proxy == args[0];
                    default -> "McFriend " + name;
                };
            }
            callback.accept(args);
            return null;
        });
        register.invoke(event, listener);
    }

    private static void metadataEvent(Object event) {
        try {
            addMetadata((List<?>)call(event, "getEntitiesInFrame"), (CompoundTag)call(event, "getData"));
        } catch (ReflectiveOperationException e) {
            McFriend.LOGGER.debug("Could not write Borya's exposure metadata", e);
        }
    }

    private static void addedEvent(Object event) {
        try {
            record(call(event, "getCameraHolder"), call(event, "getFrame"), (List<?>)call(event, "getEntitiesInFrame"));
        } catch (ReflectiveOperationException e) {
            McFriend.LOGGER.debug("Could not record Borya's exposure", e);
        }
    }

    private static void legacyMetadataEvent(Object event) {
        try {
            CompoundTag frame = (CompoundTag)event.getClass().getField("frame").get(event);
            if (!frame.getBoolean("Projected")) {
                addMetadata((List<?>)event.getClass().getField("entitiesInFrame").get(event), frame);
            }
        } catch (ReflectiveOperationException e) {
            McFriend.LOGGER.debug("Could not write Borya's exposure metadata", e);
        }
    }

    private static void legacyAddedEvent(Object event) {
        try {
            CompoundTag frame = (CompoundTag)event.getClass().getField("frame").get(event);
            ServerPlayer player = (ServerPlayer)event.getClass().getField("player").get(event);
            ServerLevel level = player.serverLevel();
            ListTag subjects = frame.getList(SUBJECTS, 10);
            for (int i = 0; i < subjects.size(); i++) {
                CompoundTag subject = subjects.getCompound(i);
                if (subject.hasUUID("uuid") && level.getEntity(subject.getUUID("uuid")) instanceof BoryaEntity borya) {
                    recordSubject(borya, player.getName().getString(), frame.getString("Id"), subject.getBoolean("blink"));
                }
            }
        } catch (ReflectiveOperationException e) {
            McFriend.LOGGER.debug("Could not read the recorded exposure", e);
        }
    }

    private static void addMetadata(List<?> entities, CompoundTag data) {
        boolean captions = FriendModules.option(ID + ".captions", true);
        ListTag subjects = new ListTag();
        for (Object entity : entities) {
            if (entity instanceof BoryaEntity borya) {
                CompoundTag entry = new CompoundTag();
                entry.putUUID("uuid", borya.getUUID());
                if (captions) {
                    entry.putString("name", borya.getName().getString());
                    entry.putString("scene", scene(borya));
                    entry.putString("mood", borya.bubble().mood());
                }
                entry.putBoolean("blink", borya.eyes().blinkAmount() >= 0.8F);
                subjects.add(entry);
            }
        }
        if (!subjects.isEmpty()) data.put(SUBJECTS, subjects);
    }

    private static void record(Object holder, Object frame, List<?> entities) {
        try {
            Object photographer = call(holder, "asHolderEntity");
            Object executor = call(holder, "getServerPlayerExecutingExposure");
            if (executor instanceof java.util.Optional<?> player && player.isPresent()) photographer = player.get();
            String photographerName = photographer instanceof ServerPlayer player ? player.getName().getString() : "";
            String frameId = call(frame, "identifier").toString();
            CompoundTag exposure = (CompoundTag)call(frame, "getExtraDataForReading");
            ListTag subjects = exposure.getList(SUBJECTS, 10);
            for (Object entity : entities) {
                if (!(entity instanceof BoryaEntity borya) || borya.level().isClientSide) continue;
                CompoundTag subject = ownSubject(borya, subjects);
                recordSubject(borya, photographerName, frameId, subject != null && subject.getBoolean("blink"));
            }
        } catch (ReflectiveOperationException e) {
            McFriend.LOGGER.debug("Could not read the recorded exposure", e);
        }
    }

    private static void recordSubject(BoryaEntity borya, String photographerName, String frameId, boolean blink) {
        String marker = RECORDED + frameId;
        if (frameId.isEmpty() || borya.getTags().contains(marker)) return;
        for (String tag : List.copyOf(borya.getTags())) {
            if (tag.startsWith(RECORDED)) borya.removeTag(tag);
        }
        borya.addTag(marker);
        if (FriendModules.option(ID + ".diary", true)) {
            String location = borya.level().dimension().location() + " " + borya.blockPosition().toShortString();
            String place = switch (scene(borya)) {
                case "home" -> "у дома";
                case "river" -> "у реки";
                default -> location;
            };
            String detail = photographerName.isEmpty() ? "Я попал в кадр " + place
                : photographerName + " сфотографировал меня " + place;
            borya.diary().write(borya.level().getGameTime(), "попал в кадр", detail, location, 1, "Exposure",
                Long.toString(Math.floorMod(borya.level().getDayTime(), 24000L)), photographerName);
        }
        if (available(borya) && FriendModules.option(ID + ".remarks", true)) {
            Remark.say2(borya, McFriend.id(blink ? "exposure_blink" : "exposure_after"), null);
        }
    }

    private static CompoundTag ownSubject(BoryaEntity borya, ListTag subjects) {
        for (int i = 0; i < subjects.size(); i++) {
            CompoundTag subject = subjects.getCompound(i);
            if (subject.hasUUID("uuid") && borya.getUUID().equals(subject.getUUID("uuid"))) return subject;
        }
        return null;
    }

    public static void shutter(Object holder, ServerLevel level) {
        if (!FriendModules.enabled(ID) || !FriendModules.option(ID + ".remarks", true)) return;
        try {
            if (!(call(holder, "asHolderEntity") instanceof Entity camera)) return;
            Vec3 sight = camera.getViewVector(1.0F);
            for (BoryaEntity borya : level.getEntitiesOfClass(BoryaEntity.class, camera.getBoundingBox().inflate(12))) {
                Vec3 toward = borya.getEyePosition().subtract(camera.getEyePosition()).normalize();
                if (sight.dot(toward) >= 0.97 && available(borya)
                        && (!(camera instanceof ServerPlayer player) || player.hasLineOfSight(borya))) {
                    Remark.say2(borya, McFriend.id("exposure_shutter"), null);
                }
            }
        } catch (ReflectiveOperationException e) {
            McFriend.LOGGER.debug("Could not read the Exposure shutter holder", e);
        }
    }

    public static boolean available(BoryaEntity borya) {
        return borya.isAlive() && !borya.isSleeping() && !borya.inFaint() && !borya.fightHimNow()
            && !borya.runsAwayNow() && borya.tasks().withoutDoes();
    }

    @Override
    public void tick(BoryaEntity borya) {
        if (borya.tickCount % 10 != 0 || !available(borya) || borya.bubble().say()
                || !FriendModules.option(ID + ".remarks", true)) return;
        if (borya.tickCount % 20 == 0 && noticePhotograph(borya)) return;
        if (!FriendModules.option(ID + ".pose", true)) return;
        for (var player : borya.level().players()) {
            if (player.distanceToSqr(borya) > 144 || !player.hasLineOfSight(borya)) continue;
            Vec3 sight = borya.getEyePosition().subtract(player.getEyePosition()).normalize();
            if (sight.dot(player.getLookAngle()) < 0.97) continue;
            try {
                Object camera = call(player, "getActiveExposureCamera");
                if (camera != null && Boolean.TRUE.equals(call(camera, "isActive"))) {
                    Remark.say2(borya, McFriend.id("exposure_pose"), null);
                    return;
                }
            } catch (ReflectiveOperationException ignored) {
                // A player without Exposure's camera operator cannot aim a camera.
            }
        }
    }

    @Override
    public void serverStarted() {
        noticedPhotographs.clear();
    }

    private boolean noticePhotograph(BoryaEntity borya) {
        for (HangingEntity display : borya.level().getEntitiesOfClass(HangingEntity.class,
                borya.getBoundingBox().inflate(6))) {
            if (borya.distanceToSqr(display) > 36
                    || !display.getDirection().getAxis().isHorizontal()
                    || borya.getEyePosition().subtract(display.position())
                        .dot(Vec3.atLowerCornerOf(display.getDirection().getNormal())) <= 0
                    || !borya.hasLineOfSight(display)) continue;
            try {
                Photograph photo = photograph(displayedItem(display));
                if (photo == null || photo.id().isEmpty() || ownSubject(borya, photo.data().getList(SUBJECTS, 10)) == null) continue;
                Set<String> seen = noticedPhotographs.computeIfAbsent(borya, ignored -> new HashSet<>());
                if (seen.contains(photo.id())) continue;
                if (Remark.say2(borya, McFriend.id("exposure_displayed"), null)) {
                    seen.add(photo.id());
                    return true;
                }
            } catch (NoSuchMethodException ignored) {
                // Other Exposure items have no frame.
            } catch (ReflectiveOperationException e) {
                McFriend.LOGGER.debug("Could not read the displayed photograph", e);
            }
        }
        return false;
    }

    private static ItemStack displayedItem(HangingEntity display) throws ReflectiveOperationException {
        if (display instanceof ItemFrame frame) return frame.getItem();
        for (Class<?> type = display.getClass(); type != null; type = type.getSuperclass()) {
            if (type.getName().equals(SOURCE + "world.entity.PhotographFrameEntity")
                    || type.getName().equals(SOURCE + "entity.PhotographFrameEntity")
                    || type.getName().equals(SOURCE + "entity.PhotographEntity")) {
                return (ItemStack)call(display, "getItem");
            }
        }
        return ItemStack.EMPTY;
    }

    private static Photograph photograph(ItemStack item) throws ReflectiveOperationException {
        if (item.isEmpty()) return null;
        String type = item.getItem().getClass().getName();
        if (!type.startsWith(SOURCE)) return null;
        if (legacyPhotographTag != null) {
            CompoundTag tag = legacyPhotographTag.apply(item);
            return tag != null && tag.contains(SUBJECTS, 9) ? new Photograph(tag.getString("Id"), tag) : null;
        }
        Object frame = item.getItem().getClass().getMethod("getFrame", ItemStack.class).invoke(item.getItem(), item);
        if (!(call(frame, "getExtraDataForReading") instanceof CompoundTag tag) || !tag.contains(SUBJECTS, 9)) return null;
        return new Photograph(call(frame, "identifier").toString(), tag);
    }

    private record Photograph(String id, CompoundTag data) {}

    private static String scene(BoryaEntity borya) {
        var home = borya.home().home();
        if (home != null && Math.hypot(home.x() - borya.getX(), home.z() - borya.getZ()) <= 16) return "home";
        for (BlockPos pos : BlockPos.betweenClosed(borya.blockPosition().offset(-3, -1, -3),
                borya.blockPosition().offset(3, 0, 3))) {
            if (borya.level().hasChunkAt(pos) && borya.level().getBiome(pos).is(BiomeTags.IS_RIVER)) return "river";
        }
        return "plain";
    }

    public static void tooltip(ItemStack item, List<Component> lines) {
        if (!Platform.get().isModLoaded(ID)) return;
        try {
            Photograph photo = photograph(item);
            if (photo == null) return;
            ListTag subjects = photo.data().getList(SUBJECTS, 10);
            if (subjects.isEmpty() || !subjects.getCompound(0).contains("name", 8)) return;
            List<String> names = new ArrayList<>();
            for (int i = 0; i < subjects.size(); i++) names.add(subjects.getCompound(i).getString("name"));
            String scene = subjects.getCompound(0).getString("scene");
            lines.add(Component.translatable("mcfriend.exposure.caption." + scene, String.join(", ", names)));
        } catch (NoSuchMethodException ignored) {
            // Other Exposure items have no frame.
        } catch (ReflectiveOperationException e) {
            McFriend.LOGGER.debug("Could not read the Exposure caption", e);
        }
    }

    private static Object call(Object target, String method) throws ReflectiveOperationException {
        return target.getClass().getMethod(method).invoke(target);
    }
}
