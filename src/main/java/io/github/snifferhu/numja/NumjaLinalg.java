package io.github.snifferhu.numja;

import io.github.snifferhu.numja.internal.FfmOpenBlas;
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

    // ==================== SVD (route A: one-sided Jacobi) ====================

    /** Result of SVD: A = U * diag(S) * Vt (row-major). */
    public static final class SVDResult {
        private final double[] u;
        private final double[] s;
        private final double[] vt;
        private final int m;
        private final int n;

        SVDResult(double[] u, double[] s, double[] vt, int m, int n) {
            this.u = u;
            this.s = s;
            this.vt = vt;
            this.m = m;
            this.n = n;
        }

        public double[] getU() { return u; }
        public double[] getS() { return s; }
        public double[] getVt() { return vt; }
        public int rows() { return m; }
        public int cols() { return n; }
        /** Number of columns in U. */
        public int uCols() { return m == 0 ? 0 : u.length / m; }
        /** Number of rows in Vt. */
        public int vtRows() { return n == 0 ? 0 : vt.length / n; }
    }

    /** fp32 SVD result. */
    public static final class SVDResultF {
        private final float[] u;
        private final float[] s;
        private final float[] vt;
        private final int m;
        private final int n;

        SVDResultF(float[] u, float[] s, float[] vt, int m, int n) {
            this.u = u;
            this.s = s;
            this.vt = vt;
            this.m = m;
            this.n = n;
        }

        public float[] getU() { return u; }
        public float[] getS() { return s; }
        public float[] getVt() { return vt; }
        public int rows() { return m; }
        public int cols() { return n; }
        public int uCols() { return m == 0 ? 0 : u.length / m; }
        public int vtRows() { return n == 0 ? 0 : vt.length / n; }
    }

    /**
     * SVD route A: one-sided Jacobi, pure Java scalar, double precision.
     * A = U * diag(S) * Vt with S in descending order.
     */
    public static SVDResult svdJacobi(double[] a, int m, int n, boolean fullMatrices) {
        if (a.length != m * n) {
            throw new IllegalArgumentException("Array size mismatch");
        }
        int k = Math.min(m, n);
        boolean transposed = m < n;
        int rows = transposed ? n : m;
        int cols = transposed ? m : n;

        double[] b = new double[rows * cols];
        if (transposed) {
            for (int i = 0; i < m; i++) {
                for (int j = 0; j < n; j++) {
                    b[j * m + i] = a[i * n + j];
                }
            }
        } else {
            System.arraycopy(a, 0, b, 0, m * n);
        }

        double[] v = new double[cols * cols];
        for (int i = 0; i < cols; i++) {
            v[i * cols + i] = 1.0;
        }

        final double eps = 1e-15;
        final int maxSweeps = 100;
        for (int sweep = 0; sweep < maxSweeps; sweep++) {
            boolean converged = true;
            for (int p = 0; p < cols - 1; p++) {
                for (int q = p + 1; q < cols; q++) {
                    double alpha = 0.0, beta = 0.0, gamma = 0.0;
                    for (int i = 0; i < rows; i++) {
                        double bp = b[i * cols + p];
                        double bq = b[i * cols + q];
                        alpha += bp * bp;
                        beta += bq * bq;
                        gamma += bp * bq;
                    }
                    if (alpha == 0.0 || beta == 0.0) {
                        continue;
                    }
                    if (Math.abs(gamma) <= eps * Math.sqrt(alpha * beta)) {
                        continue;
                    }
                    converged = false;
                    double zeta = (beta - alpha) / (2.0 * gamma);
                    double t = (zeta == 0.0) ? 1.0
                            : Math.signum(zeta) / (Math.abs(zeta) + Math.sqrt(1.0 + zeta * zeta));
                    double c = 1.0 / Math.sqrt(1.0 + t * t);
                    double srot = c * t;
                    for (int i = 0; i < rows; i++) {
                        double bp = b[i * cols + p];
                        double bq = b[i * cols + q];
                        b[i * cols + p] = c * bp - srot * bq;
                        b[i * cols + q] = srot * bp + c * bq;
                    }
                    for (int i = 0; i < cols; i++) {
                        double vp = v[i * cols + p];
                        double vq = v[i * cols + q];
                        v[i * cols + p] = c * vp - srot * vq;
                        v[i * cols + q] = srot * vp + c * vq;
                    }
                }
            }
            if (converged) {
                break;
            }
        }

        double[] sigma = new double[cols];
        for (int j = 0; j < cols; j++) {
            double sum = 0.0;
            for (int i = 0; i < rows; i++) {
                double x = b[i * cols + j];
                sum += x * x;
            }
            sigma[j] = Math.sqrt(sum);
        }
        int[] order = new int[cols];
        for (int j = 0; j < cols; j++) {
            order[j] = j;
        }
        for (int i = 1; i < cols; i++) {
            int key = order[i];
            int j = i - 1;
            while (j >= 0 && sigma[order[j]] < sigma[key]) {
                order[j + 1] = order[j];
                j--;
            }
            order[j + 1] = key;
        }

        int uCols = fullMatrices ? m : k;
        int vtRows = fullMatrices ? n : k;
        double[] s = new double[k];
        double[] u = new double[m * uCols];
        double[] vt = new double[vtRows * n];

        for (int j = 0; j < k; j++) {
            int idx = order[j];
            double sig = sigma[idx];
            s[j] = sig;
            if (!transposed) {
                if (sig > 0.0) {
                    for (int i = 0; i < m; i++) {
                        u[i * uCols + j] = b[i * cols + idx] / sig;
                    }
                }
                for (int i = 0; i < n; i++) {
                    vt[j * n + i] = v[i * cols + idx];
                }
            } else {
                for (int i = 0; i < m; i++) {
                    u[i * uCols + j] = v[i * cols + idx];
                }
                if (sig > 0.0) {
                    for (int i = 0; i < n; i++) {
                        vt[j * n + i] = b[i * cols + idx] / sig;
                    }
                }
            }
        }

        // Handle zero singular values: fill orthonormal columns/rows.
        fillOrthonormalColumns(u, m, uCols);
        fillOrthonormalRows(vt, vtRows, n);

        if (fullMatrices) {
            if (!transposed) {
                completeColumns(u, m, uCols, k);
            } else {
                completeRows(vt, n, n, k);
            }
        }

        return new SVDResult(u, s, vt, m, n);
    }

    /**
     * SVD route B: FFM LAPACK dgesdd (double precision).
     */
    public static SVDResult svdLapack(double[] a, int m, int n, boolean fullMatrices) {
        FfmOpenBlas.SvdResult r = FfmOpenBlas.dgesdd(a, m, n, fullMatrices);
        return new SVDResult(r.u, r.s, r.vt, m, n);
    }

    /** Minimum dimension at which the hybrid route switches to LAPACK. */
    public static final int HYBRID_LAPACK_THRESHOLD = 64;

    /**
     * SVD route C: hybrid (Jacobi for small matrices, LAPACK when available and large).
     */
    public static SVDResult svdHybrid(double[] a, int m, int n, boolean fullMatrices) {
        if (Math.min(m, n) >= HYBRID_LAPACK_THRESHOLD && FfmOpenBlas.isLapackAvailable()) {
            return svdLapack(a, m, n, fullMatrices);
        }
        return svdJacobi(a, m, n, fullMatrices);
    }

    /**
     * SVD route A (fp32): one-sided Jacobi, pure Java scalar.
     */
    public static SVDResultF svdJacobi(float[] a, int m, int n, boolean fullMatrices) {
        if (a.length != m * n) {
            throw new IllegalArgumentException("Array size mismatch");
        }
        int k = Math.min(m, n);
        boolean transposed = m < n;
        int rows = transposed ? n : m;
        int cols = transposed ? m : n;

        float[] b = new float[rows * cols];
        if (transposed) {
            for (int i = 0; i < m; i++) {
                for (int j = 0; j < n; j++) {
                    b[j * m + i] = a[i * n + j];
                }
            }
        } else {
            System.arraycopy(a, 0, b, 0, m * n);
        }

        float[] v = new float[cols * cols];
        for (int i = 0; i < cols; i++) {
            v[i * cols + i] = 1.0f;
        }

        final float eps = 1e-7f;
        final int maxSweeps = 60;
        for (int sweep = 0; sweep < maxSweeps; sweep++) {
            boolean converged = true;
            for (int p = 0; p < cols - 1; p++) {
                for (int q = p + 1; q < cols; q++) {
                    float alpha = 0.0f, beta = 0.0f, gamma = 0.0f;
                    for (int i = 0; i < rows; i++) {
                        float bp = b[i * cols + p];
                        float bq = b[i * cols + q];
                        alpha += bp * bp;
                        beta += bq * bq;
                        gamma += bp * bq;
                    }
                    if (alpha == 0.0f || beta == 0.0f) {
                        continue;
                    }
                    if (Math.abs(gamma) <= eps * (float) Math.sqrt(alpha * beta)) {
                        continue;
                    }
                    converged = false;
                    float zeta = (beta - alpha) / (2.0f * gamma);
                    float t = (zeta == 0.0f) ? 1.0f
                            : (float) (Math.signum(zeta) / (Math.abs(zeta) + Math.sqrt(1.0 + (double) zeta * zeta)));
                    float c = (float) (1.0 / Math.sqrt(1.0 + (double) t * t));
                    float srot = c * t;
                    for (int i = 0; i < rows; i++) {
                        float bp = b[i * cols + p];
                        float bq = b[i * cols + q];
                        b[i * cols + p] = c * bp - srot * bq;
                        b[i * cols + q] = srot * bp + c * bq;
                    }
                    for (int i = 0; i < cols; i++) {
                        float vp = v[i * cols + p];
                        float vq = v[i * cols + q];
                        v[i * cols + p] = c * vp - srot * vq;
                        v[i * cols + q] = srot * vp + c * vq;
                    }
                }
            }
            if (converged) {
                break;
            }
        }

        float[] sigma = new float[cols];
        for (int j = 0; j < cols; j++) {
            float sum = 0.0f;
            for (int i = 0; i < rows; i++) {
                float x = b[i * cols + j];
                sum += x * x;
            }
            sigma[j] = (float) Math.sqrt(sum);
        }
        int[] order = new int[cols];
        for (int j = 0; j < cols; j++) {
            order[j] = j;
        }
        for (int i = 1; i < cols; i++) {
            int key = order[i];
            int j = i - 1;
            while (j >= 0 && sigma[order[j]] < sigma[key]) {
                order[j + 1] = order[j];
                j--;
            }
            order[j + 1] = key;
        }

        int uCols = fullMatrices ? m : k;
        int vtRows = fullMatrices ? n : k;
        float[] s = new float[k];
        float[] u = new float[m * uCols];
        float[] vt = new float[vtRows * n];

        for (int j = 0; j < k; j++) {
            int idx = order[j];
            float sig = sigma[idx];
            s[j] = sig;
            if (!transposed) {
                if (sig > 0.0f) {
                    for (int i = 0; i < m; i++) {
                        u[i * uCols + j] = b[i * cols + idx] / sig;
                    }
                }
                for (int i = 0; i < n; i++) {
                    vt[j * n + i] = v[i * cols + idx];
                }
            } else {
                for (int i = 0; i < m; i++) {
                    u[i * uCols + j] = v[i * cols + idx];
                }
                if (sig > 0.0f) {
                    for (int i = 0; i < n; i++) {
                        vt[j * n + i] = b[i * cols + idx] / sig;
                    }
                }
            }
        }

        fillOrthonormalColumnsF(u, m, uCols);
        fillOrthonormalRowsF(vt, vtRows, n);

        if (fullMatrices) {
            if (!transposed) {
                completeColumnsF(u, m, uCols, k);
            } else {
                completeRowsF(vt, n, n, k);
            }
        }

        return new SVDResultF(u, s, vt, m, n);
    }

    /**
     * SVD route B (fp32): FFM LAPACK sgesdd.
     */
    public static SVDResultF svdLapack(float[] a, int m, int n, boolean fullMatrices) {
        FfmOpenBlas.SvdResultF r = FfmOpenBlas.sgesdd(a, m, n, fullMatrices);
        return new SVDResultF(r.u, r.s, r.vt, m, n);
    }

    /** SVD route C (fp32): hybrid Jacobi/LAPACK. */
    public static SVDResultF svdHybrid(float[] a, int m, int n, boolean fullMatrices) {
        if (Math.min(m, n) >= HYBRID_LAPACK_THRESHOLD && FfmOpenBlas.isLapackAvailable()) {
            return svdLapack(a, m, n, fullMatrices);
        }
        return svdJacobi(a, m, n, fullMatrices);
    }

    // ---- orthonormal completion helpers ----

    private static void fillOrthonormalColumns(double[] u, int rows, int cols) {
        for (int col = 0; col < cols; col++) {
            double norm = 0.0;
            for (int r = 0; r < rows; r++) {
                double x = u[r * cols + col];
                norm += x * x;
            }
            norm = Math.sqrt(norm);
            if (norm > 1e-12) {
                if (Math.abs(norm - 1.0) > 1e-12) {
                    for (int r = 0; r < rows; r++) {
                        u[r * cols + col] /= norm;
                    }
                }
                continue;
            }
            completeOneColumn(u, rows, cols, col);
        }
    }

    private static void completeOneColumn(double[] u, int rows, int cols, int col) {
        double[] cand = new double[rows];
        for (int e = 0; e < rows; e++) {
            java.util.Arrays.fill(cand, 0.0);
            cand[e] = 1.0;
            for (int c = 0; c < col; c++) {
                double dot = 0.0;
                for (int r = 0; r < rows; r++) {
                    dot += u[r * cols + c] * cand[r];
                }
                for (int r = 0; r < rows; r++) {
                    cand[r] -= dot * u[r * cols + c];
                }
            }
            double norm = 0.0;
            for (double x : cand) {
                norm += x * x;
            }
            norm = Math.sqrt(norm);
            if (norm > 1e-10) {
                for (int r = 0; r < rows; r++) {
                    u[r * cols + col] = cand[r] / norm;
                }
                return;
            }
        }
    }

    private static void fillOrthonormalRows(double[] vt, int rows, int cols) {
        for (int row = 0; row < rows; row++) {
            double norm = 0.0;
            for (int c = 0; c < cols; c++) {
                double x = vt[row * cols + c];
                norm += x * x;
            }
            norm = Math.sqrt(norm);
            if (norm > 1e-12) {
                if (Math.abs(norm - 1.0) > 1e-12) {
                    for (int c = 0; c < cols; c++) {
                        vt[row * cols + c] /= norm;
                    }
                }
                continue;
            }
            completeOneRow(vt, rows, cols, row);
        }
    }

    private static void completeOneRow(double[] vt, int rows, int cols, int row) {
        double[] cand = new double[cols];
        for (int e = 0; e < cols; e++) {
            java.util.Arrays.fill(cand, 0.0);
            cand[e] = 1.0;
            for (int r = 0; r < row; r++) {
                double dot = 0.0;
                for (int c = 0; c < cols; c++) {
                    dot += vt[r * cols + c] * cand[c];
                }
                for (int c = 0; c < cols; c++) {
                    cand[c] -= dot * vt[r * cols + c];
                }
            }
            double norm = 0.0;
            for (double x : cand) {
                norm += x * x;
            }
            norm = Math.sqrt(norm);
            if (norm > 1e-10) {
                for (int c = 0; c < cols; c++) {
                    vt[row * cols + c] = cand[c] / norm;
                }
                return;
            }
        }
    }

    private static void completeColumns(double[] u, int rows, int cols, int validCols) {
        int e = 0;
        for (int col = validCols; col < cols; col++) {
            double[] cand = new double[rows];
            while (e < rows) {
                java.util.Arrays.fill(cand, 0.0);
                cand[e++] = 1.0;
                for (int c = 0; c < col; c++) {
                    double dot = 0.0;
                    for (int r = 0; r < rows; r++) {
                        dot += u[r * cols + c] * cand[r];
                    }
                    for (int r = 0; r < rows; r++) {
                        cand[r] -= dot * u[r * cols + c];
                    }
                }
                double norm = 0.0;
                for (double x : cand) {
                    norm += x * x;
                }
                norm = Math.sqrt(norm);
                if (norm > 1e-10) {
                    for (int r = 0; r < rows; r++) {
                        u[r * cols + col] = cand[r] / norm;
                    }
                    break;
                }
            }
        }
    }

    private static void completeRows(double[] vt, int cols, int rows, int validRows) {
        int e = 0;
        for (int row = validRows; row < rows; row++) {
            double[] cand = new double[cols];
            while (e < cols) {
                java.util.Arrays.fill(cand, 0.0);
                cand[e++] = 1.0;
                for (int r = 0; r < row; r++) {
                    double dot = 0.0;
                    for (int c = 0; c < cols; c++) {
                        dot += vt[r * cols + c] * cand[c];
                    }
                    for (int c = 0; c < cols; c++) {
                        cand[c] -= dot * vt[r * cols + c];
                    }
                }
                double norm = 0.0;
                for (double x : cand) {
                    norm += x * x;
                }
                norm = Math.sqrt(norm);
                if (norm > 1e-10) {
                    for (int c = 0; c < cols; c++) {
                        vt[row * cols + c] = cand[c] / norm;
                    }
                    break;
                }
            }
        }
    }

    private static void fillOrthonormalColumnsF(float[] u, int rows, int cols) {
        for (int col = 0; col < cols; col++) {
            double norm = 0.0;
            for (int r = 0; r < rows; r++) {
                double x = u[r * cols + col];
                norm += x * x;
            }
            norm = Math.sqrt(norm);
            if (norm > 1e-8) {
                if (Math.abs(norm - 1.0) > 1e-8) {
                    for (int r = 0; r < rows; r++) {
                        u[r * cols + col] = (float) (u[r * cols + col] / norm);
                    }
                }
                continue;
            }
            completeOneColumnF(u, rows, cols, col);
        }
    }

    private static void completeOneColumnF(float[] u, int rows, int cols, int col) {
        double[] cand = new double[rows];
        for (int e = 0; e < rows; e++) {
            java.util.Arrays.fill(cand, 0.0);
            cand[e] = 1.0;
            for (int c = 0; c < col; c++) {
                double dot = 0.0;
                for (int r = 0; r < rows; r++) {
                    dot += u[r * cols + c] * cand[r];
                }
                for (int r = 0; r < rows; r++) {
                    cand[r] -= dot * u[r * cols + c];
                }
            }
            double norm = 0.0;
            for (double x : cand) {
                norm += x * x;
            }
            norm = Math.sqrt(norm);
            if (norm > 1e-8) {
                for (int r = 0; r < rows; r++) {
                    u[r * cols + col] = (float) (cand[r] / norm);
                }
                return;
            }
        }
    }

    private static void fillOrthonormalRowsF(float[] vt, int rows, int cols) {
        for (int row = 0; row < rows; row++) {
            double norm = 0.0;
            for (int c = 0; c < cols; c++) {
                double x = vt[row * cols + c];
                norm += x * x;
            }
            norm = Math.sqrt(norm);
            if (norm > 1e-8) {
                if (Math.abs(norm - 1.0) > 1e-8) {
                    for (int c = 0; c < cols; c++) {
                        vt[row * cols + c] = (float) (vt[row * cols + c] / norm);
                    }
                }
                continue;
            }
            completeOneRowF(vt, rows, cols, row);
        }
    }

    private static void completeOneRowF(float[] vt, int rows, int cols, int row) {
        double[] cand = new double[cols];
        for (int e = 0; e < cols; e++) {
            java.util.Arrays.fill(cand, 0.0);
            cand[e] = 1.0;
            for (int r = 0; r < row; r++) {
                double dot = 0.0;
                for (int c = 0; c < cols; c++) {
                    dot += vt[r * cols + c] * cand[c];
                }
                for (int c = 0; c < cols; c++) {
                    cand[c] -= dot * vt[r * cols + c];
                }
            }
            double norm = 0.0;
            for (double x : cand) {
                norm += x * x;
            }
            norm = Math.sqrt(norm);
            if (norm > 1e-8) {
                for (int c = 0; c < cols; c++) {
                    vt[row * cols + c] = (float) (cand[c] / norm);
                }
                return;
            }
        }
    }

    private static void completeColumnsF(float[] u, int rows, int cols, int validCols) {
        int e = 0;
        for (int col = validCols; col < cols; col++) {
            double[] cand = new double[rows];
            while (e < rows) {
                java.util.Arrays.fill(cand, 0.0);
                cand[e++] = 1.0;
                for (int c = 0; c < col; c++) {
                    double dot = 0.0;
                    for (int r = 0; r < rows; r++) {
                        dot += u[r * cols + c] * cand[r];
                    }
                    for (int r = 0; r < rows; r++) {
                        cand[r] -= dot * u[r * cols + c];
                    }
                }
                double norm = 0.0;
                for (double x : cand) {
                    norm += x * x;
                }
                norm = Math.sqrt(norm);
                if (norm > 1e-8) {
                    for (int r = 0; r < rows; r++) {
                        u[r * cols + col] = (float) (cand[r] / norm);
                    }
                    break;
                }
            }
        }
    }

    private static void completeRowsF(float[] vt, int cols, int rows, int validRows) {
        int e = 0;
        for (int row = validRows; row < rows; row++) {
            double[] cand = new double[cols];
            while (e < cols) {
                java.util.Arrays.fill(cand, 0.0);
                cand[e++] = 1.0;
                for (int r = 0; r < row; r++) {
                    double dot = 0.0;
                    for (int c = 0; c < cols; c++) {
                        dot += vt[r * cols + c] * cand[c];
                    }
                    for (int c = 0; c < cols; c++) {
                        cand[c] -= dot * vt[r * cols + c];
                    }
                }
                double norm = 0.0;
                for (double x : cand) {
                    norm += x * x;
                }
                norm = Math.sqrt(norm);
                if (norm > 1e-8) {
                    for (int c = 0; c < cols; c++) {
                        vt[row * cols + c] = (float) (cand[c] / norm);
                    }
                    break;
                }
            }
        }
    }


}
