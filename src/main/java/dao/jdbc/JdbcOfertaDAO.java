package dao.jdbc;

import java.sql.Array;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import javax.sql.DataSource;

import dao.DAOException;
import dao.OfertaDAO;
import vo.FiltroOfertasVO;
import vo.OfertaVO;

/**
 * Implementación de {@link OfertaDAO} con JDBC sobre PostgreSQL + PostGIS.
 */
public class JdbcOfertaDAO implements OfertaDAO {

    /**
     * Consulta común: la oferta, los nombres de su empresa, tipo y zona y sus
     * tecnologías. La ubicación (PostGIS) se separa en longitud y latitud.
     */
    /** Punto de referencia para las distancias: EINA, Campus Río Ebro (longitud, latitud). */
    private static final String EINA = "ST_SetSRID(ST_MakePoint(-0.8890, 41.6835), 4326)";

    private static final String SELECT =
            "SELECT o.id_oferta, o.id_empresa, o.id_tipo, o.id_zona, o.titulo, o.descripcion, o.requisitos, "
          + "o.remuneracion, o.horas_semanales, o.duracion_meses, o.modalidad, "
          + "ST_X(o.ubicacion) AS longitud, ST_Y(o.ubicacion) AS latitud, "
          + "o.fecha_publicacion, o.fecha_limite, o.estado, "
          + "e.nombre AS nombre_empresa, t.nombre AS nombre_tipo, z.nombre AS nombre_zona, "
          // Distancia a la EINA: coordenadas de la oferta o, si no tiene, el centro de su zona
          + "CASE WHEN o.modalidad = 'remoto' THEN NULL ELSE "
          + "  round((ST_DistanceSphere(COALESCE(o.ubicacion, z.centro), " + EINA + ") / 1000)::numeric, 1) "
          + "END AS distancia_km, "
          + "ARRAY(SELECT tc.nombre FROM oferta_tecnologia ot JOIN tecnologia tc "
          + "      ON tc.id_tecnologia = ot.id_tecnologia "
          + "      WHERE ot.id_oferta = o.id_oferta ORDER BY tc.nombre) AS tecnologias "
          + "FROM oferta o "
          + "JOIN empresa e ON e.id_usuario = o.id_empresa "
          + "JOIN tipo_oferta t ON t.id_tipo = o.id_tipo "
          + "LEFT JOIN zona z ON z.id_zona = o.id_zona ";

    private final DataSource dataSource;

    /**
     * Crea el DAO con el origen de conexiones indicado.
     *
     * @param dataSource origen de las conexiones a la base de datos
     */
    public JdbcOfertaDAO(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    @Override
    public int crear(OfertaVO o, List<Integer> idsTitulaciones, List<Integer> idsTecnologias)
            throws DAOException {
        String sqlOferta = "INSERT INTO oferta (id_empresa, id_tipo, id_zona, titulo, descripcion, requisitos, "
                         + "remuneracion, horas_semanales, duracion_meses, modalidad, ubicacion, fecha_limite) "
                         + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ST_SetSRID(ST_MakePoint(?, ?), 4326), ?) "
                         + "RETURNING id_oferta";
        try (Connection c = dataSource.getConnection()) {
            c.setAutoCommit(false);                       // empieza la transacción
            try {
                int id;
                try (PreparedStatement ps = c.prepareStatement(sqlOferta)) {
                    int i = rellenarCampos(ps, o);
                    ps.setObject(i, o.getFechaLimite(), Types.DATE);
                    try (ResultSet rs = ps.executeQuery()) {
                        rs.next();
                        id = rs.getInt(1);
                    }
                }
                insertarRelacion(c, "INSERT INTO oferta_titulacion (id_oferta, id_titulacion) VALUES (?, ?)",
                        id, idsTitulaciones);
                insertarRelacion(c, "INSERT INTO oferta_tecnologia (id_oferta, id_tecnologia) VALUES (?, ?)",
                        id, idsTecnologias);
                c.commit();                               // todo bien: se guarda todo
                o.setIdOferta(id);
                return id;
            } catch (SQLException e) {
                c.rollback();                             // algo falló: no se guarda nada
                throw e;
            }
        } catch (SQLException e) {
            throw DAOException.desde("crear la oferta", e);
        }
    }

    /** Inserta una fila (idOferta, id) en una tabla intermedia por cada id de la lista. */
    private void insertarRelacion(Connection c, String sql, int idOferta, List<Integer> ids)
            throws SQLException {
        if (ids == null) {
            return;
        }
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            for (int id : ids) {
                ps.setInt(1, idOferta);
                ps.setInt(2, id);
                ps.executeUpdate();
            }
        }
    }

    /** Rellena los 12 primeros parámetros, comunes a INSERT y UPDATE. Devuelve el siguiente índice. */
    private int rellenarCampos(PreparedStatement ps, OfertaVO o) throws SQLException {
        int i = 1;
        ps.setInt(i++, o.getIdEmpresa());
        ps.setInt(i++, o.getIdTipo());
        ps.setObject(i++, o.getIdZona(), Types.INTEGER);
        ps.setString(i++, o.getTitulo());
        ps.setString(i++, o.getDescripcion());
        ps.setString(i++, o.getRequisitos());
        ps.setBigDecimal(i++, o.getRemuneracion());
        ps.setInt(i++, o.getHorasSemanales());
        ps.setInt(i++, o.getDuracionMeses());
        ps.setString(i++, o.getModalidad());
        ps.setObject(i++, o.getLongitud(), Types.DOUBLE);
        ps.setObject(i++, o.getLatitud(), Types.DOUBLE);
        return i;
    }

    @Override
    public Optional<OfertaVO> buscarPorId(int idOferta) throws DAOException {
        List<OfertaVO> r = consultar(SELECT + "WHERE o.id_oferta = ?", "buscar la oferta", idOferta);
        return r.isEmpty() ? Optional.empty() : Optional.of(r.get(0));
    }

    @Override
    public List<OfertaVO> listarVigentes(FiltroOfertasVO f) throws DAOException {
        // La consulta se construye según los filtros elegidos, pero los valores siempre
        // van como parámetros (?), nunca pegados al texto SQL: así no hay inyección SQL.
        StringBuilder sql = new StringBuilder(SELECT + "WHERE o.estado = 'activa' AND o.fecha_limite >= CURRENT_DATE ");
        List<Object> parametros = new ArrayList<>();
        if (f != null) {
            if (f.getTexto() != null) {
                // Busca en título, descripción, empresa, tipo, zona y en la modalidad tal como se
                // muestra ("En remoto", "Híbrida"): en las pruebas se escribía "remoto" en el buscador
                sql.append("AND (o.titulo ILIKE ? ESCAPE '\\' OR o.descripcion ILIKE ? ESCAPE '\\' "
                         + "OR e.nombre ILIKE ? ESCAPE '\\' OR t.nombre ILIKE ? ESCAPE '\\' "
                         + "OR z.nombre ILIKE ? ESCAPE '\\' "
                         + "OR (CASE o.modalidad WHEN 'hibrida' THEN 'Híbrida' WHEN 'remoto' THEN 'En remoto' "
                         + "    ELSE 'Presencial' END) ILIKE ? ESCAPE '\\') ");
                String patron = "%" + escaparLike(f.getTexto()) + "%";
                for (int i = 0; i < 6; i++) {
                    parametros.add(patron);
                }
            }
            if (f.getIdTipo() != null) {
                sql.append("AND o.id_tipo = ? ");
                parametros.add(f.getIdTipo());
            }
            if (f.getIdTitulacion() != null) {
                sql.append("AND EXISTS (SELECT 1 FROM oferta_titulacion x WHERE x.id_oferta = o.id_oferta "
                         + "AND x.id_titulacion = ?) ");
                parametros.add(f.getIdTitulacion());
            }
            if (f.getIdTecnologia() != null) {
                sql.append("AND EXISTS (SELECT 1 FROM oferta_tecnologia x WHERE x.id_oferta = o.id_oferta "
                         + "AND x.id_tecnologia = ?) ");
                parametros.add(f.getIdTecnologia());
            }
            if (f.getModalidad() != null) {
                sql.append("AND o.modalidad = ? ");
                parametros.add(f.getModalidad());
            }
            if (f.getIdZona() != null) {
                sql.append("AND o.id_zona = ? ");
                parametros.add(f.getIdZona());
            }
            if (f.isSoloRemuneradas()) {
                sql.append("AND o.remuneracion > 0 ");
            }
        }
        if (f != null && FiltroOfertasVO.ORDEN_CERCANIA.equals(f.getOrden())) {
            sql.append("ORDER BY distancia_km ASC NULLS LAST, o.fecha_publicacion DESC, o.id_oferta");
        } else if (f != null && FiltroOfertasVO.ORDEN_REMUNERACION.equals(f.getOrden())) {
            sql.append("ORDER BY o.remuneracion DESC, o.fecha_publicacion DESC, o.id_oferta");
        } else {
            sql.append("ORDER BY o.fecha_publicacion DESC, o.id_oferta");
        }
        return consultar(sql.toString(), "buscar las ofertas", parametros.toArray());
    }

    /** Escapa los comodines de LIKE (% y _) para que se busquen como texto normal. */
    private static String escaparLike(String texto) {
        return texto.replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_");
    }

    @Override
    public List<OfertaVO> listarPorEmpresa(int idEmpresa) throws DAOException {
        List<OfertaVO> lista = consultar(SELECT + "WHERE o.id_empresa = ? "
                + "ORDER BY o.fecha_publicacion DESC, o.id_oferta DESC", "listar las ofertas de la empresa", idEmpresa);
        // Número de inscritos de cada oferta, en una sola consulta
        String sql = "SELECT i.id_oferta, count(*) FROM inscripcion i JOIN oferta o ON o.id_oferta = i.id_oferta "
                   + "WHERE o.id_empresa = ? AND i.estado = 'activa' GROUP BY i.id_oferta";
        try (Connection c = dataSource.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, idEmpresa);
            Map<Integer, Integer> inscritos = new HashMap<>();
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    inscritos.put(rs.getInt(1), rs.getInt(2));
                }
            }
            for (OfertaVO o : lista) {
                o.setNumInscritos(inscritos.getOrDefault(o.getIdOferta(), 0));
            }
            return lista;
        } catch (SQLException e) {
            throw DAOException.desde("contar los inscritos", e);
        }
    }

    @Override
    public boolean cerrar(int idOferta, int idEmpresa) throws DAOException {
        String sql = "UPDATE oferta SET estado = 'cerrada' WHERE id_oferta = ? AND id_empresa = ? AND estado = 'activa'";
        try (Connection c = dataSource.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, idOferta);
            ps.setInt(2, idEmpresa);
            return ps.executeUpdate() == 1;
        } catch (SQLException e) {
            throw DAOException.desde("cerrar la oferta", e);
        }
    }

    @Override
    public boolean actualizar(OfertaVO o) throws DAOException {
        String sql = "UPDATE oferta SET id_empresa = ?, id_tipo = ?, id_zona = ?, titulo = ?, descripcion = ?, "
                   + "requisitos = ?, remuneracion = ?, horas_semanales = ?, duracion_meses = ?, modalidad = ?, "
                   + "ubicacion = ST_SetSRID(ST_MakePoint(?, ?), 4326), fecha_limite = ?, estado = ? "
                   + "WHERE id_oferta = ?";
        try (Connection c = dataSource.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            int i = rellenarCampos(ps, o);
            ps.setObject(i++, o.getFechaLimite(), Types.DATE);
            ps.setString(i++, o.getEstado());
            ps.setInt(i, o.getIdOferta());
            return ps.executeUpdate() == 1;
        } catch (SQLException e) {
            throw DAOException.desde("actualizar la oferta", e);
        }
    }

    @Override
    public boolean borrar(int idOferta) throws DAOException {
        // Sin borrado en cascada: primero las filas que apuntan a la oferta, todo o nada.
        String[] sqls = {
            "DELETE FROM inscripcion WHERE id_oferta = ?",
            "DELETE FROM oferta_tecnologia WHERE id_oferta = ?",
            "DELETE FROM oferta_titulacion WHERE id_oferta = ?",
            "DELETE FROM oferta WHERE id_oferta = ?"
        };
        try (Connection c = dataSource.getConnection()) {
            c.setAutoCommit(false);
            try {
                int borradas = 0;
                for (String sql : sqls) {
                    try (PreparedStatement ps = c.prepareStatement(sql)) {
                        ps.setInt(1, idOferta);
                        borradas = ps.executeUpdate();
                    }
                }
                c.commit();
                return borradas == 1;
            } catch (SQLException e) {
                c.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw DAOException.desde("borrar la oferta", e);
        }
    }

    /** Ejecuta un SELECT con parámetros y convierte cada fila en un OfertaVO. */
    private List<OfertaVO> consultar(String sql, String accion, Object... parametros) throws DAOException {
        try (Connection c = dataSource.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            for (int i = 0; i < parametros.length; i++) {
                ps.setObject(i + 1, parametros[i]);
            }
            List<OfertaVO> lista = new ArrayList<>();
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(leer(rs));
                }
            }
            return lista;
        } catch (SQLException e) {
            throw DAOException.desde(accion, e);
        }
    }

    /** Correspondencia columna → atributo del VO. */
    private static OfertaVO leer(ResultSet rs) throws SQLException {
        OfertaVO o = new OfertaVO();
        o.setIdOferta(rs.getInt("id_oferta"));
        o.setIdEmpresa(rs.getInt("id_empresa"));
        o.setIdTipo(rs.getInt("id_tipo"));
        o.setIdZona(rs.getObject("id_zona", Integer.class));
        o.setTitulo(rs.getString("titulo"));
        o.setDescripcion(rs.getString("descripcion"));
        o.setRequisitos(rs.getString("requisitos"));
        o.setRemuneracion(rs.getBigDecimal("remuneracion"));
        o.setHorasSemanales(rs.getInt("horas_semanales"));
        o.setDuracionMeses(rs.getInt("duracion_meses"));
        o.setModalidad(rs.getString("modalidad"));
        o.setLongitud(rs.getObject("longitud", Double.class));
        o.setLatitud(rs.getObject("latitud", Double.class));
        o.setFechaPublicacion(rs.getObject("fecha_publicacion", LocalDate.class));
        o.setFechaLimite(rs.getObject("fecha_limite", LocalDate.class));
        o.setEstado(rs.getString("estado"));
        o.setNombreEmpresa(rs.getString("nombre_empresa"));
        o.setNombreTipo(rs.getString("nombre_tipo"));
        o.setNombreZona(rs.getString("nombre_zona"));
        o.setDistanciaKm(rs.getBigDecimal("distancia_km"));
        Array tecnologias = rs.getArray("tecnologias");
        if (tecnologias != null) {
            o.setTecnologias(new ArrayList<>(Arrays.asList((String[]) tecnologias.getArray())));
        }
        return o;
    }
}
