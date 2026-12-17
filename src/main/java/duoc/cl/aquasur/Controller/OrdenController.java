package duoc.cl.aquasur.Controller;

import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

public class OrdenController {

    @FXML private TextField txtBuscar;

    @FXML private ComboBox<String> cmbEstado;

    @FXML private TableView<Object> tablaOrdenes;

    @FXML private TableColumn<Object, String> colCodigo;
    @FXML private TableColumn<Object, String> colCliente;
    @FXML private TableColumn<Object, String> colFecha;
    @FXML private TableColumn<Object, String> colTipo;
    @FXML private TableColumn<Object, String> colModalidad;
    @FXML private TableColumn<Object, String> colEstado;
    @FXML private TableColumn<Object, String> colValor;

    @FXML private Label lblCantidad;
    @FXML private Label lblTotal;

    @FXML
    public void initialize() {

        cmbEstado.getItems().addAll(
                "Todos",
                "Pendiente",
                "En proceso",
                "Entregada"
        );

        cmbEstado.setValue("Todos");

        lblCantidad.setText("Cantidad de órdenes: 0");
        lblTotal.setText("Total: $0");
    }

    @FXML
    private void nuevaOrden() {
        mostrarMensaje("Nueva orden",
                "Aquí implementaremos el registro de órdenes.");
    }

    @FXML
    private void modificarOrden() {
        mostrarMensaje("Modificar orden",
                "Aquí implementaremos la modificación de órdenes.");
    }

    @FXML
    private void eliminarOrden() {
        mostrarMensaje("Eliminar orden",
                "Aquí implementaremos la eliminación de órdenes.");
    }

    @FXML
    private void marcarEntregada() {
        mostrarMensaje("Entregar orden",
                "Aquí implementaremos la entrega de órdenes.");
    }

    @FXML
    private void cargarOrdenes() {
        mostrarMensaje("Órdenes",
                "Aquí implementaremos la carga de órdenes desde la base de datos.");
    }

    private void mostrarMensaje(String titulo, String mensaje) {

        Alert alerta = new Alert(Alert.AlertType.INFORMATION);

        alerta.setTitle(titulo);
        alerta.setHeaderText(null);
        alerta.setContentText(mensaje);

        alerta.showAndWait();
    }
}
