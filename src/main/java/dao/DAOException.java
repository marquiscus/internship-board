package dao;

import java.sql.SQLException;

/**
 * Excepción de la capa de acceso a datos.
 *
 * <p>Los DAO no dejan salir {@link SQLException}: la convierten en esta excepción con un
 * mensaje comprensible y guardan siempre la causa original ({@link #getCause()}).</p>
 */
public class DAOException extends Exception {

    private static final long serialVersionUID = 1L;

    /**
     * Crea la excepción con un mensaje.
     *
     * @param mensaje descripción del error
     */
    public DAOException(String mensaje) {
        super(mensaje);
    }

    /**
     * Crea la excepción con un mensaje y su causa.
     *
     * @param mensaje descripción del error
     * @param causa   excepción original
     */
    public DAOException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }

    /**
     * Traduce un error de PostgreSQL según su código SQLSTATE.
     *
     * @param accion lo que se intentaba hacer, p. ej. "crear la oferta"
     * @param e      el error original
     * @return la excepción con un mensaje comprensible
     */
    public static DAOException desde(String accion, SQLException e) {
        String motivo = switch (e.getSQLState() == null ? "" : e.getSQLState()) {
            case "23505" -> "ya existe un registro con esos datos";
            case "23503" -> "hace referencia a un elemento que no existe";
            case "23502" -> "falta un campo obligatorio";
            case "23514" -> "algún valor no está permitido";
            case "08001", "08006" -> "no se puede conectar con la base de datos";
            default -> "error de base de datos";
        };
        return new DAOException("No se pudo " + accion + ": " + motivo, e);
    }
}
