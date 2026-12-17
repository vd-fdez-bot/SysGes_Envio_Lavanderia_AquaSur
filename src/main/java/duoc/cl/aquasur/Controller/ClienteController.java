package duoc.cl.aquasur.Controller;

import duoc.cl.aquasur.DAO.ClienteDAO;
import duoc.cl.aquasur.model.Cliente;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;

import java.sql.SQLException;
import java.util.List;

public class ClienteController {

    @FXML
    private TextField txtRut;

    @FXML
    private TextField txtNombres;

    @FXML
    private TextField txtApellidos;

    @FXML
    private TextField txtTelefono;

    @FXML
    private TextField txtCorreo;

    @FXML
    private TextField txtBuscar;

    @FXML
    private TableView<Cliente> tablaClientes;

    @FXML
    private TableColumn<Cliente, String> colRut;

    @FXML
    private TableColumn<Cliente, String> colNombres;

    @FXML
    private TableColumn<Cliente, String> colApellidos;

    @FXML
    private TableColumn<Cliente, String> colTelefono;

    @FXML
    private TableColumn<Cliente, String> colCorreo;

    private final ClienteDAO clienteDAO = new ClienteDAO();

    private final ObservableList<Cliente> listaClientes =
            FXCollections.observableArrayList();

    @FXML
    public void initialize() {

        colRut.setCellValueFactory(
                new PropertyValueFactory<>("rut"));

        colNombres.setCellValueFactory(
                new PropertyValueFactory<>("nombres"));

        colApellidos.setCellValueFactory(
                new PropertyValueFactory<>("apellidos"));

        colTelefono.setCellValueFactory(
                new PropertyValueFactory<>("telefono"));

        colCorreo.setCellValueFactory(
                new PropertyValueFactory<>("correo"));

        tablaClientes.setItems(listaClientes);

        txtBuscar.textProperty().addListener(
                (observable, anterior, nuevo) -> filtrarClientes(nuevo)
        );

        tablaClientes.getSelectionModel()
                .selectedItemProperty()
                .addListener((observable, anterior, seleccionado) -> {
                    if (seleccionado != null) {
                        mostrarDatosCliente(seleccionado);
                    }
                });

        cargarClientes();
    }

    @FXML
    private void cargarClientes() {

        try {
            List<Cliente> clientes = clienteDAO.listar();

            listaClientes.setAll(clientes);

        } catch (SQLException e) {
            mostrarAlerta("Error",
                    "No se pudieron cargar los clientes: " + e.getMessage(),
                    Alert.AlertType.ERROR);
        }
    }

    @FXML
    private void registrarCliente() {

        if (!validarFormulario()) {
            return;
        }

        try {
            Cliente cliente = new Cliente(
                    txtRut.getText().trim().toUpperCase(),
                    txtNombres.getText().trim(),
                    txtApellidos.getText().trim(),
                    txtTelefono.getText().trim(),
                    txtCorreo.getText().trim()
            );

            boolean registrado = clienteDAO.registrar(cliente);

            if (registrado) {
                mostrarAlerta("Éxito",
                        "Cliente registrado correctamente.",
                        Alert.AlertType.INFORMATION);

                limpiarFormulario();
                cargarClientes();
            }

        } catch (IllegalArgumentException e) {
            mostrarAlerta("RUT inválido", e.getMessage(),
                    Alert.AlertType.WARNING);

        } catch (SQLException e) {
            mostrarAlerta("Error al registrar",
                    "No se pudo registrar el cliente. Verifique que el RUT no esté duplicado.\n"
                            + e.getMessage(),
                    Alert.AlertType.ERROR);
        }
    }

    @FXML
    private void actualizarCliente() {

        if (!validarFormulario()) {
            return;
        }

        try {
            Cliente cliente = new Cliente(
                    txtRut.getText().trim().toUpperCase(),
                    txtNombres.getText().trim(),
                    txtApellidos.getText().trim(),
                    txtTelefono.getText().trim(),
                    txtCorreo.getText().trim()
            );

            boolean actualizado = clienteDAO.actualizar(cliente);

            if (actualizado) {
                mostrarAlerta("Éxito",
                        "Cliente actualizado correctamente.",
                        Alert.AlertType.INFORMATION);

                limpiarFormulario();
                cargarClientes();
            } else {
                mostrarAlerta("Aviso",
                        "No se encontró el cliente para actualizar.",
                        Alert.AlertType.WARNING);
            }

        } catch (IllegalArgumentException e) {
            mostrarAlerta("RUT inválido", e.getMessage(),
                    Alert.AlertType.WARNING);

        } catch (SQLException e) {
            mostrarAlerta("Error",
                    "No se pudo actualizar el cliente: " + e.getMessage(),
                    Alert.AlertType.ERROR);
        }
    }

    @FXML
    private void eliminarCliente() {

        String rut = txtRut.getText().trim().toUpperCase();

        if (rut.isEmpty()) {
            mostrarAlerta("Aviso",
                    "Seleccione un cliente para eliminar.",
                    Alert.AlertType.WARNING);
            return;
        }

        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacion.setTitle("Confirmar eliminación");
        confirmacion.setHeaderText("¿Desea eliminar este cliente?");
        confirmacion.setContentText("RUT: " + rut);

        if (confirmacion.showAndWait().orElse(ButtonType.CANCEL)
                == ButtonType.OK) {

            try {
                boolean eliminado = clienteDAO.eliminar(rut);

                if (eliminado) {
                    mostrarAlerta("Éxito",
                            "Cliente eliminado correctamente.",
                            Alert.AlertType.INFORMATION);

                    limpiarFormulario();
                    cargarClientes();
                } else {
                    mostrarAlerta("Aviso",
                            "No se encontró el cliente.",
                            Alert.AlertType.WARNING);
                }

            } catch (SQLException e) {
                mostrarAlerta("Error",
                        "No se pudo eliminar el cliente. Puede tener órdenes asociadas.\n"
                                + e.getMessage(),
                        Alert.AlertType.ERROR);

            } catch (IllegalArgumentException e) {
                mostrarAlerta("RUT inválido", e.getMessage(),
                        Alert.AlertType.WARNING);
            }
        }
    }

    @FXML
    private void buscarCliente() {
        filtrarClientes(txtBuscar.getText());
    }

    private void filtrarClientes(String texto) {

        String busqueda = texto == null
                ? ""
                : texto.trim().toLowerCase();

        try {
            List<Cliente> clientes = clienteDAO.listar();

            listaClientes.setAll(
                    clientes.stream()
                            .filter(cliente ->
                                    cliente.getRut().toLowerCase().contains(busqueda)
                                            || cliente.getNombres().toLowerCase().contains(busqueda)
                                            || cliente.getApellidos().toLowerCase().contains(busqueda)
                            )
                            .toList()
            );

        } catch (SQLException e) {
            mostrarAlerta("Error",
                    "No se pudo realizar la búsqueda: " + e.getMessage(),
                    Alert.AlertType.ERROR);
        }
    }

    private void mostrarDatosCliente(Cliente cliente) {

        txtRut.setText(cliente.getRut());
        txtNombres.setText(cliente.getNombres());
        txtApellidos.setText(cliente.getApellidos());
        txtTelefono.setText(cliente.getTelefono());
        txtCorreo.setText(cliente.getCorreo());

        txtRut.setEditable(false);
    }

    @FXML
    private void limpiarFormulario() {

        txtRut.clear();
        txtNombres.clear();
        txtApellidos.clear();
        txtTelefono.clear();
        txtCorreo.clear();

        txtRut.setEditable(true);
        tablaClientes.getSelectionModel().clearSelection();
    }

    private boolean validarFormulario() {

        if (txtRut.getText().trim().isEmpty()
                || txtNombres.getText().trim().isEmpty()
                || txtApellidos.getText().trim().isEmpty()
                || txtTelefono.getText().trim().isEmpty()
                || txtCorreo.getText().trim().isEmpty()) {

            mostrarAlerta("Campos obligatorios",
                    "Debe completar todos los campos.",
                    Alert.AlertType.WARNING);
            return false;
        }

        if (!txtCorreo.getText().trim().matches(
                "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")) {

            mostrarAlerta("Correo inválido",
                    "Ingrese un correo electrónico válido.",
                    Alert.AlertType.WARNING);
            return false;
        }

        return true;
    }

    private void mostrarAlerta(String titulo, String mensaje,
                               Alert.AlertType tipo) {

        Alert alerta = new Alert(tipo);
        alerta.setTitle(titulo);
        alerta.setHeaderText(null);
        alerta.setContentText(mensaje);
        alerta.showAndWait();
    }
}
