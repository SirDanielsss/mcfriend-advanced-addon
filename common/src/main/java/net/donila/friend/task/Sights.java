package net.donila.friend.task;

import java.util.ArrayList;
import java.util.List;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.talk.Lines;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.AbstractChestBlock;
import net.minecraft.world.level.block.AbstractFurnaceBlock;
import net.minecraft.world.level.block.BaseTorchBlock;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CraftingTableBlock;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.FenceBlock;
import net.minecraft.world.level.block.FenceGateBlock;
import net.minecraft.world.level.block.IronBarsBlock;
import net.minecraft.world.level.block.TransparentBlock;
import net.minecraft.world.level.block.WallBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;

public final class Sights {
    private static final int LIMIT = 256;
    static final double FLOOR = 60.0;
    private static final double SKY_FAR = 96.0;
    private static final int BRIGHT = 10;
    private static final int WILL_NOTICE_KIND = 12;

    private Sights() {
    }

    static boolean alive(Entity who2) {
        return who2.isAlive() && (who2 instanceof Animal || Lines.know(who2)) && !Threat.threat(who2) && !Lines.afraid(who2);
    }

    static boolean saw22(Entity who, Entity whomGen) {
        return saw22(who, who.getEyePosition(), whomGen);
    }

    public static boolean sawYouDat(Entity who, Entity you) {
        return saw22(who, you);
    }

    static BlockPos fromWhereSaw(BoryaEntity who, Entity you) {
        return Spots.near(
            who.level(), Spots.of(who.level()), you.blockPosition(), 2, 4, 4, 3, who.blockPosition(), who.getBbHeight(), place3 -> sawFromThere(who, place3, you)
        );
    }

    public static boolean beforeEye(Entity who, Vec3 point) {
        Vec3 to = point.subtract(who.getEyePosition());
        double length = to.length();
        return length < 0.01 ? true : who.getViewVector(1.0F).dot(to) / length >= Math.cos(Math.toRadians(60.0));
    }

    static boolean saw2(Entity who, Entity whomGen) {
        return beforeEye(who, whomGen.getBoundingBox().getCenter()) && saw22(who, whomGen);
    }

    static boolean sawParts(Entity who, Entity whomGen) {
        if (whomGen.level() != who.level()) {
            return false;
        }

        Vec3 eye2 = who.getEyePosition();

        for (Vec3 point : point2(whomGen.getBoundingBox())) {
            if (beforeEye(who, point) && sawPoint2(who, eye2, point)) {
                return true;
            }
        }

        return false;
    }

    static boolean sawParts2(Entity who, Entity whomGen) {
        if (whomGen.level() != who.level()) {
            return false;
        }

        Vec3 eye2 = who.getEyePosition();

        for (Vec3 point : point2(whomGen.getBoundingBox())) {
            if (sawPoint2(who, eye2, point)) {
                return true;
            }
        }

        return false;
    }

    static boolean sawPartsAhead(Entity who, Entity whomGen) {
        if (whomGen.level() != who.level()) {
            return false;
        }

        Vec3 eye2 = who.getEyePosition();
        double look3X = -Math.sin(Math.toRadians(who.getYHeadRot()));
        double look3Z = Math.cos(Math.toRadians(who.getYHeadRot()));

        for (Vec3 point : point2(whomGen.getBoundingBox())) {
            double dx = point.x - eye2.x;
            double dz = point.z - eye2.z;
            boolean front = dx * dx + dz * dz < 1.0E-4 || look3X * dx + look3Z * dz >= 0.0;
            if (front && sawPoint2(who, eye2, point)) {
                return true;
            }
        }

        return false;
    }

    private static List<Vec3> point2(AABB box) {
        AABB inside = box.deflate(0.1);
        Vec3 middle = box.getCenter();
        List<Vec3> point2 = new ArrayList<>();
        point2.add(middle);
        point2.add(new Vec3(middle.x, inside.maxY, middle.z));

        for (double x : new double[]{inside.minX, inside.maxX}) {
            for (double y : new double[]{inside.minY, inside.maxY}) {
                for (double z : new double[]{inside.minZ, inside.maxZ}) {
                    point2.add(new Vec3(x, y, z));
                }
            }
        }

        return point2;
    }

    static boolean sawPoint(Entity who, Vec3 point) {
        return beforeEye(who, point) && sawCell(who, BlockPos.containing(point));
    }

    static boolean sawFromThere(Entity who, BlockPos stands2, Entity whomGen) {
        return saw22(who, new Vec3(stands2.getX() + 0.5, stands2.getY() + who.getEyeHeight(), stands2.getZ() + 0.5), whomGen);
    }

    private static boolean saw22(Entity who, Vec3 offFrom, Entity whomGen) {
        return whomGen.level() != who.level() ? false : sawPoint2(who, offFrom, whomGen.getEyePosition());
    }

    static boolean sawPoint2(Entity who, Vec3 offFrom, Vec3 to) {
        if (offFrom.distanceToSqr(to) > 16384.0) {
            return false;
        }

        Level world3 = who.level();
        Boolean blocked = (Boolean)BlockGetter.traverseBlocks(offFrom, to, CollisionContext.of(who), (body, cell) -> {
            BlockState block = world3.getBlockState(cell);
            if (through(block)) {
                return null;
            } else {
                return block.getVisualShape(world3, cell, body).clip(offFrom, to, cell) != null ? Boolean.TRUE : null;
            }
        }, body -> Boolean.FALSE);
        return !blocked;
    }

    static boolean skySaw(Entity who, Vec3 whereTo) {
        return opens(who, whereTo, 96.0);
    }

    static boolean opens(Entity who, Vec3 whereTo, double far) {
        Level world3 = who.level();
        Vec3 offFrom = who.getEyePosition();
        Vec3 to = offFrom.add(whereTo.normalize().scale(far));
        int top = world3.getMaxBuildHeight();
        Boolean blocked = (Boolean)BlockGetter.traverseBlocks(offFrom, to, CollisionContext.of(who), (body, cell) -> {
            if (cell.getY() < top && world3.isLoaded(cell)) {
                BlockState block = world3.getBlockState(cell);
                if (through(block)) {
                    return null;
                } else {
                    return block.getVisualShape(world3, cell, body).clip(offFrom, to, cell) != null ? Boolean.TRUE : null;
                }
            } else {
                return Boolean.FALSE;
            }
        }, body -> Boolean.FALSE);
        return !blocked;
    }

    static double opensOnPrep(Entity who, Vec3 whereTo, double far) {
        Level world3 = who.level();
        Vec3 offFrom = who.getEyePosition();
        Vec3 to = offFrom.add(whereTo.normalize().scale(far));
        int top = world3.getMaxBuildHeight();
        return (Double)BlockGetter.traverseBlocks(offFrom, to, CollisionContext.of(who), (body, cell) -> {
            if (cell.getY() < top && world3.isLoaded(cell)) {
                BlockState block = world3.getBlockState(cell);
                if (through(block)) {
                    return null;
                }

                BlockHitResult landed = block.getVisualShape(world3, cell, body).clip(offFrom, to, cell);
                return landed != null ? landed.getLocation().distanceTo(offFrom) : null;
            } else {
                return far;
            }
        }, body -> far);
    }

    static boolean sawCell(Entity who, BlockPos where) {
        return sawToCell(who, where, Vec3.atCenterOf(where));
    }

    public static boolean sawInCell(Entity who, BlockPos where) {
        Vec3 with = Vec3.atCenterOf(where);
        Vec3[] point2 = new Vec3[]{with, with.add(0.0, 0.45, 0.0), with.add(0.45, 0.2, 0.0), with.add(-0.45, 0.2, 0.0), with.add(0.0, 0.2, 0.45), with.add(0.0, 0.2, -0.45)};

        for (Vec3 point : point2) {
            if (sawToCell(who, where, point)) {
                return true;
            }
        }

        return false;
    }

    private static boolean sawToCell(Entity who, BlockPos where, Vec3 to) {
        Level world3 = who.level();
        Vec3 offFrom = who.getEyePosition();
        if (offFrom.distanceToSqr(to) > 2304.0) {
            return false;
        }

        Boolean blocked = (Boolean)BlockGetter.traverseBlocks(offFrom, to, CollisionContext.of(who), (body, cell) -> {
            if (cell.equals(where)) {
                return Boolean.FALSE;
            } else {
                BlockState block = world3.getBlockState(cell);
                if (through(block)) {
                    return null;
                } else {
                    return block.getVisualShape(world3, cell, body).clip(offFrom, to, cell) != null ? Boolean.TRUE : null;
                }
            }
        }, body -> Boolean.FALSE);
        return !blocked;
    }

    static Sights.Landmark landmark(BlockState state) {
        if (state.is(BlockTags.LEAVES)) {
            return Sights.Landmark.LEAF;
        } else if (state.is(Blocks.WATER)) {
            return Sights.Landmark.WATER;
        } else if (state.getLightEmission() >= 10) {
            return Sights.Landmark.LIGHT_N;
        } else if (state.is(BlockTags.SMALL_FLOWERS)
            || state.is(BlockTags.TALL_FLOWERS)
            || state.is(Blocks.RED_MUSHROOM)
            || state.is(Blocks.BROWN_MUSHROOM)) {
            return Sights.Landmark.FLOWER;
        } else if (ore(state)) {
            return Sights.Landmark.ORE;
        } else {
            return curious(state) ? Sights.Landmark.THING : null;
        }
    }

    private static boolean ore(BlockState state) {
        return state.is(BlockTags.COAL_ORES)
            || state.is(BlockTags.IRON_ORES)
            || state.is(BlockTags.COPPER_ORES)
            || state.is(BlockTags.GOLD_ORES)
            || state.is(BlockTags.REDSTONE_ORES)
            || state.is(BlockTags.LAPIS_ORES)
            || state.is(BlockTags.DIAMOND_ORES)
            || state.is(BlockTags.EMERALD_ORES)
            || state.is(Blocks.NETHER_QUARTZ_ORE)
            || state.is(Blocks.ANCIENT_DEBRIS);
    }

    static List<Sights.Notable> landmark2(Level level, Entity who, int radius, int height, RandomSource lot) {
        Sights.Landmark[] all = Sights.Landmark.values();
        List<List<Sights.Notable>> along = new ArrayList<>();
        int[] all2 = new int[all.length];

        for (int i = 0; i < all.length; i++) {
            along.add(new ArrayList<>());
        }

        BlockPos centre = who.blockPosition();
        int minX = centre.getX() - radius;
        int maxX = centre.getX() + radius;
        int minZ = centre.getZ() - radius;
        int maxZ = centre.getZ() + radius;
        int minY = Math.max(level.getMinBuildHeight(), centre.getY() - height);
        int maxY = Math.min(level.getMaxBuildHeight() - 1, centre.getY() + height);

        for (int cx = minX >> 4; cx <= maxX >> 4; cx++) {
            for (int cz = minZ >> 4; cz <= maxZ >> 4; cz++) {
                LevelChunk chunk = level.getChunkSource().getChunkNow(cx, cz);
                if (chunk != null) {
                    for (int sy = minY >> 4; sy <= maxY >> 4; sy++) {
                        int index = chunk.getSectionIndexFromSectionY(sy);
                        if (index >= 0 && index < chunk.getSections().length) {
                            LevelChunkSection section = chunk.getSection(index);
                            if (!section.hasOnlyAir() && section.maybeHas(state -> landmark(state) != null)) {
                                int x0 = Math.max(minX, SectionPos.sectionToBlockCoord(cx));
                                int x1 = Math.min(maxX, SectionPos.sectionToBlockCoord(cx) + 15);
                                int y0 = Math.max(minY, SectionPos.sectionToBlockCoord(sy));
                                int y1 = Math.min(maxY, SectionPos.sectionToBlockCoord(sy) + 15);
                                int z0 = Math.max(minZ, SectionPos.sectionToBlockCoord(cz));
                                int z1 = Math.min(maxZ, SectionPos.sectionToBlockCoord(cz) + 15);

                                for (int y = y0; y <= y1; y++) {
                                    for (int x = x0; x <= x1; x++) {
                                        for (int z = z0; z <= z1; z++) {
                                            Sights.Landmark kind = landmark(section.getBlockState(x & 15, y & 15, z & 15));
                                            if (kind != null) {
                                                int i = kind.ordinal();
                                                List<Sights.Notable> take = along.get(i);
                                                Sights.Notable thisName = new Sights.Notable(kind, new BlockPos(x, y, z));
                                                all2[i]++;
                                                if (take.size() < 12) {
                                                    take.add(thisName);
                                                } else {
                                                    int whereTo = lot.nextInt(all2[i]);
                                                    if (whereTo < 12) {
                                                        take.set(whereTo, thisName);
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        List<Sights.Notable> cameOut = new ArrayList<>();

        for (List<Sights.Notable> take : along) {
            cameOut.addAll(take);
        }

        return cameOut;
    }

    static boolean through(BlockState block) {
        Block b = block.getBlock();
        return b instanceof TransparentBlock || b instanceof IronBarsBlock || b instanceof FenceBlock || b instanceof FenceGateBlock || b instanceof WallBlock;
    }

    static List<Sights.Thing> around(Level level, Entity who, int radius, int height) {
        List<Sights.Thing> found = new ArrayList<>();
        BlockPos centre = who.blockPosition();
        AABB box = new AABB(centre).inflate(radius, height, radius);

        for (Mob alive : level.getEntitiesOfClass(Mob.class, box, who2 -> alive(who2) && !Lines.fromAfar(who2))) {
            found.add(new Sights.Thing(alive.getType().getDescription().getString(), null, alive));
        }

        int minX = centre.getX() - radius;
        int maxX = centre.getX() + radius;
        int minZ = centre.getZ() - radius;
        int maxZ = centre.getZ() + radius;
        int minY = Math.max(level.getMinBuildHeight(), centre.getY() - height);
        int maxY = Math.min(level.getMaxBuildHeight() - 1, centre.getY() + height);

        for (int cx = minX >> 4; cx <= maxX >> 4; cx++) {
            for (int cz = minZ >> 4; cz <= maxZ >> 4; cz++) {
                LevelChunk chunk = level.getChunkSource().getChunkNow(cx, cz);
                if (chunk != null) {
                    for (int sy = minY >> 4; sy <= maxY >> 4; sy++) {
                        int index = chunk.getSectionIndexFromSectionY(sy);
                        if (index >= 0 && index < chunk.getSections().length) {
                            LevelChunkSection section = chunk.getSection(index);
                            if (!section.hasOnlyAir()
                                && section.maybeHas(Sights::curious)
                                && scan(
                                    section,
                                    found,
                                    Math.max(minX, SectionPos.sectionToBlockCoord(cx)),
                                    Math.min(maxX, SectionPos.sectionToBlockCoord(cx) + 15),
                                    Math.max(minY, SectionPos.sectionToBlockCoord(sy)),
                                    Math.min(maxY, SectionPos.sectionToBlockCoord(sy) + 15),
                                    Math.max(minZ, SectionPos.sectionToBlockCoord(cz)),
                                    Math.min(maxZ, SectionPos.sectionToBlockCoord(cz) + 15)
                                )) {
                                return found;
                            }
                        }
                    }
                }
            }
        }

        return found;
    }

    private static boolean scan(LevelChunkSection section, List<Sights.Thing> found, int x0, int x1, int y0, int y1, int z0, int z1) {
        for (int y = y0; y <= y1; y++) {
            for (int x = x0; x <= x1; x++) {
                for (int z = z0; z <= z1; z++) {
                    BlockState state = section.getBlockState(x & 15, y & 15, z & 15);
                    if (curious(state)) {
                        found.add(new Sights.Thing(state.getBlock().getName().getString(), new BlockPos(x, y, z), null));
                        if (found.size() >= 256) {
                            return true;
                        }
                    }
                }
            }
        }

        return false;
    }

    static boolean curious(BlockState state) {
        Block block = state.getBlock();
        if (block instanceof AbstractChestBlock
            || block instanceof AbstractFurnaceBlock
            || block instanceof CraftingTableBlock
            || block instanceof BaseTorchBlock) {
            return true;
        } else if (block instanceof BedBlock) {
            return state.getValue(BedBlock.PART) == BedPart.HEAD;
        } else {
            return block instanceof DoorBlock ? state.getValue(DoorBlock.HALF) == DoubleBlockHalf.LOWER : false;
        }
    }

    record Thing(String what, BlockPos cell, Entity animal) {
        Vec3 point() {
            return this.animal != null ? this.animal.getEyePosition() : Vec3.atCenterOf(this.cell);
        }

        BlockPos where() {
            return this.animal != null ? this.animal.blockPosition() : this.cell;
        }

        Object key() {
            return this.animal != null ? this.animal.getUUID() : this.cell;
        }

        boolean still(Entity who, double reach) {
            return this.animal == null || this.animal.isAlive() && !this.animal.isRemoved() && this.animal.distanceTo(who) <= reach;
        }
    }

    enum Landmark {
        LIGHT_N("на свет"),
        FLOWER("на цветок"),
        ORE("на руду"),
        THING("на вещь"),
        LEAF("на листву"),
        WATER("на воду");

        final String word;

        Landmark(String word) {
            this.word = word;
        }
    }

    record Notable(Sights.Landmark kind, BlockPos where) {
    }
}
