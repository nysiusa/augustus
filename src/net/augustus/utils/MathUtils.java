package net.augustus.utils;


import net.minecraft.entity.player.EntityPlayer;
import org.apache.commons.lang3.RandomUtils;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.security.SecureRandom;
import java.util.List;
import java.util.Random;

public class MathUtils {
    public static final MathUtils INSTANCE = new MathUtils();
    public static final double DEGREES_TO_RADIANS = Math.PI / 180;
    public static final double RADIANS_TO_DEGREES = 57.29577951308232;
    private static final Integer[] cpsGroup;
    private static final Integer[] cpsGroup2;

    private MathUtils() {
    }




    public double radians(double degrees) {
        return degrees * Math.PI / 180;
    }

    public double toDegrees(double radians) {
        return radians * 57.295779513;
    }

    public static float toDegreesF(double radians) {
        return (float)INSTANCE.toDegrees(radians);
    }

    public static float toRadians(float degrees) {
        return degrees * ((float) Math.PI / 180);
    }


    public double getDistance(double x1, double y1, double x2, double y2) {
        return Math.sqrt(Math.pow(x1 - x2, 2.0) + Math.pow(y1 - y2, 2.0));
    }


    public void multiplyB(EntityPlayer entityPlayer, double a, double b, double c) {
        if (entityPlayer == null) {
            throw new IllegalArgumentException("entityPlayer cannot be null");
        }
        entityPlayer.motionX *= a;
        entityPlayer.motionY *= b;
        entityPlayer.motionZ *= c;
    }

    public Double[] lerp(Double[] a, Double[] b, double t) {
        if (a == null || b == null) {
            throw new IllegalArgumentException("Arrays cannot be null");
        }
        Double[] doubleArray = new Double[]{a[0] + (b[0] - a[0]) * t, a[1] + (b[1] - a[1]) * t};
        return doubleArray;
    }

    public double distanceSq(Double[] a, Double[] b) {
        if (a == null || b == null) {
            throw new IllegalArgumentException("Arrays cannot be null");
        }
        return Math.pow(a[0] - b[0], 2) + Math.pow(a[1] - b[1], 2);
    }

    public double distanceToSegmentSq(Double[] p, Double[] v, Double[] w) {
        if (p == null || v == null || w == null) {
            throw new IllegalArgumentException("Arrays cannot be null");
        }
        double l2 = this.distanceSq(v, w);
        if (l2 == 0.0) {
            return this.distanceSq(p, v);
        }
        return this.distanceSq(p, this.lerp(v, w, Math.max(0, Math.min(1, ((p[0] - v[0]) * (w[0] - v[0]) + (p[1] - v[1]) * (w[1] - v[1])) / l2))));
    }


    public boolean inRange(double value, double base, double range) {
        double d = base - range;
        return value <= base + range && d <= value;
    }




    public double toRadians(double degrees) {
        return degrees * (Math.PI / 180);
    }

    public float gaussian(int x, float sigma) {
        float s = sigma * sigma * 2;
        return 1.0f / (float) Math.sqrt((float) Math.PI * s) * (float) Math.exp(-(x * x) / s);
    }

    public static Double[][] simplifyPoints(Double[][] points, double epsilon, int start, int end, List<Double[]> outPoints) {
        if (points == null) {
            throw new IllegalArgumentException("points cannot be null");
        }
        if (outPoints == null) {
            throw new IllegalArgumentException("outPoints cannot be null");
        }
        Double[] s = points[start];
        Double[] e = points[end - 1];
        double maxDistSq = 0.0;
        int maxNdx = 1;
        for (int n = start + 1; n < end; n++) {
            double distSq = INSTANCE.distanceToSegmentSq(points[n], s, e);
            if (distSq > maxDistSq) {
                maxDistSq = distSq;
                maxNdx = n;
            }
        }
        if (Math.sqrt(maxDistSq) > epsilon) {
            simplifyPoints(points, epsilon, start, maxNdx + 1, outPoints);
            simplifyPoints(points, epsilon, maxNdx, end, outPoints);
        } else {
            outPoints.add(s);
            outPoints.add(e);
        }
        return (Double[][]) outPoints.toArray(new Double[0][]);
    }

    public float round(float value, int places) {
        if (places < 0) {
            throw new IllegalArgumentException("Decimal places must be non-negative.");
        }
        if (Float.isNaN(value) || Float.isInfinite(value)) {
            return value;
        }
        BigDecimal bd = new BigDecimal(String.valueOf(value));
        BigDecimal bigDecimal = bd.setScale(places, RoundingMode.HALF_UP);
        return bigDecimal.floatValue();
    }

    public double round(double value, double inc) {
        if (inc == 0.0) {
            return value;
        } else if (inc == 1.0) {
            return Math.round(value);
        } else {
            double halfOfInc = inc / 2.0;
            double floored = Math.floor(value / inc) * inc;
            return value >= floored + halfOfInc ? Math.ceil(value / inc) * inc : floored;
        }
    }

    public static double calculateGaussianDistribution(float x, double sigma) {
        Random random = new Random();
        return Math.sqrt(sigma) * random.nextGaussian() + x;
    }

    public float interpolateFloat(float oldValue, float newValue, double interpolationValue) {
        return (float) interpolate(oldValue, newValue, (float) interpolationValue);
    }

    public double roundToHalf(double d) {
        return (double) Math.round(d * 2.0) / 2.0;
    }

    public int getRandomInRange(int min, int max) {
        return min + (int) (Math.random() * (double) (max - min));
    }

    public float getRandomInRange(float min, float max) {
        SecureRandom random = new SecureRandom();
        return random.nextFloat() * (max - min) + min;
    }

    public double getRandomInRange(double min, double max) {
        SecureRandom random = new SecureRandom();
        return min == max ? min : random.nextDouble() * (max - min) + min;
    }

    public static double interpolate(double oldValue, double newValue, double interpolationValue) {
        return oldValue + (newValue - oldValue) * interpolationValue;
    }

    public float calculateGaussianValue(float x, float sigma) {
        double PI = 3.141592653;
        double output = 1.0 / Math.sqrt(2.0 * PI * sigma * sigma);
        return (float) (output * Math.exp(-(x * x) / (2.0 * sigma * sigma)));
    }

    public double incValue(double val, double inc) {
        double one = 1.0 / inc;
        return (double) Math.round(val * one) / one;
    }

    public double round(double value, int places) {
        if (places < 0) {
            throw new IllegalArgumentException("Failed requirement.");
        }
        BigDecimal bd = new BigDecimal(value);
        BigDecimal bigDecimal = bd.setScale(places, RoundingMode.HALF_UP);
        return bigDecimal.doubleValue();
    }

    public long getAttackDelayWithHurtTime(int cps, int hurtTime) {
        long delay = 1000L / (long) cps;
        switch (hurtTime) {
            case 0:
            case 1:
            case 2:
                delay += (long) RandomUtils.nextInt(20, 40);
                break;
            case 3:
            case 4:
                delay -= (long) RandomUtils.nextInt(0, 30);
                break;
            case 5:
                delay -= (long) RandomUtils.nextInt(34, 42);
                break;
            case 6:
                delay += (long) RandomUtils.nextInt(-20, 20);
                break;
            case 7:
                delay += (long) RandomUtils.nextInt(-10, 10);
                break;
            case 8:
                delay -= (long) RandomUtils.nextInt(10, 20);
                break;
            case 9:
            case 10:
                delay += (long) RandomUtils.nextInt(-20, 20);
                break;
            default:
                delay += (long) RandomUtils.nextInt(10, 30);
        }
        return delay;
    }

    public static Integer[] getCpsGroup() {
        return cpsGroup;
    }

    public static Integer[] getCpsGroup2() {
        return cpsGroup2;
    }

    static {
        Integer[] integerArray = new Integer[]{
                51, 89, 51, 92, 62, 57, 65, 76, 67, 66, 55, 66, 67, 65, 71, 59, 68, 78, 74, 88, 74, 73, 99, 79, 101, 76, 75, 79, 81, 76, 68, 67, 69, 57, 78, 77, 77, 75, 86, 68, 76, 100, 66, 67, 101, 77, 59, 88, 70, 99, 71, 82, 88, 88, 95, 89, 78, 70, 75, 101, 76, 59, 61, 63, 55, 64, 68, 69, 73, 74, 70, 67, 59, 100, 89, 88, 101, 87, 87, 86, 84, 89, 91, 90, 87, 100, 97, 90, 78, 101, 89, 88, 86, 85, 77, 78, 79, 66, 67, 88, 59, 77, 75, 74, 68, 69, 100, 77, 66, 102, 101, 98, 97, 96, 93, 78, 87, 99, 90, 93, 95, 76, 79, 108, 86, 99, 87, 83, 76, 84, 83, 79, 83, 79, 92, 93, 96, 90, 104, 90, 89, 87, 92
        };
        cpsGroup = integerArray;
        integerArray = new Integer[]{
                97, 100, 96, 103, 104, 99, 93, 105, 89, 101, 99, 98, 102, 99, 101, 89, 94, 97, 101, 99, 98, 100, 101, 98, 96, 95, 94, 100, 101, 97, 98, 90, 93, 94, 101, 89, 95, 95, 94, 112, 90, 104, 94, 96, 90, 101, 99, 90, 91, 93, 96, 101, 99, 103, 98, 96, 102, 90, 94, 90, 111, 100, 99, 91, 87, 88, 102, 99, 97, 101, 93, 86, 90, 93, 95, 101, 99, 92, 89, 90, 117, 103, 97, 98, 94, 99, 92, 108, 90, 95, 93, 102, 100, 101, 95, 97
        };
        cpsGroup2 = integerArray;
    }
}
