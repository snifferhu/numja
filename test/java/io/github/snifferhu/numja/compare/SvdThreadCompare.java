package io.github.snifferhu.numja.compare;

import io.github.snifferhu.numja.NumjaLinalg;
import io.github.snifferhu.numja.internal.FfmOpenBlas;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

/**
 * Batch SVD via LAPACK FFM with three execution modes:
 *  - single : one thread, sequential over the batch
 *  - platform: one platform thread per task
 *  - virtual : one virtual thread per task
 *
 * <p>Usage: SvdThreadCompare &lt;data-dir&gt; [reps].</p>
 */
public final class SvdThreadCompare {

    private SvdThreadCompare() {
    }

    public static void main(String[] args) throws Exception {
        Path dir = Path.of(args[0]);
        int reps = args.length > 1 ? Integer.parseInt(args[1]) : 3;
        String[] meta = Files.readString(dir.resolve("svdmt_meta.txt")).trim().split("\\s+");
        int n = Integer.parseInt(meta[0]);
        int k = Integer.parseInt(meta[1]);
        double[] flat = SvdCompare.read(dir.resolve("svdmt_in.bin"));
        double[][] mats = new double[k][];
        for (int i = 0; i < k; i++) {
            mats[i] = Arrays.copyOfRange(flat, i * n * n, (i + 1) * n * n);
        }

        StringBuilder out = new StringBuilder();
        out.append("n ").append(n).append("\n");
        out.append("k ").append(k).append("\n");
        if (!FfmOpenBlas.isLapackAvailable()) {
            out.append("lapack false\n");
            Files.writeString(dir.resolve("out_svdmt_timing.txt"), out.toString());
            return;
        }
        out.append("lapack true\n");

        // warmup
        NumjaLinalg.svdLapack(mats[0], n, n, false);

        double[] single = new double[reps];
        double[] platform = new double[reps];
        double[] virtual = new double[reps];

        for (int r = 0; r < reps; r++) {
            long t0 = System.nanoTime();
            for (int i = 0; i < k; i++) {
                NumjaLinalg.svdLapack(mats[i], n, n, false);
            }
            single[r] = (System.nanoTime() - t0) / 1e6;

            t0 = System.nanoTime();
            runAll(mats, n, k, Executors.newFixedThreadPool(k));
            platform[r] = (System.nanoTime() - t0) / 1e6;

            t0 = System.nanoTime();
            runAll(mats, n, k, Executors.newVirtualThreadPerTaskExecutor());
            virtual[r] = (System.nanoTime() - t0) / 1e6;
        }

        out.append("single_ms ").append(join(single)).append("\n");
        out.append("platform_ms ").append(join(platform)).append("\n");
        out.append("virtual_ms ").append(join(virtual)).append("\n");
        Files.writeString(dir.resolve("out_svdmt_timing.txt"), out.toString());
    }

    private static void runAll(double[][] mats, int n, int k, ExecutorService exec) throws Exception {
        try {
            List<Future<?>> futures = new ArrayList<>();
            for (int i = 0; i < k; i++) {
                final double[] m = mats[i];
                futures.add(exec.submit(() -> NumjaLinalg.svdLapack(m, n, n, false)));
            }
            for (Future<?> f : futures) {
                f.get();
            }
        } finally {
            exec.shutdown();
        }
    }

    private static String join(double[] values) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < values.length; i++) {
            if (i > 0) {
                sb.append(',');
            }
            sb.append(String.format("%.2f", values[i]));
        }
        return sb.toString();
    }
}
