package dao.jdbc;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import javax.sql.DataSource;

import dao.DAOException;
import dao.EstadisticasDAO;
import vo.FilaEstadisticaVO;

/**
 * Implementación de {@link EstadisticasDAO} con JDBC.
 */
public class JdbcEstadisticasDAO implements EstadisticasDAO {

    /** Condición de oferta vigente, para reutilizar en las consultas. */
    private static final String VIGENTE = "o.estado = 'activa' AND o.fecha_limite >= CURRENT_DATE";

    private final DataSource dataSource;

    /**
     * Crea el DAO con el origen de conexiones indicado.
     *
     * @param dataSource origen de las conexiones a la base de datos
     */
    public JdbcEstadisticasDAO(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    @Override
    public int ofertasVigentes() throws DAOException {
        return valor("SELECT count(*) FROM oferta o WHERE " + VIGENTE).intValue();
    }

    @Override
    public BigDecimal porcentajeEstudiantesInscritos() throws DAOException {
        // NULLIF evita dividir entre 0 si aún no hay estudiantes
        return valor("SELECT round(100.0 * count(DISTINCT i.id_estudiante) / NULLIF(count(DISTINCT es.id_usuario), 0), 0) "
                + "FROM estudiante es JOIN usuario u ON u.id_usuario = es.id_usuario "
                + "LEFT JOIN inscripcion i ON i.id_estudiante = es.id_usuario AND i.estado = 'activa' "
                + "WHERE u.estado_validacion = 'validado'");
    }

    @Override
    public BigDecimal remuneracionMedia() throws DAOException {
        return valor("SELECT round(avg(o.remuneracion), 0) FROM oferta o WHERE " + VIGENTE + " AND o.remuneracion > 0");
    }

    @Override
    public int cuentasPendientes() throws DAOException {
        return valor("SELECT count(*) FROM usuario WHERE estado_validacion = 'pendiente'").intValue();
    }

    @Override
    public List<FilaEstadisticaVO> empresasConMasInscritos(int limite) throws DAOException {
        String sql = "SELECT e.nombre, count(i.id_oferta) AS inscritos, "
                   + "round(count(i.id_oferta)::numeric / count(DISTINCT o.id_oferta), 1) AS media "
                   + "FROM empresa e "
                   + "JOIN oferta o ON o.id_empresa = e.id_usuario "
                   + "LEFT JOIN inscripcion i ON i.id_oferta = o.id_oferta AND i.estado = 'activa' "
                   + "GROUP BY e.id_usuario, e.nombre "
                   + "ORDER BY inscritos DESC, e.nombre "
                   + "LIMIT ?";
        return filas(sql, limite, 2);
    }

    @Override
    public List<FilaEstadisticaVO> tecnologiasOfertaDemanda() throws DAOException {
        // Subconsultas para no multiplicar filas al combinar las dos relaciones
        String sql = "SELECT t.nombre, "
                   + "(SELECT count(*) FROM oferta_tecnologia ot JOIN oferta o ON o.id_oferta = ot.id_oferta "
                   + " WHERE ot.id_tecnologia = t.id_tecnologia AND " + VIGENTE + ") AS ofertas, "
                   + "(SELECT count(*) FROM estudiante_tecnologia et "
                   + " WHERE et.id_tecnologia = t.id_tecnologia) AS estudiantes "
                   + "FROM tecnologia t "
                   + "ORDER BY ofertas DESC, estudiantes DESC, t.nombre";
        return filas(sql, null, 2);
    }

    @Override
    public List<FilaEstadisticaVO> ofertasPorMes(int meses) throws DAOException {
        // generate_series crea todos los meses, también los que no tienen ofertas (valen 0)
        String sql = "SELECT to_char(m, 'YYYY-MM'), count(o.id_oferta) "
                   + "FROM generate_series(date_trunc('month', CURRENT_DATE) - (? - 1) * interval '1 month', "
                   + "                     date_trunc('month', CURRENT_DATE), interval '1 month') AS m "
                   + "LEFT JOIN oferta o ON date_trunc('month', o.fecha_publicacion) = m "
                   + "GROUP BY m ORDER BY m";
        return filas(sql, meses, 1);
    }

    @Override
    public List<FilaEstadisticaVO> ofertasPorEstado() throws DAOException {
        String sql = "SELECT CASE WHEN o.estado = 'cerrada' THEN 'cerrada' "
                   + "            WHEN o.fecha_limite < CURRENT_DATE THEN 'vencida' ELSE 'vigente' END AS e, "
                   + "       count(*) "
                   + "FROM oferta o GROUP BY e ORDER BY e DESC";
        return filas(sql, null, 1);
    }

    @Override
    public List<FilaEstadisticaVO> usuariosPorPerfil() throws DAOException {
        String sql = "SELECT rol, count(*), count(*) FILTER (WHERE estado_validacion = 'pendiente') "
                   + "FROM usuario GROUP BY rol ORDER BY count(*) DESC";
        return filas(sql, null, 2);
    }

    @Override
    public List<FilaEstadisticaVO> participacionPorTitulacion() throws DAOException {
        String sql = "SELECT t.nombre, count(DISTINCT es.id_usuario) AS estudiantes, "
                   + "count(DISTINCT i.id_estudiante) AS inscritos, "
                   + "(SELECT count(*) FROM oferta_titulacion x JOIN oferta o ON o.id_oferta = x.id_oferta "
                   + " WHERE x.id_titulacion = t.id_titulacion AND " + VIGENTE + ") AS ofertas "
                   + "FROM titulacion t "
                   + "JOIN estudiante es ON es.id_titulacion = t.id_titulacion "
                   + "JOIN usuario u ON u.id_usuario = es.id_usuario AND u.estado_validacion = 'validado' "
                   + "LEFT JOIN inscripcion i ON i.id_estudiante = es.id_usuario AND i.estado = 'activa' "
                   + "GROUP BY t.id_titulacion, t.nombre ORDER BY estudiantes DESC, t.nombre";
        return filas(sql, null, 3);
    }

    @Override
    public BigDecimal mediaInscripcionesPorEstudiante() throws DAOException {
        return valor("SELECT round(count(i.id_oferta)::numeric / NULLIF(count(DISTINCT es.id_usuario), 0), 1) "
                + "FROM estudiante es JOIN usuario u ON u.id_usuario = es.id_usuario "
                + "LEFT JOIN inscripcion i ON i.id_estudiante = es.id_usuario AND i.estado = 'activa' "
                + "WHERE u.estado_validacion = 'validado'");
    }

    @Override
    public int estudiantesActivosUltimoMes() throws DAOException {
        return valor("SELECT count(DISTINCT id_estudiante) FROM inscripcion "
                + "WHERE fecha_inscripcion >= now() - interval '30 days'").intValue();
    }

    /** Ejecuta una consulta que devuelve un único número. */
    private BigDecimal valor(String sql) throws DAOException {
        try (Connection c = dataSource.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            rs.next();
            return rs.getBigDecimal(1);
        } catch (SQLException e) {
            throw DAOException.desde("calcular las estadísticas", e);
        }
    }

    /**
     * Ejecuta una consulta cuya primera columna es el nombre y las siguientes, números.
     *
     * @param parametro  valor del único parámetro {@code ?} de la consulta, o {@code null} si no tiene
     * @param numValores número de columnas numéricas tras el nombre
     */
    private List<FilaEstadisticaVO> filas(String sql, Integer parametro, int numValores) throws DAOException {
        try (Connection c = dataSource.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            if (parametro != null) {
                ps.setInt(1, parametro);
            }
            List<FilaEstadisticaVO> lista = new ArrayList<>();
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Number[] valores = new Number[numValores];
                    for (int k = 0; k < numValores; k++) {
                        valores[k] = rs.getBigDecimal(k + 2);
                    }
                    lista.add(new FilaEstadisticaVO(rs.getString(1), valores));
                }
            }
            return lista;
        } catch (SQLException e) {
            throw DAOException.desde("calcular las estadísticas", e);
        }
    }
}
