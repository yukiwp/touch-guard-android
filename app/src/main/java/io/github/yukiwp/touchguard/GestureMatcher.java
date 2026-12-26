package io.github.yukiwp.touchguard;

/** Position and uniform-scale invariant, direction-sensitive single-stroke matching. */
public final class GestureMatcher {
    private static final int SAMPLES = 64;
    private static final double THRESHOLD = 0.12;
    private GestureMatcher() {}

    public static boolean matches(float[] reference, float[] candidate) {
        double[] a = normalize(reference), b = normalize(candidate);
        if (a == null || b == null) return false;
        double distance = 0;
        for (int i = 0; i < SAMPLES; i++) {
            distance += Math.hypot(a[2*i] - b[2*i], a[2*i+1] - b[2*i+1]);
        }
        return distance / SAMPLES <= THRESHOLD;
    }
    public static boolean valid(float[] points) { return normalize(points) != null; }

    private static double[] normalize(float[] points) {
        if (points == null || points.length < 4 || points.length % 2 != 0 || points.length > 8192) return null;
        int count = points.length / 2;
        double[] lengths = new double[count];
        for (float value : points) if (!Float.isFinite(value)) return null;
        for (int i = 1; i < count; i++) {
            lengths[i] = lengths[i-1] + Math.hypot((double) points[2*i] - points[2*i-2], (double) points[2*i+1] - points[2*i-1]);
        }
        double total = lengths[count-1];
        if (total <= 0) return null;
        double[] result = new double[SAMPLES*2];
        int segment = 1;
        for (int i = 0; i < SAMPLES; i++) {
            double target = total * i / (SAMPLES-1);
            while (segment < count-1 && lengths[segment] < target) segment++;
            double span = lengths[segment] - lengths[segment-1];
            double t = span == 0 ? 0 : (target - lengths[segment-1]) / span;
            for (int axis = 0; axis < 2; axis++) {
                result[2*i+axis] = points[2*(segment-1)+axis] + t * ((double) points[2*segment+axis] - points[2*(segment-1)+axis]);
            }
        }
        double minX = Double.POSITIVE_INFINITY, minY = minX, maxX = -minX, maxY = -minX;
        double meanX = 0, meanY = 0;
        for (int i = 0; i < SAMPLES; i++) {
            double x = result[2*i], y = result[2*i+1];
            minX = Math.min(minX, x); maxX = Math.max(maxX, x);
            minY = Math.min(minY, y); maxY = Math.max(maxY, y);
            meanX += x; meanY += y;
        }
        double scale = Math.max(maxX-minX, maxY-minY);
        if (scale <= 0) return null;
        for (int i = 0; i < SAMPLES; i++) {
            result[2*i] = (result[2*i] - meanX/SAMPLES) / scale;
            result[2*i+1] = (result[2*i+1] - meanY/SAMPLES) / scale;
        }
        return result;
    }
}
