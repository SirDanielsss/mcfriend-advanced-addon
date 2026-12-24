/*
 * Порт 1.21.1 -> 1.16.5 (yarn), сверено javap:
 * - CustomPacketPayload/StreamCodec -> CustomPayload/PacketCodec; RegistryFriendlyByteBuf -> PacketByteBuf.
 * - ItemStack.OPTIONAL_STREAM_CODEC -> PacketByteBuf.writeItemStack/readItemStack (та же форма: пустой флаг + ид + счёт + NBT).
 * - DimensionType.timeOfDay(long) (1.21) -> DimensionType.getSkyAngle(long) (формула сверена по байткоду, идентична).
 * - Level.getDayTime -> World.getTimeOfDay; getRainLevel/getThunderLevel -> getRainGradient/getThunderGradient.
 * - getBlockX/Y/Z (1.21) -> MathHelper.floor(getX/Y/Z); getId -> getEntityId.
 * - getMainHandItem/getOffhandItem -> getMainHandStack/getOffHandStack.
 */
package net.donila.friend.okno;

import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.meter.Meter;
import net.donila.friend.net.CustomPayload;
import net.donila.friend.net.PacketCodec;
import net.minecraft.item.ItemStack;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.util.math.MathHelper;

public record BoryaWindowState(
    int borya,
    int x,
    int y,
    int z,
    float health,
    float healthFrom,
    float satiety,
    float satietyFrom,
    float strength,
    float strengthFrom,
    String task2,
    ItemStack icon,
    int iconSpecial,
    ItemStack inHand,
    ItemStack inLeftSide,
    float sun,
    float rain,
    float storm,
    float block2,
    int thing
) implements CustomPayload {
    public static final CustomPayload.Id<BoryaWindowState> TYPE = new CustomPayload.Id<>(McFriend.id("borya_window_state"));
    public static final PacketCodec<PacketByteBuf, BoryaWindowState> CODEC = CustomPayload.codecOf(BoryaWindowState::written2, BoryaWindowState::readIt);

    public static BoryaWindowState from(BoryaEntity b) {
        Meter sated = b.meters().get("сытость");
        Meter strength = b.meters().get("энергия");
        TaskLine.Task task2 = TaskLine.from(b);
        return new BoryaWindowState(
            b.getEntityId(),
            MathHelper.floor(b.getX()),
            MathHelper.floor(b.getY()),
            MathHelper.floor(b.getZ()),
            b.getHealth(),
            b.getMaxHealth(),
            sated == null ? 0.0F : (float)sated.value(),
            sated == null ? 0.0F : (float)sated.max(),
            strength == null ? 0.0F : (float)strength.value(),
            strength == null ? 0.0F : (float)strength.max(),
            task2.lines(),
            task2.icon(),
            task2.special2(),
            b.getMainHandStack().copy(),
            b.getOffHandStack().copy(),
            b.getEntityWorld().getDimension().getSkyAngle(b.getEntityWorld().getTimeOfDay()),
            b.getEntityWorld().getRainGradient(1.0F),
            b.getEntityWorld().getThunderGradient(1.0F),
            b.stockBlock().shareInWindow(b),
            b.stockTree().thingInWindow() | b.stockIron().inWindow()
        );
    }

    private void written2(PacketByteBuf buf) {
        buf.writeVarInt(this.borya);
        buf.writeVarInt(this.x);
        buf.writeVarInt(this.y);
        buf.writeVarInt(this.z);
        buf.writeFloat(this.health);
        buf.writeFloat(this.healthFrom);
        buf.writeFloat(this.satiety);
        buf.writeFloat(this.satietyFrom);
        buf.writeFloat(this.strength);
        buf.writeFloat(this.strengthFrom);
        buf.writeString(this.task2);
        buf.writeItemStack(this.icon);
        buf.writeByte(this.iconSpecial);
        buf.writeItemStack(this.inHand);
        buf.writeItemStack(this.inLeftSide);
        buf.writeFloat(this.sun);
        buf.writeFloat(this.rain);
        buf.writeFloat(this.storm);
        buf.writeFloat(this.block2);
        buf.writeVarInt(this.thing);
    }

    private static BoryaWindowState readIt(PacketByteBuf buf) {
        return new BoryaWindowState(
            buf.readVarInt(),
            buf.readVarInt(),
            buf.readVarInt(),
            buf.readVarInt(),
            buf.readFloat(),
            buf.readFloat(),
            buf.readFloat(),
            buf.readFloat(),
            buf.readFloat(),
            buf.readFloat(),
            buf.readString(),
            buf.readItemStack(),
            buf.readByte(),
            buf.readItemStack(),
            buf.readItemStack(),
            buf.readFloat(),
            buf.readFloat(),
            buf.readFloat(),
            buf.readFloat(),
            buf.readVarInt()
        );
    }

    @Override
    public CustomPayload.Id<? extends CustomPayload> getId() {
        return TYPE;
    }
}