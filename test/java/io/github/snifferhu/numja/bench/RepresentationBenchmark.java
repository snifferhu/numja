package io.github.snifferhu.numja.bench;

import io.github.snifferhu.numja.NumjaMath;
import io.github.snifferhu.numja.internal.DoubleKernels;
import io.github.snifferhu.numja.internal.OffHeapKernels;

import java.lang.foreign.Arena;
import java.lang.foreign.MemorySegment;
import java.util.Random;
import java.util.concurrent.TimeUnit;

import org.openjdk.jmh.annotations.Benchmark;
import org.openjdk.jmh.annotations.BenchmarkMode;
import org.openjdk.jmh.annotations.Fork;
import org.openjdk.jmh.annotations.Measurement;
import org.openjdk.jmh.annotations.Mode;
import org.openjdk.jmh.annotations.OutputTimeUnit;
import org.openjdk.jmh.annotations.Param;
import org.openjdk.jmh.annotations.Scope;
import org.openjdk.jmh.annotations.Setup;
import org.openjdk.jmh.annotations.State;
import org.openjdk.jmh.annotations.TearDown;
import org.openjdk.jmh.annotations.Warmup;

/**
 * Representation benchmark: public {@code double[]} API (allocating),
 * preallocated {@code double[]} kernels, and off-heap {@code MemorySegment}
 * kernels.
 */
@BenchmarkMode(Mode.AverageTime)
@OutputTimeUnit(TimeUnit.MILLISECONDS)
@State(Scope.Benchmark)
@Warmup(iterations = 1, time = 300, timeUnit = TimeUnit.MILLISECONDS)
@Measurement(iterations = 2, time = 200, timeUnit = TimeUnit.MILLISECONDS)
@Fork(value = 1, jvmArgsPrepend = {"-Xms2g", "-Xmx6g"})
public class RepresentationBenchmark {

    @Param({"10000", "100000", "1000000", "10000000", "100000000"})
    public int n;

    private double[] a;
    private double[] b;
    private double[] out;
    private MemorySegment sa;
    private MemorySegment sb;
    private MemorySegment sout;
    private Arena arena;

    @Setup
    public void setUp() {
        Random random = new Random(20261208L + n);
        a = new double[n];
        b = new double[n];
        out = new double[n];
        for (int i = 0; i < n; i++) {
            a[i] = random.nextDouble();
            b[i] = random.nextDouble();
        }
        arena = Arena.ofConfined();
        sa = OffHeapKernels.allocate(arena, n);
        sb = OffHeapKernels.allocate(arena, n);
        sout = OffHeapKernels.allocate(arena, n);
        OffHeapKernels.fromArray(sa, a, n);
        OffHeapKernels.fromArray(sb, b, n);
    }

    @TearDown
    public void tearDown() {
        arena.close();
    }

    // --- public API (allocating double[]) ---

    @Benchmark
    public double[] doubleApiAdd() {
        return NumjaMath.add(a, b);
    }

    @Benchmark
    public double[] doubleApiMul() {
        return NumjaMath.mul(a, b);
    }

    @Benchmark
    public double[] doubleApiSqrt() {
        return NumjaMath.sqrt(a);
    }

    @Benchmark
    public double[] doubleApiExp() {
        return NumjaMath.exp(a);
    }

    @Benchmark
    public double doubleApiMean() {
        return NumjaMath.mean(a);
    }

    @Benchmark
    public double doubleApiVar() {
        return NumjaMath.var(a);
    }

    // --- preallocated double[] kernels ---

    @Benchmark
    public void doublePreallocAdd() {
        DoubleKernels.add(a, b, out, n);
    }

    @Benchmark
    public void doublePreallocMul() {
        DoubleKernels.mul(a, b, out, n);
    }

    @Benchmark
    public void doublePreallocSqrt() {
        DoubleKernels.sqrt(a, out, n);
    }

    @Benchmark
    public void doublePreallocExp() {
        DoubleKernels.exp(a, out, n);
    }

    @Benchmark
    public double doublePreallocMean() {
        return DoubleKernels.mean(a, n);
    }

    @Benchmark
    public double doublePreallocVar() {
        return DoubleKernels.var(a, n);
    }

    // --- off-heap MemorySegment kernels ---

    @Benchmark
    public void offHeapAdd() {
        OffHeapKernels.add(sa, sb, sout, n);
    }

    @Benchmark
    public void offHeapMul() {
        OffHeapKernels.mul(sa, sb, sout, n);
    }

    @Benchmark
    public void offHeapSqrt() {
        OffHeapKernels.sqrt(sa, sout, n);
    }

    @Benchmark
    public void offHeapExp() {
        OffHeapKernels.exp(sa, sout, n);
    }

    @Benchmark
    public double offHeapMean() {
        return OffHeapKernels.mean(sa, n);
    }

    @Benchmark
    public double offHeapVar() {
        return OffHeapKernels.var(sa, n);
    }
}
