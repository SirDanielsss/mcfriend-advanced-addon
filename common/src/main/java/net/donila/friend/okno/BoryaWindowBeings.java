package net.donila.friend.okno;

import com.mojang.authlib.GameProfile;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.mixin.SynchedEntityDataAccess;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.syncher.SynchedEntityData.DataItem;
import net.minecraft.network.syncher.SynchedEntityData.DataValue;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.decoration.HangingEntity;
import net.minecraft.world.entity.item.FallingBlockEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.AABB;

public record BoryaWindowBeings(List<BoryaWindowBeings.Being> who2) implements CustomPacketPayload {
    public static final Type<BoryaWindowBeings> TYPE = new Type(McFriend.id("borya_window_beings"));
    public static final StreamCodec<RegistryFriendlyByteBuf, BoryaWindowBeings> CODEC = StreamCodec.of(BoryaWindowBeings::written2, BoryaWindowBeings::readIt);
    public static final double AROUND = 30.0;
    public static final int NOT_MORE = 48;
    private static final int END = 255;

    public static BoryaWindowBeings from(BoryaEntity borya) {
        AABB where = borya.getBoundingBox().inflate(30.0);
        List<Entity> nearby = borya.level()
            .getEntities(
                borya,
                where,
                ex -> !ex.isRemoved()
                    && !ex.isSpectator()
                    && ex.getType() != EntityType.MARKER
                    && ex.getType() != EntityType.INTERACTION
                    && ex.getType() != EntityType.AREA_EFFECT_CLOUD
                    && WorldAroundBorya.sawBorya(borya, ex.getX(), ex.getY() + 0.1, ex.getZ())
            );
        nearby.sort(Comparator.<Entity>comparingInt(ex -> ex instanceof LivingEntity ? 0 : 1).thenComparingDouble(borya::distanceToSqr));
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
            List<DataValue<?>> numbers = new ArrayList<>();

            for (DataItem<?> ch : ((SynchedEntityDataAccess)e.getEntityData()).mcfriend$all()) {
                if (ch != null) {
                    numbers.add(ch.value());
                }
            }

            List<ItemStack> empty = new ArrayList<>(BoryaWindowFigure.PLACE.size());

            for (int i = 0; i < BoryaWindowFigure.PLACE.size(); i++) {
                empty.add(ItemStack.EMPTY);
            }

            return new BoryaWindowBeings.Being(
                e.getId(),
                BuiltInRegistries.ENTITY_TYPE.getKey(e.getType()),
                e.getX(),
                e.getY(),
                e.getZ(),
                e.getYRot(),
                e.getXRot(),
                e.getYRot(),
                e.getYRot(),
                e.tickCount,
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
            return Block.getId(falls.getBlockState());
        } else if (e instanceof HangingEntity hangs) {
            return hangs.getDirection().get3DDataValue();
        } else {
            return e instanceof ExperienceOrb bead ? bead.getValue() : 0;
        }
    }

    static BoryaWindowBeings.Being tookOffAlive(LivingEntity e) {
        List<DataValue<?>> numbers = new ArrayList<>();

        for (DataItem<?> ch : ((SynchedEntityDataAccess)e.getEntityData()).mcfriend$all()) {
            if (ch != null) {
                numbers.add(ch.value());
            }
        }

        List<ItemStack> thing = new ArrayList<>(BoryaWindowFigure.PLACE.size());

        for (EquipmentSlot place3 : BoryaWindowFigure.PLACE) {
            thing.add(e.getItemBySlot(place3).copy());
        }

        return new BoryaWindowBeings.Being(
            e.getId(),
            BuiltInRegistries.ENTITY_TYPE.getKey(e.getType()),
            e.getX(),
            e.getY(),
            e.getZ(),
            e.getYRot(),
            e.getXRot(),
            e.yBodyRot,
            e.yHeadRot,
            e.tickCount,
            numbers,
            thing,
            e.attackAnim,
            e.swingingArm != InteractionHand.OFF_HAND,
            e.hurtTime,
            e.deathTime,
            e instanceof Player player ? player.getGameProfile() : null,
            0
        );
    }

    private static void written2(RegistryFriendlyByteBuf buf, BoryaWindowBeings with) {
        buf.writeVarInt(with.who2.size());

        for (BoryaWindowBeings.Being toward : with.who2) {
            buf.writeVarInt(toward.number);
            buf.writeResourceLocation(toward.kind);
            buf.writeDouble(toward.x);
            buf.writeDouble(toward.y);
            buf.writeDouble(toward.z);
            buf.writeFloat(toward.turns);
            buf.writeFloat(toward.tilt);
            buf.writeFloat(toward.body);
            buf.writeFloat(toward.head);
            buf.writeVarInt(toward.tick);

            for (DataValue<?> ch : toward.numbers) {
                ch.write(buf);
            }

            buf.writeByte(255);

            for (ItemStack thing2 : toward.thing) {
                ItemStack.OPTIONAL_STREAM_CODEC.encode(buf, thing2);
            }

            buf.writeFloat(toward.windup);
            buf.writeBoolean(toward.rightSide);
            buf.writeVarInt(toward.pain);
            buf.writeVarInt(toward.deaths);
            buf.writeBoolean(toward.profile != null);
            if (toward.profile != null) {
                ByteBufCodecs.GAME_PROFILE.encode(buf, toward.profile);
            }

            buf.writeVarInt(toward.special);
        }
    }

    private static BoryaWindowBeings readIt(RegistryFriendlyByteBuf buf) {
        int howMany = buf.readVarInt();
        List<BoryaWindowBeings.Being> who2 = new ArrayList<>(howMany);

        for (int n = 0; n < howMany; n++) {
            int number = buf.readVarInt();
            ResourceLocation kind = buf.readResourceLocation();
            double x = buf.readDouble();
            double y = buf.readDouble();
            double z = buf.readDouble();
            float turns = buf.readFloat();
            float tilt = buf.readFloat();
            float body = buf.readFloat();
            float head = buf.readFloat();
            int tick = buf.readVarInt();
            List<DataValue<?>> numbers = new ArrayList<>();

            for (int numberIndex = buf.readUnsignedByte(); numberIndex != 255; numberIndex = buf.readUnsignedByte()) {
                numbers.add(DataValue.read(buf, numberIndex));
            }

            List<ItemStack> thing = new ArrayList<>(BoryaWindowFigure.PLACE.size());

            for (int i = 0; i < BoryaWindowFigure.PLACE.size(); i++) {
                thing.add((ItemStack)ItemStack.OPTIONAL_STREAM_CODEC.decode(buf));
            }

            float windup = buf.readFloat();
            boolean rightSide = buf.readBoolean();
            int pain = buf.readVarInt();
            int deaths = buf.readVarInt();
            GameProfile profile = buf.readBoolean() ? (GameProfile)ByteBufCodecs.GAME_PROFILE.decode(buf) : null;
            int special = buf.readVarInt();
            who2.add(
                new BoryaWindowBeings.Being(
                    number, kind, x, y, z, turns, tilt, body, head, tick, numbers, thing, windup, rightSide, pain, deaths, profile, special
                )
            );
        }

        return new BoryaWindowBeings(who2);
    }

    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public record Being(
        int number,
        ResourceLocation kind,
        double x,
        double y,
        double z,
        float turns,
        float tilt,
        float body,
        float head,
        int tick,
        List<DataValue<?>> numbers,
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
