package algeo;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.event.ActionEvent;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.stage.Stage;

public class MenuController {
    @FXML private Button splButton;
    @FXML private Button determinanButton;
    @FXML private Button inversButton;
    @FXML private Button interpolasiButton;
    @FXML private Button regresiButton;
    @FXML private Button keluarButton;

    @FXML
    private void handleSPL(ActionEvent event) {
        showFeature("Sistem Persamaan Linear");
    }
    @FXML
    private void handleDeterminan(ActionEvent event) {
        showFeature("Determinan Matriks");
    }
    @FXML
    private void handleInvers(ActionEvent event) {
        showFeature("Invers Matriks");
    }
    @FXML
    private void handleInterpolasi(ActionEvent event) {
        showFeature("Interpolasi");
    }
    @FXML
    private void handleRegresi(ActionEvent event) {
        showFeature("Regresi Polinomial Berganda");
    }
    @FXML
    private void handleKeluar(ActionEvent event) {
        Stage stage = (Stage) keluarButton.getScene().getWindow();
        stage.close();
    }
    private void showFeature(String feature) {
        Alert alert = new Alert(AlertType.INFORMATION, "You selected: " + feature);
        alert.showAndWait();
    }
}
