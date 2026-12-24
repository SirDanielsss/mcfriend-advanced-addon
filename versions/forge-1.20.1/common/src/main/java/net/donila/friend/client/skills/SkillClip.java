package net.donila.friend.client.skills;

import net.donila.friend.platform.ClientOnly;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Optional;
import net.donila.friend.McFriend;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;

@ClientOnly
final class SkillClip {
    final int fps;
    final int frame;
    final int hit;
    final int freeze;
    final float[][] sword;
    final float ex;
    final float ey;
    final float ew;
    final float eh;
    final boolean[] effect;
    final boolean under;

    private SkillClip(JsonObject d3) {
        this.fps = d3.get("fps").getAsInt();
        this.frame = d3.get("кадров").getAsInt();
        JsonElement by = d3.get("удар");
        this.hit = by != null && !by.isJsonNull() ? by.getAsInt() : Integer.MAX_VALUE;
        JsonArray m = d3.getAsJsonArray("меч");
        this.sword = new float[this.frame][7];

        for (int i = 0; i < this.frame; i++) {
            JsonArray toward = m.get(i).getAsJsonArray();

            for (int j = 0; j < 7; j++) {
                this.sword[i][j] = toward.get(j).getAsFloat();
            }
        }

        this.effect = new boolean[this.frame];
        JsonElement eh = d3.get("эффекты");
        if (eh != null && eh.isJsonObject()) {
            JsonObject o = eh.getAsJsonObject();
            this.ex = o.get("x").getAsFloat();
            this.ey = o.get("y").getAsFloat();
            this.ew = o.get("w").getAsFloat();
            this.eh = o.get("h").getAsFloat();

            for (JsonElement k : o.getAsJsonArray("кадры")) {
                int i = k.getAsInt();
                if (i >= 0 && i < this.frame) {
                    this.effect[i] = true;
                }
            }

            this.under = o.get("под").getAsBoolean();
        } else {
            this.ex = this.ey = this.ew = this.eh = 0.0F;
            this.under = false;
        }

        int n = this.frame;
        int k = n - 1;

        while (k > 0 && one(this.sword[k - 1], this.sword[n - 1])) {
            k--;
        }

        for (int i = n - 1; i >= 0; i--) {
            if (this.effect[i]) {
                k = Math.max(k, i + 1);
                break;
            }
        }

        this.freeze = Math.min(k, n - 1);
    }

    private static boolean one(float[] a, float[] b) {
        for (int j = 0; j < 7; j++) {
            if (Math.abs(a[j] - b[j]) >= 0.001) {
                return false;
            }
        }

        return true;
    }

    static SkillClip loaded(ResourceManager resources) {
        Optional<Resource> r = resources.getResource(McFriend.id("skills/clip.json"));
        if (r.isEmpty()) {
            return null;
        }

        try (InputStream in = r.get().open()) {
            return readIt(in);
        } catch (Exception trouble) {
            McFriend.LOGGER.warn("Навыки: удар меча не прочитался — {}", trouble.toString());
            return null;
        }
    }

    static SkillClip readIt(InputStream in) {
        return new SkillClip(JsonParser.parseReader(new InputStreamReader(in, StandardCharsets.UTF_8)).getAsJsonObject());
    }

    static SkillClip.Breakdown takesApart(double[] tr) {
        double ux = tr[2] - tr[0];
        double uy = tr[3] - tr[1];
        double vx = tr[4] - tr[0];
        double vy = tr[5] - tr[1];
        double z2 = Math.signum(ux * vy - uy * vx);
        return new SkillClip.Breakdown(
            tr[0] + (ux + vx) / 2.0, tr[1] + (uy + vy) / 2.0, Math.atan2(uy, ux), Math.hypot(ux, uy), Math.hypot(vx, vy), z2 == 0.0 ? 1.0 : z2
        );
    }

    static double[] withTake(SkillClip.Breakdown r2) {
        double c = Math.cos(r2.a());
        double s = Math.sin(r2.a());
        double ux = c * r2.su();
        double uy = s * r2.su();
        double vx = -s * r2.sv() * r2.mirror();
        double vy = c * r2.sv() * r2.mirror();
        double x0 = r2.x() - (ux + vx) / 2.0;
        double y0 = r2.y() - (uy + vy) / 2.0;
        return new double[]{x0, y0, x0 + ux, y0 + uy, x0 + vx, y0 + vy};
    }

    static SkillClip.Breakdown mix(SkillClip.Breakdown a, SkillClip.Breakdown b, double e) {
        double yes = ((b.a() - a.a() + Math.PI) % (Math.PI * 2) + (Math.PI * 2)) % (Math.PI * 2) - Math.PI;
        return new SkillClip.Breakdown(
            a.x() + (b.x() - a.x()) * e,
            a.y() + (b.y() - a.y()) * e,
            a.a() + yes * e,
            a.su() + (b.su() - a.su()) * e,
            a.sv() + (b.sv() - a.sv()) * e,
            e < 0.5 ? a.mirror() : b.mirror()
        );
    }

    @ClientOnly
    record Breakdown(double x, double y, double a, double su, double sv, double mirror) {
    }
}
