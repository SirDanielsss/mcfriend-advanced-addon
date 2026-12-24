package net.donila.friend.debug;

import com.mojang.brigadier.arguments.DoubleArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.UUID;
import java.util.Map.Entry;
import java.util.function.Function;
import java.util.zip.GZIPInputStream;
import net.donila.friend.platform.Platform;
import net.donila.friend.entity.ModEntities;
import net.donila.friend.entity.WalkerEntity;
import net.donila.friend.move.Move;







import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.blocks.BlockStateParser;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup.RegistryLookup;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageSources;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

public final class Replay {
    public static final String MARK = "mcfriend_povtor";
    static final java.nio.file.Path FOLDER = java.nio.file.Path.of(System.getProperty("mcfriend.replays", "Z:\\стенд-сервер\\отчёты\\повторы"));
    private static final int TO_TROUBLE = 400;
    private static final int PARTICLE_EVERY = 10;
    private static final int FLAGS = 50;
    private static Replay.Display go2;
    private static final int CHANNEL_REPLAY = 3;

    private Replay() {
    }

    private static Replay.Recording readIt(java.nio.file.Path file) throws IOException {
        Replay.Recording z2 = new Replay.Recording();
        RegistryLookup<net.minecraft.world.level.block.Block> registryRef = BuiltInRegistries.BLOCK.asLookup();

        for (String lines : Files.readAllLines(file, StandardCharsets.UTF_8)) {
            if (!lines.isEmpty() && !lines.startsWith("#")) {
                String[] ch = lines.split(" ");

                try {
                    int tick;
                    switch (ch[0]) {
                        case "поход":
                            z2.number = Integer.parseInt(ch[1]);
                            continue;
                        case "сид":
                            z2.sid = Long.parseLong(ch[1]);
                            continue;
                        case "цель":
                            z2.goals2 = new BlockPos(Integer.parseInt(ch[1]), Integer.parseInt(ch[2]), Integer.parseInt(ch[3]));
                            continue;
                        case "т":
                            tick = Integer.parseInt(ch[1]);
                            if (z2.first < 0) {
                                z2.first = tick;
                            }
                            break;
                        case "б":
                            z2.block2
                                .add(
                                    new Replay.Block(
                                        Integer.parseInt(ch[1]),
                                        new BlockPos(Integer.parseInt(ch[2]), Integer.parseInt(ch[3]), Integer.parseInt(ch[4])),
                                        BlockStateParser.parseForBlock(registryRef, ch[5], false).blockState(),
                                        BlockStateParser.parseForBlock(registryRef, ch[6], false).blockState()
                                    )
                                );
                            continue;
                        case "п":
                            List<BlockPos> whereTo = new ArrayList<>();
                            List<String> kind2 = new ArrayList<>();
                            if (!"-".equals(ch[3])) {
                                for (String move2 : ch[3].split(";")) {
                                    String[] toward = move2.split(",");
                                    whereTo.add(new BlockPos(Integer.parseInt(toward[0]), Integer.parseInt(toward[1]), Integer.parseInt(toward[2])));
                                    kind2.add(toward[3]);
                                }
                            }

                            z2.path.put(Integer.parseInt(ch[1]), new Replay.Path(whereTo, kind2));
                            continue;
                        case "р":
                            z2.hand.put(Integer.parseInt(ch[1]), ch[2]);
                            continue;
                        case "м":
                            z2.swing.add(Integer.parseInt(ch[1]));
                            continue;
                        case "у":
                            z2.hit2.put(Integer.parseInt(ch[1]), ch[2]);
                            continue;
                        case "мб":
                            z2.angry2
                                .computeIfAbsent(Integer.parseInt(ch[1]), tr -> new ArrayList<>())
                                .add(
                                    new Replay.Angry(
                                        Integer.parseInt(ch[2]),
                                        ch[3],
                                        Double.parseDouble(ch[4]),
                                        Double.parseDouble(ch[5]),
                                        Double.parseDouble(ch[6]),
                                        Float.parseFloat(ch[7]),
                                        Float.parseFloat(ch[8]),
                                        Float.parseFloat(ch[9]),
                                        "1".equals(ch[10]),
                                        ch[11]
                                    )
                                );
                            continue;
                        case "ты":
                            z2.you
                                .put(
                                    Integer.parseInt(ch[1]),
                                    new Replay.Player(
                                        Double.parseDouble(ch[2]), Double.parseDouble(ch[3]), Double.parseDouble(ch[4]), Float.parseFloat(ch[5]), "1".equals(ch[6])
                                    )
                                );
                            continue;
                        case "д":
                            z2.does.put(Integer.parseInt(ch[1]), ch.length > 2 ? ch[2].replace('_', ' ') : "");
                            continue;
                        case "с":
                            z2.word.put(Integer.parseInt(ch[1]), ch.length > 2 ? ch[2].replace('_', ' ') : "");
                            continue;
                        case "итог":
                            z2.result = ch[1].replace('_', ' ');
                            z2.whySo = ch[2].replace('_', ' ');
                        default:
                            continue;
                    }

                    while (!z2.frame.isEmpty() && z2.first + z2.frame.size() < tick) {
                        z2.frame.add(z2.frame.get(z2.frame.size() - 1));
                    }

                    z2.frame
                        .add(
                            new Replay.Frame(
                                Double.parseDouble(ch[2]),
                                Double.parseDouble(ch[3]),
                                Double.parseDouble(ch[4]),
                                Float.parseFloat(ch[5]),
                                Float.parseFloat(ch[6]),
                                Float.parseFloat(ch[7]),
                                Float.parseFloat(ch[8]),
                                Float.parseFloat(ch[9]),
                                Integer.parseInt(ch[10]),
                                ch[11],
                                Integer.parseInt(ch[12])
                            )
                        );
                } catch (RuntimeException | CommandSyntaxException poor) {
                    z2.bad++;
                }
            }
        }

        return z2;
    }

    public static String began2(ServerLevel world3, int number, ServerPlayer who2) {
        java.nio.file.Path file = FOLDER.resolve("поход-" + number + ".txt");
        if (!Files.exists(file)) {
            return "Нет записи " + file + ". Прогони походы на стенде.";
        }

        Replay.Recording z2;
        try {
            z2 = readIt(file);
        } catch (IOException trouble) {
            return "Запись не читается: " + trouble.getMessage();
        }

        if (z2.frame.isEmpty()) {
            return "В записи нет ни одного кадра.";
        }

        stop();
        go2 = new Replay.Display(z2, world3, who2 == null ? null : who2.getUUID());
        StringBuilder answer = new StringBuilder(
            String.format(
                Locale.ROOT, "Повтор похода %d: %s%s, %.0f с.", z2.number, z2.result, "-".equals(z2.whySo) ? "" : " (" + z2.whySo + ")", z2.frame.size() / 20.0
            )
        );
        java.nio.file.Path worldFile = FOLDER.resolve("поход-" + number + ".мир");
        if (Files.exists(worldFile)) {
            try {
                int changedValues = 0;

                for (Replay.Cell toward : around(worldFile)) {
                    BlockState was = world3.getBlockState(toward.where());
                    if (was != toward.how()) {
                        go2.stands.add(new Replay.Cell(toward.where(), was));
                        world3.setBlock(toward.where(), toward.how(), 50);
                        changedValues++;
                    }
                }

                answer.append(" Мир вокруг пути — как на стенде: поправлено блоков ").append(changedValues).append('.');
            } catch (IOException | RuntimeException | CommandSyntaxException trouble) {
                answer.append(" Мир вокруг пути не прочитался: ").append(trouble.getMessage()).append('.');
            }
        } else {
            answer.append(" Мира вокруг пути в записи нет — деревья и корни могут не совпасть.");
        }

        if (z2.sid != Long.MIN_VALUE && world3.getSeed() != z2.sid) {
            answer.append(" ВНИМАНИЕ: у этого мира сид ").append(world3.getSeed()).append(", а у записи ").append(z2.sid).append(" — рельеф не совпадёт.");
        }

        if (z2.bad > 0) {
            answer.append(" Строк не прочитано: ").append(z2.bad).append('.');
        }

        if (who2 != null) {
            Replay.Frame toward = z2.frame.get(0);
            who2.teleportTo(world3, toward.x() - 4.0, toward.y() + 3.0, toward.z(), -90.0F, 25.0F);
        }

        return answer.toString();
    }

    public static void stop() {
        Replay.Display p = go2;
        if (p != null) {
            go2 = null;
            appliedTo(p, Integer.MIN_VALUE, false);

            for (int i = p.stands.size() - 1; i >= 0; i--) {
                Replay.Cell toward = p.stands.get(i);
                p.world3.setBlock(toward.where(), toward.how(), 50);
            }

            if (p.actor != null && !p.actor.isRemoved()) {
                p.actor.discard();
            }

            p.doll.values().forEach(Entity::discard);
            p.doll.clear();
            if (p.you != null) {
                p.you.discard();
            }
        }
    }

    private static List<Replay.Cell> around(java.nio.file.Path file) throws IOException, CommandSyntaxException {
        RegistryLookup<net.minecraft.world.level.block.Block> registryRef = BuiltInRegistries.BLOCK.asLookup();
        List<BlockState> palette = new ArrayList<>();
        List<Replay.Cell> cell2 = new ArrayList<>();

        String lines;
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(new GZIPInputStream(Files.newInputStream(file)), StandardCharsets.UTF_8))) {
            while ((lines = reader.readLine()) != null) {
                String[] ch = lines.split(" ");
                if ("з".equals(ch[0])) {
                    palette.add(BlockStateParser.parseForBlock(registryRef, ch[2], false).blockState());
                } else if ("в".equals(ch[0])) {
                    cell2.add(
                        new Replay.Cell(
                            new BlockPos(Integer.parseInt(ch[1]), Integer.parseInt(ch[2]), Integer.parseInt(ch[3])), palette.get(Integer.parseInt(ch[4]))
                        )
                    );
                }
            }
        }

        return cell2;
    }

    public static Entity actor() {
        Replay.Display p = go2;
        return p == null ? null : p.actor;
    }

    public static int tickShow() {
        Replay.Display p = go2;
        return p != null && p.actor != null ? p.tick() : -1;
    }

    private static void tick(MinecraftServer server) {
        Replay.Display p = go2;
        if (p != null) {
            p.tick2++;
            if (p.actor == null || p.actor.isRemoved()) {
                p.actor = null;
                Replay.Frame toward = p.frame();
                if (!p.world3.isPositionEntityTicking(BlockPos.containing(toward.x(), toward.y(), toward.z()))) {
                    return;
                }

                woundActor(p);
                appliedTo(p, p.tick(), false);
                p.show = p.tick();
            }

            if (!p.pause) {
                p.position = Math.min(p.all2(), p.position + p.speed);
            }

            int now2 = p.tick();
            appliedTo(p, now2, true);

            for (int tr = p.show + 1; tr <= now2; tr++) {
                if (p.recording.swing.contains(tr)) {
                    p.actor.swing(InteractionHand.MAIN_HAND);
                }

                String than = p.recording.hit2.get(tr);
                if (than != null) {
                    p.world3.broadcastDamageEvent(p.actor, hit(p.actor, than));
                }

                String willSay = p.recording.word.get(tr);
                if (willSay != null) {
                    say2(p, "Боря: «" + willSay + "»");
                }
            }

            p.show = Math.max(p.show, now2);
            hand(p, false);
            setDown2(p);
            around(p);
            boolean end = p.position >= p.all2();
            if (end && "погиб".equals(p.recording.result) && !p.died) {
                p.world3.broadcastEntityEvent(p.actor, (byte)3);
                p.died = true;
            }

            if (end && !p.willSayEnd) {
                p.willSayEnd = true;
                say2(
                    p,
                    "Конец записи: "
                        + p.recording.result
                        + ("-".equals(p.recording.whySo) ? "" : " (" + p.recording.whySo + ")")
                        + ". Назад — /replay trouble или /replay tick N, убрать — /replay stop."
                );
            }

            label(p);
        }
    }

    private static void woundActor(Replay.Display p) {
        WalkerEntity actor = (WalkerEntity)ModEntities.WALKER.create(p.world3);
        if (actor != null) {
            actor.addTag("mcfriend_povtor");
            actor.setNoAi(true);
            actor.setNoGravity(true);
            actor.setInvulnerable(true);
            Replay.Frame toward = p.frame();
            actor.moveTo(toward.x(), toward.y(), toward.z(), toward.turns(), toward.tilt());
            actor.setYHeadRot(toward.head());
            actor.setYBodyRot(toward.body());
            p.actor = actor;
            p.died = false;
            p.label2 = "";
            hand(p, true);
            p.world3.addFreshEntity(actor);
        }
    }

    private static void setDown2(Replay.Display p) {
        List<Replay.Frame> frame = p.recording.frame;
        int i = Mth.clamp((int)Math.floor(p.position), 0, frame.size() - 1);
        int j = Math.min(i + 1, frame.size() - 1);
        float share2 = (float)(p.position - Math.floor(p.position));
        Replay.Frame a = frame.get(i);
        Replay.Frame b = frame.get(j);
        p.actor.setPos(Mth.lerp(share2, a.x(), b.x()), Mth.lerp(share2, a.y(), b.y()), Mth.lerp(share2, a.z(), b.z()));
        p.actor.setYRot(Mth.rotLerp(share2, a.turns(), b.turns()));
        p.actor.setYBodyRot(Mth.rotLerp(share2, a.body(), b.body()));
        p.actor.setYHeadRot(Mth.rotLerp(share2, a.head(), b.head()));
        p.actor.setXRot(Mth.lerp(share2, a.tilt(), b.tilt()));
        p.actor.setDeltaMovement(Vec3.ZERO);
    }

    private static void around(Replay.Display p) {
        Set<Integer> exists = new HashSet<>();

        for (Replay.Angry z2 : p.recording.angry2.getOrDefault(p.tick(), List.of())) {
            Mob doll = p.doll.get(z2.id());
            if (doll == null || doll.isRemoved()) {
                doll = woundDoll(p, z2);
            }

            if (doll != null) {
                exists.add(z2.id());
                doll.setPos(z2.x(), z2.y(), z2.z());
                doll.setYRot(z2.turns());
                doll.setYBodyRot(z2.body());
                doll.setYHeadRot(z2.head());
                doll.setDeltaMovement(Vec3.ZERO);
            }
        }

        p.doll.entrySet().removeIf(e -> {
            if (exists.contains(e.getKey())) {
                return false;
            }

            e.getValue().discard();
            return true;
        });
        Replay.Player you = p.recording.you.get(p.tick());
        if (you != null) {
            if (p.you == null || p.you.isRemoved()) {
                ArmorStand stand = (ArmorStand)EntityType.ARMOR_STAND.create(p.world3);
                if (stand == null) {
                    return;
                }

                stand.addTag("mcfriend_povtor");
                stand.setNoGravity(true);
                stand.setInvulnerable(true);
                stand.moveTo(you.x(), you.y(), you.z(), you.turns(), 0.0F);
                p.you = stand;
                p.world3.addFreshEntity(stand);
            }

            p.you.setPos(you.x(), you.y(), you.z());
            p.you.setYRot(you.turns());
            p.you.setCustomName(p.label ? Component.literal(you.observer() ? "ТЫ (наблюдатель)" : "ТЫ") : null);
            p.you.setCustomNameVisible(p.label);
        }
    }

    private static Mob woundDoll(Replay.Display p, Replay.Angry z2) {
        if (EntityType.byString(z2.type()).map(tr -> tr.create(p.world3)).orElse(null) instanceof Mob doll) {
            doll.addTag("mcfriend_povtor");
            doll.setNoAi(true);
            doll.setNoGravity(true);
            doll.setInvulnerable(true);
            doll.setSilent(true);
            doll.setBaby(z2.kids());
            doll.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack((ItemLike)BuiltInRegistries.ITEM.get(ResourceLocation.parse(z2.hand()))));
            doll.moveTo(z2.x(), z2.y(), z2.z(), z2.turns(), 0.0F);
            p.doll.put(z2.id(), doll);
            p.world3.addFreshEntity(doll);
            return doll;
        } else {
            return null;
        }
    }

    private static void appliedTo(Replay.Display p, int tick, boolean liveView) {
        List<Replay.Block> block2 = p.recording.block2;

        while (p.applied < block2.size() && block2.get(p.applied).tick() <= tick) {
            Replay.Block b = block2.get(p.applied++);
            p.world3.setBlock(b.where(), b.became(), 50);
            if (liveView) {
                effect(p.world3, b);
            }
        }

        while (p.applied > 0 && block2.get(p.applied - 1).tick() > tick) {
            Replay.Block b = block2.get(--p.applied);
            p.world3.setBlock(b.where(), b.was(), 50);
        }
    }

    private static boolean empty(BlockState block) {
        return block.isAir() || block.getBlock() instanceof LiquidBlock;
    }

    private static void effect(ServerLevel world3, Replay.Block b) {
        if (!empty(b.was()) && empty(b.became())) {
            world3.levelEvent(2001, b.where(), net.minecraft.world.level.block.Block.getId(b.was()));
        } else if (empty(b.was()) && !empty(b.became())) {
            SoundType sound = b.became().getSoundType();
            world3.playSound(null, b.where(), sound.getPlaceSound(), SoundSource.BLOCKS, (sound.getVolume() + 1.0F) / 2.0F, sound.getPitch() * 0.8F);
        }
    }

    private static void hand(Replay.Display p, boolean always) {
        Entry<Integer, String> was = p.recording.hand.floorEntry(p.tick());
        String must = was == null ? "minecraft:air" : was.getValue();
        String now2 = BuiltInRegistries.ITEM.getKey(p.actor.getMainHandItem().getItem()).toString();
        if (always || !now2.equals(must)) {
            p.actor.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack((ItemLike)BuiltInRegistries.ITEM.get(ResourceLocation.parse(must))));
        }
    }

    private static DamageSource hit(Entity whomDat, String than) {
        DamageSources sources = whomDat.damageSources();

        return switch (than) {
            case "drown" -> sources.drown();
            case "inWall" -> sources.inWall();
            case "lava" -> sources.lava();
            case "inFire" -> sources.inFire();
            case "onFire" -> sources.onFire();
            case "fall" -> sources.fall();
            default -> sources.generic();
        };
    }

    private static void cross(Replay.Display p, int tick) {
        p.position = Mth.clamp(tick - p.recording.first, 0, p.all2());
        p.willSayEnd = false;
        if (p.died && p.actor != null) {
            p.actor.discard();
            p.actor = null;
        }

        if (p.actor != null) {
            appliedTo(p, p.tick(), false);
            hand(p, true);
            setDown2(p);
        }

        p.show = p.tick();
    }

    private static void label(Replay.Display p) {
        Replay.Frame toward = p.frame();
        int bubbles = Mth.clamp((int)Math.ceil(toward.air() / 30.0), 0, 10);
        Entry<Integer, String> task2 = p.recording.does.floorEntry(p.tick());
        String label2 = (task2 == null ? "" : task2.getValue() + " · ") + move2(p, toward) + " · воздух " + bubbles + "/10 · хп " + Math.round(toward.hp());
        if (p.label) {
            if (!label2.equals(p.label2)) {
                p.actor.setCustomName(Component.literal(label2));
            }

            p.actor.setCustomNameVisible(true);
            p.label2 = label2;
        } else if (!p.label2.isEmpty()) {
            p.actor.setCustomName(null);
            p.actor.setCustomNameVisible(false);
            p.label2 = "";
        }

        ServerPlayer who2 = player(p);
        if (who2 != null) {
            if (p.tick2 % 4L == 0L) {
                who2.displayClientMessage(
                    Component.literal(
                        String.format(
                            Locale.ROOT,
                            "повтор %d · %.1f с из %.1f · ×%s%s · %s",
                            p.recording.number,
                            p.position / 20.0,
                            p.all2() / 20.0,
                            speed(p.speed),
                            p.pause ? " · пауза" : "",
                            label2
                        )
                    ),
                    true
                );
            }

            if (p.tick2 % 10L == 0L) {
                line(p, who2, toward);
            }
        }
    }

    private static void line(Replay.Display p, ServerPlayer who2, Replay.Frame toward) {
        Entry<Integer, Replay.Path> e = p.recording.path.floorEntry(p.tick());
        List<BlockPos> step = new ArrayList<>();
        List<Integer> kind2 = new ArrayList<>();
        int step2 = -1;
        if (p.label && e != null && !e.getValue().whereTo().isEmpty()) {
            Replay.Path path = e.getValue();
            step.add(p.actor.blockPosition());
            step.addAll(path.whereTo());

            for (String kind : path.kind2()) {
                int number = 0;

                try {
                    number = Move.Kind.valueOf(kind).ordinal();
                } catch (IllegalArgumentException var12) {
                }

                kind2.add(number);
            }

            step2 = Math.max(0, toward.step2());
        }

        Platform.get().sendToPlayer(who2, new RouteReport(p.actor.getId(), step, kind2, step2, p.label ? p.recording.goals2 : null, 3));
        if (p.label) {
            for (int h = 0; h < 4; h++) {
                p.world3
                    .sendParticles(
                        who2,
                        new DustParticleOptions(new Vector3f(0.6F, 0.3F, 1.0F), 2.0F),
                        true,
                        p.recording.goals2.getX() + 0.5,
                        p.recording.goals2.getY() + 0.5 + h,
                        p.recording.goals2.getZ() + 0.5,
                        2,
                        0.1,
                        0.1,
                        0.1,
                        0.0
                    );
            }
        }
    }

    private static String move2(Replay.Display p, Replay.Frame toward) {
        Entry<Integer, Replay.Path> path = p.recording.path.floorEntry(p.tick());
        String move2 = path != null && toward.step2() < path.getValue().kind2().size() ? word(path.getValue().kind2().get(toward.step2())) : "стоит";
        return toward.flags().contains("d") ? move2 + " · думает" : move2;
    }

    private static String word(String kind) {
        return switch (kind) {
            case "WALK" -> "шаг";
            case "DIAGONAL" -> "наискось";
            case "ASCEND" -> "вверх";
            case "DESCEND" -> "вниз";
            case "JUMP" -> "прыжок";
            case "DROP" -> "сход";
            case "DIG" -> "копает";
            case "DOOR" -> "дверь";
            case "SWIM" -> "плывёт";
            case "LADDER" -> "лестница";
            case "BRIDGE" -> "мост";
            case "PILLAR" -> "столб";
            default -> kind;
        };
    }

    private static String speed(double speed) {
        return speed == Math.rint(speed) ? String.valueOf((int)speed) : String.format(Locale.ROOT, "%.2f", speed).replaceAll("0+$", "");
    }

    private static ServerPlayer player(Replay.Display p) {
        return p.who2 == null ? null : p.world3.getServer().getPlayerList().getPlayer(p.who2);
    }

    private static void say2(Replay.Display p, String text) {
        ServerPlayer who2 = player(p);
        if (who2 != null) {
            who2.sendSystemMessage(Component.literal(text));
        }
    }

    public static void register() {
        if (Platform.get().isDevelopment()) {
            Platform.get().events().registerCommands(
                    (dispatcher, registry, environment) -> dispatcher.register(
                        (LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)Commands.literal(
                                                                "replay"
                                                            )
                                                            .requires(who2 -> who2.hasPermission(2)))
                                                        .executes(c -> list2((CommandSourceStack)c.getSource())))
                                                    .then(
                                                        Commands.argument("number", IntegerArgumentType.integer(1))
                                                            .executes(c -> start((CommandSourceStack)c.getSource(), IntegerArgumentType.getInteger(c, "number")))
                                                    ))
                                                .then(Commands.literal("pause").executes(c -> withShow((CommandSourceStack)c.getSource(), p -> {
                                                    p.pause = !p.pause;
                                                    return p.pause ? "Пауза. Ещё раз /replay pause — дальше." : "Дальше.";
                                                }))))
                                            .then(
                                                Commands.literal("speed")
                                                    .then(
                                                        Commands.argument("factor", DoubleArgumentType.doubleArg(0.05, 4.0))
                                                            .executes(c -> withShow((CommandSourceStack)c.getSource(), p -> {
                                                                p.speed = DoubleArgumentType.getDouble(c, "factor");
                                                                return "Скорость ×" + speed(p.speed) + ".";
                                                            }))
                                                    )
                                            ))
                                        .then(Commands.literal("trouble").executes(c -> withShow((CommandSourceStack)c.getSource(), p -> {
                                            cross(p, p.recording.last() - 400);
                                            p.pause = false;
                                            return "За 20 секунд до конца записи.";
                                        }))))
                                    .then(
                                        Commands.literal("tick")
                                            .then(
                                                Commands.argument("n", IntegerArgumentType.integer(0))
                                                    .executes(c -> withShow((CommandSourceStack)c.getSource(), p -> {
                                                        cross(p, IntegerArgumentType.getInteger(c, "n"));
                                                        return "Тик " + p.tick() + " из " + p.recording.last() + ".";
                                                    }))
                                            )
                                    ))
                                .then(Commands.literal("labels").executes(c -> withShow((CommandSourceStack)c.getSource(), p -> {
                                    p.label = !p.label;
                                    return p.label ? "Надписи и путь включены." : "Надписи и путь выключены — можно снимать.";
                                }))))
                            .then(Commands.literal("stop").executes(c -> {
                                boolean wasThere = go2 != null;
                                stop();
                                ((CommandSourceStack)c.getSource())
                                    .sendSuccess(() -> Component.literal(wasThere ? "Повтор убран, блоки вернул как было." : "Повтора нет."), false);
                                return 1;
                            }))
                    )
                );
            Platform.get().events().serverTickEnd(Replay::tick);
            Platform.get().events().serverStopping(server -> stop());
            Platform.get().events().entityLoad(
                    (entity, world3) -> {
                        Replay.Display p = go2;
                        if (entity.getTags().contains("mcfriend_povtor")
                            && (p == null || p.actor != entity && p.you != entity && !p.doll.containsValue(entity))) {
                            entity.discard();
                        }
                    }
                );
        }
    }

    private static int start(CommandSourceStack who2, int number) {
        String answer = began2(who2.getServer().overworld(), number, who2.getPlayer());
        who2.sendSuccess(() -> Component.literal(answer), false);
        return 1;
    }

    private static int withShow(CommandSourceStack who2, Function<Replay.Display, String> what) {
        Replay.Display p = go2;
        if (p == null) {
            who2.sendFailure(Component.literal("Повтора нет. Начать: /replay <number>."));
            return 0;
        } else {
            String answer = what.apply(p);
            who2.sendSuccess(() -> Component.literal(answer), false);
            return 1;
        }
    }

    private static int list2(CommandSourceStack who2) {
        TreeMap<Integer, String> all = new TreeMap<>();

        try (DirectoryStream<java.nio.file.Path> files = Files.newDirectoryStream(FOLDER, "поход-*.txt")) {
            for (java.nio.file.Path file : files) {
                String name = file.getFileName().toString();
                int number = Integer.parseInt(name.substring("поход-".length(), name.length() - ".txt".length()));
                String result = "не дописан";

                for (String lines : Files.readAllLines(file, StandardCharsets.UTF_8)) {
                    if (lines.startsWith("итог ")) {
                        String[] ch = lines.split(" ");
                        result = ch[1].replace('_', ' ')
                            + ("-".equals(ch[2]) ? "" : " (" + ch[2].replace('_', ' ') + ")")
                            + String.format(Locale.ROOT, ", %.0f с", Integer.parseInt(ch[3]) / 20.0);
                    }
                }

                all.put(number, result);
            }
        } catch (IOException | RuntimeException trouble) {
            who2.sendFailure(Component.literal("Записи не читаются: " + FOLDER + " — " + trouble.getMessage()));
            return 0;
        }

        if (all.isEmpty()) {
            who2.sendFailure(Component.literal("Записей нет в " + FOLDER + ". Прогони походы на стенде."));
            return 0;
        }

        StringBuilder text = new StringBuilder("Записи походов:");

        for (Entry<Integer, String> one : all.entrySet()) {
            text.append("\n  ").append(one.getKey()).append(" — ").append(one.getValue());
        }

        text.append("\nПоказать: /replay <number>.");
        who2.sendSuccess(() -> Component.literal(text.toString()), false);
        return 1;
    }

    private record Block(int tick, BlockPos where, BlockState was, BlockState became) {
    }

    private static final class Recording {
        int number;
        long sid = Long.MIN_VALUE;
        BlockPos goals2 = BlockPos.ZERO;
        String result = "?";
        String whySo = "-";
        int first = -1;
        int bad;
        final List<Replay.Frame> frame = new ArrayList<>();
        final List<Replay.Block> block2 = new ArrayList<>();
        final TreeMap<Integer, Replay.Path> path = new TreeMap<>();
        final TreeMap<Integer, String> hand = new TreeMap<>();
        final Set<Integer> swing = new HashSet<>();
        final TreeMap<Integer, String> hit2 = new TreeMap<>();
        final Map<Integer, List<Replay.Angry>> angry2 = new HashMap<>();
        final Map<Integer, Replay.Player> you = new HashMap<>();
        final TreeMap<Integer, String> does = new TreeMap<>();
        final Map<Integer, String> word = new HashMap<>();

        int last() {
            return this.first + this.frame.size() - 1;
        }
    }

    private record Angry(int id, String type, double x, double y, double z, float turns, float body, float head, boolean kids, String hand) {
    }

    private record Player(double x, double y, double z, float turns, boolean observer) {
    }

    private record Frame(double x, double y, double z, float turns, float body, float head, float tilt, float hp, int air, String flags, int step2) {
    }

    private record Cell(BlockPos where, BlockState how) {
    }

    private static final class Display {
        final Replay.Recording recording;
        final ServerLevel world3;
        final UUID who2;
        WalkerEntity actor;
        final Map<Integer, Mob> doll = new HashMap<>();
        ArmorStand you;
        double position;
        int applied;
        final List<Replay.Cell> stands = new ArrayList<>();
        int show;
        double speed = 1.0;
        boolean pause;
        boolean label = true;
        boolean died;
        boolean willSayEnd;
        String label2 = "";
        long tick2;

        Display(Replay.Recording recording, ServerLevel world3, UUID who2) {
            this.recording = recording;
            this.world3 = world3;
            this.who2 = who2;
            this.show = recording.first;
        }

        int tick() {
            return this.recording.first + (int)Math.floor(this.position);
        }

        int all2() {
            return this.recording.frame.size() - 1;
        }

        Replay.Frame frame() {
            return this.recording.frame.get(Mth.clamp((int)Math.floor(this.position), 0, this.all2()));
        }
    }

    private record Path(List<BlockPos> whereTo, List<String> kind2) {
    }
}
