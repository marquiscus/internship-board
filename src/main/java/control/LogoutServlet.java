package control;

import java.io.IOException;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

/**
 * Cerrar sesión. Solo acepta POST (con token CSRF) para que un enlace externo no
 * pueda cerrar la sesión del usuario.
 */
@WebServlet("/logout")
public class LogoutServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    /** Crea el Servlet. Lo instancia Tomcat al desplegar la aplicación. */
    public LogoutServlet() {
    }

    /**
     * Invalida la sesión y vuelve al listado de ofertas.
     *
     * @param req  petición
     * @param resp respuesta
     * @throws IOException si falla la redirección
     */
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        HttpSession sesion = req.getSession(false);
        if (sesion != null) {
            sesion.invalidate();
        }
        resp.sendRedirect(req.getContextPath() + "/ofertas");
    }
}
