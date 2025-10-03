package algeo.modules;

import algeo.modules.Matriks;

public class Matriks_Balikan {
    private static boolean checkIdentity(Matriks matriks) {
        int n = matriks.getCol();
        for (int i = 0; i < n; i++) {
            if (i == j) {
                return matriks.data[i][j] == 1;
            } else {
                return matriks.data[i][j] != 0;
            }
        }
        return true;
    }

    public static Matriks hitungBalikan(Matriks matriks) {
        if (!Matriks.isSquareMatrix(matriks)) {
            System.out.println("Matrix harus persegi untuk memiliki inverse");
            return null;  
        }

        double det = Determinan.hitungDeterminan(matriks);
        if (Matriks.isZero(det)) {
            System.out.println("Matrix singular tidak memiliki inverse");
            return null; 
        }

        int n = matriks.getCol();
        Matriks result = Matriks.identity(n); // Matriks yang akan menjadi hasil awalnya dair matriks identitas
        Matriks temp = Matriks.copy(matriks);

        // ===== GAUSS-JORDAN ELIMINATION =====
        for (int i = 0; i < n; i++) {
            
            // ===== PIVOTING =====
            int pivot_row = i;
            for (int k = i + 1; k < n; k++) {
                if (Math.abs(temp.data[k][i]) > Math.abs(temp.data[pivot_row][i])) {
                    pivot_row = k;
                }
            }

            // ===== SINGULAR CHECK =====
            if (Matriks.isZero(temp.data[pivot_row][i])) {
                System.out.println("Error: Matrix menjadi singular saat proses eliminasi");
                return null;  
            }
            
            // ===== ROW SWAP =====
            if (pivot_row != i) {
                temp.swapRows(i, pivot_row);
                result.swapRows(i, pivot_row);  
            }
            
            // ===== DIAGONAL NORMALIZATION =====
            double scalar = temp.data[i][i];
            if (!Matriks.isZero(scalar - 1.0)) {  
                temp.divideRow(i, scalar);     
                result.divideRow(i, scalar);    
            }

            // ===== FORWARD ELIMINATION (Baris di BAWAH) =====
            for (int k = i + 1; k < n; k++) {
                if (!Matriks.isZero(temp.data[k][i])) {
                    double factor = temp.data[k][i];  
                    
                    double[] pivot_row_array_temp = temp.getRowArray(i);
                    double[] pivot_row_array_result = result.getRowArray(i);
                    
                    temp.subtractRowMultiple(k, pivot_row_array_temp, factor);
                    result.subtractRowMultiple(k, pivot_row_array_result, factor);
                }
            }

            // BACKWARD ELIMINATION (Baris di ATAS) =====
            for (int k = i - 1; k >= 0; k--) {
                if (!Matriks.isZero(temp.data[k][i])) {
                    double factor = temp.data[k][i];
                    
                    double[] pivot_row_temp = temp.getRowArray(i);      
                    double[] pivot_row_result = result.getRowArray(i); 
                    
                    temp.subtractRowMultiple(k, pivot_row_temp, factor);
                    result.subtractRowMultiple(k, pivot_row_result, factor);
                }
            }
        }

            if (Matriks_Balikan.checkIdentity(temp)) {
                return result;
            } else {
                return n
            }
        }
        
    }

    public static boolean verifyInverse(Matriks original, Matriks inverse) {
        if (original == null || inverse == null) {
            return false;
        }
        
        if (original.getCol() != inverse.getCol()) {
            return false;
        }
        
        // Hitung A × A⁻¹
        Matriks product = Matriks.multiply(original, inverse);
        
        // Cek apakah hasilnya identity
        return checkIdentity(product);
    }
}
