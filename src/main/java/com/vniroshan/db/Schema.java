package com.vniroshan.db;

import java.sql.*;

public class Schema {
    public static void ensure() {
        try (Connection c = DB.get(); Statement st = c.createStatement()) {
            st.executeUpdate(
                    "CREATE TABLE IF NOT EXISTS users (" +
                            "  id    INTEGER PRIMARY KEY AUTOINCREMENT," +
                            "  name  TEXT NOT NULL," +
                            "  email TEXT NOT NULL UNIQUE," +
                            "  password  TEXT NOT NULL," +
                            "  age INTEGER," +
                            "  gender TEXT," +
                            "  height REAL," +
                            "  weight REAL," +
                            "  goal_workouts INTEGER DEFAULT 7," +
                            "  goal_calories INTEGER DEFAULT 3000," +
                            "  goal_duration INTEGER DEFAULT 500," +
                            "  created_at TEXT DEFAULT CURRENT_TIMESTAMP" +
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
