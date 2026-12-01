// Autor: Rodriguez Alvarado Andersson Eduardo
package repositorio;

import modelo.Consulta;
import modelo.Pagina;
import modelo.Usuario;
import modelo.ResultadoAcceso;
import java.sql.SQLException;
import java.util.List;

public interface UsuarioRepository extends Repository<Usuario, Integer> {
    List<Usuario> listar(String busqueda) throws SQLException;
    Pagina<Usuario> buscar(Consulta consulta) throws SQLException;
    Usuario buscarPorUsuario(String usuario) throws SQLException;
    void desbloquear(Integer id) throws SQLException;
    default void desbloquear(Integer id, String usuarioModificacion) throws SQLException { desbloquear(id); }
    void cambiarClave(Integer id, String hash) throws SQLException;
    default void cambiarClave(Integer id, String hash, String usuarioModificacion) throws SQLException { cambiarClave(id, hash); }
    void simularRecuperacion(String correo) throws SQLException;
    ResultadoAcceso autenticar(String nombre, String clave) throws SQLException;
}
