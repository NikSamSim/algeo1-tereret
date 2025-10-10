package algeo.gui.controllers;

import algeo.gui.utils.SceneManager;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;

public class DeterminanMethodController {

    @FXML
    private void handleKofaktor() {
        loadCalculationView("Ekspansi Kofaktor");
    }

    @FXML
    private void handleReduksi() {
        loadCalculationView("Reduksi Baris (OBE)");
    }

    @FXML
    private void handleBack() {
        SceneManager.switchScene("main-menu");
    }

    private void loadCalculationView(String method) {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/fxml/determinan-calculation.fxml"));
            Parent root = loader.load();

            DeterminanController controller = loader.getController();
            controller.setMethod(method);

            SceneManager.getPrimaryStage().getScene().setRoot(root);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
