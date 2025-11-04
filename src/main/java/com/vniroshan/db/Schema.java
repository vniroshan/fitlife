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
                            ")");
            st.executeUpdate(
                    "CREATE TABLE IF NOT EXISTS workouts (" +
                            "  id INTEGER PRIMARY KEY AUTOINCREMENT," +
                            "  user_id INTEGER NOT NULL," +
                            "  type TEXT NOT NULL," +
                            "  duration INTEGER NOT NULL," +
                            "  calories INTEGER NOT NULL," +
                            "  date TEXT NOT NULL," +
                            "  notes TEXT," +
                            "  FOREIGN KEY(user_id) REFERENCES users(id)" +
                            ")");
        } catch (Exception e) {
            throw new RuntimeException("DB init failed", e);
        }
    }
}
