package algeo.gui.controllers;

import algeo.gui.utils.SceneManager;
import algeo.modules.Matriks;
import algeo.modules.Matriks_Balikan;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.FileChooser;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.text.SimpleDateFormat;
import java.util.Date;

public class InversController {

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

        inputArea.setStyle("-fx-font-family: 'Courier New'; -fx-font-size: 13px;");
        stepsArea.setStyle("-fx-font-family: 'Courier New'; -fx-font-size: 13px;");
        resultArea.setStyle("-fx-font-family: 'Courier New'; -fx-font-size: 13px;");
    }

    public void setMethod(String method) {
        this.selectedMethod = method;
        if (titleLabel != null) {
            titleLabel.setText("Invers Matriks dengan " + method);
        }
    }

    @FXML
    private void handleInputManual() {
        inputArea.setEditable(true);
        inputArea.clear();
        inputArea.setPromptText("Masukkan matriks persegi:\n\nContoh:\n1 2 3\n4 5 6\n7 8 10");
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

            if (!Matriks.isSquareMatrix(currentMatrix)) {
                showError("Error", "Matriks harus persegi untuk menghitung invers!");
                return;
            }

            // SECTION 1: INPUT
            StringBuilder inputDisplay = new StringBuilder();
            inputDisplay.append("═══ MATRIKS INPUT ═══\n\n");
            inputDisplay.append(matrixToString(currentMatrix));
            inputArea.setText(inputDisplay.toString());
            inputArea.setEditable(false);

            // SECTION 2: LANGKAH-LANGKAH
            StringBuilder steps = new StringBuilder();
            steps.append("═══ PROSES PERHITUNGAN ═══\n");
            steps.append("Metode: ").append(selectedMethod).append("\n\n");

            // Capture System.out
            java.io.ByteArrayOutputStream baos = new java.io.ByteArrayOutputStream();
            java.io.PrintStream ps = new java.io.PrintStream(baos);
            java.io.PrintStream old = System.out;
            System.setOut(ps);

            Matriks inverse = null;
            if (selectedMethod.contains("Adjoin")) {
                inverse = Matriks_Balikan.balikanAdjoin(currentMatrix);
            } else {
                inverse = Matriks_Balikan.balikanEliminasi(currentMatrix);
            }

            System.out.flush();
            System.setOut(old);

            steps.append(baos.toString());
            stepsArea.setText(steps.toString());

            // SECTION 3: HASIL
            StringBuilder result = new StringBuilder();
            result.append("═══ HASIL ═══\n\n");

            if (inverse != null) {
                result.append("Matriks Invers A⁻¹:\n\n");
                result.append(matrixToString(inverse));
            } else {
                result.append("Matriks SINGULAR\n");
                result.append("Tidak memiliki invers (determinan = 0)");
            }

            resultArea.setText(result.toString());
            finalResult = result.toString();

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
        saveContent.append("INVERS MATRIKS\n");
        saveContent.append("═════════════════════════════════\n\n");
        saveContent.append("Metode: ").append(selectedMethod).append("\n");
        saveContent.append("Tanggal: ").append(new SimpleDateFormat("dd/MM/yyyy HH:mm:ss").format(new Date()))
                .append("\n");

        saveContent.append("═══ MATRIKS INPUT ═══\n\n");
        saveContent.append(matrixToString(inputMatrix)).append("\n");

        saveContent.append(finalResult);

        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Simpan Hasil");
        fileChooser.setInitialFileName("Invers_" +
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
        SceneManager.switchScene("invers-method");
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