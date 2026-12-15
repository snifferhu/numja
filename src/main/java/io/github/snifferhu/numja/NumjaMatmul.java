package io.github.snifferhu.numja;

import io.github.snifferhu.numja.internal.FfmCublas;
import io.github.snifferhu.numja.internal.FfmOpenBlas;

/**
 * Public entry point for matrix multiplication operations.
 *
 * <p>This class provides a high-level API for matrix multiply that automatically
 * selects the best available backend (GPU via cuBLAS if available, otherwise
 * falls back to a scalar implementation).</p>
 *
 * <p><b>Backend selection:</b>
 * <ul>
 *   <li>If cuBLAS is available and {@code useGpu=true}, uses GPU via FFM downcall</li>
 *   <li>Otherwise, uses a scalar triple-loop implementation (CPU only)</li>
 * </ul>
 *
 * <p><b>Row-major convention:</b> All matrices are stored in row-major order:
 * <ul>
 *   <li>A: m×k matrix as float[m*k], element A[i][j] at index i*k + j</li>
 *   <li>B: k×n matrix as float[k*n], element B[i][j] at index i*n + j</li>
 *   <li>C: m×n matrix as float[m*n], element C[i][j] at index i*n + j</li>
 * </ul>
 *
 * @see FfmCublas
 */
public final class NumjaMatmul {

    private NumjaMatmul() {
    }

    /**
     * Performs matrix multiplication: C = A × B.
     *
     * <p>Automatically selects GPU (cuBLAS) if available and enabled,
     * otherwise falls back to scalar CPU implementation.</p>
     *
     * @param a m×k matrix in row-major order
     * @param b k×n matrix in row-major order
     * @param c m×n output matrix in row-major order (pre-allocated)
     * @param m number of rows in A and C
     * @param k number of columns in A and rows in B
     * @param n number of columns in B and C
     * @param useGpu if true, attempt to use GPU via cuBLAS; if false, use CPU
     * @return true if GPU was used, false if CPU fallback was used
     * @throws IllegalArgumentException if array sizes don't match dimensions
     * @throws IllegalStateException if GPU requested but cuBLAS unavailable
     */
    public static boolean sgemm(float[] a, float[] b, float[] c, int m, int k, int n, boolean useGpu) {
        validateDimensions(a, b, c, m, k, n);

        if (useGpu) {
            if (!FfmCublas.isAvailable()) {
                String reason = FfmCublas.getUnavailableReason();
                throw new IllegalStateException(
                        "GPU requested but cuBLAS unavailable: " + reason);
            }
            FfmCublas.sgemm(a, b, c, m, k, n);
            return true;
        } else {
            sgemmScalar(a, b, c, m, k, n);
            return false;
        }
    }

    /**
     * Performs matrix multiplication: C = A × B (CPU only).
     *
     * @param a m×k matrix in row-major order
     * @param b k×n matrix in row-major order
     * @param c m×n output matrix in row-major order (pre-allocated)
     * @param m number of rows in A and C
     * @param k number of columns in A and rows in B
     * @param n number of columns in B and C
     * @throws IllegalArgumentException if array sizes don't match dimensions
     */
    public static void sgemm(float[] a, float[] b, float[] c, int m, int k, int n) {
        validateDimensions(a, b, c, m, k, n);
        // Try OpenBLAS if available, otherwise fall back to scalar
        if (FfmOpenBlas.isAvailable()) {
            FfmOpenBlas.sgemm(a, b, c, m, k, n);
        } else {
            sgemmScalar(a, b, c, m, k, n);
        }
    }

    /**
     * Scalar triple-loop matrix multiply (reference implementation).
     *
     * <p>This is the fallback path when GPU is not available or not requested.
     * It uses a cache-friendly loop order (i, k, j) for better performance
     * than the naive (i, j, k) order.</p>
     *
     * @param a m×k matrix
     * @param b k×n matrix
     * @param c m×n output
     * @param m rows in a
     * @param k cols in a / rows in b
     * @param n cols in b
     */
    private static void sgemmScalar(float[] a, float[] b, float[] c, int m, int k, int n) {
        // Zero output
        java.util.Arrays.fill(c, 0.0f);

        // Cache-friendly loop order: i, k, j
        for (int i = 0; i < m; i++) {
            int iOffset = i * k;
            int cOffset = i * n;
            for (int p = 0; p < k; p++) {
                float aik = a[iOffset + p];
                if (aik == 0.0f) continue; // Skip zero elements
                int bOffset = p * n;
                for (int j = 0; j < n; j++) {
                    c[cOffset + j] += aik * b[bOffset + j];
                }
            }
        }
    }

    /**
     * Validates that array sizes match the given dimensions.
     *
     * @param a input matrix A
     * @param b input matrix B
     * @param c output matrix C
     * @param m expected rows in A and C
     * @param k expected cols in A and rows in B
     * @param n expected cols in B and C
     * @throws IllegalArgumentException if sizes don't match
     */
    private static void validateDimensions(float[] a, float[] b, float[] c, int m, int k, int n) {
        if (m <= 0 || k <= 0 || n <= 0) {
            throw new IllegalArgumentException(
                    "Dimensions must be positive: m=" + m + ", k=" + k + ", n=" + n);
        }
        if (a.length < m * k) {
            throw new IllegalArgumentException(
                    "Array a too small: expected " + (m * k) + ", got " + a.length);
        }
        if (b.length < k * n) {
            throw new IllegalArgumentException(
                    "Array b too small: expected " + (k * n) + ", got " + b.length);
        }
        if (c.length < m * n) {
            throw new IllegalArgumentException(
                    "Array c too small: expected " + (m * n) + ", got " + c.length);
        }
    }

    /**
     * Checks if GPU acceleration is available.
     *
     * @return true if cuBLAS is available
     */
    public static boolean isGpuAvailable() {
        return FfmCublas.isAvailable();
    }

    /**
     * Returns a description of why GPU is not available, or null if available.
     *
     * @return error description or null
     */
    public static String getGpuUnavailableReason() {
        return FfmCublas.getUnavailableReason();
    }

    /**
     * Checks if OpenBLAS CPU native acceleration is available.
     *
     * @return true if OpenBLAS is available
     */
    public static boolean isOpenBlasAvailable() {
        return FfmOpenBlas.isAvailable();
    }

    /**
     * Returns a description of why OpenBLAS is not available, or null if available.
     *
     * @return error description or null
     */
    public static String getOpenBlasUnavailableReason() {
        return FfmOpenBlas.getUnavailableReason();
    }
}
