package com.companyname.omnitest.data;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.File;
import java.util.HashMap;
import java.util.Map;

/**
 * SINGLETON class that loads all Excel files from testdata directory
 * Stores data as Map<FileName, Map<TestCaseID, Map<ColumnName, Value>>>
 */
public class GlobalTestDataRegistry {
    
    private static final Logger logger = LogManager.getLogger(GlobalTestDataRegistry.class);
    private static GlobalTestDataRegistry instance;
    private Map<String, Map<String, Map<String, String>>> allTestData;
    
    // Private constructor to prevent instantiation
    private GlobalTestDataRegistry() {
        allTestData = new HashMap<>();
        loadAllExcelData("src/test/resources/testdata/");
    }
    
    /**
     * Gets the singleton instance of GlobalTestDataRegistry
     * @return Single instance of GlobalTestDataRegistry
     */
    public static synchronized GlobalTestDataRegistry getInstance() {
        if (instance == null) {
            instance = new GlobalTestDataRegistry();
        }
        return instance;
    }
    
    /**
     * Loads all Excel files from the specified directory
     * @param directoryPath Path to the testdata directory
     */
    private void loadAllExcelData(String directoryPath) {
        logger.info("Loading test data from directory: {}", directoryPath);
        
        File directory = new File(directoryPath);
        
        if (!directory.exists()) {
            logger.warn("Test data directory does not exist: {}", directoryPath);
            return;
        }
        
        if (!directory.isDirectory()) {
            logger.error("Specified path is not a directory: {}", directoryPath);
            return;
        }
        
        File[] files = directory.listFiles((dir, name) -> name.toLowerCase().endsWith(".xlsx"));
        
        if (files == null || files.length == 0) {
            logger.warn("No Excel files found in directory: {}", directoryPath);
            return;
        }
        
        for (File file : files) {
            loadExcelFile(file);
        }
        
        logger.info("Loaded test data from {} Excel files", files.length);
    }
    
    /**
     * Loads a single Excel file and stores its data
     * @param file The Excel file to load
     */
    private void loadExcelFile(File file) {
        try {
            String fileName = getFileNameWithoutExtension(file.getName());
            String filePath = file.getAbsolutePath();
            
            logger.debug("Loading Excel file: {}", filePath);
            
            Map<String, Map<String, String>> fileData = MultiSheetExcelReader.readExcelFile(filePath);
            allTestData.put(fileName, fileData);
            
            logger.info("Loaded {} test cases from file: {}", fileData.size(), fileName);
            
        } catch (Exception e) {
            logger.error("Failed to load Excel file: {}", file.getName(), e);
        }
    }
    
    /**
     * Gets file name without extension
     * @param fileName Full file name with extension
     * @return File name without extension
     */
    private String getFileNameWithoutExtension(String fileName) {
        int lastDotIndex = fileName.lastIndexOf('.');
        return (lastDotIndex > 0) ? fileName.substring(0, lastDotIndex) : fileName;
    }
    
    /**
     * Gets test case data for a specific file and test case ID
     * @param fileName Name of the file (without extension)
     * @param testCaseID Test case identifier
     * @return Map of column names to values for the test case
     */
    public Map<String, String> getTestCaseData(String fileName, String testCaseID) {
        if (fileName == null || testCaseID == null) {
            logger.warn("File name or test case ID is null");
            return new HashMap<>();
        }
        
        Map<String, Map<String, String>> fileData = allTestData.get(fileName);
        if (fileData == null) {
            logger.warn("No data found for file: {}", fileName);
            return new HashMap<>();
        }
        
        Map<String, String> testCaseData = fileData.get(testCaseID);
        if (testCaseData == null) {
            logger.warn("No data found for test case '{}' in file '{}'", testCaseID, fileName);
            return new HashMap<>();
        }
        
        logger.debug("Retrieved test case data for '{}' from file '{}'", testCaseID, fileName);
        return new HashMap<>(testCaseData); // Return a copy to prevent modification
    }
    
    /**
     * Gets all test case IDs for a specific file
     * @param fileName Name of the file (without extension)
     * @return Set of test case IDs
     */
    public java.util.Set<String> getTestCaseIds(String fileName) {
        Map<String, Map<String, String>> fileData = allTestData.get(fileName);
        if (fileData == null) {
            logger.warn("No data found for file: {}", fileName);
            return new java.util.HashSet<>();
        }
        
        return fileData.keySet();
    }
    
    /**
     * Gets all loaded file names
     * @return Set of file names (without extensions)
     */
    public java.util.Set<String> getLoadedFileNames() {
        return allTestData.keySet();
    }
    
    /**
     * Checks if data exists for a specific file
     * @param fileName Name of the file (without extension)
     * @return true if data exists, false otherwise
     */
    public boolean hasDataForFile(String fileName) {
        return allTestData.containsKey(fileName);
    }
    
    /**
     * Checks if data exists for a specific test case in a file
     * @param fileName Name of the file (without extension)
     * @param testCaseID Test case identifier
     * @return true if data exists, false otherwise
     */
    public boolean hasTestCaseData(String fileName, String testCaseID) {
        Map<String, Map<String, String>> fileData = allTestData.get(fileName);
        return fileData != null && fileData.containsKey(testCaseID);
    }
    
    /**
     * Gets the total number of test cases across all files
     * @return Total number of test cases
     */
    public int getTotalTestCaseCount() {
        return allTestData.values().stream()
                .mapToInt(Map::size)
                .sum();
    }
    
    /**
     * Reloads all test data (useful for runtime data refresh)
     */
    public synchronized void reloadTestData() {
        logger.info("Reloading all test data");
        allTestData.clear();
        loadAllExcelData("src/test/resources/testdata/");
    }
    
    /**
     * Gets test data summary for debugging
     * @return String representation of loaded data summary
     */
    public String getDataSummary() {
        StringBuilder summary = new StringBuilder();
        summary.append("Global Test Data Registry Summary:\n");
        summary.append("Total Files: ").append(allTestData.size()).append("\n");
        summary.append("Total Test Cases: ").append(getTotalTestCaseCount()).append("\n");
        
        for (Map.Entry<String, Map<String, Map<String, String>>> fileEntry : allTestData.entrySet()) {
            String fileName = fileEntry.getKey();
            int testCaseCount = fileEntry.getValue().size();
            summary.append("  - ").append(fileName).append(": ").append(testCaseCount).append(" test cases\n");
        }
        
        return summary.toString();
    }
}