package dao;

import java.util.List;

import vo.InscripcionVO;
import vo.InscritoVO;

/**
 * Operaciones de acceso a datos sobre las inscripciones.
 *
 * <p>Sin reglas de negocio: las comprobaciones (cuenta validada, oferta abierta…) se
 * hacen en {@link modelo.InscripcionService}.</p>
 */
public interface InscripcionDAO {

    /**
     * Inscribe a un estudiante en una oferta. Si tenía una inscripción cancelada en esa
     * oferta, la vuelve a activar.
     *
     * @param idEstudiante estudiante
     * @param idOferta     oferta
     * @return {@code false} si ya estaba inscrito (no se cambia nada)
     * @throws DAOException si falla el acceso a la base de datos
     */
    boolean inscribir(int idEstudiante, int idOferta) throws DAOException;

    /**
     * Cancela la inscripción activa de un estudiante en una oferta.
     *
     * @param idEstudiante estudiante
     * @param idOferta     oferta
     * @return {@code false} si no había una inscripción activa
     * @throws DAOException si falla el acceso a la base de datos
     */
    boolean cancelar(int idEstudiante, int idOferta) throws DAOException;

    /**
     * Indica si el estudiante tiene una inscripción activa en la oferta.
     *
     * @param idEstudiante estudiante
     * @param idOferta     oferta
     * @return {@code true} si el estudiante tiene una inscripción activa en la oferta
     * @throws DAOException si falla el acceso a la base de datos
     */
    boolean estaInscrito(int idEstudiante, int idOferta) throws DAOException;

    /**
     * Inscripciones de un estudiante (activas y canceladas), las más recientes primero.
     *
     * @param idEstudiante estudiante
     * @return lista de inscripciones con los datos de la oferta
     * @throws DAOException si falla el acceso a la base de datos
     */
    List<InscripcionVO> listarPorEstudiante(int idEstudiante) throws DAOException;

    /**
     * Estudiantes con inscripción activa en una oferta, por orden de inscripción.
     *
     * @param idOferta oferta
     * @return lista de inscritos con sus datos de contacto y perfil
     * @throws DAOException si falla el acceso a la base de datos
     */
    List<InscritoVO> listarInscritos(int idOferta) throws DAOException;
}
