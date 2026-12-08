package io.github.snifferhu.numja;

/**
 * Phase 1 numerical primitives.
 *
 * <p>Pure Java, CPU only, no external numerical libraries. Every operation takes
 * {@code double[]} inputs and returns a new array (or a scalar), mirroring the
 * shape of the corresponding NumPy call. Inputs are validated eagerly.</p>
 *
 * <p>These are single-threaded reference implementations, deliberately
 * unoptimised. They exist to establish behavioural parity with NumPy and a
 * reproducible baseline for later phases.</p>
 */
public final class NumjaMath {

    private NumjaMath() {
    }

    /**
     * Returns {@code n} standard-normal samples drawn from a deterministic stream.
     *
     * @param seed stream seed
     * @param n    number of samples, must be positive
     * @return new array of length {@code n}
     */
    public static double[] randn(long seed, int n) {
        return randn(0.0, 1.0, seed, n);
    }

    /**
     * Returns {@code n} normal samples with the given mean and standard deviation.
     *
     * @param mean   distribution mean
     * @param stddev standard deviation, must be non-negative
     * @param seed   stream seed
     * @param n      number of samples, must be positive
     * @return new array of length {@code n}
     */
    public static double[] randn(double mean, double stddev, long seed, int n) {
        requirePositiveSize(n);
        requireFinite(mean, "mean");
        requireFinite(stddev, "stddev");
        if (stddev < 0.0) {
            throw new IllegalArgumentException("stddev must be >= 0");
        }
        double[] out = new double[n];
        if (stddev == 0.0) {
            java.util.Arrays.fill(out, mean);
            return out;
        }
        NormalRandom random = new NormalRandom(seed);
        for (int i = 0; i < n; i++) {
            out[i] = mean + stddev * random.nextGaussian();
        }
        return out;
    }

    /**
     * Element-wise square root.
     *
     * @param a input array
     * @return new array with {@code sqrt(a[i])}
     */
    public static double[] sqrt(double[] a) {
        requireArray(a);
        double[] out = new double[a.length];
        for (int i = 0; i < a.length; i++) {
            out[i] = Math.sqrt(a[i]);
        }
        return out;
    }

    /**
     * Element-wise exponential.
     *
     * @param a input array
     * @return new array with {@code exp(a[i])}
     */
    public static double[] exp(double[] a) {
        requireArray(a);
        double[] out = new double[a.length];
        for (int i = 0; i < a.length; i++) {
            out[i] = Math.exp(a[i]);
        }
        return out;
    }

    /**
     * Element-wise addition.
     *
     * @param a left operand
     * @param b right operand, same length as {@code a}
     * @return new array with {@code a[i] + b[i]}
     */
    public static double[] add(double[] a, double[] b) {
        requireSameShape(a, b);
        double[] out = new double[a.length];
        for (int i = 0; i < a.length; i++) {
            out[i] = a[i] + b[i];
        }
        return out;
    }

    /**
     * Element-wise subtraction.
     *
     * @param a left operand
     * @param b right operand, same length as {@code a}
     * @return new array with {@code a[i] - b[i]}
     */
    public static double[] sub(double[] a, double[] b) {
        requireSameShape(a, b);
        double[] out = new double[a.length];
        for (int i = 0; i < a.length; i++) {
            out[i] = a[i] - b[i];
        }
        return out;
    }

    /**
     * Element-wise multiplication.
     *
     * @param a left operand
     * @param b right operand, same length as {@code a}
     * @return new array with {@code a[i] * b[i]}
     */
    public static double[] mul(double[] a, double[] b) {
        requireSameShape(a, b);
        double[] out = new double[a.length];
        for (int i = 0; i < a.length; i++) {
            out[i] = a[i] * b[i];
        }
        return out;
    }

    /**
     * Element-wise division.
     *
     * @param a numerator
     * @param b denominator, same length as {@code a}
     * @return new array with {@code a[i] / b[i]}
     */
    public static double[] div(double[] a, double[] b) {
        requireSameShape(a, b);
        double[] out = new double[a.length];
        for (int i = 0; i < a.length; i++) {
            out[i] = a[i] / b[i];
        }
        return out;
    }

    /**
     * Element-wise power.
     *
     * @param base     base values
     * @param exponent exponent values, same length as {@code base}
     * @return new array with {@code pow(base[i], exponent[i])}
     */
    public static double[] pow(double[] base, double[] exponent) {
        requireSameShape(base, exponent);
        double[] out = new double[base.length];
        for (int i = 0; i < base.length; i++) {
            out[i] = Math.pow(base[i], exponent[i]);
        }
        return out;
    }

    /**
     * Arithmetic mean, using compensated summation.
     *
     * @param a non-empty input array
     * @return the mean
     */
    public static double mean(double[] a) {
        requireArray(a);
        double sum = 0.0;
        double compensation = 0.0;
        for (double value : a) {
            double t = sum + value;
            if (Math.abs(sum) >= Math.abs(value)) {
                compensation += (sum - t) + value;
            } else {
                compensation += (value - t) + sum;
            }
            sum = t;
        }
        return (sum + compensation) / a.length;
    }

    /**
     * Sample variance (Bessel-corrected, {@code ddof=1}), using compensated
     * summation in both passes.
     *
     * @param a input array with at least two elements
     * @return the sample variance
     */
    public static double var(double[] a) {
        requireArray(a);
        if (a.length < 2) {
            throw new IllegalArgumentException("var requires at least 2 values");
        }
        double m = mean(a);
        double sum = 0.0;
        double compensation = 0.0;
        for (double value : a) {
            double d = value - m;
            double square = d * d;
            double t = sum + square;
            if (Math.abs(sum) >= Math.abs(square)) {
                compensation += (sum - t) + square;
            } else {
                compensation += (square - t) + sum;
            }
            sum = t;
        }
        return (sum + compensation) / (a.length - 1);
    }

    private static void requireArray(double[] a) {
        if (a == null || a.length == 0) {
            throw new IllegalArgumentException("array must be non-null and non-empty");
        }
    }

    private static void requireSameShape(double[] a, double[] b) {
        requireArray(a);
        if (b == null) {
            throw new IllegalArgumentException("second array must be non-null");
        }
        if (a.length != b.length) {
            throw new IllegalArgumentException(
                    "length mismatch: " + a.length + " vs " + b.length);
        }
    }

    private static void requirePositiveSize(int n) {
        if (n <= 0) {
            throw new IllegalArgumentException("n must be positive");
        }
    }

    private static void requireFinite(double value, String name) {
        if (!Double.isFinite(value)) {
            throw new IllegalArgumentException(name + " must be finite");
        }
    }
}
