package net.donila.friend.debug;

import java.util.List;
import java.util.function.Consumer;
import net.donila.friend.McFriend;
import net.donila.friend.diary.Where;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.home.HomeMemory;
import net.donila.friend.talk.Lines;
import net.donila.friend.task.Eat;
import net.donila.friend.task.Fish;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction.Axis;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Container;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.NetherPortalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap.Types;
import net.minecraft.world.phys.AABB;

public final class HungerCheck {
    private static final int X = 4650;
    private static final int Z = -3100;
    private static final BlockPos HOME = new BlockPos(4423, 0, -3103);
    public static final List<Check.Entry> ITEM = List.of(
        new Check.Entry(
            "Голод: ест своё",
            "Стой и смотри. Он голоден, в кармане 3 хлеба.",
            "Достаёт хлеб и ест, со звуком. Съест два, третий оставит.",
            with -> hunger(with, 4.0, b -> b.bag().setItem(0, new ItemStack(Items.BREAD, 3)))
        ),
        new Check.Entry(
            "Голод: просит, ты даёшь хлеб",
            "Он голоден, еды нет нигде. У тебя 3 хлеба. Он спросит еду: брось ему хлеб (Q).",
            "Спрашивает «есть что поесть?», над полоской «Боря ждёт ответа: нажми R», в чате кнопок нет. Подбирает хлеб, ест, говорит спасибо.",
            with -> hunger(with, 4.0, b -> {
                b.addTag("голод_без_обхода");
                youDat(b, new ItemStack(Items.BREAD, 3));
            })
        ),
        new Check.Entry(
            "Голод: просит, ты отказал",
            "Он голоден, еды нет нигде. Он спросит еду: нажми R и выбери в колесе «Нет».",
            "Говорит «ну ладно...». Потом 5 минут не просит.",
            with -> hunger(with, 4.0, b -> b.addTag("голод_без_обхода"))
        ),
        new Check.Entry(
            "Голод: даёшь не еду",
            "Он голоден, еды нет нигде. У тебя палка. Он спросит еду: брось ему палку (Q).",
            "Кидает палку обратно, говорит «это не еда» и спрашивает ещё раз.",
            with -> hunger(with, 4.0, b -> {
                b.addTag("голод_без_обхода");
                youDat(b, new ItemStack(Items.STICK));
            })
        ),
        new Check.Entry(
            "Голод: сундук дома",
            "Домик за ним. В сундуке хлеб, золотое яблоко и гнилая плоть. Он голоден, в кармане пусто. Смотри.",
            "Идёт в дом к сундуку, открывает, берёт хлеб, ест. Золотое яблоко и гнилую плоть не трогает.",
            with -> with.home(HOME).floor(HOME.getX() + 14, HOME.getZ(), 5).acrossPrep(1, b -> {
                satiety(b, 4.0);
                withoutBeast(b);
                chest(b);
            })
        ),
        new Check.Entry(
            "Голод: охота",
            "Он голоден, еды нет. Впереди две коровы. Смотри.",
            "Бежит к корове, бьёт кулаками, подбирает мясо и кожу, ест сырое. Если мяса мало, идёт ко второй.",
            with -> hunger(with, 4.0, b -> {
                cow(b, -10, 2, false);
                cow(b, -12, -4, false);
            })
        ),
        new Check.Entry(
            "Голод: в загоне не трогает",
            "Он голоден, еды нет. Рядом корова в загоне, дальше вольная. Смотри.",
            "Корову в загоне не трогает. Идёт к вольной и добывает её.",
            with -> hunger(with, 4.0, b -> {
                cow(b, -7, 0, true);
                cow(b, -16, -5, false);
            })
        ),
        new Check.Entry(
            "Голод: в дождь не охотится",
            "Идёт дождь. Он голоден, еды нет, рядом корова. Отойди от него блоков на 15 и подожди, пока он спрячется. Потом подойди к его укрытию.",
            "На охоту не идёт, прячется под крышу или дерево. Пока ты далеко, не просит. Подошёл к укрытию ближе 6 блоков: просит еду.",
            with -> hunger(with, 4.0, b -> {
                b.getServer().overworld().setWeatherParameters(0, 24000, true, false);
                ((ServerLevel)b.level()).setRainLevel(1.0F);
                Check.weatherYouDat(b.getServer(), true);
                cow(b, -8, 0, false);
            })
        ),
        new Check.Entry(
            "Голод: пустой живот",
            "Он совсем голоден, здоровье 5. Он спросит еду: нажми R и выбери «Нет». Подожди минуту.",
            "В чате один раз: «Боря голоден и может упасть в обморок». Когда сытость дойдёт до 0, здоровье тает до половины сердечка и не ниже.",
            with -> hunger(with, 0.5, b -> {
                b.addTag("голод_без_обхода");
                b.setHealth(5.0F);
            })
        ),
        new Check.Entry(
            "Голод: ты подобрал его добычу",
            "Он голоден, корова стоит вплотную к тебе. Стой рядом: когда он её добудет, мясо подберётся тобой раньше него. Нажми R, «Нет». Потом R, «Иди за мной».",
            "«Эй! Это моя добыча!», подходит и просит. «Нет»: бурчит, минуту злится и на тебя не смотрит. «Иди за мной» не слушает, отказывает своей фразой. Бросил бы мясо: ест и радуется.",
            with -> hunger(with, 4.0, b -> cow(b, 2, 0, false))
        ),
        new Check.Entry(
            "Голод: с «Иди за мной» ты убежал",
            "«Иди за мной» нажата, он голоден, корова в 10 блоках от него. Как только он пойдёт за ней, беги прочь блоков на 80 и стой к нему спиной.",
            "Ты успел убежать дальше 60 блоков: поел и появился у тебя за спиной, незаметно. Ближе: прибежал сам. «Всё, поел» говорит, уже когда рядом с тобой.",
            with -> hunger(with.behindByYou(), 4.0, b -> cow(b, 0, 10, false))
        ),
        new Check.Entry(
            "Голод: зверей рядом нет, ты рядом",
            "Он голоден, еды нет, зверей ближе 64 блоков нет. Корова в 100 блоках от него, на суше. Стой на месте и смотри.",
            "Обходит округу вокруг тебя, не дальше 64 блоков от тебя. Находит корову, добывает и ест.",
            with -> hunger(with, 4.0, b -> cowInFar(b, 100))
        ),
        new Check.Entry(
            "Голод: зверей нет, тебя рядом нет",
            "Он голоден, еды нет, зверей нет совсем, дома нет. Он в 100 блоках к западу от тебя. Жди на месте, это минуты 3.",
            "Обходит округу вокруг себя, никого не находит и идёт к тебе. Пришёл: просит еду. Найдёт по дороге зверя: добудет и наестся, это тоже верно.",
            with -> with.floor(4780, -3100, 100).acrossPrep(1, b -> {
                b.addTag("голод_без_жребия");
                withoutFence(b);
                satiety(b, 4.0);
                withoutBeast(b);
            })
        ),
        new Check.Entry(
            "Голод: совсем голоден, дом далеко",
            "Сытость 2,5. Его домик с хлебом в сундуке в 220 блоках к западу. Он в 80 блоках к западу от тебя, тебя рядом нет. Смотри издали или иди за ним.",
            "Сразу идёт домой, по дороге ищет зверей. Дома берёт хлеб из сундука и ест.",
            with -> with.home(HOME).floor(4650, -3100, 80).acrossPrep(1, b -> {
                b.addTag("голод_без_жребия");
                withoutFence(b);
                satiety(b, 2.5);
                withoutBeast(b);
                chest(b);
            })
        )
    );
    static final List<Check.Entry> AFTER = List.of(
        new Check.Entry(
            "Голод: Найди еды",
            "Он сыт. Вокруг пять коров. Нажми R и выбери «Попросить», потом «Найди еды». Стой и смотри.",
            "Отвечает, что сходит, и идёт охотиться. Добывает несколько коров (мяса 4–7 кусков, бывает и меньше). Возвращается к тебе, говорит «держи» или похожее и кидает тебе мясо на этом слове. Сам добытое не ест, пока не голоден.",
            with -> hunger(with, 8.0, b -> {
                cow(b, -10, 2, false);
                cow(b, -12, -4, false);
                cow(b, -14, 6, false);
                cow(b, -9, -8, false);
                cow(b, -16, 0, false);
            })
        ),
        new Check.Entry(
            "Голод: даёшь не еду, в руке",
            "Он голоден, еды нет нигде. У тебя земля. Он спросит еду через 10 секунд после того, как ты промолчишь, напомнит. Брось ему землю (Q).",
            "Берёт землю в левую руку, вытягивает руку и глядит на неё, говорит, что это не еда, и только потом кидает тебе. Первый раз спрашивает, ждёт 10 секунд и напоминает; после напоминания ждёт 30.",
            with -> hunger(with, 4.0, b -> {
                b.addTag("голод_без_обхода");
                youDat(b, new ItemStack(Items.DIRT));
            })
        )
    );
    private static final int PORTAL = 4;
    private static final int[] caseName = new int[5];
    private static final int PLATFORM = 8;
    static final List<Check.Entry> LINE_SPOKEN = List.of(
        new Check.Entry(
            "Голод: ты отказал",
            "Он голоден, еды нет. Он спросит еду: нажми R, «Нет».",
            "Грустная фраза вроде «ладно, сам поищу», глядя на тебя.",
            with -> hunger(with, 4.0, b -> b.addTag("голод_без_обхода"))
        ),
        new Check.Entry(
            "Голод: дал еду",
            "Он голоден, у тебя хлеб и золотое яблоко. Он спросит еду: брось хлеб (Q). Нажми клавишу ещё раз и брось золотое яблоко.",
            "За хлеб радостное спасибо, ест. За золотое яблоко своя фраза: бережёт его, не ест.",
            with -> hunger(with, 4.0, b -> {
                b.addTag("голод_без_обхода");
                youDat(b, new ItemStack(Items.BREAD, 2));
                youDat(b, new ItemStack(Items.GOLDEN_APPLE));
            })
        ),
        new Check.Entry(
            "Голод: отдаёт тебе свою",
            "Он сыт, у него хлеб. Твоя полоска еды почти пустая. Стой рядом и смотри.",
            "Говорит «держи» или «ща! погодь!» и кидает тебе хлеб ровно на слове «держи», «на», «вот»; без такого слова — когда договорил.",
            with -> hunger(with, 9.0, b -> {
                b.bag().setItem(0, new ItemStack(Items.BREAD, 5));
                Player you = b.level().getNearestPlayer(b, 32.0);
                if (you != null) {
                    you.getFoodData().setFoodLevel(4);
                }
            })
        ),
        new Check.Entry(
            "Голод: охота, добыл, сырое",
            "Он голоден, кнопки нет, впереди две коровы. Смотри.",
            "Говорит, что идёт охотиться. Добыв последнего зверя, «есть!» или похожее. Ест сырое, иногда ворчит, что сырое.",
            with -> hunger(with, 4.0, b -> {
                cow(b, -10, 2, false);
                cow(b, -12, -4, false);
            })
        ),
        new Check.Entry(
            "Голод: зверь в воде",
            "Он голоден, корова в пруду в 9 блоках. Смотри.",
            "В воду за ней не лезет, фраза про воду. Если добыл её с берега, а мясо упало в воду, через 5 секунд бросает мясо и говорит про мясо в воде.",
            with -> hunger(with, 4.0, b -> {
                ServerLevel world3 = (ServerLevel)b.level();
                int x0 = b.getBlockX() - 9;
                int z0 = b.getBlockZ();
                int y = world3.getHeight(Types.MOTION_BLOCKING_NO_LEAVES, x0, z0);

                for (int dx = -2; dx <= 2; dx++) {
                    for (int dz = -2; dz <= 2; dz++) {
                        world3.setBlock(new BlockPos(x0 + dx, y - 1, z0 + dz), Blocks.WATER.defaultBlockState(), 3);
                        world3.setBlock(new BlockPos(x0 + dx, y - 2, z0 + dz), Blocks.WATER.defaultBlockState(), 3);
                    }
                }

                EntityType.COW.spawn(world3, new BlockPos(x0, y - 1, z0), MobSpawnType.COMMAND);
            })
        ),
        new Check.Entry(
            "Голод: не добраться до зверя",
            "Он голоден, блоков у него нет. Каждое нажатие клавиши: новый случай. Корова на каменном столбе, в яме, на островке за водой; потом так же свинья, овца, курица. Какой случай, пишет чат.",
            "Подходит, не может добраться и говорит фразу про этого зверя и про то, где он: выше, ниже или за преградой. Зверь остаётся там, цел.",
            with -> {
                int toward = caseName[0]++ % 12;
                EntityType<? extends Animal>[] beast = new EntityType[]{EntityType.COW, EntityType.PIG, EntityType.SHEEP, EntityType.CHICKEN};
                String[] place2 = new String[]{"выше", "ниже", "за преградой"};
                String where = place2[toward % 3];
                EntityType<? extends Animal> who2 = beast[toward / 3];
                hunger(with, 4.0, b -> {
                    unreachable(b, who2, where);
                    Player you = b.level().getNearestPlayer(b, 32.0);
                    if (you != null) {
                        you.displayClientMessage(Component.literal("Случай: " + who2.getDescription().getString() + ", " + where), false);
                    }
                });
            }
        ),
        new Check.Entry(
            "Голод: Найди еды, разные случаи",
            "Каждое нажатие клавиши — новый случай, название в чате: дождь; зверей нет; он голоден; у тебя полный инвентарь; ты убегаешь. В каждом нажми R, «Попросить», «Найди еды».",
            "Дождь: «после дождя схожу», идёт, когда кончится. Зверей нет: два круга, второй шире, «прости, ничего не нашёл». Голоден: съедает кусок и говорит. Полный инвентарь: «положу тут». Убежал дальше 30 блоков: «еле нашёл тебя».",
            with -> {
                int toward = caseName[1]++ % 5;
                String[] name = new String[]{"дождь", "зверей нет", "он голоден", "полный инвентарь", "убеги, пока он ходит"};
                hunger(with, toward == 2 ? 3.5 : 8.0, b -> {
                    ServerLevel world3 = (ServerLevel)b.level();
                    Player you = world3.getNearestPlayer(b, 32.0);
                    if (toward != 1) {
                        cow(b, -10, 2, false);
                        cow(b, -12, -4, false);
                        cow(b, -14, 6, false);
                    }

                    if (toward == 0) {
                        world3.getServer().overworld().setWeatherParameters(0, 6000, true, false);
                    }

                    if (toward == 3 && you != null) {
                        for (int i = 0; i < 40; i++) {
                            you.getInventory().add(new ItemStack(Items.DIRT, 64));
                        }
                    }

                    if (you != null) {
                        you.displayClientMessage(Component.literal("Случай: " + name[toward]), false);
                    }
                });
            }
        ),
        new Check.Entry(
            "Голод: Найди еды, обижен",
            "Каждое нажатие клавиши — новый случай, название в чате: обижен за удары, за стену, за добычу. Нажми R, «Попросить», «Найди еды».",
            "Отказывает своей фразой на каждую обиду: про удары, про стену, про добычу.",
            with -> {
                int toward = caseName[2]++ % 3;
                hunger(with, 8.0, b -> {
                    long to = b.level().getGameTime() + 2400L;
                    if (toward == 0) {
                        b.hurtTo(to);
                    } else if (toward == 1) {
                        b.hurtBehindWall(to);
                    } else {
                        b.hurtBehindMines(to);
                    }

                    Player you = b.level().getNearestPlayer(b, 32.0);
                    if (you != null) {
                        you.displayClientMessage(Component.literal("Случай: обижен " + (toward == 0 ? "за удары" : (toward == 1 ? "за стену" : "за добычу"))), false);
                    }
                });
            }
        ),
        new Check.Entry(
            "Голод: с кнопкой",
            "«Иди за мной» нажата. Каждое нажатие клавиши: новый случай, какой, пишет чат. Всё время иди куда-нибудь, не стой: постоишь на месте полминуты, и «Иди за мной» выключится сама. «Чуть голоден»: иди с ним минуту, первый раз он забурчит через 30–60 секунд. «Голоднее»: рядом корова; пока он ест, ходи неподалёку, а вернётся к тебе, иди куда-нибудь подальше: после еды полминуты стоянки он считает заново.",
            "Чуть голоден: бурчит на ходу и идёт за тобой дальше, потом бурчит раз в 2–3 минуты. Голоднее: «схожу поесть, догоню», уходит к корове, добывает и ест, а вернувшись к тебе, «всё, поел», и идёт за тобой дальше.",
            with -> {
                int toward = caseName[3]++ % 2;
                hunger(with, toward == 0 ? 6.0 : 4.0, b -> {
                    if (toward == 1) {
                        cow(b, -10, 2, false);
                    }

                    caseName(b, toward == 0 ? "чуть голоден" : "голоднее, рядом корова");
                }).behindByYou();
            }
        ),
        new Check.Entry(
            "Голод: ты ешь",
            "Он чуть голоден, у тебя хлеб. Съешь хлеб рядом с ним: держи ПКМ.",
            "Пока ты ешь, просит кусочек. Еду у тебя сам не просит: голоден ещё не так сильно.",
            with -> hunger(with, 6.0, b -> {
                youDat(b, new ItemStack(Items.BREAD, 3));
                Player you = b.level().getNearestPlayer(b, 32.0);
                if (you != null) {
                    you.getFoodData().setFoodLevel(14);
                }
            })
        ),
        new Check.Entry(
            "Голод: золотое от беды, чат",
            "Каждое нажатие клавиши: новый случай, какой, пишет чат. «Золотое яблоко»: у него золотое яблоко, через 5 секунд здоровья у него станет мало, смотри на него. «Совсем голоден»: он спросит еду, нажми R и выбери «Нет», потом подожди минуту.",
            "Золотое яблоко: съедает его и говорит про это. Совсем голоден: в чате красным «Боря очень голоден. Если не поест, упадёт в обморок.»",
            with -> {
                int toward = caseName[4]++ % 2;
                hunger(with, toward == 0 ? 8.0 : 0.2, b -> {
                    if (toward == 0) {
                        b.bag().setItem(0, new ItemStack(Items.GOLDEN_APPLE));
                    } else {
                        b.addTag("голод_без_обхода");
                    }

                    caseName(b, toward == 0 ? "золотое яблоко" : "совсем голоден");
                });
                if (toward == 0) {
                    with.acrossPrep(100, b -> b.setHealth(5.0F));
                }
            }
        )
    );
    private static final BlockPos CAVE = new BlockPos(4373, 58, -3113);
    public static final List<Check.Entry> ENTRY_23 = List.of(
        new Check.Entry(
            "Огонь: пруд рядом",
            "Боря сыт и стоит перед тобой, за ним в 4 блоках пруд в кольце из чёрного камня. Через 2 секунды Боря загорится. Стой и смотри.",
            "Молча бежит к пруду, у края не мнётся, в воде мяукает «ай» и гаснет. Потом возвращается к своему делу.",
            with -> fire(with, HungerCheck.POND_NEARBY).acrossPrep(40, HungerCheck::setFire)
        ),
        new Check.Entry(
            "Огонь: с «Иди за мной»",
            "«Иди за мной» нажата, ты стоишь, Боря рядом, слева пруд в кольце из чёрного камня. Через 2 секунды Боря загорится. Стой на месте.",
            "Бежит в пруд, гаснет и сразу возвращается к тебе. «Иди за мной» не выключилась.",
            with -> fire(with, HungerCheck.POND_BY_YOU_DAT).behindByYou().acrossPrep(40, HungerCheck::setFire)
        ),
        new Check.Entry(
            "Огонь: дождь, под навесом",
            "Идёт дождь. Боря стоит под навесом из бирюзовых досок, пруда нет. Через 3 секунды он загорится. Стой и смотри.",
            "Выходит из-под навеса под дождь и сразу гаснет.",
            with -> fire(with, null).acrossPrep(1, b -> {
                canopy((ServerLevel)b.level());
                b.getServer().overworld().setWeatherParameters(0, 24000, true, false);
                ((ServerLevel)b.level()).setRainLevel(1.0F);
                Check.weatherYouDat(b.getServer(), true);
            }).acrossPrep(60, HungerCheck::setFire)
        ),
        new Check.Entry(
            "Огонь: пруд далеко",
            "Боря сыт и стоит перед тобой, за ним в 12 блоках пруд. Через 2 секунды Боря загорится.",
            "До пруда больше 8 шагов: в воду не бежит, горит, как раньше.",
            with -> fire(with, HungerCheck.POND_FAR).acrossPrep(40, HungerCheck::setFire)
        )
    );
    private static final int FIRE_X = 4810;
    private static final int FIRE_Z = -3260;
    static final BlockPos POND_NEARBY = new BlockPos(4799, 0, -3260);
    static final BlockPos POND_BY_YOU_DAT = new BlockPos(4806, 0, -3265);
    static final BlockPos POND_FAR = new BlockPos(4790, 0, -3260);
    static final BlockPos POND_BRAWL = new BlockPos(4797, 0, -3255);
    private static final List<BlockPos> POND = List.of(POND_NEARBY, POND_BY_YOU_DAT, POND_FAR, POND_BRAWL);
    public static final List<Check.Entry> ENTRY_22 = List.of(
        new Check.Entry(
            "Рыба: «я в деле»",
            "Боря сыт и стоит рядом. Через секунду он скажет «…смотря сколько дашь рыбы». В руке у тебя треска: брось одну Боре (Q), глядя на него. Когда он договорит, брось вторую.",
            "Поднимает рыбу, держит её в вытянутой руке перед собой и смотрит на неё около 3 секунд, потом следит за тобой около 2 секунд и говорит «Я в деле.». Всё это время лицо с прищуром. Вторую рыбу молча кладёт в карман.",
            with -> hunger(with, 10.0, HungerCheck::withSwordInSack).acrossPrep(1, HungerCheck::crackleIntoHand).acrossPrep(20, HungerCheck::sayAboutItFish)
        ),
        new Check.Entry(
            "Рыба: просит еду",
            "Боря голоден, еды и зверей нет. Когда он попросит еду, скажет и «…смотря сколько дашь рыбы». Брось ему треску (Q), глядя на него.",
            "Это ответ на просьбу: ест и говорит спасибо, без «Я в деле.».",
            with -> hunger(with, 4.0, b -> b.addTag("голод_без_обхода"))
                .acrossPrep(1, HungerCheck::crackleIntoHand)
                .whenName(b -> b.tasks().current() instanceof Eat food && food.asked3(), HungerCheck::sayAboutItFish)
        )
    );
    public static final List<Check.Entry> ENTRY_52 = List.of(
        new Check.Entry(
            "Голод: ты за стеной",
            "Поле, Боря голоден, еды и зверей нет. Между вами каменная стена. Стой на месте и жди.",
            "Через стену еду не просит. Обходит стену, встаёт там, откуда тебя видно, и только тогда просит.",
            with -> behindWall(with, Blocks.STONE_BRICKS)
        ),
        new Check.Entry(
            "Голод: «всё, поел», ты ходишь вокруг",
            "«Иди за мной» нажата, он голоден, корова в 10 блоках от него. Стой и жди: он сходит поесть и вернётся к тебе. Когда скажет «всё, поел», обойди его, не дальше 3 блоков.",
            "Пока звучит «всё, поел», он смотрит на тебя и поворачивает голову за тобой до конца фразы, а не в сторону. Отойдёшь дальше 5 блоков: глянет секунду и пойдёт за тобой, договаривая на ходу.",
            with -> hunger(with, 4.0, b -> cow(b, -10, 2, false)).behindByYou()
        ),
        new Check.Entry(
            "Голод: ты за стеклом",
            "То же поле и то же, но стена стеклянная. Стой на месте и жди.",
            "Сквозь стекло тебя видно: просит сразу, из-за стекла, стену не обходит.",
            with -> behindWall(with, Blocks.GLASS)
        )
    );
    public static final List<Check.Entry> ENTRY_49_50 = List.of(
        new Check.Entry(
            "Голод: ты отказал, потом снова",
            "Он голоден, еды нет. Он спросит еду: нажми R и выбери «Нет». Стой рядом и жди. 5 минут ждать не надо: в этой сцене он спросит снова через 25 секунд.",
            "Второй раз просит обычной фразой, как в первый, например «есть что поесть?». Не «наконец-то!» и не «где ты был?»: ты ведь был рядом.",
            with -> hunger(with, 4.0, b -> {
                b.addTag("голод_без_обхода");
                b.addTag("голод_просит_быстро");
                b.addTag("голод_ждал_быстро");
            })
        ),
        new Check.Entry(
            "Голод: прошлый раз без тебя",
            "Он в 130 блоках к западу от тебя, за озером, голоден, рядом с ним две коровы. Стой на месте, пока в чате не будет «Боря поел»: корову он добудет сам. Потом иди к нему. Когда подойдёшь, он снова проголодается: это делает сцена.",
            "Пока ты далеко, добывает корову и ест. Ты подошёл, он снова голоден и просит обычной фразой, например «есть что поесть?». Не «наконец-то!» и не «где ты был?»: этот голод начался при тебе.",
            with -> {
                withoutHome(with.world3);
                withoutBuilding(with.world3);
                withoutPortal(with.world3);
                with.floor(4780, -3100, 133).acrossPrep(1, b -> {
                    b.addTag("голод_без_жребия");
                    b.addTag("голод_без_обхода");
                    b.addTag("голод_ждал_быстро");
                    withoutFence(b);
                    satiety(b, 4.0);
                    withoutBeast(b);
                    cow(b, -10, 2, false);
                    cow(b, -12, -4, false);
                    Check.wait2(who2 -> satiety(who2) >= 5.0, who2 -> {
                        youDatInChat(who2, "Боря поел. Теперь иди к нему.");
                        Check.wait2(he -> he.level().getNearestPlayer(he, 8.0) != null, he -> {
                            withoutBeast(he);
                            he.bag().clearContent();
                            satiety(he, 4.0);
                        });
                    });
                });
            }
        ),
        new Check.Entry(
            "Голод: ты в шахте",
            "Ты у входа в пещеру, вход на запад. Боря сыт. Спустись в пещеру шагов на 32, до высоты 43 или ниже: внизу он проголодается. Побудь внизу 40 секунд и поднимись наверх. 2 минуты ждать не надо: в этой сцене хватит 20 секунд.",
            "Вниз за тобой не идёт: ни просить еду, ни к тебе, ждёт у входа. Поднялся: подходит и просит «наконец-то! есть что поесть?» или похожей фразой. «Наконец-то вышел!» не говорит.",
            with -> with.onPrepPlace(CAVE, 90.0F).acrossPrep(1, b -> {
                b.addTag("голод_без_жребия");
                b.addTag("голод_без_обхода");
                b.addTag("голод_ждал_быстро");
                withoutBeast(b);
                satiety(b, 6.0);
                Check.wait2(who2 -> who2.mine().cannotBehindByYou(), who2 -> satiety(who2, 4.0));
            })
        ),
        new Check.Entry(
            "Голод: ты в аду",
            "У тебя за спиной горит портал в ад. Боря сыт. Зайди в портал и побудь в аду 40 секунд: пока тебя нет, он проголодается. Потом вернись через тот же портал. 2 минуты ждать не надо: в этой сцене хватит 20 секунд.",
            "Пока ты в аду, ждёт тут. Вернулся: подходит и просит «наконец-то! есть что поесть?» или похожей фразой. Через стену не просит: если между вами стена, сперва встаёт туда, откуда тебя видно.",
            with -> hunger(with, 6.0, b -> {
                b.addTag("голод_без_обхода");
                b.addTag("голод_ждал_быстро");
                portal((ServerLevel)b.level());
                Check.wait2(who2 -> who2.level().players().stream().noneMatch(p -> !p.isSpectator()), who2 -> satiety(who2, 4.0));
            })
        ),
        new Check.Entry(
            "Голод: с кнопкой, ты ходишь рядом",
            "«Иди за мной» нажата, он голоден, корова в 10 блоках от него. Пока он ходит к корове и ест, ходи неподалёку, не дальше 30 блоков отсюда. Вернётся к тебе: иди куда-нибудь подальше, он за тобой.",
            "«Схожу поесть, догоню», добывает корову, ест. Вернулся: «всё, поел» и идёт за тобой дальше. Сразу, как вернулся, не говорит, что ты остановился.",
            with -> hunger(with, 4.0, b -> cow(b, -10, 2, false)).behindByYou()
        ),
        new Check.Entry(
            "Голод: с кнопкой, ты стоишь",
            "«Иди за мной» нажата, он голоден, корова в 10 блоках от него. Стой на месте всё время и смотри.",
            "«Схожу поесть, догоню», добывает корову, ест. Вернулся: «всё, поел». Примерно через полминуты после еды говорит, что ты остановился, и «Иди за мной» выключается. Не сразу, как вернулся.",
            with -> hunger(with, 4.0, b -> cow(b, -10, 2, false)).behindByYou()
        )
    );

    private HungerCheck() {
    }

    static Check.Scene hunger(Check.Scene with, double sated, Consumer<BoryaEntity> more) {
        withoutHome(with.world3);
        withoutBuilding(with.world3);
        withoutPortal(with.world3);
        withoutWall(with.world3);
        return with.floor(4650, -3100, 3).acrossPrep(1, b -> {
            b.addTag("голод_без_жребия");
            withoutFence(b);
            satiety(b, sated);
            withoutBeast(b);
            FoodCheck.withoutPond(b);
            more.accept(b);
        });
    }

    private static void withoutHome(ServerLevel world3) {
        int cx = 4647;
        int y = Where.terrain(world3, cx, -3100, Types.OCEAN_FLOOR_WG);

        for (BlockPos where : BlockPos.betweenClosed(new BlockPos(cx - 3, y - 2, -3103), new BlockPos(cx + 3, y + 40, -3097))) {
            if (world3.getBlockState(where).is(Blocks.OAK_PLANKS)) {
                world3.setBlock(where, Blocks.AIR.defaultBlockState(), 3);
            }
        }

        for (Villager villager : world3.getEntitiesOfClass(Villager.class, new AABB(cx - 10, y - 4, -3110.0, cx + 10, y + 44, -3090.0))) {
            villager.discard();
        }
    }

    private static void withoutBuilding(ServerLevel world3) {
        int cx = 4638;

        for (int dx = -9; dx <= 10; dx++) {
            for (int dz = -9; dz <= 9; dz++) {
                int x = cx + dx;
                int z = -3100 + dz;
                int y = Where.terrain(world3, x, z, Types.OCEAN_FLOOR_WG);

                for (int h = -12; h <= 12; h++) {
                    world3.setBlock(new BlockPos(x, y + h, z), (h < -1 ? Blocks.DIRT : (h == -1 ? Blocks.GRASS_BLOCK : Blocks.AIR)).defaultBlockState(), 2);
                }
            }
        }
    }

    private static void withoutFence(BoryaEntity b) {
        for (BlockPos where : BlockPos.betweenClosed(b.blockPosition().offset(-24, -3, -24), b.blockPosition().offset(24, 3, 24))) {
            if (b.level().getBlockState(where).is(Blocks.OAK_FENCE)) {
                b.level().setBlock(where, Blocks.AIR.defaultBlockState(), 2);
            }
        }
    }

    static void satiety(BoryaEntity b, double sated) {
        b.meters().set("сытость", sated);
    }

    static double satiety(BoryaEntity b) {
        return b.meters().value("сытость");
    }

    static void youDatInChat(BoryaEntity b, String what) {
        for (Player you : b.level().getServer().getPlayerList().getPlayers()) {
            you.displayClientMessage(Component.literal(what).withStyle(ChatFormatting.GOLD), false);
        }
    }

    private static void portal(ServerLevel world3) {
        int x = 4654;
        int y = Where.terrain(world3, x, -3100, Types.OCEAN_FLOOR_WG);
        BlockState fire = (BlockState)Blocks.NETHER_PORTAL.defaultBlockState().setValue(NetherPortalBlock.AXIS, Axis.Z);

        for (int dz = -1; dz <= 2; dz++) {
            for (int h = -1; h <= 3; h++) {
                if (dz == -1 || dz == 2 || h == -1 || h == 3) {
                    world3.setBlock(new BlockPos(x, y + h, -3100 + dz), Blocks.OBSIDIAN.defaultBlockState(), 3);
                }
            }
        }

        for (int dz = 0; dz <= 1; dz++) {
            for (int h = 0; h <= 2; h++) {
                world3.setBlock(new BlockPos(x, y + h, -3100 + dz), fire, 18);
            }
        }
    }

    private static void withoutPortal(ServerLevel world3) {
        int x = 4654;
        int y = Where.terrain(world3, x, -3100, Types.OCEAN_FLOOR_WG);

        for (int dz = -1; dz <= 2; dz++) {
            for (int h = -1; h <= 3; h++) {
                BlockPos where = new BlockPos(x, y + h, -3100 + dz);
                if (world3.getBlockState(where).is(Blocks.OBSIDIAN) || world3.getBlockState(where).is(Blocks.NETHER_PORTAL)) {
                    world3.setBlock(where, (h == -1 ? Blocks.GRASS_BLOCK : Blocks.AIR).defaultBlockState(), 18);
                }
            }
        }
    }

    static void withoutBeast(BoryaEntity b) {
        for (Animal beast : b.level().getEntitiesOfClass(Animal.class, new AABB(b.blockPosition()).inflate(160.0))) {
            beast.discard();
        }
    }

    private static void caseName(BoryaEntity b, String name) {
        Player you = b.level().getNearestPlayer(b, 32.0);
        if (you != null) {
            you.displayClientMessage(Component.literal("Случай: " + name), false);
        }
    }

    private static void youDat(BoryaEntity b, ItemStack what) {
        Player you = b.level().getNearestPlayer(b, 32.0);
        if (you != null) {
            you.getInventory().add(what);
        }
    }

    private static void cowInFar(BoryaEntity b, int far) {
        ServerLevel world3 = (ServerLevel)b.level();

        for (int i = 0; i < 8; i++) {
            double corner2 = (Math.PI / 2) + i * Math.PI / 4.0;
            int x = (int)Math.floor(b.getX() + Math.cos(corner2) * far);
            int z = (int)Math.floor(b.getZ() + Math.sin(corner2) * far);
            int y = world3.getHeight(Types.MOTION_BLOCKING_NO_LEAVES, x, z);
            BlockPos where = new BlockPos(x, y, z);
            if (world3.getFluidState(where).isEmpty() && world3.getFluidState(where.below()).isEmpty() && Math.abs(y - b.getY()) <= 6.0) {
                EntityType.COW.spawn(world3, where, MobSpawnType.COMMAND);
                McFriend.LOGGER.info("ПРОВЕРКА | корова в {} бл от него: {}", far, where.toShortString());
                return;
            }
        }

        McFriend.LOGGER.info("ПРОВЕРКА | суши в {} бл от него не нашлось: корову не поставил", far);
    }

    private static void cow(BoryaEntity b, int dx, int dz, boolean pen2) {
        ServerLevel world3 = (ServerLevel)b.level();
        int x = b.getBlockX() + dx;
        int z = b.getBlockZ() + dz;
        int y = world3.getHeight(Types.MOTION_BLOCKING_NO_LEAVES, x, z);
        if (pen2) {
            for (int ex = -2; ex <= 2; ex++) {
                for (int ez = -2; ez <= 2; ez++) {
                    if (Math.max(Math.abs(ex), Math.abs(ez)) == 2) {
                        world3.setBlock(new BlockPos(x + ex, y, z + ez), Blocks.OAK_FENCE.defaultBlockState(), 3);
                    }
                }
            }
        }

        EntityType.COW.spawn(world3, new BlockPos(x, y, z), MobSpawnType.COMMAND);
    }

    private static void unreachable(BoryaEntity b, EntityType<? extends Animal> who2, String where) {
        ServerLevel world3 = (ServerLevel)b.level();
        int x0 = b.getBlockX() - 9;
        int z0 = b.getBlockZ();
        int y = b.getBlockY();

        for (int x = x0 - 8; x <= b.getBlockX() + 1; x++) {
            for (int z = z0 - 8; z <= z0 + 8; z++) {
                for (int h = -8; h <= 8; h++) {
                    world3.setBlock(new BlockPos(x, y + h, z), (h < -1 ? Blocks.DIRT : (h == -1 ? Blocks.GRASS_BLOCK : Blocks.AIR)).defaultBlockState(), 2);
                }
            }
        }

        for (int dx = -5; dx <= 5; dx++) {
            for (int dz = -5; dz <= 5; dz++) {
                int edge = Math.max(Math.abs(dx), Math.abs(dz));
                BlockPos lower = new BlockPos(x0 + dx, y, z0 + dz);
                if (where.equals("выше") && edge <= 1) {
                    for (int h = 0; h < 4; h++) {
                        world3.setBlock(lower.above(h), Blocks.STONE.defaultBlockState(), 3);
                    }
                } else if (where.equals("ниже") && edge <= 2) {
                    for (int h = 1; h <= 6; h++) {
                        world3.setBlock(lower.below(h), (edge != 2 && h != 6 ? Blocks.AIR : Blocks.COBBLESTONE).defaultBlockState(), 3);
                    }
                } else if (where.equals("за преградой") && edge >= 2) {
                    world3.setBlock(lower.below(1), Blocks.WATER.defaultBlockState(), 3);
                    world3.setBlock(lower.below(2), Blocks.WATER.defaultBlockState(), 3);
                }
            }
        }

        int markerY = where.equals("выше") ? y + 4 : (where.equals("ниже") ? y - 5 : y);
        Animal beast = (Animal)who2.spawn(world3, new BlockPos(x0, markerY, z0), MobSpawnType.COMMAND);
        if (beast != null && where.equals("за преградой")) {
            beast.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 12000, 9, false, false));
        }

        b.bag().clearContent();
    }

    private static Check.Scene fire(Check.Scene with, BlockPos pond) {
        return with.floor(4810, -3260, 6).acrossPrep(1, b -> {
            b.addTag("голод_без_жребия");
            withoutBeast(b);
            satiety(b, 10.0);
            b.gear().alreadyAsked();
            if (pond != null) {
                pond((ServerLevel)b.level(), pond);
            }
        });
    }

    static void setFireForLong(BoryaEntity b) {
        b.setRemainingFireTicks(200);
        McFriend.LOGGER.info("ПРОВЕРКА | Боря подожжён в драке на 10 с");
    }

    static void setFire(BoryaEntity b) {
        b.setRemainingFireTicks(160);
        McFriend.LOGGER.info("ПРОВЕРКА | Боря подожжён на 8 с");
    }

    static void pond(ServerLevel world3, BlockPos middle) {
        int y = world3.getHeight(Types.MOTION_BLOCKING_NO_LEAVES, middle.getX(), middle.getZ());

        for (int dx = -2; dx <= 2; dx++) {
            for (int dz = -2; dz <= 2; dz++) {
                boolean edge = Math.abs(dx) == 2 || Math.abs(dz) == 2;
                int x = middle.getX() + dx;
                int z = middle.getZ() + dz;
                world3.setBlock(new BlockPos(x, y - 1, z), Blocks.POLISHED_BLACKSTONE.defaultBlockState(), 2);
                world3.setBlock(new BlockPos(x, y, z), (edge ? Blocks.POLISHED_BLACKSTONE : Blocks.WATER).defaultBlockState(), 2);
                world3.setBlock(new BlockPos(x, y + 1, z), Blocks.AIR.defaultBlockState(), 2);
            }
        }
    }

    private static void canopy(ServerLevel world3) {
        int y = world3.getHeight(Types.MOTION_BLOCKING_NO_LEAVES, 4804, -3260);

        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                world3.setBlock(new BlockPos(4804 + dx, y + 3, -3260 + dz), Blocks.WARPED_PLANKS.defaultBlockState(), 2);
            }
        }
    }

    private static int ringShape2(ServerLevel world3, BlockPos middle) {
        int y = world3.getHeight(Types.MOTION_BLOCKING_NO_LEAVES, middle.getX() + 2, middle.getZ()) - 1;
        return world3.getBlockState(new BlockPos(middle.getX() + 2, y, middle.getZ())).is(Blocks.POLISHED_BLACKSTONE) ? y : Integer.MIN_VALUE;
    }

    static void withoutPond(ServerLevel world3) {
        for (BlockPos middle : POND) {
            int levelN = ringShape2(world3, middle);
            if (levelN != Integer.MIN_VALUE) {
                for (int dx = -2; dx <= 2; dx++) {
                    for (int dz = -2; dz <= 2; dz++) {
                        BlockPos where = new BlockPos(middle.getX() + dx, levelN, middle.getZ() + dz);
                        if (world3.getBlockState(where).is(Blocks.WATER) || world3.getBlockState(where).is(Blocks.POLISHED_BLACKSTONE)) {
                            world3.setBlock(where, Blocks.AIR.defaultBlockState(), 2);
                        }

                        if (world3.getBlockState(where.below()).is(Blocks.POLISHED_BLACKSTONE)) {
                            world3.setBlock(where.below(), Blocks.DIRT.defaultBlockState(), 2);
                        }
                    }
                }
            }
        }

        int y = world3.getHeight(Types.MOTION_BLOCKING_NO_LEAVES, 4804, -3260);

        for (int h = y - 6; h <= y; h++) {
            for (int dx = -1; dx <= 1; dx++) {
                for (int dz = -1; dz <= 1; dz++) {
                    BlockPos where = new BlockPos(4804 + dx, h, -3260 + dz);
                    if (world3.getBlockState(where).is(Blocks.WARPED_PLANKS)) {
                        world3.setBlock(where, Blocks.AIR.defaultBlockState(), 2);
                    }
                }
            }
        }
    }

    private static void withSwordInSack(BoryaEntity b) {
        b.gear().alreadyAsked();

        for (int i = 0; i < b.bag().getContainerSize(); i++) {
            if (b.bag().getItem(i).isEmpty()) {
                b.bag().setItem(i, new ItemStack(Items.WOODEN_SWORD));
                return;
            }
        }
    }

    private static void crackleIntoHand(BoryaEntity b) {
        Player you = b.level().getNearestPlayer(b, 32.0);
        if (you != null) {
            you.getInventory().setItem(you.getInventory().selected, new ItemStack(Items.COD, 3));
        }
    }

    static void sayAboutItFish(BoryaEntity b) {
        Lines.Phrase phrase = Lines.all(Lines.STARED).stream().filter(Fish::aboutItFish).findFirst().orElse(null);
        if (phrase == null) {
            McFriend.LOGGER.warn("ПРОВЕРКА | фразы про рыбу в stare.md нет");
        } else {
            b.fish().reset();
            b.said().willSay(Lines.STARED, b.level().getGameTime());
            b.met().met(Lines.STARED);
            b.bubble().say2(phrase, null);
            b.fish().willSay(b, phrase);
        }
    }

    static Check.Scene behindWall(Check.Scene with, Block block) {
        withoutHome(with.world3);
        withoutBuilding(with.world3);
        withoutPortal(with.world3);
        withoutWall(with.world3);
        return with.floor(4650, -3100, 7).acrossPrep(1, b -> {
            b.addTag("голод_без_жребия");
            b.addTag("голод_без_обхода");
            withoutFence(b);
            withoutBeast(b);
            wall((ServerLevel)b.level(), block);
            satiety(b, 4.0);
        });
    }

    private static void wall(ServerLevel world3, Block block) {
        for (int dz = -3; dz <= 3; dz++) {
            int y = world3.getHeight(Types.MOTION_BLOCKING_NO_LEAVES, 4647, -3100 + dz);

            for (int h = 0; h <= 2; h++) {
                world3.setBlock(new BlockPos(4647, y + h, -3100 + dz), block.defaultBlockState(), 3);
            }
        }
    }

    static void withoutWall(ServerLevel world3) {
        for (int dz = -3; dz <= 3; dz++) {
            int y = world3.getHeight(Types.MOTION_BLOCKING_NO_LEAVES, 4647, -3100 + dz);

            for (int h = y - 4; h <= y + 1; h++) {
                BlockPos where = new BlockPos(4647, h, -3100 + dz);
                if (world3.getBlockState(where).is(Blocks.STONE_BRICKS) || world3.getBlockState(where).is(Blocks.GLASS)) {
                    world3.setBlock(where, Blocks.AIR.defaultBlockState(), 3);
                }
            }
        }
    }

    private static void chest(BoryaEntity b) {
        ServerLevel world3 = (ServerLevel)b.level();
        HomeMemory.Home home = b.home().home();
        if (home != null) {
            BlockPos where = new BlockPos(HOME.getX() + 1, home.lower(), HOME.getZ() - 1);
            world3.setBlock(where, Blocks.CHEST.defaultBlockState(), 3);
            Container boxN = net.donila.friend.box.Box.at(world3, where);
            if (boxN != null) {
                boxN.setItem(0, new ItemStack(Items.BREAD, 6));
                boxN.setItem(1, new ItemStack(Items.GOLDEN_APPLE));
                boxN.setItem(2, new ItemStack(Items.ROTTEN_FLESH, 2));
            }
        }
    }
}
