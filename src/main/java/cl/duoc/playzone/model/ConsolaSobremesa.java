package cl.duoc.playzone.model;

import java.time.LocalDate;

public class ConsolaSobremesa extends Consola {
    protected int almacenamientoGb;
    protected int controlesIncluidos;

    public ConsolaSobremesa() {
        super();
    }

    public ConsolaSobremesa(String codigo, Marca marca, String modelo, int anioLanzamiento,
                            int precioBase, LocalDate fechaIngreso, Cliente cliente,
                            int almacenamientoGb, int controlesIncluidos) {
        super(codigo, marca, modelo, anioLanzamiento, precioBase, fechaIngreso, cliente);
        this.almacenamientoGb = almacenamientoGb;
        this.controlesIncluidos = controlesIncluidos;
    }

    public int getAlmacenamientoGb() {
        return almacenamientoGb;
    }

    public void setAlmacenamientoGb(int almacenamientoGb) {
        this.almacenamientoGb = almacenamientoGb;
    }

    public int getControlesIncluidos() {
        return controlesIncluidos;
    }

    public void setControlesIncluidos(int controlesIncluidos) {
        this.controlesIncluidos = controlesIncluidos;
    }

    @Override
    protected double calcularSubtotal() {
        double total = precioBase;
        if (controlesIncluidos > 1) {
            total += (controlesIncluidos - 1) * 15000;
        }
        if (almacenamientoGb >= 1000) {
            total += 20000;
        }
        return total;
    }

    @Override
    public int calcularMesesGarantia() {
        return (almacenamientoGb >= 1000) ? 12 : 6;
    }

    @Override
    public String getTipoTexto() {
        return "Sobremesa";
    }

    @Override
    public String toString() {
        return "ConsolaSobremesa{" +
                "codigo='" + codigo + '\'' +
                ", marca=" + marca +
                ", modelo='" + modelo + '\'' +
                ", almacenamientoGb=" + almacenamientoGb +
                ", controlesIncluidos=" + controlesIncluidos +
                '}';
    }
}