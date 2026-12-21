package vo;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Datos que se muestran en la pantalla «Mi perfil». Junta los datos comunes de la
 * cuenta y los del subtipo (estudiante o empresa); los que no corresponden al rol
 * quedan a {@code null}.
 */
public class PerfilVO {

    // Comunes
    /** Rol de la cuenta. */
    private String rol;
    /** Correo. */
    private String correo;
    /** Teléfono (puede ser {@code null}). */
    private String telefono;
    /** Pendiente, validado o rechazado. */
    private String estadoValidacion;
    /** Fecha y hora de registro. */
    private LocalDateTime fechaRegistro;
    /** Nombre del estudiante o de la empresa (o «Administración Bolsa EINA»). */
    private String nombre;

    // Estudiante
    /** Apellidos del estudiante. */
    private String apellidos;
    /** Nombre de la titulación del estudiante. */
    private String titulacion;
    /** Cursando o titulado. */
    private String situacion;
    /** Curso, o {@code null} si está titulado. */
    private Integer curso;
    /** Disponibilidad horaria. */
    private String disponibilidad;
    /** Tecnologías que domina el estudiante. */
    private List<String> tecnologias = new ArrayList<>();

    // Empresa
    /** CIF de la empresa. */
    private String cif;
    /** Sector de la empresa. */
    private String sector;
    /** Descripción de la empresa. */
    private String descripcion;
    /** Web de la empresa. */
    private String web;

    /** Crea un objeto vacío; los datos se asignan con los métodos set. */
    public PerfilVO() {
    }

    /**
     * Devuelve rol de la cuenta.
     *
     * @return rol de la cuenta
     */
    public String getRol() { return rol; }

    /**
     * Establece rol de la cuenta.
     *
     * @param rol rol de la cuenta
     */
    public void setRol(String rol) { this.rol = rol; }

    /**
     * Devuelve correo.
     *
     * @return correo
     */
    public String getCorreo() { return correo; }

    /**
     * Establece correo.
     *
     * @param correo correo
     */
    public void setCorreo(String correo) { this.correo = correo; }

    /**
     * Devuelve teléfono.
     *
     * @return teléfono (puede ser {@code null})
     */
    public String getTelefono() { return telefono; }

    /**
     * Establece teléfono.
     *
     * @param telefono teléfono
     */
    public void setTelefono(String telefono) { this.telefono = telefono; }

    /**
     * Devuelve pendiente, validado o rechazado.
     *
     * @return pendiente, validado o rechazado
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
     * Devuelve nombre del estudiante o de la empresa.
     *
     * @return nombre del estudiante o de la empresa (o «Administración Bolsa EINA»)
     */
    public String getNombre() { return nombre; }

    /**
     * Establece nombre.
     *
     * @param nombre nombre
     */
    public void setNombre(String nombre) { this.nombre = nombre; }

    /**
     * Devuelve apellidos del estudiante.
     *
     * @return apellidos del estudiante
     */
    public String getApellidos() { return apellidos; }

    /**
     * Establece apellidos del estudiante.
     *
     * @param apellidos apellidos del estudiante
     */
    public void setApellidos(String apellidos) { this.apellidos = apellidos; }

    /**
     * Devuelve nombre de la titulación del estudiante.
     *
     * @return nombre de la titulación del estudiante
     */
    public String getTitulacion() { return titulacion; }

    /**
     * Establece nombre de la titulación.
     *
     * @param titulacion nombre de la titulación
     */
    public void setTitulacion(String titulacion) { this.titulacion = titulacion; }

    /**
     * Devuelve cursando o titulado.
     *
     * @return cursando o titulado
     */
    public String getSituacion() { return situacion; }

    /**
     * Establece cursando o titulado.
     *
     * @param situacion cursando o titulado
     */
    public void setSituacion(String situacion) { this.situacion = situacion; }

    /**
     * Devuelve curso, o {@code null} si está titulado.
     *
     * @return curso, o {@code null} si está titulado
     */
    public Integer getCurso() { return curso; }

    /**
     * Establece curso.
     *
     * @param curso curso
     */
    public void setCurso(Integer curso) { this.curso = curso; }

    /**
     * Devuelve disponibilidad horaria.
     *
     * @return disponibilidad horaria
     */
    public String getDisponibilidad() { return disponibilidad; }

    /**
     * Establece disponibilidad horaria.
     *
     * @param disponibilidad disponibilidad horaria
     */
    public void setDisponibilidad(String disponibilidad) { this.disponibilidad = disponibilidad; }

    /**
     * Devuelve tecnologías que domina el estudiante.
     *
     * @return tecnologías que domina el estudiante
     */
    public List<String> getTecnologias() { return tecnologias; }

    /**
     * Establece tecnologías que domina.
     *
     * @param tecnologias tecnologías que domina
     */
    public void setTecnologias(List<String> tecnologias) { this.tecnologias = tecnologias; }

    /**
     * Devuelve CIF de la empresa.
     *
     * @return CIF de la empresa
     */
    public String getCif() { return cif; }

    /**
     * Establece CIF de la empresa.
     *
     * @param cif CIF de la empresa
     */
    public void setCif(String cif) { this.cif = cif; }

    /**
     * Devuelve sector de la empresa.
     *
     * @return sector de la empresa
     */
    public String getSector() { return sector; }

    /**
     * Establece sector de la empresa.
     *
     * @param sector sector de la empresa
     */
    public void setSector(String sector) { this.sector = sector; }

    /**
     * Devuelve descripción de la empresa.
     *
     * @return descripción de la empresa
     */
    public String getDescripcion() { return descripcion; }

    /**
     * Establece descripción de la empresa.
     *
     * @param descripcion descripción de la empresa
     */
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }

    /**
     * Devuelve web de la empresa.
     *
     * @return web de la empresa
     */
    public String getWeb() { return web; }

    /**
     * Establece web de la empresa.
     *
     * @param web web de la empresa
     */
    public void setWeb(String web) { this.web = web; }
}
