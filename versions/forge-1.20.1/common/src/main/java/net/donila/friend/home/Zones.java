package net.donila.friend.home;

import it.unimi.dsi.fastutil.longs.LongArrayList;
import it.unimi.dsi.fastutil.longs.LongIterator;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import net.minecraft.core.BlockPos;

public final class Zones {
    public static final double FLOOR = 1.0;
    private static final double GAP_N = 1.0E-9;

    private Zones() {
    }

    public static List<Zones.Zone> zones2(LongOpenHashSet cell2) {
        List<Zones.Zone> all = new ArrayList<>();

        for (LongArrayList building2 : building22(cell2)) {
            all.add(zones(building2));
        }

        boolean merged = true;

        label36:
        while (merged) {
            merged = false;

            for (int i = 0; i < all.size(); i++) {
                for (int j = i + 1; j < all.size(); j++) {
                    if (intersect(all.get(i), all.get(j))) {
                        all.set(i, merge(all.get(i), all.get(j)));
                        all.remove(j);
                        merged = true;
                        continue label36;
                    }
                }
            }
        }

        return all;
    }

    private static List<LongArrayList> building22(LongOpenHashSet cell2) {
        LongOpenHashSet remained = new LongOpenHashSet(cell2);
        List<LongArrayList> all = new ArrayList<>();

        while (!remained.isEmpty()) {
            long began = remained.iterator().nextLong();
            remained.remove(began);
            LongArrayList group = new LongArrayList();
            group.add(began);

            for (int i = 0; i < group.size(); i++) {
                long toward = group.getLong(i);
                int x = BlockPos.getX(toward);
                int y = BlockPos.getY(toward);
                int z = BlockPos.getZ(toward);

                for (int dx = -1; dx <= 1; dx++) {
                    for (int dy = -1; dy <= 1; dy++) {
                        for (int dz = -1; dz <= 1; dz++) {
                            long neighbor = BlockPos.asLong(x + dx, y + dy, z + dz);
                            if (remained.remove(neighbor)) {
                                group.add(neighbor);
                            }
                        }
                    }
                }
            }

            all.add(group);
        }

        return all;
    }

    private static Zones.Zone zones(LongArrayList group) {
        int lower = Integer.MAX_VALUE;
        int top = Integer.MIN_VALUE;
        LongOpenHashSet column2 = new LongOpenHashSet();

        for (int i = 0; i < group.size(); i++) {
            long toward = group.getLong(i);
            lower = Math.min(lower, BlockPos.getY(toward));
            top = Math.max(top, BlockPos.getY(toward) + 1);
            column2.add(BlockPos.asLong(BlockPos.getX(toward), 0, BlockPos.getZ(toward)));
        }

        double[][] point2 = new double[column2.size() * 4][];
        int n = 0;
        LongIterator var6 = column2.iterator();

        while (var6.hasNext()) {
            long toward = (Long)var6.next();
            double x = BlockPos.getX(toward);
            double z = BlockPos.getZ(toward);
            point2[n++] = new double[]{x - 1.0, z - 1.0};
            point2[n++] = new double[]{x + 1.0 + 1.0, z - 1.0};
            point2[n++] = new double[]{x + 1.0 + 1.0, z + 1.0 + 1.0};
            point2[n++] = new double[]{x - 1.0, z + 1.0 + 1.0};
        }

        return fromPoint(shell(point2), lower, top, group.size());
    }

    private static Zones.Zone merge(Zones.Zone a, Zones.Zone b) {
        double[][] point2 = new double[a.x().length + b.x().length][];
        int n = 0;

        for (int i = 0; i < a.x().length; i++) {
            point2[n++] = new double[]{a.x()[i], a.z()[i]};
        }

        for (int i = 0; i < b.x().length; i++) {
            point2[n++] = new double[]{b.x()[i], b.z()[i]};
        }

        return fromPoint(shell(point2), Math.min(a.lower(), b.lower()), Math.max(a.top(), b.top()), a.cell2() + b.cell2());
    }

    private static Zones.Zone fromPoint(double[][] shell, int lower, int top, int cell2) {
        double[] xs = new double[shell.length];
        double[] zs = new double[shell.length];

        for (int i = 0; i < shell.length; i++) {
            xs[i] = shell[i][0];
            zs[i] = shell[i][1];
        }

        return new Zones.Zone(xs, zs, lower, top, cell2);
    }

    static boolean intersect(Zones.Zone a, Zones.Zone b) {
        return a.lower() <= b.top() && b.lower() <= a.top() ? !divided(a, b) && !divided(b, a) : false;
    }

    private static boolean divided(Zones.Zone a, Zones.Zone b) {
        int n = a.x().length;

        for (int i = 0; i < n; i++) {
            int j = (i + 1) % n;
            double nx = a.z()[j] - a.z()[i];
            double nz = a.x()[i] - a.x()[j];
            double aMin = Double.MAX_VALUE;
            double aMax = -Double.MAX_VALUE;
            double bMin = Double.MAX_VALUE;
            double bMax = -Double.MAX_VALUE;

            for (int k = 0; k < n; k++) {
                double p = a.x()[k] * nx + a.z()[k] * nz;
                aMin = Math.min(aMin, p);
                aMax = Math.max(aMax, p);
            }

            for (int k = 0; k < b.x().length; k++) {
                double p = b.x()[k] * nx + b.z()[k] * nz;
                bMin = Math.min(bMin, p);
                bMax = Math.max(bMax, p);
            }

            if (aMax < bMin - 1.0E-9 || bMax < aMin - 1.0E-9) {
                return true;
            }
        }

        return false;
    }

    static double[][] shell(double[][] point2) {
        double[][] p = (double[][])point2.clone();
        Arrays.sort(p, (a, b) -> a[0] != b[0] ? Double.compare(a[0], b[0]) : Double.compare(a[1], b[1]));
        double[][] out = new double[p.length * 2][];
        int k = 0;

        for (double[] q : p) {
            while (k >= 2 && turns(out[k - 2], out[k - 1], q) <= 0.0) {
                k--;
            }

            out[k++] = q;
        }

        int i = p.length - 2;
        int lower = k + 1;

        while (i >= 0) {
            double[] q = p[i];

            while (k >= lower && turns(out[k - 2], out[k - 1], q) <= 0.0) {
                k--;
            }

            out[k++] = q;
            i--;
        }

        return Arrays.copyOf(out, Math.max(0, k - 1));
    }

    private static double turns(double[] a, double[] b, double[] c) {
        return (b[0] - a[0]) * (c[1] - a[1]) - (b[1] - a[1]) * (c[0] - a[0]);
    }

    public record Zone(double[] x, double[] z, int lower, int top, int cell2) {
    }
}
