package com.companyname.omnitest.reporters;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
import com.aventstack.extentreports.reporter.configuration.Theme;
import com.companyname.omnitest.constants.Constants;
import com.companyname.omnitest.utils.ConfigReader;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.File;

/**
 * Manages the single instance of ExtentReports
 */
public class ExtentManager {
    
    private static final Logger logger = LogManager.getLogger(ExtentManager.class);
    private static ExtentReports extent;
    
    /**
     * Gets the ExtentReports instance (singleton)
     * @return ExtentReports instance
     */
    public static synchronized ExtentReports getInstance() {
        if (extent == null) {
            createInstance();
        }
        return extent;
    }
    
    /**
     * Creates the ExtentReports instance with configuration
     */
    private static void createInstance() {
        try {
            // Create reports directory if it doesn't exist
            File reportsDir = new File(Constants.REPORTS_DIRECTORY);
            if (!reportsDir.exists()) {
                reportsDir.mkdirs();
            }
            
            String reportPath = Constants.REPORTS_DIRECTORY + Constants.EXTENT_REPORT_FILENAME;
            
            // Create ExtentSparkReporter
            ExtentSparkReporter sparkReporter = new ExtentSparkReporter(reportPath);
            
            // Configure the reporter
            configureReporter(sparkReporter);
            
            // Create ExtentReports instance
            extent = new ExtentReports();
            extent.attachReporter(sparkReporter);
            
            // Set system information
            setSystemInformation();
            
            logger.info("ExtentReports instance created successfully. Report path: {}", reportPath);
            
        } catch (Exception e) {
            logger.error("Failed to create ExtentReports instance", e);
            throw new RuntimeException("Failed to initialize ExtentReports", e);
        }
    }
    
    /**
     * Configures the ExtentSparkReporter
     * @param sparkReporter The reporter to configure
     */
    private static void configureReporter(ExtentSparkReporter sparkReporter) {
        // Configure report settings
        sparkReporter.config().setDocumentTitle(Constants.EXTENT_REPORT_TITLE);
        sparkReporter.config().setReportName(Constants.EXTENT_REPORT_NAME);
        sparkReporter.config().setTheme(Theme.STANDARD);
        
        // Add custom CSS and JavaScript if needed
        sparkReporter.config().setEncoding("utf-8");
        
        // Timeline configuration
        sparkReporter.config().setTimelineEnabled(true);
        
        logger.debug("ExtentSparkReporter configured successfully");
    }
    
    /**
     * Sets system information in the report
     */
    private static void setSystemInformation() {
        // Operating System information
        extent.setSystemInfo("OS", System.getProperty("os.name"));
        extent.setSystemInfo("OS Version", System.getProperty("os.version"));
        extent.setSystemInfo("Architecture", System.getProperty("os.arch"));
        
        // Java information
        extent.setSystemInfo("Java Version", System.getProperty("java.version"));
        extent.setSystemInfo("Java Home", System.getProperty("java.home"));
        
        // User information
        extent.setSystemInfo("User", System.getProperty("user.name"));
        extent.setSystemInfo("User Directory", System.getProperty("user.dir"));
        
        // Framework information
        extent.setSystemInfo("Framework", "OmniTest Framework");
        extent.setSystemInfo("Framework Version", "1.0.0");
        
        // Configuration information
        extent.setSystemInfo("Browser", ConfigReader.getProperty("browser", "chrome"));
        extent.setSystemInfo("Environment", ConfigReader.getProperty("environment", "dev"));
        extent.setSystemInfo("Base URL", ConfigReader.getProperty("app.url", "N/A"));
        
        // Test execution information
        extent.setSystemInfo("Execution Time", java.time.LocalDateTime.now().toString());
        
        logger.debug("System information added to ExtentReports");
    }
    
    /**
     * Flushes the ExtentReports (writes the report)
     */
    public static void flush() {
        if (extent != null) {
            extent.flush();
            logger.info("ExtentReports flushed successfully");
        }
    }
    
    /**
     * Creates a new instance (useful for test suite execution)
     */
    public static void createNewInstance() {
        if (extent != null) {
            extent.flush();
        }
        extent = null;
        createInstance();
        logger.info("New ExtentReports instance created");
    }
    
    /**
     * Gets the report file path
     * @return Full path to the report file
     */
    public static String getReportPath() {
        return new File(Constants.REPORTS_DIRECTORY + Constants.EXTENT_REPORT_FILENAME).getAbsolutePath();
    }
}