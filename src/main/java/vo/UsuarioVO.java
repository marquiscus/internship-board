package vo;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * Value Object de un usuario (tabla {@code bolsa.usuario}): los datos comunes a
 * estudiantes, empresas y administradores.
 *
 * <p>Es también el objeto que se guarda en la sesión al iniciar sesión; en ese caso
 * {@code contrasenaHash} se deja a {@code null}.</p>
 */
public class UsuarioVO implements Serializable {

    private static final long serialVersionUID = 1L;

    /** Rol de estudiante o titulado. */
    public static final String ESTUDIANTE = "estudiante";
    /** Rol de empresa. */
    public static final String EMPRESA = "empresa";
    /** Rol de administrador. */
    public static final String ADMINISTRADOR = "administrador";

    /** Identificador del usuario. */
    private int idUsuario;
    /** Correo electrónico (en minúsculas). */
    private String correo;
    /** Contraseña cifrada, o {@code null} si no se ha cargado. */
    private String contrasenaHash;
    /** Teléfono, o {@code null}. */
    private String telefono;
    /** Rol: estudiante, empresa o administrador. */
    private String rol;
    /** Estado: pendiente, validado o rechazado. */
    private String estadoValidacion;
    /** Fecha y hora de registro. */
    private LocalDateTime fechaRegistro;
    /** Nombre para mostrar (del estudiante, la empresa o el administrador). */
    private String nombre;

    /** Crea un usuario vacío. */
    public UsuarioVO() {
    }

    /**
     * Devuelve identificador del usuario.
     *
     * @return identificador del usuario
     */
    public int getIdUsuario() { return idUsuario; }

    /**
     * Establece identificador del usuario.
     *
     * @param idUsuario identificador del usuario
     */
    public void setIdUsuario(int idUsuario) { this.idUsuario = idUsuario; }

    /**
     * Devuelve correo electrónico.
     *
     * @return correo electrónico (en minúsculas)
     */
    public String getCorreo() { return correo; }

    /**
     * Establece correo electrónico.
     *
     * @param correo correo electrónico
     */
    public void setCorreo(String correo) { this.correo = correo; }

    /**
     * Devuelve contraseña cifrada, o {@code null} si no se ha cargado.
     *
     * @return contraseña cifrada, o {@code null} si no se ha cargado
     */
    public String getContrasenaHash() { return contrasenaHash; }

    /**
     * Establece contraseña cifrada.
     *
     * @param contrasenaHash contraseña cifrada
     */
    public void setContrasenaHash(String contrasenaHash) { this.contrasenaHash = contrasenaHash; }

    /**
     * Devuelve teléfono, o {@code null}.
     *
     * @return teléfono, o {@code null}
     */
    public String getTelefono() { return telefono; }

    /**
     * Establece teléfono.
     *
     * @param telefono teléfono
     */
    public void setTelefono(String telefono) { this.telefono = telefono; }

    /**
     * Devuelve rol.
     *
     * @return rol: estudiante, empresa o administrador
     */
    public String getRol() { return rol; }

    /**
     * Establece estudiante, empresa o administrador.
     *
     * @param rol estudiante, empresa o administrador
     */
    public void setRol(String rol) { this.rol = rol; }

    /**
     * Devuelve estado.
     *
     * @return estado: pendiente, validado o rechazado
     */
    public String getEstadoValidacion() { return estadoValidacion; }

    /**
     * Establece pendiente, validado o rechazado.
     *
     * @param estadoValidacion pendiente, validado o rechazado
     */
    public void setEstadoValidacion(String estadoValidacion) { this.estadoValidacion = estadoValidacion; }

    /**
     * Devuelve fecha y hora de registro.
     *
     * @return fecha y hora de registro
     */
    public LocalDateTime getFechaRegistro() { return fechaRegistro; }

    /**
     * Establece fecha y hora de registro.
     *
     * @param fechaRegistro fecha y hora de registro
     */
    public void setFechaRegistro(LocalDateTime fechaRegistro) { this.fechaRegistro = fechaRegistro; }

    /**
     * Devuelve nombre para mostrar.
     *
     * @return nombre para mostrar (del estudiante, la empresa o el administrador)
     */
    public String getNombre() { return nombre; }

    /**
     * Establece nombre para mostrar.
     *
     * @param nombre nombre para mostrar
     */
    public void setNombre(String nombre) { this.nombre = nombre; }

    /**
     * Indica si la cuenta está validada.
     *
     * @return {@code true} si la cuenta está validada
     */
    public boolean isValidado() { return "validado".equals(estadoValidacion); }
}
