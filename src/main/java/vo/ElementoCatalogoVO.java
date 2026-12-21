package vo;

import java.io.Serializable;

/**
 * Un elemento de cualquiera de los catálogos (titulación, tecnología, tipo de oferta
 * o zona): todos tienen solo identificador y nombre.
 */
public class ElementoCatalogoVO implements Serializable {

    private static final long serialVersionUID = 1L;

    /** Identificador. */
    private final int id;
    /** Nombre. */
    private final String nombre;

    /**
     * Crea un elemento de catálogo.
     *
     * @param id     identificador
     * @param nombre nombre
     */
    public ElementoCatalogoVO(int id, String nombre) {
        this.id = id;
        this.nombre = nombre;
    }

    /**
     * Devuelve identificador.
     *
     * @return identificador
     */
    public int getId() { return id; }

    /**
     * Devuelve nombre.
     *
     * @return nombre
     */
    public String getNombre() { return nombre; }
}
