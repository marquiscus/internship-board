package control;

import java.io.IOException;

import filtro.ControlAccesoFilter;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import modelo.OfertaService;
import modelo.ServicioException;
import vo.UsuarioVO;

/**
 * Pantalla P7: panel de la empresa con sus ofertas.
 *
 * <ul>
 *   <li>GET: lista de ofertas de la empresa con su estado y número de inscritos.</li>
 *   <li>POST con {@code accion=cerrar} e {@code idOferta}: cierra la oferta.</li>
 * </ul>
 *
 * <p>Está bajo {@code /empresa/}: el filtro solo deja pasar a empresas.</p>
 */
@WebServlet("/empresa/ofertas")
public class MisOfertasServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private final transient OfertaService ofertaService = new OfertaService();

    /** Crea el Servlet. Lo instancia Tomcat al desplegar la aplicación. */
    public MisOfertasServlet() {
    }

    /**
     * Muestra las ofertas de la empresa.
     *
     * @param req  petición
     * @param resp respuesta
     * @throws ServletException si falla el JSP
     * @throws IOException      si falla la respuesta
     */
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        UsuarioVO empresa = (UsuarioVO) req.getSession().getAttribute(ControlAccesoFilter.USUARIO);
        try {
            req.setAttribute("ofertas", ofertaService.ofertasDeEmpresa(empresa));
        } catch (ServicioException e) {
            req.setAttribute("error", e.getMessage());
            log("Error al listar las ofertas de la empresa", e);
        }
        req.getRequestDispatcher("/WEB-INF/jsp/mis-ofertas.jsp").forward(req, resp);
    }

    /**
     * Cierra una oferta y vuelve al panel (patrón PRG).
     *
     * @param req  petición con {@code accion=cerrar} e {@code idOferta}
     * @param resp respuesta
     * @throws IOException si falla la respuesta
     */
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        HttpSession sesion = req.getSession();
        UsuarioVO empresa = (UsuarioVO) sesion.getAttribute(ControlAccesoFilter.USUARIO);
        Integer idOferta = Parametros.entero(req.getParameter("idOferta"));
        if (!"cerrar".equals(req.getParameter("accion")) || idOferta == null) {
            resp.sendError(HttpServletResponse.SC_BAD_REQUEST);
            return;
        }
        try {
            ofertaService.cerrar(empresa, idOferta);
            sesion.setAttribute(ControlAccesoFilter.AVISO, "Oferta cerrada. Ya no admite inscripciones.");
        } catch (ServicioException e) {
            sesion.setAttribute(ControlAccesoFilter.AVISO_ERROR, e.getMessage());
        }
        resp.sendRedirect(req.getContextPath() + "/empresa/ofertas");
    }
}
