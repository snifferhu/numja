package io.github.snifferhu.numja;

/**
 * Deterministic standard-normal generator.
 *
 * <p>Uses SplitMix64 for uniform bits and the Box-Muller transform for normal
 * deviates. The sequence is implementation-defined but stable: the same seed
 * produces the same values on every JVM and platform. It is <em>not</em>
 * bit-compatible with Python NumPy's random generators, so cross-language tests
 * compare distributions and derived statistics rather than individual draws.</p>
 */
public final class NormalRandom {

    private static final long GOLDEN_GAMMA = 0x9E3779B97F4A7C15L;

    private long state;
    private boolean hasSpare;
    private double spare;

    /**
     * Creates a generator.
     *
     * @param seed initial state; equal seeds produce equal sequences
     */
    public NormalRandom(long seed) {
        this.state = seed;
    }

    /**
     * Returns the next standard-normal deviate.
     *
     * @return a value drawn from N(0, 1)
     */
    public double nextGaussian() {
        if (hasSpare) {
            hasSpare = false;
            return spare;
        }
        double u;
        double v;
        double s;
        do {
            u = 2.0 * nextDouble() - 1.0;
            v = 2.0 * nextDouble() - 1.0;
            s = u * u + v * v;
        } while (s >= 1.0 || s == 0.0);
        double mul = Math.sqrt(-2.0 * Math.log(s) / s);
        spare = v * mul;
        hasSpare = true;
        return u * mul;
    }

    private double nextDouble() {
        return (nextLong() >>> 11) * 0x1.0p-53;
    }

    private long nextLong() {
        state += GOLDEN_GAMMA;
        long z = state;
        z = (z ^ (z >>> 30)) * 0xBF58476D1CE4E5B9L;
        z = (z ^ (z >>> 27)) * 0x94D049BB133111EBL;
        return z ^ (z >>> 31);
    }
}
