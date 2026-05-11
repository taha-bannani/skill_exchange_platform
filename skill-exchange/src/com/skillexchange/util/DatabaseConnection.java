package com.skillexchange.util;

import java.sql.*;

public class DatabaseConnection {
    // CHANGE THESE TO YOUR SQL SERVER CREDENTIALS
    private static final String URL = "jdbc:sqlserver://localhost:1433;databaseName=SkillExchangeDB;encrypt=true;trustServerCertificate=true";
    private static final String USER = "sa";  // Your SQL Server username
    private static final String PASSWORD = "lmli7sf200200";  // Your SQL Server password
    
    private static DatabaseConnection instance;
    private Connection connection;
    
    private DatabaseConnection() {
        try {
            Class.forName("com.microsoft.sqlserver.jdbc.SQLServerDriver");
            System.out.println("✅ JDBC Driver loaded successfully");
        } catch (ClassNotFoundException e) {
            System.err.println("❌ JDBC Driver not found! Make sure mssql-jdbc JAR is added to classpath");
            throw new RuntimeException("SQL Server JDBC Driver not found", e);
        }
    }
    
    public static synchronized DatabaseConnection getInstance() {
        if (instance == null) instance = new DatabaseConnection();
        return instance;
    }
    
    public Connection getConnection() throws SQLException {
        if (connection == null || connection.isClosed()) {
            connection = DriverManager.getConnection(URL, USER, PASSWORD);
        }
        return connection;
    }
    
    public void beginTransaction() throws SQLException { getConnection().setAutoCommit(false); }
    public void commit() throws SQLException { getConnection().commit(); getConnection().setAutoCommit(true); }
    public void rollback() throws SQLException { getConnection().rollback(); getConnection().setAutoCommit(true); }
}