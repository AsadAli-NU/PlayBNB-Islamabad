package com.playbnb.db;

import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * GoF Singleton: single managed gateway to the MSSQL Server database.
 * Loads config from src/main/resources/db.properties.
 */
public final class Database {
    private static Database instance;

    private final String url;
    private final String user;
    private final String password;

    private Database() {
        Properties p = new Properties();
        try (InputStream in = Database.class.getResourceAsStream("/db.properties")) {
            if (in == null) throw new IllegalStateException("db.properties not found on classpath");
            p.load(in);
        } catch (Exception e) {
            throw new RuntimeException("Cannot load db.properties", e);
        }
        this.url = p.getProperty("db.url");
        this.user = p.getProperty("db.user");
        this.password = p.getProperty("db.password");
        try { Class.forName("com.microsoft.sqlserver.jdbc.SQLServerDriver"); }
        catch (ClassNotFoundException e) { throw new RuntimeException("MSSQL JDBC driver missing", e); }
    }

    public static synchronized Database get() {
        if (instance == null) instance = new Database();
        return instance;
    }

    public Connection open() throws SQLException {
        return DriverManager.getConnection(url, user, password);
    }
}
