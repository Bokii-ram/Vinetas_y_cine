package cl.duoc.vinetacine.modelo;

public enum EstadoArticulo {
    ENCARGADO("Encargado"),
    EN_BODEGA("En bodega"),
    EN_VITRINA("En vitrina"),
    VENDIDO("Vendido");

    private final String etiqueta;

    EstadoArticulo(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    public String getEtiqueta() {
        return etiqueta;
    }

    @Override
    public String toString() {
        return etiqueta;
    }
}
