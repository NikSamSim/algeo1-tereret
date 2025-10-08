package algeo.utils;

import algeo.modules.Matriks;
import java.util.Scanner;
import java.io.File;
import java.io.IOException;
import java.io.PrintWriter;
import java.io.FileWriter;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class Utils {
    private static Scanner globalScanner = new Scanner(System.in);

    // ==================== EXISTING METHODS ====================

    public static Matriks makeMatriks() {
        System.out.print("Masukkan jumlah baris: ");
        int baris = globalScanner.nextInt();

        System.out.print("Masukkan jumlah kolom: ");
        int kolom = globalScanner.nextInt();

        Matriks matriks_baru = new Matriks(baris, kolom);
        System.out.print("\nMasukkan elemen-elemen matriks: \n");
        for (int i = 0; i < baris; i++) {
            for (int j = 0; j < kolom; j++) {
                System.out.print("Elemen [" + i + "][" + j + "]: ");
                matriks_baru.data[i][j] = globalScanner.nextDouble();
            }
        }

        return matriks_baru;
    }

    public static Matriks readFiles(String path_string) {
        Path file_path = Path.of(path_string);
        try {
            String content = Files.readString(file_path).trim();

            content = content.replace(',', '.');

            String[] rows = content.split("\n");

            if (rows.length == 0 || rows[0].trim().isEmpty()) {
                System.out.println("File kosong atau tidak berisi data yang valid.");
                return null;
            }

            String[] first_rows_cols = rows[0].trim().split("\\s+");
            int num_rows = rows.length;
            int num_cols = first_rows_cols.length;

            double[][] data = new double[num_rows][num_cols];

            for (int i = 0; i < num_rows; i++) {
                String[] elements = rows[i].trim().split("\\s+");

                if (elements.length != num_cols) {
                    System.out.println("Jumlah kolom tidak konsisten pada baris " + (i + 1));
                    return null;
                }

                for (int j = 0; j < num_cols; j++) {
                    try {
                        data[i][j] = parseFraction(elements[j]);
                    } catch (NumberFormatException e) {
                        System.out.println("Format angka tidak valid pada baris " + (i + 1) + ", kolom " + (j + 1)
                                + ": " + elements[j]);
                        return null;
                    }
                }
            }
            return new Matriks(data);
        } catch (IOException e) {
            System.out.println("File tidak ditemukan: " + path_string);
            return null;
        }
    }

    public static void writeToFile(String nama_file, String nama_folder, String hasil) {
        try {
            String project_path = new File("").getAbsolutePath();
            Path output_path = Path.of(project_path, nama_folder);

            if (!Files.exists(output_path)) {
                Files.createDirectories(output_path);
            }

            Path file = output_path.resolve(nama_file);
            Files.writeString(file, hasil);

            System.out.println("✓ Berhasil disimpan ke: " + file.toString());

        } catch (IOException e) {
            System.out.println("✗ Error: Gagal menulis file - " + e.getMessage());
        } catch (SecurityException e) {
            System.out.println("✗ Error: Tidak memiliki izin untuk menulis file");
        } catch (Exception e) {
            System.out.println("✗ Error: " + e.getMessage());
        }
    }

    public static void writeMatriksToFile(String nama_file, String nama_folder, int operasi, Matriks matriks) {
        try {
            String folder_path = new File("").getAbsolutePath();
            Path path = Path.of(folder_path, nama_folder);

            if (!Files.exists(path)) {
                Files.createDirectories(path);
            }

            Path file = path.resolve(nama_file);

            if (matriks == null) {
                String errorMsg = "";
                switch (operasi) {
                    case 3:
                        errorMsg = "Matriks tidak memiliki inverse.\n";
                        break;
                    case 4:
                        errorMsg = "Matriks tidak memiliki interpolasi polinomial.\n";
                        break;
                    case 5:
                        errorMsg = "Matriks tidak memiliki interpolasi Spline Bezier.\n";
                        break;
                    default:
                        errorMsg = "Operasi gagal atau matriks tidak valid.\n";
                        break;
                }
                Files.writeString(file, errorMsg);
            } else {
                StringBuilder hasil_builder = new StringBuilder();
                for (int i = 0; i < matriks.getRow(); i++) {
                    for (int j = 0; j < matriks.getCol(); j++) {
                        hasil_builder.append(String.format("%.3f", matriks.data[i][j]));
                        if (j < matriks.getCol() - 1) {
                            hasil_builder.append(" ");
                        }
                    }
                    if (i < matriks.getRow() - 1) {
                        hasil_builder.append("\n");
                    }
                }
                String hasil_final = hasil_builder.toString();

                Files.writeString(file, hasil_final);
            }

            System.out.println("✓ Berhasil disimpan ke: " + file.toString());

        } catch (IOException e) {
            System.out.println("✗ Error: Gagal menulis file - " + e.getMessage());
        } catch (SecurityException e) {
            System.out.println("✗ Error: Tidak memiliki izin untuk menulis file");
        } catch (Exception e) {
            System.out.println("✗ Error: " + e.getMessage());
        }
    }

    // ==================== NEW METHODS - READ FROM FILE ====================

    /**
     * Membaca file interpolasi
     * Format: x1 y1
     * x2 y2
     * Return: Matriks dengan 2 kolom [x, y]
     */
    public static Matriks readInterpolationFromFile(String path_string) {
        Path file_path = Path.of(path_string);
        try {
            String content = Files.readString(file_path).trim();
            content = content.replace(',', '.');
            String[] rows = content.split("\n");

            List<double[]> points = new ArrayList<>();

            for (String row : rows) {
                row = row.trim();
                if (row.isEmpty())
                    continue;

                String[] parts = row.split("\\s+");
                if (parts.length >= 2) {
                    double x = parseFraction(parts[0]);
                    double y = parseFraction(parts[1]);
                    points.add(new double[] { x, y });
                }
            }

            if (points.isEmpty()) {
                System.out.println("File tidak berisi data yang valid.");
                return null;
            }

            // Convert to 2D array
            int numPoints = points.size();
            double[][] data = new double[numPoints][2];

            for (int i = 0; i < numPoints; i++) {
                data[i] = points.get(i);
            }

            return new Matriks(data);

        } catch (IOException e) {
            System.out.println("File tidak ditemukan: " + path_string);
            return null;
        }
    }

    /**
     * Membaca file regresi
     * Format: x_11 x_12 ... y_1
     * x_21 x_22 ... y_2
     * ...
     * m (derajat di baris terakhir)
     * Return: Object[0] = Matriks data, Object[1] = Integer degree
     */
    public static Object[] readRegressionFromFile(String path_string) {
        Path file_path = Path.of(path_string);
        try {
            String content = Files.readString(file_path).trim();
            content = content.replace(',', '.');
            String[] rows = content.split("\n");

            List<double[]> dataPoints = new ArrayList<>();
            int degree = 1; // default

            for (String row : rows) {
                row = row.trim();
                if (row.isEmpty())
                    continue;

                String[] parts = row.split("\\s+");

                // Cek apakah baris ini adalah derajat (hanya 1 angka)
                if (parts.length == 1) {
                    degree = (int) parseFraction(parts[0]);
                } else {
                    // Baris data
                    double[] rowData = new double[parts.length];
                    for (int i = 0; i < parts.length; i++) {
                        rowData[i] = parseFraction(parts[i]);
                    }
                    dataPoints.add(rowData);
                }
            }

            // Convert to Matriks
            if (dataPoints.isEmpty()) {
                System.out.println("File tidak berisi data yang valid.");
                return null;
            }

            int numRows = dataPoints.size();
            int numCols = dataPoints.get(0).length;
            double[][] data = new double[numRows][numCols];

            for (int i = 0; i < numRows; i++) {
                data[i] = dataPoints.get(i);
            }

            Matriks dataMatrix = new Matriks(data);
            return new Object[] { dataMatrix, degree };

        } catch (IOException e) {
            System.out.println("File tidak ditemukan: " + path_string);
            return null;
        }
    }

    // ==================== NEW METHODS - WRITE TO FILE ====================

    /**
     * Menulis hasil determinan ke file
     */
    public static void writeDeterminantToFile(String nama_file, String nama_folder,
            String method, Matriks inputMatrix, double result) {
        try {
            String folder_path = new File("").getAbsolutePath();
            Path path = Path.of(folder_path, nama_folder);

            if (!Files.exists(path)) {
                Files.createDirectories(path);
            }

            Path file = path.resolve(nama_file);
            PrintWriter writer = new PrintWriter(new FileWriter(file.toFile()));

            writer.println("=== HASIL PERHITUNGAN DETERMINAN ===");
            writer.println("Metode: " + method);
            writer.println();

            writer.println("Input Matriks:");
            writeMatrixToWriter(writer, inputMatrix);
            writer.println();

            writer.println("Hasil Determinan: " + formatNumber(result));

            writer.close();

            System.out.println("✓ Berhasil disimpan ke: " + file.toString());

        } catch (IOException e) {
            System.out.println("✗ Error: Gagal menulis file - " + e.getMessage());
        } catch (SecurityException e) {
            System.out.println("✗ Error: Tidak memiliki izin untuk menulis file");
        } catch (Exception e) {
            System.out.println("✗ Error: " + e.getMessage());
        }
    }

    /**
     * Menulis hasil invers ke file
     */
    public static void writeInverseToFile(String nama_file, String nama_folder,
            String method, Matriks inputMatrix, Matriks inverseMatrix) {
        try {
            String folder_path = new File("").getAbsolutePath();
            Path path = Path.of(folder_path, nama_folder);

            if (!Files.exists(path)) {
                Files.createDirectories(path);
            }

            Path file = path.resolve(nama_file);
            PrintWriter writer = new PrintWriter(new FileWriter(file.toFile()));

            writer.println("=== HASIL PERHITUNGAN INVERS MATRIKS ===");
            writer.println("Metode: " + method);
            writer.println();

            writer.println("Input Matriks:");
            writeMatrixToWriter(writer, inputMatrix);
            writer.println();

            if (inverseMatrix != null) {
                writer.println("Matriks Invers:");
                writeMatrixToWriter(writer, inverseMatrix);
            } else {
                writer.println("Matriks tidak memiliki invers (singular/determinan = 0)");
            }

            writer.close();

            System.out.println("✓ Berhasil disimpan ke: " + file.toString());

        } catch (IOException e) {
            System.out.println("✗ Error: Gagal menulis file - " + e.getMessage());
        } catch (SecurityException e) {
            System.out.println("✗ Error: Tidak memiliki izin untuk menulis file");
        } catch (Exception e) {
            System.out.println("✗ Error: " + e.getMessage());
        }
    }

    /**
     * Menulis hasil SPL ke file (untuk solusi String array - parametrik)
     */
    public static void writeSPLToFile(String nama_file, String nama_folder,
            String method, Matriks inputMatrix, String[] solution) {
        try {
            String folder_path = new File("").getAbsolutePath();
            Path path = Path.of(folder_path, nama_folder);

            if (!Files.exists(path)) {
                Files.createDirectories(path);
            }

            Path file = path.resolve(nama_file);
            PrintWriter writer = new PrintWriter(new FileWriter(file.toFile()));

            writer.println("=== HASIL PENYELESAIAN SPL ===");
            writer.println("Metode: " + method);
            writer.println();

            writer.println("Input SPL (Matriks Augmented):");
            writeMatrixToWriter(writer, inputMatrix);
            writer.println();

            writer.println("Solusi:");
            if (solution == null || solution.length == 0) {
                writer.println("Tidak ada solusi");
            } else {
                for (int i = 0; i < solution.length; i++) {
                    writer.println(solution[i]);
                }
            }

            writer.close();

            System.out.println("✓ Berhasil disimpan ke: " + file.toString());

        } catch (IOException e) {
            System.out.println("✗ Error: Gagal menulis file - " + e.getMessage());
        } catch (SecurityException e) {
            System.out.println("✗ Error: Tidak memiliki izin untuk menulis file");
        } catch (Exception e) {
            System.out.println("✗ Error: " + e.getMessage());
        }
    }

    /**
     * Menulis hasil SPL ke file (untuk solusi double array - tunggal)
     */
    public static void writeSPLToFile(String nama_file, String nama_folder,
            String method, Matriks inputMatrix, double[] solution) {
        try {
            String folder_path = new File("").getAbsolutePath();
            Path path = Path.of(folder_path, nama_folder);

            if (!Files.exists(path)) {
                Files.createDirectories(path);
            }

            Path file = path.resolve(nama_file);
            PrintWriter writer = new PrintWriter(new FileWriter(file.toFile()));

            writer.println("=== HASIL PENYELESAIAN SPL ===");
            writer.println("Metode: " + method);
            writer.println();

            writer.println("Input SPL (Matriks Augmented):");
            writeMatrixToWriter(writer, inputMatrix);
            writer.println();

            writer.println("Solusi:");
            if (solution == null || solution.length == 0) {
                writer.println("Tidak ada solusi");
            } else {
                for (int i = 0; i < solution.length; i++) {
                    writer.println("x" + (i + 1) + " = " + formatNumber(solution[i]));
                }
            }

            writer.close();

            System.out.println("✓ Berhasil disimpan ke: " + file.toString());

        } catch (IOException e) {
            System.out.println("✗ Error: Gagal menulis file - " + e.getMessage());
        } catch (SecurityException e) {
            System.out.println("✗ Error: Tidak memiliki izin untuk menulis file");
        } catch (Exception e) {
            System.out.println("✗ Error: " + e.getMessage());
        }
    }

    /**
     * Menulis hasil interpolasi polinomial ke file
     * 
     * @param points Matriks berisi titik-titik [x, y]
     */
    public static void writeInterpolationToFile(String nama_file, String nama_folder,
            String method, Matriks points,
            double[] coefficients, double xMin, double xMax) {
        try {
            String folder_path = new File("").getAbsolutePath();
            Path path = Path.of(folder_path, nama_folder);

            if (!Files.exists(path)) {
                Files.createDirectories(path);
            }

            Path file = path.resolve(nama_file);
            PrintWriter writer = new PrintWriter(new FileWriter(file.toFile()));

            writer.println("=== HASIL INTERPOLASI POLINOMIAL ===");
            writer.println("Metode: " + method);
            writer.println();

            writer.println("Titik-titik Data:");
            for (int i = 0; i < points.getRow(); i++) {
                writer.println("(" + formatNumber(points.data[i][0]) + ", " +
                        formatNumber(points.data[i][1]) + ")");
            }
            writer.println();

            writer.println("Domain Interpolasi: [" + formatNumber(xMin) + ", " +
                    formatNumber(xMax) + "]");
            writer.println();

            writer.println("Persamaan Polinomial:");
            writer.println(Matriks.toPolynomialString(coefficients));

            writer.close();

            System.out.println("✓ Berhasil disimpan ke: " + file.toString());

        } catch (IOException e) {
            System.out.println("✗ Error: Gagal menulis file - " + e.getMessage());
        } catch (SecurityException e) {
            System.out.println("✗ Error: Tidak memiliki izin untuk menulis file");
        } catch (Exception e) {
            System.out.println("✗ Error: " + e.getMessage());
        }
    }

    /**
     * Menulis hasil interpolasi Bezier ke file
     * 
     * @param control_points Matriks berisi titik kontrol [x, y]
     */
    public static void writeBezierToFile(String nama_file, String nama_folder,
            Matriks control_points) {
        try {
            String folder_path = new File("").getAbsolutePath();
            Path path = Path.of(folder_path, nama_folder);

            if (!Files.exists(path)) {
                Files.createDirectories(path);
            }

            Path file = path.resolve(nama_file);
            PrintWriter writer = new PrintWriter(new FileWriter(file.toFile()));

            writer.println("=== HASIL INTERPOLASI SPLINA BEZIER KUBIK ===");
            writer.println();

            writer.println("Titik-titik Kontrol:");
            for (int i = 0; i < control_points.getRow(); i++) {
                writer.println("B" + i + " = (" + formatNumber(control_points.data[i][0]) + ", " +
                        formatNumber(control_points.data[i][1]) + ")");
            }

            writer.close();

            System.out.println("✓ Berhasil disimpan ke: " + file.toString());

        } catch (IOException e) {
            System.out.println("✗ Error: Gagal menulis file - " + e.getMessage());
        } catch (SecurityException e) {
            System.out.println("✗ Error: Tidak memiliki izin untuk menulis file");
        } catch (Exception e) {
            System.out.println("✗ Error: " + e.getMessage());
        }
    }

    /**
     * Menulis hasil regresi ke file
     */
    public static void writeRegressionToFile(String nama_file, String nama_folder,
            Matriks input_data, int degree, double[] coefficients) {
        try {
            String folder_path = new File("").getAbsolutePath();
            Path path = Path.of(folder_path, nama_folder);

            if (!Files.exists(path)) {
                Files.createDirectories(path);
            }

            Path file = path.resolve(nama_file);
            PrintWriter writer = new PrintWriter(new FileWriter(file.toFile()));

            writer.println("=== HASIL REGRESI POLINOMIAL BERGANDA ===");
            writer.println();

            writer.println("Jumlah variabel: " + (input_data.getCol() - 1));
            writer.println("Derajat polinom: " + degree);
            writer.println("Jumlah sampel: " + input_data.getRow());
            writer.println();

            writer.println("Input Data:");
            writeMatrixToWriter(writer, input_data);
            writer.println();

            writer.println("Persamaan Regresi:");
            writer.println(formatRegressionEquation(coefficients, input_data.getCol() - 1));

            writer.close();

            System.out.println("✓ Berhasil disimpan ke: " + file.toString());

        } catch (IOException e) {
            System.out.println("✗ Error: Gagal menulis file - " + e.getMessage());
        } catch (SecurityException e) {
            System.out.println("✗ Error: Tidak memiliki izin untuk menulis file");
        } catch (Exception e) {
            System.out.println("✗ Error: " + e.getMessage());
        }
    }

    // ==================== HELPER METHODS ====================

    /**
     * Parse string yang bisa berupa bilangan desimal atau pecahan
     * Contoh: "3.14", "22/7", "-5/2"
     */
    private static double parseFraction(String input) {
        input = input.replace(',', '.'); // Handle koma sebagai desimal

        if (input.contains("/")) {
            String[] parts = input.split("/");
            if (parts.length == 2) {
                double numerator = Double.parseDouble(parts[0].trim());
                double denominator = Double.parseDouble(parts[1].trim());
                if (denominator == 0) {
                    throw new NumberFormatException("Pembagian dengan nol");
                }
                return numerator / denominator;
            } else {
                throw new NumberFormatException("Format pecahan tidak valid");
            }
        } else {
            return Double.parseDouble(input);
        }
    }

    /**
     * Format angka dengan maksimal 3 angka di belakang koma
     */
    private static String formatNumber(double number) {
        // Cek apakah bilangan sangat kecil (mendekati nol)
        if (Math.abs(number) < 1e-10) {
            return "0.000";
        }

        // Cek apakah bilangan bulat
        if (Math.abs(number - Math.round(number)) < 1e-10) {
            return String.format("%.0f", number);
        } else {
            return String.format("%.3f", number);
        }
    }

    /**
     * Menulis matriks ke PrintWriter
     */
    private static void writeMatrixToWriter(PrintWriter writer, Matriks matrix) {
        for (int i = 0; i < matrix.getRow(); i++) {
            for (int j = 0; j < matrix.getCol(); j++) {
                writer.print(formatNumber(matrix.data[i][j]));
                if (j < matrix.getCol() - 1) {
                    writer.print("\t");
                }
            }
            writer.println();
        }
    }

    /**
     * Format persamaan regresi berganda
     */
    private static String formatRegressionEquation(double[] coefficients, int numVars) {
        StringBuilder sb = new StringBuilder();
        sb.append("y = ");

        int idx = 0;

        // Intercept (β0)
        sb.append(formatNumber(coefficients[idx++]));

        // Linear terms (β1*x1 + β2*x2 + ...)
        for (int i = 1; i <= numVars; i++) {
            if (idx >= coefficients.length)
                break;

            double coef = coefficients[idx++];
            if (coef >= 0) {
                sb.append(" + ");
            } else {
                sb.append(" - ");
                coef = Math.abs(coef);
            }
            sb.append(formatNumber(coef)).append("*x").append(i);
        }

        return sb.toString();
    }

    /**
     * Validasi file exists
     */
    public static boolean fileExists(String filepath) {
        File file = new File(filepath);
        return file.exists() && file.isFile();
    }
}