package cl.duoc.vinetacine.dao;

import cl.duoc.vinetacine.config.Conexion;
import cl.duoc.vinetacine.modelo.*;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ArticuloDAO implements IArticuloDAO {

    private static final String SELECT_BASE =
            "SELECT a.codigo, a.titulo, a.anio, a.estado, a.tipo, a.proveedor_id, "
            + "a.paginas, a.formato_comic, a.duracion, a.formato_pelicula, "
            + "p.rut, p.nombre AS proveedor_nombre, p.telefono, p.correo "
            + "FROM articulo a "
            + "JOIN proveedor p ON p.id = a.proveedor_id ";

    @Override
    public void insertar(Articulo articulo) throws SQLException {
        String sql = "INSERT INTO articulo "
                + "(codigo, titulo, anio, estado, tipo, proveedor_id, "
                + "paginas, formato_comic, duracion, formato_pelicula) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conexion = Conexion.conectar();
             PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setString(1, articulo.getCodigo());
            ps.setString(2, articulo.getTitulo());
            ps.setInt(3, articulo.getAnio());
            ps.setString(4, articulo.getEstado().name());

            if (articulo instanceof Comic comic) {
                ps.setString(5, "COMIC");
                ps.setInt(6, comic.getProveedor().getId());
                ps.setInt(7, comic.getPaginas());
                ps.setString(8, comic.getFormato().name());
                ps.setNull(9, Types.INTEGER);
                ps.setNull(10, Types.VARCHAR);
            } else if (articulo instanceof Pelicula pelicula) {
                ps.setString(5, "PELICULA");
                ps.setInt(6, pelicula.getProveedor().getId());
                ps.setNull(7, Types.INTEGER);
                ps.setNull(8, Types.VARCHAR);
                ps.setInt(9, pelicula.getDuracion());
                ps.setString(10, pelicula.getFormato().name());
            } else {
                throw new IllegalArgumentException("Tipo de artículo no soportado.");
            }

            ps.executeUpdate();
        }
    }

    @Override
    public void actualizar(Articulo articulo) throws SQLException {
        String sql = "UPDATE articulo SET titulo = ?, anio = ?, estado = ?, "
                + "proveedor_id = ?, paginas = ?, formato_comic = ?, "
                + "duracion = ?, formato_pelicula = ? WHERE codigo = ?";

        try (Connection conexion = Conexion.conectar();
             PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setString(1, articulo.getTitulo());
            ps.setInt(2, articulo.getAnio());
            ps.setString(3, articulo.getEstado().name());

            if (articulo instanceof Comic comic) {
                ps.setInt(4, comic.getProveedor().getId());
                ps.setInt(5, comic.getPaginas());
                ps.setString(6, comic.getFormato().name());
                ps.setNull(7, Types.INTEGER);
                ps.setNull(8, Types.VARCHAR);
            } else if (articulo instanceof Pelicula pelicula) {
                ps.setInt(4, pelicula.getProveedor().getId());
                ps.setNull(5, Types.INTEGER);
                ps.setNull(6, Types.VARCHAR);
                ps.setInt(7, pelicula.getDuracion());
                ps.setString(8, pelicula.getFormato().name());
            } else {
                throw new IllegalArgumentException("Tipo de artículo no soportado.");
            }

            ps.setString(9, articulo.getCodigo());
            ps.executeUpdate();
        }
    }

    @Override
    public void eliminar(String codigo) throws SQLException {
        String sql = "DELETE FROM articulo WHERE codigo = ?";

        try (Connection conexion = Conexion.conectar();
             PreparedStatement ps = conexion.prepareStatement(sql)) {
            ps.setString(1, codigo);
            ps.executeUpdate();
        }
    }

    @Override
    public List<Articulo> listar() throws SQLException {
        List<Articulo> articulos = new ArrayList<>();
        String sql = SELECT_BASE + "ORDER BY a.codigo";

        try (Connection conexion = Conexion.conectar();
             PreparedStatement ps = conexion.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                articulos.add(mapear(rs));
            }
        }
        return articulos;
    }

    @Override
    public Articulo buscarPorCodigo(String codigo) throws SQLException {
        String sql = SELECT_BASE + "WHERE a.codigo = ?";

        try (Connection conexion = Conexion.conectar();
             PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setString(1, codigo);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapear(rs) : null;
            }
        }
    }

    @Override
    public int contarPorProveedor(int idProveedor) throws SQLException {
        String sql = "SELECT COUNT(*) FROM articulo WHERE proveedor_id = ?";

        try (Connection conexion = Conexion.conectar();
             PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setInt(1, idProveedor);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    @Override
    public int contarNoVendidosPorTipo(String tipo) throws SQLException {
        String sql = "SELECT COUNT(*) FROM articulo "
                + "WHERE tipo = ? AND estado <> 'VENDIDO'";

        try (Connection conexion = Conexion.conectar();
             PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setString(1, tipo);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    private Articulo mapear(ResultSet rs) throws SQLException {
        Proveedor proveedor = new Proveedor(
                rs.getInt("proveedor_id"),
                rs.getString("rut"),
                rs.getString("proveedor_nombre"),
                rs.getString("telefono"),
                rs.getString("correo")
        );

        String tipo = rs.getString("tipo");
        Articulo articulo;

        if ("COMIC".equals(tipo)) {
            articulo = new Comic(
                    rs.getString("codigo"),
                    rs.getString("titulo"),
                    rs.getInt("anio"),
                    proveedor,
                    rs.getInt("paginas"),
                    FormatoComic.valueOf(rs.getString("formato_comic"))
            );
        } else {
            articulo = new Pelicula(
                    rs.getString("codigo"),
                    rs.getString("titulo"),
                    rs.getInt("anio"),
                    proveedor,
                    rs.getInt("duracion"),
                    FormatoPelicula.valueOf(rs.getString("formato_pelicula"))
            );
        }

        articulo.setEstado(EstadoArticulo.valueOf(rs.getString("estado")));
        return articulo;
    }
}
