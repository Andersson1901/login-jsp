// Autor: Rodriguez Alvarado Andersson Eduardo
package controlador;

import modelo.Consulta;
import modelo.Servicio;
import repositorio.Repositorios;
import repositorio.ServicioRepository;
import util.Paginacion;
import util.Web;
import java.io.IOException;
import java.sql.SQLException;
import javax.servlet.*;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;

@WebServlet("/servicios")
public class ServicioServlet extends HttpServlet {
    private final ServicioRepository repositorio = Repositorios.servicios();

    @Override protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        try {
            String accion = Web.texto(request, "accion", 20);
            if ("nuevo".equals(accion) || "editar".equals(accion)) {
                Servicio entidad = "nuevo".equals(accion) ? new Servicio() : repositorio.buscarPorId(Web.id(request, "id"));
                if (entidad == null) throw new IllegalArgumentException("El registro no existe.");
                request.setAttribute("registro", entidad);
                request.getRequestDispatcher("/WEB-INF/vistas/servicios_formulario.jsp").forward(request, response);
            } else {
                Consulta consulta = Paginacion.consulta(request, "");
                request.setAttribute("q", consulta.getBusqueda());
                Paginacion.listar(request, consulta, repositorio::buscar);
                request.getRequestDispatcher("/WEB-INF/vistas/servicios.jsp").forward(request, response);
            }
        } catch (SQLException e) {
            log("Error al consultar servicios", e);
            request.setAttribute("error", "No se pudo cargar la información.");
            request.getRequestDispatcher("/WEB-INF/vistas/servicios.jsp").forward(request, response);
        } catch (IllegalArgumentException e) {
            Web.mensaje(request, e.getMessage());
            response.sendRedirect(request.getContextPath() + "/servicios");
        }
    }

    @Override protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        try {
            String accion = Web.requerido(request, "accion", 20);
            if ("eliminar".equals(accion)) {
                repositorio.eliminar(Web.id(request, "id"));
            } else if ("guardar".equals(accion)) {
                Servicio entidad = new Servicio();
                String id = Web.texto(request, "id", 10);
                entidad.setIdServicio(id.isEmpty() ? 0 : Web.id(request, "id"));
                entidad.setCodigo(Web.requerido(request, "codigo", 30));
                entidad.setNombre(Web.requerido(request, "nombre", 150));
                entidad.setDescripcion(Web.requerido(request, "descripcion", 500));
                entidad.setCategoria(Web.requerido(request, "categoria", 80));
                entidad.setUnidadMedida(Web.requerido(request, "unidadMedida", 20));
                entidad.setPrecio(Web.decimal(request, "precio", 2));
                entidad.setDuracionEstimada(Web.texto(request, "duracionEstimada", 50));
                entidad.setEstado(Web.opcion(Web.requerido(request, "estado", 20), "ACTIVO", "INACTIVO"));
                String usuario = Web.usuarioSesion(request);
                if (entidad.getIdServicio() == 0) {
                    entidad.setUsuarioCreacion(usuario);
                    repositorio.guardar(entidad);
                } else {
                    entidad.setUsuarioModificacion(usuario);
                    repositorio.actualizar(entidad);
                }
            } else {
                throw new IllegalArgumentException("Acción no válida.");
            }
            Web.mensaje(request, "Operación realizada correctamente.");
        } catch (IllegalArgumentException e) {
            Web.mensaje(request, e.getMessage());
        } catch (SQLException e) {
            log("Error al modificar servicios", e);
            Web.mensaje(request, e.getErrorCode() == 1062
                ? "El identificador único ya está registrado."
                : "No se pudo guardar o eliminar. Si el servicio tiene movimientos, cámbialo a INACTIVO.");
        }
        response.sendRedirect(request.getContextPath() + "/servicios");
    }
}
