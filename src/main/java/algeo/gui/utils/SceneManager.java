package algeo.gui.utils;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

public class SceneManager {
    private static Stage primaryStage;
    private static Scene currentScene;
    private static Map<String, String> sceneMap = new HashMap<>();

    static {
        // Map scene names to FXML files
        sceneMap.put("main-menu", "/fxml/main-menu.fxml");
        sceneMap.put("spl-method", "/fxml/spl-method.fxml");
        sceneMap.put("spl-calculation", "/fxml/spl-calculation.fxml");
        sceneMap.put("determinan-method", "/fxml/determinan-method.fxml");
        sceneMap.put("determinan-calculation", "/fxml/determinan-calculation.fxml");
        sceneMap.put("invers-method", "/fxml/invers-method.fxml");
        sceneMap.put("invers-calculation", "/fxml/invers-calculation.fxml");
        sceneMap.put("interpolasi-method", "/fxml/interpolasi-method.fxml");
        sceneMap.put("interpolasi-calculation", "/fxml/interpolasi-calculation.fxml");
        sceneMap.put("regresi-calculation", "/fxml/regresi-calculation.fxml");
    }

    public static void initialize(Stage stage) {
        primaryStage = stage;
    }

    public static void switchScene(String sceneName) {
        try {
            String fxmlPath = sceneMap.get(sceneName);
            if (fxmlPath == null) {
                throw new IllegalArgumentException("Scene not found: " + sceneName);
            }

            FXMLLoader loader = new FXMLLoader(SceneManager.class.getResource(fxmlPath));
            Parent root = loader.load();

            if (currentScene == null) {
                currentScene = new Scene(root);
                // Load CSS
                currentScene.getStylesheets().add(
                        SceneManager.class.getResource("/css/styles.css").toExternalForm());
                primaryStage.setScene(currentScene);
            } else {
                currentScene.setRoot(root);
            }

        } catch (IOException e) {
            e.printStackTrace();
            System.err.println("Error loading scene: " + sceneName);
        }
    }

    public static Stage getPrimaryStage() {
        return primaryStage;
    }
}