package net.donila.friend.debug;

import java.util.List;
import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.skills.OpenSkills;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.levelgen.Heightmap.Types;

final class BetaCheck21 {
    static final BlockPos HOME = new BlockPos(4423, 0, -3103);
    static final List<Check.Entry> ZM = List.of(
        new Check.Entry(
            "Земля: в доме, места нет",
            "Ты в домике, Боря рядом. Земли у него нет, своего места для ямы он ещё не знает. Стой и смотри.",
            "Через несколько секунд говорит, что идёт за землёй, и сам выходит в дверь, не дожидаясь, пока случайно побредёт к ней. Идёт дальше 32 блоков от домика и копает там яму.",
            with -> inHome(with, false)
        ),
        new Check.Entry(
            "Земля: в доме, идёт дождь",
            "Ты в домике, Боря рядом. Земли у него нет, своего места он не знает. Идёт дождь, через 30 секунд кончится сам. Стой и смотри.",
            "Пока льёт, Боря в домике, за землёй не идёт. Дождь кончился: через несколько секунд говорит, что идёт за землёй, и выходит в дверь.",
            with -> inHome(with, true)
        )
    );
    static final List<Check.Entry> MCH = List.of(
        new Check.Entry(
            "Меч: с «Иди за мной» подошёл и кинул",
            "Нажата «Иди за мной», Боря стоит рядом. У тебя в руке каменный меч, а каменным Боря не умеет. Подойди к нему поближе и сразу кинь меч (Q).",
            "Берёт меч в левую руку, вытягивает руку и глядит на меч. Говорит, что таким не умеет, и на слове «Держи» кидает меч тебе. В чате: «Боря пока не умеет этим мечом».",
            with -> sword(with)
        )
    );
    static final List<Check.Entry> NOT = List.of(
        new Check.Entry(
            "Найди еды: чуть голоден, своё не влезает",
            "Боря чуть голоден, в мешке у него жареная свинина, как у тебя в игре. Нажми R, «Попросить», «Найди еды». Смотри.",
            "Отвечает, что сходит, и сразу несёт тебе свинину из мешка: «держи, принёс.» На месте не стоит. Сам свинину не ест: она в него целиком не влезает.",
            with -> HungerCheck.hunger(with, 6.4, b -> {
                strength(b, 10.0);
                b.bag().setItem(0, new ItemStack(Items.COOKED_PORKCHOP, 8));
            })
        ),
        new Check.Entry(
            "Найди еды: без сил",
            "Боря сыт, но очень устал. Вокруг коровы. Нажми R, «Попросить», «Найди еды». Через минуту сцена вернёт ему силы, будто он отдохнул: открой колесо снова и нажми «Найди еды» ещё раз.",
            "Первый раз отказывает: сил нет (фраза про усталость, лицо грустное), и никуда не идёт. В колесе «Найди еды» серая: «Боря устал». Через минуту кнопка снова белая; нажал — отвечает, что сходит, и идёт охотиться.",
            with -> HungerCheck.hunger(with, 8.0, b -> {
                strength(b, 2.0);
                cow2(b);
                Check.acrossPrep(1200, b2 -> {
                    strength(b2, 5.0);
                    McFriend.LOGGER.info("ПРОВЕРКА | б21: силы вернул, 5 — будто отдохнул");
                });
            })
        )
    );

    private BetaCheck21() {
    }

    private static Check.Scene inHome(Check.Scene with, boolean rain) {
        ServerLevel world3 = with.world3;
        int x = HOME.getX();
        int z = HOME.getZ();
        int y = GroveCheck.terrain(world3, x, z);
        with.home(HOME);
        with.onPrepPlace(new BlockPos(x - 1, y, z + 1), -135.0F);
        if (rain) {
            weather(world3, true);
        }

        return with.then(b -> {
            SecondCheck.block2(b, 0);
            HungerCheck.satiety(b, 10.0);
            b.teleportTo(x + 1.5, y, z - 0.5);
            if (rain) {
                Check.acrossPrep(600, b2 -> weather((ServerLevel)b2.level(), false));
            }

            McFriend.LOGGER.info("ПРОВЕРКА | б21: Боря в домике {} {} {}, земли нет{}", new Object[]{x + 1, y, z - 1, rain ? ", дождь 30 с" : ""});
        });
    }

    private static Check.Scene sword(Check.Scene with) {
        if (OpenSkills.opens("fight", "м2")) {
            OpenSkills.againKey("fight", "м2");
            McFriend.LOGGER.info("ПРОВЕРКА | б21: навык каменного меча (м2) закрыл");
        }

        with.you.getInventory().setItem(with.you.getInventory().selected, new ItemStack(Items.STONE_SWORD));
        return HungerCheck.hunger(with, 10.0, b -> strength(b, 10.0)).behindByYou();
    }

    private static void strength(BoryaEntity b, double howMany) {
        b.meters().set("энергия", howMany);
    }

    private static void cow2(BoryaEntity b) {
        ServerLevel world3 = (ServerLevel)b.level();
        int[][] where = new int[][]{{-10, 2}, {-12, -4}, {-14, 6}, {-9, -8}, {-16, 0}};

        for (int[] toward : where) {
            int x = b.getBlockX() + toward[0];
            int z = b.getBlockZ() + toward[1];
            int y = world3.getHeight(Types.MOTION_BLOCKING_NO_LEAVES, x, z);
            EntityType.COW.spawn(world3, new BlockPos(x, y, z), MobSpawnType.COMMAND);
        }
    }

    private static void weather(ServerLevel world3, boolean pours) {
        ServerLevel top = world3.getServer().overworld();
        if (pours) {
            top.setWeatherParameters(0, 24000, true, false);
        } else {
            top.setWeatherParameters(24000, 0, false, false);
            top.setRainLevel(0.0F);
        }

        Check.weatherYouDat(world3.getServer(), pours);
        McFriend.LOGGER.info("ПРОВЕРКА | б21: дождь {}", pours ? "пошёл" : "кончился");
    }
}
