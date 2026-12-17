package duoc.cl.aquasur.model;

import java.time.LocalDate;

public class PruebaOrdenes {

    public static void main(String[] args) {

        Cliente cliente = new Cliente(
                "12345678-K",
                "Juan",
                "Perez",
                "912345678",
                "juan@correo.cl"
        );

        OrdenPorPeso orden1 = new OrdenPorPeso(
                1, cliente, Modalidad.NORMAL, 4.5
        );

        OrdenPorPeso orden2 = new OrdenPorPeso(
                2, cliente, Modalidad.EXPRES, 10
        );

        OrdenEnSeco orden3 = new OrdenEnSeco(
                3, cliente, Modalidad.NORMAL,
                CategoriaPrenda.CAMISA, 3
        );

        OrdenEnSeco orden4 = new OrdenEnSeco(
                4, cliente, Modalidad.EXPRES,
                CategoriaPrenda.CHAQUETA, 6
        );

        comprobar("Lavado por peso",
                orden1.calcularTotal() == 15750);

        comprobar("Descuento y recargo",
                orden2.calcularTotal() == 37800);

        comprobar("Lavado en seco",
                orden3.calcularTotal() == 7500);

        comprobar("Descuento desde $30.000",
                orden4.calcularTotal() == 32400);

        comprobar("Fecha automatica",
                orden1.getFechaIngreso().equals(LocalDate.now()));

        comprobar("Estado inicial",
                orden1.getEstado() == Estado.PENDIENTE);

        comprobar("Redondeo monetario",
                new OrdenPorPeso(
                        5, cliente, Modalidad.NORMAL, 1.001
                ).calcularTotal() == 3504);

        orden1.setEstado(Estado.ENTREGADA);

        comprobarRestriccion("Modificar peso entregado",
                () -> orden1.setPeso(8));

        comprobarRestriccion("Eliminar orden entregada",
                () -> orden1.verificarEliminable());

        comprobarRestriccion("Revertir estado",
                () -> orden1.setEstado(Estado.PENDIENTE));

        orden3.setEstado(Estado.ENTREGADA);

        comprobarRestriccion("Modificar cantidad entregada",
                () -> orden3.setCantidad(10));

        comprobarRestriccion("Modificar categoria entregada",
                () -> orden3.setCategoria(CategoriaPrenda.ABRIGO));

        System.out.println("FIN DE LAS PRUEBAS");
    }

    private static void comprobar(String nombre, boolean resultado) {
        System.out.println(nombre + ": "
                + (resultado ? "OK" : "ERROR"));
    }

    private static void comprobarRestriccion(
            String nombre, Runnable accion) {

        try {
            accion.run();
            System.out.println(nombre + ": ERROR");
        } catch (IllegalStateException e) {
            System.out.println(nombre + ": OK");
        }
    }
}