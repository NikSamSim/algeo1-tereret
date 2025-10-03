package algeo.modules;
import java.util.ArrayList;
import java.util.List;

public class Regresi_Polinomial_Helper {

    // Membuat matriks X polinomial sampai derajat 'derajat'
    public static PolynomialFeatures buatMatriksX(Matriks data, int derajat) {
        int row = data.getRow();
        int var = data.getCol();

        // Generate semua kombinasi eksponen monomial sampai derajat tertentu
        List<int[]> monomialEksponen = generateMonomials(var, derajat);

        int p = monomialEksponen.size(); // jumlah kolom fitur
        Matriks X = new Matriks(row, p); // row = jumlah persamaan dari data, p = jumlah kombinasi monomial

        // Isi matriks X (kali dengan pangkatnya)
        for (int i = 0; i < row; i++) {
            for (int col = 0; col < p; col++) {
                int[] eksponen = monomialEksponen.get(col);
                double nilai = 1.0;
                for (int j = 0; j < var; j++) {
                    nilai *= Math.pow(data.data[i][j], eksponen[j]);
                }
                X.data[i][col] = nilai;
            }
        }

        return new PolynomialFeatures(X, monomialEksponen);
    }

    // Fungsi untuk generate semua kombinasi eksponen dengan total ≤ derajat
    public static List<int[]> generateMonomials(int varCount, int derajat) {
        List<int[]> hasil = new ArrayList<>();
        generateMonomialsRec(new int[varCount], 0, 0, derajat, hasil);
        return hasil;
    }

    private static void generateMonomialsRec(int[] eksponen, int index, int total, int derajat, List<int[]> hasil) {
        int varCount = eksponen.length;

        if (index == varCount) {
            if (total <= derajat) {
                hasil.add(eksponen.clone());
            }
            return;
        }

        for (int i = 0; i <= derajat - total; i++) {
            eksponen[index] = i;
            generateMonomialsRec(eksponen, index + 1, total + i, derajat, hasil);
        }
    }
}
