package net.donila.friend.debug;

import java.util.List;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public final class TrashGiftCheck {
    static final List<Check.Entry> P_18 = List.of(
        new Check.Entry(
            "Проба: подарок или мусор",
            "Он сыт и ничем не занят. У тебя маки, три железные кирки и земля. Кидай Боре по одной (Q) как угодно: глядя на него, под ноги, мимо, боком и спиной, издалека, на бегу. Что он решил и почему, пишется в лог.",
            "От 65% это подарок: поднимает, а если лежит дальше руки, подходит. Мусор: глянет на него секунду, отвернётся и не возьмёт.",
            with -> HungerCheck.hunger(
                with,
                9.5,
                b -> {
                    b.addTag("mcfriend.proba_podarka");
                    GiftsCheck.sack(b);
                    youDat(
                        with,
                        new ItemStack(Items.POPPY, 32),
                        new ItemStack(Items.IRON_PICKAXE),
                        new ItemStack(Items.IRON_PICKAXE),
                        new ItemStack(Items.IRON_PICKAXE),
                        new ItemStack(Items.DIRT, 16)
                    );
                }
            )
        ),
        new Check.Entry(
            "Подарок или мусор: «Это тебе»",
            "Он сыт и ничем не занят. У тебя маки. Повернись к нему спиной и кинь мак (Q). Потом открой колесо (R) и выбери «Это тебе».",
            "Мак за спиной для него мусор: глянет на него и отвернётся, не возьмёт. В колесе есть «Это тебе»: после него подходит к маку, поднимает и дальше как с подаренным цветком.",
            with -> HungerCheck.hunger(with, 9.5, b -> {
                b.addTag("mcfriend.proba_podarka");
                GiftsCheck.sack(b);
                youDat(with, new ItemStack(Items.POPPY, 8));
            })
        ),
        new Check.Entry(
            "Подарок или мусор: три подарка",
            "Он сыт и ничем не занят. У тебя мак, кирка и земля. Отойди на два шага назад, чтобы он был в 5 блоках. Повернись к нему и кинь подряд мак, кирку и землю (Q на каждой): они упадут, не долетев до него.",
            "Все три для него подарки. Ходит за каждой по очереди, ближней первой, и поднимает все три. Было: шёл только за одной.",
            with -> HungerCheck.hunger(with, 9.5, b -> {
                b.addTag("mcfriend.proba_podarka");
                GiftsCheck.sack(b);
                youDat(with, new ItemStack(Items.POPPY), new ItemStack(Items.IRON_PICKAXE), new ItemStack(Items.DIRT, 4));
            })
        ),
        new Check.Entry(
            "Подарок или мусор: на ходу",
            "Он сыт. У тебя маки. Нажми R, «Иди за мной», и иди вперёд. На ходу обернись к нему и кинь мак в сторону от него, в 3–4 блока. Иди дальше.",
            "Отходит за маком, поднимает его и снова идёт за тобой. Было: с «Иди за мной» за брошенным не отходил.",
            with -> HungerCheck.hunger(with, 9.5, b -> {
                b.addTag("mcfriend.proba_podarka");
                GiftsCheck.sack(b);
                youDat(with, new ItemStack(Items.POPPY, 8));
            })
        ),
        new Check.Entry(
            "Подарок или мусор: просьба еды",
            "Он голоден, еды нет нигде. У тебя хлеб. Он попросит еду: повернись к нему спиной и кинь хлеб себе под ноги (Q).",
            "Хлеб на его просьбу он берёт без суда, как бы ты ни кинул: идёт за ним, ест и говорит спасибо.",
            with -> HungerCheck.hunger(with, 4.0, b -> {
                b.addTag("mcfriend.proba_podarka");
                b.addTag("голод_без_обхода");
                GiftsCheck.sack(b);
                youDat(with, new ItemStack(Items.BREAD, 3));
            })
        )
    );
    static final List<Check.Entry> ITEM = P_18;

    private TrashGiftCheck() {
    }

    private static void youDat(Check.Scene with, ItemStack... what) {
        Inventory inventoryRef = with.you.getInventory();

        for (int i = 0; i < what.length; i++) {
            inventoryRef.setItem((inventoryRef.selected + i) % 9, what[i]);
        }
    }
}
