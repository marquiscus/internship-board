package dao.jdbc;

import java.sql.Array;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import javax.sql.DataSource;

import dao.DAOException;
import dao.UsuarioDAO;
import vo.EmpresaVO;
import vo.EstudianteVO;
import vo.PerfilVO;
import vo.UsuarioVO;

/**
 * Implementación de {@link UsuarioDAO} con JDBC.
 */
public class JdbcUsuarioDAO implements UsuarioDAO {

    private static final String INSERT_USUARIO =
            "INSERT INTO usuario (correo, contrasena_hash, telefono, rol, estado_validacion, fecha_validacion) "
          + "VALUES (?, ?, ?, ?, ?, CASE WHEN ? = 'validado' THEN now() END) RETURNING id_usuario";

    private final DataSource dataSource;

    /**
     * Crea el DAO con el origen de conexiones indicado.
     *
     * @param dataSource origen de las conexiones a la base de datos
     */
    public JdbcUsuarioDAO(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    @Override
    public Optional<UsuarioVO> buscarPorCorreo(String correo) throws DAOException {
        // El nombre se toma de la tabla del subtipo que corresponda
        String sql = "SELECT u.*, COALESCE(es.nombre, em.nombre, ad.nombre) AS nombre "
                   + "FROM usuario u "
                   + "LEFT JOIN estudiante es ON es.id_usuario = u.id_usuario "
                   + "LEFT JOIN empresa em ON em.id_usuario = u.id_usuario "
                   + "LEFT JOIN administrador ad ON ad.id_usuario = u.id_usuario "
                   + "WHERE lower(u.correo) = lower(?)";
        try (Connection c = dataSource.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, correo);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return Optional.empty();
                }
                UsuarioVO u = new UsuarioVO();
                u.setIdUsuario(rs.getInt("id_usuario"));
                u.setCorreo(rs.getString("correo"));
                u.setContrasenaHash(rs.getString("contrasena_hash"));
                u.setTelefono(rs.getString("telefono"));
                u.setRol(rs.getString("rol"));
                u.setEstadoValidacion(rs.getString("estado_validacion"));
                u.setFechaRegistro(rs.getObject("fecha_registro", LocalDateTime.class));
                u.setNombre(rs.getString("nombre"));
                return Optional.of(u);
            }
        } catch (SQLException e) {
            throw DAOException.desde("buscar el usuario", e);
        }
    }

    @Override
    public Optional<PerfilVO> buscarPerfil(int idUsuario) throws DAOException {
        String sql = "SELECT u.rol, u.correo, u.telefono, u.estado_validacion, u.fecha_registro, "
                   + "COALESCE(es.nombre, em.nombre, 'Administración Bolsa EINA') AS nombre, "
                   + "es.apellidos, t.nombre AS titulacion, es.situacion, es.curso, es.disponibilidad, "
                   + "em.cif, em.sector, em.descripcion, em.web, "
                   + "ARRAY(SELECT tc.nombre FROM estudiante_tecnologia et JOIN tecnologia tc "
                   + "      ON tc.id_tecnologia = et.id_tecnologia "
                   + "      WHERE et.id_estudiante = u.id_usuario ORDER BY tc.nombre) AS tecnologias "
                   + "FROM usuario u "
                   + "LEFT JOIN estudiante es ON es.id_usuario = u.id_usuario "
                   + "LEFT JOIN titulacion t ON t.id_titulacion = es.id_titulacion "
                   + "LEFT JOIN empresa em ON em.id_usuario = u.id_usuario "
                   + "WHERE u.id_usuario = ?";
        try (Connection c = dataSource.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, idUsuario);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return Optional.empty();
                }
                PerfilVO p = new PerfilVO();
                p.setRol(rs.getString("rol"));
                p.setCorreo(rs.getString("correo"));
                p.setTelefono(rs.getString("telefono"));
                p.setEstadoValidacion(rs.getString("estado_validacion"));
                p.setFechaRegistro(rs.getObject("fecha_registro", LocalDateTime.class));
                p.setNombre(rs.getString("nombre"));
                p.setApellidos(rs.getString("apellidos"));
                p.setTitulacion(rs.getString("titulacion"));
                p.setSituacion(rs.getString("situacion"));
                p.setCurso(rs.getObject("curso", Integer.class));
                p.setDisponibilidad(rs.getString("disponibilidad"));
                p.setCif(rs.getString("cif"));
                p.setSector(rs.getString("sector"));
                p.setDescripcion(rs.getString("descripcion"));
                p.setWeb(rs.getString("web"));
                Array tecnologias = rs.getArray("tecnologias");
                if (tecnologias != null) {
                    p.setTecnologias(new ArrayList<>(Arrays.asList((String[]) tecnologias.getArray())));
                }
                return Optional.of(p);
            }
        } catch (SQLException e) {
            throw DAOException.desde("cargar el perfil", e);
        }
    }

    @Override
    public List<UsuarioVO> listarPendientes() throws DAOException {
        String sql = "SELECT u.id_usuario, u.correo, u.rol, u.estado_validacion, u.fecha_registro, "
                   + "COALESCE(es.nombre || ' ' || es.apellidos, em.nombre) AS nombre "
                   + "FROM usuario u "
                   + "LEFT JOIN estudiante es ON es.id_usuario = u.id_usuario "
                   + "LEFT JOIN empresa em ON em.id_usuario = u.id_usuario "
                   + "WHERE u.estado_validacion = 'pendiente' AND u.rol <> 'administrador' "
                   + "ORDER BY u.fecha_registro";
        try (Connection c = dataSource.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            List<UsuarioVO> lista = new ArrayList<>();
            while (rs.next()) {
                UsuarioVO u = new UsuarioVO();
                u.setIdUsuario(rs.getInt("id_usuario"));
                u.setCorreo(rs.getString("correo"));
                u.setRol(rs.getString("rol"));
                u.setEstadoValidacion(rs.getString("estado_validacion"));
                u.setFechaRegistro(rs.getObject("fecha_registro", LocalDateTime.class));
                u.setNombre(rs.getString("nombre"));
                lista.add(u);
            }
            return lista;
        } catch (SQLException e) {
            throw DAOException.desde("listar las cuentas pendientes", e);
        }
    }

    @Override
    public boolean resolverValidacion(int idUsuario, String nuevoEstado, int idAdmin) throws DAOException {
        String sql = "UPDATE usuario SET estado_validacion = ?, id_admin_validador = ?, fecha_validacion = now() "
                   + "WHERE id_usuario = ? AND estado_validacion = 'pendiente'";
        try (Connection c = dataSource.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, nuevoEstado);
            ps.setInt(2, idAdmin);
            ps.setInt(3, idUsuario);
            return ps.executeUpdate() == 1;
        } catch (SQLException e) {
            throw DAOException.desde("cambiar el estado de la cuenta", e);
        }
    }

    @Override
    public int registrarEstudiante(UsuarioVO u, EstudianteVO e) throws DAOException {
        String sql = "INSERT INTO estudiante (id_usuario, nombre, apellidos, id_titulacion, situacion, curso, "
                   + "disponibilidad) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection c = dataSource.getConnection()) {
            c.setAutoCommit(false);                       // las dos filas o ninguna
            try {
                int id = insertarUsuario(c, u, UsuarioVO.ESTUDIANTE);
                try (PreparedStatement ps = c.prepareStatement(sql)) {
                    ps.setInt(1, id);
                    ps.setString(2, e.getNombre());
                    ps.setString(3, e.getApellidos());
                    ps.setInt(4, e.getIdTitulacion());
                    ps.setString(5, e.getSituacion());
                    ps.setObject(6, e.getCurso(), Types.INTEGER);
                    ps.setString(7, e.getDisponibilidad());
                    ps.executeUpdate();
                }
                c.commit();
                return id;
            } catch (SQLException ex) {
                c.rollback();
                throw ex;
            }
        } catch (SQLException ex) {
            throw DAOException.desde("registrar al estudiante", ex);
        }
    }

    @Override
    public int registrarEmpresa(UsuarioVO u, EmpresaVO e) throws DAOException {
        String sql = "INSERT INTO empresa (id_usuario, nombre, cif, sector, descripcion, web) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection c = dataSource.getConnection()) {
            c.setAutoCommit(false);                       // las dos filas o ninguna
            try {
                int id = insertarUsuario(c, u, UsuarioVO.EMPRESA);
                try (PreparedStatement ps = c.prepareStatement(sql)) {
                    ps.setInt(1, id);
                    ps.setString(2, e.getNombre());
                    ps.setString(3, e.getCif());
                    ps.setString(4, e.getSector());
                    ps.setString(5, e.getDescripcion());
                    ps.setString(6, e.getWeb());
                    ps.executeUpdate();
                }
                c.commit();
                return id;
            } catch (SQLException ex) {
                c.rollback();
                throw ex;
            }
        } catch (SQLException ex) {
            throw DAOException.desde("registrar la empresa", ex);
        }
    }

    /** Inserta la fila común en {@code usuario} dentro de la transacción en curso. */
    private int insertarUsuario(Connection c, UsuarioVO u, String rol) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(INSERT_USUARIO)) {
            ps.setString(1, u.getCorreo());
            ps.setString(2, u.getContrasenaHash());
            ps.setString(3, u.getTelefono());
            ps.setString(4, rol);
            ps.setString(5, u.getEstadoValidacion());
            ps.setString(6, u.getEstadoValidacion());
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }
}
