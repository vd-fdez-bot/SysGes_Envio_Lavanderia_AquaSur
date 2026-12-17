
package duoc.cl.aquasur.DAO;

import duoc.cl.aquasur.Conexion;
import duoc.cl.aquasur.model.Cliente;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

public class ClienteDAO {

    private static final Pattern FORMATO_RUT =
            Pattern.compile("^[0-9]{7,8}-[0-9Kk]$");

    public boolean registrar(Cliente cliente) throws SQLException {

        validarRut(cliente.getRut());

        String sql = "INSERT INTO clientes "
                + "(rut, nombres, apellidos, telefono, correo) "
                + "VALUES (?, ?, ?, ?, ?)";

        try (Connection conexion = Conexion.conectar();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {

            sentencia.setString(1, cliente.getRut());
            sentencia.setString(2, cliente.getNombres());
            sentencia.setString(3, cliente.getApellidos());
            sentencia.setString(4, cliente.getTelefono());
            sentencia.setString(5, cliente.getCorreo());

            return sentencia.executeUpdate() > 0;
        }
    }

    public List<Cliente> listar() throws SQLException {

        List<Cliente> clientes = new ArrayList<>();

        String sql = "SELECT rut, nombres, apellidos, telefono, correo "
                + "FROM clientes ORDER BY apellidos, nombres";

        try (Connection conexion = Conexion.conectar();
             PreparedStatement sentencia = conexion.prepareStatement(sql);
             ResultSet resultado = sentencia.executeQuery()) {

            while (resultado.next()) {

                Cliente cliente = new Cliente(
                        resultado.getString("rut"),
                        resultado.getString("nombres"),
                        resultado.getString("apellidos"),
                        resultado.getString("telefono"),
                        resultado.getString("correo")
                );

                clientes.add(cliente);
            }
        }

        return clientes;
    }

    public Cliente buscarPorRut(String rut) throws SQLException {

        validarRut(rut);

        String sql = "SELECT rut, nombres, apellidos, telefono, correo "
                + "FROM clientes WHERE rut = ?";

        try (Connection conexion = Conexion.conectar();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {

            sentencia.setString(1, rut);

            try (ResultSet resultado = sentencia.executeQuery()) {

                if (resultado.next()) {

                    return new Cliente(
                            resultado.getString("rut"),
                            resultado.getString("nombres"),
                            resultado.getString("apellidos"),
                            resultado.getString("telefono"),
                            resultado.getString("correo")
                    );
                }
            }
        }

        return null;
    }

    public boolean actualizar(Cliente cliente) throws SQLException {

        validarRut(cliente.getRut());

        String sql = "UPDATE clientes SET nombres = ?, apellidos = ?, "
                + "telefono = ?, correo = ? WHERE rut = ?";

        try (Connection conexion = Conexion.conectar();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {

            sentencia.setString(1, cliente.getNombres());
            sentencia.setString(2, cliente.getApellidos());
            sentencia.setString(3, cliente.getTelefono());
            sentencia.setString(4, cliente.getCorreo());
            sentencia.setString(5, cliente.getRut());

            return sentencia.executeUpdate() > 0;
        }
    }

    public boolean eliminar(String rut) throws SQLException {

        validarRut(rut);

        String sql = "DELETE FROM clientes WHERE rut = ?";

        try (Connection conexion = Conexion.conectar();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {

            sentencia.setString(1, rut);

            return sentencia.executeUpdate() > 0;
        }
    }

    private void validarRut(String rut) {

        if (rut == null || !FORMATO_RUT.matcher(rut).matches()) {
            throw new IllegalArgumentException(
                    "Formato de RUT inválido. Utilice 12345678-9 o 1234567-K."
            );
        }
    }
}
