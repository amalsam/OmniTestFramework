package com.companyname.omnitest.api.core;

import io.restassured.response.Response;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.hamcrest.Matchers;

/**
 * Helper methods for validating API responses
 */
public class ResponseValidator {
    
    private static final Logger logger = LogManager.getLogger(ResponseValidator.class);
    
    /**
     * Validates the status code of a response
     * @param response The API response
     * @param expectedStatusCode Expected HTTP status code
     * @return true if status code matches, false otherwise
     */
    public static boolean validateStatusCode(Response response, int expectedStatusCode) {
        int actualStatusCode = response.getStatusCode();
        boolean isValid = actualStatusCode == expectedStatusCode;
        
        if (isValid) {
            logger.info("Status code validation passed. Expected: {}, Actual: {}", expectedStatusCode, actualStatusCode);
        } else {
            logger.error("Status code validation failed. Expected: {}, Actual: {}", expectedStatusCode, actualStatusCode);
        }
        
        return isValid;
    }
    
    /**
     * Validates that response contains a specific field
     * @param response The API response
     * @param fieldPath JsonPath expression for the field
     * @return true if field exists, false otherwise
     */
    public static boolean validateFieldExists(Response response, String fieldPath) {
        try {
            Object fieldValue = response.jsonPath().get(fieldPath);
            boolean exists = fieldValue != null;
            
            if (exists) {
                logger.info("Field validation passed. Field '{}' exists with value: {}", fieldPath, fieldValue);
            } else {
                logger.error("Field validation failed. Field '{}' does not exist", fieldPath);
            }
            
            return exists;
        } catch (Exception e) {
            logger.error("Error validating field '{}': {}", fieldPath, e.getMessage());
            return false;
        }
    }
    
    /**
     * Validates that response field has expected value
     * @param response The API response
     * @param fieldPath JsonPath expression for the field
     * @param expectedValue Expected value
     * @return true if values match, false otherwise
     */
    public static boolean validateFieldValue(Response response, String fieldPath, Object expectedValue) {
        try {
            Object actualValue = response.jsonPath().get(fieldPath);
            boolean isValid = expectedValue.equals(actualValue);
            
            if (isValid) {
                logger.info("Field value validation passed. Field '{}' has expected value: {}", fieldPath, expectedValue);
            } else {
                logger.error("Field value validation failed. Field '{}' - Expected: {}, Actual: {}", 
                           fieldPath, expectedValue, actualValue);
            }
            
            return isValid;
        } catch (Exception e) {
            logger.error("Error validating field value for '{}': {}", fieldPath, e.getMessage());
            return false;
        }
    }
    
    /**
     * Validates response time is within acceptable limit
     * @param response The API response
     * @param maxResponseTimeMs Maximum acceptable response time in milliseconds
     * @return true if response time is acceptable, false otherwise
     */
    public static boolean validateResponseTime(Response response, long maxResponseTimeMs) {
        long actualResponseTime = response.getTime();
        boolean isValid = actualResponseTime <= maxResponseTimeMs;
        
        if (isValid) {
            logger.info("Response time validation passed. Actual: {}ms, Max allowed: {}ms", 
                       actualResponseTime, maxResponseTimeMs);
        } else {
            logger.error("Response time validation failed. Actual: {}ms, Max allowed: {}ms", 
                        actualResponseTime, maxResponseTimeMs);
        }
        
        return isValid;
    }
    
    /**
     * Validates that response is valid JSON
     * @param response The API response
     * @return true if response is valid JSON, false otherwise
     */
    public static boolean validateJsonFormat(Response response) {
        try {
            response.jsonPath().get();
            logger.info("JSON format validation passed");
            return true;
        } catch (Exception e) {
            logger.error("JSON format validation failed: {}", e.getMessage());
            return false;
        }
    }
    
    /**
     * Validates content type header
     * @param response The API response
     * @param expectedContentType Expected content type
     * @return true if content type matches, false otherwise
     */
    public static boolean validateContentType(Response response, String expectedContentType) {
        String actualContentType = response.getContentType();
        boolean isValid = actualContentType != null && actualContentType.contains(expectedContentType);
        
        if (isValid) {
            logger.info("Content type validation passed. Expected: {}, Actual: {}", expectedContentType, actualContentType);
        } else {
            logger.error("Content type validation failed. Expected: {}, Actual: {}", expectedContentType, actualContentType);
        }
        
        return isValid;
    }
}