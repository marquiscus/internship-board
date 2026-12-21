package dao;

import java.util.List;
import java.util.Optional;

import vo.FiltroOfertasVO;
import vo.OfertaVO;

/**
 * Operaciones de acceso a datos sobre las ofertas.
 *
 * <p>Esta interfaz no contiene reglas de negocio: solo lee y escribe datos. Las reglas
 * (por ejemplo, que una oferta se dirija al menos a una titulación) están en la capa de
 * modelo, en {@link modelo.OfertaService}.</p>
 */
public interface OfertaDAO {

    /**
     * Crea una oferta junto con sus titulaciones y tecnologías, en una transacción.
     *
     * @param oferta          datos de la oferta
     * @param idsTitulaciones titulaciones a las que se dirige
     * @param idsTecnologias  tecnologías que requiere (puede estar vacía)
     * @return el identificador asignado a la nueva oferta
     * @throws DAOException si falla el acceso a la base de datos
     */
    int crear(OfertaVO oferta, List<Integer> idsTitulaciones, List<Integer> idsTecnologias) throws DAOException;

    /**
     * Busca una oferta por su identificador.
     *
     * @param idOferta identificador de la oferta
     * @return la oferta, o vacío si no existe
     * @throws DAOException si falla el acceso a la base de datos
     */
    Optional<OfertaVO> buscarPorId(int idOferta) throws DAOException;

    /**
     * Devuelve las ofertas activas con plazo abierto que cumplen el filtro.
     *
     * @param filtro criterios de búsqueda y orden ({@code null}: todas, las más recientes primero)
     * @return lista de ofertas vigentes (puede estar vacía)
     * @throws DAOException si falla el acceso a la base de datos
     */
    List<OfertaVO> listarVigentes(FiltroOfertasVO filtro) throws DAOException;

    /**
     * Modifica los datos de una oferta.
     *
     * @param oferta oferta con los datos nuevos (se identifica por su id)
     * @return {@code true} si la oferta existía y se ha modificado
     * @throws DAOException si falla el acceso a la base de datos
     */
    boolean actualizar(OfertaVO oferta) throws DAOException;

    /**
     * Borra una oferta y las filas que dependen de ella, en una transacción.
     *
     * @param idOferta identificador de la oferta
     * @return {@code true} si la oferta existía y se ha borrado
     * @throws DAOException si falla el acceso a la base de datos
     */
    boolean borrar(int idOferta) throws DAOException;

    /**
     * Ofertas publicadas por una empresa (todas, también las cerradas), con el número
     * de inscripciones activas de cada una. Las más recientes primero.
     *
     * @param idEmpresa empresa
     * @return lista de ofertas
     * @throws DAOException si falla el acceso a la base de datos
     */
    List<OfertaVO> listarPorEmpresa(int idEmpresa) throws DAOException;

    /**
     * Cierra una oferta de la empresa indicada.
     *
     * @param idOferta  oferta
     * @param idEmpresa empresa que debe ser la dueña de la oferta
     * @return {@code false} si la oferta no existe, no es de esa empresa o ya estaba cerrada
     * @throws DAOException si falla el acceso a la base de datos
     */
    boolean cerrar(int idOferta, int idEmpresa) throws DAOException;
}
