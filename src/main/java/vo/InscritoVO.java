package vo;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Estudiante inscrito en una oferta, tal como lo ve la empresa que la publicó.
 *
 * <p>Solo contiene los datos necesarios para valorar el perfil y contactar con él
 * (protección de datos: la empresa no ve el resto de la información del estudiante).</p>
 */
public class InscritoVO {

    /** Identificador del estudiante. */
    private int idEstudiante;
    /** Nombre. */
    private String nombre;
    /** Apellidos. */
    private String apellidos;
    /** Correo de contacto. */
    private String correo;
    /** Teléfono de contacto (puede ser {@code null}). */
    private String telefono;
    /** Nombre de la titulación que cursa o ha cursado. */
    private String titulacion;
    /** {@code cursando} o {@code titulado}. */
    private String situacion;
    /** Curso actual, o {@code null} si está titulado. */
    private Integer curso;
    /** Disponibilidad horaria (puede ser {@code null}). */
    private String disponibilidad;
    /** Tecnologías que domina. */
    private List<String> tecnologias = new ArrayList<>();
    /** Día en que se inscribió. */
    private LocalDate fechaInscripcion;

    /** Crea un objeto vacío; los datos se asignan con los métodos set. */
    public InscritoVO() {
    }

    /**
     * Devuelve identificador del estudiante.
     *
     * @return identificador del estudiante
     */
    public int getIdEstudiante() { return idEstudiante; }

    /**
     * Establece identificador del estudiante.
     *
     * @param idEstudiante identificador del estudiante
     */
    public void setIdEstudiante(int idEstudiante) { this.idEstudiante = idEstudiante; }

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
     * Devuelve correo de contacto.
     *
     * @return correo de contacto
     */
    public String getCorreo() { return correo; }

    /**
     * Establece correo de contacto.
     *
     * @param correo correo de contacto
     */
    public void setCorreo(String correo) { this.correo = correo; }

    /**
     * Devuelve teléfono de contacto.
     *
     * @return teléfono de contacto (puede ser {@code null})
     */
    public String getTelefono() { return telefono; }

    /**
     * Establece teléfono de contacto.
     *
     * @param telefono teléfono de contacto
     */
    public void setTelefono(String telefono) { this.telefono = telefono; }

    /**
     * Devuelve nombre de la titulación que cursa o ha cursado.
     *
     * @return nombre de la titulación que cursa o ha cursado
     */
    public String getTitulacion() { return titulacion; }

    /**
     * Establece nombre de la titulación.
     *
     * @param titulacion nombre de la titulación
     */
    public void setTitulacion(String titulacion) { this.titulacion = titulacion; }

    /**
     * Devuelve la situación académica: {@code cursando} o {@code titulado}.
     *
     * @return {@code cursando} o {@code titulado}
     */
    public String getSituacion() { return situacion; }

    /**
     * Establece la situación académica: {@code cursando} o {@code titulado}.
     *
     * @param situacion {@code cursando} o {@code titulado}
     */
    public void setSituacion(String situacion) { this.situacion = situacion; }

    /**
     * Devuelve curso actual, o {@code null} si está titulado.
     *
     * @return curso actual, o {@code null} si está titulado
     */
    public Integer getCurso() { return curso; }

    /**
     * Establece curso actual.
     *
     * @param curso curso actual
     */
    public void setCurso(Integer curso) { this.curso = curso; }

    /**
     * Devuelve disponibilidad horaria.
     *
     * @return disponibilidad horaria (puede ser {@code null})
     */
    public String getDisponibilidad() { return disponibilidad; }

    /**
     * Establece disponibilidad horaria.
     *
     * @param disponibilidad disponibilidad horaria
     */
    public void setDisponibilidad(String disponibilidad) { this.disponibilidad = disponibilidad; }

    /**
     * Devuelve tecnologías que domina.
     *
     * @return tecnologías que domina
     */
    public List<String> getTecnologias() { return tecnologias; }

    /**
     * Establece tecnologías que domina.
     *
     * @param tecnologias tecnologías que domina
     */
    public void setTecnologias(List<String> tecnologias) { this.tecnologias = tecnologias; }

    /**
     * Devuelve día en que se inscribió.
     *
     * @return día en que se inscribió
     */
    public LocalDate getFechaInscripcion() { return fechaInscripcion; }

    /**
     * Establece día en que se inscribió.
     *
     * @param fechaInscripcion día en que se inscribió
     */
    public void setFechaInscripcion(LocalDate fechaInscripcion) { this.fechaInscripcion = fechaInscripcion; }
}
