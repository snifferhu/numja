package io.github.snifferhu.numja.compare;

import io.github.snifferhu.numja.NumjaLinalg;
import io.github.snifferhu.numja.internal.FfmOpenBlas;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Runs the three SVD routes (A Jacobi, B LAPACK, C hybrid) on a deterministic
 * matrix and writes the factors + timings for the Python side to compare
 * against numpy.linalg.svd.
 *
 * <p>Usage: SvdCompare &lt;data-dir&gt;.</p>
 */
public final class SvdCompare {

    private SvdCompare() {
    }

    public static void main(String[] args) throws IOException {
        if (args.length != 1) {
            System.err.println("usage: SvdCompare <data-dir>");
            System.exit(2);
        }
        Path dir = Path.of(args[0]);
        String[] meta = Files.readString(dir.resolve("svd_meta.txt")).trim().split("\\s+");
        int m = Integer.parseInt(meta[0]);
        int n = Integer.parseInt(meta[1]);
        double[] a = read(dir.resolve("svd_in.bin"));

        // warmup all routes
        NumjaLinalg.svdJacobi(a, m, n, false);
        if (FfmOpenBlas.isLapackAvailable()) {
            NumjaLinalg.svdLapack(a, m, n, false);
            NumjaLinalg.svdHybrid(a, m, n, false);
        }

        int iters = 5;
        long t0 = System.nanoTime();
        NumjaLinalg.SVDResult ra = null;
        for (int i = 0; i < iters; i++) {
            ra = NumjaLinalg.svdJacobi(a, m, n, false);
        }
        long nsA = (System.nanoTime() - t0) / iters;

        long nsB = -1;
        NumjaLinalg.SVDResult rb = null;
        if (FfmOpenBlas.isLapackAvailable()) {
            t0 = System.nanoTime();
            for (int i = 0; i < iters; i++) {
                rb = NumjaLinalg.svdLapack(a, m, n, false);
            }
            nsB = (System.nanoTime() - t0) / iters;
        }

        long nsC = -1;
        NumjaLinalg.SVDResult rc = null;
        if (FfmOpenBlas.isLapackAvailable()) {
            t0 = System.nanoTime();
            for (int i = 0; i < iters; i++) {
                rc = NumjaLinalg.svdHybrid(a, m, n, false);
            }
            nsC = (System.nanoTime() - t0) / iters;
        }

        writeSvd(dir, "A", ra);
        if (rb != null) {
            writeSvd(dir, "B", rb);
        }
        if (rc != null) {
            writeSvd(dir, "C", rc);
        }

        StringBuilder sb = new StringBuilder();
        sb.append("m ").append(m).append("\n");
        sb.append("n ").append(n).append("\n");
        sb.append("A_ns ").append(nsA).append("\n");
        sb.append("B_ns ").append(nsB).append("\n");
        sb.append("C_ns ").append(nsC).append("\n");
        sb.append("lapack ").append(FfmOpenBlas.isLapackAvailable()).append("\n");
        Files.writeString(dir.resolve("out_svd_timing.txt"), sb.toString());
    }

    private static void writeSvd(Path dir, String route, NumjaLinalg.SVDResult r) throws IOException {
        write(dir.resolve("out_svd_" + route + "_s.bin"), r.getS());
        write(dir.resolve("out_svd_" + route + "_u.bin"), r.getU());
        write(dir.resolve("out_svd_" + route + "_vt.bin"), r.getVt());
    }

    private static double[] read(Path path) throws IOException {
        byte[] bytes = Files.readAllBytes(path);
        ByteBuffer buffer = ByteBuffer.wrap(bytes).order(ByteOrder.LITTLE_ENDIAN);
        double[] values = new double[bytes.length / Double.BYTES];
        for (int i = 0; i < values.length; i++) {
            values[i] = buffer.getDouble();
        }
        return values;
    }

    private static void write(Path path, double[] values) throws IOException {
        ByteBuffer buffer = ByteBuffer.allocate(values.length * Double.BYTES)
                .order(ByteOrder.LITTLE_ENDIAN);
        for (double v : values) {
            buffer.putDouble(v);
        }
        Files.write(path, buffer.array());
    }
}
