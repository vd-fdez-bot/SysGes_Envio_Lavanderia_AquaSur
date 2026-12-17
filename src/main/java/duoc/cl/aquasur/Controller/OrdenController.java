package duoc.cl.aquasur.Controller;

import duoc.cl.aquasur.DAO.ClienteDAO;
import duoc.cl.aquasur.DAO.OrdenDAO;
import duoc.cl.aquasur.model.*;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.beans.property.SimpleStringProperty;
import javafx.util.StringConverter;

import java.sql.SQLException;
import java.text.NumberFormat;
import java.util.Locale;

public class OrdenController {

    @FXML private ComboBox<Cliente> cmbCliente;
    @FXML private ComboBox<String> cmbTipoServicio;
    @FXML private ComboBox<Modalidad> cmbModalidad;
    @FXML private ComboBox<CategoriaPrenda> cmbCategoria;

    @FXML private TextField txtPeso;
    @FXML private TextField txtCantidad;
    @FXML private TextField txtBuscarCodigo;

    @FXML private Label lblTotal;

    @FXML private Button btnRegistrar;
    @FXML private Button btnModificar;
    @FXML private Button btnEliminar;
    @FXML private Button btnEntregar;

    @FXML private TableView<OrdenServicio> tblOrdenes;

    @FXML private TableColumn<OrdenServicio, String> colCodigo;
    @FXML private TableColumn<OrdenServicio, String> colCliente;
    @FXML private TableColumn<OrdenServicio, String> colFecha;
    @FXML private TableColumn<OrdenServicio, String> colTipoServicio;
    @FXML private TableColumn<OrdenServicio, String> colModalidad;
    @FXML private TableColumn<OrdenServicio, String> colTotal;
    @FXML private TableColumn<OrdenServicio, String> colEstado;

    private final OrdenDAO ordenDAO = new OrdenDAO();
    private final ClienteDAO clienteDAO = new ClienteDAO();

    private static final String POR_PESO = "Lavado por peso";
    private static final String EN_SECO = "Lavado en seco";

    private OrdenServicio seleccionada;

    @FXML
    public void initialize() {

        cmbTipoServicio.getItems().setAll(POR_PESO, EN_SECO);

        cmbModalidad.getItems().setAll(Modalidad.values());

        cmbCategoria.getItems().setAll(CategoriaPrenda.values());

        cmbCliente.setConverter(new StringConverter<Cliente>() {

            @Override
            public String toString(Cliente cliente) {
                if (cliente == null) return "";

                return cliente.getNombres() + " "
                        + cliente.getApellidos()
                        + " - " + cliente.getRut();
            }

            @Override
            public Cliente fromString(String texto) {
                return null;
            }
        });

        configurarTabla();

        cmbTipoServicio.valueProperty().addListener(
                (obs, anterior, nuevo) -> {
                    actualizarControles();
                    calcularTotal();
                });

        cmbCliente.valueProperty().addListener(
                (obs, anterior, nuevo) -> calcularTotal());

        cmbModalidad.valueProperty().addListener(
                (obs, anterior, nuevo) -> calcularTotal());

        cmbCategoria.valueProperty().addListener(
                (obs, anterior, nuevo) -> calcularTotal());

        txtPeso.textProperty().addListener(
                (obs, anterior, nuevo) -> calcularTotal());

        txtCantidad.textProperty().addListener(
                (obs, anterior, nuevo) -> calcularTotal());

        tblOrdenes.getSelectionModel()
                .selectedItemProperty().addListener(
                        (obs, anterior, nueva) -> {

                            if (nueva != null) {
                                mostrarOrden(nueva);
                            } else {
                                seleccionada = null;
                                actualizarControles();
                            }
                        });

        try {
            cmbCliente.getItems().setAll(clienteDAO.listar());
            limpiar();

        } catch (Exception e) {
            mostrarError(e);
        }
    }

    private void configurarTabla() {

        colCodigo.setCellValueFactory(d ->
                new SimpleStringProperty(
                        String.valueOf(d.getValue().getCodigo())));

        colCliente.setCellValueFactory(d ->
                new SimpleStringProperty(
                        d.getValue().getCliente().getNombres()
                                + " "
                                + d.getValue().getCliente().getApellidos()));

        colFecha.setCellValueFactory(d ->
                new SimpleStringProperty(
                        d.getValue().getFechaIngreso().toString()));

        colTipoServicio.setCellValueFactory(d ->
                new SimpleStringProperty(
                        d.getValue() instanceof OrdenPorPeso
                                ? POR_PESO : EN_SECO));

        colModalidad.setCellValueFactory(d ->
                new SimpleStringProperty(
                        d.getValue().getModalidad().name()));

        colTotal.setCellValueFactory(d ->
                new SimpleStringProperty(
                        formatoMoneda(d.getValue().calcularTotal())));

        colEstado.setCellValueFactory(d ->
                new SimpleStringProperty(
                        d.getValue().getEstado().name()));

        tblOrdenes.setColumnResizePolicy(
                TableView.CONSTRAINED_RESIZE_POLICY);
    }

    private void cargarOrdenes() throws SQLException {

        tblOrdenes.getItems().setAll(ordenDAO.listar());
    }

    private void actualizarControles() {

        boolean entregada = seleccionada != null
                && seleccionada.getEstado() == Estado.ENTREGADA;

        boolean porPeso = POR_PESO.equals(
                cmbTipoServicio.getValue());

        cmbCliente.setDisable(entregada);
        cmbModalidad.setDisable(entregada);
        cmbTipoServicio.setDisable(seleccionada != null);

        txtPeso.setDisable(entregada || !porPeso);

        cmbCategoria.setDisable(entregada || porPeso);
        txtCantidad.setDisable(entregada || porPeso);

        btnRegistrar.setDisable(seleccionada != null);

        btnModificar.setDisable(
                seleccionada == null || entregada);

        btnEliminar.setDisable(
                seleccionada == null || entregada);

        btnEntregar.setDisable(
                seleccionada == null || entregada);
    }

    private OrdenServicio construirOrden() {

        Cliente cliente = cmbCliente.getValue();
        Modalidad modalidad = cmbModalidad.getValue();

        if (cliente == null) {
            throw new IllegalArgumentException(
                    "Debe seleccionar un cliente.");
        }

        if (modalidad == null) {
            throw new IllegalArgumentException(
                    "Debe seleccionar una modalidad.");
        }

        int codigo = seleccionada == null
                ? 1 : seleccionada.getCodigo();

        java.time.LocalDate fecha = seleccionada == null
                ? java.time.LocalDate.now()
                : seleccionada.getFechaIngreso();

        if (POR_PESO.equals(cmbTipoServicio.getValue())) {

            double peso = Double.parseDouble(
                    txtPeso.getText().trim().replace(',', '.'));

            if (!Double.isFinite(peso)
                    || peso < 1
                    || peso > 999999999.999) {

                throw new IllegalArgumentException(
                        "Peso fuera del rango permitido.");
            }

            if (java.math.BigDecimal.valueOf(peso)
                    .stripTrailingZeros().scale() > 3) {

                throw new IllegalArgumentException(
                        "El peso admite hasta tres decimales.");
            }

            return new OrdenPorPeso(
                    codigo, cliente, fecha, modalidad, peso);
        }

        if (EN_SECO.equals(cmbTipoServicio.getValue())) {

            int cantidad = Integer.parseInt(
                    txtCantidad.getText().trim());

            return new OrdenEnSeco(
                    codigo, cliente, fecha, modalidad,
                    cmbCategoria.getValue(), cantidad);
        }

        throw new IllegalArgumentException(
                "Debe seleccionar un tipo de servicio.");
    }

    private void calcularTotal() {

        try {

            OrdenServicio orden = construirOrden();

            lblTotal.setText(
                    formatoMoneda(orden.calcularTotal()));

        } catch (RuntimeException e) {
            lblTotal.setText("$0");
        }
    }

    @FXML
    private void registrar() {

        try {

            if (seleccionada != null) {
                throw new IllegalStateException(
                        "Presione Limpiar para registrar una nueva orden.");
            }

            OrdenServicio orden = construirOrden();
            OrdenServicio registrada;

            if (orden instanceof OrdenPorPeso peso) {

                registrada = ordenDAO.registrarPorPeso(
                        peso.getCliente(),
                        peso.getModalidad(),
                        peso.getPeso());

            } else if (orden instanceof OrdenEnSeco seco) {

                registrada = ordenDAO.registrarEnSeco(
                        seco.getCliente(),
                        seco.getModalidad(),
                        seco.getCategoria(),
                        seco.getCantidad());

            } else {
                throw new IllegalArgumentException(
                        "Tipo de servicio incorrecto.");
            }

            informar("Orden registrada correctamente. Codigo: "
                    + registrada.getCodigo());

            limpiar();

        } catch (Exception e) {
            mostrarError(e);
        }
    }

    @FXML
    private void modificar() {

        try {

            verificarSeleccionPendiente();

            OrdenServicio orden = construirOrden();

            if (ordenDAO.actualizar(orden)) {

                informar("Orden modificada correctamente.");
                limpiar();

            } else {
                informar("No fue posible modificar la orden.");
                limpiar();
            }

        } catch (Exception e) {
            mostrarError(e);
        }
    }

    @FXML
    private void eliminar() {

        try {

            verificarSeleccionPendiente();

            if (!confirmar(
                    "Desea eliminar la orden seleccionada?")) {
                return;
            }

            if (ordenDAO.eliminar(seleccionada.getCodigo())) {

                informar("Orden eliminada correctamente.");

            } else {
                informar("No fue posible eliminar la orden.");
            }

            limpiar();

        } catch (Exception e) {
            mostrarError(e);
        }
    }

    @FXML
    private void marcarEntregada() {

        try {

            verificarSeleccionPendiente();

            if (!confirmar(
                    "Confirma la entrega de esta orden?\n"
                            + "Esta accion es irreversible.")) {
                return;
            }

            if (ordenDAO.marcarEntregada(
                    seleccionada.getCodigo())) {

                informar("Orden entregada correctamente.");

            } else {
                informar("No fue posible entregar la orden.");
            }

            limpiar();

        } catch (Exception e) {
            mostrarError(e);
        }
    }

    @FXML
    private void buscar() {

        try {

            String texto = txtBuscarCodigo.getText().trim();

            if (texto.isEmpty()) {
                limpiar();
                return;
            }

            int codigo = Integer.parseInt(texto);

            if (codigo <= 0) {
                throw new IllegalArgumentException(
                        "El codigo debe ser mayor a cero.");
            }

            OrdenServicio orden =
                    ordenDAO.buscarPorCodigo(codigo);

            tblOrdenes.getSelectionModel().clearSelection();
            reiniciarFormulario();

            if (orden == null) {

                tblOrdenes.getItems().clear();
                informar("No se encontro la orden.");
                return;
            }

            tblOrdenes.getItems().setAll(orden);
            tblOrdenes.getSelectionModel().select(orden);

        } catch (Exception e) {
            mostrarError(e);
        }
    }

    private void mostrarOrden(OrdenServicio orden) {

        seleccionada = orden;

        cmbCliente.getSelectionModel().clearSelection();

        for (Cliente cliente : cmbCliente.getItems()) {

            if (cliente.getRut().equalsIgnoreCase(
                    orden.getCliente().getRut())) {

                cmbCliente.setValue(cliente);
                break;
            }
        }

        if (cmbCliente.getValue() == null) {
            cmbCliente.setValue(orden.getCliente());
        }

        cmbModalidad.setValue(orden.getModalidad());

        if (orden instanceof OrdenPorPeso peso) {

            cmbTipoServicio.setValue(POR_PESO);

            txtPeso.setText(
                    String.valueOf(peso.getPeso()));

            cmbCategoria.setValue(null);
            txtCantidad.clear();

        } else if (orden instanceof OrdenEnSeco seco) {

            cmbTipoServicio.setValue(EN_SECO);

            cmbCategoria.setValue(seco.getCategoria());

            txtCantidad.setText(
                    String.valueOf(seco.getCantidad()));

            txtPeso.clear();
        }

        lblTotal.setText(
                formatoMoneda(orden.calcularTotal()));

        actualizarControles();
    }

    private void verificarSeleccionPendiente() {

        if (seleccionada == null) {

            throw new IllegalStateException(
                    "Debe seleccionar una orden.");
        }

        if (seleccionada.getEstado() != Estado.PENDIENTE) {

            throw new IllegalStateException(
                    "Una orden entregada solo puede consultarse.");
        }
    }

    @FXML
    private void limpiar() {

        tblOrdenes.getSelectionModel().clearSelection();

        reiniciarFormulario();
        txtBuscarCodigo.clear();

        try {
            cargarOrdenes();

        } catch (SQLException e) {
            mostrarError(e);
        }
    }

    private void reiniciarFormulario() {

        seleccionada = null;

        cmbCliente.setValue(null);
        cmbTipoServicio.setValue(POR_PESO);
        cmbModalidad.setValue(Modalidad.NORMAL);
        cmbCategoria.setValue(null);

        txtPeso.clear();
        txtCantidad.clear();

        lblTotal.setText("$0");

        actualizarControles();
    }

    private String formatoMoneda(double valor) {

        NumberFormat formato =
                NumberFormat.getIntegerInstance(
                        Locale.forLanguageTag("es-CL"));

        return "$" + formato.format(valor);
    }

    private boolean confirmar(String mensaje) {

        Alert alerta = new Alert(
                Alert.AlertType.CONFIRMATION);

        alerta.setTitle("Confirmacion AquaSur");
        alerta.setHeaderText(null);
        alerta.setContentText(mensaje);

        return alerta.showAndWait()
                .filter(boton -> boton == ButtonType.OK)
                .isPresent();
    }

    private void informar(String mensaje) {

        Alert alerta = new Alert(
                Alert.AlertType.INFORMATION);

        alerta.setTitle("Sistema AquaSur");
        alerta.setHeaderText(null);
        alerta.setContentText(mensaje);
        alerta.showAndWait();
    }

    private void mostrarError(Exception e) {

        Alert alerta = new Alert(
                Alert.AlertType.ERROR);

        alerta.setTitle("Sistema AquaSur");
        alerta.setHeaderText("No se pudo realizar la operacion");

        if (e instanceof NumberFormatException) {

            alerta.setContentText(
                    "Ingrese valores numericos validos.");

        } else {

            alerta.setContentText(
                    e.getMessage() == null
                            ? "Error inesperado."
                            : e.getMessage());
        }

        alerta.showAndWait();
    }
}