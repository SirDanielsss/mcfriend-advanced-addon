package net.donila.friend.debug;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.stream.Stream;
import net.donila.friend.skills.FightProgress;
import net.donila.friend.skills.OpenSkills;
import net.donila.friend.talk.Lines;
import net.donila.friend.task.Foe;
import net.donila.friend.task.Flower;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap.Types;

public final class WalkCheck {
    private static final BlockPos SMALL = new BlockPos(4288, 72, -3230);
    private static final BlockPos DEEPER = new BlockPos(4373, 58, -3113);
    private static final BlockPos HOME = new BlockPos(4423, 0, -3103);
    public static final List<Check.Entry> MINE = List.of(
        new Check.Entry(
            "Маленькая пещера",
            "«Иди за мной» уже нажата. Пещера перед тобой, на юг. Спустись, походи внизу, вылезь с другой стороны.",
            "Он всё время идёт с тобой. Ничего в чате, не бросает.",
            with -> with.onPrepPlace(SMALL, 0.0F).behindByYou()
        ),
        new Check.Entry(
            "Глубокая пещера, дома нет",
            "«Иди за мной» уже нажата. Пещера перед тобой, на запад. Спускайся, пока не будешь на 15 блоков ниже: высота 43 и ниже. Подожди внизу 40 секунд и вернись наверх.",
            "Сперва идёт с тобой. На 15 блоках ниже: в чате про темноту, кнопка выключена, он говорит, что не полезет, и выходит наверх. Бродит у входа. Вернулся: подбегает и радуется.",
            with -> with.onPrepPlace(DEEPER, 90.0F).behindByYou()
        ),
        new Check.Entry(
            "Вылез в другом месте",
            "Спускайся в пещеру до высоты 43 и ниже, подожди внизу 40 секунд. Потом набери /tp @s 4473 62 -3113: как будто выкопался там.",
            "Через пару секунд он незаметно окажется рядом с тобой и скажет, что ты наконец вышел.",
            with -> with.onPrepPlace(DEEPER, 90.0F).behindByYou()
        ),
        new Check.Entry(
            "Глубокая пещера, дом есть",
            "Домик в 50 блоках на восток, он считает его домом. Спускайся в пещеру до высоты 43 и ниже, подожди внизу 40 секунд, вылезь и иди к домику.",
            "На 15 блоках ниже: в чате про темноту, сразу говорит, что идёт домой, выходит наверх и 30 секунд ждёт у входа. Потом уходит. Ты вылез: сам к тебе не бежит. Подходишь к дому: выбегает навстречу и радуется.",
            with -> with.home(HOME).onPrepPlace(DEEPER, 90.0F).behindByYou()
        ),
        new Check.Entry(
            "Быстро вернулся, дом есть",
            "Домик в 50 блоках на восток. Спускайся в пещеру до высоты 43 и сразу обратно наверх, быстрее 30 секунд.",
            "Фраза сразу, как спустился. Он ждёт у входа и никуда не уходит. Вышел: он тут, домой не бегал.",
            with -> with.home(HOME).onPrepPlace(DEEPER, 90.0F).behindByYou()
        )
    );
    private static final BlockPos MOVE = new BlockPos(4200, 30, -3300);
    private static final int LENGTH = 30;
    private static final BlockPos ROOM = new BlockPos(4200, 30, -3350);
    private static final BlockPos BEHIND_GLASS = ROOM.offset(5, 0, 0);
    private static final BlockPos HALL = new BlockPos(4200, 30, -3450);
    private static final String WHERE_BORYA = "Боря в нише в конце зала, сквозь стекло видно, что он стоит. ";
    public static final List<Check.Entry> BURROW = List.of(
        new Check.Entry(
            "Нора: зомби внизу за камнем",
            "Боря в нише в конце зала, сквозь стекло видно, что он стоит. Под полом 4 зомби, их слышно. Подойди к нише прямо, не останавливаясь.",
            "В нише стоит, не лежит. Ты ближе 4 блоков: вылезает сам, говорит одну фразу и подходит к тебе. Раньше сидел, пока стонут.",
            with -> burrow(with, () -> zombieUnderFloor(with, 4))
        ),
        new Check.Entry(
            "Нора: зомби за стеной",
            "Боря в нише в конце зала, сквозь стекло видно, что он стоит. За стеной на той же высоте 2 зомби, их слышно. Подойди к нише.",
            "Ты ближе 4 блоков: вылезает сам, одна фраза. Стон из-за стены его не держит.",
            with -> burrow(with, () -> moan(with, List.of(angry(with, EntityType.ZOMBIE, 5.5, 0, 9.5), angry(with, EntityType.ZOMBIE, 6.5, 0, 9.5))))
        ),
        new Check.Entry(
            "Нора: зомби в яме",
            "Боря в нише в конце зала, сквозь стекло видно, что он стоит. Перед нишей яма, внизу 3 зомби. Подойди к нише по краю ямы и посмотри на них вниз.",
            "Зомби видно, но снизу они не залезут: вылезает сам, одна фраза.",
            with -> burrow(
                with,
                () -> moan(
                    with, List.of(angry(with, EntityType.ZOMBIE, 5.5, -9, -3.5), angry(with, EntityType.ZOMBIE, 4.5, -9, -4.5), angry(with, EntityType.ZOMBIE, 5.5, -9, -5.5))
                )
            )
        ),
        new Check.Entry(
            "Нора: зомби в зале",
            "Боря в нише в конце зала, сквозь стекло видно, что он стоит. В зале стоит зомби, не двигается. Встань в 6 блоках от ниши, потом подойди вплотную. Потом убей зомби.",
            "В 6 блоках кричит про одного: «он». Вплотную не вылезает. Убил: вылезает.",
            with -> burrow(with, () -> {
                zombieUnderFloor(with, 1);
                moan(with, List.of(angry(with, EntityType.ZOMBIE, -2.5, 0, 0.5)));
            })
        ),
        new Check.Entry(
            "Нора: двое в зале",
            "Боря в нише в конце зала, сквозь стекло видно, что он стоит. В зале стоят 2 зомби, не двигаются. Встань в 6 блоках от ниши, потом подойди вплотную. Потом убей обоих.",
            "В 6 блоках кричит про многих: «они». Вплотную не вылезает. Убил обоих: вылезает.",
            with -> burrow(with, () -> {
                zombieUnderFloor(with, 1);
                moan(with, List.of(angry(with, EntityType.ZOMBIE, -2.5, 0, 0.5), angry(with, EntityType.ZOMBIE, -2.5, 0, -3.5)));
            })
        ),
        new Check.Entry(
            "Нора: откопал, зомби в зале",
            "Боря в нише в конце зала, сквозь стекло видно, что он стоит. В зале стоит зомби, не двигается. Подойди к нише вплотную и сломай блок перед ним.",
            "Пока не сломал, сидит. Сломал: сразу выбегает и встаёт тебе за спину.",
            with -> burrow(with, () -> {
                zombieUnderFloor(with, 1);
                moan(with, List.of(angry(with, EntityType.ZOMBIE, -2.5, 0, 0.5)));
            })
        ),
        new Check.Entry(
            "Нора: топчешься и уходишь",
            "Боря в нише в конце зала, сквозь стекло видно, что он стоит. Под полом зомби. Встань в 5–6 блоках от ниши и постой. Потом уйди дальше 10 блоков.",
            "Через 2 секунды кричит, что он тут. Ушёл: кричит тебе вслед.",
            with -> burrow(with, () -> zombieUnderFloor(with, 1))
        ),
        new Check.Entry(
            "Нора: ночью",
            "Боря в нише в конце зала, сквозь стекло видно, что он стоит. Ночь, под полом 4 зомби. Подойди к нише прямо.",
            "Вылезает и просится с тобой: одна фраза, не две. Над полоской предметов просит нажать R.",
            with -> {
                with.nights();
                burrow(with, () -> zombieUnderFloor(with, 4));
            }
        ),
        new Check.Entry(
            "Нора: канава",
            "В полу зала канава под стеклянной крышей, Боря в ней. Посмотри на него с 5–6 блоков, потом подойди.",
            "В канаве лежит: там иначе не поместиться. Подошёл ближе 4 блоков: ломает крышу, встаёт, одна фраза.",
            with -> {
                hall(with);
                with.onPrepPlace(HALL.offset(-1, 0, 3), 90.0F).then(borya -> {
                    borya.addTag("mcfriend.без_драки");
                    borya.moveTo(HALL.getX() - 7.5, HALL.getY() - 1.0, HALL.getZ() + 3.5, -90.0F, 0.0F);
                    borya.setYBodyRot(-90.0F);
                    borya.setYHeadRot(-90.0F);
                    borya.setPose(Pose.SLEEPING);
                    borya.burrowOpens(List.of(HALL.offset(-8, 0, 3), HALL.offset(-7, 0, 3)));
                    zombieUnderFloor(with, 1);
                });
            }
        ),
        new Check.Entry(
            "Нора: ночью, кнопка нажата",
            "Боря в нише в конце зала, сквозь стекло видно, что он стоит. Ночь, кнопка «Иди за мной» нажата, под полом зомби. Подойди к нише.",
            "Вылезает, одна фраза, не просится и над полоской не просит R. Идёт за тобой.",
            with -> {
                with.nights().behindByYou();
                burrow(with, () -> zombieUnderFloor(with, 2));
            }
        ),
        new Check.Entry(
            "Нора: зарылся при тебе",
            "Ты за стеклом, Боря в комнате из земли, с ним зомби. Он при тебе роет нишу и закрывается. Как закроется, зомби исчезнет. Разбей стекло и подойди к нише.",
            "Вылезает, одна фраза, и не про то, что ты пришёл: без «Ты меня нашёл!», «Как хорошо, что ты пришёл!», «Я знал, что ты придёшь!», «Наконец-то!».",
            with -> {
                deafRoom(with, Blocks.DIRT);
                with.onPrepPlace(BEHIND_GLASS, 90.0F).then(borya -> {
                    borya.addTag("mcfriend.без_драки");
                    borya.teleportTo(ROOM.getX() + 2 + 0.5, ROOM.getY(), ROOM.getZ() + 0.5);
                    Zombie angry = zombie(with, ROOM.offset(-3, 0, 3));
                    angry.setTarget(borya);
                    with.whenName(Foe::inBurrow, who2 -> angry.discard());
                });
            }
        ),
        lineSpoken("Реплики норы: я тут", "ты рядом, зовёт тебя", Lines.FIGHT_I_THERE),
        lineSpoken("Реплики норы: он ещё тут", "злой рядом, не вылезает; сперва про одного, потом про многих", Lines.FIGHT_HE_THERE),
        lineSpoken("Реплики норы: не уходи", "кричит тебе вслед", Lines.FIGHT_NOT_LEAVE),
        lineSpoken("Реплики норы: вылез к тебе", "вылез днём, радуется", Lines.FIGHT_CLIMBED_OUT)
    );
    private static final int FLOOR_X = 4650;
    private static final int FLOOR_Z = -3100;
    public static final List<Check.Entry> FLOWERS = List.of(
        new Check.Entry(
            "Цветы: просто стоит",
            "В руке одуванчики. Кинь один Боре (Q) и смотри на него. Договорил: сразу кинь ещё один.",
            "Берёт: левая рука вперёд, как у голема, в ней цветок. Полсекунды смотрит на цветок, потом на тебя и говорит фразу про одуванчик, цветок всё время в руке. Договорил: рука опускается. Второй: молча, только улыбка.",
            with -> flowers(with, new ItemStack(Items.DANDELION, 5))
        ),
        new Check.Entry(
            "Цветы: разные",
            "В руке одуванчик, в следующей ячейке мак. Кинь одуванчик, быстро переключись и кинь мак, всё за 1,5 секунды.",
            "Одна фраза про много цветов, например «Целый букет!», а не про одуванчик. В руке какой-то из них. Не вышло за 1,5 секунды: нажми клавишу и попробуй ещё.",
            with -> flowers(with, new ItemStack(Items.DANDELION), new ItemStack(Items.POPPY))
        ),
        new Check.Entry(
            "Цветы: 10 фраз уже сказаны",
            "В руке пионы. Кинь один Боре.",
            "Берёт и улыбается. Ни фразы, ни руки вперёд.",
            with -> flowers(with, new ItemStack(Items.PEONY, 3)).acrossPrep(0, b -> b.flowers().said(10))
        ),
        special2(
            "Цветы: визерская роза",
            Items.WITHER_ROSE,
            "«Визерская роза?! Ты что, дрался с Визером?!», «Ещё одна?! Сколько же мобов Визер убил?!», «Третья?! Ты что, Визера дома держишь?!»",
            "лицо страх: глаза распахнуты, зрачок узкий, но не щёлочка"
        ),
        special2(
            "Цветы: факельник",
            Items.TORCHFLOWER,
            "«Факельник?! Это же такая редкость!», «Ещё один?! Где ты их берёшь?!», «Третий! Да ты настоящий садовник!»",
            "лицо удивление"
        ),
        special2(
            "Цветы: кувшинница",
            Items.PITCHER_PLANT,
            "«Кувшинница! Какой странный цветок!», «Ещё одна! Она мне нравится.», «Третья! Теперь у меня целая коллекция!»",
            "улыбка"
        ),
        new Check.Entry(
            "Цветы: кнопка, ты стоишь",
            "«Иди за мной» уже нажата. Стой на месте и кинь цветок в сторону от него, чтобы лёг в 3–4 блоках.",
            "Сам идёт к цветку, поднимает, говорит фразу с цветком в руке и смотрит на тебя. Потом возвращается к тебе.",
            with -> flowers(with, new ItemStack(Items.DANDELION, 5)).behindByYou()
        ),
        new Check.Entry(
            "Цветы: кнопка, ты идёшь",
            "«Иди за мной» уже нажата. Иди не останавливаясь и кинь цветок вбок прямо перед ним, чтобы он прошёл по нему.",
            "Поднимает на ходу и улыбается. Не встаёт, руку не поднимает, фразы нет.",
            with -> flowers(with, new ItemStack(Items.DANDELION, 5)).behindByYou()
        ),
        new Check.Entry(
            "Цветы: рубит дерево",
            "Рядом дерево. Попроси в колесе дерево. Пока он рубит, подойди и кинь цветок ему под ноги.",
            "Цветок молча в карман, улыбка, дальше рубит. Фразы и руки вперёд нет.",
            with -> flowers(with, new ItemStack(Items.DANDELION, 5)).treeOnPrepGround(4643, -3098)
        ),
        new Check.Entry(
            "Реплики цветов",
            "Стой и смотри на него. Он говорит фразы по порядку с цветком в руке, номер и текст в чате. Всех фраз 179, это минут 15: можно смотреть, сколько хочешь.",
            "Смотри, как читается фраза и подходит ли лицо. Плохую запиши по номеру. Номера те же, что мы утверждали.",
            WalkCheck::lineSpokenColor
        )
    );
    private static final int ROCK_X = 4650;
    private static final int ROCK_Z = -3300;
    private static final int ROCK_HEIGHT = 5;
    public static final List<Check.Entry> NOT_WILL_REACH = List.of(
        new Check.Entry(
            "Не дойти: ты на скале",
            "«Иди за мной» уже нажата. Ты на столбе, Боря внизу, перед тобой, в 25 блоках. Отвернись от него, подожди 15 секунд и обернись.",
            "Он рядом с тобой наверху, за твоей спиной. Как он появился, ты не видел.",
            with -> rock(with, Blocks.STONE, 90.0F, 4625, 0).behindByYou()
        ),
        new Check.Entry(
            "Не дойти: смотришь на него",
            "«Иди за мной» уже нажата. Ты на столбе, Боря внизу, перед тобой. Смотри на него 20 секунд, потом отвернись и подожди 3 секунды.",
            "Пока смотришь, он подходит к столбу и стоит внизу. Отвернулся: сразу оказывается у тебя за спиной, наверху.",
            with -> rock(with, Blocks.STONE, 90.0F, 4625, 0).behindByYou()
        ),
        new Check.Entry(
            "Не дойти: ты спрыгнул",
            "«Иди за мной» уже нажата. Вы вместе на столбе из досок. Спрыгни вперёд, отойди ещё блоков на 15 и не оборачивайся. Подожди 15 секунд и обернись.",
            "Сам он спрыгнуть не может: столб высокий. Через 15 секунд он внизу, рядом с тобой. Как он появился, ты не видел.",
            with -> rock(with, Blocks.OAK_PLANKS, -90.0F, 4649, 5).behindByYou()
        ),
        new Check.Entry(
            "Не дойти: глухая комната",
            "«Иди за мной» уже нажата. Ты в большой комнате без двери, Боря снаружи. Стой посередине, к стене не подходи. Смотри в одну сторону 15 секунд, потом обернись.",
            "Он в комнате, у тебя за спиной. Как он появился, ты не видел. Если подойдёшь к стене, он встанет за ней и не телепортируется: так ты решил.",
            with -> room(with).behindByYou()
        ),
        new Check.Entry(
            "Не просит через стену",
            "Между вами стена. Навык на меч взят, меча у него нет. Подожди 10 секунд. Потом обойди стену и подойди к нему.",
            "Через стену молчит. Как только увидит тебя рядом, просит меч.",
            WalkCheck::behindWall
        )
    );
    static final List<Check.Entry> FLOWERS_ON_PREP_MOVE = List.of(
        new Check.Entry(
            "Цветы: подарок на ходу",
            "«Иди за мной» нажата, в руке одуванчики. Иди вперёд, обернись, кинь ему один (Q), глядя на него, пройди ещё пару шагов и встань.",
            "Поднимает на ходу молча, с улыбкой. Ты встал: через секунду-две говорит фразу про цветок. Не встанешь дольше 10 секунд: только улыбка.",
            with -> flowers(with.behindByYou(), new ItemStack(Items.DANDELION, 5))
        ),
        new Check.Entry(
            "Цветы: мусор на бегу",
            "«Иди за мной» нажата, в руке одуванчики. Иди вперёд и, не оборачиваясь, выкинь один (Q) перед собой.",
            "Цветок он не поднимает и за ним не ходит, ничего не говорит: это мусор.",
            with -> flowers(with.behindByYou(), new ItemStack(Items.DANDELION, 5))
        )
    );
    static final List<Check.Entry> ITEM = Stream.of(NOT_WILL_REACH, FLOWERS_ON_PREP_MOVE).flatMap(Collection::stream).toList();
    public static final List<Check.Entry> OFF_FROM_ANGRY = List.of(
        new Check.Entry(
            "Тесная пещера, зомби между вами",
            "Ты в тесном ходу, в руке меч. Боря на том конце, за ним гонится зомби, ещё двое рядом с тобой. Можешь драться, можешь отходить. Драться он в этом пункте не будет.",
            "Боря бежит к тебе и встаёт за спину. В нору не лезет и прочь не убегает. Если его забили по дороге, нажми клавишу ещё раз: это другая беда.",
            with -> {
                cutoutMove(with);
                with.inHand(Items.IRON_SWORD).onPrepPlace(MOVE, 90.0F).then(borya -> {
                    borya.addTag("mcfriend.без_драки");
                    borya.teleportTo(MOVE.getX() - 20 + 0.5, MOVE.getY(), MOVE.getZ() + 0.5);

                    for (int n = 0; n < 2; n++) {
                        zombie(with, MOVE.offset(-2 - n, 0, n - 1)).setTarget(with.you);
                    }

                    zombie(with, MOVE.offset(-23, 0, 0)).setTarget(borya);
                });
            }
        ),
        new Check.Entry(
            "Зомби вплотную сзади",
            "Ты в ходу. Боря в 24 блоках от тебя, зомби прямо за ним. Дорогу он нарочно ищет долго: 1,4 секунды, как было у друга. Драться он в этом пункте не будет. Просто стой.",
            "Получит 1 или 2 удара и прибежит к тебе за спину. После удара не топчется на месте. Раньше его били 5–7 раз почти на одном месте.",
            with -> {
                cutoutMove(with);
                with.onPrepPlace(MOVE, 90.0F).then(borya -> {
                    borya.addTag("mcfriend.без_драки");
                    borya.delaySearching(28);
                    borya.teleportTo(MOVE.getX() - 24 + 0.5, MOVE.getY(), MOVE.getZ() + 0.5);
                    zombie(with, MOVE.offset(-26, 0, 0)).setTarget(borya);
                });
            }
        ),
        new Check.Entry(
            "Некуда бежать, стены из земли",
            "Ты за стеклом. Боря в глухой комнате из земли, с ним зомби. К тебе не пройти, выхода нет. Драться он в этом пункте не будет. Просто смотри.",
            "Подбежит к стеклу, поймёт, что не пройти. Потом копает нишу в стене, и под ударами тоже, ложится и закрывается. Зомби вплотную: ударит его 1–2 раза, чтобы отлетел.",
            with -> {
                deafRoom(with, Blocks.DIRT);
                with.onPrepPlace(BEHIND_GLASS, 90.0F).then(borya -> {
                    borya.addTag("mcfriend.без_драки");
                    borya.teleportTo(ROOM.getX() + 2 + 0.5, ROOM.getY(), ROOM.getZ() + 0.5);
                    zombie(with, ROOM.offset(-3, 0, 3)).setTarget(borya);
                });
            }
        ),
        new Check.Entry(
            "Некуда бежать, есть блоки",
            "Ты за стеклом. Боря в глухой каменной комнате, с ним зомби. В мешке у него булыжник. Драться он в этом пункте не будет. Просто смотри.",
            "Подбежит к стеклу, поймёт, что не пройти. Потом окапывается: ставит блоки вокруг себя и крышу. Зомби встал там, где нужна стена: ударит его 1–2 раза, тот отлетит, и блок встанет.",
            with -> {
                deafRoom(with, Blocks.STONE);
                with.onPrepPlace(BEHIND_GLASS, 90.0F).then(borya -> {
                    borya.addTag("mcfriend.без_драки");
                    borya.bag().setItem(0, new ItemStack(Items.COBBLESTONE, 32));
                    borya.teleportTo(ROOM.getX() + 2 + 0.5, ROOM.getY(), ROOM.getZ() + 0.5);
                    zombie(with, ROOM.offset(-3, 0, 3)).setTarget(borya);
                });
            }
        ),
        new Check.Entry(
            "Некуда бежать, стены из камня",
            "Ты за стеклом. Боря в глухой каменной комнате, с ним зомби. Кирки нет, зарыться не может. Драться он в этом пункте не будет. Просто смотри.",
            "Подбежит к стеклу, поймёт, что не пройти. Потом стоит и смотрит на зомби, пока его бьют. Не в сторону, а на него.",
            with -> {
                deafRoom(with, Blocks.STONE);
                with.onPrepPlace(BEHIND_GLASS, 90.0F).then(borya -> {
                    borya.addTag("mcfriend.без_драки");
                    borya.teleportTo(ROOM.getX() + 2 + 0.5, ROOM.getY(), ROOM.getZ() + 0.5);
                    zombie(with, ROOM.offset(-3, 0, 3)).setTarget(borya);
                });
            }
        ),
        new Check.Entry(
            "Некуда бежать, навык боя",
            "Ты за стеклом. Каменная комната, с Борей три зомби: обычно с такими он не связывается. Навык боя взят. Просто смотри.",
            "Ни убежать, ни зарыться: дерётся с ними до конца, пока не забьют или пока не убьёт всех.",
            with -> {
                deafRoom(with, Blocks.STONE);
                with.onPrepPlace(BEHIND_GLASS, 90.0F).then(borya -> {
                    borya.teleportTo(ROOM.getX() + 2 + 0.5, ROOM.getY(), ROOM.getZ() + 0.5);

                    for (int n = 0; n < 3; n++) {
                        zombie(with, ROOM.offset(-3, 0, 3 - 3 * n)).setTarget(borya);
                    }
                });
            }
        )
    );
    private static final int MOAN = 1200;
    private static final int PHRASE_EVERY = 60;
    private static final int WITHOUT_MINUTE = 300;
    private static final List<WalkCheck.FlowerPhrases> PHRASE_COLOR = List.of(
        new WalkCheck.FlowerPhrases("dandelion", "Одуванчик", 1),
        new WalkCheck.FlowerPhrases("poppy", "Мак", 11),
        new WalkCheck.FlowerPhrases("blue_orchid", "Синяя орхидея", 21),
        new WalkCheck.FlowerPhrases("allium", "Лук-батун", 31),
        new WalkCheck.FlowerPhrases("azure_bluet", "Хаустония", 41),
        new WalkCheck.FlowerPhrases("red_tulip", "Красный тюльпан", 51),
        new WalkCheck.FlowerPhrases("orange_tulip", "Оранжевый тюльпан", 61),
        new WalkCheck.FlowerPhrases("white_tulip", "Белый тюльпан", 71),
        new WalkCheck.FlowerPhrases("pink_tulip", "Розовый тюльпан", 81),
        new WalkCheck.FlowerPhrases("oxeye_daisy", "Ромашка", 91),
        new WalkCheck.FlowerPhrases("cornflower", "Василёк", 101),
        new WalkCheck.FlowerPhrases("lily_of_the_valley", "Ландыш", 111),
        new WalkCheck.FlowerPhrases("wither_rose", "Визерская роза", 141),
        new WalkCheck.FlowerPhrases("torchflower", "Факельник", 144),
        new WalkCheck.FlowerPhrases("pitcher_plant", "Кувшинница", 147),
        new WalkCheck.FlowerPhrases("sunflower", "Подсолнух", 150),
        new WalkCheck.FlowerPhrases("lilac", "Сирень", 160),
        new WalkCheck.FlowerPhrases("peony", "Пион", 170),
        new WalkCheck.FlowerPhrases("rose_bush", "Розовый куст", 180)
    );
    private static final int BETWEEN_PHRASE = 20;

    private WalkCheck() {
    }

    private static int platform(Check.Scene with, int x, int z) {
        with.floor(x, z, 3);
        int y = with.world3.getChunkSource().getGenerator().getBaseHeight(x, z, Types.OCEAN_FLOOR_WG, with.world3, with.world3.getChunkSource().randomState());

        for (int dx = -32; dx <= 18; dx++) {
            for (int dz = -18; dz <= 18; dz++) {
                with.world3.setBlock(new BlockPos(x + dx, y - 1, z + dz), Blocks.STONE.defaultBlockState(), 2);

                for (int h = y; h <= y + 5 + 3; h++) {
                    with.world3.setBlock(new BlockPos(x + dx, h, z + dz), Blocks.AIR.defaultBlockState(), 2);
                }
            }
        }

        return y;
    }

    private static void withoutSkill() {
        FightProgress.reset();
    }

    private static void behindWall(Check.Scene with) {
        int y = platform(with, 4650, -3300);
        FightProgress.reset();
        OpenSkills.opens2("borya", "бой");
        OpenSkills.opens2("fight", "м1");

        for (int dz = -8; dz <= 8; dz++) {
            for (int h = 0; h < 4; h++) {
                with.world3.setBlock(new BlockPos(4650, y + h, -3300 + dz), Blocks.STONE.defaultBlockState(), 2);
            }
        }

        with.onPrepPlace(new BlockPos(4652, y, -3300), 90.0F);
        with.then(b -> b.teleportTo(4648.5, y, -3299.5));
    }

    private static Check.Scene rock(Check.Scene with, Block from, float turns, int boryaX, int boryaHeight) {
        withoutSkill();
        int y = platform(with, 4650, -3300);

        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                for (int h = 0; h < 5; h++) {
                    with.world3.setBlock(new BlockPos(4650 + dx, y + h, -3300 + dz), from.defaultBlockState(), 2);
                }
            }
        }

        with.onPrepPlace(new BlockPos(4650, y + 5, -3300), turns);
        return with.then(b -> {
            b.teleportTo(boryaX + 0.5, y + boryaHeight, -3299.5);
            b.addTag("mcfriend.без_драки");
        });
    }

    private static Check.Scene room(Check.Scene with) {
        withoutSkill();
        int y = platform(with, 4650, -3300);

        for (int dx = -7; dx <= 7; dx++) {
            for (int dz = -7; dz <= 7; dz++) {
                for (int h = 0; h <= 3; h++) {
                    boolean wall = Math.abs(dx) == 7 || Math.abs(dz) == 7 || h == 3;
                    with.world3.setBlock(new BlockPos(4650 + dx, y + h, -3300 + dz), wall ? Blocks.STONE.defaultBlockState() : Blocks.AIR.defaultBlockState(), 2);
                }
            }
        }

        with.onPrepPlace(new BlockPos(4650, y, -3300), -90.0F);
        return with.then(b -> {
            b.teleportTo(4630.5, y, -3299.5);
            b.addTag("mcfriend.без_драки");
        });
    }

    private static void deafRoom(Check.Scene with, Block wall2) {
        BlockState air = Blocks.AIR.defaultBlockState();

        for (int x = -16; x <= 16; x++) {
            for (int z = -16; z <= 16; z++) {
                for (int y = -9; y <= 9; y++) {
                    BlockPos where = ROOM.offset(x, y, z);
                    if (Math.abs(x) <= 8 && Math.abs(z) <= 8 && y >= -3 && y <= 5) {
                        with.world3.setBlock(where, wall2.defaultBlockState(), 2);
                    } else if (!with.world3.getBlockState(where).isCollisionShapeFullBlock(with.world3, where)) {
                        with.world3.setBlock(where, Blocks.STONE.defaultBlockState(), 2);
                    }
                }
            }
        }

        for (int y = 0; y <= 2; y++) {
            for (int x = -3; x <= 3; x++) {
                for (int z = -3; z <= 3; z++) {
                    with.world3.setBlock(ROOM.offset(x, y, z), air, 2);
                }
            }

            for (int z = -1; z <= 1; z++) {
                with.world3.setBlock(ROOM.offset(4, y, z), Blocks.GLASS.defaultBlockState(), 2);
                with.world3.setBlock(ROOM.offset(5, y, z), air, 2);
                with.world3.setBlock(ROOM.offset(6, y, z), air, 2);
            }
        }
    }

    private static void hall(Check.Scene with) {
        for (int x = -17; x <= 12; x++) {
            for (int z = -9; z <= 13; z++) {
                for (int y = -12; y <= 6; y++) {
                    boolean hall = x >= -14 && x <= 8 && z >= -6 && z <= 6 && y >= 0 && y <= 4;
                    boolean pit = x >= 3 && x <= 7 && z >= -6 && z <= -2 && y >= -9 && y <= -1;
                    boolean underFloor = x >= 4 && x <= 8 && z >= 1 && z <= 4 && y >= -9 && y <= -7;
                    boolean behindWall = x >= 2 && x <= 8 && z >= 9 && z <= 10 && y >= 0 && y <= 2;
                    boolean niche = x == 9 && (z == 0 || z == 1) && (y == 0 || y == 1);
                    boolean ditch = (x == -8 || x == -7) && z == 3 && y == -1;
                    with.world3
                        .setBlock(
                            HALL.offset(x, y, z),
                            !hall && !pit && !underFloor && !behindWall && !niche && !ditch ? Blocks.STONE.defaultBlockState() : Blocks.AIR.defaultBlockState(),
                            2
                        );
                }
            }
        }

        for (int x = -12; x <= 8; x += 4) {
            for (int z = -4; z <= 4; z += 4) {
                with.world3.setBlock(HALL.offset(x, 5, z), Blocks.SEA_LANTERN.defaultBlockState(), 2);
            }
        }

        with.world3.setBlock(HALL.offset(6, -6, 2), Blocks.SEA_LANTERN.defaultBlockState(), 2);
        with.world3.setBlock(HALL.offset(5, 3, 9), Blocks.SEA_LANTERN.defaultBlockState(), 2);
        with.world3.setBlock(HALL.offset(5, -10, -4), Blocks.SEA_LANTERN.defaultBlockState(), 2);
        with.world3.setBlock(HALL.offset(8, 0, 0), Blocks.DIRT.defaultBlockState(), 2);
        with.world3.setBlock(HALL.offset(8, 0, 1), Blocks.DIRT.defaultBlockState(), 2);
        with.world3.setBlock(HALL.offset(8, 1, 0), Blocks.GLASS.defaultBlockState(), 2);
        with.world3.setBlock(HALL.offset(8, 1, 1), Blocks.DIRT.defaultBlockState(), 2);
        with.world3.setBlock(HALL.offset(-8, 0, 3), Blocks.GLASS.defaultBlockState(), 2);
        with.world3.setBlock(HALL.offset(-7, 0, 3), Blocks.GLASS.defaultBlockState(), 2);
    }

    private static void burrow(Check.Scene with, Runnable angry2) {
        hall(with);
        with.onPrepPlace(HALL.offset(-10, 0, 0), -90.0F).then(borya -> {
            borya.addTag("mcfriend.без_драки");
            borya.moveTo(HALL.getX() + 9.5, HALL.getY(), HALL.getZ() + 0.5, 90.0F, 0.0F);
            borya.burrowOpens(List.of(HALL.offset(8, 1, 0), HALL.offset(8, 0, 0)));
            borya.burrowEntrance(List.of(HALL.offset(8, 0, 0), HALL.offset(8, 0, 1), HALL.offset(8, 1, 0), HALL.offset(8, 1, 1)));
            angry2.run();
        });
    }

    private static Mob angry(Check.Scene with, EntityType<? extends Mob> kind, double x, int y, double z) {
        Mob m = (Mob)kind.create(with.world3);
        m.moveTo(HALL.getX() + x, HALL.getY() + y, HALL.getZ() + z, 90.0F, 0.0F);
        m.setNoAi(true);
        m.setPersistenceRequired();
        with.world3.addFreshEntity(m);
        return m;
    }

    private static void zombieUnderFloor(Check.Scene with, int howMany) {
        List<Mob> who2 = new ArrayList<>();

        for (int n2 = 0; n2 < howMany; n2++) {
            who2.add(angry(with, EntityType.ZOMBIE, 5.5 + n2 % 2, -9, 2.5 + n2 / 2));
        }

        moan(with, who2);
    }

    private static void moan(Check.Scene with, List<Mob> who2) {
        for (int tick = 0; tick < 1200; tick += 40) {
            Mob m = who2.get(tick / 40 % who2.size());
            with.acrossPrep(tick + 1, borya -> {
                if (m.isAlive()) {
                    m.playAmbientSound();
                }
            });
        }
    }

    private static Check.Entry lineSpoken(String name, String caseName, ResourceLocation kind) {
        return new Check.Entry(
            name,
            "Стой и смотри на него. Каждые 3 секунды он говорит следующую фразу, номер и текст в чате.",
            "Случай: " + caseName + ". Смотри, как читается фраза и подходит ли лицо. Плохую запиши по номеру.",
            with -> {
                hall(with);
                with.onPrepPlace(HALL.offset(-6, 0, 0), -90.0F).then(borya -> {
                    borya.addTag("mcfriend.без_драки");
                    borya.moveTo(HALL.getX() - 3.5, HALL.getY(), HALL.getZ() + 0.5, 90.0F, 0.0F);
                    List<Lines.Phrase> remarks = Lines.all(kind);

                    for (int n2 = 0; n2 < remarks.size(); n2++) {
                        Lines.Phrase phrase = remarks.get(n2);
                        String lines = n2 + 1 + " из " + remarks.size() + ": " + phrase.text();
                        with.acrossPrep(40 + n2 * 60, who2 -> {
                            who2.bubble().sayWithFaceSkin(phrase, WalkCheck.class, kind.getPath());
                            with.you.displayClientMessage(Component.literal(lines).withStyle(ChatFormatting.AQUA), false);
                        });
                    }
                });
            }
        );
    }

    private static Check.Scene flowers(Check.Scene with, ItemStack... what) {
        with.floor(4650, -3100, 3);

        for (int n2 = 0; n2 < what.length; n2++) {
            with.you.getInventory().setItem((with.you.getInventory().selected + n2) % 9, what[n2]);
        }

        return with.acrossPrep(0, b -> b.addTag("mcfriend.без_драки"));
    }

    private static Check.Entry special2(String name, Item what, String remarks, String faceSkin) {
        return new Check.Entry(
            name,
            "В руке 4 таких цветка. Кинь один Боре, дождись, пока договорит, и кинь следующий. Минуту ждать не надо. Так все четыре.",
            "Первые три раза рука с цветком и фразы по порядку: " + remarks + ". Четвёртый: без руки и без фразы, только " + faceSkin + ".",
            with -> {
                flowers(with, new ItemStack(what, 4));

                for (int fromValue = 1; fromValue <= 300; fromValue++) {
                    with.acrossPrep(fromValue * 20, b -> b.flowers().withoutPause());
                }
            }
        );
    }

    private static void lineSpokenColor(Check.Scene with) {
        flowers(with);
        List<WalkCheck.FlowerRow> all = new ArrayList<>();

        for (WalkCheck.FlowerPhrases ts : PHRASE_COLOR) {
            linesFlower(all, Lines.flower(ts.name()), ts.called(), ts.first(), ts.name());
        }

        linesFlower(all, Lines.FLOWERS_VARIOUS, "Много цветов", 190, "dandelion");
        with.acrossPrep(40, who2 -> nextPhrase(with, all, 0));
    }

    private static void linesFlower(List<WalkCheck.FlowerRow> all, ResourceLocation kind, String called, int first, String object) {
        List<Lines.Phrase> remarks = Lines.all(kind);
        ItemStack inHand = new ItemStack((ItemLike)BuiltInRegistries.ITEM.get(ResourceLocation.withDefaultNamespace(object)));

        for (int n2 = 0; n2 < remarks.size(); n2++) {
            all.add(new WalkCheck.FlowerRow(remarks.get(n2), kind, inHand, called + ", " + (first + n2) + ": " + remarks.get(n2).text()));
        }
    }

    private static void nextPhrase(Check.Scene with, List<WalkCheck.FlowerRow> all, int n2) {
        if (n2 >= all.size()) {
            with.whenName(who2 -> !who2.bubble().say(), Flower::byTakeFromHand);
        } else {
            WalkCheck.FlowerRow lines = all.get(n2);
            with.whenName(who2 -> !who2.bubble().say(), who2 -> with.acrossPrep(20, thatOne -> {
                thatOne.setItemSlot(EquipmentSlot.OFFHAND, lines.inHand().copy());
                thatOne.eyes().look2(with.you);
                thatOne.bubble().sayWithFaceSkin(lines.phrase(), WalkCheck.class, lines.kind().getPath());
                with.you.displayClientMessage(Component.literal(lines.inChat()).withStyle(ChatFormatting.AQUA), false);
                nextPhrase(with, all, n2 + 1);
            }));
        }
    }

    private static void cutoutMove(Check.Scene with) {
        for (int x = -31; x <= 31; x++) {
            for (int z = -2; z <= 2; z++) {
                for (int y = -1; y <= 3; y++) {
                    boolean empty = Math.abs(x) <= 30 && Math.abs(z) <= 1 && y >= 0 && y <= 2;
                    with.world3.setBlock(MOVE.offset(x, y, z), empty ? Blocks.AIR.defaultBlockState() : Blocks.STONE.defaultBlockState(), 2);
                }
            }
        }
    }

    private static Zombie zombie(Check.Scene with, BlockPos where) {
        Zombie angry = (Zombie)EntityType.ZOMBIE.create(with.world3);
        angry.moveTo(where.getX() + 0.5, where.getY(), where.getZ() + 0.5, -90.0F, 0.0F);
        with.world3.addFreshEntity(angry);
        return angry;
    }

    private record FlowerRow(Lines.Phrase phrase, ResourceLocation kind, ItemStack inHand, String inChat) {
    }

    private record FlowerPhrases(String name, String called, int first) {
    }
}
