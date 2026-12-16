package io.github.snifferhu.numja.compare;

import io.github.snifferhu.numja.NumjaLinalg;
import io.github.snifferhu.numja.internal.FfmOpenBlas;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Runs SVD routes (A Jacobi, B LAPACK, C hybrid) on a deterministic matrix and
 * writes factors + timings for the Python side to compare with numpy.
 *
 * <p>Usage: SvdCompare &lt;data-dir&gt; [iters] [routes] [writeFactors].</p>
 */
public final class SvdCompare {

    private SvdCompare() {
    }

    public static void main(String[] args) throws IOException {
        if (args.length < 1) {
            System.err.println("usage: SvdCompare <data-dir> [iters] [routes] [writeFactors]");
            System.exit(2);
        }
        Path dir = Path.of(args[0]);
        int iters = args.length > 1 ? Integer.parseInt(args[1]) : 5;
        String routes = args.length > 2 ? args[2] : "ABC";
        boolean writeFactors = args.length <= 3 || Boolean.parseBoolean(args[3]);
        boolean warmup = args.length <= 4 || Boolean.parseBoolean(args[4]);

        String[] meta = Files.readString(dir.resolve("svd_meta.txt")).trim().split("\\s+");
        int m = Integer.parseInt(meta[0]);
        int n = Integer.parseInt(meta[1]);
        double[] a = read(dir.resolve("svd_in.bin"));

        boolean lapack = FfmOpenBlas.isLapackAvailable();
        StringBuilder timing = new StringBuilder();
        timing.append("m ").append(m).append("\n");
        timing.append("n ").append(n).append("\n");
        timing.append("lapack ").append(lapack).append("\n");

        for (char r : routes.toCharArray()) {
            if (r == 'A') {
                if (warmup) {
                    NumjaLinalg.svdJacobi(a, m, n, false); // warmup
                }
                long t0 = System.nanoTime();
                NumjaLinalg.SVDResult res = null;
                for (int i = 0; i < iters; i++) {
                    res = NumjaLinalg.svdJacobi(a, m, n, false);
                }
                long ns = (System.nanoTime() - t0) / iters;
                timing.append("A_ns ").append(ns).append("\n");
                if (res != null) {
                    writeSvd(dir, "A", res, writeFactors);
                }
            } else if (r == 'B') {
                if (!lapack) {
                    timing.append("B_ns -1\n");
                    continue;
                }
                if (warmup) {
                    NumjaLinalg.svdLapack(a, m, n, false); // warmup
                }
                long t0 = System.nanoTime();
                NumjaLinalg.SVDResult res = null;
                for (int i = 0; i < iters; i++) {
                    res = NumjaLinalg.svdLapack(a, m, n, false);
                }
                long ns = (System.nanoTime() - t0) / iters;
                timing.append("B_ns ").append(ns).append("\n");
                if (res != null) {
                    writeSvd(dir, "B", res, writeFactors);
                }
            } else if (r == 'C') {
                if (warmup) {
                    NumjaLinalg.svdHybrid(a, m, n, false); // warmup
                }
                long t0 = System.nanoTime();
                NumjaLinalg.SVDResult res = null;
                for (int i = 0; i < iters; i++) {
                    res = NumjaLinalg.svdHybrid(a, m, n, false);
                }
                long ns = (System.nanoTime() - t0) / iters;
                timing.append("C_ns ").append(ns).append("\n");
                if (res != null) {
                    writeSvd(dir, "C", res, writeFactors);
                }
            }
        }
        Files.writeString(dir.resolve("out_svd_timing.txt"), timing.toString());
    }

    private static void writeSvd(Path dir, String route, NumjaLinalg.SVDResult r, boolean writeFactors)
            throws IOException {
        write(dir.resolve("out_svd_" + route + "_s.bin"), r.getS());
        if (!writeFactors) {
            Files.deleteIfExists(dir.resolve("out_svd_" + route + "_u.bin"));
            Files.deleteIfExists(dir.resolve("out_svd_" + route + "_vt.bin"));
            return;
        }
        write(dir.resolve("out_svd_" + route + "_u.bin"), r.getU());
        write(dir.resolve("out_svd_" + route + "_vt.bin"), r.getVt());
    }

    static double[] read(Path path) throws IOException {
        byte[] bytes = Files.readAllBytes(path);
        ByteBuffer buffer = ByteBuffer.wrap(bytes).order(ByteOrder.LITTLE_ENDIAN);
        double[] values = new double[bytes.length / Double.BYTES];
        for (int i = 0; i < values.length; i++) {
            values[i] = buffer.getDouble();
        }
        return values;
    }

    static void write(Path path, double[] values) throws IOException {
        ByteBuffer buffer = ByteBuffer.allocate(values.length * Double.BYTES)
                .order(ByteOrder.LITTLE_ENDIAN);
        for (double v : values) {
            buffer.putDouble(v);
        }
        Files.write(path, buffer.array());
    }
}
