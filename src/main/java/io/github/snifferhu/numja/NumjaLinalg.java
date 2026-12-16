package io.github.snifferhu.numja;

import java.util.Arrays;

/**
 * Linear algebra decompositions: LU, QR, Cholesky.
 *
 * <p>Pure Java scalar implementation (route 6A per D-NUMJA-20261215-01).
 * Aligned with numpy.linalg.lu, qr, cholesky.</p>
 *
 * <p><b>Scope (T-NUMJA-20261215-02):</b>
 * <ul>
 *   <li>LU decomposition with partial pivoting</li>
 *   <li>QR decomposition via Householder reflections</li>
 *   <li>Cholesky decomposition for symmetric positive definite matrices</li>
 *   <li>fp64 only (fp32 deferred)</li>
 *   <li>No SVD/eigenvalue/lstsq/pinv (out of scope)</li>
 * </ul>
 */
public final class NumjaLinalg {

    private NumjaLinalg() {
    }

    // ==================== LU Decomposition ====================

    /**
     * LU decomposition with partial pivoting: A = P × L × U.
     *
     * <p>Uses Doolittle LU decomposition with partial pivoting.
     * Returns packed form: L (unit diagonal) and U stored in one matrix,
     * plus permutation index array.</p>
     *
     * @param a input matrix (m×n, row-major, will be modified)
     * @param m number of rows
     * @param n number of columns
     * @return LUResult containing L, U, and permutation
     * @throws IllegalArgumentException if matrix is singular
     */
    public static LUResult lu(double[] a, int m, int n) {
        if (a.length != m * n) {
            throw new IllegalArgumentException("Array size mismatch");
        }

        double[] lu = Arrays.copyOf(a, a.length);
        int[] perm = new int[m];
        for (int i = 0; i < m; i++) perm[i] = i;

        int minMN = Math.min(m, n);

        for (int k = 0; k < minMN; k++) {
            // Find pivot
            int maxRow = k;
            double maxVal = Math.abs(lu[k * n + k]);
            for (int i = k + 1; i < m; i++) {
                double val = Math.abs(lu[i * n + k]);
                if (val > maxVal) {
                    maxVal = val;
                    maxRow = i;
                }
            }

            if (maxVal < 1e-15) {
                throw new IllegalArgumentException("Matrix is singular or nearly singular");
            }

            // Swap rows
            if (maxRow != k) {
                for (int j = 0; j < n; j++) {
                    double tmp = lu[k * n + j];
                    lu[k * n + j] = lu[maxRow * n + j];
                    lu[maxRow * n + j] = tmp;
                }
                int tmp = perm[k];
                perm[k] = perm[maxRow];
                perm[maxRow] = tmp;
            }

            // Elimination
            double pivot = lu[k * n + k];
            for (int i = k + 1; i < m; i++) {
                double factor = lu[i * n + k] / pivot;
                lu[i * n + k] = factor; // Store L factor
                for (int j = k + 1; j < n; j++) {
                    lu[i * n + j] -= factor * lu[k * n + j];
                }
            }
        }

        return new LUResult(lu, perm, m, n);
    }

    /**
     * Result of LU decomposition.
     */
    public static final class LUResult {
        private final double[] luData; // Packed L (unit diag) and U
        private final int[] perm;      // Row permutation
        private final int rows;
        private final int cols;

        LUResult(double[] luData, int[] perm, int rows, int cols) {
            this.luData = luData;
            this.perm = perm;
            this.rows = rows;
            this.cols = cols;
        }

        /** Get L matrix (unit lower triangular). */
        public double[] getL() {
            double[] l = new double[rows * cols];
            for (int i = 0; i < rows; i++) {
                for (int j = 0; j < Math.min(i + 1, cols); j++) {
                    if (i == j) {
                        l[i * cols + j] = 1.0;
                    } else if (j < i) {
                        l[i * cols + j] = luData[i * cols + j];
                    }
                }
            }
            return l;
        }

        /** Get U matrix (upper triangular). */
        public double[] getU() {
            double[] u = new double[rows * cols];
            for (int i = 0; i < rows; i++) {
                for (int j = i; j < cols; j++) {
                    u[i * cols + j] = luData[i * cols + j];
                }
            }
            return u;
        }

        /** Get permutation array. */
        public int[] getPerm() {
            return Arrays.copyOf(perm, perm.length);
        }

        public int rows() { return rows; }
        public int cols() { return cols; }
    }

    // ==================== QR Decomposition ====================

    /**
     * QR decomposition via Householder reflections: A = Q × R.
     *
     * <p>Q is orthogonal (m×m), R is upper triangular (m×n).</p>
     *
     * @param a input matrix (m×n, row-major)
     * @param m number of rows
     * @param n number of columns
     * @return QRResult containing Q and R
     */
    public static QRResult qr(double[] a, int m, int n) {
        if (a.length != m * n) {
            throw new IllegalArgumentException("Array size mismatch");
        }

        double[] r = Arrays.copyOf(a, a.length);
        double[] q = new double[m * m];
        // Initialize Q as identity
        for (int i = 0; i < m; i++) q[i * m + i] = 1.0;

        int minMN = Math.min(m, n);

        for (int k = 0; k < minMN; k++) {
            // Compute Householder reflection
            double norm = 0;
            for (int i = k; i < m; i++) {
                norm += r[i * n + k] * r[i * n + k];
            }
            norm = Math.sqrt(norm);

            if (norm < 1e-15) continue;

            double alpha = r[k * n + k] > 0 ? -norm : norm;
            double[] v = new double[m];
            for (int i = k; i < m; i++) {
                v[i] = r[i * n + k];
            }
            v[k] -= alpha;

            double vNorm = 0;
            for (int i = k; i < m; i++) {
                vNorm += v[i] * v[i];
            }
            if (vNorm < 1e-30) continue;

            // Apply reflection to R
            for (int j = k; j < n; j++) {
                double dot = 0;
                for (int i = k; i < m; i++) {
                    dot += v[i] * r[i * n + j];
                }
                double factor = 2.0 * dot / vNorm;
                for (int i = k; i < m; i++) {
                    r[i * n + j] -= factor * v[i];
                }
            }

            // Apply reflection to Q
            for (int i = 0; i < m; i++) {
                double dot = 0;
                for (int j = k; j < m; j++) {
                    dot += q[i * m + j] * v[j];
                }
                double factor = 2.0 * dot / vNorm;
                for (int j = k; j < m; j++) {
                    q[i * m + j] -= factor * v[j];
                }
            }
        }

        return new QRResult(q, r, m, n);
    }

    /**
     * Result of QR decomposition.
     */
    public static final class QRResult {
        private final double[] qData;
        private final double[] rData;
        private final int m;
        private final int n;

        QRResult(double[] qData, double[] rData, int m, int n) {
            this.qData = qData;
            this.rData = rData;
            this.m = m;
            this.n = n;
        }

        /** Get Q matrix (m×m orthogonal). */
        public double[] getQ() {
            return Arrays.copyOf(qData, qData.length);
        }

        /** Get R matrix (m×n upper triangular). */
        public double[] getR() {
            return Arrays.copyOf(rData, rData.length);
        }

        public int rows() { return m; }
        public int cols() { return n; }
    }

    // ==================== Cholesky Decomposition ====================

    /**
     * Cholesky decomposition: A = L × L^T for symmetric positive definite A.
     *
     * <p>Returns lower triangular L.</p>
     *
     * @param a input symmetric positive definite matrix (n×n, row-major)
     * @param n dimension
     * @return L matrix (lower triangular, n×n)
     * @throws IllegalArgumentException if matrix is not positive definite
     */
    public static double[] cholesky(double[] a, int n) {
        if (a.length != n * n) {
            throw new IllegalArgumentException("Array size mismatch");
        }

        double[] l = new double[n * n];

        for (int i = 0; i < n; i++) {
            for (int j = 0; j <= i; j++) {
                double sum = a[i * n + j];
                for (int k = 0; k < j; k++) {
                    sum -= l[i * n + k] * l[j * n + k];
                }

                if (i == j) {
                    if (sum <= 0) {
                        throw new IllegalArgumentException(
                                "Matrix is not positive definite at index (" + i + "," + j + ")");
                    }
                    l[i * n + j] = Math.sqrt(sum);
                } else {
                    l[i * n + j] = sum / l[j * n + j];
                }
            }
        }

        return l;
    }

    // ==================== fp32 (float) Decompositions ====================

    /**
     * LU decomposition with partial pivoting (fp32): A = P × L × U.
     * Mirrors the fp64 lu(double[],int,int) at float precision.
     *
     * @param a input matrix (m×n, row-major, will be modified)
     * @param m number of rows
     * @param n number of columns
     * @return LUResultF containing L, U, and permutation
     * @throws IllegalArgumentException if matrix is singular
     */
    public static LUResultF lu(float[] a, int m, int n) {
        if (a.length != m * n) {
            throw new IllegalArgumentException("Array size mismatch");
        }

        float[] lu = Arrays.copyOf(a, a.length);
        int[] perm = new int[m];
        for (int i = 0; i < m; i++) perm[i] = i;

        int minMN = Math.min(m, n);

        for (int k = 0; k < minMN; k++) {
            int maxRow = k;
            float maxVal = Math.abs(lu[k * n + k]);
            for (int i = k + 1; i < m; i++) {
                float val = Math.abs(lu[i * n + k]);
                if (val > maxVal) {
                    maxVal = val;
                    maxRow = i;
                }
            }

            if (maxVal < 1e-6f) {
                throw new IllegalArgumentException("Matrix is singular or nearly singular");
            }

            if (maxRow != k) {
                for (int j = 0; j < n; j++) {
                    float tmp = lu[k * n + j];
                    lu[k * n + j] = lu[maxRow * n + j];
                    lu[maxRow * n + j] = tmp;
                }
                int tmp = perm[k];
                perm[k] = perm[maxRow];
                perm[maxRow] = tmp;
            }

            float pivot = lu[k * n + k];
            for (int i = k + 1; i < m; i++) {
                float factor = lu[i * n + k] / pivot;
                lu[i * n + k] = factor;
                for (int j = k + 1; j < n; j++) {
                    lu[i * n + j] -= factor * lu[k * n + j];
                }
            }
        }

        return new LUResultF(lu, perm, m, n);
    }

    /** Result of fp32 LU decomposition. */
    public static final class LUResultF {
        private final float[] luData;
        private final int[] perm;
        private final int rows;
        private final int cols;

        LUResultF(float[] luData, int[] perm, int rows, int cols) {
            this.luData = luData;
            this.perm = perm;
            this.rows = rows;
            this.cols = cols;
        }

        /** Get L matrix (unit lower triangular). */
        public float[] getL() {
            float[] l = new float[rows * cols];
            for (int i = 0; i < rows; i++) {
                for (int j = 0; j < Math.min(i + 1, cols); j++) {
                    if (i == j) {
                        l[i * cols + j] = 1.0f;
                    } else if (j < i) {
                        l[i * cols + j] = luData[i * cols + j];
                    }
                }
            }
            return l;
        }

        /** Get U matrix (upper triangular). */
        public float[] getU() {
            float[] u = new float[rows * cols];
            for (int i = 0; i < rows; i++) {
                for (int j = i; j < cols; j++) {
                    u[i * cols + j] = luData[i * cols + j];
                }
            }
            return u;
        }

        /** Get permutation array. */
        public int[] getPerm() {
            return Arrays.copyOf(perm, perm.length);
        }

        public int rows() { return rows; }
        public int cols() { return cols; }
    }

    // ==================== fp32 QR ====================

    /**
     * QR decomposition via Householder reflections (fp32): A = Q × R.
     * Mirrors the fp64 qr(double[],int,int) at float precision.
     *
     * @param a input matrix (m×n, row-major)
     * @param m number of rows
     * @param n number of columns
     * @return QRResultF containing Q and R
     */
    public static QRResultF qr(float[] a, int m, int n) {
        if (a.length != m * n) {
            throw new IllegalArgumentException("Array size mismatch");
        }

        float[] r = Arrays.copyOf(a, a.length);
        float[] q = new float[m * m];
        for (int i = 0; i < m; i++) q[i * m + i] = 1.0f;

        int minMN = Math.min(m, n);

        for (int k = 0; k < minMN; k++) {
            float norm = 0;
            for (int i = k; i < m; i++) {
                norm += r[i * n + k] * r[i * n + k];
            }
            norm = (float) Math.sqrt(norm);

            if (norm < 1e-6f) continue;

            float alpha = r[k * n + k] > 0 ? -norm : norm;
            float[] v = new float[m];
            for (int i = k; i < m; i++) {
                v[i] = r[i * n + k];
            }
            v[k] -= alpha;

            float vNorm = 0;
            for (int i = k; i < m; i++) {
                vNorm += v[i] * v[i];
            }
            if (vNorm < 1e-12f) continue;

            for (int j = k; j < n; j++) {
                float dot = 0;
                for (int i = k; i < m; i++) {
                    dot += v[i] * r[i * n + j];
                }
                float factor = 2.0f * dot / vNorm;
                for (int i = k; i < m; i++) {
                    r[i * n + j] -= factor * v[i];
                }
            }

            for (int i = 0; i < m; i++) {
                float dot = 0;
                for (int j = k; j < m; j++) {
                    dot += q[i * m + j] * v[j];
                }
                float factor = 2.0f * dot / vNorm;
                for (int j = k; j < m; j++) {
                    q[i * m + j] -= factor * v[j];
                }
            }
        }

        return new QRResultF(q, r, m, n);
    }

    /** Result of fp32 QR decomposition. */
    public static final class QRResultF {
        private final float[] qData;
        private final float[] rData;
        private final int m;
        private final int n;

        QRResultF(float[] qData, float[] rData, int m, int n) {
            this.qData = qData;
            this.rData = rData;
            this.m = m;
            this.n = n;
        }

        /** Get Q matrix (m×m orthogonal). */
        public float[] getQ() {
            return Arrays.copyOf(qData, qData.length);
        }

        /** Get R matrix (m×n upper triangular). */
        public float[] getR() {
            return Arrays.copyOf(rData, rData.length);
        }

        public int rows() { return m; }
        public int cols() { return n; }
    }

    // ==================== fp32 Cholesky ====================

    /**
     * Cholesky decomposition (fp32): A = L × L^T for symmetric positive definite A.
     * Mirrors the fp64 cholesky(double[],int) at float precision.
     *
     * @param a input symmetric positive definite matrix (n×n, row-major)
     * @param n dimension
     * @return L matrix (lower triangular, n×n, float)
     * @throws IllegalArgumentException if matrix is not positive definite
     */
    public static float[] cholesky(float[] a, int n) {
        if (a.length != n * n) {
            throw new IllegalArgumentException("Array size mismatch");
        }

        float[] l = new float[n * n];

        for (int i = 0; i < n; i++) {
            for (int j = 0; j <= i; j++) {
                float sum = a[i * n + j];
                for (int k = 0; k < j; k++) {
                    sum -= l[i * n + k] * l[j * n + k];
                }

                if (i == j) {
                    if (sum <= 0) {
                        throw new IllegalArgumentException(
                                "Matrix is not positive definite at index (" + i + "," + j + ")");
                    }
                    l[i * n + j] = (float) Math.sqrt(sum);
                } else {
                    l[i * n + j] = sum / l[j * n + j];
                }
            }
        }

        return l;
    }
}
