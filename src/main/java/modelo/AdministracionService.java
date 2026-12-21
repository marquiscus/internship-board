package modelo;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Comparator;
import java.util.List;

import dao.DAOException;
import dao.EstadisticasDAO;
import dao.UsuarioDAO;
import dao.jdbc.JdbcEstadisticasDAO;
import dao.jdbc.JdbcUsuarioDAO;
import db.ConexionBD;
import vo.EstadisticasVO;
import vo.FilaEstadisticaVO;
import vo.UsuarioVO;

/**
 * Casos de uso del administrador: validar cuentas (P10) y ver estadísticas (P9).
 */
public class AdministracionService {

    /** Número de empresas que se muestran en «Empresas de mayor interés». */
    private static final int TOP_EMPRESAS = 5;
    /** Meses que abarca la gráfica de ofertas publicadas. */
    private static final int MESES_GRAFICA = 6;

    /** Etiquetas del desajuste entre lo que piden las ofertas y lo que saben los estudiantes. */
    public static final String NADIE_LA_DOMINA = "Nadie la domina";
    /** Hay más ofertas que la piden que estudiantes que la dominan. */
    public static final String FALTAN_PERFILES = "Faltan perfiles";
    /** Ninguna oferta vigente la pide. */
    public static final String SIN_DEMANDA = "Sin demanda";
    /** Hay al menos tantos estudiantes como ofertas. */
    public static final String CUBIERTA = "Cubierta";

    private final UsuarioDAO usuarioDAO;
    private final EstadisticasDAO estadisticasDAO;

    /** Crea el servicio con los DAO JDBC y la conexión de la aplicación. */
    public AdministracionService() {
        this(new JdbcUsuarioDAO(ConexionBD.getDataSource()), new JdbcEstadisticasDAO(ConexionBD.getDataSource()));
    }

    /**
     * Crea el servicio con los DAO indicados (por ejemplo, para pruebas).
     *
     * @param usuarioDAO      DAO de usuarios
     * @param estadisticasDAO DAO de estadísticas
     */
    public AdministracionService(UsuarioDAO usuarioDAO, EstadisticasDAO estadisticasDAO) {
        this.usuarioDAO = usuarioDAO;
        this.estadisticasDAO = estadisticasDAO;
    }

    /**
     * Devuelve cuentas pendientes de validar, las más antiguas primero.
     *
     * @return cuentas pendientes de validar, las más antiguas primero
     * @throws ServicioException si no se pueden leer
     */
    public List<UsuarioVO> pendientes() throws ServicioException {
        try {
            return usuarioDAO.listarPendientes();
        } catch (DAOException e) {
            throw new ServicioException("No se han podido cargar las solicitudes. Inténtalo más tarde.", e);
        }
    }

    /**
     * Valida una cuenta pendiente: a partir de ahora podrá inscribirse o publicar ofertas.
     *
     * @param admin     administrador que ha iniciado sesión
     * @param idUsuario cuenta que se valida
     * @throws ServicioException si la cuenta ya no estaba pendiente o falla el guardado
     */
    public void validar(UsuarioVO admin, int idUsuario) throws ServicioException {
        resolver(admin, idUsuario, "validado");
    }

    /**
     * Rechaza una cuenta pendiente: ya no podrá iniciar sesión.
     *
     * @param admin     administrador que ha iniciado sesión
     * @param idUsuario cuenta que se rechaza
     * @throws ServicioException si la cuenta ya no estaba pendiente o falla el guardado
     */
    public void rechazar(UsuarioVO admin, int idUsuario) throws ServicioException {
        resolver(admin, idUsuario, "rechazado");
    }

    private void resolver(UsuarioVO admin, int idUsuario, String estado) throws ServicioException {
        try {
            if (!usuarioDAO.resolverValidacion(idUsuario, estado, admin.getIdUsuario())) {
                throw new ServicioException("Esa solicitud ya no está pendiente.");
            }
        } catch (DAOException e) {
            throw new ServicioException("No se ha podido guardar la decisión. Inténtalo más tarde.", e);
        }
    }

    /**
     * Devuelve todos los datos de la pantalla de estadísticas.
     *
     * @return todos los datos de la pantalla de estadísticas
     * @throws ServicioException si no se pueden calcular
     */
    public EstadisticasVO estadisticas() throws ServicioException {
        try {
            EstadisticasVO e = new EstadisticasVO();
            e.setOfertasVigentes(estadisticasDAO.ofertasVigentes());
            e.setPorcentajeInscritos(estadisticasDAO.porcentajeEstudiantesInscritos());
            e.setRemuneracionMedia(estadisticasDAO.remuneracionMedia());
            e.setCuentasPendientes(estadisticasDAO.cuentasPendientes());
            e.setEmpresas(estadisticasDAO.empresasConMasInscritos(TOP_EMPRESAS));
            e.setTecnologias(desajusteFormativo(estadisticasDAO.tecnologiasOfertaDemanda()));
            e.setOfertasPorMes(estadisticasDAO.ofertasPorMes(MESES_GRAFICA));
            e.setMaxOfertasMes(e.getOfertasPorMes().stream()
                    .mapToInt(f -> f.getValor1().intValue()).max().orElse(0));
            e.setMaxOfertasMes(Math.max(1, e.getMaxOfertasMes()));
            e.setOfertasPorEstado(estadisticasDAO.ofertasPorEstado());
            e.setUsuariosPorPerfil(estadisticasDAO.usuariosPorPerfil());
            e.setTitulaciones(participacion(estadisticasDAO.participacionPorTitulacion()));
            e.setMediaInscripciones(estadisticasDAO.mediaInscripcionesPorEstudiante());
            e.setActivosUltimoMes(estadisticasDAO.estudiantesActivosUltimoMes());
            return e;
        } catch (DAOException ex) {
            throw new ServicioException("No se han podido calcular las estadísticas. Inténtalo más tarde.", ex);
        }
    }

    /**
     * Añade a cada tecnología las ofertas por estudiante (ofertas / estudiantes que la dominan)
     * y una etiqueta que resume el desajuste. Las que necesitan atención quedan primero.
     *
     * @param filas valor1 = ofertas vigentes que la piden, valor2 = estudiantes que la dominan
     * @return las mismas filas, con valor3 = ofertas por estudiante ({@code null} si nadie la domina)
     */
    static List<FilaEstadisticaVO> desajusteFormativo(List<FilaEstadisticaVO> filas) {
        for (FilaEstadisticaVO f : filas) {
            int ofertas = f.getValor1().intValue();
            int estudiantes = f.getValor2().intValue();
            f.getValores().add(estudiantes == 0 ? null : dividir(ofertas, estudiantes, 1));
            if (ofertas == 0) {
                f.setEtiqueta(SIN_DEMANDA);
            } else if (estudiantes == 0) {
                f.setEtiqueta(NADIE_LA_DOMINA);
            } else if (ofertas > estudiantes) {
                f.setEtiqueta(FALTAN_PERFILES);
            } else {
                f.setEtiqueta(CUBIERTA);
            }
        }
        // Primero lo que necesita atención (nadie la domina, faltan perfiles); dentro, el orden de la consulta
        filas.sort(Comparator.comparingInt(f -> List.of(NADIE_LA_DOMINA, FALTAN_PERFILES, CUBIERTA, SIN_DEMANDA)
                .indexOf(f.getEtiqueta())));
        return filas;
    }

    /**
     * Añade a cada titulación el % de participación y las ofertas por estudiante.
     *
     * @param filas valor1 = estudiantes, valor2 = inscritos, valor3 = ofertas vigentes
     * @return las mismas filas, con valor4 = % de participación y valor5 = ofertas por estudiante
     */
    static List<FilaEstadisticaVO> participacion(List<FilaEstadisticaVO> filas) {
        for (FilaEstadisticaVO f : filas) {
            int estudiantes = f.getValores().get(0).intValue();
            int inscritos = f.getValores().get(1).intValue();
            int ofertas = f.getValores().get(2).intValue();
            f.getValores().add(dividir(100 * inscritos, estudiantes, 0));
            f.getValores().add(dividir(ofertas, estudiantes, 1));
        }
        return filas;
    }

    /** a / b redondeado, o 0 si b es 0. */
    private static BigDecimal dividir(int a, int b, int decimales) {
        return b == 0 ? BigDecimal.ZERO
                : BigDecimal.valueOf(a).divide(BigDecimal.valueOf(b), decimales, RoundingMode.HALF_UP);
    }
}
