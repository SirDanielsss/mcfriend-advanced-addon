package net.donila.friend.debug;

import java.lang.reflect.Field;
import java.util.List;
import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.entity.OwnLoading;
import net.donila.friend.mind.Settings;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.projectile.Arrow;
import net.minecraft.world.entity.vehicle.AbstractMinecart;
import net.minecraft.world.entity.vehicle.Boat;
import net.minecraft.world.entity.vehicle.Minecart;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.Heightmap.Types;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public final class TwelfthCheck {
    static final int FLOOR_X = 4780;
    static final int FLOOR_Z = -3100;
    static final int DRY_X = 4604;
    static final int DRY_Z = -2876;
    static final int FAR_X = 4366;
    static final int FAR_Z = -2888;
    static final int BY_SEA_X = 1785;
    static final int BY_SEA_Z = -626;
    static final int LAKE_X = 4600;
    static final int LAKE_Z = -3150;
    static final BlockPos TREE = new BlockPos(1803, 70, -835);
    public static final List<Check.Entry> ITEM = List.of(
        new Check.Entry(
            "Проверка: еда от тебя, пока ищет зверя",
            "Боря голоден и ищет зверя, зверей вокруг нет. У тебя 4 жареные курицы. Подойди к Боре, пока он ищет, и кинь ему одну (Q), глядя на него, хоть на бегу.",
            "Бросает искать, идёт к курице и сразу берёт её, благодарит и ест. Пока ты не кинул, ходит по округе, ищет зверя.",
            with -> HungerCheck.hunger(with, 4.0, b -> youDat(with, new ItemStack(Items.COOKED_CHICKEN, 4)))
        ),
        new Check.Entry(
            "Проверка: долго шёл к тебе",
            "Боря в 70 блоках к западу от тебя и будто уже 10 минут идёт к тебе. «Иди за мной» включена. Стой на месте и жди, пока он дойдёт.",
            "Идёт к тебе (может незаметно появиться поближе). Подойдя, радостно говорит, что долго шёл, например «Наконец-то мы вместе! Я так скучал.». Один раз.",
            with -> with.floor(4780, -3100, 70).behindByYou().acrossPrep(5, b -> b.parting().apart(12040L))
        ),
        new Check.Entry(
            "Проверка: под деревом после дождя",
            "Боря под тем самым деревом из игры, на острове. Ты на берегу в 210 блоках к югу. Идёт дождь, «Иди за мной» включена. Через 15 секунд дождь кончится. Открой окно на H и смотри.",
            "Кончился дождь, и Боря сразу выходит из-под дерева и идёт к тебе, дальше плывёт: в окне «Где он: в N блоках от тебя», и N становится меньше. На месте не стоит.",
            TwelfthCheck::underTree
        ),
        new Check.Entry(
            "Проверка: окно H, Боря издалека",
            "Боря в 240 блоках к западу и идёт к тебе, «Иди за мной» включена. Открой окно на H и смотри минуту.",
            "Боря в окне идёт ровно, без рывков. Голова смотрит туда, куда он идёт, а не в твою сторону. В рамке «Где он: в N блоках от тебя», N становится меньше.",
            with -> far(with).behindByYou().acrossPrep(3, TwelfthCheck::notWasNearby)
        ),
        new Check.Entry(
            "Проверка: окно H, Боря под водой",
            "Боря нырнул в озеро прямо у тебя. Сразу открой окно на H. Пока он глубоко, камера окна под водой; у поверхности опусти её мышью.",
            "Камера окна под водой: всё в синей дымке цвета воды, как в игре, видно ближе, неба нет. Сперва темнее и гуще, через несколько секунд светлее, как у тебя, когда ныряешь. Борю видно. Камера над водой: Борю видно сквозь воду, круглой дыры в воде нет.",
            with -> with.byLake(4600, -3150).acrossPrep(10, b -> {
                int y = terrain(with.world3, 4600, -3150);
                b.teleportTo(4600.5, y - 4, -3155.5);
            })
        ),
        new Check.Entry(
            "Проверка: окно H, вещи рядом с Борей",
            "Боря рядом и ждёт. Вокруг него вещи на земле, стрела, лодка, вагонетка и шарики опыта. Открой окно на H, покрути камеру мышью.",
            "В окне видно и вещи на земле (крутятся), и стрелу, и лодку, и вагонетку, и шарики опыта. Мир в окне виден дальше, чем раньше: до 30 блоков от Бори, потом дымка.",
            with -> nearby(with, 6).waitABitMe().acrossPrep(20, TwelfthCheck::thingAround)
        ),
        new Check.Entry(
            "Проверка: окно H, вещи у Бори издалека",
            "Боря в 240 блоках к западу, ждёт на месте, вокруг него вещи на земле, стрела, лодка, вагонетка и шарики опыта. Открой окно на H.",
            "Всё то же видно и издалека: вещи на земле, стрела, лодка, вагонетка, шарики опыта; Боря стоит ровно, без рывков.",
            with -> far(with).waitABitMe().acrossPrep(40, TwelfthCheck::thingAround)
        ),
        new Check.Entry(
            "Проверка: окно H, частицы рядом",
            "Боря рядом и ждёт, в двух шагах от него горит костёр. В руке у тебя лопата. Открой окно на H, посмотри на дым, потом закрой окно, вскопай пару блоков земли рядом с Борей и снова открой окно.",
            "В окне виден дым костра. Когда копаешь рядом с Борей, в окне видно, как летят крошки земли (открой окно сразу после удара).",
            with -> nearby(with, 4).waitABitMe().inHand(Items.IRON_SHOVEL).acrossPrep(20, TwelfthCheck::campfire)
        ),
        new Check.Entry(
            "Проверка: окно H, частицы у Бори издалека",
            "Боря в 240 блоках к западу, ты будто отпустил его там кнопкой «Можешь не ходить за мной». У него мало земли, дома нет: он копает себе землю тут же. Открой окно на H и смотри, пока копает.",
            "Видно, как от его лопаты летят крошки земли, и они не чёрные. Пузыри и брызги в воде издалека пока не видны: их игра делает у себя, сервер про них не знает.",
            with -> nearby(with, 6).then(b -> {
                inFar(with.world3, b, 4366, -2888);
                SecondCheck.block2(b, 5);
                b.stockBlock().release();
                notWasNearby(b);
                b.stockBlock().tick(b);
            })
        )
    );

    private TwelfthCheck() {
    }

    static void campfire(BoryaEntity b) {
        if (b.level() instanceof ServerLevel world3) {
            BlockPos var3 = BlockPos.containing(b.getX() + 2.0, b.getY(), b.getZ());
            world3.setBlock(var3, Blocks.CAMPFIRE.defaultBlockState(), 3);
        }
    }

    private static Check.Scene far(Check.Scene with) {
        return nearby(with, 6).then(b -> inFar(with.world3, b, 4366, -2888));
    }

    private static Check.Scene nearby(Check.Scene with, int far) {
        atTake(with.world3, 4601, -2876);
        atTake(with.world3, 4366, -2888);
        return with.floor(4604, -2876, far);
    }

    static void atTake(ServerLevel world3, int x, int z) {
        world3.getChunk(x >> 4, z >> 4);
        AABB around = new AABB(x - 12, world3.getMinBuildHeight(), z - 12, x + 12, world3.getMaxBuildHeight(), z + 12);

        for (Entity e : world3.getEntitiesOfClass(
            Entity.class,
            around,
            entityValue -> entityValue instanceof ItemEntity
                || entityValue instanceof Arrow
                || entityValue instanceof Boat
                || entityValue instanceof AbstractMinecart
                || entityValue instanceof ExperienceOrb
        )) {
            e.discard();
        }

        for (int dx = -10; dx <= 10; dx++) {
            for (int dz = -8; dz <= 8; dz++) {
                int cx = x + dx;
                int cz = z + dz;
                int was = world3.getChunkSource().getGenerator().getBaseHeight(cx, cz, Types.OCEAN_FLOOR_WG, world3, world3.getChunkSource().randomState());
                int became = terrain(world3, cx, cz);

                for (int y = became - 1; y <= became + 1; y++) {
                    BlockPos p = new BlockPos(cx, y, cz);
                    if (world3.getBlockState(p).is(Blocks.CAMPFIRE)) {
                        world3.setBlock(p, Blocks.AIR.defaultBlockState(), 3);
                    }
                }

                for (int y = terrain(world3, cx, cz); y < was; y++) {
                    world3.setBlock(new BlockPos(cx, y, cz), y == was - 1 ? Blocks.GRASS_BLOCK.defaultBlockState() : Blocks.DIRT.defaultBlockState(), 3);
                }
            }
        }
    }

    static void inFar(ServerLevel world3, BoryaEntity b, int x, int z) {
        world3.getChunk(x >> 4, z >> 4);
        b.teleportTo(x + 0.5, terrain(world3, x, z), z + 0.5);
        b.setDeltaMovement(Vec3.ZERO);
        wokeHim(world3, b);
    }

    static void wokeHim(ServerLevel world3, BoryaEntity b) {
        ChunkPos piece3 = b.chunkPosition();

        for (int dx = -2; dx <= 2; dx++) {
            for (int dz = -2; dz <= 2; dz++) {
                world3.getChunk(piece3.x + dx, piece3.z + dz);
            }
        }

        world3.getChunkSource().addRegionTicket(OwnLoading.ALARM, piece3, Settings.get().ownLoading(), piece3);
    }

    private static void underTree(Check.Scene with) {
        ServerLevel world3 = with.world3;
        world3.getChunk(TREE.getX() >> 4, TREE.getZ() >> 4);
        world3.getChunk(111, -40);
        with.onPrepPlace(new BlockPos(1785, terrain(world3, 1785, -626), -626), 180.0F);
        world3.setWeatherParameters(0, 300, true, false);
        with.behindByYou().then(b -> {
            b.teleportTo(TREE.getX() + 0.5, TREE.getY(), TREE.getZ() + 0.5);
            notWasNearby(b);
            wokeHim(world3, b);
        });
    }

    static void thingAround(BoryaEntity b) {
        if (b.level() instanceof ServerLevel world3) {
            double var12 = b.getX();
            double z = b.getZ();
            int y = terrain(world3, (int)Math.floor(var12), (int)Math.floor(z));
            ItemStack[] thing = new ItemStack[]{
                new ItemStack(Items.COOKED_BEEF, 3), new ItemStack(Items.IRON_INGOT, 2), new ItemStack(Items.ROTTEN_FLESH), new ItemStack(Items.BONE, 2)
            };

            for (int arrow = 0; arrow < thing.length; arrow++) {
                double corner2 = arrow * Math.PI / 2.0;
                ItemEntity thing2 = new ItemEntity(world3, var12 + 3.0 * Math.cos(corner2), y + 0.5, z + 3.0 * Math.sin(corner2), thing[arrow], 0.0, 0.1, 0.0);
                thing2.setPickUpDelay(12000);
                world3.addFreshEntity(thing2);
            }

            Arrow arrow = new Arrow(EntityType.ARROW, world3);
            arrow.setPos(var12 - 4.0, y + 3.0, z + 1.0);
            arrow.setDeltaMovement(0.0, -1.0, 0.0);
            world3.addFreshEntity(arrow);
            Boat boat = (Boat)EntityType.BOAT.create(world3);
            if (boat != null) {
                boat.moveTo(var12 + 5.0, y, z - 3.0, 30.0F, 0.0F);
                world3.addFreshEntity(boat);
            }

            Minecart minecart = (Minecart)EntityType.MINECART.create(world3);
            if (minecart != null) {
                minecart.moveTo(var12 - 5.0, y, z - 3.0, 0.0F, 0.0F);
                world3.addFreshEntity(minecart);
            }

            for (int i = 0; i < 4; i++) {
                world3.addFreshEntity(new ExperienceOrb(world3, var12 + 1.5 - i, y + 0.3, z + 4.0, 3 + i * 5));
            }
        }
    }

    static void notWasNearby(BoryaEntity b) {
        try {
            Field floor = BoryaEntity.class.getDeclaredField("былРядом");
            floor.setAccessible(true);
            floor.setBoolean(b, false);
        } catch (ReflectiveOperationException e) {
            McFriend.LOGGER.warn("ПРОВЕРКА | былРядом не снять: {}", e.toString());
        }
    }

    private static void youDat(Check.Scene with, ItemStack what) {
        with.you.getInventory().add(what);
    }

    private static int terrain(ServerLevel world3, int x, int z) {
        return world3.getHeight(Types.MOTION_BLOCKING_NO_LEAVES, x, z);
    }
}
