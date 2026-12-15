package cl.duoc.vinetacine.modelo;

import java.util.ArrayList;
import java.util.List;

public class Proveedor {

    private int id;
    private String rut;
    private String nombre;
    private String telefono;
    private String correo;
    private final List<Articulo> articulos = new ArrayList<>();

    public Proveedor() {
    }

    public Proveedor(String rut, String nombre, String telefono, String correo) {
        setRut(rut);
        setNombre(nombre);
        setTelefono(telefono);
        setCorreo(correo);
    }

    public Proveedor(int id, String rut, String nombre, String telefono, String correo) {
        this.id = id;
        setRut(rut);
        setNombre(nombre);
        setTelefono(telefono);
        setCorreo(correo);
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getRut() {
        return rut;
    }

    public void setRut(String rut) {
        if (rut == null || rut.trim().isEmpty()) {
            throw new IllegalArgumentException("El RUT no puede estar vacío.");
        }
        this.rut = rut.trim().toUpperCase();
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        if (nombre == null || nombre.trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre del proveedor no puede estar vacío.");
        }
        if (nombre.trim().length() > 100) {
            throw new IllegalArgumentException("El nombre del proveedor no puede superar los 100 caracteres.");
        }
        this.nombre = nombre.trim();
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        if (telefono == null || telefono.trim().isEmpty()) {
            throw new IllegalArgumentException("El teléfono no puede estar vacío.");
        }
        this.telefono = telefono.trim();
    }

    public String getCorreo() {
        return correo;
    }

    public void setCorreo(String correo) {
        if (correo == null || correo.trim().isEmpty()) {
            throw new IllegalArgumentException("El correo no puede estar vacío.");
        }
        this.correo = correo.trim();
    }

    public List<Articulo> getArticulos() {
        return articulos;
    }

    public void agregarArticulo(Articulo articulo) {
        if (articulo != null && !articulos.contains(articulo)) {
            articulos.add(articulo);
        }
    }

    public int getCantidadArticulos() {
        return articulos.size();
    }

    @Override
    public String toString() {
        return nombre + " (" + rut + ")";
    }
}