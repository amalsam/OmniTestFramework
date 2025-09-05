package com.companyname.omnitest.tests.api;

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
 * Example API Test Class demonstrating API testing with JSONPlaceholder
 */
public class ProductApiTest extends ApiOnlyBaseTest {
    
    private static final Logger logger = LogManager.getLogger(ProductApiTest.class);
    
    @Test(description = "Test fetching all posts from JSONPlaceholder API")
    public void testGetAllPosts() {
        logger.info("Starting API test for fetching all posts");
        
        try {
            String endpoint = "/posts";
            
            logger.info("Sending GET request to {}", endpoint);
            
            // Send API request
            Response response = apiClient.get(endpoint);
            
            // Validate response
            boolean statusValid = ResponseValidator.validateStatusCode(response, 200);
            Assert.assertTrue(statusValid, "Status code validation failed");
            
            // Validate response format
            boolean jsonValid = ResponseValidator.validateJsonFormat(response);
            Assert.assertTrue(jsonValid, "Response is not valid JSON");
            
            // Validate content type
            boolean contentTypeValid = ResponseValidator.validateContentType(response, "application/json");
            Assert.assertTrue(contentTypeValid, "Content type validation failed");
            
            // Validate response time (within 5 seconds)
            boolean responseTimeValid = ResponseValidator.validateResponseTime(response, 5000);
            Assert.assertTrue(responseTimeValid, "Response time exceeded acceptable limit");
            
            // Validate response is an array and has data
            Object postsArray = response.jsonPath().get();
            Assert.assertTrue(postsArray instanceof java.util.List, "Response should be an array");
            
            java.util.List<?> posts = (java.util.List<?>) postsArray;
            Assert.assertTrue(posts.size() > 0, "Posts array should not be empty");
            
            logger.info("API test for fetching all posts completed successfully. Found {} posts", posts.size());
            
        } catch (Exception e) {
            logger.error("API test for fetching all posts failed: {}", e.getMessage(), e);
            Assert.fail("API test failed due to exception: " + e.getMessage());
        }
    }
    
    @Test(description = "Test fetching a specific post by ID")
    public void testGetPostById() {
        logger.info("Starting API test for fetching post by ID");
        
        try {
            String endpoint = "/posts/1";
            
            logger.info("Sending GET request to {}", endpoint);
            
            // Send API request
            Response response = apiClient.get(endpoint);
            
            // Validate response
            boolean statusValid = ResponseValidator.validateStatusCode(response, 200);
            Assert.assertTrue(statusValid, "Status code validation failed");
            
            // Validate response format
            boolean jsonValid = ResponseValidator.validateJsonFormat(response);
            Assert.assertTrue(jsonValid, "Response is not valid JSON");
            
            // Validate required fields exist
            boolean idExists = ResponseValidator.validateFieldExists(response, "id");
            boolean titleExists = ResponseValidator.validateFieldExists(response, "title");
            boolean bodyExists = ResponseValidator.validateFieldExists(response, "body");
            boolean userIdExists = ResponseValidator.validateFieldExists(response, "userId");
            
            Assert.assertTrue(idExists, "Post ID field does not exist in response");
            Assert.assertTrue(titleExists, "Post title field does not exist in response");
            Assert.assertTrue(bodyExists, "Post body field does not exist in response");
            Assert.assertTrue(userIdExists, "Post userId field does not exist in response");
            
            // Validate specific field values
            boolean idValid = ResponseValidator.validateFieldValue(response, "id", 1);
            Assert.assertTrue(idValid, "Post ID should be 1");
            
            logger.info("API test for fetching post by ID completed successfully");
            
        } catch (Exception e) {
            logger.error("API test for fetching post by ID failed: {}", e.getMessage(), e);
            Assert.fail("API test failed due to exception: " + e.getMessage());
        }
    }
    
    @Test(description = "Test creating a new post")
    public void testCreatePost() {
        logger.info("Starting API test for creating a new post");
        
        try {
            String endpoint = "/posts";
            
            // Create request payload
            String requestBody = "{\n" +
                "  \"title\": \"Test Post Title\",\n" +
                "  \"body\": \"This is a test post body created by OmniTest Framework\",\n" +
                "  \"userId\": 1\n" +
                "}";
            
            logger.info("Sending POST request to {} with payload: {}", endpoint, requestBody);
            
            // Send API request
            Response response = apiClient.post(endpoint, requestBody);
            
            // Validate response (JSONPlaceholder returns 201 for successful creation)
            boolean statusValid = ResponseValidator.validateStatusCode(response, 201);
            Assert.assertTrue(statusValid, "Status code validation failed");
            
            // Validate response format
            boolean jsonValid = ResponseValidator.validateJsonFormat(response);
            Assert.assertTrue(jsonValid, "Response is not valid JSON");
            
            // Validate response contains the created post data
            boolean titleExists = ResponseValidator.validateFieldExists(response, "title");
            boolean bodyExists = ResponseValidator.validateFieldExists(response, "body");
            boolean userIdExists = ResponseValidator.validateFieldExists(response, "userId");
            boolean idExists = ResponseValidator.validateFieldExists(response, "id");
            
            Assert.assertTrue(titleExists, "Created post title field does not exist in response");
            Assert.assertTrue(bodyExists, "Created post body field does not exist in response");
            Assert.assertTrue(userIdExists, "Created post userId field does not exist in response");
            Assert.assertTrue(idExists, "Created post ID field does not exist in response");
            
            // Validate the created post has the correct data
            boolean titleValid = ResponseValidator.validateFieldValue(response, "title", "Test Post Title");
            boolean userIdValid = ResponseValidator.validateFieldValue(response, "userId", 1);
            
            Assert.assertTrue(titleValid, "Created post title does not match expected value");
            Assert.assertTrue(userIdValid, "Created post userId does not match expected value");
            
            logger.info("API test for creating a new post completed successfully");
            
        } catch (Exception e) {
            logger.error("API test for creating a new post failed: {}", e.getMessage(), e);
            Assert.fail("API test failed due to exception: " + e.getMessage());
        }
    }
    
    @Test(description = "Test API error handling - fetching non-existent post")
    public void testGetNonExistentPost() {
        logger.info("Starting API test for error handling - non-existent post");
        
        try {
            String endpoint = "/posts/999999"; // Non-existent post ID
            
            logger.info("Sending GET request to {} (expecting 404)", endpoint);
            
            // Send API request
            Response response = apiClient.get(endpoint);
            
            // JSONPlaceholder returns 404 for non-existent resources
            boolean statusValid = ResponseValidator.validateStatusCode(response, 404);
            Assert.assertTrue(statusValid, "Expected 404 status code for non-existent post");
            
            logger.info("API test for error handling completed successfully");
            
        } catch (Exception e) {
            logger.error("API test for error handling failed: {}", e.getMessage(), e);
            Assert.fail("API test failed due to exception: " + e.getMessage());
        }
    }
    
    @Test(description = "Test updating a post")
    public void testUpdatePost() {
        logger.info("Starting API test for updating a post");
        
        try {
            String endpoint = "/posts/1";
            
            // Create request payload for update
            String requestBody = "{\n" +
                "  \"id\": 1,\n" +
                "  \"title\": \"Updated Test Post Title\",\n" +
                "  \"body\": \"This post has been updated by OmniTest Framework\",\n" +
                "  \"userId\": 1\n" +
                "}";
            
            logger.info("Sending PUT request to {} with payload: {}", endpoint, requestBody);
            
            // Send API request
            Response response = apiClient.put(endpoint, requestBody);
            
            // Validate response
            boolean statusValid = ResponseValidator.validateStatusCode(response, 200);
            Assert.assertTrue(statusValid, "Status code validation failed");
            
            // Validate response format
            boolean jsonValid = ResponseValidator.validateJsonFormat(response);
            Assert.assertTrue(jsonValid, "Response is not valid JSON");
            
            // Validate the updated post has the correct data
            boolean titleValid = ResponseValidator.validateFieldValue(response, "title", "Updated Test Post Title");
            boolean idValid = ResponseValidator.validateFieldValue(response, "id", 1);
            
            Assert.assertTrue(titleValid, "Updated post title does not match expected value");
            Assert.assertTrue(idValid, "Updated post ID does not match expected value");
            
            logger.info("API test for updating a post completed successfully");
            
        } catch (Exception e) {
            logger.error("API test for updating a post failed: {}", e.getMessage(), e);
            Assert.fail("API test failed due to exception: " + e.getMessage());
        }
    }
}