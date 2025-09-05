package com.companyname.omnitest.api.tests;

import com.companyname.omnitest.api.core.ApiClient;
import com.companyname.omnitest.api.core.ResponseValidator;
import com.companyname.omnitest.base.BaseTest;
import com.companyname.omnitest.data.DataProviderClass;
import com.companyname.omnitest.models.TestData;
import io.restassured.response.Response;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.testng.Assert;
import org.testng.annotations.Test;

/**
 * Example API Test Class demonstrating RestAssured usage
 */
public class UserApiTests extends BaseTest {
    
    private static final Logger logger = LogManager.getLogger(UserApiTests.class);
    
    @Test(dataProvider = "apiTestData", dataProviderClass = DataProviderClass.class,
          description = "Test user creation via API")
    public void testCreateUser(TestData testData) {
        logger.info("Starting API test for user creation with test case: {}", testData.getTestCaseId());
        
        try {
            // Get test data
            String firstName = testData.getInput("firstname", "John");
            String lastName = testData.getInput("lastname", "Doe");
            String email = testData.getInput("email", "john.doe@example.com");
            String phone = testData.getInput("phone", "1234567890");
            
            // Get expected data
            String expectedStatus = testData.getExpected("expectedstatus", "201");
            String expectedMessage = testData.getExpected("expectedmessage", "User created successfully");
            
            // Get config data
            String endpoint = testData.getConfig("apiendpoint", "/api/users");
            
            // Create request payload
            String requestBody = String.format(
                "{ \"firstName\": \"%s\", \"lastName\": \"%s\", \"email\": \"%s\", \"phone\": \"%s\" }",
                firstName, lastName, email, phone
            );
            
            logger.info("Sending POST request to {} with payload: {}", endpoint, requestBody);
            
            // Send API request
            Response response = apiClient.post(endpoint, requestBody);
            
            // Log response details
            logger.info("Response Status: {}", response.getStatusCode());
            logger.info("Response Body: {}", response.getBody().asString());
            
            // Validate response
            int expectedStatusCode = Integer.parseInt(expectedStatus);
            boolean statusValid = ResponseValidator.validateStatusCode(response, expectedStatusCode);
            Assert.assertTrue(statusValid, "Status code validation failed");
            
            // Validate response format
            boolean jsonValid = ResponseValidator.validateJsonFormat(response);
            Assert.assertTrue(jsonValid, "Response is not valid JSON");
            
            // Validate response time (within 5 seconds)
            boolean responseTimeValid = ResponseValidator.validateResponseTime(response, 5000);
            Assert.assertTrue(responseTimeValid, "Response time exceeded acceptable limit");
            
            // Validate specific fields if status is success
            if (expectedStatusCode < 300) {
                boolean messageExists = ResponseValidator.validateFieldExists(response, "message");
                Assert.assertTrue(messageExists, "Response message field does not exist");
                
                if (messageExists) {
                    boolean messageValid = ResponseValidator.validateFieldValue(response, "message", expectedMessage);
                    Assert.assertTrue(messageValid, "Response message does not match expected value");
                }
            }
            
            logger.info("API test for user creation completed successfully");
            
        } catch (Exception e) {
            logger.error("API test for user creation failed: {}", e.getMessage(), e);
            Assert.fail("API test failed due to exception: " + e.getMessage());
        }
    }
    
    @Test(description = "Test user retrieval via API")
    public void testGetUser() {
        logger.info("Starting API test for user retrieval");
        
        try {
            String endpoint = "/api/users/1";
            
            logger.info("Sending GET request to {}", endpoint);
            
            // Send API request
            Response response = apiClient.get(endpoint);
            
            // Log response details
            logger.info("Response Status: {}", response.getStatusCode());
            logger.info("Response Body: {}", response.getBody().asString());
            
            // Validate response
            boolean statusValid = ResponseValidator.validateStatusCode(response, 200);
            Assert.assertTrue(statusValid, "Status code validation failed");
            
            // Validate response format
            boolean jsonValid = ResponseValidator.validateJsonFormat(response);
            Assert.assertTrue(jsonValid, "Response is not valid JSON");
            
            // Validate content type
            boolean contentTypeValid = ResponseValidator.validateContentType(response, "application/json");
            Assert.assertTrue(contentTypeValid, "Content type validation failed");
            
            // Validate user fields exist
            boolean idExists = ResponseValidator.validateFieldExists(response, "id");
            boolean emailExists = ResponseValidator.validateFieldExists(response, "email");
            
            Assert.assertTrue(idExists, "User ID field does not exist in response");
            Assert.assertTrue(emailExists, "User email field does not exist in response");
            
            logger.info("API test for user retrieval completed successfully");
            
        } catch (Exception e) {
            logger.error("API test for user retrieval failed: {}", e.getMessage(), e);
            Assert.fail("API test failed due to exception: " + e.getMessage());
        }
    }
    
    @Test(description = "Test API error handling")
    public void testApiErrorHandling() {
        logger.info("Starting API test for error handling");
        
        try {
            String endpoint = "/api/users/999999"; // Non-existent user
            
            logger.info("Sending GET request to {} (expecting 404)", endpoint);
            
            // Send API request
            Response response = apiClient.get(endpoint);
            
            // Log response details
            logger.info("Response Status: {}", response.getStatusCode());
            logger.info("Response Body: {}", response.getBody().asString());
            
            // Validate error response
            boolean statusValid = ResponseValidator.validateStatusCode(response, 404);
            Assert.assertTrue(statusValid, "Expected 404 status code for non-existent user");
            
            logger.info("API test for error handling completed successfully");
            
        } catch (Exception e) {
            logger.error("API test for error handling failed: {}", e.getMessage(), e);
            Assert.fail("API test failed due to exception: " + e.getMessage());
        }
    }
}