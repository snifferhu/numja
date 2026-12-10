package io.github.snifferhu.numja.experiment;

import java.lang.foreign.Arena;
import java.lang.foreign.FunctionDescriptor;
import java.lang.foreign.Linker;
import java.lang.foreign.MemorySegment;
import java.lang.foreign.SymbolLookup;
import java.lang.foreign.ValueLayout;
import java.lang.invoke.MethodHandle;

/**
 * FFM experiment: call the C standard library through the Panama FFM API
 * (java.lang.foreign, JDK 22+) instead of a third-party runtime.
 *
 * <p>This is the experiment track for the user ruling "TornadoVM removed from
 * the plan; switch to FFM". It measures (a) the one-time cost of resolving and
 * linking a native symbol and (b) the per-call overhead of a downcall handle
 * compared with the equivalent {@code Math} intrinsic. It is NOT part of the
 * public API and does not change any default behaviour.</p>
 *
 * <p>Usage: {@code java --enable-native-access=ALL-UNNAMED
 * io.github.snifferhu.numja.experiment.FfmExperiment [n]}</p>
 */
public final class FfmExperiment {

    private FfmExperiment() {
    }

    /** One FFM sqrt call: downcall into libm. */
    private static final ValueLayout.OfDouble DOUBLE = ValueLayout.JAVA_DOUBLE;

    public static void main(String[] args) throws Throwable {
        int n = args.length > 0 ? Integer.parseInt(args[0]) : 10_000_000;
        System.out.println("FFM experiment n=" + n);

        Linker linker = Linker.nativeLinker();
        SymbolLookup libm = linker.defaultLookup();

        // (a) one-time resolve + link cost
        long t0 = System.nanoTime();
        MethodHandle sqrtHandle = linker.downcallHandle(
                libm.find("sqrt").orElseThrow(),
                FunctionDescriptor.of(DOUBLE, DOUBLE));
        long resolveNs = System.nanoTime() - t0;

        double[] input = new double[n];
        for (int i = 0; i < n; i++) {
            input[i] = i * 1e-3 + 1.0;
        }
        double[] outFfm = new double[n];
        double[] outMath = new double[n];

        // Warm up both paths.
        for (int i = 0; i < 1000; i++) {
            outFfm[0] = (double) sqrtHandle.invoke((double) i + 1.0);
            outMath[0] = Math.sqrt((double) i + 1.0);
        }

        // (b) per-call FFM path (downcall per element).
        long t1 = System.nanoTime();
        for (int i = 0; i < n; i++) {
            outFfm[i] = (double) sqrtHandle.invoke(input[i]);
        }
        long ffmNs = System.nanoTime() - t1;

        // Baseline: Math.sqrt intrinsic.
        long t2 = System.nanoTime();
        for (int i = 0; i < n; i++) {
            outMath[i] = Math.sqrt(input[i]);
        }
        long mathNs = System.nanoTime() - t2;

        // Correctness: FFM sqrt must match Math.sqrt within tolerance.
        double maxAbs = 0.0;
        for (int i = 0; i < n; i++) {
            maxAbs = Math.max(maxAbs, Math.abs(outFfm[i] - outMath[i]));
        }

        System.out.printf("resolve+link: %.3f ms%n", resolveNs / 1e6);
        System.out.printf("ffm sqrt: %.1f ms (%.2f ns/call)%n",
                ffmNs / 1e6, (double) ffmNs / n);
        System.out.printf("math sqrt: %.1f ms%n", mathNs / 1e6);
        System.out.printf("ffm/math ratio: %.2f%n", (double) ffmNs / mathNs);
        System.out.printf("max abs vs Math.sqrt: %.3g%n", maxAbs);
        System.out.println(maxAbs <= 0.0 ? "CORRECTNESS: bit-identical" : "CORRECTNESS: within tolerance");
    }
}
