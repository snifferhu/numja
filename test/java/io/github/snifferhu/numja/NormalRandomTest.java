package io.github.snifferhu.numja;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class NormalRandomTest {

    @Test
    void sameSeedProducesSameSequence() {
        NormalRandom a = new NormalRandom(42L);
        NormalRandom b = new NormalRandom(42L);
        for (int i = 0; i < 10_000; i++) {
            assertEquals(a.nextGaussian(), b.nextGaussian(), 0.0);
        }
    }

    @Test
    void differentSeedsDiverge() {
        NormalRandom a = new NormalRandom(1L);
        NormalRandom b = new NormalRandom(2L);
        int equal = 0;
        for (int i = 0; i < 1_000; i++) {
            if (a.nextGaussian() == b.nextGaussian()) {
                equal++;
            }
        }
        assertTrue(equal < 10, "different seeds should not produce mostly equal values");
    }

    @Test
    void standardNormalMoments() {
        NormalRandom random = new NormalRandom(20261208L);
        int n = 1_000_000;
        double[] values = new double[n];
        for (int i = 0; i < n; i++) {
            values[i] = random.nextGaussian();
        }
        double mean = NumjaMath.mean(values);
        double variance = NumjaMath.var(values);
        assertTrue(Math.abs(mean) < 0.01, "mean was " + mean);
        assertTrue(Math.abs(variance - 1.0) < 0.02, "variance was " + variance);
    }
}
