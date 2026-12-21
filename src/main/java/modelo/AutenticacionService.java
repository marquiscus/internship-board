package modelo;

import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.regex.Pattern;

import dao.CatalogoDAO;
import dao.DAOException;
import dao.UsuarioDAO;
import dao.jdbc.JdbcCatalogoDAO;
import dao.jdbc.JdbcUsuarioDAO;
import db.ConexionBD;
import vo.ElementoCatalogoVO;
import vo.EmpresaVO;
import vo.EstudianteVO;
import vo.UsuarioVO;

/**
 * Casos de uso de acceso: iniciar sesión y registrarse (capa de modelo).
 *
 * <p>Reglas que aplica: la contraseña se guarda cifrada y tiene al menos 8 caracteres;
 * un estudiante con correo {@code @unizar.es} queda validado y uno con otro correo
 * (recién titulado) queda pendiente; una empresa siempre queda pendiente hasta que la
 * valida el administrador; una cuenta rechazada no puede iniciar sesión.</p>
 */
public class AutenticacionService {

    private static final Pattern CORREO = Pattern.compile("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");
    private static final Pattern CIF = Pattern.compile("^[A-Z][0-9]{7}[0-9A-Z]$");
    private static final int MIN_CONTRASENA = 8;
    /** Hash de relleno para tardar lo mismo cuando el correo no existe. */
    private static final String HASH_FALSO = Contrasenas.cifrar("contraseña-de-relleno");

    private final UsuarioDAO usuarioDAO;
    private final CatalogoDAO catalogoDAO;

    /** Crea el servicio con los DAO JDBC y la conexión de la aplicación. */
    public AutenticacionService() {
        this(new JdbcUsuarioDAO(ConexionBD.getDataSource()), new JdbcCatalogoDAO(ConexionBD.getDataSource()));
    }

    /**
     * Crea el servicio con los DAO indicados (por ejemplo, para pruebas).
     *
     * @param usuarioDAO  DAO de usuarios
     * @param catalogoDAO DAO de catálogos
     */
    public AutenticacionService(UsuarioDAO usuarioDAO, CatalogoDAO catalogoDAO) {
        this.usuarioDAO = usuarioDAO;
        this.catalogoDAO = catalogoDAO;
    }

    /**
     * Comprueba el correo y la contraseña.
     *
     * @param correo     correo introducido
     * @param contrasena contraseña introducida
     * @return el usuario, sin la contraseña cifrada, listo para guardarse en la sesión
     * @throws ServicioException si los datos no son correctos o la cuenta está rechazada
     */
    public UsuarioVO iniciarSesion(String correo, String contrasena) throws ServicioException {
        Optional<UsuarioVO> encontrado;
        try {
            encontrado = usuarioDAO.buscarPorCorreo(normalizar(correo));
        } catch (DAOException e) {
            throw new ServicioException("No se ha podido iniciar sesión. Inténtalo más tarde.", e);
        }
        // Siempre se calcula un hash, exista o no el usuario, para no revelar qué correos existen
        String guardada = encontrado.map(UsuarioVO::getContrasenaHash).orElse(HASH_FALSO);
        boolean correcta = Contrasenas.comprobar(contrasena, guardada);
        if (encontrado.isEmpty() || !correcta) {
            throw new ServicioException("El correo o la contraseña no son correctos.");
        }
        UsuarioVO u = encontrado.get();
        if ("rechazado".equals(u.getEstadoValidacion())) {
            throw new ServicioException("Tu cuenta ha sido rechazada por el administrador.");
        }
        u.setContrasenaHash(null);   // nunca se guarda en la sesión
        return u;
    }

    /**
     * Registra un estudiante o titulado.
     *
     * @param correo          correo
     * @param contrasena      contraseña en claro
     * @param confirmacion    contraseña repetida
     * @param e               datos del estudiante
     * @return {@code true} si la cuenta queda validada; {@code false} si queda pendiente
     * @throws ServicioException si algún dato no es válido o el correo ya existe
     */
    public boolean registrarEstudiante(String correo, String contrasena, String confirmacion, EstudianteVO e)
            throws ServicioException {
        String c = comprobarComunes(correo, contrasena, confirmacion);
        if (vacio(e.getNombre()) || vacio(e.getApellidos())) {
            throw new ServicioException("Indica tu nombre y apellidos.");
        }
        if (e.getIdTitulacion() <= 0) {
            throw new ServicioException("Elige tu titulación.");
        }
        if ("cursando".equals(e.getSituacion())) {
            if (e.getCurso() == null || e.getCurso() < 1 || e.getCurso() > 6) {
                throw new ServicioException("Indica en qué curso estás (1 a 6).");
            }
        } else if ("titulado".equals(e.getSituacion())) {
            e.setCurso(null);
        } else {
            throw new ServicioException("Indica si estás cursando o ya te has titulado.");
        }
        boolean validado = c.endsWith("@unizar.es");
        UsuarioVO u = nuevoUsuario(c, contrasena, validado ? "validado" : "pendiente");
        try {
            usuarioDAO.registrarEstudiante(u, e);
        } catch (DAOException ex) {
            throw errorRegistro(ex, "Ya existe una cuenta con ese correo.");
        }
        return validado;
    }

    /**
     * Registra una empresa; siempre queda pendiente de validación.
     *
     * @param correo       correo
     * @param contrasena   contraseña en claro
     * @param confirmacion contraseña repetida
     * @param e            datos de la empresa
     * @throws ServicioException si algún dato no es válido o el correo o el CIF ya existen
     */
    public void registrarEmpresa(String correo, String contrasena, String confirmacion, EmpresaVO e)
            throws ServicioException {
        String c = comprobarComunes(correo, contrasena, confirmacion);
        if (vacio(e.getNombre())) {
            throw new ServicioException("Indica el nombre de la empresa.");
        }
        String cif = e.getCif() == null ? "" : e.getCif().trim().toUpperCase(Locale.ROOT);
        if (!CIF.matcher(cif).matches()) {
            throw new ServicioException("El CIF debe tener 9 caracteres: una letra, 7 números y un número o letra.");
        }
        e.setCif(cif);
        try {
            usuarioDAO.registrarEmpresa(nuevoUsuario(c, contrasena, "pendiente"), e);
        } catch (DAOException ex) {
            throw errorRegistro(ex, "Ya existe una cuenta con ese correo o ese CIF.");
        }
    }

    /**
     * Devuelve titulaciones para el formulario de registro.
     *
     * @return titulaciones para el formulario de registro
     * @throws ServicioException si no se pueden leer
     */
    public List<ElementoCatalogoVO> titulaciones() throws ServicioException {
        try {
            return catalogoDAO.listarTitulaciones();
        } catch (DAOException e) {
            throw new ServicioException("No se han podido cargar las titulaciones.", e);
        }
    }

    /** Valida correo y contraseña; devuelve el correo normalizado. */
    private String comprobarComunes(String correo, String contrasena, String confirmacion)
            throws ServicioException {
        String c = normalizar(correo);
        if (!CORREO.matcher(c).matches()) {
            throw new ServicioException("El correo no es válido.");
        }
        if (contrasena == null || contrasena.length() < MIN_CONTRASENA) {
            throw new ServicioException("La contraseña debe tener al menos " + MIN_CONTRASENA + " caracteres.");
        }
        if (!contrasena.equals(confirmacion)) {
            throw new ServicioException("Las dos contraseñas no coinciden.");
        }
        return c;
    }

    private static UsuarioVO nuevoUsuario(String correo, String contrasena, String estado) {
        UsuarioVO u = new UsuarioVO();
        u.setCorreo(correo);
        u.setContrasenaHash(Contrasenas.cifrar(contrasena));
        u.setEstadoValidacion(estado);
        return u;
    }

    /** Un correo o CIF duplicado (SQLSTATE 23505) se explica al usuario; el resto, genérico. */
    private static ServicioException errorRegistro(DAOException ex, String mensajeDuplicado) {
        if (ex.getCause() instanceof java.sql.SQLException sql && "23505".equals(sql.getSQLState())) {
            return new ServicioException(mensajeDuplicado, ex);
        }
        return new ServicioException("No se ha podido crear la cuenta. Revisa los datos.", ex);
    }

    private static String normalizar(String correo) {
        return correo == null ? "" : correo.trim().toLowerCase(Locale.ROOT);
    }

    private static boolean vacio(String s) {
        return s == null || s.isBlank();
    }
}
