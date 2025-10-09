package algeo;

import algeo.modules.ModuleContoh;
import javafx.application.Application;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.Button;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

public class App extends Application {

    Button button1, button2;

    @Override
    public void start(Stage primaryStage) throws Exception {
        primaryStage.setTitle("Tereret Calculator");
        button1 = new Button();
        button1.setText("Click Me!");
        button2 = new Button();
        button2.setText("Click Me Too!");

        StackPane layout = new StackPane();
        layout.getChildren().addAll(button1, button2);
        Scene scene = new Scene(layout, 300, 200);

        primaryStage.setScene(scene);
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void handle(ActionEvent event) {
        
    }
}