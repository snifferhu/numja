package io.github.snifferhu.numja;

import io.github.snifferhu.numja.internal.FfmOpenBlas;
import org.junit.jupiter.api.Test;

import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for SVD routes A (Jacobi), B (FFM LAPACK) and C (hybrid).
 * Verification: reconstruction, orthogonality, singular-value ordering.
 */
class NumjaLinalgSvdTest {

    private static final double TOL64 = 1e-10;
    private static final float TOL32 = 1e-5f;

    // ---- fp64 ----

    @Test
    void testJacobiSquare64() {
        int m = 5, n = 5;
        double[] a = randomMatrix(m, n, 11);
        NumjaLinalg.SVDResult r = NumjaLinalg.svdJacobi(a, m, n, false);
        assertReconstruction(a, r, TOL64);
        assertOrthonormal(r.getU(), m, r.uCols(), TOL64);
        assertOrthonormalRows(r.getVt(), r.vtRows(), n, TOL64);
        assertDescending(r.getS());
    }

    @Test
    void testJacobiRect64() {
        // tall and wide
        double[] tall = randomMatrix(6, 4, 21);
        NumjaLinalg.SVDResult rt = NumjaLinalg.svdJacobi(tall, 6, 4, false);
        assertReconstruction(tall, rt, TOL64);
        assertOrthonormal(rt.getU(), 6, rt.uCols(), TOL64);
        assertOrthonormalRows(rt.getVt(), rt.vtRows(), 4, TOL64);

        double[] wide = randomMatrix(4, 6, 22);
        NumjaLinalg.SVDResult rw = NumjaLinalg.svdJacobi(wide, 4, 6, false);
        assertReconstruction(wide, rw, TOL64);
        assertOrthonormal(rw.getU(), 4, rw.uCols(), TOL64);
        assertOrthonormalRows(rw.getVt(), rw.vtRows(), 6, TOL64);
    }

    @Test
    void testJacobiFull64() {
        int m = 6, n = 4;
        double[] a = randomMatrix(m, n, 31);
        NumjaLinalg.SVDResult r = NumjaLinalg.svdJacobi(a, m, n, true);
        assertEquals(m * m, r.getU().length, "full U should be m x m");
        assertEquals(n * n, r.getVt().length, "full Vt should be n x n");
        assertReconstruction(a, r, TOL64);
        assertOrthonormal(r.getU(), m, m, TOL64);
        assertOrthonormalRows(r.getVt(), n, n, TOL64);
    }

    @Test
    void testLapack64() {
        if (!FfmOpenBlas.isLapackAvailable()) {
            System.out.println("LAPACK not available, skipping: " + FfmOpenBlas.getUnavailableReason());
            return;
        }
        int m = 6, n = 4;
        double[] a = randomMatrix(m, n, 41);
        NumjaLinalg.SVDResult r = NumjaLinalg.svdLapack(a, m, n, false);
        assertReconstruction(a, r, TOL64);
        assertOrthonormal(r.getU(), m, r.uCols(), TOL64);
        assertOrthonormalRows(r.getVt(), r.vtRows(), n, TOL64);
        assertDescending(r.getS());
    }

    @Test
    void testHybrid64() {
        int m = 70, n = 70;
        double[] a = randomMatrix(m, n, 51);
        NumjaLinalg.SVDResult r = NumjaLinalg.svdHybrid(a, m, n, false);
        assertReconstruction(a, r, TOL64);
        assertOrthonormal(r.getU(), m, r.uCols(), TOL64);
        assertOrthonormalRows(r.getVt(), r.vtRows(), n, TOL64);
    }

    @Test
    void testJacobiAndLapackAgreeOnSingularValues64() {
        if (!FfmOpenBlas.isLapackAvailable()) {
            return;
        }
        int m = 8, n = 5;
        double[] a = randomMatrix(m, n, 61);
        NumjaLinalg.SVDResult rj = NumjaLinalg.svdJacobi(a, m, n, false);
        NumjaLinalg.SVDResult rl = NumjaLinalg.svdLapack(a, m, n, false);
        for (int i = 0; i < rj.getS().length; i++) {
            assertEquals(rj.getS()[i], rl.getS()[i], 1e-10, "singular value " + i);
        }
    }

    // ---- fp32 ----

    @Test
    void testJacobi32() {
        int m = 5, n = 5;
        float[] a = randomMatrixF32(m, n, 71);
        NumjaLinalg.SVDResultF r = NumjaLinalg.svdJacobi(a, m, n, false);
        assertReconstructionF32(a, r, TOL32);
        assertOrthonormalF32(r.getU(), m, r.uCols(), TOL32);
        assertOrthonormalRowsF32(r.getVt(), r.vtRows(), n, TOL32);
    }

    @Test
    void testLapack32() {
        if (!FfmOpenBlas.isLapackAvailable()) {
            return;
        }
        int m = 6, n = 4;
        float[] a = randomMatrixF32(m, n, 81);
        NumjaLinalg.SVDResultF r = NumjaLinalg.svdLapack(a, m, n, false);
        assertReconstructionF32(a, r, TOL32);
        assertOrthonormalF32(r.getU(), m, r.uCols(), TOL32);
        assertOrthonormalRowsF32(r.getVt(), r.vtRows(), n, TOL32);
    }

    // ---- helpers ----

    private static double[] randomMatrix(int m, int n, long seed) {
        Random rng = new Random(seed);
        double[] a = new double[m * n];
        for (int i = 0; i < a.length; i++) {
            a[i] = rng.nextGaussian();
        }
        return a;
    }

    private static float[] randomMatrixF32(int m, int n, long seed) {
        Random rng = new Random(seed);
        float[] a = new float[m * n];
        for (int i = 0; i < a.length; i++) {
            a[i] = (float) rng.nextGaussian();
        }
        return a;
    }

    private static void assertReconstruction(double[] a, NumjaLinalg.SVDResult r, double tol) {
        int m = r.rows(), n = r.cols();
        int k = Math.min(m, n);
        double[] u = r.getU();
        double[] s = r.getS();
        double[] vt = r.getVt();
        int uCols = r.uCols();
        double maxErr = 0;
        for (int i = 0; i < m; i++) {
            for (int j = 0; j < n; j++) {
                double sum = 0;
                for (int t = 0; t < k; t++) {
                    sum += u[i * uCols + t] * s[t] * vt[t * n + j];
                }
                maxErr = Math.max(maxErr, Math.abs(sum - a[i * n + j]));
            }
        }
        assertTrue(maxErr < tol, "SVD reconstruction error: " + maxErr);
    }

    private static void assertReconstructionF32(float[] a, NumjaLinalg.SVDResultF r, float tol) {
        int m = r.rows(), n = r.cols();
        int k = Math.min(m, n);
        float[] u = r.getU();
        float[] s = r.getS();
        float[] vt = r.getVt();
        int uCols = r.uCols();
        float maxErr = 0;
        for (int i = 0; i < m; i++) {
            for (int j = 0; j < n; j++) {
                float sum = 0;
                for (int t = 0; t < k; t++) {
                    sum += u[i * uCols + t] * s[t] * vt[t * n + j];
                }
                maxErr = Math.max(maxErr, Math.abs(sum - a[i * n + j]));
            }
        }
        assertTrue(maxErr < tol, "SVD fp32 reconstruction error: " + maxErr);
    }

    private static void assertOrthonormal(double[] u, int rows, int cols, double tol) {
        for (int i = 0; i < cols; i++) {
            for (int j = 0; j < cols; j++) {
                double dot = 0;
                for (int r = 0; r < rows; r++) {
                    dot += u[r * cols + i] * u[r * cols + j];
                }
                double expected = (i == j) ? 1.0 : 0.0;
                assertTrue(Math.abs(dot - expected) < tol, "U orthogonality (" + i + "," + j + "): " + dot);
            }
        }
    }

    private static void assertOrthonormalRows(double[] vt, int rows, int cols, double tol) {
        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < rows; j++) {
                double dot = 0;
                for (int c = 0; c < cols; c++) {
                    dot += vt[i * cols + c] * vt[j * cols + c];
                }
                double expected = (i == j) ? 1.0 : 0.0;
                assertTrue(Math.abs(dot - expected) < tol, "Vt orthogonality (" + i + "," + j + "): " + dot);
            }
        }
    }

    private static void assertOrthonormalF32(float[] u, int rows, int cols, float tol) {
        for (int i = 0; i < cols; i++) {
            for (int j = 0; j < cols; j++) {
                float dot = 0;
                for (int r = 0; r < rows; r++) {
                    dot += u[r * cols + i] * u[r * cols + j];
                }
                float expected = (i == j) ? 1.0f : 0.0f;
                assertTrue(Math.abs(dot - expected) < tol, "U fp32 orthogonality (" + i + "," + j + "): " + dot);
            }
        }
    }

    private static void assertOrthonormalRowsF32(float[] vt, int rows, int cols, float tol) {
        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < rows; j++) {
                float dot = 0;
                for (int c = 0; c < cols; c++) {
                    dot += vt[i * cols + c] * vt[j * cols + c];
                }
                float expected = (i == j) ? 1.0f : 0.0f;
                assertTrue(Math.abs(dot - expected) < tol, "Vt fp32 orthogonality (" + i + "," + j + "): " + dot);
            }
        }
    }

    private static void assertDescending(double[] s) {
        for (int i = 1; i < s.length; i++) {
            assertTrue(s[i - 1] >= s[i] - 1e-12, "S not descending at " + i);
        }
    }
}
