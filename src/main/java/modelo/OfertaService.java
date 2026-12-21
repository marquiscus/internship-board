package modelo;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import dao.CatalogoDAO;
import dao.DAOException;
import dao.OfertaDAO;
import dao.jdbc.JdbcCatalogoDAO;
import dao.jdbc.JdbcOfertaDAO;
import db.ConexionBD;
import vo.ElementoCatalogoVO;
import vo.FiltroOfertasVO;
import vo.OfertaVO;
import vo.UsuarioVO;

/**
 * Casos de uso sobre las ofertas (capa de modelo): listado y detalle públicos (P4, P5)
 * y panel de la empresa (P7, P8).
 *
 * <p>Aquí están las reglas de negocio; el acceso a la base de datos se delega en los DAO.
 * Los Servlets usan esta clase y nunca acceden a los DAO directamente.</p>
 */
public class OfertaService {

    private final OfertaDAO ofertaDAO;
    private final CatalogoDAO catalogoDAO;

    /** Crea el servicio con los DAO JDBC y la conexión de la aplicación. */
    public OfertaService() {
        this(new JdbcOfertaDAO(ConexionBD.getDataSource()), new JdbcCatalogoDAO(ConexionBD.getDataSource()));
    }

    /**
     * Crea el servicio con los DAO indicados (por ejemplo, para pruebas).
     *
     * @param ofertaDAO   DAO de ofertas (permite sustituirlo, por ejemplo en pruebas)
     * @param catalogoDAO DAO de catálogos
     */
    public OfertaService(OfertaDAO ofertaDAO, CatalogoDAO catalogoDAO) {
        this.ofertaDAO = ofertaDAO;
        this.catalogoDAO = catalogoDAO;
    }

    // ------------------------------------------------------------------
    // Consultas públicas
    // ------------------------------------------------------------------

    /**
     * Devuelve las ofertas que se pueden consultar (activas y con plazo abierto) que
     * cumplen los criterios de búsqueda.
     *
     * @param filtro criterios de búsqueda y orden ({@code null}: sin filtros)
     * @return lista de ofertas vigentes
     * @throws ServicioException si no se pueden leer
     */
    public List<OfertaVO> listarVigentes(FiltroOfertasVO filtro) throws ServicioException {
        try {
            return ofertaDAO.listarVigentes(filtro);
        } catch (DAOException e) {
            throw new ServicioException("No se han podido cargar las ofertas. Inténtalo más tarde.", e);
        }
    }

    /**
     * Devuelve una oferta para mostrar su detalle.
     *
     * @param idOferta identificador de la oferta
     * @return la oferta
     * @throws ServicioException si no existe o no se puede leer
     */
    public OfertaVO detalle(int idOferta) throws ServicioException {
        try {
            return ofertaDAO.buscarPorId(idOferta)
                    .orElseThrow(() -> new ServicioException("La oferta no existe."));
        } catch (DAOException e) {
            throw new ServicioException("No se ha podido cargar la oferta. Inténtalo más tarde.", e);
        }
    }

    /**
     * Una oferta admite inscripciones si está activa y su plazo no ha terminado.
     *
     * @param oferta oferta
     * @return {@code true} si está abierta
     */
    public static boolean estaAbierta(OfertaVO oferta) {
        return "activa".equals(oferta.getEstado())
                && !oferta.getFechaLimite().isBefore(LocalDate.now());
    }

    // ------------------------------------------------------------------
    // Panel de la empresa
    // ------------------------------------------------------------------

    /**
     * Devuelve las ofertas publicadas por la empresa.
     *
     * @param empresa usuario que ha iniciado sesión (rol empresa)
     * @return sus ofertas, con el número de inscritos de cada una
     * @throws ServicioException si no se pueden leer
     */
    public List<OfertaVO> ofertasDeEmpresa(UsuarioVO empresa) throws ServicioException {
        try {
            return ofertaDAO.listarPorEmpresa(empresa.getIdUsuario());
        } catch (DAOException e) {
            throw new ServicioException("No se han podido cargar tus ofertas. Inténtalo más tarde.", e);
        }
    }

    /**
     * Cierra una oferta: los estudiantes ya no podrán inscribirse. Solo puede hacerlo la
     * empresa que la publicó.
     *
     * @param empresa  usuario que ha iniciado sesión (rol empresa)
     * @param idOferta oferta que se cierra
     * @throws ServicioException si la oferta no es suya, ya estaba cerrada o falla el guardado
     */
    public void cerrar(UsuarioVO empresa, int idOferta) throws ServicioException {
        try {
            if (!ofertaDAO.cerrar(idOferta, empresa.getIdUsuario())) {
                throw new ServicioException("No se ha podido cerrar: la oferta no es tuya o ya estaba cerrada.");
            }
        } catch (DAOException e) {
            throw new ServicioException("No se ha podido cerrar la oferta. Inténtalo más tarde.", e);
        }
    }

    /**
     * Publica una oferta de la empresa comprobando antes los datos y las reglas de negocio.
     *
     * @param empresa         usuario que ha iniciado sesión (rol empresa)
     * @param oferta          datos de la oferta (sin id ni empresa)
     * @param idsTitulaciones titulaciones a las que se dirige (al menos una)
     * @param idsTecnologias  tecnologías que requiere (puede estar vacía)
     * @return identificador de la nueva oferta
     * @throws ServicioException si un dato no es válido (indica el campo) o falla el guardado
     */
    public int publicar(UsuarioVO empresa, OfertaVO oferta, List<Integer> idsTitulaciones,
                        List<Integer> idsTecnologias) throws ServicioException {
        if (!empresa.isValidado()) {
            throw new ServicioException("Tu empresa aún no está validada. Podrás publicar ofertas cuando "
                    + "el administrador la valide.");
        }
        comprobarDatos(oferta, idsTitulaciones);
        oferta.setIdEmpresa(empresa.getIdUsuario());
        try {
            return ofertaDAO.crear(oferta, idsTitulaciones, idsTecnologias);
        } catch (DAOException e) {
            throw new ServicioException("No se ha podido publicar la oferta. Revisa los datos.", e);
        }
    }

    /** Comprueba los datos de una oferta nueva; lanza el error del primer campo incorrecto. */
    private static void comprobarDatos(OfertaVO o, List<Integer> idsTitulaciones) throws ServicioException {
        if (o.getTitulo() == null) {
            throw ServicioException.enCampo("titulo", "El título es obligatorio.");
        }
        if (o.getTitulo().length() > 150) {
            throw ServicioException.enCampo("titulo", "El título no puede tener más de 150 caracteres.");
        }
        if (o.getIdTipo() <= 0) {
            throw ServicioException.enCampo("tipo", "Elige el tipo de oferta.");
        }
        if (o.getRemuneracion() == null) {
            throw ServicioException.enCampo("remuneracion", "La remuneración es obligatoria.");
        }
        if (o.getRemuneracion().compareTo(BigDecimal.ZERO) < 0
                || o.getRemuneracion().compareTo(new BigDecimal("999999")) > 0) {
            throw ServicioException.enCampo("remuneracion", "La remuneración debe ser un importe positivo.");
        }
        if (o.getHorasSemanales() < 1 || o.getHorasSemanales() > 40) {
            throw ServicioException.enCampo("horas", "Las horas semanales deben estar entre 1 y 40.");
        }
        if (o.getDuracionMeses() < 1 || o.getDuracionMeses() > 36) {
            throw ServicioException.enCampo("duracion", "La duración debe estar entre 1 y 36 meses.");
        }
        if (o.getModalidad() == null || !List.of("presencial", "hibrida", "remoto").contains(o.getModalidad())) {
            throw ServicioException.enCampo("modalidad", "Elige la modalidad.");
        }
        // Una oferta presencial o híbrida tiene que decir dónde es
        if (!"remoto".equals(o.getModalidad()) && o.getIdZona() == null) {
            throw ServicioException.enCampo("zona", "Indica la zona: solo las ofertas en remoto pueden no tenerla.");
        }
        if (o.getFechaLimite() == null || o.getFechaLimite().isBefore(LocalDate.now())) {
            throw ServicioException.enCampo("fechaLimite", "La fecha límite debe ser hoy o una fecha posterior.");
        }
        if (o.getDescripcion() == null) {
            throw ServicioException.enCampo("descripcion", "La descripción es obligatoria.");
        }
        // Participación (1,N) de OFERTA en «se dirige a»: no se puede expresar en la tabla
        if (idsTitulaciones == null || idsTitulaciones.isEmpty()) {
            throw ServicioException.enCampo("titulaciones", "Marca al menos una titulación.");
        }
    }

    // ------------------------------------------------------------------
    // Catálogos para el formulario de nueva oferta
    // ------------------------------------------------------------------

    /**
     * Devuelve tipos de oferta.
     *
     * @return tipos de oferta
     * @throws ServicioException si no se pueden leer
     */
    public List<ElementoCatalogoVO> tiposOferta() throws ServicioException {
        try {
            return catalogoDAO.listarTiposOferta();
        } catch (DAOException e) {
            throw new ServicioException("No se han podido cargar los tipos de oferta.", e);
        }
    }

    /**
     * Devuelve zonas.
     *
     * @return zonas
     * @throws ServicioException si no se pueden leer
     */
    public List<ElementoCatalogoVO> zonas() throws ServicioException {
        try {
            return catalogoDAO.listarZonas();
        } catch (DAOException e) {
            throw new ServicioException("No se han podido cargar las zonas.", e);
        }
    }

    /**
     * Devuelve titulaciones.
     *
     * @return titulaciones
     * @throws ServicioException si no se pueden leer
     */
    public List<ElementoCatalogoVO> titulaciones() throws ServicioException {
        try {
            return catalogoDAO.listarTitulaciones();
        } catch (DAOException e) {
            throw new ServicioException("No se han podido cargar las titulaciones.", e);
        }
    }

    /**
     * Devuelve tecnologías.
     *
     * @return tecnologías
     * @throws ServicioException si no se pueden leer
     */
    public List<ElementoCatalogoVO> tecnologias() throws ServicioException {
        try {
            return catalogoDAO.listarTecnologias();
        } catch (DAOException e) {
            throw new ServicioException("No se han podido cargar las tecnologías.", e);
        }
    }
}
