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
        if (consola != null && !consolas.contains(consola)) {
            consolas.add(consola);
        }
    }

    public void removerConsola(Consola consola) {
        consolas.remove(consola);
    }

    // Regla R4: 10% de descuento si el cliente posee 3 o más consolas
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
