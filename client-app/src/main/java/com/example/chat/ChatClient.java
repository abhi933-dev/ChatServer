package com.example.chat;

import java.io.*;
import java.net.Socket;

public class ChatClient {
    private static final int PORT = 12345;

    public static void main(String[] args) {
        if (args.length < 1) {
            System.out.println("Usage: mvn exec:java -Dexec.args=\"<server-ip>\"");
            return;
        }

        String serverIp = args[0];
        System.out.println("[CLIENT] Connecting to " + serverIp + ":" + PORT);

        try (Socket socket = new Socket(serverIp, PORT);
             BufferedReader consoleIn = new BufferedReader(new InputStreamReader(System.in));
             BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
             PrintWriter out = new PrintWriter(new OutputStreamWriter(socket.getOutputStream()), true)) {

            System.out.print("Enter your username: ");
            String username = consoleIn.readLine().trim();
            System.out.println("[CLIENT] Connected! Type your messages... (type 'exit' to quit)");

            // Background thread to print messages from server
            new Thread(() -> {
                try {
                    String response;
                    while ((response = in.readLine()) != null) {
                        System.out.println(response);
                    }
                } catch (IOException ignored) {}
            }, "client-listener").start();

            // Main loop: read from console and send to server
            String line;
            while ((line = consoleIn.readLine()) != null) {
                if ("exit".equalsIgnoreCase(line.trim())) {
                    System.out.println("[CLIENT] Disconnecting...");
                    break;
                }
                out.println(username + ": " + line);
            }

        } catch (IOException e) {
            System.err.println("[CLIENT] Connection error: " + e.getMessage());
        }
    }
}
