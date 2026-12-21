package filtro;

import java.io.IOException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.nio.charset.StandardCharsets;
import java.util.Base64;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import vo.UsuarioVO;

/**
 * Filtro de seguridad que se ejecuta antes de cada petición.
 *
 * <ul>
 *   <li><b>Control de acceso por rol:</b> {@code /estudiante/*} solo para estudiantes,
 *       {@code /empresa/*} solo para empresas y {@code /admin/*} solo para administradores.
 *       Sin sesión se redirige al login; con otro rol se responde 403.</li>
 *   <li><b>Protección CSRF:</b> cada sesión tiene un token aleatorio que todos los
 *       formularios envían en el campo oculto {@code csrf}; un POST sin el token correcto
 *       se rechaza.</li>
 *   <li>Fija la codificación UTF-8 de peticiones y respuestas.</li>
 * </ul>
 */
@WebFilter("/*")
public class ControlAccesoFilter implements Filter {

    /** Atributo de sesión con el usuario que ha iniciado sesión. */
    public static final String USUARIO = "usuario";
    /** Atributo de sesión y nombre del campo de formulario con el token CSRF. */
    public static final String CSRF = "csrf";
    /** Atributo de sesión con un mensaje de éxito para la página siguiente (se muestra una vez). */
    public static final String AVISO = "aviso";
    /** Atributo de sesión con un mensaje de error para la página siguiente (se muestra una vez). */
    public static final String AVISO_ERROR = "avisoError";

    private static final SecureRandom ALEATORIO = new SecureRandom();

    /** Crea el filtro. Lo instancia Tomcat al desplegar la aplicación. */
    public ControlAccesoFilter() {
    }

    /**
     * Aplica las comprobaciones y deja pasar la petición si todo es correcto.
     *
     * @param request  petición
     * @param response respuesta
     * @param chain    resto de la cadena de filtros
     * @throws IOException      si falla la respuesta
     * @throws ServletException si falla el procesamiento
     */
    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse resp = (HttpServletResponse) response;
        req.setCharacterEncoding("UTF-8");
        resp.setCharacterEncoding("UTF-8");

        String ruta = req.getRequestURI().substring(req.getContextPath().length());
        if (ruta.startsWith("/css/")) {
            chain.doFilter(request, response);
            return;
        }

        HttpSession sesion = req.getSession();
        if (sesion.getAttribute(CSRF) == null) {
            byte[] bytes = new byte[32];
            ALEATORIO.nextBytes(bytes);
            sesion.setAttribute(CSRF, Base64.getUrlEncoder().withoutPadding().encodeToString(bytes));
        }
        String token = (String) sesion.getAttribute(CSRF);

        if ("POST".equalsIgnoreCase(req.getMethod()) && !iguales(token, req.getParameter(CSRF))) {
            resp.sendError(HttpServletResponse.SC_FORBIDDEN, "Formulario caducado o no válido");
            return;
        }

        String rolNecesario = rolNecesario(ruta);
        if (rolNecesario != null) {
            UsuarioVO usuario = (UsuarioVO) sesion.getAttribute(USUARIO);
            if (usuario == null) {
                resp.sendRedirect(req.getContextPath() + "/login");
                return;
            }
            if (!rolNecesario.equals(usuario.getRol())) {
                resp.sendError(HttpServletResponse.SC_FORBIDDEN);
                return;
            }
        }
        chain.doFilter(request, response);
    }

    /** Rol que exige una ruta, o {@code null} si es pública. */
    private static String rolNecesario(String ruta) {
        if (ruta.startsWith("/estudiante/")) {
            return UsuarioVO.ESTUDIANTE;
        }
        if (ruta.startsWith("/empresa/")) {
            return UsuarioVO.EMPRESA;
        }
        if (ruta.startsWith("/admin/")) {
            return UsuarioVO.ADMINISTRADOR;
        }
        return null;
    }

    /** Compara dos tokens en tiempo constante. */
    private static boolean iguales(String a, String b) {
        return a != null && b != null
                && MessageDigest.isEqual(a.getBytes(StandardCharsets.UTF_8), b.getBytes(StandardCharsets.UTF_8));
    }
}
