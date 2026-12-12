package com.example.movie.persistence;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public final class DatabaseSettings {
    public static final String JDBC_URL =
            "jdbc:mysql://localhost:3306/movie_list?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";

    private DatabaseSettings() {
    }

    public static String username() {
        return requiredSetting("MOVIE_DB_USERNAME");
    }

    public static String password() {
        return requiredSetting("MOVIE_DB_PASSWORD");
    }

    public static Connection openConnection() throws SQLException {
        return DriverManager.getConnection(JDBC_URL, username(), password());
    }

    private static String requiredSetting(String name) {
        String value = System.getenv(name);
        if (value == null || value.isBlank()) {
            throw new IllegalStateException("Set the " + name + " environment variable before connecting to MySQL.");
        }
        return value;
    }
}
