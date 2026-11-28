package com.scc.dao;

import java.io.File;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.PreparedStatement;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Opens SQLite connections. (The tables are created by DatabaseInitializer.)
 * Every DAO uses this one class, so the whole system uses ONE database file.
 * No connection is kept open: every DAO method opens its own and closes it.
 */
public class DatabaseConnection {
    // The database file is created in the project folder the first time the program runs.
    private static final String DB_URL = "jdbc:sqlite:event_registration.db";
    private static final String DB_FILE = "event_registration.db";

    public static String getDatabasePath() {
        return DB_FILE;
    }

    public static long getDatabaseFileSize() {
        File file = new File(DB_FILE);
        return file.exists() ? file.length() : 0;
    }

    // Opens a new connection and turns on foreign-key checking (SQLite has it OFF by default).
    public static Connection getConnection() throws SQLException {
        Connection conn = DriverManager.getConnection(DB_URL);
        try (PreparedStatement st = conn.prepareStatement("PRAGMA foreign_keys = ON")) {
            st.execute();
        } catch (SQLException e) {
            conn.close();
            throw e;
        }
        return conn;
    }

    // Current date and time as text, for example 2026-10-11 14:30:05
    public static String now() {
        return LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
    }

    // Returns the ID of the row that was just inserted on this same connection.
    public static int lastInsertId(Connection conn) throws SQLException {
        try (PreparedStatement st = conn.prepareStatement("SELECT last_insert_rowid()");
             ResultSet rs = st.executeQuery()) {
            rs.next();
            return rs.getInt(1);
        }
    }
}