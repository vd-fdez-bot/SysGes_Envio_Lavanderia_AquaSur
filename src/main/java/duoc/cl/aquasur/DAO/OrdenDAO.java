package duoc.cl.aquasur.DAO;

import duoc.cl.aquasur.Conexion;
import duoc.cl.aquasur.model.*;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.math.BigDecimal;

public class OrdenDAO {

    private static final String CONSULTA =
            "SELECT o.*, c.nombres, c.apellidos, "
                    + "c.telefono, c.correo "
                    + "FROM ordenes o "
                    + "INNER JOIN clientes c "
                    + "ON o.rut_cliente = c.rut ";

    public OrdenPorPeso registrarPorPeso(
            Cliente cliente, Modalidad modalidad,
            double peso) throws SQLException {

        validarPeso(peso);

        LocalDate fecha = LocalDate.now();

        OrdenPorPeso orden = new OrdenPorPeso(
                1, cliente, fecha, modalidad, peso);

        int codigo = insertar(orden);

        return new OrdenPorPeso(
                codigo, cliente, fecha, modalidad, peso);
    }

    public OrdenEnSeco registrarEnSeco(
            Cliente cliente, Modalidad modalidad,
            CategoriaPrenda categoria,
            int cantidad) throws SQLException {

        LocalDate fecha = LocalDate.now();

        OrdenEnSeco orden = new OrdenEnSeco(
                1, cliente, fecha, modalidad,
                categoria, cantidad);

        int codigo = insertar(orden);

        return new OrdenEnSeco(
                codigo, cliente, fecha, modalidad,
                categoria, cantidad);
    }

    private int insertar(OrdenServicio orden)
            throws SQLException {

        String sql = """
                INSERT INTO ordenes
                (rut_cliente, fecha_ingreso,
                tipo_servicio, modalidad, estado,
                peso, categoria, cantidad)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?)
                """;

        try (Connection conexion = Conexion.conectar();
             PreparedStatement ps =
                     conexion.prepareStatement(
                             sql,
                             Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, orden.getCliente().getRut());
            ps.setDate(2, Date.valueOf(orden.getFechaIngreso()));
            ps.setString(3, obtenerTipo(orden));
            ps.setString(4, orden.getModalidad().name());
            ps.setString(5, Estado.PENDIENTE.name());

            asignarDatosServicio(ps, orden, 6);

            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {

                if (rs.next()) {
                    return rs.getInt(1);
                }
            }

            throw new SQLException(
                    "No se obtuvo el codigo de la orden");
        }
    }

    public List<OrdenServicio> listar()
            throws SQLException {

        List<OrdenServicio> ordenes = new ArrayList<>();

        String sql = CONSULTA + "ORDER BY o.codigo DESC";

        try (Connection conexion = Conexion.conectar();
             PreparedStatement ps =
                     conexion.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                ordenes.add(mapearOrden(rs));
            }
        }

        return ordenes;
    }

    public OrdenServicio buscarPorCodigo(int codigo)
            throws SQLException {

        String sql = CONSULTA + "WHERE o.codigo = ?";

        try (Connection conexion = Conexion.conectar();
             PreparedStatement ps =
                     conexion.prepareStatement(sql)) {

            ps.setInt(1, codigo);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return mapearOrden(rs);
                }
            }
        }

        return null;
    }

    public boolean actualizar(OrdenServicio orden)
            throws SQLException {

        if (orden.getEstado() != Estado.PENDIENTE) {
            throw new IllegalStateException(
                    "Solo se pueden modificar ordenes pendientes");
        }

        String sql = """
                UPDATE ordenes
                SET rut_cliente = ?, modalidad = ?,
                peso = ?, categoria = ?, cantidad = ?
                WHERE codigo = ?
                AND estado = 'PENDIENTE'
                AND tipo_servicio = ?
                """;

        try (Connection conexion = Conexion.conectar();
             PreparedStatement ps =
                     conexion.prepareStatement(sql)) {

            ps.setString(1, orden.getCliente().getRut());
            ps.setString(2, orden.getModalidad().name());

            asignarDatosServicio(ps, orden, 3);

            ps.setInt(6, orden.getCodigo());
            ps.setString(7, obtenerTipo(orden));

            return ps.executeUpdate() > 0;
        }
    }

    public boolean eliminar(int codigo)
            throws SQLException {

        OrdenServicio orden = buscarPorCodigo(codigo);

        if (orden == null) {
            return false;
        }

        orden.verificarEliminable();

        String sql = """
                DELETE FROM ordenes
                WHERE codigo = ?
                AND estado = 'PENDIENTE'
                """;

        try (Connection conexion = Conexion.conectar();
             PreparedStatement ps =
                     conexion.prepareStatement(sql)) {

            ps.setInt(1, codigo);

            return ps.executeUpdate() > 0;
        }
    }

    public boolean marcarEntregada(int codigo)
            throws SQLException {

        String sql = """
                UPDATE ordenes
                SET estado = 'ENTREGADA'
                WHERE codigo = ?
                AND estado = 'PENDIENTE'
                """;

        try (Connection conexion = Conexion.conectar();
             PreparedStatement ps =
                     conexion.prepareStatement(sql)) {

            ps.setInt(1, codigo);

            return ps.executeUpdate() > 0;
        }
    }

    private String obtenerTipo(OrdenServicio orden) {

        if (orden instanceof OrdenPorPeso) {
            return "POR_PESO";
        }

        if (orden instanceof OrdenEnSeco) {
            return "EN_SECO";
        }

        throw new IllegalArgumentException(
                "Tipo de servicio no reconocido");
    }

    private void asignarDatosServicio(
            PreparedStatement ps,
            OrdenServicio orden,
            int posicion) throws SQLException {

        if (orden instanceof OrdenPorPeso porPeso) {

            validarPeso(porPeso.getPeso());

            ps.setBigDecimal(posicion,
                    BigDecimal.valueOf(porPeso.getPeso()));

            ps.setNull(posicion + 1, Types.VARCHAR);
            ps.setNull(posicion + 2, Types.INTEGER);

        } else if (orden instanceof OrdenEnSeco enSeco) {

            ps.setNull(posicion, Types.DECIMAL);

            ps.setString(posicion + 1,
                    enSeco.getCategoria().name());

            ps.setInt(posicion + 2,
                    enSeco.getCantidad());

        } else {

            throw new IllegalArgumentException(
                    "Tipo de servicio no reconocido");
        }
    }

    private void validarPeso(double peso) {

        if (!Double.isFinite(peso) || peso < 1
                || peso > 999999999.999) {

            throw new IllegalArgumentException(
                    "Peso fuera del rango permitido");
        }

        if (BigDecimal.valueOf(peso)
                .stripTrailingZeros().scale() > 3) {

            throw new IllegalArgumentException(
                    "El peso admite hasta tres decimales");
        }
    }

    private OrdenServicio mapearOrden(ResultSet rs)
            throws SQLException {

        Cliente cliente = new Cliente(
                rs.getString("rut_cliente"),
                rs.getString("nombres"),
                rs.getString("apellidos"),
                rs.getString("telefono"),
                rs.getString("correo")
        );

        int codigo = rs.getInt("codigo");

        LocalDate fecha =
                rs.getDate("fecha_ingreso").toLocalDate();

        Modalidad modalidad = Modalidad.valueOf(
                rs.getString("modalidad"));

        String tipo = rs.getString("tipo_servicio");

        OrdenServicio orden;

        if ("POR_PESO".equals(tipo)) {

            orden = new OrdenPorPeso(
                    codigo, cliente, fecha, modalidad,
                    rs.getDouble("peso"));

        } else if ("EN_SECO".equals(tipo)) {

            orden = new OrdenEnSeco(
                    codigo, cliente, fecha, modalidad,
                    CategoriaPrenda.valueOf(
                            rs.getString("categoria")),
                    rs.getInt("cantidad"));

        } else {

            throw new SQLException(
                    "Tipo de servicio desconocido: " + tipo);
        }

        orden.setEstado(
                Estado.valueOf(rs.getString("estado")));

        return orden;
    }
}