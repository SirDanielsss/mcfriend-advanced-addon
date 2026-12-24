package net.donila.friend.debug;

import java.util.Collection;
import java.util.List;
import java.util.stream.Stream;
import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.Heightmap.Types;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public final class FoodCheck {
    private static final int SMALL = 3;
    private static final int BIG = 6;
    static final List<Check.Entry> P_4 = List.of(
        new Check.Entry(
            "Еда: ты забрал его добычу",
            "Он голоден, корова стоит вплотную к тебе. Он её ударит, и она побежит: держись рядом с ней. Убил: сразу встань на мясо, чтобы подобрать его первым. Он попросит мясо назад: нажми R, «Нет». Потом R, «Попросить», «Найди еды». Потом открой колесо ещё раз и зайди в «Попросить».",
            "Мясо у тебя: сразу «это мой ужин!» или похожее. Хвастовства вроде «ха! быстрее надо было бегать.» нет. После «Нет» бурчит и злится. «Найди еды» первый раз: отказ вслух, про добычу. Второй раз кнопка серая: «Боря злится».",
            with -> HungerCheck.hunger(with, 4.0, b -> {
                GiftsCheck.sack(b);
                cow(b, 2, 0);
            })
        ),
        new Check.Entry(
            "Еда: вернул добычу вместе с кожей",
            "Он голоден, корова стоит вплотную к тебе, у тебя в руке кусок кожи. Он её ударит, и она побежит: держись рядом с ней. Убил: сразу встань на мясо, чтобы подобрать его первым. Он попросит мясо назад: кинь ему кожу и сразу за ней мясо, без паузы (Q на коже, потом Q на мясе).",
            "Мясо засчитал: «спасибо! без обид.» или похожее, и ест его. Кожу молча оставил себе: «не съедобная» не говорит и обратно не кидает. «это моё мясо!» второй раз не говорит.",
            with -> HungerCheck.hunger(with, 4.0, b -> {
                GiftsCheck.sack(b);
                cow(b, 2, 0);
                inHand(with, new ItemStack(Items.LEATHER));
            })
        )
    );
    static final List<Check.Entry> P_5 = List.of(
        new Check.Entry(
            "Еда: рубит, проголодался, поел, доделывает",
            "У Бори каменный топор, перед тобой деревья. Нажми R, «Попросить», «Добудь дерева». Когда он нарубит пару брёвен, сцена сделает его очень голодным и пустит рядом двух коров.",
            "Бросает рубить, идёт к коровам, добывает и ест. Поев, возвращается к деревьям и рубит дальше, а потом несёт брёвна тебе.",
            with -> with.tree(Check.NEARBY).tree(Check.NEARBY_NEIGHBOR).gettingUp(Check.NEARBY).acrossPrep(1, b -> {
                GiftsCheck.skill(5);
                GiftsCheck.sack(b, new ItemStack(Items.STONE_AXE));
                HungerCheck.satiety(b, 8.0);
                b.addTag("голод_без_жребия");
                HungerCheck.withoutBeast(b);
            }).whenName(b -> log(b) >= 2, b -> {
                HungerCheck.satiety(b, 2.8);
                cowNearby(b, 10, 0);
                cowNearby(b, 10, 3);
                McFriend.LOGGER.info("ПРОВЕРКА | нарубил {} — голоден, две коровы рядом", log(b));
            })
        )
    );
    static final List<Check.Entry> P_6 = List.of(
        new Check.Entry(
            "Еда: Найди еды, корова в воде",
            "Он сыт. Ближняя корова посреди пруда, ещё четыре пасутся на суше дальше. Нажми R, «Попросить», «Найди еды». Стой и смотри.",
            "Идёт к корове в пруду, встаёт на берегу и пару секунд смотрит на неё. Не достать: фраза про корову в воде, и идёт к коровам на суше. Добывает их и приносит мясо тебе. У воды не стоит по 20 секунд и не говорит «убежал!».",
            with -> HungerCheck.hunger(with, 8.0, b -> {
                GiftsCheck.sack(b);
                pond(b);
                cowIntoPond(b, 0);
                cow(b, -14, 6);
                cow(b, -16, 0);
                cow(b, -18, 4);
                cow(b, -13, 10);
            })
        )
    );
    static final List<Check.Entry> P_7 = List.of(
        new Check.Entry(
            "Еда: дал яблоко вместо еды",
            "Он голоден, еды нет нигде. У тебя в ячейке золотое яблоко, в следующей хлеб. Он попросит еду: брось ему яблоко (Q). Когда он договорит, переключись на хлеб и брось хлеб.",
            "За яблоко: благодарит, бережёт его на крайний случай и в той же фразе просит обычной еды. Ждёт. За хлеб: спасибо, ест хлеб. Яблоко осталось у него в инвентаре.",
            with -> HungerCheck.hunger(with, 4.0, b -> {
                b.addTag("голод_без_обхода");
                GiftsCheck.sack(b);
                inHand(with, new ItemStack(Items.GOLDEN_APPLE), new ItemStack(Items.BREAD, 2));
            })
        )
    );
    static final List<Check.Entry> P_8 = List.of(
        new Check.Entry(
            "Еда: корова далеко в воде",
            "Он голоден, еды нет. Единственная корова посреди большого пруда, с берега её не достать. Стой и смотри.",
            "Подходит к берегу и пару секунд смотрит на корову. Говорит про корову в воде и бросает её. Других зверей нет: идёт к тебе и просит еду.",
            with -> HungerCheck.hunger(with, 4.0, b -> {
                b.addTag("голод_без_обхода");
                GiftsCheck.sack(b);
                pond(b);
                cowIntoPond(b, 0);
            })
        ),
        new Check.Entry(
            "Еда: мясо в воде",
            "Он голоден, еды нет. Большой пруд, корова стоит в воде у самого берега, на мелком месте, её можно ударить с берега. Стой и смотри.",
            "Бьёт корову с берега. Мясо отплывает на середину пруда, до любого берега больше 4 блоков: к нему не летит. В воду не лезет: через 5 секунд говорит про мясо в воде и бросает его.",
            with -> HungerCheck.hunger(with, 4.0, b -> {
                b.addTag("голод_без_обхода");
                GiftsCheck.sack(b);
                pond(b, 6);
                Animal cow = cowOnPrepShoal(b, 6);
                Check.wait2(who2 -> cow != null && !cow.isAlive(), who2 -> sailOff(who2, cow.position(), 0.18, 60));
            })
        ),
        new Check.Entry(
            "Еда: мясо в воде у берега",
            "Он голоден, еды нет. Корова стоит в воде у самого берега, на мелком месте. Убита: мясо отплывает от берега на пару блоков. Стой и смотри.",
            "Бьёт корову с берега. Мясо на воде в паре блоков от него само прилетает к нему, как когда он поднимает с земли, и он его ест. В воду не лезет, про мясо в воде не говорит.",
            with -> HungerCheck.hunger(with, 4.0, b -> {
                b.addTag("голод_без_обхода");
                GiftsCheck.sack(b);
                pond(b, 3);
                Animal cow = cowOnPrepShoal(b, 3);
                Check.wait2(who2 -> cow != null && !cow.isAlive(), who2 -> sailOff(who2, cow.position(), 0.04, 0));
            })
        )
    );
    static final List<Check.Entry> P_9 = List.of(
        new Check.Entry(
            "Еда: Найди еды в дождь",
            "Идёт дождь, Боря сыт. Нажми R, «Попросить», «Найди еды». Потом открой колесо ещё раз и зайди в «Попросить». Через 30 секунд дождь кончится: открой колесо снова.",
            "Отказывается: в дождь не пойдёт, с прищуром и ворча. Сам потом за едой не идёт. В дождь кнопка серая: «Идёт дождь». Дождь кончился: кнопка снова обычная.",
            with -> HungerCheck.hunger(with, 8.0, b -> {
                GiftsCheck.sack(b);
                cow(b, -10, 2);
                cow(b, -12, -4);
                rain(b, true);
                Check.acrossPrep(600, who2 -> rain(who2, false));
            })
        ),
        new Check.Entry(
            "Еда: Найди еды, уже ищет",
            "Он сыт, вокруг коровы. Нажми R, «Попросить», «Найди еды». Пока он охотится, открой колесо ещё раз и зайди в «Попросить».",
            "Пока он ищет еду, «Найди еды» серая: «Боря и так уже это делает». Принёс мясо: кнопка снова обычная.",
            with -> HungerCheck.hunger(with, 8.0, b -> {
                GiftsCheck.sack(b);
                cow(b, -10, 2);
                cow(b, -12, -4);
                cow(b, -14, 6);
                cow(b, -16, 0);
                cow(b, -18, 4);
            })
        )
    );
    static final List<Check.Entry> P_10 = List.of(
        new Check.Entry(
            "Еда: дашь откусить, ты дал",
            "Он чуть голоден, своей еды нет. У тебя жареная свинина. Съешь кусок рядом с ним (держи ПКМ). Когда он попросит кусочек, брось ему свинину (Q), глядя на него.",
            "Просит кусочек. Кинул: сразу ест его и говорит спасибо, хотя свинина целиком в его полоску сытости не влезает.",
            with -> HungerCheck.hunger(with, 6.5, b -> {
                GiftsCheck.sack(b);
                inHand(with, new ItemStack(Items.COOKED_PORKCHOP, 4));
                hungerYou(with);
            })
        )
    );
    static final List<Check.Entry> P_11 = List.of(
        new Check.Entry(
            "Еда: смотрит, как ты ешь",
            "Он чуть голоден, своей еды нет, он в 6 блоках от тебя. Съешь хлеб: держи ПКМ, пока не доешь, и сразу второй.",
            "Подходит к тебе и смотрит на тебя всё время, пока ты жуёшь: не отворачивается, не смотрит через плечо и под ноги. Просит кусочек.",
            with -> HungerCheck.hunger(with, 6.0, b -> {
                GiftsCheck.sack(b);
                inHand(with, new ItemStack(Items.BREAD, 3));
                hungerYou(with);
                b.teleportTo(b.getX() - 3.0, b.level().getHeight(Types.MOTION_BLOCKING_NO_LEAVES, b.getBlockX() - 3, b.getBlockZ()), b.getZ());
            })
        )
    );
    static final List<Check.Entry> P_14 = List.of(
        new Check.Entry(
            "Еда: своя еда есть, ты ешь",
            "Он чуть голоден, у него в инвентаре 5 жареных говяжьих стейков. Съешь хлеб рядом с ним (держи ПКМ).",
            "Кусочек не просит и к тебе не подходит: своя еда есть. Глянет на звук и всё.",
            with -> HungerCheck.hunger(with, 6.5, b -> {
                GiftsCheck.sack(b, new ItemStack(Items.COOKED_BEEF, 5));
                inHand(with, new ItemStack(Items.BREAD, 3));
                hungerYou(with);
            })
        )
    );
    static final List<Check.Entry> P_18 = List.of(
        new Check.Entry(
            "Еда без просьбы: еды мало",
            "Он сыт и еду не просит, еды у него нет. У тебя жареная баранина. Брось её Боре (Q), глядя на него.",
            "Поднимает и говорит спасибо, например «спасибо! пригодится.».",
            with -> HungerCheck.hunger(with, 9.5, b -> {
                GiftsCheck.sack(b);
                inHand(with, new ItemStack(Items.COOKED_MUTTON, 3));
            })
        ),
        new Check.Entry(
            "Еда без просьбы: еды полно",
            "Он сыт, у него в инвентаре 16 жареных стейков. У тебя хлеб. Брось его Боре (Q), глядя на него.",
            "Поднимает, спасибо не говорит, а говорит, что еды у него и так полно.",
            with -> HungerCheck.hunger(with, 9.5, b -> {
                GiftsCheck.sack(b, new ItemStack(Items.COOKED_BEEF, 16));
                inHand(with, new ItemStack(Items.BREAD, 2));
            })
        ),
        new Check.Entry(
            "Еда без просьбы: между",
            "Он сыт, у него в инвентаре 4 жареных стейка. У тебя хлеб. Брось его Боре (Q), глядя на него.",
            "Поднимает молча: еды у него не мало и не полно.",
            with -> HungerCheck.hunger(with, 9.5, b -> {
                GiftsCheck.sack(b, new ItemStack(Items.COOKED_BEEF, 4));
                inHand(with, new ItemStack(Items.BREAD, 2));
            })
        )
    );
    static final List<Check.Entry> P_24 = List.of(
        new Check.Entry(
            "Еда: молчишь на просьбу",
            "Он голоден, еды нет нигде. Он попросит еду: ничего не делай и колесо не открывай. Жди минуту.",
            "Попросил. Через 10 секунд напоминает: «дай пожалуйста еды чувак» или похожее. Ещё через 30 секунд: «ну ладно...».",
            with -> HungerCheck.hunger(with, 4.0, b -> {
                b.addTag("голод_без_обхода");
                GiftsCheck.sack(b);
            })
        )
    );
    static final List<Check.Entry> P_25 = List.of(
        new Check.Entry(
            "Еда: алмазный топор, Найди еды",
            "У Бори алмазный топор, навык топоров открыт. Открой колесо (R) и зайди в «Попросить».",
            "В «Попросить» есть «Найди еды», и «Добудь дерева» со своими 16, 32, 64. Раньше с таким топором «Найди еды» не было.",
            with -> HungerCheck.hunger(with, 8.0, b -> {
                GiftsCheck.skill(5);
                GiftsCheck.sack(b, new ItemStack(Items.DIAMOND_AXE));
            })
        )
    );
    static final List<Check.Entry> ITEM = Stream.of(P_4, P_5, P_6, P_7, P_8, P_9, P_10, P_11, P_14, P_18, P_24, P_25).flatMap(Collection::stream).toList();

    private FoodCheck() {
    }

    private static Animal cow(BoryaEntity b, int dx, int dz) {
        ServerLevel world3 = (ServerLevel)b.level();
        int x = b.getBlockX() + dx;
        int z = b.getBlockZ() + dz;
        int y = world3.getHeight(Types.MOTION_BLOCKING_NO_LEAVES, x, z);
        return (Animal)EntityType.COW.spawn(world3, new BlockPos(x, y, z), MobSpawnType.COMMAND);
    }

    private static void cowNearby(BoryaEntity b, int far, int shift) {
        ServerLevel world3 = (ServerLevel)b.level();

        for (int i = 0; i < 8; i++) {
            double corner2 = (i + shift) * Math.PI / 4.0;
            int x = (int)Math.floor(b.getX() + Math.cos(corner2) * far);
            int z = (int)Math.floor(b.getZ() + Math.sin(corner2) * far);
            int y = world3.getHeight(Types.MOTION_BLOCKING_NO_LEAVES, x, z);
            BlockPos where = new BlockPos(x, y, z);
            if (world3.getFluidState(where).isEmpty() && world3.getFluidState(where.below()).isEmpty() && Math.abs(y - b.getY()) <= 4.0) {
                EntityType.COW.spawn(world3, where, MobSpawnType.COMMAND);
                return;
            }
        }
    }

    private static void pond(BoryaEntity b) {
        pond(b, 3);
    }

    private static void pond(BoryaEntity b, int floorLevel) {
        ServerLevel world3 = (ServerLevel)b.level();
        int x0 = pondX(b);
        int z0 = b.getBlockZ();
        int y = b.getBlockY();

        for (int dx = -floorLevel - 2; dx <= floorLevel + 2; dx++) {
            for (int dz = -floorLevel - 2; dz <= floorLevel + 2; dz++) {
                boolean water = Math.abs(dx) <= floorLevel && Math.abs(dz) <= floorLevel;

                for (int h = -3; h <= 6; h++) {
                    BlockPos where = new BlockPos(x0 + dx, y + h, z0 + dz);
                    world3.setBlock(
                        where, (h >= 0 ? Blocks.AIR : (water && h >= -2 ? Blocks.WATER : (h == -1 ? Blocks.GRASS_BLOCK : Blocks.DIRT))).defaultBlockState(), 2
                    );
                }
            }
        }
    }

    private static int pondX(BoryaEntity b) {
        return b.getBlockX() - 7;
    }

    private static Animal cowIntoPond(BoryaEntity b, int offFromEdge) {
        return standsInWater(b, new BlockPos(pondX(b) + offFromEdge, b.getBlockY() - 1, b.getBlockZ()));
    }

    private static Animal standsInWater(BoryaEntity b, BlockPos where) {
        ServerLevel world3 = (ServerLevel)b.level();
        world3.setBlock(where.below(), Blocks.DIRT.defaultBlockState(), 2);
        Animal cow = (Animal)EntityType.COW.spawn(world3, where, MobSpawnType.COMMAND);
        if (cow != null) {
            cow.setNoAi(true);
            cow.setPersistenceRequired();
        }

        return cow;
    }

    private static Animal cowOnPrepShoal(BoryaEntity b, int floorLevel) {
        return standsInWater(b, new BlockPos(pondX(b) + floorLevel, b.getBlockY() - 1, b.getBlockZ()));
    }

    private static void sailOff(BoryaEntity b, Vec3 where, double speed, int delay) {
        for (ItemEntity e : b.level().getEntitiesOfClass(ItemEntity.class, new AABB(where, where).inflate(2.5))) {
            e.setDeltaMovement(-speed, 0.12, 0.0);
            if (delay > 0) {
                e.setPickUpDelay(delay);
            }
        }

        McFriend.LOGGER.info("ПРОВЕРКА | корова убита у берега — мясо отплывает от берега, толчок {}, не поднять {} тиков", speed, delay);
    }

    static void withoutPond(BoryaEntity b) {
        ServerLevel world3 = (ServerLevel)b.level();
        int x0 = pondX(b);
        int z0 = b.getBlockZ();
        int y = b.getBlockY();
        int removedCount = 0;

        for (int dx = -6; dx <= 6; dx++) {
            for (int dz = -6; dz <= 6; dz++) {
                for (int h = -2; h <= -1; h++) {
                    BlockPos where = new BlockPos(x0 + dx, y + h, z0 + dz);
                    if (world3.getBlockState(where).is(Blocks.WATER)) {
                        world3.setBlock(where, (h == -1 ? Blocks.GRASS_BLOCK : Blocks.DIRT).defaultBlockState(), 2);
                        removedCount++;
                    }
                }
            }
        }

        if (removedCount > 0) {
            McFriend.LOGGER.info("ПРОВЕРКА | убрал воду прудов прошлых сцен: {} блоков", removedCount);
        }
    }

    private static int log(BoryaEntity b) {
        int all2 = 0;

        for (int i = 0; i < b.bag().getContainerSize(); i++) {
            if (b.bag().getItem(i).is(ItemTags.LOGS)) {
                all2 += b.bag().getItem(i).getCount();
            }
        }

        return all2;
    }

    private static void inHand(Check.Scene with, ItemStack... what) {
        Inventory inventoryRef = with.you.getInventory();

        for (int i = 0; i < what.length; i++) {
            inventoryRef.setItem((inventoryRef.selected + i) % 9, what[i]);
        }
    }

    private static void hungerYou(Check.Scene with) {
        with.you.getFoodData().setFoodLevel(14);
    }

    private static void rain(BoryaEntity b, boolean go2) {
        ServerLevel world3 = (ServerLevel)b.level();
        if (go2) {
            world3.getServer().overworld().setWeatherParameters(0, 24000, true, false);
            world3.setRainLevel(1.0F);
        } else {
            world3.getServer().overworld().setWeatherParameters(24000, 0, false, false);
            world3.setRainLevel(0.0F);
        }

        Check.weatherYouDat(world3.getServer(), go2);
    }

    static Player you(BoryaEntity b) {
        return b.level().getNearestPlayer(b, 64.0);
    }
}
