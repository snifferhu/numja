package io.github.snifferhu.numja;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class CloudModelTest {

    @Test
    void forwardProducesRequestedNumberOfSamples() {
        assertEquals(1_000, CloudModel.forward(0.0, 1.0, 0.1, 1_000, 42L).length);
    }

    @Test
    void forwardMomentsMatchTheory() {
        double ex = 10.0;
        double en = 2.0;
        double he = 0.5;
        int n = 1_000_000;
        double[] samples = CloudModel.forward(ex, en, he, n, 20261208L);
        double mean = NumjaMath.mean(samples);
        double variance = NumjaMath.var(samples);
        double expectedVariance = en * en + he * he;
        assertTrue(Math.abs(mean - ex) < 0.02, "mean was " + mean);
        assertTrue(Math.abs(variance - expectedVariance) / expectedVariance < 0.02,
                "variance was " + variance + ", expected " + expectedVariance);
    }

    @Test
    void backwardMatchesFormulaOnFixedSamples() {
        CloudModel.Parameters parameters = CloudModel.backward(new double[] {-1.0, 0.0, 1.0});
        double expectedEn = Math.sqrt(Math.PI / 2.0) * 2.0 / 3.0;
        double expectedHe = Math.sqrt(1.0 - expectedEn * expectedEn);
        assertEquals(0.0, parameters.ex(), 1e-15);
        assertEquals(expectedEn, parameters.en(), 1e-12);
        assertEquals(expectedHe, parameters.he(), 1e-12);
    }

    @Test
    void backwardRecoversForwardParameters() {
        double ex = 5.0;
        double en = 1.5;
        double he = 0.3;
        int n = 2_000_000;
        double[] samples = CloudModel.forward(ex, en, he, n, 7L);
        CloudModel.Parameters recovered = CloudModel.backward(samples);
        assertTrue(Math.abs(recovered.ex() - ex) < 0.02, "ex was " + recovered.ex());
        assertTrue(Math.abs(recovered.en() - en) < 0.10, "en was " + recovered.en());
        assertTrue(Math.abs(recovered.he() - he) < 0.10, "he was " + recovered.he());
    }

    @Test
    void rejectsInvalidParameters() {
        assertThrows(IllegalArgumentException.class, () -> CloudModel.forward(0, 1, 0, 0, 1));
        assertThrows(IllegalArgumentException.class, () -> CloudModel.forward(0, 0, 0, 10, 1));
        assertThrows(IllegalArgumentException.class, () -> CloudModel.forward(0, 1, -0.1, 10, 1));
        assertThrows(IllegalArgumentException.class, () -> CloudModel.backward(new double[] {1.0}));
        assertThrows(IllegalArgumentException.class, () -> CloudModel.backward(null));
    }
}
