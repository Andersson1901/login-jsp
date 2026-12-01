// Autor: Rodriguez Alvarado Andersson Eduardo
package repositorio;

import modelo.Consulta;
import modelo.Insumo;
import modelo.Pagina;
import java.sql.SQLException;
import java.util.List;

public interface InsumoRepository extends Repository<Insumo, Integer> {
    List<Insumo> listar(String busqueda) throws SQLException;
    Pagina<Insumo> buscar(Consulta consulta) throws SQLException;
}
