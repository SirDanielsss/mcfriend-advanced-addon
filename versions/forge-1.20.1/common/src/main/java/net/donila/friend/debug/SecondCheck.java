package net.donila.friend.debug;

import java.util.ArrayList;
import java.util.List;
import net.donila.friend.box.Box;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.home.HomeMemory;
import net.donila.friend.skills.BoryaProgress;
import net.donila.friend.task.Blocks;
import net.donila.friend.task.WalledIn;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.IntArrayTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Container;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.monster.Husk;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.levelgen.Heightmap.Types;

public final class SecondCheck {
    private static final BlockPos HOME = new BlockPos(4423, 0, -3103);
    private static final BlockPos CAVE = new BlockPos(4373, 58, -3113);
    private static final int FENCE = 16;
    public static final List<Check.Entry> ITEM = inPlace(
        inPlace(inPlace(inPlace(inPlace(SelfCheck.ITEM, BuildingsCheck.ITEM), MineCheck.ITEM), TwelfthCheck.ITEM), PickaxeCheck.ITEM),
        List.of(
            new Check.Entry(
                "Блоки: уходит копать",
                "Ты у домика, Боря рядом. У него 10 блоков земли. Открой окно на H и смотри.",
                "Говорит, что уходит за землёй, и идёт дальше 32 блоков от домика. Копает в одном месте ровной ямой, не глубже двух блоков. В окне: «Копает себе землю» и «Ему нужно: Блоки» с полоской, она растёт. Набрал два стака: строка «Ему нужно» пропала.",
                with -> byHome(with).acrossPrep(1, b -> {
                    block2(b, 10);
                    chest(b, 0);
                })
            ),
            new Check.Entry(
                "Блоки: берёт из сундука",
                "Ты у домика, Боря рядом. У него 40 блоков земли, в сундуке в домике 100. Смотри.",
                "Идёт в домик к сундуку, открывает, молча берёт землю, сколько не хватает до двух стаков (в сундуке остаётся 12). В окне на H: «Берёт блоки из сундука».",
                with -> byHome(with).acrossPrep(1, b -> {
                    block2(b, 40);
                    chest(b, 100);
                })
            ),
            new Check.Entry(
                "Блоки: кидаешь землю",
                "У Бори 40 блоков земли, у тебя 4 стака. Кидай ему по стаку (Q), каждый раз дождись, пока подберёт. Смотри на его лицо.",
                "На первый и второй стак говорит спасибо и радуется. На третий молчит: ячейки уже полные. На четвёртый говорит, что блоков у него и так много, и смотрит вопросительно. Расширенных зрачков нет.",
                with -> HungerCheck.hunger(with, 10.0, b -> {
                    block2(b, 40);
                    youDat(b, new ItemStack(Items.DIRT, 64), 4);
                })
            ),
            new Check.Entry(
                "Блоки: копает рядом в походе",
                "Дома нет, у Бори 5 блоков. Стой на месте и смотри. Когда начнёт копать, отойди шагов на десять.",
                "Через пару секунд говорит, что накопает земли, и копает рядом с тобой, от тебя не отходит, у тебя под ногами не копает. Ты отошёл: бросает копать, просит подождать и идёт за тобой.",
                with -> HungerCheck.hunger(with, 10.0, b -> block2(b, 5))
            ),
            new Check.Entry(
                "Блоки: лишнее в сундук",
                "Ты у домика, Боря рядом. У него два стака земли в ячейке блоков и ещё целый стак в мешке, сундук в домике пустой. Открой окно на H и смотри.",
                "Идёт в домик к сундуку и молча кладёт туда лишний стак. В окне на H: «Кладёт лишние блоки в сундук» со значком сундука. Лишнего меньше стака к сундуку не носит, держит при себе.",
                with -> byHome(with).acrossPrep(1, b -> {
                    block2(b, 192);
                    chest(b, 0);
                })
            ),
            new Check.Entry(
                "Блоки: копать негде",
                "Вокруг домика стеклянный забор: за ним Боре земли не достать, будто кругом вода. У Бори 5 блоков, у тебя стак земли. Стой рядом и смотри. Когда попросит, кинь ему землю (Q).",
                "Через пару секунд прямо просит у тебя землю. Больше не просит. Кинул: говорит спасибо. Забор пропадёт сам через 3 минуты.",
                with -> byHome(with).acrossPrep(1, b -> {
                    block2(b, 5);
                    fence(b);
                    youDat(b, new ItemStack(Items.DIRT, 64), 1);
                    Check.acrossPrep(3600, SecondCheck::withoutFence);
                })
            ),
            new Check.Entry(
                "Блоки: дом подрос",
                "Ты у домика, Боря рядом. У него 10 блоков. Он помнит своё старое место копать в 20 блоках от домика: будто ты пристроил к дому, и место оказалось близко. Смотри.",
                "Уходя, говорит, что место теперь у дома и копать будет дальше. Старое место не трогает: копает дальше 32 блоков от домика.",
                with -> byHome(with).acrossPrep(1, b -> {
                    block2(b, 10);
                    chest(b, 0);
                    oldPlace(b);
                })
            ),
            new Check.Entry(
                "Блоки: отпустил вдали от дома",
                "Ты у домика, у Бори 10 блоков, он уйдёт копать. Когда начнёт копать, нажми R, «Иди за мной». Уведи его от домика блоков на 50 и встань: он начнёт копать рядом с тобой. Тогда нажми R, «Можешь не ходить за мной», и уходи от него, хоть на 50 блоков.",
                "Бросает копать и идёт за тобой. Ты встал: копает рядом. Отпустил: копает там же, молча. Ты ушёл: «подожди» не говорит, за тобой не бежит, копает дальше, пока не наберёт два стака.",
                with -> byHome(with).acrossPrep(1, b -> {
                    block2(b, 10);
                    chest(b, 0);
                })
            ),
            new Check.Entry(
                "Блоки: враг, пока копает",
                "Ты у домика, у Бори 10 блоков, он уйдёт копать. Смотри: когда начнёт копать, рядом с ним появится кадавр.",
                "Бросает копать и ведёт себя с врагом, как всегда (без навыка драки прячется или бежит к тебе). Кадавр пропадёт через 20 секунд: возвращается на то же место и докапывает.",
                with -> byHome(with).acrossPrep(1, b -> {
                    block2(b, 10);
                    chest(b, 0);
                }).whenName(SecondCheck::dig, SecondCheck::cadaver)
            ),
            new Check.Entry(
                "Блоки: ночь",
                "Ты у домика, в домике кровати. У Бори 10 блоков, скоро вечер. Он уйдёт копать. Когда стемнеет, ложись в свою кровать (левая).",
                "На закате бросает копать и идёт домой, ночью ложится в свою кровать. Утром возвращается на своё место и докапывает до двух стаков.",
                with -> byHome(with.home(HOME).bed(), false).acrossPrep(1, b -> {
                    block2(b, 10);
                    chest(b, 0);
                    int y = b.level().getHeight(Types.MOTION_BLOCKING_NO_LEAVES, HOME.getX() - 1, HOME.getZ() + 4);
                    b.teleportTo(HOME.getX() - 1 + 0.5, y, HOME.getZ() + 4 + 0.5);
                    b.level().getServer().overworld().setDayTime(106700L);
                    BoryaProgress.clockShift(b.level().getServer().overworld());
                })
            ),
            new Check.Entry(
                "Блоки: ждёт у входа в шахту",
                "Ты у входа в пещеру, вход на запад. Дома нет, у Бори 5 блоков. Спустись в пещеру шагов на 32 и побудь внизу минуты две. Открой окно на H и смотри, что он делает.",
                "Вниз за тобой не идёт. Находит землю у входа или подальше и копает ямой, как на своём месте: в окне «Копает себе землю», полоска «Ему нужно: Блоки» растёт. Поднялся: бросает копать и идёт к тебе.",
                with -> with.onPrepPlace(CAVE, 90.0F).acrossPrep(1, b -> {
                    HungerCheck.satiety(b, 10.0);
                    block2(b, 5);
                })
            ),
            new Check.Entry(
                "Нора: прячется от кадавров",
                "День, ровное поле, дома рядом нет. Боря в 40 блоках перед тобой, у него два стака земли, к нему идут три кадавра. Ближе 32 блоков к нему не подходи, иначе он побежит к тебе. Открой окно на H и смотри.",
                "Окапывается землёй в коробку. Внутри сидит в приседе, голова смотрит то вправо, то влево, по 2–5 секунд, иногда чуть вверх. Лицо испуганное, пока сидит. Через полторы минуты кадавры пропадут, и он вылезет.",
                SecondCheck::burrowOffFromCadaver
            )
        )
    );
    static final List<Check.InCircle> NOW = List.of(
        new Check.InCircle("СШ1", "Сам в шахту: первый поход"),
        new Check.InCircle("СШ2", "Сам в шахту: второй поход"),
        new Check.InCircle("СШ3", "Сам в шахту: зовёшь посреди похода"),
        new Check.InCircle("СШ4", "Сам в шахту: ты пришёл и уходишь"),
        new Check.InCircle("СШ5", "Сам в шахту: тебя нет рядом"),
        new Check.InCircle("СШ6", "Сам в шахту: вышел из мира посреди похода"),
        new Check.InCircle("СШ7", "Сам в шахту: дождь"),
        new Check.InCircle("СШ8", "Сам в шахту: нет кирки"),
        new Check.InCircle("СШ9", "Сам в шахту: навыка нет"),
        new Check.InCircle("СШ10", "Сам в шахту: ночью"),
        new Check.InCircle("СШ12", "Кирки: уголь высоко"),
        new Check.InCircle("СШ13", "Сам в шахту: жила под лестницей")
    );
    private static final int BURROW_X = 4500;
    private static final int BURROW_Z = -3400;
    private static final int BURROW_YOU = 40;
    private static final int BURROW_CADAVER = 1800;

    private SecondCheck() {
    }

    private static List<Check.Entry> inPlace(List<Check.Entry> more, List<Check.Entry> own) {
        List<Check.Entry> all = new ArrayList<>(own);
        all.addAll(more);
        return List.copyOf(all);
    }

    private static Check.Scene byHome(Check.Scene with) {
        return byHome(with, true);
    }

    private static Check.Scene byHome(Check.Scene with, boolean building3) {
        withoutFence(with.you);
        Check.Scene withHome = building3 ? with.home(HOME) : with;
        return withHome.floor(HOME.getX() + 1, HOME.getZ() + 4, 2).acrossPrep(1, b -> HungerCheck.satiety(b, 10.0));
    }

    static void block2(BoryaEntity b, int howMany) {
        b.meters().set("энергия", 10.0);
        Container m = b.bag();

        for (int i = 0; i < m.getContainerSize(); i++) {
            if (m.getItem(i).is(Items.DIRT) || m.getItem(i).is(Items.COBBLESTONE)) {
                m.setItem(i, ItemStack.EMPTY);
            }
        }

        int[] whereTo = new int[]{35, 36, 0, 1, 2, 3};

        for (int i = 0; i < whereTo.length && howMany > 0; i++) {
            int n = Math.min(64, howMany);
            m.setItem(whereTo[i], new ItemStack(Items.DIRT, n));
            howMany -= n;
        }
    }

    private static void chest(BoryaEntity b, int soilCount) {
        ServerLevel world3 = (ServerLevel)b.level();
        HomeMemory.Home home = b.home().home();
        if (home != null) {
            BlockPos where = new BlockPos(HOME.getX() + 1, home.lower(), HOME.getZ() - 1);
            world3.setBlock(where, net.minecraft.world.level.block.Blocks.CHEST.defaultBlockState(), 3);
            Container boxN = Box.at(world3, where);
            if (boxN != null) {
                boxN.clearContent();

                for (int i = 0; soilCount > 0; i++) {
                    int n = Math.min(64, soilCount);
                    boxN.setItem(i, new ItemStack(Items.DIRT, n));
                    soilCount -= n;
                }
            }
        }
    }

    private static void youDat(BoryaEntity b, ItemStack what, int timeN) {
        Player you = b.level().getNearestPlayer(b, 32.0);

        for (int i = 0; you != null && i < timeN; i++) {
            you.getInventory().add(what.copy());
        }
    }

    private static void fence(BoryaEntity b) {
        ServerLevel world3 = (ServerLevel)b.level();

        for (BlockPos toward : pillarFence()) {
            int y = world3.getHeight(Types.MOTION_BLOCKING_NO_LEAVES, toward.getX(), toward.getZ());

            for (int h = 0; h < 3; h++) {
                world3.setBlock(new BlockPos(toward.getX(), y + h, toward.getZ()), net.minecraft.world.level.block.Blocks.GLASS.defaultBlockState(), 2);
            }
        }
    }

    private static void withoutFence(Entity who2) {
        if (who2.level() instanceof ServerLevel world3) {
            for (BlockPos toward : pillarFence()) {
                int y = world3.getHeight(Types.MOTION_BLOCKING_NO_LEAVES, toward.getX(), toward.getZ());

                for (int h = y - 1; h >= y - 6; h--) {
                    BlockPos p = new BlockPos(toward.getX(), h, toward.getZ());
                    if (!world3.getBlockState(p).is(net.minecraft.world.level.block.Blocks.GLASS)) {
                        break;
                    }

                    world3.setBlock(p, net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(), 2);
                }
            }
        }
    }

    private static List<BlockPos> pillarFence() {
        List<BlockPos> pillar = new ArrayList<>();

        for (int i = -16; i <= 16; i++) {
            pillar.add(new BlockPos(HOME.getX() + i, 0, HOME.getZ() - 16));
            pillar.add(new BlockPos(HOME.getX() + i, 0, HOME.getZ() + 16));
            if (i != -16 && i != 16) {
                pillar.add(new BlockPos(HOME.getX() - 16, 0, HOME.getZ() + i));
                pillar.add(new BlockPos(HOME.getX() + 16, 0, HOME.getZ() + i));
            }
        }

        return pillar;
    }

    private static void oldPlace(BoryaEntity b) {
        ServerLevel world3 = (ServerLevel)b.level();
        int x = HOME.getX() + 23;
        int z = HOME.getZ();
        int n = 17;
        int[] top = new int[n * n];

        for (int dx = -8; dx <= 8; dx++) {
            for (int dz = -8; dz <= 8; dz++) {
                top[(dx + 8) * n + dz + 8] = world3.getHeight(Types.MOTION_BLOCKING_NO_LEAVES, x + dx, z + dz) - 1;
            }
        }

        CompoundTag tr = new CompoundTag();
        tr.putBoolean("БлокиНужда", true);
        tr.putLong("БлокиМесто", new BlockPos(x, top[8 * n + 8], z).asLong());
        tr.put("БлокиВерх", new IntArrayTag(top));
        tr.putInt("БлокиРадиус", 2);
        b.stockBlock().readIt(tr);
    }

    private static boolean dig(BoryaEntity b) {
        return b.tasks().current() instanceof Blocks d3 && d3.doing().startsWith("копает ");
    }

    private static void cadaver(BoryaEntity b) {
        ServerLevel world3 = (ServerLevel)b.level();
        Husk cadaver = (Husk)EntityType.HUSK.create(world3);
        if (cadaver != null) {
            int x = b.getBlockX() + 6;
            int z = b.getBlockZ();
            cadaver.moveTo(x + 0.5, world3.getHeight(Types.MOTION_BLOCKING_NO_LEAVES, x, z), z + 0.5, 0.0F, 0.0F);
            cadaver.setTarget(b);
            world3.addFreshEntity(cadaver);
            Check.acrossPrep(400, who2 -> cadaver.discard());
        }
    }

    private static void burrowOffFromCadaver(Check.Scene with) {
        with.floor(4500, -3400, 40).then(b -> {
            WalledIn.hold(b);
            int y = platformBurrow(with);
            b.moveTo(4460.5, y, -3399.5, 90.0F, 0.0F);
            b.setYHeadRot(90.0F);
            b.yBodyRot = 90.0F;
            b.addTag("mcfriend.без_драки");
            HungerCheck.satiety(b, 10.0);
            block2(b, 128);

            for (int dz = -3; dz <= 3; dz += 3) {
                cadaverOnPrepHim(b, -14, dz, 1800);
            }
        });
    }

    private static int platformBurrow(Check.Scene with) {
        int y = with.you.getBlockY();

        for (int x = 4436; x <= 4504; x++) {
            for (int z = -3410; z <= -3390; z++) {
                for (int h = y - 4; h <= y - 2; h++) {
                    with.world3.setBlock(new BlockPos(x, h, z), net.minecraft.world.level.block.Blocks.DIRT.defaultBlockState(), 2);
                }

                with.world3.setBlock(new BlockPos(x, y - 1, z), net.minecraft.world.level.block.Blocks.GRASS_BLOCK.defaultBlockState(), 2);

                for (int h = y; h <= y + 16; h++) {
                    with.world3.setBlock(new BlockPos(x, h, z), net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(), 2);
                }
            }
        }

        return y;
    }

    private static void cadaverOnPrepHim(BoryaEntity b, int dx, int dz, int alive) {
        ServerLevel world3 = (ServerLevel)b.level();
        Husk cadaver = (Husk)EntityType.HUSK.create(world3);
        if (cadaver != null) {
            int x = b.getBlockX() + dx;
            int z = b.getBlockZ() + dz;
            cadaver.moveTo(x + 0.5, world3.getHeight(Types.MOTION_BLOCKING_NO_LEAVES, x, z), z + 0.5, -90.0F, 0.0F);
            cadaver.setPersistenceRequired();
            cadaver.setTarget(b);
            world3.addFreshEntity(cadaver);
            Check.acrossPrep(alive, who2 -> cadaver.discard());
        }
    }
}
