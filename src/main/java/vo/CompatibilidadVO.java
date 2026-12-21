package vo;

import java.util.ArrayList;
import java.util.List;

/**
 * Grado de encaje entre un estudiante y una oferta.
 *
 * <p>La base de datos aporta los datos de partida (tecnologías pedidas, cuántas domina
 * el estudiante y si la oferta se dirige a su titulación); el porcentaje lo calcula
 * {@link modelo.CompatibilidadService}.</p>
 */
public class CompatibilidadVO {

    /** Número de tecnologías que pide la oferta. */
    private int tecnologiasPedidas;
    /** Cuántas de esas tecnologías domina el estudiante. */
    private int tecnologiasCoincidentes;
    /** {@code true} si la oferta se dirige a la titulación del estudiante. */
    private boolean titulacionCoincide;
    /** Tecnologías que pide la oferta y el estudiante no domina. */
    private List<String> tecnologiasQueFaltan = new ArrayList<>();
    /** Compatibilidad de 0 a 100. */
    private int porcentaje;

    /** Crea un objeto vacío; los datos se asignan con los métodos set. */
    public CompatibilidadVO() {
    }

    /**
     * Devuelve número de tecnologías que pide la oferta.
     *
     * @return número de tecnologías que pide la oferta
     */
    public int getTecnologiasPedidas() { return tecnologiasPedidas; }

    /**
     * Establece número de tecnologías que pide la oferta.
     *
     * @param tecnologiasPedidas número de tecnologías que pide la oferta
     */
    public void setTecnologiasPedidas(int tecnologiasPedidas) { this.tecnologiasPedidas = tecnologiasPedidas; }

    /**
     * Devuelve cuántas de esas tecnologías domina el estudiante.
     *
     * @return cuántas de esas tecnologías domina el estudiante
     */
    public int getTecnologiasCoincidentes() { return tecnologiasCoincidentes; }

    /**
     * Establece cuántas de esas tecnologías domina el estudiante.
     *
     * @param tecnologiasCoincidentes cuántas de esas tecnologías domina el estudiante
     */
    public void setTecnologiasCoincidentes(int tecnologiasCoincidentes) { this.tecnologiasCoincidentes = tecnologiasCoincidentes; }

    /**
     * Indica si la oferta se dirige a la titulación del estudiante.
     *
     * @return {@code true} si la oferta se dirige a la titulación del estudiante
     */
    public boolean isTitulacionCoincide() { return titulacionCoincide; }

    /**
     * Establece si la oferta se dirige a la titulación del estudiante.
     *
     * @param titulacionCoincide si la oferta se dirige a la titulación del estudiante
     */
    public void setTitulacionCoincide(boolean titulacionCoincide) { this.titulacionCoincide = titulacionCoincide; }

    /**
     * Devuelve tecnologías que pide la oferta y el estudiante no domina.
     *
     * @return tecnologías que pide la oferta y el estudiante no domina
     */
    public List<String> getTecnologiasQueFaltan() { return tecnologiasQueFaltan; }

    /**
     * Establece tecnologías que pide la oferta y el estudiante no domina.
     *
     * @param tecnologiasQueFaltan tecnologías que pide la oferta y el estudiante no domina
     */
    public void setTecnologiasQueFaltan(List<String> tecnologiasQueFaltan) { this.tecnologiasQueFaltan = tecnologiasQueFaltan; }

    /**
     * Devuelve compatibilidad de 0 a 100.
     *
     * @return compatibilidad de 0 a 100
     */
    public int getPorcentaje() { return porcentaje; }

    /**
     * Establece compatibilidad de 0 a 100.
     *
     * @param porcentaje compatibilidad de 0 a 100
     */
    public void setPorcentaje(int porcentaje) { this.porcentaje = porcentaje; }
}
