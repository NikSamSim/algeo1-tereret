package algeo.modules;

import java.util.ArrayList;
import java.util.List;

public class Method {

    // Eliminasi Gauss → REF
    public static EliminationResult gauss(Matriks M) {
        List<String> steps = new ArrayList<>();
        int rowM = 0, colM = 0;

        System.out.println("-".repeat(60));
        System.out.println("ELIMINASI GAUSS");
        System.out.println("-".repeat(60));

        while (rowM < M.getRow() && colM < M.getCol()) {
            // Cari pivot
            int pivotRow = rowM;
            while (pivotRow < M.getRow() && M.data[pivotRow][colM] == 0) {
                pivotRow++;
            }
            if (pivotRow == M.getRow()) {
                colM++;
                continue;
            }

            // Tukar baris
            if (pivotRow != rowM) {
                M.swapRows(rowM, pivotRow);
                steps.add("Tukar baris ke-" + (rowM + 1) + " dengan baris ke-" + (pivotRow + 1));
                steps.add(M.toString());
            }

            // Normalisasi baris pivot
            double pivotValue = M.data[rowM][colM];
            if (pivotValue != 0 && pivotValue != 1) {
                M.divideRow(rowM, pivotValue);
                steps.add("Kalikan baris ke-" + (rowM + 1) + " dengan " + String.format("%.3f", 1.0 / pivotValue));
                steps.add(M.toString());
            }

            // Eliminasi baris di bawah pivot
            for (int i = rowM + 1; i < M.getRow(); i++) {
                double factor = M.data[i][colM];
                if (factor != 0) {
                    M.subtractRowMultiple(i, M.getRowArray(rowM), factor);
                    steps.add("Tambahkan " + String.format("%.3f", -factor) + " kali baris ke-" + (rowM + 1)
                            + " ke baris ke-" + (i + 1));
                    steps.add(M.toString());
                }
            }

            rowM++;
            colM++;
        }

        return new EliminationResult(M, steps, "Gauss");
    }

    // Eliminasi Gauss-Jordan → RREF
    public static EliminationResult gaussJordan(Matriks M) {
        // Jalankan Gauss untuk dapatkan REF
        EliminationResult gaussRes = gauss(M);
        List<String> steps = new ArrayList<>(gaussRes.langkah);

        System.out.println("-".repeat(60));
        System.out.println("ELIMINASI GAUSS-JORDAN");
        System.out.println("-".repeat(60));

        // Eliminasi ke atas
        for (int i = M.getRow() - 1; i >= 0; i--) {
            // Cari kolom pivot
            int pivotCol = -1;
            for (int j = 0; j < M.getCol(); j++) {
                if (Math.abs(M.data[i][j] - 1.0) < 1e-9) {
                    pivotCol = j;
                    break;
                }
            }
            if (pivotCol == -1)
                continue;

            // Eliminasi ke atas
            for (int k = i - 1; k >= 0; k--) {
                double factor = M.data[k][pivotCol];
                if (factor != 0) {
                    M.subtractRowMultiple(k, M.getRowArray(i), factor);
                    steps.add("Tambahkan " + String.format("%.3f", -factor) + " kali baris ke-" + (i + 1)
                            + " ke baris ke-" + (k + 1));
                    steps.add(M.toString());
                }
            }
        }

        return new EliminationResult(M, steps, "Gauss-Jordan");
    }
}
