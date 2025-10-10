package algeo.gui.controllers;

import algeo.gui.utils.SceneManager;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;

public class InterpolasiMethodController {

    @FXML
    private void handlePolinomial() {
        loadCalculationView("Interpolasi Polinomial");
    }

    @FXML
    private void handleBezier() {
        loadCalculationView("Interpolasi Splina Bézier Kubik");
    }

    @FXML
    private void handleBack() {
        SceneManager.switchScene("main-menu");
    }

    private void loadCalculationView(String method) {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/fxml/interpolasi-calculation.fxml"));
            Parent root = loader.load();

            InterpolasiController controller = loader.getController();
            controller.setMethod(method);

            SceneManager.getPrimaryStage().getScene().setRoot(root);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}