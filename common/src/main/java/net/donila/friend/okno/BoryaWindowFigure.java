package net.donila.friend.okno;

import java.util.ArrayList;
import java.util.List;
import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.mixin.SynchedEntityDataAccess;
import net.minecraft.core.Direction;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.syncher.SynchedEntityData.DataItem;
import net.minecraft.network.syncher.SynchedEntityData.DataValue;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;

public record BoryaWindowFigure(
    int borya,
    double x,
    double y,
    double z,
    int tick,
    List<DataValue<?>> numbers,
    List<ItemStack> thing,
    float windup,
    boolean rightSide,
    int pain,
    int deaths,
    float swim,
    boolean inWater,
    int pulls,
    int bed,
    float turns,
    float tilt,
    float body,
    float head
) implements CustomPacketPayload {
    public static final Type<BoryaWindowFigure> TYPE = new Type(McFriend.id("borya_window_figure"));
    public static final StreamCodec<RegistryFriendlyByteBuf, BoryaWindowFigure> CODEC = StreamCodec.of(BoryaWindowFigure::written2, BoryaWindowFigure::readIt);
    public static final List<EquipmentSlot> PLACE = List.of(
        EquipmentSlot.MAINHAND, EquipmentSlot.OFFHAND, EquipmentSlot.FEET, EquipmentSlot.LEGS, EquipmentSlot.CHEST, EquipmentSlot.HEAD
    );
    private static final int END = 255;

    public static BoryaWindowFigure from(BoryaEntity b) {
        List<DataValue<?>> numbers = new ArrayList<>();

        for (DataItem<?> ch : ((SynchedEntityDataAccess)b.getEntityData()).mcfriend$all()) {
            if (ch != null) {
                numbers.add(ch.value());
            }
        }

        List<ItemStack> thing = new ArrayList<>(PLACE.size());

        for (EquipmentSlot place3 : PLACE) {
            thing.add(b.getItemBySlot(place3).copy());
        }

        Direction bed = b.getBedOrientation();
        return new BoryaWindowFigure(
            b.getId(),
            b.getX(),
            b.getY(),
            b.getZ(),
            b.tickCount,
            numbers,
            thing,
            b.attackAnim,
            b.swingingArm != InteractionHand.OFF_HAND,
            b.hurtTime,
            b.deathTime,
            b.getSwimAmount(1.0F),
            b.isInWater(),
            b.getUseItemRemainingTicks(),
            bed == null ? -1 : bed.get2DDataValue(),
            b.getYRot(),
            b.getXRot(),
            b.yBodyRot,
            b.yHeadRot
        );
    }

    private static void written2(RegistryFriendlyByteBuf buf, BoryaWindowFigure f) {
        buf.writeVarInt(f.borya);
        buf.writeDouble(f.x);
        buf.writeDouble(f.y);
        buf.writeDouble(f.z);
        buf.writeVarInt(f.tick);

        for (DataValue<?> ch : f.numbers) {
            ch.write(buf);
        }

        buf.writeByte(255);

        for (ItemStack thing2 : f.thing) {
            ItemStack.OPTIONAL_STREAM_CODEC.encode(buf, thing2);
        }

        buf.writeFloat(f.windup);
        buf.writeBoolean(f.rightSide);
        buf.writeVarInt(f.pain);
        buf.writeVarInt(f.deaths);
        buf.writeFloat(f.swim);
        buf.writeBoolean(f.inWater);
        buf.writeVarInt(f.pulls);
        buf.writeByte(f.bed + 1);
        buf.writeFloat(f.turns);
        buf.writeFloat(f.tilt);
        buf.writeFloat(f.body);
        buf.writeFloat(f.head);
    }

    private static BoryaWindowFigure readIt(RegistryFriendlyByteBuf buf) {
        int borya = buf.readVarInt();
        double x = buf.readDouble();
        double y = buf.readDouble();
        double z = buf.readDouble();
        int tick = buf.readVarInt();
        List<DataValue<?>> numbers = new ArrayList<>();

        for (int number = buf.readUnsignedByte(); number != 255; number = buf.readUnsignedByte()) {
            numbers.add(DataValue.read(buf, number));
        }

        List<ItemStack> thing = new ArrayList<>(PLACE.size());

        for (int i = 0; i < PLACE.size(); i++) {
            thing.add((ItemStack)ItemStack.OPTIONAL_STREAM_CODEC.decode(buf));
        }

        float windup = buf.readFloat();
        boolean rightSide = buf.readBoolean();
        int pain = buf.readVarInt();
        int deaths = buf.readVarInt();
        float swim = buf.readFloat();
        boolean inWater = buf.readBoolean();
        int pulls = buf.readVarInt();
        int bed = buf.readByte() - 1;
        float turns = buf.readFloat();
        float tilt = buf.readFloat();
        float body = buf.readFloat();
        float head = buf.readFloat();
        return new BoryaWindowFigure(borya, x, y, z, tick, numbers, thing, windup, rightSide, pain, deaths, swim, inWater, pulls, bed, turns, tilt, body, head);
    }

    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
