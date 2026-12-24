package net.donila.friend.debug;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.entity.BoryaSack;
import net.donila.friend.skills.OpenSkills;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.monster.Husk;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.levelgen.Heightmap.Types;

final class GiftsCheck {
    private static final GiftsCheck.Genus PICKAXE = new GiftsCheck.Genus(
        "кирка", "кирку", "кирки", false, Items.WOODEN_PICKAXE, Items.STONE_PICKAXE, Items.IRON_PICKAXE, Items.DIAMOND_PICKAXE
    );
    private static final GiftsCheck.Genus AXE = new GiftsCheck.Genus(
        "топор", "топор", "топора", true, Items.WOODEN_AXE, Items.STONE_AXE, Items.IRON_AXE, Items.DIAMOND_AXE
    );
    private static final GiftsCheck.Genus SHOVEL = new GiftsCheck.Genus(
        "лопата", "лопату", "лопаты", false, Items.WOODEN_SHOVEL, Items.STONE_SHOVEL, Items.IRON_SHOVEL, Items.DIAMOND_SHOVEL
    );
    private static final GiftsCheck.Genus HOE = new GiftsCheck.Genus(
        "мотыга", "мотыгу", "мотыги", false, Items.WOODEN_HOE, Items.STONE_HOE, Items.IRON_HOE, Items.DIAMOND_HOE
    );
    public static final List<Check.Entry> ENCHANT_18 = List.of(
        bestEnchant("кирка", "кирку", "кирки", Items.DIAMOND_PICKAXE, Items.IRON_PICKAXE),
        new Check.Entry(
            "Подарок: золотая кирка с «Эффективностью» третья",
            "У Бори две железные кирки. В руке у тебя золотая кирка с «Эффективностью V». Брось её Боре (Q), глядя на него.",
            "Держит золотую, глядит на неё, говорит, что у него уже две, и на «Держи» кидает её тебе под ноги. Золотая хуже железных, хоть и быстрее: алмазную руду она не добывает. У него остались две железные, в окне Бори (H) — железная.",
            with -> floor(with, 5, thing(Items.IRON_PICKAXE, Items.IRON_PICKAXE), efficiency(with, Items.GOLDEN_PICKAXE))
        ),
        bestEnchant("лопата", "лопату", "лопаты", Items.DIAMOND_SHOVEL, Items.IRON_SHOVEL),
        bestEnchant("мотыга", "мотыгу", "мотыги", Items.DIAMOND_HOE, Items.IRON_HOE)
    );
    static final List<Check.Entry> ITEM = Stream.concat(item().stream(), ENCHANT_18.stream()).toList();

    private GiftsCheck() {
    }

    private static Check.Entry bestEnchant(String name, String whomGen, String ofWhat, Item diamondPick, Item iron) {
        return new Check.Entry(
            "Подарок: " + name + " с «Эффективностью» лучше алмазных",
            "У Бори две алмазные " + ofWhat + ". В руке у тебя железная " + name + " с «Эффективностью V». Брось её Боре (Q), глядя на него.",
            "Вытягивает руку с железной, смотрит на неё, потом, глядя на тебя, говорит, что она лучше его. Договорил: кидает тебе одну алмазную. У него железная и одна алмазная, в ячейке окна Бори (H) — железная: копает она быстрее.",
            with -> floor(with, 5, thing(diamondPick, diamondPick), efficiency(with, iron))
        );
    }

    private static ItemStack efficiency(Check.Scene with, Item what) {
        ItemStack thing2 = new ItemStack(what);
        thing2.enchant(with.world3.registryAccess().registryOrThrow(Registries.ENCHANTMENT).getHolderOrThrow(Enchantments.EFFICIENCY), 5);
        return thing2;
    }

    private static List<Check.Entry> item() {
        List<Check.Entry> all = new ArrayList<>();

        for (GiftsCheck.Genus r2 : List.of(PICKAXE, AXE, SHOVEL, HOE)) {
            all.addAll(place2(r2));
        }

        all.add(notAlongStrength(AXE, "Держит, глядит на него и говорит, что таким пока не умеет; на «Держи» кидает тебе под ноги."));
        all.add(notAlongStrength(HOE, "Держит, глядит на неё и говорит, что такой пока не умеет; на «Держи» кидает тебе под ноги."));
        all.add(notAlongStrength(SHOVEL, "Как раньше: держит, говорит, что такой пока не умеет, на «Держи» кидает тебе под ноги."));
        all.add(
            new Check.Entry(
                "Подарок: удочка",
                "В руке у тебя удочка. Брось её Боре (Q), глядя на него.",
                "Держит удочку, глядит на неё, говорит, что рыбачить не умеет, и на «Держи» кидает тебе под ноги. Себе не оставляет.",
                with -> floor(with, 5, thing(), new ItemStack(Items.FISHING_ROD))
            )
        );
        all.add(
            new Check.Entry(
                "Подарок: занят, рубит",
                "Рука пустая, в соседней ячейке железная кирка. Руби это дерево руками, бревно за бревном. Когда Боря начнёт рубить соседнее, подойди к нему вплотную и брось кирку ему под ноги (переключись на неё, Q), глядя на него.",
                "Сразу говорит «спасибо, я сейчас занят» и рубит дальше, кирку в руку не берёт. Легла кирка поодаль: шагнёт поднять и всё равно скажет, что занят. Кирка у него в инвентаре.",
                with -> with.tree(Check.NEARBY).tree(Check.NEARBY_NEIGHBOR).gettingUp(Check.NEARBY).acrossPrep(1, b -> {
                    skill(5);
                    sack(b);
                    Inventory inventoryRef = with.you.getInventory();
                    inventoryRef.setItem(inventoryRef.selected, ItemStack.EMPTY);
                    inventoryRef.setItem((inventoryRef.selected + 1) % 9, new ItemStack(Items.IRON_PICKAXE));
                })
            )
        );
        all.add(
            new Check.Entry(
                "Подарок: почти сломан",
                "У Бори кирки нет. В руке у тебя железная кирка, ей осталось 10 ударов. Брось её Боре (Q), глядя на него.",
                "Вытягивает руку с ней, смотрит на неё и говорит, что она почти сломана, но спасибо. Кирку оставляет себе.",
                with -> floor(with, 5, thing(), almostBroke(Items.IRON_PICKAXE))
            )
        );
        all.add(
            new Check.Entry(
                "Подарок: инвентарь полон",
                "Инвентарь Бори забит досками, в ячейке кирки железная кирка. В руке у тебя каменная кирка. Брось её Боре (Q), глядя на него.",
                "Поднимает, держит, глядит на неё и говорит, что класть некуда; на «Держи» кидает тебе под ноги. Доски и железная кирка остались у него.",
                with -> floor(with, 5, full(), new ItemStack(Items.STONE_PICKAXE))
            )
        );
        all.add(
            new Check.Entry(
                "Подарок: много разом",
                "У Бори инструментов нет. У тебя в ячейках 1, 2, 3 кирка, топор и лопата, выбрана первая. Брось все три быстро, за секунду: Q, 2, Q, 3, Q.",
                "Одна фраза про то, что дали много, а не три спасибо. Все три у него.",
                with -> floor(with, 5, thing(), new ItemStack(Items.IRON_PICKAXE), new ItemStack(Items.IRON_AXE), new ItemStack(Items.IRON_SHOVEL))
            )
        );
        all.add(
            new Check.Entry(
                "Подарок: на ходу",
                "«Иди за мной» уже нажата. В руке у тебя железная кирка. Иди прочь от озера, спиной или боком, глядя на Борю. Когда он догонит и будет рядом, на ходу брось кирку ему под ноги (Q). Иди дальше.",
                "Подбирает на ходу и сразу говорит спасибо, не останавливаясь, кирку в руку не берёт. Идёт за тобой дальше.",
                with -> floor(with, 5, thing(), new ItemStack(Items.IRON_PICKAXE)).behindByYou()
            )
        );
        all.add(
            new Check.Entry(
                "Подарок: перерыв",
                "У Бори кирки нет. У тебя в ячейке железная кирка, в следующей каменная. Брось железную (Q). Когда Боря договорит, переключись и брось каменную.",
                "За железную благодарит. Каменную берёт про запас молча, только улыбается: минуту про кирки фраз нет.",
                with -> floor(with, 5, thing(), new ItemStack(Items.IRON_PICKAXE), new ItemStack(Items.STONE_PICKAXE))
            )
        );
        all.add(
            new Check.Entry(
                "Подарок: не глядя",
                "В руке у тебя железная кирка. Отвернись от Бори, посмотри себе под ноги и брось кирку (Q).",
                "Кирку не поднимает и за ней не идёт: брошено не ему. Ни фразы.",
                with -> floor(with, 5, thing(), new ItemStack(Items.IRON_PICKAXE))
            )
        );
        all.add(
            new Check.Entry(
                "Подарок: злой рядом",
                "Рядом стоит кадавр, он не двигается. В руке у тебя железная кирка. Брось её Боре (Q), глядя на него.",
                "Ни фразы, ни улыбки: злой рядом. Если поднимет, молча положит в инвентарь.",
                with -> floor(with, 5, thing(), new ItemStack(Items.IRON_PICKAXE)).acrossPrep(2, GiftsCheck::cadaverNearby)
            )
        );
        all.add(
            new Check.Entry(
                "Подарок: просит топор",
                "У Бори топора нет. Открой колесо (R) и нажми «Добудь дерева». Когда Боря попросит топор, брось ему железный топор (Q).",
                "Как раньше в «Добудь дерева»: берёт топор и говорит свою фразу про топор, не фразу подарка.",
                with -> floor(with, 3, thing(), new ItemStack(Items.IRON_AXE))
            )
        );
        all.add(
            new Check.Entry(
                "Подарок: просит топор, каменный не по навыку",
                "У Бори топора нет, и умеет он только деревянным. В руке у тебя каменный топор. Открой колесо (R), «Попросить…», «Добудь дерева». Когда Боря попросит топор, брось ему каменный (Q).",
                "Боря поднимает топор, вытягивает руку с ним перед собой и полсекунды смотрит на него. Говорит, что таким пока не умеет, глядя на топор. Договорил: кидает топор тебе под ноги. Сразу, не подержав, не возвращает.",
                with -> floor(with, 1, thing(), new ItemStack(Items.STONE_AXE))
            )
        );
        return List.copyOf(all);
    }

    private static List<Check.Entry> place2(GiftsCheck.Genus r2) {
        String he = r2.emph("его", "её");
        String onPrepHim = r2.emph("на него", "на неё");
        String tossIt = ". Брось " + he + " Боре (Q), глядя на него.";
        return List.of(
            new Check.Entry(
                "Подарок: " + r2.name + ", спасибо",
                "У Бори " + r2.ofWhat + " нет. В руке у тебя " + r2.which2("железный", "железная") + tossIt,
                "Поднимает, вытягивает руку "
                    + r2.emph("с ним", "с ней")
                    + " перед собой, полсекунды смотрит "
                    + onPrepHim
                    + " и говорит спасибо, глядя на тебя. "
                    + r2.emph("Его", "Её")
                    + " видно в окне Бори (H).",
                with -> floor(with, 5, thing(), new ItemStack(r2.iron))
            ),
            new Check.Entry(
                "Подарок: " + r2.name + " про запас",
                "У Бори " + r2.which2("железный", "железная") + ". В руке у тебя " + r2.which2("каменный", "каменная") + tossIt,
                "Вытягивает руку "
                    + r2.emph("с каменным", "с каменной")
                    + " "
                    + r2.whom()
                    + ", полсекунды смотрит "
                    + onPrepHim
                    + " и говорит, что возьмёт про запас. У него "
                    + r2.emph("оба", "обе")
                    + ": в ячейке окна Бори (H) "
                    + r2.emph("железный", "железная")
                    + ", "
                    + r2.emph("каменный", "каменная")
                    + " в инвентаре.",
                with -> floor(with, 5, thing(r2.iron), new ItemStack(r2.stone))
            ),
            new Check.Entry(
                "Подарок: " + r2.emph("третий ", "третья ") + r2.name,
                "У Бори "
                    + r2.which2("железный", "железная")
                    + " и "
                    + r2.emph("каменный", "каменная")
                    + ". В руке у тебя "
                    + r2.which2("деревянный", "деревянная")
                    + tossIt,
                "Держит "
                    + r2.which("деревянный", "деревянную")
                    + ", глядит "
                    + onPrepHim
                    + ", говорит, что у него уже "
                    + r2.emph("два", "две")
                    + ", и на «Держи» кидает тебе под ноги. У него остались "
                    + r2.emph("железный", "железная")
                    + " и "
                    + r2.emph("каменный", "каменная")
                    + ".",
                with -> floor(with, 5, thing(r2.iron, r2.stone), new ItemStack(r2.wooden))
            ),
            new Check.Entry(
                "Подарок: " + r2.name + " лучше " + r2.emph("запасного", "запасной"),
                "У Бори "
                    + r2.which2("железный", "железная")
                    + " и "
                    + r2.emph("деревянный", "деревянная")
                    + ". В руке у тебя "
                    + r2.which2("каменный", "каменная")
                    + tossIt,
                "Вытягивает руку "
                    + r2.emph("с твоим каменным", "с твоей каменной")
                    + ", смотрит "
                    + onPrepHim
                    + ", потом на тебя, говорит, что берёт "
                    + r2.emph("его", "её")
                    + " про запас, и на «держи» кидает тебе "
                    + r2.emph("старый деревянный", "старую деревянную")
                    + ". У него "
                    + r2.emph("железный", "железная")
                    + " и "
                    + r2.emph("каменный", "каменная")
                    + ".",
                with -> floor(with, 5, thing(r2.iron, r2.wooden), new ItemStack(r2.stone))
            ),
            new Check.Entry(
                "Подарок: " + r2.name + " лучше " + r2.emph("того", "той") + ", что в деле",
                "У Бори "
                    + r2.which2("каменный", "каменная")
                    + " и "
                    + r2.emph("деревянный", "деревянная")
                    + ". В руке у тебя "
                    + r2.which2("алмазный", "алмазная")
                    + tossIt,
                "Вытягивает руку "
                    + r2.emph("с алмазным", "с алмазной")
                    + " "
                    + r2.whom()
                    + ", смотрит "
                    + onPrepHim
                    + ", потом, глядя на тебя, говорит, что "
                    + r2.emph("он", "она")
                    + " лучше его. Договорил: кидает тебе "
                    + r2.emph("деревянный", "деревянную")
                    + ". У него "
                    + r2.emph("алмазный", "алмазная")
                    + " (в ячейке окна Бори) и "
                    + r2.emph("каменный", "каменная")
                    + ".",
                with -> floor(with, 5, thing(r2.stone, r2.wooden), new ItemStack(r2.diamond))
            )
        );
    }

    private static Check.Entry notAlongStrength(GiftsCheck.Genus r2, String must) {
        return new Check.Entry(
            "Подарок: " + r2.name + " не по силам",
            "Навык инструментов у Бори до каменных. В руке у тебя "
                + r2.which2("алмазный", "алмазная")
                + ". Брось "
                + r2.emph("его", "её")
                + " Боре (Q), глядя на него.",
            must + " В чате серая строка, что нужен навык в окне Бори.",
            with -> floor(with, 2, thing(), new ItemStack(r2.diamond))
        );
    }

    private static Check.Scene floor(Check.Scene with, int tier, ItemStack[] nearBorya, ItemStack... youDat) {
        return HungerCheck.hunger(with, 10.0, b -> {
            skill(tier);
            sack(b, nearBorya);
            Inventory inventoryRef = with.you.getInventory();

            for (int i = 0; i < youDat.length; i++) {
                inventoryRef.setItem((inventoryRef.selected + i) % 9, youDat[i]);
            }
        });
    }

    private static ItemStack[] thing(Item... what) {
        ItemStack[] thing = new ItemStack[what.length];

        for (int i = 0; i < what.length; i++) {
            thing[i] = new ItemStack(what[i]);
        }

        return thing;
    }

    private static ItemStack[] full() {
        ItemStack[] thing = new ItemStack[28];
        thing[0] = new ItemStack(Items.IRON_PICKAXE);

        for (int i = 1; i < thing.length; i++) {
            thing[i] = new ItemStack(Items.OAK_PLANKS, 64);
        }

        return thing;
    }

    private static ItemStack almostBroke(Item what) {
        ItemStack s = new ItemStack(what);
        s.setDamageValue(s.getMaxDamage() - 10);
        return s;
    }

    static void skill(int tier) {
        for (int with = 1; with <= 5; with++) {
            if (with != tier && OpenSkills.opens("borya", "и" + with)) {
                OpenSkills.againKey("borya", "и" + with);
            }
        }

        if (tier > 0) {
            OpenSkills.opens2("borya", "и" + tier);
        }

        OpenSkills.closesBranch("fight");
        if (OpenSkills.opens("borya", "бой")) {
            OpenSkills.againKey("borya", "бой");
        }
    }

    static void sack(BoryaEntity b, ItemStack... thing) {
        b.gear().alreadyAsked();
        b.gear().tool().withoutBreakTime();
        b.bag().setItem(35, new ItemStack(Items.DIRT, 64));
        b.bag().setItem(36, new ItemStack(Items.DIRT, 64));

        for (ItemStack in : thing) {
            if (b.bag() instanceof BoryaSack sack) {
                sack.addItem(in);
            }
        }
    }

    private static void cadaverNearby(BoryaEntity b) {
        ServerLevel world3 = (ServerLevel)b.level();
        int x = b.getBlockX() + 7;
        int z = b.getBlockZ() - 7;
        Husk cadaver = (Husk)EntityType.HUSK.create(world3);
        if (cadaver != null) {
            cadaver.moveTo(x + 0.5, world3.getHeight(Types.MOTION_BLOCKING_NO_LEAVES, x, z), z + 0.5, 135.0F, 0.0F);
            cadaver.setNoAi(true);
            cadaver.setPersistenceRequired();
            world3.addFreshEntity(cadaver);
        }
    }

    private record Genus(String name, String whomGen, String ofWhat, boolean he, Item wooden, Item stone, Item iron, Item diamond) {
        String emph(String male, String female) {
            return this.he ? male : female;
        }

        String which2(String male, String female) {
            return this.emph(male, female) + " " + this.name;
        }

        String which(String male, String female) {
            return this.emph(male, female) + " " + this.whomGen;
        }

        String whom() {
            return this.he ? this.name + "ом" : this.name.substring(0, this.name.length() - 1) + "ой";
        }
    }
}
