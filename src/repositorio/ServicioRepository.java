// Autor: Rodriguez Alvarado Andersson Eduardo
package repositorio;

import modelo.Consulta;
import modelo.Pagina;
import modelo.Servicio;
import java.sql.SQLException;
import java.util.List;

public interface ServicioRepository extends Repository<Servicio, Integer> {
    List<Servicio> listar(String busqueda) throws SQLException;
    List<Servicio> listarActivos(String busqueda) throws SQLException;
    Pagina<Servicio> buscar(Consulta consulta) throws SQLException;
    Pagina<Servicio> buscarActivos(Consulta consulta) throws SQLException;
}
