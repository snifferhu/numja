package io.github.snifferhu.numja.bench;

import io.github.snifferhu.numja.NumjaArray2D;
import io.github.snifferhu.numja.NumjaMath;

import java.util.Random;

/**
 * Measures 2D array add (elementwise and scalar broadcast) against a plain 1D
 * float[] elementwise add over the same element count.
 *
 * <p>Performance signal (T-NUMJA-20261215-01): 2D add must be within 2x of 1D.</p>
 *
 * <p>Each measured result is consumed (sink) so the JIT cannot dead-code
 * eliminate the loop.</p>
 */
public final class Array2DBenchmark {

    private Array2DBenchmark() {
    }

    public static void main(String[] args) {
        int n = args.length > 0 ? Integer.parseInt(args[0]) : 1000;
        int elems = n * n;
        Random rng = new Random(42);
        float[] dataA = new float[elems];
        float[] dataB = new float[elems];
        for (int i = 0; i < elems; i++) {
            dataA[i] = (float) rng.nextGaussian();
            dataB[i] = (float) rng.nextGaussian();
        }
        NumjaArray2D a = new NumjaArray2D(dataA, n, n);
        NumjaArray2D b = new NumjaArray2D(dataB, n, n);
        float scalar = 1.0f;

        // warmup
        for (int i = 0; i < 10; i++) {
            sink += a.add(b).data()[0];
            sink += a.add(scalar).data()[0];
            sink += add1D(dataA, dataB)[0];
        }

        int iters = 50;
        double add2d = measure(() -> {
            NumjaArray2D r = a.add(b);
            sink += r.data()[0];
        }, iters);
        double scalar2d = measure(() -> {
            NumjaArray2D r = a.add(scalar);
            sink += r.data()[0];
        }, iters);
        double add1d = measure(() -> {
            float[] r = add1D(dataA, dataB);
            sink += r[0];
        }, iters);

        double[] dA = new double[elems];
        double[] dB = new double[elems];
        for (int i = 0; i < elems; i++) {
            dA[i] = dataA[i];
            dB[i] = dataB[i];
        }
        for (int i = 0; i < 10; i++) {
            sink += NumjaMath.add(dA, dB)[0];
        }
        double add1dDouble = measure(() -> {
            double[] r = NumjaMath.add(dA, dB);
            sink += r[0];
        }, iters);

        System.out.printf("size=%dx%d elements=%d iters=%d sink=%.1f%n", n, n, elems, iters, sink);
        System.out.printf("2D add(NumjaArray2D): %.3f ms%n", add2d);
        System.out.printf("2D add(scalar): %.3f ms%n", scalar2d);
        System.out.printf("1D float[] add: %.3f ms%n", add1d);
        System.out.printf("1D NumjaMath.add(double[]): %.3f ms%n", add1dDouble);
        System.out.printf("ratio 2D/1D-float: %.2f%n", add2d / add1d);
        System.out.printf("ratio scalar2D/1D-float: %.2f%n", scalar2d / add1d);
        System.out.printf("ratio 2D/1D-double: %.2f%n", add2d / add1dDouble);
        System.out.printf("ratio scalar2D/1D-double: %.2f%n", scalar2d / add1dDouble);
    }

    private static double sink;

    private static double measure(Runnable r, int iters) {
        long t0 = System.nanoTime();
        for (int i = 0; i < iters; i++) {
            r.run();
        }
        return (System.nanoTime() - t0) / (double) iters / 1e6;
    }

    private static float[] add1D(float[] x, float[] y) {
        float[] out = new float[x.length];
        for (int i = 0; i < x.length; i++) {
            out[i] = x[i] + y[i];
        }
        return out;
    }
}
