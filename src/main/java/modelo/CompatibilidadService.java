package modelo;

import java.util.Comparator;
import java.util.List;
import java.util.Map;

import dao.CompatibilidadDAO;
import dao.DAOException;
import dao.jdbc.JdbcCompatibilidadDAO;
import db.ConexionBD;
import vo.CompatibilidadVO;
import vo.InscritoVO;
import vo.OfertaVO;
import vo.UsuarioVO;

/**
 * Calcula cuánto encaja un estudiante con una oferta (información nueva que se obtiene
 * cruzando el perfil del estudiante con los requisitos de la oferta).
 *
 * <p>Fórmula: {@value #PESO_TITULACION} puntos si la oferta se dirige a su titulación,
 * más {@value #PESO_TECNOLOGIAS} puntos repartidos según la proporción de tecnologías
 * pedidas que domina (todos si la oferta no pide ninguna). Resultado de 0 a 100.</p>
 */
public class CompatibilidadService {

    /** Puntos por estar la oferta dirigida a la titulación del estudiante. */
    public static final int PESO_TITULACION = 40;
    /** Puntos por dominar todas las tecnologías que pide la oferta. */
    public static final int PESO_TECNOLOGIAS = 60;

    private final CompatibilidadDAO compatibilidadDAO;

    /** Crea el servicio con el DAO JDBC y la conexión de la aplicación. */
    public CompatibilidadService() {
        this(new JdbcCompatibilidadDAO(ConexionBD.getDataSource()));
    }

    /**
     * Crea el servicio con los DAO indicados (por ejemplo, para pruebas).
     *
     * @param compatibilidadDAO DAO de compatibilidad
     */
    public CompatibilidadService(CompatibilidadDAO compatibilidadDAO) {
        this.compatibilidadDAO = compatibilidadDAO;
    }

    /**
     * Calcula la compatibilidad del estudiante con cada oferta.
     *
     * @param estudiante estudiante que ha iniciado sesión
     * @return compatibilidad con cada oferta (id de oferta → datos con porcentaje)
     * @throws ServicioException si no se puede calcular
     */
    public Map<Integer, CompatibilidadVO> paraEstudiante(UsuarioVO estudiante) throws ServicioException {
        try {
            Map<Integer, CompatibilidadVO> mapa = compatibilidadDAO.porOferta(estudiante.getIdUsuario());
            mapa.values().forEach(CompatibilidadService::calcular);
            return mapa;
        } catch (DAOException e) {
            throw new ServicioException("No se ha podido calcular la compatibilidad.", e);
        }
    }

    /**
     * Calcula la compatibilidad de los inscritos en una oferta y los ordena de más a menos
     * compatible (a igualdad, por orden de inscripción).
     *
     * @param idOferta  oferta (ya comprobado que es de la empresa)
     * @param inscritos inscritos en la oferta; se reordenan
     * @return compatibilidad de cada inscrito (id de estudiante → datos con porcentaje)
     * @throws ServicioException si no se puede calcular
     */
    public Map<Integer, CompatibilidadVO> paraInscritos(int idOferta, List<InscritoVO> inscritos)
            throws ServicioException {
        try {
            Map<Integer, CompatibilidadVO> mapa = compatibilidadDAO.porInscrito(idOferta);
            mapa.values().forEach(CompatibilidadService::calcular);
            inscritos.sort(Comparator.comparingInt(
                    (InscritoVO x) -> mapa.containsKey(x.getIdEstudiante()) ? mapa.get(x.getIdEstudiante()).getPorcentaje() : 0)
                    .reversed());
            return mapa;
        } catch (DAOException e) {
            throw new ServicioException("No se ha podido calcular la compatibilidad.", e);
        }
    }

    /**
     * Ordena las ofertas de más a menos compatible (orden estable: a igualdad se mantiene
     * el orden recibido).
     *
     * @param ofertas        ofertas; se reordenan
     * @param compatibilidad compatibilidad por id de oferta
     */
    public static void ordenar(List<OfertaVO> ofertas, Map<Integer, CompatibilidadVO> compatibilidad) {
        ofertas.sort(Comparator.comparingInt(
                (OfertaVO o) -> compatibilidad.containsKey(o.getIdOferta()) ? compatibilidad.get(o.getIdOferta()).getPorcentaje() : 0)
                .reversed());
    }

    /** Aplica la fórmula y guarda el porcentaje en el propio objeto. */
    static void calcular(CompatibilidadVO c) {
        double proporcion = c.getTecnologiasPedidas() == 0
                ? 1.0
                : (double) c.getTecnologiasCoincidentes() / c.getTecnologiasPedidas();
        int puntos = (c.isTitulacionCoincide() ? PESO_TITULACION : 0)
                + (int) Math.round(PESO_TECNOLOGIAS * proporcion);
        c.setPorcentaje(puntos);
    }
}
