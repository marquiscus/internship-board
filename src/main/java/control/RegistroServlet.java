package control;

import java.io.IOException;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import modelo.AutenticacionService;
import modelo.ServicioException;
import vo.EmpresaVO;
import vo.EstudianteVO;

/**
 * Pantalla P3: crear una cuenta de estudiante o de empresa.
 */
@WebServlet("/registro")
public class RegistroServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private final transient AutenticacionService autenticacion = new AutenticacionService();

    /** Crea el Servlet. Lo instancia Tomcat al desplegar la aplicación. */
    public RegistroServlet() {
    }

    /**
     * Muestra el formulario de registro.
     *
     * @param req  petición
     * @param resp respuesta
     * @throws ServletException si falla el JSP
     * @throws IOException      si falla la respuesta
     */
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        mostrar(req, resp);
    }

    /**
     * Crea la cuenta y redirige al login con un aviso, o vuelve al formulario con el error.
     *
     * @param req  petición con los datos del formulario
     * @param resp respuesta
     * @throws ServletException si falla el JSP
     * @throws IOException      si falla la respuesta
     */
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String tipo = req.getParameter("tipo");
        String correo = req.getParameter("correo");
        String contrasena = req.getParameter("contrasena");
        String confirmacion = req.getParameter("confirmacion");
        try {
            if (req.getParameter("privacidad") == null) {
                throw new ServicioException("Debes aceptar la política de privacidad.");
            }
            String aviso;
            if ("empresa".equals(tipo)) {
                EmpresaVO e = new EmpresaVO();
                e.setNombre(texto(req, "nombreEmpresa"));
                e.setCif(texto(req, "cif"));
                e.setSector(texto(req, "sector"));
                autenticacion.registrarEmpresa(correo, contrasena, confirmacion, e);
                aviso = "pendiente";
            } else {
                EstudianteVO e = new EstudianteVO();
                e.setNombre(texto(req, "nombre"));
                e.setApellidos(texto(req, "apellidos"));
                e.setIdTitulacion(entero(req, "titulacion", 0));
                e.setSituacion(req.getParameter("situacion"));
                int curso = entero(req, "curso", 0);
                e.setCurso(curso == 0 ? null : curso);
                boolean validado = autenticacion.registrarEstudiante(correo, contrasena, confirmacion, e);
                aviso = validado ? "ok" : "pendiente";
            }
            resp.sendRedirect(req.getContextPath() + "/login?registro=" + aviso);   // patrón PRG
        } catch (ServicioException e) {
            req.setAttribute("error", e.getMessage());
            mostrar(req, resp);
        }
    }

    /** Carga las titulaciones y muestra el JSP (conserva lo ya escrito en el formulario). */
    private void mostrar(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        try {
            req.setAttribute("titulaciones", autenticacion.titulaciones());
        } catch (ServicioException e) {
            req.setAttribute("error", e.getMessage());
        }
        req.getRequestDispatcher("/WEB-INF/jsp/registro.jsp").forward(req, resp);
    }

    private static String texto(HttpServletRequest req, String campo) {
        String v = req.getParameter(campo);
        return v == null || v.isBlank() ? null : v.trim();
    }

    private static int entero(HttpServletRequest req, String campo, int porDefecto) {
        try {
            return Integer.parseInt(req.getParameter(campo));
        } catch (NumberFormatException e) {
            return porDefecto;
        }
    }
}
