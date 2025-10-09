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

    // ===== DETERMINAN DENGAN METODE REDUKSI =====
    public static double determinanReduksi(Matriks matriks) {
        // Memvalidasi bentuk matriks
        if (!Matriks.isSquareMatrix(matriks)) {
            return -1;
        }

        // Mengambil ukuran matriks
        int n = matriks.getCol();
        double det = 1.0;

        System.out.println("\n" + "═".repeat(60));
        System.out.println("DETERMINAN DENGAN METODE REDUKSI BARIS");
        System.out.println("═".repeat(60));
        Matriks temp = Matriks.copy(matriks);
        int swap_count = 0;
        System.out.println("\nMatriks Awal:");
        temp.printMatriks();

        // EDGE CASES
        if (isDiagonalMatrix(matriks) || isUpperTriangular(matriks) || isLowerTriangular(matriks)) {
            for (int i = 0; i < n; i++) {
                det *= matriks.data[i][i];
            }
            return det;
        } else if (hasZeroRow(matriks) || hasZeroColumn(matriks)) {
            return 0;
        }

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
                System.out.println("\nTukar R" + (i + 1) + " dengan R" + (pivot_row + 1) + ":");
                temp.printMatriks();
            }

            // Memperbarui determinan dengan pivot
            det *= temp.data[i][i];

            // Eliminasi sehingga baris di bawah diagonal utama menjadi nol
            for (int k = i + 1; k < n; k++) {
                if (!Matriks.isZero(temp.data[k][i])) {
                    // Hitung faktor
                    double factor = temp.data[k][i] / temp.data[i][i];
                    // Mengambil baris pivot
                    double[] pivot_row_array = temp.getRowArray(i);
                    // Meurangi: baris[k] = baris[k] - factor × baris_pivot
                    System.out.printf("\nKurangi R%d dengan %.3f*R%d\n", (k + 1), factor, (i + 1));
                    temp.subtractRowMultiple(k, pivot_row_array, factor);
                    temp.printMatriks();
                }
            }
        }

        if (swap_count % 2 == 1) {
            det = -det;
        }

        return det;
    }

    // ===== DETERMINAN DENGAN METODE REDUKSI (TANPA LANGKAH-LANGKAH) =====
    public static double determinanReduksiSilent(Matriks matriks) {
        // Memvalidasi bentuk matriks
        if (!Matriks.isSquareMatrix(matriks)) {
            return -1;
        }

        // Mengambil ukuran matriks
        int n = matriks.getCol();
        double det = 1.0;
        Matriks temp = Matriks.copy(matriks);
        int swap_count = 0;
        ;

        // EDGE CASES
        if (isDiagonalMatrix(matriks) || isUpperTriangular(matriks) || isLowerTriangular(matriks)) {
            for (int i = 0; i < n; i++) {
                det *= matriks.data[i][i];
            }
            return det;
        } else if (hasZeroRow(matriks) || hasZeroColumn(matriks)) {
            return 0;
        }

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

            // Eliminasi sehingga baris di bawah diagonal utama menjadi nol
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

    // Menghitung kofaktor matriks
    public static double hitungKofaktor(Matriks matriks, int baris, int kolom) {
        int n = matriks.getCol();

        if (n == 1) {
            return 1;
        }

        // Buat submatriks (minor)
        Matriks sub_matriks = Matriks.subMatriks(matriks, baris, kolom);

        // Hitung determinan minor
        double minor = determinanKofaktorSilent(sub_matriks);

        // Kofaktor = (-1)^(baris+kolom) × minor
        double tanda = Math.pow(-1, baris + kolom);
        return tanda * minor;
    }

    // ===== DETERMINAN DENGAN METODE EKSPANSI KOFAKTOR =====
    public static double determinanKofaktor(Matriks matriks) {
        if (!Matriks.isSquareMatrix(matriks)) {
            System.out.println("Matriks tidak memiliki determinan\n");
            return -1;
        }

        if (hasZeroRow(matriks) || hasZeroColumn(matriks)) {
            System.out.println("Matriks memiliki baris/kolom nol, determinan = 0\n");
            return 0;
        }

        int n = matriks.getCol();

        // Tampilkan header
        System.out.println("\n" + "═".repeat(60));
        System.out.println("DETERMINAN DENGAN METODE EKSPANSI KOFAKTOR");
        System.out.println("═".repeat(60));

        // Tampilkan matriks awal
        System.out.println("\nMatriks Awal:");
        matriks.printMatriks();

        // Tampilkan rumus
        System.out.println("\nRumus: det(A) = Σ a[0][j] * C[0][j]");
        System.out.println("Ekspansi kofaktor sepanjang baris pertama\n");

        double determinan = 0;

        // Hitung setiap suku
        for (int j = 0; j < n; j++) {
            System.out.println("─".repeat(60));
            System.out.printf("Suku ke-%d: a[0][%d] * C[0][%d]\n", (j + 1), j, j);
            System.out.println("─".repeat(60));

            // Elemen
            double elemen = matriks.data[0][j];
            System.out.printf("Elemen     : a[0][%d] = %.3f\n", j, elemen);

            // Tanda
            double tanda = Math.pow(-1, j);
            System.out.printf("Tanda      : (-1)^%d = %+.0f\n", j, tanda);

            // Minor
            System.out.printf("\nMinor M[0][%d] (hapus baris 0, kolom %d):\n", j, j);
            Matriks minor = Matriks.subMatriks(matriks, 0, j);
            minor.printMatriks();

            // Hitung kofaktor (rekursif tanpa tampilan)
            double kofaktor = hitungKofaktor(matriks, 0, j);
            double detMinor = kofaktor / tanda;

            System.out.printf("\ndet(M[0][%d]) = %.3f\n", j, detMinor);
            System.out.printf("Kofaktor   : C[0][%d] = %+.0f * %.3f = %.3f\n",
                    j, tanda, detMinor, kofaktor);

            // Kontribusi
            double kontribusi = elemen * kofaktor;
            System.out.printf("Kontribusi : %.3f * %.3f = %.3f\n\n",
                    elemen, kofaktor, kontribusi);

            determinan += kontribusi;
        }

        // Hasil akhir
        System.out.println("HASIL AKHIR:");
        System.out.print("det(A) = ");

        for (int j = 0; j < n; j++) {
            double elemen = matriks.data[0][j];
            double kofaktor = hitungKofaktor(matriks, 0, j);
            double kontribusi = elemen * kofaktor;

            if (j > 0) {
                if (kontribusi >= 0) {
                    System.out.print(" + ");
                } else {
                    System.out.print(" ");
                }
            }
            System.out.printf("(%.3f)", kontribusi);
        }

        System.out.printf("\n       = %.3f\n", determinan);

        return determinan;
    }

    private static double determinanKofaktorSilent(Matriks matriks) {
        int n = matriks.getRow();

        if (n == 1) {
            return matriks.data[0][0];
        }

        double determinan = 0;
        for (int j = 0; j < n; j++) {
            double tanda = Math.pow(-1, j);
            Matriks minor = Matriks.subMatriks(matriks, 0, j);
            double detMinor = determinanKofaktorSilent(minor); // rekursi
            determinan += matriks.data[0][j] * tanda * detMinor;
        }

        return determinan;
    }

}
