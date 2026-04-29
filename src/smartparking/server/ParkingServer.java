package smartparking.server;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;

public class ParkingServer {
    private static final int PORT = 5000;

    public static void main(String[] args) {
        System.out.println("Initializing database...");
        smartparking.server.model.DatabaseConnection.initDatabase();
        System.out.println("Starting Smart Parking Server on port " + PORT + "...");
        try (ServerSocket serverSocket = new ServerSocket(PORT)) {
            System.out.println("Server is running and listening for clients...");
            
            while (true) {
                Socket clientSocket = serverSocket.accept();
                System.out.println("New client connected: " + clientSocket.getInetAddress());
                
                // Spawn a new thread for each client to support multiple users concurrently
                new Thread(new ClientHandler(clientSocket)).start();
            }
        } catch (IOException e) {
            System.err.println("Server exception: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
