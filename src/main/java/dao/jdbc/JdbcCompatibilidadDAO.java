package dao.jdbc;

import java.sql.Array;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

import javax.sql.DataSource;

import dao.CompatibilidadDAO;
import dao.DAOException;
import vo.CompatibilidadVO;

/**
 * Implementación de {@link CompatibilidadDAO} con JDBC.
 *
 * <p>Las dos consultas comparten las mismas columnas calculadas para un par
 * (estudiante {@code es}, oferta {@code o}).</p>
 */
public class JdbcCompatibilidadDAO implements CompatibilidadDAO {

    /** Columnas que miden el encaje entre el estudiante es y la oferta o. */
    private static final String COLUMNAS =
            "(SELECT count(*) FROM oferta_tecnologia ot WHERE ot.id_oferta = o.id_oferta) AS pedidas, "
          + "(SELECT count(*) FROM oferta_tecnologia ot JOIN estudiante_tecnologia et "
          + "   ON et.id_tecnologia = ot.id_tecnologia AND et.id_estudiante = es.id_usuario "
          + "   WHERE ot.id_oferta = o.id_oferta) AS coincidentes, "
          + "EXISTS (SELECT 1 FROM oferta_titulacion x WHERE x.id_oferta = o.id_oferta "
          + "   AND x.id_titulacion = es.id_titulacion) AS titulacion, "
          + "ARRAY(SELECT tc.nombre FROM oferta_tecnologia ot JOIN tecnologia tc ON tc.id_tecnologia = ot.id_tecnologia "
          + "   WHERE ot.id_oferta = o.id_oferta AND NOT EXISTS (SELECT 1 FROM estudiante_tecnologia et "
          + "   WHERE et.id_estudiante = es.id_usuario AND et.id_tecnologia = ot.id_tecnologia) "
          + "   ORDER BY tc.nombre) AS faltan ";

    private final DataSource dataSource;

    /**
     * Crea el DAO con el origen de conexiones indicado.
     *
     * @param dataSource origen de las conexiones a la base de datos
     */
    public JdbcCompatibilidadDAO(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    @Override
    public Map<Integer, CompatibilidadVO> porOferta(int idEstudiante) throws DAOException {
        String sql = "SELECT o.id_oferta AS clave, " + COLUMNAS
                   + "FROM oferta o CROSS JOIN estudiante es WHERE es.id_usuario = ?";
        return consultar(sql, idEstudiante);
    }

    @Override
    public Map<Integer, CompatibilidadVO> porInscrito(int idOferta) throws DAOException {
        String sql = "SELECT es.id_usuario AS clave, " + COLUMNAS
                   + "FROM inscripcion i JOIN estudiante es ON es.id_usuario = i.id_estudiante "
                   + "JOIN oferta o ON o.id_oferta = i.id_oferta "
                   + "WHERE i.id_oferta = ? AND i.estado = 'activa'";
        return consultar(sql, idOferta);
    }

    private Map<Integer, CompatibilidadVO> consultar(String sql, int parametro) throws DAOException {
        try (Connection c = dataSource.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, parametro);
            Map<Integer, CompatibilidadVO> mapa = new HashMap<>();
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    CompatibilidadVO v = new CompatibilidadVO();
                    v.setTecnologiasPedidas(rs.getInt("pedidas"));
                    v.setTecnologiasCoincidentes(rs.getInt("coincidentes"));
                    v.setTitulacionCoincide(rs.getBoolean("titulacion"));
                    Array faltan = rs.getArray("faltan");
                    if (faltan != null) {
                        v.setTecnologiasQueFaltan(new ArrayList<>(Arrays.asList((String[]) faltan.getArray())));
                    }
                    mapa.put(rs.getInt("clave"), v);
                }
            }
            return mapa;
        } catch (SQLException e) {
            throw DAOException.desde("calcular la compatibilidad", e);
        }
    }
}
