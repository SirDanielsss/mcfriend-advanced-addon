package net.donila.friend.debug;

import com.mojang.brigadier.arguments.LongArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import net.donila.friend.platform.Platform;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.home.HomeGuess;
import net.donila.friend.home.Placed;
import net.donila.friend.home.Structures;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.core.BlockPos;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.FenceGateBlock;
import net.minecraft.world.level.block.LadderBlock;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.entity.SignBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.levelgen.Heightmap.Types;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.StructureStart;

public final class HomePlots {
    public static final int STEP2 = 20;
    public static final int ROW = 10;
    public static final int MIDDLE = 10;
    public static final int CONCRETE = 2;
    private static final int ANCHOR = 15;
    static final int QUIET = 18;
    private static final int HEIGHT = 12;
    private static final Block[][] MATERIAL = new Block[][]{
        {Blocks.DIRT, Blocks.DIRT, Blocks.COARSE_DIRT, Blocks.NETHERRACK},
        {Blocks.COBBLESTONE, Blocks.COBBLESTONE, Blocks.STONE, Blocks.ANDESITE, Blocks.COBBLED_DEEPSLATE, Blocks.MOSSY_COBBLESTONE},
        {Blocks.OAK_PLANKS, Blocks.OAK_PLANKS, Blocks.SPRUCE_PLANKS, Blocks.BIRCH_PLANKS, Blocks.OAK_LOG, Blocks.SPRUCE_LOG},
        {
                Blocks.STONE_BRICKS,
                Blocks.BRICKS,
                Blocks.WHITE_WOOL,
                Blocks.WHITE_CONCRETE,
                Blocks.TERRACOTTA,
                Blocks.QUARTZ_BLOCK,
                Blocks.POLISHED_ANDESITE,
                Blocks.SANDSTONE,
                Blocks.DEEPSLATE_BRICKS,
                Blocks.MUD_BRICKS
        }
    };
    private static final Block[] ROOF = new Block[]{
        Blocks.OAK_PLANKS, Blocks.SPRUCE_PLANKS, Blocks.STONE_BRICKS, Blocks.COBBLESTONE, Blocks.OAK_SLAB, Blocks.SPRUCE_SLAB, Blocks.DIRT
    };
    private static final Block[] BED = new Block[]{
        Blocks.RED_BED, Blocks.BLUE_BED, Blocks.GREEN_BED, Blocks.YELLOW_BED, Blocks.WHITE_BED, Blocks.BROWN_BED
    };
    private static final Block[] CARPETS = new Block[]{
        Blocks.RED_CARPET, Blocks.BLUE_CARPET, Blocks.GREEN_CARPET, Blocks.YELLOW_CARPET, Blocks.WHITE_CARPET, Blocks.BROWN_CARPET
    };
    private static final Block[] POTS = new Block[]{Blocks.POTTED_POPPY, Blocks.POTTED_DANDELION, Blocks.POTTED_FERN, Blocks.POTTED_OAK_SAPLING};
    private static final String[] HOME = new String[]{"поле.txt", "участки.tsv", "итог.tsv"};
    private static final String[] CAVE = new String[]{"пещеры.txt", "пещеры-участки.tsv", "итог-пещеры.tsv"};

    private HomePlots() {
    }

    public static void register() {
        if (Platform.get().isDevelopment()) {
            Platform.get().events().registerCommands(
                    (dispatcher, registry, environment) -> dispatcher.register(
                        (LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)Commands.literal(
                                                    "calibration"
                                                )
                                                .requires(who2 -> who2.hasPermission(2)))
                                            .then(
                                                ((LiteralArgumentBuilder)Commands.literal("build")
                                                        .executes(c -> building3((CommandSourceStack)c.getSource(), 1L)))
                                                    .then(
                                                        Commands.argument("seed", LongArgumentType.longArg())
                                                            .executes(c -> building3((CommandSourceStack)c.getSource(), LongArgumentType.getLong(c, "seed")))
                                                    )
                                            ))
                                        .then(
                                            ((LiteralArgumentBuilder)Commands.literal("caves")
                                                    .executes(c -> cave((CommandSourceStack)c.getSource(), 1L)))
                                                .then(
                                                    Commands.argument("seed", LongArgumentType.longArg())
                                                        .executes(c -> cave((CommandSourceStack)c.getSource(), LongArgumentType.getLong(c, "seed")))
                                                )
                                        ))
                                    .then(Commands.literal("result").executes(c -> result((CommandSourceStack)c.getSource()))))
                                .then(Commands.literal("reset").executes(c -> reset((CommandSourceStack)c.getSource()))))
                            .then(
                                Commands.literal("structure")
                                    .then(
                                        Commands.argument("name", StringArgumentType.word())
                                            .suggests((c, b) -> SharedSuggestionProvider.suggest(Structures.name(), b))
                                            .executes(c -> building2((CommandSourceStack)c.getSource(), StringArgumentType.getString(c, "name")))
                                    )
                            )
                    )
                );
        }
    }

    private static int reset(CommandSourceStack who2) throws CommandSyntaxException {
        ServerPlayer player = who2.getPlayerOrException();
        List<BoryaEntity> BORYA = player.serverLevel().getEntitiesOfClass(BoryaEntity.class, player.getBoundingBox().inflate(64.0));

        for (BoryaEntity borya : BORYA) {
            borya.eventHome().reset2();
            borya.home().forgets();
        }

        int howMany = BORYA.size();
        who2.sendSuccess(
            () -> Component.literal(
                howMany == 0 ? "[калибровка] Бори рядом нет — сбрасывать некому" : "[калибровка] события дома и Борин дом сброшены — можно проверять заново"
            ),
            false
        );
        return howMany;
    }

    private static int building2(CommandSourceStack who2, String name) throws CommandSyntaxException {
        ServerPlayer player = who2.getPlayerOrException();
        BlockPos where = player.blockPosition().offset(8, 0, 8);
        StructureStart began = Structures.setDown2(player.serverLevel(), ResourceLocation.withDefaultNamespace(name), where);
        if (began == null) {
            who2.sendFailure(Component.literal("[калибровка] не встала: " + name));
            return 0;
        } else {
            BoundingBox frameBox = began.getBoundingBox();
            who2.sendSuccess(
                () -> Component.literal(
                    String.format(
                        Locale.ROOT,
                        "[калибровка] %s: от %d %d %d до %d %d %d",
                        name,
                        frameBox.minX(),
                        frameBox.minY(),
                        frameBox.minZ(),
                        frameBox.maxX(),
                        frameBox.maxY(),
                        frameBox.maxZ()
                    )
                ),
                false
            );
            return 1;
        }
    }

    private static int building3(CommandSourceStack who2, long GRAIN) throws CommandSyntaxException {
        ServerPlayer player = who2.getPlayerOrException();
        ServerLevel world3 = player.serverLevel();
        BlockPos began = former(world3, HOME[0]);
        if (began == null) {
            int x = player.getBlockX() + 3;
            int z = player.getBlockZ() + 3;
            began = new BlockPos(x, world3.getHeight(Types.MOTION_BLOCKING_NO_LEAVES, x, z), z);
        }

        int poor = written2(who2, world3, HOME, began, GRAIN, floor(world3, began, 10, 10, GRAIN));
        BlockPos n2 = began;
        who2.sendSuccess(
            () -> Component.literal(
                String.format(
                    Locale.ROOT,
                    "[калибровка] 100 участков от %d %d %d%s. На белый бетон у таблички — шерсть: зелёная — дом, красная — не дом, жёлтая — не знаю. F9 лучше выключить. Потом /calibration result",
                    n2.getX(),
                    n2.getY(),
                    n2.getZ(),
                    poor == 0 ? "" : ", не встало блоков: " + poor
                )
            ),
            false
        );
        return 1;
    }

    private static int cave(CommandSourceStack who2, long GRAIN) throws CommandSyntaxException {
        ServerPlayer player = who2.getPlayerOrException();
        ServerLevel world3 = player.serverLevel();
        BlockPos began = former(world3, CAVE[0]);
        BlockPos home2 = former(world3, HOME[0]);
        if (began == null && home2 != null) {
            began = home2.offset(0, 0, -130);
        }

        if (began == null) {
            int x = player.getBlockX() + 3;
            int z = player.getBlockZ() + 3;
            began = new BlockPos(x, world3.getHeight(Types.MOTION_BLOCKING_NO_LEAVES, x, z), z);
        }

        int poor = written2(who2, world3, CAVE, began, GRAIN, floor(world3, began, 6, 6, (corner2, number) -> CavePlots.building(world3, corner2, number, GRAIN)));
        BlockPos n2 = began;
        who2.sendSuccess(
            () -> Component.literal(
                String.format(
                    Locale.ROOT,
                    "[калибровка] %d пещерных участков от %d %d %d%s. Шерсть — так же. В этот раз можно заглядывать в сундуки. Потом /calibration result",
                    36,
                    n2.getX(),
                    n2.getY(),
                    n2.getZ(),
                    poor == 0 ? "" : ", не встало блоков: " + poor
                )
            ),
            false
        );
        return 1;
    }

    private static int written2(CommandSourceStack who2, ServerLevel world3, String[] file, BlockPos began, long GRAIN, List<HomePlots.Plot> plots) {
        int notGettingUp = 0;
        StringBuilder inventoryList = new StringBuilder("номер\tописание\n");

        for (HomePlots.Plot by : plots) {
            notGettingUp += by.notGettingUp();
            inventoryList.append(by.number()).append('\t').append(by.description()).append('\n');
        }

        try {
            Path folder = folder();
            Files.writeString(
                folder.resolve(file[0]),
                String.format(
                    Locale.ROOT,
                    "%s\n%d\n%d %d %d\n%d\n",
                    world3.getServer().getWorldData().getLevelName(),
                    world3.getSeed(),
                    began.getX(),
                    began.getY(),
                    began.getZ(),
                    GRAIN
                ),
                StandardCharsets.UTF_8
            );
            Files.writeString(folder.resolve(file[1]), inventoryList.toString(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            who2.sendFailure(Component.literal("[калибровка] не записать: " + e.getMessage()));
        }

        return notGettingUp;
    }

    private static int result(CommandSourceStack who2) {
        ServerLevel world3 = who2.getLevel();
        BlockPos home2 = former(world3, HOME[0]);
        BlockPos cave = former(world3, CAVE[0]);
        if (home2 == null && cave == null) {
            who2.sendFailure(Component.literal("[калибровка] полей в этом мире нет — сперва /calibration build"));
            return 0;
        }

        if (home2 != null) {
            result(who2, world3, HOME, home2, 10);
        }

        if (cave != null) {
            result(who2, world3, CAVE, cave, 6);
        }

        return 1;
    }

    private static void result(CommandSourceStack who2, ServerLevel world3, String[] file, BlockPos began, int row) {
        List<HomePlots.TextRow> lines2 = result(world3, began, row, row);
        Map<Integer, String> descriptions = new HashMap<>();
        int yes = 0;
        int no = 0;
        int unknownValue = 0;

        try {
            Path folder = folder();
            Path inventoryList = folder.resolve(file[1]);
            if (Files.exists(inventoryList)) {
                for (String s : Files.readAllLines(inventoryList, StandardCharsets.UTF_8)) {
                    String[] ch = s.split("\t", 2);
                    if (ch.length == 2 && ch[0].matches("\\d+")) {
                        descriptions.put(Integer.parseInt(ch[0]), ch[1]);
                    }
                }
            }

            StringBuilder s = new StringBuilder(hat()).append('\n');

            for (HomePlots.TextRow with : lines2) {
                s.append(lines(with, descriptions.get(with.number()))).append('\n');
                if (with.answer() != null) {
                    if (with.answer() == 1.0) {
                        yes++;
                    } else if (with.answer() == 0.0) {
                        no++;
                    } else {
                        unknownValue++;
                    }
                }
            }

            Files.writeString(folder.resolve(file[2]), s.toString(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            who2.sendFailure(Component.literal("[калибровка] не записать: " + e.getMessage()));
            return;
        }

        int greenCount = yes;
        int redCount = no;
        int yellowCount = unknownValue;
        who2.sendSuccess(
            () -> Component.literal(
                String.format(
                    Locale.ROOT,
                    "[калибровка] %s: дом — %d, не дом — %d, не знаю — %d, без ответа — %d. Записано в run/mcfriend/калибровка/%s",
                    file == CAVE ? "пещеры" : "дома",
                    greenCount,
                    redCount,
                    yellowCount,
                    lines2.size() - greenCount - redCount - yellowCount,
                    file[2]
                )
            ),
            false
        );
    }

    private static BlockPos former(ServerLevel world3, String name) {
        try {
            Path file = folder().resolve(name);
            if (!Files.exists(file)) {
                return null;
            } else {
                List<String> s = Files.readAllLines(file, StandardCharsets.UTF_8);
                if (s.size() >= 3
                    && s.get(0).equals(world3.getServer().getWorldData().getLevelName())
                    && s.get(1).trim().equals(Long.toString(world3.getSeed()))) {
                    String[] ch = s.get(2).trim().split(" ");
                    return new BlockPos(Integer.parseInt(ch[0]), Integer.parseInt(ch[1]), Integer.parseInt(ch[2]));
                } else {
                    return null;
                }
            }
        } catch (IOException | RuntimeException e) {
            return null;
        }
    }

    private static Path folder() throws IOException {
        Path folder = Platform.get().gameDir().resolve("mcfriend").resolve("calibration");
        Files.createDirectories(folder);
        return folder;
    }

    public static List<HomePlots.Plot> floor(ServerLevel world3, BlockPos began, int columnCount, int rowCount, long GRAIN) {
        return floor(world3, began, columnCount, rowCount, (corner2, number) -> building(world3, corner2, number, project(GRAIN, number)));
    }

    public static List<HomePlots.Plot> floor(ServerLevel world3, BlockPos began, int columnCount, int rowCount, HomePlots.Builder building2) {
        int width = columnCount * 20;
        int DEEPER = rowCount * 20;
        clearAway(world3, began, width + 1, DEEPER + 1);
        List<BlockPos> fence = new ArrayList<>();

        for (int x = 0; x <= width; x++) {
            for (int z = 0; z <= DEEPER; z++) {
                if (x % 20 == 0 || z % 20 == 0) {
                    BlockPos p = began.offset(x, 0, z);
                    world3.setBlock(p, Blocks.OAK_FENCE.defaultBlockState(), 18);
                    fence.add(p);
                }
            }
        }

        closeUp(world3, fence);
        List<HomePlots.Plot> plots = new ArrayList<>();

        for (int j = 0; j < rowCount; j++) {
            for (int i = 0; i < columnCount; i++) {
                int number = j * columnCount + i + 1;
                BlockPos corner2 = began.offset(i * 20, 0, j * 20);
                putUnder(world3, corner2, number);
                plots.add(building2.building(corner2, number));
            }
        }

        return plots;
    }

    public static List<HomePlots.TextRow> result(ServerLevel world3, BlockPos began, int columnCount, int rowCount) {
        Placed mark = Placed.of(world3);
        List<HomePlots.TextRow> lines2 = new ArrayList<>();

        for (int j = 0; j < rowCount; j++) {
            for (int i = 0; i < columnCount; i++) {
                int number = j * columnCount + i + 1;
                BlockPos corner2 = began.offset(i * 20, 0, j * 20);

                for (int cx = corner2.getX() >> 4; cx <= corner2.getX() + 20 >> 4; cx++) {
                    for (int cz = corner2.getZ() >> 4; cz <= corner2.getZ() + 20 >> 4; cz++) {
                        world3.getChunk(cx, cz);
                    }
                }

                BlockPos WOOL = corner2.offset(2, 1, 2);
                BlockState s = world3.getBlockState(WOOL);
                Double answer = !s.is(Blocks.GREEN_WOOL) && !s.is(Blocks.LIME_WOOL)
                    ? (s.is(Blocks.RED_WOOL) ? 0.0 : (s.is(Blocks.YELLOW_WOOL) ? 0.5 : null))
                    : 1.0;
                boolean marked = mark.exists(WOOL);
                if (marked) {
                    mark.tookOff(WOOL);
                }

                BlockPos center = corner2.offset(10, 0, 10);
                List<HomeGuess.Score> all = HomeGuess.rate(world3, center, 9);
                if (marked) {
                    mark.noteDown(WOOL);
                }

                HomeGuess.Score own2 = all.isEmpty() ? null : all.get(0);

                for (HomeGuess.Score o : all) {
                    if (HomeGuess.inside(o.zones(), center.getX() + 0.5, center.getZ() + 0.5)) {
                        own2 = o;
                        break;
                    }
                }

                lines2.add(new HomePlots.TextRow(number, answer, all.size(), own2));
            }
        }

        return lines2;
    }

    public static String hat() {
        StringBuilder s = new StringBuilder("номер\tответ\tзон\tвероятность");

        for (HomeGuess.Clue by : HomeGuess.Clue.values()) {
            if (by != HomeGuess.Clue.WALL) {
                s.append('\t').append(by.name());
            }
        }

        for (HomeGuess.Material m : HomeGuess.Material.values()) {
            s.append('\t').append(m.name());
        }

        return s.append("\tПРИРОДНЫЕ\tплощадь\tописание").toString();
    }

    public static String lines(HomePlots.TextRow with, String description) {
        HomeGuess.Score o = with.rate();
        StringBuilder s = new StringBuilder();
        s.append(with.number())
            .append('\t')
            .append(with.answer() == null ? "-" : (with.answer() == 1.0 ? "1" : (with.answer() == 0.0 ? "0" : "0.5")))
            .append('\t')
            .append(with.zones());
        s.append('\t').append(o == null ? "-" : String.format(Locale.ROOT, "%.3f", o.chance()));

        for (HomeGuess.Clue by : HomeGuess.Clue.values()) {
            if (by != HomeGuess.Clue.WALL) {
                s.append('\t').append(o != null && o.exists(by) ? 1 : 0);
            }
        }

        for (HomeGuess.Material m : HomeGuess.Material.values()) {
            s.append('\t').append(o == null ? "0" : String.format(Locale.ROOT, "%.3f", o.features().share2(m)));
        }

        s.append('\t').append(o == null ? "0" : String.format(Locale.ROOT, "%.3f", o.features().nature()));
        s.append('\t').append(o == null ? 0 : o.features().area());
        return s.append('\t').append(description == null ? "" : description).toString();
    }

    public static void clearAway(ServerLevel world3, BlockPos began, int width, int DEEPER) {
        BlockState air = Blocks.AIR.defaultBlockState();
        BlockState grass = Blocks.GRASS_BLOCK.defaultBlockState();
        MutableBlockPos p = new MutableBlockPos();

        for (int x = 0; x < width; x++) {
            for (int z = 0; z < DEEPER; z++) {
                p.set(began.getX() + x, began.getY() - 1, began.getZ() + z);
                if (!world3.getBlockState(p).is(Blocks.GRASS_BLOCK)) {
                    world3.setBlock(p, grass, 18);
                }

                for (int y = 0; y <= 12; y++) {
                    p.setY(began.getY() + y);
                    if (!world3.getBlockState(p).isAir()) {
                        world3.setBlock(p, air, 18);
                    }
                }
            }
        }
    }

    private static void putUnder(ServerLevel world3, BlockPos corner2, int number) {
        world3.setBlock(corner2.offset(2, 0, 2), Blocks.WHITE_CONCRETE.defaultBlockState(), 18);
        BlockPos sign = corner2.offset(2, 0, 3);
        world3.setBlock(sign, Blocks.OAK_SIGN.defaultBlockState(), 18);
        if (world3.getBlockEntity(sign) instanceof SignBlockEntity table) {
            table.setText(
                table.getFrontText()
                    .setMessage(0, Component.literal("участок " + number))
                    .setMessage(1, Component.literal("зелёная — дом"))
                    .setMessage(2, Component.literal("красная — нет"))
                    .setMessage(3, Component.literal("жёлтая — не знаю")),
                true
            );
        }
    }

    static void closeUp(ServerLevel world3, List<BlockPos> where) {
        for (BlockPos p : where) {
            BlockState was = world3.getBlockState(p);
            BlockState became = Block.updateFromNeighbourShapes(was, world3, p);
            if (became != was) {
                world3.setBlock(p, became, 18);
            }
        }
    }

    public static HomePlots.Project project(long GRAIN, int number) {
        if (number <= 15) {
            return anchor(number);
        }

        Random r = new Random(GRAIN * 1000003L + number);
        HomePlots.Project p = new HomePlots.Project();
        p.color2 = r.nextInt(CARPETS.length);
        p.lantern = r.nextBoolean();
        p.wall = material(r, r.nextInt(MATERIAL.length));
        double toward = r.nextDouble();
        p.kind = toward < 0.68
            ? HomePlots.Kind.HOME
            : (
                toward < 0.74
                    ? HomePlots.Kind.CANOPY
                    : (
                        toward < 0.78
                            ? HomePlots.Kind.WALL
                            : (
                                toward < 0.81
                                    ? HomePlots.Kind.CORNER
                                    : (
                                        toward < 0.84
                                            ? HomePlots.Kind.PEN
                                            : (
                                                toward < 0.86
                                                    ? HomePlots.Kind.PILLAR
                                                    : (
                                                        toward < 0.91
                                                            ? HomePlots.Kind.PLATFORM
                                                            : (toward < 0.94 ? HomePlots.Kind.TOWER : (toward < 0.97 ? HomePlots.Kind.CHEST : HomePlots.Kind.BED))
                                                    )
                                            )
                                    )
                            )
                    )
            );
        switch (p.kind) {
            case HOME: {
                double r2 = r.nextDouble();
                int[] size = r2 < 0.07
                    ? new int[]{1, 2}
                    : (
                        r2 < 0.32
                            ? new int[]{3, 3}
                            : (
                                r2 < 0.4
                                    ? new int[]{3, 5}
                                    : (r2 < 0.47 ? new int[]{5, 3} : (r2 < 0.8 ? new int[]{5, 5} : (r2 < 0.92 ? new int[]{7, 5} : new int[]{7, 7})))
                            )
                    );
                p.sh = size[0];
                p.b = size[1];
                double h = r.nextDouble();
                p.in = h < 0.3 ? 2 : (h < 0.85 ? 3 : 4);
                if (r.nextDouble() < 0.25) {
                    if (r.nextBoolean()) {
                        p.corner = r.nextBoolean() ? Blocks.OAK_LOG : Blocks.SPRUCE_LOG;
                    } else {
                        p.lower = r.nextBoolean() ? Blocks.COBBLESTONE : Blocks.STONE_BRICKS;
                    }
                }

                double kr = r.nextDouble();
                p.roof = kr < 0.2 ? null : (kr < 0.65 ? p.wall : (kr < 0.9 ? ROOF[r.nextInt(ROOF.length)] : Blocks.GLASS));
                double inputValue = r.nextDouble();
                p.entrance = inputValue < 0.1 ? HomePlots.Entrance.NO : (inputValue < 0.4 ? HomePlots.Entrance.OPENING : (inputValue < 0.9 ? HomePlots.Entrance.DOOR : HomePlots.Entrance.IRON));
                double ok = r.nextDouble();
                p.window = ok < 0.5 ? HomePlots.Windows.NO : (ok < 0.75 ? HomePlots.Windows.GLASS : HomePlots.Windows.PANEL);
                double platformValue = r.nextDouble();
                p.floor2 = platformValue < 0.6 ? null : (platformValue < 0.8 ? Blocks.OAK_PLANKS : (platformValue < 0.9 ? Blocks.COBBLESTONE : Blocks.STONE_BRICKS));
                p.bed = r.nextDouble() < 0.5;
                double captureValue = r.nextDouble();
                p.chest = captureValue < 0.45 ? -1 : (captureValue < 0.65 ? 0 : 1);
                p.craftingTable = r.nextDouble() < 0.35;
                p.furnace2 = r.nextDouble() < 0.3;
                p.lightN = r.nextDouble() < 0.55;
                p.carpets = r.nextDouble() < 0.25;
                p.pots = r.nextDouble() < 0.2;
                p.shelf = r.nextDouble() < 0.15;
                p.sign = r.nextDouble() < 0.1;
                p.candles = r.nextDouble() < 0.1;
                break;
            }
            case CANOPY:
                p.sh = r.nextBoolean() ? 3 : 5;
                p.b = 3;
                p.in = 2 + r.nextInt(2);
                p.roof = p.wall;
                p.bed = r.nextDouble() < 0.5;
                p.chest = r.nextDouble() < 0.5 ? r.nextInt(2) : -1;
                p.lightN = r.nextDouble() < 0.4;
                break;
            case WALL:
                p.sh = 5 + r.nextInt(5);
                p.in = 2 + r.nextInt(3);
                break;
            case CORNER:
                p.in = 2 + r.nextInt(2);
                p.bed = r.nextDouble() < 0.4;
                p.chest = r.nextDouble() < 0.4 ? 1 : -1;
                p.lightN = r.nextDouble() < 0.3;
                break;
            case PEN:
                p.wall = Blocks.OAK_FENCE;
                break;
            case PILLAR:
                p.wall = material(r, r.nextInt(2));
                p.in = 4 + r.nextInt(5);
                break;
            case PLATFORM: {
                p.sh = 5;
                p.b = 5;
                double platformValue = r.nextDouble();
                p.floor2 = platformValue < 0.3 ? null : (platformValue < 0.65 ? Blocks.OAK_PLANKS : (platformValue < 0.85 ? Blocks.COBBLESTONE : Blocks.STONE_BRICKS));
                p.bed = r.nextDouble() < 0.7;
                p.chest = r.nextDouble() < 0.6 ? r.nextInt(2) : -1;
                p.craftingTable = r.nextDouble() < 0.5;
                p.furnace2 = r.nextDouble() < 0.3;
                p.lightN = r.nextDouble() < 0.5;
                break;
            }
            case TOWER:
                p.sh = 3;
                p.b = 3;
                p.in = 6 + r.nextInt(3);
                p.roof = p.wall;
                p.window = r.nextDouble() < 0.6 ? HomePlots.Windows.GLASS : HomePlots.Windows.NO;
                p.bed = r.nextDouble() < 0.4;
                p.chest = r.nextDouble() < 0.4 ? 1 : -1;
                p.lightN = r.nextDouble() < 0.5;
                break;
            case CHEST:
                p.chest = r.nextDouble() < 0.7 ? 1 : 0;
                break;
            case BED:
                p.bed = true;
                p.lightN = r.nextBoolean();
        }

        return p;
    }

    private static Block material(Random r, int group) {
        Block[] row = MATERIAL[group];
        return row[r.nextInt(row.length)];
    }

    private static HomePlots.Project anchor(int number) {
        HomePlots.Project p = new HomePlots.Project();
        switch (number) {
            case 1:
                p.kind = HomePlots.Kind.WALL;
                p.sh = 7;
                break;
            case 2:
                box(p, 5, 5, 3, Blocks.OAK_PLANKS, null, HomePlots.Entrance.OPENING, HomePlots.Windows.NO);
                p.chest = 0;
                break;
            case 3:
                box(p, 5, 5, 3, Blocks.OAK_PLANKS, Blocks.OAK_PLANKS, HomePlots.Entrance.DOOR, HomePlots.Windows.GLASS);
                p.bed = true;
                p.chest = 1;
                p.craftingTable = true;
                p.furnace2 = true;
                p.lightN = true;
                p.carpets = true;
                p.pots = true;
                break;
            case 4:
                box(p, 3, 3, 2, Blocks.DIRT, null, HomePlots.Entrance.NO, HomePlots.Windows.NO);
                p.bed = true;
                p.chest = 1;
                break;
            case 5:
                box(p, 3, 3, 3, Blocks.DIRT, Blocks.DIRT, HomePlots.Entrance.DOOR, HomePlots.Windows.NO);
                p.bed = true;
                p.chest = 1;
                p.craftingTable = true;
                p.lightN = true;
                break;
            case 6:
                box(p, 3, 3, 3, Blocks.COBBLESTONE, Blocks.COBBLESTONE, HomePlots.Entrance.DOOR, HomePlots.Windows.NO);
                p.bed = true;
                break;
            case 7:
                box(p, 5, 5, 3, Blocks.COBBLESTONE, Blocks.COBBLESTONE, HomePlots.Entrance.DOOR, HomePlots.Windows.PANEL);
                p.bed = true;
                p.chest = 1;
                p.craftingTable = true;
                p.furnace2 = true;
                p.lightN = true;
                p.carpets = true;
                break;
            case 8:
                box(p, 5, 5, 3, Blocks.STONE_BRICKS, Blocks.STONE_BRICKS, HomePlots.Entrance.DOOR, HomePlots.Windows.GLASS);
                break;
            case 9:
                box(p, 3, 3, 3, Blocks.GLASS, Blocks.GLASS, HomePlots.Entrance.DOOR, HomePlots.Windows.NO);
                p.bed = true;
                break;
            case 10:
                box(p, 3, 3, 3, Blocks.OAK_PLANKS, Blocks.OAK_PLANKS, HomePlots.Entrance.DOOR, HomePlots.Windows.NO);
                p.bed = true;
                break;
            case 11:
                box(p, 1, 2, 2, Blocks.DIRT, Blocks.DIRT, HomePlots.Entrance.NO, HomePlots.Windows.NO);
                p.bed = true;
                break;
            case 12:
                box(p, 3, 3, 3, Blocks.NETHERRACK, Blocks.NETHERRACK, HomePlots.Entrance.OPENING, HomePlots.Windows.NO);
                p.bed = true;
                p.chest = 1;
                break;
            case 13:
                box(p, 5, 5, 3, Blocks.OAK_LOG, Blocks.OAK_PLANKS, HomePlots.Entrance.DOOR, HomePlots.Windows.GLASS);
                p.bed = true;
                p.chest = 1;
                break;
            case 14:
                box(p, 5, 5, 3, Blocks.OAK_PLANKS, Blocks.OAK_PLANKS, HomePlots.Entrance.DOOR, HomePlots.Windows.GLASS);
                p.chest = 1;
                p.craftingTable = true;
                p.furnace2 = true;
                p.lightN = true;
                p.carpets = true;
                p.shelf = true;
                break;
            default:
                p.kind = HomePlots.Kind.PLATFORM;
                p.sh = 5;
                p.b = 5;
                p.bed = true;
                p.chest = 1;
                p.craftingTable = true;
                p.lightN = true;
        }

        return p;
    }

    private static void box(HomePlots.Project p, int sh, int b, int in, Block wall, Block roof, HomePlots.Entrance entrance, HomePlots.Windows window) {
        p.kind = HomePlots.Kind.HOME;
        p.sh = sh;
        p.b = b;
        p.in = in;
        p.wall = wall;
        p.roof = roof;
        p.entrance = entrance;
        p.window = window;
    }

    public static HomePlots.Plot building(ServerLevel world3, BlockPos corner2, int number, HomePlots.Project p) {
        HomePlots.Construction with = new HomePlots.Construction(world3, corner2);

        String what = switch (p.kind) {
            case HOME -> wall2(with, p, false, false);
            case CANOPY -> wall2(with, p, true, false);
            case WALL -> wall(with, p);
            case CORNER -> corner2(with, p);
            case PEN -> pen2(with);
            case PILLAR -> pillar2(with, p);
            case PLATFORM -> platform(with, p);
            case TOWER -> wall2(with, p, false, true);
            case CHEST -> chest2(with, p);
            case BED -> bed(with, p);
        };
        closeUp(world3, with.own);

        for (BlockPos occupied : with.own) {
            if (world3.getBlockState(occupied).isAir()) {
                with.notGettingUp++;
            }
        }

        String situation = String.join(", ", with.situation);
        return new HomePlots.Plot(number, with.own.size(), with.notGettingUp, what + (situation.isEmpty() ? "" : "; " + situation));
    }

    private static String wall2(HomePlots.Construction with, HomePlots.Project p, boolean withoutSouth, boolean stairs) {
        int ix0 = 10 - p.sh / 2;
        int iz0 = 10 - p.b / 2;
        int ix1 = ix0 + p.sh - 1;
        int iz1 = iz0 + p.b - 1;
        int doorX = ix0 + p.sh / 2;
        boolean entrance = !withoutSouth && p.entrance != HomePlots.Entrance.NO;
        if (p.floor2 != null) {
            for (int x = ix0; x <= ix1; x++) {
                for (int z = iz0; z <= iz1; z++) {
                    with.block(x, -1, z, p.floor2.defaultBlockState());
                }
            }
        }

        for (int y = 0; y < p.in; y++) {
            for (int x = ix0 - 1; x <= ix1 + 1; x++) {
                for (int z = iz0 - 1; z <= iz1 + 1; z++) {
                    boolean west = x == ix0 - 1;
                    boolean east = x == ix1 + 1;
                    boolean north = z == iz0 - 1;
                    boolean south = z == iz1 + 1;
                    if (west || east || north || south) {
                        boolean corner2 = (west || east) && (north || south);
                        if (!south || corner2 || !withoutSouth && (!entrance || x != doorX || y > 1)) {
                            boolean window = p.window != HomePlots.Windows.NO
                                && !corner2
                                && (y == 1 || y == 4 && p.in >= 6)
                                && (north && x == doorX && p.sh >= 3 || (west || east) && z == iz0 + p.b / 2 && p.b >= 3);
                            Block b = window
                                ? (p.window == HomePlots.Windows.GLASS ? Blocks.GLASS : Blocks.GLASS_PANE)
                                : (corner2 && p.corner != null ? p.corner : (y == 0 && p.lower != null ? p.lower : p.wall));
                            with.block(x, y, z, b.defaultBlockState());
                        }
                    }
                }
            }
        }

        if (entrance && p.entrance != HomePlots.Entrance.OPENING) {
            door(with, doorX, iz1 + 1, p.entrance == HomePlots.Entrance.IRON ? Blocks.IRON_DOOR : Blocks.OAK_DOOR);
        }

        if (p.roof != null) {
            for (int x = ix0 - 1; x <= ix1 + 1; x++) {
                for (int z = iz0 - 1; z <= iz1 + 1; z++) {
                    with.block(x, p.in, z, p.roof.defaultBlockState());
                }
            }
        }

        if (stairs) {
            for (int y = 0; y < p.in; y++) {
                with.block(ix0, y, iz0, (BlockState)Blocks.LADDER.defaultBlockState().setValue(LadderBlock.FACING, Direction.SOUTH));
            }

            with.occupied2(ix0, iz0);
        }

        if (entrance) {
            with.passageWay(doorX, iz1);
        }

        furnish(with, p, ix0, iz0, ix1, iz1);
        String kind = withoutSouth ? "навес, юг открыт" : (stairs ? "башня" : "дом");
        StringBuilder s = new StringBuilder(String.format(Locale.ROOT, "%s %d×%d×%d; стены %s", kind, p.sh, p.b, p.in, name(p.wall)));
        if (p.corner != null) {
            s.append(" + углы ").append(name(p.corner));
        }

        if (p.lower != null) {
            s.append(" + низ ").append(name(p.lower));
        }

        s.append("; крыша ").append(p.roof == null ? "нет" : name(p.roof));
        if (!withoutSouth) {
            s.append("; вход ").append(switch (p.entrance) {
                case NO -> "нет";
                case OPENING -> "проём";
                case DOOR -> "дверь";
                case IRON -> "железная дверь";
            });
        }
        s.append("; окна ").append(switch (p.window) {
            case NO -> "нет";
            case GLASS -> "стекло";
            case PANEL -> "панели";
        });
        if (p.floor2 != null) {
            s.append("; пол ").append(name(p.floor2));
        }

        if (stairs) {
            s.append("; лестница");
        }

        return s.toString();
    }

    private static String wall(HomePlots.Construction with, HomePlots.Project p) {
        int x0 = 10 - p.sh / 2;

        for (int y = 0; y < p.in; y++) {
            for (int x = x0; x < x0 + p.sh; x++) {
                with.block(x, y, 10, p.wall.defaultBlockState());
            }
        }

        return String.format(Locale.ROOT, "стена %d в длину, %d в высоту; %s", p.sh, p.in, name(p.wall));
    }

    private static String corner2(HomePlots.Construction with, HomePlots.Project p) {
        for (int y = 0; y < p.in; y++) {
            for (int i = 7; i <= 13; i++) {
                with.block(i, y, 7, p.wall.defaultBlockState());
                if (i > 7) {
                    with.block(7, y, i, p.wall.defaultBlockState());
                }
            }
        }

        furnish(with, p, 8, 8, 10, 10);
        return String.format(Locale.ROOT, "угол из двух стен по 7, высота %d; %s", p.in, name(p.wall));
    }

    private static String pen2(HomePlots.Construction with) {
        for (int x = 7; x <= 13; x++) {
            for (int z = 7; z <= 13; z++) {
                boolean edge = x == 7 || x == 13 || z == 7 || z == 13;
                if (edge) {
                    if (x == 10 && z == 13) {
                        with.block(x, 0, z, (BlockState)Blocks.OAK_FENCE_GATE.defaultBlockState().setValue(FenceGateBlock.FACING, Direction.SOUTH));
                    } else {
                        with.block(x, 0, z, Blocks.OAK_FENCE.defaultBlockState());
                    }
                }
            }
        }

        return "загон 7×7 из забора с калиткой";
    }

    private static String pillar2(HomePlots.Construction with, HomePlots.Project p) {
        for (int y = 0; y < p.in; y++) {
            with.block(10, y, 10, p.wall.defaultBlockState());
        }

        return String.format(Locale.ROOT, "столб высотой %d; %s", p.in, name(p.wall));
    }

    private static String platform(HomePlots.Construction with, HomePlots.Project p) {
        if (p.floor2 != null) {
            for (int x = 8; x <= 12; x++) {
                for (int z = 8; z <= 12; z++) {
                    with.block(x, -1, z, p.floor2.defaultBlockState());
                }
            }
        }

        int edge = p.floor2 == null ? 1 : 2;
        furnish(with, p, 10 - edge, 10 - edge, 10 + edge, 10 + edge);
        return "под открытым небом, пол " + (p.floor2 == null ? "трава" : name(p.floor2));
    }

    private static String chest2(HomePlots.Construction with, HomePlots.Project p) {
        for (int x = 7; x <= 11; x += 2) {
            chest(with, x, 10, p.chest > 0);
        }

        with.situation.clear();
        return p.chest > 0 ? "три сундука с вещами в поле" : "три пустых сундука в поле";
    }

    private static String bed(HomePlots.Construction with, HomePlots.Project p) {
        bed(with, 10, 10, BED[p.color2]);
        if (p.lightN) {
            with.block(12, 0, 10, Blocks.TORCH.defaultBlockState());
        }

        return p.lightN ? "кровать в поле, рядом факел" : "кровать в поле";
    }

    static void furnish(HomePlots.Construction with, HomePlots.Project p, int ix0, int iz0, int ix1, int iz1) {
        if (p.bed && iz1 > iz0) {
            for (int x : new int[]{ix0, ix1}) {
                if (with.free(x, iz0) && with.free(x, iz0 + 1)) {
                    bed(with, x, iz0, BED[p.color2]);
                    with.situation.add("кровать");
                    break;
                }
            }
        }

        if (p.chest >= 0) {
            int[] toward = with.place3(ix0, iz0, ix1, iz1, ix1, iz0);
            if (toward != null) {
                chest(with, toward[0], toward[1], p.chest > 0);
            }
        }

        furniture(with, p.craftingTable, Blocks.CRAFTING_TABLE, "верстак", ix0, iz0, ix1, iz1, ix1, iz0 + 1);
        furniture(with, p.furnace2, Blocks.FURNACE, "печь", ix0, iz0, ix1, iz1, ix1 - 1, iz0);
        if (p.shelf) {
            furniture(with, true, Blocks.BOOKSHELF, "книжные полки", ix0, iz0, ix1, iz1, ix0 + 1, iz0);
            furniture(with, true, Blocks.BOOKSHELF, null, ix0, iz0, ix1, iz1, ix0 + 2, iz0);
        }

        furniture(with, p.lightN, p.lantern ? Blocks.LANTERN : Blocks.TORCH, p.lantern ? "фонарь" : "факел", ix0, iz0, ix1, iz1, ix0, iz1);
        furniture(with, p.pots, POTS[p.color2 % POTS.length], "горшок с цветком", ix0, iz0, ix1, iz1, ix1, iz1);
        furniture(with, p.sign, Blocks.WHITE_BANNER, "знамя", ix0, iz0, ix1, iz1, ix0 + 1, iz1);
        furniture(with, p.candles, Blocks.CANDLE, "свеча", ix0, iz0, ix1, iz1, ix1 - 1, iz1);
        if (p.carpets) {
            int carpetCount = 0;

            for (int x = ix0; x <= ix1; x++) {
                for (int z = iz0; z <= iz1; z++) {
                    if (!with.stands(x, z)) {
                        with.block(x, 0, z, CARPETS[p.color2].defaultBlockState());
                        with.occupied2(x, z);
                        carpetCount++;
                    }
                }
            }

            if (carpetCount > 0) {
                with.situation.add("ковры");
            }
        }
    }

    private static void furniture(HomePlots.Construction with, boolean must, Block b, String word2, int ix0, int iz0, int ix1, int iz1, int x, int z) {
        if (must) {
            int[] toward = with.place3(ix0, iz0, ix1, iz1, x, z);
            if (toward != null) {
                with.block(toward[0], 0, toward[1], b.defaultBlockState());
                if (word2 != null) {
                    with.situation.add(word2);
                }
            }
        }
    }

    static void chest(HomePlots.Construction with, int x, int z, boolean thing) {
        with.block(x, 0, z, Blocks.CHEST.defaultBlockState());
        with.occupied2(x, z);
        if (thing && with.world3.getBlockEntity(with.corner2.offset(x, 0, z)) instanceof ChestBlockEntity boxN) {
            boxN.setItem(0, new ItemStack(Items.BREAD, 6));
            boxN.setItem(1, new ItemStack(Items.COBBLESTONE, 32));
        }

        with.situation.add(thing ? "сундук с вещами" : "пустой сундук");
    }

    static void bed(HomePlots.Construction with, int x, int z, Block bed) {
        BlockState head = (BlockState)((BlockState)bed.defaultBlockState().setValue(BedBlock.FACING, Direction.NORTH)).setValue(BedBlock.PART, BedPart.HEAD);
        with.block(x, 0, z, head);
        with.block(x, 0, z + 1, (BlockState)head.setValue(BedBlock.PART, BedPart.FOOT));
        with.occupied2(x, z);
        with.occupied2(x, z + 1);
    }

    static void door(HomePlots.Construction with, int x, int z, Block door) {
        BlockState lower = (BlockState)((BlockState)door.defaultBlockState().setValue(DoorBlock.FACING, Direction.NORTH)).setValue(DoorBlock.HALF, DoubleBlockHalf.LOWER);
        with.block(x, 0, z, lower);
        with.block(x, 1, z, (BlockState)lower.setValue(DoorBlock.HALF, DoubleBlockHalf.UPPER));
    }

    static String name(Block b) {
        return b.getName().getString();
    }

    public enum Kind {
        HOME,
        CANOPY,
        WALL,
        CORNER,
        PEN,
        PILLAR,
        PLATFORM,
        TOWER,
        CHEST,
        BED;
    }

    public enum Entrance {
        NO,
        OPENING,
        DOOR,
        IRON;
    }

    public enum Windows {
        NO,
        GLASS,
        PANEL;
    }

    public static final class Project {
        public HomePlots.Kind kind = HomePlots.Kind.HOME;
        public int sh = 3;
        public int b = 3;
        public int in = 3;
        public Block wall = Blocks.OAK_PLANKS;
        public Block corner;
        public Block lower;
        public Block roof;
        public Block floor2;
        public HomePlots.Entrance entrance = HomePlots.Entrance.DOOR;
        public HomePlots.Windows window = HomePlots.Windows.NO;
        public boolean bed;
        public int chest = -1;
        public boolean craftingTable;
        public boolean furnace2;
        public boolean lightN;
        public boolean lantern;
        public boolean carpets;
        public boolean pots;
        public boolean shelf;
        public boolean sign;
        public boolean candles;
        public int color2;
    }

    public interface Builder {
        HomePlots.Plot building(BlockPos var1, int var2);
    }

    static final class Construction {
        final ServerLevel world3;
        final BlockPos corner2;
        final Placed mark;
        final List<BlockPos> own = new ArrayList<>();
        final List<String> situation = new ArrayList<>();
        private final Set<Integer> occupied = new HashSet<>();
        private final Set<Integer> passageWay = new HashSet<>();
        int notGettingUp;

        Construction(ServerLevel world3, BlockPos corner2) {
            this.world3 = world3;
            this.corner2 = corner2;
            this.mark = Placed.of(world3);
        }

        void block(int x, int y, int z, BlockState state) {
            BlockPos p = this.corner2.offset(x, y, z);
            this.world3.setBlock(p, state, 18);
            if (this.world3.getBlockState(p).is(state.getBlock())) {
                this.mark.noteDown(p);
                this.own.add(p);
            } else {
                this.notGettingUp++;
            }
        }

        void occupied2(int x, int z) {
            this.occupied.add(x * 64 + z);
        }

        void passageWay(int x, int z) {
            this.passageWay.add(x * 64 + z);
        }

        boolean stands(int x, int z) {
            return this.occupied.contains(x * 64 + z);
        }

        boolean free(int x, int z) {
            return !this.stands(x, z) && !this.passageWay.contains(x * 64 + z);
        }

        int[] place3(int ix0, int iz0, int ix1, int iz1, int x, int z) {
            if (x >= ix0 && x <= ix1 && z >= iz0 && z <= iz1 && this.free(x, z)) {
                this.occupied2(x, z);
                return new int[]{x, z};
            }

            for (int zz = iz0; zz <= iz1; zz++) {
                for (int xx = ix0; xx <= ix1; xx++) {
                    if (this.free(xx, zz)) {
                        this.occupied2(xx, zz);
                        return new int[]{xx, zz};
                    }
                }
            }

            return null;
        }
    }

    public record TextRow(int number, Double answer, int zones, HomeGuess.Score rate) {
    }

    public record Plot(int number, int block, int notGettingUp, String description) {
    }
}
