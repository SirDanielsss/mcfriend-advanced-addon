/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.nodes.built;

public final class Belts {
    private Belts() {
    }

    public static double[] of(String meter) {
        double[] dArray;
        switch (meter) {
            case "сытость": {
                double[] dArray2 = new double[3];
                dArray2[0] = 3.0;
                dArray2[1] = 5.0;
                dArray = dArray2;
                dArray2[2] = 7.0;
                break;
            }
            case "отношения": {
                double[] dArray3 = new double[4];
                dArray3[0] = 1.0;
                dArray3[1] = 4.0;
                dArray3[2] = 6.0;
                dArray = dArray3;
                dArray3[3] = 8.0;
                break;
            }
            case "желание внимания": {
                dArray = new double[]{};
                break;
            }
            default: {
                throw new IllegalArgumentException("показателя «" + meter + "» словарь нод не знает — правь пояса в ноды.html");
            }
        }
        return dArray;
    }
}

