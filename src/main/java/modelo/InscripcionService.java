package modelo;

import java.util.List;

import dao.DAOException;
import dao.InscripcionDAO;
import dao.OfertaDAO;
import dao.jdbc.JdbcInscripcionDAO;
import dao.jdbc.JdbcOfertaDAO;
import db.ConexionBD;
import vo.InscripcionVO;
import vo.InscritoVO;
import vo.OfertaVO;
import vo.UsuarioVO;

/**
 * Casos de uso de las inscripciones de los estudiantes (pantallas P5 y P6).
 *
 * <p>Reglas de negocio:</p>
 * <ul>
 *   <li>Solo se puede inscribir un estudiante con la cuenta validada.</li>
 *   <li>Solo en ofertas activas y con el plazo abierto.</li>
 *   <li>Una sola inscripción por oferta (también lo garantiza la clave primaria).</li>
 * </ul>
 */
public class InscripcionService {

    private final InscripcionDAO inscripcionDAO;
    private final OfertaDAO ofertaDAO;

    /** Crea el servicio con los DAO JDBC y la conexión de la aplicación. */
    public InscripcionService() {
        this(new JdbcInscripcionDAO(ConexionBD.getDataSource()), new JdbcOfertaDAO(ConexionBD.getDataSource()));
    }

    /**
     * Crea el servicio con los DAO indicados (por ejemplo, para pruebas).
     *
     * @param inscripcionDAO DAO de inscripciones
     * @param ofertaDAO      DAO de ofertas
     */
    public InscripcionService(InscripcionDAO inscripcionDAO, OfertaDAO ofertaDAO) {
        this.inscripcionDAO = inscripcionDAO;
        this.ofertaDAO = ofertaDAO;
    }

    /**
     * Inscribe al estudiante en la oferta.
     *
     * @param estudiante usuario que ha iniciado sesión (rol estudiante)
     * @param idOferta   oferta elegida
     * @return la oferta en la que se ha inscrito (para el mensaje de confirmación)
     * @throws ServicioException si no se cumple alguna regla o falla el guardado
     */
    public OfertaVO inscribir(UsuarioVO estudiante, int idOferta) throws ServicioException {
        if (!estudiante.isValidado()) {
            throw new ServicioException("Tu cuenta aún no está validada. Podrás inscribirte cuando el "
                    + "administrador la valide.");
        }
        try {
            OfertaVO oferta = ofertaDAO.buscarPorId(idOferta)
                    .orElseThrow(() -> new ServicioException("La oferta no existe."));
            if (!OfertaService.estaAbierta(oferta)) {
                throw new ServicioException("El plazo de inscripción de esta oferta está cerrado.");
            }
            if (!inscripcionDAO.inscribir(estudiante.getIdUsuario(), idOferta)) {
                throw new ServicioException("Ya estás inscrito en esta oferta.");
            }
            return oferta;
        } catch (DAOException e) {
            throw new ServicioException("No se ha podido hacer la inscripción. Inténtalo más tarde.", e);
        }
    }

    /**
     * Cancela la inscripción del estudiante en la oferta.
     *
     * @param estudiante usuario que ha iniciado sesión
     * @param idOferta   oferta
     * @throws ServicioException si no había inscripción activa o falla el guardado
     */
    public void cancelar(UsuarioVO estudiante, int idOferta) throws ServicioException {
        try {
            if (!inscripcionDAO.cancelar(estudiante.getIdUsuario(), idOferta)) {
                throw new ServicioException("No tienes una inscripción activa en esa oferta.");
            }
        } catch (DAOException e) {
            throw new ServicioException("No se ha podido cancelar la inscripción. Inténtalo más tarde.", e);
        }
    }

    /**
     * Indica si el estudiante tiene una inscripción activa en la oferta.
     *
     * @param estudiante usuario que ha iniciado sesión
     * @param idOferta   oferta
     * @return {@code true} si tiene una inscripción activa en la oferta
     * @throws ServicioException si no se puede consultar
     */
    public boolean estaInscrito(UsuarioVO estudiante, int idOferta) throws ServicioException {
        try {
            return inscripcionDAO.estaInscrito(estudiante.getIdUsuario(), idOferta);
        } catch (DAOException e) {
            throw new ServicioException("No se ha podido consultar la inscripción.", e);
        }
    }

    /**
     * Devuelve las inscripciones del estudiante.
     *
     * @param estudiante usuario que ha iniciado sesión
     * @return sus inscripciones, las más recientes primero
     * @throws ServicioException si no se pueden leer
     */
    public List<InscripcionVO> misInscripciones(UsuarioVO estudiante) throws ServicioException {
        try {
            return inscripcionDAO.listarPorEstudiante(estudiante.getIdUsuario());
        } catch (DAOException e) {
            throw new ServicioException("No se han podido cargar tus inscripciones. Inténtalo más tarde.", e);
        }
    }

    /**
     * Devuelve una oferta comprobando que la publicó la empresa indicada.
     *
     * @param empresa  usuario que ha iniciado sesión (rol empresa)
     * @param idOferta oferta
     * @return la oferta (por ejemplo, para mostrar su título)
     * @throws ServicioException si la oferta no existe o no es de esa empresa
     */
    public OfertaVO ofertaPropia(UsuarioVO empresa, int idOferta) throws ServicioException {
        try {
            OfertaVO oferta = ofertaDAO.buscarPorId(idOferta).orElse(null);
            if (oferta == null || oferta.getIdEmpresa() != empresa.getIdUsuario()) {
                throw new ServicioException("La oferta no existe o no es tuya.");
            }
            return oferta;
        } catch (DAOException e) {
            throw new ServicioException("No se ha podido cargar la oferta. Inténtalo más tarde.", e);
        }
    }

    /**
     * Estudiantes con inscripción activa en una oferta de la empresa.
     *
     * @param empresa  usuario que ha iniciado sesión (rol empresa)
     * @param idOferta oferta
     * @return inscritos, por orden de inscripción
     * @throws ServicioException si la oferta no es de esa empresa o no se pueden leer
     */
    public List<InscritoVO> inscritos(UsuarioVO empresa, int idOferta) throws ServicioException {
        ofertaPropia(empresa, idOferta);       // solo la empresa dueña puede ver los datos
        try {
            return inscripcionDAO.listarInscritos(idOferta);
        } catch (DAOException e) {
            throw new ServicioException("No se han podido cargar los inscritos. Inténtalo más tarde.", e);
        }
    }
}
