package io.github.snifferhu.numja;

import org.junit.jupiter.api.Test;
import java.util.Random;
import static org.junit.jupiter.api.Assertions.*;

class NumjaArray2DTest {

    @Test
    void testConstruction() {
        float[] data = {1, 2, 3, 4, 5, 6};
        NumjaArray2D a = new NumjaArray2D(data, 2, 3);
        assertEquals(2, a.rows());
        assertEquals(3, a.cols());
        assertEquals(1.0f, a.get(0, 0));
        assertEquals(6.0f, a.get(1, 2));
    }

    @Test
    void testAddElementwise() {
        NumjaArray2D a = new NumjaArray2D(new float[]{1, 2, 3, 4}, 2, 2);
        NumjaArray2D b = new NumjaArray2D(new float[]{5, 6, 7, 8}, 2, 2);
        NumjaArray2D c = a.add(b);
        assertEquals(6.0f, c.get(0, 0));  // 1+5
        assertEquals(8.0f, c.get(0, 1));  // 2+6
        assertEquals(10.0f, c.get(1, 0)); // 3+7
        assertEquals(12.0f, c.get(1, 1)); // 4+8
    }

    @Test
    void testAddScalarBroadcasting() {
        NumjaArray2D a = new NumjaArray2D(new float[]{1, 2, 3, 4}, 2, 2);
        NumjaArray2D c = a.add(10.0f);
        assertEquals(11.0f, c.get(0, 0));
        assertEquals(12.0f, c.get(0, 1));
        assertEquals(13.0f, c.get(1, 0));
        assertEquals(14.0f, c.get(1, 1));
    }

    @Test
    void testMulScalarBroadcasting() {
        NumjaArray2D a = new NumjaArray2D(new float[]{1, 2, 3, 4}, 2, 2);
        NumjaArray2D c = a.mul(2.0f);
        assertEquals(2.0f, c.get(0, 0));
        assertEquals(4.0f, c.get(0, 1));
        assertEquals(6.0f, c.get(1, 0));
        assertEquals(8.0f, c.get(1, 1));
    }

    @Test
    void testShapeMismatchThrows() {
        NumjaArray2D a = new NumjaArray2D(new float[]{1, 2, 3, 4}, 2, 2);
        NumjaArray2D b = new NumjaArray2D(new float[]{1, 2, 3}, 1, 3);
        assertThrows(IllegalArgumentException.class, () -> a.add(b));
    }

    @Test
    void testPerformance1000x1000() {
        int n = 1000;
        float[] dataA = new float[n * n];
        float[] dataB = new float[n * n];
        Random rng = new Random(42);
        for (int i = 0; i < dataA.length; i++) {
            dataA[i] = (float) rng.nextGaussian();
            dataB[i] = (float) rng.nextGaussian();
        }
        NumjaArray2D a = new NumjaArray2D(dataA, n, n);
        NumjaArray2D b = new NumjaArray2D(dataB, n, n);

        // Warmup
        for (int i = 0; i < 3; i++) a.add(b);

        long start = System.nanoTime();
        for (int i = 0; i < 5; i++) a.add(b);
        long ns = System.nanoTime() - start;
        double ms = ns / 5 / 1_000_000.0;
        System.out.printf("1000x1000 add: %.3f ms%n", ms);
        assertTrue(ms < 100, "1000x1000 add should be < 100ms, got " + ms);
    }

    @Test
    void testScalarBroadcastingPerformance() {
        int n = 1000;
        float[] data = new float[n * n];
        Random rng = new Random(42);
        for (int i = 0; i < data.length; i++) data[i] = (float) rng.nextGaussian();
        NumjaArray2D a = new NumjaArray2D(data, n, n);

        // Warmup
        for (int i = 0; i < 3; i++) a.add(1.0f);

        long start = System.nanoTime();
        for (int i = 0; i < 5; i++) a.add(1.0f);
        long ns = System.nanoTime() - start;
        double ms = ns / 5 / 1_000_000.0;
        System.out.printf("1000x1000 scalar add: %.3f ms%n", ms);
        assertTrue(ms < 100, "1000x1000 scalar add should be < 100ms, got " + ms);
    }

    @Test
    void testAddRowVectorBroadcast() {
        // 2D + 1D row vector: vec[j] broadcast across rows
        NumjaArray2D a = new NumjaArray2D(new float[]{1, 2, 3, 4, 5, 6}, 2, 3);
        float[] vec = {10, 20, 30};
        NumjaArray2D c = a.add(vec);
        assertEquals(11.0f, c.get(0, 0));
        assertEquals(22.0f, c.get(0, 1));
        assertEquals(33.0f, c.get(0, 2));
        assertEquals(14.0f, c.get(1, 0));
        assertEquals(25.0f, c.get(1, 1));
        assertEquals(36.0f, c.get(1, 2));
    }

    @Test
    void testAddColVectorBroadcast() {
        // 2D + 1D column vector: vec[i] broadcast across columns
        NumjaArray2D a = new NumjaArray2D(new float[]{1, 2, 3, 4, 5, 6}, 2, 3);
        float[] vec = {10, 20};
        NumjaArray2D c = a.addCol(vec);
        assertEquals(11.0f, c.get(0, 0));
        assertEquals(12.0f, c.get(0, 1));
        assertEquals(13.0f, c.get(0, 2));
        assertEquals(24.0f, c.get(1, 0));
        assertEquals(25.0f, c.get(1, 1));
        assertEquals(26.0f, c.get(1, 2));
    }

    @Test
    void testMulRowVectorBroadcast() {
        NumjaArray2D a = new NumjaArray2D(new float[]{1, 2, 3, 4, 5, 6}, 2, 3);
        float[] vec = {2, 3, 4};
        NumjaArray2D c = a.mul(vec);
        assertEquals(2.0f, c.get(0, 0));
        assertEquals(6.0f, c.get(0, 1));
        assertEquals(12.0f, c.get(0, 2));
        assertEquals(8.0f, c.get(1, 0));
        assertEquals(15.0f, c.get(1, 1));
        assertEquals(24.0f, c.get(1, 2));
    }

    @Test
    void testVectorBroadcastShapeMismatchThrows() {
        NumjaArray2D a = new NumjaArray2D(new float[]{1, 2, 3, 4}, 2, 2);
        assertThrows(IllegalArgumentException.class, () -> a.add(new float[]{1, 2, 3}));
        assertThrows(IllegalArgumentException.class, () -> a.addCol(new float[]{1, 2, 3}));
        assertThrows(IllegalArgumentException.class, () -> a.mul(new float[]{1}));
    }

}
