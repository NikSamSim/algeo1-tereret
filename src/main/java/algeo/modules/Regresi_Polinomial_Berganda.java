package algeo.modules;

import java.util.List;

public class Regresi_Polinomial_Berganda {

    public static Matriks regresiPolinomial(PolynomialFeatures pf, Matriks y) {
        Matriks X = pf.X;
        List<int[]> monomials = pf.monomials;

        System.out.println("Matriks X:");
        X.printMatriks();

        // X^T
        Matriks XT = Matriks.transpose(X);
        System.out.println("Matriks X^T:");
        XT.printMatriks();

        // X^T * X
        Matriks XTX = Matriks.multiply(XT, X);
        System.out.println("Matriks X^T * X:");
        XTX.printMatriks();

        // Invers dari X^T * X
        Matriks XTXInv = Matriks_Balikan.hitungBalikan(XTX);
        System.out.println("Invers (X^T * X)^-1:");
        XTXInv.printMatriks();

        // X^T * y
        Matriks XTy = Matriks.multiply(XT, y);
        System.out.println("Matriks X^T * y:");
        XTy.printMatriks();

        // beta = (X^T X)^(-1) * X^T * y
        Matriks beta = Matriks.multiply(XTXInv, XTy);
        System.out.println("Koefisien beta:");
        beta.printMatriks();

        // Print Persamaan
        String persamaan = buildPersamaan(beta, monomials);
        System.out.println("Persamaan regresi: " + persamaan);
        System.out.println("======================");

        return beta;
    }

    public static Matriks regresiPolinomial(Matriks dataX, Matriks y, int derajat) {
        // bikin pf langsung dari helper
        PolynomialFeatures pf = Regresi_Polinomial_Helper.buatMatriksX(dataX, derajat);
        // panggil fungsi utama biar ga duplikasi kode
        return regresiPolinomial(pf, y);
    }

    // Kembaliin fungsi dalam bentuk string, untuk output.
    public static String buildPersamaan(Matriks beta, List<int[]> monomials) {
        StringBuilder sb = new StringBuilder("y(x) = ");

        for (int i = 0; i < beta.getRow(); i++) {
            double coef = beta.data[i][0];
            int[] eksponen = monomials.get(i);

            if (coef == 0)
                continue; // lewati kalau koef nol

            // Tambahin tanda plus/minus
            if (sb.length() > 6 && coef > 0) {
                sb.append(" + ");
            } else if (coef < 0) {
                sb.append(" - ");
            }

            // Koefisien (tanpa tanda minus karena udah ditulis di atas)
            sb.append(String.format("%.4f", Math.abs(coef)));

            // Variabel dengan pangkat
            for (int j = 0; j < eksponen.length; j++) {
                int pangkat = eksponen[j];
                if (pangkat > 0) {
                    sb.append("*x").append(j + 1);
                    if (pangkat > 1) {
                        sb.append("^").append(pangkat);
                    }
                }
            }
        }

        return sb.toString();
    }

    // Fungsi untuk prediksi nilai y dengan input xt (array nilai variabel
    // independen)
    public static double prediksi(Matriks beta, List<int[]> monomials, double[] xt) {
        double yt = 0.0;

        for (int i = 0; i < beta.getRow(); i++) {
            double coef = beta.data[i][0];
            int[] eksponen = monomials.get(i);

            // Hitung nilai monomial = xt1^e1 * xt2^e2 * ... * xtk^ek
            double nilaiMonomial = 1.0;
            for (int j = 0; j < eksponen.length; j++) {
                nilaiMonomial *= Math.pow(xt[j], eksponen[j]);
            }

            yt += coef * nilaiMonomial;
        }

        return yt;
    }

}
