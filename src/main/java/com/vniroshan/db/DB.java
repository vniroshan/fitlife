package com.vniroshan.db;

import java.sql.*;
import java.io.File;

public class DB {
    public static Connection get() throws SQLException, ClassNotFoundException {
        // Create db directory in project root if it doesn't exist
        String projectRoot = System.getProperty("user.dir");
        File dbDir = new File(projectRoot, "db");
        if (!dbDir.exists()) {
            dbDir.mkdirs();
        }
        
        String path = new File(dbDir, "fitlife1.db").getAbsolutePath();
        String url = "jdbc:sqlite:" + path;
        Class.forName("org.sqlite.JDBC");
        return DriverManager.getConnection(url);
    }
}
