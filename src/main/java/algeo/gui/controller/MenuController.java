package algeo.gui.controller;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;
import javafx.scene.Node;
import javafx.event.ActionEvent;
import java.io.IOException;

public class MenuController {

    @FXML
    private void bukaSPL(ActionEvent event) throws IOException {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/SPL.fxml"));
        Scene splScene = new Scene(loader.load());

        Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
        stage.setScene(splScene);
        stage.setTitle("Sistem Persamaan Linier");
        stage.show();
    }

    @FXML
    private void bukaDeterminan(ActionEvent event) {
        System.out.println("Navigasi ke halaman Determinan (belum dibuat)");
    }

    @FXML
    private void bukaInvers(ActionEvent event) {
        System.out.println("Navigasi ke halaman Matriks Balikan (belum dibuat)");
    }

    @FXML
    private void bukaInterpolasi(ActionEvent event) {
        System.out.println("Navigasi ke halaman Interpolasi (belum dibuat)");
    }

    @FXML
    private void bukaRegresi(ActionEvent event) {
        System.out.println("Navigasi ke halaman Regresi Polinomial (belum dibuat)");
    }
}
