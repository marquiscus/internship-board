package vo;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Una fila de una tabla de estadísticas: un nombre, sus valores numéricos y, si hace
 * falta, una etiqueta calculada (por ejemplo «Faltan perfiles»).
 *
 * <p>Se usa en todas las tablas de la pantalla de estadísticas (P9). Qué significa cada
 * valor depende de la tabla y se documenta en {@link dao.EstadisticasDAO}.</p>
 */
public class FilaEstadisticaVO {

    /** Nombre de la fila. */
    private final String nombre;
    /** Valores de la fila; la capa de modelo puede añadir valores calculados. */
    private final List<Number> valores;
    /** Etiqueta calculada, o {@code null}. */
    private String etiqueta;

    /**
     * Crea una fila de estadísticas.
     *
     * @param nombre  nombre de la fila (empresa, tecnología, titulación, mes…)
     * @param valores valores numéricos de la fila (pueden ser {@code null})
     */
    public FilaEstadisticaVO(String nombre, Number... valores) {
        this.nombre = nombre;
        this.valores = new ArrayList<>(Arrays.asList(valores));
    }

    /**
     * Devuelve nombre de la fila.
     *
     * @return nombre de la fila
     */
    public String getNombre() { return nombre; }

    /**
     * Devuelve valores de la fila; la capa de modelo puede añadir valores calculados.
     *
     * @return valores de la fila; la capa de modelo puede añadir valores calculados
     */
    public List<Number> getValores() { return valores; }

    /**
     * Devuelve primer valor.
     *
     * @return primer valor
     */
    public Number getValor1() { return valores.size() > 0 ? valores.get(0) : null; }

    /**
     * Devuelve segundo valor.
     *
     * @return segundo valor
     */
    public Number getValor2() { return valores.size() > 1 ? valores.get(1) : null; }

    /**
     * Devuelve etiqueta calculada, o {@code null}.
     *
     * @return etiqueta calculada, o {@code null}
     */
    public String getEtiqueta() { return etiqueta; }

    /**
     * Establece etiqueta calculada.
     *
     * @param etiqueta etiqueta calculada
     */
    public void setEtiqueta(String etiqueta) { this.etiqueta = etiqueta; }
}
