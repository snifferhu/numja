package io.github.snifferhu.numja.experiment;

import jdk.incubator.vector.DoubleVector;
import jdk.incubator.vector.VectorOperators;
import jdk.incubator.vector.VectorSpecies;

import java.lang.management.ManagementFactory;
import java.lang.management.ThreadMXBean;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Random;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

/**
 * Vector API round: vector kernels x parallel mode x size.
 *
 * <p>Requires JDK 22+ and `--add-modules jdk.incubator.vector`.</p>
 */
public final class VectorExperiment {

    private enum Mode { SERIAL, PLATFORM8, VIRTUAL8 }

    private static final VectorSpecies<Double> SPECIES = DoubleVector.SPECIES_PREFERRED;
    private static final int THREADS = 8;
    private static final int CHUNKS = 64;
    private static final int REPS = 5;
    private static final ThreadMXBean THREAD_BEAN = ManagementFactory.getThreadMXBean();

    private static Mode mode;
    private static ExecutorService executor;
    private static double sink;

    private VectorExperiment() {
    }

    @FunctionalInterface
    private interface DoubleTask {
        double run();
    }

    @FunctionalInterface
    private interface ChunkDouble {
        double run(int from, int to);
    }

    @FunctionalInterface
    private interface ChunkVoid {
        void run(int from, int to);
    }

    public static void main(String[] args) throws Exception {
        if (args.length < 2) {
            System.err.println("usage: VectorExperiment <output-csv> <SERIAL|PLATFORM8|VIRTUAL8> [size ...]");
            System.exit(2);
        }
        Path output = Path.of(args[0]);
        mode = Mode.valueOf(args[1].toUpperCase(Locale.ROOT));
        int[] sizes = args.length > 2 ? parseSizes(args, 2) : new int[] {1_000_000, 10_000_000, 100_000_000};
        if (mode == Mode.PLATFORM8) {
            executor = Executors.newFixedThreadPool(THREADS);
        } else if (mode == Mode.VIRTUAL8) {
            executor = Executors.newVirtualThreadPerTaskExecutor();
        }

        List<String> rows = new ArrayList<>();
        rows.add("op,variant,mode,n,wall_median_ms,wall_min_ms,cpu_median_ms,max_abs_vs_reference");

        warmUp();
        for (int n : sizes) {
            double[] a = randomArray(n, 20261209L + n);
            double[] b = randomArray(n, 20261210L + n);
            double[] out = new double[n];

            double meanRef = serialMean(a);
            record(rows, "mean", n, measureDouble(() -> vectorMean(a)), Math.abs(vectorMean(a) - meanRef));

            double varRef = serialVar(a);
            record(rows, "var", n, measureDouble(() -> vectorVar(a)), Math.abs(vectorVar(a) - varRef));

            double[] addRef = new double[n];
            serialAdd(a, b, addRef);
            record(rows, "add", n, measureArray(() -> vectorAdd(a, b, out)), maxAbsDiff(addRef, out));

            double[] mulRef = new double[n];
            serialMul(a, b, mulRef);
            record(rows, "mul", n, measureArray(() -> vectorMul(a, b, out)), maxAbsDiff(mulRef, out));

            double[] sqrtRef = new double[n];
            serialSqrt(a, sqrtRef);
            record(rows, "sqrt", n, measureArray(() -> vectorSqrt(a, out)), maxAbsDiff(sqrtRef, out));

            double[] expRef = new double[n];
            serialExp(a, expRef);
            record(rows, "exp", "vector", n, measureArray(() -> vectorExp(a, out)), maxAbsDiff(expRef, out));
            record(rows, "exp", "ffm", n, measureArray(() -> ffmExp(a, out)), maxAbsDiff(expRef, out));

            System.out.printf(Locale.ROOT, "vector mode=%s size=%d done%n", mode, n);
        }
        Files.write(output, rows);
        System.out.println("sink=" + sink);
        if (executor != null) {
            executor.shutdown();
        }
    }

    private static int[] parseSizes(String[] args, int from) {
        int[] sizes = new int[args.length - from];
        for (int i = from; i < args.length; i++) {
            sizes[i - from] = Integer.parseInt(args[i]);
        }
        return sizes;
    }

    private static void warmUp() {
        double[] a = randomArray(1_000_000, 1L);
        double[] b = randomArray(1_000_000, 2L);
        double[] out = new double[a.length];
        vectorMean(a);
        vectorVar(a);
        vectorAdd(a, b, out);
        vectorMul(a, b, out);
        vectorSqrt(a, out);
    }

    private static void record(List<String> rows, String op, int n, double[] stats, double accuracy) {
        record(rows, op, "vector", n, stats, accuracy);
    }

    private static void record(List<String> rows, String op, String variant, int n, double[] stats, double accuracy) {
        rows.add(String.format(Locale.ROOT, "%s,%s,%s,%d,%.4f,%.4f,%.4f,%.3e",
                op, variant, mode, n, stats[0], stats[1], stats[2], accuracy));
    }

    private static double[] measureDouble(DoubleTask task) {
        return measureRun(() -> sink += task.run());
    }

    private static double[] measureArray(Runnable task) {
        return measureRun(task);
    }

    private static double[] measureRun(Runnable task) {
        double[] wall = new double[REPS];
        double[] cpu = new double[REPS];
        for (int r = 0; r < REPS; r++) {
            long wallStart = System.nanoTime();
            long cpuStart = cpuNanos();
            task.run();
            long cpuEnd = cpuNanos();
            wall[r] = (System.nanoTime() - wallStart) / 1e6;
            cpu[r] = (cpuEnd - cpuStart) / 1e6;
        }
        Arrays.sort(wall);
        Arrays.sort(cpu);
        return new double[] {wall[REPS / 2], wall[0], cpu[REPS / 2]};
    }

    private static long cpuNanos() {
        long sum = 0L;
        for (long threadId : THREAD_BEAN.getAllThreadIds()) {
            long nanos = THREAD_BEAN.getThreadCpuTime(threadId);
            if (nanos > 0L) {
                sum += nanos;
            }
        }
        return sum;
    }

    private static double[] randomArray(int n, long seed) {
        double[] values = new double[n];
        Random random = new Random(seed);
        for (int i = 0; i < n; i++) {
            values[i] = random.nextDouble();
        }
        return values;
    }

    // --- chunk plumbing ---

    private static double sumChunks(int n, ChunkDouble task) {
        if (mode == Mode.SERIAL || n <= CHUNKS) {
            return task.run(0, n);
        }
        int chunk = (n + CHUNKS - 1) / CHUNKS;
        List<Callable<Double>> tasks = new ArrayList<>();
        for (int c = 0; c < CHUNKS; c++) {
            int from = c * chunk;
            int to = Math.min(n, from + chunk);
            if (from >= to) {
                continue;
            }
            tasks.add(() -> task.run(from, to));
        }
        try {
            List<Future<Double>> futures = executor.invokeAll(tasks);
            double sum = 0.0;
            for (Future<Double> future : futures) {
                sum += future.get();
            }
            return sum;
        } catch (Exception e) {
            throw new IllegalStateException(e);
        }
    }

    private static void forEachChunk(int n, ChunkVoid task) {
        if (mode == Mode.SERIAL || n <= CHUNKS) {
            task.run(0, n);
            return;
        }
        int chunk = (n + CHUNKS - 1) / CHUNKS;
        List<Callable<Void>> tasks = new ArrayList<>();
        for (int c = 0; c < CHUNKS; c++) {
            int from = c * chunk;
            int to = Math.min(n, from + chunk);
            if (from >= to) {
                continue;
            }
            tasks.add(() -> {
                task.run(from, to);
                return null;
            });
        }
        try {
            executor.invokeAll(tasks);
        } catch (Exception e) {
            throw new IllegalStateException(e);
        }
    }

    // --- vector kernels ---

    private static double vectorSum(double[] a, int from, int to) {
        int i = from;
        DoubleVector acc = DoubleVector.zero(SPECIES);
        for (; i + SPECIES.length() <= to; i += SPECIES.length()) {
            acc = acc.add(DoubleVector.fromArray(SPECIES, a, i));
        }
        double sum = acc.reduceLanes(VectorOperators.ADD);
        for (; i < to; i++) {
            sum += a[i];
        }
        return sum;
    }

    private static double vectorMean(double[] a) {
        return sumChunks(a.length, (from, to) -> vectorSum(a, from, to)) / a.length;
    }

    private static double vectorVar(double[] a) {
        double mean = vectorMean(a);
        double sum = sumChunks(a.length, (from, to) -> {
            int i = from;
            DoubleVector acc = DoubleVector.zero(SPECIES);
            for (; i + SPECIES.length() <= to; i += SPECIES.length()) {
                DoubleVector v = DoubleVector.fromArray(SPECIES, a, i).sub(mean);
                acc = acc.add(v.mul(v));
            }
            double partial = acc.reduceLanes(VectorOperators.ADD);
            for (; i < to; i++) {
                double d = a[i] - mean;
                partial += d * d;
            }
            return partial;
        });
        return sum / (a.length - 1);
    }

    private static void vectorAdd(double[] a, double[] b, double[] out) {
        forEachChunk(a.length, (from, to) -> {
            int i = from;
            for (; i + SPECIES.length() <= to; i += SPECIES.length()) {
                DoubleVector.fromArray(SPECIES, a, i)
                        .add(DoubleVector.fromArray(SPECIES, b, i))
                        .intoArray(out, i);
            }
            for (; i < to; i++) {
                out[i] = a[i] + b[i];
            }
        });
    }

    private static void vectorMul(double[] a, double[] b, double[] out) {
        forEachChunk(a.length, (from, to) -> {
            int i = from;
            for (; i + SPECIES.length() <= to; i += SPECIES.length()) {
                DoubleVector.fromArray(SPECIES, a, i)
                        .mul(DoubleVector.fromArray(SPECIES, b, i))
                        .intoArray(out, i);
            }
            for (; i < to; i++) {
                out[i] = a[i] * b[i];
            }
        });
    }

    private static void vectorSqrt(double[] a, double[] out) {
        forEachChunk(a.length, (from, to) -> {
            int i = from;
            for (; i + SPECIES.length() <= to; i += SPECIES.length()) {
                DoubleVector.fromArray(SPECIES, a, i).sqrt().intoArray(out, i);
            }
            for (; i < to; i++) {
                out[i] = Math.sqrt(a[i]);
            }
        });
    }

    /** exp via Math.exp scalar (no Vector API exp); used as vector-family exp reference. */
    private static void vectorExp(double[] a, double[] out) {
        forEachChunk(a.length, (from, to) -> {
            for (int i = from; i < to; i++) {
                out[i] = Math.exp(a[i]);
            }
        });
    }

    /** exp via FFM downcall to libm sqrt-free exp; one call per element. */
    private static void ffmExp(double[] a, double[] out) {
        forEachChunk(a.length, (from, to) -> {
            for (int i = from; i < to; i++) {
                out[i] = FfmKernels.exp(a[i]);
            }
        });
    }

    // --- scalar references ---

    private static double serialMean(double[] a) {
        double sum = 0.0;
        for (double value : a) {
            sum += value;
        }
        return sum / a.length;
    }

    private static double serialVar(double[] a) {
        double mean = serialMean(a);
        double sum = 0.0;
        for (double value : a) {
            double d = value - mean;
            sum += d * d;
        }
        return sum / (a.length - 1);
    }

    private static void serialAdd(double[] a, double[] b, double[] out) {
        for (int i = 0; i < a.length; i++) {
            out[i] = a[i] + b[i];
        }
    }

    private static void serialMul(double[] a, double[] b, double[] out) {
        for (int i = 0; i < a.length; i++) {
            out[i] = a[i] * b[i];
        }
    }

    private static void serialSqrt(double[] a, double[] out) {
        for (int i = 0; i < a.length; i++) {
            out[i] = Math.sqrt(a[i]);
        }
    }

    private static void serialExp(double[] a, double[] out) {
        for (int i = 0; i < a.length; i++) {
            out[i] = Math.exp(a[i]);
        }
    }

    private static double maxAbsDiff(double[] reference, double[] actual) {
        double max = 0.0;
        for (int i = 0; i < reference.length; i++) {
            max = Math.max(max, Math.abs(reference[i] - actual[i]));
        }
        return max;
    }
}
