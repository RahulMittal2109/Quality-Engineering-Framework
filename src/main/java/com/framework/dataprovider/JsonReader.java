package com.framework.dataprovider;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.io.InputStream;

public class JsonReader {
    private static final ObjectMapper MAPPER = new ObjectMapper();

    public static JsonNode getJsonData() throws IOException {
        InputStream input = JsonReader.class.getClassLoader()
                .getResourceAsStream("testdata/testData.json");
        if (input == null) {
            throw new IOException("Missing classpath resource: testdata/testData.json");
        }
        try (input) {
            return MAPPER.readTree(input);
        }
    }
}
