package db;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

import javax.sql.DataSource;

import org.postgresql.ds.PGSimpleDataSource;

/**
 * Proporciona el {@link DataSource} con el que los DAO obtienen sus conexiones.
 *
 * <p>Los datos de conexión se leen del fichero {@code bd.properties}, que está en el
 * classpath de la aplicación ({@code WEB-INF/classes}). Si el fichero no existe se usan
 * los valores de la base de datos de Docker de la Práctica 3.</p>
 */
public final class ConexionBD {

    private static DataSource dataSource;

    /** Clase de utilidad: no se instancia. */
    private ConexionBD() {
    }

    /**
     * Devuelve el {@code DataSource} de la aplicación, creándolo la primera vez.
     *
     * @return el DataSource configurado con los datos de {@code bd.properties}
     */
    public static synchronized DataSource getDataSource() {
        if (dataSource == null) {
            Properties p = new Properties();
            try (InputStream in = ConexionBD.class.getClassLoader().getResourceAsStream("bd.properties")) {
                if (in != null) {
                    p.load(in);
                }
            } catch (IOException e) {
                throw new IllegalStateException("No se pudo leer bd.properties", e);
            }
            PGSimpleDataSource ds = new PGSimpleDataSource();
            ds.setURL(p.getProperty("url",
                    "jdbc:postgresql://localhost:5432/sisinf_bolsa?currentSchema=bolsa,public"));
            ds.setUser(p.getProperty("usuario", "bolsa_app"));
            ds.setPassword(p.getProperty("contrasena", "bolsa_app"));
            dataSource = ds;
        }
        return dataSource;
    }
}
