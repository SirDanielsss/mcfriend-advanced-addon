package net.donila.friend;

import net.donila.friend.module.FriendModules;
import net.donila.friend.module.recovery.RecoveryModule;
import net.donila.friend.module.AdAstraConditions;
import net.donila.friend.module.CreateTerrain;
import net.donila.friend.task.CombatIntegrations;
import java.util.Comparator;
import net.donila.friend.debug.BoryaCommand;
import net.donila.friend.debug.BoxReport;
import net.donila.friend.debug.ChiselMode;
import net.donila.friend.talk.CarrySpeech;
import net.donila.friend.debug.ChiselTest;
import net.donila.friend.debug.HoldKeys;
import net.donila.friend.debug.HomePlots;
import net.donila.friend.debug.JumpTest;
import net.donila.friend.debug.Panel;
import net.donila.friend.debug.PathReport;
import net.donila.friend.debug.PlayerTrace;
import net.donila.friend.debug.Replay;
import net.donila.friend.debug.RouteReport;
import net.donila.friend.debug.SkillsCommand;
import net.donila.friend.debug.SkillsPanel;
import net.donila.friend.debug.SpeedTest;
import net.donila.friend.debug.TickMeter;
import net.donila.friend.debug.TraceMode;
import net.donila.friend.debug.VillagerInBed;
import net.donila.friend.debug.WeatherPanel;
import net.donila.friend.debug.BetaLog;
import net.donila.friend.entity.BoryaBag;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.entity.ModEntities;
import net.donila.friend.entity.OwnLoading;
import net.donila.friend.entity.HostilesAroundBorya;
import net.donila.friend.entity.Appearance;
import net.donila.friend.face.Peepers;
import net.donila.friend.glow.ActiveSearch;
import net.donila.friend.glow.TrackPayload;
import net.donila.friend.home.BoryaBedSync;
import net.donila.friend.home.BoryaBeds;
import net.donila.friend.home.HomeGuess;
import net.donila.friend.home.HomeZones;
import net.donila.friend.home.Placed;
import net.donila.friend.home.PlacedAsk;
import net.donila.friend.home.PlacedMarks;
import net.donila.friend.home.Presence;
import net.donila.friend.item.ModItems;
import net.donila.friend.mind.Settings;
import net.donila.friend.mind.Transcript;
import net.donila.friend.okno.BoryaWindowServer;
import net.donila.friend.place.Watch;
import net.donila.friend.place.AimsAtBorya;
import net.donila.friend.platform.Platform;
import net.donila.friend.platform.Network;
import net.donila.friend.skills.WorldSkills;
import net.donila.friend.skills.MineWindow;
import net.donila.friend.skills.SkillSync;
import net.donila.friend.tab.BoryaTab;
import net.donila.friend.talk.Lines;
import net.donila.friend.talk.PlayerLanguage;
import net.donila.friend.talk.Sounds;
import net.donila.friend.talk.Talk;
import net.donila.friend.talk.TalkCommand;
import net.donila.friend.talk.TalkPanel;
import net.donila.friend.task.Fight;
import net.donila.friend.task.Sleep;
import net.donila.friend.task.CraftingTableShow;
import net.donila.friend.task.MakesThings;
import net.donila.friend.task.OtherWorld;
import net.donila.friend.task.Pickaxe;
import net.donila.friend.task.Furnace;
import net.donila.friend.task.Underground;
import net.donila.friend.task.Buildings;
import net.donila.friend.task.Departure;
import net.donila.friend.wheel.Wheel;
import net.donila.friend.wheel.WheelAsk;
import net.donila.friend.wheel.WheelPick;
import net.donila.friend.wheel.WheelShow;
import net.donila.friend.wood.Chops;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.phys.AABB;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class McFriend {
    public static final String MOD_ID = "mcfriend";
    public static final Logger LOGGER = LoggerFactory.getLogger("mcfriend");

    public static void init() {
        init(() -> {});
    }

    public static void init(Runnable optionalModules) {
        ModEntities.register();
        FriendModules.init(() -> {
            RecoveryModule.register();
            AdAstraConditions.register();
            net.donila.friend.task.Tasks.registerIntegrations();
            CreateTerrain.register();
            CombatIntegrations.register();
            net.donila.friend.task.Butchercraft.register();
            net.donila.friend.task.Ae2Module.register();
            net.donila.friend.task.TaczCombat.register();
            optionalModules.run();
        });
        FriendModules.register("pingwheel", "pingwheel", net.donila.friend.module.pingwheel.PingWheelModule::new);
        BoryaBag.register();
        Peepers.register();
        Sounds.register();
        WeatherPanel.register();
        SkillsPanel.register();
        OwnLoading.register();
        PlayerLanguage.register();
        PlayerTrace.register();
        BetaLog.underKey();
        Chops.register();
        VillagerInBed.register();
        SkillsCommand.register();
        BoryaCommand.register();
        TalkPanel.start();
        Lines.load();
        Platform.get().network().s2c(new Network.Type<>(PathReport.class, PathReport.ID, PathReport::read));
        Platform.get().network().s2c(new Network.Type<>(RouteReport.class, RouteReport.ID, RouteReport::read));
        Platform.get().network().s2c(new Network.Type<>(HoldKeys.class, HoldKeys.ID, HoldKeys::read));
        Platform.get().network().s2c(new Network.Type<>(ChiselMode.class, ChiselMode.ID, ChiselMode::read));
        Platform.get().network().s2c(new Network.Type<>(CarrySpeech.class, CarrySpeech.ID, CarrySpeech::read));
        Platform.get().network().s2c(new Network.Type<>(TraceMode.class, TraceMode.ID, TraceMode::read));
        Platform.get().network().s2c(new Network.Type<>(BoxReport.class, BoxReport.ID, BoxReport::read));
        Platform.get().network().s2c(new Network.Type<>(CraftingTableShow.class, CraftingTableShow.ID, CraftingTableShow::read));
        Platform.get().network().c2s(new Network.Type<>(PlacedAsk.class, PlacedAsk.ID, PlacedAsk::read));
        Platform.get().network().s2c(new Network.Type<>(PlacedMarks.class, PlacedMarks.ID, PlacedMarks::read));
        Platform.get().network().s2c(new Network.Type<>(HomeZones.class, HomeZones.ID, HomeZones::read));
        Platform.get().network().onServer(
            PlacedAsk.class,
            (ask, context) -> context.server()
                .execute(
                    () -> {
                        ServerPlayer player = context.player();
                        int radius = Math.max(8, Math.min(64, ask.radius()));
                        long[] cell2 = Placed.of(player.serverLevel()).nearby(player.blockPosition(), radius);
                        Platform.get().sendToPlayer(player, new PlacedMarks(cell2));
                        BoryaEntity borya = player.serverLevel()
                            .getEntities(ModEntities.BORYA, b -> b.isAlive())
                            .stream()
                            .min(Comparator.comparingDouble(player::distanceToSqr))
                            .orElse(null);
                        Platform.get().sendToPlayer(
                            player,
                            HomeZones.from(HomeGuess.rate(player.serverLevel(), player.blockPosition(), radius, player), borya == null ? null : borya.home())
                        );
                    }
                )
        );
        Platform.get().events().serverTickStart(server -> Placed.reset());
        Platform.get().network().c2s(new Network.Type<>(WheelAsk.class, WheelAsk.ID, WheelAsk::read));
        Platform.get().network().c2s(new Network.Type<>(WheelPick.class, WheelPick.ID, WheelPick::read));
        Platform.get().network().s2c(new Network.Type<>(WheelShow.class, WheelShow.ID, WheelShow::read));
        Platform.get().network().onServer(
            WheelAsk.class, (requestWord, context) -> context.server().execute(() -> Wheel.opens2(context.player(), requestWord))
        );
        Platform.get().network().onServer(WheelPick.class, (choice, context) -> context.server().execute(() -> Wheel.choice(context.player(), choice)));
        BoryaWindowServer.register();
        net.donila.friend.skills.HomeSkillNetwork.register();
        Platform.get().network().s2c(new Network.Type<>(BoryaBeds.class, BoryaBeds.ID, BoryaBeds::read));
        Platform.get().events().serverTickEnd(BoryaBedSync::tick);
        Platform.get().events().serverTickEnd(ActiveSearch::tick);
        Platform.get().events().playerDisconnect((handler, server) -> {
            BoryaBedSync.forgets(handler);
            ActiveSearch.disconnect(handler);
        });
        Platform.get().events().useBlock((player, world3, hand, whereTo) -> {
            if (!world3.isClientSide && world3 instanceof ServerLevel server) {
                BlockPos where = whereTo.getBlockPos();
                BlockState s = server.getBlockState(where);
                if (!(s.getBlock() instanceof BedBlock)) {
                    return InteractionResult.PASS;
                }

                BlockPos head = s.getValue(BedBlock.PART) == BedPart.HEAD ? where : where.relative((Direction)s.getValue(BedBlock.FACING));

                for (BoryaEntity borya : server.getEntitiesOfClass(BoryaEntity.class, new AABB(head).inflate(2.0))) {
                    if (Sleep.yields3(borya, head, player)) {
                        return InteractionResult.SUCCESS;
                    }
                }

                return InteractionResult.PASS;
            } else {
                return InteractionResult.PASS;
            }
        });
        Platform.get().events().useBlock(MakesThings::click);
        Platform.get().events().serverTickEnd(Presence::tick);
        Platform.get().events().worldTickEnd(HostilesAroundBorya::tick);
        Platform.get().events().serverTickStart(TickMeter::begin);
        TalkCommand.register();
        Fight.register();
        WorldSkills.register();
        Appearance.register();
        Departure.register();
        BoryaTab.register();
        Replay.register();
        HomePlots.register();
        Platform.get().events().serverTickEnd(server -> {
            Talk.tick(server);
            SpeedTest.tickAll();
            JumpTest.tickAll();
            ModItems.Wand.watchTools(server);
            TickMeter.end(server);
        });
        Platform.get().events().attackBlock((player, level, hand, pos, side) -> {
            ChiselTest.began(player, level, pos);
            return InteractionResult.PASS;
        });
        Platform.get().events().blockBroken((level, player, pos, state, entity) -> {
            ChiselTest.broke(player, level, pos, state);
            Furnace.broke2(level, player, pos, state);
        });
        ModItems.register();
        Watch.register();
        AimsAtBorya.register();
        Underground.underKey();
        Buildings.underKey();
        OtherWorld.underKey();
        Pickaxe.underKey();
        Platform.get().network().s2c(new Network.Type<>(MineWindow.class, MineWindow.ID, MineWindow::read));
        // Последним: на Forge 1.20.1 номер сообщения в канале — порядок объявления, старые номера не сдвигаются.
        SkillSync.register();
        // Forge 1.20.1 numbers messages in declaration order: new ones go last, so the old ones keep their index.
        Platform.get().network().s2c(TrackPayload.TYPE);
        Transcript.init();
        LOGGER.info("Протокол разговоров: {}", Transcript.file());
        Panel.start(Settings.get().panelOpen);
    }

    public static ResourceLocation id(String path) {
        return new ResourceLocation("mcfriend", path);
    }
}
