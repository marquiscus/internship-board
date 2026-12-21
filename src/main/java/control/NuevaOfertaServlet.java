package control;

import java.io.IOException;
import java.util.HashSet;
import java.util.List;

import filtro.ControlAccesoFilter;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import modelo.OfertaService;
import modelo.ServicioException;
import vo.OfertaVO;
import vo.UsuarioVO;

/**
 * Pantalla P8: formulario para publicar una oferta.
 *
 * <p>El Servlet solo convierte el texto del formulario en un {@link OfertaVO}; las
 * comprobaciones las hace {@link OfertaService#publicar}. Si falla alguna, se vuelve a
 * mostrar el formulario con lo ya escrito y el campo erróneo marcado.</p>
 */
@WebServlet("/empresa/nueva-oferta")
public class NuevaOfertaServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private final transient OfertaService ofertaService = new OfertaService();

    /** Crea el Servlet. Lo instancia Tomcat al desplegar la aplicación. */
    public NuevaOfertaServlet() {
    }

    /**
     * Muestra el formulario vacío.
     *
     * @param req  petición
     * @param resp respuesta
     * @throws ServletException si falla el JSP
     * @throws IOException      si falla la respuesta
     */
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        mostrar(req, resp, List.of(), List.of());
    }

    /**
     * Publica la oferta y vuelve al panel, o muestra el formulario con el error.
     *
     * @param req  petición con los datos del formulario
     * @param resp respuesta
     * @throws ServletException si falla el JSP
     * @throws IOException      si falla la respuesta
     */
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        UsuarioVO empresa = (UsuarioVO) req.getSession().getAttribute(ControlAccesoFilter.USUARIO);

        OfertaVO o = new OfertaVO();
        o.setTitulo(Parametros.texto(req.getParameter("titulo")));
        o.setIdTipo(entero(req, "tipo"));
        o.setRemuneracion(Parametros.decimal(req.getParameter("remuneracion")));
        o.setHorasSemanales(entero(req, "horas"));
        o.setDuracionMeses(entero(req, "duracion"));
        o.setModalidad(req.getParameter("modalidad"));
        o.setIdZona(Parametros.entero(req.getParameter("zona")));
        o.setFechaLimite(Parametros.fecha(req.getParameter("fechaLimite")));
        o.setDescripcion(Parametros.texto(req.getParameter("descripcion")));
        o.setRequisitos(Parametros.texto(req.getParameter("requisitos")));
        List<Integer> titulaciones = Parametros.enteros(req.getParameterValues("titulaciones"));
        List<Integer> tecnologias = Parametros.enteros(req.getParameterValues("tecnologias"));

        try {
            ofertaService.publicar(empresa, o, titulaciones, tecnologias);
            req.getSession().setAttribute(ControlAccesoFilter.AVISO,
                    "Oferta publicada. «" + o.getTitulo() + "» ya aparece en el listado.");
            resp.sendRedirect(req.getContextPath() + "/empresa/ofertas");   // patrón PRG
        } catch (ServicioException e) {
            req.setAttribute("error", e.getMessage());
            req.setAttribute("campoError", e.getCampo());
            mostrar(req, resp, titulaciones, tecnologias);
        }
    }

    /** Carga los catálogos y muestra el formulario, con las casillas que estaban marcadas. */
    private void mostrar(HttpServletRequest req, HttpServletResponse resp,
                         List<Integer> titulaciones, List<Integer> tecnologias)
            throws ServletException, IOException {
        try {
            req.setAttribute("tipos", ofertaService.tiposOferta());
            req.setAttribute("zonas", ofertaService.zonas());
            req.setAttribute("listaTitulaciones", ofertaService.titulaciones());
            req.setAttribute("listaTecnologias", ofertaService.tecnologias());
        } catch (ServicioException e) {
            req.setAttribute("error", e.getMessage());
        }
        req.setAttribute("titulacionesMarcadas", new HashSet<>(titulaciones));
        req.setAttribute("tecnologiasMarcadas", new HashSet<>(tecnologias));
        req.getRequestDispatcher("/WEB-INF/jsp/nueva-oferta.jsp").forward(req, resp);
    }

    /** Número entero de un parámetro, o 0 si no lo es (el servicio lo rechazará). */
    private static int entero(HttpServletRequest req, String campo) {
        Integer n = Parametros.entero(req.getParameter(campo));
        return n == null ? 0 : n;
    }
}
