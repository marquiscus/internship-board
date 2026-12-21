package dao;

import java.util.List;
import java.util.Optional;

import vo.EmpresaVO;
import vo.EstudianteVO;
import vo.PerfilVO;
import vo.UsuarioVO;

/**
 * Operaciones de acceso a datos sobre los usuarios y sus subtipos.
 */
public interface UsuarioDAO {

    /**
     * Busca un usuario por su correo (sin distinguir mayúsculas), incluida su
     * contraseña cifrada y su nombre.
     *
     * @param correo correo electrónico
     * @return el usuario, o vacío si no existe
     * @throws DAOException si falla el acceso a la base de datos
     */
    Optional<UsuarioVO> buscarPorCorreo(String correo) throws DAOException;

    /**
     * Crea un estudiante: su fila en {@code usuario} y en {@code estudiante}, en una
     * transacción (la especialización de la jerarquía es total).
     *
     * @param usuario    datos comunes (correo, contraseña cifrada, estado)
     * @param estudiante datos del estudiante
     * @return identificador del nuevo usuario
     * @throws DAOException si falla el guardado (por ejemplo, correo repetido)
     */
    int registrarEstudiante(UsuarioVO usuario, EstudianteVO estudiante) throws DAOException;

    /**
     * Crea una empresa: su fila en {@code usuario} y en {@code empresa}, en una transacción.
     *
     * @param usuario datos comunes (correo, contraseña cifrada, estado)
     * @param empresa datos de la empresa
     * @return identificador del nuevo usuario
     * @throws DAOException si falla el guardado (por ejemplo, correo o CIF repetido)
     */
    int registrarEmpresa(UsuarioVO usuario, EmpresaVO empresa) throws DAOException;

    /**
     * Cuentas de estudiantes y empresas pendientes de validar, las más antiguas primero.
     *
     * @return lista de usuarios pendientes (con su nombre)
     * @throws DAOException si falla el acceso a la base de datos
     */
    List<UsuarioVO> listarPendientes() throws DAOException;

    /**
     * Valida o rechaza una cuenta que estaba pendiente, anotando qué administrador lo hizo.
     *
     * @param idUsuario   cuenta
     * @param nuevoEstado {@code validado} o {@code rechazado}
     * @param idAdmin     administrador que toma la decisión
     * @return {@code false} si la cuenta no existe o ya no estaba pendiente
     * @throws DAOException si falla el acceso a la base de datos
     */
    boolean resolverValidacion(int idUsuario, String nuevoEstado, int idAdmin) throws DAOException;

    /**
     * Datos de la cuenta y de su subtipo para la pantalla «Mi perfil».
     *
     * @param idUsuario cuenta
     * @return el perfil, o vacío si la cuenta no existe
     * @throws DAOException si falla el acceso a la base de datos
     */
    Optional<PerfilVO> buscarPerfil(int idUsuario) throws DAOException;
}
