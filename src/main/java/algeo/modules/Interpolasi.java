package algeo.modules;

public class Interpolasi {
    // Menghasilkan Matriks berisi koefisien dari hasil perhitungan menggunakan
    // Gausse-Jordan
    // menggunakan metode interpolasi polinomial

    public static Matriks Interpolasi_Polinomial(Matriks titik2) {
        System.out.println("=== INTERPOLASI POLINOMIAL ===");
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

        EliminationResult result = Method.gaussJordan(matriks);

        Matriks ref = result.hasil;
        double[] nilai = ref.getColArray(matriks.getCol() - 1);

        // print polinomial akhir
        Matriks.printPolynomial(nilai);

        // Masih dalam bentuk array, ubah dulu ke matriks

        Matriks Jawaban = new Matriks(nilai.length, 1);
        for (int i = 0; i < nilai.length; i++) {
            Jawaban.data[i][0] = nilai[i];
        }

        return Jawaban;
    }

    public static double Nilai_Interpolasi_Polinomial(Matriks titik2, double x) {
        // masukkin nilai x ke persamaan yang didapatkan dari hasil interpolasi
        // polinomial

        Matriks coefficients = Interpolasi_Polinomial(titik2);
        double[] coefArray = coefficients.getColArray(0);

        // 1. Print Substitusi x
        Matriks.printPolynomial(coefArray);

        // 2. Print hasil perkalian tiap suku
        Matriks.printMultiplication(coefArray, x);

        // 3. Hitung hasil akhir f(x)
        double jawaban = 0.0;
        for (int i = 0; i < coefficients.getRow(); i++) {
            jawaban += coefficients.data[i][0] * Math.pow(x, i);
        }

        // 4. Print hasil akhir
        Matriks.printResult(coefArray, x);

        return jawaban;
    }

    public static Matriks Interpolasi_Spline_Bezier(Matriks titik2) {
        // n adalah jumlah segmen yang merupakan jumlah titik -1
        int n = titik2.getRow() - 1;

        // Matriks T Tridiagonal ukuran (n-1) x (n-1), (n-1) untuk mebcari titik kontrol
        // internal
        // Titik kontrol internal disebut C, C2, Cn-1

        Matriks T = new Matriks(n - 1, n - 1);
        Matriks Cx = new Matriks(n - 1, 1);
        Matriks Cy = new Matriks(n - 1, 1);

        // Isi matriks T (Diagonal utama = 4, sub dan super diagonal = 1)
        for (int i = 0; i < n - 1; i++) {
            if (i > 0)
                T.data[i][i - 1] = 1; // ini sub diagonal
            T.data[i][i] = 4; // ini diagonal utama
            if (i < n - 2)
                T.data[i][i + 1] = 1; // ini super diagonal
        }

        // Isi matriks kanan yang di persamaan

        for (int i = 0; i < n - 1; i++) {
            double[] sBefore = titik2.data[i];
            double[] sNow = titik2.data[i + 1];
            double[] sAfter = titik2.data[i + 2];

            if (i == 0) {
                Cx.data[i][0] = 6 * sNow[0] - sBefore[0];
                Cy.data[i][0] = 6 * sNow[1] - sBefore[1];
            }

            else if (i == n - 2) {
                Cx.data[i][0] = 6 * sNow[0] - sAfter[0];
                Cy.data[i][0] = 6 * sNow[1] - sAfter[1];
            }

            else {
                Cx.data[i][0] = 6 * sNow[0];
                Cy.data[i][0] = 6 * sNow[1];
            }
        }

        System.out.println("Matriks T (tridiagonal):");
        T.printMatriks(); // asumsikan ada method print() di class Matriks

        System.out.println("Matriks Cx:");
        Cx.printMatriks();

        System.out.println("Matriks Cy:");
        Cy.printMatriks();

        // Gabungin T dan Cx, Cy
        Matriks AugX = Matriks.augmented((T), Cx);
        Matriks AugY = Matriks.augmented((T), Cy);

        System.out.println("Augmented Matriks X [T|Cx]:");
        AugX.printMatriks();

        System.out.println("Augmented Matriks Y [T|Cy]:");
        AugY.printMatriks();

        // Selesaikan dengan gaussJordan
        EliminationResult jawabanX = Method.gaussJordan(AugX);
        EliminationResult jawabanY = Method.gaussJordan(AugY);

        System.out.println("Hasil eliminasi Gauss-Jordan X:");
        jawabanX.hasil.printMatriks();

        System.out.println("Hasil eliminasi Gauss-Jordan Y:");
        jawabanY.hasil.printMatriks();

        double[] bX = jawabanX.hasil.getColArray(AugX.getCol() - 1);
        double[] bY = jawabanY.hasil.getColArray(AugY.getCol() - 1);

        Matriks B = new Matriks(n - 1, 2);
        for (int i = 0; i < n - 1; i++) {
            B.data[i][0] = bX[i];
            B.data[i][1] = bY[i];
        }

        // Print matriks B (titik kontrol internal)
        System.out.println("Titik kontrol internal (B):");
        for (int i = 0; i < B.getRow(); i++) {
            System.out.println("C" + (i + 1) + " = (" + B.data[i][0] + ", " + B.data[i][1] + ")");
        }

        return B;
    }

}
