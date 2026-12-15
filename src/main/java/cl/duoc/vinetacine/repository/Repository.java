package cl.duoc.vinetacine.repository;

import cl.duoc.vinetacine.dao.ArticuloDAOMySQL;
import cl.duoc.vinetacine.dao.IArticuloDAO;
import cl.duoc.vinetacine.dao.IProveedorDAO;
import cl.duoc.vinetacine.dao.ProveedorDAOMySQL;
import cl.duoc.vinetacine.modelo.Articulo;
import cl.duoc.vinetacine.modelo.Comic;
import cl.duoc.vinetacine.modelo.EstadoArticulo;
import cl.duoc.vinetacine.modelo.Proveedor;

import java.sql.SQLException;
import java.util.List;

public class Repository {

    private final IArticuloDAO articuloDAO;
    private final IProveedorDAO proveedorDAO;

    public Repository() {
        this(new ArticuloDAOMySQL(), new ProveedorDAOMySQL());
    }

    public Repository(IArticuloDAO articuloDAO, IProveedorDAO proveedorDAO) {
        this.articuloDAO = articuloDAO;
        this.proveedorDAO = proveedorDAO;
    }

    public List<Articulo> listarArticulos() throws SQLException {
        return articuloDAO.listar();
    }

    public List<Proveedor> listarProveedores() throws SQLException {
        return proveedorDAO.listar();
    }

    public Articulo buscarArticulo(String codigo) throws SQLException {
        return articuloDAO.buscarPorCodigo(codigo);
    }

    public int contarArticulosProveedor(int idProveedor) throws SQLException {
        return proveedorDAO.contarArticulos(idProveedor);
    }

    public void registrarArticulo(Articulo articulo) throws SQLException {
        if (articulo == null) {
            throw new IllegalArgumentException("El artículo es obligatorio.");
        }
        if (articuloDAO.buscarPorCodigo(articulo.getCodigo()) != null) {
            throw new IllegalArgumentException(
                    "Ya existe un artículo con el código " + articulo.getCodigo() + ".");
        }
        validarProveedor(articulo.getProveedor());
        validarReglas(articulo, null);
        articuloDAO.insertar(articulo);
    }

    public void actualizarArticulo(Articulo articulo) throws SQLException {
        if (articulo == null) {
            throw new IllegalArgumentException("El artículo es obligatorio.");
        }

        Articulo actual = articuloDAO.buscarPorCodigo(articulo.getCodigo());
        if (actual == null) {
            throw new IllegalArgumentException(
                    "No existe el artículo con código " + articulo.getCodigo() + ".");
        }
        if (!actual.getTipo().equals(articulo.getTipo())) {
            throw new IllegalArgumentException(
                    "No se puede cambiar el tipo de un artículo ya registrado.");
        }

        validarProveedor(articulo.getProveedor());
        validarReglas(articulo, actual);
        articuloDAO.actualizar(articulo);
    }

    public void eliminarArticulo(String codigo) throws SQLException {
        if (codigo == null || codigo.trim().isEmpty()) {
            throw new IllegalArgumentException("Debe seleccionar un artículo para eliminar.");
        }
        articuloDAO.eliminar(codigo);
    }

    public void registrarProveedor(Proveedor proveedor) throws SQLException {
        if (proveedor == null) {
            throw new IllegalArgumentException("El proveedor es obligatorio.");
        }
        if (proveedorDAO.buscarPorRut(proveedor.getRut()) != null) {
            throw new IllegalArgumentException(
                    "Ya existe un proveedor con el RUT " + proveedor.getRut() + ".");
        }
        proveedorDAO.insertar(proveedor);
    }

    public void actualizarProveedor(Proveedor proveedor) throws SQLException {
        if (proveedor == null) {
            throw new IllegalArgumentException("El proveedor es obligatorio.");
        }

        Proveedor actual = proveedorDAO.buscarPorId(proveedor.getId());
        if (actual == null) {
            throw new IllegalArgumentException("El proveedor seleccionado no existe.");
        }

        Proveedor porRut = proveedorDAO.buscarPorRut(proveedor.getRut());
        if (porRut != null && porRut.getId() != proveedor.getId()) {
            throw new IllegalArgumentException(
                    "Ya existe otro proveedor con el RUT " + proveedor.getRut() + ".");
        }

        proveedorDAO.actualizar(proveedor);
    }

    public void eliminarProveedor(int idProveedor) throws SQLException {
        if (proveedorDAO.contarArticulos(idProveedor) > 0) {
            throw new IllegalArgumentException(
                    "No se puede eliminar un proveedor con artículos asociados.");
        }
        proveedorDAO.eliminar(idProveedor);
    }

    private void validarProveedor(Proveedor proveedor) throws SQLException {
        if (proveedor == null) {
            throw new IllegalArgumentException("Debe seleccionar un proveedor.");
        }
        if (proveedor.getId() <= 0) {
            throw new IllegalArgumentException("El proveedor no está registrado.");
        }
        if (proveedorDAO.buscarPorId(proveedor.getId()) == null) {
            throw new IllegalArgumentException("El proveedor seleccionado no existe.");
        }
    }

    private void validarReglas(Articulo articulo, Articulo actual) throws SQLException {
        int idProveedor = articulo.getProveedor().getId();


        boolean cambiaProveedor = actual == null
                || actual.getProveedor().getId() != idProveedor;
        if (cambiaProveedor && articuloDAO.contarPorProveedor(idProveedor) >= 20) {
            throw new IllegalArgumentException(
                    "El proveedor ya tiene el máximo de 20 artículos asociados.");
        }

        String tipo;
        int limite;
        String nombreTipo;
        if (articulo instanceof Comic) {
            tipo = "COMIC";
            limite = 30;
            nombreTipo = "cómics";
        } else {
            tipo = "PELICULA";
            limite = 20;
            nombreTipo = "películas";
        }

        boolean quedaNoVendido = articulo.getEstado() != EstadoArticulo.VENDIDO;
        boolean yaEraNoVendido = actual != null
                && actual.getEstado() != EstadoArticulo.VENDIDO;

        // Solo se cuenta un nuevo no vendido si antes no existía o estaba vendido
        if (quedaNoVendido && !yaEraNoVendido
                && articuloDAO.contarNoVendidosPorTipo(tipo) >= limite) {
            throw new IllegalArgumentException(
                    "Se alcanzó el máximo de " + limite + " " + nombreTipo
                            + " no vendidos.");
        }
    }
}