package algeo.modules;

import java.util.ArrayList;
import java.util.List;

public class Sistem_Persamaan_Linier {

    // Kelas hasil SPL
    public static class SPLResult {
        public String solusi;
        public List<String> langkah = new ArrayList<>();
    }

    // ======== 1. Eliminasi Gauss ========
    public static SPLResult solveGauss(Matriks augmented) {
        EliminationResult res = Method.gauss(augmented);
        Matriks A = res.hasil;
        int row = A.getRow(), col = A.getCol();
        int nVar = col - 1;

        SPLResult result = new SPLResult();

        result.langkah.addAll(res.langkah);

        // Cek tidak ada solusi
        for (int i = 0; i < row; i++) {
            boolean allZero = true;
            for (int j = 0; j < nVar; j++) {
                if (Math.abs(A.data[i][j]) > 1e-9) {
                    allZero = false;
                    break;
                }
            }
            if (allZero && Math.abs(A.data[i][nVar]) > 1e-9) {
                result.solusi = "SPL tidak memiliki solusi";
                return result;
            }
        }

        // Hitung jumlah pivot
        int pivotCount = 0;
        for (int i = 0; i < row; i++) {
            for (int j = 0; j < nVar; j++) {
                if (Math.abs(A.data[i][j]) > 1e-9) {
                    pivotCount++;
                    break;
                }
            }
        }

        if (pivotCount < nVar) {
            result.solusi = solusiParametrik(A);
            return result;
        }

        // Solusi unik menggunakan back substitution
        double[] solusi = new double[nVar];
        for (int i = nVar - 1; i >= 0; i--) {
            double sum = A.data[i][nVar];
            StringBuilder step = new StringBuilder("x" + (i + 1) + " = " + sum);
            for (int j = i + 1; j < nVar; j++) {
                if (Math.abs(A.data[i][j]) > 1e-9) {
                    sum -= A.data[i][j] * solusi[j];
                    step.append(" - (" + A.data[i][j] + " * x" + (j + 1) + ")");
                }
            }
            solusi[i] = sum / A.data[i][i];
            step.append(" / " + A.data[i][i] + " = " + solusi[i]);
            result.langkah.add(step.toString());
        }

        StringBuilder sb = new StringBuilder("SPL memiliki solusi unik:\n");
        for (int i = 0; i < nVar; i++) {
            sb.append("x").append(i + 1).append(" = ")
                    .append(String.format("%.3f", solusi[i])).append("\n");
        }
        result.solusi = sb.toString();

        return result;
    }

    // ======== 2. Eliminasi Gauss-Jordan ========
    public static SPLResult solveGaussJordan(Matriks augmented) {
        EliminationResult res = Method.gaussJordan(augmented);
        Matriks A = res.hasil;
        int row = A.getRow(), col = A.getCol();
        int nVar = col - 1;

        SPLResult result = new SPLResult();

        result.langkah.addAll(res.langkah);

        // Cek tidak ada solusi
        for (int i = 0; i < row; i++) {
            boolean allZero = true;
            for (int j = 0; j < nVar; j++) {
                if (Math.abs(A.data[i][j]) > 1e-9) {
                    allZero = false;
                    break;
                }
            }
            if (allZero && Math.abs(A.data[i][nVar]) > 1e-9) {
                result.solusi = "SPL tidak memiliki solusi";
                return result;
            }
        }

        // Hitung jumlah pivot
        int pivotCount = 0;
        for (int i = 0; i < row; i++) {
            for (int j = 0; j < nVar; j++) {
                if (Math.abs(A.data[i][j]) > 1e-9) {
                    pivotCount++;
                    break;
                }
            }
        }

        if (pivotCount < nVar) {
            result.solusi = solusiParametrik(A);
            return result;
        }

        // Solusi unik langsung terbaca dari RREF
        StringBuilder sb = new StringBuilder("SPL memiliki solusi unik:\n");
        for (int i = 0; i < nVar; i++) {
            sb.append("x").append(i + 1).append(" = ")
                    .append(String.format("%.3f", A.data[i][nVar])).append("\n");
        }
        result.solusi = sb.toString();
        return result;
    }

    // ======== 3. Kaidah Cramer ========
    public static String solveCramer(Matriks A, double[] b) {
        int n = A.getRow();
        if (n != A.getCol()) {
            return "Kaidah Cramer hanya berlaku untuk matriks persegi.";
        }
        if (b.length != n) {
            return "Ukuran vektor konstanta tidak sesuai.";
        }

        // Hitung determinan utama
        double detA = Determinan.determinanReduksi(A);
        if (Math.abs(detA) < 1e-9) {
            return "Determinan nol, SPL tidak memiliki solusi unik.";
        }

        double[] solusi = new double[n];
        double[] detAi = new double[n];

        StringBuilder sb = new StringBuilder();
        sb.append("=== Metode Cramer ===\n");
        sb.append("det(A) = ").append(String.format("%.3f", detA)).append("\n");

        for (int i = 0; i < n; i++) {
            Matriks Ai = Matriks.copy(A);
            for (int j = 0; j < n; j++) {
                Ai.data[j][i] = b[j];
            }
            detAi[i] = Determinan.determinanReduksi(Ai);
            sb.append("det(A[").append(i + 1).append("]) = ").append(String.format("%.3f", detAi[i])).append("\n");
        }

        sb.append("\nSPL (Cramer) memiliki solusi unik:\n");
        for (int i = 0; i < n; i++) {
            solusi[i] = detAi[i] / detA;
            sb.append("x").append(i + 1).append(" = det(A[").append(i + 1).append("]) / det(A) = ")
                    .append(String.format("%.3f", detAi[i])).append(" / ").append(String.format("%.3f", detA))
                    .append(" = ").append(String.format("%.3f", solusi[i])).append("\n");
        }

        return sb.toString();
    }

    // ======== 4. Invers Matriks ========
    public static String solveInverse(Matriks A, double[] b) {
        int n = A.getRow();
        if (n != A.getCol()) {
            return "Metode Invers hanya berlaku untuk matriks persegi.";
        }
        if (b.length != n) {
            return "Ukuran vektor konstanta tidak sesuai.";
        }

        // Hitung determinan
        double detA = Determinan.determinanReduksi(A);
        if (Math.abs(detA) < 1e-9) {
            return "Determinan nol, SPL tidak memiliki solusi unik (matriks singular).";
        }

        // Hitung invers menggunakan Gauss-Jordan
        Matriks Ainv = Matriks_Balikan.hitungBalikan(A);
        if (Ainv == null) {
            return "Gagal menghitung invers matriks. SPL tidak dapat diselesaikan dengan metode ini.";
        }

        StringBuilder sb = new StringBuilder();
        sb.append("=== Metode Invers ===\n");
        sb.append("det(A) = ").append(String.format("%.3f", detA)).append("\n\n");

        sb.append("Matriks A⁻¹:\n");
        for (int i = 0; i < n; i++) {
            for (int j = 0; j < n; j++) {
                sb.append(String.format("%.3f", Ainv.data[i][j])).append("\t");
            }
            sb.append("\n");
        }

        // Hitung solusi x = A⁻¹ * b
        double[] solusi = new double[n];
        for (int i = 0; i < n; i++) {
            double sum = 0;
            for (int j = 0; j < n; j++) {
                sum += Ainv.data[i][j] * b[j];
            }
            solusi[i] = sum;
        }

        sb.append("\nSPL (Invers) memiliki solusi unik:\n");
        for (int i = 0; i < n; i++) {
            sb.append("x").append(i + 1).append(" = ");
            for (int j = 0; j < n; j++) {
                sb.append(String.format("%.3f", Ainv.data[i][j]))
                        .append("*(").append(String.format("%.3f", b[j])).append(")");
                if (j < n - 1)
                    sb.append(" + ");
            }
            sb.append(" = ").append(String.format("%.3f", solusi[i])).append("\n");
        }

        return sb.toString();
    }

    // ======== Solusi Parametrik (banyak solusi) ========
    private static String solusiParametrik(Matriks A) {
        int row = A.getRow();
        int col = A.getCol();
        int nVar = col - 1;

        boolean[] isPivot = new boolean[nVar];
        int[] pivotRow = new int[nVar];

        // Cari pivot
        for (int i = 0; i < row; i++) {
            for (int j = 0; j < nVar; j++) {
                if (Math.abs(A.data[i][j]) > 1e-9) {
                    isPivot[j] = true;
                    pivotRow[j] = i;
                    break;
                }
            }
        }

        // Variabel bebas
        List<Integer> freeVars = new ArrayList<>();
        for (int j = 0; j < nVar; j++) {
            if (!isPivot[j])
                freeVars.add(j);
        }

        // Simbol parameter
        char paramName = 'r';
        String[] expr = new String[nVar];
        for (int j : freeVars) {
            expr[j] = String.valueOf(paramName++);
        }

        // Hitung ekspresi
        for (int j = nVar - 1; j >= 0; j--) {
            if (isPivot[j]) {
                int i = pivotRow[j];
                double konst = A.data[i][nVar];
                StringBuilder sb = new StringBuilder();
                if (Math.abs(konst) > 1e-9) {
                    sb.append(String.format("%.3f", konst));
                }
                for (int k = j + 1; k < nVar; k++) {
                    if (Math.abs(A.data[i][k]) > 1e-9) {
                        double coeff = -A.data[i][k];
                        if (expr[k] != null) {
                            if (sb.length() > 0)
                                sb.append(" + ");
                            sb.append(String.format("%.3f", coeff)).append("*(").append(expr[k]).append(")");
                        }
                    }
                }
                expr[j] = sb.toString();
                if (expr[j].isEmpty())
                    expr[j] = "0";
            }
        }

        // Format hasil
        StringBuilder result = new StringBuilder("SPL memiliki banyak solusi:\n");
        for (int j = 0; j < nVar; j++) {
            result.append("x").append(j + 1).append(" = ").append(expr[j]).append("\n");
        }
        result.append("dengan ");
        paramName = 'r';
        for (int idx = 0; idx < freeVars.size(); idx++) {
            result.append((char) (paramName + idx)).append(" ∈ R");
            if (idx < freeVars.size() - 1)
                result.append(", ");
        }
        return result.toString();
    }
}
