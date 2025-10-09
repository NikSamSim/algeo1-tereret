package algeo.modules;

import java.util.ArrayList;
import java.util.List;

public class Interpolasi {

    // ===== INTERPOLASI POLINOMIAL =====
    public static EliminationResult interpolasiPolinomial(Matriks titik2) {
        System.out.println("\n" + "═".repeat(60));
        System.out.println("INTERPOLASI POLINOMIAL");
        System.out.println("═".repeat(60));

        List<String> steps = new ArrayList<>();

        Matriks matriks = new Matriks(titik2.getRow(), titik2.getRow() + 1);

        for (int i = 0; i < matriks.getRow(); i++) {
            for (int j = 0; j < matriks.getCol(); j++) {
                if (j != matriks.getCol() - 1) {
                    matriks.data[i][j] = Math.pow(titik2.data[i][0], j);
                } else {
                    matriks.data[i][j] = titik2.data[i][1];
                }
            }
        }
        steps.add("Matriks Vandermonde teraugmented:");
        steps.add(matriks.toString());

        EliminationResult result = Method.gaussJordan(matriks);
        steps.addAll(result.langkah);

        Matriks ref = result.hasil;
        double[] nilai = ref.getColArray(matriks.getCol() - 1);

        steps.add("Polinomial hasil:");
        steps.add(Matriks.toPolynomialString(nilai));

        // Simpan polinomial hasil ke bentuk matriks
        Matriks Jawaban = new Matriks(nilai.length, 1);
        for (int i = 0; i < nilai.length; i++) {
            Jawaban.data[i][0] = nilai[i];
        }

        return new EliminationResult(Jawaban, steps, "Interpolasi Polinomial Berganda");
    }

    public static double nilaiInterpolasiPolinomial(Matriks titik2, double x) {
        EliminationResult hasil = interpolasiPolinomial(titik2);

        double[] coefArray = hasil.hasil.getColArray(0);

        // Hitung f(x)
        double jawaban = 0.0;
        for (int i = 0; i < coefArray.length; i++) {
            jawaban += coefArray[i] * Math.pow(x, i);
        }

        // Tambah catatan hasil
        hasil.langkah.add("Evaluasi polinomial di x=" + String.format("%.3f", x));
        hasil.langkah.add("Hasil f(" + String.format("%.3f", x) + ") = " + String.format("%.6f", jawaban));

        // Print semua step di App.java
        for (String s : hasil.langkah) {
            System.out.println(s);
        }

        return jawaban;
    }

    // ===== INTERPOLASI SPLINE BEZIER =====
    public static EliminationResult interpolasiSplineBezier(Matriks titik2) {
        System.out.println("\n" + "═".repeat(60));
        System.out.println("INTERPOLASI SPLINE BEZIER");
        System.out.println("═".repeat(60));
        List<String> steps = new ArrayList<>();

        int n = titik2.getRow() - 1;

        Matriks T = new Matriks(n - 1, n - 1);
        Matriks Cx = new Matriks(n - 1, 1);
        Matriks Cy = new Matriks(n - 1, 1);

        for (int i = 0; i < n - 1; i++) {
            if (i > 0)
                T.data[i][i - 1] = 1;
            T.data[i][i] = 4;
            if (i < n - 2)
                T.data[i][i + 1] = 1;
        }
        steps.add("Matriks T:");
        steps.add(T.toString());

        for (int i = 0; i < n - 1; i++) {
            double[] sBefore = titik2.data[i];
            double[] sNow = titik2.data[i + 1];
            double[] sAfter = titik2.data[i + 2];

            if (i == 0) {
                Cx.data[i][0] = 6 * sNow[0] - sBefore[0];
                Cy.data[i][0] = 6 * sNow[1] - sBefore[1];
            } else if (i == n - 2) {
                Cx.data[i][0] = 6 * sNow[0] - sAfter[0];
                Cy.data[i][0] = 6 * sNow[1] - sAfter[1];
            } else {
                Cx.data[i][0] = 6 * sNow[0];
                Cy.data[i][0] = 6 * sNow[1];
            }
        }

        steps.add("Matriks Cx:");
        steps.add(Cx.toString());
        steps.add("Matriks Cy:");
        steps.add(Cy.toString());

        Matriks AugX = Matriks.augmented(T, Cx);
        Matriks AugY = Matriks.augmented(T, Cy);

        steps.add("Augmented Matriks X:");
        steps.add(AugX.toString());
        steps.add("Augmented Matriks Y:");
        steps.add(AugY.toString());

        EliminationResult jawabanX = Method.gaussJordan(AugX);
        EliminationResult jawabanY = Method.gaussJordan(AugY);

        steps.addAll(jawabanX.langkah);
        steps.addAll(jawabanY.langkah);

        double[] bX = jawabanX.hasil.getColArray(AugX.getCol() - 1);
        double[] bY = jawabanY.hasil.getColArray(AugY.getCol() - 1);

        Matriks B = new Matriks(n - 1, 2);
        for (int i = 0; i < n - 1; i++) {
            B.data[i][0] = bX[i];
            B.data[i][1] = bY[i];
        }

        steps.add("Titik kontrol internal:");
        for (int i = 0; i < B.getRow(); i++) {
            steps.add("C" + (i + 1) + " = (" +
                    String.format("%.3f", B.data[i][0]) + ", " +
                    String.format("%.3f", B.data[i][1]) + ")");
        }

        return new EliminationResult(B, steps, "Interpolasi Spline Bezier");
    }
}
