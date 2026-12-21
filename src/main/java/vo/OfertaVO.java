package vo;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Value Object de una oferta (tabla {@code bolsa.oferta}).
 *
 * <p>Tiene un atributo por columna. Además incluye, solo para mostrar en las pantallas,
 * los nombres de la empresa, el tipo y la zona y la lista de tecnologías, que se leen
 * de otras tablas en la misma consulta. La columna {@code ubicacion} (PostGIS) se
 * representa con longitud y latitud.</p>
 */
public class OfertaVO implements Serializable {

    private static final long serialVersionUID = 1L;

    /** Identificador de la oferta (lo asigna la base de datos). */
    private int idOferta;
    /** Identificador de la empresa que la publica. */
    private int idEmpresa;
    /** Identificador del tipo de oferta. */
    private int idTipo;
    /** Identificador de la zona, o {@code null} si es en remoto. */
    private Integer idZona;
    /** Título de la oferta. */
    private String titulo;
    /** Descripción de la oferta. */
    private String descripcion;
    /** Requisitos, o {@code null}. */
    private String requisitos;
    /** Remuneración en euros al mes (0 = no remunerada). */
    private BigDecimal remuneracion;
    /** Horas de trabajo a la semana. */
    private int horasSemanales;
    /** Duración en meses. */
    private int duracionMeses;
    /** Modalidad: presencial, hibrida o remoto. */
    private String modalidad;
    /** Longitud de la ubicación, o {@code null}. */
    private Double longitud;
    /** Latitud de la ubicación, o {@code null}. */
    private Double latitud;
    /** Fecha de publicación. */
    private LocalDate fechaPublicacion;
    /** Último día para inscribirse. */
    private LocalDate fechaLimite;
    /** Estado: activa o cerrada. */
    private String estado;

    // Datos de otras tablas, solo para mostrar
    /** Nombre de la empresa que la publica. */
    private String nombreEmpresa;
    /** Nombre del tipo de oferta. */
    private String nombreTipo;
    /** Nombre de la zona, o {@code null}. */
    private String nombreZona;
    /** Nombres de las tecnologías que requiere. */
    private List<String> tecnologias = new ArrayList<>();
    /** Número de inscripciones activas (solo en el panel de la empresa). */
    private int numInscritos;
    /** Distancia en km a la EINA, o {@code null} si es en remoto o no tiene ubicación. */
    private BigDecimal distanciaKm;

    /** Crea una oferta vacía. */
    public OfertaVO() {
    }

    /**
     * Devuelve identificador de la oferta.
     *
     * @return identificador de la oferta (lo asigna la base de datos)
     */
    public int getIdOferta() { return idOferta; }

    /**
     * Establece identificador de la oferta.
     *
     * @param idOferta identificador de la oferta
     */
    public void setIdOferta(int idOferta) { this.idOferta = idOferta; }

    /**
     * Devuelve identificador de la empresa que la publica.
     *
     * @return identificador de la empresa que la publica
     */
    public int getIdEmpresa() { return idEmpresa; }

    /**
     * Establece identificador de la empresa que la publica.
     *
     * @param idEmpresa identificador de la empresa que la publica
     */
    public void setIdEmpresa(int idEmpresa) { this.idEmpresa = idEmpresa; }

    /**
     * Devuelve identificador del tipo de oferta.
     *
     * @return identificador del tipo de oferta
     */
    public int getIdTipo() { return idTipo; }

    /**
     * Establece identificador del tipo de oferta.
     *
     * @param idTipo identificador del tipo de oferta
     */
    public void setIdTipo(int idTipo) { this.idTipo = idTipo; }

    /**
     * Devuelve identificador de la zona, o {@code null} si es en remoto.
     *
     * @return identificador de la zona, o {@code null} si es en remoto
     */
    public Integer getIdZona() { return idZona; }

    /**
     * Establece identificador de la zona, o {@code null}.
     *
     * @param idZona identificador de la zona, o {@code null}
     */
    public void setIdZona(Integer idZona) { this.idZona = idZona; }

    /**
     * Devuelve título de la oferta.
     *
     * @return título de la oferta
     */
    public String getTitulo() { return titulo; }

    /**
     * Establece título de la oferta.
     *
     * @param titulo título de la oferta
     */
    public void setTitulo(String titulo) { this.titulo = titulo; }

    /**
     * Devuelve descripción de la oferta.
     *
     * @return descripción de la oferta
     */
    public String getDescripcion() { return descripcion; }

    /**
     * Establece descripción de la oferta.
     *
     * @param descripcion descripción de la oferta
     */
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }

    /**
     * Devuelve requisitos, o {@code null}.
     *
     * @return requisitos, o {@code null}
     */
    public String getRequisitos() { return requisitos; }

    /**
     * Establece requisitos de la oferta.
     *
     * @param requisitos requisitos de la oferta
     */
    public void setRequisitos(String requisitos) { this.requisitos = requisitos; }

    /**
     * Devuelve remuneración en euros al mes.
     *
     * @return remuneración en euros al mes (0 = no remunerada)
     */
    public BigDecimal getRemuneracion() { return remuneracion; }

    /**
     * Establece remuneración en euros al mes.
     *
     * @param remuneracion remuneración en euros al mes
     */
    public void setRemuneracion(BigDecimal remuneracion) { this.remuneracion = remuneracion; }

    /**
     * Devuelve horas de trabajo a la semana.
     *
     * @return horas de trabajo a la semana
     */
    public int getHorasSemanales() { return horasSemanales; }

    /**
     * Establece horas de trabajo a la semana.
     *
     * @param horasSemanales horas de trabajo a la semana
     */
    public void setHorasSemanales(int horasSemanales) { this.horasSemanales = horasSemanales; }

    /**
     * Devuelve duración en meses.
     *
     * @return duración en meses
     */
    public int getDuracionMeses() { return duracionMeses; }

    /**
     * Establece duración en meses.
     *
     * @param duracionMeses duración en meses
     */
    public void setDuracionMeses(int duracionMeses) { this.duracionMeses = duracionMeses; }

    /**
     * Devuelve modalidad.
     *
     * @return modalidad: presencial, hibrida o remoto
     */
    public String getModalidad() { return modalidad; }

    /**
     * Establece presencial, hibrida o remoto.
     *
     * @param modalidad presencial, hibrida o remoto
     */
    public void setModalidad(String modalidad) { this.modalidad = modalidad; }

    /**
     * Devuelve longitud de la ubicación, o {@code null}.
     *
     * @return longitud de la ubicación, o {@code null}
     */
    public Double getLongitud() { return longitud; }

    /**
     * Establece longitud de la ubicación.
     *
     * @param longitud longitud de la ubicación
     */
    public void setLongitud(Double longitud) { this.longitud = longitud; }

    /**
     * Devuelve latitud de la ubicación, o {@code null}.
     *
     * @return latitud de la ubicación, o {@code null}
     */
    public Double getLatitud() { return latitud; }

    /**
     * Establece latitud de la ubicación.
     *
     * @param latitud latitud de la ubicación
     */
    public void setLatitud(Double latitud) { this.latitud = latitud; }

    /**
     * Devuelve fecha de publicación.
     *
     * @return fecha de publicación
     */
    public LocalDate getFechaPublicacion() { return fechaPublicacion; }

    /**
     * Establece fecha de publicación.
     *
     * @param fechaPublicacion fecha de publicación
     */
    public void setFechaPublicacion(LocalDate fechaPublicacion) { this.fechaPublicacion = fechaPublicacion; }

    /**
     * Devuelve último día para inscribirse.
     *
     * @return último día para inscribirse
     */
    public LocalDate getFechaLimite() { return fechaLimite; }

    /**
     * Establece último día para inscribirse.
     *
     * @param fechaLimite último día para inscribirse
     */
    public void setFechaLimite(LocalDate fechaLimite) { this.fechaLimite = fechaLimite; }

    /**
     * Devuelve estado.
     *
     * @return estado: activa o cerrada
     */
    public String getEstado() { return estado; }

    /**
     * Establece activa o cerrada.
     *
     * @param estado activa o cerrada
     */
    public void setEstado(String estado) { this.estado = estado; }

    /**
     * Devuelve nombre de la empresa que la publica.
     *
     * @return nombre de la empresa que la publica
     */
    public String getNombreEmpresa() { return nombreEmpresa; }

    /**
     * Establece nombre de la empresa.
     *
     * @param nombreEmpresa nombre de la empresa
     */
    public void setNombreEmpresa(String nombreEmpresa) { this.nombreEmpresa = nombreEmpresa; }

    /**
     * Devuelve nombre del tipo de oferta.
     *
     * @return nombre del tipo de oferta
     */
    public String getNombreTipo() { return nombreTipo; }

    /**
     * Establece nombre del tipo de oferta.
     *
     * @param nombreTipo nombre del tipo de oferta
     */
    public void setNombreTipo(String nombreTipo) { this.nombreTipo = nombreTipo; }

    /**
     * Devuelve nombre de la zona, o {@code null}.
     *
     * @return nombre de la zona, o {@code null}
     */
    public String getNombreZona() { return nombreZona; }

    /**
     * Establece nombre de la zona.
     *
     * @param nombreZona nombre de la zona
     */
    public void setNombreZona(String nombreZona) { this.nombreZona = nombreZona; }

    /**
     * Devuelve nombres de las tecnologías que requiere.
     *
     * @return nombres de las tecnologías que requiere
     */
    public List<String> getTecnologias() { return tecnologias; }

    /**
     * Establece nombres de las tecnologías que requiere.
     *
     * @param tecnologias nombres de las tecnologías que requiere
     */
    public void setTecnologias(List<String> tecnologias) { this.tecnologias = tecnologias; }

    /**
     * Devuelve número de inscripciones activas.
     *
     * @return número de inscripciones activas (solo en el panel de la empresa)
     */
    public int getNumInscritos() { return numInscritos; }

    /**
     * Establece número de inscripciones activas.
     *
     * @param numInscritos número de inscripciones activas
     */
    public void setNumInscritos(int numInscritos) { this.numInscritos = numInscritos; }

    /**
     * Devuelve distancia en km a la EINA, o {@code null} si es en remoto o no tiene ubicación.
     *
     * @return distancia en km a la EINA, o {@code null} si es en remoto o no tiene ubicación
     */
    public BigDecimal getDistanciaKm() { return distanciaKm; }

    /**
     * Establece distancia en km a la EINA.
     *
     * @param distanciaKm distancia en km a la EINA
     */
    public void setDistanciaKm(BigDecimal distanciaKm) { this.distanciaKm = distanciaKm; }
}
