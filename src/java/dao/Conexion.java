package dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;
import util.Ayudas;

/**
 * Abre conexiones JDBC a MySQL con los datos de config.properties
 * (db.url, db.usuario, db.password).
 *
 * Cada DAO pide una conexión, la usa y la cierra con try-with-resources.
 * Para una beta es suficiente; más adelante se puede cambiar por un pool
 * de conexiones de Tomcat sin tocar los DAO.
 *
 * @author alber
 */
public final class Conexion {

    static {
        try {
            // En Tomcat hay que cargar el driver a mano: el registro automático
            // no siempre funciona con los JAR que van dentro de WEB-INF/lib.
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new IllegalStateException("Falta mysql-connector-j en web/WEB-INF/lib", e);
        }
    }

    private Conexion() {
    }

    public static Connection getConexion() throws SQLException {
        Properties cfg = Ayudas.getConfig();
        String url = cfg.getProperty("db.url", "").trim();
        if (url.isEmpty()) {
            throw new SQLException("db.url está vacío en config.properties");
        }
        return DriverManager.getConnection(url,
                cfg.getProperty("db.usuario", "").trim(),
                cfg.getProperty("db.password", ""));
    }
}
