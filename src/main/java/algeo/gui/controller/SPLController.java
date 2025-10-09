package algeo.gui.controller;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;
import javafx.scene.Node;
import javafx.event.ActionEvent;
import java.io.IOException;

public class SPLController {

    @FXML
    private void kembaliKeMenu(ActionEvent event) throws IOException {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/Menu.fxml"));
        Scene menuScene = new Scene(loader.load());
        Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
        stage.setScene(menuScene);
        stage.setTitle("ALGeo GUI");
        stage.show();
    }

    @FXML
    private void gunakanGauss(ActionEvent event) throws IOException {
        tampilkanPlaceholder("Metode Eliminasi Gauss");
    }

    @FXML
    private void gunakanGaussJordan(ActionEvent event) throws IOException {
        tampilkanPlaceholder("Metode Eliminasi Gauss-Jordan");
    }

    @FXML
    private void gunakanCramer(ActionEvent event) throws IOException {
        tampilkanPlaceholder("Metode Kaidah Cramer");
    }

    @FXML
    private void gunakanInvers(ActionEvent event) throws IOException {
        tampilkanPlaceholder("Metode Matriks Balikan");
    }

    private void tampilkanPlaceholder(String metode) {
        System.out.println("Metode terpilih: " + metode);
    }
}
