package com.companyname.omnitest.data;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.FileInputStream;
import java.io.IOException;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;

/**
 * Utility to read an Excel file and combine data from all sheets 
 * for a given TestCaseID into a single HashMap
 */
public class MultiSheetExcelReader {
    
    private static final Logger logger = LogManager.getLogger(MultiSheetExcelReader.class);
    
    /**
     * Reads Excel file and returns data organized by TestCaseID
     * @param filePath Path to the Excel file
     * @return Map<TestCaseID, Map<ColumnName, Value>>
     */
    public static Map<String, Map<String, String>> readExcelFile(String filePath) {
        Map<String, Map<String, String>> testCaseDataMap = new HashMap<>();
        
        logger.info("Reading Excel file: {}", filePath);
        
        try (FileInputStream fileInputStream = new FileInputStream(filePath);
             Workbook workbook = new XSSFWorkbook(fileInputStream)) {
            
            // Process each sheet in the workbook
            for (int sheetIndex = 0; sheetIndex < workbook.getNumberOfSheets(); sheetIndex++) {
                Sheet sheet = workbook.getSheetAt(sheetIndex);
                String sheetName = sheet.getSheetName();
                
                logger.debug("Processing sheet: {}", sheetName);
                processSheet(sheet, sheetName, testCaseDataMap);
            }
            
            logger.info("Successfully read Excel file: {}. Found {} test cases", filePath, testCaseDataMap.size());
            
        } catch (IOException e) {
            logger.error("Error reading Excel file: {}", filePath, e);
            throw new RuntimeException("Failed to read Excel file: " + filePath, e);
        }
        
        return testCaseDataMap;
    }
    
    /**
     * Processes a single sheet and extracts data for each test case
     * @param sheet The Excel sheet to process
     * @param sheetName Name of the sheet
     * @param testCaseDataMap Map to store the extracted data
     */
    private static void processSheet(Sheet sheet, String sheetName, Map<String, Map<String, String>> testCaseDataMap) {
        if (sheet.getPhysicalNumberOfRows() <= 1) {
            logger.warn("Sheet '{}' has no data rows. Skipping.", sheetName);
            return;
        }
        
        // Get header row
        Row headerRow = sheet.getRow(0);
        if (headerRow == null) {
            logger.warn("Sheet '{}' has no header row. Skipping.", sheetName);
            return;
        }
        
        // Extract column headers
        Map<Integer, String> columnHeaders = extractColumnHeaders(headerRow, sheetName);
        
        // Find TestCaseID column index
        int testCaseIdColumnIndex = findTestCaseIdColumn(columnHeaders);
        if (testCaseIdColumnIndex == -1) {
            logger.warn("TestCaseID column not found in sheet '{}'. Skipping.", sheetName);
            return;
        }
        
        // Process data rows
        for (int rowIndex = 1; rowIndex <= sheet.getLastRowNum(); rowIndex++) {
            Row dataRow = sheet.getRow(rowIndex);
            if (dataRow == null) continue;
            
            processDataRow(dataRow, columnHeaders, testCaseIdColumnIndex, sheetName, testCaseDataMap);
        }
    }
    
    /**
     * Extracts column headers from the header row
     * @param headerRow The header row
     * @param sheetName Name of the sheet (for logging)
     * @return Map of column index to header name
     */
    private static Map<Integer, String> extractColumnHeaders(Row headerRow, String sheetName) {
        Map<Integer, String> columnHeaders = new HashMap<>();
        
        Iterator<Cell> cellIterator = headerRow.cellIterator();
        while (cellIterator.hasNext()) {
            Cell cell = cellIterator.next();
            int columnIndex = cell.getColumnIndex();
            String headerValue = getCellValueAsString(cell);
            
            if (headerValue != null && !headerValue.trim().isEmpty()) {
                columnHeaders.put(columnIndex, headerValue.trim());
            }
        }
        
        logger.debug("Sheet '{}' has {} columns", sheetName, columnHeaders.size());
        return columnHeaders;
    }
    
    /**
     * Finds the TestCaseID column index
     * @param columnHeaders Map of column headers
     * @return Index of TestCaseID column, -1 if not found
     */
    private static int findTestCaseIdColumn(Map<Integer, String> columnHeaders) {
        for (Map.Entry<Integer, String> entry : columnHeaders.entrySet()) {
            String headerName = entry.getValue().toLowerCase();
            if (headerName.equals("testcaseid") || headerName.equals("test_case_id") || 
                headerName.equals("testcase") || headerName.equals("test_case")) {
                return entry.getKey();
            }
        }
        return -1;
    }
    
    /**
     * Processes a single data row and extracts test case data
     * @param dataRow The data row to process
     * @param columnHeaders Map of column headers
     * @param testCaseIdColumnIndex Index of TestCaseID column
     * @param sheetName Name of the sheet (for logging)
     * @param testCaseDataMap Map to store the extracted data
     */
    private static void processDataRow(Row dataRow, Map<Integer, String> columnHeaders, 
                                     int testCaseIdColumnIndex, String sheetName, 
                                     Map<String, Map<String, String>> testCaseDataMap) {
        
        Cell testCaseIdCell = dataRow.getCell(testCaseIdColumnIndex);
        String testCaseId = getCellValueAsString(testCaseIdCell);
        
        if (testCaseId == null || testCaseId.trim().isEmpty()) {
            logger.debug("Empty TestCaseID in row {} of sheet '{}'. Skipping.", dataRow.getRowNum(), sheetName);
            return;
        }
        
        testCaseId = testCaseId.trim();
        
        // Get or create test case data map
        Map<String, String> testCaseData = testCaseDataMap.computeIfAbsent(testCaseId, k -> new HashMap<>());
        
        // Extract data from all columns
        for (Map.Entry<Integer, String> headerEntry : columnHeaders.entrySet()) {
            int columnIndex = headerEntry.getKey();
            String columnName = headerEntry.getValue();
            
            if (columnIndex == testCaseIdColumnIndex) continue; // Skip TestCaseID column
            
            Cell dataCell = dataRow.getCell(columnIndex);
            String cellValue = getCellValueAsString(dataCell);
            
            if (cellValue != null && !cellValue.trim().isEmpty()) {
                // Prefix column name with sheet name to avoid conflicts
                String key = sheetName.toLowerCase() + "_" + columnName.toLowerCase();
                testCaseData.put(key, cellValue.trim());
                
                // Also add without sheet prefix for backward compatibility
                testCaseData.put(columnName.toLowerCase(), cellValue.trim());
            }
        }
        
        logger.debug("Processed test case '{}' from sheet '{}' with {} data fields", 
                    testCaseId, sheetName, testCaseData.size());
    }
    
    /**
     * Converts cell value to string based on cell type
     * @param cell The Excel cell
     * @return String representation of cell value
     */
    private static String getCellValueAsString(Cell cell) {
        if (cell == null) {
            return null;
        }
        
        switch (cell.getCellType()) {
            case STRING:
                return cell.getStringCellValue();
            case NUMERIC:
                if (DateUtil.isCellDateFormatted(cell)) {
                    return cell.getDateCellValue().toString();
                } else {
                    // Format numeric values to remove .0 for whole numbers
                    double numericValue = cell.getNumericCellValue();
                    if (numericValue == Math.floor(numericValue)) {
                        return String.valueOf((long) numericValue);
                    } else {
                        return String.valueOf(numericValue);
                    }
                }
            case BOOLEAN:
                return String.valueOf(cell.getBooleanCellValue());
            case FORMULA:
                try {
                    return getCellValueAsString(cell); // Recursive call for formula evaluation
                } catch (Exception e) {
                    logger.warn("Error evaluating formula in cell. Using formula string instead.", e);
                    return cell.getCellFormula();
                }
            case BLANK:
            case _NONE:
            default:
                return null;
        }
    }
}