package io.github.snifferhu.numja.internal;

import java.lang.foreign.Arena;
import java.lang.foreign.MemorySegment;
import java.lang.foreign.ValueLayout;

/**
 * Off-heap {@link MemorySegment} kernels (Panama FFM, JDK 22+).
 *
 * <p>Experimental, not part of the public API. Used to compare the
 * {@code double[]} representation with native memory in tests and JMH
 * benchmarks. The caller owns the arena and the segments.</p>
 */
public final class OffHeapKernels {

    private static final ValueLayout.OfDouble LAYOUT = ValueLayout.JAVA_DOUBLE;

    private OffHeapKernels() {
    }

    /** Allocates a segment holding {@code n} doubles. */
    public static MemorySegment allocate(Arena arena, int n) {
        return arena.allocate((long) n * LAYOUT.byteSize());
    }

    public static void fromArray(MemorySegment segment, double[] values, int n) {
        for (int i = 0; i < n; i++) {
            segment.setAtIndex(LAYOUT, i, values[i]);
        }
    }

    public static double[] toArray(MemorySegment segment, int n) {
        double[] values = new double[n];
        for (int i = 0; i < n; i++) {
            values[i] = segment.getAtIndex(LAYOUT, i);
        }
        return values;
    }

    public static void add(MemorySegment a, MemorySegment b, MemorySegment out, int n) {
        for (int i = 0; i < n; i++) {
            out.setAtIndex(LAYOUT, i,
                    a.getAtIndex(LAYOUT, i) + b.getAtIndex(LAYOUT, i));
        }
    }

    public static void sub(MemorySegment a, MemorySegment b, MemorySegment out, int n) {
        for (int i = 0; i < n; i++) {
            out.setAtIndex(LAYOUT, i,
                    a.getAtIndex(LAYOUT, i) - b.getAtIndex(LAYOUT, i));
        }
    }

    public static void mul(MemorySegment a, MemorySegment b, MemorySegment out, int n) {
        for (int i = 0; i < n; i++) {
            out.setAtIndex(LAYOUT, i,
                    a.getAtIndex(LAYOUT, i) * b.getAtIndex(LAYOUT, i));
        }
    }

    public static void div(MemorySegment a, MemorySegment b, MemorySegment out, int n) {
        for (int i = 0; i < n; i++) {
            out.setAtIndex(LAYOUT, i,
                    a.getAtIndex(LAYOUT, i) / b.getAtIndex(LAYOUT, i));
        }
    }

    public static void pow(MemorySegment base, MemorySegment exponent, MemorySegment out, int n) {
        for (int i = 0; i < n; i++) {
            out.setAtIndex(LAYOUT, i,
                    Math.pow(base.getAtIndex(LAYOUT, i), exponent.getAtIndex(LAYOUT, i)));
        }
    }

    public static void sqrt(MemorySegment a, MemorySegment out, int n) {
        for (int i = 0; i < n; i++) {
            out.setAtIndex(LAYOUT, i, Math.sqrt(a.getAtIndex(LAYOUT, i)));
        }
    }

    public static void exp(MemorySegment a, MemorySegment out, int n) {
        for (int i = 0; i < n; i++) {
            out.setAtIndex(LAYOUT, i, Math.exp(a.getAtIndex(LAYOUT, i)));
        }
    }

    public static double mean(MemorySegment a, int n) {
        double sum = 0.0;
        double compensation = 0.0;
        for (int i = 0; i < n; i++) {
            double value = a.getAtIndex(LAYOUT, i);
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

    public static double var(MemorySegment a, int n) {
        double m = mean(a, n);
        double sum = 0.0;
        double compensation = 0.0;
        for (int i = 0; i < n; i++) {
            double d = a.getAtIndex(LAYOUT, i) - m;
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
