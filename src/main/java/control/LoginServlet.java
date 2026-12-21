package control;

import java.io.IOException;

import filtro.ControlAccesoFilter;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import modelo.AutenticacionService;
import modelo.ServicioException;
import vo.UsuarioVO;

/**
 * Pantallas P1 y P2: iniciar sesión (y el mismo formulario con el mensaje de error).
 */
@WebServlet("/login")
public class LoginServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private final transient AutenticacionService autenticacion = new AutenticacionService();

    /** Crea el Servlet. Lo instancia Tomcat al desplegar la aplicación. */
    public LoginServlet() {
    }

    /**
     * Muestra el formulario de inicio de sesión.
     *
     * @param req  petición
     * @param resp respuesta
     * @throws ServletException si falla el JSP
     * @throws IOException      si falla la respuesta
     */
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.getRequestDispatcher("/WEB-INF/jsp/login.jsp").forward(req, resp);
    }

    /**
     * Comprueba los datos; si son correctos guarda el usuario en la sesión y redirige
     * a la página de inicio de su rol, y si no vuelve al formulario con el error.
     *
     * @param req  petición con {@code correo} y {@code contrasena}
     * @param resp respuesta
     * @throws ServletException si falla el JSP
     * @throws IOException      si falla la respuesta
     */
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        try {
            UsuarioVO usuario = autenticacion.iniciarSesion(req.getParameter("correo"), req.getParameter("contrasena"));
            req.changeSessionId();   // evita la fijación de sesión
            req.getSession().setAttribute(ControlAccesoFilter.USUARIO, usuario);
            resp.sendRedirect(req.getContextPath() + inicioSegunRol(usuario.getRol()));
        } catch (ServicioException e) {
            req.setAttribute("error", e.getMessage());
            req.setAttribute("correo", req.getParameter("correo"));
            req.getRequestDispatcher("/WEB-INF/jsp/login.jsp").forward(req, resp);
        }
    }

    /**
     * Página a la que va cada rol después de iniciar sesión.
     *
     * @param rol rol del usuario
     * @return ruta dentro de la aplicación
     */
    static String inicioSegunRol(String rol) {
        if (UsuarioVO.EMPRESA.equals(rol)) {
            return "/empresa/ofertas";
        }
        if (UsuarioVO.ADMINISTRADOR.equals(rol)) {
            return "/admin/estadisticas";
        }
        return "/ofertas";
    }
}
