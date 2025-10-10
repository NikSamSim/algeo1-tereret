package algeo;

import algeo.gui.utils.SceneManager;
import javafx.application.Application;
import javafx.stage.Stage;

public class MatrixCalculatorApp extends Application {

    @Override
    public void start(Stage primaryStage) {
        primaryStage.setTitle("Algeo Matrix Calculator");

        // Set window size
        primaryStage.setWidth(600);
        primaryStage.setHeight(700);

        // Initialize SceneManager
        SceneManager.initialize(primaryStage);

        // Load main menu
        SceneManager.switchScene("main-menu");

        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}