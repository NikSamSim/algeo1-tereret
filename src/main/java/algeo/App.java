package algeo;

import algeo.modules.ModuleContoh;
import algeo.modules.Interpolasi;
import algeo.modules.Matriks;

public class App {
    public static void main(String[] args) {
        // Contoh titik (x, y) untuk spline Bézier
        double[][] data = {
            {0, 0},
            {1, 2},
            {3, 3},
            {4, 0}
        };

        Matriks titik2 = new Matriks(data);

        // Hitung titik kontrol internal spline Bézier
        Matriks B = Interpolasi.Interpolasi_Spline_Bezier(titik2);

        // Print titik kontrol internal
        System.out.println("=== Titik kontrol internal spline Bézier ===");
        for (int i = 0; i < B.getRow(); i++) {
            System.out.println("C" + (i + 1) + " = (" + B.data[i][0] + ", " + B.data[i][1] + ")");
        }
    }
}
// ====== MAIN GUI EXAMPLE ======
// Be sure to uncoment the section below and follow the steps written in README

// import javafx.application.Application;
// import javafx.scene.Scene;
// import javafx.scene.control.Label;
// import javafx.stage.Stage;
// public class App extends Application {

//     @Override
//     public void start(Stage stage) {
//         ModuleContoh m = new ModuleContoh();

//         Label label = new Label("Hello JavaFX from Algeo 1!");
//         Scene scene = new Scene(label, 300, 200);

//         stage.setTitle("Matrix Calculator");
//         stage.setScene(scene);
//         stage.show();
//     }

//     public static void main(String[] args) {
//         launch(args);
//     }
// }