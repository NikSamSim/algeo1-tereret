package algeo.utils;

import algeo.modules.Matriks;
import java.util.Scanner;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.nio.file.Files;
import java.nio.file.Path;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Date;

public class Utils {

    // ===== KONVERSI STRING KE DOUBLE =====
    public static double parseAngka(String input) throws NumberFormatException {
        input = input.trim();
        input = input.replace(",", ".");

        if (input.contains("/")) {
            String[] pecahan = input.split("/");
            if (pecahan.length != 2)
                throw new NumberFormatException();
            double pembilang = Double.parseDouble(pecahan[0]);
            double penyebut = Double.parseDouble(pecahan[1]);
            if (penyebut == 0)
                throw new NumberFormatException("Penyebut tidak boleh 0");
            return pembilang / penyebut;
        }

        return Double.parseDouble(input);
    }

    // ===== INPUT MANUAL MATRIKS =====
    public static Matriks inputManualMatriks(Scanner sc) {
        System.out.println("\n=== Input Matriks ===");

        int row = 0, col = 0;
        while (true) {
            try {
                System.out.print("Masukkan jumlah baris: ");
                row = Integer.parseInt(sc.nextLine().trim());
                if (row <= 0)
                    throw new NumberFormatException();

                System.out.print("Masukkan jumlah kolom: ");
                col = Integer.parseInt(sc.nextLine().trim());
                if (col <= 1)
                    throw new NumberFormatException();

                break;
            } catch (NumberFormatException e) {
                System.out.println("Masukkan bilangan bulat positif yang valid!");
            }
        }

        Matriks matriks = new Matriks(row, col);
        System.out.println("\nMasukkan elemen-elemen matriks (pisahkan dengan spasi):");
        System.out.println("Contoh baris: 1 -1 2 -1 5/2\n");

        for (int i = 0; i < row; i++) {
            while (true) {
                System.out.print("Baris " + (i + 1) + ": ");
                String line = sc.nextLine().trim();

                String[] tokens = line.split("\\s+");
                if (tokens.length != col) {
                    System.out.println("Jumlah elemen tidak sesuai! Harus ada " + col + " elemen.");
                    continue;
                }

                try {
                    for (int j = 0; j < col; j++) {
                        matriks.data[i][j] = parseAngka(tokens[j]);
                    }
                    break;
                } catch (NumberFormatException e) {
                    System.out.println(
                            "Input tidak valid! Pastikan angka dalam format benar (misal 2/3, 0.75, atau 0,5).");
                }
            }
        }

        return matriks;
    }

    // ===== INPUT MATRIKS DARI BERKAS .TXT =====
    public static Matriks inputMatriksDariFile(Scanner sc) {
        System.out.println("\n=== Input Matriks dari Berkas (.txt) ===");
        System.out.print("Masukkan path atau nama file (contoh: data.txt): ");
        String filePath = sc.nextLine().trim();

        Path path = Path.of(filePath);
        if (!Files.exists(path)) {
            System.out.println("File tidak ditemukan: " + filePath);
            return null;
        }

        try {
            List<String> lines = Files.readAllLines(path);
            if (lines.isEmpty()) {
                System.out.println("File kosong!");
                return null;
            }

            int row = lines.size();
            String[] firstRow = lines.get(0).trim().split("\\s+");
            int col = firstRow.length;

            Matriks matriks = new Matriks(row, col);

            for (int i = 0; i < row; i++) {
                String line = lines.get(i).trim();
                if (line.isEmpty())
                    continue;

                String[] tokens = line.split("\\s+");
                for (int j = 0; j < col; j++) {
                    matriks.data[i][j] = parseAngka(tokens[j]);
                }
            }

            System.out.println("Matriks berhasil dibaca dari file!");
            return matriks;

        } catch (IOException e) {
            System.out.println("Terjadi kesalahan saat membaca file: " + e.getMessage());
            return null;
        } catch (NumberFormatException e) {
            System.out.println(
                    "Format angka dalam file tidak valid! Pastikan angka menggunakan format benar (misal 2/3, 0.5, atau 0,5).");
            return null;
        }
    }

    // ===== INPUT TITIK INTERPOLASI (MANUAL) =====
    public static Matriks inputTitikInterpolasiManual(Scanner sc) {
        System.out.println("\n=== Input Titik-titik Sampel untuk Interpolasi ===");

        int n = 0;
        while (true) {
            try {
                System.out.print("Masukkan jumlah titik sampel: ");
                n = Integer.parseInt(sc.nextLine().trim());
                if (n < 2) {
                    System.out.println("Minimal harus ada 2 titik untuk interpolasi!");
                    continue;
                }
                break;
            } catch (NumberFormatException e) {
                System.out.println("Masukkan bilangan bulat yang valid!");
            }
        }

        Matriks matriks = new Matriks(n, 2);
        System.out.println("\nMasukkan pasangan titik (x y) satu per satu:");
        System.out.println("Contoh: 1 2.5  atau  2/3 1,5\n");

        for (int i = 0; i < n; i++) {
            while (true) {
                System.out.print("Titik ke-" + (i + 1) + " (x y): ");
                String line = sc.nextLine().trim();
                String[] tokens = line.split("\\s+");
                if (tokens.length != 2) {
                    System.out.println("Harus terdiri dari dua nilai (x dan y)!");
                    continue;
                }
                try {
                    double x = parseAngka(tokens[0]);
                    double y = parseAngka(tokens[1]);
                    matriks.data[i][0] = x;
                    matriks.data[i][1] = y;
                    break;
                } catch (NumberFormatException e) {
                    System.out.println("Input tidak valid! Gunakan format angka yang benar (misal 1,5 atau 2/3).");
                }
            }
        }

        return matriks;
    }

    // ===== INPUT TITIK INTERPOLASI DARI BERKAS .TXT =====
    public static Matriks inputTitikInterpolasiDariFile(Scanner sc) {
        System.out.println("\n=== Input Titik-titik Interpolasi dari Berkas (.txt) ===");
        System.out.print("Masukkan path atau nama file (contoh: interpolasi_data.txt): ");
        String filePath = sc.nextLine().trim();

        Path path = Path.of(filePath);
        if (!Files.exists(path)) {
            System.out.println("File tidak ditemukan: " + filePath);
            return null;
        }

        try {
            var lines = Files.readAllLines(path);
            if (lines.isEmpty()) {
                System.out.println("File kosong!");
                return null;
            }

            List<String> validLines = new ArrayList<>();
            for (String line : lines) {
                if (!line.trim().isEmpty())
                    validLines.add(line.trim());
            }

            int n = validLines.size();
            Matriks matriks = new Matriks(n, 2);

            for (int i = 0; i < n; i++) {
                String[] tokens = validLines.get(i).split("\\s+");
                if (tokens.length != 2) {
                    System.out.println("Baris ke-" + (i + 1) + " tidak valid (harus 2 nilai: x y)");
                    return null;
                }
                matriks.data[i][0] = parseAngka(tokens[0]);
                matriks.data[i][1] = parseAngka(tokens[1]);
            }

            System.out.println("Berhasil membaca " + n + " titik sampel dari file!\n");
            return matriks;

        } catch (IOException e) {
            System.out.println("Terjadi kesalahan saat membaca file: " + e.getMessage());
            return null;
        } catch (NumberFormatException e) {
            System.out.println(
                    "Format angka dalam file tidak valid! Pastikan semua elemen dalam format benar (misal 2/3, 0.75, atau 0,5).");
            return null;
        }
    }

    // ===== STRUCT UNTUK REGRESI =====
    public static class RegresiInput {
        public Matriks dataX;
        public Matriks y;
        public int derajat;

        public RegresiInput(Matriks dataX, Matriks y, int derajat) {
            this.dataX = dataX;
            this.y = y;
            this.derajat = derajat;
        }
    }

    // ===== INPUT MANUAL REGRESI POLINOMIAL BERGANDA =====
    public static RegresiInput inputManualRegresi(Scanner sc) {
        System.out.println("\n=== Input Manual Regresi Polinomial Berganda ===");

        int n = 0, k = 0, derajat = 0;

        while (true) {
            try {
                System.out.print("Masukkan jumlah titik sampel (n): ");
                n = Integer.parseInt(sc.nextLine().trim());
                if (n <= 0)
                    throw new NumberFormatException();
                break;
            } catch (NumberFormatException e) {
                System.out.println("Masukkan bilangan bulat positif yang valid!");
            }
        }

        while (true) {
            try {
                System.out.print("Masukkan jumlah variabel independen (k, maksimal 5): ");
                k = Integer.parseInt(sc.nextLine().trim());
                if (k <= 0 || k > 5)
                    throw new NumberFormatException();
                break;
            } catch (NumberFormatException e) {
                System.out.println("Masukkan angka antara 1 hingga 5!");
            }
        }

        while (true) {
            try {
                System.out.print("Masukkan derajat regresi (m): ");
                derajat = Integer.parseInt(sc.nextLine().trim());
                if (derajat < 0)
                    throw new NumberFormatException();
                break;
            } catch (NumberFormatException e) {
                System.out.println("Masukkan derajat regresi yang valid (>= 0)!");
            }
        }

        double[][] dataX = new double[n][k];
        double[][] dataY = new double[n][1];

        System.out.println("\nMasukkan titik-titik sampel (x1 x2 ... xk y):");
        System.out.println("Contoh: 3 4.5 2/3 (jika k=2 berarti x1=3, x2=4.5, y=2/3)\n");

        for (int i = 0; i < n; i++) {
            while (true) {
                System.out.print("Titik ke-" + (i + 1) + ": ");
                String line = sc.nextLine().trim();
                if (line.isEmpty()) {
                    System.out.println("Baris tidak boleh kosong!");
                    continue;
                }

                String[] tokens = line.split("\\s+");
                if (tokens.length != k + 1) {
                    System.out.println("Jumlah elemen harus " + (k + 1) + " (k variabel + 1 nilai y)");
                    continue;
                }

                try {
                    for (int j = 0; j < k; j++) {
                        dataX[i][j] = parseAngka(tokens[j]);
                    }
                    dataY[i][0] = parseAngka(tokens[k]);
                    break;
                } catch (NumberFormatException e) {
                    System.out.println("Format angka tidak valid. Gunakan format seperti 2/3, 0.75, atau 1,25");
                }
            }
        }

        System.out.println("\nData berhasil dibaca!");
        System.out.println("Jumlah titik: " + n + ", Jumlah variabel: " + k + ", Derajat: " + derajat);
        return new RegresiInput(new Matriks(dataX), new Matriks(dataY), derajat);
    }

    // ===== INPUT REGRESI POLINOMIAL BERGANDA DARI FILE .TXT =====
    public static RegresiInput inputRegresiDariFile(Scanner sc) {
        System.out.println("\n=== Input Regresi Polinomial Berganda dari File (.txt) ===");
        System.out.print("Masukkan path atau nama file (contoh: data/regresi_1.txt): ");
        String filePath = sc.nextLine().trim();

        Path path = Path.of(filePath);
        if (!Files.exists(path)) {
            System.out.println("File tidak ditemukan: " + filePath);
            return null;
        }

        try {
            List<String> lines = Files.readAllLines(path);

            List<String> validLines = new ArrayList<>();
            for (String line : lines) {
                if (!line.trim().isEmpty())
                    validLines.add(line.trim());
            }

            if (validLines.isEmpty()) {
                System.out.println("File kosong!");
                return null;
            }

            String derajatLine = validLines.get(validLines.size() - 1);
            int derajat;
            try {
                derajat = Integer.parseInt(derajatLine);
            } catch (NumberFormatException e) {
                System.out.println("Baris terakhir harus berupa derajat (bilangan bulat).");
                return null;
            }

            int n = validLines.size() - 1;
            if (n <= 0) {
                System.out.println("File tidak berisi data titik sampel!");
                return null;
            }

            String[] firstTokens = validLines.get(0).split("\\s+");
            if (firstTokens.length < 2) {
                System.out.println("Format file tidak valid! Setiap baris harus memiliki minimal 2 nilai (x dan y).");
                return null;
            }
            int k = firstTokens.length - 1;

            double[][] dataX = new double[n][k];
            double[][] dataY = new double[n][1];

            for (int i = 0; i < n; i++) {
                String[] tokens = validLines.get(i).split("\\s+");
                if (tokens.length != k + 1) {
                    System.out.println("Baris ke-" + (i + 1) + " memiliki jumlah elemen berbeda dari baris pertama!");
                    return null;
                }

                for (int j = 0; j < k; j++) {
                    dataX[i][j] = parseAngka(tokens[j]);
                }
                dataY[i][0] = parseAngka(tokens[k]);
            }

            System.out.println("Berhasil membaca file regresi!");
            System.out.println("Jumlah titik sampel: " + n + ", Jumlah variabel: " + k + ", Derajat: " + derajat);
            return new RegresiInput(new Matriks(dataX), new Matriks(dataY), derajat);

        } catch (IOException e) {
            System.out.println("Terjadi kesalahan saat membaca file: " + e.getMessage());
            return null;
        } catch (NumberFormatException e) {
            System.out.println("Format angka dalam file tidak valid! Gunakan format seperti 2/3, 0.75, atau 1,25.");
            return null;
        }
    }

    public static void writeSPLToFile(String baseFilename, String folderName, String metode, Matriks input,
            String[] hasilSPL) {
        StringBuilder sb = new StringBuilder();

        sb.append("=== HASIL PENYELESAIAN SISTEM PERSAMAAN LINIER ===\n\n");
        sb.append("Metode penyelesaian: ").append(metode).append("\n\n");

        sb.append("Input matriks augmented:\n");
        for (int i = 0; i < input.getRow(); i++) {
            for (int j = 0; j < input.getCol(); j++) {
                sb.append(String.format("%.3f", input.data[i][j])).append("\t");
            }
            sb.append("\n");
        }

        sb.append("\nHasil SPL:\n");
        for (String line : hasilSPL) {
            sb.append(line).append("\n");
        }

        try {
            String timestamp = new SimpleDateFormat("yyyyMMdd_HHmmss").format(new Date());
            String filename = baseFilename.replace(".txt", "") + "_" + timestamp + ".txt";
            File file = new File(folderName + "/" + filename);

            try (PrintWriter out = new PrintWriter(file)) {
                out.print(sb.toString());
            }

            System.out.println("Hasil SPL berhasil disimpan ke file: " + folderName + "/" + filename);
        } catch (Exception e) {
            System.out.println("Gagal menyimpan hasil ke file: " + e.getMessage());
        }
    }

    public static void writeDeterminantToFile(String baseFilename, String folderName, String metode, Matriks input,
            double hasil) {
        StringBuilder sb = new StringBuilder();

        sb.append("=== HASIL PERHITUNGAN DETERMINAN ===\n\n");
        sb.append("Metode: ").append(metode).append("\n\n");

        sb.append("Input matriks:\n");
        for (int i = 0; i < input.getRow(); i++) {
            for (int j = 0; j < input.getCol(); j++) {
                sb.append(String.format("%.3f", input.data[i][j])).append("\t");
            }
            sb.append("\n");
        }

        sb.append("\nHasil determinan:\n");
        sb.append(String.format("det(A) = %.3f\n", hasil));

        try {
            String timestamp = new SimpleDateFormat("yyyyMMdd_HHmmss").format(new Date());
            String filename = baseFilename.replace(".txt", "") + "_" + timestamp + ".txt";
            File file = new File(folderName + "/" + filename);

            try (PrintWriter out = new PrintWriter(file)) {
                out.print(sb.toString());
            }

            System.out.println("Hasil determinan berhasil disimpan ke file: " + folderName + "/" + filename);
        } catch (Exception e) {
            System.out.println("Gagal menyimpan hasil determinan ke file: " + e.getMessage());
        }
    }

    public static void writeInverseToFile(String baseFilename, String folderName, String metode, Matriks input,
            Matriks hasil) {
        StringBuilder sb = new StringBuilder();

        sb.append("=== HASIL PERHITUNGAN MATRIKS BALIKAN ===\n\n");
        sb.append("Metode: ").append(metode).append("\n\n");

        sb.append("Input matriks:\n");
        for (int i = 0; i < input.getRow(); i++) {
            for (int j = 0; j < input.getCol(); j++) {
                sb.append(String.format("%.3f", input.data[i][j])).append("\t");
            }
            sb.append("\n");
        }

        if (hasil != null) {
            sb.append("\nMatriks balikan (A⁻¹):\n");
            for (int i = 0; i < hasil.getRow(); i++) {
                for (int j = 0; j < hasil.getCol(); j++) {
                    sb.append(String.format("%.3f", hasil.data[i][j])).append("\t");
                }
                sb.append("\n");
            }
        } else {
            sb.append("\nMatriks tidak memiliki invers (singular).\n");
        }

        try {
            String timestamp = new SimpleDateFormat("yyyyMMdd_HHmmss").format(new Date());
            String filename = baseFilename.replace(".txt", "") + "_" + timestamp + ".txt";

            File file = new File(folderName + "/" + filename);
            try (PrintWriter out = new PrintWriter(file)) {
                out.print(sb.toString());
            }

            System.out.println("Hasil matriks balikan berhasil disimpan ke file: " + folderName + "/" + filename);
        } catch (Exception e) {
            System.out.println("Gagal menyimpan hasil matriks balikan ke file: " + e.getMessage());
        }
    }

    public static void writeInterpolationToFile(
            String baseFilename,
            String folderName,
            String metode,
            Matriks titik2,
            double[] coefficients,
            double xMin,
            double xMax) {

        StringBuilder sb = new StringBuilder();

        sb.append("=== HASIL INTERPOLASI ===\n\n");
        sb.append("Metode: ").append(metode).append("\n\n");

        sb.append("Titik sampel (x, y):\n");
        for (int i = 0; i < titik2.getRow(); i++) {
            double x = titik2.data[i][0];
            double y = titik2.data[i][1];
            sb.append(String.format("(%.3f, %.3f)\n", x, y));
        }

        sb.append("\nDomain interpolasi: [")
                .append(String.format("%.3f", xMin))
                .append(", ")
                .append(String.format("%.3f", xMax))
                .append("]\n");

        sb.append("\nPersamaan hasil:\n");
        sb.append("f(x) = ");

        for (int i = 0; i < coefficients.length; i++) {
            double coef = coefficients[i];
            if (i > 0)
                sb.append(coef >= 0 ? " + " : " - ");
            sb.append(String.format("%.3f", Math.abs(coef)));
            if (i > 0)
                sb.append("*x^").append(i);
        }
        sb.append("\n");

        try {
            String timestamp = new SimpleDateFormat("yyyyMMdd_HHmmss").format(new Date());
            String filename = baseFilename.replace(".txt", "") + "_" + timestamp + ".txt";

            File file = new File(folderName + "/" + filename);
            try (PrintWriter out = new PrintWriter(file)) {
                out.print(sb.toString());
            }

            System.out.println("Hasil interpolasi berhasil disimpan ke file: " + folderName + "/" + filename);
        } catch (Exception e) {
            System.out.println("Gagal menyimpan hasil interpolasi ke file: " + e.getMessage());
        }
    }

    public static void writeBezierToFile(
            String baseFilename,
            String folderName,
            Matriks controlPoints) {

        StringBuilder sb = new StringBuilder();

        sb.append("=== HASIL INTERPOLASI SPLINE BEZIER ===\n\n");
        sb.append("Titik kontrol internal:\n");

        for (int i = 0; i < controlPoints.getRow(); i++) {
            double x = controlPoints.data[i][0];
            double y = controlPoints.data[i][1];
            sb.append(String.format("C%d = (%.3f, %.3f)\n", (i + 1), x, y));
        }

        try {
            String timestamp = new SimpleDateFormat("yyyyMMdd_HHmmss").format(new Date());
            String filename = baseFilename.replace(".txt", "") + "_" + timestamp + ".txt";

            File file = new File(folderName + "/" + filename);
            try (PrintWriter out = new PrintWriter(file)) {
                out.print(sb.toString());
            }

            System.out.println("Hasil Bezier berhasil disimpan ke file: " + folderName + "/" + filename);
        } catch (Exception e) {
            System.out.println("Gagal menyimpan hasil Bezier ke file: " + e.getMessage());
        }
    }

    public static void writeRegressionToFile(String baseFilename, String folderName, Matriks input_data, int degree,
            double[] coefficients) {
        StringBuilder sb = new StringBuilder();

        sb.append("=== HASIL REGRESI POLINOMIAL BERGANDA ===\n\n");

        sb.append("Input yang digunakan:\n");
        for (int i = 0; i < input_data.getRow(); i++) {
            for (int j = 0; j < input_data.getCol(); j++) {
                sb.append(String.format("%.3f", input_data.data[i][j])).append("\t");
            }
            sb.append("\n");
        }

        sb.append("\nDerajat polinomial: ").append(degree).append("\n");

        sb.append("\nPersamaan hasil:\n");

        sb.append("y = ");
        for (int i = 0; i < coefficients.length; i++) {
            double coef = coefficients[i];
            if (i > 0) {
                sb.append(coef >= 0 ? " + " : " - ");
            }
            sb.append(String.format("%.3f", Math.abs(coef)));
            if (i > 0)
                sb.append("*x^").append(i);
        }
        sb.append("\n");

        try {
            String timestamp = new SimpleDateFormat("yyyyMMdd_HHmmss").format(new Date());
            String filename = baseFilename.replace(".txt", "") + "_" + timestamp + ".txt";

            File file = new File(folderName + "/" + filename);
            try (PrintWriter out = new PrintWriter(file)) {
                out.print(sb.toString());
            }

            System.out.println("Hasil regresi berhasil disimpan ke file: " + folderName + "/" + filename);
        } catch (Exception e) {
            System.out.println("Gagal menyimpan hasil regresi ke file: " + e.getMessage());
        }
    }
}
