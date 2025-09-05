package com.companyname.omnitest.utils;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.security.SecureRandom;
import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Date;
import java.util.Random;

/**
 * Generic helper methods for common utilities
 */
public class CommonUtilities {
    
    private static final Logger logger = LogManager.getLogger(CommonUtilities.class);
    private static final String CHARACTERS = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789";
    private static final String NUMBERS = "0123456789";
    private static final SecureRandom random = new SecureRandom();
    
    /**
     * Generates a random string of specified length
     * @param length Length of the string to generate
     * @return Random string
     */
    public static String generateRandomString(int length) {
        if (length <= 0) {
            return "";
        }
        
        StringBuilder sb = new StringBuilder(length);
        for (int i = 0; i < length; i++) {
            sb.append(CHARACTERS.charAt(random.nextInt(CHARACTERS.length())));
        }
        return sb.toString();
    }
    
    /**
     * Generates a random alphanumeric string with prefix
     * @param prefix Prefix for the string
     * @param length Length of random part
     * @return Prefixed random string
     */
    public static String generateRandomStringWithPrefix(String prefix, int length) {
        return prefix + generateRandomString(length);
    }
    
    /**
     * Generates a random number string of specified length
     * @param length Length of the number string
     * @return Random number string
     */
    public static String generateRandomNumber(int length) {
        if (length <= 0) {
            return "";
        }
        
        StringBuilder sb = new StringBuilder(length);
        for (int i = 0; i < length; i++) {
            sb.append(NUMBERS.charAt(random.nextInt(NUMBERS.length())));
        }
        return sb.toString();
    }
    
    /**
     * Generates a random integer between min and max (inclusive)
     * @param min Minimum value
     * @param max Maximum value
     * @return Random integer
     */
    public static int generateRandomInt(int min, int max) {
        if (min > max) {
            throw new IllegalArgumentException("Min value cannot be greater than max value");
        }
        return random.nextInt(max - min + 1) + min;
    }
    
    /**
     * Generates a random email address
     * @return Random email address
     */
    public static String generateRandomEmail() {
        String username = generateRandomString(8).toLowerCase();
        String domain = generateRandomString(5).toLowerCase();
        return username + "@" + domain + ".com";
    }
    
    /**
     * Generates a random email with custom domain
     * @param domain Email domain
     * @return Random email with specified domain
     */
    public static String generateRandomEmailWithDomain(String domain) {
        String username = generateRandomString(8).toLowerCase();
        return username + "@" + domain;
    }
    
    /**
     * Gets current timestamp in specified format
     * @param format Date format pattern
     * @return Formatted timestamp
     */
    public static String getCurrentTimestamp(String format) {
        try {
            SimpleDateFormat sdf = new SimpleDateFormat(format);
            return sdf.format(new Date());
        } catch (Exception e) {
            logger.error("Error formatting timestamp with pattern: {}", format, e);
            return String.valueOf(System.currentTimeMillis());
        }
    }
    
    /**
     * Gets current timestamp in default format (yyyy-MM-dd HH:mm:ss)
     * @return Formatted timestamp
     */
    public static String getCurrentTimestamp() {
        return LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
    }
    
    /**
     * Pauses execution for specified milliseconds
     * @param milliseconds Time to wait in milliseconds
     */
    public static void waitFor(long milliseconds) {
        try {
            Thread.sleep(milliseconds);
        } catch (InterruptedException e) {
            logger.warn("Thread sleep interrupted", e);
            Thread.currentThread().interrupt();
        }
    }
    
    /**
     * Pauses execution for specified seconds
     * @param seconds Time to wait in seconds
     */
    public static void waitForSeconds(int seconds) {
        waitFor(seconds * 1000L);
    }
    
    /**
     * Checks if string is null or empty
     * @param str String to check
     * @return true if null or empty, false otherwise
     */
    public static boolean isNullOrEmpty(String str) {
        return str == null || str.trim().isEmpty();
    }
    
    /**
     * Checks if string is not null and not empty
     * @param str String to check
     * @return true if not null and not empty, false otherwise
     */
    public static boolean isNotNullOrEmpty(String str) {
        return !isNullOrEmpty(str);
    }
    
    /**
     * Capitalizes first letter of each word
     * @param str Input string
     * @return String with capitalized words
     */
    public static String capitalizeWords(String str) {
        if (isNullOrEmpty(str)) {
            return str;
        }
        
        String[] words = str.split("\\s+");
        StringBuilder result = new StringBuilder();
        
        for (int i = 0; i < words.length; i++) {
            if (i > 0) {
                result.append(" ");
            }
            
            String word = words[i];
            if (word.length() > 0) {
                result.append(Character.toUpperCase(word.charAt(0)));
                if (word.length() > 1) {
                    result.append(word.substring(1).toLowerCase());
                }
            }
        }
        
        return result.toString();
    }
    
    /**
     * Removes all non-numeric characters from string
     * @param str Input string
     * @return String with only numeric characters
     */
    public static String extractNumbers(String str) {
        if (isNullOrEmpty(str)) {
            return "";
        }
        return str.replaceAll("[^0-9]", "");
    }
    
    /**
     * Removes all non-alphabetic characters from string
     * @param str Input string
     * @return String with only alphabetic characters
     */
    public static String extractLetters(String str) {
        if (isNullOrEmpty(str)) {
            return "";
        }
        return str.replaceAll("[^a-zA-Z]", "");
    }
    
    /**
     * Truncates string to specified length with ellipsis
     * @param str Input string
     * @param maxLength Maximum length
     * @return Truncated string
     */
    public static String truncateWithEllipsis(String str, int maxLength) {
        if (isNullOrEmpty(str) || str.length() <= maxLength) {
            return str;
        }
        
        if (maxLength <= 3) {
            return str.substring(0, maxLength);
        }
        
        return str.substring(0, maxLength - 3) + "...";
    }
    
    /**
     * Generates a random boolean value
     * @return Random boolean
     */
    public static boolean randomBoolean() {
        return random.nextBoolean();
    }
    
    /**
     * Converts string to slug format (lowercase, spaces to hyphens)
     * @param str Input string
     * @return Slug format string
     */
    public static String toSlug(String str) {
        if (isNullOrEmpty(str)) {
            return "";
        }
        
        return str.toLowerCase()
                .replaceAll("[^a-z0-9\\s-]", "")
                .replaceAll("\\s+", "-")
                .replaceAll("-+", "-")
                .replaceAll("^-|-$", "");
    }
    
    /**
     * Retries an operation with specified attempts and delay
     * @param operation Operation to retry
     * @param maxAttempts Maximum number of attempts
     * @param delayMillis Delay between attempts in milliseconds
     * @return true if operation succeeded, false otherwise
     */
    public static boolean retryOperation(Runnable operation, int maxAttempts, long delayMillis) {
        for (int attempt = 1; attempt <= maxAttempts; attempt++) {
            try {
                operation.run();
                return true;
            } catch (Exception e) {
                logger.warn("Operation failed on attempt {} of {}: {}", attempt, maxAttempts, e.getMessage());
                
                if (attempt < maxAttempts) {
                    waitFor(delayMillis);
                }
            }
        }
        return false;
    }
    
    /**
     * Masks sensitive data in string (shows only first and last 2 characters)
     * @param sensitiveData Sensitive data to mask
     * @return Masked string
     */
    public static String maskSensitiveData(String sensitiveData) {
        if (isNullOrEmpty(sensitiveData) || sensitiveData.length() <= 4) {
            return "****";
        }
        
        String start = sensitiveData.substring(0, 2);
        String end = sensitiveData.substring(sensitiveData.length() - 2);
        String middle = "*".repeat(sensitiveData.length() - 4);
        
        return start + middle + end;
    }
}