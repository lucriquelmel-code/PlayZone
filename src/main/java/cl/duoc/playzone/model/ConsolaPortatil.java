package cl.duoc.playzone.model;

import java.time.LocalDate;

public class ConsolaPortatil extends Consola {
    protected double tamanoPantalla;
    protected TipoPantalla tipoPantalla;

    public ConsolaPortatil() {
        super();
    }

    public ConsolaPortatil(String codigo, Marca marca, String modelo, int anioLanzamiento,
                           int precioBase, LocalDate fechaIngreso, Cliente cliente,
                           double tamanoPantalla, TipoPantalla tipoPantalla) {
        super(codigo, marca, modelo, anioLanzamiento, precioBase, fechaIngreso, cliente);
        this.tamanoPantalla = tamanoPantalla;
        this.tipoPantalla = tipoPantalla;
    }

    public double getTamanoPantalla() {
        return tamanoPantalla;
    }

    public void setTamanoPantalla(double tamanoPantalla) {
        this.tamanoPantalla = tamanoPantalla;
    }

    public TipoPantalla getTipoPantalla() {
        return tipoPantalla;
    }

    public void setTipoPantalla(TipoPantalla tipoPantalla) {
        this.tipoPantalla = tipoPantalla;
    }

    @Override
    protected double calcularSubtotal() {
        double total = precioBase;
        if (tipoPantalla == TipoPantalla.OLED) {
            total += 25000;
        }
        if (tamanoPantalla > 6.0) {
            total += 10000;
        }
        return total;
    }

    @Override
    public int calcularMesesGarantia() {
        return (tipoPantalla == TipoPantalla.OLED) ? 12 : 6;
    }

    @Override
    public String getTipoTexto() {
        return "Portátil";
    }

    @Override
    public String toString() {
        return "ConsolaPortatil{" +
                "codigo='" + codigo + '\'' +
                ", marca=" + marca +
                ", modelo='" + modelo + '\'' +
                ", tamanoPantalla=" + tamanoPantalla +
                ", tipoPantalla=" + tipoPantalla +
                '}';
    }
}