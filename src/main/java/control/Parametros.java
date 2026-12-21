package control;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

/**
 * Utilidades para leer los parámetros de las peticiones.
 */
final class Parametros {

    /** Clase de utilidad: no se instancia. */
    private Parametros() {
    }

    /**
     * Convierte un parámetro en número entero.
     *
     * @param valor texto recibido en un parámetro
     * @return el número entero, o {@code null} si está vacío o no es un número
     */
    static Integer entero(String valor) {
        if (valor == null) {
            return null;
        }
        try {
            return Integer.valueOf(valor.trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }

    /**
     * Limpia un parámetro de texto.
     *
     * @param valor texto recibido en un parámetro
     * @return el texto sin espacios al principio ni al final, o {@code null} si está vacío
     */
    static String texto(String valor) {
        return valor == null || valor.isBlank() ? null : valor.trim();
    }

    /**
     * Convierte un parámetro en un importe decimal.
     *
     * @param valor texto recibido en un parámetro (admite coma o punto decimal)
     * @return el importe, o {@code null} si está vacío o no es un número
     */
    static BigDecimal decimal(String valor) {
        if (texto(valor) == null) {
            return null;
        }
        try {
            return new BigDecimal(valor.trim().replace(',', '.'));
        } catch (NumberFormatException e) {
            return null;
        }
    }

    /**
     * Convierte un parámetro en una fecha.
     *
     * @param valor fecha en formato {@code aaaa-mm-dd} (el que envía {@code <input type="date">})
     * @return la fecha, o {@code null} si está vacía o no es válida
     */
    static LocalDate fecha(String valor) {
        if (texto(valor) == null) {
            return null;
        }
        try {
            return LocalDate.parse(valor.trim());
        } catch (DateTimeParseException e) {
            return null;
        }
    }

    /**
     * Convierte los valores de un parámetro repetido en números enteros.
     *
     * @param valores valores de un parámetro repetido (casillas marcadas)
     * @return los que son números enteros; lista vacía si no hay ninguno
     */
    static List<Integer> enteros(String[] valores) {
        List<Integer> lista = new ArrayList<>();
        if (valores != null) {
            for (String v : valores) {
                Integer n = entero(v);
                if (n != null) {
                    lista.add(n);
                }
            }
        }
        return lista;
    }
}
