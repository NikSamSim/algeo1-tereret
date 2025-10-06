package algeo.modules;

public class Determinan {
    // Memastikan apakah matriks mseluruh elemennya bernilai nol kecuali elemen
    // diagonal
    private static boolean isDiagonalMatrix(Matriks matriks) {
        int n = matriks.getCol();
        for (int i = 0; i < n; i++) {
            for (int j = 0; j < n; j++) {
                if (i != j && !Matriks.isZero(matriks.data[i][j])) {
                    return false;
                }
            }
        }
        return true;
    }

    // Memastikan apakah matriks memiliki baris yang seluruh elemennya bernilai nol
    private static boolean hasZeroRow(Matriks matriks) {
        int n = matriks.getCol();
        int count = 0;
        for (int i = 0; i < n; i++) {
            for (int j = 0; j < n; j++) {
                if (Matriks.isZero(matriks.data[i][j])) {
                    count++;
                }
            }
            if (count == n) {
                return true;
            } else {
                count = 0;
            }
        }
        return false;
    }

    // Memastikan apakah matriks memiliki kolom yang seluruh elemennya bernilai nol
    private static boolean hasZeroColumn(Matriks matriks) {
        int n = matriks.getCol();
        int count = 0;
        for (int j = 0; j < n; j++) {
            for (int i = 0; i < n; i++) { // Akses berdasarkan kolom
                if (Matriks.isZero(matriks.data[i][j])) {
                    count++;
                }
            }
            if (count == n) {
                return true;
            } else {
                count = 0;
            }
        }
        return false;
    }

    // Memastikan apakah matriks adalah matriks segitiga atas
    private static boolean isUpperTriangular(Matriks matriks) {
        int n = matriks.getCol();
        // Cek semua elemen di bawah diagonal
        for (int i = 0; i < n; i++) {
            for (int j = 0; j < i; j++) {
                if (!Matriks.isZero(matriks.data[i][j])) {
                    return false;
                }
            }
        }
        return true;
    }

    // Memastikan apakah matriks adalah matriks segitiga bawah
    private static boolean isLowerTriangular(Matriks matriks) {
        int n = matriks.getCol();
        // Cek semua elemen di atas diagonal
        for (int i = 0; i < n - 1; i++) {
            for (int j = i + 1; j < n; j++) {
                if (!Matriks.isZero(matriks.data[i][j])) {
                    return false;
                }
            }
        }
        return true;
    }

    public static double determinanKofaktor(Matriks matriks) {
        if (!Matriks.isSquareMatrix(matriks)) {
            System.out.println("Matriks tidak memiliki determinan\n");
            return -1;
        }

        if (hasZeroRow(matriks) || hasZeroColumn(matriks)) {
            return 0;
        }

        int n = matriks.getCol();
        double determinan = 0;

        for (int j = 0; j < n; j++) {
            double kofaktor = hitungKofaktor(matriks, 0, j);
            determinan += matriks.data[0][j] * kofaktor;
        }

        return determinan;
    }

    public static double hitungKofaktor(Matriks matriks, int baris, int kolom) {
        int n = matriks.getCol();

        if (n == 1) {
            return 1;
        }

        // Buat submatriks (minor)
        Matriks sub_matriks = buatSubMatriks(matriks, baris, kolom);

        // Hitung determinan minor
        double minor = determinanKofaktor(sub_matriks);

        // Kofaktor = (-1)^(baris+kolom) × minor
        double tanda = Math.pow(-1, baris + kolom);
        return tanda * minor;
    }

    // Fungsi untuk membuat submatriks dengan menghapus baris i dan kolom j
    public static Matriks buatSubMatriks(Matriks matriks, int baris_hapus, int kolom_hapus) {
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

    // Fungsi untuk membuat matriks kofaktor lengkap
    public static Matriks buatMatriksKofaktor(Matriks matriks) {
        int n = matriks.getCol();
        Matriks matriks_kofaktor = new Matriks(n, n);

        // Hitung kofaktor untuk setiap elemen
        for (int i = 0; i < n; i++) {
            for (int j = 0; j < n; j++) {
                matriks_kofaktor.data[i][j] = hitungKofaktor(matriks, i, j);
            }
        }

        return matriks_kofaktor;
    }

    // Fungsi untuk transpose matriks
    public static double[][] transposeMatriks(double[][] matriks) {
        int baris = matriks.length;
        int kolom = matriks[0].length;
        double[][] transpose = new double[kolom][baris];

        for (int i = 0; i < baris; i++) {
            for (int j = 0; j < kolom; j++) {
                transpose[j][i] = matriks[i][j];
            }
        }

        return transpose;
    }

    // Menghitng determinan
    public static double determinanReduksi(Matriks matriks) {
        // Memvalidasi bentuk matriks
        if (!Matriks.isSquareMatrix(matriks)) {
            return -1;
        }

        // Mengambil ukuran matriks
        int n = matriks.getCol();
        double det = 1.0;

        // EDGE CASES
        if (isDiagonalMatrix(matriks) || isUpperTriangular(matriks) || isLowerTriangular(matriks)) {
            for (int i = 0; i < n; i++) {
                det *= matriks.data[i][i];
            }
            return det;
        } else if (hasZeroRow(matriks) || hasZeroColumn(matriks)) {
            return 0;
        }

        if (n == 1) {
            return matriks.data[0][0];
        } else if (n == 2) {
            return matriks.data[0][0] * matriks.data[1][1] - matriks.data[0][1] * matriks.data[1][0];
        } else {
            Matriks temp = Matriks.copy(matriks);
            int swap_count = 0;

            for (int i = 0; i < n; i++) {
                int pivot_row = i;
                // Cari baris dengan elemen terbesar di kolom i
                for (int k = i + 1; k < n; k++) {
                    if (Math.abs(temp.data[k][i]) > Math.abs(temp.data[pivot_row][i])) {
                        pivot_row = k;
                    }
                }

                // Jika pivot adalah nol, matrix singular
                if (Matriks.isZero(temp.data[pivot_row][i])) {
                    return 0.0;
                }

                // Swap rows jika pivot tidak berada pada kolom seharusnya
                if (pivot_row != i) {
                    temp.swapRows(i, pivot_row);
                    swap_count++;
                }

                // Memperbarui determinan dengan pivot
                det *= temp.data[i][i];

                // Eliminasi sehingga baris di bawha diagonal utama menjadi nol
                for (int k = i + 1; k < n; k++) {
                    if (!Matriks.isZero(temp.data[k][i])) {
                        // Hitung faktor
                        double factor = temp.data[k][i] / temp.data[i][i];
                        // Mengambil baris pivot
                        double[] pivot_row_array = temp.getRowArray(i);
                        // Meurangi: baris[k] = baris[k] - factor × baris_pivot
                        temp.subtractRowMultiple(k, pivot_row_array, factor);
                    }
                }
            }

            if (swap_count % 2 == 1) {
                det = -det;
            }

            return det;
        }
    }
}
