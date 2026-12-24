package net.donila.friend.debug;

import java.util.ArrayList;
import java.util.List;
import net.donila.friend.McFriend;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.level.pathfinder.Path;

public record PathReport(
    int entityId, List<BlockPos> route, int nextNode, List<BlockPos> attempt, BlockPos target, List<BlockPos> rejected, List<BlockPos> queued
) implements CustomPacketPayload {
    public static final Type<PathReport> TYPE = new Type(McFriend.id("paths"));
    public static final StreamCodec<FriendlyByteBuf, PathReport> CODEC = CustomPacketPayload.codec(PathReport::write, PathReport::read);

    public static List<BlockPos> pointsOf(Path path) {
        if (path == null) {
            return List.of();
        }

        List<BlockPos> points = new ArrayList<>(path.getNodeCount());

        for (int i = 0; i < path.getNodeCount(); i++) {
            points.add(path.getNodePos(i));
        }

        return points;
    }

    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    private void write(FriendlyByteBuf buf) {
        buf.writeVarInt(this.entityId);
        writePositions(buf, this.route);
        buf.writeVarInt(this.nextNode);
        writePositions(buf, this.attempt);
        buf.writeBoolean(this.target != null);
        if (this.target != null) {
            buf.writeBlockPos(this.target);
        }

        writePositions(buf, this.rejected);
        writePositions(buf, this.queued);
    }

    private static PathReport read(FriendlyByteBuf buf) {
        int id = buf.readVarInt();
        List<BlockPos> route = readPositions(buf);
        int nextNode = buf.readVarInt();
        List<BlockPos> attempt = readPositions(buf);
        BlockPos target = buf.readBoolean() ? buf.readBlockPos() : null;
        return new PathReport(id, route, nextNode, attempt, target, readPositions(buf), readPositions(buf));
    }

    private static void writePositions(FriendlyByteBuf buf, List<BlockPos> positions) {
        buf.writeVarInt(positions.size());

        for (BlockPos pos : positions) {
            buf.writeBlockPos(pos);
        }
    }

    private static List<BlockPos> readPositions(FriendlyByteBuf buf) {
        int count = buf.readVarInt();
        List<BlockPos> positions = new ArrayList<>(count);

        for (int i = 0; i < count; i++) {
            positions.add(buf.readBlockPos());
        }

        return positions;
    }
}
