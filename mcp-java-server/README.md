# MCP Java Server

A minimal Java MCP stdio server implementing JSON-RPC 2.0 with a single `echo` tool. Compatible with Claude MCP.

## Build

Requires Java 17+ and Maven. If Maven is unavailable, you can use Docker.

```bash
# Using Maven (preferred)
mvn -f mcp-java-server/pom.xml -q -DskipTests package
# Produces: mcp-java-server/target/mcp-java-server-0.1.0-shaded.jar
```

### Run

```bash
java -jar target/mcp-java-server-0.1.0-shaded.jar
```

The server communicates over stdio using JSON-RPC.

## Claude Desktop MCP config

Add to your Claude config (e.g., `claude_desktop_config.json`):

```json
{
  "mcpServers": {
    "java-echo": {
      "command": "java",
      "args": ["-jar", "/absolute/path/to/modelcontextprotocol_servers/mcp-java-server/target/mcp-java-server-0.1.0-shaded.jar"],
      "env": {}
    }
  }
}
```

## Tools

- `echo`: echoes back the provided `message` as a text part.

## License

MIT
