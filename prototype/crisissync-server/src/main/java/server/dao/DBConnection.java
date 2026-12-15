package server.dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * <<control>> JDBC connection factory. ONLY the server holds the MySQL credentials.
 * Credentials are typed in the server monitor screen (nothing is hard-coded except the defaults).
 */
public class DBConnection {

    public static final String DEFAULT_HOST = "localhost";
    public static final String SCHEMA = "crisissync_proto";

    private final String url;
    private final String user;
    private final String password;

    public DBConnection(String dbHost, String user, String password) {
        this.url = "jdbc:mysql://" + dbHost + ":3306/" + SCHEMA
                + "?serverTimezone=Asia/Jerusalem&useSSL=false&allowPublicKeyRetrieval=true";
        this.user = user;
        this.password = password;
    }

    public Connection getConnection() throws SQLException {
        return DriverManager.getConnection(url, user, password);
    }

    public String getUrl() {
        return url;
    }
}
