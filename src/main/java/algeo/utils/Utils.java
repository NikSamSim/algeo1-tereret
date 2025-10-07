package algeo.utils;

import algeo.modules.Matriks;
import java.util.Scanner;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class Utils {
    private static Scanner globalScanner = new Scanner(System.in);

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
                        // Cek apakah dalam format pecahan (misal: 3/4)
                        if (elements[j].contains("/")) {
                            String[] fraction = elements[j].split("/");
                            if (fraction.length == 2) {
                                double numerator = Double.parseDouble(fraction[0]);
                                double denominator = Double.parseDouble(fraction[1]);
                                if (denominator == 0) {
                                    System.out.println(
                                            "Error: Pembagian dengan nol pada baris " + (i + 1) + ", kolom " + (j + 1));
                                    return null;
                                }
                                data[i][j] = numerator / denominator;
                            } else {
                                System.out.println(
                                        "Format pecahan tidak valid pada baris " + (i + 1) + ", kolom " + (j + 1));
                                return null;
                            }
                        } else {
                            data[i][j] = Double.parseDouble(elements[j]);
                        }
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

            System.out.println("Hasil berhasil disimpan ke: " + file.toString());
        } catch (Exception e) {
            System.out.println("Error saat menyimpan file: " + e.getMessage());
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
            System.out.println("Hasil berhasil disimpan ke: " + file.toString());
        } catch (Exception e) {
            System.out.println("Error saat menyimpan file: " + e.getMessage());
        }
    }
}