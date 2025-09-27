package com.example.chat;

import java.io.*;
import java.net.Socket;
import java.util.Set;

public class ClientHandler implements Runnable {
    private final Socket socket;
    private final Set<ClientHandler> clients;
    private PrintWriter out;

    public ClientHandler(Socket socket, Set<ClientHandler> clients) {
        this.socket = socket;
        this.clients = clients;
    }

    @Override
    public void run() {
        try (BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
             PrintWriter writer = new PrintWriter(new OutputStreamWriter(socket.getOutputStream()), true)) {

            this.out = writer;
            String message;

            while ((message = in.readLine()) != null) {
                System.out.println("[SERVER] Received: " + message);
                broadcast(message);
            }

        } catch (IOException e) {
            System.out.println("[SERVER] Client disconnected: " + socket);
        } finally {
            cleanup();
        }
    }

    private void broadcast(String message) {
        synchronized (clients) {
            for (ClientHandler client : clients) {
                if (client != this) {
                    client.out.println(message);
                }
            }
        }
    }

    private void cleanup() {
        try {
            clients.remove(this);
            socket.close();
        } catch (IOException ignored) {}
    }
}
