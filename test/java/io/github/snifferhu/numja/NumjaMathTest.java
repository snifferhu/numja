package io.github.snifferhu.numja;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class NumjaMathTest {

    private static final double EPS = 1e-12;

    @Test
    void randnIsDeterministic() {
        assertArrayEquals(NumjaMath.randn(7L, 10_000), NumjaMath.randn(7L, 10_000));
    }

    @Test
    void randnMoments() {
        double[] values = NumjaMath.randn(20261208L, 1_000_000);
        assertTrue(Math.abs(NumjaMath.mean(values)) < 0.01);
        assertTrue(Math.abs(NumjaMath.var(values) - 1.0) < 0.02);
    }

    @Test
    void randnWithZeroStddevIsConstant() {
        double[] values = NumjaMath.randn(3.5, 0.0, 1L, 8);
        for (double value : values) {
            assertEquals(3.5, value, 0.0);
        }
    }

    @Test
    void unaryFunctions() {
        double[] input = {0.0, 1.0, 4.0, 9.0};
        assertArrayEquals(new double[] {0.0, 1.0, 2.0, 3.0}, NumjaMath.sqrt(input), 1e-15);
        assertArrayEquals(new double[] {1.0, Math.E, Math.exp(4.0), Math.exp(9.0)},
                NumjaMath.exp(new double[] {0.0, 1.0, 4.0, 9.0}), 1e-12);
    }

    @Test
    void binaryFunctions() {
        double[] a = {1.0, 2.0, 3.0};
        double[] b = {4.0, 5.0, 6.0};
        assertArrayEquals(new double[] {5.0, 7.0, 9.0}, NumjaMath.add(a, b), EPS);
        assertArrayEquals(new double[] {-3.0, -3.0, -3.0}, NumjaMath.sub(a, b), EPS);
        assertArrayEquals(new double[] {4.0, 10.0, 18.0}, NumjaMath.mul(a, b), EPS);
        assertArrayEquals(new double[] {0.25, 0.4, 0.5}, NumjaMath.div(a, b), EPS);
        assertArrayEquals(new double[] {1.0, 32.0, 729.0},
                NumjaMath.pow(a, b), 1e-12);
    }

    @Test
    void meanAndVariance() {
        double[] values = {1.0, 2.0, 3.0, 4.0};
        assertEquals(2.5, NumjaMath.mean(values), EPS);
        assertEquals(5.0 / 3.0, NumjaMath.var(values), EPS);
    }

    @Test
    void rejectsInvalidInputs() {
        assertThrows(IllegalArgumentException.class, () -> NumjaMath.sqrt(null));
        assertThrows(IllegalArgumentException.class, () -> NumjaMath.sqrt(new double[0]));
        assertThrows(IllegalArgumentException.class,
                () -> NumjaMath.add(new double[] {1.0}, new double[] {1.0, 2.0}));
        assertThrows(IllegalArgumentException.class, () -> NumjaMath.var(new double[] {1.0}));
        assertThrows(IllegalArgumentException.class, () -> NumjaMath.randn(1L, 0));
        assertThrows(IllegalArgumentException.class, () -> NumjaMath.randn(0.0, -1.0, 1L, 4));
    }
}
