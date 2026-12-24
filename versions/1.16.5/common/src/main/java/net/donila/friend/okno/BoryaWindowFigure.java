/*
 * Порт 1.21.1 -> 1.16.5 (yarn), сверено javap:
 * - SynchedEntityData.DataValue<?> (1.21) -> DataTracker.Entry<?>; запись/чтение списка с терминатором 255
 *   = DataTracker.entriesToPacket / DataTracker.deserializePacket (байткод сверен, формат тот же).
 * - SynchedEntityDataAccess.mcfriend$все() в 1.16.5 = Map<Integer, DataTracker.Entry<?>> (не массив);
 *   обход по сортированным id сохраняет порядок исходного массива; снимок значения = Entry.copy().
 * - ItemStack.OPTIONAL_STREAM_CODEC -> writeItemStack/readItemStack.
 * - getSwimAmount (1.21) -> getLeaningPitch (1.16.5); isInWater -> isTouchingWater;
 *   getBedOrientation -> getSleepingDirection; Direction.get2DDataValue -> getHorizontal.
 * - attackAnim/swingingArm/useItemRemaining/tickCount -> handSwingProgress/preferredHand/itemUseTimeLeft/age.
 */
package net.donila.friend.okno;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.mixin.SynchedEntityDataAccess;
import net.donila.friend.net.CustomPayload;
import net.donila.friend.net.PacketCodec;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.item.ItemStack;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.util.Hand;
import net.minecraft.util.math.Direction;

public record BoryaWindowFigure(
    int borya,
    double x,
    double y,
    double z,
    int tick,
    List<DataTracker.Entry<?>> numbers,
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
) implements CustomPayload {
    public static final CustomPayload.Id<BoryaWindowFigure> TYPE = new CustomPayload.Id<>(McFriend.id("borya_window_figure"));
    public static final PacketCodec<PacketByteBuf, BoryaWindowFigure> CODEC = CustomPayload.codecOf(BoryaWindowFigure::written2, BoryaWindowFigure::readIt);
    public static final List<EquipmentSlot> PLACE = List.of(
        EquipmentSlot.MAINHAND, EquipmentSlot.OFFHAND, EquipmentSlot.FEET, EquipmentSlot.LEGS, EquipmentSlot.CHEST, EquipmentSlot.HEAD
    );
    private static final int END = 255;

    public static BoryaWindowFigure from(BoryaEntity b) {
        List<DataTracker.Entry<?>> numbers = numbers(b.getDataTracker());

        List<ItemStack> thing = new ArrayList<>(PLACE.size());

        for (EquipmentSlot place3 : PLACE) {
            thing.add(b.getEquippedStack(place3).copy());
        }

        Direction bed = b.getSleepingDirection();
        return new BoryaWindowFigure(
            b.getEntityId(),
            b.getX(),
            b.getY(),
            b.getZ(),
            b.age,
            numbers,
            thing,
            b.handSwingProgress,
            b.preferredHand != Hand.OFF_HAND,
            b.hurtTime,
            b.deathTime,
            b.getLeaningPitch(1.0F),
            b.isTouchingWater(),
            b.getItemUseTimeLeft(),
            bed == null ? -1 : bed.getHorizontal(),
            b.yaw,
            b.pitch,
            b.bodyYaw,
            b.headYaw
        );
    }

    /* Снимок всех записей трекера в порядке id (как массив DataItem[] в 1.21). */
    static List<DataTracker.Entry<?>> numbers(DataTracker tracker) {
        Map<Integer, DataTracker.Entry<?>> all = ((SynchedEntityDataAccess)tracker).mcfriendAll();
        List<Integer> ids = new ArrayList<>(all.keySet());
        Collections.sort(ids);
        List<DataTracker.Entry<?>> numbers = new ArrayList<>(ids.size());
        for (int id : ids) {
            DataTracker.Entry<?> ch = all.get(id);
            if (ch != null) {
                numbers.add(ch.copy());
            }
        }
        return numbers;
    }

    private void written2(PacketByteBuf buf) {
        buf.writeVarInt(this.borya);
        buf.writeDouble(this.x);
        buf.writeDouble(this.y);
        buf.writeDouble(this.z);
        buf.writeVarInt(this.tick);

        try {
            // пишет каждую запись (id, сериализатор, значение) и терминатор 255 — как цикл DataValue.write + writeByte(255)
            DataTracker.entriesToPacket(this.numbers, buf);
        } catch (IOException e) {
            throw new UncheckedIOException("окно Бори: запись чисел фигуры", e);
        }

        for (ItemStack thing2 : this.thing) {
            buf.writeItemStack(thing2);
        }

        buf.writeFloat(this.windup);
        buf.writeBoolean(this.rightSide);
        buf.writeVarInt(this.pain);
        buf.writeVarInt(this.deaths);
        buf.writeFloat(this.swim);
        buf.writeBoolean(this.inWater);
        buf.writeVarInt(this.pulls);
        buf.writeByte(this.bed + 1);
        buf.writeFloat(this.turns);
        buf.writeFloat(this.tilt);
        buf.writeFloat(this.body);
        buf.writeFloat(this.head);
    }

    private static BoryaWindowFigure readIt(PacketByteBuf buf) {
        int borya = buf.readVarInt();
        double x = buf.readDouble();
        double y = buf.readDouble();
        double z = buf.readDouble();
        int tick = buf.readVarInt();
        List<DataTracker.Entry<?>> numbers;
        try {
            // читает записи до терминатора 255 — как цикл DataValue.read; пустой список даёт null
            numbers = DataTracker.deserializePacket(buf);
        } catch (IOException e) {
            throw new UncheckedIOException("окно Бори: чтение чисел фигуры", e);
        }
        if (numbers == null) {
            numbers = new ArrayList<>();
        }

        List<ItemStack> thing = new ArrayList<>(PLACE.size());

        for (int i = 0; i < PLACE.size(); i++) {
            thing.add(buf.readItemStack());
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

    @Override
    public CustomPayload.Id<? extends CustomPayload> getId() {
        return TYPE;
    }
}