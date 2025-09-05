package com.companyname.omnitest.db;

import com.companyname.omnitest.utils.ConfigReader;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.Statement;

/**
 * Manages database connections using JDBC
 */
public class DbManager {
    
    private static final Logger logger = LogManager.getLogger(DbManager.class);
    private Connection connection;
    
    public DbManager() {
        // Initialize connection if needed
    }
    
    public Connection getConnection() throws Exception {
        if (connection == null || connection.isClosed()) {
            String url = ConfigReader.getProperty("db.url", "jdbc:mysql://localhost:3306/test");
            String username = ConfigReader.getProperty("db.username", "root");
            String password = ConfigReader.getProperty("db.password", "");
            
            connection = DriverManager.getConnection(url, username, password);
            logger.info("Database connection established");
        }
        return connection;
    }
    
    public void closeConnection() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
                logger.info("Database connection closed");
            }
        } catch (Exception e) {
            logger.error("Error closing database connection", e);
        }
    }
}