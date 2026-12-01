// Autor: Rodriguez Alvarado Andersson Eduardo
package repositorio;

import conexion.ConexionBD;
import modelo.Consulta;
import modelo.Insumo;
import modelo.Pagina;
import java.sql.*;
import java.util.*;

public class InsumoRepositoryJDBC implements InsumoRepository {
    private Insumo mapear(ResultSet r) throws SQLException {
        Insumo entidad = new Insumo();
        entidad.setIdInsumo(r.getInt("id_insumo"));
        entidad.setCodigo(r.getString("codigo"));
        entidad.setNombre(r.getString("nombre"));
        entidad.setDescripcion(r.getString("descripcion"));
        entidad.setCategoria(r.getString("categoria"));
        entidad.setUnidadMedida(r.getString("unidad_medida"));
        entidad.setPrecioCompra(r.getBigDecimal("precio_compra"));
        entidad.setStock(r.getBigDecimal("stock"));
        entidad.setStockMinimo(r.getBigDecimal("stock_minimo"));
        entidad.setEstado(r.getString("estado"));
        AuditoriaJDBC.mapear(r, entidad);
        return entidad;
    }

    private static final Map<String, String> COLUMNAS = Paginador.columnas(
        "codigo", "codigo", "nombre", "nombre", "categoria", "categoria",
        "precio", "precio_compra", "stock", "stock", "estado", "estado",
        "creacion", "fecha_creacion", "modificacion", "fecha_modificacion"
    );

    @Override public Pagina<Insumo> buscar(Consulta consulta) throws SQLException {
        return new Paginador("SELECT * FROM insumos", COLUMNAS, "id_insumo", "id_insumo")
            .general("codigo", "nombre", "categoria").buscar(consulta, this::mapear);
    }

    @Override public List<Insumo> listar() throws SQLException { return listar(""); }

    @Override public List<Insumo> listar(String busqueda) throws SQLException {
        List<Insumo> lista = new ArrayList<>();
        try (Connection c = ConexionBD.getInstancia().getConexion();
             PreparedStatement p = c.prepareStatement("SELECT * FROM insumos WHERE codigo LIKE ? OR nombre LIKE ? OR categoria LIKE ? ORDER BY id_insumo")) {
            for (int i = 1; i <= 3; i++) p.setString(i, "%" + busqueda + "%");
            try (ResultSet r = p.executeQuery()) { while (r.next()) lista.add(mapear(r)); }
        }
        return lista;
    }

    @Override public Insumo buscarPorId(Integer id) throws SQLException {
        try (Connection c = ConexionBD.getInstancia().getConexion();
             PreparedStatement p = c.prepareStatement("SELECT * FROM insumos WHERE id_insumo=?")) {
            p.setInt(1, id);
            try (ResultSet r = p.executeQuery()) { return r.next() ? mapear(r) : null; }
        }
    }

    private void parametros(PreparedStatement p, Insumo entidad) throws SQLException {
        p.setString(1, entidad.getCodigo());
        p.setString(2, entidad.getNombre());
        p.setString(3, entidad.getDescripcion());
        p.setString(4, entidad.getCategoria());
        p.setString(5, entidad.getUnidadMedida());
        p.setBigDecimal(6, entidad.getPrecioCompra());
        p.setBigDecimal(7, entidad.getStock());
        p.setBigDecimal(8, entidad.getStockMinimo());
        p.setString(9, entidad.getEstado());
    }

    @Override public void guardar(Insumo entidad) throws SQLException {
        try (Connection c = ConexionBD.getInstancia().getConexion();
             PreparedStatement p = c.prepareStatement("INSERT INTO insumos(codigo,nombre,descripcion,categoria,unidad_medida,precio_compra,stock,stock_minimo,estado,usuario_creacion) VALUES(?,?,?,?,?,?,?,?,?,?)", Statement.RETURN_GENERATED_KEYS)) {
            parametros(p, entidad);
            p.setString(10, AuditoriaJDBC.usuario(entidad.getUsuarioCreacion()));
            p.executeUpdate();
            try (ResultSet r = p.getGeneratedKeys()) { if (r.next()) entidad.setIdInsumo(r.getInt(1)); }
        }
    }

    @Override public void actualizar(Insumo entidad) throws SQLException {
        try (Connection c = ConexionBD.getInstancia().getConexion();
             PreparedStatement p = c.prepareStatement("UPDATE insumos SET codigo=?,nombre=?,descripcion=?,categoria=?,unidad_medida=?,precio_compra=?,stock=?,stock_minimo=?,estado=?,fecha_modificacion=CURRENT_TIMESTAMP,usuario_modificacion=? WHERE id_insumo=?")) {
            parametros(p, entidad);
            p.setString(10, AuditoriaJDBC.usuario(entidad.getUsuarioModificacion()));
            p.setInt(11, entidad.getIdInsumo());
            if (p.executeUpdate() == 0) throw new IllegalArgumentException("El registro ya no existe.");
        }
    }

    @Override public void eliminar(Integer id) throws SQLException {
        try (Connection c = ConexionBD.getInstancia().getConexion();
             PreparedStatement p = c.prepareStatement("DELETE FROM insumos WHERE id_insumo=?")) {
            p.setInt(1, id);
            p.executeUpdate();
        }
    }
}
