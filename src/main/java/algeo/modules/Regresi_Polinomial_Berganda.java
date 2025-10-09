package algeo.modules;

import java.util.ArrayList;
import java.util.List;

public class Regresi_Polinomial_Berganda {

    public static void cekGalatPerBaris(Matriks dataX, Matriks y, Matriks beta, List<int[]> monomials) {
        System.out.println("\n=== CEK GALAT PER BARIS ===");
        double totalGalatKuadrat = 0.0;
        double totalPersenGalat = 0.0;

        System.out.printf("%-8s %-12s %-12s %-12s %-12s\n",
                "Baris", "y_asli", "y_pred", "Galat", "%Error");
        System.out.println("-----------------------------------------------------------");

        for (int i = 0; i < dataX.getRow(); i++) {
            // Ambil baris ke-i sebagai input x1, x2, ...
            double[] xt = new double[dataX.getCol()];
            for (int j = 0; j < dataX.getCol(); j++) {
                xt[j] = dataX.data[i][j];
            }

            // Hitung prediksi dan galat
            double y_pred = prediksi(beta, monomials, xt);
            double y_asli = y.data[i][0];
            double galat = y_asli - y_pred;
            double galatKuadrat = galat * galat;
            totalGalatKuadrat += galatKuadrat;

            double persenGalat = Math.abs(galat / y_asli) * 100.0;
            totalPersenGalat += persenGalat;

            // Tampilkan hasil per baris
            System.out.printf("%-8d %-12.4f %-12.4f %-12.4f %-12.2f%%\n",
                    i + 1, y_asli, y_pred, galat, persenGalat);
        }

        double rmse = Math.sqrt(totalGalatKuadrat / dataX.getRow());
        double rataPersenGalat = totalPersenGalat / dataX.getRow();

        System.out.println("-----------------------------------------------------------");
        System.out.printf("RMSE = %.4f\n", rmse);
        System.out.printf("Rata-rata %%Error = %.2f%%\n", rataPersenGalat);
    }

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

        // Solve beta dengan Gauss-Jordan
        Matriks beta = solveBeta(XTX, XTy);
        steps.add("Koefisien beta (Gauss-Jordan):");
        steps.add(beta.toString());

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
            int[] eksponen = monomials.get(i);

            if (Math.abs(coef) < 1e-12)
                continue;

            if (sb.length() > 6 && coef > 0) {
                sb.append(" + ");
            } else if (coef < 0) {
                sb.append(" - ");
            }

            sb.append(String.format("%.4f", Math.abs(coef)));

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

            double nilaiMonomial = 1.0;
            StringBuilder term = new StringBuilder(String.format("%.4f", coef));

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
                    .append(" = ").append(String.format("%.4f", kontribusi))
                    .append("\n");
        }

        sbPrediksi.append("=> y = ").append(String.format("%.4f", yt));
        steps.add(sbPrediksi.toString());

        return yt;
    }

    // ------------------ Gauss-Jordan Solver ------------------
    public static Matriks solveBeta(Matriks A, Matriks B) {
        int n = A.getRow();
        Matriks AB = new Matriks(n, n + 1);

        // Gabungkan A|B
        for (int i = 0; i < n; i++) {
            for (int j = 0; j < n; j++) {
                AB.data[i][j] = A.data[i][j];
            }
            AB.data[i][n] = B.data[i][0];
        }

        // Gauss-Jordan elimination
        for (int i = 0; i < n; i++) {
            // Pivot
            double pivot = AB.data[i][i];
            if (Math.abs(pivot) < 1e-12) {
                // Cari baris non-zero
                for (int k = i + 1; k < n; k++) {
                    if (Math.abs(AB.data[k][i]) > 1e-12) {
                        double[] tmp = AB.data[i];
                        AB.data[i] = AB.data[k];
                        AB.data[k] = tmp;
                        pivot = AB.data[i][i];
                        break;
                    }
                }
            }

            // Normalize pivot
            for (int j = 0; j <= n; j++) {
                AB.data[i][j] /= pivot;
            }

            // Eliminasi baris lain
            for (int k = 0; k < n; k++) {
                if (k == i) continue;
                double factor = AB.data[k][i];
                for (int j = 0; j <= n; j++) {
                    AB.data[k][j] -= factor * AB.data[i][j];
                }
            }
        }

        // Ambil beta dari kolom terakhir
        Matriks beta = new Matriks(n, 1);
        for (int i = 0; i < n; i++) {
            beta.data[i][0] = AB.data[i][n];
        }

        return beta;
    }

}
