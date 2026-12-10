package io.github.snifferhu.numja.internal;

import jdk.incubator.vector.DoubleVector;
import jdk.incubator.vector.VectorOperators;
import jdk.incubator.vector.VectorSpecies;

/**
 * Vector API (incubator) kernels for Phase 2 B3.
 *
 * <p>Uses {@link VectorOperators#EXP} which is available in JDK 22+ (verified
 * on JDK 25). Measured 2.2x faster than NumPy exp on 1e7 elements with ~1 ULP
 * accuracy (see test/results/exp-vector-findings.md).</p>
 *
 * <p>Requires {@code --add-modules jdk.incubator.vector} at compile and run.</p>
 */
public final class VectorKernels {

    private static final VectorSpecies<Double> SPECIES = DoubleVector.SPECIES_PREFERRED;

    private VectorKernels() {
    }

    /**
     * Element-wise exponential into a caller-provided output array.
     *
     * <p>The output may alias the input; each element is read before the same
     * index is written.</p>
     *
     * @param a   input array
     * @param out output array, same length as {@code a}
     */
    public static void exp(double[] a, double[] out) {
        int n = a.length;
        int i = 0;
        for (; i + SPECIES.length() <= n; i += SPECIES.length()) {
            DoubleVector.fromArray(SPECIES, a, i)
                    .lanewise(VectorOperators.EXP)
                    .intoArray(out, i);
        }
        for (; i < n; i++) {
            out[i] = Math.exp(a[i]);
        }
    }

    /**
     * Returns a new array with {@code exp(a[i])}.
     *
     * @param a input array
     * @return new array with exponential
     */
    public static double[] exp(double[] a) {
        double[] out = new double[a.length];
        exp(a, out);
        return out;
    }
}
