package com.atmsystem;

import java.sql.*;

public class DB {

    static final String URL = "jdbc:mysql://localhost:3306/atm_system";
    static final String USER = "root";    //MySQL username
    static final String PASS = "2785";    //MySQL password

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASS);
    }
}
