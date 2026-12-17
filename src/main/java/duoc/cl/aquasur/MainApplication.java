package duoc.cl.aquasur;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

public class MainApplication extends Application {

    @Override
    public void start(Stage stage) {
        Label mensaje = new Label("Bienvenido a AquaSur");

        StackPane root = new StackPane(mensaje);
        Scene scene = new Scene(root, 800, 500);

        stage.setTitle("Sistema AquaSur");
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
