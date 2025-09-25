package com.example.mcp;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;

public class MessageIO {
    private final BufferedReader reader;
    private final PrintWriter writer;
    private final BlockingQueue<String> incomingLines = new LinkedBlockingQueue<>();

    public MessageIO(InputStream in, OutputStream out) {
        this.reader = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8));
        this.writer = new PrintWriter(new OutputStreamWriter(out, StandardCharsets.UTF_8), true);
        Thread t = new Thread(this::pump);
        t.setDaemon(true);
        t.start();
    }

    private void pump() {
        try {
            String line;
            while ((line = reader.readLine()) != null) {
                incomingLines.offer(line);
            }
        } catch (IOException ignored) {
        }
    }

    public String takeLine() throws InterruptedException {
        return incomingLines.take();
    }

    public void println(String line) {
        writer.println(line);
        writer.flush();
    }
}
