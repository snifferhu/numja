package io.github.snifferhu.numja;

import org.junit.jupiter.api.Test;
import java.util.Arrays;
import java.util.Random;
import static org.junit.jupiter.api.Assertions.*;

class NumjaLinalgTest {

    private static final double TOL = 1e-10;

    @Test
    void testLUReconstruction() {
        // Test: A = P × L × U (100×100 per R-NUMJA-20261215-01 §3 signal 1)
        int n = 100;
        double[] a = randomMatrix(n, n, 42);
        NumjaLinalg.LUResult lu = NumjaLinalg.lu(Arrays.copyOf(a, a.length), n, n);
        
        double[] l = lu.getL();
        double[] u = lu.getU();
        int[] perm = lu.getPerm();
        
        // Reconstruct P × L × U
        double[] plu = matmul(l, u, n, n, n);
        double[] reconstructed = new double[n * n];
        for (int i = 0; i < n; i++) {
            for (int j = 0; j < n; j++) {
                reconstructed[perm[i] * n + j] = plu[i * n + j];
            }
        }
        
        // Compare with original
        double maxErr = 0;
        for (int i = 0; i < n * n; i++) {
            maxErr = Math.max(maxErr, Math.abs(reconstructed[i] - a[i]));
        }
        assertTrue(maxErr < TOL, "LU reconstruction error: " + maxErr);
    }

    @Test
    void testQRReconstruction() {
        // Test: A = Q × R
        int m = 40, n = 30;
        double[] a = randomMatrix(m, n, 123);
        NumjaLinalg.QRResult qr = NumjaLinalg.qr(Arrays.copyOf(a, a.length), m, n);
        
        double[] q = qr.getQ();
        double[] r = qr.getR();
        
        // Reconstruct Q × R
        double[] qrResult = matmul(q, r, m, m, n);
        
        // Compare with original
        double maxErr = 0;
        for (int i = 0; i < m * n; i++) {
            maxErr = Math.max(maxErr, Math.abs(qrResult[i] - a[i]));
        }
        assertTrue(maxErr < TOL, "QR reconstruction error: " + maxErr);
        
        // Verify Q is orthogonal: Q^T × Q = I
        double[] qt = transpose(q, m, m);
        double[] qtq = matmul(qt, q, m, m, m);
        for (int i = 0; i < m; i++) {
            for (int j = 0; j < m; j++) {
                double expected = (i == j) ? 1.0 : 0.0;
                double err = Math.abs(qtq[i * m + j] - expected);
                assertTrue(err < TOL, "Q orthogonality error at (" + i + "," + j + "): " + err);
            }
        }
    }

    @Test
    void testCholeskyReconstruction() {
        // Test: A = L × L^T for symmetric positive definite
        int n = 40;
        double[] a = symmetricPositiveDefinite(n, 456);
        double[] l = NumjaLinalg.cholesky(a, n);
        
        // Reconstruct L × L^T
        double[] lt = transpose(l, n, n);
        double[] reconstructed = matmul(l, lt, n, n, n);
        
        // Compare with original
        double maxErr = 0;
        for (int i = 0; i < n * n; i++) {
            maxErr = Math.max(maxErr, Math.abs(reconstructed[i] - a[i]));
        }
        assertTrue(maxErr < TOL, "Cholesky reconstruction error: " + maxErr);
    }

    @Test
    void testCholeskyNonPositiveDefinite() {
        // Non-positive definite matrix should throw
        int n = 3;
        double[] a = {1, 2, 3, 2, 1, 4, 3, 4, 1}; // Not positive definite
        assertThrows(IllegalArgumentException.class, () -> NumjaLinalg.cholesky(a, n));
    }

    @Test
    void testLUSingular() {
        // Singular matrix should throw
        int n = 3;
        double[] a = {1, 2, 3, 2, 4, 6, 3, 6, 9}; // Singular (rank 2)
        assertThrows(IllegalArgumentException.class, () -> NumjaLinalg.lu(a, n, n));
    }

    @Test
    void testPerformance100x100() {
        int n = 100;
        double[] a = randomMatrix(n, n, 789);
        
        // Warmup
        for (int i = 0; i < 3; i++) NumjaLinalg.lu(Arrays.copyOf(a, a.length), n, n);
        
        long start = System.nanoTime();
        for (int i = 0; i < 5; i++) NumjaLinalg.lu(Arrays.copyOf(a, a.length), n, n);
        long ns = System.nanoTime() - start;
        double ms = ns / 5 / 1_000_000.0;
        System.out.printf("LU 100x100: %.3f ms%n", ms);
        assertTrue(ms < 100, "LU 100x100 should be < 100ms, got " + ms);
    }

    // Helper methods
    private static double[] randomMatrix(int m, int n, long seed) {
        Random rng = new Random(seed);
        double[] a = new double[m * n];
        for (int i = 0; i < a.length; i++) a[i] = rng.nextGaussian();
        return a;
    }

    private static double[] symmetricPositiveDefinite(int n, long seed) {
        Random rng = new Random(seed);
        double[] a = new double[n * n];
        // Generate random matrix and compute A = B × B^T + nI for positive definiteness
        double[] b = new double[n * n];
        for (int i = 0; i < b.length; i++) b[i] = rng.nextGaussian();
        
        for (int i = 0; i < n; i++) {
            for (int j = 0; j < n; j++) {
                double sum = 0;
                for (int k = 0; k < n; k++) {
                    sum += b[i * n + k] * b[j * n + k];
                }
                a[i * n + j] = sum;
            }
            a[i * n + i] += n; // Add n to diagonal for positive definiteness
        }
        return a;
    }

    private static double[] matmul(double[] a, double[] b, int m, int k, int n) {
        double[] c = new double[m * n];
        for (int i = 0; i < m; i++) {
            for (int p = 0; p < k; p++) {
                double aip = a[i * k + p];
                for (int j = 0; j < n; j++) {
                    c[i * n + j] += aip * b[p * n + j];
                }
            }
        }
        return c;
    }

    private static double[] transpose(double[] a, int m, int n) {
        double[] t = new double[m * n];
        for (int i = 0; i < m; i++) {
            for (int j = 0; j < n; j++) {
                t[j * m + i] = a[i * n + j];
            }
        }
        return t;
    }

    // ==================== fp32 (float) tests ====================

    private static final float TOL_F32 = 1e-5f;

    @Test
    void testLUReconstructionF32() {
        int n = 50;
        float[] a = randomMatrixF32(n, n, 42);
        NumjaLinalg.LUResultF lu = NumjaLinalg.lu(Arrays.copyOf(a, a.length), n, n);

        float[] l = lu.getL();
        float[] u = lu.getU();
        int[] perm = lu.getPerm();

        float[] plu = matmulF32(l, u, n, n, n);
        float[] reconstructed = new float[n * n];
        for (int i = 0; i < n; i++) {
            for (int j = 0; j < n; j++) {
                reconstructed[perm[i] * n + j] = plu[i * n + j];
            }
        }

        float maxErr = 0;
        for (int i = 0; i < n * n; i++) {
            maxErr = Math.max(maxErr, Math.abs(reconstructed[i] - a[i]));
        }
        assertTrue(maxErr < TOL_F32, "LU fp32 reconstruction error: " + maxErr);
    }

    @Test
    void testQRReconstructionF32() {
        int m = 40, n = 30;
        float[] a = randomMatrixF32(m, n, 123);
        NumjaLinalg.QRResultF qr = NumjaLinalg.qr(Arrays.copyOf(a, a.length), m, n);

        float[] q = qr.getQ();
        float[] r = qr.getR();

        float[] qrResult = matmulF32(q, r, m, m, n);

        float maxErr = 0;
        for (int i = 0; i < m * n; i++) {
            maxErr = Math.max(maxErr, Math.abs(qrResult[i] - a[i]));
        }
        assertTrue(maxErr < TOL_F32, "QR fp32 reconstruction error: " + maxErr);

        float[] qt = transposeF32(q, m, m);
        float[] qtq = matmulF32(qt, q, m, m, m);
        for (int i = 0; i < m; i++) {
            for (int j = 0; j < m; j++) {
                float expected = (i == j) ? 1.0f : 0.0f;
                float err = Math.abs(qtq[i * m + j] - expected);
                assertTrue(err < TOL_F32, "Q fp32 orthogonality error at (" + i + "," + j + "): " + err);
            }
        }
    }

    @Test
    void testCholeskyReconstructionF32() {
        int n = 40;
        float[] a = symmetricPositiveDefiniteF32(n, 456);
        float[] l = NumjaLinalg.cholesky(a, n);

        float[] lt = transposeF32(l, n, n);
        float[] reconstructed = matmulF32(l, lt, n, n, n);

        float maxErr = 0;
        for (int i = 0; i < n * n; i++) {
            maxErr = Math.max(maxErr, Math.abs(reconstructed[i] - a[i]));
        }
        assertTrue(maxErr < TOL_F32, "Cholesky fp32 reconstruction error: " + maxErr);
    }

    @Test
    void testLUSingularF32() {
        int n = 3;
        float[] a = {1, 2, 3, 2, 4, 6, 3, 6, 9};
        assertThrows(IllegalArgumentException.class, () -> NumjaLinalg.lu(a, n, n));
    }

    @Test
    void testCholeskyNonPositiveDefiniteF32() {
        int n = 3;
        float[] a = {1, 2, 3, 2, 1, 4, 3, 4, 1};
        assertThrows(IllegalArgumentException.class, () -> NumjaLinalg.cholesky(a, n));
    }

    // ==================== fp32 helpers ====================

    private static float[] randomMatrixF32(int m, int n, long seed) {
        Random rng = new Random(seed);
        float[] a = new float[m * n];
        for (int i = 0; i < a.length; i++) a[i] = (float) rng.nextGaussian();
        return a;
    }

    private static float[] symmetricPositiveDefiniteF32(int n, long seed) {
        Random rng = new Random(seed);
        float[] a = new float[n * n];
        float[] b = new float[n * n];
        for (int i = 0; i < b.length; i++) b[i] = (float) rng.nextGaussian();

        for (int i = 0; i < n; i++) {
            for (int j = 0; j < n; j++) {
                float sum = 0;
                for (int k = 0; k < n; k++) {
                    sum += b[i * n + k] * b[j * n + k];
                }
                a[i * n + j] = sum;
            }
            a[i * n + i] += n;
        }
        // Normalize so entries are O(1): fp32 absolute tolerance 1e-5 is only
        // meaningful for O(1)-scaled matrices (fp32 has ~7 decimal digits).
        float maxAbs = 0;
        for (int i = 0; i < a.length; i++) maxAbs = Math.max(maxAbs, Math.abs(a[i]));
        float inv = 1.0f / maxAbs;
        for (int i = 0; i < a.length; i++) a[i] *= inv;
        return a;
    }

    private static float[] matmulF32(float[] a, float[] b, int m, int k, int n) {
        float[] c = new float[m * n];
        for (int i = 0; i < m; i++) {
            for (int p = 0; p < k; p++) {
                float aip = a[i * k + p];
                for (int j = 0; j < n; j++) {
                    c[i * n + j] += aip * b[p * n + j];
                }
            }
        }
        return c;
    }

    private static float[] transposeF32(float[] a, int m, int n) {
        float[] t = new float[m * n];
        for (int i = 0; i < m; i++) {
            for (int j = 0; j < n; j++) {
                t[j * m + i] = a[i * n + j];
            }
        }
        return t;
    }
}
