package io.github.snifferhu.numja.experiment;

import java.io.IOException;
import java.nio.file.Files;
import java.lang.management.ManagementFactory;
import java.lang.management.ThreadMXBean;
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
 * Round-1 orthogonal experiment for Java algorithm improvements.
 *
 * <p>Factors explored in this round: summation/algorithm variant and
 * parallelism (1 or {@link #THREADS} threads) at three sizes. Vector API and
 * off-heap representation are reserved for the next round.</p>
 *
 * <p>Output: CSV with op, variant, n, median_ms, min_ms, max_abs_vs_reference.</p>
 */
public final class OrthogonalExperiment {

    private static final int THREADS = 8;
    private static final int[] SIZES = {1_000_000, 10_000_000, 100_000_000};
    private static final int REPS = 5;
    private static final int PAIRWISE_BLOCK = 128;
    private static final ExecutorService POOL = Executors.newFixedThreadPool(THREADS, runnable -> {
        Thread thread = new Thread(runnable);
        thread.setDaemon(true);
        return thread;
    });

    private static double sink;

    private OrthogonalExperiment() {
    }

    @FunctionalInterface
    private interface DoubleTask {
        double run();
    }

    public static void main(String[] args) throws Exception {
        if (args.length < 1) {
            System.err.println("usage: OrthogonalExperiment <output-csv> [size ...]");
            System.exit(2);
        }
        Path output = Path.of(args[0]);
        int[] sizes = SIZES;
        if (args.length > 1) {
            sizes = new int[args.length - 1];
            for (int i = 1; i < args.length; i++) {
                sizes[i - 1] = Integer.parseInt(args[i]);
            }
        }
        List<String> rows = new ArrayList<>();
        rows.add("op,variant,n,wall_median_ms,wall_min_ms,cpu_median_ms,max_abs_vs_reference");

        warmUp();
        for (int n : sizes) {
            double[] a = randomArray(n, 20261209L + n);
            double[] b = randomArray(n, 20261210L + n);
            double[] out = new double[n];

            double meanRef = meanCompensated(a);
            record(rows, "mean", "compensated", n, measure(() -> meanCompensated(a)), 0.0);
            record(rows, "mean", "pairwise", n, measure(() -> meanPairwise(a)),
                    Math.abs(meanPairwise(a) - meanRef));
            record(rows, "mean", "blocked8", n, measure(() -> meanBlocked8(a)),
                    Math.abs(meanBlocked8(a) - meanRef));
            record(rows, "mean", "parallel8", n, measure(() -> meanParallel(a)),
                    Math.abs(meanParallel(a) - meanRef));

            double varRef = varCompensated(a);
            record(rows, "var", "compensated", n, measure(() -> varCompensated(a)), 0.0);
            record(rows, "var", "welford", n, measure(() -> varWelford(a)),
                    Math.abs(varWelford(a) - varRef));
            record(rows, "var", "pairwise", n, measure(() -> varPairwise(a)),
                    Math.abs(varPairwise(a) - varRef));
            record(rows, "var", "parallel8", n, measure(() -> varParallel(a)),
                    Math.abs(varParallel(a) - varRef));

            double[] expRef = new double[n];
            expSequential(a, expRef);
            record(rows, "exp", "sequential", n, measureArray(() -> expSequential(a, out)), 0.0);
            record(rows, "exp", "parallel8", n, measureArray(() -> expParallel(a, out)),
                    maxAbsDiff(expRef, out));

            double[] addRef = new double[n];
            addSequential(a, b, addRef);
            record(rows, "add", "sequential", n, measureArray(() -> addSequential(a, b, out)), 0.0);
            record(rows, "add", "parallel8", n, measureArray(() -> addParallel(a, b, out)),
                    maxAbsDiff(addRef, out));

            double[] mulRef = new double[n];
            mulSequential(a, b, mulRef);
            record(rows, "mul", "sequential", n, measureArray(() -> mulSequential(a, b, out)), 0.0);
            record(rows, "mul", "parallel8", n, measureArray(() -> mulParallel(a, b, out)),
                    maxAbsDiff(mulRef, out));

            double[] sqrtRef = new double[n];
            sqrtSequential(a, sqrtRef);
            record(rows, "sqrt", "sequential", n, measureArray(() -> sqrtSequential(a, out)), 0.0);
            record(rows, "sqrt", "parallel8", n, measureArray(() -> sqrtParallel(a, out)),
                    maxAbsDiff(sqrtRef, out));

            System.out.printf(Locale.ROOT, "size %d done%n", n);
        }
        Files.write(output, rows);
        System.out.println("sink=" + sink);
        POOL.shutdown();
    }

    private static void warmUp() {
        double[] a = randomArray(1_000_000, 1L);
        double[] b = randomArray(1_000_000, 2L);
        double[] out = new double[a.length];
        meanCompensated(a);
        meanPairwise(a);
        meanBlocked8(a);
        meanParallel(a);
        varCompensated(a);
        varWelford(a);
        varPairwise(a);
        varParallel(a);
        expSequential(a, out);
        expParallel(a, out);
        addSequential(a, b, out);
        addParallel(a, b, out);
        mulSequential(a, b, out);
        mulParallel(a, b, out);
        sqrtSequential(a, out);
        sqrtParallel(a, out);
    }

    private static void record(List<String> rows, String op, String variant, int n,
                               double[] stats, double accuracy) {
        rows.add(String.format(Locale.ROOT, "%s,%s,%d,%.4f,%.4f,%.4f,%.3e",
                op, variant, n, stats[0], stats[1], stats[2], accuracy));
    }

    private static double[] measure(DoubleTask task) {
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
            long cpuStart = processCpuNanos();
            task.run();
            long cpuEnd = processCpuNanos();
            wall[r] = (System.nanoTime() - wallStart) / 1e6;
            cpu[r] = (cpuEnd - cpuStart) / 1e6;
        }
        Arrays.sort(wall);
        Arrays.sort(cpu);
        return new double[] {wall[REPS / 2], wall[0], cpu[REPS / 2]};
    }

    private static final ThreadMXBean THREAD_BEAN = ManagementFactory.getThreadMXBean();

    private static long processCpuNanos() {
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

    // --- mean variants ---

    private static double meanCompensated(double[] a) {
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

    private static double meanPairwise(double[] a) {
        return pairwiseSum(a, 0, a.length) / a.length;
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

    private static double meanBlocked8(double[] a) {
        return blockedSum(a, 0, a.length) / a.length;
    }

    private static double blockedSum(double[] a, int from, int to) {
        double[] acc = new double[8];
        int i = from;
        for (; i + 8 <= to; i += 8) {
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
        for (; i < to; i++) {
            sum += a[i];
        }
        return sum;
    }

    private static double meanParallel(double[] a) {
        int chunks = THREADS;
        int chunk = (a.length + chunks - 1) / chunks;
        List<Callable<Double>> tasks = new ArrayList<>();
        for (int c = 0; c < chunks; c++) {
            int from = c * chunk;
            int to = Math.min(a.length, from + chunk);
            if (from >= to) {
                continue;
            }
            tasks.add(() -> blockedSum(a, from, to));
        }
        try {
            List<Future<Double>> futures = POOL.invokeAll(tasks);
            double sum = 0.0;
            for (Future<Double> future : futures) {
                sum += future.get();
            }
            return sum / a.length;
        } catch (Exception e) {
            throw new IllegalStateException(e);
        }
    }

    // --- variance variants ---

    private static double varCompensated(double[] a) {
        double mean = meanCompensated(a);
        double sum = 0.0;
        double compensation = 0.0;
        for (double value : a) {
            double d = value - mean;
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

    private static double varWelford(double[] a) {
        double mean = 0.0;
        double m2 = 0.0;
        long count = 0;
        for (double value : a) {
            count++;
            double delta = value - mean;
            mean += delta / count;
            m2 += delta * (value - mean);
        }
        return m2 / (count - 1);
    }

    private static double varPairwise(double[] a) {
        double mean = meanPairwise(a);
        double sum = pairwiseSquared(a, 0, a.length, mean);
        return sum / (a.length - 1);
    }

    private static double pairwiseSquared(double[] a, int from, int to, double mean) {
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
        return pairwiseSquared(a, from, mid, mean) + pairwiseSquared(a, mid, to, mean);
    }

    private static double varParallel(double[] a) {
        int chunks = THREADS;
        int chunk = (a.length + chunks - 1) / chunks;
        List<Callable<double[]>> tasks = new ArrayList<>();
        for (int c = 0; c < chunks; c++) {
            int from = c * chunk;
            int to = Math.min(a.length, from + chunk);
            if (from >= to) {
                continue;
            }
            tasks.add(() -> welfordChunk(a, from, to));
        }
        try {
            List<Future<double[]>> futures = POOL.invokeAll(tasks);
            double mean = 0.0;
            double m2 = 0.0;
            long count = 0;
            for (Future<double[]> future : futures) {
                double[] chunkStats = future.get();
                double chunkMean = chunkStats[0];
                double chunkM2 = chunkStats[1];
                long chunkCount = (long) chunkStats[2];
                long total = count + chunkCount;
                double delta = chunkMean - mean;
                mean += delta * chunkCount / total;
                m2 += chunkM2 + delta * delta * count * chunkCount / total;
                count = total;
            }
            return m2 / (count - 1);
        } catch (Exception e) {
            throw new IllegalStateException(e);
        }
    }

    private static double[] welfordChunk(double[] a, int from, int to) {
        double mean = 0.0;
        double m2 = 0.0;
        long count = 0;
        for (int i = from; i < to; i++) {
            count++;
            double delta = a[i] - mean;
            mean += delta / count;
            m2 += delta * (a[i] - mean);
        }
        return new double[] {mean, m2, count};
    }

    // --- element-wise variants ---

    private static void expSequential(double[] a, double[] out) {
        for (int i = 0; i < a.length; i++) {
            out[i] = Math.exp(a[i]);
        }
    }

    private static void expParallel(double[] a, double[] out) {
        forEachChunk(a.length, (from, to) -> {
            for (int i = from; i < to; i++) {
                out[i] = Math.exp(a[i]);
            }
        });
    }

    private static void addSequential(double[] a, double[] b, double[] out) {
        for (int i = 0; i < a.length; i++) {
            out[i] = a[i] + b[i];
        }
    }

    private static void addParallel(double[] a, double[] b, double[] out) {
        forEachChunk(a.length, (from, to) -> {
            for (int i = from; i < to; i++) {
                out[i] = a[i] + b[i];
            }
        });
    }

    private static void mulSequential(double[] a, double[] b, double[] out) {
        for (int i = 0; i < a.length; i++) {
            out[i] = a[i] * b[i];
        }
    }

    private static void mulParallel(double[] a, double[] b, double[] out) {
        forEachChunk(a.length, (from, to) -> {
            for (int i = from; i < to; i++) {
                out[i] = a[i] * b[i];
            }
        });
    }

    private static void sqrtSequential(double[] a, double[] out) {
        for (int i = 0; i < a.length; i++) {
            out[i] = Math.sqrt(a[i]);
        }
    }

    private static void sqrtParallel(double[] a, double[] out) {
        forEachChunk(a.length, (from, to) -> {
            for (int i = from; i < to; i++) {
                out[i] = Math.sqrt(a[i]);
            }
        });
    }

    @FunctionalInterface
    private interface ChunkTask {
        void run(int from, int to);
    }

    private static void forEachChunk(int n, ChunkTask task) {
        int chunks = THREADS;
        int chunk = (n + chunks - 1) / chunks;
        List<Callable<Void>> tasks = new ArrayList<>();
        for (int c = 0; c < chunks; c++) {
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
            POOL.invokeAll(tasks);
        } catch (Exception e) {
            throw new IllegalStateException(e);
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
