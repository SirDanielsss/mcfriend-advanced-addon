package net.donila.friend.wood;

import it.unimi.dsi.fastutil.longs.LongArrayList;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.LongArrayTag;
import net.minecraft.world.phys.Vec3;

public final class Request {
    public UUID whose;
    public BlockPos fromWhere;
    public int howMany;
    public int chopped;
    public Request.Step step2 = Request.Step.AXE;
    public BlockPos tree;
    public final LongArrayList logTree = new LongArrayList();
    public boolean treeGiant;
    public boolean treeYour;
    public boolean mayYour;
    public boolean hand;
    public boolean askedAxe;
    public long waitTo = -1L;
    public boolean behindMe;
    public boolean far;
    public String throwName = "";
    public final LongOpenHashSet cannot = new LongOpenHashSet();
    public final List<BlockPos> pillar2 = new ArrayList<>();
    public final List<BlockPos> bridge = new ArrayList<>();
    public final List<BlockPos> pit = new ArrayList<>();
    public BlockPos chest;
    public int inChest;
    public boolean alreadySay;
    public int choice;
    public String question = "";
    public String answer = "";
    public boolean help;
    public boolean takeNearby;
    public boolean farWillSay;
    public boolean leave2;
    public boolean byRun;
    public boolean otherWillSay;
    public boolean sleep;
    public long waitDescentTo = -1L;
    public boolean waitDescent;
    public long notEarly = -1L;
    public boolean pillarTowardYou;
    public boolean pastYouDat;
    public boolean oneself;
    public int cube;
    public static final int ASKED = 1;
    public static final int SELF = 2;
    public boolean makesAxe;
    public int youDat = -1;
    public int oneselfMust;
    public int own;
    public int ownStick;
    public boolean shiftN;
    public int changesWas = -1;
    public Vec3 goFromWhere;
    public static final String AXE = "топор";
    public static final String YOUR = "твоё";
    public static final String CHEST = "сундук";
    public static final String HAND2 = "руками";
    public static final String MAY = "можно";
    public static final String CANNOT = "нельзя";
    public static final String GIVING = "отдай";
    public static final String LET = "пусть";

    public Request(UUID whose, BlockPos fromWhere) {
        this.whose = whose;
        this.fromWhere = fromWhere.immutable();
    }

    public boolean go2() {
        return this.step2 != Request.Step.REPORT && this.step2 != Request.Step.AT_MET && this.step2 != Request.Step.PLACE;
    }

    public CompoundTag save() {
        CompoundTag t = new CompoundTag();
        t.putUUID("who", this.whose);
        t.putLong("from", this.fromWhere.asLong());
        t.putInt("want", this.howMany);
        t.putInt("have", this.chopped);
        t.putString("step", this.step2.savedName);
        if (this.tree != null) {
            t.putLong("tree", this.tree.asLong());
        }

        t.putBoolean("yours", this.mayYour);
        t.putBoolean("hands", this.hand);
        t.putBoolean("asked", this.askedAxe);
        t.putLong("until", this.waitTo);
        t.putBoolean("follow", this.behindMe);
        t.putBoolean("far", this.far);
        t.putString("quit", this.throwName);
        t.put("no", new LongArrayTag(this.cannot.toLongArray()));
        t.put("pillar", new LongArrayTag(this.pillar2.stream().mapToLong(BlockPos::asLong).toArray()));
        t.put("bridge", new LongArrayTag(this.bridge.stream().mapToLong(BlockPos::asLong).toArray()));
        t.put("holes", new LongArrayTag(this.pit.stream().mapToLong(BlockPos::asLong).toArray()));
        if (this.chest != null) {
            t.putLong("chest", this.chest.asLong());
            t.putInt("inChest", this.inChest);
        }

        t.putBoolean("already", this.alreadySay);
        t.putInt("chosen", this.choice);
        t.putString("question", this.question);
        t.putString("answer", this.answer);
        t.putBoolean("slept", this.sleep);
        t.putBoolean("help", this.help);
        t.put("treeLogs", new LongArrayTag(this.logTree.toLongArray()));
        t.putBoolean("treeGiant", this.treeGiant);
        t.putBoolean("treeYours", this.treeYour);
        t.putBoolean("helpStarted", this.takeNearby);
        t.putBoolean("helpFarSaid", this.farWillSay);
        t.putBoolean("helpYouLeft", this.leave2);
        t.putBoolean("helpYouRan", this.byRun);
        t.putLong("waitDown", this.waitDescentTo);
        t.putBoolean("waitedDown", this.waitDescent);
        t.putLong("notBefore", this.notEarly);
        t.putBoolean("pillarToYou", this.pillarTowardYou);
        t.putBoolean("pastYou", this.pastYouDat);
        t.putBoolean("self", this.oneself);
        t.putInt("die", this.cube);
        t.putBoolean("makeAxe", this.makesAxe);
        t.putInt("yourShare", this.youDat);
        t.putInt("selfNeed", this.oneselfMust);
        t.putInt("ownLogs", this.own);
        t.putInt("ownSticks", this.ownStick);
        return t;
    }

    public static Request load(CompoundTag t) {
        Request r2 = new Request(t.getUUID("who"), BlockPos.of(t.getLong("from")));
        r2.howMany = t.getInt("want");
        r2.chopped = t.getInt("have");

        try {
            r2.step2 = Request.Step.fromSavedName(t.getString("step"));
        } catch (IllegalArgumentException trouble) {
            r2.step2 = Request.Step.SEARCH;
        }

        r2.tree = t.contains("tree", 4) ? BlockPos.of(t.getLong("tree")) : null;
        r2.mayYour = t.getBoolean("yours");
        r2.hand = t.getBoolean("hands");
        r2.askedAxe = t.getBoolean("asked");
        r2.waitTo = t.getLong("until");
        r2.behindMe = t.getBoolean("follow");
        r2.far = t.getBoolean("far");
        r2.throwName = t.getString("quit");

        for (long toward : t.getLongArray("no")) {
            r2.cannot.add(toward);
        }

        for (long toward : t.getLongArray("bridge")) {
            r2.bridge.add(BlockPos.of(toward));
        }

        for (long toward : t.getLongArray("pillar")) {
            r2.pillar2.add(BlockPos.of(toward));
        }

        for (long toward : t.getLongArray("holes")) {
            r2.pit.add(BlockPos.of(toward));
        }

        if (t.contains("chest", 4)) {
            r2.chest = BlockPos.of(t.getLong("chest"));
            r2.inChest = t.getInt("inChest");
        }

        r2.alreadySay = t.getBoolean("already");
        r2.choice = t.getInt("chosen");
        r2.question = t.getString("question");
        r2.answer = t.getString("answer");
        r2.sleep = t.getBoolean("slept");
        r2.help = t.getBoolean("help");

        for (long toward : t.getLongArray("treeLogs")) {
            r2.logTree.add(toward);
        }

        r2.treeGiant = t.getBoolean("treeGiant");
        r2.treeYour = t.getBoolean("treeYours");
        r2.takeNearby = t.getBoolean("helpStarted");
        r2.farWillSay = t.getBoolean("helpFarSaid");
        r2.leave2 = t.getBoolean("helpYouLeft");
        r2.byRun = t.getBoolean("helpYouRan");
        r2.waitDescentTo = t.contains("waitDown") ? t.getLong("waitDown") : -1L;
        r2.waitDescent = t.getBoolean("waitedDown");
        r2.notEarly = t.contains("notBefore") ? t.getLong("notBefore") : -1L;
        r2.pillarTowardYou = t.getBoolean("pillarToYou");
        r2.pastYouDat = t.getBoolean("pastYou");
        r2.oneself = t.getBoolean("self");
        r2.cube = t.getInt("die");
        r2.makesAxe = t.getBoolean("makeAxe");
        r2.youDat = t.contains("yourShare") ? t.getInt("yourShare") : -1;
        r2.oneselfMust = t.getInt("selfNeed");
        r2.own = t.getInt("ownLogs");
        r2.ownStick = t.getInt("ownSticks");
        return r2;
    }

    public enum Step {
        AXE("ТОПОР"),
        SEARCH("ИСКАТЬ"),
        ASKED_QUESTION("СПРОСИТЬ"),
        GO("ИДТИ"),
        CHOPPED_WOOD("РУБИТЬ"),
        DESCENT("СПУСК"),
        FROM_GIVE("ОТДАТЬ"),
        CHEST("СУНДУК"),
        HID("ПРЯТАТЬСЯ"),
        REPORT("ДОЛОЖИТЬ"),
        AT_MET("ПРИ_ВСТРЕЧЕ"),
        PLACE("МЕСТО"),
        WAIT("ЖДАТЬ"),
        CRAFT("КРАФТ");

        public final String savedName;

        Step(String savedName) {
            this.savedName = savedName;
        }

        public static Step fromSavedName(String name) {
            for (Step value : values()) {
                if (value.savedName.equals(name)) {
                    return value;
                }
            }
            return valueOf(name);
        }
    }
}
