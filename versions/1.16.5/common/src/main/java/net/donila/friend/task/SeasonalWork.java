package net.donila.friend.task;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.WeakHashMap;
import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.food.Food;
import net.donila.friend.module.FriendModule;
import net.donila.friend.module.FriendModules;
import net.donila.friend.module.SeasonAccess;
import net.donila.friend.talk.Remark;
import net.donila.friend.wood.Request;
import net.minecraft.block.AbstractGlassBlock;
import net.minecraft.block.Block;
import net.minecraft.inventory.Inventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.tag.Tag;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.registry.Registry;

public final class SeasonalWork implements FriendModule {
    private static final String ID = "sereneseasons";
    private static final String MEMORY = "McFriendSeasons";
    private static final int RESERVE = 8;
    private static final Map<BoryaEntity, Mind> minds = new WeakHashMap<>();


    public static void register() {
        for (String part : new String[]{"behavior", "crops", "remarks", "diary"}) {
            FriendModules.define(ID + "." + part, "true");
        }
        FriendModules.register(ID, ID, SeasonalWork::new);
    }

    @Override public String id() { return ID; }
    @Override public void serverStarted() { SeasonAccess.reset(); }

    @Override
    public void tick(BoryaEntity who) {
        if (who.age % 20 != 0 || !who.isAlive()) return;
        ServerWorld world = (ServerWorld)who.getEntityWorld();
        Mind mind = minds.computeIfAbsent(who, ignored -> new Mind());
        mind.local = "";
        SeasonAccess.Calendar calendar = SeasonAccess.calendar(world, world.getRegistryKey(), world.getTime(), true);
        if (calendar == null) return;
        Object biome = world.getRegistryManager().get(Registry.BIOME_KEY)
            .getKey(world.getBiome(who.getBlockPos())).orElse(null);
        if (!SeasonAccess.legacyBiome(biome, false)) return;
        boolean tropical = SeasonAccess.legacyBiome(biome, true);
        String dimension = world.getRegistryKey().getValue().toString();
        Memory memory = mind.dimensions.computeIfAbsent(dimension, ignored -> new Memory());
        mind.local = tropical ? calendar.tropical : calendar.season;
        mind.current = memory;
        if (memory.clock > calendar.clock) {
            memory.snow = false;
            memory.warning = false;
        }
        String previous = tropical ? memory.tropical : memory.season;
        if (!previous.isEmpty() && !previous.equals(mind.local)) {
            memory.pending = mind.local;
            if (option("diary")) {
                who.diary().write(world.getTime(), "смена сезона", label(mind.local), "", 1, "Serene Seasons");
            }
        }
        memory.clock = calendar.clock;
        memory.season = calendar.season;
        memory.tropical = calendar.tropical;

        if (!idle(who)) return;
        if (memory.pending.equals(mind.local)
                && (!option("remarks") || Remark.say2(who, McFriend.id("season_" + mind.local.toLowerCase(Locale.ROOT)), null))) {
            memory.pending = "";
        }
        if ("AUTUMN".equals(mind.local)) prepare(who, world, memory, "LATE_AUTUMN".equals(calendar.subSeason));
    }

    private static boolean idle(BoryaEntity who) {
        Task task = who.tasks().current();
        return HouseholdChests.mayWork(who) && !who.hasVehicle() && !who.enemy().alert()
            && !who.angry() && !who.bubble().say() && !who.switched("ходить за мной")
            && (task == null || task instanceof NothingToDo || task instanceof HomeIdle);
    }

    private static void prepare(BoryaEntity who, ServerWorld world, Memory memory, boolean lateAutumn) {
        long now = world.getTime();
        if (now < memory.nextStockCheck) return;
        memory.nextStockCheck = now + 200;
        if (!(option("behavior") && who.firewood() == null) && !(lateAutumn && !memory.warning && option("remarks"))) return;
        Reserves reserves = reserves(who, world);
        int missingLogs = RESERVE - reserves.logs;
        if (lateAutumn && !memory.warning && option("remarks")) {
            int food = reserves.food;
            if (missingLogs > 0 || food < RESERVE) {
                String kind = missingLogs > 0 ? (food < RESERVE ? "supplies" : "wood") : "food";
                memory.warning = Remark.say2(who, McFriend.id("season_low_" + kind), null);
            }
        }
        if (missingLogs > 0 && option("behavior") && now >= memory.nextWood && who.firewood() == null
                && !who.bubble().say()) {
            requestWood(who, missingLogs);
            memory.nextWood = now + 2400;
        }
    }

    private static void requestWood(BoryaEntity who, int missingLogs) {
        net.donila.friend.home.HomeMemory.Home home = who.home().home();
        Request request = new Request(who.getUuid(), home == null ? who.getBlockPos() : new BlockPos(home.x(), home.lower(), home.z()));
        request.oneself = true;
        request.howMany = missingLogs;
        request.changesWas = who.stockTree().changes();
        request.goFromWhere = who.getPos();
        who.firewood(request);
    }

    private static Reserves reserves(BoryaEntity who, ServerWorld world) {
        Reserves result = new Reserves();
        result.logs = HouseholdChests.howManyInSack(who, WoodenThings::log);
        result.food = HouseholdChests.howManyInSack(who, Food::edible);
        if (result.full()) return result;
        for (BlockPos pos : WoodenThings.chestHome(who, world)) {
            // Read each block entity once, including the two separate halves of large chests.
            Object contents = world.getBlockEntity(pos);
            if (!(contents instanceof Inventory)) continue;
            Inventory box = (Inventory)contents;
            for (int i = 0; i < box.size() && !result.full(); i++) {
                ItemStack stack = box.getStack(i);
                if (Food.edible(stack)) result.food += stack.getCount();
                if (WoodenThings.log(stack)) result.logs += stack.getCount();
            }
            if (result.full()) break;
        }
        return result;
    }

    public static boolean season(BoryaEntity who, String season) {
        Mind mind = minds.get(who);
        return FriendModules.enabled(ID) && mind != null && season.equals(mind.local) && option("behavior");
    }

    public static boolean earlyHome(BoryaEntity who) {
        if (!season(who, "WINTER") || !idle(who)) return false;
        long day = Math.floorMod(who.getEntityWorld().getTimeOfDay(), 24000L);
        return day >= 11542L && day < 12542L;
    }

    static void firstSnow(BoryaEntity who, long now) {
        if (!FriendModules.enabled(ID)) return;
        Mind mind = minds.get(who);
        if (mind == null || mind.current == null || mind.local.isEmpty() || mind.current.snow) return;
        mind.current.snow = true;
        if (option("diary")) who.diary().write(now, "первый снег", "Увидел первый снег", "", 1, "Serene Seasons");
    }

    static boolean canPlant(ServerWorld world, BlockPos pos, Block crop) {
        if (!FriendModules.enabled(ID) || !option("crops")
                || SeasonAccess.calendar(world, world.getRegistryKey(), world.getTime(), true) == null
                || SeasonAccess.fertile(Registry.BLOCK.getId(crop).toString(), crop.getDefaultState(), world, pos, true)) return true;
        Object tag = SeasonAccess.greenhouseTag(true);
        for (int height = 1; height <= 16; height++) {
            Block cover = world.getBlockState(pos.up(height)).getBlock();
            // The older Forge release detects glass by class. Newer builds provide a tag.
            if (tag == null ? cover instanceof AbstractGlassBlock : cover.isIn((Tag<Block>)tag)) return true;
        }
        return false;
    }

    private static boolean option(String part) {
        return FriendModules.option(ID + "." + part, true);
    }

    private static String label(String phase) {
        switch (phase) {
            case "SPRING": return "Наступила весна";
            case "SUMMER": return "Наступило лето";
            case "AUTUMN": return "Наступила осень";
            case "WINTER": return "Наступила зима";
            case "DRY": return "Начался сухой сезон";
            case "WET": return "Начался сезон дождей";
            default: return phase;
        }
    }

    public static void save(BoryaEntity who, NbtCompound tag) {
        Mind mind = minds.get(who);
        if (mind == null || mind.dimensions.isEmpty()) return;
        NbtCompound seasons = new NbtCompound();
        mind.dimensions.forEach((dimension, memory) -> {
            NbtCompound entry = new NbtCompound();
            entry.putInt("Clock", memory.clock);
            entry.putString("Season", memory.season);
            entry.putString("Tropical", memory.tropical);
            entry.putString("Pending", memory.pending);
            entry.putBoolean("Snow", memory.snow);
            entry.putBoolean("Warning", memory.warning);
            seasons.put(dimension, entry);
        });
        tag.put(MEMORY, seasons);
    }

    public static void load(BoryaEntity who, NbtCompound tag) {
        minds.remove(who);
        NbtCompound seasons = tag.getCompound(MEMORY);
        for (String dimension : seasons.getKeys()) {
            NbtCompound entry = seasons.getCompound(dimension);
            Memory memory = new Memory();
            memory.clock = entry.getInt("Clock");
            memory.season = entry.getString("Season");
            memory.tropical = entry.getString("Tropical");
            memory.pending = entry.getString("Pending");
            memory.snow = entry.getBoolean("Snow");
            memory.warning = entry.getBoolean("Warning");
            minds.computeIfAbsent(who, ignored -> new Mind()).dimensions.put(dimension, memory);
        }
    }

    private static final class Reserves {
        int logs;
        int food;

        boolean full() {
            return logs >= RESERVE && food >= RESERVE;
        }
    }

    private static final class Mind {
        final Map<String, Memory> dimensions = new HashMap<>();
        String local = "";
        Memory current;
    }

    private static final class Memory {
        int clock;
        String season = "";
        String tropical = "";
        String pending = "";
        boolean snow;
        boolean warning;
        long nextStockCheck;
        long nextWood;
    }
}
