package duoc.cl.aquasur.Controller;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class MainController {

    @FXML
    private void abrirClientes() {

        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/duoc/cl/aquasur/clientes.fxml")
            );

            Scene scene = new Scene(loader.load(), 1000, 650);

            Stage ventana = new Stage();
            ventana.setTitle("Gestión de Clientes - AquaSur");
            ventana.setScene(scene);
            ventana.show();

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void abrirOrdenes() {
        // Próximamente implementaremos este módulo.
    }
}
