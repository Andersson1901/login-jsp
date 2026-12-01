// Autor: Rodriguez Alvarado Andersson Eduardo
package repositorio;

import modelo.Auditable;
import java.sql.ResultSet;
import java.sql.SQLException;

final class AuditoriaJDBC {
    private AuditoriaJDBC() { }

    static void mapear(ResultSet r, Auditable entidad) throws SQLException {
        entidad.setFechaCreacion(r.getTimestamp("fecha_creacion"));
        entidad.setFechaModificacion(r.getTimestamp("fecha_modificacion"));
        entidad.setUsuarioCreacion(r.getString("usuario_creacion"));
        entidad.setUsuarioModificacion(r.getString("usuario_modificacion"));
    }

    static String usuario(String valor) {
        return valor == null || valor.isBlank() ? "SISTEMA" : valor.trim();
    }
}
