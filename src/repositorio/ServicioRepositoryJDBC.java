// Autor: Rodriguez Alvarado Andersson Eduardo
package repositorio;

import conexion.ConexionBD;
import modelo.Consulta;
import modelo.Pagina;
import modelo.Servicio;
import java.sql.*;
import java.util.*;

public class ServicioRepositoryJDBC implements ServicioRepository {
    private Servicio mapear(ResultSet r) throws SQLException {
        Servicio entidad = new Servicio();
        entidad.setIdServicio(r.getInt("id_servicio"));
        entidad.setCodigo(r.getString("codigo"));
        entidad.setNombre(r.getString("nombre"));
        entidad.setDescripcion(r.getString("descripcion"));
        entidad.setCategoria(r.getString("categoria"));
        entidad.setUnidadMedida(r.getString("unidad_medida"));
        entidad.setPrecio(r.getBigDecimal("precio"));
        entidad.setDuracionEstimada(r.getString("duracion_estimada"));
        entidad.setEstado(r.getString("estado"));
        AuditoriaJDBC.mapear(r, entidad);
        return entidad;
    }

    private static final Map<String, String> COLUMNAS = Paginador.columnas(
        "codigo", "codigo", "nombre", "nombre", "categoria", "categoria",
        "precio", "precio", "duracion", "duracion_estimada", "estado", "estado",
        "creacion", "fecha_creacion", "modificacion", "fecha_modificacion"
    );
    private static final Map<String, String> COLUMNAS_CATALOGO = Paginador.columnas(
        "codigo", "codigo", "nombre", "nombre", "categoria", "categoria"
    );

    @Override public Pagina<Servicio> buscar(Consulta consulta) throws SQLException {
        return new Paginador("SELECT * FROM servicios", COLUMNAS, "id_servicio", "id_servicio")
            .general("codigo", "nombre", "categoria").buscar(consulta, this::mapear);
    }

    @Override public Pagina<Servicio> buscarActivos(Consulta consulta) throws SQLException {
        return new Paginador("SELECT * FROM servicios", COLUMNAS_CATALOGO, "nombre", "id_servicio")
            .general("nombre", "categoria", "codigo").fijo("estado='ACTIVO'").buscar(consulta, this::mapear);
    }

    @Override public List<Servicio> listar() throws SQLException { return listar(""); }

    @Override public List<Servicio> listar(String busqueda) throws SQLException {
        List<Servicio> lista = new ArrayList<>();
        try (Connection c = ConexionBD.getInstancia().getConexion();
             PreparedStatement p = c.prepareStatement("SELECT * FROM servicios WHERE codigo LIKE ? OR nombre LIKE ? OR categoria LIKE ? ORDER BY id_servicio")) {
            for (int i = 1; i <= 3; i++) p.setString(i, "%" + busqueda + "%");
            try (ResultSet r = p.executeQuery()) { while (r.next()) lista.add(mapear(r)); }
        }
        return lista;
    }

    @Override public List<Servicio> listarActivos(String busqueda) throws SQLException {
        List<Servicio> lista = new ArrayList<>();
        try (Connection c = ConexionBD.getInstancia().getConexion();
             PreparedStatement p = c.prepareStatement("SELECT * FROM servicios WHERE estado='ACTIVO' AND (nombre LIKE ? OR categoria LIKE ? OR codigo LIKE ?) ORDER BY nombre")) {
            for (int i = 1; i <= 3; i++) p.setString(i, "%" + busqueda + "%");
            try (ResultSet r = p.executeQuery()) { while (r.next()) lista.add(mapear(r)); }
        }
        return lista;
    }

    @Override public Servicio buscarPorId(Integer id) throws SQLException {
        try (Connection c = ConexionBD.getInstancia().getConexion();
             PreparedStatement p = c.prepareStatement("SELECT * FROM servicios WHERE id_servicio=?")) {
            p.setInt(1, id);
            try (ResultSet r = p.executeQuery()) { return r.next() ? mapear(r) : null; }
        }
    }

    private void parametros(PreparedStatement p, Servicio entidad) throws SQLException {
        p.setString(1, entidad.getCodigo());
        p.setString(2, entidad.getNombre());
        p.setString(3, entidad.getDescripcion());
        p.setString(4, entidad.getCategoria());
        p.setString(5, entidad.getUnidadMedida());
        p.setBigDecimal(6, entidad.getPrecio());
        p.setString(7, entidad.getDuracionEstimada() == null ? "" : entidad.getDuracionEstimada());
        p.setString(8, entidad.getEstado());
    }

    @Override public void guardar(Servicio entidad) throws SQLException {
        try (Connection c = ConexionBD.getInstancia().getConexion();
             PreparedStatement p = c.prepareStatement("INSERT INTO servicios(codigo,nombre,descripcion,categoria,unidad_medida,precio,duracion_estimada,estado,usuario_creacion) VALUES(?,?,?,?,?,?,?,?,?)", Statement.RETURN_GENERATED_KEYS)) {
            parametros(p, entidad);
            p.setString(9, AuditoriaJDBC.usuario(entidad.getUsuarioCreacion()));
            p.executeUpdate();
            try (ResultSet r = p.getGeneratedKeys()) { if (r.next()) entidad.setIdServicio(r.getInt(1)); }
        }
    }

    @Override public void actualizar(Servicio entidad) throws SQLException {
        try (Connection c = ConexionBD.getInstancia().getConexion();
             PreparedStatement p = c.prepareStatement("UPDATE servicios SET codigo=?,nombre=?,descripcion=?,categoria=?,unidad_medida=?,precio=?,duracion_estimada=?,estado=?,fecha_modificacion=CURRENT_TIMESTAMP,usuario_modificacion=? WHERE id_servicio=?")) {
            parametros(p, entidad);
            p.setString(9, AuditoriaJDBC.usuario(entidad.getUsuarioModificacion()));
            p.setInt(10, entidad.getIdServicio());
            if (p.executeUpdate() == 0) throw new IllegalArgumentException("El registro ya no existe.");
        }
    }

    @Override public void eliminar(Integer id) throws SQLException {
        try (Connection c = ConexionBD.getInstancia().getConexion();
             PreparedStatement p = c.prepareStatement("DELETE FROM servicios WHERE id_servicio=?")) {
            p.setInt(1, id);
            p.executeUpdate();
        }
    }
}
