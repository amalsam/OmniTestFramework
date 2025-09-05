package com.companyname.omnitest.db;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;

/**
 * Example utility class with user-specific SQL queries
 */
public class UserDbUtils {
    
    private static final Logger logger = LogManager.getLogger(UserDbUtils.class);
    private DbManager dbManager;
    
    public UserDbUtils(DbManager dbManager) {
        this.dbManager = dbManager;
    }
    
    /**
     * Gets user by ID from database
     * @param userId The user ID to search for
     * @return Map containing user data, or empty map if not found
     */
    public Map<String, String> getUserById(String userId) {
        Map<String, String> userData = new HashMap<>();
        String sql = "SELECT id, first_name, last_name, email, phone FROM users WHERE id = ?";
        
        logger.info("Fetching user data for ID: {}", userId);
        
        try (Connection connection = dbManager.getConnection();
             PreparedStatement stmt = connection.prepareStatement(sql)) {
            
            stmt.setString(1, userId);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    userData.put("id", rs.getString("id"));
                    userData.put("first_name", rs.getString("first_name"));
                    userData.put("last_name", rs.getString("last_name"));
                    userData.put("email", rs.getString("email"));
                    userData.put("phone", rs.getString("phone"));
                    
                    logger.info("User data retrieved successfully for ID: {}", userId);
                } else {
                    logger.warn("No user found with ID: {}", userId);
                }
            }
            
        } catch (Exception e) {
            logger.error("Error fetching user data for ID: {}", userId, e);
        }
        
        return userData;
    }
    
    /**
     * Checks if user exists in database
     * @param email The email to check
     * @return true if user exists, false otherwise
     */
    public boolean userExists(String email) {
        String sql = "SELECT COUNT(*) FROM users WHERE email = ?";
        
        logger.info("Checking if user exists with email: {}", email);
        
        try (Connection connection = dbManager.getConnection();
             PreparedStatement stmt = connection.prepareStatement(sql)) {
            
            stmt.setString(1, email);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    int count = rs.getInt(1);
                    boolean exists = count > 0;
                    
                    logger.info("User existence check for email '{}': {}", email, exists);
                    return exists;
                }
            }
            
        } catch (Exception e) {
            logger.error("Error checking user existence for email: {}", email, e);
        }
        
        return false;
    }
    
    /**
     * Creates a new user in database
     * @param firstName User's first name
     * @param lastName User's last name
     * @param email User's email
     * @param phone User's phone number
     * @return true if user created successfully, false otherwise
     */
    public boolean createUser(String firstName, String lastName, String email, String phone) {
        String sql = "INSERT INTO users (first_name, last_name, email, phone) VALUES (?, ?, ?, ?)";
        
        logger.info("Creating new user with email: {}", email);
        
        try (Connection connection = dbManager.getConnection();
             PreparedStatement stmt = connection.prepareStatement(sql)) {
            
            stmt.setString(1, firstName);
            stmt.setString(2, lastName);
            stmt.setString(3, email);
            stmt.setString(4, phone);
            
            int rowsAffected = stmt.executeUpdate();
            boolean success = rowsAffected > 0;
            
            if (success) {
                logger.info("User created successfully with email: {}", email);
            } else {
                logger.error("Failed to create user with email: {}", email);
            }
            
            return success;
            
        } catch (SQLException e) {
            logger.error("Error creating user with email: {}", email, e);
            return false;
        } catch (Exception e) {
            logger.error("Unexpected error creating user with email: {}", email, e);
            return false;
        }
    }
    
    /**
     * Updates user information in database
     * @param userId The user ID to update
     * @param firstName New first name
     * @param lastName New last name
     * @param phone New phone number
     * @return true if user updated successfully, false otherwise
     */
    public boolean updateUser(String userId, String firstName, String lastName, String phone) {
        String sql = "UPDATE users SET first_name = ?, last_name = ?, phone = ? WHERE id = ?";
        
        logger.info("Updating user with ID: {}", userId);
        
        try (Connection connection = dbManager.getConnection();
             PreparedStatement stmt = connection.prepareStatement(sql)) {
            
            stmt.setString(1, firstName);
            stmt.setString(2, lastName);
            stmt.setString(3, phone);
            stmt.setString(4, userId);
            
            int rowsAffected = stmt.executeUpdate();
            boolean success = rowsAffected > 0;
            
            if (success) {
                logger.info("User updated successfully with ID: {}", userId);
            } else {
                logger.warn("No user found to update with ID: {}", userId);
            }
            
            return success;
            
        } catch (SQLException e) {
            logger.error("Error updating user with ID: {}", userId, e);
            return false;
        } catch (Exception e) {
            logger.error("Unexpected error updating user with ID: {}", userId, e);
            return false;
        }
    }
    
    /**
     * Deletes user from database
     * @param userId The user ID to delete
     * @return true if user deleted successfully, false otherwise
     */
    public boolean deleteUser(String userId) {
        String sql = "DELETE FROM users WHERE id = ?";
        
        logger.info("Deleting user with ID: {}", userId);
        
        try (Connection connection = dbManager.getConnection();
             PreparedStatement stmt = connection.prepareStatement(sql)) {
            
            stmt.setString(1, userId);
            
            int rowsAffected = stmt.executeUpdate();
            boolean success = rowsAffected > 0;
            
            if (success) {
                logger.info("User deleted successfully with ID: {}", userId);
            } else {
                logger.warn("No user found to delete with ID: {}", userId);
            }
            
            return success;
            
        } catch (SQLException e) {
            logger.error("Error deleting user with ID: {}", userId, e);
            return false;
        } catch (Exception e) {
            logger.error("Unexpected error deleting user with ID: {}", userId, e);
            return false;
        }
    }
    
    /**
     * Gets total count of users in database
     * @return Number of users
     */
    public int getUserCount() {
        String sql = "SELECT COUNT(*) FROM users";
        
        logger.info("Getting total user count");
        
        try (Connection connection = dbManager.getConnection();
             PreparedStatement stmt = connection.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            
            if (rs.next()) {
                int count = rs.getInt(1);
                logger.info("Total user count: {}", count);
                return count;
            }
            
        } catch (Exception e) {
            logger.error("Error getting user count", e);
        }
        
        return 0;
    }
}