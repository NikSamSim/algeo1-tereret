package algeo.modules;

import java.util.ArrayList;
import java.util.List;

public class Regresi_Polinomial_Berganda {

    public static List<String> steps = new ArrayList<>();

    public static Matriks regresiPolinomial(PolynomialFeatures pf, Matriks y) {
        steps.clear(); // reset steps setiap kali dipanggil

        Matriks X = pf.X;
        List<int[]> monomials = pf.monomials;

        steps.add("Matriks X:");
        steps.add(X.toString());

        // X^T
        Matriks XT = Matriks.transpose(X);
        steps.add("Matriks X^T:");
        steps.add(XT.toString());

        // X^T * X
        Matriks XTX = Matriks.multiply(XT, X);
        steps.add("Matriks X^T * X:");
        steps.add(XTX.toString());

        // X^T * y
        Matriks XTy = Matriks.multiply(XT, y);
        steps.add("Matriks X^T * y:");
        steps.add(XTy.toString());

        // Gabungkan XTX | XTy menjadi augmented matrix
        Matriks augmented = new Matriks(XTX.getRow(), XTX.getCol() + 1);
        for (int i = 0; i < XTX.getRow(); i++) {
            for (int j = 0; j < XTX.getCol(); j++) {
                augmented.data[i][j] = XTX.data[i][j];
            }
            augmented.data[i][XTX.getCol()] = XTy.data[i][0];
        }

        // Solve beta menggunakan SPL Gauss-Jordan
        Sistem_Persamaan_Linier.SPLResult res = Sistem_Persamaan_Linier.solveGaussJordan(augmented);
        steps.addAll(res.langkah);
        steps.add("Koefisien beta (Gauss-Jordan SPL):");
        steps.add(res.solusi);

        // Ambil beta dari solusi jika ada solusi unik
        Matriks beta = new Matriks(XTX.getCol(), 1);
        if (!res.solusi.contains("tidak memiliki solusi") && !res.solusi.contains("parametrik")) {
            // parsing dari RREF
            for (int i = 0; i < XTX.getCol(); i++) {
                // karena RREF, solusi ada di kolom terakhir
                beta.data[i][0] = augmented.data[i][XTX.getCol()];
            }
        } else {
            // jika parametrik / tidak ada solusi, beta tetap 0
            for (int i = 0; i < XTX.getCol(); i++)
                beta.data[i][0] = 0;
        }

        // Print Persamaan
        String persamaan = buildPersamaan(beta, monomials);
        steps.add("Persamaan regresi: " + persamaan);
        steps.add("======================");

        return beta;
    }

    public static Matriks regresiPolinomial(Matriks dataX, Matriks y, int derajat) {
        PolynomialFeatures pf = Regresi_Polinomial_Helper.buatMatriksX(dataX, derajat);
        return regresiPolinomial(pf, y);
    }

    public static String buildPersamaan(Matriks beta, List<int[]> monomials) {
        StringBuilder sb = new StringBuilder("y(x) = ");

        for (int i = 0; i < beta.getRow(); i++) {
            double coef = beta.data[i][0];
            if (coef == 0)
                continue;
            int[] eksponen = monomials.get(i);

            if (Math.abs(coef) < 1e-12)
                continue;

            if (i > 0) {
                if (sb.length() > 6 && coef > 0) {
                    sb.append(" + ");
                } else if (coef < 0) {
                    sb.append(" - ");
                }
            }
            sb.append(String.format("%.3f", Math.abs(coef)));

            for (int j = 0; j < eksponen.length; j++) {
                if (eksponen[j] == 0) {
                    continue;
                }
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

    public static double prediksi(Matriks beta, List<int[]> monomials, double[] xt) {
        double yt = 0.0;
        StringBuilder sbPrediksi = new StringBuilder();
        sbPrediksi.append("Prediksi untuk input [");

        for (int j = 0; j < xt.length; j++) {
            sbPrediksi.append("x").append(j + 1).append("=").append(xt[j]);
            if (j < xt.length - 1)
                sbPrediksi.append(", ");
        }
        sbPrediksi.append("]:\n");

        for (int i = 0; i < beta.getRow(); i++) {
            double coef = beta.data[i][0];
            int[] eksponen = monomials.get(i);

            // Validasi input: pastikan panjang xt sama dengan jumlah variabel
            // (eksponen.length)
            if (xt.length != eksponen.length) {
                String err = String.format("Error! Panjang input xt=%d tidak sesuai dengan jumlah variabel=%d",
                        xt.length, eksponen.length);
                steps.add(err);
                throw new IllegalArgumentException(err);
            }

            double nilaiMonomial = 1.0;
            StringBuilder term = new StringBuilder(String.format("%.3f", coef));

            for (int j = 0; j < eksponen.length; j++) {
                int pangkat = eksponen[j];
                if (pangkat > 0) {
                    nilaiMonomial *= Math.pow(xt[j], pangkat);
                    term.append("*x").append(j + 1);
                    if (pangkat > 1) {
                        term.append("^").append(pangkat);
                    }
                }
            }

            double kontribusi = coef * nilaiMonomial;
            yt += kontribusi;

            sbPrediksi.append("  ").append(term)
                    .append(" = ").append(String.format("%.3f", kontribusi))
                    .append("\n");
        }

        yt = Math.round(yt * 1000.0) / 1000.0; // bulatkan hasil akhir y
        sbPrediksi.append("=> y = ").append(yt);
        steps.add(sbPrediksi.toString());

        return yt;
    }
}
