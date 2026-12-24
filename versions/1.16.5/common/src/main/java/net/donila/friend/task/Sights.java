/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.task;
import net.minecraft.block.OreBlock;

import java.util.ArrayList;
import java.util.List;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.talk.Lines;
import net.donila.friend.task.Spots;
import net.donila.friend.task.Threat;
import net.minecraft.block.AbstractChestBlock;
import net.minecraft.block.AbstractFurnaceBlock;
import net.minecraft.block.TorchBlock;
import net.minecraft.block.WallTorchBlock;
import net.minecraft.block.BedBlock;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.CraftingTableBlock;
import net.minecraft.block.DoorBlock;
import net.minecraft.block.FenceBlock;
import net.minecraft.block.FenceGateBlock;
import net.minecraft.block.PaneBlock;
import net.minecraft.block.ShapeContext;
import net.minecraft.block.TransparentBlock;
import net.minecraft.block.WallBlock;
import net.minecraft.block.enums.BedPart;
import net.minecraft.block.enums.DoubleBlockHalf;
import net.minecraft.entity.Entity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.passive.AnimalEntity;
import net.minecraft.tag.BlockTags;
import net.minecraft.state.property.Property;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.ChunkSectionPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.Vec3i;
import java.util.Random;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;
import net.minecraft.world.chunk.ChunkSection;
import net.minecraft.world.chunk.WorldChunk;

public final class Sights {
    private static final int LIMIT = 256;
    static final double FLOOR = 60.0;
    private static final double SKY_FAR = 96.0;
    private static final int BRIGHT = 10;
    private static final int WILL_NOTICE_KIND = 12;

    private Sights() {
    }

    static boolean alive(Entity who2) {
        return who2.isAlive() && (who2 instanceof AnimalEntity || Lines.know(who2)) && !Threat.threat(who2) && !Lines.afraid(who2);
    }

    static boolean saw22(Entity who, Entity whomGen) {
        return Sights.saw22(who, new Vec3d(who.getX(), who.getEyeY(), who.getZ()), whomGen);
    }

    public static boolean sawYouDat(Entity who, Entity you) {
        return Sights.saw22(who, you);
    }

    static BlockPos fromWhereSaw(BoryaEntity who, Entity you) {
        return Spots.near((BlockView)who.getEntityWorld(), Spots.of(who.getEntityWorld()), you.getBlockPos(), 2, 4, 4, 3, who.getBlockPos(), who.getHeight(), place3 -> Sights.sawFromThere((Entity)who, place3, you));
    }

    public static boolean beforeEye(Entity who, Vec3d point) {
        Vec3d to = point.subtract(new Vec3d(who.getX(), who.getEyeY(), who.getZ()));
        double length = to.length();
        if (length < 0.01) {
            return true;
        }
        return who.getRotationVec(1.0f).dotProduct(to) / length >= Math.cos(Math.toRadians(60.0));
    }

    static boolean saw2(Entity who, Entity whomGen) {
        return Sights.beforeEye(who, whomGen.getBoundingBox().getCenter()) && Sights.saw22(who, whomGen);
    }

    static boolean sawParts(Entity who, Entity whomGen) {
        if (whomGen.getEntityWorld() != who.getEntityWorld()) {
            return false;
        }
        Vec3d eye2 = new Vec3d(who.getX(), who.getEyeY(), who.getZ());
        for (Vec3d point : Sights.point2(whomGen.getBoundingBox())) {
            if (!Sights.beforeEye(who, point) || !Sights.sawPoint2(who, eye2, point)) continue;
            return true;
        }
        return false;
    }

    static boolean sawParts2(Entity who, Entity whomGen) {
        if (whomGen.getEntityWorld() != who.getEntityWorld()) {
            return false;
        }
        Vec3d eye2 = new Vec3d(who.getX(), who.getEyeY(), who.getZ());
        for (Vec3d point : Sights.point2(whomGen.getBoundingBox())) {
            if (!Sights.sawPoint2(who, eye2, point)) continue;
            return true;
        }
        return false;
    }

    static boolean sawPartsAhead(Entity who, Entity whomGen) {
        if (whomGen.getEntityWorld() != who.getEntityWorld()) {
            return false;
        }
        Vec3d eye2 = new Vec3d(who.getX(), who.getEyeY(), who.getZ());
        double look3X = -Math.sin(Math.toRadians(who.getHeadYaw()));
        double look3Z = Math.cos(Math.toRadians(who.getHeadYaw()));
        for (Vec3d point : Sights.point2(whomGen.getBoundingBox())) {
            double dx = point.x - eye2.x;
            double dz = point.z - eye2.z;
            boolean front = dx * dx + dz * dz < 1.0E-4 || look3X * dx + look3Z * dz >= 0.0;
            if (!front || !Sights.sawPoint2(who, eye2, point)) continue;
            return true;
        }
        return false;
    }

    private static List<Vec3d> point2(Box box) {
        Box inside = box.contract(0.1);
        Vec3d middle = box.getCenter();
        ArrayList<Vec3d> point2 = new ArrayList<Vec3d>();
        point2.add(middle);
        point2.add(new Vec3d(middle.x, inside.maxY, middle.z));
        for (double x : new double[]{inside.minX, inside.maxX}) {
            for (double y : new double[]{inside.minY, inside.maxY}) {
                for (double z : new double[]{inside.minZ, inside.maxZ}) {
                    point2.add(new Vec3d(x, y, z));
                }
            }
        }
        return point2;
    }

    static boolean sawPoint(Entity who, Vec3d point) {
        return Sights.beforeEye(who, point) && Sights.sawCell(who, new BlockPos(point));
    }

    static boolean sawFromThere(Entity who, BlockPos stands2, Entity whomGen) {
        return Sights.saw22(who, new Vec3d((double)stands2.getX() + 0.5, (double)((float)stands2.getY() + who.getStandingEyeHeight()), (double)stands2.getZ() + 0.5), whomGen);
    }

    private static boolean saw22(Entity who, Vec3d offFrom, Entity whomGen) {
        if (whomGen.getEntityWorld() != who.getEntityWorld()) {
            return false;
        }
        return Sights.sawPoint2(who, offFrom, new Vec3d(whomGen.getX(), whomGen.getEyeY(), whomGen.getZ()));
    }

    static boolean sawPoint2(Entity who, Vec3d offFrom, Vec3d to) {
        if (offFrom.squaredDistanceTo(to) > 16384.0) {
            return false;
        }
        World world3 = who.getEntityWorld();
        Boolean blocked = (Boolean)net.donila.friend.shim.Raycasts.traverse(world3, offFrom, to, who, (body, cell) -> {
            BlockState block = world3.getBlockState(cell);
            if (Sights.through(block)) {
                return null;
            }
            return block.getRaycastShape((BlockView)world3, cell).raycast(offFrom, to, cell) != null ? Boolean.TRUE : null;
        }, body -> Boolean.FALSE);
        return blocked == false;
    }

    static boolean skySaw(Entity who, Vec3d whereTo) {
        return Sights.opens(who, whereTo, 96.0);
    }

    static boolean opens(Entity who, Vec3d whereTo, double far) {
        World world3 = who.getEntityWorld();
        Vec3d offFrom = new Vec3d(who.getX(), who.getEyeY(), who.getZ());
        Vec3d to = offFrom.add(whereTo.normalize().multiply(far));
        int top = world3.getHeight();
        Boolean blocked = (Boolean)net.donila.friend.shim.Raycasts.traverse(world3, offFrom, to, who, (body, cell) -> {
            if (cell.getY() >= top || !world3.canSetBlock(cell)) {
                return Boolean.FALSE;
            }
            BlockState block = world3.getBlockState(cell);
            if (Sights.through(block)) {
                return null;
            }
            return block.getRaycastShape((BlockView)world3, cell).raycast(offFrom, to, cell) != null ? Boolean.TRUE : null;
        }, body -> Boolean.FALSE);
        return blocked == false;
    }

    static double opensOnPrep(Entity who, Vec3d whereTo, double far) {
        World world3 = who.getEntityWorld();
        Vec3d offFrom = new Vec3d(who.getX(), who.getEyeY(), who.getZ());
        Vec3d to = offFrom.add(whereTo.normalize().multiply(far));
        int top = world3.getHeight();
        return (Double)net.donila.friend.shim.Raycasts.traverse(world3, offFrom, to, who, (body, cell) -> {
            if (cell.getY() >= top || !world3.canSetBlock(cell)) {
                return far;
            }
            BlockState block = world3.getBlockState(cell);
            if (Sights.through(block)) {
                return null;
            }
            BlockHitResult landed = block.getRaycastShape((BlockView)world3, cell).raycast(offFrom, to, cell);
            return landed != null ? Double.valueOf(landed.getPos().distanceTo(offFrom)) : null;
        }, body -> far);
    }

    static boolean sawCell(Entity who, BlockPos where) {
        return Sights.sawToCell(who, where, Vec3d.ofCenter((Vec3i)where));
    }

    public static boolean sawInCell(Entity who, BlockPos where) {
        Vec3d[] point2;
        Vec3d with = Vec3d.ofCenter((Vec3i)where);
        for (Vec3d point : point2 = new Vec3d[]{with, with.add(0.0, 0.45, 0.0), with.add(0.45, 0.2, 0.0), with.add(-0.45, 0.2, 0.0), with.add(0.0, 0.2, 0.45), with.add(0.0, 0.2, -0.45)}) {
            if (!Sights.sawToCell(who, where, point)) continue;
            return true;
        }
        return false;
    }

    private static boolean sawToCell(Entity who, BlockPos where, Vec3d to) {
        World world3 = who.getEntityWorld();
        Vec3d offFrom = new Vec3d(who.getX(), who.getEyeY(), who.getZ());
        if (offFrom.squaredDistanceTo(to) > 2304.0) {
            return false;
        }
        Boolean blocked = (Boolean)net.donila.friend.shim.Raycasts.traverse(world3, offFrom, to, who, (body, cell) -> {
            if (cell.equals(where)) {
                return Boolean.FALSE;
            }
            BlockState block = world3.getBlockState(cell);
            if (Sights.through(block)) {
                return null;
            }
            return block.getRaycastShape((BlockView)world3, cell).raycast(offFrom, to, cell) != null ? Boolean.TRUE : null;
        }, body -> Boolean.FALSE);
        return blocked == false;
    }

    static Landmark landmark(BlockState state) {
        if (state.getBlock().isIn(BlockTags.LEAVES)) {
            return Landmark.LEAF;
        }
        if (state.isOf(Blocks.WATER)) {
            return Landmark.WATER;
        }
        if (state.getLuminance() >= 10) {
            return Landmark.LIGHT_N;
        }
        if (state.getBlock().isIn(BlockTags.SMALL_FLOWERS) || state.getBlock().isIn(BlockTags.TALL_FLOWERS) || state.isOf(Blocks.RED_MUSHROOM) || state.isOf(Blocks.BROWN_MUSHROOM)) {
            return Landmark.FLOWER;
        }
        if (Sights.ore(state)) {
            return Landmark.ORE;
        }
        return Sights.curious(state) ? Landmark.THING : null;
    }

    private static boolean ore(BlockState state) {
        return state.getBlock() instanceof OreBlock || state.isOf(Blocks.NETHER_QUARTZ_ORE) || state.isOf(Blocks.ANCIENT_DEBRIS);
    }

    static List<Notable> landmark2(World level, Entity who, int radius, int height, Random lot) {
        Landmark[] all = Landmark.values();
        ArrayList<List<Notable>> along = new ArrayList<List<Notable>>();
        int[] all2 = new int[all.length];
        for (int i = 0; i < all.length; ++i) {
            along.add(new ArrayList());
        }
        BlockPos centre = who.getBlockPos();
        int minX = centre.getX() - radius;
        int maxX = centre.getX() + radius;
        int minZ = centre.getZ() - radius;
        int maxZ = centre.getZ() + radius;
        int minY = Math.max(0, centre.getY() - height);
        int maxY = Math.min(level.getHeight() - 1, centre.getY() + height);
        for (int cx = minX >> 4; cx <= maxX >> 4; ++cx) {
            for (int cz = minZ >> 4; cz <= maxZ >> 4; ++cz) {
                WorldChunk worldChunk = level.getChunkManager().getWorldChunk(cx, cz);
                if (worldChunk == null) continue;
                for (int sy = minY >> 4; sy <= maxY >> 4; ++sy) {
                    ChunkSection section;
                    int index = sy;
                    if (index < 0 || index >= worldChunk.getSectionArray().length || (section = worldChunk.getSectionArray()[index]).isEmpty() || !section.hasAny(state -> Sights.landmark(state) != null)) continue;
                    int x0 = Math.max(minX, ChunkSectionPos.getBlockCoord((int)cx));
                    int x1 = Math.min(maxX, ChunkSectionPos.getBlockCoord((int)cx) + 15);
                    int y0 = Math.max(minY, ChunkSectionPos.getBlockCoord((int)sy));
                    int y1 = Math.min(maxY, ChunkSectionPos.getBlockCoord((int)sy) + 15);
                    int z0 = Math.max(minZ, ChunkSectionPos.getBlockCoord((int)cz));
                    int z1 = Math.min(maxZ, ChunkSectionPos.getBlockCoord((int)cz) + 15);
                    for (int y = y0; y <= y1; ++y) {
                        for (int x = x0; x <= x1; ++x) {
                            for (int z = z0; z <= z1; ++z) {
                                Landmark kind = Sights.landmark(section.getBlockState(x & 0xF, y & 0xF, z & 0xF));
                                if (kind == null) continue;
                                int i = kind.ordinal();
                                List take = (List)along.get(i);
                                Notable thisName = new Notable(kind, new BlockPos(x, y, z));
                                int n = i;
                                all2[n] = all2[n] + 1;
                                if (take.size() < 12) {
                                    take.add(thisName);
                                    continue;
                                }
                                int whereTo = lot.nextInt(all2[i]);
                                if (whereTo >= 12) continue;
                                take.set(whereTo, thisName);
                            }
                        }
                    }
                }
            }
        }
        ArrayList<Notable> cameOut = new ArrayList<Notable>();
        for (List<Notable> list : along) {
            cameOut.addAll(list);
        }
        return cameOut;
    }

    static boolean through(BlockState block) {
        Block b = block.getBlock();
        return b instanceof TransparentBlock || b instanceof PaneBlock || b instanceof FenceBlock || b instanceof FenceGateBlock || b instanceof WallBlock;
    }

    static List<Thing> around(World level, Entity who, int radius, int height) {
        ArrayList<Thing> found = new ArrayList<Thing>();
        BlockPos centre = who.getBlockPos();
        Box box = new Box(centre).expand((double)radius, (double)height, (double)radius);
        for (MobEntity alive : level.getEntitiesByClass(MobEntity.class, box, who2 -> Sights.alive((Entity)who2) && !Lines.fromAfar((Entity)who2))) {
            found.add(new Thing(alive.getType().getName().getString(), null, (Entity)alive));
        }
        int minX = centre.getX() - radius;
        int maxX = centre.getX() + radius;
        int minZ = centre.getZ() - radius;
        int maxZ = centre.getZ() + radius;
        int minY = Math.max(0, centre.getY() - height);
        int maxY = Math.min(level.getHeight() - 1, centre.getY() + height);
        for (int cx = minX >> 4; cx <= maxX >> 4; ++cx) {
            for (int cz = minZ >> 4; cz <= maxZ >> 4; ++cz) {
                WorldChunk chunk = level.getChunkManager().getWorldChunk(cx, cz);
                if (chunk == null) continue;
                for (int sy = minY >> 4; sy <= maxY >> 4; ++sy) {
                    ChunkSection section;
                    int index = sy;
                    if (index < 0 || index >= chunk.getSectionArray().length || (section = chunk.getSectionArray()[index]).isEmpty() || !section.hasAny(Sights::curious) || !Sights.scan(section, found, Math.max(minX, ChunkSectionPos.getBlockCoord((int)cx)), Math.min(maxX, ChunkSectionPos.getBlockCoord((int)cx) + 15), Math.max(minY, ChunkSectionPos.getBlockCoord((int)sy)), Math.min(maxY, ChunkSectionPos.getBlockCoord((int)sy) + 15), Math.max(minZ, ChunkSectionPos.getBlockCoord((int)cz)), Math.min(maxZ, ChunkSectionPos.getBlockCoord((int)cz) + 15))) continue;
                    return found;
                }
            }
        }
        return found;
    }

    private static boolean scan(ChunkSection section, List<Thing> found, int x0, int x1, int y0, int y1, int z0, int z1) {
        for (int y = y0; y <= y1; ++y) {
            for (int x = x0; x <= x1; ++x) {
                for (int z = z0; z <= z1; ++z) {
                    BlockState state = section.getBlockState(x & 0xF, y & 0xF, z & 0xF);
                    if (!Sights.curious(state)) continue;
                    found.add(new Thing(state.getBlock().getName().getString(), new BlockPos(x, y, z), null));
                    if (found.size() < 256) continue;
                    return true;
                }
            }
        }
        return false;
    }

    static boolean curious(BlockState state) {
        Block block = state.getBlock();
        if (block instanceof AbstractChestBlock || block instanceof AbstractFurnaceBlock || block instanceof CraftingTableBlock || (block instanceof TorchBlock || block instanceof WallTorchBlock)) {
            return true;
        }
        if (block instanceof BedBlock) {
            return state.get((Property)BedBlock.PART) == BedPart.HEAD;
        }
        if (block instanceof DoorBlock) {
            return state.get((Property)DoorBlock.HALF) == DoubleBlockHalf.LOWER;
        }
        return false;
    }

    static enum Landmark {
        LIGHT_N("на свет"),
        FLOWER("на цветок"),
        ORE("на руду"),
        THING("на вещь"),
        LEAF("на листву"),
        WATER("на воду");

        final String word;

        private Landmark(String word) {
            this.word = word;
        }
    }

    record Notable(Landmark kind, BlockPos where) {
    }

    record Thing(String what, BlockPos cell, Entity animal) {
        Vec3d point() {
            return this.animal != null ? new Vec3d(this.animal.getX(), this.animal.getEyeY(), this.animal.getZ()) : Vec3d.ofCenter((Vec3i)this.cell);
        }

        BlockPos where() {
            return this.animal != null ? this.animal.getBlockPos() : this.cell;
        }

        Object key() {
            return this.animal != null ? this.animal.getUuid() : this.cell;
        }

        boolean still(Entity who, double reach) {
            return this.animal == null || this.animal.isAlive() && !this.animal.removed && (double)this.animal.distanceTo(who) <= reach;
        }
    }
}

