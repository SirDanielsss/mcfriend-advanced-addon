/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.face;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import net.donila.friend.McFriend;

public final class Trick {
    public static final int NO = 0;
    public static final int ARROW = 1;
    public static final int LOWER_IT = 2;
    public static final int PINCH = 3;
    public static final int FELINE = 4;
    public static final int HIT = 5;
    public static final int SURPRISE = 6;
    public static final int STRENGTH_PINCH = 7;
    public static final int QUESTION = 8;
    public static final int GLAD = 9;
    public static final int NOT_FRIGHT = 10;
    public static final int ANGRY = 11;
    public static final int GRIEF = 12;
    public static final int HURT = 13;
    public static final int UNHAPPY = 14;
    public static final int ALERT = 15;
    public static final int FEAR_N = 16;
    public static final int HUNT = 17;
    public static final int RANDOM = 4;
    public static final int ALL = 17;
    public static final int OWN_WITH = 18;
    private static final float OWN_DEPARTURE = 0.15f;
    private static final float OWN_RETURN = 0.45f;
    public static final String[] NAME = new String[]{"—", "стрельнуть глазами", "опустить взгляд", "прищуриться", "кошачий взгляд", "испуг от удара", "удивление", "сильный прищур", "вопрос", "радость", "не испугался", "злость", "грусть", "обида", "недовольный", "настороженный", "страх", "охотничий"};
    private static final float[] DEPARTURE = new float[]{0.0f, 0.09f, 0.15f, 0.12f, 0.2f, 0.0f, 0.12f, 0.25f, 0.12f, 0.2f, 0.25f, 0.15f, 0.25f, 0.15f, 0.3f, 0.15f, 0.12f, 0.15f};
    private static final float[] RETURN = new float[]{0.0f, 0.13f, 0.22f, 0.18f, 0.3f, 0.0f, 0.45f, 0.35f, 0.35f, 0.45f, 0.45f, 0.45f, 0.45f, 0.45f, 5.0f, 0.45f, 0.45f, 0.45f};
    private static final float[] HOLD_SHARE = new float[]{0.0f, 0.45f, 1.2f, 1.0f, 1.6f, 1.0f, 1.0f, 1.0f, 1.0f, 1.0f, 1.0f, 1.0f, 1.0f, 1.0f, 1.0f, 1.0f, 1.0f, 1.0f};
    private static final float[][] FACE_SKIN = new float[][]{{8.7f, 0.0f, 14.0f, -1.1f, 22.0f, -10.0f, 12.0f, 4.0f, 1.0f, 0.0f}, {4.0f, 0.0f, 29.0f, -1.0f, 4.0f, 0.0f, 29.0f, 1.0f, 0.917f, 6.0f}, {12.0f, 0.0f, 18.0f, 0.0f, 12.0f, 0.0f, 18.0f, 0.0f, 1.0f, 0.0f}, {44.0f, 24.0f, 12.0f, -6.0f, 44.0f, -24.0f, 12.0f, 6.0f, 0.74242425f, -17.0f}, {18.8f, -8.2f, 10.0f, 0.0f, 18.8f, 8.2f, 10.0f, 0.0f, 0.945f, -35.0f}, {34.0f, 14.0f, 28.0f, -6.0f, 34.0f, -14.0f, 28.0f, 6.0f, 0.84f, -10.0f}, {44.3f, 8.4f, 14.0f, -2.0f, 44.3f, -8.4f, 14.0f, 2.0f, 0.93f, 0.0f}, {13.0f, 9.0f, 11.0f, -1.5f, 13.0f, -9.0f, 11.0f, 1.5f, 0.9f, 0.0f}, {-2.0f, 1.2f, -2.0f, 0.0f, -2.0f, -1.2f, -2.0f, 0.0f, 0.759f, -1.1f}, {-10.0f, 0.0f, -2.0f, 0.0f, -10.0f, 0.0f, -2.0f, 0.0f, 1.3f, 1.0f}};
    private static final float FEAR_N_GAP_N = 0.781f;
    private static final float HUNT_GAP_N = 1.025f;
    private static final float HUNT_TOP_OFF_FROM = -10.0f;
    private static final float HUNT_TOP_TO = 20.0f;
    private static final float FRIGHT_TILT = 1.2f;
    private static final float FRIGHT_PUPIL = 0.628f;
    private static final float FRIGHT_UP = -1.1f;
    private static final float SPAN = 1.5f;
    public static final int NUMBERS = 12;
    public static final float WIDTH = 0.35f;
    private static final float BY_CLOSES2 = 0.05f;
    private static final float BY_CLOSES = 0.03f;
    private static final float BY_FLUNG_OPEN2 = 0.09f;
    private static final float BY_RETURN_ALONG_DEFAULT = 3.0f;
    private static final float BY_RETURN_FLOOR = 0.05f;
    private static final float BY_FLUNG_OPEN = -2.0f;
    private static final float PINCH_SHARE = 0.6f;
    private static final float STRENGTH_PINCH_SHARE = 0.2f;
    private static final float PINCH_TOP = 0.6f;
    public static final float GAP_N_SH = 28.0f;
    public static final float GAP_N_IN = 293.0f;
    static final float GAP_N_NOT_ALREADY = 20.0f;

    private Trick() {
    }

    public static int all2() {
        return 17 + OwnOnes.ALL.size();
    }

    public static Integer own(String name) {
        String i2 = name == null ? "" : name.trim().toLowerCase(Locale.ROOT);
        for (int toward = 0; toward < OwnOnes.ALL.size(); ++toward) {
            if (!OwnOnes.ALL.get(toward).name().equals(i2)) continue;
            return 18 + toward;
        }
        return null;
    }

    public static String name(int which) {
        int i = Math.abs(which);
        if (i < NAME.length) {
            return NAME[i];
        }
        return i <= Trick.all2() ? OwnOnes.ALL.get(i - 18).name() : "выходка " + which;
    }

    /*
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    private static List<OwnThing> readItOwn() {
        ArrayList<OwnThing> own = new ArrayList<OwnThing>();
        String file = "assets/mcfriend/faces.json";
        try (InputStream in = Trick.class.getClassLoader().getResourceAsStream(file);){
            if (in == null) {
                List<OwnThing> list = List.of();
                return list;
            }
            JsonObject all = new JsonParser().parse((Reader)new InputStreamReader(in, StandardCharsets.UTF_8)).getAsJsonObject();
            HashSet<String> were = new HashSet<String>(List.of(NAME));
            for (JsonElement eh : all.getAsJsonArray("лица")) {
                try {
                    JsonObject l = eh.getAsJsonObject();
                    String name = l.get("имя").getAsString().trim().toLowerCase(Locale.ROOT);
                    JsonObject ch = l.getAsJsonObject("ч");
                    if (name.isEmpty() || !were.add(name)) {
                        McFriend.LOGGER.warn("Лица: «{}» — пустое имя или уже есть, пропускаю", name);
                        continue;
                    }
                    own.add(new OwnThing(name, new float[]{Trick.eyelid(ch, "лвв"), Trick.tilt(ch, "лвн"), Trick.eyelid(ch, "лнв"), Trick.tilt(ch, "лнн"), Trick.eyelid(ch, "пвв"), Trick.tilt(ch, "пвн"), Trick.eyelid(ch, "пнв"), Trick.tilt(ch, "пнн"), Math.max(40.0f, Math.min(150.0f, Trick.numbers2(ch, "размер", 100.0f))) / 100.0f, Math.max(-130.0f, Math.min(130.0f, Trick.numbers2(ch, "зу", 0.0f)))}));
                }
                catch (RuntimeException trouble) {
                    McFriend.LOGGER.warn("Лица: запись {} не разобрал — {}", eh, trouble.toString());
                }
            }
            McFriend.LOGGER.info("Лица: своих {} из {}", own.size(), file);
            return List.copyOf(own);
        }
        catch (Exception trouble) {
            McFriend.LOGGER.warn("Лица: {} не прочитался — {}", file, trouble.toString());
        }
        return List.copyOf(own);
    }

    private static float numbers2(JsonObject ch, String key, float no) {
        return ch.has(key) ? ch.get(key).getAsFloat() : no;
    }

    private static float eyelid(JsonObject ch, String key) {
        return Math.max(-10.0f, Math.min(100.0f, Trick.numbers2(ch, key, 0.0f)));
    }

    private static float tilt(JsonObject ch, String key) {
        return Math.max(-35.0f, Math.min(35.0f, Trick.numbers2(ch, key, 0.0f)));
    }

    private static float departure(int i) {
        return i <= 17 ? DEPARTURE[i] : 0.15f;
    }

    private static float returnName(int i) {
        return i <= 17 ? RETURN[i] : 0.45f;
    }

    private static float holdShare(int i) {
        return i <= 17 ? HOLD_SHARE[i] : 1.0f;
    }

    public static float shiftNBehind(int which) {
        int i = Math.abs(which);
        if (i <= 0 || i > Trick.all2()) {
            return 0.2f;
        }
        return i == 5 ? 0.08f : Math.max(0.05f, Trick.departure(i));
    }

    public static float frightPlays(float hold2) {
        return 0.17f + Math.max(0.0f, hold2) * HOLD_SHARE[5];
    }

    public static float lasts(int which, float hold2) {
        return Trick.lasts(which, hold2, 3.0f);
    }

    public static float lasts(int which, float hold2, float returnNameBehind) {
        int i = Math.abs(which);
        if (i <= 0 || i > Trick.all2()) {
            return 0.0f;
        }
        if (i == 5) {
            return 0.17f + Math.max(0.0f, hold2) * Trick.holdShare(i) + Math.max(0.05f, returnNameBehind);
        }
        return Trick.departure(i) + Math.max(0.0f, hold2) * Trick.holdShare(i) + Trick.returnName(i);
    }

    public static float holdTo(int which, float pastTense) {
        int i = Math.abs(which);
        if (i <= 0 || i > Trick.all2() || Trick.holdShare(i) <= 0.0f) {
            return 0.0f;
        }
        float departure = i == 5 ? 0.17f : Trick.departure(i);
        return Math.max(0.0f, (pastTense - departure) / Trick.holdShare(i));
    }

    public static float holdStill(int which, float pastTense, float more) {
        int i = Math.abs(which);
        if (i <= 0 || i > Trick.all2() || Trick.holdShare(i) <= 0.0f) {
            return 0.0f;
        }
        float departure = i == 5 ? 0.17f : Trick.departure(i);
        return Math.max(0.0f, (pastTense - departure + more) / Trick.holdShare(i));
    }

    public static boolean returnName2(int which, float pastTense, float hold2) {
        int i = Math.abs(which);
        if (i <= 0 || i > Trick.all2()) {
            return false;
        }
        float departure = i == 5 ? 0.17f : Trick.departure(i);
        return pastTense >= departure + Math.max(0.0f, hold2) * Trick.holdShare(i);
    }

    public static float[] step2(int which, float pastTense, float hold2, float baseTop, float baseLower) {
        return Trick.step2(which, pastTense, hold2, baseTop, baseLower, 3.0f);
    }

    public static float[] step2(int which, float pastTense, float hold2, float baseTop, float baseLower, float returnNameBehind) {
        return Trick.step2(which, pastTense, hold2, new float[]{baseTop, 0.0f, baseLower, 0.0f, baseTop, 0.0f, baseLower, 0.0f}, returnNameBehind);
    }

    public static float[] step2(int which, float pastTense, float hold2, float[] eyelids, float returnNameBehind) {
        return Trick.step2(which, pastTense, hold2, eyelids, returnNameBehind, 0.0f);
    }

    public static float[] step2(int which, float pastTense, float hold2, float[] eyelids, float returnNameBehind, float dream) {
        return Trick.step2(which, pastTense, hold2, eyelids, returnNameBehind, dream, 0.0f);
    }

    public static float[] step2(int which, float pastTense, float hold2, float[] eyelids, float returnNameBehind, float dream, float STRENGTH) {
        int i = Math.abs(which);
        if (i <= 0 || i > Trick.all2() || pastTense < 0.0f || pastTense >= Trick.lasts(which, hold2, returnNameBehind)) {
            return null;
        }
        if (i >= 8) {
            return Trick.faceSkin(i, Trick.share2(which, pastTense, hold2), eyelids, dream, STRENGTH);
        }
        float baseTop = Math.max(eyelids[0], eyelids[4]);
        float baseLower = Math.max(eyelids[2], eyelids[6]);
        float[] six = i == 5 ? Trick.fright(pastTense, hold2, baseTop, baseLower, returnNameBehind) : Trick.delta(which, Trick.share2(which, pastTense, hold2), baseTop, baseLower);
        float[] from = new float[12];
        System.arraycopy(six, 0, from, 0, six.length);
        from[6] = six[2];
        from[7] = six[3];
        if (i == 5) {
            float d3 = six[4];
            from[8] = (1.2f - eyelids[1]) * d3;
            from[10] = (-1.2f - eyelids[5]) * d3;
            from[5] = -1.0628572f * d3;
            from[1] = -0.73333335f * d3;
        }
        return from;
    }

    private static float[] faceSkin(int i, float share2, float[] eyelids, float dream, float STRENGTH) {
        float[] from = new float[12];
        if (share2 <= 0.0f) {
            return from;
        }
        float[] toward = i > 17 ? OwnOnes.ALL.get(i - 18).ch() : FACE_SKIN[i - 8];
        float topPicture3L = toward[0];
        float topPicture3P = toward[4];
        if (i == 17) {
            topPicture3P = topPicture3L = -10.0f + 30.0f * Math.max(0.0f, Math.min(1.0f, STRENGTH));
        }
        float topL = Trick.dreamTop(topPicture3L, toward[2], dream);
        float topP = Trick.dreamTop(topPicture3P, toward[6], dream);
        from[2] = (topL - eyelids[0]) * share2;
        from[8] = (toward[1] - eyelids[1]) * share2;
        from[3] = (toward[2] - eyelids[2]) * share2;
        from[9] = (toward[3] - eyelids[3]) * share2;
        from[6] = (topP - eyelids[4]) * share2;
        from[10] = (toward[5] - eyelids[5]) * share2;
        from[7] = (toward[6] - eyelids[6]) * share2;
        from[11] = (toward[7] - eyelids[7]) * share2;
        from[5] = (toward[8] - 1.0f) / 0.35f * share2;
        from[1] = toward[9] / 1.5f * share2;
        if (i == 16) {
            from[4] = 0.781f * share2;
        }
        if (i == 17) {
            from[4] = 1.025f * share2;
        }
        return from;
    }

    static float dreamTop(float top, float lower, float dream) {
        return Math.max(top, Math.min(top + dream, 100.0f - lower - 20.0f));
    }

    private static float[] fright(float pastTense, float hold2, float baseTop, float baseLower, float returnNameBehind) {
        float returnName = Math.max(0.05f, returnNameBehind);
        float[] from = new float[6];
        float tr1 = 0.05f;
        float tr2 = tr1 + 0.03f;
        float tr3 = tr2 + 0.09f;
        float tr4 = tr3 + Math.max(0.0f, hold2) * HOLD_SHARE[5];
        float closeUp = 102.0f - baseLower - baseTop;
        float flungTop = -2.0f - baseTop;
        float flungLower = -2.0f - baseLower;
        if (pastTense < tr1) {
            from[2] = Trick.smoothOut(pastTense / 0.05f) * closeUp;
        } else if (pastTense < tr2) {
            from[2] = closeUp;
        } else if (pastTense < tr3) {
            float d3 = Trick.smoothOut((pastTense - tr2) / 0.09f);
            from[2] = closeUp + (flungTop - closeUp) * d3;
            from[3] = flungLower * d3;
            from[4] = d3;
        } else if (pastTense < tr4) {
            from[2] = flungTop;
            from[3] = flungLower;
            from[4] = 1.0f;
        } else {
            float d3 = Trick.smoothOut(1.0f - (pastTense - tr4) / returnName);
            from[2] = flungTop * d3;
            from[3] = flungLower * d3;
            from[4] = d3;
        }
        return from;
    }

    public static float share2(int which, float pastTense, float hold2) {
        int i = Math.abs(which);
        if (i <= 0 || i > Trick.all2() || pastTense < 0.0f) {
            return -1.0f;
        }
        float d1 = Trick.departure(i);
        float d22 = d1 + Math.max(0.0f, hold2) * Trick.holdShare(i);
        float d3 = d22 + Trick.returnName(i);
        if (pastTense >= d3) {
            return -1.0f;
        }
        if (pastTense < d1) {
            return Trick.smoothOut(pastTense / d1);
        }
        if (pastTense < d22) {
            return 1.0f;
        }
        return Trick.smoothOut(1.0f - (pastTense - d22) / Trick.returnName(i));
    }

    public static float[] delta(int which, float share2, float baseTop, float baseLower) {
        float[] from = new float[6];
        if (share2 <= 0.0f) {
            return from;
        }
        float sides = which < 0 ? -1.0f : 1.0f;
        switch (Math.abs(which)) {
            case 1: {
                from[0] = share2 * 26.0f * sides;
                break;
            }
            case 2: {
                from[1] = -share2 * 38.0f;
                from[2] = share2 * 10.0f;
                break;
            }
            case 3: {
                float byTake = Math.max(0.0f, 100.0f - baseTop - baseLower) * 0.39999998f * share2;
                from[2] = byTake * 0.6f;
                from[3] = byTake * 0.39999998f;
                break;
            }
            case 7: {
                float byTake = Math.max(0.0f, 100.0f - baseTop - baseLower) * 0.8f * share2;
                from[2] = byTake * 0.6f;
                from[3] = byTake * 0.39999998f;
                break;
            }
            case 4: {
                from[4] = share2;
                break;
            }
            case 6: {
                from[2] = (-2.0f - baseTop) * share2;
                from[3] = (-2.0f - baseLower) * share2;
                from[5] = share2;
                break;
            }
        }
        return from;
    }

    public static int choice(double even, float[] weight) {
        float all2 = 0.0f;
        for (int i = 0; i < 4 && i < weight.length; ++i) {
            all2 += Math.max(0.0f, weight[i]);
        }
        if (all2 <= 0.0f) {
            return 0;
        }
        double toward = even * (double)all2;
        for (int i = 0; i < 4 && i < weight.length; ++i) {
            if (!((toward -= (double)Math.max(0.0f, weight[i])) <= 0.0)) continue;
            return i + 1;
        }
        return 4;
    }

    private static float smoothOut(float x) {
        x = Math.max(0.0f, Math.min(1.0f, x));
        return x * x * (3.0f - 2.0f * x);
    }

    private static final class OwnOnes {
        static final List<OwnThing> ALL = Trick.readItOwn();

        private OwnOnes() {
        }
    }

    private record OwnThing(String name, float[] ch) {
    }
}

