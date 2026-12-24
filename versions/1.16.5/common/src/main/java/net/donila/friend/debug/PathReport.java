/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.debug;

import java.util.ArrayList;
import java.util.List;
import net.donila.friend.McFriend;
import net.minecraft.entity.ai.pathing.Path;
import net.minecraft.network.PacketByteBuf;
import net.donila.friend.net.PacketCodec;
import net.donila.friend.net.CustomPayload;
import net.minecraft.util.math.BlockPos;

public record PathReport(int entityId, List<BlockPos> route, int nextNode, List<BlockPos> attempt, BlockPos target, List<BlockPos> rejected, List<BlockPos> queued) implements CustomPayload
{
    public static final CustomPayload.Id<PathReport> TYPE = new CustomPayload.Id(McFriend.id("paths"));
    public static final PacketCodec<PacketByteBuf, PathReport> CODEC = CustomPayload.codecOf(PathReport::write, PathReport::read);

    public static List<BlockPos> pointsOf(Path path) {
        if (path == null) {
            return List.of();
        }
        ArrayList<BlockPos> points = new ArrayList<BlockPos>(path.getLength());
        for (int i = 0; i < path.getLength(); ++i) {
            points.add(path.getNode(i).getBlockPos());
        }
        return points;
    }

    public CustomPayload.Id<? extends CustomPayload> getId() {
        return TYPE;
    }

    private void write(PacketByteBuf buf) {
        buf.writeVarInt(this.entityId);
        PathReport.writePositions(buf, this.route);
        buf.writeVarInt(this.nextNode);
        PathReport.writePositions(buf, this.attempt);
        buf.writeBoolean(this.target != null);
        if (this.target != null) {
            buf.writeBlockPos(this.target);
        }
        PathReport.writePositions(buf, this.rejected);
        PathReport.writePositions(buf, this.queued);
    }

    private static PathReport read(PacketByteBuf buf) {
        int id = buf.readVarInt();
        List<BlockPos> route = PathReport.readPositions(buf);
        int nextNode = buf.readVarInt();
        List<BlockPos> attempt = PathReport.readPositions(buf);
        BlockPos target = buf.readBoolean() ? buf.readBlockPos() : null;
        return new PathReport(id, route, nextNode, attempt, target, PathReport.readPositions(buf), PathReport.readPositions(buf));
    }

    private static void writePositions(PacketByteBuf buf, List<BlockPos> positions) {
        buf.writeVarInt(positions.size());
        for (BlockPos pos : positions) {
            buf.writeBlockPos(pos);
        }
    }

    private static List<BlockPos> readPositions(PacketByteBuf buf) {
        int count = buf.readVarInt();
        ArrayList<BlockPos> positions = new ArrayList<BlockPos>(count);
        for (int i = 0; i < count; ++i) {
            positions.add(buf.readBlockPos());
        }
        return positions;
    }
}

