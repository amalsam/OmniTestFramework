package com.companyname.omnitest.data;

import com.companyname.omnitest.models.TestData;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.testng.annotations.DataProvider;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Contains TestNG DataProvider methods
 * Uses GlobalTestDataRegistry to fetch data for the specific test method being executed
 */
public class DataProviderClass {
    
    private static final Logger logger = LogManager.getLogger(DataProviderClass.class);
    
    /**
     * Generic data provider that fetches test data based on test class and method name
     * @param method The test method for which data is being provided
     * @return Array of TestData objects
     */
    @DataProvider(name = "testData", parallel = true)
    public static Object[][] getTestData(Method method) {
        return getTestDataForClass(method.getDeclaringClass().getSimpleName(), method.getName());
    }
    
    /**
     * Data provider that fetches test data for a specific file name
     * @param method The test method for which data is being provided
     * @return Array of TestData objects
     */
    @DataProvider(name = "testDataByFileName")
    public static Object[][] getTestDataByFileName(Method method) {
        String className = method.getDeclaringClass().getSimpleName();
        return getTestDataForClass(className, method.getName());
    }
    
    /**
     * Data provider for login test scenarios
     * @return Array of TestData objects for login tests
     */
    @DataProvider(name = "loginTestData")
    public static Object[][] getLoginTestData() {
        return getTestDataForClass("LoginTest", null);
    }
    
    /**
     * Data provider for API test scenarios
     * @return Array of TestData objects for API tests
     */
    @DataProvider(name = "apiTestData")
    public static Object[][] getApiTestData() {
        return getTestDataForClass("ApiTest", null);
    }
    
    /**
     * Gets test data for a specific class and optionally filters by method name
     * @param className Name of the test class
     * @param methodName Name of the test method (optional)
     * @return Array of TestData objects
     */
    private static Object[][] getTestDataForClass(String className, String methodName) {
        logger.info("Fetching test data for class: {}, method: {}", className, methodName);
        
        try {
            GlobalTestDataRegistry registry = GlobalTestDataRegistry.getInstance();
            
            // Try to get data using class name as file name
            String fileName = className;
            
            // If no data found, try without "Test" suffix
            if (!registry.hasDataForFile(fileName) && className.endsWith("Test")) {
                fileName = className.substring(0, className.length() - 4);
            }
            
            if (!registry.hasDataForFile(fileName)) {
                logger.warn("No test data file found for class: {}. Checked files: {}, {}", 
                           className, className, fileName);
                return new Object[0][0]; // Return empty array
            }
            
            Set<String> testCaseIds = registry.getTestCaseIds(fileName);
            List<TestData> testDataList = new ArrayList<>();
            
            for (String testCaseId : testCaseIds) {
                Map<String, String> testCaseData = registry.getTestCaseData(fileName, testCaseId);
                
                // If method name is specified, filter test cases
                if (methodName != null && !isTestCaseForMethod(testCaseData, methodName)) {
                    continue;
                }
                
                TestData testData = new TestData(testCaseId, testCaseData);
                testDataList.add(testData);
                
                logger.debug("Added test case '{}' for method '{}'", testCaseId, methodName);
            }
            
            if (testDataList.isEmpty()) {
                logger.warn("No test data found for class: {}, method: {}", className, methodName);
                return new Object[0][0];
            }
            
            // Convert to Object[][] format required by TestNG
            Object[][] dataArray = new Object[testDataList.size()][1];
            for (int i = 0; i < testDataList.size(); i++) {
                dataArray[i][0] = testDataList.get(i);
            }
            
            logger.info("Retrieved {} test data sets for class: {}, method: {}", 
                       testDataList.size(), className, methodName);
            
            return dataArray;
            
        } catch (Exception e) {
            logger.error("Error fetching test data for class: {}, method: {}", className, methodName, e);
            return new Object[0][0];
        }
    }
    
    /**
     * Checks if a test case is intended for a specific test method
     * @param testCaseData The test case data map
     * @param methodName The test method name
     * @return true if the test case is for the method, false otherwise
     */
    private static boolean isTestCaseForMethod(Map<String, String> testCaseData, String methodName) {
        // Check if test case has method-specific data
        String testMethod = testCaseData.get("testmethod");
        if (testMethod != null) {
            return testMethod.equalsIgnoreCase(methodName);
        }
        
        // Check if test case has method name in the test case ID
        String testCaseId = testCaseData.get("testcaseid");
        if (testCaseId != null) {
            return testCaseId.toLowerCase().contains(methodName.toLowerCase());
        }
        
        // If no specific method binding, include the test case
        return true;
    }
    
    /**
     * Data provider that returns single test data set for debugging
     * @return Array with single TestData object
     */
    @DataProvider(name = "singleTestData")
    public static Object[][] getSingleTestData() {
        TestData testData = new TestData("DEBUG_TC001", Map.of(
            "username", "testuser",
            "password", "testpass123",
            "expected_title", "Dashboard"
        ));
        
        return new Object[][]{{testData}};
    }
    
    /**
     * Gets test data for a specific test case ID
     * @param fileName Name of the Excel file
     * @param testCaseId Specific test case ID
     * @return TestData object or null if not found
     */
    public static TestData getTestDataById(String fileName, String testCaseId) {
        logger.info("Fetching specific test data for file: {}, test case: {}", fileName, testCaseId);
        
        try {
            GlobalTestDataRegistry registry = GlobalTestDataRegistry.getInstance();
            Map<String, String> testCaseData = registry.getTestCaseData(fileName, testCaseId);
            
            if (testCaseData.isEmpty()) {
                logger.warn("No test data found for test case '{}' in file '{}'", testCaseId, fileName);
                return null;
            }
            
            return new TestData(testCaseId, testCaseData);
            
        } catch (Exception e) {
            logger.error("Error fetching test data for test case '{}' in file '{}'", testCaseId, fileName, e);
            return null;
        }
    }
    
    /**
     * Gets all test data for a specific file
     * @param fileName Name of the Excel file
     * @return Array of TestData objects
     */
    public static TestData[] getAllTestDataForFile(String fileName) {
        logger.info("Fetching all test data for file: {}", fileName);
        
        try {
            GlobalTestDataRegistry registry = GlobalTestDataRegistry.getInstance();
            Set<String> testCaseIds = registry.getTestCaseIds(fileName);
            
            List<TestData> testDataList = new ArrayList<>();
            for (String testCaseId : testCaseIds) {
                Map<String, String> testCaseData = registry.getTestCaseData(fileName, testCaseId);
                testDataList.add(new TestData(testCaseId, testCaseData));
            }
            
            return testDataList.toArray(new TestData[0]);
            
        } catch (Exception e) {
            logger.error("Error fetching all test data for file: {}", fileName, e);
            return new TestData[0];
        }
    }
}