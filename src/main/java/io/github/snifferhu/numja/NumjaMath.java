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

    /** Below this size the blocked mean falls back to the compensated reference. */
    private static final int BLOCKED_MEAN_MIN = 1024;

    /** Below this size the pairwise variance falls back to the compensated reference. */
    private static final int PAIRWISE_VAR_MIN = 1024;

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
        sqrt(a, out);
        return out;
    }

    /**
     * Element-wise square root into a caller-provided output array.
     *
     * <p>The output may alias the input; each element is read before the same
     * index is written.</p>
     *
     * @param a   input array
     * @param out output array, same length as {@code a}
     */
    public static void sqrt(double[] a, double[] out) {
        requireArray(a);
        requireOutput(a, out);
        for (int i = 0; i < a.length; i++) {
            out[i] = Math.sqrt(a[i]);
        }
    }

    /**
     * Element-wise exponential (Vector API, incubator).
     *
     * <p>Phase 2 B3: uses {@code VectorOperators.EXP} which is ~2.2x faster
     * than NumPy exp on large arrays with ~1 ULP accuracy (see
     * test/results/exp-vector-findings.md). Requires
     * {@code --add-modules jdk.incubator.vector} at compile and run.</p>
     *
     * @param a input array
     * @return new array with {@code exp(a[i])}
     */
    public static double[] exp(double[] a) {
        requireArray(a);
        return io.github.snifferhu.numja.internal.VectorKernels.exp(a);
    }

    /**
     * Element-wise exponential (scalar Math.exp reference).
     *
     * <p>Kept as the reference implementation; slower than the Vector API
     * version on large inputs but retained for behavioural comparison.</p>
     *
     * @param a input array
     * @return new array with {@code exp(a[i])}
     */
    public static double[] expScalar(double[] a) {
        requireArray(a);
        double[] out = new double[a.length];
        expScalar(a, out);
        return out;
    }

    /**
     * Element-wise exponential into a caller-provided output array (Vector API).
     *
     * <p>The output may alias the input; each element is read before the same
     * index is written.</p>
     *
     * @param a   input array
     * @param out output array, same length as {@code a}; may alias {@code a}
     */
    public static void exp(double[] a, double[] out) {
        requireArray(a);
        requireOutput(a, out);
        io.github.snifferhu.numja.internal.VectorKernels.exp(a, out);
    }

    /**
     * Element-wise exponential into a caller-provided output array (scalar reference).
     *
     * @param a   input array
     * @param out output array, same length as {@code a}; may alias {@code a}
     */
    public static void expScalar(double[] a, double[] out) {
        requireArray(a);
        requireOutput(a, out);
        for (int i = 0; i < a.length; i++) {
            out[i] = Math.exp(a[i]);
        }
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
        add(a, b, out);
        return out;
    }

    /**
     * Element-wise addition into a caller-provided output array.
     *
     * @param a   left operand
     * @param b   right operand, same length as {@code a}
     * @param out output array, same length as {@code a}; may alias an input
     */
    public static void add(double[] a, double[] b, double[] out) {
        requireSameShape(a, b);
        requireOutput(a, out);
        for (int i = 0; i < a.length; i++) {
            out[i] = a[i] + b[i];
        }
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
        sub(a, b, out);
        return out;
    }

    /**
     * Element-wise subtraction into a caller-provided output array.
     *
     * @param a   left operand
     * @param b   right operand, same length as {@code a}
     * @param out output array, same length as {@code a}; may alias an input
     */
    public static void sub(double[] a, double[] b, double[] out) {
        requireSameShape(a, b);
        requireOutput(a, out);
        for (int i = 0; i < a.length; i++) {
            out[i] = a[i] - b[i];
        }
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
        mul(a, b, out);
        return out;
    }

    /**
     * Element-wise multiplication into a caller-provided output array.
     *
     * @param a   left operand
     * @param b   right operand, same length as {@code a}
     * @param out output array, same length as {@code a}; may alias an input
     */
    public static void mul(double[] a, double[] b, double[] out) {
        requireSameShape(a, b);
        requireOutput(a, out);
        for (int i = 0; i < a.length; i++) {
            out[i] = a[i] * b[i];
        }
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
        div(a, b, out);
        return out;
    }

    /**
     * Element-wise division into a caller-provided output array.
     *
     * @param a   numerator
     * @param b   denominator, same length as {@code a}
     * @param out output array, same length as {@code a}; may alias an input
     */
    public static void div(double[] a, double[] b, double[] out) {
        requireSameShape(a, b);
        requireOutput(a, out);
        for (int i = 0; i < a.length; i++) {
            out[i] = a[i] / b[i];
        }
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
        pow(base, exponent, out);
        return out;
    }

    /**
     * Element-wise power into a caller-provided output array.
     *
     * @param base     base values
     * @param exponent exponent values, same length as {@code base}
     * @param out      output array, same length as {@code base}; may alias an input
     */
    public static void pow(double[] base, double[] exponent, double[] out) {
        requireSameShape(base, exponent);
        requireOutput(base, out);
        for (int i = 0; i < base.length; i++) {
            out[i] = Math.pow(base[i], exponent[i]);
        }
    }

    /**
     * Arithmetic mean, using the blocked (8-accumulator) kernel.
     *
     * <p>Phase 2 B: faster than the compensated reference on large inputs
     * (orthogonal experiment, D-NUMJA-20261209-02); results agree within the
     * project tolerance. Small inputs fall back to the compensated reference so
     * tiny-array behaviour is unchanged.</p>
     *
     * @param a non-empty input array
     * @return the mean
     */
    public static double mean(double[] a) {
        requireArray(a);
        if (a.length < BLOCKED_MEAN_MIN) {
            return meanCompensated(a);
        }
        return io.github.snifferhu.numja.internal.ReduceKernels.blockedSum(a) / a.length;
    }

    /**
     * Arithmetic mean, using compensated summation.
     *
     * <p>Kept as the reference implementation; slower than {@link #mean(double[])}
     * on large inputs but retained for behavioural comparison.</p>
     *
     * @param a non-empty input array
     * @return the mean
     */
    public static double meanCompensated(double[] a) {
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
     * Sample variance (Bessel-corrected, {@code ddof=1}), using the pairwise
     * kernel in both passes.
     *
     * <p>Phase 2 B: pairwise variance measured 1.77x faster than the
     * compensated reference in the orthogonal experiment; results agree within
     * the project tolerance.</p>
     *
     * @param a input array with at least two elements
     * @return the sample variance
     */
    public static double var(double[] a) {
        requireArray(a);
        if (a.length < 2) {
            throw new IllegalArgumentException("var requires at least 2 values");
        }
        if (a.length < PAIRWISE_VAR_MIN) {
            return varCompensated(a);
        }
        double m = mean(a);
        double sum = io.github.snifferhu.numja.internal.ReduceKernels
                .pairwiseSquaredFrom(a, 0, a.length, m);
        return sum / (a.length - 1);
    }

    /**
     * Sample variance (Bessel-corrected, {@code ddof=1}), using compensated
     * summation in both passes.
     *
     * <p>Kept as the reference implementation; slower than {@link #var(double[])}
     * on large inputs but retained for behavioural comparison.</p>
     *
     * @param a input array with at least two elements
     * @return the sample variance
     */
    public static double varCompensated(double[] a) {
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

    private static void requireOutput(double[] input, double[] out) {
        if (out == null) {
            throw new IllegalArgumentException("output array must be non-null");
        }
        if (out.length != input.length) {
            throw new IllegalArgumentException(
                    "output length mismatch: " + input.length + " vs " + out.length);
        }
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
