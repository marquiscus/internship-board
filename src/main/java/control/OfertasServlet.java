package control;

import java.io.IOException;
import java.util.List;
import java.util.Map;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import filtro.ControlAccesoFilter;
import modelo.CompatibilidadService;
import modelo.OfertaService;
import modelo.ServicioException;
import vo.CompatibilidadVO;
import vo.FiltroOfertasVO;
import vo.OfertaVO;
import vo.UsuarioVO;

/**
 * Pantalla P4: listado de ofertas vigentes, con filtros, búsqueda por texto y orden.
 *
 * <p>El formulario de filtros usa GET: así la búsqueda queda en la URL y se puede
 * guardar o compartir, y no modifica datos (no necesita token CSRF).</p>
 */
@WebServlet("/ofertas")
public class OfertasServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private final transient OfertaService ofertaService = new OfertaService();
    private final transient CompatibilidadService compatibilidadService = new CompatibilidadService();

    /** Crea el Servlet. Lo instancia Tomcat al desplegar la aplicación. */
    public OfertasServlet() {
    }

    /**
     * Muestra el listado de ofertas filtrado según los parámetros de la petición.
     *
     * @param req  petición con los filtros (todos opcionales): {@code q}, {@code tipo},
     *             {@code titulacion}, {@code tecnologia}, {@code modalidad}, {@code zona},
     *             {@code remuneradas}, {@code orden} (recientes, remuneracion, cercania y, para
     *             estudiantes, compatibilidad)
     * @param resp respuesta
     * @throws ServletException si falla el JSP
     * @throws IOException      si falla la escritura de la respuesta
     */
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        FiltroOfertasVO filtro = new FiltroOfertasVO();
        filtro.setTexto(Parametros.texto(req.getParameter("q")));
        filtro.setIdTipo(Parametros.entero(req.getParameter("tipo")));
        filtro.setIdTitulacion(Parametros.entero(req.getParameter("titulacion")));
        filtro.setIdTecnologia(Parametros.entero(req.getParameter("tecnologia")));
        String modalidad = req.getParameter("modalidad");
        if (modalidad != null && List.of("presencial", "hibrida", "remoto").contains(modalidad)) {
            filtro.setModalidad(modalidad);
        }
        filtro.setIdZona(Parametros.entero(req.getParameter("zona")));
        filtro.setSoloRemuneradas(req.getParameter("remuneradas") != null);
        UsuarioVO usuario = (UsuarioVO) req.getSession().getAttribute(ControlAccesoFilter.USUARIO);
        boolean esEstudiante = usuario != null && UsuarioVO.ESTUDIANTE.equals(usuario.getRol());
        String orden = req.getParameter("orden");
        if (List.of(FiltroOfertasVO.ORDEN_REMUNERACION, FiltroOfertasVO.ORDEN_CERCANIA).contains(String.valueOf(orden))
                || (esEstudiante && FiltroOfertasVO.ORDEN_COMPATIBILIDAD.equals(orden))) {
            filtro.setOrden(orden);
        }

        try {
            List<OfertaVO> ofertas = ofertaService.listarVigentes(filtro);
            if (esEstudiante) {
                // Información generada para el estudiante: cuánto encaja con cada oferta
                Map<Integer, CompatibilidadVO> compatibilidad = compatibilidadService.paraEstudiante(usuario);
                if (FiltroOfertasVO.ORDEN_COMPATIBILIDAD.equals(filtro.getOrden())) {
                    CompatibilidadService.ordenar(ofertas, compatibilidad);
                }
                req.setAttribute("compatibilidad", compatibilidad);
            }
            req.setAttribute("ofertas", ofertas);
            req.setAttribute("tipos", ofertaService.tiposOferta());
            req.setAttribute("titulaciones", ofertaService.titulaciones());
            req.setAttribute("tecnologias", ofertaService.tecnologias());
            req.setAttribute("zonas", ofertaService.zonas());
        } catch (ServicioException e) {
            req.setAttribute("error", e.getMessage());
            log("Error al listar ofertas", e);
        }
        req.setAttribute("filtro", filtro);
        req.getRequestDispatcher("/WEB-INF/jsp/ofertas.jsp").forward(req, resp);
    }
}
