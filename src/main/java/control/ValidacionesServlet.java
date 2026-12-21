package control;

import java.io.IOException;

import filtro.ControlAccesoFilter;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import modelo.AdministracionService;
import modelo.ServicioException;
import vo.UsuarioVO;

/**
 * Pantalla P10: cuentas pendientes de validar.
 *
 * <ul>
 *   <li>GET: lista de solicitudes pendientes.</li>
 *   <li>POST con {@code accion=validar|rechazar} e {@code idUsuario}: resuelve una solicitud.</li>
 * </ul>
 *
 * <p>Está bajo {@code /admin/}: el filtro solo deja pasar a administradores.</p>
 */
@WebServlet("/admin/validaciones")
public class ValidacionesServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private final transient AdministracionService administracion = new AdministracionService();

    /** Crea el Servlet. Lo instancia Tomcat al desplegar la aplicación. */
    public ValidacionesServlet() {
    }

    /**
     * Muestra las solicitudes pendientes.
     *
     * @param req  petición
     * @param resp respuesta
     * @throws ServletException si falla el JSP
     * @throws IOException      si falla la respuesta
     */
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        try {
            req.setAttribute("pendientes", administracion.pendientes());
        } catch (ServicioException e) {
            req.setAttribute("error", e.getMessage());
            log("Error al listar las cuentas pendientes", e);
        }
        req.getRequestDispatcher("/WEB-INF/jsp/validaciones.jsp").forward(req, resp);
    }

    /**
     * Valida o rechaza una cuenta y vuelve a la lista (patrón PRG).
     *
     * @param req  petición con {@code accion}, {@code idUsuario} y {@code nombre} (para el aviso)
     * @param resp respuesta
     * @throws IOException si falla la respuesta
     */
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        HttpSession sesion = req.getSession();
        UsuarioVO admin = (UsuarioVO) sesion.getAttribute(ControlAccesoFilter.USUARIO);
        Integer idUsuario = Parametros.entero(req.getParameter("idUsuario"));
        String accion = req.getParameter("accion");
        String nombre = Parametros.texto(req.getParameter("nombre"));
        if (idUsuario == null || !("validar".equals(accion) || "rechazar".equals(accion))) {
            resp.sendError(HttpServletResponse.SC_BAD_REQUEST);
            return;
        }
        try {
            if ("validar".equals(accion)) {
                administracion.validar(admin, idUsuario);
                sesion.setAttribute(ControlAccesoFilter.AVISO, "Cuenta validada: " + (nombre == null ? "" : nombre) + ".");
            } else {
                administracion.rechazar(admin, idUsuario);
                sesion.setAttribute(ControlAccesoFilter.AVISO, "Solicitud rechazada: " + (nombre == null ? "" : nombre) + ".");
            }
        } catch (ServicioException e) {
            sesion.setAttribute(ControlAccesoFilter.AVISO_ERROR, e.getMessage());
        }
        resp.sendRedirect(req.getContextPath() + "/admin/validaciones");
    }
}
