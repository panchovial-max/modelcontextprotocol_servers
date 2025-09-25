package com.example.mcp;

public class App {
    public static void main(String[] args) {
        MessageIO io = new MessageIO(System.in, System.out);
        JsonRpcServer server = new JsonRpcServer(io);
        server.run();
    }
}
