package duoc.cl.aquasur.model;

import java.time.LocalDate;

public class OrdenPorPeso extends OrdenServicio {

    private double peso;

    public OrdenPorPeso(int codigo, Cliente cliente,
                        LocalDate fechaIngreso,
                        Modalidad modalidad, double peso) {

        super(codigo, cliente, fechaIngreso, modalidad);
        setPeso(peso);
    }

    @Override
    public double calcularSubtotal() {
        return peso * 3500;
    }

    public double getPeso() {
        return peso;
    }

    public void setPeso(double peso) {
        if (!Double.isFinite(peso) || peso < 1) {
            throw new IllegalArgumentException(
                    "El peso minimo es de 1 kg");
        }

        this.peso = peso;
    }
}