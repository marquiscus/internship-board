package modelo;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import dao.DAOException;
import dao.UsuarioDAO;
import dao.jdbc.JdbcUsuarioDAO;
import db.ConexionBD;
import vo.CompatibilidadVO;
import vo.InscripcionVO;
import vo.OfertaVO;
import vo.PerfilVO;
import vo.UsuarioVO;

/**
 * Pantalla «Mi perfil»: datos de la cuenta y un pequeño resumen de actividad según el rol.
 */
public class PerfilService {

    /** Número de ofertas recomendadas que se muestran al estudiante. */
    public static final int RECOMENDACIONES = 3;

    private final UsuarioDAO usuarioDAO;
    private final OfertaService ofertaService;
    private final InscripcionService inscripcionService;
    private final CompatibilidadService compatibilidadService;

    /** Crea el servicio con los DAO JDBC y los demás servicios de la aplicación. */
    public PerfilService() {
        this(new JdbcUsuarioDAO(ConexionBD.getDataSource()), new OfertaService(), new InscripcionService(),
                new CompatibilidadService());
    }

    /**
     * Crea el servicio con los DAO indicados (por ejemplo, para pruebas).
     *
     * @param usuarioDAO            DAO de usuarios
     * @param ofertaService         servicio de ofertas
     * @param inscripcionService    servicio de inscripciones
     * @param compatibilidadService servicio de compatibilidad
     */
    public PerfilService(UsuarioDAO usuarioDAO, OfertaService ofertaService, InscripcionService inscripcionService,
                         CompatibilidadService compatibilidadService) {
        this.usuarioDAO = usuarioDAO;
        this.ofertaService = ofertaService;
        this.inscripcionService = inscripcionService;
        this.compatibilidadService = compatibilidadService;
    }

    /**
     * Devuelve los datos de perfil del usuario.
     *
     * @param usuario usuario que ha iniciado sesión
     * @return sus datos de perfil
     * @throws ServicioException si no se pueden leer
     */
    public PerfilVO perfil(UsuarioVO usuario) throws ServicioException {
        try {
            return usuarioDAO.buscarPerfil(usuario.getIdUsuario())
                    .orElseThrow(() -> new ServicioException("No se ha encontrado tu cuenta."));
        } catch (DAOException e) {
            throw new ServicioException("No se ha podido cargar tu perfil. Inténtalo más tarde.", e);
        }
    }

    /**
     * Resumen de actividad del estudiante.
     *
     * @param estudiante estudiante que ha iniciado sesión
     * @return «inscripcionesActivas» y «inscripcionesTotales»
     * @throws ServicioException si no se puede calcular
     */
    public Map<String, Integer> resumenEstudiante(UsuarioVO estudiante) throws ServicioException {
        List<InscripcionVO> inscripciones = inscripcionService.misInscripciones(estudiante);
        Map<String, Integer> resumen = new LinkedHashMap<>();
        resumen.put("inscripcionesActivas", (int) inscripciones.stream().filter(InscripcionVO::isActiva).count());
        resumen.put("inscripcionesTotales", inscripciones.size());
        return resumen;
    }

    /**
     * Ofertas vigentes que más encajan con el estudiante (con más de un 0 %) y en las que todavía
     * no se ha inscrito.
     *
     * @param estudiante estudiante que ha iniciado sesión
     * @return hasta {@value #RECOMENDACIONES} ofertas con su compatibilidad, de más a menos compatible
     * @throws ServicioException si no se puede calcular
     */
    public Map<OfertaVO, CompatibilidadVO> recomendaciones(UsuarioVO estudiante) throws ServicioException {
        Set<Integer> yaInscrito = inscripcionService.misInscripciones(estudiante).stream()
                .filter(InscripcionVO::isActiva).map(InscripcionVO::getIdOferta).collect(Collectors.toSet());
        Map<Integer, CompatibilidadVO> compatibilidad = compatibilidadService.paraEstudiante(estudiante);
        List<OfertaVO> ofertas = ofertaService.listarVigentes(null);
        // Fuera las que ya tiene y las que no encajan nada (0 %)
        ofertas.removeIf(o -> yaInscrito.contains(o.getIdOferta())
                || !compatibilidad.containsKey(o.getIdOferta())
                || compatibilidad.get(o.getIdOferta()).getPorcentaje() == 0);
        CompatibilidadService.ordenar(ofertas, compatibilidad);

        Map<OfertaVO, CompatibilidadVO> recomendadas = new LinkedHashMap<>();
        for (OfertaVO o : ofertas.subList(0, Math.min(RECOMENDACIONES, ofertas.size()))) {
            recomendadas.put(o, compatibilidad.get(o.getIdOferta()));
        }
        return recomendadas;
    }

    /**
     * Resumen de actividad de la empresa.
     *
     * @param empresa empresa que ha iniciado sesión
     * @return «ofertasPublicadas», «ofertasActivas» e «inscritos» (inscripciones activas en sus ofertas)
     * @throws ServicioException si no se puede calcular
     */
    public Map<String, Integer> resumenEmpresa(UsuarioVO empresa) throws ServicioException {
        List<OfertaVO> ofertas = ofertaService.ofertasDeEmpresa(empresa);
        Map<String, Integer> resumen = new LinkedHashMap<>();
        resumen.put("ofertasPublicadas", ofertas.size());
        resumen.put("ofertasActivas", (int) ofertas.stream().filter(OfertaService::estaAbierta).count());
        resumen.put("inscritos", ofertas.stream().mapToInt(OfertaVO::getNumInscritos).sum());
        return resumen;
    }
}
