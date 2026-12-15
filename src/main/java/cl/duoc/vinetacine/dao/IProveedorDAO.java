package cl.duoc.vinetacine.dao;

import cl.duoc.vinetacine.modelo.Proveedor;

import java.sql.SQLException;
import java.util.List;

public interface IProveedorDAO {

    void insertar(Proveedor proveedor) throws SQLException;

    void actualizar(Proveedor proveedor) throws SQLException;

    void eliminar(int id) throws SQLException;

    List<Proveedor> listar() throws SQLException;

    Proveedor buscarPorId(int id) throws SQLException;

    Proveedor buscarPorRut(String rut) throws SQLException;

    int contarArticulos(int idProveedor) throws SQLException;
}
