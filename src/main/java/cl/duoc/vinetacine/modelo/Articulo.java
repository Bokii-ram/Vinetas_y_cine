package cl.duoc.vinetacine.modelo;

import java.time.Year;

public abstract class Articulo implements Exhibible {

    private final String codigo;
    private String titulo;
    private int anio;
    private EstadoArticulo estado;
    private Proveedor proveedor;

    public Articulo(String codigo, String titulo, int anio, Proveedor proveedor) {
        this.codigo = validarCodigo(codigo);
        setTitulo(titulo);
        setAnio(anio);
        setProveedor(proveedor);
        this.estado = EstadoArticulo.ENCARGADO;
    }

    private static String validarCodigo(String codigo) {
        if (codigo == null || codigo.trim().isEmpty()) {
            throw new IllegalArgumentException("El código no puede estar vacío.");
        }
        return codigo.trim().toUpperCase();
    }

    public String getCodigo() {
        return codigo;
    }

    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(String titulo) {
        if (titulo == null || titulo.trim().isEmpty()) {
            throw new IllegalArgumentException("El título no puede estar vacío.");
        }
        if (titulo.trim().length() > 80) {
            throw new IllegalArgumentException("El título no puede superar los 80 caracteres.");
        }
        this.titulo = titulo.trim();
    }

    public int getAnio() {
        return anio;
    }

    public void setAnio(int anio) {
        int anioActual = Year.now().getValue();
        if (anio < 1930 || anio > anioActual) {
            throw new IllegalArgumentException(
                    "El año debe estar entre 1930 y " + anioActual + ".");
        }
        this.anio = anio;
    }

    public EstadoArticulo getEstado() {
        return estado;
    }

    public void setEstado(EstadoArticulo estado) {
        if (estado == null) {
            throw new IllegalArgumentException("Debe seleccionar un estado.");
        }
        this.estado = estado;
    }

    public Proveedor getProveedor() {
        return proveedor;
    }

    public void setProveedor(Proveedor proveedor) {
        if (proveedor == null) {
            throw new IllegalArgumentException("Debe seleccionar un proveedor.");
        }
        this.proveedor = proveedor;
    }

    public abstract int calcularPrecioVenta();

    public abstract String getTipo();

    public int getPrecioVenta() {
        return calcularPrecioVenta();
    }

    public String getSeccion() {
        return seccion();
    }

    @Override
    public String toString() {
        return codigo + " - " + titulo + " (" + getTipo() + ")";
    }
}
