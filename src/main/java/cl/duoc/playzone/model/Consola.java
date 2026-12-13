package cl.duoc.playzone.model;

import java.time.LocalDate;

public abstract class Consola implements GarantiaAplicable, VerificableCalidad {
    protected String codigo;
    protected Marca marca;
    protected String modelo;
    protected int anioLanzamiento;
    protected int precioBase;
    protected LocalDate fechaIngreso;
    protected EstadoConsola estado;
    protected Cliente cliente;
    protected boolean certificadoRevision;

    public Consola() {
        this.estado = EstadoConsola.DISPONIBLE;
        this.fechaIngreso = LocalDate.now();
    }

    public Consola(String codigo, Marca marca, String modelo, int anioLanzamiento,
                   int precioBase, LocalDate fechaIngreso, Cliente cliente) {
        this.codigo = codigo;
        this.marca = marca;
        this.modelo = modelo;
        this.anioLanzamiento = anioLanzamiento;
        this.precioBase = precioBase;
        this.fechaIngreso = (fechaIngreso != null) ? fechaIngreso : LocalDate.now();
        this.estado = EstadoConsola.DISPONIBLE;
        this.cliente = cliente;
        if (this.cliente != null) {
            this.cliente.agregarConsola(this);
        }
    }

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        this.codigo = codigo;
    }

    public Marca getMarca() {
        return marca;
    }

    public void setMarca(Marca marca) {
        this.marca = marca;
    }

    public String getModelo() {
        return modelo;
    }

    public void setModelo(String modelo) {
        this.modelo = modelo;
    }

    public int getAnioLanzamiento() {
        return anioLanzamiento;
    }

    public void setAnioLanzamiento(int anioLanzamiento) {
        this.anioLanzamiento = anioLanzamiento;
    }

    public int getPrecioBase() {
        return precioBase;
    }

    public void setPrecioBase(int precioBase) {
        this.precioBase = precioBase;
    }

    public LocalDate getFechaIngreso() {
        return fechaIngreso;
    }

    public void setFechaIngreso(LocalDate fechaIngreso) {
        this.fechaIngreso = fechaIngreso;
    }

    public EstadoConsola getEstado() {
        return estado;
    }

    public void setEstado(EstadoConsola estado) {
        this.estado = estado;
    }

    public boolean isCertificadoRevision() {
        return certificadoRevision;
    }

    public void setCertificadoRevision(boolean certificadoRevision) {
        this.certificadoRevision = certificadoRevision;
    }

    @Override
    public boolean verificarCalidad() {
        return certificadoRevision;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public void setCliente(Cliente cliente) {
        if (this.cliente != null && this.cliente != cliente) {
            this.cliente.removerConsola(this);
        }
        this.cliente = cliente;
        if (this.cliente != null) {
            this.cliente.agregarConsola(this);
        }
    }

    public double calcularPrecioFinal() {
        double subtotal = calcularSubtotal();
        if (cliente != null && cliente.aplicaDescuentoCantidad()) {
            return subtotal * 0.90;
        }
        return subtotal;
    }

    @Override
    public String toString() {
        return "Consola{" +
                "codigo='" + codigo + '\'' +
                ", marca=" + marca +
                ", modelo='" + modelo + '\'' +
                ", anioLanzamiento=" + anioLanzamiento +
                ", precioBase=" + precioBase +
                ", fechaIngreso=" + fechaIngreso +
                ", estado=" + estado +
                ", rutCliente=" + (cliente != null ? cliente.getRut() : null) +
                '}';
    }

    protected abstract double calcularSubtotal();

    public abstract String getTipoTexto();
}
