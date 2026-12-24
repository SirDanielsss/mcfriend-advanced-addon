package net.donila.friend.skills;

import java.util.ArrayList;
import java.util.List;
import net.donila.friend.platform.Platform;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;

public final class SkillSync {
    private static int tick2;
    private static CompoundTag sent;
    private static volatile boolean clientDirty;
    private static int clientTicks;
    private static CompoundTag lastSnapshot;

    private SkillSync() {}

    public static void register() {
        Platform.get().network().s2c(SkillSnapshot.TYPE, SkillSnapshot.CODEC);
        Platform.get().network().c2s(SkillEdit.TYPE, SkillEdit.CODEC);

        Platform.get().network().onServer(SkillEdit.TYPE, (p, context) ->
                context.server().execute(() -> {
                    merge(p.data(), context.server().registryAccess());
                    broadcast(context.server(), true);
                }));

        Platform.get().events().playerJoin((player, server) -> send(player, server));
        Platform.get().events().serverTickEnd(server -> {
            if (++tick2 % 20 == 0) broadcast(server, false);
        });
        Platform.get().events().serverStopped(server -> sent = null);
    }

    private static CompoundTag snapshot(MinecraftServer with) {
        return WorldSkills.get().save(new CompoundTag(), with.registryAccess());
    }

    private static void send(ServerPlayer player, MinecraftServer with) {
        if (Platform.get().canSend(player, SkillSnapshot.TYPE)) {
            Platform.get().sendToPlayer(player, new SkillSnapshot(snapshot(with)));
        }
    }

    static void broadcast(MinecraftServer with, boolean forceValue) {
        CompoundTag tr = snapshot(with);
        if (!forceValue && tr.equals(sent)) return;
        sent = tr;
        for (ServerPlayer player : with.getPlayerList().getPlayers()) {
            if (Platform.get().canSend(player, SkillSnapshot.TYPE)) {
                Platform.get().sendToPlayer(player, new SkillSnapshot(tr));
            }
        }
    }

    static void merge(CompoundTag data, HolderLookup.Provider r2) {
        WorldSkills toward = WorldSkills.load(data, r2);
        WorldSkills with = WorldSkills.get();
        List<String> recovery = with.opens2.stream().filter(SkillSync::authoritativeSkill).toList();
        int knownRecovery = (int) toward.opens2.stream().distinct().filter(key -> key.startsWith("borya.")).filter(recovery::contains).count();
        int knownBoryaSkills = (int) recovery.stream().filter(key -> key.startsWith("borya.")).count();
        List<String> unlocks = new ArrayList<>(toward.opens2);
        unlocks.removeIf(SkillSync::authoritativeSkill);
        unlocks.addAll(recovery);
        with.opens2 = List.copyOf(unlocks);
        with.pointsFear = Math.min(with.pointsFear, toward.pointsFear);
        with.pointsMine = Math.min(with.pointsMine, toward.pointsMine);
        with.pointsBoryaTake = Math.max(with.pointsBoryaTake, toward.pointsBoryaTake - knownRecovery + knownBoryaSkills);
        with.pointsBoryaShow = Math.max(with.pointsBoryaShow, toward.pointsBoryaShow);
        with.wallShow = toward.wallShow;
        with.nodeShow = toward.nodeShow;
        with.tierFearShow = toward.tierFearShow;
        with.tierBoryaShow = toward.tierBoryaShow;
        with.wallMineShow = toward.wallMineShow;
        with.nodeMineShow = toward.nodeMineShow;
        with.tierMineShow = toward.tierMineShow;
        with.lockFearBroke |= toward.lockFearBroke;
        with.pickaxeMineShow |= toward.pickaxeMineShow;
        with.inPlaceInMine = Math.max(with.inPlaceInMine, toward.inPlaceInMine);
        with.oreLearns = toward.oreLearns;
        with.firstCoal |= toward.firstCoal;
        with.firstIron |= toward.firstIron;
        with.firstLapis |= toward.firstLapis;
        with.firstOre = toward.firstOre;
        with.firstDigWait = toward.firstDigWait;
        if (toward.tierGardenShow != null) {
            with.tierGardenShow = toward.tierGardenShow;
        }
        if (toward.tierHerdShow != null) {
            with.tierHerdShow = toward.tierHerdShow;
        }
        with.changed();
    }

    private static boolean authoritativeSkill(String key) {
        if (key.startsWith(BuildingProgress.BRANCH + ".")) return true;
        if (!key.startsWith("borya.")) return false;
        String id = key.substring("borya.".length());
        return BoryaSkills.bit(id) != 0 || BoryaSkills.homeSkillIndex(id) >= 0;
    }

    public static void accepted2(CompoundTag data, HolderLookup.Provider r2) {
        // В одиночной игре клиент и сервер делят одну JVM и один WorldSkills: подменять нечего.
        if (!WorldSkills.remoteClient()) return;
        WorldSkills OLD = WorldSkills.get();
        WorldSkills n2 = WorldSkills.load(data, r2);
        n2.windowMineOpensMs = OLD.windowMineOpensMs;
        n2.returnWiggle = OLD.returnWiggle;
        n2.firstDigWaitSms = OLD.firstDigWaitSms;
        WorldSkills.substitute(n2);
        lastSnapshot = data;
        clientDirty = false;
    }

    public static void forgets() {
        if (WorldSkills.remoteClient()) WorldSkills.resetClient();
        lastSnapshot = null;
        clientDirty = false;
    }

    static void clientChanged() {
        clientDirty = true;
    }

    public static boolean shouldSend() {
        if (!clientDirty) return false;
        if (++clientTicks < 5) return false;
        clientTicks = 0;
        return Platform.get().canSendToServer(SkillEdit.TYPE);
    }

    public static void sendSnapshot(HolderLookup.Provider r2) {
        clientDirty = false;
        CompoundTag tr = WorldSkills.get().save(new CompoundTag(), r2);
        if (tr.equals(lastSnapshot)) return;
        lastSnapshot = tr;
        Platform.get().sendToServer(new SkillEdit(tr));
    }
}
