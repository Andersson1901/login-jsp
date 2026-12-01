// Autor: Rodriguez Alvarado Andersson Eduardo
package repositorio;
import modelo.Consulta;
import modelo.Pagina;
import modelo.Solped;
import java.sql.SQLException;
public interface SolpedRepository extends Repository<Solped, Integer> {
    void cambiarEstado(Integer id, String estado) throws SQLException;
    default void cambiarEstado(Integer id, String estado, String usuarioModificacion) throws SQLException { cambiarEstado(id, estado); }
    Pagina<Solped> buscar(Consulta consulta) throws SQLException;
}
