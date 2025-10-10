package algeo.gui.controllers;

import algeo.gui.utils.SceneManager;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;

public class InversMethodController {

    @FXML
    private void handleAdjoin() {
        loadCalculationView("Metode Adjoin (Matriks Kofaktor)");
    }

    @FXML
    private void handleEliminasi() {
        loadCalculationView("Eliminasi Gauss-Jordan");
    }

    @FXML
    private void handleBack() {
        SceneManager.switchScene("main-menu");
    }

    private void loadCalculationView(String method) {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/fxml/invers-calculation.fxml"));
            Parent root = loader.load();

            InversController controller = loader.getController();
            controller.setMethod(method);

            SceneManager.getPrimaryStage().getScene().setRoot(root);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}