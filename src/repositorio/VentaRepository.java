// Autor: Rodriguez Alvarado Andersson Eduardo
package repositorio;
import modelo.Consulta;
import modelo.Pagina;
import modelo.Venta;
import java.sql.SQLException;
public interface VentaRepository extends Repository<Venta, Integer> {
    int crearDesdeSolped(Integer idSolped, Integer idUsuario) throws SQLException;
    default int crearDesdeSolped(Integer idSolped, Integer idUsuario, String usuarioCreacion) throws SQLException { return crearDesdeSolped(idSolped, idUsuario); }
    void anular(Integer id) throws SQLException;
    default void anular(Integer id, String usuarioModificacion) throws SQLException { anular(id); }
    Pagina<Venta> buscar(Consulta consulta) throws SQLException;
}
