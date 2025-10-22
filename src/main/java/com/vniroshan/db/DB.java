package com.vniroshan.db;

import java.sql.*;

public class DB {
    public static Connection get() throws SQLException, ClassNotFoundException {
        String path="C://db//mydb.db";
        String url="jdbc:sqlite:" + path;
        Class.forName("org.sqlite.JDBC");
        return DriverManager.getConnection(url);
    }
}
