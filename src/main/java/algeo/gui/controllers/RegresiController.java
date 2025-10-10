package algeo.gui.controllers;

import algeo.gui.utils.SceneManager;
import algeo.modules.Matriks;
import algeo.modules.PolynomialFeatures;
import algeo.modules.Regresi_Polinomial_Berganda;
import algeo.modules.Regresi_Polinomial_Helper;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.FileChooser;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.text.SimpleDateFormat;
import java.util.Date;

public class RegresiController {

    @FXML
    private TextArea inputArea;
    @FXML
    private TextArea stepsArea;
    @FXML
    private TextArea resultArea;
    @FXML
    private TextField degreeField;
    @FXML
    private TextField predictField;
    @FXML
    private Label titleLabel;
    @FXML
    private Label statusLabel;
    @FXML
    private Button predictButton;

    private Matriks beta;
    private PolynomialFeatures pf;
    private int numVars;
    private String finalResult;
    private Matriks currentDataX;
    private Matriks currentDataY;
    private int currentDegree;

    @FXML
    public void initialize() {
        statusLabel.setText("Masukkan data");
        predictButton.setDisable(true);
        degreeField.setText("1");

        inputArea.setStyle("-fx-font-family: 'Courier New'; -fx-font-size: 13px;");
        stepsArea.setStyle("-fx-font-family: 'Courier New'; -fx-font-size: 13px;");
        resultArea.setStyle("-fx-font-family: 'Courier New'; -fx-font-size: 13px;");
    }

    @FXML
    private void handleInputManual() {
        inputArea.setEditable(true);
        inputArea.clear();
        inputArea.setPromptText(
                "Format: x1 x2 ... xk y\n(satu baris per sampel)\n\nContoh (2 variabel):\n1 2 5\n2 3 8\n3 4 11");
        inputArea.requestFocus();
        inputArea.positionCaret(0);
        statusLabel.setText("Masukkan data secara manual");
    }

    @FXML
    private void handleLoadFile() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Pilih File Data Regresi");
        fileChooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("Text Files", "*.txt"));

        File file = fileChooser.showOpenDialog(SceneManager.getPrimaryStage());
        if (file != null) {
            try {
                java.util.List<String> lines = Files.readAllLines(file.toPath());
                if (lines.size() > 1) {
                    String lastLine = lines.get(lines.size() - 1).trim();
                    try {
                        int deg = Integer.parseInt(lastLine);
                        degreeField.setText(String.valueOf(deg));
                        lines.remove(lines.size() - 1);
                    } catch (NumberFormatException e) {
                        // Last line is not degree
                    }
                }

                String content = String.join("\n", lines);
                inputArea.setText(content);
                statusLabel.setText("File berhasil dimuat: " + file.getName());
            } catch (Exception e) {
                showError("Error", "Gagal membaca file: " + e.getMessage());
            }
        }
    }

    @FXML
    private void handleCalculate() {
        try {
            int degree = Integer.parseInt(degreeField.getText());
            if (degree < 1 || degree > 4) {
                showError("Error", "Derajat harus antara 1 dan 4!");
                return;
            }

            String inputText = inputArea.getText().trim();
            if (inputText.isEmpty()) {
                showError("Error", "Masukkan data terlebih dahulu!");
                return;
            }

            String[] lines = inputText.split("\n");
            int n = lines.length;

            if (n == 0) {
                showError("Error", "Tidak ada data!");
                return;
            }

            String[] firstLine = lines[0].trim().split("\\s+");
            int k = firstLine.length - 1;
            numVars = k;

            if (k < 1 || k > 3) {
                showError("Error", "Jumlah variabel harus antara 1 dan 3!");
                return;
            }

            double[][] dataX = new double[n][k];
            double[][] dataY = new double[n][1];

            for (int i = 0; i < n; i++) {
                String line = lines[i].trim();
                if (line.isEmpty()) {
                    throw new NumberFormatException("Baris " + (i + 1) + " kosong!");
                }

                String[] tokens = line.split("\\s+");
                if (tokens.length != k + 1) {
                    throw new NumberFormatException(
                            "Baris " + (i + 1) + " tidak konsisten! Harus ada " + (k + 1) + " nilai.");
                }

                for (int j = 0; j < k; j++) {
                    dataX[i][j] = algeo.utils.Utils.parseAngka(tokens[j]);
                }
                dataY[i][0] = algeo.utils.Utils.parseAngka(tokens[k]);
            }

            currentDataX = new Matriks(dataX);
            currentDataY = new Matriks(dataY);
            currentDegree = degree;

            // SECTION 1: INPUT
            StringBuilder inputDisplay = new StringBuilder();
            inputDisplay.append("═══ DATA INPUT ═══\n\n");
            inputDisplay.append(String.format("Variabel: %d | Derajat: %d | Sampel: %d\n\n", k, degree, n));

            inputDisplay.append("Data (X | y):\n");
            for (int i = 0; i < n; i++) {
                for (int j = 0; j < k; j++) {
                    inputDisplay.append(String.format("%10.3f", dataX[i][j]));
                }
                inputDisplay.append(" |");
                inputDisplay.append(String.format("%10.3f", dataY[i][0]));
                inputDisplay.append("\n");
            }

            inputArea.setText(inputDisplay.toString());
            inputArea.setEditable(false);

            // SECTION 2: LANGKAH-LANGKAH
            StringBuilder steps = new StringBuilder();
            steps.append("═══ PROSES PERHITUNGAN ═══\n\n");

            Regresi_Polinomial_Berganda.steps.clear();
            beta = Regresi_Polinomial_Berganda.regresiPolinomial(currentDataX, currentDataY, degree);

            if (beta == null) {
                showError("Error", "Matriks singular, tidak dapat dihitung!");
                return;
            }

            for (String step : Regresi_Polinomial_Berganda.steps) {
                steps.append(step).append("\n");
            }

            stepsArea.setText(steps.toString());

            pf = Regresi_Polinomial_Helper.buatMatriksX(currentDataX, degree);

            // SECTION 3: HASIL
            StringBuilder result = new StringBuilder();
            result.append("═══ HASIL ═══\n\n");
            result.append("Persamaan Regresi:\n\n");
            result.append(Regresi_Polinomial_Berganda.buildPersamaan(beta, pf.monomials));
            result.append("\n\nKoefisien:\n");
            for (int i = 0; i < beta.getRow(); i++) {
                result.append(String.format("β%-2d = %12.6f\n", i, beta.data[i][0]));
            }

            resultArea.setText(result.toString());
            finalResult = result.toString();

            statusLabel.setText("Perhitungan selesai - Klik 'Save' untuk menyimpan hasil");
            predictButton.setDisable(false);

        } catch (NumberFormatException e) {
            showError("Format Error", "Format input tidak valid!\n\n" + e.getMessage() +
                    "\n\nGunakan format:\n- Desimal: 1.5 atau 1,5\n- Pecahan: 1/2");
        } catch (Exception e) {
            showError("Error", "Terjadi kesalahan: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @FXML
    private void handlePredict() {
        if (beta == null || pf == null) {
            showError("Error", "Hitung regresi terlebih dahulu!");
            return;
        }

        String predictText = predictField.getText().trim();
        if (predictText.isEmpty()) {
            showError("Error", "Masukkan nilai variabel untuk prediksi!");
            predictField.requestFocus();
            return;
        }

        try {
            String[] values = predictText.split("\\s+");

            if (values.length != numVars) {
                showError("Error", "Masukkan " + numVars + " nilai variabel!");
                predictField.requestFocus();
                return;
            }

            double[] xt = new double[numVars];
            for (int i = 0; i < numVars; i++) {
                xt[i] = algeo.utils.Utils.parseAngka(values[i]);
            }

            Regresi_Polinomial_Berganda.steps.clear();
            double yt = Regresi_Polinomial_Berganda.prediksi(beta, pf.monomials, xt);

            StringBuilder predResult = new StringBuilder();
            predResult.append("═══ PREDIKSI ═══\n\n");
            predResult.append("Input:\n");
            for (int i = 0; i < numVars; i++) {
                predResult.append(String.format("  x%-2d = %10.6f\n", i + 1, xt[i]));
            }
            predResult.append(String.format("\nHasil:\n  y  = %10.6f", yt));

            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("Hasil Prediksi");
            alert.setHeaderText(null);
            alert.setContentText(predResult.toString());
            alert.showAndWait();

            statusLabel.setText("Prediksi berhasil untuk y = " + String.format("%.6f", yt));

        } catch (NumberFormatException e) {
            showError("Error", "Format angka tidak valid!");
            predictField.requestFocus();
        } catch (Exception e) {
            showError("Error", "Terjadi kesalahan: " + e.getMessage());
        }
    }

    @FXML
    private void handleSave() {
        if (finalResult == null || finalResult.isEmpty()) {
            showError("Error", "Tidak ada hasil untuk disimpan!");
            return;
        }

        StringBuilder saveContent = new StringBuilder();
        saveContent.append("═════════════════════════════════\n");
        saveContent.append("REGRESI POLINOMIAL BERGANDA\n");
        saveContent.append("═════════════════════════════════\n\n");
        saveContent.append(String.format("Variabel: %d | Derajat: %d\n", numVars, currentDegree));
        saveContent.append("Tanggal: ").append(new SimpleDateFormat("dd/MM/yyyy HH:mm:ss").format(new Date()))
                .append("\n");

        saveContent.append("DATA INPUT\n");
        saveContent.append("Data (X | y):\n");
        for (int i = 0; i < currentDataX.getRow(); i++) {
            for (int j = 0; j < currentDataX.getCol(); j++) {
                saveContent.append(String.format("%", currentDataX.data[i][j]));
            }
            saveContent.append(" |");
            saveContent.append(String.format("%10.3f", currentDataY.data[i][0]));
            saveContent.append("\n");
        }
        saveContent.append("\n");

        saveContent.append(finalResult);

        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Simpan Hasil");
        fileChooser.setInitialFileName("Regresi_" +
                new SimpleDateFormat("yyyyMMdd_HHmmss").format(new Date()) + ".txt");
        fileChooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("Text Files", "*.txt"));

        File file = fileChooser.showSaveDialog(SceneManager.getPrimaryStage());
        if (file != null) {
            try (FileWriter writer = new FileWriter(file)) {
                writer.write(saveContent.toString());
                statusLabel.setText("File berhasil disimpan: " + file.getName());

                Alert alert = new Alert(Alert.AlertType.INFORMATION);
                alert.setTitle("Berhasil");
                alert.setHeaderText("File Tersimpan");
                alert.setContentText("Hasil berhasil disimpan ke:\n" + file.getAbsolutePath());
                alert.showAndWait();

            } catch (IOException e) {
                showError("Error", "Gagal menyimpan file: " + e.getMessage());
            }
        }
    }

    @FXML
    private void handleClear() {
        inputArea.clear();
        stepsArea.clear();
        resultArea.clear();
        predictField.clear();
        degreeField.setText("1");
        inputArea.setEditable(true);
        beta = null;
        pf = null;
        finalResult = null;
        currentDataX = null;
        currentDataY = null;
        predictButton.setDisable(true);
        statusLabel.setText("Data telah dihapus");
    }

    @FXML
    private void handleBack() {
        SceneManager.switchScene("main-menu");
    }

    private void showError(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}