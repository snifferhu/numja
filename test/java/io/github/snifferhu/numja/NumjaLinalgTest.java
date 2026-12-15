package io.github.snifferhu.numja;

import org.junit.jupiter.api.Test;
import java.util.Arrays;
import java.util.Random;
import static org.junit.jupiter.api.Assertions.*;

class NumjaLinalgTest {

    private static final double TOL = 1e-10;

    @Test
    void testLUReconstruction() {
        // Test: A = P × L × U
        int n = 50;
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
}
