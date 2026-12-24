package net.donila.friend.debug;

import java.util.Collection;
import java.util.List;
import java.util.function.Consumer;
import java.util.stream.Stream;
import net.donila.friend.McFriend;
import net.donila.friend.diary.Where;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.home.Placed;
import net.donila.friend.skills.BoryaProgress;
import net.donila.friend.skills.FightProgress;
import net.donila.friend.skills.OpenSkills;
import net.donila.friend.talk.Lines;
import net.donila.friend.task.WalledIn;
import net.donila.friend.wood.Request;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Container;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.animal.IronGolem;
import net.minecraft.world.entity.monster.Husk;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap.Types;
import net.minecraft.world.phys.Vec3;

public final class BetaCheck {
    private static final int X = 4650;
    private static final int Z = -3100;
    private static final int LAKE_X = 4600;
    private static final int LAKE_Z = -3150;
    private static final int PILLAR_X = 4730;
    private static final int PILLAR_Z = -3100;
    static final List<Check.Entry> P_14 = List.of(
        new Check.Entry(
            "Бета 14: мелкий кадавр и столб",
            "Ты в режиме наблюдателя: летаешь, Боря тебя не замечает и ведёт себя, будто тебя нет. Боря в 12 блоках, у него 16 земли, в драку он не лезет, пол под ним каменный. Через 5 секунд к нему пойдёт мелкий кадавр. Смотри сверху. Через 45 секунд кадавр пропадёт сам. Следующая сцена вернёт тебе выживание.",
            "Боря бежит, кадавр его догоняет, и Боря ставит столб из земли так, что его ноги на 3 блока выше земли вокруг (на кочке выше кочки). Пока он на столбе, кадавр прыгает внизу и до него не достаёт: здоровье не убывает (до столба кадавр может его задеть). Боря со столба не уходит. Кадавр пропал: Боря слезает и разбирает столб. Если он не встал на столб, а окопался (стенки из земли вокруг себя), нажми O ещё раз: так бывает примерно в половине раз.",
            with -> {
                int y = Where.terrain(with.world3, 4730, -3100, Types.OCEAN_FLOOR_WG);

                for (int dx = -40; dx <= 4; dx++) {
                    for (int dz = -6; dz <= 6; dz++) {
                        for (int h = y - 3; h < y; h++) {
                            with.world3.setBlock(new BlockPos(4730 + dx, h, -3100 + dz), Blocks.STONE.defaultBlockState(), 3);
                        }

                        for (int h = y; h <= y + 8; h++) {
                            with.world3.setBlock(new BlockPos(4730 + dx, h, -3100 + dz), Blocks.AIR.defaultBlockState(), 3);
                        }
                    }
                }

                with.onPrepPlace(new BlockPos(4730, y + 8, -3100), 90.0F).then(b -> {
                    onPrepGround(b, 4718, -3100);
                    b.addTag("mcfriend.без_драки");
                    b.bag().setItem(0, new ItemStack(Items.DIRT, 16));
                });
                with.you.setGameMode(GameType.SPECTATOR);
                Husk[] cadaver = new Husk[]{null};
                with.acrossPrep(100, b -> cadaver[0] = small(b, -9, 0));
                with.acrossPrep(900, b -> {
                    if (cadaver[0] != null) {
                        cadaver[0].discard();
                    }
                });
            }
        )
    );
    static final List<Check.Entry> P_9 = List.of(
        new Check.Entry(
            "Бета 9: Найди еды, ты недалеко",
            "Он сыт, вокруг коровы. Нажми R, «Попросить», «Найди еды». Пока он охотится, отойди от места, где стоишь, шагов на 10 (не дальше 20 блоков) и стой.",
            "Приносит мясо и отдаёт его, глядя на тебя, со словами вроде «Держи». Не говорит, что ты убежал.",
            with -> HungerCheck.hunger(with, 9.5, b -> {
                GiftsCheck.sack(b);
                cow2(b);
            })
        ),
        new Check.Entry(
            "Бета 9: Найди еды, ты убежал",
            "Он сыт, вокруг коровы. Нажми R, «Попросить», «Найди еды». Сразу беги от этого места дальше 30 блоков и стой там.",
            "Приходит к тебе с мясом и говорит, что ты убежал, но он тебя нашёл. Отдаёт мясо.",
            with -> HungerCheck.hunger(with, 9.5, b -> {
                GiftsCheck.sack(b);
                cow2(b);
            })
        ),
        new Check.Entry(
            "Бета 9: Найди еды, потом Иди за мной",
            "Он сыт, вокруг коровы. Нажми R, «Попросить», «Найди еды». Когда он убьёт корову и подберёт мясо, нажми R, «Иди за мной».",
            "На «Иди за мной» отвечает, глядя на тебя. Бросает охоту и бежит к тебе: смотрит на тебя или туда, куда бежит, а не на корову. Отдаёт мясо, глядя на тебя, со словами вроде «Держи, что успел». Потом идёт за тобой, пока ты идёшь (встанешь надолго, и «Иди за мной» выключится сама, как обычно).",
            with -> HungerCheck.hunger(with, 9.5, b -> {
                GiftsCheck.sack(b);
                cow2(b);
            })
        ),
        new Check.Entry(
            "Бета 9: Иди за мной, пока ничего не добыл",
            "Он сыт, коровы далеко. Нажми R, «Попросить», «Найди еды». Сразу, пока он ничего не добыл, нажми R, «Иди за мной».",
            "На «Иди за мной» отвечает, глядя на тебя. Бросает охоту и бежит к тебе, глядя на тебя или по дороге, а не на корову. Подходит, говорит, что ничего не успел добыть, и идёт за тобой, пока ты идёшь.",
            with -> HungerCheck.hunger(with, 9.5, b -> {
                GiftsCheck.sack(b);
                cow(b, -40, 0);
                cow(b, -42, 4);
                cow(b, -44, -4);
            })
        )
    );
    static final List<Check.Entry> P_11 = List.of(
        new Check.Entry(
            "Бета 11: забрал брёвна до вопроса",
            "Рядом с тобой сундук, в нём 8 брёвен, что Боря нарубил по «Добудь дерева». Он идёт к тебе спросить, принести ли их. Пока он идёт, открой сундук и забери все брёвна. Когда спросит, нажми R, «Отдай».",
            "Спрашивает, как обычно: он не знает, что ты забрал. На «Отдай» идёт к сундуку, открывает его, видит, что пусто, закрывает, возвращается к тебе и говорит, что сундук пуст.",
            with -> chestWithLogs(with, 8)
        ),
        new Check.Entry(
            "Бета 11: забрал, пока он спрашивает",
            "Рядом с тобой сундук, в нём 8 брёвен Бори. Он подойдёт и спросит, принести ли их. Не отвечай: стой у сундука, открой его и забери все брёвна.",
            "Видел, как ты брал: подходит к сундуку, открывает его, заглядывает, закрывает и говорит, что ты уже забрал. Над полоской больше не «Боря ждёт ответа».",
            with -> chestWithLogs(with, 8)
        ),
        new Check.Entry(
            "Бета 11: забрал часть",
            "Рядом с тобой сундук, в нём 8 брёвен Бори. Пока он идёт к тебе, забери из сундука 5 брёвен, 3 оставь. На его вопрос нажми R, «Отдай».",
            "Спрашивает, как обычно. На «Отдай» идёт к сундуку, открывает, берёт 3 оставшихся бревна и отдаёт тебе.",
            with -> chestWithLogs(with, 8)
        ),
        new Check.Entry(
            "Бета 11: забрал, пока он шёл к сундуку",
            "Рядом с тобой сундук, в нём 8 брёвен Бори. Отойди от сундука блоков на 10 и жди Борю там. Когда спросит, нажми R, «Отдай», и беги к сундуку вперёд него: забери все брёвна, пока он не открыл.",
            "Открывает сундук, видит, что пусто, закрывает, возвращается к тебе и говорит, что сундук пуст. Брёвен не несёт.",
            with -> chestWithLogs(with, 8)
        )
    );
    static final List<Check.Entry> P_3 = List.of(
        new Check.Entry(
            "Бета 3: голем, у Бори кулаки",
            "У тебя железный меч, рядом железный голем. У Бори навык «Бой», меча нет. Ударь голема мечом и отходи от него.",
            "Голем идёт на тебя. Боря кулаками на голема не лезет: не бьёт его и фразу перед дракой не говорит.",
            with -> golem(with, false)
        ),
        new Check.Entry(
            "Бета 3: голем, Боря с алмазным мечом",
            "У тебя железный меч, рядом железный голем. У Бори алмазный меч, алмазная броня и навыки мечей и брони. Бей голема мечом раз в пару секунд, не убегая, чтобы он дрался с тобой, а Боря бил его. Открой окно боя (K) до и после: опыт.",
            "Боря бьёт голема. Пока у голема больше половины здоровья, голем бьёт тебя, а не Борю. Ниже половины может перейти на Борю. Убили голема: у Бори +5 опыта боя.",
            with -> golem(with, true)
        )
    );
    static final List<Check.Entry> P_5 = List.of(
        new Check.Entry(
            "Бета 5: свой дом в деревне",
            "Ты в деревне, Боря рядом. У тебя доски, дверь, сундук. Построй на свободном месте у дороги свой домик: стены, крышу, дверь, внутри сундук. Боря будет рядом.",
            "Когда домик встанет, Боря говорит одну из фраз про свой дом в деревне, например «Свой дом посреди деревни? Хорошо придумал.». Не спрашивает «А это разве не чужой дом?».",
            with -> {
                VillageCheck.Village d3 = VillageCheck.village(with.world3);
                if (d3 != null) {
                    byTakeYour(with.world3, d3.you(), 40);
                    with.onPrepPlace(d3.you(), d3.look2()).then(b -> b.teleportTo(d3.borya().getX() + 0.5, d3.borya().getY(), d3.borya().getZ() + 0.5));
                    youDat(
                        with,
                        new ItemStack(Items.OAK_PLANKS, 64),
                        new ItemStack(Items.OAK_PLANKS, 64),
                        new ItemStack(Items.OAK_DOOR),
                        new ItemStack(Items.CHEST),
                        new ItemStack(Items.TORCH, 4)
                    );
                }
            }
        ),
        new Check.Entry(
            "Бета 5: дом жителя",
            "Ты в деревне, Боря рядом. У тебя сундук и ковёр. Зайди в ближний дом жителя и поставь внутри у стены сундук, рядом ковёр.",
            "Боря говорит про чужой дом, как раньше (например про то, что это дом жителей). Фраз про свой дом в деревне нет.",
            with -> {
                VillageCheck.Village d3 = VillageCheck.village(with.world3);
                if (d3 != null) {
                    byTakeYour(with.world3, d3.you(), 40);
                    with.onPrepPlace(d3.you(), d3.look2()).then(b -> b.teleportTo(d3.borya().getX() + 0.5, d3.borya().getY(), d3.borya().getZ() + 0.5));
                    youDat(with, new ItemStack(Items.CHEST), new ItemStack(Items.RED_CARPET, 4));
                }
            }
        )
    );
    static final List<Check.Entry> P_10 = List.of(
        new Check.Entry(
            "Бета 10: алмаз",
            "Он сыт и ничем не занят. У тебя алмазы. Встань в 2–3 блоках, повернись к нему и кинь один алмаз (Q).",
            "Подбирает, берёт алмаз в руку, смотрит на него, говорит про алмаз с восхищённым лицом, смотрит на тебя и оставляет алмаз себе.",
            with -> valuable(with, new ItemStack(Items.DIAMOND, 4))
        ),
        new Check.Entry(
            "Бета 10: все ценные по очереди",
            "Он сыт. У тебя изумруд, незеритовый слиток, элитры, зачарованное золотое яблоко, тотем. Кидай по одной, глядя на него; следующую, когда он договорит.",
            "Про каждую вещь своя фраза: в руке держит её, лицо восхищения. У элитр лицо вопроса. Все вещи оставляет себе.",
            with -> valuable(
                with,
                new ItemStack(Items.EMERALD),
                new ItemStack(Items.NETHERITE_INGOT),
                new ItemStack(Items.ELYTRA),
                new ItemStack(Items.ENCHANTED_GOLDEN_APPLE),
                new ItemStack(Items.TOTEM_OF_UNDYING)
            )
        ),
        new Check.Entry(
            "Бета 10: второй алмаз сразу",
            "Он сыт. У тебя алмазы. Кинь ему алмаз, дождись фразы. Потом, не дольше чем через минуту, кинь второй.",
            "Про первый говорит. Второй берёт молча и улыбается: про алмаз он говорит не чаще раза в минуту.",
            with -> valuable(with, new ItemStack(Items.DIAMOND, 4))
        ),
        new Check.Entry(
            "Бета 10: золотое яблоко",
            "Он сыт и ни о чём не просит. Кинь ему золотое яблоко (обычное, не зачарованное), глядя на него.",
            "Берёт яблоко в руку, смотрит на него и говорит про золотое яблоко, смотрит на тебя, оставляет себе.",
            with -> valuable(with, new ItemStack(Items.GOLDEN_APPLE, 2))
        )
    );
    static final List<Check.Entry> P_8 = List.of(
        new Check.Entry(
            "Бета 8: ударил у воды",
            "Боря стоит на берегу озера, ты за ним, вода впереди. Ударь его (ЛКМ), чтобы он упал в воду.",
            "В воде «ай» и злое лицо. Вылез: говорит тебе, что ты его столкнул, и всю фразу смотрит на тебя, поворачивается за тобой. Потом минуту злится: сам молчит, вена, а между фразами на тебя не смотрит.",
            with -> byWater(with)
        ),
        new Check.Entry(
            "Бета 8: толкнул в воду",
            "Боря стоит на берегу озера, ты за ним, вода впереди. Не бей: иди прямо в него и толкай, пока он не упадёт в воду.",
            "Так же, как от удара: в воде «ай», вылез, говорит тебе, глядя на тебя, что ты его столкнул, потом минуту злится и между фразами на тебя не смотрит.",
            with -> byWater(with)
        ),
        new Check.Entry(
            "Бета 8: Иди за мной, пока злится",
            "Ударь его в воду, как в 8.1. Когда вылезет и скажет тебе своё, нажми R, «Иди за мной». Потом открой колесо ещё раз.",
            "Отказывает своей фразой про воду, например «Не пойду. Ты меня в воду столкнул.», и пока говорит, смотрит на тебя. За тобой не идёт. Во второй раз кнопки серые: «Боря злится». Через минуту всё снова как обычно.",
            with -> byWater(with)
        ),
        new Check.Entry(
            "Бета 8: Добудь дерева, пока злится",
            "Ударь его в воду, как в 8.1. Когда вылезет и скажет тебе своё, нажми R, «Попросить», «Добудь дерева».",
            "Отказывает своей фразой про воду, например «Сам руби. Я сохну.», глядя на тебя, и дерево не рубит. Потом кнопки серые: «Боря злится».",
            with -> byWater(with)
        ),
        new Check.Entry(
            "Бета 8: Найди еды, пока злится",
            "Ударь его в воду, как в 8.1. Когда вылезет и скажет тебе своё, нажми R, «Попросить», «Найди еды».",
            "Отказывает своей фразой про воду, например «ты меня в воду столкнул. сам ищи еду.», глядя на тебя, и еду не ищет. Потом кнопки серые: «Боря злится».",
            with -> byWater(with)
        )
    );
    static final List<Check.Entry> P_6 = List.of(
        new Check.Entry(
            "Бета 6: значок инструментов",
            "Боря рядом. Открой окно навыков Бори (K) и посмотри на навык инструментов. Если ветка закрыта, посмотри на сам значок в окне.",
            "На значке топор, по бокам лопата и мотыга, кирки нет. Окно открывается и анимации идут, как раньше.",
            with -> HungerCheck.hunger(with, 9.5, b -> {})
        )
    );
    static final List<Check.Entry> P_4 = List.of(
        new Check.Entry(
            "Бета 4: очки есть, брать нечего",
            "В ветке Бори взяты все навыки за очко (инструменты и «Бой»), очков боя нет. Сколько у Бори очков, написано в чате. Постой рядом 30 секунд.",
            "Над полоской нет строки «У Бори есть неиспользованные очки навыков», искр нового очка нет. Если очков 0, проверить нечем: скажи мне.",
            with -> HungerCheck.hunger(with, 9.5, b -> {
                FightProgress.reset();

                for (String id : List.of("и1", "и2", "и3", "и4", "и5", "бой")) {
                    OpenSkills.opens2("borya", id);
                }

                with.you.displayClientMessage(Component.literal("Очков ветки Бори: " + BoryaProgress.points() + ", брать нечего: " + !BoryaProgress.existsWhatTake()), false);
            })
        ),
        new Check.Entry(
            "Бета 4: строка пропадает, когда взял последний",
            "В ветке Бори взяты все навыки за очко, кроме незеритовых инструментов, очков боя нет. Сколько у Бори очков, написано в чате. Постой рядом 10 секунд и посмотри над полоской. Потом открой окно навыков (Л), возьми незеритовые инструменты, закрой окно и постой ещё 10 секунд.",
            "Пока незеритовые не взяты, над полоской раз в 2 секунды строка «У Бори есть неиспользованные очки навыков». Взял их: строка больше не появляется, хотя очки остались. Если очков 0, проверить нечем: скажи мне.",
            with -> HungerCheck.hunger(with, 9.5, b -> {
                FightProgress.reset();

                for (String id : List.of("и1", "и2", "и3", "и4", "бой")) {
                    OpenSkills.opens2("borya", id);
                }

                if (OpenSkills.opens("borya", "и5")) {
                    OpenSkills.againKey("borya", "и5");
                }

                with.you.displayClientMessage(Component.literal("Очков ветки Бори: " + BoryaProgress.points() + ", взять можно: " + BoryaProgress.existsWhatTake()), false);
            })
        )
    );
    public static final List<Check.Entry> DEPARTURE = List.of(
        new Check.Entry(
            "Уход 1: замуровал, он тебя не видит",
            "Боря в земляной коробке, ты у дырки, в руке земля. Заложи дырку и сразу отойди за угол коробки, чтобы он тебя не видел.",
            "Сразу, через стену, говорит тебе «зачем», например «Зачем ты меня закопал?!». Не через 5 секунд и не тогда, когда откроешь.",
            with -> box(with, nothingHere -> {})
        ),
        new Check.Entry(
            "Уход 2: уходит навсегда",
            "Заложи дырку. Когда он выломает её, сразу заложи снова: будет предупреждение. Пока он его говорит, закладывай дыру каждый раз, как он выломает. Когда договорит, дождись, пока выломает, и заложи ещё раз. Потом набери в чате /summon mcfriend:borya.",
            "Пока говорит предупреждение, не уходит. Договорил, ты заложил: останавливается, говорит «Ну, раз тебе настолько не нравится моя компания, оставайся один.» и, только договорив, исчезает с частицами и звуком эндермена, в его место бьёт молния, в чате красная строка «Ты переступил черту. Боря ушёл от тебя навсегда.». /summon его не возвращает. Следующая сцена O вернёт его: мир мусорный.",
            with -> box(with, nothingHere -> {})
        ),
        new Check.Entry(
            "Уход 3: ты запрыгнул к нему",
            "Заложи дырку. Когда он скажет «зачем», сцена сама поставит тебя к нему внутрь: как будто ты запрыгнул к нему в укрытие. Стой там.",
            "Говорит фразу про укрытие, например «А, так это укрытие! Так бы сразу и сказал.». Больше не злится, стену не ломает. Ни предупреждения, ни ухода.",
            with -> box(
                with,
                b -> Check.wait2(
                    who2 -> who2.met().met2(Lines.WALLED_WHY) > 0,
                    who2 -> Check.acrossPrep(40, toward -> with.you.teleportTo(with.world3, 4649.5, Math.floor(toward.getY()), -3100.5, 90.0F, 0.0F))
                )
            )
        ),
        new Check.Entry(
            "Уход 4: зомби рядом",
            "Заложи дырку. Он начнёт ломать. Рядом стоит кадавр (не двигается). Когда Боря выломает блок, заложи дыру снова.",
            "Предупреждения нет: ты закрывал дыру от злого. Боря ломает дальше и выходит.",
            with -> box(
                with,
                b -> {
                    ServerLevel world3 = (ServerLevel)b.level();
                    BlockPos where = b.blockPosition().offset(6, 0, 6);
                    Husk cadaver = (Husk)EntityType.HUSK
                        .spawn(
                            world3, new BlockPos(where.getX(), world3.getHeight(Types.MOTION_BLOCKING_NO_LEAVES, where.getX(), where.getZ()), where.getZ()), MobSpawnType.COMMAND
                        );
                    if (cadaver != null) {
                        cadaver.setNoAi(true);
                        cadaver.setPersistenceRequired();
                    }
                }
            )
        ),
        new Check.Entry(
            "Уход 5: строишь рядом",
            "Заложи дырку. Пока он ломает, ставь землю вокруг коробки, но не в его дыру и не за ней.",
            "Предупреждения нет: в проход ты не ставил. Он ломает и выходит.",
            with -> box(with, b -> {})
        ),
        new Check.Entry(
            "Уход 6: два блока разом",
            "Заложи дырку. Когда он выломает блок, быстро, за 2–3 секунды, поставь два блока: в его дыру и в клетку сразу за ней.",
            "Одно предупреждение, не уход: два блока одним махом считаются за один раз.",
            with -> box(with, b -> {})
        ),
        new Check.Entry(
            "Уход 7: закрыл выход, пока он выходит",
            "Заложи дырку. Он выломает её и пойдёт наружу: как только шагнёт к дыре, поставь землю на траву прямо перед дырой.",
            "Будет предупреждение: блок в его проходе. Сразу ломает твою землю и выходит. Не стоит 20 секунд и не ломает стену сбоку.",
            with -> box(with, b -> {})
        )
    );
    static final List<Check.Entry> ITEM = Stream.of(P_14, P_9, P_11, P_3, P_5, P_10, P_8, P_4, P_6).flatMap(Collection::stream).toList();

    private BetaCheck() {
    }

    static void byTakeYour(ServerLevel world3, BlockPos center, int radius) {
        Placed mark = Placed.of(world3);
        long[] your = mark.nearby(center, radius);
        int removedCount = 0;

        for (int passageWay = 0; passageWay < 2; passageWay++) {
            for (long toward : your) {
                BlockPos p = BlockPos.of(toward);
                BlockState what = world3.getBlockState(p);
                if (!what.isAir() && passageWay == 0 != what.isCollisionShapeFullBlock(world3, p)) {
                    if (world3.getBlockEntity(p) instanceof Container boxN) {
                        boxN.clearContent();
                    }

                    world3.setBlock(p, Blocks.AIR.defaultBlockState(), 3);
                    removedCount++;
                }
            }
        }

        for (long toward : your) {
            mark.tookOff(BlockPos.of(toward));
        }

        McFriend.LOGGER.info("ПРОВЕРКА | у деревни убрал твоих блоков прошлых сцен: {}", removedCount);
    }

    private static void onPrepGround(BoryaEntity b, int x, int z) {
        ServerLevel world3 = (ServerLevel)b.level();
        b.teleportTo(x + 0.5, world3.getHeight(Types.MOTION_BLOCKING_NO_LEAVES, x, z), z + 0.5);
    }

    private static Husk small(BoryaEntity b, int dx, int dz) {
        ServerLevel world3 = (ServerLevel)b.level();
        int x = b.getBlockX() + dx;
        int z = b.getBlockZ() + dz;
        Husk cadaver = (Husk)EntityType.HUSK.create(world3);
        if (cadaver == null) {
            return null;
        }

        cadaver.setBaby(true);
        cadaver.moveTo(x + 0.5, world3.getHeight(Types.MOTION_BLOCKING_NO_LEAVES, x, z), z + 0.5, 0.0F, 0.0F);
        cadaver.setPersistenceRequired();
        cadaver.setTarget(b);
        world3.addFreshEntity(cadaver);
        return cadaver;
    }

    private static void cow(BoryaEntity b, int dx, int dz) {
        ServerLevel world3 = (ServerLevel)b.level();
        int x = b.getBlockX() + dx;
        int z = b.getBlockZ() + dz;
        EntityType.COW.spawn(world3, new BlockPos(x, world3.getHeight(Types.MOTION_BLOCKING_NO_LEAVES, x, z), z), MobSpawnType.COMMAND);
    }

    private static void cow2(BoryaEntity b) {
        cow(b, -10, 2);
        cow(b, -12, -4);
        cow(b, -14, 6);
        cow(b, -16, 0);
        cow(b, -18, 4);
    }

    private static void youDat(Check.Scene with, ItemStack... what) {
        Inventory inventoryRef = with.you.getInventory();

        for (int i = 0; i < what.length; i++) {
            inventoryRef.setItem((inventoryRef.selected + i) % 9, what[i]);
        }
    }

    private static void chestWithLogs(Check.Scene with, int log) {
        HungerCheck.hunger(with, 9.5, b -> {
            ServerLevel world3 = (ServerLevel)b.level();
            BlockPos you = with.you.blockPosition();
            int y = Where.terrain(world3, you.getX(), you.getZ() - 2, Types.OCEAN_FLOOR_WG);

            for (int h = y; h <= y + 4; h++) {
                BlockPos p = new BlockPos(you.getX(), h, you.getZ() - 2);
                if (world3.getBlockEntity(p) instanceof ChestBlockEntity OLD) {
                    OLD.clearContent();
                }

                world3.setBlock(p, Blocks.AIR.defaultBlockState(), 3);
            }

            BlockPos where = new BlockPos(you.getX(), y, you.getZ() - 2);
            world3.setBlock(where, Blocks.CHEST.defaultBlockState(), 3);
            if (world3.getBlockEntity(where) instanceof ChestBlockEntity boxN) {
                boxN.clearContent();
                boxN.setItem(0, new ItemStack(Items.OAK_LOG, log));
            }

            onPrepGround(b, you.getX() - 14, you.getZ());
            Request r2 = new Request(with.you.getUUID(), you);
            r2.howMany = log;
            r2.chopped = log;
            r2.chest = where.immutable();
            r2.inChest = log;
            r2.step2 = Request.Step.REPORT;
            b.firewood(r2);
        });
    }

    private static void golem(Check.Scene with, boolean strongValue) {
        FightProgress.reset();
        OpenSkills.opens2("borya", "бой");
        if (strongValue) {
            for (String skill : List.of("м1", "м2", "м3", "м4", "б1", "б2", "б3", "б4")) {
                OpenSkills.opens2("fight", skill);
            }
        }

        HungerCheck.hunger(with, 9.5, b -> {
            ServerLevel world3 = (ServerLevel)b.level();
            youDat(with, new ItemStack(Items.IRON_SWORD));
            if (strongValue) {
                b.bag().setItem(0, new ItemStack(Items.DIAMOND_SWORD));
                b.setItemSlot(EquipmentSlot.HEAD, new ItemStack(Items.DIAMOND_HELMET));
                b.setItemSlot(EquipmentSlot.CHEST, new ItemStack(Items.DIAMOND_CHESTPLATE));
                b.setItemSlot(EquipmentSlot.LEGS, new ItemStack(Items.DIAMOND_LEGGINGS));
                b.setItemSlot(EquipmentSlot.FEET, new ItemStack(Items.DIAMOND_BOOTS));
            }

            BlockPos you = with.you.blockPosition();
            int x = you.getX() - 6;
            int z = you.getZ() + 3;
            IronGolem golem = (IronGolem)EntityType.IRON_GOLEM.create(world3);
            if (golem != null) {
                golem.moveTo(x + 0.5, world3.getHeight(Types.MOTION_BLOCKING_NO_LEAVES, x, z), z + 0.5, 0.0F, 0.0F);
                golem.setPersistenceRequired();
                world3.addFreshEntity(golem);
            }
        });
    }

    private static void valuable(Check.Scene with, ItemStack... what) {
        HungerCheck.hunger(with, 9.5, b -> {
            GiftsCheck.sack(b);
            b.valuable().withoutBreakTime();
            youDat(with, what);
        });
    }

    private static void byWater(Check.Scene with) {
        with.byLake(4600, -3150);
        int y = with.world3.getHeight(Types.MOTION_BLOCKING_NO_LEAVES, 4603, -3171);
        BlockPos shore = new BlockPos(4603, y, -3169);
        with.onPrepPlace(new BlockPos(4603, y, -3171), 0.0F).then(b -> {
            b.teleportTo(shore.getX() + 0.5, shore.getY(), shore.getZ() + 0.5);
            b.setYRot(0.0F);
            b.setYHeadRot(0.0F);
        });
        Check.wait2(b -> {
            if (!b.isInWater() && b.hurtTime <= 0) {
                if (b.position().distanceTo(Vec3.atBottomCenterOf(shore)) > 2.0) {
                    b.stop();
                    b.teleportTo(shore.getX() + 0.5, shore.getY(), shore.getZ() + 0.5);
                }

                return false;
            } else {
                return true;
            }
        }, b -> {});
    }

    private static void box(Check.Scene with, Consumer<BoryaEntity> more) {
        ServerLevel world3 = with.world3;
        int y = Where.terrain(world3, 4650, -3100, Types.OCEAN_FLOOR_WG);
        Placed mark = Placed.of(world3);

        for (int dx = -4; dx <= 8; dx++) {
            for (int dz = -4; dz <= 4; dz++) {
                world3.setBlock(new BlockPos(4650 + dx, y - 1, -3100 + dz), Blocks.GRASS_BLOCK.defaultBlockState(), 3);

                for (int h = y; h <= y + 5; h++) {
                    world3.setBlock(new BlockPos(4650 + dx, h, -3100 + dz), Blocks.AIR.defaultBlockState(), 3);
                }
            }
        }

        for (int dx = -2; dx <= 2; dx++) {
            for (int dz = -2; dz <= 2; dz++) {
                for (int h = y; h <= y + 3; h++) {
                    boolean wall = Math.abs(dx) == 2 || Math.abs(dz) == 2;
                    boolean hole = dx == 2 && dz == 0 && h < y + 2;
                    if ((h >= y + 3 || wall) && !hole) {
                        BlockPos where = new BlockPos(4650 + dx, h, -3100 + dz);
                        world3.setBlock(where, Blocks.DIRT.defaultBlockState(), 3);
                        mark.noteDown(where);
                    }
                }
            }
        }

        with.onPrepPlace(new BlockPos(4655, y, -3100), 90.0F).then(b -> {
            b.teleportTo(4650.5, y, -3099.5);
            WalledIn.hold(b);
            more.accept(b);
        });
        youDat(with, new ItemStack(Items.DIRT, 64));
    }
}
