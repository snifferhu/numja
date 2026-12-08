package io.github.snifferhu.numja.compare;

import io.github.snifferhu.numja.CloudModel;
import io.github.snifferhu.numja.NumjaMath;

import java.io.IOException;
import java.nio.ByteBuffer;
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
