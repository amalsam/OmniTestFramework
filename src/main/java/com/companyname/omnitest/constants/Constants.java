package com.companyname.omnitest.constants;

/**
 * Stores static final constants used throughout the framework
 */
public class Constants {
    
    // Timeout Constants
    public static final int DEFAULT_IMPLICIT_WAIT = 10;
    public static final int DEFAULT_EXPLICIT_WAIT = 20;
    public static final int DEFAULT_PAGE_LOAD_TIMEOUT = 30;
    public static final int DEFAULT_API_TIMEOUT = 30;
    
    // File Paths
    public static final String CONFIG_FILE_PATH = "src/test/resources/config/config.properties";
    public static final String TEST_DATA_DIRECTORY = "src/test/resources/testdata/";
    public static final String DRIVERS_DIRECTORY = "src/test/resources/drivers/";
    public static final String SCREENSHOTS_DIRECTORY = "test-output/screenshots/";
    public static final String REPORTS_DIRECTORY = "test-output/html-report/";
    public static final String ALLURE_RESULTS_DIRECTORY = "test-output/allure-results/";
    
    // Browser Constants
    public static final String CHROME = "chrome";
    public static final String FIREFOX = "firefox";
    public static final String EDGE = "edge";
    public static final String SAFARI = "safari";
    
    // Test Data Sheet Names
    public static final String TESTCASE_LIST_SHEET = "TestCaseList";
    public static final String INPUT_DATA_SHEET = "InputData";
    public static final String EXPECTED_DATA_SHEET = "ExpectedData";
    public static final String CONFIG_DATA_SHEET = "ConfigData";
    
    // Database Constants
    public static final String MYSQL_DRIVER = "com.mysql.cj.jdbc.Driver";
    public static final String POSTGRESQL_DRIVER = "org.postgresql.Driver";
    public static final String DEFAULT_DB_CONNECTION_TIMEOUT = "30";
    
    // API Constants
    public static final String CONTENT_TYPE_JSON = "application/json";
    public static final String CONTENT_TYPE_XML = "application/xml";
    public static final String CONTENT_TYPE_FORM = "application/x-www-form-urlencoded";
    
    // HTTP Status Codes
    public static final int HTTP_OK = 200;
    public static final int HTTP_CREATED = 201;
    public static final int HTTP_NO_CONTENT = 204;
    public static final int HTTP_BAD_REQUEST = 400;
    public static final int HTTP_UNAUTHORIZED = 401;
    public static final int HTTP_FORBIDDEN = 403;
    public static final int HTTP_NOT_FOUND = 404;
    public static final int HTTP_INTERNAL_SERVER_ERROR = 500;
    
    // Extent Report Constants
    public static final String EXTENT_REPORT_NAME = "OmniTest Automation Report";
    public static final String EXTENT_REPORT_TITLE = "Test Execution Report";
    public static final String EXTENT_REPORT_FILENAME = "ExtentReport.html";
    
    // Screenshot Constants
    public static final String SCREENSHOT_FORMAT = "png";
    public static final String SCREENSHOT_PREFIX = "screenshot_";
    
    // Environment Constants
    public static final String ENV_DEV = "dev";
    public static final String ENV_STAGING = "staging";
    public static final String ENV_PROD = "prod";
    
    // Test Categories
    public static final String SMOKE_TEST = "smoke";
    public static final String REGRESSION_TEST = "regression";
    public static final String API_TEST = "api";
    public static final String UI_TEST = "ui";
    public static final String DATABASE_TEST = "database";
    
    // Common Test Data Keys
    public static final String USERNAME = "username";
    public static final String PASSWORD = "password";
    public static final String EMAIL = "email";
    public static final String FIRST_NAME = "firstname";
    public static final String LAST_NAME = "lastname";
    public static final String PHONE = "phone";
    
    // Error Messages
    public static final String ELEMENT_NOT_FOUND = "Element not found: ";
    public static final String PAGE_NOT_LOADED = "Page not loaded properly: ";
    public static final String API_REQUEST_FAILED = "API request failed: ";
    public static final String DATABASE_CONNECTION_FAILED = "Database connection failed: ";
    public static final String FILE_NOT_FOUND = "File not found: ";
    public static final String INVALID_TEST_DATA = "Invalid test data: ";
    
    // Success Messages
    public static final String TEST_PASSED = "Test executed successfully";
    public static final String API_REQUEST_SUCCESS = "API request completed successfully";
    public static final String DATABASE_OPERATION_SUCCESS = "Database operation completed successfully";
    
    // Date Format Constants
    public static final String DATE_FORMAT_DEFAULT = "yyyy-MM-dd";
    public static final String DATE_TIME_FORMAT_DEFAULT = "yyyy-MM-dd HH:mm:ss";
    public static final String TIMESTAMP_FORMAT = "yyyyMMdd_HHmmss";
    
    // Retry Constants
    public static final int DEFAULT_RETRY_COUNT = 2;
    public static final int DEFAULT_RETRY_INTERVAL = 1000; // milliseconds
    
    // Private constructor to prevent instantiation
    private Constants() {
        throw new IllegalStateException("Constants class should not be instantiated");
    }
}