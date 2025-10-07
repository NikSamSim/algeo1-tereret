package algeo;

import algeo.modules.Determinan;
import algeo.modules.Interpolasi;
import algeo.modules.Matriks;
import algeo.modules.Matriks_Balikan;
import algeo.modules.Sistem_Persamaan_Linier;
import algeo.utils.Utils;

import java.util.InputMismatchException;
import java.util.Scanner;

public class App {
    public static void main(String[] args) {
        System.out.println("=== MATRIX CALCULATOR ===");
        Scanner scanner = new Scanner(System.in);
        Matriks matriks = null;

        while (true) {
            System.out.println("\nMenu Utama");
            System.out.println("1. Input Matriks dari Terminal");
            System.out.println("2. Input Matriks dari File (.txt)");
            System.out.println("3. Keluar");
            System.out.print("Pilih opsi (1-3): ");

            int pilihan = scanner.nextInt();
            String path;
            scanner.nextLine();
            switch (pilihan) {
                case 1:
                    System.out.println("\n--- Mode Input Manual ---");
                    matriks = Utils.makeMatriks();
                    break;
                case 2:
                    System.out.println("\n--- Mode Input dari File ---");
                    System.out.print("Masukkan path file (contoh: data/points.txt): ");
                    path = scanner.nextLine();
                    matriks = Utils.readFiles(path);
                    break;
                case 3:
                    System.out.println("\nTerima kasih telah menggunakan program ini. Sampai jumpa!");
                    return;
                default:
                    System.out.println("\nPilihan tidak valid. Silakan coba lagi.");
                    continue;

            }

            if (matriks == null) {
                System.out.println("\nGagal membuat matriks. Kembali ke menu utama.");
                continue;
            }

            System.out.println("\n======================");
            System.out.println("Matriks Anda:");
            matriks.printMatriks();
            System.out.println("======================");

            System.out.println("\nPilih operasi");
            System.out.println("1. Sistem Persamaan Linear");
            System.out.println("2. Determinan Matrks");
            System.out.println("3. Invers Matriks");
            System.out.println("4. Interpolasi Polinomial");
            System.out.println("5. Interpolasi Splina Bezier Kubik");
            System.out.println("6. Regresi Polinomial Berganda");
            System.out.print("Pilih opsi (1-6): ");

            int operasi = scanner.nextInt();
            scanner.nextLine();
            Matriks hasil = null;
            String hasil_spl = "";
            double result_det = -999;
            int metode = 0;
            switch (operasi) {
                case 1:
                    System.out.println("\nMetode Penyelesaian SPL:");
                    System.out.println("1. Eliminasi Gauss");
                    System.out.println("2. Eliminasi Gauss-Jordan");
                    System.out.println("3. Kaidah Cramer");
                    System.out.println("4. Metode Matriks Balikan");

                    System.out.println("\nPilih Metode Penyelesaian : ");

                    try {
                        metode = scanner.nextInt();
                    } catch (InputMismatchException e) {
                        System.out.println("\nInput harus berupa angka.");
                        scanner.nextLine();
                        continue;
                    }

                    if (metode == 1) {
                        Sistem_Persamaan_Linier.SPLResult hasil_gauss = Sistem_Persamaan_Linier.solveGauss(matriks);
                        for (String langkah : hasil_gauss.langkah) {
                            System.out.println(langkah);
                        }
                        System.out.println("Hasil:");
                        System.out.println(hasil_gauss.solusi);
                        hasil_spl = hasil_gauss.solusi;
                    } else if (metode == 2) {
                        Sistem_Persamaan_Linier.SPLResult hasil_gauss_jordan = Sistem_Persamaan_Linier
                                .solveGaussJordan(matriks);
                        for (String langkah : hasil_gauss_jordan.langkah) {
                            System.out.println(langkah);
                        }
                        System.out.println("\nHasil:");
                        System.out.println(hasil_gauss_jordan.solusi);
                        hasil_spl = hasil_gauss_jordan.solusi;
                    } else if (metode == 3 || metode == 4) {
                        if (matriks.getRow() == matriks.getCol() - 1) {
                            Matriks A = new Matriks(matriks.getRow(), matriks.getCol() - 1);
                            double[] b = new double[matriks.getRow()];

                            for (int i = 0; i < matriks.getRow(); i++) {
                                for (int j = 0; j < matriks.getCol() - 1; j++) {
                                    A.data[i][j] = matriks.data[i][j];
                                }
                                b[i] = matriks.data[i][matriks.getCol() - 1];
                            }

                            if (metode == 3) {
                                String hasil_cramer = Sistem_Persamaan_Linier.solveCramer(A, b);
                                System.out.println("\nHasil:");
                                System.out.println(hasil_cramer);
                                hasil_spl = hasil_cramer;
                            } else {
                                System.out.println("\n=== SPL dengan Metode Matriks Balikan ===");
                                String hasil_inverse = Sistem_Persamaan_Linier.solveInverse(A, b);
                                System.out.println("\nHasil:");
                                System.out.println(hasil_inverse);
                                hasil_spl = hasil_inverse;
                            }
                        } else {
                            System.out.println(
                                    "\nKaidah Cramer & Metode Invers hanya untuk SPL dengan jumlah persamaan = jumlah variabel.");
                        }
                    } else {
                        System.out.println("Pilihan tidak tersedia!");
                    }
                    break;
                case 2:
                    System.out.println("\nMetode Penyelesaian Determinan:");
                    System.out.println("1. Ekspansi Kofaktor");
                    System.out.println("2. Reduksi Baris");

                    System.out.println("\nPilih Metode Penyelesaian : ");
                    try {
                        metode = scanner.nextInt();
                    } catch (InputMismatchException e) {
                        System.out.println("\nInput harus berupa angka.");
                        scanner.nextLine();
                        continue;
                    }

                    if (metode == 1) {
                        result_det = Determinan.determinanKofaktor(matriks);
                    } else if (metode == 2) {
                        result_det = Determinan.determinanReduksi(matriks);
                    } else {
                        System.out.println("Pilihan tidak tersedia!");
                    }

                    System.out.println("\nHasil Determinan: ");
                    System.out.printf("%.3f\n", result_det);
                    break;
                case 3:
                    System.out.println("\nMetode Penyelesaian Inverse:");
                    System.out.println("1. Matriks Adjoin");
                    System.out.println("2. Eliminasi Gauss-Jordan");

                    System.out.println("\nPilih Metode Penyelesaian : ");
                    try {
                        metode = scanner.nextInt();
                    } catch (InputMismatchException e) {
                        System.out.println("\nInput harus berupa angka.");
                        scanner.nextLine();
                        continue;
                    }

                    if (metode == 1) {
                        hasil = Matriks_Balikan.balikanAdjoin(matriks);
                        System.out.println("\nHasil Matriks Balikan: ");
                        hasil.printMatriks();
                    } else if (metode == 2) {
                        hasil = Matriks_Balikan.balikanEliminasi(matriks);
                        System.out.println("\nHasil Matriks Balikan: ");
                        hasil.printMatriks();
                    } else {
                        System.out.println("Pilihan tidak tersedia!");
                    }

                    break;
                /*
                 * case 4:
                 * 
                 * hasil = Interpolasi.Interpolasi_Polinomial(matriks);
                 * System.out.println("\nHasil Interpolasi Polinomial: ");
                 * hasil.printMatriks();
                 * break;
                 * case 5:
                 * System.out.println("\n");
                 * hasil = Interpolasi.Interpolasi_Spline_Bezier(matriks);
                 * System.out.println("\nHasil Interpolasi Spline Bezier: ");
                 * hasil.printMatriks();
                 * break;
                 * case 6:
                 * break;
                 */
                default:
                    System.out.println("Pilihan salah!");
                    break;
            }

            System.out.println("\nApakah Anda ingin menyimpan hasil ke file?");
            System.out.println("1. Ya");
            System.out.println("2. Tidak");
            System.out.println("Pilihan penyimpanan: ");
            int simpan = scanner.nextInt();
            scanner.nextLine();

            if (simpan == 1) {
                System.out.print("\nMasukkan nama file tujuan (contoh: hasil.txt): ");
                String nama_file = scanner.nextLine();
                System.out.print("Masukkan nama folder tujuan (contoh: output): ");
                String nama_foler = scanner.nextLine();

                if (operasi == 1) {
                    Utils.writeToFile(nama_file, nama_foler, hasil_spl);
                } else if (operasi == 2) {
                    String hasil_akhir = String.valueOf(result_det);
                    Utils.writeToFile(nama_file, nama_foler, hasil_akhir);
                } else if (operasi >= 3 && operasi <= 5) {
                    Utils.writeMatriksToFile(nama_file, nama_foler, operasi, hasil);
                } /*
                   * } else { // operasi == 6
                   * }
                   */
            } else if (simpan > 2 || simpan < 1) {
                System.out.println("\nPilihan tidak valid!");
            }
        }
    }
}
