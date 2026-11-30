package config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class PostgreSQLConnection {

    static String url = System.getenv("POSTGRESQL_URL");
    static String user = System.getenv("POSTGRESQL_USER");
    static String pass = System.getenv("POSTGRESQL_PASSWORD");

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(url, user, pass);
    }
}
