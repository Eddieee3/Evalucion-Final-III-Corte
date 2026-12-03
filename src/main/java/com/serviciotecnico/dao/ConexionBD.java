package com.serviciotecnico.dao;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Crea conexiones JDBC a PostgreSQL.
 * Las credenciales NO están en el código: se leen de variables de entorno
 * (DB_URL, DB_USER, DB_PASSWORD) o, si no existen, del archivo local
 * db.properties (ignorado por git). Ver db.properties.example.
 */
public final class ConexionBD {

    private static final String ARCHIVO = "db.properties";
    private static Properties config;

    private ConexionBD() {
    }

    /** Devuelve una conexión nueva; quien la usa debe cerrarla (try-with-resources). */
    public static Connection obtenerConexion() throws SQLException {
        Properties p = cargarConfig();
        String url = valor("DB_URL", p.getProperty("db.url"));
        String user = valor("DB_USER", p.getProperty("db.user"));
        String pass = valor("DB_PASSWORD", p.getProperty("db.password"));
        if (url == null || user == null || pass == null) {
            throw new SQLException("Falta la configuración de la base de datos. Cree el archivo "
                    + ARCHIVO + " a partir de db.properties.example o defina DB_URL, DB_USER y DB_PASSWORD.");
        }
        return DriverManager.getConnection(url, user, pass);
    }

    private static String valor(String variableEntorno, String porDefecto) {
        String env = System.getenv(variableEntorno);
        return (env != null && !env.isBlank()) ? env : porDefecto;
    }

    private static synchronized Properties cargarConfig() throws SQLException {
        if (config == null) {
            Properties p = new Properties();
            Path archivo = Path.of(ARCHIVO);
            if (Files.exists(archivo)) {
                try (InputStream in = Files.newInputStream(archivo)) {
                    p.load(in);
                } catch (IOException e) {
                    throw new SQLException("No se pudo leer " + ARCHIVO + ": " + e.getMessage(), e);
                }
            }
            config = p;
        }
        return config;
    }
}
