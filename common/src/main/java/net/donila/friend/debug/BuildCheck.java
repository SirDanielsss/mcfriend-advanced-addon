package net.donila.friend.debug;

import java.util.List;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.home.HomeMemory;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.Heightmap.Types;
import net.minecraft.world.phys.AABB;

public final class BuildCheck {
    private static final BlockPos HOME = new BlockPos(4423, 0, -3103);
    private static final int X = 4650;
    private static final int Z = -3075;
    private static final int PIT_X = 4560;
    private static final int PIT_Z = -3100;
    private static final int YEARS_X = 4520;
    private static final int YEARS_Z = -3100;
    private static final int LAVA_X = 4480;
    private static final int LAVA_Z = -3075;
    private static final int CLIMBED_DOWN_X = 4560;
    private static final int CLIMBED_DOWN_Z = -3070;
    public static final List<Check.Entry> ITEM = List.of(
        new Check.Entry(
            "Стройка: корова на крыше",
            "Он голоден. На крыше его домика корова. У него 16 булыжника и каменная кирка. Других зверей вокруг нет. Смотри. Если спросит еду: R, «Нет».",
            "Ставит столб у стены, залезает, бьёт корову, ест. Потом убирает свой столб снаружи, сквозь стену из дома не ломает. Булыжник снова у него.",
            with -> with.home(HOME).floor(HOME.getX() + 14, HOME.getZ(), 5).acrossPrep(1, b -> {
                b.meters().set("сытость", 4.0);
                withoutBeast(b, 160.0);
                b.bag().setItem(0, new ItemStack(Items.COBBLESTONE, 16));
                b.bag().setItem(1, new ItemStack(Items.STONE_PICKAXE));
                HomeMemory.Home home = b.home().home();
                if (home != null) {
                    EntityType.COW.spawn((ServerLevel)b.level(), new BlockPos(HOME.getX(), home.top() + 1, HOME.getZ()), MobSpawnType.COMMAND);
                }
            })
        ),
        new Check.Entry(
            "Стройка: ты на скале",
            "«Иди за мной» нажата. Ты на каменном столбе в 6 блоков, места рядом нет. У него 16 земли. Стой и смотри.",
            "Ставит столб из земли вплотную к твоему и поднимается к тебе раньше 15 секунд. Не переносится.",
            with -> with.floor(4650, -3075, 8).behindByYou().acrossPrep(1, b -> {
                ServerLevel world3 = (ServerLevel)b.level();
                int y = world3.getChunkSource().getGenerator().getBaseHeight(4650, -3075, Types.OCEAN_FLOOR_WG, world3, world3.getChunkSource().randomState());

                for (int dx = -3; dx <= 3; dx++) {
                    for (int dz = -3; dz <= 3; dz++) {
                        for (int h = 0; h <= 14; h++) {
                            world3.setBlock(new BlockPos(4650 + dx, y + h, -3075 + dz), Blocks.AIR.defaultBlockState(), 2);
                        }
                    }
                }

                with.you.teleportTo(world3, 4650.5, y + 6, -3074.5, 90.0F, 10.0F);
                with.you.resetFallDistance();

                for (int h = 0; h < 6; h++) {
                    world3.setBlock(new BlockPos(4650, y + h, -3075), Blocks.STONE.defaultBlockState(), 2);
                }

                b.bag().setItem(0, new ItemStack(Items.DIRT, 16));
            })
        ),
        new Check.Entry(
            "Стройка: у дома убирает",
            "У его домика два столба из булыжника по 4 блока. Ближний к дому поставил он, дальний твой. У него каменная кирка. Смотри.",
            "Подходит к своему столбу и разбирает его сверху вниз, булыжник забирает. Твой не трогает.",
            with -> with.home(HOME).floor(HOME.getX() + 14, HOME.getZ(), 5).acrossPrep(1, b -> {
                ServerLevel world3 = (ServerLevel)b.level();
                b.bag().setItem(0, new ItemStack(Items.STONE_PICKAXE));

                for (int dz : new int[]{0, 4}) {
                    int x = HOME.getX() + 6;
                    int z = HOME.getZ() + dz;
                    int y = world3.getChunkSource().getGenerator().getBaseHeight(x, z, Types.OCEAN_FLOOR_WG, world3, world3.getChunkSource().randomState());

                    for (int h = 0; h < 8; h++) {
                        BlockPos where = new BlockPos(x, y + h, z);
                        world3.setBlock(where, h < 4 ? Blocks.COBBLESTONE.defaultBlockState() : Blocks.AIR.defaultBlockState(), 2);
                        if (h < 4 && dz == 0) {
                            b.building2().placed(where);
                        }
                    }
                }
            })
        ),
        new Check.Entry(
            "Стройка: яма между вами",
            "«Иди за мной» нажата. Между вами глубокая яма в 3 блока шириной, обходить её далеко. У него 16 земли. Стой и смотри.",
            "Через яму не прыгает: кладёт мост и идёт по нему к тебе. Не падает.",
            with -> with.floor(4560, -3100, 9).behindByYou().acrossPrep(1, b -> {
                ServerLevel world3 = (ServerLevel)b.level();
                clearOut(world3, 4555, -3100, 8);

                for (int x = 4554; x <= 4556; x++) {
                    for (int z = -3124; z <= -3076; z++) {
                        int y = ground(world3, x, z);

                        for (int h = -8; h <= 3; h++) {
                            world3.setBlock(new BlockPos(x, y + h, z), Blocks.AIR.defaultBlockState(), 2);
                        }
                    }
                }

                b.bag().setItem(0, new ItemStack(Items.DIRT, 16));
            })
        ),
        new Check.Entry(
            "Стройка: ты летаешь",
            "«Иди за мной» нажата, у него 16 земли. Ты в творческом режиме висишь в воздухе, на 6 блоков выше земли. Не двигайся 20 секунд.",
            "Башню к тебе не строит, землю не тратит: стоит под тобой.",
            with -> with.floor(4520, -3100, 6).behindByYou().acrossPrep(1, b -> {
                ServerLevel world3 = (ServerLevel)b.level();
                int y = ground(world3, 4520, -3100);
                with.you.setGameMode(GameType.CREATIVE);
                with.you.getAbilities().flying = true;
                with.you.onUpdateAbilities();
                with.you.teleportTo(world3, 4520.5, y + 6, -3099.5, 90.0F, 10.0F);
                b.bag().setItem(0, new ItemStack(Items.DIRT, 16));
            })
        ),
        new Check.Entry(
            "Стройка: лава у скалы",
            "«Иди за мной» нажата. Ты на каменной скале, вокруг неё ров с лавой. У него 16 земли. Стой и смотри.",
            "У лавы не строит и не горит. К тебе наверх попадает сам, в стороне от лавы, или через 15 секунд незаметно переносится.",
            with -> with.floor(4480, -3075, 10).behindByYou().acrossPrep(1, b -> {
                ServerLevel world3 = (ServerLevel)b.level();
                clearOut(world3, 4480, -3075, 5);
                int y = ground(world3, 4480, -3075);
                with.you.teleportTo(world3, 4480.5, y + 5, -3074.5, 90.0F, 10.0F);
                with.you.resetFallDistance();

                for (int dx = -2; dx <= 2; dx++) {
                    for (int dz = -2; dz <= 2; dz++) {
                        if (Math.max(Math.abs(dx), Math.abs(dz)) == 2) {
                            world3.setBlock(new BlockPos(4480 + dx, y - 2, -3075 + dz), Blocks.STONE.defaultBlockState(), 2);
                            world3.setBlock(new BlockPos(4480 + dx, y - 1, -3075 + dz), Blocks.LAVA.defaultBlockState(), 2);
                        } else {
                            for (int h = 0; h < 5; h++) {
                                world3.setBlock(new BlockPos(4480 + dx, y + h, -3075 + dz), Blocks.STONE.defaultBlockState(), 2);
                            }
                        }
                    }
                }

                b.bag().setItem(0, new ItemStack(Items.DIRT, 16));
            })
        ),
        new Check.Entry(
            "Стройка: слез со своего столба",
            "Он голоден, дома у него нет. На крыше домика из досок корова, других зверей нет. У него 16 булыжника и каменная кирка. Смотри. Если спросит еду: R, «Нет».",
            "Залезает столбом, добывает корову. Наверху не остаётся: слезает, разбирая свой столб под собой.",
            with -> with.floor(4574, -3070, 10)
                .acrossPrep(
                    1,
                    b -> {
                        ServerLevel world3 = (ServerLevel)b.level();
                        clearOut(world3, 4560, -3070, 5);
                        int y = ground(world3, 4560, -3070);

                        for (int dx = -2; dx <= 2; dx++) {
                            for (int dz = -2; dz <= 2; dz++) {
                                for (int h = 0; h < 5; h++) {
                                    boolean plank = h == 4 || Math.abs(dx) == 2 || Math.abs(dz) == 2;
                                    world3.setBlock(
                                        new BlockPos(4560 + dx, y + h, -3070 + dz),
                                        plank ? Blocks.OAK_PLANKS.defaultBlockState() : Blocks.AIR.defaultBlockState(),
                                        2
                                    );
                                }
                            }
                        }

                        b.meters().set("сытость", 4.0);
                        withoutBeast(b, 160.0);
                        b.bag().setItem(0, new ItemStack(Items.COBBLESTONE, 16));
                        b.bag().setItem(1, new ItemStack(Items.STONE_PICKAXE));
                        EntityType.COW.spawn(world3, new BlockPos(4560, y + 5, -3070), MobSpawnType.COMMAND);
                    }
                )
        ),
        new Check.Entry(
            "Стройка: спуск по своему столбу",
            "«Иди за мной» нажата. Он наверху своего столба из булыжника в 6 блоков, у него каменная кирка. Ты внизу в 6 блоках. Стой и смотри.",
            "Слезает, ломая столб под собой, блок за блоком; последние 2–3 блока может спрыгнуть. Не переносится и не ушибается.",
            with -> with.floor(4650, -3075, 6).behindByYou().acrossPrep(1, b -> {
                ServerLevel world3 = (ServerLevel)b.level();
                clearOut(world3, 4647, -3075, 6);
                with.you.teleportTo(world3, 4650.5, ground(world3, 4650, -3075), -3074.5, 90.0F, 10.0F);
                with.you.resetFallDistance();
                int y = ground(world3, 4644, -3075);

                for (int h = 0; h < 6; h++) {
                    BlockPos where = new BlockPos(4644, y + h, -3075);
                    world3.setBlock(where, Blocks.COBBLESTONE.defaultBlockState(), 2);
                    b.building2().placed(where);
                }

                b.teleportTo(4644.5, y + 6, -3074.5);
                b.resetFallDistance();
                b.bag().setItem(0, new ItemStack(Items.STONE_PICKAXE));
            })
        )
    );

    private BuildCheck() {
    }

    private static int ground(ServerLevel world3, int x, int z) {
        return world3.getChunkSource().getGenerator().getBaseHeight(x, z, Types.OCEAN_FLOOR_WG, world3, world3.getChunkSource().randomState());
    }

    private static void clearOut(ServerLevel world3, int x0, int z0, int r) {
        for (int dx = -r; dx <= r; dx++) {
            for (int dz = -r; dz <= r; dz++) {
                int y = ground(world3, x0 + dx, z0 + dz);

                for (int h = 0; h <= 14; h++) {
                    world3.setBlock(new BlockPos(x0 + dx, y + h, z0 + dz), Blocks.AIR.defaultBlockState(), 2);
                }
            }
        }
    }

    private static void withoutBeast(BoryaEntity b, double far) {
        for (Animal beast : b.level().getEntitiesOfClass(Animal.class, new AABB(b.blockPosition()).inflate(far))) {
            beast.discard();
        }
    }
}
