package duoc.cl.aquasur.model;

import java.time.LocalDate;

public abstract class OrdenServicio implements Calculable {

    private final int codigo;
    private Cliente cliente;
    private final LocalDate fechaIngreso;
    private Modalidad modalidad;
    private Estado estado;

    public OrdenServicio(int codigo, Cliente cliente,
                         LocalDate fechaIngreso,
                         Modalidad modalidad) {

        if (codigo <= 0) {
            throw new IllegalArgumentException(
                    "El codigo debe ser mayor a cero");
        }

        if (cliente == null) {
            throw new IllegalArgumentException(
                    "Debe seleccionar un cliente");
        }

        if (modalidad == null) {
            throw new IllegalArgumentException(
                    "Debe seleccionar una modalidad");
        }

        this.codigo = codigo;
        this.cliente = cliente;
        this.fechaIngreso = fechaIngreso == null
                ? LocalDate.now() : fechaIngreso;
        this.modalidad = modalidad;
        this.estado = Estado.PENDIENTE;
    }

    public abstract double calcularSubtotal();

    @Override

    public double calcularTotal() {

        java.math.BigDecimal total =
                java.math.BigDecimal.valueOf(calcularSubtotal())
                        .setScale(8, java.math.RoundingMode.HALF_UP);

        if (total.compareTo(
                java.math.BigDecimal.valueOf(30000)) >= 0) {

            total = total.multiply(
                    java.math.BigDecimal.valueOf(0.90));
        }

        if (modalidad == Modalidad.EXPRES) {

            total = total.multiply(
                    java.math.BigDecimal.valueOf(1.20));
        }

        return total.setScale(
                0, java.math.RoundingMode.HALF_UP).doubleValue();
    }
    protected void verificarModificable() {

        if (this.estado == Estado.ENTREGADA) {
            throw new IllegalStateException(
                    "Una orden entregada no puede modificarse ni eliminarse");
        }
    }
    public void verificarEliminable() {
        verificarModificable();
    }
    public int getCodigo() {
        return codigo;
    }



    public Cliente getCliente() {
        return cliente;
    }

    public void setCliente(Cliente cliente) {
        verificarModificable();

        if (cliente == null) {
            throw new IllegalArgumentException(
                    "Debe seleccionar un cliente");
        }

        this.cliente = cliente;
    }

    public LocalDate getFechaIngreso() {
        return fechaIngreso;
    }



    public Modalidad getModalidad() {
        return modalidad;
    }

    public void setModalidad(Modalidad modalidad) {
        verificarModificable();

        if (modalidad == null) {
            throw new IllegalArgumentException(
                    "Debe seleccionar una modalidad");
        }

        this.modalidad = modalidad;
    }

    public Estado getEstado() {
        return estado;
    }

    public void setEstado(Estado estado) {

        if (estado == null) {
            throw new IllegalArgumentException(
                    "El estado no puede ser nulo");
        }

        if (this.estado == Estado.ENTREGADA
                && estado != Estado.ENTREGADA) {
            throw new IllegalStateException(
                    "Una orden entregada no puede cambiar de estado");
        }

        this.estado = estado;
    }
}