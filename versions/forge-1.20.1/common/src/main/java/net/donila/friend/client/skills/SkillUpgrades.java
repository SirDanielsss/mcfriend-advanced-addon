package net.donila.friend.client.skills;

import net.donila.friend.platform.ClientOnly;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.function.Function;
import net.donila.friend.skills.SkillSync;
import net.donila.friend.skills.SkillTiers;

@ClientOnly
final class SkillUpgrades {
    static final long WAIT_MS = 1845L;
    private final List<SkillHover> alongHourly;
    private long opens = Long.MIN_VALUE;
    private int where;

    SkillUpgrades(Collection<SkillHover> BRANCH) {
        this.alongHourly = new ArrayList<>(BRANCH);
        this.alongHourly.sort(Comparator.comparingInt(h -> Math.floorMod(h.branch.corner2(), 360)));
    }

    boolean occupied() {
        for (SkillHover h : this.alongHourly) {
            if (h.pov != null || wait2(h)) {
                return true;
            }
        }

        return false;
    }

    void counted() {
        for (SkillHover h : this.alongHourly) {
            String id = h.branch.id();
            int st = SkillTiers.tier(id);
            if (st > SkillTiers.show2(id)) {
                SkillTiers.show2(id, st);
                SkillSync.showTier(id, st);
            }
            h.tookOffPromotion();
        }
    }

    private static boolean wait2(SkillHover h) {
        return SkillTiers.tier(h.branch.id()) > SkillTiers.show2(h.branch.id());
    }

    void frame(long now, Function<SkillHover, SkillArt.Picture> oldIcon) {
        if (this.opens == Long.MIN_VALUE) {
            this.opens = now;
        }

        SkillHover go2 = null;

        for (SkillHover h : this.alongHourly) {
            if (h.pov != null) {
                String id = h.branch.id();
                if (SkillTiers.show2(id) == h.pov.old && SkillTiers.tier(id) >= h.pov.in) {
                    if (!h.pov.smashed && now - h.pov.t0 >= 690L) {
                        h.smashed(now, oldIcon.apply(h));
                    }

                    if (h.playedOut(now)) {
                        SkillTiers.show2(id, h.pov.in);
                        SkillSync.showTier(id, h.pov.in);
                        h.pov = null;
                    } else {
                        go2 = h;
                    }
                } else {
                    h.tookOffPromotion();
                }
            }
        }

        if (go2 == null && now >= this.opens + 1845L) {
            int n = this.alongHourly.size();

            for (int i = 0; i < n; i++) {
                SkillHover h = this.alongHourly.get((this.where + i) % n);
                if (wait2(h)) {
                    this.where = (this.where + i) % n;
                    h.beganPromotion(now);
                    break;
                }
            }
        }
    }
}
