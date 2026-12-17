package duoc.cl.aquasur;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class MainApplication extends Application {

    @Override
    public void start(Stage stage) throws Exception {

        FXMLLoader loader = new FXMLLoader(
                MainApplication.class.getResource(
                        "/duoc/cl/aquasur/main-view.fxml"));

        Scene scene = new Scene(loader.load(), 1200, 750);

        stage.setTitle("Sistema AquaSur");
        stage.setScene(scene);
        stage.setMinWidth(1000);
        stage.setMinHeight(650);
        stage.centerOnScreen();
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}