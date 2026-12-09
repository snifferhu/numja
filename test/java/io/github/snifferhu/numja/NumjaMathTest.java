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

    @Test
    void preallocatedOverloadsMatchAllocating() {
        double[] a = {1.0, 2.0, 3.0, 4.0};
        double[] b = {4.0, 5.0, 6.0, 7.0};
        double[] out = new double[a.length];

        NumjaMath.add(a, b, out);
        assertArrayEquals(NumjaMath.add(a, b), out, 0.0);
        NumjaMath.sub(a, b, out);
        assertArrayEquals(NumjaMath.sub(a, b), out, 0.0);
        NumjaMath.mul(a, b, out);
        assertArrayEquals(NumjaMath.mul(a, b), out, 0.0);
        NumjaMath.div(a, b, out);
        assertArrayEquals(NumjaMath.div(a, b), out, 0.0);
        NumjaMath.pow(a, b, out);
        assertArrayEquals(NumjaMath.pow(a, b), out, 0.0);

        double[] positive = {1.0, 4.0, 9.0, 16.0};
        NumjaMath.sqrt(positive, out);
        assertArrayEquals(NumjaMath.sqrt(positive), out, 0.0);
        NumjaMath.exp(positive, out);
        assertArrayEquals(NumjaMath.exp(positive), out, 0.0);
    }

    @Test
    void preallocatedOverloadsSupportAliasing() {
        double[] a = {1.0, 2.0, 3.0};
        double[] b = {4.0, 5.0, 6.0};
        double[] expectedAdd = NumjaMath.add(a, b);
        double[] aliasedA = a.clone();
        NumjaMath.add(aliasedA, b, aliasedA);
        assertArrayEquals(expectedAdd, aliasedA, 0.0);

        double[] aliasedB = b.clone();
        NumjaMath.add(a, aliasedB, aliasedB);
        assertArrayEquals(expectedAdd, aliasedB, 0.0);

        double[] expectedMul = NumjaMath.mul(a, b);
        double[] aliasedBMul = b.clone();
        NumjaMath.mul(a, aliasedBMul, aliasedBMul);
        assertArrayEquals(expectedMul, aliasedBMul, 0.0);

        double[] expectedSqrt = NumjaMath.sqrt(a);
        double[] aliasedSqrt = a.clone();
        NumjaMath.sqrt(aliasedSqrt, aliasedSqrt);
        assertArrayEquals(expectedSqrt, aliasedSqrt, 0.0);
    }

    @Test
    void preallocatedOverloadsValidateBeforeWriting() {
        double[] a = {1.0, 2.0, 3.0, 4.0};
        double[] b = {4.0, 5.0, 6.0, 7.0};
        double[] out = {9.0, 9.0, 9.0};

        assertThrows(IllegalArgumentException.class, () -> NumjaMath.add(a, b, out));
        assertArrayEquals(new double[] {9.0, 9.0, 9.0}, out, 0.0);

        assertThrows(IllegalArgumentException.class, () -> NumjaMath.add(a, b, null));
        assertThrows(IllegalArgumentException.class, () -> NumjaMath.sqrt(a, null));

        double[] mismatch = {1.0, 2.0, 3.0};
        assertThrows(IllegalArgumentException.class, () -> NumjaMath.add(a, mismatch, a.clone()));
    }
}
