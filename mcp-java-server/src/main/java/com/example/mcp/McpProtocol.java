package com.example.mcp;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;

import java.util.UUID;

public class McpProtocol {
    public static final ObjectMapper MAPPER = new ObjectMapper()
            .setSerializationInclusion(JsonInclude.Include.NON_NULL);

    public static ObjectNode request(String method, JsonNode params, String id) {
        ObjectNode n = MAPPER.createObjectNode();
        n.put("jsonrpc", "2.0");
        n.put("method", method);
        if (params != null) n.set("params", params);
        if (id != null) n.put("id", id);
        return n;
    }

    public static ObjectNode success(Object id, JsonNode result) {
        ObjectNode n = MAPPER.createObjectNode();
        n.put("jsonrpc", "2.0");
        if (id instanceof String) n.put("id", (String) id); else if (id instanceof Integer) n.put("id", (Integer) id);
        n.set("result", result == null ? MAPPER.nullNode() : result);
        return n;
    }

    public static ObjectNode error(Object id, int code, String message) {
        ObjectNode n = MAPPER.createObjectNode();
        n.put("jsonrpc", "2.0");
        if (id instanceof String) n.put("id", (String) id); else if (id instanceof Integer) n.put("id", (Integer) id);
        ObjectNode e = MAPPER.createObjectNode();
        e.put("code", code);
        e.put("message", message);
        n.set("error", e);
        return n;
    }

    public static String newId() {
        return UUID.randomUUID().toString();
    }

    public static String toJson(ObjectNode node) throws JsonProcessingException {
        return MAPPER.writeValueAsString(node);
    }
}
