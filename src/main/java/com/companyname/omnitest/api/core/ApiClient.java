package com.companyname.omnitest.api.core;

import com.companyname.omnitest.utils.ConfigReader;
import io.restassured.RestAssured;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.Map;

/**
 * Sets up base URI, headers, auth for RestAssured API testing
 */
public class ApiClient {
    
    private static final Logger logger = LogManager.getLogger(ApiClient.class);
    private RequestSpecification requestSpec;
    private String baseUri;
    
    public ApiClient() {
        setupBaseConfiguration();
    }
    
    private void setupBaseConfiguration() {
        baseUri = ConfigReader.getProperty("api.base.url", "https://jsonplaceholder.typicode.com");
        RestAssured.baseURI = baseUri;
        
        // Set default timeout
        int timeout = Integer.parseInt(ConfigReader.getProperty("api.timeout", "30"));
        
        requestSpec = RestAssured.given()
            .header("Content-Type", "application/json")
            .header("Accept", "application/json")
            .relaxedHTTPSValidation(); // For demo APIs
        
        logger.info("API Client initialized with base URI: {}", baseUri);
    }
    
    /**
     * Sends GET request to specified endpoint
     * @param endpoint API endpoint
     * @return Response object
     */
    public Response get(String endpoint) {
        logger.info("GET request to: {}{}", baseUri, endpoint);
        Response response = requestSpec.get(endpoint);
        logResponse(response, "GET", endpoint);
        return response;
    }
    
    /**
     * Sends POST request with body to specified endpoint
     * @param endpoint API endpoint
     * @param body Request body
     * @return Response object
     */
    public Response post(String endpoint, Object body) {
        logger.info("POST request to: {}{}", baseUri, endpoint);
        Response response = requestSpec.body(body).post(endpoint);
        logResponse(response, "POST", endpoint);
        return response;
    }
    
    /**
     * Sends PUT request with body to specified endpoint
     * @param endpoint API endpoint
     * @param body Request body
     * @return Response object
     */
    public Response put(String endpoint, Object body) {
        logger.info("PUT request to: {}{}", baseUri, endpoint);
        Response response = requestSpec.body(body).put(endpoint);
        logResponse(response, "PUT", endpoint);
        return response;
    }
    
    /**
     * Sends DELETE request to specified endpoint
     * @param endpoint API endpoint
     * @return Response object
     */
    public Response delete(String endpoint) {
        logger.info("DELETE request to: {}{}", baseUri, endpoint);
        Response response = requestSpec.delete(endpoint);
        logResponse(response, "DELETE", endpoint);
        return response;
    }
    
    /**
     * Sends PATCH request with body to specified endpoint
     * @param endpoint API endpoint
     * @param body Request body
     * @return Response object
     */
    public Response patch(String endpoint, Object body) {
        logger.info("PATCH request to: {}{}", baseUri, endpoint);
        Response response = requestSpec.body(body).patch(endpoint);
        logResponse(response, "PATCH", endpoint);
        return response;
    }
    
    /**
     * Adds custom headers to the request
     * @param headers Map of header name-value pairs
     * @return Updated ApiClient instance for method chaining
     */
    public ApiClient withHeaders(Map<String, String> headers) {
        requestSpec = requestSpec.headers(headers);
        logger.info("Added custom headers: {}", headers);
        return this;
    }
    
    /**
     * Adds authorization header
     * @param token Authorization token
     * @return Updated ApiClient instance for method chaining
     */
    public ApiClient withAuth(String token) {
        requestSpec = requestSpec.header("Authorization", "Bearer " + token);
        logger.info("Added authorization header");
        return this;
    }
    
    /**
     * Adds query parameters to the request
     * @param params Map of parameter name-value pairs
     * @return Updated ApiClient instance for method chaining
     */
    public ApiClient withQueryParams(Map<String, Object> params) {
        requestSpec = requestSpec.queryParams(params);
        logger.info("Added query parameters: {}", params);
        return this;
    }
    
    /**
     * Logs response details for debugging
     * @param response API response
     * @param method HTTP method
     * @param endpoint API endpoint
     */
    private void logResponse(Response response, String method, String endpoint) {
        logger.info("{} {} - Status: {}, Time: {}ms", 
                   method, endpoint, response.getStatusCode(), response.getTime());
        logger.debug("Response body: {}", response.getBody().asString());
    }
    
    /**
     * Gets the base URI
     * @return Base URI string
     */
    public String getBaseUri() {
        return baseUri;
    }
    
    /**
     * Resets the request specification to default configuration
     */
    public void resetRequestSpec() {
        setupBaseConfiguration();
        logger.info("Request specification reset to default configuration");
    }
}