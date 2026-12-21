package dao.jdbc;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import javax.sql.DataSource;

import dao.CatalogoDAO;
import dao.DAOException;
import vo.ElementoCatalogoVO;

/**
 * Implementación de {@link CatalogoDAO} con JDBC.
 */
public class JdbcCatalogoDAO implements CatalogoDAO {

    private final DataSource dataSource;

    /**
     * Crea el DAO con el origen de conexiones indicado.
     *
     * @param dataSource origen de las conexiones a la base de datos
     */
    public JdbcCatalogoDAO(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    @Override
    public List<ElementoCatalogoVO> listarTitulaciones() throws DAOException {
        return listar("SELECT id_titulacion, nombre FROM titulacion ORDER BY nombre", "las titulaciones");
    }

    @Override
    public List<ElementoCatalogoVO> listarTecnologias() throws DAOException {
        return listar("SELECT id_tecnologia, nombre FROM tecnologia ORDER BY nombre", "las tecnologías");
    }

    @Override
    public List<ElementoCatalogoVO> listarTiposOferta() throws DAOException {
        return listar("SELECT id_tipo, nombre FROM tipo_oferta ORDER BY nombre", "los tipos de oferta");
    }

    @Override
    public List<ElementoCatalogoVO> listarZonas() throws DAOException {
        return listar("SELECT id_zona, nombre FROM zona ORDER BY nombre", "las zonas");
    }

    /** Ejecuta una consulta de dos columnas (id, nombre) sin parámetros. */
    private List<ElementoCatalogoVO> listar(String sql, String que) throws DAOException {
        try (Connection c = dataSource.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            List<ElementoCatalogoVO> lista = new ArrayList<>();
            while (rs.next()) {
                lista.add(new ElementoCatalogoVO(rs.getInt(1), rs.getString(2)));
            }
            return lista;
        } catch (SQLException e) {
            throw DAOException.desde("leer " + que, e);
        }
    }
}
