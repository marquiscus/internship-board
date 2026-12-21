package dao;

import java.util.List;

import vo.ElementoCatalogoVO;

/**
 * Lectura de los catálogos que mantiene el administrador.
 */
public interface CatalogoDAO {

    /**
     * Devuelve titulaciones ordenadas por nombre.
     *
     * @return titulaciones ordenadas por nombre
     * @throws DAOException si falla el acceso a la base de datos
     */
    List<ElementoCatalogoVO> listarTitulaciones() throws DAOException;

    /**
     * Devuelve tecnologías ordenadas por nombre.
     *
     * @return tecnologías ordenadas por nombre
     * @throws DAOException si falla el acceso a la base de datos
     */
    List<ElementoCatalogoVO> listarTecnologias() throws DAOException;

    /**
     * Devuelve tipos de oferta ordenados por nombre.
     *
     * @return tipos de oferta ordenados por nombre
     * @throws DAOException si falla el acceso a la base de datos
     */
    List<ElementoCatalogoVO> listarTiposOferta() throws DAOException;

    /**
     * Devuelve zonas ordenadas por nombre.
     *
     * @return zonas ordenadas por nombre
     * @throws DAOException si falla el acceso a la base de datos
     */
    List<ElementoCatalogoVO> listarZonas() throws DAOException;
}
