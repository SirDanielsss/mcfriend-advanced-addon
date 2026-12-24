package net.donila.friend.face;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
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
    private static final float OWN_DEPARTURE = 0.15F;
    private static final float OWN_RETURN = 0.45F;
    public static final String[] NAME = new String[]{
        "—",
        "стрельнуть глазами",
        "опустить взгляд",
        "прищуриться",
        "кошачий взгляд",
        "испуг от удара",
        "удивление",
        "сильный прищур",
        "вопрос",
        "радость",
        "не испугался",
        "злость",
        "грусть",
        "обида",
        "недовольный",
        "настороженный",
        "страх",
        "охотничий"
    };
    private static final float[] DEPARTURE = new float[]{
        0.0F, 0.09F, 0.15F, 0.12F, 0.2F, 0.0F, 0.12F, 0.25F, 0.12F, 0.2F, 0.25F, 0.15F, 0.25F, 0.15F, 0.3F, 0.15F, 0.12F, 0.15F
    };
    private static final float[] RETURN = new float[]{
        0.0F, 0.13F, 0.22F, 0.18F, 0.3F, 0.0F, 0.45F, 0.35F, 0.35F, 0.45F, 0.45F, 0.45F, 0.45F, 0.45F, 5.0F, 0.45F, 0.45F, 0.45F
    };
    private static final float[] HOLD_SHARE = new float[]{
        0.0F, 0.45F, 1.2F, 1.0F, 1.6F, 1.0F, 1.0F, 1.0F, 1.0F, 1.0F, 1.0F, 1.0F, 1.0F, 1.0F, 1.0F, 1.0F, 1.0F, 1.0F
    };
    private static final float[][] FACE_SKIN = new float[][]{
        {8.7F, 0.0F, 14.0F, -1.1F, 22.0F, -10.0F, 12.0F, 4.0F, 1.0F, 0.0F},
        {4.0F, 0.0F, 29.0F, -1.0F, 4.0F, 0.0F, 29.0F, 1.0F, 0.917F, 6.0F},
        {12.0F, 0.0F, 18.0F, 0.0F, 12.0F, 0.0F, 18.0F, 0.0F, 1.0F, 0.0F},
        {44.0F, 24.0F, 12.0F, -6.0F, 44.0F, -24.0F, 12.0F, 6.0F, 0.74242425F, -17.0F},
        {18.8F, -8.2F, 10.0F, 0.0F, 18.8F, 8.2F, 10.0F, 0.0F, 0.945F, -35.0F},
        {34.0F, 14.0F, 28.0F, -6.0F, 34.0F, -14.0F, 28.0F, 6.0F, 0.84F, -10.0F},
        {44.3F, 8.4F, 14.0F, -2.0F, 44.3F, -8.4F, 14.0F, 2.0F, 0.93F, 0.0F},
        {13.0F, 9.0F, 11.0F, -1.5F, 13.0F, -9.0F, 11.0F, 1.5F, 0.9F, 0.0F},
        {-2.0F, 1.2F, -2.0F, 0.0F, -2.0F, -1.2F, -2.0F, 0.0F, 0.759F, -1.1F},
        {-10.0F, 0.0F, -2.0F, 0.0F, -10.0F, 0.0F, -2.0F, 0.0F, 1.3F, 1.0F}
    };
    private static final float FEAR_N_GAP_N = 0.781F;
    private static final float HUNT_GAP_N = 1.025F;
    private static final float HUNT_TOP_OFF_FROM = -10.0F;
    private static final float HUNT_TOP_TO = 20.0F;
    private static final float FRIGHT_TILT = 1.2F;
    private static final float FRIGHT_PUPIL = 0.628F;
    private static final float FRIGHT_UP = -1.1F;
    private static final float SPAN = 1.5F;
    public static final int NUMBERS = 12;
    public static final float WIDTH = 0.35F;
    private static final float BY_CLOSES2 = 0.05F;
    private static final float BY_CLOSES = 0.03F;
    private static final float BY_FLUNG_OPEN2 = 0.09F;
    private static final float BY_RETURN_ALONG_DEFAULT = 3.0F;
    private static final float BY_RETURN_FLOOR = 0.05F;
    private static final float BY_FLUNG_OPEN = -2.0F;
    private static final float PINCH_SHARE = 0.6F;
    private static final float STRENGTH_PINCH_SHARE = 0.2F;
    private static final float PINCH_TOP = 0.6F;
    public static final float GAP_N_SH = 28.0F;
    public static final float GAP_N_IN = 293.0F;
    static final float GAP_N_NOT_ALREADY = 20.0F;

    private Trick() {
    }

    public static int all2() {
        return 17 + Trick.OwnOnes.ALL.size();
    }

    public static Integer own(String name) {
        String i2 = name == null ? "" : name.trim().toLowerCase(Locale.ROOT);

        for (int toward = 0; toward < Trick.OwnOnes.ALL.size(); toward++) {
            if (Trick.OwnOnes.ALL.get(toward).name().equals(i2)) {
                return 18 + toward;
            }
        }

        return null;
    }

    public static String name(int which) {
        int i = Math.abs(which);
        if (i < NAME.length) {
            return NAME[i];
        } else {
            return i <= all2() ? Trick.OwnOnes.ALL.get(i - 18).name() : "выходка " + which;
        }
    }

    private static List<Trick.OwnThing> readItOwn() {
        List<Trick.OwnThing> own = new ArrayList<>();
        String file = "assets/mcfriend/faces.json";

        try (InputStream in = Trick.class.getClassLoader().getResourceAsStream(file)) {
            if (in == null) {
                return List.of();
            }

            JsonObject all = JsonParser.parseReader(new InputStreamReader(in, StandardCharsets.UTF_8)).getAsJsonObject();
            Set<String> were = new HashSet<>(List.of(NAME));

            for (JsonElement eh : all.getAsJsonArray("лица")) {
                try {
                    JsonObject l = eh.getAsJsonObject();
                    String name = l.get("имя").getAsString().trim().toLowerCase(Locale.ROOT);
                    JsonObject ch = l.getAsJsonObject("ч");
                    if (!name.isEmpty() && were.add(name)) {
                        own.add(
                            new Trick.OwnThing(
                                name,
                                new float[]{
                                    eyelid(ch, "лвв"),
                                    tilt(ch, "лвн"),
                                    eyelid(ch, "лнв"),
                                    tilt(ch, "лнн"),
                                    eyelid(ch, "пвв"),
                                    tilt(ch, "пвн"),
                                    eyelid(ch, "пнв"),
                                    tilt(ch, "пнн"),
                                    Math.max(40.0F, Math.min(150.0F, numbers2(ch, "размер", 100.0F))) / 100.0F,
                                    Math.max(-130.0F, Math.min(130.0F, numbers2(ch, "зу", 0.0F)))
                                }
                            )
                        );
                    } else {
                        McFriend.LOGGER.warn("Лица: «{}» — пустое имя или уже есть, пропускаю", name);
                    }
                } catch (RuntimeException trouble) {
                    McFriend.LOGGER.warn("Лица: запись {} не разобрал — {}", eh, trouble.toString());
                }
            }

            McFriend.LOGGER.info("Лица: своих {} из {}", own.size(), file);
        } catch (Exception trouble) {
            McFriend.LOGGER.warn("Лица: {} не прочитался — {}", file, trouble.toString());
        }

        return List.copyOf(own);
    }

    private static float numbers2(JsonObject ch, String key, float no) {
        return ch.has(key) ? ch.get(key).getAsFloat() : no;
    }

    private static float eyelid(JsonObject ch, String key) {
        return Math.max(-10.0F, Math.min(100.0F, numbers2(ch, key, 0.0F)));
    }

    private static float tilt(JsonObject ch, String key) {
        return Math.max(-35.0F, Math.min(35.0F, numbers2(ch, key, 0.0F)));
    }

    private static float departure(int i) {
        return i <= 17 ? DEPARTURE[i] : 0.15F;
    }

    private static float returnName(int i) {
        return i <= 17 ? RETURN[i] : 0.45F;
    }

    private static float holdShare(int i) {
        return i <= 17 ? HOLD_SHARE[i] : 1.0F;
    }

    public static float shiftNBehind(int which) {
        int i = Math.abs(which);
        if (i > 0 && i <= all2()) {
            return i == 5 ? 0.08F : Math.max(0.05F, departure(i));
        } else {
            return 0.2F;
        }
    }

    public static float frightPlays(float hold2) {
        return 0.17F + Math.max(0.0F, hold2) * HOLD_SHARE[5];
    }

    public static float lasts(int which, float hold2) {
        return lasts(which, hold2, 3.0F);
    }

    public static float lasts(int which, float hold2, float returnNameBehind) {
        int i = Math.abs(which);
        if (i <= 0 || i > all2()) {
            return 0.0F;
        } else {
            return i == 5
                ? 0.17F + Math.max(0.0F, hold2) * holdShare(i) + Math.max(0.05F, returnNameBehind)
                : departure(i) + Math.max(0.0F, hold2) * holdShare(i) + returnName(i);
        }
    }

    public static float holdTo(int which, float pastTense) {
        int i = Math.abs(which);
        if (i > 0 && i <= all2() && !(holdShare(i) <= 0.0F)) {
            float departure = i == 5 ? 0.17F : departure(i);
            return Math.max(0.0F, (pastTense - departure) / holdShare(i));
        } else {
            return 0.0F;
        }
    }

    public static float holdStill(int which, float pastTense, float more) {
        int i = Math.abs(which);
        if (i > 0 && i <= all2() && !(holdShare(i) <= 0.0F)) {
            float departure = i == 5 ? 0.17F : departure(i);
            return Math.max(0.0F, (pastTense - departure + more) / holdShare(i));
        } else {
            return 0.0F;
        }
    }

    public static boolean returnName2(int which, float pastTense, float hold2) {
        int i = Math.abs(which);
        if (i > 0 && i <= all2()) {
            float departure = i == 5 ? 0.17F : departure(i);
            return pastTense >= departure + Math.max(0.0F, hold2) * holdShare(i);
        } else {
            return false;
        }
    }

    public static float[] step2(int which, float pastTense, float hold2, float baseTop, float baseLower) {
        return step2(which, pastTense, hold2, baseTop, baseLower, 3.0F);
    }

    public static float[] step2(int which, float pastTense, float hold2, float baseTop, float baseLower, float returnNameBehind) {
        return step2(which, pastTense, hold2, new float[]{baseTop, 0.0F, baseLower, 0.0F, baseTop, 0.0F, baseLower, 0.0F}, returnNameBehind);
    }

    public static float[] step2(int which, float pastTense, float hold2, float[] eyelids, float returnNameBehind) {
        return step2(which, pastTense, hold2, eyelids, returnNameBehind, 0.0F);
    }

    public static float[] step2(int which, float pastTense, float hold2, float[] eyelids, float returnNameBehind, float dream) {
        return step2(which, pastTense, hold2, eyelids, returnNameBehind, dream, 0.0F);
    }

    public static float[] step2(int which, float pastTense, float hold2, float[] eyelids, float returnNameBehind, float dream, float STRENGTH) {
        int i = Math.abs(which);
        if (i <= 0 || i > all2() || pastTense < 0.0F || pastTense >= lasts(which, hold2, returnNameBehind)) {
            return null;
        }

        if (i >= 8) {
            return faceSkin(i, share2(which, pastTense, hold2), eyelids, dream, STRENGTH);
        }

        float baseTop = Math.max(eyelids[0], eyelids[4]);
        float baseLower = Math.max(eyelids[2], eyelids[6]);
        float[] six = i == 5 ? fright(pastTense, hold2, baseTop, baseLower, returnNameBehind) : delta(which, share2(which, pastTense, hold2), baseTop, baseLower);
        float[] from = new float[12];
        System.arraycopy(six, 0, from, 0, six.length);
        from[6] = six[2];
        from[7] = six[3];
        if (i == 5) {
            float d3 = six[4];
            from[8] = (1.2F - eyelids[1]) * d3;
            from[10] = (-1.2F - eyelids[5]) * d3;
            from[5] = -1.0628572F * d3;
            from[1] = -0.73333335F * d3;
        }

        return from;
    }

    private static float[] faceSkin(int i, float share2, float[] eyelids, float dream, float STRENGTH) {
        float[] from = new float[12];
        if (share2 <= 0.0F) {
            return from;
        }

        float[] toward = i > 17 ? Trick.OwnOnes.ALL.get(i - 18).ch() : FACE_SKIN[i - 8];
        float topPicture3L = toward[0];
        float topPicture3P = toward[4];
        if (i == 17) {
            topPicture3L = -10.0F + 30.0F * Math.max(0.0F, Math.min(1.0F, STRENGTH));
            topPicture3P = topPicture3L;
        }

        float topL = dreamTop(topPicture3L, toward[2], dream);
        float topP = dreamTop(topPicture3P, toward[6], dream);
        from[2] = (topL - eyelids[0]) * share2;
        from[8] = (toward[1] - eyelids[1]) * share2;
        from[3] = (toward[2] - eyelids[2]) * share2;
        from[9] = (toward[3] - eyelids[3]) * share2;
        from[6] = (topP - eyelids[4]) * share2;
        from[10] = (toward[5] - eyelids[5]) * share2;
        from[7] = (toward[6] - eyelids[6]) * share2;
        from[11] = (toward[7] - eyelids[7]) * share2;
        from[5] = (toward[8] - 1.0F) / 0.35F * share2;
        from[1] = toward[9] / 1.5F * share2;
        if (i == 16) {
            from[4] = 0.781F * share2;
        }

        if (i == 17) {
            from[4] = 1.025F * share2;
        }

        return from;
    }

    static float dreamTop(float top, float lower, float dream) {
        return Math.max(top, Math.min(top + dream, 100.0F - lower - 20.0F));
    }

    private static float[] fright(float pastTense, float hold2, float baseTop, float baseLower, float returnNameBehind) {
        float returnName = Math.max(0.05F, returnNameBehind);
        float[] from = new float[6];
        float tr1 = 0.05F;
        float tr2 = tr1 + 0.03F;
        float tr3 = tr2 + 0.09F;
        float tr4 = tr3 + Math.max(0.0F, hold2) * HOLD_SHARE[5];
        float closeUp = 102.0F - baseLower - baseTop;
        float flungTop = -2.0F - baseTop;
        float flungLower = -2.0F - baseLower;
        if (pastTense < tr1) {
            from[2] = smoothOut(pastTense / 0.05F) * closeUp;
        } else if (pastTense < tr2) {
            from[2] = closeUp;
        } else if (pastTense < tr3) {
            float d3 = smoothOut((pastTense - tr2) / 0.09F);
            from[2] = closeUp + (flungTop - closeUp) * d3;
            from[3] = flungLower * d3;
            from[4] = d3;
        } else if (pastTense < tr4) {
            from[2] = flungTop;
            from[3] = flungLower;
            from[4] = 1.0F;
        } else {
            float d3 = smoothOut(1.0F - (pastTense - tr4) / returnName);
            from[2] = flungTop * d3;
            from[3] = flungLower * d3;
            from[4] = d3;
        }

        return from;
    }

    public static float share2(int which, float pastTense, float hold2) {
        int i = Math.abs(which);
        if (i > 0 && i <= all2() && !(pastTense < 0.0F)) {
            float d1 = departure(i);
            float d22 = d1 + Math.max(0.0F, hold2) * holdShare(i);
            float d3 = d22 + returnName(i);
            if (pastTense >= d3) {
                return -1.0F;
            } else if (pastTense < d1) {
                return smoothOut(pastTense / d1);
            } else {
                return pastTense < d22 ? 1.0F : smoothOut(1.0F - (pastTense - d22) / returnName(i));
            }
        } else {
            return -1.0F;
        }
    }

    public static float[] delta(int which, float share2, float baseTop, float baseLower) {
        float[] from = new float[6];
        if (share2 <= 0.0F) {
            return from;
        }

        float sides = which < 0 ? -1.0F : 1.0F;
        switch (Math.abs(which)) {
            case 1:
                from[0] = share2 * 26.0F * sides;
                break;
            case 2:
                from[1] = -share2 * 38.0F;
                from[2] = share2 * 10.0F;
                break;
            case 3: {
                float byTake = Math.max(0.0F, 100.0F - baseTop - baseLower) * 0.39999998F * share2;
                from[2] = byTake * 0.6F;
                from[3] = byTake * 0.39999998F;
                break;
            }
            case 4:
                from[4] = share2;
            case 5:
            default:
                break;
            case 6:
                from[2] = (-2.0F - baseTop) * share2;
                from[3] = (-2.0F - baseLower) * share2;
                from[5] = share2;
                break;
            case 7: {
                float byTake = Math.max(0.0F, 100.0F - baseTop - baseLower) * 0.8F * share2;
                from[2] = byTake * 0.6F;
                from[3] = byTake * 0.39999998F;
            }
        }

        return from;
    }

    public static int choice(double even, float[] weight) {
        float all2 = 0.0F;

        for (int i = 0; i < 4 && i < weight.length; i++) {
            all2 += Math.max(0.0F, weight[i]);
        }

        if (all2 <= 0.0F) {
            return 0;
        }

        double toward = even * all2;

        for (int i = 0; i < 4 && i < weight.length; i++) {
            toward -= Math.max(0.0F, weight[i]);
            if (toward <= 0.0) {
                return i + 1;
            }
        }

        return 4;
    }

    private static float smoothOut(float x) {
        x = Math.max(0.0F, Math.min(1.0F, x));
        return x * x * (3.0F - 2.0F * x);
    }

    private static final class OwnOnes {
        static final List<Trick.OwnThing> ALL = Trick.readItOwn();
    }

    private record OwnThing(String name, float[] ch) {
    }
}
