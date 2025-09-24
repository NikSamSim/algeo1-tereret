package algeo.modules;

public class Matriks {
    public double[][] data;
    public int row, col;

    public Matriks(int row, int col) {
        this.row = row;
        this.col = col;
        data = new double[row][col];
    }

    public Matriks(double[][] data) {
        this.row = data.length;
        this.col = data[0].length;
        this.data = data;
    }

    public int getRow() {
        return row;
    }

    public int getCol() {
        return col;
    }

    public double[] getRow(int r) {
        double[] rowData = new double[col];
        for (int j = 0; j < col; j++) {
            rowData[j] = data[r][j];
        }
        return rowData;
    }

    public double[] getCol(int c) {
        double[] colData = new double[row];
        for (int i = 0; i < row; i++) {
            colData[i] = data[i][c];
        }
        return colData;
    }

    public double[] getDiagonal() {
        int n = Math.min(row, col);
        double[] diagData = new double[n];
        for (int i = 0; i < n; i++) {
            diagData[i] = data[i][i];
        }
        return diagData;
    }

    public void printMatriks() {
        for (int i = 0; i < row; i++) {
            for (int j = 0; j < col; j++) {
                System.out.print(String.format("%.3f ", data[i][j]));
            }
            System.out.println();
        }
    }

    public void swapRows(int r1, int r2) {
        double[] temp = data[r1];
        data[r1] = data[r2];
        data[r2] = temp;
    }

    public void multiplyRow(int r, double scalar) {
        for (int j = 0; j < col; j++) {
            data[r][j] *= scalar;
        }
    }

    public void divideRow(int r, double scalar) {
        if (scalar != 0) {
            multiplyRow(r, 1.0/scalar);
        }
    }

    public void addRow(int r, double[] arr) {
        for (int j = 0; j < col && j < arr.length; j++) {
            data[r][j] += arr[j];
        }
    }

    public void substractRow(int r, double[] arr) {
        for (int j = 0; j < col && j < arr.length; j++) {
            data[r][j] -= arr[j];
        }
    }

    public void addRowMultiple(int r, double[] arr, double scalar) {
        for (int j = 0; j < col && j < arr.length; j++) {
            data[r][j] += arr[j] * scalar;
        }
    }

    public void substractRowMultiple(int r, double[] arr, double scalar) {
        for (int j = 0; j < col && j < arr.length; j++) {
            data[r][j] -= arr[j] * scalar;
        }
    }

    public void multiplyMatriksByScalar(double scalar) {
        for (int i = 0; i < row; i++) {
            for (int j = 0; j < col; j++) {
                data[i][j] *= scalar;
            }
        }
    }

    public static Matriks identity(int n) {
        Matriks I = new Matriks(n, n);
        for (int i = 0; i < n; i++) {
            for (int j = 0; j < n; j++) {
                if (i == j) {
                    I.data[i][j] = 1.0;
                } else {
                    I.data[i][j] = 0.0;
                }
            }
        }
        return I;
    }

    public static Matriks copy(Matriks M) {
        Matriks C = new Matriks(M.row, M.col);
        for (int i = 0; i < M.row; i++) {
            for (int j = 0; j < M.col; j++) {
                C.data[i][j] = M.data[i][j];
            }
        }
        return C;
    }

    public static Matriks transpose(Matriks M) {
        Matriks T = new Matriks(M.col, M.row);
        for (int i = 0; i < M.row; i++) {
            for (int j = 0; j < M.col; j++) {
                T.data[j][i] = M.data[i][j];
            }
        }
        return T;
    }

    public static Matriks add(Matriks A, Matriks B) {
        if (A.row != B.row || A.col != B.col) {
            throw new IllegalArgumentException("Dimensi matriks tidak sesuai untuk penjumlahan.");
        }
        Matriks C = new Matriks(A.row, A.col);
        for (int i = 0; i < A.row; i++) {
            for (int j = 0; j < A.col; j++) {
                C.data[i][j] = A.data[i][j] + B.data[i][j];
            }
        }
        return C;
    }

    public static Matriks subtract(Matriks A, Matriks B) {
        if (A.row != B.row || A.col != B.col) {
            throw new IllegalArgumentException("Dimensi matriks tidak sesuai untuk pengurangan.");
        }
        Matriks C = new Matriks(A.row, A.col);
        for (int i = 0; i < A.row; i++) {
            for (int j = 0; j < A.col; j++) {
                C.data[i][j] = A.data[i][j] - B.data[i][j];
            }
        }
        return C;
    }

    public static Matriks multiply(Matriks A, Matriks B) {
        if (A.col != B.row) {
            throw new IllegalArgumentException("Dimensi matriks tidak sesuai untuk perkalian.");
        }
        Matriks C = new Matriks(A.row, B.col);
        for (int i = 0; i < A.row; i++) {
            for (int j = 0; j < B.col; j++) {
                C.data[i][j] = 0.0;
                for (int k = 0; k < A.col; k++) {
                    C.data[i][j] += A.data[i][k] * B.data[k][j];
                }
            }
        }
        return C;
    }

    public static Matriks augmented(Matriks A, Matriks B) {
        if (A.row != B.row) {
            throw new IllegalArgumentException("Dimensi matriks tidak sesuai untuk augmentasi.");
        }
        Matriks C = new Matriks(A.row, A.col + B.col);
        for (int i = 0; i < A.row; i++) {
            for (int j = 0; j < A.col; j++) {
                C.data[i][j] = A.data[i][j];
            }
            for (int j = 0; j < B.col; j++) {
                C.data[i][A.col + j] = B.data[i][j];
            }
        }
        return C;
    }
}
