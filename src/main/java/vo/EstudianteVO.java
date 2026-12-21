package vo;

import java.io.Serializable;

/**
 * Value Object de un estudiante o titulado (tabla {@code bolsa.estudiante}).
 * Su identificador es el del usuario al que pertenece.
 */
public class EstudianteVO implements Serializable {

    private static final long serialVersionUID = 1L;

    /** Identificador del usuario. */
    private int idUsuario;
    /** Nombre. */
    private String nombre;
    /** Apellidos. */
    private String apellidos;
    /** Identificador de la titulación que cursa o ha cursado. */
    private int idTitulacion;
    /** Situación: cursando o titulado. */
    private String situacion;
    /** Curso (1 a 6), o {@code null} si está titulado. */
    private Integer curso;
    /** Disponibilidad horaria, o {@code null}. */
    private String disponibilidad;

    /** Crea un estudiante vacío. */
    public EstudianteVO() {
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
     * Devuelve nombre.
     *
     * @return nombre
     */
    public String getNombre() { return nombre; }

    /**
     * Establece nombre.
     *
     * @param nombre nombre
     */
    public void setNombre(String nombre) { this.nombre = nombre; }

    /**
     * Devuelve apellidos.
     *
     * @return apellidos
     */
    public String getApellidos() { return apellidos; }

    /**
     * Establece apellidos.
     *
     * @param apellidos apellidos
     */
    public void setApellidos(String apellidos) { this.apellidos = apellidos; }

    /**
     * Devuelve identificador de la titulación que cursa o ha cursado.
     *
     * @return identificador de la titulación que cursa o ha cursado
     */
    public int getIdTitulacion() { return idTitulacion; }

    /**
     * Establece identificador de la titulación.
     *
     * @param idTitulacion identificador de la titulación
     */
    public void setIdTitulacion(int idTitulacion) { this.idTitulacion = idTitulacion; }

    /**
     * Devuelve situación.
     *
     * @return situación: cursando o titulado
     */
    public String getSituacion() { return situacion; }

    /**
     * Establece cursando o titulado.
     *
     * @param situacion cursando o titulado
     */
    public void setSituacion(String situacion) { this.situacion = situacion; }

    /**
     * Devuelve curso.
     *
     * @return curso (1 a 6), o {@code null} si está titulado
     */
    public Integer getCurso() { return curso; }

    /**
     * Establece curso, o {@code null}.
     *
     * @param curso curso, o {@code null}
     */
    public void setCurso(Integer curso) { this.curso = curso; }

    /**
     * Devuelve disponibilidad horaria, o {@code null}.
     *
     * @return disponibilidad horaria, o {@code null}
     */
    public String getDisponibilidad() { return disponibilidad; }

    /**
     * Establece disponibilidad horaria.
     *
     * @param disponibilidad disponibilidad horaria
     */
    public void setDisponibilidad(String disponibilidad) { this.disponibilidad = disponibilidad; }
}
