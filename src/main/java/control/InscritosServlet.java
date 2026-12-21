package control;

import java.io.IOException;
import java.util.List;

import filtro.ControlAccesoFilter;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import modelo.CompatibilidadService;
import modelo.InscripcionService;
import modelo.ServicioException;
import vo.InscritoVO;
import vo.UsuarioVO;

/**
 * Estudiantes inscritos en una oferta de la empresa ({@code /empresa/inscritos?oferta=N}).
 *
 * <p>Se llega desde el panel «Mis ofertas» (P7). Si la oferta no existe o es de otra
 * empresa se responde 404, para no revelar qué ofertas existen.</p>
 */
@WebServlet("/empresa/inscritos")
public class InscritosServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private final transient InscripcionService inscripcionService = new InscripcionService();
    private final transient CompatibilidadService compatibilidadService = new CompatibilidadService();

    /** Crea el Servlet. Lo instancia Tomcat al desplegar la aplicación. */
    public InscritosServlet() {
    }

    /**
     * Muestra la lista de inscritos.
     *
     * @param req  petición con el parámetro {@code oferta}
     * @param resp respuesta
     * @throws ServletException si falla el JSP
     * @throws IOException      si falla la respuesta
     */
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        UsuarioVO empresa = (UsuarioVO) req.getSession().getAttribute(ControlAccesoFilter.USUARIO);
        Integer idOferta = Parametros.entero(req.getParameter("oferta"));
        if (idOferta == null) {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }
        try {
            req.setAttribute("oferta", inscripcionService.ofertaPropia(empresa, idOferta));
            List<InscritoVO> inscritos = inscripcionService.inscritos(empresa, idOferta);
            // Los más compatibles con la oferta aparecen primero
            req.setAttribute("compatibilidad", compatibilidadService.paraInscritos(idOferta, inscritos));
            req.setAttribute("inscritos", inscritos);
        } catch (ServicioException e) {
            if (e.getCause() == null) {          // no existe o no es suya
                resp.sendError(HttpServletResponse.SC_NOT_FOUND);
                return;
            }
            log("Error al listar los inscritos de la oferta " + idOferta, e);
            throw new ServletException(e);
        }
        req.getRequestDispatcher("/WEB-INF/jsp/inscritos.jsp").forward(req, resp);
    }
}
