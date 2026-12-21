package dao;

import java.math.BigDecimal;
import java.util.List;

import vo.FilaEstadisticaVO;

/**
 * Consultas de resumen para la pantalla de estadísticas del administrador (P9).
 *
 * <p>Se entiende por oferta vigente la que está activa y con el plazo abierto.</p>
 */
public interface EstadisticasDAO {

    /**
     * Devuelve número de ofertas vigentes.
     *
     * @return número de ofertas vigentes
     * @throws DAOException si falla el acceso a la base de datos
     */
    int ofertasVigentes() throws DAOException;

    /**
     * Devuelve el porcentaje de estudiantes validados con al menos una inscripción activa.
     *
     * @return porcentaje (0–100) de estudiantes validados con al menos una inscripción activa
     * @throws DAOException si falla el acceso a la base de datos
     */
    BigDecimal porcentajeEstudiantesInscritos() throws DAOException;

    /**
     * Devuelve remuneración media de las ofertas vigentes remuneradas, o {@code null} si no hay.
     *
     * @return remuneración media de las ofertas vigentes remuneradas, o {@code null} si no hay
     * @throws DAOException si falla el acceso a la base de datos
     */
    BigDecimal remuneracionMedia() throws DAOException;

    /**
     * Devuelve número de cuentas pendientes de validar.
     *
     * @return número de cuentas pendientes de validar
     * @throws DAOException si falla el acceso a la base de datos
     */
    int cuentasPendientes() throws DAOException;

    /**
     * Empresas con más inscripciones activas: nombre, inscritos y media de inscritos por oferta.
     *
     * @param limite número máximo de filas
     * @return filas ordenadas de más a menos inscritos
     * @throws DAOException si falla el acceso a la base de datos
     */
    List<FilaEstadisticaVO> empresasConMasInscritos(int limite) throws DAOException;

    /**
     * Para cada tecnología: cuántas ofertas vigentes la piden y cuántos estudiantes la dominan.
     *
     * @return filas ordenadas por número de ofertas
     * @throws DAOException si falla el acceso a la base de datos
     */
    List<FilaEstadisticaVO> tecnologiasOfertaDemanda() throws DAOException;

    /**
     * Ofertas publicadas en cada uno de los últimos meses (incluido el actual).
     *
     * @param meses número de meses
     * @return una fila por mes, de más antiguo a más reciente: nombre = "aaaa-mm", valor1 = ofertas
     * @throws DAOException si falla el acceso a la base de datos
     */
    List<FilaEstadisticaVO> ofertasPorMes(int meses) throws DAOException;

    /**
     * Devuelve el número de ofertas en cada estado.
     *
     * @return una fila por estado de oferta: nombre = vigente | vencida | cerrada, valor1 = ofertas
     *         (vencida = activa pero con el plazo terminado)
     * @throws DAOException si falla el acceso a la base de datos
     */
    List<FilaEstadisticaVO> ofertasPorEstado() throws DAOException;

    /**
     * Devuelve el número de usuarios de cada rol.
     *
     * @return una fila por rol: nombre = rol, valor1 = usuarios, valor2 = de ellos pendientes de validar
     * @throws DAOException si falla el acceso a la base de datos
     */
    List<FilaEstadisticaVO> usuariosPorPerfil() throws DAOException;

    /**
     * Participación por titulación (solo estudiantes validados).
     *
     * @return una fila por titulación con estudiantes: valor1 = estudiantes, valor2 = estudiantes con
     *         alguna inscripción activa, valor3 = ofertas vigentes dirigidas a esa titulación
     * @throws DAOException si falla el acceso a la base de datos
     */
    List<FilaEstadisticaVO> participacionPorTitulacion() throws DAOException;

    /**
     * Devuelve media de inscripciones activas por estudiante validado.
     *
     * @return media de inscripciones activas por estudiante validado (un decimal)
     * @throws DAOException si falla el acceso a la base de datos
     */
    BigDecimal mediaInscripcionesPorEstudiante() throws DAOException;

    /**
     * Devuelve estudiantes que se han inscrito en alguna oferta en los últimos 30 días.
     *
     * @return estudiantes que se han inscrito en alguna oferta en los últimos 30 días
     * @throws DAOException si falla el acceso a la base de datos
     */
    int estudiantesActivosUltimoMes() throws DAOException;
}
