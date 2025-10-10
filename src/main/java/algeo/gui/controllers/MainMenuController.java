package algeo.gui.controllers;

import algeo.gui.utils.SceneManager;
import javafx.application.Platform;
import javafx.fxml.FXML;

public class MainMenuController {

    @FXML
    private void handleSPL() {
        SceneManager.switchScene("spl-method");
    }

    @FXML
    private void handleDeterminan() {
        SceneManager.switchScene("determinan-method");
    }

    @FXML
    private void handleInvers() {
        SceneManager.switchScene("invers-method");
    }

    @FXML
    private void handleInterpolasi() {
        SceneManager.switchScene("interpolasi-method");
    }

    @FXML
    private void handleRegresi() {
        SceneManager.switchScene("regresi-calculation");
    }

    @FXML
    private void handleExit() {
        Platform.exit();
    }
}