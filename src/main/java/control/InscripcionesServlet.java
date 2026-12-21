package control;

import java.io.IOException;

import filtro.ControlAccesoFilter;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import modelo.InscripcionService;
import modelo.ServicioException;
import vo.OfertaVO;
import vo.UsuarioVO;

/**
 * Pantalla P6: «Mis inscripciones» del estudiante, e inscribirse o cancelar.
 *
 * <ul>
 *   <li>GET: muestra la lista de inscripciones.</li>
 *   <li>POST con {@code accion=inscribir}: se inscribe en la oferta {@code idOferta}
 *       (botón «Inscribirme» del detalle, P5).</li>
 *   <li>POST con {@code accion=cancelar}: cancela la inscripción en {@code idOferta}.</li>
 * </ul>
 *
 * <p>Está bajo {@code /estudiante/}, así que el filtro solo deja pasar a estudiantes.
 * Tras cada POST se redirige (patrón PRG) y el mensaje se guarda en la sesión para
 * mostrarlo una sola vez en la página siguiente.</p>
 */
@WebServlet("/estudiante/inscripciones")
public class InscripcionesServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private final transient InscripcionService inscripcionService = new InscripcionService();

    /** Crea el Servlet. Lo instancia Tomcat al desplegar la aplicación. */
    public InscripcionesServlet() {
    }

    /**
     * Muestra las inscripciones del estudiante.
     *
     * @param req  petición
     * @param resp respuesta
     * @throws ServletException si falla el JSP
     * @throws IOException      si falla la respuesta
     */
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        UsuarioVO estudiante = (UsuarioVO) req.getSession().getAttribute(ControlAccesoFilter.USUARIO);
        try {
            req.setAttribute("inscripciones", inscripcionService.misInscripciones(estudiante));
        } catch (ServicioException e) {
            req.setAttribute("error", e.getMessage());
            log("Error al listar inscripciones", e);
        }
        req.getRequestDispatcher("/WEB-INF/jsp/mis-inscripciones.jsp").forward(req, resp);
    }

    /**
     * Inscribe o cancela según el parámetro {@code accion}.
     *
     * @param req  petición con {@code accion} e {@code idOferta}
     * @param resp respuesta
     * @throws IOException si falla la respuesta
     */
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        HttpSession sesion = req.getSession();
        UsuarioVO estudiante = (UsuarioVO) sesion.getAttribute(ControlAccesoFilter.USUARIO);
        Integer idOferta = Parametros.entero(req.getParameter("idOferta"));
        String accion = req.getParameter("accion");
        if (idOferta == null) {
            resp.sendError(HttpServletResponse.SC_BAD_REQUEST);
            return;
        }

        if ("inscribir".equals(accion)) {
            try {
                OfertaVO oferta = inscripcionService.inscribir(estudiante, idOferta);
                sesion.setAttribute(ControlAccesoFilter.AVISO, "Inscripción realizada. Te has inscrito en «" + oferta.getTitulo() + "».");
                resp.sendRedirect(req.getContextPath() + "/estudiante/inscripciones");
            } catch (ServicioException e) {
                // Se vuelve al detalle de la oferta con el motivo
                sesion.setAttribute(ControlAccesoFilter.AVISO_ERROR, e.getMessage());
                resp.sendRedirect(req.getContextPath() + "/oferta?id=" + idOferta);
            }
        } else if ("cancelar".equals(accion)) {
            try {
                inscripcionService.cancelar(estudiante, idOferta);
                sesion.setAttribute(ControlAccesoFilter.AVISO, "Inscripción cancelada.");
            } catch (ServicioException e) {
                sesion.setAttribute(ControlAccesoFilter.AVISO_ERROR, e.getMessage());
            }
            resp.sendRedirect(req.getContextPath() + "/estudiante/inscripciones");
        } else {
            resp.sendError(HttpServletResponse.SC_BAD_REQUEST);
        }
    }
}
