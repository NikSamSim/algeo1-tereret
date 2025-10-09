package algeo.modules;

public class Matriks_Balikan {
    // Memastikan matriks adalah matriks identitas
    private static boolean checkIdentity(Matriks matriks) {
        int n = matriks.getCol();
        for (int i = 0; i < n; i++) {
            for (int j = 0; j < n; j++) {
                if (i == j) {
                    if (matriks.data[i][j] != 1) {
                        return false;
                    }
                } else {
                    if (matriks.data[i][j] != 0) {
                        return false;
                    }
                }
            }
        }
        return true;
    }

    // Mencetak dua matriks bersebelahan
    public static void printTwoMatrix(Matriks matriksKiri, Matriks matriksKanan) {
        int baris = matriksKiri.getRow();

        for (int i = 0; i < baris; i++) {
            for (int j = 0; j < matriksKiri.getCol(); j++) {
                System.out.print(String.format("%-8.3f", matriksKiri.data[i][j]));
            }

            System.out.print(" | ");

            for (int j = 0; j < matriksKanan.getCol(); j++) {
                System.out.print(String.format("%-8.3f", matriksKanan.data[i][j]));
            }

            System.out.println();
        }
    }

    // ===== BALIKAN DENGAN METODE ELIMINASI =====
    public static Matriks balikanEliminasi(Matriks matriks) {
        if (!Matriks.isSquareMatrix(matriks)) {
            System.out.println("Matriks harus persegi untuk memiliki inverse.");
            return null;
        }

        System.out.println("\n" + "=".repeat(60));
        System.out.println("INVERSE DENGAN METODE ELIMINASI GAUSS-JORDAN");
        System.out.println("=".repeat(60));

        int n = matriks.getCol();
        Matriks result = Matriks.identity(n); // Matriks yang akan menjadi hasil awalnya dari matriks identitas
        Matriks temp = Matriks.copy(matriks);

        System.out.println("\nMatriks Awal: ");
        printTwoMatrix(temp, result);

        // ===== GAUSS-JORDAN ELIMINATION =====
        for (int i = 0; i < n; i++) {

            // ===== PIVOTING =====
            int pivot_row = i;
            for (int k = i + 1; k < n; k++) {
                if (Math.abs(temp.data[k][i]) > Math.abs(temp.data[pivot_row][i])) {
                    pivot_row = k;
                }
            }

            // ===== SINGULAR CHECK =====
            if (Matriks.isZero(temp.data[pivot_row][i])) {
                temp.printMatriks();
                System.out.println("Matriks menjadi singular saat proses eliminasi. Matriks tidak memiliki inverse.");
                return null;
            }

            // ===== ROW SWAP =====
            if (pivot_row != i) {
                temp.swapRows(i, pivot_row);
                result.swapRows(i, pivot_row);
                System.out.println("\nTukar R" + (i + 1) + " dengan R" + (pivot_row + 1) + ":");
                printTwoMatrix(temp, result);
            }

            // ===== DIAGONAL NORMALIZATION =====
            double scalar = temp.data[i][i];
            if (!Matriks.isZero(scalar - 1.0)) {
                temp.divideRow(i, scalar);
                result.divideRow(i, scalar);
                System.out.printf("\nKalikan R%d dengan %.3f\n", (i + 1), scalar);
                printTwoMatrix(temp, result);
            }

            // ===== FORWARD ELIMINATION (Baris di BAWAH) =====
            for (int k = i + 1; k < n; k++) {
                if (!Matriks.isZero(temp.data[k][i])) {
                    double factor = temp.data[k][i];

                    double[] pivot_row_array_temp = temp.getRowArray(i);
                    double[] pivot_row_array_result = result.getRowArray(i);

                    temp.subtractRowMultiple(k, pivot_row_array_temp, factor);
                    result.subtractRowMultiple(k, pivot_row_array_result, factor);
                    System.out.printf("\nKurangi R%d dengan %.3f*R%d\n", (k + 1), factor, (i + 1));
                    printTwoMatrix(temp, result);
                }
            }

            // BACKWARD ELIMINATION (Baris di ATAS) =====
            for (int k = i - 1; k >= 0; k--) {
                if (!Matriks.isZero(temp.data[k][i])) {
                    double factor = temp.data[k][i];

                    double[] pivot_row_temp = temp.getRowArray(i);
                    double[] pivot_row_result = result.getRowArray(i);

                    temp.subtractRowMultiple(k, pivot_row_temp, factor);
                    result.subtractRowMultiple(k, pivot_row_result, factor);
                    System.out.printf("\nKurangi R%d dengan %.3f*R%d\n", (k + 1), factor, (i + 1));
                    printTwoMatrix(temp, result);
                }
            }
        }

        if (Matriks_Balikan.checkIdentity(temp)) {
            return result;
        } else {
            return null;
        }

    }

    // ===== BALIKAN DENGAN METODE ELIMINASI (TANPA MENAMPILKAN LANGKAH-LANGKAH)
    // =====
    public static Matriks balikanEliminasiSilent(Matriks matriks) {
        if (!Matriks.isSquareMatrix(matriks)) {
            return null;
        }

        int n = matriks.getCol();
        Matriks result = Matriks.identity(n); // Matriks yang akan menjadi hasil awalnya dari matriks identitas
        Matriks temp = Matriks.copy(matriks);

        // ===== GAUSS-JORDAN ELIMINATION =====
        for (int i = 0; i < n; i++) {

            // ===== PIVOTING =====
            int pivot_row = i;
            for (int k = i + 1; k < n; k++) {
                if (Math.abs(temp.data[k][i]) > Math.abs(temp.data[pivot_row][i])) {
                    pivot_row = k;
                }
            }

            // ===== SINGULAR CHECK =====
            if (Matriks.isZero(temp.data[pivot_row][i])) {
                return null;
            }

            // ===== ROW SWAP =====
            if (pivot_row != i) {
                temp.swapRows(i, pivot_row);
                result.swapRows(i, pivot_row);
            }

            // ===== DIAGONAL NORMALIZATION =====
            double scalar = temp.data[i][i];
            if (!Matriks.isZero(scalar - 1.0)) {
                temp.divideRow(i, scalar);
                result.divideRow(i, scalar);
            }

            // ===== FORWARD ELIMINATION =====
            for (int k = i + 1; k < n; k++) {
                if (!Matriks.isZero(temp.data[k][i])) {
                    double factor = temp.data[k][i];

                    double[] pivot_row_array_temp = temp.getRowArray(i);
                    double[] pivot_row_array_result = result.getRowArray(i);

                    temp.subtractRowMultiple(k, pivot_row_array_temp, factor);
                    result.subtractRowMultiple(k, pivot_row_array_result, factor);
                    System.out.printf("\nKurangi R%d dengan %.3f*R%d\n", (k + 1), factor, (i + 1));
                    printTwoMatrix(temp, result);
                }
            }

            // BACKWARD ELIMINATION =====
            for (int k = i - 1; k >= 0; k--) {
                if (!Matriks.isZero(temp.data[k][i])) {
                    double factor = temp.data[k][i];

                    double[] pivot_row_temp = temp.getRowArray(i);
                    double[] pivot_row_result = result.getRowArray(i);

                    temp.subtractRowMultiple(k, pivot_row_temp, factor);
                    result.subtractRowMultiple(k, pivot_row_result, factor);
                }
            }
        }

        if (Matriks_Balikan.checkIdentity(temp)) {
            return result;
        } else {
            return null;
        }

    }

    public static boolean verifyInverse(Matriks original, Matriks inverse) {
        if (original == null || inverse == null) {
            return false;
        }

        if (original.getCol() != inverse.getCol()) {
            return false;
        }

        // Hitung A × A⁻¹
        Matriks product = Matriks.multiply(original, inverse);

        // Cek apakah hasilnya identity
        return checkIdentity(product);
    }

    // ===== BALIKAN DENGAN METODE ADJOIN =====
    public static Matriks balikanAdjoin(Matriks matriks) {
        System.out.println("\n" + "=".repeat(60));
        System.out.println("INVERSE DENGAN METODE MATRIKS ADJOIN");
        System.out.println("=".repeat(60));

        System.out.println("\nMatriks Awal:");
        matriks.printMatriks();

        System.out.println("\n" + "-".repeat(60));
        System.out.println("MENGHITUNG DETERMINAN");
        System.out.println("-".repeat(60));

        double det = Determinan.determinanReduksiSilent(matriks);
        System.out.printf("det(A) = %.3f\n", det);

        if (Math.abs(det) < 1e-10) {
            System.out.println("\nMatriks singular (determinan = 0)");
            System.out.println("Matriks tidak memiliki invers!");
            return null;
        }

        System.out.println("\n" + "-".repeat(60));
        System.out.println("MENGHITUNG MATRIKS KOFAKTOR");
        System.out.println("-".repeat(60));
        System.out.println("Rumus: C[i][j] = (-1)^(i+j) × det(M[i][j])");
        System.out.println("       M[i][j] = minor (submatriks tanpa baris i dan kolom j)\n");

        Matriks kofaktor = Matriks.matriksKofaktor(matriks);
        System.out.println("Matriks Kofaktor:");
        kofaktor.printMatriks();

        System.out.println("\n" + "-".repeat(60));
        System.out.println("MENGHITUNG MATRIKS ADJOIN (TRANSPOSE KOFAKTOR)");
        System.out.println("-".repeat(60));
        System.out.println("Rumus: adj(A) = C^T (transpose dari matriks kofaktor)\n");

        Matriks adjoin = Matriks.transpose(kofaktor);
        System.out.println("Matriks Adjoin:");
        adjoin.printMatriks();

        System.out.println("\n" + "-".repeat(60));
        System.out.println("MENGHITUNG MATRIKS INVERS");
        System.out.println("-".repeat(60));
        System.out.println("Rumus: A⁻¹ = (1/det(A)) × adj(A)");
        System.out.printf("       A⁻¹ = (1/%.3f) × adj(A)\n", det);
        System.out.printf("       A⁻¹ = %.6f × adj(A)\n", 1.0 / det);

        int n = matriks.getCol();
        Matriks invers = new Matriks(n, n);

        // Invers = (1/det) × adj(A)
        for (int i = 0; i < n; i++) {
            for (int j = 0; j < n; j++) {
                invers.data[i][j] = adjoin.data[i][j] / det;
            }
        }

        System.out.println("\n" + "-".repeat(60));
        System.out.println("HASIL AKHIR - MATRIKS INVERS A⁻¹:");
        System.out.println("-".repeat(60));
        invers.printMatriks();

        return invers;
    }
}
