package io.github.snifferhu.numja;

import java.util.Arrays;

/**
 * 2D dense array with row-major storage (Phase 2 D N-dim foundation).
 *
 * <p>This class provides the minimal 2D array abstraction for validating
 * N-dimensional semantics before extending to ND. Storage is row-major:
 * element (i,j) is at index i*cols + j.</p>
 *
 * <p><b>Scope (T-NUMJA-20261215-01):</b>
 * <ul>
 *   <li>2D arrays only (no ND yet)</li>
 *   <li>Scalar Broadcasting only (array + scalar)</li>
 *   <li>No views/strided views (§14.1 ruled: don't do)</li>
 *   <li>No complete Broadcasting rules (simple cases only)</li>
 * </ul>
 */
public final class NumjaArray2D {

    private final float[] data;  // row-major: data[i*cols + j] = element(i,j)
    private final int rows;
    private final int cols;

    /**
     * Creates a 2D array from row-major data.
     *
     * @param data row-major elements, length must be rows*cols
     * @param rows number of rows
     * @param cols number of columns
     * @throws IllegalArgumentException if data.length != rows*cols
     */
    public NumjaArray2D(float[] data, int rows, int cols) {
        if (rows <= 0 || cols <= 0) {
            throw new IllegalArgumentException("Dimensions must be positive: rows=" + rows + ", cols=" + cols);
        }
        if (data.length != rows * cols) {
            throw new IllegalArgumentException(
                    "Data length mismatch: expected " + (rows * cols) + ", got " + data.length);
        }
        this.data = data;
        this.rows = rows;
        this.cols = cols;
    }

    /**
     * Creates a zero-filled 2D array.
     *
     * @param rows number of rows
     * @param cols number of columns
     */
    public NumjaArray2D(int rows, int cols) {
        this(new float[rows * cols], rows, cols);
    }

    /** Returns number of rows. */
    public int rows() { return rows; }

    /** Returns number of columns. */
    public int cols() { return cols; }

    /** Returns underlying row-major data (read-only view). */
    public float[] data() { return data; }

    /**
     * Gets element at (i,j).
     *
     * @param i row index
     * @param j column index
     * @return element value
     * @throws IndexOutOfBoundsException if i,j out of bounds
     */
    public float get(int i, int j) {
        checkBounds(i, j);
        return data[i * cols + j];
    }

    /**
     * Sets element at (i,j).
     *
     * @param i row index
     * @param j column index
     * @param value value to set
     * @throws IndexOutOfBoundsException if i,j out of bounds
     */
    public void set(int i, int j, float value) {
        checkBounds(i, j);
        data[i * cols + j] = value;
    }

    private void checkBounds(int i, int j) {
        if (i < 0 || i >= rows || j < 0 || j >= cols) {
            throw new IndexOutOfBoundsException(
                    "Index out of bounds: (" + i + "," + j + ") for " + rows + "x" + cols);
        }
    }

    /**
     * Element-wise addition: this + other.
     *
     * @param other 2D array of same shape
     * @return new array with element-wise sum
     * @throws IllegalArgumentException if shapes differ
     */
    public NumjaArray2D add(NumjaArray2D other) {
        if (rows != other.rows || cols != other.cols) {
            throw new IllegalArgumentException(
                    "Shape mismatch: " + rows + "x" + cols + " vs " + other.rows + "x" + other.cols);
        }
        float[] result = new float[data.length];
        for (int i = 0; i < data.length; i++) {
            result[i] = data[i] + other.data[i];
        }
        return new NumjaArray2D(result, rows, cols);
    }

    /**
     * Scalar addition (Broadcasting): this + scalar.
     *
     * @param scalar value to add to each element
     * @return new array with scalar added to each element
     */
    public NumjaArray2D add(float scalar) {
        float[] result = new float[data.length];
        for (int i = 0; i < data.length; i++) {
            result[i] = data[i] + scalar;
        }
        return new NumjaArray2D(result, rows, cols);
    }

    /**
     * Scalar multiplication (Broadcasting): this * scalar.
     *
     * @param scalar value to multiply each element
     * @return new array with scalar multiplied to each element
     */
    public NumjaArray2D mul(float scalar) {
        float[] result = new float[data.length];
        for (int i = 0; i < data.length; i++) {
            result[i] = data[i] * scalar;
        }
        return new NumjaArray2D(result, rows, cols);
    }

    /**
     * Element-wise multiplication: this * other.
     *
     * @param other 2D array of same shape
     * @return new array with element-wise product
     * @throws IllegalArgumentException if shapes differ
     */
    public NumjaArray2D mul(NumjaArray2D other) {
        if (rows != other.rows || cols != other.cols) {
            throw new IllegalArgumentException(
                    "Shape mismatch: " + rows + "x" + cols + " vs " + other.rows + "x" + other.cols);
        }
        float[] result = new float[data.length];
        for (int i = 0; i < data.length; i++) {
            result[i] = data[i] * other.data[i];
        }
        return new NumjaArray2D(result, rows, cols);
    }

    /**
     * Creates a deep copy.
     */
    public NumjaArray2D copy() {
        return new NumjaArray2D(Arrays.copyOf(data, data.length), rows, cols);
    }

    /**
     * Broadcasting addition: 2D + 1D (row vector).
     *
     * <p>The 1D vector is broadcast across all rows:
     * result[i][j] = this[i][j] + vec[j]</p>
     *
     * @param vec 1D vector of length cols
     * @return new array with broadcasted addition
     * @throws IllegalArgumentException if vec.length != cols
     */
    public NumjaArray2D add(float[] vec) {
        if (vec.length != cols) {
            throw new IllegalArgumentException(
                    "Broadcast shape mismatch: 2D has " + cols + " cols, vec has " + vec.length);
        }
        float[] result = new float[data.length];
        for (int i = 0; i < rows; i++) {
            int rowOffset = i * cols;
            for (int j = 0; j < cols; j++) {
                result[rowOffset + j] = data[rowOffset + j] + vec[j];
            }
        }
        return new NumjaArray2D(result, rows, cols);
    }

    /**
     * Broadcasting addition: 2D + 1D (column vector).
     *
     * <p>The 1D vector is broadcast across all columns:
     * result[i][j] = this[i][j] + vec[i]</p>
     *
     * @param vec 1D vector of length rows
     * @return new array with broadcasted addition
     * @throws IllegalArgumentException if vec.length != rows
     */
    public NumjaArray2D addCol(float[] vec) {
        if (vec.length != rows) {
            throw new IllegalArgumentException(
                    "Broadcast shape mismatch: 2D has " + rows + " rows, vec has " + vec.length);
        }
        float[] result = new float[data.length];
        for (int i = 0; i < rows; i++) {
            int rowOffset = i * cols;
            float vecVal = vec[i];
            for (int j = 0; j < cols; j++) {
                result[rowOffset + j] = data[rowOffset + j] + vecVal;
            }
        }
        return new NumjaArray2D(result, rows, cols);
    }

    /**
     * Broadcasting multiplication: 2D * 1D (row vector).
     *
     * @param vec 1D vector of length cols
     * @return new array with broadcasted multiplication
     */
    public NumjaArray2D mul(float[] vec) {
        if (vec.length != cols) {
            throw new IllegalArgumentException(
                    "Broadcast shape mismatch: 2D has " + cols + " cols, vec has " + vec.length);
        }
        float[] result = new float[data.length];
        for (int i = 0; i < rows; i++) {
            int rowOffset = i * cols;
            for (int j = 0; j < cols; j++) {
                result[rowOffset + j] = data[rowOffset + j] * vec[j];
            }
        }
        return new NumjaArray2D(result, rows, cols);
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append(rows).append('x').append(cols).append(" array:\n");
        for (int i = 0; i < rows; i++) {
            sb.append("[");
            for (int j = 0; j < cols; j++) {
                if (j > 0) sb.append(", ");
                sb.append(String.format("%.4f", get(i, j)));
            }
            sb.append("]\n");
        }
        return sb.toString();
    }
}
