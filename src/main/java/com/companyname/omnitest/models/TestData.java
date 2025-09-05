package com.companyname.omnitest.models;

import java.util.HashMap;
import java.util.Map;

/**
 * POJO class to represent a test case
 * Wraps the data HashMap and provides getter methods for input, expected, and config data
 */
public class TestData {
    
    private String testCaseId;
    private Map<String, String> dataMap;
    
    /**
     * Constructor with test case ID and data map
     */
    public TestData(String testCaseId, Map<String, String> dataMap) {
        this.testCaseId = testCaseId;
        this.dataMap = (dataMap != null) ? new HashMap<>(dataMap) : new HashMap<>();
    }
    
    /**
     * Default constructor
     */
    public TestData() {
        this.dataMap = new HashMap<>();
    }
    
    /**
     * Gets the test case ID
     */
    public String getTestCaseId() {
        return testCaseId;
    }
    
    /**
     * Sets the test case ID
     */
    public void setTestCaseId(String testCaseId) {
        this.testCaseId = testCaseId;
    }
    
    /**
     * Gets the complete data map
     */
    public Map<String, String> getDataMap() {
        return new HashMap<>(dataMap);
    }
    
    /**
     * Sets the data map
     */
    public void setDataMap(Map<String, String> dataMap) {
        this.dataMap = (dataMap != null) ? new HashMap<>(dataMap) : new HashMap<>();
    }
    
    /**
     * Gets a specific data value by key
     */
    public String getData(String key) {
        return dataMap.get(key);
    }
    
    /**
     * Gets a specific data value by key with default value
     */
    public String getData(String key, String defaultValue) {
        return dataMap.getOrDefault(key, defaultValue);
    }
    
    /**
     * Sets a specific data value
     */
    public void setData(String key, String value) {
        dataMap.put(key, value);
    }
    
    /**
     * Gets input data (typically from InputData sheet)
     */
    public String getInput(String fieldName) {
        return getData("input_" + fieldName, getData(fieldName));
    }
    
    /**
     * Gets input data with default value
     */
    public String getInput(String fieldName, String defaultValue) {
        return getData("input_" + fieldName, getData(fieldName, defaultValue));
    }
    
    /**
     * Gets expected data (typically from ExpectedData sheet)
     */
    public String getExpected(String fieldName) {
        return getData("expected_" + fieldName, getData(fieldName));
    }
    
    /**
     * Gets expected data with default value
     */
    public String getExpected(String fieldName, String defaultValue) {
        return getData("expected_" + fieldName, getData(fieldName, defaultValue));
    }
    
    /**
     * Gets configuration data (typically from ConfigData sheet)
     */
    public String getConfig(String configName) {
        return getData("config_" + configName, getData(configName));
    }
    
    /**
     * Gets configuration data with default value
     */
    public String getConfig(String configName, String defaultValue) {
        return getData("config_" + configName, getData(configName, defaultValue));
    }
    
    /**
     * Checks if a specific key exists in the data map
     */
    public boolean hasData(String key) {
        return dataMap.containsKey(key);
    }
    
    /**
     * Gets all keys in the data map
     */
    public java.util.Set<String> getKeys() {
        return dataMap.keySet();
    }
    
    /**
     * Checks if the test data is empty
     */
    public boolean isEmpty() {
        return dataMap.isEmpty();
    }
    
    /**
     * Gets the size of the data map
     */
    public int size() {
        return dataMap.size();
    }
    
    /**
     * String representation of the test data
     */
    @Override
    public String toString() {
        return "TestData{" +
                "testCaseId='" + testCaseId + '\'' +
                ", dataMap=" + dataMap +
                '}';
    }
    
    /**
     * Merges another TestData object into this one
     */
    public void merge(TestData other) {
        if (other != null && other.dataMap != null) {
            this.dataMap.putAll(other.dataMap);
        }
    }
    
    /**
     * Creates a copy of this TestData object
     */
    public TestData copy() {
        return new TestData(this.testCaseId, this.dataMap);
    }
}