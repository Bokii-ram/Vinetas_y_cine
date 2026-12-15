package cl.duoc.vinetacine.modelo;

public enum FormatoComic {
    GRAPA("Grapa"),
    TAPA_BLANDA("Tapa blanda"),
    TAPA_DURA("Tapa dura");

    private final String etiqueta;

    FormatoComic(String etiqueta) {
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
