package algeo.gui;

import javafx.fxml.FXML;
import javafx.scene.control.*;

public class MainViewController {

    @FXML private TextField txtInput;
    @FXML private TextArea txtResult;
    @FXML private RadioButton radioManual, radioFile;
    @FXML private ToggleGroup inputMode;

    // === Menu button actions ===
    @FXML
    private void handleDeterminant() {
        txtResult.setText("You selected: Determinant");
    }

    @FXML
    private void handleInverse() {
        txtResult.setText("You selected: Inverse");
    }

    @FXML
    private void handleInterpolation() {
        txtResult.setText("You selected: Interpolation");
    }

    @FXML
    private void handleRegression() {
        txtResult.setText("You selected: Regression");
    }

    // === Calculate button ===
    @FXML
    private void handleCalculate() {
        String input = txtInput.getText();
        txtResult.setText("Calculating based on input: " + input);
    }

    // === Save result ===
    @FXML
    private void handleSave() {
        txtResult.setText(txtResult.getText() + "\n(Result saved successfully)");
    }
}
