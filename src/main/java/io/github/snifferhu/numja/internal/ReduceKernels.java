package io.github.snifferhu.numja.internal;

/**
 * Blocked and pairwise reduction kernels for Phase 2 B.
 *
 * <p>These are the scalar algorithm variants measured in the orthogonal
 * experiment (D-NUMJA-20261209-02). They are pure Java, single-threaded, and
 * bit-compatible with the compensated reference within the project tolerance
 * {@code |delta| <= 1e-6 + 1e-12 * |reference|}.</p>
 */
public final class ReduceKernels {

    /** Base case size for pairwise recursion; matches the experiment harness. */
    private static final int PAIRWISE_BLOCK = 128;

    /** Number of independent accumulators in the blocked kernel. */
    private static final int BLOCK = 8;

    private ReduceKernels() {
    }

    /**
     * Blocked (8-accumulator) sum.
     *
     * <p>Eight independent accumulators break the serial dependency chain and
     * allow the JIT to keep several adds in flight. The final combination is a
     * fixed pairwise tree.</p>
     *
     * @param a input array
     * @return the sum
     */
    public static double blockedSum(double[] a) {
        double[] acc = new double[BLOCK];
        int i = 0;
        int n = a.length;
        for (; i + BLOCK <= n; i += BLOCK) {
            acc[0] += a[i];
            acc[1] += a[i + 1];
            acc[2] += a[i + 2];
            acc[3] += a[i + 3];
            acc[4] += a[i + 4];
            acc[5] += a[i + 5];
            acc[6] += a[i + 6];
            acc[7] += a[i + 7];
        }
        double sum = (acc[0] + acc[1]) + (acc[2] + acc[3])
                + ((acc[4] + acc[5]) + (acc[6] + acc[7]));
        for (; i < n; i++) {
            sum += a[i];
        }
        return sum;
    }

    /**
     * Pairwise (divide-and-conquer) sum.
     *
     * <p>Recursively splits the range in half down to {@link #PAIRWISE_BLOCK},
     * which keeps the partial sums short and the error growth logarithmic
     * rather than linear.</p>
     *
     * @param a input array
     * @return the sum
     */
    public static double pairwiseSum(double[] a) {
        return pairwiseSum(a, 0, a.length);
    }

    private static double pairwiseSum(double[] a, int from, int to) {
        int n = to - from;
        if (n <= PAIRWISE_BLOCK) {
            double sum = 0.0;
            for (int i = from; i < to; i++) {
                sum += a[i];
            }
            return sum;
        }
        int mid = from + (n >>> 1);
        return pairwiseSum(a, from, mid) + pairwiseSum(a, mid, to);
    }

    /**
     * Pairwise sum of squared deviations from a known mean.
     *
     * @param a   input array
     * @param from inclusive start index
     * @param to exclusive end index
     * @param mean the mean to subtract
     * @return the sum of {@code (a[i] - mean)^2}
     */
    public static double pairwiseSquaredFrom(double[] a, int from, int to, double mean) {
        int n = to - from;
        if (n <= PAIRWISE_BLOCK) {
            double sum = 0.0;
            for (int i = from; i < to; i++) {
                double d = a[i] - mean;
                sum += d * d;
            }
            return sum;
        }
        int mid = from + (n >>> 1);
        return pairwiseSquaredFrom(a, from, mid, mean)
                + pairwiseSquaredFrom(a, mid, to, mean);
    }
}
