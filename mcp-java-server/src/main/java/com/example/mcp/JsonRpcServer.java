package com.example.mcp;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;

import java.util.HashMap;
import java.util.Map;

import static com.example.mcp.McpProtocol.MAPPER;

public class JsonRpcServer {
    private final MessageIO io;

    public JsonRpcServer(MessageIO io) {
        this.io = io;
    }

    public void run() {
        while (true) {
            try {
                String line = io.takeLine();
                if (line == null) continue;
                JsonNode msg = MAPPER.readTree(line);
                if (!msg.has("method") && !msg.has("id")) {
                    continue;
                }
                handleMessage(msg);
            } catch (Exception e) {
                // ignore malformed lines to keep server running
            }
        }
    }

    private void handleMessage(JsonNode msg) {
        String method = msg.has("method") ? msg.get("method").asText() : null;
        JsonNode id = msg.get("id");
        JsonNode params = msg.get("params");

        if ("initialize".equals(method)) {
            ObjectNode result = MAPPER.createObjectNode();
            ObjectNode serverInfo = MAPPER.createObjectNode();
            serverInfo.put("name", "java-mcp");
            serverInfo.put("version", "0.1.0");
            result.set("serverInfo", serverInfo);

            ObjectNode capabilities = MAPPER.createObjectNode();
            ObjectNode tools = MAPPER.createObjectNode();

            ArrayNode toolList = MAPPER.createArrayNode();
            ObjectNode echoTool = MAPPER.createObjectNode();
            echoTool.put("name", "echo");
            echoTool.put("description", "Echo back a message");
            ObjectNode inputSchema = MAPPER.createObjectNode();
            inputSchema.put("type", "object");
            ObjectNode props = MAPPER.createObjectNode();
            ObjectNode msgProp = MAPPER.createObjectNode();
            msgProp.put("type", "string");
            msgProp.put("description", "Message to echo back");
            props.set("message", msgProp);
            inputSchema.set("properties", props);
            inputSchema.set("required", MAPPER.createArrayNode().add("message"));
            echoTool.set("inputSchema", inputSchema);
            toolList.add(echoTool);

            tools.set("tools", toolList);
            capabilities.set("tools", tools);
            result.set("capabilities", capabilities);

            ObjectNode resp = McpProtocol.success(id == null ? null : id.isTextual() ? id.asText() : id.asInt(), result);
            send(resp);
            return;
        }

        if ("tools/call".equals(method)) {
            String toolName = params != null && params.has("name") ? params.get("name").asText() : null;
            JsonNode arguments = params != null ? params.get("arguments") : null;
            if ("echo".equals(toolName)) {
                String message = arguments != null && arguments.has("message") ? arguments.get("message").asText() : "";
                ObjectNode content = MAPPER.createObjectNode();
                ArrayNode parts = MAPPER.createArrayNode();
                ObjectNode text = MAPPER.createObjectNode();
                text.put("type", "text");
                text.put("text", message);
                parts.add(text);
                content.set("content", parts);
                ObjectNode resp = McpProtocol.success(id == null ? null : id.isTextual() ? id.asText() : id.asInt(), content);
                send(resp);
                return;
            } else {
                ObjectNode err = McpProtocol.error(id == null ? null : id.isTextual() ? id.asText() : id.asInt(), -32601, "Unknown tool: " + toolName);
                send(err);
                return;
            }
        }

        // respond method not found for everything else
        ObjectNode err = McpProtocol.error(id == null ? null : id.isTextual() ? id.asText() : id.asInt(), -32601, "Method not found");
        send(err);
    }

    private void send(ObjectNode node) {
        try {
            io.println(McpProtocol.toJson(node));
        } catch (Exception ignored) {
        }
    }
}
