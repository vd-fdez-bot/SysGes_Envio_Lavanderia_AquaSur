package duoc.cl.aquasur.DAO;

import duoc.cl.aquasur.model.*;

public class PruebaOrdenDAO {

    public static void main(String[] args) throws Exception {

        ClienteDAO clienteDAO = new ClienteDAO();
        OrdenDAO ordenDAO = new OrdenDAO();

        String rut = "98765432-K";

        if (clienteDAO.buscarPorRut(rut) != null) {
            throw new IllegalStateException(
                    "El RUT de prueba ya existe. Utilice otro.");
        }

        Cliente cliente = new Cliente(
                rut,
                "Cliente",
                "Prueba",
                "912345678",
                "prueba@example.com"
        );

        comprobar("Registrar cliente",
                clienteDAO.registrar(cliente));

        OrdenPorPeso orden = ordenDAO.registrarPorPeso(
                cliente, Modalidad.EXPRES, 10);

        int codigo = orden.getCodigo();

        comprobar("Registrar orden por peso", codigo > 0);

        comprobar("Calculo valor final",
                orden.calcularTotal() == 37800);

        OrdenServicio encontrada =
                ordenDAO.buscarPorCodigo(codigo);

        comprobar("Buscar orden",
                encontrada != null);

        comprobar("Listar ordenes",
                ordenDAO.listar().stream().anyMatch(
                        o -> o.getCodigo() == codigo));

        orden.setPeso(5);

        comprobar("Actualizar orden",
                ordenDAO.actualizar(orden));

        OrdenPorPeso actualizada = (OrdenPorPeso)
                ordenDAO.buscarPorCodigo(codigo);

        comprobar("Verificar peso actualizado",
                actualizada.getPeso() == 5);

        OrdenEnSeco seco = ordenDAO.registrarEnSeco(
                cliente,
                Modalidad.NORMAL,
                CategoriaPrenda.CAMISA,
                4
        );

        comprobar("Registrar lavado en seco",
                seco.getCodigo() > 0);

        comprobar("Calculo lavado en seco",
                seco.calcularTotal() == 10000);

        comprobar("Eliminar orden pendiente",
                ordenDAO.eliminar(seco.getCodigo()));

        comprobar("Verificar eliminacion",
                ordenDAO.buscarPorCodigo(
                        seco.getCodigo()) == null);

        comprobar("Marcar entregada",
                ordenDAO.marcarEntregada(codigo));

        OrdenServicio entregada =
                ordenDAO.buscarPorCodigo(codigo);

        comprobar("Verificar estado entregada",
                entregada.getEstado() == Estado.ENTREGADA);

        comprobar("Bloquear actualizacion en BD",
                !ordenDAO.actualizar(orden));

        comprobar("Bloquear segunda entrega",
                !ordenDAO.marcarEntregada(codigo));

        boolean eliminacionBloqueada = false;

        try {
            ordenDAO.eliminar(codigo);
        } catch (IllegalStateException e) {
            eliminacionBloqueada = true;
        }

        comprobar("Bloquear eliminar entregada",
                eliminacionBloqueada);

        boolean clienteProtegido = false;

        try {
            clienteDAO.eliminar(rut);
        } catch (java.sql.SQLIntegrityConstraintViolationException e) {
            clienteProtegido = true;
        }

        comprobar("Proteger cliente con ordenes",
                clienteProtegido);

        System.out.println("------------------------");
        System.out.println("FIN DE LAS PRUEBAS");
        System.out.println("Codigo de prueba: " + codigo);
    }

    private static void comprobar(
            String prueba, boolean resultado) {

        System.out.println(
                prueba + ": " + (resultado ? "OK" : "ERROR"));
    }
}