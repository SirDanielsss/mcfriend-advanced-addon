/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.talk;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.IdentityHashMap;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import net.donila.friend.McFriend;
import net.donila.friend.debug.ActionLog;
import net.donila.friend.debug.FromWhere;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.talk.Lines;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.util.math.Vec3d;

public final class Bubble {
    private final MobEntity who;
    private final TrackedData<NbtCompound> KEY;
    private final Deque<Lines.Piece> queue = new ArrayDeque<Lines.Piece>();
    private int remained;
    private int number;
    private String mood = "спокойно";
    private int piece3 = -1;
    private Object whose;
    private boolean faceSkinLead;
    private Lines.Phrase phraseNow;
    private int faceSkinNow = 0;
    private int faceSkinWait = 0;
    private long faceSkinWaitTo;
    private final Deque<Awaits> wait = new ArrayDeque<Awaits>();
    static final int BETWEEN = 10;
    private boolean between;
    private String fromWhere;
    private String place3;
    private Awaits youDatWait;
    private long youDatWaitTo;
    static final int YOU_DAT_WAIT = 100;
    // Очередь реплик не должна жить вечно: иначе фраза из старой задачи
    // выскакивает через минуту и Боря «говорит невпопад».
    private static final long WAIT2_MAX = 200L;
    private static final int WAIT2_BOUND = 4;
    private final Map<Object, Place> place2 = new IdentityHashMap<Object, Place>();
    private boolean sleep;
    private static final long NOT_KNOW = Long.MIN_VALUE;
    private long soundedIn = Long.MIN_VALUE;
    private final ArrayDeque<Sounded> sounded2 = new ArrayDeque();
    static final int PURR = 70;
    private String text = "";
    private Map<String, String> translations = Map.of();
    private String howNow = "спокойно";
    private int numberNow;

    private static final int HISTORY_LIMIT = 32;
    private final NbtList history = new NbtList();

    private void remember(Lines.Phrase phrase) {
        NbtCompound entry = new NbtCompound();
        entry.putString("text", phrase.text());
        entry.putLong("tick", this.who.getEntityWorld().getTime());
        entry.putBoolean("addressed", phrase.youDat());
        NbtCompound translations = new NbtCompound();
        for (String language : Language.LANGUAGES) {
            StringBuilder line = new StringBuilder();
            for (Lines.Piece piece : phrase.piece2()) {
                String part = piece.translations().get(language);
                if (part != null && !part.trim().isEmpty()) {
                    if (line.length() > 0) line.append(' ');
                    line.append(part);
                }
            }
            if (line.length() > 0) translations.putString(language, line.toString());
        }
        entry.put("tr", translations);
        this.history.add(0, entry);
        if (this.history.size() > HISTORY_LIMIT) this.history.remove(HISTORY_LIMIT);
    }

    public NbtList historySnapshot() {
        return this.history.copy();
    }

    public void readHistory(NbtCompound nbt) {
        this.history.clear();
        NbtList entries = nbt.getList("SpeechHistory", 10);
        for (int i = 0; i < Math.min(entries.size(), HISTORY_LIMIT); i++) {
            this.history.add(entries.getCompound(i).copy());
        }
    }

    public Bubble(MobEntity who, TrackedData<NbtCompound> key) {
        this.who = who;
        this.KEY = key;
    }

    public static NbtCompound began() {
        return Bubble.stackUp("", Map.of(), "спокойно", 0);
    }

    public void sayStareQuestion(Lines.Phrase phrase, Object owner) {
        this.say2(phrase, owner, false, "stare");
    }

    public void say2(Lines.Phrase phrase, Object whose) {
        this.say2(phrase, whose, false);
    }

    public void sayWithFaceSkin(Lines.Phrase phrase, Object whose) {
        this.say2(phrase, whose, true, null);
    }

    public void sayWithFaceSkin(Lines.Phrase phrase, Object whose, String place3) {
        this.say2(phrase, whose, true, place3);
    }

    public String fromWhere() {
        return this.fromWhere;
    }

    private boolean placesFaceSkin(BoryaEntity borya, float seconds) {
        if (!borya.eyes().hunt()) {
            return true;
        }
        if (!Lines.FIGHT_BEHIND_US.getPath().equals(this.place3)) {
            return false;
        }
        borya.eyes().required(seconds);
        return true;
    }

    private void say2(Lines.Phrase phrase, Object whose, boolean faceSkin) {
        this.say2(phrase, whose, faceSkin, null);
    }

    private void say2(Lines.Phrase phrase, Object whose, boolean faceSkin, String place3) {
        BoryaEntity quiet;
        BoryaEntity borya;
        MobEntity mobEntity;
        if (this.sleep || phrase.piece2().isEmpty()) {
            return;
        }
        String fromWhere = null;
        if (ActionLog.writer3()) {
            String where = FromWhere.where();
            String string = place3 == null ? where : (fromWhere = where == null || where.isEmpty() ? place3 : where + " · " + place3);
        }
        if ((mobEntity = this.who) instanceof BoryaEntity && (borya = (BoryaEntity)mobEntity).angrySilent(whose)) {
            return;
        }
        mobEntity = this.who;
        if (mobEntity instanceof BoryaEntity && (quiet = (BoryaEntity)mobEntity).silentWithoutYouDat()) {
            this.inLogBook("не сказана: дома, тебя рядом нет", phrase, whose, place3);
            return;
        }
        if (this.say()) {
            this.wait.add(new Awaits(phrase, whose, faceSkin, fromWhere, place3, this.who.getEntityWorld().getTime()));
            this.inLogBook("ждёт очереди", phrase, whose, place3);
            return;
        }
        this.began2(phrase, whose, faceSkin, fromWhere, place3);
    }

    private void inLogBook(String what, Lines.Phrase phrase, Object whose, String place3) {
        if (!(this.who instanceof BoryaEntity) || phrase == null) {
            return;
        }
        McFriend.LOGGER.info("Боря: фраза {} — «{}» ({}{}, {})", new Object[]{what, phrase.text(), place3 == null ? "" : place3 + ", ", phrase.youDat() ? "тебе" : "в пространство", whose == null ? "ничья" : whose.getClass().getSimpleName()});
    }

    public void notFar(Object whose, Vec3d point, double block) {
        if (whose != null) {
            this.place2.put(whose, new Place(point, block));
        }
    }

    public void withoutPlace(Object whose) {
        this.place2.remove(whose);
    }

    private void began2(Lines.Phrase phrase, Object whose, boolean faceSkin, String fromWhere, String place3) {
        BoryaEntity inDarkness;
        Place place30;
        BoryaEntity borya;
        BoryaEntity quiet;
        MobEntity mobEntity = this.who;
        if (mobEntity instanceof BoryaEntity && (quiet = (BoryaEntity)mobEntity).silentWithoutYouDat()) {
            this.inLogBook("не сказана: дома, тебя рядом нет", phrase, whose, place3);
            this.youDatWait = null;
            if (whose != null) {
                this.place2.remove(whose);
            }
            this.pauseBeforeNext();
            return;
        }
        if (phrase.youDat() && (mobEntity = this.who) instanceof BoryaEntity && (borya = (BoryaEntity)mobEntity).youDatNotSaw(whose)) {
            if (this.youDatWait == null || this.youDatWait.phrase() != phrase) {
                this.youDatWait = new Awaits(phrase, whose, faceSkin, fromWhere, place3, this.who.getEntityWorld().getTime());
                this.youDatWaitTo = this.who.getEntityWorld().getTime() + 100L;
                this.inLogBook("ждёт, пока увидит тебя", phrase, whose, place3);
            }
            return;
        }
        Place place32 = place30 = whose == null ? null : this.place2.remove(whose);
        if (place30 != null && this.who.getPos().distanceTo(place30.point()) > place30.block()) {
            McFriend.LOGGER.info("Боря: фраза не сказана — отошёл от места на {} бл, а говорить её не дальше {}", String.format(Locale.ROOT, "%.1f", this.who.getPos().distanceTo(place30.point())), place30.block());
            this.youDatWait = null;
            this.pauseBeforeNext();
            return;
        }
        this.youDatWait = null;
        MobEntity mobEntity2 = this.who;
        if (mobEntity2 instanceof BoryaEntity && (inDarkness = (BoryaEntity)mobEntity2).building22().darkness()) {
            phrase = phrase.tone("страх", null);
        }
        this.fromWhere = fromWhere;
        this.place3 = place3;
        this.queue.clear();
        this.whose = whose;
        this.piece3 = -1;
        this.between = false;
        this.faceSkinLead = faceSkin;
        this.phraseNow = phrase;
        this.faceSkinNow = 0;
        this.inLogBook("говорит", phrase, whose, place3);
        this.remember(phrase);
        if ("stare".equals(place3) && this.who instanceof BoryaEntity) {
            ((BoryaEntity) this.who).watched().awaitAnswer(phrase.text());
        }
        this.sounded2.addFirst(new Sounded(phrase.text(), this.who.getEntityWorld().getTime(), place3));
        while (this.sounded2.size() > 3) {
            this.sounded2.removeLast();
        }
        if (phrase.vein() && (mobEntity2 = this.who) instanceof BoryaEntity) {
            BoryaEntity angry = (BoryaEntity)mobEntity2;
            angry.vein(phrase.lasts());
        }
        if (faceSkin && phrase.notBlink() && (mobEntity2 = this.who) instanceof BoryaEntity) {
            BoryaEntity borya2 = (BoryaEntity)mobEntity2;
            borya2.eyes().notBlink(Math.round(phrase.lasts() * 20.0f) + 10);
        }
        this.queue.addAll(phrase.piece2());
        if (phrase.youDat() && (mobEntity2 = this.who) instanceof BoryaEntity) {
            BoryaEntity youDatBorya = (BoryaEntity)mobEntity2;
            youDatBorya.youDatSounded(phrase, whose);
        }
        this.remained = 0;
        this.far2();
    }

    public void say2(String phrase, String mood, Object whose) {
        String how = mood == null || mood.isBlank() ? "спокойно" : mood;
        ArrayList<Lines.Piece> piece2 = new ArrayList<Lines.Piece>();
        List<String> russian = Bubble.slice(phrase);
        // Перевод берём только если в нём столько же предложений, сколько в русском: куски показываются по очереди.
        Map<String, List<String>> translated = new LinkedHashMap<>();
        for (String lang : Language.LANGUAGES) {
            String found = Language.lookup(lang, phrase);
            List<String> sentences = found == null || found.equals(phrase) ? List.of() : Bubble.slice(found);
            if (!sentences.isEmpty() && sentences.size() == russian.size()) {
                translated.put(lang, sentences);
            }
        }
        for (int i = 0; i < russian.size(); i++) {
            Map<String, String> chunk = new LinkedHashMap<>();
            for (Map.Entry<String, List<String>> translation : translated.entrySet()) {
                chunk.put(translation.getKey(), translation.getValue().get(i));
            }
            piece2.add(new Lines.Piece(russian.get(i), 0, how, 0, false, chunk));
        }
        this.say2(new Lines.Phrase(piece2, 0, how), whose);
    }

    public void say2(String phrase, String mood) {
        this.say2(phrase, mood, null);
    }

    public void say2(String phrase) {
        this.say2(phrase, "спокойно", null);
    }

    public static float seconds(String phrase) {
        int tick2 = 0;
        for (String piece3 : Bubble.slice(phrase)) {
            tick2 += Bubble.hang(piece3);
        }
        return (float)tick2 / 20.0f;
    }

    public Lines.Phrase phraseNow() {
        return this.phraseNow;
    }

    public boolean say() {
        return this.remained > 0 || !this.queue.isEmpty() || !this.wait.isEmpty() || this.youDatWait != null;
    }

    private boolean sounded() {
        return !this.between && (this.remained > 0 || !this.queue.isEmpty());
    }

    public Object whose() {
        return this.sounded() ? this.whose : null;
    }

    public boolean my(Object whose) {
        if (whose == null) {
            return false;
        }
        if (this.sounded() && this.whose == whose || this.youDatWait != null && this.youDatWait.whose() == whose) {
            return true;
        }
        for (Awaits emph : this.wait) {
            if (emph.whose() != whose) continue;
            return true;
        }
        return false;
    }

    public int piece3() {
        return this.sounded() ? this.piece3 : -1;
    }

    public void sleep(boolean sleep) {
        this.sleep(sleep, false);
    }

    public void sleep(boolean sleep, boolean finishedSaying) {
        this.sleep = sleep;
        if (sleep) {
            if (finishedSaying) {
                this.wait.clear();
            } else {
                this.fallSilent();
            }
        }
    }

    public void fallSilent() {
        if (this.phraseNow != null) {
            this.inLogBook("оборвана (замолчал)", this.phraseNow, this.whose, this.place3);
        }
        for (Awaits emph : this.wait) {
            this.inLogBook("выброшена из очереди (замолчал)", emph.phrase(), emph.whose(), emph.place3());
        }
        if (this.youDatWait != null) {
            this.inLogBook("выброшена, ждала тебя (замолчал)", this.youDatWait.phrase(), this.youDatWait.whose(), this.youDatWait.place3());
        }
        this.wait.clear();
        this.youDatWait = null;
        this.quietDown();
    }

    private void quietDown() {
        MobEntity mobEntity;
        if (this.faceSkinLead && this.faceSkinNow != 0 && (mobEntity = this.who) instanceof BoryaEntity) {
            BoryaEntity borya = (BoryaEntity)mobEntity;
            borya.eyes().extinguish(this.faceSkinNow);
        }
        this.faceSkinLead = false;
        this.phraseNow = null;
        this.faceSkinNow = 0;
        this.faceSkinWait = 0;
        this.queue.clear();
        this.remained = 0;
        this.whose = null;
        this.piece3 = -1;
        this.between = false;
        this.placed2("");
    }

    public void breakOff(Object whose) {
        if (whose == null) {
            return;
        }
        for (Awaits emph2 : this.wait) {
            if (emph2.whose() != whose) continue;
            this.inLogBook("выброшена из очереди (дело кончилось)", emph2.phrase(), emph2.whose(), emph2.place3());
        }
        this.wait.removeIf(emph -> emph.whose() == whose);
        this.place2.remove(whose);
        if (this.youDatWait != null && this.youDatWait.whose() == whose) {
            this.inLogBook("выброшена, ждала тебя (дело кончилось)", this.youDatWait.phrase(), whose, this.youDatWait.place3());
            this.youDatWait = null;
            this.pauseBeforeNext();
        }
        if (this.sounded() && this.whose == whose) {
            this.inLogBook("оборвана (дело кончилось)", this.phraseNow, whose, this.place3);
            this.quietDown();
            this.pauseBeforeNext();
        }
    }

    public long silent() {
        long now2 = this.who.getEntityWorld().getTime();
        if (this.soundedIn == Long.MIN_VALUE || this.soundedIn > now2) {
            this.soundedIn = now2;
        }
        return this.sounded() ? 0L : now2 - this.soundedIn;
    }

    public void silentForCheck(long tick2) {
        this.soundedIn = this.who.getEntityWorld().getTime() - tick2;
    }

    public List<Sounded> sounded2() {
        return List.copyOf(this.sounded2);
    }

    public void tick() {
        BoryaEntity borya;
        MobEntity mobEntity;
        if (this.who.getEntityWorld().isClient) {
            return;
        }
        long now2 = this.who.getEntityWorld().getTime();
        this.wait.removeIf(emph -> now2 - emph.whenName() > Bubble.WAIT2_MAX);
        while (this.wait.size() > Bubble.WAIT2_BOUND) {
            Awaits excess = this.wait.pollFirst();
            this.inLogBook("выброшена из очереди (слишком много)", excess.phrase(), excess.whose(), excess.place3());
        }
        if (this.sounded() || this.soundedIn == Long.MIN_VALUE) {
            this.soundedIn = this.who.getEntityWorld().getTime();
        }
        if (this.faceSkinWait != 0 && (mobEntity = this.who) instanceof BoryaEntity && !(borya = (BoryaEntity)mobEntity).eyes().frightPlays()) {
            long remainedTick2 = this.faceSkinWaitTo - this.who.getEntityWorld().getTime();
            if (remainedTick2 > 10L && this.placesFaceSkin(borya, (float)remainedTick2 / 20.0f)) {
                borya.eyes().fromWhereFaceSkin(this.fromWhere == null ? null : "фраза: " + this.fromWhere);
                borya.eyes().faceSkinLineSpoken(this.faceSkinWait, (float)remainedTick2 / 20.0f);
            }
            this.faceSkinWait = 0;
        }
        if (this.youDatWait != null) {
            BoryaEntity borya2;
            Awaits emph = this.youDatWait;
            MobEntity mobEntity2 = this.who;
            if (!(mobEntity2 instanceof BoryaEntity) || !(borya2 = (BoryaEntity)mobEntity2).youDatNotSaw(emph.whose())) {
                this.youDatWait = null;
                this.began2(emph.phrase(), emph.whose(), emph.faceSkin(), emph.fromWhere(), emph.place3());
            } else if (this.who.getEntityWorld().getTime() >= this.youDatWaitTo) {
                this.youDatWait = null;
                this.place2.remove(emph.whose());
                McFriend.LOGGER.info("Боря: фраза тебе не сказана — 5 с не видел тебя");
                this.pauseBeforeNext();
            }
            return;
        }
        if (this.remained <= 0) {
            return;
        }
        if (--this.remained <= 0) {
            this.far2();
        }
    }

    private void pauseBeforeNext() {
        if (!this.wait.isEmpty()) {
            this.between = true;
            this.remained = 10;
        }
    }

    private void far2() {
        if (this.between) {
            this.between = false;
            Awaits next = this.wait.poll();
            if (next != null) {
                this.began2(next.phrase(), next.whose(), next.faceSkin(), next.fromWhere(), next.place3());
            }
            return;
        }
        Lines.Piece parts2 = this.queue.poll();
        if (parts2 != null && parts2.pause() > 0) {
            this.queue.addFirst(new Lines.Piece(parts2.text(), parts2.gaze(), parts2.voice(), 0, parts2.blink2(), parts2.translations()));
            this.remained = parts2.pause();
            return;
        }
        if (parts2 == null) {
            this.whose = null;
            this.piece3 = -1;
            this.faceSkinLead = false;
            this.phraseNow = null;
            this.faceSkinNow = 0;
            this.faceSkinWait = 0;
            this.placed2("");
            this.pauseBeforeNext();
            return;
        }
        String piece3 = parts2.text();
        this.mood = parts2.voice() == null || parts2.voice().isBlank() ? "спокойно" : parts2.voice();
        this.remained = Bubble.hang(parts2);
        ++this.number;
        ++this.piece3;
        this.placed2(piece3, parts2.translations());
        if (this.faceSkinLead) {
            this.faceSkinPiece(parts2);
        }
    }

    private void faceSkinPiece(Lines.Piece parts2) {
        int faceSkin;
        BoryaEntity borya;
        block13: {
            block12: {
                MobEntity mobEntity = this.who;
                if (!(mobEntity instanceof BoryaEntity)) break block12;
                borya = (BoryaEntity)mobEntity;
                if (this.phraseNow != null) break block13;
            }
            return;
        }
        if (parts2.blink2()) {
            borya.eyes().blinkNow();
        }
        if ((faceSkin = parts2.gaze()) == this.faceSkinNow && (faceSkin == 0 || this.faceSkinWait != 0 || borya.eyes().anticNow() == faceSkin)) {
            return;
        }
        this.faceSkinWait = 0;
        if (faceSkin != 0 && faceSkin != 5 && borya.eyes().frightPlays()) {
            this.faceSkinWait = faceSkin;
            this.faceSkinWaitTo = this.who.getEntityWorld().getTime() + (long)Math.round(this.phraseNow.hold(this.piece3) * 20.0f);
            this.faceSkinNow = faceSkin;
            return;
        }
        if (faceSkin != 0) {
            float seconds = this.phraseNow.hold(this.piece3);
            if (!this.placesFaceSkin(borya, seconds)) {
                this.faceSkinNow = 0;
                return;
            }
            borya.eyes().fromWhereFaceSkin(this.fromWhere == null ? null : "фраза: " + this.fromWhere);
            if (borya.eyes().anticNow() == faceSkin) {
                borya.eyes().extendLineSpoken(faceSkin, seconds);
            } else {
                borya.eyes().faceSkinLineSpoken(faceSkin, seconds);
            }
        } else if (this.faceSkinNow != 0) {
            borya.eyes().extinguish(this.faceSkinNow);
        }
        this.faceSkinNow = faceSkin;
    }

    public int faceSkinLineSpoken() {
        return this.faceSkinLead && this.sounded() ? this.faceSkinNow : 0;
    }

    private void placed2(String text) {
        this.placed2(text, Map.of());
    }

    private void placed2(String text, Map<String, String> textTranslations) {
        this.who.getDataTracker().set(this.KEY, Bubble.stackUp(text, textTranslations, this.mood, this.number));
    }

    static int hang(String piece3) {
        int tick2 = 10 + Math.round((float)piece3.length() * 3.2f);
        return Math.max(24, Math.min(240, tick2));
    }

    static int hang(Lines.Piece piece3) {
        return piece3.purr() ? 70 : Bubble.hang(piece3.text());
    }

    /** Концы предложений: русские и европейские знаки, многоточие и полноширинные «。！？» китайского и японского. */
    private static final String SENTENCE_ENDS = ".!?…。！？";

    static List<String> slice(String phrase) {
        ArrayList<String> piece2 = new ArrayList<String>();
        if (phrase == null) {
            return piece2;
        }
        StringBuilder piece3 = new StringBuilder();
        for (int i = 0; i < phrase.length(); ++i) {
            char z2 = phrase.charAt(i);
            piece3.append(z2);
            if (SENTENCE_ENDS.indexOf(z2) < 0) continue;
            while (i + 1 < phrase.length() && SENTENCE_ENDS.indexOf(phrase.charAt(i + 1)) >= 0) {
                piece3.append(phrase.charAt(++i));
            }
            Bubble.add(piece2, piece3);
        }
        Bubble.add(piece2, piece3);
        return piece2;
    }

    private static void add(List<String> piece2, StringBuilder piece3) {
        String ready = piece3.toString().trim();
        if (!ready.isEmpty() && ready.chars().anyMatch(Character::isLetterOrDigit)) {
            piece2.add(ready);
        }
        piece3.setLength(0);
    }

    /**
     * Данные облачка для клиентов: «т» — русский текст, «те» — английский (как и раньше), «tr» — остальные
     * переводы (код языка → текст). Клиент без поддержки других языков просто не читает «tr».
     */
    private static NbtCompound stackUp(String text, Map<String, String> textTranslations, String mood, int number) {
        NbtCompound bundle = new NbtCompound();
        bundle.putString("т", text);
        NbtCompound other = new NbtCompound();
        for (Map.Entry<String, String> translation : textTranslations.entrySet()) {
            if (Language.FALLBACK.equals(translation.getKey())) {
                bundle.putString("те", translation.getValue());
            } else {
                other.putString(translation.getKey(), translation.getValue());
            }
        }
        if (!other.isEmpty()) {
            bundle.put("tr", other);
        }
        bundle.putString("как", mood);
        bundle.putInt("н", number);
        return bundle;
    }

    public void numbers2(TrackedData<?> key) {
        if (this.KEY.equals(key)) {
            this.takesApart();
        }
    }

    private void takesApart() {
        NbtCompound bundle = (NbtCompound)this.who.getDataTracker().get(this.KEY);
        this.text = bundle.getString("т");
        Map<String, String> read = new HashMap<>();
        if (bundle.contains("те")) {
            read.put(Language.FALLBACK, bundle.getString("те"));
        }
        NbtCompound other = bundle.getCompound("tr");
        for (String lang : other.getKeys()) {
            read.put(lang, other.getString(lang));
        }
        this.translations = read;
        this.howNow = bundle.getString("как");
        this.numberNow = bundle.getInt("н");
    }

    /** Русский текст сейчас: по нему решает игровая логика на сервере, язык игрока тут не причём. */
    public String text() {
        return this.text;
    }

    /**
     * Текст для показа на этом клиенте: на языке клиента, если перевод есть, иначе английский,
     * иначе русский. Вызывается только клиентским кодом.
     */
    public String textForClient() {
        return Bubble.pick(this.text, this.translations, Language.code());
    }

    /** Текст для локали {@code locale} по цепочке: свой перевод → английский → русский. */
    public static String pick(String russian, Map<String, String> translations, String locale) {
        String lang = Language.lang(locale);
        if (Language.SOURCE.equals(lang) || translations == null) {
            return russian;
        }
        String found = translations.get(lang);
        if (found == null) {
            found = translations.get(Language.FALLBACK);
        }
        return found == null ? russian : found;
    }

    public String mood() {
        return this.howNow;
    }

    public int number() {
        return this.numberNow;
    }

    private record Awaits(Lines.Phrase phrase, Object whose, boolean faceSkin, String fromWhere, String place3, long whenName) {
    }

    private record Place(Vec3d point, double block) {
    }

    public record Sounded(String text, long whenName, String place3) {
    }
}

