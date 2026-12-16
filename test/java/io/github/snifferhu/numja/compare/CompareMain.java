package io.github.snifferhu.numja.compare;

import io.github.snifferhu.numja.CloudModel;
import io.github.snifferhu.numja.NumjaLinalg;
import io.github.snifferhu.numja.NumjaMath;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.util.Arrays;
import java.nio.ByteOrder;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Reads deterministic inputs written by {@code test/numpy/correctness.py},
 * computes them with numja, and writes binary outputs for the Python side to
 * compare against NumPy.
 *
 * <p>Usage: {@code CompareMain <data-dir>}.</p>
 */
public final class CompareMain {

    private CompareMain() {
    }

    @FunctionalInterface
    private interface Unary {
        double[] apply(double[] a);
    }

    @FunctionalInterface
    private interface Binary {
        double[] apply(double[] a, double[] b);
    }

    public static void main(String[] args) throws IOException {
        if (args.length != 1) {
            System.err.println("usage: CompareMain <data-dir>");
            System.exit(2);
        }
        Path dir = Path.of(args[0]);

        // Element-wise ops: run only when their inputs exist (correctness.py data dir).
        if (Files.exists(dir.resolve("sqrt_in.bin"))) {
            unary(dir, "sqrt", NumjaMath::sqrt);
            unary(dir, "exp", NumjaMath::exp);
            binary(dir, "add", NumjaMath::add);
            binary(dir, "sub", NumjaMath::sub);
            binary(dir, "mul", NumjaMath::mul);
            binary(dir, "div", NumjaMath::div);
            binary(dir, "pow", NumjaMath::pow);

            double[] meanInput = read(dir.resolve("mean_in.bin"));
            write(dir.resolve("out_mean.bin"), new double[] {NumjaMath.mean(meanInput)});

            double[] varInput = read(dir.resolve("var_in.bin"));
            write(dir.resolve("out_var.bin"), new double[] {NumjaMath.var(varInput)});

            int randnN = Integer.parseInt(Files.readString(dir.resolve("randn_n.txt")).trim());
            long randnSeed = Long.parseLong(Files.readString(dir.resolve("randn_seed.txt")).trim());
            write(dir.resolve("out_randn.bin"), NumjaMath.randn(randnSeed, randnN));

            String[] forwardParams = Files.readString(dir.resolve("forward_params.txt")).trim().split("\\s+");
            double ex = Double.parseDouble(forwardParams[0]);
            double en = Double.parseDouble(forwardParams[1]);
            double he = Double.parseDouble(forwardParams[2]);
            int forwardN = Integer.parseInt(forwardParams[3]);
            long forwardSeed = Long.parseLong(forwardParams[4]);
            write(dir.resolve("out_forward.bin"), CloudModel.forward(ex, en, he, forwardN, forwardSeed));

            double[] cloudSamples = read(dir.resolve("cloud_samples.bin"));
            CloudModel.Parameters recovered = CloudModel.backward(cloudSamples);
            write(dir.resolve("out_cloud.bin"),
                    new double[] {recovered.ex(), recovered.en(), recovered.he()});
        }

        // ---- linalg (optional; only when linalg_in.bin + linalg_meta.txt exist) ----
        Path linalgIn = dir.resolve("linalg_in.bin");
        Path linalgMeta = dir.resolve("linalg_meta.txt");
        if (Files.exists(linalgIn) && Files.exists(linalgMeta)) {
            String[] meta = Files.readString(linalgMeta).trim().split("\\s+");
            int lm = Integer.parseInt(meta[0]);
            int ln = Integer.parseInt(meta[1]);
            double[] a = read(linalgIn);

            // LU (fp64): write packed L|U plus permutation
            NumjaLinalg.LUResult lu = NumjaLinalg.lu(Arrays.copyOf(a, a.length), lm, ln);
            write(dir.resolve("out_lu.bin"), concat(lu.getL(), lu.getU()));
            writeInts(dir.resolve("out_lu_perm.bin"), lu.getPerm());

            // QR (fp64): rectangular input if linalg_qr_in.bin + linalg_qr_meta.txt exist,
            // otherwise fall back to the square matrix.
            Path qrIn = dir.resolve("linalg_qr_in.bin");
            Path qrMeta = dir.resolve("linalg_qr_meta.txt");
            if (Files.exists(qrIn) && Files.exists(qrMeta)) {
                String[] qmeta = Files.readString(qrMeta).trim().split("\\s+");
                int qm = Integer.parseInt(qmeta[0]);
                int qn = Integer.parseInt(qmeta[1]);
                double[] qArr = read(qrIn);
                NumjaLinalg.QRResult qr = NumjaLinalg.qr(Arrays.copyOf(qArr, qArr.length), qm, qn);
                write(dir.resolve("out_qr.bin"), concat(qr.getQ(), qr.getR()));
            } else {
                NumjaLinalg.QRResult qr = NumjaLinalg.qr(Arrays.copyOf(a, a.length), lm, ln);
                write(dir.resolve("out_qr.bin"), concat(qr.getQ(), qr.getR()));
            }

            // Cholesky (fp64, square SPD): write L
            if (lm == ln) {
                double[] spd = read(dir.resolve("linalg_spd_in.bin"));
                double[] lChol = NumjaLinalg.cholesky(spd, ln);
                write(dir.resolve("out_chol.bin"), lChol);
            }
        }
    }

    private static double[] concat(double[] x, double[] y) {
        double[] out = new double[x.length + y.length];
        System.arraycopy(x, 0, out, 0, x.length);
        System.arraycopy(y, 0, out, x.length, y.length);
        return out;
    }

    private static void writeInts(Path path, int[] values) throws IOException {
        java.nio.ByteBuffer buffer = java.nio.ByteBuffer.allocate(values.length * Integer.BYTES)
                .order(java.nio.ByteOrder.LITTLE_ENDIAN);
        for (int value : values) {
            buffer.putInt(value);
        }
        Files.write(path, buffer.array());
    }

    private static void unary(Path dir, String name, Unary operation) throws IOException {
        double[] input = read(dir.resolve(name + "_in.bin"));
        write(dir.resolve("out_" + name + ".bin"), operation.apply(input));
    }

    private static void binary(Path dir, String name, Binary operation) throws IOException {
        double[] a = read(dir.resolve(name + "_a.bin"));
        double[] b = read(dir.resolve(name + "_b.bin"));
        write(dir.resolve("out_" + name + ".bin"), operation.apply(a, b));
    }

    private static double[] read(Path path) throws IOException {
        byte[] bytes = Files.readAllBytes(path);
        if (bytes.length % Double.BYTES != 0) {
            throw new IOException("not a packed double array: " + path);
        }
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
        for (double value : values) {
            buffer.putDouble(value);
        }
        Files.write(path, buffer.array());
    }
}
