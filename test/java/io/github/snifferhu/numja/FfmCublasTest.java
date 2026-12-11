package io.github.snifferhu.numja;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIf;

import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for FFM cuBLAS sgemm integration.
 *
 * <p>These tests verify:
 * <ul>
 *   <li>Correctness: GPU result matches CPU reference within fp32 tolerance</li>
 *   <li>Performance: GPU vs CPU timing comparison</li>
 *   <li>Fallback: Graceful degradation when cuBLAS unavailable</li>
 * </ul>
 *
 * <p><b>Requires:</b> cuBLAS library available via {@code numja.cublas.lib} system
 * property or in system library paths. GPU access requires appropriate permissions.</p>
 */
class FfmCublasTest {

    private static final float RTOL = 1e-4f;  // Relative tolerance for fp32
    private static final float ATOL = 1e-3f;  // Absolute tolerance for fp32

    @Test
    void testSgemmCorrectnessSmall() {
        // Small test: 4x3 * 3x2 = 4x2
        int m = 4, k = 3, n = 2;
        float[] a = randomFloats(m * k, 42L);
        float[] b = randomFloats(k * n, 43L);
        float[] cGpu = new float[m * n];
        float[] cCpu = new float[m * n];

        // CPU reference
        NumjaMatmul.sgemm(a, b, cCpu, m, k, n);

        // GPU (if available)
        boolean gpuUsed;
        try {
            gpuUsed = NumjaMatmul.sgemm(a, b, cGpu, m, k, n, true);
        } catch (IllegalStateException e) {
            // GPU not available, skip
            System.out.println("GPU not available: " + e.getMessage());
            return;
        }

        assertTrue(gpuUsed, "GPU should have been used");
        assertArraysWithinTolerance(cCpu, cGpu, m * n, "Small matrix multiply");
    }

    @Test
    void testSgemmCorrectnessMedium() {
        // Medium test: 100x100 * 100x100 = 100x100
        int m = 100, k = 100, n = 100;
        float[] a = randomFloats(m * k, 100L);
        float[] b = randomFloats(k * n, 101L);
        float[] cGpu = new float[m * n];
        float[] cCpu = new float[m * n];

        NumjaMatmul.sgemm(a, b, cCpu, m, k, n);

        boolean gpuUsed;
        try {
            gpuUsed = NumjaMatmul.sgemm(a, b, cGpu, m, k, n, true);
        } catch (IllegalStateException e) {
            System.out.println("GPU not available: " + e.getMessage());
            return;
        }

        assertTrue(gpuUsed, "GPU should have been used");
        assertArraysWithinTolerance(cCpu, cGpu, m * n, "Medium matrix multiply");
    }

    @Test
    void testSgemmPerformance() throws Exception {
        // Performance test: 1000x1000 * 1000x1000 = 1000x1000
        int m = 1000, k = 1000, n = 1000;
        float[] a = randomFloats(m * k, 200L);
        float[] b = randomFloats(k * n, 201L);
        float[] c = new float[m * n];

        // Warmup
        for (int i = 0; i < 3; i++) {
            NumjaMatmul.sgemm(a, b, c, m, k, n);
        }

        // CPU timing
        long cpuStart = System.nanoTime();
        for (int i = 0; i < 5; i++) {
            NumjaMatmul.sgemm(a, b, c, m, k, n);
        }
        long cpuEnd = System.nanoTime();
        long cpuMedian = (cpuEnd - cpuStart) / 5;

        // GPU timing (if available)
        long gpuMedian = -1;
        try {
            // Warmup GPU
            for (int i = 0; i < 3; i++) {
                NumjaMatmul.sgemm(a, b, c, m, k, n, true);
            }

            long gpuStart = System.nanoTime();
            for (int i = 0; i < 5; i++) {
                NumjaMatmul.sgemm(a, b, c, m, k, n, true);
            }
            long gpuEnd = System.nanoTime();
            gpuMedian = (gpuEnd - gpuStart) / 5;
        } catch (IllegalStateException e) {
            System.out.println("GPU timing skipped: " + e.getMessage());
        }

        // Write results
        try (PrintWriter pw = new PrintWriter(new FileWriter("test/results/ffm-matmul-perf.csv"))) {
            pw.println("size_m,size_k,size_n,cpu_ms,gpu_ms,speedup");
            double cpuMs = cpuMedian / 1_000_000.0;
            double gpuMs = gpuMedian > 0 ? gpuMedian / 1_000_000.0 : -1;
            double speedup = gpuMs > 0 ? cpuMs / gpuMs : -1;
            pw.printf("%d,%d,%d,%.3f,%.3f,%.3f%n", m, k, n, cpuMs, gpuMs, speedup);
        }

        System.out.printf("CPU: %.3f ms, GPU: %.3f ms, Speedup: %.3fx%n",
                cpuMedian / 1_000_000.0,
                gpuMedian > 0 ? gpuMedian / 1_000_000.0 : -1.0,
                gpuMedian > 0 ? (cpuMedian / (double) gpuMedian) : -1.0);
    }

    @Test
    void testGpuUnavailableFallback() {
        // Test that we get a clear error when GPU is requested but unavailable
        // This test always passes if GPU is unavailable; if GPU is available,
        // we just verify the error path doesn't crash

        int m = 10, k = 10, n = 10;
        float[] a = randomFloats(m * k, 300L);
        float[] b = randomFloats(k * n, 301L);
        float[] c = new float[m * n];

        if (NumjaMatmul.isGpuAvailable()) {
            // GPU is available, just verify it works
            assertDoesNotThrow(() -> NumjaMatmul.sgemm(a, b, c, m, k, n, true));
        } else {
            // GPU is not available, verify clear error message
            IllegalStateException e = assertThrows(IllegalStateException.class,
                    () -> NumjaMatmul.sgemm(a, b, c, m, k, n, true));
            assertTrue(e.getMessage().contains("cuBLAS"),
                    "Error message should mention cuBLAS: " + e.getMessage());
        }
    }

    @Test
    void testDimensionValidation() {
        float[] a = new float[12];  // 3x4
        float[] b = new float[20];  // 4x5
        float[] c = new float[15];  // 3x5

        // Valid dimensions
        assertDoesNotThrow(() -> NumjaMatmul.sgemm(a, b, c, 3, 4, 5));

        // Invalid: a too small
        assertThrows(IllegalArgumentException.class,
                () -> NumjaMatmul.sgemm(a, b, c, 4, 4, 5));

        // Invalid: negative dimension
        assertThrows(IllegalArgumentException.class,
                () -> NumjaMatmul.sgemm(a, b, c, -1, 4, 5));
    }

    private static float[] randomFloats(int n, long seed) {
        Random rng = new Random(seed);
        float[] arr = new float[n];
        for (int i = 0; i < n; i++) {
            arr[i] = (float) rng.nextGaussian();
        }
        return arr;
    }

    private static void assertArraysWithinTolerance(float[] expected, float[] actual, int length, String message) {
        for (int i = 0; i < length; i++) {
            float exp = expected[i];
            float act = actual[i];
            float diff = Math.abs(exp - act);
            float tolerance = ATOL + RTOL * Math.abs(exp);
            if (diff > tolerance) {
                fail(String.format("%s: index %d expected %.6f, got %.6f, diff %.6f > tolerance %.6f",
                        message, i, exp, act, diff, tolerance));
            }
        }
    }
}
