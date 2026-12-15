package cl.duoc.vinetacine.modelo;

public enum FormatoPelicula {
    DVD("DVD", 6000),
    BLU_RAY("Blu-ray", 10000),
    CUATRO_K("4K", 15000);

    private final String etiqueta;
    private final int precioBase;

    FormatoPelicula(String etiqueta, int precioBase) {
        this.etiqueta = etiqueta;
        this.precioBase = precioBase;
    }

    public String getEtiqueta() {
        return etiqueta;
    }

    public int getPrecioBase() {
        return precioBase;
    }

    @Override
    public String toString() {
        return etiqueta;
    }
}
