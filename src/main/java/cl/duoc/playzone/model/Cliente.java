package cl.duoc.playzone.model;

import java.util.ArrayList;
import java.util.List;

public class Cliente {
    protected String rut;
    protected String nombreCompleto;
    protected String telefono;
    protected List<Consola> consolas;

    public Cliente() {
        this.consolas = new ArrayList<>();
    }

    public Cliente(String rut, String nombreCompleto, String telefono) {
        this.rut = rut;
        this.nombreCompleto = nombreCompleto;
        this.telefono = telefono;
        this.consolas = new ArrayList<>();
    }

    public String getRut() {
        return rut;
    }

    public void setRut(String rut) {
        this.rut = rut;
    }

    public String getNombreCompleto() {
        return nombreCompleto;
    }

    public void setNombreCompleto(String nombreCompleto) {
        this.nombreCompleto = nombreCompleto;
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        this.telefono = telefono;
    }

    public List<Consola> getConsolas() {
        return consolas;
    }

    public void setConsolas(List<Consola> consolas) {
        this.consolas = (consolas != null) ? consolas : new ArrayList<>();
    }

    public void agregarConsola(Consola consola) {
        if (this.consolas == null) {
            this.consolas = new ArrayList<>();
        }
        if (consola != null && !this.consolas.contains(consola)) {
            this.consolas.add(consola);
            if (consola.getCliente() != this) {
                consola.setCliente(this);
            }
        }
    }

    public void removerConsola(Consola consola) {
        if (this.consolas != null && consola != null && this.consolas.remove(consola)) {
            if (consola.getCliente() == this) {
                consola.setCliente(null);
            }
        }
    }

    public boolean aplicaDescuentoCantidad() {
        return consolas != null && consolas.size() >= 3;
    }

    @Override
    public String toString() {
        return "Cliente{" +
                "rut='" + rut + '\'' +
                ", nombreCompleto='" + nombreCompleto + '\'' +
                ", telefono='" + telefono + '\'' +
                ", cantidadConsolas=" + (consolas != null ? consolas.size() : 0) +
                '}';
    }
}