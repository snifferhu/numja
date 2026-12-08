package io.github.snifferhu.numja.compare;

import io.github.snifferhu.numja.NumjaMath;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Random;

/**
 * CPU benchmark for the Phase 1 primitives.
 *
 * <p>Usage: {@code BenchmarkMain <output-csv> [n ...]}. Repetitions default to
 * 5 and can be overridden with {@code -Dnumja.reps=N}.</p>
 */
public final class BenchmarkMain {

    private static final int[] DEFAULT_TIERS = {
        10_000, 100_000, 1_000_000, 10_000_000, 100_000_000
    };

    private static double sink;

    private BenchmarkMain() {
    }

    public static void main(String[] args) throws IOException {
        if (args.length < 1) {
            System.err.println("usage: BenchmarkMain <output-csv> [n ...]");
            System.exit(2);
        }
        Path output = Path.of(args[0]);
        int[] tiers;
        if (args.length == 1) {
            tiers = DEFAULT_TIERS;
        } else {
            tiers = new int[args.length - 1];
            for (int i = 1; i < args.length; i++) {
                tiers[i - 1] = Integer.parseInt(args[i]);
            }
        }
        int reps = Integer.getInteger("numja.reps", 5);

        warmUp();

        List<String> lines = new ArrayList<>();
        lines.add("op,n,reps,median_ms,min_ms");
        for (int n : tiers) {
            double[] a = new double[n];
            double[] b = new double[n];
            Random random = new Random(20261208L + n);
            for (int i = 0; i < n; i++) {
                a[i] = random.nextDouble();
                b[i] = random.nextDouble();
            }
            measure(lines, "add", n, reps, () -> NumjaMath.add(a, b));
            measure(lines, "mul", n, reps, () -> NumjaMath.mul(a, b));
            measure(lines, "sqrt", n, reps, () -> NumjaMath.sqrt(a));
            measure(lines, "exp", n, reps, () -> NumjaMath.exp(a));
            measureScalar(lines, "mean", n, reps, () -> NumjaMath.mean(a));
            measureScalar(lines, "var", n, reps, () -> NumjaMath.var(a));
            System.out.printf(Locale.ROOT, "tier n=%,d done%n", n);
        }
        Files.write(output, lines);
        System.out.println("sink=" + sink);
    }

    private static void warmUp() {
        double[] a = new double[100_000];
        double[] b = new double[100_000];
        Random random = new Random(1L);
        for (int i = 0; i < a.length; i++) {
            a[i] = random.nextDouble();
            b[i] = random.nextDouble();
        }
        for (int i = 0; i < 20; i++) {
            sink += NumjaMath.add(a, b)[0];
            sink += NumjaMath.mul(a, b)[0];
            sink += NumjaMath.sqrt(a)[0];
            sink += NumjaMath.exp(a)[0];
            sink += NumjaMath.mean(a);
            sink += NumjaMath.var(a);
        }
    }

    private static void measure(List<String> lines, String op, int n, int reps, Runnable task) {
        double[] millis = new double[reps];
        for (int i = 0; i < reps; i++) {
            long start = System.nanoTime();
            task.run();
            millis[i] = (System.nanoTime() - start) / 1_000_000.0;
        }
        Arrays.sort(millis);
        lines.add(String.format(Locale.ROOT, "%s,%d,%d,%.3f,%.3f",
                op, n, reps, median(millis), millis[0]));
    }

    private static void measureScalar(List<String> lines, String op, int n, int reps, Runnable task) {
        double[] millis = new double[reps];
        for (int i = 0; i < reps; i++) {
            long start = System.nanoTime();
            task.run();
            millis[i] = (System.nanoTime() - start) / 1_000_000.0;
        }
        Arrays.sort(millis);
        lines.add(String.format(Locale.ROOT, "%s,%d,%d,%.3f,%.3f",
                op, n, reps, median(millis), millis[0]));
    }

    private static double median(double[] sorted) {
        int size = sorted.length;
        return size % 2 == 1 ? sorted[size / 2] : (sorted[size / 2 - 1] + sorted[size / 2]) / 2.0;
    }
}
