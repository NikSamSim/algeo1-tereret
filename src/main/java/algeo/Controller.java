package algeo;

import javafx.fxml.FXML;
import javafx.event.ActionEvent;
import javafx.scene.control.Button;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.stage.Stage;
import javafx.scene.Node;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;

public class Controller {
    @FXML
    private Button start;

    @FXML
    private void startHandler(ActionEvent event) {
        try {
            Parent menuRoot = FXMLLoader.load(getClass().getResource("/algeo/menu.fxml"));
            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            stage.setScene(new Scene(menuRoot, 400, 400));
        } catch (Exception e) {
            Alert alert = new Alert(AlertType.ERROR, "Failed to load menu: " + e.getMessage());
            alert.showAndWait();
        }
    }
}
