/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.item;
import net.donila.friend.platform.Platform;
import net.minecraft.text.LiteralText;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.donila.friend.McFriend;
import net.donila.friend.debug.RouteReport;
import net.donila.friend.debug.Slice;
import net.donila.friend.entity.WalkerEntity;
import net.donila.friend.item.Call;
import net.donila.friend.item.Chisel;
import net.donila.friend.item.Exit;
import net.donila.friend.item.Frame;
import net.donila.friend.item.Gauge;
import net.donila.friend.item.Marker;
import net.donila.friend.item.Recorder;
import net.donila.friend.item.Stamp;
import net.donila.friend.move.Breaking;
import net.donila.friend.move.Move;
import net.donila.friend.move.Moves;
import net.donila.friend.move.Route;
import net.donila.friend.move.Router;
import net.donila.friend.move.Terrain;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemConvertible;
import net.minecraft.item.ItemGroup;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemUsageContext;
import net.donila.friend.net.CustomPayload;
import net.minecraft.util.registry.Registry;
import net.minecraft.util.registry.Registry;
import net.minecraft.util.registry.RegistryKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.Identifier;
import net.minecraft.util.TypedActionResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.Vec3i;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;

public class ModItems {
    public static final Item WAND = (Item)Platform.get().registry().register((Registry)Registry.ITEM, (Identifier)McFriend.id("wand"), (new Wand(new Item.Settings().maxCount(1))));
    private static final ItemGroup TOOLS = ItemGroup.TOOLS;
    public static final Item MARKER = (Item)Platform.get().registry().register((Registry)Registry.ITEM, (Identifier)McFriend.id("marker"), (new Marker(new Item.Settings().maxCount(1))));
    public static final Item GAUGE = (Item)Platform.get().registry().register((Registry)Registry.ITEM, (Identifier)McFriend.id("gauge"), (new Gauge(new Item.Settings().maxCount(1))));
    public static final Item CHISEL = (Item)Platform.get().registry().register((Registry)Registry.ITEM, (Identifier)McFriend.id("chisel"), (new Chisel(new Item.Settings().maxCount(1))));
    public static final Item FRAME = (Item)Platform.get().registry().register((Registry)Registry.ITEM, (Identifier)McFriend.id("frame"), (new Frame(new Item.Settings().maxCount(1))));
    public static final Item STAMP = (Item)Platform.get().registry().register((Registry)Registry.ITEM, (Identifier)McFriend.id("stamp"), (new Stamp(new Item.Settings().maxCount(1))));
    public static final Item CALL = (Item)Platform.get().registry().register((Registry)Registry.ITEM, (Identifier)McFriend.id("call"), (new Call(new Item.Settings().maxCount(1))));
    public static final Item EXIT = (Item)Platform.get().registry().register((Registry)Registry.ITEM, (Identifier)McFriend.id("exit"), (new Exit(new Item.Settings().maxCount(1))));
    public static final Item RECORDER = (Item)Platform.get().registry().register((Registry)Registry.ITEM, (Identifier)McFriend.id("recorder"), (new Recorder(new Item.Settings().maxCount(1))));

    public static void register() {
        Platform.get().registry().creativeTab(TOOLS, sink -> {
            sink.accept(WAND);
            sink.accept(MARKER);
            sink.accept(GAUGE);
            sink.accept(CHISEL);
            sink.accept(CALL);
            sink.accept(EXIT);
            sink.accept(RECORDER);
            sink.accept(STAMP);
            sink.accept(FRAME);
        });
    }

    public static class Wand
    extends Item {
        private static final double SEARCH = 256.0;
        private static final int LOG_MOVES = 80;
        private static final Map<UUID, BlockPos> STARTS = new HashMap<UUID, BlockPos>();
        private static final Map<UUID, Plan> PLANS = new HashMap<UUID, Plan>();
        private static float millis;
        private static int cells;

        public static BlockPos[] lastPair(PlayerEntity player) {
            BlockPos[] blockPosArray;
            Plan plan = PLANS.get(player.getUuid());
            if (plan == null) {
                blockPosArray = null;
            } else {
                BlockPos[] blockPosArray2 = new BlockPos[2];
                blockPosArray2[0] = plan.from();
                blockPosArray = blockPosArray2;
                blockPosArray2[1] = plan.to();
            }
            return blockPosArray;
        }

        public static void watchTools(MinecraftServer server) {
            for (ServerPlayerEntity player : server.getPlayerManager().getPlayerList()) {
                Plan plan = PLANS.get(player.getUuid());
                if (plan == null) continue;
                ItemStack now = player.getOffHandStack();
                double mining = 1.0;
                if (now.getItem() == plan.tool() && Math.abs(mining - plan.mining()) < 1.0E-6) continue;
                Wand.replan(player, plan.from(), plan.to());
            }
        }

        private static void replan(ServerPlayerEntity player, BlockPos from, BlockPos to) {
            long began = System.nanoTime();
            Found found = Wand.plan((PlayerEntity)player, from, to);
            double ms = (double)(System.nanoTime() - began) / 1000000.0;
            Route route = found.route();
            Wand.remember((PlayerEntity)player, from, to);
            Wand.draw((PlayerEntity)player, from, to, route);
            ItemStack tool = player.getOffHandStack();
            player.sendMessage((Text)new LiteralText((String)String.format("[%s · %s] %d ходов, цена %.0f тиков", tool.isEmpty() ? "рукой" : tool.getName().getString(), found.run() ? "бегом" : "шагом", route.size(), route.cost())), true);
            McFriend.LOGGER.info("Указка: переложила маршрут под «{}» {} — {} ходов, цена {}, {} мс", new Object[]{tool.isEmpty() ? "рукой" : tool.getName().getString(), found.run() ? "БЕГОМ" : "ШАГОМ", route.size(), String.format("%.1f", route.cost()), String.format("%.1f", ms)});
        }

        private static void remember(PlayerEntity player, BlockPos from, BlockPos to) {
            PLANS.put(player.getUuid(), new Plan(from, to, player.getOffHandStack().getItem(), 1.0));
        }

        public Wand(Item.Settings properties) {
            super(properties);
        }

        public ActionResult useOnBlock(ItemUsageContext context) {
            World level = context.getWorld();
            if (level.isClient) {
                return ActionResult.SUCCESS;
            }
            PlayerEntity player = context.getPlayer();
            BlockPos spot = Terrain.footing((BlockView)level, context.getBlockPos().offset(context.getSide()), 1.8);
            if (player != null && player.isSneaking()) {
                return this.plan(context, player, spot);
            }
            return this.send(context, player, spot);
        }

        public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
            ItemStack held = user.getStackInHand(hand);
            if (world.isClient) {
                return TypedActionResult.success(held);
            }
            if (!user.isSneaking()) {
                return TypedActionResult.pass(held);
            }
            List<WalkerEntity> walkers = world.getNonSpectatingEntities(WalkerEntity.class, user.getBoundingBox().expand(256.0));
            if (walkers.isEmpty()) {
                user.sendMessage((Text)new LiteralText((String)"[ходок] Ходока рядом нет"), true);
                return TypedActionResult.fail(held);
            }
            walkers.sort(Comparator.comparingDouble(arg_0 -> ((PlayerEntity)user).squaredDistanceTo(arg_0)));
            WalkerEntity.Mode became = ((WalkerEntity)(walkers.get(0))).flipMode();
            user.sendMessage((Text)new LiteralText((String)("[ходок] Поиск: " + became.label())), true);
            return TypedActionResult.success(held);
        }

        private ActionResult plan(ItemUsageContext context, PlayerEntity player, BlockPos spot) {
            BlockPos start = STARTS.remove(player.getUuid());
            if (start == null) {
                STARTS.put(player.getUuid(), spot);
                Wand.say(context, "Начало: " + spot.toShortString() + ". Ткни с шифтом ещё раз — конец");
                Wand.clear(player);
                return ActionResult.CONSUME;
            }
            long began = System.nanoTime();
            Found found = Wand.plan(player, start, spot);
            double ms = (double)(System.nanoTime() - began) / 1000000.0;
            Route route = found.route();
            Wand.describe(context.getWorld(), start, spot, route, found.body(), ms);
            Wand.remember(player, start, spot);
            Wand.draw(player, start, spot, route);
            Wand.say(context, (String)(route.reached() ? String.format("Маршрут %s: %d ходов, цена %.1f", found.run() ? "бегом" : "шагом", route.size(), route.cost()) : "До конца дороги нет. Дотянулся на " + route.size() + " ходов"));
            return ActionResult.CONSUME;
        }

        private static void describe(World level, BlockPos start, BlockPos goal, Route route, Moves.Body body, double ms) {
            McFriend.LOGGER.info("=== МАРШРУТ {} -> {} ===", start.toShortString(), goal.toShortString());
            Moves.Digging digs = body.digging();
            McFriend.LOGGER.info("тело: шаг блока {} тиков, переступает {}, рост {}, прыжок={}, копает {}", new Object[]{String.format("%.2f", body.walkCost()), String.format("%.2f", body.stepHeight()), String.format("%.2f", body.height()), body.canJump(), !digs.allowed() ? "НЕТ" : (digs.tool().isEmpty() ? "РУКОЙ" : digs.tool().getName().getString())});
            if (route.isEmpty()) {
                McFriend.LOGGER.info("ходов нет вообще. {} | просмотрено {} | за {} мс", new Object[]{route.why(), route.visited(), String.format("%.1f", ms)});
                return;
            }
            int shown = Math.min(route.size(), 80);
            for (int i = 0; i < shown; ++i) {
                Move move = route.moves().get(i);
                McFriend.LOGGER.info("{}. {} -> {}  {}  {} тиков", new Object[]{i + 1, move.from().toShortString(), move.to().toShortString(), Wand.name(move.kind()), String.format("%.2f", move.cost())});
                if (move.kind() != Move.Kind.JUMP) continue;
                McFriend.LOGGER.info(Slice.overJump(level, move.from(), move.to(), body));
            }
            if (route.size() > shown) {
                McFriend.LOGGER.info("... и ещё {} ходов", (route.size() - shown));
            }
            McFriend.LOGGER.info("итого: {} ходов, цена {} тиков, посчитал за {} мс", new Object[]{route.size(), String.format("%.1f", route.cost()), String.format("%.1f", ms)});
            McFriend.LOGGER.info("ПОЧЕМУ ЗАКОНЧИЛ: {} | просмотрено клеток {} | за радиусом {}", new Object[]{route.why(), route.visited(), route.clipped()});
        }

        private static String name(Move.Kind kind) {
            return switch (kind) {
                default -> throw new IllegalStateException(null, null);
                case WALK -> "шаг     ";
                case DIAGONAL -> "наискось";
                case ASCEND -> "подъём  ";
                case DESCEND -> "спуск   ";
                case JUMP -> "ПРЫЖОК  ";
                case DROP -> "СХОД    ";
                case DIG -> "ПРОКОПАТЬ";
                case DOOR -> "ДВЕРЬ";
                case LADDER -> "ЛЕСТНИЦА";
                case SWIM -> "ЛИФТ    ";
                case BRIDGE -> "МОСТ    ";
                case PILLAR -> "СТОЛБ   ";
                case STEP_OUT -> "ИЗ ВОДЫ ";
                case DRY_SHAFT -> "СУХАЯ ШАХТА";
            };
        }

        private static void draw(PlayerEntity player, BlockPos start, BlockPos goal, Route route) {
            if (!(player instanceof ServerPlayerEntity)) {
                return;
            }
            ServerPlayerEntity server = (ServerPlayerEntity)player;
            List<BlockPos> steps = route.isEmpty() ? List.of(start) : route.positions();
            ArrayList<Integer> kinds = new ArrayList<Integer>(route.size());
            for (Move move : route.moves()) {
                kinds.add(move.kind().ordinal());
            }
            Platform.get().sendToPlayer((ServerPlayerEntity)server, (CustomPayload)new RouteReport(player.getEntityId(), steps, kinds, -1, goal, 1, millis, cells));
        }

        private static void clear(PlayerEntity player) {
            if (player instanceof ServerPlayerEntity) {
                ServerPlayerEntity server = (ServerPlayerEntity)player;
                Platform.get().sendToPlayer((ServerPlayerEntity)server, (CustomPayload)new RouteReport(player.getEntityId(), List.of(), List.of(), -1, null, 1));
            }
        }

        private static Found plan(PlayerEntity player, BlockPos from, BlockPos to) {
            double far = Math.sqrt(from.getSquaredDistance((Vec3i)to));
            boolean run = WalkerEntity.runsFrom(far);
            Moves.Body body = Wand.bodyOf(player, run);
            long began = System.nanoTime();
            Route route = Router.find((BlockView)player.getEntityWorld(), from, to, body);
            if (!run && !WalkerEntity.walkFits(route, far, body)) {
                Moves.Body faster = Wand.bodyOf(player, true);
                Route again = Router.find((BlockView)player.getEntityWorld(), from, to, faster);
                millis = (float)((double)(System.nanoTime() - began) / 1000000.0);
                cells = again.visited();
                return new Found(again, faster, true);
            }
            millis = (float)((double)(System.nanoTime() - began) / 1000000.0);
            cells = route.visited();
            return new Found(route, body, run);
        }

        public static Moves.Body bodyFor(PlayerEntity player, boolean run) {
            return Wand.bodyOf(player, run);
        }

        private static Moves.Body bodyOf(PlayerEntity player, boolean run) {
            List<WalkerEntity> walkers = player.getEntityWorld().getNonSpectatingEntities(WalkerEntity.class, player.getBoundingBox().expand(256.0));
            Moves.Digging digs = new Moves.Digging(true, player.getOffHandStack(), Breaking.mining((LivingEntity)player), Breaking.haste((LivingEntity)player));
            return (walkers.isEmpty() ? WalkerEntity.defaultBody(run) : ((WalkerEntity)(walkers.get(0))).body(run)).jumping().honestly().digging(digs);
        }

        private ActionResult send(ItemUsageContext context, PlayerEntity player, BlockPos destination) {
            Box around = player != null ? player.getBoundingBox().expand(256.0) : new Box(context.getBlockPos()).expand(256.0);
            List<WalkerEntity> walkers = context.getWorld().getNonSpectatingEntities(WalkerEntity.class, around);
            if (walkers.isEmpty()) {
                Wand.say(context, "Ходока рядом нет");
                return ActionResult.FAIL;
            }
            walkers.sort(Comparator.comparingDouble(walker -> walker.getPos().squaredDistanceTo(Vec3d.ofBottomCenter(destination))));
            WalkerEntity walker2 = (WalkerEntity)(walkers.get(0));
            walker2.WalkTo(destination, context.getPlayer());
            Wand.say(context, "Думаю, как дойти до " + destination.toShortString());
            return ActionResult.CONSUME;
        }

        private static void say(ItemUsageContext context, String text) {
            if (context.getPlayer() != null) {
                context.getPlayer().sendMessage((Text)new LiteralText((String)("[ходок] " + text)), true);
            }
        }

        private record Plan(BlockPos from, BlockPos to, Item tool, double mining) {
        }

        private record Found(Route route, Moves.Body body, boolean run) {
        }
    }
}

