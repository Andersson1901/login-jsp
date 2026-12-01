// Autor: Rodriguez Alvarado Andersson Eduardo
package modelo;
import java.math.BigDecimal;

// Vendedor con mayor importe de ventas emitidas en un periodo.
public class MejorVendedor {
    private final int idUsuario;
    private final String nombre;
    private final int ventas;
    private final BigDecimal importe;
    public MejorVendedor(int idUsuario,String nombre,int ventas,BigDecimal importe) { this.idUsuario=idUsuario; this.nombre=nombre; this.ventas=ventas; this.importe=importe; }
    public int getIdUsuario() { return idUsuario; }
    public String getNombre() { return nombre; }
    public int getVentas() { return ventas; }
    public BigDecimal getImporte() { return importe; }
}
