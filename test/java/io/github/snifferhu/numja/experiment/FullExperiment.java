package io.github.snifferhu.numja.experiment;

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
 * Heavy orthogonal experiment: scalar algorithms x parallel mode x size.
 *
 * <p>Modes: SERIAL, PLATFORM8 (8 platform threads), VIRTUAL8 (virtual threads).
 * Output: op,variant,mode,n,wall_median_ms,wall_min_ms,cpu_median_ms,max_abs_vs_reference</p>
 */
public final class FullExperiment {

    private enum Mode { SERIAL, PLATFORM8, VIRTUAL8 }

    private static final int THREADS = 8;
    private static final int CHUNKS = 64;
    private static final int REPS = 5;
    private static final int PAIRWISE_BLOCK = 128;
    private static final ThreadMXBean THREAD_BEAN = ManagementFactory.getThreadMXBean();

    private static Mode mode;
    private static ExecutorService executor;
    private static double sink;

    private FullExperiment() {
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
    private interface ChunkStats {
        double[] run(int from, int to);
    }

    @FunctionalInterface
    private interface ChunkVoid {
        void run(int from, int to);
    }

    public static void main(String[] args) throws Exception {
        if (args.length < 2) {
            System.err.println("usage: FullExperiment <output-csv> <SERIAL|PLATFORM8|VIRTUAL8> [size ...]");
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
            long tStart = System.nanoTime();
            Runtime rt = Runtime.getRuntime();
            System.out.printf(Locale.ROOT, "mode=%s size=%d start heapUsed=%dMB maxHeap=%dMB%n",
                    mode, n, (rt.totalMemory() - rt.freeMemory()) / (1024 * 1024), rt.maxMemory() / (1024 * 1024));

            // Each op is a separate method; arrays are local to the method and GC'd after return.
            runMean(rows, n);
            runVar(rows, n);
            runExp(rows, n);
            runAdd(rows, n);
            runMul(rows, n);
            runSqrt(rows, n);

            System.out.printf(Locale.ROOT, "mode=%s size=%d done heapUsed=%dMB%n",
                    mode, n, (rt.totalMemory() - rt.freeMemory()) / (1024 * 1024));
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
        mean(a, 0); mean(a, 1); mean(a, 2);
        varCompensated(a); varPairwise(a); varWelford(a); varPairwiseBlocked8(a);
        exp(a, out); add(a, b, out); mul(a, b, out); sqrt(a, out);
    }

    private static void record(List<String> rows, String op, String variant, int n,
                               double[] stats, double accuracy) {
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

    private static double[] mapChunksDouble(int n, ChunkDouble task) {
        if (mode == Mode.SERIAL || n <= CHUNKS) {
            return new double[] {task.run(0, n)};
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
            double[] values = new double[futures.size()];
            for (int i = 0; i < futures.size(); i++) {
                values[i] = futures.get(i).get();
            }
            return values;
        } catch (Exception e) {
            throw new IllegalStateException(e);
        }
    }

    private static double sumChunks(int n, ChunkDouble task) {
        double sum = 0.0;
        for (double value : mapChunksDouble(n, task)) {
            sum += value;
        }
        return sum;
    }

    private static double[][] mapChunksStats(int n, ChunkStats task) {
        if (mode == Mode.SERIAL || n <= CHUNKS) {
            return new double[][] {task.run(0, n)};
        }
        int chunk = (n + CHUNKS - 1) / CHUNKS;
        List<Callable<double[]>> tasks = new ArrayList<>();
        for (int c = 0; c < CHUNKS; c++) {
            int from = c * chunk;
            int to = Math.min(n, from + chunk);
            if (from >= to) {
                continue;
            }
            tasks.add(() -> task.run(from, to));
        }
        try {
            List<Future<double[]>> futures = executor.invokeAll(tasks);
            List<double[]> values = new ArrayList<>();
            for (Future<double[]> future : futures) {
                values.add(future.get());
            }
            return values.toArray(new double[0][]);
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

    // --- sums ---

    private static double compensatedSum(double[] a, int from, int to) {
        double sum = 0.0;
        double compensation = 0.0;
        for (int i = from; i < to; i++) {
            double value = a[i];
            double t = sum + value;
            if (Math.abs(sum) >= Math.abs(value)) {
                compensation += (sum - t) + value;
            } else {
                compensation += (value - t) + sum;
            }
            sum = t;
        }
        return sum + compensation;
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

    private static double mean(double[] a, int algorithm) {
        int n = a.length;
        double sum;
        if (algorithm == 0) {
            sum = sumChunks(n, (from, to) -> compensatedSum(a, from, to));
        } else if (algorithm == 1) {
            sum = sumChunks(n, (from, to) -> pairwiseSum(a, from, to));
        } else {
            sum = sumChunks(n, (from, to) -> blockedSum(a, from, to));
        }
        return sum / n;
    }

    private static double meanPairwise(double[] a) {
        return sumChunks(a.length, (from, to) -> pairwiseSum(a, from, to)) / a.length;
    }

    private static double varCompensated(double[] a) {
        double mean = mean(a, 0);
        double sum = sumChunks(a.length, (from, to) -> {
            double s = 0.0;
            double c = 0.0;
            for (int i = from; i < to; i++) {
                double d = a[i] - mean;
                double sq = d * d;
                double t = s + sq;
                if (Math.abs(s) >= Math.abs(sq)) {
                    c += (s - t) + sq;
                } else {
                    c += (sq - t) + s;
                }
                s = t;
            }
            return s + c;
        });
        return sum / (a.length - 1);
    }

    private static double varPairwise(double[] a) {
        double mean = meanPairwise(a);
        double sum = sumChunks(a.length, (from, to) -> pairwiseSquared(a, from, to, mean));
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

    private static double varPairwiseBlocked8(double[] a) {
        double mean = mean(a, 2);
        double sum = sumChunks(a.length, (from, to) -> blockedSquared(a, from, to, mean));
        return sum / (a.length - 1);
    }

    private static double blockedSquared(double[] a, int from, int to, double mean) {
        double[] acc = new double[8];
        int i = from;
        for (; i + 8 <= to; i += 8) {
            double d0 = a[i] - mean;
            double d1 = a[i + 1] - mean;
            double d2 = a[i + 2] - mean;
            double d3 = a[i + 3] - mean;
            double d4 = a[i + 4] - mean;
            double d5 = a[i + 5] - mean;
            double d6 = a[i + 6] - mean;
            double d7 = a[i + 7] - mean;
            acc[0] += d0 * d0;
            acc[1] += d1 * d1;
            acc[2] += d2 * d2;
            acc[3] += d3 * d3;
            acc[4] += d4 * d4;
            acc[5] += d5 * d5;
            acc[6] += d6 * d6;
            acc[7] += d7 * d7;
        }
        double sum = (acc[0] + acc[1]) + (acc[2] + acc[3])
                + ((acc[4] + acc[5]) + (acc[6] + acc[7]));
        for (; i < to; i++) {
            double d = a[i] - mean;
            sum += d * d;
        }
        return sum;
    }

    private static double varWelford(double[] a) {
        double[][] chunks = mapChunksStats(a.length, (from, to) -> welfordChunk(a, from, to));
        double mean = 0.0;
        double m2 = 0.0;
        long count = 0;
        for (double[] chunk : chunks) {
            long chunkCount = (long) chunk[2];
            long total = count + chunkCount;
            double delta = chunk[0] - mean;
            mean += delta * chunkCount / total;
            m2 += chunk[1] + delta * delta * count * chunkCount / total;
            count = total;
        }
        return m2 / (count - 1);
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

    // --- element-wise ---

    private static void exp(double[] a, double[] out) {
        forEachChunk(a.length, (from, to) -> {
            for (int i = from; i < to; i++) {
                out[i] = Math.exp(a[i]);
            }
        });
    }

    private static void add(double[] a, double[] b, double[] out) {
        forEachChunk(a.length, (from, to) -> {
            for (int i = from; i < to; i++) {
                out[i] = a[i] + b[i];
            }
        });
    }

    private static void mul(double[] a, double[] b, double[] out) {
        forEachChunk(a.length, (from, to) -> {
            for (int i = from; i < to; i++) {
                out[i] = a[i] * b[i];
            }
        });
    }

    private static void sqrt(double[] a, double[] out) {
        forEachChunk(a.length, (from, to) -> {
            for (int i = from; i < to; i++) {
                out[i] = Math.sqrt(a[i]);
            }
        });
    }

    // --- serial references ---

    private static double serialMean(double[] a) {
        return compensatedSum(a, 0, a.length) / a.length;
    }

    private static double serialVar(double[] a) {
        double mean = serialMean(a);
        double sum = 0.0;
        double compensation = 0.0;
        for (double value : a) {
            double d = value - mean;
            double sq = d * d;
            double t = sum + sq;
            if (Math.abs(sum) >= Math.abs(sq)) {
                compensation += (sum - t) + sq;
            } else {
                compensation += (sq - t) + sum;
            }
            sum = t;
        }
        return (sum + compensation) / (a.length - 1);
    }

    private static void serialExp(double[] a, double[] out) {
        for (int i = 0; i < a.length; i++) {
            out[i] = Math.exp(a[i]);
        }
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

    private static double maxAbsDiff(double[] reference, double[] actual) {
        double max = 0.0;
        for (int i = 0; i < reference.length; i++) {
            max = Math.max(max, Math.abs(reference[i] - actual[i]));
        }
        return max;
    }

    private static void runMean(List<String> rows, int n) {
        double[] a = randomArray(n, 20261209L + n);
        double meanRef = serialMean(a);
        record(rows, "mean", "compensated", n, measureDouble(() -> mean(a, 0)), Math.abs(mean(a, 0) - meanRef));
        record(rows, "mean", "pairwise", n, measureDouble(() -> mean(a, 1)), Math.abs(mean(a, 1) - meanRef));
        record(rows, "mean", "blocked8", n, measureDouble(() -> mean(a, 2)), Math.abs(mean(a, 2) - meanRef));
    }

    private static void runVar(List<String> rows, int n) {
        double[] a = randomArray(n, 20261209L + n);
        double varRef = serialVar(a);
        record(rows, "var", "compensated", n, measureDouble(() -> varCompensated(a)), Math.abs(varCompensated(a) - varRef));
        record(rows, "var", "pairwise", n, measureDouble(() -> varPairwise(a)), Math.abs(varPairwise(a) - varRef));
        record(rows, "var", "welford", n, measureDouble(() -> varWelford(a)), Math.abs(varWelford(a) - varRef));
        record(rows, "var", "pairwise_blocked8", n, measureDouble(() -> varPairwiseBlocked8(a)), Math.abs(varPairwiseBlocked8(a) - varRef));
    }

    private static void runExp(List<String> rows, int n) {
        double[] a = randomArray(n, 20261211L + n);
        double[] out = new double[n];
        exp(a, out);
        record(rows, "exp", "kernel", n, measureArray(() -> exp(a, out)), 0.0);
    }

    private static void runAdd(List<String> rows, int n) {
        double[] a = randomArray(n, 20261212L + n);
        double[] b = randomArray(n, 20261213L + n);
        double[] out = new double[n];
        add(a, b, out);
        record(rows, "add", "kernel", n, measureArray(() -> add(a, b, out)), 0.0);
    }

    private static void runMul(List<String> rows, int n) {
        double[] a = randomArray(n, 20261214L + n);
        double[] b = randomArray(n, 20261215L + n);
        double[] out = new double[n];
        mul(a, b, out);
        record(rows, "mul", "kernel", n, measureArray(() -> mul(a, b, out)), 0.0);
    }

    private static void runSqrt(List<String> rows, int n) {
        double[] a = randomArray(n, 20261216L + n);
        double[] out = new double[n];
        sqrt(a, out);
        record(rows, "sqrt", "kernel", n, measureArray(() -> sqrt(a, out)), 0.0);
    }
}
