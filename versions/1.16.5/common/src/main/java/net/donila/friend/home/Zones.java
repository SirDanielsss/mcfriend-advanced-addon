/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.home;

import it.unimi.dsi.fastutil.longs.LongArrayList;
import it.unimi.dsi.fastutil.longs.LongCollection;
import it.unimi.dsi.fastutil.longs.LongIterator;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import net.minecraft.util.math.BlockPos;

public final class Zones {
    public static final double FLOOR = 1.0;
    private static final double GAP_N = 1.0E-9;

    private Zones() {
    }

    public static List<Zone> zones2(LongOpenHashSet cell2) {
        ArrayList<Zone> all = new ArrayList<Zone>();
        for (LongArrayList building2 : Zones.building22(cell2)) {
            all.add(Zones.zones(building2));
        }
        boolean merged = true;
        block1: while (merged) {
            merged = false;
            for (int i = 0; i < all.size(); ++i) {
                for (int j = i + 1; j < all.size(); ++j) {
                    if (!Zones.intersect((Zone)all.get(i), (Zone)all.get(j))) continue;
                    all.set(i, Zones.merge((Zone)all.get(i), (Zone)all.get(j)));
                    all.remove(j);
                    merged = true;
                    continue block1;
                }
            }
        }
        return all;
    }

    private static List<LongArrayList> building22(LongOpenHashSet cell2) {
        LongOpenHashSet remained = new LongOpenHashSet((LongCollection)cell2);
        ArrayList<LongArrayList> all = new ArrayList<LongArrayList>();
        while (!remained.isEmpty()) {
            long began = remained.iterator().nextLong();
            remained.remove(began);
            LongArrayList group = new LongArrayList();
            group.add(began);
            for (int i = 0; i < group.size(); ++i) {
                long toward = group.getLong(i);
                int x = BlockPos.unpackLongX((long)toward);
                int y = BlockPos.unpackLongY((long)toward);
                int z = BlockPos.unpackLongZ((long)toward);
                for (int dx = -1; dx <= 1; ++dx) {
                    for (int dy = -1; dy <= 1; ++dy) {
                        for (int dz = -1; dz <= 1; ++dz) {
                            long neighbor = BlockPos.asLong((int)(x + dx), (int)(y + dy), (int)(z + dz));
                            if (!remained.remove(neighbor)) continue;
                            group.add(neighbor);
                        }
                    }
                }
            }
            all.add(group);
        }
        return all;
    }

    private static Zone zones(LongArrayList group) {
        int lower = Integer.MAX_VALUE;
        int top = Integer.MIN_VALUE;
        LongOpenHashSet column2 = new LongOpenHashSet();
        for (int i = 0; i < group.size(); ++i) {
            long toward = group.getLong(i);
            lower = Math.min(lower, BlockPos.unpackLongY((long)toward));
            top = Math.max(top, BlockPos.unpackLongY((long)toward) + 1);
            column2.add(BlockPos.asLong((int)BlockPos.unpackLongX((long)toward), (int)0, (int)BlockPos.unpackLongZ((long)toward)));
        }
        double[][] point2 = new double[column2.size() * 4][];
        int n = 0;
        LongIterator longIterator = column2.iterator();
        while (longIterator.hasNext()) {
            long toward = (Long)longIterator.next();
            double x = BlockPos.unpackLongX((long)toward);
            double z = BlockPos.unpackLongZ((long)toward);
            point2[n++] = new double[]{x - 1.0, z - 1.0};
            point2[n++] = new double[]{x + 1.0 + 1.0, z - 1.0};
            point2[n++] = new double[]{x + 1.0 + 1.0, z + 1.0 + 1.0};
            point2[n++] = new double[]{x - 1.0, z + 1.0 + 1.0};
        }
        return Zones.fromPoint(Zones.shell(point2), lower, top, group.size());
    }

    private static Zone merge(Zone a, Zone b) {
        int i;
        double[][] point2 = new double[a.x().length + b.x().length][];
        int n = 0;
        for (i = 0; i < a.x().length; ++i) {
            point2[n++] = new double[]{a.x()[i], a.z()[i]};
        }
        for (i = 0; i < b.x().length; ++i) {
            point2[n++] = new double[]{b.x()[i], b.z()[i]};
        }
        return Zones.fromPoint(Zones.shell(point2), Math.min(a.lower(), b.lower()), Math.max(a.top(), b.top()), a.cell2() + b.cell2());
    }

    private static Zone fromPoint(double[][] shell, int lower, int top, int cell2) {
        double[] xs = new double[shell.length];
        double[] zs = new double[shell.length];
        for (int i = 0; i < shell.length; ++i) {
            xs[i] = shell[i][0];
            zs[i] = shell[i][1];
        }
        return new Zone(xs, zs, lower, top, cell2);
    }

    static boolean intersect(Zone a, Zone b) {
        if (a.lower() > b.top() || b.lower() > a.top()) {
            return false;
        }
        return !Zones.divided(a, b) && !Zones.divided(b, a);
    }

    private static boolean divided(Zone a, Zone b) {
        int n = a.x().length;
        for (int i = 0; i < n; ++i) {
            double p;
            int k;
            int j = (i + 1) % n;
            double nx = a.z()[j] - a.z()[i];
            double nz = a.x()[i] - a.x()[j];
            double aMin = Double.MAX_VALUE;
            double aMax = -1.7976931348623157E308;
            double bMin = Double.MAX_VALUE;
            double bMax = -1.7976931348623157E308;
            for (k = 0; k < n; ++k) {
                p = a.x()[k] * nx + a.z()[k] * nz;
                aMin = Math.min(aMin, p);
                aMax = Math.max(aMax, p);
            }
            for (k = 0; k < b.x().length; ++k) {
                p = b.x()[k] * nx + b.z()[k] * nz;
                bMin = Math.min(bMin, p);
                bMax = Math.max(bMax, p);
            }
            if (!(aMax < bMin - 1.0E-9) && !(bMax < aMin - 1.0E-9)) continue;
            return true;
        }
        return false;
    }

    static double[][] shell(double[][] point2) {
        double[][] p = (double[][])point2.clone();
        Arrays.sort(p, (a, b) -> a[0] != b[0] ? Double.compare(a[0], b[0]) : Double.compare(a[1], b[1]));
        double[][] out = new double[p.length * 2][];
        int k = 0;
        for (double[] q : p) {
            while (k >= 2 && Zones.turns(out[k - 2], out[k - 1], q) <= 0.0) {
                --k;
            }
            out[k++] = q;
        }
        int lower = k + 1;
        for (int i = p.length - 2; i >= 0; --i) {
            double[] q = p[i];
            while (k >= lower && Zones.turns(out[k - 2], out[k - 1], q) <= 0.0) {
                --k;
            }
            out[k++] = q;
        }
        return (double[][])Arrays.copyOf(out, Math.max(0, k - 1));
    }

    private static double turns(double[] a, double[] b, double[] c) {
        return (b[0] - a[0]) * (c[1] - a[1]) - (b[1] - a[1]) * (c[0] - a[0]);
    }

    public record Zone(double[] x, double[] z, int lower, int top, int cell2) {
    }
}

