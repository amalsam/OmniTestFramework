package com.companyname.omnitest.utils;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

/**
 * Utility class for JSON parsing and manipulation
 */
public class JsonUtils {
    
    private static final Logger logger = LogManager.getLogger(JsonUtils.class);
    private static final ObjectMapper objectMapper = new ObjectMapper();
    
    /**
     * Converts object to JSON string
     * @param object Object to convert
     * @return JSON string representation
     */
    public static String toJsonString(Object object) {
        try {
            return objectMapper.writeValueAsString(object);
        } catch (JsonProcessingException e) {
            logger.error("Failed to convert object to JSON string", e);
            return "{}";
        }
    }
    
    /**
     * Converts object to pretty JSON string
     * @param object Object to convert
     * @return Pretty formatted JSON string
     */
    public static String toPrettyJsonString(Object object) {
        try {
            return objectMapper.writerWithDefaultPrettyPrinter().writeValueAsString(object);
        } catch (JsonProcessingException e) {
            logger.error("Failed to convert object to pretty JSON string", e);
            return "{}";
        }
    }
    
    /**
     * Parses JSON string to object of specified type
     * @param jsonString JSON string
     * @param valueType Target class type
     * @param <T> Type parameter
     * @return Parsed object
     */
    public static <T> T fromJsonString(String jsonString, Class<T> valueType) {
        try {
            return objectMapper.readValue(jsonString, valueType);
        } catch (JsonProcessingException e) {
            logger.error("Failed to parse JSON string to object of type: {}", valueType.getSimpleName(), e);
            return null;
        }
    }
    
    /**
     * Parses JSON string to Map
     * @param jsonString JSON string
     * @return Map representation of JSON
     */
    @SuppressWarnings("unchecked")
    public static Map<String, Object> fromJsonStringToMap(String jsonString) {
        try {
            return objectMapper.readValue(jsonString, Map.class);
        } catch (JsonProcessingException e) {
            logger.error("Failed to parse JSON string to Map", e);
            return new HashMap<>();
        }
    }
    
    /**
     * Reads JSON from file
     * @param filePath Path to JSON file
     * @param valueType Target class type
     * @param <T> Type parameter
     * @return Parsed object from file
     */
    public static <T> T readFromFile(String filePath, Class<T> valueType) {
        try {
            return objectMapper.readValue(new File(filePath), valueType);
        } catch (IOException e) {
            logger.error("Failed to read JSON from file: {}", filePath, e);
            return null;
        }
    }
    
    /**
     * Writes object to JSON file
     * @param object Object to write
     * @param filePath Target file path
     * @return true if successful, false otherwise
     */
    public static boolean writeToFile(Object object, String filePath) {
        try {
            objectMapper.writerWithDefaultPrettyPrinter().writeValue(new File(filePath), object);
            logger.info("Successfully wrote JSON to file: {}", filePath);
            return true;
        } catch (IOException e) {
            logger.error("Failed to write JSON to file: {}", filePath, e);
            return false;
        }
    }
    
    /**
     * Gets value from JSON string by JSONPath-like expression
     * @param jsonString JSON string
     * @param path Dot-separated path (e.g., "user.address.city")
     * @return Value at the specified path
     */
    public static Object getValueByPath(String jsonString, String path) {
        try {
            JsonNode rootNode = objectMapper.readTree(jsonString);
            String[] pathParts = path.split("\\.");
            
            JsonNode currentNode = rootNode;
            for (String part : pathParts) {
                if (currentNode.isArray() && part.matches("\\d+")) {
                    currentNode = currentNode.get(Integer.parseInt(part));
                } else {
                    currentNode = currentNode.get(part);
                }
                
                if (currentNode == null) {
                    return null;
                }
            }
            
            return currentNode.isTextual() ? currentNode.textValue() : currentNode;
            
        } catch (Exception e) {
            logger.error("Failed to get value by path '{}' from JSON", path, e);
            return null;
        }
    }
    
    /**
     * Sets value in JSON string by path
     * @param jsonString Original JSON string
     * @param path Dot-separated path
     * @param value Value to set
     * @return Modified JSON string
     */
    public static String setValueByPath(String jsonString, String path, Object value) {
        try {
            JsonNode rootNode = objectMapper.readTree(jsonString);
            String[] pathParts = path.split("\\.");
            
            JsonNode currentNode = rootNode;
            for (int i = 0; i < pathParts.length - 1; i++) {
                currentNode = currentNode.get(pathParts[i]);
                if (currentNode == null) {
                    logger.warn("Path '{}' not found in JSON", path);
                    return jsonString;
                }
            }
            
            if (currentNode instanceof ObjectNode) {
                ObjectNode objectNode = (ObjectNode) currentNode;
                objectNode.put(pathParts[pathParts.length - 1], value.toString());
            }
            
            return objectMapper.writeValueAsString(rootNode);
            
        } catch (Exception e) {
            logger.error("Failed to set value by path '{}' in JSON", path, e);
            return jsonString;
        }
    }
    
    /**
     * Validates if string is valid JSON
     * @param jsonString String to validate
     * @return true if valid JSON, false otherwise
     */
    public static boolean isValidJson(String jsonString) {
        try {
            objectMapper.readTree(jsonString);
            return true;
        } catch (JsonProcessingException e) {
            return false;
        }
    }
    
    /**
     * Merges two JSON objects
     * @param baseJson Base JSON string
     * @param updateJson Update JSON string
     * @return Merged JSON string
     */
    public static String mergeJson(String baseJson, String updateJson) {
        try {
            JsonNode baseNode = objectMapper.readTree(baseJson);
            JsonNode updateNode = objectMapper.readTree(updateJson);
            
            JsonNode mergedNode = merge(baseNode, updateNode);
            return objectMapper.writeValueAsString(mergedNode);
            
        } catch (Exception e) {
            logger.error("Failed to merge JSON objects", e);
            return baseJson;
        }
    }
    
    /**
     * Recursively merges JsonNodes
     * @param baseNode Base node
     * @param updateNode Update node
     * @return Merged node
     */
    private static JsonNode merge(JsonNode baseNode, JsonNode updateNode) {
        if (baseNode instanceof ObjectNode && updateNode instanceof ObjectNode) {
            ObjectNode result = (ObjectNode) baseNode.deepCopy();
            updateNode.fields().forEachRemaining(entry -> {
                String key = entry.getKey();
                JsonNode value = entry.getValue();
                
                if (result.has(key)) {
                    result.set(key, merge(result.get(key), value));
                } else {
                    result.set(key, value);
                }
            });
            return result;
        } else {
            return updateNode;
        }
    }
    
    /**
     * Extracts all keys from JSON object
     * @param jsonString JSON string
     * @return Set of all keys
     */
    public static java.util.Set<String> extractKeys(String jsonString) {
        java.util.Set<String> keys = new java.util.HashSet<>();
        try {
            JsonNode rootNode = objectMapper.readTree(jsonString);
            extractKeysRecursive(rootNode, "", keys);
        } catch (Exception e) {
            logger.error("Failed to extract keys from JSON", e);
        }
        return keys;
    }
    
    /**
     * Recursively extracts keys from JsonNode
     * @param node JsonNode to process
     * @param prefix Current path prefix
     * @param keys Set to store keys
     */
    private static void extractKeysRecursive(JsonNode node, String prefix, java.util.Set<String> keys) {
        if (node.isObject()) {
            node.fields().forEachRemaining(entry -> {
                String key = prefix.isEmpty() ? entry.getKey() : prefix + "." + entry.getKey();
                keys.add(key);
                extractKeysRecursive(entry.getValue(), key, keys);
            });
        } else if (node.isArray()) {
            for (int i = 0; i < node.size(); i++) {
                String key = prefix + "[" + i + "]";
                keys.add(key);
                extractKeysRecursive(node.get(i), key, keys);
            }
        }
    }
}