// Autor: Rodriguez Alvarado Andersson Eduardo
package repositorio;

// Único punto de construcción; los controladores trabajan con las interfaces.
public final class Repositorios {
    private Repositorios() { }
    public static UsuarioRepository usuarios() { return new UsuarioRepositoryJDBC(); }
    public static ClienteRepository clientes() { return new ClienteRepositoryJDBC(); }
    public static ProveedorRepository proveedores() { return new ProveedorRepositoryJDBC(); }
    public static ProductoRepository productos() { return new ProductoRepositoryJDBC(); }
    public static ServicioRepository servicios() { return new ServicioRepositoryJDBC(); }
    public static InsumoRepository insumos() { return new InsumoRepositoryJDBC(); }
    public static ResumenRepository resumen() { return new ResumenRepositoryJDBC(); }
    public static SolpedRepository solped() { return new SolpedRepositoryJDBC(); }
    public static VentaRepository ventas() { return new VentaRepositoryJDBC(); }
    public static ComprobanteRepository comprobantes() { return new ComprobanteRepositoryJDBC(); }
    public static GuiaRepository guias() { return new GuiaRepositoryJDBC(); }
    public static NotificacionRepository notificaciones() { return new NotificacionRepositoryJDBC(); }
    public static ReporteRepository reportes() { return new ReporteRepositoryJDBC(); }
}
