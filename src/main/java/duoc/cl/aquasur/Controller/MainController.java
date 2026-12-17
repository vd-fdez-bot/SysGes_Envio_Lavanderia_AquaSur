package duoc.cl.aquasur.Controller;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;

import java.io.IOException;
import java.net.URL;

public class MainController {

    @FXML
    private StackPane panelContenido;

    @FXML
    private Label lblTitulo;

    @FXML
    private void mostrarInicio() {

        lblTitulo.setText("Inicio");

        Label bienvenida = new Label(
                "Bienvenido al sistema AquaSur\n\n"
                        + "Seleccione una opcion del menu lateral.");

        bienvenida.setStyle(
                "-fx-font-size: 20px;"
                        + "-fx-text-fill: #164e63;"
                        + "-fx-text-alignment: center;");

        panelContenido.getChildren().setAll(bienvenida);
    }

    @FXML
    private void mostrarClientes() {
        cargarVista("clientes.fxml", "Gestion de clientes");
    }

    @FXML
    private void mostrarOrdenes() {
        cargarVista("ordenes.fxml", "Ordenes de servicio");
    }

    private void cargarVista(String archivo, String titulo) {

        try {

            URL recurso = getClass().getResource(
                    "/duoc/cl/aquasur/" + archivo);

            if (recurso == null) {
                mostrarError(
                        "La interfaz " + archivo
                                + " todavia no esta disponible.");
                return;
            }

            FXMLLoader loader = new FXMLLoader(recurso);

            Parent vista = loader.load();

            panelContenido.getChildren().setAll(vista);

            lblTitulo.setText(titulo);

        } catch (IOException | RuntimeException e) {

            mostrarError(
                    "No se pudo cargar la interfaz:\n"
                            + e.getMessage());

            e.printStackTrace();
        }
    }

    private void mostrarError(String mensaje) {

        Alert alerta = new Alert(Alert.AlertType.ERROR);

        alerta.setTitle("Sistema AquaSur");
        alerta.setHeaderText("Error al cargar el modulo");
        alerta.setContentText(mensaje);
        alerta.showAndWait();
    }

    @FXML
    private void initialize() {
        mostrarInicio();
    }
}