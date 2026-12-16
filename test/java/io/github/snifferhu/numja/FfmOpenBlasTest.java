package io.github.snifferhu.numja;

import io.github.snifferhu.numja.internal.FfmOpenBlas;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for FfmOpenBlas dgemm/saxpy/sdot/sscal (extended in 0766fe2).
 *
 * <p>Skips when OpenBLAS is unavailable: set {@code -Dnumja.openblas.lib=<path>}
 * (e.g. the scipy_openblas shared object) to enable them.</p>
 */
class FfmOpenBlasTest {

    private static boolean skipIfUnavailable() {
        if (!FfmOpenBlas.isAvailable()) {
            System.out.println("OpenBLAS not available, skipping: " + FfmOpenBlas.getUnavailableReason());
            return true;
        }
        return false;
    }

    @Test
    void testSaxpy() {
        if (skipIfUnavailable()) return;
        float[] x = {1, 2, 3, 4};
        float[] y = {10, 10, 10, 10};
        FfmOpenBlas.saxpy(2.0f, x, y, 4);
        // y += 2 * x
        assertArrayEquals(new float[]{12, 14, 16, 18}, y, 1e-4f);
    }

    @Test
    void testSdot() {
        if (skipIfUnavailable()) return;
        float[] x = {1, 2, 3, 4};
        float[] y = {1, 1, 1, 1};
        float d = FfmOpenBlas.sdot(x, y, 4);
        assertEquals(10.0f, d, 1e-4f);
    }

    @Test
    void testSscal() {
        if (skipIfUnavailable()) return;
        float[] x = {1, 2, 3, 4};
        FfmOpenBlas.sscal(2.0f, x, 4);
        assertArrayEquals(new float[]{2, 4, 6, 8}, x, 1e-4f);
    }

    @Test
    void testDgemm() {
        if (skipIfUnavailable()) return;
        // 2x2 * 2x2 row-major: C = A x B
        double[] a = {1, 2, 3, 4};
        double[] b = {5, 6, 7, 8};
        double[] c = new double[4];
        FfmOpenBlas.dgemm(a, b, c, 2, 2, 2);
        assertArrayEquals(new double[]{19, 22, 43, 50}, c, 1e-10);
    }
}
