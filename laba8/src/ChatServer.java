package ru.example.chat.server;

import ru.example.network.TCPConnection;
import ru.example.network.TCPConnectionListener;

import java.io.IOException;
import java.net.ServerSocket;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;

@SuppressWarnings("InfiniteLoopStatement")
public class ChatServer implements TCPConnectionListener {

    private final ArrayList<TCPConnection> connections = new ArrayList<>();
    private final SimpleDateFormat dateFormat = new SimpleDateFormat("HH:mm:ss");
    private static final int PORT = 8189;

    public static void main(String[] args) {
        new ChatServer();
    }

    private ChatServer() {
        System.out.println("Server running on port " + PORT + "...");

        try (ServerSocket serverSocket = new ServerSocket(PORT)) {
            while (true) {
                try {
                    new TCPConnection(this, serverSocket.accept());
                } catch (IOException e) {
                    System.out.println("TCPConnection exception: " + e);
                }
            }
        } catch (IOException e) {
            System.out.println("Server exception: " + e);
        }
    }

    @Override
    public synchronized void onConnectionReady(TCPConnection tcpConnection) {
        connections.add(tcpConnection);
        String time = dateFormat.format(new Date());
        String message = "[" + time + "] Client connected: " + tcpConnection;
        sendToAllConnections(message, null);
        System.out.println(message);
    }

    @Override
    public synchronized void onReceiveString(TCPConnection tcpConnection, String value) {
        String time = dateFormat.format(new Date());
        String message = "[" + time + "] " + value;
        sendToAllConnections(message, tcpConnection);
        System.out.println(message);
    }

    @Override
    public synchronized void onDisconnect(TCPConnection tcpConnection) {
        connections.remove(tcpConnection);
        String time = dateFormat.format(new Date());
        String message = "[" + time + "] Client disconnected: " + tcpConnection;
        sendToAllConnections(message, null);
        System.out.println(message);
    }

    @Override
    public void onException(TCPConnection tcpConnection, IOException e) {
        System.out.println("TCPConnection exception: " + e);
    }

    private void sendToAllConnections(String value, TCPConnection excludeConnection) {
        final int size = connections.size();
        for (int i = 0; i < size; i++) {
            TCPConnection connection = connections.get(i);
            if (connection != excludeConnection) {
                connection.sendString(value);
            }
        }
    }
}