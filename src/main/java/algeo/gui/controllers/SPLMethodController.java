package algeo.gui.controllers;

import algeo.gui.utils.SceneManager;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;

public class SPLMethodController {

    @FXML
    private void handleGauss() {
        loadCalculationView("Eliminasi Gauss");
    }

    @FXML
    private void handleGaussJordan() {
        loadCalculationView("Eliminasi Gauss-Jordan");
    }

    @FXML
    private void handleCramer() {
        loadCalculationView("Kaidah Cramer");
    }

    @FXML
    private void handleInverse() {
        loadCalculationView("Metode Matriks Balikan");
    }

    @FXML
    private void handleBack() {
        SceneManager.switchScene("main-menu");
    }

    private void loadCalculationView(String method) {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/fxml/spl-calculation.fxml"));
            Parent root = loader.load();

            SPLController controller = loader.getController();
            controller.setMethod(method);

            SceneManager.getPrimaryStage().getScene().setRoot(root);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}