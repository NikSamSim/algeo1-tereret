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
                result.solusi = "SPL tidak memiliki solusi.";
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

        StringBuilder sb = new StringBuilder("SPL memiliki solusi unik:");
        for (int i = 0; i < nVar; i++) {
            sb.append("\nx").append(i + 1).append(" = ")
                    .append(String.format("%.3f", solusi[i]));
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
                result.solusi = "SPL tidak memiliki solusi.";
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
        StringBuilder sb = new StringBuilder("SPL memiliki solusi unik:");
        for (int i = 0; i < nVar; i++) {
            sb.append("\nx").append(i + 1).append(" = ")
                    .append(String.format("%.3f", A.data[i][nVar]));
        }
        result.solusi = sb.toString();
        return result;
    }

    // ======== 3. Kaidah Cramer ========
    public static SPLResult solveCramer(Matriks augmented) {
        SPLResult result = new SPLResult();
        int n = augmented.getRow();

        if (n != augmented.getCol() - 1) {
            result.solusi = "Kaidah Cramer hanya untuk SPL dengan jumlah persamaan = jumlah variabel!";
            return result;
        }

        Matriks A = new Matriks(n, n);
        double[] b = new double[n];
        for (int i = 0; i < n; i++) {
            for (int j = 0; j < n; j++) {
                A.data[i][j] = augmented.data[i][j];
            }
            b[i] = augmented.data[i][n];
        }

        double detA = Determinan.determinanReduksiSilent(A);
        result.langkah.add(String.format("det(A) = %.3f", detA));

        if (Math.abs(detA) < 1e-9) {
            result.solusi = "Determinan = 0, SPL tidak memiliki solusi unik.";
            return result;
        }

        double[] solusi = new double[n];
        for (int i = 0; i < n; i++) {
            Matriks Ai = Matriks.copy(A);
            for (int j = 0; j < n; j++) {
                Ai.data[j][i] = b[j];
            }
            double detAi = Determinan.determinanReduksiSilent(Ai);
            result.langkah.add(String.format("det(A[%d]) = %.3f", i + 1, detAi));
            result.langkah.add(String.format("x%d = det(A[%d]) / det(A) = %.3f / %.3f = %.3f",
                    i + 1, i + 1, detAi, detA, detAi / detA));
            solusi[i] = detAi / detA;
        }

        StringBuilder sb = new StringBuilder("SPL memiliki solusi unik:");
        for (int i = 0; i < n; i++) {
            sb.append(String.format("\nx%d = %.3f", i + 1, solusi[i]));
        }
        result.solusi = sb.toString();
        return result;
    }

    // ======== 4. Metode Matriks Balikan ========
    public static SPLResult solveInverse(Matriks augmented) {
        SPLResult result = new SPLResult();
        int n = augmented.getRow();
        int m = augmented.getCol();

        if (m != n+1) {
            result.solusi = "Metode Invers hanya untuk SPL dengan jumlah persamaan = jumlah variabel!";
            return result;
        }

        Matriks A = new Matriks(n, n);
        double[] b = new double[n];
        for (int i = 0; i < n; i++) {
            for (int j = 0; j < n; j++) {
                A.data[i][j] = augmented.data[i][j];
            }
            b[i] = augmented.data[i][m-1];
        }

        result.langkah.add("\nLangkah 1: Matriks A dan vektor b");
        for (int i = 0; i < n; i++) {
            StringBuilder rowA = new StringBuilder();
            for (int j = 0; j < n; j++) rowA.append(String.format("%10.3f", A.data[i][j]));
            rowA.append("  |  ").append(String.format("%10.3f", b[i]));
            result.langkah.add(rowA.toString());
        }

        result.langkah.add("\nLangkah 2: Hitung det(A)");
        double detA;
        detA = Determinan.determinanReduksiSilent(A);
        result.langkah.add(String.format("det(A) = %.3f", detA));
        if (Math.abs(detA) < 1e-9) {
            result.solusi = "Matriks singular (det(A)=0), tidak dapat diselesaikan dengan metode invers.";
            return result;
        }

        result.langkah.add("\nLangkah 3: Hitung A⁻¹");
        Matriks Ainv = Matriks_Balikan.balikanEliminasiSilent(A);
        if (Ainv == null) {
            result.solusi = "Matriks singular (det(A)=0), tidak dapat diselesaikan dengan metode invers.";
            return result;
        }

        result.langkah.add("A⁻¹ =");
        for (int i = 0; i < n; i++) {
            StringBuilder row = new StringBuilder();
            for (int j = 0; j < n; j++) {
                row.append(String.format("%10.3f", Ainv.data[i][j]));
            }
            result.langkah.add(row.toString());
        }

        result.langkah.add("\nLangkah 4: Hitung x = A⁻¹ × b");
        double[] solusi = new double[n];
        for (int i = 0; i < n; i++) {
            double sum = 0;
            for (int j = 0; j < n; j++) {
                sum += Ainv.data[i][j] * b[j];
            }
            solusi[i] = sum;
            result.langkah.add(String.format("x%d = %.3f", i + 1, solusi[i]));
        }

        StringBuilder sb = new StringBuilder("SPL memiliki solusi unik:");
        for (int i = 0; i < n; i++) {
            sb.append(String.format("\n x%d = %.3f", i + 1, solusi[i]));
        }
        result.solusi = sb.toString();
        return result;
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
        String[] expr = new String[nVar];
        int paramIndex = 1;
        for (int j : freeVars) {
            expr[j] = "s" + paramIndex;
            paramIndex++;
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
        StringBuilder result = new StringBuilder("SPL memiliki banyak solusi:");
        for (int j = 0; j < nVar; j++) {
            result.append("\nx").append(j + 1).append(" = ").append(expr[j]);
        }
        result.append("\ndengan ");
        for (int idx = 0; idx < freeVars.size(); idx++) {
            result.append("s").append(idx + 1).append(" ∈ R");
            if (idx < freeVars.size() - 1)
                result.append(", ");
        }
        return result.toString();
    }
}