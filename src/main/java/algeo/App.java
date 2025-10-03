package algeo;

import algeo.modules.Interpolasi;
import algeo.modules.Matriks;
import algeo.modules.Interpolasi;
import algeo.modules.Matriks;
import algeo.modules.Regresi_Polinomial_Berganda;
import algeo.modules.Regresi_Polinomial_Helper;
import algeo.modules.PolynomialFeatures;
public class App {
    public static void main(String[] args) {
        // Contoh data: 6 titik
        double[][] dataXArr = {
            {1, 2},
            {2, 1},
            {3, 4},
            {4, 2},
            {5, 3},
            {6, 5}
        };

        double[][] yArr = {
            {5},
            {6},
            {10},
            {8},
            {12},
            {15}
        };

        Matriks dataX = new Matriks(dataXArr);
        Matriks y = new Matriks(yArr);

        // Regresi polinomial berganda derajat 2
        Matriks beta = Regresi_Polinomial_Berganda.regresiPolinomial(dataX, y, 2);

        // Prediksi contoh titik baru
        double[] xt = {2.5, 3.0};
        PolynomialFeatures pf = Regresi_Polinomial_Helper.buatMatriksX(dataX, 2);
        double pred = Regresi_Polinomial_Berganda.prediksi(beta, pf.monomials, xt);

        System.out.println("Prediksi untuk x1=2.5, x2=3.0: y ≈ " + String.format("%.4f", pred));
    }
}

// Be sure to uncoment the section below and follow the steps written in README

// import javafx.application.Application;
// import javafx.scene.Scene;
// import javafx.scene.control.Label;
// import javafx.stage.Stage;
// public class App extends Application {

// @Override
// public void start(Stage stage) {
// ModuleContoh m = new ModuleContoh();

// Label label = new Label("Hello JavaFX from Algeo 1!");
// Scene scene = new Scene(label, 300, 200);

// stage.setTitle("Matrix Calculator");
// stage.setScene(scene);
// stage.show();
// }

// public static void main(String[] args) {
// launch(args);
// }
// }