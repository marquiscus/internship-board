package vo;

import java.io.Serializable;

/**
 * Value Object de una empresa (tabla {@code bolsa.empresa}).
 * Su identificador es el del usuario al que pertenece.
 */
public class EmpresaVO implements Serializable {

    private static final long serialVersionUID = 1L;

    /** Identificador del usuario. */
    private int idUsuario;
    /** Nombre de la empresa. */
    private String nombre;
    /** CIF (9 caracteres). */
    private String cif;
    /** Sector, o {@code null}. */
    private String sector;
    /** Descripción, o {@code null}. */
    private String descripcion;
    /** Página web, o {@code null}. */
    private String web;

    /** Crea una empresa vacía. */
    public EmpresaVO() {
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
     * Devuelve nombre de la empresa.
     *
     * @return nombre de la empresa
     */
    public String getNombre() { return nombre; }

    /**
     * Establece nombre de la empresa.
     *
     * @param nombre nombre de la empresa
     */
    public void setNombre(String nombre) { this.nombre = nombre; }

    /**
     * Devuelve CIF.
     *
     * @return CIF (9 caracteres)
     */
    public String getCif() { return cif; }

    /**
     * Establece CIF.
     *
     * @param cif CIF
     */
    public void setCif(String cif) { this.cif = cif; }

    /**
     * Devuelve sector, o {@code null}.
     *
     * @return sector, o {@code null}
     */
    public String getSector() { return sector; }

    /**
     * Establece sector.
     *
     * @param sector sector
     */
    public void setSector(String sector) { this.sector = sector; }

    /**
     * Devuelve descripción, o {@code null}.
     *
     * @return descripción, o {@code null}
     */
    public String getDescripcion() { return descripcion; }

    /**
     * Establece descripción.
     *
     * @param descripcion descripción
     */
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }

    /**
     * Devuelve página web, o {@code null}.
     *
     * @return página web, o {@code null}
     */
    public String getWeb() { return web; }

    /**
     * Establece página web.
     *
     * @param web página web
     */
    public void setWeb(String web) { this.web = web; }
}
