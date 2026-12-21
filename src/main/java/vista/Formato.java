package vista;

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/**
 * Funciones para mostrar datos en las páginas JSP en formato español.
 *
 * <p>Se usan desde los JSP con EL, por ejemplo {@code ${Formato.fecha(o.fechaLimite)}},
 * importando la clase en la directiva {@code page}.</p>
 */
public final class Formato {

    private static final Locale ES = Locale.forLanguageTag("es-ES");
    private static final DateTimeFormatter DIA_MES = DateTimeFormatter.ofPattern("d 'de' MMMM", ES);

    /** Clase de utilidad: no se instancia. */
    private Formato() {
    }

    /**
     * Formatea una fecha en español.
     *
     * @param fecha una fecha
     * @return la fecha como "20 de octubre", o cadena vacía si es {@code null}
     */
    public static String fecha(LocalDate fecha) {
        return fecha == null ? "" : fecha.format(DIA_MES);
    }

    /**
     * Formatea un importe mensual en euros.
     *
     * @param importe euros al mes
     * @return el importe como "1.500 €/mes", o "No remunerada" si es 0
     */
    public static String euros(BigDecimal importe) {
        if (importe == null || importe.signum() == 0) {
            return "No remunerada";
        }
        NumberFormat nf = NumberFormat.getNumberInstance(ES);
        nf.setMaximumFractionDigits(2);
        nf.setGroupingUsed(true);
        return nf.format(importe) + " €/mes";
    }

    /**
     * Devuelve el texto de una modalidad para mostrarlo.
     *
     * @param modalidad valor guardado: presencial, hibrida o remoto
     * @return el texto para mostrar: Presencial, Híbrida o En remoto
     */
    public static String modalidad(String modalidad) {
        if (modalidad == null) {
            return "";
        }
        return switch (modalidad) {
            case "hibrida" -> "Híbrida";
            case "remoto" -> "En remoto";
            default -> "Presencial";
        };
    }

    /**
     * Formatea un número en español.
     *
     * @param numero un número
     * @return el número en formato español con un decimal como mucho ("12,5", "150"),
     *         o "—" si es {@code null}
     */
    public static String numero(Number numero) {
        if (numero == null) {
            return "—";
        }
        NumberFormat nf = NumberFormat.getNumberInstance(ES);
        nf.setMaximumFractionDigits(1);
        return nf.format(numero);
    }

    /**
     * Formatea un mes abreviado en español.
     *
     * @param anioMes mes en formato "aaaa-mm"
     * @return el mes abreviado en español, por ejemplo "nov 2026"
     */
    public static String mes(String anioMes) {
        if (anioMes == null || anioMes.length() != 7) {
            return "";
        }
        LocalDate d = LocalDate.parse(anioMes + "-01");
        return d.format(DateTimeFormatter.ofPattern("MMM yyyy", ES)).replace(".", "");
    }
}
