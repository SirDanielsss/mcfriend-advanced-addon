package net.donila.friend.wheel;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.donila.friend.McFriend;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public record WheelShow(String question, List<WheelShow.Answer> answer, long bed) implements CustomPacketPayload {
    public static final String FOLDER = "папка:";
    public static final Type<WheelShow> TYPE = new Type(McFriend.id("wheel_show"));
    public static final StreamCodec<FriendlyByteBuf, WheelShow> CODEC = CustomPacketPayload.codec(WheelShow::write, WheelShow::read);

    public static List<WheelShow.Answer> inFolder(List<WheelShow.Answer> all, String folder) {
        List<WheelShow.Answer> circle = new ArrayList<>();
        Set<String> already = new HashSet<>();
        String began = folder.isEmpty() ? "" : folder + "/";

        for (WheelShow.Answer o : all) {
            if (o.folder().equals(folder)) {
                circle.add(o);
            } else if (o.folder().startsWith(began) && o.folder().length() > began.length()) {
                int end = o.folder().indexOf(47, began.length());
                String path = end < 0 ? o.folder() : o.folder().substring(0, end);
                if (already.add(path)) {
                    circle.add(new WheelShow.Answer("папка:" + path, path.substring(began.length()), true, "", folder));
                }
            }
        }

        return circle;
    }

    public static String nameFolder(String folder) {
        return folder.substring(folder.lastIndexOf(47) + 1);
    }

    public static String higher(String folder) {
        int i = folder.lastIndexOf(47);
        return i < 0 ? "" : folder.substring(0, i);
    }

    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    private void write(FriendlyByteBuf buf) {
        buf.writeUtf(this.question);
        buf.writeVarInt(this.answer.size());

        for (WheelShow.Answer o : this.answer) {
            buf.writeUtf(o.id());
            buf.writeUtf(o.text());
            buf.writeBoolean(o.may());
            buf.writeUtf(o.whySo());
            buf.writeUtf(o.folder());
        }

        buf.writeLong(this.bed);
    }

    private static WheelShow read(FriendlyByteBuf buf) {
        String question = buf.readUtf();
        int n = buf.readVarInt();
        List<WheelShow.Answer> answer = new ArrayList<>(n);

        for (int i = 0; i < n; i++) {
            answer.add(new WheelShow.Answer(buf.readUtf(), buf.readUtf(), buf.readBoolean(), buf.readUtf(), buf.readUtf()));
        }

        return new WheelShow(question, answer, buf.readLong());
    }

    public record Answer(String id, String text, boolean may, String whySo, String folder) {
        public Answer(String id, String text, boolean may, String whySo) {
            this(id, text, may, whySo, "");
        }

        public boolean folderWhether() {
            return this.id.startsWith("папка:");
        }

        public String opens() {
            return this.id.substring("папка:".length());
        }
    }
}
