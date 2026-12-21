package modelo;

import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

/**
 * Cifrado de contraseñas con PBKDF2-HMAC-SHA256 (incluido en Java, sin librerías).
 *
 * <p>Nunca se guarda la contraseña: se guarda una cadena con el formato
 * {@code pbkdf2$iteraciones$sal$hash}, con una sal aleatoria distinta para cada
 * usuario. Para comprobar una contraseña se repite el cálculo con la misma sal.</p>
 */
public final class Contrasenas {

    private static final String ALGORITMO = "PBKDF2WithHmacSHA256";
    /** Iteraciones recomendadas por OWASP para PBKDF2-HMAC-SHA256. */
    private static final int ITERACIONES = 600_000;
    private static final int BYTES_SAL = 16;
    private static final int BITS_HASH = 256;
    private static final SecureRandom ALEATORIO = new SecureRandom();

    /** Clase de utilidad: no se instancia. */
    private Contrasenas() {
    }

    /**
     * Cifra una contraseña con una sal nueva.
     *
     * @param contrasena contraseña en claro
     * @return cadena para guardar en {@code usuario.contrasena_hash}
     */
    public static String cifrar(String contrasena) {
        byte[] sal = new byte[BYTES_SAL];
        ALEATORIO.nextBytes(sal);
        byte[] hash = calcular(contrasena.toCharArray(), sal, ITERACIONES);
        Base64.Encoder b64 = Base64.getEncoder();
        return "pbkdf2$" + ITERACIONES + "$" + b64.encodeToString(sal) + "$" + b64.encodeToString(hash);
    }

    /**
     * Comprueba si una contraseña coincide con la guardada.
     *
     * @param contrasena contraseña en claro introducida por el usuario
     * @param guardada   cadena guardada en la base de datos
     * @return {@code true} si coincide
     */
    public static boolean comprobar(String contrasena, String guardada) {
        if (contrasena == null || guardada == null) {
            return false;
        }
        String[] partes = guardada.split("\\$");
        if (partes.length != 4 || !"pbkdf2".equals(partes[0])) {
            return false;
        }
        Base64.Decoder b64 = Base64.getDecoder();
        byte[] sal = b64.decode(partes[2]);
        byte[] esperado = b64.decode(partes[3]);
        byte[] calculado = calcular(contrasena.toCharArray(), sal, Integer.parseInt(partes[1]));
        // Comparación en tiempo constante: no da pistas por lo que tarda
        return MessageDigest.isEqual(esperado, calculado);
    }

    /** Aplica PBKDF2 a la contraseña con la sal y las iteraciones indicadas. */
    private static byte[] calcular(char[] contrasena, byte[] sal, int iteraciones) {
        try {
            PBEKeySpec spec = new PBEKeySpec(contrasena, sal, iteraciones, BITS_HASH);
            return SecretKeyFactory.getInstance(ALGORITMO).generateSecret(spec).getEncoded();
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("PBKDF2 no disponible en esta JVM", e);
        }
    }

    /**
     * Genera el hash de una contraseña desde la línea de comandos (para los datos de prueba).
     *
     * @param args la contraseña
     */
    public static void main(String[] args) {
        System.out.println(cifrar(args.length > 0 ? args[0] : "1234"));
    }
}
