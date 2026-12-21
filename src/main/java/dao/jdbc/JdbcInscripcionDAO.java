package dao.jdbc;

import java.sql.Array;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import javax.sql.DataSource;

import dao.DAOException;
import dao.InscripcionDAO;
import vo.InscripcionVO;
import vo.InscritoVO;

/**
 * Implementación de {@link InscripcionDAO} con JDBC sobre PostgreSQL.
 */
public class JdbcInscripcionDAO implements InscripcionDAO {

    private final DataSource dataSource;

    /**
     * Crea el DAO con el origen de conexiones indicado.
     *
     * @param dataSource origen de las conexiones a la base de datos
     */
    public JdbcInscripcionDAO(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    @Override
    public boolean inscribir(int idEstudiante, int idOferta) throws DAOException {
        // Si ya existe la fila (misma clave primaria) solo se reactiva cuando estaba cancelada;
        // si estaba activa no se toca nada y executeUpdate devuelve 0.
        String sql = "INSERT INTO inscripcion (id_estudiante, id_oferta) VALUES (?, ?) "
                   + "ON CONFLICT (id_estudiante, id_oferta) DO UPDATE "
                   + "SET estado = 'activa', fecha_inscripcion = now() "
                   + "WHERE inscripcion.estado = 'cancelada'";
        return actualizar(sql, idEstudiante, idOferta, "inscribirse en la oferta");
    }

    @Override
    public boolean cancelar(int idEstudiante, int idOferta) throws DAOException {
        String sql = "UPDATE inscripcion SET estado = 'cancelada' "
                   + "WHERE id_estudiante = ? AND id_oferta = ? AND estado = 'activa'";
        return actualizar(sql, idEstudiante, idOferta, "cancelar la inscripción");
    }

    @Override
    public boolean estaInscrito(int idEstudiante, int idOferta) throws DAOException {
        String sql = "SELECT 1 FROM inscripcion WHERE id_estudiante = ? AND id_oferta = ? AND estado = 'activa'";
        try (Connection c = dataSource.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, idEstudiante);
            ps.setInt(2, idOferta);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            throw DAOException.desde("consultar la inscripción", e);
        }
    }

    @Override
    public List<InscripcionVO> listarPorEstudiante(int idEstudiante) throws DAOException {
        String sql = "SELECT i.id_estudiante, i.id_oferta, i.fecha_inscripcion::date AS fecha, i.estado, "
                   + "o.titulo, e.nombre AS nombre_empresa, "
                   + "(o.estado = 'activa' AND o.fecha_limite >= CURRENT_DATE) AS oferta_abierta "
                   + "FROM inscripcion i "
                   + "JOIN oferta o ON o.id_oferta = i.id_oferta "
                   + "JOIN empresa e ON e.id_usuario = o.id_empresa "
                   + "WHERE i.id_estudiante = ? "
                   + "ORDER BY i.fecha_inscripcion DESC";
        try (Connection c = dataSource.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, idEstudiante);
            List<InscripcionVO> lista = new ArrayList<>();
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    InscripcionVO i = new InscripcionVO();
                    i.setIdEstudiante(rs.getInt("id_estudiante"));
                    i.setIdOferta(rs.getInt("id_oferta"));
                    i.setFechaInscripcion(rs.getObject("fecha", LocalDate.class));
                    i.setEstado(rs.getString("estado"));
                    i.setTituloOferta(rs.getString("titulo"));
                    i.setNombreEmpresa(rs.getString("nombre_empresa"));
                    i.setOfertaAbierta(rs.getBoolean("oferta_abierta"));
                    lista.add(i);
                }
            }
            return lista;
        } catch (SQLException e) {
            throw DAOException.desde("listar las inscripciones", e);
        }
    }

    @Override
    public List<InscritoVO> listarInscritos(int idOferta) throws DAOException {
        String sql = "SELECT es.id_usuario, es.nombre, es.apellidos, u.correo, u.telefono, t.nombre AS titulacion, "
                   + "es.situacion, es.curso, es.disponibilidad, i.fecha_inscripcion::date AS fecha, "
                   + "ARRAY(SELECT tc.nombre FROM estudiante_tecnologia et JOIN tecnologia tc "
                   + "      ON tc.id_tecnologia = et.id_tecnologia "
                   + "      WHERE et.id_estudiante = es.id_usuario ORDER BY tc.nombre) AS tecnologias "
                   + "FROM inscripcion i "
                   + "JOIN estudiante es ON es.id_usuario = i.id_estudiante "
                   + "JOIN usuario u ON u.id_usuario = es.id_usuario "
                   + "JOIN titulacion t ON t.id_titulacion = es.id_titulacion "
                   + "WHERE i.id_oferta = ? AND i.estado = 'activa' "
                   + "ORDER BY i.fecha_inscripcion";
        try (Connection c = dataSource.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, idOferta);
            List<InscritoVO> lista = new ArrayList<>();
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    InscritoVO x = new InscritoVO();
                    x.setIdEstudiante(rs.getInt("id_usuario"));
                    x.setNombre(rs.getString("nombre"));
                    x.setApellidos(rs.getString("apellidos"));
                    x.setCorreo(rs.getString("correo"));
                    x.setTelefono(rs.getString("telefono"));
                    x.setTitulacion(rs.getString("titulacion"));
                    x.setSituacion(rs.getString("situacion"));
                    x.setCurso(rs.getObject("curso", Integer.class));
                    x.setDisponibilidad(rs.getString("disponibilidad"));
                    x.setFechaInscripcion(rs.getObject("fecha", LocalDate.class));
                    Array tecnologias = rs.getArray("tecnologias");
                    if (tecnologias != null) {
                        x.setTecnologias(new ArrayList<>(Arrays.asList((String[]) tecnologias.getArray())));
                    }
                    lista.add(x);
                }
            }
            return lista;
        } catch (SQLException e) {
            throw DAOException.desde("listar los inscritos", e);
        }
    }

    /** Ejecuta un INSERT/UPDATE con (idEstudiante, idOferta) y dice si ha cambiado alguna fila. */
    private boolean actualizar(String sql, int idEstudiante, int idOferta, String accion) throws DAOException {
        try (Connection c = dataSource.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, idEstudiante);
            ps.setInt(2, idOferta);
            return ps.executeUpdate() == 1;
        } catch (SQLException e) {
            throw DAOException.desde(accion, e);
        }
    }
}
