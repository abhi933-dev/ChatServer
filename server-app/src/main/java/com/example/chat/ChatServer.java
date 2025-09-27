package com.example.chat;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

public class ChatServer {
    private static final int PORT = 12345;

    // All connected clients
    static final Set<ClientHandler> CLIENTS =
            Collections.synchronizedSet(new HashSet<>());

    public static void main(String[] args) {
        System.out.println("[SERVER] Chat server starting...");
        System.out.println("[SERVER] Listening on port " + PORT);

        try (ServerSocket serverSocket = new ServerSocket(PORT)) {
            while (true) {
                Socket socket = serverSocket.accept();
                System.out.println("[SERVER] New client connected: " + socket);

                ClientHandler handler = new ClientHandler(socket, CLIENTS);
                CLIENTS.add(handler);
                new Thread(handler, "client-" + socket.getPort()).start();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
