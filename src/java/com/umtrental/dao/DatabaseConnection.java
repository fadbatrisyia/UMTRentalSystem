package com.umtrental.dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseConnection {
    private static final String URL = "jdbc:mysql://localhost:3306/umt_rental?useSSL=false&allowPublicKeyRetrieval=true";
    private static final String USER = "root"; // Tukar mengikut tetapan MySQL anda
    private static final String PASSWORD = ""; // Tukar mengikut kata laluan MySQL anda

    public static Connection getConnection() throws SQLException {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            return DriverManager.getConnection(URL, USER, PASSWORD);
        } catch (ClassNotFoundException e) {
            throw new SQLException("Driver tidak dijumpai: " + e.getMessage());
        }
    }
}