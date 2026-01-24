package com.dreamapi.utils;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.ResultSet;


/**
 *  Database Conection - manages PostgreSQL db connection
 *  DriverManager as required(No DataSource)
 */

public class DatabaseConnection {
    // PostgreSQL connection parameters

    private static final String URL = "jdbc:postgresql://localhost:5434/dream_db";
    private static final String USERNAME = "postgres";
    private static final String PASSWORD = "123456789";


    //Private constructor to prevent instantiation
    private DatabaseConnection(){
        // As utility class - no instances needed
    }

    /**
     * Establishes and returns a connection to the database
     * @return Connection object
     * @throws SQLException if connection fails
     */

    public static Connection getConnection() throws SQLException {
        try {
            // Load PostgreSQL JDBC Driver
            Class.forName("org.postgresql.Driver");

            // Return connection using DriverManager
            return DriverManager.getConnection(URL, USERNAME, PASSWORD);

        } catch (ClassNotFoundException e){
            throw new SQLException("PostgreSQL JDBC Driver not found. Add postgresql jar to classpath.", e);
        }
    }

    /**
     * Test Database connection
     * @return true if connection is successful
     */

    public static boolean testConnection() {
        try (Connection conn = getConnection()) {

            // 1) basic check
            boolean ok = conn != null && !conn.isClosed();

            // 2) show server port (debug)
            try (Statement st = conn.createStatement();
                 ResultSet rs = st.executeQuery("SELECT inet_server_port()")) {

                if (rs.next()) {
                    System.out.println("JAVA connected to port: " + rs.getInt(1));
                }
            }

            return ok;

        } catch (SQLException e) {
            System.err.println("Database connection test failed: " + e.getMessage());
            return false;
        }
    }

    /**
     * Safely close connection (helper method)
     * @param conn Connection to close
     */

    public static void closeConnection(Connection conn){
        if (conn != null){
            try {
                conn.close();
            } catch (SQLException e) {
                System.err.println("Error closing connection: " + e.getMessage() );
            }
        }
    }
}
