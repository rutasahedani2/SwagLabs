package support;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.InputStream;

/**
 * TestDataLoader - Loads fixture data from JSON files in /testdata.
 * Keeps test data separate from code for easy maintenance.
 */
public class TestDataLoader {

    private static final Logger log = LoggerFactory.getLogger(TestDataLoader.class);
    private static final ObjectMapper objectMapper = new ObjectMapper();

    private TestDataLoader() {}

    /**
     * Load a JSON file from the testdata directory.
     *
     * @param fileName e.g. "users.json"
     * @return root JsonNode
     */
    public static JsonNode loadJson(String fileName) {
        String path = "testdata/" + fileName;
        try (InputStream is = TestDataLoader.class.getClassLoader().getResourceAsStream(path)) {
            if (is == null) throw new RuntimeException("Test data file not found: " + path);
            return objectMapper.readTree(is);
        } catch (IOException e) {
            log.error("Failed to load test data file: {}", fileName);
            throw new RuntimeException("Cannot load test data: " + fileName, e);
        }
    }

    /**
     * Get a user record by key (e.g. "standard_user").
     */
    public static JsonNode getUser(String userKey) {
        return loadJson("users.json").path("users").path(userKey);
    }

    /**
     * Get checkout data by key (e.g. "standard").
     */
    public static JsonNode getCheckoutData(String checkoutKey) {
        return loadJson("checkout.json").path("checkout").path(checkoutKey);
    }
}
