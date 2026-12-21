package vo;

/**
 * Criterios de búsqueda del listado de ofertas (P4). Un campo {@code null} (o
 * {@code false}) significa que no se filtra por él.
 */
public class FiltroOfertasVO {

    /** Ordenar por fecha de publicación, las más recientes primero (por defecto). */
    public static final String ORDEN_RECIENTES = "recientes";
    /** Ordenar por remuneración, de mayor a menor. */
    public static final String ORDEN_REMUNERACION = "remuneracion";
    /** Ordenar por distancia a la EINA, las más cercanas primero (las de en remoto al final). */
    public static final String ORDEN_CERCANIA = "cercania";
    /** Ordenar por compatibilidad con el estudiante que ha iniciado sesión (solo estudiantes). */
    public static final String ORDEN_COMPATIBILIDAD = "compatibilidad";

    /** Texto que debe aparecer en el título, la descripción o la empresa. */
    private String texto;
    /** Tipo de oferta. */
    private Integer idTipo;
    /** Titulación a la que se dirige la oferta. */
    private Integer idTitulacion;
    /** Tecnología que pide la oferta. */
    private Integer idTecnologia;
    /** Modalidad: presencial, hibrida o remoto. */
    private String modalidad;
    /** Zona. */
    private Integer idZona;
    /** Si solo se quieren ofertas con remuneración mayor que 0. */
    private boolean soloRemuneradas;
    /** Uno de los órdenes {@code ORDEN_*}. */
    private String orden = ORDEN_RECIENTES;

    /** Crea un objeto vacío; los datos se asignan con los métodos set. */
    public FiltroOfertasVO() {
    }

    /**
     * Devuelve texto que debe aparecer en el título, la descripción o la empresa.
     *
     * @return texto que debe aparecer en el título, la descripción o la empresa
     */
    public String getTexto() { return texto; }

    /**
     * Establece texto que debe aparecer en el título, la descripción o la empresa.
     *
     * @param texto texto que debe aparecer en el título, la descripción o la empresa
     */
    public void setTexto(String texto) { this.texto = texto; }

    /**
     * Devuelve tipo de oferta.
     *
     * @return tipo de oferta
     */
    public Integer getIdTipo() { return idTipo; }

    /**
     * Establece tipo de oferta.
     *
     * @param idTipo tipo de oferta
     */
    public void setIdTipo(Integer idTipo) { this.idTipo = idTipo; }

    /**
     * Devuelve titulación a la que se dirige la oferta.
     *
     * @return titulación a la que se dirige la oferta
     */
    public Integer getIdTitulacion() { return idTitulacion; }

    /**
     * Establece titulación a la que se dirige la oferta.
     *
     * @param idTitulacion titulación a la que se dirige la oferta
     */
    public void setIdTitulacion(Integer idTitulacion) { this.idTitulacion = idTitulacion; }

    /**
     * Devuelve tecnología que pide la oferta.
     *
     * @return tecnología que pide la oferta
     */
    public Integer getIdTecnologia() { return idTecnologia; }

    /**
     * Establece tecnología que pide la oferta.
     *
     * @param idTecnologia tecnología que pide la oferta
     */
    public void setIdTecnologia(Integer idTecnologia) { this.idTecnologia = idTecnologia; }

    /**
     * Devuelve modalidad.
     *
     * @return modalidad: presencial, hibrida o remoto
     */
    public String getModalidad() { return modalidad; }

    /**
     * Establece modalidad.
     *
     * @param modalidad modalidad: presencial, hibrida o remoto
     */
    public void setModalidad(String modalidad) { this.modalidad = modalidad; }

    /**
     * Devuelve zona.
     *
     * @return zona
     */
    public Integer getIdZona() { return idZona; }

    /**
     * Establece zona.
     *
     * @param idZona zona
     */
    public void setIdZona(Integer idZona) { this.idZona = idZona; }

    /**
     * Devuelve si solo se quieren ofertas con remuneración mayor que 0.
     *
     * @return si solo se quieren ofertas con remuneración mayor que 0
     */
    public boolean isSoloRemuneradas() { return soloRemuneradas; }

    /**
     * Establece si solo se quieren ofertas remuneradas.
     *
     * @param soloRemuneradas si solo se quieren ofertas remuneradas
     */
    public void setSoloRemuneradas(boolean soloRemuneradas) { this.soloRemuneradas = soloRemuneradas; }

    /**
     * Devuelve uno de los órdenes {@code ORDEN_*}.
     *
     * @return uno de los órdenes {@code ORDEN_*}
     */
    public String getOrden() { return orden; }

    /**
     * Establece uno de los órdenes {@code ORDEN_*}.
     *
     * @param orden uno de los órdenes {@code ORDEN_*}
     */
    public void setOrden(String orden) { this.orden = orden; }

    /**
     * Indica si hay algún filtro aplicado.
     *
     * @return {@code true} si hay algún filtro aplicado (para mostrar «Limpiar filtros»)
     */
    public boolean isActivo() {
        return texto != null || idTipo != null || idTitulacion != null || idTecnologia != null
                || modalidad != null || idZona != null || soloRemuneradas;
    }
}
