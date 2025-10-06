import java.net.*;
import java.util.*;
import java.io.*;

public class ChatServer {
    private static final int PORT = 8080;
    private static final Set<Socket> clients = Collections.synchronizedSet(new HashSet<>());

    public static void main(String[] args) throws IOException {
        ServerSocket serverSocket = new ServerSocket(PORT);
        System.out.println("WebSocket Chat Server started on port " + PORT);

        while (true) {
            Socket socket = serverSocket.accept();
            clients.add(socket);
            new Thread(() -> handleClient(socket)).start();
        }
    }

    private static void handleClient(Socket socket) {
        try (
            BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            PrintWriter out = new PrintWriter(socket.getOutputStream(), true)
        ) {
            String input;
            while ((input = in.readLine()) != null) {
                synchronized (clients) {
                    for (Socket client : clients) {
                        if (!client.isClosed() && client != socket) {
                            new PrintWriter(client.getOutputStream(), true).println(input);
                        }
                    }
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        } finally {
            try {
                socket.close();
                clients.remove(socket);
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }
}
