package cl.duoc.vinetacine.dao;

import cl.duoc.vinetacine.modelo.Articulo;

import java.sql.SQLException;
import java.util.List;

public interface IArticuloDAO {

    void insertar(Articulo articulo) throws SQLException;

    void actualizar(Articulo articulo) throws SQLException;

    void eliminar(String codigo) throws SQLException;

    List<Articulo> listar() throws SQLException;

    Articulo buscarPorCodigo(String codigo) throws SQLException;

    int contarPorProveedor(int idProveedor) throws SQLException;

    int contarNoVendidosPorTipo(String tipo) throws SQLException;
}
