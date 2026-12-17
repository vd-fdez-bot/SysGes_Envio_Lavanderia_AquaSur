package duoc.cl.aquasur.model;

import java.time.LocalDate;

public class OrdenEnSeco extends OrdenServicio {

    private CategoriaPrenda categoria;
    private int cantidad;

    public OrdenEnSeco(int codigo, Cliente cliente,
                       LocalDate fechaIngreso,
                       Modalidad modalidad,
                       CategoriaPrenda categoria,
                       int cantidad) {

        super(codigo, cliente, fechaIngreso, modalidad);
        setCategoria(categoria);
        setCantidad(cantidad);
    }
    public OrdenEnSeco(int codigo, Cliente cliente,
                       Modalidad modalidad,
                       CategoriaPrenda categoria,
                       int cantidad) {

        this(codigo, cliente, LocalDate.now(),
                modalidad, categoria, cantidad);
    }
    @Override
    public double calcularSubtotal() {

        double precio = switch (categoria) {
            case CAMISA -> 2500;
            case PANTALON -> 3000;
            case CHAQUETA -> 5000;
            case ABRIGO -> 7000;
        };

        return precio * cantidad;
    }

    public CategoriaPrenda getCategoria() {
        return categoria;
    }

    public void setCategoria(CategoriaPrenda categoria) {

        verificarModificable();

        if (categoria == null) {
            throw new IllegalArgumentException(
                    "Debe seleccionar una categoria");
        }

        this.categoria = categoria;
    }

    public int getCantidad() {
        return cantidad;
    }

    public void setCantidad(int cantidad) {

        verificarModificable();

        if (cantidad < 1) {
            throw new IllegalArgumentException(
                    "La cantidad debe ser mayor a cero");
        }

        this.cantidad = cantidad;
    }
}