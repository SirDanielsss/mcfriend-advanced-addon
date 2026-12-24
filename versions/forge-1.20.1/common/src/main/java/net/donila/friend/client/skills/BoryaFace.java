package net.donila.friend.client.skills;

import net.donila.friend.platform.ClientOnly;


@ClientOnly
final class BoryaFace {
    static final int W = 64;
    private static final int K = 5;
    private static final int OX = 12;
    private static final int OY = 9;
    private static final int[][] COLLAR = new int[][]{{-2075574, -5231066, -8774633}, {-2419, -668633, -4954838}};
    private static final String[] BELL = new String[]{"..jfj..", ".fhkhf.", "fhkkihf", "fhkiihf", "fhiiihf", "jfhhhfj", "..jjj.."};
    private static final String[] TAG = new String[]{".hhh.", "hgigh", "hi.ih", "hiiih", "higih", "hiiih", ".hhh."};

    private BoryaFace() {
    }

    private static int colorBell(char c) {
        return switch (c) {
            case 'f' -> -2910670;
            default -> -6533354;
            case 'h' -> -76231;
            case 'i' -> -5041;
            case 'k' -> -2419;
        };
    }

    private static int colorTag(char c) {
        return switch (c) {
            case 'h' -> -10730473;
            case 'i' -> -1652852;
            default -> -3232659;
        };
    }

    private static int aroundShort(double v) {
        return (int)Math.floor(v + 0.5);
    }

    private static void straight(int[] p, double x0, double y0, double x1, double y1, int color2) {
        int a = aroundShort(x0);
        int b = aroundShort(y0);
        int c = aroundShort(x1);
        int d = aroundShort(y1);

        for (int y = Math.max(0, b); y < Math.min(64, d); y++) {
            for (int x = Math.max(0, a); x < Math.min(64, c); x++) {
                p[y * 64 + x] = color2;
            }
        }
    }

    private static void pattern(int[] p, String[] pattern, boolean BELL, double x0, double y0, double s) {
        for (int j = 0; j < pattern.length; j++) {
            for (int i = 0; i < pattern[j].length(); i++) {
                char c = pattern[j].charAt(i);
                if (c != '.') {
                    straight(p, x0 + i * s, y0 + j * s, x0 + (i + 1) * s, y0 + (j + 1) * s, BELL ? colorBell(c) : colorTag(c));
                }
            }
        }
    }

    private static double between(double v, double a, double b) {
        return Math.max(a, Math.min(b, v));
    }

    static int[] sketch(int[] hide, int hideW, int tier, double[][] zr, double eyelid, boolean onlyCollar) {
        int[] p = new int[4096];
        if (!onlyCollar) {
            layer2(p, hide, hideW, 8);

            for (int e = 0; e < 2; e++) {
                boolean left = e == 0;
                double ex0 = left ? -0.05 : 5.2;
                double ex1 = left ? 2.8 : 8.05;
                double wx0 = left ? -0.69 : 8.05;
                double wx1 = left ? -0.05 : 8.69;
                double px0 = left ? 0.35 : 5.6;
                straight(p, X(ex0), Y(2.98), X(ex1), Y(7.01), -2714);
                straight(p, X(wx0), Y(3.72), X(wx1), Y(6.18), -2714);
                straight(p, X(ex0), Y(6.2), X(ex1), Y(7.01), -71401);
                double zX = left ? between(zr[e][0], -1.04, 0.4) : between(zr[e][0], -0.4, 1.04);
                double zY = between(zr[e][1], -0.85, 0.75);
                straight(p, X(px0 + zX), Y(3.85 + zY), X(px0 + zX + 2.05), Y(6.05 + zY), -15790321);
                if (eyelid > 0.0) {
                    double nv = 2.98 + eyelid * 4.029999999999999;
                    straight(p, X(ex0), Y(2.98), X(ex1), Y(nv), -16119286);
                    straight(p, X(wx0), Y(3.72), X(wx1), Y(Math.min(6.18, nv)), -16119286);
                }
            }

            layer2(p, hide, hideW, 40);
        }

        if (tier < 2) {
            return p;
        }

        int[] kr = COLLAR[tier == 5 ? 1 : 0];
        double x0 = 17.0;
        double x1 = 47.0;
        double y0 = 49.0;
        double h = 5.0;
        int tr = Math.max(1, aroundShort(1.25));
        straight(p, x0, y0, x1, y0 + h, kr[1]);
        straight(p, x0, y0, x1, y0 + tr, kr[0]);
        straight(p, x0, y0 + h - tr, x1, y0 + h, kr[2]);
        if (tier == 5) {
            for (double xi : new double[]{x0 + 6.0, x0 + 23.0}) {
                straight(p, xi, y0 + tr, xi + 2.5, y0 + h - tr, -544);
            }
        }

        double s = 1.4285714285714286;
        if (tier >= 3) {
            pattern(p, BELL, true, 32.0 - 3.5 * s, y0 + h - s, s);
        }

        if (tier == 4) {
            pattern(p, TAG, false, 32.0 - 3.5 * s - 8.928571428571429 - 1.0, y0 + h - s, 1.7857142857142858);
        }

        return p;
    }

    static String key(int tier, double[][] zr, double eyelid) {
        StringBuilder toward = new StringBuilder().append(tier);

        for (int e = 0; e < 2; e++) {
            boolean left = e == 0;
            double px0 = left ? 0.35 : 5.6;
            double zX = left ? between(zr[e][0], -1.04, 0.4) : between(zr[e][0], -0.4, 1.04);
            double zY = between(zr[e][1], -0.85, 0.75);
            toward.append('|')
                .append(aroundShort(X(px0 + zX)))
                .append(',')
                .append(aroundShort(X(px0 + zX + 2.05)))
                .append(',')
                .append(aroundShort(Y(3.85 + zY)))
                .append(',')
                .append(aroundShort(Y(6.05 + zY)));
        }

        if (eyelid > 0.0) {
            double nv = 2.98 + eyelid * 4.029999999999999;
            toward.append("|в").append(aroundShort(Y(nv))).append(',').append(aroundShort(Y(Math.min(6.18, nv))));
        }

        return toward.toString();
    }

    private static double X(double v) {
        return 12.0 + v * 5.0;
    }

    private static double Y(double v) {
        return 9.0 + v * 5.0;
    }

    private static void layer2(int[] p, int[] hide, int hideW, int du) {
        for (int v = 0; v < 8; v++) {
            for (int u = 0; u < 8; u++) {
                int c = hide[(8 + v) * hideW + du + u];
                if (c >>> 24 > 0) {
                    straight(p, 12 + u * 5, 9 + v * 5, 12 + (u + 1) * 5, 9 + (v + 1) * 5, 0xFF000000 | c & 16777215);
                }
            }
        }
    }
}
