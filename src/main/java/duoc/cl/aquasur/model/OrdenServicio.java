package duoc.cl.aquasur.model;

import java.time.LocalDate;

public abstract class OrdenServicio implements Calculable {

    private int codigo;
    private Cliente cliente;
    private LocalDate fechaIngreso;
    private Modalidad modalidad;
    private Estado estado;

    public OrdenServicio(int codigo, Cliente cliente,
                         LocalDate fechaIngreso,
                         Modalidad modalidad) {

        this.codigo = codigo;
        this.cliente = cliente;
        this.fechaIngreso = fechaIngreso;
        this.modalidad = modalidad;
        this.estado = Estado.PENDIENTE;
    }

    public abstract double calcularSubtotal();

    @Override
    public double calcularTotal() {

        double total = calcularSubtotal();

        if (total >= 30000) {
            total = total * 0.90;
        }

        if (modalidad == Modalidad.EXPRES) {
            total = total * 1.20;
        }

        return total;
    }

    public int getCodigo() {
        return codigo;
    }

    public void setCodigo(int codigo) {
        this.codigo = codigo;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public void setCliente(Cliente cliente) {
        this.cliente = cliente;
    }

    public LocalDate getFechaIngreso() {
        return fechaIngreso;
    }

    public void setFechaIngreso(LocalDate fechaIngreso) {
        this.fechaIngreso = fechaIngreso;
    }

    public Modalidad getModalidad() {
        return modalidad;
    }

    public void setModalidad(Modalidad modalidad) {
        this.modalidad = modalidad;
    }

    public Estado getEstado() {
        return estado;
    }

    public void setEstado(Estado estado) {
        this.estado = estado;
    }
}