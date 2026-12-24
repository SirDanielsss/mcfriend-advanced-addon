/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.wood;

import it.unimi.dsi.fastutil.longs.LongArrayList;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtLongArray;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;

public final class Request {
    public UUID whose;
    public BlockPos fromWhere;
    public int howMany;
    public int chopped;
    public Step step2 = Step.AXE;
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
    public final List<BlockPos> pillar2 = new ArrayList<BlockPos>();
    public final List<BlockPos> bridge = new ArrayList<BlockPos>();
    public final List<BlockPos> pit = new ArrayList<BlockPos>();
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
    public Vec3d goFromWhere;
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
        this.fromWhere = fromWhere.toImmutable();
    }

    public boolean go2() {
        return this.step2 != Step.REPORT && this.step2 != Step.AT_MET && this.step2 != Step.PLACE;
    }

    public NbtCompound save() {
        NbtCompound t = new NbtCompound();
        t.putUuid("who", this.whose);
        t.putLong("from", this.fromWhere.asLong());
        t.putInt("want", this.howMany);
        t.putInt("have", this.chopped);
        t.putString("step", this.step2.name());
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
        t.put("no", (NbtElement)new NbtLongArray(this.cannot.toLongArray()));
        t.put("pillar", (NbtElement)new NbtLongArray(this.pillar2.stream().mapToLong(BlockPos::asLong).toArray()));
        t.put("bridge", (NbtElement)new NbtLongArray(this.bridge.stream().mapToLong(BlockPos::asLong).toArray()));
        t.put("holes", (NbtElement)new NbtLongArray(this.pit.stream().mapToLong(BlockPos::asLong).toArray()));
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
        t.put("treeLogs", (NbtElement)new NbtLongArray(this.logTree.toLongArray()));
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

    public static Request load(NbtCompound t) {
        Request r2 = new Request(t.getUuid("who"), BlockPos.fromLong((long)t.getLong("from")));
        r2.howMany = t.getInt("want");
        r2.chopped = t.getInt("have");
        try {
            r2.step2 = Step.valueOf(t.getString("step"));
        }
        catch (IllegalArgumentException trouble) {
            r2.step2 = Step.SEARCH;
        }
        r2.tree = t.contains("tree", 4) ? BlockPos.fromLong((long)t.getLong("tree")) : null;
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
            r2.bridge.add(BlockPos.fromLong((long)toward));
        }
        for (long toward : t.getLongArray("pillar")) {
            r2.pillar2.add(BlockPos.fromLong((long)toward));
        }
        for (long toward : t.getLongArray("holes")) {
            r2.pit.add(BlockPos.fromLong((long)toward));
        }
        if (t.contains("chest", 4)) {
            r2.chest = BlockPos.fromLong((long)t.getLong("chest"));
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

    public static enum Step {
        AXE,
        SEARCH,
        ASKED_QUESTION,
        GO,
        CHOPPED_WOOD,
        DESCENT,
        FROM_GIVE,
        CHEST,
        HID,
        REPORT,
        AT_MET,
        PLACE,
        WAIT,
        CRAFT;

    }
}

