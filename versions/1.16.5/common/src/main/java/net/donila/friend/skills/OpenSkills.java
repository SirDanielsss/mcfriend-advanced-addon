/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.skills;

import java.util.ArrayList;
import java.util.List;
import net.donila.friend.skills.WorldSkills;

public final class OpenSkills {
    public static final String BORYA = "borya";
    public static final String FIGHT = "fight";
    public static final String MINE = "mine";
    public static final String GARDEN = "garden";
    public static final String HERD = "herd";

    private OpenSkills() {
    }

    public static boolean opens(String branch, String id) {
        return OpenSkills.list2().contains(branch + "." + id);
    }

    public static synchronized boolean againKey(String branch, String id) {
        String key;
        boolean opens;
        ArrayList<String> newOnes = new ArrayList<String>(OpenSkills.list2());
        boolean bl = opens = !newOnes.remove(key = branch + "." + id);
        if (opens) {
            newOnes.add(key);
        }
        OpenSkills.saved(newOnes);
        return opens;
    }

    public static synchronized void opens2(String branch, String id) {
        String key = branch + "." + id;
        if (OpenSkills.list2().contains(key)) {
            return;
        }
        ArrayList<String> newOnes = new ArrayList<String>(OpenSkills.list2());
        newOnes.add(key);
        OpenSkills.saved(newOnes);
    }

    public static synchronized void closesBranch(String branch) {
        ArrayList<String> newOnes = new ArrayList<String>(OpenSkills.list2());
        newOnes.removeIf(toward -> toward.startsWith(branch + "."));
        OpenSkills.saved(newOnes);
    }

    public static int tool() {
        for (int st = 5; st >= 1; --st) {
            if (!OpenSkills.opens(BORYA, "и" + st)) continue;
            return st;
        }
        return 0;
    }

    public static boolean fight() {
        return OpenSkills.opens(BORYA, "бой");
    }

    public static boolean mine() {
        return OpenSkills.opens(BORYA, "шахта");
    }

    public static boolean mines2() {
        return OpenSkills.opens(BORYA, "добыча");
    }

    public static boolean garden() {
        return OpenSkills.opens(BORYA, BoryaSkills.BED);
    }

    public static boolean husbandry() {
        return OpenSkills.opens(BORYA, BoryaSkills.BEAST);
    }

    public static int opensInBranch(String branch) {
        String prefix = branch + ".";
        int n = 0;
        for (String toward : OpenSkills.list2()) {
            if (toward.startsWith(prefix)) {
                n++;
            }
        }
        return n;
    }

    private static List<String> list2() {
        return WorldSkills.get().opens2;
    }

    private static void saved(List<String> newOnes) {
        WorldSkills p = WorldSkills.get();
        p.opens2 = List.copyOf(newOnes);
        p.changed();
    }
}

