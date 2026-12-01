package cl.duoc.playzone.model;

import java.time.LocalDate;

public abstract class Consola implements GarantiaAplicable {
    private final String codigo;
    private Marca marca;
    private String modelo;
    private int anioLanzamiento;
    private int precioBase;
    private LocalDate fechaIngreso;
    private EstadoConsola estado;
    private Cliente cliente;

    public Consola(String codigo, Marca marca, String modelo, int anioLanzamiento,
                   int precioBase, LocalDate fechaIngreso, Cliente cliente) {
        if (codigo == null || !codigo.matches("^[A-Z]{3}-\\d{3}$")) {
            throw new IllegalArgumentException("El código debe tener formato AAA-000 (ej: PS5-001).");
        }
        if (marca == null) {
            throw new IllegalArgumentException("Debe seleccionar una marca.");
        }
        if (modelo == null || modelo.isEmpty()) {
            throw new IllegalArgumentException("El modelo es obligatorio.");
        }
        if (anioLanzamiento < 2000 || anioLanzamiento > 2026) {
            throw new IllegalArgumentException("El año de lanzamiento debe estar entre 2000 y 2026.");
        }
        if (precioBase < 50000) {
            throw new IllegalArgumentException("El precio base debe ser mayor o igual a $50.000.");
        }
        if (cliente == null) {
            throw new IllegalArgumentException("Debe asociar un cliente a la consola.");
        }

        this.codigo = codigo.trim().toUpperCase();
        this.marca = marca;
        this.modelo = modelo.trim();
        this.anioLanzamiento = anioLanzamiento;
        this.precioBase = precioBase;
        this.fechaIngreso = (fechaIngreso != null) ? fechaIngreso : LocalDate.now();
        this.estado = EstadoConsola.DISPONIBLE;
        this.cliente = cliente;
        this.cliente.agregarConsola(this);
    }

    protected abstract double calcularSubtotal();

    public double calcularPrecioFinal() {
        double subtotal = calcularSubtotal();
        if (cliente != null && cliente.aplicaDescuentoCantidad()) {
            return subtotal * 0.90;
        }
        return subtotal;
    }

    public abstract String getTipoTexto();

    public String getCodigo() {
        return codigo;
    }

    public Marca getMarca() {
        return marca;
    }

    public void setMarca(Marca marca) {
        if (marca == null) {
            throw new IllegalArgumentException("La marca es obligatoria.");
        }
        this.marca = marca;
    }

    public String getModelo() {
        return modelo;
    }

    public void setModelo(String modelo) {
        if (modelo == null || modelo.isEmpty()) {
            throw new IllegalArgumentException("El modelo es obligatorio.");
        }
        this.modelo = modelo.trim();
    }

    public int getAnioLanzamiento() {
        return anioLanzamiento;
    }

    public void setAnioLanzamiento(int anioLanzamiento) {
        if (anioLanzamiento < 2000 || anioLanzamiento > 2026) {
            throw new IllegalArgumentException("El año de lanzamiento debe estar entre 2000 y 2026.");
        }
        this.anioLanzamiento = anioLanzamiento;
    }

    public int getPrecioBase() {
        return precioBase;
    }

    public void setPrecioBase(int precioBase) {
        if (precioBase < 50000) {
            throw new IllegalArgumentException("El precio base debe ser mayor o igual a $50.000.");
        }
        this.precioBase = precioBase;
    }

    public LocalDate getFechaIngreso() {
        return fechaIngreso;
    }

    public void setFechaIngreso(LocalDate fechaIngreso) {
        if (fechaIngreso == null) {
            throw new IllegalArgumentException("La fecha de ingreso es obligatoria.");
        }
        this.fechaIngreso = fechaIngreso;
    }

    public EstadoConsola getEstado() {
        return estado;
    }

    public void setEstado(EstadoConsola estado) {
        if (estado == null) {
            throw new IllegalArgumentException("El estado es obligatorio.");
        }
        this.estado = estado;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public void setCliente(Cliente nuevoCliente) {
        if (nuevoCliente == null) {
            throw new IllegalArgumentException("El cliente es obligatorio.");
        }
        if (this.cliente != null && this.cliente != nuevoCliente) {
            this.cliente.removerConsola(this);
        }
        this.cliente = nuevoCliente;
        this.cliente.agregarConsola(this);
    }
}
