/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.skills;
import net.donila.friend.platform.Platform;

import java.util.ArrayList;
import java.util.List;
import net.donila.friend.skills.BoryaProgress;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtInt;
import net.minecraft.nbt.NbtList;
import net.minecraft.nbt.NbtString;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.world.PersistentState;
import net.minecraft.world.World;

public final class WorldSkills
extends PersistentState {
    public WorldSkills() { super(NAME); }
    private static final String NAME = "mcfriend_skills";
    private static final boolean WALL = System.getProperty("fabric-api.gametest") != null;
    private static final List<String> TOOL_ON_PREP_WALL = List.of("borya.и1", "borya.и2", "borya.и3", "borya.и4", "borya.и5");
    private static volatile WorldSkills now2 = new WorldSkills();
    volatile List<String> opens2 = List.of();
    volatile int pointsFear;
    volatile int levelNFear;
    volatile int experienceFear;
    volatile List<Integer> wallShow;
    volatile List<String> nodeShow;
    volatile Integer tierFearShow;
    volatile boolean lockFearBroke;
    volatile long livedThrough = -1L;
    volatile long clockWas = -1L;
    volatile int pointsBoryaTake;
    volatile int pointsBoryaShow;
    volatile Integer tierBoryaShow;
    volatile int pointsMine;
    volatile int levelNMine;
    volatile int experienceMine;
    volatile List<Integer> wallMineShow;
    volatile List<String> nodeMineShow;
    volatile Integer tierMineShow;
    volatile boolean pickaxeMineShow;
    volatile long inPlaceInMine;
    volatile List<String> oreLearns = List.of();
    volatile boolean firstCoal;
    volatile boolean firstIron;
    volatile boolean firstLapis;
    volatile List<String> firstOre = List.of();
    volatile boolean firstDigWait;
    volatile long windowMineOpensMs;
    volatile boolean returnWiggle;
    volatile long firstDigWaitSms;
    volatile int earnedGarden;
    volatile int buildingPointsEarned;
    volatile int earnedHerd;
    volatile Integer tierGardenShow;
    volatile Integer tierHerdShow;
    volatile long pointsGardenAfter;
    volatile long pointsHerdAfter;
    volatile boolean reactionGardenOpens;
    volatile boolean reactionHerdOpens;
    volatile int reactionGardenTier;
    volatile int reactionHerdTier;

    private static WorldSkills newName() {
        WorldSkills p = new WorldSkills();
        if (WALL) {
            p.opens2 = TOOL_ON_PREP_WALL;
        }
        return p;
    }

    public static WorldSkills get() {
        return now2;
    }

    public static void register() {
        Platform.get().events().worldLoad((server, world3) -> {
            if (world3.getRegistryKey() == World.OVERWORLD) {
                WorldSkills.opens(world3);
            }
        });
        Platform.get().events().serverStopped(server -> {
            now2 = new WorldSkills();
        });
        Platform.get().events().serverTickEnd(server -> BoryaProgress.tick(server.getOverworld()));
    }

    private static void opens(ServerWorld world3) {
        now2 = (WorldSkills)world3.getPersistentStateManager().getOrCreate(WorldSkills::newName, NAME);
    }

    void changed() {
        this.markDirty();
    }

    public void fromTag(NbtCompound TAG) {
        this.opens2 = WorldSkills.lines2(TAG, "открытые");
        this.pointsFear = TAG.getInt("очкиБоя");
        this.levelNFear = TAG.getInt("уровеньБоя");
        this.experienceFear = TAG.getInt("опытБоя");
        this.wallShow = TAG.contains("стенкиПоказаны") ? WorldSkills.numbers(TAG, "стенкиПоказаны") : null;
        this.nodeShow = TAG.contains("узлыПоказаны") ? WorldSkills.lines2(TAG, "узлыПоказаны") : null;
        this.tierFearShow = TAG.contains("ступеньБояПоказана") ? Integer.valueOf(TAG.getInt("ступеньБояПоказана")) : null;
        this.lockFearBroke = TAG.getBoolean("замокБояСломан");
        this.livedThrough = TAG.contains("прожито") ? TAG.getLong("прожито") : -1L;
        this.clockWas = TAG.contains("часыБыли") ? TAG.getLong("часыБыли") : -1L;
        this.pointsBoryaTake = TAG.getInt("очкиБориВзято");
        this.pointsBoryaShow = TAG.getInt("очкиБориПоказано");
        this.tierBoryaShow = TAG.contains("ступеньБориПоказана") ? Integer.valueOf(TAG.getInt("ступеньБориПоказана")) : null;
        this.pointsMine = TAG.getInt("очкиШахты");
        this.levelNMine = TAG.getInt("уровеньШахты");
        this.experienceMine = TAG.getInt("опытШахты");
        this.wallMineShow = TAG.contains("стенкиШахтыПоказаны") ? WorldSkills.numbers(TAG, "стенкиШахтыПоказаны") : null;
        this.nodeMineShow = TAG.contains("узлыШахтыПоказаны") ? WorldSkills.lines2(TAG, "узлыШахтыПоказаны") : null;
        this.tierMineShow = TAG.contains("ступеньШахтыПоказана") ? Integer.valueOf(TAG.getInt("ступеньШахтыПоказана")) : null;
        this.pickaxeMineShow = TAG.getBoolean("киркаШахтыПоказана");
        this.inPlaceInMine = TAG.getLong("вместеВШахте");
        this.oreLearns = TAG.contains("рудыУчёбы") ? WorldSkills.lines2(TAG, "рудыУчёбы") : List.of();
        this.firstCoal = TAG.getBoolean("первыйУголь");
        this.firstIron = TAG.getBoolean("первоеЖелезо");
        this.firstLapis = TAG.getBoolean("первыйЛазурит");
        this.firstOre = TAG.contains("первыеРуды") ? WorldSkills.lines2(TAG, "первыеРуды") : List.of();
        this.firstDigWait = TAG.getBoolean("первоеКопаниеЖдёт");
        this.earnedGarden = TAG.getInt("заработаноСада");
        this.buildingPointsEarned = Math.max(0, Math.min(BuildingProgress.MAX_POINTS, TAG.getInt("buildingPointsEarned")));
        BuildingProgress.migrate(this);
        this.earnedHerd = TAG.getInt("заработаноСтада");
        this.tierGardenShow = TAG.contains("ступеньСадаПоказана") ? Integer.valueOf(TAG.getInt("ступеньСадаПоказана")) : null;
        this.tierHerdShow = TAG.contains("ступеньСтадаПоказана") ? Integer.valueOf(TAG.getInt("ступеньСтадаПоказана")) : null;
        this.pointsGardenAfter = TAG.getLong("очкоСадаПосле");
        this.pointsHerdAfter = TAG.getLong("очкоСтадаПосле");
        this.reactionGardenOpens = TAG.getBoolean("реакцияСадаОткрыт");
        this.reactionHerdOpens = TAG.getBoolean("реакцияСтадаОткрыт");
        this.reactionGardenTier = TAG.getInt("реакцияСадаСтупень");
        this.reactionHerdTier = TAG.getInt("реакцияСтадаСтупень");
    }

    public NbtCompound writeNbt(NbtCompound nbt) {
        NbtList opens2 = new NbtList();
        this.opens2.forEach(s -> opens2.add(NbtString.of((String)s)));
        nbt.put("открытые", (NbtElement)opens2);
        nbt.putInt("очкиБоя", this.pointsFear);
        nbt.putInt("уровеньБоя", this.levelNFear);
        nbt.putInt("опытБоя", this.experienceFear);
        if (this.wallShow != null) {
            final NbtList wall2 = new NbtList();
            this.wallShow.forEach(i -> wall2.add(NbtInt.of((int)i)));
            nbt.put("стенкиПоказаны", (NbtElement)wall2);
        }
        if (this.nodeShow != null) {
            final NbtList node = new NbtList();
            this.nodeShow.forEach(s -> node.add(NbtString.of((String)s)));
            nbt.put("узлыПоказаны", (NbtElement)node);
        }
        if (this.tierFearShow != null) {
            nbt.putInt("ступеньБояПоказана", this.tierFearShow.intValue());
        }
        nbt.putBoolean("замокБояСломан", this.lockFearBroke);
        nbt.putLong("прожито", this.livedThrough);
        nbt.putLong("часыБыли", this.clockWas);
        nbt.putInt("очкиБориВзято", this.pointsBoryaTake);
        nbt.putInt("очкиБориПоказано", this.pointsBoryaShow);
        if (this.tierBoryaShow != null) {
            nbt.putInt("ступеньБориПоказана", this.tierBoryaShow.intValue());
        }
        nbt.putInt("очкиШахты", this.pointsMine);
        nbt.putInt("уровеньШахты", this.levelNMine);
        nbt.putInt("опытШахты", this.experienceMine);
        if (this.wallMineShow != null) {
            final NbtList wallMine = new NbtList();
            this.wallMineShow.forEach(i -> wallMine.add(NbtInt.of((int)i)));
            nbt.put("стенкиШахтыПоказаны", (NbtElement)wallMine);
        }
        if (this.nodeMineShow != null) {
            final NbtList nodeMine = new NbtList();
            this.nodeMineShow.forEach(s -> nodeMine.add(NbtString.of((String)s)));
            nbt.put("узлыШахтыПоказаны", (NbtElement)nodeMine);
        }
        if (this.tierMineShow != null) {
            nbt.putInt("ступеньШахтыПоказана", this.tierMineShow.intValue());
        }
        nbt.putBoolean("киркаШахтыПоказана", this.pickaxeMineShow);
        nbt.putLong("вместеВШахте", this.inPlaceInMine);
        NbtList ore = new NbtList();
        this.oreLearns.forEach(s -> ore.add(NbtString.of((String)s)));
        nbt.put("рудыУчёбы", (NbtElement)ore);
        nbt.putBoolean("первыйУголь", this.firstCoal);
        nbt.putBoolean("первоеЖелезо", this.firstIron);
        nbt.putBoolean("первыйЛазурит", this.firstLapis);
        NbtList FIRST = new NbtList();
        this.firstOre.forEach(s -> FIRST.add(NbtString.of((String)s)));
        nbt.put("первыеРуды", (NbtElement)FIRST);
        nbt.putBoolean("первоеКопаниеЖдёт", this.firstDigWait);
        nbt.putInt("заработаноСада", this.earnedGarden);
        nbt.putInt("buildingPointsEarned", this.buildingPointsEarned);
        nbt.putInt("заработаноСтада", this.earnedHerd);
        if (this.tierGardenShow != null) {
            nbt.putInt("ступеньСадаПоказана", this.tierGardenShow.intValue());
        }
        if (this.tierHerdShow != null) {
            nbt.putInt("ступеньСтадаПоказана", this.tierHerdShow.intValue());
        }
        nbt.putLong("очкоСадаПосле", this.pointsGardenAfter);
        nbt.putLong("очкоСтадаПосле", this.pointsHerdAfter);
        nbt.putBoolean("реакцияСадаОткрыт", this.reactionGardenOpens);
        nbt.putBoolean("реакцияСтадаОткрыт", this.reactionHerdOpens);
        nbt.putInt("реакцияСадаСтупень", this.reactionGardenTier);
        nbt.putInt("реакцияСтадаСтупень", this.reactionHerdTier);
        return nbt;
    }

    private static List<String> lines2(NbtCompound TAG, String key) {
        ArrayList<String> with = new ArrayList<String>();
        NbtList list2 = TAG.getList(key, 8);
        for (int i = 0; i < list2.size(); ++i) {
            with.add(list2.getString(i));
        }
        return List.copyOf(with);
    }

    private static List<Integer> numbers(NbtCompound TAG, String key) {
        ArrayList<Integer> with = new ArrayList<Integer>();
        NbtList list2 = TAG.getList(key, 3);
        for (int i = 0; i < list2.size(); ++i) {
            with.add(list2.getInt(i));
        }
        return List.copyOf(with);
    }
}

