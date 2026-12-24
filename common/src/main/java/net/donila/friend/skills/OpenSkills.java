package net.donila.friend.skills;

import java.util.ArrayList;
import java.util.List;

public final class OpenSkills {
    public static final String BORYA = "borya";
    public static final String FIGHT = "fight";
    public static final String MINE = "mine";
    public static final String GARDEN = "garden";
    public static final String HERD = "herd";

    private OpenSkills() {
    }

    public static boolean opens(String branch, String id) {
        return list2().contains(branch + "." + id);
    }

    public static synchronized boolean againKey(String branch, String id) {
        List<String> newOnes = new ArrayList<>(list2());
        String key = branch + "." + id;
        boolean opens = !newOnes.remove(key);
        if (opens) {
            newOnes.add(key);
        }

        saved(newOnes);
        return opens;
    }

    public static synchronized void opens2(String branch, String id) {
        String key = branch + "." + id;
        if (!list2().contains(key)) {
            List<String> newOnes = new ArrayList<>(list2());
            newOnes.add(key);
            saved(newOnes);
        }
    }

    public static synchronized void closesBranch(String branch) {
        List<String> newOnes = new ArrayList<>(list2());
        newOnes.removeIf(toward -> toward.startsWith(branch + "."));
        saved(newOnes);
    }

    public static int tool() {
        for (int st = 5; st >= 1; st--) {
            if (opens("borya", "и" + st)) {
                return st;
            }
        }

        return 0;
    }

    public static boolean fight() {
        return opens("borya", "бой");
    }

    public static boolean mine() {
        return opens("borya", "шахта");
    }

    public static boolean mines2() {
        return opens("borya", "добыча");
    }

    public static boolean garden() {
        return opens("borya", BoryaSkills.BED);
    }

    public static boolean husbandry() {
        return opens("borya", BoryaSkills.BEAST);
    }

    public static int opensInBranch(String branch) {
        String prefix = branch + ".";
        int n = 0;
        for (String toward : list2()) {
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
