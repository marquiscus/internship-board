package control;

import java.io.IOException;

import filtro.ControlAccesoFilter;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import modelo.CompatibilidadService;
import modelo.InscripcionService;
import modelo.OfertaService;
import modelo.ServicioException;
import vo.OfertaVO;
import vo.UsuarioVO;

/**
 * Pantalla P5: detalle de una oferta ({@code /oferta?id=N}).
 *
 * <p>Es pública. Si quien la ve es un estudiante, se indica además si ya está inscrito
 * para que el JSP muestre el botón «Inscribirme» o el aviso correspondiente.</p>
 */
@WebServlet("/oferta")
public class DetalleOfertaServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private final transient OfertaService ofertaService = new OfertaService();
    private final transient InscripcionService inscripcionService = new InscripcionService();
    private final transient CompatibilidadService compatibilidadService = new CompatibilidadService();

    /** Crea el Servlet. Lo instancia Tomcat al desplegar la aplicación. */
    public DetalleOfertaServlet() {
    }

    /**
     * Muestra el detalle de la oferta.
     *
     * @param req  petición con el parámetro {@code id}
     * @param resp respuesta
     * @throws ServletException si falla el JSP
     * @throws IOException      si falla la respuesta
     */
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        Integer id = Parametros.entero(req.getParameter("id"));
        if (id == null) {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }
        try {
            OfertaVO oferta = ofertaService.detalle(id);
            req.setAttribute("oferta", oferta);
            req.setAttribute("abierta", OfertaService.estaAbierta(oferta));

            UsuarioVO usuario = (UsuarioVO) req.getSession().getAttribute(ControlAccesoFilter.USUARIO);
            if (usuario != null && UsuarioVO.ESTUDIANTE.equals(usuario.getRol())) {
                req.setAttribute("inscrito", inscripcionService.estaInscrito(usuario, id));
                req.setAttribute("compatibilidad", compatibilidadService.paraEstudiante(usuario).get(id));
            }
        } catch (ServicioException e) {
            if (e.getCause() == null) {          // la oferta no existe
                resp.sendError(HttpServletResponse.SC_NOT_FOUND);
                return;
            }
            log("Error al cargar la oferta " + id, e);
            throw new ServletException(e);       // se muestra la página de error 500
        }
        req.getRequestDispatcher("/WEB-INF/jsp/detalle-oferta.jsp").forward(req, resp);
    }
}
