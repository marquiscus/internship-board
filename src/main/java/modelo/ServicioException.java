package modelo;

/**
 * Error de la capa de modelo: una regla de negocio no se cumple o la operación no se
 * ha podido completar. Su mensaje está pensado para mostrarse al usuario.
 */
public class ServicioException extends Exception {

    private static final long serialVersionUID = 1L;

    /** Campo del formulario que ha causado el error, o {@code null}. */
    private String campo;

    /**
     * Crea la excepción con un mensaje para el usuario.
     *
     * @param mensaje descripción del error, comprensible para el usuario
     */
    public ServicioException(String mensaje) {
        super(mensaje);
    }

    /**
     * Crea la excepción con un mensaje para el usuario y su causa.
     *
     * @param mensaje descripción del error, comprensible para el usuario
     * @param causa   excepción original
     */
    public ServicioException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }

    /**
     * Crea un error asociado a un campo del formulario, para que la vista lo marque.
     *
     * @param campo   nombre del campo (atributo {@code name} del formulario)
     * @param mensaje descripción del error, comprensible para el usuario
     * @return la excepción
     */
    public static ServicioException enCampo(String campo, String mensaje) {
        ServicioException e = new ServicioException(mensaje);
        e.campo = campo;
        return e;
    }

    /**
     * Devuelve campo del formulario que ha causado el error, o {@code null}.
     *
     * @return campo del formulario que ha causado el error, o {@code null}
     */
    public String getCampo() {
        return campo;
    }
}
