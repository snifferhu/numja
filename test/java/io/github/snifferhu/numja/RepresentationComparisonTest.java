package io.github.snifferhu.numja;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.snifferhu.numja.internal.DoubleKernels;
import io.github.snifferhu.numja.internal.OffHeapKernels;

import java.lang.foreign.Arena;
import java.lang.foreign.MemorySegment;
import java.util.Random;

import org.junit.jupiter.api.Test;

/**
 * Compares the three representations of the same kernels:
 * public {@code double[]} API, preallocated {@code double[]} kernels, and
 * off-heap {@link MemorySegment} kernels.
 */
class RepresentationComparisonTest {

    private static final int N = 4096;

    private static double[] uniform(Random random, double low, double high) {
        double[] values = new double[N];
        for (int i = 0; i < N; i++) {
            values[i] = low + (high - low) * random.nextDouble();
        }
        return values;
    }

    @Test
    void doubleKernelsMatchPublicApi() {
        Random random = new Random(20261208L);
        double[] a = uniform(random, -10, 10);
        double[] b = uniform(random, -10, 10);
        double[] positive = uniform(random, 0.0, 10.0);
        double[] denominator = uniform(random, 0.5, 2.0);
        double[] out = new double[N];

        DoubleKernels.add(a, b, out, N);
        assertArrayEquals(NumjaMath.add(a, b), out, 0.0);

        DoubleKernels.sub(a, b, out, N);
        assertArrayEquals(NumjaMath.sub(a, b), out, 0.0);

        DoubleKernels.mul(a, b, out, N);
        assertArrayEquals(NumjaMath.mul(a, b), out, 0.0);

        DoubleKernels.div(a, denominator, out, N);
        assertArrayEquals(NumjaMath.div(a, denominator), out, 0.0);

        DoubleKernels.pow(positive, denominator, out, N);
        assertArrayEquals(NumjaMath.pow(positive, denominator), out, 0.0);

        DoubleKernels.sqrt(positive, out, N);
        assertArrayEquals(NumjaMath.sqrt(positive), out, 0.0);

        DoubleKernels.exp(a, out, N);
        assertArrayEquals(NumjaMath.exp(a), out, 0.0);

        // mean/var kernels keep the compensated reference algorithm, so they
        // match the *Compensated* public reference exactly (bit-identical);
        // the default mean/var use the Phase 2 blocked/pairwise kernels and are
        // compared within the project tolerance.
        assertEquals(NumjaMath.meanCompensated(a), DoubleKernels.mean(a, N), 0.0);
        assertEquals(NumjaMath.varCompensated(a), DoubleKernels.var(a, N), 0.0);
        assertEquals(NumjaMath.mean(a), DoubleKernels.mean(a, N), 1e-6 + 1e-12 * Math.abs(NumjaMath.mean(a)));
        assertEquals(NumjaMath.var(a), DoubleKernels.var(a, N), 1e-6 + 1e-12 * Math.abs(NumjaMath.var(a)));
    }

    @Test
    void offHeapKernelsMatchPublicApi() {
        Random random = new Random(20261208L);
        double[] a = uniform(random, -10, 10);
        double[] b = uniform(random, -10, 10);
        double[] positive = uniform(random, 0.0, 10.0);
        double[] denominator = uniform(random, 0.5, 2.0);

        try (Arena arena = Arena.ofConfined()) {
            MemorySegment sa = OffHeapKernels.allocate(arena, N);
            MemorySegment sb = OffHeapKernels.allocate(arena, N);
            MemorySegment sp = OffHeapKernels.allocate(arena, N);
            MemorySegment sd = OffHeapKernels.allocate(arena, N);
            MemorySegment sout = OffHeapKernels.allocate(arena, N);
            OffHeapKernels.fromArray(sa, a, N);
            OffHeapKernels.fromArray(sb, b, N);
            OffHeapKernels.fromArray(sp, positive, N);
            OffHeapKernels.fromArray(sd, denominator, N);

            OffHeapKernels.add(sa, sb, sout, N);
            assertArrayEquals(NumjaMath.add(a, b), OffHeapKernels.toArray(sout, N), 0.0);

            OffHeapKernels.sub(sa, sb, sout, N);
            assertArrayEquals(NumjaMath.sub(a, b), OffHeapKernels.toArray(sout, N), 0.0);

            OffHeapKernels.mul(sa, sb, sout, N);
            assertArrayEquals(NumjaMath.mul(a, b), OffHeapKernels.toArray(sout, N), 0.0);

            OffHeapKernels.div(sa, sd, sout, N);
            assertArrayEquals(NumjaMath.div(a, denominator),
                    OffHeapKernels.toArray(sout, N), 0.0);

            OffHeapKernels.pow(sp, sd, sout, N);
            assertArrayEquals(NumjaMath.pow(positive, denominator),
                    OffHeapKernels.toArray(sout, N), 0.0);

            OffHeapKernels.sqrt(sp, sout, N);
            assertArrayEquals(NumjaMath.sqrt(positive),
                    OffHeapKernels.toArray(sout, N), 0.0);

            OffHeapKernels.exp(sa, sout, N);
            assertArrayEquals(NumjaMath.exp(a), OffHeapKernels.toArray(sout, N), 0.0);

            assertEquals(NumjaMath.meanCompensated(a), OffHeapKernels.mean(sa, N), 0.0);
            assertEquals(NumjaMath.varCompensated(a), OffHeapKernels.var(sa, N), 0.0);
            assertEquals(NumjaMath.mean(a), OffHeapKernels.mean(sa, N), 1e-6 + 1e-12 * Math.abs(NumjaMath.mean(a)));
            assertEquals(NumjaMath.var(a), OffHeapKernels.var(sa, N), 1e-6 + 1e-12 * Math.abs(NumjaMath.var(a)));
        }
    }

    @Test
    void allRepresentationsAreBitIdentical() {
        Random random = new Random(7L);
        double[] a = uniform(random, -3, 3);
        double[] b = uniform(random, -3, 3);
        double[] out = new double[N];
        try (Arena arena = Arena.ofConfined()) {
            MemorySegment sa = OffHeapKernels.allocate(arena, N);
            MemorySegment sb = OffHeapKernels.allocate(arena, N);
            MemorySegment sout = OffHeapKernels.allocate(arena, N);
            OffHeapKernels.fromArray(sa, a, N);
            OffHeapKernels.fromArray(sb, b, N);

            DoubleKernels.mul(a, b, out, N);
            OffHeapKernels.mul(sa, sb, sout, N);
            double[] offHeap = OffHeapKernels.toArray(sout, N);
            for (int i = 0; i < N; i++) {
                assertTrue(Double.doubleToLongBits(out[i])
                        == Double.doubleToLongBits(offHeap[i]));
            }
        }
    }
}
