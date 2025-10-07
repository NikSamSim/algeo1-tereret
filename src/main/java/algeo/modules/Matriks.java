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

    // Mengembalikan jumlah baris matriks
    public int getRow() {
        return row;
    }

    // Mengembalikan jumlah kolom matriks
    public int getCol() {
        return col;
    }

    // Mengembalikan array dari baris ke-r matriks
    public double[] getRowArray(int r) {
        double[] rowData = new double[col];
        for (int j = 0; j < col; j++) {
            rowData[j] = data[r][j];
        }
        return rowData;
    }

    // Mengembalikan array dari kolom ke-c matriks
    public double[] getColArray(int c) {
        double[] colData = new double[row];
        for (int i = 0; i < row; i++) {
            colData[i] = data[i][c];
        }
        return colData;
    }

    // Mengembalikan array dari elemen diagonal matriks
    public double[] getDiagonal() {
        int n = Math.min(row, col);
        double[] diagData = new double[n];
        for (int i = 0; i < n; i++) {
            diagData[i] = data[i][i];
        }
        return diagData;
    }

    // Memastikan nilai nol
    public static boolean isZero(double value) {
        return Math.abs(value) == 0;
    }

    // Mengecek matriks persegi
    public static boolean isSquareMatrix(Matriks matriks) {
        return matriks.getRow() == matriks.getCol();
    }

    // Memvalidasi matriks persegi
    public static void validateSquareMatrix(Matriks matriks) {
        if (!isSquareMatrix(matriks)) {
            throw new IllegalArgumentException("Matriks harus persegi!");
        }
    }

    // Mencetak matriks
    public void printMatriks() {
        for (int i = 0; i < row; i++) {
            for (int j = 0; j < col; j++) {
                System.out.print(String.format("%.3f ", data[i][j]));
            }
            System.out.println();
        }
    }

    public void setRow(int r, double[] arr) {
        for (int j = 0; j < col; j++) {
            data[r][j] = arr[j];
        }
    }

    public void printSPL(double[] y) {
        if (row != col) {
            throw new IllegalArgumentException("Matriks harus persegi untuk SPL.");
        }
        for (int i = 0; i < row; i++) {
            StringBuilder sb = new StringBuilder();
            for (int j = 0; j < col; j++) {
                sb.append(String.format("%.3f*x^%d", data[i][j], col - j - 1));
                if (j < col - 1)
                    sb.append(" + ");
            }
            sb.append(String.format(" = %.3f", y[i]));
            System.out.println(sb.toString());
        }
    }

    // Mencetak polinomial dari koefisien
    public static void printPolynomial(double[] coefficients) {
        StringBuilder sb = new StringBuilder();
        int n = coefficients.length;
        for (int i = 0; i < n; i++) {
            sb.append(String.format("%.3f*x^%d", coefficients[i], n - i - 1));
            if (i < n - 1)
                sb.append(" + ");
        }
        System.out.println(sb.toString());
    }

    public static void printSubstitute(double[] coefficients, double x) {
        System.out.println("=== SUBSTITUSIKAN X ===");
        System.out.print("Substitusi x = " + x + " ke polinomial: ");
        for (int i = 0; i < coefficients.length; i++) {
            System.out.print(String.format("%.3f*(%.3f)^%d", coefficients[i], x, coefficients.length - i - 1));
            if (i < coefficients.length - 1)
                System.out.print(" + ");
        }
        System.out.println();
    }

    public static void printMultiplication(double[] coefficients, double x) {
        System.out.println("=== HITUNG PERKALIAN ===");
        double[] temp = new double[coefficients.length];
        for (int i = 0; i < coefficients.length; i++) {
            temp[i] = coefficients[i] * Math.pow(x, coefficients.length - i - 1);
            System.out.println(
                    String.format("%.3f * %.3f^(%d) = %.3f", coefficients[i], x, coefficients.length - i - 1, temp[i]));
        }
    }

    public static void printResult(double[] coefficients, double x) {
        System.out.println("=== HASIL AKHIR ===");
        double result = 0.0;
        for (int i = 0; i < coefficients.length; i++) {
            result += coefficients[i] * Math.pow(x, i);
        }
        System.out.printf("f(%.2f) = %.3f%n", x, result);
        ;
    }

    // Menukar dua baris matriks
    public void swapRows(int r1, int r2) {
        double[] temp = data[r1];
        data[r1] = data[r2];
        data[r2] = temp;
    }

    // Mengalikan baris ke-r dengan skalar
    public void multiplyRow(int r, double scalar) {
        for (int j = 0; j < col; j++) {
            data[r][j] *= scalar;
        }
    }

    // Membagi baris ke-r dengan skalar
    public void divideRow(int r, double scalar) {
        if (scalar != 0) {
            multiplyRow(r, 1.0 / scalar);
        }
    }

    // Menambahkan array ke baris ke-r matriks
    public void addRow(int r, double[] arr) {
        for (int j = 0; j < col && j < arr.length; j++) {
            data[r][j] += arr[j];
        }
    }

    // Mengurangkan array dari baris ke-r matriks
    public void subtractRow(int r, double[] arr) {
        for (int j = 0; j < col && j < arr.length; j++) {
            data[r][j] -= arr[j];
        }
    }

    // Menambahkan array yang dikalikan dengan skalar ke baris ke-r matriks
    public void addRowMultiple(int r, double[] arr, double scalar) {
        for (int j = 0; j < col && j < arr.length; j++) {
            data[r][j] += arr[j] * scalar;
        }
    }

    // Mengurangkan array yang dikalikan dengan skalar dari baris ke-r matriks
    public void subtractRowMultiple(int r, double[] arr, double scalar) {
        for (int j = 0; j < col && j < arr.length; j++) {
            data[r][j] -= arr[j] * scalar;
        }
    }

    // Mengalikan seluruh elemen matriks dengan skalar
    public void multiplyMatriksByScalar(double scalar) {
        for (int i = 0; i < row; i++) {
            for (int j = 0; j < col; j++) {
                data[i][j] *= scalar;
            }
        }
    }

    // Membuat matriks identitas berukuran n x n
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

    // Membuat salinan dari matriks M
    public static Matriks copy(Matriks M) {
        Matriks C = new Matriks(M.row, M.col);
        for (int i = 0; i < M.row; i++) {
            for (int j = 0; j < M.col; j++) {
                C.data[i][j] = M.data[i][j];
            }
        }
        return C;
    }

    // Membuat transpos dari matriks M
    public static Matriks transpose(Matriks M) {
        Matriks T = new Matriks(M.col, M.row);
        for (int i = 0; i < M.row; i++) {
            for (int j = 0; j < M.col; j++) {
                T.data[j][i] = M.data[i][j];
            }
        }
        return T;
    }

    // Menambahkan dua matriks A dan B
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

    // Mengurangkan matriks B dari matriks A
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

    // Mengalikan matriks A dengan matriks B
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

    // Menggabungkan matriks A dan B secara horizontal (augmentasi)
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

    // Representasi string dari matriks
    public String toString() {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < row; i++) {
            for (int j = 0; j < col; j++) {
                sb.append(String.format("%.3f ", data[i][j]));
            }
            sb.append("\n");
        }
        return sb.toString();
    }

    public static String toPolynomialString(double[] coef) {
        StringBuilder sb = new StringBuilder();
        for (int i = coef.length - 1; i >= 0; i--) {
            double c = coef[i];
            if (Math.abs(c) < 1e-9)
                continue; // skip kalau koef nol

            if (sb.length() > 0 && c >= 0)
                sb.append(" + ");
            else if (c < 0)
                sb.append(" - ");

            double absC = Math.abs(c);
            if (!(Math.abs(absC - 1.0) < 1e-9 && i > 0)) {
                sb.append(String.format("%.3f", absC));
            }

            if (i > 0) {
                sb.append("x");
                if (i > 1)
                    sb.append("^" + i);
            }
        }
        return sb.toString();
    }

    // Membuat matriks kofaktor lengkap
    public static Matriks matriksKofaktor(Matriks matriks) {
        int n = matriks.getCol();
        Matriks matriks_kofaktor = new Matriks(n, n);

        // Hitung kofaktor untuk setiap elemen
        System.out.println("\nPerhitungan Kofaktor:\n");

        for (int i = 0; i < n; i++) {
            for (int j = 0; j < n; j++) {
                double tanda = Math.pow(-1, i + j);
                Matriks minor = Matriks.subMatriks(matriks, i, j);
                double detMinor = Determinan.determinanKofaktor(minor);
                double kof = tanda * detMinor;

                System.out.printf("C[%d][%d]:\n", i, j);
                System.out.printf("  Tanda      = %+.0f\n", tanda);

                if (minor.getRow() == 1) {
                    System.out.printf("  Minor      = [%.3f]\n", minor.data[0][0]);
                } else if (minor.getRow() == 2) {
                    System.out.printf("  Minor      = matriks 2x2:\n");
                    System.out.print("               ");
                    for (int x = 0; x < minor.getRow(); x++) {
                        if (x > 0)
                            System.out.print("               ");
                        System.out.print("[ ");
                        for (int y = 0; y < minor.getCol(); y++) {
                            System.out.printf("%.3f ", minor.data[x][y]);
                        }
                        System.out.println("]");
                    }
                } else {
                    System.out.printf("  Minor      = matriks %dx%d\n", minor.getRow(), minor.getCol());
                }

                System.out.printf("  det(Minor) = %.3f\n", detMinor);
                System.out.printf("  Kofaktor   = %+.0f * %.3f = %.3f\n\n", tanda, detMinor, kof);

                matriks_kofaktor.data[i][j] = kof;
            }
        }

        return matriks_kofaktor;
    }

    public static double hitungKofaktor(Matriks matriks, int baris, int kolom) {
        int n = matriks.getCol();

        if (n == 1) {
            return 1;
        }

        // Buat submatriks (minor)
        Matriks sub_matriks = subMatriks(matriks, baris, kolom);

        // Hitung determinan minor
        double minor = Determinan.determinanKofaktor(sub_matriks);

        // Kofaktor = (-1)^(baris+kolom) × minor
        double tanda = Math.pow(-1, baris + kolom);
        return tanda * minor;
    }

    // Membuat submatriks dengan menghapus baris i dan kolom j
    public static Matriks subMatriks(Matriks matriks, int baris_hapus, int kolom_hapus) {
        int n = matriks.getCol();
        Matriks sub_matriks = new Matriks(n - 1, n - 1);

        int baris_sub = 0;
        // Loop untuk setiap baris matriks asli
        for (int i = 0; i < n; i++) {
            // Skip baris yang akan dihapus
            if (i == baris_hapus)
                continue;

            int kolom_sub = 0;
            // Loop untuk setiap kolom matriks asli
            for (int j = 0; j < n; j++) {
                // Skip kolom yang akan dihapus
                if (j == kolom_hapus)
                    continue;

                // Salin elemen ke submatriks
                sub_matriks.data[baris_sub][kolom_sub] = matriks.data[i][j];
                kolom_sub++;
            }
            baris_sub++;
        }

        return sub_matriks;
    }
}
