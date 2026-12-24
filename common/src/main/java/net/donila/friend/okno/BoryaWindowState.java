package net.donila.friend.okno;

import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.meter.Meter;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.item.ItemStack;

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
) implements CustomPacketPayload {
    public static final Type<BoryaWindowState> TYPE = new Type(McFriend.id("borya_window_state"));
    public static final StreamCodec<RegistryFriendlyByteBuf, BoryaWindowState> CODEC = StreamCodec.of(BoryaWindowState::written2, BoryaWindowState::readIt);

    public static BoryaWindowState from(BoryaEntity b) {
        Meter sated = b.meters().get("сытость");
        Meter strength = b.meters().get("энергия");
        TaskLine.Task task2 = TaskLine.from(b);
        return new BoryaWindowState(
            b.getId(),
            b.getBlockX(),
            b.getBlockY(),
            b.getBlockZ(),
            b.getHealth(),
            b.getMaxHealth(),
            sated == null ? 0.0F : (float)sated.value(),
            sated == null ? 0.0F : (float)sated.max(),
            strength == null ? 0.0F : (float)strength.value(),
            strength == null ? 0.0F : (float)strength.max(),
            task2.lines(),
            task2.icon(),
            task2.special2(),
            b.getMainHandItem().copy(),
            b.getOffhandItem().copy(),
            b.level().dimensionType().timeOfDay(b.level().getDayTime()),
            b.level().getRainLevel(1.0F),
            b.level().getThunderLevel(1.0F),
            b.stockBlock().shareInWindow(b),
            b.stockTree().thingInWindow() | b.stockIron().inWindow()
        );
    }

    private static void written2(RegistryFriendlyByteBuf buf, BoryaWindowState with) {
        buf.writeVarInt(with.borya);
        buf.writeVarInt(with.x);
        buf.writeVarInt(with.y);
        buf.writeVarInt(with.z);
        buf.writeFloat(with.health);
        buf.writeFloat(with.healthFrom);
        buf.writeFloat(with.satiety);
        buf.writeFloat(with.satietyFrom);
        buf.writeFloat(with.strength);
        buf.writeFloat(with.strengthFrom);
        buf.writeUtf(with.task2);
        ItemStack.OPTIONAL_STREAM_CODEC.encode(buf, with.icon);
        buf.writeByte(with.iconSpecial);
        ItemStack.OPTIONAL_STREAM_CODEC.encode(buf, with.inHand);
        ItemStack.OPTIONAL_STREAM_CODEC.encode(buf, with.inLeftSide);
        buf.writeFloat(with.sun);
        buf.writeFloat(with.rain);
        buf.writeFloat(with.storm);
        buf.writeFloat(with.block2);
        buf.writeVarInt(with.thing);
    }

    private static BoryaWindowState readIt(RegistryFriendlyByteBuf buf) {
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
            buf.readUtf(),
            (ItemStack)ItemStack.OPTIONAL_STREAM_CODEC.decode(buf),
            buf.readByte(),
            (ItemStack)ItemStack.OPTIONAL_STREAM_CODEC.decode(buf),
            (ItemStack)ItemStack.OPTIONAL_STREAM_CODEC.decode(buf),
            buf.readFloat(),
            buf.readFloat(),
            buf.readFloat(),
            buf.readFloat(),
            buf.readVarInt()
        );
    }

    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
