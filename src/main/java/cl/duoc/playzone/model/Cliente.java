package cl.duoc.playzone.model;

import java.util.ArrayList;
import java.util.List;

public class Cliente {
    private String rut;
    private String nombreCompleto;
    private String telefono;
    private List<Consola> consolas;

    public Cliente(String rut, String nombreCompleto, String telefono) {
        if (rut == null || rut.isEmpty()) {
            throw new IllegalArgumentException("El RUT del cliente es obligatorio.");
        }
        if (nombreCompleto == null || nombreCompleto.isEmpty()) {
            throw new IllegalArgumentException("El nombre completo del cliente es obligatorio.");
        }
        if (telefono == null || !telefono.matches("\\d{9}")) {
            throw new IllegalArgumentException("El teléfono debe tener exactamente 9 dígitos numéricos.");
        }
        this.rut = rut.trim().toUpperCase();
        this.nombreCompleto = nombreCompleto.trim();
        this.telefono = telefono;
        this.consolas = new ArrayList<>();
    }

    // Regla R4: 10% de descuento si tiene 3 o más consolas
    public boolean aplicaDescuentoCantidad() {
        return consolas.size() >= 3;
    }

    public void agregarConsola(Consola consola) {
        if (consola != null && !consolas.contains(consola)) {
            consolas.add(consola);
        }
    }

    public void removerConsola(Consola consola) {
        consolas.remove(consola);
    }

    public String getRut() {
        return rut;
    }

    public String getNombreCompleto() {
        return nombreCompleto;
    }

    public void setNombreCompleto(String nombreCompleto) {
        if (nombreCompleto == null || nombreCompleto.isEmpty()) {
            throw new IllegalArgumentException("El nombre completo es obligatorio.");
        }
        this.nombreCompleto = nombreCompleto.trim();
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        if (telefono == null || !telefono.matches("\\d{9}")) {
            throw new IllegalArgumentException("El teléfono debe tener 9 dígitos.");
        }
        this.telefono = telefono;
    }

    public List<Consola> getConsolas() {
        return consolas;
    }

    @Override
    public String toString() {
        return nombreCompleto + " (" + rut + ")";
    }
}
