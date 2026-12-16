package io.github.snifferhu.numja.internal;

import java.lang.foreign.Arena;
import java.lang.foreign.FunctionDescriptor;
import java.lang.foreign.Linker;
import java.lang.foreign.MemorySegment;
import java.lang.foreign.SymbolLookup;
import java.lang.foreign.ValueLayout;
import java.lang.invoke.MethodHandle;

/**
 * FFM bindings to OpenBLAS sgemm (single-precision general matrix multiply).
 *
 * <p>This class provides an FFM downcall path to {@code scipy_sgemm_} from
 * libscipy_openblas. It demonstrates the FFM lever for CPU native libraries
 * as an alternative to GPU cuBLAS when GPU compatibility is an issue.</p>
 *
 * <p><b>Memory model:</b> OpenBLAS uses column-major order (Fortran BLAS).
 * To compute C = A × B (row-major, A m×k, B k×n, C m×n), we use the identity
 * C^T = B^T × A^T, i.e. call sgemm with (B, A) swapped and adjusted leading
 * dimensions.</p>
 *
 * <p><b>Library resolution:</b> resolved from system property {@code numja.openblas.lib},
 * then common paths. If not found, {@link #isAvailable()} returns false.</p>
 *
 * @see FfmCublas
 */
public final class FfmOpenBlas {

    private static final ValueLayout.OfInt INT = ValueLayout.JAVA_INT;
    private static final ValueLayout.OfFloat FLOAT = ValueLayout.JAVA_FLOAT;
    private static final java.lang.foreign.AddressLayout ADDR = ValueLayout.ADDRESS;

    private static final MethodHandle SGEMM;
    private static final MethodHandle DGEMM;
    private static final MethodHandle SAXPY;
    private static final MethodHandle SDOT;
    private static final MethodHandle Sscal;
    private static final MethodHandle DGESDD;
    private static final MethodHandle SGESDD;
    private static final String INIT_ERROR;

    static {
        MethodHandle sgemm = null, dgemm = null, saxpy = null, sdot = null, sscal = null;
        MethodHandle dgesdd = null, sgesdd = null;
        String err = null;
        try {
            String libPath = resolveLibraryPath();
            SymbolLookup blas = loadLibrary(libPath);
            Linker linker = Linker.nativeLinker();

            // scipy_sgemm_(transa, transb, m, n, k, alpha, a, lda, b, ldb, beta, c, ldc)
            // All pointers, Fortran BLAS convention
            sgemm = linker.downcallHandle(
                    blas.find("scipy_sgemm_").orElseThrow(
                            () -> new UnsatisfiedLinkError("scipy_sgemm_ not found")),
                    FunctionDescriptor.ofVoid(
                            ADDR, ADDR,  // transa, transb (char*)
                            ADDR, ADDR, ADDR,  // m, n, k (int*)
                            ADDR,  // alpha (float*)
                            ADDR, ADDR, ADDR,  // a, lda, b
                            ADDR,  // ldb
                            ADDR, ADDR, ADDR));  // beta, c, ldc

            dgemm = linker.downcallHandle(
                    blas.find("scipy_dgemm_").orElseThrow(
                            () -> new UnsatisfiedLinkError("scipy_dgemm_ not found")),
                    FunctionDescriptor.ofVoid(
                            ADDR, ADDR, ADDR, ADDR, ADDR, ADDR, ADDR, ADDR, ADDR, ADDR, ADDR, ADDR, ADDR));

            saxpy = linker.downcallHandle(
                    blas.find("scipy_saxpy_").orElseThrow(
                            () -> new UnsatisfiedLinkError("scipy_saxpy_ not found")),
                    FunctionDescriptor.ofVoid(ADDR, ADDR, ADDR, ADDR, ADDR, ADDR));

            sdot = linker.downcallHandle(
                    blas.find("scipy_sdot_").orElseThrow(
                            () -> new UnsatisfiedLinkError("scipy_sdot_ not found")),
                    FunctionDescriptor.of(ValueLayout.JAVA_FLOAT, ADDR, ADDR, ADDR, ADDR, ADDR));

            sscal = linker.downcallHandle(
                    blas.find("scipy_sscal_").orElseThrow(
                            () -> new UnsatisfiedLinkError("scipy_sscal_ not found")),
                    FunctionDescriptor.ofVoid(ADDR, ADDR, ADDR, ADDR));

            // Optional LAPACK SVD symbols (scipy_ prefix or plain).
            try {
                dgesdd = linker.downcallHandle(
                        blas.find("scipy_dgesdd_").or(() -> blas.find("dgesdd_")).orElseThrow(
                                () -> new UnsatisfiedLinkError("dgesdd_ not found")),
                        FunctionDescriptor.ofVoid(
                                ADDR, ADDR, ADDR, ADDR, ADDR, ADDR, ADDR,
                                ADDR, ADDR, ADDR, ADDR, ADDR, ADDR, ADDR));
                sgesdd = linker.downcallHandle(
                        blas.find("scipy_sgesdd_").or(() -> blas.find("sgesdd_")).orElseThrow(
                                () -> new UnsatisfiedLinkError("sgesdd_ not found")),
                        FunctionDescriptor.ofVoid(
                                ADDR, ADDR, ADDR, ADDR, ADDR, ADDR, ADDR,
                                ADDR, ADDR, ADDR, ADDR, ADDR, ADDR, ADDR));
            } catch (Throwable ignore) {
                // LAPACK optional; BLAS ops remain available without it.
            }

        } catch (Throwable t) {
            err = t.getMessage() == null ? t.toString() : t.getMessage();
        }
        DGESDD = dgesdd;
        SGESDD = sgesdd;
        SGEMM = sgemm;
        DGEMM = dgemm;
        SAXPY = saxpy;
        SDOT = sdot;
        Sscal = sscal;
        INIT_ERROR = err;
    }

    private FfmOpenBlas() {
    }

    private static String resolveLibraryPath() {
        String prop = System.getProperty("numja.openblas.lib");
        if (prop != null && !prop.isEmpty()) {
            return prop;
        }
        // Try common locations
        String[] commonPaths = {
            "/usr/lib/x86_64-linux-gnu/libopenblas.so",
            "/usr/lib/libopenblas.so",
            "/usr/local/lib/libopenblas.so",
        };
        for (String path : commonPaths) {
            if (new java.io.File(path).exists()) {
                return path;
            }
        }
        return null;
    }

    private static SymbolLookup loadLibrary(String libPath) {
        try {
            if (libPath != null) {
                return SymbolLookup.libraryLookup(libPath, Arena.global());
            }
            String[] names = {"libopenblas.so", "libscipy_openblas.so", "openblas"};
            for (String name : names) {
                try {
                    return SymbolLookup.libraryLookup(name, Arena.global());
                } catch (UnsatisfiedLinkError e) {
                    // try next
                }
            }
            throw new IllegalStateException(
                    "OpenBLAS library not found. Set system property 'numja.openblas.lib' "
                    + "or ensure libopenblas.so is in system library paths.");
        } catch (Throwable t) {
            throw new IllegalStateException(
                    "Failed to load OpenBLAS library: " + t.getMessage() + ". "
                    + "Set system property 'numja.openblas.lib' to the full path.", t);
        }
    }

    /**
     * Single-precision matrix multiply C = A × B (row-major, fp32, OpenBLAS path).
     *
     * @param a m×k matrix (row-major)
     * @param b k×n matrix (row-major)
     * @param c m×n output (row-major, pre-allocated)
     * @param m rows of A and C
     * @param k cols of A / rows of B
     * @param n cols of B and C
     */
    public static void sgemm(float[] a, float[] b, float[] c, int m, int k, int n) {
        if (INIT_ERROR != null || SGEMM == null) {
            throw new IllegalStateException("OpenBLAS not initialized: " + INIT_ERROR);
        }
        if (a.length < m * k || b.length < k * n || c.length < m * n) {
            throw new IllegalArgumentException("Array sizes do not match dimensions");
        }

        try (Arena arena = Arena.ofConfined()) {
            // Allocate host buffers for BLAS parameters
            MemorySegment aSeg = arena.allocate((long) m * k * 4);
            MemorySegment.copy(a, 0, aSeg, FLOAT, 0, m * k);

            MemorySegment bSeg = arena.allocate((long) k * n * 4);
            MemorySegment.copy(b, 0, bSeg, FLOAT, 0, k * n);

            MemorySegment cSeg = arena.allocate((long) m * n * 4);

            // Fortran BLAS parameters (all pointers)
            MemorySegment transA = arena.allocate(2);
            transA.set(ValueLayout.JAVA_BYTE, 0, (byte) 'N');
            transA.set(ValueLayout.JAVA_BYTE, 1, (byte) 0);

            MemorySegment transB = arena.allocate(2);
            transB.set(ValueLayout.JAVA_BYTE, 0, (byte) 'N');
            transB.set(ValueLayout.JAVA_BYTE, 1, (byte) 0);

            // Row-major C = A*B => C^T = B^T * A^T
            // BLAS call: (transa=N, transb=N, m=n, n=m, k=k, alpha, B, n, A, k, beta, C, n)
            MemorySegment mM = arena.allocate(4);
            mM.set(INT, 0, n);  // BLAS m = our n

            MemorySegment nN = arena.allocate(4);
            nN.set(INT, 0, m);  // BLAS n = our m

            MemorySegment kK = arena.allocate(4);
            kK.set(INT, 0, k);

            MemorySegment alpha = arena.allocate(4);
            alpha.set(FLOAT, 0, 1.0f);

            MemorySegment beta = arena.allocate(4);
            beta.set(FLOAT, 0, 0.0f);

            MemorySegment lda = arena.allocate(4);
            lda.set(INT, 0, n);  // B_row col-major lda = n

            MemorySegment ldb = arena.allocate(4);
            ldb.set(INT, 0, k);  // A_row col-major ldb = k

            MemorySegment ldc = arena.allocate(4);
            ldc.set(INT, 0, n);  // C_row col-major ldc = n

            // Call BLAS: sgemm(transa, transb, m, n, k, alpha, a, lda, b, ldb, beta, c, ldc)
            // Note: we swap a and b to implement the transpose trick
            SGEMM.invoke(transA, transB, mM, nN, kK, alpha, bSeg, lda, aSeg, ldb, beta, cSeg, ldc);

            MemorySegment.copy(cSeg, FLOAT, 0, c, 0, m * n);

        } catch (Throwable t) {
            if (t instanceof IllegalStateException) {
                throw (IllegalStateException) t;
            }
            throw new IllegalStateException("OpenBLAS sgemm failed: " + t.getMessage(), t);
        }
    }

    /**
     * Double-precision matrix multiply C = A × B (row-major).
     *
     * @param a m×k matrix (row-major)
     * @param b k×n matrix (row-major)
     * @param c m×n output (row-major, pre-allocated)
     * @param m rows of A and C
     * @param k cols of A / rows of B
     * @param n cols of B and C
     */
    public static void dgemm(double[] a, double[] b, double[] c, int m, int k, int n) {
        if (INIT_ERROR != null || DGEMM == null) {
            throw new IllegalStateException("OpenBLAS not initialized: " + INIT_ERROR);
        }
        if (a.length < m * k || b.length < k * n || c.length < m * n) {
            throw new IllegalArgumentException("Array sizes do not match dimensions");
        }

        try (Arena arena = Arena.ofConfined()) {
            MemorySegment aSeg = arena.allocate((long) m * k * 8);
            MemorySegment.copy(a, 0, aSeg, ValueLayout.JAVA_DOUBLE, 0, m * k);

            MemorySegment bSeg = arena.allocate((long) k * n * 8);
            MemorySegment.copy(b, 0, bSeg, ValueLayout.JAVA_DOUBLE, 0, k * n);

            MemorySegment cSeg = arena.allocate((long) m * n * 8);

            MemorySegment transA = arena.allocate(2);
            transA.set(ValueLayout.JAVA_BYTE, 0, (byte) 'N');
            transA.set(ValueLayout.JAVA_BYTE, 1, (byte) 0);

            MemorySegment transB = arena.allocate(2);
            transB.set(ValueLayout.JAVA_BYTE, 0, (byte) 'N');
            transB.set(ValueLayout.JAVA_BYTE, 1, (byte) 0);

            MemorySegment mM = arena.allocate(4);
            mM.set(ValueLayout.JAVA_INT, 0, n);
            MemorySegment nN = arena.allocate(4);
            nN.set(ValueLayout.JAVA_INT, 0, m);
            MemorySegment kK = arena.allocate(4);
            kK.set(ValueLayout.JAVA_INT, 0, k);

            MemorySegment alpha = arena.allocate(8);
            alpha.set(ValueLayout.JAVA_DOUBLE, 0, 1.0);
            MemorySegment beta = arena.allocate(8);
            beta.set(ValueLayout.JAVA_DOUBLE, 0, 0.0);

            MemorySegment lda = arena.allocate(4);
            lda.set(ValueLayout.JAVA_INT, 0, n);
            MemorySegment ldb = arena.allocate(4);
            ldb.set(ValueLayout.JAVA_INT, 0, k);
            MemorySegment ldc = arena.allocate(4);
            ldc.set(ValueLayout.JAVA_INT, 0, n);

            DGEMM.invoke(transA, transB, mM, nN, kK, alpha, bSeg, lda, aSeg, ldb, beta, cSeg, ldc);

            MemorySegment.copy(cSeg, ValueLayout.JAVA_DOUBLE, 0, c, 0, m * n);

        } catch (Throwable t) {
            if (t instanceof IllegalStateException) {
                throw (IllegalStateException) t;
            }
            throw new IllegalStateException("OpenBLAS dgemm failed: " + t.getMessage(), t);
        }
    }

    /**
     * y = alpha*x + y (single precision).
     *
     * @param alpha scalar multiplier
     * @param x input vector
     * @param y input/output vector (modified in place)
     * @param n vector length
     */
    public static void saxpy(float alpha, float[] x, float[] y, int n) {
        if (INIT_ERROR != null || SAXPY == null) {
            throw new IllegalStateException("OpenBLAS not initialized: " + INIT_ERROR);
        }
        if (x.length < n || y.length < n) {
            throw new IllegalArgumentException("Array sizes do not match n");
        }

        try (Arena arena = Arena.ofConfined()) {
            MemorySegment xSeg = arena.allocate((long) n * 4);
            MemorySegment.copy(x, 0, xSeg, ValueLayout.JAVA_FLOAT, 0, n);

            MemorySegment ySeg = arena.allocate((long) n * 4);
            MemorySegment.copy(y, 0, ySeg, ValueLayout.JAVA_FLOAT, 0, n);

            MemorySegment alphaSeg = arena.allocate(4);
            alphaSeg.set(ValueLayout.JAVA_FLOAT, 0, alpha);

            MemorySegment nSeg = arena.allocate(4);
            nSeg.set(ValueLayout.JAVA_INT, 0, n);

            MemorySegment oneSeg = arena.allocate(4);
            oneSeg.set(ValueLayout.JAVA_INT, 0, 1);
            SAXPY.invoke(nSeg, alphaSeg, xSeg, oneSeg, ySeg, oneSeg);

            MemorySegment.copy(ySeg, ValueLayout.JAVA_FLOAT, 0, y, 0, n);

        } catch (Throwable t) {
            if (t instanceof IllegalStateException) {
                throw (IllegalStateException) t;
            }
            throw new IllegalStateException("OpenBLAS saxpy failed: " + t.getMessage(), t);
        }
    }

    /**
     * Dot product of two vectors (single precision).
     *
     * @param x first vector
     * @param y second vector
     * @param n vector length
     * @return dot product
     */
    public static float sdot(float[] x, float[] y, int n) {
        if (INIT_ERROR != null || SDOT == null) {
            throw new IllegalStateException("OpenBLAS not initialized: " + INIT_ERROR);
        }
        if (x.length < n || y.length < n) {
            throw new IllegalArgumentException("Array sizes do not match n");
        }

        try (Arena arena = Arena.ofConfined()) {
            MemorySegment xSeg = arena.allocate((long) n * 4);
            MemorySegment.copy(x, 0, xSeg, ValueLayout.JAVA_FLOAT, 0, n);

            MemorySegment ySeg = arena.allocate((long) n * 4);
            MemorySegment.copy(y, 0, ySeg, ValueLayout.JAVA_FLOAT, 0, n);

            MemorySegment nSeg = arena.allocate(4);
            nSeg.set(ValueLayout.JAVA_INT, 0, n);

            MemorySegment oneSeg = arena.allocate(4);
            oneSeg.set(ValueLayout.JAVA_INT, 0, 1);

            return (float) SDOT.invoke(nSeg, xSeg, oneSeg, ySeg, oneSeg);

        } catch (Throwable t) {
            if (t instanceof IllegalStateException) {
                throw (IllegalStateException) t;
            }
            throw new IllegalStateException("OpenBLAS sdot failed: " + t.getMessage(), t);
        }
    }

    /**
     * x = alpha*x (single precision, in-place).
     *
     * @param alpha scalar multiplier
     * @param x vector (modified in place)
     * @param n vector length
     */
    public static void sscal(float alpha, float[] x, int n) {
        if (INIT_ERROR != null || Sscal == null) {
            throw new IllegalStateException("OpenBLAS not initialized: " + INIT_ERROR);
        }
        if (x.length < n) {
            throw new IllegalArgumentException("Array size does not match n");
        }

        try (Arena arena = Arena.ofConfined()) {
            MemorySegment xSeg = arena.allocate((long) n * 4);
            MemorySegment.copy(x, 0, xSeg, ValueLayout.JAVA_FLOAT, 0, n);

            MemorySegment alphaSeg = arena.allocate(4);
            alphaSeg.set(ValueLayout.JAVA_FLOAT, 0, alpha);

            MemorySegment nSeg = arena.allocate(4);
            nSeg.set(ValueLayout.JAVA_INT, 0, n);

            MemorySegment oneSeg = arena.allocate(4);
            oneSeg.set(ValueLayout.JAVA_INT, 0, 1);
            Sscal.invoke(nSeg, alphaSeg, xSeg, oneSeg);

            MemorySegment.copy(xSeg, ValueLayout.JAVA_FLOAT, 0, x, 0, n);

        } catch (Throwable t) {
            if (t instanceof IllegalStateException) {
                throw (IllegalStateException) t;
            }
            throw new IllegalStateException("OpenBLAS sscal failed: " + t.getMessage(), t);
        }
    }

    /** Double-precision SVD via LAPACK dgesdd (row-major input). */
    public static final class SvdResult {
        public final double[] u;
        public final double[] s;
        public final double[] vt;

        SvdResult(double[] u, double[] s, double[] vt) {
            this.u = u;
            this.s = s;
            this.vt = vt;
        }
    }

    /** Single-precision SVD via LAPACK sgesdd (row-major input). */
    public static final class SvdResultF {
        public final float[] u;
        public final float[] s;
        public final float[] vt;

        SvdResultF(float[] u, float[] s, float[] vt) {
            this.u = u;
            this.s = s;
            this.vt = vt;
        }
    }

    /** Checks whether LAPACK SVD symbols (dgesdd/sgesdd) are available. */
    public static boolean isLapackAvailable() {
        return INIT_ERROR == null && DGESDD != null && SGESDD != null;
    }

    /**
     * Double-precision SVD via LAPACK dgesdd: A = U * diag(s) * VT.
     *
     * @param a row-major m x n input
     * @param m rows
     * @param n cols
     * @param fullMatrices true: U m x m, VT n x n; false: reduced U m x k, VT k x n
     * @return SvdResult with row-major u, s (descending), vt
     */
    public static SvdResult dgesdd(double[] a, int m, int n, boolean fullMatrices) {
        if (INIT_ERROR != null || DGESDD == null) {
            throw new IllegalStateException("LAPACK dgesdd not available: " + INIT_ERROR);
        }
        if (a.length < m * n) {
            throw new IllegalArgumentException("Array size mismatch");
        }
        int k = Math.min(m, n);
        int lda = Math.max(1, m);
        int ldu = Math.max(1, m);
        int ldvt = fullMatrices ? Math.max(1, n) : Math.max(1, k);
        int uSize = fullMatrices ? m * m : m * k;
        int vtSize = fullMatrices ? n * n : k * n;

        double[] aCol = new double[m * n];
        for (int i = 0; i < m; i++) {
            for (int j = 0; j < n; j++) {
                aCol[j * m + i] = a[i * n + j];
            }
        }

        try (Arena arena = Arena.ofConfined()) {
            MemorySegment jobz = arena.allocate(2);
            jobz.set(ValueLayout.JAVA_BYTE, 0, (byte) (fullMatrices ? 'A' : 'S'));
            jobz.set(ValueLayout.JAVA_BYTE, 1, (byte) 0);

            MemorySegment aSeg = arena.allocate((long) m * n * 8);
            MemorySegment sSeg = arena.allocate((long) Math.max(1, k) * 8);
            MemorySegment uSeg = arena.allocate((long) Math.max(1, uSize) * 8);
            MemorySegment vtSeg = arena.allocate((long) Math.max(1, vtSize) * 8);
            MemorySegment iworkSeg = arena.allocate((long) Math.max(1, 8 * k) * 4);
            MemorySegment infoSeg = arena.allocate(4);
            MemorySegment mSeg = arena.allocate(4);
            MemorySegment nSeg = arena.allocate(4);
            MemorySegment ldaSeg = arena.allocate(4);
            MemorySegment lduSeg = arena.allocate(4);
            MemorySegment ldvtSeg = arena.allocate(4);
            mSeg.set(ValueLayout.JAVA_INT, 0, m);
            nSeg.set(ValueLayout.JAVA_INT, 0, n);
            ldaSeg.set(ValueLayout.JAVA_INT, 0, lda);
            lduSeg.set(ValueLayout.JAVA_INT, 0, ldu);
            ldvtSeg.set(ValueLayout.JAVA_INT, 0, ldvt);

            MemorySegment workQuery = arena.allocate(8);
            MemorySegment lworkSeg = arena.allocate(4);
            lworkSeg.set(ValueLayout.JAVA_INT, 0, -1);
            infoSeg.set(ValueLayout.JAVA_INT, 0, 0);
            DGESDD.invoke(jobz, mSeg, nSeg, aSeg, ldaSeg, sSeg, uSeg, lduSeg, vtSeg, ldvtSeg,
                    workQuery, lworkSeg, iworkSeg, infoSeg);
            int info = infoSeg.get(ValueLayout.JAVA_INT, 0);
            if (info != 0) {
                throw new IllegalStateException("dgesdd workspace query failed, info=" + info);
            }
            int lwork = (int) workQuery.get(ValueLayout.JAVA_DOUBLE, 0);
            if (lwork < 1) {
                lwork = 1;
            }

            MemorySegment.copy(aCol, 0, aSeg, ValueLayout.JAVA_DOUBLE, 0, m * n);
            MemorySegment workSeg = arena.allocate((long) lwork * 8);
            lworkSeg.set(ValueLayout.JAVA_INT, 0, lwork);
            infoSeg.set(ValueLayout.JAVA_INT, 0, 0);
            DGESDD.invoke(jobz, mSeg, nSeg, aSeg, ldaSeg, sSeg, uSeg, lduSeg, vtSeg, ldvtSeg,
                    workSeg, lworkSeg, iworkSeg, infoSeg);
            info = infoSeg.get(ValueLayout.JAVA_INT, 0);
            if (info != 0) {
                throw new IllegalStateException("dgesdd failed, info=" + info);
            }

            double[] s = new double[k];
            MemorySegment.copy(sSeg, ValueLayout.JAVA_DOUBLE, 0, s, 0, k);

            int uCols = fullMatrices ? m : k;
            double[] uFlat = new double[uSize];
            MemorySegment.copy(uSeg, ValueLayout.JAVA_DOUBLE, 0, uFlat, 0, uSize);
            double[] u = new double[m * uCols];
            for (int j = 0; j < uCols; j++) {
                for (int i = 0; i < m; i++) {
                    u[i * uCols + j] = uFlat[j * ldu + i];
                }
            }

            int vtRows = fullMatrices ? n : k;
            double[] vtFlat = new double[vtSize];
            MemorySegment.copy(vtSeg, ValueLayout.JAVA_DOUBLE, 0, vtFlat, 0, vtSize);
            double[] vt = new double[vtRows * n];
            for (int j = 0; j < n; j++) {
                for (int i = 0; i < vtRows; i++) {
                    vt[i * n + j] = vtFlat[j * ldvt + i];
                }
            }

            return new SvdResult(u, s, vt);
        } catch (Throwable t) {
            if (t instanceof IllegalStateException) {
                throw (IllegalStateException) t;
            }
            throw new IllegalStateException("dgesdd failed: " + t.getMessage(), t);
        }
    }

    /**
     * Single-precision SVD via LAPACK sgesdd: A = U * diag(s) * VT.
     */
    public static SvdResultF sgesdd(float[] a, int m, int n, boolean fullMatrices) {
        if (INIT_ERROR != null || SGESDD == null) {
            throw new IllegalStateException("LAPACK sgesdd not available: " + INIT_ERROR);
        }
        if (a.length < m * n) {
            throw new IllegalArgumentException("Array size mismatch");
        }
        int k = Math.min(m, n);
        int lda = Math.max(1, m);
        int ldu = Math.max(1, m);
        int ldvt = fullMatrices ? Math.max(1, n) : Math.max(1, k);
        int uSize = fullMatrices ? m * m : m * k;
        int vtSize = fullMatrices ? n * n : k * n;

        float[] aCol = new float[m * n];
        for (int i = 0; i < m; i++) {
            for (int j = 0; j < n; j++) {
                aCol[j * m + i] = a[i * n + j];
            }
        }

        try (Arena arena = Arena.ofConfined()) {
            MemorySegment jobz = arena.allocate(2);
            jobz.set(ValueLayout.JAVA_BYTE, 0, (byte) (fullMatrices ? 'A' : 'S'));
            jobz.set(ValueLayout.JAVA_BYTE, 1, (byte) 0);

            MemorySegment aSeg = arena.allocate((long) m * n * 4);
            MemorySegment sSeg = arena.allocate((long) Math.max(1, k) * 4);
            MemorySegment uSeg = arena.allocate((long) Math.max(1, uSize) * 4);
            MemorySegment vtSeg = arena.allocate((long) Math.max(1, vtSize) * 4);
            MemorySegment iworkSeg = arena.allocate((long) Math.max(1, 8 * k) * 4);
            MemorySegment infoSeg = arena.allocate(4);
            MemorySegment mSeg = arena.allocate(4);
            MemorySegment nSeg = arena.allocate(4);
            MemorySegment ldaSeg = arena.allocate(4);
            MemorySegment lduSeg = arena.allocate(4);
            MemorySegment ldvtSeg = arena.allocate(4);
            mSeg.set(ValueLayout.JAVA_INT, 0, m);
            nSeg.set(ValueLayout.JAVA_INT, 0, n);
            ldaSeg.set(ValueLayout.JAVA_INT, 0, lda);
            lduSeg.set(ValueLayout.JAVA_INT, 0, ldu);
            ldvtSeg.set(ValueLayout.JAVA_INT, 0, ldvt);

            MemorySegment workQuery = arena.allocate(8);
            MemorySegment lworkSeg = arena.allocate(4);
            lworkSeg.set(ValueLayout.JAVA_INT, 0, -1);
            infoSeg.set(ValueLayout.JAVA_INT, 0, 0);
            SGESDD.invoke(jobz, mSeg, nSeg, aSeg, ldaSeg, sSeg, uSeg, lduSeg, vtSeg, ldvtSeg,
                    workQuery, lworkSeg, iworkSeg, infoSeg);
            int info = infoSeg.get(ValueLayout.JAVA_INT, 0);
            if (info != 0) {
                throw new IllegalStateException("sgesdd workspace query failed, info=" + info);
            }
            int lwork = (int) workQuery.get(ValueLayout.JAVA_FLOAT, 0);
            if (lwork < 1) {
                lwork = 1;
            }

            MemorySegment.copy(aCol, 0, aSeg, ValueLayout.JAVA_FLOAT, 0, m * n);
            MemorySegment workSeg = arena.allocate((long) lwork * 4);
            lworkSeg.set(ValueLayout.JAVA_INT, 0, lwork);
            infoSeg.set(ValueLayout.JAVA_INT, 0, 0);
            SGESDD.invoke(jobz, mSeg, nSeg, aSeg, ldaSeg, sSeg, uSeg, lduSeg, vtSeg, ldvtSeg,
                    workSeg, lworkSeg, iworkSeg, infoSeg);
            info = infoSeg.get(ValueLayout.JAVA_INT, 0);
            if (info != 0) {
                throw new IllegalStateException("sgesdd failed, info=" + info);
            }

            float[] s = new float[k];
            MemorySegment.copy(sSeg, ValueLayout.JAVA_FLOAT, 0, s, 0, k);

            int uCols = fullMatrices ? m : k;
            float[] uFlat = new float[uSize];
            MemorySegment.copy(uSeg, ValueLayout.JAVA_FLOAT, 0, uFlat, 0, uSize);
            float[] u = new float[m * uCols];
            for (int j = 0; j < uCols; j++) {
                for (int i = 0; i < m; i++) {
                    u[i * uCols + j] = uFlat[j * ldu + i];
                }
            }

            int vtRows = fullMatrices ? n : k;
            float[] vtFlat = new float[vtSize];
            MemorySegment.copy(vtSeg, ValueLayout.JAVA_FLOAT, 0, vtFlat, 0, vtSize);
            float[] vt = new float[vtRows * n];
            for (int j = 0; j < n; j++) {
                for (int i = 0; i < vtRows; i++) {
                    vt[i * n + j] = vtFlat[j * ldvt + i];
                }
            }

            return new SvdResultF(u, s, vt);
        } catch (Throwable t) {
            if (t instanceof IllegalStateException) {
                throw (IllegalStateException) t;
            }
            throw new IllegalStateException("sgesdd failed: " + t.getMessage(), t);
        }
    }

    /**
     * Checks if OpenBLAS is available and initialized.
     */
    public static boolean isAvailable() {
        return INIT_ERROR == null && SGEMM != null;
    }

    /**
     * Returns why OpenBLAS is unavailable, or null if available.
     */
    public static String getUnavailableReason() {
        return INIT_ERROR;
    }
}
