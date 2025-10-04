package algeo.utils;

import algeo.modules.Matriks;
import java.util.Scanner;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class Utils {
    public static Matriks makeMatriks() {
        Scanner my_matriks = new Scanner(System.in);

        System.out.print("Masukkan jumlah baris: ");
        int baris = my_matriks.nextInt();

        System.out.print("Masukkan jumlah kolom: ");
        int kolom = my_matriks.nextInt();

        Matriks matriks_baru = new Matriks(baris, kolom);
        System.out.print("\nMasukkan elemen-elemen matriks: \n");
        for (int i = 0; i < baris; i++) {
            for (int j = 0; j < kolom; j++) {
                System.out.print("Elemen [" + i + "][" + j + "]: ");
                matriks_baru.data[i][j] = my_matriks.nextDouble();
            }
        }

        return matriks_baru;
    }

    public static Matriks readFiles(String path_string) {
        Path file_path = Path.of(path_string);
        try {
            String content = Files.readString(file_path).trim();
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
                    data[i][j] = Double.parseDouble(elements[j]);
                }
            }
            return new Matriks(data);
        } catch (IOException e) {
            System.out.println("File tidak ditemukan!");
            return null;
        } catch (NumberFormatException e) {
            System.out.println("Terdapat format angka yang tidak valid di dalam file.");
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
            System.out.println(e);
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
                switch (operasi) {
                    case 3:
                        Files.writeString(path, "Matriks tidak memiliki inverse.\n");
                        break;
                    case 4:
                        Files.writeString(path, "Matriks tidak memiliki interpolasi polinomial.\n");
                        break;
                    case 5:
                        Files.writeString(path, "Matriks tidak memiliki interpolasi Spline Bezier.");
                        break;
                    default:
                        Files.writeString(path, "Operasi gagal atau matriks tidak valid.");
                        break;
                }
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
            System.out.println("Hasil berhasil disimpan ke: " + path.toString());
        } catch (Exception e) {
            System.out.println(e);
        }
    }

}
