package vo;

import java.math.BigDecimal;
import java.util.List;

/**
 * Datos que se muestran en la pantalla de estadísticas del administrador (P9).
 */
public class EstadisticasVO {

    /** Número de ofertas activas con plazo abierto. */
    private int ofertasVigentes;
    /** Porcentaje de estudiantes validados con alguna inscripción activa. */
    private BigDecimal porcentajeInscritos;
    /** Remuneración media de las ofertas vigentes remuneradas (puede ser {@code null}). */
    private BigDecimal remuneracionMedia;
    /** Número de cuentas pendientes de validar. */
    private int cuentasPendientes;
    /** Empresas de mayor interés (nombre, inscritos, media por oferta). */
    private List<FilaEstadisticaVO> empresas;
    /** Tecnologías (nombre, ofertas que la piden, estudiantes que la dominan). */
    private List<FilaEstadisticaVO> tecnologias;
    /** Ofertas publicadas por mes (nombre = "aaaa-mm", valor1 = ofertas). */
    private List<FilaEstadisticaVO> ofertasPorMes;
    /** Máximo de ofertas en un mes (escala de la gráfica; al menos 1). */
    private int maxOfertasMes;
    /** Ofertas por estado (vigente, vencida, cerrada). */
    private List<FilaEstadisticaVO> ofertasPorEstado;
    /** Usuarios por rol (valor1 = total, valor2 = pendientes). */
    private List<FilaEstadisticaVO> usuariosPorPerfil;
    /** Titulaciones. */
    private List<FilaEstadisticaVO> titulaciones;
    /** Media de inscripciones activas por estudiante. */
    private BigDecimal mediaInscripciones;
    /** Estudiantes que se han inscrito en los últimos 30 días. */
    private int activosUltimoMes;

    /** Crea un objeto vacío; los datos se asignan con los métodos set. */
    public EstadisticasVO() {
    }

    /**
     * Devuelve número de ofertas activas con plazo abierto.
     *
     * @return número de ofertas activas con plazo abierto
     */
    public int getOfertasVigentes() { return ofertasVigentes; }

    /**
     * Establece número de ofertas activas con plazo abierto.
     *
     * @param ofertasVigentes número de ofertas activas con plazo abierto
     */
    public void setOfertasVigentes(int ofertasVigentes) { this.ofertasVigentes = ofertasVigentes; }

    /**
     * Devuelve porcentaje de estudiantes validados con alguna inscripción activa.
     *
     * @return porcentaje de estudiantes validados con alguna inscripción activa
     */
    public BigDecimal getPorcentajeInscritos() { return porcentajeInscritos; }

    /**
     * Establece porcentaje de estudiantes inscritos.
     *
     * @param porcentajeInscritos porcentaje de estudiantes inscritos
     */
    public void setPorcentajeInscritos(BigDecimal porcentajeInscritos) { this.porcentajeInscritos = porcentajeInscritos; }

    /**
     * Devuelve remuneración media de las ofertas vigentes remuneradas.
     *
     * @return remuneración media de las ofertas vigentes remuneradas (puede ser {@code null})
     */
    public BigDecimal getRemuneracionMedia() { return remuneracionMedia; }

    /**
     * Establece remuneración media.
     *
     * @param remuneracionMedia remuneración media
     */
    public void setRemuneracionMedia(BigDecimal remuneracionMedia) { this.remuneracionMedia = remuneracionMedia; }

    /**
     * Devuelve número de cuentas pendientes de validar.
     *
     * @return número de cuentas pendientes de validar
     */
    public int getCuentasPendientes() { return cuentasPendientes; }

    /**
     * Establece número de cuentas pendientes de validar.
     *
     * @param cuentasPendientes número de cuentas pendientes de validar
     */
    public void setCuentasPendientes(int cuentasPendientes) { this.cuentasPendientes = cuentasPendientes; }

    /**
     * Devuelve empresas de mayor interés.
     *
     * @return empresas de mayor interés (nombre, inscritos, media por oferta)
     */
    public List<FilaEstadisticaVO> getEmpresas() { return empresas; }

    /**
     * Establece empresas de mayor interés.
     *
     * @param empresas empresas de mayor interés
     */
    public void setEmpresas(List<FilaEstadisticaVO> empresas) { this.empresas = empresas; }

    /**
     * Devuelve tecnologías.
     *
     * @return tecnologías (nombre, ofertas que la piden, estudiantes que la dominan)
     */
    public List<FilaEstadisticaVO> getTecnologias() { return tecnologias; }

    /**
     * Establece tecnologías con su oferta y demanda.
     *
     * @param tecnologias tecnologías con su oferta y demanda
     */
    public void setTecnologias(List<FilaEstadisticaVO> tecnologias) { this.tecnologias = tecnologias; }

    /**
     * Devuelve ofertas publicadas por mes.
     *
     * @return ofertas publicadas por mes (nombre = "aaaa-mm", valor1 = ofertas)
     */
    public List<FilaEstadisticaVO> getOfertasPorMes() { return ofertasPorMes; }

    /**
     * Establece ofertas publicadas por mes.
     *
     * @param ofertasPorMes ofertas publicadas por mes
     */
    public void setOfertasPorMes(List<FilaEstadisticaVO> ofertasPorMes) { this.ofertasPorMes = ofertasPorMes; }

    /**
     * Devuelve máximo de ofertas en un mes.
     *
     * @return máximo de ofertas en un mes (escala de la gráfica; al menos 1)
     */
    public int getMaxOfertasMes() { return maxOfertasMes; }

    /**
     * Establece máximo de ofertas en un mes.
     *
     * @param maxOfertasMes máximo de ofertas en un mes
     */
    public void setMaxOfertasMes(int maxOfertasMes) { this.maxOfertasMes = maxOfertasMes; }

    /**
     * Devuelve ofertas por estado.
     *
     * @return ofertas por estado (vigente, vencida, cerrada)
     */
    public List<FilaEstadisticaVO> getOfertasPorEstado() { return ofertasPorEstado; }

    /**
     * Establece ofertas por estado.
     *
     * @param ofertasPorEstado ofertas por estado
     */
    public void setOfertasPorEstado(List<FilaEstadisticaVO> ofertasPorEstado) { this.ofertasPorEstado = ofertasPorEstado; }

    /**
     * Devuelve usuarios por rol.
     *
     * @return usuarios por rol (valor1 = total, valor2 = pendientes)
     */
    public List<FilaEstadisticaVO> getUsuariosPorPerfil() { return usuariosPorPerfil; }

    /**
     * Establece usuarios por rol.
     *
     * @param usuariosPorPerfil usuarios por rol
     */
    public void setUsuariosPorPerfil(List<FilaEstadisticaVO> usuariosPorPerfil) { this.usuariosPorPerfil = usuariosPorPerfil; }

    /**
     * Devuelve participación por titulación.
     *
     * @return participación por titulación: valores = estudiantes, inscritos, ofertas vigentes,
     *         % de participación, ofertas por estudiante
     */
    public List<FilaEstadisticaVO> getTitulaciones() { return titulaciones; }

    /**
     * Establece participación por titulación.
     *
     * @param titulaciones participación por titulación
     */
    public void setTitulaciones(List<FilaEstadisticaVO> titulaciones) { this.titulaciones = titulaciones; }

    /**
     * Devuelve media de inscripciones activas por estudiante.
     *
     * @return media de inscripciones activas por estudiante
     */
    public BigDecimal getMediaInscripciones() { return mediaInscripciones; }

    /**
     * Establece media de inscripciones activas por estudiante.
     *
     * @param mediaInscripciones media de inscripciones activas por estudiante
     */
    public void setMediaInscripciones(BigDecimal mediaInscripciones) { this.mediaInscripciones = mediaInscripciones; }

    /**
     * Devuelve estudiantes que se han inscrito en los últimos 30 días.
     *
     * @return estudiantes que se han inscrito en los últimos 30 días
     */
    public int getActivosUltimoMes() { return activosUltimoMes; }

    /**
     * Establece estudiantes que se han inscrito en los últimos 30 días.
     *
     * @param activosUltimoMes estudiantes que se han inscrito en los últimos 30 días
     */
    public void setActivosUltimoMes(int activosUltimoMes) { this.activosUltimoMes = activosUltimoMes; }
}
