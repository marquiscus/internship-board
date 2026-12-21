package control;

import java.io.IOException;

import filtro.ControlAccesoFilter;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import modelo.PerfilService;
import modelo.ServicioException;
import vo.UsuarioVO;

/**
 * Pantalla «Mi perfil» ({@code /perfil}): se abre al pulsar el nombre en la barra superior.
 * Sirve para los tres roles; sin sesión iniciada redirige al login.
 */
@WebServlet("/perfil")
public class PerfilServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private final transient PerfilService perfilService = new PerfilService();

    /** Crea el Servlet. Lo instancia Tomcat al desplegar la aplicación. */
    public PerfilServlet() {
    }

    /**
     * Muestra el perfil del usuario y su resumen de actividad.
     *
     * @param req  petición
     * @param resp respuesta
     * @throws ServletException si falla el JSP
     * @throws IOException      si falla la respuesta
     */
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        UsuarioVO usuario = (UsuarioVO) req.getSession().getAttribute(ControlAccesoFilter.USUARIO);
        if (usuario == null) {
            resp.sendRedirect(req.getContextPath() + "/login");
            return;
        }
        try {
            req.setAttribute("perfil", perfilService.perfil(usuario));
            if (UsuarioVO.ESTUDIANTE.equals(usuario.getRol())) {
                req.setAttribute("resumen", perfilService.resumenEstudiante(usuario));
                req.setAttribute("recomendadas", perfilService.recomendaciones(usuario));
            } else if (UsuarioVO.EMPRESA.equals(usuario.getRol())) {
                req.setAttribute("resumen", perfilService.resumenEmpresa(usuario));
            }
        } catch (ServicioException e) {
            req.setAttribute("error", e.getMessage());
            log("Error al cargar el perfil", e);
        }
        req.getRequestDispatcher("/WEB-INF/jsp/perfil.jsp").forward(req, resp);
    }
}
