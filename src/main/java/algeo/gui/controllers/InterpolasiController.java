package algeo.gui.controllers;

import algeo.gui.utils.SceneManager;
import algeo.modules.EliminationResult;
import algeo.modules.Interpolasi;
import algeo.modules.Matriks;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.FileChooser;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.text.SimpleDateFormat;
import java.util.Date;

public class InterpolasiController {

    @FXML
    private TextArea inputArea;
    @FXML
    private TextArea stepsArea;
    @FXML
    private TextArea resultArea;
    @FXML
    private TextField xValueField;
    @FXML
    private Label statusLabel;
    @FXML
    private Label titleLabel;
    @FXML
    private Button evaluateButton;

    private String selectedMethod;
    private Matriks points;
    private String finalResult;

    @FXML
    public void initialize() {
        statusLabel.setText("Masukkan data");
        evaluateButton.setDisable(true);

        inputArea.setStyle("-fx-font-family: 'Courier New'; -fx-font-size: 13px;");
        stepsArea.setStyle("-fx-font-family: 'Courier New'; -fx-font-size: 13px;");
        resultArea.setStyle("-fx-font-family: 'Courier New'; -fx-font-size: 13px;");
    }

    public void setMethod(String method) {
        this.selectedMethod = method;

        this.selectedMethod = method;
        if (titleLabel != null) {
            titleLabel.setText("Interpolasi " + method);
        }
    }

    @FXML
    private void handleInputManual() {
        inputArea.setEditable(true);
        inputArea.clear();
        inputArea.setPromptText("Masukkan titik-titik (x y):\n\nContoh:\n1 2\n2 4\n3 6");
        inputArea.requestFocus();
        inputArea.positionCaret(0);
        statusLabel.setText("Masukkan titik secara manual");
    }

    @FXML
    private void handleLoadFile() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Pilih File Titik");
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
                showError("Error", "Masukkan titik-titik terlebih dahulu!");
                return;
            }

            points = parsePointsFromText(inputText);

            if (selectedMethod.contains("Bézier")) {
                if (points.getRow() < 3) {
                    showError("Error", "Minimal 3 titik untuk interpolasi Bézier!");
                    return;
                }
                if (points.getRow() > 10) {
                    showError("Error", "Maksimal 10 titik untuk interpolasi Bézier!");
                    return;
                }
            }

            // SECTION 1: INPUT
            StringBuilder inputDisplay = new StringBuilder();
            inputDisplay.append("═══ TITIK-TITIK INPUT ═══\n\n");
            for (int i = 0; i < points.getRow(); i++) {
                if (selectedMethod.contains("Bézier")) {
                    inputDisplay.append(String.format("S%d: (%10.4f, %10.4f)\n",
                            i, points.data[i][0], points.data[i][1]));
                } else {
                    inputDisplay.append(String.format("P%d: (%10.4f, %10.4f)\n",
                            i + 1, points.data[i][0], points.data[i][1]));
                }
            }
            inputArea.setText(inputDisplay.toString());
            inputArea.setEditable(false);

            // SECTION 2: LANGKAH-LANGKAH
            StringBuilder steps = new StringBuilder();
            steps.append("═══ PROSES PERHITUNGAN ═══\n");
            steps.append("Metode: ").append(selectedMethod).append("\n\n");

            // SECTION 3: HASIL
            StringBuilder result = new StringBuilder();
            result.append("═══ HASIL ═══\n\n");

            if (selectedMethod.contains("Polinomial")) {
                EliminationResult interpResult = Interpolasi.interpolasiPolinomial(points);

                for (String step : interpResult.langkah) {
                    steps.append(step).append("\n");
                }

                double[] coefficients = interpResult.hasil.getColArray(0);

                result.append("Persamaan Polinomial:\n\n");
                result.append(Matriks.toPolynomialString(coefficients)).append("\n\n");

                result.append("Koefisien:\n");
                for (int i = 0; i < coefficients.length; i++) {
                    result.append(String.format("a%-2d = %12.6f\n", i, coefficients[i]));
                }

                double xMin = points.data[0][0];
                double xMax = points.data[0][0];
                for (int i = 1; i < points.getRow(); i++) {
                    if (points.data[i][0] < xMin)
                        xMin = points.data[i][0];
                    if (points.data[i][0] > xMax)
                        xMax = points.data[i][0];
                }
                result.append(String.format("\nDomain: [%.4f, %.4f]", xMin, xMax));

                evaluateButton.setDisable(false);

            } else {
                EliminationResult bezierResult = Interpolasi.interpolasiSplineBezier(points);

                for (String step : bezierResult.langkah) {
                    steps.append(step).append("\n");
                }

                Matriks controlPoints = bezierResult.hasil;

                result.append("Titik Kontrol Internal:\n\n");
                for (int i = 0; i < controlPoints.getRow(); i++) {
                    result.append(String.format("B%-2d = (%10.4f, %10.4f)\n",
                            i + 1, controlPoints.data[i][0], controlPoints.data[i][1]));
                }

                evaluateButton.setDisable(true);
            }

            stepsArea.setText(steps.toString());
            resultArea.setText(result.toString());
            finalResult = result.toString();

            statusLabel.setText("Perhitungan selesai");

        } catch (NumberFormatException e) {
            showError("Format Error", "Format input tidak valid!\n\n" + e.getMessage() +
                    "\n\nGunakan format:\n- Desimal: 1.5 atau 1,5\n- Pecahan: 1/2\n\nContoh:\n1 2\n1/2 3,5\n2 4");
        } catch (Exception e) {
            showError("Error", "Terjadi kesalahan: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @FXML
    private void handleEvaluate() {
        if (points == null) {
            showError("Error", "Hitung interpolasi terlebih dahulu!");
            return;
        }

        if (!selectedMethod.contains("Polinomial")) {
            showError("Error", "Evaluasi hanya tersedia untuk Interpolasi Polinomial!");
            return;
        }

        String xText = xValueField.getText().trim();
        if (xText.isEmpty()) {
            showError("Error", "Masukkan nilai x terlebih dahulu!");
            xValueField.requestFocus();
            return;
        }

        try {
            double x = algeo.utils.Utils.parseAngka(xText);
            double y = Interpolasi.nilaiInterpolasiPolinomial(points, x);

            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("Hasil Evaluasi");
            alert.setHeaderText("Evaluasi Polinomial");

            StringBuilder content = new StringBuilder();
            content.append(String.format("Untuk x = %.3f\n\n", x));
            content.append(String.format("f(x) = %.3f", y));

            alert.setContentText(content.toString());
            alert.showAndWait();

            statusLabel.setText("Evaluasi berhasil untuk x = " + String.format("%.3f", x));

        } catch (NumberFormatException e) {
            showError("Error", "Format angka tidak valid! Masukkan angka yang benar.");
            xValueField.requestFocus();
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
        saveContent.append("INTERPOLASI\n");
        saveContent.append("Metode: ").append(selectedMethod).append("\n");
        saveContent.append("Tanggal: ").append(new SimpleDateFormat("dd/MM/yyyy HH:mm:ss").format(new Date()))
                .append("\n");
        saveContent.append("═".repeat(60)).append("\n\n");

        saveContent.append("TITIK-TITIK INPUT:\n");
        for (int i = 0; i < points.getRow(); i++) {
            if (selectedMethod.contains("Bézier")) {
                saveContent.append(String.format("S%d: (%10.4f, %10.4f)\n",
                        i, points.data[i][0], points.data[i][1]));
            } else {
                saveContent.append(String.format("P%d: (%10.4f, %10.4f)\n",
                        i + 1, points.data[i][0], points.data[i][1]));
            }
        }
        saveContent.append("\n");

        saveContent.append(finalResult);
        saveContent.append("\n").append("═".repeat(60)).append("\n");

        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Simpan Hasil");
        String methodName = selectedMethod.contains("Polinomial") ? "Polinomial" : "Bezier";
        fileChooser.setInitialFileName("Interpolasi_" + methodName + "_" +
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
        xValueField.clear();
        inputArea.setEditable(true);
        points = null;
        finalResult = null;
        evaluateButton.setDisable(true);
        statusLabel.setText("Data telah dihapus");
    }

    @FXML
    private void handleBack() {
        SceneManager.switchScene("interpolasi-method");
    }

    @FXML
    private void handleBackToMain() {
        SceneManager.switchScene("main-menu");
    }

    private Matriks parsePointsFromText(String text) throws NumberFormatException {
        String[] lines = text.trim().split("\n");

        if (lines.length == 0) {
            throw new NumberFormatException("Input kosong!");
        }

        int n = lines.length;
        Matriks points = new Matriks(n, 2);

        for (int i = 0; i < n; i++) {
            String line = lines[i].trim();
            if (line.isEmpty()) {
                throw new NumberFormatException("Baris " + (i + 1) + " kosong!");
            }

            String[] tokens = line.split("\\s+");
            if (tokens.length != 2) {
                throw new NumberFormatException("Baris " + (i + 1) + " harus berisi 2 nilai (x y)");
            }

            points.data[i][0] = algeo.utils.Utils.parseAngka(tokens[0]);
            points.data[i][1] = algeo.utils.Utils.parseAngka(tokens[1]);
        }
        return points;
    }

    private void showError(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}