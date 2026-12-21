package control;

import java.io.IOException;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import modelo.AdministracionService;
import modelo.ServicioException;

/**
 * Pantalla P9: estadísticas de uso de la bolsa (solo administradores, por estar en {@code /admin/}).
 */
@WebServlet("/admin/estadisticas")
public class EstadisticasServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private final transient AdministracionService administracion = new AdministracionService();

    /** Crea el Servlet. Lo instancia Tomcat al desplegar la aplicación. */
    public EstadisticasServlet() {
    }

    /**
     * Calcula las estadísticas y las muestra.
     *
     * @param req  petición
     * @param resp respuesta
     * @throws ServletException si falla el JSP
     * @throws IOException      si falla la respuesta
     */
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        try {
            req.setAttribute("e", administracion.estadisticas());
        } catch (ServicioException ex) {
            req.setAttribute("error", ex.getMessage());
            log("Error al calcular las estadísticas", ex);
        }
        req.getRequestDispatcher("/WEB-INF/jsp/estadisticas.jsp").forward(req, resp);
    }
}
