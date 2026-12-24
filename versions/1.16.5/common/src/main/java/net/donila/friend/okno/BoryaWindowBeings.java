/*
 * Порт 1.21.1 -> 1.16.5 (yarn), сверено javap:
 * - SynchedEntityData.DataValue<?> (1.21) -> DataTracker.Entry<?>; контракт для клиента (СуществаВОкне):
 *   Существо.числа() = List<DataTracker.Entry<?>>, id/handler/value -> getData().getId()/getData().getType()/get().
 * - Запись/чтение списка с терминатором 255 = DataTracker.entriesToPacket / deserializePacket (байткод сверен).
 * - BuiltInRegistries.ENTITY_TYPE.getKey -> Registry.ENTITY_TYPE.getId; ResourceLocation -> Identifier.
 * - EntityType.MARKER / INTERACTION в 1.16.5 НЕ существуют (1.17+/1.19+) — проверки убраны, фильтровать нечего.
 * - ItemStack.OPTIONAL_STREAM_CODEC -> writeItemStack/readItemStack; ByteBufCodecs.GAME_PROFILE -> ручной кодек
 *   (uuid, имя, свойства: имя/значение/подпись) — формат 1.21 GAME_PROFILE, authlib 2.1.28 сверен javap.
 * - AABB.inflate -> Box.expand; Level.getEntities -> World.getOtherEntities; isRemoved -> поле removed.
 * - HangingEntity.getDirection().get3DDataValue -> AbstractDecorationEntity.getHorizontalFacing().getId()
 *   (байткод: getHorizontalFacing возвращает поле facing); ExperienceOrb.getValue -> getExperienceAmount.
 * - distanceToSqr -> squaredDistanceTo; getId -> getEntityId; tickCount -> age; getYRot/getXRot -> поля yaw/pitch.
 */
package net.donila.friend.okno;

import com.mojang.authlib.GameProfile;
import com.mojang.authlib.properties.Property;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.net.CustomPayload;
import net.donila.friend.net.PacketCodec;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.ExperienceOrbEntity;
import net.minecraft.entity.FallingBlockEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.decoration.AbstractDecorationEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.block.Block;
import net.minecraft.util.Hand;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Box;
import net.minecraft.util.registry.Registry;

public record BoryaWindowBeings(List<BoryaWindowBeings.Being> who2) implements CustomPayload {
    public static final CustomPayload.Id<BoryaWindowBeings> TYPE = new CustomPayload.Id<>(McFriend.id("borya_window_beings"));
    public static final PacketCodec<PacketByteBuf, BoryaWindowBeings> CODEC = CustomPayload.codecOf(BoryaWindowBeings::written2, BoryaWindowBeings::readIt);
    public static final double AROUND = 30.0;
    public static final int NOT_MORE = 48;
    private static final int END = 255;

    public static BoryaWindowBeings from(BoryaEntity borya) {
        Box where = borya.getBoundingBox().expand(30.0);
        List<Entity> nearby = borya.getEntityWorld()
            .getOtherEntities(
                borya,
                where,
                ex -> !ex.removed
                    && !ex.isSpectator()
                    // MARKER/INTERACTION в 1.16.5 нет; остаётся фильтр облаков эффектов
                    && ex.getType() != EntityType.AREA_EFFECT_CLOUD
                    && WorldAroundBorya.sawBorya(borya, ex.getX(), ex.getY() + 0.1, ex.getZ())
            );
        nearby.sort(Comparator.<Entity>comparingInt(ex -> ex instanceof LivingEntity ? 0 : 1).thenComparingDouble(borya::squaredDistanceTo));
        List<BoryaWindowBeings.Being> who2 = new ArrayList<>();

        for (Entity e : nearby.subList(0, Math.min(48, nearby.size()))) {
            who2.add(tookOff(e));
        }

        return new BoryaWindowBeings(who2);
    }

    static BoryaWindowBeings.Being tookOff(Entity e) {
        if (e instanceof LivingEntity alive) {
            return tookOffAlive(alive);
        } else {
            List<DataTracker.Entry<?>> numbers = BoryaWindowFigure.numbers(e.getDataTracker());

            List<ItemStack> empty = new ArrayList<>(BoryaWindowFigure.PLACE.size());

            for (int i = 0; i < BoryaWindowFigure.PLACE.size(); i++) {
                empty.add(ItemStack.EMPTY);
            }

            return new BoryaWindowBeings.Being(
                e.getEntityId(),
                Registry.ENTITY_TYPE.getId(e.getType()),
                e.getX(),
                e.getY(),
                e.getZ(),
                e.yaw,
                e.pitch,
                e.yaw,
                e.yaw,
                e.age,
                numbers,
                empty,
                0.0F,
                true,
                0,
                0,
                null,
                special(e)
            );
        }
    }

    static int special(Entity e) {
        if (e instanceof FallingBlockEntity falls) {
            return Block.getRawIdFromState(falls.getBlockState());
        } else if (e instanceof AbstractDecorationEntity hangs) {
            return hangs.getHorizontalFacing().getId();
        } else {
            return e instanceof ExperienceOrbEntity bead ? bead.getExperienceAmount() : 0;
        }
    }

    static BoryaWindowBeings.Being tookOffAlive(LivingEntity e) {
        List<DataTracker.Entry<?>> numbers = BoryaWindowFigure.numbers(e.getDataTracker());

        List<ItemStack> thing = new ArrayList<>(BoryaWindowFigure.PLACE.size());

        for (EquipmentSlot place3 : BoryaWindowFigure.PLACE) {
            thing.add(e.getEquippedStack(place3).copy());
        }

        return new BoryaWindowBeings.Being(
            e.getEntityId(),
            Registry.ENTITY_TYPE.getId(e.getType()),
            e.getX(),
            e.getY(),
            e.getZ(),
            e.yaw,
            e.pitch,
            e.bodyYaw,
            e.headYaw,
            e.age,
            numbers,
            thing,
            e.handSwingProgress,
            e.preferredHand != Hand.OFF_HAND,
            e.hurtTime,
            e.deathTime,
            e instanceof PlayerEntity player ? player.getGameProfile() : null,
            0
        );
    }

    private void written2(PacketByteBuf buf) {
        buf.writeVarInt(this.who2.size());

        for (BoryaWindowBeings.Being toward : this.who2) {
            buf.writeVarInt(toward.number);
            buf.writeIdentifier(toward.kind);
            buf.writeDouble(toward.x);
            buf.writeDouble(toward.y);
            buf.writeDouble(toward.z);
            buf.writeFloat(toward.turns);
            buf.writeFloat(toward.tilt);
            buf.writeFloat(toward.body);
            buf.writeFloat(toward.head);
            buf.writeVarInt(toward.tick);

            try {
                // записи + терминатор 255, как цикл DataValue.write + writeByte(255)
                DataTracker.entriesToPacket(toward.numbers, buf);
            } catch (IOException e) {
                throw new UncheckedIOException("окно Бори: запись чисел существа", e);
            }

            for (ItemStack thing2 : toward.thing) {
                buf.writeItemStack(thing2);
            }

            buf.writeFloat(toward.windup);
            buf.writeBoolean(toward.rightSide);
            buf.writeVarInt(toward.pain);
            buf.writeVarInt(toward.deaths);
            buf.writeBoolean(toward.profile != null);
            if (toward.profile != null) {
                profileWritten2(buf, toward.profile);
            }

            buf.writeVarInt(toward.special);
        }
    }

    private static BoryaWindowBeings readIt(PacketByteBuf buf) {
        int howMany = buf.readVarInt();
        List<BoryaWindowBeings.Being> who2 = new ArrayList<>(howMany);

        for (int n = 0; n < howMany; n++) {
            int number = buf.readVarInt();
            Identifier kind = buf.readIdentifier();
            double x = buf.readDouble();
            double y = buf.readDouble();
            double z = buf.readDouble();
            float turns = buf.readFloat();
            float tilt = buf.readFloat();
            float body = buf.readFloat();
            float head = buf.readFloat();
            int tick = buf.readVarInt();
            List<DataTracker.Entry<?>> numbers;
            try {
                numbers = DataTracker.deserializePacket(buf);
            } catch (IOException e) {
                throw new UncheckedIOException("окно Бори: чтение чисел существа", e);
            }
            if (numbers == null) {
                numbers = new ArrayList<>();
            }

            List<ItemStack> thing = new ArrayList<>(BoryaWindowFigure.PLACE.size());

            for (int i = 0; i < BoryaWindowFigure.PLACE.size(); i++) {
                thing.add(buf.readItemStack());
            }

            float windup = buf.readFloat();
            boolean rightSide = buf.readBoolean();
            int pain = buf.readVarInt();
            int deaths = buf.readVarInt();
            GameProfile profile = buf.readBoolean() ? profileReadIt(buf) : null;
            int special = buf.readVarInt();
            who2.add(
                new BoryaWindowBeings.Being(
                    number, kind, x, y, z, turns, tilt, body, head, tick, numbers, thing, windup, rightSide, pain, deaths, profile, special
                )
            );
        }

        return new BoryaWindowBeings(who2);
    }

    /* Кодек GameProfile формата 1.21 ByteBufCodecs.GAME_PROFILE: uuid, имя, свойства (имя/значение/подпись). */
    private static void profileWritten2(PacketByteBuf buf, GameProfile profile) {
        buf.writeUuid(profile.getId());
        buf.writeString(profile.getName());
        Collection<Property> properties = profile.getProperties().values();
        buf.writeVarInt(properties.size());
        for (Property with : properties) {
            buf.writeString(with.getName());
            buf.writeString(with.getValue());
            buf.writeBoolean(with.hasSignature());
            if (with.hasSignature()) {
                buf.writeString(with.getSignature());
            }
        }
    }

    private static GameProfile profileReadIt(PacketByteBuf buf) {
        GameProfile profile = new GameProfile(buf.readUuid(), buf.readString());
        int howMany = buf.readVarInt();
        for (int i = 0; i < howMany; i++) {
            String name = buf.readString();
            String value = buf.readString();
            String signature = buf.readBoolean() ? buf.readString() : null;
            profile.getProperties().put(name, new Property(name, value, signature));
        }
        return profile;
    }

    @Override
    public CustomPayload.Id<? extends CustomPayload> getId() {
        return TYPE;
    }

    public record Being(
        int number,
        Identifier kind,
        double x,
        double y,
        double z,
        float turns,
        float tilt,
        float body,
        float head,
        int tick,
        List<DataTracker.Entry<?>> numbers,
        List<ItemStack> thing,
        float windup,
        boolean rightSide,
        int pain,
        int deaths,
        GameProfile profile,
        int special
    ) {
    }
}