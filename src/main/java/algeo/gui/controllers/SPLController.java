package algeo.gui.controllers;

import algeo.gui.utils.SceneManager;
import algeo.modules.Matriks;
import algeo.modules.Sistem_Persamaan_Linier;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.FileChooser;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.text.SimpleDateFormat;
import java.util.Date;

public class SPLController {

    @FXML
    private TextArea inputArea;
    @FXML
    private TextArea stepsArea;
    @FXML
    private TextArea resultArea;
    @FXML
    private Label titleLabel;
    @FXML
    private Label statusLabel;

    private String selectedMethod;
    private Matriks currentMatrix;
    private Matriks inputMatrix;
    private String finalResult;

    @FXML
    public void initialize() {
        statusLabel.setText("Masukkan data");

        // Set font
        inputArea.setStyle("-fx-font-family: 'Courier New'; -fx-font-size: 13px;");
        stepsArea.setStyle("-fx-font-family: 'Courier New'; -fx-font-size: 13px;");
        resultArea.setStyle("-fx-font-family: 'Courier New'; -fx-font-size: 13px;");
    }

    public void setMethod(String method) {
        this.selectedMethod = method;
        if (titleLabel != null) {
            titleLabel.setText("SPL dengan Metode " + method);
        }
    }

    @FXML
    private void handleInputManual() {
        inputArea.setEditable(true);
        inputArea.clear();
        inputArea.setPromptText("Masukkan matriks persegi:\n\nContoh:\n1 2 3\n4 5 6\n7 8 9");
        inputArea.requestFocus();
        inputArea.positionCaret(0);
        statusLabel.setText("Masukkan matriks secara manual");
    }

    @FXML
    private void handleLoadFile() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Pilih File Matriks");
        fileChooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("Text Files", "*.txt"));

        File file = fileChooser.showOpenDialog(SceneManager.getPrimaryStage());
        if (file != null) {
            try {
                String content = new String(Files.readAllBytes(file.toPath()));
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
            if (selectedMethod == null) {
                showError("Error", "Pilih metode terlebih dahulu!");
                return;
            }

            String inputText = inputArea.getText().trim();
            if (inputText.isEmpty()) {
                showError("Error", "Masukkan matriks terlebih dahulu!");
                return;
            }

            currentMatrix = parseMatrixFromText(inputText);
            inputMatrix = Matriks.copy(currentMatrix);

            // SECTION 1: INPUT (display in input area - already there)
            StringBuilder inputDisplay = new StringBuilder();
            inputDisplay.append("═══ MATRIKS AUGMENTED [A|b] ═══\n\n");
            inputDisplay.append(matrixToString(currentMatrix));
            inputArea.setText(inputDisplay.toString());
            inputArea.setEditable(false);

            // SECTION 2: LANGKAH-LANGKAH
            StringBuilder steps = new StringBuilder();
            steps.append("═══ PROSES PERHITUNGAN ═══\n");

            String solution = "";

            switch (selectedMethod) {
                case "Eliminasi Gauss":
                    var gaussResult = Sistem_Persamaan_Linier.solveGauss(currentMatrix);
                    for (String step : gaussResult.langkah) {
                        steps.append(step).append("\n");
                    }
                    solution = gaussResult.solusi;
                    break;

                case "Eliminasi Gauss-Jordan":
                    var gjResult = Sistem_Persamaan_Linier.solveGaussJordan(currentMatrix);
                    for (String step : gjResult.langkah) {
                        steps.append(step).append("\n");
                    }
                    solution = gjResult.solusi;
                    break;

                case "Kaidah Cramer":
                    var cramerResult = Sistem_Persamaan_Linier.solveCramer(currentMatrix);
                    for (String step : cramerResult.langkah) steps.append(step).append("\n");
                    solution = cramerResult.solusi;
                    break;

                case "Metode Matriks Balikan":
                    var invResult = Sistem_Persamaan_Linier.solveInverse(currentMatrix);
                    for (String step : invResult.langkah) steps.append(step).append("\n");
                    solution = invResult.solusi;
                    break;

            }

            stepsArea.setText(steps.toString());

            // SECTION 3: HASIL
            StringBuilder result = new StringBuilder();
            result.append("═══ SOLUSI ═══\n\n");
            result.append(solution);

            resultArea.setText(result.toString());
            finalResult = result.toString(); // Save only result

            statusLabel.setText("Perhitungan selesai - Klik 'Save' untuk menyimpan hasil");

        } catch (NumberFormatException e) {
            showError("Format Error", "Format input tidak valid!\n\n" + e.getMessage() +
                    "\n\nGunakan format:\n- Desimal: 1.5 atau 1,5\n- Pecahan: 1/2");
        } catch (Exception e) {
            showError("Error", "Terjadi kesalahan: " + e.getMessage());
            e.printStackTrace();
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
        saveContent.append("SISTEM PERSAMAAN LINIER\n");
        saveContent.append("═════════════════════════════════\n\n");
        saveContent.append("Metode: ").append(selectedMethod).append("\n\n");

        saveContent.append("═══ MATRIKS INPUT ═══\n\n");
        saveContent.append(matrixToString(inputMatrix)).append("\n");

        saveContent.append(finalResult);

        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Simpan Hasil");
        fileChooser.setInitialFileName("SPL_" +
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
        inputArea.setEditable(true);
        currentMatrix = null;
        finalResult = null;
        statusLabel.setText("Data telah dihapus");
    }

    @FXML
    private void handleBack() {
        SceneManager.switchScene("spl-method");
    }

    @FXML
    private void handleBackToMain() {
        SceneManager.switchScene("main-menu");
    }

    private Matriks parseMatrixFromText(String text) throws NumberFormatException {
        String[] lines = text.trim().split("\n");
        int rows = lines.length;

        if (rows == 0) {
            throw new NumberFormatException("Input kosong!");
        }

        int cols = lines[0].trim().split("\\s+").length;

        Matriks matriks = new Matriks(rows, cols);
        for (int i = 0; i < rows; i++) {
            String line = lines[i].trim();
            if (line.isEmpty())
                continue;

            String[] tokens = line.split("\\s+");
            if (tokens.length != cols) {
                throw new NumberFormatException("Baris " + (i + 1) + " memiliki jumlah kolom berbeda!");
            }

            for (int j = 0; j < cols; j++) {
                matriks.data[i][j] = algeo.utils.Utils.parseAngka(tokens[j]);
            }
        }
        return matriks;
    }

    private String matrixToString(Matriks m) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < m.getRow(); i++) {
            for (int j = 0; j < m.getCol(); j++) {
                sb.append(String.format("%10.3f", m.data[i][j]));
            }
            sb.append("\n");
        }
        return sb.toString();
    }

    private void showError(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}