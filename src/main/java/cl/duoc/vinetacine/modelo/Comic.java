package cl.duoc.vinetacine.modelo;

public class Comic extends Articulo {

    private int paginas;
    private FormatoComic formato;

    public Comic(String codigo, String titulo, int anio, Proveedor proveedor,
                 int paginas, FormatoComic formato) {
        super(codigo, titulo, anio, proveedor);
        setPaginas(paginas);
        setFormato(formato);
    }

    public int getPaginas() {
        return paginas;
    }

    public void setPaginas(int paginas) {
        if (paginas < 16 || paginas > 500) {
            throw new IllegalArgumentException(
                    "Las páginas deben estar entre 16 y 500.");
        }
        this.paginas = paginas;
    }

    public FormatoComic getFormato() {
        return formato;
    }

    public void setFormato(FormatoComic formato) {
        if (formato == null) {
            throw new IllegalArgumentException("Debe seleccionar un formato de cómic.");
        }
        this.formato = formato;
    }

    @Override
    public int calcularPrecioVenta() {
        int precio = 5000 + (paginas * 20);
        if (formato == FormatoComic.TAPA_DURA) {
            precio += 5000;
        }
        return precio;
    }

    @Override
    public String seccion() {
        return "Cómics - " + formato.getEtiqueta();
    }

    @Override
    public String getTipo() {
        return "Cómic";
    }
}