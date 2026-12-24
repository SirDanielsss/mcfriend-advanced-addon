/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.nodes.built;

import net.donila.friend.nodes.Words;

final class DictionaryCheck {
    private DictionaryCheck() {
    }

    private static void everyWord() {
        Words.meterBelow("сытость", 1.0);
        Words.meterAbove("сытость", 1.0);
        Words.belt("сытость", new double[]{3.0, 5.0, 7.0}, "меньше 3", "от 3 до 5", "от 5 до 7", "7 и больше");
        Words.sumBelow("сытость", "сытость", 1.0);
        Words.flagSet("проба");
        Words.markSet("проба");
        Words.counterReached("проба", 1.0);
        Words.bagHas("лишнее");
        Words.costly(Words.playerNear(1.0));
        Words.chestNear("игрока", 1.0);
        Words.chance(0.5);
        Words.switchOn("ходить за мной");
        Words.setFlag("проба");
        Words.clearFlag("проба");
        Words.setMark("проба", 1.0);
        Words.countUp("проба");
        Words.resetCounters();
        Words.changeMeter("сытость", 1.0);
        Words.goTo("сундук");
        Words.comeTo(1.0);
        Words.putIntoChest("лишнее");
        Words.eat("скромное");
        Words.eatGift();
        Words.giveBack();
        Words.giveTo("лишнее", "число", 1, "скромное");
        Words.giftMatches("лишнее");
        Words.foodThatFits();
        Words.happened("игрок дал", "лишнее", 1.0);
        Words.talk("проба", "проба", "да", 1.0, "да", 1.0, "проба");
        Words.waitFor(1.0, 1.0);
        Words.lookAt("игрока", 1.0, 1.0);
    }
}

