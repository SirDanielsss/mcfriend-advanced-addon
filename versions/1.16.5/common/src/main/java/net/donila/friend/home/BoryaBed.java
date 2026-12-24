/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.home;

import java.util.HashSet;
import java.util.Set;
import net.donila.friend.McFriend;
import net.donila.friend.diary.Diary;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.home.HomeMemory;
import net.donila.friend.home.Placed;
import net.donila.friend.perception.Weather;
import net.donila.friend.talk.Lines;
import net.donila.friend.talk.Remark;
import net.donila.friend.task.NothingToDo;
import net.donila.friend.task.Sights;
import net.donila.friend.task.Sleep;
import net.donila.friend.task.Task;
import net.minecraft.block.BedBlock;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.enums.BedPart;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.BedItem;
import net.minecraft.item.ItemConvertible;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.util.registry.Registry;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.BlockSoundGroup;
import net.minecraft.sound.SoundCategory;
import net.minecraft.state.property.Property;
import net.minecraft.util.Hand;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.Vec3i;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.poi.PointOfInterestStorage;
import net.minecraft.world.poi.PointOfInterestType;
import net.donila.friend.shim.Poi;

public final class BoryaBed {
    public static final String MY = "моя кровать";
    public static final String OCCUPIED = "ты лёг в мою кровать";
    public static final String BROKE = "сломали мою кровать";
    private static final Object WHERE_WAS = new Object();
    private static final Object NEW = new Object();
    public static final String TRANSFER = "перенёс кровать";
    public static final String WET = "сплю под дождём";
    public static final int TRANSFER2 = 2;
    private static final int NEARBY = 4;
    private static final int SEARCH = 48;
    private BlockPos where;
    private boolean assigned;
    private BlockPos unreachable;
    private long nightsUnreachable = -1L;
    private Block carry;
    private BlockPos takeFromHere;
    private BlockPos carryIn;
    private Direction carryLook;
    private double pastTookOff = -1.0;
    private double pastSetDown = -1.0;
    private BlockPos yields2;
    private long yieldsTo = -1L;
    private double pastGrumbling = -1.0;
    private int cracks = -1;
    private int transfer;
    private long nightsTransfer = -1L;
    static final double SAW_PLACE = 16.0;
    private long wholeSaw = -1L;
    static final int ON_PREP_EYE = 40;
    static final double CLOSE = 2.5;
    private boolean newSay;
    private long newWith;
    private static final long NEW_REMEMBERS = 6000L;
    private static final double NEW_NEAREST = 6.0;
    private static final double NEW_YOU_NEAREST = 16.0;
    private BlockPos replacement;
    private long nightsReplacement = -1L;
    private long nightsGrumbling = -1L;

    public BlockPos where() {
        return this.where;
    }

    public void yields2(BlockPos where, long to) {
        this.yields2 = where == null ? null : where.toImmutable();
        this.yieldsTo = to;
    }

    public boolean yields22(BlockPos where, long now2) {
        return this.yields2 != null && this.yields2.equals(where) && now2 < this.yieldsTo;
    }

    public double pastTookOff() {
        return this.pastTookOff;
    }

    public double pastSetDown() {
        return this.pastSetDown;
    }

    public void pastTookOff(double degrees) {
        this.pastTookOff = degrees;
    }

    public void pastSetDown(double degrees) {
        this.pastSetDown = degrees;
    }

    public double pastGrumbling() {
        return this.pastGrumbling;
    }

    public void pastGrumbling(double degrees) {
        this.pastGrumbling = degrees;
    }

    public int cracks() {
        return this.cracks;
    }

    public void cracks(int stage) {
        this.cracks = stage;
    }

    public void unreachable(BlockPos bed, ServerWorld world3) {
        this.unreachable = bed.toImmutable();
        this.nightsUnreachable = world3.getTimeOfDay() / 24000L;
    }

    public boolean reachable(BlockPos bed, ServerWorld world3) {
        return !bed.equals(this.unreachable) || world3.getTimeOfDay() / 24000L != this.nightsUnreachable;
    }

    public boolean assigned() {
        return this.assigned;
    }

    public void assigned2(BoryaEntity who, BlockPos headboard) {
        this.where = headboard.toImmutable();
        this.assigned = true;
        this.newSay = false;
        McFriend.LOGGER.info("Боря: моя кровать — {} (назначили)", this.where.toShortString());
        BoryaBed.written2(who, MY, "назначили");
    }

    public void check(BoryaEntity who) {
        BlockPos newName;
        ServerWorld world3;
        block13: {
            block12: {
                World world = who.getEntityWorld();
                if (!(world instanceof ServerWorld)) break block12;
                world3 = (ServerWorld)world;
                if (this.carry == null) break block13;
            }
            return;
        }
        Set<BlockPos> player = BoryaBed.bedPlayer(world3);
        HomeMemory.Home home = who.home().home();
        if (this.where != null) {
            if (!this.assigned && (home == null || !BoryaBed.inHome(home, this.where))) {
                this.lost(who, null, "она не в главном доме");
            } else if (!BoryaBed.headboard(world3, this.where)) {
                if (BoryaBed.noticedWillVanish(who, this.where, this.wholeSaw)) {
                    this.lost(who, BROKE, "сломали");
                }
            } else if (!this.assigned && BoryaBed.bedInHome(world3, home) < 2) {
                this.lost(who, null, "кровать в доме одна — твоя");
            }
        }
        if (this.where == null && home != null && (newName = BoryaBed.choice(world3, home, player)) != null) {
            this.where = newName;
            this.assigned = false;
            this.newSay = true;
            this.newWith = world3.getTime();
            McFriend.LOGGER.info("Боря: моя кровать — {} (твоя вторая в доме)", newName.toShortString());
            BoryaBed.written2(who, MY, "вторая в доме");
        }
    }

    public static boolean noticedWillVanish(BoryaEntity who, BlockPos where, long wholeSaw) {
        double far = new Vec3d(who.getX(), who.getEyeY(), who.getZ()).distanceTo(Vec3d.ofCenter((Vec3i)where));
        if (far <= 2.5) {
            return true;
        }
        return wholeSaw >= 0L && who.getEntityWorld().getTime() - wholeSaw <= 40L && BoryaBed.sawPlace(who, where);
    }

    public void look(BoryaEntity who) {
        ServerWorld world3;
        block7: {
            block6: {
                World world = who.getEntityWorld();
                if (!(world instanceof ServerWorld)) break block6;
                world3 = (ServerWorld)world;
                if (this.where != null && this.carry == null) break block7;
            }
            return;
        }
        if (BoryaBed.headboard(world3, this.where)) {
            if (BoryaBed.sawPlace(who, this.where)) {
                this.wholeSaw = world3.getTime();
            }
            return;
        }
        if (BoryaBed.noticedWillVanish(who, this.where, this.wholeSaw)) {
            this.lost(who, BROKE, "сломали");
        }
    }

    public static boolean sawPlace(BoryaEntity who, BlockPos where) {
        Vec3d middle = Vec3d.ofCenter((Vec3i)where);
        double far = new Vec3d(who.getX(), who.getEyeY(), who.getZ()).distanceTo(middle);
        if (far <= 2.5) {
            return true;
        }
        return far <= 16.0 && Sights.beforeEye((Entity)who, middle) && Sights.sawInCell((Entity)who, where);
    }

    public void noOnPrepPlace(BoryaEntity who) {
        ServerWorld world3;
        World world;
        if (this.where != null && (world = who.getEntityWorld()) instanceof ServerWorld && !BoryaBed.headboard(world3 = (ServerWorld)world, this.where)) {
            this.lost(who, BROKE, "сломали — пришёл, а её нет");
        }
    }

    private void lost(BoryaEntity who, String event, String whySo) {
        McFriend.LOGGER.info("Боря: кровать {} больше не моя — {}", this.where.toShortString(), whySo);
        if (event != null) {
            BoryaBed.written2(who, event, whySo);
        }
        if (BROKE.equals(event) && !who.isSleeping() && Remark.say2(who, Lines.BED_BROKE, WHERE_WAS)) {
            who.lookForNowSay(new Vec3d((double)this.where.getX() + 0.5, (double)this.where.getY() + 0.3, (double)this.where.getZ() + 0.5), WHERE_WAS);
        }
        this.where = null;
        this.assigned = false;
        this.newSay = false;
    }

    public void sayAboutItNew(BoryaEntity who) {
        if (!this.newSay || this.where == null) {
            return;
        }
        if (this.where.equals(who.getSleepingPosition().orElse(null)) || who.getEntityWorld().getTime() - this.newWith > 6000L) {
            this.newSay = false;
            return;
        }
        if (who.isSleeping() || who.inFaint() || who.bubble().say()) {
            return;
        }
        Task task2 = who.tasks().current();
        if (who.angry() || who.fleeing() || task2 != null && !(task2 instanceof NothingToDo) && !(task2 instanceof Sleep) && !"ходить за мной".equals(task2.name())) {
            return;
        }
        if (this.where.getSquaredDistance(who.getBlockPos()) > 36.0 || who.getEntityWorld().getClosestPlayer((Entity)who, 16.0) == null) {
            return;
        }
        if (Remark.say2(who, Lines.NEW_BED, NEW, Set.of("сам"))) {
            this.newSay = false;
            who.lookForNowSay(new Vec3d((double)this.where.getX() + 0.5, (double)this.where.getY() + 0.3, (double)this.where.getZ() + 0.5), NEW);
        }
    }

    private static void written2(BoryaEntity who, String event, String how) {
        who.diary().write(who.getEntityWorld().getTime(), event, how, "кровать", 1, "кровать");
    }

    static int bedInHome(ServerWorld world3, HomeMemory.Home home) {
        Placed setDown = Placed.of(world3);
        return (int)Poi.positions(world3, type -> type == PointOfInterestType.HOME, where -> setDown.exists((BlockPos)where) && BoryaBed.headboard(world3, where) && BoryaBed.inHome(home, where), new BlockPos((double)home.x(), (double)home.lower(), (double)home.z()), 48, PointOfInterestStorage.OccupationStatus.ANY).count();
    }

    public static Set<BlockPos> bedYour(ServerWorld world3, BoryaEntity who) {
        HashSet<BlockPos> your = new HashSet<BlockPos>(BoryaBed.bedPlayer(world3));
        HomeMemory.Home home = who.home().home();
        if (home == null) {
            return your;
        }
        BlockPos own2 = who.bed().where();
        Placed setDown = Placed.of(world3);
        Poi.positions(world3, type -> type == PointOfInterestType.HOME, where -> setDown.exists((BlockPos)where) && BoryaBed.headboard(world3, where) && BoryaBed.inHome(home, where) && !where.equals(own2), new BlockPos((double)home.x(), (double)home.lower(), (double)home.z()), 48, PointOfInterestStorage.OccupationStatus.ANY).forEach(your::add);
        return your;
    }

    static BlockPos choice(ServerWorld world3, HomeMemory.Home home, Set<BlockPos> player) {
        if (BoryaBed.bedInHome(world3, home) < 2) {
            return null;
        }
        BlockPos offFrom = null;
        for (BlockPos toward : player) {
            if (!BoryaBed.inHome(home, toward)) continue;
            offFrom = toward;
            break;
        }
        if (offFrom == null) {
            offFrom = new BlockPos((double)home.x(), (double)home.lower(), (double)home.z());
        }
        Placed setDown = Placed.of(world3);
        return Poi.positions(world3, type -> type == PointOfInterestType.HOME, where -> !player.contains(where) && setDown.exists((BlockPos)where) && BoryaBed.headboard(world3, where) && BoryaBed.inHome(home, where), offFrom, 48, PointOfInterestStorage.OccupationStatus.ANY).findFirst().orElse(null);
    }

    public BlockPos replacement(ServerWorld world3) {
        return world3.getTimeOfDay() / 24000L == this.nightsReplacement ? this.replacement : null;
    }

    public void replacement(ServerWorld world3, BlockPos where) {
        this.replacement = where.toImmutable();
        this.nightsReplacement = world3.getTimeOfDay() / 24000L;
    }

    public void grumbling3(BoryaEntity who, ServerWorld world3, String who2) {
        long nights = world3.getTimeOfDay() / 24000L;
        if (nights == this.nightsGrumbling) {
            return;
        }
        this.nightsGrumbling = nights;
        McFriend.LOGGER.info("Боря: в моей кровати {} — ворчу, лягу в другую", who2);
        BoryaBed.written2(who, OCCUPIED, who2);
    }

    public static String whoHer(ServerWorld world3, BlockPos where) {
        for (ServerPlayerEntity player : world3.getPlayers()) {
            if (!player.isSleeping() || !where.equals(player.getSleepingPosition().orElse(null))) continue;
            return "ты";
        }
        return world3.getEntitiesByClass(LivingEntity.class, new Box(where).expand(1.0), e -> e.isSleeping() && where.equals(e.getSleepingPosition().orElse(null))).stream().map(e -> e.getName().getString()).findFirst().orElse(null);
    }

    public static Set<BlockPos> bedPlayer(ServerWorld world3) {
        HashSet<BlockPos> all = new HashSet<BlockPos>();
        for (ServerPlayerEntity player : world3.getServer().getPlayerManager().getPlayerList()) {
            if (player.getSpawnPointPosition() == null || player.getSpawnPointDimension() != world3.getRegistryKey()) continue;
            all.add(player.getSpawnPointPosition());
        }
        return all;
    }

    public static boolean headboard(ServerWorld world3, BlockPos where) {
        BlockState s = world3.getBlockState(where);
        return s.getBlock() instanceof BedBlock && s.get((Property)BedBlock.PART) == BedPart.HEAD;
    }

    public static boolean inHome(HomeMemory.Home home, BlockPos p) {
        if (p.getY() < home.lower() - 1 || p.getY() > home.top()) {
            return false;
        }
        float[] x = home.cornerX();
        float[] z = home.cornerZ();
        int n = x.length;
        double px = (double)p.getX() + 0.5;
        double pz = (double)p.getZ() + 0.5;
        if (n < 3) {
            return false;
        }
        for (int i = 0; i < n; ++i) {
            int j = (i + 1) % n;
            if (!((double)(x[j] - x[i]) * (pz - (double)z[i]) - (double)(z[j] - z[i]) * (px - (double)x[i]) < -1.0E-9)) continue;
            return false;
        }
        return true;
    }

    public static boolean underRain(ServerWorld world3, BlockPos head) {
        BlockState s = world3.getBlockState(head);
        if (!(s.getBlock() instanceof BedBlock)) {
            return false;
        }
        BlockPos feet = head.offset(((Direction)s.get((Property)BedBlock.FACING)).getOpposite());
        return Weather.falls((World)world3, head.up()) == Biome.Precipitation.RAIN || Weather.falls((World)world3, feet.up()) == Biome.Precipitation.RAIN;
    }

    public boolean carry2() {
        return this.carry != null;
    }

    public Block carry() {
        return this.carry;
    }

    public BlockPos takeFromHere() {
        return this.takeFromHere;
    }

    public BlockPos carryIn() {
        return this.carryIn;
    }

    public Direction carryLook() {
        return this.carryLook;
    }

    public void carryIn(BlockPos head, Direction look3) {
        this.carryIn = head.toImmutable();
        this.carryLook = look3;
    }

    public boolean mayAgainCarry(ServerWorld world3) {
        return world3.getTimeOfDay() / 24000L != this.nightsTransfer || this.transfer < 2;
    }

    public void take(BoryaEntity who, ServerWorld world3, BlockPos whereTo, Direction look3) {
        if (this.where == null || !BoryaBed.headboard(world3, this.where)) {
            return;
        }
        BlockPos head = this.where;
        BlockState s = world3.getBlockState(head);
        BlockPos feet = head.offset(((Direction)s.get((Property)BedBlock.FACING)).getOpposite());
        BlockState n2 = world3.getBlockState(feet);
        long nights = world3.getTimeOfDay() / 24000L;
        if (nights != this.nightsTransfer) {
            this.nightsTransfer = nights;
            this.transfer = 0;
        }
        ++this.transfer;
        this.carry = s.getBlock();
        this.takeFromHere = head.toImmutable();
        this.carryIn(whereTo, look3);
        this.where = null;
        this.assigned = false;
        who.equipStack(EquipmentSlot.OFFHAND, new ItemStack((ItemConvertible)this.carry));
        who.setEquipmentDropChance(EquipmentSlot.OFFHAND, 2.0f);
        who.swingHand(Hand.MAIN_HAND);
        world3.breakBlock(head, false, (Entity)who);
        if (n2.getBlock() instanceof BedBlock) {
            world3.syncWorldEvent(2001, feet, Block.getRawIdFromState((BlockState)n2));
            if (world3.getBlockState(feet).getBlock() instanceof BedBlock) {
                world3.removeBlock(feet, false);
            }
        }
        McFriend.LOGGER.info("Боря: снял кровать {} — несу под навес в {}", head.toShortString(), whereTo.toShortString());
    }

    public void setDown(BoryaEntity who, BlockPos head, String how) {
        this.where = head.toImmutable();
        this.assigned = true;
        this.carry = null;
        this.takeFromHere = null;
        this.carryIn = null;
        this.carryLook = null;
        BoryaBed.fromHand(who);
        McFriend.LOGGER.info("Боря: поставил кровать {} — {}", head.toShortString(), how);
        BoryaBed.written2(who, TRANSFER, how);
    }

    public void wet(BoryaEntity who, String whySo) {
        McFriend.LOGGER.info("Боря: сплю под дождём — {}", whySo);
        BoryaBed.written2(who, WET, whySo);
    }

    public static void setDown2(ServerWorld world3, BoryaEntity who, Block bed, BlockPos head, Direction look3) {
        BlockState s = (BlockState)bed.getDefaultState().with((Property)BedBlock.FACING, (Comparable)look3);
        BlockPos feet = head.offset(look3.getOpposite());
        world3.setBlockState(feet, (BlockState)s.with((Property)BedBlock.PART, (Comparable)BedPart.FOOT), 3);
        world3.setBlockState(head, (BlockState)s.with((Property)BedBlock.PART, (Comparable)BedPart.HEAD), 3);
        BlockSoundGroup sound = s.getSoundGroup();
        world3.playSound(null, head, sound.getPlaceSound(), SoundCategory.BLOCKS, (sound.getVolume() + 1.0f) / 2.0f, sound.getPitch() * 0.8f);
        /* 1.16.5: emitGameEvent вырезан (game events нет) */;
    }

    public static Vec3d middle(BlockPos head, Direction look3) {
        return Vec3d.of((Vec3i)head).add(0.5 - (double)look3.getOffsetX() * 0.5, 0.5625, 0.5 - (double)look3.getOffsetZ() * 0.5);
    }

    public static boolean nobody(ServerWorld world3, BoryaEntity who, BlockPos head, BlockPos feet) {
        Box where = new Box(head).union(new Box(feet));
        return world3.getEntitiesByClass(LivingEntity.class, where, e -> e != who).isEmpty();
    }

    public void placedNearby(BoryaEntity who, ServerWorld world3, String whySo) {
        if (this.carry == null) {
            return;
        }
        Place place3 = BoryaBed.placeNearby(who, world3);
        if (place3 != null) {
            who.swingHand(Hand.OFF_HAND);
            BoryaBed.setDown2(world3, who, this.carry, place3.head(), place3.look3());
            this.setDown(who, place3.head(), "рядом с собой — " + whySo);
            return;
        }
        BoryaBed.fromHand(who);
        ItemStack remained = who.stow(new ItemStack((ItemConvertible)this.carry));
        if (remained.isEmpty()) {
            McFriend.LOGGER.info("Боря: кровать поставить негде — убрал в мешок, поставлю, как найду место ({})", whySo);
        } else {
            who.dropStack(remained);
            McFriend.LOGGER.info("Боря: кровать поставить негде, мешок полон — бросил под ноги ({})", whySo);
        }
        this.carry = null;
        this.takeFromHere = null;
        this.carryIn = null;
        this.carryLook = null;
    }

    public boolean fromSack(BoryaEntity who, ServerWorld world3) {
        if (this.where != null || this.carry != null || world3.isDay()) {
            return false;
        }
        int slot = -1;
        for (int i = 0; i < who.bag().size(); ++i) {
            if (!(who.bag().getStack(i).getItem() instanceof BedItem)) continue;
            slot = i;
            break;
        }
        if (slot < 0) {
            return false;
        }
        Place place3 = BoryaBed.placeNearby(who, world3);
        if (place3 == null) {
            return false;
        }
        ItemStack bed = who.bag().getStack(slot);
        Block which = ((BedItem)bed.getItem()).getBlock();
        who.swingHand(Hand.MAIN_HAND);
        BoryaBed.setDown2(world3, who, which, place3.head(), place3.look3());
        bed.decrement(1);
        who.bag().setStack(slot, bed.isEmpty() ? ItemStack.EMPTY : bed);
        this.setDown(who, place3.head(), "из мешка");
        return true;
    }

    private static Place placeNearby(BoryaEntity who, ServerWorld world3) {
        BlockPos by = who.getBlockPos();
        BlockPos best = null;
        Direction bestLook3 = null;
        double better = Double.MAX_VALUE;
        for (int dy = -1; dy <= 1; ++dy) {
            for (int dx = -4; dx <= 4; ++dx) {
                for (int dz = -4; dz <= 4; ++dz) {
                    BlockPos head = by.add(dx, dy, dz);
                    for (Direction look3 : Direction.Type.HORIZONTAL) {
                        BlockPos feet = head.offset(look3.getOpposite());
                        if (!BoryaBed.fits(world3, head) || !BoryaBed.fits(world3, feet) || !BoryaBed.nobody(world3, who, head, feet)) continue;
                        boolean dry = !BoryaBed.underRainCell(world3, head) && !BoryaBed.underRainCell(world3, feet);
                        double d = head.getSquaredDistance((Vec3i)by);
                        double d2 = dry ? 10000.0 : 0.0;
                        double far = d - d2;
                        if (!(far < better)) continue;
                        better = far;
                        best = head;
                        bestLook3 = look3;
                    }
                }
            }
        }
        return best == null ? null : new Place(best.toImmutable(), bestLook3);
    }

    private static void fromHand(BoryaEntity who) {
        if (who.getOffHandStack().getItem() instanceof BedItem) {
            who.equipStack(EquipmentSlot.OFFHAND, ItemStack.EMPTY);
        }
    }

    private static boolean fits(ServerWorld world3, BlockPos toward) {
        BlockState s = world3.getBlockState(toward);
        BlockPos under = toward.down();
        return s.getFluidState().isEmpty() && (s.isAir() || s.getMaterial().isReplaceable()) && world3.getBlockState(under).isSideSolidFullSquare((BlockView)world3, under, Direction.UP);
    }

    private static boolean underRainCell(ServerWorld world3, BlockPos toward) {
        return Weather.falls((World)world3, toward) == Biome.Precipitation.RAIN;
    }

    public void save(NbtCompound tag) {
        if (this.where == null && this.carry == null) {
            return;
        }
        NbtCompound toward = new NbtCompound();
        if (this.where != null) {
            toward.putLong("где", this.where.asLong());
            toward.putBoolean("назначена", this.assigned);
        }
        if (this.carry != null) {
            toward.putString("несу", Registry.BLOCK.getId(this.carry).toString());
            if (this.takeFromHere != null) {
                toward.putLong("откуда", this.takeFromHere.asLong());
            }
            if (this.carryIn != null && this.carryLook != null) {
                toward.putLong("куда", this.carryIn.asLong());
                toward.putInt("смотрит", this.carryLook.getHorizontal());
            }
        }
        tag.put("Кровать", (NbtElement)toward);
    }

    public void load(NbtCompound tag) {
        if (!tag.contains("Кровать")) {
            return;
        }
        NbtCompound toward = tag.getCompound("Кровать");
        this.where = toward.contains("где") ? BlockPos.fromLong((long)toward.getLong("где")) : null;
        this.assigned = toward.getBoolean("назначена");
        if (toward.contains("несу")) {
            Block which = (Block)Registry.BLOCK.get(new Identifier((String)toward.getString("несу")));
            this.carry = which instanceof BedBlock ? which : Blocks.RED_BED;
            BlockPos blockPos = this.takeFromHere = toward.contains("откуда") ? BlockPos.fromLong((long)toward.getLong("откуда")) : null;
            if (toward.contains("куда")) {
                this.carryIn = BlockPos.fromLong((long)toward.getLong("куда"));
                this.carryLook = Direction.fromHorizontal((int)toward.getInt("смотрит"));
            }
        }
    }

    static {
        Diary.category2(MY, Diary.Category.IMPRESSIONS);
        Diary.category2(OCCUPIED, Diary.Category.IMPRESSIONS);
        Diary.category2(BROKE, Diary.Category.IMPRESSIONS);
        Diary.category2(TRANSFER, Diary.Category.IMPRESSIONS);
        Diary.category2(WET, Diary.Category.IMPRESSIONS);
    }

    private record Place(BlockPos head, Direction look3) {
    }
}

