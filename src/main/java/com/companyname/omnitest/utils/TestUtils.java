package com.companyname.omnitest.utils;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class TestUtils {

    /**
     * Reads lines from a text file and returns them as a 2D array for TestNG
     * DataProvider.
     * 
     * @param filePath Relative path to the file in src/test/resources/ or absolute
     *                 path
     * @return Object[][] containing the lines from the file
     */
    public static Object[][] getTestDataFromTxt(String filePath) {
        List<String> records = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(new FileReader(filePath))) {
            String line;
            while ((line = br.readLine()) != null) {
                if (!line.trim().isEmpty()) {
                    records.add(line.trim());
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
            throw new RuntimeException("Could not read test data file: " + filePath, e);
        }
        // int n = records.size();
        int n = 10;
        Object[][] data = new Object[n][1];
        for (int i = 0; i < n; i++) {
            data[i][0] = records.get(i);
        }
        return data;
    }
}
