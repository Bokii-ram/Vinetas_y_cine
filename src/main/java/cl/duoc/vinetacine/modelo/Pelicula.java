package cl.duoc.vinetacine.modelo;

public class Pelicula extends Articulo {

    private int duracion;
    private FormatoPelicula formato;

    public Pelicula(String codigo, String titulo, int anio, Proveedor proveedor,
                    int duracion, FormatoPelicula formato) {
        super(codigo, titulo, anio, proveedor);
        setDuracion(duracion);
        setFormato(formato);
    }

    public int getDuracion() {
        return duracion;
    }

    public void setDuracion(int duracion) {
        if (duracion < 60 || duracion > 240) {
            throw new IllegalArgumentException(
                    "La duración debe estar entre 60 y 240 minutos.");
        }
        this.duracion = duracion;
    }

    public FormatoPelicula getFormato() {
        return formato;
    }

    public void setFormato(FormatoPelicula formato) {
        if (formato == null) {
            throw new IllegalArgumentException("Debe seleccionar un formato de película.");
        }
        this.formato = formato;
    }

    @Override
    public int calcularPrecioVenta() {
        int precio = formato.getPrecioBase();
        if (duracion > 150) {
            precio += 2000;
        }
        return precio;
    }

    @Override
    public String seccion() {
        return "Películas - " + formato.getEtiqueta();
    }

    @Override
    public String getTipo() {
        return "Película";
    }
}