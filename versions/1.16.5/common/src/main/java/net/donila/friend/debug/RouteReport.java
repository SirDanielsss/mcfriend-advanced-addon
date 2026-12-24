/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.debug;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import net.donila.friend.McFriend;
import net.minecraft.network.PacketByteBuf;
import net.donila.friend.net.PacketCodec;
import net.donila.friend.net.CustomPayload;
import net.minecraft.util.math.BlockPos;

public record RouteReport(int entityId, List<BlockPos> steps, List<Integer> kinds, int step, BlockPos goal, int channel, float millis, int cells) implements CustomPayload
{
    public static final CustomPayload.Id<RouteReport> TYPE = new CustomPayload.Id(McFriend.id("route"));
    public static final PacketCodec<PacketByteBuf, RouteReport> CODEC = CustomPayload.codecOf(RouteReport::write, RouteReport::read);

    public RouteReport(int entityId, List<BlockPos> steps, List<Integer> kinds, int step, BlockPos goal, int channel) {
        this(entityId, steps, kinds, step, goal, channel, 0.0f, 0);
    }

    public CustomPayload.Id<? extends CustomPayload> getId() {
        return TYPE;
    }

    private void write(PacketByteBuf buf) {
        buf.writeVarInt(this.entityId);
        buf.writeVarInt(this.steps.size());
        for (BlockPos pos : this.steps) {
            buf.writeBlockPos(pos);
        }
        buf.writeVarInt(this.kinds.size());
        Iterator<Integer> iterator = this.kinds.iterator();
        while (iterator.hasNext()) {
            int kind = iterator.next();
            buf.writeByte(kind);
        }
        buf.writeVarInt(this.step);
        buf.writeBoolean(this.goal != null);
        if (this.goal != null) {
            buf.writeBlockPos(this.goal);
        }
        buf.writeByte(this.channel);
        buf.writeFloat(this.millis);
        buf.writeVarInt(this.cells);
    }

    private static RouteReport read(PacketByteBuf buf) {
        int id = buf.readVarInt();
        int stepCount = buf.readVarInt();
        ArrayList<BlockPos> steps = new ArrayList<BlockPos>(stepCount);
        for (int i = 0; i < stepCount; ++i) {
            steps.add(buf.readBlockPos());
        }
        int kindCount = buf.readVarInt();
        ArrayList<Integer> kinds = new ArrayList<Integer>(kindCount);
        for (int i = 0; i < kindCount; ++i) {
            kinds.add(Integer.valueOf(buf.readByte()));
        }
        int step = buf.readVarInt();
        BlockPos goal = buf.readBoolean() ? buf.readBlockPos() : null;
        byte channel = buf.readByte();
        return new RouteReport(id, steps, kinds, step, goal, channel, buf.readFloat(), buf.readVarInt());
    }
}

