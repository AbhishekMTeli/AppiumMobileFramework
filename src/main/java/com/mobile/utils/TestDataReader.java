package com.mobile.utils;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.mobile.constants.FrameworkConstants;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * Reads test data from JSON files.
 * Supports reading individual fields and arrays for data-driven testing.
 */
public final class TestDataReader {

    private static final Logger log = LogManager.getLogger(TestDataReader.class);
    private static final ObjectMapper objectMapper = new ObjectMapper();
    private static JsonNode rootNode;

    private TestDataReader() {}

    static {
        loadTestData(FrameworkConstants.TESTDATA_FILE);
    }

    public static void loadTestData(String filePath) {
        try {
            rootNode = objectMapper.readTree(new File(filePath));
            log.info("Test data loaded from: {}", filePath);
        } catch (IOException e) {
            throw new RuntimeException("Failed to load test data from: " + filePath, e);
        }
    }

    /**
     * Get a string value using dot notation (e.g., "login.validUser.username").
     */
    public static String getString(String path) {
        JsonNode node = getNode(path);
        if (node == null || node.isNull()) return "";
        return node.asText();
    }

    /**
     * Get an integer value using dot notation.
     */
    public static int getInt(String path) {
        JsonNode node = getNode(path);
        if (node == null || node.isNull()) return 0;
        return node.asInt();
    }

    /**
     * Get a boolean value using dot notation.
     */
    public static boolean getBoolean(String path) {
        JsonNode node = getNode(path);
        if (node == null || node.isNull()) return false;
        return node.asBoolean();
    }

    /**
     * Get a list of strings from a JSON array node.
     */
    public static List<String> getList(String path) {
        JsonNode node = getNode(path);
        List<String> result = new ArrayList<>();
        if (node != null && node.isArray()) {
            node.forEach(n -> result.add(n.asText()));
        }
        return result;
    }

    /**
     * Get data as a 2D array for TestNG @DataProvider.
     */
    public static Object[][] getDataProvider(String path) {
        List<String> data = getList(path);
        Object[][] result = new Object[data.size()][1];
        for (int i = 0; i < data.size(); i++) {
            result[i][0] = data.get(i);
        }
        return result;
    }

    /**
     * Deserialize a JSON node to a POJO.
     */
    public static <T> T getObject(String path, Class<T> clazz) {
        JsonNode node = getNode(path);
        if (node == null) return null;
        try {
            return objectMapper.treeToValue(node, clazz);
        } catch (IOException e) {
            throw new RuntimeException("Failed to deserialize test data at path: " + path, e);
        }
    }

    private static JsonNode getNode(String path) {
        String[] parts = path.split("\\.");
        JsonNode current = rootNode;
        for (String part : parts) {
            if (current == null || current.isNull()) return null;
            current = current.get(part);
        }
        return current;
    }
}
