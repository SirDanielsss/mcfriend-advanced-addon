package net.donila.friend.okno;


import net.donila.friend.platform.Network;
import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.meter.Meter;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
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
) implements Network.Payload {
    public static final ResourceLocation ID = McFriend.id("borya_window_state");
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

    public static void written2(FriendlyByteBuf buf, BoryaWindowState with) {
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
        buf.writeItem(with.icon);
        buf.writeByte(with.iconSpecial);
        buf.writeItem(with.inHand);
        buf.writeItem(with.inLeftSide);
        buf.writeFloat(with.sun);
        buf.writeFloat(with.rain);
        buf.writeFloat(with.storm);
        buf.writeFloat(with.block2);
        buf.writeVarInt(with.thing);
    }

    public static BoryaWindowState readIt(FriendlyByteBuf buf) {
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
            buf.readItem(),
            buf.readByte(),
            buf.readItem(),
            buf.readItem(),
            buf.readFloat(),
            buf.readFloat(),
            buf.readFloat(),
            buf.readFloat(),
            buf.readVarInt()
        );
    }

    public ResourceLocation id() {
        return ID;
    }

    @Override
    public void write(FriendlyByteBuf buf) {
        written2(buf, this);
    }
}
