package io.github.snifferhu.numja.internal;

import java.lang.foreign.Arena;
import java.lang.foreign.FunctionDescriptor;
import java.lang.foreign.Linker;
import java.lang.foreign.MemorySegment;
import java.lang.foreign.SymbolLookup;
import java.lang.foreign.ValueLayout;
import java.lang.invoke.MethodHandle;

/**
 * FFM bindings to cuBLAS sgemm (single-precision general matrix multiply).
 *
 * <p>FFM downcall path to {@code cublasSgemm_v2} from libcublas.so.12, plus the
 * CUDA driver-API calls needed to move data between host and device. First step
 * of the FFM/GPU lever validation (D-NUMJA-20261211-01).</p>
 *
 * <p><b>Memory model:</b> cuBLAS operates on <em>device</em> pointers. Sequence:
 * cuInit → cuCtxCreate → cuMemAlloc → cuMemcpyHtoD → cublasSgemm_v2 (async)
 * → cuCtxSynchronize → cuMemcpyDtoH → cuMemFree.</p>
 *
 * <p><b>Row-major mapping:</b> C = A×B (row-major) via C^T = B^T×A^T, i.e.
 * sgemm(handle, N, N, n, m, k, alpha, B, n, A, k, beta, C, n).</p>
 *
 * <p><b>Library resolution:</b> system property {@code numja.cublas.lib}, then
 * common system paths, then LD_LIBRARY_PATH. If unavailable, {@link #isAvailable()}
 * returns false and {@link #getUnavailableReason()} explains the fix.</p>
 */
public final class FfmCublas {

    private static final ValueLayout.OfInt INT = ValueLayout.JAVA_INT;
    private static final ValueLayout.OfFloat FLOAT = ValueLayout.JAVA_FLOAT;
    private static final ValueLayout.OfLong LONG = ValueLayout.JAVA_LONG;
    private static final java.lang.foreign.AddressLayout ADDR = ValueLayout.ADDRESS;

    private static final MethodHandle CU_INIT;
    private static final MethodHandle CU_CTX_CREATE;
    private static final MethodHandle CU_MEM_ALLOC;
    private static final MethodHandle CU_MEMCPY_HTOD;
    private static final MethodHandle CU_MEMCPY_DTOH;
    private static final MethodHandle CU_MEM_FREE;
    private static final MethodHandle CU_CTX_SYNC;
    private static final MethodHandle CUBLAS_SGEMM;

    private static final MemorySegment CUBLAS_HANDLE;
    private static final String INIT_ERROR;

    static {
        MethodHandle cuInit = null, cuCtxCreate = null, cuMemAlloc = null;
        MethodHandle cuHtod = null, cuDtoh = null, cuFree = null, cuSync = null, sgemm = null;
        MemorySegment handle = null;
        String err = null;
        try {
            String libPath = resolveLibraryPath();
            SymbolLookup cublas = loadLibrary(libPath);
            SymbolLookup cuda = SymbolLookup.libraryLookup("libcuda.so.1", Arena.global());
            Linker linker = Linker.nativeLinker();

            cuInit = linker.downcallHandle(cuda.find("cuInit").orElseThrow(),
                    FunctionDescriptor.of(INT, INT));
            cuCtxCreate = linker.downcallHandle(cuda.find("cuCtxCreate_v2").orElseThrow(),
                    FunctionDescriptor.of(INT, ADDR, INT, INT));
            cuMemAlloc = linker.downcallHandle(cuda.find("cuMemAlloc_v2").orElseThrow(),
                    FunctionDescriptor.of(INT, ADDR, LONG));
            cuHtod = linker.downcallHandle(cuda.find("cuMemcpyHtoD_v2").orElseThrow(),
                    FunctionDescriptor.of(INT, LONG, LONG, LONG));
            cuDtoh = linker.downcallHandle(cuda.find("cuMemcpyDtoH_v2").orElseThrow(),
                    FunctionDescriptor.of(INT, LONG, LONG, LONG));
            cuFree = linker.downcallHandle(cuda.find("cuMemFree_v2").orElseThrow(),
                    FunctionDescriptor.of(INT, LONG));
            cuSync = linker.downcallHandle(cuda.find("cuCtxSynchronize").orElseThrow(),
                    FunctionDescriptor.of(INT));

            sgemm = linker.downcallHandle(cublas.find("cublasSgemm_v2").orElseThrow(),
                    FunctionDescriptor.of(INT, ADDR, INT, INT, INT, INT, INT,
                            ADDR, ADDR, INT, ADDR, INT, ADDR, ADDR, INT));

            // Initialize CUDA context (once, global)
            check((int) cuInit.invoke(0), "cuInit");
            MemorySegment ctxPtr = Arena.global().allocate(ADDR);
            check((int) cuCtxCreate.invoke(ctxPtr, 0, 0), "cuCtxCreate");

            // Create cuBLAS handle
            MethodHandle cublasCreate = linker.downcallHandle(
                    cublas.find("cublasCreate_v2").orElseThrow(),
                    FunctionDescriptor.of(INT, ADDR));
            MemorySegment handlePtr = Arena.global().allocate(ADDR);
            check(invoke(cublasCreate, handlePtr), "cublasCreate_v2");
            handle = handlePtr.get(ADDR, 0);
        } catch (Throwable t) {
            err = t.getMessage() == null ? t.toString() : t.getMessage();
        }
        CU_INIT = cuInit;
        CU_CTX_CREATE = cuCtxCreate;
        CU_MEM_ALLOC = cuMemAlloc;
        CU_MEMCPY_HTOD = cuHtod;
        CU_MEMCPY_DTOH = cuDtoh;
        CU_MEM_FREE = cuFree;
        CU_CTX_SYNC = cuSync;
        CUBLAS_SGEMM = sgemm;
        CUBLAS_HANDLE = handle;
        INIT_ERROR = err;
    }

    private FfmCublas() {
    }

    private static void check(int status, String op) {
        if (status != 0) {
            throw new IllegalStateException(op + " failed with status " + status);
        }
    }

    private static int invoke(MethodHandle h, Object... args) {
        try {
            return (int) h.invokeWithArguments(args);
        } catch (Throwable t) {
            throw new IllegalStateException("native call failed: " + t.getMessage(), t);
        }
    }

    private static String resolveLibraryPath() {
        String prop = System.getProperty("numja.cublas.lib");
        if (prop != null && !prop.isEmpty()) {
            return prop;
        }
        String[] commonPaths = {
            "/usr/local/cuda/lib64/libcublas.so",
            "/usr/lib/x86_64-linux-gnu/libcublas.so",
            "/usr/lib/libcublas.so",
        };
        for (String path : commonPaths) {
            if (new java.io.File(path).exists()) {
                return path;
            }
        }
        String ldPath = System.getenv("LD_LIBRARY_PATH");
        if (ldPath != null) {
            for (String dir : ldPath.split(":")) {
                java.io.File f = new java.io.File(dir, "libcublas.so.12");
                if (f.exists()) {
                    return f.getAbsolutePath();
                }
            }
        }
        return null;
    }

    private static SymbolLookup loadLibrary(String libPath) {
        try {
            if (libPath != null) {
                return SymbolLookup.libraryLookup(libPath, Arena.global());
            }
            String[] names = {"libcublas.so.12", "libcublas.so", "cublas"};
            for (String name : names) {
                try {
                    return SymbolLookup.libraryLookup(name, Arena.global());
                } catch (UnsatisfiedLinkError e) {
                    // try next
                }
            }
            throw new IllegalStateException(
                    "cuBLAS library not found. Set system property 'numja.cublas.lib' "
                    + "or ensure libcublas.so.12 is in LD_LIBRARY_PATH. "
                    + "For pip-installed cuBLAS: pip install nvidia-cublas-cu12");
        } catch (Throwable t) {
            throw new IllegalStateException(
                    "Failed to load cuBLAS library: " + t.getMessage() + ". "
                    + "Set system property 'numja.cublas.lib' to the full path of libcublas.so.12", t);
        }
    }

    /**
     * Single-precision matrix multiply C = A × B (row-major, fp32, device path).
     *
     * @param a m×k matrix (row-major)
     * @param b k×n matrix (row-major)
     * @param c m×n output (row-major, pre-allocated)
     * @param m rows of A and C
     * @param k cols of A / rows of B
     * @param n cols of B and C
     */
    public static void sgemm(float[] a, float[] b, float[] c, int m, int k, int n) {
        if (INIT_ERROR != null || CUBLAS_HANDLE == null || CUBLAS_HANDLE.address() == 0) {
            throw new IllegalStateException("cuBLAS not initialized: " + INIT_ERROR);
        }
        if (a.length < m * k || b.length < k * n || c.length < m * n) {
            throw new IllegalArgumentException("Array sizes do not match dimensions");
        }

        long dA = 0, dB = 0, dC = 0, dAlpha = 0, dBeta = 0;
        try {
            dA = allocDevice((long) m * k * 4);
            dB = allocDevice((long) k * n * 4);
            dC = allocDevice((long) m * n * 4);
            dAlpha = allocDevice(4);
            dBeta = allocDevice(4);

            try (Arena arena = Arena.ofConfined()) {
                MemorySegment aSeg = arena.allocate((long) m * k * 4);
                MemorySegment.copy(a, 0, aSeg, FLOAT, 0, m * k);
                check(invoke(CU_MEMCPY_HTOD, dA, aSeg.address(), (long) m * k * 4), "cuMemcpyHtoD A");

                MemorySegment bSeg = arena.allocate((long) k * n * 4);
                MemorySegment.copy(b, 0, bSeg, FLOAT, 0, k * n);
                check(invoke(CU_MEMCPY_HTOD, dB, bSeg.address(), (long) k * n * 4), "cuMemcpyHtoD B");

                MemorySegment alphaSeg = arena.allocate(4);
                alphaSeg.set(FLOAT, 0, 1.0f);
                check(invoke(CU_MEMCPY_HTOD, dAlpha, alphaSeg.address(), 4), "cuMemcpyHtoD alpha");

                MemorySegment betaSeg = arena.allocate(4);
                betaSeg.set(FLOAT, 0, 0.0f);
                check(invoke(CU_MEMCPY_HTOD, dBeta, betaSeg.address(), 4), "cuMemcpyHtoD beta");
            }

            // C^T = B^T × A^T => sgemm(n, m, k, B, n, A, k, C, n)
            int status = invoke(CUBLAS_SGEMM, 
                    CUBLAS_HANDLE, 0, 0, n, m, k,
                    MemorySegment.ofAddress(dAlpha), MemorySegment.ofAddress(dB), n,
                    MemorySegment.ofAddress(dA), k,
                    MemorySegment.ofAddress(dBeta), MemorySegment.ofAddress(dC), n);
            check(status, "cublasSgemm_v2");

            check(invoke(CU_CTX_SYNC), "cuCtxSynchronize");

            try (Arena arena = Arena.ofConfined()) {
                MemorySegment cSeg = arena.allocate((long) m * n * 4);
                check(invoke(CU_MEMCPY_DTOH, cSeg.address(), dC, (long) m * n * 4), "cuMemcpyDtoH C");
                MemorySegment.copy(cSeg, FLOAT, 0, c, 0, m * n);
            }
        } finally {
            freeDevice(dA);
            freeDevice(dB);
            freeDevice(dC);
            freeDevice(dAlpha);
            freeDevice(dBeta);
        }
    }

    private static long allocDevice(long bytes) {
        MemorySegment ptr = Arena.global().allocate(LONG);
        check(invoke(CU_MEM_ALLOC, ptr, bytes), "cuMemAlloc");
        return ptr.get(LONG, 0);
    }

    private static void freeDevice(long ptr) {
        if (ptr != 0) {
            try {
                CU_MEM_FREE.invoke(ptr);
            } catch (Throwable ignored) {
                // best effort
            }
        }
    }

    /** Whether cuBLAS loaded and initialized successfully. */
    public static boolean isAvailable() {
        return INIT_ERROR == null && CUBLAS_HANDLE != null && CUBLAS_HANDLE.address() != 0;
    }

    /** Why cuBLAS is unavailable, or null if available. */
    public static String getUnavailableReason() {
        return INIT_ERROR;
    }
}
