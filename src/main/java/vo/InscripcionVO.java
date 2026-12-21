package vo;

import java.time.LocalDate;

/**
 * Inscripción de un estudiante en una oferta (tabla {@code inscripcion}).
 *
 * <p>Además de las columnas de la tabla incluye el título, la empresa y el estado de la
 * oferta, que se muestran en la pantalla «Mis inscripciones».</p>
 */
public class InscripcionVO {

    /** Estado de una inscripción en vigor. */
    public static final String ACTIVA = "activa";
    /** Estado de una inscripción que el estudiante ha cancelado. */
    public static final String CANCELADA = "cancelada";

    /** Identificador del estudiante. */
    private int idEstudiante;
    /** Identificador de la oferta. */
    private int idOferta;
    /** Día en que se hizo la inscripción. */
    private LocalDate fechaInscripcion;
    /** {@link #ACTIVA} o {@link #CANCELADA}. */
    private String estado;

    // Datos de la oferta, para mostrar
    /** Título de la oferta. */
    private String tituloOferta;
    /** Nombre de la empresa que publica la oferta. */
    private String nombreEmpresa;
    /** {@code true} si la oferta sigue activa y con plazo abierto. */
    private boolean ofertaAbierta;

    /** Crea un objeto vacío; los datos se asignan con los métodos set. */
    public InscripcionVO() {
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
     * Devuelve identificador de la oferta.
     *
     * @return identificador de la oferta
     */
    public int getIdOferta() { return idOferta; }

    /**
     * Establece identificador de la oferta.
     *
     * @param idOferta identificador de la oferta
     */
    public void setIdOferta(int idOferta) { this.idOferta = idOferta; }

    /**
     * Devuelve día en que se hizo la inscripción.
     *
     * @return día en que se hizo la inscripción
     */
    public LocalDate getFechaInscripcion() { return fechaInscripcion; }

    /**
     * Establece día en que se hizo la inscripción.
     *
     * @param fechaInscripcion día en que se hizo la inscripción
     */
    public void setFechaInscripcion(LocalDate fechaInscripcion) { this.fechaInscripcion = fechaInscripcion; }

    /**
     * Devuelve el estado de la inscripción: {@link #ACTIVA} o {@link #CANCELADA}.
     *
     * @return {@link #ACTIVA} o {@link #CANCELADA}
     */
    public String getEstado() { return estado; }

    /**
     * Establece el estado de la inscripción: {@link #ACTIVA} o {@link #CANCELADA}.
     *
     * @param estado {@link #ACTIVA} o {@link #CANCELADA}
     */
    public void setEstado(String estado) { this.estado = estado; }

    /**
     * Devuelve título de la oferta.
     *
     * @return título de la oferta
     */
    public String getTituloOferta() { return tituloOferta; }

    /**
     * Establece título de la oferta.
     *
     * @param tituloOferta título de la oferta
     */
    public void setTituloOferta(String tituloOferta) { this.tituloOferta = tituloOferta; }

    /**
     * Devuelve nombre de la empresa que publica la oferta.
     *
     * @return nombre de la empresa que publica la oferta
     */
    public String getNombreEmpresa() { return nombreEmpresa; }

    /**
     * Establece nombre de la empresa que publica la oferta.
     *
     * @param nombreEmpresa nombre de la empresa que publica la oferta
     */
    public void setNombreEmpresa(String nombreEmpresa) { this.nombreEmpresa = nombreEmpresa; }

    /**
     * Indica si la oferta sigue activa y con plazo abierto.
     *
     * @return {@code true} si la oferta sigue activa y con plazo abierto
     */
    public boolean isOfertaAbierta() { return ofertaAbierta; }

    /**
     * Establece si la oferta sigue activa y con plazo abierto.
     *
     * @param ofertaAbierta si la oferta sigue activa y con plazo abierto
     */
    public void setOfertaAbierta(boolean ofertaAbierta) { this.ofertaAbierta = ofertaAbierta; }

    /**
     * Indica si la inscripción está activa.
     *
     * @return {@code true} si la inscripción está activa
     */
    public boolean isActiva() { return ACTIVA.equals(estado); }
}
