package org.example;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

public class ResponseParser {
    private static final ObjectMapper mapper = new ObjectMapper();

    /**
     * Возвращает значение поля "result" из JSON-строки.
     */
    public static String getResult(String json) throws Exception {
        JsonNode root = mapper.readTree(json);
        return root.get("result").asText();
    }

    /**
     * Возвращает значение поля "message" или null, если его нет.
     */
    public static String getMessage(String json) throws Exception {
        JsonNode root = mapper.readTree(json);
        JsonNode messageNode = root.get("message");
        return messageNode != null ? messageNode.asText() : null;
    }
}