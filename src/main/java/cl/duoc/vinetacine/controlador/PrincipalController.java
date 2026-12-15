package cl.duoc.vinetacine.controlador;

import cl.duoc.vinetacine.modelo.Articulo;
import cl.duoc.vinetacine.modelo.Comic;
import cl.duoc.vinetacine.modelo.EstadoArticulo;
import cl.duoc.vinetacine.modelo.FormatoComic;
import cl.duoc.vinetacine.modelo.FormatoPelicula;
import cl.duoc.vinetacine.modelo.Pelicula;
import cl.duoc.vinetacine.modelo.Proveedor;
import cl.duoc.vinetacine.repository.Repository;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

public class PrincipalController {

    // Formulario de artículo
    @FXML private ComboBox<String> cmbTipo;
    @FXML private TextField txtCodigo;
    @FXML private TextField txtTitulo;
    @FXML private TextField txtAnio;
    @FXML private ComboBox<Proveedor> cmbProveedor;
    @FXML private ComboBox<EstadoArticulo> cmbEstado;
    @FXML private TextField txtPaginas;
    @FXML private ComboBox<FormatoComic> cmbFormatoComic;
    @FXML private TextField txtDuracion;
    @FXML private ComboBox<FormatoPelicula> cmbFormatoPelicula;

    // Formulario de proveedor
    @FXML private TextField txtRut;
    @FXML private TextField txtNombre;
    @FXML private TextField txtTelefono;
    @FXML private TextField txtCorreo;

    // Búsqueda y tabla
    @FXML private TextField txtBuscar;
    @FXML private TableView<Articulo> tablaArticulos;
    @FXML private TableColumn<Articulo, String> colCodigo;
    @FXML private TableColumn<Articulo, String> colTipo;
    @FXML private TableColumn<Articulo, String> colTitulo;
    @FXML private TableColumn<Articulo, String> colProveedor;
    @FXML private TableColumn<Articulo, String> colEstado;
    @FXML private TableColumn<Articulo, Integer> colPrecio;
    @FXML private TableColumn<Articulo, String> colSeccion;
    @FXML private Label lblMensaje;

    private final Repository repository = new Repository();
    private final ObservableList<Articulo> articulos =
            FXCollections.observableArrayList();
    private FilteredList<Articulo> filtrados;

    @FXML
    public void initialize() {
        cmbTipo.setItems(FXCollections.observableArrayList("Cómic", "Película"));
        cmbEstado.setItems(FXCollections.observableArrayList(EstadoArticulo.values()));
        cmbFormatoComic.setItems(FXCollections.observableArrayList(FormatoComic.values()));
        cmbFormatoPelicula.setItems(FXCollections.observableArrayList(FormatoPelicula.values()));

        colCodigo.setCellValueFactory(cell ->
                new SimpleStringProperty(cell.getValue().getCodigo()));
        colTipo.setCellValueFactory(cell ->
                new SimpleStringProperty(cell.getValue().getTipo()));
        colTitulo.setCellValueFactory(cell ->
                new SimpleStringProperty(cell.getValue().getTitulo()));
        colProveedor.setCellValueFactory(cell ->
                new SimpleStringProperty(cell.getValue().getProveedor().getNombre()));
        colEstado.setCellValueFactory(cell ->
                new SimpleStringProperty(cell.getValue().getEstado().getEtiqueta()));
        colPrecio.setCellValueFactory(cell ->
                new ReadOnlyObjectWrapper<>(cell.getValue().getPrecioVenta()));
        colSeccion.setCellValueFactory(cell ->
                new SimpleStringProperty(cell.getValue().getSeccion()));

        // Búsqueda en tiempo real
        filtrados = new FilteredList<>(articulos, articulo -> true);
        tablaArticulos.setItems(filtrados);
        txtBuscar.textProperty().addListener((obs, anterior, nuevo) -> {
            String texto = nuevo == null ? "" : nuevo.trim().toLowerCase();
            filtrados.setPredicate(articulo -> {
                if (texto.isEmpty()) {
                    return true;
                }
                return articulo.getCodigo().toLowerCase().contains(texto)
                        || articulo.getTitulo().toLowerCase().contains(texto)
                        || articulo.getProveedor().getNombre().toLowerCase().contains(texto)
                        || articulo.getProveedor().getRut().toLowerCase().contains(texto);
            });
        });

        cmbTipo.valueProperty().addListener((obs, anterior, nuevo) -> actualizarCamposTipo());
        tablaArticulos.getSelectionModel().selectedItemProperty().addListener(
                (obs, anterior, seleccionado) -> cargarFormulario(seleccionado));

        cargarProveedores();
        cargarArticulos();
        prepararFormularioNuevo();
    }



    private void cargarArticulos() {
        try {
            articulos.setAll(repository.listarArticulos());
        } catch (Exception e) {
            mostrarMensaje("Error al cargar los artículos: " + e.getMessage());
        }
    }

    private void cargarProveedores() {
        try {
            cmbProveedor.setItems(FXCollections.observableArrayList(
                    repository.listarProveedores()));
        } catch (Exception e) {
            mostrarMensaje("Error al cargar los proveedores: " + e.getMessage());
        }
    }


    private void actualizarCamposTipo() {
        boolean esComic = "Cómic".equals(cmbTipo.getValue());
        boolean esPelicula = "Película".equals(cmbTipo.getValue());

        txtPaginas.setDisable(!esComic);
        cmbFormatoComic.setDisable(!esComic);
        txtDuracion.setDisable(!esPelicula);
        cmbFormatoPelicula.setDisable(!esPelicula);

        if (!esComic) {
            txtPaginas.clear();
            cmbFormatoComic.setValue(null);
        }
        if (!esPelicula) {
            txtDuracion.clear();
            cmbFormatoPelicula.setValue(null);
        }
    }

    // Artículo nuevo: código y tipo editables, estado fijo en Encargado
    private void prepararFormularioNuevo() {
        cmbTipo.setDisable(false);
        txtCodigo.setDisable(false);
        cmbEstado.setValue(EstadoArticulo.ENCARGADO);
        cmbEstado.setDisable(true);
        actualizarCamposTipo();
    }

    private void cargarFormulario(Articulo articulo) {
        if (articulo == null) {
            return;
        }

        // Al editar, el código y el tipo no se pueden modificar
        cmbTipo.setValue(articulo.getTipo());
        cmbTipo.setDisable(true);
        txtCodigo.setText(articulo.getCodigo());
        txtCodigo.setDisable(true);
        txtTitulo.setText(articulo.getTitulo());
        txtAnio.setText(String.valueOf(articulo.getAnio()));
        cmbEstado.setValue(articulo.getEstado());
        cmbEstado.setDisable(false);

        for (Proveedor proveedor : cmbProveedor.getItems()) {
            if (proveedor.getId() == articulo.getProveedor().getId()) {
                cmbProveedor.setValue(proveedor);
            }
        }

        if (articulo instanceof Comic comic) {
            txtPaginas.setText(String.valueOf(comic.getPaginas()));
            cmbFormatoComic.setValue(comic.getFormato());
        } else if (articulo instanceof Pelicula pelicula) {
            txtDuracion.setText(String.valueOf(pelicula.getDuracion()));
            cmbFormatoPelicula.setValue(pelicula.getFormato());
        }
        mostrarMensaje("");
    }

    private Articulo crearArticuloDesdeFormulario() {
        String tipo = cmbTipo.getValue();
        if (tipo == null) {
            throw new IllegalArgumentException("Seleccione el tipo de artículo.");
        }
        if (cmbEstado.getValue() == null) {
            throw new IllegalArgumentException("Debe seleccionar un estado.");
        }

        String codigo = txtCodigo.getText();
        String titulo = txtTitulo.getText();
        Proveedor proveedor = cmbProveedor.getValue();

        int anio;
        try {
            anio = Integer.parseInt(txtAnio.getText().trim());
        } catch (Exception e) {
            throw new IllegalArgumentException("El año debe ser un número entero.");
        }

        Articulo articulo;
        if (tipo.equals("Cómic")) {
            int paginas;
            try {
                paginas = Integer.parseInt(txtPaginas.getText().trim());
            } catch (Exception e) {
                throw new IllegalArgumentException("Las páginas deben ser un número entero.");
            }
            articulo = new Comic(codigo, titulo, anio, proveedor,
                    paginas, cmbFormatoComic.getValue());
        } else {
            int duracion;
            try {
                duracion = Integer.parseInt(txtDuracion.getText().trim());
            } catch (Exception e) {
                throw new IllegalArgumentException("La duración debe ser un número entero.");
            }
            articulo = new Pelicula(codigo, titulo, anio, proveedor,
                    duracion, cmbFormatoPelicula.getValue());
        }

        articulo.setEstado(cmbEstado.getValue());
        return articulo;
    }



    @FXML
    private void handleRegistrar() {
        if (tablaArticulos.getSelectionModel().getSelectedItem() != null) {
            mostrarMensaje("Presione Limpiar para registrar un artículo nuevo.");
            return;
        }

        try {
            Articulo nuevo = crearArticuloDesdeFormulario();
            repository.registrarArticulo(nuevo);
            cargarArticulos();
            handleLimpiar();
            mostrarMensaje("Artículo registrado correctamente.");
        } catch (IllegalArgumentException e) {
            mostrarMensaje(e.getMessage());
        } catch (Exception e) {
            mostrarMensaje("Error al registrar: " + e.getMessage());
        }
    }

    @FXML
    private void handleEditar() {
        Articulo seleccionado = tablaArticulos.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarMensaje("Seleccione un artículo de la tabla para editar.");
            return;
        }

        try {
            Articulo editado = crearArticuloDesdeFormulario();
            repository.actualizarArticulo(editado);
            cargarArticulos();
            handleLimpiar();
            mostrarMensaje("Artículo actualizado correctamente.");
        } catch (IllegalArgumentException e) {
            mostrarMensaje(e.getMessage());
        } catch (Exception e) {
            mostrarMensaje("Error al editar: " + e.getMessage());
        }
    }

    @FXML
    private void handleEliminar() {
        Articulo seleccionado = tablaArticulos.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarMensaje("Seleccione un artículo de la tabla para eliminar.");
            return;
        }

        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacion.setTitle("Confirmar eliminación");
        confirmacion.setHeaderText("¿Eliminar el artículo seleccionado?");
        confirmacion.setContentText(seleccionado.getCodigo() + " - " + seleccionado.getTitulo());

        ButtonType respuesta = confirmacion.showAndWait().orElse(ButtonType.CANCEL);
        if (respuesta != ButtonType.OK) {
            return;
        }

        try {
            repository.eliminarArticulo(seleccionado.getCodigo());
            cargarArticulos();
            handleLimpiar();
            mostrarMensaje("Artículo eliminado correctamente.");
        } catch (Exception e) {
            mostrarMensaje("Error al eliminar: " + e.getMessage());
        }
    }

    @FXML
    private void handleLimpiar() {
        tablaArticulos.getSelectionModel().clearSelection();
        cmbTipo.setValue(null);
        txtCodigo.clear();
        txtTitulo.clear();
        txtAnio.clear();
        cmbProveedor.setValue(null);
        txtPaginas.clear();
        cmbFormatoComic.setValue(null);
        txtDuracion.clear();
        cmbFormatoPelicula.setValue(null);
        prepararFormularioNuevo();
        mostrarMensaje("");
    }


    @FXML
    private void handleRegistrarProveedor() {
        try {
            Proveedor proveedor = new Proveedor(
                    txtRut.getText(),
                    txtNombre.getText(),
                    txtTelefono.getText(),
                    txtCorreo.getText());

            repository.registrarProveedor(proveedor);

            cmbProveedor.getItems().add(proveedor);
            cmbProveedor.setValue(proveedor);
            txtRut.clear();
            txtNombre.clear();
            txtTelefono.clear();
            txtCorreo.clear();
            mostrarMensaje("Proveedor registrado y seleccionado.");
        } catch (IllegalArgumentException e) {
            mostrarMensaje(e.getMessage());
        } catch (Exception e) {
            mostrarMensaje("Error al registrar proveedor: " + e.getMessage());
        }
    }

    private void mostrarMensaje(String mensaje) {
        lblMensaje.setText(mensaje);
    }
}
