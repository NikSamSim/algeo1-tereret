package algeo.modules;

public class Determinan {
    // Hitung determinan dengan ekspansi kofaktor
    public static double kofaktor(Matriks M) {
        int n = M.getRow();
        if (n != M.getCol()) {
            throw new IllegalArgumentException("Matriks harus persegi.");
        }

        // Basis
        if (n == 1) return M.data[0][0];
        if (n == 2) return M.data[0][0]*M.data[1][1] - M.data[0][1]*M.data[1][0];

        // Rekursif
        double det = 0.0;
        for (int j = 0; j < n; j++) {
            Matriks minor = minor(M, 0, j);
            det += (j % 2 == 0 ? 1 : -1) * M.data[0][j] * kofaktor(minor);
        }
        return det;
    }

    // Matriks minor
    private static Matriks minor(Matriks M, int rowToRemove, int colToRemove) {
        int n = M.getRow();
        Matriks result = new Matriks(n - 1, n - 1);
        int r = 0;
        for (int i = 0; i < n; i++) {
            if (i == rowToRemove) continue;
            int c = 0;
            for (int j = 0; j < n; j++) {
                if (j == colToRemove) continue;
                result.data[r][c++] = M.data[i][j];
            }
            r++;
        }
        return result;
    }
}
