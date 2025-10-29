package com.vniroshan.db;

import java.sql.*;

public class Schema {
    public static void ensure() {
        try (Connection c = DB.get(); Statement st = c.createStatement()) {
            st.executeUpdate(
                "CREATE TABLE IF NOT EXISTS users (" +
                "  id    INTEGER PRIMARY KEY AUTOINCREMENT," +
                "  username  TEXT NOT NULL," +
                "  password  TEXT NOT NULL" +
                ")"
            );
        } catch (Exception e) {
            throw new RuntimeException("DB init failed", e);
        }
    }
}
