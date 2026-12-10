package io.github.snifferhu.numja.experiment;

import java.lang.foreign.Arena;
import java.lang.foreign.FunctionDescriptor;
import java.lang.foreign.Linker;
import java.lang.foreign.MemorySegment;
import java.lang.foreign.SymbolLookup;
import java.lang.foreign.ValueLayout;
import java.lang.invoke.MethodHandle;

/**
 * FFM exp kernel for the vector-family experiment: one downcall per element
 * into libm exp. This is the per-element FFM path measured to be ~12x slower
 * than Math.exp in FfmExperiment; it is included here so the multi-scheme
 * comparison has an FFM column for exp.
 */
public final class FfmKernels {

    private static final ValueLayout.OfDouble DOUBLE = ValueLayout.JAVA_DOUBLE;
    private static final MethodHandle EXP_HANDLE;

    static {
        try {
            Linker linker = Linker.nativeLinker();
            SymbolLookup libm = linker.defaultLookup();
            EXP_HANDLE = linker.downcallHandle(
                    libm.find("exp").orElseThrow(),
                    FunctionDescriptor.of(DOUBLE, DOUBLE));
        } catch (Throwable t) {
            throw new ExceptionInInitializerError(t);
        }
    }

    private FfmKernels() {
    }

    public static double exp(double x) {
        try {
            return (double) EXP_HANDLE.invoke(x);
        } catch (Throwable t) {
            throw new IllegalStateException(t);
        }
    }
}
