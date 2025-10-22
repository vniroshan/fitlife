package com.vniroshan.db;

import java.sql.*;

public class Schema {
    public static void ensure() {
        try (Connection c = DB.get(); Statement st = c.createStatement()) {
            st.executeUpdate("""
              CREATE TABLE IF NOT EXISTS note (
                id    INTEGER PRIMARY KEY AUTOINCREMENT,
                text  TEXT NOT NULL,
                done  INTEGER NOT NULL DEFAULT 0
              )
            """);
        } catch (Exception e) {
            throw new RuntimeException("DB init failed", e);
        }
    }
}
