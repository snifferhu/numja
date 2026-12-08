package io.github.snifferhu.numja;

/**
 * Forward and backward cloud generators for the cloud model (Ex/En/He).
 *
 * <p>The forward generator turns a concept {@code (Ex, En, He)} into sample
 * cloud drops; the backward generator recovers {@code (Ex, En, He)} from
 * samples. The formulas are the standard ones from the cloud-model literature
 * (Li Deyi et al.):</p>
 *
 * <pre>
 * forward:  En' ~ N(En, He^2),  x ~ N(Ex, |En'|^2)
 * backward: Ex = mean(x)
 *           En = sqrt(pi/2) * mean(|x - Ex|)
 *           He = sqrt(max(0, var(x) - En^2))   (var with ddof = 1)
 * </pre>
 */
public final class CloudModel {

    private CloudModel() {
    }

    /**
     * Recovered cloud-model parameters.
     *
     * @param ex expectation
     * @param en entropy
     * @param he hyper-entropy
     */
    public record Parameters(double ex, double en, double he) {
    }

    /**
     * Generates cloud drops from a concept.
     *
     * @param ex   expectation
     * @param en   entropy, must be positive
     * @param he   hyper-entropy, must be non-negative
     * @param n    number of samples, must be positive
     * @param seed stream seed
     * @return new array of length {@code n}
     */
    public static double[] forward(double ex, double en, double he, int n, long seed) {
        if (!Double.isFinite(ex) || !Double.isFinite(en) || !Double.isFinite(he)) {
            throw new IllegalArgumentException("parameters must be finite");
        }
        if (!(en > 0.0)) {
            throw new IllegalArgumentException("en must be positive");
        }
        if (he < 0.0) {
            throw new IllegalArgumentException("he must be >= 0");
        }
        if (n <= 0) {
            throw new IllegalArgumentException("n must be positive");
        }
        NormalRandom random = new NormalRandom(seed);
        double[] out = new double[n];
        for (int i = 0; i < n; i++) {
            double enPrime = en + he * random.nextGaussian();
            out[i] = ex + Math.abs(enPrime) * random.nextGaussian();
        }
        return out;
    }

    /**
     * Recovers cloud-model parameters from samples.
     *
     * @param samples at least two samples
     * @return recovered parameters
     */
    public static Parameters backward(double[] samples) {
        if (samples == null || samples.length < 2) {
            throw new IllegalArgumentException("backward requires at least 2 samples");
        }
        double ex = NumjaMath.mean(samples);
        double sumAbs = 0.0;
        for (double sample : samples) {
            sumAbs += Math.abs(sample - ex);
        }
        double en = Math.sqrt(Math.PI / 2.0) * (sumAbs / samples.length);
        double variance = NumjaMath.var(samples);
        double heSquared = variance - en * en;
        double he = heSquared > 0.0 ? Math.sqrt(heSquared) : 0.0;
        return new Parameters(ex, en, he);
    }
}
