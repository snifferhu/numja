package io.github.snifferhu.numja.internal;

/**
 * Preallocated {@code double[]} kernels.
 *
 * <p>Experimental, not part of the public API. These kernels write into a
 * caller-provided output array so that the representation comparison against
 * {@link OffHeapKernels} is not dominated by allocation.</p>
 */
public final class DoubleKernels {

    private DoubleKernels() {
    }

    public static void add(double[] a, double[] b, double[] out, int n) {
        for (int i = 0; i < n; i++) {
            out[i] = a[i] + b[i];
        }
    }

    public static void sub(double[] a, double[] b, double[] out, int n) {
        for (int i = 0; i < n; i++) {
            out[i] = a[i] - b[i];
        }
    }

    public static void mul(double[] a, double[] b, double[] out, int n) {
        for (int i = 0; i < n; i++) {
            out[i] = a[i] * b[i];
        }
    }

    public static void div(double[] a, double[] b, double[] out, int n) {
        for (int i = 0; i < n; i++) {
            out[i] = a[i] / b[i];
        }
    }

    public static void pow(double[] base, double[] exponent, double[] out, int n) {
        for (int i = 0; i < n; i++) {
            out[i] = Math.pow(base[i], exponent[i]);
        }
    }

    public static void sqrt(double[] a, double[] out, int n) {
        for (int i = 0; i < n; i++) {
            out[i] = Math.sqrt(a[i]);
        }
    }

    public static void exp(double[] a, double[] out, int n) {
        for (int i = 0; i < n; i++) {
            out[i] = Math.exp(a[i]);
        }
    }

    public static double mean(double[] a, int n) {
        double sum = 0.0;
        double compensation = 0.0;
        for (int i = 0; i < n; i++) {
            double value = a[i];
            double t = sum + value;
            if (Math.abs(sum) >= Math.abs(value)) {
                compensation += (sum - t) + value;
            } else {
                compensation += (value - t) + sum;
            }
            sum = t;
        }
        return (sum + compensation) / n;
    }

    public static double var(double[] a, int n) {
        double m = mean(a, n);
        double sum = 0.0;
        double compensation = 0.0;
        for (int i = 0; i < n; i++) {
            double d = a[i] - m;
            double square = d * d;
            double t = sum + square;
            if (Math.abs(sum) >= Math.abs(square)) {
                compensation += (sum - t) + square;
            } else {
                compensation += (square - t) + sum;
            }
            sum = t;
        }
        return (sum + compensation) / (n - 1);
    }
}
