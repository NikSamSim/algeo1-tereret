package algeo;

import algeo.modules.Determinan;
import algeo.modules.Interpolasi;
import algeo.modules.Matriks;
import algeo.modules.Matriks_Balikan;
import algeo.modules.Sistem_Persamaan_Linier;
import algeo.utils.Utils;
import algeo.modules.PolynomialFeatures;
import algeo.modules.Regresi_Polinomial_Berganda;
import algeo.modules.Regresi_Polinomial_Helper;

import java.util.InputMismatchException;
import java.util.Scanner;

public class App {
    public static void main(String[] args) {
        System.out.println("=== MATRIX CALCULATOR ===");
        Scanner scanner = new Scanner(System.in);
        Matriks matriks = null;
        boolean gunakanMatriksYangSama = false;

        while (true) {
            // Hanya tampilkan menu input jika tidak menggunakan matriks yang sama
            if (!gunakanMatriksYangSama) {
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
                        scanner.close();
                        return;
                    default:
                        System.out.println("\nPilihan tidak valid. Silakan coba lagi.");
                        continue;
                }

                if (matriks == null) {
                    System.out.println("\nGagal membuat matriks. Kembali ke menu utama.");
                    continue;
                }
            } else {
                // Reset flag setelah digunakan
                gunakanMatriksYangSama = false;
            }

            System.out.println("\n" + "-".repeat(60));
            System.out.println("Matriks Anda:");
            matriks.printMatriks();
            System.out.println("-".repeat(60));

            System.out.println("\nPilih operasi");
            System.out.println("1. Sistem Persamaan Linear");
            System.out.println("2. Determinan Matriks");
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

                    System.out.print("\nPilih Metode Penyelesaian: ");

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
                        System.out.println("\n" + "-".repeat(60));
                        System.out.println("Hasil:");
                        System.out.println(hasil_gauss.solusi);
                        System.out.println("-".repeat(60));
                        hasil_spl = hasil_gauss.solusi;
                    } else if (metode == 2) {
                        Sistem_Persamaan_Linier.SPLResult hasil_gauss_jordan = Sistem_Persamaan_Linier
                                .solveGaussJordan(matriks);
                        for (String langkah : hasil_gauss_jordan.langkah) {
                            System.out.println(langkah);
                        }
                        System.out.println("\n" + "-".repeat(60));
                        System.out.println("\nHasil:");
                        System.out.println(hasil_gauss_jordan.solusi);
                        System.out.println("-".repeat(60));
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
                                System.out.println("\n" + "-".repeat(60));
                                System.out.println("\nHasil:");
                                System.out.println(hasil_cramer);
                                System.out.println("-".repeat(60));
                                hasil_spl = hasil_cramer;
                            } else {
                                System.out.println("\n=== SPL dengan Metode Matriks Balikan ===");
                                String hasil_inverse = Sistem_Persamaan_Linier.solveInverse(A, b);
                                System.out.println("\n" + "-".repeat(60));
                                System.out.println("Hasil:");
                                System.out.println(hasil_inverse);
                                System.out.println("-".repeat(60));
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

                    System.out.print("\nPilih Metode Penyelesaian: ");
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

                    System.out.println("\n" + "-".repeat(60));
                    System.out.println("Hasil Determinan: ");
                    System.out.printf("%.3f\n", result_det);
                    System.out.println("-".repeat(60));
                    break;

                case 3:
                    System.out.println("\nMetode Penyelesaian Inverse:");
                    System.out.println("1. Matriks Adjoin");
                    System.out.println("2. Eliminasi Gauss-Jordan");

                    System.out.print("\nPilih Metode Penyelesaian: ");
                    try {
                        metode = scanner.nextInt();
                    } catch (InputMismatchException e) {
                        System.out.println("\nInput harus berupa angka.");
                        scanner.nextLine();
                        continue;
                    }

                    if (metode == 1) {
                        hasil = Matriks_Balikan.balikanAdjoin(matriks);
                    } else if (metode == 2) {
                        hasil = Matriks_Balikan.balikanEliminasi(matriks);
                    } else {
                        System.out.println("Pilihan tidak tersedia!");
                    }

                    if (hasil != null) {
                        System.out.println("\n" + "-".repeat(60));
                        System.out.println("\nHasil Matriks Balikan: ");
                        hasil.printMatriks();
                        System.out.println("-".repeat(60));
                    }
                    break;
                case 6:
                    System.out.println("\n=== REGRESI POLINOMIAL BERGANDA ===");

                    int n2 = matriks.getRow();
                    int m2 = matriks.getCol() - 1; // kolom terakhir dianggap Y
                    Matriks dataX2 = new Matriks(n2, m2);
                    Matriks y2 = new Matriks(n2, 1);

                    // Pisahkan X dan Y dari matriks input
                    for (int i = 0; i < n2; i++) {
                        for (int j = 0; j < m2; j++) {
                            dataX2.data[i][j] = matriks.data[i][j];
                        }
                        y2.data[i][0] = matriks.data[i][m2];
                    }

                    // Tanyakan derajat polinomial
                    System.out.print("Masukkan derajat polinomial: ");
                    int derajat2 = scanner.nextInt();

                    // Hitung regresi
                    PolynomialFeatures pf2 = Regresi_Polinomial_Helper.buatMatriksX(dataX2, derajat2);
                    Matriks beta2 = Regresi_Polinomial_Berganda.regresiPolinomial(pf2, y2);

                    // Tampilkan langkah-langkah
                    System.out.println("\n=== HASIL REGRESI POLINOMIAL BERGANDA ===");
                    for (String step : Regresi_Polinomial_Berganda.steps) {
                        System.out.println(step);
                    }

                    // Tampilkan galat per baris (%Error)
                    Regresi_Polinomial_Berganda.cekGalatPerBaris(dataX2, y2, beta2, pf2.monomials);

                    // Simpan hasil untuk opsi simpan file
                    hasil = beta2;

                    // Loop prediksi
                    while (true) {
                        System.out.print("\nIngin menghitung nilai prediksi? (y/n): ");
                        String pilihPrediksi = scanner.next();
                        if (pilihPrediksi.equalsIgnoreCase("n")) break;

                        double[] xt = new double[m2];
                        System.out.println("Masukkan nilai variabel prediksi:");
                        for (int j = 0; j < m2; j++) {
                            System.out.printf("x%d: ", j + 1);
                            String input = scanner.next().replace(',', '.');
                            xt[j] = Double.parseDouble(input);
                        }

                        double yPred = Regresi_Polinomial_Berganda.prediksi(beta2, pf2.monomials, xt);
                        System.out.printf("Hasil prediksi: ŷ = %.6f%n", yPred);
                    }
                    
                    break;



                default:
                    System.out.println("Pilihan salah!");
                    break;
            }

            // Tanya apakah ingin menyimpan hasil
            System.out.println("\n" + "=".repeat(60));
            System.out.println("Apakah Anda ingin menyimpan hasil ke file?");
            System.out.println("1. Ya");
            System.out.println("2. Tidak");
            System.out.print("Pilihan penyimpanan: ");
            int simpan = scanner.nextInt();
            scanner.nextLine();

            if (simpan == 1) {
                System.out.print("\nMasukkan nama file tujuan (contoh: hasil.txt): ");
                String nama_file = scanner.nextLine();
                System.out.print("Masukkan nama folder tujuan (contoh: output): ");
                String nama_folder = scanner.nextLine();

                if (operasi == 1) {
                    Utils.writeToFile(nama_file, nama_folder, hasil_spl);
                } else if (operasi == 2) {
                    String hasil_akhir = String.valueOf(result_det);
                    Utils.writeToFile(nama_file, nama_folder, hasil_akhir);
                } else if (operasi >= 3 && operasi <= 5) {
                    Utils.writeMatriksToFile(nama_file, nama_folder, operasi, hasil);
                }

                System.out.println("Hasil berhasil disimpan!");
            } else if (simpan > 2 || simpan < 1) {
                System.out.println("\nPilihan tidak valid!");
            }

            // Tanya apakah ingin menggunakan matriks yang sama
            System.out.println("\n" + "=".repeat(60));
            System.out.println("Apakah Anda ingin melakukan operasi lain dengan matriks yang sama?");
            System.out.println("1. Ya, gunakan matriks yang sama");
            System.out.println("2. Tidak, input matriks baru");
            System.out.println("3. Keluar");
            System.out.print("Pilihan Anda: ");

            int lanjut = scanner.nextInt();
            scanner.nextLine();

            if (lanjut == 1) {
                gunakanMatriksYangSama = true;
                System.out.println("\nMenggunakan matriks yang sama untuk operasi berikutnya...");
            } else if (lanjut == 2) {
                gunakanMatriksYangSama = false;
                System.out.println("\nKembali ke menu input matriks...");
            } else if (lanjut == 3) {
                scanner.close();
                System.out.println("\nTerima kasih telah menggunakan program ini. Sampai jumpa!");
                return;
            } else {
                System.out.println("\nPilihan tidak valid. Kembali ke menu utama.");
                gunakanMatriksYangSama = false;
            }
        }
    }
}