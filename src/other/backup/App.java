package algeo;

import algeo.modules.Determinan;
import algeo.modules.Interpolasi;
import algeo.modules.Matriks;
import algeo.modules.Matriks_Balikan;
import algeo.modules.PolynomialFeatures;
import algeo.modules.Regresi_Polinomial_Berganda;
import algeo.modules.Regresi_Polinomial_Helper;
import algeo.modules.Sistem_Persamaan_Linier;
import algeo.modules.EliminationResult;
import algeo.utils.Utils;

import java.util.InputMismatchException;
import java.util.Scanner;

public class App {
    private static Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
        System.out.println("╔════════════════════════════════════════════════════════════╗");
        System.out.println("║         MATRIX CALCULATOR & LINEAR ALGEBRA SOLVER          ║");
        System.out.println("╚════════════════════════════════════════════════════════════╝");

        while (true) {
            int operasi = menuOperasi();

            if (operasi == 6) {
                System.out.println("\nTerima kasih telah menggunakan program ini. Sampai jumpa!");
                scanner.close();
                return;
            }

            // Proses berdasarkan operasi
            switch (operasi) {
                case 1:
                    prosesSPL();
                    break;
                case 2:
                    prosesDeterminan();
                    break;
                case 3:
                    prosesInvers();
                    break;
                case 4:
                    prosesInterpolasi();
                    break;
                case 5:
                    prosesRegresi();
                    break;
                default:
                    System.out.println("Pilihan tidak valid!");
            }

            // Tanya lanjut atau tidak
            System.out.println("\n" + "=".repeat(60));
            System.out.println("Apakah Anda ingin melakukan operasi lain?");
            System.out.println("1. Ya");
            System.out.println("2. Tidak (Keluar)");
            System.out.print("Pilihan Anda: ");

            int lanjut = getIntInput();
            if (lanjut != 1) {
                System.out.println("\nTerima kasih telah menggunakan program ini. Sampai jumpa!");
                scanner.close();
                return;
            }
        }
    }

    // === MENU ===

    private static int menuOperasi() {
        System.out.println("\n" + "=".repeat(60));
        System.out.println("PILIH OPERASI");
        System.out.println("=".repeat(60));
        System.out.println("1. Sistem Persamaan Linier (SPL)");
        System.out.println("2. Determinan Matriks");
        System.out.println("3. Invers Matriks");
        System.out.println("4. Interpolasi");
        System.out.println("5. Regresi Polinomial Berganda");
        System.out.println("6. Keluar");
        System.out.print("Masukkan pilihan Anda (1-6): ");

        return getIntInput();
    }

    private static int menuMetode(String[] metodeList) {
        System.out.println("\n" + "-".repeat(60));
        System.out.println("PILIH METODE");
        System.out.println("-".repeat(60));
        for (int i = 0; i < metodeList.length; i++) {
            System.out.println((i + 1) + ". " + metodeList[i]);
        }
        System.out.print("Masukkan pilihan Anda (1-" + metodeList.length + "): ");

        return getIntInput();
    }

    private static int menuInput() {
        System.out.println("\n" + "-".repeat(60));
        System.out.println("PILIH SUMBER INPUT");
        System.out.println("-".repeat(60));
        System.out.println("1. Input Manual dari Terminal");
        System.out.println("2. Input dari File (.txt)");
        System.out.print("Masukkan pilihan Anda (1-2): ");

        return getIntInput();
    }

    private static Matriks inputMatriks(String input_type, String example_file) {
        int inputMode = menuInput();
        Matriks matriks = null;

        if (inputMode == 1) {
            System.out.println("\n" + "-".repeat(60));
            System.out.println("INPUT MANUAL");
            System.out.println("-".repeat(60));
            if (input_type != null && !input_type.isEmpty()) {
                System.out.println("Format: " + input_type);
            }
            matriks = Utils.inputManualMatriks(scanner); // here
        } else if (inputMode == 2) {
            System.out.println("\n" + "-".repeat(60));
            System.out.println("INPUT DARI FILE");
            System.out.println("-".repeat(60));
            // System.out.print("Masukkan path file (contoh: " + example_file + "): ");
            // String path = scanner.nextLine();
            matriks = Utils.inputMatriksDariFile(scanner); // here
        } else {
            System.out.println("Pilihan input tidak valid!");
            return null;
        }

        if (matriks == null) {
            System.out.println("Gagal membaca matriks!");
        }

        return matriks;
    }

    // === PEMROSESAN TIAP OPERASI ===

    private static void prosesSPL() {
        System.out.println("\n\n" + "═".repeat(60));
        System.out.println("SISTEM PERSAMAAN LINIER (SPL)");
        System.out.println("═".repeat(60));

        // Pilih metode
        String[] metodeList = {
                "Eliminasi Gauss",
                "Eliminasi Gauss-Jordan",
                "Kaidah Cramer",
                "Metode Matriks Balikan"
        };
        int metode = menuMetode(metodeList);

        if (metode < 1 || metode > 4) {
            System.out.println("Pilihan metode tidak valid!");
            return;
        }

        Matriks matriks = inputMatriks("Matriks Augmented [A|b]", "test/spl_1.txt");
        if (matriks == null)
            return;

        // Tampilkan input
        System.out.println("\n" + "-".repeat(60));
        System.out.println("Matriks SPL (Augmented):");
        matriks.printMatriks();
        System.out.println("-".repeat(60) + "\n");

        // Proses sesuai metode
        String hasil_spl = "";
        String namaMetode = metodeList[metode - 1];

        if (metode == 1) {
            System.out.println("═".repeat(60));
            System.out.println("SPL DENGAN METODE ELIMINASI GAUSS");
            System.out.println("═".repeat(60));
            Sistem_Persamaan_Linier.SPLResult hasil = Sistem_Persamaan_Linier.solveGauss(matriks);
            for (String langkah : hasil.langkah) {
                System.out.println(langkah);
            }
            hasil_spl = hasil.solusi;
        } else if (metode == 2) {
            System.out.println("═".repeat(60));
            System.out.println("SPL DENGAN METODE ELIMINASI GAUSS-JORDAN");
            System.out.println("═".repeat(60));
            Sistem_Persamaan_Linier.SPLResult hasil = Sistem_Persamaan_Linier.solveGaussJordan(matriks);
            for (String langkah : hasil.langkah) {
                System.out.println(langkah);
            }
            hasil_spl = hasil.solusi;
        } else if (metode == 3 || metode == 4) {
            System.out.println("═".repeat(60));
            if (metode == 3) {
                System.out.println("SPL DENGAN KAIDAH CRAMER");
            } else {
                System.out.println("SPL DENGAN METODE MATRIKS BALIKAN");
            }
            System.out.println("═".repeat(60));
            // Pisahkan A dan b
            if (matriks.getRow() != matriks.getCol() - 1) {
                System.out.println(namaMetode + " hanya untuk SPL dengan jumlah persamaan = jumlah variabel!");
                return;
            }

            Matriks A = new Matriks(matriks.getRow(), matriks.getCol() - 1);
            double[] b = new double[matriks.getRow()];

            for (int i = 0; i < matriks.getRow(); i++) {
                for (int j = 0; j < matriks.getCol() - 1; j++) {
                    A.data[i][j] = matriks.data[i][j];
                }
                b[i] = matriks.data[i][matriks.getCol() - 1];
            }

            if (metode == 3) {
                //hasil_spl = Sistem_Persamaan_Linier.solveCramer(A, b);
            } else {
                //hasil_spl = Sistem_Persamaan_Linier.solveInverse(A, b);
            }
        }

        // Tampilkan hasil
        System.out.println("─".repeat(60));
        System.out.println("HASIL PENYELESAIAN SPL");
        System.out.println("─".repeat(60));
        System.out.println(hasil_spl);
        System.out.println("─".repeat(60));

        // Tanya simpan
        simpanHasilSPL(namaMetode, matriks, hasil_spl);
    }

    // PEMROSESAN DETERMINAN
    private static void prosesDeterminan() {
        System.out.println("\n\n" + "═".repeat(60));
        System.out.println("DETERMINAN MATRIKS");
        System.out.println("═".repeat(60));

        // Pilih metode
        String[] metodeList = {
                "Ekspansi Kofaktor",
                "Reduksi Baris (OBE)"
        };
        int metode = menuMetode(metodeList);

        if (metode < 1 || metode > 2) {
            System.out.println("Pilihan metode tidak valid!");
            return;
        }

        // Pilih input
        Matriks matriks = inputMatriks("Matriks Persegi", "test/determinan_1.txt");
        if (matriks == null)
            return;

        // Validasi matriks persegi
        if (!Matriks.isSquareMatrix(matriks)) {
            System.out.println("Matriks harus persegi untuk menghitung determinan!");
            return;
        }

        // Tampilkan input
        System.out.println("\n" + "-".repeat(60));
        System.out.println("Matriks Awal:");
        matriks.printMatriks();
        System.out.println("-".repeat(60));

        // Hitung determinan
        double result = 0;
        String namaMetode = metodeList[metode - 1];

        if (metode == 1) {
            System.out.println("\n" + "═".repeat(60));
            System.out.println("DETERMINAN DENGAN METODE EKSPANSI KOFAKTOR");
            System.out.println("═".repeat(60));
            result = Determinan.determinanKofaktor(matriks);
        } else {
            System.out.println("\n" + "═".repeat(60));
            System.out.println("DETERMINAN DENGAN METODE REDUKSI BARIS");
            System.out.println("═".repeat(60));
            result = Determinan.determinanReduksiSilent(matriks);
        }

        // Tampilkan hasil
        System.out.println("\n" + "─".repeat(60));
        System.out.println("HASIL DETERMINAN");
        System.out.println("─".repeat(60));
        System.out.printf("det(A) = %.3f\n", result);
        System.out.println("─".repeat(60));

        // Tanya simpan
        simpanHasilDeterminan(namaMetode, matriks, result);
    }

    private static void prosesInvers() {
        System.out.println("\n\n" + "═".repeat(60));
        System.out.println("INVERS MATRIKS");
        System.out.println("═".repeat(60));

        // Pilih metode
        String[] metodeList = {
                "Metode Adjoin",
                "Eliminasi Gauss-Jordan"
        };
        int metode = menuMetode(metodeList);

        if (metode < 1 || metode > 2) {
            System.out.println("Pilihan metode tidak valid!");
            return;
        }

        Matriks matriks = inputMatriks("Matriks Persegi", "test/inverse_1.txt");
        if (matriks == null)
            return;

        // Validasi matriks persegi
        if (!Matriks.isSquareMatrix(matriks)) {
            System.out.println("Matriks harus persegi untuk menghitung invers!");
            return;
        }

        // Tampilkan input
        System.out.println("\n" + "-".repeat(60));
        System.out.println("Matriks Awal:");
        matriks.printMatriks();
        System.out.println("-".repeat(60));

        // Hitung invers
        Matriks hasil = null;
        String namaMetode = metodeList[metode - 1];

        if (metode == 1) {
            System.out.println("\n" + "═".repeat(60));
            System.out.println("INVERS DENGAN METODE MATRIKS ADJOIN");
            System.out.println("═".repeat(60));
            hasil = Matriks_Balikan.balikanAdjoin(matriks);
        } else {
            System.out.println("\n" + "═".repeat(60));
            System.out.println("INVERS DENGAN METODE ELIMINASI GAUSS-JORDAN");
            System.out.println("═".repeat(60));
            hasil = Matriks_Balikan.balikanEliminasi(matriks);
        }

        // Tampilkan hasil
        System.out.println("\n" + "─".repeat(60));
        System.out.println("HASIL INVERS MATRIKS");
        System.out.println("─".repeat(60));
        hasil.printMatriks();
        System.out.println("─".repeat(60));
        // Tanya simpan
        simpanHasilInvers(namaMetode, matriks, hasil);
    }

    private static void prosesInterpolasi() {
        System.out.println("\n\n" + "═".repeat(60));
        System.out.println("INTERPOLASI");
        System.out.println("═".repeat(60));

        // Pilih jenis interpolasi
        String[] jenisInterpolasi = {
                "Interpolasi Polinomial",
                "Interpolasi Splina Bézier Kubik"
        };

        System.out.println("\n" + "-".repeat(60));
        System.out.println("PILIH JENIS INTERPOLASI");
        System.out.println("-".repeat(60));
        for (int i = 0; i < jenisInterpolasi.length; i++) {
            System.out.println((i + 1) + ". " + jenisInterpolasi[i]);
        }
        System.out.print("Masukkan pilihan Anda (1-2): ");

        int jenis = getIntInput();

        if (jenis == 1) {
            prosesInterpolasiPolinomial();
        } else if (jenis == 2) {
            prosesInterpolasiBezier();
        } else {
            System.out.println("Pilihan tidak valid!");
        }
    }

    private static void prosesInterpolasiPolinomial() {
        // Pilih input
        int inputMode = menuInput();

        // here Matriks points = Utils.inputPoints("test/polinomial_1.txt", 10, 3);
        Matriks points = null;

        if (inputMode == 1) {
            // Input manual
            points = Utils.inputTitikInterpolasiManual(scanner);
        } else if (inputMode == 2) {
            // Input dari file
            points = Utils.inputTitikInterpolasiDariFile(scanner);
        } else {
            System.out.println("Mode input tidak valid!");
            return;
        }

        if (points == null)
            return;

        // Matriks points = Utils.inputTitikInterpolasiManual(scanner);
        // if (points == null)
        // return;

        // Tampilkan input
        System.out.println("\n" + "-".repeat(60));
        System.out.println("Titik-titik Data:");
        for (int i = 0; i < points.getRow(); i++) {
            System.out.printf("Titik %d: (%.3f, %.3f)\n",
                    i + 1, points.data[i][0], points.data[i][1]);
        }
        System.out.println("-".repeat(60));

        // Proses interpolasi
        EliminationResult result = Interpolasi.interpolasiPolinomial(points);

        // Tampilkan langkah-langkah
        System.out.println("\n" + "═".repeat(60));
        System.out.println("PROSES INTERPOLASI POLINOMIAL");
        System.out.println("═".repeat(60));
        for (String langkah : result.langkah) {
            System.out.println(langkah);
        }

        // Ambil koefisien dari hasil
        double[] coefficients = result.hasil.getColArray(0);

        // Tampilkan hasil
        System.out.println("\n" + "─".repeat(60));
        System.out.println("HASIL INTERPOLASI POLINOMIAL");
        System.out.println("─".repeat(60));
        System.out.println("Persamaan Polinomial:");
        System.out.println(Matriks.toPolynomialString(coefficients));
        System.out.println("─".repeat(60));

        // Domain interpolasi
        double xMin = points.data[0][0];
        double xMax = points.data[0][0];
        for (int i = 1; i < points.getRow(); i++) {
            if (points.data[i][0] < xMin)
                xMin = points.data[i][0];
            if (points.data[i][0] > xMax)
                xMax = points.data[i][0];
        }
        System.out.printf("Domain Interpolasi: [%.3f, %.3f]\n", xMin, xMax);
        System.out.println("─".repeat(60));

        // Tanya apakah mau evaluasi di titik tertentu
        System.out.println("\n" + "-".repeat(60));
        System.out.print("Evaluasi polinomial di titik tertentu? (1=Ya, 2=Tidak): ");
        int evaluasi = getIntInput();

        if (evaluasi == 1) {
            while (true) {
                System.out.print("\nMasukkan nilai x (atau ketik 'selesai' untuk berhenti): ");
                String input = scanner.nextLine().trim();

                if (input.equalsIgnoreCase("selesai")) {
                    break;
                }

                try {
                    double x = Double.parseDouble(input.replace(',', '.'));
                    double y = Interpolasi.nilaiInterpolasiPolinomial(points, x);

                    System.out.println("\n" + "-".repeat(60));
                    System.out.printf("Hasil: f(%.3f) = %.3f\n", x, y);
                    System.out.println("-".repeat(60));

                } catch (NumberFormatException e) {
                    System.out.println("Input tidak valid!");
                }
            }
        }

        // Tanya simpan
        simpanHasilInterpolasi("Interpolasi Polinomial", points, coefficients, xMin, xMax);
    }

    private static void prosesInterpolasiBezier() {
        // Pilih input
        int inputMode = menuInput();

        // Matriks points = Utils.inputPoints("test/bezier_1.txt", 10, 3);
        Matriks points = null;

        if (inputMode == 1) {
            points = Utils.inputTitikInterpolasiManual(scanner);
        } else if (inputMode == 2) {
            points = Utils.inputTitikInterpolasiDariFile(scanner);
        } else {
            System.out.println("Mode input tidak valid!");
            return;
        }

        if (points == null)
            return;

        // Validasi jumlah titik
        if (points.getRow() > 10) {
            System.out.println("Jumlah titik maksimal 10!");
            return;
        }

        if (points.getRow() < 3) {
            System.out.println("Minimal 3 titik untuk interpolasi Bézier!");
            return;
        }

        // Tampilkan input
        System.out.println("\n" + "-".repeat(60));
        System.out.println("Titik-titik Interpolasi:");
        for (int i = 0; i < points.getRow(); i++) {
            System.out.printf("S%d: (%.3f, %.3f)\n",
                    i, points.data[i][0], points.data[i][1]);
        }
        System.out.println("-".repeat(60));

        // Proses interpolasi Bézier
        System.out.println("\n" + "═".repeat(60));
        System.out.println("PROSES INTERPOLASI SPLINA BÉZIER KUBIK");
        System.out.println("═".repeat(60));

        EliminationResult hasil_bezier = Interpolasi.interpolasiSplineBezier(points);

        // Tampilkan langkah-langkah
        for (String langkah : hasil_bezier.langkah) {
            System.out.println(langkah);
        }

        // Hasil berupa titik kontrol internal (B1, B2, ..., Bn-1)
        Matriks control_points = hasil_bezier.hasil;

        // Tampilkan hasil
        System.out.println("\n" + "─".repeat(60));
        System.out.println("HASIL INTERPOLASI SPLINA BÉZIER KUBIK");
        System.out.println("─".repeat(60));
        System.out.println("\nTitik-titik Kontrol Internal:");
        for (int i = 0; i < control_points.getRow(); i++) {
            System.out.printf("B%d = (%.3f, %.3f)\n",
                    i + 1, control_points.data[i][0], control_points.data[i][1]);
        }
        System.out.println("─".repeat(60));

        // Simpan hasil
        simpanHasilBezier(control_points);
    }

    // PROSES REGRESI
    private static void prosesRegresi() {
        // Pilih mode input: 1 = manual, 2 = file
        int inputMode = menuInput();

        Utils.RegresiInput input = null;
        if (inputMode == 1) {
            input = Utils.inputManualRegresi(scanner);
        } else if (inputMode == 2) {
            input = Utils.inputRegresiDariFile(scanner);
        } else {
            System.out.println("Mode input tidak valid!");
            return;
        }

        if (input == null)
            return; // gagal baca input

        System.out.println("\n\n" + "═".repeat(60));
        System.out.println("REGRESI POLINOMIAL BERGANDA");
        System.out.println("═".repeat(60));

        Matriks dataX = input.dataX;
        Matriks y = input.y;
        int degree = input.derajat;

        // Validasi ukuran
        int numVars = dataX.getCol();
        int numSamples = dataX.getRow();

        if (numVars > 3) {
            System.out.println("Jumlah variabel maksimal 3!");
            return;
        }
        if (numVars < 1) {
            System.out.println("Minimal 1 variabel!");
            return;
        }
        if (degree > 4) {
            System.out.println("Derajat maksimal 4!");
            return;
        }
        if (degree < 1) {
            System.out.println("Derajat minimal 1!");
            return;
        }

        // Tampilkan input
        System.out.println("\n" + "-".repeat(60));
        System.out.println("Data Regresi:");
        System.out.println("Jumlah variabel: " + numVars);
        System.out.println("Derajat polinom: " + degree);
        System.out.println("Jumlah sampel: " + numSamples);
        System.out.println("\nMatriks X:");
        dataX.printMatriks();
        System.out.println("\nMatriks y:");
        y.printMatriks();
        System.out.println("-".repeat(60));

        // Proses regresi
        System.out.println("\n" + "═".repeat(60));
        System.out.println("PROSES REGRESI POLINOMIAL BERGANDA");
        System.out.println("═".repeat(60));

        Regresi_Polinomial_Berganda.steps.clear();
        Matriks beta = Regresi_Polinomial_Berganda.regresiPolinomial(dataX, y, degree);

        // Tampilkan langkah-langkah (jika ada)
        for (String langkah : Regresi_Polinomial_Berganda.steps) {
            System.out.println(langkah);
        }

        if (beta == null) {
            System.out.println("\n✗ Gagal menghitung regresi (matriks singular)!");
            return;
        }

        // Ambil polynomial features untuk membangun persamaan
        PolynomialFeatures pf = Regresi_Polinomial_Helper.buatMatriksX(dataX, degree);

        // Tampilkan hasil
        System.out.println("\n" + "─".repeat(60));
        System.out.println("HASIL REGRESI POLINOMIAL BERGANDA");
        System.out.println("─".repeat(60));
        System.out.println("Persamaan Regresi:");
        System.out.println(Regresi_Polinomial_Berganda.buildPersamaan(beta, pf.monomials));
        System.out.println("\nKoefisien Beta:");
        beta.printMatriks();
        System.out.println("─".repeat(60));

        // Tanya apakah mau prediksi
        System.out.println("\n" + "-".repeat(60));
        System.out.print("Prediksi nilai untuk input baru? (1=Ya, 2=Tidak): ");
        int prediksi = getIntInput();

        if (prediksi == 1) {
            while (true) {
                System.out.print("\nMasukkan nilai variabel (format: x1 x2 ... xn) atau ketik 'selesai': ");
                String line = scanner.nextLine().trim();
                if (line.equalsIgnoreCase("selesai"))
                    break;

                String[] parts = line.split("\\s+");
                if (parts.length != numVars) {
                    System.out.println("✗ Harus memasukkan " + numVars + " nilai variabel!");
                    continue;
                }

                try {
                    double[] xt = new double[numVars];
                    for (int i = 0; i < numVars; i++) {
                        xt[i] = Double.parseDouble(parts[i].replace(',', '.'));
                    }

                    // Prediksi
                    Regresi_Polinomial_Berganda.steps.clear();

                    System.out.println("\n" + "-".repeat(60));
                    System.out.println("HASIL PREDIKSI:");
                    System.out.println("-".repeat(60));
                    for (String langkah : Regresi_Polinomial_Berganda.steps) {
                        System.out.println(langkah);
                    }
                    System.out.println("-".repeat(60));
                } catch (NumberFormatException e) {
                    System.out.println("✗ Format angka tidak valid!");
                }
            }
        }

        // Simpan hasil (gunakan matriks X, derajat, dan koefisien)
        simpanHasilRegresi(dataX, degree, beta.getColArray(0));
    }

    // === FUNGSI SIMPAN HASIL ===
    private static void simpanHasilSPL(String metode, Matriks input, String solusi) {
        if (!tanyaSimpanFile())
            return;

        String[] destination = inputFileDestination();
        String[] solusiArray = solusi.split("\n");

        Utils.writeSPLToFile(destination[0], destination[1], metode, input, solusiArray);
    }

    private static void simpanHasilDeterminan(String metode, Matriks input, double hasil) {
        if (!tanyaSimpanFile())
            return;

        String[] destination = inputFileDestination();

        Utils.writeDeterminantToFile(destination[0], destination[1], metode, input, hasil);
    }

    private static void simpanHasilInvers(String metode, Matriks input, Matriks hasil) {
        if (!tanyaSimpanFile())
            return;

        String[] destination = inputFileDestination();

        Utils.writeInverseToFile(destination[0], destination[1], metode, input, hasil);
    }

    private static void simpanHasilInterpolasi(String metode, Matriks points,
            double[] coefficients, double xMin, double xMax) {
        if (!tanyaSimpanFile())
            return;

        String[] destination = inputFileDestination();

        Utils.writeInterpolationToFile(destination[0], destination[1], metode,
                points, coefficients, xMin, xMax);
    }

    private static void simpanHasilBezier(Matriks control_points) {
        if (!tanyaSimpanFile())
            return;

        String[] destination = inputFileDestination();

        Utils.writeBezierToFile(destination[0], destination[1], control_points);
    }

    private static void simpanHasilRegresi(Matriks input_data, int degree, double[] coefficients) {
        if (!tanyaSimpanFile())
            return;

        String[] destination = inputFileDestination();

        Utils.writeRegressionToFile(destination[0], destination[1], input_data, degree, coefficients);
    }

    // === HELPER FUNCTIONS ===

    private static int getIntInput() {
        while (true) {
            try {
                int input = scanner.nextInt();
                scanner.nextLine();
                return input;
            } catch (InputMismatchException e) {
                System.out.print("Input harus berupa angka!");
            }
        }
    }

    private static boolean tanyaSimpanFile() {
        System.out.println("\n" + "=".repeat(60));
        System.out.print("Simpan hasil ke file? (1=Ya, 2=Tidak): ");
        int simpan = getIntInput();
        return simpan == 1;
    }

    private static String[] inputFileDestination() {
        System.out.print("Nama file (contoh: hasil.txt): ");
        String namaFile = scanner.nextLine();
        System.out.print("Nama folder (contoh: output): ");
        String namaFolder = scanner.nextLine();

        return new String[] { namaFile, namaFolder };
    }
}
