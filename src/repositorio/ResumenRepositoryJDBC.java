// Autor: Rodriguez Alvarado Andersson Eduardo
package repositorio;
import conexion.ConexionBD;
import java.sql.*;
import java.util.*;
public class ResumenRepositoryJDBC implements ResumenRepository {
    public Map<String, Number> obtener() throws SQLException {
        Map<String, Number> resumen=new LinkedHashMap<>();
        String sql="SELECT (SELECT COUNT(*) FROM usuarios) usuarios, (SELECT COUNT(*) FROM clientes) clientes, (SELECT COUNT(*) FROM proveedores) proveedores, (SELECT COUNT(*) FROM productos) productos, (SELECT COUNT(*) FROM servicios) servicios, (SELECT COUNT(*) FROM insumos) insumos, (SELECT COUNT(*) FROM solped WHERE estado='PENDIENTE') pedidos, (SELECT COUNT(*) FROM venta WHERE estado='EMITIDA') ventas";
        try(Connection c=ConexionBD.getInstancia().getConexion(); PreparedStatement p=c.prepareStatement(sql); ResultSet r=p.executeQuery()) {
            if(r.next()) { for(String campo:List.of("usuarios","clientes","proveedores","productos","servicios","insumos","pedidos","ventas")) resumen.put(campo,r.getInt(campo)); }
        }
        return resumen;
    }
}
