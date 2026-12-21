package dao;

import java.util.Map;

import vo.CompatibilidadVO;

/**
 * Datos para calcular la compatibilidad entre estudiantes y ofertas: cruza las
 * tecnologías y la titulación del estudiante con las que pide cada oferta.
 *
 * <p>Solo cuenta coincidencias; el porcentaje (regla de negocio) se calcula en
 * {@link modelo.CompatibilidadService}.</p>
 */
public interface CompatibilidadDAO {

    /**
     * Compatibilidad de un estudiante con cada oferta.
     *
     * @param idEstudiante estudiante
     * @return mapa id de oferta → datos de compatibilidad (sin porcentaje)
     * @throws DAOException si falla el acceso a la base de datos
     */
    Map<Integer, CompatibilidadVO> porOferta(int idEstudiante) throws DAOException;

    /**
     * Compatibilidad de cada estudiante con inscripción activa en una oferta.
     *
     * @param idOferta oferta
     * @return mapa id de estudiante → datos de compatibilidad (sin porcentaje)
     * @throws DAOException si falla el acceso a la base de datos
     */
    Map<Integer, CompatibilidadVO> porInscrito(int idOferta) throws DAOException;
}
